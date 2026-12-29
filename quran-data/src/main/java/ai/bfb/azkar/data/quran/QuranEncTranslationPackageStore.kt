package ai.bfb.azkar.data.quran

import android.content.Context
import org.json.JSONObject
import java.io.File

data class QuranEncInstalledTranslation(
    val key: String,
    val languageCode: String,
    val direction: String,
    val title: String,
    val description: String,
    val version: String,
    val lastUpdatedEpochSeconds: Long,
    val installedAtEpochMillis: Long,
    val totalSurahs: Int,
    val totalAyahs: Int
)

data class QuranEncTranslationVerse(
    val surah: Int,
    val ayah: Int,
    val arabicText: String,
    val translation: String,
    val footnotes: String
)

/** Private, versioned translation snapshots. Each source response is kept verbatim per surah. */
class QuranEncTranslationPackageStore(context: Context) {
    private val root = File(context.applicationContext.filesDir, "quran-standalone/translations")

    fun listInstalled(): List<QuranEncInstalledTranslation> =
        root.listFiles()?.asSequence()
            ?.filter { it.isDirectory && !it.name.startsWith(".") && KEY_PATTERN.matches(it.name) }
            ?.mapNotNull { installedManifest(it.name) }
            ?.sortedWith(compareBy<QuranEncInstalledTranslation> { it.languageCode }.thenBy { it.title })
            ?.toList()
            .orEmpty()

    fun installedManifest(key: String): QuranEncInstalledTranslation? {
        requireValidKey(key)
        val directory = File(root, key)
        val manifestFile = File(directory, MANIFEST_FILE)
        if (!manifestFile.isFile) return null
        return runCatching {
            val json = JSONObject(manifestFile.readText(Charsets.UTF_8))
            val manifest = QuranEncInstalledTranslation(
                key = json.getString("key"),
                languageCode = json.getString("language_code"),
                direction = json.getString("direction"),
                title = json.getString("title"),
                description = json.optString("description"),
                version = json.getString("version"),
                lastUpdatedEpochSeconds = json.optLong("last_updated", 0L),
                installedAtEpochMillis = json.getLong("installed_at"),
                totalSurahs = json.getInt("total_surahs"),
                totalAyahs = json.getInt("total_ayahs")
            )
            require(manifest.key == key && manifest.totalSurahs == 114 && manifest.totalAyahs == 6_236)
            require((1..114).all { File(directory, surahFileName(it)).isFile })
            manifest
        }.getOrNull()
    }

    fun translationFor(key: String, surah: Int, ayah: Int): QuranEncTranslationVerse? {
        requireValidKey(key)
        require(surah in 1..114 && ayah > 0)
        if (installedManifest(key) == null) return null
        val file = File(File(root, key), surahFileName(surah))
        val rows = JSONObject(file.readText(Charsets.UTF_8)).optJSONArray("result") ?: return null
        for (index in 0 until rows.length()) {
            val row = rows.optJSONObject(index) ?: continue
            if (row.optString("aya").toIntOrNull() == ayah &&
                row.optString("sura").toIntOrNull() == surah
            ) {
                return QuranEncTranslationVerse(
                    surah = surah,
                    ayah = ayah,
                    arabicText = row.optString("arabic_text"),
                    translation = row.optString("translation"),
                    footnotes = row.optString("footnotes")
                )
            }
        }
        return null
    }

    fun stagingDirectory(key: String, version: String): File {
        requireValidKey(key)
        val safeVersion = version.replace(Regex("[^A-Za-z0-9._-]"), "_").take(80)
        require(safeVersion.isNotBlank())
        root.mkdirs()
        return File(root, ".$key-$safeVersion.staging").also { directory ->
            if (directory.exists()) require(directory.isDirectory)
            directory.mkdirs()
            check(directory.isDirectory) { "تعذر إنشاء مساحة تجهيز الترجمة." }
        }
    }

    fun promote(
        stagingDirectory: File,
        edition: QuranEncTranslationEdition,
        totalAyahs: Int
    ) {
        require(totalAyahs == 6_236)
        require(stagingDirectory.parentFile?.canonicalFile == root.canonicalFile)
        require((1..114).all { File(stagingDirectory, surahFileName(it)).isFile }) {
            "حزمة الترجمة لا تحتوي السور الـ114 كاملة."
        }
        val manifest = JSONObject()
            .put("key", edition.key)
            .put("language_code", edition.languageCode)
            .put("direction", edition.direction)
            .put("title", edition.title)
            .put("description", edition.description)
            .put("version", edition.version)
            .put("last_updated", edition.lastUpdatedEpochSeconds)
            .put("installed_at", System.currentTimeMillis())
            .put("total_surahs", 114)
            .put("total_ayahs", totalAyahs)
            .put("publisher", "QuranEnc.com")
            .put("source_url", QuranEncTranslationCatalogClient.SOURCE_URL)
            .put("terms_url", QuranEncTranslationCatalogClient.TERMS_URL)
        File(stagingDirectory, MANIFEST_FILE).writeText(manifest.toString(), Charsets.UTF_8)

        val destination = File(root, edition.key)
        val backup = File(root, ".${edition.key}.backup")
        if (backup.exists()) check(backup.deleteRecursively())
        if (destination.exists()) check(destination.renameTo(backup)) {
            "تعذر حفظ النسخة المثبتة السابقة قبل التحديث."
        }
        if (!stagingDirectory.renameTo(destination)) {
            if (backup.exists()) backup.renameTo(destination)
            error("تعذر تثبيت حزمة الترجمة بعد اكتمال التحقق.")
        }
        backup.deleteRecursively()
    }

    fun remove(key: String) {
        requireValidKey(key)
        val directory = File(root, key)
        if (directory.exists()) check(directory.deleteRecursively()) { "تعذر إزالة حزمة الترجمة." }
    }

    private fun requireValidKey(key: String) {
        require(KEY_PATTERN.matches(key)) { "معرّف الترجمة غير صالح." }
    }

    private fun surahFileName(surah: Int): String = "%03d.json".format(surah)

    companion object {
        const val MANIFEST_FILE = "package.json"
        private val KEY_PATTERN = Regex("^[a-z0-9_]{2,80}$")
    }
}
