package ai.bfb.azkar.data.quran

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.io.FileOutputStream
import kotlinx.coroutines.CancellationException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import ai.bfb.azkar.QuranRecitationCatalog
import ai.bfb.azkar.QuranSurahAudioFile

/** Range-resumable MP3 download. WorkManager pause/cancel retains the .part file for resume. */
class QuranRecitationDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val recitationCode = inputData.getString(KEY_READ_CODE).orEmpty()
        val surah = inputData.getInt(KEY_SURAH, -1)
        if (!Regex("^[a-z0-9-]+/r[1-9][0-9]*$").matches(recitationCode) || surah !in 1..114) return failure("بيانات تنزيل التلاوة غير صالحة.")
        val storageDirectory = inputData.getString(KEY_STORAGE_DIRECTORY)
        val store = if (storageDirectory.isNullOrBlank()) {
            QuranRecitationLibraryStore(applicationContext)
        } else {
            require(!storageDirectory.startsWith("/") && !storageDirectory.contains("..")) {
                "مسار مكتبة التلاوة غير صالح."
            }
            val filesRoot = applicationContext.filesDir.canonicalFile
            val storageRoot = java.io.File(filesRoot, storageDirectory).canonicalFile
            require(storageRoot.path.startsWith(filesRoot.path + java.io.File.separator)) {
                "مسار مكتبة التلاوة خارج مساحة التطبيق."
            }
            QuranRecitationLibraryStore(applicationContext, storageRoot)
        }
        val target = store.fileFor(recitationCode, surah)
        val partial = store.partialFileFor(recitationCode, surah)
        if (store.hasAudioFile(recitationCode, surah)) {
            if (store.hasCompleteTimingData(recitationCode, surah)) {
                return Result.success(workDataOf(KEY_BYTES to target.length(), KEY_READ_CODE to recitationCode, KEY_SURAH to surah))
            }
            return try {
                val timingBytes = downloadTiming(recitationCode, surah) ?: return Result.retry()
                store.saveTimingData(recitationCode, surah, timingBytes)
                Result.success(workDataOf(KEY_BYTES to target.length(), KEY_READ_CODE to recitationCode, KEY_SURAH to surah))
            } catch (cancelled: CancellationException) {
     throw cancelled
 } catch (error: IOException) {
                Result.retry()
            } catch (error: Exception) {
                unavailable(error.message ?: "تعذر استعادة توقيتات الآيات.")
            }
        }

        return try {
            partial.parentFile?.let { if (!it.exists()) check(it.mkdirs()) }
            val timingFile = store.timingFileFor(recitationCode, surah)
            if (!store.hasCompleteTimingData(recitationCode, surah)) {
                val timingBytes = downloadTiming(recitationCode, surah) ?: return Result.retry()
                store.saveTimingData(recitationCode, surah, timingBytes)
            }
            val audioFile = resolveSurahAudioFile(recitationCode, surah) ?: return Result.retry()
            val uri = URL(audioFile.url)
            val expectedBytes = audioFile.bytes
            val expectedSha256 = audioFile.sha256
            require(expectedBytes in MIN_VALID_MP3_BYTES..MAX_FILE_BYTES) {
                "حجم ملف التلاوة المنشور يتجاوز الحدود المسموح بها."
            }
            require(uri.protocol == "https" && (
                uri.host.equals("mp3quran.net", ignoreCase = true) ||
                    uri.host.endsWith(".mp3quran.net", ignoreCase = true)
                )) {
                "مصدر التلاوة غير موثوق."
            }
            val offset = partial.takeIf { it.isFile }?.length() ?: 0L
            val connection = (uri.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 20_000
                readTimeout = 90_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "audio/mpeg")
                setRequestProperty("User-Agent", "Azkar-Android")
                // Request a verifiable total size on the first download as well as on resume.
                setRequestProperty("Range", "bytes=$offset-")
            }
            try {
                connection.connect()
                require(connection.url.protocol == "https" && (
                    connection.url.host.equals("mp3quran.net", ignoreCase = true) ||
                        connection.url.host.endsWith(".mp3quran.net", ignoreCase = true)
                    )) {
                    "تم تحويل تنزيل التلاوة إلى مضيف غير موثوق."
                }
                val status = connection.responseCode
                if (status == 429 || status in 500..599) return Result.retry()
                if (status == 416 && partial.isFile && partial.length() >= MIN_VALID_MP3_BYTES) {
                    val reportedTotal = Regex("^bytes \\*/(\\d+)$")
                        .find(connection.getHeaderField("Content-Range").orEmpty())
                        ?.groupValues?.get(1)?.toLongOrNull()
                    if (reportedTotal == null || reportedTotal != partial.length() ||
                        reportedTotal != expectedBytes || sha256(partial) != expectedSha256
                    ) {
                        partial.delete()
                        return unavailable("لم تتطابق بصمة أو أحجام الملف الجزئي مع بيانات المصدر؛ أعد التنزيل.")
                    }
                    if (isStopped) return Result.retry()
                    val completed = store.promotePartial(recitationCode, surah)
                    return Result.success(workDataOf(KEY_BYTES to completed.length(), KEY_READ_CODE to recitationCode, KEY_SURAH to surah))
                }
                if (status != HttpURLConnection.HTTP_OK && status != HTTP_PARTIAL_CONTENT) {
                    return unavailable("تعذر تنزيل التلاوة (HTTP $status).")
                }
                val append = offset > 0 && status == HTTP_PARTIAL_CONTENT
                var expectedRangeBytes = -1L
                var expectedTotalBytes = -1L
                if (status == HTTP_PARTIAL_CONTENT) {
                    val contentRange = connection.getHeaderField("Content-Range").orEmpty()
                    val range = Regex("^bytes (\\d+)-(\\d+)/(\\d+)$").find(contentRange)
                        ?: error("لم يحدد خادم التلاوة نطاق الملف وحجمه الكامل.")
                    val rangeStart = range.groupValues[1].toLong()
                    val rangeEnd = range.groupValues[2].toLong()
                    expectedTotalBytes = range.groupValues[3].toLong()
                    require(rangeStart == if (append) offset else 0L) {
                        "خادم التلاوة أعاد جزءًا غير متصل بالملف السابق."
                    }
                    require(rangeEnd >= rangeStart && expectedTotalBytes > rangeEnd &&
                        expectedTotalBytes == expectedBytes && expectedTotalBytes <= MAX_FILE_BYTES
                    ) {
                        "نطاق الملف الصوتي لا يطابق الحجم المنشور من المصدر."
                    }
                    expectedRangeBytes = rangeEnd - rangeStart + 1L
                }
                val startingBytes = if (append) offset else 0L
                val declared = connection.getHeaderFieldLong("Content-Length", -1L)
                if (status == HttpURLConnection.HTTP_OK && declared <= 0L) {
                    return unavailable("لم يعلن خادم التلاوة الحجم الكامل للملف؛ لن نعتمد تنزيلًا قد يكون مبتورًا. حاول مجددًا لاحقًا.")
                }
                if (status == HttpURLConnection.HTTP_OK && declared != expectedBytes) {
                    return unavailable("الحجم الذي أعاده خادم الصوت لا يطابق الحجم المنشور في فهرس التلاوات.")
                }
                if (declared > 0 && startingBytes + declared > MAX_FILE_BYTES) {
                    return unavailable("حجم ملف التلاوة تجاوز الحد المسموح.")
                }
                if (expectedRangeBytes > 0 && declared > 0) {
                    require(declared == expectedRangeBytes) { "حجم جزء التلاوة لا يطابق نطاق HTTP المعلن." }
                }
                if (!append && partial.exists() && !partial.delete()) {
                    return unavailable("تعذر استبدال الجزء السابق بملف التلاوة الكامل.")
                }
                var received = startingBytes
                var interrupted = false
                connection.inputStream.use { input ->
                    FileOutputStream(partial, append).use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            if (isStopped) {
                                interrupted = true
                                break
                            }
                            val count = input.read(buffer)
                            if (count < 0) break
                            received += count
                            if (received > MAX_FILE_BYTES || (expectedTotalBytes > 0 && received > expectedTotalBytes)) {
                                return unavailable("حجم ملف التلاوة تجاوز الحد المسموح.")
                            }
                            output.write(buffer, 0, count)
                            val progressTotal = expectedTotalBytes.takeIf { it > 0 } ?: declared
                            if (progressTotal > 0) {
                                setProgress(workDataOf(KEY_PROGRESS to (received * 100L / progressTotal).toInt().coerceIn(0, 99)))
                            }
                        }
                        output.fd.sync()
                    }
                }
                if (interrupted || isStopped) return Result.retry()
                if (declared > 0 && received - startingBytes != declared) return Result.retry()
                if (expectedRangeBytes > 0 && received - startingBytes != expectedRangeBytes) return Result.retry()
                if (expectedTotalBytes > 0 && received < expectedTotalBytes) return Result.retry()
                if (received != expectedBytes || (expectedTotalBytes > 0 && received != expectedTotalBytes)) {
                    return unavailable("لم يكتمل ملف التلاوة بالحجم المنشور في فهرس المصدر.")
                }
                if (sha256(partial) != expectedSha256) {
                    partial.delete()
                    return unavailable("فشلت مطابقة بصمة ملف التلاوة المنشورة؛ لم يتم تثبيته.")
                }
                val completed = store.promotePartial(recitationCode, surah)
                setProgress(workDataOf(KEY_PROGRESS to 100))
                Result.success(workDataOf(KEY_BYTES to completed.length(), KEY_READ_CODE to recitationCode, KEY_SURAH to surah))
            } finally {
                connection.disconnect()
            }
        } catch (cancelled: CancellationException) {
     throw cancelled
 } catch (error: IOException) {
            Result.retry()
        } catch (error: Exception) {
            unavailable(error.message ?: "تعذر تنزيل التلاوة.")
        }
    }

    private fun resolveSurahAudioFile(recitationCode: String, surah: Int): QuranSurahAudioFile? {
        val endpoint = URL("https://api.mp3quran.net/v4/recitations/$recitationCode/surahs/$surah")
        val connection = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 20_000
            readTimeout = 30_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Azkar-Android")
        }
        try {
            connection.connect()
            require(connection.url.protocol == "https" && connection.url.host.equals("api.mp3quran.net", true)) {
                "تم تحويل طلب بيانات السورة إلى مضيف غير موثوق."
            }
            val status = connection.responseCode
            if (status == 429 || status in 500..599) return null
            if (status == 404) error("لا يتوفر ملف صوتي لهذه السورة مع هذا القارئ.")
            check(status in 200..299) { "تعذر جلب رابط ملف السورة (HTTP $status)." }
            val json = org.json.JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            return QuranRecitationCatalog.parseSurahAudioFile(json)
        } finally { connection.disconnect() }
    }

    private fun downloadTiming(recitationCode: String, surah: Int): ByteArray? {
        val url = URL("https://api.mp3quran.net/v4/recitations/$recitationCode/surahs/$surah/ayah-timings")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 20_000
            readTimeout = 30_000
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Azkar-Android")
        }
        try {
            connection.connect()
            require(connection.url.protocol == "https" && connection.url.host.equals("api.mp3quran.net", ignoreCase = true)) {
                "تم تحويل تنزيل التوقيتات إلى مضيف غير موثوق."
            }
            val status = connection.responseCode
            if (status == 429 || status in 500..599) return null
            if (status !in 200..299) error("تعذر تنزيل توقيتات الآيات (HTTP $status).")
            val length = connection.contentLengthLong
            require(length <= MAX_TIMING_BYTES) { "حجم توقيتات التلاوة أكبر من الحد المسموح." }
            val bytes = connection.inputStream.use { input ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (true) {
                    if (isStopped) return null
                    val count = input.read(buffer)
                    if (count < 0) break
                    require(output.size() + count <= MAX_TIMING_BYTES)
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            }
            require(bytes.isNotEmpty())
            return bytes
        } finally {
            connection.disconnect()
        }
    }

    private fun sha256(file: java.io.File): String {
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

    private fun failure(message: String) = Result.failure(workDataOf(KEY_ERROR to message))

    /** A terminal per-surah problem must not cancel the rest of a sequential full-library queue. */
    private fun unavailable(message: String) = Result.success(
        workDataOf(KEY_ERROR to message, KEY_UNAVAILABLE to true)
    )

    companion object {
        const val KEY_READ_CODE = "recitation_code"
        const val KEY_STORAGE_DIRECTORY = "storage_directory"
        const val KEY_SURAH = "surah_number"
        const val KEY_PROGRESS = "download_progress"
        const val KEY_BYTES = "downloaded_bytes"
        const val KEY_ERROR = "download_error"
        const val KEY_UNAVAILABLE = "download_unavailable"
        const val TAG = "quran-recitation-download"
        private const val HTTP_PARTIAL_CONTENT = 206
        private const val MAX_FILE_BYTES = 100L * 1024L * 1024L
        private const val MIN_VALID_MP3_BYTES = 12 * 1024L
        private const val MAX_TIMING_BYTES = 2 * 1024 * 1024
        fun uniqueWorkName(recitationCode: String, surah: Int) = "quran-recitation-$recitationCode-$surah"
        fun tagName(recitationCode: String, surah: Int) = "$TAG-$recitationCode-$surah"
    }
}
