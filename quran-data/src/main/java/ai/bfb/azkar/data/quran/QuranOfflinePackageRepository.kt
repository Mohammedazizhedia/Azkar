package ai.bfb.azkar.data.quran

import android.content.Context
import ai.bfb.azkar.domain.quran.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.util.zip.ZipInputStream

/**
 * Recovers an interrupted package replacement without promoting an unverified staging file.
 * Invalid files are preserved under a .corrupt name when a verified backup can be restored.
 */
internal object QuranPackageFileRecovery {
    fun recover(active: File, backup: File, isValid: (File) -> Boolean): File? {
        val activeIsValid = active.isFile && runCatching { isValid(active) }.getOrDefault(false)
        if (activeIsValid) {
            if (backup.exists()) backup.delete()
            return active
        }

        val backupIsValid = backup.isFile && runCatching { isValid(backup) }.getOrDefault(false)
        if (!backupIsValid) return null

        val quarantined = if (active.exists()) {
            var candidate = File(active.parentFile, active.name + ".corrupt")
            var suffix = 1
            while (candidate.exists()) {
                candidate = File(active.parentFile, active.name + ".corrupt." + suffix++)
            }
            if (!active.renameTo(candidate)) return null
            candidate
        } else null

        if (!backup.renameTo(active)) {
            if (quarantined != null && !active.exists()) quarantined.renameTo(active)
            return null
        }
        return active
    }
}


/**
 * Installs a checksum-checked offline Quran package from the Android document picker.
 * The embedded checksums detect corruption; they are not a publisher digital signature.
 *
 * ZIP format:
 * - manifest.json: QuranPackageManifest fields; sha256 is the SHA-256 of ayahs.json bytes.
 * - ayahs.json: JSON array with exact source strings and Madinah page/juz/hizb mapping.
 * - surahs.json: JSON array of {surahNumber, arabicName}.
 * - tajweed-ranges.json (optional): verified character ranges keyed by surah/ayah/rule.
 */
