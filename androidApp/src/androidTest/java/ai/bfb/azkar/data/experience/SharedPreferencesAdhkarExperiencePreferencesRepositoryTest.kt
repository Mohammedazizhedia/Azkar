package ai.bfb.azkar.data.experience

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.experience.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesAdhkarExperiencePreferencesRepositoryTest {
    private lateinit var repository: SharedPreferencesAdhkarExperiencePreferencesRepository
    private lateinit var context: Context

    @Before fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(
            SharedPreferencesAdhkarExperiencePreferencesRepository.PREFERENCES_NAME,
            Context.MODE_PRIVATE
        ).edit().clear().commit()
        repository = SharedPreferencesAdhkarExperiencePreferencesRepository(context)
    }

    @Test fun bubbleCurtainAndRestorationPreferencesRoundTrip() {
        val bubble = DhikrBubblePreferences(
            enabled = true,
            showInApp = true,
            showOutsideApp = true,
            requestLockScreenVisibility = true,
            opacityPercent = 37,
            sizeDp = 92,
            palette = BubblePalette.LAVENDER,
            motion = BubbleMotion.WIND_FLOAT,
            motionEnabled = false,
            soundEnabled = true,
            durationMinutes = 17,
            morningTriggerEnabled = true,
            prayerTriggerEnabled = true,
            morningTimeMinuteOfDay = 375,
            eveningTimeMinuteOfDay = 1015,
            quietHoursEnabled = true,
            quietStartMinuteOfDay = 1380,
            quietEndMinuteOfDay = 390,
            chainEnabled = true,
            chainIntervalSeconds = 75,
            bubblesPerChain = 7,
            maxConcurrentBubbles = 4,
            chainCount = 0,
            chainBubbleSizeDp = 68,
            chainRiseDurationSeconds = 21,
            longTextDisplayEnabled = false
        )
        val curtain = AdhkarCurtainPreferences(
            enabled = true,
            openFromRightEdge = true,
            openFromLeftEdge = true,
            showHamburgerTrigger = false,
            presentation = DrawerPresentation.GRID_CARDS,
            showIcons = true,
            showLabels = false,
            iconSizeDp = 24,
            widthPercent = 84,
            reduceMotion = true
        )
        val restoration = HiddenAdhkarRestorationPreferences(true, false)

        repository.saveBubble(bubble)
        repository.saveCurtain(curtain)
        repository.saveRestoration(restoration)

        assertEquals(bubble, repository.loadBubble())
        assertEquals(curtain, repository.loadCurtain())
        assertEquals(restoration, repository.loadRestoration())
    }

    @Test fun defaultsAreSafeAndFeatureIsOptIn() {
        assertFalse(repository.loadBubble().enabled)
        assertTrue(repository.loadBubble().showOutsideApp)
        assertTrue(repository.loadBubble().requestLockScreenVisibility)
        assertTrue(repository.loadBubble().longTextDisplayEnabled)
        assertTrue(repository.loadCurtain().enabled)
        assertFalse(repository.loadCurtain().showHamburgerTrigger)
        assertEquals(HiddenAdhkarRestorationPreferences(), repository.loadRestoration())
    }

    @Test fun legacyBubblePreferencesDefaultLongTextDisplayToEnabled() {
        val prefs = context.getSharedPreferences(
            SharedPreferencesAdhkarExperiencePreferencesRepository.PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )
        // Simulate a version written before longTextDisplayEnabled existed.
        prefs.edit().putString("bubble_v1", """{"enabled":true,"sizeDp":72}""").commit()

        val loaded = repository.loadBubble()

        assertTrue(loaded.enabled)
        assertTrue(loaded.longTextDisplayEnabled)
    }

    @Test fun malformedPreferencesAreNotSilentlyOverwritten() {
        val prefs = context.getSharedPreferences(
            SharedPreferencesAdhkarExperiencePreferencesRepository.PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )
        val malformed = "{not-json"
        prefs.edit().putString("bubble_v1", malformed).commit()

        org.junit.Assert.assertThrows(IllegalStateException::class.java) {
            repository.loadBubble()
        }
        assertEquals(malformed, prefs.getString("bubble_v1", null))
    }
}
