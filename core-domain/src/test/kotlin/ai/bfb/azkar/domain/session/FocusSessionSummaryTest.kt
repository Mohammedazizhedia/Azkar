package ai.bfb.azkar.domain.session

import org.junit.Assert.assertEquals
import org.junit.Test

class FocusSessionSummaryTest {
    @Test
    fun durationIsDerivedFromSessionTimestamps() {
        val summary = FocusSessionSummary("morning", 1_000L, 61_000L, 12)
        assertEquals(60_000L, summary.durationMillis)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsEndBeforeStart() {
        FocusSessionSummary("morning", 2_000L, 1_000L, 0)
    }
}
