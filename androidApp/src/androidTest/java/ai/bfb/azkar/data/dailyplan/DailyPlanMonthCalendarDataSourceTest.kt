package ai.bfb.azkar.data.dailyplan

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.dailyplan.CalendarDayFacts
import ai.bfb.azkar.domain.dailyplan.CalendarDaySource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
class DailyPlanMonthCalendarDataSourceTest {
    @Test fun eachDateUsesOnlyItsPermittedAuthoritativeSource() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val closurePrefs = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val closedDate = LocalDate.of(2099, 1, 3)
        val today = LocalDate.of(2099, 1, 15)
        val key = "closed_$closedDate"
        val original = closurePrefs.getString(key, null)
        val snapshot = DailyPlanClosureSnapshot(
            date = closedDate,
            timezoneId = "Africa/Cairo",
            closedAtEpochMillis = 4_070_908_800_000L,
            planJson = "[]",
            axisScores = emptyList(),
            overallScore = 0.75,
            recordedItemCount = 2,
            totalItemCount = 4
        )
        var liveCalls = 0
        val futureDates = mutableListOf<LocalDate>()
        try {
            DailyPlanClosureStore(context).close(snapshot)
            val source = DailyPlanMonthCalendarDataSource(
                closureStore = DailyPlanClosureStore(context),
                liveFactsProvider = DailyPlanLiveCalendarFactsProvider { date ->
                    liveCalls++
                    assertEquals(today, date)
                    CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 3, 1, 1.0 / 3.0)
                },
                futurePlanProvider = DailyPlanFutureCalendarPlanProvider { date ->
                    futureDates += date
                    5
                }
            )
            val calendar = source.project(
                month = YearMonth.of(2099, 1),
                selectedDate = today,
                operationalToday = today,
                zoneId = ZoneId.of("Africa/Cairo")
            )

            assertEquals(CalendarDaySource.HISTORICAL_CLOSED, calendar.days[2].source)
            assertEquals(2, calendar.days[2].recordedItemCount)
            assertEquals(0.75, calendar.days[2].achievementScore!!, 0.0001)
            assertEquals(CalendarDaySource.HISTORICAL_UNAVAILABLE, calendar.days[1].source)
            assertNull(calendar.days[1].recordedItemCount)
            assertEquals(CalendarDaySource.TODAY_LIVE, calendar.days[14].source)
            assertEquals(1, calendar.days[14].recordedItemCount)
            assertEquals(CalendarDaySource.FUTURE_PLANNED, calendar.days[15].source)
            assertNull(calendar.days[15].recordedItemCount)
            assertNull(calendar.days[15].achievementScore)
            assertEquals(1, liveCalls)
            assertEquals((16..31).map { LocalDate.of(2099, 1, it) }, futureDates)
        } finally {
            val editor = closurePrefs.edit()
            if (original == null) editor.remove(key) else editor.putString(key, original)
            editor.commit()
        }
    }

    @Test fun corruptHistoricalClosureFailsClosedInsteadOfBecomingUnavailable() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val closedDate = LocalDate.of(2099, 2, 2)
        val today = LocalDate.of(2099, 2, 15)
        val key = "closed_$closedDate"
        val original = prefs.getString(key, null)
        val corrupt = """{"schemaVersion":999}"""
        try {
            prefs.edit().putString(key, corrupt).commit()
            val source = DailyPlanMonthCalendarDataSource(
                DailyPlanClosureStore(context),
                DailyPlanLiveCalendarFactsProvider { CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 0, 0, 0.0) },
                DailyPlanFutureCalendarPlanProvider { 0 }
            )
            var failed = false
            try {
                source.project(YearMonth.of(2099, 2), today, today, ZoneId.of("Africa/Cairo"))
            } catch (_: IllegalStateException) {
                failed = true
            }
            assertTrue(failed)
            assertEquals(corrupt, prefs.getString(key, null))
        } finally {
            val editor = prefs.edit()
            if (original == null) editor.remove(key) else editor.putString(key, original)
            editor.commit()
        }
    }
}
