package ai.bfb.azkar.data.quran

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import org.json.JSONObject

/**
 * Downloads only an entry contained in a separately signed catalog.
 * Work input is not trusted: the signature, catalog entry, HTTPS URL and bytes
 * are revalidated inside the worker before the existing atomic package installer runs.
 */
class QuranPackageDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val catalog = inputData.getString(KEY_CATALOG) ?: return Result.failure()
        val signature = inputData.getString(KEY_SIGNATURE) ?: return Result.failure()
        val publicKey = inputData.getString(KEY_PUBLIC_KEY) ?: return Result.failure()
        val packageId = inputData.getString(KEY_PACKAGE_ID) ?: return Result.failure()

        val verifiedEntry = runCatching {
            verifyCatalogAndFindEntry(catalog, signature, publicKey, packageId)
        }.getOrElse { return Result.failure() }

        val target = File(applicationContext.cacheDir, "quran-download-$packageId.part")
        return try {
            val connection = (URL(verifiedEntry.url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 20_000
                readTimeout = 45_000
                instanceFollowRedirects = false
                setRequestProperty("Accept", "application/zip, application/octet-stream")
            }
            try {
                connection.connect()
                if (connection.responseCode !in 200..299) {
                    return if (connection.responseCode >= 500 || connection.responseCode == 429) Result.retry() else Result.failure()
                }
                val declaredLength = connection.contentLengthLong
                if (declaredLength > MAX_DOWNLOAD_BYTES) return Result.failure()
                var received = 0L
                connection.inputStream.use { input ->
                    target.outputStream().use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            if (isStopped) return Result.retry()
                            val count = input.read(buffer)
                            if (count < 0) break
                            received += count
                            if (received > MAX_DOWNLOAD_BYTES) return Result.failure()
                            output.write(buffer, 0, count)
                            setProgress(androidx.work.workDataOf(KEY_PROGRESS to
                                if (declaredLength > 0) ((received * 100 / declaredLength).toInt()).coerceIn(0, 99) else -1
                            ))
                        }
                    }
                }
                if (declaredLength >= 0 && received != declaredLength) return Result.retry()
            } finally {
                connection.disconnect()
            }

            val actualHash = sha256(target)
            if (!actualHash.equals(verifiedEntry.sha256, ignoreCase = true)) {
                target.delete()
                return Result.failure()
            }
            QuranOfflinePackageRepository(applicationContext).install(target.inputStream())
            setProgress(androidx.work.workDataOf(KEY_PROGRESS to 100))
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

    private fun verifyCatalogAndFindEntry(
        catalogText: String,
        signatureBase64: String,
        publicKeyBase64: String,
        packageId: String
    ): VerifiedEntry {
        val catalogBytes = catalogText.toByteArray(Charsets.UTF_8)
        val keyBytes = Base64.getDecoder().decode(publicKeyBase64)
        val publicKey = KeyFactory.getInstance("Ed25519").generatePublic(X509EncodedKeySpec(keyBytes))
        val verifier = Signature.getInstance("Ed25519")
        verifier.initVerify(publicKey)
        verifier.update(catalogBytes)
        check(verifier.verify(Base64.getDecoder().decode(signatureBase64))) { "Catalog signature is invalid" }

        val root = JSONObject(catalogText)
        check(root.getInt("schemaVersion") == 1) { "Unsupported catalog schema" }
        val packages = root.getJSONArray("packages")
        for (index in 0 until packages.length()) {
            val item = packages.getJSONObject(index)
            if (item.optString("packageId") != packageId) continue
            val url = item.getString("url")
            check(url.startsWith("https://")) { "Package URL must use HTTPS" }
            val uri = URL(url)
            check(uri.userInfo == null && uri.port in listOf(-1, 443)) { "Package URL authority is not allowed" }
            val hash = item.getString("sha256")
            check(hash.matches(Regex("^[a-fA-F0-9]{64}$"))) { "Invalid package SHA-256" }
            return VerifiedEntry(url, hash)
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

    private data class VerifiedEntry(val url: String, val sha256: String)

    companion object {
        const val KEY_CATALOG = "catalog_json"
        const val KEY_SIGNATURE = "catalog_signature"
        const val KEY_PUBLIC_KEY = "catalog_public_key_x509"
        const val KEY_PACKAGE_ID = "package_id"
        const val KEY_PROGRESS = "download_progress"
        private const val MAX_DOWNLOAD_BYTES = 20L * 1024L * 1024L
    }
}
