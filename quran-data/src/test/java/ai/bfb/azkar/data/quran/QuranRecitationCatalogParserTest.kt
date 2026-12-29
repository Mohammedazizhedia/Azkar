package ai.bfb.azkar.data.quran

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranRecitationCatalogParserTest {
    @Test
    fun parsesStableCodesAndDeduplicatedPublishedCoverage() {
        val root = JSONObject(
            """{"data":[{"name":"قارئ","recitations":[{"code":"reader/r1","has_ayah_timings":true,"coverage":{"surahs":[57,1,114,57]}}]}]}"""
        )
        val option = QuranRecitationCatalogParser.parseReciters(root).single()
        assertEquals("reader/r1", option.code)
        assertEquals(listOf(1, 57, 114), option.availableSurahs)
        assertEquals(3, option.surahCount)
    }

    @Test
    fun ignoresRecitationsWithoutTimingSupportOrValidCodes() {
        val root = JSONObject(
            """{"data":[{"name":"قارئ","recitations":[{"code":"reader/r1","has_ayah_timings":false,"coverage":{"surahs":[1]}},{"code":"../r2","has_ayah_timings":true,"coverage":{"surahs":[2]}}]}]}"""
        )
        assertEquals(emptyList<QuranRecitationOption>(), QuranRecitationCatalogParser.parseReciters(root))
        assertThrows(IllegalArgumentException::class.java) {
            QuranRecitationCatalogParser.requireValidCode("113")
        }
    }

    @Test
    fun acceptsOnlyTrustedMp3QuranAudioUrlsAndPinnedMetadata() {
        val hash = "10c3b4d95cfe2ad4dabdcc1bf65c7f4e1bb76af3d15fa5555aafa1808722afd3"
        val response = JSONObject(
            """{"data":{"files":{"original":{"url":"https://cdn.mp3quran.net/audio/001.mp3","bytes":935074,"sha256":"$hash"}}}}"""
        )
        val audio = QuranRecitationCatalogParser.parseSurahAudioFile(response)
        assertEquals(935074L, audio.bytes)
        assertEquals(hash, audio.sha256)
        val untrusted = JSONObject(
            """{"data":{"files":{"original":{"url":"https://evil.example/audio.mp3","bytes":935074,"sha256":"$hash"}}}}"""
        )
        assertThrows(IllegalArgumentException::class.java) {
            QuranRecitationCatalogParser.parseSurahAudioFile(untrusted)
        }
    }

    @Test
    fun parsesOnlyExplicitAyahStartTimes() {
        val timings = JSONArray("""[[0,0,500],[1,0,1000],[2,18342,20000]]""")
        assertEquals(18342, QuranRecitationCatalogParser.parseAyahStartMillis(timings, 2))
        assertThrows(IllegalStateException::class.java) {
            QuranRecitationCatalogParser.parseAyahStartMillis(timings, 3)
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranRecitationCatalogParser.parseAyahStartMillis(
                JSONArray("""[[2,-1,20000]]"""), 2
            )
        }
    }
}
