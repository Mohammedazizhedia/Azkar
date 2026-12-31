package ai.bfb.azkar.data.quranws

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.Locale
import org.json.JSONObject

/** Verified data files for one printed page, read atomically under the package lock. */
data class QuranWsPageAssets(
    val pageBytes: ByteArray,
    val wordSidecarBytes: ByteArray,
    val letterLayerBytes: ByteArray
)

/**
 * Reads QVP1 page files from an already verified and atomically installed Quran.ws page package.
 *
 * This is not an installer: callers must only point it at a package directory after the signed
 * catalog, archive digest, internal VERSION.json file digests and complete 604-page inventory
 * have been validated by the dedicated madinah_pages installer.
 */
class QuranWsPageStore(
    installedPackageDirectory: File,
    private val requireVerifiedManifest: Boolean = true
) {
    private val root = installedPackageDirectory.canonicalFile
    private val expectedHashes: Map<String, String>?

    init {
        val installer = QuranWsMadinahPagesInstaller(root)
        if (installer.hasRecoveryCandidates()) {
            installer.recoverInterruptedInstall()
        }
        expectedHashes = if (requireVerifiedManifest) loadExpectedHashes() else null
    }

    private fun loadExpectedHashes(): Map<String, String> {
        val manifestFile = File(root, "VERSION.json")
        val noticeFile = File(root, "NOTICE.txt")
        require(manifestFile.isFile && noticeFile.isFile && noticeFile.length() > 0L) {
            "Installed Quran page package is missing its manifest or source notice."
        }
        val manifest = JSONObject(manifestFile.readText(Charsets.UTF_8))
        require(manifest.optString("name") == "quran-engine-pages-hafs-kfgqpc" &&
            manifest.optInt("format_version", -1) == 1 &&
            manifest.optInt("pages", -1) == PAGE_COUNT
        ) { "Installed Quran page manifest identity or version is invalid." }
        val files = manifest.optJSONObject("files")
            ?: error("Installed Quran page manifest has no file digest inventory.")
        val hashes = buildMap {
            val names = files.names() ?: error("Installed Quran page digest inventory is empty.")
            for (index in 0 until names.length()) {
                val name = names.getString(index)
                val hash = files.optString(name)
                require(name.isNotBlank() && !name.startsWith("/") && '\\' !in name &&
                    name.split('/').none { it.isBlank() || it == "." || it == ".." }
                ) { "Installed Quran page manifest contains an unsafe path." }
                require(hash.matches(SHA256)) { "Installed Quran page manifest contains an invalid digest." }
                put(name, hash.lowercase(Locale.ROOT))
            }
        }
        require((1..PAGE_COUNT).all { "%03d.qvp".format(Locale.ROOT, it) in hashes }) {
            "Installed Quran page manifest does not cover all 604 pages."
        }
        require((1..PAGE_COUNT).all { "%03d.qvl".format(Locale.ROOT, it) in hashes }) {
            "Installed Quran page manifest does not cover all 604 letter layers."
        }
        require((1..PAGE_COUNT).all { "%03d.words.json".format(Locale.ROOT, it) in hashes }) {
            "Installed Quran page manifest does not cover all 604 word sidecars."
        }
        return hashes
    }

    private fun verifyPayloadHash(relativePath: String, bytes: ByteArray) {
        val hashes = expectedHashes ?: return
        val expected = hashes[relativePath]
            ?: error("Installed Quran package manifest does not list $relativePath.")
        val actual = MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }
        require(actual == expected) { "Installed Quran package payload checksum mismatch: $relativePath" }
    }

    fun readPageBytes(pageNumber: Int): ByteArray = QuranWsMadinahPagesInstaller(root).withPackageLock {
        readPageBytesLocked(pageNumber)
    }

    /** Reads the page, word-form sidecar and letter layer under one package lock. */
    fun readPageAssets(pageNumber: Int): QuranWsPageAssets =
        QuranWsMadinahPagesInstaller(root).withPackageLock {
            QuranWsPageAssets(
                pageBytes = readPageBytesLocked(pageNumber),
                wordSidecarBytes = readWordSidecarBytesLocked(pageNumber),
                letterLayerBytes = readLetterLayerBytesLocked(pageNumber)
            )
        }

    /** Reads a page and its matching letter layer under one package lock. */
    fun readPageAndLetterLayerBytes(pageNumber: Int): Pair<ByteArray, ByteArray> =
        QuranWsMadinahPagesInstaller(root).withPackageLock {
            readPageBytesLocked(pageNumber) to readLetterLayerBytesLocked(pageNumber)
        }

    /** Reads the verified text-form sidecar paired with the same QVP page. */
    fun readWordSidecarBytes(pageNumber: Int): ByteArray =
        QuranWsMadinahPagesInstaller(root).withPackageLock { readWordSidecarBytesLocked(pageNumber) }

    private fun readWordSidecarBytesLocked(pageNumber: Int): ByteArray {
        require(pageNumber in 1..PAGE_COUNT) { "Mushaf page must be between 1 and $PAGE_COUNT" }
        val file = File(root, "%03d.words.json".format(Locale.ROOT, pageNumber)).canonicalFile
        require(file.parentFile == root) { "Word-sidecar path escaped the installed package directory." }
        require(file.isFile) { "Mushaf word sidecar $pageNumber is not installed." }
        val bytes = file.readBytes()
        require(bytes.isNotEmpty() && bytes.size <= MAX_WORD_SIDECAR_BYTES) {
            "Mushaf word sidecar $pageNumber is empty or oversized."
        }
        require(JSONObject(bytes.toString(Charsets.UTF_8)).length() > 0) {
            "Mushaf word sidecar $pageNumber contains no word forms."
        }
        verifyPayloadHash(file.name, bytes)
        return bytes
    }

    /** Reads the verified letter segmentation layer paired with the same QVP page. */
    fun readLetterLayerBytes(pageNumber: Int): ByteArray =
        QuranWsMadinahPagesInstaller(root).withPackageLock { readLetterLayerBytesLocked(pageNumber) }

    private fun readLetterLayerBytesLocked(pageNumber: Int): ByteArray {
        require(pageNumber in 1..PAGE_COUNT) { "Mushaf page must be between 1 and $PAGE_COUNT" }
        val file = File(root, "%03d.qvl".format(Locale.ROOT, pageNumber)).canonicalFile
        require(file.parentFile == root) { "Letter-layer path escaped the installed package directory." }
        require(file.isFile) { "Mushaf letter layer $pageNumber is not installed." }
        val bytes = file.readBytes()
        require(bytes.size >= QVL_HEADER_SIZE) { "Mushaf letter layer $pageNumber has a truncated QVL header." }
        require(bytes[0] == 'Q'.code.toByte() && bytes[1] == 'V'.code.toByte() &&
            bytes[2] == 'L'.code.toByte() && bytes[3] == '1'.code.toByte()
        ) { "Mushaf letter layer $pageNumber has an invalid QVL magic header." }
        val header = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        require((header.getShort(QVL_FORMAT_VERSION_OFFSET).toInt() and 0xffff) == QVL_FORMAT_VERSION) {
            "Unsupported QVL format version."
        }
        require((header.getShort(QVL_PAGE_NUMBER_OFFSET).toInt() and 0xffff) == pageNumber) {
            "QVL letter layer file name and embedded page number do not match."
        }
        verifyPayloadHash(file.name, bytes)
        return bytes
    }

    private fun readPageBytesLocked(pageNumber: Int): ByteArray {
        require(pageNumber in 1..PAGE_COUNT) {
            "Mushaf page must be between 1 and $PAGE_COUNT"
        }

        val file = File(root, "%03d.qvp".format(Locale.ROOT, pageNumber)).canonicalFile
        require(file.parentFile == root) { "Page path escaped the installed package directory." }
        require(file.isFile) { "Mushaf page $pageNumber is not installed." }

        val bytes = file.readBytes()
        require(bytes.size >= HEADER_SIZE) { "Mushaf page $pageNumber has a truncated QVP header." }
        require(bytes[0] == 'Q'.code.toByte() &&
            bytes[1] == 'V'.code.toByte() &&
            bytes[2] == 'P'.code.toByte() &&
            bytes[3] == '1'.code.toByte()
        ) { "Mushaf page $pageNumber has an invalid QVP magic header." }

        val header = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val formatVersion = header.getShort(FORMAT_VERSION_OFFSET).toInt() and 0xffff
        val encodedPageNumber = header.getShort(PAGE_NUMBER_OFFSET).toInt() and 0xffff
        require(formatVersion == QVP_FORMAT_VERSION) {
            "Unsupported QVP format version $formatVersion."
        }
        require(encodedPageNumber == pageNumber) {
            "QVP page file name and embedded page number do not match."
        }
        verifyPayloadHash(file.name, bytes)
        return bytes
    }

    companion object {
        const val PAGE_COUNT = 604
        const val HEADER_SIZE = 64
        const val QVP_FORMAT_VERSION = 1
        const val QVL_HEADER_SIZE = 72
        const val QVL_FORMAT_VERSION = 1
        private const val QVL_FORMAT_VERSION_OFFSET = 4
        private const val QVL_PAGE_NUMBER_OFFSET = 8
        private const val FORMAT_VERSION_OFFSET = 4
        private const val PAGE_NUMBER_OFFSET = 8
        private const val MAX_WORD_SIDECAR_BYTES = 1024 * 1024
        private val SHA256 = Regex("^[a-f0-9]{64}$")
    }
}
