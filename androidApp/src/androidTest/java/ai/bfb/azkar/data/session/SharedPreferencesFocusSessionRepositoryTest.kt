package ai.bfb.azkar.data.session

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.session.FocusSessionState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesFocusSessionRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val preferences = context.getSharedPreferences(
        SharedPreferencesFocusSessionRepository.PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )
    private lateinit var repository: SharedPreferencesFocusSessionRepository

    @Before
    fun setUp() {
        preferences.edit().clear().commit()
        repository = SharedPreferencesFocusSessionRepository(context, preferences)
    }

    @After
    fun tearDown() {
        preferences.edit().clear().commit()
    }

    @Test
    fun savesAndRestoresActiveSession() {
        val expected = FocusSessionState(
            collectionId = "morning",
            activePlacementId = "morning-01",
            startedAtEpochMillis = 1_000L,
            lastActivityAtEpochMillis = 2_000L,
            totalIncrements = 7
        )

        repository.saveActive(expected)

        assertEquals(expected, repository.loadActive())
    }

    @Test
    fun clearingSessionRemovesOnlySessionStore() {
        preferences.edit().putInt("progress_morning-01", 4).commit()
        repository.saveActive(
            FocusSessionState("morning", "morning-01", 1_000L, 1_000L)
        )

        repository.clearActive()

        assertNull(repository.loadActive())
        assertEquals(4, preferences.getInt("progress_morning-01", -1))
    }

    @Test
    fun finishingSessionAddsHistoryAndClearsActiveState() {
        repository.saveActive(
            FocusSessionState(
                collectionId = "evening",
                activePlacementId = "evening-02",
                startedAtEpochMillis = 1_000L,
                lastActivityAtEpochMillis = 2_000L,
                totalIncrements = 9
            )
        )

        val summary = repository.finishActive(3_000L)

        assertEquals("evening", summary?.collectionId)
        assertEquals(2_000L, summary?.durationMillis)
        assertEquals(9, summary?.totalIncrements)
        assertNull(repository.loadActive())
        assertEquals(listOf(summary), repository.history())
    }

    @Test
    fun invalidStoredSessionFailsClosedWithoutClearingItsKeys() {
        preferences.edit()
            .putBoolean("focus_active", true)
            .putString("focus_collection", "morning")
            .putString("focus_placement", "morning-01")
            .putLong("focus_started_at", 2_000L)
            .putLong("focus_last_activity_at", 1_000L)
            .putInt("focus_total_increments", 0)
            .commit()

        org.junit.Assert.assertThrows(IllegalStateException::class.java) {
            repository.loadActive()
        }
        assertEquals("morning", preferences.getString("focus_collection", null))
        assertEquals(true, preferences.getBoolean("focus_active", false))
    }

    @Test
    fun malformedHistoryDoesNotGetReplacedWhenFinishingSession() {
        val raw = """[{"collection":"broken"}"""
        preferences.edit().putString("focus_session_history_v1", raw).commit()
        repository.saveActive(
            FocusSessionState("morning", "morning-01", 1_000L, 1_000L, 2)
        )

        org.junit.Assert.assertThrows(IllegalStateException::class.java) {
            repository.finishActive(2_000L)
        }
        assertEquals(raw, preferences.getString("focus_session_history_v1", null))
        assertEquals("morning", repository.loadActive()?.collectionId)
    }
}
