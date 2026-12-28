package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DhikrSubgroupMembershipTest {
    @Test
    fun oneDhikrRemainsOneParentEntryButAppearsInEveryAssignedSubgroup() {
        val item = Dhikr(
            id = "sample-placement",
            title = "ذكر تجريبي",
            text = "نص الذكر",
            virtue = "",
            source = "",
            initialTarget = 1,
            categoryId = "group_001",
            categoryLabel = "مجموعة تجريبية",
            subgroupId = "sub_a",
            subgroupLabel = "القسم أ",
            subgroupIds = listOf("sub_a", "sub_b", "sub_c"),
            subgroupLabels = listOf("القسم أ", "القسم ب", "القسم ج")
        )

        assertTrue(item.belongsToSubgroup("sub_a"))
        assertTrue(item.belongsToSubgroup("sub_b"))
        assertTrue(item.belongsToSubgroup("sub_c"))
        assertFalse(item.belongsToSubgroup("sub_missing"))
        assertEquals(
            listOf("sub_a" to "القسم أ", "sub_b" to "القسم ب", "sub_c" to "القسم ج"),
            item.subgroupMemberships()
        )
    }
}
