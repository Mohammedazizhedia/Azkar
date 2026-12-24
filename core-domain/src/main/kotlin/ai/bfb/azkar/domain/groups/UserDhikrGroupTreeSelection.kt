package ai.bfb.azkar.domain.groups

/**
 * Resolves selected user-owned groups against the canonical user group tree.
 * Hierarchical subgroups and explicitly included groups are references only;
 * canonical Dhikr IDs are emitted once in stable display order.
 */
object UserDhikrGroupTreeSelection {
    fun resolveDhikrIdsInDisplayOrder(
        tree: UserDhikrGroupTree,
        selectedGroupIds: Set<String>,
        canonicalIdFor: (String) -> String = { it }
    ): List<String> {
        if (selectedGroupIds.isEmpty()) return emptyList()
        UserDhikrGroupTreeValidator.validate(tree.groups)
        val byId = tree.groups.associateBy { it.id }
        require(selectedGroupIds.all { it in byId }) { "Selected user group does not exist" }
        val selectedRoots = tree.groups.asSequence()
            .filter { it.parentId == null && it.id in selectedGroupIds }
            .map { it.id }
            .toSet()
        val roots = UserDhikrGroupTreeValidator.ordered(tree.groups).filter { group ->
            group.id in selectedGroupIds ||
                (group.parentId != null && group.parentId in selectedRoots)
        }
        val resolved = LinkedHashMap<String, String>()
        val visited = mutableSetOf<String>()

        fun visit(id: String) {
            if (!visited.add(id)) return
            val group = byId.getValue(id)
            group.dhikrIds.forEach { memberId -> resolved.putIfAbsent(canonicalIdFor(memberId), memberId) }
            tree.groups.filter { it.parentId == id }
                .sortedWith(compareBy<UserDhikrGroup> { it.position }.thenBy { it.id })
                .forEach { visit(it.id) }
            group.includedGroupIds.forEach(::visit)
        }

        roots.forEach { visit(it.id) }
        return resolved.values.toList()
    }

    fun resolveDhikrIds(
        tree: UserDhikrGroupTree,
        selectedGroupIds: Set<String>,
        canonicalIdFor: (String) -> String = { it }
    ): Set<String> = resolveDhikrIdsInDisplayOrder(tree, selectedGroupIds, canonicalIdFor).toSet()
}
