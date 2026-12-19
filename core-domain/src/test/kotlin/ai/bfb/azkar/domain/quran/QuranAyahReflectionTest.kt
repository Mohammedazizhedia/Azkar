package ai.bfb.azkar.domain.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuranAyahReflectionTest {
    @Test fun acceptsPrivateNoteForAyah() {
        val reflection = QuranAyahReflection(
            id = "note-1",
            surahNumber = 2,
            ayahNumber = 255,
            text = "تأمل شخصي",
            createdAtEpochMillis = 100L
        )
        assertEquals(2, reflection.surahNumber)
        assertEquals(255, reflection.ayahNumber)
    }

    @Test fun rejectsInvalidSurahAndOversizedNote() {
        assertThrows(IllegalArgumentException::class.java) {
            QuranAyahReflection(id = "bad", surahNumber = 115, ayahNumber = 1, text = "x", createdAtEpochMillis = 1L)
        }
        assertThrows(IllegalArgumentException::class.java) {
            QuranAyahReflection(id = "long", surahNumber = 1, ayahNumber = 1, text = "x".repeat(8_001), createdAtEpochMillis = 1L)
        }
    }
}
