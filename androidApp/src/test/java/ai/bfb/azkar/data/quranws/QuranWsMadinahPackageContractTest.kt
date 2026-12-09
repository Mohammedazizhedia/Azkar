package ai.bfb.azkar.data.quranws

import ai.bfb.azkar.data.quran.QuranDownloadCatalogItem
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranWsMadinahPackageContractTest {
    @Test
    fun acceptsOnlyThePinnedSignedReleaseMetadata() {
        QuranWsMadinahPackageContract.validate(validItem())
        assertTrue(QuranWsMadinahPackageContract.isAllowedInitialAsset(validItem().url))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDifferentArchiveDigest() {
        QuranWsMadinahPackageContract.validate(validItem().copy(sha256 = "0".repeat(64)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDifferentReleaseVersion() {
        QuranWsMadinahPackageContract.validate(validItem().copy(version = "latest"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDifferentDownloadUrl() {
        QuranWsMadinahPackageContract.validate(validItem().copy(url = "https://example.org/pages.tar.gz"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDifferentSource() {
        QuranWsMadinahPackageContract.validate(validItem().copy(sourceName = "Unknown mirror"))
    }

    @Test
    fun acceptsOnlyHttpsRedirectsToKnownGitHubAssetHosts() {
        assertTrue(
            QuranWsMadinahPackageContract.isAllowedRedirectUrl(
                "https://release-assets.githubusercontent.com/github-production-release-asset/asset?token=signed"
            )
        )
        assertTrue(
            QuranWsMadinahPackageContract.isAllowedRedirectUrl(
                "https://objects.githubusercontent.com/github-production-release-asset/asset?token=signed"
            )
        )
        assertFalse(
            QuranWsMadinahPackageContract.isAllowedRedirectUrl(
                "http://release-assets.githubusercontent.com/asset"
            )
        )
        assertFalse(
            QuranWsMadinahPackageContract.isAllowedRedirectUrl(
                "https://evil.example.org/asset"
            )
        )
        assertFalse(
            QuranWsMadinahPackageContract.isAllowedRedirectUrl(
                "https://release-assets.githubusercontent.com:8443/asset"
            )
        )
    }

    private fun validItem() = QuranDownloadCatalogItem(
        packageId = QuranWsMadinahPackageContract.PACKAGE_ID,
        title = "صفحات مصحف المدينة — حفص",
        category = QuranWsMadinahPackageContract.CATEGORY,
        version = QuranWsMadinahPackageContract.VERSION,
        sizeBytes = QuranWsMadinahPackageContract.ARCHIVE_SIZE_BYTES,
        sourceName = QuranWsMadinahPackageContract.SOURCE_NAME,
        sourceUrl = QuranWsMadinahPackageContract.SOURCE_URL,
        licenseName = "KFGQPC artwork terms with Quran.ws data notices",
        licenseUrl = "https://github.com/quran-ws/quran-engine",
        url = QuranWsMadinahPackageContract.ARCHIVE_URL,
        sha256 = QuranWsMadinahPackageContract.ARCHIVE_SHA256,
        riwaya = "HAFS_AN_ASIM",
        edition = "KFGQPC Madinah Hafs 1441 AH"
    )
}
