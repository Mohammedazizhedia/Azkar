package ai.bfb.azkar

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DailyPlanV2ProgressControlsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun taskCompletionControlTogglesAndUpdatesAccessibleAction() {
        var checked by mutableStateOf(false)
        composeRule.setContent {
            DailyPlanV2TaskCompletionControl(
                title = "ذكر الصباح",
                checked = checked,
                onCheckedChange = { checked = it }
            )
        }

        composeRule.onNodeWithContentDescription("إتمام: ذكر الصباح").performClick()
        assertEquals(true, checked)
        composeRule.onNodeWithContentDescription("إلغاء إتمام: ذكر الصباح").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("إلغاء إتمام: ذكر الصباح").performClick()
        assertEquals(false, checked)
        composeRule.onNodeWithContentDescription("إتمام: ذكر الصباح").assertExists()
    }

    @Test
    fun unitProgressControlChangesValueAndDisablesAtBounds() {
        var completed by mutableStateOf(1)
        composeRule.setContent {
            DailyPlanV2UnitProgressControl(
                completed = completed,
                target = 2,
                label = "الركعات المنجزة",
                labelColor = Color.DarkGray,
                accentColor = Color.Black,
                onChange = { completed = it }
            )
        }

        composeRule.onNodeWithText("+").performClick()
        assertEquals(2, completed)
        composeRule.onNodeWithText("+").assertIsNotEnabled()
        composeRule.onNodeWithText("−").performClick()
        assertEquals(1, completed)
    }

    @Test
    fun unitProgressControlClampsOutOfRangeStoredProgress() {
        composeRule.setContent {
            DailyPlanV2UnitProgressControl(
                completed = 9,
                target = 2,
                label = "الركعات المنجزة",
                labelColor = Color.DarkGray,
                accentColor = Color.Black,
                onChange = {}
            )
        }

        composeRule.onNodeWithText("الركعات المنجزة: 2 / 2").assertExists()
        composeRule.onNodeWithText("+").assertIsNotEnabled()
    }
}
