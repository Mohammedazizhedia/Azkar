package ai.bfb.azkar.data.settings

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.settings.AccessibilitySettings
import ai.bfb.azkar.domain.settings.AdhkarCardDesign
import ai.bfb.azkar.domain.settings.AppSettings
import ai.bfb.azkar.domain.settings.AppearanceMode
import ai.bfb.azkar.domain.settings.IconStyleOption
import ai.bfb.azkar.domain.settings.TimeFormatPreference
import ai.bfb.azkar.domain.settings.FontFamilyChoice
import ai.bfb.azkar.domain.settings.GlassMaterial
import ai.bfb.azkar.domain.settings.HomeAppearanceSettings
import ai.bfb.azkar.domain.settings.HomeCardStyle
import ai.bfb.azkar.domain.settings.HomeIconFamily
import ai.bfb.azkar.domain.settings.HomeDensity
import ai.bfb.azkar.domain.settings.HomeThemeMode
import ai.bfb.azkar.domain.settings.HomeBackgroundFit
import ai.bfb.azkar.domain.settings.HomeCardOverride
import org.json.JSONArray
import org.json.JSONObject
import ai.bfb.azkar.domain.settings.CompletionBehavior
import ai.bfb.azkar.domain.settings.SettingsRepository
import ai.bfb.azkar.domain.settings.ThemeId
import ai.bfb.azkar.domain.settings.ThemePaletteColors
import ai.bfb.azkar.domain.settings.ThemePaletteCustomization

/**
 * Backward-compatible adapter for the current SharedPreferences store.
 *
 * Legacy keys (palette, font_scale, global_target) remain readable and are
 * mirrored when the corresponding setting is supported by the current UI.
 */
class SharedPreferencesSettingsRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) : SettingsRepository {

