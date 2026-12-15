package ai.bfb.azkar.domain.dailyplan

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.chrono.HijrahChronology
import java.time.temporal.ChronoField

/**
 * Calendar facts are supplied by the data layer. The source is part of the contract:
 * historical days may only use immutable closures; today may use the live ledger;
 * future days may show planned items but never progress or achievements.
 */
enum class CalendarDaySource {
    TODAY_LIVE,
    HISTORICAL_CLOSED,
    HISTORICAL_UNAVAILABLE,
    FUTURE_PLANNED
}

data class CalendarDayFacts(
    val source: CalendarDaySource,
    val plannedItemCount: Int,
    val completedItemCount: Int? = null,
    val achievementScore: Double? = null
) {
    init {
        require(plannedItemCount >= 0)
        completedItemCount?.let { require(it >= 0 && it <= plannedItemCount) }
        achievementScore?.let { require(it.isFinite() && it in 0.0..1.0) }
        when (source) {
            CalendarDaySource.TODAY_LIVE, CalendarDaySource.HISTORICAL_CLOSED ->
                require(completedItemCount != null) { "Verified day progress is required." }
            CalendarDaySource.HISTORICAL_UNAVAILABLE, CalendarDaySource.FUTURE_PLANNED ->
                require(completedItemCount == null && achievementScore == null) {
                    "Unverified or future dates must not expose progress or achievements."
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
    val completedItemCount: Int?,
    val achievementScore: Double?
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
    /**
     * [factsForDate] must resolve each date from its authoritative source.
     * This engine rejects live evidence for historical dates and closure evidence
     * presented as today's mutable ledger.
     */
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
                date == operationalToday ->
                    require(facts.source == CalendarDaySource.TODAY_LIVE) {
                        "Operational today must use its live date-scoped ledger."
                    }
                date < operationalToday ->
                    require(facts.source == CalendarDaySource.HISTORICAL_CLOSED ||
                        facts.source == CalendarDaySource.HISTORICAL_UNAVAILABLE) {
                        "Historical dates require an immutable closure or an unavailable state."
                    }
                else ->
                    require(facts.source == CalendarDaySource.FUTURE_PLANNED) {
                        "Future dates may expose planned items only."
                    }
            }

            val hijri = HijrahChronology.INSTANCE.date(date.plusDays(hijriOffsetDays.toLong()))
            DailyPlanCalendarDay(
                date = date,
                isSelected = date == selectedDate,
                isOperationalToday = date == operationalToday,
                gregorianDay = date.dayOfMonth,
                hijriYear = hijri.get(ChronoField.YEAR),
                hijriMonth = hijri.get(ChronoField.MONTH_OF_YEAR),
                hijriDay = hijri.get(ChronoField.DAY_OF_MONTH),
                source = facts.source,
                plannedItemCount = facts.plannedItemCount,
                completedItemCount = facts.completedItemCount,
                achievementScore = facts.achievementScore
            )
        }

        return DailyPlanMonthCalendar(month, zoneId.id, selectedDate, operationalToday, days)
    }
}
