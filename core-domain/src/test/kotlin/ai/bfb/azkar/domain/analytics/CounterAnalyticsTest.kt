package ai.bfb.azkar.domain.analytics

import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class CounterAnalyticsTest {
    private val zone = ZoneId.of("Africa/Cairo")
    private fun event(day: LocalDate, delta: Int = 1) = CounterActivityEvent(
        id = day.toString() + delta,
        dhikrId = "dhikr",
        delta = delta,
        resultingCount = if (delta > 0) 1 else 0,
        target = 3,
        occurredAtEpochMillis = day.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
    )

    @Test fun dailyTotalsIncludeZeroDaysAndIgnoreDecrements() {
        val today = LocalDate.of(2026, 12, 4)
        val totals = CounterAnalytics.dailyTotals(
            listOf(event(today.minusDays(1)), event(today), event(today, -1)),
            today, zone, 3
        )
        assertEquals(listOf(0, 1, 1), totals.map { it.increments })
    }

    @Test fun streakCountsConsecutiveDaysAndAllowsYesterdayStart() {
        val today = LocalDate.of(2026, 12, 4)
        assertEquals(3, CounterAnalytics.currentStreak(
            listOf(event(today.minusDays(2)), event(today.minusDays(1)), event(today)),
            today, zone
        ))
        assertEquals(2, CounterAnalytics.currentStreak(
            listOf(event(today.minusDays(2)), event(today.minusDays(1))),
            today, zone
        ))
    }
}
