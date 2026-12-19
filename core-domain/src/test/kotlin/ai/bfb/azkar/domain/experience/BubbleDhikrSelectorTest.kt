package ai.bfb.azkar.domain.experience

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BubbleDhikrSelectorTest {
    private val items = listOf(
        BubbleDhikrCandidate("morning-1", "النص الكامل الأول مع التشكيل"),
        BubbleDhikrCandidate("morning-2", "النص الكامل الثاني"),
        BubbleDhikrCandidate("evening-1", "النص الكامل الثالث")
    )

    @Test fun longDhikrIsExcludedByDefaultAndIncludedWhenEnabled() {
        val longText = "ذكر طويل ".repeat(BubbleDhikrSelector.LONG_DHIKR_CHARACTER_LIMIT / 8 + 2)
        val candidates = listOf(items.first(), BubbleDhikrCandidate("long", longText))
        assertEquals(listOf("morning-1"), BubbleDhikrSelector.filterForDisplay(candidates, false).map { it.id })
        assertEquals(listOf("morning-1", "long"), BubbleDhikrSelector.filterForDisplay(candidates, true).map { it.id })
    }

    @Test fun advancesToNextStableIdWithoutImmediateRepeat() {
        assertEquals("morning-2", BubbleDhikrSelector.next("morning-1", items)?.id)
        assertEquals("evening-1", BubbleDhikrSelector.next("morning-2", items)?.id)
        assertEquals("morning-1", BubbleDhikrSelector.next("evening-1", items)?.id)
    }

    @Test fun unknownCurrentIdStartsAtFirstEligibleItem() {
        assertEquals("morning-1", BubbleDhikrSelector.next("removed-id", items)?.id)
    }

    @Test fun oneItemPoolKeepsTheOnlyAvailableDhikr() {
        assertEquals(items.first(), BubbleDhikrSelector.next("morning-1", items.take(1)))
    }

    @Test fun emptyPoolReturnsNoDhikrInsteadOfInventingFallbackText() {
        assertNull(BubbleDhikrSelector.next(null, emptyList()))
    }

    @Test fun selectorPreservesFullArabicTextVerbatim() {
        assertEquals(items[1].text, BubbleDhikrSelector.next("morning-1", items)?.text)
    }
}
