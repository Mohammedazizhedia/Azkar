package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DhikrCompletionUndoTest {
    @Test fun popReturnsMostRecentCompletionFirst() {
        val first = DhikrCompletionUndo("morning-1", 2, 3)
        val second = DhikrCompletionUndo("morning-2", 0, 1)
        val (last, remaining) = popDhikrCompletionUndo(listOf(first, second))
        assertEquals(second, last)
        assertEquals(listOf(first), remaining)
    }

    @Test fun repeatedCompletionOfSameDhikrGetsDistinctEventIds() {
        val first = DhikrCompletionUndo("same-dhikr", 0, 1)
        val second = DhikrCompletionUndo("same-dhikr", 1, 1)
        org.junit.Assert.assertNotEquals(first.eventId, second.eventId)
    }

    @Test fun emptyHistoryIsSafe() {
        val (last, remaining) = popDhikrCompletionUndo(emptyList())
        assertNull(last)
        assertEquals(emptyList<DhikrCompletionUndo>(), remaining)
    }

    @Test fun historyIsBoundedWithoutReordering() {
        val entries = (1..4).map { DhikrCompletionUndo("dhikr-$it", 0, 1) }
        assertEquals(entries.takeLast(2), pushDhikrCompletionUndo(entries.take(3), entries.last(), 2))
    }

    @Test(expected = IllegalArgumentException::class)
    fun blankDhikrIdentityIsRejected() {
        DhikrCompletionUndo(" ", 0, 1)
    }
}
