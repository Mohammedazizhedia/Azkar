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

/**
 * Downloads the pre-aligned Quranics Arabic-gloss package, verifies its pinned size/hash,
 * then atomically installs it through the same validator used by the signed Quran package flow.
 */
class QuranicsWordMeaningPackageDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val target = File(applicationContext.cacheDir, "quranics-hafs-word-meanings-v5.zip.part")
        target.delete()
        return try {
            val connection = (URL(PACKAGE_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 20_000
                readTimeout = 60_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/zip, application/octet-stream")
            }
            try {
                connection.connect()
                val finalUrl = connection.url
                check(finalUrl.protocol == "https" && finalUrl.host in TRUSTED_DOWNLOAD_HOSTS) {
                    "Quranics package redirected to an untrusted host."
                }
                val status = connection.responseCode
                if (status in 500..599 || status == 429) return Result.retry()
                if (status != HttpURLConnection.HTTP_OK) return Result.failure(
                    workDataOf(KEY_ERROR to "تعذر الوصول إلى حزمة معاني الكلمات (HTTP $status).")
                )
                val declaredSize = connection.contentLengthLong
                if (declaredSize != EXPECTED_SIZE_BYTES) return Result.failure(
                    workDataOf(KEY_ERROR to "حجم حزمة معاني الكلمات لا يطابق النسخة الموثقة.")
                )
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
                            if (received > EXPECTED_SIZE_BYTES || received > MAX_DOWNLOAD_BYTES) {
                                target.delete()
                                return Result.failure(workDataOf(KEY_ERROR to "حجم الحزمة أكبر من الحد المسموح."))
                            }
                            output.write(buffer, 0, count)
                            setProgress(workDataOf(
                                KEY_PROGRESS to ((received * 100 / EXPECTED_SIZE_BYTES).toInt()).coerceIn(0, 99),
                                KEY_PROGRESS_BYTES to received,
                                KEY_PROGRESS_TOTAL to EXPECTED_SIZE_BYTES
                            ))
                        }
                    }
                }
            } finally {
                connection.disconnect()
            }

            setProgress(workDataOf(
                KEY_STAGE to STAGE_VERIFYING,
                KEY_PROGRESS to 99,
                KEY_PROGRESS_BYTES to EXPECTED_SIZE_BYTES,
                KEY_PROGRESS_TOTAL to EXPECTED_SIZE_BYTES
            ))
            if (target.length() != EXPECTED_SIZE_BYTES) {
                target.delete()
                return Result.retry()
            }
            val actualSha = sha256(target)
            if (!actualSha.equals(EXPECTED_SHA256, ignoreCase = true)) {
                target.delete()
                return Result.failure(workDataOf(KEY_ERROR to "فشل التحقق من بصمة حزمة المعاني."))
            }

            setProgress(workDataOf(
                KEY_STAGE to STAGE_INSTALLING,
                KEY_PROGRESS to 99,
                KEY_PROGRESS_BYTES to EXPECTED_SIZE_BYTES,
                KEY_PROGRESS_TOTAL to EXPECTED_SIZE_BYTES
            ))
            val installed = target.inputStream().use { input ->
                QuranOfflinePackageRepository(applicationContext).install(
                    input,
                    expectedPackageId = EXPECTED_PACKAGE_ID,
                    expectedSourceName = "Tanzil Project",
                    expectedSourceUrl = "https://tanzil.net",
                    expectedSourceVersion = EXPECTED_SOURCE_VERSION,
                    expectedLicenseName = "Creative Commons Attribution 3.0",
                    expectedLicenseUrl = "https://creativecommons.org/licenses/by/3.0/",
                    expectedRiwaya = "HAFS_AN_ASIM"
                )
            }
            check(installed.manifest.includesWordMeanings && installed.wordMeanings.isNotEmpty()) {
                "The installed Quran package does not contain verified word meanings."
            }
            val highlightedWords = installed.wordMeanings.values.sumOf { ayah -> ayah.words.count { it.isDifficultWord } }
            target.delete()
            setProgress(workDataOf(
                KEY_STAGE to STAGE_COMPLETE,
                KEY_PROGRESS to 100,
                KEY_PROGRESS_BYTES to EXPECTED_SIZE_BYTES,
                KEY_PROGRESS_TOTAL to EXPECTED_SIZE_BYTES
            ))
            Result.success(workDataOf(
                KEY_INSTALLED_WORDS to highlightedWords,
                KEY_INSTALLED_AYAHS to installed.wordMeanings.size,
                KEY_INSTALLED_VERSION to EXPECTED_SOURCE_VERSION
            ))
        } catch (error: IOException) {
            target.delete()
            Result.retry()
        } catch (error: Exception) {
            target.delete()
            Result.failure(workDataOf(KEY_ERROR to (error.message ?: "تعذر تثبيت معاني الكلمات.")))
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
        const val UNIQUE_WORK_NAME = "quranics-word-meanings-v5"
        const val KEY_PROGRESS = "download_progress"
        const val KEY_STAGE = "download_stage"
        const val STAGE_VERIFYING = "verifying"
        const val STAGE_INSTALLING = "installing"
        const val STAGE_COMPLETE = "complete"
        const val KEY_PROGRESS_BYTES = "download_progress_bytes"
        const val KEY_PROGRESS_TOTAL = "download_progress_total"
        const val KEY_ERROR = "error"
        const val KEY_INSTALLED_WORDS = "installed_word_count"
        const val KEY_INSTALLED_AYAHS = "installed_ayah_count"
        const val KEY_INSTALLED_VERSION = "installed_version"

        private const val PACKAGE_URL =
            "https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/quranics-hafs-word-meanings-v5.zip"
        private const val EXPECTED_PACKAGE_ID = "tanzil-hafs-uthmani-v1_1"
        private const val EXPECTED_SOURCE_VERSION = "1.1+quranics-v5-20261125"
        private const val EXPECTED_SIZE_BYTES = 889_638L
        private const val MAX_DOWNLOAD_BYTES = 5L * 1024L * 1024L
        private const val EXPECTED_SHA256 =
            "4eeb3f8fd8457e83bd669c981d4c52d67db098f924a473b17d7038e83c63d748"
        private val TRUSTED_DOWNLOAD_HOSTS = setOf("raw.githubusercontent.com", "githubusercontent.com")
    }
}
