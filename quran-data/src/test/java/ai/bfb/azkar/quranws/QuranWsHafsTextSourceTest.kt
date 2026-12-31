package ai.bfb.azkar.quranws

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.json.JSONObject
import org.junit.Test
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream
import java.io.FileInputStream
import java.io.File

class QuranWsHafsTextSourceTest {
    @Test
    fun firstAndLastMushafPagesAreAvailable() {
        assertTrue(QuranWsHafsTextSource.pageText(1).isNotBlank())
        assertTrue(QuranWsHafsTextSource.pageText(604).isNotBlank())
    }

    @Test
    fun madinahPageMetadataUsesTheExistingPrintedPageMap() {
        assertEquals("الفاتحة", QuranWsHafsTextSource.surahArabicName(1))
        assertEquals(1, QuranWsHafsTextSource.surahNumberForPage(1))
        assertEquals(2, QuranWsHafsTextSource.surahNumberForPage(2))
        assertEquals(3, QuranWsHafsTextSource.surahNumberForPage(50))
        assertEquals(114, QuranWsHafsTextSource.surahNumberForPage(604))
        assertEquals("الناس", QuranWsHafsTextSource.surahArabicName(114))
        assertEquals(1, QuranWsHafsTextSource.juzNumberForPage(1))
        assertEquals(2, QuranWsHafsTextSource.juzNumberForPage(22))
        assertEquals(30, QuranWsHafsTextSource.juzNumberForPage(582))
        assertEquals(1, QuranWsHafsTextSource.surahStartPage(1))
        assertEquals(50, QuranWsHafsTextSource.surahStartPage(3))
        assertEquals(604, QuranWsHafsTextSource.surahStartPage(114))
        assertEquals(1, QuranWsHafsTextSource.juzStartPage(1))
        assertEquals(582, QuranWsHafsTextSource.juzStartPage(30))
    }

