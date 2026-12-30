package ai.bfb.azkar

import androidx.compose.foundation.background
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ai.bfb.azkar.domain.settings.ThemeId
import ai.bfb.azkar.domain.settings.ThemePaletteCustomization
import ai.bfb.azkar.domain.settings.ThemePaletteColors

/**
 * Shared visual tokens for Azkar themes; palette order remains aligned with ThemeId ordinals.
 * Keep UI colors, spacing, radii, and motion timings here rather than inside screens.
 */
internal data class Palette(
    val name: String,
    val background: Color,
    val surface: Color,
    val accent: Color,
    val text: Color,
    val muted: Color,
    val glassGlow: Float = 0.24f,
    val adhkarText: Color = accent,
    val secondary: Color = accent,
    val tertiary: Color = secondary
)

/** Foreground and semantic roles derived from the active theme palette. */
private fun Color.themeLuminance(): Double {
    fun linear(channel: Float): Double = if (channel <= 0.04045f) channel / 12.92 else Math.pow(((channel + 0.055f) / 1.055f).toDouble(), 2.4)
    return 0.2126 * linear(red) + 0.7152 * linear(green) + 0.0722 * linear(blue)
}

private fun themeContrast(first: Color, second: Color): Double {
    val a = first.themeLuminance()
    val b = second.themeLuminance()
    return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
}

internal val Palette.onAccent: Color
    get() = if (themeContrast(Color.White, accent) >= themeContrast(Color.Black, accent)) Color.White else Color.Black

internal val Palette.success: Color
    get() = if (background.themeLuminance() < 0.5) Color(0xFF83D5B1) else Color(0xFF237A59)

internal val Palette.successContainer: Color
    get() = success.copy(alpha = 0.14f)

/** Restrained metallic-gold treatment for the matte dark/gold identity. */
internal data class MatteGold3D(
    val highlight: Color,
    val midtone: Color,
    val body: Color,
    val shade: Color,
    val deepShade: Color
) {
    /** Full metallic relief gradient for strokes and narrow accent details. */
    fun brush(): Brush = Brush.linearGradient(
        listOf(highlight, midtone, body, shade, deepShade, shade, midtone)
    )

    /** Low-strength gold relief blended into a matte base; never turns a card glossy. */
    fun surfaceBrush(base: Color, strength: Float = 0.12f): Brush {
        val amount = strength.coerceIn(0f, 0.28f)
        return Brush.linearGradient(
            listOf(
                androidx.compose.ui.graphics.lerp(base, highlight, amount * 0.78f),
                androidx.compose.ui.graphics.lerp(base, midtone, amount),
                androidx.compose.ui.graphics.lerp(base, body, amount * 0.72f),
                androidx.compose.ui.graphics.lerp(base, deepShade, amount * 0.62f),
                androidx.compose.ui.graphics.lerp(base, shade, amount * 0.55f)
            )
        )
    }
}

internal fun matteGold3D(accent: Color, isDark: Boolean): MatteGold3D {
    val goldAccent = accent.red > accent.green && accent.green > accent.blue &&
        accent.red - accent.blue > 0.12f
    val gold = if (goldAccent) accent else if (isDark) Color(0xFFC5A15C) else Color(0xFF9B773D)
    return if (isDark) MatteGold3D(
        highlight = Color(0xFFE7D09A),
        midtone = gold.copy(red = (gold.red + 0.10f).coerceAtMost(1f), green = (gold.green + 0.08f).coerceAtMost(1f)),
        body = gold,
        shade = Color(0xFF80602F),
        deepShade = Color(0xFF49351B)
    ) else MatteGold3D(
        highlight = Color(0xFFD9BD82),
        midtone = gold.copy(red = (gold.red + 0.06f).coerceAtMost(1f)),
        body = gold,
        shade = Color(0xFF76582D),
        deepShade = Color(0xFF4B381D)
    )
}

internal fun Palette.matteGold3D(isDark: Boolean): MatteGold3D = matteGold3D(accent, isDark)

internal fun Color.isMatteGoldAccent(): Boolean =
    red > green && green > blue && red - blue > 0.12f

