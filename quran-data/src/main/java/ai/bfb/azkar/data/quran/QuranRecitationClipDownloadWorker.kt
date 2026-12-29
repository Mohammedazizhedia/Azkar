package ai.bfb.azkar.data.quran

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Explicitly requested MP3Quran v4 ayah/range clip. Never falls back to a whole surah. */
class QuranRecitationClipDownloadWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val code = inputData.getString(KEY_CODE).orEmpty()
        val surah = inputData.getInt(KEY_SURAH, -1)
        val first = inputData.getInt(KEY_FIRST_AYAH, -1)
        val last = inputData.getInt(KEY_LAST_AYAH, -1)
        if (!Regex("^[a-z0-9-]+/r[1-9][0-9]*$").matches(code) || surah !in 1..114 || first <= 0 || last < first) {
            return Result.failure(workDataOf(KEY_ERROR to "بيانات مقطع الآيات غير صالحة."))
        }
        val store = QuranRecitationLibraryStore(applicationContext)
        if (store.hasClip(code, surah, first, last)) return Result.success()
        val api = "https://api.mp3quran.net/v4/recitations/${code.split('/').joinToString("/") { URLEncoder.encode(it, "UTF-8") }}/surahs/$surah/clip?ayah=$first" +
            if (last == first) "" else "-$last"
        return try {
            val response = (URL(api).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"; connectTimeout = 20_000; readTimeout = 30_000
                instanceFollowRedirects = false
                setRequestProperty("Accept", "audio/mpeg")
                setRequestProperty("User-Agent", "Azkar-Android")
            }
            val location: String
            try {
                response.connect()
                when (response.responseCode) {
                    202 -> return waitAndRetry(response.getHeaderField("Retry-After"))
                    302 -> location = response.getHeaderField("Location") ?: return unavailable("المصدر لم يُرجع رابط المقطع.", code, surah)
                    404 -> {
                        val wholeSurahAvailable = hasWholeSurahAudio(code, surah)
                        return if (wholeSurahAvailable) {
                            Result.failure(workDataOf(
                                KEY_CODE to code,
                                KEY_ERROR to "تعذر إنشاء مقطع مستقل، لكن ملف السورة الكامل متاح. يمكنك اختيار تنزيله.",
                                KEY_FALLBACK_SURAH to true,
                                KEY_SURAH to surah
                            ))
                        } else {
                            Result.failure(workDataOf(KEY_CODE to code, KEY_SURAH to surah, KEY_ERROR to "المصدر لا يوفر صوت هذه السورة لهذا القارئ؛ لا يتوفر المقطع ولا الملف الكامل."))
                        }
                    }
                    503 -> {
                        val body = runCatching { response.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty() }.getOrDefault("")
                        if (body.contains("queue_full")) return waitAndRetry(response.getHeaderField("Retry-After"))
                        return waitAndRetry(response.getHeaderField("Retry-After"))
                    }
                    429 -> return waitAndRetry(response.getHeaderField("Retry-After"))
                    else -> return unavailable("تعذر تجهيز مقطع الآيات (HTTP ${response.responseCode}).", code, surah)
                }
            } finally { response.disconnect() }
            val clipUrl = URL(URL(api), location)
            require(clipUrl.protocol == "https" && (clipUrl.host == "mp3quran.net" || clipUrl.host.endsWith(".mp3quran.net"))) {
                "رابط المقطع المحوّل غير موثوق."
            }
            val download = (clipUrl.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"; connectTimeout = 20_000; readTimeout = 90_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "audio/mpeg")
                setRequestProperty("User-Agent", "Azkar-Android")
            }
            try {
                download.connect()
                require(download.url.protocol == "https" && (download.url.host == "mp3quran.net" || download.url.host.endsWith(".mp3quran.net"))) {
                    "تم تحويل المقطع إلى مضيف غير موثوق."
                }
                if (download.responseCode == 202) return waitAndRetry(download.getHeaderField("Retry-After"))
                if (download.responseCode == 503 || download.responseCode == 429) return waitAndRetry(download.getHeaderField("Retry-After"))
                check(download.responseCode in 200..299) { "تعذر تنزيل المقطع (HTTP ${download.responseCode})." }
                val target = store.clipFileFor(code, surah, first, last)
                target.parentFile?.let { if (!it.exists()) check(it.mkdirs()) }
                val temp = File(target.parentFile, target.name + ".part")
                val length = download.contentLengthLong
                require(length in 1024L..MAX_CLIP_BYTES) { "حجم المقطع غير صالح." }
                download.inputStream.use { input ->
                    FileOutputStream(temp).use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        var total = 0L
                        while (true) {
                            if (isStopped) return Result.retry()
                            val n = input.read(buffer)
                            if (n < 0) break
                            total += n
                            require(total <= MAX_CLIP_BYTES)
                            output.write(buffer, 0, n)
                            setProgress(workDataOf(KEY_PROGRESS to (total * 100 / length).toInt().coerceIn(0, 99)))
                        }
                        output.fd.sync()
                        require(total == length) { "المقطع لم يكتمل." }
                    }
                }
                require(hasMp3Header(temp)) { "الملف المستلم ليس MP3 صالحًا." }
                if (target.exists() && !target.delete()) error("تعذر استبدال المقطع السابق.")
                check(temp.renameTo(target)) { "تعذر حفظ المقطع في المكتبة." }
                setProgress(workDataOf(KEY_PROGRESS to 100))
                Result.success(workDataOf(KEY_CODE to code, KEY_SURAH to surah, KEY_FIRST_AYAH to first, KEY_LAST_AYAH to last))
            } finally { download.disconnect() }
        } catch (cancelled: CancellationException) {
     throw cancelled
 } catch (e: IOException) {
            Result.retry()
        } catch (e: Exception) {
            Result.failure(workDataOf(KEY_CODE to code, KEY_SURAH to surah, KEY_ERROR to (e.message ?: "تعذر تنزيل مقطع الآيات.")))
        }
    }


    private fun hasWholeSurahAudio(code: String, surah: Int): Boolean {
        val encoded = code.split('/').joinToString("/") { URLEncoder.encode(it, "UTF-8") }
        val connection = (URL("https://api.mp3quran.net/v4/recitations/$encoded/surahs/$surah").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Azkar-Android")
        }
        return try {
            connection.connect()
            if (connection.responseCode !in 200..299) return false
            val json = org.json.JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val data = json.optJSONObject("data") ?: return false
            val files = data.optJSONObject("files") ?: return false
            val original = files.optJSONObject("original") ?: return false
            val raw = original.optString("url")
            val url = URL(raw)
            url.protocol == "https" && (url.host == "mp3quran.net" || url.host.endsWith(".mp3quran.net"))
        } catch (_: Exception) {
            false
        } finally {
            connection.disconnect()
        }
    }
    private suspend fun waitAndRetry(raw: String?): Result {
        val seconds = raw?.trim()?.toLongOrNull()?.coerceIn(1, 120) ?: 5L
        if (runAttemptCount >= MAX_ATTEMPTS) return unavailable("تجاوز تجهيز المقطع عدد المحاولات المسموح.", inputData.getString(KEY_CODE).orEmpty(), inputData.getInt(KEY_SURAH, -1))
        delay(seconds * 1000L)
        return Result.retry()
    }
    private fun unavailable(message: String, code: String, surah: Int) = Result.failure(workDataOf(KEY_CODE to code, KEY_SURAH to surah, KEY_ERROR to message))
    private fun hasMp3Header(file: File) = runCatching {
        file.inputStream().use { input ->
            val a = input.read(); val b = input.read(); val c = input.read()
            (a == 0x49 && b == 0x44 && c == 0x33) || (a == 0xff && (b and 0xe0) == 0xe0)
        }
    }.getOrDefault(false)

    companion object {
        const val TAG = "quran-recitation-clip"
        const val KEY_CODE = "recitation_code"
        const val KEY_SURAH = "surah_number"
        const val KEY_FIRST_AYAH = "first_ayah"
        const val KEY_LAST_AYAH = "last_ayah"
        const val KEY_PROGRESS = "clip_progress"
        const val KEY_ERROR = "clip_error"
        const val KEY_FALLBACK_SURAH = "clip_fallback_surah"
        private const val MAX_CLIP_BYTES = 30L * 1024L * 1024L
        private const val MAX_ATTEMPTS = 8
        fun uniqueWorkName(code: String, surah: Int, first: Int, last: Int) = "$TAG-$code-$surah-$first-$last"
        fun tagName(code: String, surah: Int, first: Int, last: Int) = uniqueWorkName(code, surah, first, last)
    }
}
