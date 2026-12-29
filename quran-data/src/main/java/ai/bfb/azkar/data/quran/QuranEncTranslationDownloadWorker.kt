package ai.bfb.azkar.data.quran

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

class QuranEncTranslationDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val key = inputData.getString(KEY_TRANSLATION_KEY).orEmpty()
        if (!key.matches(Regex("^[a-z0-9_]{2,80}$"))) {
            return Result.failure(workDataOf(KEY_ERROR to "معرّف الترجمة غير صالح."))
        }
        val store = QuranEncTranslationPackageStore(applicationContext)
        var staging: File? = null
        return try {
            val edition = QuranEncTranslationCatalogClient.loadCatalog().firstOrNull { it.key == key }
                ?: error("لم تعد هذه الترجمة موجودة في كتالوج QuranEnc.")
            staging = store.stagingDirectory(key, edition.version)
            var completedAyahs = 0
            for (surah in 1..114) {
                if (isStopped) throw CancellationException("Translation download cancelled.")
                val target = File(staging, "%03d.json".format(surah))
                val expectedCount = QuranEncHafsAyahCounts.ayahCount(surah)
                val cached = if (target.isFile) {
                    runCatching {
                        target.readText(Charsets.UTF_8).also {
                            QuranEncTranslationResponseValidator.validateSurahResponse(it, surah, expectedCount)
                        }
                    }.getOrNull()
                } else null
                val raw = cached ?: run {
                    if (target.exists()) check(target.delete())
                    val response = QuranEncTranslationCatalogClient.fetchSurah(key, surah)
                    val count = QuranEncTranslationResponseValidator.validateSurahResponse(
                        response,
                        expectedSurah = surah,
                        expectedAyahCount = expectedCount
                    )
                    val temporary = File(staging, ".%03d.json.tmp".format(surah))
                    temporary.writeText(response, Charsets.UTF_8)
                    check(temporary.renameTo(target)) { "تعذر حفظ ترجمة السورة $surah." }
                    check(count == expectedCount)
                    response
                }
                completedAyahs += QuranEncTranslationResponseValidator.validateSurahResponse(
                    raw,
                    expectedSurah = surah,
                    expectedAyahCount = expectedCount
                )
                setProgress(workDataOf(
                    KEY_STAGE to STAGE_DOWNLOADING,
                    KEY_PROGRESS to (surah * 99 / 114),
                    KEY_COMPLETED_SURAHS to surah,
                    KEY_COMPLETED_AYAHS to completedAyahs
                ))
                if (surah < 114) delay(160L)
            }
            check(completedAyahs == TOTAL_AYAHS) {
                "تغطية الترجمة لا تساوي 6,236 آية."
            }
            setProgress(workDataOf(
                KEY_STAGE to STAGE_VERIFYING,
                KEY_PROGRESS to 99,
                KEY_COMPLETED_SURAHS to 114,
                KEY_COMPLETED_AYAHS to completedAyahs
            ))
            val latest = QuranEncTranslationCatalogClient.loadCatalog().firstOrNull { it.key == key }
                ?: error("أزال المصدر هذه الترجمة من كتالوجه قبل اكتمال التنزيل.")
            if (latest.version != edition.version) {
                staging.deleteRecursively()
                return Result.retry()
            }
            store.promote(staging, edition, completedAyahs)
            setProgress(workDataOf(
                KEY_STAGE to STAGE_COMPLETE,
                KEY_PROGRESS to 100,
                KEY_COMPLETED_SURAHS to 114,
                KEY_COMPLETED_AYAHS to completedAyahs
            ))
            Result.success(workDataOf(
                KEY_TRANSLATION_KEY to key,
                KEY_INSTALLED_VERSION to edition.version,
                KEY_COMPLETED_AYAHS to completedAyahs
            ))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (temporary: IOException) {
            Result.retry()
        } catch (failure: Exception) {
            staging?.deleteRecursively()
            Result.failure(workDataOf(KEY_ERROR to (failure.message ?: "تعذر تنزيل الترجمة وتثبيتها.")))
        }
    }

    companion object {
        const val KEY_TRANSLATION_KEY = "quranenc_translation_key"
        const val KEY_STAGE = "download_stage"
        const val KEY_PROGRESS = "download_progress"
        const val KEY_COMPLETED_SURAHS = "completed_surahs"
        const val KEY_COMPLETED_AYAHS = "completed_ayahs"
        const val KEY_INSTALLED_VERSION = "installed_version"
        const val KEY_ERROR = "error"
        const val STAGE_DOWNLOADING = "downloading"
        const val STAGE_VERIFYING = "verifying"
        const val STAGE_COMPLETE = "complete"
        const val TOTAL_AYAHS = 6_236
        const val TAG = "quran-enc-translation-download"
        fun uniqueWorkName(key: String): String = "quran-enc-translation-$key"
    }
}
