package ai.bfb.azkar.domain.groups

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class UserDhikrGroupJsonCodecTest {
    private fun tree() = UserDhikrGroupTree(listOf(
        UserDhikrGroup(
            id = "root",
            name = "الرئيسية",
            dhikrIds = emptyList(),
            createdAtEpochMillis = 10L,
            updatedAtEpochMillis = 10L,
            position = 0
        ),
        UserDhikrGroup(
            id = "child",
            name = "فرعية",
            dhikrIds = listOf("d1", "d2"),
            createdAtEpochMillis = 11L,
            updatedAtEpochMillis = 12L,
            parentId = "root",
            position = 0,
            description = "وصف",
            colorHex = "#123456",
            directDhikrIds = listOf("d1", "d2"),
            sourceSelections = listOf(
                UserDhikrSourceSelection("group_003"),
                UserDhikrSourceSelection("group_001", "group_001_sub_02")
            )
        )
    ))

    @Test
    fun roundTripsEmptyGroupsHierarchyMembershipAndAppearance() {
        val original = tree()
        val encoded = UserDhikrGroupJsonCodec.encode(original)
        assertTrue(encoded.contains("\"type\":\"group\",\"group_id\":\"group_003\""))
        assertTrue(encoded.contains("\"type\":\"subgroup\",\"group_id\":\"group_001\",\"subgroup_id\":\"group_001_sub_02\""))
        assertEquals(original, UserDhikrGroupJsonCodec.decode(encoded))
    }

    @Test
    fun rejectsUnsupportedSchemaVersionAndUnknownFields() {
        val encoded = UserDhikrGroupJsonCodec.encode(tree())
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupJsonCodec.decode(encoded.replace("\"schemaVersion\":4", "\"schemaVersion\":1"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupJsonCodec.decode(encoded.replace("\"groups\":[", "\"unexpected\":true,\"groups\":["))
        }
    }

    @Test
    fun migratesSchemaThreeGroupsWithoutLosingDirectMembers() {
        val legacy = """{"schemaVersion":3,"groups":[{"id":"old","name":"قديمة","dhikrIds":["d1","d2"],"createdAt":10,"updatedAt":10,"parentId":null,"position":0,"description":"","colorHex":"#2F8F78","includedGroupIds":[]}]}"""
        val decoded = UserDhikrGroupJsonCodec.decode(legacy).groups.single()
        assertEquals(listOf("d1", "d2"), decoded.dhikrIds)
        assertEquals(listOf("d1", "d2"), decoded.directDhikrIds)
        assertEquals(emptyList<UserDhikrSourceSelection>(), decoded.sourceSelections)
    }

    @Test
    fun rejectsInvalidParentAndDuplicateGroupIds() {
        val encoded = UserDhikrGroupJsonCodec.encode(tree())
        val invalidParent = encoded.replace("\"parentId\":\"root\"", "\"parentId\":\"missing\"")
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupJsonCodec.decode(invalidParent)
        }
        val duplicateId = encoded.replace("\"id\":\"child\"", "\"id\":\"root\"")
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupJsonCodec.decode(duplicateId)
        }
    }
}
