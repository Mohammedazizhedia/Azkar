package ai.bfb.azkar.data.widget

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.widget.WidgetContentItem
import ai.bfb.azkar.domain.widget.WidgetContentKind
import ai.bfb.azkar.domain.widget.WidgetContentLibrary
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local editable library for independent widget text. This store is deliberately
 * separate from canonical dhikr packages, counter progress, favorites, and notes.
 */
class SharedPreferencesWidgetContentLibrary(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) : WidgetContentLibrary {

    @Synchronized
    override fun loadAll(): List<WidgetContentItem> {
        val raw = preferences.getString(KEY_ITEMS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val json = array.getJSONObject(index)
                    add(
                        WidgetContentItem(
                            id = json.getString("id"),
                            kind = WidgetContentKind.valueOf(json.getString("kind")),
                            title = json.optString("title"),
                            body = json.getString("body"),
                            sourceOrReference = json.optString("sourceOrReference")
                                .takeIf { it.isNotEmpty() },
                            createdAtEpochMillis = json.getLong("createdAtEpochMillis"),
                            updatedAtEpochMillis = json.getLong("updatedAtEpochMillis"),
                            isPinned = json.optBoolean("isPinned", false),
                            sortOrder = json.optInt("sortOrder", 0)
                        )
                    )
                }
            }.sortedWith(compareByDescending<WidgetContentItem> { it.isPinned }
                .thenBy { it.sortOrder }.thenByDescending { it.updatedAtEpochMillis })
        }.getOrElse { error("Widget content library is unreadable; refusing to overwrite it: ${it.message}") }
    }

    @Synchronized
    override fun upsert(item: WidgetContentItem) {
        val items = loadAll().associateBy { it.id }.toMutableMap()
        require(item.id in items || items.size < WidgetContentItem.MAX_LIBRARY_ITEMS) {
            "Widget content library is full"
        }
        items[item.id] = item
        val array = JSONArray()
        items.values.forEach { entry ->
            array.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("kind", entry.kind.name)
                    .put("title", entry.title)
                    .put("body", entry.body)
                    .put("sourceOrReference", entry.sourceOrReference ?: "")
                    .put("createdAtEpochMillis", entry.createdAtEpochMillis)
                    .put("updatedAtEpochMillis", entry.updatedAtEpochMillis)
                    .put("isPinned", entry.isPinned)
                    .put("sortOrder", entry.sortOrder)
            )
        }
        check(preferences.edit().putString(KEY_ITEMS, array.toString()).commit()) {
            "Unable to persist widget content"
        }
    }

    @Synchronized
    override fun delete(id: String) {
        require(id.isNotBlank()) { "id must not be blank" }
        val remaining = loadAll().filterNot { it.id == id }
        val array = JSONArray()
        remaining.forEach { entry ->
            array.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("kind", entry.kind.name)
                    .put("title", entry.title)
                    .put("body", entry.body)
                    .put("sourceOrReference", entry.sourceOrReference ?: "")
                    .put("createdAtEpochMillis", entry.createdAtEpochMillis)
                    .put("updatedAtEpochMillis", entry.updatedAtEpochMillis)
                    .put("isPinned", entry.isPinned)
                    .put("sortOrder", entry.sortOrder)
            )
        }
        check(preferences.edit().putString(KEY_ITEMS, array.toString()).commit()) {
            "Unable to persist widget content deletion"
        }
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_widget_content"
        private const val KEY_ITEMS = "widget_content_items_v1"
    }
}
