package ai.bfb.azkar.domain.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranTasmeeAudioProcessingTest {
    @Test
    fun rejectsDigitalSilenceBeforeInference() {
        val silence = FloatArray(16_000)

        assertEquals(0, QuranTasmeeSpeechDetector.voicedMilliseconds(silence))
        assertFalse(QuranTasmeeSpeechDetector.hasSpeech(silence))
    }

    @Test
    fun acceptsAtLeastThreeHundredMillisecondsOfVoicedSignal() {
        val voice = FloatArray(16_000) { 0.02f }

        assertEquals(1_000, QuranTasmeeSpeechDetector.voicedMilliseconds(voice))
        assertTrue(QuranTasmeeSpeechDetector.hasSpeech(voice))
    }

    @Test
    fun rejectsNonFiniteAudioSamples() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranTasmeeSpeechDetector.hasSpeech(floatArrayOf(0f, Float.NaN, 0f))
        }
    }

    @Test
    fun plansSingleWindowForShortRecording() {
        val windows = QuranTasmeeAudioWindowPlanner.plan(totalSamples = 160_000)

        assertEquals(1, windows.size)
        assertEquals(QuranTasmeeAudioWindowPlanner.Window(0, 160_000), windows.single())
    }

    @Test
    fun plansOverlappingWindowsWithoutGapsForLongRecording() {
        val windows = QuranTasmeeAudioWindowPlanner.plan(totalSamples = 720_000)

        assertEquals(
            listOf(
                QuranTasmeeAudioWindowPlanner.Window(0, 320_000),
                QuranTasmeeAudioWindowPlanner.Window(288_000, 608_000),
                QuranTasmeeAudioWindowPlanner.Window(576_000, 720_000)
            ),
            windows
        )
        windows.zipWithNext().forEach { (left, right) ->
            assertTrue(right.startInclusive < left.endExclusive)
        }
        assertEquals(0, windows.first().startInclusive)
        assertEquals(720_000, windows.last().endExclusive)
    }

    @Test
    fun emptyAudioHasNoWindows() {
        assertTrue(QuranTasmeeAudioWindowPlanner.plan(0).isEmpty())
    }

    @Test
    fun stitchesExactOverlapWithoutDuplicatingWords() {
        val result = QuranTasmeeTranscriptStitcher.stitch(
            listOf("قل هو الله أحد", "الله أحد الله الصمد")
        )

        assertEquals("قل هو الله أحد الله الصمد", result)
    }

    @Test
    fun doesNotDropWordsWhenChunksHaveNoReliableOverlap() {
        val result = QuranTasmeeTranscriptStitcher.stitch(
            listOf("قل هو الله", "أحد الله الصمد")
        )

        assertEquals("قل هو الله أحد الله الصمد", result)
    }

    @Test
    fun ignoresEmptyChunks() {
        assertEquals("قل هو الله", QuranTasmeeTranscriptStitcher.stitch(listOf("", "قل هو الله", "  ")))
    }
}
