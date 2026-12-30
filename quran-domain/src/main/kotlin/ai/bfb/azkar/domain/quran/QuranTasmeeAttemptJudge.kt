package ai.bfb.azkar.domain.quran

/**
 * Conservative word-level feedback for one selected canonical passage.
 *
 * Exact normalized matches are marked correct. Substitutions are uncertain
 * until acoustic confidence is calibrated; they are never silently declared
 * wrong. Omissions are counted only before the last word the reciter reached.
 */
class QuranTasmeeAttemptJudge {
    enum class Status { CORRECT, APPARENT_OMISSION, APPARENT_INSERTION, UNCERTAIN, UNATTEMPTED }
    enum class Operation { MATCH, SUBSTITUTE, OMIT, INSERT, NOT_ATTEMPTED }

    data class WordFeedback(
        val expectedIndex: Int?,
        val recognizedIndex: Int?,
        val expectedWord: String?,
        val recognizedWord: String?,
        val operation: Operation,
        val status: Status
    )

    data class Result(
        val words: List<WordFeedback>,
        val correct: Int,
        val omissions: Int,
        val insertions: Int,
        val uncertain: Int,
        val unattempted: Int,
        /** Accuracy over words reached by the reciter; null while any word is uncertain. */
        val scorePercent: Int?,
        /** Accuracy over the complete selected passage; unattempted tail is included. */
        val overallPercent: Int?
    )

    fun judge(
        expectedText: String,
        recognizedText: String,
        startExpectedWordIndex: Int = 0
    ): Result {
        val expected = words(expectedText)
        require(startExpectedWordIndex in 0..expected.size)
        val heard = words(recognizedText)
        if (expected.isEmpty()) return Result(emptyList(), 0, 0, 0, 0, 0, null, null)
        if (heard.isEmpty()) {
            val untouched = expected.mapIndexed { index, word ->
                WordFeedback(index, null, word, null, Operation.NOT_ATTEMPTED, Status.UNATTEMPTED)
            }
            return Result(untouched, 0, 0, 0, 0, expected.size, null, null)
        }

        val expectedSuffix = expected.drop(startExpectedWordIndex)
        val alignment = align(expectedSuffix, heard)
        val lastAttempted = alignment.asSequence()
            .filter { it.operation == Operation.MATCH || it.operation == Operation.SUBSTITUTE }
            .mapNotNull(Alignment::expectedIndex)
            .maxOrNull() ?: -1

        var correct = 0
        var omissions = 0
        var insertions = 0
        var uncertain = 0
        var unattempted = 0
        val prefixFeedback = expected.take(startExpectedWordIndex).mapIndexed { index, word ->
            unattempted++
            WordFeedback(index, null, word, null, Operation.NOT_ATTEMPTED, Status.UNATTEMPTED)
        }
        val alignedFeedback = alignment.map { item ->
            val expectedIndex = item.expectedIndex?.plus(startExpectedWordIndex)
            val relativeExpectedIndex = item.expectedIndex
            val heardIndex = item.recognizedIndex
            when (item.operation) {
                Operation.MATCH -> {
                    correct++
                    WordFeedback(expectedIndex, heardIndex, expected[expectedIndex!!], heard[heardIndex!!],
                        Operation.MATCH, Status.CORRECT)
                }
                Operation.SUBSTITUTE -> {
                    uncertain++
                    WordFeedback(expectedIndex, heardIndex, expected[expectedIndex!!], heard[heardIndex!!],
                        Operation.SUBSTITUTE, Status.UNCERTAIN)
                }
                Operation.OMIT -> if (relativeExpectedIndex!! <= lastAttempted) {
                    omissions++
                    WordFeedback(expectedIndex, null, expected[expectedIndex!!], null,
                        Operation.OMIT, Status.APPARENT_OMISSION)
                } else {
                    unattempted++
                    WordFeedback(expectedIndex, null, expected[expectedIndex!!], null,
                        Operation.NOT_ATTEMPTED, Status.UNATTEMPTED)
                }
                Operation.INSERT -> {
                    insertions++
                    WordFeedback(null, heardIndex, null, heard[heardIndex!!],
                        Operation.INSERT, Status.APPARENT_INSERTION)
                }
                Operation.NOT_ATTEMPTED -> error("Alignment must not contain NOT_ATTEMPTED")
            }
        }
        val scoreDenominator = correct + omissions + insertions
        val score = if (uncertain == 0 && scoreDenominator > 0) {
            (100.0 * correct / scoreDenominator).toInt()
        } else null
        val overallDenominator = expected.size + insertions
        val overall = if (uncertain == 0 && overallDenominator > 0) {
            (100.0 * correct / overallDenominator).toInt()
        } else null
        return Result(prefixFeedback + alignedFeedback, correct, omissions, insertions, uncertain, unattempted, score, overall)
    }

    private fun words(text: String): List<String> =
        QuranTasmeeArabicNormalizer.normalize(text).split(WHITESPACE).filter(String::isNotBlank)

    private fun align(expected: List<String>, heard: List<String>): List<Alignment> {
        val rows = expected.size + 1
        val columns = heard.size + 1
        val cost = Array(rows) { IntArray(columns) }
        val back = Array(rows) { Array(columns) { Operation.MATCH } }
        for (i in 1 until rows) {
            cost[i][0] = i
            back[i][0] = Operation.OMIT
        }
        for (j in 1 until columns) {
            cost[0][j] = j
            back[0][j] = Operation.INSERT
        }
        for (i in 1 until rows) {
            for (j in 1 until columns) {
                val equal = expected[i - 1] == heard[j - 1]
                val diagonal = cost[i - 1][j - 1] + if (equal) 0 else 1
                val omit = cost[i - 1][j] + 1
                val insert = cost[i][j - 1] + 1
                val best = minOf(diagonal, omit, insert)
                cost[i][j] = best
                back[i][j] = when {
                    diagonal == best && equal -> Operation.MATCH
                    diagonal == best -> Operation.SUBSTITUTE
                    omit == best -> Operation.OMIT
                    else -> Operation.INSERT
                }
            }
        }
        val reversed = ArrayList<Alignment>()
        var i = expected.size
        var j = heard.size
        while (i > 0 || j > 0) {
            when (back[i][j]) {
                Operation.MATCH, Operation.SUBSTITUTE -> {
                    reversed += Alignment(i - 1, j - 1, back[i][j])
                    i--
                    j--
                }
                Operation.OMIT -> {
                    reversed += Alignment(i - 1, null, Operation.OMIT)
                    i--
                }
                Operation.INSERT -> {
                    reversed += Alignment(null, j - 1, Operation.INSERT)
                    j--
                }
                Operation.NOT_ATTEMPTED -> error("Unexpected alignment operation")
            }
        }
        return reversed.asReversed()
    }

    private data class Alignment(
        val expectedIndex: Int?,
        val recognizedIndex: Int?,
        val operation: Operation
    )

    private companion object {
        val WHITESPACE = Regex("\\s+")
    }
}
