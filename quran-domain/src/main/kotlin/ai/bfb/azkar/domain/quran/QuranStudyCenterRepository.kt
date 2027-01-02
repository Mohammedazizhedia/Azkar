package ai.bfb.azkar.domain.quran

import java.time.LocalDate

/**
 * Persistence boundary for the Quran centers. Implementations are host-owned:
 * Azkar maps dates/reminders to its existing plan services; standalone owns its own store.
 */
interface QuranStudyCenterRepository {
    suspend fun plans(includeArchived: Boolean = false): List<QuranStudyPlan>
    suspend fun savePlan(plan: QuranStudyPlan)
    suspend fun updatePlanStatus(planId: String, status: QuranPlanStatus, updatedAtEpochMillis: Long)
    suspend fun deletePlan(planId: String)

    suspend fun readingEvents(fromEpochMillis: Long, throughEpochMillis: Long): List<QuranReadingEvent>
    suspend fun appendReadingEvent(event: QuranReadingEvent): Boolean
    suspend fun dailyEntries(planId: String, from: LocalDate, through: LocalDate): List<QuranDailyPlanEntry>
    suspend fun saveDailyEntry(entry: QuranDailyPlanEntry)
    /** Removes only unstarted planned entries from a date onward; partial/completed history is preserved. */
    suspend fun removePlannedDailyEntries(planId: String, from: LocalDate): List<QuranDailyPlanEntry>

    suspend fun memorizationSessions(planId: String): List<QuranMemorizationSession>
    suspend fun saveMemorizationSession(session: QuranMemorizationSession)
    suspend fun deleteMemorizationSession(sessionId: String)

    suspend fun mastery(): List<QuranHifzMastery>
    suspend fun saveMastery(item: QuranHifzMastery)
    suspend fun tasmeeAttempts(limit: Int = 100): List<QuranTasmeeAttempt>
    /** Exact total across the complete local history, independent of the recent-attempt list limit. */
    suspend fun tasmeeAttemptCount(): Int = tasmeeAttempts(limit = 1_000).size
    suspend fun saveTasmeeAttempt(attempt: QuranTasmeeAttempt)
    suspend fun deleteTasmeeRecording(attemptId: String)

    suspend fun topics(query: String = ""): List<QuranTopic>
    suspend fun saveTopic(topic: QuranTopic)
    suspend fun topicLinks(topicId: String): List<QuranTopicAyahLink>
    suspend fun replaceTopicLinks(topicId: String, links: List<QuranTopicAyahLink>)
    suspend fun collections(): List<QuranStudyCollection>
    suspend fun saveCollection(collection: QuranStudyCollection)
    suspend fun deleteCollection(collectionId: String)
}

/** Host-provided calendar/time/notification services; no Quran-owned clock is allowed in Azkar. */
interface QuranCalendarTimeHost {
    fun operationalDate(epochMillis: Long): LocalDate
    fun zoneId(): String
    suspend fun scheduleReminder(plan: QuranStudyPlan, date: LocalDate): String?
    suspend fun cancelReminder(reminderId: String)
}
