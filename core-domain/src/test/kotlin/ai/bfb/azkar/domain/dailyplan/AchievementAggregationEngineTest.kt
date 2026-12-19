package ai.bfb.azkar.domain.dailyplan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AchievementAggregationEngineTest {
    private val today = LocalDate.of(2026, 12, 15)

    private fun day(date: LocalDate, prayerDone: Int = 0, prayerTarget: Int = 2,
        adhkarDone: Int = 0, adhkarTarget: Int = 4, closed: Boolean = true) =
        AccountabilitySummary(date,
            listOf(
                AxisScore(PlanAxis.PRAYER, prayerDone, prayerTarget, if (prayerTarget == 0) 0.0 else prayerDone.toDouble() / prayerTarget),
                AxisScore(PlanAxis.ADHKAR, adhkarDone, adhkarTarget, if (adhkarTarget == 0) 0.0 else adhkarDone.toDouble() / adhkarTarget),
                AxisScore(PlanAxis.QURAN, 0, 0, 0.0)
            ), 0.5, prayerDone + adhkarDone, prayerTarget + adhkarTarget, closed)

    @Test fun dayPeriodIncludesCurrentLiveDay() {
        val result = AchievementAggregationEngine.aggregate(AchievementPeriod.DAY, today,
            listOf(day(today, 1, 2, 2, 4, closed = false)))
        assertEquals(1, result.includedDays)
        assertEquals(0, result.closedDays)
        assertEquals(0.5, result.axes.first { it.axis == PlanAxis.PRAYER }.score, 0.0001)
    }

    @Test fun pastOpenDayIsExcludedWhileClosedDaysRemain() {
        val result = AchievementAggregationEngine.aggregate(AchievementPeriod.WEEK, today,
            listOf(day(today.minusDays(2)), day(today.minusDays(1), closed = false), day(today, closed = false)))
        assertEquals(2, result.includedDays)
        assertEquals(1, result.closedDays)
    }

    @Test fun futureDatesAreExcluded() {
        val result = AchievementAggregationEngine.aggregate(AchievementPeriod.WEEK, today,
            listOf(day(today), day(today.plusDays(1)), day(today.plusDays(5))))
        assertEquals(1, result.includedDays)
    }

    @Test fun weekStartsMondayAndEndsSunday() {
        val (start, end) = AchievementAggregationEngine.range(AchievementPeriod.WEEK, today)
        assertEquals(LocalDate.of(2026, 12, 14), start)
        assertEquals(LocalDate.of(2026, 12, 20), end)
    }

    @Test fun monthRangeUsesActualMonthLength() {
        val (start, end) = AchievementAggregationEngine.range(AchievementPeriod.MONTH, today)
        assertEquals(LocalDate.of(2026, 12, 1), start)
        assertEquals(LocalDate.of(2026, 12, 31), end)
    }

    @Test fun yearRangeHandlesLeapYear() {
        val (start, end) = AchievementAggregationEngine.range(AchievementPeriod.YEAR, LocalDate.of(2024, 2, 29))
        assertEquals(LocalDate.of(2024, 1, 1), start)
        assertEquals(LocalDate.of(2024, 12, 31), end)
    }

    @Test fun emptyPeriodReturnsZeroAchievement() {
        val result = AchievementAggregationEngine.aggregate(AchievementPeriod.MONTH, today, emptyList())
        assertEquals(0, result.includedDays)
        assertEquals(0, result.totalItems)
        assertEquals(0.0, result.overallScore, 0.0)
        assertTrue(result.axes.all { it.targetUnits == 0 && it.score == 0.0 })
    }

    @Test fun aggregationSumsUnitsRatherThanAveragingDailyPercentages() {
        val result = AchievementAggregationEngine.aggregate(AchievementPeriod.WEEK, today,
            listOf(day(today.minusDays(1), 1, 1), day(today, 0, 9, closed = false)))
        val prayer = result.axes.first { it.axis == PlanAxis.PRAYER }
        assertEquals(1, prayer.completedUnits)
        assertEquals(10, prayer.targetUnits)
        assertEquals(0.1, prayer.score, 0.0001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateDatesAreRejected() {
        AchievementAggregationEngine.aggregate(AchievementPeriod.DAY, today, listOf(day(today), day(today)))
    }

    @Test fun periodEndsAtRequestedLocalDateForCurrentPartialPeriod() {
        val result = AchievementAggregationEngine.aggregate(AchievementPeriod.YEAR, today,
            listOf(day(today), day(today.plusDays(1))))
        assertEquals(today, result.asOfDate)
        assertEquals(today.withDayOfYear(1), result.startDate)
        assertEquals(LocalDate.of(2026, 12, 31), result.endDate)
        assertEquals(1, result.includedDays)
    }
}
