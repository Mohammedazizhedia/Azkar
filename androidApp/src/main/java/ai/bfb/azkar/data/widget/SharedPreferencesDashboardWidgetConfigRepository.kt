package ai.bfb.azkar.data.widget

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.widget.DashboardWidgetConfig
import ai.bfb.azkar.domain.widget.DashboardWidgetBackground
import ai.bfb.azkar.domain.widget.DashboardWidgetConfigRepository
import ai.bfb.azkar.domain.widget.DashboardWidgetElement
import ai.bfb.azkar.domain.widget.DashboardWidgetLayout
import ai.bfb.azkar.domain.widget.DashboardWidgetTheme
import ai.bfb.azkar.domain.widget.WidgetCanvasLayoutMode
import ai.bfb.azkar.domain.widget.WidgetCanvasElement
import ai.bfb.azkar.domain.widget.WidgetCanvasElementKind
import ai.bfb.azkar.domain.widget.toCanvasComposition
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
        val normalized = if (config.canvasCompositionEnabled) config else config.toCanvasComposition()
        val all = readAll().associateBy { it.appWidgetId }.toMutableMap()
        all[normalized.appWidgetId] = normalized
        writeAll(all.values)
    }

    @Synchronized
    override fun delete(appWidgetId: Int) {
        require(appWidgetId >= 0)
        writeAll(readAll().filterNot { it.appWidgetId == appWidgetId })
    }

    private fun readAll(): List<DashboardWidgetConfig> {
        val raw = preferences.getString(KEY_CONFIGS, null) ?: return emptyList()
        val decoded = runCatching {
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
                            templateId = json.optString("templateId").takeIf { it.isNotBlank() && it != "null" },
                            canvasLayoutMode = runCatching { WidgetCanvasLayoutMode.valueOf(json.optString("canvasLayoutMode", WidgetCanvasLayoutMode.SMART_GRID.name)) }.getOrDefault(WidgetCanvasLayoutMode.SMART_GRID),
                            canvasCompositionEnabled = json.optBoolean(
                                "canvasCompositionEnabled",
                                json.optJSONArray("canvasElements")?.length()?.let { it > 0 } ?: false
                            ),
                            canvasElements = json.optJSONArray("canvasElements")?.let { array -> (0 until array.length()).map { index ->
                                val item = array.getJSONObject(index)
                                WidgetCanvasElement(
                                    id = item.getString("id"),
                                    kind = WidgetCanvasElementKind.valueOf(item.getString("kind")),
                                    x = item.optInt("x", 0), y = item.optInt("y", 0),
                                    width = item.optInt("width", 100), height = item.optInt("height", 20),
                                    visible = item.optBoolean("visible", true), zIndex = item.optInt("zIndex", 0),
                                    text = item.optString("text").takeIf { it.isNotBlank() && it != "null" },
                                    contentId = item.optString("contentId").takeIf { it.isNotBlank() && it != "null" },
                                    linkedPlacementId = item.optString("linkedPlacementId").takeIf { it.isNotBlank() && it != "null" },
                                    linkedPlacementIds = item.optJSONArray("linkedPlacementIds")?.let { ids -> (0 until ids.length()).map { ids.getString(it) } }
                                        ?: item.optString("linkedPlacementId").takeIf { it.isNotBlank() && it != "null" }?.let(::listOf).orEmpty(),
                                    useDailyPlanAdhkar = item.optBoolean("useDailyPlanAdhkar", false),
                                    arabicFontFamily = item.optString("arabicFontFamily").takeIf { it.isNotBlank() && it != "null" },
                                    latinFontFamily = item.optString("latinFontFamily").takeIf { it.isNotBlank() && it != "null" },
                                    fontSizeSp = item.optInt("fontSizeSp", 16),
                                    textColorArgb = if (item.has("textColorArgb") && !item.isNull("textColorArgb")) item.getInt("textColorArgb") else null,
                                    backgroundColorArgb = if (item.has("backgroundColorArgb") && !item.isNull("backgroundColorArgb")) item.getInt("backgroundColorArgb") else null,
                                    opacityPercent = item.optInt("opacityPercent", 100),
                                    rotationIntervalSeconds = item.optInt("rotationIntervalSeconds", 900).coerceIn(900, 86_400)
                                )
                            } }.orEmpty(),
                            arabicFontFamily = json.optString("arabicFontFamily").takeIf { it.isNotBlank() && it != "null" },
                            latinFontFamily = json.optString("latinFontFamily").takeIf { it.isNotBlank() && it != "null" },
                            motionEnabled = json.optBoolean("motionEnabled", true),
                            followAppTheme = json.optBoolean("followAppTheme", true)
                        )
                    )
                }
            }
        }.getOrElse { error("Dashboard widget configuration is unreadable; refusing to overwrite it: ${it.message}") }
        // Upgrade saved legacy instances in-place on first access. This preserves the
        // same AppWidget ID and user settings while making the canvas renderer canonical.
        val migrated = decoded.map { config ->
            if (config.canvasCompositionEnabled) config else config.toCanvasComposition()
        }
        if (migrated != decoded) writeAll(migrated)
        return migrated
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
                    .put("canvasLayoutMode", config.canvasLayoutMode.name)
                    .put("canvasCompositionEnabled", config.canvasCompositionEnabled)
                    .put("canvasElements", JSONArray().also { values -> config.canvasElements.forEach { element ->
                        values.put(JSONObject()
                            .put("id", element.id).put("kind", element.kind.name)
                            .put("x", element.x).put("y", element.y).put("width", element.width).put("height", element.height)
                            .put("visible", element.visible).put("zIndex", element.zIndex)
                            .put("text", element.text ?: JSONObject.NULL).put("contentId", element.contentId ?: JSONObject.NULL)
                            .put("linkedPlacementId", element.linkedPlacementId ?: JSONObject.NULL)
                            .put("linkedPlacementIds", JSONArray(element.linkedPlacementIds))
                            .put("useDailyPlanAdhkar", element.useDailyPlanAdhkar)
                            .put("arabicFontFamily", element.arabicFontFamily ?: JSONObject.NULL)
                            .put("latinFontFamily", element.latinFontFamily ?: JSONObject.NULL)
                            .put("fontSizeSp", element.fontSizeSp)
                            .put("textColorArgb", element.textColorArgb ?: JSONObject.NULL)
                            .put("backgroundColorArgb", element.backgroundColorArgb ?: JSONObject.NULL)
                            .put("opacityPercent", element.opacityPercent)
                            .put("rotationIntervalSeconds", element.rotationIntervalSeconds))
                    } })
                    .put("arabicFontFamily", config.arabicFontFamily ?: JSONObject.NULL)
                    .put("latinFontFamily", config.latinFontFamily ?: JSONObject.NULL)
                    .put("motionEnabled", config.motionEnabled)
                    .put("followAppTheme", config.followAppTheme)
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
