package ai.bfb.azkar.data.user

import android.content.Context
import android.content.SharedPreferences

/** Stores private per-placement user notes outside versioned dhikr content packages. */
class SharedPreferencesNotesRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) {
    fun loadAll(): Map<String, String> =
        preferences.all.mapNotNull { (key, value) ->
            if (key.startsWith(NOTE_PREFIX) && value is String && value.isNotBlank()) {
                key.removePrefix(NOTE_PREFIX) to value
            } else null
        }.toMap()

    fun save(placementId: String, note: String) {
        require(placementId.isNotBlank()) { "placementId must not be blank" }
        val key = "$NOTE_PREFIX$placementId"
        val editor = preferences.edit()
        if (note.isBlank()) editor.remove(key) else editor.putString(key, note.trim())
        editor.apply()
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_user_notes"
        private const val NOTE_PREFIX = "note_"
    }
}
