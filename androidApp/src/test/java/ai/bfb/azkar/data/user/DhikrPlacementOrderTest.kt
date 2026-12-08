package ai.bfb.azkar.data.user

import org.junit.Assert.assertEquals
import org.junit.Test

class DhikrPlacementOrderTest {
    @Test fun reorderSubsetKeepsOtherPlacementsInTheirSlots() {
        assertEquals(
            listOf("a", "d", "c", "b", "e"),
            mergeDhikrPlacementOrder(
                existingOrder = listOf("a", "b", "c", "d", "e"),
                reorderedIds = listOf("d", "b")
            )
        )
    }

    @Test fun newPlacementsAreAppendedWithoutDuplicatingExistingIds() {
        assertEquals(
            listOf("c", "b", "a"),
            mergeDhikrPlacementOrder(
                existingOrder = listOf("a", "b"),
                reorderedIds = listOf("c", "a", "c")
            )
        )
    }

    @Test fun emptyExistingOrderUsesTheRequestedOrder() {
        assertEquals(
            listOf("b", "a"),
            mergeDhikrPlacementOrder(emptyList(), listOf("b", "a"))
        )
    }
}
