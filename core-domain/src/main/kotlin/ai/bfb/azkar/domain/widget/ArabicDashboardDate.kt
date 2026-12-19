package ai.bfb.azkar.domain.widget

import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object ArabicDashboardDate {
    private val arabicLocale = Locale("ar", "EG")
    private val weekdays = listOf(
        "الاثنين", "الثلاثاء", "الأربعاء", "الخميس",
        "الجمعة", "السبت", "الأحد"
    )

    fun weekday(date: LocalDate): String = weekdays[date.dayOfWeek.value - 1]

    fun gregorian(date: LocalDate, arabicDigits: Boolean = true): String {
        val locale = if (arabicDigits) arabicLocale else Locale.US
        return DateTimeFormatter.ofPattern("d MMMM yyyy", locale).format(date)
    }

    /**
     * Uses the Android/JDK HijrahChronology implementation (Umm al-Qura on
     * supported Android runtimes). A user offset is explicit and bounded.
     */
    fun hijriUmmAlQura(date: LocalDate, adjustmentDays: Int = 0): String {
        require(adjustmentDays in -2..2)
        val hijri = HijrahDate.from(date.plusDays(adjustmentDays.toLong()))
        return DateTimeFormatter.ofPattern("d MMMM yyyy", arabicLocale).format(hijri)
    }
}
