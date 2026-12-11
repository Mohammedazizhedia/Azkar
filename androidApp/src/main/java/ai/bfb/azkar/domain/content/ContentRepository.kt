package ai.bfb.azkar.domain.content

/**
 * Application-facing boundary for versioned seed content.
 *
 * Implementations must not mutate user-owned counters, overrides, favorites,
 * notes, sessions, or ordering when content revisions are staged or approved.
 */
interface ContentRepository {
    fun current(): ContentPackage?
    fun staged(batchId: String, revision: Int): ContentPackage?
    fun stagedRevisions(): List<ContentPackage>
    fun approvedRevisions(): List<ContentPackage>
    fun stage(content: ContentPackage)
    fun installAuthoritativeDraft(content: ContentPackage): ContentPackage
    fun activateDraftForPersonalUse(batchId: String, revision: Int): ContentPackage
    fun reviseStaged(batchId: String, revision: Int, updatedDhikr: List<DhikrContent>): ContentPackage
    fun reviseStagedPlacements(batchId: String, revision: Int, updatedPlacements: List<DhikrPlacement>, groupOrder: List<String> = emptyList()): ContentPackage
    fun submitForReview(batchId: String, revision: Int): ContentPackage
    fun previewDiff(batchId: String, revision: Int): ContentPackageDiff
    fun approve(batchId: String, revision: Int, reviewedDiffFingerprint: String): ContentPackage
    fun rollbackTo(batchId: String, revision: Int): ContentPackage
}
