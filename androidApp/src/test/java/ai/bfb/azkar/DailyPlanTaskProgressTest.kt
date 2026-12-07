package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Test

class DailyPlanTaskProgressTest {
    private fun task(target: Int = 100, completed: Boolean = false, dhikrId: String? = "morning-1") = DailyPlanTask(
        id = "task-1",
        kind = if (dhikrId == null) DailyTaskKind.COLLECTION else DailyTaskKind.FREE_DHIKR,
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

    @Test fun overlappingSelectedGroupsDoNotDuplicateTheSameDhikr() {
        val morning = task().copy(id = "morning-copy", dhikrId = "shared", detail = "الصباح")
        val evening = task().copy(id = "evening-copy", dhikrId = "shared", detail = "المساء")
        val unique = task().copy(id = "unique-copy", dhikrId = "evening-only")
        val merged = mergeDailyPlanTasksByDhikrId(emptyList(), listOf(morning, evening, unique))
        assertEquals(listOf("morning-copy", "unique-copy"), merged.map { it.id })
    }

    @Test fun mergingAlsoRemovesLegacyDuplicatesButKeepsQuranTasks() {
        val first = task().copy(id = "first", dhikrId = "same")
        val duplicate = task().copy(id = "duplicate", dhikrId = "same")
        val quran = task(dhikrId = null).copy(id = "quran", kind = DailyTaskKind.QURAN_SURAH)
        val merged = mergeDailyPlanTasksByDhikrId(listOf(first, duplicate), listOf(quran))
        assertEquals(listOf("first", "quran"), merged.map { it.id })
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

    @Test fun editingIndividualTaskPreservesDhikrIdentityProgressAndScheduleIndependentFields() {
        val original = task(target = 33, completed = true).copy(
            id = "task-edit",
            title = "الاسم القديم",
            detail = "الصباح",
            scheduledTime = "06:00",
            reminderMinutes = 10
        )
        val updated = updateDailyPlanTaskDetails(listOf(original), "task-edit", "ورد الفجر", "06:30", 20).single()
        assertEquals("ورد الفجر", updated.title)
        assertEquals("morning-1", updated.dhikrId)
        assertEquals(33, updated.target)
        assertEquals(true, updated.completed)
        assertEquals("الصباح", updated.detail)
        assertEquals("06:30", updated.scheduledTime)
        assertEquals(20, updated.reminderMinutes)
    }

    @Test fun editingTaskRejectsBlankTitleOrInvalidReminder() {
        val original = task().copy(id = "task-edit")
        assertEquals(listOf(original), updateDailyPlanTaskDetails(listOf(original), "task-edit", "  ", "07:00", 10))
        assertEquals(listOf(original), updateDailyPlanTaskDetails(listOf(original), "task-edit", "صباح", "07:00", 61))
    }

    @Test fun movingIndividualDhikrOnlySwapsWithinItsGroup() {
        val first = task().copy(id = "first", detail = "الصباح", title = "أول")
        val quran = task(dhikrId = null).copy(id = "quran")
        val second = task().copy(id = "second", detail = "الصباح", dhikrId = "morning-2", title = "ثان")
        val evening = task().copy(id = "evening", detail = "المساء", dhikrId = "evening-1")
        val moved = moveDailyPlanTaskWithinGroup(listOf(first, quran, second, evening), "first", 1)
        assertEquals(listOf("second", "quran", "first", "evening"), moved.map { it.id })
        assertEquals(listOf("ثان", "أول"), moved.filter { it.detail == "الصباح" }.map { it.title })
    }

    @Test fun movingOnlyDhikrInGroupDoesNothing() {
        val only = task().copy(id = "only", detail = "الصباح")
        assertEquals(listOf(only), moveDailyPlanTaskWithinGroup(listOf(only), "only", 1))
    }

    @Test fun mergingPlansDoesNotDropNonDhikrTasks() {
        val quran = task(completed = false, dhikrId = null).copy(id = "quran-task")
        val dhikr = task().copy(id = "dhikr-task")
        val merged = mergeDailyPlanTasksByDhikrId(emptyList(), listOf(quran, dhikr))
        assertEquals(2, merged.size)
        assertEquals(null, merged.first().dhikrId)
        assertEquals("morning-1", merged.last().dhikrId)
    }
    @Test fun quranTaskProgressCountsDistinctVisitedPagesWithinItsRange() {
        val progress = QuranTaskPageProgress(10, 12, setOf(9, 10, 10))
        assertEquals(setOf(10), progress.visitedInRange)
        assertEquals(1f / 3f, progress.fraction, 0.001f)
        assertEquals(false, progress.isComplete)
    }

    @Test fun visitingEveryPageCompletesQuranTaskAndDuplicatesDoNotInflateProgress() {
        val initial = QuranTaskPageProgress(20, 21, emptySet())
        val afterFirst = initial.record(20).record(20)
        assertEquals(0.5f, afterFirst.fraction, 0.001f)
        val complete = afterFirst.record(21)
        assertEquals(1f, complete.fraction, 0.001f)
        assertEquals(true, complete.isComplete)
    }

    @Test fun quranProgressIgnoresPagesOutsideTheTaskRange() {
        val progress = QuranTaskPageProgress(30, 31, emptySet()).record(29).record(32)
        assertEquals(emptySet<Int>(), progress.visitedInRange)
        assertEquals(0f, progress.fraction, 0.001f)
    }

    @Test fun quranTaskProgressUsesVisitedPageSetNotManualCheckbox() {
        val quran = task(completed = true, dhikrId = null).copy(kind = DailyTaskKind.QURAN_PAGES)
        assertEquals(0f, dailyPlanTaskProgress(quran, emptyMap(), emptyMap(), emptyMap()), 0.001f)
        val progress = mapOf(quran.id to QuranTaskPageProgress(1, 2, setOf(1)))
        assertEquals(0.5f, dailyPlanTaskProgress(quran, emptyMap(), emptyMap(), progress), 0.001f)
    }


    @Test fun dailyPlanKeepsMainAndSubgroupNamesTogether() {
        assertEquals("أذكار الصباح", dailyPlanDhikrGroupLabel("أذكار الصباح", null))
        assertEquals("أذكار الصباح • الاستغفار", dailyPlanDhikrGroupLabel("أذكار الصباح", "الاستغفار"))
        assertEquals("أذكار الصباح", dailyPlanDhikrGroupLabel("أذكار الصباح", "  "))
    }

    @Test fun completionUndoStackPopsLatestActionsInReverseOrder() {
        val first = DhikrCompletionUndoAction("a", 2, 3)
        val second = DhikrCompletionUndoAction("b", 0, 1)
        val third = DhikrCompletionUndoAction("c", 4, 5)
        val (afterThird, poppedThird) = popDhikrCompletionUndoAction(listOf(first, second, third))
        assertEquals(third, poppedThird)
        assertEquals(listOf(first, second), afterThird)
        val (afterSecond, poppedSecond) = popDhikrCompletionUndoAction(afterThird)
        assertEquals(second, poppedSecond)
        assertEquals(listOf(first), afterSecond)
    }

    @Test fun snackbarUndoTargetsDhikrWithoutRemovingOtherUndoActions() {
        val first = DhikrCompletionUndoAction("a", 2, 3)
        val second = DhikrCompletionUndoAction("b", 0, 1)
        val third = DhikrCompletionUndoAction("a", 5, 6)
        val (remaining, popped) = popDhikrCompletionUndoAction(listOf(first, second, third), "a")
        assertEquals(third, popped)
        assertEquals(listOf(first, second), remaining)
    }

    @Test fun emptyUndoStackReturnsNoAction() {
        val (remaining, action) = popDhikrCompletionUndoAction(emptyList())
        assertEquals(emptyList<DhikrCompletionUndoAction>(), remaining)
        assertEquals(null, action)
    }
}
