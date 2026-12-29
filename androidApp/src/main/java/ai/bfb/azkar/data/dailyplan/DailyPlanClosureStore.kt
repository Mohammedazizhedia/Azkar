package ai.bfb.azkar.data.dailyplan

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanDayKind
import ai.bfb.azkar.domain.dailyplan.DailyPlanEngine
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.ZoneId

/** Immutable, date-keyed archive for completed daily plans. */
data class ClosedPlanAxisScore(
    val axis: PlanAxis,
    val completedUnits: Int,
    val targetUnits: Int,
    val score: Double
) {
    init {
        require(completedUnits >= 0 && targetUnits >= 0)
        require(completedUnits <= targetUnits)
        require(score.isFinite() && score in 0.0..1.0)
        require((targetUnits == 0 && score == 0.0) || targetUnits > 0)
    }
}

data class DailyPlanClosureSnapshot(
    val date: LocalDate,
    val timezoneId: String,
    val closedAtEpochMillis: Long,
    /** Exact JSON payload returned by DailyPlanStore.rawPlan(date); "[]" when no explicit tasks exist. */
    val planJson: String,
    val axisScores: List<ClosedPlanAxisScore>,
    val overallScore: Double,
    val recordedItemCount: Int,
    val totalItemCount: Int,
    val algorithmVersion: Int = 1,
    /** Frozen item counters, Quran page visits and prayer records at the moment of closure. */
    val progressSnapshotJson: String = "{}",
    val dayKind: PlanDayKind = DailyPlanEngine.dayKind(date)
) {
    init {
        require(timezoneId.isNotBlank())
        require(runCatching { ZoneId.of(timezoneId) }.isSuccess) { "Invalid timezone ID" }
        require(closedAtEpochMillis > 0)
        require(runCatching { JSONArray(planJson) }.isSuccess) { "Daily plan snapshot must be a JSON array" }
        require(runCatching { JSONObject(progressSnapshotJson) }.isSuccess) {
            "Daily plan progress snapshot must be a JSON object"
        }
        require(overallScore.isFinite() && overallScore in 0.0..1.0)
        require(recordedItemCount >= 0 && totalItemCount >= 0)
        require(recordedItemCount <= totalItemCount)
        require(axisScores.map { it.axis }.distinct().size == axisScores.size)
        require(algorithmVersion > 0)
    }
}

/**
 * The live plan remains editable until closure. Closing stores an immutable copy;
 * identical retries are safe, while changed retries require an explicit correction flow.
 */
class DailyPlanClosureStore(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) {
    fun load(date: LocalDate): DailyPlanClosureSnapshot? {
        DailyPlanMutationLock.withLock {
        val raw = preferences.getString(key(date), null) ?: return null
        return try {
            decode(JSONObject(raw)).also { snapshot ->
                require(snapshot.date == date) { "Stored closure date does not match its key" }
            }
        } catch (failure: Exception) {
            throw IllegalStateException(
                "تعذر قراءة سجل إغلاق خطة $date؛ احتفظنا بالبيانات الأصلية ولم نغيّرها.",
                failure
            )
        }
    
        }
    }

    /**
     * Serializes every DailyPlanStore mutation against day closure. All store instances
     * share this process-wide lock, so a write cannot pass the open check and race a close.
     * Corrupt/unreadable closure metadata propagates as a failure and therefore blocks writes.
     */
    fun <T> withOpenDate(date: LocalDate, action: () -> T): T = DailyPlanMutationLock.withLock {
        check(load(date) == null && !isV2ClosedLocked(date)) {
            "هذا اليوم مغلق ومحفوظ في سجل المحاسبة؛ لا يمكن تعديل بياناته."
        }
        action()
    }

    /** V2 closure markers share the existing archive preferences file to preserve historical records. */
    internal fun isV2ClosedLocked(date: LocalDate): Boolean {
        val raw = preferences.getString(v2Key(date), null) ?: return false
        try {
            DailyPlanV2ClosureArchiveStore.decodeAndVerify(date, raw)
            return true
        } catch (failure: Exception) {
            throw IllegalStateException(
                "تعذر التحقق من أرشيف V2 ليوم $date؛ أوقفنا التعديل حفاظًا على السجل.",
                failure
            )
        }
    }

    internal fun v2Preferences(): SharedPreferences = preferences

    internal fun v2ArchiveKey(date: LocalDate): String = v2Key(date)

    private fun v2Key(date: LocalDate) = "$V2_DAY_PREFIX$date"

    fun close(snapshot: DailyPlanClosureSnapshot): DailyPlanClosureSnapshot =
        DailyPlanMutationLock.withLock {
            check(!isV2ClosedLocked(snapshot.date)) {
                "هذا اليوم مغلق بالفعل في أرشيف الخطة الحالي؛ لا يمكن إنشاء سجل بديل."
            }
            val existing = load(snapshot.date)
            if (existing != null) {
                check(existing == snapshot) {
                    "هذا اليوم مغلق بالفعل. لا يمكن استبدال سجل المحاسبة دون إجراء تصحيح صريح."
                }
                return@withLock existing
            }
            val encoded = encode(snapshot).toString()
            check(preferences.edit().putString(key(snapshot.date), encoded).commit()) {
                "تعذر حفظ سجل إغلاق خطة ${snapshot.date}"
            }
            snapshot
        }

