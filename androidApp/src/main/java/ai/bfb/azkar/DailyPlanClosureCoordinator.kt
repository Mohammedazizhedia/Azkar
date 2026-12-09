package ai.bfb.azkar

import ai.bfb.azkar.data.dailyplan.DailyPlanClosureSnapshot
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.data.dailyplan.ClosedPlanAxisScore
import ai.bfb.azkar.domain.dailyplan.AccountabilitySummary
import ai.bfb.azkar.domain.dailyplan.DailyPlan
import ai.bfb.azkar.domain.dailyplan.DailyPlanEngine
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanItem
import ai.bfb.azkar.domain.dailyplan.PlanWeights
import ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

/** Bridges existing DailyPlanTask and prayer/Quran progress sources into the closure archive. */
internal object DailyPlanClosureCoordinator {
    fun createSnapshot(
        date: LocalDate,
        today: LocalDate,
        tasks: List<DailyPlanTask>,
        rawPlanJson: String?,
        counterProgress: Map<String, Int>,
        counterTargets: Map<String, Int>,
        quranProgress: Map<String, QuranTaskPageProgress>,
        prayerDay: PrayerAccountabilityDay?,
        weights: PlanWeights = PlanWeights(),
        timezoneId: String = ZoneId.systemDefault().id,
        closedAtEpochMillis: Long = System.currentTimeMillis()
    ): DailyPlanClosureSnapshot {
        val items = tasks.map { task ->
            val progress = dailyPlanDateScopedTaskProgress(
                task, date, today, counterProgress, counterTargets, quranProgress, prayerDay
            )
            val target = (task.dhikrId?.let { counterTargets[it] } ?: task.target).coerceAtLeast(1)
            PlanItem(
                id = task.id,
                axis = task.kind.toPlanAxis(),
                title = task.title,
                canonicalContentId = task.dhikrId,
                target = target,
                completed = (progress.coerceIn(0f, 1f) * target).roundToInt().coerceIn(0, target),
                scheduledAt = task.scheduledTime,
                sourceTemplateId = task.source
            )
        }.toMutableList()

        // Match the dashboard's implicit-prayer behavior when no explicit prayer
        // subtasks were selected. Existing prayer records remain the source of truth.
        if (tasks.none { it.prayerName != null } && prayerDay != null) {
            prayerDailyPlanProgressValues(prayerDay).forEachIndexed { index, progress ->
                items += PlanItem(
                    id = "implicit_prayer_${date}_$index",
                    axis = PlanAxis.PRAYER,
                    title = "متابعة الصلاة",
                    target = 1,
                    completed = if (progress >= 1f) 1 else 0
                )
            }
        }

        val plan = DailyPlan(
            date = date,
            dayKind = DailyPlanEngine.dayKind(date),
            items = items,
            isCustomized = tasks.isNotEmpty(),
            templateRevision = 0
        )
        val summary: AccountabilitySummary = DailyPlanEngine.summarize(plan, weights, isClosed = true)
        return DailyPlanClosureSnapshot(
            date = date,
            timezoneId = timezoneId,
            closedAtEpochMillis = closedAtEpochMillis,
            planJson = rawPlanJson ?: "[]",
            axisScores = summary.axes.map { axis ->
                ClosedPlanAxisScore(axis.axis, axis.completedUnits, axis.targetUnits, axis.score)
            },
            overallScore = summary.overallScore,
            recordedItemCount = summary.recordedItemCount,
            totalItemCount = summary.totalItemCount
        )
    }

    fun closeDay(
        store: DailyPlanClosureStore,
        date: LocalDate,
        today: LocalDate,
        tasks: List<DailyPlanTask>,
        rawPlanJson: String?,
        counterProgress: Map<String, Int>,
        counterTargets: Map<String, Int>,
        quranProgress: Map<String, QuranTaskPageProgress>,
        prayerDay: PrayerAccountabilityDay?,
        weights: PlanWeights = PlanWeights()
    ): DailyPlanClosureSnapshot {
        // Repeated close requests return the archived record rather than recomputing
        // from counters that may have changed since the day was closed.
        store.load(date)?.let { return it }
        return store.close(
            createSnapshot(
                date, today, tasks, rawPlanJson, counterProgress, counterTargets,
                quranProgress, prayerDay, weights
            )
        )
    }

    private fun DailyTaskKind.toPlanAxis(): PlanAxis = when (this) {
        DailyTaskKind.MORNING,
        DailyTaskKind.EVENING,
        DailyTaskKind.COLLECTION,
        DailyTaskKind.FREE_DHIKR -> PlanAxis.ADHKAR

        DailyTaskKind.QURAN_SURAH,
        DailyTaskKind.QURAN_JUZ,
        DailyTaskKind.QURAN_HIZB,
        DailyTaskKind.QURAN_PAGES -> PlanAxis.QURAN

        else -> PlanAxis.PRAYER
    }
}
