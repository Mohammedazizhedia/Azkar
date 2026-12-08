package ai.bfb.azkar.data.widget

import android.content.Context
import ai.bfb.azkar.domain.widget.SavedPrayerLocation
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

internal object SavedPrayerLocationsCodec {
    fun decode(raw: String?): List<SavedPrayerLocation> {
        if (raw.isNullOrBlank()) return emptyList()
        val array = JSONArray(raw)
        val seenNames = mutableSetOf<String>()
        return (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            val location = SavedPrayerLocation(
                name = item.getString("name").trim(),
                latitude = item.getDouble("latitude"),
                longitude = item.getDouble("longitude"),
                timeZoneId = item.getString("timeZoneId").trim()
            )
            require(seenNames.add(location.name.lowercase(Locale.ROOT))) {
                "Saved prayer locations contain duplicate names."
            }
            location
        }
    }

    fun encode(locations: List<SavedPrayerLocation>): String {
        val names = mutableSetOf<String>()
        val array = JSONArray()
        locations.forEach { location ->
            require(names.add(location.name.lowercase(Locale.ROOT))) { "Saved location names must be unique." }
            array.put(
                JSONObject()
                    .put("name", location.name)
                    .put("latitude", location.latitude)
                    .put("longitude", location.longitude)
                    .put("timeZoneId", location.timeZoneId)
            )
        }
        return array.toString()
    }
}

/** Stores user-selected prayer locations locally; no location is uploaded or inferred. */
class SharedPreferencesPrayerLocationsRepository(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    @Synchronized
    fun load(): List<SavedPrayerLocation> = SavedPrayerLocationsCodec.decode(preferences.getString(KEY_LOCATIONS, null))

    @Synchronized
    fun save(location: SavedPrayerLocation) {
        val current = load().toMutableList()
        val index = current.indexOfFirst { it.name.equals(location.name, ignoreCase = true) }
        if (index >= 0) current[index] = location else current += location
        check(preferences.edit().putString(KEY_LOCATIONS, SavedPrayerLocationsCodec.encode(current)).commit()) {
            "Unable to save prayer location."
        }
    }

    @Synchronized
    fun remove(name: String) {
        val current = load().filterNot { it.name.equals(name, ignoreCase = true) }
        check(preferences.edit().putString(KEY_LOCATIONS, SavedPrayerLocationsCodec.encode(current)).commit()) {
            "Unable to remove prayer location."
        }
    }

    companion object {
        private const val PREFERENCES_NAME = "azkar_saved_prayer_locations"
        private const val KEY_LOCATIONS = "locations_v1"
    }
}
