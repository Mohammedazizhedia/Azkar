package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.DailyPlanProjection
import ai.bfb.azkar.domain.dailyplan.DailyPlanProjectionEngine
import java.time.LocalDate

/**
 * Production boundary for composing V2 rules for one selected date.
 * Closed dates are immutable. Safely unmigrated V1 dates may expose a separate V2
 * projection with an explicit legacy notice; corruption and incomplete staged
 * migrations remain fail-closed.
 */
sealed interface DailyPlanDateResolution {
    data class Open(
        val projection: DailyPlanProjection,
        val progress: DailyPlanStagedProgressSnapshot = DailyPlanStagedProgressSnapshot(emptyList(), emptyMap())
    ) : DailyPlanDateResolution
    /**
     * V1 data exists but has not passed the verified migration gate. V2 remains
     * independently editable while the unchanged legacy plan stays available
     * through its explicit legacy route; no automatic conversion is performed.
     */
    data class OpenWithLegacyFallback(
        val projection: DailyPlanProjection,
        val progress: DailyPlanStagedProgressSnapshot,
        val legacyReason: String
    ) : DailyPlanDateResolution
    data class Closed(val snapshot: DailyPlanClosureSnapshot) : DailyPlanDateResolution
    data class ClosedV2(val snapshot: DailyPlanV2ClosureSnapshot) : DailyPlanDateResolution
    data class LegacyFallback(val reason: String) : DailyPlanDateResolution
}

class DailyPlanProjectionCoordinator(
    private val ruleStore: DailyPlanRuleStore,
    private val closureStore: DailyPlanClosureStore,
    private val verifiedMigrationReader: DailyPlanVerifiedMigrationReader? = null
) {
    fun resolve(date: LocalDate): DailyPlanDateResolution {
        DailyPlanMutationLock.withLock {
            closureStore.loadV2Snapshot(date)?.let {
                return DailyPlanDateResolution.ClosedV2(it)
            }
            val closed = closureStore.load(date)
            if (closed != null) return DailyPlanDateResolution.Closed(closed)
            if (verifiedMigrationReader != null) return verifiedMigrationReader.resolve(date)

            val rules = ruleStore.load()
            val override = rules.dateOverrides.singleOrNull { it.date == date }
            return DailyPlanDateResolution.Open(
                DailyPlanProjectionEngine.project(
                    date = date,
                    routines = rules.routines,
                    scheduledRules = rules.scheduledRules,
                    override = override
                )
            )
        }
    }
}
