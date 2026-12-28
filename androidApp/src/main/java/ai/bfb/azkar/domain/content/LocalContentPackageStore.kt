package ai.bfb.azkar.domain.content

import android.content.Context
import android.util.AtomicFile
import android.util.Log
import java.io.File
import java.io.FileOutputStream

/**
 * Durable local storage for versioned seed packages.
 *
 * Draft/review revisions are immutable. Only an explicitly approved revision
 * becomes current. Approved snapshots remain available for rollback.
 * User counters/preferences are deliberately stored elsewhere.
 */
class LocalContentPackageStore(context: Context) {
    private val root = File(context.filesDir, "azkar_content").apply { mkdirs() }
    private val stagedDirectory = File(root, "staged").apply { mkdirs() }
    private val approvedDirectory = File(root, "approved").apply { mkdirs() }
    private val currentFile = AtomicFile(File(root, "current.json"))

    fun readCurrent(): ContentPackage? = readIfExists(currentFile)

    fun readStaged(batchId: String, revision: Int): ContentPackage? =
        readIfExists(AtomicFile(revisionFile(stagedDirectory, batchId, revision)))

    fun listStaged(): List<ContentPackage> = listPackages(stagedDirectory).filter {
        it.batch.status == BatchStatus.DRAFT || it.batch.status == BatchStatus.REVIEW
    }

    fun listApproved(): List<ContentPackage> = listPackages(approvedDirectory)

    /**
     * V13 clean-baseline reset: remove prior encyclopedia package snapshots once.
     * V11 drafts may remain available for reference; all other app data is stored
     * outside this package directory and is deliberately untouched.
     */
    private fun resetPreviousEncyclopediaBaselineOnce() {
        val marker = File(root, "v13-clean-baseline-v1.done")
        if (marker.isFile) return

        fun clearRetired(directory: File) {
            directory.listFiles { file -> file.isFile && file.name.endsWith(".json") }
                .orEmpty()
                .forEach { file ->
                    val stored = readIfExists(AtomicFile(file))
                    if (stored?.contentVersion != "encyclopedia-v11") {
                        AtomicFile(file).delete()
                    }
                }
        }

        clearRetired(stagedDirectory)
        clearRetired(approvedDirectory)
        val current = readCurrent()
        if (current != null && current.contentVersion != "encyclopedia-v11") {
            currentFile.delete()
        }
        marker.writeText("V13 clean baseline initialized", Charsets.UTF_8)
    }

