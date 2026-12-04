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
    ): List<DailyCounterTotal> {
        require(days in 1..366)
        val start = today.minusDays((days - 1).toLong())
        val totals = events.asSequence()
            .filter { it.delta > 0 }
            .map { Instant.ofEpochMilli(it.occurredAtEpochMillis).atZone(zone).toLocalDate() to it.delta }
            .filter { (date, _) -> !date.isBefore(start) && !date.isAfter(today) }
            .groupingBy { it.first }
            .fold(0) { acc, item -> acc + item.second }
        return (0 until days).map { offset ->
            val date = start.plusDays(offset.toLong())
            DailyCounterTotal(date, totals[date] ?: 0)
        }
    }

    fun currentStreak(events: List<CounterActivityEvent>, today: LocalDate, zone: ZoneId): Int {
        val activeDates = events.asSequence()
            .filter { it.delta > 0 }
            .map { Instant.ofEpochMilli(it.occurredAtEpochMillis).atZone(zone).toLocalDate() }
            .toSet()
        var cursor = if (today in activeDates) today else today.minusDays(1)
        var streak = 0
        while (cursor in activeDates) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }
}
