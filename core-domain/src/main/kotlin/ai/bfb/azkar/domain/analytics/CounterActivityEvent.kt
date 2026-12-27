package ai.bfb.azkar.domain.analytics

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class CounterActivityEvent(
    val id: String,
    val dhikrId: String,
    val delta: Int,
    val resultingCount: Int,
    val target: Int,
    val occurredAtEpochMillis: Long
) {
    init {
        require(id.isNotBlank() && dhikrId.isNotBlank())
        require(delta == -1 || delta == 1)
        require(resultingCount >= 0 && target >= 1)
        require(occurredAtEpochMillis > 0)
    }
}

data class DailyCounterTotal(val date: LocalDate, val increments: Int)

object CounterAnalytics {
    fun dailyTotals(
        events: List<CounterActivityEvent>,
        today: LocalDate,
        zone: ZoneId,
        days: Int = 30
    ): List<DailyCounterTotal> = dailyTotals(events, today, days) { instant ->
        instant.atZone(zone).toLocalDate()
    }

    /** The caller supplies the app-wide operational-date resolver (midnight, Fajr, or Maghrib). */
    fun dailyTotals(
        events: List<CounterActivityEvent>,
        today: LocalDate,
        days: Int,
        operationalDateForInstant: (Instant) -> LocalDate
    ): List<DailyCounterTotal> {
        require(days in 1..366)
        val start = today.minusDays((days - 1).toLong())
        val totals = events.asSequence()
            .map { Instant.ofEpochMilli(it.occurredAtEpochMillis) to it.delta }
            .map { (instant, delta) -> operationalDateForInstant(instant) to delta }
            .filter { (date, _) -> !date.isBefore(start) && !date.isAfter(today) }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, deltas) -> deltas.sum().coerceAtLeast(0) }
        return (0 until days).map { offset ->
            val date = start.plusDays(offset.toLong())
            DailyCounterTotal(date, totals[date] ?: 0)
        }
    }

    fun currentStreak(events: List<CounterActivityEvent>, today: LocalDate, zone: ZoneId): Int =
        currentStreak(events, today) { instant -> instant.atZone(zone).toLocalDate() }

    /** A day counts toward the streak only when its net accepted activity remains positive. */
    fun currentStreak(
        events: List<CounterActivityEvent>,
        today: LocalDate,
        operationalDateForInstant: (Instant) -> LocalDate
    ): Int {
        val activeDates = events.asSequence()
            .groupBy { event ->
                operationalDateForInstant(Instant.ofEpochMilli(event.occurredAtEpochMillis))
            }
            .filterValues { dayEvents -> dayEvents.sumOf { it.delta } > 0 }
            .keys
        var cursor = if (today in activeDates) today else today.minusDays(1)
        var streak = 0
        while (cursor in activeDates) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }
}
