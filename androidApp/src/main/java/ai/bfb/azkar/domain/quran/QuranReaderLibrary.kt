package ai.bfb.azkar.domain.quran

/**
 * Search filters are applied to the verified offline ayah index.
 * Root-based search is intentionally not claimed until a licensed morphology dataset is installed.
 */
data class QuranSearchFilter(
    val surahNumber: Int? = null,
    val pageNumber: Int? = null,
    val juzNumber: Int? = null
) {
    init {
        require(surahNumber == null || surahNumber in 1..114)
        require(pageNumber == null || pageNumber in 1..604)
        require(juzNumber == null || juzNumber in 1..30)
    }
}

data class QuranSearchHit(
    val surahNumber: Int,
    val ayahNumber: Int,
    val pageNumber: Int,
    val juzNumber: Int,
    val exactArabicText: String
)

data class QuranBookmark(
    val surahNumber: Int,
    val ayahNumber: Int,
    val pageNumber: Int,
    val label: String = "",
    val createdAtEpochMillis: Long
) {
    init {
        require(surahNumber in 1..114)
        require(ayahNumber > 0)
        require(pageNumber in 1..604)
    }

    val key: String get() = "$surahNumber:$ayahNumber"
}

object QuranSearchEngine {
    /**
     * Search-only normalization. The returned hit always contains the original,
     * unchanged Quran text from the installed package.
     */
    fun search(
        ayahs: List<QuranAyah>,
        query: String,
        filter: QuranSearchFilter = QuranSearchFilter(),
        limit: Int = 100
    ): List<QuranSearchHit> {
        require(limit in 1..500)
        val terms = QuranSearchNormalizer.normalizeForSearch(query)
            .split(Regex("\\s+"))
            .filter(String::isNotBlank)
        if (terms.isEmpty()) return emptyList()

        return ayahs.asSequence()
            .filter { ayah ->
                (filter.surahNumber == null || ayah.surahNumber == filter.surahNumber) &&
                    (filter.pageNumber == null || ayah.pageNumber == filter.pageNumber) &&
                    (filter.juzNumber == null || ayah.juzNumber == filter.juzNumber)
            }
            .filter { ayah ->
                val normalized = QuranSearchNormalizer.normalizeForSearch(ayah.text)
                terms.all { term -> normalized.contains(term) }
            }
            .take(limit)
            .map { ayah ->
                QuranSearchHit(
                    surahNumber = ayah.surahNumber,
                    ayahNumber = ayah.ayahNumber,
                    pageNumber = ayah.pageNumber,
                    juzNumber = ayah.juzNumber,
                    exactArabicText = ayah.text
                )
            }
            .toList()
    }
}


/**
 * Arabic search normalization only. Never use this output to render, export, or
 * replace Quran text: search hits always retain the exact source string.
 */
internal object QuranSearchNormalizer {
    fun normalizeForSearch(value: String): String {
        val decomposed = java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFD)
        return buildString(decomposed.length) {
            decomposed.forEach { character ->
                when {
                    character == '\u0640' -> Unit // tatweel
                    Character.getType(character) == Character.NON_SPACING_MARK.toInt() ||
                        Character.getType(character) == Character.COMBINING_SPACING_MARK.toInt() ||
                        Character.getType(character) == Character.ENCLOSING_MARK.toInt() -> Unit
                    character in "أإآٱ" -> append('ا')
                    character == 'ى' || character == 'ئ' -> append('ي')
                    character == 'ؤ' -> append('و')
                    character == 'ة' -> append('ه')
                    character == 'ء' -> Unit
                    character.isLetterOrDigit() -> append(character.lowercaseChar())
                    character.isWhitespace() -> append(' ')
                    else -> append(' ')
                }
            }
        }.trim().replace(Regex("\\s+"), " ")
    }
}