    override fun load(): AppSettings {
        val appearance = enumOrDefault(
            preferences.getString(KEY_APPEARANCE_MODE, null),
            AppearanceMode.DARK
        )
        val themeId = enumOrDefault(preferences.all[KEY_THEME_ID] as? String, ThemeId.EMERALD_SANCTUARY)
        val fontScale = preferences.getFloat(KEY_FONT_SCALE, 1.0f)
            .coerceIn(AccessibilitySettings.MIN_FONT_SCALE, AccessibilitySettings.MAX_FONT_SCALE)

        val accessibility = AccessibilitySettings(
            fontScale = fontScale,
            quranFontScale = preferences.getFloat(KEY_QURAN_FONT_SCALE, 1.0f).coerceIn(AccessibilitySettings.MIN_FONT_SCALE, AccessibilitySettings.MAX_FONT_SCALE),
            fontFamily = enumOrDefault(preferences.getString(KEY_FONT_FAMILY, null), FontFamilyChoice.IBM_PLEX_ARABIC),
            adhkarFontFamily = enumOrDefault(preferences.getString(KEY_ADHKAR_FONT_FAMILY, null), FontFamilyChoice.IBM_PLEX_ARABIC),
            adhkarLetterSpacing = preferences.getFloat(KEY_ADHKAR_LETTER_SPACING, 0f).coerceIn(0f, 2f),
            lineSpacing = preferences.getFloat(KEY_LINE_SPACING, 1.0f).coerceIn(0.85f, 1.6f),
            cardCornerRadius = preferences.getFloat(KEY_CARD_RADIUS, 18f).coerceIn(8f, 30f),
            adhkarCardDesign = enumOrDefault(preferences.getString(KEY_ADHKAR_CARD_DESIGN, null), AdhkarCardDesign.NEW),
            reduceMotion = preferences.getBoolean(KEY_REDUCE_MOTION, false),
            hapticsEnabled = preferences.getBoolean(KEY_HAPTICS, true),
            soundEnabled = preferences.getBoolean(KEY_SOUND, false),
            glassEnabled = preferences.getBoolean(KEY_GLASS_ENABLED, false),
            glassOpacity = preferences.getFloat(KEY_GLASS_OPACITY, 0.76f).coerceIn(0.35f, 0.95f),
            glassGlow = preferences.getFloat(KEY_GLASS_GLOW, 0.24f).coerceIn(0f, 1f),
            glassMaterial = enumOrDefault(preferences.getString(KEY_GLASS_MATERIAL, null), GlassMaterial.FROSTED),
            glassIconScale = preferences.getFloat(KEY_GLASS_ICON_SCALE, 1.0f).coerceIn(0.8f, 1.4f)
        )

        val homeAppearance = HomeAppearanceSettings(
            cardStyle = enumOrDefault(preferences.getString(KEY_HOME_CARD_STYLE, null), HomeCardStyle.SOLID),
            cardOpacity = preferences.getFloat(KEY_HOME_CARD_OPACITY, 0.92f).coerceIn(0.35f, 1.0f),
            cardCornerRadius = preferences.getFloat(KEY_HOME_CARD_RADIUS, 20f).coerceIn(10f, 32f),
            iconFamily = enumOrDefault(preferences.getString(KEY_HOME_ICON_FAMILY, null), HomeIconFamily.SEMANTIC),
            iconScale = preferences.getFloat(KEY_HOME_ICON_SCALE, 1.0f).coerceIn(0.75f, 1.6f),
            followGlobalTypography = preferences.getBoolean(KEY_HOME_FOLLOW_GLOBAL_TYPOGRAPHY, true),
            fontScale = preferences.getFloat(KEY_HOME_FONT_SCALE, 1.0f).coerceIn(AccessibilitySettings.MIN_FONT_SCALE, AccessibilitySettings.MAX_FONT_SCALE),
            fontFamily = enumOrDefault(preferences.getString(KEY_HOME_FONT_FAMILY, null), FontFamilyChoice.IBM_PLEX_ARABIC),
            cardPaddingDp = preferences.getFloat(KEY_HOME_CARD_PADDING, 14f).coerceIn(8f, 24f),
            sectionSpacingDp = preferences.getFloat(KEY_HOME_SECTION_SPACING, 12f).coerceIn(6f, 24f),
            density = enumOrDefault(preferences.getString(KEY_HOME_DENSITY, null), HomeDensity.COMFORTABLE),
            backgroundImageUris = decodeStringList(preferences.getString(KEY_HOME_IMAGE_URIS, null)),
            selectedBackgroundImageUri = preferences.getString(KEY_HOME_SELECTED_IMAGE, "").orEmpty().takeIf { it in decodeStringList(preferences.getString(KEY_HOME_IMAGE_URIS, null)) }.orEmpty(),
            backgroundPositionX = preferences.getFloat(KEY_HOME_IMAGE_POSITION_X, 0.5f).coerceIn(0f, 1f),
            backgroundPositionY = preferences.getFloat(KEY_HOME_IMAGE_POSITION_Y, 0.5f).coerceIn(0f, 1f),
            backgroundFit = enumOrDefault(preferences.getString(KEY_HOME_IMAGE_FIT, null), HomeBackgroundFit.CROP),
            overlayOpacity = preferences.getFloat(KEY_HOME_OVERLAY_OPACITY, 0.38f).coerceIn(0.25f, 0.85f),
            fontWeight = preferences.getInt(KEY_HOME_FONT_WEIGHT, 700).coerceIn(400, 900).let { it - (it % 100) },
            lineHeightMultiplier = preferences.getFloat(KEY_HOME_LINE_HEIGHT, 1.12f).coerceIn(0.9f, 1.6f),
            letterSpacingEm = preferences.getFloat(KEY_HOME_LETTER_SPACING, 0f).coerceIn(-0.02f, 0.12f),
            cardOverrides = decodeCardOverrides(preferences.getString(KEY_HOME_CARD_OVERRIDES, null))
        )

        val storedGlobalTarget = preferences.getInt(KEY_GLOBAL_TARGET, 1).coerceAtLeast(1)
        val globalTargetMigrationDone = preferences.getBoolean(KEY_GLOBAL_TARGET_DEFAULT_MIGRATED, false)
        val globalTarget = if (!globalTargetMigrationDone && preferences.contains(KEY_GLOBAL_TARGET) && storedGlobalTarget == 33) {
            // 33 was the old hard-coded fallback, not a source-backed count. Normalize it once;
            // a value explicitly saved after this migration is always preserved.
            preferences.edit()
                .putInt(KEY_GLOBAL_TARGET, 1)
                .putBoolean(KEY_GLOBAL_TARGET_DEFAULT_MIGRATED, true)
                .apply()
            1
        } else {
            if (!globalTargetMigrationDone) preferences.edit().putBoolean(KEY_GLOBAL_TARGET_DEFAULT_MIGRATED, true).apply()
            storedGlobalTarget
        }

        return AppSettings(
            appearanceMode = appearance,
            iconStyle = enumOrDefault(preferences.getString(KEY_ICON_STYLE, null), IconStyleOption.SUBTLE_3D),
            themeId = themeId,
            themePaletteCustomizations = decodeThemePaletteCustomizations(preferences.getString(KEY_THEME_PALETTE_CUSTOMIZATIONS, null)),
            timeFormatPreference = enumOrDefault(preferences.getString(KEY_TIME_FORMAT, null), TimeFormatPreference.SYSTEM),
            accessibility = accessibility,
            homeAppearance = homeAppearance,
            globalRepetitionDefault = globalTarget,
            completionBehavior = enumOrDefault(
                preferences.getString(KEY_COMPLETION_BEHAVIOR, null),
                CompletionBehavior.KEEP_VISIBLE
            ),
            keepScreenOnInFocusMode = preferences.getBoolean(KEY_KEEP_SCREEN_ON, false),
            useIjtihadiCounts = preferences.getBoolean(KEY_USE_IJTIHADI_COUNTS, false)
        )
    }

