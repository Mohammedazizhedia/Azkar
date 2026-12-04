package ai.bfb.azkar.domain.quran

/**
 * A licensed, source-attributed word-level meaning attached to an exact Quran verse.
 * Offsets are Kotlin String (UTF-16) offsets into the unchanged source ayah text.
 */
data class QuranWordMeaning(
    val surahNumber: Int,
    val ayahNumber: Int,
    val wordIndex: Int,
    val startInclusive: Int,
    val endExclusive: Int,
    val exactWord: String,
    val meaningArabic: String,
    val sourceName: String,
    val sourceUrl: String,
    val licenseName: String,
    val licenseUrl: String,
    val edition: String,
    val isDifficultWord: Boolean = true
) {
    init {
        require(surahNumber in 1..114)
        require(ayahNumber > 0 && wordIndex > 0)
        require(startInclusive >= 0 && endExclusive > startInclusive)
        require(exactWord.isNotBlank() && meaningArabic.isNotBlank())
        require(sourceName.isNotBlank() && sourceUrl.startsWith("https://"))
        require(licenseName.isNotBlank() && licenseUrl.startsWith("https://"))
        require(edition.isNotBlank())
    }

    fun matches(ayahText: String): Boolean =
        endExclusive <= ayahText.length &&
            ayahText.substring(startInclusive, endExclusive) == exactWord
}

/** Validates all word spans against the exact source string before a reader can render them. */
data class QuranAyahWordMeanings(
    val surahNumber: Int,
    val ayahNumber: Int,
    val exactAyahText: String,
    val words: List<QuranWordMeaning>
) {
    init {
        require(surahNumber in 1..114 && ayahNumber > 0)
        require(exactAyahText.isNotBlank())
        require(words.all {
            it.surahNumber == surahNumber &&
                it.ayahNumber == ayahNumber &&
                it.matches(exactAyahText)
        }) { "Word meaning offsets must match the unchanged Quran ayah text" }
        require(words.map { it.wordIndex }.distinct().size == words.size)
        require(words.zipWithNext().all { (a, b) -> a.wordIndex < b.wordIndex && a.endExclusive <= b.startInclusive })
    }

    fun meaningAtOffset(offset: Int): QuranWordMeaning? =
        words.firstOrNull { offset in it.startInclusive until it.endExclusive }
}

enum class QuranWordTapAction { SHOW_MEANING }
enum class QuranWordLongPressAction { OPEN_TAFSIR, SHARE_AYAH, COPY_WORD, BOOKMARK_AYAH }

data class QuranTranslationAttribution(
    val text: String,
    val translatorOrPublisher: String,
    val edition: String,
    val sourceUrl: String,
    val licenseName: String
) {
    init {
        require(text.isNotBlank())
        require(translatorOrPublisher.isNotBlank() && edition.isNotBlank())
        require(sourceUrl.startsWith("https://") && licenseName.isNotBlank())
    }
}

/** Input contract for the share-image renderer; Quran text is passed through unchanged. */
data class QuranAyahSharePayload(
    val surahArabicName: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val exactArabicText: String,
    val translation: QuranTranslationAttribution? = null,
    val quranTextSourceName: String,
    val quranTextSourceUrl: String
) {
    init {
        require(surahArabicName.isNotBlank())
        require(surahNumber in 1..114 && ayahNumber > 0)
        require(exactArabicText.isNotBlank())
        require(quranTextSourceName.isNotBlank() && quranTextSourceUrl.startsWith("https://"))
    }

    fun caption(): String = buildString {
        append(surahArabicName).append(" — الآية ").append(ayahNumber)
        append("\n").append(exactArabicText)
        translation?.let {
            append("\n\n").append(it.text)
            append("\nالترجمة: ").append(it.translatorOrPublisher)
            append(" — ").append(it.edition)
        }
        append("\n\nمصدر النص: ").append(quranTextSourceName).append(" — ").append(quranTextSourceUrl)
    }
}
