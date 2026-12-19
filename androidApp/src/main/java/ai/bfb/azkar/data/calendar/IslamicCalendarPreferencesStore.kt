// CI runner and emulator recovery are centralized in .github/workflows/build-android.yml.
package ai.bfb.azkar.data.calendar

import android.content.Context

/** Stores the user's local moon-sighting adjustment; no network or account is required. */
class IslamicCalendarPreferencesStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )

    /**
     * Reads the canonical offset. When migrating from the legacy app preference,
     * the supplied fallback is persisted once; an existing canonical value always wins.
     */
    fun loadOffsetDays(legacyFallbackDays: Int = 0): Int = synchronized(LOCK) {
        require(legacyFallbackDays in -2..2) {
            "تصحيح التقويم الهجري يجب أن يكون بين -2 و+2 يوم."
        }
        val value = if (preferences.contains(KEY_OFFSET_DAYS)) {
            preferences.getInt(KEY_OFFSET_DAYS, legacyFallbackDays)
        } else {
            check(preferences.edit().putInt(KEY_OFFSET_DAYS, legacyFallbackDays).commit()) {
                "تعذر ترحيل تصحيح التقويم الهجري."
            }
            legacyFallbackDays
        }
        require(value in -2..2) { "تصحيح التقويم الهجري يجب أن يكون بين -2 و+2 يوم." }
        value
    }

    fun saveOffsetDays(value: Int) = synchronized(LOCK) {
        require(value in -2..2) { "تصحيح التقويم الهجري يجب أن يكون بين -2 و+2 يوم." }
        check(preferences.edit().putInt(KEY_OFFSET_DAYS, value).commit()) {
            "تعذر حفظ تصحيح التقويم الهجري."
        }
    }

    private companion object {
        val LOCK = Any()
        const val PREFERENCES_NAME = "azkar_islamic_calendar_v1"
        const val KEY_OFFSET_DAYS = "hijri_offset_days"
    }
}
