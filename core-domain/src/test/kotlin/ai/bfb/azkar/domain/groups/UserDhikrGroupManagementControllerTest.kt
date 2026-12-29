package ai.bfb.azkar.domain.groups

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class UserDhikrGroupManagementControllerTest {
    private class InMemoryRepository : UserDhikrGroupRepository {
        var tree = UserDhikrGroupTree(emptyList())
        var saves = 0
        override fun loadTree() = tree
        override fun saveTree(tree: UserDhikrGroupTree) { this.tree = tree; saves++ }
    }

    @Test fun createsAndEditsOneV12BackedGroupAtomically() {
        val repository = InMemoryRepository()
        val controller = UserDhikrGroupManagementController(repository)
        val selections = listOf(UserDhikrSourceSelection("group_003"),
            UserDhikrSourceSelection("group_001", "group_001_sub_02"))
        val created = controller.saveGroup(
            groupId = null, newGroupId = "g1", name = "أوراد الصباح",
            description = "وصف", colorHex = "#3976B8",
            orderedDhikrIds = listOf("v12-a", "v12-b", "personal-1"),
            nowEpochMillis = 10, directDhikrIds = listOf("personal-1"),
            sourceSelections = selections
        )
        assertEquals(1, repository.saves)
        val group = created.groups.single()
        assertEquals(listOf("v12-a", "v12-b", "personal-1"), group.dhikrIds)
        assertEquals(listOf("personal-1"), group.directDhikrIds)
        assertEquals(selections, group.sourceSelections)

        val updated = controller.saveGroup(
            groupId = "g1", newGroupId = "unused", name = "أورادي",
            description = "محدث", colorHex = "#568A62",
            orderedDhikrIds = listOf("personal-1", "v12-b"),
            nowEpochMillis = 11, directDhikrIds = listOf("personal-1"),
            sourceSelections = listOf(UserDhikrSourceSelection("group_001", "group_001_sub_02"))
        )
        assertEquals(2, repository.saves)
        assertEquals(listOf("personal-1", "v12-b"), updated.groups.single().dhikrIds)
        assertEquals("أورادي", updated.groups.single().name)
    }

    @Test fun rejectsEmptyGroupsAndDoesNotPersistThem() {
        val repository = InMemoryRepository()
        val controller = UserDhikrGroupManagementController(repository)
        assertThrows(IllegalArgumentException::class.java) {
            controller.saveGroup(null, "empty", "مجموعة فارغة", "", "#2F8F78", emptyList(), 10)
        }
        assertEquals(0, repository.saves)
        assertEquals(emptyList<UserDhikrGroup>(), repository.tree.groups)
    }

    @Test fun rejectsDuplicateMembersAndPreservesRepositoryState() {
        val repository = InMemoryRepository()
        val controller = UserDhikrGroupManagementController(repository)
        assertThrows(IllegalArgumentException::class.java) {
            controller.saveGroup(null, "g1", "مجموعة", "", "#2F8F78",
                listOf("d1", "d1"), 10)
        }
        assertEquals(0, repository.saves)
        assertEquals(emptyList<UserDhikrGroup>(), repository.tree.groups)
    }

    @Test fun reordersAndDeletesFlatGroups() {
        val repository = InMemoryRepository()
        val controller = UserDhikrGroupManagementController(repository)
        controller.saveGroup(null, "a", "أ", "", "#2F8F78", listOf("d1"), 10)
        controller.saveGroup(null, "b", "ب", "", "#2F8F78", listOf("d2"), 11)
        controller.reorderGroups(listOf("b", "a"))
        assertEquals(listOf("b", "a"), controller.load().groups.map { it.id })
        controller.delete("b")
        assertEquals(listOf("a"), controller.load().groups.map { it.id })
    }
}