    override fun save(settings: AppSettings) {
        val editor = preferences.edit()
            .putString(KEY_APPEARANCE_MODE, settings.appearanceMode.name)
            .putString(KEY_ICON_STYLE, settings.iconStyle.name)
            .putString(KEY_THEME_ID, settings.themeId.name)
            .putString(KEY_THEME_PALETTE_CUSTOMIZATIONS, encodeThemePaletteCustomizations(settings.themePaletteCustomizations))
            .putString(KEY_TIME_FORMAT, settings.timeFormatPreference.name)
            .putFloat(KEY_FONT_SCALE, settings.accessibility.fontScale)
            .putFloat(KEY_QURAN_FONT_SCALE, settings.accessibility.quranFontScale)
            .putString(KEY_FONT_FAMILY, settings.accessibility.fontFamily.name)
            .putString(KEY_ADHKAR_FONT_FAMILY, settings.accessibility.adhkarFontFamily.name)
            .putFloat(KEY_ADHKAR_LETTER_SPACING, settings.accessibility.adhkarLetterSpacing)
            .putFloat(KEY_LINE_SPACING, settings.accessibility.lineSpacing)
            .putFloat(KEY_CARD_RADIUS, settings.accessibility.cardCornerRadius)
            .putString(KEY_ADHKAR_CARD_DESIGN, settings.accessibility.adhkarCardDesign.name)
            .putBoolean(KEY_REDUCE_MOTION, settings.accessibility.reduceMotion)
            .putBoolean(KEY_HAPTICS, settings.accessibility.hapticsEnabled)
            .putBoolean(KEY_SOUND, settings.accessibility.soundEnabled)
            .putBoolean(KEY_GLASS_ENABLED, settings.accessibility.glassEnabled)
            .putFloat(KEY_GLASS_OPACITY, settings.accessibility.glassOpacity)
            .putFloat(KEY_GLASS_GLOW, settings.accessibility.glassGlow)
            .putString(KEY_GLASS_MATERIAL, settings.accessibility.glassMaterial.name)
            .putFloat(KEY_GLASS_ICON_SCALE, settings.accessibility.glassIconScale)
            .putInt(KEY_GLOBAL_TARGET, settings.globalRepetitionDefault)
            .putBoolean(KEY_GLOBAL_TARGET_DEFAULT_MIGRATED, true)
            .putString(KEY_COMPLETION_BEHAVIOR, settings.completionBehavior.name)
            .putBoolean(KEY_KEEP_SCREEN_ON, settings.keepScreenOnInFocusMode)
            .putBoolean(KEY_USE_IJTIHADI_COUNTS, settings.useIjtihadiCounts)
            .putString(KEY_HOME_CARD_STYLE, settings.homeAppearance.cardStyle.name)
            .putFloat(KEY_HOME_CARD_OPACITY, settings.homeAppearance.cardOpacity)
            .putFloat(KEY_HOME_CARD_RADIUS, settings.homeAppearance.cardCornerRadius)
            .putString(KEY_HOME_ICON_FAMILY, settings.homeAppearance.iconFamily.name)
            .putFloat(KEY_HOME_ICON_SCALE, settings.homeAppearance.iconScale)
            .putBoolean(KEY_HOME_FOLLOW_GLOBAL_TYPOGRAPHY, settings.homeAppearance.followGlobalTypography)
            .putFloat(KEY_HOME_FONT_SCALE, settings.homeAppearance.fontScale)
            .putString(KEY_HOME_FONT_FAMILY, settings.homeAppearance.fontFamily.name)
            .putFloat(KEY_HOME_CARD_PADDING, settings.homeAppearance.cardPaddingDp)
            .putFloat(KEY_HOME_SECTION_SPACING, settings.homeAppearance.sectionSpacingDp)
            .putString(KEY_HOME_DENSITY, settings.homeAppearance.density.name)
            .putString(KEY_HOME_IMAGE_URIS, encodeStringList(settings.homeAppearance.backgroundImageUris))
            .putString(KEY_HOME_SELECTED_IMAGE, settings.homeAppearance.selectedBackgroundImageUri)
            .putFloat(KEY_HOME_IMAGE_POSITION_X, settings.homeAppearance.backgroundPositionX)
            .putFloat(KEY_HOME_IMAGE_POSITION_Y, settings.homeAppearance.backgroundPositionY)
            .putString(KEY_HOME_IMAGE_FIT, settings.homeAppearance.backgroundFit.name)
            .putFloat(KEY_HOME_OVERLAY_OPACITY, settings.homeAppearance.overlayOpacity)
            .putInt(KEY_HOME_FONT_WEIGHT, settings.homeAppearance.fontWeight)
            .putFloat(KEY_HOME_LINE_HEIGHT, settings.homeAppearance.lineHeightMultiplier)
            .putFloat(KEY_HOME_LETTER_SPACING, settings.homeAppearance.letterSpacingEm)
            .putString(KEY_HOME_CARD_OVERRIDES, encodeCardOverrides(settings.homeAppearance.cardOverrides))

        // Permanently retire legacy palette and custom-color keys; preserve unrelated settings.
        listOf(
            KEY_LEGACY_PALETTE, KEY_CUSTOM_ACCENT, KEY_CUSTOM_BACKGROUND,
            KEY_CUSTOM_TEXT, KEY_CUSTOM_MUTED_TEXT, KEY_CUSTOM_ADHKAR_TEXT,
            KEY_HOME_BACKGROUND, KEY_HOME_SURFACE, KEY_HOME_ACCENT, KEY_HOME_OVERLAY_HEX,
            KEY_HOME_THEME_MODE, KEY_HOME_TEXT, KEY_HOME_MUTED
        ).forEach(editor::remove)
        check(editor.commit()) { "Unable to persist Azkar settings" }
    }

