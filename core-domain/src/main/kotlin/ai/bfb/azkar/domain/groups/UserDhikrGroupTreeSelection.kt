package ai.bfb.azkar.domain.groups

/**
 * Resolves selected user-owned groups against the hierarchical V2 tree.
 *
 * Selecting a root includes its direct members and every direct subgroup member;
 * selecting a subgroup includes only that subgroup's members. IDs are stable
 * Dhikr IDs and are de-duplicated when selections overlap.
 */
object UserDhikrGroupTreeSelection {
    fun resolveDhikrIds(
        tree: UserDhikrGroupTree,
        selectedGroupIds: Set<String>
    ): Set<String> {
        if (selectedGroupIds.isEmpty()) return emptySet()
        val selectedRoots = tree.groups.asSequence()
            .filter { it.parentId == null && it.id in selectedGroupIds }
            .map { it.id }
            .toSet()

        return tree.groups.asSequence()
            .filter { group ->
                group.id in selectedGroupIds ||
                    (group.parentId != null && group.parentId in selectedRoots)
            }
            .flatMap { it.dhikrIds.asSequence() }
            .toSet()
    }
}
