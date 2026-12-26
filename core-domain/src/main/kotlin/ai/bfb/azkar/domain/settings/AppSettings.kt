package ai.bfb.azkar.domain.settings

/**
 * Platform-neutral settings contract. This model deliberately contains preferences only;
 * dhikr content, counters, sessions, and editorial state are stored independently.
 */
enum class AppearanceMode { SYSTEM, LIGHT, DARK }
enum class TimeFormatPreference { SYSTEM, HOUR_12, HOUR_24 }

enum class FontFamilyChoice { SYSTEM, SANS, SERIF, MONOSPACE, AMIRI_QURAN, IBM_PLEX_ARABIC, NOTO_NASKH_ARABIC, NOTO_KUFI_ARABIC }

enum class GlassMaterial { FROSTED, CRYSTAL, LIQUID, CLEAR }

enum class HomeCardStyle { SOLID, GLASS, OUTLINED, ELEVATED }

/** Global presentation choice for every Adhkar reading card. */
enum class AdhkarCardDesign { NEW, CLASSIC }
enum class HomeIconFamily { SEMANTIC, ROUNDED, DUOTONE, ISLAMIC_GEOMETRIC, SOFT_FILLED, ILLUSTRATED }
enum class HomeDensity { COMPACT, COMFORTABLE, SPACIOUS }
enum class HomeThemeMode { FOLLOW_GLOBAL, LIGHT, DARK }
enum class HomeBackgroundFit { CROP, FIT, FILL_BOUNDS }

data class HomeCardOverride(
    val style: HomeCardStyle? = null,
    val opacity: Float? = null,
    val cornerRadius: Float? = null,
    val paddingDp: Float? = null,
    val sectionSpacingDp: Float? = null,
    val accentHex: String? = null,
    val surfaceHex: String? = null,
    val fontScale: Float? = null,
    val iconScale: Float? = null
) {
    init {
        require(opacity == null || opacity.isFinite() && opacity in 0.35f..1f)
        require(cornerRadius == null || cornerRadius.isFinite() && cornerRadius in 10f..32f)
        require(paddingDp == null || paddingDp.isFinite() && paddingDp in 8f..24f)
        require(sectionSpacingDp == null || sectionSpacingDp.isFinite() && sectionSpacingDp in 6f..24f)
        require(accentHex == null || accentHex.matches(Regex("^#[0-9A-Fa-f]{6}$")))
        require(surfaceHex == null || surfaceHex.matches(Regex("^#[0-9A-Fa-f]{6}$")))
        require(fontScale == null || fontScale.isFinite() && fontScale in 0.8f..1.5f)
        require(iconScale == null || iconScale.isFinite() && iconScale in 0.75f..1.6f)
    }
}

