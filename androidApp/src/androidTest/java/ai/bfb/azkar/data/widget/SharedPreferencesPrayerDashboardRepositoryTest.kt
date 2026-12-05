package ai.bfb.azkar.data.widget

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.widget.AsrJuristicMethod
import ai.bfb.azkar.domain.widget.PrayerCalculationMethod
import ai.bfb.azkar.domain.widget.PrayerDashboardPreferences
import ai.bfb.azkar.domain.widget.PrayerMinuteAdjustments
import ai.bfb.azkar.domain.widget.HighLatitudeRule
import ai.bfb.azkar.domain.widget.PrayerTimeSource
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesPrayerDashboardRepositoryTest {
    private lateinit var context: Context
    private lateinit var repository: SharedPreferencesPrayerDashboardRepository

    @Before fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(
            SharedPreferencesPrayerDashboardRepository.PREFERENCES_NAME, Context.MODE_PRIVATE
        ).edit().clear().commit()
        repository = SharedPreferencesPrayerDashboardRepository(context)
    }

    @Test fun manualScheduleRoundTripsWithoutLocationPermission() {
        val expected = PrayerDashboardPreferences(
            locationLabel = "Zagazig, Egypt",
            timeZoneId = "Africa/Cairo",
            source = PrayerTimeSource.MANUAL,
            calculationMethod = PrayerCalculationMethod.MANUAL,
            asrMethod = AsrJuristicMethod.HANAFI,
            highLatitudeRule = HighLatitudeRule.ONE_SEVENTH,
            manualFajr = "04:50",
            manualSunrise = "06:15",
            manualDhuhr = "11:50",
            manualAsr = "15:10",
            manualMaghrib = "17:25",
            manualIsha = "18:45"
        )
        repository.save(expected)
        assertEquals(expected, repository.load())
    }

    @Test fun calculatedScheduleRoundTripsCoordinatesAndMethod() {
        val expected = PrayerDashboardPreferences(
            locationLabel = "Cairo",
            timeZoneId = "Africa/Cairo",
            source = PrayerTimeSource.CALCULATED,
            calculationMethod = PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY,
            asrMethod = AsrJuristicMethod.STANDARD,
            highLatitudeRule = HighLatitudeRule.MIDDLE_OF_NIGHT,
            latitude = 30.0444,
            longitude = 31.2357,
            minuteAdjustments = PrayerMinuteAdjustments(fajr = 3, dhuhr = -2, asr = 1, maghrib = 4, isha = -1)
        )
        repository.save(expected)
        assertEquals(expected, repository.load())
    }

    @Test fun unreadableSettingsAreNotSilentlyClearedOrReplaced() {
        val raw = """{"locationLabel":"Saved","source":"INVALID"}"""
        val prefs = context.getSharedPreferences(
            SharedPreferencesPrayerDashboardRepository.PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )
        prefs.edit().putString("prayer_dashboard_settings_v1", raw).commit()

        org.junit.Assert.assertThrows(IllegalStateException::class.java) {
            repository.load()
        }
        assertEquals(raw, prefs.getString("prayer_dashboard_settings_v1", null))
    }

    @Test fun clearRemovesOnlyPrayerDashboardSettings() {
        repository.save(
            PrayerDashboardPreferences(
                locationLabel = "Manual",
                timeZoneId = "Africa/Cairo",
                manualFajr = "04:50",
                manualSunrise = "06:15",
                manualDhuhr = "11:50",
                manualAsr = "15:10",
                manualMaghrib = "17:25",
                manualIsha = "18:45"
            )
        )
        repository.clear()
        assertEquals(null, repository.load())
    }
}
