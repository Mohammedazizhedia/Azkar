package ai.bfb.azkar.domain.dailyplan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class DailyPlanRulesTest {
    private val zone = ZoneId.of("Africa/Cairo")
    private val base = LocalDate.of(2026, 12, 13)

    private fun fajr(date: LocalDate): Instant =
        date.atTime(LocalTime.of(5, 0)).atZone(zone).toInstant()

    private fun maghrib(date: LocalDate): Instant =
        date.atTime(LocalTime.of(17, 0)).atZone(zone).toInstant()

    @Test fun routineProjectsToEveryEligibleDateAndResetsNoProgressState() {
        val rule = RoutineTemplateRule(
            id = "morning-routine",
            revision = 3,
            placement = PlanPlacement.MORNING,
            items = listOf(PlanItem("subh", PlanAxis.ADHKAR, "ذكر الصباح", "dhikr-1", completed = 2))
        )
        val first = DailyPlanProjectionEngine.project(base, listOf(rule), emptyList())
        val next = DailyPlanProjectionEngine.project(base.plusDays(1), listOf(rule), emptyList())
        assertEquals("morning-routine:subh", first.items.single().projectionId)
        assertEquals(0, next.items.single().item.completed)
        assertEquals(PlanRuleOrigin.ROUTINE, next.items.single().origin)
    }

    @Test fun scheduledOnceRuleAppearsOnlyOnItsSelectedDate() {
        val due = base.plusDays(2)
        val rule = ScheduledPlanRule(
            "once", PlanPlacement.QURAN, listOf(PlanItem("kahf", PlanAxis.QURAN, "الكهف")),
            PlanRecurrence.Once(due)
        )
        assertTrue(DailyPlanProjectionEngine.project(due, emptyList(), listOf(rule)).items.isNotEmpty())
        assertTrue(DailyPlanProjectionEngine.project(due.plusDays(1), emptyList(), listOf(rule)).items.isEmpty())
    }

    @Test fun weeklyRuleSupportsSelectedWeekdaysAndBiweeklyInterval() {
        val friday = LocalDate.of(2026, 12, 11)
        val rule = PlanRecurrence.Weekly(friday, setOf(DayOfWeek.FRIDAY), intervalWeeks = 2)
        assertTrue(rule.occursOn(friday))
        assertFalse(rule.occursOn(friday.plusWeeks(1)))
        assertTrue(rule.occursOn(friday.plusWeeks(2)))
        assertFalse(rule.occursOn(friday.plusDays(1)))
    }

    @Test fun monthlyRuleSkipsMonthsWithoutSelectedDay() {
        val rule = PlanRecurrence.Monthly(LocalDate.of(2026, 1, 1), dayOfMonth = 31)
        assertTrue(rule.occursOn(LocalDate.of(2026, 1, 31)))
        assertFalse(rule.occursOn(LocalDate.of(2026, 2, 28)))
        assertTrue(rule.occursOn(LocalDate.of(2026, 3, 31)))
    }

    @Test fun dateOverrideCanRemoveRuleOrItemAndAddDateOnlyContent() {
        val routine = RoutineTemplateRule(
            "routine", 1, PlanPlacement.MORNING,
            listOf(PlanItem("a", PlanAxis.ADHKAR, "أ"), PlanItem("b", PlanAxis.ADHKAR, "ب"))
        )
        val scheduled = ScheduledPlanRule(
            "friday", PlanPlacement.QURAN, listOf(PlanItem("q", PlanAxis.QURAN, "الكهف")),
            PlanRecurrence.Once(base)
        )
        val override = PlanDateOverride(
            base, disabledRuleIds = setOf("friday"), removedItemIds = setOf("a"),
            additions = listOf(PlanItem("personal", PlanAxis.ADHKAR, "ذكر شخصي"))
        )
        val projection = DailyPlanProjectionEngine.project(base, listOf(routine), listOf(scheduled), override)
        assertEquals(listOf("b", "personal"), projection.items.map { it.item.id })
        assertTrue(projection.items.last().origin == PlanRuleOrigin.DATE_OVERRIDE)
    }

    @Test fun canonicalDhikrConflictWithinSamePlacementIsRejected() {
        val morning = RoutineTemplateRule(
            "morning", 1, PlanPlacement.MORNING,
            listOf(PlanItem("a", PlanAxis.ADHKAR, "ذكر", "canonical"))
        )
        val duplicateMorning = ScheduledPlanRule(
            "extra", PlanPlacement.MORNING,
            listOf(PlanItem("c", PlanAxis.ADHKAR, "نسخة", "canonical")),
            PlanRecurrence.Once(base)
        )
        assertThrows(IllegalArgumentException::class.java) {
            DailyPlanProjectionEngine.project(base, listOf(morning), listOf(duplicateMorning))
        }
    }

    @Test fun sameCanonicalDhikrIsAllowedAcrossDifferentPlacements() {
        val morning = RoutineTemplateRule(
            "morning", 1, PlanPlacement.MORNING,
            listOf(PlanItem("a", PlanAxis.ADHKAR, "ذكر", "canonical"))
        )
        val evening = RoutineTemplateRule(
            "evening", 1, PlanPlacement.EVENING,
            listOf(PlanItem("b", PlanAxis.ADHKAR, "ذكر", "canonical"))
        )
        val projection = DailyPlanProjectionEngine.project(base, listOf(morning, evening), emptyList())
        assertEquals(listOf("a", "b"), projection.items.map { it.item.id })
        assertEquals(PlanRuleOrigin.ROUTINE, projection.items.first().origin)
        assertEquals("morning", projection.items.first().sourceRuleId)
    }

    @Test fun duplicateProjectionIdentityIsRejectedInsteadOfSilentlyDroppingAnItem() {
        val first = RoutineTemplateRule(
            "shared", 1, PlanPlacement.MORNING,
            listOf(PlanItem("same", PlanAxis.ADHKAR, "ذكر أول"))
        )
        val second = ScheduledPlanRule(
            "shared", PlanPlacement.EVENING,
            listOf(PlanItem("same", PlanAxis.ADHKAR, "ذكر ثان")),
            PlanRecurrence.Once(base)
        )
        assertThrows(IllegalArgumentException::class.java) {
            DailyPlanProjectionEngine.project(base, listOf(first), listOf(second))
        }
    }

    @Test fun fajrModeKeepsAfterIshaUntilNextFajrInsidePreviousOperationalDate() {
        val afterIsha = base.atTime(22, 30).atZone(zone).toInstant()
        assertEquals(
            base,
            OperationalDayResolver.operationalDateAt(
                afterIsha, OperationalDayMode.FAJR_TO_FAJR, zone, ::fajr, ::maghrib
            )
        )
        val beforeFajr = base.plusDays(1).atTime(4, 59).atZone(zone).toInstant()
        assertEquals(
            base,
            OperationalDayResolver.operationalDateAt(
                beforeFajr, OperationalDayMode.FAJR_TO_FAJR, zone, ::fajr, ::maghrib
            )
        )
        val atFajr = fajr(base.plusDays(1))
        assertEquals(
            base.plusDays(1),
            OperationalDayResolver.operationalDateAt(
                atFajr, OperationalDayMode.FAJR_TO_FAJR, zone, ::fajr, ::maghrib
            )
        )
    }

    @Test fun maghribModeStartsNextOperationalDateAtMaghribAndEndsAtNextMaghrib() {
        val atMaghrib = maghrib(base)
        assertEquals(
            base.plusDays(1),
            OperationalDayResolver.operationalDateAt(
                atMaghrib, OperationalDayMode.MAGHRIB_TO_MAGHRIB, zone, ::fajr, ::maghrib
            )
        )
        val beforeMaghrib = base.atTime(16, 59).atZone(zone).toInstant()
        assertEquals(
            base,
            OperationalDayResolver.operationalDateAt(
                beforeMaghrib, OperationalDayMode.MAGHRIB_TO_MAGHRIB, zone, ::fajr, ::maghrib
            )
        )
    }

    @Test fun midnightModeUsesLocalCivilDateAndWindowIsHalfOpen() {
        val instant = base.atTime(0, 0).atZone(zone).toInstant()
        val window = OperationalDayResolver.windowFor(
            base, OperationalDayMode.MIDNIGHT_TO_MIDNIGHT, zone, ::fajr, ::maghrib
        )
        assertTrue(window.contains(instant))
        assertFalse(window.contains(window.endExclusive))
        assertEquals(base.plusDays(1), OperationalDayResolver.operationalDateAt(
            window.endExclusive, OperationalDayMode.MIDNIGHT_TO_MIDNIGHT, zone, ::fajr, ::maghrib
        ))
    }
}
