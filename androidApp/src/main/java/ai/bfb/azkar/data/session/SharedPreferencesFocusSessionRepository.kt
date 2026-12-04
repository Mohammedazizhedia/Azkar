package ai.bfb.azkar.data.session

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.session.FocusSessionRepository
import ai.bfb.azkar.domain.session.FocusSessionState

/** Persists one recoverable focus session without touching counter or content keys. */
class SharedPreferencesFocusSessionRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) : FocusSessionRepository {

    override fun loadActive(): FocusSessionState? {
        if (!preferences.getBoolean(KEY_ACTIVE, false)) return null
        val collectionId = preferences.getString(KEY_COLLECTION, null) ?: return null
        val placementId = preferences.getString(KEY_PLACEMENT, null) ?: return null
        val startedAt = preferences.getLong(KEY_STARTED_AT, 0L)
        val lastActivityAt = preferences.getLong(KEY_LAST_ACTIVITY_AT, 0L)
        val increments = preferences.getInt(KEY_TOTAL_INCREMENTS, 0)
        return runCatching {
            FocusSessionState(
                collectionId = collectionId,
                activePlacementId = placementId,
                startedAtEpochMillis = startedAt,
                lastActivityAtEpochMillis = lastActivityAt,
                totalIncrements = increments
            )
        }.getOrNull()
    }

    override fun saveActive(session: FocusSessionState) {
        check(
            preferences.edit()
                .putBoolean(KEY_ACTIVE, true)
                .putString(KEY_COLLECTION, session.collectionId)
                .putString(KEY_PLACEMENT, session.activePlacementId)
                .putLong(KEY_STARTED_AT, session.startedAtEpochMillis)
                .putLong(KEY_LAST_ACTIVITY_AT, session.lastActivityAtEpochMillis)
                .putInt(KEY_TOTAL_INCREMENTS, session.totalIncrements)
                .commit()
        ) { "Unable to persist focus session" }
    }

    override fun clearActive() {
        check(
            preferences.edit()
                .remove(KEY_ACTIVE)
                .remove(KEY_COLLECTION)
                .remove(KEY_PLACEMENT)
                .remove(KEY_STARTED_AT)
                .remove(KEY_LAST_ACTIVITY_AT)
                .remove(KEY_TOTAL_INCREMENTS)
                .commit()
        ) { "Unable to clear focus session" }
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_sessions"
        private const val KEY_ACTIVE = "focus_active"
        private const val KEY_COLLECTION = "focus_collection"
        private const val KEY_PLACEMENT = "focus_placement"
        private const val KEY_STARTED_AT = "focus_started_at"
        private const val KEY_LAST_ACTIVITY_AT = "focus_last_activity_at"
        private const val KEY_TOTAL_INCREMENTS = "focus_total_increments"
    }
}
