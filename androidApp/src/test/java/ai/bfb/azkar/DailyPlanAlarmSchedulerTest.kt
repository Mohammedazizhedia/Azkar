package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Test

class DailyPlanAlarmSchedulerTest {
    @Test fun missedReminderRequiresGlobalAndMissedReminderSettings() {
        assertEquals(false, shouldScheduleMissedDhikrReminder(false, true, true, false, 10_000L, 1_000L))
    }

    @Test fun missedReminderOnlyAppliesToPrioritizedDhikr() {
        assertEquals(false, shouldScheduleMissedDhikrReminder(true, false, true, false, 10_000L, 1_000L))
        assertEquals(false, shouldScheduleMissedDhikrReminder(true, true, false, false, 10_000L, 1_000L))
    }

    @Test fun completedTaskDoesNotReceiveMissedReminder() {
        assertEquals(false, shouldScheduleMissedDhikrReminder(true, true, true, true, 10_000L, 1_000L))
    }

    @Test fun missedReminderIsNotScheduledWhenItsTimeHasPassed() {
        assertEquals(false, shouldScheduleMissedDhikrReminder(true, true, true, false, 1_000L, 1_000L))
        assertEquals(false, shouldScheduleMissedDhikrReminder(true, true, true, false, 500L, 1_000L))
    }

    @Test fun eligiblePrioritizedDhikrGetsOneFutureMissedReminder() {
        assertEquals(true, shouldScheduleMissedDhikrReminder(true, true, true, false, 10_001L, 10_000L))
    }
}
