package ai.bfb.azkar.domain.quran

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/** Converts interleaved decoded PCM to the model's 16 kHz mono input. */
object QuranTasmeePcmResampler {
    private const val TARGET_RATE = QuranTasmeeModelContract.SAMPLE_RATE_HZ
    private const val FILTER_TAPS = 16
    private const val PHASE_COUNT = 128

    fun toModelPcm(
        interleavedSamples: FloatArray,
        sourceSampleRate: Int,
        channelCount: Int
    ): FloatArray {
        require(sourceSampleRate in 8_000..192_000)
        require(channelCount in 1..8)
        require(interleavedSamples.isNotEmpty() && interleavedSamples.size % channelCount == 0)
        require(interleavedSamples.all { it.isFinite() }) { "Decoded PCM contains non-finite samples." }

        val frameCount = interleavedSamples.size / channelCount
        val mono = FloatArray(frameCount) { frame ->
            var sum = 0.0
            val offset = frame * channelCount
            for (channel in 0 until channelCount) {
                sum += interleavedSamples[offset + channel].toDouble()
            }
            (sum / channelCount).toFloat().coerceIn(-1f, 1f)
        }
        if (sourceSampleRate == TARGET_RATE) return mono

        val outputCountLong = (frameCount.toLong() * TARGET_RATE) / sourceSampleRate
        require(outputCountLong in 1..Int.MAX_VALUE.toLong()) { "Decoded recording is too long to process." }
        val output = FloatArray(outputCountLong.toInt())
        val coefficients = coefficients(sourceSampleRate)
        val sourcePerOutput = sourceSampleRate.toDouble() / TARGET_RATE
        val leftRadius = FILTER_TAPS / 2 - 1

        for (outIndex in output.indices) {
            val sourcePosition = outIndex * sourcePerOutput
            val base = floor(sourcePosition).toInt()
            val fraction = sourcePosition - base
            var phase = (fraction * PHASE_COUNT).toInt()
            var adjustedBase = base
            if (phase >= PHASE_COUNT) {
                phase = 0
                adjustedBase++
            }
            val taps = coefficients[phase]
            var value = 0.0
            for (tap in 0 until FILTER_TAPS) {
                val sourceIndex = (adjustedBase + tap - leftRadius).coerceIn(0, mono.lastIndex)
                value += mono[sourceIndex].toDouble() * taps[tap]
            }
            output[outIndex] = value.toFloat().coerceIn(-1f, 1f)
        }
        return output
    }

    private fun coefficients(sourceSampleRate: Int): Array<DoubleArray> {
        val cutoff = 0.45 * minOf(1.0, TARGET_RATE.toDouble() / sourceSampleRate)
        return Array(PHASE_COUNT) { phase ->
            val fractionalOffset = phase.toDouble() / PHASE_COUNT
            val taps = DoubleArray(FILTER_TAPS)
            var sum = 0.0
            for (tap in 0 until FILTER_TAPS) {
                val offset = tap - (FILTER_TAPS / 2 - 1) - fractionalOffset
                val argument = 2.0 * cutoff * offset
                val sinc = if (abs(argument) < 1e-12) 1.0
                    else sin(PI * argument) / (PI * argument)
                val window = 0.54 - 0.46 * cos(2.0 * PI * tap / (FILTER_TAPS - 1))
                val coefficient = 2.0 * cutoff * sinc * window
                taps[tap] = coefficient
                sum += coefficient
            }
            if (abs(sum) > 1e-12) {
                for (tap in taps.indices) taps[tap] /= sum
            }
            taps
        }
    }
}
