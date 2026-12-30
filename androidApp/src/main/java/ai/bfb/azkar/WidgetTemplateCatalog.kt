package ai.bfb.azkar

import android.content.Context
import android.graphics.Color
import ai.bfb.azkar.domain.widget.DashboardWidgetBackground
import ai.bfb.azkar.domain.widget.DashboardWidgetConfig
import ai.bfb.azkar.domain.widget.DashboardWidgetElement
import ai.bfb.azkar.domain.widget.DashboardWidgetLayout
import ai.bfb.azkar.domain.widget.DashboardWidgetTheme
import ai.bfb.azkar.domain.widget.WidgetCanvasElement
import ai.bfb.azkar.domain.widget.WidgetCanvasElementKind
import ai.bfb.azkar.domain.widget.WidgetCanvasLayoutMode
import ai.bfb.azkar.domain.widget.WidgetFontPreset
import org.json.JSONObject
import kotlin.math.roundToInt

internal data class WidgetTemplateSummary(
    val id: String,
    val nameArabic: String,
    val nameEnglish: String,
    val category: String,
    val sizes: List<String>,
    val elementTypes: List<String>,
    val elements: List<DashboardWidgetElement>,
    val canvasElements: List<WidgetCanvasElement>,
    val backgroundStyle: DashboardWidgetBackground,
    val backgroundOpacityPercent: Int,
    val useArabicDigits: Boolean
) {
    fun applyTo(
        config: DashboardWidgetConfig,
        theme: DashboardWidgetTheme = DashboardWidgetTheme.AURORA_B
    ): DashboardWidgetConfig {
        val layout = when {
            sizes.contains("4x4") -> DashboardWidgetLayout.EXPANDED
            sizes.contains("4x2") -> DashboardWidgetLayout.STANDARD
            else -> DashboardWidgetLayout.COMPACT
        }
        require(canvasElements.isNotEmpty()) { "Template has no supported canvas elements: $id" }
        return config.copy(
            layout = layout,
            theme = theme,
            elements = elements.ifEmpty { config.elements },
            templateId = id,
            canvasLayoutMode = WidgetCanvasLayoutMode.FREEFORM,
            canvasElements = canvasElements,
            canvasCompositionEnabled = true,
            backgroundStyle = backgroundStyle,
            backgroundOpacityPercent = backgroundOpacityPercent,
            useArabicDigits = useArabicDigits
        )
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
                val elementArray = item.getJSONArray("elements")
                val sourceElements = (0 until elementArray.length()).map { elementArray.getJSONObject(it) }
                val typeList = sourceElements.map { it.getString("type") }
                val mapped = typeList.mapNotNull(::mapElement).distinct()
                val background = item.optJSONObject("background") ?: JSONObject()
                add(
                    WidgetTemplateSummary(
                        id = item.getString("id"),
                        nameArabic = item.getString("name_ar"),
                        nameEnglish = item.getString("name_en"),
                        category = item.getString("category"),
                        sizes = sizes,
                        elementTypes = typeList,
                        elements = mapped,
                        canvasElements = mapCanvasElements(item.getString("id"), sourceElements),
                        backgroundStyle = mapBackgroundStyle(background.optString("type")),
                        backgroundOpacityPercent = (background.optDouble("opacity", 0.92) * 100.0)
                            .roundToInt().coerceIn(20, 100),
                        useArabicDigits = sourceElements.any { it.optString("digits") == "arabic" }
                    )
                )
            }
        }
    }

    private fun org.json.JSONArray.toStringList(): List<String> =
        (0 until length()).map { getString(it) }

    private fun mapBackgroundStyle(type: String): DashboardWidgetBackground = when (type) {
        "glass", "gradient" -> DashboardWidgetBackground.GLASS
        else -> DashboardWidgetBackground.SOLID
    }

    private fun mapCanvasElements(
        templateId: String,
        source: List<JSONObject>
    ): List<WidgetCanvasElement> {
        val counterIndices = source.indices.filter { source[it].optString("type") in setOf("counter", "ring") }
        val progressIndices = source.indices.filter {
            source[it].optString("type") in setOf("progress_bar", "streak_dots", "quran_wird_progress")
        }
        val groupedIndices = if (counterIndices.isNotEmpty()) {
            (counterIndices + progressIndices).toSet()
        } else {
            progressIndices.toSet()
        }
        val result = mutableListOf<WidgetCanvasElement>()
        if (groupedIndices.isNotEmpty()) {
            val baseIndex = (counterIndices.ifEmpty { progressIndices }).minOrNull() ?: 0
            val base = source[baseIndex]
            val kind = if (counterIndices.isNotEmpty()) {
                WidgetCanvasElementKind.DHIKR_COUNTER
            } else {
                WidgetCanvasElementKind.QURAN_PROGRESS
            }
            val bounds = groupedIndices.map { source[it].normalizedBounds() }
            val left = bounds.minOf { it.x }
            val top = bounds.minOf { it.y }
            val right = bounds.maxOf { it.x + it.width }
            val bottom = bounds.maxOf { it.y + it.height }
            result += buildCanvasElement(
                templateId, baseIndex, base, kind,
                x = left, y = top, width = right - left, height = bottom - top
            )
        }
        source.forEachIndexed { index, item ->
            if (index in groupedIndices) return@forEachIndexed
            val kind = mapCanvasKind(item.optString("type")) ?: return@forEachIndexed
            val bounds = item.normalizedBounds()
            result += buildCanvasElement(
                templateId, index, item, kind,
                x = bounds.x, y = bounds.y, width = bounds.width, height = bounds.height
            )
        }
        return result.sortedBy { it.zIndex }
    }

    private data class Bounds(val x: Int, val y: Int, val width: Int, val height: Int)

    private fun JSONObject.normalizedBounds(): Bounds {
        val x = optDouble("x", 0.0).roundToInt().coerceIn(0, 99)
        val y = optDouble("y", 0.0).roundToInt().coerceIn(0, 99)
        val width = optDouble("w", 100.0).roundToInt().coerceIn(1, 100 - x)
        val height = optDouble("h", 20.0).roundToInt().coerceIn(1, 100 - y)
        return Bounds(x, y, width, height)
    }

    private fun buildCanvasElement(
        templateId: String,
        index: Int,
        item: JSONObject,
        kind: WidgetCanvasElementKind,
        x: Int,
        y: Int,
        width: Int,
        height: Int
    ): WidgetCanvasElement {
        val language = item.optString("lang", "ar")
        val (arabicFont, latinFont) = mapFontPresets(item.optString("font"), language)
        val rawColor = item.optString("color")
        val textColor = rawColor.takeIf { it.startsWith("#") }?.let {
            runCatching { Color.parseColor(it) }.getOrNull()
        }
        val text = item.optString("text").takeIf { it.isNotBlank() && it != "null" }
            ?: if (kind == WidgetCanvasElementKind.FREE_TEXT) "اكتب نصك هنا" else null
        return WidgetCanvasElement(
            id = "template-$templateId-$index-${kind.name.lowercase()}",
            kind = kind,
            x = x,
            y = y,
            width = width.coerceIn(1, 100 - x),
            height = height.coerceIn(1, 100 - y),
            zIndex = index,
            text = text,
            arabicFontFamily = arabicFont,
            latinFontFamily = latinFont,
            fontSizeSp = item.optDouble("size", 16.0).roundToInt().coerceIn(8, 64),
            textColorArgb = textColor
        )
    }

    private fun mapFontPresets(font: String, language: String): Pair<String?, String?> {
        val normalized = font.lowercase()
        val arabic = when {
            "amiri" in normalized -> WidgetFontPreset.ARABIC_AMIRI_QURAN
            "readex" in normalized -> WidgetFontPreset.ARABIC_READEX
            "ibm" in normalized -> WidgetFontPreset.ARABIC_IBM_PLEX
            else -> WidgetFontPreset.ARABIC_SYSTEM
        }
        val latin = when {
            "readex" in normalized -> WidgetFontPreset.LATIN_READEX
            "ibm" in normalized -> WidgetFontPreset.LATIN_IBM_PLEX
            else -> WidgetFontPreset.LATIN_SANS
        }
        return when (language) {
            "ar" -> arabic to null
            "en" -> null to latin
            else -> arabic to latin
        }
    }

    private fun mapCanvasKind(type: String): WidgetCanvasElementKind? = when (type) {
        "time" -> WidgetCanvasElementKind.CLOCK
        "date" -> WidgetCanvasElementKind.GREGORIAN_DATE
        "hijri" -> WidgetCanvasElementKind.HIJRI_DATE
        "prayer_next" -> WidgetCanvasElementKind.NEXT_PRAYER
        "countdown" -> WidgetCanvasElementKind.COUNTDOWN
        "prayer_row", "prayer_list" -> WidgetCanvasElementKind.PRAYER_TIMES
        "dhikr_text" -> WidgetCanvasElementKind.DHIKR_STATIC
        "ayah" -> WidgetCanvasElementKind.QURAN_VERSE
        "custom_text", "text", "shortcut" -> WidgetCanvasElementKind.FREE_TEXT
        "qibla" -> WidgetCanvasElementKind.QIBLA
        "prayer_accountability" -> WidgetCanvasElementKind.PRAYER_ACCOUNTABILITY
        "battery" -> WidgetCanvasElementKind.BATTERY
        "weather" -> WidgetCanvasElementKind.WEATHER
        "divider" -> WidgetCanvasElementKind.DIVIDER
        "spacer" -> WidgetCanvasElementKind.SPACER
        "calendar_month" -> WidgetCanvasElementKind.CALENDAR_MONTH
        "quran_wird_progress" -> WidgetCanvasElementKind.QURAN_PROGRESS
        "counter", "ring" -> WidgetCanvasElementKind.DHIKR_COUNTER
        "progress_bar", "streak_dots" -> WidgetCanvasElementKind.QURAN_PROGRESS
        else -> null
    }

    private fun mapElement(type: String): DashboardWidgetElement? = when (type) {
        "time" -> DashboardWidgetElement.CLOCK
        "date" -> DashboardWidgetElement.GREGORIAN_DATE
        "hijri" -> DashboardWidgetElement.HIJRI_DATE
        "prayer_next" -> DashboardWidgetElement.NEXT_PRAYER
        "countdown" -> DashboardWidgetElement.COUNTDOWN
        "prayer_row", "prayer_list" -> DashboardWidgetElement.PRAYER_TIMES
        "dhikr_text", "ayah", "custom_text", "battery", "weather", "text", "divider" -> DashboardWidgetElement.SELECTED_TEXT
        "counter", "ring", "progress_bar", "streak_dots" -> DashboardWidgetElement.LINKED_COUNTER
        "qibla" -> DashboardWidgetElement.QIBLA_BEARING
        "prayer_accountability" -> DashboardWidgetElement.PRAYER_ACCOUNTABILITY
        "quran_wird_progress" -> DashboardWidgetElement.QURAN_WIRD_PROGRESS
        else -> null
    }
}
