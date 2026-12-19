package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.DailyPlanClosureCoordinator
import ai.bfb.azkar.DailyPlanTask
import ai.bfb.azkar.QuranTaskPageProgress
import ai.bfb.azkar.domain.dailyplan.AccountabilitySummary
import ai.bfb.azkar.domain.dailyplan.AchievementAggregationEngine
import ai.bfb.azkar.domain.dailyplan.AchievementPeriod
import ai.bfb.azkar.domain.dailyplan.AchievementPeriodSummary
import ai.bfb.azkar.domain.dailyplan.AxisScore
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanDayKind
import ai.bfb.azkar.domain.dailyplan.PlanWeights
import ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay
import java.time.LocalDate

/**
 * Reads historical achievements exclusively from immutable closure snapshots.
 * Current-day achievements are projected from the real daily-plan stores by
 * aggregateCurrent(); no caller-created summary is needed by production callers.
 */
class DailyPlanAchievementRepository(
    private val closureStore: DailyPlanClosureStore
) {
    internal fun aggregateCurrent(
        period: AchievementPeriod,
        asOfDate: LocalDate,
        today: LocalDate,
        tasks: List<DailyPlanTask>,
        rawPlanJson: String?,
        counterProgress: Map<String, Int>,
        counterTargets: Map<String, Int>,
        quranProgress: Map<String, QuranTaskPageProgress>,
        prayerDay: PrayerAccountabilityDay?,
        dailyDhikrProgressStore: DailyPlanDhikrProgressStore,
        weights: PlanWeights = PlanWeights(),
        eidDates: Map<LocalDate, PlanDayKind> = emptyMap(),
        timezoneId: String = "UTC"
    ): AchievementPeriodSummary {
        require(asOfDate == today) {
            "Live achievement aggregation is only valid for the current operational date"
        }
        val currentDay = if (closureStore.load(asOfDate) == null) {
            val ledger = dailyDhikrProgressStore.load(asOfDate)
            val projection = DailyPlanClosureCoordinator.createSnapshot(
                date = asOfDate,
                today = today,
                tasks = tasks,
                rawPlanJson = rawPlanJson,
                counterProgress = counterProgress,
                counterTargets = counterTargets,
                quranProgress = quranProgress,
                prayerDay = prayerDay,
                weights = weights,
                eidDates = eidDates,
                timezoneId = timezoneId,
                dailyDhikrProgress = ledger.counts,
                dailyDhikrProgressAvailable = true
            )
            toSummary(projection, isClosed = false)
        } else {
            null
        }
        return aggregate(period, asOfDate, currentDay, weights)
    }

    /**
     * Lower-level seam retained for deterministic domain/integration tests.
     * Historical days are always loaded from immutable snapshots.
     */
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
        val archived = closureStore.loadRange(
            AchievementAggregationEngine.range(period, asOfDate).first,
            asOfDate
        ).map(::toSummary)
        val current = if (closureStore.load(asOfDate) == null) listOfNotNull(currentDay) else emptyList()
        return AchievementAggregationEngine.aggregate(
            period = period,
            asOfDate = asOfDate,
            summaries = archived + current,
            weights = weights
        )
    }

    private fun toSummary(
        snapshot: DailyPlanClosureSnapshot,
        isClosed: Boolean = true
    ): AccountabilitySummary {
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
            isClosed = isClosed
        )
    }
}
