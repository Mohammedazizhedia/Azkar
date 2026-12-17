package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.AccountabilitySummary
import ai.bfb.azkar.domain.dailyplan.AchievementAggregationEngine
import ai.bfb.azkar.domain.dailyplan.AchievementPeriod
import ai.bfb.azkar.domain.dailyplan.AchievementPeriodSummary
import ai.bfb.azkar.domain.dailyplan.AxisScore
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanWeights
import org.json.JSONArray
import java.time.LocalDate

/**
 * V2-only achievement read model.
 *
 * Historical dates are included only when an immutable V2 archive exists.
 * The as-of date may be represented by a live, read-only V2 preview when it
 * has not yet been closed. V1 closure snapshots are deliberately never read
 * or converted here.
 */
class DailyPlanV2AchievementRepository(
    private val closureStore: DailyPlanClosureStore,
    private val coordinator: DailyPlanV2ClosureCoordinator,
    private val archiveStore: DailyPlanV2ClosureArchiveStore
) {
    fun aggregate(
        period: AchievementPeriod,
        asOfDate: LocalDate,
        timezoneId: String,
        weights: PlanWeights = PlanWeights()
    ): AchievementPeriodSummary {
        val (startDate, _) = AchievementAggregationEngine.range(period, asOfDate)
        val summaries = mutableListOf<AccountabilitySummary>()
        var date = startDate

        while (!date.isAfter(asOfDate)) {
            val archived = archiveStore.load(date)
            when {
                archived != null -> summaries += archived.toSummary(isClosed = true)
                date == asOfDate && !closureStore.isClosed(date) ->
                    summaries += coordinator.preview(date, timezoneId).toSummary(isClosed = false)
                // Missing history is intentionally omitted. Never reconstruct a
                // historical day from today's rules or from the V1 store.
            }
            date = date.plusDays(1)
        }

        return AchievementAggregationEngine.aggregate(
            period = period,
            asOfDate = asOfDate,
            summaries = summaries,
            weights = weights
        )
    }

    private fun DailyPlanV2ClosureSnapshot.toSummary(isClosed: Boolean): AccountabilitySummary {
        val encodedScores = JSONArray(axisScoresJson)
        val parsed = buildMap {
            for (index in 0 until encodedScores.length()) {
                val row = encodedScores.getJSONObject(index)
                val axis = PlanAxis.valueOf(row.getString("axis"))
                require(put(axis, AxisScore(
                    axis = axis,
                    completedUnits = row.getInt("completedUnits"),
                    targetUnits = row.getInt("targetUnits"),
                    score = row.getDouble("score")
                )) == null) { "Duplicate V2 achievement axis: $axis" }
            }
        }
        val axes = PlanAxis.entries.map { axis ->
            parsed[axis] ?: AxisScore(axis, 0, 0, 0.0)
        }
        return AccountabilitySummary(
            date = date,
            axes = axes,
            overallScore = overallScore,
            recordedItemCount = recordedItemCount,
            totalItemCount = totalItemCount,
            isClosed = isClosed
        )
    }
}
