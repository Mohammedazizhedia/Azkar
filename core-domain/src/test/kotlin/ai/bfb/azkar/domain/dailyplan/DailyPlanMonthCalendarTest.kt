package ai.bfb.azkar.domain.dailyplan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class DailyPlanMonthCalendarTest {
    @Test fun projectsEveryGregorianDayWithHijriDateAndStableSelectionAcrossMonthBoundary() {
        val month = YearMonth.of(2026, 12)
        val today = LocalDate.of(2026, 12, 15)
        val selected = LocalDate.of(2026, 12, 1)

        val calendar = DailyPlanMonthCalendarEngine.project(
            month = month,
            selectedDate = selected,
            operationalToday = today,
            zoneId = ZoneId.of("Africa/Cairo"),
            factsForDate = { date ->
                when {
                    date < today -> CalendarDayFacts(CalendarDaySource.HISTORICAL_CLOSED, 4, 2, 0.5)
                    date == today -> CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 3, 1, 1.0 / 3.0)
                    else -> CalendarDayFacts(CalendarDaySource.FUTURE_PLANNED, 5)
                }
            }
        )

        assertEquals(31, calendar.days.size)
        assertEquals(selected, calendar.selectedDate)
        assertTrue(calendar.days.first().isSelected)
        assertEquals(1, calendar.days.first().gregorianDay)
        assertTrue(calendar.days.all { it.hijriYear > 0 && it.hijriMonth in 1..12 && it.hijriDay in 1..30 })
        assertEquals(CalendarDaySource.HISTORICAL_CLOSED, calendar.days[0].source)
        assertEquals(CalendarDaySource.TODAY_LIVE, calendar.days[14].source)
        assertEquals(CalendarDaySource.FUTURE_PLANNED, calendar.days[15].source)
        assertNull(calendar.days[15].completedItemCount)
        assertNull(calendar.days[15].achievementScore)
    }

    @Test fun historicalDateWithoutClosureMustRemainUnavailableAndCannotBorrowLiveLedger() {
        val month = YearMonth.of(2026, 12)
        val today = LocalDate.of(2026, 12, 15)
        val calendar = DailyPlanMonthCalendarEngine.project(
            month, today, today, ZoneId.of("Africa/Cairo"),
            factsForDate = { date ->
                when {
                    date < today -> CalendarDayFacts(CalendarDaySource.HISTORICAL_UNAVAILABLE, 2)
                    date == today -> CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 2, 1, 0.5)
                    else -> CalendarDayFacts(CalendarDaySource.FUTURE_PLANNED, 2)
                }
            }
        )
        assertNull(calendar.days[0].completedItemCount)
        assertEquals(CalendarDaySource.HISTORICAL_UNAVAILABLE, calendar.days[0].source)
        assertEquals(1, calendar.days[14].completedItemCount)
    }

    @Test fun rejectsLiveEvidenceForHistoricalDateAndProgressForFutureDate() {
        val month = YearMonth.of(2026, 12)
        val today = LocalDate.of(2026, 12, 15)
        assertThrows(IllegalArgumentException::class.java) {
            DailyPlanMonthCalendarEngine.project(
                month, today, today, ZoneId.of("Africa/Cairo"),
                factsForDate = { date ->
                    if (date.isBefore(today)) CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 1, 1, 1.0)
                    else if (date == today) CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 1, 0, 0.0)
                    else CalendarDayFacts(CalendarDaySource.FUTURE_PLANNED, 1)
                }
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            CalendarDayFacts(CalendarDaySource.FUTURE_PLANNED, 1, 1, 1.0)
        }
    }

    @Test fun selectedDateMustBelongToMonthAndHijriAdjustmentIsBounded() {
        assertThrows(IllegalArgumentException::class.java) {
            DailyPlanMonthCalendarEngine.project(
                YearMonth.of(2026, 12), LocalDate.of(2027, 1, 1), LocalDate.of(2026, 12, 15),
                ZoneId.of("Africa/Cairo"), factsForDate = { CalendarDayFacts(CalendarDaySource.FUTURE_PLANNED, 0) }
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            DailyPlanMonthCalendarEngine.project(
                YearMonth.of(2026, 12), LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 15),
                ZoneId.of("Africa/Cairo"), hijriOffsetDays = 3,
                factsForDate = { CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 0, 0, 0.0) }
            )
        }
    }

    @Test fun leapMonthAndShortMonthDayCountsRemainCorrect() {
        val month = YearMonth.of(2028, 2)
        val today = LocalDate.of(2028, 2, 29)
        val calendar = DailyPlanMonthCalendarEngine.project(
            month, today, today, ZoneId.of("Africa/Cairo"),
            factsForDate = { date ->
                if (date == today) CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 0, 0, 0.0)
                else if (date < today) CalendarDayFacts(CalendarDaySource.HISTORICAL_UNAVAILABLE, 0)
                else CalendarDayFacts(CalendarDaySource.FUTURE_PLANNED, 0)
            }
        )
        assertEquals(29, calendar.days.size)
        assertEquals(29, calendar.days.last().gregorianDay)
    }
}
