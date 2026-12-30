package ai.bfb.azkar

import ai.bfb.azkar.domain.settings.ThemeId
import ai.bfb.azkar.domain.settings.ThemePaletteColors
import ai.bfb.azkar.domain.settings.ThemePaletteCustomization
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AzkarUnifiedPaletteTest {
    @Test
    fun twelveSelectableThemesHaveDistinctLightAndDarkPalettes() {
        assertEquals(12, AzkarVisualTokens.selectableThemes.size)
        assertEquals(12, AzkarVisualTokens.selectableThemes.map { AzkarVisualTokens.paletteFor(it, false) }.distinct().size)
        assertEquals(12, AzkarVisualTokens.selectableThemes.map { AzkarVisualTokens.paletteFor(it, true) }.distinct().size)
    }

    @Test
    fun everyCurrentAndLegacyThemeIdResolvesToAValidPalette() {
        ThemeId.values().forEach { id ->
            assertTrue(AzkarVisualTokens.themeLabel(id).isNotBlank())
            assertTrue(AzkarVisualTokens.paletteFor(id, false).name.isNotBlank())
            assertTrue(AzkarVisualTokens.paletteFor(id, true).name.isNotBlank())
        }
    }

    @Test
    fun matteGoldReliefIsAvailableForBothAppearanceModes() {
        listOf(false, true).forEach { isDark ->
            val palette = AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, isDark)
            assertTrue(palette.accent.isMatteGoldAccent())
            val relief = palette.matteGold3D(isDark)
            assertEquals(palette.accent, relief.body)
            assertTrue(relief.highlight != relief.body)
            relief.brush()
            relief.surfaceBrush(palette.surface)
        }
    }
    @Test
    fun secondaryAndTertiaryRolesResolveFromTheSelectedThemeAndItsCustomization() {
        val base = AzkarVisualTokens.paletteFor(ThemeId.EMERALD_SANCTUARY, false)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF144D3A), base.secondary)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF1B664D), base.tertiary)

        val custom = ThemePaletteCustomization(
            light = ThemePaletteColors(
                background = "#F6F4EF",
                surface = "#FFFFFF",
                accent = "#C2933B",
                text = "#1A2320",
                muted = "#5C6863",
                secondary = "#254B3A",
                tertiary = "#32785B"
            )
        )
        val resolved = AzkarVisualTokens.paletteFor(ThemeId.EMERALD_SANCTUARY, false, custom)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF254B3A), resolved.secondary)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF32785B), resolved.tertiary)
    }

}
