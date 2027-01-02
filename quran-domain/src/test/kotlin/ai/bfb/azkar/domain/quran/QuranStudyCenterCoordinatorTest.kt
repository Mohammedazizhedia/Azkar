package ai.bfb.azkar.domain.quran

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranStudyCenterCoordinatorTest {
    private val today = LocalDate.parse("2027-01-02")
    private val corpus = canonicalCorpus()

    @Test
    fun editingPlanReplacesOnlyFutureUnstartedEntriesAndKeepsHistory() {
        val plan = plan()
        val planned = entry(plan.id, today.plusDays(1), QuranDailyState.PLANNED, reminder = "old-planned")
        val partial = entry(plan.id, today.plusDays(2), QuranDailyState.PARTIAL, completed = setOf(1), reminder = "partial-reminder")
        val completed = entry(plan.id, today.plusDays(3), QuranDailyState.COMPLETED, completed = setOf(1))
        val repository = InMemoryRepository(plan, listOf(planned, partial, completed))
        val calendar = FakeCalendar()
        val coordinator = QuranStudyCenterCoordinator(repository, calendar, corpus)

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
    fun missedReconciliationPreservesCompletedOrdinalsAndCancelsReminders() {
        val plan = plan()
        val planned = entry(plan.id, today.minusDays(3), QuranDailyState.PLANNED, reminder = "planned-reminder")
        val partial = entry(plan.id, today.minusDays(2), QuranDailyState.PARTIAL, completed = setOf(1, 2), reminder = "partial-reminder")
        val completed = entry(plan.id, today.minusDays(1), QuranDailyState.COMPLETED, completed = setOf(1, 2, 3))
        val repository = InMemoryRepository(plan, listOf(planned, partial, completed))
        val calendar = FakeCalendar()
        val coordinator = QuranStudyCenterCoordinator(repository, calendar, corpus)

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

    private fun plan() = QuranStudyPlan(
        id = "stable-plan",
        title = "ورد",
        kind = QuranPlanKind.WIRD,
        target = QuranTargetRange(QuranTargetUnit.AYAH, 1),
        schedule = QuranScheduleRule(
            recurrence = QuranRecurrence.DAILY,
            startDate = today
        ),
        createdAtEpochMillis = 1L
    )

    private fun entry(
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

    private fun canonicalCorpus(): List<QuranAyah> = buildList {
        var ordinal = 1
        for (surah in 1..114) {
            val count = if (surah == 1) 7 else if (surah == 2) 286 else if (surah == 114) 6 else 55
            for (ayah in 1..count) {
                if (ordinal > 6_236) break
                add(QuranAyah(
                    surahNumber = surah,
                    ayahNumber = ayah,
                    text = "آية",
                    pageNumber = ((ordinal - 1) * 604 / 6_236) + 1,
                    juzNumber = ((ordinal - 1) * 30 / 6_236) + 1,
                    hizbQuarter = ((ordinal - 1) * 240 / 6_236) + 1
                ))
                ordinal++
            }
        }
        while (size < 6_236) {
            val ordinal = size + 1
            add(QuranAyah(
                surahNumber = 114,
                ayahNumber = size - 6_229,
                text = "آية",
                pageNumber = ((ordinal - 1) * 604 / 6_236) + 1,
                juzNumber = ((ordinal - 1) * 30 / 6_236) + 1,
                hizbQuarter = ((ordinal - 1) * 240 / 6_236) + 1
            ))
        }
    }

    private class FakeCalendar : QuranCalendarTimeHost {
        val cancelled = mutableListOf<String>()
        override fun operationalDate(epochMillis: Long) = LocalDate.of(2027, 1, 2)
        override fun zoneId() = "UTC"
        override suspend fun scheduleReminder(plan: QuranStudyPlan, date: LocalDate) = "reminder-$date"
        override suspend fun cancelReminder(reminderId: String) { cancelled += reminderId }
    }

    private class InMemoryRepository(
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
