package ai.bfb.azkar.domain.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

class AdhkarLaunchRequestTest {
    private val date = LocalDate.of(2026, 12, 23)

    private fun returnToken(
        destination: AdhkarReturnDestination = AdhkarReturnDestination.HOME,
        planDate: LocalDate? = null
    ) = AdhkarReturnToken(destination = destination, planDate = planDate)

    @Test
    fun globalLaunchPreservesPlacementOrderAndTargetOverrides() {
        val request = AdhkarLaunchRequest(
            origin = AdhkarLaunchOrigin.HOME_SHORTCUT,
            orderedPlacementIds = listOf("placement-evening-2", "placement-evening-1"),
            canonicalDhikrIdsByPlacementId = mapOf(
                "placement-evening-2" to "dhikr-b",
                "placement-evening-1" to "dhikr-a"
            ),
            targetOverrides = mapOf("placement-evening-1" to 7),
            counterMode = AdhkarCounterMode.GLOBAL_PLACEMENT,
            returnToken = returnToken(),
            initialPlacementId = "placement-evening-2"
        )

        assertEquals(listOf("placement-evening-2", "placement-evening-1"), request.orderedPlacementIds)
        assertEquals(7, request.targetOverrides["placement-evening-1"])
        assertEquals("placement-evening-2", request.initialPlacementId)
        assertEquals(AdhkarCounterMode.GLOBAL_PLACEMENT, request.counterMode)
    }

    @Test
    fun notificationLaunchCarriesItsDailyPlanReturnDate() {
        val request = AdhkarLaunchRequest(
            origin = AdhkarLaunchOrigin.NOTIFICATION,
            orderedPlacementIds = listOf("p-1"),
            canonicalDhikrIdsByPlacementId = mapOf("p-1" to "d-1"),
            planDate = date,
            counterMode = AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT,
            returnToken = AdhkarReturnToken(
                destination = AdhkarReturnDestination.DAILY_PLAN,
                planDate = date,
                focusedPlacementId = "p-1"
            )
        )
        assertEquals(date, request.returnToken.planDate)
    }

    @Test
    fun dailyPlanLaunchRequiresDateContextAndCanonicalIdentityForEveryPlacement() {
        val request = AdhkarLaunchRequest(
            origin = AdhkarLaunchOrigin.DAILY_PLAN_TASK,
            orderedPlacementIds = listOf("p-1", "p-2"),
            canonicalDhikrIdsByPlacementId = mapOf("p-1" to "d-1", "p-2" to "d-1"),
            groupId = "daily-group",
            progressContextId = "daily-group-context",
            targetOverrides = mapOf("p-1" to 3, "p-2" to 5),
            planDate = date,
            taskProjectionId = "projection-1",
            taskId = "task-1",
            counterMode = AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT,
            returnToken = AdhkarReturnToken(
                destination = AdhkarReturnDestination.DAILY_PLAN,
                planDate = date,
                taskId = "task-1",
                groupId = "daily-group",
                scrollAnchorId = "task-1",
                scrollOffsetPx = 48,
                focusedPlacementId = "p-2"
            ),
            initialPlacementId = "p-2"
        )

        assertEquals(date, request.planDate)
        assertEquals("d-1", request.canonicalDhikrIdsByPlacementId["p-2"])
        assertEquals(48, request.returnToken.scrollOffsetPx)
    }

    @Test
    fun groupedDailyPlanLaunchPreservesAllTaskIdsAndSeparateGroupContext() {
        val request = AdhkarLaunchRequest(
            origin = AdhkarLaunchOrigin.DAILY_PLAN_TASK,
            orderedPlacementIds = listOf("p-1", "p-2"),
            canonicalDhikrIdsByPlacementId = mapOf("p-1" to "d-1", "p-2" to "d-2"),
            groupId = "user-group",
            progressContextId = "counter-context",
            planDate = date,
            taskIds = listOf("task-a", "task-b"),
            counterMode = AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT,
            returnToken = AdhkarReturnToken(
                destination = AdhkarReturnDestination.DAILY_PLAN,
                planDate = date,
                groupId = "user-group",
                scrollAnchorId = "task-a"
            )
        )

        assertEquals("user-group", request.groupId)
        assertEquals("counter-context", request.progressContextId)
        assertEquals(listOf("task-a", "task-b"), request.taskIds)
        assertEquals("user-group", request.returnToken.groupId)
        assertEquals("task-a", request.returnToken.scrollAnchorId)
    }

