package ai.bfb.azkar.domain.quran

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuranTasmeeAttemptModelTest {
    @Test
    fun legacyAttemptsDecodeWithEmptyFeedbackDefaults() {
        val legacy = """
            {
              "id":"old-attempt",
              "planId":null,
              "references":[{"surah":112,"ayah":1}],
              "privateRecordingLocation":"/private/recording.m4a",
              "durationMillis":12000,
              "mistakes":[],
              "textComparisonStatus":"UNAVAILABLE",
              "createdAtEpochMillis":1700000000000
            }
        """.trimIndent()

        val decoded = Json { ignoreUnknownKeys = true }.decodeFromString<QuranTasmeeAttempt>(legacy)

        assertEquals("old-attempt", decoded.id)
        assertNull(decoded.recognizedTranscript)
        assertEquals(emptyList<QuranTasmeeWordFeedback>(), decoded.wordFeedback)
        assertNull(decoded.scorePercent)
        assertNull(decoded.overallPercent)
    }

    @Test
    fun acceptsLocalAssistiveTranscriptAndWordFeedback() {
        val reference = QuranAyahReference(112, 1)
        val feedback = QuranTasmeeWordFeedback(
            passageWordIndex = 0,
            reference = reference,
            expectedWord = "قل",
            recognizedWord = "قل",
            status = QuranTasmeeWordStatus.CORRECT
        )
        val attempt = QuranTasmeeAttempt(
            planId = null,
            references = listOf(reference),
            privateRecordingLocation = "/private/recording.m4a",
            durationMillis = 5_000,
            mistakes = emptyList(),
            textComparisonStatus = TextComparisonStatus.ASSISTIVE_ONLY,
            createdAtEpochMillis = 1_700_000_000_000,
            recognizedTranscript = "قل هو الله أحد",
            recognitionScore = 0.95,
            scorePercent = 100,
            overallPercent = 100,
            wordFeedback = listOf(feedback)
        )

        assertEquals("قل هو الله أحد", attempt.recognizedTranscript)
        assertEquals(QuranTasmeeWordStatus.CORRECT, attempt.wordFeedback.single().status)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsRecognitionDataMarkedUnavailable() {
        QuranTasmeeAttempt(
            planId = null,
            references = listOf(QuranAyahReference(112, 1)),
            privateRecordingLocation = null,
            durationMillis = 0,
            mistakes = emptyList(),
            textComparisonStatus = TextComparisonStatus.UNAVAILABLE,
            createdAtEpochMillis = 1_700_000_000_000,
            recognizedTranscript = "قل هو الله أحد"
        )
    }

    @Test
    fun failedRetryPreservesPreviouslySuccessfulAssistiveResult() {
        val successful = QuranTasmeeAttempt(
            planId = null,
            references = listOf(QuranAyahReference(112, 1)),
            privateRecordingLocation = "/private/recording.m4a",
            durationMillis = 5_000,
            mistakes = emptyList(),
            textComparisonStatus = TextComparisonStatus.ASSISTIVE_ONLY,
            createdAtEpochMillis = 1_700_000_000_000,
            recognizedTranscript = "قل هو الله أحد",
            scorePercent = 100
        )

        val afterFailure = successful.withRecognitionUnavailable()

        assertEquals(TextComparisonStatus.ASSISTIVE_ONLY, afterFailure.textComparisonStatus)
        assertEquals(successful.recognizedTranscript, afterFailure.recognizedTranscript)
        assertEquals(successful.scorePercent, afterFailure.scorePercent)
    }

    @Test
    fun firstRecognitionFailureMarksUnprocessedAttemptUnavailable() {
        val unprocessed = QuranTasmeeAttempt(
            planId = null,
            references = listOf(QuranAyahReference(112, 1)),
            privateRecordingLocation = "/private/recording.m4a",
            durationMillis = 5_000,
            mistakes = emptyList(),
            textComparisonStatus = TextComparisonStatus.NOT_RUN,
            createdAtEpochMillis = 1_700_000_000_000
        )

        val failed = unprocessed.withRecognitionUnavailable()

        assertEquals(TextComparisonStatus.UNAVAILABLE, failed.textComparisonStatus)
        assertNull(failed.recognizedTranscript)
        assertEquals(emptyList<QuranTasmeeWordFeedback>(), failed.wordFeedback)
        assertEquals(failed, failed.withRecognitionUnavailable())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsFeedbackForAyahOutsideAttemptRange() {
        QuranTasmeeAttempt(
            planId = null,
            references = listOf(QuranAyahReference(112, 1)),
            privateRecordingLocation = null,
            durationMillis = 0,
            mistakes = emptyList(),
            textComparisonStatus = TextComparisonStatus.ASSISTIVE_ONLY,
            createdAtEpochMillis = 1_700_000_000_000,
            wordFeedback = listOf(
                QuranTasmeeWordFeedback(
                    passageWordIndex = 0,
                    reference = QuranAyahReference(112, 2),
                    expectedWord = "الله",
                    recognizedWord = null,
                    status = QuranTasmeeWordStatus.UNATTEMPTED
                )
            )
        )
    }
}
