package ai.bfb.azkar.domain.groups

import java.util.Locale

/**
 * New user-owned hierarchy. It is intentionally separate from source-package
 * taxonomy and from CustomDhikrGroup, which remains the legacy V1 read format.
 */
data class UserDhikrSourceSelection(
    val groupId: String,
    val subgroupId: String? = null
) {
    init {
        require(groupId.isNotBlank())
        require(subgroupId == null || subgroupId.isNotBlank())
    }
}

data class UserDhikrGroup(
    val id: String,
    val name: String,
    val dhikrIds: List<String>,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val parentId: String? = null,
    val position: Int = 0,
    val description: String = "",
    val colorHex: String = "#2F8F78",
    /** Ordered references to other user-owned groups; content is never copied. */
    val includedGroupIds: List<String> = emptyList(),
    val directDhikrIds: List<String> = dhikrIds,
    val sourceSelections: List<UserDhikrSourceSelection> = emptyList()
) {
    init {
        require(id.isNotBlank())
        require(name.isNotBlank() && name.length <= 80)
        require(dhikrIds.all { it.isNotBlank() })
        require(dhikrIds.distinct().size == dhikrIds.size)
        require(directDhikrIds.all { it.isNotBlank() } && directDhikrIds.distinct().size == directDhikrIds.size)
        require(directDhikrIds.all { it in dhikrIds })
        require(sourceSelections.distinct().size == sourceSelections.size)
        require(createdAtEpochMillis > 0)
        require(updatedAtEpochMillis >= createdAtEpochMillis)
        require(parentId == null || parentId.isNotBlank())
        require(position >= 0)
        require(description.length <= 240)
        require(colorHex.matches(Regex("^#[0-9A-Fa-f]{6}$")))
        require(includedGroupIds.all { it.isNotBlank() })
        require(includedGroupIds.distinct().size == includedGroupIds.size)
        require(id !in includedGroupIds)
    }
}

interface UserDhikrGroupRepository {
    fun loadTree(): UserDhikrGroupTree
    fun saveTree(tree: UserDhikrGroupTree)
}

data class UserDhikrGroupTree(val groups: List<UserDhikrGroup>) {
    init {
        UserDhikrGroupTreeValidator.validate(groups)
    }
}

object UserDhikrGroupTreeValidator {
    fun validate(groups: List<UserDhikrGroup>) {
        require(groups.map { it.id }.distinct().size == groups.size) {
            "User group IDs must be unique"
        }
        val byId = groups.associateBy { it.id }
        groups.forEach { group ->
            group.parentId?.let { parentId ->
                val parent = requireNotNull(byId[parentId]) { "Parent group does not exist: $parentId" }
                require(parent.parentId == null) { "User group nesting is limited to two levels" }
            }
        }
        groups.forEach { group ->
            group.includedGroupIds.forEach { includedId ->
                require(includedId in byId) { "Included group does not exist: $includedId" }
            }
        }
        val visiting = mutableSetOf<String>()
        val visited = mutableSetOf<String>()
        fun visit(id: String) {
            if (id in visited) return
            require(visiting.add(id)) { "Composite group cycle detected at: $id" }
            val current = byId.getValue(id)
            groups.filter { it.parentId == id }.forEach { visit(it.id) }
            current.includedGroupIds.forEach(::visit)
            visiting.remove(id)
            visited.add(id)
        }
        groups.forEach { visit(it.id) }
        val siblings = groups.groupBy { it.parentId }
        siblings.values.forEach { values ->
            require(values.map { it.position }.distinct().size == values.size) {
                "Sibling group positions must be unique"
            }
        }
    }

    fun ordered(groups: List<UserDhikrGroup>): List<UserDhikrGroup> {
        validate(groups)
        val roots = groups.filter { it.parentId == null }
            .sortedWith(compareBy<UserDhikrGroup> { it.position }.thenBy { it.id })
        return buildList {
            roots.forEach { root ->
                add(root)
                addAll(
                    groups.filter { it.parentId == root.id }
                        .sortedWith(compareBy<UserDhikrGroup> { it.position }.thenBy { it.id })
                )
            }
        }
    }

    internal fun normalizedName(value: String): String = value.trim().lowercase(Locale.ROOT)
}

