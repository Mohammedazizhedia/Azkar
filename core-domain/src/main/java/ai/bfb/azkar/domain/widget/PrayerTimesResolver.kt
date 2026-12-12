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
    return PrayerTimesDay(
        date,
        LocalTime.parse(requireNotNull(config.manualFajr)),
        LocalTime.parse(requireNotNull(config.manualSunrise)),
        LocalTime.parse(requireNotNull(config.manualDhuhr)),
        LocalTime.parse(requireNotNull(config.manualAsr)),
        LocalTime.parse(requireNotNull(config.manualMaghrib)),
        LocalTime.parse(requireNotNull(config.manualIsha)),
        "جدول يدوي • " + config.locationLabel
    )
}
