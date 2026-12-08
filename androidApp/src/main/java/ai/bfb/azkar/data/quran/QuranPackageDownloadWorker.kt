package ai.bfb.azkar.data.quran

import ai.bfb.azkar.BuildConfig

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import org.json.JSONObject

/**
 * Downloads only an entry in a separately signed catalog.
 * The worker revalidates the catalog and bytes before atomic package installation.
 */
class QuranPackageDownloadWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val catalogUrl = inputData.getString(KEY_CATALOG_URL) ?: return Result.failure()
        val packageId = inputData.getString(KEY_PACKAGE_ID) ?: return Result.failure()
        val catalogData = runCatching { fetchCatalog(catalogUrl) }.getOrElse { return Result.retry() }
        val entry = runCatching { verifyCatalogAndFindEntry(catalogData.first, catalogData.second, packageId) }
            .getOrElse { return Result.failure() }

        val target = File(applicationContext.cacheDir, "quran-download-$packageId.part")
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
                if (status !in 200..299) {
                    return if (status >= 500 || status == 429) Result.retry() else Result.failure()
                }
                val append = existing > 0 && status == HttpURLConnection.HTTP_PARTIAL
                if (append) {
                    val range = connection.getHeaderField("Content-Range") ?: return Result.failure()
                    check(range.startsWith("bytes $existing-")) { "Invalid resumed download range" }
                    val rangeTotal = range.substringAfter('/').toLongOrNull()
                    check(rangeTotal == entry.sizeBytes) { "Resumed download total does not match the signed catalog" }
                }
                val baseBytes = if (append) existing else 0L
                val declared = connection.contentLengthLong
                if (declared > MAX_DOWNLOAD_BYTES || (declared >= 0 && baseBytes + declared > MAX_DOWNLOAD_BYTES)) {
                    return Result.failure()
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
                            if (total > MAX_DOWNLOAD_BYTES) return Result.failure()
                            output.write(buffer, 0, count)
                            val expected = if (declared > 0) baseBytes + declared else -1L
                            setProgress(workDataOf(KEY_PROGRESS to
                                if (expected > 0) ((total * 100 / expected).toInt()).coerceIn(0, 99) else -1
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
                return Result.failure()
            }
            if (!sha256(target).equals(entry.sha256, ignoreCase = true)) {
                target.delete()
                return Result.failure()
            }
            QuranOfflinePackageRepository(applicationContext).install(target.inputStream())
            setProgress(workDataOf(KEY_PROGRESS to 100))
            target.delete()
            Result.success()
        } catch (_: java.io.IOException) {
            Result.retry()
        } catch (_: Exception) {
            Result.failure()
        } finally {
            if (isStopped) target.delete()
        }
    }

    private fun fetchCatalog(catalogUrl: String): Pair<String, String> {
        check(catalogUrl.startsWith("https://")) { "Catalog URL must use HTTPS" }
        val parsed = URL(catalogUrl)
        check(parsed.userInfo == null && parsed.port in listOf(-1, 443)) { "Catalog URL authority is invalid" }
        fun get(url: String, limit: Int): ByteArray {
            val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 20_000
                instanceFollowRedirects = false
            }
            try {
                connection.connect()
                check(connection.responseCode in 200..299) { "Catalog HTTP error" }
                check(connection.contentLengthLong <= limit) { "Catalog response too large" }
                val out = java.io.ByteArrayOutputStream()
                connection.inputStream.use { input ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var total = 0
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        check(total <= limit) { "Catalog response too large" }
                        out.write(buffer, 0, count)
                    }
                }
                return out.toByteArray()
            } finally {
                connection.disconnect()
            }
        }
        return get(catalogUrl, 512 * 1024).toString(Charsets.UTF_8) to
            get("$catalogUrl.sig", 4096).toString(Charsets.UTF_8).trim()
    }

    private fun verifyCatalogAndFindEntry(text: String, signatureBase64: String, packageId: String): Entry {
        val keyBytes = Base64.getDecoder().decode(BuildConfig.QURAN_CATALOG_PUBLIC_KEY_X509)
        val publicKey = KeyFactory.getInstance("Ed25519")
            .generatePublic(X509EncodedKeySpec(keyBytes))
        val verifier = Signature.getInstance("Ed25519")
        verifier.initVerify(publicKey)
        verifier.update(text.toByteArray(Charsets.UTF_8))
        check(verifier.verify(Base64.getDecoder().decode(signatureBase64))) { "Catalog signature is invalid" }

        val root = JSONObject(text)
        check(root.getInt("schemaVersion") == 1) { "Unsupported catalog schema" }
        val packages = root.getJSONArray("packages")
        for (i in 0 until packages.length()) {
            val item = packages.getJSONObject(i)
            if (item.optString("packageId") != packageId) continue
            val category = item.getString("category")
            check(category == "quran_text") {
                "This installer accepts only the primary Quran text package; optional package types require separate stores"
            }
            check(item.getString("sourceName").isNotBlank()) { "Package source is required" }
            check(item.getString("licenseName").isNotBlank()) { "Package license is required" }
            val url = item.getString("url")
            check(url.startsWith("https://")) { "Package URL must use HTTPS" }
            val parsed = URL(url)
            check(parsed.userInfo == null && parsed.port in listOf(-1, 443)) { "Package URL authority is invalid" }
            val hash = item.getString("sha256")
            check(hash.matches(Regex("^[a-fA-F0-9]{64}$"))) { "Invalid package SHA-256" }
            val sizeBytes = item.getLong("sizeBytes")
            check(sizeBytes in 1..MAX_DOWNLOAD_BYTES) { "Invalid package size in signed catalog" }
            return Entry(url, hash, sizeBytes)
        }
        error("Package is not present in the signed catalog")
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

    private data class Entry(val url: String, val sha256: String, val sizeBytes: Long)

    companion object {
        const val KEY_CATALOG_URL = "catalog_url"
        const val KEY_PACKAGE_ID = "package_id"
        const val KEY_PROGRESS = "download_progress"
        private const val MAX_DOWNLOAD_BYTES = 20L * 1024L * 1024L
    }
}
