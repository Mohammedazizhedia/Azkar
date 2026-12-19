package ai.bfb.azkar.data.quranws

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale

/**
 * Reads QVP1 page files from an already verified and atomically installed Quran.ws page package.
 *
 * This is not an installer: callers must only point it at a package directory after the signed
 * catalog, archive digest, internal VERSION.json file digests and complete 604-page inventory
 * have been validated by the dedicated madinah_pages installer.
 */
class QuranWsPageStore(installedPackageDirectory: File) {
    private val root = installedPackageDirectory.canonicalFile

    init {
        val installer = QuranWsMadinahPagesInstaller(root)
        if (installer.hasRecoveryCandidates()) {
            installer.recoverInterruptedInstall()
        }
    }

    fun readPageBytes(pageNumber: Int): ByteArray = QuranWsMadinahPagesInstaller(root).withPackageLock {
        readPageBytesLocked(pageNumber)
    }

    /** Reads a page and its matching letter layer under one package lock. */
    fun readPageAndLetterLayerBytes(pageNumber: Int): Pair<ByteArray, ByteArray> =
        QuranWsMadinahPagesInstaller(root).withPackageLock {
            readPageBytesLocked(pageNumber) to readLetterLayerBytesLocked(pageNumber)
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
    }
}
