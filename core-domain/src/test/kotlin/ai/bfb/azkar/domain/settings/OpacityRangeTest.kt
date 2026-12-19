package ai.bfb.azkar.domain.settings

import org.junit.Test

class OpacityRangeTest {
    @Test
    fun appearanceOpacityControlsAcceptTheirDocumentedSafeBounds() {
        AccessibilitySettings(glassOpacity = 0.35f)
        AccessibilitySettings(glassOpacity = 0.95f)
        HomeAppearanceSettings(cardOpacity = 0.35f, overlayOpacity = 0.25f)
        HomeAppearanceSettings(cardOpacity = 1f, overlayOpacity = 0.85f)
        HomeCardOverride(opacity = 0.35f)
        HomeCardOverride(opacity = 1f)
    }
}
