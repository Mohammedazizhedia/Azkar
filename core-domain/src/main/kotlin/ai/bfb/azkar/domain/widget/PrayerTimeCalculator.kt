package ai.bfb.azkar.domain.widget

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.*

data class PrayerCoordinates(val latitude: Double, val longitude: Double) {
    init {
        require(latitude in -90.0..90.0)
        require(longitude in -180.0..180.0)
    }
}

/**
 * Offline solar-position prayer-time calculator.
 * Results are estimates and must be checked against the user's local authority.
 */
object PrayerTimeCalculator {
    private const val SUNRISE_ALTITUDE_DEGREES = -0.833
    private const val DHUHR_SAFETY_MINUTES = 1.0
    private const val MAGHRIB_SAFETY_MINUTES = 1.0

    fun calculate(
        date: LocalDate,
        zone: ZoneId,
        coordinates: PrayerCoordinates,
        method: PrayerCalculationMethod,
        asrMethod: AsrJuristicMethod = AsrJuristicMethod.STANDARD,
        highLatitudeRule: HighLatitudeRule = HighLatitudeRule.MIDDLE_OF_NIGHT,
        adjustments: PrayerMinuteAdjustments = PrayerMinuteAdjustments()
    ): PrayerTimesDay {
        require(method != PrayerCalculationMethod.MANUAL) { "Choose a calculation method" }
        val angles = method.angles()
        val solar = solarDay(date, zone, coordinates)
        val nextSolar = solarDay(date.plusDays(1), zone, coordinates)
        val nightLength = (nextSolar.sunrise - solar.sunset).let { if (it < 0) it + 24.0 else it }
        val fajrPortion = highLatitudePortion(angles.fajr, highLatitudeRule)
        val ishaPortion = if (angles.ishaAngle != null) highLatitudePortion(angles.ishaAngle, highLatitudeRule)
            else (angles.ishaMinutes!! / 60.0).coerceAtMost(0.5)

        val fajrAngle = hourAngleForAltitude(coordinates.latitude, solar.declination, -angles.fajr)
        val sunriseAngle = hourAngleForAltitude(coordinates.latitude, solar.declination, SUNRISE_ALTITUDE_DEGREES)
        val sunsetAngle = sunriseAngle
        val asrFactor = if (asrMethod == AsrJuristicMethod.HANAFI) 2.0 else 1.0
        val asrAltitude = Math.toDegrees(atan(1.0 / (asrFactor + tan(Math.toRadians(abs(coordinates.latitude - solar.declination))))))
        val asrAngle = hourAngleForAltitude(coordinates.latitude, solar.declination, asrAltitude)

        var fajrHours = solar.noon - (fajrAngle ?: (nightLength * fajrPortion))
        var sunriseHours = solar.noon - (sunriseAngle ?: nightLength * 0.25)
        var dhuhrHours = solar.noon + DHUHR_SAFETY_MINUTES / 60.0
        var asrHours = solar.noon + requireNotNull(asrAngle) {
            "Asr time cannot be calculated for this location and date; enter a verified manual timetable."
        }
        var maghribHours = solar.noon + (sunsetAngle ?: 0.25) + MAGHRIB_SAFETY_MINUTES / 60.0
        var ishaHours = if (angles.ishaMinutes != null) {
            maghribHours + angles.ishaMinutes / 60.0
        } else {
            solar.noon + (hourAngleForAltitude(coordinates.latitude, solar.declination, -angles.ishaAngle!!)
                ?: nightLength * ishaPortion)
        }

        // Clamp twilight intervals to the configured fraction of the actual night.
        val maxFajrLead = nightLength * fajrPortion
        if (solar.sunrise - fajrHours > maxFajrLead) fajrHours = solar.sunrise - maxFajrLead
        val maxIshaLag = nightLength * ishaPortion
        if (ishaHours - solar.sunset > maxIshaLag) ishaHours = solar.sunset + maxIshaLag

        val times = listOf(
            fajrHours + adjustments.fajr / 60.0,
            sunriseHours,
            dhuhrHours + adjustments.dhuhr / 60.0,
            asrHours + adjustments.asr / 60.0,
            maghribHours + adjustments.maghrib / 60.0,
            ishaHours + adjustments.isha / 60.0
        )
            .map { hour ->
                val localHour = hour.coerceIn(0.0, 23.9997)
                LocalTime.ofNanoOfDay((localHour * 3_600_000_000_000.0).roundToLong().coerceIn(0L, 86_399_999_999_999L))
            }
        val ordered = times.toMutableList()
        for (i in 1 until ordered.size) {
            if (!ordered[i].isAfter(ordered[i - 1])) ordered[i] = ordered[i - 1].plusMinutes(1)
        }
        return PrayerTimesDay(
            date = date,
            fajr = ordered[0],
            sunrise = ordered[1],
            dhuhr = ordered[2],
            asr = ordered[3],
            maghrib = ordered[4],
            isha = ordered[5],
            sourceLabel = "حساب تقريبي • ${method.arabicLabel()}"
        )
    }

