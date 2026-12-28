package ai.bfb.azkar.domain.groups

import java.util.Locale

data class UserDhikrSourceSelection(
    val groupId: String,
    val subgroupId: String? = null
) {
    init {
        require(groupId.isNotBlank())
        require(subgroupId == null || subgroupId.isNotBlank())
    }
}

/** One flat user-owned group. Membership references canonical V13/library IDs. */
data class UserDhikrGroup(
    val id: String,
    val name: String,
    val dhikrIds: List<String>,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val position: Int = 0,
    val description: String = "",
    val colorHex: String = "#2F8F78",
    val directDhikrIds: List<String> = dhikrIds,
    val sourceSelections: List<UserDhikrSourceSelection> = emptyList()
) {
    init {
        require(id.isNotBlank())
        require(name.isNotBlank() && name.length <= 80)
        require(dhikrIds.all { it.isNotBlank() } && dhikrIds.distinct().size == dhikrIds.size)
        require(directDhikrIds.all { it.isNotBlank() } &&
            directDhikrIds.distinct().size == directDhikrIds.size &&
            directDhikrIds.all { it in dhikrIds })
        require(sourceSelections.distinct().size == sourceSelections.size)
        require(createdAtEpochMillis > 0 && updatedAtEpochMillis >= createdAtEpochMillis)
        require(position >= 0)
        require(description.length <= 240)
        require(colorHex.matches(Regex("^#[0-9A-Fa-f]{6}$")))
    }
}

interface UserDhikrGroupRepository {
    fun loadTree(): UserDhikrGroupTree
    fun saveTree(tree: UserDhikrGroupTree)
}

data class UserDhikrGroupTree(val groups: List<UserDhikrGroup>) {
    init { UserDhikrGroupTreeValidator.validate(groups) }
}

object UserDhikrGroupTreeValidator {
    fun validate(groups: List<UserDhikrGroup>) {
        require(groups.map { it.id }.distinct().size == groups.size) { "User group IDs must be unique" }
        require(groups.map { it.position }.distinct().size == groups.size) { "Group positions must be unique" }
    }

    fun ordered(groups: List<UserDhikrGroup>): List<UserDhikrGroup> {
        validate(groups)
        return groups.sortedWith(compareBy<UserDhikrGroup> { it.position }.thenBy { it.id })
    }

    internal fun normalizedName(value: String): String = value.trim().lowercase(Locale.ROOT)
}

object UserDhikrGroupOperations {
    fun create(
        tree: UserDhikrGroupTree,
        id: String,
        name: String,
        nowEpochMillis: Long,
        description: String = "",
        colorHex: String = "#2F8F78"
    ): UserDhikrGroupTree {
        require(id.isNotBlank() && tree.groups.none { it.id == id }) { "User group ID already exists" }
        ensureUniqueName(tree.groups, name)
        val created = UserDhikrGroup(
            id = id, name = name.trim(), dhikrIds = emptyList(),
            createdAtEpochMillis = nowEpochMillis, updatedAtEpochMillis = nowEpochMillis,
            position = (tree.groups.maxOfOrNull { it.position } ?: -1) + 1,
            description = description, colorHex = colorHex
        )
        return UserDhikrGroupTree(tree.groups + created)
    }

    fun rename(tree: UserDhikrGroupTree, groupId: String, newName: String, nowEpochMillis: Long): UserDhikrGroupTree {
        val group = findGroup(tree, groupId)
        ensureUniqueName(tree.groups, newName, group.id)
        require(nowEpochMillis >= group.updatedAtEpochMillis)
        return UserDhikrGroupTree(tree.groups.map {
            if (it.id == groupId) it.copy(name = newName.trim(), updatedAtEpochMillis = nowEpochMillis) else it
        })
    }

    fun reorder(tree: UserDhikrGroupTree, orderedIds: List<String>): UserDhikrGroupTree {
        UnifiedAdhkarReorderPolicy.requireExactMembership(tree.groups.map { it.id }, orderedIds)
        val positions = orderedIds.withIndex().associate { it.value to it.index }
        return UserDhikrGroupTree(tree.groups.map { it.copy(position = positions.getValue(it.id)) })
    }

