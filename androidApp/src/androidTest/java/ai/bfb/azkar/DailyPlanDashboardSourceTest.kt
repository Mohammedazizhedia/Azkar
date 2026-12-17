package ai.bfb.azkar

import ai.bfb.azkar.data.dailyplan.DailyPlanClosureSnapshot
import ai.bfb.azkar.data.dailyplan.DailyPlanV2ClosureSnapshot
import ai.bfb.azkar.data.dailyplan.DailyPlanDashboardSource
import ai.bfb.azkar.data.dailyplan.DailyPlanDateResolution
import ai.bfb.azkar.data.dailyplan.DailyPlanStagedProgressSnapshot
import ai.bfb.azkar.domain.dailyplan.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyPlanDashboardSourceTest {
    private val date = LocalDate.of(2098, 8, 17)

    @Test fun openResolutionRetainsProjectionAndProgressWithoutFlatteningItems() {
        val item = PlanItem(
            id = "quran-pages",
            axis = PlanAxis.QURAN,
            title = "ورد القرآن",
            target = 12,
            scheduledAt = "08:30"
        )
        val projection = DailyPlanProjection(
            date = date,
            items = listOf(
                ProjectedPlanItem(
                    projectionId = "routine-quran:quran-pages",
                    item = item,
                    placement = PlanPlacement.QURAN,
                    origin = PlanRuleOrigin.ROUTINE,
                    sourceRuleId = "routine-quran"
                )
            ),
            routineRuleIds = listOf("routine-quran"),
            scheduledRuleIds = emptyList()
        )
        val progress = DailyPlanStagedProgressSnapshot(
            quranPageProgress = emptyList(),
            taskProgress = emptyMap()
        )

        val source = DailyPlanDashboardSource.fromResolution(
            date,
            DailyPlanDateResolution.Open(projection, progress)
        )

        assertTrue(source is DailyPlanDashboardSource.OpenV2)
        source as DailyPlanDashboardSource.OpenV2
        assertSame(projection, source.projection)
        assertSame(progress, source.progress)
        assertSame(item, source.projection.items.single().item)
        assertEquals(PlanPlacement.QURAN, source.projection.items.single().placement)
        assertEquals("routine-quran", source.projection.items.single().sourceRuleId)
    }

    @Test fun closedResolutionRetainsTheExactImmutableSnapshot() {
        val snapshot = DailyPlanClosureSnapshot(
            date = date,
            timezoneId = "UTC",
            closedAtEpochMillis = 4_000_000_000_000,
            planJson = "[]",
            axisScores = emptyList(),
            overallScore = 0.0,
            recordedItemCount = 0,
            totalItemCount = 0
        )

        val source = DailyPlanDashboardSource.fromResolution(
            date,
            DailyPlanDateResolution.Closed(snapshot)
        )

        assertTrue(source is DailyPlanDashboardSource.Closed)
        assertSame(snapshot, (source as DailyPlanDashboardSource.Closed).snapshot)
    }


    @Test fun v2ClosedResolutionRetainsTheExactImmutableSnapshot() {
        val snapshot = DailyPlanV2ClosureSnapshot(
            date = date,
            timezoneId = "Africa/Cairo",
            closedAtEpochMillis = 4_000_000_000_100,
            projectionJson = "[]",
            progressJson = "{}",
            prayerAccountabilityJson = "{}",
            axisScoresJson = "[]",
            overallScore = 0.0,
            recordedItemCount = 0,
            totalItemCount = 0,
            scoringAlgorithmVersion = 1
        )
        val source = DailyPlanDashboardSource.fromResolution(date, DailyPlanDateResolution.ClosedV2(snapshot))
        assertTrue(source is DailyPlanDashboardSource.ClosedV2)
        assertSame(snapshot, (source as DailyPlanDashboardSource.ClosedV2).snapshot)
    }

    @Test fun explicitFallbackNeverBecomesAnEmptyV2Plan() {
        val source = DailyPlanDashboardSource.fromResolution(
            date,
            DailyPlanDateResolution.LegacyFallback("لا يوجد سجل ترحيل موثّق.")
        )

        assertTrue(source is DailyPlanDashboardSource.LegacyFallback)
        assertEquals("لا يوجد سجل ترحيل موثّق.", (source as DailyPlanDashboardSource.LegacyFallback).reason)
    }

    @Test fun mismatchedDatesFailClosedToLegacy() {
        val otherDate = date.plusDays(1)
        val projection = DailyPlanProjection(
            date = otherDate,
            items = emptyList(),
            routineRuleIds = emptyList(),
            scheduledRuleIds = emptyList()
        )

        val source = DailyPlanDashboardSource.fromResolution(
            date,
            DailyPlanDateResolution.Open(
                projection,
                DailyPlanStagedProgressSnapshot(emptyList(), emptyMap())
            )
        )

        assertTrue(source is DailyPlanDashboardSource.LegacyFallback)
        assertTrue((source as DailyPlanDashboardSource.LegacyFallback).reason.isNotBlank())
    }
}
