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
class DailyPlanV2ClosureArchiveStoreTest {
    private fun snapshot(date: LocalDate, projectionJson: String = """[{\\"projectionId\\":\\"p-1\\",\\"axis\\":\\"PRAYER\\"}]""") = DailyPlanV2ClosureSnapshot(
        date = date,
        timezoneId = "Africa/Cairo",
        closedAtEpochMillis = 1_797_000_000_100,
        projectionJson = """[{"projectionId":"p-1","axis":"PRAYER"}]""",
        progressJson = """{"taskProgress":[]}""",
        prayerAccountabilityJson = """{"prayers":[],"night":{}}""",
        axisScoresJson = """[{"axis":"PRAYER","completed":1,"target":1,"score":1.0}]""",
        overallScore = 1.0,
        recordedItemCount = 1,
        totalItemCount = 1,
        scoringAlgorithmVersion = 1
    )

    @Test fun archiveRoundTripsAndIdenticalRetryIsIdempotent() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.now().plusDays(4100)
        val prefs = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val key = "closed_v2_$date"
        val original = prefs.getString(key, null)
        try {
            val store = DailyPlanV2ClosureArchiveStore(context)
            val expected = snapshot(date)
            assertEquals(expected, store.close(expected))
            assertEquals(expected, DailyPlanV2ClosureArchiveStore(context).load(date))
            assertTrue(store.isClosed(date))
            assertEquals(expected, store.close(expected))
            val changed = snapshot(date, """[{\\"projectionId\\":\\"different\\"}]""")
            assertFalse(runCatching { store.close(changed) }.isSuccess)
        } finally {
            if (original == null) prefs.edit().remove(key).commit()
            else prefs.edit().putString(key, original).commit()
        }
    }

    @Test fun v2ClosureBlocksEverySharedOpenDateMutationGate() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.now().plusDays(4101)
        val prefs = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val key = "closed_v2_$date"
        val original = prefs.getString(key, null)
        try {
            DailyPlanV2ClosureArchiveStore(context).close(snapshot(date))
            var mutated = false
            val result = runCatching {
                DailyPlanClosureStore(context).withOpenDate(date) { mutated = true }
            }
            assertFalse(result.isSuccess)
            assertFalse(mutated)
        } finally {
            if (original == null) prefs.edit().remove(key).commit()
            else prefs.edit().putString(key, original).commit()
        }
    }

    @Test fun corruptV2MarkerFailsClosedAndIsPreserved() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.now().plusDays(4102)
        val prefs = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val key = "closed_v2_$date"
        val original = prefs.getString(key, null)
        val corrupt = """{"schemaVersion":"invalid"}"""
        try {
            prefs.edit().putString(key, corrupt).commit()
            val result = runCatching {
                DailyPlanClosureStore(context).withOpenDate(date) { Unit }
            }
            assertFalse(result.isSuccess)
            assertEquals(corrupt, prefs.getString(key, null))
        } finally {
            if (original == null) prefs.edit().remove(key).commit()
            else prefs.edit().putString(key, original).commit()
        }
    }

    @Test fun snapshotRejectsDigestMismatch() {
        val original = snapshot(LocalDate.of(2026, 12, 17))
        assertFalse(runCatching { original.copy(overallScore = 0.5) }.isSuccess)
    }
}
