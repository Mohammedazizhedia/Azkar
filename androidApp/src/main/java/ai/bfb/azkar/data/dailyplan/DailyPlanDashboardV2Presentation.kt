package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.DailyPlanProjection
import ai.bfb.azkar.domain.dailyplan.PlanPlacement
import ai.bfb.azkar.domain.dailyplan.ProjectedPlanItem
import java.time.LocalDate

/**
 * Read-only presentation contract for the V2 dashboard.
 *
 * It groups projected rows without converting them to the historical task model.
 * Progress remains date-scoped and is passed through unchanged so each native
 * V2 renderer can interpret it without mutating reusable rules.
 */
sealed interface DailyPlanDashboardV2Presentation {
    val date: LocalDate

    data class Open(
        override val date: LocalDate,
        val sections: List<Section>,
        val progress: DailyPlanStagedProgressSnapshot,
        val routineRuleIds: List<String>,
        val scheduledRuleIds: List<String>,
        val legacyFallbackReason: String? = null
    ) : DailyPlanDashboardV2Presentation

    data class Closed(
        override val date: LocalDate,
        val snapshot: DailyPlanClosureSnapshot
    ) : DailyPlanDashboardV2Presentation

    data class ClosedV2(
        override val date: LocalDate,
        val snapshot: DailyPlanV2ClosureSnapshot
    ) : DailyPlanDashboardV2Presentation

    data class LegacyFallback(
        override val date: LocalDate,
        val reason: String
    ) : DailyPlanDashboardV2Presentation

    data class Section(
        val placement: PlanPlacement,
        val items: List<ProjectedPlanItem>
    )

    companion object {
        private val sectionOrder = listOf(
            PlanPlacement.MORNING,
            PlanPlacement.EVENING,
            PlanPlacement.THROUGHOUT_DAY,
            PlanPlacement.QURAN,
            PlanPlacement.PRAYER,
            PlanPlacement.UNSPECIFIED
        )

        fun from(source: DailyPlanDashboardSource): DailyPlanDashboardV2Presentation =
            when (source) {
                is DailyPlanDashboardSource.OpenV2 -> {
                    val projection = source.projection
                    // Bucket once instead of rescanning the full projection for
                    // every dashboard section on each presentation creation.
                    val itemsByPlacement = projection.items.groupBy { it.placement }
                    val sections = sectionOrder.mapNotNull { placement ->
                        itemsByPlacement[placement]
                            ?.takeIf { it.isNotEmpty() }
                            ?.let { Section(placement, it) }
                    }
                    Open(
                        date = source.date,
                        sections = sections,
                        progress = source.progress,
                        routineRuleIds = projection.routineRuleIds,
                        scheduledRuleIds = projection.scheduledRuleIds,
                        legacyFallbackReason = source.legacyFallbackReason
                    )
                }
                is DailyPlanDashboardSource.Closed ->
                    Closed(source.date, source.snapshot)
                is DailyPlanDashboardSource.ClosedV2 ->
                    ClosedV2(source.date, source.snapshot)
                is DailyPlanDashboardSource.LegacyFallback ->
                    LegacyFallback(source.date, source.reason)
            }
    }
}
