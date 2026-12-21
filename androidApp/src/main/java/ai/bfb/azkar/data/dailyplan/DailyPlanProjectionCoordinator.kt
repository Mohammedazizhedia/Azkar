package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.DailyPlanProjection
import ai.bfb.azkar.domain.dailyplan.DailyPlanProjectionEngine
import java.time.LocalDate

/**
 * Production boundary for composing V2 rules for one selected date.
 * Closed dates are immutable. Verified migration may supply a separate V2
 * projection for historical dates; corruption and incomplete staged migrations
 * remain fail-closed without opening another dashboard.
 */
sealed interface DailyPlanDateResolution {
    data class Open(
        val projection: DailyPlanProjection,
        val progress: DailyPlanStagedProgressSnapshot = DailyPlanStagedProgressSnapshot(emptyList(), emptyMap())
    ) : DailyPlanDateResolution
    /**
     * Historical data has not passed the verified migration gate. The V2
     * projection remains separate and editable; no unverified conversion or
     * alternate dashboard route is exposed.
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
