package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DhikrTextPresentationTest {
    @Test
    fun parsesQuranAyahBracesAndSurahReference() {
        val result = presentDhikrText("{وَبَيْنَهُمَا حِجَابٌ ۚ وَعَلَى الْأَعْرَافِ رِجَالٌ يَعْرِفُونَ كُلًّا بِسِيمَاهُمْ ۚ (46)} [الأعراف : 46]")

        assertTrue(result.isQuranic)
        assertEquals("وَبَيْنَهُمَا حِجَابٌ ۚ وَعَلَى الْأَعْرَافِ رِجَالٌ يَعْرِفُونَ كُلًّا بِسِيمَاهُمْ ۚ (46)", result.contentText)
        assertEquals("وَبَيْنَهُمَا حِجَابٌ ۚ وَعَلَى الْأَعْرَافِ رِجَالٌ يَعْرِفُونَ كُلًّا بِسِيمَاهُمْ ۚ (46)", result.displayContent)
        assertEquals("الأعراف", result.surahName)
        assertEquals("46", result.ayahReference)
        assertEquals("السورة: الأعراف • الآية/الآيات: 46", result.referenceLabel)
    }

    @Test
    fun separatesBasmalaFromSurahBodyAndKeepsItCenteredAsItsOwnElement() {
        val result = presentDhikrText("{بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ قُلْ هُوَ اللَّهُ أَحَدٌ} [الإخلاص : 1-4]")

        assertEquals("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", result.basmala)
        assertEquals("قُلْ هُوَ اللَّهُ أَحَدٌ", result.contentText)
        assertEquals("قُلْ هُوَ اللَّهُ أَحَدٌ", result.displayContent)
        assertEquals("الإخلاص", result.surahName)
        assertEquals("1-4", result.ayahReference)
    }

    @Test
    fun removesOnlyPresentationBracesFromAlFalaqAndAnNasWhileKeepingVerseNumbers() {
        val alFalaq = presentDhikrText(
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\n{قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ (1) مِن شَرِّ مَا خَلَقَ (2)} [الفلق : 1-5]"
        )
        val anNas = presentDhikrText(
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\n{قُلْ أَعُوذُ بِرَبِّ النَّاسِ (1) مَلِكِ النَّاسِ (2)} [الناس : 1-6]"
        )

        assertTrue(alFalaq.isQuranic)
        assertTrue(anNas.isQuranic)
        assertEquals("قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ (1) مِن شَرِّ مَا خَلَقَ (2)", alFalaq.displayContent)
        assertEquals("قُلْ أَعُوذُ بِرَبِّ النَّاسِ (1) مَلِكِ النَّاسِ (2)", anNas.displayContent)
        assertFalse(alFalaq.displayContent.startsWith("{"))
        assertFalse(alFalaq.displayContent.endsWith("}"))
        assertFalse(anNas.displayContent.startsWith("{"))
        assertFalse(anNas.displayContent.endsWith("}"))
        assertEquals("الفلق", alFalaq.surahName)
        assertEquals("الناس", anNas.surahName)
        assertEquals("1-5", alFalaq.ayahReference)
        assertEquals("1-6", anNas.ayahReference)
    }

    @Test
    fun preservesLiteralBracesAfterBasmalaWhenThereIsNoQuranReference() {
        val result = presentDhikrText("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\n{نص تجريبي}")

        assertEquals("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", result.basmala)
        assertEquals("{نص تجريبي}", result.displayContent)
    }

    @Test
    fun preservesLiteralBracesAfterBasmalaWhenReferenceIsNotASurahAyahReference() {
        val result = presentDhikrText("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\\n{نص تجريبي} [مرجع خارجي]")

        assertEquals("{نص تجريبي}", result.displayContent)
        assertEquals(null, result.surahName)
        assertEquals(null, result.ayahReference)
    }

    @Test
    fun leavesOrdinaryDhikrTextUnwrapped() {
        val result = presentDhikrText("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ")

        assertFalse(result.isQuranic)
        assertEquals("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", result.displayContent)
        assertEquals(null, result.referenceLabel)
    }
}
