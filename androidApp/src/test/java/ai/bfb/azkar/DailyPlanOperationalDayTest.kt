package ai.bfb.azkar

import ai.bfb.azkar.domain.dailyplan.OperationalDayMode
import ai.bfb.azkar.domain.widget.PrayerTimesDay
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class DailyPlanOperationalDayTest {
    private val zone = ZoneId.of("Africa/Cairo")

    private fun schedule(date: LocalDate) = PrayerTimesDay(
        date = date,
        fajr = LocalTime.of(5, 0),
        sunrise = LocalTime.of(6, 20),
        dhuhr = LocalTime.of(12, 0),
        asr = LocalTime.of(15, 30),
        maghrib = LocalTime.of(18, 0),
        isha = LocalTime.of(19, 20),
        sourceLabel = "test"
    )

    private fun instant(date: LocalDate, time: LocalTime): Instant =
        ZonedDateTime.of(date, time, zone).toInstant()

    @Test fun fajrBoundaryBelongsToNewOperationalDateAtExactPrayerTime() {
        val date = LocalDate.of(2026, 12, 13)
        val before = resolveDailyPlanOperationalDate(
            instant(date, LocalTime.of(4, 59)),
            OperationalDayMode.FAJR_TO_FAJR, zone, ::schedule
        )
        val at = resolveDailyPlanOperationalDate(
            instant(date, LocalTime.of(5, 0)),
            OperationalDayMode.FAJR_TO_FAJR, zone, ::schedule
        )
        assertEquals(date.minusDays(1), before)
        assertEquals(date, at)
    }

    @Test fun maghribBoundaryStartsFollowingOperationalDate() {
        val date = LocalDate.of(2026, 12, 13)
        val before = resolveDailyPlanOperationalDate(
            instant(date, LocalTime.of(17, 59)),
            OperationalDayMode.MAGHRIB_TO_MAGHRIB, zone, ::schedule
        )
        val at = resolveDailyPlanOperationalDate(
            instant(date, LocalTime.of(18, 0)),
            OperationalDayMode.MAGHRIB_TO_MAGHRIB, zone, ::schedule
        )
        assertEquals(date, before)
        assertEquals(date.plusDays(1), at)
    }

    @Test fun midnightBoundaryUsesLocalZoneAndCalendarDate() {
        val date = LocalDate.of(2026, 12, 13)
        assertEquals(
            date.plusDays(1),
            resolveDailyPlanOperationalDate(
                instant(date.plusDays(1), LocalTime.MIDNIGHT),
                OperationalDayMode.MIDNIGHT_TO_MIDNIGHT, zone, ::schedule
            )
        )
    }
}
