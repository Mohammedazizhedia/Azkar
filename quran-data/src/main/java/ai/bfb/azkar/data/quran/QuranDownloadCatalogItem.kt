package ai.bfb.azkar.data.quran

data class QuranDownloadCatalogItem(
    val packageId: String,
    val title: String,
    val category: String,
    val version: String,
    val sizeBytes: Long,
    val sourceName: String,
    val sourceUrl: String,
    val licenseName: String,
    val licenseUrl: String,
    val url: String,
    val sha256: String,
    val language: String = "",
    val riwaya: String = "",
    val edition: String = "",
    val updatedAt: String = "",
    val description: String = ""
)
