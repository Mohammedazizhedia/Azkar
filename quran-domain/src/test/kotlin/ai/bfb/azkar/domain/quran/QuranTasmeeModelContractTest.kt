package ai.bfb.azkar.domain.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranTasmeeModelContractTest {
    @Test
    fun exposesPinnedModelInputContract() {
        assertEquals(16_000, QuranTasmeeModelContract.SAMPLE_RATE_HZ)
        assertEquals(1_025, QuranTasmeeModelContract.VOCABULARY_SIZE)
        assertEquals("audio_signal", QuranTasmeeModelContract.AUDIO_INPUT_NAME)
        assertEquals("length", QuranTasmeeModelContract.LENGTH_INPUT_NAME)
        assertEquals("log_probs", QuranTasmeeModelContract.OUTPUT_NAME)
    }

    @Test
    fun validatesSingleBatchCtcOutputShape() {
        val output = QuranTasmeeModelContract.validateOutputShape(longArrayOf(1, 640, 1_025))

        assertEquals(640, output.timeSteps)
        assertEquals(1_025, output.vocabularySize)
    }

    @Test
    fun rejectsUnexpectedModelOutputShapes() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranTasmeeModelContract.validateOutputShape(longArrayOf(2, 640, 1_025))
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranTasmeeModelContract.validateOutputShape(longArrayOf(1, 640, 1_024))
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranTasmeeModelContract.validateOutputShape(longArrayOf(1, 0, 1_025))
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranTasmeeModelContract.validateOutputShape(longArrayOf(1, 640))
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranTasmeeModelContract.validateOutputShape(longArrayOf(1, 640, 1_025, 1))
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranTasmeeModelContract.validateOutputShape(longArrayOf(1, Long.MAX_VALUE, 1_025))
        }
    }

    @Test
    fun rejectsEmptyOrNonFiniteAudio() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranTasmeeModelContract.validateAudio(floatArrayOf())
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranTasmeeModelContract.validateAudio(floatArrayOf(0f, Float.POSITIVE_INFINITY))
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranTasmeeModelContract.validateAudio(floatArrayOf(Float.NaN))
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranTasmeeModelContract.validateAudio(floatArrayOf(Float.NEGATIVE_INFINITY))
        }
    }
}
