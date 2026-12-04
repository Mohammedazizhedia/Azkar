package ai.bfb.azkar.domain.quran

data class QuranTranslationPackage(
    val translatorOrPublisher: String,
    val edition: String,
    val sourceUrl: String,
    val licenseName: String,
    val licenseUrl: String,
    val ayahTexts: Map<Pair<Int, Int>, String>
) {
    init {
        require(translatorOrPublisher.isNotBlank() && edition.isNotBlank())
        require(sourceUrl.startsWith("https://"))
        require(licenseName.isNotBlank() && licenseUrl.startsWith("https://"))
        require(ayahTexts.isNotEmpty() && ayahTexts.values.all { it.isNotBlank() })
    }

    fun attributionFor(key: Pair<Int, Int>): QuranTranslationAttribution? =
        ayahTexts[key]?.let { text ->
            QuranTranslationAttribution(text, translatorOrPublisher, edition, sourceUrl, licenseName, licenseUrl)
        }
}

data class QuranOfflinePackage(
    val manifest: QuranPackageManifest,
    val ayahs: List<QuranAyah>,
    val surahArabicNames: Map<Int, String>,
    val wordMeanings: Map<Pair<Int, Int>, QuranAyahWordMeanings> = emptyMap(),
    val translation: QuranTranslationPackage? = null
) {
    init {
        require(ayahs.size == manifest.ayahCount)
        require(surahArabicNames.keys == (1..114).toSet())
        require(surahArabicNames.values.all { it.isNotBlank() })
        require(ayahs.map { it.surahNumber to it.ayahNumber }.distinct().size == ayahs.size)
        require(ayahs.zipWithNext().all { (a, b) ->
            b.surahNumber > a.surahNumber ||
                (b.surahNumber == a.surahNumber && b.ayahNumber == a.ayahNumber + 1)
        })
        val bySurah = ayahs.groupBy { it.surahNumber }
        require(bySurah.keys == (1..114).toSet())
        require(bySurah.values.all { verses ->
            verses.first().ayahNumber == 1 &&
                verses.zipWithNext().all { (a, b) -> b.ayahNumber == a.ayahNumber + 1 }
        })
        val pages = ayahs.map { it.pageNumber }.distinct()
        require(pages == (1..604).toList()) { "The offline package must map all 604 Madinah pages" }
        require(ayahs.zipWithNext().all { (a, b) -> b.pageNumber >= a.pageNumber })
        val ayahByKey = ayahs.associateBy { it.surahNumber to it.ayahNumber }
        require(wordMeanings.keys.all { it in ayahByKey })
        require(wordMeanings.all { (key, meanings) ->
            val ayah = ayahByKey[key] ?: return@all false
            meanings.surahNumber == key.first && meanings.ayahNumber == key.second && meanings.exactAyahText == ayah.text
        })
        require(manifest.includesWordMeanings == wordMeanings.isNotEmpty())
        require(manifest.includesTranslation == (translation != null))
        require(translation == null || translation.ayahTexts.keys == ayahByKey.keys)
    }

    fun page(pageNumber: Int): List<QuranAyahDisplay> {
        require(pageNumber in 1..604)
        return ayahs.asSequence()
            .filter { it.pageNumber == pageNumber }
            .map { QuranAyahDisplay(it) }
            .toList()
    }

    fun sharePayload(ayah: QuranAyah): QuranAyahSharePayload =
        QuranAyahSharePayload(
            surahArabicName = requireNotNull(surahArabicNames[ayah.surahNumber]),
            surahNumber = ayah.surahNumber,
            ayahNumber = ayah.ayahNumber,
            exactArabicText = ayah.text,
            quranTextSourceName = manifest.sourceName,
            quranTextSourceUrl = manifest.sourceUrl,
            quranTextLicenseName = manifest.licenseName,
            quranTextLicenseUrl = manifest.licenseUrl,
            translation = translation?.attributionFor(ayah.surahNumber to ayah.ayahNumber)
        )
}
