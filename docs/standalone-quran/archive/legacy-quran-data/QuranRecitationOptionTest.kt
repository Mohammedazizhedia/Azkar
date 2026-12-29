package ai.bfb.azkar

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranRecitationOptionTest {
    @Test
    fun recitationOptionsUseStableCodesAndPublishedCoverage() {
        val root = JSONObject("""{"data":[{"name":"قارئ","recitations":[{"code":"reader-name/r1","has_ayah_timings":true,"coverage":{"surahs":[57,1,114,57]}},{"code":"reader-name/r2","has_ayah_timings":false}]}]}""")
        val option = QuranRecitationCatalog.parseReciters(root).single()
        assertEquals("reader-name/r1", option.code)
        assertEquals(listOf(1, 57, 114), option.availableSurahs)
    }

    @Test
    fun rejectsNumericIdsAsRecitationIdentity() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranRecitationCatalog.requireValidCode("5")
        }
    }

    @Test
    fun ayahTimingUsesV4ArrayAndSkipsBasmalah() {
        val timings = JSONArray("""[[0,0,5587],[1,5587,12658],[2,12658,19000]]""")
        assertEquals(5587, QuranRecitationCatalog.parseAyahStartMillis(timings, 1))
        assertEquals(12658, QuranRecitationCatalog.parseAyahStartMillis(timings, 2))
    }

    @Test
    fun ayahTimingDoesNotGuessWhenVerseIsMissing() {
        assertThrows(IllegalStateException::class.java) {
            QuranRecitationCatalog.parseAyahStartMillis(JSONArray("""[[0,0,5587]]"""), 1)
        }
    }
}
