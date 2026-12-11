package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyPlanDhikrTaskIndexesTest {
    private fun dhikrTask(
        id: String,
        detail: String,
        dhikrId: String = "dhikr-$id"
    ) = DailyPlanTask(
        id = id,
        kind = DailyTaskKind.FREE_DHIKR,
        title = id,
        detail = detail,
        target = 1,
        completed = false,
        dhikrId = dhikrId
    )

    private fun nonDhikrTask(id: String, detail: String) = DailyPlanTask(
        id = id,
        kind = DailyTaskKind.QURAN_PAGES,
        title = id,
        detail = detail,
        target = 1,
        completed = false
    )

    @Test
    fun groupsRepeatedDetailsAndPreservesStableRowPositions() {
        val first = dhikrTask("a", "الصباح")
        val second = dhikrTask("b", "المساء")
        val third = dhikrTask("c", "الصباح")

        val indexes = buildDailyPlanDhikrTaskIndexes(
            listOf(first, second, third, nonDhikrTask("q", "الصباح"))
        )

        assertEquals(listOf(first, third), indexes.tasksByDetail["الصباح"])
        assertEquals(listOf(second), indexes.tasksByDetail["المساء"])
        assertEquals(0, indexes.positionOf(first))
        assertEquals(1, indexes.positionOf(third))
        assertEquals(-1, indexes.positionOf(nonDhikrTask("q", "الصباح")))
    }

    @Test
    fun blankSummaryFallbackDoesNotChangeExactDetailLookup() {
        val blank = dhikrTask("blank", "")
        val named = dhikrTask("named", "أذكار أخرى")

        val indexes = buildDailyPlanDhikrTaskIndexes(listOf(blank, named))

        assertEquals(listOf(blank, named), indexes.summaryGroups["أذكار أخرى"])
        assertEquals(listOf(blank), indexes.tasksByDetail[""])
        assertEquals(listOf(named), indexes.tasksByDetail["أذكار أخرى"])
        assertEquals(0, indexes.positionOf(blank))
        assertEquals(0, indexes.positionOf(named))
    }

    @Test
    fun duplicateIdsKeepFirstMatchWithinEachExactDetailGroup() {
        val first = dhikrTask("duplicate", "الصباح")
        val second = dhikrTask("duplicate", "الصباح")
        val sameIdOtherGroup = dhikrTask("duplicate", "المساء")

        val indexes = buildDailyPlanDhikrTaskIndexes(
            listOf(first, second, sameIdOtherGroup)
        )

        assertEquals(0, indexes.positionOf(first))
        assertEquals(0, indexes.positionOf(second))
        assertEquals(0, indexes.positionOf(sameIdOtherGroup))
    }

    @Test
    fun rebuildingFromUpdatedTasksReflectsMembershipAndOrdering() {
        val first = dhikrTask("a", "الصباح")
        val second = dhikrTask("b", "الصباح")
        val initial = buildDailyPlanDhikrTaskIndexes(listOf(first, second))
        val updated = buildDailyPlanDhikrTaskIndexes(listOf(second, first))

        assertEquals(0, initial.positionOf(first))
        assertEquals(1, initial.positionOf(second))
        assertEquals(1, updated.positionOf(first))
        assertEquals(0, updated.positionOf(second))
        assertFalse(updated.summaryGroups.containsKey("المساء"))
        assertTrue(updated.tasksByDetail["الصباح"] == listOf(second, first))
        assertSame(first, initial.tasksByDetail["الصباح"]?.first())
    }
}
