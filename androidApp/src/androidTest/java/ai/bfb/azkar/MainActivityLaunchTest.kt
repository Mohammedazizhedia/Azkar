package ai.bfb.azkar

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.graphics.Color
import org.junit.Rule
import org.junit.Test

class MainActivityLaunchTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivityLaunchesAndCreatesItsWindow() {
        composeRule.activityRule.scenario.onActivity { activity ->
            assert(activity.window != null)
            assert(activity.window.decorView != null)
        }
    }

    @Test
    fun homeDashboardRendersItsPrimarySections() {
        composeRule.onNodeWithTag("home.dashboard.root").assertExists()
        composeRule.onNodeWithText("رفيقك اليومي للذكر والقرآن").assertExists()
        composeRule.onNodeWithText("الصلاة القادمة").assertExists()
        composeRule.onNodeWithText("القرآن الكريم").assertExists()
        composeRule.onNodeWithText("نشاط آخر 7 أيام").assertExists()
        composeRule.onNodeWithText("الخطة اليومية").assertExists()
        composeRule.onNodeWithText("مكتبتك وأدواتك").assertExists()
    }
    @Test
    fun groupHeaderKeepsRestoreAndResetActionsAvailable() {
        composeRule.setContent {
            AdhkarGroupHeaderActions(
                hiddenCount = 2,
                accentColor = Color.White,
                onRestore = {},
                onReset = {}
            )
        }
        composeRule.onNodeWithContentDescription("استعادة المخفي (2)").assertExists()
        composeRule.onNodeWithContentDescription("تصفير العدادات").assertExists()
    }

}
