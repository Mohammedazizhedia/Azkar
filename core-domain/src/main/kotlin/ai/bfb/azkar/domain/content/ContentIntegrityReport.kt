package ai.bfb.azkar.domain.content

data class ContentIntegrityReport(
    val totalRecords: Int,
    val unverifiedRecords: Int,
    val missingReferences: Int,
    val missingVirtues: Int,
    val duplicateBodyGroups: Int,
    val placements: Int,
    val unlinkedPlacements: Int,
    val packageStatus: BatchStatus
) {
    companion object {
        fun from(content: ContentPackage): ContentIntegrityReport {
            val canonicalIds = content.dhikr.mapTo(mutableSetOf()) { it.id }
            val duplicateGroups = content.dhikr
                .groupingBy { normalizeForDuplicateCheck(it.bodyAr) }
                .eachCount()
                .count { (_, count) -> count > 1 }
            return ContentIntegrityReport(
                totalRecords = content.dhikr.size,
                unverifiedRecords = content.dhikr.count { it.editorialStatus != EditorialStatus.VERIFIED },
                missingReferences = content.dhikr.count { it.referenceText.isNullOrBlank() },
                missingVirtues = content.dhikr.count { it.virtueAr.isNullOrBlank() },
                duplicateBodyGroups = duplicateGroups,
                placements = content.placements.size,
                unlinkedPlacements = content.placements.count { it.dhikrId !in canonicalIds },
                packageStatus = content.batch.status
            )
        }

        private fun normalizeForDuplicateCheck(value: String): String =
            value.trim().replace(Regex("\\s+"), " ")
    }
}
