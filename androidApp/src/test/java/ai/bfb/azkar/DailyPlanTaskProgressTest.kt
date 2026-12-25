package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class DailyPlanTaskProgressTest {
    @Test fun dailyPlanCreateUsesThreeColumnsAtTabletBreakpoint() {
        assertEquals(false, dailyPlanCreateUsesThreeColumns(659.99f))
        assertEquals(true, dailyPlanCreateUsesThreeColumns(660f))
        assertEquals(true, dailyPlanCreateUsesThreeColumns(720f))
    }

    private fun task(target: Int = 100, completed: Boolean = false, dhikrId: String? = "morning-1") = DailyPlanTask(
        id = "task-1",
        kind = if (dhikrId == null) DailyTaskKind.COLLECTION else DailyTaskKind.FREE_DHIKR,
        title = "اختبار",
        detail = "",
        target = target,
        completed = completed,
        dhikrId = dhikrId
    )

    @Test fun regeneratedDefaultGroupPreservesExistingMemberCompletions() {
        val generated = task(dhikrId = null).copy(
            id = "default_today_MORNING",
            dhikrIds = listOf("a", "b", "c"),
            completedDhikrIds = emptySet(),
            completed = false
        )
        val previous = generated.copy(
            completedDhikrIds = setOf("a", "b"),
            completed = false,
            priority = true
        )

        val merged = mergeGeneratedDailyPlanDhikrTask(generated, previous)

        assertEquals(setOf("a", "b"), merged.completedDhikrIds)
        assertEquals(false, merged.completed)
        assertEquals(true, merged.priority)
    }

    @Test fun regeneratedDefaultGroupDropsRemovedMembersAndRecomputesCompletion() {
        val generated = task(dhikrId = null).copy(
            id = "default_today_MORNING",
            dhikrIds = listOf("a", "c"),
            completedDhikrIds = emptySet(),
            completed = false
        )
        val previous = generated.copy(
            dhikrIds = listOf("a", "b", "c"),
            completedDhikrIds = setOf("a", "b"),
            completed = false
        )

        val merged = mergeGeneratedDailyPlanDhikrTask(generated, previous)

        assertEquals(setOf("a"), merged.completedDhikrIds)
        assertEquals(false, merged.completed)
    }

    @Test fun legacyCompletedDefaultGroupPreservesCompletionForSurvivingMembers() {
        val generated = task(dhikrId = null).copy(
            id = "default_today_MORNING",
            dhikrIds = listOf("a", "b"),
            completedDhikrIds = emptySet(),
            completed = false
        )
        val previous = generated.copy(
            completedDhikrIds = emptySet(),
            completed = true
        )

        val merged = mergeGeneratedDailyPlanDhikrTask(generated, previous)

        assertEquals(setOf("a", "b"), merged.completedDhikrIds)
        assertEquals(true, merged.completed)
    }

    @Test fun preservesAllPreviouslyCompletedMembersWhenRegeneratedGroupAddsMember() {
        val generated = task(dhikrId = null).copy(
            id = "default_today_MORNING",
            dhikrIds = listOf("a", "b", "c"),
            completedDhikrIds = emptySet(),
            completed = false
        )
        val previous = generated.copy(
            dhikrIds = listOf("a", "b"),
            completedDhikrIds = setOf("a"),
            completed = true
        )

        val merged = mergeGeneratedDailyPlanDhikrTask(generated, previous)

        assertEquals(setOf("a", "b"), merged.completedDhikrIds)
        assertEquals(false, merged.completed)
    }

    @Test fun dhikrTaskShowsPartialLiveCounterProgress() {
        assertEquals(0.5f, dailyPlanTaskProgress(task(), mapOf("morning-1" to 50)), 0.001f)
    }

    @Test fun dhikrCompletionUpdatesPreserveGroupedProgressAndUnrelatedTaskFields() {
        val grouped = task(dhikrId = null).copy(
            id = "group-task",
            kind = DailyTaskKind.COLLECTION,
            dhikrIds = listOf("a", "b", "c"),
            completedDhikrIds = setOf("a"),
            title = "ورد الصباح",
            detail = "قبل الشروق",
            scheduledTime = "06:00",
            reminderMinutes = 15
        )
        val individual = task().copy(id = "single-task", dhikrId = "single", completed = false)
        val unrelated = task().copy(id = "unrelated-task", dhikrId = "unrelated", completed = true)

        val updated = applyDailyPlanDhikrCompletionUpdates(
            listOf(grouped, individual, unrelated),
            mapOf("b" to true, "single" to true)
        )

        assertEquals(setOf("a", "b"), updated[0].completedDhikrIds)
        assertEquals(false, updated[0].completed)
        assertEquals("ورد الصباح", updated[0].title)
        assertEquals("قبل الشروق", updated[0].detail)
        assertEquals("06:00", updated[0].scheduledTime)
        assertEquals(15, updated[0].reminderMinutes)
        assertEquals(true, updated[1].completed)
        assertEquals(unrelated, updated[2])

        val completed = applyDailyPlanDhikrCompletionUpdates(
            updated,
            mapOf("c" to true)
        )
        assertEquals(setOf("a", "b", "c"), completed[0].completedDhikrIds)
        assertEquals(true, completed[0].completed)

        val reopened = applyDailyPlanDhikrCompletionUpdates(
            completed,
            mapOf("b" to false)
        )
        assertEquals(setOf("a", "c"), reopened[0].completedDhikrIds)
        assertEquals(false, reopened[0].completed)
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

    @Test fun planSessionContainsExactlySelectedCanonicalDhikrInSourceOrder() {
        val planTasks = listOf(
            task().copy(id = "task-evening", dhikrId = "evening-2"),
            task().copy(id = "task-morning", dhikrId = "morning-1"),
            task(dhikrId = null).copy(id = "quran-task", kind = DailyTaskKind.QURAN_SURAH),
            task().copy(id = "duplicate", dhikrId = "morning-1")
        )
        val canonicalIds = listOf("morning-1", "morning-2", "evening-1", "evening-2")
        assertEquals(
            listOf("morning-1", "evening-2"),
            resolveDailyPlanDhikrSessionIds(planTasks, canonicalIds)
        )
    }

    @Test fun planSessionDropsUnknownIdsAndReturnsEmptyForNoDhikrTasks() {
        val tasks = listOf(task().copy(dhikrId = "removed-v11-id"))
        assertEquals(emptyList<String>(), resolveDailyPlanDhikrSessionIds(tasks, listOf("morning-1")))
        assertEquals(emptyList<String>(), resolveDailyPlanDhikrSessionIds(
            listOf(task(dhikrId = null).copy(kind = DailyTaskKind.QURAN_SURAH)),
            listOf("morning-1")
        ))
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


    @Test fun dailyPlanAllowsAtMostTwoPriorityDhikrTasks() {
        val tasks = listOf(
            task().copy(id = "one"),
            task().copy(id = "two", dhikrId = "morning-2"),
            task().copy(id = "three", dhikrId = "morning-3")
        )
        val (one, firstAccepted) = setDailyPlanTaskPriority(tasks, "one", true)
        val (two, secondAccepted) = setDailyPlanTaskPriority(one, "two", true)
        val (three, thirdAccepted) = setDailyPlanTaskPriority(two, "three", true)
        assertEquals(true, firstAccepted)
        assertEquals(true, secondAccepted)
        assertEquals(false, thirdAccepted)
        assertEquals(2, three.count { it.priority })
    }

    @Test fun removingPriorityFreesOneOfTheTwoSlots() {
        val tasks = listOf(
            task().copy(id = "one", priority = true),
            task().copy(id = "two", dhikrId = "morning-2", priority = true),
            task().copy(id = "three", dhikrId = "morning-3")
        )
        val (withoutFirst, accepted) = setDailyPlanTaskPriority(tasks, "one", false)
        val (withThird, thirdAccepted) = setDailyPlanTaskPriority(withoutFirst, "three", true)
        assertEquals(true, accepted)
        assertEquals(true, thirdAccepted)
        assertEquals(setOf("two", "three"), withThird.filter { it.priority }.map { it.id }.toSet())
    }
    @Test fun missedTaskReportReturnsOnlyOverdueIncompleteTasksInTimeOrder() {
        val date = LocalDate.of(2026, 12, 7)
        val tasks = listOf(
            task().copy(id = "later", title = "المساء", scheduledTime = "08:00"),
            task(dhikrId = null).copy(id = "done", title = "مكتمل", scheduledTime = "06:00", completed = true),
            task().copy(id = "partial", title = "جزئي", scheduledTime = "07:00"),
            task().copy(id = "future", title = "لاحق", scheduledTime = "12:00")
        )
        val missed = findMissedDailyPlanTasks(
            tasks, mapOf("morning-1" to 25), emptyMap(), emptyMap(),
            date, date, LocalDateTime.of(date, java.time.LocalTime.of(9, 0))
        )
        assertEquals(listOf("partial", "later"), missed.map { it.id })
    }

    @Test fun missedTaskReportDoesNotMarkHistoricalDhikrCompleteTodayAsMissed() {
        val date = LocalDate.of(2026, 12, 6)
        val task = task(completed = true).copy(scheduledTime = "06:00")
        assertEquals(
            emptyList<DailyPlanTask>(),
            findMissedDailyPlanTasks(
                listOf(task), mapOf("morning-1" to 0), emptyMap(), emptyMap(),
                date, date.plusDays(1), LocalDateTime.of(date.plusDays(1), java.time.LocalTime.NOON)
            )
        )
    }

    @Test fun dailyPlanSummarySeparatesCompletedPartialNotStartedAndMissedTasks() {
        val date = LocalDate.of(2026, 12, 7)
        val tasks = listOf(
            task().copy(id = "done", dhikrId = "done", target = 4, scheduledTime = "06:00"),
            task().copy(id = "partial", dhikrId = "partial", target = 4, scheduledTime = "08:00"),
            task().copy(id = "waiting", dhikrId = "waiting", target = 4, scheduledTime = "22:00"),
            task().copy(id = "missed", dhikrId = "missed", target = 4, scheduledTime = "07:00")
        )
        val summary = summarizeDailyPlanProgress(
            tasks,
            mapOf("done" to 4, "partial" to 2, "waiting" to 0, "missed" to 0),
            emptyMap(),
            emptyMap(),
            date,
            date,
            LocalDateTime.of(date, java.time.LocalTime.of(9, 0)),
            dailyDhikrProgress = mapOf("done" to 4, "partial" to 2, "waiting" to 0, "missed" to 0),
            dailyDhikrProgressAvailable = true
        )
        assertEquals(1, summary.completed)
        assertEquals(1, summary.partial)
        assertEquals(2, summary.notStarted)
        assertEquals(2, summary.missed)
        assertEquals(37, summary.percent)
    }

    @Test fun emptyDailyPlanSummaryIsZeroed() {
        val summary = summarizeDailyPlanProgress(
            emptyList(), emptyMap(), emptyMap(), emptyMap(),
            LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 7), LocalDateTime.of(2026, 12, 7, 9, 0)
        )
        assertEquals(DailyPlanProgressSummary(0, 0, 0, 0, 0), summary)
    }

    @Test fun historicalDhikrChartUsesSavedCompletionInsteadOfCurrentCounter() {
        val yesterday = LocalDate.of(2026, 12, 6)
        val today = LocalDate.of(2026, 12, 7)
        val completedYesterday = task(completed = true).copy(dhikrId = "morning-1", target = 10)
        val incompleteYesterday = task(completed = false).copy(dhikrId = "morning-2", target = 10)
        assertEquals(
            1f,
            dailyPlanDateScopedTaskProgress(completedYesterday, yesterday, today, mapOf("morning-1" to 0), emptyMap(), emptyMap()),
            0.001f
        )
        assertEquals(
            0f,
            dailyPlanDateScopedTaskProgress(incompleteYesterday, yesterday, today, mapOf("morning-2" to 10), emptyMap(), emptyMap()),
            0.001f
        )
    }

    @Test fun currentDayChartUsesDateLedgerAndIgnoresGlobalCounter() {
        val today = LocalDate.of(2026, 12, 7)
        val current = task(completed = false).copy(dhikrId = "morning-1", target = 10)
        assertEquals(
            0f,
            dailyPlanDateScopedTaskProgress(current, today, today, mapOf("morning-1" to 10), emptyMap(), emptyMap()),
            0.001f
        )
        assertEquals(
            0.5f,
            dailyPlanDateScopedTaskProgress(
                current, today, today, mapOf("morning-1" to 10), mapOf("morning-1" to 10), emptyMap(),
                dailyDhikrProgress = mapOf("morning-1" to 5)
            ),
            0.001f
        )
    }

    @Test fun defaultRoutineSeedingNeverCopiesGlobalCompletionIntoFreshDate() {
        val item = Dhikr("m1", "صباح", "نص", "", "", 3, categoryLabel = "أذكار الصباح", canonicalDhikrId = "canonical-m")
        val generated = createDefaultDailyPlanDhikrTasks(
            LocalDate.of(2026, 12, 10), listOf(item),
            counterProgress = mapOf("m1" to 3),
            counterTargets = mapOf("m1" to 3),
            preferences = DailyPlanSchedulePreferences()
        )
        assertTrue(generated.first().completedDhikrIds.isEmpty())
        assertEquals(false, generated.first().completed)
    }

    @Test fun defaultRoutineBuildsMorningEveningAndSleepInTheRequestedOrder() {
        val items = listOf(
            Dhikr("m1", "صباح", "نص", "", "", 3, categoryLabel = "أذكار الصباح", canonicalDhikrId = "canonical-m"),
            Dhikr("a1", "ورد", "نص", "", "", 2, categoryLabel = "الأوراد اليومية", canonicalDhikrId = "canonical-a"),
            Dhikr("a1-duplicate-placement", "ورد مكرر", "نص", "", "", 2, categoryLabel = "الأوراد اليومية", canonicalDhikrId = "canonical-a"),
            Dhikr("h1", "حزب", "نص", "", "", 1, categoryLabel = "الأحزاب الكبرى", canonicalDhikrId = "canonical-h"),
            Dhikr("e1", "مساء", "نص", "", "", 3, categoryLabel = "أذكار المساء", canonicalDhikrId = "canonical-e"),
            Dhikr("s1", "نوم", "نص", "", "", 1, categoryLabel = "أذكار النوم", canonicalDhikrId = "canonical-s")
        )
        val date = LocalDate.of(2026, 12, 10)
        val generated = createDefaultDailyPlanDhikrTasks(
            date, items, emptyMap(), emptyMap(), DailyPlanSchedulePreferences()
        )
        assertEquals(listOf("default_${date}_MORNING", "default_${date}_EVENING", "default_${date}_SLEEP"), generated.map { it.id })
        assertEquals(listOf("m1", "a1", "h1"), generated[0].dhikrIds)
        assertEquals(listOf("e1", "a1", "h1"), generated[1].dhikrIds)
        assertEquals(listOf("s1"), generated[2].dhikrIds)
        assertEquals("06:00", generated[0].scheduledTime)
        assertEquals("16:00", generated[1].scheduledTime)
        assertEquals("00:00", generated[2].scheduledTime)
        assertEquals(1, generated[2].scheduleDayOffset)
        assertEquals(0, generated[2].reminderMinutes)
    }

    @Test fun defaultRoutineExcludesCanonicalDhikrAlreadyAddedManually() {
        val items = listOf(
            Dhikr("m1", "صباح", "نص", "", "", 3, categoryLabel = "أذكار الصباح", canonicalDhikrId = "canonical-m"),
            Dhikr("a1", "ورد", "نص", "", "", 2, categoryLabel = "الأوراد اليومية", canonicalDhikrId = "canonical-a"),
            Dhikr("h1", "حزب", "نص", "", "", 1, categoryLabel = "الأحزاب الكبرى", canonicalDhikrId = "canonical-h")
        )
        val generated = createDefaultDailyPlanDhikrTasks(
            LocalDate.of(2026, 12, 10), items, emptyMap(), emptyMap(),
            DailyPlanSchedulePreferences(), setOf("canonical-a")
        )
        assertEquals(listOf("m1", "h1"), generated.first().dhikrIds)
    }

    @Test fun defaultRoutineProgressAggregatesEveryMemberUsingItsOwnTarget() {
        val group = task(dhikrId = null).copy(dhikrIds = listOf("a", "b"))
        assertEquals(
            0.75f,
            dailyPlanTaskProgress(group, mapOf("a" to 10, "b" to 10), mapOf("a" to 10, "b" to 20)),
            0.001f
        )
    }

    @Test fun defaultRoutineSessionPreservesItsExplicitCategoryOrder() {
        val group = task(dhikrId = null).copy(dhikrIds = listOf("morning", "awrad", "major"))
        assertEquals(
            listOf("morning", "awrad", "major"),
            resolveDailyPlanDhikrSessionIds(listOf(group), listOf("awrad", "major", "morning"))
        )
    }

    @Test fun sleepReminderDateRollsForwardToTheNextLocalDay() {
        val date = LocalDate.of(2026, 12, 10)
        assertEquals(date.plusDays(1), dailyPlanTaskDueDate(date, 1))
        assertEquals(date, dailyPlanTaskDueDate(date, 0))
    }


    @Test fun recurringScheduleDefaultsToMorningEveningAndMidnightSleep() {
        val defaults = DailyPlanSchedulePreferences()
        assertEquals("06:00", defaults.morningTime)
        assertEquals("16:00", defaults.eveningTime)
        assertEquals("00:00", defaults.sleepTime)
        assertEquals(10, defaults.reminderLeadMinutes)
    }


    @Test fun manuallyAddingDhikrAlreadyInsideDefaultGroupDoesNotDuplicateIt() {
        val morningGroup = task(dhikrId = null).copy(id = "default-morning", dhikrIds = listOf("morning-1", "morning-2"))
        val duplicate = task().copy(id = "manual-duplicate", dhikrId = "morning-2")
        val unique = task().copy(id = "manual-unique", dhikrId = "evening-1")
        val merged = mergeDailyPlanTasksByDhikrId(listOf(morningGroup), listOf(duplicate, unique))
        assertEquals(listOf("default-morning", "manual-unique"), merged.map { it.id })
    }

    @Test fun mergingGroupedTasksFiltersOnlyMembersAlreadyPresent() {
        val existing = task(dhikrId = null).copy(id = "existing", dhikrIds = listOf("a", "b"))
        val incoming = task(dhikrId = null).copy(id = "incoming", dhikrIds = listOf("b", "c"))
        val merged = mergeDailyPlanTasksByDhikrId(listOf(existing), listOf(incoming))
        assertEquals(listOf("a", "b"), merged[0].dhikrIds)
        assertEquals(listOf("c"), merged[1].dhikrIds)
    }


    @Test fun canonicalV11DuplicateAcrossDifferentPlacementsIsNotAdded() {
        val existing = task(dhikrId = null).copy(id = "morning-group", dhikrIds = listOf("morning-placement"))
        val incoming = task().copy(id = "evening-copy", dhikrId = "evening-placement")
        val merged = mergeDailyPlanTasksByDhikrId(
            listOf(existing),
            listOf(incoming),
            canonicalByPlacement = mapOf(
                "morning-placement" to "v11-master-42",
                "evening-placement" to "v11-master-42"
            )
        )
        assertEquals(listOf("morning-group"), merged.map { it.id })
    }


    @Test fun copyingTodayToTomorrowKeepsTomorrowDefaultsAndCopiesOnlyCustomTasks() {
        val today = LocalDate.of(2026, 12, 10)
        val targetDefault = task(dhikrId = null).copy(
            id = "default_${today.plusDays(1)}_MORNING",
            dhikrIds = listOf("morning-placement")
        )
        val targetQuran = task(dhikrId = null).copy(id = "quran-tomorrow", kind = DailyTaskKind.QURAN_SURAH, source = "template")
        val source = listOf(
            task(dhikrId = null).copy(id = "default_${today}_MORNING", dhikrIds = listOf("morning-placement")),
            task().copy(id = "manual-duplicate", dhikrId = "same-master-evening-placement", completed = true),
            task().copy(id = "manual-custom", dhikrId = "custom-placement", completed = true, completedDhikrIds = setOf("custom-placement")),
            task(dhikrId = null).copy(id = "quran-today", kind = DailyTaskKind.QURAN_SURAH, source = "template")
        )
        val copied = copyDailyPlanCustomTasksToNextDate(
            sourceTasks = source,
            targetAutomaticTasks = listOf(targetDefault, targetQuran),
            sourceDate = today,
            canonicalByPlacement = mapOf(
                "morning-placement" to "master-1",
                "same-master-evening-placement" to "master-1",
                "custom-placement" to "master-2"
            ),
            idFactory = { "copy-${it.id}" }
        )
        assertEquals(listOf(targetDefault.id, targetQuran.id, "copy-manual-custom"), copied.map { it.id })
        assertEquals(false, copied.last().completed)
        assertEquals(emptySet<String>(), copied.last().completedDhikrIds)
    }


    @Test fun defaultRoutineSeedsAnyFutureDateButNeverRecreatesPastPlans() {
        val today = LocalDate.of(2026, 12, 10)
        assertEquals(true, shouldSeedDailyPlanDate(today, today))
        assertEquals(true, shouldSeedDailyPlanDate(today.plusDays(1), today))
        assertEquals(true, shouldSeedDailyPlanDate(today.plusDays(30), today))
        assertEquals(false, shouldSeedDailyPlanDate(today.minusDays(1), today))
    }


    @Test fun defaultMorningAndEveningGroupsKeepTheirIntentionalSharedMembers() {
        val morning = task(dhikrId = null).copy(id = "default_2026-12-10_MORNING", dhikrIds = listOf("morning-only", "daily-awrad"))
        val evening = task(dhikrId = null).copy(id = "default_2026-12-10_EVENING", dhikrIds = listOf("evening-only", "daily-awrad"))
        val merged = mergeDailyPlanTasksByDhikrId(listOf(morning, evening), emptyList())
        assertEquals(listOf(morning.id, evening.id), merged.map { it.id })
        assertEquals(listOf("morning-only", "daily-awrad"), merged[0].dhikrIds)
        assertEquals(listOf("evening-only", "daily-awrad"), merged[1].dhikrIds)
    }


    @Test fun targetChangesRefreshCompletionForEveryGroupContainingTheDhikr() {
        val morning = task(dhikrId = null).copy(
            id = "default_morning",
            dhikrIds = listOf("shared", "morning-only"),
            completedDhikrIds = setOf("shared", "morning-only"),
            completed = true
        )
        val evening = task(dhikrId = null).copy(
            id = "default_evening",
            dhikrIds = listOf("shared", "evening-only"),
            completedDhikrIds = setOf("shared", "evening-only"),
            completed = true
        )
        val updated = applyDailyPlanDhikrCompletionUpdates(
            listOf(morning, evening),
            mapOf("shared" to false)
        )
        assertEquals(setOf("morning-only"), updated[0].completedDhikrIds)
        assertEquals(setOf("evening-only"), updated[1].completedDhikrIds)
        assertEquals(false, updated[0].completed)
        assertEquals(false, updated[1].completed)
    }

    @Test fun targetChangesRefreshSingleDhikrTaskCompletion() {
        val single = task(completed = true)
        val updated = applyDailyPlanDhikrCompletionUpdates(listOf(single), mapOf("morning-1" to false))
        assertEquals(false, updated.single().completed)
    }



    @Test fun adhkarAchievementUsesDateScopedCompletionFlagsNotGlobalCounterValues() {
        val grouped = task(dhikrId = null).copy(
            id = "morning",
            kind = DailyTaskKind.MORNING,
            dhikrIds = listOf("d1", "d2"),
            completedDhikrIds = setOf("d1")
        )
        val individual = task(target = 20, dhikrId = "d3").copy(id = "single", completed = true)
        val summary = summarizeDailyPlanAdhkarAchievement(listOf(grouped, individual))
        assertEquals(2, summary.completedCards)
        assertEquals(3, summary.totalCards)
        assertTrue(summary.completedRepetitions == null)
        assertTrue(summary.targetRepetitions == null)
        assertEquals(false, summary.hasRepetitionHistory)
    }

    @Test fun historicalAdhkarIgnoresFrozenGlobalCountersAndUsesPlanCompletionFlags() {
        val grouped = task(dhikrId = null).copy(
            id = "evening",
            kind = DailyTaskKind.EVENING,
            dhikrIds = listOf("d1", "d2"),
            completedDhikrIds = setOf("d1")
        )
        val summary = summarizeDailyPlanAdhkarAchievement(listOf(grouped))
        assertEquals(1, summary.completedCards)
        assertEquals(2, summary.totalCards)
        assertTrue(summary.completedRepetitions == null)
        assertTrue(summary.targetRepetitions == null)
    }

    @Test fun duplicateDhikrOwnersDoNotHideLaterDateScopedCompletion() {
        val first = task(dhikrId = null).copy(
            id = "first", kind = DailyTaskKind.MORNING, dhikrIds = listOf("shared")
        )
        val second = task(dhikrId = null).copy(
            id = "second", kind = DailyTaskKind.EVENING, dhikrIds = listOf("shared"),
            completedDhikrIds = setOf("shared")
        )
        val summary = summarizeDailyPlanAdhkarAchievement(listOf(first, second))
        assertEquals(1, summary.completedCards)
        assertEquals(1, summary.totalCards)
        assertTrue(summary.completedRepetitions == null)
    }

    @Test fun liveAdhkarAchievementSeparatesCompletedCardsFromRepetitions() {
        val today = LocalDate.of(2026, 12, 13)
        val grouped = task(dhikrId = null).copy(
            id = "morning",
            kind = DailyTaskKind.MORNING,
            dhikrIds = listOf("d1", "d2"),
            completedDhikrIds = emptySet()
        )
        val individual = task(target = 20, dhikrId = "d3").copy(id = "single")
        val summary = summarizeDailyPlanAdhkarAchievement(
            tasks = listOf(grouped, individual),
            date = today,
            today = today,
            dailyDhikrProgress = mapOf("d1" to 5, "d2" to 9, "d3" to 20),
            counterTargets = mapOf("d1" to 5, "d2" to 10, "d3" to 20),
            repetitionHistoryAvailable = true
        )
        assertEquals(2, summary.completedCards)
        assertEquals(3, summary.totalCards)
        assertEquals(34, summary.completedRepetitions)
        assertEquals(35, summary.targetRepetitions)
    }

    @Test fun futureRoutineStartsWithIndependentZeroProgressDespiteGlobalCounters() {
        val tomorrow = LocalDate.of(2026, 12, 14)
        val item = Dhikr("d1", "ذكر", "نص", "", "", 5, categoryLabel = "أذكار الصباح", canonicalDhikrId = "canonical-d1")
        val tasks = createDefaultDailyPlanDhikrTasks(
            tomorrow,
            listOf(item),
            counterProgress = mapOf("d1" to 5),
            counterTargets = mapOf("d1" to 5),
            preferences = DailyPlanSchedulePreferences()
        )
        assertTrue(tasks.single().completedDhikrIds.isEmpty())
    }

    @Test fun historicalAdhkarWithoutClosureReportsOnlyStoredCompletionFlags() {
        val grouped = task(dhikrId = null).copy(
            id = "morning",
            kind = DailyTaskKind.MORNING,
            dhikrIds = listOf("d1", "d2", "d3"),
            completedDhikrIds = setOf("d1", "d3")
        )
        val summary = summarizeDailyPlanAdhkarAchievement(listOf(grouped))
        assertEquals(2, summary.completedCards)
        assertEquals(3, summary.totalCards)
        assertTrue(summary.completedRepetitions == null)
        assertTrue(summary.targetRepetitions == null)
        assertEquals(false, summary.hasRepetitionHistory)
    }

}
