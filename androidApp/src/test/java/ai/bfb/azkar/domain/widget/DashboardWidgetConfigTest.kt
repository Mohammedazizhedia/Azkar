package ai.bfb.azkar.domain.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DashboardWidgetConfigTest {
    @Test fun independentInstancesCanHaveDifferentLayoutsAndElements() {
        val compact = DashboardWidgetConfig(
            appWidgetId = 10,
            layout = DashboardWidgetLayout.COMPACT,
            elements = listOf(DashboardWidgetElement.CLOCK)
        )
        val expanded = DashboardWidgetConfig(
            appWidgetId = 11,
            layout = DashboardWidgetLayout.EXPANDED,
            elements = listOf(DashboardWidgetElement.PRAYER_TIMES, DashboardWidgetElement.NEXT_PRAYER)
        )
        assertEquals(DashboardWidgetLayout.COMPACT, compact.layout)
        assertEquals(DashboardWidgetLayout.EXPANDED, expanded.layout)
    }

    @Test fun rejectsDuplicateElements() {
        assertThrows(IllegalArgumentException::class.java) {
            DashboardWidgetConfig(
                appWidgetId = 1,
                elements = listOf(DashboardWidgetElement.CLOCK, DashboardWidgetElement.CLOCK)
            )
        }
    }

    @Test fun hijriAdjustmentIsBounded() {
        assertThrows(IllegalArgumentException::class.java) {
            DashboardWidgetConfig(appWidgetId = 1, hijriAdjustmentDays = 3)
        }
    }
}
