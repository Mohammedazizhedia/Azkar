package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.DailyPlanProjection
import ai.bfb.azkar.domain.dailyplan.PlanDateOverride
import java.time.LocalDate

/**
 * Lossless boundary between the V2 resolver and the dashboard.
 *
 * This deliberately does not convert V2 items into V1 DailyPlanTask values:
 * V1 task details, grouped Dhikr membership, prayer subtasks and Quran targets
 * cannot be reconstructed from a PlanItem without dropping information.
 *
 * The dashboard renders OpenV2 only after this adapter validates the selected
 * date. Verified migration metadata may accompany an independent V2 projection;
 * unresolved dates remain unavailable in the V2 workspace. Closed dates expose
 * only their immutable closure snapshot.
 */
sealed interface DailyPlanDashboardSource {
    val date: LocalDate

    companion object {
        fun fromResolution(date: LocalDate, resolution: DailyPlanDateResolution): DailyPlanDashboardSource =
            when (resolution) {
                is DailyPlanDateResolution.Open ->
                    if (resolution.projection.date == date) {
                        OpenV2(date, resolution.projection, resolution.progress)
                    } else {
                        LegacyFallback(date, "تاريخ إسقاط V2 لا يطابق التاريخ المحدد.")
                    }
                is DailyPlanDateResolution.OpenWithLegacyFallback ->
                    if (resolution.projection.date == date && resolution.legacyReason.isNotBlank()) {
                        OpenV2(date, resolution.projection, resolution.progress, resolution.legacyReason)
                    } else {
                        LegacyFallback(date, "تعذر التحقق من بيانات هذا اليوم في مساحة الخطة الحالية.")
                    }
                is DailyPlanDateResolution.Closed ->
                    if (resolution.snapshot.date == date) {
                        Closed(date, resolution.snapshot)
                    } else {
                        LegacyFallback(date, "تاريخ سجل الإغلاق لا يطابق التاريخ المحدد.")
                    }
                is DailyPlanDateResolution.ClosedV2 ->
                    if (resolution.snapshot.date == date) {
                        ClosedV2(date, resolution.snapshot)
                    } else {
                        LegacyFallback(date, "تاريخ سجل إغلاق V2 لا يطابق التاريخ المحدد.")
                    }
                is DailyPlanDateResolution.LegacyFallback ->
                    LegacyFallback(date, resolution.reason.ifBlank { "تعذر التحقق من بيانات V2." })
            }
    }

    data class OpenV2(
        override val date: LocalDate,
        val projection: DailyPlanProjection,
        val progress: DailyPlanStagedProgressSnapshot,
        val legacyFallbackReason: String? = null
    ) : DailyPlanDashboardSource {
        init {
            require(projection.date == date) { "V2 projection date does not match dashboard date." }
        }
    }

    data class Closed(
        override val date: LocalDate,
        val snapshot: DailyPlanClosureSnapshot
    ) : DailyPlanDashboardSource {
        init {
            require(snapshot.date == date) { "Closure snapshot date does not match dashboard date." }
        }
    }

    data class ClosedV2(
        override val date: LocalDate,
        val snapshot: DailyPlanV2ClosureSnapshot
    ) : DailyPlanDashboardSource {
        init {
            require(snapshot.date == date) { "V2 closure snapshot date does not match dashboard date." }
        }
    }

    data class LegacyFallback(
        override val date: LocalDate,
        val reason: String
    ) : DailyPlanDashboardSource {
        init {
            require(reason.isNotBlank())
        }
    }
}

/**
 * Resolves the exact selected date without mutating either store.
 * Any exception or incomplete migration remains an unavailable-date result; it is
 * never represented as an empty V2 plan or routed to another dashboard.
 */
class DailyPlanDashboardSourceResolver(
    private val coordinator: DailyPlanProjectionCoordinator
) {
    fun resolve(date: LocalDate): DailyPlanDashboardSource =
        runCatching { coordinator.resolve(date) }
            .fold(
                onSuccess = { resolution ->
                    DailyPlanDashboardSource.fromResolution(date, resolution)
                },
                onFailure = { failure ->
                    DailyPlanDashboardSource.LegacyFallback(
                        date,
                        failure.message ?: failure.javaClass.simpleName
                    )
                }
            )
}
