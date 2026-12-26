package ai.bfb.azkar.domain.groups

import org.junit.Assert.assertEquals
import org.junit.Test

class UserDhikrGroupTreeSelectionTest {
    private fun group(id: String, position: Int, ids: List<String>) = UserDhikrGroup(
        id = id, name = id, dhikrIds = ids, createdAtEpochMillis = 1,
        updatedAtEpochMillis = 1, position = position
    )

    @Test fun resolvesOnlySelectedFlatGroupsInStoredOrder() {
        val tree = UserDhikrGroupTree(listOf(
            group("morning", 0, listOf("a", "shared")),
            group("evening", 1, listOf("shared", "b")),
            group("daily", 2, listOf("c"))
        ))
        assertEquals(listOf("a", "shared", "b"),
            UserDhikrGroupTreeSelection.resolveDhikrIdsInDisplayOrder(tree, setOf("morning", "evening")))
    }

    @Test fun deduplicatesCanonicalIdsAcrossSelectedGroups() {
        val tree = UserDhikrGroupTree(listOf(
            group("one", 0, listOf("placement-1", "a")),
            group("two", 1, listOf("placement-2", "b"))
        ))
        assertEquals(listOf("canonical", "a", "b"),
            UserDhikrGroupTreeSelection.resolveDhikrIdsInDisplayOrder(tree, setOf("one", "two")) {
                if (it.startsWith("placement")) "canonical" else it
            })
    }

    @Test fun emptySelectionResolvesToNothing() {
        assertEquals(emptyList<String>(),
            UserDhikrGroupTreeSelection.resolveDhikrIdsInDisplayOrder(
                UserDhikrGroupTree(listOf(group("empty", 0, emptyList()))), emptySet()
            ))
    }
}
