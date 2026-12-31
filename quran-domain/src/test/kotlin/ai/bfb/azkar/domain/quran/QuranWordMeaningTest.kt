package ai.bfb.azkar.domain.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranWordMeaningTest {
    private val gloss = QuranWordMeaning(
        surahNumber = 1, ayahNumber = 1, wordIndex = 2,
        startInclusive = 7, endExclusive = 19,
        exactWord = "الرَّحْمَٰنِ", meaningArabic = "واسع الرحمة",
        sourceName = "معجم معاني ألفاظ القرآن", sourceUrl = "https://example.org/words",
        licenseName = "Verified redistribution terms", licenseUrl = "https://example.org/license",
        edition = "Arabic sample edition"
    )

    @Test fun qvpWordAlignmentIgnoresOptionalArabicMarksButPreservesLetters() {
        assertEquals(true, quranWordTextEquivalent("الرَّحْمَٰنِ", "الرحمن"))
        assertEquals(true, quranWordTextEquivalent("ٱلرَّحْمَٰنِ", "الرحمن"))
        assertEquals(false, quranWordTextEquivalent("الرَّحْمَٰنِ", "الرَّحِيمِ"))
        assertEquals(false, quranWordTextEquivalent("الرحمن", "الرحيم"))
    }

    @Test fun validatesExactVerseOffsetsAndFindsMeaningByTapOffset() {
        val ayah = "بِسْمِ الرَّحْمَٰنِ الرَّحِيمِ"
        val index = QuranAyahWordMeanings(1, 1, ayah, listOf(gloss))
        assertEquals(gloss, index.meaningAtOffset(8))
        assertEquals("1:1:2", gloss.qvpWordKey)
        assertEquals("1:1:27", gloss.copy(wordIndex = 27).qvpWordKey)
        assertNull(index.meaningAtOffset(0))
    }


    @Test fun longPressOnHighlightedWordAndOnAyahResolveToDifferentTargets() {
        val ayah = "بِسْمِ الرَّحْمَٰنِ الرَّحِيمِ"
        val meanings = QuranAyahWordMeanings(1, 1, ayah, listOf(gloss))
        assertEquals(
            QuranAyahLongPressTarget.DifficultWord(gloss),
            QuranAyahGestureResolver.resolveLongPress(8, meanings)
        )
        assertEquals(
            QuranAyahLongPressTarget.WholeAyah,
            QuranAyahGestureResolver.resolveLongPress(0, meanings)
        )
        assertEquals(
            QuranAyahLongPressTarget.WholeAyah,
            QuranAyahGestureResolver.resolveLongPress(0, null)
        )
    }

    @Test fun difficultWordHighlightsUseOnlyExactDifficultWordsAndQvpIdentity() {
        val ayah = "بِسْمِ الرَّحْمَٰنِ الرَّحِيمِ"
        val easyWord = "بِسْمِ"
        val easyStart = ayah.indexOf(easyWord)
        val easy = gloss.copy(wordIndex = 1, startInclusive = easyStart,
            endExclusive = easyStart + easyWord.length, exactWord = easyWord, isDifficultWord = false)
        val index = QuranAyahWordMeanings(1, 1, ayah, listOf(easy, gloss))
        assertEquals(mapOf("1:1:2" to "الرَّحْمَٰنِ"), index.difficultWordHighlights())
        val noDifficult = QuranAyahWordMeanings(1, 1, ayah, listOf(easy))
        assertEquals(emptyMap<String, String>(), noDifficult.difficultWordHighlights())
    }

    @Test fun rejectsOffsetsThatDoNotMatchTheExactAyah() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranAyahWordMeanings(1, 1, "بِسْمِ الرَّحِيمِ", listOf(gloss))
        }
    }

    @Test fun wordLongPressOffersTafsirAndReadAloudOnly() {
        assertEquals(
            listOf(QuranWordLongPressAction.OPEN_TAFSIR, QuranWordLongPressAction.READ_WORD_ALOUD),
            QuranWordLongPressAction.values().toList()
        )
        assertEquals(QuranWordTapAction.SHOW_MEANING, QuranWordTapAction.values().single())
    }

    @Test fun ayahLongPressOpensShareChoicesAndTemplatesOfferDifferentLayouts() {
        assertEquals(QuranAyahLongPressAction.OPEN_SHARE_OPTIONS, QuranAyahLongPressAction.values().single())
        assertEquals(6, QuranAyahShareTemplate.values().size)
        assertEquals("9:16", QuranAyahShareTemplate.STORY_VERTICAL.aspectRatio)
    }

    @Test fun shareCaptionContainsSurahNameNumberAyahArabicAndAttributedTranslation() {
        val payload = QuranAyahSharePayload(
            surahArabicName = "الفاتحة", surahNumber = 1, ayahNumber = 2,
            exactArabicText = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
            translation = QuranTranslationAttribution(
                text = "All praise is due to Allah, Lord of the worlds.",
                translatorOrPublisher = "Sample Publisher", edition = "Sample English",
                sourceUrl = "https://example.org/translation", licenseName = "Verified license", licenseUrl = "https://example.org/license"
            ),
            quranTextSourceName = "Tanzil Project",
            quranTextSourceUrl = "https://tanzil.net/",
            quranTextLicenseName = "CC BY 3.0",
            quranTextLicenseUrl = "https://creativecommons.org/licenses/by/3.0/"
        )
        val caption = payload.caption()
        assertEquals(true, caption.contains("الفاتحة (1) — الآية 2"))
        assertEquals(true, caption.contains(payload.exactArabicText))
        assertEquals(true, caption.contains("Sample Publisher"))
        assertEquals(true, caption.contains("https://example.org/translation"))
        assertEquals(true, caption.contains("مصدر النص: Tanzil Project — https://tanzil.net/"))
        assertEquals(true, caption.contains("ترخيص النص: CC BY 3.0"))
        assertEquals(true, caption.contains("https://creativecommons.org/licenses/by/3.0/"))
        assertEquals(true, caption.contains("https://example.org/license"))
    }

    @Test fun batchShareCaptionStaysCompactAndDeduplicatesSourceAttribution() {
        val payloads = (1..30).map { ayah ->
            QuranAyahSharePayload(
                surahArabicName = "البقرة",
                surahNumber = 2,
                ayahNumber = ayah,
                exactArabicText = "نص قرآني ثابت للاختبار.",
                translation = QuranTranslationAttribution(
                    text = "LONG_TRANSLATION ".repeat(500),
                    translatorOrPublisher = "Sample Publisher",
                    edition = "Sample English",
                    sourceUrl = "https://example.org/translation",
                    licenseName = "CC BY 4.0",
                    licenseUrl = "https://creativecommons.org/licenses/by/4.0/"
                ),
                tafsir = QuranTafsirAttribution(
                    text = "LONG_TAFSIR ".repeat(500),
                    authorOrPublisher = "Sample Tafsir",
                    edition = "Verified Edition",
                    sourceUrl = "https://example.org/tafsir",
                    licenseName = "CC BY 4.0",
                    licenseUrl = "https://creativecommons.org/licenses/by/4.0/"
                ),
                quranTextSourceName = "Tanzil",
                quranTextSourceUrl = "https://tanzil.net/",
                quranTextLicenseName = "CC BY 3.0",
                quranTextLicenseUrl = "https://creativecommons.org/licenses/by/3.0/"
            )
        }
        val caption = QuranAyahSharePayload.batchCaption(payloads)
        assertEquals(true, caption.contains("البقرة (2) — آية 30"))
        assertEquals(true, caption.contains("Sample Publisher"))
        assertEquals(true, caption.contains("Sample Tafsir"))
        assertEquals(true, caption.contains("https://creativecommons.org/licenses/by/4.0/"))
        assertEquals(false, caption.contains("LONG_TRANSLATION"))
        assertEquals(false, caption.contains("LONG_TAFSIR"))
        assertEquals(true, caption.length < 5_000)
    }

    @Test fun shareCaptionIncludesTafsirTextAndItsEditionAndLicenseAttribution() {
        val payload = QuranAyahSharePayload(
            surahArabicName = "الفاتحة", surahNumber = 1, ayahNumber = 2,
            exactArabicText = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
            tafsir = QuranTafsirAttribution(
                text = "الثناء على الله بصفات الكمال.",
                authorOrPublisher = "مؤلف التفسير", edition = "الطبعة المحققة",
                sourceUrl = "https://example.org/tafsir", licenseName = "ترخيص النشر", licenseUrl = "https://example.org/tafsir-license"
            ),
            quranTextSourceName = "Tanzil Project",
            quranTextSourceUrl = "https://tanzil.net/",
            quranTextLicenseName = "CC BY 3.0",
            quranTextLicenseUrl = "https://creativecommons.org/licenses/by/3.0/"
        )
        val caption = payload.caption()
        assertEquals(true, caption.contains("التفسير: الثناء على الله بصفات الكمال."))
        assertEquals(true, caption.contains("مؤلف التفسير — الطبعة المحققة"))
        assertEquals(true, caption.contains("https://example.org/tafsir-license"))
    }

    @Test fun tafsirShareAttributionUsesTheVerifiedManifestLicenseAndEditionVerbatim() {
        val manifest = TafsirPackageManifest(
            packageId = "quranpedia-tafsir-al-baghawi",
            edition = TafsirEdition.AL_BAGHAWI,
            authorOrPublisher = "الحسين بن مسعود البغوي • دار طيبة",
            sourceName = "Quranpedia.net",
            sourceUrl = "https://quranpedia.net",
            licenseName = "Quranpedia Official Dump Usage Policy",
            licenseUrl = "https://quranpedia.net/api-docs#usage-policy",
            version = "2026-08-10+verified-2026-12-18",
            sha256 = "a".repeat(64),
            languageTag = "ar",
            isOptionalDownload = true
        )
        val attribution = QuranTafsirAttribution.fromVerifiedManifest("شرح موثق", manifest)
        assertEquals("Quranpedia Official Dump Usage Policy", attribution.licenseName)
        assertEquals(manifest.version, attribution.edition)
        assertEquals(manifest.authorOrPublisher, attribution.authorOrPublisher)
        assertEquals(manifest.licenseUrl, attribution.licenseUrl)
    }

    @Test fun supplementalTafsirAyahsUseTheirExactFallbackEditionAttribution() {
        val manifest = TafsirPackageManifest(
            packageId = "quranpedia-tafsir-ibn-kathir-dar-al-kutub",
            edition = TafsirEdition.IBN_KATHIR,
            authorOrPublisher = "ابن كثير — دار الكتب العلمية",
            sourceName = "Quranpedia.net",
            sourceUrl = "https://quranpedia.net",
            licenseName = "Quranpedia Official Dump Usage Policy",
            licenseUrl = "https://quranpedia.net/api-docs#usage-policy",
            version = "2026-08-10+verified-2026-12-19",
            sha256 = "b".repeat(64),
            fallbackAyahs = setOf("16:73", "82:13", "82:14", "82:15", "82:16", "82:17", "82:18", "82:19"),
            fallbackSource = TafsirFallbackSource(
                sourceName = "Quranpedia.net",
                sourceUrl = "https://quranpedia.net",
                sourceBookId = 136,
                bookName = "تفسير القرآن العظيم",
                publisher = "دار طيبة للنشر والتوزيع",
                edition = "الثانية",
                editor = "سامي سلامة",
                dumpVersion = "2026-08-10"
            )
        )

        val fallback = QuranTafsirAttribution.fromVerifiedManifest("شرح الآية", manifest, 16, 73)
        assertEquals("تفسير القرآن العظيم — دار طيبة للنشر والتوزيع — التحقيق: سامي سلامة", fallback.authorOrPublisher)
        assertEquals("الثانية — كتاب 136 — 2026-08-10", fallback.edition)

        val primary = QuranTafsirAttribution.fromVerifiedManifest("شرح آية أصلية", manifest, 2, 1)
        assertEquals(manifest.authorOrPublisher, primary.authorOrPublisher)
        assertEquals(manifest.version, primary.edition)
    }

    @Test fun tafsirCannotBeAddedWithoutSourceAttribution() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranTafsirAttribution("commentary", "", "edition", "https://example.org", "license", "https://example.org/license")
        }
    }

    @Test fun translationCannotBeAddedWithoutAttribution() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranTranslationAttribution("translated text", "", "edition", "https://example.org", "license", "https://example.org/license")
        }
    }
}
