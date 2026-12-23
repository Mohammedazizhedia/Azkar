package ai.bfb.azkar.domain.navigation

import java.time.LocalDate

/** Where a dhikr-reading session was requested from. */
enum class AdhkarLaunchOrigin {
    HOME_SHORTCUT,
    ADHKAR_LANDING,
    DAILY_PLAN_TASK,
    PRAYER_POST_PRAYER,
    NOTIFICATION,
    WIDGET,
    BUBBLE
}

/** Selects the existing progress ledger; these modes must never be merged. */
enum class AdhkarCounterMode {
    GLOBAL_PLACEMENT,
    DAILY_PLAN_DATE_CONTEXT
}

/** Destination to restore after the reader is closed. */
enum class AdhkarReturnDestination {
    HOME,
    ADHKAR,
    PRAYER,
    QURAN,
    DAILY_PLAN
}

/**
 * Minimal restoration state captured before opening the reader.
 * Scroll offset is in pixels and is optional when the source screen has no list.
 */
data class AdhkarReturnToken(
    val destination: AdhkarReturnDestination,
    val planDate: LocalDate? = null,
    val taskId: String? = null,
    val groupId: String? = null,
    val scrollAnchorId: String? = null,
    val scrollOffsetPx: Int? = null,
    val focusedPlacementId: String? = null
) {
    init {
        require(taskId == null || taskId.isNotBlank())
        require(groupId == null || groupId.isNotBlank())
        require(scrollAnchorId == null || scrollAnchorId.isNotBlank())
        require(scrollOffsetPx == null || scrollOffsetPx >= 0)
        require(focusedPlacementId == null || focusedPlacementId.isNotBlank())
        if (destination == AdhkarReturnDestination.DAILY_PLAN) {
            require(planDate != null) { "Daily Plan return requires its original date." }
        }
    }
}

/**
 * Immutable launch contract shared by every entry point into the new Adhkar reader.
 *
 * Placement IDs remain the UI/order identity. Canonical IDs are supplied separately
 * because the Daily Plan ledger is keyed by canonical dhikr ID plus progress context.
 */
data class AdhkarLaunchRequest(
    val origin: AdhkarLaunchOrigin,
    val orderedPlacementIds: List<String>,
    val canonicalDhikrIdsByPlacementId: Map<String, String>,
    val collectionId: String? = null,
    val groupId: String? = null,
    val progressContextId: String? = null,
    val targetOverrides: Map<String, Int> = emptyMap(),
    val planDate: LocalDate? = null,
    val taskProjectionId: String? = null,
    val taskId: String? = null,
    val taskIds: List<String> = taskId?.let { listOf(it) }.orEmpty(),
    val counterMode: AdhkarCounterMode,
    val returnToken: AdhkarReturnToken,
    val initialPlacementId: String? = null
) {
    init {
        require(orderedPlacementIds.isNotEmpty()) { "A reader launch needs at least one placement." }
        require(orderedPlacementIds.all(String::isNotBlank))
        require(orderedPlacementIds.distinct().size == orderedPlacementIds.size) {
            "Placement IDs must be unique while preserving their requested order."
        }
        require(canonicalDhikrIdsByPlacementId.keys.all { it in orderedPlacementIds }) {
            "Canonical identity may only be supplied for a requested placement."
        }
        require(canonicalDhikrIdsByPlacementId.values.all(String::isNotBlank))
        require(collectionId == null || collectionId.isNotBlank())
        require(groupId == null || groupId.isNotBlank())
        require(progressContextId == null || progressContextId.isNotBlank())
        require(targetOverrides.keys.all { it in orderedPlacementIds }) {
            "Target overrides must reference requested placement IDs."
        }
        require(targetOverrides.values.all { it >= 0 }) { "Targets cannot be negative." }
        require(taskProjectionId == null || taskProjectionId.isNotBlank())
        require(taskId == null || taskId.isNotBlank())
        require(taskIds.all(String::isNotBlank))
        require(taskIds.distinct().size == taskIds.size) { "Task IDs must be unique." }
        require(taskId == null || taskIds.isEmpty() || taskIds == listOf(taskId)) {
            "A singular task ID must agree with the task ID collection."
        }
        require(initialPlacementId == null || initialPlacementId in orderedPlacementIds)
        require(returnToken.focusedPlacementId == null || returnToken.focusedPlacementId in orderedPlacementIds) {
            "Return focus must reference a placement in this reader session."
        }

        when (counterMode) {
            AdhkarCounterMode.GLOBAL_PLACEMENT -> {
                require(planDate == null) { "Global counters cannot carry a Daily Plan date." }
                require(progressContextId == null) { "Global counters cannot carry a plan progress context." }
                require(taskProjectionId == null && taskId == null && taskIds.isEmpty()) {
                    "Global counters cannot be attached to a Daily Plan task."
                }
                require(returnToken.destination != AdhkarReturnDestination.DAILY_PLAN) {
                    "A Daily Plan return must use the Daily Plan progress ledger."
                }
            }
            AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT -> {
                require(planDate != null) { "Daily Plan counters require the captured task date." }
                require(progressContextId == null || progressContextId.isNotBlank()) {
                    "A Daily Plan progress context must be null or non-blank."
                }
                require(canonicalDhikrIdsByPlacementId.keys.containsAll(orderedPlacementIds)) {
                    "Daily Plan counters require canonical identity for every placement."
                }
                if (returnToken.destination == AdhkarReturnDestination.DAILY_PLAN) {
                    require(returnToken.planDate == planDate) {
                        "The Daily Plan return date must match the captured session date."
                    }
                }
            }
        }
        if (origin == AdhkarLaunchOrigin.NOTIFICATION) {
            require(counterMode == AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT) {
                "Daily Plan notifications must open a date-scoped session."
            }
            require(returnToken.destination == AdhkarReturnDestination.DAILY_PLAN) {
                "Daily Plan notifications must return to their Daily Plan date."
            }
        }
    }
}
