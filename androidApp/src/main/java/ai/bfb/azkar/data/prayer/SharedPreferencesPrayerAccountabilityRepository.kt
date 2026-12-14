package ai.bfb.azkar.data.prayer

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.prayer.*
import ai.bfb.azkar.data.dailyplan.DailyPlanMutationLock
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject

interface PrayerAccountabilityRepository {
    fun loadDay(date: LocalDate): PrayerAccountabilityDay
    fun saveDay(day: PrayerAccountabilityDay)
    fun loadRecordedDays(from: LocalDate, through: LocalDate): List<PrayerAccountabilityDay>
    fun loadFollowUpConfig(): PostPrayerFollowUpConfig
    fun saveFollowUpConfig(config: PostPrayerFollowUpConfig)
}

/**
 * Isolated local store for prayer-accountability data.
 * Each calendar day is committed as one JSON value so unrelated Azkar preferences,
 * counters, content, and widget configuration are never rewritten.
 */
class SharedPreferencesPrayerAccountabilityRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) : PrayerAccountabilityRepository {
        DailyPlanMutationLock.withLock {
        DailyPlanMutationLock.withLock {
        DailyPlanMutationLock.withLock {
        DailyPlanMutationLock.withLock {
        DailyPlanMutationLock.withLock {

    @Synchronized
    override fun loadDay(date: LocalDate): PrayerAccountabilityDay {
        val raw = preferences.getString(dayKey(date), null) ?: return PrayerAccountabilityDay.empty(date)
        return runCatching { decodeDay(date, JSONObject(raw)) }
            .getOrElse { throw IllegalStateException("تعذر قراءة محاسبة الصلاة ليوم $date: ${it.message}", it) }
    }

    @Synchronized
    override fun saveDay(day: PrayerAccountabilityDay) {
        if (preferences.contains(dayKey(day.date))) loadDay(day.date)
        val raw = encodeDay(day).toString()
        check(preferences.edit().putString(dayKey(day.date), raw).commit()) {
            "تعذر حفظ محاسبة الصلاة ليوم ${day.date}"
        }
    }

    @Synchronized
    override fun loadRecordedDays(from: LocalDate, through: LocalDate): List<PrayerAccountabilityDay> {
        require(!through.isBefore(from))
        return preferences.all.keys
            .asSequence()
            .filter { it.startsWith(DAY_PREFIX) }
            .mapNotNull { key -> runCatching { LocalDate.parse(key.removePrefix(DAY_PREFIX)) }.getOrNull() }
            .filter { !it.isBefore(from) && !it.isAfter(through) }
            .sorted()
            .map(::loadDay)
            .toList()
    }

    @Synchronized
    override fun loadFollowUpConfig(): PostPrayerFollowUpConfig {
        val raw = preferences.getString(KEY_FOLLOW_UP, null) ?: return PostPrayerFollowUpConfig()
        return runCatching {
            val json = JSONObject(raw)
            val delays = linkedMapOf<FardPrayer, Int>()
            val delayJson = json.optJSONObject("perPrayerDelay") ?: JSONObject()
            FardPrayer.entries.forEach { prayer ->
                if (delayJson.has(prayer.name)) delays[prayer] = delayJson.getInt(prayer.name).coerceIn(5, 180)
            }
            val disabled = json.optJSONArray("disabledPrayers").toEnumSet<FardPrayer>()
            PostPrayerFollowUpConfig(
                enabled = json.optBoolean("enabled", false),
                defaultDelayMinutes = json.optInt("defaultDelayMinutes", 30).coerceIn(5, 180),
                perPrayerDelayMinutes = delays,
                disabledPrayers = disabled
            )
        }.getOrElse { throw IllegalStateException("تعذر قراءة إعدادات متابعة الصلاة: ${it.message}", it) }
    }

    @Synchronized
    override fun saveFollowUpConfig(config: PostPrayerFollowUpConfig) {
        if (preferences.contains(KEY_FOLLOW_UP)) loadFollowUpConfig()
        val delays = JSONObject().apply {
            config.perPrayerDelayMinutes.forEach { (prayer, minutes) -> put(prayer.name, minutes) }
        }
        val disabled = JSONArray().apply { config.disabledPrayers.forEach { put(it.name) } }
        val json = JSONObject()
            .put("enabled", config.enabled)
            .put("defaultDelayMinutes", config.defaultDelayMinutes)
            .put("perPrayerDelay", delays)
            .put("disabledPrayers", disabled)
        check(preferences.edit().putString(KEY_FOLLOW_UP, json.toString()).commit()) {
            "تعذر حفظ إعدادات متابعة الصلاة"
        }
    }

    private fun encodeDay(day: PrayerAccountabilityDay) = JSONObject().apply {
        put("schemaVersion", SCHEMA_VERSION)
        put("date", day.date.toString())
        put("prayers", JSONArray().apply {
            day.prayers.forEach { record ->
                put(JSONObject()
                    .put("prayer", record.prayer.name)
                    .put("outcome", record.outcome.name)
                    .putNullable("missedReason", record.missedReason?.name)
                    .put("makeupCompleted", record.makeupCompleted)
                    .put("rawatibBeforeCompleted", record.rawatibBeforeCompleted)
                    .put("rawatibAfterCompleted", record.rawatibAfterCompleted)
                    .put("additionalNawafilRakaat", record.additionalNawafilRakaat)
                    .put("adhanResponseCompleted", record.adhanResponseCompleted)
                    .put("duaAfterAdhanCompleted", record.duaAfterAdhanCompleted)
                    .put("firstJamaahCompleted", record.firstJamaahCompleted)
                    .put("postPrayerAdhkarCompleted", record.postPrayerAdhkarCompleted))
            }
        })
        put("night", JSONObject()
            .put("shafAndWitrRakaat", day.night.shafAndWitrRakaat)
            .put("qiyamRakaat", day.night.qiyamRakaat))
    }

    private fun decodeDay(date: LocalDate, json: JSONObject): PrayerAccountabilityDay {
        require(json.optInt("schemaVersion", SCHEMA_VERSION) == SCHEMA_VERSION) {
            "Unsupported prayer-accountability schema"
        }
        require(json.optString("date") == date.toString()) { "Stored date does not match its key" }
        val array = json.getJSONArray("prayers")
        val records = (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            PrayerAccountabilityRecord(
                date = date,
                prayer = FardPrayer.valueOf(item.getString("prayer")),
                outcome = PrayerOutcome.valueOf(item.getString("outcome")),
                missedReason = item.optNullableString("missedReason")?.let(MissedPrayerReason::valueOf),
                makeupCompleted = item.optBoolean("makeupCompleted", false),
                rawatibBeforeCompleted = item.optInt("rawatibBeforeCompleted", 0),
                rawatibAfterCompleted = item.optInt("rawatibAfterCompleted", 0),
                additionalNawafilRakaat = item.optInt("additionalNawafilRakaat", 0),
                adhanResponseCompleted = item.optBoolean("adhanResponseCompleted", false),
                duaAfterAdhanCompleted = item.optBoolean("duaAfterAdhanCompleted", false),
                firstJamaahCompleted = item.optBoolean("firstJamaahCompleted", false),
                postPrayerAdhkarCompleted = item.optBoolean("postPrayerAdhkarCompleted", false)
            )
        }
        val nightJson = json.optJSONObject("night") ?: JSONObject()
        val night = NightPrayerRecord(
            date = date,
            shafAndWitrRakaat = nightJson.optInt("shafAndWitrRakaat", 0),
            qiyamRakaat = nightJson.optInt("qiyamRakaat", 0),
        )
        return PrayerAccountabilityDay(date, records, night)
    }

    private fun JSONObject.putNullable(key: String, value: String?): JSONObject {
        return if (value == null) put(key, JSONObject.NULL) else put(key, value)
    }

    private fun JSONObject.optNullableString(key: String): String? =
        if (!has(key) || isNull(key)) null else getString(key)

    private inline fun <reified T : Enum<T>> JSONArray?.toEnumSet(): Set<T> {
        if (this == null) return emptySet()
        return (0 until length()).mapNotNull { index ->
            runCatching { enumValueOf<T>(getString(index)) }.getOrNull()
        }.toSet()
    }

    private fun dayKey(date: LocalDate) = DAY_PREFIX + date

    private companion object {
        const val PREFERENCES_NAME = "azkar_prayer_accountability_v1"
        const val DAY_PREFIX = "day_"
        const val KEY_FOLLOW_UP = "post_prayer_follow_up"
        const val SCHEMA_VERSION = 1
    }

        }
    
        }
    
        }
    
        }
    
        }
    }
