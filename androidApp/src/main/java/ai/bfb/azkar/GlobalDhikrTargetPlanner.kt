package ai.bfb.azkar

/**
 * Pure target and Daily Plan reconciliation calculations used by the main Settings
 * save path. Keeping these calculations independent of Compose makes the behavior
 * deterministic and regression-testable.
 */
internal object GlobalDhikrTargetPlanner {
    fun buildTargetUpdates(
        adhkar: List<Dhikr>,
        globalTarget: Int,
        categoryTargets: Map<String, Int>,
        subgroupTargets: Map<String, Int>,
        ijtihadiGroupTargets: Map<String, Int>,
        customTargets: Map<String, Boolean>,
        useIjtihadiCounts: Boolean,
        resolvedIjtihadiTargets: Map<String, Int> = emptyMap()
    ): Map<String, Int> = adhkar.mapNotNull { item ->
        val hasNormalGroupOverride =
            categoryTargets[item.categoryId] != null ||
                item.subgroupId?.let { subgroupTargets[it] } != null

        if (customTargets[item.id] == true ||
            (!useIjtihadiCounts && hasNormalGroupOverride)
        ) {
            null
        } else {
            val target = if (useIjtihadiCounts) {
                (resolvedIjtihadiTargets[item.id]
                    ?: item.subgroupId?.let { ijtihadiGroupTargets["subgroup:$it"] }
                    ?: ijtihadiGroupTargets["section:${item.categoryId}"]
                    ?: item.ijtihadiTarget
                    ?: item.initialTarget).coerceAtLeast(1)
            } else {
                globalTarget.coerceAtLeast(1)
            }
            item.id to target
        }
    }.toMap()

    fun buildCategoryTargetUpdates(
        adhkar: List<Dhikr>,
        categoryId: String,
        categoryTargets: Map<String, Int>,
        subgroupTargets: Map<String, Int>,
        ijtihadiGroupTargets: Map<String, Int>,
        customTargets: Map<String, Boolean>,
        useIjtihadiCounts: Boolean,
        resolvedIjtihadiTargets: Map<String, Int> = emptyMap()
    ): Map<String, Int> = adhkar.mapNotNull { item ->
        if (item.categoryId != categoryId || customTargets[item.id] == true) {
            null
        } else {
            val target = if (useIjtihadiCounts) {
                (resolvedIjtihadiTargets[item.id]
                    ?: item.subgroupId?.let { ijtihadiGroupTargets["subgroup:$it"] }
                    ?: ijtihadiGroupTargets["section:${item.categoryId}"]
                    ?: item.ijtihadiTarget
                    ?: item.initialTarget).coerceAtLeast(1)
            } else {
                (item.subgroupId?.let { subgroupTargets[it] }
                    ?: categoryTargets[item.categoryId]
                    ?: item.initialTarget).coerceAtLeast(1)
            }
            item.id to target
        }
    }.toMap()

    fun buildDailyPlanCompletionUpdates(
        adhkar: List<Dhikr>,
        requestedIds: Set<String>,
        targets: Map<String, Int>,
        dateScopedProgress: Map<String, Int>
    ): Map<String, Boolean> {
        if (requestedIds.isEmpty()) return emptyMap()
        val itemsById = adhkar.associateBy { it.id }
        return requestedIds.mapNotNull { id ->
            val item = itemsById[id] ?: return@mapNotNull null
            val target = (targets[id] ?: item.initialTarget).coerceAtLeast(1)
            id to ((dateScopedProgress[id] ?: 0).coerceAtLeast(0) >= target)
        }.toMap()
    }
}
