package ai.bfb.azkar.data.calendar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IslamicCalendarPreferencesStoreTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val preferences = context.getSharedPreferences(
        "azkar_islamic_calendar_v1",
        Context.MODE_PRIVATE
    )
    private lateinit var store: IslamicCalendarPreferencesStore

    @Before
    fun setUp() {
        preferences.edit().clear().commit()
        store = IslamicCalendarPreferencesStore(context)
    }

    @After
    fun tearDown() {
        preferences.edit().clear().commit()
    }

    @Test
    fun offsetRoundTripsAcrossStoreInstances() {
        store.saveOffsetDays(-2)

        assertEquals(-2, IslamicCalendarPreferencesStore(context).loadOffsetDays())
        store.saveOffsetDays(2)
        assertEquals(2, store.loadOffsetDays())
    }

    @Test
    fun offsetsOutsideSupportedRangeAreRejectedWithoutChangingSavedValue() {
        store.saveOffsetDays(1)

        assertThrows(IllegalArgumentException::class.java) { store.saveOffsetDays(-3) }
        assertThrows(IllegalArgumentException::class.java) { store.saveOffsetDays(3) }
        assertEquals(1, store.loadOffsetDays())
    }

    @Test
    fun legacyFallbackIsPersistedOnceAndCanonicalValueTakesPrecedence() {
        assertEquals(-1, store.loadOffsetDays(legacyFallbackDays = -1))
        assertEquals(-1, preferences.getInt("hijri_offset_days", 0))

        store.saveOffsetDays(2)
        assertEquals(2, store.loadOffsetDays(legacyFallbackDays = -2))
    }

    @Test
    fun invalidPersistedOffsetIsStillRejectedWhenLegacyFallbackExists() {
        preferences.edit().putInt("hijri_offset_days", 4).commit()

        assertThrows(IllegalArgumentException::class.java) {
            store.loadOffsetDays(legacyFallbackDays = -1)
        }
        assertEquals(4, preferences.getInt("hijri_offset_days", 0))
    }

    @Test
    fun invalidLegacyFallbackIsRejectedAndNotPersisted() {
        assertThrows(IllegalArgumentException::class.java) {
            store.loadOffsetDays(legacyFallbackDays = 3)
        }
        assertEquals(false, preferences.contains("hijri_offset_days"))
    }

    @Test
    fun invalidPersistedOffsetIsReportedInsteadOfSilentlyClamped() {
        preferences.edit().putInt("hijri_offset_days", 4).commit()

        assertThrows(IllegalArgumentException::class.java) { store.loadOffsetDays() }
        assertEquals(4, preferences.getInt("hijri_offset_days", 0))
    }
}
