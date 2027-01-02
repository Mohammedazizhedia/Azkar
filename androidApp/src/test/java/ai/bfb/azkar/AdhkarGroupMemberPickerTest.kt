package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Test

class AdhkarGroupMemberPickerTest {
    @Test
    fun duplicateCanonicalDhikrIdsProduceOnlyOnePickerRow() {
        val options = listOf(
            AdhkarGroupMemberOption(
                id = "dhikr-1",
                title = "الذكر الأصلي",
                sectionId = "morning",
                subgroupId = "first"
            ),
            AdhkarGroupMemberOption(
                id = "dhikr-1",
                title = "إسقاط مكرر للذكر",
                sectionId = "evening",
                subgroupId = "second"
            ),
            AdhkarGroupMemberOption(
                id = "dhikr-2",
                title = "ذكر آخر",
                sectionId = "morning",
                subgroupId = "first"
            )
        )

        val result = distinctDhikrMemberOptions(options)

        assertEquals(listOf("dhikr-1", "dhikr-2"), result.map { it.id })
        assertEquals("الذكر الأصلي", result.first().title)
    }
}
