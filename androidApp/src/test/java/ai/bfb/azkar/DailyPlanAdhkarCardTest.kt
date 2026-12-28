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
    @Test
    fun quickCompleteAppearsOnlyForLargeIncompleteTargets() {
        assertEquals(false, dailyPlanAdhkarShowsQuickComplete(99, 0))
        assertEquals(true, dailyPlanAdhkarShowsQuickComplete(100, 0))
        assertEquals(false, dailyPlanAdhkarShowsQuickComplete(100, 100))
    }

    @Test
    fun longTitlesAreOmittedFromTheHeader() {
        assertEquals("ذكر 3", dailyPlanAdhkarHeaderTitle("", 3))
        assertEquals("قصير", dailyPlanAdhkarHeaderTitle("قصير", 1))
        assertEquals(null, dailyPlanAdhkarHeaderTitle("هذا اسم طويل جدًا للذكر ويجب ألا يظهر في الهيدر", 1))
    }
}
