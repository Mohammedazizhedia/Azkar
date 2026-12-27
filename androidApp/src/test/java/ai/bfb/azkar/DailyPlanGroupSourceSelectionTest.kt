package ai.bfb.azkar

import ai.bfb.azkar.domain.groups.UserDhikrSourceSelection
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
}
