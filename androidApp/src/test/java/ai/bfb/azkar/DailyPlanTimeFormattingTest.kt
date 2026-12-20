package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Test

class DailyPlanTimeFormattingTest {
    @Test
    fun displaysMorningAndEveningMarkers() {
        assertEquals("07:30 AM", formatDailyPlanTimeForDisplay("07:30"))
        assertEquals("08:05 PM", formatDailyPlanTimeForDisplay("20:05"))
    }

    @Test
    fun handlesMidnightAndNoon() {
        assertEquals("12:00 AM", formatDailyPlanTimeForDisplay("00:00"))
        assertEquals("12:00 PM", formatDailyPlanTimeForDisplay("12:00"))
    }

    @Test
    fun preservesBlankOrUnparseableValues() {
        assertEquals("", formatDailyPlanTimeForDisplay(""))
        assertEquals("not-a-time", formatDailyPlanTimeForDisplay("not-a-time"))
    }
}
