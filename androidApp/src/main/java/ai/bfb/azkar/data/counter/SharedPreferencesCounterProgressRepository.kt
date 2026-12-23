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

    companion object {
        const val PREFERENCES_NAME = "azkar_preferences"
        private const val PROGRESS_PREFIX = "progress_"
    }
}
