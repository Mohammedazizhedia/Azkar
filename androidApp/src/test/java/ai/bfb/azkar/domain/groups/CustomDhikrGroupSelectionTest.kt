package ai.bfb.azkar.domain.groups

import org.junit.Assert.assertEquals
import org.junit.Test

class CustomDhikrGroupSelectionTest {
    @Test fun resolvesOneOrMoreSelectedCustomGroupsWithoutLosingIds() {
        val first = CustomDhikrGroup("morning-custom", "صباحي", listOf("a", "b"), 1, 1)
        val second = CustomDhikrGroup("travel", "السفر", listOf("b", "c"), 2, 2)
        assertEquals(
            setOf("a", "b", "c"),
            CustomDhikrGroupSelection.resolveDhikrIds(
                listOf(first, second),
                setOf("custom:morning-custom", "custom:travel")
            )
        )
    }

    @Test fun ignoresUnselectedAndUnknownGroupKeys() {
        val group = CustomDhikrGroup("one", "واحدة", listOf("a"), 1, 1)
        assertEquals(
            emptySet<String>(),
            CustomDhikrGroupSelection.resolveDhikrIds(listOf(group), setOf("custom:missing"))
        )
    }
}
