package ai.bfb.azkar.data.dailyplan

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.prayer.*
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * Live V2 typed prayer-accountability ledger.
 *
 * Kept separate from migration staging and V1 prayer preferences. Every write is
 * serialized with day closure and rejected once either archive marks the date closed.
 */
class DailyPlanV2PrayerProgressStore(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE),
    private val closureStore: DailyPlanClosureStore = DailyPlanClosureStore(context.applicationContext)
) {
    fun load(date: LocalDate): PrayerAccountabilityDay = DailyPlanMutationLock.withLock {
        val raw = preferences.getString(key(date), null) ?: return@withLock PrayerAccountabilityDay.empty(date)
        try {
            decode(date, JSONObject(raw))
        } catch (failure: Exception) {
            throw IllegalStateException(
                "تعذر قراءة محاسبة الصلاة في خطة V2 ليوم $date؛ احتفظنا بالبيانات الأصلية.",
                failure
            )
        }
    }

    fun save(day: PrayerAccountabilityDay): PrayerAccountabilityDay =
        DailyPlanMutationLock.withLock {
            closureStore.withOpenDate(day.date) {
                val encoded = encode(day).toString()
                check(preferences.edit().putString(key(day.date), encoded).commit()) {
                    "تعذر حفظ محاسبة الصلاة ليوم ${day.date}"
                }
                val readBack = decode(day.date, JSONObject(preferences.getString(key(day.date), null)!!))
                check(PrayerAccountabilityCanonical.serialize(readBack) ==
                    PrayerAccountabilityCanonical.serialize(day)) {
                    "قراءة محاسبة الصلاة بعد الحفظ لا تطابق البيانات."
                }
                readBack
            }
        }

    /** Exact validated payload used by the immutable V2 closure archive. */
    fun archiveJson(date: LocalDate): String = DailyPlanMutationLock.withLock {
        encode(load(date)).toString()
    }

    fun rawDate(date: LocalDate): String? = DailyPlanMutationLock.withLock {
        preferences.getString(key(date), null)
    }

    private fun key(date: LocalDate) = "day_$date"

    private fun encode(day: PrayerAccountabilityDay) = JSONObject().apply {
        put("schemaVersion", SCHEMA_VERSION)
        put("date", day.date.toString())
        put("prayers", JSONArray().apply {
            day.prayers.sortedBy { it.prayer.ordinal }.forEach { record ->
                put(JSONObject()
                    .put("prayer", record.prayer.name)
                    .put("outcome", record.outcome.name)
                    .put("missedReason", record.missedReason?.name ?: JSONObject.NULL)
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

    private fun decode(date: LocalDate, json: JSONObject): PrayerAccountabilityDay {
        require(json.getInt("schemaVersion") == SCHEMA_VERSION)
        require(json.getString("date") == date.toString())
        val array = json.getJSONArray("prayers")
        val records = (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            val missed = if (item.isNull("missedReason")) null
                else MissedPrayerReason.valueOf(item.getString("missedReason"))
            PrayerAccountabilityRecord(
                date = date,
                prayer = FardPrayer.valueOf(item.getString("prayer")),
                outcome = PrayerOutcome.valueOf(item.getString("outcome")),
                missedReason = missed,
                makeupCompleted = item.getBoolean("makeupCompleted"),
                rawatibBeforeCompleted = item.getInt("rawatibBeforeCompleted"),
                rawatibAfterCompleted = item.getInt("rawatibAfterCompleted"),
                additionalNawafilRakaat = item.getInt("additionalNawafilRakaat"),
                adhanResponseCompleted = item.getBoolean("adhanResponseCompleted"),
                duaAfterAdhanCompleted = item.getBoolean("duaAfterAdhanCompleted"),
                firstJamaahCompleted = item.getBoolean("firstJamaahCompleted"),
                postPrayerAdhkarCompleted = item.getBoolean("postPrayerAdhkarCompleted")
            )
        }
        require(records.size == FardPrayer.entries.size)
        require(records.map { it.prayer }.distinct().size == records.size)
        val night = json.getJSONObject("night")
        return PrayerAccountabilityDay(
            date = date,
            prayers = records,
            night = NightPrayerRecord(
                date = date,
                shafAndWitrRakaat = night.getInt("shafAndWitrRakaat"),
                qiyamRakaat = night.getInt("qiyamRakaat")
            )
        )
    }

    private companion object {
        const val PREFERENCES_NAME = "azkar_daily_plan_v2_prayer_progress_v1"
        const val SCHEMA_VERSION = 1
    }
}
