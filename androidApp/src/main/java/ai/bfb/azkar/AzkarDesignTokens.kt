package ai.bfb.azkar

import ai.bfb.azkar.domain.settings.AccessibilitySettings
import ai.bfb.azkar.domain.settings.FontFamilyChoice
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Density

internal fun clampAppearanceFontScale(value: Float): Float =
    value.coerceIn(AccessibilitySettings.MIN_FONT_SCALE, AccessibilitySettings.MAX_FONT_SCALE)

/**
 * Shared visual measurements for the app's reading and utility surfaces.
 * Keep the main dhikr card's user-adjustable radius independent.
 */
internal object AzkarDesignTokens {
    const val STANDARD_CARD_RADIUS_DP = AzkarVisualTokens.CARD_RADIUS_DP
    const val SECTION_SPACING_DP = 12
    const val SCREEN_HORIZONTAL_PADDING_DP = 16
}

@Composable
internal fun AzkarAppearanceProvider(
    fontScale: Float,
    fontFamilyChoice: FontFamilyChoice,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val systemFontScale = LocalConfiguration.current.fontScale
    val context = LocalContext.current
    val family = AzkarFonts.forChoice(context, fontFamilyChoice)
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density,
            // Always derive from the Android system setting, not the inherited CompositionLocal.
            // This keeps nested appearance providers idempotent instead of multiplying app scale twice.
            fontScale = systemFontScale * clampAppearanceFontScale(fontScale)
        ),
        LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = family, fontFeatureSettings = "tnum")
    ) {
        content()
    }
}
