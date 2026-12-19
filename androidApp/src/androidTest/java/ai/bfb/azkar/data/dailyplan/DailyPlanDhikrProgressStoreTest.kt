package ai.bfb.azkar.data.dailyplan

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanDhikrProgressStoreTest {
    @Test fun progressIsIndependentAcrossDatesAndIgnoresReplayedEvents() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_dhikr_progress_v1", Context.MODE_PRIVATE)
        val dateA = LocalDate.of(2099, 2, 3)
        val dateB = dateA.plusDays(1)
        val keyA = "day_$dateA"
        val keyB = "day_$dateB"
        val oldA = prefs.getString(keyA, null)
        val oldB = prefs.getString(keyB, null)
        try {
            val store = DailyPlanDhikrProgressStore(context)
            assertEquals(1, store.apply(dateA, "dhikr-1", "event-1", DailyPlanDhikrProgressStore.Action.INCREMENT))
            assertEquals(1, store.apply(dateA, "dhikr-1", "event-1", DailyPlanDhikrProgressStore.Action.INCREMENT))
            assertEquals(2, store.apply(dateA, "dhikr-1", "event-2", DailyPlanDhikrProgressStore.Action.INCREMENT))
            assertEquals(0, store.load(dateB).count("dhikr-1"))
            assertEquals(2, DailyPlanDhikrProgressStore(context).load(dateA).count("dhikr-1"))
        } finally {
            restore(prefs, keyA, oldA)
            restore(prefs, keyB, oldB)
        }
    }

    @Test fun decrementAndResetCannotProduceNegativeCounts() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_dhikr_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2099, 3, 4)
        val key = "day_$date"
        val original = prefs.getString(key, null)
        try {
            val store = DailyPlanDhikrProgressStore(context)
            assertEquals(0, store.apply(date, "dhikr-2", "dec-empty", DailyPlanDhikrProgressStore.Action.DECREMENT))
            store.apply(date, "dhikr-2", "inc-1", DailyPlanDhikrProgressStore.Action.INCREMENT)
            store.apply(date, "dhikr-2", "inc-2", DailyPlanDhikrProgressStore.Action.INCREMENT)
            assertEquals(1, store.apply(date, "dhikr-2", "dec-1", DailyPlanDhikrProgressStore.Action.DECREMENT))
            assertEquals(0, store.apply(date, "dhikr-2", "reset-1", DailyPlanDhikrProgressStore.Action.RESET))
            assertEquals(0, store.load(date).count("dhikr-2"))
        } finally {
            restore(prefs, key, original)
        }
    }

    @Test fun closedDateRejectsMutationsAndKeepsItsLedgerUnchanged() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val progressPrefs = context.getSharedPreferences("azkar_daily_plan_dhikr_progress_v1", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2099, 4, 5)
        val progressKey = "day_$date"
        val closureKey = "closed_$date"
        val oldProgress = progressPrefs.getString(progressKey, null)
        val oldClosure = closurePrefs.getString(closureKey, null)
        try {
            val store = DailyPlanDhikrProgressStore(context)
            store.apply(date, "dhikr-3", "before-close", DailyPlanDhikrProgressStore.Action.INCREMENT)
            val before = store.rawDate(date)
            DailyPlanClosureStore(context).close(
                DailyPlanClosureSnapshot(
                    date, "Africa/Cairo", 1_800_000_000_000, "[]",
                    emptyList(), 0.0, 0, 0
                )
            )
            assertFalse(runCatching {
                store.apply(date, "dhikr-3", "after-close", DailyPlanDhikrProgressStore.Action.INCREMENT)
            }.isSuccess)
            assertEquals(before, store.rawDate(date))
            assertTrue(DailyPlanClosureStore(context).isClosed(date))
        } finally {
            restore(progressPrefs, progressKey, oldProgress)
            restore(closurePrefs, closureKey, oldClosure)
        }
    }

    @Test fun exactCountRestoreSupportsCompletionUndoWithoutTouchingGlobalCounter() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_dhikr_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2099, 6, 7)
        val key = "day_$date"
        val original = prefs.getString(key, null)
        try {
            val store = DailyPlanDhikrProgressStore(context)
            store.apply(date, "dhikr-5", "first", DailyPlanDhikrProgressStore.Action.INCREMENT)
            store.apply(date, "dhikr-5", "second", DailyPlanDhikrProgressStore.Action.INCREMENT)
            assertEquals(
                1,
                store.apply(date, "dhikr-5", "undo-completion", DailyPlanDhikrProgressStore.Action.SET, requestedCount = 1)
            )
            assertEquals(1, store.load(date).count("dhikr-5"))
        } finally {
            restore(prefs, key, original)
        }
    }

    @Test fun corruptLedgerIsNotOverwritten() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_dhikr_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2099, 5, 6)
        val key = "day_$date"
        val original = prefs.getString(key, null)
        val corrupt = """{"schemaVersion":999,"date":"2099-05-06","counts":{},"appliedEventIds":[]}"""
        try {
            prefs.edit().putString(key, corrupt).commit()
            assertFalse(runCatching { DailyPlanDhikrProgressStore(context).apply(
                date, "dhikr-4", "event", DailyPlanDhikrProgressStore.Action.INCREMENT
            ) }.isSuccess)
            assertEquals(corrupt, prefs.getString(key, null))
        } finally {
            restore(prefs, key, original)
        }
    }

    private fun restore(prefs: android.content.SharedPreferences, key: String, value: String?) {
        val editor = prefs.edit()
        if (value == null) editor.remove(key) else editor.putString(key, value)
        editor.commit()
    }
}
