package ai.bfb.azkar.data.quran

import android.content.Context
import ai.bfb.azkar.domain.quran.TafsirOfflinePackage
import ai.bfb.azkar.domain.quran.TafsirOfflinePackageDecoder
import ai.bfb.azkar.domain.quran.TafsirEdition
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

/**
 * Private, atomic store for source-attributed offline tafsir editions.
 * The original QuranEnc commentary/footnotes remain unchanged inside entries.json.
 */
class TafsirOfflinePackageStore(context: Context) {
    private val directory = File(context.applicationContext.filesDir, "quran/tafsir")

    fun install(archiveBytes: ByteArray): TafsirOfflinePackage {
        require(archiveBytes.isNotEmpty() && archiveBytes.size <= MAX_ARCHIVE_BYTES) {
            "Tafsir archive size is outside supported bounds."
        }
        val parts = extractArchive(archiveBytes)
        val manifestBytes = parts.getValue(MANIFEST_FILE)
        val entriesBytes = parts.getValue(ENTRIES_FILE)
        val licenseBytes = parts.getValue(LICENSE_FILE)
        val licenseText = licenseBytes.toString(Charsets.UTF_8)
        val decoded = TafsirOfflinePackageDecoder.decode(manifestBytes, entriesBytes)
        validatePackage(decoded, licenseText)

        if (!directory.exists()) check(directory.mkdirs()) { "Unable to create tafsir storage." }
        val target = packageFile(decoded.manifest.packageId)
        val temporary = File(directory, target.name + ".tmp")
        FileOutputStream(temporary).use { it.write(archiveBytes) }
        if (target.exists() && !target.delete()) {
            temporary.delete()
            error("Unable to replace the previous tafsir edition.")
        }
        check(temporary.renameTo(target)) {
            temporary.delete()
            "Unable to atomically save the tafsir edition."
        }
        return decoded
    }

    fun load(packageId: String = AL_MUYASSAR_PACKAGE_ID): TafsirOfflinePackage? {
        if (packageId !in SUPPORTED_PACKAGES) return null
        val file = packageFile(packageId)
        if (!file.isFile || file.length() !in 1..MAX_ARCHIVE_BYTES.toLong()) return null
        return runCatching {
            val parts = extractArchive(file.readBytes())
            val licenseText = parts.getValue(LICENSE_FILE).toString(Charsets.UTF_8)
            val decoded = TafsirOfflinePackageDecoder.decode(
                parts.getValue(MANIFEST_FILE),
                parts.getValue(ENTRIES_FILE)
            )
            validatePackage(decoded, licenseText)
            require(decoded.manifest.packageId == packageId)
            decoded
        }.getOrNull()
    }

    fun remove(packageId: String = AL_MUYASSAR_PACKAGE_ID): Boolean {
        if (packageId !in SUPPORTED_PACKAGES) return false
        val file = packageFile(packageId)
        return !file.exists() || file.delete()
    }

    private fun validatePackage(decoded: TafsirOfflinePackage, licenseText: String) {
        val manifest = decoded.manifest
        val expectedEdition = SUPPORTED_PACKAGES[manifest.packageId]
            ?: error("Unsupported offline tafsir package.")
        require(manifest.edition == expectedEdition) { "Tafsir package edition does not match its package id." }
        require(manifest.languageTag == "ar") { "Only Arabic tafsir packages are supported." }
        require(licenseText.contains(manifest.sourceName, ignoreCase = true)) {
            "Tafsir source attribution is missing."
        }
        require(licenseText.contains(manifest.sourceUrl, ignoreCase = true)) {
            "Tafsir source URL is missing."
        }
        require(licenseText.contains(manifest.version, ignoreCase = true)) {
            "Tafsir source version attribution is missing."
        }
        require(licenseText.contains(manifest.licenseName, ignoreCase = true)) {
            "Tafsir license name is missing."
        }
        require(licenseText.contains(manifest.licenseUrl, ignoreCase = true)) {
            "Tafsir license URL is missing."
        }
        if (manifest.packageId == AL_MUYASSAR_PACKAGE_ID) {
            require(manifest.sourceName == "QuranEnc.com" && manifest.version == "1.0.1")
            require(licenseText.contains("QuranEnc Reuse Conditions", ignoreCase = true))
        } else {
            require(manifest.sourceName == QURANPEDIA_SOURCE_NAME)
            require(manifest.version.contains("2026-08-10"))
            require(licenseText.contains("Delta feed checked through"))
            require(licenseText.contains("Attribution", ignoreCase = true))
        }
        val minimum = if (manifest.edition == TafsirEdition.IBN_KATHIR) IBN_KATHIR_MINIMUM_AYAHS
            else COMPLETE_QURAN_AYAH_COUNT
        require(decoded.availableAyahCount() >= minimum) {
            "The offline tafsir edition does not meet its verified coverage threshold."
        }
    }

    private fun packageFile(packageId: String): File = File(directory, "$packageId.zip")

    private fun extractArchive(bytes: ByteArray): Map<String, ByteArray> {
        val allowed = setOf(MANIFEST_FILE, ENTRIES_FILE, LICENSE_FILE)
        val result = linkedMapOf<String, ByteArray>()
        var totalUncompressed = 0
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                require(!entry.isDirectory && entry.name in allowed) {
                    "Unexpected tafsir archive entry."
                }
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

    companion object {
        const val AL_MUYASSAR_PACKAGE_ID = "ar_qe_arabic_moyassar"
        const val QURANPEDIA_BAGHAWI_PACKAGE_ID = "quranpedia-tafsir-al-baghawi"
        const val QURANPEDIA_SAADI_PACKAGE_ID = "quranpedia-tafsir-al-saadi"
        const val QURANPEDIA_TABARI_PACKAGE_ID = "quranpedia-tafsir-at-tabari"
        const val QURANPEDIA_IBN_KATHIR_PACKAGE_ID = "quranpedia-tafsir-ibn-kathir-dar-al-kutub"
        private const val QURANPEDIA_SOURCE_NAME = "Quranpedia.net"
        private const val MANIFEST_FILE = "manifest.json"
        private const val ENTRIES_FILE = "entries.json"
        private const val LICENSE_FILE = "LICENSE.txt"
        private const val COMPLETE_QURAN_AYAH_COUNT = 6236
        private const val IBN_KATHIR_MINIMUM_AYAHS = 6200
        private const val MAX_ARCHIVE_BYTES = 24 * 1024 * 1024
        private const val MAX_UNCOMPRESSED_BYTES = 48 * 1024 * 1024
        private const val MAX_ENTRIES_BYTES = 46 * 1024 * 1024
        private const val MAX_METADATA_BYTES = 256 * 1024
        private val SUPPORTED_PACKAGES = mapOf(
            AL_MUYASSAR_PACKAGE_ID to TafsirEdition.AL_MUYASSAR,
            QURANPEDIA_BAGHAWI_PACKAGE_ID to TafsirEdition.AL_BAGHAWI,
            QURANPEDIA_SAADI_PACKAGE_ID to TafsirEdition.AS_SA_DI,
            QURANPEDIA_TABARI_PACKAGE_ID to TafsirEdition.AT_TABARI,
            QURANPEDIA_IBN_KATHIR_PACKAGE_ID to TafsirEdition.IBN_KATHIR
        )
    }
}
