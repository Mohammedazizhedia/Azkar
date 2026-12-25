package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Test

class DailyPlanAdhkarCardTest {
    @Test
    fun completionStateUsesTheTargetAndKeepsIncompleteItemsUnfilled() {
        assertEquals(true, dailyPlanAdhkarIsComplete(target = 3, achieved = 3))
        assertEquals(false, dailyPlanAdhkarIsComplete(target = 3, achieved = 2))
    }

    @Test
    fun progressLabelShowsTargetBeforeAchievedCount() {
        assertEquals("10 / 2", dailyPlanAdhkarProgressLabel(target = 10, achieved = 2))
    }

    @Test
    fun progressLabelClampsInvalidValuesWithoutChangingTheOrder() {
        assertEquals("1 / 0", dailyPlanAdhkarProgressLabel(target = 0, achieved = -4))
    }
}
