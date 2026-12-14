package ai.bfb.azkar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.data.dailyplan.DailyPlanDateProgressStore
import ai.bfb.azkar.domain.dailyplan.LegacyDailyPlanTaskProgress
import ai.bfb.azkar.domain.dailyplan.LegacyQuranPageProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanDateProgressStoreTest {
    @Test fun quranPageProgressRoundTripsPerDateWithoutCrossDateMutation() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_date_progress_v1", Context.MODE_PRIVATE)
        val dateA = LocalDate.of(2098, 4, 11)
        val dateB = dateA.plusDays(1)
        val oldA = prefs.getString(dateA.toString(), null)
        val oldB = prefs.getString(dateB.toString(), null)
        try {
            val store = DailyPlanDateProgressStore(context)
            val progress = listOf(LegacyQuranPageProgress("quran-task", 10, 14, setOf(10, 12, 14)))
            store.saveQuranPageProgress(dateA, progress)
            assertEquals(progress, DailyPlanDateProgressStore(context).loadQuranPageProgress(dateA))
            assertTrue(store.loadQuranPageProgress(dateB).isEmpty())
        } finally {
            restore(prefs, dateA.toString(), oldA)
            restore(prefs, dateB.toString(), oldB)
        }
    }

    @Test fun corruptProgressIsNotSilentlyReplaced() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_date_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2098, 5, 17)
        val original = prefs.getString(date.toString(), null)
        val corrupt = """{"schemaVersion":999,"quranPageProgress":[]}"""
        try {
            prefs.edit().putString(date.toString(), corrupt).commit()
            val store = DailyPlanDateProgressStore(context)
            var failed = false
            try { store.loadQuranPageProgress(date) } catch (_: IllegalStateException) { failed = true }
            assertTrue(failed)
            assertEquals(corrupt, store.rawDate(date))
        } finally {
            restore(prefs, date.toString(), original)
        }
    }

    private fun restore(prefs: android.content.SharedPreferences, key: String, value: String?) {
        val editor = prefs.edit()
        if (value == null) editor.remove(key) else editor.putString(key, value)
        editor.commit()
    }

    @Test fun migrationProgressIsIsolatedRetrySafeAndRemovable() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_date_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2097, 9, 20)
        val migrationId = "b".repeat(64)
        val key = "migration_stage_progress_${migrationId}_${date}"
        val original = prefs.getString(key, null)
        val liveOriginal = prefs.getString(date.toString(), null)
        val quran = listOf(LegacyQuranPageProgress("q1", 4, 8, setOf(4, 6)))
        val tasks = mapOf("task-1" to LegacyDailyPlanTaskProgress(true, setOf("d1")))
        try {
            val store = DailyPlanDateProgressStore(context)
            store.stageMigrationProgress(migrationId, date, quran, tasks)
            store.stageMigrationProgress(migrationId, date, quran, tasks)
            val staged = DailyPlanDateProgressStore(context).loadStagedMigrationProgressSnapshot(migrationId, date)
            assertEquals(quran, staged?.quranPageProgress)
            assertEquals(tasks, staged?.taskProgress)
            assertEquals(tasks, DailyPlanDateProgressStore(context).loadStagedMigrationProgress(migrationId, date))
            assertEquals(liveOriginal, store.rawDate(date))
            assertTrue(store.loadQuranPageProgress(date).isEmpty())
            assertTrue(store.loadTaskProgress(date).isEmpty())
            var changedPayloadRejected = false
            try {
                store.stageMigrationProgress(migrationId, date, quran, tasks + ("task-2" to LegacyDailyPlanTaskProgress()))
            } catch (_: IllegalStateException) {
                changedPayloadRejected = true
            }
            assertTrue(changedPayloadRejected)
            store.removeStagedMigrationProgress(migrationId, date)
            assertEquals(null, store.loadStagedMigrationProgress(migrationId, date))
        } finally {
            val editor = prefs.edit()
            if (original == null) editor.remove(key) else editor.putString(key, original)
            editor.commit()
        }
    }
}
