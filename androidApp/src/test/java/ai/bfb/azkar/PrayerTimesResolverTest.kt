package ai.bfb.azkar

import ai.bfb.azkar.domain.widget.PrayerCalculationMethod
import ai.bfb.azkar.domain.widget.PrayerDashboardPreferences
import ai.bfb.azkar.domain.widget.PrayerMinuteAdjustments
import ai.bfb.azkar.domain.widget.PrayerTimeSource
import ai.bfb.azkar.domain.widget.PrayerCoordinates
import ai.bfb.azkar.domain.widget.PrayerTimeCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class PrayerTimesResolverTest {
    @Test
    fun manualSettingsResolveThroughSharedResolver() {
        val config = PrayerDashboardPreferences(
            locationLabel = "القاهرة",
            timeZoneId = "Africa/Cairo",
            source = PrayerTimeSource.MANUAL,
            manualFajr = "04:15",
            manualSunrise = "05:40",
            manualDhuhr = "11:50",
            manualAsr = "15:20",
            manualMaghrib = "18:05",
            manualIsha = "19:25"
        )

        val result = prayerTimesFor(config, LocalDate.of(2026, 12, 12))

        assertEquals("04:15", result.fajr.toString())
        assertEquals("05:40", result.sunrise.toString())
        assertEquals("11:50", result.dhuhr.toString())
        assertEquals("15:20", result.asr.toString())
        assertEquals("18:05", result.maghrib.toString())
        assertEquals("19:25", result.isha.toString())
        assertEquals("جدول يدوي • القاهرة", result.sourceLabel)
    }

    @Test
    fun calculatedSettingsUseTheCanonicalPrayerCalculator() {
        val config = PrayerDashboardPreferences(
            locationLabel = "القاهرة",
            timeZoneId = "Africa/Cairo",
            source = PrayerTimeSource.CALCULATED,
            calculationMethod = PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY,
            latitude = 30.0444,
            longitude = 31.2357,
            minuteAdjustments = PrayerMinuteAdjustments(fajr = 1, maghrib = -1)
        )
        val date = LocalDate.of(2026, 12, 12)

        val expected = PrayerTimeCalculator.calculate(
            date,
            ZoneId.of(config.timeZoneId),
            PrayerCoordinates(requireNotNull(config.latitude), requireNotNull(config.longitude)),
            config.calculationMethod,
            config.asrMethod,
            config.highLatitudeRule,
            config.minuteAdjustments
        )

        assertEquals(expected, prayerTimesFor(config, date))
    }
}
