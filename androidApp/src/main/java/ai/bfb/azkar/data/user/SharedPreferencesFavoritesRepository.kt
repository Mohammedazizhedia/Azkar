package ai.bfb.azkar.data.user

import android.content.Context
import android.content.SharedPreferences

/** Stores user favorites separately from versioned dhikr content and counter progress. */
class SharedPreferencesFavoritesRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) {
    fun loadAll(): Set<String> =
        preferences.getStringSet(KEY_FAVORITES, emptySet()).orEmpty().toSet()

    fun setFavorite(placementId: String, favorite: Boolean) {
        require(placementId.isNotBlank()) { "placementId must not be blank" }
        val updated = loadAll().toMutableSet()
        if (favorite) updated.add(placementId) else updated.remove(placementId)
        preferences.edit().putStringSet(KEY_FAVORITES, updated).apply()
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_user_library"
        private const val KEY_FAVORITES = "favorite_placement_ids"
    }
}
