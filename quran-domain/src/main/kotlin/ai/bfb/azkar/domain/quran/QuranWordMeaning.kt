package ai.bfb.azkar.domain.quran

/**
 * A licensed, source-attributed word-level meaning attached to an exact Quran verse.
 * Offsets are Kotlin String (UTF-16) offsets into the unchanged source ayah text.
 */
/**
 * Compares a verified source word with the same QVP word identity across Quranic editions.
 * Only optional combining marks, tatweel and alif-wasla spelling are normalized; base letters
 * remain significant so a mismatched word is never highlighted.
 */
fun quranWordTextEquivalent(sourceWord: String, displayedWord: String): Boolean =
    normalizeQuranWordText(sourceWord) == normalizeQuranWordText(displayedWord)

private fun normalizeQuranWordText(value: String): String {
    val normalized = java.text.Normalizer.normalize(value.trim(), java.text.Normalizer.Form.NFC)
    val result = StringBuilder(normalized.length)
    var offset = 0
    while (offset < normalized.length) {
        val codePoint = normalized.codePointAt(offset)
        offset += Character.charCount(codePoint)
        if (codePoint == 0x0640 || codePoint == 0x200C || codePoint == 0x200D || codePoint == 0xFEFF) {
            continue
        }
        when (Character.getType(codePoint)) {
            Character.NON_SPACING_MARK.toInt(),
            Character.COMBINING_SPACING_MARK.toInt(),
            Character.ENCLOSING_MARK.toInt(),
            Character.FORMAT.toInt() -> continue
        }
        result.appendCodePoint(if (codePoint == 0x0671) 0x0627 else codePoint)
    }
    return result.toString()
}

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

    /** Exact QVP identity: surah:ayah:word-in-ayah. */
    val qvpWordKey: String get() = "$surahNumber:$ayahNumber:$wordIndex"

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
        require(words.zipWithNext().all { (a, b) ->
            a.wordIndex < b.wordIndex && a.endExclusive <= b.startInclusive
        })
    }

    /** Exact QVP identities and unchanged source words for the verified difficult-word overlay. */
    fun difficultWordHighlights(): Map<String, String> = words.asSequence()
        .filter { it.isDifficultWord && it.matches(exactAyahText) }
        .associate { it.qvpWordKey to it.exactWord }

    fun meaningAtOffset(offset: Int): QuranWordMeaning? =
        words.firstOrNull { offset in it.startInclusive until it.endExclusive }
}

/** A normal tap on a highlighted word opens its meaning. */
enum class QuranWordTapAction { SHOW_MEANING }

sealed interface QuranAyahLongPressTarget {
    data class DifficultWord(val meaning: QuranWordMeaning) : QuranAyahLongPressTarget
    data object WholeAyah : QuranAyahLongPressTarget
}

/** Distinguishes the word context menu from the separate ayah share menu by exact text offset. */
object QuranAyahGestureResolver {
    fun resolveLongPress(offset: Int, meanings: QuranAyahWordMeanings?): QuranAyahLongPressTarget {
        val word = meanings?.meaningAtOffset(offset)?.takeIf { it.isDifficultWord }
        return if (word != null) QuranAyahLongPressTarget.DifficultWord(word)
        else QuranAyahLongPressTarget.WholeAyah
    }
}

/** The long-press menu on a highlighted word contains only the requested word actions. */
enum class QuranWordLongPressAction { OPEN_TAFSIR, READ_WORD_ALOUD }

/** Long-pressing an ayah opens its dedicated sharing choices. */
enum class QuranAyahLongPressAction { OPEN_SHARE_OPTIONS }

/** Share-card templates; the renderer must preserve the source ayah string exactly. */
enum class QuranAyahShareTemplate(val arabicName: String, val aspectRatio: String) {
    MADINAH_CLASSIC("مصحفي كلاسيكي", "4:5"),
    ORNATE_FRAME("إطار زخرفي", "4:5"),
    MINIMAL_ELEGANT("بسيط وأنيق", "1:1"),
    NIGHT_SKY("ليلي هادئ", "4:5"),
    WARM_PARCHMENT("ورق دافئ", "4:5"),
    STORY_VERTICAL("قصة عمودية", "9:16")
}

data class QuranTranslationAttribution(
    val text: String,
    val translatorOrPublisher: String,
    val edition: String,
    val sourceUrl: String,
    val licenseName: String,
    val licenseUrl: String
) {
    init {
        require(text.isNotBlank())
        require(translatorOrPublisher.isNotBlank() && edition.isNotBlank())
        require(sourceUrl.startsWith("https://") && licenseName.isNotBlank() && licenseUrl.startsWith("https://"))
    }
}

