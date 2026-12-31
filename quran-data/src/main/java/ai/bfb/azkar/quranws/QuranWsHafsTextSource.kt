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

    private val MADINAH_SURAH_ARABIC_NAMES = listOf(
        "", "الفاتحة", "البقرة", "آل عمران", "النساء", "المائدة", "الأنعام", "الأعراف", "الأنفال", "التوبة",
        "يونس", "هود", "يوسف", "الرعد", "إبراهيم", "الحجر", "النحل", "الإسراء", "الكهف", "مريم",
        "طه", "الأنبياء", "الحج", "المؤمنون", "النور", "الفرقان", "الشعراء", "النمل", "القصص", "العنكبوت",
        "الروم", "لقمان", "السجدة", "الأحزاب", "سبأ", "فاطر", "يس", "الصافات", "ص", "الزمر",
        "غافر", "فصلت", "الشورى", "الزخرف", "الدخان", "الجاثية", "الأحقاف", "محمد", "الفتح", "الحجرات",
        "ق", "الذاريات", "الطور", "النجم", "القمر", "الرحمن", "الواقعة", "الحديد", "المجادلة", "الحشر",
        "الممتحنة", "الصف", "الجمعة", "المنافقون", "التغابن", "الطلاق", "التحريم", "الملك", "القلم", "الحاقة",
        "المعارج", "نوح", "الجن", "المزمل", "المدثر", "القيامة", "الإنسان", "المرسلات", "النبأ", "النازعات",
        "عبس", "التكوير", "الانفطار", "المطففين", "الانشقاق", "البروج", "الطارق", "الأعلى", "الغاشية", "الفجر",
        "البلد", "الشمس", "الليل", "الضحى", "الشرح", "التين", "العلق", "القدر", "البينة", "الزلزلة",
        "العاديات", "القارعة", "التكاثر", "العصر", "الهمزة", "الفيل", "قريش", "الماعون", "الكوثر", "الكافرون",
        "النصر", "المسد", "الإخلاص", "الفلق", "الناس"
    )
    private val MADINAH_SURAH_START_PAGES = intArrayOf(
        1, 2, 50, 77, 106, 128, 151, 177, 187, 208, 221, 235, 249, 255, 262, 267, 282, 293, 305, 312,
        322, 332, 342, 350, 359, 367, 377, 385, 396, 404, 411, 415, 418, 428, 434, 440, 446, 453, 458, 467,
        477, 483, 489, 496, 499, 502, 507, 511, 515, 518, 520, 523, 526, 528, 531, 534, 537, 542, 545, 549,
        551, 553, 554, 556, 558, 560, 562, 564, 566, 568, 570, 572, 574, 575, 577, 578, 580, 582, 583, 585,
        586, 587, 587, 589, 590, 591, 591, 592, 593, 594, 595, 595, 596, 596, 597, 597, 598, 598, 599, 599,
        600, 600, 601, 601, 601, 602, 602, 602, 603, 603, 603, 604, 604, 604
    )
    private val MADINAH_JUZ_START_PAGES = intArrayOf(
        1, 22, 42, 62, 82, 102, 121, 142, 162, 182, 201, 222, 242, 262, 282,
        302, 322, 342, 362, 382, 402, 422, 442, 462, 482, 502, 522, 542, 562, 582
    )

    private val mushaf: Mushaf by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        Mushaf.hafs()
    }

    /** Arabic surah name in the 604-page Madinah Mushaf edition. */
    fun surahArabicName(surahNumber: Int): String {
        require(surahNumber in 1..SURAH_COUNT) { "Surah number must be between 1 and $SURAH_COUNT." }
        return MADINAH_SURAH_ARABIC_NAMES[surahNumber]
    }

    /** First surah represented at the top of a printed Madinah page. */
    fun surahNumberForPage(pageNumber: Int): Int {
        require(pageNumber in 1..PAGE_COUNT) { "Mushaf page must be between 1 and $PAGE_COUNT." }
        return MADINAH_SURAH_START_PAGES.indexOfLast { it <= pageNumber } + 1
    }

    /** Juz number at the top of a printed Madinah page. */
    fun juzNumberForPage(pageNumber: Int): Int {
        require(pageNumber in 1..PAGE_COUNT) { "Mushaf page must be between 1 and $PAGE_COUNT." }
        return MADINAH_JUZ_START_PAGES.indexOfLast { it <= pageNumber } + 1
    }

    /** First printed page of a Madinah surah. */
    fun surahStartPage(surahNumber: Int): Int {
        require(surahNumber in 1..SURAH_COUNT) { "Surah number must be between 1 and $SURAH_COUNT." }
        return MADINAH_SURAH_START_PAGES[surahNumber - 1]
    }

    /** First printed page of a Madinah juz. */
    fun juzStartPage(juzNumber: Int): Int {
        require(juzNumber in 1..30) { "Juz number must be between 1 and 30." }
        return MADINAH_JUZ_START_PAGES[juzNumber - 1]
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
