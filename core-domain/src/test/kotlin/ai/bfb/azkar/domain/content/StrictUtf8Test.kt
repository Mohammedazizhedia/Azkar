package ai.bfb.azkar.domain.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class StrictUtf8Test {
    @Test
    fun decodesArabicAndDiacriticsWithoutChangingText() {
        val original = "أَذْكَارُ الصَّبَاحِ — اللَّهُمَّ"
        assertEquals(original, StrictUtf8.decode(original.toByteArray(Charsets.UTF_8)))
    }

    @Test
    fun rejectsMalformedUtf8InsteadOfInsertingReplacementCharacters() {
        val malformed = byteArrayOf(0xD8.toByte(), 0x28)
        val failure = assertThrows(IllegalArgumentException::class.java) {
            StrictUtf8.decode(malformed)
        }
        assertEquals(true, failure.message?.contains("UTF-8") == true)
    }

    @Test
    fun preservesOptionalBomForCallerToHandleExplicitly() {
        val bytes = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) +
            "titleAr,bodyAr".toByteArray(Charsets.UTF_8)
        assertEquals("\uFEFFtitleAr,bodyAr", StrictUtf8.decode(bytes))
    }
}
