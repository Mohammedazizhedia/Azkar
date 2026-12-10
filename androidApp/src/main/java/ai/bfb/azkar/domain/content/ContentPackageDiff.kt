package ai.bfb.azkar.domain.content

import java.security.MessageDigest

enum class ContentChangeKind { ADDED, MODIFIED, UNCHANGED, REMOVED }

data class ContentRecordChange(
    val recordId: String,
    val kind: ContentChangeKind,
    val changedFields: List<String> = emptyList()
)

data class ContentPackageDiff(
    val batchId: String,
    val revision: Int,
    val canonicalChanges: List<ContentRecordChange>,
    val placementChanges: List<ContentRecordChange>,
    val groupOrderChanged: Boolean = false,
    /** Binds an approval to the exact current/staged pair that was previewed. */
    val fingerprint: String
) {
    val hasChanges: Boolean
        get() = canonicalChanges.any { it.kind != ContentChangeKind.UNCHANGED } ||
            placementChanges.any { it.kind != ContentChangeKind.UNCHANGED } || groupOrderChanged

    /** Removed placement IDs may still own local counters, favorites, notes, or edits. */
    val removedPlacementIds: List<String>
        get() = placementChanges.filter { it.kind == ContentChangeKind.REMOVED }.map { it.recordId }
}

object ContentPackageDiffer {
    fun compare(current: ContentPackage?, incoming: ContentPackage): ContentPackageDiff {
        val canonical = compareRecords(
            old = current?.dhikr.orEmpty().associateBy { it.id },
            new = incoming.dhikr.associateBy { it.id },
            fields = ::dhikrFields
        )
        val placements = compareRecords(
            old = current?.placements.orEmpty().associateBy { it.id },
            new = incoming.placements.associateBy { it.id },
            fields = ::placementFields
        )
        val fingerprintSource = buildString {
            append(current?.toString() ?: "<no-current-package>")
            append("\n--INCOMING--\n")
            append(incoming.toString())
        }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(fingerprintSource.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

        return ContentPackageDiff(
            batchId = incoming.batch.id,
            revision = incoming.batch.revision,
            canonicalChanges = canonical,
            placementChanges = placements,
            groupOrderChanged = current?.groupOrder.orEmpty() != incoming.groupOrder,
            fingerprint = digest
        )
    }

    private fun <T> compareRecords(
        old: Map<String, T>,
        new: Map<String, T>,
        fields: (T, T) -> List<String>
    ): List<ContentRecordChange> {
        return (old.keys + new.keys).distinct().sorted().map { id ->
            val before = old[id]
            val after = new[id]
            when {
                before == null -> ContentRecordChange(id, ContentChangeKind.ADDED)
                after == null -> ContentRecordChange(id, ContentChangeKind.REMOVED)
                before == after -> ContentRecordChange(id, ContentChangeKind.UNCHANGED)
                else -> ContentRecordChange(id, ContentChangeKind.MODIFIED, fields(before, after))
            }
        }
    }

    private fun dhikrFields(old: DhikrContent, new: DhikrContent): List<String> = buildList {
        if (old.titleAr != new.titleAr) add("titleAr")
        if (old.bodyAr != new.bodyAr) add("bodyAr")
        if (old.virtueAr != new.virtueAr) add("virtueAr")
        if (old.referenceText != new.referenceText) add("referenceText")
        if (old.narrator != new.narrator) add("narrator")
        if (old.hadithGrade != new.hadithGrade) add("hadithGrade")
        if (old.editorialStatus != new.editorialStatus) add("editorialStatus")
        if (old.provenance != new.provenance) add("provenance")
        if (old.revision != new.revision) add("revision")
        if (old.supersedesId != new.supersedesId) add("supersedesId")
    }

    private fun placementFields(old: DhikrPlacement, new: DhikrPlacement): List<String> = buildList {
        if (old.dhikrId != new.dhikrId) add("dhikrId")
        if (old.collection != new.collection) add("collection")
        if (old.position != new.position) add("position")
        if (old.repetition != new.repetition) add("repetition")
        if (old.timingNoteAr != new.timingNoteAr) add("timingNoteAr")
        if (old.sectionId != new.sectionId) add("sectionId")
        if (old.sectionTitleAr != new.sectionTitleAr) add("sectionTitleAr")
        if (old.subgroupId != new.subgroupId) add("subgroupId")
        if (old.subgroupTitleAr != new.subgroupTitleAr) add("subgroupTitleAr")
        if (old.sourceItemId != new.sourceItemId) add("sourceItemId")
    }
}
