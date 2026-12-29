// CI runner and emulator recovery are centralized in .github/workflows/build-android.yml.
package ai.bfb.azkar.data.quran

import android.content.Context
import ai.bfb.azkar.domain.quran.TafsirEdition
import ai.bfb.azkar.domain.quran.TafsirOfflinePackage
import ai.bfb.azkar.domain.quran.TafsirOfflinePackageDecoder
import ai.bfb.azkar.domain.quran.TafsirPackageManifest
import ai.bfb.azkar.domain.quran.TafsirFallbackSource
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.LinkedHashMap
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream

/**
 * Private, atomic offline tafsir store.
 *
 * QuranEnc Al-Muyassar keeps its compact legacy entries.json archive. Quranpedia editions use
 * 114 independently hashed surah files and are queried lazily, so the full 40–100 MB JSON corpus
 * is never materialized in memory.
 */
class TafsirOfflinePackageStore(context: Context) {
    private val directory = File(context.applicationContext.filesDir, "quran/tafsir")
    @Volatile private var cachedMuyassar: TafsirOfflinePackage? = null
    private val surahCache = LinkedHashMap<String, Map<Int, String>>(4, 0.75f, true)
    private val manifestCache = ConcurrentHashMap<String, TafsirPackageManifest>()

    fun install(archiveBytes: ByteArray): TafsirOfflinePackage {
        require(archiveBytes.isNotEmpty() && archiveBytes.size <= MAX_ARCHIVE_BYTES) {
            "Tafsir archive size is outside supported bounds."
        }
        val parts = extractLegacyArchive(archiveBytes)
        val licenseText = parts.getValue(LICENSE_FILE).toString(Charsets.UTF_8)
        require(licenseText.contains("QuranEnc.com", ignoreCase = true))
        require(licenseText.contains("1.0.1"))
        val decoded = TafsirOfflinePackageDecoder.decode(
            parts.getValue(MANIFEST_FILE),
            parts.getValue(ENTRIES_FILE)
        )
        require(decoded.manifest.packageId == AL_MUYASSAR_PACKAGE_ID)
        require(decoded.manifest.edition == TafsirEdition.AL_MUYASSAR)
        require(decoded.manifest.sourceName == "QuranEnc.com")
        require(decoded.manifest.version == "1.0.1")
        require(decoded.availableAyahCount() == COMPLETE_QURAN_AYAH_COUNT)

        ensureDirectory()
        val target = packageFile(AL_MUYASSAR_PACKAGE_ID)
        val temporary = File(directory, target.name + ".tmp")
        FileOutputStream(temporary).use { it.write(archiveBytes) }
        replaceAtomically(temporary, target)
        cachedMuyassar = decoded
        return decoded
    }

    /** Stream-installs a per-surah Quranpedia archive without loading its corpus into RAM. */
    fun installQuranpediaArchive(sourceFile: File, expectedPackageId: String): TafsirPackageManifest {
        require(expectedPackageId in QURANPEDIA_PACKAGES) { "Unsupported Quranpedia tafsir package." }
        require(sourceFile.isFile && sourceFile.length() in 1..MAX_ARCHIVE_BYTES.toLong()) {
            "Quranpedia archive size is outside supported bounds."
        }
        ensureDirectory()
        val target = packageFile(expectedPackageId)
        val temporary = File(directory, target.name + ".tmp")
        try {
            sourceFile.inputStream().use { input ->
                FileOutputStream(temporary).use { output -> input.copyTo(output) }
            }
            val manifest = validateQuranpediaArchive(temporary, expectedPackageId)
            replaceAtomically(temporary, target)
            manifestCache[expectedPackageId] = manifest
            synchronized(surahCache) {
                surahCache.keys.removeAll { it.startsWith("$expectedPackageId:") }
            }
            return manifest
        } catch (error: Exception) {
            temporary.delete()
            throw error
        }
    }

