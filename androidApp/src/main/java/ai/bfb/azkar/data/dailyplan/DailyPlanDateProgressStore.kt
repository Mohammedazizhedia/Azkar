package ai.bfb.azkar.data.dailyplan

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.dailyplan.LegacyDailyPlanTaskProgress
import ai.bfb.azkar.domain.dailyplan.LegacyQuranPageProgress
import ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/** V2 Quran progress owned by one projected placement, not only by its source task ID. */
data class ProjectedQuranPageProgress(
    val projectionId: String,
    val sourceItemId: String,
    val firstPage: Int,
    val lastPage: Int,
    val visitedPages: Set<Int>
) {
    init {
        require(projectionId.isNotBlank())
        require(sourceItemId.isNotBlank())
        require(firstPage in 1..604 && lastPage in firstPage..604)
        require(visitedPages.all { it in firstPage..lastPage })
    }

    val isComplete: Boolean
        get() = visitedPages.size == lastPage - firstPage + 1
}

/** Complete date-scoped progress payload read back from an inert migration stage. */
data class DailyPlanStagedProgressSnapshot(
    val quranPageProgress: List<LegacyQuranPageProgress>,
    val taskProgress: Map<String, LegacyDailyPlanTaskProgress>,
    val projectedQuranPageProgress: Map<String, ProjectedQuranPageProgress> = emptyMap(),
    val prayerDay: PrayerAccountabilityDay? = null
)

/**
 * Date-scoped V2 progress staging storage.
 *
 * Legacy Quran page progress remains readable under its original task identity.
 * V2 Quran progress is stored separately by projectionId, so two projections of
 * one source item cannot overwrite each other's visited-page state.
 */
