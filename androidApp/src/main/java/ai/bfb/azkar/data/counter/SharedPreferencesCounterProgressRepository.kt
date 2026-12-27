package ai.bfb.azkar.data.counter

import android.content.Context
import android.content.SharedPreferences

/**
 * Isolates persisted counter progress while retaining the exact legacy key format.
 * Existing installations therefore keep their completed counts across this refactor.
 */
class SharedPreferencesCounterProgressRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) {
    fun load(placementId: String): Int {
        require(placementId.isNotBlank()) { "placementId must not be blank" }
        return preferences.getInt(progressKey(placementId), 0).coerceAtLeast(0)
    }

    fun loadAll(placementIds: Collection<String>): Map<String, Int> =
        placementIds.distinct().associateWith(::load)

    /** Lifetime totals are keyed by canonical dhikr identity, not by collection placement. */
    @Synchronized
    fun loadLifetimeTotal(dhikrId: String): Int {
        require(dhikrId.isNotBlank()) { "dhikrId must not be blank" }
        return preferences.getInt(lifetimeTotalKey(dhikrId), 0).coerceAtLeast(0)
    }

    /** Read the legacy canonical lifetime map for the one-time SQLite migration. */
    @Synchronized
    fun loadAllLifetimeTotals(): Map<String, Int> = preferences.all.entries.asSequence()
        .filter { (key, value) -> key.startsWith(LIFETIME_TOTAL_PREFIX) && value is Int }
        .associate { (key, value) -> key.removePrefix(LIFETIME_TOTAL_PREFIX) to (value as Int).coerceAtLeast(0) }
    /** Sum canonical lifetime totals once per dhikr identity for the app-wide counter. */
    @Synchronized
    fun loadAllLifetimeTotal(): Long = preferences.all.entries.asSequence()
        .filter { (key, value) -> key.startsWith(LIFETIME_TOTAL_PREFIX) && value is Int }
        .sumOf { (_, value) -> (value as Int).coerceAtLeast(0).toLong() }
    /** Raise the migrated baseline without ever lowering a previously saved lifetime total. */
    @Synchronized
    fun ensureLifetimeTotalAtLeast(dhikrId: String, minimum: Int): Int {
        require(dhikrId.isNotBlank()) { "dhikrId must not be blank" }
        require(minimum >= 0) { "minimum must not be negative" }
        val current = loadLifetimeTotal(dhikrId)
        if (minimum <= current) return current
        check(preferences.edit().putInt(lifetimeTotalKey(dhikrId), minimum).commit()) {
            "Unable to migrate the existing dhikr total"
        }
        return minimum
    }

    /** Apply a successful increment/decrement once; session reset deliberately never calls this. */
    @Synchronized
    fun applyLifetimeDelta(dhikrId: String, eventId: String, delta: Int): Int {
        require(dhikrId.isNotBlank()) { "dhikrId must not be blank" }
        require(eventId.isNotBlank()) { "eventId must not be blank" }
        require(delta == -1 || delta == 1) { "delta must be -1 or 1" }
        val eventKey = lifetimeEventIdsKey(dhikrId)
        val applied = preferences.getStringSet(eventKey, emptySet()).orEmpty().toMutableSet()
        val current = loadLifetimeTotal(dhikrId)
        if (eventId in applied) return current
        val next = (current + delta).coerceAtLeast(0)
        applied.add(eventId)
        val boundedEvents = applied.toList().takeLast(MAX_LIFETIME_EVENT_IDS).toSet()
        check(preferences.edit()
            .putInt(lifetimeTotalKey(dhikrId), next)
            .putStringSet(eventKey, boundedEvents)
            .commit()) {
            "Unable to persist the lifetime dhikr total"
        }
        return next
    }

    fun save(placementId: String, completed: Int) {
        require(placementId.isNotBlank()) { "placementId must not be blank" }
        require(completed >= 0) { "completed must not be negative" }
        preferences.edit().putInt(progressKey(placementId), completed).apply()
    }

    /** Atomically resets/updates a set of placement counters without touching target overrides or totals. */
    fun saveAll(progress: Map<String, Int>) {
        progress.forEach { (placementId, completed) ->
            require(placementId.isNotBlank()) { "placementId must not be blank" }
            require(completed >= 0) { "completed must not be negative" }
        }
        val editor = preferences.edit()
        progress.forEach { (placementId, completed) ->
            editor.putInt(progressKey(placementId), completed)
        }
        check(editor.commit()) { "Unable to persist counter progress batch" }
    }

    private fun progressKey(placementId: String) = "$PROGRESS_PREFIX$placementId"
    private fun lifetimeTotalKey(dhikrId: String) = "$LIFETIME_TOTAL_PREFIX$dhikrId"
    private fun lifetimeEventIdsKey(dhikrId: String) = "$LIFETIME_EVENTS_PREFIX$dhikrId"

    companion object {
        const val PREFERENCES_NAME = "azkar_preferences"
        private const val PROGRESS_PREFIX = "progress_"
        private const val LIFETIME_TOTAL_PREFIX = "lifetime_total_"
        private const val LIFETIME_EVENTS_PREFIX = "lifetime_events_"
        private const val MAX_LIFETIME_EVENT_IDS = 8192
    }
}
