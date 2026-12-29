package ai.bfb.azkar.data.quranws

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranWsOrnamentsRepositoryTest {
    @Test
    fun missingOptionalOrnamentsRemainAbsentWithoutNetworkAccess() {
        val root = createTempDir(prefix = "quran-ornaments-")
        try {
            val repository = QuranWsOrnamentsRepository(root)

            assertNull(repository.readInstalledBytes())
            assertFalse(repository.isInstalled())
            assertFalse(File(root, "ornaments-data-v0.7.0/ornaments.qvo").exists())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun invalidCachedOrnamentsAreRejectedAndRemoved() {
        val root = createTempDir(prefix = "quran-ornaments-")
        try {
            val directory = File(root, "ornaments-data-v0.7.0").apply { mkdirs() }
            val cached = File(directory, "ornaments.qvo").apply { writeBytes(byteArrayOf(1, 2, 3)) }
            val repository = QuranWsOrnamentsRepository(root)

            assertNull(repository.readInstalledBytes())
            assertFalse(repository.isInstalled())
            assertTrue(!cached.exists())
        } finally {
            root.deleteRecursively()
        }
    }
}
