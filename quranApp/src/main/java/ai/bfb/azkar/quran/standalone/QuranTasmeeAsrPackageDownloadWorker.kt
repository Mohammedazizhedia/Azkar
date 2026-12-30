package ai.bfb.azkar.quran.standalone

import android.content.Context
import android.os.StatFs
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import ai.bfb.azkar.data.quran.PinnedHttpFileDownload
import java.io.File
import java.io.IOException
import java.net.URL
import java.security.MessageDigest

/** User-initiated, resumable download and atomic installation of the optional ARM64 ASR package. */
class QuranTasmeeAsrPackageDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val expectedBytes = QuranTasmeeAsrPackageContract.EXPECTED_SIZE_BYTES
        val expectedSha = QuranTasmeeAsrPackageContract.SHA256
        if (expectedBytes !in 1..QuranTasmeeAsrPackageContract.MAX_PACKAGE_BYTES ||
            !expectedSha.matches(SHA256_PATTERN)
        ) return Result.failure()

        val target = File(
            applicationContext.cacheDir,
            "tasmee-asr-package-${QuranTasmeeAsrPackageContract.VERSION}.part"
        )
        val existing = target.takeIf { it.isFile }?.length() ?: 0L
        val needed = (expectedBytes - existing).coerceAtLeast(0L) +
            QuranTasmeeAsrPackageContract.EXPECTED_SIZE_BYTES +
            QuranTasmeeAsrPackageContract.STORAGE_RESERVE_BYTES
        if (StatFs(applicationContext.filesDir.absolutePath).availableBytes < needed) {
            return Result.failure(workDataOf(KEY_ERROR to "المساحة المتاحة لا تكفي لتنزيل وتثبيت محرك التسميع."))
        }

        return try {
            PinnedHttpFileDownload.download(
                url = QuranTasmeeAsrPackageContract.DOWNLOAD_URL,
                target = target,
                expectedBytes = expectedBytes,
                maxBytes = QuranTasmeeAsrPackageContract.MAX_PACKAGE_BYTES,
                connectTimeoutMs = 30_000,
                readTimeoutMs = 90_000,
                trustedHosts = TRUSTED_RELEASE_HOSTS,
                isStopped = { isStopped },
                onProgress = { received ->
                    setProgress(workDataOf(
                        KEY_PROGRESS to ((received * 100L / expectedBytes).toInt()).coerceIn(0, 99),
                        KEY_PROGRESS_BYTES to received,
                        KEY_PROGRESS_TOTAL to expectedBytes
                    ))
                }
            )
            if (target.length() != expectedBytes || !sha256(target).equals(expectedSha, ignoreCase = true)) {
                target.delete()
                return Result.failure(workDataOf(KEY_ERROR to "فشل التحقق من سلامة حزمة التسميع التي تم تنزيلها."))
            }

            QuranTasmeeAsrPackageStore(applicationContext).install(target)
            target.delete()
            setProgress(workDataOf(
                KEY_PROGRESS to 100,
                KEY_PROGRESS_BYTES to expectedBytes,
                KEY_PROGRESS_TOTAL to expectedBytes
            ))
            Result.success()
        } catch (_: IOException) {
            Result.retry()
        } catch (error: Exception) {
            target.delete()
            Result.failure(workDataOf(KEY_ERROR to (error.message ?: "تعذر تثبيت حزمة التسميع.")))
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(1024 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }

    private companion object {
        const val KEY_PROGRESS = "download_progress"
        const val KEY_PROGRESS_BYTES = "download_progress_bytes"
        const val KEY_PROGRESS_TOTAL = "download_progress_total"
        const val KEY_ERROR = "download_error"
        val SHA256_PATTERN = Regex("^[a-fA-F0-9]{64}$")
        val TRUSTED_RELEASE_HOSTS = setOf(
            URL(QuranTasmeeAsrPackageContract.DOWNLOAD_URL).host,
            "release-assets.githubusercontent.com",
            "github-releases.githubusercontent.com",
            "objects.githubusercontent.com"
        )
    }
}
