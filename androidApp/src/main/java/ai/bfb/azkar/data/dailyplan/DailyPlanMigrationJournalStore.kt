package ai.bfb.azkar.data.dailyplan

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.dailyplan.DailyPlanMigrationJournalEntry
import org.json.JSONObject
import java.time.LocalDate

/**
 * Persists migration metadata only. It never stores task/progress payloads and is
 * deliberately separate from all Daily Plan progress stores.
 */
class DailyPlanMigrationJournalStore(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) {
    /** Reuses an active/committed attempt; a rolled-back identity always advances durably. */
    fun prepare(
        date: LocalDate,
        sourceFingerprint: String,
        schemaVersion: Int = DEFAULT_MIGRATION_SCHEMA
    ): DailyPlanMigrationJournalEntry {
        DailyPlanMutationLock.withLock {
        val existingEntries = preferences.all.entries
            .filter { it.key.startsWith(RECORD_PREFIX) }
            .map { entry ->
                val raw = entry.value as? String
                    ?: error("Migration journal record is not stored as text.")
                decode(JSONObject(raw))
            }
        val matching = existingEntries.filter {
            it.date == date &&
                it.sourceFingerprint == sourceFingerprint &&
                it.schemaVersion == schemaVersion
        }
        matching.firstOrNull { it.state == DailyPlanMigrationJournalEntry.State.COMMITTED }
            ?.let { return it }
        matching.filter { it.state != DailyPlanMigrationJournalEntry.State.ROLLED_BACK }
            .maxByOrNull { it.attemptNumber }
            ?.let { return it }

        val nextAttempt = (matching.maxOfOrNull { it.attemptNumber } ?: 0) + 1
        val prepared = DailyPlanMigrationJournalEntry.prepare(
            date, sourceFingerprint, schemaVersion, nextAttempt
        )
        save(prepared)
        return prepared
    
        }
    }

    /**
     * Returns only a verified/committed attempt whose V1 source fingerprint still matches.
     * In-progress and rolled-back records are never exposed as readable migration data.
     */
    fun latestVerifiedForDate(
        date: LocalDate,
        sourceFingerprint: String,
        schemaVersion: Int = DEFAULT_MIGRATION_SCHEMA
    ): DailyPlanMigrationJournalEntry? = DailyPlanMutationLock.withLock {
        require(sourceFingerprint.matches(Regex("[0-9a-f]{64}"))) {
            "Invalid source fingerprint."
        }
        preferences.all.entries
            .filter { it.key.startsWith(RECORD_PREFIX) }
            .map { entry ->
                val raw = entry.value as? String
                    ?: error("Migration journal record is not stored as text.")
                decode(JSONObject(raw)).also {
                    require(entry.key == recordKey(it.migrationId)) {
                        "Migration journal record key does not match its identity."
                    }
                }
            }
            .filter {
                it.date == date &&
                    it.sourceFingerprint == sourceFingerprint &&
                    it.schemaVersion == schemaVersion &&
                    it.state in setOf(
                        DailyPlanMigrationJournalEntry.State.VERIFIED,
                        DailyPlanMigrationJournalEntry.State.COMMITTED
                    )
            }
            .maxByOrNull { it.attemptNumber }
    }

    fun load(migrationId: String): DailyPlanMigrationJournalEntry? {
        DailyPlanMutationLock.withLock {
        require(migrationId.matches(Regex("[0-9a-f]{64}"))) { "Invalid migration ID" }
        val raw = preferences.getString(recordKey(migrationId), null) ?: return null
        return try {
            decode(JSONObject(raw)).also {
                require(it.migrationId == migrationId) { "Journal record key does not match its identity" }
            }
        } catch (failure: Exception) {
            throw IllegalStateException(
                "تعذر قراءة سجل ترحيل الخطة اليومية؛ احتفظنا بالسجل الأصلي ولم نستبدله.",
                failure
            )
        }
    
        }
    }

    /** Saves only valid forward state transitions; terminal states cannot be reopened. */
    fun save(entry: DailyPlanMigrationJournalEntry) {
        DailyPlanMutationLock.withLock {
        val key = recordKey(entry.migrationId)
        val existingRaw = preferences.getString(key, null)
        val existing = if (existingRaw == null) null else load(entry.migrationId)
        if (existing != null) validateTransition(existing, entry)
        val encoded = encode(entry).toString()
        check(preferences.edit().putString(key, encoded).commit()) {
            "تعذر حفظ سجل ترحيل الخطة اليومية."
        }
    
        }
    }