    fun addDhikr(tree: UserDhikrGroupTree, groupId: String, dhikrId: String, nowEpochMillis: Long): UserDhikrGroupTree {
        require(dhikrId.isNotBlank())
        val group = findGroup(tree, groupId)
        require(dhikrId !in group.dhikrIds)
        require(nowEpochMillis >= group.updatedAtEpochMillis)
        return UserDhikrGroupTree(tree.groups.map {
            if (it.id == groupId) it.copy(
                dhikrIds = it.dhikrIds + dhikrId,
                directDhikrIds = (it.directDhikrIds + dhikrId).distinct(),
                updatedAtEpochMillis = nowEpochMillis
            ) else it
        })
    }

    fun removeDhikr(tree: UserDhikrGroupTree, groupId: String, dhikrId: String, nowEpochMillis: Long): UserDhikrGroupTree {
        val group = findGroup(tree, groupId)
        require(dhikrId in group.dhikrIds)
        require(nowEpochMillis >= group.updatedAtEpochMillis)
        return UserDhikrGroupTree(tree.groups.map {
            if (it.id == groupId) it.copy(
                dhikrIds = it.dhikrIds - dhikrId,
                directDhikrIds = it.directDhikrIds - dhikrId,
                updatedAtEpochMillis = nowEpochMillis
            ) else it
        })
    }

    fun delete(tree: UserDhikrGroupTree, groupId: String): UserDhikrGroupTree {
        findGroup(tree, groupId)
        return UserDhikrGroupTree(tree.groups.filterNot { it.id == groupId }
            .mapIndexed { index, group -> group.copy(position = index) })
    }

    private fun findGroup(tree: UserDhikrGroupTree, id: String): UserDhikrGroup =
        tree.groups.singleOrNull { it.id == id }
            ?: throw IllegalArgumentException("User group must exist exactly once: $id")

    private fun ensureUniqueName(groups: List<UserDhikrGroup>, name: String, excludingId: String? = null) {
        require(name.isNotBlank() && name.length <= 80)
        val normalized = UserDhikrGroupTreeValidator.normalizedName(name)
        require(groups.none {
            it.id != excludingId && UserDhikrGroupTreeValidator.normalizedName(it.name) == normalized
        }) { "A group with this name already exists" }
    }
}

/** The reader consumes canonical IDs in the exact stored order. */
object UserDhikrGroupTreeSelection {
    fun resolveDhikrIds(tree: UserDhikrGroupTree, selectedGroupIds: Set<String>): Set<String> =
        resolveDhikrIdsInDisplayOrder(tree, selectedGroupIds).toSet()

    fun resolveDhikrIdsInDisplayOrder(
        tree: UserDhikrGroupTree,
        selectedGroupIds: Set<String>,
        canonicalIdFor: (String) -> String = { it }
    ): List<String> {
        val groupsById = tree.groups.associateBy { it.id }
        require(selectedGroupIds.all { it in groupsById }) { "A selected user group no longer exists" }
        val resolved = linkedSetOf<String>()
        tree.groups.sortedBy { it.position }.filter { it.id in selectedGroupIds }.forEach { group ->
            group.dhikrIds.forEach { resolved.add(canonicalIdFor(it)) }
        }
        return resolved.toList()
    }
}


/** Parent and subgroup choices are mutually exclusive within one V12 source group. */
object UserDhikrSourceSelectionOperations {
    fun setSelected(
        current: List<UserDhikrSourceSelection>,
        selection: UserDhikrSourceSelection,
        selected: Boolean
    ): List<UserDhikrSourceSelection> {
        require(current.distinct().size == current.size) { "V12 source selections must be unique" }
        if (!selected) return current.filterNot { it == selection }
        val withoutConflictingScope = current.filterNot { existing ->
            existing.groupId == selection.groupId &&
                (selection.subgroupId == null || existing.subgroupId == null)
        }
        return (withoutConflictingScope + selection).distinct()
    }
}
