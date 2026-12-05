package ai.bfb.azkar

import ai.bfb.azkar.domain.settings.FontFamilyChoice
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density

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
    val context = LocalContext.current
    val family = when (fontFamilyChoice) {
        FontFamilyChoice.SANS, FontFamilyChoice.SYSTEM -> AzkarFonts.readexPro(context)
        FontFamilyChoice.SERIF -> FontFamily.Serif
        FontFamilyChoice.MONOSPACE -> FontFamily.Monospace
        FontFamilyChoice.AMIRI_QURAN -> AzkarFonts.amiriQuran(context)
    }
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density,
            fontScale = density.fontScale * fontScale.coerceIn(0.85f, 1.6f)
        ),
        LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = family, fontFeatureSettings = "tnum")
    ) {
        content()
    }
}
