package ai.bfb.azkar.domain.groups

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class UserDhikrSourceSelectionResolverTest {
    @Test
    fun mergesSourceGroupsSubgroupsAndDirectLibraryItemsWithoutDuplicates() {
        val selections = listOf(
            UserDhikrSourceSelection("group_001"),
            UserDhikrSourceSelection("group_002"),
            UserDhikrSourceSelection("group_001", "group_001_sub_02")
        )
        val members = mapOf(
            "group_001" to listOf("a", "shared", "b"),
            "group_002" to listOf("shared", "c"),
            "group_001/group_001_sub_02" to listOf("shared", "b")
        )

        val result = UserDhikrSourceSelectionResolver.resolveOrderedIds(
            selections = selections,
            directDhikrIds = listOf("c", "personal-1")
        ) { selection ->
            members[selection.groupId + (selection.subgroupId?.let { "/$it" } ?: "")]
        }

        assertEquals(listOf("a", "shared", "b", "c", "personal-1"), result)
    }

    @Test
    fun rejectsMissingSourceReferencesInsteadOfSilentlyDroppingMembership() {
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrSourceSelectionResolver.resolveOrderedIds(
                selections = listOf(UserDhikrSourceSelection("missing")),
                directDhikrIds = emptyList()
            ) { null }
        }
    }
}