    /**
     * Installs the repository-designated source package without deleting user content.
     * On first migration, existing current/staged/approved packages are preserved.
     * The authoritative package is staged as a collision-free immutable revision;
     * it becomes current only when no current package exists. Later source revisions
     * retain the same non-destructive behavior and never replace REVIEW/APPROVED content.
     */
    fun installAuthoritativeDraft(packageToInstall: ContentPackage): ContentPackage {
        require(packageToInstall.batch.status == BatchStatus.DRAFT) {
            "The authoritative source must be imported as DRAFT"
        }
        if (packageToInstall.contentVersion == "encyclopedia-v13") {
            resetPreviousEncyclopediaBaselineOnce()
        }
        val marker = File(root, "authoritative-source-batch.txt")
        val previousBatchId = marker.takeIf { it.isFile }?.readText(Charsets.UTF_8)
        val current = readCurrent()

        fun hasSameImportedPayload(existing: ContentPackage): Boolean =
            existing.batch.id == packageToInstall.batch.id &&
                existing.contentVersion == packageToInstall.contentVersion &&
                existing.dhikr.size == packageToInstall.dhikr.size &&
                existing.dhikr.zip(packageToInstall.dhikr).all { (stored, incoming) ->
                    val comparable = if (stored.editorialStatus == EditorialStatus.VERIFIED) {
                        stored.copy(editorialStatus = incoming.editorialStatus)
                    } else stored
                    comparable == incoming
                } &&
                existing.placements == packageToInstall.placements

        if (current != null && hasSameImportedPayload(current)) {
            if (previousBatchId != packageToInstall.batch.id) {
                writeAtomically(AtomicFile(marker), packageToInstall.batch.id)
            }
            return current
        }

        val stagedPackages = listPackages(stagedDirectory)
        val identicalStaged = stagedPackages.firstOrNull {
            (it.batch.status == BatchStatus.DRAFT || it.batch.status == BatchStatus.REVIEW) &&
                hasSameImportedPayload(it)
        }
        val authoritative = if (identicalStaged != null) {
            identicalStaged
        } else {
            val knownRevisions = stagedPackages
                .filter { it.batch.id == packageToInstall.batch.id }
                .map { it.batch.revision } +
                listOfNotNull(current?.takeIf { it.batch.id == packageToInstall.batch.id }?.batch?.revision)
            val latestKnownRevision = knownRevisions.maxOrNull() ?: 0
            val nextRevision = if (latestKnownRevision >= packageToInstall.batch.revision) {
                latestKnownRevision + 1
            } else packageToInstall.batch.revision
            packageToInstall.copy(
                batch = packageToInstall.batch.copy(
                    revision = nextRevision,
                    supersedesRevision = latestKnownRevision.takeIf { it >= 1 },
                    changeSummary = if (previousBatchId == null) {
                        "تثبيت المصدر المرجعي بمراجعة جديدة؛ تم الحفاظ على كل الحزم الحالية والمستوردة والمعتمدة."
                    } else {
                        "تحديث تحويل المصدر الأصلي؛ حُفظت المراجعة السابقة وسجل التغييرات دون المساس ببيانات المستخدم."
                    }
                )
            ).also(::stage)
        }

        if (
            packageToInstall.contentVersion == "encyclopedia-v13" &&
            current != null &&
            (current.batch.id != previousBatchId || current.batch.status == BatchStatus.APPROVED)
        ) {
            // A user-selected V13 revision must survive process restarts. The bundled
            // source is still staged above, but it cannot silently replace that revision.
            return current
        }

        if (current != null) {
            val hasLaterStagedRevision = stagedPackages.any {
                it.batch.id == current.batch.id &&
                    it.batch.revision > current.batch.revision &&
                    (it.batch.status == BatchStatus.DRAFT || it.batch.status == BatchStatus.REVIEW)
            }
            val canSupersedeUnreviewedAuthoritativeDraft =
                previousBatchId != null &&
                    current.batch.id == previousBatchId &&
                    current.batch.status == BatchStatus.DRAFT &&
                    current.batch.revision == 1 &&
                    !hasLaterStagedRevision

            if (canSupersedeUnreviewedAuthoritativeDraft) {
                writeAtomically(
                    AtomicFile(revisionFile(stagedDirectory, current.batch.id, current.batch.revision)),
                    ContentPackageJsonCodec.encode(
                        current.copy(batch = current.batch.copy(status = BatchStatus.SUPERSEDED))
                    )
                )
            } else {
                // Keep the previous active package recoverable before switching the
                // runtime source. Approved packages stay in approved history; drafts
                // and reviews stay in staged history. No user content is deleted.
                val archiveDirectory = if (current.batch.status == BatchStatus.APPROVED) {
                    approvedDirectory
                } else stagedDirectory
                val archiveFile = AtomicFile(revisionFile(
                    archiveDirectory, current.batch.id, current.batch.revision
                ))
                val archived = readIfExists(archiveFile)
                if (archived == null) {
                    writeAtomically(archiveFile, ContentPackageJsonCodec.encode(current))
                } else {
                    require(archived == current) {
                        "The previous current package conflicts with its preserved history snapshot."
                    }
                }
            }
        }

        // The authoritative source is the app's active content package. Its DRAFT
        // status remains visible; switching sources is not religious approval.
        writeAtomically(currentFile, ContentPackageJsonCodec.encode(authoritative))
        if (previousBatchId != packageToInstall.batch.id) {
            writeAtomically(AtomicFile(marker), packageToInstall.batch.id)
        }
        return authoritative
    }

    fun stage(packageToStage: ContentPackage) {
        require(packageToStage.batch.status == BatchStatus.DRAFT ||
            packageToStage.batch.status == BatchStatus.REVIEW) {
            "Only draft/review packages can be staged"
        }
        val target = AtomicFile(revisionFile(stagedDirectory, packageToStage.batch.id, packageToStage.batch.revision))
        val existing = readIfExists(target)
        if (existing != null) {
            require(existing == packageToStage) {
                "This batch revision already exists with different content; create a new revision"
            }
            return
        }
        writeAtomically(target, ContentPackageJsonCodec.encode(packageToStage))
    }

