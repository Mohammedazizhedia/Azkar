package ai.bfb.azkar.data.quran

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/** Downloads and verifies one pinned Quranpedia tafsir archive, then installs it per-surah. */
class QuranpediaTafsirPackageDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val packageId = inputData.getString(KEY_PACKAGE_ID) ?: return failure("لم يتم تحديد التفسير.")
        val spec = PACKAGES[packageId] ?: return failure("حزمة التفسير غير معتمدة.")
        val target = File(applicationContext.cacheDir, "$packageId.zip.part")
        target.delete()

        return try {
            val connection = (URL(spec.url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 20_000
                readTimeout = 90_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/zip, application/octet-stream")
                setRequestProperty("User-Agent", "Azkar-Android")
            }
            try {
                connection.connect()
                check(connection.url.protocol == "https" && connection.url.host in TRUSTED_DOWNLOAD_HOSTS) {
                    "تم تحويل تنزيل التفسير إلى مصدر غير موثوق."
                }
                val status = connection.responseCode
                if (status == 429 || status in 500..599) return Result.retry()
                if (status != HttpURLConnection.HTTP_OK) {
                    return failure("تعذر تنزيل التفسير (HTTP $status).")
                }
                var received = 0L
                connection.inputStream.use { input ->
                    FileOutputStream(target).use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            if (isStopped) {
                                target.delete()
                                return Result.retry()
                            }
                            val count = input.read(buffer)
                            if (count < 0) break
                            received += count
                            if (received > spec.sizeBytes || received > MAX_DOWNLOAD_BYTES) {
                                target.delete()
                                return failure("حجم حزمة التفسير تجاوز الحد المسموح.")
                            }
                            output.write(buffer, 0, count)
                            setProgress(workDataOf(
                                KEY_PROGRESS to ((received * 100L / spec.sizeBytes).toInt()).coerceIn(0, 99)
                            ))
                        }
                    }
                }
            } finally {
                connection.disconnect()
            }

            if (target.length() != spec.sizeBytes) {
                target.delete()
                return Result.retry()
            }
            if (!sha256(target).equals(spec.sha256, ignoreCase = true)) {
                target.delete()
                return failure("فشل التحقق من بصمة حزمة التفسير.")
            }

            val store = TafsirOfflinePackageStore(applicationContext)
            val manifest = store.installQuranpediaArchive(target, packageId)
            val installedAyahs = store.coverageCount(packageId)
            require(manifest.packageId == packageId) {
                "معرّف حزمة التفسير لا يطابق الحزمة المطلوبة."
            }
            require(installedAyahs == spec.expectedAyahs) {
                "عدد الآيات المثبتة لا يطابق تغطية النسخة الموثقة."
            }
            require(manifest.version == PACKAGE_VERSION) {
                "إصدار حزمة التفسير لا يطابق الإصدار الموثق."
            }
            target.delete()
            setProgress(workDataOf(KEY_PROGRESS to 100))
            Result.success(workDataOf(
                KEY_PACKAGE_ID to packageId,
                KEY_INSTALLED_AYAHS to installedAyahs,
                KEY_TOTAL_AYAHS to TOTAL_AYAHS,
                KEY_INSTALLED_VERSION to manifest.version
            ))
        } catch (error: IOException) {
            target.delete()
            Result.retry()
        } catch (error: Exception) {
            target.delete()
            failure(error.message ?: "تعذر تثبيت التفسير دون اتصال.")
        }
    }

    private fun failure(message: String): Result =
        Result.failure(workDataOf(KEY_ERROR to message))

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

    private data class PackageSpec(
        val url: String,
        val sizeBytes: Long,
        val sha256: String,
        val expectedAyahs: Int
    )

    companion object {
        const val KEY_PACKAGE_ID = "tafsir_package_id"
        const val KEY_PROGRESS = "download_progress"
        const val KEY_ERROR = "error"
        const val KEY_INSTALLED_AYAHS = "installed_ayah_count"
        const val KEY_TOTAL_AYAHS = "total_ayah_count"
        const val KEY_INSTALLED_VERSION = "installed_version"
        const val TOTAL_AYAHS = 6236
        const val PACKAGE_VERSION = "2026-08-10+verified-2026-12-19"

        private const val MAX_DOWNLOAD_BYTES = 24L * 1024L * 1024L
        private val TRUSTED_DOWNLOAD_HOSTS = setOf("raw.githubusercontent.com", "githubusercontent.com")
        private val PACKAGES = mapOf(
            TafsirOfflinePackageStore.QURANPEDIA_BAGHAWI_PACKAGE_ID to PackageSpec(
                "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/quranpedia-tafsir-al-baghawi.zip",
                4_432_847L,
                "eb5e5bffaac3c965000ab6f4881fed8d11cd7b56590855568fad4de303446b92",
                6236
            ),
            TafsirOfflinePackageStore.QURANPEDIA_SAADI_PACKAGE_ID to PackageSpec(
                "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/quranpedia-tafsir-al-saadi.zip",
                3_681_050L,
                "92014288d3e897cba3c29e34f1790836c7e653025f5d6cb9d20f976d2b64bfd6",
                6236
            ),
            TafsirOfflinePackageStore.QURANPEDIA_TABARI_PACKAGE_ID to PackageSpec(
                "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/quranpedia-tafsir-at-tabari.zip",
                9_724_529L,
                "c3b5360df6c7eaa5114bd62d0ecb731c2929e55f4738dc0ddd48881691ab1a66",
                6236
            ),
            TafsirOfflinePackageStore.QURANPEDIA_IBN_KATHIR_PACKAGE_ID to PackageSpec(
                "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/quranpedia-tafsir-ibn-kathir-dar-al-kutub.zip",
                11_238_723L,
                "6ebcbf02729ec184586e3994d6dfbb6f038121e1c763075a1ce8f86d2f2bd69b",
                6236
            )
        )
    }
}
