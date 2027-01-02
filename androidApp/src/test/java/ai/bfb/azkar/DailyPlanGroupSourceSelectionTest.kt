package ai.bfb.azkar

import ai.bfb.azkar.domain.groups.UserDhikrSourceSelection
import ai.bfb.azkar.domain.groups.UserDhikrGroupRepository
import ai.bfb.azkar.domain.groups.UserDhikrGroupTree
import ai.bfb.azkar.domain.groups.UserDhikrGroupManagementController
import org.junit.Assert.assertEquals
import org.junit.Test

class DailyPlanGroupSourceSelectionTest {
    @Test
    fun fullSourceGroupIsStoredAsAReferenceWithoutDuplicatedDirectMembers() {
        val source = AdhkarSourceGroupOption(
            id = "group_001",
            name = "أذكار الصباح",
            itemIds = listOf("a", "b", "c"),
            subgroups = listOf(
                AdhkarSourceSubgroupOption("group_001_sub_01", "الاستيقاظ", listOf("a", "b")),
                AdhkarSourceSubgroupOption("group_001_sub_02", "الصباح", listOf("c"))
            )
        )

        val result = resolveDailyPlanGroupMembership(listOf(source), listOf("a", "b", "c", "a"))

        assertEquals(listOf(UserDhikrSourceSelection("group_001")), result.sourceSelections)
        assertEquals(emptyList<String>(), result.directDhikrIds)
    }

    @Test
    fun completeSubgroupIsReferencedAndUncoveredMembersRemainDirect() {
        val source = AdhkarSourceGroupOption(
            id = "group_001",
            name = "أذكار الصباح",
            itemIds = listOf("a", "b", "c", "d"),
            subgroups = listOf(
                AdhkarSourceSubgroupOption("group_001_sub_01", "الاستيقاظ", listOf("a", "b")),
                AdhkarSourceSubgroupOption("group_001_sub_02", "الصباح", listOf("c"))
            )
        )

        val result = resolveDailyPlanGroupMembership(listOf(source), listOf("a", "b", "d"))

        assertEquals(
            listOf(UserDhikrSourceSelection("group_001", "group_001_sub_01")),
            result.sourceSelections
        )
        assertEquals(listOf("d"), result.directDhikrIds)
    }

    @Test
    fun incompleteSourceGroupDoesNotBecomeAReference() {
        val source = AdhkarSourceGroupOption(
            id = "group_001",
            name = "أذكار الصباح",
            itemIds = listOf("a", "b"),
            subgroups = emptyList()
        )

        val result = resolveDailyPlanGroupMembership(listOf(source), listOf("a"))

        assertEquals(emptyList<UserDhikrSourceSelection>(), result.sourceSelections)
        assertEquals(listOf("a"), result.directDhikrIds)
    }

    @Test
    fun dailyPlanMembershipRoundTripsThroughTheSameUserGroupController() {
        // V13 is the sole active encyclopedia source; persisted references must round-trip unchanged.
        val source = AdhkarSourceGroupOption(
            id = "v13_morning",
            name = "أذكار الصباح",
            itemIds = listOf("dhikr-a", "dhikr-b", "dhikr-c"),
            subgroups = listOf(
                AdhkarSourceSubgroupOption("wake", "أذكار الاستيقاظ", listOf("dhikr-a", "dhikr-b")),
                AdhkarSourceSubgroupOption("morning", "أذكار الصباح", listOf("dhikr-c"))
            )
        )
        val selectedIds = listOf("dhikr-a", "dhikr-b", "personal-x")
        val membership = resolveDailyPlanGroupMembership(listOf(source), selectedIds)
        val repository = object : UserDhikrGroupRepository {
            var stored = UserDhikrGroupTree(emptyList())
            override fun loadTree() = stored
            override fun saveTree(tree: UserDhikrGroupTree) { stored = tree }
        }
        val controller = UserDhikrGroupManagementController(repository)

        val saved = controller.saveGroup(
            groupId = null,
            newGroupId = "daily-plan-group",
            name = "مجموعة الخطة",
            description = "",
            colorHex = "#2F8F78",
            orderedDhikrIds = selectedIds,
            nowEpochMillis = 1,
            directDhikrIds = membership.directDhikrIds,
            sourceSelections = membership.sourceSelections
        )
        val reopened = controller.load().groups.single()

        assertEquals(saved.groups.single(), reopened)
        assertEquals(selectedIds, reopened.dhikrIds)
        assertEquals(listOf("personal-x"), reopened.directDhikrIds)
        assertEquals(
            listOf(UserDhikrSourceSelection("v13_morning", "wake")),
            reopened.sourceSelections
        )
    }

    @Test
    fun savedGroupPersonalMembersAreResolvedFromTheUnifiedLibraryOptions() {
        val planOptions = listOf(
            Dhikr(id = "plan-a", title = "A", text = "A", virtue = "", source = "", initialTarget = 1, canonicalDhikrId = "a")
        )
        val libraryOptions = listOf(
            Dhikr(id = "library-b", title = "B", text = "B", virtue = "", source = "", initialTarget = 3, canonicalDhikrId = "b"),
            Dhikr(id = "library-a-alias", title = "A alias", text = "A", virtue = "", source = "", initialTarget = 1, canonicalDhikrId = "a")
        )

        val resolved = dailyPlanPersonalOptions(planOptions, libraryOptions, sourceCanonicalIds = emptySet())

        assertEquals(listOf("a", "b"), resolved.map { it.canonicalDhikrId })
    }

    @Test
    fun sourceEncyclopediaMembersAreNotDuplicatedAsPersonalLibraryItems() {
        val libraryOptions = listOf(
            Dhikr(id = "library-a", title = "A", text = "A", virtue = "", source = "", initialTarget = 1, canonicalDhikrId = "a")
        )

        val resolved = dailyPlanPersonalOptions(emptyList(), libraryOptions, sourceCanonicalIds = setOf("a"))

        assertEquals(emptyList<Dhikr>(), resolved)
    }

}
