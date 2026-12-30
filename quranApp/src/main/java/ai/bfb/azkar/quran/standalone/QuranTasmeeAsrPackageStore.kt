package ai.bfb.azkar.quran.standalone

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream
import org.json.JSONObject

/** Owns the optional model/text assets; executable runtime code is never installed from this archive. */
class QuranTasmeeAsrPackageStore(context: Context) {
    private val root = File(context.applicationContext.filesDir, ROOT_DIRECTORY)
    private val staging = File(context.applicationContext.filesDir, STAGING_DIRECTORY)
    private val backup = File(context.applicationContext.filesDir, BACKUP_DIRECTORY)

    fun installedDirectory(): File = root

    @Synchronized
    fun isInstalled(): Boolean = runCatching {
        val manifest = JSONObject(File(root, MANIFEST_FILE).readText(Charsets.UTF_8))
        manifest.optString("package_id") == QuranTasmeeAsrPackageContract.PACKAGE_ID &&
            manifest.optString("package_version") == QuranTasmeeAsrPackageContract.VERSION &&
            File(root, MODEL_PATH).isFile &&
            File(root, VOCAB_PATH).isFile &&
            File(root, CTC_PATH).isFile &&
            File(root, QURAN_PATH).isFile
    }.getOrDefault(false)

    @Synchronized
    fun install(archive: File) {
        require(archive.isFile && archive.length() in 1..QuranTasmeeAsrPackageContract.MAX_PACKAGE_BYTES)
        deleteDirectory(staging)
        check(staging.mkdirs()) { "تعذر إنشاء مساحة تثبيت بيانات التسميع." }
        try {
            extractSafely(archive, staging)
            QuranTasmeeAsrAssetLoader().load(staging)
            if (backup.exists()) deleteDirectory(backup)
            val hadPrevious = root.exists()
            if (hadPrevious) check(root.renameTo(backup)) {
                "تعذر الاحتفاظ بالنسخة المثبتة السابقة من بيانات التسميع."
            }
            if (!staging.renameTo(root)) {
                if (hadPrevious) backup.renameTo(root)
                error("تعذر تفعيل بيانات التسميع الجديدة.")
            }
            if (!isInstalled()) {
                deleteDirectory(root)
                if (hadPrevious) check(backup.renameTo(root)) {
                    "فشل تفعيل البيانات الجديدة وتعذر استرجاع النسخة السابقة."
                }
                error("تعذر التحقق من تفعيل بيانات التسميع بعد نقلها.")
            }
            if (backup.exists()) check(deleteDirectory(backup)) {
                "البيانات الجديدة مثبتة لكن تعذر حذف النسخة الاحتياطية القديمة."
            }
        } catch (error: Throwable) {
            deleteDirectory(staging)
            throw error
        }
    }

    @Synchronized
    fun remove() {
        if (root.exists()) check(deleteDirectory(root)) { "تعذر إزالة بيانات التسميع." }
        if (backup.exists()) check(deleteDirectory(backup)) { "تعذر إزالة النسخة الاحتياطية لبيانات التسميع." }
        if (staging.exists()) check(deleteDirectory(staging)) { "تعذر إزالة ملفات التثبيت المؤقتة." }
    }

    private fun extractSafely(archive: File, destination: File) {
        var expandedBytes = 0L
        var entryCount = 0
        ZipInputStream(archive.inputStream().buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                require(!entry.isDirectory) { "مجلدات ZIP غير مسموح بها داخل حزمة التسميع." }
                val name = entry.name
                require(name.isNotBlank() && !name.startsWith("/") && '\\' !in name &&
                    name.split('/').none { it.isBlank() || it == "." || it == ".." }
                ) { "مسار غير آمن داخل حزمة التسميع." }
                val target = File(destination, name)
                require(target.canonicalFile.path.startsWith(destination.canonicalPath + File.separator)) {
                    "ملف خارج مجلد بيانات التسميع."
                }
                target.parentFile?.let { parent ->
                    check(parent.exists() || parent.mkdirs()) { "تعذر إنشاء مجلد بيانات التسميع." }
                }
                require(!target.exists()) { "ملف مكرر داخل حزمة التسميع." }
                FileOutputStream(target).use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        val count = zip.read(buffer)
                        if (count < 0) break
                        expandedBytes += count
                        require(expandedBytes <= MAX_EXPANDED_BYTES) {
                            "حزمة التسميع تتجاوز حد المساحة المسموح."
                        }
                        output.write(buffer, 0, count)
                    }
                    output.fd.sync()
                }
                entryCount++
                require(entryCount <= MAX_FILES) { "عدد ملفات حزمة التسميع غير متوقع." }
                zip.closeEntry()
            }
        }
        require(entryCount >= MIN_FILES) { "حزمة بيانات التسميع ناقصة." }
        val manifest = JSONObject(File(destination, MANIFEST_FILE).readText(Charsets.UTF_8))
        val listed = manifest.getJSONObject("files")
        val actual = destination.walkTopDown().filter { it.isFile && it.name != MANIFEST_FILE }
            .map { it.relativeTo(destination).invariantSeparatorsPath }.toSet()
        val expected = buildSet {
            val keys = listed.keys()
            while (keys.hasNext()) add(keys.next())
        }
        require(actual == expected) { "محتويات ZIP لا تطابق قائمة ملفات البيان." }
        require(actual.none { it.startsWith("runtime/") || it.endsWith(".so") || it.endsWith(".jar") }) {
            "لا يسمح بحزم ملفات تشغيل أو كود تنفيذي ضمن بيانات التسميع."
        }
    }

    private fun deleteDirectory(directory: File): Boolean =
        !directory.exists() || directory.deleteRecursively()

    private companion object {
        const val ROOT_DIRECTORY = "tasmee-asr"
        const val STAGING_DIRECTORY = "tasmee-asr.staging"
        const val BACKUP_DIRECTORY = "tasmee-asr.backup"
        const val MANIFEST_FILE = "manifest.json"
        const val MODEL_PATH = "model/fastconformer_full_mixed.onnx"
        const val VOCAB_PATH = "data/vocab.json"
        const val CTC_PATH = "data/quran_ctc_tokens.json"
        const val QURAN_PATH = "data/quran.json"
        const val MAX_FILES = 10
        const val MIN_FILES = 7
        const val MAX_EXPANDED_BYTES = 120L * 1024L * 1024L
    }
}
