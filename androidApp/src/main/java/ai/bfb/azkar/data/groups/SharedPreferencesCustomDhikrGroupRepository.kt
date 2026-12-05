package ai.bfb.azkar.data.groups

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.groups.CustomDhikrGroup
import ai.bfb.azkar.domain.groups.CustomDhikrGroupRepository
import org.json.JSONArray
import org.json.JSONObject

class SharedPreferencesCustomDhikrGroupRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) : CustomDhikrGroupRepository {
    @Synchronized
    override fun loadAll(): List<CustomDhikrGroup> {
        val raw = preferences.getString(KEY_GROUPS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                val ids = item.getJSONArray("dhikrIds")
                CustomDhikrGroup(
                    id = item.getString("id"),
                    name = item.getString("name"),
                    dhikrIds = (0 until ids.length()).map(ids::getString),
                    createdAtEpochMillis = item.getLong("createdAt"),
                    updatedAtEpochMillis = item.getLong("updatedAt"),
                    description = item.optString("description", ""),
                    colorHex = item.optString("colorHex", "#2F8F78")
                )
            }
        }.getOrElse { error("Custom groups are unreadable: ${it.message}") }
    }

    @Synchronized
    override fun upsert(group: CustomDhikrGroup) {
        val existing = loadAll()
        val existingIndex = existing.indexOfFirst { it.id == group.id }
        val groups = if (existingIndex >= 0) {
            existing.toMutableList().apply { this[existingIndex] = group }
        } else {
            existing + group
        }
        require(groups.size <= MAX_GROUPS) { "Maximum custom group count reached" }
        val json = JSONArray()
        groups.forEach { value ->
            json.put(JSONObject()
                .put("id", value.id)
                .put("name", value.name)
                .put("dhikrIds", JSONArray(value.dhikrIds))
                .put("createdAt", value.createdAtEpochMillis)
                .put("updatedAt", value.updatedAtEpochMillis)
                .put("description", value.description)
                .put("colorHex", value.colorHex))
        }
        check(preferences.edit().putString(KEY_GROUPS, json.toString()).commit()) {
            "Unable to persist custom groups"
        }
    }

    @Synchronized
    override fun reorder(ids: List<String>) {
        val current = loadAll()
        require(ids.size == current.size && ids.toSet() == current.map { it.id }.toSet()) {
            "Reorder must contain every existing group exactly once"
        }
        val byId = current.associateBy { it.id }
        val ordered = ids.map { requireNotNull(byId[it]) }
        val json = JSONArray()
        ordered.forEach { value ->
            json.put(JSONObject()
                .put("id", value.id)
                .put("name", value.name)
                .put("dhikrIds", JSONArray(value.dhikrIds))
                .put("createdAt", value.createdAtEpochMillis)
                .put("updatedAt", value.updatedAtEpochMillis)
                .put("description", value.description)
                .put("colorHex", value.colorHex))
        }
        check(preferences.edit().putString(KEY_GROUPS, json.toString()).commit()) {
            "Unable to persist custom group order"
        }
    }

    @Synchronized
    override fun delete(id: String) {
        val groups = loadAll().filterNot { it.id == id }
        val json = JSONArray()
        groups.forEach { value ->
            json.put(JSONObject()
                .put("id", value.id)
                .put("name", value.name)
                .put("dhikrIds", JSONArray(value.dhikrIds))
                .put("createdAt", value.createdAtEpochMillis)
                .put("updatedAt", value.updatedAtEpochMillis)
                .put("description", value.description)
                .put("colorHex", value.colorHex))
        }
        check(preferences.edit().putString(KEY_GROUPS, json.toString()).commit()) {
            "Unable to persist custom group deletion"
        }
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_custom_groups"
        private const val KEY_GROUPS = "custom_dhikr_groups_v1"
        const val MAX_GROUPS = 100
    }
}
