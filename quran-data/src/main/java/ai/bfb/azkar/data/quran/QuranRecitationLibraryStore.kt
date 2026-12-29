package ai.bfb.azkar.data.quran

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import org.json.JSONArray
import org.json.JSONObject

/** App-private audio library. No external storage permission or export is required. */
class QuranRecitationLibraryStore(
    context: Context,
    storageRoot: File = File(context.applicationContext.filesDir, "quran/recitations")
) {
    private val root = storageRoot

    fun fileFor(recitationCode: String, surahNumber: Int): File {
        require(recitationCode.matches(Regex("^[a-z0-9-]+/r[1-9][0-9]*$")) && surahNumber in 1..114)
        return File(File(root, recitationCode.replace('/', '_')), "%03d.mp3".format(java.util.Locale.US, surahNumber))
    }

    fun partialFileFor(recitationCode: String, surahNumber: Int): File {
        val target = fileFor(recitationCode, surahNumber)
        return File(target.parentFile, target.name + ".part")
    }

    fun hasAudioFile(recitationCode: String, surahNumber: Int): Boolean {
        val file = fileFor(recitationCode, surahNumber)
        return file.isFile && file.length() in MIN_VALID_MP3_BYTES..MAX_AUDIO_BYTES && hasMp3Header(file)
    }

    fun isDownloaded(recitationCode: String, surahNumber: Int): Boolean =
        hasAudioFile(recitationCode, surahNumber) && hasCompleteTimingData(recitationCode, surahNumber)

    fun hasCompleteTimingData(recitationCode: String, surahNumber: Int): Boolean {
        if (surahNumber !in 1..114) return false
        val file = timingFileFor(recitationCode, surahNumber)
        if (!file.isFile || file.length() !in 1..MAX_TIMING_BYTES.toLong()) return false
        return runCatching {
            val rows = parseTimingRows(file.readBytes())
            val verseRows = rows.filter { it.first in 1..SURAH_AYAH_COUNTS[surahNumber - 1] }
            verseRows.map { it.first }.toSet() == (1..SURAH_AYAH_COUNTS[surahNumber - 1]).toSet() &&
                verseRows.map { it.first }.distinct().size == verseRows.size &&
                verseRows.zipWithNext().all { (first, second) -> first.first < second.first && first.second <= second.second }
        }.getOrDefault(false)
    }

    fun downloadedSurahs(recitationCode: String): Set<Int> = (1..114).filterTo(linkedSetOf()) { isDownloaded(recitationCode, it) }

    fun partialBytes(recitationCode: String, surahNumber: Int): Long =
        partialFileFor(recitationCode, surahNumber).takeIf { it.isFile }?.length() ?: 0L

    fun clipFileFor(recitationCode: String, surahNumber: Int, firstAyah: Int, lastAyah: Int = firstAyah): File {
        require(surahNumber in 1..114 && firstAyah > 0 && lastAyah >= firstAyah)
        val directory = File(File(root, recitationCode.replace('/', '_')), "clips")
        return File(directory, "%03d_%03d_%03d.mp3".format(java.util.Locale.US, surahNumber, firstAyah, lastAyah))
    }

    fun hasClip(recitationCode: String, surahNumber: Int, firstAyah: Int, lastAyah: Int = firstAyah): Boolean {
        val file = clipFileFor(recitationCode, surahNumber, firstAyah, lastAyah)
        return file.isFile && file.length() >= 1024L && hasMp3Header(file)
    }


    fun totalBytes(recitationCode: String): Long =
        File(root, recitationCode.replace('/', '_')).walkTopDown().filter { it.isFile }.sumOf { it.length() }

    fun timingFileFor(recitationCode: String, surahNumber: Int): File {
        require(recitationCode.matches(Regex("^[a-z0-9-]+/r[1-9][0-9]*$")) && surahNumber in 1..114)
        return File(File(root, recitationCode.replace('/', '_')), "%03d.timing.json".format(java.util.Locale.US, surahNumber))
    }

    fun saveTimingData(recitationCode: String, surahNumber: Int, bytes: ByteArray) {
        require(recitationCode.matches(Regex("^[a-z0-9-]+/r[1-9][0-9]*$")) && surahNumber in 1..114)
        require(bytes.isNotEmpty() && bytes.size <= MAX_TIMING_BYTES)
        val rows = parseTimingRows(bytes)
        require(rows.isNotEmpty()) { "لا تحتوي بيانات التوقيت على آيات." }
        require(rows.all { it.first in -1..SURAH_AYAH_COUNTS[surahNumber - 1] }) {
            "تحتوي بيانات التوقيت على رقم آية خارج السورة."
        }
        require(rows.map { it.first }.distinct().size == rows.size) {
            "تحتوي بيانات توقيت التلاوة على آيات مكررة."
        }
        require(rows.zipWithNext().all { (first, second) ->
            first.first < second.first && first.second <= second.second
        }) {
            "ترتيب توقيتات الآيات غير صالح."
        }
        val verseNumbers = rows.map { it.first }.filter { it > 0 }.toSet()
        require(verseNumbers == (1..SURAH_AYAH_COUNTS[surahNumber - 1]).toSet()) {
            "توقيتات الآيات غير مكتملة؛ لن تُعتمد المكتبة دون جميع آيات السورة."
        }
        val target = timingFileFor(recitationCode, surahNumber)
        target.parentFile?.let { if (!it.exists()) check(it.mkdirs()) }
        val temporary = File(target.parentFile, target.name + ".part")
        FileOutputStream(temporary).use { output -> output.write(bytes); output.fd.sync() }
        val backup = File(target.parentFile, target.name + ".bak")
        if (backup.exists() && !backup.delete()) error("تعذر تنظيف نسخة توقيتات التلاوة السابقة.")
        if (target.exists() && !target.renameTo(backup)) error("تعذر حفظ نسخة توقيتات التلاوة السابقة.")
        if (!temporary.renameTo(target)) {
            if (backup.exists()) backup.renameTo(target)
            temporary.delete()
            error("تعذر حفظ توقيتات التلاوة.")
        }
        backup.delete()
    }

    fun ayahStartMillis(recitationCode: String, surahNumber: Int, ayahNumber: Int): Int? {
        val file = timingFileFor(recitationCode, surahNumber)
        if (!file.isFile || file.length() !in 1..MAX_TIMING_BYTES.toLong()) return null
        return runCatching {
            parseTimingRows(file.readBytes()).firstOrNull { it.first == ayahNumber }?.second
        }.getOrNull()
    }

    private fun parseTimingRows(bytes: ByteArray): List<Pair<Int, Int>> {
        val source = String(bytes, Charsets.UTF_8)
        val rootJson = if (source.trimStart().startsWith("[")) JSONObject().put("data", JSONArray(source))
            else JSONObject(source)
        val data = rootJson.optJSONObject("data") ?: rootJson
        val rows = data.optJSONArray("ayahs") ?: error("صيغة توقيتات MP3Quran v4 غير معروفة.")
        return buildList {
            for (index in 0 until rows.length()) {
                val row = rows.optJSONArray(index) ?: continue
                val ayah = row.optInt(0, -1)
                val start = row.optLong(1, -1L)
                if (ayah >= -1 && start in 0..Int.MAX_VALUE.toLong()) add(ayah to start.toInt())
            }
        }
    }


    fun delete(recitationCode: String, surahNumber: Int): Boolean {
        val audio = fileFor(recitationCode, surahNumber)
        val timing = timingFileFor(recitationCode, surahNumber)
        val files = listOf(
            audio,
            partialFileFor(recitationCode, surahNumber),
            File(audio.parentFile, audio.name + ".bak"),
            timing,
            File(timing.parentFile, timing.name + ".part"),
            File(timing.parentFile, timing.name + ".bak")
        )
        var complete = true
        files.forEach { file -> if (file.exists() && !file.delete()) complete = false }
        val clips = File(audio.parentFile, "clips")
        clips.listFiles()?.filter { it.name.startsWith("%03d_".format(java.util.Locale.US, surahNumber)) }?.forEach {
            if (it.exists() && !it.delete()) complete = false
        }
        return complete
    }

    internal fun promotePartial(recitationCode: String, surahNumber: Int): File {
        val partial = partialFileFor(recitationCode, surahNumber)
        require(partial.isFile && partial.length() in MIN_VALID_MP3_BYTES..MAX_AUDIO_BYTES && hasMp3Header(partial)) {
            "ملف التلاوة غير مكتمل أو ليس بصيغة MP3."
        }
        val target = fileFor(recitationCode, surahNumber)
        target.parentFile?.let { if (!it.exists()) check(it.mkdirs()) }
        val backup = File(target.parentFile, target.name + ".bak")
        if (backup.exists() && !backup.delete()) error("تعذر تنظيف نسخة التلاوة السابقة.")
        if (target.exists() && !target.renameTo(backup)) error("تعذر حفظ نسخة التلاوة السابقة.")
        if (!partial.renameTo(target)) {
            if (backup.exists()) backup.renameTo(target)
            error("تعذر حفظ ملف التلاوة في المكتبة.")
        }
        backup.delete()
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
        private const val MAX_AUDIO_BYTES = 100L * 1024L * 1024L
        private const val MAX_TIMING_BYTES = 2 * 1024 * 1024
        private val SURAH_AYAH_COUNTS = intArrayOf(
            7,286,200,176,120,165,206,75,129,109,123,111,43,52,99,128,111,110,98,135,
            112,78,118,64,77,227,93,88,69,60,34,30,73,54,45,83,182,88,75,85,54,53,89,
            59,37,35,38,29,18,45,60,49,62,55,78,96,29,22,24,13,14,11,11,18,12,12,30,
            52,52,44,28,28,20,56,40,31,50,40,46,42,29,19,36,25,22,17,19,26,30,20,15,
            21,11,8,8,19,5,8,8,11,11,8,3,9,5,4,7,3,6,3,5,4,5,6
        )
    }
}
