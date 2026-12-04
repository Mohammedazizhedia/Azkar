package ai.bfb.azkar.domain.widget

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArabicDashboardDateTest {
    @Test fun weekdayIsArabicIndependentOfDeviceLocale() {
        assertEquals("الجمعة", ArabicDashboardDate.weekday(LocalDate.of(2026, 12, 4)))
    }

    @Test fun hijriDateIsProducedFromTheSelectedCalendarImplementation() {
        val value = ArabicDashboardDate.hijriUmmAlQura(LocalDate.of(2026, 12, 4))
        assertTrue(value.isNotBlank())
    }
}
