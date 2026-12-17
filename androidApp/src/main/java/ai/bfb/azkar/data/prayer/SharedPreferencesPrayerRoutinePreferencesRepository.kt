package ai.bfb.azkar.data.prayer

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.data.dailyplan.DailyPlanMutationLock
import ai.bfb.azkar.domain.prayer.FardPrayer
import ai.bfb.azkar.domain.prayer.PrayerRoutineCategory
import ai.bfb.azkar.domain.prayer.PrayerRoutinePreferences
import org.json.JSONArray
import org.json.JSONObject

/** Isolated, strict persistence for Prayer-axis routine visibility and enablement. */
class SharedPreferencesPrayerRoutinePreferencesRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) {
    fun load(): PrayerRoutinePreferences = DailyPlanMutationLock.withLock {
        val raw = preferences.getString(KEY_PREFERENCES, null) ?: return@withLock PrayerRoutinePreferences()
        try {
            val json = JSONObject(raw)
            require(json.getInt("schemaVersion") == SCHEMA_VERSION) { "Unsupported Prayer routine preferences schema." }
            PrayerRoutinePreferences(
                visibleCategories = json.getJSONArray("visibleCategories").toEnumSet(PrayerRoutineCategory::valueOf),
                enabledCategories = json.getJSONArray("enabledCategories").toEnumSet(PrayerRoutineCategory::valueOf),
                visiblePrayers = json.getJSONArray("visiblePrayers").toEnumSet(FardPrayer::valueOf),
                enabledPrayers = json.getJSONArray("enabledPrayers").toEnumSet(FardPrayer::valueOf)
            )
        } catch (failure: Exception) {
            throw IllegalStateException("تعذر قراءة إعدادات مهام الصلاة؛ احتفظنا بالبيانات الأصلية.", failure)
        }
    }

    fun save(value: PrayerRoutinePreferences) = DailyPlanMutationLock.withLock {
        if (preferences.contains(KEY_PREFERENCES)) load()
        val json = JSONObject()
            .put("schemaVersion", SCHEMA_VERSION)
            .put("visibleCategories", value.visibleCategories.toJsonArray())
            .put("enabledCategories", value.enabledCategories.toJsonArray())
            .put("visiblePrayers", value.visiblePrayers.toJsonArray())
            .put("enabledPrayers", value.enabledPrayers.toJsonArray())
        check(preferences.edit().putString(KEY_PREFERENCES, json.toString()).commit()) {
            "تعذر حفظ إعدادات مهام الصلاة."
        }
    }

    private fun <T : Enum<T>> Set<T>.toJsonArray(): JSONArray =
        JSONArray().also { array -> sortedBy { it.name }.forEach { array.put(it.name) } }

    private inline fun <reified T : Enum<T>> JSONArray.toEnumSet(
        crossinline parse: (String) -> T
    ): Set<T> {
        val values = (0 until length()).map { parse(getString(it)) }
        require(values.distinct().size == values.size) { "Duplicate enum value in Prayer preferences." }
        return values.toSet()
    }

    private companion object {
        const val PREFERENCES_NAME = "azkar_prayer_routine_preferences_v2"
        const val KEY_PREFERENCES = "routine_preferences"
        const val SCHEMA_VERSION = 1
    }
}
