package ai.bfb.azkar.domain.widget

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerDashboardDataTest {
    private val date = LocalDate.of(2026, 12, 4)
    private val today = PrayerTimesDay(
        date, LocalTime.of(5, 0), LocalTime.of(6, 30), LocalTime.of(11, 45),
        LocalTime.of(14, 45), LocalTime.of(16, 55), LocalTime.of(18, 20), "manual"
    )
    private val tomorrow = today.copy(date = date.plusDays(1))

    @Test fun sunriseIsNotTreatedAsNextSalah() {
        val now = ZonedDateTime.of(date, LocalTime.of(7, 0), ZoneId.of("Africa/Cairo"))
        val next = PrayerCountdownCalculator.nextPrayer(now, today, tomorrow)
        assertEquals(PrayerName.DHUHR, next.name)
        assertEquals(4L, next.remaining.toHours())
    }

    @Test fun afterIshaNextPrayerIsTomorrowFajr() {
        val now = ZonedDateTime.of(date, LocalTime.of(22, 0), ZoneId.of("Africa/Cairo"))
        val next = PrayerCountdownCalculator.nextPrayer(now, today, tomorrow)
        assertEquals(PrayerName.FAJR, next.name)
        assertTrue(next.at.toLocalDate().isEqual(date.plusDays(1)))
    }

    @Test fun previousPrayerIsTodayFajrAfterFajrBegins() {
        val now = ZonedDateTime.of(date, LocalTime.of(5, 30), ZoneId.of("Africa/Cairo"))
        val previous = PrayerCountdownCalculator.previousPrayer(now, today.copy(date = date.minusDays(1)), today)
        assertEquals(PrayerName.FAJR, previous.name)
        assertEquals(0L, previous.elapsed.toHours())
    }

    @Test fun beforeFajrPreviousPrayerIsYesterdayIsha() {
        val now = ZonedDateTime.of(date, LocalTime.of(4, 30), ZoneId.of("Africa/Cairo"))
        val previous = PrayerCountdownCalculator.previousPrayer(now, today.copy(date = date.minusDays(1)), today)
        assertEquals(PrayerName.ISHA, previous.name)
        assertEquals(date.minusDays(1), previous.at.toLocalDate())
    }

    @Test fun parsesValidPrayerMinuteAdjustments() {
        assertEquals(-30, parsePrayerMinuteAdjustment("-30"))
        assertEquals(0, parsePrayerMinuteAdjustment("0"))
        assertEquals(30, parsePrayerMinuteAdjustment("30"))
    }

    @Test fun rejectsBlankMalformedAndOutOfRangePrayerMinuteAdjustments() {
        listOf("", "-", "abc", "-31", "31").forEach { value ->
            org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
                parsePrayerMinuteAdjustment(value)
            }
        }
    }

    @Test fun rejectsOutOfOrderPrayerTimes() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            today.copy(asr = LocalTime.of(11, 30))
        }
    }
}
