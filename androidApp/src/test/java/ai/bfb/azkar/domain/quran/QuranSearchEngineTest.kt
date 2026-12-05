package ai.bfb.azkar.domain.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranSearchEngineTest {
    private val ayahs = listOf(
        QuranAyah(1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", 1, 1, 1),
        QuranAyah(1, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", 1, 1, 1),
        QuranAyah(2, 1, "الم", 2, 1, 1),
        QuranAyah(2, 2, "ذَٰلِكَ الْكِتَابُ لَا رَيْبَ فِيهِ", 2, 1, 1),
        QuranAyah(2, 3, "هُدًى لِلْمُتَّقِينَ", 3, 1, 2)
    )

    @Test fun searchIgnoresDiacriticsButReturnsOriginalExactText() {
        val results = QuranSearchEngine.search(ayahs, "الحمد لله")
        assertEquals(1, results.size)
        assertEquals("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", results.single().exactArabicText)
    }

    @Test fun searchMatchesEveryTermWithoutChangingDisplayText() {
        assertEquals(1, QuranSearchEngine.search(ayahs, "الكتاب ريب").size)
        assertTrue(QuranSearchEngine.search(ayahs, "الكتاب غيرموجود").isEmpty())
    }

    @Test fun searchCanBeRestrictedBySurahPageAndJuz() {
        assertEquals(1, QuranSearchEngine.search(ayahs, "الم", QuranSearchFilter(surahNumber = 2)).size)
        assertEquals(1, QuranSearchEngine.search(ayahs, "الكتاب", QuranSearchFilter(pageNumber = 2)).size)
        assertEquals(1, QuranSearchEngine.search(ayahs, "المتقين", QuranSearchFilter(juzNumber = 2)).size)
        assertTrue(QuranSearchEngine.search(ayahs, "الكتاب", QuranSearchFilter(surahNumber = 1)).isEmpty())
    }

    @Test fun emptyQueryReturnsNoResultsAndLimitIsEnforced() {
        assertTrue(QuranSearchEngine.search(ayahs, "   ").isEmpty())
        assertEquals(1, QuranSearchEngine.search(ayahs, "الله", limit = 1).size)
    }
}
