package ai.bfb.azkar.domain.session

import org.junit.Assert.assertEquals
import org.junit.Test

class FocusSessionStateTest {
    @Test
    fun acceptsValidRecoverableSession() {
        val session = FocusSessionState(
            collectionId = "morning",
            activePlacementId = "morning-01",
            startedAtEpochMillis = 100L,
            lastActivityAtEpochMillis = 200L,
            totalIncrements = 3
        )
        assertEquals("morning", session.collectionId)
        assertEquals(3, session.totalIncrements)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsActivityBeforeSessionStart() {
        FocusSessionState("morning", "morning-01", 200L, 100L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeIncrementCount() {
        FocusSessionState("morning", "morning-01", 100L, 100L, -1)
    }
}
