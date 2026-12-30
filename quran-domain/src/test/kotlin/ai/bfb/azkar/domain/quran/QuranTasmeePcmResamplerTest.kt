package ai.bfb.azkar.domain.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

class QuranTasmeePcmResamplerTest {
    @Test
    fun keepsExistingModelRateMonoSamplesUnchanged() {
        val input = floatArrayOf(0f, 0.25f, -0.5f, 0.75f)

        val output = QuranTasmeePcmResampler.toModelPcm(input, 16_000, 1)

        assertTrue(input.contentEquals(output))
    }

    @Test
    fun downmixesStereoBeforeResampling() {
        val input = floatArrayOf(0.5f, -0.5f, 0.25f, -0.25f)

        val output = QuranTasmeePcmResampler.toModelPcm(input, 16_000, 2)

        assertTrue(output.all { it == 0f })
    }

    @Test
    fun converts44100HzTo16000HzWithExpectedDurationAndTone() {
        val input = tone(sampleRate = 44_100, frequency = 1_000, durationMillis = 1_000)

        val output = QuranTasmeePcmResampler.toModelPcm(input, 44_100, 1)

        assertEquals(16_000, output.size)
        assertTrue(rms(output, 2_000, 14_000) > 0.60)
    }

    @Test
    fun attenuatesFrequenciesAboveTheTargetNyquistLimit() {
        val input = tone(sampleRate = 44_100, frequency = 12_000, durationMillis = 1_000)

        val output = QuranTasmeePcmResampler.toModelPcm(input, 44_100, 1)

        assertTrue(rms(output, 2_000, 14_000) < 0.08)
    }

    @Test
    fun rejectsMalformedOrNonFinitePcm() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranTasmeePcmResampler.toModelPcm(floatArrayOf(0f, 1f, 2f), 44_100, 2)
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranTasmeePcmResampler.toModelPcm(floatArrayOf(Float.NaN), 16_000, 1)
        }
    }

    private fun tone(sampleRate: Int, frequency: Int, durationMillis: Int): FloatArray {
        val count = sampleRate * durationMillis / 1_000
        return FloatArray(count) { index ->
            sin(2.0 * PI * frequency * index / sampleRate).toFloat() * 0.8f
        }
    }

    private fun rms(samples: FloatArray, start: Int, endExclusive: Int): Double {
        var sum = 0.0
        for (index in start until endExclusive) {
            val value = samples[index].toDouble()
            sum += value * value
        }
        return kotlin.math.sqrt(sum / (endExclusive - start))
    }
}
