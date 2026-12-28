package ai.bfb.azkar.domain.content

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalContentPackageStoreTest {
    private lateinit var context: Context
    private lateinit var store: LocalContentPackageStore

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        File(context.filesDir, "azkar_content").deleteRecursively()
        store = LocalContentPackageStore(context)
    }

    @After
    fun tearDown() {
        File(context.filesDir, "azkar_content").deleteRecursively()
    }

    private fun draft(
        batchId: String = "batch-a",
        revision: Int = 1,
        text: String = "النص الأصلي"
    ) = ContentPackage(
        schemaVersion = 1,
        contentVersion = "1.$revision.0",
        batch = ContentBatch(
            id = batchId,
            revision = revision,
            status = BatchStatus.DRAFT,
            sourceDescription = "Store instrumentation fixture"
        ),
        dhikr = listOf(
            DhikrContent(
                id = "dhikr-a",
                titleAr = "ذكر تجريبي",
                bodyAr = text,
                provenance = ContentProvenance(ProvenanceKind.USER_MESSAGE, batchId),
                revision = revision
            )
        ),
        placements = listOf(
            DhikrPlacement(
                id = "morning-a",
                dhikrId = "dhikr-a",
                collection = DhikrCollection.MORNING,
                position = 1,
                repetition = RepetitionDefinition(
                    10,
                    selectionPolicy = CountSelectionPolicy.FIXED
                )
            )
        )
    )

    private fun stageForReview(value: ContentPackage): ContentPackage {
        store.stage(value)
        return store.submitForReview(value.batch.id, value.batch.revision)
    }

    private fun approve(value: ContentPackage): ContentPackage {
        val verified = value.copy(
            dhikr = value.dhikr.map { it.copy(editorialStatus = EditorialStatus.VERIFIED) }
        )
        val review = stageForReview(verified)
        val diff = store.previewDiff(review.batch.id, review.batch.revision)
        return store.approve(review.batch.id, review.batch.revision, diff.fingerprint)
    }

    @Test
    fun stageAndReadDraftWithoutChangingItsContent() {
        val value = draft()
        store.stage(value)
        assertEquals(value, store.readStaged("batch-a", 1))
        assertNull(store.readCurrent())
    }

    @Test
    fun rejectsDifferentContentForAnExistingRevision() {
        store.stage(draft())
        assertThrows(IllegalArgumentException::class.java) {
            store.stage(draft(text = "محاولة استبدال نفس المراجعة"))
        }
    }

    @Test
    fun corruptStagedRevisionIsNotTreatedAsMissingOrOverwritten() {
        store.stage(draft())
        val file = File(context.filesDir, "azkar_content/staged/batch-a-r1.json")
        val corrupt = """{"schemaVersion":1,"broken":true}"""
        file.writeText(corrupt, Charsets.UTF_8)

        assertThrows(IllegalStateException::class.java) {
            store.stage(draft(text = "نص بديل"))
        }
        assertEquals(corrupt, file.readText(Charsets.UTF_8))
    }

    @Test
    fun activationAndRollbackNeverOverwriteCorruptCurrentPackage() {
        val first = draft(batchId = "batch-a")
        store.stage(first)
        store.activateDraftForPersonalUse("batch-a", 1)
        val approved = approve(draft(batchId = "batch-c"))
        val currentFile = File(context.filesDir, "azkar_content/current.json")
        val corrupt = """{"schemaVersion":1,"broken":true}"""
        currentFile.writeText(corrupt, Charsets.UTF_8)

        store.stage(draft(batchId = "batch-b"))
        assertThrows(IllegalStateException::class.java) {
            store.activateDraftForPersonalUse("batch-b", 1)
        }
        assertEquals(corrupt, currentFile.readText(Charsets.UTF_8))

        assertThrows(IllegalStateException::class.java) {
            store.rollbackTo(approved.batch.id, approved.batch.revision)
        }
        assertEquals(corrupt, currentFile.readText(Charsets.UTF_8))
    }

    @Test
    fun matrixMembershipEditCreatesANewDraftRevisionWithoutChangingCanonicalText() {
        val original = draft()
        store.stage(original)
        val updatedPlacement = original.placements.single().copy(
            id = "dhikr-a--new-group",
            collection = DhikrCollection.GENERAL,
            sectionId = "new-group",
            sectionTitleAr = "مجموعة جديدة"
        )
        val revised = store.reviseStagedPlacements(
            "batch-a", 1, listOf(updatedPlacement), listOf("section:new-group")
        )
        assertEquals(listOf("section:new-group"), revised.groupOrder)
        assertEquals(2, revised.batch.revision)
        assertEquals(BatchStatus.DRAFT, revised.batch.status)
        assertEquals(original.dhikr, revised.dhikr)
        assertEquals(listOf(updatedPlacement), revised.placements)
        assertEquals(BatchStatus.SUPERSEDED, store.readStaged("batch-a", 1)?.batch?.status)
    }

    @Test
    fun placementRevisionWithoutAnExplicitGroupOrderPreservesTheSavedOrder() {
        val original = draft().copy(groupOrder = listOf("section:morning", "subgroup:morning:daily"))
        store.stage(original)
        val revised = store.reviseStagedPlacements(
            original.batch.id,
            original.batch.revision,
            original.placements.map { it.copy(position = 2) }
        )
        assertEquals(original.groupOrder, revised.groupOrder)
    }

    @Test
    fun placementRevisionPersistsAnExplicitGroupOrder() {
        val original = draft().copy(groupOrder = listOf("section:morning"))
        store.stage(original)
        val nextOrder = listOf("section:evening", "section:morning")
        val revised = store.reviseStagedPlacements(
            original.batch.id,
            original.batch.revision,
            original.placements.map { it.copy(position = 2) },
            nextOrder
        )
        assertEquals(nextOrder, revised.groupOrder)
        assertEquals(nextOrder, store.readStaged(original.batch.id, revised.batch.revision)?.groupOrder)
    }

    @Test
    fun draftMustEnterReviewBeforeDiffAndApproval() {
        store.stage(draft())
        assertThrows(IllegalArgumentException::class.java) {
            store.previewDiff("batch-a", 1)
        }
        val review = store.submitForReview("batch-a", 1)
        assertEquals(BatchStatus.REVIEW, review.batch.status)
        assertEquals("النص الأصلي", review.dhikr.single().bodyAr)
        assertEquals(BatchStatus.REVIEW, store.readStaged("batch-a", 1)?.batch?.status)
    }

    @Test
    fun editorialReviewCreatesNewImmutableRevisionAndSupersedesOldOne() {
        val original = draft()
        store.stage(original)
        val verifiedRecords = original.dhikr.map {
            it.copy(editorialStatus = EditorialStatus.VERIFIED)
        }

        val revised = store.reviseStaged(original.batch.id, original.batch.revision, verifiedRecords)

        assertEquals(2, revised.batch.revision)
        assertEquals(1, revised.batch.supersedesRevision)
        assertEquals(BatchStatus.DRAFT, revised.batch.status)
        assertEquals(EditorialStatus.VERIFIED, revised.dhikr.single().editorialStatus)
        assertEquals(BatchStatus.SUPERSEDED, store.readStaged("batch-a", 1)?.batch?.status)
        assertEquals(listOf(2), store.listStaged().map { it.batch.revision })
        assertEquals(original.dhikr.single().bodyAr, revised.dhikr.single().bodyAr)
    }

    @Test
    fun editorialReviewCannotChangeTextOrSourceFields() {
        val original = draft()
        store.stage(original)
        val invalid = original.dhikr.map {
            it.copy(bodyAr = "نص مختلف", editorialStatus = EditorialStatus.VERIFIED)
        }
        assertThrows(IllegalArgumentException::class.java) {
            store.reviseStaged(original.batch.id, original.batch.revision, invalid)
        }
        assertEquals(original, store.readStaged("batch-a", 1))
    }

    @Test
    fun approvalRejectsAnyRecordThatHasNotBeenIndividuallyVerified() {
        val review = stageForReview(draft())
        val diff = store.previewDiff(review.batch.id, review.batch.revision)
        assertThrows(IllegalArgumentException::class.java) {
            store.approve(review.batch.id, review.batch.revision, diff.fingerprint)
        }
        assertNull(store.readCurrent())
    }

    @Test
    fun approvalRequiresCurrentPreviewFingerprintAndPersistsSnapshot() {
        val approved = approve(draft())
        assertEquals(BatchStatus.APPROVED, approved.batch.status)
        assertEquals(approved, store.readCurrent())
    }

    @Test
    fun stalePreviewCannotApproveAfterCurrentContentChanges() {
        approve(draft(batchId = "batch-a", text = "الإصدار الأول"))

        val pendingDraft = draft(batchId = "batch-b", text = "الإصدار الثاني").copy(
            dhikr = draft(batchId = "batch-b", text = "الإصدار الثاني").dhikr.map {
                it.copy(editorialStatus = EditorialStatus.VERIFIED)
            }
        )
        val pending = stageForReview(pendingDraft)
        val staleFingerprint = store.previewDiff(pending.batch.id, pending.batch.revision).fingerprint

        approve(draft(batchId = "batch-c", text = "الإصدار الثالث"))

        assertNotEquals(
            staleFingerprint,
            store.previewDiff(pending.batch.id, pending.batch.revision).fingerprint
        )
        assertThrows(IllegalArgumentException::class.java) {
            store.approve(pending.batch.id, pending.batch.revision, staleFingerprint)
        }
        assertEquals("الإصدار الثالث", store.readCurrent()?.dhikr?.single()?.bodyAr)
    }


    @Test
    fun listsStagedAndApprovedRevisionsForHistoryScreens() {
        store.stage(draft(batchId = "batch-b", revision = 2))
        stageForReview(draft(batchId = "batch-a", revision = 1))
        approve(draft(batchId = "batch-c", revision = 3))
        approve(draft(batchId = "batch-d", revision = 1))

        assertEquals(
            listOf("batch-a" to 1, "batch-b" to 2),
            store.listStaged().map { it.batch.id to it.batch.revision }
        )
        assertEquals(
            listOf("batch-c" to 3, "batch-d" to 1),
            store.listApproved().map { it.batch.id to it.batch.revision }
        )
    }

    @Test
    fun rollbackRestoresPreviouslyApprovedSnapshot() {
        val first = approve(draft(batchId = "batch-a", text = "الإصدار الأول"))
        approve(draft(batchId = "batch-b", text = "الإصدار الثاني"))

        val restored = store.rollbackTo(first.batch.id, first.batch.revision)

        assertEquals(first, restored)
        assertEquals(first, store.readCurrent())
        assertTrue(File(context.filesDir, "azkar_content/approved/batch-a-r1.json").exists())
    }
    @Test
    fun activateDraftForPersonalUseMakesItCurrentWithoutApprovingIt() {
        val value = draft()
        store.stage(value)

        val active = store.activateDraftForPersonalUse("batch-a", 1)

        assertEquals(value, active)
        assertEquals(value, store.readCurrent())
        assertEquals(BatchStatus.DRAFT, store.readCurrent()?.batch?.status)
    }

    @Test
    fun firstAuthoritativeInstallPreservesExistingCurrentStagedAndApprovedPackages() {
        val legacyDraft = draft(batchId = "legacy-draft")
        store.stage(legacyDraft)
        val legacyApproved = approve(draft(batchId = "legacy-approved"))
        val authoritative = draft(batchId = "azkar-encyclopedia-v11-source")

        // V13 becomes active while unrelated user-authored batches remain available.
        assertEquals(authoritative, store.installAuthoritativeDraft(authoritative))
        assertEquals(authoritative, store.readCurrent())
        assertEquals(legacyDraft, store.readStaged("legacy-draft", 1))
        assertTrue(store.listApproved().contains(legacyApproved))
        assertEquals(authoritative, store.readStaged(authoritative.batch.id, 1))

        val laterUserRevision = draft(batchId = "user-import-after-migration")
        store.stage(laterUserRevision)
        store.installAuthoritativeDraft(authoritative)

        assertEquals(authoritative, store.readCurrent())
        assertEquals(
            setOf(legacyDraft.batch.id, authoritative.batch.id, laterUserRevision.batch.id),
            store.listStaged().map { it.batch.id }.toSet()
        )
        assertTrue(store.listApproved().contains(legacyApproved))
    }

    @Test
    fun firstV13BaselineInstallClearsPriorEncyclopediaSnapshotsButKeepsV11Drafts() {
        val retiredDraft = draft(batchId = "old-encyclopedia-draft")
            .copy(contentVersion = "encyclopedia-v13")
        store.stage(retiredDraft)
        val retiredApproved = approve(
            draft(batchId = "old-encyclopedia-approved").copy(contentVersion = "encyclopedia-v13")
        )
        val v11Draft = draft(batchId = "v11-reference-draft")
            .copy(contentVersion = "encyclopedia-v11")
        store.stage(v11Draft)

        val authoritative = draft(batchId = "azkar-encyclopedia-v13-source")
            .copy(contentVersion = "encyclopedia-v13")
        store.installAuthoritativeDraft(authoritative)

        assertEquals(authoritative, store.readCurrent())
        assertNull(store.readStaged(retiredDraft.batch.id, 1))
        assertTrue(store.listApproved().none { it.batch.id == retiredApproved.batch.id })
        assertEquals(v11Draft, store.readStaged(v11Draft.batch.id, 1))
    }

    @Test
    fun userSelectedV13UpdateSurvivesSubsequentBundledSourceInstall() {
        val bundled = draft(batchId = "bundled-v13")
            .copy(contentVersion = "encyclopedia-v13")
        store.installAuthoritativeDraft(bundled)

        val userUpdate = approve(
            draft(batchId = "user-v13-update", text = "تحديث اختاره المستخدم")
                .copy(contentVersion = "encyclopedia-v13")
        )
        val afterRestartInstall = store.installAuthoritativeDraft(bundled)

        assertEquals(userUpdate, afterRestartInstall)
        assertEquals(userUpdate, store.readCurrent())
        assertEquals(bundled, store.readStaged(bundled.batch.id, bundled.batch.revision))
    }

    @Test
    fun firstAuthoritativeInstallUsesNewRevisionWhenBatchIdAlreadyExists() {
        val existing = draft(batchId = "azkar-encyclopedia-v11-source")
        store.stage(existing)
        val authoritative = existing.copy(dhikr = existing.dhikr.map {
            it.copy(bodyAr = "محتوى المستخدم الموجود")
        })

        val installed = store.installAuthoritativeDraft(authoritative)

        assertEquals(2, installed.batch.revision)
        assertEquals(BatchStatus.DRAFT, installed.batch.status)
        assertEquals(existing, store.readStaged(existing.batch.id, 1))
        assertEquals(installed, store.readStaged(installed.batch.id, 2))
        assertEquals(installed, store.readCurrent())
    }

    @Test
    fun authoritativeSourceRefreshCreatesRevisionAndPreservesOtherBatches() {
        val original = draft(batchId = "azkar-encyclopedia-v11")
        store.installAuthoritativeDraft(original)

        val userStaged = draft(batchId = "user-import-after-v11")
        store.stage(userStaged)
        approve(draft(batchId = "user-approved-after-v11"))
        store.activateDraftForPersonalUse(original.batch.id, original.batch.revision)

        val changedSource = original.copy(
            contentVersion = "encyclopedia-v11-transform-2",
            dhikr = original.dhikr.map { it.copy(bodyAr = "نص بعد إصلاح التحويل") }
        )
        val refreshed = store.installAuthoritativeDraft(changedSource)

        assertEquals(2, refreshed.batch.revision)
        assertEquals(1, refreshed.batch.supersedesRevision)
        assertEquals(BatchStatus.DRAFT, refreshed.batch.status)
        assertEquals(BatchStatus.SUPERSEDED, store.readStaged(original.batch.id, 1)?.batch?.status)
        assertEquals(refreshed, store.readCurrent())
        assertTrue(store.listStaged().any { it.batch.id == userStaged.batch.id })
        assertTrue(store.listApproved().any { it.batch.id == "user-approved-after-v11" })
    }

    @Test
    fun authoritativeRefreshDoesNotReplaceAnApprovedCurrentPackage() {
        val original = draft(batchId = "azkar-encyclopedia-v11")
        store.installAuthoritativeDraft(original)
        val verified = original.dhikr.map { it.copy(editorialStatus = EditorialStatus.VERIFIED) }
        val reviewedDraft = store.reviseStaged(original.batch.id, 1, verified)
        val review = store.submitForReview(reviewedDraft.batch.id, reviewedDraft.batch.revision)
        val approved = store.approve(
            review.batch.id,
            review.batch.revision,
            store.previewDiff(review.batch.id, review.batch.revision).fingerprint
        )

        val changedSource = original.copy(
            contentVersion = "encyclopedia-v11-transform-2",
            dhikr = original.dhikr.map { it.copy(bodyAr = "نص مصدر أحدث") }
        )
        val returned = store.installAuthoritativeDraft(changedSource)

        assertEquals(3, returned.batch.revision)
        assertEquals(BatchStatus.DRAFT, returned.batch.status)
        assertEquals(returned, store.readCurrent())
        assertTrue(store.listApproved().contains(approved))
        assertEquals(returned, store.readStaged(original.batch.id, 3))
        assertEquals(BatchStatus.APPROVED, store.readStaged(original.batch.id, 2)?.batch?.status)
    }

    @Test
    fun changedAuthoritativeSourceHashRefreshesOnlyTheUnreviewedAuthoritativeDraft() {
        val original = draft(batchId = "azkar-encyclopedia-old-hash")
        store.installAuthoritativeDraft(original)
        val userStaged = draft(batchId = "user-import-preserved")
        store.stage(userStaged)

        val newerSource = draft(
            batchId = "azkar-encyclopedia-new-hash",
            text = "نص الموسوعة بعد تحديث المصدر"
        )
        val refreshed = store.installAuthoritativeDraft(newerSource)

        assertEquals(
            newerSource.copy(batch = newerSource.batch.copy(
                changeSummary = "تحديث تحويل المصدر الأصلي؛ حُفظت المراجعة السابقة وسجل التغييرات دون المساس ببيانات المستخدم."
            )),
            refreshed
        )
        assertEquals(refreshed, store.readCurrent())
        assertEquals(BatchStatus.SUPERSEDED, store.readStaged(original.batch.id, 1)?.batch?.status)
        assertTrue(store.listStaged().any { it.batch.id == userStaged.batch.id })
    }

    @Test
    fun unchangedSourcePayloadDoesNotCreateRedundantDraftAfterApproval() {
        val original = draft(batchId = "azkar-encyclopedia-v11")
        store.installAuthoritativeDraft(original)
        val verified = original.dhikr.map { it.copy(editorialStatus = EditorialStatus.VERIFIED) }
        val revised = store.reviseStaged(original.batch.id, 1, verified)
        val review = store.submitForReview(revised.batch.id, revised.batch.revision)
        val approved = store.approve(
            review.batch.id,
            review.batch.revision,
            store.previewDiff(review.batch.id, review.batch.revision).fingerprint
        )

        val returned = store.installAuthoritativeDraft(original)

        assertEquals(approved, returned)
        assertEquals(approved, store.readCurrent())
        assertTrue(store.listStaged().none {
            it.batch.id == original.batch.id && it.batch.status == BatchStatus.DRAFT
        })
    }

}
