package ai.bfb.azkar.data.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranEncTranslationResponseValidatorTest {
    @Test
    fun hafsAyahCountsMatchCanonicalTotal() {
        assertEquals(114, (1..114).count { QuranEncHafsAyahCounts.ayahCount(it) > 0 })
        assertEquals(6_236, QuranEncHafsAyahCounts.totalAyahs())
    }

    @Test
    fun acceptsCompleteOrderedSurahResponseAndPreservesSourceText() {
        val payload = """
            {"result":[
              {"id":"1","sura":"1","aya":"1","arabic_text":"بسم الله","translation":"In the name of Allah","footnotes":"[1]"},
              {"id":"2","sura":"1","aya":"2","arabic_text":"الحمد لله","translation":"All praise is due to Allah","footnotes":""}
            ]}
        """.trimIndent()
        assertEquals(2, QuranEncTranslationResponseValidator.validateSurahResponse(payload, 1, 2))
    }

    @Test
    fun rejectsMissingAyahAndOutOfOrderReferences() {
        val payload = """
            {"result":[
              {"id":"2","sura":"1","aya":"2","arabic_text":"الحمد لله","translation":"All praise","footnotes":""},
              {"id":"1","sura":"1","aya":"1","arabic_text":"بسم الله","translation":"In the name","footnotes":""}
            ]}
        """.trimIndent()
        assertThrows(IllegalArgumentException::class.java) {
            QuranEncTranslationResponseValidator.validateSurahResponse(payload, 1, 2)
        }
    }

    @Test
    fun rejectsIncompleteCoverage() {
        val payload = """
            {"result":[{"id":"1","sura":"1","aya":"1","arabic_text":"بسم الله","translation":"In the name"}]}
        """.trimIndent()
        assertThrows(IllegalArgumentException::class.java) {
            QuranEncTranslationResponseValidator.validateSurahResponse(payload, 1, 2)
        }
    }
}