    @Test
    fun everyMadinahSurahAndJuzStartPageRoundTripsToItsNumber() {
        val surahStartPages = (1..QuranWsHafsTextSource.SURAH_COUNT)
            .groupBy(QuranWsHafsTextSource::surahStartPage)
        for ((page, surahsStartingOnPage) in surahStartPages) {
            // Several short surahs share a printed page; the page header identifies
            // the last surah whose opening appears on that page.
            assertEquals(
                "Surah start page $page",
                surahsStartingOnPage.maxOrNull(),
                QuranWsHafsTextSource.surahNumberForPage(page)
            )
        }
        for (juz in 1..30) {
            assertEquals(
                "Juz $juz start page",
                juz,
                QuranWsHafsTextSource.juzNumberForPage(QuranWsHafsTextSource.juzStartPage(juz))
            )
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidSurahForMadinahHeader() {
        QuranWsHafsTextSource.surahArabicName(115)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidPageForMadinahHeader() {
        QuranWsHafsTextSource.juzNumberForPage(605)
    }

    @Test
    fun finalSurahHasSixAyahs() {
        assertEquals(6, QuranWsHafsTextSource.surahAyahCount(114))
    }

    @Test
    fun all604PagesArePresentAndNonEmpty() {
        for (page in 1..QuranWsHafsTextSource.PAGE_COUNT) {
            assertFalse("Page $page is empty", QuranWsHafsTextSource.pageText(page).isBlank())
        }
    }

    @Test
    fun allSurahAyahCountsSumToTheHafsTotal() {
        val total = (1..QuranWsHafsTextSource.SURAH_COUNT)
            .sumOf(QuranWsHafsTextSource::surahAyahCount)
        assertEquals(QuranWsHafsTextSource.AYAH_COUNT, total)
    }

    @Test
    fun nonFatihaSurahOpeningAyahsExcludeTheModelSideBasmalaPrefix() {
        assertFalse(QuranWsHafsTextSource.ayahText(2, 1).contains("بسم"))
        assertFalse(QuranWsHafsTextSource.ayahText(9, 1).contains("بسم"))
    }

    @Test
    fun basmalahAyahIsAvailableFromHafsSource() {
        assertFalse(QuranWsHafsTextSource.ayahText(1, 1).isBlank())
    }

    @Test
    fun qvpWordKeyResolvesThroughAyahLocalIndexToSharedWordNumber() {
        val expected = ws.quran.qurantext.Mushaf.hafs().word(1, 1, 1).number
        assertEquals(expected, QuranWsHafsTextSource.sharedWordNumber("1:1:1"))
    }

    @Test
    fun validatesCompletePageOneSidecarAgainstHafsWordIdentities() {
        val mushaf = ws.quran.qurantext.Mushaf.hafs()
        val sidecar = JSONObject()
        mushaf.page(1).wordList.forEach { word ->
            val ayah = word.ayah ?: return@forEach
            val index = word.index ?: return@forEach
            val key = "${word.surah.number}:${ayah.number}:$index"
            val sharedNumber = mushaf.word(word.surah.number, ayah.number, index).number
            sidecar.put(key, JSONObject().put("rasm_uthmani", word.text).put("w", sharedNumber))
        }
        val mapped = QuranWsHafsTextSource.verifyPageWordSidecar(1, sidecar.toString().toByteArray())
        assertEquals(sidecar.length(), mapped.size)
    }



    @Test(expected = IllegalArgumentException::class)
    fun rejectsPageSidecarWhenSharedWordNumberDisagreesWithHafsIdentity() {
        val mushaf = ws.quran.qurantext.Mushaf.hafs()
        val sidecar = JSONObject()
        var firstKey: String? = null
        var firstNumber = 0
        mushaf.page(1).wordList.forEach { word ->
            val ayah = word.ayah ?: return@forEach
            val index = word.index ?: return@forEach
            val key = "${word.surah.number}:${ayah.number}:$index"
            val sharedNumber = mushaf.word(word.surah.number, ayah.number, index).number
            if (firstKey == null) {
                firstKey = key
                firstNumber = sharedNumber
            }
            sidecar.put(key, JSONObject().put("rasm_uthmani", word.text).put("w", sharedNumber))
        }
        sidecar.getJSONObject(requireNotNull(firstKey)).put("w", firstNumber + 1)
        QuranWsHafsTextSource.verifyPageWordSidecar(1, sidecar.toString().toByteArray())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsPageOneSidecarWhenClaimedAsPageTwo() {
        val mushaf = ws.quran.qurantext.Mushaf.hafs()
        val sidecar = JSONObject()
        mushaf.page(1).wordList.forEach { word ->
            val ayah = word.ayah ?: return@forEach
            val index = word.index ?: return@forEach
            sidecar.put("${word.surah.number}:${ayah.number}:$index", JSONObject().put("rasm_uthmani", word.text))
        }
        QuranWsHafsTextSource.verifyPageWordSidecar(2, sidecar.toString().toByteArray())
    }

    @Test
    fun reconcilesAll604RealReleaseWordSidecarsAgainstHafsPageIdentitiesWhenCiArchiveIsAvailable() {
        val archivePath = System.getenv("AZKAR_QURAN_WS_ARCHIVE") ?: return
        val archiveFile = File(archivePath)
        assertTrue("Verified Quran.ws archive is missing", archiveFile.isFile)
        val verifiedPages = mutableSetOf<Int>()
        TarArchiveInputStream(
            GzipCompressorInputStream(FileInputStream(archiveFile))
        ).use { tar ->
            while (true) {
                val entry = tar.nextTarEntry ?: break
                val name = entry.name.substringAfter("quran-engine-pages-hafs-kfgqpc/", "")
                if (!Regex("[0-9]{3}\\.words\\.json").matches(name)) continue
                val pageNumber = name.substringBefore('.').toInt()
                assertTrue("Duplicate word sidecar for page $pageNumber", verifiedPages.add(pageNumber))
                val sidecarBytes = tar.readBytes()
                val mapped = QuranWsHafsTextSource.verifyPageWordSidecar(pageNumber, sidecarBytes)
                assertEquals("Word identity count mismatch on page $pageNumber",
                    org.json.JSONObject(sidecarBytes.toString(Charsets.UTF_8)).length(), mapped.size)
            }
        }
        assertEquals("All 604 actual Quran.ws word sidecars must reconcile", (1..604).toSet(), verifiedPages)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsMalformedQvpWordKey() {
        QuranWsHafsTextSource.sharedWordNumber("2:255")
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsZeroWordIndexInQvpWordKey() {
        QuranWsHafsTextSource.sharedWordNumber("2:255:0")
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsPageZero() {
        QuranWsHafsTextSource.pageText(0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsPageBeyondMushaf() {
        QuranWsHafsTextSource.pageText(605)
    }
}
