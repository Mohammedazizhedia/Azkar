package ai.bfb.azkar.domain.groups

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class UserDhikrCompositeGroupResolverTest {
    private fun group(
        id: String,
        dhikrIds: List<String> = emptyList(),
        included: List<String> = emptyList(),
        position: Int = 0,
        updated: Long = 10L
    ) = UserDhikrGroup(
        id = id,
        name = id,
        dhikrIds = dhikrIds,
        createdAtEpochMillis = 10L,
        updatedAtEpochMillis = updated,
        position = position,
        includedGroupIds = included
    )


    @Test
    fun resolvesEveryNestedAndIncludedGroupForSharedOwnershipValidation() {
        val tree = UserDhikrGroupTree(listOf(
            group("root", included = listOf("included"), position = 0),
            group("child", position = 0).copy(parentId = "root"),
            group("included", included = listOf("included-child"), position = 1),
            group("included-child", position = 2)
        ))
        assertEquals(
            listOf("root", "child", "included", "included-child"),
            UserDhikrCompositeGroupResolver.resolveGroupIds(tree, "root")
        )
    }

    @Test
    fun resolvesNestedGroupsInSelectionOrderAndDeduplicatesCanonicalDhikrIds() {
        val tree = UserDhikrGroupTree(listOf(
            group("morning", listOf("a", "b"), listOf("sub", "evening")),
            group("sub", listOf("b", "c"), listOf("nested")),
            group("nested", listOf("d")),
            group("evening", listOf("a", "e"))
        ))
        assertEquals(
            listOf("a", "b", "c", "d", "e"),
            UserDhikrCompositeGroupResolver.resolveDhikrIds(tree, "morning")
        )
    }

    @Test
    fun includingAParentAlsoIncludesItsOrderedSubgroups() {
        val tree = UserDhikrGroupTree(listOf(
            group("parent", listOf("a")),
            group("child", listOf("b"), position = 0).copy(parentId = "parent"),
            group("grand", listOf("c"), position = 1).copy(parentId = "parent")
        ))
        assertEquals(
            listOf("a", "b", "c"),
            UserDhikrCompositeGroupResolver.resolveDhikrIds(tree, "parent")
        )
    }

    @Test
    fun deduplicatesDifferentPlacementIdsForTheSameCanonicalDhikr() {
        val tree = UserDhikrGroupTree(listOf(
            group("root", listOf("placement-morning", "placement-evening", "other")),
        ))
        assertEquals(
            listOf("placement-morning", "other"),
            UserDhikrCompositeGroupResolver.resolveDhikrIds(tree, "root") { id ->
                if (id == "placement-morning" || id == "placement-evening") "canonical-1" else id
            }
        )
    }

    @Test
    fun allowsSameChildGroupToBeReferencedFromDifferentParentsWithoutDuplicatingMembers() {
        val tree = UserDhikrGroupTree(listOf(
            group("first", listOf("a"), listOf("shared")),
            group("second", listOf("b"), listOf("shared")),
            group("shared", listOf("c"))
        ))
        assertEquals(listOf("a", "c"), UserDhikrCompositeGroupResolver.resolveDhikrIds(tree, "first"))
        assertEquals(listOf("b", "c"), UserDhikrCompositeGroupResolver.resolveDhikrIds(tree, "second"))
    }

    @Test
    fun rejectsMissingReferencesAndDirectOrIndirectCycles() {
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupTree(listOf(group("root", included = listOf("missing"))))
        }
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupTree(listOf(group("root", included = listOf("child")), group("child", included = listOf("root"))))
        }
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupTree(listOf(group("root", included = listOf("root"))))
        }
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupTree(listOf(
                group("root"),
                group("child", included = listOf("root")).copy(parentId = "root")
            ))
        }
    }

    @Test
    fun createsANamedCompositeGroupFromExistingGroupsWithoutCopyingMembers() {
        val original = UserDhikrGroupTree(listOf(
            group("morning", listOf("m1"), position = 0),
            group("evening", listOf("e1", "m1"), position = 1)
        ))
        val created = UserDhikrGroupOperations.create(
            original,
            id = "composite",
            name = "وردي",
            nowEpochMillis = 11L
        )
        val composite = UserDhikrCompositeGroupOperations.setIncludedGroups(
            created,
            "composite",
            listOf("evening", "morning"),
            12L
        )
        assertEquals("وردي", composite.groups.single { it.id == "composite" }.name)
        assertEquals(emptyList<String>(), composite.groups.single { it.id == "composite" }.dhikrIds)
        assertEquals(listOf("evening", "morning"), composite.groups.single { it.id == "composite" }.includedGroupIds)
        assertEquals(listOf("e1", "m1"), UserDhikrCompositeGroupResolver.resolveDhikrIds(composite, "composite"))
        assertEquals(listOf("m1"), composite.groups.single { it.id == "morning" }.dhikrIds)
    }

    @Test
    fun updatesReferencesWithoutCopyingOrMutatingChildContent() {
        val original = UserDhikrGroupTree(listOf(
            group("root"),
            group("child", listOf("canonical-1"))
        ))
        val updated = UserDhikrCompositeGroupOperations.setIncludedGroups(
            original, "root", listOf("child"), 11L
        )
        assertEquals(listOf("child"), updated.groups.single { it.id == "root" }.includedGroupIds)
        assertEquals(listOf("canonical-1"), updated.groups.single { it.id == "child" }.dhikrIds)
        assertEquals(listOf("canonical-1"), UserDhikrCompositeGroupResolver.resolveDhikrIds(updated, "root"))
    }

    @Test
    fun rejectsDuplicateChildReferencesAndCycleIntroducedByUpdate() {
        val tree = UserDhikrGroupTree(listOf(group("root"), group("child")))
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrCompositeGroupOperations.setIncludedGroups(tree, "root", listOf("child", "child"), 11L)
        }
        val linked = UserDhikrCompositeGroupOperations.setIncludedGroups(tree, "root", listOf("child"), 11L)
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrCompositeGroupOperations.setIncludedGroups(linked, "child", listOf("root"), 12L)
        }
    }

    @Test
    fun codecRoundTripsCompositeReferencesAndStillReadsV2Trees() {
        val composite = UserDhikrGroupTree(listOf(
            group("root", listOf("a"), listOf("child")),
            group("child", listOf("b"))
        ))
        val encoded = UserDhikrGroupJsonCodec.encode(composite)
        assertEquals(composite, UserDhikrGroupJsonCodec.decode(encoded))

        val v2 = encoded
            .replace("\"schemaVersion\":3", "\"schemaVersion\":2")
            .replace(",\"includedGroupIds\":[\"child\"]", "")
            .replace(",\"includedGroupIds\":[]", "")
        val decodedV2 = UserDhikrGroupJsonCodec.decode(v2)
        assertEquals(emptyList<String>(), decodedV2.groups.first { it.id == "root" }.includedGroupIds)
        assertEquals(emptyList<String>(), decodedV2.groups.first { it.id == "child" }.includedGroupIds)
    }
}
