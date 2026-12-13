package ai.bfb.azkar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.domain.dailyplan.PlanDayKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class DailyPlanStoreTest {
    @Test fun eidDateOverridesPersistAcrossReloadAndCanBeRemoved() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_special_dates_v1", Context.MODE_PRIVATE)
        val original = prefs.getString("eid_dates_v1", null)
        val fitrDate = LocalDate.now().plusDays(3700)
        val adhaDate = fitrDate.plusDays(70)
        try {
            val store = DailyPlanSpecialDateStore(context)
            store.set(fitrDate, PlanDayKind.EID_FITR)
            store.set(adhaDate, PlanDayKind.EID_ADHA)

            assertEquals(
                mapOf(fitrDate to PlanDayKind.EID_FITR, adhaDate to PlanDayKind.EID_ADHA),
                DailyPlanSpecialDateStore(context).load()
            )

            store.remove(fitrDate)
            assertEquals(mapOf(adhaDate to PlanDayKind.EID_ADHA), DailyPlanSpecialDateStore(context).load())
        } finally {
            val editor = prefs.edit()
            if (original == null) editor.remove("eid_dates_v1") else editor.putString("eid_dates_v1", original)
            editor.commit()
        }
    }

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


    @Test fun everyPersistenceWriteRejectsAnAlreadyClosedDay() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plans_v1", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val date = LocalDate.now().plusDays(3654)
        val archiveKey = "closed_$date"
        val originalPlan = prefs.getString(date.toString(), null)
        val originalQuran = prefs.getString("quran_progress_$date", null)
        val originalArchive = closurePrefs.getString(archiveKey, null)
        val store = DailyPlanStore(context)
        val task = DailyPlanTask(
            id = "closed-task-${UUID.randomUUID()}",
            kind = DailyTaskKind.FREE_DHIKR,
            title = "ذكر محفوظ",
            detail = "",
            target = 3,
            completed = false,
            dhikrId = "closed-dhikr"
        )
        try {
            store.save(date, listOf(task))
            val frozenPlan = requireNotNull(store.rawPlan(date))
            DailyPlanClosureStore(context).close(
                ai.bfb.azkar.data.dailyplan.DailyPlanClosureSnapshot(
                    date = date,
                    timezoneId = "UTC",
                    closedAtEpochMillis = 1L,
                    planJson = frozenPlan,
                    axisScores = emptyList(),
                    overallScore = 0.0,
                    recordedItemCount = 0,
                    totalItemCount = 0
                )
            )

            val attempts = listOf<() -> Unit>(
                { store.save(date, emptyList()) },
                { store.recordQuranPage(date, task.id, 100, 100, 102) },
                { store.setDhikrCompleted(date, "closed-dhikr", true) },
                { store.setDhikrCompletions(date, mapOf("closed-dhikr" to true)) },
                { store.resetCorruptPlanAfterBackup(date, frozenPlan) }
            )
            attempts.forEach { attempt ->
                var rejected = false
                try {
                    attempt()
                } catch (_: IllegalStateException) {
                    rejected = true
                }
                assertEquals(true, rejected)
            }

            assertEquals(frozenPlan, store.rawPlan(date))
            assertEquals(originalQuran, prefs.getString("quran_progress_$date", null))
        } finally {
            val editor = prefs.edit()
            if (originalPlan == null) editor.remove(date.toString()) else editor.putString(date.toString(), originalPlan)
            if (originalQuran == null) editor.remove("quran_progress_$date") else editor.putString("quran_progress_$date", originalQuran)
            editor.commit()
            val archiveEditor = closurePrefs.edit()
            if (originalArchive == null) archiveEditor.remove(archiveKey) else archiveEditor.putString(archiveKey, originalArchive)
            archiveEditor.commit()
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
