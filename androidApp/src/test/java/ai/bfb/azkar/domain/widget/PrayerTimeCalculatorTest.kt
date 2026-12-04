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
        assertEquals("حساب فلكي تقريبي — EGYPTIAN_GENERAL_AUTHORITY", day.sourceLabel)
    }

    @Test fun hanafiAsrIsNotEarlierThanStandardAsr() {
        val date = LocalDate.of(2026, 12, 4)
        val point = PrayerCoordinates(30.0, 31.0)
        val standard = PrayerTimeCalculator.calculate(date, ZoneId.of("Africa/Cairo"), point, PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY)
        val hanafi = PrayerTimeCalculator.calculate(date, ZoneId.of("Africa/Cairo"), point, PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY, AsrJuristicMethod.HANAFI)
        assertTrue(!hanafi.asr.isBefore(standard.asr))
    }

    @Test fun rejectsInvalidCoordinatesAndManualMethod() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) { PrayerCoordinates(100.0, 0.0) }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            PrayerTimeCalculator.calculate(LocalDate.now(), ZoneId.of("UTC"), PrayerCoordinates(0.0, 0.0), PrayerCalculationMethod.MANUAL)
        }
    }
}
