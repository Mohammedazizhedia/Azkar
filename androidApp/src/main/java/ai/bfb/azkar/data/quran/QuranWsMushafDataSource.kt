package ai.bfb.azkar.data.quran

import android.content.Context
import android.graphics.Typeface
import ws.quran.qurantext.MarkKind
import ws.quran.qurantext.Mushaf
import java.io.File
import java.security.MessageDigest

/**
 * Offline adapter for quran-ws/quran-text's bundled Hafs edition.
 *
 * Page boundaries are taken from the source edition. The library's line layer is
 * explicitly marked as reconstructed by quran-ws, not directly encoded in the
 * Hafs v3.0 Word release; callers must not describe it as independently
 * publisher-verified printed-line artwork.
 */
class QuranWsMushafDataSource private constructor(
    private val mushaf: Mushaf
) {
    val wordCount: Int get() = mushaf.wordCount
    val ayahCount: Int get() = mushaf.ayahCount
    val pageCount: Int get() = mushaf.pageCount
    val textSourceSha256: String
        get() = mushaf.provenance.getJSONObject("text").getString("sha256")
    val fontSha256: String get() = mushaf.font.sha256
    val fontFamilyName: String get() = mushaf.font.family

    init {
        require(mushaf.key == "hafs") { "Only the bundled Hafs edition is enabled in Azkar." }
        require(mushaf.wordCount == EXPECTED_WORD_COUNT)
        require(mushaf.ayahCount == EXPECTED_AYAH_COUNT)
        require(mushaf.pageCount == EXPECTED_PAGE_COUNT)
        require(mushaf.has("pages") && mushaf.has("lines") && mushaf.has("marks"))
    }

    fun page(number: Int): QuranWsMushafPage {
        require(number in 1..pageCount) { "Page must be between 1 and $pageCount." }
        val sourcePage = mushaf.page(number)
        return QuranWsMushafPage(
            number = number,
            renderedText = sourcePage.render(
                marks = MarkKind.all,
                ayahMarks = true,
                lines = true
            ),
            reconstructedLineCount = sourcePage.lines.size,
            firstAyahKey = sourcePage.firstAyah?.key,
            lastAyahKey = sourcePage.lastAyah?.key
        )
    }

    /**
     * Extracts the font embedded by the quran-ws artifact and verifies its
     * published per-font SHA-256 before making it available to Android.
     */
    fun verifiedTypeface(context: Context): Typeface? = runCatching {
        val font = mushaf.font
        val bytes = font.open()?.use { it.readBytes() }
            ?: error("The quran-ws Hafs font resource is missing.")
        require(sha256(bytes).equals(font.sha256, ignoreCase = true)) {
            "The bundled Hafs font checksum does not match its provenance."
        }
        val target = File(context.filesDir, "quran/quran-ws/${font.file.substringAfterLast('/')}")
        target.parentFile?.let { parent ->
            check(parent.exists() || parent.mkdirs()) { "Cannot create Quran font directory." }
        }
        if (!target.isFile || !sha256(target.readBytes()).equals(font.sha256, ignoreCase = true)) {
            target.writeBytes(bytes)
        }
        Typeface.createFromFile(target)
    }.getOrNull()

    companion object {
        const val SOURCE_NAME = "quran-ws/quran-text"
        const val SOURCE_URL = "https://github.com/quran-ws/quran-text"
        const val SOURCE_VERSION = "0.1.0"
        const val SOURCE_LICENSE = "CC BY 4.0 for project code/data work; underlying Quran text and font retain KFGQPC terms."
        const val SOURCE_LICENSE_URL = "https://creativecommons.org/licenses/by/4.0/"
        const val EXPECTED_WORD_COUNT = 77_432
        const val EXPECTED_AYAH_COUNT = 6_236
        const val EXPECTED_PAGE_COUNT = 604

        fun bundled(): QuranWsMushafDataSource =
            QuranWsMushafDataSource(Mushaf.hafs())

        private fun sha256(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256")
                .digest(bytes)
                .joinToString("") { "%02x".format(it) }
    }
}

data class QuranWsMushafPage(
    val number: Int,
    /** Source words and signs with quran-ws line breaks and ayah markers. */
    val renderedText: String,
    /** Reconstructed by quran-ws from its cited layout evidence. */
    val reconstructedLineCount: Int,
    val firstAyahKey: String?,
    val lastAyahKey: String?
)
