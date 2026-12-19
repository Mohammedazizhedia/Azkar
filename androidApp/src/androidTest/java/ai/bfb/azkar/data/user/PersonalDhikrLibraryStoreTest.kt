package ai.bfb.azkar.data.user

import ai.bfb.azkar.domain.personal.PersonalDhikrLibrary
import ai.bfb.azkar.domain.personal.PersonalDhikrRecord
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import java.io.File
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalDhikrLibraryStoreTest {
    private fun testFile(): File {
        val context = ApplicationProvider.getApplicationContext<Context>()
        return File(context.cacheDir, "personal-dhikr-${UUID.randomUUID()}/library.json")
    }

    @Test fun roundTripsPersonalDhikrAcrossStoreInstances() {
        val file = testFile()
        try {
            val record = PersonalDhikrRecord(
                id = "personal:test", title = "ذكر شخصي", text = "سُبْحَانَ اللَّهِ",
                defaultRepetitionCount = 33, createdAtEpochMillis = 100, updatedAtEpochMillis = 100
            )
            PersonalDhikrLibraryStore(file).save(PersonalDhikrLibrary(listOf(record)))
            assertEquals(listOf(record), PersonalDhikrLibraryStore(file).load().records)
        } finally {
            deleteTestFiles(file)
        }
    }

    @Test fun corruptPayloadIsNotReplacedBySave() {
        val file = testFile()
        try {
            file.parentFile?.mkdirs()
            val corrupt = "{not-json".toByteArray()
            file.writeBytes(corrupt)
            assertThrows(Exception::class.java) {
                PersonalDhikrLibraryStore(file).save(PersonalDhikrLibrary(emptyList()))
            }
            assertArrayEquals(corrupt, file.readBytes())
        } finally {
            deleteTestFiles(file)
        }
    }


    @Test fun unknownSchemaIsNotOverwritten() {
        val file = testFile()
        try {
            file.parentFile?.mkdirs()
            val future = """{"schemaVersion":88,"records":[]}""".toByteArray()
            file.writeBytes(future)
            assertThrows(Exception::class.java) {
                PersonalDhikrLibraryStore(file).save(PersonalDhikrLibrary(emptyList()))
            }
            assertArrayEquals(future, file.readBytes())
        } finally { deleteTestFiles(file) }
    }

    @Test fun missingFileLoadsAsEmptyLibrary() {
        val file = testFile()
        try { assertTrue(PersonalDhikrLibraryStore(file).load().records.isEmpty()) }
        finally { deleteTestFiles(file) }
    }

    private fun deleteTestFiles(file: File) {
        file.delete()
        File(file.path + ".bak").delete()
        File(file.path + ".new").delete()
        file.parentFile?.deleteRecursively()
    }
}
