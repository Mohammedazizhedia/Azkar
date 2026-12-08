package ai.bfb.azkar.data.quran

import org.json.JSONObject

/** Strict, side-effect-free parser for catalog bytes after publisher signature verification. */
internal object QuranDownloadCatalogParser {
    fun parse(catalogBytes: ByteArray): List<QuranDownloadCatalogItem> {
        val root = JSONObject(catalogBytes.toString(Charsets.UTF_8))
        require(root.getInt("schemaVersion") == 1) { "Unsupported catalog schema." }
        val packages = root.getJSONArray("packages")
        require(packages.length() <= 200) { "Catalog contains too many packages." }
        val ids = mutableSetOf<String>()
        return (0 until packages.length()).map { index ->
            val item = packages.getJSONObject(index)
            val packageId = item.getString("packageId")
            require(packageId.matches(PACKAGE_ID)) { "Invalid package ID." }
            require(ids.add(packageId)) { "Duplicate package ID." }
            val category = item.getString("category")
            require(category in QuranDownloadCenterRepository.SUPPORTED_CATEGORIES) { "Unknown package category." }
            val url = item.getString("url")
            require(isTrustedHttpsUrl(url)) { "Package URL must use HTTPS." }
            val sha256 = item.getString("sha256")
            require(sha256.matches(SHA256)) { "Invalid package SHA-256." }
            val size = item.getLong("sizeBytes")
            require(size in 1..MAX_PACKAGE_BYTES) { "Package size is outside the supported catalog range." }
            val title = item.getString("title").trim()
            val version = item.getString("version").trim()
            val source = item.getString("sourceName").trim()
            val sourceUrl = item.getString("sourceUrl").trim()
            val license = item.getString("licenseName").trim()
            val licenseUrl = item.getString("licenseUrl").trim()
            require(isTrustedHttpsUrl(sourceUrl) && isTrustedHttpsUrl(licenseUrl)) { "Source and license URLs must use HTTPS." }
            require(title.isNotBlank() && version.isNotBlank() && source.isNotBlank() && license.isNotBlank()) {
                "Package title, version, source, and license are required."
            }
            if (category == QuranDownloadCenterRepository.CATEGORY_QURAN_TEXT) {
                require(
                    source == QuranDownloadCenterRepository.TANZIL_SOURCE_NAME &&
                        sourceUrl == QuranDownloadCenterRepository.TANZIL_SOURCE_URL &&
                        license == QuranDownloadCenterRepository.TANZIL_LICENSE_NAME &&
                        licenseUrl == QuranDownloadCenterRepository.TANZIL_LICENSE_URL
                ) { "The standalone Quran text package must use the verified Tanzil source and license." }
                require(item.optString("riwaya") == "HAFS_AN_ASIM") { "Unsupported Quran riwaya in standalone package." }
            }
            QuranDownloadCatalogItem(
                packageId = packageId,
                title = title,
                category = category,
                version = version,
                sizeBytes = size,
                sourceName = source,
                sourceUrl = sourceUrl,
                licenseName = license,
                licenseUrl = licenseUrl,
                url = url,
                sha256 = sha256.lowercase(),
                language = item.optString("language"),
                riwaya = item.optString("riwaya"),
                edition = item.optString("edition"),
                updatedAt = item.optString("updatedAt"),
                description = item.optString("description")
            )
        }
    }

    private fun isTrustedHttpsUrl(value: String): Boolean = runCatching {
        val parsed = java.net.URL(value)
        parsed.protocol == "https" && !parsed.host.isNullOrBlank() &&
            parsed.userInfo == null && parsed.port in listOf(-1, 443) &&
            parsed.query == null && parsed.ref == null
    }.getOrDefault(false)

    private val PACKAGE_ID = Regex("^[a-zA-Z0-9][a-zA-Z0-9._-]{0,95}$")
    private val SHA256 = Regex("^[a-fA-F0-9]{64}$")
    private const val MAX_PACKAGE_BYTES = 2L * 1024L * 1024L * 1024L
}
