package ai.bfb.azkar

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import ai.bfb.azkar.domain.dailyplan.CalendarDayFacts
import ai.bfb.azkar.domain.dailyplan.CalendarDaySource
import ai.bfb.azkar.domain.dailyplan.DailyPlanMonthCalendarEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class DailyPlanV2MonthCalendarViewTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun tappingDayReturnsItsExactDateToTheV2Dashboard() {
        val today = LocalDate.of(2026, 12, 18)
        val calendar = DailyPlanMonthCalendarEngine.project(
            month = YearMonth.of(2026, 12),
            selectedDate = today,
            operationalToday = today,
            zoneId = ZoneId.of("Africa/Cairo")
        ) { date ->
            when {
                date < today -> CalendarDayFacts(CalendarDaySource.HISTORICAL_UNAVAILABLE, 0)
                date == today -> CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 2, 1, 0.5, adhkarItemCount = 1, quranItemCount = 1)
                else -> CalendarDayFacts(CalendarDaySource.FUTURE_PLANNED, 3, adhkarItemCount = 1, quranItemCount = 1, prayerItemCount = 1)
            }
        }
        var selected: LocalDate? = null
        val palette = Palette(
            name = "test",
            background = Color.White,
            surface = Color.White,
            accent = Color(0xFF286451),
            text = Color.Black,
            muted = Color.DarkGray
        )

        composeRule.setContent {
            DailyPlanV2MonthCalendarView(
                calendar = calendar,
                palette = palette,
                onPreviousMonth = {},
                onNextMonth = {},
                onSelectDate = { selected = it },
                onClose = {}
            )
        }

        composeRule.onNodeWithContentDescription("اختيار اليوم 2026-12-18؛ الأذكار 1؛ القرآن 1؛ الصلاة 0").performClick()
        assertEquals(today, selected)
    }

    @Test
    fun monthNavigationButtonsAreWired() {
        val today = LocalDate.of(2026, 12, 18)
        val calendar = DailyPlanMonthCalendarEngine.project(
            YearMonth.of(2026, 12), today, today, ZoneId.of("Africa/Cairo")
        ) { date ->
            if (date == today) CalendarDayFacts(CalendarDaySource.TODAY_LIVE, 0, 0, 0.0)
            else if (date < today) CalendarDayFacts(CalendarDaySource.HISTORICAL_UNAVAILABLE, 0)
            else CalendarDayFacts(CalendarDaySource.FUTURE_PLANNED, 0)
        }
        var previous = false
        var next = false
        val palette = Palette("test", Color.White, Color.White, Color.Green, Color.Black, Color.DarkGray)
        composeRule.setContent {
            DailyPlanV2MonthCalendarView(
                calendar, palette,
                onPreviousMonth = { previous = true },
                onNextMonth = { next = true },
                onSelectDate = {},
                onClose = {}
            )
        }
        composeRule.onNodeWithContentDescription("الشهر السابق").performClick()
        composeRule.onNodeWithContentDescription("الشهر التالي").performClick()
        assertTrue(previous)
        assertTrue(next)
    }
}
