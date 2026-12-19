package ai.bfb.azkar.domain.content

import android.content.Context

/**
 * Local-first repository adapter. Storage mechanics remain encapsulated by
 * LocalContentPackageStore; callers depend on the ContentRepository contract.
 */
class LocalContentRepository(context: Context) : ContentRepository {
    private val store = LocalContentPackageStore(context)

    override fun current(): ContentPackage? = store.readCurrent()

    override fun staged(batchId: String, revision: Int): ContentPackage? =
        store.readStaged(batchId, revision)

    override fun stagedRevisions(): List<ContentPackage> = store.listStaged()

    override fun approvedRevisions(): List<ContentPackage> = store.listApproved()

    override fun stage(content: ContentPackage) = store.stage(content)

    override fun installAuthoritativeDraft(content: ContentPackage): ContentPackage =
        store.installAuthoritativeDraft(content)

    override fun activateDraftForPersonalUse(batchId: String, revision: Int): ContentPackage =
        store.activateDraftForPersonalUse(batchId, revision)

    override fun reviseStaged(
        batchId: String,
        revision: Int,
        updatedDhikr: List<DhikrContent>
    ): ContentPackage = store.reviseStaged(batchId, revision, updatedDhikr)

    override fun reviseStagedPlacements(
        batchId: String,
        revision: Int,
        updatedPlacements: List<DhikrPlacement>,
        groupOrder: List<String>?
    ): ContentPackage = store.reviseStagedPlacements(batchId, revision, updatedPlacements, groupOrder)

    override fun submitForReview(batchId: String, revision: Int): ContentPackage =
        store.submitForReview(batchId, revision)

    override fun previewDiff(batchId: String, revision: Int): ContentPackageDiff =
        store.previewDiff(batchId, revision)

    override fun approve(
        batchId: String,
        revision: Int,
        reviewedDiffFingerprint: String
    ): ContentPackage = store.approve(batchId, revision, reviewedDiffFingerprint)

    override fun rollbackTo(batchId: String, revision: Int): ContentPackage =
        store.rollbackTo(batchId, revision)
}
