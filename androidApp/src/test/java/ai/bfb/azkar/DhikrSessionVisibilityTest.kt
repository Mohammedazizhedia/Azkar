package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Test

class DhikrSessionVisibilityTest {
    @Test fun sessionHidingPreservesCanonicalMembershipAndOrder() {
        assertEquals(
            listOf("b", "d"),
            visibleDhikrSessionIds(listOf("a", "b", "c", "d"), setOf("a"), setOf("c"), false)
        )
    }

    @Test fun reopeningWithEmptySessionVisibilityShowsEveryMemberAgain() {
        val ids = listOf("morning-1", "evening-2", "custom-3")
        assertEquals(ids, visibleDhikrSessionIds(ids, emptySet(), emptySet(), false))
    }

    @Test fun showCompletedOverridesSessionOnlyVisibility() {
        val ids = listOf("a", "b", "c")
        assertEquals(ids, visibleDhikrSessionIds(ids, setOf("a"), setOf("b"), true))
    }

    @Test fun globalHiddenIdsCannotHideSessionMembers() {
        assertEquals(
            listOf("session-1", "session-2"),
            visibleDhikrSessionIds(listOf("session-1", "session-2"), setOf("global-hidden"), setOf("global-dismissed"), false)
        )
    }
}
