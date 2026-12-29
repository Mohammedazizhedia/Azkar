package ai.bfb.azkar

import androidx.compose.foundation.background
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ai.bfb.azkar.domain.settings.ThemeId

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
    val adhkarText: Color = accent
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

    /**
     * Canonical app-wide palette. Legacy ThemeId values remain readable for saved settings,
     * but they no longer select independent color systems.
     *
     * Light: warm ivory canvas, near-black typography, matte gold accents.
     * Dark: deep matte black canvas/surfaces, warm light typography, the same matte gold.
     */
    private val unifiedLightPalette = Palette(
        name = "الأسود والذهب المطفي",
        background = Color(0xFFF4F1E8),
        surface = Color(0xFFFFFEFA),
        accent = Color(0xFF8B6B35),
        text = Color(0xFF171613),
        muted = Color(0xFF625B4E),
        glassGlow = 0f,
        adhkarText = Color(0xFF8B6B35)
    )

    private val unifiedDarkPalette = Palette(
        name = "الأسود والذهب المطفي",
        background = Color(0xFF080909),
        surface = Color(0xFF151615),
        accent = Color(0xFFC6A15B),
        text = Color(0xFFF4F0E6),
        muted = Color(0xFFB5A98F),
        glassGlow = 0f,
        adhkarText = Color(0xFFE0C17D)
    )

    /** The only active resolver for every screen and every saved legacy theme ID. */
    fun paletteFor(themeId: ThemeId, isDark: Boolean): Palette =
        if (isDark) unifiedDarkPalette else unifiedLightPalette

    private fun Palette.toColors(): Colors = Colors(
        background = background,
        surface = surface,
        surface2 = androidx.compose.ui.graphics.lerp(surface, background, 0.18f),
        line = muted.copy(alpha = 0.28f),
        text = text,
        muted = muted,
        primary = accent,
        secondary = background,
        gold = accent
    )

    fun colors(isDark: Boolean): Colors = paletteFor(ThemeId.OBSIDIAN_HALO, isDark).toColors()
    fun colorsA(isDark: Boolean): Colors = paletteFor(ThemeId.AURORA_A, isDark).toColors()
    fun paletteA(isDark: Boolean): Palette = paletteFor(ThemeId.AURORA_A, isDark)
    fun palette(isDark: Boolean): Palette = paletteFor(ThemeId.OBSIDIAN_HALO, isDark)

    fun primaryGradient(isDark: Boolean): Brush {
        val c = colors(isDark)
        return Brush.linearGradient(listOf(c.primary, c.secondary))
    }

    fun screenGlow(isDark: Boolean): Brush {
        val c = colors(isDark)
        return Brush.linearGradient(listOf(c.background, c.surface, c.background))
    }

    fun Modifier.auroraBackground(isDark: Boolean, baseBackground: Color? = null): Modifier {
        val c = colors(isDark)
        // Keep screen backgrounds opaque and stable. Accent colors remain on
        // components and borders rather than being painted as a full-screen haze.
        return background(baseBackground ?: c.background)
    }
}
