package ai.bfb.azkar.quranws

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranWsHafsTextSourceTest {
    @Test
    fun firstAndLastMushafPagesAreAvailable() {
        assertTrue(QuranWsHafsTextSource.pageText(1).isNotBlank())
        assertTrue(QuranWsHafsTextSource.pageText(604).isNotBlank())
    }

    @Test
    fun finalSurahHasSixAyahs() {
        assertEquals(6, QuranWsHafsTextSource.surahAyahCount(114))
    }

    @Test
    fun all604PagesArePresentAndNonEmpty() {
        for (page in 1..QuranWsHafsTextSource.PAGE_COUNT) {
            assertFalse("Page $page is empty", QuranWsHafsTextSource.pageText(page).isBlank())
        }
    }

    @Test
    fun allSurahAyahCountsSumToTheHafsTotal() {
        val total = (1..QuranWsHafsTextSource.SURAH_COUNT)
            .sumOf(QuranWsHafsTextSource::surahAyahCount)
        assertEquals(QuranWsHafsTextSource.AYAH_COUNT, total)
    }

    @Test
    fun basmalahAyahIsAvailableFromHafsSource() {
        assertFalse(QuranWsHafsTextSource.ayahText(1, 1).isBlank())
    }

    @Test
    fun qvpWordKeyResolvesThroughAyahLocalIndexToSharedWordNumber() {
        val expected = ws.quran.qurantext.Mushaf.hafs().word(1, 1, 1).number
        assertEquals(expected, QuranWsHafsTextSource.sharedWordNumber("1:1:1"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsMalformedQvpWordKey() {
        QuranWsHafsTextSource.sharedWordNumber("2:255")
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsZeroWordIndexInQvpWordKey() {
        QuranWsHafsTextSource.sharedWordNumber("2:255:0")
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsPageZero() {
        QuranWsHafsTextSource.pageText(0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsPageBeyondMushaf() {
        QuranWsHafsTextSource.pageText(605)
    }
}