    /** Loads only persisted immutable snapshots inside the inclusive date range. */
    fun loadRange(startDate: LocalDate, endDate: LocalDate): List<DailyPlanClosureSnapshot> =
        DailyPlanMutationLock.withLock {
            require(startDate <= endDate) { "Start date must not be after end date" }
            buildList {
                var date = startDate
                while (date <= endDate) {
                    load(date)?.let(::add)
                    date = date.plusDays(1)
                }
            }
        }

    fun loadV2Snapshot(date: LocalDate): DailyPlanV2ClosureSnapshot? =
        DailyPlanMutationLock.withLock {
            val raw = preferences.getString(v2Key(date), null) ?: return@withLock null
            try {
                DailyPlanV2ClosureArchiveStore.decodeAndVerify(date, raw)
            } catch (failure: Exception) {
                throw IllegalStateException(
                    "تعذر قراءة أرشيف V2 ليوم $date؛ احتفظنا بالبيانات الأصلية ولم نغيّرها.",
                    failure
                )
            }
        }

    /** All dates with immutable legacy or V2 achievement archives, bounded by the requested date. */
    fun allArchivedDates(asOfDate: LocalDate): List<LocalDate> = DailyPlanMutationLock.withLock {
        preferences.all.keys.asSequence()
            .mapNotNull { storedKey ->
                val rawDate = when {
                    storedKey.startsWith("closed_v2_") -> storedKey.removePrefix("closed_v2_")
                    storedKey.startsWith(DAY_PREFIX) -> storedKey.removePrefix(DAY_PREFIX)
                    else -> null
                } ?: return@mapNotNull null
                runCatching { LocalDate.parse(rawDate) }.getOrNull()
            }
            .filter { it <= asOfDate }
            .distinct()
            .sorted()
            .toList()
    }

    fun isClosed(date: LocalDate): Boolean = DailyPlanMutationLock.withLock {
        load(date) != null || isV2ClosedLocked(date)
    }

    private fun encode(snapshot: DailyPlanClosureSnapshot) = JSONObject().apply {
        put("schemaVersion", SCHEMA_VERSION)
        put("date", snapshot.date.toString())
        put("timezoneId", snapshot.timezoneId)
        put("closedAtEpochMillis", snapshot.closedAtEpochMillis)
        put("planJson", snapshot.planJson)
        put("axisScores", JSONArray().apply {
            snapshot.axisScores.forEach { score ->
                put(JSONObject()
                    .put("axis", score.axis.name)
                    .put("completedUnits", score.completedUnits)
                    .put("targetUnits", score.targetUnits)
                    .put("score", score.score))
            }
        })
        put("overallScore", snapshot.overallScore)
        put("recordedItemCount", snapshot.recordedItemCount)
        put("totalItemCount", snapshot.totalItemCount)
        put("algorithmVersion", snapshot.algorithmVersion)
        put("progressSnapshotJson", snapshot.progressSnapshotJson)
        put("dayKind", snapshot.dayKind.name)
    }

    private fun decode(json: JSONObject): DailyPlanClosureSnapshot {
        require(json.getInt("schemaVersion") == SCHEMA_VERSION) { "Unsupported daily-plan closure schema" }
        val scores = json.getJSONArray("axisScores")
        val axisScores = (0 until scores.length()).map { index ->
            val item = scores.getJSONObject(index)
            ClosedPlanAxisScore(
                axis = PlanAxis.valueOf(item.getString("axis")),
                completedUnits = item.getInt("completedUnits"),
                targetUnits = item.getInt("targetUnits"),
                score = item.getDouble("score")
            )
        }
        return DailyPlanClosureSnapshot(
            date = LocalDate.parse(json.getString("date")),
            timezoneId = json.getString("timezoneId"),
            closedAtEpochMillis = json.getLong("closedAtEpochMillis"),
            planJson = json.getString("planJson"),
            axisScores = axisScores,
            overallScore = json.getDouble("overallScore"),
            recordedItemCount = json.getInt("recordedItemCount"),
            totalItemCount = json.getInt("totalItemCount"),
            algorithmVersion = json.getInt("algorithmVersion"),
            progressSnapshotJson = json.getString("progressSnapshotJson"),
            dayKind = PlanDayKind.valueOf(json.getString("dayKind"))
        )
    }

    private fun key(date: LocalDate) = "$DAY_PREFIX$date"

    private companion object {
        const val PREFERENCES_NAME = "azkar_daily_plan_closures_v1"
        const val DAY_PREFIX = "closed_"
        private const val V2_DAY_PREFIX = "closed_v2_"
        const val SCHEMA_VERSION = 3
    }
}
