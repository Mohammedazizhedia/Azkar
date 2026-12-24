package ai.bfb.azkar.domain.groups

/**
 * Composite membership is reference-based. The returned IDs always point to
 * canonical Dhikr records and are de-duplicated by ID while preserving the
 * first occurrence and the selected child-group order.
 */
object UserDhikrCompositeGroupResolver {
    /**
     * Returns every group that contributes to [groupId], including nested
     * subgroups and recursively included composite groups, in display order.
     */
    fun resolveGroupIds(tree: UserDhikrGroupTree, groupId: String): List<String> {
        UserDhikrGroupTreeValidator.validate(tree.groups)
        val groupsById = tree.groups.associateBy { it.id }
        require(groupId in groupsById) { "User group does not exist: $groupId" }
        val resolved = linkedSetOf<String>()

        fun visit(id: String) {
            if (!resolved.add(id)) return
            val group = groupsById.getValue(id)
            tree.groups.filter { it.parentId == id }
                .sortedWith(compareBy<UserDhikrGroup> { it.position }.thenBy { it.id })
                .forEach { visit(it.id) }
            group.includedGroupIds.forEach(::visit)
        }

        visit(groupId)
        return resolved.toList()
    }

    fun resolveDhikrIds(
        tree: UserDhikrGroupTree,
        groupId: String,
        canonicalIdFor: (String) -> String = { it }
    ): List<String> {
        UserDhikrGroupTreeValidator.validate(tree.groups)
        val groupsById = tree.groups.associateBy { it.id }
        require(groupId in groupsById) { "User group does not exist: $groupId" }
        val resolved = LinkedHashMap<String, String>()
        val visitedGroups = mutableSetOf<String>()

        fun visit(id: String) {
            if (!visitedGroups.add(id)) return
            val group = groupsById.getValue(id)
            group.dhikrIds.forEach { memberId -> resolved.putIfAbsent(canonicalIdFor(memberId), memberId) }
            tree.groups.filter { it.parentId == id }
                .sortedWith(compareBy<UserDhikrGroup> { it.position }.thenBy { it.id })
                .forEach { visit(it.id) }
            group.includedGroupIds.forEach(::visit)
        }

        visit(groupId)
        return resolved.values.toList()
    }
}

/** Validated updates to the ordered references owned by a composite group. */
object UserDhikrCompositeGroupOperations {
    fun setIncludedGroups(
        tree: UserDhikrGroupTree,
        groupId: String,
        includedGroupIds: List<String>,
        nowEpochMillis: Long
    ): UserDhikrGroupTree {
        val group = tree.groups.singleOrNull { it.id == groupId }
            ?: throw IllegalArgumentException("User group must exist exactly once: $groupId")
        require(nowEpochMillis >= group.updatedAtEpochMillis) {
            "Updated time cannot move backwards"
        }
        require(includedGroupIds.distinct().size == includedGroupIds.size) {
            "Included groups must be unique"
        }
        require(groupId !in includedGroupIds) {
            "A group cannot include itself"
        }
        val updated = tree.groups.map {
            if (it.id == groupId) it.copy(
                includedGroupIds = includedGroupIds,
                updatedAtEpochMillis = nowEpochMillis
            ) else it
        }
        // Tree validation rejects missing references and any indirect cycle.
        return UserDhikrGroupTree(updated)
    }
}
