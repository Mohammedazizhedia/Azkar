package ai.bfb.azkar.data.quran

import ai.bfb.azkar.data.quranws.QuranWsMadinahPackageContract
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranDownloadCatalogParserTest {
    private val hash = "a".repeat(64)

    @Test
    fun parsesCatalogPackageMetadata() {
        val parsed = QuranDownloadCatalogParser.parse(validCatalog())
        assertEquals(1, parsed.size)
        assertEquals("quran.hafs.uthmani", parsed.single().packageId)
        assertEquals("quran_text", parsed.single().category)
        assertEquals(hash, parsed.single().sha256)
        assertEquals("HAFS_AN_ASIM", parsed.single().riwaya)
    }

    @Test
    fun rejectsDuplicatePackageIds() {
        val duplicate = """{"schemaVersion":1,"packages":[${validItem()},${validItem()}]}"""
        assertThrows(IllegalArgumentException::class.java) {
            QuranDownloadCatalogParser.parse(duplicate.toByteArray())
        }
    }

    @Test
    fun rejectsUnapprovedQuranTextSource() {
        val invalid = validCatalogText().replace("Tanzil Project", "Quran Foundation").toByteArray()
        assertThrows(IllegalArgumentException::class.java) {
            QuranDownloadCatalogParser.parse(invalid)
        }
    }

    @Test
    fun rejectsUnapprovedQuranTextLicense() {
        val invalid = validCatalogText().replace(
            "Creative Commons Attribution 3.0",
            "Unverified License"
        ).toByteArray()
        assertThrows(IllegalArgumentException::class.java) {
            QuranDownloadCatalogParser.parse(invalid)
        }
    }

    @Test
    fun rejectsHttpPackageUrl() {
        val invalid = validCatalogText().replace("https://", "http://").toByteArray()
        assertThrows(IllegalArgumentException::class.java) {
            QuranDownloadCatalogParser.parse(invalid)
        }
    }

    @Test
    fun rejectsUnknownCategory() {
        val invalid = validCatalogText().replace("quran_text", "unknown").toByteArray()
        assertThrows(IllegalArgumentException::class.java) {
            QuranDownloadCatalogParser.parse(invalid)
        }
    }

    @Test
    fun rejectsMissingLicenseAndInvalidHash() {
        val missingLicense = validCatalogText().replace("\\"licenseName\\":\\"Creative Commons Attribution 3.0\\",", "").toByteArray()
        assertThrows(Exception::class.java) {
            QuranDownloadCatalogParser.parse(missingLicense)
        }
        val invalidHash = validCatalogText().replace(hash, "broken").toByteArray()
        assertThrows(IllegalArgumentException::class.java) {
            QuranDownloadCatalogParser.parse(invalidHash)
        }
    }

    @Test
    fun parsesAndValidatesPinnedMadinahPagesCatalogEntry() {
        val item = """{"schemaVersion":1,"packages":[{"packageId":"${QuranWsMadinahPackageContract.PACKAGE_ID}","title":"صفحات مصحف المدينة","category":"${QuranWsMadinahPackageContract.CATEGORY}","version":"${QuranWsMadinahPackageContract.VERSION}","sizeBytes":${QuranWsMadinahPackageContract.ARCHIVE_SIZE_BYTES},"sourceName":"${QuranWsMadinahPackageContract.SOURCE_NAME}","sourceUrl":"${QuranWsMadinahPackageContract.SOURCE_URL}","licenseName":"${QuranWsMadinahPackageContract.LICENSE_NAME}","licenseUrl":"${QuranWsMadinahPackageContract.LICENSE_URL}","url":"${QuranWsMadinahPackageContract.ARCHIVE_URL}","sha256":"${QuranWsMadinahPackageContract.ARCHIVE_SHA256}","riwaya":"HAFS_AN_ASIM"}]}"""
        val parsed = QuranDownloadCatalogParser.parse(item.toByteArray())
        assertEquals(1, parsed.size)
        QuranWsMadinahPackageContract.validate(parsed.single())
    }

    private fun validCatalog(): ByteArray = validCatalogText().toByteArray()

    private fun validCatalogText(): String =
        """{"schemaVersion":1,"packages":[${validItem()}]}"""

    private fun validItem(): String =
        """{"packageId":"quran.hafs.uthmani","title":"النص القرآني العثماني","category":"quran_text","version":"1.1","sizeBytes":100,"sourceName":"Tanzil Project","sourceUrl":"https://tanzil.net","licenseName":"Creative Commons Attribution 3.0","licenseUrl":"https://creativecommons.org/licenses/by/3.0/","url":"https://cdn.example.org/quran.zip","sha256":"$hash","riwaya":"HAFS_AN_ASIM"}"""
}
