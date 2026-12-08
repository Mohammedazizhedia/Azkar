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
        val invalid = validCatalog().replace("https://", "http://")
        assertThrows(IllegalArgumentException::class.java) {
            QuranDownloadCatalogParser.parse(invalid)
        }
    }

    @Test
    fun rejectsUnknownCategory() {
        val invalid = validCatalog().replace("quran_text", "unknown")
        assertThrows(IllegalArgumentException::class.java) {
            QuranDownloadCatalogParser.parse(invalid)
        }
    }

    @Test
    fun rejectsMissingLicenseAndInvalidHash() {
        val missingLicense = validCatalog().replace("\"licenseName\":\"Tanzil Text License\",", "")
        assertThrows(Exception::class.java) {
            QuranDownloadCatalogParser.parse(missingLicense)
        }
        val invalidHash = validCatalog().replace(hash, "broken")
        assertThrows(IllegalArgumentException::class.java) {
            QuranDownloadCatalogParser.parse(invalidHash)
        }
    }

    private fun validCatalog(): ByteArray =
        """{"schemaVersion":1,"packages":[${validItem()}]}""".toByteArray()

    private fun validItem(): String =
        """{"packageId":"quran.hafs.uthmani","title":"النص القرآني العثماني","category":"quran_text","version":"1.1","sizeBytes":100,"sourceName":"Tanzil","licenseName":"Tanzil Text License","url":"https://cdn.example.org/quran.zip","sha256":"$hash","riwaya":"حفص عن عاصم"}"""
}