/** Source-attributed offline tafsir excerpt attached to a single shared ayah. */
data class QuranTafsirAttribution(
    val text: String,
    val authorOrPublisher: String,
    val edition: String,
    val sourceUrl: String,
    val licenseName: String,
    val licenseUrl: String
) {
    init {
        require(text.isNotBlank())
        require(authorOrPublisher.isNotBlank() && edition.isNotBlank())
        require(sourceUrl.startsWith("https://") && licenseName.isNotBlank() && licenseUrl.startsWith("https://"))
    }

    companion object {
        fun fromVerifiedManifest(
            text: String,
            manifest: TafsirPackageManifest,
            surahNumber: Int? = null,
            ayahNumber: Int? = null
        ): QuranTafsirAttribution {
            require((surahNumber == null) == (ayahNumber == null)) {
                "Both surah and ayah are required for exact tafsir attribution."
            }
            val fallbackKey = if (surahNumber != null && ayahNumber != null) "${surahNumber}:${ayahNumber}" else null
            val fallback = manifest.fallbackSource.takeIf { fallbackKey != null && fallbackKey in manifest.fallbackAyahs }
            return if (fallback != null) {
                QuranTafsirAttribution(
                    text = text,
                    authorOrPublisher = "${fallback.bookName} — ${fallback.publisher} — التحقيق: ${fallback.editor}",
                    edition = "${fallback.edition} — كتاب ${fallback.sourceBookId} — ${fallback.dumpVersion}",
                    sourceUrl = fallback.sourceUrl,
                    licenseName = manifest.licenseName,
                    licenseUrl = manifest.licenseUrl
                )
            } else {
                QuranTafsirAttribution(
                    text = text,
                    authorOrPublisher = manifest.authorOrPublisher,
                    edition = manifest.version,
                    sourceUrl = manifest.sourceUrl,
                    licenseName = manifest.licenseName,
                    licenseUrl = manifest.licenseUrl
                )
            }
        }
    }
}

/** Input contract for the share-image renderer; Quran text is passed through unchanged. */
data class QuranAyahSharePayload(
    val surahArabicName: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val exactArabicText: String,
    val translation: QuranTranslationAttribution? = null,
    val tafsir: QuranTafsirAttribution? = null,
    val quranTextSourceName: String,
    val quranTextSourceUrl: String,
    val quranTextLicenseName: String,
    val quranTextLicenseUrl: String,
    val wordMeanings: String? = null,
    val wordMeaningsSource: String? = null
) {
    init {
        require(surahArabicName.isNotBlank())
        require(surahNumber in 1..114 && ayahNumber > 0)
        require(exactArabicText.isNotBlank())
        require(quranTextSourceName.isNotBlank() && quranTextSourceUrl.startsWith("https://"))
        require(quranTextLicenseName.isNotBlank() && quranTextLicenseUrl.startsWith("https://"))
    }

    companion object {
        /**
         * Multi-image shares carry concise verse references and deduplicated source/licence
         * metadata. Full Quran, translation and tafsir text already lives on each image;
         * duplicating it in EXTRA_TEXT can exceed target-app and Android Sharesheet limits.
         */
        fun batchCaption(payloads: List<QuranAyahSharePayload>): String {
            require(payloads.isNotEmpty())
            val ordered = payloads.distinctBy { it.surahNumber to it.ayahNumber }
                .sortedWith(compareBy<QuranAyahSharePayload> { it.surahNumber }.thenBy { it.ayahNumber })
            val references = ordered.joinToString("، ") {
                "${it.surahArabicName} (${it.surahNumber}) — آية ${it.ayahNumber}"
            }
            val sources = ordered.flatMap { payload ->
                buildList {
                    add("النص القرآني: ${payload.quranTextSourceName} — ${payload.quranTextLicenseName} — ${payload.quranTextSourceUrl} — ${payload.quranTextLicenseUrl}")
                    payload.translation?.let {
                        add("الترجمة: ${it.translatorOrPublisher} — ${it.edition} — ${it.licenseName} — ${it.sourceUrl} — ${it.licenseUrl}")
                    }
                    payload.tafsir?.let {
                        add("التفسير: ${it.authorOrPublisher} — ${it.edition} — ${it.licenseName} — ${it.sourceUrl} — ${it.licenseUrl}")
                    }
                    payload.wordMeaningsSource?.takeIf { it.isNotBlank() }?.let {
                        add("معاني الكلمات: $it")
                    }
                }
            }.distinct()
            return buildString {
                append("بطاقات آيات قرآنية مختارة")
                append("\nالآيات: ").append(references)
                append("\n\nالمصادر والتراخيص:")
                sources.forEach { append("\n").append(it) }
            }
        }
    }

    fun caption(): String = buildString {
        append(surahArabicName).append(" (").append(surahNumber).append(") — الآية ").append(ayahNumber)
        append("\n").append(exactArabicText)
        wordMeanings?.takeIf { it.isNotBlank() }?.let { append("\n\nمعاني الكلمات:\n").append(it) }
        wordMeaningsSource?.takeIf { it.isNotBlank() }?.let { append("\nمصادر المعاني:\n").append(it) }
        translation?.let {
            append("\n\n").append(it.text)
            append("\nالترجمة: ").append(it.translatorOrPublisher)
            append(" — ").append(it.edition)
            append("\nمصدر الترجمة: ").append(it.sourceUrl)
            append(" — ").append(it.licenseName)
            append(" — ").append(it.licenseUrl)
        }
        tafsir?.let {
            append("\n\nالتفسير: ").append(it.text)
            append("\n").append(it.authorOrPublisher).append(" — ").append(it.edition)
            append("\nمصدر التفسير: ").append(it.sourceUrl)
            append(" — ").append(it.licenseName).append(" — ").append(it.licenseUrl)
        }
        append("\n\nمصدر النص: ").append(quranTextSourceName).append(" — ").append(quranTextSourceUrl)
        append("\nترخيص النص: ").append(quranTextLicenseName).append(" — ").append(quranTextLicenseUrl)
    }
}
