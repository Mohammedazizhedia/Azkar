package ai.bfb.azkar.data.visibility

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.visibility.DhikrVisibilityOperation
import ai.bfb.azkar.domain.visibility.DhikrVisibilityOperationKind
import org.json.JSONArray
import org.json.JSONObject

/**
 * Versioned local persistence for the reversible visibility audit log.
 * Corrupt data is surfaced as an error; it is never silently replaced by an empty log.
 */
class SharedPreferencesDhikrVisibilityHistoryRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) {
    fun load(): List<DhikrVisibilityOperation> {
        val raw = preferences.getString(KEY_HISTORY, null) ?: return emptyList()
        val root = JSONObject(raw)
        require(root.optInt("schemaVersion", -1) == SCHEMA_VERSION) {
            "Unsupported dhikr visibility history schema"
        }
        val entries = root.optJSONArray("operations")
            ?: throw IllegalStateException("Visibility history operations are missing")
        return buildList(entries.length()) {
            for (index in 0 until entries.length()) {
                val item = entries.getJSONObject(index)
                val ids = item.optJSONArray("placementIds")
                    ?: throw IllegalStateException("Visibility history placement IDs are missing")
                val placementIds = buildList(ids.length()) {
                    for (idIndex in 0 until ids.length()) add(ids.getString(idIndex))
                }
                add(
                    DhikrVisibilityOperation(
                        id = item.getString("id"),
                        kind = DhikrVisibilityOperationKind.valueOf(item.getString("kind")),
                        collectionId = item.getString("collectionId"),
                        placementIds = placementIds,
                        occurredAtEpochMillis = item.getLong("occurredAtEpochMillis"),
                        undoneAtEpochMillis = if (item.isNull("undoneAtEpochMillis")) null
                            else item.getLong("undoneAtEpochMillis")
                    )
                )
            }
        }
    }

    fun save(history: List<DhikrVisibilityOperation>) {
        require(history.size <= DhikrVisibilityHistoryLimit.MAX_OPERATIONS) {
            "Visibility history exceeds the supported limit"
        }
        require(history.map { it.id }.distinct().size == history.size) {
            "Visibility history contains duplicate operation IDs"
        }
        val entries = JSONArray()
        history.forEach { operation ->
            val ids = JSONArray()
            operation.placementIds.forEach(ids::put)
            entries.put(
                JSONObject()
                    .put("id", operation.id)
                    .put("kind", operation.kind.name)
                    .put("collectionId", operation.collectionId)
                    .put("placementIds", ids)
                    .put("occurredAtEpochMillis", operation.occurredAtEpochMillis)
                    .put("undoneAtEpochMillis", operation.undoneAtEpochMillis ?: JSONObject.NULL)
            )
        }
        val encoded = JSONObject()
            .put("schemaVersion", SCHEMA_VERSION)
            .put("operations", entries)
            .toString()
        check(preferences.edit().putString(KEY_HISTORY, encoded).commit()) {
            "Unable to persist dhikr visibility history"
        }
    }

    private object DhikrVisibilityHistoryLimit {
        const val MAX_OPERATIONS = 500
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_dhikr_visibility_history"
        private const val KEY_HISTORY = "visibility_history_v1"
        private const val SCHEMA_VERSION = 1
    }
}
