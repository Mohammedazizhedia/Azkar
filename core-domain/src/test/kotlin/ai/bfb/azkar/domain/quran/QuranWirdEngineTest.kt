package ai.bfb.azkar.domain.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranWirdEngineTest {
    private val corpus = listOf(
        ayah(1, 1), ayah(1, 2), ayah(1, 3),
        ayah(2, 1), ayah(2, 2)
    )

    @Test fun createsSequentialSliceWithoutWrap() {
        val slice = QuranWirdEngine.generateSequentialSlice(corpus, startIndex = 1, ayahCount = 2)
        assertEquals(listOf("1:2", "1:3"), slice.ayahs.map { "${it.surahNumber}:${it.ayahNumber}" })
        assertEquals(3, slice.nextIndex)
        assertFalse(slice.wrapsAround)
    }

    @Test fun wrapsTheActualSelectedRangeAcrossCorpusEnd() {
        val slice = QuranWirdEngine.generateSequentialSlice(corpus, startIndex = 3, ayahCount = 3)
        assertEquals(listOf("2:1", "2:2", "1:1"), slice.ayahs.map { "${it.surahNumber}:${it.ayahNumber}" })
        assertEquals(1, slice.nextIndex)
        assertTrue(slice.wrapsAround)
    }

    @Test fun preservesSequentialOrderAcrossSurahBoundary() {
        val slice = QuranWirdEngine.generateSequentialSlice(corpus, startIndex = 2, ayahCount = 2)
        assertEquals(listOf("1:3", "2:1"), slice.ayahs.map { "${it.surahNumber}:${it.ayahNumber}" })
        assertEquals(4, slice.nextIndex)
        assertFalse(slice.wrapsAround)
    }

    @Test fun distinguishesEndingAtCorpusBoundaryFromWrappingPastIt() {
        val ending = QuranWirdEngine.generateSequentialSlice(corpus, startIndex = 4, ayahCount = 1)
        assertEquals(listOf("2:2"), ending.ayahs.map { "${it.surahNumber}:${it.ayahNumber}" })
        assertEquals(0, ending.nextIndex)
        assertFalse(ending.wrapsAround)

        val wrapped = QuranWirdEngine.generateSequentialSlice(corpus, startIndex = 4, ayahCount = 2)
        assertEquals(listOf("2:2", "1:1"), wrapped.ayahs.map { "${it.surahNumber}:${it.ayahNumber}" })
        assertEquals(1, wrapped.nextIndex)
        assertTrue(wrapped.wrapsAround)
    }

    @Test fun rejectsInvalidWirdRanges() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranWirdEngine.generateSequentialSlice(corpus, startIndex = -1, ayahCount = 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranWirdEngine.generateSequentialSlice(corpus, startIndex = 0, ayahCount = corpus.size + 1)
        }
    }

    @Test fun resolvesDeepLinkFromExactSurahAndAyah() {
        assertEquals(3, QuranWirdEngine.resolveAyahIndex(corpus, 2, 1))
        assertThrows(IllegalStateException::class.java) {
            QuranWirdEngine.resolveAyahIndex(corpus, 3, 1)
        }
    }

    @Test fun rejectsUnorderedOrDuplicateCorpus() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranWirdEngine.generateSequentialSlice(listOf(ayah(1, 1), ayah(1, 3), ayah(1, 2)), 0, 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranWirdEngine.generateSequentialSlice(listOf(ayah(1, 1), ayah(1, 1)), 0, 1)
        }
    }

    private fun ayah(surah: Int, number: Int) = QuranAyah(
        surahNumber = surah,
        ayahNumber = number,
        text = "نص",
        pageNumber = 1,
        juzNumber = 1,
        hizbQuarter = 1
    )
}
