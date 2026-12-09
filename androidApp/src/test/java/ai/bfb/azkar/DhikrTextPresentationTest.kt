package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DhikrTextPresentationTest {
    @Test
    fun normalizesLegacyQuranBracesToOneCanonicalOrnamentalPair() {
        val result = presentDhikrText("{اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ (255)} [البقرة : 255]")

        assertTrue(result.isQuranic)
        assertEquals("اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ (255)", result.contentText)
        assertEquals("﴿اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ (255)﴾", result.displayContent)
        assertEquals("البقرة", result.surahName)
        assertEquals("255", result.ayahReference)
    }

    @Test
    fun keepsAlreadyCanonicalQuranOrnamentsWithoutDoublingThem() {
        val result = presentDhikrText("﴿قُلْ هُوَ اللَّهُ أَحَدٌ (1)﴾ [الإخلاص : 1-4]")

        assertEquals("قُلْ هُوَ اللَّهُ أَحَدٌ (1)", result.contentText)
        assertEquals("﴿قُلْ هُوَ اللَّهُ أَحَدٌ (1)﴾", result.displayContent)
    }

    @Test
    fun appliesTheSameQuranWrapperToAlFalaqAndAnNas() {
        val alFalaq = presentDhikrText(
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\n{قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ (1) مِن شَرِّ مَا خَلَقَ (2)} [الفلق : 1-5]"
        )
        val anNas = presentDhikrText(
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\n﴿قُلْ أَعُوذُ بِرَبِّ النَّاسِ (1) مَلِكِ النَّاسِ (2)﴾ [الناس : 1-6]"
        )

        assertEquals("﴿قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ (1) مِن شَرِّ مَا خَلَقَ (2)﴾", alFalaq.displayContent)
        assertEquals("﴿قُلْ أَعُوذُ بِرَبِّ النَّاسِ (1) مَلِكِ النَّاسِ (2)﴾", anNas.displayContent)
        assertEquals("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", alFalaq.basmala)
        assertEquals("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", anNas.basmala)
    }

    @Test
    fun keepsBasmalaSeparateAndWrapsTheAyahBodyConsistently() {
        val result = presentDhikrText(
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\n﴿الم (1) ذَٰلِكَ الْكِتَابُ (2)﴾ [البقرة : 1-5]"
        )

        assertEquals("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", result.basmala)
        assertEquals("﴿الم (1) ذَٰلِكَ الْكِتَابُ (2)﴾", result.displayContent)
    }

    @Test
    fun preservesLiteralBracesInOrdinaryDhikr() {
        val result = presentDhikrText("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ {نص توضيحي}")

        assertFalse(result.isQuranic)
        assertEquals("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ {نص توضيحي}", result.displayContent)
    }

    @Test
    fun preservesOuterLiteralBracesWithoutQuranReference() {
        val noReference = presentDhikrText("{اللَّهُمَّ اغْفِرْ لِي}")
        val externalReference = presentDhikrText("{اللَّهُمَّ اغْفِرْ لِي} [مرجع خارجي]")

        assertFalse(noReference.isQuranic)
        assertEquals("{اللَّهُمَّ اغْفِرْ لِي}", noReference.displayContent)
        assertFalse(externalReference.isQuranic)
        assertEquals("{اللَّهُمَّ اغْفِرْ لِي}", externalReference.displayContent)
    }

    @Test
    fun preservesLiteralBracesAfterBasmalaWithoutQuranReference() {
        val noReference = presentDhikrText("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\n{نص تجريبي}")
        val externalReference = presentDhikrText("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\n{نص تجريبي} [مرجع خارجي]")

        assertFalse(noReference.isQuranic)
        assertEquals("{نص تجريبي}", noReference.displayContent)
        assertFalse(externalReference.isQuranic)
        assertEquals("{نص تجريبي}", externalReference.displayContent)
    }

    @Test
    fun doesNotTreatBasmalaAloneAsQuranic() {
        val result = presentDhikrText("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\nاللَّهُمَّ اغْفِرْ لِي")

        assertFalse(result.isQuranic)
        assertEquals("اللَّهُمَّ اغْفِرْ لِي", result.displayContent)
    }
}
