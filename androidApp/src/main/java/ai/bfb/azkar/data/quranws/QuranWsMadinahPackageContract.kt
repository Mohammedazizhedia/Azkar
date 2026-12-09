package ai.bfb.azkar.data.quranws

import ai.bfb.azkar.data.quran.QuranDownloadCatalogItem
import java.net.URL
import java.util.Locale

/**
 * Immutable allowlist for the upstream Quran.ws Madinah page archive.
 * The catalog remains publisher-signed; these pins prevent a validly signed but
 * unintended package from being routed into this installer.
 */
internal object QuranWsMadinahPackageContract {
    const val CATEGORY = "madinah_pages"
    const val PACKAGE_ID = "quran.ws.madinah.hafs.kfgqpc"
    const val VERSION = "data-v0.7.0"
    const val SOURCE_NAME = "quran-ws/quran-engine"
    const val SOURCE_URL = "https://github.com/quran-ws/quran-engine"
    const val LICENSE_NAME = "Quran.ws CC BY 4.0 data; KFGQPC artwork terms"
    const val LICENSE_URL = "https://github.com/quran-ws/quran-engine/blob/data-v0.7.0/LICENSE"
    const val ARCHIVE_URL =
        "https://github.com/quran-ws/quran-engine/releases/download/data-v0.7.0/quran-engine-pages-hafs-kfgqpc.tar.gz"
    const val ARCHIVE_SIZE_BYTES = 51_834_293L
    const val ARCHIVE_SHA256 =
        "ea87660242ebdbffa9aad5014d3b055536df60f4472f9630dd196bc5cd9e0a04"

    private val redirectHosts = setOf(
        "github.com",
        "release-assets.githubusercontent.com",
        "objects.githubusercontent.com",
        "github-releases.githubusercontent.com"
    )

    fun validate(item: QuranDownloadCatalogItem) {
        require(item.category == CATEGORY) { "Package is not a Madinah page archive." }
        require(item.packageId == PACKAGE_ID) { "Unexpected Madinah page package ID." }
        require(item.version == VERSION) { "Unexpected Quran.ws page archive version." }
        require(item.sizeBytes == ARCHIVE_SIZE_BYTES) { "Madinah page archive size differs from the pinned release." }
        require(item.sha256.equals(ARCHIVE_SHA256, ignoreCase = true)) {
            "Madinah page archive digest differs from the pinned release."
        }
        require(item.url == ARCHIVE_URL) { "Madinah page archive URL is not the pinned GitHub release asset." }
        require(item.sourceName == SOURCE_NAME && item.sourceUrl == SOURCE_URL) {
            "Madinah page archive source metadata is not the pinned Quran.ws project."
        }
        require(item.licenseName == LICENSE_NAME && item.licenseUrl == LICENSE_URL) {
            "Madinah page archive license metadata does not identify the combined Quran.ws/KFGQPC terms."
        }
        require(item.riwaya == "HAFS_AN_ASIM") { "Madinah page archive must use Hafs an Asim." }
    }

    fun isAllowedInitialAsset(url: String): Boolean = url == ARCHIVE_URL

    fun isAllowedRedirectUrl(url: String): Boolean = runCatching {
        val parsed = URL(url)
        parsed.protocol.equals("https", ignoreCase = true) &&
            parsed.host.lowercase(Locale.ROOT) in redirectHosts &&
            parsed.userInfo == null &&
            parsed.port in listOf(-1, 443) &&
            parsed.ref == null &&
            parsed.path.isNotBlank()
    }.getOrDefault(false)
}
