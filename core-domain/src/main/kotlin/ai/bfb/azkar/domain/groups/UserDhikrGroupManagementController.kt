package ai.bfb.azkar.domain.groups

/** Single command facade for the unified V13-backed user group system. */
class UserDhikrGroupManagementController(private val repository: UserDhikrGroupRepository) {
    @Synchronized fun load(): UserDhikrGroupTree =
        UserDhikrGroupTree(UserDhikrGroupTreeValidator.ordered(repository.loadTree().groups))

    @Synchronized
    fun saveGroup(
        groupId: String?,
        newGroupId: String,
        name: String,
        description: String,
        colorHex: String,
        orderedDhikrIds: List<String>,
        nowEpochMillis: Long,
        directDhikrIds: List<String> = orderedDhikrIds,
        sourceSelections: List<UserDhikrSourceSelection> = emptyList()
    ): UserDhikrGroupTree = update { tree ->
        require(orderedDhikrIds.isNotEmpty()) { "يجب إضافة ذكر واحد على الأقل إلى المجموعة قبل الحفظ." }
        require(orderedDhikrIds.all { it.isNotBlank() } && orderedDhikrIds.distinct().size == orderedDhikrIds.size)
        require(directDhikrIds.all { it.isNotBlank() } &&
            directDhikrIds.distinct().size == directDhikrIds.size &&
            directDhikrIds.all { it in orderedDhikrIds })
        require(sourceSelections.distinct().size == sourceSelections.size)
        if (groupId == null) {
            val created = UserDhikrGroupOperations.create(tree, newGroupId, name, nowEpochMillis, description, colorHex)
            UserDhikrGroupTree(created.groups.map {
                if (it.id == newGroupId) it.copy(
                    dhikrIds = orderedDhikrIds, directDhikrIds = directDhikrIds,
                    sourceSelections = sourceSelections
                ) else it
            })
        } else {
            val current = tree.groups.singleOrNull { it.id == groupId }
                ?: throw IllegalArgumentException("User group must exist exactly once: $groupId")
            require(nowEpochMillis >= current.updatedAtEpochMillis)
            val renamed = if (current.name == name.trim()) tree
                else UserDhikrGroupOperations.rename(tree, groupId, name, nowEpochMillis)
            UserDhikrGroupTree(renamed.groups.map {
                if (it.id == groupId) it.copy(
                    description = description, colorHex = colorHex,
                    dhikrIds = orderedDhikrIds, directDhikrIds = directDhikrIds,
                    sourceSelections = sourceSelections, updatedAtEpochMillis = nowEpochMillis
                ) else it
            })
        }
    }

    @Synchronized fun reorderGroups(orderedIds: List<String>): UserDhikrGroupTree =
        update { UserDhikrGroupOperations.reorder(it, orderedIds) }

    @Synchronized fun delete(groupId: String): UserDhikrGroupTree =
        update { UserDhikrGroupOperations.delete(it, groupId) }

    private fun update(transform: (UserDhikrGroupTree) -> UserDhikrGroupTree): UserDhikrGroupTree {
        val updated = transform(repository.loadTree())
        repository.saveTree(updated)
        return UserDhikrGroupTreeValidator.ordered(updated.groups).let(::UserDhikrGroupTree)
    }
}
