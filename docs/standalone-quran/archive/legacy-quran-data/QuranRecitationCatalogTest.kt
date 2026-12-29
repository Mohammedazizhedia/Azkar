package ai.bfb.azkar

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranRecitationCatalogTest {
    @Test fun parsesStableRecitationCodesAndPublishedCoverage() {
        val root = JSONObject("""{"data":[{"name":"محمود الحصري","recitations":[{"code":"mahmoud-husary/r1","has_ayah_timings":true,"coverage":{"surahs":[57,1,114,57]}},{"code":"other/r1","has_ayah_timings":false}]}]}""")
        val option = QuranRecitationCatalog.parseReciters(root).single()
        assertEquals("mahmoud-husary/r1", option.code)
        assertEquals(listOf(1,57,114), option.availableSurahs)
    }

    @Test fun rejectsInvalidRecitationCodes() {
        val root = JSONObject("""{"data":[{"name":"قارئ","recitations":[{"code":"x/r1","has_ayah_timings":true,"coverage":{"surahs":[1]}}]}]}""")
        assertEquals(1, QuranRecitationCatalog.parseReciters(root).size)
        assertThrows(IllegalArgumentException::class.java) { QuranRecitationCatalog.requireValidCode("113") }
    }

    @Test fun resolvesOnlyTrustedV4SurahAudioUrls() {
        val response = JSONObject("""{"data":{"surah":1,"files":{"original":{"url":"https://cdn.mp3quran.net/audio/reader/r1/001.mp3","bytes":935074,"sha256":"10c3b4d95cfe2ad4dabdcc1bf65c7f4e1bb76af3d15fa5555aafa1808722afd3"}}}}""")
        val audio = QuranRecitationCatalog.parseSurahAudioFile(response)
        assertEquals("https://cdn.mp3quran.net/audio/reader/r1/001.mp3", audio.url)
        assertEquals(935074L, audio.bytes)
        assertEquals("10c3b4d95cfe2ad4dabdcc1bf65c7f4e1bb76af3d15fa5555aafa1808722afd3", audio.sha256)
        val untrusted = JSONObject("""{"data":{"files":{"original":{"url":"https://evil.example/audio.mp3","bytes":935074,"sha256":"10c3b4d95cfe2ad4dabdcc1bf65c7f4e1bb76af3d15fa5555aafa1808722afd3"}}}}""")
        assertThrows(IllegalArgumentException::class.java) { QuranRecitationCatalog.parseSurahAudioFile(untrusted) }
        val missingIntegrity = JSONObject("""{"data":{"files":{"original":{"url":"https://cdn.mp3quran.net/audio/reader/r1/001.mp3"}}}}""")
        // Streaming needs only a trusted URL; offline installation additionally requires pins.
        assertEquals("https://cdn.mp3quran.net/audio/reader/r1/001.mp3", QuranRecitationCatalog.parseSurahAudioUrl(missingIntegrity))
        assertThrows(IllegalArgumentException::class.java) { QuranRecitationCatalog.parseSurahAudioFile(missingIntegrity) }
    }

    @Test fun parsesV4AyahTimingArraysWithoutGuessing() {
        assertEquals(18342, QuranRecitationCatalog.parseAyahStartMillis(JSONArray("""[[0,0,500],[1,0,1000],[2,18342,20000]]"""), 2))
        assertThrows(IllegalStateException::class.java) {
            QuranRecitationCatalog.parseAyahStartMillis(JSONArray("""[[1,0,1000]]"""), 2)
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranRecitationCatalog.parseAyahStartMillis(JSONArray("""[[2,-1,20000]]"""), 2)
        }
    }
}