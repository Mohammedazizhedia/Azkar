package ai.bfb.azkar.data.quranws

import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorOutputStream
import org.json.JSONObject
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

class QuranWsMadinahPagesInstallerTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun installsOnlyAfterOuterAndEveryInternalDigestPass() {
        val archive = createValidArchive()
        val output = File(temp.root, "installed/pages")
        val archiveHash = sha256(archive)
        val installed = QuranWsMadinahPagesInstaller(
            output,
            expectedReleaseSizeBytes = archive.length(),
            expectedReleaseSha256 = archiveHash
        ).install(archive, archive.length(), archiveHash)
        assertTrue(File(installed, "001.qvp").isFile)
        assertTrue(File(installed, "604.qvp").isFile)
        assertTrue(File(installed, "604.words.json").isFile)
        assertTrue(File(installed, "001.qvl").isFile)
        assertTrue(QuranWsPageStore(installed).readLetterLayerBytes(1).isNotEmpty())
        assertTrue(File(installed, "VERSION.json").isFile)
        assertTrue(File(installed, "NOTICE.txt").isFile)
    }

    @Test
    fun rejectsQvpAndQvlPayloadChangesAfterInstallation() {
        val archive = createValidArchive()
        val output = File(temp.root, "installed/pages")
        val hash = sha256(archive)
        val installed = QuranWsMadinahPagesInstaller(
            output,
            expectedReleaseSizeBytes = archive.length(),
            expectedReleaseSha256 = hash
        ).install(archive, archive.length(), hash)
        val store = QuranWsPageStore(installed)

        val pageFile = File(installed, "001.qvp")
        val originalPage = pageFile.readBytes()
        pageFile.writeBytes(originalPage.copyOf().also {
            it[it.lastIndex] = (it.last().toInt() xor 1).toByte()
        })
        assertThrows(IllegalArgumentException::class.java) { store.readPageBytes(1) }
        pageFile.writeBytes(originalPage)

        val letterFile = File(installed, "001.qvl")
        val originalLetter = letterFile.readBytes()
        letterFile.writeBytes(originalLetter.copyOf().also {
            it[it.lastIndex] = (it.last().toInt() xor 1).toByte()
        })
        assertThrows(IllegalArgumentException::class.java) { store.readLetterLayerBytes(1) }
    }

    @Test
    fun restoresVerifiedBackupWhenProcessStoppedAfterMovingActiveDirectory() {
        val archive = createValidArchive()
        val output = File(temp.root, "installed/pages")
        val hash = sha256(archive)
        val installer = QuranWsMadinahPagesInstaller(
            output,
            expectedReleaseSizeBytes = archive.length(),
            expectedReleaseSha256 = hash
        )
        installer.install(archive, archive.length(), hash)

        val backup = File(output.parentFile, ".${output.name}.backup-interrupted")
        assertTrue(output.renameTo(backup))
        val staging = File(output.parentFile, ".${output.name}.staging-interrupted")
        assertTrue(staging.mkdir())
        File(staging, "partial.bin").writeText("incomplete")

        val recoveredPage = QuranWsPageStore(output).readPageBytes(1)

        assertTrue(recoveredPage.isNotEmpty())
        assertTrue(File(output, "001.qvp").isFile)
        assertFalse(backup.exists())
        assertFalse(staging.exists())
    }

    @Test
    fun keepsVerifiedActiveAndRemovesStaleBackupDirectory() {
        val archive = createValidArchive()
        val output = File(temp.root, "installed/pages")
        val hash = sha256(archive)
        val installer = QuranWsMadinahPagesInstaller(
            output,
            expectedReleaseSizeBytes = archive.length(),
            expectedReleaseSha256 = hash
        )
        installer.install(archive, archive.length(), hash)
        val backup = File(output.parentFile, ".${output.name}.backup-stale")
        assertTrue(output.copyRecursively(backup))

        installer.recoverInterruptedInstall()

        assertTrue(File(output, "604.qvp").isFile)
        assertFalse(backup.exists())
    }

    @Test
    fun quarantinesCorruptActiveDirectoryAndRestoresVerifiedBackup() {
        val archive = createValidArchive()
        val output = File(temp.root, "installed/pages")
        val hash = sha256(archive)
        val installer = QuranWsMadinahPagesInstaller(
            output,
            expectedReleaseSizeBytes = archive.length(),
            expectedReleaseSha256 = hash
        )
        installer.install(archive, archive.length(), hash)
        val backup = File(output.parentFile, ".${output.name}.backup-valid")
        assertTrue(output.renameTo(backup))
        assertTrue(output.mkdirs())
        File(output, "broken.bin").writeText("corrupt")

        installer.recoverInterruptedInstall()

        assertTrue(File(output, "001.qvp").isFile)
        assertTrue(output.parentFile.listFiles().orEmpty().any {
            it.name.startsWith(".${output.name}.corrupt-") && it.isDirectory
        })
    }

    @Test
    fun concurrentReadersShareOneSafeRecoveryOperation() {
        val archive = createValidArchive()
        val output = File(temp.root, "installed/pages")
        val hash = sha256(archive)
        val installer = QuranWsMadinahPagesInstaller(
            output,
            expectedReleaseSizeBytes = archive.length(),
            expectedReleaseSha256 = hash
        )
        installer.install(archive, archive.length(), hash)
        val backup = File(output.parentFile, ".${output.name}.backup-concurrent")
        assertTrue(output.renameTo(backup))

        val failures = java.util.Collections.synchronizedList(mutableListOf<Throwable>())
        val readers = (1..2).map {
            Thread {
                try {
                    QuranWsPageStore(output).readPageBytes(1)
                } catch (failure: Throwable) {
                    failures.add(failure)
                }
            }
        }
        readers.forEach { it.start() }
        readers.forEach { it.join() }

        assertTrue(failures.isEmpty())
        assertTrue(File(output, "001.qvp").isFile)
        assertFalse(backup.exists())
    }

    @Test
    fun pageReaderWaitsForPackageReplacementLock() {
        val archive = createValidArchive()
        val output = File(temp.root, "installed/pages")
        val hash = sha256(archive)
        val installer = QuranWsMadinahPagesInstaller(
            output,
            expectedReleaseSizeBytes = archive.length(),
            expectedReleaseSha256 = hash
        )
        installer.install(archive, archive.length(), hash)
        val lockHeld = java.util.concurrent.CountDownLatch(1)
        val releaseLock = java.util.concurrent.CountDownLatch(1)
        val readerStarted = java.util.concurrent.CountDownLatch(1)
        val readerFinished = java.util.concurrent.CountDownLatch(1)
        val failures = java.util.Collections.synchronizedList(mutableListOf<Throwable>())

        val lockOwner = Thread {
            installer.withPackageLock {
                lockHeld.countDown()
                check(releaseLock.await(5, java.util.concurrent.TimeUnit.SECONDS))
            }
        }
        val reader = Thread {
            try {
                readerStarted.countDown()
                assertTrue(QuranWsPageStore(output).readPageBytes(1).isNotEmpty())
            } catch (failure: Throwable) {
                failures.add(failure)
            } finally {
                readerFinished.countDown()
            }
        }

        lockOwner.start()
        assertTrue(lockHeld.await(5, java.util.concurrent.TimeUnit.SECONDS))
        reader.start()
        assertTrue(readerStarted.await(5, java.util.concurrent.TimeUnit.SECONDS))
        assertFalse("Reader must wait while package replacement lock is held", readerFinished.await(
            150, java.util.concurrent.TimeUnit.MILLISECONDS
        ))
        releaseLock.countDown()
        lockOwner.join(5_000)
        reader.join(5_000)

        assertFalse("Lock owner did not finish", lockOwner.isAlive)
        assertFalse("Reader did not finish after lock release", reader.isAlive)
        assertTrue("Reader failed: $failures", failures.isEmpty())
    }

    @Test
    fun concurrentInstallersSerializePackageReplacementAcrossInstances() {
        val archive = createValidArchive()
        val output = File(temp.root, "installed/pages")
        val hash = sha256(archive)
        val installers = (1..2).map {
            QuranWsMadinahPagesInstaller(
                output,
                expectedReleaseSizeBytes = archive.length(),
                expectedReleaseSha256 = hash
            )
        }
        val start = java.util.concurrent.CountDownLatch(1)
        val failures = java.util.Collections.synchronizedList(mutableListOf<Throwable>())
        val workers = installers.map { installer ->
            Thread {
                try {
                    start.await()
                    installer.install(archive, archive.length(), hash)
                } catch (failure: Throwable) {
                    failures.add(failure)
                }
            }
        }

        workers.forEach { it.start() }
        start.countDown()
        workers.forEach { it.join() }

        assertTrue("Concurrent package installation failed: $failures", failures.isEmpty())
        assertTrue(QuranWsPageStore(output).readPageBytes(1).isNotEmpty())
        assertTrue(QuranWsPageStore(output).readPageBytes(604).isNotEmpty())
        assertFalse(output.parentFile.listFiles().orEmpty().any {
            it.name.startsWith(".${output.name}.staging-") ||
                it.name.startsWith(".${output.name}.backup-")
        })
    }

    @Test
    fun doesNotPromoteStagingWhenOnlyInvalidBackupExists() {
        val output = File(temp.root, "installed/pages")
        assertTrue(output.parentFile.mkdirs())
        val backup = File(output.parentFile, ".${output.name}.backup-invalid")
        assertTrue(backup.mkdir())
        File(backup, "broken.bin").writeText("invalid")
        val staging = File(output.parentFile, ".${output.name}.staging-unverified")
        assertTrue(staging.mkdir())
        File(staging, "001.qvp").writeText("looks-like-a-page-but-is-not-a-verified-package")

        QuranWsMadinahPagesInstaller(output).recoverInterruptedInstall()

        assertFalse(output.exists())
        assertTrue(backup.exists())
        assertTrue(staging.exists())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsArchiveWithWrongPublisherDigestBeforeExtraction() {
        val archive = createValidArchive()
        val archiveHash = sha256(archive)
        QuranWsMadinahPagesInstaller(
            File(temp.root, "pages"),
            expectedReleaseSizeBytes = archive.length(),
            expectedReleaseSha256 = archiveHash
        ).install(archive, archive.length(), "0".repeat(64))
    }

    private fun createValidArchive(): File {
        val payload = linkedMapOf<String, ByteArray>()
        for (page in 1..604) {
            val header = ByteBuffer.allocate(64).order(ByteOrder.LITTLE_ENDIAN)
                .put(byteArrayOf(81, 86, 80, 49))
                .apply { position(4); putShort(1); position(8); putShort(page.toShort()) }
                .array()
            payload["%03d.qvp".format(page)] = header
            payload["%03d.words.json".format(page)] = "{}".toByteArray()
            val letterHeader = ByteBuffer.allocate(72).order(ByteOrder.LITTLE_ENDIAN)
                .put(byteArrayOf(81, 86, 76, 49))
                .apply { position(4); putShort(1); position(8); putShort(page.toShort()) }
                .array()
            payload["%03d.qvl".format(page)] = letterHeader
        }
        for (surah in 1..114) {
            payload["surah-names/qvp/%03d.qvp".format(surah)] = byteArrayOf(1)
            payload["surah-names/svg/%03d.svg".format(surah)] = "<svg/>".toByteArray()
        }
        payload["surah-names/qvp/all.qvp"] = byteArrayOf(1)
        payload["surah-names/svg/all.svg"] = "<svg/>".toByteArray()
        payload["surah-names/surah-names.woff2"] = byteArrayOf(1)
        payload["surah-names/surah-names.css"] = "/* test */".toByteArray()
        payload["surah-names/map.json"] = "{}".toByteArray()
        payload["atlas.qva"] = byteArrayOf(1)
        payload["atlas.json"] = "{}".toByteArray()

        val fileDigests = JSONObject()
        payload.forEach { (name, bytes) -> fileDigests.put(name, sha256(bytes)) }
        val manifest = JSONObject()
            .put("name", "quran-engine-pages-hafs-kfgqpc")
            .put("format_version", 1)
            .put("pages", 604)
            .put("surah_names", 114)
            .put("files", fileDigests)
        val all = linkedMapOf<String, ByteArray>()
        all["VERSION.json"] = manifest.toString().toByteArray()
        all["NOTICE.txt"] = "Quran.ws test notice".toByteArray()
        all.putAll(payload)

        val archive = File(temp.root, "pages.tar.gz")
        GzipCompressorOutputStream(FileOutputStream(archive)).use { gzip ->
            TarArchiveOutputStream(gzip).use { tar ->
                val root = TarArchiveEntry("quran-engine-pages-hafs-kfgqpc/")
                root.mode = 493
                tar.putArchiveEntry(root)
                tar.closeArchiveEntry()
                all.forEach { (name, bytes) ->
                    val entry = TarArchiveEntry("quran-engine-pages-hafs-kfgqpc/$name")
                    entry.size = bytes.size.toLong()
                    tar.putArchiveEntry(entry)
                    tar.write(bytes)
                    tar.closeArchiveEntry()
                }
                tar.finish()
            }
        }
        return archive
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }
}