    /**
     * Makes an imported draft visible on this device without marking it verified or approved.
     * The DRAFT status is retained so the UI can continue to disclose its review state.
     */
    fun activateDraftForPersonalUse(batchId: String, revision: Int): ContentPackage {
        // Never replace an unreadable current package with a draft fallback.
        readCurrent()
        val draft = readStaged(batchId, revision)
            ?: error("لم يتم العثور على النسخة المستوردة.")
        require(draft.batch.status == BatchStatus.DRAFT || draft.batch.status == BatchStatus.REVIEW) {
            "لا يمكن تطبيق هذه النسخة في حالتها الحالية."
        }
        writeAtomically(currentFile, ContentPackageJsonCodec.encode(draft))
        return draft
    }

    /**
     * Creates a new immutable revision containing only editorial-status changes.
     * Text, source, virtue, IDs, and ordering remain unchanged during review.
     */
    fun reviseStaged(
        batchId: String,
        revision: Int,
        updatedDhikr: List<DhikrContent>
    ): ContentPackage {
        val current = readStaged(batchId, revision)
            ?: error("Staged content revision was not found")
        require(current.batch.status == BatchStatus.DRAFT || current.batch.status == BatchStatus.REVIEW) {
            "Only a draft or review revision can be edited"
        }
        require(updatedDhikr.map { it.id } == current.dhikr.map { it.id }) {
            "Editorial review cannot add, remove, reorder, or rename records"
        }
        val currentById = current.dhikr.associateBy { it.id }
        require(updatedDhikr.all { updated ->
            val original = currentById[updated.id] ?: return@all false
            updated.copy(editorialStatus = original.editorialStatus) == original
        }) {
            "Editorial review may change only each record's review status"
        }

        val nextRevision = revision + 1
        val next = current.copy(
            batch = current.batch.copy(
                revision = nextRevision,
                status = BatchStatus.DRAFT,
                supersedesRevision = revision,
                changeSummary = "مراجعة تحريرية للسجلات؛ تم تحديث حالات التحقق دون تعديل النصوص أو المصادر."
            ),
            dhikr = updatedDhikr
        )
        stage(next)

        val superseded = current.copy(
            batch = current.batch.copy(status = BatchStatus.SUPERSEDED)
        )
        writeAtomically(
            AtomicFile(revisionFile(stagedDirectory, batchId, revision)),
            ContentPackageJsonCodec.encode(superseded)
        )
        return next
    }

    /**
     * Creates a new immutable draft revision after changing matrix membership.
     * Canonical text and repetition/source data are kept untouched.
     */
    fun reviseStagedPlacements(
        batchId: String,
        revision: Int,
        updatedPlacements: List<DhikrPlacement>,
        groupOrder: List<String>? = null
    ): ContentPackage {
        val current = readStaged(batchId, revision)
            ?: error("Staged content revision was not found")
        require(current.batch.status == BatchStatus.DRAFT || current.batch.status == BatchStatus.REVIEW) {
            "Only a draft or review revision can be edited"
        }
        require(updatedPlacements.map { it.id }.distinct().size == updatedPlacements.size) {
            "Matrix placement IDs must be unique"
        }
        val canonicalIds = current.dhikr.mapTo(mutableSetOf()) { it.id }
        require(updatedPlacements.all { it.dhikrId in canonicalIds }) {
            "Every matrix placement must reference an existing dhikr"
        }
        require(updatedPlacements.all { it.position >= 1 }) { "Matrix placement positions must be positive" }
        val next = current.copy(
            batch = current.batch.copy(
                revision = revision + 1,
                status = BatchStatus.DRAFT,
                supersedesRevision = revision,
                changeSummary = "تم تحديث عضويات مجموعات الأذكار من مصفوفة التوزيع؛ النصوص والمصادر والتكرارات لم تتغير."
            ),
            placements = updatedPlacements,
            groupOrder = groupOrder ?: current.groupOrder
        )
        stage(next)
        val superseded = current.copy(batch = current.batch.copy(status = BatchStatus.SUPERSEDED))
        writeAtomically(
            AtomicFile(revisionFile(stagedDirectory, batchId, revision)),
            ContentPackageJsonCodec.encode(superseded)
        )
        return next
    }

    /**
     * Explicitly advances an immutable draft's lifecycle state to review.
     * Content fields and revision number remain unchanged.
     */
    fun submitForReview(batchId: String, revision: Int): ContentPackage {
        val draft = readStaged(batchId, revision)
            ?: error("Staged content revision was not found")
        require(draft.batch.status == BatchStatus.DRAFT) {
            "Only a draft revision can be submitted for review"
        }
        val review = draft.copy(batch = draft.batch.copy(status = BatchStatus.REVIEW))
        writeAtomically(
            AtomicFile(revisionFile(stagedDirectory, batchId, revision)),
            ContentPackageJsonCodec.encode(review)
        )
        return review
    }

