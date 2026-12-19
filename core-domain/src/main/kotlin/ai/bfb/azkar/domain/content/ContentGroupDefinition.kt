package ai.bfb.azkar.domain.content

/**
 * Source-package taxonomy definition. User-created collections are deliberately
 * modeled elsewhere and must never be serialized into the canonical content package.
 */
enum class ContentGroupKind { SECTION, SUBGROUP }

data class ContentGroupDefinition(
    val id: String,
    val kind: ContentGroupKind,
    val titleAr: String,
    val order: Int,
    val parentId: String? = null,
    val sourceLocator: String? = null
) {
    init {
        require(id.isNotBlank()) { "Content group ID must not be blank" }
        require(titleAr.isNotBlank() && titleAr.length <= MAX_TITLE_LENGTH) {
            "Content group title must contain 1..$MAX_TITLE_LENGTH characters"
        }
        require(order >= 0) { "Content group order must not be negative" }
        require(parentId == null || parentId.isNotBlank()) { "Parent ID must not be blank" }
        require(sourceLocator == null || sourceLocator.length <= MAX_SOURCE_LOCATOR_LENGTH) {
            "Content group source locator is too long"
        }
        when (kind) {
            ContentGroupKind.SECTION -> require(parentId == null) { "A section cannot have a parent" }
            ContentGroupKind.SUBGROUP -> require(parentId != null) { "A subgroup must belong to a section" }
        }
    }

    companion object {
        const val MAX_TITLE_LENGTH = 160
        const val MAX_SOURCE_LOCATOR_LENGTH = 500
    }
}

/** Validates the source-owned two-level hierarchy, including empty groups. */
object ContentGroupTreeValidator {
    fun validate(groups: List<ContentGroupDefinition>) {
        require(groups.map { it.id }.distinct().size == groups.size) {
            "Content group IDs must be unique"
        }
        val byId = groups.associateBy { it.id }
        groups.forEach { group ->
            if (group.kind == ContentGroupKind.SUBGROUP) {
                val parentId = requireNotNull(group.parentId) { "A subgroup must have a parent" }
                val parent = requireNotNull(byId[parentId]) {
                    "Subgroup parent does not exist: $parentId"
                }
                require(parent.kind == ContentGroupKind.SECTION) {
                    "A subgroup parent must be a section"
                }
            }
        }
        groups.groupBy { it.kind to it.parentId }.values.forEach { siblings ->
            require(siblings.map { it.order }.distinct().size == siblings.size) {
                "Sibling content groups must have unique order values"
            }
        }
    }

    fun ordered(groups: List<ContentGroupDefinition>): List<ContentGroupDefinition> {
        validate(groups)
        val sections = groups.filter { it.kind == ContentGroupKind.SECTION }
            .sortedWith(compareBy<ContentGroupDefinition> { it.order }.thenBy { it.id })
        return buildList {
            sections.forEach { section ->
                add(section)
                addAll(groups.filter {
                    it.kind == ContentGroupKind.SUBGROUP && it.parentId == section.id
                }.sortedWith(compareBy<ContentGroupDefinition> { it.order }.thenBy { it.id }))
            }
        }
    }
}
