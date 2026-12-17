package ai.bfb.azkar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.data.dailyplan.DailyPlanPrayerProgressStore
import ai.bfb.azkar.domain.dailyplan.DailyPlanEngine
import ai.bfb.azkar.domain.prayer.FardPrayer
import ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay
import ai.bfb.azkar.domain.prayer.PrayerOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanPrayerProgressStoreTest {
    @Test fun typedPrayerProgressRoundTripsAndIsolatedByDate() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.of(2099, 8, 14)
        val prefs = context.getSharedPreferences("test_v2_prayer_progress", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("test_v2_prayer_progress_closures", Context.MODE_PRIVATE)
        val old = prefs.getString("day_$date", null)
        val oldNext = prefs.getString("day_${date.plusDays(1)}", null)
        try {
            val closureStore = DailyPlanClosureStore(context, closurePrefs)
            val store = DailyPlanPrayerProgressStore(context, prefs, closureStore)
            val initial = PrayerAccountabilityDay.empty(date)
            val fajr = initial.record(FardPrayer.FAJR).copy(
                outcome = PrayerOutcome.IN_JAMAAH,
                rawatibBeforeCompleted = 2,
                adhanResponseCompleted = true,
                duaAfterAdhanCompleted = true,
                firstJamaahCompleted = true,
                postPrayerAdhkarCompleted = true
            )
            val expected = initial.replace(fajr).copy(
                night = initial.night.copy(shafAndWitrRakaat = 3, qiyamRakaat = 8)
            )
            assertEquals(expected, store.save(expected))
            assertEquals(expected, DailyPlanPrayerProgressStore(context, prefs, closureStore).load(date))
            assertEquals(PrayerAccountabilityDay.empty(date.plusDays(1)), store.load(date.plusDays(1)))
        } finally {
            restore(prefs, "day_$date", old)
            restore(prefs, "day_${date.plusDays(1)}", oldNext)
            closurePrefs.edit().clear().commit()
        }
    }

    @Test fun closedDateRejectsLivePrayerMutationWithoutChangingStoredPayload() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.of(2099, 9, 15)
        val prefs = context.getSharedPreferences("test_v2_prayer_progress_closed", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("test_v2_prayer_progress_closed_closures", Context.MODE_PRIVATE)
        val old = prefs.getString("day_$date", null)
        try {
            val closureStore = DailyPlanClosureStore(context, closurePrefs)
            val store = DailyPlanPrayerProgressStore(context, prefs, closureStore)
            val day = PrayerAccountabilityDay.empty(date)
            store.save(day)
            val before = store.rawDate(date)
            closureStore.close(
                ai.bfb.azkar.data.dailyplan.DailyPlanClosureSnapshot(
                    date = date,
                    timezoneId = "Africa/Cairo",
                    closedAtEpochMillis = 4_000_000_000_000,
                    planJson = "[]",
                    axisScores = emptyList(),
                    overallScore = 0.0,
                    recordedItemCount = 0,
                    totalItemCount = 0
                )
            )
            var rejected = false
            try {
                store.update(date) { it.copy(night = it.night.copy(qiyamRakaat = 2)) }
            } catch (_: IllegalStateException) {
                rejected = true
            }
            assertTrue(rejected)
            assertEquals(before, store.rawDate(date))
        } finally {
            restore(prefs, "day_$date", old)
            closurePrefs.edit().clear().commit()
        }
    }

    private fun restore(prefs: android.content.SharedPreferences, key: String, value: String?) {
        if (value == null) prefs.edit().remove(key).commit() else prefs.edit().putString(key, value).commit()
    }
}
