package ai.bfb.azkar

import ai.bfb.azkar.domain.settings.ThemeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AzkarUnifiedPaletteTest {
    @Test
    fun everyLegacyThemeIdResolvesToTheSameLightPalette() {
        val canonical = AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, isDark = false)
        ThemeId.values().forEach { id ->
            assertEquals("Light palette diverged for $id", canonical, AzkarVisualTokens.paletteFor(id, isDark = false))
        }
    }

    @Test
    fun everyLegacyThemeIdResolvesToTheSameDarkPalette() {
        val canonical = AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, isDark = true)
        ThemeId.values().forEach { id ->
            assertEquals("Dark palette diverged for $id", canonical, AzkarVisualTokens.paletteFor(id, isDark = true))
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