    fun previewDiff(batchId: String, revision: Int): ContentPackageDiff {
        val staged = readStaged(batchId, revision)
            ?: error("Staged content revision was not found")
        require(staged.batch.status == BatchStatus.REVIEW) {
            "Only review-stage revisions can be previewed for approval"
        }
        return ContentPackageDiffer.compare(readCurrent(), staged)
    }

    fun approve(
        batchId: String,
        revision: Int,
        reviewedDiffFingerprint: String
    ): ContentPackage {
        val staged = readStaged(batchId, revision)
            ?: error("Staged content revision was not found")
        require(staged.batch.status == BatchStatus.REVIEW) {
            "A revision must enter review before approval"
        }
        val unverifiedCount = staged.dhikr.count { it.editorialStatus != EditorialStatus.VERIFIED }
        require(unverifiedCount == 0) {
            "Cannot approve content while $unverifiedCount records are not individually verified"
        }
        val currentDiff = ContentPackageDiffer.compare(readCurrent(), staged)
        require(currentDiff.fingerprint == reviewedDiffFingerprint) {
            "The content changed after preview; review the updated diff before approval"
        }
        val approved = staged.copy(batch = staged.batch.copy(status = BatchStatus.APPROVED))
        val snapshot = AtomicFile(revisionFile(approvedDirectory, batchId, revision))
        val previousSnapshot = readIfExists(snapshot)
        require(previousSnapshot == null || previousSnapshot == approved) {
            "An approved revision is immutable"
        }
        if (previousSnapshot == null) {
            writeAtomically(snapshot, ContentPackageJsonCodec.encode(approved))
        }
        writeAtomically(currentFile, ContentPackageJsonCodec.encode(approved))
        writeAtomically(
            AtomicFile(revisionFile(stagedDirectory, batchId, revision)),
            ContentPackageJsonCodec.encode(approved)
        )
        return approved
    }

    fun rollbackTo(batchId: String, revision: Int): ContentPackage {
        // A rollback must not conceal/overwrite a corrupt current package.
        readCurrent()
        val snapshot = readIfExists(
            AtomicFile(revisionFile(approvedDirectory, batchId, revision))
        ) ?: error("Approved rollback revision was not found")
        writeAtomically(currentFile, ContentPackageJsonCodec.encode(snapshot))
        return snapshot
    }

    private fun revisionFile(directory: File, batchId: String, revision: Int): File {
        require(batchId.matches(Regex("^[a-z0-9][a-z0-9._-]*$"))) { "Invalid batch ID" }
        require(revision >= 1) { "Revision must be positive" }
        return File(directory, "$batchId-r$revision.json")
    }

    private fun listPackages(directory: File): List<ContentPackage> =
        directory.listFiles { file -> file.isFile && file.name.endsWith(".json") }
            .orEmpty()
            .mapNotNull { file -> readIfExists(AtomicFile(file)) }
            .sortedWith(compareBy<ContentPackage>({ it.batch.id }, { it.batch.revision }))

    private fun readIfExists(file: AtomicFile): ContentPackage? {
        return try {
            file.openRead().bufferedReader(Charsets.UTF_8).use {
                ContentPackageJsonCodec.decode(it.readText())
            }
        } catch (_: java.io.FileNotFoundException) {
            null
        } catch (failure: Exception) {
            // A corrupt file is not equivalent to a missing file. Propagate the
            // failure so stage/approve/activate/rollback cannot overwrite it.
            Log.e(
                "AzkarContentStore",
                "Unable to read content package: ${file.baseFile.name}",
                failure
            )
            throw IllegalStateException(
                "تعذر قراءة ملف المحتوى «${file.baseFile.name}». تم الحفاظ على الملف الأصلي ومنع استبداله.",
                failure
            )
        }
    }

    private fun writeAtomically(file: AtomicFile, content: String) {
        var stream: FileOutputStream? = null
        try {
            val output = file.startWrite()
            stream = output
            output.write(content.toByteArray(Charsets.UTF_8))
            file.finishWrite(output)
        } catch (failure: Exception) {
            if (stream != null) file.failWrite(stream)
            throw failure
        }
    }
}
