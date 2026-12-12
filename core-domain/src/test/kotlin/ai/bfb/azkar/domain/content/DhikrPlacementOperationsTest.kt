package ai.bfb.azkar.domain.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class DhikrPlacementOperationsTest {
    private val taxonomy = listOf(
        ContentGroupDefinition("morning", ContentGroupKind.SECTION, "أذكار الصباح", 0),
        ContentGroupDefinition("evening", ContentGroupKind.SECTION, "أذكار المساء", 1),
        ContentGroupDefinition("travel", ContentGroupKind.SUBGROUP, "السفر", 0, "morning"),
        ContentGroupDefinition("home", ContentGroupKind.SUBGROUP, "المنزل", 1, "morning"),
        ContentGroupDefinition("other", ContentGroupKind.SUBGROUP, "قسم آخر", 0, "evening")
    )

    private fun placement(
        id: String,
        dhikrId: String,
        sectionId: String?,
        position: Int,
        count: Int,
        subgroupId: String? = null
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
        sectionTitleAr = sectionId?.let { taxonomy.single { group -> group.id == it }.titleAr },
        subgroupId = subgroupId,
        subgroupTitleAr = subgroupId?.let { taxonomy.single { group -> group.id == it }.titleAr }
    )

    @Test
    fun movePreservesPlacementIdentityRepetitionAndUsesCanonicalDestinationTitles() {
        val source = placement("stable-p", "d1", "evening", 7, 3)
        val existing = (1..3).map { placement("m$it", "md$it", "morning", it, 1) }
        val moved = DhikrPlacementOperations.move(
            existing + source, taxonomy, "stable-p", "morning", DhikrCollection.MORNING, "travel"
        ).single { it.id == "stable-p" }

        assertEquals("d1", moved.dhikrId)
        assertEquals(3, moved.repetition.defaultCount)
        assertEquals(100, moved.repetition.ijtihadiCount)
        assertEquals("أذكار الصباح", moved.sectionTitleAr)
        assertEquals("السفر", moved.subgroupTitleAr)
        assertEquals(1, moved.position)
    }

    @Test
    fun moveRenumbersSourceByPositionNotInputListOrder() {
        val source = placement("source", "d-source", "evening", 2, 2)
        val items = listOf(
            placement("e9", "d9", "evening", 9, 1),
            placement("e2", "d2", "evening", 2, 1),
            source,
            placement("m1", "dm1", "morning", 1, 1)
        )
        val result = DhikrPlacementOperations.move(items, taxonomy, "source", "morning", DhikrCollection.MORNING)
        assertEquals(1, result.single { it.id == "e2" }.position)
        assertEquals(2, result.single { it.id == "e9" }.position)
    }

    @Test
    fun copyCreatesIndependentPlacementIdAndDoesNotAlterSource() {
        val source = placement("source", "d1", "evening", 1, 3)
        val result = DhikrPlacementOperations.copy(
            listOf(source), taxonomy, "source", "copy", "morning", DhikrCollection.MORNING, "home"
        )
        val copied = result.single { it.id == "copy" }
        assertNotEquals(source.id, copied.id)
        assertEquals(source.repetition, copied.repetition)
        assertEquals("evening", result.single { it.id == "source" }.sectionId)
        assertEquals("المنزل", copied.subgroupTitleAr)
    }

    @Test
    fun copyAppendsWithinTargetSubgroupOnly() {
        val otherSubgroup = (1..12).map { placement("o$it", "od$it", "morning", it, 1, "travel") }
        val target = (1..9).map { placement("t$it", "td$it", "morning", it, 1, "home") }
        val source = placement("source", "source-d", "evening", 1, 2)
        val result = DhikrPlacementOperations.copy(
            otherSubgroup + target + source, taxonomy, "source", "copied", "morning",
            DhikrCollection.MORNING, "home"
        )
        assertEquals(10, result.single { it.id == "copied" }.position)
        assertEquals(12, result.count { it.subgroupId == "travel" })
    }

    @Test
    fun rejectsUnknownDestinationSectionAndSubgroup() {
        val source = placement("source", "d1", "evening", 1, 3)
        assertThrows(IllegalArgumentException::class.java) {
            DhikrPlacementOperations.copy(listOf(source), taxonomy, "source", "c1", "missing", DhikrCollection.MORNING)
        }
        assertThrows(IllegalArgumentException::class.java) {
            DhikrPlacementOperations.copy(listOf(source), taxonomy, "source", "c2", "morning", DhikrCollection.MORNING, "missing")
        }
    }

    @Test
    fun rejectsSubgroupBelongingToDifferentSection() {
        val source = placement("source", "d1", "evening", 1, 3)
        assertThrows(IllegalArgumentException::class.java) {
            DhikrPlacementOperations.move(listOf(source), taxonomy, "source", "morning", DhikrCollection.MORNING, "other")
        }
    }

    @Test
    fun rejectsDuplicateDhikrAndDuplicatePlacementIds() {
        val source = placement("source", "d1", "evening", 1, 3)
        val existing = placement("existing", "d1", "morning", 1, 1)
        assertThrows(IllegalArgumentException::class.java) {
            DhikrPlacementOperations.copy(listOf(source, existing), taxonomy, "source", "copy", "morning", DhikrCollection.MORNING)
        }
        assertThrows(IllegalArgumentException::class.java) {
            DhikrPlacementOperations.move(listOf(source, source.copy(sectionId = "evening")), taxonomy, "source", "morning", DhikrCollection.MORNING)
        }
    }

    @Test
    fun rejectsCopyOfDhikrAlreadyPresentInDestinationSubgroup() {
        val source = placement("source", "d1", "evening", 1, 3)
        val existing = placement("existing", "d1", "morning", 1, 1, "home")
        assertThrows(IllegalArgumentException::class.java) {
            DhikrPlacementOperations.copy(listOf(source, existing), taxonomy, "source", "copy", "morning", DhikrCollection.MORNING, "home")
        }
    }

    @Test
    fun rejectsMoveToSameSectionAndSubgroup() {
        val source = placement("source", "d1", "morning", 1, 3, "home")
        assertThrows(IllegalArgumentException::class.java) {
            DhikrPlacementOperations.move(listOf(source), taxonomy, "source", "morning", DhikrCollection.MORNING, "home")
        }
    }

    @Test
    fun moveFromUnsectionedLegacyPlacementIsSupported() {
        val source = placement("legacy", "d1", null, 1, 3)
        val result = DhikrPlacementOperations.move(listOf(source), taxonomy, "legacy", "morning", DhikrCollection.MORNING)
        assertTrue(result.single().sectionId == "morning")
        assertEquals("أذكار الصباح", result.single().sectionTitleAr)
    }
}
