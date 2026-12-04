package ai.bfb.azkar.domain.widget

import org.junit.Assert.assertTrue
import org.junit.Test

class QiblaBearingCalculatorTest {
    @Test fun returnsBearingClockwiseFromTrueNorth() {
        val cairo = QiblaBearingCalculator.bearingFrom(PrayerCoordinates(30.0444, 31.2357))
        assertTrue(cairo in 130.0..145.0)
        val northPole = QiblaBearingCalculator.bearingFrom(PrayerCoordinates(90.0, 0.0))
        assertTrue(northPole in 0.0..360.0)
    }

    @Test fun bearingIsNormalizedForLongitudesAroundTheDateLine() {
        val value = QiblaBearingCalculator.bearingFrom(PrayerCoordinates(0.0, -179.0))
        assertTrue(value >= 0.0 && value < 360.0)
    }
}
