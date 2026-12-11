package ai.bfb.azkar.domain.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranPackageManifestTest {
    private val hash = "a".repeat(64)

    @Test fun acceptsCompleteHafsManifestWithProvenance() {
        val manifest = QuranPackageManifest(
            packageId = "quran-hafs-uthmani-v1", displayName = "مصحف حفص بالرسم العثماني",
            riwaya = QuranRiwaya.HAFS_AN_ASIM, script = QuranScript.UTHMANI,
            sourceName = "Tanzil Project", sourceUrl = "https://tanzil.net/",
            licenseName = "CC BY 3.0 - verbatim only", licenseUrl = "https://tanzil.net/docs/text_license",
            sourceVersion = "1.1", sha256 = hash, surahCount = 114, ayahCount = 6236,
            includesTajweedMetadata = false
        )
        assertEquals(114, manifest.surahCount)
    }

    @Test fun rejectsIncompleteOrUnverifiableManifest() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranPackageManifest("q", "Quran", QuranRiwaya.HAFS_AN_ASIM, QuranScript.UTHMANI,
                "source", "https://example.org", "license", "https://example.org/license",
                "1", "bad", 114, 6236, false)
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranPackageManifest("q", "Quran", QuranRiwaya.HAFS_AN_ASIM, QuranScript.UTHMANI,
                "source", "https://example.org", "license", "https://example.org/license",
                "1", hash, 113, 6236, false)
        }
    }

    @Test fun packageChecksumMustMatchBeforeDisplay() {
        val bytes = "azkar-quran-package-test".toByteArray()
        val manifest = QuranPackageManifest("q", "Quran", QuranRiwaya.HAFS_AN_ASIM, QuranScript.UTHMANI,
            "source", "https://example.org", "license", "https://example.org/license", "1",
            "b2bf4d61401117834e4830e18bd84fe78e7f218d560d7a0fddf8e20f8a4db54b", 114, 6236, false)
        assertEquals(true, QuranPackageIntegrity.verify(bytes, manifest))
        assertEquals(false, QuranPackageIntegrity.verify("tampered".toByteArray(), manifest))
    }

    @Test fun searchNormalizationDoesNotMutateDisplayText() {
        val original = "الرَّحْمَٰنِ"
        val normalized = QuranSearchNormalizer.normalizeForSearch(original)
        assertEquals("الرحمن", normalized)
        assertEquals("الرَّحْمَٰنِ", original)
        assertNotEquals(original, normalized)
    }

    @Test fun tafsirManifestRequiresPublisherLicenseAndChecksum() {
        assertThrows(IllegalArgumentException::class.java) {
            TafsirPackageManifest("ibn-kathir-ar", TafsirEdition.IBN_KATHIR, "ابن كثير",
                "publisher", "https://example.org", "unknown", "https://example.org/license",
                "1", "bad")
        }
    }

    @Test fun tajweedRangesMustFitExactAyahText() {
        val ayah = QuranAyah(1, 1, "بِسْمِ اللَّهِ", 1, 1, 1)
        assertThrows(IllegalArgumentException::class.java) {
            QuranAyahDisplay(ayah, listOf(TajweedRange(0, ayah.text.length + 1, TajweedRule.GHUNNAH)))
        }
    }
}
