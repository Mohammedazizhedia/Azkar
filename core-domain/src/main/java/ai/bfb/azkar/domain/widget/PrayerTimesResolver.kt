package ai.bfb.azkar.domain.widget

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Resolves a date's prayer timetable using the user's existing calculation
 * or manually entered schedule. This is a pure domain operation over saved
 * preferences; it does not persist or mutate prayer settings.
 */
fun prayerTimesFor(config: PrayerDashboardPreferences, date: LocalDate): PrayerTimesDay {
    if (config.source == PrayerTimeSource.CALCULATED) {
        return PrayerTimeCalculator.calculate(
            date,
            ZoneId.of(config.timeZoneId),
            PrayerCoordinates(requireNotNull(config.latitude), requireNotNull(config.longitude)),
            config.calculationMethod,
            config.asrMethod,
            config.highLatitudeRule,
            config.minuteAdjustments
        )
    }
    val adjustments = config.minuteAdjustments
    fun adjusted(value: String?, minutes: Int): LocalTime =
        LocalTime.parse(requireNotNull(value)).plusMinutes(minutes.toLong())
    return PrayerTimesDay(
        date,
        adjusted(config.manualFajr, adjustments.fajr),
        LocalTime.parse(requireNotNull(config.manualSunrise)),
        adjusted(config.manualDhuhr, adjustments.dhuhr),
        adjusted(config.manualAsr, adjustments.asr),
        adjusted(config.manualMaghrib, adjustments.maghrib),
        adjusted(config.manualIsha, adjustments.isha),
        "جدول يدوي • " + config.locationLabel
    )
}
