package ai.bfb.azkar.data.calendar

import android.content.Context

/** Stores the user's local moon-sighting adjustment; no network or account is required. */
class IslamicCalendarPreferencesStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )

    fun loadOffsetDays(): Int = synchronized(LOCK) {
        val value = preferences.getInt(KEY_OFFSET_DAYS, 0)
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
