package ai.bfb.azkar.domain.visibility

import java.util.UUID

/** A durable, reversible user action that changes dhikr visibility only. */
enum class DhikrVisibilityOperationKind { HIDE, RESTORE, SHOW_ALL }

data class DhikrVisibilityOperation(
    val id: String = UUID.randomUUID().toString(),
    val kind: DhikrVisibilityOperationKind,
    val collectionId: String,
    val placementIds: List<String>,
    /** Date bucket for the legacy daily completed-card visibility store. */
    val scopeKey: String = "",
    val occurredAtEpochMillis: Long,
    /** Exact visibility channels before the operation, needed to reverse RESTORE/SHOW_ALL. */
    val previouslyHiddenPlacementIds: List<String> = emptyList(),
    val previouslyDismissedPlacementIds: List<String> = emptyList(),
    val undoneAtEpochMillis: Long? = null
) {
    init {
        require(id.isNotBlank()) { "Operation id must not be blank" }
        require(collectionId.isNotBlank()) { "Collection id must not be blank" }
        require(placementIds.isNotEmpty()) { "An operation must affect at least one placement" }
        require(placementIds.all { it.isNotBlank() }) { "Placement ids must not be blank" }
        require(placementIds.distinct().size == placementIds.size) { "Placement ids must be unique" }
        require(previouslyHiddenPlacementIds.distinct().size == previouslyHiddenPlacementIds.size)
        require(previouslyDismissedPlacementIds.distinct().size == previouslyDismissedPlacementIds.size)
        require((previouslyHiddenPlacementIds + previouslyDismissedPlacementIds).all { it in placementIds }) {
            "Previous visibility snapshots must belong to the affected placements"
        }
        require(previouslyHiddenPlacementIds.intersect(previouslyDismissedPlacementIds.toSet()).isEmpty()) {
            "A placement cannot be in both previous visibility channels"
        }
        require(occurredAtEpochMillis >= 0) { "Operation timestamp must be non-negative" }
        require(undoneAtEpochMillis == null || undoneAtEpochMillis >= occurredAtEpochMillis) {
            "Undo timestamp cannot precede the operation"
        }
    }
}

data class DhikrVisibilityUndoCommand(
    val sourceOperationId: String,
    val collectionId: String,
    val placementIds: List<String>,
    val scopeKey: String,
    val restoreHiddenPlacementIds: List<String>,
    val restoreDismissedPlacementIds: List<String>
)

data class DhikrVisibilityUndoResult(
    val history: List<DhikrVisibilityOperation>,
    val command: DhikrVisibilityUndoCommand
)

/**
 * Pure history rules. The log never owns counters, content, favorites, notes,
 * plans, or trash; callers apply only the returned visibility snapshot.
 */
object DhikrVisibilityHistory {
    const val MAX_OPERATIONS = 500

    fun append(
        history: List<DhikrVisibilityOperation>,
        operation: DhikrVisibilityOperation,
        maxOperations: Int = MAX_OPERATIONS
    ): List<DhikrVisibilityOperation> {
        require(maxOperations > 0) { "History limit must be positive" }
        require(history.none { it.id == operation.id }) { "Duplicate operation id" }
        return (history + operation).takeLast(maxOperations)
    }

    /** Reverses the newest operation. Optional ID prevents a stale snackbar undoing a newer action. */
    fun undoLatest(
        history: List<DhikrVisibilityOperation>,
        nowEpochMillis: Long,
        expectedOperationId: String? = null
    ): DhikrVisibilityUndoResult? {
        require(nowEpochMillis >= 0) { "Undo timestamp must be non-negative" }
        val index = history.indexOfLast { it.undoneAtEpochMillis == null }
        if (index < 0) return null
        val operation = history[index]
        if (expectedOperationId != null && operation.id != expectedOperationId) return null

        val reversed = operation.copy(
            undoneAtEpochMillis = maxOf(nowEpochMillis, operation.occurredAtEpochMillis)
        )
        val updated = history.toMutableList().also { it[index] = reversed }.toList()
        return DhikrVisibilityUndoResult(
            history = updated,
            command = DhikrVisibilityUndoCommand(
                sourceOperationId = operation.id,
                collectionId = operation.collectionId,
                placementIds = operation.placementIds,
                scopeKey = operation.scopeKey,
                restoreHiddenPlacementIds = operation.previouslyHiddenPlacementIds,
                restoreDismissedPlacementIds = operation.previouslyDismissedPlacementIds
            )
        )
    }
}
