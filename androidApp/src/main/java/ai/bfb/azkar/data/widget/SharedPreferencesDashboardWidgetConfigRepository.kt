package ai.bfb.azkar.data.widget

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.widget.DashboardWidgetConfig
import ai.bfb.azkar.domain.widget.DashboardWidgetBackground
import ai.bfb.azkar.domain.widget.DashboardWidgetConfigRepository
import ai.bfb.azkar.domain.widget.DashboardWidgetElement
import ai.bfb.azkar.domain.widget.DashboardWidgetLayout
import ai.bfb.azkar.domain.widget.DashboardWidgetTheme
import org.json.JSONArray
import org.json.JSONObject

/** Stores one independent configuration per launcher AppWidget ID. */
class SharedPreferencesDashboardWidgetConfigRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) : DashboardWidgetConfigRepository {

    @Synchronized
    override fun load(appWidgetId: Int): DashboardWidgetConfig? =
        readAll().firstOrNull { it.appWidgetId == appWidgetId }

    @Synchronized
    override fun loadAll(): List<DashboardWidgetConfig> = readAll().sortedBy { it.appWidgetId }

    @Synchronized
    override fun save(config: DashboardWidgetConfig) {
        val all = readAll().associateBy { it.appWidgetId }.toMutableMap()
        all[config.appWidgetId] = config
        writeAll(all.values)
    }

    @Synchronized
    override fun delete(appWidgetId: Int) {
        require(appWidgetId >= 0)
        writeAll(readAll().filterNot { it.appWidgetId == appWidgetId })
    }

    private fun readAll(): List<DashboardWidgetConfig> {
        val raw = preferences.getString(KEY_CONFIGS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val json = array.getJSONObject(i)
                    val elements = json.getJSONArray("elements")
                    val selected = json.getJSONArray("selectedContentIds")
                    add(
                        DashboardWidgetConfig(
                            appWidgetId = json.getInt("appWidgetId"),
                            layout = DashboardWidgetLayout.valueOf(json.getString("layout")),
                            theme = DashboardWidgetTheme.valueOf(json.getString("theme")),
                            elements = (0 until elements.length()).map {
                                DashboardWidgetElement.valueOf(elements.getString(it))
                            },
                            selectedContentIds = (0 until selected.length()).map { selected.getString(it) },
                            useArabicDigits = json.optBoolean("useArabicDigits", true),
                            hijriAdjustmentDays = json.optInt("hijriAdjustmentDays", 0),
                            showSeconds = json.optBoolean("showSeconds", false),
                            linkedDhikrPlacementId = if (json.has("linkedDhikrPlacementId") && !json.isNull("linkedDhikrPlacementId")) json.getString("linkedDhikrPlacementId") else null,
                            backgroundStyle = runCatching { DashboardWidgetBackground.valueOf(json.optString("backgroundStyle", DashboardWidgetBackground.SOLID.name)) }.getOrDefault(DashboardWidgetBackground.SOLID),
                            backgroundOpacityPercent = json.optInt("backgroundOpacityPercent", 78).coerceIn(20, 100),
                            templateId = json.optString("templateId").takeIf { it.isNotBlank() && it != "null" }
                        )
                    )
                }
            }
        }.getOrElse { error("Dashboard widget configuration is unreadable; refusing to overwrite it: ${it.message}") }
    }

    private fun writeAll(configs: Collection<DashboardWidgetConfig>) {
        val array = JSONArray()
        configs.sortedBy { it.appWidgetId }.forEach { config ->
            val elements = JSONArray().also { values -> config.elements.forEach { values.put(it.name) } }
            val selected = JSONArray().also { values -> config.selectedContentIds.forEach(values::put) }
            array.put(
                JSONObject()
                    .put("appWidgetId", config.appWidgetId)
                    .put("layout", config.layout.name)
                    .put("theme", config.theme.name)
                    .put("elements", elements)
                    .put("selectedContentIds", selected)
                    .put("useArabicDigits", config.useArabicDigits)
                    .put("hijriAdjustmentDays", config.hijriAdjustmentDays)
                    .put("showSeconds", config.showSeconds)
                    .put("linkedDhikrPlacementId", config.linkedDhikrPlacementId ?: JSONObject.NULL)
                    .put("backgroundStyle", config.backgroundStyle.name)
                    .put("backgroundOpacityPercent", config.backgroundOpacityPercent)
                    .put("templateId", config.templateId ?: JSONObject.NULL)
            )
        }
        check(preferences.edit().putString(KEY_CONFIGS, array.toString()).commit()) {
            "Unable to persist dashboard widget configuration"
        }
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_dashboard_widgets"
        private const val KEY_CONFIGS = "dashboard_widget_configs_v1"
    }
}
