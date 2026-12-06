package ai.bfb.azkar

import ai.bfb.azkar.domain.settings.AccessibilitySettings
import org.junit.Assert.assertEquals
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
}
