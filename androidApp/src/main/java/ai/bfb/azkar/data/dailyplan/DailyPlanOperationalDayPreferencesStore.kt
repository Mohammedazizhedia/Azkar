package ai.bfb.azkar.data.dailyplan

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.dailyplan.OperationalDayMode
import org.json.JSONObject

data class DailyPlanOperationalDayPreferences(
    val mode: OperationalDayMode = OperationalDayMode.MIDNIGHT_TO_MIDNIGHT
)

class DailyPlanOperationalDayPreferencesStore(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) {
    @Synchronized
    fun load(): DailyPlanOperationalDayPreferences {
        val raw = preferences.getString(KEY, null) ?: return DailyPlanOperationalDayPreferences()
        return try {
            val json = JSONObject(raw)
            require(json.getInt("schemaVersion") == SCHEMA_VERSION) {
                "Unsupported operational-day preference schema"
            }
            DailyPlanOperationalDayPreferences(
                mode = OperationalDayMode.valueOf(json.getString("mode"))
            )
        } catch (failure: Exception) {
            throw IllegalStateException(
                "تعذر قراءة إعداد حد اليوم التشغيلي؛ احتفظنا بالقيمة الأصلية ولم نستبدلها.",
                failure
            )
        }
    }

    @Synchronized
    fun save(value: DailyPlanOperationalDayPreferences) {
        if (preferences.getString(KEY, null) != null) load()
        val encoded = JSONObject()
            .put("schemaVersion", SCHEMA_VERSION)
            .put("mode", value.mode.name)
            .toString()
        check(preferences.edit().putString(KEY, encoded).commit()) {
            "تعذر حفظ إعداد حد اليوم التشغيلي."
        }
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_daily_plan_operational_day_v1"
        private const val KEY = "preferences"
        private const val SCHEMA_VERSION = 1
    }
}
