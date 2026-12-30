package ai.bfb.azkar

import android.content.Context
import ai.bfb.azkar.domain.widget.DashboardWidgetConfig
import ai.bfb.azkar.domain.widget.DashboardWidgetElement
import ai.bfb.azkar.domain.widget.DashboardWidgetLayout
import ai.bfb.azkar.domain.widget.DashboardWidgetTheme
import ai.bfb.azkar.domain.widget.toCanvasComposition
import org.json.JSONObject

internal data class WidgetTemplateSummary(
    val id: String,
    val nameArabic: String,
    val nameEnglish: String,
    val category: String,
    val sizes: List<String>,
    val elementTypes: List<String>,
    val elements: List<DashboardWidgetElement>
) {
    fun applyTo(config: DashboardWidgetConfig, theme: DashboardWidgetTheme = DashboardWidgetTheme.AURORA_B): DashboardWidgetConfig {
        val layout = when {
            sizes.contains("4x4") -> DashboardWidgetLayout.EXPANDED
            sizes.contains("4x2") -> DashboardWidgetLayout.STANDARD
            else -> DashboardWidgetLayout.COMPACT
        }
        return config.copy(
            layout = layout,
            theme = theme,
            elements = elements.ifEmpty { config.elements },
            templateId = id
        ).toCanvasComposition()
    }
}

internal object WidgetTemplateCatalog {
    fun load(context: Context): List<WidgetTemplateSummary> {
        val json = context.assets.open("widgets/catalog.v1.json")
            .bufferedReader(Charsets.UTF_8).use { JSONObject(it.readText()) }
        require(json.optInt("schemaVersion") == 1) { "Unsupported widget template catalog version." }
        require(json.optString("renderer") == "android-canvas") { "Unsupported widget renderer." }
        val templates = json.getJSONArray("templates")
        require(templates.length() >= 24) { "Widget catalog must contain at least 24 templates." }
        return buildList {
            for (index in 0 until templates.length()) {
                val item = templates.getJSONObject(index)
                val sizes = item.getJSONArray("sizes").toStringList()
                val typeList = item.getJSONArray("elements").let { array ->
                    buildList { for (i in 0 until array.length()) add(array.getJSONObject(i).getString("type")) }
                }
                val mapped = typeList.mapNotNull(::mapElement).distinct()
                add(
                    WidgetTemplateSummary(
                        id = item.getString("id"),
                        nameArabic = item.getString("name_ar"),
                        nameEnglish = item.getString("name_en"),
                        category = item.getString("category"),
                        sizes = sizes,
                        elementTypes = typeList,
                        elements = mapped
                    )
                )
            }
        }
    }

    private fun org.json.JSONArray.toStringList(): List<String> =
        (0 until length()).map { getString(it) }

    private fun mapElement(type: String): DashboardWidgetElement? = when (type) {
        "time" -> DashboardWidgetElement.CLOCK
        "date" -> DashboardWidgetElement.GREGORIAN_DATE
        "hijri" -> DashboardWidgetElement.HIJRI_DATE
        "prayer_next" -> DashboardWidgetElement.NEXT_PRAYER
        "countdown" -> DashboardWidgetElement.COUNTDOWN
        "prayer_row", "prayer_list" -> DashboardWidgetElement.PRAYER_TIMES
        "dhikr_text", "ayah", "custom_text" -> DashboardWidgetElement.SELECTED_TEXT
        "counter", "ring", "progress_bar", "streak_dots" -> DashboardWidgetElement.LINKED_COUNTER
        "qibla" -> DashboardWidgetElement.QIBLA_BEARING
        "prayer_accountability" -> DashboardWidgetElement.PRAYER_ACCOUNTABILITY
        "quran_wird_progress" -> DashboardWidgetElement.QURAN_WIRD_PROGRESS
        else -> null
    }
}
