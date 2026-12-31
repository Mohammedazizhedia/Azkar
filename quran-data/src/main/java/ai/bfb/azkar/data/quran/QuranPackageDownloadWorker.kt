package ai.bfb.azkar.data.quran

import android.content.Context
import android.os.StatFs
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Downloads a signed quran_text catalog entry, verifies its exact size and SHA-256,
 * then asks the primary Quran package repository to validate and atomically install it.
 */
class QuranPackageDownloadWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val catalogUrl = inputData.getString(KEY_CATALOG_URL)
            ?: return Result.failure(workDataOf(KEY_ERROR to "رابط كتالوج النص القرآني غير موجود."))
        val packageId = inputData.getString(KEY_PACKAGE_ID)
            ?: return Result.failure(workDataOf(KEY_ERROR to "معرّف حزمة النص القرآني غير موجود."))
        val expectedSize = inputData.getLong(KEY_EXPECTED_SIZE, -1L)
        if (expectedSize !in 1..MAX_DOWNLOAD_BYTES) {
            return Result.failure(workDataOf(KEY_ERROR to "حجم حزمة النص القرآني في الكتالوج غير صالح."))
        }
        if (!isTrustedHttpsUrl(catalogUrl)) {
            return Result.failure(workDataOf(KEY_ERROR to "رابط كتالوج النص القرآني غير موثوق."))
        }

        val catalogData = runCatching { fetchCatalog(catalogUrl) }.getOrElse { return Result.retry() }
        val entry = runCatching {
            verifyCatalogAndFindEntry(catalogData.first, catalogData.second, packageId, expectedSize)
        }.getOrElse {
            return Result.failure(workDataOf(KEY_ERROR to (it.message ?: "تعذر التحقق من كتالوج النص القرآني.")))
        }

        val target = File(applicationContext.cacheDir, "quran-download-$packageId-${entry.sha256}.part")
        if (target.exists() && target.length() > entry.sizeBytes) target.delete()
        if (StatFs(applicationContext.cacheDir.absolutePath).availableBytes <
            (entry.sizeBytes - target.length()).coerceAtLeast(0L) + STORAGE_RESERVE_BYTES
        ) return Result.failure(workDataOf(KEY_ERROR to "المساحة المتاحة في التخزين المؤقت غير كافية."))

        return try {
            val existing = if (target.isFile) target.length() else 0L
            val connection = (URL(entry.url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 20_000
                readTimeout = 45_000
                instanceFollowRedirects = false
                setRequestProperty("Accept", "application/zip, application/octet-stream")
                if (existing > 0) setRequestProperty("Range", "bytes=$existing-")
            }
            try {
                connection.connect()
                val status = connection.responseCode
                if (shouldRetryQuranDownloadHttpStatus(status)) return Result.retry()
                if (status !in 200..299) {
                    target.delete()
                    return Result.failure(workDataOf(KEY_ERROR to "خادم حزمة النص أعاد HTTP $status."))
                }
                val append = status == HttpURLConnection.HTTP_PARTIAL
                if (append) {
                    check(existing > 0) { "Unexpected partial response without a local partial file." }
                    val range = connection.getHeaderField("Content-Range")
                        ?: error("Resumed response omitted Content-Range.")
                    val match = CONTENT_RANGE.matchEntire(range)
                        ?: error("Malformed Content-Range.")
                    check(match.groupValues[1].toLong() == existing) { "Resumed range starts at the wrong byte." }
                    check(match.groupValues[3].toLong() == entry.sizeBytes) { "Resumed total differs from the signed catalog." }
                    check(match.groupValues[2].toLong() >= existing && match.groupValues[2].toLong() < entry.sizeBytes) {
                        "Resumed range end is invalid."
                    }
                } else {
                    check(status == HttpURLConnection.HTTP_OK) { "Unexpected HTTP status for package download." }
                }

                val baseBytes = if (append) existing else 0L
                val declared = connection.contentLengthLong
                if (declared > MAX_DOWNLOAD_BYTES || (declared >= 0 && baseBytes + declared > entry.sizeBytes)) {
                    target.delete()
                    return Result.failure(workDataOf(KEY_ERROR to "حجم الملف الذي أعاده الخادم لا يطابق الحجم المعلن."))
                }
                if (declared >= 0) check(baseBytes + declared == entry.sizeBytes) {
                    "Server content length differs from signed package size."
                }
                var received = 0L
                connection.inputStream.use { input ->
                    FileOutputStream(target, append).use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            if (isStopped) return Result.retry()
                            val count = input.read(buffer)
                            if (count < 0) break
                            received += count
                            val total = baseBytes + received
                            if (total > entry.sizeBytes || total > MAX_DOWNLOAD_BYTES) {
                                target.delete()
                                return Result.failure(workDataOf(KEY_ERROR to "الملف الذي تم تنزيله تجاوز الحجم المعتمد في الكتالوج."))
                            }
                            output.write(buffer, 0, count)
                            setProgress(workDataOf(
                                KEY_PROGRESS to ((total * 100 / entry.sizeBytes).toInt()).coerceIn(0, 99),
                                KEY_PROGRESS_BYTES to total,
                                KEY_PROGRESS_TOTAL to entry.sizeBytes
                            ))
                        }
                    }
                }
                if (declared >= 0 && received != declared) return Result.retry()
            } finally {
                connection.disconnect()
            }

            val downloadedBytes = target.length()
            if (downloadedBytes < entry.sizeBytes) return Result.retry()
            if (downloadedBytes != entry.sizeBytes) {
                target.delete()
                return Result.failure(workDataOf(KEY_ERROR to "حجم حزمة النص القرآني بعد التنزيل غير مطابق."))
            }
            if (!sha256(target).equals(entry.sha256, ignoreCase = true)) {
                target.delete()
                return Result.failure(workDataOf(KEY_ERROR to "بصمة SHA-256 لحزمة النص القرآني غير مطابقة؛ أُزيل الملف غير السليم."))
            }
            target.inputStream().use { input ->
                QuranOfflinePackageRepository(applicationContext).install(
                    input,
                    expectedPackageId = packageId,
                    expectedSourceName = entry.sourceName,
                    expectedSourceUrl = entry.sourceUrl,
                    expectedSourceVersion = entry.version,
                    expectedLicenseName = entry.licenseName,
                    expectedLicenseUrl = entry.licenseUrl,
                    expectedRiwaya = entry.riwaya
                )
            }
            setProgress(workDataOf(
                KEY_PROGRESS to 100,
                KEY_PROGRESS_BYTES to entry.sizeBytes,
                KEY_PROGRESS_TOTAL to entry.sizeBytes
            ))
            target.delete()
            Result.success()
        } catch (_: java.io.IOException) {
            Result.retry()
        } catch (error: Exception) {
            target.delete()
            Result.failure(workDataOf(KEY_ERROR to (error.message ?: "تعذر تثبيت حزمة النص القرآني.")))
        }
    }

    private fun fetchCatalog(catalogUrl: String): Pair<String, String> {
        fun get(url: String, limit: Int): ByteArray {
            check(isTrustedHttpsUrl(url)) { "Catalog URL must use HTTPS." }
            val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 20_000
                instanceFollowRedirects = false
            }
            try {
                connection.connect()
                check(connection.responseCode in 200..299) { "Catalog HTTP error." }
                check(connection.contentLengthLong <= limit) { "Catalog response too large." }
                val out = java.io.ByteArrayOutputStream()
                connection.inputStream.use { input ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var total = 0
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        check(total <= limit) { "Catalog response too large." }
                        out.write(buffer, 0, count)
                    }
                }
                return out.toByteArray()
            } finally {
                connection.disconnect()
            }
        }
        return get(catalogUrl, MAX_CATALOG_BYTES).toString(Charsets.UTF_8) to
            get("$catalogUrl.sig", MAX_SIGNATURE_BYTES).toString(Charsets.UTF_8).trim()
    }

    private fun verifyCatalogAndFindEntry(
        text: String,
        signatureBase64: String,
        packageId: String,
        expectedSize: Long
    ): Entry {
        val item = QuranSignedCatalogClient(QuranCatalogTrust)
            .parse(text.toByteArray(Charsets.UTF_8), signatureBase64)
            .firstOrNull { it.packageId == packageId }
            ?: error("Package is not present in the signed catalog.")

        check(item.category == QuranDownloadCatalogContract.CATEGORY_QURAN_TEXT) {
            "Only the primary Quran text package is enabled in this installer."
        }
        check(
            item.sourceName == QuranDownloadCatalogContract.TANZIL_SOURCE_NAME &&
                item.sourceUrl == QuranDownloadCatalogContract.TANZIL_SOURCE_URL &&
                item.licenseName == QuranDownloadCatalogContract.TANZIL_LICENSE_NAME &&
                item.licenseUrl == QuranDownloadCatalogContract.TANZIL_LICENSE_URL &&
                item.riwaya == "HAFS_AN_ASIM"
        ) { "Standalone Quran text catalog metadata is not an approved source/license/riwaya." }
        check(isTrustedHttpsUrl(item.url)) { "Package URL must use HTTPS." }
        check(item.sizeBytes == expectedSize && item.sizeBytes in 1..MAX_DOWNLOAD_BYTES) {
            "Signed package size does not match the requested catalog entry."
        }
        return Entry(
            url = item.url,
            sha256 = item.sha256,
            sizeBytes = item.sizeBytes,
            sourceName = item.sourceName,
            sourceUrl = item.sourceUrl,
            version = item.version,
            licenseName = item.licenseName,
            licenseUrl = item.licenseUrl,
            riwaya = item.riwaya
        )
    }

    private fun sha256(file: File): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun isTrustedHttpsUrl(value: String): Boolean = runCatching {
        val parsed = URL(value)
        parsed.protocol == "https" && !parsed.host.isNullOrBlank() &&
            parsed.userInfo == null && parsed.port in listOf(-1, 443) &&
            parsed.query == null && parsed.ref == null
    }.getOrDefault(false)

    private data class Entry(
        val url: String,
        val sha256: String,
        val sizeBytes: Long,
        val sourceName: String,
        val sourceUrl: String,
        val version: String,
        val licenseName: String,
        val licenseUrl: String,
        val riwaya: String
    )

    companion object {
        const val KEY_CATALOG_URL = "catalog_url"
        const val KEY_PACKAGE_ID = "package_id"
        const val KEY_EXPECTED_SIZE = "expected_size"
        const val KEY_PROGRESS = "download_progress"
        const val KEY_PROGRESS_BYTES = "download_progress_bytes"
        const val KEY_PROGRESS_TOTAL = "download_progress_total"
        const val KEY_ERROR = "download_error"
        private const val CATALOG_SCHEMA_VERSION = 1
        private const val MAX_CATALOG_BYTES = 512 * 1024
        private const val MAX_SIGNATURE_BYTES = 4096
        private const val MAX_DOWNLOAD_BYTES = 20L * 1024L * 1024L
        private const val STORAGE_RESERVE_BYTES = 10L * 1024L * 1024L
        private val SHA256_PATTERN = Regex("^[a-fA-F0-9]{64}$")
        private val CONTENT_RANGE = Regex("^bytes (\\d+)-(\\d+)/(\\d+)$")
    }
}
