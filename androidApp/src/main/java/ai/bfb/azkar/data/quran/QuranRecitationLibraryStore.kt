package ai.bfb.azkar.data.quran

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import org.json.JSONArray
import org.json.JSONObject

/** App-private audio library. No external storage permission or export is required. */
class QuranRecitationLibraryStore(context: Context) {
    private val root = File(context.applicationContext.filesDir, "quran/recitations")

    fun fileFor(readId: Int, surahNumber: Int): File {
        require(readId > 0 && surahNumber in 1..114)
        return File(File(root, readId.toString()), "%03d.mp3".format(java.util.Locale.US, surahNumber))
    }

    fun partialFileFor(readId: Int, surahNumber: Int): File {
        val target = fileFor(readId, surahNumber)
        return File(target.parentFile, target.name + ".part")
    }

    fun hasAudioFile(readId: Int, surahNumber: Int): Boolean {
        val file = fileFor(readId, surahNumber)
        return file.isFile && file.length() >= MIN_VALID_MP3_BYTES && hasMp3Header(file)
    }

    fun isDownloaded(readId: Int, surahNumber: Int): Boolean =
        hasAudioFile(readId, surahNumber) && ayahStartMillis(readId, surahNumber, 1) != null

    fun downloadedSurahs(readId: Int): Set<Int> = (1..114).filterTo(linkedSetOf()) { isDownloaded(readId, it) }

    fun partialBytes(readId: Int, surahNumber: Int): Long =
        partialFileFor(readId, surahNumber).takeIf { it.isFile }?.length() ?: 0L


    fun totalBytes(readId: Int): Long =
        File(root, readId.toString()).listFiles()?.filter { it.isFile && it.extension == "mp3" }?.sumOf { it.length() } ?: 0L

    fun timingFileFor(readId: Int, surahNumber: Int): File {
        require(readId > 0 && surahNumber in 1..114)
        return File(File(root, readId.toString()), "%03d.timing.json".format(java.util.Locale.US, surahNumber))
    }

    fun saveTimingData(readId: Int, surahNumber: Int, bytes: ByteArray) {
        require(bytes.isNotEmpty() && bytes.size <= MAX_TIMING_BYTES)
        val rows = parseTimingRows(bytes).sortedBy { it.first }
        require(rows.isNotEmpty()) { "لا تحتوي بيانات التوقيت على آيات." }
        require(rows.map { it.first }.distinct().size == rows.size) {
            "تحتوي بيانات توقيت التلاوة على آيات مكررة."
        }
        require(rows.zipWithNext().all { (first, second) -> first.second <= second.second }) {
            "ترتيب توقيتات الآيات غير صالح."
        }
        val target = timingFileFor(readId, surahNumber)
        target.parentFile?.let { if (!it.exists()) check(it.mkdirs()) }
        val temporary = File(target.parentFile, target.name + ".part")
        FileOutputStream(temporary).use { output -> output.write(bytes); output.fd.sync() }
        if (target.exists() && !target.delete()) error("تعذر استبدال توقيتات التلاوة.")
        if (!temporary.renameTo(target)) { temporary.delete(); error("تعذر حفظ توقيتات التلاوة.") }
    }

    fun ayahStartMillis(readId: Int, surahNumber: Int, ayahNumber: Int): Int? {
        val file = timingFileFor(readId, surahNumber)
        if (!file.isFile || file.length() !in 1..MAX_TIMING_BYTES.toLong()) return null
        return runCatching {
            parseTimingRows(file.readBytes()).firstOrNull { it.first == ayahNumber }?.second
        }.getOrNull()
    }

    private fun parseTimingRows(bytes: ByteArray): List<Pair<Int, Int>> {
        val source = String(bytes, Charsets.UTF_8)
        val rootJson = if (source.trimStart().startsWith("[")) JSONObject().put("data", JSONArray(source))
            else JSONObject(source)
        val rows = rootJson.optJSONArray("ayat_timing")
            ?: rootJson.optJSONArray("timings")
            ?: rootJson.optJSONArray("data")
            ?: error("صيغة توقيتات التلاوة غير معروفة.")
        return buildList {
            for (index in 0 until rows.length()) {
                val row = rows.optJSONObject(index) ?: continue
                val ayah = row.optInt("ayah", -1)
                val start = row.optInt("start_time", -1)
                if (ayah >= 0 && start >= 0) add(ayah to start)
            }
        }
    }


    fun delete(readId: Int, surahNumber: Int): Boolean {
        val file = fileFor(readId, surahNumber)
        val partial = partialFileFor(readId, surahNumber)
        val timing = timingFileFor(readId, surahNumber)
        val deleted = !file.exists() || file.delete()
        partial.delete()
        timing.delete()
        return deleted
    }

    internal fun promotePartial(readId: Int, surahNumber: Int): File {
        val partial = partialFileFor(readId, surahNumber)
        require(partial.isFile && partial.length() >= MIN_VALID_MP3_BYTES && hasMp3Header(partial)) {
            "ملف التلاوة غير مكتمل أو ليس بصيغة MP3."
        }
        val target = fileFor(readId, surahNumber)
        target.parentFile?.let { if (!it.exists()) check(it.mkdirs()) }
        if (target.exists() && !target.delete()) error("تعذر استبدال ملف التلاوة السابق.")
        if (!partial.renameTo(target)) error("تعذر حفظ ملف التلاوة في المكتبة.")
        return target
    }

    private fun hasMp3Header(file: File): Boolean = runCatching {
        file.inputStream().use { input ->
            val first = input.read()
            val second = input.read()
            val third = input.read()
            (first == 0x49 && second == 0x44 && third == 0x33) ||
                (first == 0xff && (second and 0xe0) == 0xe0)
        }
    }.getOrDefault(false)

    companion object {
        private const val MIN_VALID_MP3_BYTES = 12 * 1024L
        private const val MAX_TIMING_BYTES = 2 * 1024 * 1024
    }
}
