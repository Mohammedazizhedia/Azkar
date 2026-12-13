package ai.bfb.azkar.domain.personal

import ai.bfb.azkar.domain.quran.QuranAyah
import ai.bfb.azkar.domain.quran.QuranPackageManifest
import ai.bfb.azkar.domain.quran.QuranRiwaya
import ai.bfb.azkar.domain.quran.QuranScript
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PersonalDhikrLibraryTest {
    private val source = PersonalDhikrQuranSource(
        packageId = "quran.hafs.uthmani",
        packageDisplayName = "Hafs Uthmani",
        sourceName = "Quran source",
        sourceUrl = "https://example.org/quran",
        licenseName = "Quran text license",
        licenseUrl = "https://example.org/license",
        sourceVersion = "0.7.0",
        packagePayloadSha256 = "a".repeat(64),
        riwaya = QuranRiwaya.HAFS_AN_ASIM,
        script = QuranScript.UTHMANI,
        ayahs = listOf(
            PersonalDhikrAyahSnapshot(1, "الفاتحة", 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"),
            PersonalDhikrAyahSnapshot(1, "الفاتحة", 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ")
        )
    )

    @Test fun manualRecordRoundTripsWithoutQuranMetadata() {
        val record = PersonalDhikrRecord(
            id = "personal:one", title = "تسبيح", text = "سُبْحَانَ اللَّهِ",
            defaultRepetitionCount = 33, benefitOrNotes = "ملاحظة",
            sourceKind = PersonalDhikrSourceKind.MANUAL,
            createdAtEpochMillis = 10, updatedAtEpochMillis = 10
        )
        val decoded = PersonalDhikrLibraryJsonCodec.decode(
            PersonalDhikrLibraryJsonCodec.encode(PersonalDhikrLibrary(listOf(record)))
        )
        assertEquals(record, decoded.records.single())
        assertTrue(decoded.records.single().isTextEditable)
    }

    @Test fun quranSelectionPreservesExactOrderedTextAndProvenance() {
        val record = PersonalDhikrRecord.fromQuranSelection(
            id = "personal:quran:1", title = null, source = source,
            defaultRepetitionCount = 1, createdAtEpochMillis = 20
        )
        assertEquals(source.exactCombinedText(), record.text)
        assertEquals("1:1-2", record.sourceLocator)
        assertFalse(record.isTextEditable)
        val decoded = PersonalDhikrLibraryJsonCodec.decode(
            PersonalDhikrLibraryJsonCodec.encode(PersonalDhikrLibrary(listOf(record)))
        ).records.single()
        assertEquals(record, decoded)
    }

    @Test fun rejectsQuranTextThatDoesNotMatchSourceAyat() {
        assertFailsWith<IllegalArgumentException> {
            PersonalDhikrRecord(
                id = "bad", title = null, text = "نص مختلف",
                defaultRepetitionCount = 1, sourceKind = PersonalDhikrSourceKind.QURAN,
                quranSource = source, createdAtEpochMillis = 1, updatedAtEpochMillis = 1
            )
        }
    }

    @Test fun rejectsDuplicateOrOutOfOrderAyat() {
        assertFailsWith<IllegalArgumentException> {
            source.copy(ayahs = listOf(source.ayahs[1], source.ayahs[0]))
        }
        assertFailsWith<IllegalArgumentException> {
            source.copy(ayahs = listOf(source.ayahs[0], source.ayahs[0]))
        }
    }

    @Test fun rejectsMissingQuranMetadataAndInvalidRepetition() {
        assertFailsWith<IllegalArgumentException> {
            PersonalDhikrRecord(
                id = "quran-without-source", title = null, text = "آية",
                defaultRepetitionCount = 1, sourceKind = PersonalDhikrSourceKind.QURAN,
                createdAtEpochMillis = 1, updatedAtEpochMillis = 1
            )
        }
        assertFailsWith<IllegalArgumentException> {
            PersonalDhikrRecord(
                id = "bad-count", title = null, text = "ذكر",
                defaultRepetitionCount = 0, createdAtEpochMillis = 1, updatedAtEpochMillis = 1
            )
        }
    }

    @Test fun rejectsUnknownSchemaAndDuplicateIds() {
        assertFailsWith<IllegalArgumentException> {
            PersonalDhikrLibraryJsonCodec.decode("""{"schemaVersion":99,"records":[]}""")
        }
        val record = PersonalDhikrRecord(
            id = "same", title = null, text = "ذكر", defaultRepetitionCount = 1,
            createdAtEpochMillis = 1, updatedAtEpochMillis = 1
        )
        assertFailsWith<IllegalArgumentException> {
            PersonalDhikrLibrary(listOf(record, record))
        }
    }


    @Test fun factoryCopiesExactAyatAndAttributionFromVerifiedPackageMetadata() {
        val manifest = QuranPackageManifest(
            packageId = "quran.hafs.uthmani", displayName = "Hafs Uthmani",
            riwaya = QuranRiwaya.HAFS_AN_ASIM, script = QuranScript.UTHMANI,
            sourceName = "Quran source", sourceUrl = "https://example.org/quran",
            licenseName = "Quran text license", licenseUrl = "https://example.org/license",
            sourceVersion = "0.7.0", sha256 = "b".repeat(64),
            surahCount = 114, ayahCount = 6236, includesTajweedMetadata = false
        )
        val ayahs = listOf(
            QuranAyah(1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", 1, 1, 1),
            QuranAyah(1, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", 1, 1, 1),
            QuranAyah(1, 3, "الرَّحْمَٰنِ الرَّحِيمِ", 1, 1, 1)
        )
        val copied = PersonalDhikrQuranSource.fromVerifiedPackage(
            manifest, mapOf(1 to "الفاتحة"), ayahs, listOf(1 to 3, 1 to 1)
        )
        assertEquals(listOf(1, 3), copied.ayahs.map { it.ayahNumber })
        assertEquals(ayahs[0].text + "\n" + ayahs[2].text, copied.exactCombinedText())
        assertEquals("1:1,1:3", PersonalDhikrRecord.fromQuranSelection(
            "personal:quran:range", null, copied, 1, createdAtEpochMillis = 30
        ).sourceLocator)
        assertEquals(manifest.sha256, copied.packagePayloadSha256)
    }

    @Test fun factoryRejectsAyahOutsideVerifiedPackage() {
        val manifest = QuranPackageManifest(
            packageId = "quran.hafs.uthmani", displayName = "Hafs Uthmani",
            riwaya = QuranRiwaya.HAFS_AN_ASIM, script = QuranScript.UTHMANI,
            sourceName = "Quran source", sourceUrl = "https://example.org/quran",
            licenseName = "Quran text license", licenseUrl = "https://example.org/license",
            sourceVersion = "0.7.0", sha256 = "c".repeat(64),
            surahCount = 114, ayahCount = 6236, includesTajweedMetadata = false
        )
        assertFailsWith<IllegalArgumentException> {
            PersonalDhikrQuranSource.fromVerifiedPackage(
                manifest, mapOf(1 to "الفاتحة"),
                listOf(QuranAyah(1, 1, "آية", 1, 1, 1)), listOf(1 to 2)
            )
        }
    }

    @Test fun sourceCanBeManualOrExternalWithoutPretendingItIsVerified() {
        val record = PersonalDhikrRecord(
            id = "external:1", title = "ذكر من مصدر خارجي", text = "نص",
            defaultRepetitionCount = 3, sourceKind = PersonalDhikrSourceKind.EXTERNAL,
            sourceLabel = "مصدر أرسله المستخدم", sourceLocator = "صفحة 12",
            authenticationNote = "بيانات التوثيق كما أدخلها المستخدم",
            createdAtEpochMillis = 5, updatedAtEpochMillis = 5
        )
        assertNull(record.quranSource)
        assertEquals(PersonalDhikrSourceKind.EXTERNAL, record.sourceKind)
    }
}
