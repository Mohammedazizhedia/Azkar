package ai.bfb.azkar.data.quran

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(AndroidJUnit4::class)
class TafsirOfflinePackageStoreTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val packageId = TafsirOfflinePackageStore.QURANPEDIA_BAGHAWI_PACKAGE_ID

    @Test
    fun installedQuranpediaPackageIsRevalidatedAndAvailableAfterStoreRecreation() {
        val store = TafsirOfflinePackageStore(context)
        store.remove(packageId)
        val archive = createCompleteArchive()
        try {
            val installed = store.installQuranpediaArchive(archive, packageId)
            assertEquals(6236, installed.availableAyahCount())
            assertEquals(6236, TafsirOfflinePackageStore(context).coverageCount(packageId))
            assertEquals("شرح 1:1", TafsirOfflinePackageStore(context).commentaryFor(packageId, 1, 1))
        } finally {
            archive.delete()
            store.remove(packageId)
        }
    }

    @Test
    fun corruptedInstalledArchiveIsNotReportedAsOfflineAvailable() {
        val store = TafsirOfflinePackageStore(context)
        store.remove(packageId)
        val archive = createCompleteArchive()
        try {
            store.installQuranpediaArchive(archive, packageId)
            val installedFile = File(context.filesDir, "quran/tafsir/$packageId.zip")
            val bytes = installedFile.readBytes()
            bytes[bytes.size / 2] = (bytes[bytes.size / 2].toInt() xor 0x01).toByte()
            installedFile.writeBytes(bytes)

            val reopenedStore = TafsirOfflinePackageStore(context)
            assertEquals(0, reopenedStore.coverageCount(packageId))
            assertNull(reopenedStore.commentaryFor(packageId, 1, 1))
            assertNull(reopenedStore.installedManifest(packageId))
        } finally {
            archive.delete()
            store.remove(packageId)
        }
    }

    private fun createCompleteArchive(): File {
        val surahFiles = JSONObject()
        val payloads = linkedMapOf<String, ByteArray>()
        var totalAyahs = 0
        AYAH_COUNTS.forEachIndexed { index, count ->
            val surah = index + 1
            val commentary = JSONObject()
            for (ayah in 1..count) commentary.put(ayah.toString(), "شرح $surah:$ayah")
            totalAyahs += count
            val filename = String.format(Locale.US, "surah-%03d.json", surah)
            val bytes = JSONObject()
                .put("surahNumber", surah)
                .put("commentaryByAyah", commentary)
                .toString()
                .toByteArray(Charsets.UTF_8)
            payloads[filename] = bytes
            surahFiles.put(filename, JSONObject()
                .put("sha256", sha256(bytes))
                .put("sizeBytes", bytes.size)
                .put("ayahCount", count))
        }

        val aggregateMaterial = payloads.toSortedMap().entries.joinToString("") {
            "${it.key}\n${sha256(it.value)}\n"
        }.toByteArray(Charsets.UTF_8)
        val version = "2026-08-10+source-2026-08-10+manifest-test"
        val manifest = JSONObject()
            .put("formatVersion", 2)
            .put("storageFormat", "surah-json-v1")
            .put("packageId", packageId)
            .put("edition", "AL_BAGHAWI")
            .put("authorOrPublisher", "Test edition")
            .put("sourceName", "Quranpedia.net")
            .put("sourceUrl", "https://quranpedia.net")
            .put("licenseName", "Quranpedia Official Dump Usage Policy")
            .put("licenseUrl", "https://quranpedia.net/api-docs#usage-policy")
            .put("version", version)
            .put("sha256", sha256(aggregateMaterial))
            .put("languageTag", "ar")
            .put("isOptionalDownload", true)
            .put("sourceBookId", 2)
            .put("availableAyahCount", totalAyahs)
            .put("totalAyahCount", 6236)
            .put("surahFiles", surahFiles)
        val license = """
            Quranpedia.net
            https://quranpedia.net
            Quranpedia Official Dump Usage Policy
            https://quranpedia.net/api-docs#usage-policy
            $version
            Source dump built at: 2026-08-10T00:00:00Z
            Official manifest generated at: 2026-08-10T00:00:00Z
            Attribution: Quranpedia.net
        """.trimIndent()

        val archive = File(context.cacheDir, "tafsir-store-test-${System.nanoTime()}.zip")
        ZipOutputStream(FileOutputStream(archive)).use { zip ->
            zip.putNextEntry(ZipEntry("manifest.json"))
            zip.write(manifest.toString().toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("LICENSE.txt"))
            zip.write(license.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            payloads.forEach { (filename, bytes) ->
                zip.putNextEntry(ZipEntry(filename))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
        return archive
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }

    companion object {
        private val AYAH_COUNTS = intArrayOf(
            7,286,200,176,120,165,206,75,129,109,123,111,43,52,99,128,111,110,98,135,
            112,78,118,64,77,227,93,88,69,60,34,30,73,54,45,83,182,88,75,85,54,53,89,
            59,37,35,38,29,18,45,60,49,62,55,78,96,29,22,24,13,14,11,11,18,12,12,30,
            52,52,44,28,28,20,56,40,31,50,40,46,42,29,19,36,25,22,17,19,26,30,20,15,
            21,11,8,8,19,5,8,8,11,11,8,3,9,5,4,7,3,6,3,5,4,5,6
        )
    }
}