/** Pure operations for user-owned group organization; never delete canonical Dhikr records. */
object UserDhikrGroupOperations {
    fun create(
        tree: UserDhikrGroupTree,
        id: String,
        name: String,
        nowEpochMillis: Long,
        parentId: String? = null,
        description: String = "",
        colorHex: String = "#2F8F78"
    ): UserDhikrGroupTree {
        require(tree.groups.none { it.id == id }) { "User group ID already exists" }
        require(id.isNotBlank())
        val parent = parentId?.let { findGroup(tree, it) }
        require(parent == null || parent.parentId == null) {
            "A subgroup parent must be a top-level group"
        }
        ensureUniqueSiblingName(tree.groups, parentId, name)
        val position = (tree.groups.filter { it.parentId == parentId }.maxOfOrNull { it.position } ?: -1) + 1
        val created = UserDhikrGroup(
            id = id,
            name = name,
            dhikrIds = emptyList(),
            createdAtEpochMillis = nowEpochMillis,
            updatedAtEpochMillis = nowEpochMillis,
            parentId = parentId,
            position = position,
            description = description,
            colorHex = colorHex
        )
        return UserDhikrGroupTree(tree.groups + created)
    }

    fun rename(
        tree: UserDhikrGroupTree,
        groupId: String,
        newName: String,
        nowEpochMillis: Long
    ): UserDhikrGroupTree {
        val group = findGroup(tree, groupId)
        ensureUniqueSiblingName(tree.groups, group.parentId, newName, excludingId = group.id)
        require(nowEpochMillis >= group.updatedAtEpochMillis) { "Updated time cannot move backwards" }
        return UserDhikrGroupTree(tree.groups.map {
            if (it.id == groupId) it.copy(name = newName, updatedAtEpochMillis = nowEpochMillis) else it
        })
    }

    fun reorderSiblings(
        tree: UserDhikrGroupTree,
        parentId: String?,
        orderedIds: List<String>
    ): UserDhikrGroupTree {
        if (parentId != null) {
            require(findGroup(tree, parentId).parentId == null) {
                "Only top-level groups can contain subgroups"
            }
        }
        val siblings = tree.groups.filter { it.parentId == parentId }
        UnifiedAdhkarReorderPolicy.requireExactMembership(
            existingIds = siblings.map { it.id },
            requestedIds = orderedIds
        )
        val positions = orderedIds.withIndex().associate { it.value to it.index }
        return UserDhikrGroupTree(tree.groups.map { group ->
            if (group.parentId == parentId) group.copy(position = positions.getValue(group.id)) else group
        })
    }

    fun moveSubgroup(
        tree: UserDhikrGroupTree,
        subgroupId: String,
        newParentId: String,
        nowEpochMillis: Long
    ): UserDhikrGroupTree {
        val subgroup = findGroup(tree, subgroupId)
        require(subgroup.parentId != null) { "Only a subgroup can be reparented" }
        val newParent = findGroup(tree, newParentId)
        require(newParent.parentId == null) { "A subgroup parent must be top-level" }
        ensureUniqueSiblingName(tree.groups, newParentId, subgroup.name, excludingId = subgroup.id)
        require(nowEpochMillis >= subgroup.updatedAtEpochMillis) { "Updated time cannot move backwards" }
        val nextPosition = (tree.groups.filter { it.parentId == newParentId }
            .maxOfOrNull { it.position } ?: -1) + 1
        val updated = tree.groups.map { group ->
            if (group.id == subgroupId) group.copy(
                parentId = newParentId,
                position = nextPosition,
                updatedAtEpochMillis = nowEpochMillis
            ) else group
        }
        return UserDhikrGroupTree(updated)
    }

    fun addDhikr(
        tree: UserDhikrGroupTree,
        groupId: String,
        dhikrId: String,
        nowEpochMillis: Long
    ): UserDhikrGroupTree {
        require(dhikrId.isNotBlank())
        val group = findGroup(tree, groupId)
        require(dhikrId !in group.dhikrIds) { "Dhikr already exists in this group" }
        require(nowEpochMillis >= group.updatedAtEpochMillis) { "Updated time cannot move backwards" }
        return UserDhikrGroupTree(tree.groups.map {
            if (it.id == groupId) it.copy(
                dhikrIds = it.dhikrIds + dhikrId,
                directDhikrIds = (it.directDhikrIds + dhikrId).distinct(),
                updatedAtEpochMillis = nowEpochMillis
            ) else it
        })
    }

