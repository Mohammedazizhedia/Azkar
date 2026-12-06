package ai.bfb.azkar.domain.widget

import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerTimeCalculatorTest {
    @Test fun calculatesChronologicalTimesForCairo() {
        val day = PrayerTimeCalculator.calculate(
            LocalDate.of(2026, 6, 1), ZoneId.of("Africa/Cairo"),
            PrayerCoordinates(30.0444, 31.2357),
            PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY
        )
        val times = listOf(day.fajr, day.sunrise, day.dhuhr, day.asr, day.maghrib, day.isha)
        assertEquals(6, times.size)
        assertTrue(times.zipWithNext().all { (a, b) -> a.isBefore(b) })
        assertEquals("حساب تقريبي • الهيئة المصرية العامة للمساحة", day.sourceLabel)
    }

    @Test fun hanafiAsrIsNotEarlierThanStandardAsr() {
        val date = LocalDate.of(2026, 12, 4)
        val point = PrayerCoordinates(30.0, 31.0)
        val standard = PrayerTimeCalculator.calculate(date, ZoneId.of("Africa/Cairo"), point, PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY)
        val hanafi = PrayerTimeCalculator.calculate(date, ZoneId.of("Africa/Cairo"), point, PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY, AsrJuristicMethod.HANAFI)
        assertTrue(!hanafi.asr.isBefore(standard.asr))
    }

    @Test fun perPrayerMinuteAdjustmentsAreAppliedAndBounded() {
        val date = LocalDate.of(2026, 12, 4)
        val zone = ZoneId.of("Africa/Cairo")
        val point = PrayerCoordinates(30.0444, 31.2357)
        val base = PrayerTimeCalculator.calculate(date, zone, point, PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY)
        val adjusted = PrayerTimeCalculator.calculate(date, zone, point, PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY,
            adjustments = PrayerMinuteAdjustments(fajr = 5, dhuhr = -2, asr = 3, maghrib = 1, isha = -4))
        assertEquals(base.fajr.plusMinutes(5), adjusted.fajr)
        assertEquals(base.sunrise, adjusted.sunrise)
        assertEquals(base.dhuhr.minusMinutes(2), adjusted.dhuhr)
        assertEquals(base.asr.plusMinutes(3), adjusted.asr)
        assertEquals(base.maghrib.plusMinutes(1), adjusted.maghrib)
        assertEquals(base.isha.minusMinutes(4), adjusted.isha)
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) { PrayerMinuteAdjustments(fajr = 31) }
    }

    @Test fun rejectsInvalidCoordinatesAndManualMethod() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) { PrayerCoordinates(100.0, 0.0) }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            PrayerTimeCalculator.calculate(LocalDate.now(), ZoneId.of("UTC"), PrayerCoordinates(0.0, 0.0), PrayerCalculationMethod.MANUAL)
        }
    }
    @Test fun selectedTimezoneChangesLocalSolarClockTime() {
        val date = LocalDate.of(2026, 12, 5)
        val point = PrayerCoordinates(30.0444, 31.2357)
        val cairo = PrayerTimeCalculator.calculate(date, ZoneId.of("Africa/Cairo"), point, PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY)
        val utc = PrayerTimeCalculator.calculate(date, ZoneId.of("UTC"), point, PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY)
        assertEquals(2L, java.time.Duration.between(utc.dhuhr, cairo.dhuhr).toHours())
    }

    @Test fun egyptianCairoSampleStaysWithinTwoMinutesOfOfficialReference() {
        val day = PrayerTimeCalculator.calculate(
            LocalDate.of(2026, 12, 5), ZoneId.of("Africa/Cairo"),
            PrayerCoordinates(30.0444, 31.2357),
            PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY
        )
        val actual = listOf(day.fajr, day.sunrise, day.dhuhr, day.asr, day.maghrib, day.isha)
        val official = listOf(
            java.time.LocalTime.of(5, 4), java.time.LocalTime.of(6, 36),
            java.time.LocalTime.of(11, 45), java.time.LocalTime.of(14, 36),
            java.time.LocalTime.of(16, 55), java.time.LocalTime.of(18, 17)
        )
        actual.zip(official).forEach { (calculated, reference) ->
            val difference = kotlin.math.abs(java.time.Duration.between(calculated, reference).toMinutes())
            assertTrue("Expected <= 2 minute difference; got $difference for $calculated vs $reference", difference <= 2)
        }
    }


    @Test fun leapYearAndCommonYearSchedulesRemainChronological() {
        val point = PrayerCoordinates(30.0444, 31.2357)
        listOf(LocalDate.of(2024, 2, 29), LocalDate.of(2025, 2, 28)).forEach { date ->
            val day = PrayerTimeCalculator.calculate(
                date, ZoneId.of("Africa/Cairo"), point,
                PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY
            )
            val times = listOf(day.fajr, day.sunrise, day.dhuhr, day.asr, day.maghrib, day.isha)
            assertTrue("Prayer times must remain ordered for $date", times.zipWithNext().all { (a, b) -> a.isBefore(b) })
        }
    }

    // CI regression: assert Cairo's actual UTC+2/UTC+3 offsets across DST.
    @Test fun cairoDaylightSavingOffsetIsReflectedInLocalPrayerTimes() {
        val point = PrayerCoordinates(30.0444, 31.2357)
        val zone = ZoneId.of("Africa/Cairo")
        val winter = PrayerTimeCalculator.calculate(
            LocalDate.of(2026, 1, 15), zone, point,
            PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY
        )
        val summer = PrayerTimeCalculator.calculate(
            LocalDate.of(2026, 7, 15), zone, point,
            PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY
        )
        // Protect the actual Cairo UTC offset transition, independently of seasonal solar movement.
        val winterOffset = LocalDate.of(2026, 1, 15).atTime(12, 0).atZone(zone).offset.totalSeconds
        val summerOffset = LocalDate.of(2026, 7, 15).atTime(12, 0).atZone(zone).offset.totalSeconds
        assertEquals(7_200, winterOffset)
        assertEquals(10_800, summerOffset)
        assertEquals(3_600, summerOffset - winterOffset)
        // Build 10 regression: the calculator must convert solar noon using Cairo's date-specific UTC offset.
        // Comparing winter and summer local Dhuhr also catches a lost +1h DST adjustment.
        assertTrue("Summer local Dhuhr must reflect Cairo's DST offset", summer.dhuhr.isAfter(winter.dhuhr))
    }


    @Test fun everyEgyptianCityPresetProducesOrderedTimesInWinterAndSummer() {
        val dates = listOf(LocalDate.of(2026, 1, 15), LocalDate.of(2026, 7, 15))
        assertTrue(EgyptPrayerCities.all.isNotEmpty())
        EgyptPrayerCities.all.forEach { city ->
            assertEquals("Africa/Cairo", city.timeZoneId)
            dates.forEach { date ->
                val day = PrayerTimeCalculator.calculate(
                    date, ZoneId.of(city.timeZoneId),
                    PrayerCoordinates(city.latitude, city.longitude),
                    PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY
                )
                val times = listOf(day.fajr, day.sunrise, day.dhuhr, day.asr, day.maghrib, day.isha)
                assertTrue("${city.name} must have ordered times on $date", times.zipWithNext().all { (a, b) -> a.isBefore(b) })
            }
        }
    }


    @Test fun cairoCalculationTracksEgyptianSurveyAuthorityPublishedTimesForDecemberSixth2026() {
        val day = PrayerTimeCalculator.calculate(
            LocalDate.of(2026, 12, 6), ZoneId.of("Africa/Cairo"),
            PrayerCoordinates(30.0444, 31.2357),
            PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY
        )
        // Reference: Egyptian Survey Authority, https://www.esa.gov.eg/praytimes.aspx
        val calculated = listOf(day.fajr, day.sunrise, day.dhuhr, day.asr, day.maghrib, day.isha)
        val official = listOf(
            java.time.LocalTime.of(5, 5), java.time.LocalTime.of(6, 37),
            java.time.LocalTime.of(11, 46), java.time.LocalTime.of(14, 36),
            java.time.LocalTime.of(16, 55), java.time.LocalTime.of(18, 17)
        )
        calculated.zip(official).forEach { (actual, expected) ->
            val difference = kotlin.math.abs(java.time.Duration.between(actual, expected).toMinutes())
            assertTrue("Expected <= 2 minute difference; got $difference for $actual vs $expected", difference <= 2)
        }
    }


    @Test fun polarDayWithoutSunriseRequiresVerifiedManualTimetable() {
        val error = org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            PrayerTimeCalculator.calculate(
                LocalDate.of(2026, 6, 21),
                ZoneId.of("Europe/Oslo"),
                PrayerCoordinates(69.6492, 18.9553),
                PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY,
                highLatitudeRule = HighLatitudeRule.MIDDLE_OF_NIGHT
            )
        }
        assertTrue(error.message.orEmpty().contains("manual timetable"))
    }


}
