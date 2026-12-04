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
    }

    @Test
    fun allSixteenThemeDirectionsAreRepresented() {
        assertEquals(16, ThemeId.entries.size)
    }

    @Test
    fun fontScaleAcceptsDocumentedBounds() {
        AccessibilitySettings(fontScale = AccessibilitySettings.MIN_FONT_SCALE)
        AccessibilitySettings(fontScale = AccessibilitySettings.MAX_FONT_SCALE)
    }

    @Test
    fun fontScaleRejectsValuesOutsideBoundsAndNonFiniteValues() {
        assertThrows(IllegalArgumentException::class.java) {
            AccessibilitySettings(fontScale = 0.84f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            AccessibilitySettings(fontScale = 1.61f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            AccessibilitySettings(fontScale = Float.NaN)
        }
    }

    @Test
    fun repetitionDefaultMustBePositive() {
        assertThrows(IllegalArgumentException::class.java) {
            AppSettings(globalRepetitionDefault = 0)
        }
    }
}
