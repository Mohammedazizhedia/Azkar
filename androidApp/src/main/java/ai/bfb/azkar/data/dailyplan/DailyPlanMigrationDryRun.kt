package ai.bfb.azkar.data.dailyplan

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.dailyplan.LegacyDailyPlanTaskMapper
import ai.bfb.azkar.domain.dailyplan.LegacyDailyPlanTaskRecord
import ai.bfb.azkar.domain.dailyplan.LegacyQuranPageProgress
import ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.time.LocalDate

data class DailyPlanLegacyDatePayload(
    val tasks: List<LegacyDailyPlanTaskRecord>,
    val quranPageProgress: List<LegacyQuranPageProgress>,
    val prayerDay: PrayerAccountabilityDay? = null
)

data class DailyPlanDateMigrationDiagnostic(
    val date: LocalDate,
    val legacyTaskCount: Int,
    val mappedTaskCount: Int,
    val mappedTaskProgressCount: Int,
    val quranProgressCount: Int,
    val isClosed: Boolean,
    val sourceSha256: String,
    val errors: List<String>,
    val prayerRecordCount: Int = 0,
    val hasClosureSnapshot: Boolean = false
) {
    val isLosslesslyMappable: Boolean get() = errors.isEmpty() && mappedTaskCount == legacyTaskCount && mappedTaskProgressCount == legacyTaskCount
}

data class DailyPlanMigrationDryRunReport(
    val dates: List<DailyPlanDateMigrationDiagnostic>
) {
    val totalLegacyTasks: Int get() = dates.sumOf { it.legacyTaskCount }
    val totalMappedTasks: Int get() = dates.sumOf { it.mappedTaskCount }
    val totalMappedTaskProgress: Int get() = dates.sumOf { it.mappedTaskProgressCount }
    val datesWithErrors: Int get() = dates.count { it.errors.isNotEmpty() }
    val closedDates: Int get() = dates.count { it.isClosed }
    val isLosslesslyMappable: Boolean get() = dates.all { it.isLosslesslyMappable }
}

/**
 * Read-only inventory of the V1 date-keyed store. It never writes V1/V2 preferences,
 * never alters closure snapshots, and reports a stable SHA-256 per date for later parity.
 */
