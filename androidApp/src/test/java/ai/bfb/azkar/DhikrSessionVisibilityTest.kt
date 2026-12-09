package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Test

class DhikrSessionVisibilityTest {
    @Test fun sessionHidingDoesNotChangeCanonicalMembershipOrOrder() {
        assertEquals(
            listOf("b", "d"),
            visibleDhikrSessionIds(
                sessionIds = listOf("a", "b", "c", "d"),
                hiddenIds = setOf("a"),
                dismissedIds = setOf("c"),
                showCompleted = false
            )
        )
    }

    @Test fun reopeningWithEmptySessionVisibilityShowsAllMembersAgain() {
        val canonicalIds = listOf("morning-1", "evening-2", "custom-3")
        assertEquals(
            canonicalIds,
            visibleDhikrSessionIds(canonicalIds, emptySet(), emptySet(), showCompleted = false)
        )
    }

    @Test fun showCompletedOverridesSessionOnlyVisibility() {
        val canonicalIds = listOf("a", "b", "c")
        assertEquals(
            canonicalIds,
            visibleDhikrSessionIds(canonicalIds, setOf("a"), setOf("b"), showCompleted = true)
        )
    }

    @Test fun globalIdsNotInTheSessionCannotAffectSessionVisibility() {
        assertEquals(
            listOf("session-1", "session-2"),
            visibleDhikrSessionIds(
                listOf("session-1", "session-2"),
                hiddenIds = setOf("global-hidden"),
                dismissedIds = setOf("global-dismissed"),
                showCompleted = false
            )
        )
    }
}
