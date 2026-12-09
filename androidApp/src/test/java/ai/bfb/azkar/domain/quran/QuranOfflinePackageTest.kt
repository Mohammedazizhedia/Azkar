package ai.bfb.azkar.domain.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranOfflinePackageTest {
    private val counts = listOf(
        7,286,200,176,120,165,206,75,129,109,123,111,43,52,99,128,111,110,98,135,
        112,78,118,64,77,227,93,88,69,60,34,30,73,54,45,83,182,88,75,85,54,53,89,
        59,37,35,38,29,18,45,60,49,62,55,78,96,29,22,24,13,14,11,11,18,12,12,30,
        52,52,44,28,28,20,56,40,31,50,40,46,42,29,19,36,25,22,17,19,26,30,20,15,
        21,11,8,8,19,5,8,8,11,11,8,3,9,5,4,7,3,6,3,5,4,5,6
    )

    private fun validPackage(): QuranOfflinePackage {
        val total = counts.sum()
        val ayahs = buildList {
            var global = 0
            counts.forEachIndexed { surahIndex, count ->
                for (ayah in 1..count) {
                    val page = (global * 604 / total + 1).coerceIn(1, 604)
                    val juz = (global * 30 / total + 1).coerceIn(1, 30)
                    val hizb = (global * 240 / total + 1).coerceIn(1, 240)
                    add(QuranAyah(surahIndex + 1, ayah, "نص اختبار", page, juz, hizb))
                    global++
                }
            }
        }
        val names = (1..114).associateWith { "اسم سورة اختبار $it" }
        val manifest = QuranPackageManifest(
            packageId = "fixture", displayName = "Fixture",
            riwaya = QuranRiwaya.HAFS_AN_ASIM, script = QuranScript.UTHMANI,
            sourceName = "Test source", sourceUrl = "https://example.org/source",
            licenseName = "Test license", licenseUrl = "https://example.org/license",
            sourceVersion = "test", sha256 = "0".repeat(64),
            surahCount = 114, ayahCount = 6236, includesTajweedMetadata = false
        )
        return QuranOfflinePackage(manifest, ayahs, names)
    }

    @Test fun validatesCompleteSurahAndMadinahPageCoverage() {
        val pkg = validPackage()
        assertEquals(6236, pkg.ayahs.size)
        assertEquals(114, pkg.surahArabicNames.size)
        assertEquals(1, pkg.page(1).first().ayah.pageNumber)
        assertEquals(604, pkg.page(604).last().ayah.pageNumber)
    }

    @Test fun exposesVerifiedTajweedRangesOnPageDisplay() {
        val base = validPackage()
        val ranges = mapOf((1 to 1) to listOf(TajweedRange(0, 2, TajweedRule.GHUNNAH)))
        val withTajweed = base.copy(
            manifest = base.manifest.copy(
                includesTajweedMetadata = true,
                tajweedSourceName = "Test tajweed source",
                tajweedSourceUrl = "https://example.org/tajweed",
                tajweedLicenseName = "Test tajweed license",
                tajweedLicenseUrl = "https://example.org/tajweed-license"
            ),
            tajweedRanges = ranges
        )
        assertEquals(ranges.getValue(1 to 1), withTajweed.page(1).first().tajweedRanges)
        assertThrows(IllegalArgumentException::class.java) {
            base.copy(tajweedRanges = ranges)
        }
    }

    @Test fun createsSharePayloadWithSourceAndSurahName() {
        val pkg = validPackage()
        val first = pkg.ayahs.first()
        val payload = pkg.sharePayload(first)
        assertEquals("اسم سورة اختبار 1", payload.surahArabicName)
        assertEquals(first.text, payload.exactArabicText)
        assertEquals("Test source", payload.quranTextSourceName)
        assertEquals("Test license", payload.quranTextLicenseName)
        assertEquals("https://example.org/license", payload.quranTextLicenseUrl)
    }


    @Test fun validatesLicensedWordMeaningsAgainstExactAyahText() {
        val base = validPackage()
        val gloss = QuranWordMeaning(
            surahNumber = 1, ayahNumber = 1, wordIndex = 1,
            startInclusive = 0, endExclusive = 2,
            exactWord = "نص", meaningArabic = "لفظ للتجربة",
            sourceName = "Test glossary", sourceUrl = "https://example.org/glossary",
            licenseName = "Test redistribution license", licenseUrl = "https://example.org/license",
            edition = "Test edition"
        )
        val index = QuranAyahWordMeanings(1, 1, "نص اختبار", listOf(gloss))
        val packageWithMeanings = base.copy(
            manifest = base.manifest.copy(includesWordMeanings = true),
            wordMeanings = mapOf((1 to 1) to index)
        )
        assertEquals(gloss, packageWithMeanings.wordMeanings[1 to 1]?.meaningAtOffset(1))
        assertThrows(IllegalArgumentException::class.java) {
            base.copy(wordMeanings = mapOf((1 to 1) to index))
        }
    }


    @Test fun attachesCompleteLicensedTranslationToSharePayload() {
        val base = validPackage()
        val translation = QuranTranslationPackage(
            translatorOrPublisher = "Test Publisher",
            edition = "Test translation edition",
            sourceUrl = "https://example.org/translation",
            licenseName = "Test translation license",
            licenseUrl = "https://example.org/translation-license",
            ayahTexts = base.ayahs.associate { (it.surahNumber to it.ayahNumber) to "Translated meaning" }
        )
        val withTranslation = base.copy(
            manifest = base.manifest.copy(includesTranslation = true),
            translation = translation
        )
        val payload = withTranslation.sharePayload(withTranslation.ayahs.first())
        assertEquals("Translated meaning", payload.translation?.text)
        assertEquals("Test Publisher", payload.translation?.translatorOrPublisher)
        assertEquals("https://example.org/translation-license", payload.translation?.licenseUrl)
        assertThrows(IllegalArgumentException::class.java) {
            base.copy(translation = translation)
        }
    }


    @Test fun rejectsACompleteCountWithWrongAyahDistributionAcrossSurahs() {
        val valid = validPackage()
        val changed = valid.ayahs.filterNot { it.surahNumber == 1 && it.ayahNumber == 7 }.toMutableList()
        val lastBaqarah = changed.indexOfLast { it.surahNumber == 2 }
        val previous = changed[lastBaqarah]
        changed.add(lastBaqarah + 1, QuranAyah(2, 287, "نص اختبار", previous.pageNumber, previous.juzNumber, previous.hizbQuarter))
        assertEquals(6236, changed.size)
        assertThrows(IllegalArgumentException::class.java) {
            valid.copy(ayahs = changed)
        }
    }

    @Test fun rejectsMissingPageOrSurahCoverage() {
        val valid = validPackage()
        assertThrows(IllegalArgumentException::class.java) {
            valid.copy(ayahs = valid.ayahs.dropLast(1))
        }
        assertThrows(IllegalArgumentException::class.java) {
            valid.copy(surahArabicNames = valid.surahArabicNames - 114)
        }
    }
    @Test fun rejectsMissingJuzOrHizbCoverage() {
        val valid = validPackage()
        val missingLastJuz = valid.ayahs.map { ayah ->
            if (ayah.juzNumber == 30) ayah.copy(juzNumber = 29) else ayah
        }
        assertThrows(IllegalArgumentException::class.java) {
            valid.copy(ayahs = missingLastJuz)
        }
        val missingLastHizbQuarter = valid.ayahs.map { ayah ->
            if (ayah.hizbQuarter == 240) ayah.copy(hizbQuarter = 239) else ayah
        }
        assertThrows(IllegalArgumentException::class.java) {
            valid.copy(ayahs = missingLastHizbQuarter)
        }
    }

    @Test fun rejectsJuzAndHizbMetadataThatMovesBackwards() {
        val valid = validPackage()
        val outOfOrderJuz = valid.ayahs.toMutableList().apply {
            this[1000] = this[1000].copy(juzNumber = 30)
        }
        assertThrows(IllegalArgumentException::class.java) {
            valid.copy(ayahs = outOfOrderJuz)
        }

        val outOfOrderHizb = valid.ayahs.toMutableList().apply {
            this[1000] = this[1000].copy(hizbQuarter = 240)
        }
        assertThrows(IllegalArgumentException::class.java) {
            valid.copy(ayahs = outOfOrderHizb)
        }
    }


    @Test fun rejectsInvalidSurahNumbersAndBlankSurahNames() {
        val valid = validPackage()
        val invalidSurah = valid.ayahs.toMutableList().apply {
            this[0] = this[0].copy(surahNumber = 0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            valid.copy(ayahs = invalidSurah)
        }
        assertThrows(IllegalArgumentException::class.java) {
            valid.copy(surahArabicNames = valid.surahArabicNames + (57 to " "))
        }
    }

    @Test fun rejectsAyahSequenceGapsAndSurahOrderDiscontinuities() {
        val valid = validPackage()
        val missingMiddleAyah = valid.ayahs.toMutableList().apply {
            this[100] = this[100].copy(ayahNumber = this[100].ayahNumber + 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            valid.copy(ayahs = missingMiddleAyah)
        }

        val skippedSurah = valid.ayahs.toMutableList().apply {
            val firstAyahOfSurahTwo = indexOfFirst { it.surahNumber == 2 }
            this[firstAyahOfSurahTwo] = this[firstAyahOfSurahTwo].copy(surahNumber = 3)
        }
        assertThrows(IllegalArgumentException::class.java) {
            valid.copy(ayahs = skippedSurah)
        }
    }

    @Test fun rejectsPageMetadataThatMovesBackwards() {
        val valid = validPackage()
        val outOfOrderPages = valid.ayahs.toMutableList().apply {
            this[1000] = this[1000].copy(pageNumber = 604)
        }
        assertThrows(IllegalArgumentException::class.java) {
            valid.copy(ayahs = outOfOrderPages)
        }
    }

}
