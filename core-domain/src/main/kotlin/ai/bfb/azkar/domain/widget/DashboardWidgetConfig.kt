package ai.bfb.azkar.domain.widget

/**
 * Configuration belongs to one Android AppWidget instance. Multiple instances may
 * use different layouts, element order, content selections, and appearance.
 */
enum class DashboardWidgetLayout { COMPACT, STANDARD, EXPANDED }
enum class DashboardWidgetBackground { SOLID, GLASS, TRANSPARENT }

/**
 * Keeps the first selected placement for each canonical dhikr when saved groups overlap.
 * Blank identities are retained independently rather than collapsing unrelated items.
 */
fun <T> distinctWidgetDhikrItemsByCanonicalId(
    items: List<T>,
    canonicalDhikrId: (T) -> String
): List<T> {
    val seen = HashSet<String>()
    return items.filter { item ->
        val canonicalId = canonicalDhikrId(item).trim()
        canonicalId.isEmpty() || seen.add(canonicalId)
    }
}

/**
 * Resolves each visible canvas counter independently. A legacy placement fallback is
 * applied only when the canvas has exactly one counter, never shared across cards.
 */
fun widgetDhikrPlacementIdsByCanvasElement(
    elements: List<WidgetCanvasElement>,
    legacyFallbackPlacementId: String?
): Map<String, List<String>> {
    val counters = elements.filter {
        it.visible && it.kind == WidgetCanvasElementKind.DHIKR_COUNTER
    }
    return counters.associate { element ->
        val configuredIds = element.linkedPlacementIds
            .ifEmpty { listOfNotNull(element.linkedPlacementId) }
        val fallbackIds = if (counters.size == 1 && configuredIds.isEmpty()) {
            listOfNotNull(legacyFallbackPlacementId)
        } else emptyList()
        element.id to (configuredIds + fallbackIds).distinct()
    }
}

/** SMART_GRID keeps elements aligned; FREEFORM stores normalized free-position coordinates. */
enum class WidgetCanvasLayoutMode { SMART_GRID, FREEFORM }

enum class WidgetCanvasElementKind {
    CLOCK, WEEKDAY, GREGORIAN_DATE, HIJRI_DATE, CALENDAR_MONTH,
    PRAYER_TIMES, NEXT_PRAYER, COUNTDOWN,
    DHIKR_STATIC, DHIKR_ROTATING, DHIKR_COUNTER,
    QURAN_VERSE, QURAN_PROGRESS, QIBLA, WEATHER, BATTERY, PRAYER_ACCOUNTABILITY, SELECTED_CONTENT,
    FREE_TEXT, DIVIDER, SPACER
}

/** Stable IDs for system font families supported by Glance RemoteViews. */
object WidgetFontPreset {
    const val ARABIC_SYSTEM = "arabic_system"
    const val ARABIC_NASKH = "arabic_naskh"
    const val ARABIC_KUFI = "arabic_kufi"
    const val ARABIC_CONDENSED = "arabic_condensed"
    const val ARABIC_MONO = "arabic_mono"
    const val ARABIC_CURSIVE = "arabic_cursive"
    const val ARABIC_AMIRI_QURAN = "arabic_amiri_quran"
    const val ARABIC_IBM_PLEX = "arabic_ibm_plex"
    const val ARABIC_NOTO_NASKH = "arabic_noto_naskh"
    const val ARABIC_NOTO_KUFI = "arabic_noto_kufi"
    const val ARABIC_READEX = "arabic_readex"
    const val LATIN_SYSTEM = "latin_system"
    const val LATIN_SANS = "latin_sans"
    const val LATIN_CONDENSED = "latin_condensed"
    const val LATIN_SERIF = "latin_serif"
    const val LATIN_MONO = "latin_mono"
    const val LATIN_CURSIVE = "latin_cursive"
    const val LATIN_READEX = "latin_readex"
    const val LATIN_IBM_PLEX = "latin_ibm_plex"
    val arabicChoices = listOf(ARABIC_SYSTEM, ARABIC_NASKH, ARABIC_KUFI, ARABIC_CONDENSED, ARABIC_MONO, ARABIC_CURSIVE, ARABIC_AMIRI_QURAN, ARABIC_IBM_PLEX, ARABIC_NOTO_NASKH, ARABIC_NOTO_KUFI, ARABIC_READEX)
    val latinChoices = listOf(LATIN_SYSTEM, LATIN_SANS, LATIN_CONDENSED, LATIN_SERIF, LATIN_MONO, LATIN_CURSIVE, LATIN_READEX, LATIN_IBM_PLEX)
    val bundledArabicChoices = listOf(ARABIC_AMIRI_QURAN, ARABIC_IBM_PLEX, ARABIC_NOTO_NASKH, ARABIC_NOTO_KUFI, ARABIC_READEX)
    val bundledLatinChoices = listOf(LATIN_READEX, LATIN_IBM_PLEX)
    fun isBundled(id: String?): Boolean = id in bundledArabicChoices || id in bundledLatinChoices
}

