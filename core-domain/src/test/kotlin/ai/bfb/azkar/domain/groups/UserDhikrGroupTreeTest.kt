package ai.bfb.azkar.domain.groups

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class UserDhikrGroupTreeTest {
    private fun group(
        id: String,
        name: String = id,
        parentId: String? = null,
        position: Int = 0,
        dhikrIds: List<String> = emptyList(),
        updated: Long = 10L
    ) = UserDhikrGroup(
        id = id,
        name = name,
        dhikrIds = dhikrIds,
        createdAtEpochMillis = 10L,
        updatedAtEpochMillis = updated,
        parentId = parentId,
        position = position
    )

    @Test
    fun supportsEmptyRootGroupsAndSubgroups() {
        val tree = UserDhikrGroupTree(listOf(
            group("root", "الرئيسية"),
            group("child", "فرعية", parentId = "root")
        ))
        assertEquals(2, UserDhikrGroupTreeValidator.ordered(tree.groups).size)
        assertTrue(tree.groups.all { it.dhikrIds.isEmpty() })
    }

    @Test
    fun rejectsMissingParentsAndNestingDeeperThanTwoLevels() {
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupTree(listOf(group("child", parentId = "missing")))
        }
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupTree(listOf(group("root"), group("child", parentId = "root"), group("deep", parentId = "child")))
        }
    }

    @Test
    fun permitsLegacyDuplicateNamesButRejectsDuplicateSiblingPositions() {
        UserDhikrGroupTree(listOf(group("a", "مجموعة"), group("b", " مجموعة ", position = 1)))
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupTree(listOf(group("a", position = 0), group("b", position = 0)))
        }
    }

    @Test
    fun migratesLegacyGroupsWithoutLosingFieldsOrArrayOrder() {
        val legacy = listOf(
            CustomDhikrGroup("old-1", "مجموعة", listOf("d1", "d2"), 10L, 11L, "وصف", "#123456"),
            CustomDhikrGroup("old-2", "مجموعة", listOf("d3"), 12L, 13L)
        )
        val migrated = LegacyCustomDhikrGroupMigration.fromLegacy(legacy)
        assertEquals(listOf("old-1", "old-2"), migrated.groups.sortedBy { it.position }.map { it.id })
        assertEquals(listOf("d1", "d2"), migrated.groups.single { it.id == "old-1" }.dhikrIds)
        assertEquals("وصف", migrated.groups.single { it.id == "old-1" }.description)
        assertEquals("#123456", migrated.groups.single { it.id == "old-1" }.colorHex)
        assertEquals(10L, migrated.groups.single { it.id == "old-1" }.createdAtEpochMillis)
    }

    @Test
    fun createsEmptySubgroupAndRenamesWithoutChangingStableId() {
        val root = UserDhikrGroupTree(listOf(group("root", "الرئيسية")))
        val created = UserDhikrGroupOperations.create(root, "child", "فرعية", 11L, parentId = "root")
        val renamed = UserDhikrGroupOperations.rename(created, "child", "فرعية معدلة", 12L)
        assertEquals("child", renamed.groups.single { it.id == "child" }.id)
        assertEquals("فرعية معدلة", renamed.groups.single { it.id == "child" }.name)
        assertTrue(renamed.groups.single { it.id == "child" }.dhikrIds.isEmpty())
    }

    @Test
    fun reorderChangesOnlySiblingPositions() {
        val tree = UserDhikrGroupTree(listOf(
            group("root", position = 0),
            group("second", position = 1),
            group("child", parentId = "root", position = 0)
        ))
        val reordered = UserDhikrGroupOperations.reorderSiblings(tree, null, listOf("second", "root"))
        assertEquals(0, reordered.groups.single { it.id == "second" }.position)
        assertEquals(1, reordered.groups.single { it.id == "root" }.position)
        assertEquals(0, reordered.groups.single { it.id == "child" }.position)
    }

    @Test
    fun movesSubgroupBetweenRootGroupsWithoutChangingItsMembers() {
        val tree = UserDhikrGroupTree(listOf(
            group("root1"),
            group("root2", position = 1),
            group("child", parentId = "root1", dhikrIds = listOf("d1", "d2"))
        ))
        val moved = UserDhikrGroupOperations.moveSubgroup(tree, "child", "root2", 11L)
        val child = moved.groups.single { it.id == "child" }
        assertEquals("root2", child.parentId)
        assertEquals(listOf("d1", "d2"), child.dhikrIds)
    }

    @Test
    fun createsGroupWithCanonicalDhikrIdsAndKeepsEachRecordUnique() {
        val emptyTree = UserDhikrGroupTree(emptyList())
        val created = UserDhikrGroupOperations.create(
            emptyTree,
            id = "daily-plan-group",
            name = "أذكار مختارة",
            nowEpochMillis = 11L
        )
        val canonicalIds = listOf("canonical-1", "canonical-2")
        val populated = UserDhikrGroupTree(created.groups.map { group ->
            if (group.id == "daily-plan-group") group.copy(dhikrIds = canonicalIds) else group
        })

        assertEquals(canonicalIds, populated.groups.single().dhikrIds)
        assertEquals(1, populated.groups.single().dhikrIds.distinct().size.let { if (it == canonicalIds.size) 1 else 0 })
    }

    @Test
    fun addsAndRemovesDhikrWithoutDeletingEmptyGroup() {
        val tree = UserDhikrGroupTree(listOf(group("root")))
        val added = UserDhikrGroupOperations.addDhikr(tree, "root", "d1", 11L)
        assertEquals(listOf("d1"), added.groups.single().dhikrIds)
        val removed = UserDhikrGroupOperations.removeDhikr(added, "root", "d1", 12L)
        assertTrue(removed.groups.single().dhikrIds.isEmpty())
    }

    @Test
    fun movesDhikrBetweenGroupsAndKeepsEmptySourceGroup() {
        val tree = UserDhikrGroupTree(listOf(
            group("source", dhikrIds = listOf("d1")),
            group("destination", position = 1)
        ))
        val moved = UserDhikrGroupOperations.moveDhikr(tree, "source", "destination", "d1", 11L)
        assertTrue(moved.groups.single { it.id == "source" }.dhikrIds.isEmpty())
        assertEquals(listOf("d1"), moved.groups.single { it.id == "destination" }.dhikrIds)
    }

    @Test
    fun refusesDeletingParentWithChildrenUnlessSubtreeDeletionIsExplicit() {
        val tree = UserDhikrGroupTree(listOf(group("root"), group("child", parentId = "root")))
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupOperations.delete(tree, "root")
        }
        assertTrue(UserDhikrGroupOperations.delete(tree, "root", deleteSubgroups = true).groups.isEmpty())
    }

    @Test
    fun rejectsDuplicateMembersAndMovingAbsentDhikr() {
        assertThrows(IllegalArgumentException::class.java) {
            group("bad", dhikrIds = listOf("d1", "d1"))
        }
        val tree = UserDhikrGroupTree(listOf(group("source"), group("destination", position = 1)))
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupOperations.moveDhikr(tree, "source", "destination", "missing", 11L)
        }
    }
}
