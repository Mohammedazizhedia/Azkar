package ai.bfb.azkar.data.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranWsMushafDataSourceTest {
    private val source by lazy { QuranWsMushafDataSource.bundled() }

    @Test
    fun bundledHafsHasExpectedCompleteCoverage() {
        assertEquals(77_432, source.wordCount)
        assertEquals(6_236, source.ayahCount)
        assertEquals(604, source.pageCount)
        assertTrue(source.textSourceSha256.matches(Regex("^[a-fA-F0-9]{64}$")))
        assertTrue(source.fontSha256.matches(Regex("^[a-fA-F0-9]{64}$")))
    }

    @Test
    fun firstAndLastMushafPagesRenderFromBundledData() {
        val first = source.page(1)
        val last = source.page(604)

        assertEquals(1, first.number)
        assertEquals(604, last.number)
        assertFalse(first.renderedText.isBlank())
        assertFalse(last.renderedText.isBlank())
        assertTrue(first.reconstructedLineCount > 0)
        assertTrue(last.reconstructedLineCount > 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsPageOutsideTheEdition() {
        source.page(605)
    }
}
