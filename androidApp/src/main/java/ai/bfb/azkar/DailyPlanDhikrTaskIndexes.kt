package ai.bfb.azkar

/**
 * Precomputed lookups used by the daily-plan dashboard.
 *
 * Summary grouping intentionally normalizes blank labels, while row ordering
 * retains the exact detail key used by the original row-level lookup.
 */
internal data class DailyPlanDhikrTaskIndexes(
    val summaryGroups: Map<String, List<DailyPlanTask>>,
    val tasksByDetail: Map<String, List<DailyPlanTask>>,
    private val positionsByDetailAndTaskId: Map<Pair<String, String>, Int>
) {
    fun positionOf(task: DailyPlanTask): Int =
        positionsByDetailAndTaskId[task.detail to task.id] ?: -1
}

internal fun buildDailyPlanDhikrTaskIndexes(
    tasks: List<DailyPlanTask>
): DailyPlanDhikrTaskIndexes {
    val dhikrTasks = tasks.filter { it.dhikrId != null }
    val tasksByDetail = dhikrTasks.groupBy { it.detail }
    val summaryGroups = dhikrTasks.groupBy { it.detail.ifBlank { "أذكار أخرى" } }
    val positions = LinkedHashMap<Pair<String, String>, Int>()

    tasksByDetail.forEach { (detail, group) ->
        group.forEachIndexed { index, task ->
            // Match indexOfFirst semantics even if malformed/legacy data repeats an ID.
            positions.putIfAbsent(detail to task.id, index)
        }
    }

    return DailyPlanDhikrTaskIndexes(
        summaryGroups = summaryGroups,
        tasksByDetail = tasksByDetail,
        positionsByDetailAndTaskId = positions
    )
}
