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
        val recitationCode = "store-test/r1"
        val surah = 2
        try {
            val partial = store.partialFileFor(recitationCode, surah)
            partial.parentFile?.mkdirs()
            partial.writeBytes(byteArrayOf(0x49, 0x44, 0x33) + ByteArray(16 * 1024))

            val audio = store.promotePartial(recitationCode, surah)
            assertTrue(audio.isFile)
            assertTrue(store.hasAudioFile(recitationCode, surah))
            assertFalse(store.isDownloaded(recitationCode, surah))

            val completeTiming = JSONObject().put("data", JSONObject().put("ayahs", JSONArray().apply {
                for (ayah in 1..286) {
                    put(JSONArray().put(ayah).put((ayah - 1) * 18_750).put(ayah * 18_750))
                }
            })).toString().toByteArray()
            store.saveTimingData(recitationCode, surah, completeTiming)

            assertTrue(store.hasCompleteTimingData(recitationCode, surah))
            assertTrue(store.isDownloaded(recitationCode, surah))
            assertEquals(18750, store.ayahStartMillis(recitationCode, surah, 2))
            assertEquals(setOf(surah), store.downloadedSurahs(recitationCode))
            assertTrue(store.totalBytes(recitationCode) > 0)
        } finally {
            store.delete(recitationCode, surah)
        }

        assertFalse(store.hasAudioFile(recitationCode, surah))
        assertEquals(null, store.ayahStartMillis(recitationCode, surah, 2))
    }

    @Test
    fun deleteRemovesAudioTimingPartialAndRecoveryFiles() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = QuranRecitationLibraryStore(context)
        val recitationCode = "store-test/r2"
        val surah = 3
        val audio = store.fileFor(recitationCode, surah)
        val partial = store.partialFileFor(recitationCode, surah)
        val timing = store.timingFileFor(recitationCode, surah)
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
            assertTrue(store.delete(recitationCode, surah))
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
                "store-test/r4",
                2,
                """{"data":{"ayahs":[[1,0,18000],[2,18000,36000]]}}""".toByteArray()
            )
        }
    }

    @Test
    fun rejectsDuplicateAndOutOfOrderTimingRecords() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = QuranRecitationLibraryStore(context)
        val recitationCode = "store-test/r3"
        val surah = 3
        try {
            org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
                store.saveTimingData(
                    recitationCode,
                    surah,
                    """{"data":{"ayahs":[[1,0,10],[1,10,20]]}}""".toByteArray()
                )
            }
            org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
                store.saveTimingData(
                    recitationCode,
                    surah,
                    """{"data":{"ayahs":[[1,100,150],[2,50,100]]}}""".toByteArray()
                )
            }
        } finally {
            store.delete(recitationCode, surah)
        }
    }
}
