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

    @Test fun mergingPlansSkipsDhikrAlreadyInTheSameDate() {
        val existing = task().copy(id = "existing-task")
        val duplicate = task().copy(id = "duplicate-task")
        val different = task().copy(id = "different-task", dhikrId = "evening-2")
        val merged = mergeDailyPlanTasksByDhikrId(listOf(existing), listOf(duplicate, different))
        assertEquals(listOf("existing-task", "different-task"), merged.map { it.id })
    }

    @Test fun mergingPlansKeepsStableDhikrIdentityInsteadOfListPosition() {
        val first = task().copy(id = "task-a", dhikrId = "dhikr-a", title = "ذكر أ")
        val second = task().copy(id = "task-b", dhikrId = "dhikr-b", title = "ذكر ب")
        val merged = mergeDailyPlanTasksByDhikrId(emptyList(), listOf(second, first))
        assertEquals(listOf("dhikr-b", "dhikr-a"), merged.map { it.dhikrId })
        assertEquals(listOf("ذكر ب", "ذكر أ"), merged.map { it.title })
    }

    @Test fun mergingPlansDoesNotDropNonDhikrTasks() {
        val quran = task(completed = false, dhikrId = null).copy(id = "quran-task")
        val dhikr = task().copy(id = "dhikr-task")
        val merged = mergeDailyPlanTasksByDhikrId(emptyList(), listOf(quran, dhikr))
        assertEquals(2, merged.size)
        assertEquals(null, merged.first().dhikrId)
        assertEquals("morning-1", merged.last().dhikrId)
    }
}