/** Embossed primary-button face for dark gold palettes; leaves every other theme untouched. */
internal fun Modifier.matteGoldReliefButton(
    palette: Palette,
    enabled: Boolean = true,
    cornerRadiusDp: Float = 9f
): Modifier {
    val unifiedGold = palette.accent.isMatteGoldAccent()
    if (!unifiedGold) return this
    val darkSurface = palette.background.red + palette.background.green + palette.background.blue < 1.5f
    val gold = matteGold3D(palette.accent, darkSurface)
    return drawBehind {
        val radius = cornerRadiusDp.dp.toPx()
        val corner = androidx.compose.ui.geometry.CornerRadius(radius, radius)
        if (enabled) {
            drawRoundRect(brush = gold.brush(), cornerRadius = corner)
            drawRoundRect(
                color = gold.deepShade.copy(alpha = 0.58f),
                topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - 1.6.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(size.width, 1.6.dp.toPx()),
                cornerRadius = corner
            )
            drawRoundRect(
                color = gold.highlight.copy(alpha = 0.38f),
                topLeft = androidx.compose.ui.geometry.Offset(1.dp.toPx(), 1.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius * 0.82f, radius * 0.82f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(0.7.dp.toPx())
            )
        } else {
            drawRoundRect(color = palette.surface, cornerRadius = corner)
        }
    }
}

internal object AzkarVisualTokens {
    const val CARD_RADIUS_DP = 16
    const val LARGE_CARD_RADIUS_DP = 20
    const val A_CARD_RADIUS_DP = 22
    const val B_CARD_RADIUS_DP = 26
    const val A_BUTTON_RADIUS_DP = 16
    const val B_ICON_BUTTON_RADIUS_DP = 999
    const val MIN_TOUCH_TARGET_DP = 44
    const val REDUCED_MOTION_DURATION_MS = 0
    const val BUTTON_RADIUS_DP = 16
    const val ICON_TOUCH_TARGET_DP = 44
    const val SCREEN_HORIZONTAL_PADDING_DP = 18
    const val SECTION_GAP_DP = 16
    const val CARD_GAP_DP = 12
    const val CONTENT_MAX_WIDTH_DP = 720
    const val MOTION_DURATION_MS = 200
    const val QURAN_FONT_SIZE_SP = 22
    const val QURAN_LINE_HEIGHT_SP = 45

    // Daily Plan V2: shared matte-card geometry and depth.
    const val DAILY_PLAN_OUTER_RADIUS_DP = 26
    const val DAILY_PLAN_CARD_RADIUS_DP = 20
    const val DAILY_PLAN_CARD_ELEVATION_DP = 7
    const val DAILY_PLAN_SECTION_GAP_DP = 12
    const val DAILY_PLAN_AXIS_GAP_DP = 10
    const val DAILY_PLAN_ACCENT_BAR_HEIGHT_DP = 4
    const val DAILY_PLAN_MIN_TOUCH_TARGET_DP = 48

    data class Colors(
        val background: Color,
        val surface: Color,
        val surface2: Color,
        val line: Color,
        val text: Color,
        val muted: Color,
        val primary: Color,
        val secondary: Color,
        val gold: Color
    )

    private data class ThemePreset(val light: Palette, val dark: Palette)

    private fun preset(
        name: String,
        lightBackground: Long, lightSurface: Long, lightAccent: Long, lightText: Long, lightMuted: Long,
        darkBackground: Long, darkSurface: Long, darkAccent: Long, darkText: Long, darkMuted: Long,
        lightSecondary: Long = lightAccent, lightTertiary: Long = lightSecondary,
        darkSecondary: Long = darkAccent, darkTertiary: Long = darkSecondary
    ) = ThemePreset(
        light = Palette(name, Color(lightBackground), Color(lightSurface), Color(lightAccent), Color(lightText), Color(lightMuted), glassGlow = 0f, secondary = Color(lightSecondary), tertiary = Color(lightTertiary)),
        dark = Palette(name, Color(darkBackground), Color(darkSurface), Color(darkAccent), Color(darkText), Color(darkMuted), glassGlow = 0f, secondary = Color(darkSecondary), tertiary = Color(darkTertiary))
    )

    /** Twelve curated, genuinely distinct palettes. Older IDs resolve to their closest retained preset. */
    private val themePresets = mapOf(
        ThemeId.EMERALD_SANCTUARY to preset("ملاذ الزمرد", 0xFFF6F4EF, 0xFFFFFFFF, 0xFFC2933B, 0xFF1A2320, 0xFF5C6863, 0xFF0C1713, 0xFF14231D, 0xFFD6B36B, 0xFFF3F5F0, 0xFFB7C7BE, lightSecondary = 0xFF144D3A, lightTertiary = 0xFF1B664D, darkSecondary = 0xFF1B664D, darkTertiary = 0xFF2A8063),
        ThemeId.MOONLIT_INDIGO to preset("ليالي النيلي", 0xFFF3F2F8, 0xFFFFFFFF, 0xFF7067A8, 0xFF202033, 0xFF64627A, 0xFF10101E, 0xFF1B1A2D, 0xFFB7A8F1, 0xFFF4F1FF, 0xFFC1BDD8),
        ThemeId.DAWN_SANDSTONE to preset("حجر الفجر", 0xFFF7F1E8, 0xFFFFFCF6, 0xFFB87945, 0xFF2D251D, 0xFF786A5B, 0xFF21180F, 0xFF302317, 0xFFE0A76B, 0xFFF8F0E5, 0xFFC9B8A2),
        ThemeId.JADE_HORIZON to preset("أفق اليشم", 0xFFF0F6F2, 0xFFFFFFFF, 0xFF438B70, 0xFF1B2923, 0xFF5D7167, 0xFF0D1B16, 0xFF172A22, 0xFF7BC6A7, 0xFFF0F8F3, 0xFFB4CFC2),
        ThemeId.OBSIDIAN_HALO to preset("هالة العقيق", 0xFFF4F1E8, 0xFFFFFEFA, 0xFF8B6B35, 0xFF171613, 0xFF625B4E, 0xFF080909, 0xFF151615, 0xFFC6A15B, 0xFFF4F0E6, 0xFFB5A98F),
        ThemeId.PEARL_AND_SAGE to preset("اللؤلؤ والمريمية", 0xFFF4F5EF, 0xFFFFFFFF, 0xFF718A68, 0xFF20271F, 0xFF667260, 0xFF111A15, 0xFF1C2921, 0xFFA5C49B, 0xFFF1F5EE, 0xFFBACBB5),
        ThemeId.TWILIGHT_PLUM to preset("أرجوان الغسق", 0xFFF6F0F5, 0xFFFFFBFF, 0xFF986D91, 0xFF2D202B, 0xFF786575, 0xFF211522, 0xFF302136, 0xFFD2A2C7, 0xFFF9F0F7, 0xFFD0B9CC),
        ThemeId.DESERT_NIGHT to preset("ليل الصحراء", 0xFFF6F0E5, 0xFFFFFCF5, 0xFF9A7442, 0xFF2B241B, 0xFF776A58, 0xFF1D1810, 0xFF2C2418, 0xFFD0A25D, 0xFFF8F0E2, 0xFFC9B89E),
        ThemeId.SAGE_HARMONY to preset("تناغم المريمية", 0xFFF1F4EC, 0xFFFFFFFF, 0xFF6C855E, 0xFF22291F, 0xFF66715E, 0xFF121A10, 0xFF202B1C, 0xFFA5C48E, 0xFFF1F5EC, 0xFFBBCAB0),
        ThemeId.EVENING_ROSE to preset("ورد المساء", 0xFFF8F0EF, 0xFFFFFFFF, 0xFFB86E76, 0xFF302225, 0xFF80686B, 0xFF241518, 0xFF352126, 0xFFE6A0A6, 0xFFFFF1F2, 0xFFD4B9BD),
        ThemeId.SERENE_GRAY to preset("رمادي هادئ", 0xFFF2F3F4, 0xFFFFFFFF, 0xFF667B8B, 0xFF20262B, 0xFF66717A, 0xFF12171B, 0xFF202A31, 0xFF9AB4C6, 0xFFF0F5F8, 0xFFB9C8D0),
        ThemeId.SOFT_BEIGE to preset("بيج ناعم", 0xFFF6F1E8, 0xFFFFFFFF, 0xFFA78355, 0xFF2C251D, 0xFF776A5A, 0xFF201A13, 0xFF30271D, 0xFFD1AC7B, 0xFFF8F1E7, 0xFFCDBDA8)
    )

    private fun canonicalTheme(themeId: ThemeId): ThemeId = when (themeId) {
        ThemeId.TWILIGHT_LAVENDER, ThemeId.LAVENDER_GLASS, ThemeId.VIOLET_DIGITAL, ThemeId.AURORA_B -> ThemeId.TWILIGHT_PLUM
        ThemeId.DUSTY_ROSE -> ThemeId.EVENING_ROSE
        ThemeId.DUNE_WARMTH, ThemeId.GOLD_DIGITAL -> ThemeId.DESERT_NIGHT
        ThemeId.MIST_AQUA, ThemeId.SKY_DIGITAL, ThemeId.SKY_GLASS, ThemeId.PEARL_GLASS, ThemeId.SMOKE_GLASS -> ThemeId.SERENE_GRAY
        ThemeId.EMERALD_DIGITAL, ThemeId.NATURE_DIGITAL, ThemeId.MINT_GLASS, ThemeId.SAGE_GLASS -> ThemeId.JADE_HORIZON
        ThemeId.AURORA_A, ThemeId.NIGHT_DIGITAL -> ThemeId.MOONLIT_INDIGO
        else -> themeId
    }

    val selectableThemes: List<ThemeId> = listOf(
        ThemeId.EMERALD_SANCTUARY, ThemeId.MOONLIT_INDIGO, ThemeId.DAWN_SANDSTONE,
        ThemeId.JADE_HORIZON, ThemeId.OBSIDIAN_HALO, ThemeId.PEARL_AND_SAGE,
        ThemeId.TWILIGHT_PLUM, ThemeId.DESERT_NIGHT, ThemeId.SAGE_HARMONY,
        ThemeId.EVENING_ROSE, ThemeId.SERENE_GRAY, ThemeId.SOFT_BEIGE
    )

    fun themeLabel(themeId: ThemeId): String =
        themePresets.getValue(canonicalTheme(themeId)).light.name

    /** Active app-wide palette resolver. Light and dark variants preserve each preset's identity. */
    private fun parseHexColor(value: String, fallback: Color): Color = runCatching { Color(value.removePrefix("#").toLong(16) or 0xFF000000L) }.getOrDefault(fallback)
    private fun Palette.withCustomization(colors: ThemePaletteColors?): Palette = colors?.let {
        copy(background = parseHexColor(it.background, background), surface = parseHexColor(it.surface, surface),
            accent = parseHexColor(it.accent, accent), text = parseHexColor(it.text, text),
            muted = parseHexColor(it.muted, muted), adhkarText = parseHexColor(it.text, adhkarText),
            secondary = parseHexColor(it.secondary, secondary), tertiary = parseHexColor(it.tertiary, tertiary))
    } ?: this
    fun paletteFor(themeId: ThemeId, isDark: Boolean, customization: ThemePaletteCustomization? = null): Palette {
        val preset = themePresets.getValue(canonicalTheme(themeId))
        val base = if (isDark) preset.dark else preset.light
        return base.withCustomization(if (isDark) customization?.dark else customization?.light)
    }

    private fun Palette.toColors(): Colors = Colors(
        background = background,
        surface = surface,
        surface2 = androidx.compose.ui.graphics.lerp(surface, background, 0.18f),
        line = muted.copy(alpha = 0.28f),
        text = text,
        muted = muted,
        primary = accent,
        secondary = secondary,
        gold = accent
    )

    /** Compatibility entry point that still requires the active theme identity. */
    fun colors(
        themeId: ThemeId,
        isDark: Boolean,
        customization: ThemePaletteCustomization? = null
    ): Colors = paletteFor(themeId, isDark, customization).toColors()

    /** Palette access always resolves through the selected theme and its saved variant overrides. */
    fun palette(
        themeId: ThemeId,
        isDark: Boolean,
        customization: ThemePaletteCustomization? = null
    ): Palette = paletteFor(themeId, isDark, customization)

    fun primaryGradient(palette: Palette): Brush =
        Brush.linearGradient(listOf(palette.accent, palette.secondary))

    fun screenGlow(palette: Palette): Brush =
        Brush.linearGradient(listOf(palette.background, palette.surface, palette.background))

    fun Modifier.auroraBackground(palette: Palette, baseBackground: Color? = null): Modifier {
        // Keep screen backgrounds opaque and stable. Accent colors remain on
        // components and borders rather than being painted as a full-screen haze.
        return background(baseBackground ?: palette.background)
    }
}
