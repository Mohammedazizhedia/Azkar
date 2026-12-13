package ai.bfb.azkar.domain.groups

/**
 * Resolves selected user-owned groups against the hierarchical V2 tree.
 *
 * Selecting a root includes its direct members and every direct subgroup member;
 * selecting a subgroup includes only that subgroup's members. IDs are stable
 * Dhikr IDs and are de-duplicated when selections overlap.
 */
object UserDhikrGroupTreeSelection {
    /**
     * Returns group members in the exact user-defined order: group tree position,
     * then each group's member order. Root selection includes its direct members
     * followed by its subgroups. Duplicate membership is emitted only once.
     */
    fun resolveDhikrIdsInDisplayOrder(
        tree: UserDhikrGroupTree,
        selectedGroupIds: Set<String>
    ): List<String> {
        if (selectedGroupIds.isEmpty()) return emptyList()
        val selectedRoots = tree.groups.asSequence()
            .filter { it.parentId == null && it.id in selectedGroupIds }
            .map { it.id }
            .toSet()
        val selectedGroups = UserDhikrGroupTreeValidator.ordered(tree.groups).filter { group ->
            group.id in selectedGroupIds ||
                (group.parentId != null && group.parentId in selectedRoots)
        }
        return selectedGroups.flatMap { it.dhikrIds }.distinct()
    }

    fun resolveDhikrIds(
        tree: UserDhikrGroupTree,
        selectedGroupIds: Set<String>
    ): Set<String> = resolveDhikrIdsInDisplayOrder(tree, selectedGroupIds).toSet()
}
