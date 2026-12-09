package ai.bfb.azkar.quranws

import ws.quran.qurantext.MarkKind
import ws.quran.qurantext.Mushaf

/**
 * Read-only adapter over Quran.ws' source-verified Hafs edition.
 *
 * This adapter deliberately does not replace the existing Tanzil package or its repository.
 * It provides an independently sourced Hafs reference for the Quran.ws page/line reader path.
 */
object QuranWsHafsTextSource {
    const val PAGE_COUNT = 604
    const val SURAH_COUNT = 114
    const val AYAH_COUNT = 6236

    private val mushaf: Mushaf by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        Mushaf.hafs()
    }

    /** Returns a page in Quran.ws' printed Hafs page and line order. */
    fun pageText(pageNumber: Int): String {
        require(pageNumber in 1..PAGE_COUNT) {
            "Mushaf page must be between 1 and $PAGE_COUNT"
        }
        return mushaf.page(pageNumber).render(
            marks = MarkKind.all,
            ayahMarks = true,
            lines = true
        )
    }

    /** Returns one ayah from the Quran.ws Hafs edition with its pause and ayah marks. */
    fun ayahText(surahNumber: Int, ayahNumber: Int): String {
        require(surahNumber in 1..SURAH_COUNT) {
            "Surah number must be between 1 and $SURAH_COUNT"
        }
        require(ayahNumber > 0) { "Ayah number must be positive" }
        return mushaf.ayah(surahNumber, ayahNumber).render(
            marks = MarkKind.all,
            ayahMarks = true
        )
    }

    /**
     * Converts the QVP shared identity `surah:ayah:wordWithinAyah` into quran-text's
     * cross-riwayah shared word number. The final QVP component is NOT a global ID.
     */
    fun sharedWordNumber(qvpWordKey: String): Int {
        val parts = qvpWordKey.split(':')
        require(parts.size == 3 && parts.all { it.matches(Regex("^[0-9]{1,3}$")) }) {
            "QVP word key must be surah:ayah:wordWithinAyah."
        }
        val surah = parts[0].toInt()
        val ayah = parts[1].toInt()
        val wordWithinAyah = parts[2].toInt()
        require(surah in 1..SURAH_COUNT && ayah > 0 && wordWithinAyah > 0) {
            "QVP word key components are outside the valid range."
        }
        return mushaf.word(surah, ayah, wordWithinAyah).number
    }

    /** The printed ayah count for a surah in this exact Hafs edition. */
    fun surahAyahCount(surahNumber: Int): Int {
        require(surahNumber in 1..SURAH_COUNT) {
            "Surah number must be between 1 and $SURAH_COUNT"
        }
        return mushaf.surah(surahNumber).ayahs.size
    }
}
