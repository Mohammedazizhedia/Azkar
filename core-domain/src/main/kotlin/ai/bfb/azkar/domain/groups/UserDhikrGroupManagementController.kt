package ai.bfb.azkar.domain.groups

/**
 * Small application-facing facade for user-owned group management.
 *
 * Each command loads the latest persisted tree, applies one validated domain
 * operation, and saves the resulting tree. The facade deliberately contains no
 * Android or Compose dependencies so UI integration can share one command path.
 */
class UserDhikrGroupManagementController(
    private val repository: UserDhikrGroupRepository
) {
    @Synchronized
    fun load(): UserDhikrGroupTree = UserDhikrGroupTree(
        UserDhikrGroupTreeValidator.ordered(repository.loadTree().groups)
    )

    @Synchronized
    fun create(
        id: String,
        name: String,
        nowEpochMillis: Long,
        parentId: String? = null,
        description: String = "",
        colorHex: String = "#2F8F78"
    ): UserDhikrGroupTree = update {
        UserDhikrGroupOperations.create(
            it, id, name, nowEpochMillis, parentId, description, colorHex
        )
    }

    @Synchronized
    fun rename(groupId: String, name: String, nowEpochMillis: Long): UserDhikrGroupTree =
        update { UserDhikrGroupOperations.rename(it, groupId, name, nowEpochMillis) }

    @Synchronized
    fun updateDetails(
        groupId: String,
        name: String,
        description: String,
        colorHex: String,
        nowEpochMillis: Long
    ): UserDhikrGroupTree = update { tree ->
        val current = tree.groups.singleOrNull { it.id == groupId }
            ?: throw IllegalArgumentException("User group must exist exactly once: $groupId")
        require(nowEpochMillis >= current.updatedAtEpochMillis) { "Updated time cannot move backwards" }
        val renamed = if (current.name == name.trim()) tree
            else UserDhikrGroupOperations.rename(tree, groupId, name, nowEpochMillis)
        UserDhikrGroupTree(renamed.groups.map { group ->
            if (group.id == groupId) group.copy(
                description = description,
                colorHex = colorHex,
                updatedAtEpochMillis = nowEpochMillis
            ) else group
        })
    }

    @Synchronized
    fun reorderDhikr(groupId: String, orderedDhikrIds: List<String>, nowEpochMillis: Long): UserDhikrGroupTree =
        update { tree ->
            val group = tree.groups.singleOrNull { it.id == groupId }
                ?: throw IllegalArgumentException("User group must exist exactly once: $groupId")
            require(orderedDhikrIds.size == group.dhikrIds.size && orderedDhikrIds.toSet() == group.dhikrIds.toSet()) {
                "Dhikr reorder must include every group member exactly once"
            }
            require(nowEpochMillis >= group.updatedAtEpochMillis) { "Updated time cannot move backwards" }
            UserDhikrGroupTree(tree.groups.map { item ->
                if (item.id == groupId) item.copy(
                    dhikrIds = orderedDhikrIds,
                    directDhikrIds = orderedDhikrIds.filter { it in group.directDhikrIds },
                    updatedAtEpochMillis = nowEpochMillis
                ) else item
            })
        }

    @Synchronized
    fun reorderSiblings(parentId: String?, orderedIds: List<String>): UserDhikrGroupTree =
        update { UserDhikrGroupOperations.reorderSiblings(it, parentId, orderedIds) }

    @Synchronized
    fun moveSubgroup(subgroupId: String, newParentId: String, nowEpochMillis: Long): UserDhikrGroupTree =
        update { UserDhikrGroupOperations.moveSubgroup(it, subgroupId, newParentId, nowEpochMillis) }

    @Synchronized
    fun addDhikr(groupId: String, dhikrId: String, nowEpochMillis: Long): UserDhikrGroupTree =
        update { UserDhikrGroupOperations.addDhikr(it, groupId, dhikrId, nowEpochMillis) }

    @Synchronized
    fun removeDhikr(groupId: String, dhikrId: String, nowEpochMillis: Long): UserDhikrGroupTree =
        update { UserDhikrGroupOperations.removeDhikr(it, groupId, dhikrId, nowEpochMillis) }

    @Synchronized
    fun replaceDhikrMembers(
        groupId: String,
        orderedDhikrIds: List<String>,
        nowEpochMillis: Long
    ): UserDhikrGroupTree = update { tree ->
        val group = tree.groups.singleOrNull { it.id == groupId }
            ?: throw IllegalArgumentException("User group must exist exactly once: $groupId")
        require(orderedDhikrIds.all { it.isNotBlank() } && orderedDhikrIds.distinct().size == orderedDhikrIds.size) {
            "Dhikr members must be nonblank and unique"
        }
        require(nowEpochMillis >= group.updatedAtEpochMillis) { "Updated time cannot move backwards" }
        UserDhikrGroupTree(tree.groups.map { item ->
            if (item.id == groupId) item.copy(
                dhikrIds = orderedDhikrIds,
                directDhikrIds = orderedDhikrIds,
                sourceSelections = emptyList(),
                updatedAtEpochMillis = nowEpochMillis
            ) else item
        })
    }

    @Synchronized
    fun moveDhikr(
        sourceGroupId: String,
        destinationGroupId: String,
        dhikrId: String,
        nowEpochMillis: Long
    ): UserDhikrGroupTree = update {
        UserDhikrGroupOperations.moveDhikr(
            it, sourceGroupId, destinationGroupId, dhikrId, nowEpochMillis
        )
    }

    @Synchronized
    fun setIncludedGroups(
        groupId: String,
        includedGroupIds: List<String>,
        nowEpochMillis: Long
    ): UserDhikrGroupTree = update {
        UserDhikrCompositeGroupOperations.setIncludedGroups(
            it, groupId, includedGroupIds, nowEpochMillis
        )
    }

    /**
     * Saves group details and ordered membership as one repository mutation.
     * A create starts with exactly the supplied members; an edit replaces the
     * selected group's membership without touching other groups or dhikr data.
     */
    @Synchronized
    fun saveGroup(
        groupId: String?,
        newGroupId: String,
        name: String,
        description: String,
        colorHex: String,
        parentId: String?,
        orderedDhikrIds: List<String>,
        nowEpochMillis: Long,
        includedGroupIds: List<String> = emptyList(),
        directDhikrIds: List<String> = orderedDhikrIds,
        sourceSelections: List<UserDhikrSourceSelection> = emptyList()
    ): UserDhikrGroupTree = update { tree ->
        require(orderedDhikrIds.all { it.isNotBlank() } &&
            orderedDhikrIds.distinct().size == orderedDhikrIds.size) {
            "Dhikr members must be nonblank and unique"
        }
        require(directDhikrIds.all { it.isNotBlank() } &&
            directDhikrIds.distinct().size == directDhikrIds.size &&
            directDhikrIds.all { it in orderedDhikrIds }) {
            "Direct library members must be unique and included in the resolved group"
        }
        require(sourceSelections.distinct().size == sourceSelections.size) {
            "Source group selections must be unique"
        }
        if (groupId == null) {
            val created = UserDhikrGroupOperations.create(
                tree = tree,
                id = newGroupId,
                name = name,
                nowEpochMillis = nowEpochMillis,
                parentId = parentId,
                description = description,
                colorHex = colorHex
            )
            val withMembers = UserDhikrGroupTree(created.groups.map { group ->
                if (group.id == newGroupId) group.copy(
                    dhikrIds = orderedDhikrIds,
                    directDhikrIds = directDhikrIds,
                    sourceSelections = sourceSelections
                ) else group
            })
            UserDhikrCompositeGroupOperations.setIncludedGroups(
                withMembers, newGroupId, includedGroupIds, nowEpochMillis
            )
        } else {
            val current = tree.groups.singleOrNull { it.id == groupId }
                ?: throw IllegalArgumentException("User group must exist exactly once: $groupId")
            require(nowEpochMillis >= current.updatedAtEpochMillis) {
                "Updated time cannot move backwards"
            }
            val renamed = if (current.name == name.trim()) tree
                else UserDhikrGroupOperations.rename(tree, groupId, name, nowEpochMillis)
            val withMembers = UserDhikrGroupTree(renamed.groups.map { group ->
                if (group.id == groupId) group.copy(
                    description = description,
                    colorHex = colorHex,
                    dhikrIds = orderedDhikrIds,
                    directDhikrIds = directDhikrIds,
                    sourceSelections = sourceSelections,
                    updatedAtEpochMillis = nowEpochMillis
                ) else group
            })
            UserDhikrCompositeGroupOperations.setIncludedGroups(
                withMembers, groupId, includedGroupIds, nowEpochMillis
            )
        }
    }

    @Synchronized
    fun delete(groupId: String, deleteSubgroups: Boolean = false): UserDhikrGroupTree =
        update { UserDhikrGroupOperations.delete(it, groupId, deleteSubgroups) }

    private fun update(operation: (UserDhikrGroupTree) -> UserDhikrGroupTree): UserDhikrGroupTree {
        val next = operation(repository.loadTree())
        repository.saveTree(next)
        return UserDhikrGroupTree(UserDhikrGroupTreeValidator.ordered(next.groups))
    }
}
