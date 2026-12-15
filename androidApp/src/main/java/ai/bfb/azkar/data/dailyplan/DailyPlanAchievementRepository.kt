package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.AccountabilitySummary
import ai.bfb.azkar.domain.dailyplan.AchievementAggregationEngine
import ai.bfb.azkar.domain.dailyplan.AchievementPeriod
import ai.bfb.azkar.domain.dailyplan.AchievementPeriodSummary
import ai.bfb.azkar.domain.dailyplan.AxisScore
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanWeights
import java.time.LocalDate

/**
 * Reads historical achievements exclusively from immutable closure snapshots.
 * The caller may supply today's live summary; past open dates are never reconstructed.
 */
class DailyPlanAchievementRepository(
    private val closureStore: DailyPlanClosureStore
) {
    fun aggregate(
        period: AchievementPeriod,
        asOfDate: LocalDate,
        currentDay: AccountabilitySummary? = null,
        weights: PlanWeights = PlanWeights()
    ): AchievementPeriodSummary {
        require(currentDay == null || currentDay.date == asOfDate) {
            "Live achievement summary must belong to the requested current date"
        }
        require(currentDay == null || !currentDay.isClosed) {
            "Current live summary must not replace an immutable closed snapshot"
        }
        val (start, end) = AchievementAggregationEngine.range(period, asOfDate)
        val archived = closureStore.loadRange(start, asOfDate).map(::toSummary)
        val current = if (closureStore.load(asOfDate) == null) listOfNotNull(currentDay) else emptyList()
        return AchievementAggregationEngine.aggregate(
            period = period,
            asOfDate = asOfDate,
            summaries = archived + current,
            weights = weights
        )
    }

    private fun toSummary(snapshot: DailyPlanClosureSnapshot): AccountabilitySummary {
        val scores = PlanAxis.entries.map { axis ->
            snapshot.axisScores.singleOrNull { it.axis == axis }?.let {
                AxisScore(axis, it.completedUnits, it.targetUnits, it.score)
            } ?: AxisScore(axis, 0, 0, 0.0)
        }
        return AccountabilitySummary(
            date = snapshot.date,
            axes = scores,
            overallScore = snapshot.overallScore,
            recordedItemCount = snapshot.recordedItemCount,
            totalItemCount = snapshot.totalItemCount,
            isClosed = true
        )
    }
}
