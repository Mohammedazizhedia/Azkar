package ai.bfb.azkar

import ai.bfb.azkar.domain.settings.ThemeId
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
}
