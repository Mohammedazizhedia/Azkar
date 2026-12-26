package ai.bfb.azkar.domain.groups

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class UserDhikrGroupManagementControllerTest {
    private class InMemoryRepository : UserDhikrGroupRepository {
        var tree = UserDhikrGroupTree(emptyList())
        var saves = 0
        override fun loadTree(): UserDhikrGroupTree = tree
        override fun saveTree(tree: UserDhikrGroupTree) {
            this.tree = tree
            saves++
        }
    }

    @Test
    fun commandsPersistHierarchyAndPreserveStableGroupAndDhikrIds() {
        val repository = InMemoryRepository()
        val controller = UserDhikrGroupManagementController(repository)

        controller.create("root", "الرئيسية", 10L)
        controller.create("child", "الصباحية", 11L, parentId = "root")
        controller.addDhikr("child", "dhikr-stable-1", 12L)
        controller.rename("child", "أذكار الصباح", 13L)

        val loaded = controller.load()
        assertEquals(listOf("root", "child"), loaded.groups.map { it.id })
        assertEquals("root", loaded.groups.single { it.id == "child" }.parentId)
        assertEquals("أذكار الصباح", loaded.groups.single { it.id == "child" }.name)
        assertEquals(listOf("dhikr-stable-1"), loaded.groups.single { it.id == "child" }.dhikrIds)
        assertEquals(4, repository.saves)
    }

    @Test
    fun reorderMoveAndDeleteArePersistedAsValidatedTree() {
        val repository = InMemoryRepository()
        val controller = UserDhikrGroupManagementController(repository)
        controller.create("root-a", "أ", 10L)
        controller.create("root-b", "ب", 11L)
        controller.create("child", "فرعية", 12L, parentId = "root-a")
        controller.addDhikr("child", "d1", 13L)
        controller.addDhikr("root-a", "d2", 14L)
        controller.moveDhikr("root-a", "root-b", "d2", 15L)

        controller.moveSubgroup("child", "root-b", 16L)
        controller.reorderSiblings(null, listOf("root-b", "root-a"))
        val beforeDelete = controller.load()
        assertEquals("root-b", beforeDelete.groups.single { it.id == "child" }.parentId)
        assertEquals(listOf("d2"), beforeDelete.groups.single { it.id == "root-b" }.dhikrIds)
        assertEquals(listOf("root-b", "root-a"), beforeDelete.groups.filter { it.parentId == null }.map { it.id })

        assertThrows(IllegalArgumentException::class.java) { controller.delete("root-b") }
        val afterDelete = controller.delete("root-b", deleteSubgroups = true)
        assertEquals(listOf("root-a"), afterDelete.groups.map { it.id })
        assertEquals(1, afterDelete.groups.size)
    }

    @Test
    fun metadataAndDhikrOrderCanBeUpdatedWithoutChangingStableIds() {
        val repository = InMemoryRepository()
        val controller = UserDhikrGroupManagementController(repository)
        controller.create("root", "المجموعة", 10L)
        controller.addDhikr("root", "d1", 11L)
        controller.addDhikr("root", "d2", 12L)

        controller.updateDetails("root", "مجموعة معدلة", "وصف المجموعة", "#3976B8", 13L)
        controller.reorderDhikr("root", listOf("d2", "d1"), 14L)

        val group = controller.load().groups.single()
        assertEquals("root", group.id)
        assertEquals("مجموعة معدلة", group.name)
        assertEquals("وصف المجموعة", group.description)
        assertEquals("#3976B8", group.colorHex)
        assertEquals(listOf("d2", "d1"), group.dhikrIds)
    }

    @Test
    fun replacingMembershipAndOrderUsesOneAtomicRepositorySave() {
        val repository = InMemoryRepository()
        val controller = UserDhikrGroupManagementController(repository)
        controller.create("root", "المجموعة", 10L)
        val savesBefore = repository.saves

        controller.replaceDhikrMembers("root", listOf("d2", "d1"), 11L)

        assertEquals(savesBefore + 1, repository.saves)
        assertEquals(listOf("d2", "d1"), controller.load().groups.single().dhikrIds)
    }

    @Test
    fun invalidDhikrOrderDoesNotPersist() {
        val repository = InMemoryRepository()
        val controller = UserDhikrGroupManagementController(repository)
        controller.create("root", "المجموعة", 10L)
        controller.addDhikr("root", "d1", 11L)
        val saves = repository.saves
        assertThrows(IllegalArgumentException::class.java) {
            controller.reorderDhikr("root", listOf("not-a-member"), 12L)
        }
        assertEquals(saves, repository.saves)
    }

    @Test
    fun failedCommandDoesNotPersistAnyPartialChange() {
        val repository = InMemoryRepository()
        val controller = UserDhikrGroupManagementController(repository)
        controller.create("root", "رئيسية", 10L)
        val savesBefore = repository.saves

        assertThrows(IllegalArgumentException::class.java) {
            controller.create("child", "فرعية", 11L, parentId = "missing")
        }
        assertEquals(savesBefore, repository.saves)
        assertEquals(listOf("root"), repository.tree.groups.map { it.id })
    }
    @Test
    fun saveGroupCreatesDetailsAndMembersInOneAtomicWrite() {
        val repository = InMemoryRepository()
        val controller = UserDhikrGroupManagementController(repository)

        val created = controller.saveGroup(
            groupId = null,
            newGroupId = "new-group",
            name = "مجموعة جديدة",
            description = "وصف",
            colorHex = "#3976B8",
            parentId = null,
            orderedDhikrIds = listOf("d2", "d1"),
            nowEpochMillis = 20L
        )

        assertEquals(1, repository.saves)
        val group = created.groups.single()
        assertEquals("new-group", group.id)
        assertEquals("مجموعة جديدة", group.name)
        assertEquals("وصف", group.description)
        assertEquals("#3976B8", group.colorHex)
        assertEquals(listOf("d2", "d1"), group.dhikrIds)
    }

    @Test
    fun saveGroupEditsDetailsAndMembershipTogetherAndRejectsDuplicateMembers() {
        val repository = InMemoryRepository()
        val controller = UserDhikrGroupManagementController(repository)
        controller.create("existing", "قبل", 10L)
        val savesBefore = repository.saves

        val updated = controller.saveGroup(
            groupId = "existing",
            newGroupId = "unused",
            name = "بعد",
            description = "تفاصيل محدثة",
            colorHex = "#568A62",
            parentId = null,
            orderedDhikrIds = listOf("d3", "d1"),
            nowEpochMillis = 11L
        )

        assertEquals(savesBefore + 1, repository.saves)
        val group = updated.groups.single()
        assertEquals("existing", group.id)
        assertEquals("بعد", group.name)
        assertEquals("تفاصيل محدثة", group.description)
        assertEquals(listOf("d3", "d1"), group.dhikrIds)

        val savesAfterEdit = repository.saves
        assertThrows(IllegalArgumentException::class.java) {
            controller.saveGroup(
                groupId = "existing",
                newGroupId = "unused",
                name = "بعد",
                description = "تفاصيل",
                colorHex = "#568A62",
                parentId = null,
                orderedDhikrIds = listOf("d1", "d1"),
                nowEpochMillis = 12L
            )
        }
        assertEquals(savesAfterEdit, repository.saves)
    }

    @Test
    fun saveGroupPersistsComposedGroupsAndMembersInOneAtomicWrite() {
        val repository = InMemoryRepository()
        val controller = UserDhikrGroupManagementController(repository)
        controller.saveGroup(null, "source", "مجموعة المصدر", "", "#2F8F78", null, listOf("d1"), 10L)
        val savesBefore = repository.saves

        val created = controller.saveGroup(
            groupId = null,
            newGroupId = "composed",
            name = "المجموعة المركبة",
            description = "",
            colorHex = "#3976B8",
            parentId = null,
            orderedDhikrIds = listOf("d2"),
            includedGroupIds = listOf("source"),
            nowEpochMillis = 11L
        )

        assertEquals(savesBefore + 1, repository.saves)
        val group = created.groups.single { it.id == "composed" }
        assertEquals(listOf("d2"), group.dhikrIds)
        assertEquals(listOf("source"), group.includedGroupIds)
    }

    @Test
    fun saveGroupPersistsV12SourceSelectionsAndDirectLibraryReferences() {
        val repository = InMemoryRepository()
        val controller = UserDhikrGroupManagementController(repository)
        val selections = listOf(
            UserDhikrSourceSelection("group_003"),
            UserDhikrSourceSelection("group_001", "group_001_sub_08")
        )
        val created = controller.saveGroup(
            groupId = null,
            newGroupId = "v12-composite",
            name = "أوراد مركبة",
            description = "",
            colorHex = "#3976B8",
            parentId = null,
            orderedDhikrIds = listOf("encyclopedia-v12-001", "encyclopedia-v12-003", "personal-1"),
            nowEpochMillis = 20L,
            directDhikrIds = listOf("personal-1"),
            sourceSelections = selections
        )
        val group = created.groups.single()
        assertEquals(listOf("personal-1"), group.directDhikrIds)
        assertEquals(selections, group.sourceSelections)
        assertEquals(
            listOf("encyclopedia-v12-001", "encyclopedia-v12-003", "personal-1"),
            group.dhikrIds
        )
    }

    @Test
    fun saveGroupRejectsDuplicateSiblingNamesWithoutSaving() {
        val repository = InMemoryRepository()
        val controller = UserDhikrGroupManagementController(repository)
        controller.saveGroup(null, "one", "الصباح", "", "#2F8F78", null, emptyList(), 10L)
        val savesBefore = repository.saves

        assertThrows(IllegalArgumentException::class.java) {
            controller.saveGroup(null, "two", "الصباح", "", "#2F8F78", null, listOf("d1"), 11L)
        }

        assertEquals(savesBefore, repository.saves)
        assertEquals(listOf("one"), repository.tree.groups.map { it.id })
    }

}