    private fun encodeThemePaletteCustomizations(values: Map<ThemeId, ThemePaletteCustomization>): String {
        val root = JSONObject()
        values.entries.take(12).forEach { (theme, customization) ->
            val item = JSONObject()
            fun encodeVariant(colors: ThemePaletteColors?): JSONObject? = colors?.let {
                JSONObject().put("background", it.background).put("surface", it.surface).put("accent", it.accent).put("text", it.text).put("muted", it.muted).put("secondary", it.secondary).put("tertiary", it.tertiary)
            }
            encodeVariant(customization.light)?.let { item.put("light", it) }
            encodeVariant(customization.dark)?.let { item.put("dark", it) }
            root.put(theme.name, item)
        }
        return root.toString()
    }

    private fun decodeThemePaletteCustomizations(raw: String?): Map<ThemeId, ThemePaletteCustomization> = runCatching {
        val root = JSONObject(raw ?: "{}")
        val result = linkedMapOf<ThemeId, ThemePaletteCustomization>()
        val keys = root.keys()
        fun decodeVariant(item: JSONObject?): ThemePaletteColors? = item?.let {
            runCatching { ThemePaletteColors(it.getString("background"), it.getString("surface"), it.getString("accent"), it.getString("text"), it.getString("muted"), it.optString("secondary", it.getString("accent")), it.optString("tertiary", it.optString("secondary", it.getString("accent")))) }.getOrNull()
        }
        while (keys.hasNext() && result.size < 12) {
            val themeName = keys.next()
            val theme = runCatching { ThemeId.valueOf(themeName) }.getOrNull() ?: continue
            if (theme !in ThemeId.values().take(12)) continue
            val item = root.optJSONObject(themeName) ?: continue
            val customization = runCatching {
                val light = decodeVariant(item.optJSONObject("light"))
                val dark = decodeVariant(item.optJSONObject("dark"))
                if (light == null && dark == null) null else ThemePaletteCustomization(light, dark)
            }.getOrNull() ?: continue
            result[theme] = customization
        }
        result
    }.getOrDefault(emptyMap())

