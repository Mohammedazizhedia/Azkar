package ai.bfb.azkar.quran.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranThemePaletteColorTest {
    @Test
    fun everyThemeUsesValidSrgbColorsInLightAndDarkModes() {
        QuranThemeFamily.values().forEach { family ->
            listOf(false, true).forEach { dark ->
                val palette = QuranThemePalette.forFamily(family, dark)
                listOf(
                    palette.primary,
                    palette.onPrimary,
                    palette.accent,
                    palette.background,
                    palette.surface,
                    palette.surfaceVariant,
                    palette.onSurface,
                    palette.onSurfaceVariant,
                    palette.readerBackground,
                    palette.readerText,
                    palette.success,
                    palette.warning,
                    palette.danger
                ).forEach { color ->
                    assertTrue("Unspecified color in $family (dark=$dark)", color.isSpecified)
                    assertEquals("Invalid color space in $family (dark=$dark)", ColorSpaces.Srgb, color.colorSpace)
                }
            }
        }
    }

    @Test
    fun standardArgbColorsRemainSrgb() {
        assertEquals(ColorSpaces.Srgb, Color(0xFF144D3A).colorSpace)
    }
}
