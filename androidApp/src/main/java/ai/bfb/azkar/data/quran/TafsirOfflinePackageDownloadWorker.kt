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

/** Downloads, SHA-verifies and privately installs the complete QuranEnc Al-Muyassar edition. */
class TafsirOfflinePackageDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val target = File(applicationContext.cacheDir, "tafsir-al-muyassar-v1.0.1.zip.part")
        return try {
            PinnedHttpFileDownload.download(
                url = PACKAGE_URL,
                target = target,
                expectedBytes = EXPECTED_SIZE_BYTES,
                maxBytes = MAX_DOWNLOAD_BYTES,
                connectTimeoutMs = 20_000,
                readTimeoutMs = 60_000,
                trustedHosts = TRUSTED_DOWNLOAD_HOSTS,
                isStopped = { isStopped },
                onProgress = { received ->
                    setProgress(workDataOf(
                        KEY_PROGRESS to ((received * 100 / EXPECTED_SIZE_BYTES).toInt()).coerceIn(0, 99)
                    ))
                }
            )
            if (!sha256(target).equals(EXPECTED_SHA256, ignoreCase = true)) {
                target.delete()
                return Result.failure(workDataOf(KEY_ERROR to "فشل التحقق من بصمة التفسير الميسر."))
            }

            val installed = TafsirOfflinePackageStore(applicationContext).install(target.readBytes())
            check(installed.manifest.packageId == TafsirOfflinePackageStore.AL_MUYASSAR_PACKAGE_ID)
            check(installed.manifest.version == EXPECTED_SOURCE_VERSION)
            check(installed.availableAyahCount() == COMPLETE_AYAH_COUNT)
            target.delete()
            setProgress(workDataOf(KEY_PROGRESS to 100))
            Result.success(workDataOf(
                KEY_INSTALLED_AYAHS to installed.availableAyahCount(),
                KEY_INSTALLED_VERSION to EXPECTED_SOURCE_VERSION
            ))
        } catch (error: IOException) {
            // Keep the verified-prefix candidate; the next WorkManager retry requests a byte range.
            Result.retry()
        } catch (error: Exception) {
            target.delete()
            Result.failure(workDataOf(KEY_ERROR to (error.message ?: "تعذر تثبيت التفسير الميسر.")))
        }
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

    companion object {
        const val UNIQUE_WORK_NAME = "quranenc-tafsir-al-muyassar-v1.0.1"
        const val KEY_PROGRESS = "download_progress"
        const val KEY_ERROR = "error"
        const val KEY_INSTALLED_AYAHS = "installed_ayah_count"
        const val KEY_INSTALLED_VERSION = "installed_version"

        private const val PACKAGE_URL =
            "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/tafsir-al-muyassar-v1.0.1.zip"
        private const val EXPECTED_SIZE_BYTES = 582_039L
        private const val MAX_DOWNLOAD_BYTES = 5L * 1024L * 1024L
        private const val EXPECTED_SHA256 =
            "0cd9df4eab11564531a4b831ab9e08cd6ad78a274e2855eb52dfeb2ad7f6613f"
        private const val EXPECTED_SOURCE_VERSION = "1.0.1"
        private const val COMPLETE_AYAH_COUNT = 6236
        private val TRUSTED_DOWNLOAD_HOSTS = setOf("raw.githubusercontent.com", "githubusercontent.com")
    }
}
