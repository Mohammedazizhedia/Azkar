package ai.bfb.azkar.data.dailyplan

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.time.LocalDate
import java.time.ZoneId

/**
 * Immutable V2 day archive. Its marker shares the existing closure preferences file,
 * making archive persistence and the date-closed marker one atomic commit.
 *
 * The coordinator that creates this value must hold DailyPlanMutationLock while
 * reading the projection/progress and calling close().
 */
data class DailyPlanV2ClosureSnapshot(
    val date: LocalDate,
    val timezoneId: String,
    val closedAtEpochMillis: Long,
    /** Exact, ordered V2 projection serialized as a JSON array. */
    val projectionJson: String,
    /** Full date-scoped V2 progress serialized as a JSON object. */
    val progressJson: String,
    /** Full typed PrayerAccountabilityDay payload, or an empty JSON object. */
    val prayerAccountabilityJson: String,
    /** Versioned per-axis score payload serialized as a JSON array. */
    val axisScoresJson: String,
    val overallScore: Double,
    val recordedItemCount: Int,
    val totalItemCount: Int,
    val scoringAlgorithmVersion: Int,
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val sha256: String = calculateDigest(
        date, timezoneId, closedAtEpochMillis, projectionJson, progressJson,
        prayerAccountabilityJson, axisScoresJson, overallScore,
        recordedItemCount, totalItemCount, scoringAlgorithmVersion, schemaVersion
    )
) {
    init {
        require(timezoneId.isNotBlank() && runCatching { ZoneId.of(timezoneId) }.isSuccess)
        require(closedAtEpochMillis > 0)
        require(runCatching { JSONArray(projectionJson) }.isSuccess)
        require(runCatching { JSONObject(progressJson) }.isSuccess)
        require(runCatching { JSONObject(prayerAccountabilityJson) }.isSuccess)
        require(runCatching { JSONArray(axisScoresJson) }.isSuccess)
        require(overallScore.isFinite() && overallScore in 0.0..1.0)
        require(recordedItemCount >= 0 && totalItemCount >= recordedItemCount)
        require(scoringAlgorithmVersion > 0 && schemaVersion == CURRENT_SCHEMA_VERSION)
        require(sha256 == calculateDigest(
            date, timezoneId, closedAtEpochMillis, projectionJson, progressJson,
            prayerAccountabilityJson, axisScoresJson, overallScore,
            recordedItemCount, totalItemCount, scoringAlgorithmVersion, schemaVersion
        )) { "V2 closure digest does not match its payload." }
    }

    companion object {
        const val CURRENT_SCHEMA_VERSION = 1

        private fun calculateDigest(
            date: LocalDate,
            timezoneId: String,
            closedAtEpochMillis: Long,
            projectionJson: String,
            progressJson: String,
            prayerAccountabilityJson: String,
            axisScoresJson: String,
            overallScore: Double,
            recordedItemCount: Int,
            totalItemCount: Int,
            scoringAlgorithmVersion: Int,
            schemaVersion: Int
        ): String {
            val canonical = listOf(
                schemaVersion.toString(), date.toString(), timezoneId,
                closedAtEpochMillis.toString(), projectionJson, progressJson,
                prayerAccountabilityJson, axisScoresJson, overallScore.toString(),
                recordedItemCount.toString(), totalItemCount.toString(),
                scoringAlgorithmVersion.toString()
            ).joinToString("\n")
            return MessageDigest.getInstance("SHA-256")
                .digest(canonical.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
        }
    }
}

class DailyPlanV2ClosureArchiveStore(
    context: Context,
    private val closureStore: DailyPlanClosureStore = DailyPlanClosureStore(context.applicationContext)
) {
    private val preferences: SharedPreferences = closureStore.v2Preferences()

    fun load(date: LocalDate): DailyPlanV2ClosureSnapshot? = DailyPlanMutationLock.withLock {
        val raw = preferences.getString(closureStore.v2ArchiveKey(date), null) ?: return@withLock null
        try {
            decodeAndVerify(date, raw)
        } catch (failure: Exception) {
            throw IllegalStateException(
                "تعذر قراءة أرشيف V2 ليوم $date؛ احتفظنا بالبيانات الأصلية ولم نغيّرها.",
                failure
            )
        }
    }

    /** Identical retries are safe; a different payload can never replace a closed day. */
    fun close(snapshot: DailyPlanV2ClosureSnapshot): DailyPlanV2ClosureSnapshot =
        DailyPlanMutationLock.withLock {
            check(closureStore.load(snapshot.date) == null) {
                "هذا اليوم مغلق بالفعل في سجل سابق؛ لا يمكن إنشاء سجل بديل."
            }
            val existing = load(snapshot.date)
            if (existing != null) {
                check(existing == snapshot) {
                    "هذا اليوم مغلق بالفعل؛ لا يمكن استبدال أرشيف V2."
                }
                return@withLock existing
            }
            val encoded = encode(snapshot).toString()
            check(preferences.edit().putString(closureStore.v2ArchiveKey(snapshot.date), encoded).commit()) {
                "تعذر حفظ أرشيف V2 ليوم ${snapshot.date}"
            }
            val readBack = load(snapshot.date)
                ?: error("تعذر التحقق من أرشيف V2 بعد الحفظ.")
            check(readBack == snapshot) { "أرشيف V2 بعد الحفظ لا يطابق البيانات الأصلية." }
            readBack
        }

    fun isClosed(date: LocalDate): Boolean = DailyPlanMutationLock.withLock {
        load(date) != null
    }

    companion object {
        internal fun decodeAndVerify(date: LocalDate, raw: String): DailyPlanV2ClosureSnapshot {
            val json = JSONObject(raw)
            require(json.getInt("schemaVersion") == DailyPlanV2ClosureSnapshot.CURRENT_SCHEMA_VERSION)
            require(json.getString("date") == date.toString())
            return DailyPlanV2ClosureSnapshot(
                date = date,
                timezoneId = json.getString("timezoneId"),
                closedAtEpochMillis = json.getLong("closedAtEpochMillis"),
                projectionJson = json.getString("projectionJson"),
                progressJson = json.getString("progressJson"),
                prayerAccountabilityJson = json.getString("prayerAccountabilityJson"),
                axisScoresJson = json.getString("axisScoresJson"),
                overallScore = json.getDouble("overallScore"),
                recordedItemCount = json.getInt("recordedItemCount"),
                totalItemCount = json.getInt("totalItemCount"),
                scoringAlgorithmVersion = json.getInt("scoringAlgorithmVersion"),
                schemaVersion = json.getInt("schemaVersion"),
                sha256 = json.getString("sha256")
            )
        }

        private fun encode(snapshot: DailyPlanV2ClosureSnapshot) = JSONObject().apply {
            put("schemaVersion", snapshot.schemaVersion)
            put("date", snapshot.date.toString())
            put("timezoneId", snapshot.timezoneId)
            put("closedAtEpochMillis", snapshot.closedAtEpochMillis)
            put("projectionJson", snapshot.projectionJson)
            put("progressJson", snapshot.progressJson)
            put("prayerAccountabilityJson", snapshot.prayerAccountabilityJson)
            put("axisScoresJson", snapshot.axisScoresJson)
            put("overallScore", snapshot.overallScore)
            put("recordedItemCount", snapshot.recordedItemCount)
            put("totalItemCount", snapshot.totalItemCount)
            put("scoringAlgorithmVersion", snapshot.scoringAlgorithmVersion)
            put("sha256", snapshot.sha256)
        }
    }
}
