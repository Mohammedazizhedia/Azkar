package ai.bfb.azkar.domain.content

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AdhkarXlsxImporterTest {
    @Test fun importsFirstWorksheetAndPreservesArabicCells() {
        val shared = listOf("titleAr", "bodyAr", "group", "target", "reference", "virtue", "ذكر الصباح", "سُبْحَانَ اللَّهِ، وَبِحَمْدِهِ", "أذكار الصباح", "33", "مرجع", "فضل")
        val xml = sharedStrings(shared)
        val rows = listOf(
            listOf(0, 1, 2, 3, 4, 5),
            listOf(6, 7, 8, 9, 10, 11)
        )
        val bytes = workbook(xml, worksheet(rows))
        val imported = AdhkarXlsxImporter.importDraft(bytes, "xlsx-batch")
        assertEquals(BatchStatus.DRAFT, imported.batch.status)
        assertEquals("ذكر الصباح", imported.dhikr.single().titleAr)
        assertEquals("سُبْحَانَ اللَّهِ، وَبِحَمْدِهِ", imported.dhikr.single().bodyAr)
        assertEquals(DhikrCollection.MORNING, imported.placements.single().collection)
        assertEquals(33, imported.placements.single().repetition.defaultCount)
    }

    @Test fun rejectsFormulaCellsAndUnsafeZipPaths() {
        val formulaSheet = """<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData><row r="1"><c r="A1" t="inlineStr"><is><t>titleAr</t></is></c></row><row r="2"><c r="A2"><f>1+1</f><v>2</v></c></row></sheetData></worksheet>"""
        assertThrows(IllegalArgumentException::class.java) {
            AdhkarXlsxImporter.importDraft(workbook(null, formulaSheet), "formula-batch")
        }
        assertThrows(IllegalArgumentException::class.java) {
            AdhkarXlsxImporter.importDraft(workbook(null, "<x/>", "../evil.txt" to "no"), "unsafe-batch")
        }
    }

    @Test fun rejectsWorksheetRelationshipTraversalAndExternalTargets() {
        val simpleSheet = """<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData><row r="1"><c r="A1" t="inlineStr"><is><t>titleAr</t></is></c></row><row r="2"><c r="A2" t="inlineStr"><is><t>ذكر</t></is></c></row></sheetData></worksheet>"""
        assertThrows(IllegalArgumentException::class.java) {
            AdhkarXlsxImporter.importDraft(workbook(null, simpleSheet, worksheetTarget = "worksheets/../../evil.xml"), "traversal-batch")
        }
        assertThrows(IllegalArgumentException::class.java) {
            AdhkarXlsxImporter.importDraft(workbook(null, simpleSheet, worksheetTarget = "https://example.com/sheet.xml", externalTarget = true), "external-batch")
        }
    }

    @Test fun enforcesArchiveSizeLimit() {
        assertThrows(IllegalArgumentException::class.java) {
            AdhkarXlsxImporter.importDraft(ByteArray(10 * 1024 * 1024 + 1), "large-batch")
        }
    }

    private fun workbook(
        sharedStringsXml: String?,
        sheetXml: String,
        extra: Pair<String, String>? = null,
        worksheetTarget: String = "worksheets/sheet1.xml",
        externalTarget: Boolean = false
    ): ByteArray {
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            zip.put("xl/workbook.xml", """<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="Sheet1" sheetId="1" r:id="rId1"/></sheets></workbook>""")
            val targetMode = if (externalTarget) """ TargetMode="External"""" else ""
            zip.put("xl/_rels/workbook.xml.rels", """<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Target="$worksheetTarget" Type="worksheet"$targetMode/></Relationships>""")
            if (sharedStringsXml != null) zip.put("xl/sharedStrings.xml", sharedStringsXml)
            zip.put("xl/worksheets/sheet1.xml", sheetXml)
            if (extra != null) zip.put(extra.first, extra.second)
        }
        return output.toByteArray()
    }

    private fun sharedStrings(values: List<String>): String = buildString {
        append("""<sst xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
        values.forEach { append("<si><t>").append(xmlEscape(it)).append("</t></si>") }
        append("</sst>")
    }

    private fun worksheet(rows: List<List<Int>>): String = buildString {
        append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>""")
        rows.forEachIndexed { rowIndex, row ->
            append("<row r=\"${rowIndex + 1}\">")
            row.forEachIndexed { column, sharedIndex ->
                val letter = ('A'.code + column).toChar()
                append("<c r=\"$letter${rowIndex + 1}\" t=\"s\"><v>$sharedIndex</v></c>")
            }
            append("</row>")
        }
        append("</sheetData></worksheet>")
    }

    private fun ZipOutputStream.put(name: String, value: String) {
        putNextEntry(ZipEntry(name))
        write(value.toByteArray(Charsets.UTF_8))
        closeEntry()
    }

    private fun xmlEscape(value: String) = value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
}
