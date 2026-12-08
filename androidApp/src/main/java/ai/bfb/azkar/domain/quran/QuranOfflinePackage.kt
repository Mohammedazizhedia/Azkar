package ai.bfb.azkar.domain.quran

private val EXPECTED_HAFS_AYAH_COUNTS = listOf(
    7,286,200,176,120,165,206,75,129,109,123,111,43,52,99,128,111,110,98,135,
    112,78,118,64,77,227,93,88,69,60,34,30,73,54,45,83,182,88,75,85,54,53,89,
    59,37,35,38,29,18,45,60,49,62,55,78,96,29,22,24,13,14,11,11,18,12,12,30,
    52,52,44,28,28,20,56,40,31,50,40,46,42,29,19,36,25,22,17,19,26,30,20,15,
    21,11,8,8,19,5,8,8,11,11,8,3,9,5,4,7,3,6,3,5,4,5,6
)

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
    val translation: QuranTranslationPackage? = null,
    val tajweedRanges: Map<Pair<Int, Int>, List<TajweedRange>> = emptyMap()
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
        require(EXPECTED_HAFS_AYAH_COUNTS.indices.all { index -> bySurah[index + 1]?.size == EXPECTED_HAFS_AYAH_COUNTS[index] })
        require(bySurah.values.all { verses ->
            verses.first().ayahNumber == 1 &&
                verses.zipWithNext().all { (a, b) -> b.ayahNumber == a.ayahNumber + 1 }
        })
        val pages = ayahs.map { it.pageNumber }.distinct()
        require(pages == (1..604).toList()) { "The offline package must map all 604 Madinah pages" }
        require(ayahs.zipWithNext().all { (a, b) -> b.pageNumber >= a.pageNumber })
        val juzNumbers = ayahs.map { it.juzNumber }.distinct()
        require(juzNumbers == (1..30).toList()) { "The offline package must map all 30 Juz in Quran order" }
        require(ayahs.zipWithNext().all { (a, b) -> b.juzNumber >= a.juzNumber }) {
            "Juz metadata must not move backwards through the Quran"
        }
        val hizbQuarters = ayahs.map { it.hizbQuarter }.distinct()
        require(hizbQuarters == (1..240).toList()) { "The offline package must map all 240 Hizb quarters in Quran order" }
        require(ayahs.zipWithNext().all { (a, b) -> b.hizbQuarter >= a.hizbQuarter }) {
            "Hizb-quarter metadata must not move backwards through the Quran"
        }
        val ayahByKey = ayahs.associateBy { it.surahNumber to it.ayahNumber }
        require(wordMeanings.keys.all { it in ayahByKey })
        require(wordMeanings.all { (key, meanings) ->
            val ayah = ayahByKey[key] ?: return@all false
            meanings.surahNumber == key.first && meanings.ayahNumber == key.second && meanings.exactAyahText == ayah.text
        })
        require(manifest.includesWordMeanings == wordMeanings.isNotEmpty())
        require(manifest.includesTranslation == (translation != null))
        require(translation == null || translation.ayahTexts.keys == ayahByKey.keys)
        require(manifest.includesTajweedMetadata == tajweedRanges.isNotEmpty())
        require(tajweedRanges.keys.all { it in ayahByKey })
        require(tajweedRanges.all { (key, ranges) ->
            val ayah = ayahByKey[key] ?: return@all false
            ranges.all { it.endExclusive <= ayah.text.length } &&
                ranges.zipWithNext().all { (a, b) -> a.startInclusive <= b.startInclusive }
        })
    }

    fun page(pageNumber: Int): List<QuranAyahDisplay> {
        require(pageNumber in 1..604)
        return ayahs.asSequence()
            .filter { it.pageNumber == pageNumber }
            .map { ayah -> QuranAyahDisplay(ayah, tajweedRanges[ayah.surahNumber to ayah.ayahNumber].orEmpty()) }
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
