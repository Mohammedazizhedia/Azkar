package ai.bfb.azkar.quran.standalone

import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import ai.bfb.azkar.domain.quran.QuranTasmeePcmResampler
import ai.bfb.azkar.domain.quran.QuranTasmeeSpeechDetector
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/**
 * Decodes the app's private AAC/M4A Tasmee recording and prepares 16 kHz mono PCM.
 * All work stays on-device. Audio is never sent to a network service.
 */
class QuranTasmeeAudioDecoder(
    private val maxDurationMillis: Long = MAX_DURATION_MILLIS
) {
    init { require(maxDurationMillis in 1_000..MAX_DURATION_MILLIS) }

    suspend fun decodeForModel(recording: File): FloatArray = withContext(Dispatchers.IO) {
        require(recording.isFile && recording.length() > 0L) { "ملف التسجيل غير موجود أو فارغ." }
        val extractor = MediaExtractor()
        var decoder: MediaCodec? = null
        val compressedPcm = PcmAccumulator()
        var decoderStarted = false
        try {
            extractor.setDataSource(recording.absolutePath)
            val trackIndex = (0 until extractor.trackCount).firstOrNull { index ->
                extractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME)
                    ?.startsWith("audio/") == true
            } ?: error("لم يتم العثور على مسار صوت داخل التسجيل.")
            val inputFormat = extractor.getTrackFormat(trackIndex)
            val mime = requireNotNull(inputFormat.getString(MediaFormat.KEY_MIME))
            extractor.selectTrack(trackIndex)

            decoder = MediaCodec.createDecoderByType(mime)
            decoder.configure(inputFormat, null, null, 0)
            decoder.start()
            decoderStarted = true

            var inputEnded = false
            var outputEnded = false
            var sampleRate = inputFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            var channelCount = inputFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
            var pcmEncoding = AudioFormat.ENCODING_PCM_16BIT
            val info = MediaCodec.BufferInfo()

            while (!outputEnded) {
                currentCoroutineContext().ensureActive()

                if (!inputEnded) {
                    val inputIndex = decoder.dequeueInputBuffer(CODEC_TIMEOUT_MICROS)
                    if (inputIndex >= 0) {
                        val inputBuffer = requireNotNull(decoder.getInputBuffer(inputIndex))
                        inputBuffer.clear()
                        val sampleSize = extractor.readSampleData(inputBuffer, 0)
                        val sampleTimeUs = extractor.sampleTime
                        if (sampleSize < 0 || sampleTimeUs < 0) {
                            decoder.queueInputBuffer(
                                inputIndex, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM
                            )
                            inputEnded = true
                        } else {
                            require(sampleTimeUs <= maxDurationMillis * 1_000L) {
                                "التسجيل أطول من الحد الآمن للتسميع. قسّم التلاوة إلى مقاطع أقصر."
                            }
                            decoder.queueInputBuffer(inputIndex, 0, sampleSize, sampleTimeUs, 0)
                            extractor.advance()
                        }
                    }
                }

                when (val outputIndex = decoder.dequeueOutputBuffer(info, CODEC_TIMEOUT_MICROS)) {
                    MediaCodec.INFO_TRY_AGAIN_LATER -> Unit
                    MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val outputFormat = decoder.outputFormat
                        sampleRate = outputFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                        channelCount = outputFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                        pcmEncoding = if (outputFormat.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                            outputFormat.getInteger(MediaFormat.KEY_PCM_ENCODING)
                        } else AudioFormat.ENCODING_PCM_16BIT
                    }
                    else -> if (outputIndex >= 0) {
                        try {
                            if (info.size > 0) {
                                val outputBuffer = requireNotNull(decoder.getOutputBuffer(outputIndex))
                                outputBuffer.position(info.offset)
                                outputBuffer.limit(info.offset + info.size)
                                val bytes = ByteArray(info.size)
                                outputBuffer.get(bytes)
                                require(compressedPcm.size().toLong() + bytes.size <= MAX_DECODED_PCM_BYTES) {
                                    "حجم التسجيل أكبر من الحد الآمن لمعالجة التسميع."
                                }
                                compressedPcm.write(bytes)
                            }
                            outputEnded = info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0
                        } finally {
                            decoder.releaseOutputBuffer(outputIndex, false)
                        }
                    }
                }
            }

            val decodedMono = compressedPcm.toMonoFloatArray(pcmEncoding, channelCount)
            val modelPcm = QuranTasmeePcmResampler.toModelPcm(decodedMono, sampleRate, 1)
            require(QuranTasmeeSpeechDetector.hasSpeech(modelPcm)) {
                "لم يتم رصد تلاوة واضحة في التسجيل. تأكد من مستوى الصوت ثم أعد المحاولة."
            }
            modelPcm
        } finally {
            if (decoderStarted) runCatching { decoder?.stop() }
            runCatching { decoder?.release() }
            runCatching { extractor.release() }
            runCatching { compressedPcm.close() }
        }
    }

    /** Converts directly from the accumulator's backing buffer to mono, avoiding a second PCM byte copy. */
    private class PcmAccumulator : ByteArrayOutputStream() {
        fun toMonoFloatArray(encoding: Int, channels: Int): FloatArray {
            require(channels in 1..8)
            val bytesPerSample = when (encoding) {
                AudioFormat.ENCODING_PCM_16BIT -> 2
                AudioFormat.ENCODING_PCM_FLOAT -> 4
                AudioFormat.ENCODING_PCM_8BIT -> 1
                else -> error("صيغة PCM الناتجة من مفكك الصوت غير مدعومة: $encoding")
            }
            val frameBytes = bytesPerSample * channels
            require(count > 0 && count % frameBytes == 0) {
                "Decoded PCM buffer does not contain complete audio frames."
            }
            val frames = count / frameBytes
            val input = ByteBuffer.wrap(buf, 0, count).order(ByteOrder.LITTLE_ENDIAN)
            val mono = FloatArray(frames) {
                var sum = 0.0
                repeat(channels) {
                    val sample = when (encoding) {
                        AudioFormat.ENCODING_PCM_16BIT -> input.short / 32768f
                        AudioFormat.ENCODING_PCM_FLOAT -> input.float.coerceIn(-1f, 1f)
                        AudioFormat.ENCODING_PCM_8BIT -> ((input.get().toInt() and 0xff) - 128) / 128f
                        else -> error("Unsupported PCM encoding.")
                    }
                    sum += sample.toDouble()
                }
                (sum / channels).toFloat().coerceIn(-1f, 1f)
            }
            buf = ByteArray(0)
            count = 0
            return mono
        }
    }

    companion object {
        private const val CODEC_TIMEOUT_MICROS = 10_000L
        private const val MAX_DURATION_MILLIS = 180_000L
        private const val MAX_DECODED_PCM_BYTES = 64L * 1024L * 1024L
    }
}
