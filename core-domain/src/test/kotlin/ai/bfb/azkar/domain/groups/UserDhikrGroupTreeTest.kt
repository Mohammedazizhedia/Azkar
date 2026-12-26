package ai.bfb.azkar.domain.groups

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class UserDhikrGroupTreeTest {
    private fun group(id: String, position: Int, ids: List<String> = emptyList()) = UserDhikrGroup(
        id = id, name = id, dhikrIds = ids, createdAtEpochMillis = 10,
        updatedAtEpochMillis = 10, position = position
    )

    @Test fun storesFlatIndependentGroupsInStableOrder() {
        val tree = UserDhikrGroupTree(listOf(group("b", 1), group("a", 0)))
        assertEquals(listOf("a", "b"), UserDhikrGroupTreeValidator.ordered(tree.groups).map { it.id })
    }

    @Test fun rejectsDuplicateIdsAndPositions() {
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupTree(listOf(group("a", 0), group("a", 1)))
        }
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupTree(listOf(group("a", 0), group("b", 0)))
        }
    }

    @Test fun createsRenamesAndReordersGroupsWithoutChangingIds() {
        val created = UserDhikrGroupOperations.create(UserDhikrGroupTree(emptyList()), "g1", "الصباح", 11)
        val renamed = UserDhikrGroupOperations.rename(created, "g1", "أذكار الصباح", 12)
        val second = UserDhikrGroupOperations.create(renamed, "g2", "المساء", 13)
        val reordered = UserDhikrGroupOperations.reorder(second, listOf("g2", "g1"))
        assertEquals(listOf("g2", "g1"), UserDhikrGroupTreeValidator.ordered(reordered.groups).map { it.id })
        assertEquals("أذكار الصباح", reordered.groups.single { it.id == "g1" }.name)
    }

    @Test fun addRemoveAndDeleteOnlyAffectGroupMembership() {
        val base = UserDhikrGroupOperations.create(UserDhikrGroupTree(emptyList()), "g1", "مجموعة", 10)
        val added = UserDhikrGroupOperations.addDhikr(base, "g1", "canonical-1", 11)
        assertEquals(listOf("canonical-1"), added.groups.single().dhikrIds)
        val removed = UserDhikrGroupOperations.removeDhikr(added, "g1", "canonical-1", 12)
        assertTrue(removed.groups.single().dhikrIds.isEmpty())
        assertTrue(UserDhikrGroupOperations.delete(removed, "g1").groups.isEmpty())
    }

    @Test fun sourceGroupAndSubgroupSelectionsCanAlwaysBeCheckedAndUnchecked() {
        val parent = UserDhikrSourceSelection("morning")
        val firstChild = UserDhikrSourceSelection("morning", "sub-1")
        val secondChild = UserDhikrSourceSelection("morning", "sub-2")

        val parentSelected = UserDhikrSourceSelectionOperations.setSelected(emptyList(), parent, true)
        assertEquals(listOf(parent), parentSelected)
        assertEquals(emptyList<UserDhikrSourceSelection>(),
            UserDhikrSourceSelectionOperations.setSelected(parentSelected, parent, false))

        val childSelected = UserDhikrSourceSelectionOperations.setSelected(parentSelected, firstChild, true)
        assertEquals(listOf(firstChild), childSelected)
        val twoChildren = UserDhikrSourceSelectionOperations.setSelected(childSelected, secondChild, true)
        assertEquals(listOf(firstChild, secondChild), twoChildren)
        assertEquals(listOf(secondChild),
            UserDhikrSourceSelectionOperations.setSelected(twoChildren, firstChild, false))
        assertEquals(emptyList<UserDhikrSourceSelection>(),
            UserDhikrSourceSelectionOperations.setSelected(listOf(secondChild), secondChild, false))
    }

    @Test fun duplicateDhikrIdsAreRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            group("bad", 0, listOf("d1", "d1"))
        }
    }
}
