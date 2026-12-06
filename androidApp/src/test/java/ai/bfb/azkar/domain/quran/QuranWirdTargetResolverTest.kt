package ai.bfb.azkar.domain.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranWirdTargetResolverTest {
    private val corpus = listOf(
        ayah(1, 1, page = 1, juz = 1, hizbQuarter = 1),
        ayah(1, 2, page = 1, juz = 1, hizbQuarter = 1),
        ayah(2, 1, page = 2, juz = 1, hizbQuarter = 2),
        ayah(2, 2, page = 3, juz = 2, hizbQuarter = 5),
        ayah(3, 1, page = 4, juz = 2, hizbQuarter = 5)
    )
    private val surahNames = mapOf(1 to "الفاتحة", 2 to "البقرة", 3 to "آل عمران")

    @Test fun resolvesSurahByNumberAndArabicName() {
        assertEquals(2, resolve(QuranWirdTargetKind.SURAH, "2"))
        assertEquals(2, resolve(QuranWirdTargetKind.SURAH, "البقرة"))
    }

    @Test fun resolvesArabicIndicDigitsForJuzAndHizb() {
        assertEquals(3, resolve(QuranWirdTargetKind.JUZ, "٢"))
        assertEquals(3, resolve(QuranWirdTargetKind.HIZB, "٢"))
    }

    @Test fun resolvesPageRangeFromItsFirstPage() {
        assertEquals(3, resolve(QuranWirdTargetKind.PAGES, "ورد الصفحات", "٣ إلى ٤"))
    }

    @Test fun rejectsUnknownTargetsInsteadOfReturningPageOne() {
        assertThrows(IllegalStateException::class.java) {
            resolve(QuranWirdTargetKind.SURAH, "سورة غير موجودة")
        }
        assertThrows(IllegalStateException::class.java) {
            resolve(QuranWirdTargetKind.JUZ, "30")
        }
        assertThrows(IllegalArgumentException::class.java) {
            resolve(QuranWirdTargetKind.PAGES, "ورد", "4-3")
        }
    }

    private fun resolve(kind: QuranWirdTargetKind, title: String, detail: String = "") =
        QuranWirdTargetResolver.resolveStartPage(corpus, surahNames, kind, title, detail)

    private fun ayah(surah: Int, number: Int, page: Int, juz: Int, hizbQuarter: Int) = QuranAyah(
        surahNumber = surah,
        ayahNumber = number,
        text = "نص",
        pageNumber = page,
        juzNumber = juz,
        hizbQuarter = hizbQuarter
    )
}
