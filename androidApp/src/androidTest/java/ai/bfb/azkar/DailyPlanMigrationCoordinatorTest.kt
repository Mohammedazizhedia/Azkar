package ai.bfb.azkar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.data.dailyplan.DailyPlanDateProgressStore
import ai.bfb.azkar.data.dailyplan.DailyPlanMigrationCoordinator
import ai.bfb.azkar.data.dailyplan.DailyPlanMigrationDryRun
import ai.bfb.azkar.data.dailyplan.DailyPlanMigrationJournalStore
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleStore
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanMigrationCoordinatorTest {
    @Test fun migrationStagesBothLedgersVerifiesReadbackAndLeavesLiveAndV1DataUntouched() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.of(2099, 2, 3)
        val legacy = context.getSharedPreferences("test_daily_plan_coordinator_legacy", Context.MODE_PRIVATE)
        val prayer = context.getSharedPreferences("test_daily_plan_coordinator_prayer", Context.MODE_PRIVATE)
        val closures = context.getSharedPreferences("test_daily_plan_coordinator_closures", Context.MODE_PRIVATE)
        val rules = context.getSharedPreferences("test_daily_plan_coordinator_rules", Context.MODE_PRIVATE)
        val progress = context.getSharedPreferences("test_daily_plan_coordinator_progress", Context.MODE_PRIVATE)
        val journal = context.getSharedPreferences("test_daily_plan_coordinator_journal", Context.MODE_PRIVATE)
        val oldPlan = legacy.getString(date.toString(), null)
        val oldQuran = legacy.getString("quran_progress_$date", null)
        val plan = """[{"id":"morning","kind":"MORNING","title":"أذكار الصباح","target":2,"completed":true,"dhikrIds":["a","b"],"completedDhikrIds":["a"]}]"""
        val quran = """{"quran-1":{"first":10,"last":12,"visited":[10,12]}}"""
        try {
            legacy.edit().putString(date.toString(), plan).putString("quran_progress_$date", quran).commit()
            val ruleStore = DailyPlanRuleStore(context, rules)
            val progressStore = DailyPlanDateProgressStore(context, progress, DailyPlanClosureStore(context))
            val journalStore = DailyPlanMigrationJournalStore(context, journal)
            val dryRun = DailyPlanMigrationDryRun(
                context, legacy, DailyPlanClosureStore(context, closures), prayer, closures
            )
            val coordinator = DailyPlanMigrationCoordinator(
                context, dryRun, ruleStore, progressStore, journalStore
            )
            val result = coordinator.stageAndVerifyAll()
            assertEquals(listOf(date), result.verifiedDates)
            assertTrue(result.alreadyCommittedDates.isEmpty())
            assertEquals(plan, legacy.getString(date.toString(), null))
            assertEquals(quran, legacy.getString("quran_progress_$date", null))
            assertNull(ruleStore.rawBundle())
            assertNull(progressStore.rawDate(date))

            val entry = org.json.JSONObject(journal.all.values.single() as String)
            val migrationId = entry.getString("migrationId")
            val stagedRule = ruleStore.loadStagedMigrationOverride(migrationId, date)
            assertEquals(1, stagedRule?.additions?.size)
            val stagedProgress = progressStore.loadStagedMigrationProgressSnapshot(migrationId, date)
            assertEquals(1, stagedProgress?.quranPageProgress?.size)
            assertEquals(true, stagedProgress?.taskProgress?.get("morning")?.taskCompleted)
            assertEquals(setOf("a"), stagedProgress?.taskProgress?.get("morning")?.completedDhikrIds)

            val retry = coordinator.stageAndVerifyAll()
            assertEquals(listOf(date), retry.verifiedDates)
            assertTrue(journal.all.values.any {
                org.json.JSONObject(it as String).getString("state") == "VERIFIED"
            })
        } finally {
            restore(legacy, date.toString(), oldPlan)
            restore(legacy, "quran_progress_$date", oldQuran)
            listOf(rules, progress, journal).forEach { it.edit().clear().commit() }
        }
    }

    private fun restore(prefs: android.content.SharedPreferences, key: String, value: String?) {
        val editor = prefs.edit()
        if (value == null) editor.remove(key) else editor.putString(key, value)
        editor.commit()
    }
}
