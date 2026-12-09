package ai.bfb.azkar

import java.util.UUID

/**
 * One completed dhikr action that can be reversed while the current reading
 * list remains open. This is session UI state; the durable counter and event
 * history are updated by the caller when an entry is consumed.
 */
internal data class DhikrCompletionUndo(
    val dhikrId: String,
    val previousCount: Int,
    val target: Int,
    val eventId: String = UUID.randomUUID().toString()
) {
    init {
        require(dhikrId.isNotBlank())
        require(previousCount >= 0)
        require(target >= 1)
        require(eventId.isNotBlank())
    }
}

internal fun pushDhikrCompletionUndo(
    history: List<DhikrCompletionUndo>,
    entry: DhikrCompletionUndo,
    maxEntries: Int = 100
): List<DhikrCompletionUndo> {
    require(maxEntries >= 1)
    return (history + entry).takeLast(maxEntries)
}

internal fun popDhikrCompletionUndo(
    history: List<DhikrCompletionUndo>
): Pair<DhikrCompletionUndo?, List<DhikrCompletionUndo>> =
    history.lastOrNull()?.let { it to history.dropLast(1) } ?: (null to history)


/** Returns the visible canonical members of a plan session without mutating global visibility. */
internal fun visibleDhikrSessionIds(
    sessionIds: List<String>,
    hiddenIds: Set<String>,
    dismissedIds: Set<String>,
    showCompleted: Boolean
): List<String> = if (showCompleted) sessionIds else
    sessionIds.filterNot { it in hiddenIds || it in dismissedIds }