data class HomeAppearanceSettings(
    val backgroundHex: String = "",
    val surfaceHex: String = "",
    val accentHex: String = "",
    val cardStyle: HomeCardStyle = HomeCardStyle.SOLID,
    val cardOpacity: Float = 0.92f,
    val cardCornerRadius: Float = 16f,
    val iconFamily: HomeIconFamily = HomeIconFamily.SEMANTIC,
    val iconScale: Float = 1.0f,
    val followGlobalTypography: Boolean = true,
    val fontScale: Float = 1.0f,
    val fontFamily: FontFamilyChoice = FontFamilyChoice.IBM_PLEX_ARABIC,
    val cardPaddingDp: Float = 14f,
    val sectionSpacingDp: Float = 12f,
    val density: HomeDensity = HomeDensity.COMFORTABLE,
    val backgroundImageUris: List<String> = emptyList(),
    val selectedBackgroundImageUri: String = "",
    val backgroundPositionX: Float = 0.5f,
    val backgroundPositionY: Float = 0.5f,
    val backgroundFit: HomeBackgroundFit = HomeBackgroundFit.CROP,
    val overlayHex: String = "#0A100E",
    val overlayOpacity: Float = 0.38f,
    val themeMode: HomeThemeMode = HomeThemeMode.FOLLOW_GLOBAL,
    val textHex: String = "",
    val mutedHex: String = "",
    val fontWeight: Int = 700,
    val lineHeightMultiplier: Float = 1.12f,
    val letterSpacingEm: Float = 0f,
    val cardOverrides: Map<String, HomeCardOverride> = emptyMap()
) {
    init {
        require(backgroundHex.isEmpty() || backgroundHex.matches(Regex("^#[0-9A-Fa-f]{6}$"))) { "Invalid Home background color" }
        require(surfaceHex.isEmpty() || surfaceHex.matches(Regex("^#[0-9A-Fa-f]{6}$"))) { "Invalid Home surface color" }
        require(accentHex.isEmpty() || accentHex.matches(Regex("^#[0-9A-Fa-f]{6}$"))) { "Invalid Home accent color" }
        require(cardOpacity.isFinite() && cardOpacity in 0.35f..1.0f) { "Home card opacity out of range" }
        require(cardCornerRadius.isFinite() && cardCornerRadius in 10f..32f) { "Home card radius out of range" }
        require(iconScale.isFinite() && iconScale in 0.75f..1.6f) { "Home icon scale out of range" }
        require(fontScale.isFinite() && fontScale in AccessibilitySettings.MIN_FONT_SCALE..AccessibilitySettings.MAX_FONT_SCALE) { "Home font scale out of range" }
        require(cardPaddingDp.isFinite() && cardPaddingDp in 8f..24f) { "Home card padding out of range" }
        require(sectionSpacingDp.isFinite() && sectionSpacingDp in 6f..24f) { "Home section spacing out of range" }
        require(backgroundImageUris.size <= 12 && backgroundImageUris.all { it.startsWith("content://") || it.startsWith("azkar-home://") }) { "Invalid Home image library" }
        require(backgroundPositionX.isFinite() && backgroundPositionX in 0f..1f) { "Invalid Home background horizontal position" }
        require(backgroundPositionY.isFinite() && backgroundPositionY in 0f..1f) { "Invalid Home background vertical position" }
        require(selectedBackgroundImageUri.isEmpty() || selectedBackgroundImageUri in backgroundImageUris) { "Selected Home image must exist in library" }
        require(overlayHex.matches(Regex("^#[0-9A-Fa-f]{6}$"))) { "Invalid Home overlay color" }
        require(overlayOpacity.isFinite() && overlayOpacity in 0.25f..0.85f) { "Home overlay opacity out of range" }
        require(textHex.isEmpty() || textHex.matches(Regex("^#[0-9A-Fa-f]{6}$"))) { "Invalid Home text color" }
        require(mutedHex.isEmpty() || mutedHex.matches(Regex("^#[0-9A-Fa-f]{6}$"))) { "Invalid Home muted color" }
        require(fontWeight in 400..900 && fontWeight % 100 == 0) { "Home font weight out of range" }
        require(lineHeightMultiplier.isFinite() && lineHeightMultiplier in 0.9f..1.6f) { "Home line height out of range" }
        require(letterSpacingEm.isFinite() && letterSpacingEm in -0.02f..0.12f) { "Home letter spacing out of range" }
        require(cardOverrides.size <= 12 && cardOverrides.keys.all { it.matches(Regex("^[a-z_]{2,32}$")) }) { "Invalid Home card override keys" }
    }
}

enum class ThemeId {
    EMERALD_SANCTUARY,
    MOONLIT_INDIGO,
    DAWN_SANDSTONE,
    JADE_HORIZON,
    OBSIDIAN_HALO,
    PEARL_AND_SAGE,
    TWILIGHT_PLUM,
    DESERT_NIGHT,
    SAGE_HARMONY,
    EVENING_ROSE,
    SERENE_GRAY,
    SOFT_BEIGE,
    TWILIGHT_LAVENDER,
    DUSTY_ROSE,
    DUNE_WARMTH,
    MIST_AQUA,
    EMERALD_DIGITAL,
    SKY_DIGITAL,
    GOLD_DIGITAL,
    VIOLET_DIGITAL,
    NATURE_DIGITAL,
    NIGHT_DIGITAL,
    MINT_GLASS,
    SKY_GLASS,
    LAVENDER_GLASS,
    PEARL_GLASS,
    SAGE_GLASS,
    SMOKE_GLASS,
    AURORA_A,
    AURORA_B
}

enum class CompletionBehavior {
    KEEP_VISIBLE,
    HIDE_WITH_UNDO,
    HIDE_ON_SWIPE,
    ADVANCE_WITH_UNDO
}

