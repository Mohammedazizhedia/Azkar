package ai.bfb.azkar.data.user

import org.junit.Assert.assertEquals
import org.junit.Test

class DhikrOrderScopeTest {
    @Test
    fun collectionScopeKeepsLegacyCollectionIdWhenNoSubgroupIsSelected() {
        assertEquals("morning", dhikrOrderScopeId("morning", null))
    }

    @Test
    fun subgroupScopeUsesStableNamespacedId() {
        assertEquals(
            "morning::subgroup::sayyid",
            dhikrOrderScopeId("morning", "sayyid")
        )
    }

    @Test
    fun emptySubgroupIdRetainsExistingStringBehavior() {
        assertEquals("morning::subgroup::", dhikrOrderScopeId("morning", ""))
    }

    @Test
    fun scopeDoesNotNormalizeOrRewriteCallerIds() {
        assertEquals(
            "custom:collection::subgroup::sub/group",
            dhikrOrderScopeId("custom:collection", "sub/group")
        )
    }
}
