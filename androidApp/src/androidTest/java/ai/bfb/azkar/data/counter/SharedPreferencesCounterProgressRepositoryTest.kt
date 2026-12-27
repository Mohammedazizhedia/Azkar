package ai.bfb.azkar.data.counter

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesCounterProgressRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val preferences = context.getSharedPreferences(
        SharedPreferencesCounterProgressRepository.PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )
    private lateinit var repository: SharedPreferencesCounterProgressRepository

    @Before
    fun setUp() {
        preferences.edit().clear().commit()
        repository = SharedPreferencesCounterProgressRepository(context, preferences)
    }

    @After
    fun tearDown() {
        preferences.edit().clear().commit()
    }

    @Test
    fun readsExistingLegacyProgressKeys() {
        preferences.edit()
            .putInt("progress_morning-01", 2)
            .putInt("progress_evening-01", 7)
            .commit()

        assertEquals(2, repository.load("morning-01"))
        assertEquals(mapOf("morning-01" to 2, "evening-01" to 7), repository.loadAll(listOf("morning-01", "evening-01")))
    }

    @Test
    fun savesProgressWithoutChangingOtherUserPreferences() {
        preferences.edit()
            .putInt("target_morning-01", 5)
            .putBoolean("custom_morning-01", true)
            .putInt("category_target_morning", 10)
            .commit()

        repository.save("morning-01", 3)

        assertEquals(3, repository.load("morning-01"))
        assertEquals(5, preferences.getInt("target_morning-01", -1))
        assertEquals(true, preferences.getBoolean("custom_morning-01", false))
        assertEquals(10, preferences.getInt("category_target_morning", -1))
    }

    @Test
    fun lifetimeTotalsAreSharedByCanonicalIdentityAndIgnoreDuplicateEvents() {
        assertEquals(1, repository.applyLifetimeDelta("canonical-dhikr", "event-1", 1))
        assertEquals(2, repository.applyLifetimeDelta("canonical-dhikr", "event-2", 1))
        assertEquals(2, repository.applyLifetimeDelta("canonical-dhikr", "event-2", 1))
        assertEquals(1, repository.applyLifetimeDelta("canonical-dhikr", "undo-event", -1))
        assertEquals(1, repository.loadLifetimeTotal("canonical-dhikr"))
    }

    @Test
    fun resettingPlacementProgressDoesNotResetLifetimeTotal() {
        repository.save("morning-placement", 3)
        repository.ensureLifetimeTotalAtLeast("canonical-dhikr", 3)
        repository.save("morning-placement", 0)
        assertEquals(0, repository.load("morning-placement"))
        assertEquals(3, repository.loadLifetimeTotal("canonical-dhikr"))
    }

    @Test
    fun duplicateIdsAreCollapsedAndNegativeStoredValuesAreNormalized() {
        preferences.edit().putInt("progress_morning-01", -4).commit()

        assertEquals(0, repository.load("morning-01"))
        assertEquals(mapOf("morning-01" to 0), repository.loadAll(listOf("morning-01", "morning-01")))
    }

    @Test
    fun appWideLifetimeTotalSumsCanonicalDhikrOnly() {
        repeat(4) { repository.applyLifetimeDelta("canonical-one", "one-$it", 1) }
        repeat(7) { repository.applyLifetimeDelta("canonical-two", "two-$it", 1) }
        preferences.edit().putInt("progress_unrelated-placement", 99).putInt("target_unrelated", 50).commit()

        assertEquals(11L, repository.loadAllLifetimeTotal())
    }
}
