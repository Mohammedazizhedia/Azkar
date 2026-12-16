package ai.bfb.azkar.data.dailyplan

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.dailyplan.LegacyDailyPlanTaskProgress
import ai.bfb.azkar.domain.dailyplan.LegacyQuranPageProgress
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/** Complete date-scoped progress payload read back from an inert migration stage. */
data class DailyPlanStagedProgressSnapshot(
    val quranPageProgress: List<LegacyQuranPageProgress>,
    val taskProgress: Map<String, LegacyDailyPlanTaskProgress>
)

/**
 * Date-scoped V2 progress staging storage.
 *
 * Quran page progress and legacy task completion share one versioned record so
 * independent updates cannot erase each other's state. V1 schema-1 Quran-only
 * records remain readable and are upgraded only when an explicit write occurs.
 */
class DailyPlanDateProgressStore(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE),
    private val closureStore: DailyPlanClosureStore = DailyPlanClosureStore(context.applicationContext)
) {
    fun loadQuranPageProgress(date: LocalDate): List<LegacyQuranPageProgress> =
        DailyPlanMutationLock.withLock { loadSnapshot(date).quranPageProgress }

    fun loadTaskProgress(date: LocalDate): Map<String, LegacyDailyPlanTaskProgress> =
        DailyPlanMutationLock.withLock { loadSnapshot(date).taskProgress }

    /**
     * V2-native exact task completion mutation.
     * Uses the date-scoped ledger and the shared closure lock; repeated writes are idempotent.
     */
    fun setTaskCompleted(date: LocalDate, taskId: String, completed: Boolean) {
        require(taskId.isNotBlank()) { "Task progress ID must not be blank." }
        DailyPlanMutationLock.withLock {
            closureStore.withOpenDate(date) {
                val current = loadSnapshot(date)
                val existing = current.taskProgress[taskId] ?: LegacyDailyPlanTaskProgress()
                writeSnapshot(
                    date,
                    current.copy(taskProgress = current.taskProgress + (taskId to existing.copy(taskCompleted = completed)))
                )
            }
        }
    }

    /**
     * V2-native exact Dhikr-member completion mutation.
     * Unchecking a member also clears its parent task-completed flag; checking is idempotent.
     */
    fun setDhikrMemberCompleted(date: LocalDate, taskId: String, dhikrId: String, completed: Boolean) {
        require(taskId.isNotBlank()) { "Task progress ID must not be blank." }
        require(dhikrId.isNotBlank()) { "Dhikr progress ID must not be blank." }
        DailyPlanMutationLock.withLock {
            closureStore.withOpenDate(date) {
                val current = loadSnapshot(date)
                val existing = current.taskProgress[taskId] ?: LegacyDailyPlanTaskProgress()
                val members = existing.completedDhikrIds.toMutableSet()
                if (completed) members += dhikrId else members -= dhikrId
                val next = existing.copy(
                    taskCompleted = existing.taskCompleted && completed,
                    completedDhikrIds = members
                )
                writeSnapshot(date, current.copy(taskProgress = current.taskProgress + (taskId to next)))
            }
        }
    }

    /** Explicit staging write; preserves task completion and refuses closed dates. */
    fun saveQuranPageProgress(date: LocalDate, values: List<LegacyQuranPageProgress>) {
        require(values.map { it.taskId }.distinct().size == values.size) {
            "Duplicate Quran task IDs in date progress"
        }
        DailyPlanMutationLock.withLock {
            closureStore.withOpenDate(date) {
                val current = loadSnapshot(date)
                writeSnapshot(date, current.copy(quranPageProgress = values.sortedBy { it.taskId }))
            }
        }
    }

    /** Explicit staging write; preserves Quran pages and refuses closed dates. */
    fun saveTaskProgress(
        date: LocalDate,
        values: Map<String, LegacyDailyPlanTaskProgress>
    ) {
        require(values.keys.none(String::isBlank)) { "Task progress IDs must not be blank." }
        values.forEach { (taskId, progress) ->
            require(progress.completedDhikrIds.none(String::isBlank)) {
                "Completed Dhikr IDs must not be blank for task $taskId."
            }
        }
        DailyPlanMutationLock.withLock {
            closureStore.withOpenDate(date) {
                val current = loadSnapshot(date)
                writeSnapshot(date, current.copy(taskProgress = values.toSortedMap()))
            }
        }
    }

    fun rawDate(date: LocalDate): String? =
        DailyPlanMutationLock.withLock { preferences.getString(date.toString(), null) }

    /** Stores a retry-safe inert snapshot under a migration-only key. */
    fun stageMigrationProgress(migrationId: String, date: LocalDate, quranValues: List<LegacyQuranPageProgress>, values: Map<String, LegacyDailyPlanTaskProgress>) {
        require(migrationId.matches(Regex("[a-f0-9]{64}"))) { "Invalid migration ID." }
        require(quranValues.map { it.taskId }.distinct().size == quranValues.size)
        require(values.keys.none(String::isBlank))
        values.forEach { (id, value) -> require(value.completedDhikrIds.none(String::isBlank)) }
        DailyPlanMutationLock.withLock {
            val staged = encodeSnapshot(date, DateProgressSnapshot(quranValues.sortedBy { it.taskId }, values.toSortedMap()))
            val key = "migration_stage_progress_${migrationId}_${date}"
            val existing = preferences.getString(key, null)
            if (existing != null) check(existing == staged) { "Migration stage payload changed." }
            else check(preferences.edit().putString(key, staged).commit()) { "Unable to stage migration progress." }
        }
    }

    fun loadStagedMigrationProgress(migrationId: String, date: LocalDate): Map<String, LegacyDailyPlanTaskProgress>? =
        loadStagedMigrationProgressSnapshot(migrationId, date)?.taskProgress

    /** Reads both ledgers so verification cannot silently omit Quran progress. */
    fun loadStagedMigrationProgressSnapshot(
        migrationId: String,
        date: LocalDate
    ): DailyPlanStagedProgressSnapshot? {
        require(migrationId.matches(Regex("[a-f0-9]{64}"))) { "Invalid migration ID." }
        return DailyPlanMutationLock.withLock {
            val raw = preferences.getString("migration_stage_progress_${migrationId}_${date}", null)
                ?: return@withLock null
            val snapshot = decodeSnapshot(date, raw)
            DailyPlanStagedProgressSnapshot(snapshot.quranPageProgress, snapshot.taskProgress)
        }
    }

    fun removeStagedMigrationProgress(migrationId: String, date: LocalDate) {
        require(migrationId.matches(Regex("[a-f0-9]{64}"))) { "Invalid migration ID." }
        DailyPlanMutationLock.withLock {
            check(preferences.edit().remove("migration_stage_progress_${migrationId}_${date}").commit())
        }
    }

    private fun loadSnapshot(date: LocalDate): DateProgressSnapshot {
        val raw = preferences.getString(date.toString(), null) ?: return DateProgressSnapshot()
        return decodeSnapshot(date, raw)
    }

    private fun decodeSnapshot(date: LocalDate, raw: String): DateProgressSnapshot = try {
        val root = JSONObject(raw)
        require(root.getString("date") == date.toString()) { "Stored date-progress date does not match its key." }
        when (root.getInt("schemaVersion")) {
            LEGACY_SCHEMA_VERSION -> DateProgressSnapshot(decodeQuran(root.getJSONArray("quranPageProgress")), emptyMap())
            SCHEMA_VERSION -> DateProgressSnapshot(decodeQuran(root.getJSONArray("quranPageProgress")), decodeTaskProgress(root.getJSONArray("taskProgress")))
            else -> error("Unsupported daily-plan date progress schema")
        }
    } catch (failure: Exception) {
        throw IllegalStateException("تعذر قراءة تقدم الخطة لتاريخ $date؛ لم نستبدل البيانات الأصلية.", failure)
    }

    private fun decodeQuran(array: JSONArray): List<LegacyQuranPageProgress> {
        val values = (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            val visited = item.getJSONArray("visitedPages")
            val pages = (0 until visited.length()).map { visited.getInt(it) }
            require(pages.distinct().size == pages.size) { "Duplicate visited Quran pages." }
            LegacyQuranPageProgress(
                taskId = item.getString("taskId"),
                firstPage = item.getInt("firstPage"),
                lastPage = item.getInt("lastPage"),
                visitedPages = pages.toSet()
            )
        }
        require(values.map { it.taskId }.distinct().size == values.size) {
            "Duplicate Quran task IDs in date progress"
        }
        return values
    }

    private fun decodeTaskProgress(array: JSONArray): Map<String, LegacyDailyPlanTaskProgress> {
        val values = linkedMapOf<String, LegacyDailyPlanTaskProgress>()
        for (index in 0 until array.length()) {
            val item = array.getJSONObject(index)
            val taskId = item.getString("taskId")
            require(taskId.isNotBlank() && taskId !in values) {
                "Blank or duplicate task ID in date progress."
            }
            val ids = item.getJSONArray("completedDhikrIds")
            val completedIds = (0 until ids.length()).map { ids.getString(it) }
            require(completedIds.none(String::isBlank) && completedIds.distinct().size == completedIds.size) {
                "Blank or duplicate completed Dhikr ID for task $taskId."
            }
            values[taskId] = LegacyDailyPlanTaskProgress(
                taskCompleted = item.getBoolean("taskCompleted"),
                completedDhikrIds = completedIds.toSet()
            )
        }
        return values.toSortedMap()
    }

    private fun writeSnapshot(date: LocalDate, snapshot: DateProgressSnapshot) {
        val encoded = encodeSnapshot(date, snapshot)
        check(preferences.edit().putString(date.toString(), encoded).commit()) {
            "تعذر حفظ تقدم الخطة لتاريخ $date"
        }
    }

    private fun encodeSnapshot(date: LocalDate, snapshot: DateProgressSnapshot): String {
        val quran = JSONArray().apply {
            snapshot.quranPageProgress.sortedBy { it.taskId }.forEach { progress ->
                put(JSONObject().put("taskId", progress.taskId).put("firstPage", progress.firstPage)
                    .put("lastPage", progress.lastPage).put("visitedPages", JSONArray().apply { progress.visitedPages.sorted().forEach { put(it) } }))
            }
        }
        val tasks = JSONArray().apply {
            snapshot.taskProgress.toSortedMap().forEach { (taskId, progress) ->
                put(JSONObject().put("taskId", taskId).put("taskCompleted", progress.taskCompleted)
                    .put("completedDhikrIds", JSONArray().apply { progress.completedDhikrIds.sorted().forEach { put(it) } }))
            }
        }
        return JSONObject().put("schemaVersion", SCHEMA_VERSION).put("date", date.toString())
            .put("quranPageProgress", quran).put("taskProgress", tasks).toString()
    }

    private data class DateProgressSnapshot(
        val quranPageProgress: List<LegacyQuranPageProgress> = emptyList(),
        val taskProgress: Map<String, LegacyDailyPlanTaskProgress> = emptyMap()
    )

    private companion object {
        const val PREFERENCES_NAME = "azkar_daily_plan_date_progress_v1"
        const val LEGACY_SCHEMA_VERSION = 1
        const val SCHEMA_VERSION = 2
    }
}
