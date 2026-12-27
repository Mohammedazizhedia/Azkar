package ai.bfb.azkar.data.settings

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.dailyplan.OperationalDayMode
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OperationalDaySettingsRepositoryTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()

    @Test fun migratesLegacyChoiceOnceAndRetiresLegacyKey() {
        val shared = context.getSharedPreferences(OperationalDaySettingsRepository.PREFERENCES_NAME, Context.MODE_PRIVATE)
        val legacy = context.getSharedPreferences("azkar_daily_plan_operational_day_v1", Context.MODE_PRIVATE)
        val previousShared = shared.getString("mode", null)
        val previousLegacy = legacy.getString("preferences", null)
        try {
            shared.edit().clear().commit()
            legacy.edit().putString("preferences", JSONObject().put("schemaVersion", 1).put("mode", "FAJR_TO_FAJR").toString()).commit()
            val store = OperationalDaySettingsRepository(context)
            assertEquals(OperationalDayMode.FAJR_TO_FAJR, store.loadMode())
            assertEquals("FAJR_TO_FAJR", shared.getString("mode", null))
            assertNull(legacy.getString("preferences", null))
            assertEquals(OperationalDayMode.FAJR_TO_FAJR, store.loadMode())
        } finally {
            val newEditor = shared.edit(); if (previousShared == null) newEditor.remove("mode") else newEditor.putString("mode", previousShared); newEditor.commit()
            val oldEditor = legacy.edit(); if (previousLegacy == null) oldEditor.remove("preferences") else oldEditor.putString("preferences", previousLegacy); oldEditor.commit()
        }
    }

    @Test fun existingSharedChoiceWinsOverStaleLegacyValue() {
        val shared = context.getSharedPreferences(OperationalDaySettingsRepository.PREFERENCES_NAME, Context.MODE_PRIVATE)
        val legacy = context.getSharedPreferences("azkar_daily_plan_operational_day_v1", Context.MODE_PRIVATE)
        val previousShared = shared.getString("mode", null)
        val previousLegacy = legacy.getString("preferences", null)
        try {
            shared.edit().putString("mode", "MAGHRIB_TO_MAGHRIB").commit()
            legacy.edit().putString("preferences", JSONObject().put("schemaVersion", 1).put("mode", "FAJR_TO_FAJR").toString()).commit()
            assertEquals(OperationalDayMode.MAGHRIB_TO_MAGHRIB, OperationalDaySettingsRepository(context).loadMode())
            assertNull(legacy.getString("preferences", null))
        } finally {
            val newEditor = shared.edit(); if (previousShared == null) newEditor.remove("mode") else newEditor.putString("mode", previousShared); newEditor.commit()
            val oldEditor = legacy.edit(); if (previousLegacy == null) oldEditor.remove("preferences") else oldEditor.putString("preferences", previousLegacy); oldEditor.commit()
        }
    }
    @Test fun corruptLegacyValueIsPreservedAndNeverSilentlyReplaced() {
        val shared = context.getSharedPreferences(OperationalDaySettingsRepository.PREFERENCES_NAME, Context.MODE_PRIVATE)
        val legacy = context.getSharedPreferences("azkar_daily_plan_operational_day_v1", Context.MODE_PRIVATE)
        val previousShared = shared.getString("mode", null)
        val previousLegacy = legacy.getString("preferences", null)
        val corrupt = "{not-valid-json"
        try {
            shared.edit().remove("mode").commit()
            legacy.edit().putString("preferences", corrupt).commit()
            assertEquals(false, runCatching { OperationalDaySettingsRepository(context).loadMode() }.isSuccess)
            assertEquals(corrupt, legacy.getString("preferences", null))
            assertEquals(null, shared.getString("mode", null))
        } finally {
            val newEditor = shared.edit(); if (previousShared == null) newEditor.remove("mode") else newEditor.putString("mode", previousShared); newEditor.commit()
            val oldEditor = legacy.edit(); if (previousLegacy == null) oldEditor.remove("preferences") else oldEditor.putString("preferences", previousLegacy); oldEditor.commit()
        }
    }
}