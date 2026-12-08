package ai.bfb.azkar.domain.visibility

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class DhikrVisibilityHistoryTest {
    private fun operation(
        id: String,
        kind: DhikrVisibilityOperationKind,
        placementIds: List<String> = listOf("morning-1"),
        at: Long = 100L
    ) = DhikrVisibilityOperation(
        id = id,
        kind = kind,
        collectionId = "morning",
        placementIds = placementIds,
        occurredAtEpochMillis = at
    )

    @Test fun undoHideRestoresTheAffectedPlacements() {
        val history = listOf(operation("hide-1", DhikrVisibilityOperationKind.HIDE))
        val result = DhikrVisibilityHistory.undoLatest(history, 150L)
        assertNotNull(result)
        assertEquals(DhikrVisibilityState.VISIBLE, result!!.command.resultingState)
        assertEquals(listOf("morning-1"), result.command.placementIds)
        assertEquals(150L, result.history.single().undoneAtEpochMillis)
    }

    @Test fun undoShowAllHidesOnlyThePlacementsRestoredByThatAction() {
        val history = listOf(
            operation("show-all", DhikrVisibilityOperationKind.SHOW_ALL, listOf("a", "b", "c"))
        )
        val result = DhikrVisibilityHistory.undoLatest(history, 200L)
        assertEquals(DhikrVisibilityState.HIDDEN, result!!.command.resultingState)
        assertEquals(listOf("a", "b", "c"), result.command.placementIds)
    }

    @Test fun undoSkipsAlreadyUndoneEntriesAndWalksBackChronologically() {
        val first = operation("hide-a", DhikrVisibilityOperationKind.HIDE, at = 10L)
        val second = operation("restore-a", DhikrVisibilityOperationKind.RESTORE, at = 20L)
        val firstUndo = DhikrVisibilityHistory.undoLatest(listOf(first, second), 30L)!!
        assertEquals("restore-a", firstUndo.command.sourceOperationId)
        val secondUndo = DhikrVisibilityHistory.undoLatest(firstUndo.history, 40L)!!
        assertEquals("hide-a", secondUndo.command.sourceOperationId)
        assertEquals(DhikrVisibilityState.VISIBLE, secondUndo.command.resultingState)
    }

    @Test fun emptyOrFullyUndoneHistoryHasNoUndoCommand() {
        assertNull(DhikrVisibilityHistory.undoLatest(emptyList(), 10L))
        val undone = operation("hide", DhikrVisibilityOperationKind.HIDE).copy(undoneAtEpochMillis = 110L)
        assertNull(DhikrVisibilityHistory.undoLatest(listOf(undone), 120L))
    }

    @Test fun appendPreservesChronologyAndEnforcesBound() {
        val entries = (1..4).map {
            operation("op-$it", DhikrVisibilityOperationKind.HIDE, listOf("id-$it"), it.toLong())
        }
        assertEquals(listOf("op-3", "op-4"), DhikrVisibilityHistory.append(entries.take(3), entries.last(), 2).map { it.id })
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicatePlacementIdsAreRejected() {
        operation("bad", DhikrVisibilityOperationKind.HIDE, listOf("same", "same"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateOperationIdsAreRejectedOnAppend() {
        val entry = operation("same", DhikrVisibilityOperationKind.HIDE)
        DhikrVisibilityHistory.append(listOf(entry), entry)
    }
}