    fun rawRecord(migrationId: String): String? {
        DailyPlanMutationLock.withLock {
        require(migrationId.matches(Regex("[0-9a-f]{64}"))) { "Invalid migration ID" }
        return preferences.getString(recordKey(migrationId), null)
    
        }
    }

    private fun validateTransition(
        current: DailyPlanMigrationJournalEntry,
        next: DailyPlanMigrationJournalEntry
    ) {
        require(current.migrationId == next.migrationId &&
            current.date == next.date &&
            current.sourceFingerprint == next.sourceFingerprint &&
            current.schemaVersion == next.schemaVersion &&
            current.attemptNumber == next.attemptNumber
        ) { "A journal record cannot change its source identity." }

        val allowed = when (current.state) {
            DailyPlanMigrationJournalEntry.State.PREPARED ->
                next.state == DailyPlanMigrationJournalEntry.State.PREPARED ||
                    next.state == DailyPlanMigrationJournalEntry.State.STAGED ||
                    next.state == DailyPlanMigrationJournalEntry.State.ROLLED_BACK
            DailyPlanMigrationJournalEntry.State.STAGED ->
                next.state == DailyPlanMigrationJournalEntry.State.STAGED ||
                    next.state == DailyPlanMigrationJournalEntry.State.VERIFIED ||
                    next.state == DailyPlanMigrationJournalEntry.State.ROLLED_BACK
            DailyPlanMigrationJournalEntry.State.VERIFIED ->
                next.state == DailyPlanMigrationJournalEntry.State.VERIFIED ||
                    next.state == DailyPlanMigrationJournalEntry.State.COMMITTED ||
                    next.state == DailyPlanMigrationJournalEntry.State.ROLLED_BACK
            DailyPlanMigrationJournalEntry.State.COMMITTED ->
                next.state == DailyPlanMigrationJournalEntry.State.COMMITTED
            DailyPlanMigrationJournalEntry.State.ROLLED_BACK ->
                next.state == DailyPlanMigrationJournalEntry.State.ROLLED_BACK
        }
        require(allowed) { "Invalid migration journal state transition." }
        if (next.state != DailyPlanMigrationJournalEntry.State.ROLLED_BACK &&
            current.stagedFingerprint != null
        ) {
            require(next.stagedFingerprint == current.stagedFingerprint) {
                "A staged fingerprint cannot change during a migration attempt."
            }
        }
    }

    private fun encode(entry: DailyPlanMigrationJournalEntry) = JSONObject().apply {
        put("recordSchemaVersion", RECORD_SCHEMA_VERSION)
        put("migrationId", entry.migrationId)
        put("date", entry.date.toString())
        put("sourceFingerprint", entry.sourceFingerprint)
        put("migrationSchemaVersion", entry.schemaVersion)
        put("attemptNumber", entry.attemptNumber)
        put("state", entry.state.name)
        put("stagedFingerprint", entry.stagedFingerprint)
    }

    private fun decode(json: JSONObject): DailyPlanMigrationJournalEntry {
        require(json.getInt("recordSchemaVersion") == RECORD_SCHEMA_VERSION) {
            "Unsupported migration journal record schema"
        }
        val staged = json.optString("stagedFingerprint")
            .takeIf { it.isNotBlank() && it != "null" }
        return DailyPlanMigrationJournalEntry(
            migrationId = json.getString("migrationId"),
            date = LocalDate.parse(json.getString("date")),
            sourceFingerprint = json.getString("sourceFingerprint"),
            schemaVersion = json.getInt("migrationSchemaVersion"),
            attemptNumber = json.getInt("attemptNumber"),
            state = DailyPlanMigrationJournalEntry.State.valueOf(json.getString("state")),
            stagedFingerprint = staged
        )
    }

    private fun recordKey(migrationId: String) = "$RECORD_PREFIX$migrationId"

    private companion object {
        const val PREFERENCES_NAME = "azkar_daily_plan_migration_journal_v1"
        const val RECORD_PREFIX = "migration_"
        const val RECORD_SCHEMA_VERSION = 2
        const val DEFAULT_MIGRATION_SCHEMA = 1
    }
}
