package ai.bfb.azkar.data.dailyplan

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.dailyplan.*
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

@RunWith(AndroidJUnit4::class)
class DailyPlanV2AchievementRepositoryTest {
    @Test fun malformedV2AxisArchiveFailsClosedInsteadOfInventingMissingAxes() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.of(2099, 9, 1)
        val closurePrefs = context.getSharedPreferences("test_v2_achievement_bad_axis_closure", Context.MODE_PRIVATE)
        try {
            closurePrefs.edit().clear().commit()
            val closureStore = DailyPlanClosureStore(context, closurePrefs)
            val archiveStore = DailyPlanV2ClosureArchiveStore(context, closureStore)
            val malformed = DailyPlanV2ClosureSnapshot(
                date = date,
                timezoneId = "UTC",
                closedAtEpochMillis = 4_100_000_000_000L,
                projectionJson = "[]",
                progressJson = "{}",
                prayerAccountabilityJson = "{}",
                axisScoresJson = """[{"axis":"ADHKAR","completedUnits":1,"targetUnits":2,"score":0.5}]""",
                overallScore = 0.5,
                recordedItemCount = 1,
                totalItemCount = 1,
                scoringAlgorithmVersion = 1
            )
            archiveStore.close(malformed)
            val coordinator = DailyPlanV2ClosureCoordinator(
                context,
                closureStore = closureStore,
                archiveStore = archiveStore
            )
            val repository = DailyPlanV2AchievementRepository(closureStore, coordinator, archiveStore)
            check(runCatching {
                repository.aggregate(AchievementPeriod.DAY, date, date, "UTC")
            }.isFailure)
        } finally {
            closurePrefs.edit().clear().commit()
        }
    }

    @Test fun inconsistentOverallScoreFailsClosed() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.of(2099, 9, 2)
        val closurePrefs = context.getSharedPreferences("test_v2_achievement_bad_overall_closure", Context.MODE_PRIVATE)
        try {
            closurePrefs.edit().clear().commit()
            val closureStore = DailyPlanClosureStore(context, closurePrefs)
            val archiveStore = DailyPlanV2ClosureArchiveStore(context, closureStore)
            val snapshot = DailyPlanV2ClosureSnapshot(
                date = date,
                timezoneId = "UTC",
                closedAtEpochMillis = 4_100_000_000_000L,
                projectionJson = "[]",
                progressJson = "{}",
                prayerAccountabilityJson = "{}",
                axisScoresJson = """[
                    {"axis":"PRAYER","completedUnits":0,"targetUnits":0,"score":0.0},
                    {"axis":"ADHKAR","completedUnits":1,"targetUnits":2,"score":0.5},
                    {"axis":"QURAN","completedUnits":0,"targetUnits":0,"score":0.0}
                ]""",
                overallScore = 0.25,
                recordedItemCount = 1,
                totalItemCount = 1,
                scoringAlgorithmVersion = 1
            )
            archiveStore.close(snapshot)
            val coordinator = DailyPlanV2ClosureCoordinator(
                context,
                closureStore = closureStore,
                archiveStore = archiveStore
            )
            val repository = DailyPlanV2AchievementRepository(closureStore, coordinator, archiveStore)
            check(runCatching {
                repository.aggregate(AchievementPeriod.DAY, date, date, "UTC")
            }.isFailure)
        } finally {
            closurePrefs.edit().clear().commit()
        }
    }

    @Test fun historicalOpenDayIsNotReconstructedFromCurrentRules() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val asOfDate = LocalDate.of(2099, 10, 6)
        val operationalToday = asOfDate.plusDays(3)
        val closurePrefs = context.getSharedPreferences("test_v2_achievement_historical_open", Context.MODE_PRIVATE)
        val rulesPrefs = context.getSharedPreferences("test_v2_achievement_historical_rules", Context.MODE_PRIVATE)
        val datePrefs = context.getSharedPreferences("test_v2_achievement_historical_date", Context.MODE_PRIVATE)
        val dhikrPrefs = context.getSharedPreferences("test_v2_achievement_historical_dhikr", Context.MODE_PRIVATE)
        val prayerPrefs = context.getSharedPreferences("test_v2_achievement_historical_prayer", Context.MODE_PRIVATE)
        val allPrefs = listOf(closurePrefs, rulesPrefs, datePrefs, dhikrPrefs, prayerPrefs)
        allPrefs.forEach { it.edit().clear().commit() }
        try {
            val closureStore = DailyPlanClosureStore(context, closurePrefs)
            val ruleStore = DailyPlanRuleStore(context, rulesPrefs)
            val dateProgress = DailyPlanDateProgressStore(context, datePrefs, closureStore)
            val dhikrProgress = DailyPlanDhikrProgressStore(context, dhikrPrefs, closureStore)
            val prayerProgress = DailyPlanV2PrayerProgressStore(context, prayerPrefs, closureStore)
            val archiveStore = DailyPlanV2ClosureArchiveStore(context, closureStore)
            ruleStore.save(
                DailyPlanRuleBundle(
                    routines = listOf(
                        RoutineTemplateRule(
                            id = "historical-open-rule",
                            revision = 1,
                            placement = PlanPlacement.UNSPECIFIED,
                            items = listOf(PlanItem(
                                id = "historical-open-item",
                                axis = PlanAxis.ADHKAR,
                                title = "ذكر تاريخي غير مغلق",
                                target = 2
                            )),
                            activeFrom = asOfDate
                        )
                    )
                )
            )
            val coordinator = DailyPlanV2ClosureCoordinator(
                context, ruleStore, closureStore, dateProgress, dhikrProgress, prayerProgress, archiveStore
            )
            val repository = DailyPlanV2AchievementRepository(closureStore, coordinator, archiveStore)
            val result = repository.aggregate(AchievementPeriod.DAY, asOfDate, operationalToday, "UTC")
            assertEquals(0, result.includedDays)
            assertEquals(0, result.closedDays)
            assertEquals(0, result.axes.single { it.axis == PlanAxis.ADHKAR }.targetUnits)
        } finally {
            allPrefs.forEach { it.edit().clear().commit() }
        }
    }

    @Test fun weeklyAchievementUsesOnlyV2ArchivesAndTheOpenAsOfProjection() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val asOfDate = LocalDate.of(2099, 8, 21)
        val monday = asOfDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val v1OnlyDate = monday
        val archivedV2Date = monday.plusDays(1)

        val closurePrefs = context.getSharedPreferences("test_v2_achievement_closure", Context.MODE_PRIVATE)
        val rulesPrefs = context.getSharedPreferences("test_v2_achievement_rules", Context.MODE_PRIVATE)
        val datePrefs = context.getSharedPreferences("test_v2_achievement_date_progress", Context.MODE_PRIVATE)
        val dhikrPrefs = context.getSharedPreferences("test_v2_achievement_dhikr_progress", Context.MODE_PRIVATE)
        val prayerPrefs = context.getSharedPreferences("test_v2_achievement_prayer_progress", Context.MODE_PRIVATE)
        val allPrefs = listOf(closurePrefs, rulesPrefs, datePrefs, dhikrPrefs, prayerPrefs)
        allPrefs.forEach { it.edit().clear().commit() }

        try {
            val closureStore = DailyPlanClosureStore(context, closurePrefs)
            val ruleStore = DailyPlanRuleStore(context, rulesPrefs)
            val dateProgress = DailyPlanDateProgressStore(context, datePrefs, closureStore)
            val dhikrProgress = DailyPlanDhikrProgressStore(context, dhikrPrefs, closureStore)
            val prayerProgress = DailyPlanV2PrayerProgressStore(context, prayerPrefs, closureStore)
            val archiveStore = DailyPlanV2ClosureArchiveStore(context, closureStore)

            // A V1-only closed day must not be imported into V2 achievement totals.
            closureStore.close(
                DailyPlanClosureSnapshot(
                    date = v1OnlyDate,
                    timezoneId = "UTC",
                    closedAtEpochMillis = 4_100_000_000_000L,
                    planJson = "[]",
                    axisScores = emptyList(),
                    overallScore = 0.0,
                    recordedItemCount = 0,
                    totalItemCount = 0
                )
            )

            ruleStore.save(
                DailyPlanRuleBundle(
                    routines = listOf(
                        RoutineTemplateRule(
                            id = "v2-achievement-rule",
                            revision = 1,
                            placement = PlanPlacement.UNSPECIFIED,
                            items = listOf(PlanItem(
                                id = "v2-achievement-item",
                                axis = PlanAxis.ADHKAR,
                                title = "ذكر الاختبار",
                                target = 2
                            )),
                            activeFrom = archivedV2Date
                        )
                    )
                )
            )
            dateProgress.setTaskProgress(
                archivedV2Date,
                "v2-achievement-rule:v2-achievement-item",
                completedUnits = 1,
                targetUnits = 2
            )

            val coordinator = DailyPlanV2ClosureCoordinator(
                context,
                ruleStore,
                closureStore,
                dateProgress,
                dhikrProgress,
                prayerProgress,
                archiveStore
            )
            coordinator.close(archivedV2Date, "UTC", 4_100_000_000_100L)

            val repository = DailyPlanV2AchievementRepository(
                closureStore,
                coordinator,
                archiveStore
            )
            val weekly = repository.aggregate(AchievementPeriod.WEEK, asOfDate, asOfDate, "UTC")
            val adhkar = weekly.axes.single { it.axis == PlanAxis.ADHKAR }

            assertEquals(2, weekly.includedDays)
            assertEquals(1, weekly.closedDays)
            assertEquals(1, adhkar.completedUnits)
            assertEquals(4, adhkar.targetUnits)
            assertEquals(0.25, adhkar.score, 0.0001)

            val archivedDayTotals = repository.adhkarTotalsForDate(archivedV2Date, asOfDate, "UTC")
            assertEquals(1L, archivedDayTotals.completedUnits)
            assertEquals(2L, archivedDayTotals.targetUnits)

            val lifetimeTotals = repository.allTimeAdhkarTotals(asOfDate, "UTC")
            assertEquals(1L, lifetimeTotals.completedUnits)
            assertEquals(4L, lifetimeTotals.targetUnits)
        } finally {
            allPrefs.forEach { it.edit().clear().commit() }
        }
    }
}
