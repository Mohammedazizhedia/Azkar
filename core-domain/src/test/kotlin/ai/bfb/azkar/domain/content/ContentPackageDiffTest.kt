package ai.bfb.azkar.domain.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentPackageDiffTest {
    private fun basePackage() = ContentPackage(
        schemaVersion = 1,
        contentVersion = "1.0.0",
        batch = ContentBatch(
            id = "batch-1",
            revision = 1,
            status = BatchStatus.APPROVED,
            sourceDescription = "Test fixture"
        ),
        dhikr = listOf(
            DhikrContent(
                id = "dhikr-1",
                titleAr = "عنوان",
                bodyAr = "النص الأصلي",
                provenance = ContentProvenance(ProvenanceKind.USER_MESSAGE, "batch-1")
            )
        ),
        placements = listOf(
            DhikrPlacement(
                id = "morning-1",
                dhikrId = "dhikr-1",
                collection = DhikrCollection.MORNING,
                position = 1,
                repetition = RepetitionDefinition(3, selectionPolicy = CountSelectionPolicy.FIXED)
            )
        )
    )

    @Test
    fun detectsCanonicalTextModificationByStableId() {
        val current = basePackage()
        val incoming = current.copy(
            batch = current.batch.copy(revision = 2, status = BatchStatus.REVIEW),
            dhikr = current.dhikr.map { it.copy(bodyAr = "النص المعدل", revision = 2) }
        )

        val diff = ContentPackageDiffer.compare(current, incoming)

        assertEquals(ContentChangeKind.MODIFIED, diff.canonicalChanges.single().kind)
        assertTrue(diff.canonicalChanges.single().changedFields.contains("bodyAr"))
        assertEquals(ContentChangeKind.UNCHANGED, diff.placementChanges.single().kind)
    }

    @Test
    fun classifiesAddedAndRemovedPlacements() {
        val current = basePackage()
        val incoming = current.copy(
            batch = current.batch.copy(revision = 2, status = BatchStatus.REVIEW),
            placements = listOf(
                current.placements.single().copy(id = "evening-1", collection = DhikrCollection.EVENING)
            )
        )

        val diff = ContentPackageDiffer.compare(current, incoming)

        assertEquals(
            listOf(ContentChangeKind.ADDED, ContentChangeKind.REMOVED),
            diff.placementChanges.map { it.kind }
        )
        assertEquals(listOf("morning-1"), diff.removedPlacementIds)
    }

    @Test
    fun reportsSectionAndSubgroupChangesInPlacementDiff() {
        val current = basePackage()
        val incoming = current.copy(
            batch = current.batch.copy(revision = 2, status = BatchStatus.REVIEW),
            placements = current.placements.map {
                it.copy(
                    sectionId = "daily_awrad",
                    sectionTitleAr = "الأوراد اليومية",
                    subgroupId = "daily_awrad_group_1",
                    subgroupTitleAr = "آيات الحجاب والستر",
                    sourceItemId = 1
                )
            }
        )

        val diff = ContentPackageDiffer.compare(current, incoming)

        assertEquals(ContentChangeKind.MODIFIED, diff.placementChanges.single().kind)
        assertTrue(diff.placementChanges.single().changedFields.containsAll(
            listOf("sectionId", "sectionTitleAr", "subgroupId", "subgroupTitleAr", "sourceItemId")
        ))
    }

    @Test
    fun editorialVerificationStatusIsIncludedInReviewDiffAndFingerprint() {
        val current = basePackage()
        val incoming = current.copy(
            batch = current.batch.copy(revision = 2, status = BatchStatus.REVIEW),
            dhikr = current.dhikr.map { it.copy(editorialStatus = EditorialStatus.VERIFIED) }
        )

        val diff = ContentPackageDiffer.compare(current, incoming)

        assertEquals(ContentChangeKind.MODIFIED, diff.canonicalChanges.single().kind)
        assertTrue(diff.canonicalChanges.single().changedFields.contains("editorialStatus"))
        assertTrue(diff.fingerprint.isNotBlank())
    }

    @Test
    fun groupOrderChangesAreIncludedInReviewDiffAndFingerprint() {
        val current = basePackage()
        val incoming = current.copy(
            batch = current.batch.copy(revision = 2, status = BatchStatus.REVIEW),
            groupOrder = listOf("section:evening", "section:morning")
        )
        val diff = ContentPackageDiffer.compare(current, incoming)
        assertTrue(diff.groupOrderChanged)
        assertTrue(diff.hasChanges)
    }

    @Test
    fun fingerprintChangesWhenCurrentOrIncomingContentChanges() {
        val current = basePackage()
        val incoming = current.copy(batch = current.batch.copy(revision = 2, status = BatchStatus.REVIEW))
        val first = ContentPackageDiffer.compare(current, incoming)
        val changedIncoming = incoming.copy(dhikr = incoming.dhikr.map { it.copy(virtueAr = "فضل جديد") })
        val second = ContentPackageDiffer.compare(current, changedIncoming)

        assertNotEquals(first.fingerprint, second.fingerprint)
        assertTrue(first.hasChanges.not())
        assertFalse(first.canonicalChanges.any { it.kind == ContentChangeKind.MODIFIED })
    }
}
