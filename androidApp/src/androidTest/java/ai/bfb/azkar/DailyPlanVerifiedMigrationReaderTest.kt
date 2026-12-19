package ai.bfb.azkar

import android.content.Context
import android.content.SharedPreferences
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.data.dailyplan.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanVerifiedMigrationReaderTest {
    private val date = LocalDate.of(2099, 3, 14)
    private val plan = """[{"id":"morning","kind":"MORNING","title":"أذكار الصباح","target":2,"completed":true,"dhikrIds":["a","b"],"completedDhikrIds":["a"]}]"""

    @Test fun verifiedStageIsReadOnlyAndReturnsMigratedProjectionAndProgress() {
        val h = harness()
        try {
            h.legacy.edit().putString(date.toString(), plan).commit()
            h.migration.stageAndVerifyAll()

            val beforeLegacy = h.legacy.all
            val beforeRules = h.rules.all
            val beforeProgress = h.progress.all
            val beforeJournal = h.journal.all
            val resolution = h.reader.resolve(date)

            assertTrue(resolution is DailyPlanDateResolution.Open)
            val open = resolution as DailyPlanDateResolution.Open
            assertEquals("morning", open.projection.items.single().item.id)
            assertEquals(true, open.progress.taskProgress.getValue("morning").taskCompleted)
            assertEquals(setOf("a"), open.progress.taskProgress.getValue("morning").completedDhikrIds)
            assertEquals(beforeLegacy, h.legacy.all)
            assertEquals(beforeRules, h.rules.all)
            assertEquals(beforeProgress, h.progress.all)
            assertEquals(beforeJournal, h.journal.all)
        } finally {
            h.clear()
        }
    }

    @Test fun legacyDateWithoutVerifiedJournalFallsBackToV1() {
        val h = harness()
        try {
            h.legacy.edit().putString(date.toString(), plan).commit()
            val resolution = h.reader.resolve(date)
            assertTrue(resolution is DailyPlanDateResolution.LegacyFallback)
            assertTrue((resolution as DailyPlanDateResolution.LegacyFallback).reason.isNotBlank())
            assertTrue(h.legacy.getString(date.toString(), null) == plan)
        } finally {
            h.clear()
        }
    }

    private data class Harness(
        val legacy: SharedPreferences,
        val prayer: SharedPreferences,
        val closures: SharedPreferences,
        val rules: SharedPreferences,
        val progress: SharedPreferences,
        val journal: SharedPreferences,
        val migration: DailyPlanMigrationCoordinator,
        val reader: DailyPlanVerifiedMigrationReader,
        val allPreferences: List<SharedPreferences>
    ) {
        fun clear() = allPreferences.forEach { it.edit().clear().commit() }
    }

    private fun harness(): Harness {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val legacy = context.getSharedPreferences("test_verified_reader_legacy", Context.MODE_PRIVATE)
        val prayer = context.getSharedPreferences("test_verified_reader_prayer", Context.MODE_PRIVATE)
        val closures = context.getSharedPreferences("test_verified_reader_closures", Context.MODE_PRIVATE)
        val rules = context.getSharedPreferences("test_verified_reader_rules", Context.MODE_PRIVATE)
        val progress = context.getSharedPreferences("test_verified_reader_progress", Context.MODE_PRIVATE)
        val journal = context.getSharedPreferences("test_verified_reader_journal", Context.MODE_PRIVATE)
        val closureStore = DailyPlanClosureStore(context, closures)
        val ruleStore = DailyPlanRuleStore(context, rules)
        val progressStore = DailyPlanDateProgressStore(context, progress, closureStore)
        val journalStore = DailyPlanMigrationJournalStore(context, journal)
        val dryRun = DailyPlanMigrationDryRun(context, legacy, closureStore, prayer, closures)
        val migration = DailyPlanMigrationCoordinator(context, dryRun, ruleStore, progressStore, journalStore)
        val reader = DailyPlanVerifiedMigrationReader(dryRun, ruleStore, progressStore, journalStore, closureStore)
        return Harness(
            legacy, prayer, closures, rules, progress, journal, migration, reader,
            listOf(legacy, prayer, closures, rules, progress, journal)
        )
    }
}
