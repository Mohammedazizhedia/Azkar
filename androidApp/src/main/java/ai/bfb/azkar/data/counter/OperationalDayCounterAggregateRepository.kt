package ai.bfb.azkar.data.counter

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class CounterAggregateSnapshot(
    val dailyTotal: Int,
    val canonicalLifetimeTotal: Int,
    val appWideLifetimeTotal: Long
)

/** Durable, replay-safe daily and lifetime counter aggregates in one SQLite transaction. */
class OperationalDayCounterAggregateRepository(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE applied_counter_events (event_id TEXT PRIMARY KEY NOT NULL, placement_id TEXT NOT NULL, canonical_id TEXT NOT NULL, operational_date TEXT NOT NULL, delta INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE operational_day_totals (operational_date TEXT PRIMARY KEY NOT NULL, total INTEGER NOT NULL CHECK(total >= 0))")
        db.execSQL("CREATE TABLE canonical_lifetime_totals (canonical_id TEXT PRIMARY KEY NOT NULL, total INTEGER NOT NULL CHECK(total >= 0))")
        db.execSQL("CREATE TABLE app_lifetime_total (singleton_id INTEGER PRIMARY KEY NOT NULL CHECK(singleton_id = 1), total INTEGER NOT NULL CHECK(total >= 0))")
        db.execSQL("CREATE TABLE counter_aggregate_metadata (meta_key TEXT PRIMARY KEY NOT NULL, meta_value TEXT NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE applied_counter_events ADD COLUMN placement_id TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE applied_counter_events ADD COLUMN canonical_id TEXT NOT NULL DEFAULT ''")
            db.execSQL("CREATE TABLE IF NOT EXISTS canonical_lifetime_totals (canonical_id TEXT PRIMARY KEY NOT NULL, total INTEGER NOT NULL CHECK(total >= 0))")
            db.execSQL("CREATE TABLE IF NOT EXISTS app_lifetime_total (singleton_id INTEGER PRIMARY KEY NOT NULL CHECK(singleton_id = 1), total INTEGER NOT NULL CHECK(total >= 0))")
            db.execSQL("CREATE TABLE IF NOT EXISTS counter_aggregate_metadata (meta_key TEXT PRIMARY KEY NOT NULL, meta_value TEXT NOT NULL)")
        }
    }

    @Synchronized
    fun migrateLegacyLifetimeTotals(legacyTotals: Map<String, Int>): CounterAggregateSnapshot {
        val db = writableDatabase
        db.beginTransaction()
        try {
            ensureLegacyTotalsMigrated(db, legacyTotals)
            db.setTransactionSuccessful()
            return snapshot(db, "", "")
        } finally {
            db.endTransaction()
        }
    }

    @Synchronized
    fun apply(
        eventId: String,
        placementId: String,
        canonicalId: String,
        operationalDate: String,
        delta: Int,
        legacyLifetimeTotals: Map<String, Int>
    ): CounterAggregateSnapshot {
        require(eventId.isNotBlank()) { "eventId must not be blank" }
        require(placementId.isNotBlank()) { "placementId must not be blank" }
        require(canonicalId.isNotBlank()) { "canonicalId must not be blank" }
        require(operationalDate.isNotBlank()) { "operationalDate must not be blank" }
        require(delta == -1 || delta == 1) { "delta must be -1 or 1" }
        val db = writableDatabase
        db.beginTransaction()
        try {
            ensureLegacyTotalsMigrated(db, legacyLifetimeTotals)
            db.rawQuery(
                "SELECT operational_date, canonical_id FROM applied_counter_events WHERE event_id = ? LIMIT 1",
                arrayOf(eventId)
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    val originalDate = cursor.getString(0)
                    val originalCanonical = cursor.getString(1)
                    val result = snapshot(db, originalDate, originalCanonical)
                    db.setTransactionSuccessful()
                    return result
                }
            }
            val hasResolvedOperationalDate = operationalDate != UNRESOLVED_OPERATIONAL_DATE
            val daily = if (hasResolvedOperationalDate) {
                (readInt(db, "operational_day_totals", "operational_date", operationalDate) + delta).coerceAtLeast(0)
            } else 0
            val canonical = (readInt(db, "canonical_lifetime_totals", "canonical_id", canonicalId) + delta).coerceAtLeast(0)
            val appWide = (readAppLifetimeTotal(db) + delta).coerceAtLeast(0L)
            db.insertOrThrow("applied_counter_events", null, ContentValues().apply {
                put("event_id", eventId); put("placement_id", placementId); put("canonical_id", canonicalId)
                put("operational_date", operationalDate); put("delta", delta)
            })
            if (hasResolvedOperationalDate) {
                upsert(db, "operational_day_totals", "operational_date", operationalDate, daily)
            }
            upsert(db, "canonical_lifetime_totals", "canonical_id", canonicalId, canonical)
            upsertAppLifetimeTotal(db, appWide)
            db.setTransactionSuccessful()
            return CounterAggregateSnapshot(daily, canonical, appWide)
        } finally {
            db.endTransaction()
        }
    }

    @Synchronized
    fun ensureCanonicalTotalAtLeast(
        canonicalId: String,
        minimum: Int,
        legacyLifetimeTotals: Map<String, Int>
    ): CounterAggregateSnapshot {
        require(canonicalId.isNotBlank())
        require(minimum >= 0)
        val db = writableDatabase
        db.beginTransaction()
        try {
            ensureLegacyTotalsMigrated(db, legacyLifetimeTotals)
            val current = readInt(db, "canonical_lifetime_totals", "canonical_id", canonicalId)
            val next = maxOf(current, minimum)
            val appWide = (readAppLifetimeTotal(db) + (next - current)).coerceAtLeast(0L)
            upsert(db, "canonical_lifetime_totals", "canonical_id", canonicalId, next)
            upsertAppLifetimeTotal(db, appWide)
            db.setTransactionSuccessful()
            return CounterAggregateSnapshot(0, next, appWide)
        } finally {
            db.endTransaction()
        }
    }

    @Synchronized fun loadDailyTotal(operationalDate: String): Int =
        readInt(readableDatabase, "operational_day_totals", "operational_date", operationalDate)

    @Synchronized
    fun loadDailyTotals(fromOperationalDate: String, toOperationalDate: String): Map<String, Int> {
        require(fromOperationalDate.isNotBlank() && toOperationalDate.isNotBlank())
        require(fromOperationalDate <= toOperationalDate)
        val totals = linkedMapOf<String, Int>()
        readableDatabase.rawQuery(
            "SELECT operational_date, total FROM operational_day_totals WHERE operational_date >= ? AND operational_date <= ? ORDER BY operational_date ASC",
            arrayOf(fromOperationalDate, toOperationalDate)
        ).use { cursor ->
            while (cursor.moveToNext()) totals[cursor.getString(0)] = cursor.getInt(1)
        }
        return totals
    }

    @Synchronized fun loadCanonicalLifetimeTotal(canonicalId: String): Int =
        readInt(readableDatabase, "canonical_lifetime_totals", "canonical_id", canonicalId)

    @Synchronized fun loadAppWideLifetimeTotal(): Long = readAppLifetimeTotal(readableDatabase)

    private fun ensureLegacyTotalsMigrated(db: SQLiteDatabase, legacyTotals: Map<String, Int>) {
        val migrated = db.rawQuery("SELECT meta_value FROM counter_aggregate_metadata WHERE meta_key = ? LIMIT 1", arrayOf(LEGACY_MIGRATION_KEY)).use {
            it.moveToFirst() && it.getString(0) == "1"
        }
        if (migrated) return
        var total = 0L
        legacyTotals.forEach { (canonicalId, legacyTotal) ->
            if (canonicalId.isNotBlank()) {
                val current = readInt(db, "canonical_lifetime_totals", "canonical_id", canonicalId)
                val next = maxOf(current, legacyTotal.coerceAtLeast(0))
                upsert(db, "canonical_lifetime_totals", "canonical_id", canonicalId, next)
                total += next.toLong()
            }
        }
        val existingAppTotal = readAppLifetimeTotal(db)
        upsertAppLifetimeTotal(db, maxOf(existingAppTotal, total))
        db.insertWithOnConflict("counter_aggregate_metadata", null, ContentValues().apply {
            put("meta_key", LEGACY_MIGRATION_KEY); put("meta_value", "1")
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    private fun snapshot(db: SQLiteDatabase, operationalDate: String, canonicalId: String) = CounterAggregateSnapshot(
        dailyTotal = if (operationalDate.isBlank() || operationalDate == UNRESOLVED_OPERATIONAL_DATE) 0 else readInt(db, "operational_day_totals", "operational_date", operationalDate),
        canonicalLifetimeTotal = if (canonicalId.isBlank()) 0 else readInt(db, "canonical_lifetime_totals", "canonical_id", canonicalId),
        appWideLifetimeTotal = readAppLifetimeTotal(db)
    )

    private fun readInt(db: SQLiteDatabase, table: String, keyColumn: String, key: String): Int =
        db.rawQuery("SELECT total FROM $table WHERE $keyColumn = ? LIMIT 1", arrayOf(key)).use {
            if (it.moveToFirst()) it.getInt(0).coerceAtLeast(0) else 0
        }

    private fun upsert(db: SQLiteDatabase, table: String, keyColumn: String, key: String, total: Int) {
        val values = ContentValues().apply { put(keyColumn, key); put("total", total.coerceAtLeast(0)) }
        check(db.insertWithOnConflict(table, null, values, SQLiteDatabase.CONFLICT_REPLACE) != -1L)
    }

    private fun readAppLifetimeTotal(db: SQLiteDatabase): Long = db.rawQuery(
        "SELECT total FROM app_lifetime_total WHERE singleton_id = 1 LIMIT 1", null
    ).use { if (it.moveToFirst()) it.getLong(0).coerceAtLeast(0L) else 0L }

    private fun upsertAppLifetimeTotal(db: SQLiteDatabase, total: Long) {
        check(db.insertWithOnConflict("app_lifetime_total", null, ContentValues().apply {
            put("singleton_id", 1); put("total", total.coerceAtLeast(0L))
        }, SQLiteDatabase.CONFLICT_REPLACE) != -1L)
    }

    companion object {
        const val DATABASE_NAME = "azkar_operational_day_counters.db"
        const val UNRESOLVED_OPERATIONAL_DATE = "__unresolved_operational_date__"
        private const val DATABASE_VERSION = 2
        private const val LEGACY_MIGRATION_KEY = "legacy_canonical_lifetime_totals_migrated_v1"
    }
}