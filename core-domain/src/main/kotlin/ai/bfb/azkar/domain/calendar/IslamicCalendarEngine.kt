package ai.bfb.azkar.domain.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.chrono.HijrahChronology
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class IslamicCalendarEvent(val arabicLabel: String) {
    NONE(""),
    EID_FITR("عيد الفطر"),
    EID_ADHA("عيد الأضحى"),
    TASHREEQ("أيام التشريق"),
    ARAFAH("يوم عرفة"),
    FIRST_TEN_DHUL_HIJJAH("العشر الأوائل من ذي الحجة"),
    RAMADAN("رمضان"),
    ASHURA("عاشوراء")
}

data class IslamicCalendarDay(
    val gregorianDate: LocalDate,
    val hijriYear: Int,
    val hijriMonth: Int,
    val hijriDay: Int,
    val event: IslamicCalendarEvent,
    val isFriday: Boolean,
    val isMondayOrThursday: Boolean
)

data class IslamicCalendarMonth(
    val hijriYear: Int,
    val hijriMonth: Int,
    val leadingEmptyCells: Int,
    val days: List<IslamicCalendarDay>
) {
    init {
        require(hijriMonth in 1..12)
        require(leadingEmptyCells in 0..6)
        require(days.isNotEmpty())
        require(days.all { it.hijriYear == hijriYear && it.hijriMonth == hijriMonth })
    }
}

object IslamicCalendarEngine {
    val monthNames = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val arabicLocale = Locale("ar", "EG")
    private val arabicWeekdays = listOf(
        "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "الأحد"
    )

    /** Canonical weekday and Gregorian/Hijri date formatting for every app surface. */
    fun weekdayLabel(date: LocalDate): String = arabicWeekdays[date.dayOfWeek.value - 1]

    fun gregorianDateLabel(date: LocalDate, arabicDigits: Boolean = true): String {
        val locale = if (arabicDigits) arabicLocale else Locale.US
        return DateTimeFormatter.ofPattern("d MMMM yyyy", locale).format(date)
    }

    fun monthFor(date: LocalDate, offsetDays: Int = 0): Pair<Int, Int> {
        require(offsetDays in -2..2) { "Hijri date adjustment must be between -2 and +2 days." }
        val hijri = HijrahDate.from(date.plusDays(offsetDays.toLong()))
        return hijri.get(ChronoField.YEAR) to hijri.get(ChronoField.MONTH_OF_YEAR)
    }

    fun month(year: Int, month: Int, offsetDays: Int = 0): IslamicCalendarMonth {
        require(offsetDays in -2..2) { "Hijri date adjustment must be between -2 and +2 days." }
        require(month in 1..12) { "Hijri month must be between 1 and 12." }
        val firstHijri = HijrahChronology.INSTANCE.date(year, month, 1) as HijrahDate
        val firstGregorian = LocalDate.ofEpochDay(firstHijri.toEpochDay())
            .minusDays(offsetDays.toLong())
        val leading = (firstGregorian.dayOfWeek.value + 1) % 7
        val days = (1..firstHijri.lengthOfMonth()).map { dayNumber ->
            val gregorian = firstGregorian.plusDays((dayNumber - 1).toLong())
            val actualHijri = HijrahDate.from(gregorian.plusDays(offsetDays.toLong()))
            IslamicCalendarDay(
                gregorianDate = gregorian,
                hijriYear = actualHijri.get(ChronoField.YEAR),
                hijriMonth = actualHijri.get(ChronoField.MONTH_OF_YEAR),
                hijriDay = actualHijri.get(ChronoField.DAY_OF_MONTH),
                event = eventFor(actualHijri),
                isFriday = gregorian.dayOfWeek == DayOfWeek.FRIDAY,
                isMondayOrThursday = gregorian.dayOfWeek == DayOfWeek.MONDAY ||
                    gregorian.dayOfWeek == DayOfWeek.THURSDAY
            )
        }
        return IslamicCalendarMonth(year, month, leading, days)
    }

    fun shiftMonth(year: Int, month: Int, amount: Long): Pair<Int, Int> {
        require(month in 1..12)
        val shifted = (HijrahChronology.INSTANCE.date(year, month, 1) as HijrahDate)
            .plus(amount, ChronoUnit.MONTHS)
        return shifted.get(ChronoField.YEAR) to shifted.get(ChronoField.MONTH_OF_YEAR)
    }

    fun dayFor(date: LocalDate, offsetDays: Int = 0): IslamicCalendarDay {
        require(offsetDays in -2..2) { "Hijri date adjustment must be between -2 and +2 days." }
        val hijri = HijrahDate.from(date.plusDays(offsetDays.toLong()))
        return IslamicCalendarDay(
            gregorianDate = date,
            hijriYear = hijri.get(ChronoField.YEAR),
            hijriMonth = hijri.get(ChronoField.MONTH_OF_YEAR),
            hijriDay = hijri.get(ChronoField.DAY_OF_MONTH),
            event = eventFor(hijri),
            isFriday = date.dayOfWeek == DayOfWeek.FRIDAY,
            isMondayOrThursday = date.dayOfWeek == DayOfWeek.MONDAY ||
                date.dayOfWeek == DayOfWeek.THURSDAY
        )
    }

    fun eventFor(date: LocalDate, offsetDays: Int = 0): IslamicCalendarEvent {
        require(offsetDays in -2..2)
        return eventFor(HijrahDate.from(date.plusDays(offsetDays.toLong())))
    }

    fun hijriDateLabel(date: LocalDate, offsetDays: Int = 0): String {
        require(offsetDays in -2..2)
        val hijri = HijrahDate.from(date.plusDays(offsetDays.toLong()))
        val month = hijri.get(ChronoField.MONTH_OF_YEAR)
        return "${hijri.get(ChronoField.DAY_OF_MONTH)} ${monthNames[month - 1]} ${hijri.get(ChronoField.YEAR)} هـ"
    }

    private fun eventFor(date: HijrahDate): IslamicCalendarEvent {
        val month = date.get(ChronoField.MONTH_OF_YEAR)
        val day = date.get(ChronoField.DAY_OF_MONTH)
        return when {
            month == 10 && day == 1 -> IslamicCalendarEvent.EID_FITR
            month == 12 && day == 10 -> IslamicCalendarEvent.EID_ADHA
            month == 12 && day in 11..13 -> IslamicCalendarEvent.TASHREEQ
            month == 12 && day == 9 -> IslamicCalendarEvent.ARAFAH
            month == 12 && day in 1..10 -> IslamicCalendarEvent.FIRST_TEN_DHUL_HIJJAH
            month == 9 -> IslamicCalendarEvent.RAMADAN
            month == 1 && day == 10 -> IslamicCalendarEvent.ASHURA
            else -> IslamicCalendarEvent.NONE
        }
    }
}
