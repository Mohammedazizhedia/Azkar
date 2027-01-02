package ai.bfb.azkar.domain.quran

import java.time.LocalDate
import java.time.LocalTime
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranStudyCenterSerializationTest {
    private val json = Json { encodeDefaults = true; explicitNulls = false }

    @Test fun planRoundTripsDateTimeAndTargetMetadata() {
        val original = QuranStudyPlan(
            id = "wird-1",
            title = "ورد الفجر",
            kind = QuranPlanKind.WIRD,
            target = QuranTargetRange(QuranTargetUnit.PAGE, 10, 20),
            schedule = QuranScheduleRule(
                recurrence = QuranRecurrence.WEEKLY,
                startDate = LocalDate.parse("2026-12-29"),
                endDate = LocalDate.parse("2027-02-01"),
                weekdays = setOf(2, 4, 6),
                preferredTime = LocalTime.parse("05:15"),
                reminderEnabled = true
            ),
            createdAtEpochMillis = 100L
        )
        val restored = json.decodeFromString<QuranStudyPlan>(json.encodeToString(original))
        assertEquals(original, restored)
    }

    @Test fun scheduleRoundTripsMultipleMonthlyAndYearlyDates() {
        val original = QuranScheduleRule(
            recurrence = QuranRecurrence.MONTHLY,
            startDate = LocalDate.parse("2027-01-01"),
            monthDays = setOf(13, 14, 15),
            yearlyDates = setOf("01-01", "07-23")
        )
        assertEquals(original, json.decodeFromString<QuranScheduleRule>(json.encodeToString(original)))
    }

    @Test fun legacyScheduleWithoutMultiDateFieldsKeepsDefaults() {
        val legacy = """{"recurrence":"MONTHLY","startDate":"2026-01-31","weekdays":[],"reminderEnabled":false}"""
        val restored = json.decodeFromString<QuranScheduleRule>(legacy)
        assertEquals(emptySet<Int>(), restored.monthDays)
        assertEquals(emptySet<String>(), restored.yearlyDates)
        assertTrue(restored.occursOn(LocalDate.parse("2026-02-28")))
    }

    @Test fun tasmeeAttemptPreservesPrivateRecordingReferenceAndMistakes() {
        val original = QuranTasmeeAttempt(
            id = "attempt-1",
            planId = "hifz-1",
            references = listOf(QuranAyahReference(2, 255)),
            privateRecordingLocation = "content://private/recording/1",
            durationMillis = 18_000,
            mistakes = listOf(
                QuranMemorizationMistake(
                    id = "mistake-1",
                    reference = QuranAyahReference(2, 255),
                    kind = QuranMistakeKind.OMISSION,
                    note = "موضع يحتاج مراجعة",
                    occurredAtEpochMillis = 200L
                )
            ),
            textComparisonStatus = TextComparisonStatus.ASSISTIVE_ONLY,
            createdAtEpochMillis = 150L
        )
        assertEquals(original, json.decodeFromString<QuranTasmeeAttempt>(json.encodeToString(original)))
    }
    @Test fun memorizationSessionRoundTripsProgressiveWordMasks() {
        val reference = QuranAyahReference(2, 255)
        val original = QuranMemorizationSession(
            id = "session-1",
            planId = "hifz-1",
            mode = QuranMaskMode.PROGRESSIVE,
            references = listOf(reference),
            wordMasks = listOf(QuranWordMask(reference, hiddenWordIndexes = setOf(1, 2, 3), revealedWordIndexes = setOf(1))),
            startedAtEpochMillis = 300L
        )
        assertEquals(original, json.decodeFromString<QuranMemorizationSession>(json.encodeToString(original)))
    }
    @Test fun memorizationSessionPreservesEverySingleAyahMaskMode() {
        val reference = QuranAyahReference(18, 10)
        QuranMaskMode.values().forEach { mode ->
            val original = QuranMemorizationSession(
                id = "session-${mode.name.lowercase()}",
                planId = "hifz-1",
                mode = mode,
                references = listOf(reference),
                wordMasks = listOf(
                    QuranWordMask(
                        reference,
                        hiddenWordIndexes = if (mode == QuranMaskMode.SELECTED_WORDS) setOf(1, 3) else setOf(0, 1, 2, 3),
                        revealedWordIndexes = if (mode == QuranMaskMode.PROGRESSIVE) setOf(0, 1) else emptySet()
                    )
                ),
                startedAtEpochMillis = 400L
            )
            assertEquals(original, json.decodeFromString<QuranMemorizationSession>(json.encodeToString(original)))
        }
    }

    @Test fun legacyMemorizationSessionDefaultsCurrentReferenceToNull() {
        val legacyJson = """{"id":"legacy-session","planId":"hifz-1","mode":"PROGRESSIVE","references":[{"surah":1,"ayah":1}],"wordMasks":[],"startedAtEpochMillis":100}"""
        val restored = json.decodeFromString<QuranMemorizationSession>(legacyJson)
        assertNull(restored.currentReference)
    }

    @Test fun multiAyahSessionPreservesEveryMaskAndCurrentReference() {
        val references = listOf(
            QuranAyahReference(2, 1),
            QuranAyahReference(2, 2),
            QuranAyahReference(2, 3)
        )
        val original = QuranMemorizationSession(
            id = "multi-session",
            planId = "hifz-1",
            mode = QuranMaskMode.SURAH,
            references = references,
            wordMasks = references.mapIndexed { index, reference ->
                QuranWordMask(
                    reference,
                    hiddenWordIndexes = setOf(0, 1, 2),
                    revealedWordIndexes = if (index == 1) setOf(0, 1) else emptySet()
                )
            },
            startedAtEpochMillis = 500L,
            currentReference = references[1]
        )
        assertEquals(original, json.decodeFromString<QuranMemorizationSession>(json.encodeToString(original)))
    }

}
