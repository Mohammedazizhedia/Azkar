package ai.bfb.azkar.data.dailyplan

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.prayer.*
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * Migration-only, typed staging area for V1 prayer-accountability days.
 *
 * This store is deliberately isolated from both the V1 prayer preferences and
 * the live V2 progress ledger. A staged value is immutable for a migration/date
 * identity; retries must read back the same typed value.
 */
class DailyPlanPrayerMigrationStageStore(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) {
    fun stage(migrationId: String, day: PrayerAccountabilityDay) {
        requireMigrationId(migrationId)
        DailyPlanMutationLock.withLock {
            val key = key(migrationId, day.date)
            val encoded = encode(day).toString()
            val existing = preferences.getString(key, null)
            if (existing != null) {
                check(PrayerAccountabilityCanonical.serialize(decode(day.date, JSONObject(existing))) ==
                    PrayerAccountabilityCanonical.serialize(day)
                ) {
                    "Prayer migration stage changed for ${day.date}."
                }
            } else {
                check(preferences.edit().putString(key, encoded).commit()) {
                    "Unable to stage prayer-accountability migration data."
                }
            }
        }
    }

    fun load(migrationId: String, date: LocalDate): PrayerAccountabilityDay? {
        requireMigrationId(migrationId)
        return DailyPlanMutationLock.withLock {
            val raw = preferences.getString(key(migrationId, date), null) ?: return@withLock null
            try {
                decode(date, JSONObject(raw))
            } catch (failure: Exception) {
                throw IllegalStateException(
                    "تعذر قراءة بيانات الصلاة المرحّلة ليوم $date؛ لم نستبدلها.",
                    failure
                )
            }
        }
    }

    fun remove(migrationId: String, date: LocalDate) {
        requireMigrationId(migrationId)
        DailyPlanMutationLock.withLock {
            check(preferences.edit().remove(key(migrationId, date)).commit()) {
                "Unable to remove migration-scoped prayer stage."
            }
        }
    }

    /** Stable serialization used by the coordinator's staged SHA-256 fingerprint. */
    fun canonical(day: PrayerAccountabilityDay): String = PrayerAccountabilityCanonical.serialize(day)

    /** Shared strict codec for the live V2 ledger; storage remains separate from migration staging. */
    internal fun encodeLivePayload(day: PrayerAccountabilityDay): String = encode(day).toString()

    internal fun decodeLivePayload(date: LocalDate, raw: String): PrayerAccountabilityDay =
        decode(date, JSONObject(raw))

    private fun encode(day: PrayerAccountabilityDay) = JSONObject().apply {
        put("schemaVersion", SCHEMA_VERSION)
        put("date", day.date.toString())
        put("prayers", JSONArray().apply {
            day.prayers.sortedBy { it.prayer.ordinal }.forEach { record ->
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

    private fun decode(date: LocalDate, json: JSONObject): PrayerAccountabilityDay {
        require(json.getInt("schemaVersion") == SCHEMA_VERSION) {
            "Unsupported prayer migration stage schema."
        }
        require(json.getString("date") == date.toString()) {
            "Staged prayer date does not match its storage key."
        }
        val array = json.getJSONArray("prayers")
        val records = (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            PrayerAccountabilityRecord(
                date = date,
                prayer = FardPrayer.valueOf(item.getString("prayer")),
                outcome = PrayerOutcome.valueOf(item.getString("outcome")),
                missedReason = item.optNullableString("missedReason")?.let(MissedPrayerReason::valueOf),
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
        require(records.map { it.prayer }.distinct().size == records.size) {
            "Duplicate prayer identities in migration stage."
        }
        require(records.size == FardPrayer.entries.size &&
            records.map { it.prayer }.toSet() == FardPrayer.entries.toSet()
        ) { "Prayer migration stage must contain all five obligatory prayers exactly once." }

        val nightJson = json.getJSONObject("night")
        val night = NightPrayerRecord(
            date = date,
            shafAndWitrRakaat = nightJson.getInt("shafAndWitrRakaat"),
            qiyamRakaat = nightJson.getInt("qiyamRakaat")
        )
        return PrayerAccountabilityDay(date, records, night)
    }

    private fun JSONObject.putNullable(key: String, value: String?): JSONObject =
        if (value == null) put(key, JSONObject.NULL) else put(key, value)

    private fun JSONObject.optNullableString(key: String): String? =
        if (!has(key) || isNull(key)) null else getString(key)

    private fun key(migrationId: String, date: LocalDate) = "prayer_stage_${migrationId}_$date"

    private fun requireMigrationId(migrationId: String) {
        require(migrationId.matches(Regex("[a-f0-9]{64}"))) { "Invalid migration ID." }
    }

    private companion object {
        const val PREFERENCES_NAME = "azkar_daily_plan_prayer_migration_stage_v1"
        const val SCHEMA_VERSION = 1
    }
}

/** Deterministic full-field representation shared by stage storage and SHA-256 fingerprints. */
internal object PrayerAccountabilityCanonical {
    fun serialize(day: PrayerAccountabilityDay): String = buildString {
        append("date=").append(day.date).append('\n')
        day.prayers.sortedBy { it.prayer.ordinal }.forEach { record ->
            append("prayer=").append(record.prayer.name).append('|')
                .append(record.outcome.name).append('|')
                .append(record.missedReason?.name ?: "<null>").append('|')
                .append(record.makeupCompleted).append('|')
                .append(record.rawatibBeforeCompleted).append('|')
                .append(record.rawatibAfterCompleted).append('|')
                .append(record.additionalNawafilRakaat).append('|')
                .append(record.adhanResponseCompleted).append('|')
                .append(record.duaAfterAdhanCompleted).append('|')
                .append(record.firstJamaahCompleted).append('|')
                .append(record.postPrayerAdhkarCompleted).append('\n')
        }
        append("night=").append(day.night.shafAndWitrRakaat).append('|')
            .append(day.night.qiyamRakaat)
    }
}