    fun load(packageId: String = AL_MUYASSAR_PACKAGE_ID): TafsirOfflinePackage? {
        if (packageId != AL_MUYASSAR_PACKAGE_ID) return null
        cachedMuyassar?.let { return it }
        val file = packageFile(packageId)
        if (!file.isFile || file.length() !in 1..MAX_ARCHIVE_BYTES.toLong()) return null
        return runCatching {
            val parts = extractLegacyArchive(file.readBytes())
            val licenseText = parts.getValue(LICENSE_FILE).toString(Charsets.UTF_8)
            require(licenseText.contains("QuranEnc.com", ignoreCase = true))
            require(licenseText.contains("1.0.1"))
            val decoded = TafsirOfflinePackageDecoder.decode(
                parts.getValue(MANIFEST_FILE),
                parts.getValue(ENTRIES_FILE)
            )
            require(decoded.manifest.packageId == AL_MUYASSAR_PACKAGE_ID)
            require(decoded.manifest.edition == TafsirEdition.AL_MUYASSAR)
            require(decoded.manifest.sourceName == "QuranEnc.com")
            require(decoded.manifest.version == "1.0.1")
            require(decoded.availableAyahCount() == COMPLETE_QURAN_AYAH_COUNT)
            cachedMuyassar = decoded
            decoded
        }.getOrNull()
    }

    /**
     * Returns source/edition/license metadata from the exact installed archive.
     * Quranpedia files are fully revalidated once per process before being used for share attribution.
     */
    fun installedManifest(packageId: String): TafsirPackageManifest? {
        if (packageId == AL_MUYASSAR_PACKAGE_ID) return load(packageId)?.manifest
        if (packageId !in QURANPEDIA_PACKAGES) return null
        manifestCache[packageId]?.let { return it }
        val file = packageFile(packageId)
        if (!file.isFile || file.length() !in 1..MAX_ARCHIVE_BYTES.toLong()) return null
        return runCatching { validateQuranpediaArchive(file, packageId) }
            .getOrNull()
            ?.also { manifestCache[packageId] = it }
    }

    /** Loads only the requested ayah; Quranpedia archives read/cache at most two surahs. */
    fun commentaryFor(packageId: String, surahNumber: Int, ayahNumber: Int): String? {
        if (surahNumber !in 1..114 || ayahNumber !in 1..AYAH_COUNTS[surahNumber - 1]) return null
        if (packageId == AL_MUYASSAR_PACKAGE_ID) {
            return load(packageId)?.commentaryFor(surahNumber, ayahNumber)
        }
        if (packageId !in QURANPEDIA_PACKAGES) return null
        // Revalidate the complete pinned archive once per process before exposing any
        // commentary. This also covers process restarts and files changed outside this store.
        if (installedManifest(packageId) == null) return null
        val cacheKey = "$packageId:$surahNumber"
        val cached = synchronized(surahCache) { surahCache[cacheKey] }
        if (cached != null) return cached[ayahNumber]

        val file = packageFile(packageId)
        if (!file.isFile || file.length() !in 1..MAX_ARCHIVE_BYTES.toLong()) return null
        val loaded = runCatching { readSurah(file, surahNumber) }.getOrNull() ?: return null
        synchronized(surahCache) {
            surahCache[cacheKey] = loaded
            while (surahCache.size > MAX_CACHED_SURAHS) {
                val eldest = surahCache.entries.iterator()
                if (eldest.hasNext()) {
                    eldest.next()
                    eldest.remove()
                }
            }
        }
        return loaded[ayahNumber]
    }

