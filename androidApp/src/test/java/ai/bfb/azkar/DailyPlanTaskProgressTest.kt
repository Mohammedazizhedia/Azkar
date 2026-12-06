package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Test

class DailyPlanTaskProgressTest {
    private fun task(target: Int = 100, completed: Boolean = false, dhikrId: String? = "morning-1") = DailyPlanTask(
        id = "task-1",
        kind = if (dhikrId == null) DailyTaskKind.QURAN_PAGES else DailyTaskKind.FREE_DHIKR,
        title = "اختبار",
        detail = "",
        target = target,
        completed = completed,
        dhikrId = dhikrId
    )

    @Test fun dhikrTaskShowsPartialLiveCounterProgress() {
        assertEquals(0.5f, dailyPlanTaskProgress(task(), mapOf("morning-1" to 50)), 0.001f)
    }

    @Test fun resetCounterReturnsTaskProgressToZero() {
        assertEquals(0f, dailyPlanTaskProgress(task(completed = false), mapOf("morning-1" to 0)), 0.001f)
    }

    @Test fun currentTargetOverridesSavedTaskTarget() {
        assertEquals(0.5f, dailyPlanTaskProgress(task(target = 50), mapOf("morning-1" to 50), mapOf("morning-1" to 100)), 0.001f)
    }

    @Test fun nonDhikrTaskUsesItsCompletionState() {
        assertEquals(1f, dailyPlanTaskProgress(task(completed = true, dhikrId = null), emptyMap()), 0.001f)
        assertEquals(0f, dailyPlanTaskProgress(task(completed = false, dhikrId = null), emptyMap()), 0.001f)
    }
}
