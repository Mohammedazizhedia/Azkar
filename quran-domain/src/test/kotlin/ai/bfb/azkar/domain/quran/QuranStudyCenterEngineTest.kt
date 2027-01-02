package ai.bfb.azkar.domain.quran

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import kotlinx.coroutines.runBlocking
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


    @Test
    fun editingPlanReplacesOnlyFutureUnstartedEntriesAndKeepsHistory() = runBlocking {
        val today = LocalDate.parse("2027-01-02")
        val plan = lifecyclePlan(today)
        val planned = lifecycleEntry(plan.id, today.plusDays(1), QuranDailyState.PLANNED, reminder = "old-planned")
        val partial = lifecycleEntry(plan.id, today.plusDays(2), QuranDailyState.PARTIAL, completed = setOf(1), reminder = "partial-reminder")
        val completed = lifecycleEntry(plan.id, today.plusDays(3), QuranDailyState.COMPLETED, completed = setOf(1))
        val repository = LifecycleRepository(plan, listOf(planned, partial, completed))
        val calendar = LifecycleCalendar()
        val coordinator = QuranStudyCenterCoordinator(repository, calendar, canonicalFixture())

        val edited = plan.copy(
            title = "ورد جديد",
            target = QuranTargetRange(QuranTargetUnit.AYAH, 2),
            updatedAtEpochMillis = 2L
        )
        coordinator.updatePlan(edited, today.plusDays(1), today.plusDays(3))

        assertEquals("ورد جديد", repository.plans().single().title)
        assertEquals(plan.id, repository.plans().single().id)
        assertEquals(plan.createdAtEpochMillis, repository.plans().single().createdAtEpochMillis)
        val entries = repository.dailyEntries(plan.id, today.plusDays(1), today.plusDays(3)).associateBy { it.date }
        assertEquals(QuranDailyState.PLANNED, entries.getValue(today.plusDays(1)).state)
        assertEquals(QuranOrdinal(2), entries.getValue(today.plusDays(1)).targetStartOrdinal)
        assertEquals(partial, entries.getValue(today.plusDays(2)))
        assertEquals(completed, entries.getValue(today.plusDays(3)))
        assertEquals(listOf("old-planned"), calendar.cancelled)
    }

    @Test
    fun missedReconciliationPreservesCompletedOrdinalsAndCancelsReminders() = runBlocking {
        val today = LocalDate.parse("2027-01-02")
        val plan = lifecyclePlan(today)
        val planned = lifecycleEntry(plan.id, today.minusDays(3), QuranDailyState.PLANNED, reminder = "planned-reminder")
        val partial = lifecycleEntry(plan.id, today.minusDays(2), QuranDailyState.PARTIAL, completed = setOf(1, 2), reminder = "partial-reminder")
        val completed = lifecycleEntry(plan.id, today.minusDays(1), QuranDailyState.COMPLETED, completed = setOf(1, 2, 3))
        val repository = LifecycleRepository(plan, listOf(planned, partial, completed))
        val calendar = LifecycleCalendar()
        val coordinator = QuranStudyCenterCoordinator(repository, calendar, canonicalFixture())

        val changed = coordinator.markMissedEntries(plan.id, today.minusDays(1))

        assertEquals(2, changed)
        val entries = repository.dailyEntries(plan.id, LocalDate.MIN, today).associateBy { it.date }
        assertEquals(QuranDailyState.MISSED, entries.getValue(planned.date).state)
        assertNull(entries.getValue(planned.date).reminderId)
        assertEquals(QuranDailyState.MISSED, entries.getValue(partial.date).state)
        assertEquals(setOf(1, 2), entries.getValue(partial.date).completedOrdinals)
        assertNull(entries.getValue(partial.date).reminderId)
        assertEquals(completed, entries.getValue(completed.date))
        assertEquals(setOf("planned-reminder", "partial-reminder"), calendar.cancelled.toSet())
    }

    private fun lifecyclePlan(today: LocalDate) = QuranStudyPlan(
        id = "stable-plan",
        title = "ورد",
        kind = QuranPlanKind.WIRD,
        target = QuranTargetRange(QuranTargetUnit.AYAH, 1),
        schedule = QuranScheduleRule(recurrence = QuranRecurrence.DAILY, startDate = today),
        createdAtEpochMillis = 1L
    )

    private fun lifecycleEntry(
        planId: String,
        date: LocalDate,
        state: QuranDailyState,
        completed: Set<Int> = emptySet(),
        reminder: String? = null
    ) = QuranDailyPlanEntry(
        planId = planId,
        date = date,
        targetStartOrdinal = QuranOrdinal(1),
        targetEndOrdinal = QuranOrdinal(3),
        completedOrdinals = completed,
        state = state,
        reminderId = reminder
    )

    private class LifecycleCalendar : QuranCalendarTimeHost {
        val cancelled = mutableListOf<String>()
        override fun operationalDate(epochMillis: Long) = LocalDate.of(2027, 1, 2)
        override fun zoneId() = "UTC"
        override suspend fun scheduleReminder(plan: QuranStudyPlan, date: LocalDate) = "reminder-$date"
        override suspend fun cancelReminder(reminderId: String) { cancelled += reminderId }
    }

    private class LifecycleRepository(
        initialPlan: QuranStudyPlan,
        initialEntries: List<QuranDailyPlanEntry>
    ) : QuranStudyCenterRepository {
        private val planStore = linkedMapOf(initialPlan.id to initialPlan)
        private val entryStore = linkedMapOf<Pair<String, LocalDate>, QuranDailyPlanEntry>().apply {
            initialEntries.forEach { put(it.planId to it.date, it) }
        }

        override suspend fun plans(includeArchived: Boolean) = planStore.values.toList()
        override suspend fun savePlan(plan: QuranStudyPlan) { planStore[plan.id] = plan }
        override suspend fun updatePlanStatus(planId: String, status: QuranPlanStatus, updatedAtEpochMillis: Long) {
            planStore[planId]?.let { planStore[planId] = it.copy(status = status, updatedAtEpochMillis = updatedAtEpochMillis) }
        }
        override suspend fun deletePlan(planId: String) { planStore.remove(planId) }
        override suspend fun readingEvents(fromEpochMillis: Long, throughEpochMillis: Long) = emptyList<QuranReadingEvent>()
        override suspend fun appendReadingEvent(event: QuranReadingEvent) = true
        override suspend fun dailyEntries(planId: String, from: LocalDate, through: LocalDate) =
            entryStore.values.filter { it.planId == planId && !it.date.isBefore(from) && !it.date.isAfter(through) }
        override suspend fun saveDailyEntry(entry: QuranDailyPlanEntry) { entryStore[entry.planId to entry.date] = entry }
        override suspend fun removePlannedDailyEntries(planId: String, from: LocalDate): List<QuranDailyPlanEntry> {
            val removed = dailyEntries(planId, from, LocalDate.MAX).filter { it.state == QuranDailyState.PLANNED }
            removed.forEach { entryStore.remove(planId to it.date) }
            return removed
        }
        override suspend fun memorizationSessions(planId: String) = emptyList<QuranMemorizationSession>()
        override suspend fun saveMemorizationSession(session: QuranMemorizationSession) = Unit
        override suspend fun deleteMemorizationSession(sessionId: String) = Unit
        override suspend fun mastery() = emptyList<QuranHifzMastery>()
        override suspend fun saveMastery(item: QuranHifzMastery) = Unit
        override suspend fun tasmeeAttempts(limit: Int) = emptyList<QuranTasmeeAttempt>()
        override suspend fun tasmeeAttemptCount() = 0
        override suspend fun saveTasmeeAttempt(attempt: QuranTasmeeAttempt) = Unit
        override suspend fun deleteTasmeeRecording(attemptId: String) = Unit
        override suspend fun topics(query: String) = emptyList<QuranTopic>()
        override suspend fun saveTopic(topic: QuranTopic) = Unit
        override suspend fun topicLinks(topicId: String) = emptyList<QuranTopicAyahLink>()
        override suspend fun replaceTopicLinks(topicId: String, links: List<QuranTopicAyahLink>) = Unit
        override suspend fun collections() = emptyList<QuranStudyCollection>()
        override suspend fun saveCollection(collection: QuranStudyCollection) = Unit
        override suspend fun deleteCollection(collectionId: String) = Unit
    }

}