    fun coverageCount(packageId: String): Int {
        if (packageId == AL_MUYASSAR_PACKAGE_ID) return load(packageId)?.availableAyahCount() ?: 0
        if (packageId !in QURANPEDIA_PACKAGES) return 0
        // Do not trust the manifest's displayed count on its own. installedManifest()
        // verifies every surah byte count, checksum, ayah key and aggregate digest.
        return installedManifest(packageId)?.let { manifest ->
            runCatching {
                val file = packageFile(packageId)
                ZipFile(file).use { zip ->
                    val entry = zip.getEntry(MANIFEST_FILE) ?: return@use 0
                    val json = JSONObject(readBounded(zip.getInputStream(entry), MAX_METADATA_BYTES).toString(Charsets.UTF_8))
                    json.getInt("availableAyahCount")
                }
            }.getOrDefault(0)
        } ?: 0
    }

    fun isInstalled(packageId: String): Boolean = coverageCount(packageId) > 0

    fun remove(packageId: String = AL_MUYASSAR_PACKAGE_ID): Boolean {
        if (packageId !in SUPPORTED_PACKAGES) return false
        if (packageId == AL_MUYASSAR_PACKAGE_ID) cachedMuyassar = null
        manifestCache.remove(packageId)
        synchronized(surahCache) {
            surahCache.keys.removeAll { it.startsWith("$packageId:") }
        }
        val file = packageFile(packageId)
        return !file.exists() || file.delete()
    }

    private fun readSurah(file: File, surah: Int): Map<Int, String> {
        val filename = surahFileName(surah)
        return ZipFile(file).use { zip ->
            val entry = zip.getEntry(filename) ?: return@use emptyMap()
            val payload = JSONObject(readBounded(zip.getInputStream(entry), MAX_SURAH_BYTES).toString(Charsets.UTF_8))
            require(payload.getInt("surahNumber") == surah) {
                "Installed Quranpedia surah payload has an invalid surah number."
            }
            val values = payload.getJSONObject("commentaryByAyah")
            val result = HashMap<Int, String>(values.length())
            val keys = values.keys()
            while (keys.hasNext()) {
                val ayah = keys.next().toInt()
                val commentary = values.getString(ayah.toString())
                if (ayah in 1..AYAH_COUNTS[surah - 1] && commentary.isNotBlank()) {
                    result[ayah] = commentary
                }
            }
            result
        }
    }

