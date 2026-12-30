package ai.bfb.azkar

import androidx.compose.ui.test.assertIsDisplayed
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
        composeRule.onNodeWithTag("home.dashboard.root").assertIsDisplayed()
        composeRule.onNodeWithText("رفيقك اليومي للذكر والقرآن").assertIsDisplayed()
        composeRule.onNodeWithText("الصلاة القادمة").assertIsDisplayed()
        composeRule.onNodeWithText("القرآن الكريم").assertIsDisplayed()
        composeRule.onNodeWithText("نشاط آخر 7 أيام").assertIsDisplayed()
        composeRule.onNodeWithText("الخطة اليومية").assertIsDisplayed()
        composeRule.onNodeWithText("مكتبتك وأدواتك").assertIsDisplayed()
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
        composeRule.onNodeWithContentDescription("استعادة المخفي (2)").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("تصفير العدادات").assertIsDisplayed()
    }

}
