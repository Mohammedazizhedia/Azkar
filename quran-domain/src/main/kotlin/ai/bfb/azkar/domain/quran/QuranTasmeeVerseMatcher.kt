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

    /** A conservative transcript match that may cross consecutive ayah boundaries. */
    data class SpanMatch(
        val startSurah: Int,
        val startAyah: Int,
        val endSurah: Int,
        val endAyah: Int,
        val canonicalText: String,
        val similarity: Double,
        val margin: Double,
        /** Zero-based offset in the ayah where the recognized fragment begins. */
        val wordStartIndex: Int,
        /** Zero-based offset in the ayah where the recognized fragment ends, inclusive. */
        val wordEndIndex: Int,
        /** Start offset in the concatenated canonical span, for word-judge alignment. */
        val passageWordStartIndex: Int,
        /** Inclusive end offset in the concatenated canonical span. */
        val passageWordEndIndex: Int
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

    /**
     * Locates a fragment that may span consecutive ayahs in one surah.
     *
     * Candidate retrieval is bounded: character n-gram overlap selects likely
     * seed ayahs, then at most [maxSpan] adjacent ayahs are evaluated. A result
     * is returned only when its starting ayah/word position is distinct from
     * the runner-up. Cross-surah spans are intentionally not guessed.
     */
    fun locateConsecutive(
        recognizedText: String,
        verses: List<VerseText>,
        maxSpan: Int = 6,
        seedLimit: Int = 128
    ): SpanMatch? {
        require(maxSpan in 2..8)
        require(seedLimit in 16..512)
        val heard = QuranTasmeeArabicNormalizer.normalize(recognizedText)
            .split(WHITESPACE).filter(String::isNotBlank)
        if (heard.size < minimumWords || verses.size < 2) return null

        val ordered = verses.sortedWith(compareBy<VerseText> { it.surah }.thenBy { it.ayah })
        val queryCompact = heard.joinToString("")
        val queryBigrams = ngrams(queryCompact, 2)
        val queryTrigrams = ngrams(queryCompact, 3)
        val seeds = ordered.mapIndexedNotNull { index, verse ->
            val compact = QuranTasmeeArabicNormalizer.normalize(verse.canonicalText)
                .replace(WHITESPACE, "")
            if (compact.length < 2) return@mapIndexedNotNull null
            val bigramOverlap = queryBigrams.intersect(ngrams(compact, 2)).size
            val trigramOverlap = queryTrigrams.intersect(ngrams(compact, 3)).size
            val score = bigramOverlap + 0.48 * trigramOverlap
            if (score <= 0.0) null else index to score
        }.sortedByDescending { it.second }.take(seedLimit).map { it.first }

        val startIndices = linkedSetOf<Int>()
        seeds.forEach { seed ->
            for (offset in 0 until maxSpan) {
                val start = seed - offset
                if (start >= 0) startIndices += start
            }
        }

        val candidates = ArrayList<SpanCandidate>()
        for (start in startIndices) {
            val chunk = ArrayList<VerseText>()
            for (end in start until minOf(ordered.size, start + maxSpan)) {
                val verse = ordered[end]
                if (chunk.isNotEmpty()) {
                    val previous = chunk.last()
                    if (verse.surah != previous.surah || verse.ayah != previous.ayah + 1) break
                }
                chunk += verse
                if (chunk.size < 2) continue

                val expected = ArrayList<String>()
                val owners = ArrayList<Triple<Int, Int, Int>>()
                chunk.forEach { item ->
                    val words = QuranTasmeeArabicNormalizer.normalize(item.canonicalText)
                        .split(WHITESPACE).filter(String::isNotBlank)
                    words.forEachIndexed { wordIndex, word ->
                        expected += word
                        owners += Triple(item.surah, item.ayah, wordIndex)
                    }
                }
                if (expected.isEmpty()) continue
                val fragment = bestFragmentSimilarity(heard, expected)
                if (fragment.similarity < minimumSimilarity || fragment.wordCount <= 0) continue
                val firstOwner = owners.getOrNull(fragment.wordStartIndex) ?: continue
                val lastOwner = owners.getOrNull(fragment.wordStartIndex + fragment.wordCount - 1) ?: continue
                candidates += SpanCandidate(
                    startSurah = firstOwner.first,
                    startAyah = firstOwner.second,
                    endSurah = lastOwner.first,
                    endAyah = lastOwner.second,
                    wordStartIndex = firstOwner.third,
                    wordEndIndex = lastOwner.third,
                    passageWordStartIndex = fragment.wordStartIndex,
                    passageWordEndIndex = fragment.wordStartIndex + fragment.wordCount - 1,
                    canonicalText = chunk.joinToString(" ") { it.canonicalText },
                    similarity = fragment.similarity,
                    ambiguousStart = fragment.ambiguousStart
                )
            }
        }

        if (candidates.isEmpty()) return null
        // Multiple candidate windows that identify the same starting word are
        // one answer, not artificial competitors against one another.
        val distinctStarts = candidates
            .groupBy { Triple(it.startSurah, it.startAyah, it.wordStartIndex) }
            .values.map { group -> group.maxBy { it.similarity } }
            .sortedByDescending { it.similarity }
        val best = distinctStarts.first()
        val second = distinctStarts.getOrNull(1)?.similarity ?: 0.0
        val margin = best.similarity - second
        if (best.ambiguousStart || margin < minimumMargin) return null
        return SpanMatch(
            startSurah = best.startSurah,
            startAyah = best.startAyah,
            endSurah = best.endSurah,
            endAyah = best.endAyah,
            canonicalText = best.canonicalText,
            similarity = best.similarity,
            margin = margin,
            wordStartIndex = best.wordStartIndex,
            wordEndIndex = best.wordEndIndex,
            passageWordStartIndex = best.passageWordStartIndex,
            passageWordEndIndex = best.passageWordEndIndex
        )
    }

    private fun ngrams(value: String, size: Int): Set<String> =
        if (value.length < size) emptySet()
        else (0..value.length - size).mapTo(linkedSetOf()) { value.substring(it, it + size) }

    private data class SpanCandidate(
        val startSurah: Int,
        val startAyah: Int,
        val endSurah: Int,
        val endAyah: Int,
        val wordStartIndex: Int,
        val wordEndIndex: Int,
        val passageWordStartIndex: Int,
        val passageWordEndIndex: Int,
        val canonicalText: String,
        val similarity: Double,
        val ambiguousStart: Boolean
    )

    private fun bestFragmentSimilarity(heard: List<String>, expected: List<String>): FragmentResult {
        val minWindow = (heard.size - 2).coerceAtLeast(1)
        val maxWindow = (heard.size + 2).coerceAtMost(expected.size)
        if (minWindow > maxWindow) return FragmentResult(0.0, 0, 0, false)
        var best = 0.0
        var bestStart = 0
        var bestWindowSize = 0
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
                        bestWindowSize = windowSize
                        ambiguousStart = false
                    }
                    kotlin.math.abs(score - best) <= SCORE_EPSILON && score > 0.0 && start != bestStart -> {
                        ambiguousStart = true
                    }
                }
            }
        }
        return FragmentResult(best, bestStart, bestWindowSize, ambiguousStart)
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
        val wordCount: Int,
        val ambiguousStart: Boolean
    )

    private companion object {
        const val SCORE_EPSILON = 1e-9
        val WHITESPACE = Regex("\\s+")
    }
}
