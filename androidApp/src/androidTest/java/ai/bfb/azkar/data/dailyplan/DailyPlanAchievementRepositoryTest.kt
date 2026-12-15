package ai.bfb.azkar.data.dailyplan

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.DailyPlanTask
import ai.bfb.azkar.DailyTaskKind
import ai.bfb.azkar.DailyPlanTask
import ai.bfb.azkar.DailyTaskKind
import ai.bfb.azkar.domain.dailyplan.AccountabilitySummary
import ai.bfb.azkar.domain.dailyplan.AchievementPeriod
import ai.bfb.azkar.domain.dailyplan.AxisScore
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanAchievementRepositoryTest {
    private val today = LocalDate.of(2026, 12, 15)
    private fun snapshot(date: LocalDate, done: Int, target: Int) = DailyPlanClosureSnapshot(
        date, "Africa/Cairo", 1_797_000_000_000L + date.toEpochDay(), "[]",
        listOf(ClosedPlanAxisScore(PlanAxis.ADHKAR, done, target, done.toDouble() / target)),
        done.toDouble() / target, if (done > 0) 1 else 0, 1
    )
    private fun live(date: LocalDate, done: Int, target: Int) = AccountabilitySummary(
        date, listOf(AxisScore(PlanAxis.PRAYER, 0, 0, 0.0),
            AxisScore(PlanAxis.ADHKAR, done, target, done.toDouble() / target),
            AxisScore(PlanAxis.QURAN, 0, 0, 0.0)),
        done.toDouble() / target, if (done > 0) 1 else 0, 1, false
    )

    @Test fun archivedDaysCombineWithCurrentLiveDay() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_achievement_repository", Context.MODE_PRIVATE)
        try {
            prefs.edit().clear().commit()
            val store = DailyPlanClosureStore(context, prefs)
            store.close(snapshot(today.minusDays(1), 3, 4))
            val result = DailyPlanAchievementRepository(store).aggregate(
                AchievementPeriod.WEEK, today, live(today, 1, 2))
            val adhkar = result.axes.single { it.axis == PlanAxis.ADHKAR }
            assertEquals(2, result.includedDays)
            assertEquals(1, result.closedDays)
            assertEquals(4, adhkar.completedUnits)
            assertEquals(6, adhkar.targetUnits)
        } finally { prefs.edit().clear().commit() }
    }

    @Test fun immutableClosureTakesPrecedenceOverLiveSummary() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_achievement_repository_precedence", Context.MODE_PRIVATE)
        try {
            prefs.edit().clear().commit()
            val store = DailyPlanClosureStore(context, prefs)
            store.close(snapshot(today, 2, 5))
            val result = DailyPlanAchievementRepository(store).aggregate(
                AchievementPeriod.DAY, today, live(today, 5, 5))
            val adhkar = result.axes.single { it.axis == PlanAxis.ADHKAR }
            assertEquals(1, result.includedDays)
            assertEquals(2, adhkar.completedUnits)
            assertEquals(5, adhkar.targetUnits)
        } finally { prefs.edit().clear().commit() }
    }

    @Test fun liveSummaryForDifferentDateIsRejected() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = DailyPlanClosureStore(context,
            context.getSharedPreferences("test_achievement_repository_date", Context.MODE_PRIVATE))
        check(runCatching {
            DailyPlanAchievementRepository(store).aggregate(
                AchievementPeriod.DAY, today, live(today.minusDays(1), 1, 2))
        }.isFailure)
    }

    @Test fun aggregateCurrentReadsTheDateScopedDhikrLedger() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val closurePrefs = context.getSharedPreferences("test_achievement_current_closure", Context.MODE_PRIVATE)
        val ledgerPrefs = context.getSharedPreferences("test_achievement_current_ledger", Context.MODE_PRIVATE)
        try {
            closurePrefs.edit().clear().commit()
            ledgerPrefs.edit().clear().commit()
            val closureStore = DailyPlanClosureStore(context, closurePrefs)
            val ledger = DailyPlanDhikrProgressStore(context, ledgerPrefs, closureStore)
            ledger.apply(today, "dhikr-current", "event-1", DailyPlanDhikrProgressStore.Action.INCREMENT)
            ledger.apply(today, "dhikr-current", "event-2", DailyPlanDhikrProgressStore.Action.INCREMENT)
            val task = DailyPlanTask(
                id = "task-current",
                kind = DailyTaskKind.FREE_DHIKR,
                title = "ذكر اليوم",
                detail = "",
                target = 3,
                completed = false,
                dhikrId = "dhikr-current"
            )

            val result = DailyPlanAchievementRepository(closureStore).aggregateCurrent(
                period = AchievementPeriod.DAY,
                asOfDate = today,
                today = today,
                tasks = listOf(task),
                rawPlanJson = "[]",
                counterProgress = emptyMap(),
                counterTargets = mapOf("dhikr-current" to 3),
                quranProgress = emptyMap(),
                prayerDay = null,
                dailyDhikrProgressStore = ledger,
                timezoneId = "Africa/Cairo"
            )

            val adhkar = result.axes.single { it.axis == PlanAxis.ADHKAR }
            assertEquals(1, result.includedDays)
            assertEquals(0, result.closedDays)
            assertEquals(2, adhkar.completedUnits)
            assertEquals(3, adhkar.targetUnits)
        } finally {
            closurePrefs.edit().clear().commit()
            ledgerPrefs.edit().clear().commit()
        }
    }

    @Test fun aggregateCurrentRejectsNonCurrentOperationalDate() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val closurePrefs = context.getSharedPreferences("test_achievement_current_date_guard", Context.MODE_PRIVATE)
        val ledgerPrefs = context.getSharedPreferences("test_achievement_current_date_ledger", Context.MODE_PRIVATE)
        try {
            val closureStore = DailyPlanClosureStore(context, closurePrefs)
            val ledger = DailyPlanDhikrProgressStore(context, ledgerPrefs, closureStore)
            check(runCatching {
                DailyPlanAchievementRepository(closureStore).aggregateCurrent(
                    period = AchievementPeriod.DAY,
                    asOfDate = today.minusDays(1),
                    today = today,
                    tasks = emptyList(),
                    rawPlanJson = "[]",
                    counterProgress = emptyMap(),
                    counterTargets = emptyMap(),
                    quranProgress = emptyMap(),
                    prayerDay = null,
                    dailyDhikrProgressStore = ledger
                )
            }.isFailure)
        } finally {
            closurePrefs.edit().clear().commit()
            ledgerPrefs.edit().clear().commit()
        }
    }

}