    @Test
    fun groupedLaunchRejectsDuplicateOrConflictingTaskIds() {
        fun request(taskId: String?, taskIds: List<String>) = AdhkarLaunchRequest(
            origin = AdhkarLaunchOrigin.DAILY_PLAN_TASK,
            orderedPlacementIds = listOf("p-1"),
            canonicalDhikrIdsByPlacementId = mapOf("p-1" to "d-1"),
            planDate = date,
            taskId = taskId,
            taskIds = taskIds,
            counterMode = AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT,
            returnToken = AdhkarReturnToken(
                destination = AdhkarReturnDestination.DAILY_PLAN,
                planDate = date
            )
        )

        assertThrows(IllegalArgumentException::class.java) {
            request(null, listOf("task-a", "task-a"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            request("task-a", listOf("task-b"))
        }
    }

    @Test
    fun notificationMustUseDateScopedPlanCounters() {
        assertThrows(IllegalArgumentException::class.java) {
            AdhkarLaunchRequest(
                origin = AdhkarLaunchOrigin.NOTIFICATION,
                orderedPlacementIds = listOf("p-1"),
                canonicalDhikrIdsByPlacementId = mapOf("p-1" to "d-1"),
                counterMode = AdhkarCounterMode.GLOBAL_PLACEMENT,
                returnToken = returnToken()
            )
        }
    }

    @Test
    fun dailyPlanRequestRejectsMissingDateOrCanonicalMappingAndAllowsDateWideContext() {
        assertThrows(IllegalArgumentException::class.java) {
            AdhkarLaunchRequest(
                origin = AdhkarLaunchOrigin.DAILY_PLAN_TASK,
                orderedPlacementIds = listOf("p-1"),
                canonicalDhikrIdsByPlacementId = mapOf("p-1" to "d-1"),
                progressContextId = "ctx",
                counterMode = AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT,
                returnToken = returnToken()
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            AdhkarLaunchRequest(
                origin = AdhkarLaunchOrigin.DAILY_PLAN_TASK,
                orderedPlacementIds = listOf("p-1", "p-2"),
                canonicalDhikrIdsByPlacementId = mapOf("p-1" to "d-1"),
                progressContextId = "ctx",
                planDate = date,
                counterMode = AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT,
                returnToken = returnToken()
            )
        }
        val dateWide = AdhkarLaunchRequest(
            origin = AdhkarLaunchOrigin.DAILY_PLAN_TASK,
            orderedPlacementIds = listOf("p-1"),
            canonicalDhikrIdsByPlacementId = mapOf("p-1" to "d-1"),
            planDate = date,
            counterMode = AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT,
            returnToken = returnToken()
        )
        assertEquals(null, dateWide.progressContextId)
    }

    @Test
    fun rejectsDuplicateOrUnknownPlacementReferencesAndNegativeTargets() {
        fun request(
            placements: List<String> = listOf("p-1"),
            targets: Map<String, Int> = emptyMap(),
            initial: String? = null
        ) = AdhkarLaunchRequest(
            origin = AdhkarLaunchOrigin.ADHKAR_LANDING,
            orderedPlacementIds = placements,
            canonicalDhikrIdsByPlacementId = emptyMap(),
            targetOverrides = targets,
            counterMode = AdhkarCounterMode.GLOBAL_PLACEMENT,
            returnToken = returnToken(),
            initialPlacementId = initial
        )

        assertThrows(IllegalArgumentException::class.java) { request(placements = listOf("p-1", "p-1")) }
        assertThrows(IllegalArgumentException::class.java) { request(targets = mapOf("unknown" to 3)) }
        assertThrows(IllegalArgumentException::class.java) { request(targets = mapOf("p-1" to -1)) }
        assertThrows(IllegalArgumentException::class.java) { request(initial = "unknown") }
    }

    @Test
    fun dailyPlanLaunchRejectsMismatchedReturnDateAndUnknownReturnFocus() {
        assertThrows(IllegalArgumentException::class.java) {
            AdhkarLaunchRequest(
                origin = AdhkarLaunchOrigin.DAILY_PLAN_TASK,
                orderedPlacementIds = listOf("p-1"),
                canonicalDhikrIdsByPlacementId = mapOf("p-1" to "d-1"),
                planDate = date,
                counterMode = AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT,
                returnToken = AdhkarReturnToken(
                    destination = AdhkarReturnDestination.DAILY_PLAN,
                    planDate = date.plusDays(1)
                )
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            AdhkarLaunchRequest(
                origin = AdhkarLaunchOrigin.DAILY_PLAN_TASK,
                orderedPlacementIds = listOf("p-1"),
                canonicalDhikrIdsByPlacementId = mapOf("p-1" to "d-1"),
                planDate = date,
                counterMode = AdhkarCounterMode.DAILY_PLAN_DATE_CONTEXT,
                returnToken = AdhkarReturnToken(
                    destination = AdhkarReturnDestination.DAILY_PLAN,
                    planDate = date,
                    focusedPlacementId = "missing"
                )
            )
        }
    }

    @Test
    fun dailyPlanReturnTokenMustKeepItsOriginalDate() {
        assertThrows(IllegalArgumentException::class.java) {
            AdhkarReturnToken(destination = AdhkarReturnDestination.DAILY_PLAN)
        }
    }
}
