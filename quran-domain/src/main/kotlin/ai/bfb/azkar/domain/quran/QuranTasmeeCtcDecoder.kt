package ai.bfb.azkar.domain.quran

/**
 * Arabic text normalization used only to compare ASR output with canonical text.
 * It never changes the Quran text stored or displayed by the reader.
 */
object QuranTasmeeArabicNormalizer {
    private val letterFolds = mapOf(
        '\u0623' to '\u0627', // alef with hamza above
        '\u0625' to '\u0627', // alef with hamza below
        '\u0622' to '\u0627', // alef madda
        '\u0671' to '\u0627', // alef wasla
        '\u0629' to '\u0647', // ta marbuta
        '\u0649' to '\u064A'  // alef maqsura
    )

    fun normalize(text: String): String = buildString(text.length) {
        text.forEach { character ->
            if (character == '\uFEFF' || isQuranicMark(character)) return@forEach
            append(letterFolds[character] ?: character)
        }
    }.trim().split(Regex("\\s+")).filter(String::isNotEmpty).joinToString(" ")

    private fun isQuranicMark(character: Char): Boolean =
        character in '\u0610'..'\u061A' ||
            character in '\u064B'..'\u065F' ||
            character == '\u0670' ||
            character in '\u06D6'..'\u06ED' ||
            character == '\u0640'
}

/** Output of the SentencePiece/CTC greedy decoder. */
data class QuranTasmeeCtcResult(
    val text: String,
    val rawPhonemes: String,
    val tokenIds: List<Int>
)

/**
 * Greedy CTC decoder for the pinned SentencePiece vocabulary.
 *
 * Input is the model's row-major [timeSteps, vocabularySize] log-probability
 * matrix. Consecutive token IDs collapse; blank frames separate repeated tokens.
 */
class QuranTasmeeCtcDecoder(
    vocabulary: Map<Int, String>,
    blankId: Int? = null
) {
    private val vocabulary = vocabulary.toMap()
    val blankId: Int = blankId ?: (vocabulary.keys.maxOrNull() ?: 1024)

    init {
        require(this.vocabulary.isNotEmpty()) { "ASR vocabulary must not be empty." }
        require(this.vocabulary.keys.all { it >= 0 }) { "ASR token IDs must be non-negative." }
        require(this.blankId >= 0) { "CTC blank ID must be non-negative." }
    }

    fun decode(logProbabilities: FloatArray, timeSteps: Int, vocabularySize: Int): QuranTasmeeCtcResult {
        require(timeSteps >= 0) { "Time-step count must be non-negative." }
        require(vocabularySize > 0) { "Vocabulary size must be positive." }
        require(blankId < vocabularySize) { "CTC blank ID is outside the model output vocabulary." }
        require(logProbabilities.size.toLong() == timeSteps.toLong() * vocabularySize.toLong()) {
            "Log-probability buffer size does not match its declared dimensions."
        }
        if (timeSteps == 0) return result(emptyList())

        val decodedIds = ArrayList<Int>(timeSteps)
        var previous = -1
        for (time in 0 until timeSteps) {
            val offset = time * vocabularySize
            var bestIndex = -1
            var bestValue = Float.NEGATIVE_INFINITY
            for (token in 0 until vocabularySize) {
                val value = logProbabilities[offset + token]
                if (value.isFinite() && value > bestValue) {
                    bestValue = value
                    bestIndex = token
                }
            }
            require(bestIndex >= 0) { "Model output contains a frame with no finite scores." }
            if (bestIndex != previous && bestIndex != blankId) decodedIds += bestIndex
            previous = bestIndex
        }
        return result(decodedIds)
    }

    fun tokenIdsToText(tokenIds: List<Int>): String {
        val joined = tokenIds.asSequence()
            .filter { it != blankId }
            .mapNotNull { vocabulary[it] }
            .filter { it.isNotEmpty() && it != "<unk>" && it != "<blank>" }
            .joinToString("")
            .replace(WORD_PREFIX, " ")
        return QuranTasmeeArabicNormalizer.normalize(joined)
    }

    fun tokenIdsToRawTokens(tokenIds: List<Int>): List<String> =
        tokenIds.asSequence()
            .filter { it != blankId }
            .mapNotNull { vocabulary[it] }
            .filter { it.isNotEmpty() && it != "<unk>" }
            .toList()

    fun tokenIdsToWordEnds(tokenIds: List<Int>): List<Int> {
        val tokens = tokenIdsToRawTokens(tokenIds)
        val ends = ArrayList<Int>()
        var inWord = false
        tokens.forEachIndexed { index, token ->
            if (token == WORD_PREFIX || token.startsWith(WORD_PREFIX)) {
                if (inWord) ends += index
                inWord = token != WORD_PREFIX
            } else {
                inWord = true
            }
        }
        if (inWord) ends += tokens.size
        return ends.distinct().filterIndexed { index, end -> index == 0 || end > ends[index - 1] }
    }

    private fun result(ids: List<Int>): QuranTasmeeCtcResult {
        val text = tokenIdsToText(ids)
        return QuranTasmeeCtcResult(text = text, rawPhonemes = text, tokenIds = ids)
    }

    private companion object {
        const val WORD_PREFIX = "▁"
    }
}