class DailyPlanMigrationDryRun(
    context: Context,
    private val legacyPreferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(LEGACY_PREFERENCES_NAME, Context.MODE_PRIVATE),
    private val closureStore: DailyPlanClosureStore = DailyPlanClosureStore(context.applicationContext),
    private val prayerPreferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PRAYER_PREFERENCES_NAME, Context.MODE_PRIVATE),
    private val closurePreferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(CLOSURE_PREFERENCES_NAME, Context.MODE_PRIVATE),
    private val applicationContext: Context = context.applicationContext
) {
    fun run(): DailyPlanMigrationDryRunReport {
        DailyPlanMutationLock.withLock {
        val all = legacyPreferences.all
        val dates = buildSet {
            all.keys.forEach { key ->
                when {
                    key.startsWith(QURAN_PROGRESS_PREFIX) -> parseDate(key.removePrefix(QURAN_PROGRESS_PREFIX))?.let(::add)
                    else -> parseDate(key)?.let(::add)
                }
            }
            prayerPreferences.all.keys.forEach { key ->
                if (key.startsWith(PRAYER_DAY_PREFIX)) parseDate(key.removePrefix(PRAYER_DAY_PREFIX))?.let(::add)
            }
            closurePreferences.all.keys.forEach { key ->
                if (key.startsWith(CLOSURE_DAY_PREFIX)) parseDate(key.removePrefix(CLOSURE_DAY_PREFIX))?.let(::add)
            }
        }.sorted()
        return DailyPlanMigrationDryRunReport(dates.map { date -> inspectDate(date, all) })
    
        }
    }

    /** Decodes the exact legacy date payload after the read-only dry run has accepted it. */
    fun readLegacyDatePayload(date: LocalDate): DailyPlanLegacyDatePayload =
        DailyPlanMutationLock.withLock {
            val planRaw = legacyPreferences.getString(date.toString(), null)
            val tasks = planRaw?.let { raw ->
                val array = JSONArray(raw)
                (0 until array.length()).map { index -> decodeTask(array.getJSONObject(index)) }
            }.orEmpty()
            val quranRaw = legacyPreferences.getString("$QURAN_PROGRESS_PREFIX$date", null)
            val quran = quranRaw?.let { raw ->
                val root = JSONObject(raw)
                val keys = root.keys().asSequence().toList().sorted()
                keys.map { taskId ->
                    val item = root.getJSONObject(taskId)
                    val first = item.getInt("first")
                    val last = item.getInt("last")
                    val pages = item.getJSONArray("visited")
                    LegacyQuranPageProgress(
                        taskId = taskId,
                        firstPage = first,
                        lastPage = last,
                        visitedPages = (0 until pages.length()).map { pages.getInt(it) }.also { visited ->
                            require(visited.distinct().size == visited.size) {
                                "Visited Quran pages must not contain duplicates."
                            }
                        }.toSet()
                    )
                }
            }.orEmpty()
            val prayerDay = if (prayerPreferences.contains("$PRAYER_DAY_PREFIX$date")) {
                prayerRepository().loadDay(date)
            } else null
            DailyPlanLegacyDatePayload(tasks, quran, prayerDay)
        }

    private fun inspectDate(date: LocalDate, all: Map<String, *>) : DailyPlanDateMigrationDiagnostic {
        val planRaw = all[date.toString()] as? String
        val quranRaw = all["$QURAN_PROGRESS_PREFIX$date"] as? String
        val errors = mutableListOf<String>()
        var taskCount = 0
        var mappedCount = 0
        var mappedProgressCount = 0
        var quranCount = 0
        var prayerCount = 0
        var hasClosure = false
        val prayerRaw = prayerPreferences.getString("$PRAYER_DAY_PREFIX$date", null)
        val closureRaw = closurePreferences.getString("$CLOSURE_DAY_PREFIX$date", null)

        if (planRaw != null) {
            try {
                val tasks = JSONArray(planRaw)
                taskCount = tasks.length()
                val seenTaskIds = mutableSetOf<String>()
                for (index in 0 until tasks.length()) {
                    try {
                        val record = decodeTask(tasks.getJSONObject(index))
                        require(seenTaskIds.add(record.id)) {
                            "Duplicate legacy task ID: ${record.id}"
                        }
                        LegacyDailyPlanTaskMapper.toPlanItem(record)
                        LegacyDailyPlanTaskMapper.toProgress(record)
                        mappedCount++
                        mappedProgressCount++
                    } catch (failure: Exception) {
                        errors += "task[$index]: ${failure.message ?: failure.javaClass.simpleName}"
                    }
                }
            } catch (failure: Exception) {
                errors += "plan-json: ${failure.message ?: failure.javaClass.simpleName}"
            }
        }

        if (quranRaw != null) {
            try {
                val root = JSONObject(quranRaw)
                val keys = root.keys()
                while (keys.hasNext()) {
                    val taskId = keys.next()
                    try {
                        require(taskId.isNotBlank()) { "Quran task ID is blank." }
                        val item = root.getJSONObject(taskId)
                        val firstPage = item.getInt("first")
                        val lastPage = item.getInt("last")
                        require(firstPage in 1..604 && lastPage in firstPage..604) {
                            "Quran page range must satisfy 1 <= first <= last <= 604."
                        }
                        val pages = item.getJSONArray("visited")
                        val visitedList = (0 until pages.length()).map { pages.getInt(it) }
                        require(visitedList.distinct().size == visitedList.size) {
                            "Visited Quran pages must not contain duplicates."
                        }
                        val visited = visitedList.toSet()
                        require(visited.all { it in firstPage..lastPage }) {
                            "Visited Quran pages must remain inside the stored task range."
                        }
                        LegacyQuranPageProgress(
                            taskId = taskId,
                            firstPage = firstPage,
                            lastPage = lastPage,
                            visitedPages = visited
                        )
                        quranCount++
                    } catch (failure: Exception) {
                        errors += "quran[$taskId]: ${failure.message ?: failure.javaClass.simpleName}"
                    }
                }
            } catch (failure: Exception) {
                errors += "quran-json: ${failure.message ?: failure.javaClass.simpleName}"
            }
        }

        if (prayerRaw != null) {
            try {
                val prayerDay = prayerRepository().loadDay(date)
                prayerCount = prayerDay.prayers.size
                require(prayerDay.prayers.map { it.prayer }.distinct().size == prayerDay.prayers.size) {
                    "Prayer records contain duplicate prayer identities."
                }
            } catch (failure: Exception) {
                errors += "prayer: ${failure.message ?: failure.javaClass.simpleName}"
            }
        }

        if (closureRaw != null) {
            try {
                val snapshot = closureStore.load(date)
                    ?: error("Closure record disappeared during inspection.")
                require(snapshot.planJson == (planRaw ?: "[]")) {
                    "Closed snapshot plan JSON differs from the date-keyed V1 plan."
                }
                validateClosureProgressSnapshot(date, snapshot.planJson, snapshot.progressSnapshotJson, prayerRaw, quranRaw)
                hasClosure = true
            } catch (failure: Exception) {
                errors += "closure: ${failure.message ?: failure.javaClass.simpleName}"
            }
        }

        val closed = try {
            closureStore.isClosed(date)
        } catch (failure: Exception) {
            errors += "closure-state: ${failure.message ?: failure.javaClass.simpleName}"
            true // Fail closed: unreadable closure state must never be treated as open.
        }
        val hashInput = buildString {
            append("date=").append(date).append('\n')
            append("plan=").append(planRaw ?: "<absent>").append('\n')
            append("quran=").append(quranRaw ?: "<absent>").append('\n')
            append("prayer=").append(prayerRaw ?: "<absent>").append('\n')
            append("closure=").append(closureRaw ?: "<absent>")
        }
        return DailyPlanDateMigrationDiagnostic(
            date = date,
            legacyTaskCount = taskCount,
            mappedTaskCount = mappedCount,
            mappedTaskProgressCount = mappedProgressCount,
            quranProgressCount = quranCount,
            isClosed = closed,
            sourceSha256 = sha256(hashInput),
            errors = errors,
            prayerRecordCount = prayerCount,
            hasClosureSnapshot = hasClosure
        )
    }

    private fun validateClosureProgressSnapshot(
        date: LocalDate,
        planRaw: String,
        raw: String,
        prayerRaw: String?,
        quranRaw: String?
    ) {
        val root = JSONObject(raw)
        require(root.optString("date") == date.toString()) {
            "Frozen progress date does not match the closure key."
        }
        require(root.optJSONArray("items") != null) { "Frozen task progress array is missing." }
        require(root.optJSONArray("dhikrCounters") != null) { "Frozen Dhikr counters array is missing." }
        require(root.optJSONArray("quranPageProgress") != null) { "Frozen Quran progress array is missing." }
        require(root.optJSONArray("implicitPrayerProgress") != null) { "Frozen prayer progress array is missing." }

        // Verify frozen task and Dhikr identities against the exact plan archived for this date.
        val legacyTasks = JSONArray(planRaw)
        val expectedTaskIds = linkedSetOf<String>()
        val expectedDhikrIds = linkedSetOf<String>()
        val expectedCanonicalIds = mutableMapOf<String, String?>()
        for (index in 0 until legacyTasks.length()) {
            val record = decodeTask(legacyTasks.getJSONObject(index))
            require(expectedTaskIds.add(record.id)) { "Closed plan contains duplicate task ID: ${record.id}." }
            LegacyDailyPlanTaskMapper.toPlanItem(record)
            expectedCanonicalIds[record.id] = record.dhikrId
            expectedDhikrIds += record.dhikrIds.ifEmpty { listOfNotNull(record.dhikrId) }
        }
        val frozenItems = root.getJSONArray("items")
        val frozenItemsById = (0 until frozenItems.length()).associate { index ->
            val item = frozenItems.getJSONObject(index)
            item.getString("taskId") to item
        }
        require(frozenItemsById.size == frozenItems.length() && frozenItemsById.keys == expectedTaskIds) {
            "Frozen task identities differ from the archived plan."
        }
        expectedCanonicalIds.forEach { (taskId, contentId) ->
            val frozenId = frozenItemsById.getValue(taskId).optString("canonicalContentId").takeIf {
                it.isNotBlank() && it != "null"
            }
            require(frozenId == contentId) { "Frozen Dhikr task identity differs from the archived plan: $taskId." }
        }

        val frozenDhikr = root.getJSONArray("dhikrCounters")
        val frozenDhikrById = (0 until frozenDhikr.length()).associate { index ->
            val counter = frozenDhikr.getJSONObject(index)
            val contentId = counter.getString("contentId")
            require(counter.getInt("count") >= 0 && counter.getInt("target") > 0) {
                "Frozen Dhikr counter has an invalid count or target: $contentId."
            }
            contentId to counter
        }
        require(frozenDhikrById.size == frozenDhikr.length()) {
            "Frozen Dhikr progress contains duplicate content IDs."
        }
        require(frozenDhikrById.keys == expectedDhikrIds) {
            "Frozen Dhikr identities differ from the archived plan membership."
        }

        val frozenQuran = root.getJSONArray("quranPageProgress")
        val frozenQuranByTask = (0 until frozenQuran.length()).associate { index ->
            val item = frozenQuran.getJSONObject(index)
            item.getString("taskId") to item
        }
        require(frozenQuranByTask.size == frozenQuran.length()) {
            "Frozen Quran progress contains duplicate task IDs."
        }
        val currentQuran = quranRaw?.let(::JSONObject) ?: JSONObject()
        val currentQuranIds = currentQuran.keys().asSequence().toSet()
        require(frozenQuranByTask.keys == currentQuranIds) {
            "Frozen Quran task identities differ from the date-keyed Quran progress source."
        }
        currentQuranIds.forEach { taskId ->
            val current = currentQuran.getJSONObject(taskId)
            val frozen = frozenQuranByTask.getValue(taskId)
            val currentVisited = current.getJSONArray("visited").let { pages ->
                (0 until pages.length()).map { pages.getInt(it) }.toSet()
            }
            val frozenVisited = frozen.getJSONArray("visitedPages").let { pages ->
                (0 until pages.length()).map { pages.getInt(it) }.toSet()
            }
            require(frozen.getInt("firstPage") == current.getInt("first") &&
                frozen.getInt("lastPage") == current.getInt("last") &&
                frozenVisited == currentVisited
            ) { "Frozen Quran progress differs from the date-keyed source: $taskId." }
        }

        val frozenPrayer = root.opt("prayerDay")
        if (frozenPrayer == null || frozenPrayer == JSONObject.NULL) {
            require(prayerRaw == null) {
                "Current prayer records exist but the closed snapshot has no frozen prayer day."
            }
            return
        }
        val frozen = frozenPrayer as? JSONObject
            ?: error("Frozen prayer day must be an object or null.")
        require(frozen.optString("date") == date.toString()) {
            "Frozen prayer date does not match the closure date."
        }
        val prayers = frozen.optJSONArray("prayers")
            ?: error("Frozen prayer records are missing.")
        val names = (0 until prayers.length()).map { prayers.getJSONObject(it).getString("prayer") }
        require(names.size == ai.bfb.azkar.domain.prayer.FardPrayer.entries.size &&
            names.toSet().size == names.size &&
            names.toSet() == ai.bfb.azkar.domain.prayer.FardPrayer.entries.map { it.name }.toSet()
        ) { "Frozen prayer snapshot must contain each obligatory prayer exactly once." }
        require(frozen.optJSONObject("night") != null) { "Frozen night-prayer snapshot is missing." }
        require(prayerRaw != null) {
            "Closed snapshot contains frozen prayer records but the current prayer source is missing."
        }
        val current = prayerRepository().loadDay(date)
        val frozenByPrayer = (0 until prayers.length()).associate { index ->
            val item = prayers.getJSONObject(index)
            item.getString("prayer") to item
        }
        current.prayers.forEach { record ->
            val item = frozenByPrayer.getValue(record.prayer.name)
            require(item.getString("outcome") == record.outcome.name &&
                (if (item.isNull("missedReason")) null else item.optString("missedReason")) == record.missedReason?.name &&
                item.optBoolean("makeupCompleted") == record.makeupCompleted &&
                item.optInt("rawatibBeforeCompleted") == record.rawatibBeforeCompleted &&
                item.optInt("rawatibAfterCompleted") == record.rawatibAfterCompleted &&
                item.optInt("additionalNawafilRakaat") == record.additionalNawafilRakaat &&
                item.optBoolean("adhanResponseCompleted") == record.adhanResponseCompleted &&
                item.optBoolean("duaAfterAdhanCompleted") == record.duaAfterAdhanCompleted &&
                item.optBoolean("firstJamaahCompleted") == record.firstJamaahCompleted &&
                item.optBoolean("postPrayerAdhkarCompleted") == record.postPrayerAdhkarCompleted
            ) { "Frozen prayer record differs from the date-keyed prayer source: ${record.prayer}." }
        }
        val frozenNight = frozen.getJSONObject("night")
        require(frozenNight.optInt("shafAndWitrRakaat") == current.night.shafAndWitrRakaat &&
            frozenNight.optInt("qiyamRakaat") == current.night.qiyamRakaat
        ) { "Frozen night-prayer progress differs from the date-keyed prayer source." }
    }

    internal fun decodeTask(item: JSONObject): LegacyDailyPlanTaskRecord {
        val ids = item.optJSONArray("dhikrIds")?.let { array ->
            (0 until array.length()).map { array.getString(it) }
        }.orEmpty()
        val completedIds = item.optJSONArray("completedDhikrIds")?.let { array ->
            (0 until array.length()).map { array.getString(it) }
        }.orEmpty()
        require(completedIds.distinct().size == completedIds.size) {
            "Duplicate completed Dhikr IDs in legacy task."
        }

        fun optionalString(key: String): String? {
            if (!item.has(key) || item.isNull(key)) return null
            return item.getString(key).takeUnless { it.isBlank() || it == "null" }
        }

        val scheduledTime = optionalString("scheduledTime")
        if (scheduledTime != null) {
            require(runCatching { java.time.LocalTime.parse(scheduledTime) }.isSuccess) {
                "Invalid legacy scheduled time: $scheduledTime"
            }
        }

        return LegacyDailyPlanTaskRecord(
            id = item.getString("id"),
            kind = item.getString("kind"),
            title = item.getString("title"),
            detail = if (item.has("detail") && !item.isNull("detail")) item.getString("detail") else "",
            target = if (item.has("target")) item.getInt("target") else 1,
            completed = if (item.has("completed")) item.getBoolean("completed") else false,
            dhikrId = optionalString("dhikrId"),
            dhikrIds = ids,
            completedDhikrIds = completedIds.toSet(),
            scheduledTime = scheduledTime,
            reminderMinutes = if (item.has("reminderMinutes")) item.getInt("reminderMinutes") else 10,
            benefit = optionalString("benefit"),
            source = optionalString("source"),
            priority = if (item.has("priority")) item.getBoolean("priority") else false,
            prayerName = optionalString("prayerName"),
            prayerSubtask = optionalString("prayerSubtask"),
            scheduleDayOffset = if (item.has("scheduleDayOffset")) item.getInt("scheduleDayOffset") else 0
        )
    }

    private fun prayerRepository() = ai.bfb.azkar.data.prayer.SharedPreferencesPrayerAccountabilityRepository(
        context = applicationContext,
        preferences = prayerPreferences
    )

    private fun parseDate(value: String): LocalDate? =
        runCatching { LocalDate.parse(value) }.getOrNull()

    private fun sha256(value: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(byte) }

    private companion object {
        const val LEGACY_PREFERENCES_NAME = "azkar_daily_plans_v1"
        const val QURAN_PROGRESS_PREFIX = "quran_progress_"
        const val PRAYER_PREFERENCES_NAME = "azkar_prayer_accountability_v1"
        const val PRAYER_DAY_PREFIX = "day_"
        const val CLOSURE_PREFERENCES_NAME = "azkar_daily_plan_closures_v1"
        const val CLOSURE_DAY_PREFIX = "closed_"
    }
}
