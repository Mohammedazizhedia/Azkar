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
            weekdays = setOf(2, 3, 5)
        ),
        createdAtEpochMillis = 1L
    )

    @Test fun customScheduleUsesSelectedWeekdaysAndDateBounds() {
        val dates = QuranStudyCenterEngine.scheduledDates(
            plan, LocalDate.parse("2026-12-01"), LocalDate.parse("2026-12-07")
        )
        assertEquals(listOf(1, 3, 5), dates.map { it.dayOfWeek.value })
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

}
