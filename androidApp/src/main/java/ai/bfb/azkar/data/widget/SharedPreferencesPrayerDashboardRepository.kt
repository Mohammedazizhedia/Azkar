package ai.bfb.azkar.data.widget

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.widget.AsrJuristicMethod
import ai.bfb.azkar.domain.widget.PrayerCalculationMethod
import ai.bfb.azkar.domain.widget.PrayerDashboardPreferences
import ai.bfb.azkar.domain.widget.PrayerMinuteAdjustments
import ai.bfb.azkar.domain.widget.HighLatitudeRule
import ai.bfb.azkar.domain.widget.PrayerTimeSource
import org.json.JSONObject

interface PrayerDashboardPreferencesRepository {
    fun load(): PrayerDashboardPreferences?
    fun save(preferences: PrayerDashboardPreferences)
    fun clear()
}

/** Local-only prayer settings; coordinates are stored only after manual entry or an explicit location action in Widget Studio. */
class SharedPreferencesPrayerDashboardRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) : PrayerDashboardPreferencesRepository {

    @Synchronized
    override fun load(): PrayerDashboardPreferences? {
        val raw = preferences.getString(KEY_SETTINGS, null) ?: return null
        return runCatching {
            val json = JSONObject(raw)
            PrayerDashboardPreferences(
                locationLabel = json.getString("locationLabel"),
                timeZoneId = json.getString("timeZoneId"),
                source = PrayerTimeSource.valueOf(json.getString("source")),
                calculationMethod = PrayerCalculationMethod.valueOf(json.getString("calculationMethod")),
                asrMethod = AsrJuristicMethod.valueOf(json.getString("asrMethod")),
                highLatitudeRule = HighLatitudeRule.valueOf(json.optString("highLatitudeRule", HighLatitudeRule.MIDDLE_OF_NIGHT.name)),
                use24HourClock = json.optBoolean("use24HourClock", true),
                manualFajr = json.optNullableString("manualFajr"),
                manualSunrise = json.optNullableString("manualSunrise"),
                manualDhuhr = json.optNullableString("manualDhuhr"),
                manualAsr = json.optNullableString("manualAsr"),
                manualMaghrib = json.optNullableString("manualMaghrib"),
                manualIsha = json.optNullableString("manualIsha"),
                latitude = if (json.has("latitude") && !json.isNull("latitude")) json.getDouble("latitude") else null,
                longitude = if (json.has("longitude") && !json.isNull("longitude")) json.getDouble("longitude") else null,
                minuteAdjustments = PrayerMinuteAdjustments(
                    fajr = json.optInt("adjustFajr", 0), dhuhr = json.optInt("adjustDhuhr", 0),
                    asr = json.optInt("adjustAsr", 0), maghrib = json.optInt("adjustMaghrib", 0),
                    isha = json.optInt("adjustIsha", 0)
                )
            )
        }.getOrElse { error("Prayer dashboard settings are unreadable: ${it.message}") }
    }

    @Synchronized
    override fun save(preferences: PrayerDashboardPreferences) {
        val json = JSONObject()
            .put("locationLabel", preferences.locationLabel)
            .put("timeZoneId", preferences.timeZoneId)
            .put("source", preferences.source.name)
            .put("calculationMethod", preferences.calculationMethod.name)
            .put("asrMethod", preferences.asrMethod.name)
            .put("highLatitudeRule", preferences.highLatitudeRule.name)
            .put("use24HourClock", preferences.use24HourClock)
            .putNullable("manualFajr", preferences.manualFajr)
            .putNullable("manualSunrise", preferences.manualSunrise)
            .putNullable("manualDhuhr", preferences.manualDhuhr)
            .putNullable("manualAsr", preferences.manualAsr)
            .putNullable("manualMaghrib", preferences.manualMaghrib)
            .putNullable("manualIsha", preferences.manualIsha)
            .put("latitude", preferences.latitude ?: JSONObject.NULL)
            .put("longitude", preferences.longitude ?: JSONObject.NULL)
            .put("adjustFajr", preferences.minuteAdjustments.fajr)
            .put("adjustDhuhr", preferences.minuteAdjustments.dhuhr)
            .put("adjustAsr", preferences.minuteAdjustments.asr)
            .put("adjustMaghrib", preferences.minuteAdjustments.maghrib)
            .put("adjustIsha", preferences.minuteAdjustments.isha)
        check(this.preferences.edit().putString(KEY_SETTINGS, json.toString()).commit()) {
            "Unable to persist prayer dashboard settings"
        }
    }

    @Synchronized
    override fun clear() {
        check(preferences.edit().remove(KEY_SETTINGS).commit()) {
            "Unable to clear prayer dashboard settings"
        }
    }

    private fun JSONObject.optNullableString(key: String): String? =
        if (!has(key) || isNull(key)) null else getString(key)

    private fun JSONObject.putNullable(key: String, value: String?): JSONObject =
        put(key, value ?: JSONObject.NULL)

    companion object {
        const val PREFERENCES_NAME = "azkar_prayer_dashboard"
        private const val KEY_SETTINGS = "prayer_dashboard_settings_v1"
    }
}
