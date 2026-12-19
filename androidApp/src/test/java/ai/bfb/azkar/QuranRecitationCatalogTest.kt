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
    fun availableSurahCatalogueKeepsOnlyDistinctValidSurahIds() {
        val rows = JSONArray(
            """[
                {"id":7},
                {"id":2},
                {"id":7},
                {"id":0},
                {"id":115},
                {"id":114}
            ]"""
        )
        assertEquals(listOf(2, 7, 114), QuranRecitationCatalog.parseAvailableSurahs(rows))
    }

    @Test
    fun refusesMissingOrNegativeStartOffsetInsteadOfUsingZero() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranRecitationCatalog.parseAyahStartMillis(
                JSONArray("""[{"ayah":2}]"""),
                2
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranRecitationCatalog.parseAyahStartMillis(
                JSONArray("""[{"ayah":2,"start_time":-1}]"""),
                2
            )
        }
    }

    @Test
    fun timedReciterCatalogueAcceptsOnlyTrustedHttpsHostsAndDeduplicatesIds() {
        val reads = JSONArray(
            """[
                {"id":5,"name":"قارئ موثوق","rewaya":"حفص","folder_url":"https://server7.mp3quran.net/reader","soar_count":37},
                {"id":6,"name":"مصدر غير موثوق","rewaya":"حفص","folder_url":"http://evil.example/audio","soar_count":114},
                {"id":5,"name":"نسخة مكررة","rewaya":"حفص","folder_url":"https://server8.mp3quran.net/reader","soar_count":114},
                {"id":7,"name":"مضيف مشابه","rewaya":"حفص","folder_url":"https://mp3quran.net.attacker.example/reader","soar_count":114}
            ]"""
        )
        val options = QuranRecitationCatalog.parseTimedReads(reads)
        assertEquals(1, options.size)
        assertEquals(5, options.single().id)
        assertEquals(37, options.single().surahCount)
        assertEquals("https://server7.mp3quran.net/reader", options.single().server)
    }

    @Test
    fun parsesExactAvailableSurahIdsInsteadOfAssumingTheFirstCount() {
        val rows = JSONArray(
            """[
                {"id":57,"name":"الحديد"},
                {"id":1,"name":"الفاتحة"},
                {"id":114,"name":"الناس"},
                {"id":57,"name":"نسخة مكررة"},
                {"id":0,"name":"غير صالح"},
                {"id":115,"name":"خارج المصحف"}
            ]"""
        )
        assertEquals(listOf(1, 57, 114), QuranRecitationCatalog.parseAvailableSurahs(rows))
    }

    @Test
    fun rejectsTimingOffsetsThatOverflowMediaPlayerIntegerRange() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranRecitationCatalog.parseAyahStartMillis(
                JSONArray("""[{"ayah":2,"start_time":2147483648}]"""),
                2
            )
        }
    }

    @Test
    fun rejectsNonPositiveAyahNumbers() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranRecitationCatalog.parseAyahStartMillis(JSONArray(), 0)
        }
    }
}