class DailyPlanDateProgressStore(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE),
    private val closureStore: DailyPlanClosureStore = DailyPlanClosureStore(context.applicationContext)
) {
    fun loadQuranPageProgress(date: LocalDate): List<LegacyQuranPageProgress> =
        DailyPlanMutationLock.withLock { loadSnapshot(date).quranPageProgress }

    fun loadProjectedQuranPageProgress(date: LocalDate): Map<String, ProjectedQuranPageProgress> =
        DailyPlanMutationLock.withLock { loadSnapshot(date).projectedQuranPageProgress }

    fun loadTaskProgress(date: LocalDate): Map<String, LegacyDailyPlanTaskProgress> =
        DailyPlanMutationLock.withLock { loadSnapshot(date).taskProgress }

    /** Complete V2 date-progress read model used only while composing a closure snapshot. */
    fun loadForArchive(date: LocalDate): DailyPlanStagedProgressSnapshot =
        DailyPlanMutationLock.withLock {
            val snapshot = loadSnapshot(date)
            DailyPlanStagedProgressSnapshot(
                quranPageProgress = snapshot.quranPageProgress,
                taskProgress = snapshot.taskProgress,
                projectedQuranPageProgress = snapshot.projectedQuranPageProgress
            )
        }

    /** Stable, schema-tagged JSON copy for the immutable archive. */
    fun archiveJson(date: LocalDate): String = DailyPlanMutationLock.withLock {
        encodeSnapshot(date, loadSnapshot(date))
    }

    /**
     * Records one visited page for a V2 projected Quran item.
     * The projection identity and resolved page range are immutable once created.
     */
    fun recordProjectedQuranPage(
        date: LocalDate,
        projectionId: String,
        sourceItemId: String,
        page: Int,
        firstPage: Int,
        lastPage: Int
    ): ProjectedQuranPageProgress {
        require(projectionId.isNotBlank()) { "Quran projection ID must not be blank." }
        require(sourceItemId.isNotBlank()) { "Quran source item ID must not be blank." }
        require(firstPage in 1..604 && lastPage in firstPage..604)
        require(page in firstPage..lastPage) { "Visited page is outside the resolved Quran target." }
        return DailyPlanMutationLock.withLock {
            closureStore.withOpenDate(date) {
                val current = loadSnapshot(date)
                val existing = current.projectedQuranPageProgress[projectionId]
                if (existing != null) {
                    require(existing.sourceItemId == sourceItemId &&
                        existing.firstPage == firstPage && existing.lastPage == lastPage
                    ) { "Quran projection identity cannot be reused for a different source or page range." }
                }
                val next = (existing ?: ProjectedQuranPageProgress(
                    projectionId, sourceItemId, firstPage, lastPage, emptySet()
                )).copy(visitedPages = (existing?.visitedPages.orEmpty() + page))
                writeSnapshot(
                    date,
                    current.copy(projectedQuranPageProgress = current.projectedQuranPageProgress + (projectionId to next))
                )
                next
            }
        }
    }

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
     * Records bounded numeric progress for a typed V2 goal (for example, completed rak'ahs).
     * Completion is derived from the target, and the write is scoped to an open operational date.
     */
    fun setTaskProgress(date: LocalDate, taskId: String, completedUnits: Int, targetUnits: Int): LegacyDailyPlanTaskProgress {
        require(taskId.isNotBlank()) { "Task progress ID must not be blank." }
        require(targetUnits > 0) { "Task progress target must be positive." }
        require(completedUnits in 0..targetUnits) { "Completed units must be within the task target." }
        return DailyPlanMutationLock.withLock {
            closureStore.withOpenDate(date) {
                val current = loadSnapshot(date)
                val existing = current.taskProgress[taskId] ?: LegacyDailyPlanTaskProgress()
                val next = existing.copy(taskCompleted = completedUnits == targetUnits, completedUnits = completedUnits)
                writeSnapshot(date, current.copy(taskProgress = current.taskProgress + (taskId to next)))
                next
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

    /** Explicit staging write; preserves both Quran ledgers and refuses closed dates. */
    fun saveTaskProgress(
        date: LocalDate,
        values: Map<String, LegacyDailyPlanTaskProgress>
    ) {
        require(values.keys.none(String::isBlank)) { "Task progress IDs must not be blank." }
        values.forEach { (taskId, progress) ->
            require(progress.completedDhikrIds.none(String::isBlank)) {
                "Completed Dhikr IDs must not be blank for task $taskId."
            }
            require(progress.completedUnits >= 0) { "Completed units must not be negative for task $taskId." }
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
            val expected = DateProgressSnapshot(
                quranPageProgress = quranValues.sortedBy { it.taskId },
                taskProgress = values.toSortedMap()
            )
            val staged = encodeSnapshot(date, expected)
            val key = "migration_stage_progress_${migrationId}_${date}"
            val existing = preferences.getString(key, null)
            if (existing != null) {
                // Schema upgrades must not make a byte-compatible retry look like a changed payload.
                check(decodeSnapshot(date, existing) == expected) { "Migration stage payload changed." }
            } else {
                check(preferences.edit().putString(key, staged).commit()) { "Unable to stage migration progress." }
            }
        }
    }

    fun loadStagedMigrationProgress(migrationId: String, date: LocalDate): Map<String, LegacyDailyPlanTaskProgress>? =
        loadStagedMigrationProgressSnapshot(migrationId, date)?.taskProgress

    /** Reads both legacy and V2 Quran progress so verification cannot silently omit either ledger. */
    fun loadStagedMigrationProgressSnapshot(
        migrationId: String,
        date: LocalDate
    ): DailyPlanStagedProgressSnapshot? {
        require(migrationId.matches(Regex("[a-f0-9]{64}"))) { "Invalid migration ID." }
        return DailyPlanMutationLock.withLock {
            val raw = preferences.getString("migration_stage_progress_${migrationId}_${date}", null)
                ?: return@withLock null
            val snapshot = decodeSnapshot(date, raw)
            DailyPlanStagedProgressSnapshot(
                snapshot.quranPageProgress,
                snapshot.taskProgress,
                snapshot.projectedQuranPageProgress
            )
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
            PREVIOUS_SCHEMA_VERSION -> DateProgressSnapshot(
                decodeQuran(root.getJSONArray("quranPageProgress")),
                decodeTaskProgress(root.getJSONArray("taskProgress"))
            )
            PROJECTED_QURAN_SCHEMA_VERSION -> DateProgressSnapshot(
                decodeQuran(root.getJSONArray("quranPageProgress")),
                decodeTaskProgress(root.getJSONArray("taskProgress")),
                decodeProjectedQuran(root.getJSONArray("projectedQuranPageProgress"))
            )
            SCHEMA_VERSION -> DateProgressSnapshot(
                decodeQuran(root.getJSONArray("quranPageProgress")),
                decodeTaskProgress(root.getJSONArray("taskProgress")),
                decodeProjectedQuran(root.getJSONArray("projectedQuranPageProgress"))
            )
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
                completedDhikrIds = completedIds.toSet(),
                completedUnits = item.optInt("completedUnits", 0)
            )
        }
        return values.toSortedMap()
    }

    private fun decodeProjectedQuran(array: JSONArray): Map<String, ProjectedQuranPageProgress> {
        val values = linkedMapOf<String, ProjectedQuranPageProgress>()
        for (index in 0 until array.length()) {
            val item = array.getJSONObject(index)
            val projectionId = item.getString("projectionId")
            require(projectionId.isNotBlank() && projectionId !in values) {
                "Blank or duplicate projected Quran progress identity."
            }
            val visited = item.getJSONArray("visitedPages")
            val pages = (0 until visited.length()).map { visited.getInt(it) }
            require(pages.distinct().size == pages.size) { "Duplicate projected Quran visited pages." }
            values[projectionId] = ProjectedQuranPageProgress(
                projectionId = projectionId,
                sourceItemId = item.getString("sourceItemId"),
                firstPage = item.getInt("firstPage"),
                lastPage = item.getInt("lastPage"),
                visitedPages = pages.toSet()
            )
        }
        return values.toSortedMap()
    }

    private fun writeSnapshot(date: LocalDate, snapshot: DateProgressSnapshot) {
        val encoded = encodeSnapshot(date, snapshot)
        check(preferences.edit().putString(date.toString(), encoded).commit()) {
            "تعذر حفظ تقدم الخطة لتاريخ $date"
        }
        val rawReadBack = preferences.getString(date.toString(), null)
            ?: error("اختفى سجل تقدم الخطة بعد الحفظ.")
        val readBack = decodeSnapshot(date, rawReadBack)
        check(readBack == snapshot) {
            "تقدم الخطة بعد الحفظ لا يطابق البيانات المطلوبة؛ لم نعتبر العملية ناجحة."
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
                    .put("completedDhikrIds", JSONArray().apply { progress.completedDhikrIds.sorted().forEach { put(it) } })
                    .put("completedUnits", progress.completedUnits))
            }
        }
        val projectedQuran = JSONArray().apply {
            snapshot.projectedQuranPageProgress.toSortedMap().forEach { (projectionId, progress) ->
                put(JSONObject().put("projectionId", projectionId).put("sourceItemId", progress.sourceItemId)
                    .put("firstPage", progress.firstPage).put("lastPage", progress.lastPage)
                    .put("visitedPages", JSONArray().apply { progress.visitedPages.sorted().forEach { put(it) } }))
            }
        }
        return JSONObject().put("schemaVersion", SCHEMA_VERSION).put("date", date.toString())
            .put("quranPageProgress", quran).put("taskProgress", tasks)
            .put("projectedQuranPageProgress", projectedQuran).toString()
    }

    private data class DateProgressSnapshot(
        val quranPageProgress: List<LegacyQuranPageProgress> = emptyList(),
        val taskProgress: Map<String, LegacyDailyPlanTaskProgress> = emptyMap(),
        val projectedQuranPageProgress: Map<String, ProjectedQuranPageProgress> = emptyMap()
    )

    private companion object {
        const val PREFERENCES_NAME = "azkar_daily_plan_date_progress_v1"
        const val LEGACY_SCHEMA_VERSION = 1
        const val PREVIOUS_SCHEMA_VERSION = 2
        const val PROJECTED_QURAN_SCHEMA_VERSION = 3
        const val SCHEMA_VERSION = 4
    }
}
