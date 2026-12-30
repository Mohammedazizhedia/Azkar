package ai.bfb.azkar.quran.standalone

import android.content.Context
import ai.bfb.azkar.domain.quran.QuranTasmeeAudioWindowPlanner
import ai.bfb.azkar.domain.quran.QuranTasmeeCtcDecoder
import ai.bfb.azkar.domain.quran.QuranTasmeeTranscriptStitcher
import ai.bfb.azkar.domain.quran.QuranTasmeeSpanMatchStitcher
import ai.bfb.azkar.domain.quran.QuranTasmeeVerseMatcher
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Fully on-device pipeline from the private recording to a conservative verse/span match. */
class QuranTasmeeAsrRecognitionService(context: Context) {
    data class RecognitionResult(
        val transcript: String,
        val match: QuranTasmeeVerseMatcher.SpanMatch?,
        val chunkCount: Int,
        val referenceRoundTripMismatchCount: Int
    )

    private val appContext = context.applicationContext
    private val packageStore = QuranTasmeeAsrPackageStore(appContext)
    private val pipelineMutex = Mutex()
    private val audioDecoder = QuranTasmeeAudioDecoder()
    private var assets: QuranTasmeeAsrAssetLoader.LoadedAssets? = null
    private var decoder: QuranTasmeeCtcDecoder? = null
    private var runner: QuranTasmeeOnnxRunner? = null

    suspend fun recognize(recording: File): RecognitionResult = withContext(Dispatchers.Default) {
        pipelineMutex.withLock {
            check(packageStore.isInstalled()) { "نزّل محرك التسميع الاختياري من مركز التنزيل أولًا." }
            val installed = packageStore.installedDirectory()
            val loaded = assets ?: withContext(Dispatchers.IO) {
                QuranTasmeeAsrAssetLoader().load(installed)
            }.also { assets = it }
            val ctcDecoder = decoder ?: loaded.decoder.also { decoder = it }
            val onnx = runner ?: QuranTasmeeOnnxRunner(
                modelFile = File(installed, MODEL_PATH),
                runtimeDirectory = File(installed, RUNTIME_PATH),
                optimizedDirectory = File(appContext.codeCacheDir, OPTIMIZED_DIRECTORY)
            ).also { runner = it }

            val pcm = audioDecoder.decodeForModel(recording)
            val windows = QuranTasmeeAudioWindowPlanner.plan(pcm.size)
            require(windows.isNotEmpty()) { "التسجيل لا يحتوي على مقطع صالح للتسميع." }
            val chunkTexts = ArrayList<String>(windows.size)
            val chunkMatches = ArrayList<QuranTasmeeVerseMatcher.SpanMatch>(windows.size)
            val matcher = QuranTasmeeVerseMatcher()
            for (window in windows) {
                val output = onnx.infer(pcm.copyOfRange(window.startInclusive, window.endExclusive))
                val decoded = ctcDecoder.decode(
                    output.logProbabilities,
                    output.timeSteps,
                    output.vocabularySize
                )
                if (decoded.text.isNotBlank()) {
                    chunkTexts += decoded.text
                    matcher.locateConsecutive(decoded.text, loaded.verses)?.let { chunkMatches.add(it) }
                }
            }
            val transcript = QuranTasmeeTranscriptStitcher.stitch(chunkTexts)
            require(transcript.isNotBlank()) { "تعذر استخراج نص واضح من التلاوة. أعد التسجيل بصوت أوضح." }
            val match = if (chunkTexts.size == windows.size && chunkMatches.size == chunkTexts.size) {
                QuranTasmeeSpanMatchStitcher.stitch(chunkMatches, loaded.verses)
            } else {
                null
            }
            RecognitionResult(
                transcript = transcript,
                match = match,
                chunkCount = windows.size,
                referenceRoundTripMismatchCount = loaded.roundTripMismatchCount
            )
        }
    }

    suspend fun close() = withContext(Dispatchers.IO) {
        pipelineMutex.withLock {
            runner?.close()
            runner = null
            assets = null
            decoder = null
        }
    }

    private companion object {
        const val MODEL_PATH = "model/fastconformer_full_mixed.onnx"
        const val RUNTIME_PATH = "runtime"
        const val OPTIMIZED_DIRECTORY = "tasmee-onnx-runtime"
    }
}