    fun removeDhikr(
        tree: UserDhikrGroupTree,
        groupId: String,
        dhikrId: String,
        nowEpochMillis: Long
    ): UserDhikrGroupTree {
        val group = findGroup(tree, groupId)
        require(dhikrId in group.dhikrIds) { "Dhikr is not a member of this group" }
        require(nowEpochMillis >= group.updatedAtEpochMillis) { "Updated time cannot move backwards" }
        return UserDhikrGroupTree(tree.groups.map {
            if (it.id == groupId) it.copy(
                dhikrIds = it.dhikrIds - dhikrId,
                directDhikrIds = it.directDhikrIds - dhikrId,
                updatedAtEpochMillis = nowEpochMillis
            ) else it
        })
    }

    fun moveDhikr(
        tree: UserDhikrGroupTree,
        sourceGroupId: String,
        destinationGroupId: String,
        dhikrId: String,
        nowEpochMillis: Long
    ): UserDhikrGroupTree {
        require(dhikrId.isNotBlank())
        val source = findGroup(tree, sourceGroupId)
        val destination = findGroup(tree, destinationGroupId)
        require(dhikrId in source.dhikrIds) { "Dhikr is not a member of the source group" }
        if (source.id == destination.id) return tree
        require(dhikrId !in destination.dhikrIds) { "Dhikr already exists in the destination group" }
        require(nowEpochMillis >= source.updatedAtEpochMillis && nowEpochMillis >= destination.updatedAtEpochMillis) {
            "Updated time cannot move backwards"
        }
        return UserDhikrGroupTree(tree.groups.map { group ->
            when (group.id) {
                source.id -> group.copy(
                    dhikrIds = group.dhikrIds - dhikrId,
                    directDhikrIds = group.directDhikrIds - dhikrId,
                    updatedAtEpochMillis = nowEpochMillis
                )
                destination.id -> group.copy(
                    dhikrIds = group.dhikrIds + dhikrId,
                    directDhikrIds = (group.directDhikrIds + dhikrId).distinct(),
                    updatedAtEpochMillis = nowEpochMillis
                )
                else -> group
            }
        })
    }

    /** Deletes only group organization; canonical Dhikr content is never deleted. */
    fun delete(
        tree: UserDhikrGroupTree,
        groupId: String,
        deleteSubgroups: Boolean = false
    ): UserDhikrGroupTree {
        findGroup(tree, groupId)
        val children = tree.groups.filter { it.parentId == groupId }
        require(children.isEmpty() || deleteSubgroups) {
            "Group has subgroups; explicit subtree deletion is required"
        }
        val removedIds = children.mapTo(mutableSetOf(groupId)) { it.id }
        return UserDhikrGroupTree(tree.groups.filterNot { it.id in removedIds })
    }

    private fun findGroup(tree: UserDhikrGroupTree, id: String): UserDhikrGroup =
        tree.groups.singleOrNull { it.id == id }
            ?: throw IllegalArgumentException("User group must exist exactly once: $id")

    private fun ensureUniqueSiblingName(
        groups: List<UserDhikrGroup>,
        parentId: String?,
        name: String,
        excludingId: String? = null
    ) {
        require(name.isNotBlank() && name.length <= 80) { "Group name must contain 1..80 characters" }
        val normalized = UserDhikrGroupTreeValidator.normalizedName(name)
        require(groups.none {
            it.id != excludingId && it.parentId == parentId &&
                UserDhikrGroupTreeValidator.normalizedName(it.name) == normalized
        }) { "A sibling group already has this name" }
    }
}


/** Lossless in-memory mapping from the existing custom_dhikr_groups_v1 model. */
object LegacyCustomDhikrGroupMigration {
    fun fromLegacy(groups: List<CustomDhikrGroup>): UserDhikrGroupTree {
        require(groups.map { it.id }.distinct().size == groups.size) {
            "Legacy custom group IDs must be unique"
        }
        return UserDhikrGroupTree(groups.mapIndexed { index, group ->
            UserDhikrGroup(
                id = group.id,
                name = group.name,
                dhikrIds = group.dhikrIds,
                createdAtEpochMillis = group.createdAtEpochMillis,
                updatedAtEpochMillis = group.updatedAtEpochMillis,
                parentId = null,
                position = index,
                description = group.description,
                colorHex = group.colorHex
            )
        })
    }
}
