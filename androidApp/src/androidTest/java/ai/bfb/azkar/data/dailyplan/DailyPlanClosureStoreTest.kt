package ai.bfb.azkar.data.dailyplan

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanDayKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanClosureStoreTest {
    @Test fun closedSnapshotSurvivesReloadAndIsIdempotent() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.now().plusDays(4000)
        val preferences = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val key = "closed_$date"
        val original = preferences.getString(key, null)
        val snapshot = DailyPlanClosureSnapshot(
            date, "Africa/Cairo", 1_797_000_000_000,
            """[{"id":"task-1","title":"أذكار الصباح"}]""",
            listOf(ClosedPlanAxisScore(PlanAxis.ADHKAR, 2, 3, 2.0 / 3.0)),
            2.0 / 3.0, 1, 2,
            progressSnapshotJson = """{"items":[]}""",
            dayKind = PlanDayKind.EID_ADHA
        )
        try {
            val store = DailyPlanClosureStore(context)
            assertEquals(snapshot, store.close(snapshot))
            assertEquals(snapshot, DailyPlanClosureStore(context).load(date))
            assertTrue(store.isClosed(date))
            assertEquals(snapshot, store.close(snapshot))
        } finally {
            if (original == null) preferences.edit().remove(key).commit()
            else preferences.edit().putString(key, original).commit()
        }
    }

    @Test fun secondDifferentCloseCannotRewriteHistoricalSnapshot() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.now().plusDays(4001)
        val preferences = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val key = "closed_$date"
        val original = preferences.getString(key, null)
        val first = DailyPlanClosureSnapshot(
            date, "Africa/Cairo", 1_797_000_000_001, "[]",
            listOf(ClosedPlanAxisScore(PlanAxis.PRAYER, 1, 1, 1.0)),
            1.0, 1, 1
        )
        try {
            val store = DailyPlanClosureStore(context)
            store.close(first)
            assertFalse(runCatching { store.close(first.copy(overallScore = 0.5)) }.isSuccess)
            assertEquals(first, store.load(date))
        } finally {
            if (original == null) preferences.edit().remove(key).commit()
            else preferences.edit().putString(key, original).commit()
        }
    }

    @Test fun corruptArchiveIsNotReplacedByAnotherClose() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.now().plusDays(4002)
        val preferences = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val key = "closed_$date"
        val original = preferences.getString(key, null)
        val corrupt = """{"schemaVersion":"broken"}"""
        val candidate = DailyPlanClosureSnapshot(
            date, "Africa/Cairo", 1_797_000_000_002, "[]", emptyList(), 0.0, 0, 0
        )
        try {
            preferences.edit().putString(key, corrupt).commit()
            assertFalse(runCatching { DailyPlanClosureStore(context).close(candidate) }.isSuccess)
            assertEquals(corrupt, preferences.getString(key, null))
        } finally {
            if (original == null) preferences.edit().remove(key).commit()
            else preferences.edit().putString(key, original).commit()
        }
    }

    @Test fun invalidSnapshotsAreRejectedBeforePersistence() {
        val date = LocalDate.of(2026, 12, 9)
        assertFalse(runCatching {
            DailyPlanClosureSnapshot(date, "Africa/Cairo", 1, "not-json", emptyList(), 0.0, 0, 0)
        }.isSuccess)
        assertFalse(runCatching {
            ClosedPlanAxisScore(PlanAxis.QURAN, 2, 1, 1.0)
        }.isSuccess)
    }
}
