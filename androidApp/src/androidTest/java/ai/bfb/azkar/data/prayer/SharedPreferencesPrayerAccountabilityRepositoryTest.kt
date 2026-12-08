package ai.bfb.azkar.data.prayer

import ai.bfb.azkar.domain.prayer.*
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesPrayerAccountabilityRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val preferences = context.getSharedPreferences("azkar_prayer_accountability_v1", Context.MODE_PRIVATE)
    private lateinit var repository: SharedPreferencesPrayerAccountabilityRepository
    private val date = LocalDate.of(2026, 12, 6)

    @Before fun setUp() {
        preferences.edit().clear().commit()
        repository = SharedPreferencesPrayerAccountabilityRepository(context, preferences)
    }

    @After fun tearDown() {
        preferences.edit().clear().commit()
    }

    @Test fun dailySnapshotRoundTripsAndKeepsOtherPreferenceKeys() {
        preferences.edit().putString("unrelated_feature_key", "keep-me").commit()
        val empty = PrayerAccountabilityDay.empty(date)
        val missed = PrayerAccountabilityEngine.setOutcome(
            empty.record(FardPrayer.ASR),
            PrayerOutcome.MISSED,
            MissedPrayerReason.WORK_OR_TRAVEL
        )
        val day = empty.replace(missed).replace(
            empty.record(FardPrayer.FAJR).copy(
                outcome = PrayerOutcome.IN_JAMAAH,
                firstJamaahCompleted = true,
                adhanResponseCompleted = true,
                duaAfterAdhanCompleted = true,
                postPrayerAdhkarCompleted = true
            )
        ).copy(
            night = NightPrayerRecord(date, shafAndWitrRakaat = 3, qiyamRakaat = 8)
        )

        repository.saveDay(day)

        assertEquals(day, repository.loadDay(date))
        assertEquals("keep-me", preferences.getString("unrelated_feature_key", null))
    }

    @Test fun datesRemainIsolatedAndRangeQueryReturnsOnlySavedDays() {
        val nextDay = date.plusDays(1)
        repository.saveDay(PrayerAccountabilityDay.empty(date))
        repository.saveDay(PrayerAccountabilityDay.empty(nextDay))

        assertEquals(listOf(date, nextDay), repository.loadRecordedDays(date, nextDay).map { it.date })
        assertEquals(PrayerAccountabilityDay.empty(date), repository.loadDay(date))
    }

    @Test fun followUpConfigurationRoundTripsPerPrayerOverrides() {
        val expected = PostPrayerFollowUpConfig(
            enabled = true,
            defaultDelayMinutes = 30,
            perPrayerDelayMinutes = mapOf(FardPrayer.FAJR to 45, FardPrayer.MAGHRIB to 60),
            disabledPrayers = setOf(FardPrayer.ASR)
        )

        repository.saveFollowUpConfig(expected)

        assertEquals(expected, repository.loadFollowUpConfig())
    }

    @Test fun malformedDailySnapshotIsNotSilentlyReset() {
        val key = "day_$date"
        val malformed = "{not-json"
        preferences.edit().putString(key, malformed).commit()

        assertThrows(IllegalStateException::class.java) { repository.loadDay(date) }
        assertThrows(IllegalStateException::class.java) { repository.saveDay(PrayerAccountabilityDay.empty(date)) }
        assertEquals(malformed, preferences.getString(key, null))
    }

    @Test fun malformedFollowUpConfigurationIsNotOverwritten() {
        val malformed = "{not-json"
        preferences.edit().putString("post_prayer_follow_up", malformed).commit()

        assertThrows(IllegalStateException::class.java) { repository.loadFollowUpConfig() }
        assertThrows(IllegalStateException::class.java) { repository.saveFollowUpConfig(PostPrayerFollowUpConfig(enabled = true)) }
        assertEquals(malformed, preferences.getString("post_prayer_follow_up", null))
    }
}
