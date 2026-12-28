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
        return try {
            PinnedHttpFileDownload.download(
                url = spec.url,
                target = target,
                expectedBytes = spec.sizeBytes,
                maxBytes = MAX_DOWNLOAD_BYTES,
                connectTimeoutMs = 20_000,
                readTimeoutMs = 90_000,
                trustedHosts = TRUSTED_DOWNLOAD_HOSTS,
                isStopped = { isStopped },
                onProgress = { received ->
                    setProgress(workDataOf(
                        KEY_PROGRESS to ((received * 100L / spec.sizeBytes).toInt()).coerceIn(0, 99)
                    ))
                }
            )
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
            target.delete()
            setProgress(workDataOf(KEY_PROGRESS to 100))
            Result.success(workDataOf(
                KEY_PACKAGE_ID to packageId,
                KEY_INSTALLED_AYAHS to installedAyahs,
                KEY_TOTAL_AYAHS to TOTAL_AYAHS,
                KEY_INSTALLED_VERSION to manifest.version
            ))
        } catch (error: IOException) {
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

        private const val MAX_DOWNLOAD_BYTES = 24L * 1024L * 1024L
        private val TRUSTED_DOWNLOAD_HOSTS = setOf("raw.githubusercontent.com", "githubusercontent.com")
        private val PACKAGES = mapOf(
            TafsirOfflinePackageStore.QURANPEDIA_BAGHAWI_PACKAGE_ID to PackageSpec(
                "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/quranpedia-tafsir-al-baghawi.zip",
                4_432_891L,
                "55a9107a7d2a767dbe87d0b9fd48f07fa2331f1a99524d00883b102002b21e3d",
                6236
            ),
            TafsirOfflinePackageStore.QURANPEDIA_SAADI_PACKAGE_ID to PackageSpec(
                "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/quranpedia-tafsir-al-saadi.zip",
                3_681_082L,
                "dc82a1986dd064396348488efabb8d319d9004d803139f00a5090f661eac94f4",
                6236
            ),
            TafsirOfflinePackageStore.QURANPEDIA_TABARI_PACKAGE_ID to PackageSpec(
                "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/quranpedia-tafsir-at-tabari.zip",
                9_724_567L,
                "92b2fb3aa40516df137b479055b01af8a1939b84ed1f68db45f573ecabfb1aba",
                6236
            ),
            TafsirOfflinePackageStore.QURANPEDIA_IBN_KATHIR_PACKAGE_ID to PackageSpec(
                "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/quranpedia-tafsir-ibn-kathir-dar-al-kutub.zip",
                11_238_796L,
                "789b6cf15d9857f8b9b8b9e18da60055a3a8a967669186087a0e228562634cd3",
                6236
            )
        )
    }
}
