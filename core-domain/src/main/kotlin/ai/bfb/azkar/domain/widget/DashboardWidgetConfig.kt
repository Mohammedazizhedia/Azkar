package ai.bfb.azkar.domain.widget

/**
 * Configuration belongs to one Android AppWidget instance. Multiple instances may
 * use different layouts, element order, content selections, and appearance.
 */
enum class DashboardWidgetLayout { COMPACT, STANDARD, EXPANDED }
enum class DashboardWidgetBackground { SOLID, GLASS, TRANSPARENT }
enum class DashboardWidgetTheme {
    FOLLOW_APP, LIGHT, DARK, AURORA_A, AURORA_B,
    EMERALD_SANCTUARY, MOONLIT_INDIGO, DAWN_SANDSTONE, JADE_HORIZON,
    OBSIDIAN_HALO, PEARL_SAGE, TWILIGHT_PLUM, DESERT_NIGHT,
    SAGE_HARMONY, EVENING_ROSE, SERENE_GRAY, SOFT_BEIGE,
    TWILIGHT_LAVENDER, DUSTY_ROSE, DUNE_WARMTH, MIST_AQUA,
    EMERALD_DIGITAL, SKY_DIGITAL, GOLD_DIGITAL, VIOLET_DIGITAL, NATURE_DIGITAL, NIGHT_DIGITAL,
    MINT_GLASS, SKY_GLASS, LAVENDER_GLASS, PEARL_GLASS, SAGE_GLASS, SMOKE_GLASS
}
enum class DashboardWidgetElement {
    ARABIC_WEEKDAY, CLOCK, GREGORIAN_DATE, HIJRI_DATE,
    PRAYER_TIMES, NEXT_PRAYER, COUNTDOWN, PRAYER_ACCOUNTABILITY, SELECTED_TEXT, LINKED_COUNTER, QIBLA_BEARING,
    QURAN_WIRD_PROGRESS
}

data class DashboardWidgetConfig(
    val appWidgetId: Int,
    val layout: DashboardWidgetLayout = DashboardWidgetLayout.STANDARD,
    val theme: DashboardWidgetTheme = DashboardWidgetTheme.FOLLOW_APP,
    val elements: List<DashboardWidgetElement> = listOf(
        DashboardWidgetElement.ARABIC_WEEKDAY,
        DashboardWidgetElement.CLOCK,
        DashboardWidgetElement.GREGORIAN_DATE,
        DashboardWidgetElement.HIJRI_DATE,
        DashboardWidgetElement.PRAYER_TIMES,
        DashboardWidgetElement.NEXT_PRAYER,
        DashboardWidgetElement.COUNTDOWN
    ),
    val selectedContentIds: List<String> = emptyList(),
    val useArabicDigits: Boolean = true,
    val hijriAdjustmentDays: Int = 0,
    val showSeconds: Boolean = false,
    val linkedDhikrPlacementId: String? = null,
    val backgroundStyle: DashboardWidgetBackground = DashboardWidgetBackground.SOLID,
    val backgroundOpacityPercent: Int = 78,
    val templateId: String? = null
) {
    init {
        require(appWidgetId >= 0) { "appWidgetId must not be negative" }
        require(elements.isNotEmpty()) { "at least one dashboard element is required" }
        require(elements.distinct().size == elements.size) { "dashboard elements must be unique" }
        require(selectedContentIds.size <= MAX_SELECTED_CONTENTS)
        require(selectedContentIds.all { it.isNotBlank() })
        require(linkedDhikrPlacementId == null || linkedDhikrPlacementId.isNotBlank())
        require(backgroundOpacityPercent in 20..100) { "background opacity must be between 20 and 100 percent" }
        require(templateId == null || templateId.isNotBlank()) { "template id must not be blank" }
        require(hijriAdjustmentDays in -2..2) { "Hijri adjustment must be between -2 and +2 days" }
    }

    companion object {
        const val MAX_SELECTED_CONTENTS = 8
    }
}

interface DashboardWidgetConfigRepository {
    fun load(appWidgetId: Int): DashboardWidgetConfig?
    fun loadAll(): List<DashboardWidgetConfig>
    fun save(config: DashboardWidgetConfig)
    fun delete(appWidgetId: Int)
}
