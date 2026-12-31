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

    @Test fun concurrentWidgetIncrementsNeverExceedTheDailyPlanTarget() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_dhikr_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2099, 3, 5)
        val key = "day_$date"
        val original = prefs.getString(key, null)
        try {
            val store = DailyPlanDhikrProgressStore(context)
            val failures = java.util.Collections.synchronizedList(mutableListOf<Throwable>())
            val workers = (1..40).map { index ->
                Thread {
                    runCatching {
                        store.apply(
                            date = date,
                            dhikrId = "widget-targeted",
                            eventId = "widget-event-$index",
                            action = DailyPlanDhikrProgressStore.Action.INCREMENT,
                            contextId = "daily-plan-group",
                            maxCount = 7
                        )
                    }.onFailure(failures::add)
                }
            }
            workers.forEach(Thread::start)
            workers.forEach(Thread::join)

            assertTrue("Concurrent widget actions failed: $failures", failures.isEmpty())
            val saved = DailyPlanDhikrProgressStore(context).load(date)
            assertEquals(7, saved.count("widget-targeted", "daily-plan-group"))
            assertEquals(7, saved.totalCount("widget-targeted", "daily-plan-group"))
            assertEquals(7, saved.appliedEventIds.count { it.startsWith("widget-event-") })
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

    @Test fun groupContextsKeepIndependentCountersAndReadLegacyCanonicalProgress() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_dhikr_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2099, 7, 8)
        val key = "day_$date"
        val original = prefs.getString(key, null)
        val legacy = """{"schemaVersion":1,"date":"2099-07-08","counts":{"dhikr-shared":4},"appliedEventIds":[]}"""
        try {
            prefs.edit().putString(key, legacy).commit()
            val store = DailyPlanDhikrProgressStore(context)
            assertEquals(4, store.load(date).count("dhikr-shared"))
            assertEquals(4, store.load(date).totalCount("dhikr-shared"))
            assertEquals(0, store.load(date).count("dhikr-shared", "group-a"))
            assertEquals(1, store.apply(
                date, "dhikr-shared", "group-a-event", DailyPlanDhikrProgressStore.Action.INCREMENT,
                contextId = "group-a"
            ))
            assertEquals(1, store.apply(
                date, "dhikr-shared", "group-b-event", DailyPlanDhikrProgressStore.Action.INCREMENT,
                contextId = "group-b"
            ))
            val reloaded = DailyPlanDhikrProgressStore(context).load(date)
            assertEquals(4, reloaded.count("dhikr-shared"))
            assertEquals(1, reloaded.count("dhikr-shared", "group-a"))
            assertEquals(1, reloaded.count("dhikr-shared", "group-b"))
            assertEquals(3, org.json.JSONObject(store.rawDate(date)!!).getInt("schemaVersion"))
        } finally {
            restore(prefs, key, original)
        }
    }

    @Test fun schemaTwoContextCountersMigrateToActiveAndCumulativeValues() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_dhikr_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2099, 7, 9)
        val key = "day_$date"
        val original = prefs.getString(key, null)
        try {
            val contextualKey = DailyPlanDhikrProgress.contextKey("dhikr-shared", "group-a")
            val schemaTwo = org.json.JSONObject()
                .put("schemaVersion", 2)
                .put("date", date.toString())
                .put("counts", org.json.JSONObject().put("dhikr-shared", 3))
                .put("contextualCounts", org.json.JSONObject().put(contextualKey, 4))
                .put("appliedEventIds", org.json.JSONArray())
            prefs.edit().putString(key, schemaTwo.toString()).commit()

            val loaded = DailyPlanDhikrProgressStore(context).load(date)
            assertEquals(3, loaded.totalCount("dhikr-shared"))
            assertEquals(4, loaded.count("dhikr-shared", "group-a"))
            assertEquals(4, loaded.totalCount("dhikr-shared", "group-a"))
        } finally {
            restore(prefs, key, original)
        }
    }

    @Test fun completedSessionClearsActiveContextButPreservesDateTotals() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_dhikr_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2099, 8, 9)
        val key = "day_$date"
        val original = prefs.getString(key, null)
        try {
            val store = DailyPlanDhikrProgressStore(context)
            store.apply(date, "dhikr-shared", "a-1", DailyPlanDhikrProgressStore.Action.INCREMENT, contextId = "group-a")
            store.apply(date, "dhikr-shared", "a-2", DailyPlanDhikrProgressStore.Action.INCREMENT, contextId = "group-a")
            store.apply(date, "dhikr-shared", "b-1", DailyPlanDhikrProgressStore.Action.INCREMENT, contextId = "group-b")

            store.resetActiveSession(date, "group-a")

            val reloaded = DailyPlanDhikrProgressStore(context).load(date)
            assertEquals(0, reloaded.count("dhikr-shared", "group-a"))
            assertEquals(2, reloaded.totalCount("dhikr-shared", "group-a"))
            assertEquals(1, reloaded.count("dhikr-shared", "group-b"))
            assertEquals(1, reloaded.totalCount("dhikr-shared", "group-b"))
        } finally {
            restore(prefs, key, original)
        }
    }

    @Test fun unscopedSessionCompletionResetsOnlyItsMembersAndPreservesDailyTotals() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_dhikr_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2099, 8, 11)
        val key = "day_$date"
        val original = prefs.getString(key, null)
        try {
            val store = DailyPlanDhikrProgressStore(context)
            store.apply(date, "dhikr-session", "session-1", DailyPlanDhikrProgressStore.Action.INCREMENT)
            store.apply(date, "dhikr-session", "session-2", DailyPlanDhikrProgressStore.Action.INCREMENT)
            store.apply(date, "dhikr-other", "other-1", DailyPlanDhikrProgressStore.Action.INCREMENT)

            store.resetActiveSession(date, null, setOf("dhikr-session"))

            val reloaded = DailyPlanDhikrProgressStore(context).load(date)
            assertEquals(0, reloaded.count("dhikr-session"))
            assertEquals(2, reloaded.totalCount("dhikr-session"))
            assertEquals(1, reloaded.count("dhikr-other"))
            assertEquals(1, reloaded.totalCount("dhikr-other"))
        } finally {
            restore(prefs, key, original)
        }
    }

    @Test fun contextualSessionCompletionResetsOnlyItsMembersAndPreservesOtherMembersAndDailyTotals() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_dhikr_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2099, 8, 12)
        val key = "day_$date"
        val original = prefs.getString(key, null)
        try {
            val store = DailyPlanDhikrProgressStore(context)
            store.apply(date, "dhikr-finished", "finished-1", DailyPlanDhikrProgressStore.Action.INCREMENT, contextId = "group-scoped")
            store.apply(date, "dhikr-finished", "finished-2", DailyPlanDhikrProgressStore.Action.INCREMENT, contextId = "group-scoped")
            store.apply(date, "dhikr-still-active", "active-1", DailyPlanDhikrProgressStore.Action.INCREMENT, contextId = "group-scoped")

            store.resetActiveSession(date, "group-scoped", setOf("dhikr-finished"))

            val reloaded = DailyPlanDhikrProgressStore(context).load(date)
            assertEquals(0, reloaded.count("dhikr-finished", "group-scoped"))
            assertEquals(2, reloaded.totalCount("dhikr-finished", "group-scoped"))
            assertEquals(1, reloaded.count("dhikr-still-active", "group-scoped"))
            assertEquals(1, reloaded.totalCount("dhikr-still-active", "group-scoped"))
        } finally {
            restore(prefs, key, original)
        }
    }

    @Test fun presentationResetCanPreserveTotalsAndNewDateStartsFresh() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_dhikr_progress_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2099, 8, 10)
        val key = "day_$date"
        val original = prefs.getString(key, null)
        try {
            val store = DailyPlanDhikrProgressStore(context)
            store.apply(date, "dhikr-reset", "first", DailyPlanDhikrProgressStore.Action.INCREMENT, contextId = "group-a")
            store.apply(date, "dhikr-reset", "display-reset", DailyPlanDhikrProgressStore.Action.SET,
                requestedCount = 0, contextId = "group-a", adjustTotal = false)

            val sameDay = store.load(date)
            assertEquals(0, sameDay.count("dhikr-reset", "group-a"))
            assertEquals(1, sameDay.totalCount("dhikr-reset", "group-a"))
            assertEquals(0, store.load(date.plusDays(1)).count("dhikr-reset", "group-a"))
            assertEquals(0, store.load(date.plusDays(1)).totalCount("dhikr-reset", "group-a"))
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

    @Test fun allTimeCumulativeTotalIncludesEverySavedDateAndExcludesFutureDates() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_dhikr_progress_v1", Context.MODE_PRIVATE)
        val first = LocalDate.of(2099, 11, 1)
        val second = first.plusDays(1)
        val future = LocalDate.of(2100, 1, 1)
        val keys = listOf(first, second, future).map { "day_$it" }
        val originals = keys.associateWith { prefs.getString(it, null) }
        try {
            val store = DailyPlanDhikrProgressStore(context)
            store.apply(first, "dhikr-total", "first-a", DailyPlanDhikrProgressStore.Action.INCREMENT)
            store.apply(first, "dhikr-total", "first-b", DailyPlanDhikrProgressStore.Action.INCREMENT)
            store.apply(first, "dhikr-total", "first-c", DailyPlanDhikrProgressStore.Action.INCREMENT, contextId = "group-a")
            store.apply(second, "dhikr-total", "second-a", DailyPlanDhikrProgressStore.Action.INCREMENT)
            store.apply(second, "dhikr-total", "second-b", DailyPlanDhikrProgressStore.Action.INCREMENT)
            store.apply(future, "dhikr-total", "future-a", DailyPlanDhikrProgressStore.Action.INCREMENT)
            assertEquals(5L, store.allTimeCumulativeTotal(second))
        } finally {
            originals.forEach { (key, value) -> restore(prefs, key, value) }
        }
    }

    private fun restore(prefs: android.content.SharedPreferences, key: String, value: String?) {
        val editor = prefs.edit()
        if (value == null) editor.remove(key) else editor.putString(key, value)
        editor.commit()
    }
}
