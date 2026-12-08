package ai.bfb.azkar.data.quran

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
        assertEquals("حفص عن عاصم", parsed.single().riwaya)
    }

    @Test
    fun rejectsDuplicatePackageIds() {
        val duplicate = """{"schemaVersion":1,"packages":[${validItem()},${validItem()}]}"""
        assertThrows(IllegalArgumentException::class.java) {
            QuranDownloadCatalogParser.parse(duplicate.toByteArray())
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
        val missingLicense = validCatalogText().replace("\"licenseName\":\"Tanzil Text License\",", "").toByteArray()
        assertThrows(Exception::class.java) {
            QuranDownloadCatalogParser.parse(missingLicense)
        }
        val invalidHash = validCatalogText().replace(hash, "broken").toByteArray()
        assertThrows(IllegalArgumentException::class.java) {
            QuranDownloadCatalogParser.parse(invalidHash)
        }
    }

    private fun validCatalog(): ByteArray = validCatalogText().toByteArray()

    private fun validCatalogText(): String =
        """{"schemaVersion":1,"packages":[${validItem()}]}"""

    private fun validItem(): String =
        """{"packageId":"quran.hafs.uthmani","title":"النص القرآني العثماني","category":"quran_text","version":"1.1","sizeBytes":100,"sourceName":"Tanzil","licenseName":"Tanzil Text License","url":"https://cdn.example.org/quran.zip","sha256":"$hash","riwaya":"حفص عن عاصم"}"""
}
