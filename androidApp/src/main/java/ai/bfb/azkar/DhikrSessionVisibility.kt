package ai.bfb.azkar

import android.content.SharedPreferences

/**
 * Completed-card hiding is a presentation-only session state. Clearing these
 * keys when a Dhikr list is reopened must never touch counter progress/history.
 */
internal fun clearCompletedDhikrVisibility(
    preferences: SharedPreferences,
    hiddenPreferenceKey: String,
    dismissedPreferenceKey: String
) {
    check(
        preferences.edit()
            .remove(hiddenPreferenceKey)
            .remove(dismissedPreferenceKey)
            .commit()
    ) { "تعذر استعادة ظهور الأذكار المكتملة" }
}
