package ai.bfb.azkar.domain.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AppSettingsTest {
    @Test
    fun defaultsAreSafeAndSystemAware() {
        val settings = AppSettings()

        assertEquals(AppearanceMode.SYSTEM, settings.appearanceMode)
        assertEquals(ThemeId.EMERALD_SANCTUARY, settings.themeId)
        assertEquals(1, settings.globalRepetitionDefault)
        assertEquals(false, settings.useIjtihadiCounts)
        assertEquals(AdhkarCardDesign.NEW, settings.accessibility.adhkarCardDesign)
        assertEquals(CompletionBehavior.KEEP_VISIBLE, settings.completionBehavior)
        assertEquals(1.0f, settings.accessibility.fontScale)
        assertEquals(false, settings.accessibility.glassEnabled)
        assertEquals(false, settings.accessibility.soundEnabled)
        assertEquals(0.76f, settings.accessibility.glassOpacity)
        assertEquals(0.24f, settings.accessibility.glassGlow)
        assertEquals(GlassMaterial.FROSTED, settings.accessibility.glassMaterial)
        assertEquals(1.0f, settings.accessibility.glassIconScale)
    }

    @Test
    fun allThirtyThemeDirectionsAreRepresented() {
        assertEquals(30, ThemeId.entries.size)
        assertEquals(ThemeId.EMERALD_DIGITAL, ThemeId.entries[16])
        assertEquals(ThemeId.NIGHT_DIGITAL, ThemeId.entries[21])
        assertEquals(ThemeId.MINT_GLASS, ThemeId.entries[22])
        assertEquals(ThemeId.SMOKE_GLASS, ThemeId.entries[27])
        assertEquals(ThemeId.AURORA_A, ThemeId.entries[28])
        assertEquals(ThemeId.AURORA_B, ThemeId.entries[29])
    }

    @Test
    fun arabicFontChoicesIncludeClearInterfaceAndReadingFamilies() {
        assertEquals(true, FontFamilyChoice.IBM_PLEX_ARABIC in FontFamilyChoice.entries)
        assertEquals(true, FontFamilyChoice.NOTO_NASKH_ARABIC in FontFamilyChoice.entries)
        assertEquals(true, FontFamilyChoice.NOTO_KUFI_ARABIC in FontFamilyChoice.entries)
        assertEquals(true, FontFamilyChoice.AMIRI_QURAN in FontFamilyChoice.entries)
    }

    @Test
    fun fontScaleAcceptsDocumentedBounds() {
        AccessibilitySettings(fontScale = AccessibilitySettings.MIN_FONT_SCALE)
        AccessibilitySettings(fontScale = AccessibilitySettings.MAX_FONT_SCALE)
    }

    @Test
    fun fontScaleRejectsValuesOutsideBoundsAndNonFiniteValues() {
        assertThrows(IllegalArgumentException::class.java) {
            AccessibilitySettings(fontScale = 0.79f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            AccessibilitySettings(fontScale = 2.01f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            AccessibilitySettings(fontScale = Float.NaN)
        }
    }

    @Test
    fun quranFontScaleAcceptsBoundsAndRejectsInvalidValues() {
        AccessibilitySettings(quranFontScale = AccessibilitySettings.MIN_FONT_SCALE)
        AccessibilitySettings(quranFontScale = AccessibilitySettings.MAX_FONT_SCALE)
        assertThrows(IllegalArgumentException::class.java) {
            AccessibilitySettings(quranFontScale = 0.79f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            AccessibilitySettings(quranFontScale = 2.01f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            AccessibilitySettings(quranFontScale = Float.NaN)
        }
    }

    @Test
    fun glassOpacityAndGlowRejectValuesOutsideSupportedBounds() {
        assertThrows(IllegalArgumentException::class.java) { AccessibilitySettings(glassOpacity = 0.34f) }
        assertThrows(IllegalArgumentException::class.java) { AccessibilitySettings(glassOpacity = 0.96f) }
        assertThrows(IllegalArgumentException::class.java) { AccessibilitySettings(glassGlow = -0.01f) }
        assertThrows(IllegalArgumentException::class.java) { AccessibilitySettings(glassGlow = 1.01f) }
        assertThrows(IllegalArgumentException::class.java) { AccessibilitySettings(glassIconScale = 0.79f) }
        assertThrows(IllegalArgumentException::class.java) { AccessibilitySettings(glassIconScale = 1.41f) }
    }

    @Test
    fun glassMaterialAndOpacityCanBeCustomized() {
        val settings = AccessibilitySettings(glassOpacity = 0.62f, glassGlow = 0.7f, glassMaterial = GlassMaterial.LIQUID, glassIconScale = 1.25f)
        assertEquals(0.62f, settings.glassOpacity)
        assertEquals(0.7f, settings.glassGlow)
        assertEquals(GlassMaterial.LIQUID, settings.glassMaterial)
        assertEquals(1.25f, settings.glassIconScale)
    }


    @Test
    fun homeAppearanceDefaultsInheritGlobalStyleAndUseSafeControls() {
        val home = AppSettings().homeAppearance
        assertEquals("", home.backgroundHex)
        assertEquals("", home.surfaceHex)
        assertEquals("", home.accentHex)
        assertEquals(HomeCardStyle.SOLID, home.cardStyle)
        assertEquals(0.92f, home.cardOpacity)
        assertEquals(22f, home.cardCornerRadius)
        assertEquals(HomeIconFamily.SEMANTIC, home.iconFamily)
        assertEquals(1.0f, home.iconScale)
        assertEquals(true, home.followGlobalTypography)
        assertEquals(1.0f, home.fontScale)
        assertEquals(14f, home.cardPaddingDp)
        assertEquals(12f, home.sectionSpacingDp)
        assertEquals(HomeDensity.COMFORTABLE, home.density)
        assertEquals(HomeThemeMode.FOLLOW_GLOBAL, home.themeMode)
        assertEquals(0.38f, home.overlayOpacity)
        assertEquals(0.5f, home.backgroundPositionX)
        assertEquals(0.5f, home.backgroundPositionY)
        assertEquals(700, home.fontWeight)
        assertEquals(1.12f, home.lineHeightMultiplier)
    }

    @Test
    fun homeAppearanceValidatesColorsAndVisualRanges() {
        HomeAppearanceSettings(
            backgroundHex = "#102030",
            surfaceHex = "#203040",
            accentHex = "#D6B56D",
            cardStyle = HomeCardStyle.GLASS,
            cardOpacity = 0.55f,
            cardCornerRadius = 30f,
            iconFamily = HomeIconFamily.ROUNDED,
            iconScale = 1.4f,
            followGlobalTypography = false,
            fontScale = 1.5f,
            fontFamily = FontFamilyChoice.IBM_PLEX_ARABIC,
            cardPaddingDp = 20f,
            sectionSpacingDp = 18f,
            density = HomeDensity.COMPACT
        )
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(backgroundHex = "green") }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(cardOpacity = 0.34f) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(cardOpacity = 1.01f) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(cardCornerRadius = 9f) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(iconScale = 1.7f) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(fontScale = 2.1f) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(cardPaddingDp = 7f) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(sectionSpacingDp = 25f) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(backgroundImageUris = listOf("file:///private/photo.jpg")) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(backgroundImageUris = listOf("content://photo/1"), selectedBackgroundImageUri = "content://photo/2") }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(overlayOpacity = 0.9f) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(overlayOpacity = 0.1f) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(backgroundPositionX = 1.1f) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(backgroundPositionY = -0.1f) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(backgroundPositionX = -0.1f) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(backgroundPositionY = 1.1f) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(fontWeight = 650) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(lineHeightMultiplier = 1.7f) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(letterSpacingEm = 0.2f) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(overlayHex = "blue") }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(textHex = "white") }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(fontWeight = 350) }
        assertThrows(IllegalArgumentException::class.java) { HomeAppearanceSettings(cardOverrides = mapOf("bad key" to HomeCardOverride())) }
        assertThrows(IllegalArgumentException::class.java) { HomeCardOverride(opacity = 0.34f) }
        assertThrows(IllegalArgumentException::class.java) { HomeCardOverride(opacity = 1.1f) }
        assertThrows(IllegalArgumentException::class.java) { HomeCardOverride(cornerRadius = 40f) }
        assertThrows(IllegalArgumentException::class.java) { HomeCardOverride(accentHex = "gold") }
        assertThrows(IllegalArgumentException::class.java) { HomeCardOverride(fontScale = 1.6f) }
        assertThrows(IllegalArgumentException::class.java) { HomeCardOverride(iconScale = 1.7f) }
        HomeCardOverride(fontScale = 1.3f, iconScale = 1.4f)
        assertThrows(IllegalArgumentException::class.java) { HomeCardOverride(fontScale = 1.6f) }
        assertThrows(IllegalArgumentException::class.java) { HomeCardOverride(iconScale = 0.7f) }
        HomeAppearanceSettings(
            backgroundImageUris = listOf("azkar-home://local-background.image"),
            selectedBackgroundImageUri = "azkar-home://local-background.image",
            iconFamily = HomeIconFamily.ISLAMIC_GEOMETRIC
        )
        HomeAppearanceSettings(iconFamily = HomeIconFamily.ILLUSTRATED)
        HomeAppearanceSettings(
            backgroundImageUris = listOf("content://media/image/1", "content://media/image/2"),
            selectedBackgroundImageUri = "content://media/image/2",
            backgroundPositionX = 0.2f,
            backgroundPositionY = 0.8f,
            backgroundFit = HomeBackgroundFit.FIT,
            themeMode = HomeThemeMode.DARK,
            fontWeight = 800,
            lineHeightMultiplier = 1.3f,
            letterSpacingEm = 0.04f,
            cardOverrides = mapOf("today_plan" to HomeCardOverride(style = HomeCardStyle.GLASS, opacity = 0.72f, fontScale = 1.2f, iconScale = 1.3f))
        )
    }

    @Test
    fun repetitionDefaultMustBePositive() {
        assertThrows(IllegalArgumentException::class.java) {
            AppSettings(globalRepetitionDefault = 0)
        }
    }
}
