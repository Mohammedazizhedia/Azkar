package ai.bfb.azkar

import ai.bfb.azkar.domain.settings.ThemeId
import androidx.compose.ui.graphics.Color

internal fun colorLuminance(color: Color): Double {
    fun linear(channel: Float): Double {
        val value = channel.toDouble()
        return if (value <= 0.04045) value / 12.92 else Math.pow((value + 0.055) / 1.055, 2.4)
    }
    return 0.2126 * linear(color.red) + 0.7152 * linear(color.green) + 0.0722 * linear(color.blue)
}

internal fun contrastRatio(first: Color, second: Color): Double {
    val a = colorLuminance(first)
    val b = colorLuminance(second)
    return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
}

/** Adjusts a foreground only as far as needed to meet WCAG AA on every supplied surface. */
internal fun ensureContrast(foreground: Color, backgrounds: List<Color>, minimum: Double = 4.5): Color {
    if (backgrounds.all { contrastRatio(foreground, it) >= minimum }) return foreground
    val towardWhite = backgrounds.all { colorLuminance(it) < 0.5 }
    for (step in 1..50) {
        val amount = step / 50f
        val candidate = if (towardWhite) {
            Color(
                red = foreground.red + (1f - foreground.red) * amount,
                green = foreground.green + (1f - foreground.green) * amount,
                blue = foreground.blue + (1f - foreground.blue) * amount,
                alpha = foreground.alpha
            )
        } else {
            Color(
                red = foreground.red * (1f - amount),
                green = foreground.green * (1f - amount),
                blue = foreground.blue * (1f - amount),
                alpha = foreground.alpha
            )
        }
        if (backgrounds.all { contrastRatio(candidate, it) >= minimum }) return candidate
    }
    return if (towardWhite) Color.White else Color.Black
}

internal fun bestOnColor(background: Color): Color =
    if (contrastRatio(Color.White, background) >= contrastRatio(Color.Black, background)) Color.White else Color.Black

internal fun isColorDark(color: Color): Boolean {
    val luminance = 0.2126 * color.red + 0.7152 * color.green + 0.0722 * color.blue
    return luminance < 0.48
}

internal fun ThemeId.toLegacyPaletteIndex(): Int = ordinal

internal fun Int.toThemeId(): ThemeId = ThemeId.values()[coerceIn(0, ThemeId.values().lastIndex)]
