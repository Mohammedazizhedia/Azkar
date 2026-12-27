package ai.bfb.azkar.data.counter

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** Durable, replay-safe daily counter aggregation keyed by the app's operational date. */
class OperationalDayCounterAggregateRepository(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE applied_counter_events (event_id TEXT PRIMARY KEY NOT NULL, operational_date TEXT NOT NULL, delta INTEGER NOT NULL)"
        )
        db.execSQL(
            "CREATE TABLE operational_day_totals (operational_date TEXT PRIMARY KEY NOT NULL, total INTEGER NOT NULL CHECK(total >= 0))"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Future schema changes must preserve both the event ledger and accumulated totals.
    }

    @Synchronized
    fun apply(eventId: String, operationalDate: String, delta: Int): Int {
        require(eventId.isNotBlank()) { "eventId must not be blank" }
        require(operationalDate.isNotBlank()) { "operationalDate must not be blank" }
        require(delta == -1 || delta == 1) { "delta must be -1 or 1" }
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.rawQuery(
                "SELECT operational_date FROM applied_counter_events WHERE event_id = ? LIMIT 1",
                arrayOf(eventId)
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    val originalDate = cursor.getString(0)
                    val current = loadDailyTotal(db, originalDate)
                    db.setTransactionSuccessful()
                    return current
                }
            }
            val current = loadDailyTotal(db, operationalDate)
            val next = (current + delta).coerceAtLeast(0)
            db.insertOrThrow(
                "applied_counter_events",
                null,
                ContentValues().apply {
                    put("event_id", eventId)
                    put("operational_date", operationalDate)
                    put("delta", delta)
                }
            )
            db.insertWithOnConflict(
                "operational_day_totals",
                null,
                ContentValues().apply {
                    put("operational_date", operationalDate)
                    put("total", next)
                },
                SQLiteDatabase.CONFLICT_REPLACE
            )
            db.setTransactionSuccessful()
            return next
        } finally {
            db.endTransaction()
        }
    }

    @Synchronized
    fun loadDailyTotal(operationalDate: String): Int = loadDailyTotal(readableDatabase, operationalDate)

    private fun loadDailyTotal(db: SQLiteDatabase, operationalDate: String): Int =
        db.rawQuery(
            "SELECT total FROM operational_day_totals WHERE operational_date = ? LIMIT 1",
            arrayOf(operationalDate)
        ).use { cursor -> if (cursor.moveToFirst()) cursor.getInt(0).coerceAtLeast(0) else 0 }

    companion object {
        const val DATABASE_NAME = "azkar_operational_day_counters.db"
        private const val DATABASE_VERSION = 1
    }
}