package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.CalendarDayFacts
import ai.bfb.azkar.domain.dailyplan.CalendarDaySource
import ai.bfb.azkar.domain.dailyplan.DailyPlanMonthCalendar
import ai.bfb.azkar.domain.dailyplan.DailyPlanMonthCalendarEngine
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** V2-only month facts; missing V2 evidence is explicitly unavailable, never borrowed from V1. */
class DailyPlanV2MonthCalendarDataSource(
    private val resolver: DailyPlanDashboardSourceResolver,
    private val closureCoordinator: DailyPlanV2ClosureCoordinator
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
        factsForDate = { date -> factsForDate(date, operationalToday, zoneId) }
    )

    private fun factsForDate(date: LocalDate, today: LocalDate, zoneId: ZoneId): CalendarDayFacts = when {
        date < today -> closureCoordinator.loadClosed(date)?.toFacts(CalendarDaySource.HISTORICAL_CLOSED)
            ?: CalendarDayFacts(CalendarDaySource.HISTORICAL_UNAVAILABLE, 0)
        date == today -> {
            val archived = closureCoordinator.loadClosed(date)
            if (archived != null) archived.toFacts(CalendarDaySource.TODAY_LIVE)
            else when (val source = resolver.resolve(date)) {
                is DailyPlanDashboardSource.OpenV2 ->
                    closureCoordinator.preview(date, zoneId.id).toFacts(CalendarDaySource.TODAY_LIVE)
                else -> CalendarDayFacts(CalendarDaySource.TODAY_UNAVAILABLE, 0)
            }
        }
        else -> {
            // Loading the archive directly preserves fail-closed behavior for corrupt V2 snapshots.
            val archived = closureCoordinator.loadClosed(date)
            if (archived != null) CalendarDayFacts(CalendarDaySource.FUTURE_UNAVAILABLE, 0)
            else when (val source = resolver.resolve(date)) {
                is DailyPlanDashboardSource.OpenV2 -> CalendarDayFacts(
                    CalendarDaySource.FUTURE_PLANNED, source.projection.items.size
                )
                else -> CalendarDayFacts(CalendarDaySource.FUTURE_UNAVAILABLE, 0)
            }
        }
    }

    private fun DailyPlanV2ClosureSnapshot.toFacts(source: CalendarDaySource) = CalendarDayFacts(
        source = source,
        plannedItemCount = totalItemCount,
        recordedItemCount = recordedItemCount,
        achievementScore = overallScore
    )
}
