package ai.bfb.azkar.domain.dailyplan

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

enum class AchievementPeriod { DAY, WEEK, MONTH, YEAR }

data class AchievementPeriodSummary(
    val period: AchievementPeriod,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val asOfDate: LocalDate,
    val includedDays: Int,
    val closedDays: Int,
    val completedItems: Int,
    val totalItems: Int,
    val axes: List<AxisScore>,
    val overallScore: Double
) {
    init {
        require(startDate <= endDate && asOfDate in startDate..endDate)
        require(includedDays >= 0 && closedDays in 0..includedDays)
        require(completedItems >= 0 && totalItems >= completedItems)
        require(overallScore.isFinite() && overallScore in 0.0..1.0)
        require(axes.map { it.axis }.distinct().size == axes.size)
    }
}

/** Aggregates immutable closed days plus today's live summary; missing history is never reconstructed. */
object AchievementAggregationEngine {
    fun range(period: AchievementPeriod, asOfDate: LocalDate): Pair<LocalDate, LocalDate> =
        when (period) {
            AchievementPeriod.DAY -> asOfDate to asOfDate
            AchievementPeriod.WEEK -> {
                val start = asOfDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                start to start.plusDays(6)
            }
            AchievementPeriod.MONTH -> {
                val start = asOfDate.withDayOfMonth(1)
                start to start.withDayOfMonth(start.lengthOfMonth())
            }
            AchievementPeriod.YEAR -> {
                val start = asOfDate.withDayOfYear(1)
                start to start.withDayOfYear(start.lengthOfYear())
            }
        }

    fun aggregate(
        period: AchievementPeriod,
        asOfDate: LocalDate,
        summaries: List<AccountabilitySummary>,
        weights: PlanWeights = PlanWeights()
    ): AchievementPeriodSummary {
        require(summaries.map { it.date }.distinct().size == summaries.size) {
            "Duplicate daily achievement summaries are not allowed."
        }
        val (start, end) = range(period, asOfDate)
        val included = summaries.asSequence()
            .filter { it.date in start..asOfDate }
            .filter { it.date == asOfDate || it.isClosed }
            .sortedBy { it.date }
            .toList()
        val axisTotals = PlanAxis.entries.map { axis ->
            val entries = included.mapNotNull { day -> day.axes.singleOrNull { it.axis == axis } }
            val completed = entries.sumOf { it.completedUnits }
            val target = entries.sumOf { it.targetUnits }
            AxisScore(axis, completed, target, if (target == 0) 0.0 else completed.toDouble() / target)
        }
        val normalized = weights.normalized()
        val axisWeights = mapOf(
            PlanAxis.PRAYER to normalized.prayer,
            PlanAxis.ADHKAR to normalized.adhkar,
            PlanAxis.QURAN to normalized.quran
        )
        val activeWeight = axisTotals.filter { it.targetUnits > 0 }.sumOf { axisWeights.getValue(it.axis) }
        val score = if (activeWeight == 0.0) 0.0 else
            axisTotals.filter { it.targetUnits > 0 }
                .sumOf { it.score * axisWeights.getValue(it.axis) } / activeWeight
        return AchievementPeriodSummary(
            period, start, end, asOfDate, included.size, included.count { it.isClosed },
            included.sumOf { it.recordedItemCount }, included.sumOf { it.totalItemCount },
            axisTotals, score.coerceIn(0.0, 1.0)
        )
    }
}
