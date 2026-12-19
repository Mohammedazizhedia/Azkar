package ai.bfb.azkar.data.dailyplan

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.dailyplan.OperationalDayMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DailyPlanOperationalDayPreferencesStoreTest {
    @Test fun savesAndReloadsSelectedBoundaryMode() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences(
            DailyPlanOperationalDayPreferencesStore.PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )
        val old = prefs.getString("preferences", null)
        try {
            val store = DailyPlanOperationalDayPreferencesStore(context)
            store.save(DailyPlanOperationalDayPreferences(OperationalDayMode.FAJR_TO_FAJR))
            assertEquals(OperationalDayMode.FAJR_TO_FAJR, store.load().mode)
            store.save(DailyPlanOperationalDayPreferences(OperationalDayMode.MAGHRIB_TO_MAGHRIB))
            assertEquals(OperationalDayMode.MAGHRIB_TO_MAGHRIB, DailyPlanOperationalDayPreferencesStore(context).load().mode)
        } finally {
            val editor = prefs.edit()
            if (old == null) editor.remove("preferences") else editor.putString("preferences", old)
            editor.commit()
        }
    }

    @Test fun corruptOrUnknownSchemaIsNotSilentlyReplaced() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences(
            DailyPlanOperationalDayPreferencesStore.PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )
        val old = prefs.getString("preferences", null)
        val corrupt = """{"schemaVersion":77,"mode":"MIDNIGHT_TO_MIDNIGHT"}"""
        try {
            prefs.edit().putString("preferences", corrupt).commit()
            assertFalse(runCatching { DailyPlanOperationalDayPreferencesStore(context).load() }.isSuccess)
            assertFalse(runCatching {
                DailyPlanOperationalDayPreferencesStore(context).save(
                    DailyPlanOperationalDayPreferences(OperationalDayMode.FAJR_TO_FAJR)
                )
            }.isSuccess)
            assertEquals(corrupt, prefs.getString("preferences", null))
        } finally {
            val editor = prefs.edit()
            if (old == null) editor.remove("preferences") else editor.putString("preferences", old)
            editor.commit()
        }
    }
}
