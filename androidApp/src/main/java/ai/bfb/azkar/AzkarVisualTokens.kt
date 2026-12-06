package ai.bfb.azkar

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.Modifier

/**
 * Single source of truth for the Aurora Bento visual language.
 * Keep UI colors, spacing, radii, and motion timings here rather than inside screens.
 */
internal object AzkarVisualTokens {
    const val CARD_RADIUS_DP = 26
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

    val aLight = Colors(
        background = Color(0xFFEEF3F8),
        surface = Color(0xFFFFFFFF),
        surface2 = Color(0xFFF3F6FA),
        line = Color(0xFFDCE4EE),
        text = Color(0xFF0E1A2B),
        muted = Color(0xFF64748B),
        primary = Color(0xFF0E9F8E),
        secondary = Color(0xFF2F7BF0),
        gold = Color(0xFFB7892F)
    )

    val aDark = Colors(
        background = Color(0xFF060B14),
        surface = Color(0xFF0E1626),
        surface2 = Color(0xFF131D31),
        line = Color(0xFF1E2B44),
        text = Color(0xFFE8EEF8),
        muted = Color(0xFF8A9AB5),
        primary = Color(0xFF2DD4BF),
        secondary = Color(0xFF4C9AFF),
        gold = Color(0xFFE6C175)
    )

    val light = Colors(
        background = Color(0xFFF6F3FB),
        surface = Color(0xFFFFFFFF),
        surface2 = Color(0xFFEFEAF8),
        line = Color(0xFFE0D8F0),
        text = Color(0xFF1B1433),
        muted = Color(0xFF7A7396),
        primary = Color(0xFF6D4AFF),
        secondary = Color(0xFFC026D3),
        gold = Color(0xFFB8860B)
    )

    val dark = Colors(
        background = Color(0xFF07050F),
        surface = Color(0xFF120E24),
        surface2 = Color(0xFF1B1535),
        line = Color(0xFF2A2150),
        text = Color(0xFFF2EEFF),
        muted = Color(0xFF9A91C0),
        primary = Color(0xFF8B6CFF),
        secondary = Color(0xFFE879F9),
        gold = Color(0xFFF5C55A)
    )

    fun colors(isDark: Boolean): Colors = if (isDark) dark else light
    fun colorsA(isDark: Boolean): Colors = if (isDark) aDark else aLight

    fun paletteA(isDark: Boolean): Palette {
        val c = colorsA(isDark)
        return Palette(
            name = "Aurora A",
            background = c.background,
            surface = c.surface,
            accent = c.primary,
            text = c.text,
            muted = c.muted,
            glassGlow = 0.08f
        )
    }

    fun palette(isDark: Boolean): Palette {
        val c = colors(isDark)
        return Palette(
            name = "Aurora Bento",
            background = c.background,
            surface = c.surface,
            accent = c.primary,
            text = c.text,
            muted = c.muted,
            glassGlow = 0.12f
        )
    }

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
        return background(baseBackground ?: c.background).drawBehind {
            drawRect(
                Brush.radialGradient(
                    colors = listOf(c.primary.copy(alpha = if (isDark) 0.28f else 0.16f), Color.Transparent),
                    center = Offset(0f, 0f),
                    radius = size.maxDimension * 0.92f
                )
            )
            drawRect(
                Brush.radialGradient(
                    colors = listOf(c.secondary.copy(alpha = if (isDark) 0.16f else 0.09f), Color.Transparent),
                    center = Offset(size.width, size.height),
                    radius = size.maxDimension * 0.82f
                )
            )
        }
    }
}
