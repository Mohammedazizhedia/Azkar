package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class DailyPlanAlarmSchedulerTest {
    @Test fun groupedRoutineCountsAsDhikrForMissedReminderEligibility() {
        assertTrue(hasDhikrTaskMembers(null, 3))
        assertTrue(hasDhikrTaskMembers("single", 0))
        assertFalse(hasDhikrTaskMembers(null, 0))
        assertTrue(shouldScheduleMissedDhikrReminder(true, hasDhikrTaskMembers(null, 3), true, false, 10_001L, 10_000L))
    }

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
    @Test fun groupedReminderCompletionUsesItsOwnContextualCounter() {
        val date = LocalDate.of(2026, 12, 23)
        val progress = ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgress(
            date = date,
            counts = mapOf("shared" to 5),
            appliedEventIds = emptySet(),
            contextualCounts = mapOf(
                ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgress.contextKey("shared", "group-a") to 2,
                ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgress.contextKey("shared", "group-b") to 7
            )
        )
        assertFalse(areV2AdhkarMembersComplete(listOf("shared"), 5, emptySet(), progress, "group-a"))
        assertTrue(areV2AdhkarMembersComplete(listOf("shared"), 5, emptySet(), progress, "group-b"))
        assertTrue(areV2AdhkarMembersComplete(listOf("shared"), 5, emptySet(), progress, null))
    }

    @Test fun completedSessionTotalsStillSuppressReminderAfterActiveCounterReset() {
        val date = LocalDate.of(2026, 12, 23)
        val groupKey = ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgress.contextKey("shared", "group-a")
        val progress = ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgress(
            date = date,
            counts = emptyMap(),
            appliedEventIds = emptySet(),
            contextualCounts = emptyMap(),
            totalCounts = emptyMap(),
            contextualTotals = mapOf(groupKey to 5)
        )
        assertTrue(areV2AdhkarMembersComplete(listOf("shared"), 5, emptySet(), progress, "group-a"))
        assertFalse(areV2AdhkarMembersComplete(listOf("shared"), 5, emptySet(), progress, "group-b"))
    }

    @Test fun completedMemberSnapshotAlsoSuppressesGroupedReminder() {
        val progress = ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgress(
            date = LocalDate.of(2026, 12, 23),
            counts = emptyMap(),
            appliedEventIds = emptySet()
        )
        assertTrue(areV2AdhkarMembersComplete(listOf("one", "two"), 3, setOf("one", "two"), progress, "group-a"))
        assertFalse(areV2AdhkarMembersComplete(listOf("one", "two"), 3, setOf("one"), progress, "group-a"))
    }

    @Test fun groupReminderIsSuppressedWhenAllMembersAreComplete() {
        assertEquals(false, shouldDeliverDailyPlanReminder(true, true, true, false, false))
        assertEquals(true, shouldDeliverDailyPlanReminder(true, true, false, false, false))
    }

    @Test fun deliveryRechecksThatTaskStillExists() {
        assertEquals(false, shouldDeliverDailyPlanReminder(false, true, false, true, true))
    }

    @Test fun completedDhikrDoesNotReceiveAStaleReminder() {
        assertEquals(false, shouldDeliverDailyPlanReminder(true, true, true, true, true))
        assertEquals(false, shouldDeliverDailyPlanReminder(true, true, true, false, false))
    }

    @Test fun missedReminderRequiresCurrentPriorityDhikr() {
        assertEquals(false, shouldDeliverDailyPlanReminder(true, false, false, true, true))
        assertEquals(false, shouldDeliverDailyPlanReminder(true, true, false, false, true))
        assertEquals(true, shouldDeliverDailyPlanReminder(true, true, false, true, true))
    }

    @Test fun ordinaryReminderCanStillTargetAnExistingNonDhikrTask() {
        assertEquals(true, shouldDeliverDailyPlanReminder(true, false, false, false, false))
        assertEquals(false, shouldDeliverDailyPlanReminder(true, false, true, false, false))
    }

    @Test fun sleepTaskDueDateRollsToFollowingMidnight() {
        val date = LocalDate.of(2026, 12, 10)
        assertEquals(date.plusDays(1), dailyPlanTaskDueDate(date, 1))
    }

    @Test fun reminderTriggerUsesLocalMidnightAndLeadMinutes() {
        val zone = ZoneId.of("Africa/Cairo")
        val date = LocalDate.of(2026, 12, 10)
        val trigger = dailyPlanReminderTriggerAtMillis(date, LocalTime.MIDNIGHT, zone, 10)
        assertEquals(date.atStartOfDay(zone).toInstant().toEpochMilli() - 600_000L, trigger)
    }

    @Test fun reminderTriggerResolvesSpringDstGapUsingZoneRules() {
        val zone = ZoneId.of("America/New_York")
        val date = LocalDate.of(2026, 3, 8)
        val trigger = dailyPlanReminderTriggerAtMillis(date, LocalTime.of(2, 30), zone, 0)
        assertEquals(date.atTime(3, 30).atZone(zone).toInstant().toEpochMilli(), trigger)
    }

    @Test fun reminderTriggerUsesEarlierOffsetForDstOverlap() {
        val zone = ZoneId.of("America/New_York")
        val date = LocalDate.of(2026, 11, 1)
        val trigger = dailyPlanReminderTriggerAtMillis(date, LocalTime.of(1, 30), zone, 0)
        assertEquals(date.atTime(1, 30).atZone(zone).toInstant().toEpochMilli(), trigger)
    }

    @Test fun deferredPlanReminderIsReplayedOnlyWithinItsTwelveHourWindow() {
        val now = 100_000_000L
        assertTrue(shouldReplayDeferredPlanReminder(now - 60_000L, now))
        assertTrue(shouldReplayDeferredPlanReminder(now - 12L * 60L * 60L * 1000L, now))
        assertFalse(shouldReplayDeferredPlanReminder(now - 12L * 60L * 60L * 1000L - 1L, now))
        assertFalse(shouldReplayDeferredPlanReminder(now + 1L, now))
        assertFalse(shouldReplayDeferredPlanReminder(0L, now))
    }


    @Test fun disablingPlanRemindersSuppressesScheduledAndDeferredNotifications() {
        assertTrue(shouldDeliverPlanReminderWithSettings(true, false, false))
        assertTrue(shouldDeliverPlanReminderWithSettings(true, true, true))
        assertFalse(shouldDeliverPlanReminderWithSettings(false, false, true))
        assertFalse(shouldDeliverPlanReminderWithSettings(true, true, false))
    }


}
