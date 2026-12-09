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

    @Test fun dedupDoesNotRemoveIdenticalIdsFromOtherAxes() {
        val items = listOf(
            PlanItem("d1", PlanAxis.ADHKAR, "ذكر", "shared-id"),
            PlanItem("q1", PlanAxis.QURAN, "سورة", "shared-id"),
            PlanItem("d2", PlanAxis.ADHKAR, "ذكر مكرر", "shared-id")
        )
        assertEquals(listOf("d1", "q1"), DailyPlanEngine.deduplicate(items).map { it.id })
    }

    @Test fun weightsRejectInfiniteAndNanValues() {
        assertFalse(runCatching { PlanWeights(Double.POSITIVE_INFINITY, 1.0, 1.0) }.isSuccess)
        assertFalse(runCatching { PlanWeights(Double.NaN, 1.0, 1.0) }.isSuccess)
    }

    @Test fun planRejectsDuplicateItemIds() {
        val date = LocalDate.of(2026, 12, 9)
        val duplicate = listOf(
            PlanItem("same", PlanAxis.PRAYER, "الفجر"),
            PlanItem("same", PlanAxis.ADHKAR, "الصباح")
        )
        assertFalse(runCatching {
            DailyPlan(date, PlanDayKind.ORDINARY, duplicate, false, 1)
        }.isSuccess)
    }

    @Test fun openTodayDoesNotErasePreviousConsistencyStreak() {
        val yesterday = LocalDate.of(2026, 12, 8)
        val today = yesterday.plusDays(1)
        fun summary(date: LocalDate, score: Double, closed: Boolean) = AccountabilitySummary(
            date, emptyList(), score, 1, 1, closed
        )
        val streak = DailyPlanEngine.consistencyStreak(
            listOf(summary(yesterday, .8, true), summary(today, .1, false)),
            today,
            .6
        )
        assertEquals(1, streak)
    }

    @Test fun closedTodayBelowThresholdResetsConsistencyStreak() {
        val yesterday = LocalDate.of(2026, 12, 8)
        val today = yesterday.plusDays(1)
        fun summary(date: LocalDate, score: Double, closed: Boolean) = AccountabilitySummary(
            date, emptyList(), score, 1, 1, closed
        )
        val streak = DailyPlanEngine.consistencyStreak(
            listOf(summary(yesterday, .8, true), summary(today, .4, true)),
            today,
            .6
        )
        assertEquals(0, streak)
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
