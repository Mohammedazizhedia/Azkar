package ai.bfb.azkar.domain.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.chrono.HijrahChronology

class IslamicCalendarEngineTest {
    @Test fun monthContainsEveryHijriDayAndSaturdayFirstPadding() {
        val expected = HijrahChronology.INSTANCE.date(1448, 9, 1)
        val month = IslamicCalendarEngine.month(1448, 9)
        assertEquals(expected.lengthOfMonth(), month.days.size)
        val firstGregorian = LocalDate.ofEpochDay(expected.toEpochDay())
        assertEquals((firstGregorian.dayOfWeek.value + 1) % 7, month.leadingEmptyCells)
        assertEquals(1, month.days.first().hijriDay)
        assertEquals(9, month.days.first().hijriMonth)
        month.days.forEachIndexed { index, day ->
            assertEquals(index + 1, day.hijriDay)
            assertEquals(firstGregorian.plusDays(index.toLong()), day.gregorianDate)
        }
    }

    @Test fun eidAndImportantSeasonMarkersUseHijriDates() {
        val fitr = LocalDate.ofEpochDay(HijrahChronology.INSTANCE.date(1448, 10, 1).toEpochDay())
        val adha = LocalDate.ofEpochDay(HijrahChronology.INSTANCE.date(1448, 12, 10).toEpochDay())
        assertEquals(IslamicCalendarEvent.EID_FITR, IslamicCalendarEngine.eventFor(fitr))
        assertEquals(IslamicCalendarEvent.EID_ADHA, IslamicCalendarEngine.eventFor(adha))
        assertEquals(IslamicCalendarEvent.ARAFAH, IslamicCalendarEngine.eventFor(adha.minusDays(1)))
    }

    @Test fun weekdayMarkersAreGregorianAndStable() {
        val friday = LocalDate.of(2026, 12, 11)
        val monthKey = IslamicCalendarEngine.monthFor(friday)
        val month = IslamicCalendarEngine.month(monthKey.first, monthKey.second)
        val day = month.days.first { it.gregorianDate == friday }
        assertTrue(day.isFriday)
        assertEquals(DayOfWeek.FRIDAY, friday.dayOfWeek)
        val monday = friday.plusDays(3)
        val thursday = friday.plusDays(6)
        assertTrue(IslamicCalendarEngine.month(
            IslamicCalendarEngine.monthFor(monday).first,
            IslamicCalendarEngine.monthFor(monday).second
        ).days.first { it.gregorianDate == monday }.isMondayOrThursday)
        assertTrue(IslamicCalendarEngine.month(
            IslamicCalendarEngine.monthFor(thursday).first,
            IslamicCalendarEngine.monthFor(thursday).second
        ).days.first { it.gregorianDate == thursday }.isMondayOrThursday)
    }

    @Test fun adjustmentMovesHijriLabelWithoutChangingGregorianWeekday() {
        val date = LocalDate.of(2026, 12, 9)
        assertTrue(IslamicCalendarEngine.hijriDateLabel(date, 0) != IslamicCalendarEngine.hijriDateLabel(date, 1))
    }

    @Test fun dayForMatchesMonthEntryAndKeepsGregorianDateWhenOffsetChangesHijriDate() {
        val date = LocalDate.of(2026, 12, 11)
        val key = IslamicCalendarEngine.monthFor(date)
        val fromMonth = IslamicCalendarEngine.month(key.first, key.second).days
            .single { it.gregorianDate == date }
        assertEquals(fromMonth, IslamicCalendarEngine.dayFor(date))
        val adjusted = IslamicCalendarEngine.dayFor(date, 1)
        assertEquals(date, adjusted.gregorianDate)
        assertEquals(date.dayOfWeek == DayOfWeek.FRIDAY, adjusted.isFriday)
        val expectedHijri = HijrahChronology.INSTANCE.date(date.plusDays(1))
        assertEquals(expectedHijri.get(java.time.temporal.ChronoField.DAY_OF_MONTH), adjusted.hijriDay)
    }

    @Test fun monthNavigationCrossesYearBoundary() {
        assertEquals(1448 to 1, IslamicCalendarEngine.shiftMonth(1447, 12, 1))
        assertEquals(1447 to 12, IslamicCalendarEngine.shiftMonth(1448, 1, -1))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnsupportedOffset() {
        IslamicCalendarEngine.month(1448, 9, 3)
    }
}
