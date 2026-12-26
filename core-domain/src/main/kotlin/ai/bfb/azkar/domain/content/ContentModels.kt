package ai.bfb.azkar.domain.content

/**
 * Typed in-memory representation of content package schema v1.
 *
 * These models contain seed/editorial data and the optional staged encyclopedia
 * group layout. Counter progress, repetition overrides, favorites, notes, sessions,
 * and personal item ordering remain in user storage.
 */
data class ContentPackage(
    val schemaVersion: Int,
    val contentVersion: String,
    val batch: ContentBatch,
    val dhikr: List<DhikrContent>,
    val placements: List<DhikrPlacement>,
    /** Stable user-defined order of group and subgroup keys; empty means source order. */
    val groupOrder: List<String> = emptyList()
) {
    init {
        require(schemaVersion == CURRENT_SCHEMA_VERSION) {
            "Unsupported content schema version: $schemaVersion"
        }
        require(contentVersion.isNotBlank()) { "contentVersion must not be blank" }
        require(dhikr.map { it.id }.distinct().size == dhikr.size) {
            "Canonical dhikr IDs must be unique within a package"
        }
        require(placements.map { it.id }.distinct().size == placements.size) {
            "Placement IDs must be unique within a package"
        }
        val canonicalIds = dhikr.mapTo(mutableSetOf()) { it.id }
        require(groupOrder.all { it.isNotBlank() } && groupOrder.distinct().size == groupOrder.size) {
            "Group order keys must be non-blank and unique"
        }
        require(placements.all { it.dhikrId in canonicalIds }) {
            "Every placement must reference an existing canonical dhikr"
        }
    }

    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

data class ContentBatch(
    val id: String,
    val revision: Int,
    val status: BatchStatus,
    val sourceDescription: String,
    val submittedAt: String? = null,
    val supersedesRevision: Int? = null,
    val changeSummary: String? = null
) {
    init {
        require(id.isNotBlank())
        require(revision >= 1)
        require(sourceDescription.isNotBlank())
        require(supersedesRevision == null || supersedesRevision >= 1)
    }
}

enum class BatchStatus { DRAFT, REVIEW, APPROVED, SUPERSEDED }

data class DhikrContent(
    val id: String,
    val titleAr: String,
    val bodyAr: String,
    val virtueAr: String? = null,
    val referenceText: String? = null,
    val narrator: String? = null,
    val hadithGrade: String? = null,
    val editorialStatus: EditorialStatus = EditorialStatus.USER_SUBMITTED_UNVERIFIED,
    val provenance: ContentProvenance,
    val revision: Int = 1,
    val supersedesId: String? = null
) {
    init {
        require(id.isNotBlank())
        // V12 permits intentionally blank names; consumers must display the matn
        // without inventing a title or exposing internal source IDs.
        require(bodyAr.isNotBlank())
        require(revision >= 1)
    }
}

enum class EditorialStatus {
    USER_SUBMITTED_UNVERIFIED,
    UNDER_REVIEW,
    VERIFIED,
    IJTIHAD,
    REJECTED
}

data class ContentProvenance(
    val kind: ProvenanceKind,
    val batchId: String,
    val sourceLocator: String? = null,
    val submittedAt: String? = null
) {
    init {
        require(batchId.isNotBlank())
    }
}

enum class ProvenanceKind { USER_MESSAGE, USER_FILE, EDITORIAL_SOURCE }

data class DhikrPlacement(
    val id: String,
    val dhikrId: String,
    val collection: DhikrCollection,
    val position: Int,
    val repetition: RepetitionDefinition,
    val timingNoteAr: String? = null,
    val occasionTriggers: List<HijriOccasionTrigger> = emptyList(),
    val sectionId: String? = null,
    val sectionTitleAr: String? = null,
    val subgroupId: String? = null,
    val subgroupTitleAr: String? = null,
    val sourceItemId: Int? = null,
    val subgroupIds: List<String> = subgroupId?.let(::listOf).orEmpty(),
    val subgroupTitlesAr: List<String> = subgroupTitleAr?.let(::listOf).orEmpty()
) {
    init {
        require(id.isNotBlank())
        require(dhikrId.isNotBlank())
        require(position >= 1)
        require(sectionId == null || !sectionTitleAr.isNullOrBlank()) {
            "A section ID requires its Arabic title"
        }
        require(subgroupId == null || (sectionId != null && !subgroupTitleAr.isNullOrBlank())) {
            "A subgroup requires its section and Arabic title"
        }
        require(sourceItemId == null || sourceItemId >= 1)
        require(subgroupIds.all { it.isNotBlank() } && subgroupIds.distinct().size == subgroupIds.size)
        require(subgroupTitlesAr.all { it.isNotBlank() })
        require(subgroupIds.size == subgroupTitlesAr.size)
        require(occasionTriggers.map { it.id }.distinct().size == occasionTriggers.size) {
            "Occasion trigger IDs must be unique within a placement"
        }
    }
}

enum class DhikrCollection { MORNING, EVENING, AFTER_PRAYER, GENERAL }

data class RepetitionComponent(
    val key: String,
    val labelAr: String,
    val value: Int,
    val unit: String = "repetitions"
) {
    init {
        require(key.isNotBlank())
        require(labelAr.isNotBlank())
        require(value >= 1)
        require(unit.isNotBlank())
    }
}

data class RepetitionDefinition(
    val defaultCount: Int?,
    val options: List<Int> = emptyList(),
    val selectionPolicy: CountSelectionPolicy,
    val noteAr: String? = null,
    /** Exact repetition wording from the submitted source; never inferred or normalized. */
    val sourceTextAr: String? = null,
    /** Optional personal/editorial count, separate from the source default. */
    val ijtihadiCount: Int? = null,
    /** Original ijtihadi-count wording retained for audit and provenance. */
    val sourceIjtihadiTextAr: String? = null,
    val defaultComponents: List<RepetitionComponent> = emptyList(),
    val ijtihadiComponents: List<RepetitionComponent> = emptyList(),
    val requiresComponentCounts: Boolean = false,
    val flexible: Boolean = false
) {
    init {
        require(defaultCount == null || defaultCount >= 1)
        require(options.all { it >= 1 })
        require(options.distinct().size == options.size)
        require(defaultCount == null || options.isEmpty() || defaultCount in options)
        require(ijtihadiCount == null || ijtihadiCount >= 1)
        require(sourceTextAr == null || sourceTextAr.isNotBlank())
        require(sourceIjtihadiTextAr == null || sourceIjtihadiTextAr.isNotBlank())
        require(defaultComponents.map { it.key }.distinct().size == defaultComponents.size)
        require(ijtihadiComponents.map { it.key }.distinct().size == ijtihadiComponents.size)
        require(!requiresComponentCounts || defaultComponents.isNotEmpty())
        require(
            selectionPolicy != CountSelectionPolicy.FIXED ||
                (defaultCount != null && options.isEmpty())
        ) {
            "A fixed repetition must have exactly one default and no alternatives"
        }
    }
}

enum class CountSelectionPolicy {
    FIXED,
    USER_SELECTABLE,
    EDITORIAL_REVIEW_REQUIRED
}
