package ai.bfb.azkar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class DailyPlanStoreTest {
    @Test fun quranPageProgressSurvivesStoreReloadAndCountsDistinctInRangePages() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plans_v1", Context.MODE_PRIVATE)
        val date = LocalDate.now().plusDays(3650)
        val taskId = "quran-${UUID.randomUUID()}"
        val originalPlan = prefs.getString(date.toString(), null)
        val originalProgress = prefs.getString("quran_progress_$date", null)
        val store = DailyPlanStore(context)
        try {
            store.save(date, listOf(
                DailyPlanTask(
                    id = taskId,
                    kind = DailyTaskKind.QURAN_PAGES,
                    title = "ورد اختبار",
                    detail = "100 إلى 102",
                    target = 3,
                    completed = false
                )
            ))
            store.recordQuranPage(date, taskId, 100, 100, 102)
            store.recordQuranPage(date, taskId, 100, 100, 102)
            store.recordQuranPage(date, taskId, 101, 100, 102)
            store.recordQuranPage(date, taskId, 103, 100, 102)

            val restored = DailyPlanStore(context).loadQuranProgress(date)[taskId]
            assertNotNull(restored)
            assertEquals(setOf(100, 101), restored!!.visitedInRange)
            assertEquals(2f / 3f, restored.fraction, 0.001f)
            assertEquals(false, restored.isComplete)
        } finally {
            val editor = prefs.edit()
            if (originalPlan == null) editor.remove(date.toString()) else editor.putString(date.toString(), originalPlan)
            if (originalProgress == null) editor.remove("quran_progress_$date") else editor.putString("quran_progress_$date", originalProgress)
            editor.commit()
        }
    }
    
    @Test fun corruptDailyPlanIsReportedAndSaveNeverOverwritesOriginalPayload() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plans_v1", Context.MODE_PRIVATE)
        val date = LocalDate.now().plusDays(3652)
        val key = date.toString()
        val original = prefs.getString(key, null)
        val corrupt = """[{"id":"task-1","kind":"NOT_A_TASK_KIND","title":"خطة محفوظة"}]"""
        try {
            prefs.edit().putString(key, corrupt).commit()
            val store = DailyPlanStore(context)

            var readFailed = false
            try {
                store.load(date)
            } catch (_: IllegalStateException) {
                readFailed = true
            }
            assertEquals(true, readFailed)

            var writeFailed = false
            try {
                store.save(date, listOf(
                    DailyPlanTask(
                        id = "replacement",
                        kind = DailyTaskKind.MORNING,
                        title = "خطة بديلة",
                        detail = "",
                        target = 1,
                        completed = false
                    )
                ))
            } catch (_: IllegalStateException) {
                writeFailed = true
            }
            assertEquals(true, writeFailed)
            assertEquals(corrupt, prefs.getString(key, null))
        } finally {
            val editor = prefs.edit()
            if (original == null) editor.remove(key) else editor.putString(key, original)
            editor.commit()
        }
    }

    @Test fun corruptDailyPlanCanOnlyBeResetAfterMatchingBackup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plans_v1", Context.MODE_PRIVATE)
        val date = LocalDate.now().plusDays(3653)
        val key = date.toString()
        val original = prefs.getString(key, null)
        val corrupt = """[{"id":"bad","kind":"UNKNOWN","title":"خطة"}]"""
        try {
            prefs.edit().putString(key, corrupt).commit()
            val store = DailyPlanStore(context)
            assertEquals(corrupt, store.rawPlan(date))

            var staleBackupRejected = false
            try {
                store.resetCorruptPlanAfterBackup(date, corrupt + "changed")
            } catch (_: IllegalStateException) {
                staleBackupRejected = true
            }
            assertEquals(true, staleBackupRejected)
            assertEquals(corrupt, prefs.getString(key, null))

            store.resetCorruptPlanAfterBackup(date, corrupt)
            assertEquals("[]", prefs.getString(key, null))
            assertEquals(emptyList<DailyPlanTask>(), store.load(date))
        } finally {
            val editor = prefs.edit()
            if (original == null) editor.remove(key) else editor.putString(key, original)
            editor.commit()
        }
    }

    @Test fun corruptQuranProgressIsReportedAndNeverOverwritten() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plans_v1", Context.MODE_PRIVATE)
        val date = LocalDate.now().plusDays(3651)
        val key = "quran_progress_$date"
        val original = prefs.getString(key, null)
        val corrupt = """{"bad-task":{"first":"not-a-page","last":102,"visited":[100]}}"""
        try {
            prefs.edit().putString(key, corrupt).commit()
            val store = DailyPlanStore(context)
            var readFailed = false
            try {
                store.loadQuranProgress(date)
            } catch (_: IllegalStateException) {
                readFailed = true
            }
            assertEquals(true, readFailed)

            var writeFailed = false
            try {
                store.recordQuranPage(date, "new-task", 100, 100, 102)
            } catch (_: IllegalStateException) {
                writeFailed = true
            }
            assertEquals(true, writeFailed)
            assertEquals(corrupt, prefs.getString(key, null))
        } finally {
            val editor = prefs.edit()
            if (original == null) editor.remove(key) else editor.putString(key, original)
            editor.commit()
        }
    }
}
