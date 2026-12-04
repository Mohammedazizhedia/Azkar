package ai.bfb.azkar.domain.suggestions

import java.time.LocalTime

data class SmartDhikrCandidate(
    val id: String,
    val title: String,
    val categoryId: String,
    val currentCount: Int,
    val target: Int,
    val isFavorite: Boolean
)

object SmartDhikrSuggestionEngine {
    fun suggest(
        now: LocalTime,
        candidates: List<SmartDhikrCandidate>,
        maxResults: Int = 3
    ): List<SmartDhikrCandidate> {
        require(maxResults in 1..10)
        val incomplete = candidates.filter { it.currentCount < it.target.coerceAtLeast(1) }
        val pool = if (incomplete.isNotEmpty()) incomplete else candidates
        val preferredCategory = when (now) {
            in LocalTime.of(4, 0)..LocalTime.of(11, 59, 59) -> "morning"
            in LocalTime.of(15, 0)..LocalTime.of(22, 59, 59) -> "evening"
            else -> "general"
        }
        return pool.sortedWith(
            compareByDescending<SmartDhikrCandidate> { it.categoryId == preferredCategory }
                .thenByDescending { it.isFavorite }
                .thenBy { it.currentCount.toDouble() / it.target.coerceAtLeast(1) }
                .thenBy { it.title }
        ).take(maxResults)
    }
}
