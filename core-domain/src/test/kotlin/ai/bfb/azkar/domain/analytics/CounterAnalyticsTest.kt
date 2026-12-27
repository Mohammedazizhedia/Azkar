package ai.bfb.azkar.domain.analytics

import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class CounterAnalyticsTest {
    private val zone = ZoneId.of("Africa/Cairo")
    private fun event(day: LocalDate, delta: Int = 1, suffix: String = "a") = CounterActivityEvent(
        id = day.toString() + delta + suffix,
        dhikrId = "dhikr",
        delta = delta,
        resultingCount = if (delta > 0) 1 else 0,
        target = 3,
        occurredAtEpochMillis = day.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
    )

    @Test fun dailyTotalsIncludeZeroDaysAndApplyDecrements() {
        val today = LocalDate.of(2026, 12, 4)
        val totals = CounterAnalytics.dailyTotals(
            listOf(
                event(today.minusDays(1), 1, "a"),
                event(today.minusDays(1), -1, "b"),
                event(today, 1, "c"),
                event(today, 1, "d"),
                event(today, -1, "e")
            ),
            today, zone, 3
        )
        assertEquals(listOf(0, 0, 1), totals.map { it.increments })
    }

    @Test fun operationalDateResolverControlsDailyBuckets() {
        val day = LocalDate.of(2026, 12, 4)
        val beforeBoundary = CounterActivityEvent(
            id = "before", dhikrId = "dhikr", delta = 1, resultingCount = 1, target = 3,
            occurredAtEpochMillis = day.atTime(2, 0).atZone(zone).toInstant().toEpochMilli()
        )
        val afterBoundary = CounterActivityEvent(
            id = "after", dhikrId = "dhikr", delta = 1, resultingCount = 2, target = 3,
            occurredAtEpochMillis = day.atTime(8, 0).atZone(zone).toInstant().toEpochMilli()
        )
        val totals = CounterAnalytics.dailyTotals(listOf(beforeBoundary, afterBoundary), day, 2) { instant ->
            val local = instant.atZone(zone)
            if (local.hour < 6) local.toLocalDate().minusDays(1) else local.toLocalDate()
        }
        assertEquals(listOf(1, 1), totals.map { it.increments })
    }

    @Test fun streakCountsConsecutiveNetActiveDaysAndAllowsYesterdayStart() {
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

    @Test fun fullyUndoneDayDoesNotExtendStreak() {
        val today = LocalDate.of(2026, 12, 4)
        assertEquals(0, CounterAnalytics.currentStreak(
            listOf(event(today, 1, "increment"), event(today, -1, "undo")),
            today, zone
        ))
    }
}
