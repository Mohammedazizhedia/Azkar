package ai.bfb.azkar.domain.prayer

import ai.bfb.azkar.domain.widget.PrayerName
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerAutomationPreferencesTest {
    @Test
    fun iqamaRemindersAreDisabledByDefaultPerPrayer() {
        val preferences = PrayerAutomationPreferences()
        listOf(PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA)
            .forEach { prayer ->
                assertEquals(IqamaReminderMode.DISABLED, preferences.iqamaSettingFor(prayer).mode)
            }
        assertFalse(preferences.hasIqamaReminder())
    }

    @Test
    fun iqamaDelayIsCalculatedIndependentlyFromEachPrayerTime() {
        val preferences = PrayerAutomationPreferences(
            iqamaSettings = mapOf(
                PrayerName.FAJR to IqamaReminderSetting(IqamaReminderMode.AFTER_ADHAN, 20),
                PrayerName.ISHA to IqamaReminderSetting(IqamaReminderMode.AFTER_ADHAN, 35)
            )
        )
        val fajr = ZonedDateTime.of(LocalDate.of(2026, 12, 8), LocalTime.of(5, 10), ZoneId.of("Africa/Cairo"))
        val isha = ZonedDateTime.of(LocalDate.of(2026, 12, 8), LocalTime.of(18, 20), ZoneId.of("Africa/Cairo"))
        assertEquals(LocalTime.of(5, 30), preferences.iqamaSettingFor(PrayerName.FAJR).reminderAt(fajr)?.toLocalTime())
        assertEquals(LocalTime.of(18, 55), preferences.iqamaSettingFor(PrayerName.ISHA).reminderAt(isha)?.toLocalTime())
    }

    @Test
    fun fixedIqamaTimeUsesLocalZoneAndMustFollowItsPrayer() {
        val setting = IqamaReminderSetting(IqamaReminderMode.FIXED_TIME, fixedTime = "19:45")
        val prayerAt = ZonedDateTime.of(LocalDate.of(2026, 12, 8), LocalTime.of(18, 10), ZoneId.of("Africa/Cairo"))
        val reminderAt = setting.reminderAt(prayerAt)
        assertEquals(LocalTime.of(19, 45), reminderAt?.toLocalTime())
        assertEquals(ZoneId.of("Africa/Cairo"), reminderAt?.zone)
        assertEquals(null, setting.reminderAt(prayerAt.withHour(20)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun fixedIqamaTimeMustBeValid() {
        IqamaReminderSetting(IqamaReminderMode.FIXED_TIME, fixedTime = "25:90")
    }

    @Test
    fun FridayModeIsOffByDefaultAndHasSafeConfigurableWindow() {
        val preferences = PrayerAutomationPreferences()
        assertFalse(preferences.fridayModeEnabled)
        assertEquals(20, preferences.fridayQuietMinutesBefore)
        assertEquals(90, preferences.fridaySilentDurationMinutes)
    }

    @Test(expected = IllegalArgumentException::class)
    fun FridayQuietDurationCannotBeTooShort() {
        PrayerAutomationPreferences(fridaySilentDurationMinutes = 10)
    }

    @Test
    fun adhanIsDisabledByDefaultAndAllPrayerSlotsAreAvailable() {
        val preferences = PrayerAutomationPreferences()
        assertFalse(preferences.adhanEnabled)
        assertEquals(85, preferences.adhanVolumePercent)
        assertEquals(
            setOf(PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA),
            preferences.adhanPrayers
        )
        assertTrue(preferences.adhanAudioUris.isEmpty())
    }

    @Test
    fun localAudioAndPrayerSelectionRemainIndependent() {
        val preferences = PrayerAutomationPreferences(
            adhanEnabled = true,
            adhanPrayers = setOf(PrayerName.FAJR, PrayerName.ISHA),
            adhanAudioUris = mapOf(PrayerName.FAJR to "content://local/fajr", PrayerName.ISHA to "content://local/isha"),
            adhanVolumePercent = 65
        )
        assertTrue(preferences.adhanEnabled)
        assertEquals(setOf(PrayerName.FAJR, PrayerName.ISHA), preferences.adhanPrayers)
        assertEquals("content://local/fajr", preferences.adhanAudioUris[PrayerName.FAJR])
        assertEquals(65, preferences.adhanVolumePercent)
    }

    @Test(expected = IllegalArgumentException::class)
    fun adhanVolumeCannotExceedTheSupportedRange() {
        PrayerAutomationPreferences(adhanVolumePercent = 101)
    }

    @Test(expected = IllegalArgumentException::class)
    fun blankAudioUriIsRejected() {
        PrayerAutomationPreferences(adhanAudioUris = mapOf(PrayerName.FAJR to " "))
    }

    @Test
    fun afterAdhanIqamaReminderCrossesLocalMidnight() {
        val setting = IqamaReminderSetting(IqamaReminderMode.AFTER_ADHAN, delayMinutes = 20)
        val prayerAt = ZonedDateTime.of(
            LocalDate.of(2026, 12, 8),
            LocalTime.of(23, 50),
            ZoneId.of("Africa/Cairo")
        )

        val reminderAt = setting.reminderAt(prayerAt)

        assertEquals(LocalDate.of(2026, 12, 9), reminderAt?.toLocalDate())
        assertEquals(LocalTime.of(0, 10), reminderAt?.toLocalTime())
        assertEquals(ZoneId.of("Africa/Cairo"), reminderAt?.zone)
    }

    @Test
    fun afterAdhanIqamaReminderUsesElapsedTimeAcrossSpringDstGap() {
        val setting = IqamaReminderSetting(IqamaReminderMode.AFTER_ADHAN, delayMinutes = 30)
        val zone = ZoneId.of("Europe/Berlin")
        val prayerAt = ZonedDateTime.of(
            LocalDate.of(2026, 3, 29),
            LocalTime.of(1, 50),
            zone
        )

        val reminderAt = setting.reminderAt(prayerAt)

        assertEquals(LocalTime.of(3, 20), reminderAt?.toLocalTime())
        assertEquals(zone, reminderAt?.zone)
    }

    @Test
    fun afterAdhanIqamaReminderUsesElapsedTimeAcrossAutumnDstOverlap() {
        val zone = ZoneId.of("Europe/Berlin")
        val summerOffset = java.time.ZoneOffset.ofHours(2)
        val prayerAt = ZonedDateTime.ofLocal(
            LocalDate.of(2026, 10, 25).atTime(2, 50),
            zone,
            summerOffset
        )
        val setting = IqamaReminderSetting(IqamaReminderMode.AFTER_ADHAN, delayMinutes = 20)

        val reminderAt = setting.reminderAt(prayerAt)

        assertEquals(LocalTime.of(2, 10), reminderAt?.toLocalTime())
        assertEquals(java.time.ZoneOffset.ofHours(1), reminderAt?.offset)
        assertEquals(zone, reminderAt?.zone)
    }

    @Test
    fun deferredPrayerFollowUpIsReplayedOnlyWithinSixHours() {
        val now = 100_000_000L
        assertTrue(shouldReplayDeferredPrayerFollowUp(now - 60_000L, now))
        assertTrue(shouldReplayDeferredPrayerFollowUp(now - 6L * 60L * 60L * 1000L, now))
        assertFalse(shouldReplayDeferredPrayerFollowUp(now - 6L * 60L * 60L * 1000L - 1L, now))
        assertFalse(shouldReplayDeferredPrayerFollowUp(now + 1L, now))
        assertFalse(shouldReplayDeferredPrayerFollowUp(0L, now))
    }

    @Test
    fun followUpIsSuppressedAfterPrayerHasBeenRecorded() {
        assertTrue(shouldShowPrayerFollowUpForOutcome(ai.bfb.azkar.domain.prayer.PrayerOutcome.NOT_RECORDED))
        assertTrue(shouldShowPrayerFollowUpForOutcome(ai.bfb.azkar.domain.prayer.PrayerOutcome.NOT_YET))
        assertFalse(shouldShowPrayerFollowUpForOutcome(ai.bfb.azkar.domain.prayer.PrayerOutcome.IN_JAMAAH))
        assertFalse(shouldShowPrayerFollowUpForOutcome(ai.bfb.azkar.domain.prayer.PrayerOutcome.ON_TIME))
        assertFalse(shouldShowPrayerFollowUpForOutcome(ai.bfb.azkar.domain.prayer.PrayerOutcome.MISSED))
    }


}