data class WidgetCanvasElement(
    val id: String,
    val kind: WidgetCanvasElementKind,
    /** Normalized canvas coordinates (0..100), independent of launcher pixel density. */
    val x: Int = 0,
    val y: Int = 0,
    val width: Int = 100,
    val height: Int = 20,
    val visible: Boolean = true,
    val zIndex: Int = 0,
    val text: String? = null,
    val contentId: String? = null,
    val linkedPlacementId: String? = null,
    /** Multiple independent adhkar counters may be attached to one widget card. */
    val linkedPlacementIds: List<String> = linkedPlacementId?.let(::listOf).orEmpty(),
    /** Opt this existing counter card into today's Daily Plan V2 Adhkar ledger. */
    val useDailyPlanAdhkar: Boolean = false,
    val arabicFontFamily: String? = null,
    val latinFontFamily: String? = null,
    val fontSizeSp: Int = 16,
    val textColorArgb: Int? = null,
    val backgroundColorArgb: Int? = null,
    val opacityPercent: Int = 100,
    val rotationIntervalSeconds: Int = 900
) {
    init {
        require(id.isNotBlank()) { "canvas element id must not be blank" }
        require(x in 0..99 && y in 0..99) { "canvas element origin must be within the canvas" }
        require(width in 1..100 && height in 1..100) { "canvas element size must be positive and bounded" }
        require(x + width <= 100 && y + height <= 100) { "canvas element must remain inside the canvas" }
        require(zIndex >= 0) { "canvas element zIndex must not be negative" }
        require(text == null || text.length <= 10_000) { "canvas element text is too long" }
        require(contentId == null || contentId.isNotBlank())
        require(linkedPlacementId == null || linkedPlacementId.isNotBlank())
        require(linkedPlacementIds.size <= 80 && linkedPlacementIds.all { it.isNotBlank() } && linkedPlacementIds.distinct().size == linkedPlacementIds.size)
        require(arabicFontFamily == null || arabicFontFamily.isNotBlank())
        require(latinFontFamily == null || latinFontFamily.isNotBlank())
        require(fontSizeSp in 8..64) { "font size must be between 8 and 64 sp" }
        require(opacityPercent in 0..100) { "element opacity must be between 0 and 100 percent" }
        require(rotationIntervalSeconds in 900..86_400) { "rotation interval must be between 15 minutes and 24 hours" }
    }
}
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
    val templateId: String? = null,
    val canvasLayoutMode: WidgetCanvasLayoutMode = WidgetCanvasLayoutMode.SMART_GRID,
    val canvasElements: List<WidgetCanvasElement> = emptyList(),
    /** True when this instance is rendered by the Widget Factory, including an intentionally empty canvas. */
    val canvasCompositionEnabled: Boolean = canvasElements.isNotEmpty(),
    val arabicFontFamily: String? = null,
    val latinFontFamily: String? = null,
    val motionEnabled: Boolean = true,
    /** Inherit the app's selected theme unless the user opts out for this widget instance. */
    val followAppTheme: Boolean = true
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
        require(canvasElements.map { it.id }.distinct().size == canvasElements.size) { "canvas element ids must be unique" }
        require(arabicFontFamily == null || arabicFontFamily.isNotBlank())
        require(latinFontFamily == null || latinFontFamily.isNotBlank())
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


/** A reusable design independent from any installed Android AppWidget instance. */
data class WidgetDesign(
    val id: String,
    val name: String,
    /** appWidgetId is always the neutral sentinel 0 while a design is in the library. */
    val config: DashboardWidgetConfig
) {
    init {
        require(id.isNotBlank()) { "design id must not be blank" }
        require(name.isNotBlank() && name.length <= 60) { "design name must contain 1..60 characters" }
        require(config.appWidgetId == 0) { "library designs must not own a launcher AppWidget ID" }
    }
}