    private data class Angles(val fajr: Double, val ishaAngle: Double?, val ishaMinutes: Double?)
    private data class SolarDay(val noon: Double, val sunrise: Double, val sunset: Double, val declination: Double)

    private fun PrayerCalculationMethod.arabicLabel(): String = when (this) {
        PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY -> "الهيئة المصرية العامة للمساحة"
        PrayerCalculationMethod.UMM_AL_QURA -> "أم القرى"
        PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE -> "رابطة العالم الإسلامي"
        PrayerCalculationMethod.NORTH_AMERICA -> "أمريكا الشمالية"
        PrayerCalculationMethod.KARACHI -> "كراتشي"
        PrayerCalculationMethod.MANUAL -> "يدوي"
    }

    private fun PrayerCalculationMethod.angles(): Angles = when (this) {
        PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY -> Angles(19.5, 17.5, null)
        PrayerCalculationMethod.UMM_AL_QURA -> Angles(18.5, null, 90.0)
        PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE -> Angles(18.0, 17.0, null)
        PrayerCalculationMethod.NORTH_AMERICA -> Angles(15.0, 15.0, null)
        PrayerCalculationMethod.KARACHI -> Angles(18.0, 18.0, null)
        PrayerCalculationMethod.MANUAL -> error("Manual schedule is not calculated")
    }

    private fun solarDay(date: LocalDate, zone: ZoneId, point: PrayerCoordinates): SolarDay {
        val day = date.dayOfYear.toDouble()
        // Use the actual Gregorian year length so leap years do not shift the solar model.
        val gamma = 2.0 * PI / date.lengthOfYear().toDouble() * (day - 1.0)
        val equationMinutes = 229.18 * (0.000075 + 0.001868 * cos(gamma) - 0.032077 * sin(gamma) -
            0.014615 * cos(2 * gamma) - 0.040849 * sin(2 * gamma))
        val declination = 0.006918 - 0.399912 * cos(gamma) + 0.070257 * sin(gamma) -
            0.006758 * cos(2 * gamma) + 0.000907 * sin(2 * gamma) -
            0.002697 * cos(3 * gamma) + 0.00148 * sin(3 * gamma)
        val offset = zone.rules.getOffset(date.atTime(12, 0).atZone(zone).toInstant()).totalSeconds / 3600.0
        val noon = 12.0 - equationMinutes / 60.0 - point.longitude / 15.0 + offset
        val latitudeRad = Math.toRadians(point.latitude)
        val declinationDeg = Math.toDegrees(declination)
        val sunriseAngle = requireNotNull(hourAngleForAltitude(point.latitude, declinationDeg, SUNRISE_ALTITUDE_DEGREES)) {
            "Sunrise/sunset cannot be calculated for this location and date; enter a verified manual timetable."
        }
        return SolarDay(noon, noon - sunriseAngle, noon + sunriseAngle, declinationDeg)
    }

    private fun hourAngleForAltitude(latitude: Double, declination: Double, altitude: Double): Double? {
        val lat = Math.toRadians(latitude)
        val dec = Math.toRadians(declination)
        val alt = Math.toRadians(altitude)
        val denominator = cos(lat) * cos(dec)
        if (abs(denominator) < 1e-10) return null
        val cosine = (sin(alt) - sin(lat) * sin(dec)) / denominator
        if (cosine !in -1.0..1.0) return null
        return Math.toDegrees(acos(cosine)) / 15.0
    }

    private fun highLatitudePortion(angle: Double, rule: HighLatitudeRule): Double = when (rule) {
        HighLatitudeRule.MIDDLE_OF_NIGHT -> 0.5
        HighLatitudeRule.ONE_SEVENTH -> 1.0 / 7.0
        HighLatitudeRule.ANGLE_BASED -> angle / 60.0
    }

    private fun Double.roundToLong(): Long = kotlin.math.round(this).toLong()
}
