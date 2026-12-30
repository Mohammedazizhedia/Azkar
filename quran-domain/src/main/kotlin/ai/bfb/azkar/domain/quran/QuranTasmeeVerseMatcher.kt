package ai.bfb.azkar.domain.quran

/**
 * Conservative locator for ASR transcripts. It searches canonical Quran text
 * supplied by the caller; it never synthesizes or edits an ayah.
 *
 * A short/ambiguous fragment deliberately returns no match.
 */
class QuranTasmeeVerseMatcher(
    private val minimumWords: Int = 3,
    private val minimumSimilarity: Double = 0.84,
    private val minimumMargin: Double = 0.08
) {
    data class VerseText(val surah: Int, val ayah: Int, val canonicalText: String)
    data class Match(
        val surah: Int,
        val ayah: Int,
        val canonicalText: String,
        val similarity: Double,
        val margin: Double,
        /** Zero-based word offset within the canonical ayah where this fragment begins. */
        val wordStartIndex: Int
    )

    init {
        require(minimumWords >= 1)
        require(minimumSimilarity in 0.0..1.0)
        require(minimumMargin in 0.0..1.0)
    }

    fun locate(recognizedText: String, verses: List<VerseText>): Match? {
        val heard = QuranTasmeeArabicNormalizer.normalize(recognizedText)
            .split(WHITESPACE).filter(String::isNotBlank)
        if (heard.size < minimumWords || verses.isEmpty()) return null

        val candidates = verses.mapNotNull { verse ->
            val expected = QuranTasmeeArabicNormalizer.normalize(verse.canonicalText)
                .split(WHITESPACE).filter(String::isNotBlank)
            if (expected.isEmpty()) return@mapNotNull null
            val fragment = bestFragmentSimilarity(heard, expected)
            Candidate(verse, fragment.similarity, fragment.wordStartIndex, fragment.ambiguousStart)
        }.sortedByDescending(Candidate::similarity)

        val best = candidates.firstOrNull() ?: return null
        val second = candidates.getOrNull(1)?.similarity ?: 0.0
        val margin = best.similarity - second
        if (best.similarity < minimumSimilarity || margin < minimumMargin || best.ambiguousStart) return null
        return Match(
            surah = best.verse.surah,
            ayah = best.verse.ayah,
            canonicalText = best.verse.canonicalText,
            similarity = best.similarity,
            margin = margin,
            wordStartIndex = best.wordStartIndex
        )
    }

    private fun bestFragmentSimilarity(heard: List<String>, expected: List<String>): FragmentResult {
        val minWindow = (heard.size - 2).coerceAtLeast(1)
        val maxWindow = (heard.size + 2).coerceAtMost(expected.size)
        if (minWindow > maxWindow) return FragmentResult(0.0, 0, false)
        var best = 0.0
        var bestStart = 0
        var ambiguousStart = false
        for (windowSize in minWindow..maxWindow) {
            if (windowSize > expected.size) continue
            for (start in 0..(expected.size - windowSize)) {
                val window = expected.subList(start, start + windowSize)
                val distance = levenshtein(heard, window)
                val denominator = maxOf(heard.size, window.size)
                val score = if (denominator == 0) 0.0 else 1.0 - distance.toDouble() / denominator
                when {
                    score > best + SCORE_EPSILON -> {
                        best = score
                        bestStart = start
                        ambiguousStart = false
                    }
                    kotlin.math.abs(score - best) <= SCORE_EPSILON && score > 0.0 && start != bestStart -> {
                        ambiguousStart = true
                    }
                }
            }
        }
        return FragmentResult(best, bestStart, ambiguousStart)
    }

    private fun levenshtein(left: List<String>, right: List<String>): Int {
        var previous = IntArray(right.size + 1) { it }
        for (i in left.indices) {
            val current = IntArray(right.size + 1)
            current[0] = i + 1
            for (j in right.indices) {
                val substitution = previous[j] + if (left[i] == right[j]) 0 else 1
                current[j + 1] = minOf(
                    substitution,
                    previous[j + 1] + 1,
                    current[j] + 1
                )
            }
            previous = current
        }
        return previous[right.size]
    }

    private data class Candidate(
        val verse: VerseText,
        val similarity: Double,
        val wordStartIndex: Int,
        val ambiguousStart: Boolean
    )
    private data class FragmentResult(
        val similarity: Double,
        val wordStartIndex: Int,
        val ambiguousStart: Boolean
    )

    private companion object {
        const val SCORE_EPSILON = 1e-9
        val WHITESPACE = Regex("\\s+")
    }
}
