package ai.bfb.azkar.data.session

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import ai.bfb.azkar.domain.session.FocusSessionRepository
import ai.bfb.azkar.domain.session.FocusSessionState
import ai.bfb.azkar.domain.session.FocusSessionSummary

/** Persists one recoverable focus session without touching counter or content keys. */
class SharedPreferencesFocusSessionRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) : FocusSessionRepository {

    override fun loadActive(): FocusSessionState? {
        if (!preferences.getBoolean(KEY_ACTIVE, false)) return null
        val collectionId = requireNotNull(preferences.getString(KEY_COLLECTION, null)) {
            "Active focus session is missing its collection ID"
        }
        val placementId = requireNotNull(preferences.getString(KEY_PLACEMENT, null)) {
            "Active focus session is missing its placement ID"
        }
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
        }.getOrElse { error("Active focus session is unreadable: ${it.message}") }
    }

    override fun saveActive(session: FocusSessionState) {
        preferences.edit()
            .putBoolean(KEY_ACTIVE, true)
            .putString(KEY_COLLECTION, session.collectionId)
            .putString(KEY_PLACEMENT, session.activePlacementId)
            .putLong(KEY_STARTED_AT, session.startedAtEpochMillis)
            .putLong(KEY_LAST_ACTIVITY_AT, session.lastActivityAtEpochMillis)
            .putInt(KEY_TOTAL_INCREMENTS, session.totalIncrements)
            .apply()
    }

    override fun history(): List<FocusSessionSummary> {
        val raw = preferences.getString(KEY_HISTORY, "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                FocusSessionSummary(
                    collectionId = item.getString(FIELD_COLLECTION),
                    startedAtEpochMillis = item.getLong(FIELD_STARTED_AT),
                    endedAtEpochMillis = item.getLong(FIELD_ENDED_AT),
                    totalIncrements = item.getInt(FIELD_TOTAL_INCREMENTS)
                )
            }
        }.getOrElse { error("Focus session history is unreadable: ${it.message}") }
    }

    override fun finishActive(endedAtEpochMillis: Long): FocusSessionSummary? {
        val active = loadActive() ?: return null
        val summary = FocusSessionSummary(
            collectionId = active.collectionId,
            startedAtEpochMillis = active.startedAtEpochMillis,
            endedAtEpochMillis = endedAtEpochMillis,
            totalIncrements = active.totalIncrements
        )
        val updatedHistory = (history() + summary).takeLast(MAX_HISTORY_ENTRIES)
        val array = JSONArray()
        updatedHistory.forEach { item ->
            array.put(
                JSONObject()
                    .put(FIELD_COLLECTION, item.collectionId)
                    .put(FIELD_STARTED_AT, item.startedAtEpochMillis)
                    .put(FIELD_ENDED_AT, item.endedAtEpochMillis)
                    .put(FIELD_TOTAL_INCREMENTS, item.totalIncrements)
            )
        }
        val editor = preferences.edit().putString(KEY_HISTORY, array.toString())
        clearActiveKeys(editor)
        check(editor.commit()) { "Unable to finish focus session" }
        return summary
    }

    override fun clearActive() {
        val editor = preferences.edit()
        clearActiveKeys(editor)
        check(editor.commit()) { "Unable to clear focus session" }
    }

    private fun clearActiveKeys(editor: SharedPreferences.Editor) {
        editor.remove(KEY_ACTIVE)
            .remove(KEY_COLLECTION)
            .remove(KEY_PLACEMENT)
            .remove(KEY_STARTED_AT)
            .remove(KEY_LAST_ACTIVITY_AT)
            .remove(KEY_TOTAL_INCREMENTS)
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_sessions"
        private const val KEY_ACTIVE = "focus_active"
        private const val KEY_COLLECTION = "focus_collection"
        private const val KEY_PLACEMENT = "focus_placement"
        private const val KEY_STARTED_AT = "focus_started_at"
        private const val KEY_LAST_ACTIVITY_AT = "focus_last_activity_at"
        private const val KEY_TOTAL_INCREMENTS = "focus_total_increments"
        private const val KEY_HISTORY = "focus_session_history_v1"
        private const val MAX_HISTORY_ENTRIES = 500
        private const val FIELD_COLLECTION = "collection"
        private const val FIELD_STARTED_AT = "startedAt"
        private const val FIELD_ENDED_AT = "endedAt"
        private const val FIELD_TOTAL_INCREMENTS = "totalIncrements"
    }
}
