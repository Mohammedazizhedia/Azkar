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
        operationalToday: LocalDate,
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
                date == asOfDate && asOfDate == operationalToday && !closureStore.isClosed(date) ->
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
        require(encodedScores.length() == PlanAxis.entries.size) {
            "V2 achievement archive must contain exactly one score for each plan axis."
        }
        val parsed = buildMap {
            for (index in 0 until encodedScores.length()) {
                val row = encodedScores.getJSONObject(index)
                val axis = PlanAxis.valueOf(row.getString("axis"))
                val completed = row.getInt("completedUnits")
                val target = row.getInt("targetUnits")
                val score = row.getDouble("score")
                require(completed >= 0 && target >= completed) {
                    "Invalid V2 achievement units for axis $axis."
                }
                require(score.isFinite() && score in 0.0..1.0) {
                    "Invalid V2 achievement score for axis $axis."
                }
                val expectedScore = if (target == 0) 0.0 else completed.toDouble() / target
                require(kotlin.math.abs(score - expectedScore) <= 0.000000001) {
                    "V2 achievement score does not match its units for axis $axis."
                }
                require(put(axis, AxisScore(axis, completed, target, score)) == null) {
                    "Duplicate V2 achievement axis: $axis"
                }
            }
        }
        require(parsed.keys == PlanAxis.entries.toSet()) {
            "V2 achievement archive is missing one or more plan axes."
        }
        val axes = PlanAxis.entries.map { axis -> parsed.getValue(axis) }
        val normalized = PlanWeights().normalized()
        val axisWeights = mapOf(
            PlanAxis.PRAYER to normalized.prayer,
            PlanAxis.ADHKAR to normalized.adhkar,
            PlanAxis.QURAN to normalized.quran
        )
        val activeWeight = axes.filter { it.targetUnits > 0 }.sumOf { axisWeights.getValue(it.axis) }
        val expectedOverall = if (activeWeight == 0.0) 0.0 else
            axes.filter { it.targetUnits > 0 }
                .sumOf { it.score * axisWeights.getValue(it.axis) } / activeWeight
        require(kotlin.math.abs(overallScore - expectedOverall) <= 0.000000001) {
            "V2 achievement overall score does not match its archived axis scores."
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
