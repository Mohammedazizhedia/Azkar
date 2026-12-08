package ai.bfb.azkar.domain.settings

import org.junit.Test

class OpacityRangeTest {
    @Test fun allAppearanceOpacityControlsAcceptZeroAndOneHundredPercent() {
        AccessibilitySettings(glassOpacity = 0f)
        AccessibilitySettings(glassOpacity = 1f)
        HomeAppearanceSettings(cardOpacity = 0f, overlayOpacity = 0f)
        HomeAppearanceSettings(cardOpacity = 1f, overlayOpacity = 1f)
        HomeCardOverride(opacity = 0f)
        HomeCardOverride(opacity = 1f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun glassOpacityRejectsValuesAboveOneHundredPercent() {
        AccessibilitySettings(glassOpacity = 1.01f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun cardOpacityRejectsNegativeValues() {
        HomeAppearanceSettings(cardOpacity = -0.01f)
    }
}
