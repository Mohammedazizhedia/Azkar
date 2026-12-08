package ai.bfb.azkar.data.quran

import android.content.Context
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import org.json.JSONObject

data class QuranDownloadCatalogItem(
    val packageId: String,
    val title: String,
    val category: String,
    val version: String,
    val sizeBytes: Long,
    val sourceName: String,
    val licenseName: String,
    val url: String,
    val sha256: String
)

/**
 * Fetches a signed catalog and schedules downloads. Catalog bytes are verified
 * before their metadata is shown; the worker verifies them again before install.
 */
class QuranDownloadCenterRepository(private val context: Context) {

    fun loadCatalog(catalogUrl: String): List<QuranDownloadCatalogItem> {
        require(catalogUrl.startsWith("https://")) { "Catalog URL must use HTTPS" }
        val parsed = URL(catalogUrl)
        require(parsed.userInfo == null && parsed.port in listOf(-1, 443)) { "Catalog URL authority is invalid" }
        val catalogBytes = fetch(catalogUrl, MAX_CATALOG_BYTES)
        val signatureBytes = fetch("$catalogUrl.sig", 4096)
        val catalogText = catalogBytes.toString(Charsets.UTF_8)
        verifySignature(catalogBytes, signatureBytes.toString(Charsets.UTF_8).trim())
        val root = JSONObject(catalogText)
        require(root.getInt("schemaVersion") == 1) { "Unsupported catalog schema" }
        val packages = root.getJSONArray("packages")
        return (0 until packages.length()).map { index ->
            val item = packages.getJSONObject(index)
            val url = item.getString("url")
            require(url.startsWith("https://")) { "Package URL must use HTTPS" }
            val packageUrl = URL(url)
            require(packageUrl.userInfo == null && packageUrl.port in listOf(-1, 443)) { "Package URL authority is invalid" }
            val hash = item.getString("sha256")
            require(hash.matches(Regex("^[a-fA-F0-9]{64}$"))) { "Invalid package SHA-256" }
            QuranDownloadCatalogItem(
                packageId = item.getString("packageId"),
                title = item.getString("title"),
                category = item.getString("category"),
                version = item.getString("version"),
                sizeBytes = item.getLong("sizeBytes"),
                sourceName = item.getString("sourceName"),
                licenseName = item.getString("licenseName"),
                url = url,
                sha256 = hash
            ).also {
                require(it.packageId.isNotBlank() && it.title.isNotBlank() && it.sizeBytes in 1..MAX_PACKAGE_BYTES)
                require(it.sourceName.isNotBlank() && it.licenseName.isNotBlank())
            }
        }
    }

    fun enqueueDownload(catalogJson: String, catalogSignature: String, packageId: String) {
        require(catalogJson.toByteArray(Charsets.UTF_8).size <= MAX_CATALOG_BYTES)
        require(packageId.isNotBlank())
        val request = OneTimeWorkRequestBuilder<QuranPackageDownloadWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setInputData(
                Data.Builder()
                    .putString(QuranPackageDownloadWorker.KEY_CATALOG, catalogJson)
                    .putString(QuranPackageDownloadWorker.KEY_SIGNATURE, catalogSignature)
                    .putString(QuranPackageDownloadWorker.KEY_PACKAGE_ID, packageId)
                    .build()
            )
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "quran-package-$packageId",
            ExistingWorkPolicy.KEEP,
            request
        )
    }

    private fun fetch(url: String, maxBytes: Int): ByteArray {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            instanceFollowRedirects = false
        }
        try {
            connection.connect()
            check(connection.responseCode in 200..299) { "Catalog server returned HTTP ${connection.responseCode}" }
            check(connection.contentLengthLong <= maxBytes) { "Catalog response is too large" }
            val output = java.io.ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var total = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    check(total <= maxBytes) { "Catalog response is too large" }
                    output.write(buffer, 0, count)
                }
            }
            return output.toByteArray()
        } finally {
            connection.disconnect()
        }
    }

    private fun verifySignature(catalog: ByteArray, signatureBase64: String) {
        val key = KeyFactory.getInstance("Ed25519").generatePublic(
            X509EncodedKeySpec(Base64.getDecoder().decode(BuildConfig.QURAN_CATALOG_PUBLIC_KEY_X509))
        )
        val verifier = Signature.getInstance("Ed25519")
        verifier.initVerify(key)
        verifier.update(catalog)
        check(verifier.verify(Base64.getDecoder().decode(signatureBase64))) { "Catalog signature is invalid" }
    }

    companion object {
        private const val MAX_CATALOG_BYTES = 512 * 1024
        private const val MAX_PACKAGE_BYTES = 20L * 1024L * 1024L
    }
}
