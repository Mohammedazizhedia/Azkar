package ai.bfb.azkar.domain.groups

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class UserDhikrGroupJsonCodecTest {
    private fun tree() = UserDhikrGroupTree(listOf(
        UserDhikrGroup(
            id = "g1", name = "أوراد الصباح",
            dhikrIds = listOf("d1", "d2", "personal"),
            createdAtEpochMillis = 10, updatedAtEpochMillis = 10, position = 0,
            directDhikrIds = listOf("personal"),
            sourceSelections = listOf(
                UserDhikrSourceSelection("group_003"),
                UserDhikrSourceSelection("group_001", "group_001_sub_02")
            )
        )
    ))

    @Test fun roundTripsFlatGroupsAndV12References() {
        val original = tree()
        assertEquals(original, UserDhikrGroupJsonCodec.decode(UserDhikrGroupJsonCodec.encode(original)))
    }

    @Test fun normalizesDuplicateStoredPositionsWithoutDroppingGroups() {
        val encoded = UserDhikrGroupJsonCodec.encode(UserDhikrGroupTree(listOf(
            UserDhikrGroup("first", "الأولى", listOf("a"), 10, 10, position = 0),
            UserDhikrGroup("second", "الثانية", listOf("b"), 10, 10, position = 1)
        )))
        val corrupted = encoded.replace("\\"position\\":1", "\\"position\\":0")
        val decoded = UserDhikrGroupJsonCodec.decode(corrupted)
        assertEquals(listOf("first", "second"), decoded.groups.map { it.id })
        assertEquals(listOf(0, 1), decoded.groups.map { it.position })
        assertEquals(listOf("a", "b"), decoded.groups.flatMap { it.dhikrIds })
    }

    @Test fun rejectsUnsupportedSchemaAndUnknownFields() {
        val encoded = UserDhikrGroupJsonCodec.encode(tree())
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupJsonCodec.decode(encoded.replace("\"schemaVersion\":5", "\"schemaVersion\":1"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            UserDhikrGroupJsonCodec.decode(encoded.replace("\"groups\":[", "\"unexpected\":true,\"groups\":["))
        }
    }

    @Test fun migratesOldNestedAndIncludedMembershipIntoFlatGroups() {
        val old = """{"schemaVersion":4,"groups":[
          {"id":"root","name":"رئيسية","dhikrIds":["a"],"createdAt":10,"updatedAt":10,"parentId":null,"position":0,"description":"","colorHex":"#2F8F78","includedGroupIds":["other"],"directDhikrIds":["a"],"sourceSelections":[]},
          {"id":"child","name":"فرعية","dhikrIds":["b"],"createdAt":10,"updatedAt":10,"parentId":"root","position":0,"description":"","colorHex":"#2F8F78","includedGroupIds":[],"directDhikrIds":["b"],"sourceSelections":[]},
          {"id":"other","name":"أخرى","dhikrIds":["c"],"createdAt":10,"updatedAt":10,"parentId":null,"position":1,"description":"","colorHex":"#2F8F78","includedGroupIds":[],"directDhikrIds":["c"],"sourceSelections":[]}
        ]]}"""
        val migrated = UserDhikrGroupJsonCodec.decode(old)
        assertEquals(listOf("a", "b", "c"), migrated.groups.single { it.id == "root" }.dhikrIds)
        assertEquals(listOf("b"), migrated.groups.single { it.id == "child" }.dhikrIds)
        assertEquals(listOf("c"), migrated.groups.single { it.id == "other" }.dhikrIds)
    }

    @Test fun migratesSchemaThreeAndV1Array() {
        val schema3 = """{"schemaVersion":3,"groups":[{"id":"old","name":"قديمة","dhikrIds":["d1","d2"],"createdAt":10,"updatedAt":10,"parentId":null,"position":0,"description":"","colorHex":"#2F8F78","includedGroupIds":[]}]}"""
        assertEquals(listOf("d1", "d2"), UserDhikrGroupJsonCodec.decode(schema3).groups.single().directDhikrIds)
        val v1 = """[{"id":"v1","name":"قديمة","dhikrIds":["d3"],"createdAt":10,"updatedAt":10}]"""
        assertEquals(listOf("d3"), UserDhikrGroupJsonCodec.decodeLegacyV1(v1).groups.single().dhikrIds)
    }
}
