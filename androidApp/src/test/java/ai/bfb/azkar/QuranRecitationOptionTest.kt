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
            surahs = setOf(1, 2, 114)
        )

        assertEquals("https://audio.example.test/reciter/001.mp3", option.chapterUrl(1))
        assertEquals("https://audio.example.test/reciter/114.mp3", option.chapterUrl(114))
    }

    @Test
    fun chapterUrlRejectsSurahNotInRecitationCoverage() {
        val option = QuranRecitationOption(
            id = 5,
            reciterName = "قارئ",
            recitationName = "حفص",
            server = "https://audio.example.test/reciter",
            surahs = setOf(1, 2)
        )

        assertThrows(IllegalArgumentException::class.java) { option.chapterUrl(3) }
    }
}
