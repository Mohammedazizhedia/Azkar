package ai.bfb.azkar

import ai.bfb.azkar.domain.settings.AccessibilitySettings
import ai.bfb.azkar.domain.settings.ThemeId
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AzkarDesignTokensTest {
    @Test
    fun appearanceFontScaleHonorsTheFullUserConfiguredRange() {
        assertEquals(AccessibilitySettings.MIN_FONT_SCALE, clampAppearanceFontScale(0.80f))
        assertEquals(AccessibilitySettings.MAX_FONT_SCALE, clampAppearanceFontScale(2.00f))
    }

    @Test
    fun appearanceFontScaleClampsOnlyValuesOutsideTheSupportedRange() {
        assertEquals(0.80f, clampAppearanceFontScale(0.5f))
        assertEquals(1.25f, clampAppearanceFontScale(1.25f))
        assertEquals(2.00f, clampAppearanceFontScale(2.5f))
    }
    @Test
    fun paletteResolverUsesTheSelectedThemeForBothAppearanceModes() {
        ThemeId.values().forEach { themeId ->
            assertEquals(palettes[themeId.ordinal], AzkarVisualTokens.paletteFor(themeId, false))
            assertEquals(darkPalettes[themeId.ordinal], AzkarVisualTokens.paletteFor(themeId, true))
        }
    }

    @Test
    fun paletteResolverPreservesDeepObsidianAndAuroraThemeIdentities() {
        assertEquals("السبج العميق", AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, false).name)
        assertEquals("السبج العميق", AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, true).name)
        assertEquals("Aurora A", AzkarVisualTokens.paletteFor(ThemeId.AURORA_A, false).name)
        assertEquals("Aurora A", AzkarVisualTokens.paletteFor(ThemeId.AURORA_A, true).name)
    }

    @Test
    fun accentForegroundAndSuccessRolesAreDerivedFromTheActivePalette() {
        ThemeId.values().forEach { themeId ->
            val light = AzkarVisualTokens.paletteFor(themeId, false)
            val dark = AzkarVisualTokens.paletteFor(themeId, true)
            assertEquals(light.success.copy(alpha = 0.14f), light.successContainer)
            assertEquals(dark.success.copy(alpha = 0.14f), dark.successContainer)
            assertEquals(1f, light.onAccent.alpha, 0f)
            assertEquals(1f, dark.onAccent.alpha, 0f)
        }
    }


    @Test
    fun matteGoldReliefIsScopedToGoldDarkPalettesAndKeepsDistinctDepthStops() {
        val darkGoldPalette = AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, true)
        val lightGoldPalette = AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, false)
        val nonGoldPalette = AzkarVisualTokens.paletteFor(ThemeId.AURORA_A, true)

        assertTrue(darkGoldPalette.accent.isMatteGoldAccent())
        assertTrue(lightGoldPalette.accent.isMatteGoldAccent())
        assertFalse(nonGoldPalette.accent.isMatteGoldAccent())

        val relief = darkGoldPalette.matteGold3D(true)
        assertEquals(5, listOf(
            relief.highlight, relief.midtone, relief.body, relief.shade, relief.deepShade
        ).distinct().size)
        assertNotNull(relief.brush())
        assertNotNull(relief.surfaceBrush(darkGoldPalette.surface))
    }

    @Test
    fun deepObsidianDarkThemeExposesLayeredMatteGold3dTokens() {
        val gold = AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, true).matteGold3D(true)
        assertEquals(Color(0xFFC5A15C), gold.body)
        assertEquals(Color(0xFFE7D09A), gold.highlight)
        assertEquals(Color(0xFF49351B), gold.deepShade)
        assertTrue(gold.highlight != gold.body)
        assertTrue(gold.body != gold.deepShade)
        assertNotNull(gold.brush())
        assertNotNull(gold.surfaceBrush(Color(0xFF15191D)))
        assertTrue(AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, true).accent.isMatteGoldAccent())
        assertFalse(AzkarVisualTokens.paletteFor(ThemeId.AURORA_A, true).accent.isMatteGoldAccent())
    }

}
