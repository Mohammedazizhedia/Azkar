package ai.bfb.azkar.data.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranDownloadCatalogParserTest {
    @Test
    fun parsesValidatedCatalogItemAndNormalizesHash() {
        val item = QuranDownloadCatalogParser.parse(catalog(itemJson())).single()
        assertEquals("translation.en.sample", item.packageId)
        assertEquals("translation", item.category)
        assertEquals("a".repeat(64), item.sha256)
        assertEquals(1024L, item.sizeBytes)
    }

    @Test
    fun rejectsDuplicatePackageIds() {
        val item = itemJson()
        assertThrows(IllegalArgumentException::class.java) {
            QuranDownloadCatalogParser.parse(catalog(item, item))
        }
    }

    @Test
    fun rejectsNonHttpsPackageUrl() {
        val unsafe = itemJson().replace("https://cdn.example.org/package.zip", "http://cdn.example.org/package.zip")
        assertThrows(IllegalArgumentException::class.java) {
            QuranDownloadCatalogParser.parse(catalog(unsafe))
        }
    }

    @Test
    fun rejectsUnknownCategory() {
        val invalid = itemJson().replace("\"translation\"", "\"unknown_category\"")
        assertThrows(IllegalArgumentException::class.java) {
            QuranDownloadCatalogParser.parse(catalog(invalid))
        }
    }

    private fun catalog(vararg items: String): ByteArray =
        """{"schemaVersion":1,"packages":[${items.joinToString(",")}]}""".toByteArray()

    private fun itemJson(): String = """
        {
          "packageId":"translation.en.sample",
          "title":"Sample translation",
          "category":"translation",
          "version":"1.0.0",
          "sizeBytes":1024,
          "sourceName":"Example Source",
          "sourceUrl":"https://example.org/source",
          "licenseName":"Example License",
          "licenseUrl":"https://example.org/license",
          "url":"https://cdn.example.org/package.zip",
          "sha256":"${"A".repeat(64)}",
          "language":"en"
        }
    """.trimIndent()
}
