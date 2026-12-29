package ai.bfb.azkar.domain.dailyplan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import ai.bfb.azkar.domain.calendar.IslamicCalendarEngine

class DailyPlanMonthCalendarTest {
    private val zone = ZoneId.of("Africa/Cairo")

    @Test fun projectsGregorianAndHijriDatesAndKeepsSelectionStable() {
        val month = YearMonth.of(2026, 12)
        val today = LocalDate.of(2026, 12, 15)
        val selected = LocalDate.of(2026, 12, 1)
        val calendar = DailyPlanMonthCalendarEngine.project(month, selected, today, zone) { date ->
            when {
                date < today -> CalendarDayFacts(CalendarDaySource.HISTORICAL_CLOSED, 4, 2, 0.5)
                date == today -> CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 3, 1, 1.0 / 3.0)
                else -> CalendarDayFacts(CalendarDaySource.FUTURE_PLANNED, 5, adhkarItemCount = 2, quranItemCount = 1, prayerItemCount = 3)
            }
        }
        assertEquals(31, calendar.days.size)
        assertEquals(selected, calendar.selectedDate)
        assertTrue(calendar.days.first().isSelected)
        assertTrue(calendar.days.all { it.hijriYear > 0 && it.hijriMonth in 1..12 && it.hijriDay in 1..30 })
        calendar.days.forEach { day ->
            val canonical = IslamicCalendarEngine.dayFor(day.date)
            assertEquals(canonical.hijriYear, day.hijriYear)
            assertEquals(canonical.hijriMonth, day.hijriMonth)
            assertEquals(canonical.hijriDay, day.hijriDay)
        }
        assertEquals(CalendarDaySource.HISTORICAL_CLOSED, calendar.days[0].source)
        assertEquals(CalendarDaySource.TODAY_LIVE, calendar.days[14].source)
        assertEquals(CalendarDaySource.FUTURE_PLANNED, calendar.days[15].source)
        assertEquals(2, calendar.days[15].adhkarItemCount)
        assertEquals(1, calendar.days[15].quranItemCount)
        assertEquals(3, calendar.days[15].prayerItemCount)
        assertNull(calendar.days[15].recordedItemCount)
        assertNull(calendar.days[15].achievementScore)
    }

    @Test fun adjustedHijriDatesRemainIdenticalToTheCanonicalCalendarAcrossTheMonth() {
        val month = YearMonth.of(2026, 12)
        val today = LocalDate.of(2026, 12, 15)
        val adjustment = -1
        val calendar = DailyPlanMonthCalendarEngine.project(
            month, today, today, zone, hijriOffsetDays = adjustment
        ) { date ->
            when {
                date < today -> CalendarDayFacts(CalendarDaySource.HISTORICAL_UNAVAILABLE, 0)
                date == today -> CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 0, 0, 0.0)
                else -> CalendarDayFacts(CalendarDaySource.FUTURE_PLANNED, 0)
            }
        }
        calendar.days.forEach { day ->
            val canonical = IslamicCalendarEngine.dayFor(day.date, adjustment)
            assertEquals(canonical.hijriYear, day.hijriYear)
            assertEquals(canonical.hijriMonth, day.hijriMonth)
            assertEquals(canonical.hijriDay, day.hijriDay)
        }
    }

    @Test fun unavailableHistoryNeverBorrowsTodaysLiveProgress() {
        val today = LocalDate.of(2026, 12, 15)
        val calendar = DailyPlanMonthCalendarEngine.project(
            YearMonth.of(2026, 12), today, today, zone
        ) { date ->
            when {
                date < today -> CalendarDayFacts(CalendarDaySource.HISTORICAL_UNAVAILABLE, 0)
                date == today -> CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 2, 1, 0.5)
                else -> CalendarDayFacts(CalendarDaySource.FUTURE_PLANNED, 2)
            }
        }
        assertNull(calendar.days[0].recordedItemCount)
        assertEquals(CalendarDaySource.HISTORICAL_UNAVAILABLE, calendar.days[0].source)
        assertEquals(1, calendar.days[14].recordedItemCount)
    }

    @Test fun rejectsLiveHistoricalFactsAndFutureProgress() {
        val today = LocalDate.of(2026, 12, 15)
        assertThrows(IllegalArgumentException::class.java) {
            DailyPlanMonthCalendarEngine.project(YearMonth.of(2026, 12), today, today, zone) { date ->
                if (date < today) CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 1, 1, 1.0)
                else if (date == today) CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 1, 0, 0.0)
                else CalendarDayFacts(CalendarDaySource.FUTURE_PLANNED, 1)
            }
        }
        assertThrows(IllegalArgumentException::class.java) {
            CalendarDayFacts(CalendarDaySource.FUTURE_PLANNED, 1, 1, 1.0)
        }
    }

    @Test fun selectedDateAndHijriAdjustmentAreValidated() {
        assertThrows(IllegalArgumentException::class.java) {
            DailyPlanMonthCalendarEngine.project(
                YearMonth.of(2026, 12), LocalDate.of(2027, 1, 1), LocalDate.of(2026, 12, 15), zone
            ) { CalendarDayFacts(CalendarDaySource.FUTURE_PLANNED, 0) }
        }
        assertThrows(IllegalArgumentException::class.java) {
            DailyPlanMonthCalendarEngine.project(
                YearMonth.of(2026, 12), LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 15),
                zone, hijriOffsetDays = 3
            ) { CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 0, 0, 0.0) }
        }
    }

    @Test fun unavailableTodayAndFutureDatesAreExplicitAndNeverExposeProgress() {
        val today = LocalDate.of(2026, 12, 15)
        val calendar = DailyPlanMonthCalendarEngine.project(
            YearMonth.of(2026, 12), today, today, zone
        ) { date ->
            when {
                date < today -> CalendarDayFacts(CalendarDaySource.HISTORICAL_UNAVAILABLE, 0)
                date == today -> CalendarDayFacts(CalendarDaySource.TODAY_UNAVAILABLE, 0)
                date == today.plusDays(1) -> CalendarDayFacts(CalendarDaySource.FUTURE_UNAVAILABLE, 0)
                else -> CalendarDayFacts(CalendarDaySource.FUTURE_PLANNED, 2)
            }
        }
        assertEquals(CalendarDaySource.TODAY_UNAVAILABLE, calendar.days[14].source)
        assertEquals(CalendarDaySource.FUTURE_UNAVAILABLE, calendar.days[15].source)
        assertNull(calendar.days[14].recordedItemCount)
        assertNull(calendar.days[15].achievementScore)
    }

    @Test fun unavailableDateFactsRejectInventedProgress() {
        assertThrows(IllegalArgumentException::class.java) {
            CalendarDayFacts(CalendarDaySource.TODAY_UNAVAILABLE, 1, 1, 1.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            CalendarDayFacts(CalendarDaySource.FUTURE_UNAVAILABLE, 1, 0, 0.0)
        }
    }

    @Test fun leapFebruaryHasCorrectNumberOfDays() {
        val today = LocalDate.of(2028, 2, 29)
        val calendar = DailyPlanMonthCalendarEngine.project(
            YearMonth.of(2028, 2), today, today, zone
        ) { date ->
            when {
                date == today -> CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 0, 0, 0.0)
                date < today -> CalendarDayFacts(CalendarDaySource.HISTORICAL_UNAVAILABLE, 0)
                else -> CalendarDayFacts(CalendarDaySource.FUTURE_PLANNED, 0)
            }
        }
        assertEquals(29, calendar.days.size)
        assertEquals(29, calendar.days.last().gregorianDay)
    }
}
