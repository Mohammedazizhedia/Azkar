package ai.bfb.azkar.domain.experience

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OutsideAppBubbleActivationPolicyTest {
    @Test fun enablesOnlyWhenAllThreeConditionsAreTrue() {
        assertTrue(OutsideAppBubbleActivationPolicy.shouldRun(true, true, true))
    }

    @Test fun masterSwitchOffPreventsOverlay() {
        assertFalse(OutsideAppBubbleActivationPolicy.shouldRun(false, true, true))
    }

    @Test fun outsideAppSwitchOffPreventsOverlay() {
        assertFalse(OutsideAppBubbleActivationPolicy.shouldRun(true, false, true))
    }

    @Test fun missingSystemPermissionPreventsOverlay() {
        assertFalse(OutsideAppBubbleActivationPolicy.shouldRun(true, true, false))
    }
}
