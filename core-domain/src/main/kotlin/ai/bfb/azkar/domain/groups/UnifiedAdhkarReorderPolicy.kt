package ai.bfb.azkar.domain.groups

/**
 * Shared, UI-independent reorder rules used by every Adhkar surface.
 *
 * UI code supplies stable IDs and a scope ID; this policy never infers parentage
 * from list position or display labels.
 */
object UnifiedAdhkarReorderPolicy {
    /**
     * Moves [sourceId] to the target slot. The target remains a sibling and is
     * positioned before or after the source according to the requested intent.
     */
    fun moveWithinScope(
        orderedIds: List<String>,
        sourceId: String,
        targetId: String,
        placeAfterTarget: Boolean = false
    ): List<String> {
        require(orderedIds.all { it.isNotBlank() }) { "Reorder IDs must be nonblank" }
        require(orderedIds.distinct().size == orderedIds.size) { "Reorder IDs must be unique" }
        require(sourceId in orderedIds) { "Source item is not in the current order" }
        require(targetId in orderedIds) { "Target item is not in the current order" }
        if (sourceId == targetId) return orderedIds

        val result = orderedIds.toMutableList()
        result.remove(sourceId)
        val targetIndex = result.indexOf(targetId)
        require(targetIndex >= 0) { "Target item disappeared during reorder" }
        result.add(targetIndex + if (placeAfterTarget) 1 else 0, sourceId)
        return result
    }

    /**
     * Moves a contiguous logical block before a target while preserving the
     * relative order of both the block and all untouched entries.
     */
    fun moveBlockBefore(
        orderedIds: List<String>,
        movingIds: List<String>,
        targetId: String
    ): List<String> {
        require(orderedIds.distinct().size == orderedIds.size) { "Order IDs must be unique" }
        require(movingIds.isNotEmpty() && movingIds.distinct().size == movingIds.size) {
            "Moving block must contain unique IDs"
        }
        require(movingIds.all { it in orderedIds }) { "Every moving item must exist in the current order" }
        require(targetId in orderedIds && targetId !in movingIds) {
            "Target must exist outside the moving block"
        }
        val movingSet = movingIds.toSet()
        val remaining = orderedIds.filterNot { it in movingSet }.toMutableList()
        val targetIndex = remaining.indexOf(targetId)
        require(targetIndex >= 0) { "Target item disappeared during block reorder" }
        remaining.addAll(targetIndex, orderedIds.filter { it in movingSet })
        return remaining
    }

    /** Rejects cross-parent drops before any persistence adapter is invoked. */
    fun requireSameScope(
        sourceId: String,
        targetId: String,
        scopeByItemId: Map<String, String>
    ) {
        require(sourceId in scopeByItemId && targetId in scopeByItemId) {
            "Both reorder items must have a known sibling scope"
        }
        require(scopeByItemId.getValue(sourceId) == scopeByItemId.getValue(targetId)) {
            "Items from different sibling scopes cannot be reordered"
        }
    }

    /**
     * Reorders only visible IDs while preserving hidden/unrepresented entries
     * in their existing slots. Newly supplied IDs are appended once.
     */
    fun mergeVisibleOrder(
        existingOrder: List<String>,
        reorderedVisibleIds: List<String>
    ): List<String> {
        require(existingOrder.all { it.isNotBlank() } && reorderedVisibleIds.all { it.isNotBlank() }) {
            "Order IDs must be nonblank"
        }
        val requested = reorderedVisibleIds.distinct()
        val moving = requested.toSet()
        val iterator = requested.iterator()
        val merged = existingOrder.map { id ->
            if (id in moving && iterator.hasNext()) iterator.next() else id
        }.toMutableList()
        while (iterator.hasNext()) merged.add(iterator.next())
        return merged
    }

    /** Validates a full sibling replacement before the repository is mutated. */
    fun requireExactMembership(existingIds: List<String>, requestedIds: List<String>) {
        require(existingIds.distinct().size == existingIds.size) { "Existing sibling IDs must be unique" }
        require(requestedIds.size == existingIds.size && requestedIds.toSet() == existingIds.toSet()) {
            "Reorder must include every sibling exactly once"
        }
    }
}
