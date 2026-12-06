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
}
