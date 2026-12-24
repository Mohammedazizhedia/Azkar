package ai.bfb.azkar.domain.groups

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class UnifiedAdhkarReorderPolicyTest {
    @Test
    fun movingItemBeforeTargetPreservesOtherSiblingOrder() {
        assertEquals(
            listOf("a", "d", "b", "c"),
            UnifiedAdhkarReorderPolicy.moveWithinScope(
                orderedIds = listOf("a", "b", "c", "d"),
                sourceId = "d",
                targetId = "b"
            )
        )
    }

    @Test
    fun movingItemAfterTargetUsesTheTargetSlot() {
        assertEquals(
            listOf("a", "b", "d", "c"),
            UnifiedAdhkarReorderPolicy.moveWithinScope(
                orderedIds = listOf("a", "b", "c", "d"),
                sourceId = "d",
                targetId = "b",
                placeAfterTarget = true
            )
        )
    }


    @Test
    fun movingLogicalBlockBeforeTargetPreservesInternalAndUntouchedOrder() {
        assertEquals(
            listOf("a", "c", "d", "b", "e"),
            UnifiedAdhkarReorderPolicy.moveBlockBefore(
                orderedIds = listOf("a", "b", "c", "d", "e"),
                movingIds = listOf("c", "d"),
                targetId = "b"
            )
        )
    }

    @Test
    fun blockCannotBeMovedIntoItself() {
        assertThrows(IllegalArgumentException::class.java) {
            UnifiedAdhkarReorderPolicy.moveBlockBefore(
                orderedIds = listOf("a", "b", "c"),
                movingIds = listOf("b", "c"),
                targetId = "c"
            )
        }
    }

    @Test
    fun sameItemDropIsANoOp() {
        val order = listOf("a", "b")
        assertEquals(order, UnifiedAdhkarReorderPolicy.moveWithinScope(order, "a", "a"))
    }

    @Test
    fun crossScopeDropIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            UnifiedAdhkarReorderPolicy.requireSameScope(
                "root-child",
                "other-root-child",
                mapOf("root-child" to "root-a", "other-root-child" to "root-b")
            )
        }
    }

    @Test
    fun hiddenItemsKeepTheirSlotsWhenVisibleItemsMove() {
        assertEquals(
            listOf("a", "d", "hidden-1", "b", "hidden-2", "c"),
            UnifiedAdhkarReorderPolicy.mergeVisibleOrder(
                existingOrder = listOf("a", "b", "hidden-1", "c", "hidden-2"),
                reorderedVisibleIds = listOf("d", "b", "c")
            )
        )
    }

    @Test
    fun exactMembershipRejectsMissingOrDuplicatedSiblings() {
        assertThrows(IllegalArgumentException::class.java) {
            UnifiedAdhkarReorderPolicy.requireExactMembership(
                listOf("a", "b"),
                listOf("a", "a")
            )
        }
    }
}
