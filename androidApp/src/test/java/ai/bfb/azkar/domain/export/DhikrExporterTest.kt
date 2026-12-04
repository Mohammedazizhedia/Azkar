package ai.bfb.azkar.domain.export

import ai.bfb.azkar.domain.content.BatchStatus
import ai.bfb.azkar.domain.content.ContentPackageJsonCodec
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class DhikrExporterTest {
    private val sample = DhikrExportRecord(
        id = "morning-1",
        groupName = "أذكار الصباح",
        title = "ذكر تجريبي",
        text = "سُبْحَانَ اللَّهِ & <test>",
        reference = "مرجع \"موثق\"",
        virtue = "فضل",
        target = 3,
        note = "ملاحظة،"
    )

    @Test fun preservesArabicAndEscapesJson() {
        val json = DhikrExporter.export(listOf(sample), DhikrExportFormat.JSON)
        assertTrue(json.contains("سُبْحَانَ اللَّهِ"))
        assertTrue(json.contains("\\\"موثق\\\""))
        assertTrue(ContentPackageJsonCodec.decode(json).batch.status == BatchStatus.DRAFT)
        assertFalse(json.contains("ملاحظة،"))
    }

    @Test fun csvQuotesCommasAndQuotes() {
        val csv = DhikrExporter.export(listOf(sample), DhikrExportFormat.CSV)
        assertTrue(csv.contains("\"ملاحظة،\""))
        assertTrue(csv.contains("\"مرجع \"\"موثق\"\"\""))
    }

    @Test fun csvNeutralizesSpreadsheetFormulaCells() {
        val risky = sample.copy(title = "=HYPERLINK(\"https://bad\",\"click\")")
        val csv = DhikrExporter.export(listOf(risky), DhikrExportFormat.CSV)
        assertTrue(csv.contains("'=HYPERLINK"))
        assertTrue(csv.startsWith("\uFEFF"))
    }

    @Test fun htmlEscapesUserText() {
        val html = DhikrExporter.export(listOf(sample), DhikrExportFormat.HTML)
        assertTrue(html.contains("&amp; &lt;test&gt;"))
        assertTrue(html.contains("dir=\"rtl\""))
    }

    @Test fun rejectsEmptySelection() {
        assertThrows(IllegalArgumentException::class.java) {
            DhikrExporter.export(emptyList(), DhikrExportFormat.JSON)
        }
    }
}
