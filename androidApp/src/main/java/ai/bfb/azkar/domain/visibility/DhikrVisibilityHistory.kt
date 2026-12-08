package ai.bfb.azkar.domain.visibility

import java.util.UUID

/** A durable, reversible user action that changes dhikr visibility only. */
enum class DhikrVisibilityOperationKind {
    HIDE,
    RESTORE,
    SHOW_ALL
}

enum class DhikrVisibilityState {
    HIDDEN,
    VISIBLE
}

data class DhikrVisibilityOperation(
    val id: String = UUID.randomUUID().toString(),
    val kind: DhikrVisibilityOperationKind,
    val collectionId: String,
    val placementIds: List<String>,
    val occurredAtEpochMillis: Long,
    val undoneAtEpochMillis: Long? = null
) {
    init {
        require(id.isNotBlank()) { "Operation id must not be blank" }
        require(collectionId.isNotBlank()) { "Collection id must not be blank" }
        require(placementIds.isNotEmpty()) { "An operation must affect at least one placement" }
        require(placementIds.all { it.isNotBlank() }) { "Placement ids must not be blank" }
        require(placementIds.distinct().size == placementIds.size) { "Placement ids must be unique" }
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
    val resultingState: DhikrVisibilityState
)

data class DhikrVisibilityUndoResult(
    val history: List<DhikrVisibilityOperation>,
    val command: DhikrVisibilityUndoCommand
)

/**
 * Pure history rules. This log never owns counters, content, favorites, notes,
 * plans, or trash; callers apply only the returned visibility command.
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

    /** Reverses the newest operation that has not already been reversed. */
    fun undoLatest(
        history: List<DhikrVisibilityOperation>,
        nowEpochMillis: Long
    ): DhikrVisibilityUndoResult? {
        require(nowEpochMillis >= 0) { "Undo timestamp must be non-negative" }
        val index = history.indexOfLast { it.undoneAtEpochMillis == null }
        if (index < 0) return null

        val operation = history[index]
        val reversed = operation.copy(undoneAtEpochMillis = maxOf(nowEpochMillis, operation.occurredAtEpochMillis))
        val updated = history.toMutableList().also { it[index] = reversed }.toList()
        val resultingState = when (operation.kind) {
            DhikrVisibilityOperationKind.HIDE -> DhikrVisibilityState.VISIBLE
            DhikrVisibilityOperationKind.RESTORE,
            DhikrVisibilityOperationKind.SHOW_ALL -> DhikrVisibilityState.HIDDEN
        }
        return DhikrVisibilityUndoResult(
            history = updated,
            command = DhikrVisibilityUndoCommand(
                sourceOperationId = operation.id,
                collectionId = operation.collectionId,
                placementIds = operation.placementIds,
                resultingState = resultingState
            )
        )
    }
}
