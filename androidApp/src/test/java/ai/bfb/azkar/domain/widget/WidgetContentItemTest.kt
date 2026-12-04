package ai.bfb.azkar.domain.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class WidgetContentItemTest {
    private val arabicQuranText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"

    @Test
    fun preservesArabicBodyExactlyAsEntered() {
        val item = WidgetContentItem(
            id = "verse-1",
            kind = WidgetContentKind.QURAN_VERSE,
            title = "البسملة",
            body = arabicQuranText,
            sourceOrReference = "نص أدخله المستخدم",
            createdAtEpochMillis = 10L,
            updatedAtEpochMillis = 10L
        )
        assertEquals(arabicQuranText, item.body)
    }

    @Test
    fun rejectsBlankBody() {
        assertThrows(IllegalArgumentException::class.java) {
            WidgetContentItem(
                id = "empty",
                kind = WidgetContentKind.DHIKR,
                title = "ذكر",
                body = "   ",
                createdAtEpochMillis = 1L,
                updatedAtEpochMillis = 1L
            )
        }
    }

    @Test
    fun rejectsUpdateTimestampBeforeCreation() {
        assertThrows(IllegalArgumentException::class.java) {
            WidgetContentItem(
                id = "bad-time",
                kind = WidgetContentKind.FREE_TEXT,
                title = "نص",
                body = "محتوى",
                createdAtEpochMillis = 10L,
                updatedAtEpochMillis = 9L
            )
        }
    }
}
