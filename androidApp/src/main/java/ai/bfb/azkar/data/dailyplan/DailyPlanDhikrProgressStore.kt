package ai.bfb.azkar.data.dailyplan

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * Date-isolated repetition ledger for Daily Plan sessions.
 *
 * This store is deliberately separate from the ordinary Adhkar counter repository:
 * a user's lifetime/global counter must never seed or cap progress for a new plan day.
 * Daily Plan Dhikr sessions read and write this date-scoped ledger; the global counter
 * remains independent and is not used to fabricate daily repetition history.
 */
data class DailyPlanDhikrProgress(
    val date: LocalDate,
    val counts: Map<String, Int>,
    val appliedEventIds: Set<String>,
    /** New group/placement-specific counters; legacy canonical counters remain untouched. */
    val contextualCounts: Map<String, Int> = emptyMap()
) {
    fun count(dhikrId: String): Int = counts[dhikrId] ?: 0

    fun count(dhikrId: String, contextId: String?): Int =
        if (contextId.isNullOrBlank()) count(dhikrId)
        else contextualCounts[contextKey(dhikrId, contextId)] ?: 0

    companion object {
        internal fun contextKey(dhikrId: String, contextId: String): String =
            "${dhikrId.length}:$dhikrId$contextId"
    }
}

class DailyPlanDhikrProgressStore(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE),
    private val closureStore: DailyPlanClosureStore = DailyPlanClosureStore(context.applicationContext)
) {
    fun load(date: LocalDate): DailyPlanDhikrProgress {
        DailyPlanMutationLock.withLock {
        val raw = preferences.getString(key(date), null) ?: return DailyPlanDhikrProgress(date, emptyMap(), emptySet())
        return try {
            val root = JSONObject(raw)
            val schemaVersion = root.getInt("schemaVersion")
            require(schemaVersion in LEGACY_SCHEMA_VERSION..SCHEMA_VERSION) { "Unsupported Daily Plan Dhikr progress schema" }
            require(root.getString("date") == date.toString()) { "Daily Plan Dhikr progress date mismatch" }
            val countsJson = root.getJSONObject("counts")
            val counts = buildMap {
                val keys = countsJson.keys()
                while (keys.hasNext()) {
                    val id = keys.next()
                    require(id.isNotBlank())
                    val count = countsJson.getInt(id)
                    require(count >= 0)
                    put(id, count)
                }
            }
            val events = root.getJSONArray("appliedEventIds")
            val eventIds = (0 until events.length()).map { events.getString(it) }.toSet()
            require(eventIds.size == events.length()) { "Duplicate Daily Plan Dhikr event IDs" }
            val contextualCounts = if (schemaVersion >= 2) {
                val contextualJson = root.optJSONObject("contextualCounts") ?: JSONObject()
                buildMap {
                    val keys = contextualJson.keys()
                    while (keys.hasNext()) {
                        val id = keys.next()
                        require(id.isNotBlank())
                        val count = contextualJson.getInt(id)
                        require(count >= 0)
                        put(id, count)
                    }
                }
            } else emptyMap()
            DailyPlanDhikrProgress(date, counts, eventIds, contextualCounts)
        } catch (failure: Exception) {
            throw IllegalStateException(
                "تعذر قراءة سجل تكرارات الأذكار للخطة بتاريخ $date؛ لم نغيّر البيانات الأصلية.",
                failure
            )
        }
    
        }
    }

    /** Apply exactly one counter action. Replayed event IDs are ignored safely. */
    fun apply(
        date: LocalDate,
        dhikrId: String,
        eventId: String,
        action: Action,
        requestedCount: Int? = null,
        contextId: String? = null
    ): Int {
        DailyPlanMutationLock.withLock {
        require(dhikrId.isNotBlank())
        require(contextId == null || contextId.isNotBlank())
        require(eventId.isNotBlank())
        if (action == Action.SET) require(requestedCount != null && requestedCount >= 0)
        return closureStore.withOpenDate(date) {
            val current = load(date)
            val currentCount = current.count(dhikrId, contextId)
            if (eventId in current.appliedEventIds) return@withOpenDate currentCount

            val nextCount = when (action) {
                Action.INCREMENT -> Math.addExact(currentCount, 1)
                Action.DECREMENT -> (currentCount - 1).coerceAtLeast(0)
                Action.RESET -> 0
                Action.SET -> requestedCount!!
            }
            val nextCounts = current.counts.toMutableMap()
            val nextContextualCounts = current.contextualCounts.toMutableMap()
            if (contextId.isNullOrBlank()) {
                if (nextCount == 0) nextCounts.remove(dhikrId) else nextCounts[dhikrId] = nextCount
            } else {
                val scopedKey = DailyPlanDhikrProgress.contextKey(dhikrId, contextId)
                if (nextCount == 0) nextContextualCounts.remove(scopedKey) else nextContextualCounts[scopedKey] = nextCount
            }
            val nextEvents = (current.appliedEventIds + eventId).toList().takeLast(MAX_EVENT_IDS)
            val encoded = JSONObject()
                .put("schemaVersion", SCHEMA_VERSION)
                .put("date", date.toString())
                .put("counts", JSONObject().apply {
                    nextCounts.toSortedMap().forEach { (id, count) -> put(id, count) }
                })
                .put("contextualCounts", JSONObject().apply {
                    nextContextualCounts.toSortedMap().forEach { (id, count) -> put(id, count) }
                })
                .put("appliedEventIds", JSONArray(nextEvents))
                .toString()
            check(preferences.edit().putString(key(date), encoded).commit()) {
                "تعذر حفظ تكرارات الأذكار للخطة بتاريخ $date"
            }
            val readBack = load(date)
            check(readBack.count(dhikrId, contextId) == nextCount && eventId in readBack.appliedEventIds) {
                "سجل تكرارات الأذكار بعد الحفظ لا يطابق العملية المطلوبة."
            }
            nextCount
        }
    
        }
    }

    fun rawDate(date: LocalDate): String? = DailyPlanMutationLock.withLock { preferences.getString(key(date), null) }

    enum class Action { INCREMENT, DECREMENT, RESET, SET }

    private fun key(date: LocalDate) = "$DATE_PREFIX$date"

    private companion object {
        const val PREFERENCES_NAME = "azkar_daily_plan_dhikr_progress_v1"
        const val DATE_PREFIX = "day_"
        const val LEGACY_SCHEMA_VERSION = 1
        const val SCHEMA_VERSION = 2
        const val MAX_EVENT_IDS = 4096
    }
}