class QuranOfflinePackageRepository(
    context: Context,
    storageRoot: File = File(context.filesDir, "quran")
) {
    /** Host-scoped root; default retains the existing Azkar on-device path exactly. */
    private val packageFile = File(storageRoot, "offline-hafs-package.zip")

    @Synchronized
    fun load(): QuranOfflinePackage? {
        val parent = packageFile.parentFile ?: return null
        val backup = File(parent, "offline-hafs-package.bak")
        val recovered = QuranPackageFileRecovery.recover(packageFile, backup) { file ->
            file.inputStream().use { input -> decode(readBounded(input, MAX_ARCHIVE_BYTES)) }
            true
        } ?: return null
        return recovered.inputStream().use { input ->
            decode(readBounded(input, MAX_ARCHIVE_BYTES))
        }
    }

    @Synchronized
    fun install(
        input: InputStream,
        expectedPackageId: String? = null,
        expectedSourceName: String? = null,
        expectedSourceUrl: String? = null,
        expectedSourceVersion: String? = null,
        expectedLicenseName: String? = null,
        expectedLicenseUrl: String? = null,
        expectedRiwaya: String? = null
    ): QuranOfflinePackage {
        val archive = input.use { readBounded(it, MAX_ARCHIVE_BYTES) }
        val decoded = decode(archive)
        if (expectedPackageId != null) require(decoded.manifest.packageId == expectedPackageId) { "Downloaded package ID does not match the signed catalog entry" }
        if (expectedSourceName != null) require(decoded.manifest.sourceName == expectedSourceName) { "Package source name does not match the signed catalog." }
        if (expectedSourceUrl != null) require(decoded.manifest.sourceUrl == expectedSourceUrl) { "Package source URL does not match the signed catalog." }
        if (expectedSourceVersion != null) require(decoded.manifest.sourceVersion == expectedSourceVersion) { "Package version does not match the signed catalog." }
        if (expectedLicenseName != null) require(decoded.manifest.licenseName == expectedLicenseName) { "Package license does not match the signed catalog." }
        if (expectedLicenseUrl != null) require(decoded.manifest.licenseUrl == expectedLicenseUrl) { "Package license URL does not match the signed catalog." }
        if (expectedRiwaya != null) require(decoded.manifest.riwaya.name == expectedRiwaya) { "Package riwaya does not match the signed catalog." }
        val parent = packageFile.parentFile ?: error("Quran package directory is unavailable")
        check(parent.exists() || parent.mkdirs()) { "Cannot create Quran package directory" }
        val backup = File(parent, "offline-hafs-package.bak")
        QuranPackageFileRecovery.recover(packageFile, backup) { file ->
            file.inputStream().use { stored -> decode(readBounded(stored, MAX_ARCHIVE_BYTES)) }
            true
        }
        // Never discard a backup while an existing active file is still invalid or unreconciled.
        if (packageFile.exists() && backup.exists()) {
            val activeIsValid = runCatching {
                packageFile.inputStream().use { stored -> decode(readBounded(stored, MAX_ARCHIVE_BYTES)) }
            }.isSuccess
            check(activeIsValid) { "Cannot safely reconcile the existing Quran package and its backup" }
            check(backup.delete()) { "Cannot clear stale Quran package backup" }
        }
        val staging = File(parent, "offline-hafs-package.tmp")
        staging.writeBytes(archive)
        staging.inputStream().use { stored -> decode(readBounded(stored, MAX_ARCHIVE_BYTES)) }
        val hadPrevious = packageFile.exists()
        if (hadPrevious && !packageFile.renameTo(backup)) {
            staging.delete()
            error("Cannot preserve the previous Quran package")
        }
        if (!staging.renameTo(packageFile)) {
            staging.delete()
            if (hadPrevious && !backup.renameTo(packageFile)) {
                error("Cannot activate the new Quran package or restore the previous package")
            }
            error("Cannot activate the new Quran package")
        }
        val activated = runCatching {
            packageFile.inputStream().use { stored -> decode(readBounded(stored, MAX_ARCHIVE_BYTES)) }
        }
        if (activated.isFailure) {
            val invalidActive = File(parent, "offline-hafs-package.zip.corrupt")
            if (packageFile.exists()) packageFile.renameTo(invalidActive)
            if (hadPrevious && !backup.renameTo(packageFile)) {
                error("New Quran package failed verification and the previous package could not be restored")
            }
            throw activated.exceptionOrNull()!!
        }
        if (backup.exists()) check(backup.delete()) { "New Quran package is active but the old backup could not be removed" }
        return decoded
    }

    @Synchronized
    fun removeInstalledPackage() {
        val parent = packageFile.parentFile
        if (packageFile.exists()) check(packageFile.delete()) { "Cannot remove the installed Quran package" }
        if (parent != null) {
            val backup = File(parent, "offline-hafs-package.bak")
            val staging = File(parent, "offline-hafs-package.tmp")
            if (backup.exists()) check(backup.delete()) { "Cannot remove the Quran package backup" }
            if (staging.exists()) check(staging.delete()) { "Cannot remove the incomplete Quran package staging file" }
        }
    }

    private fun decode(archive: ByteArray): QuranOfflinePackage {
        require(archive.isNotEmpty() && archive.size <= MAX_ARCHIVE_BYTES)
        val entries = linkedMapOf<String, ByteArray>()
        var totalExpanded = 0
        ZipInputStream(ByteArrayInputStream(archive)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                require(!entry.isDirectory) { "Directory entries are not allowed" }
                require(entry.name in ALLOWED_ENTRIES) { "Unexpected Quran package entry" }
                require(!entries.containsKey(entry.name)) { "Duplicate Quran package entry" }
                val bytes = readBounded(zip, MAX_ENTRY_BYTES)
                totalExpanded += bytes.size
                require(totalExpanded <= MAX_EXPANDED_BYTES) { "Quran package expands beyond the allowed size" }
                entries[entry.name] = bytes
                zip.closeEntry()
                require(entries.size <= ALLOWED_ENTRIES.size)
            }
        }
        require(entries.keys.containsAll(setOf("manifest.json", "ayahs.json", "surahs.json", "LICENSE.txt"))) {
            "The package must contain manifest.json, ayahs.json, and surahs.json"
        }
        val manifestJson = JSONObject(entries.getValue("manifest.json").toString(Charsets.UTF_8))
        val manifest = QuranPackageManifest(
            packageId = manifestJson.getString("packageId"),
            displayName = manifestJson.getString("displayName"),
            riwaya = QuranRiwaya.valueOf(manifestJson.getString("riwaya")),
            script = QuranScript.valueOf(manifestJson.getString("script")),
            sourceName = manifestJson.getString("sourceName"),
            sourceUrl = manifestJson.getString("sourceUrl"),
            licenseName = manifestJson.getString("licenseName"),
            licenseUrl = manifestJson.getString("licenseUrl"),
            sourceVersion = manifestJson.getString("sourceVersion"),
            sha256 = manifestJson.getString("sha256"),
            surahCount = manifestJson.getInt("surahCount"),
            ayahCount = manifestJson.getInt("ayahCount"),
            includesTajweedMetadata = manifestJson.optBoolean("includesTajweedMetadata", false),
            includesWordMeanings = manifestJson.optBoolean("includesWordMeanings", false),
            includesTranslation = manifestJson.optBoolean("includesTranslation", false),
            tajweedSourceName = manifestJson.optString("tajweedSourceName").takeIf { it.isNotBlank() },
            tajweedSourceUrl = manifestJson.optString("tajweedSourceUrl").takeIf { it.isNotBlank() },
            tajweedLicenseName = manifestJson.optString("tajweedLicenseName").takeIf { it.isNotBlank() },
            tajweedLicenseUrl = manifestJson.optString("tajweedLicenseUrl").takeIf { it.isNotBlank() }
        )
        val licenseNotice = entries.getValue("LICENSE.txt").toString(Charsets.UTF_8)
        require(licenseNotice.isNotBlank()) { "The source license notice is required" }
        require(licenseNotice.contains(manifest.sourceName, ignoreCase = true)) { "The source attribution is missing from LICENSE.txt" }
        require(licenseNotice.contains(manifest.licenseName, ignoreCase = true)) { "The license name is missing from LICENSE.txt" }
        val ayahBytes = entries.getValue("ayahs.json")
        require(QuranPackageIntegrity.verify(ayahBytes, manifest)) { "Quran text checksum mismatch" }
        val ayahArray = JSONArray(ayahBytes.toString(Charsets.UTF_8))
        require(ayahArray.length() == manifest.ayahCount) { "Unexpected number of ayahs" }
        val ayahs = ArrayList<QuranAyah>(ayahArray.length())
        for (i in 0 until ayahArray.length()) {
            val item = ayahArray.getJSONObject(i)
            ayahs += QuranAyah(
                surahNumber = item.getInt("surahNumber"),
                ayahNumber = item.getInt("ayahNumber"),
                text = item.getString("text"),
                pageNumber = item.getInt("pageNumber"),
                juzNumber = item.getInt("juzNumber"),
                hizbQuarter = item.getInt("hizbQuarter")
            )
        }
        val surahBytes = entries.getValue("surahs.json")
        val surahsSha256 = manifestJson.getString("surahsSha256")
        require(surahsSha256.matches(Regex("^[a-fA-F0-9]{64}$"))) { "Surah metadata checksum is invalid" }
        require(QuranPackageIntegrity.sha256(surahBytes).equals(surahsSha256, ignoreCase = true)) { "Surah metadata checksum mismatch" }
        val surahArray = JSONArray(surahBytes.toString(Charsets.UTF_8))
        val names = linkedMapOf<Int, String>()
        for (i in 0 until surahArray.length()) {
            val item = surahArray.getJSONObject(i)
            val number = item.getInt("surahNumber")
            require(names.put(number, item.getString("arabicName")) == null) { "Duplicate surah metadata" }
        }
        val tajweedBytes = entries["tajweed-ranges.json"]
        val tajweedRanges = if (manifest.includesTajweedMetadata) {
            requireNotNull(tajweedBytes) { "Tajweed is marked as included but tajweed-ranges.json is missing" }
            require(licenseNotice.contains(requireNotNull(manifest.tajweedSourceName), ignoreCase = true)) { "Tajweed source attribution is missing from LICENSE.txt" }
            require(licenseNotice.contains(requireNotNull(manifest.tajweedLicenseName), ignoreCase = true)) { "Tajweed license name is missing from LICENSE.txt" }
            val expectedHash = manifestJson.getString("tajweedSha256")
            require(expectedHash.matches(Regex("^[a-fA-F0-9]{64}$"))) { "Tajweed checksum is invalid" }
            require(QuranPackageIntegrity.sha256(tajweedBytes).equals(expectedHash, ignoreCase = true)) { "Tajweed checksum mismatch" }
            val ayahByKey = ayahs.associateBy { it.surahNumber to it.ayahNumber }
            val records = JSONArray(tajweedBytes.toString(Charsets.UTF_8))
            val grouped = linkedMapOf<Pair<Int, Int>, MutableList<TajweedRange>>()
            for (i in 0 until records.length()) {
                val item = records.getJSONObject(i)
                val key = item.getInt("surahNumber") to item.getInt("ayahNumber")
                val ayah = requireNotNull(ayahByKey[key]) { "Tajweed range references an unknown ayah" }
                val range = TajweedRange(
                    startInclusive = item.getInt("startInclusive"),
                    endExclusive = item.getInt("endExclusive"),
                    rule = TajweedRule.valueOf(item.getString("rule"))
                )
                require(range.endExclusive <= ayah.text.length) { "Tajweed range exceeds the exact ayah text" }
                grouped.getOrPut(key) { mutableListOf() }.add(range)
            }
            grouped.mapValues { (_, ranges) -> ranges.sortedBy { it.startInclusive } }
        } else {
            require(tajweedBytes == null) { "Tajweed data exists but is not declared in the manifest" }
            emptyMap()
        }
        val wordMeaningBytes = entries["word-meanings.json"]
        val wordMeanings = if (manifest.includesWordMeanings) {
            requireNotNull(wordMeaningBytes) { "Word meanings are marked as included but the data file is missing" }
            val expectedHash = manifestJson.getString("wordMeaningsSha256")
            require(expectedHash.matches(Regex("^[a-fA-F0-9]{64}$"))) { "Word-meaning checksum is invalid" }
            require(QuranPackageIntegrity.sha256(wordMeaningBytes).equals(expectedHash, ignoreCase = true)) { "Word-meaning checksum mismatch" }
            val ayahByKey = ayahs.associateBy { it.surahNumber to it.ayahNumber }
            val records = JSONArray(wordMeaningBytes.toString(Charsets.UTF_8))
            val grouped = linkedMapOf<Pair<Int, Int>, MutableList<QuranWordMeaning>>()
            for (i in 0 until records.length()) {
                val item = records.getJSONObject(i)
                val meaning = QuranWordMeaning(
                    surahNumber = item.getInt("surahNumber"),
                    ayahNumber = item.getInt("ayahNumber"),
                    wordIndex = item.getInt("wordIndex"),
                    startInclusive = item.getInt("startInclusive"),
                    endExclusive = item.getInt("endExclusive"),
                    exactWord = item.getString("exactWord"),
                    meaningArabic = item.getString("meaningArabic"),
                    sourceName = item.getString("sourceName"),
                    sourceUrl = item.getString("sourceUrl"),
                    licenseName = item.getString("licenseName"),
                    licenseUrl = item.getString("licenseUrl"),
                    edition = item.getString("edition"),
                    isDifficultWord = item.optBoolean("isDifficultWord", true)
                )
                require(ayahByKey.containsKey(meaning.surahNumber to meaning.ayahNumber)) { "Word meaning references an unknown ayah" }
                grouped.getOrPut(meaning.surahNumber to meaning.ayahNumber) { mutableListOf() }.add(meaning)
            }
            grouped.mapValues { (key, values) ->
                val ayah = requireNotNull(ayahByKey[key])
                QuranAyahWordMeanings(key.first, key.second, ayah.text, values.sortedBy { it.wordIndex })
            }
        } else {
            require(wordMeaningBytes == null) { "Word-meaning data exists but is not declared in the manifest" }
            emptyMap()
        }
        wordMeanings.values.flatMap { it.words }.forEach { meaning ->
            require(licenseNotice.contains(meaning.sourceName, ignoreCase = true)) { "Word-meaning source is missing from LICENSE.txt" }
            require(licenseNotice.contains(meaning.licenseName, ignoreCase = true)) { "Word-meaning license is missing from LICENSE.txt" }
        }
        val translationBytes = entries["translation.json"]
        val translation = if (manifest.includesTranslation) {
            requireNotNull(translationBytes) { "Translation is marked as included but translation.json is missing" }
            val expectedHash = manifestJson.getString("translationSha256")
            require(expectedHash.matches(Regex("^[a-fA-F0-9]{64}$"))) { "Translation checksum is invalid" }
            require(QuranPackageIntegrity.sha256(translationBytes).equals(expectedHash, ignoreCase = true)) { "Translation checksum mismatch" }
            val root = JSONObject(translationBytes.toString(Charsets.UTF_8))
            val translationAyahs = root.getJSONArray("ayahs")
            val texts = linkedMapOf<Pair<Int, Int>, String>()
            for (i in 0 until translationAyahs.length()) {
                val item = translationAyahs.getJSONObject(i)
                val key = item.getInt("surahNumber") to item.getInt("ayahNumber")
                require(texts.put(key, item.getString("text")) == null) { "Duplicate translation ayah" }
            }
            QuranTranslationPackage(
                translatorOrPublisher = root.getString("translatorOrPublisher"),
                edition = root.getString("edition"),
                sourceUrl = root.getString("sourceUrl"),
                licenseName = root.getString("licenseName"),
                licenseUrl = root.getString("licenseUrl"),
                ayahTexts = texts
            )
        } else {
            require(translationBytes == null) { "Translation data exists but is not declared in the manifest" }
            null
        }
        translation?.let {
            require(licenseNotice.contains(it.translatorOrPublisher, ignoreCase = true)) { "Translation publisher is missing from LICENSE.txt" }
            require(licenseNotice.contains(it.licenseName, ignoreCase = true)) { "Translation license is missing from LICENSE.txt" }
        }
        return QuranOfflinePackage(manifest, ayahs, names, wordMeanings, translation, tajweedRanges)
    }

    private fun readBounded(input: InputStream, maxBytes: Int): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            require(total <= maxBytes) { "Quran package exceeds the allowed size" }
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
    }

    private companion object {
        const val MAX_ARCHIVE_BYTES = 20 * 1024 * 1024
        const val MAX_ENTRY_BYTES = 32 * 1024 * 1024
        const val MAX_EXPANDED_BYTES = 48 * 1024 * 1024
        val ALLOWED_ENTRIES = setOf("manifest.json", "ayahs.json", "surahs.json", "LICENSE.txt", "word-meanings.json", "translation.json", "tajweed-ranges.json")
    }
}
