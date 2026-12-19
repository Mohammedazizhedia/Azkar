package ai.bfb.azkar

import ai.bfb.azkar.domain.quran.QuranAyahSharePayload
import ai.bfb.azkar.domain.quran.QuranAyahShareTemplate
import ai.bfb.azkar.domain.quran.QuranTafsirAttribution
import ai.bfb.azkar.domain.quran.QuranTranslationAttribution
import android.content.Context
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.zip.ZipInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QuranAyahShareCardRendererTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun multiAyahRenderingCreatesOneDistinctImagePerAyahInCanonicalOrder() {
        val payloads = listOf(
            payload(surah = 2, ayah = 2),
            payload(surah = 1, ayah = 7),
            payload(surah = 2, ayah = 1)
        )
        val files = QuranAyahShareCardRenderer.renderPages(
            context,
            payloads,
            QuranAyahShareTemplate.MADINAH_CLASSIC
        )
        try {
            assertEquals(3, files.size)
            assertEquals(
                listOf("ayah-1-7-madinah_classic.png", "ayah-2-1-madinah_classic.png", "ayah-2-2-madinah_classic.png"),
                files.map { it.name }
            )
            files.forEach { file ->
                assertTrue(file.isFile && file.length() > 1_024)
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, bounds)
                assertEquals(1080, bounds.outWidth)
                assertTrue(bounds.outHeight >= 1350)
            }
        } finally {
            files.forEach { it.delete() }
        }
    }

    @Test
    fun savingMultipleAyahsCreatesZipContainingEveryRenderedCard() {
        val files = QuranAyahShareCardRenderer.renderPages(
            context,
            listOf(payload(surah = 2, ayah = 2), payload(surah = 1, ayah = 7)),
            QuranAyahShareTemplate.MADINAH_CLASSIC
        )
        val archive = createShareCardsArchive(context, files)
        try {
            val entries = ZipInputStream(archive.inputStream()).use { zip ->
                buildList {
                    while (true) {
                        val entry = zip.nextEntry ?: break
                        val bytes = zip.readBytes()
                        add(entry.name to bytes.size)
                        zip.closeEntry()
                    }
                }
            }
            assertEquals(
                listOf("ayah-card-01.png", "ayah-card-02.png"),
                entries.map { it.first }
            )
            assertTrue(entries.all { it.second > 1_024 })
        } finally {
            files.forEach { it.delete() }
            archive.delete()
        }
    }

    @Test
    fun rendererRejectsSelectionsAboveThirtyAyahCards() {
        val payloads = (1..31).map { ayah -> payload(surah = 2, ayah = ayah) }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            QuranAyahShareCardRenderer.renderPages(
                context,
                payloads,
                QuranAyahShareTemplate.MADINAH_CLASSIC
            )
        }
    }

    @Test
    fun longTafsirAndAttributionExpandCardInsteadOfClippingAtTemplateHeight() {
        val payload = payload(surah = 18, ayah = 10).copy(
            translation = QuranTranslationAttribution(
                text = "A faithful translation sentence. ".repeat(60),
                translatorOrPublisher = "Verified translator",
                edition = "Edition 1",
                sourceUrl = "https://example.org/translation",
                licenseName = "CC BY 4.0",
                licenseUrl = "https://creativecommons.org/licenses/by/4.0/"
            ),
            tafsir = QuranTafsirAttribution(
                text = "شرح موثق للآية مع المحافظة على النص الأصلي. ".repeat(120),
                authorOrPublisher = "محقق معتمد",
                edition = "طبعة موثقة",
                sourceUrl = "https://example.org/tafsir",
                licenseName = "CC BY 4.0",
                licenseUrl = "https://creativecommons.org/licenses/by/4.0/"
            )
        )
        val file = QuranAyahShareCardRenderer.render(
            context,
            payload,
            QuranAyahShareTemplate.MADINAH_CLASSIC
        )
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            assertEquals(1080, bounds.outWidth)
            assertTrue("Expected a taller card for long attributed content.", bounds.outHeight > 1350)
            assertTrue(bounds.outHeight <= 4096)
        } finally {
            file.delete()
        }
    }

    private fun payload(surah: Int, ayah: Int) = QuranAyahSharePayload(
        surahArabicName = if (surah == 1) "الفاتحة" else "البقرة",
        surahNumber = surah,
        ayahNumber = ayah,
        exactArabicText = "نص قرآني اختباري ثابت لا يتم تعديله.",
        quranTextSourceName = "Tanzil",
        quranTextSourceUrl = "https://tanzil.net",
        quranTextLicenseName = "Creative Commons Attribution 3.0",
        quranTextLicenseUrl = "https://creativecommons.org/licenses/by/3.0/"
    )
}
