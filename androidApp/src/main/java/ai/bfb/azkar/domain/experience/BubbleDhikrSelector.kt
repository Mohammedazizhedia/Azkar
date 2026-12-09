package ai.bfb.azkar.domain.experience

/** Immutable source-backed item used by both bubble renderers. */
data class BubbleDhikrCandidate(
    val id: String,
    val text: String
) {
    init {
        require(id.isNotBlank()) { "A bubble dhikr needs a stable source ID" }
        require(text.isNotBlank()) { "A bubble dhikr must contain its full source text" }
    }
}

/**
 * Advances through the currently eligible, source-backed dhikr list.
 * Selection is anchored to stable IDs, not list positions; with more than
 * one candidate the next item can never be the current item.
 */
object BubbleDhikrSelector {
    fun next(
        currentId: String?,
        candidates: List<BubbleDhikrCandidate>
    ): BubbleDhikrCandidate? {
        if (candidates.isEmpty()) return null
        if (candidates.size == 1) return candidates.first()

        val currentIndex = candidates.indexOfFirst { it.id == currentId }
        val nextIndex = if (currentIndex < 0) 0 else (currentIndex + 1) % candidates.size
        return candidates[nextIndex]
    }
}
