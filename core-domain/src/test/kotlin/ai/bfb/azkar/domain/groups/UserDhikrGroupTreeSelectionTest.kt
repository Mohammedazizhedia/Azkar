package ai.bfb.azkar.domain.groups

import org.junit.Assert.assertEquals
import org.junit.Test

class UserDhikrGroupTreeSelectionTest {
    @Test
    fun selectingRootIncludesOwnAndSubgroupDhikrIds() {
        val tree = UserDhikrGroupTree(
            listOf(
                group("morning", null, 0, listOf("a")),
                group("morning-home", "morning", 0, listOf("b", "shared")),
                group("morning-travel", "morning", 1, listOf("c"))
            )
        )

        assertEquals(
            setOf("a", "b", "shared", "c"),
            UserDhikrGroupTreeSelection.resolveDhikrIds(tree, setOf("morning"))
        )
    }

    @Test
    fun selectingSubgroupDoesNotIncludeSiblingsOrParentMembers() {
        val tree = UserDhikrGroupTree(
            listOf(
                group("morning", null, 0, listOf("a")),
                group("home", "morning", 0, listOf("b")),
                group("travel", "morning", 1, listOf("c"))
            )
        )

        assertEquals(
            setOf("c"),
            UserDhikrGroupTreeSelection.resolveDhikrIds(tree, setOf("travel"))
        )
    }

    @Test
    fun overlappingRootAndSubgroupSelectionDeduplicatesStableDhikrIds() {
        val tree = UserDhikrGroupTree(
            listOf(
                group("morning", null, 0, listOf("a")),
                group("home", "morning", 0, listOf("a", "b"))
            )
        )

        assertEquals(
            setOf("a", "b"),
            UserDhikrGroupTreeSelection.resolveDhikrIds(tree, setOf("morning", "home"))
        )
    }

    @Test
    fun emptySelectionAndEmptyGroupsResolveSafely() {
        val tree = UserDhikrGroupTree(
            listOf(
                group("empty-root", null, 0, emptyList()),
                group("empty-child", "empty-root", 0, emptyList())
            )
        )

        assertEquals(
            emptySet<String>(),
            UserDhikrGroupTreeSelection.resolveDhikrIds(tree, emptySet())
        )
        assertEquals(
            emptySet<String>(),
            UserDhikrGroupTreeSelection.resolveDhikrIds(tree, setOf("empty-root"))
        )
    }


    @Test
    fun preservesGroupPositionAndMemberOrderWhenResolvingRoot() {
        val tree = UserDhikrGroupTree(
            listOf(
                group("root", null, 0, listOf("root-b", "root-a")),
                group("later-child", "root", 1, listOf("child-b", "shared")),
                group("first-child", "root", 0, listOf("child-a", "shared"))
            )
        )
        assertEquals(
            listOf("root-b", "root-a", "child-a", "shared", "child-b"),
            UserDhikrGroupTreeSelection.resolveDhikrIdsInDisplayOrder(tree, setOf("root"))
        )
    }

    @Test
    fun selectingSubgroupPreservesItsMemberOrder() {
        val tree = UserDhikrGroupTree(listOf(group("root", null, 0), group("child", "root", 0, listOf("second", "first"))))
        assertEquals(
            listOf("second", "first"),
            UserDhikrGroupTreeSelection.resolveDhikrIdsInDisplayOrder(tree, setOf("child"))
        )
    }

    @Test
    fun rootSelectionIncludesReferencedGroupsRecursivelyAndDeduplicates() {
        val tree = UserDhikrGroupTree(listOf(
            group("root", null, 0, listOf("a", "shared")).copy(includedGroupIds = listOf("evening")),
            group("child", "root", 0, listOf("b")),
            group("evening", null, 1, listOf("shared", "c")).copy(includedGroupIds = listOf("extra")),
            group("extra", null, 2, listOf("d"))
        ))
        assertEquals(
            listOf("a", "shared", "b", "c", "d"),
            UserDhikrGroupTreeSelection.resolveDhikrIdsInDisplayOrder(tree, setOf("root"))
        )
    }

    @Test
    fun canonicalDeduplicationKeepsFirstPlacementAcrossIncludedGroups() {
        val tree = UserDhikrGroupTree(listOf(
            group("root", null, 0, listOf("morning-placement")),
            group("evening", null, 1, listOf("evening-placement", "other"))
                .copy(includedGroupIds = listOf("nested")),
            group("nested", null, 2, listOf("morning-placement", "third"))
                .copy(parentId = null, includedGroupIds = emptyList())
        ).map { group ->
            if (group.id == "root") group.copy(includedGroupIds = listOf("evening")) else group
        })
        assertEquals(
            listOf("morning-placement", "evening-placement", "other", "third"),
            UserDhikrGroupTreeSelection.resolveDhikrIdsInDisplayOrder(tree, setOf("root")) { id ->
                if (id == "morning-placement" || id == "evening-placement") "canonical-1" else id
            }
        )
    }

    private fun group(
        id: String,
        parentId: String?,
        position: Int,
        dhikrIds: List<String>
    ) = UserDhikrGroup(
        id = id,
        name = id,
        dhikrIds = dhikrIds,
        createdAtEpochMillis = 1,
        updatedAtEpochMillis = 1,
        parentId = parentId,
        position = position
    )
}