    private fun encodeStringList(values: List<String>): String =
        JSONArray().apply { values.distinct().take(12).forEach(::put) }.toString()

    private fun decodeStringList(raw: String?): List<String> = runCatching {
        val array = JSONArray(raw ?: "[]")
        (0 until array.length()).mapNotNull { index -> array.optString(index).takeIf { it.startsWith("content://") || it.startsWith("azkar-home://") } }.distinct().take(12)
    }.getOrDefault(emptyList())

    private fun encodeCardOverrides(overrides: Map<String, HomeCardOverride>): String {
        val root = JSONObject()
        overrides.forEach { (key, value) ->
            val item = JSONObject()
            value.style?.let { item.put("style", it.name) }
            value.opacity?.let { item.put("opacity", it.toDouble()) }
            value.cornerRadius?.let { item.put("radius", it.toDouble()) }
            value.paddingDp?.let { item.put("padding", it.toDouble()) }
            value.sectionSpacingDp?.let { item.put("spacing", it.toDouble()) }
            value.fontScale?.let { item.put("fontScale", it.toDouble()) }
            value.iconScale?.let { item.put("iconScale", it.toDouble()) }
            root.put(key, item)
        }
        return root.toString()
    }

    private fun decodeCardOverrides(raw: String?): Map<String, HomeCardOverride> = runCatching {
        val root = JSONObject(raw ?: "{}")
        val result = linkedMapOf<String, HomeCardOverride>()
        val keys = root.keys()
        while (keys.hasNext() && result.size < 12) {
            val key = keys.next()
            if (!key.matches(Regex("^[a-z_]{2,32}$"))) continue
            val item = root.optJSONObject(key) ?: continue
            val styleName = item.optString("style")
            result[key] = HomeCardOverride(
                style = styleName.takeIf { it.isNotBlank() }?.let { runCatching { HomeCardStyle.valueOf(it) }.getOrNull() },
                opacity = item.optDouble("opacity", Double.NaN).takeIf { it.isFinite() && it in 0.0..1.0 }?.toFloat()?.coerceIn(0.35f, 1f),
                cornerRadius = item.optDouble("radius", Double.NaN).takeIf { it.isFinite() && it in 10.0..32.0 }?.toFloat(),
                paddingDp = item.optDouble("padding", Double.NaN).takeIf { it.isFinite() && it in 8.0..24.0 }?.toFloat(),
                sectionSpacingDp = item.optDouble("spacing", Double.NaN).takeIf { it.isFinite() && it in 6.0..24.0 }?.toFloat(),
                fontScale = item.optDouble("fontScale", Double.NaN).takeIf { it.isFinite() }?.toFloat()?.coerceIn(.8f, 1.5f),
                iconScale = item.optDouble("iconScale", Double.NaN).takeIf { it.isFinite() }?.toFloat()?.coerceIn(.75f, 1.6f)
            )
        }
        result
    }.getOrDefault(emptyMap())
    private inline fun <reified T : Enum<T>> enumOrDefault(value: String?, default: T): T =
        value?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: default

    private fun legacyTheme(index: Int): ThemeId = when (index.coerceIn(0, 3)) {
        1 -> ThemeId.MOONLIT_INDIGO
        2 -> ThemeId.DAWN_SANDSTONE
        3 -> ThemeId.TWILIGHT_LAVENDER
        else -> ThemeId.EMERALD_SANCTUARY
    }

