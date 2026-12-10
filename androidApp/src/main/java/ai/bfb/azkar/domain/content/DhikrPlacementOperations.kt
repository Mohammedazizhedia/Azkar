package ai.bfb.azkar.domain.content

/**
 * Placement-level move/copy operations. Canonical DhikrContent is never duplicated.
 * Moving preserves the placement ID (and therefore its user-owned counter identity);
 * copying creates a caller-supplied new placement ID with an independent placement.
 */
object DhikrPlacementOperations {
    fun move(
        placements: List<DhikrPlacement>,
        sourcePlacementId: String,
        destinationSectionId: String,
        destinationSectionTitleAr: String,
        destinationCollection: DhikrCollection,
        destinationSubgroupId: String? = null,
        destinationSubgroupTitleAr: String? = null
    ): List<DhikrPlacement> {
        require(destinationSectionId.isNotBlank())
        require(destinationSectionTitleAr.isNotBlank())
        val source = placements.single { it.id == sourcePlacementId }
        require(source.sectionId != destinationSectionId ||
            source.subgroupId != destinationSubgroupId) {
            "Source and destination placement are the same group"
        }
        require(placements.none {
            it.id != source.id && it.dhikrId == source.dhikrId &&
                it.sectionId == destinationSectionId &&
                it.subgroupId == destinationSubgroupId
        }) { "Dhikr already exists in the destination group" }

        val withoutSource = placements.filterNot { it.id == source.id }
        val moved = source.copy(
            collection = destinationCollection,
            position = nextPosition(withoutSource, destinationSectionId, destinationSubgroupId),
            sectionId = destinationSectionId,
            sectionTitleAr = destinationSectionTitleAr,
            subgroupId = destinationSubgroupId,
            subgroupTitleAr = destinationSubgroupTitleAr
        )
        return renumberGroup(withoutSource + moved, source.sectionId, source.subgroupId)
    }

    fun copy(
        placements: List<DhikrPlacement>,
        sourcePlacementId: String,
        newPlacementId: String,
        destinationSectionId: String,
        destinationSectionTitleAr: String,
        destinationCollection: DhikrCollection,
        destinationSubgroupId: String? = null,
        destinationSubgroupTitleAr: String? = null
    ): List<DhikrPlacement> {
        require(newPlacementId.isNotBlank())
        require(placements.none { it.id == newPlacementId }) { "New placement ID already exists" }
        require(destinationSectionId.isNotBlank())
        require(destinationSectionTitleAr.isNotBlank())
        val source = placements.single { it.id == sourcePlacementId }
        require(placements.none {
            it.dhikrId == source.dhikrId &&
                it.sectionId == destinationSectionId &&
                it.subgroupId == destinationSubgroupId
        }) { "Dhikr already exists in the destination group" }

        val copied = source.copy(
            id = newPlacementId,
            collection = destinationCollection,
            position = nextPosition(placements, destinationSectionId, destinationSubgroupId),
            sectionId = destinationSectionId,
            sectionTitleAr = destinationSectionTitleAr,
            subgroupId = destinationSubgroupId,
            subgroupTitleAr = destinationSubgroupTitleAr
        )
        return placements + copied
    }

    private fun nextPosition(
        placements: List<DhikrPlacement>,
        sectionId: String,
        subgroupId: String?
    ): Int = (placements.filter { it.sectionId == sectionId && it.subgroupId == subgroupId }
        .maxOfOrNull { it.position } ?: 0) + 1

    private fun renumberGroup(
        placements: List<DhikrPlacement>,
        sectionId: String?,
        subgroupId: String?
    ): List<DhikrPlacement> {
        if (sectionId == null) return placements
        var position = 0
        return placements.map { placement ->
            if (placement.sectionId == sectionId && placement.subgroupId == subgroupId) {
                position += 1
                placement.copy(position = position)
            } else placement
        }
    }
}
