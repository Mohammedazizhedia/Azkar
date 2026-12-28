package ai.bfb.azkar.data.quran

import ai.bfb.azkar.BuildConfig
import ai.bfb.azkar.data.quranws.QuranWsMadinahPackageContract
import ai.bfb.azkar.data.quranws.QuranWsMadinahPagesDownloadWorker
import ai.bfb.azkar.data.quranws.QuranWsPageStore
import android.content.Context
import android.os.StatFs
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkInfo
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.net.HttpURLConnection
import java.net.URL
import java.io.File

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

/** Fetches publisher-signed metadata and schedules integrity-checked downloads. */
class QuranDownloadCenterRepository(private val context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    fun savedCatalogUrl(): String = preferences.getString(KEY_CATALOG_URL, DEFAULT_SIGNED_CATALOG_URL).orEmpty()

    fun saveCatalogUrl(value: String) {
        val normalized = value.trim()
        require(normalized.isEmpty() || isTrustedHttpsUrl(normalized)) {
            "رابط الكتالوج يجب أن يستخدم HTTPS دون بيانات دخول أو منفذ غير قياسي."
        }
        preferences.edit().putString(KEY_CATALOG_URL, normalized).apply()
    }

    fun loadCatalog(catalogUrl: String): List<QuranDownloadCatalogItem> {
        require(isTrustedHttpsUrl(catalogUrl)) { "رابط الكتالوج غير صالح أو لا يستخدم HTTPS." }
        val catalogBytes = fetch(catalogUrl, MAX_CATALOG_BYTES)
        val signatureBytes = fetch("$catalogUrl.sig", MAX_SIGNATURE_BYTES)
        check(QuranCatalogSignatureVerifier.verify(
            catalogBytes,
            signatureBytes.toString(Charsets.UTF_8).trim(),
            BuildConfig.QURAN_CATALOG_PUBLIC_KEY_X509
        )) { "توقيع كتالوج التنزيلات غير صحيح." }
        return QuranDownloadCatalogParser.parse(catalogBytes)
    }

    fun enqueueDownload(catalogUrl: String, item: QuranDownloadCatalogItem, allowMetered: Boolean, restartWaitingWork: Boolean = false) {
        require(isTrustedHttpsUrl(catalogUrl))
        check(availableStorageBytes() >= item.sizeBytes + STORAGE_RESERVE_BYTES) {
            "المساحة المتاحة لا تكفي لتنزيل الحزمة."
        }

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(if (allowMetered) NetworkType.CONNECTED else NetworkType.UNMETERED)
            .build()
        val request = when (item.category) {
            CATEGORY_QURAN_TEXT -> {
                require(item.sourceName == TANZIL_SOURCE_NAME &&
                    item.sourceUrl == TANZIL_SOURCE_URL &&
                    item.licenseName == TANZIL_LICENSE_NAME &&
                    item.licenseUrl == TANZIL_LICENSE_URL
                ) { "Standalone Quran text downloads are currently restricted to the verified Tanzil license." }
                require(item.sizeBytes <= MAX_INSTALLABLE_QURAN_BYTES) {
                    "حجم حزمة النص القرآني يتجاوز الحد الحالي."
                }
                OneTimeWorkRequestBuilder<QuranPackageDownloadWorker>()
                    .setConstraints(constraints)
                    .setInputData(
                        Data.Builder()
                            .putString(QuranPackageDownloadWorker.KEY_CATALOG_URL, catalogUrl)
                            .putString(QuranPackageDownloadWorker.KEY_PACKAGE_ID, item.packageId)
                            .putLong(QuranPackageDownloadWorker.KEY_EXPECTED_SIZE, item.sizeBytes)
                            .build()
                    )
                    .build()
            }
            CATEGORY_MADINAH_PAGES -> {
                QuranWsMadinahPackageContract.validate(item)
                check(availableStorageBytes() >= item.sizeBytes + MADINAH_EXPANSION_RESERVE_BYTES) {
                    "تحتاج صفحات المصحف إلى مساحة إضافية لاستخراج الحزمة والتحقق منها بأمان."
                }
                OneTimeWorkRequestBuilder<QuranWsMadinahPagesDownloadWorker>()
                    .setConstraints(constraints)
                    .setInputData(
                        Data.Builder()
                            .putString(QuranWsMadinahPagesDownloadWorker.KEY_CATALOG_URL, catalogUrl)
                            .putString(QuranWsMadinahPagesDownloadWorker.KEY_PACKAGE_ID, item.packageId)
                            .putLong(QuranWsMadinahPagesDownloadWorker.KEY_EXPECTED_SIZE, item.sizeBytes)
                            .build()
                    )
                    .build()
            }
            else -> error("هذا النوع يحتاج مخزنًا ومثبتًا مستقلين قبل السماح بتنزيله.")
        }

        WorkManager.getInstance(context).enqueueUniqueWork(
            workName(item.packageId),
            if (restartWaitingWork) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP,
            request
        )
    }

    fun isMadinahPagesInstalled(): Boolean {
        val directory = File(context.filesDir, "quran-ws/madinah-pages-${QuranWsMadinahPackageContract.VERSION}")
        return runCatching {
            val store = QuranWsPageStore(directory)
            // A page is ready only when both its QVP image and required QVL letter layer
            // are readable. The reader deliberately fails closed rather than silently
            // dropping letter-level interaction when a QVL layer is absent or corrupt.
            val firstPage = store.readPageAndLetterLayerBytes(1)
            val lastPage = store.readPageAndLetterLayerBytes(604)
            firstPage.first.isNotEmpty() && firstPage.second.isNotEmpty() &&
                lastPage.first.isNotEmpty() && lastPage.second.isNotEmpty()
        }.getOrDefault(false)
    }

    fun cancelDownload(packageId: String) {
        require(packageId.matches(PACKAGE_ID_PATTERN))
        WorkManager.getInstance(context).cancelUniqueWork(workName(packageId))
    }

    fun availableStorageBytes(): Long = StatFs(context.cacheDir.absolutePath).availableBytes

    fun workName(packageId: String): String = "quran-package-$packageId"

    private fun fetch(url: String, maxBytes: Int): ByteArray {
        require(isTrustedHttpsUrl(url))
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            instanceFollowRedirects = false
            setRequestProperty("Accept", "application/json, text/plain")
        }
        try {
            connection.connect()
            check(connection.responseCode in 200..299) {
                "تعذر جلب بيانات الكتالوج (HTTP ${connection.responseCode})."
            }
            check(connection.contentLengthLong <= maxBytes) { "استجابة الكتالوج أكبر من الحد المسموح." }
            val output = java.io.ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var total = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    check(total <= maxBytes) { "استجابة الكتالوج أكبر من الحد المسموح." }
                    output.write(buffer, 0, count)
                }
            }
            return output.toByteArray()
        } finally {
            connection.disconnect()
        }
    }

    private fun isTrustedHttpsUrl(value: String): Boolean = runCatching {
        val parsed = URL(value)
        parsed.protocol == "https" && parsed.host.isNotBlank() &&
            parsed.userInfo == null && parsed.port in listOf(-1, 443) &&
            parsed.query == null && parsed.ref == null
    }.getOrDefault(false)

    companion object {
        const val CATEGORY_QURAN_TEXT = "quran_text"
        const val CATEGORY_MADINAH_PAGES = "madinah_pages"
        const val CATEGORY_TAJWEED_WORD_MEANINGS = "tajweed_word_meanings"
        const val TANZIL_SOURCE_NAME = "Tanzil Project"
        const val TANZIL_SOURCE_URL = "https://tanzil.net"
        const val TANZIL_LICENSE_NAME = "Creative Commons Attribution 3.0"
        const val TANZIL_LICENSE_URL = "https://creativecommons.org/licenses/by/3.0/"
        val SUPPORTED_CATEGORIES = setOf(
            CATEGORY_QURAN_TEXT, "madinah_pages", "tafsir",
            "translation", "tajweed_word_meanings", "recitation"
        )
        private const val PREFERENCES = "azkar_quran_download_center"
        private const val KEY_CATALOG_URL = "signed_catalog_url"
        const val DEFAULT_SIGNED_CATALOG_URL = "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/catalog.json"
        private const val MAX_CATALOG_BYTES = 512 * 1024
        private const val MAX_SIGNATURE_BYTES = 4096
        const val MAX_INSTALLABLE_QURAN_BYTES = 20L * 1024L * 1024L
        const val STORAGE_RESERVE_BYTES = 10L * 1024L * 1024L
        private const val MADINAH_EXPANSION_RESERVE_BYTES = 560L * 1024L * 1024L
        private val PACKAGE_ID_PATTERN = Regex("^[a-zA-Z0-9][a-zA-Z0-9._-]{0,95}$")
    }
}

/** A persisted queued/blocked request may belong to a previous app version; expose an explicit restart path. */
internal fun isDownloadWorkWaiting(state: WorkInfo.State?): Boolean =
    state == WorkInfo.State.ENQUEUED || state == WorkInfo.State.BLOCKED
