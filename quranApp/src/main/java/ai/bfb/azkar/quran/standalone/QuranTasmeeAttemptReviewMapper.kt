package ai.bfb.azkar.quran.standalone

import ai.bfb.azkar.domain.quran.QuranAyahReference
import ai.bfb.azkar.domain.quran.QuranTasmeeArabicNormalizer
import ai.bfb.azkar.domain.quran.QuranTasmeeAttempt
import ai.bfb.azkar.domain.quran.QuranTasmeeAttemptJudge
import ai.bfb.azkar.domain.quran.QuranTasmeeWordFeedback
import ai.bfb.azkar.domain.quran.QuranTasmeeWordStatus
import ai.bfb.azkar.domain.quran.TextComparisonStatus
import ai.bfb.azkar.quranws.QuranWsHafsTextSource

/** Maps recognition output to feedback against the reader's unchanged canonical Hafs text. */
object QuranTasmeeAttemptReviewMapper {
    fun apply(
        attempt: QuranTasmeeAttempt,
        recognition: QuranTasmeeAsrRecognitionService.RecognitionResult
    ): QuranTasmeeAttempt {
        val normalizedVerseTexts = attempt.references.map { reference ->
            QuranTasmeeArabicNormalizer.normalize(
                QuranWsHafsTextSource.ayahText(reference.surah, reference.ayah)
            )
        }
        val expectedWordsByVerse = normalizedVerseTexts.map { text ->
            text.split(WHITESPACE).filter(String::isNotBlank)
        }
        val expectedWords = expectedWordsByVerse.flatten()
        val expectedText = expectedWords.joinToString(" ")
        val match = recognition.match

        var scorePercent: Int? = null
        var overallPercent: Int? = null
        var feedback = emptyList<QuranTasmeeWordFeedback>()

        if (match != null && expectedWords.isNotEmpty()) {
            val startIndex = attempt.references.indexOfFirst {
                it.surah == match.startSurah && it.ayah == match.startAyah
            }
            val endIndex = attempt.references.indexOfLast {
                it.surah == match.endSurah && it.ayah == match.endAyah
            }
            if (startIndex >= 0 && endIndex >= startIndex &&
                attempt.references.subList(startIndex, endIndex + 1).map { it.surah to it.ayah } ==
                (match.startAyah..match.endAyah).map { match.startSurah to it }
            ) {
                val prefixWords = expectedWordsByVerse.take(startIndex).sumOf { it.size }
                val startVerseWordCount = expectedWordsByVerse[startIndex].size
                if (match.wordStartIndex in 0..startVerseWordCount) {
                    val judged = QuranTasmeeAttemptJudge().judge(
                        expectedText = expectedText,
                        recognizedText = recognition.transcript,
                        startExpectedWordIndex = prefixWords + match.wordStartIndex
                    )
                    scorePercent = judged.scorePercent
                    overallPercent = judged.overallPercent
                    val wordReferences = attempt.references.flatMapIndexed { index, reference ->
                        List(expectedWordsByVerse[index].size) { reference }
                    }
                    val insertionReference = attempt.references[startIndex]
                    feedback = judged.words.mapNotNull { word ->
                        val reference = word.expectedIndex?.let(wordReferences::getOrNull)
                            ?: insertionReference
                        val passageIndex = word.expectedIndex
                            ?: (expectedWords.size + (word.recognizedIndex ?: 0))
                        val status = when (word.status) {
                            QuranTasmeeAttemptJudge.Status.CORRECT -> QuranTasmeeWordStatus.CORRECT
                            QuranTasmeeAttemptJudge.Status.APPARENT_OMISSION -> QuranTasmeeWordStatus.APPARENT_OMISSION
                            QuranTasmeeAttemptJudge.Status.APPARENT_INSERTION -> QuranTasmeeWordStatus.APPARENT_INSERTION
                            QuranTasmeeAttemptJudge.Status.UNCERTAIN -> QuranTasmeeWordStatus.UNCERTAIN
                            QuranTasmeeAttemptJudge.Status.UNATTEMPTED -> QuranTasmeeWordStatus.UNATTEMPTED
                        }
                        if (word.expectedWord == null && word.recognizedWord == null) null
                        else QuranTasmeeWordFeedback(
                            passageWordIndex = passageIndex,
                            reference = reference,
                            expectedWord = word.expectedWord,
                            recognizedWord = word.recognizedWord,
                            status = status
                        )
                    }
                }
            }
        }

        return attempt.copy(
            textComparisonStatus = TextComparisonStatus.ASSISTIVE_ONLY,
            recognizedTranscript = recognition.transcript.take(MAX_TRANSCRIPT_CHARS),
            recognitionScore = match?.similarity,
            scorePercent = scorePercent,
            overallPercent = overallPercent,
            wordFeedback = feedback
        )
    }

    private val WHITESPACE = Regex("\\s+")
    private const val MAX_TRANSCRIPT_CHARS = 20_000
}
