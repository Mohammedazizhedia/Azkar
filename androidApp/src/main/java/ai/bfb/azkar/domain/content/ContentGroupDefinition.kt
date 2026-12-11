package ai.bfb.azkar.domain.content

/**
 * A durable section/subgroup definition in the encyclopedia taxonomy.
 *
 * This is deliberately separate from DhikrPlacement: a group remains present
 * even when it currently contains no placements. Membership and placement
 * identity continue to be owned by DhikrPlacement.
 *
 * This model is for package taxonomy only. User-created collections have a
 * separate ownership and migration contract.
 */
enum class ContentGroupKind {
    SECTION,
    SUBGROUP
}

enum class ContentGroupOrigin {
    SOURCE_PACKAGE,
    USER_DEFINED
}

data class ContentGroupDefinition(
    val id: String,
    val kind: ContentGroupKind,
    val titleAr: String,
    val order: Int,
    val origin: ContentGroupOrigin,
    val parentId: String? = null,
    val sourceLocator: String? = null
) {
    init {
        require(id.isNotBlank()) { "Content group ID must not be blank" }
        require(titleAr.isNotBlank()) { "Content group title must not be blank" }
        require(titleAr.length <= MAX_TITLE_LENGTH) { "Content group title is too long" }
        require(order >= 0) { "Content group order must not be negative" }
        require(parentId == null || parentId.isNotBlank()) { "Parent ID must not be blank" }
        require(sourceLocator == null || sourceLocator.length <= MAX_SOURCE_LOCATOR_LENGTH) {
            "Content group source locator is too long"
        }
        when (kind) {
            ContentGroupKind.SECTION -> require(parentId == null) {
                "A section cannot have a parent"
            }
            ContentGroupKind.SUBGROUP -> require(parentId != null) {
                "A subgroup must belong to a section"
            }
        }
    }

    companion object {
        const val MAX_TITLE_LENGTH = 160
        const val MAX_SOURCE_LOCATOR_LENGTH = 500
    }
}

/**
 * Validates and orders the taxonomy definitions without consulting placements.
 *
 * Empty sections and subgroups are intentionally valid. Because the hierarchy
 * is limited to SECTION -> SUBGROUP, parent cycles are structurally impossible.
 */
object ContentGroupTreeValidator {
    fun validate(groups: List<ContentGroupDefinition>) {
        require(groups.map { it.id }.distinct().size == groups.size) {
            "Content group IDs must be unique"
        }

        val byId = groups.associateBy { it.id }
        groups.forEach { group ->
            when (group.kind) {
                ContentGroupKind.SECTION -> require(group.parentId == null) {
                    "A section cannot have a parent"
                }
                ContentGroupKind.SUBGROUP -> {
                    val parentId = requireNotNull(group.parentId) {
                        "A subgroup must belong to a section"
                    }
                    val parent = requireNotNull(byId[parentId]) {
                        "Subgroup parent does not exist: $parentId"
                    }
                    require(parent.kind == ContentGroupKind.SECTION) {
                        "A subgroup parent must be a section"
                    }
                }
            }
        }

        groups.groupBy { it.kind to it.parentId }.values.forEach { siblings ->
            require(siblings.map { it.order }.distinct().size == siblings.size) {
                "Sibling content groups must have unique order values"
            }
        }
    }

    /**
     * Returns each section followed by its subgroups, preserving explicit order.
     * IDs are a deterministic tie-breaker for stable output across runtimes.
     */
    fun ordered(groups: List<ContentGroupDefinition>): List<ContentGroupDefinition> {
        validate(groups)
        val sections = groups
            .filter { it.kind == ContentGroupKind.SECTION }
            .sortedWith(compareBy<ContentGroupDefinition> { it.order }.thenBy { it.id })

        return buildList {
            sections.forEach { section ->
                add(section)
                addAll(
                    groups
                        .filter { it.kind == ContentGroupKind.SUBGROUP && it.parentId == section.id }
                        .sortedWith(compareBy<ContentGroupDefinition> { it.order }.thenBy { it.id })
                )
            }
        }
    }
}
