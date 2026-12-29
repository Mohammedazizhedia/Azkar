package ai.bfb.azkar.data.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranEncTranslationCatalogTest {
    @Test
    fun parsesAndSortsOfficialTranslationEditions() {
        val payload = """
            {
              "translations": [
                {
                  "key": "english_saheeh",
                  "language_iso_code": "en",
                  "direction": "ltr",
                  "version": "1.0.9",
                  "last_update": 1772061267,
                  "title": "Saheeh International",
                  "description": "English meaning",
                  "database_url": "https://quranenc.com/downloads/sqlite/english_saheeh.zip"
                },
                {
                  "key": "arabic_moyassar",
                  "language_iso_code": "ar",
                  "direction": "rtl",
                  "version": "1.0.2",
                  "last_update": 1772061268,
                  "title": "التفسير الميسر",
                  "description": "معاني الآيات",
                  "database_url": null
                }
              ]
            }
        """.trimIndent()
        val parsed = QuranEncTranslationCatalogParser.parse(payload)
        assertEquals(listOf("ar", "en"), parsed.map { it.languageCode })
        assertEquals("arabic_moyassar", parsed.first().key)
        assertEquals("1.0.9", parsed.last().version)
        assertEquals(null, parsed.first().databaseUrl)
    }

    @Test
    fun rejectsUntrustedDatabaseUrls() {
        val payload = """
            {"translations":[{"key":"english_test","language_iso_code":"en","direction":"ltr",
            "version":"1.0","title":"Test","database_url":"https://example.com/test.zip"}]}
        """.trimIndent()
        assertThrows(IllegalArgumentException::class.java) {
            QuranEncTranslationCatalogParser.parse(payload)
        }
    }

    @Test
    fun rejectsDuplicateKeys() {
        val payload = """
            {"translations":[
              {"key":"english_test","language_iso_code":"en","direction":"ltr","version":"1","title":"A"},
              {"key":"english_test","language_iso_code":"en","direction":"ltr","version":"2","title":"B"}
            ]}
        """.trimIndent()
        assertThrows(IllegalArgumentException::class.java) {
            QuranEncTranslationCatalogParser.parse(payload)
        }
    }
}