    private fun legacyPaletteIndex(theme: ThemeId): Int? = when (theme) {
        ThemeId.EMERALD_SANCTUARY -> 0
        ThemeId.MOONLIT_INDIGO -> 1
        ThemeId.DAWN_SANDSTONE -> 2
        ThemeId.TWILIGHT_LAVENDER -> 3
        else -> null
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_preferences"

        private const val KEY_APPEARANCE_MODE = "appearance_mode"
        private const val KEY_ICON_STYLE = "icon_style_v1"
        private const val KEY_THEME_ID = "theme_id"
        private const val KEY_THEME_PALETTE_CUSTOMIZATIONS = "theme_palette_customizations_v1"
        private const val KEY_FONT_SCALE = "font_scale"
        private const val KEY_QURAN_FONT_SCALE = "quran_font_scale"
        private const val KEY_FONT_FAMILY = "font_family"
        private const val KEY_ADHKAR_FONT_FAMILY = "adhkar_font_family"
        private const val KEY_ADHKAR_LETTER_SPACING = "adhkar_letter_spacing"
        private const val KEY_LINE_SPACING = "line_spacing"
        private const val KEY_CARD_RADIUS = "card_corner_radius"
        private const val KEY_ADHKAR_CARD_DESIGN = "adhkar_card_design_v1"
        private const val KEY_CUSTOM_ACCENT = "custom_accent_hex"
        private const val KEY_CUSTOM_BACKGROUND = "custom_background_hex"
        private const val KEY_CUSTOM_TEXT = "custom_text_hex_v1"
        private const val KEY_CUSTOM_MUTED_TEXT = "custom_muted_text_hex_v1"
        private const val KEY_CUSTOM_ADHKAR_TEXT = "custom_adhkar_text_hex_v1"
        private const val KEY_REDUCE_MOTION = "reduce_motion"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_GLASS_ENABLED = "glass_enabled"
        private const val KEY_GLASS_OPACITY = "glass_opacity"
        private const val KEY_GLASS_GLOW = "glass_glow"
        private const val KEY_GLASS_MATERIAL = "glass_material"
        private const val KEY_GLASS_ICON_SCALE = "glass_icon_scale"
        private const val KEY_GLOBAL_TARGET = "global_target"
        private const val KEY_GLOBAL_TARGET_DEFAULT_MIGRATED = "global_target_default_migrated_v1"
        private const val KEY_COMPLETION_BEHAVIOR = "completion_behavior"
        private const val KEY_KEEP_SCREEN_ON = "keep_screen_on_focus"
        private const val KEY_USE_IJTIHADI_COUNTS = "use_ijtihadi_counts_v1"
        private const val KEY_TIME_FORMAT = "time_format_preference_v1"
        private const val KEY_LEGACY_PALETTE = "palette"
        private const val KEY_HOME_BACKGROUND = "home_background_hex_v1"
        private const val KEY_HOME_SURFACE = "home_surface_hex_v1"
        private const val KEY_HOME_ACCENT = "home_accent_hex_v1"
        private const val KEY_HOME_CARD_STYLE = "home_card_style_v1"
        private const val KEY_HOME_CARD_OPACITY = "home_card_opacity_v1"
        private const val KEY_HOME_CARD_RADIUS = "home_card_radius_v1"
        private const val KEY_HOME_ICON_FAMILY = "home_icon_family_v1"
        private const val KEY_HOME_ICON_SCALE = "home_icon_scale_v1"
        private const val KEY_HOME_FOLLOW_GLOBAL_TYPOGRAPHY = "home_follow_global_typography_v1"
        private const val KEY_HOME_FONT_SCALE = "home_font_scale_v1"
        private const val KEY_HOME_FONT_FAMILY = "home_font_family_v1"
        private const val KEY_HOME_CARD_PADDING = "home_card_padding_v1"
        private const val KEY_HOME_SECTION_SPACING = "home_section_spacing_v1"
        private const val KEY_HOME_DENSITY = "home_density_v1"
        private const val KEY_HOME_IMAGE_URIS = "home_image_uris_v1"
        private const val KEY_HOME_SELECTED_IMAGE = "home_selected_image_v1"
        private const val KEY_HOME_IMAGE_POSITION_X = "home_image_position_x_v1"
        private const val KEY_HOME_IMAGE_POSITION_Y = "home_image_position_y_v1"
        private const val KEY_HOME_IMAGE_FIT = "home_image_fit_v1"
        private const val KEY_HOME_OVERLAY_HEX = "home_overlay_hex_v1"
        private const val KEY_HOME_OVERLAY_OPACITY = "home_overlay_opacity_v1"
        private const val KEY_HOME_THEME_MODE = "home_theme_mode_v1"
        private const val KEY_HOME_TEXT = "home_text_hex_v1"
        private const val KEY_HOME_MUTED = "home_muted_hex_v1"
        private const val KEY_HOME_FONT_WEIGHT = "home_font_weight_v1"
        private const val KEY_HOME_LINE_HEIGHT = "home_line_height_v1"
        private const val KEY_HOME_LETTER_SPACING = "home_letter_spacing_v1"
        private const val KEY_HOME_CARD_OVERRIDES = "home_card_overrides_v1"
    }
}
