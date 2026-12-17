package ai.bfb.azkar

import ai.bfb.azkar.data.dailyplan.DailyPlanClosureSnapshot
import ai.bfb.azkar.data.dailyplan.DailyPlanV2ClosureSnapshot
import ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSource
import ai.bfb.azkar.data.dailyplan.DailyPlanDashboardV2Presentation
import ai.bfb.azkar.data.dailyplan.DailyPlanStagedProgressSnapshot
import ai.bfb.azkar.domain.dailyplan.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyPlanDashboardV2PresentationTest {
    private val date = LocalDate.of(2098, 8, 18)

    @Test fun openPresentationGroupsRowsInStableDashboardOrderWithoutFlattening() {
        val morning = ProjectedPlanItem(
            "morning:one", PlanItem("one", PlanAxis.ADHKAR, "ذكر الصباح"),
            PlanPlacement.MORNING, PlanRuleOrigin.ROUTINE, "morning"
        )
        val quran = ProjectedPlanItem(
            "quran:pages", PlanItem("pages", PlanAxis.QURAN, "ورد القرآن"),
            PlanPlacement.QURAN, PlanRuleOrigin.SCHEDULED, "quran"
        )
        val evening = ProjectedPlanItem(
            "evening:one", PlanItem("evening", PlanAxis.ADHKAR, "ذكر المساء"),
            PlanPlacement.EVENING, PlanRuleOrigin.ROUTINE, "evening"
        )
        val projection = DailyPlanProjection(
            date, listOf(quran, evening, morning), listOf("morning", "evening"), listOf("quran")
        )
        val progress = DailyPlanStagedProgressSnapshot(
            quranPageProgress = emptyList(), taskProgress = emptyMap()
        )

        val presentation = DailyPlanDashboardV2Presentation.from(
            DailyPlanDashboardSource.OpenV2(date, projection, progress)
        )

        assertTrue(presentation is DailyPlanDashboardV2Presentation.Open)
        val open = presentation as DailyPlanDashboardV2Presentation.Open
        assertEquals(
            listOf(PlanPlacement.MORNING, PlanPlacement.EVENING, PlanPlacement.QURAN),
            open.sections.map { it.placement }
        )
        assertEquals(listOf(morning, evening, quran), open.sections.flatMap { it.items })
        assertSame(progress, open.progress)
        assertEquals(listOf("morning", "evening"), open.routineRuleIds)
        assertEquals(listOf("quran"), open.scheduledRuleIds)
    }

    @Test fun closedPresentationKeepsTheExactFrozenSnapshot() {
        val snapshot = DailyPlanClosureSnapshot(
            date, "UTC", 4_000_000_000_000, "[]", emptyList(), 0.0, 0, 0
        )
        val presentation = DailyPlanDashboardV2Presentation.from(
            DailyPlanDashboardSource.Closed(date, snapshot)
        )
        assertTrue(presentation is DailyPlanDashboardV2Presentation.Closed)
        assertSame(snapshot, (presentation as DailyPlanDashboardV2Presentation.Closed).snapshot)
    }


    @Test fun v2ClosedPresentationKeepsTheExactFrozenSnapshot() {
        val snapshot = DailyPlanV2ClosureSnapshot(
            date = date,
            timezoneId = "Africa/Cairo",
            closedAtEpochMillis = 4_000_000_000_200,
            projectionJson = "[]",
            progressJson = "{}",
            prayerAccountabilityJson = "{}",
            axisScoresJson = "[]",
            overallScore = 0.0,
            recordedItemCount = 0,
            totalItemCount = 0,
            scoringAlgorithmVersion = 1
        )
        val presentation = DailyPlanDashboardV2Presentation.from(
            DailyPlanDashboardSource.ClosedV2(date, snapshot)
        )
        assertTrue(presentation is DailyPlanDashboardV2Presentation.ClosedV2)
        assertSame(snapshot, (presentation as DailyPlanDashboardV2Presentation.ClosedV2).snapshot)
    }

    @Test fun fallbackRemainsExplicitAndNeverAppearsAsAnEmptyOpenPlan() {
        val presentation = DailyPlanDashboardV2Presentation.from(
            DailyPlanDashboardSource.LegacyFallback(date, "بيانات الصلاة لم تدخل الترحيل.")
        )
        assertTrue(presentation is DailyPlanDashboardV2Presentation.LegacyFallback)
        assertEquals(
            "بيانات الصلاة لم تدخل الترحيل.",
            (presentation as DailyPlanDashboardV2Presentation.LegacyFallback).reason
        )
    }
}
