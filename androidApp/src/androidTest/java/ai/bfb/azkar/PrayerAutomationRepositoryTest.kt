package ai.bfb.azkar

import ai.bfb.azkar.domain.prayer.IqamaReminderMode
import ai.bfb.azkar.domain.prayer.IqamaReminderSetting
import ai.bfb.azkar.domain.prayer.PrayerAutomationPreferences

import ai.bfb.azkar.domain.widget.PrayerName
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PrayerAutomationRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val preferences = context.getSharedPreferences("azkar_prayer_automation", Context.MODE_PRIVATE)
    private lateinit var repository: PrayerAutomationRepository

    private val prayers = listOf(
        PrayerName.FAJR,
        PrayerName.DHUHR,
        PrayerName.ASR,
        PrayerName.MAGHRIB,
        PrayerName.ISHA
    )

    @Before
    fun setUp() {
        preferences.edit().clear().commit()
        repository = PrayerAutomationRepository(context)
    }

    @After
    fun tearDown() {
        preferences.edit().clear().commit()
    }

    @Test
    fun legacyGlobalIqamaPreferenceMigratesToAllFivePrayers() {
        preferences.edit()
            .putBoolean("iqama_reminder", true)
            .putInt("iqama_delay_minutes", 25)
            .commit()

        val migrated = repository.load()

        prayers.forEach { prayer ->
            val setting = migrated.iqamaSettingFor(prayer)
            assertEquals(IqamaReminderMode.AFTER_ADHAN, setting.mode)
            assertEquals(25, setting.delayMinutes)
        }
    }

    @Test
    fun legacyDisabledIqamaPreferenceRemainsDisabledForAllPrayers() {
        preferences.edit()
            .putBoolean("iqama_reminder", false)
            .putInt("iqama_delay_minutes", 25)
            .commit()

        val migrated = repository.load()

        prayers.forEach { prayer ->
            assertEquals(IqamaReminderMode.DISABLED, migrated.iqamaSettingFor(prayer).mode)
        }
    }

    @Test
    fun existingPerPrayerSettingWinsDuringPartialMigration() {
        preferences.edit()
            .putBoolean("iqama_reminder", true)
            .putInt("iqama_delay_minutes", 20)
            .putString("iqama_mode_FAJR", IqamaReminderMode.FIXED_TIME.name)
            .putString("iqama_fixed_time_FAJR", "06:35")
            .putInt("iqama_delay_FAJR", 45)
            .commit()

        val migrated = repository.load()

        assertEquals(IqamaReminderMode.FIXED_TIME, migrated.iqamaSettingFor(PrayerName.FAJR).mode)
        assertEquals("06:35", migrated.iqamaSettingFor(PrayerName.FAJR).fixedTime)
        assertEquals(IqamaReminderMode.AFTER_ADHAN, migrated.iqamaSettingFor(PrayerName.DHUHR).mode)
        assertEquals(20, migrated.iqamaSettingFor(PrayerName.DHUHR).delayMinutes)
    }

    @Test
    fun independentIqamaModesAndValuesRoundTripForAllPrayers() {
        val expected = PrayerAutomationPreferences(
            iqamaSettings = mapOf(
                PrayerName.FAJR to IqamaReminderSetting(IqamaReminderMode.AFTER_ADHAN, 12),
                PrayerName.DHUHR to IqamaReminderSetting(IqamaReminderMode.DISABLED, 15),
                PrayerName.ASR to IqamaReminderSetting(IqamaReminderMode.FIXED_TIME, 15, "16:40"),
                PrayerName.MAGHRIB to IqamaReminderSetting(IqamaReminderMode.AFTER_ADHAN, 30),
                PrayerName.ISHA to IqamaReminderSetting(IqamaReminderMode.FIXED_TIME, 15, "20:15")
            )
        )

        repository.save(expected)

        val actual = repository.load()
        prayers.forEach { prayer ->
            assertEquals(expected.iqamaSettingFor(prayer), actual.iqamaSettingFor(prayer))
        }
    }

    @Test
    fun selectedAdhanAudioUrisAndPrayerSlotsRoundTripIndependently() {
        val expected = PrayerAutomationPreferences(
            adhanEnabled = true,
            adhanPrayers = setOf(PrayerName.FAJR, PrayerName.MAGHRIB),
            adhanAudioUris = mapOf(
                PrayerName.FAJR to "content://test.provider/audio/fajr",
                PrayerName.MAGHRIB to "content://test.provider/audio/maghrib"
            ),
            adhanVolumePercent = 63
        )

        repository.save(expected)

        val actual = repository.load()
        assertEquals(true, actual.adhanEnabled)
        assertEquals(setOf(PrayerName.FAJR, PrayerName.MAGHRIB), actual.adhanPrayers)
        assertEquals("content://test.provider/audio/fajr", actual.adhanAudioUris[PrayerName.FAJR])
        assertEquals("content://test.provider/audio/maghrib", actual.adhanAudioUris[PrayerName.MAGHRIB])
        assertEquals(null, actual.adhanAudioUris[PrayerName.ISHA])
        assertEquals(63, actual.adhanVolumePercent)
    }

}
