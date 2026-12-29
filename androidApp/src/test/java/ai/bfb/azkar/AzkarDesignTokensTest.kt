package ai.bfb.azkar

import ai.bfb.azkar.domain.settings.AccessibilitySettings
import ai.bfb.azkar.domain.settings.ThemeId
import ai.bfb.azkar.domain.settings.ThemePaletteColors
import ai.bfb.azkar.domain.settings.ThemePaletteCustomization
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
    fun legacyThemeIdsResolveToTheirCanonicalPalettesInBothAppearanceModes() {
        listOf(false, true).forEach { isDark ->
            fun palette(themeId: ThemeId) = AzkarVisualTokens.paletteFor(themeId, isDark)

            assertEquals(palette(ThemeId.TWILIGHT_PLUM), palette(ThemeId.TWILIGHT_LAVENDER))
            assertEquals(palette(ThemeId.TWILIGHT_PLUM), palette(ThemeId.LAVENDER_GLASS))
            assertEquals(palette(ThemeId.TWILIGHT_PLUM), palette(ThemeId.VIOLET_DIGITAL))
            assertEquals(palette(ThemeId.TWILIGHT_PLUM), palette(ThemeId.AURORA_B))
            assertEquals(palette(ThemeId.EVENING_ROSE), palette(ThemeId.DUSTY_ROSE))
            assertEquals(palette(ThemeId.DESERT_NIGHT), palette(ThemeId.DUNE_WARMTH))
            assertEquals(palette(ThemeId.DESERT_NIGHT), palette(ThemeId.GOLD_DIGITAL))
            assertEquals(palette(ThemeId.SERENE_GRAY), palette(ThemeId.MIST_AQUA))
            assertEquals(palette(ThemeId.SERENE_GRAY), palette(ThemeId.SKY_DIGITAL))
            assertEquals(palette(ThemeId.SERENE_GRAY), palette(ThemeId.SKY_GLASS))
            assertEquals(palette(ThemeId.SERENE_GRAY), palette(ThemeId.PEARL_GLASS))
            assertEquals(palette(ThemeId.SERENE_GRAY), palette(ThemeId.SMOKE_GLASS))
            assertEquals(palette(ThemeId.JADE_HORIZON), palette(ThemeId.EMERALD_DIGITAL))
            assertEquals(palette(ThemeId.JADE_HORIZON), palette(ThemeId.NATURE_DIGITAL))
            assertEquals(palette(ThemeId.JADE_HORIZON), palette(ThemeId.MINT_GLASS))
            assertEquals(palette(ThemeId.JADE_HORIZON), palette(ThemeId.SAGE_GLASS))
            assertEquals(palette(ThemeId.MOONLIT_INDIGO), palette(ThemeId.NIGHT_DIGITAL))
        }
    }

    @Test
    fun selectableThemesKeepTheirOwnDistinctPalettesInBothAppearanceModes() {
        listOf(false, true).forEach { isDark ->
            val palettes = AzkarVisualTokens.selectableThemes.map {
                AzkarVisualTokens.paletteFor(it, isDark)
            }
            assertEquals(12, palettes.distinct().size)
        }
    }

    @Test
    fun editableThemeColorsOverrideOnlyTheirMatchingThemeAndAppearance() {
        val customization = ThemePaletteCustomization(
            light = ThemePaletteColors("#F6F4EF", "#FFFFFF", "#C2933B", "#17231D", "#5C6863", "#144D3A", "#1B664D"),
            dark = ThemePaletteColors("#0C1713", "#14231D", "#D6B36B", "#F3F5F0", "#B7C7BE", "#1B664D", "#2A8063")
        )
        val light = AzkarVisualTokens.paletteFor(ThemeId.EMERALD_SANCTUARY, false, customization)
        val dark = AzkarVisualTokens.paletteFor(ThemeId.EMERALD_SANCTUARY, true, customization)
        val untouched = AzkarVisualTokens.paletteFor(ThemeId.MOONLIT_INDIGO, false, customization)

        assertEquals(Color(0xFFF6F4EF), light.background)
        assertEquals(Color(0xFFFFFFFF), light.surface)
        assertEquals(Color(0xFFC2933B), light.accent)
        assertEquals(Color(0xFF144D3A), light.secondary)
        assertEquals(Color(0xFF1B664D), light.tertiary)
        assertEquals(Color(0xFF0C1713), dark.background)
        assertEquals(Color(0xFF1B664D), dark.secondary)
        assertEquals(AzkarVisualTokens.paletteFor(ThemeId.MOONLIT_INDIGO, false).background, untouched.background)
    }

    @Test
    fun obsidianPaletteKeepsItsMatteBlackAndGoldIdentity() {
        val light = AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, false)
        val dark = AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, true)

        assertEquals(AzkarVisualTokens.themeLabel(ThemeId.OBSIDIAN_HALO), light.name)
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
    fun contrastResolverMeetsAaAcrossMultipleDarkCardSurfaces() {
        val surfaces = listOf(Color(0xFF101A16), Color(0xFF263B32), Color(0xFF3C5147))
        val resolved = ensureContrast(Color(0xFFD6B36B), surfaces, minimum = 4.5)

        assertEquals(1f, resolved.alpha, 0f)
        surfaces.forEach { surface ->
            val ratio = contrastRatioForTest(resolved, surface)
            assertTrue("Expected AA contrast on $surface but got $ratio", ratio >= 4.5)
        }
    }

    @Test
    fun contrastResolverCompositesTranslucentForegroundBeforeEvaluatingIt() {
        val surface = Color(0xFF555555)
        val translucentWhite = Color(0x80FFFFFF)
        val resolved = ensureContrast(translucentWhite, listOf(surface), minimum = 4.5)

        assertEquals(1f, resolved.alpha, 0f)
        assertTrue(contrastRatioForTest(resolved, surface) >= 4.5)
    }

    @Test
    fun contrastResolverChoosesBestWorstCaseWhenSurfacesCannotShareAaForeground() {
        val surfaces = listOf(Color.Black, Color.White)
        val resolved = ensureContrast(Color(0xFF777777), surfaces, minimum = 4.5)
        val resolvedWorst = surfaces.minOf { contrastRatioForTest(resolved, it) }
        val blackWorst = surfaces.minOf { contrastRatioForTest(Color.Black, it) }
        val whiteWorst = surfaces.minOf { contrastRatioForTest(Color.White, it) }

        assertTrue(resolvedWorst >= maxOf(blackWorst, whiteWorst))
        assertEquals(1f, resolved.alpha, 0f)
    }

    @Test
    fun contrastResolverAccountsForTranslucentSurfacesOverLightAndDarkBackdrops() {
        val translucentDarkOverlay = Color(0x80000000)
        val resolved = ensureContrast(Color.White, listOf(translucentDarkOverlay), minimum = 4.5)
        fun composite(surface: Color, backdrop: Color): Color = Color(
            red = surface.red * surface.alpha + backdrop.red * (1f - surface.alpha),
            green = surface.green * surface.alpha + backdrop.green * (1f - surface.alpha),
            blue = surface.blue * surface.alpha + backdrop.blue * (1f - surface.alpha)
        )
        val possibleSurfaces = listOf(
            composite(translucentDarkOverlay, Color.Black),
            composite(translucentDarkOverlay, Color.White)
        )
        val resolvedWorst = possibleSurfaces.minOf { contrastRatioForTest(resolved, it) }
        val blackWorst = possibleSurfaces.minOf { contrastRatioForTest(Color.Black, it) }
        val whiteWorst = possibleSurfaces.minOf { contrastRatioForTest(Color.White, it) }

        assertTrue(resolvedWorst >= maxOf(blackWorst, whiteWorst))
    }

    private fun contrastRatioForTest(first: Color, second: Color): Double {
        fun luminance(color: Color): Double {
            fun linear(channel: Float): Double =
                if (channel <= 0.04045f) channel / 12.92 else Math.pow(((channel + 0.055f) / 1.055f).toDouble(), 2.4)
            return 0.2126 * linear(color.red) + 0.7152 * linear(color.green) + 0.0722 * linear(color.blue)
        }
        val a = luminance(first)
        val b = luminance(second)
        return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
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
