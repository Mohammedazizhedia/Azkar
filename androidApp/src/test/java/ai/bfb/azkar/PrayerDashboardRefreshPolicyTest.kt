package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Test

class PrayerDashboardRefreshPolicyTest {
    @Test
    fun alignsRefreshToNextFifteenSecondBoundary() {
        assertEquals(15_000L, prayerDashboardRefreshDelayMillis(0L))
        assertEquals(10_000L, prayerDashboardRefreshDelayMillis(5_000L))
        assertEquals(1_000L, prayerDashboardRefreshDelayMillis(14_000L))
        assertEquals(15_000L, prayerDashboardRefreshDelayMillis(15_000L))
        assertEquals(14_750L, prayerDashboardRefreshDelayMillis(15_250L))
    }

    @Test
    fun enforcesMinimumDelayNearBoundary() {
        assertEquals(250L, prayerDashboardRefreshDelayMillis(14_999L))
        assertEquals(250L, prayerDashboardRefreshDelayMillis(29_750L))
    }
}
