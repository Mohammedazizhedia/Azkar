package ai.bfb.azkar.domain.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class QuranTasmeeMatchingTest {
    @Test
    fun locatesAnUnambiguousAyahFragmentInCanonicalText() {
        val matcher = QuranTasmeeVerseMatcher()
        val result = matcher.locate(
            "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ",
            listOf(
                QuranTasmeeVerseMatcher.VerseText(1, 1, "بسم الله الرحمن الرحيم"),
                QuranTasmeeVerseMatcher.VerseText(108, 1, "إنا أعطيناك الكوثر"),
                QuranTasmeeVerseMatcher.VerseText(112, 1, "قل هو الله أحد")
            )
        )

        assertNotNull(result)
        assertEquals(108, result?.surah)
        assertEquals(1, result?.ayah)
        assertEquals(1.0, result?.similarity ?: 0.0, 0.0)
        assertEquals(0, result?.wordStartIndex)
    }

    @Test
    fun rejectsShortAndAmbiguousFragmentsInsteadOfGuessing() {
        val matcher = QuranTasmeeVerseMatcher()
        val short = matcher.locate(
            "الله",
            listOf(QuranTasmeeVerseMatcher.VerseText(1, 1, "بسم الله الرحمن الرحيم"))
        )
        val ambiguous = matcher.locate(
            "الحمد لله رب العالمين",
            listOf(
                QuranTasmeeVerseMatcher.VerseText(1, 2, "الحمد لله رب العالمين"),
                QuranTasmeeVerseMatcher.VerseText(2, 1, "الحمد لله رب العالمين")
            )
        )

        assertNull(short)
        assertNull(ambiguous)
    }


    @Test
    fun locatesASingleAyahThroughTheConsecutiveSpanApi() {
        val result = QuranTasmeeVerseMatcher().locateConsecutive(
            "بسم الله الرحمن الرحيم الم",
            listOf(
                QuranTasmeeVerseMatcher.VerseText(2, 1, "بسم الله الرحمن الرحيم الم")
            )
        )

        assertNotNull(result)
        assertEquals(2, result?.startSurah)
        assertEquals(1, result?.startAyah)
        assertEquals(1, result?.endAyah)
        assertEquals(0, result?.wordStartIndex)
        assertEquals(4, result?.wordEndIndex)
    }

    @Test
    fun locatesARecitationThatCrossesTwoConsecutiveAyahs() {
        val result = QuranTasmeeVerseMatcher().locateConsecutive(
            "ذلك الكتاب لا ريب فيه هدى للمتقين الذين يؤمنون بالغيب",
            listOf(
                QuranTasmeeVerseMatcher.VerseText(2, 1, "الم"),
                QuranTasmeeVerseMatcher.VerseText(2, 2, "ذلك الكتاب لا ريب فيه هدى للمتقين"),
                QuranTasmeeVerseMatcher.VerseText(2, 3, "الذين يؤمنون بالغيب ويقيمون الصلاة ومما رزقناهم ينفقون"),
                QuranTasmeeVerseMatcher.VerseText(2, 4, "والذين يؤمنون بما أنزل إليك وما أنزل من قبلك")
            )
        )

        assertNotNull(result)
        assertEquals(2, result?.startSurah)
        assertEquals(2, result?.startAyah)
        assertEquals(3, result?.endAyah)
        assertEquals(0, result?.wordStartIndex)
    }

    @Test
    fun returnsAyahLocalAndPassageRelativeOffsetsForMidAyahSpan() {
        val result = QuranTasmeeVerseMatcher().locateConsecutive(
            "هدى للمتقين الذين يؤمنون بالغيب",
            listOf(
                QuranTasmeeVerseMatcher.VerseText(2, 2, "ذلك الكتاب لا ريب فيه هدى للمتقين"),
                QuranTasmeeVerseMatcher.VerseText(2, 3, "الذين يؤمنون بالغيب ويقيمون الصلاة")
            )
        )

        assertNotNull(result)
        assertEquals(2, result?.startAyah)
        assertEquals(3, result?.endAyah)
        assertEquals(5, result?.wordStartIndex)
        assertEquals(2, result?.wordEndIndex)
        assertEquals(5, result?.passageWordStartIndex)
        assertEquals(9, result?.passageWordEndIndex)
    }

    @Test
    fun stitchesOverlappingWindowMatchesIntoOneContiguousPassage() {
        val verses = listOf(
            QuranTasmeeVerseMatcher.VerseText(2, 2, "ذلك الكتاب لا ريب فيه هدى للمتقين"),
            QuranTasmeeVerseMatcher.VerseText(2, 3, "الذين يؤمنون بالغيب ويقيمون الصلاة"),
            QuranTasmeeVerseMatcher.VerseText(2, 4, "ومما رزقناهم ينفقون")
        )
        val first = QuranTasmeeVerseMatcher.SpanMatch(
            2, 2, 2, 3, "span 2-3", 0.92, 0.12, 0, 2, 0, 9
        )
        val second = QuranTasmeeVerseMatcher.SpanMatch(
            2, 3, 2, 4, "span 3-4", 0.88, 0.10, 0, 2, 0, 8
        )

        val result = QuranTasmeeSpanMatchStitcher.stitch(listOf(first, second), verses)

        assertNotNull(result)
        assertEquals(2, result?.startAyah)
        assertEquals(4, result?.endAyah)
        assertEquals(0.90, result?.similarity ?: 0.0, 0.0001)
        assertEquals(0.10, result?.margin ?: 0.0, 0.0001)
        assertEquals(2, result?.wordEndIndex)
        assertEquals(13, result?.passageWordEndIndex)
    }

    @Test
    fun rejectsAWindowSequenceWithAnUnmatchedAyahGap() {
        val verses = listOf(
            QuranTasmeeVerseMatcher.VerseText(2, 2, "ذلك الكتاب لا ريب فيه"),
            QuranTasmeeVerseMatcher.VerseText(2, 3, "هدى للمتقين الذين يؤمنون"),
            QuranTasmeeVerseMatcher.VerseText(2, 4, "بالغيب ويقيمون الصلاة"),
            QuranTasmeeVerseMatcher.VerseText(2, 5, "ومما رزقناهم ينفقون")
        )
        val first = QuranTasmeeVerseMatcher.SpanMatch(2, 2, 2, 3, "a", 0.9, 0.1, 0, 2, 0, 7)
        val second = QuranTasmeeVerseMatcher.SpanMatch(2, 5, 2, 5, "b", 0.9, 0.1, 0, 2, 0, 2)

        assertNull(QuranTasmeeSpanMatchStitcher.stitch(listOf(first, second), verses))
    }

    @Test
    fun rejectsAnAmbiguousConsecutiveAyahMatchAcrossSurahs() {
        val result = QuranTasmeeVerseMatcher().locateConsecutive(
            "الحمد لله رب العالمين الرحمن الرحيم",
            listOf(
                QuranTasmeeVerseMatcher.VerseText(1, 2, "الحمد لله رب العالمين"),
                QuranTasmeeVerseMatcher.VerseText(1, 3, "الرحمن الرحيم مالك يوم الدين"),
                QuranTasmeeVerseMatcher.VerseText(2, 1, "الحمد لله رب العالمين"),
                QuranTasmeeVerseMatcher.VerseText(2, 2, "الرحمن الرحيم مالك يوم الدين")
            )
        )

        assertNull(result)
    }

    @Test
    fun returnsTheWordOffsetForAFragmentThatStartsMidAyah() {
        val result = QuranTasmeeVerseMatcher().locate(
            "أعطيناك الكوثر فصل",
            listOf(QuranTasmeeVerseMatcher.VerseText(108, 1, "إنا أعطيناك الكوثر فصل لربك"))
        )

        assertNotNull(result)
        assertEquals(1, result?.wordStartIndex)
    }

    @Test
    fun rejectsRepeatedPhraseWhenItsStartInsideTheAyahIsAmbiguous() {
        val result = QuranTasmeeVerseMatcher().locate(
            "الله الله الله",
            listOf(QuranTasmeeVerseMatcher.VerseText(1, 1, "الله الله الله الله"))
        )

        assertNull(result)
    }

    @Test
    fun reportsExactWordsAndInternalOmissionsButLeavesUnreachedTailUnattempted() {
        val result = QuranTasmeeAttemptJudge().judge(
            expectedText = "قل هو الله أحد الله الصمد لم يلد ولم يولد",
            recognizedText = "قل هو الله الصمد"
        )

        assertEquals(4, result.correct)
        assertEquals(2, result.omissions)
        assertEquals(4, result.unattempted)
        assertEquals(0, result.uncertain)
        assertEquals(66, result.scorePercent)
        assertEquals(40, result.overallPercent)
    }


    @Test
    fun treatsWordsBeforeDetectedMidAyahStartAsUnattemptedNotOmissions() {
        val result = QuranTasmeeAttemptJudge().judge(
            expectedText = "قل هو الله أحد الله الصمد لم يلد",
            recognizedText = "الله الصمد",
            startExpectedWordIndex = 4
        )

        assertEquals(2, result.correct)
        assertEquals(0, result.omissions)
        assertEquals(6, result.unattempted)
        assertEquals(100, result.scorePercent)
        assertEquals(25, result.overallPercent)
    }

    @Test
    fun doesNotLabelSubstitutionsWrongWithoutCalibratedAcousticConfidence() {
        val result = QuranTasmeeAttemptJudge().judge(
            expectedText = "قل هو الله أحد",
            recognizedText = "قل هو الله صمد"
        )

        assertEquals(3, result.correct)
        assertEquals(1, result.uncertain)
        assertNull(result.scorePercent)
        assertNull(result.overallPercent)
    }

    @Test
    fun emptyRecordingDoesNotCreateMistakesOrScore() {
        val result = QuranTasmeeAttemptJudge().judge(
            expectedText = "قل هو الله أحد",
            recognizedText = ""
        )

        assertEquals(0, result.correct)
        assertEquals(0, result.omissions)
        assertEquals(4, result.unattempted)
        assertNull(result.scorePercent)
    }
}
