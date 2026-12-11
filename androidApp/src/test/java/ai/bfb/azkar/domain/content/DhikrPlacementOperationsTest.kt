package ai.bfb.azkar.domain.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DhikrPlacementOperationsTest {
    private fun placement(
        id: String,
        dhikrId: String,
        sectionId: String,
        position: Int,
        count: Int
    ) = DhikrPlacement(
        id = id,
        dhikrId = dhikrId,
        collection = DhikrCollection.GENERAL,
        position = position,
        repetition = RepetitionDefinition(
            defaultCount = count,
            selectionPolicy = CountSelectionPolicy.FIXED,
            ijtihadiCount = 100
        ),
        sectionId = sectionId,
        sectionTitleAr = sectionId
    )

    @Test fun copyAppendsAndKeepsSourceAndCountIndependent() {
        val original = placement("p1", "d1", "evening", 7, 3)
        val existing = (1..9).map { placement("e$it", "other$it", "morning", it, 1) }
        val result = DhikrPlacementOperations.copy(
            existing + original, "p1", "p-copy", "morning", "الصباح", DhikrCollection.MORNING
        )
        val copied = result.single { it.id == "p-copy" }
        assertEquals(10, copied.position)
        assertEquals(100, copied.repetition.ijtihadiCount)
        assertTrue(result.any { it.id == "p1" && it.sectionId == "evening" })
        assertNotEquals(original.id, copied.id)
    }

    @Test fun moveAppendsToDestinationAndPreservesPlacementIdentityAndCount() {
        val source = placement("stable-placement", "d1", "evening", 7, 3)
        val existing = (1..9).map { placement("m$it", "other$it", "morning", it, 1) }
        val result = DhikrPlacementOperations.move(
            existing + source, "stable-placement", "morning", "الصباح", DhikrCollection.MORNING
        )
        val moved = result.single { it.id == "stable-placement" }
        assertEquals(10, moved.position)
        assertEquals(100, moved.repetition.ijtihadiCount)
        assertEquals("morning", moved.sectionId)
        assertEquals(10, result.count { it.sectionId == "morning" })
        assertEquals(0, result.count { it.sectionId == "evening" })
    }

    @Test fun copyNumbersWithinDestinationSubgroupNotAcrossItsParentSection() {
        val otherSubgroup = (1..12).map {
            placement("other-$it", "other-dhikr-$it", "morning", it, 1).copy(
                subgroupId = "other-subgroup",
                subgroupTitleAr = "مجموعة أخرى"
            )
        }
        val destinationSubgroup = (1..9).map {
            placement("dest-$it", "dest-dhikr-$it", "morning", it, 1).copy(
                subgroupId = "target-subgroup",
                subgroupTitleAr = "المجموعة المقصودة"
            )
        }
        val source = placement("source", "source-dhikr", "evening", 1, 3)
        val result = DhikrPlacementOperations.copy(
            otherSubgroup + destinationSubgroup + source,
            "source",
            "copied",
            "morning",
            "الصباح",
            DhikrCollection.MORNING,
            destinationSubgroupId = "target-subgroup",
            destinationSubgroupTitleAr = "المجموعة المقصودة"
        )
        assertEquals(10, result.single { it.id == "copied" }.position)
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateDhikrInDestinationIsRejected() {
        val items = listOf(placement("p1", "d1", "evening", 1, 3), placement("p2", "d1", "morning", 1, 3))
        DhikrPlacementOperations.copy(items, "p1", "p3", "morning", "الصباح", DhikrCollection.MORNING)
    }
}
