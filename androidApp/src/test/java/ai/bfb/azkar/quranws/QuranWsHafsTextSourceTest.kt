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
    fun basmalahAyahIsAvailableFromHafsSource() {
        assertFalse(QuranWsHafsTextSource.ayahText(1, 1).isBlank())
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
