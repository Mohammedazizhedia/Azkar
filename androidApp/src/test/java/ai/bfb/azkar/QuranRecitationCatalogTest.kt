package ai.bfb.azkar

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranRecitationCatalogTest {
    @Test fun parsesStableRecitationCodesAndPublishedCoverage() {
        val root = JSONObject("""{"data":[{"name":"محمود الحصري","recitations":[{"code":"mahmoud-husary/r1","has_ayah_timings":true,"coverage":{"surahs":[57,1,114,57]},"audio":{"base":"https://cdn.mp3quran.net/audio/mahmoud-husary/r1/","files":{"original":"{surah:03d}.mp3"}}},{"code":"other/r1","has_ayah_timings":false}]}]}""")
        val option = QuranRecitationCatalog.parseReciters(root).single()
        assertEquals("mahmoud-husary/r1", option.code)
        assertEquals(listOf(1,57,114), option.availableSurahs)
        assertEquals("https://cdn.mp3quran.net/audio/mahmoud-husary/r1/057.mp3", option.chapterUrl(57))
    }

    @Test fun rejectsUntrustedAudioBaseAndInvalidRecitationCodes() {
        val root = JSONObject("""{"data":[{"name":"قارئ","recitations":[{"code":"x/r1","has_ayah_timings":true,"coverage":{"surahs":[1]},"audio":{"base":"https://mp3quran.net.attacker.example/a/","files":{"original":"{surah:03d}.mp3"}}}]}]}""")
        assertEquals(0, QuranRecitationCatalog.parseReciters(root).size)
        assertThrows(IllegalArgumentException::class.java) { QuranRecitationCatalog.requireValidCode("113") }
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