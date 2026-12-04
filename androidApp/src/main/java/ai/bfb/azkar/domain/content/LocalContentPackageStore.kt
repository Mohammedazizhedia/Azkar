package ai.bfb.azkar.domain.content

import android.content.Context
import android.util.AtomicFile
import java.io.File
import java.io.FileInputStream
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

    fun approve(batchId: String, revision: Int): ContentPackage {
        val staged = readStaged(batchId, revision)
            ?: error("Staged content revision was not found")
        require(staged.batch.status == BatchStatus.REVIEW) {
            "A revision must enter review before approval"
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
        return approved
    }

    fun rollbackTo(batchId: String, revision: Int): ContentPackage {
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

    private fun readIfExists(file: AtomicFile): ContentPackage? {
        val base = file.baseFile
        if (!base.exists()) return null
        return FileInputStream(base).bufferedReader(Charsets.UTF_8).use {
            ContentPackageJsonCodec.decode(it.readText())
        }
    }

    private fun writeAtomically(file: AtomicFile, content: String) {
        var stream: FileOutputStream? = null
        try {
            stream = file.startWrite()
            stream.write(content.toByteArray(Charsets.UTF_8))
            file.finishWrite(stream)
        } catch (failure: Exception) {
            if (stream != null) file.failWrite(stream)
            throw failure
        }
    }
}
