package ai.bfb.azkar.data.settings

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.dailyplan.OperationalDayMode
import org.json.JSONObject

/** The single app-wide source of truth for operational-day boundaries. */
class OperationalDaySettingsRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE),
    private val legacyPreferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(LEGACY_PREFERENCES_NAME, Context.MODE_PRIVATE)
) {
    @Synchronized
    fun loadMode(): OperationalDayMode {
        val current = preferences.getString(KEY_MODE, null)
        if (current != null) {
            val selected = parseMode(current, "إعداد بداية اليوم الجديد غير صالح.")
            // The new value is already authoritative; retire only the old setting key.
            check(legacyPreferences.edit().remove(LEGACY_KEY).commit()) {
                "تعذر إيقاف مفتاح إعداد بداية اليوم القديم."
            }
            return selected
        }

        // One-time, non-destructive migration. A previously saved new value always wins.
        val legacyRaw = legacyPreferences.getString(LEGACY_KEY, null)
        val migrated = legacyRaw?.let { raw ->
            try {
                val json = JSONObject(raw)
                require(json.getInt("schemaVersion") == LEGACY_SCHEMA_VERSION)
                OperationalDayMode.valueOf(json.getString("mode"))
            } catch (failure: Exception) {
                throw IllegalStateException("تعذر ترحيل إعداد بداية اليوم القديم؛ لم نحذف القيمة الأصلية.", failure)
            }
        } ?: OperationalDayMode.MIDNIGHT_TO_MIDNIGHT

        persistAndVerify(migrated)
        // Retire only the superseded preference key after the new value is safely stored.
        check(legacyPreferences.edit().remove(LEGACY_KEY).commit()) {
            "تم حفظ الإعداد الجديد لكن تعذر إيقاف مفتاح الإعداد القديم."
        }
        return migrated
    }

    @Synchronized
    fun saveMode(mode: OperationalDayMode) {
        persistAndVerify(mode)
        // Old setting is not a second live control; remove any leftover legacy key.
        check(legacyPreferences.edit().remove(LEGACY_KEY).commit()) {
            "تعذر إيقاف مفتاح إعداد بداية اليوم القديم."
        }
    }

    private fun persistAndVerify(mode: OperationalDayMode) {
        check(preferences.edit().putString(KEY_MODE, mode.name).commit()) {
            "تعذر حفظ إعداد بداية اليوم الموحد."
        }
        check(parseMode(preferences.getString(KEY_MODE, null), "تعذر التحقق من إعداد بداية اليوم.") == mode) {
            "إعداد بداية اليوم المحفوظ لا يطابق الاختيار."
        }
    }

    private fun parseMode(raw: String?, message: String): OperationalDayMode = try {
        OperationalDayMode.valueOf(requireNotNull(raw))
    } catch (failure: Exception) {
        throw IllegalStateException(message, failure)
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_operational_day_v2"
        private const val KEY_MODE = "mode"
        private const val LEGACY_PREFERENCES_NAME = "azkar_daily_plan_operational_day_v1"
        private const val LEGACY_KEY = "preferences"
        private const val LEGACY_SCHEMA_VERSION = 1
    }
}