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

    @Test fun renamingPlanGroupChangesDisplayNameWithoutChangingDhikrIdentityOrProgress() {
        val first = task().copy(id = "task-a", title = "ذكر أ", detail = "الصباح", scheduledTime = "06:00", reminderMinutes = 15)
        val second = task().copy(id = "task-b", title = "ذكر ب", detail = "الصباح", dhikrId = "morning-2", completed = true)
        val renamed = renameDailyPlanGroup(listOf(first, second), "الصباح", "ورد الفجر")
        assertEquals(listOf("ورد الفجر", "ورد الفجر"), renamed.map { it.detail })
        assertEquals(listOf("morning-1", "morning-2"), renamed.map { it.dhikrId })
        assertEquals("06:00", renamed.first().scheduledTime)
        assertEquals(15, renamed.first().reminderMinutes)
        assertEquals(true, renamed.last().completed)
    }

    @Test fun renamingPlanGroupCannotMergeItIntoAnotherGroup() {
        val morning = task().copy(detail = "الصباح")
        val evening = task().copy(id = "evening", dhikrId = "evening-1", detail = "المساء")
        val original = listOf(morning, evening)
        assertEquals(original, renameDailyPlanGroup(original, "الصباح", "المساء"))
    }

    @Test fun movingPlanGroupReordersAllItsDhikrAndKeepsInternalOrder() {
        val morningA = task().copy(id = "m-a", detail = "الصباح", title = "صباح أ")
        val evening = task().copy(id = "e-a", detail = "المساء", dhikrId = "evening-1", title = "مساء")
        val quran = task(dhikrId = null).copy(id = "quran")
        val morningB = task().copy(id = "m-b", detail = "الصباح", dhikrId = "morning-2", title = "صباح ب")
        val moved = moveDailyPlanGroup(listOf(morningA, quran, evening, morningB), "الصباح", 1)
        assertEquals(listOf("e-a", "quran", "m-a", "m-b"), moved.map { it.id })
        assertEquals(listOf("صباح أ", "صباح ب"), moved.filter { it.detail == "الصباح" }.map { it.title })
    }

    @Test fun movingFirstGroupUpLeavesPlanUnchanged() {
        val morning = task().copy(detail = "الصباح")
        val evening = task().copy(id = "evening", detail = "المساء", dhikrId = "evening-1")
        val original = listOf(morning, evening)
        assertEquals(original, moveDailyPlanGroup(original, "الصباح", -1))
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
