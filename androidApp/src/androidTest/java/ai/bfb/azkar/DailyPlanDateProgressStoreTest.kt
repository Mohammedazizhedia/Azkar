package ai.bfb.azkar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.data.dailyplan.DailyPlanDateProgressStore
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureSnapshot
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.data.dailyplan.ProjectedQuranPageProgress
import ai.bfb.azkar.domain.dailyplan.LegacyDailyPlanTaskProgress
import ai.bfb.azkar.domain.dailyplan.LegacyQuranPageProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanDateProgressStoreTest {
    @Test fun quranPageProgressRoundTripsPerDateWithoutCrossDateMutation() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_date_progress_v1", Context.MODE_PRIVATE)
        val dateA = LocalDate.of(2098, 4, 11)
        val dateB = dateA.plusDays(1)
        val oldA = prefs.getString(dateA.toString(), null)
        val oldB = prefs.getString(dateB.toString(), null)
        try {
            val store = DailyPlanDateProgressStore(context)
            val progress = listOf(LegacyQuranPageProgress("quran-task", 10, 14, setOf(10, 12, 14)))
            store.saveQuranPageProgress(dateA, progress)
            assertEquals(progress, DailyPlanDateProgressStore(context).loadQuranPageProgress(dateA))
            assertTrue(store.loadQuranPageProgress(dateB).isEmpty())
        } finally {
            restore(prefs, dateA.toString(), oldA)
            restore(prefs, dateB.toString(), oldB)
        }
    }

    @Test fun corruptProgressIsNotSilentlyReplaced() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_date_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2098, 5, 17)
        val original = prefs.getString(date.toString(), null)
        val corrupt = """{"schemaVersion":999,"quranPageProgress":[]}"""
        try {
            prefs.edit().putString(date.toString(), corrupt).commit()
            val store = DailyPlanDateProgressStore(context)
            var failed = false
            try { store.loadQuranPageProgress(date) } catch (_: IllegalStateException) { failed = true }
            assertTrue(failed)
            assertEquals(corrupt, store.rawDate(date))
        } finally {
            restore(prefs, date.toString(), original)
        }
    }


    @Test fun v2ExactProgressMutationsAreIdempotentDateScopedAndPreserveQuranLedger() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_date_progress_v1", Context.MODE_PRIVATE)
        val dateA = LocalDate.of(2096, 2, 10)
        val dateB = dateA.plusDays(1)
        val keys = listOf(dateA.toString(), dateB.toString())
        val originals = keys.associateWith { prefs.getString(it, null) }
        try {
            val store = DailyPlanDateProgressStore(context)
            val quran = listOf(LegacyQuranPageProgress("quran-1", 1, 5, setOf(1, 3)))
            store.saveQuranPageProgress(dateA, quran)

            store.setDhikrMemberCompleted(dateA, "group-1", "dhikr-a", true)
            store.setDhikrMemberCompleted(dateA, "group-1", "dhikr-a", true)
            assertEquals(setOf("dhikr-a"), store.loadTaskProgress(dateA)["group-1"]?.completedDhikrIds)
            assertEquals(quran, store.loadQuranPageProgress(dateA))

            store.setTaskCompleted(dateA, "group-1", true)
            store.setDhikrMemberCompleted(dateA, "group-1", "dhikr-b", true)
            assertTrue(store.loadTaskProgress(dateA)["group-1"]?.taskCompleted == true)

            store.setDhikrMemberCompleted(dateA, "group-1", "dhikr-a", false)
            val undone = store.loadTaskProgress(dateA).getValue("group-1")
            assertTrue(!undone.taskCompleted)
            assertEquals(setOf("dhikr-b"), undone.completedDhikrIds)

            store.setTaskCompleted(dateB, "group-1", true)
            assertEquals(setOf("dhikr-b"), store.loadTaskProgress(dateA).getValue("group-1").completedDhikrIds)
            assertTrue(store.loadTaskProgress(dateB).getValue("group-1").taskCompleted)
        } finally {
            keys.forEach { key ->
                val value = originals[key]
                if (value == null) prefs.edit().remove(key).commit() else prefs.edit().putString(key, value).commit()
            }
        }
    }


    @Test fun sameCanonicalDhikrInDifferentProjectionPlacementsKeepsProgressIndependent() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_date_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2096, 6, 18)
        val placementA = "projection:morning:shared-dhikr"
        val placementB = "projection:evening:shared-dhikr"
        val original = prefs.getString(date.toString(), null)
        try {
            val store = DailyPlanDateProgressStore(context)

            // The same canonical catalogue Dhikr may appear in more than one placement.
            // Completion belongs to the projected placement, not to the catalogue ID alone.
            store.setDhikrMemberCompleted(date, placementA, "shared-dhikr", true)
            assertEquals(setOf("shared-dhikr"), store.loadTaskProgress(date).getValue(placementA).completedDhikrIds)
            assertTrue(store.loadTaskProgress(date)[placementB]?.completedDhikrIds.orEmpty().isEmpty())

            store.setDhikrMemberCompleted(date, placementB, "shared-dhikr", true)
            store.setTaskCompleted(date, placementA, true)
            store.setDhikrMemberCompleted(date, placementA, "shared-dhikr", false)

            val progress = store.loadTaskProgress(date)
            assertTrue(progress.getValue(placementA).completedDhikrIds.isEmpty())
            assertTrue(!progress.getValue(placementA).taskCompleted)
            assertEquals(setOf("shared-dhikr"), progress.getValue(placementB).completedDhikrIds)
        } finally {
            restore(prefs, date.toString(), original)
        }
    }

    @Test fun projectedQuranProgressIsIndependentForRepeatedPlacementsAndPreservesLegacyLedgers() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_date_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2096, 7, 19)
        val original = prefs.getString(date.toString(), null)
        try {
            val store = DailyPlanDateProgressStore(context)
            val legacyQuran = listOf(LegacyQuranPageProgress("legacy-quran", 2, 4, setOf(2)))
            val legacyTasks = mapOf("legacy-task" to LegacyDailyPlanTaskProgress(true, setOf("legacy-dhikr")))
            store.saveQuranPageProgress(date, legacyQuran)
            store.saveTaskProgress(date, legacyTasks)

            val morning = store.recordProjectedQuranPage(
                date, "routine:morning-quran", "same-quran-item", 10, 10, 11
            )
            assertEquals(setOf(10), morning.visitedPages)
            assertTrue(!morning.isComplete)

            val evening = store.recordProjectedQuranPage(
                date, "routine:evening-quran", "same-quran-item", 11, 10, 11
            )
            assertEquals(setOf(11), evening.visitedPages)
            assertTrue(!evening.isComplete)

            val morningComplete = store.recordProjectedQuranPage(
                date, "routine:morning-quran", "same-quran-item", 11, 10, 11
            )
            assertEquals(setOf(10, 11), morningComplete.visitedPages)
            assertTrue(morningComplete.isComplete)
            assertEquals(setOf(11), store.loadProjectedQuranPageProgress(date)
                .getValue("routine:evening-quran").visitedPages)
            assertEquals(legacyQuran, store.loadQuranPageProgress(date))
            assertEquals(legacyTasks, store.loadTaskProgress(date))

            val before = store.rawDate(date)
            assertTrue(runCatching {
                store.recordProjectedQuranPage(
                    date, "routine:morning-quran", "different-source", 10, 10, 11
                )
            }.isFailure)
            assertEquals(before, store.rawDate(date))
        } finally {
            restore(prefs, date.toString(), original)
        }
    }

    @Test fun schemaTwoProgressUpgradesOnWriteWithoutLosingLegacyData() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_date_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2096, 8, 20)
        val original = prefs.getString(date.toString(), null)
        val schemaTwo = """{"schemaVersion":2,"date":"$date","quranPageProgress":[{"taskId":"legacy-quran","firstPage":1,"lastPage":2,"visitedPages":[1]}],"taskProgress":[{"taskId":"legacy-task","taskCompleted":true,"completedDhikrIds":["d1"]}]}"""
        try {
            prefs.edit().putString(date.toString(), schemaTwo).commit()
            val store = DailyPlanDateProgressStore(context)
            assertEquals(listOf(LegacyQuranPageProgress("legacy-quran", 1, 2, setOf(1))), store.loadQuranPageProgress(date))
            assertEquals(mapOf("legacy-task" to LegacyDailyPlanTaskProgress(true, setOf("d1"))), store.loadTaskProgress(date))

            store.recordProjectedQuranPage(date, "routine:quran", "source-quran", 2, 1, 2)

            val upgraded = org.json.JSONObject(requireNotNull(store.rawDate(date)))
            assertEquals(4, upgraded.getInt("schemaVersion"))
            assertEquals(listOf(LegacyQuranPageProgress("legacy-quran", 1, 2, setOf(1))), store.loadQuranPageProgress(date))
            assertEquals(mapOf("legacy-task" to LegacyDailyPlanTaskProgress(true, setOf("d1"))), store.loadTaskProgress(date))
            assertEquals(setOf(2), store.loadProjectedQuranPageProgress(date).getValue("routine:quran").visitedPages)
        } finally {
            restore(prefs, date.toString(), original)
        }
    }

    @Test fun closedDateRejectsEveryV2ProgressMutationWithoutChangingStoredLedger() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val progressPreferences = context.getSharedPreferences("azkar_daily_plan_date_progress_v1", Context.MODE_PRIVATE)
        val closurePreferences = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val date = LocalDate.now().plusDays(8_500)
        val progressKey = date.toString()
        val closureKey = "closed_$date"
        val originalProgress = progressPreferences.getString(progressKey, null)
        val originalClosure = closurePreferences.getString(closureKey, null)
        try {
            val store = DailyPlanDateProgressStore(context)
            store.saveQuranPageProgress(date, listOf(LegacyQuranPageProgress("quran", 1, 3, setOf(1))))
            store.saveTaskProgress(date, mapOf("routine:adhkar" to LegacyDailyPlanTaskProgress(false, setOf("dhikr-1"))))
            store.recordProjectedQuranPage(date, "routine:quran", "quran-item", 1, 1, 3)
            val beforeClosure = store.rawDate(date)
            DailyPlanClosureStore(context).close(
                DailyPlanClosureSnapshot(
                    date = date,
                    timezoneId = "UTC",
                    closedAtEpochMillis = 1_900_000_000_000,
                    planJson = "[]",
                    axisScores = emptyList(),
                    overallScore = 0.0,
                    recordedItemCount = 0,
                    totalItemCount = 0
                )
            )

            assertTrue(runCatching { store.setTaskCompleted(date, "routine:adhkar", true) }.isFailure)
            assertTrue(runCatching { store.setTaskProgress(date, "prayer-goal", 1, 2) }.isFailure)
            assertTrue(runCatching { store.setDhikrMemberCompleted(date, "routine:adhkar", "dhikr-2", true) }.isFailure)
            assertTrue(runCatching { store.saveQuranPageProgress(date, emptyList()) }.isFailure)
            assertTrue(runCatching { store.saveTaskProgress(date, emptyMap()) }.isFailure)
            assertTrue(runCatching {
                store.recordProjectedQuranPage(date, "routine:quran", "quran-item", 2, 1, 3)
            }.isFailure)
            assertEquals(beforeClosure, store.rawDate(date))
            assertEquals(setOf(1), store.loadProjectedQuranPageProgress(date).getValue("routine:quran").visitedPages)
            assertEquals(setOf("dhikr-1"), store.loadTaskProgress(date).getValue("routine:adhkar").completedDhikrIds)
            assertEquals(listOf(LegacyQuranPageProgress("quran", 1, 3, setOf(1))), store.loadQuranPageProgress(date))
        } finally {
            val progressEditor = progressPreferences.edit()
            if (originalProgress == null) progressEditor.remove(progressKey) else progressEditor.putString(progressKey, originalProgress)
            progressEditor.commit()
            val closureEditor = closurePreferences.edit()
            if (originalClosure == null) closureEditor.remove(closureKey) else closureEditor.putString(closureKey, originalClosure)
            closureEditor.commit()
        }
    }

    @Test fun numericPrayerGoalProgressIsBoundedDateScopedAndDerivesCompletion() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_date_progress_v1", Context.MODE_PRIVATE)
        val dateA = LocalDate.of(2098, 9, 3)
        val dateB = dateA.plusDays(1)
        val keys = listOf(dateA.toString(), dateB.toString())
        val originals = keys.associateWith { prefs.getString(it, null) }
        try {
            val store = DailyPlanDateProgressStore(context)
            val partial = store.setTaskProgress(dateA, "prayer-goal", 3, 8)
            assertEquals(3, partial.completedUnits)
            assertTrue(!partial.taskCompleted)
            assertEquals(3, store.loadTaskProgress(dateA).getValue("prayer-goal").completedUnits)
            val complete = store.setTaskProgress(dateA, "prayer-goal", 8, 8)
            assertTrue(complete.taskCompleted)
            assertEquals(8, complete.completedUnits)
            assertEquals(0, store.loadTaskProgress(dateB)["prayer-goal"]?.completedUnits ?: 0)
            assertTrue(runCatching { store.setTaskProgress(dateA, "prayer-goal", 9, 8) }.isFailure)
            assertTrue(runCatching { store.setTaskProgress(dateA, "prayer-goal", -1, 8) }.isFailure)
            assertTrue(runCatching { store.setTaskProgress(dateA, "prayer-goal", 0, 0) }.isFailure)
            assertEquals(8, store.loadTaskProgress(dateA).getValue("prayer-goal").completedUnits)
        } finally {
            keys.forEach { key -> restore(prefs, key, originals[key]) }
        }
    }

    private fun restore(prefs: android.content.SharedPreferences, key: String, value: String?) {
        val editor = prefs.edit()
        if (value == null) editor.remove(key) else editor.putString(key, value)
        editor.commit()
    }

    @Test fun schemaTwoMigrationStageRetryRemainsIdempotentAfterSchemaUpgrade() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_date_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2097, 10, 21)
        val migrationId = "c".repeat(64)
        val key = "migration_stage_progress_${migrationId}_${date}"
        val original = prefs.getString(key, null)
        val quran = listOf(LegacyQuranPageProgress("legacy-quran", 4, 6, setOf(4, 6)))
        val tasks = mapOf("legacy-task" to LegacyDailyPlanTaskProgress(true, setOf("d1")))
        val schemaTwo = """{"schemaVersion":2,"date":"$date","quranPageProgress":[{"taskId":"legacy-quran","firstPage":4,"lastPage":6,"visitedPages":[4,6]}],"taskProgress":[{"taskId":"legacy-task","taskCompleted":true,"completedDhikrIds":["d1"]}]}"""
        try {
            prefs.edit().putString(key, schemaTwo).commit()
            val store = DailyPlanDateProgressStore(context)
            store.stageMigrationProgress(migrationId, date, quran, tasks)
            assertEquals(schemaTwo, prefs.getString(key, null))
            val loaded = requireNotNull(store.loadStagedMigrationProgressSnapshot(migrationId, date))
            assertEquals(quran, loaded.quranPageProgress)
            assertEquals(tasks, loaded.taskProgress)
            assertTrue(loaded.projectedQuranPageProgress.isEmpty())
        } finally {
            restore(prefs, key, original)
        }
    }

    @Test fun migrationProgressIsIsolatedRetrySafeAndRemovable() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_date_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2097, 9, 20)
        val migrationId = "b".repeat(64)
        val key = "migration_stage_progress_${migrationId}_${date}"
        val original = prefs.getString(key, null)
        val liveOriginal = prefs.getString(date.toString(), null)
        val quran = listOf(LegacyQuranPageProgress("q1", 4, 8, setOf(4, 6)))
        val tasks = mapOf("task-1" to LegacyDailyPlanTaskProgress(true, setOf("d1")))
        try {
            val store = DailyPlanDateProgressStore(context)
            store.stageMigrationProgress(migrationId, date, quran, tasks)
            store.stageMigrationProgress(migrationId, date, quran, tasks)
            val staged = DailyPlanDateProgressStore(context).loadStagedMigrationProgressSnapshot(migrationId, date)
            assertEquals(quran, staged?.quranPageProgress)
            assertEquals(tasks, staged?.taskProgress)
            assertEquals(tasks, DailyPlanDateProgressStore(context).loadStagedMigrationProgress(migrationId, date))
            assertEquals(liveOriginal, store.rawDate(date))
            assertTrue(store.loadQuranPageProgress(date).isEmpty())
            assertTrue(store.loadTaskProgress(date).isEmpty())
            var changedPayloadRejected = false
            try {
                store.stageMigrationProgress(migrationId, date, quran, tasks + ("task-2" to LegacyDailyPlanTaskProgress()))
            } catch (_: IllegalStateException) {
                changedPayloadRejected = true
            }
            assertTrue(changedPayloadRejected)
            store.removeStagedMigrationProgress(migrationId, date)
            assertEquals(null, store.loadStagedMigrationProgress(migrationId, date))
        } finally {
            val editor = prefs.edit()
            if (original == null) editor.remove(key) else editor.putString(key, original)
            editor.commit()
        }
    }
}
