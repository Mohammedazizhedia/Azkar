package ai.bfb.azkar.data.quran

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONArray
import org.json.JSONObject
import android.content.Context
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QuranRecitationLibraryStoreTest {
    @Test
    fun installsAudioAndTimingTogetherForOfflineAyahPlayback() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = QuranRecitationLibraryStore(context)
        val readId = 987654
        val surah = 2
        try {
            val partial = store.partialFileFor(readId, surah)
            partial.parentFile?.mkdirs()
            partial.writeBytes(byteArrayOf(0x49, 0x44, 0x33) + ByteArray(16 * 1024))

            val audio = store.promotePartial(readId, surah)
            assertTrue(audio.isFile)
            assertTrue(store.hasAudioFile(readId, surah))
            assertFalse(store.isDownloaded(readId, surah))

            val completeTiming = JSONObject().put("ayat_timing", JSONArray().apply {
                for (ayah in 1..286) {
                    put(JSONObject().put("ayah", ayah).put("start_time", (ayah - 1) * 18_750))
                }
            }).toString().toByteArray()
            store.saveTimingData(readId, surah, completeTiming)

            assertTrue(store.hasCompleteTimingData(readId, surah))
            assertTrue(store.isDownloaded(readId, surah))
            assertEquals(18750, store.ayahStartMillis(readId, surah, 2))
            assertEquals(setOf(surah), store.downloadedSurahs(readId))
            assertTrue(store.totalBytes(readId) > 0)
        } finally {
            store.delete(readId, surah)
        }

        assertFalse(store.hasAudioFile(readId, surah))
        assertEquals(null, store.ayahStartMillis(readId, surah, 2))
    }

    @Test
    fun deleteRemovesAudioTimingPartialAndRecoveryFiles() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = QuranRecitationLibraryStore(context)
        val readId = 987657
        val surah = 3
        val audio = store.fileFor(readId, surah)
        val partial = store.partialFileFor(readId, surah)
        val timing = store.timingFileFor(readId, surah)
        val files = listOf(
            audio,
            partial,
            File(audio.parentFile, audio.name + ".bak"),
            timing,
            File(timing.parentFile, timing.name + ".part"),
            File(timing.parentFile, timing.name + ".bak")
        )
        try {
            files.forEach { file ->
                file.parentFile?.mkdirs()
                file.writeBytes(byteArrayOf(1, 2, 3))
            }
            assertTrue(store.delete(readId, surah))
            assertTrue(files.none { it.exists() })
        } finally {
            files.forEach { it.delete() }
        }
    }

    @Test
    fun rejectsIncompleteTimingDataInsteadOfMarkingSurahOfflineReady() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = QuranRecitationLibraryStore(context)
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            store.saveTimingData(
                987656,
                2,
                """{"ayat_timing":[{"ayah":1,"start_time":0},{"ayah":2,"start_time":18000}]}""".toByteArray()
            )
        }
    }

    @Test
    fun rejectsDuplicateAndOutOfOrderTimingRecords() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = QuranRecitationLibraryStore(context)
        val readId = 987655
        val surah = 3
        try {
            org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
                store.saveTimingData(
                    readId,
                    surah,
                    """{"ayat_timing":[{"ayah":1,"start_time":0},{"ayah":1,"start_time":10}]}""".toByteArray()
                )
            }
            org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
                store.saveTimingData(
                    readId,
                    surah,
                    """{"ayat_timing":[{"ayah":1,"start_time":100},{"ayah":2,"start_time":50}]}""".toByteArray()
                )
            }
        } finally {
            store.delete(readId, surah)
        }
    }
}
