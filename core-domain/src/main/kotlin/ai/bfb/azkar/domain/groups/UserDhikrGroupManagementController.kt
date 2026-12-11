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
    fun delete(groupId: String, deleteSubgroups: Boolean = false): UserDhikrGroupTree =
        update { UserDhikrGroupOperations.delete(it, groupId, deleteSubgroups) }

    private fun update(operation: (UserDhikrGroupTree) -> UserDhikrGroupTree): UserDhikrGroupTree {
        val next = operation(repository.loadTree())
        repository.saveTree(next)
        return UserDhikrGroupTree(UserDhikrGroupTreeValidator.ordered(next.groups))
    }
}