    private fun validateQuranpediaArchive(file: File, expectedPackageId: String): TafsirPackageManifest {
        return ZipFile(file).use { zip ->
            val names = linkedSetOf<String>()
            val enumeration = zip.entries()
            while (enumeration.hasMoreElements()) {
                val entry = enumeration.nextElement()
                require(!entry.isDirectory && entry.name.matches(Regex("^(manifest\\.json|LICENSE\\.txt|surah-[0-9]{3}\\.json)$"))) {
                    "Unexpected Quranpedia archive entry."
                }
                require(names.add(entry.name)) { "Duplicate Quranpedia archive entry." }
            }
            require(names.size == EXPECTED_ZIP_ENTRY_COUNT) {
                "Quranpedia archive must contain exactly 114 surah files plus manifest and license."
            }
            require(MANIFEST_FILE in names && LICENSE_FILE in names) {
                "Quranpedia archive is missing its manifest or license."
            }

            val manifestJson = JSONObject(
                readBounded(zip.getInputStream(zip.getEntry(MANIFEST_FILE)), MAX_METADATA_BYTES).toString(Charsets.UTF_8)
            )
            require(manifestJson.getInt("formatVersion") == 2) {
                "Unsupported Quranpedia tafsir manifest format version."
            }
            require(manifestJson.getString("storageFormat") == "surah-json-v1") {
                "Quranpedia tafsir archive uses an unsupported storage format."
            }
            val fallbackAyahArray = manifestJson.optJSONArray("fallbackAyahs")
            val fallbackAyahs = fallbackAyahArray?.let { array ->
                buildSet {
                    for (index in 0 until array.length()) add(array.getString(index))
                }.also { require(it.size == array.length()) { "Duplicate supplemental tafsir ayah references." } }
            }.orEmpty()
            val fallbackSourceJson = manifestJson.optJSONObject("fallbackSource")
            val fallbackSource = fallbackSourceJson?.let { source ->
                TafsirFallbackSource(
                    sourceName = source.getString("sourceName"),
                    sourceUrl = source.getString("sourceUrl"),
                    sourceBookId = source.getInt("sourceBookId"),
                    bookName = source.getString("bookName"),
                    publisher = source.getString("publisher"),
                    edition = source.getString("edition"),
                    editor = source.getString("editor"),
                    dumpVersion = source.getString("dumpVersion")
                )
            }
            val manifest = TafsirPackageManifest(
                packageId = manifestJson.getString("packageId"),
                edition = TafsirEdition.valueOf(manifestJson.getString("edition")),
                authorOrPublisher = manifestJson.getString("authorOrPublisher"),
                sourceName = manifestJson.getString("sourceName"),
                sourceUrl = manifestJson.getString("sourceUrl"),
                licenseName = manifestJson.getString("licenseName"),
                licenseUrl = manifestJson.getString("licenseUrl"),
                version = manifestJson.getString("version"),
                sha256 = manifestJson.getString("sha256"),
                languageTag = manifestJson.optString("languageTag", "ar"),
                isOptionalDownload = manifestJson.optBoolean("isOptionalDownload", true),
                fallbackAyahs = fallbackAyahs,
                fallbackSource = fallbackSource
            )
            require(manifest.packageId == expectedPackageId) {
                "Quranpedia package ID does not match the requested edition."
            }
            require(SUPPORTED_PACKAGES[expectedPackageId] == manifest.edition) {
                "Quranpedia package edition does not match the requested edition."
            }
            require(manifest.sourceName == QURANPEDIA_SOURCE_NAME) {
                "Tafsir source name is not the approved Quranpedia source."
            }
            require(manifest.sourceUrl == QURANPEDIA_SOURCE_URL) {
                "Tafsir source URL is not the approved Quranpedia source."
            }
            require(manifest.licenseName == QURANPEDIA_LICENSE_NAME) {
                "Tafsir package license name does not match the approved policy."
            }
            require(manifest.licenseUrl == QURANPEDIA_LICENSE_URL) {
                "Tafsir package license URL does not match the approved policy."
            }
            require(manifest.version.contains(QURANPEDIA_BASE_DUMP_VERSION)) {
                "Tafsir package was not built from the pinned Quranpedia base dump."
            }
            require(manifest.languageTag == "ar") {
                "Tafsir package language must be Arabic."
            }
            if (expectedPackageId == QURANPEDIA_IBN_KATHIR_PACKAGE_ID) {
                require(manifest.fallbackAyahs == IBN_KATHIR_FALLBACK_AYAHS) {
                    "Ibn Kathir supplemental coverage must contain the exact eight approved ayah references."
                }
                val fallback = manifest.fallbackSource
                    ?: error("Ibn Kathir package is missing supplemental-source provenance.")
                require(fallback.sourceName == QURANPEDIA_SOURCE_NAME && fallback.sourceUrl == QURANPEDIA_SOURCE_URL) {
                    "Ibn Kathir supplemental verses are not attributed to the approved Quranpedia source."
                }
                require(fallback.sourceBookId == IBN_KATHIR_FALLBACK_BOOK_ID) {
                    "Ibn Kathir supplemental verses must identify Quranpedia source book 136."
                }
                require(
                    fallback.bookName.isNotBlank() &&
                        fallback.publisher.isNotBlank() &&
                        fallback.edition.isNotBlank() &&
                        fallback.editor.isNotBlank()
                ) {
                    "Ibn Kathir supplemental-source book name, publisher, edition, and editor must all be present."
                }
                require(fallback.dumpVersion.isNotBlank()) {
                    "Ibn Kathir supplemental source is missing its Quranpedia dump version."
                }
            } else {
                require(manifest.fallbackAyahs.isEmpty() && manifest.fallbackSource == null) {
                    "Only the Ibn Kathir edition may contain supplemental-source records."
                }
            }

            val licenseText = readBounded(
                zip.getInputStream(zip.getEntry(LICENSE_FILE)),
                MAX_METADATA_BYTES
            ).toString(Charsets.UTF_8)
            require(licenseText.contains(manifest.sourceName, ignoreCase = true)) {
                "Tafsir license does not name the declared source."
            }
            require(licenseText.contains(manifest.sourceUrl)) {
                "Tafsir license does not contain the declared source URL."
            }
            require(licenseText.contains(manifest.licenseName)) {
                "Tafsir license does not contain the declared license name."
            }
            require(licenseText.contains(manifest.licenseUrl)) {
                "Tafsir license does not contain the declared license URL."
            }
            require(licenseText.contains(manifest.version)) {
                "Tafsir license does not contain the package version."
            }
            require(licenseText.contains("Source dump built at:")) {
                "Tafsir license is missing the official source dump build timestamp."
            }
            require(licenseText.contains("Official manifest generated at:")) {
                "Tafsir license is missing the official manifest generation timestamp."
            }
            require(licenseText.contains("Attribution", ignoreCase = true)) {
                "Tafsir license is missing its attribution statement."
            }
            if (expectedPackageId == QURANPEDIA_IBN_KATHIR_PACKAGE_ID) {
                require(licenseText.contains("Fallback source: Quranpedia book 136")) {
                    "Ibn Kathir license is missing the supplemental book 136 attribution."
                }
                require(manifest.fallbackAyahs.all { licenseText.contains(it) }) {
                    "Ibn Kathir license does not list every supplemental ayah reference."
                }
            }

            val sourceBookId = manifestJson.getInt("sourceBookId")
            require(QURANPEDIA_BOOK_IDS[expectedPackageId] == sourceBookId) {
                "Quranpedia source book ID does not match the selected tafsir edition."
            }
            val files = manifestJson.getJSONObject("surahFiles")
            require(files.length() == 114) {
                "Quranpedia manifest must contain metadata for all 114 surah files."
            }
            val aggregate = StringBuilder()
            val availableAyahKeys = mutableSetOf<String>()
            var availableAyahs = 0
            for (surah in 1..114) {
                val filename = surahFileName(surah)
                require(filename in names) { "Quranpedia package is missing $filename." }
                val metadata = files.getJSONObject(filename)
                val entry = zip.getEntry(filename) ?: error("Missing $filename.")
                val bytes = readBounded(zip.getInputStream(entry), MAX_SURAH_BYTES)
                require(bytes.size == metadata.getInt("sizeBytes")) {
                    "Quranpedia file size does not match the manifest for $filename."
                }
                val digest = sha256(bytes)
                require(digest.equals(metadata.getString("sha256"), ignoreCase = true)) {
                    "Quranpedia surah checksum failed: $filename."
                }
                val payload = JSONObject(bytes.toString(Charsets.UTF_8))
                require(payload.getInt("surahNumber") == surah) {
                    "Quranpedia surah file identifies a different surah: $filename."
                }
                val commentary = payload.getJSONObject("commentaryByAyah")
                require(commentary.length() == metadata.getInt("ayahCount")) {
                    "Quranpedia ayah count does not match the manifest for $filename."
                }
                val keys = commentary.keys()
                while (keys.hasNext()) {
                    val ayahKey = keys.next()
                    val ayah = ayahKey.toInt()
                    require(ayah in 1..AYAH_COUNTS[surah - 1]) {
                        "Quranpedia tafsir contains an invalid ayah reference: $surah:$ayah."
                    }
                    require(commentary.getString(ayahKey).isNotBlank()) {
                        "Quranpedia tafsir contains empty commentary for $surah:$ayah."
                    }
                    availableAyahKeys += "$surah:$ayah"
                }
                availableAyahs += commentary.length()
                aggregate.append(filename).append('\n').append(digest).append('\n')
            }
            require(availableAyahs == manifestJson.getInt("availableAyahCount")) {
                "Quranpedia manifest total does not match the number of stored ayah records."
            }
            require(manifest.fallbackAyahs.all { it in availableAyahKeys }) {
                "An Ibn Kathir supplemental ayah reference is absent from the package content."
            }
            require(manifestJson.getInt("totalAyahCount") == COMPLETE_QURAN_AYAH_COUNT) {
                "Tafsir package manifest does not declare the complete Quran ayah count."
            }
            val minimum = if (manifest.edition == TafsirEdition.IBN_KATHIR) IBN_KATHIR_MINIMUM_AYAHS
                else COMPLETE_QURAN_AYAH_COUNT
            require(availableAyahs >= minimum) {
                "Tafsir package coverage is incomplete: $availableAyahs of $COMPLETE_QURAN_AYAH_COUNT ayahs."
            }
            require(sha256(aggregate.toString().toByteArray(Charsets.UTF_8)).equals(manifest.sha256, ignoreCase = true)) {
                "Quranpedia aggregate content checksum does not match the manifest."
            }
            manifest
        }
    }

