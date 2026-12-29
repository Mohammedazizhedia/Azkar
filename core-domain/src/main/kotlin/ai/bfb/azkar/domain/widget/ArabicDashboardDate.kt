package ai.bfb.azkar.domain.widget

import ai.bfb.azkar.domain.calendar.IslamicCalendarEngine
import java.time.LocalDate

/**
 * Compatibility facade for widget callers.
 * All weekday, Gregorian and Hijri date calculations delegate to the app's
 * single canonical IslamicCalendarEngine.
 */
object ArabicDashboardDate {
    fun weekday(date: LocalDate): String =
        IslamicCalendarEngine.weekdayLabel(date)

    fun gregorian(date: LocalDate, arabicDigits: Boolean = true): String =
        IslamicCalendarEngine.gregorianDateLabel(date, arabicDigits)

    fun hijriUmmAlQura(date: LocalDate, adjustmentDays: Int = 0): String =
        IslamicCalendarEngine.hijriDateLabel(date, adjustmentDays).removeSuffix(" هـ")
}
