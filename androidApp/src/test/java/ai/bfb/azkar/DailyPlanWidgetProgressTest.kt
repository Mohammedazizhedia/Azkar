package ai.bfb.azkar

import ai.bfb.azkar.domain.widget.QuranTaskPageProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DailyPlanWidgetProgressTest {
    @Test fun widgetRowsUseExactTaskIdsAndOnlyQuranTasks() {
        val tasks = listOf(
            DailyPlanTask("quran-a", DailyTaskKind.QURAN_PAGES, "ورد الصفحات 10–12", "10–12", 3, false),
            DailyPlanTask("dhikr-a", DailyTaskKind.FREE_DHIKR, "ذكر", "", 3, false, dhikrId = "dhikr-a"),
            DailyPlanTask("quran-b", DailyTaskKind.QURAN_JUZ, "ورد الجزء", "الجزء الثاني", 1, false)
        )
        val progress = mapOf(
            "quran-a" to QuranTaskPageProgress(10, 12, setOf(10, 12)),
            "another-task" to QuranTaskPageProgress(1, 10, (1..10).toSet())
        )

        val rows = quranWirdWidgetItems(tasks, progress)

        assertEquals(listOf("quran-a", "quran-b"), rows.map { it.taskId })
        assertEquals(2, rows.first().visitedPages)
        assertEquals(3, rows.first().totalPages)
        assertEquals(66, rows.first().percent)
        assertNull(rows.last().visitedPages)
        assertNull(rows.last().totalPages)
        assertNull(rows.last().percent)
    }

    @Test fun missingPageRangeIsNotGuessedFromTaskTargetOrAnotherTask() {
        val task = DailyPlanTask(
            id = "quran-pages",
            kind = DailyTaskKind.QURAN_PAGES,
            title = "ورد الصفحات",
            detail = "50–55",
            target = 6,
            completed = false
        )
        val rows = quranWirdWidgetItems(
            listOf(task),
            mapOf("different-id" to QuranTaskPageProgress(1, 604, (1..604).toSet()))
        )

        assertNull(rows.single().visitedPages)
        assertNull(rows.single().totalPages)
        assertNull(rows.single().percent)
        assertEquals(false, rows.single().manuallyMarkedComplete)
    }

    @Test fun manuallyCompletedTaskDoesNotInventPageProgress() {
        val task = DailyPlanTask(
            id = "quran-manual",
            kind = DailyTaskKind.QURAN_SURAH,
            title = "سورة",
            detail = "البقرة",
            target = 1,
            completed = true
        )
        val item = quranWirdWidgetItems(listOf(task), emptyMap()).single()
        assertNull(item.visitedPages)
        assertNull(item.totalPages)
        assertEquals(true, item.manuallyMarkedComplete)
    }
}
