package ai.bfb.azkar.domain.dailyplan

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.chrono.HijrahChronology
import java.time.temporal.ChronoField

enum class CalendarDaySource { TODAY_LIVE, TODAY_UNAVAILABLE, HISTORICAL_CLOSED, HISTORICAL_UNAVAILABLE, FUTURE_PLANNED, FUTURE_UNAVAILABLE }

data class CalendarDayFacts(
    val source: CalendarDaySource,
    val plannedItemCount: Int,
    val recordedItemCount: Int? = null,
    val achievementScore: Double? = null,
    val adhkarItemCount: Int = 0,
    val quranItemCount: Int = 0,
    val prayerItemCount: Int = 0
) {
    init {
        require(plannedItemCount >= 0)
        recordedItemCount?.let { require(it >= 0 && it <= plannedItemCount) }
        achievementScore?.let { require(it.isFinite() && it in 0.0..1.0) }
        require(adhkarItemCount >= 0 && quranItemCount >= 0 && prayerItemCount >= 0)
        when (source) {
            CalendarDaySource.TODAY_LIVE, CalendarDaySource.HISTORICAL_CLOSED ->
                require(recordedItemCount != null) { "Verified day progress is required." }
            CalendarDaySource.TODAY_UNAVAILABLE, CalendarDaySource.HISTORICAL_UNAVAILABLE,
            CalendarDaySource.FUTURE_PLANNED, CalendarDaySource.FUTURE_UNAVAILABLE ->
                require(recordedItemCount == null && achievementScore == null) {
                    "Unavailable or future dates must not expose progress or achievements."
                }
        }
    }
}

data class DailyPlanCalendarDay(
    val date: LocalDate,
    val isSelected: Boolean,
    val isOperationalToday: Boolean,
    val gregorianDay: Int,
    val hijriYear: Int,
    val hijriMonth: Int,
    val hijriDay: Int,
    val source: CalendarDaySource,
    val plannedItemCount: Int,
    val recordedItemCount: Int?,
    val achievementScore: Double?,
    val adhkarItemCount: Int = 0,
    val quranItemCount: Int = 0,
    val prayerItemCount: Int = 0
)

data class DailyPlanMonthCalendar(
    val month: YearMonth,
    val zoneId: String,
    val selectedDate: LocalDate,
    val operationalToday: LocalDate,
    val days: List<DailyPlanCalendarDay>
) {
    init {
        require(days.size == month.lengthOfMonth())
        require(days.map { it.date } == (1..month.lengthOfMonth()).map { month.atDay(it) })
        require(days.count { it.isSelected } == 1)
        require(days.count { it.isOperationalToday } <= 1)
    }
}

object DailyPlanMonthCalendarEngine {
    fun project(
        month: YearMonth,
        selectedDate: LocalDate,
        operationalToday: LocalDate,
        zoneId: ZoneId,
        hijriOffsetDays: Int = 0,
        factsForDate: (LocalDate) -> CalendarDayFacts
    ): DailyPlanMonthCalendar {
        require(selectedDate.year == month.year && selectedDate.month == month.month) {
            "Selected date must belong to the requested month."
        }
        require(hijriOffsetDays in -2..2) { "Hijri adjustment must be between -2 and +2 days." }
        val days = (1..month.lengthOfMonth()).map { day ->
            val date = month.atDay(day)
            val facts = factsForDate(date)
            when {
                date == operationalToday -> require(
                    facts.source == CalendarDaySource.TODAY_LIVE ||
                        facts.source == CalendarDaySource.TODAY_UNAVAILABLE
                ) { "Operational today requires its live date-scoped ledger or an unavailable state." }
                date < operationalToday -> require(
                    facts.source == CalendarDaySource.HISTORICAL_CLOSED ||
                        facts.source == CalendarDaySource.HISTORICAL_UNAVAILABLE
                ) { "Historical dates require an immutable closure or an unavailable state." }
                else -> require(
                    facts.source == CalendarDaySource.FUTURE_PLANNED ||
                        facts.source == CalendarDaySource.FUTURE_UNAVAILABLE
                ) { "Future dates may expose planned items only, or be explicitly unavailable." }
            }
            val hijri = HijrahChronology.INSTANCE.date(date.plusDays(hijriOffsetDays.toLong()))
            DailyPlanCalendarDay(
                date, date == selectedDate, date == operationalToday, date.dayOfMonth,
                hijri.get(ChronoField.YEAR), hijri.get(ChronoField.MONTH_OF_YEAR),
                hijri.get(ChronoField.DAY_OF_MONTH), facts.source, facts.plannedItemCount,
                facts.recordedItemCount, facts.achievementScore,
                facts.adhkarItemCount, facts.quranItemCount, facts.prayerItemCount
            )
        }
        return DailyPlanMonthCalendar(month, zoneId.id, selectedDate, operationalToday, days)
    }
}
