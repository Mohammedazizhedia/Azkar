package ai.bfb.azkar.domain.content

/**
 * Safe placement move/copy operations against the source-owned taxonomy.
 *
 * Moving preserves placement ID and all placement-owned fields; user progress is
 * keyed separately by placement ID and therefore remains attached. Copying creates
 * a new placement ID; progress is not part of this model and is never copied.
 */
object DhikrPlacementOperations {
    fun move(
        placements: List<DhikrPlacement>,
        taxonomy: List<ContentGroupDefinition>,
        sourcePlacementId: String,
        destinationSectionId: String,
        destinationCollection: DhikrCollection,
        destinationSubgroupId: String? = null
    ): List<DhikrPlacement> {
        validatePlacementIds(placements)
        val groups = validatedGroups(taxonomy)
        val source = placements.singleOrNull { it.id == sourcePlacementId }
            ?: throw IllegalArgumentException("Source placement must exist exactly once: $sourcePlacementId")
        validateExistingMembership(source, groups)

        val destination = resolveDestination(groups, destinationSectionId, destinationSubgroupId)
        require(source.sectionId != destination.section.id ||
            source.subgroupId != destination.subgroup?.id) {
            "Source and destination placement are the same group"
        }
        requireNoDuplicateDhikr(
            placements.filterNot { it.id == source.id },
            source.dhikrId,
            destination.section.id,
            destination.subgroup?.id
        )

        val withoutSource = placements.filterNot { it.id == source.id }
        val moved = source.copy(
            collection = destinationCollection,
            position = nextPosition(withoutSource, destination.section.id, destination.subgroup?.id),
            sectionId = destination.section.id,
            sectionTitleAr = destination.section.titleAr,
            subgroupId = destination.subgroup?.id,
            subgroupTitleAr = destination.subgroup?.titleAr
        )
        val appended = withoutSource + moved
        return renumberGroup(
            renumberGroup(appended, source.sectionId, source.subgroupId),
            destination.section.id,
            destination.subgroup?.id
        )
    }

    fun copy(
        placements: List<DhikrPlacement>,
        taxonomy: List<ContentGroupDefinition>,
        sourcePlacementId: String,
        newPlacementId: String,
        destinationSectionId: String,
        destinationCollection: DhikrCollection,
        destinationSubgroupId: String? = null
    ): List<DhikrPlacement> {
        validatePlacementIds(placements)
        require(newPlacementId.isNotBlank()) { "New placement ID must not be blank" }
        require(placements.none { it.id == newPlacementId }) { "New placement ID already exists" }
        val groups = validatedGroups(taxonomy)
        val source = placements.singleOrNull { it.id == sourcePlacementId }
            ?: throw IllegalArgumentException("Source placement must exist exactly once: $sourcePlacementId")
        validateExistingMembership(source, groups)

        val destination = resolveDestination(groups, destinationSectionId, destinationSubgroupId)
        requireNoDuplicateDhikr(
            placements,
            source.dhikrId,
            destination.section.id,
            destination.subgroup?.id
        )
        val copied = source.copy(
            id = newPlacementId,
            collection = destinationCollection,
            position = nextPosition(placements, destination.section.id, destination.subgroup?.id),
            sectionId = destination.section.id,
            sectionTitleAr = destination.section.titleAr,
            subgroupId = destination.subgroup?.id,
            subgroupTitleAr = destination.subgroup?.titleAr
        )
        return renumberGroup(
            placements + copied,
            destination.section.id,
            destination.subgroup?.id
        )
    }

    private data class Destination(
        val section: ContentGroupDefinition,
        val subgroup: ContentGroupDefinition?
    )

    private fun validatedGroups(
        taxonomy: List<ContentGroupDefinition>
    ): Map<String, ContentGroupDefinition> {
        ContentGroupTreeValidator.validate(taxonomy)
        return taxonomy.associateBy { it.id }
    }

    private fun resolveDestination(
        groups: Map<String, ContentGroupDefinition>,
        sectionId: String,
        subgroupId: String?
    ): Destination {
        val section = requireNotNull(groups[sectionId]) { "Destination section does not exist: $sectionId" }
        require(section.kind == ContentGroupKind.SECTION) { "Destination must identify a section" }
        val subgroup = subgroupId?.let { id ->
            val candidate = requireNotNull(groups[id]) { "Destination subgroup does not exist: $id" }
            require(candidate.kind == ContentGroupKind.SUBGROUP && candidate.parentId == section.id) {
                "Destination subgroup must belong to the selected section"
            }
            candidate
        }
        return Destination(section, subgroup)
    }

    private fun validateExistingMembership(
        placement: DhikrPlacement,
        groups: Map<String, ContentGroupDefinition>
    ) {
        val sectionId = placement.sectionId ?: run {
            require(placement.subgroupId == null) { "An unsectioned placement cannot reference a subgroup" }
            return
        }
        val section = requireNotNull(groups[sectionId]) {
            "Source section does not exist: $sectionId"
        }
        require(section.kind == ContentGroupKind.SECTION) { "Source section ID is not a section" }
        placement.subgroupId?.let { id ->
            val subgroup = requireNotNull(groups[id]) { "Source subgroup does not exist: $id" }
            require(subgroup.kind == ContentGroupKind.SUBGROUP && subgroup.parentId == section.id) {
                "Source subgroup does not belong to its section"
            }
        }
    }

    private fun validatePlacementIds(placements: List<DhikrPlacement>) {
        require(placements.map { it.id }.distinct().size == placements.size) {
            "Placement IDs must be unique"
        }
    }

    private fun requireNoDuplicateDhikr(
        placements: List<DhikrPlacement>,
        dhikrId: String,
        sectionId: String,
        subgroupId: String?
    ) {
        require(placements.none {
            it.dhikrId == dhikrId && it.sectionId == sectionId && it.subgroupId == subgroupId
        }) { "Dhikr already exists in the destination group" }
    }

    private fun nextPosition(
        placements: List<DhikrPlacement>,
        sectionId: String,
        subgroupId: String?
    ): Int = (placements.filter {
        it.sectionId == sectionId && it.subgroupId == subgroupId
    }.maxOfOrNull { it.position } ?: 0) + 1

    /** Renumbers by stored position, then original list index for stable tie handling. */
    private fun renumberGroup(
        placements: List<DhikrPlacement>,
        sectionId: String?,
        subgroupId: String?
    ): List<DhikrPlacement> {
        if (sectionId == null) return placements
        val positions = placements.withIndex()
            .filter { it.value.sectionId == sectionId && it.value.subgroupId == subgroupId }
            .sortedWith(compareBy<IndexedValue<DhikrPlacement>> { it.value.position }.thenBy { it.index })
            .mapIndexed { index, entry -> entry.index to index + 1 }
            .toMap()
        return placements.mapIndexed { index, placement ->
            positions[index]?.let { placement.copy(position = it) } ?: placement
        }
    }
}
