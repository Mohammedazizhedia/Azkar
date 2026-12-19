package ai.bfb.azkar

import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranRecitationCatalogTest {
    @Test
    fun usesExactAyahTimingForTheSelectedRead() {
        val timings = JSONArray(
            """[
                {"ayah":1,"start_time":0},
                {"ayah":2,"start_time":18342},
                {"ayah":3,"start_time":29510}
            ]"""
        )
        assertEquals(18342, QuranRecitationCatalog.parseAyahStartMillis(timings, 2))
    }

    @Test
    fun refusesToGuessWhenTheSelectedReadHasNoAyahTiming() {
        val timings = JSONArray("""[{"ayah":1,"start_time":0}]""")
        assertThrows(IllegalStateException::class.java) {
            QuranRecitationCatalog.parseAyahStartMillis(timings, 2)
        }
    }

    @Test
    fun rejectsNonPositiveAyahNumbers() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranRecitationCatalog.parseAyahStartMillis(JSONArray(), 0)
        }
    }
}