    private fun extractLegacyArchive(bytes: ByteArray): Map<String, ByteArray> {
        val allowed = setOf(MANIFEST_FILE, ENTRIES_FILE, LICENSE_FILE)
        val result = linkedMapOf<String, ByteArray>()
        var totalUncompressed = 0
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                require(!entry.isDirectory && entry.name in allowed) { "Unexpected tafsir archive entry." }
                require(entry.name !in result) { "Duplicate tafsir archive entry." }
                val limit = if (entry.name == ENTRIES_FILE) MAX_ENTRIES_BYTES else MAX_METADATA_BYTES
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (true) {
                    val count = zip.read(buffer)
                    if (count < 0) break
                    require(output.size() + count <= limit) { "Tafsir archive entry exceeds its size limit." }
                    totalUncompressed += count
                    require(totalUncompressed <= MAX_UNCOMPRESSED_BYTES) { "Tafsir archive expands beyond its size limit." }
                    output.write(buffer, 0, count)
                }
                result[entry.name] = output.toByteArray()
                zip.closeEntry()
            }
        }
        require(result.keys == allowed) { "Tafsir archive is missing required metadata." }
        return result
    }

    private fun readBounded(input: java.io.InputStream, limit: Int): ByteArray {
        input.use {
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val count = it.read(buffer)
                if (count < 0) break
                require(output.size() + count <= limit) { "Tafsir package entry exceeds its size limit." }
                output.write(buffer, 0, count)
            }
            return output.toByteArray()
        }
    }

    private fun ensureDirectory() {
        if (!directory.exists()) check(directory.mkdirs()) { "Unable to create tafsir storage." }
    }

    private fun replaceAtomically(temporary: File, target: File) {
        val backup = File(directory, target.name + ".bak")
        if (backup.exists()) check(backup.delete()) { "Unable to clear previous tafsir backup." }
        if (target.exists()) check(target.renameTo(backup)) { "Unable to preserve previous tafsir package." }
        if (!temporary.renameTo(target)) {
            if (backup.exists()) backup.renameTo(target)
            temporary.delete()
            error("Unable to atomically save tafsir package.")
        }
        backup.delete()
    }

    private fun packageFile(packageId: String): File = File(directory, "$packageId.zip")
    private fun surahFileName(surah: Int): String = String.format(Locale.US, "surah-%03d.json", surah)

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    companion object {
        const val AL_MUYASSAR_PACKAGE_ID = "ar_qe_arabic_moyassar"
        const val QURANPEDIA_BAGHAWI_PACKAGE_ID = "quranpedia-tafsir-al-baghawi"
        const val QURANPEDIA_SAADI_PACKAGE_ID = "quranpedia-tafsir-al-saadi"
        const val QURANPEDIA_TABARI_PACKAGE_ID = "quranpedia-tafsir-at-tabari"
        const val QURANPEDIA_IBN_KATHIR_PACKAGE_ID = "quranpedia-tafsir-ibn-kathir-dar-al-kutub"

        private const val MANIFEST_FILE = "manifest.json"
        private const val ENTRIES_FILE = "entries.json"
        private const val LICENSE_FILE = "LICENSE.txt"
        private const val QURANPEDIA_SOURCE_NAME = "Quranpedia.net"
        private const val QURANPEDIA_SOURCE_URL = "https://quranpedia.net"
        private const val QURANPEDIA_LICENSE_NAME = "Quranpedia Official Dump Usage Policy"
        private const val QURANPEDIA_LICENSE_URL = "https://quranpedia.net/api-docs#usage-policy"
        private const val QURANPEDIA_BASE_DUMP_VERSION = "2026-08-10"
        private const val COMPLETE_QURAN_AYAH_COUNT = 6236
        private const val IBN_KATHIR_MINIMUM_AYAHS = 6236
        private const val IBN_KATHIR_FALLBACK_BOOK_ID = 136
        private val IBN_KATHIR_FALLBACK_AYAHS = setOf(
            "16:73", "82:13", "82:14", "82:15", "82:16", "82:17", "82:18", "82:19"
        )
        private const val MAX_ARCHIVE_BYTES = 24 * 1024 * 1024
        private const val MAX_SURAH_BYTES = 8 * 1024 * 1024
        private const val MAX_UNCOMPRESSED_BYTES = 16 * 1024 * 1024
        private const val MAX_ENTRIES_BYTES = 15 * 1024 * 1024
        private const val MAX_METADATA_BYTES = 256 * 1024
        private const val EXPECTED_ZIP_ENTRY_COUNT = 116
        private const val MAX_CACHED_SURAHS = 2
        private val AYAH_COUNTS = intArrayOf(
            7,286,200,176,120,165,206,75,129,109,123,111,43,52,99,128,111,110,98,135,
            112,78,118,64,77,227,93,88,69,60,34,30,73,54,45,83,182,88,75,85,54,53,89,
            59,37,35,38,29,18,45,60,49,62,55,78,96,29,22,24,13,14,11,11,18,12,12,30,
            52,52,44,28,28,20,56,40,31,50,40,46,42,29,19,36,25,22,17,19,26,30,20,15,
            21,11,8,8,19,5,8,8,11,11,8,3,9,5,4,7,3,6,3,5,4,5,6
        )
        private val QURANPEDIA_PACKAGES = setOf(
            QURANPEDIA_BAGHAWI_PACKAGE_ID,
            QURANPEDIA_SAADI_PACKAGE_ID,
            QURANPEDIA_TABARI_PACKAGE_ID,
            QURANPEDIA_IBN_KATHIR_PACKAGE_ID
        )
        private val QURANPEDIA_BOOK_IDS = mapOf(
            QURANPEDIA_BAGHAWI_PACKAGE_ID to 2,
            QURANPEDIA_SAADI_PACKAGE_ID to 3,
            QURANPEDIA_TABARI_PACKAGE_ID to 4,
            QURANPEDIA_IBN_KATHIR_PACKAGE_ID to 331
        )
        private val SUPPORTED_PACKAGES = mapOf(
            AL_MUYASSAR_PACKAGE_ID to TafsirEdition.AL_MUYASSAR,
            QURANPEDIA_BAGHAWI_PACKAGE_ID to TafsirEdition.AL_BAGHAWI,
            QURANPEDIA_SAADI_PACKAGE_ID to TafsirEdition.AS_SA_DI,
            QURANPEDIA_TABARI_PACKAGE_ID to TafsirEdition.AT_TABARI,
            QURANPEDIA_IBN_KATHIR_PACKAGE_ID to TafsirEdition.IBN_KATHIR
        )
    }
}
