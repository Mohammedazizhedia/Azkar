package ai.bfb.azkar.domain.groups

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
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
            colorHex = "#123456"
        )
    ))

    @Test
    fun roundTripsEmptyGroupsHierarchyMembershipAndAppearance() {
        val original = tree()
        assertEquals(original, UserDhikrGroupJsonCodec.decode(UserDhikrGroupJsonCodec.encode(original)))
    }

    @Test
    fun preservesInputArrayOrderAsWellAsExplicitSiblingPositions() {
        val canonical = tree()
        val reversed = UserDhikrGroupTree(canonical.groups.reversed())
        assertEquals(reversed, UserDhikrGroupJsonCodec.decode(UserDhikrGroupJsonCodec.encode(reversed)))
    }

    @Test
    fun rejectsUnsupportedSchemaVersionAndUnknownFields() {
        val encoded = UserDhikrGroupJsonCodec.encode(tree())
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupJsonCodec.decode(encoded.replace("\"schemaVersion\":2", "\"schemaVersion\":1"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupJsonCodec.decode(encoded.replace("\"groups\":[", "\"unexpected\":true,\"groups\":["))
        }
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
