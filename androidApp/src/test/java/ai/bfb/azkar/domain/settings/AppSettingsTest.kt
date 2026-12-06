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
        assertEquals(33, settings.globalRepetitionDefault)
        assertEquals(CompletionBehavior.KEEP_VISIBLE, settings.completionBehavior)
        assertEquals(1.0f, settings.accessibility.fontScale)
        assertEquals(true, settings.accessibility.glassEnabled)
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
    fun repetitionDefaultMustBePositive() {
        assertThrows(IllegalArgumentException::class.java) {
            AppSettings(globalRepetitionDefault = 0)
        }
    }
}
