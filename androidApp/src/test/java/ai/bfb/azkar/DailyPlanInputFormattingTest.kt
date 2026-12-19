package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Test

class DailyPlanInputFormattingTest {
    @Test fun acceptsCompactAndColonSeparatedTimes() {
        assertEquals("07:30", normalizeDailyPlanTimeInput("0730"))
        assertEquals("07:30", normalizeDailyPlanTimeInput("7:30"))
        assertEquals("20:05", normalizeDailyPlanTimeInput("2005"))
    }

    @Test fun normalizesArabicAndPersianDigits() {
        assertEquals("07:30", normalizeDailyPlanTimeInput("٠٧:٣٠"))
        assertEquals("20:05", normalizeDailyPlanTimeInput("۲۰۰۵"))
        assertEquals("2026-12-19", normalizeDailyPlanDateInput("٢٠٢٦-١٢-١٩"))
    }

    @Test fun dateInputRemainsIsoAndIsBounded() {
        assertEquals("2026-12-19", normalizeDailyPlanDateInput("2026-12-19extra"))
    }
}
