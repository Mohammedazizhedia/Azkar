package ai.bfb.azkar.domain.dailyplan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyPlanEngineTest {
    @Test fun customizedSnapshotWinsOverRollingTemplate() {
        val date = LocalDate.of(2026, 12, 11)
        val saved = DailyPlan(date, PlanDayKind.FRIDAY, emptyList(), true, 2)
        val resolved = DailyPlanEngine.resolvePlan(date, saved, listOf(PlanItem("x", PlanAxis.QURAN, "الملك")), 3)
        assertTrue(resolved.isCustomized)
        assertEquals(2, resolved.templateRevision)
        assertEquals(PlanDayKind.FRIDAY, resolved.dayKind)
    }

    @Test fun rollingTemplateResetsProgressAndDetectsFriday() {
        val date = LocalDate.of(2026, 12, 11)
        val resolved = DailyPlanEngine.resolvePlan(
            date, null, listOf(PlanItem("x", PlanAxis.QURAN, "الملك", completed = 2)), 4
        )
        assertEquals(PlanDayKind.FRIDAY, resolved.dayKind)
        assertEquals(0, resolved.items.single().completed)
        assertFalse(resolved.isCustomized)
    }

    @Test fun dedupUsesCanonicalIdNotTextSimilarity() {
        val items = listOf(
            PlanItem("a", PlanAxis.ADHKAR, "سبحان الله", "dhikr-1"),
            PlanItem("b", PlanAxis.ADHKAR, "سبحان الله", "dhikr-1"),
            PlanItem("c", PlanAxis.ADHKAR, "سبحان الله")
        )
        assertEquals(listOf("a", "c"), DailyPlanEngine.deduplicate(items).map { it.id })
    }

    @Test fun weightedSummaryRenormalizesMissingAxesAndCapsProgress() {
        val date = LocalDate.of(2026, 12, 9)
        val plan = DailyPlan(date, PlanDayKind.ORDINARY, listOf(
            PlanItem("p", PlanAxis.PRAYER, "الفجر", target = 1, completed = 2),
            PlanItem("d", PlanAxis.ADHKAR, "الصباح", target = 2, completed = 1)
        ), false, 1)
        val summary = DailyPlanEngine.summarize(plan, PlanWeights(0.5, 0.5, 0.0))
        assertEquals(0.75, summary.overallScore, 0.0001)
        assertEquals(1.0, summary.axes.first { it.axis == PlanAxis.PRAYER }.score, 0.0001)
    }

    @Test fun consistencyCountsOnlyClosedConsecutiveDays() {
        val start = LocalDate.of(2026, 12, 7)
        fun summary(date: LocalDate, score: Double, closed: Boolean) = AccountabilitySummary(
            date, emptyList(), score, 1, 1, closed
        )
        val streak = DailyPlanEngine.consistencyStreak(
            listOf(summary(start, .8, true), summary(start.plusDays(1), .9, true),
                summary(start.plusDays(2), .99, false)), start.plusDays(2), .6
        )
        assertEquals(0, streak)
        assertEquals(2, DailyPlanEngine.consistencyStreak(
            listOf(summary(start, .8, true), summary(start.plusDays(1), .9, true)),
            start.plusDays(1), .6
        ))
    }
}
