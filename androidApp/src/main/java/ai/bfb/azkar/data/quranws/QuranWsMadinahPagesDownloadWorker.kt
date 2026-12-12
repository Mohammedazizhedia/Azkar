package ai.bfb.azkar.data.quranws

import ai.bfb.azkar.BuildConfig
import ai.bfb.azkar.data.quran.QuranCatalogSignatureVerifier
import ai.bfb.azkar.data.quran.QuranDownloadCatalogParser
import android.content.Context
import android.os.StatFs
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Dedicated downloader for the signed Quran.ws Madinah TAR.GZ archive.
 * It deliberately does not use QuranPackageDownloadWorker or the quran_text ZIP installer.
 */
class QuranWsMadinahPagesDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val catalogUrl = inputData.getString(KEY_CATALOG_URL) ?: return Result.failure()
        val packageId = inputData.getString(KEY_PACKAGE_ID) ?: return Result.failure()
        val expectedSize = inputData.getLong(KEY_EXPECTED_SIZE, -1L)
        if (packageId != QuranWsMadinahPackageContract.PACKAGE_ID ||
            expectedSize != QuranWsMadinahPackageContract.ARCHIVE_SIZE_BYTES ||
            !isCatalogUrl(catalogUrl)
        ) return Result.failure()

        val entry = try {
            loadSignedEntry(catalogUrl, packageId, expectedSize)
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            return if (shouldRetryQuranCatalogFailure(failure)) Result.retry() else Result.failure()
        }

        val target = File(applicationContext.cacheDir, "quran-ws-madinah-${entry.version}.tar.gz.part")
        if (target.exists() && target.length() > entry.sizeBytes) target.delete()
        val required = (entry.sizeBytes - target.length()).coerceAtLeast(0L) +
            MIN_INSTALL_RESERVE_BYTES
        if (StatFs(applicationContext.filesDir.absolutePath).availableBytes < required) {
            return Result.failure()
        }

        return try {
            download(entry.url, target, entry.sizeBytes)
            if (target.length() != entry.sizeBytes) return Result.retry()
            if (!sha256(target).equals(entry.sha256, ignoreCase = true)) {
                target.delete()
                return Result.failure()
            }

            val installRoot = File(
                applicationContext.filesDir,
                "quran-ws/madinah-pages-${entry.version}"
            )
            QuranWsMadinahPagesInstaller(installRoot).install(
                archiveFile = target,
                expectedSizeBytes = entry.sizeBytes,
                expectedSha256 = entry.sha256
            )
            setProgress(workDataOf(
                KEY_PROGRESS to 100,
                KEY_PROGRESS_BYTES to entry.sizeBytes,
                KEY_PROGRESS_TOTAL to entry.sizeBytes
            ))
            target.delete()
            Result.success()
        } catch (_: IOException) {
            Result.retry()
        } catch (_: Exception) {
            target.delete()
            Result.failure()
        }
    }

    private fun loadSignedEntry(
        catalogUrl: String,
        packageId: String,
        expectedSize: Long
    ): Entry {
        val catalogBytes = fetchSmall(catalogUrl, MAX_CATALOG_BYTES)
        val signature = fetchSmall("$catalogUrl.sig", MAX_SIGNATURE_BYTES)
            .toString(Charsets.UTF_8).trim()
        check(QuranCatalogSignatureVerifier.verify(
            catalogBytes,
            signature,
            BuildConfig.QURAN_CATALOG_PUBLIC_KEY_X509
        )) { "Quran download catalog signature is invalid." }

        val item = QuranDownloadCatalogParser.parse(catalogBytes)
            .singleOrNull { it.packageId == packageId }
            ?: error("Madinah page package is absent from the signed catalog.")
        QuranWsMadinahPackageContract.validate(item)
        check(item.sizeBytes == expectedSize) { "Signed catalog size differs from the queued request." }
        return Entry(item.url, item.sha256, item.sizeBytes, item.version)
    }

    private fun fetchSmall(url: String, maxBytes: Int): ByteArray {
        check(isCatalogUrl(url)) { "Catalog URL must use HTTPS without credentials, query or fragment." }
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            instanceFollowRedirects = false
        }
        try {
            connection.connect()
            val status = connection.responseCode
            if (status == 408 || status == 425 || status == 429 || status >= 500) {
                throw IOException("Temporary catalog HTTP failure: $status")
            }
            check(status in 200..299) { "Catalog HTTP request failed." }
            check(connection.contentLengthLong <= maxBytes) { "Catalog response exceeds its size limit." }
            val output = java.io.ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var total = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    check(total <= maxBytes) { "Catalog response exceeds its size limit." }
                    output.write(buffer, 0, count)
                }
            }
            return output.toByteArray()
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun download(url: String, target: File, expectedSize: Long) {
        var existing = if (target.isFile) target.length() else 0L
        if (existing > expectedSize) {
            target.delete()
            existing = 0L
        }
        val connection = openRedirectSafeConnection(url, existing)
        try {
            val status = connection.responseCode
            if (status >= 500 || status == 429) throw IOException("Temporary release download failure.")
            val append = status == HttpURLConnection.HTTP_PARTIAL
            if (append) {
                check(existing > 0L) { "Unexpected partial response without a local partial archive." }
                val range = connection.getHeaderField("Content-Range")
                    ?: error("Resumed response omitted Content-Range.")
                val match = CONTENT_RANGE.matchEntire(range)
                    ?: error("Malformed Content-Range.")
                check(match.groupValues[1].toLong() == existing) { "Resumed range starts at the wrong byte." }
                check(match.groupValues[3].toLong() == expectedSize) { "Resumed total differs from the pinned archive size." }
                check(match.groupValues[2].toLong() == expectedSize - 1L) {
                    "Release server returned an incomplete byte range."
                }
            } else {
                check(status == HttpURLConnection.HTTP_OK) { "Unexpected HTTP status for the page archive." }
            }

            val baseBytes = if (append) existing else 0L
            val declared = connection.contentLengthLong
            if (declared >= 0L) check(baseBytes + declared == expectedSize) {
                "Release content length differs from the pinned archive size."
            }
            var received = 0L
            connection.inputStream.use { input ->
                FileOutputStream(target, append).use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        if (isStopped) throw IOException("Page archive download was stopped.")
                        val count = input.read(buffer)
                        if (count < 0) break
                        received += count
                        val total = baseBytes + received
                        check(total <= expectedSize) { "Page archive exceeded its pinned size." }
                        output.write(buffer, 0, count)
                        setProgress(workDataOf(
                            KEY_PROGRESS to ((total * 100L / expectedSize).toInt()).coerceIn(0, 99),
                            KEY_PROGRESS_BYTES to total,
                            KEY_PROGRESS_TOTAL to expectedSize
                        ))
                    }
                }
            }
            if (declared >= 0L && received != declared) throw IOException("Release download was interrupted.")
            if (target.length() < expectedSize) throw IOException("Release archive is incomplete.")
            check(target.length() == expectedSize) { "Release archive exceeded its pinned size." }
        } finally {
            connection.disconnect()
        }
    }

    private fun openRedirectSafeConnection(url: String, offset: Long): HttpURLConnection {
        check(QuranWsMadinahPackageContract.isAllowedInitialAsset(url)) {
            "Only the pinned Quran.ws GitHub release asset may be downloaded."
        }
        var current = URL(url)
        val visited = mutableSetOf<String>()
        repeat(MAX_REDIRECTS + 1) { hop ->
            check(visited.add(current.toExternalForm())) { "Release asset redirect loop detected." }
            val connection = (current.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 20_000
                readTimeout = 60_000
                instanceFollowRedirects = false
                setRequestProperty("Accept", "application/gzip, application/octet-stream")
                if (offset > 0L) setRequestProperty("Range", "bytes=$offset-")
            }
            connection.connect()
            val status = connection.responseCode
            if (status in REDIRECT_CODES) {
                val location = connection.getHeaderField("Location")
                connection.disconnect()
                check(hop < MAX_REDIRECTS && !location.isNullOrBlank()) {
                    "Release asset redirect limit reached or Location is missing."
                }
                val redirected = URL(current, location)
                check(QuranWsMadinahPackageContract.isAllowedRedirectUrl(redirected.toExternalForm())) {
                    "Release asset redirected to a host outside the GitHub asset allowlist."
                }
                current = redirected
            } else {
                check(QuranWsMadinahPackageContract.isAllowedRedirectUrl(current.toExternalForm())) {
                    "Release asset connection host is not allowed."
                }
                return connection
            }
        }
        error("Release asset redirect limit reached.")
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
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

    private fun isCatalogUrl(value: String): Boolean = runCatching {
        val parsed = URL(value)
        parsed.protocol == "https" && parsed.host.isNotBlank() &&
            parsed.userInfo == null && parsed.port in listOf(-1, 443) &&
            parsed.query == null && parsed.ref == null
    }.getOrDefault(false)

    private data class Entry(
        val url: String,
        val sha256: String,
        val sizeBytes: Long,
        val version: String
    )

    companion object {
        const val KEY_CATALOG_URL = "catalog_url"
        const val KEY_PACKAGE_ID = "package_id"
        const val KEY_EXPECTED_SIZE = "expected_size"
        const val KEY_PROGRESS = "download_progress"
        const val KEY_PROGRESS_BYTES = "download_progress_bytes"
        const val KEY_PROGRESS_TOTAL = "download_progress_total"
        private const val MAX_CATALOG_BYTES = 512 * 1024
        private const val MAX_SIGNATURE_BYTES = 4096
        private const val MIN_INSTALL_RESERVE_BYTES = 560L * 1024L * 1024L
        private const val MAX_REDIRECTS = 5
        private val REDIRECT_CODES = setOf(301, 302, 303, 307, 308)
        private val CONTENT_RANGE = Regex("^bytes (\\d+)-(\\d+)/(\\d+)$")
    }
}
