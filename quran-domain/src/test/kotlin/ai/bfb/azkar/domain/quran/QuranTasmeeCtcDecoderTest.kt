package ai.bfb.azkar.domain.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranTasmeeCtcDecoderTest {
    @Test
    fun collapsesAdjacentTokensButKeepsTokensSeparatedByBlank() {
        val decoder = QuranTasmeeCtcDecoder(
            vocabulary = mapOf(0 to "▁قل", 1 to "▁هو", 2 to "<blank>"),
            blankId = 2
        )
        val scores = frames(0, 0, 2, 0, 1, 1)

        val result = decoder.decode(scores, timeSteps = 6, vocabularySize = 3)

        assertEquals(listOf(0, 0, 1), result.tokenIds)
        assertEquals("قل قل هو", result.text)
        assertEquals(result.text, result.rawPhonemes)
    }

    @Test
    fun normalizesSentencePieceWordsAndDropsUnknownTokens() {
        val decoder = QuranTasmeeCtcDecoder(
            vocabulary = mapOf(0 to "▁", 1 to "<unk>", 2 to "الله", 3 to "<blank>"),
            blankId = 3
        )

        assertEquals("الله", decoder.tokenIdsToText(listOf(0, 1, 2, 3)))
    }

    @Test
    fun reportsWordEndTokenOffsets() {
        val decoder = QuranTasmeeCtcDecoder(
            vocabulary = mapOf(
                0 to "▁بسم",
                1 to "▁الله",
                2 to "▁الرحمن",
                3 to "<blank>"
            ),
            blankId = 3
        )

        assertEquals(listOf(1, 2, 3), decoder.tokenIdsToWordEnds(listOf(0, 1, 2)))
    }

    @Test
    fun usesHighestScoringTokenAndStableFirstIndexForTies() {
        val decoder = QuranTasmeeCtcDecoder(
            vocabulary = mapOf(0 to "▁أ", 1 to "▁ب", 2 to "<blank>"),
            blankId = 2
        )

        val result = decoder.decode(
            floatArrayOf(0f, 0f, -1f, -4f, 2f, -3f),
            timeSteps = 2,
            vocabularySize = 3
        )

        assertEquals(listOf(0, 1), result.tokenIds)
        assertEquals("أ ب", result.text)
    }

    @Test
    fun returnsEmptyResultForZeroFrames() {
        val decoder = QuranTasmeeCtcDecoder(mapOf(0 to "▁قل", 1 to "<blank>"), blankId = 1)

        val result = decoder.decode(floatArrayOf(), timeSteps = 0, vocabularySize = 2)

        assertEquals("", result.text)
        assertEquals(emptyList<Int>(), result.tokenIds)
    }

    @Test
    fun rejectsInvalidTensorDimensionsAndNonFiniteFrames() {
        val decoder = QuranTasmeeCtcDecoder(mapOf(0 to "▁قل", 1 to "<blank>"), blankId = 1)

        assertThrows(IllegalArgumentException::class.java) {
            decoder.decode(floatArrayOf(0f), timeSteps = 1, vocabularySize = 2)
        }
        assertThrows(IllegalArgumentException::class.java) {
            decoder.decode(floatArrayOf(Float.NaN, Float.NEGATIVE_INFINITY), timeSteps = 1, vocabularySize = 2)
        }
    }

    @Test
    fun normalizesArabicForMatchingWithoutChangingTheCallerText() {
        val original = "\uFEFFأَإِآٱ ة ىـ"
        val normalized = QuranTasmeeArabicNormalizer.normalize(original)

        assertEquals("اااا ه ي", normalized)
        assertEquals("\uFEFFأَإِآٱ ة ىـ", original)
    }


    @Test
    fun defaultsToThePinnedModelBlankIdEvenWhenVocabularyOmitsIt() {
        val decoder = QuranTasmeeCtcDecoder(mapOf(0 to "▁قل", 1023 to "▁هو"))

        assertEquals(1024, decoder.blankId)
        assertEquals("قل", decoder.tokenIdsToText(listOf(0, 1024)))
    }

    private fun frames(vararg winners: Int): FloatArray =
        winners.flatMap { winner ->
            List(3) { index -> if (index == winner) 0f else -10f }
        }.toFloatArray()
}