interface WidgetDesignRepository {
    fun loadAll(): List<WidgetDesign>
    fun save(design: WidgetDesign)
    fun delete(id: String)
}


/** Deterministic slot selection for periodic widget content rotation. */
object WidgetContentRotation {
    /**
     * Returns -1 when there is no content. Disabled rotation always selects the
     * first item; enabled rotation advances in bounded 15-minute to 24-hour slots.
     */
    fun index(
        itemCount: Int,
        epochSeconds: Long,
        intervalSeconds: Int,
        enabled: Boolean
    ): Int {
        if (itemCount <= 0) return -1
        if (!enabled) return 0
        val interval = intervalSeconds.coerceIn(900, 86_400)
        return Math.floorDiv(epochSeconds, interval.toLong()).mod(itemCount.toLong()).toInt()
    }
}


/**
 * Converts a legacy element-list widget into the unified canvas renderer.
 * The configuration repository applies this conversion automatically on first
 * access to a legacy saved instance, then persists the canvas representation.
 */
fun DashboardWidgetConfig.toCanvasComposition(): DashboardWidgetConfig {
    val kinds = elements.flatMap { element ->
        when (element) {
            DashboardWidgetElement.ARABIC_WEEKDAY -> listOf(WidgetCanvasElementKind.WEEKDAY)
            DashboardWidgetElement.CLOCK -> listOf(WidgetCanvasElementKind.CLOCK)
            DashboardWidgetElement.GREGORIAN_DATE -> listOf(WidgetCanvasElementKind.GREGORIAN_DATE)
            DashboardWidgetElement.HIJRI_DATE -> listOf(WidgetCanvasElementKind.HIJRI_DATE)
            DashboardWidgetElement.PRAYER_TIMES -> listOf(WidgetCanvasElementKind.PRAYER_TIMES)
            DashboardWidgetElement.NEXT_PRAYER -> listOf(WidgetCanvasElementKind.NEXT_PRAYER)
            DashboardWidgetElement.COUNTDOWN -> listOf(WidgetCanvasElementKind.COUNTDOWN)
            DashboardWidgetElement.PRAYER_ACCOUNTABILITY -> listOf(WidgetCanvasElementKind.PRAYER_ACCOUNTABILITY)
            DashboardWidgetElement.SELECTED_TEXT -> listOf(WidgetCanvasElementKind.SELECTED_CONTENT)
            DashboardWidgetElement.LINKED_COUNTER -> listOf(WidgetCanvasElementKind.DHIKR_COUNTER)
            DashboardWidgetElement.QIBLA_BEARING -> listOf(WidgetCanvasElementKind.QIBLA)
            DashboardWidgetElement.QURAN_WIRD_PROGRESS -> listOf(WidgetCanvasElementKind.QURAN_PROGRESS)
        }
    }
    fun weight(kind: WidgetCanvasElementKind): Int = when (kind) {
        WidgetCanvasElementKind.CLOCK -> 18
        WidgetCanvasElementKind.PRAYER_TIMES,
        WidgetCanvasElementKind.PRAYER_ACCOUNTABILITY,
        WidgetCanvasElementKind.QURAN_PROGRESS,
        WidgetCanvasElementKind.SELECTED_CONTENT,
        WidgetCanvasElementKind.DHIKR_COUNTER -> 22
        WidgetCanvasElementKind.NEXT_PRAYER,
        WidgetCanvasElementKind.COUNTDOWN -> 14
        WidgetCanvasElementKind.WEEKDAY,
        WidgetCanvasElementKind.GREGORIAN_DATE,
        WidgetCanvasElementKind.HIJRI_DATE,
        WidgetCanvasElementKind.QIBLA -> 10
        else -> 12
    }
    val totalWeight = kinds.sumOf(::weight).coerceAtLeast(1)
    var top = 0
    val converted = kinds.mapIndexed { index, kind ->
        val height = if (index == kinds.lastIndex) {
            (100 - top).coerceAtLeast(1)
        } else {
            (weight(kind) * 100 / totalWeight).coerceAtLeast(1)
        }
        WidgetCanvasElement(
            id = "legacy-${index}-${kind.name.lowercase()}",
            kind = kind,
            x = 0,
            y = top,
            width = 100,
            height = height,
            zIndex = index
        ).also { top += height }
    }
    return copy(canvasElements = converted, canvasCompositionEnabled = true)
}
