package ai.bfb.azkar.data.quran

import java.net.HttpURLConnection
import java.net.URL

/**
 * Loads and validates the publisher-signed download catalog.
 * The application host owns preferences and scheduling; this client owns
 * the reusable HTTPS, signature and schema boundary.
 */
class QuranSignedCatalogClient(
    private val trustProvider: QuranCatalogTrustProvider,
    private val connectionFactory: (URL) -> HttpURLConnection = {
        it.openConnection() as HttpURLConnection
    }
) {
    fun load(catalogUrl: String): List<QuranDownloadCatalogItem> {
        require(isTrustedHttpsUrl(catalogUrl)) {
            "رابط الكتالوج غير صالح أو لا يستخدم HTTPS."
        }
        val catalogBytes = fetch(catalogUrl, MAX_CATALOG_BYTES)
        val signatureBytes = fetch("$catalogUrl.sig", MAX_SIGNATURE_BYTES)
        return parse(catalogBytes, signatureBytes.toString(Charsets.UTF_8).trim())
    }

    /** Public for deterministic tests and hosts that already own the downloaded bytes. */
    fun parse(catalogBytes: ByteArray, signatureBase64: String): List<QuranDownloadCatalogItem> {
        check(QuranCatalogSignatureVerifier.verify(
            catalogBytes,
            signatureBase64,
            trustProvider.publicKeyX509Base64()
        )) { "توقيع كتالوج التنزيلات غير صحيح." }
        return QuranDownloadCatalogParser.parse(catalogBytes)
    }

    private fun fetch(url: String, maxBytes: Int): ByteArray {
        require(isTrustedHttpsUrl(url))
        val connection = connectionFactory(URL(url)).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            instanceFollowRedirects = false
            setRequestProperty("Accept", "application/json, text/plain")
        }
        try {
            connection.connect()
            check(connection.responseCode in 200..299) {
                "تعذر جلب بيانات الكتالوج (HTTP ${connection.responseCode})."
            }
            check(connection.contentLengthLong <= maxBytes) {
                "استجابة الكتالوج أكبر من الحد المسموح."
            }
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
        const val MAX_CATALOG_BYTES = 512 * 1024
        const val MAX_SIGNATURE_BYTES = 4096
        const val CONNECT_TIMEOUT_MS = 15_000
        const val READ_TIMEOUT_MS = 20_000
    }
}
