package ai.bfb.azkar.data.quranws

import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest

/**
 * Installs the immutable Quran.ws data-v0.7.0 Madinah page archive.
 *
 * The caller must first authenticate the signed catalog entry and pass its pinned
 * size/SHA-256. This class independently verifies the outer archive, every file
 * listed by VERSION.json, the complete 604-page inventory and QVP page headers.
 * No unverified page directory is ever exposed to QuranWsPageStore.
 */
class QuranWsMadinahPagesInstaller(
    private val installRoot: File,
    private val maxExpandedBytes: Long = DEFAULT_MAX_EXPANDED_BYTES,
    private val expectedReleaseSizeBytes: Long = ARCHIVE_SIZE_BYTES,
    private val expectedReleaseSha256: String = ARCHIVE_SHA256
) {
    fun install(
        archiveFile: File,
        expectedSizeBytes: Long,
        expectedSha256: String
    ): File = synchronized(PACKAGE_LOCK) {
        require(expectedReleaseSizeBytes in 1..MAX_ARCHIVE_BYTES && expectedReleaseSha256.matches(SHA256)) {
            "Installer release pin is invalid."
        }
        require(expectedSizeBytes == expectedReleaseSizeBytes) {
            "Signed catalog size does not match the pinned Quran.ws page release."
        }
        require(expectedSha256.equals(expectedReleaseSha256, ignoreCase = true)) {
            "Signed catalog digest does not match the pinned Quran.ws page release."
        }
        require(archiveFile.isFile && archiveFile.length() == expectedSizeBytes) {
            "Downloaded page archive size does not match the signed catalog."
        }
        require(sha256(archiveFile).equals(expectedSha256, ignoreCase = true)) {
            "Downloaded page archive SHA-256 does not match the signed catalog."
        }
        require(maxExpandedBytes in 1..MAX_EXPANDED_BYTES) { "Invalid expanded-size limit." }

        // Reconcile a previous process death before starting another replacement.
        recoverInterruptedInstall()

        val parent = installRoot.absoluteFile.parentFile
            ?: error("Install root must have a parent directory.")
        check(parent.exists() || parent.mkdirs()) { "Cannot create Quran page storage directory." }
        val staging = File(parent, ".${installRoot.name}.staging-${System.nanoTime()}")
        val backup = File(parent, ".${installRoot.name}.backup-${System.nanoTime()}")
        check(staging.mkdir()) { "Cannot create staging directory." }

        try {
            val inventory = extractAndVerify(archiveFile, staging)
            verifyPageInventory(inventory, staging)
            if (installRoot.exists()) {
                check(installRoot.renameTo(backup)) { "Cannot move the previous page package aside." }
            }
            if (!staging.renameTo(installRoot)) {
                if (backup.exists() && !backup.renameTo(installRoot)) {
                    error("Cannot activate the verified Quran page package or restore its previous version.")
                }
                error("Cannot activate the verified Quran page package.")
            }
            verifyInstalledDirectory(installRoot)
            backup.deleteRecursively()
            return installRoot
        } catch (failure: Throwable) {
            staging.deleteRecursively()
            if (backup.exists() && !installRoot.exists()) backup.renameTo(installRoot)
            throw failure
        }
    }

    /**
     * Reconciles deterministic install-root state with uniquely named backups/staging folders.
     * Only a directory whose complete manifest, file digests and 604-page inventory validate
     * may be restored. Staging folders are never promoted.
     */
    internal fun hasRecoveryCandidates(): Boolean {
        val parent = installRoot.absoluteFile.parentFile ?: return false
        val prefix = ".${installRoot.name}.backup-"
        return parent.listFiles()?.any { it.isDirectory && it.name.startsWith(prefix) } == true
    }

    internal fun <T> withPackageLock(block: () -> T): T = synchronized(PACKAGE_LOCK, block)

    internal fun recoverInterruptedInstall() = withPackageLock {
        recoverInterruptedInstallLocked()
    }

    private fun recoverInterruptedInstallLocked() {
        val parent = installRoot.absoluteFile.parentFile ?: return
        if (!parent.isDirectory) return

        val backupPrefix = ".${installRoot.name}.backup-"
        val stagingPrefix = ".${installRoot.name}.staging-"
        val backups = parent.listFiles { file ->
            file.isDirectory && file.name.startsWith(backupPrefix)
        }.orEmpty()
        val stagingFolders = parent.listFiles { file ->
            file.isDirectory && file.name.startsWith(stagingPrefix)
        }.orEmpty()

        val activeIsValid = installRoot.isDirectory &&
            runCatching { verifyInstalledDirectory(installRoot) }.isSuccess
        if (activeIsValid) {
            backups.forEach { it.deleteRecursively() }
            stagingFolders.forEach { it.deleteRecursively() }
            return
        }

        val validBackup = backups
            .sortedByDescending { it.lastModified() }
            .firstOrNull { candidate ->
                runCatching { verifyInstalledDirectory(candidate) }.isSuccess
            } ?: return

        val quarantined = if (installRoot.exists()) {
            val target = File(parent, ".${installRoot.name}.corrupt-${System.nanoTime()}")
            check(installRoot.renameTo(target)) {
                "Cannot preserve the invalid current Quran page directory."
            }
            target
        } else null

        if (!validBackup.renameTo(installRoot)) {
            if (quarantined != null && !installRoot.exists()) quarantined.renameTo(installRoot)
            error("Cannot restore the verified previous Quran page package.")
        }
        verifyInstalledDirectory(installRoot)
        stagingFolders.forEach { it.deleteRecursively() }
    }

    private fun verifyInstalledDirectory(directory: File) {
        require(directory.isDirectory) { "Installed Quran page directory is missing." }
        val manifestFile = File(directory, "VERSION.json")
        val noticeFile = File(directory, "NOTICE.txt")
        require(manifestFile.isFile && noticeFile.isFile && noticeFile.length() > 0L) {
            "Installed Quran page manifest or notice is missing."
        }
        val manifest = JSONObject(manifestFile.readText(Charsets.UTF_8))
        require(manifest.getString("name") == ARCHIVE_ROOT) { "Unexpected installed page package identity." }
        require(manifest.getInt("format_version") == 1) { "Unsupported installed page package format." }
        require(manifest.getInt("pages") == PAGE_COUNT) { "Installed page count is invalid." }
        require(manifest.getInt("surah_names") == SURAH_NAME_COUNT) { "Installed surah-name count is invalid." }

        val expected = manifest.getJSONObject("files")
        val expectedNames = (0 until expected.length()).map { expected.names().getString(it) }.toSet()
        val rootPath = directory.canonicalPath
        val actualFiles = directory.walkTopDown().filter { it.isFile }.associateBy { file ->
            require(file.canonicalPath.startsWith(rootPath + File.separator)) {
                "Installed Quran page file escapes its package directory."
            }
            file.relativeTo(directory).invariantSeparatorsPath
        }
        require(actualFiles.keys == expectedNames + setOf("VERSION.json", "NOTICE.txt")) {
            "Installed Quran page inventory differs from VERSION.json."
        }
        expectedNames.forEach { name ->
            require(name.isNotBlank() && !name.startsWith("/") && '\\' !in name &&
                name.split('/').none { it.isBlank() || it == "." || it == ".." }) {
                "Installed Quran page manifest contains an unsafe path."
            }
            val expectedHash = expected.getString(name)
            require(expectedHash.matches(SHA256)) { "Installed page manifest has an invalid checksum." }
            val actualHash = sha256(actualFiles.getValue(name))
            require(actualHash.equals(expectedHash, ignoreCase = true)) {
                "Installed Quran page checksum mismatch: $name"
            }
        }
        verifyPageInventory(expectedNames, directory)
    }

    private fun extractAndVerify(archiveFile: File, staging: File): Set<String> {
        var expanded = 0L
        val seen = linkedSetOf<String>()
        val digests = linkedMapOf<String, String>()
        var manifestBytes: ByteArray? = null
        var noticeSeen = false

        TarArchiveInputStream(GzipCompressorInputStream(BufferedInputStream(FileInputStream(archiveFile)))).use { tar ->
            while (true) {
                val entry = tar.nextTarEntry ?: break
                val rawName = entry.name
                val parts = rawName.split('/').filter { it.isNotEmpty() }
                require(!entry.isSymbolicLink && !entry.isLink && !entry.isSparse) {
                    "Links and sparse TAR entries are not allowed."
                }
                require(!rawName.startsWith('/') && '\\' !in rawName &&
                    parts.none { it == "." || it == ".." }) { "Unsafe TAR path: $rawName" }
                if (entry.isDirectory) continue
                require(entry.isFile) { "Only regular files are allowed in the page archive." }
                require(parts.size >= 2 && parts.first() == ARCHIVE_ROOT) {
                    "Unexpected page archive root/path: $rawName"
                }
                val relative = parts.drop(1).joinToString("/")
                require(relative.isNotBlank() && seen.add(relative)) {
                    "Duplicate or empty TAR member: $relative"
                }
                require(entry.size in 0..MAX_SINGLE_FILE_BYTES) { "TAR member exceeds the file size limit." }
                expanded += entry.size
                require(expanded <= maxExpandedBytes) { "Page archive exceeds expanded storage limit." }

                val target = File(staging, relative).canonicalFile
                require(target.path.startsWith(staging.canonicalPath + File.separator)) {
                    "TAR member escaped the staging directory."
                }
                check(target.parentFile.exists() || target.parentFile.mkdirs()) {
                    "Cannot create page package directory."
                }
                val digest = MessageDigest.getInstance("SHA-256")
                FileOutputStream(target).use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var copied = 0L
                    while (true) {
                        val count = tar.read(buffer)
                        if (count < 0) break
                        copied += count
                        require(copied <= entry.size && copied <= MAX_SINGLE_FILE_BYTES) {
                            "TAR member exceeded its declared size."
                        }
                        digest.update(buffer, 0, count)
                        output.write(buffer, 0, count)
                    }
                    require(copied == entry.size) { "TAR member was truncated: $relative" }
                }
                val hash = digest.digest().toHex()
                when (relative) {
                    "VERSION.json" -> manifestBytes = target.readBytes()
                    "NOTICE.txt" -> noticeSeen = target.length() > 0
                    else -> digests[relative] = hash
                }
            }
        }

        val manifestRaw = requireNotNull(manifestBytes) { "VERSION.json is missing." }
        require(noticeSeen) { "NOTICE.txt is missing or empty." }
        val manifest = JSONObject(manifestRaw.toString(Charsets.UTF_8))
        require(manifest.getString("name") == ARCHIVE_ROOT) { "Unexpected page package identity." }
        require(manifest.getInt("format_version") == 1) { "Unsupported QVP data format." }
        require(manifest.getInt("pages") == PAGE_COUNT) { "Page package must contain 604 pages." }
        require(manifest.getInt("surah_names") == SURAH_NAME_COUNT) { "Surah-name asset count is invalid." }

        val expected = manifest.getJSONObject("files")
        val expectedNames = (0 until expected.length()).map { expected.names().getString(it) }.toSet()
        require(digests.keys == expectedNames) {
            "VERSION.json file inventory does not match the archive payload."
        }
        expectedNames.forEach { name ->
            val expectedHash = expected.getString(name)
            require(expectedHash.matches(SHA256)) { "Invalid internal checksum for $name." }
            require(digests.getValue(name) == expectedHash) { "Internal SHA-256 mismatch: $name" }
        }
        require(seen == expectedNames + setOf("VERSION.json", "NOTICE.txt")) {
            "Archive contains unlisted or missing files."
        }
        return digests.keys
    }

    private fun verifyPageInventory(files: Set<String>, staging: File) {
        val pages = (1..PAGE_COUNT).map { "%03d.qvp".format(it) }.toSet()
        val words = (1..PAGE_COUNT).map { "%03d.words.json".format(it) }.toSet()
        val letters = (1..PAGE_COUNT).map { "%03d.qvl".format(it) }.toSet()
        require(pages.all(files::contains)) { "One or more of the 604 QVP pages are missing." }
        require(words.all(files::contains)) { "One or more of the 604 word sidecars are missing." }
        require(letters.all(files::contains)) { "One or more of the 604 verified QVL letter layers are missing." }
        require(files.count { it.startsWith("surah-names/qvp/") && Regex("[0-9]{3}\\.qvp").matches(it.substringAfterLast("/")) } == SURAH_NAME_COUNT) {
            "Surah-name QVP coverage is incomplete."
        }
        require(files.count { it.startsWith("surah-names/svg/") && Regex("[0-9]{3}\\.svg").matches(it.substringAfterLast("/")) } == SURAH_NAME_COUNT) {
            "Surah-name SVG coverage is incomplete."
        }
        REQUIRED_ASSETS.forEach { require(it in files) { "Required asset is missing: $it" } }
        pages.forEach { name ->
            val file = File(staging, name)
            require(file.isFile && file.length() >= QVP_HEADER_SIZE) { "QVP page is truncated: $name" }
            file.inputStream().use { input ->
                val header = ByteArray(QVP_HEADER_SIZE)
                require(input.read(header) == QVP_HEADER_SIZE) { "QVP page header is truncated: $name" }
                require(header.copyOfRange(0, 4).contentEquals(byteArrayOf(81, 86, 80, 49))) {
                    "Invalid QVP1 magic: $name"
                }
                val version = (header[4].toInt() and 0xff) or ((header[5].toInt() and 0xff) shl 8)
                val pageNumber = (header[8].toInt() and 0xff) or ((header[9].toInt() and 0xff) shl 8)
                require(version == 1 && pageNumber == name.substringBefore('.').toInt()) {
                    "QVP header version/page number mismatch: $name"
                }
            }
        }

        letters.forEach { name ->
            val file = File(staging, name)
            require(file.isFile && file.length() >= QVL_HEADER_SIZE) { "QVL letter layer is truncated: $name" }
            file.inputStream().use { input ->
                val header = ByteArray(QVL_HEADER_SIZE)
                require(input.read(header) == QVL_HEADER_SIZE) { "QVL letter-layer header is truncated: $name" }
                require(header.copyOfRange(0, 4).contentEquals(byteArrayOf(81, 86, 76, 49))) {
                    "Invalid QVL1 magic: $name"
                }
                val version = (header[4].toInt() and 0xff) or ((header[5].toInt() and 0xff) shl 8)
                val pageNumber = (header[8].toInt() and 0xff) or ((header[9].toInt() and 0xff) shl 8)
                require(version == 1 && pageNumber == name.substringBefore('.').toInt()) {
                    "QVL header version/page number mismatch: $name"
                }
            }
        }

    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().toHex()
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    companion object {
        private val PACKAGE_LOCK = Any()
        const val PAGE_COUNT = 604
        const val SURAH_NAME_COUNT = 114
        const val ARCHIVE_SIZE_BYTES = 51_834_293L
        const val ARCHIVE_SHA256 = "ea87660242ebdbffa9aad5014d3b055536df60f4472f9630dd196bc5cd9e0a04"
        private const val MAX_ARCHIVE_BYTES = 128L * 1024 * 1024
        private const val DEFAULT_MAX_EXPANDED_BYTES = 512L * 1024 * 1024
        private const val MAX_EXPANDED_BYTES = 512L * 1024 * 1024
        private const val MAX_SINGLE_FILE_BYTES = 64L * 1024 * 1024
        private const val QVP_HEADER_SIZE = 64\n        private const val QVL_HEADER_SIZE = 72
        private const val ARCHIVE_ROOT = "quran-engine-pages-hafs-kfgqpc"
        private val SHA256 = Regex("^[a-fA-F0-9]{64}$")
        private val REQUIRED_ASSETS = setOf(
            "atlas.qva", "atlas.json", "surah-names/qvp/all.qvp",
            "surah-names/svg/all.svg", "surah-names/surah-names.woff2",
            "surah-names/surah-names.css", "surah-names/map.json"
        )
    }
}
