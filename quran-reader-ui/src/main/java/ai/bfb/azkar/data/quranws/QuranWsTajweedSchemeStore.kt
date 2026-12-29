package ai.bfb.azkar.data.quranws

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Downloads and stores the official Quran.ws Dar al-Ma'arifa QTD1 colour scheme.
 * The immutable CDN manifest supplies the exact size and SHA-256 for the selected scheme.
 */
class QuranWsTajweedSchemeStore(context: Context) {
    private val directory = File(context.applicationContext.filesDir, "quran-ws/tajweed-v0.3.0")
    private val installedFile = File(directory, SCHEME_FILE)

    fun isInstalled(): Boolean = runCatching { readSchemeBytes() != null }.getOrDefault(false)

    fun readSchemeBytes(): ByteArray? {
        if (!installedFile.isFile || installedFile.length() !in 1L..MAX_SCHEME_BYTES.toLong()) return null
        val bytes = installedFile.readBytes()
        validateScheme(bytes)
        return bytes
    }

    fun install(): File {
        val manifestBytes = download(MANIFEST_URL, MAX_MANIFEST_BYTES)
        val manifest = JSONObject(manifestBytes.toString(Charsets.UTF_8))
        require(manifest.optString("version") == SCHEME_VERSION) {
            "إصدار بيانات ألوان التجويد غير مطابق للإصدار المثبت."
        }
        val files = manifest.optJSONArray("files")
            ?: error("قائمة ملفات ألوان التجويد غير موجودة في بيان المصدر.")
        val entry = (0 until files.length())
            .map { files.getJSONObject(it) }
            .firstOrNull { it.optString("name") == SCHEME_FILE && it.optString("scheme") == SCHEME_ID }
            ?: error("لم يعثر بيان المصدر على مخطط دار المعرفة.")
        val expectedSize = entry.getLong("bytes")
        val expectedSha256 = entry.getString("sha256")
        require(expectedSize in 1L..MAX_SCHEME_BYTES.toLong() && expectedSha256.matches(SHA256_PATTERN)) {
            "بيانات التحقق من مخطط التجويد غير صالحة."
        }

        val bytes = download(SCHEME_URL, MAX_SCHEME_BYTES)
        require(bytes.size.toLong() == expectedSize) { "حجم ملف التجويد لا يطابق بيان المصدر." }
        require(sha256(bytes).equals(expectedSha256, ignoreCase = true)) {
            "فشل التحقق من بصمة ملف ألوان التجويد."
        }
        validateScheme(bytes)

        check(directory.exists() || directory.mkdirs()) { "تعذر إنشاء مجلد ألوان التجويد." }
        val temporary = File(directory, "$SCHEME_FILE.part")
        FileOutputStream(temporary).use { output ->
            output.write(bytes)
            output.fd.sync()
        }
        // Preserve the last verified scheme until the replacement has been moved
        // into place. A failed rename must never leave the reader without its old file.
        val backup = File(directory, "$SCHEME_FILE.bak")
        if (backup.exists()) check(backup.delete()) { "تعذر تنظيف نسخة التجويد الاحتياطية." }
        if (installedFile.exists() && !installedFile.renameTo(backup)) {
            temporary.delete()
            error("تعذر حفظ نسخة ألوان التجويد السابقة.")
        }
        if (!temporary.renameTo(installedFile)) {
            if (backup.exists()) backup.renameTo(installedFile)
            temporary.delete()
            error("تعذر تثبيت ملف ألوان التجويد؛ تمت استعادة النسخة السابقة إن وجدت.")
        }
        if (backup.exists() && !backup.delete()) {
            // The new verified file is active. Keep the backup for recovery rather than
            // turning a harmless cleanup failure into an installation failure.
        }
        return installedFile
    }

    fun remove() {
        installedFile.delete()
        File(directory, "$SCHEME_FILE.bak").delete()
        installedFile.parentFile?.let { parent ->
            if (parent.isDirectory && parent.list()?.isEmpty() == true) parent.delete()
        }
    }

    private fun validateScheme(bytes: ByteArray) {
        require(bytes.size in 1..MAX_SCHEME_BYTES) { "حجم ملف ألوان التجويد غير صالح." }
        val scheme = QuranWsTajweedScheme.parse(bytes)
        require(scheme.schemeId == SCHEME_ID && scheme.riwayah == "hafs-an-asim") {
            "ملف التجويد لا يطابق مخطط دار المعرفة ورواية حفص."
        }
        require(scheme.classCount > 0 && scheme.legendCount > 0) {
            "مخطط التجويد لا يحتوي ألوانًا أو قواعد صالحة."
        }
    }

    private fun download(url: String, maximumBytes: Int): ByteArray {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = CONNECT_TIMEOUT_MS
        connection.readTimeout = READ_TIMEOUT_MS
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("Accept", "application/json, application/octet-stream")
        connection.setRequestProperty("User-Agent", "Azkar-Android")
        try {
            val status = connection.responseCode
            require(status in 200..299) { "تعذر تنزيل بيانات التجويد (HTTP $status)." }
            val declaredLength = connection.contentLengthLong
            require(declaredLength <= maximumBytes.toLong()) { "ملف التجويد أكبر من الحد المسموح." }
            return connection.inputStream.use { input ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var total = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    require(total <= maximumBytes) { "تجاوز تنزيل التجويد الحجم المسموح." }
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    companion object {
        const val SCHEME_VERSION = "v0.3.0"
        const val SCHEME_ID = "dar-al-maarifa"
        const val SCHEME_FILE = "dar-al-maarifa.qtd"
        const val MANIFEST_URL = "https://cdn.quran.ws/tajweed/v0.3.0/manifest.json"
        const val SCHEME_URL = "https://cdn.quran.ws/tajweed/v0.3.0/dar-al-maarifa.qtd"
        private const val CONNECT_TIMEOUT_MS = 20_000
        private const val READ_TIMEOUT_MS = 45_000
        private const val MAX_MANIFEST_BYTES = 512 * 1024
        private const val MAX_SCHEME_BYTES = 16 * 1024 * 1024
        private val SHA256_PATTERN = Regex("^[a-fA-F0-9]{64}$")
    }
}
