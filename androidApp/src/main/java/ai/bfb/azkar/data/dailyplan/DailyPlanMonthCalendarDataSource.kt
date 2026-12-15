package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.CalendarDayFacts
import ai.bfb.azkar.domain.dailyplan.CalendarDaySource
import ai.bfb.azkar.domain.dailyplan.DailyPlanMonthCalendar
import ai.bfb.azkar.domain.dailyplan.DailyPlanMonthCalendarEngine
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** Supplies current V1/live ledgers for the operational day. */
fun interface DailyPlanLiveCalendarFactsProvider {
    fun loadOperationalToday(date: LocalDate): CalendarDayFacts
}

/** Supplies the existing V1 plan's scheduled item count for a future date. */
fun interface DailyPlanFutureCalendarPlanProvider {
    fun loadPlannedItemCount(date: LocalDate): Int
}

/**
 * Date-source adapter for the month calendar.
 * Historical dates read immutable closures only; today and future dates are delegated
 * to explicit V1 providers. This adapter never reads V2 rules or migration staging.
 */
class DailyPlanMonthCalendarDataSource(
    private val closureStore: DailyPlanClosureStore,
    private val liveFactsProvider: DailyPlanLiveCalendarFactsProvider,
    private val futurePlanProvider: DailyPlanFutureCalendarPlanProvider
) {
    fun project(
        month: YearMonth,
        selectedDate: LocalDate,
        operationalToday: LocalDate,
        zoneId: ZoneId,
        hijriOffsetDays: Int = 0
    ): DailyPlanMonthCalendar = DailyPlanMonthCalendarEngine.project(
        month = month,
        selectedDate = selectedDate,
        operationalToday = operationalToday,
        zoneId = zoneId,
        hijriOffsetDays = hijriOffsetDays,
        factsForDate = { date -> factsForDate(date, operationalToday) }
    )

    private fun factsForDate(date: LocalDate, operationalToday: LocalDate): CalendarDayFacts =
        when {
            date < operationalToday ->
                closureStore.load(date)?.let { snapshot ->
                    CalendarDayFacts(
                        source = CalendarDaySource.HISTORICAL_CLOSED,
                        plannedItemCount = snapshot.totalItemCount,
                        recordedItemCount = snapshot.recordedItemCount,
                        achievementScore = snapshot.overallScore
                    )
                } ?: CalendarDayFacts(CalendarDaySource.HISTORICAL_UNAVAILABLE, 0)

            date == operationalToday ->
                liveFactsProvider.loadOperationalToday(date).also {
                    require(it.source == CalendarDaySource.TODAY_LIVE) {
                        "Live calendar provider must return TODAY_LIVE facts."
                    }
                }

            else -> CalendarDayFacts(
                source = CalendarDaySource.FUTURE_PLANNED,
                plannedItemCount = futurePlanProvider.loadPlannedItemCount(date).also {
                    require(it >= 0) { "Future planned item count cannot be negative." }
                }
            )
        }
}
