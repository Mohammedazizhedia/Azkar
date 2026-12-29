package ai.bfb.azkar.domain.widget

import java.time.LocalDate
import ai.bfb.azkar.domain.calendar.IslamicCalendarEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArabicDashboardDateTest {
    @Test fun weekdayIsArabicIndependentOfDeviceLocale() {
        assertEquals("الجمعة", ArabicDashboardDate.weekday(LocalDate.of(2026, 12, 4)))
    }

    @Test fun widgetDateAdapterDelegatesEveryDateFieldToTheCanonicalCalendar() {
        val date = LocalDate.of(2026, 12, 4)
        assertEquals(IslamicCalendarEngine.weekdayLabel(date), ArabicDashboardDate.weekday(date))
        assertEquals(IslamicCalendarEngine.gregorianDateLabel(date, false), ArabicDashboardDate.gregorian(date, false))
        (-2..2).forEach { adjustment ->
            assertEquals(
                IslamicCalendarEngine.hijriDateLabel(date, adjustment).removeSuffix(" هـ"),
                ArabicDashboardDate.hijriUmmAlQura(date, adjustment)
            )
        }
        assertTrue(ArabicDashboardDate.hijriUmmAlQura(date).isNotBlank())
    }
}
