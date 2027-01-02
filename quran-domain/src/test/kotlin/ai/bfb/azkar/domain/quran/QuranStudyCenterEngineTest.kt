package ai.bfb.azkar.domain.quran

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranStudyCenterEngineTest {
    private val plan = QuranStudyPlan(
        title = "ورد الصباح",
        kind = QuranPlanKind.WIRD,
        target = QuranTargetRange(QuranTargetUnit.PAGE, 1, 20),
        schedule = QuranScheduleRule(
            recurrence = QuranRecurrence.CUSTOM_DAYS,
            startDate = LocalDate.parse("2026-12-01"),
            weekdays = setOf(1, 3, 5)
        ),
        createdAtEpochMillis = 1L
    )

    @Test fun customScheduleUsesSelectedWeekdaysAndDateBounds() {
        val dates = QuranStudyCenterEngine.scheduledDates(
            plan, LocalDate.parse("2026-12-01"), LocalDate.parse("2026-12-07")
        )
        assertEquals(
            setOf(LocalDate.parse("2026-12-02"), LocalDate.parse("2026-12-04"), LocalDate.parse("2026-12-07")),
            dates.toSet()
        )
        assertFalse(dates.any { it.isBefore(plan.schedule.startDate) })
    }

    @Test fun onlyVerifiedUniqueReadingEventsCount() {
        val event = QuranReadingEvent(
            id = "same-event", sessionId = "session", startedAtEpochMillis = 10,
            completedAtEpochMillis = 20, firstOrdinal = QuranOrdinal(5),
            lastOrdinal = QuranOrdinal(10), verifiedRead = true
        )
        val unverified = event.copy(id = "unverified", firstOrdinal = QuranOrdinal(11),
            lastOrdinal = QuranOrdinal(15), verifiedRead = false)
        assertEquals((7..10).toSet(), QuranStudyCenterEngine.completedOrdinals(7, 15, listOf(event, event, unverified)))
    }

    @Test fun khatmaAllocationCoversEveryRemainingPageExactlyOnce() {
        val allocations = QuranStudyCenterEngine.allocateKhatmahPages(
            101, 110, LocalDate.parse("2026-12-29"), LocalDate.parse("2027-01-01")
        )
        assertEquals(4, allocations.size)
        assertEquals((101..110).toList(), allocations.values.flatMap { it.toList() })
    }

    @Test fun reviewLapseSchedulesTomorrowAndReducesMastery() {
        val initial = QuranHifzMastery(
            reference = QuranAyahReference(1, 1), masteryPercent = 80, successfulReviews = 3
        )
        val failed = QuranStudyCenterEngine.recordReview(initial, false, 1_000L)
        assertEquals(60, failed.masteryPercent)
        assertEquals(0, failed.successfulReviews)
        assertEquals(86_401_000L, failed.nextReviewAtEpochMillis)
    }

    @Test fun progressSnapshotSeparatesReadingMemorizationAndTasmee() {
        val attempt = QuranTasmeeAttempt(
            planId = null, references = listOf(QuranAyahReference(1, 1)),
            privateRecordingLocation = null, durationMillis = 1_000,
            mistakes = emptyList(), textComparisonStatus = TextComparisonStatus.NOT_RUN,
            createdAtEpochMillis = 1
        )
        val snapshot = QuranStudyCenterEngine.progressSnapshot(
            plans = listOf(plan), readAyahOrdinals = setOf(1, 2),
            readPageNumbers = setOf(1), mastery = emptyList(),
            tasmeeAttempts = listOf(attempt), nowEpochMillis = 2
        )
        assertEquals(2, snapshot.uniqueAyahsRead)
        assertEquals(1, snapshot.tasmeeAttempts)
        assertEquals(0, snapshot.hifzMasteryAverage)
        assertTrue(snapshot.activePlans == 1)
    }
    @Test fun planProgressRequiresExplicitEventAssignment() {
        val event = QuranReadingEvent(
            id = "shared-read", sessionId = "reader-session",
            startedAtEpochMillis = 10, completedAtEpochMillis = 20,
            firstOrdinal = QuranOrdinal(20), lastOrdinal = QuranOrdinal(24),
            verifiedRead = true, assignedPlanIds = setOf("wird-a")
        )
        assertEquals(emptySet<Int>(), QuranStudyCenterEngine.completedOrdinals(20, 24, listOf(event), planId = "wird-b"))
        assertEquals((20..24).toSet(), QuranStudyCenterEngine.completedOrdinals(20, 24, listOf(event), planId = "wird-a"))
    }

    @Test fun resolvesTargetsAgainstCanonicalAyahOrder() {
        val corpus = canonicalFixture()
        assertEquals(56..110, QuranStudyCenterEngine.resolveTargetOrdinals(
            QuranTargetRange(QuranTargetUnit.SURAH, 2), corpus
        ))
        assertEquals(1..6_236, QuranStudyCenterEngine.resolveTargetOrdinals(
            QuranTargetRange(QuranTargetUnit.AYAH, 1, 6_236), corpus
        ))
    }

    @Test fun resolvesMultiAyahSurahSessionInCanonicalOrder() {
        val corpus = canonicalFixture()
        val references = QuranStudyCenterEngine.resolveTargetReferences(
            QuranTargetRange(QuranTargetUnit.SURAH, 2), corpus
        )
        assertEquals(55, references.size)
        assertEquals(QuranAyahReference(2, 1), references.first())
        assertEquals(QuranAyahReference(2, 55), references.last())
    }

    @Test fun resolvesPageSessionWithoutMixingAdjacentPages() {
        val corpus = canonicalFixture()
        val references = QuranStudyCenterEngine.resolveTargetReferences(
            QuranTargetRange(QuranTargetUnit.PAGE, 1), corpus
        )
        assertTrue(references.isNotEmpty())
        assertTrue(references.all { reference ->
            corpus.first { it.surahNumber == reference.surah && it.ayahNumber == reference.ayah }.pageNumber == 1
        })
    }

    @Test fun sequentialAllocationCoversTargetOnceWithoutOverlap() {
        val dates = listOf(
            LocalDate.parse("2026-12-29"),
            LocalDate.parse("2026-12-30"),
            LocalDate.parse("2026-12-31")
        )
        val allocations = QuranStudyCenterEngine.allocateSequentialRanges(1..10, dates)
        assertEquals(listOf(1..4, 5..7, 8..10), allocations.values.toList())
        assertEquals((1..10).toList(), allocations.values.flatMap { it.toList() })
    }

    private fun canonicalFixture(): List<QuranAyah> = buildList {
        var ordinal = 1
        for (surah in 1..114) {
            val count = if (surah == 114) 21 else 55
            for (ayah in 1..count) {
                add(
                    QuranAyah(
                        surahNumber = surah,
                        ayahNumber = ayah,
                        text = "آية",
                        pageNumber = ((ordinal - 1) * 604 / 6_236) + 1,
                        juzNumber = ((ordinal - 1) * 30 / 6_236) + 1,
                        hizbQuarter = ((ordinal - 1) * 240 / 6_236) + 1
                    )
                )
                ordinal++
            }
        }
    }

    @Test fun monthlyRecurrenceSupportsSeveralSelectedDaysAndDateBounds() {
        val monthly = QuranScheduleRule(
            recurrence = QuranRecurrence.MONTHLY,
            startDate = LocalDate.parse("2027-01-01"),
            endDate = LocalDate.parse("2027-03-31"),
            monthDays = setOf(13, 14, 15)
        )
        assertTrue(monthly.occursOn(LocalDate.parse("2027-01-13")))
        assertTrue(monthly.occursOn(LocalDate.parse("2027-02-14")))
        assertTrue(monthly.occursOn(LocalDate.parse("2027-03-15")))
        assertFalse(monthly.occursOn(LocalDate.parse("2027-02-16")))
        assertFalse(monthly.occursOn(LocalDate.parse("2027-04-13")))
    }

    @Test fun yearlyRecurrenceSupportsMultipleDatesAndLeapDay() {
        val yearly = QuranScheduleRule(
            recurrence = QuranRecurrence.YEARLY,
            startDate = LocalDate.parse("2027-01-01"),
            yearlyDates = setOf("01-01", "07-23", "02-29")
        )
        assertTrue(yearly.occursOn(LocalDate.parse("2027-07-23")))
        assertTrue(yearly.occursOn(LocalDate.parse("2028-02-29")))
        assertFalse(yearly.occursOn(LocalDate.parse("2027-02-28")))
        assertFalse(yearly.occursOn(LocalDate.parse("2027-01-02")))
    }

    @Test fun monthlyRecurrenceHandlesShortMonthsAndYearBoundary() {
        val monthly = QuranScheduleRule(
            recurrence = QuranRecurrence.MONTHLY,
            startDate = LocalDate.parse("2026-01-31")
        )
        assertTrue(monthly.occursOn(LocalDate.parse("2026-02-28")))
        assertTrue(monthly.occursOn(LocalDate.parse("2026-03-31")))
        assertFalse(monthly.occursOn(LocalDate.parse("2026-03-30")))
    }

}