data class AccessibilitySettings(
    val fontScale: Float = 1.0f,
    val quranFontScale: Float = 1.0f,
    val fontFamily: FontFamilyChoice = FontFamilyChoice.IBM_PLEX_ARABIC,
    val adhkarFontFamily: FontFamilyChoice = FontFamilyChoice.IBM_PLEX_ARABIC,
    val adhkarLetterSpacing: Float = 0f,
    val lineSpacing: Float = 1.0f,
    val cardCornerRadius: Float = 18f,
    val adhkarCardDesign: AdhkarCardDesign = AdhkarCardDesign.NEW,
    val customAccentHex: String = "",
    val customBackgroundHex: String = "",
    val customTextHex: String = "",
    val customMutedHex: String = "",
    val customAdhkarTextHex: String = "",
    val reduceMotion: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val glassEnabled: Boolean = false,
    val glassOpacity: Float = 0.76f,
    val glassGlow: Float = 0.24f,
    val glassMaterial: GlassMaterial = GlassMaterial.FROSTED,
    val glassIconScale: Float = 1.0f
) {
    init {
        require(fontScale.isFinite() && fontScale in MIN_FONT_SCALE..MAX_FONT_SCALE) { "fontScale out of range" }
        require(quranFontScale.isFinite() && quranFontScale in MIN_FONT_SCALE..MAX_FONT_SCALE) { "quranFontScale out of range" }
        require(lineSpacing.isFinite() && lineSpacing in 0.85f..1.6f) { "lineSpacing out of range" }
        require(adhkarLetterSpacing.isFinite() && adhkarLetterSpacing in 0f..2f) { "adhkarLetterSpacing out of range" }
        require(cardCornerRadius.isFinite() && cardCornerRadius in 8f..30f) { "cardCornerRadius out of range" }
        require(glassOpacity.isFinite() && glassOpacity in 0.35f..0.95f) { "glassOpacity out of range" }
        require(glassGlow.isFinite() && glassGlow in 0f..1f) { "glassGlow out of range" }
        require(glassIconScale.isFinite() && glassIconScale in 0.8f..1.4f) { "glassIconScale out of range" }
        require(customAccentHex.isEmpty() || customAccentHex.matches(Regex("^#[0-9A-Fa-f]{6}$"))) { "Invalid accent color" }
        require(customBackgroundHex.isEmpty() || customBackgroundHex.matches(Regex("^#[0-9A-Fa-f]{6}$"))) { "Invalid background color" }
        require(customTextHex.isEmpty() || customTextHex.matches(Regex("^#[0-9A-Fa-f]{6}$"))) { "Invalid text color" }
        require(customMutedHex.isEmpty() || customMutedHex.matches(Regex("^#[0-9A-Fa-f]{6}$"))) { "Invalid muted text color" }
        require(customAdhkarTextHex.isEmpty() || customAdhkarTextHex.matches(Regex("^#[0-9A-Fa-f]{6}$"))) { "Invalid adhkar text color" }
    }

    companion object {
        const val MIN_FONT_SCALE = 0.80f
        const val MAX_FONT_SCALE = 2.00f
    }
}

data class AppSettings(
    val appearanceMode: AppearanceMode = AppearanceMode.DARK,
    val timeFormatPreference: TimeFormatPreference = TimeFormatPreference.SYSTEM,
    val themeId: ThemeId = ThemeId.EMERALD_SANCTUARY,
    val accessibility: AccessibilitySettings = AccessibilitySettings(),
    val globalRepetitionDefault: Int = 1,
    val completionBehavior: CompletionBehavior = CompletionBehavior.KEEP_VISIBLE,
    val keepScreenOnInFocusMode: Boolean = false,
    /** Uses the separate personal/ijtihadi repetition values only when explicitly enabled. */
    val useIjtihadiCounts: Boolean = false,
    val homeAppearance: HomeAppearanceSettings = HomeAppearanceSettings()
) {
    init {
        require(globalRepetitionDefault >= 1) { "global repetition default must be positive" }
    }
}

/**
 * Persistence boundary. Implementations must update settings without mutating
 * counter progress, content packages, favorites, notes, or session records.
 */
interface SettingsRepository {
    fun load(): AppSettings
    fun save(settings: AppSettings)
}
