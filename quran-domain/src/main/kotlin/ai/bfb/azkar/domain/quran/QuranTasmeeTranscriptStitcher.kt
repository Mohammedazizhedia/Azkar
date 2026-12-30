package ai.bfb.azkar.domain.quran

/** Merge duplicated words at overlapping ASR-window boundaries without inventing text. */
object QuranTasmeeTranscriptStitcher {
    private const val WORD_SIMILARITY_THRESHOLD = 0.8
    private const val MAX_OVERLAP_WORDS = 30
    private const val MIN_OVERLAP_AGREEMENT = 0.6

    fun stitch(chunks: List<String>): String {
        val nonEmpty = chunks.map(String::trim).filter(String::isNotEmpty)
        if (nonEmpty.isEmpty()) return ""
        var merged = nonEmpty.first().split(WHITESPACE)
        for (chunk in nonEmpty.drop(1)) {
            merged = merge(merged, chunk.split(WHITESPACE))
        }
        return merged.joinToString(" ")
    }

    fun merge(previous: List<String>, next: List<String>): List<String> {
        if (previous.isEmpty()) return next.toList()
        if (next.isEmpty()) return previous.toList()
        val maxOverlap = minOf(previous.size, next.size, MAX_OVERLAP_WORDS)
        var bestOverlap = 0
        var bestMatched = 0
        for (overlap in 1..maxOverlap) {
            var matched = 0
            for (index in 0 until overlap) {
                if (wordsClose(
                    QuranTasmeeArabicNormalizer.normalize(previous[previous.size - overlap + index]),
                    QuranTasmeeArabicNormalizer.normalize(next[index])
                )) matched++
            }
            if (matched >= kotlin.math.ceil(overlap * MIN_OVERLAP_AGREEMENT).toInt() &&
                matched >= bestMatched
            ) {
                bestMatched = matched
                bestOverlap = overlap
            }
        }
        return previous + next.drop(bestOverlap)
    }

    private fun wordsClose(left: String, right: String): Boolean {
        if (left == right) return true
        if (left.isEmpty() || right.isEmpty()) return false
        val shorter = if (left.length <= right.length) left else right
        val longer = if (left.length <= right.length) right else left
        var previous = IntArray(longer.length + 1) { it }
        for (i in shorter.indices) {
            val current = IntArray(longer.length + 1)
            current[0] = i + 1
            for (j in longer.indices) {
                current[j + 1] = minOf(
                    previous[j] + if (shorter[i] == longer[j]) 0 else 1,
                    previous[j + 1] + 1,
                    current[j] + 1
                )
            }
            previous = current
        }
        val similarity = 1.0 - previous[longer.length].toDouble() / maxOf(left.length, right.length)
        return similarity >= WORD_SIMILARITY_THRESHOLD
    }

    private val WHITESPACE = Regex("\\s+")
}
