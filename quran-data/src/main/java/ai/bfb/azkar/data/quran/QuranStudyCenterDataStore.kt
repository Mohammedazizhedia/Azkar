package ai.bfb.azkar.data.quran

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import ai.bfb.azkar.domain.quran.*
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.serializer
import kotlinx.serialization.json.Json

/**
 * Durable, atomic local store for Quran study centers.
 *
 * Each host must pass a distinct namespace. Azkar passes its own namespace and continues to
 * provide its existing calendar/plan/reminder adapter; standalone passes a separate namespace.
 * No account, network, cloud sync or automatic recording upload is used here.
 */
class QuranStudyCenterDataStore(
    context: Context,
    storageNamespace: String
) : QuranStudyCenterRepository {
    private val appContext = context.applicationContext
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }
    private val store: DataStore<Preferences>

    init {
        require(storageNamespace.matches(Regex("^[a-z0-9_-]{1,48}$"))) {
            "Quran center storage namespace must be a stable lowercase identifier."
        }
        val storageFile = File(appContext.filesDir, "quran-centers-$storageNamespace.preferences_pb")
        val registryKey = storageFile.absolutePath
        store = stores.computeIfAbsent(registryKey) {
            PreferenceDataStoreFactory.create(
                scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
                produceFile = { storageFile }
            )
        }
    }

    override suspend fun plans(includeArchived: Boolean): List<QuranStudyPlan> {
        val savedPlans: List<QuranStudyPlan> = readList<QuranStudyPlan>(PLANS)
        return savedPlans.filter { plan: QuranStudyPlan ->
            includeArchived || plan.status != QuranPlanStatus.ARCHIVED
        }
    }

    override suspend fun savePlan(plan: QuranStudyPlan) {
        updateList<QuranStudyPlan>(PLANS) { old ->
            old.filterNot { it.id == plan.id } + plan
        }
    }

    override suspend fun updatePlanStatus(planId: String, status: QuranPlanStatus, updatedAtEpochMillis: Long) {
        require(planId.isNotBlank() && updatedAtEpochMillis > 0)
        updateList<QuranStudyPlan>(PLANS) { old ->
            require(old.any { it.id == planId }) { "خطة القرآن غير موجودة." }
            old.map { plan ->
                if (plan.id == planId) plan.copy(status = status, updatedAtEpochMillis = updatedAtEpochMillis)
                else plan
            }
        }
    }

    override suspend fun deletePlan(planId: String) {
        require(planId.isNotBlank())
        store.edit { preferences ->
            val plans = decode<QuranStudyPlan>(preferences[PLANS])
            val entries = decode<QuranDailyPlanEntry>(preferences[DAILY_ENTRIES])
            val sessions = decode<QuranMemorizationSession>(preferences[MEMORIZATION_SESSIONS])
            val events = decode<QuranReadingEvent>(preferences[READING_EVENTS])
            preferences[PLANS] = json.encodeToString(ListSerializer(serializer<QuranStudyPlan>()), plans.filterNot { it.id == planId })
            preferences[DAILY_ENTRIES] = json.encodeToString(ListSerializer(serializer<QuranDailyPlanEntry>()), entries.filterNot { it.planId == planId })
            preferences[MEMORIZATION_SESSIONS] = json.encodeToString(ListSerializer(serializer<QuranMemorizationSession>()), sessions.filterNot { it.planId == planId })
            preferences[READING_EVENTS] = json.encodeToString(ListSerializer(serializer<QuranReadingEvent>()), events.map { it.copy(assignedPlanIds = it.assignedPlanIds - planId) })
        }
    }

    override suspend fun readingEvents(fromEpochMillis: Long, throughEpochMillis: Long): List<QuranReadingEvent> {
        require(fromEpochMillis >= 0 && throughEpochMillis >= fromEpochMillis)
        return readList<QuranReadingEvent>(READING_EVENTS)
            .filter { it.completedAtEpochMillis in fromEpochMillis..throughEpochMillis }
            .sortedBy { it.completedAtEpochMillis }
    }

    override suspend fun appendReadingEvent(event: QuranReadingEvent): Boolean {
        var inserted = false
        updateList<QuranReadingEvent>(READING_EVENTS) { old ->
            if (old.any { it.id == event.id }) old
            else {
                inserted = true
                old + event
            }
        }
        return inserted
    }

    override suspend fun dailyEntries(
        planId: String,
        from: java.time.LocalDate,
        through: java.time.LocalDate
    ): List<QuranDailyPlanEntry> {
        require(planId.isNotBlank() && !through.isBefore(from))
        return readList<QuranDailyPlanEntry>(DAILY_ENTRIES)
            .filter { it.planId == planId && !it.date.isBefore(from) && !it.date.isAfter(through) }
            .sortedBy { it.date }
    }

    override suspend fun saveDailyEntry(entry: QuranDailyPlanEntry) {
        updateList<QuranDailyPlanEntry>(DAILY_ENTRIES) { old ->
            old.filterNot { it.planId == entry.planId && it.date == entry.date } + entry
        }
    }

    override suspend fun removePlannedDailyEntries(planId: String, from: java.time.LocalDate): List<QuranDailyPlanEntry> {
        require(planId.isNotBlank())
        var removed = emptyList<QuranDailyPlanEntry>()
        updateList<QuranDailyPlanEntry>(DAILY_ENTRIES) { old ->
            removed = old.filter { it.planId == planId && !it.date.isBefore(from) && it.state == QuranDailyState.PLANNED }
            old.filterNot { it in removed }
        }
        return removed
    }

    override suspend fun memorizationSessions(planId: String): List<QuranMemorizationSession> {
        require(planId.isNotBlank())
        return readList<QuranMemorizationSession>(MEMORIZATION_SESSIONS)
            .filter { it.planId == planId }
            .sortedByDescending { it.startedAtEpochMillis }
    }

    override suspend fun saveMemorizationSession(session: QuranMemorizationSession) {
        updateList<QuranMemorizationSession>(MEMORIZATION_SESSIONS) { old ->
            old.filterNot { it.id == session.id } + session
        }
    }

    override suspend fun deleteMemorizationSession(sessionId: String) {
        require(sessionId.isNotBlank())
        updateList<QuranMemorizationSession>(MEMORIZATION_SESSIONS) { old ->
            old.filterNot { it.id == sessionId }
        }
    }

    override suspend fun mastery(): List<QuranHifzMastery> =
        readList<QuranHifzMastery>(MASTERY).sortedWith(
            compareBy<QuranHifzMastery> { it.nextReviewAtEpochMillis ?: Long.MAX_VALUE }
                .thenBy { it.masteryPercent }
        )

    override suspend fun saveMastery(item: QuranHifzMastery) {
        updateList<QuranHifzMastery>(MASTERY) { old ->
            old.filterNot { it.reference == item.reference } + item
        }
    }

    override suspend fun tasmeeAttempts(limit: Int): List<QuranTasmeeAttempt> {
        require(limit in 1..1_000)
        return readList<QuranTasmeeAttempt>(TASMEE_ATTEMPTS)
            .sortedByDescending { it.createdAtEpochMillis }
            .take(limit)
    }

    override suspend fun tasmeeAttemptCount(): Int = readList<QuranTasmeeAttempt>(TASMEE_ATTEMPTS).size

    override suspend fun saveTasmeeAttempt(attempt: QuranTasmeeAttempt) {
        updateList<QuranTasmeeAttempt>(TASMEE_ATTEMPTS) { old ->
            old.filterNot { it.id == attempt.id } + attempt
        }
    }

    /** Removes the attempt's private metadata. The host deletes the actual file/URI first. */
    override suspend fun deleteTasmeeRecording(attemptId: String) {
        require(attemptId.isNotBlank())
        updateList<QuranTasmeeAttempt>(TASMEE_ATTEMPTS) { old ->
            old.filterNot { it.id == attemptId }
        }
    }

    override suspend fun topics(query: String): List<QuranTopic> {
        val normalized = query.trim()
        return readList<QuranTopic>(TOPICS)
            .filter { normalized.isBlank() ||
                it.title.contains(normalized, ignoreCase = true) ||
                it.description.contains(normalized, ignoreCase = true) ||
                it.tags.any { tag -> tag.contains(normalized, ignoreCase = true) }
            }
            .sortedBy { it.title }
    }

    override suspend fun saveTopic(topic: QuranTopic) {
        updateList<QuranTopic>(TOPICS) { old -> old.filterNot { it.id == topic.id } + topic }
    }

    suspend fun deleteTopic(topicId: String) {
        require(topicId.isNotBlank())
        store.edit { preferences ->
            val topics = decode<QuranTopic>(preferences[TOPICS])
            val links = decode<QuranTopicAyahLink>(preferences[TOPIC_LINKS])
            preferences[TOPICS] = json.encodeToString(ListSerializer(serializer<QuranTopic>()), topics.filterNot { it.id == topicId })
            preferences[TOPIC_LINKS] = json.encodeToString(ListSerializer(serializer<QuranTopicAyahLink>()), links.filterNot { it.topicId == topicId })
        }
    }

    override suspend fun topicLinks(topicId: String): List<QuranTopicAyahLink> {
        require(topicId.isNotBlank())
        return readList<QuranTopicAyahLink>(TOPIC_LINKS).filter { it.topicId == topicId }
    }

    override suspend fun replaceTopicLinks(topicId: String, links: List<QuranTopicAyahLink>) {
        require(topicId.isNotBlank() && links.all { it.topicId == topicId })
        updateList<QuranTopicAyahLink>(TOPIC_LINKS) { old ->
            old.filterNot { it.topicId == topicId } + links.distinctBy { it.reference }
        }
    }

    override suspend fun collections(): List<QuranStudyCollection> =
        readList<QuranStudyCollection>(COLLECTIONS).sortedBy { it.title }

    override suspend fun saveCollection(collection: QuranStudyCollection) {
        updateList<QuranStudyCollection>(COLLECTIONS) { old ->
            old.filterNot { it.id == collection.id } + collection
        }
    }

    override suspend fun deleteCollection(collectionId: String) {
        require(collectionId.isNotBlank())
        updateList<QuranStudyCollection>(COLLECTIONS) { old ->
            old.filterNot { it.id == collectionId }
        }
    }

    private inline fun <reified T> decode(raw: String?): List<T> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { json.decodeFromString(ListSerializer(serializer<T>()), raw) }
            .getOrElse { throw IllegalStateException("تعذر قراءة بيانات مركز القرآن بأمان؛ لم يتم استبدال البيانات.", it) }
    }

    private suspend inline fun <reified T> readList(key: Preferences.Key<String>): List<T> =
        decode<T>(store.data.first()[key])

    private suspend inline fun <reified T> updateList(
        key: Preferences.Key<String>,
        crossinline transform: (List<T>) -> List<T>
    ) {
        store.edit { preferences ->
            val old = decode<T>(preferences[key])
            preferences[key] = json.encodeToString(ListSerializer(serializer<T>()), transform(old))
        }
    }

    private companion object {
        val stores = ConcurrentHashMap<String, DataStore<Preferences>>()
        val PLANS = stringPreferencesKey("plans_v1")
        val READING_EVENTS = stringPreferencesKey("reading_events_v1")
        val DAILY_ENTRIES = stringPreferencesKey("daily_entries_v1")
        val MEMORIZATION_SESSIONS = stringPreferencesKey("memorization_sessions_v1")
        val MASTERY = stringPreferencesKey("hifz_mastery_v1")
        val TASMEE_ATTEMPTS = stringPreferencesKey("tasmee_attempts_v1")
        val TOPICS = stringPreferencesKey("topics_v1")
        val TOPIC_LINKS = stringPreferencesKey("topic_links_v1")
        val COLLECTIONS = stringPreferencesKey("study_collections_v1")
    }
}
