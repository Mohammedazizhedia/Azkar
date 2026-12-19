package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranRecitationOptionTest {
    @Test
    fun chapterUrlUsesThreeDigitSurahNumber() {
        val option = QuranRecitationOption(
            id = 5,
            reciterName = "قارئ",
            recitationName = "حفص",
            server = "https://audio.example.test/reciter/",
            surahCount = 114
        )

        assertEquals("https://audio.example.test/reciter/001.mp3", option.chapterUrl(1))
        assertEquals("https://audio.example.test/reciter/114.mp3", option.chapterUrl(114))
    }

    @Test
    fun chapterUrlDoesNotMistakeAvailableSurahCountForHighestSurahNumber() {
        val option = QuranRecitationOption(
            id = 9,
            reciterName = "قارئ",
            recitationName = "حفص",
            server = "https://server7.mp3quran.net/reader",
            surahCount = 37
        )
        assertEquals("https://server7.mp3quran.net/reader/057.mp3", option.chapterUrl(57))
        assertThrows(IllegalArgumentException::class.java) { option.chapterUrl(115) }
    }

    @Test
    fun chapterUrlRejectsInvalidSurahNumber() {
        val option = QuranRecitationOption(
            id = 5,
            reciterName = "قارئ",
            recitationName = "حفص",
            server = "https://audio.example.test/reciter",
            surahCount = 114
        )

        assertThrows(IllegalArgumentException::class.java) { option.chapterUrl(115) }
    }
    @Test
    fun ayahTimingSkipsBasmalahAndFindsExactVerseStart() {
        val timings = org.json.JSONArray(
            """[
                {"ayah":0,"start_time":0,"end_time":5587},
                {"ayah":1,"start_time":5587,"end_time":12658},
                {"ayah":2,"start_time":12658,"end_time":19000}
            ]"""
        )

        assertEquals(5587, QuranRecitationCatalog.parseAyahStartMillis(timings, 1))
        assertEquals(12658, QuranRecitationCatalog.parseAyahStartMillis(timings, 2))
    }

    @Test
    fun ayahTimingDoesNotGuessWhenVerseIsMissing() {
        val timings = org.json.JSONArray("""[{"ayah":0,"start_time":0,"end_time":5587}]""")

        assertThrows(IllegalStateException::class.java) {
            QuranRecitationCatalog.parseAyahStartMillis(timings, 1)
        }
    }

}
