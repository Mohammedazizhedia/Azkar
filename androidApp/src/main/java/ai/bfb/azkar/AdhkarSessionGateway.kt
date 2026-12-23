package ai.bfb.azkar

import ai.bfb.azkar.data.counter.SharedPreferencesCounterProgressRepository
import ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgressStore
import ai.bfb.azkar.domain.navigation.AdhkarCounterMode
import ai.bfb.azkar.domain.navigation.AdhkarLaunchRequest

/** Counter operations exposed to the Adhkar reader; storage identity stays behind the gateway. */
enum class AdhkarCounterAction {
    INCREMENT,
    DECREMENT,
    RESET,
    SET
}

/**
 * A reader session talks to exactly one progress ledger.
 * placementId is always the UI identity, even when a Daily Plan ledger resolves it to a
 * canonical dhikr ID and a date/group context.
 */
interface AdhkarSessionGateway {
    fun count(placementId: String): Int

    fun apply(
        placementId: String,
        eventId: String,
        action: AdhkarCounterAction,
        requestedCount: Int? = null,
        adjustTotal: Boolean = true
    ): Int
}

/** Ordinary Adhkar progress, persisted under the unchanged progress_<placementId> keys. */
class GlobalPlacementAdhkarSessionGateway(
    private val repository: SharedPreferencesCounterProgressRepository
) : AdhkarSessionGateway {
    override fun count(placementId: String): Int = repository.load(placementId)

    override fun apply(
        placementId: String,
        eventId: String,
        action: AdhkarCounterAction,
        requestedCount: Int?,
        adjustTotal: Boolean
    ): Int {
        require(eventId.isNotBlank()) { "Counter event ID must not be blank." }
        val current = repository.load(placementId)
        val next = when (action) {
            AdhkarCounterAction.INCREMENT -> Math.addExact(current, 1)
            AdhkarCounterAction.DECREMENT -> (current - 1).coerceAtLeast(0)
            AdhkarCounterAction.RESET -> 0
            AdhkarCounterAction.SET -> requireNotNull(requestedCount) {
                "SET requires a non-negative count."
            }.also { require(it >= 0) { "SET requires a non-negative count." } }
        }
        repository.save(placementId, next)
        return next
    }
}

/**
 * Daily Plan progress, always scoped to the launch's captured date and context.
 * The canonical ID is resolved from the placement map; no global counter is read or written.
 */
class DailyPlanAdhkarSessionGateway(
    request: AdhkarLaunchRequest,
    private val store: DailyPlanDhikrProgressStore
) : AdhkarSessionGateway {
    private val date = requireNotNull(request.planDate) {
        "Daily Plan session requires the date captured at launch."
    }
    private val contextId = request.progressContextId
    private val canonicalIds = request.canonicalDhikrIdsByPlacementId.toMap()

    init {
        require(request.counterMode == AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT) {
            "Daily Plan gateway cannot serve a global-counter launch."
        }
        require(canonicalIds.keys.containsAll(request.orderedPlacementIds)) {
            "Daily Plan session is missing canonical dhikr identities."
        }
    }

    override fun count(placementId: String): Int =
        store.load(date).count(canonicalId(placementId), contextId)

    override fun apply(
        placementId: String,
        eventId: String,
        action: AdhkarCounterAction,
        requestedCount: Int?,
        adjustTotal: Boolean
    ): Int {
        val storeAction = when (action) {
            AdhkarCounterAction.INCREMENT -> DailyPlanDhikrProgressStore.Action.INCREMENT
            AdhkarCounterAction.DECREMENT -> DailyPlanDhikrProgressStore.Action.DECREMENT
            AdhkarCounterAction.RESET -> DailyPlanDhikrProgressStore.Action.RESET
            AdhkarCounterAction.SET -> DailyPlanDhikrProgressStore.Action.SET
        }
        return store.apply(
            date = date,
            dhikrId = canonicalId(placementId),
            eventId = eventId,
            action = storeAction,
            requestedCount = requestedCount,
            contextId = contextId,
            adjustTotal = adjustTotal
        )
    }

    private fun canonicalId(placementId: String): String =
        requireNotNull(canonicalIds[placementId]) {
            "Placement $placementId is not part of this Daily Plan reader session."
        }
}

/** Creates the one permitted gateway for the launch's selected counter mode. */
object AdhkarSessionGatewayFactory {
    fun create(
        request: AdhkarLaunchRequest,
        globalRepository: SharedPreferencesCounterProgressRepository,
        dailyPlanStore: DailyPlanDhikrProgressStore
    ): AdhkarSessionGateway = when (request.counterMode) {
        AdhkarCounterMode.GLOBAL_PLACEMENT ->
            GlobalPlacementAdhkarSessionGateway(globalRepository)
        AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT ->
            DailyPlanAdhkarSessionGateway(request, dailyPlanStore)
    }
}
