package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.dailyplan.DailyPlanProjection
import ai.bfb.azkar.domain.dailyplan.DailyPlanProjectionEngine
import java.time.LocalDate

/**
 * Production boundary for composing V2 rules for one selected date.
 * It is deliberately read-only and refuses to project over immutable closed-day history.
 * The legacy dashboard remains authoritative until a parity-verified migration is approved.
 */
sealed interface DailyPlanDateResolution {
    data class Open(val projection: DailyPlanProjection) : DailyPlanDateResolution
    data class Closed(val snapshot: DailyPlanClosureSnapshot) : DailyPlanDateResolution
}

class DailyPlanProjectionCoordinator(
    private val ruleStore: DailyPlanRuleStore,
    private val closureStore: DailyPlanClosureStore
) {
    @Synchronized
    fun resolve(date: LocalDate): DailyPlanDateResolution {
        DailyPlanMutationLock.withLock {
        val closed = closureStore.load(date)
        if (closed != null) return DailyPlanDateResolution.Closed(closed)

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
