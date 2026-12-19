package ai.bfb.azkar.data.quran

import android.content.Context
import java.io.File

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

    fun isDownloaded(readId: Int, surahNumber: Int): Boolean {
        val file = fileFor(readId, surahNumber)
        return file.isFile && file.length() >= MIN_VALID_MP3_BYTES && hasMp3Header(file)
    }

    fun downloadedSurahs(readId: Int): Set<Int> = (1..114).filterTo(linkedSetOf()) { isDownloaded(readId, it) }

    fun totalBytes(readId: Int): Long =
        File(root, readId.toString()).listFiles()?.filter { it.isFile && it.extension == "mp3" }?.sumOf { it.length() } ?: 0L

    fun delete(readId: Int, surahNumber: Int): Boolean {
        val file = fileFor(readId, surahNumber)
        val partial = partialFileFor(readId, surahNumber)
        val deleted = !file.exists() || file.delete()
        partial.delete()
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
                (first == 0xff && second and 0xe0 == 0xe0)
        }
    }.getOrDefault(false)

    companion object {
        private const val MIN_VALID_MP3_BYTES = 12 * 1024L
    }
}
