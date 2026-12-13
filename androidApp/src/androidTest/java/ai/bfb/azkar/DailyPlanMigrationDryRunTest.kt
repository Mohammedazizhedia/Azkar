package ai.bfb.azkar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.data.dailyplan.DailyPlanMigrationDryRun
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanMigrationDryRunTest {
    @Test fun dryRunMapsLegacyTasksAndQuranProgressWithoutChangingSourcePreferences() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_daily_plan_migration_source", Context.MODE_PRIVATE)
        val date = LocalDate.of(2098, 8, 9)
        val plan = """[{"id":"morning","kind":"MORNING","title":"أذكار الصباح","detail":"","target":2,"completed":false,"dhikrIds":["a","b"],"completedDhikrIds":["a"],"scheduledTime":"06:00","reminderMinutes":5}]"""
        val quran = """{"quran-1":{"first":10,"last":12,"visited":[10,12]}}"""
        val oldPlan = prefs.getString(date.toString(), null)
        val oldQuran = prefs.getString("quran_progress_$date", null)
        try {
            prefs.edit().putString(date.toString(), plan).putString("quran_progress_$date", quran).commit()
            val dryRun = DailyPlanMigrationDryRun(
                context, prefs, DailyPlanClosureStore(context,
                    context.getSharedPreferences("test_daily_plan_migration_closures", Context.MODE_PRIVATE))
            )
            val first = dryRun.run()
            val diagnostic = first.dates.single()
            assertEquals(1, first.totalLegacyTasks)
            assertEquals(1, first.totalMappedTasks)
            assertEquals(1, diagnostic.quranProgressCount)
            assertTrue(diagnostic.isLosslesslyMappable)
            assertFalse(diagnostic.isClosed)
            assertEquals(diagnostic.sourceSha256, dryRun.run().dates.single().sourceSha256)
            assertEquals(plan, prefs.getString(date.toString(), null))
            assertEquals(quran, prefs.getString("quran_progress_$date", null))
        } finally {
            restore(prefs, date.toString(), oldPlan)
            restore(prefs, "quran_progress_$date", oldQuran)
        }
    }

    @Test fun unknownTaskKindIsReportedAndDoesNotBecomeMappable() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_daily_plan_migration_unknown", Context.MODE_PRIVATE)
        val date = LocalDate.of(2098, 8, 10)
        val plan = """[{"id":"unknown","kind":"UNKNOWN_KIND","title":"مهمة","target":1}]"""
        val old = prefs.getString(date.toString(), null)
        try {
            prefs.edit().putString(date.toString(), plan).commit()
            val report = DailyPlanMigrationDryRun(context, prefs).run()
            val diagnostic = report.dates.single()
            assertEquals(1, diagnostic.legacyTaskCount)
            assertEquals(0, diagnostic.mappedTaskCount)
            assertFalse(diagnostic.isLosslesslyMappable)
            assertTrue(diagnostic.errors.isNotEmpty())
            assertEquals(plan, prefs.getString(date.toString(), null))
        } finally {
            restore(prefs, date.toString(), old)
        }
    }

    private fun restore(prefs: android.content.SharedPreferences, key: String, value: String?) {
        val editor = prefs.edit()
        if (value == null) editor.remove(key) else editor.putString(key, value)
        editor.commit()
    }
}
