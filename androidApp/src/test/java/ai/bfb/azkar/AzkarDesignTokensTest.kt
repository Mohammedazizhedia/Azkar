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
    fun everyLegacyThemeIdUsesTheCanonicalPaletteInBothAppearanceModes() {
        listOf(false, true).forEach { isDark ->
            val canonical = AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, isDark)
            ThemeId.values().forEach { themeId ->
                assertEquals(canonical, AzkarVisualTokens.paletteFor(themeId, isDark))
            }
        }
    }

    @Test
    fun canonicalPaletteKeepsTheMatteBlackAndGoldIdentity() {
        val light = AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, false)
        val dark = AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, true)

        assertEquals("الأسود والذهب المطفي", light.name)
        assertEquals(light.name, dark.name)
        assertEquals(Color(0xFFF4F1E8), light.background)
        assertEquals(Color(0xFF080909), dark.background)
        assertTrue(light.accent.isMatteGoldAccent())
        assertTrue(dark.accent.isMatteGoldAccent())
    }

    @Test
    fun semanticForegroundAndSuccessRolesRemainDerivedFromTheActivePalette() {
        listOf(false, true).forEach { isDark ->
            val palette = AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, isDark)
            assertEquals(palette.success.copy(alpha = 0.14f), palette.successContainer)
            assertEquals(1f, palette.onAccent.alpha, 0f)
        }
    }

    @Test
    fun matteGoldReliefKeepsDistinctDepthStopsForBothAppearanceModes() {
        listOf(false, true).forEach { isDark ->
            val palette = AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, isDark)
            val relief = palette.matteGold3D(isDark)

            assertEquals(palette.accent, relief.body)
            assertEquals(5, listOf(
                relief.highlight, relief.midtone, relief.body, relief.shade, relief.deepShade
            ).distinct().size)
            assertNotNull(relief.brush())
            assertNotNull(relief.surfaceBrush(palette.surface))
        }

        assertEquals(
            Color(0xFFC6A15B),
            AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, true).matteGold3D(true).body
        )
        assertFalse(Color(0xFF6688AA).isMatteGoldAccent())
    }
}
