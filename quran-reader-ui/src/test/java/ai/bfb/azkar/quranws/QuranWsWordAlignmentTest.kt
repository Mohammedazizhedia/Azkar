package ai.bfb.azkar.quranws

import org.junit.Assert.assertEquals
import org.junit.Test
import ws.quran.qvp.QvpWord

class QuranWsWordAlignmentTest {
    @Test
    fun highlightsOnlyTheExactIndexedWordWhenTextRepeatsInTheAyah() {
        val words = listOf(
            qvpWord(0, 1, 1, 1, "اللَّهُ"),
            qvpWord(1, 1, 1, 2, "الرَّحْمَٰنُ"),
            qvpWord(2, 1, 1, 3, "اللَّهُ")
        )
        val verified = exactQvpWordKeys(
            pageWords = words,
            expectedTextByKey = mapOf(
                "1:1:1" to "الرَّحْمَٰنُ",
                "1:1:3" to "اللَّهُ"
            )
        )
        assertEquals(setOf("1:1:3"), verified)
    }

    @Test
    fun rejectsTextThatDoesNotMatchTheIndexedQvpWord() {
        val verified = exactQvpWordKeys(
            pageWords = listOf(qvpWord(0, 2, 255, 4, "مَالِكِ")),
            expectedTextByKey = mapOf("2:255:4" to "مَلِكِ")
        )
        assertEquals(emptySet<String>(), verified)
    }

    @Test
    fun usesAttachedUthmaniFormInsteadOfStaleGeometryWordText() {
        val words = listOf(qvpWord(0, 1, 1, 1, "نص هندسي غير مكتمل"))
        val verified = exactQvpWordKeys(
            pageWords = words,
            expectedTextByKey = mapOf("1:1:1" to "الرحمن"),
            displayedTextByKey = mapOf("1:1:1" to "ٱلرَّحْمَٰنِ")
        )
        assertEquals(setOf("1:1:1"), verified)
    }

    @Test
    fun doesNotHighlightWhenAttachedUthmaniFormIsMissing() {
        val words = listOf(qvpWord(0, 1, 1, 1, ""))
        val verified = exactQvpWordKeys(
            pageWords = words,
            expectedTextByKey = mapOf("1:1:1" to "الرحمن"),
            displayedTextByKey = emptyMap()
        )
        assertEquals(emptySet<String>(), verified)
    }

    private fun qvpWord(index: Int, surah: Int, ayah: Int, word: Int, text: String) =
        QvpWord(index, surah, ayah, word, 0, 0, 0, 0f, 0f, 1f, 1f, text, 0, 1)
}
