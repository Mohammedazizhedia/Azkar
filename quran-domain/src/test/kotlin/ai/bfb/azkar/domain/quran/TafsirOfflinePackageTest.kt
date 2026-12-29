package ai.bfb.azkar.domain.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class TafsirOfflinePackageTest {
    private fun manifest() = TafsirPackageManifest(
        packageId = "tafsir-saadi-ar-v1",
        edition = TafsirEdition.AS_SA_DI,
        authorOrPublisher = "Abdurrahman al-Sa'di",
        sourceName = "Verified publisher edition",
        sourceUrl = "https://example.org/tafsir",
        licenseName = "Verified redistribution license",
        licenseUrl = "https://example.org/license",
        version = "1.0",
        sha256 = "a".repeat(64)
    )

    @Test fun keepsCommentarySeparateAndLooksUpByAyah() {
        val packageData = TafsirOfflinePackage(
            manifest(),
            listOf(
                TafsirAyahEntry(1, 1, "تفسير الآية الأولى"),
                TafsirAyahEntry(1, 2, "تفسير الآية الثانية")
            )
        )
        assertEquals("تفسير الآية الأولى", packageData.commentaryFor(1, 1))
        assertEquals(2, packageData.availableAyahCount())
        assertNull(packageData.commentaryFor(1, 3))
        assertNull(packageData.commentaryFor(115, 1))
    }

    @Test fun rejectsDuplicateAyahEntries() {
        assertThrows(IllegalArgumentException::class.java) {
            TafsirOfflinePackage(
                manifest(),
                listOf(TafsirAyahEntry(1, 1, "الأول"), TafsirAyahEntry(1, 1, "المكرر"))
            )
        }
    }

    @Test fun rejectsOutOfRangeAyahAndBlankCommentary() {
        assertThrows(IllegalArgumentException::class.java) { TafsirAyahEntry(1, 8, "خارج السورة") }
        assertThrows(IllegalArgumentException::class.java) { TafsirAyahEntry(1, 1, "  ") }
        assertThrows(IllegalArgumentException::class.java) { TafsirOfflinePackage(manifest(), emptyList()) }
    }
}
