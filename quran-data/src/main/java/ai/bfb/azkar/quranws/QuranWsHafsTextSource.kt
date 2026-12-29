package ai.bfb.azkar.quranws

import org.json.JSONObject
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

    /**
     * Verifies that a page's QVP sidecar keys are exactly the numbered words assigned to
     * that page by this pinned Hafs dataset. Each key is surah:ayah:wordWithinAyah.
     * Returns the corresponding shared cross-riwayah IDs only after exact-set validation.
     */
    fun verifyPageWordSidecar(pageNumber: Int, sidecarBytes: ByteArray): Map<String, Int> {
        require(pageNumber in 1..PAGE_COUNT) { "Mushaf page must be between 1 and $PAGE_COUNT." }
        val sidecar = JSONObject(sidecarBytes.toString(Charsets.UTF_8))
        val actualKeys = sidecar.keys().asSequence().toSet()
        val expectedKeys = mushaf.page(pageNumber).wordList.mapNotNull { word ->
            val ayah = word.ayah ?: return@mapNotNull null
            val index = word.index ?: return@mapNotNull null
            "${word.surah.number}:${ayah.number}:$index"
        }.toSet()
        require(actualKeys == expectedKeys) {
            val missing = (expectedKeys - actualKeys).take(5)
            val unexpected = (actualKeys - expectedKeys).take(5)
            "QVP sidecar/page word identity mismatch on page $pageNumber; missing=$missing unexpected=$unexpected."
        }
        val mappedWordNumbers = actualKeys.associateWith(::sharedWordNumber)
        actualKeys.forEach { key ->
            val forms = sidecar.getJSONObject(key)
            require(forms.length() > 0) { "QVP sidecar has no text forms for $key." }
            require(forms.has("w")) {
                "QVP sidecar is missing the canonical shared word number for $key."
            }
            val expectedWordNumber = mappedWordNumbers.getValue(key)
            require(forms.getInt("w") == expectedWordNumber) {
                "QVP sidecar shared word number mismatch for $key; " +
                    "expected=$expectedWordNumber actual=${forms.opt("w")}."
            }
        }
        return mappedWordNumbers
    }

    /** The printed ayah count for a surah in this exact Hafs edition. */
    fun surahAyahCount(surahNumber: Int): Int {
        require(surahNumber in 1..SURAH_COUNT) {
            "Surah number must be between 1 and $SURAH_COUNT"
        }
        return mushaf.surah(surahNumber).ayahs.size
    }
}
