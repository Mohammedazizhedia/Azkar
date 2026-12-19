package ai.bfb.azkar.domain.visibility

import org.junit.Assert.*
import org.junit.Test

class DhikrVisibilityHistoryTest {
    private fun operation(
        id: String,
        kind: DhikrVisibilityOperationKind,
        placementIds: List<String> = listOf("morning-1"),
        at: Long = 100L,
        hiddenBefore: List<String> = emptyList(),
        dismissedBefore: List<String> = emptyList()
    ) = DhikrVisibilityOperation(
        id = id, kind = kind, collectionId = "morning", placementIds = placementIds,
        occurredAtEpochMillis = at, previouslyHiddenPlacementIds = hiddenBefore,
        previouslyDismissedPlacementIds = dismissedBefore
    )

    @Test fun undoHideRestoresPreviouslyVisiblePlacement() {
        val result = DhikrVisibilityHistory.undoLatest(
            listOf(operation("hide-1", DhikrVisibilityOperationKind.HIDE)), 150L
        )!!
        assertTrue(result.command.restoreHiddenPlacementIds.isEmpty())
        assertTrue(result.command.restoreDismissedPlacementIds.isEmpty())
    }

    @Test fun undoAutomaticRestoreRehidesTheExactPreviousPlacements() {
        val history = listOf(operation(
            "auto-restore", DhikrVisibilityOperationKind.RESTORE, listOf("a", "b"),
            hiddenBefore = listOf("a"), dismissedBefore = listOf("b")
        ))
        val result = DhikrVisibilityHistory.undoLatest(history, 250L)!!
        assertEquals(listOf("a"), result.command.restoreHiddenPlacementIds)
        assertEquals(listOf("b"), result.command.restoreDismissedPlacementIds)
        assertEquals(listOf("a", "b"), result.command.placementIds)
    }

    @Test fun undoShowAllRestoresExactPreviousVisibilityChannels() {
        val history = listOf(operation(
            "show-all", DhikrVisibilityOperationKind.SHOW_ALL, listOf("a", "b", "c"),
            hiddenBefore = listOf("a"), dismissedBefore = listOf("b")
        ))
        val result = DhikrVisibilityHistory.undoLatest(history, 200L)!!
        assertEquals(listOf("a"), result.command.restoreHiddenPlacementIds)
        assertEquals(listOf("b"), result.command.restoreDismissedPlacementIds)
        assertEquals(listOf("a", "b", "c"), result.command.placementIds)
    }

    @Test fun undoSkipsAlreadyUndoneEntriesAndWalksBackChronologically() {
        val first = operation("hide-a", DhikrVisibilityOperationKind.HIDE, at = 10L)
        val second = operation(
            "restore-a", DhikrVisibilityOperationKind.RESTORE, at = 20L,
            hiddenBefore = listOf("morning-1")
        )
        val firstUndo = DhikrVisibilityHistory.undoLatest(listOf(first, second), 30L)!!
        assertEquals("restore-a", firstUndo.command.sourceOperationId)
        val secondUndo = DhikrVisibilityHistory.undoLatest(firstUndo.history, 40L)!!
        assertEquals("hide-a", secondUndo.command.sourceOperationId)
    }

    @Test fun expectedIdPreventsStaleSnackbarUndo() {
        val history = listOf(
            operation("hide-a", DhikrVisibilityOperationKind.HIDE),
            operation("hide-b", DhikrVisibilityOperationKind.HIDE, listOf("morning-2"), 200L)
        )
        assertNull(DhikrVisibilityHistory.undoLatest(history, 300L, "hide-a"))
        assertEquals("hide-b", DhikrVisibilityHistory.undoLatest(history, 300L, "hide-b")!!.command.sourceOperationId)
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

    @Test(expected = IllegalArgumentException::class)
    fun overlappingPreviousVisibilityChannelsAreRejected() {
        operation("bad", DhikrVisibilityOperationKind.SHOW_ALL, listOf("a"), hiddenBefore = listOf("a"), dismissedBefore = listOf("a"))
    }
}
