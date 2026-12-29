package ai.bfb.azkar.data.widget

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.widget.DashboardWidgetConfig
import ai.bfb.azkar.domain.widget.WidgetDesign
import ai.bfb.azkar.domain.widget.WidgetDesignRepository
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persists reusable designs separately from launcher instances while reusing
 * the exact configuration codec used by installed widgets.
 */
class SharedPreferencesWidgetDesignRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) : WidgetDesignRepository {
    private val configStore = SharedPreferencesDashboardWidgetConfigRepository(
        context.applicationContext,
        preferences
    )

    @Synchronized
    override fun loadAll(): List<WidgetDesign> {
        val metadata = readMetadata()
        return metadata.map { item ->
            val config = configStore.load(item.configKey)
                ?: error("Saved widget design configuration is missing: ${item.id}")
            WidgetDesign(
                id = item.id,
                name = item.name,
                config = config.copy(appWidgetId = 0)
            )
        }
    }

    @Synchronized
    override fun save(design: WidgetDesign) {
        val metadata = readMetadata().toMutableList()
        val existing = metadata.firstOrNull { it.id == design.id }
        val usedKeys = metadata.map { it.configKey }.toSet()
        val configKey = existing?.configKey ?: generateSequence(1_000_000) { it + 1 }
            .first { it !in usedKeys }
        configStore.save(design.config.copy(appWidgetId = configKey))
        val replacement = DesignMetadata(design.id, design.name.trim(), configKey)
        val index = metadata.indexOfFirst { it.id == design.id }
        if (index >= 0) metadata[index] = replacement else metadata += replacement
        writeMetadata(metadata)
    }

    @Synchronized
    override fun delete(id: String) {
        require(id.isNotBlank())
        val metadata = readMetadata()
        val removed = metadata.firstOrNull { it.id == id } ?: return
        writeMetadata(metadata.filterNot { it.id == id })
        configStore.delete(removed.configKey)
    }

    private fun readMetadata(): List<DesignMetadata> {
        val raw = preferences.getString(KEY_DESIGNS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        DesignMetadata(
                            id = item.getString("id"),
                            name = item.getString("name"),
                            configKey = item.getInt("configKey")
                        )
                    )
                }
            }.also { items ->
                require(items.map { it.id }.distinct().size == items.size)
                require(items.map { it.configKey }.distinct().size == items.size)
            }
        }.getOrElse { error("Widget design library is unreadable; refusing to overwrite it: ${it.message}") }
    }

    private fun writeMetadata(items: List<DesignMetadata>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject()
                    .put("id", item.id)
                    .put("name", item.name)
                    .put("configKey", item.configKey)
            )
        }
        check(preferences.edit().putString(KEY_DESIGNS, array.toString()).commit()) {
            "Unable to persist widget design library"
        }
    }

    private data class DesignMetadata(
        val id: String,
        val name: String,
        val configKey: Int
    )

    companion object {
        const val PREFERENCES_NAME = "azkar_widget_design_library"
        private const val KEY_DESIGNS = "widget_designs_v1"
    }
}
