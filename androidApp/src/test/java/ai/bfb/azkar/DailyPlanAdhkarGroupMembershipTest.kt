package ai.bfb.azkar

import ai.bfb.azkar.domain.groups.UserDhikrSourceSelection
import org.junit.Assert.assertEquals
import org.junit.Test

class DailyPlanAdhkarGroupMembershipTest {
    @Test
    fun selectingWholeGroupStoresGroupReferenceWithoutDirectDuplicates() {
        val membership = resolveDailyPlanGroupMembership(
            sourceGroups = listOf(
                AdhkarSourceGroupOption(
                    id = "morning",
                    name = "الصباح",
                    itemIds = listOf("dhikr-1", "dhikr-2"),
                    subgroups = listOf(
                        AdhkarSourceSubgroupOption("sub-a", "الاستفتاح", listOf("dhikr-1"))
                    )
                )
            ),
            selectedCanonicalIds = listOf("dhikr-1", "dhikr-2", "dhikr-1")
        )

        assertEquals(listOf(UserDhikrSourceSelection("morning")), membership.sourceSelections)
        assertEquals(emptyList<String>(), membership.directDhikrIds)
    }

    @Test
    fun selectingSubgroupAndStandaloneDhikrKeepsOnlyStandaloneAsDirectMember() {
        val membership = resolveDailyPlanGroupMembership(
            sourceGroups = listOf(
                AdhkarSourceGroupOption(
                    id = "morning",
                    name = "الصباح",
                    itemIds = listOf("dhikr-1", "dhikr-2"),
                    subgroups = listOf(
                        AdhkarSourceSubgroupOption("sub-a", "الاستفتاح", listOf("dhikr-1"))
                    )
                )
            ),
            selectedCanonicalIds = listOf("dhikr-1", "personal-1", "dhikr-1")
        )

        assertEquals(
            listOf(UserDhikrSourceSelection("morning", "sub-a")),
            membership.sourceSelections
        )
        assertEquals(listOf("personal-1"), membership.directDhikrIds)
    }

    @Test
    fun selectingPartialGroupMembersDoesNotClaimWholeGroup() {
        val membership = resolveDailyPlanGroupMembership(
            sourceGroups = listOf(
                AdhkarSourceGroupOption(
                    id = "morning",
                    name = "الصباح",
                    itemIds = listOf("dhikr-1", "dhikr-2"),
                    subgroups = emptyList()
                )
            ),
            selectedCanonicalIds = listOf("dhikr-1")
        )

        assertEquals(emptyList<UserDhikrSourceSelection>(), membership.sourceSelections)
        assertEquals(listOf("dhikr-1"), membership.directDhikrIds)
    }
    @Test
    fun emptySelectionCreatesNoGroupMembership() {
        val membership = resolveDailyPlanGroupMembership(
            sourceGroups = listOf(
                AdhkarSourceGroupOption(
                    id = "morning",
                    name = "الصباح",
                    itemIds = listOf("dhikr-1"),
                    subgroups = emptyList()
                )
            ),
            selectedCanonicalIds = emptyList()
        )

        assertEquals(emptyList<UserDhikrSourceSelection>(), membership.sourceSelections)
        assertEquals(emptyList<String>(), membership.directDhikrIds)
    }

}
