package ai.bfb.azkar.data.prayer

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import ai.bfb.azkar.domain.prayer.FardPrayer
import ai.bfb.azkar.domain.prayer.PrayerRoutineCategory
import ai.bfb.azkar.domain.prayer.PrayerRoutinePreferences
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

class SharedPreferencesPrayerRoutinePreferencesRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val preferences = context.getSharedPreferences("prayer_routine_preferences_test", Context.MODE_PRIVATE)
    private lateinit var repository: SharedPreferencesPrayerRoutinePreferencesRepository

    @Before
    fun setUp() {
        preferences.edit().clear().commit()
        repository = SharedPreferencesPrayerRoutinePreferencesRepository(context, preferences)
    }

    @After
    fun tearDown() {
        preferences.edit().clear().commit()
    }

    @Test
    fun missingPreferencesReturnAllApprovedDefaultsEnabledAndVisible() {
        val value = repository.load()
        assertEquals(PrayerRoutineCategory.entries.toSet(), value.visibleCategories)
        assertEquals(PrayerRoutineCategory.entries.toSet(), value.enabledCategories)
        assertEquals(FardPrayer.entries.toSet(), value.visiblePrayers)
        assertEquals(FardPrayer.entries.toSet(), value.enabledPrayers)
    }

    @Test
    fun visibilityAndEnablementRoundTripIndependently() {
        val expected = PrayerRoutinePreferences(
            visibleCategories = PrayerRoutineCategory.entries.toSet() - PrayerRoutineCategory.QIYAM,
            enabledCategories = PrayerRoutineCategory.entries.toSet() - PrayerRoutineCategory.SHAF_WITR,
            visiblePrayers = FardPrayer.entries.toSet() - FardPrayer.ASR,
            enabledPrayers = FardPrayer.entries.toSet() - FardPrayer.MAGHRIB
        )
        repository.save(expected)
        assertEquals(expected, repository.load())
    }

    @Test
    fun corruptPreferencesFailClosedAndAreNotOverwritten() {
        val corrupt = """{"schemaVersion":99}"""
        preferences.edit().putString("routine_preferences", corrupt).commit()
        assertThrows(IllegalStateException::class.java) { repository.load() }
        assertThrows(IllegalStateException::class.java) { repository.save(PrayerRoutinePreferences()) }
        assertEquals(corrupt, preferences.getString("routine_preferences", null))
    }
}
