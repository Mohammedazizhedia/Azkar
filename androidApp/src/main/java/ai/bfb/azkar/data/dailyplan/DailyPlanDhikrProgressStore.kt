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
    /** Active presentation counters; cleared only when a full session is completed. */
    val counts: Map<String, Int>,
    val appliedEventIds: Set<String>,
    val contextualCounts: Map<String, Int> = emptyMap(),
    /** Date-scoped cumulative totals, retained when active presentation counters reset. */
    val totalCounts: Map<String, Int> = counts,
    val contextualTotals: Map<String, Int> = contextualCounts
) {
    fun count(dhikrId: String): Int = counts[dhikrId] ?: 0

    fun count(dhikrId: String, contextId: String?): Int =
        if (contextId.isNullOrBlank()) count(dhikrId)
        else contextualCounts[contextKey(dhikrId, contextId)] ?: 0

    fun totalCount(dhikrId: String): Int = totalCounts[dhikrId] ?: count(dhikrId)

    fun totalCount(dhikrId: String, contextId: String?): Int =
        if (contextId.isNullOrBlank()) totalCount(dhikrId)
        else contextualTotals[contextKey(dhikrId, contextId)] ?: count(dhikrId, contextId)

    companion object {
        internal fun contextKey(dhikrId: String, contextId: String): String =
            "${dhikrId.length}:$dhikrId$contextId"

        internal fun belongsToContext(key: String, contextId: String): Boolean {
            val separator = key.indexOf(':')
            if (separator <= 0) return false
            val dhikrLength = key.substring(0, separator).toIntOrNull() ?: return false
            val contextStart = separator + 1 + dhikrLength
            return contextStart <= key.length && key.substring(contextStart) == contextId
        }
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
                val contextualJson = root.getJSONObject("contextualCounts")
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
            fun readCounts(field: String): Map<String, Int> {
                val json = root.getJSONObject(field)
                return buildMap {
                    val keys = json.keys()
                    while (keys.hasNext()) {
                        val id = keys.next()
                        require(id.isNotBlank())
                        val count = json.getInt(id)
                        require(count >= 0)
                        put(id, count)
                    }
                }
            }
            val totalCounts = if (schemaVersion >= 3) readCounts("totalCounts") else counts
            val contextualTotals = if (schemaVersion >= 3) readCounts("contextualTotals") else contextualCounts
            require(counts.all { (id, count) -> (totalCounts[id] ?: 0) >= count })
            require(contextualCounts.all { (id, count) -> (contextualTotals[id] ?: 0) >= count })
            DailyPlanDhikrProgress(date, counts, eventIds, contextualCounts, totalCounts, contextualTotals)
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
        contextId: String? = null,
        adjustTotal: Boolean = true,
        /** Optional atomic ceiling for widget increments; checked under the shared mutation lock. */
        maxCount: Int? = null
    ): Int {
        DailyPlanMutationLock.withLock {
        require(dhikrId.isNotBlank())
        require(contextId == null || contextId.isNotBlank())
        require(eventId.isNotBlank())
        require(maxCount == null || maxCount >= 0)
        if (action == Action.SET) require(requestedCount != null && requestedCount >= 0)
        return closureStore.withOpenDate(date) {
            val current = load(date)
            val currentCount = current.count(dhikrId, contextId)
            if (eventId in current.appliedEventIds) return@withOpenDate currentCount
            if (action == Action.INCREMENT && maxCount != null && currentCount >= maxCount) {
                return@withOpenDate currentCount
            }

            val nextCount = when (action) {
                Action.INCREMENT -> Math.addExact(currentCount, 1).let { incremented ->
                    maxCount?.let(incremented::coerceAtMost) ?: incremented
                }
                Action.DECREMENT -> (currentCount - 1).coerceAtLeast(0)
                Action.RESET -> 0
                Action.SET -> requestedCount!!
            }
            val nextCounts = current.counts.toMutableMap()
            val nextContextualCounts = current.contextualCounts.toMutableMap()
            val nextTotalCounts = current.totalCounts.toMutableMap()
            val nextContextualTotals = current.contextualTotals.toMutableMap()
            if (contextId.isNullOrBlank()) {
                if (nextCount == 0) nextCounts.remove(dhikrId) else nextCounts[dhikrId] = nextCount
                if (adjustTotal) {
                    val total = (current.totalCount(dhikrId) + nextCount - currentCount).coerceAtLeast(0)
                    if (total == 0) nextTotalCounts.remove(dhikrId) else nextTotalCounts[dhikrId] = total
                }
            } else {
                val scopedKey = DailyPlanDhikrProgress.contextKey(dhikrId, contextId)
                if (nextCount == 0) nextContextualCounts.remove(scopedKey) else nextContextualCounts[scopedKey] = nextCount
                if (adjustTotal) {
                    val total = (current.totalCount(dhikrId, contextId) + nextCount - currentCount).coerceAtLeast(0)
                    if (total == 0) nextContextualTotals.remove(scopedKey) else nextContextualTotals[scopedKey] = total
                }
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
                .put("totalCounts", JSONObject().apply {
                    nextTotalCounts.toSortedMap().forEach { (id, count) -> put(id, count) }
                })
                .put("contextualTotals", JSONObject().apply {
                    nextContextualTotals.toSortedMap().forEach { (id, count) -> put(id, count) }
                })
                .put("appliedEventIds", JSONArray(nextEvents))
                .toString()
            check(preferences.edit().putString(key(date), encoded).commit()) {
                "تعذر حفظ تكرارات الأذكار للخطة بتاريخ $date"
            }
            val readBack = load(date)
            val expectedTotal = if (adjustTotal) {
                (current.totalCount(dhikrId, contextId) + nextCount - currentCount).coerceAtLeast(0)
            } else current.totalCount(dhikrId, contextId)
            check(readBack.count(dhikrId, contextId) == nextCount &&
                readBack.totalCount(dhikrId, contextId) == expectedTotal &&
                eventId in readBack.appliedEventIds
            ) {
                "سجل تكرارات الأذكار بعد الحفظ لا يطابق العملية المطلوبة."
            }
            nextCount
        }
    
        }
    }

    /**
     * Clear only the active presentation counters for a completed session.
     * Date-scoped cumulative totals and replay-protection IDs remain intact.
     */
    fun resetActiveSession(date: LocalDate, contextId: String?, dhikrIds: Set<String>? = null) {
        DailyPlanMutationLock.withLock {
            closureStore.withOpenDate(date) {
                val current = load(date)
                val nextCounts = current.counts.toMutableMap()
                val nextContextualCounts = current.contextualCounts.toMutableMap()
                if (contextId.isNullOrBlank()) {
                    if (dhikrIds.isNullOrEmpty()) nextCounts.clear()
                    else dhikrIds.forEach { nextCounts.remove(it) }
                } else {
                    val scopedKeys = dhikrIds?.takeIf { it.isNotEmpty() }
                        ?.map { DailyPlanDhikrProgress.contextKey(it, contextId) }
                        ?.toSet()
                    nextContextualCounts.keys.filter { key ->
                        DailyPlanDhikrProgress.belongsToContext(key, contextId) &&
                            (scopedKeys == null || key in scopedKeys)
                    }.forEach { nextContextualCounts.remove(it) }
                }
                val encoded = JSONObject()
                    .put("schemaVersion", SCHEMA_VERSION)
                    .put("date", date.toString())
                    .put("counts", JSONObject().apply { nextCounts.toSortedMap().forEach { (id, count) -> put(id, count) } })
                    .put("contextualCounts", JSONObject().apply { nextContextualCounts.toSortedMap().forEach { (id, count) -> put(id, count) } })
                    .put("totalCounts", JSONObject().apply { current.totalCounts.toSortedMap().forEach { (id, count) -> put(id, count) } })
                    .put("contextualTotals", JSONObject().apply { current.contextualTotals.toSortedMap().forEach { (id, count) -> put(id, count) } })
                    .put("appliedEventIds", JSONArray(current.appliedEventIds.toList().takeLast(MAX_EVENT_IDS)))
                    .toString()
                check(preferences.edit().putString(key(date), encoded).commit()) {
                    "تعذر إنهاء جلسة الأذكار للخطة بتاريخ $date"
                }
                val readBack = load(date)
                check(readBack.counts == nextCounts && readBack.contextualCounts == nextContextualCounts &&
                    readBack.totalCounts == current.totalCounts && readBack.contextualTotals == current.contextualTotals) {
                    "إعادة ضبط العرض غيّرت إجمالي التكرارات أو لم تُحفظ بالكامل."
                }
            }
        }
    }

    /** Sum date-scoped cumulative ledgers across all saved plan dates, without mixing active counters. */
    fun allTimeCumulativeTotal(asOfDate: LocalDate): Long = DailyPlanMutationLock.withLock {
        val dates = preferences.all.keys.asSequence()
            .filter { it.startsWith(DATE_PREFIX) }
            .mapNotNull { key -> runCatching { LocalDate.parse(key.removePrefix(DATE_PREFIX)) }.getOrNull() }
            .filter { it <= asOfDate }
            .distinct()
            .toList()
        dates.sumOf { date ->
            val progress = load(date)
            progress.totalCounts.values.sumOf { it.toLong() } +
                progress.contextualTotals.values.sumOf { it.toLong() }
        }
    }

    fun rawDate(date: LocalDate): String? = DailyPlanMutationLock.withLock { preferences.getString(key(date), null) }

    enum class Action { INCREMENT, DECREMENT, RESET, SET }

    private fun key(date: LocalDate) = "$DATE_PREFIX$date"

    private companion object {
        const val PREFERENCES_NAME = "azkar_daily_plan_dhikr_progress_v1"
        const val DATE_PREFIX = "day_"
        const val LEGACY_SCHEMA_VERSION = 1
        const val SCHEMA_VERSION = 3
        const val MAX_EVENT_IDS = 4096
    }
}
