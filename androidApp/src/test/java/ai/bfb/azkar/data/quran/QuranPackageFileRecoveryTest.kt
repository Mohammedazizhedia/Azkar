package ai.bfb.azkar.data.quran

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class QuranPackageFileRecoveryTest {
    private fun withDirectory(block: (File, File) -> Unit) {
        val directory = Files.createTempDirectory("quran-package-recovery").toFile()
        try {
            block(File(directory, "active.zip"), File(directory, "active.zip.bak"))
        } finally {
            directory.deleteRecursively()
        }
    }

    private fun write(file: File, value: String) {
        file.parentFile?.mkdirs()
        file.writeText(value)
    }

    private val valid: (File) -> Boolean = { it.readText() == "valid-package" }

    @Test fun restoresBackupWhenActiveFileIsMissing() = withDirectory { active, backup ->
        write(backup, "valid-package")
        assertNotNull(QuranPackageFileRecovery.recover(active, backup, valid))
        assertEquals("valid-package", active.readText())
        assertEquals(false, backup.exists())
    }

    @Test fun restoresVerifiedBackupWithoutPromotingStagingWhenBothExist() = withDirectory { active, backup ->
        write(backup, "valid-package")
        val staging = File(active.parentFile, "active.zip.tmp")
        write(staging, "new-unverified-package")
        assertNotNull(QuranPackageFileRecovery.recover(active, backup, valid))
        assertEquals("valid-package", active.readText())
        assertEquals("new-unverified-package", staging.readText())
    }

    @Test fun keepsVerifiedActiveAndRemovesStaleBackup() = withDirectory { active, backup ->
        write(active, "valid-package")
        write(backup, "older-package")
        assertEquals(active, QuranPackageFileRecovery.recover(active, backup, valid))
        assertEquals("valid-package", active.readText())
        assertEquals(false, backup.exists())
    }

    @Test fun quarantinesCorruptActiveAndRestoresVerifiedBackup() = withDirectory { active, backup ->
        write(active, "truncated")
        write(backup, "valid-package")
        assertNotNull(QuranPackageFileRecovery.recover(active, backup, valid))
        assertEquals("valid-package", active.readText())
        assertEquals("truncated", File(active.parentFile, "active.zip.corrupt").readText())
    }

    @Test fun doesNotPromoteStagingOrDiscardEvidenceWhenBothCandidatesAreInvalid() = withDirectory { active, backup ->
        write(active, "truncated-active")
        write(backup, "truncated-backup")
        val staging = File(active.parentFile, "active.zip.tmp")
        write(staging, "valid-package")
        assertNull(QuranPackageFileRecovery.recover(active, backup, valid))
        assertEquals("truncated-active", active.readText())
        assertEquals("truncated-backup", backup.readText())
        assertEquals("valid-package", staging.readText())
    }
}
