package ai.bfb.azkar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.data.dailyplan.DailyPlanMigrationJournalStore
import ai.bfb.azkar.domain.dailyplan.DailyPlanMigrationJournalEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanMigrationJournalStoreTest {
    @Test fun journalPersistsAcrossInstancesAndAllowsOnlyForwardTransitions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_migration_journal_v1", Context.MODE_PRIVATE)
        val original = prefs.all
        val source = "a".repeat(64)
        val staged = "b".repeat(64)
        val date = LocalDate.of(2026, 12, 20)
        try {
            val firstStore = DailyPlanMigrationJournalStore(context)
            val prepared = firstStore.prepare(date, source)
            assertEquals(DailyPlanMigrationJournalEntry.State.PREPARED, prepared.state)
            assertEquals(prepared, DailyPlanMigrationJournalStore(context).load(prepared.migrationId))

            val stagedEntry = prepared.stage(source, staged)
            firstStore.save(stagedEntry)
            val verified = DailyPlanMigrationJournalStore(context).load(prepared.migrationId)!!
                .verify(source, staged)
            firstStore.save(verified)
            val committed = DailyPlanMigrationJournalStore(context).load(prepared.migrationId)!!
                .commit(source, staged)
            firstStore.save(committed)
            assertEquals(committed, DailyPlanMigrationJournalStore(context).load(prepared.migrationId))

            var regressionRejected = false
            try { firstStore.save(prepared) } catch (_: IllegalArgumentException) { regressionRejected = true }
            assertTrue(regressionRejected)
        } finally {
            prefs.edit().clear().commit()
            val editor = prefs.edit()
            original.forEach { (key, value) ->
                when (value) {
                    is String -> editor.putString(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Float -> editor.putFloat(key, value)
                    is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
                }
            }
            editor.commit()
        }
    }

    @Test fun verifiedLookupRequiresExactDateFingerprintAndTerminallyReadableState() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_migration_journal_v1", Context.MODE_PRIVATE)
        val original = prefs.all
        val date = LocalDate.of(2026, 12, 23)
        val source = "e".repeat(64)
        val otherSource = "f".repeat(64)
        try {
            val store = DailyPlanMigrationJournalStore(context)
            val prepared = store.prepare(date, source)
            assertNull(store.latestVerifiedForDate(date, source))
            val staged = prepared.stage(source, "1".repeat(64))
            store.save(staged)
            assertNull(store.latestVerifiedForDate(date, source))
            val verified = staged.verify(source, "1".repeat(64))
            store.save(verified)

            assertEquals(verified, store.latestVerifiedForDate(date, source))
            assertNull(store.latestVerifiedForDate(date.plusDays(1), source))
            assertNull(store.latestVerifiedForDate(date, otherSource))

            val committed = verified.commit(source, "1".repeat(64))
            store.save(committed)
            assertEquals(committed, store.latestVerifiedForDate(date, source))
        } finally {
            prefs.edit().clear().commit()
            val editor = prefs.edit()
            original.forEach { (key, value) ->
                when (value) {
                    is String -> editor.putString(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Float -> editor.putFloat(key, value)
                    is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
                }
            }
            editor.commit()
        }
    }

    @Test fun corruptOrNewerJournalRecordIsPreservedAndNeverOverwritten() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_migration_journal_v1", Context.MODE_PRIVATE)
        val source = "c".repeat(64)
        val prepared = DailyPlanMigrationJournalEntry.prepare(LocalDate.of(2026, 12, 21), source)
        val key = "migration_${prepared.migrationId}"
        val original = prefs.getString(key, null)
        val corrupt = """{"recordSchemaVersion":99,"migrationId":"${prepared.migrationId}"}"""
        try {
            prefs.edit().putString(key, corrupt).commit()
            val store = DailyPlanMigrationJournalStore(context)
            var readFailed = false
            try { store.load(prepared.migrationId) } catch (_: IllegalStateException) { readFailed = true }
            assertTrue(readFailed)
            var writeFailed = false
            try { store.save(prepared) } catch (_: IllegalStateException) { writeFailed = true }
            assertTrue(writeFailed)
            assertEquals(corrupt, store.rawRecord(prepared.migrationId))
        } finally {
            if (original == null) prefs.edit().remove(key).commit()
            else prefs.edit().putString(key, original).commit()
        }
    }
    @Test fun rollbackCreatesANewDurableAttemptWithoutReusingTheOldRecord() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_migration_journal_v1", Context.MODE_PRIVATE)
        val original = prefs.all
        val date = LocalDate.of(2026, 12, 22)
        val source = "d".repeat(64)
        try {
            val store = DailyPlanMigrationJournalStore(context)
            val first = store.prepare(date, source)
            val rolledBack = first.rollback(source)
            store.save(rolledBack)

            val retry = DailyPlanMigrationJournalStore(context).prepare(date, source)
            assertEquals(2, retry.attemptNumber)
            assertTrue(retry.migrationId != first.migrationId)
            assertEquals(DailyPlanMigrationJournalEntry.State.ROLLED_BACK, store.load(first.migrationId)?.state)
            assertEquals(DailyPlanMigrationJournalEntry.State.PREPARED, store.load(retry.migrationId)?.state)
            assertEquals(retry, store.prepare(date, source))
        } finally {
            prefs.edit().clear().commit()
            val editor = prefs.edit()
            original.forEach { (key, value) ->
                when (value) {
                    is String -> editor.putString(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Float -> editor.putFloat(key, value)
                    is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
                }
            }
            editor.commit()
        }
    }

}
