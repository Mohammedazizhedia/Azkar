package ai.bfb.azkar.domain.quran

/** A consecutive portion of the verified Quran corpus, with explicit wrap-around metadata. */
data class QuranWirdSlice(
    val ayahs: List<QuranAyah>,
    val startIndex: Int,
    val nextIndex: Int,
    val wrapsAround: Boolean
) {
    init {
        require(ayahs.isNotEmpty())
        require(startIndex >= 0 && nextIndex >= 0)
    }

    val firstAyah: QuranAyah get() = ayahs.first()
    val lastAyah: QuranAyah get() = ayahs.last()
}

/**
 * Builds sequential daily portions from the installed, verified ayah index.
 * It never invents a Surah/Ayah fallback and wraps the actual selected range consistently.
 */
object QuranWirdEngine {
    fun generateSequentialSlice(
        corpus: List<QuranAyah>,
        startIndex: Int,
        ayahCount: Int
    ): QuranWirdSlice {
        require(corpus.isNotEmpty()) { "لا توجد حزمة مصحف مثبتة." }
        require(startIndex in corpus.indices) { "موضع بداية الورد خارج فهرس المصحف." }
        require(ayahCount in 1..corpus.size) { "حجم الورد يجب أن يكون بين آية واحدة وحجم المصحف." }
        validateCanonicalOrder(corpus)

        val selected = List(ayahCount) { offset -> corpus[(startIndex + offset) % corpus.size] }
        val nextIndex = (startIndex + ayahCount) % corpus.size
        return QuranWirdSlice(
            ayahs = selected,
            startIndex = startIndex,
            nextIndex = nextIndex,
            wrapsAround = startIndex + ayahCount > corpus.size
        )
    }

    fun resolveAyahIndex(corpus: List<QuranAyah>, surahNumber: Int, ayahNumber: Int): Int {
        require(surahNumber in 1..114 && ayahNumber > 0)
        return corpus.indexOfFirst { it.surahNumber == surahNumber && it.ayahNumber == ayahNumber }
            .takeIf { it >= 0 }
            ?: error("موضع الآية $surahNumber:$ayahNumber غير موجود في حزمة المصحف المثبتة.")
    }

    private fun validateCanonicalOrder(corpus: List<QuranAyah>) {
        require(corpus.map { it.surahNumber to it.ayahNumber }.distinct().size == corpus.size) {
            "فهرس المصحف يحتوي على مواضع آيات مكررة."
        }
        require(corpus.first().surahNumber == 1 && corpus.first().ayahNumber == 1) {
            "فهرس المصحف يجب أن يبدأ من الفاتحة، الآية الأولى."
        }
        require(corpus.zipWithNext().all { (a, b) ->
            (b.surahNumber == a.surahNumber && b.ayahNumber == a.ayahNumber + 1) ||
                (b.surahNumber == a.surahNumber + 1 && b.ayahNumber == 1)
        }) { "ترتيب آيات حزمة المصحف غير متسلسل أو يحتوي على فجوات." }
    }
}
