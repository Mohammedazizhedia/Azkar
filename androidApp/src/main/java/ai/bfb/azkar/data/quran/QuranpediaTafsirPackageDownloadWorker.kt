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
                // Content-Length may be absent or describe a transport representation.
                // The streamed byte count and pinned SHA-256 below are authoritative.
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
            check(manifest.packageId == packageId && installedAyahs == spec.expectedAyahs)
            check(manifest.version == PACKAGE_VERSION)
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
        const val PACKAGE_VERSION = "2026-08-10+verified-2026-12-18"

        private const val MAX_DOWNLOAD_BYTES = 24L * 1024L * 1024L
        private val TRUSTED_DOWNLOAD_HOSTS = setOf("raw.githubusercontent.com", "githubusercontent.com")
        private val PACKAGES = mapOf(
            TafsirOfflinePackageStore.QURANPEDIA_BAGHAWI_PACKAGE_ID to PackageSpec(
                "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/quranpedia-tafsir-al-baghawi.zip",
                4_432_833L,
                "1b2b460ceb85c27c523ef670c25fa30af46053da43499f8a765d820ff639a8bb",
                6236
            ),
            TafsirOfflinePackageStore.QURANPEDIA_SAADI_PACKAGE_ID to PackageSpec(
                "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/quranpedia-tafsir-al-saadi.zip",
                3_681_032L,
                "6b95ee4e5744b740a58308db4a530fe25c224a897b87a22b758dc5af3aea123d",
                6236
            ),
            TafsirOfflinePackageStore.QURANPEDIA_TABARI_PACKAGE_ID to PackageSpec(
                "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/quranpedia-tafsir-at-tabari.zip",
                9_724_514L,
                "89da4275b9d0d9fe4e4cb2551ce9cfddb706e5daf6b0785c2c2225ae08402840",
                6236
            ),
            TafsirOfflinePackageStore.QURANPEDIA_IBN_KATHIR_PACKAGE_ID to PackageSpec(
                "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/quranpedia-tafsir-ibn-kathir-dar-al-kutub.zip",
                11_235_673L,
                "365a4b3f3323727a7221fd7bd418cf4820e458ec5e08af96611f91b749678d1b",
                6228
            )
        )
    }
}
