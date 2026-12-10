package ai.bfb.azkar.domain.content

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AdhkarXlsxImporterTest {
    @Test fun importsFirstWorksheetAndPreservesArabicCells() {
        val shared = listOf("titleAr", "bodyAr", "group", "target", "reference", "virtue", "hadithGrade", "ذكر الصباح", "سُبْحَانَ اللَّهِ، وَبِحَمْدِهِ", "أذكار الصباح", "33", "مرجع", "فضل", "موثوق")
        val xml = sharedStrings(shared)
        val rows = listOf(
            listOf(0, 1, 2, 3, 4, 5, 6),
            listOf(7, 8, 9, 10, 11, 12, 13)
        )
        val bytes = workbook(xml, worksheet(rows))
        val imported = AdhkarXlsxImporter.importDraft(bytes, "xlsx-batch")
        assertEquals(BatchStatus.DRAFT, imported.batch.status)
        assertEquals("ذكر الصباح", imported.dhikr.single().titleAr)
        assertEquals("سُبْحَانَ اللَّهِ، وَبِحَمْدِهِ", imported.dhikr.single().bodyAr)
        assertEquals(DhikrCollection.MORNING, imported.placements.single().collection)
        assertEquals(33, imported.placements.single().repetition.defaultCount)
    }

    @Test fun importsWhenToSayColumnAndKeepsPlacementLocalSerials() {
        val headers = listOf("مسلسل", "اسم الذكر", "الذكر", "العدد الافتراضي", "متى يقال")
        val sheet = inlineWorksheet(listOf(
            headers,
            listOf("9", "", "ذكر أول", "1", "عند رؤية الهلال"),
            listOf("7", "", "ذكر ثان", "3", "عند دخول شهر رمضان")
        ))
        val imported = AdhkarXlsxImporter.importDraft(
            workbookWithNamedSheets(listOf("أذكار المناسبات" to sheet)),
            "occasion-column-test"
        )
        assertEquals(listOf("ذكر", "ذكر"), imported.dhikr.map { it.titleAr })
        assertEquals(listOf(1, 2), imported.placements.map { it.position })
        assertEquals(listOf(9, 7), imported.placements.map { it.sourceItemId })
        assertEquals(
            listOf("عند رؤية الهلال", "عند دخول شهر رمضان"),
            imported.placements.map { it.timingNoteAr }
        )
    }

    @Test fun importsCategorySheetsAndSkipsIndexAndConsolidatedSheets() {
        val headers = listOf("مسلسل", "الذِّكْرُ", "عدد المرات", "الفائدة", "السند", "التوثيق", "ملاحظة التوثيق")
        val morning = inlineWorksheet(listOf(
            headers,
            listOf("1", "\u00A0ذِكْر الصباح\u00A0", "3", "فضل الصباح", "صحيح البخاري", "موثوق", "تمت مراجعة المصدر")
        ))
        val evening = inlineWorksheet(listOf(
            headers,
            listOf("1", "ذِكْر المساء", "ثلاث مرات", "فضل المساء", "مصدر منقول", "غير موثق", "يحتاج تخريج")
        ))
        val metadata = inlineWorksheet(listOf(listOf("فهرس الأذكار والإحصائيات"), listOf("ملخص")))
        val consolidated = inlineWorksheet(listOf(headers, listOf("1", "نسخة مجمعة مكررة", "1", "فائدة", "مصدر", "موثوق", "")))
        val bytes = workbookWithNamedSheets(listOf(
            "فهرس الأذكار والإحصائيات" to metadata,
            "الشيت المجمع الشامل" to consolidated,
            "أذكار الصباح" to morning,
            "أذكار المساء" to evening
        ))

        val imported = AdhkarXlsxImporter.importDraft(bytes, "multi-sheet-batch")

        assertEquals("Unexpected imported records: ${imported.dhikr.map { it.bodyAr }}", 2, imported.dhikr.size)
        assertEquals(listOf("\u00A0ذِكْر الصباح\u00A0", "ذِكْر المساء"), imported.dhikr.map { it.bodyAr })
        assertEquals(listOf("موثوق", "غير موثق"), imported.dhikr.map { it.hadithGrade })
        assertEquals(listOf(DhikrCollection.MORNING, DhikrCollection.EVENING), imported.placements.map { it.collection })
        assertEquals(3, imported.placements.first().repetition.defaultCount)
        assertEquals(CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED, imported.placements.last().repetition.selectionPolicy)
        assertEquals("ثلاث مرات", imported.placements.last().repetition.sourceTextAr)
        assertEquals("أذكار الصباح!row 2", imported.dhikr.first().provenance.sourceLocator)
    }

    @Test fun rejectsMalformedCategoryWorksheetInsteadOfReturningPartialImport() {
        val headers = listOf("الذكر", "عدد المرات", "الفائدة", "السند")
        val validCategory = inlineWorksheet(listOf(
            headers,
            listOf("ذكر صحيح", "3", "فضل", "مصدر")
        ))
        val malformedCategory = "<worksheet><sheetData><row"

        val error = assertThrows(IllegalArgumentException::class.java) {
            AdhkarXlsxImporter.importDraft(
                workbookWithNamedSheets(listOf(
                    "أذكار الصباح" to validCategory,
                    "أذكار المساء" to malformedCategory
                )),
                "malformed-multi-sheet-batch"
            )
        }

        assertEquals(true, error.message.orEmpty().contains("أذكار المساء"))
        assertEquals(true, error.message.orEmpty().contains("تعذرت قراءة ورقة"))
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

    @Test fun importsV10TitleRowsDynamicSectionsAndSeparateRepetitionColumns() {
        val headers = listOf("", "مُسَلْسَلٌ", "الذِّكْرُ", "الْأَعْدَادُ الِافْتِرَاضِيَّةُ", "الْأَعْدَادُ الِاجْتِهَادِيَّةُ", "الْفَائِدَةُ", "السَّنَدُ", "التَّوْثِيقُ", "مُلَاحَظَةُ التَّوْثِيقِ")
        val morning = inlineWorksheet(listOf(
            listOf("أذكار الصباح"),
            headers,
            listOf("", "أَوَّلًا: المجموعة الأولى"),
            listOf("", "1", "نص مكرر", "أَرْبَعُ مَرَّاتٍ", "99", "فائدة صباح", "مصدر صباح", "موثوق", "ملاحظة صباح"),
            listOf("", "2", "نص اجتهادي", "مِائَةَ مَرَّةٍ", "12", "فائدة اجتهادية", "مصدر اجتهادي", "اجتهاد", "ملاحظة اجتهادية")
        ))
        val evening = inlineWorksheet(listOf(
            listOf("أذكار المساء"),
            headers,
            listOf("", "1", "نص مكرر", "سَبْعُ مَرَّاتٍ", "5", "فائدة مساء", "مصدر مساء", "موثوق", "ملاحظة مساء")
        ))
        val bytes = workbookWithNamedSheets(listOf(
            "فهرس الأذكار والإحصائيات" to inlineWorksheet(listOf(listOf("فهرس"), listOf("ملخص"))),
            "أذكار الصباح" to morning,
            "أذكار المساء" to evening
        ))

        val imported = AdhkarXlsxImporter.importDraft(bytes, "v10-workbook-test")

        assertEquals(3, imported.placements.size)
        assertEquals(2, imported.dhikr.size)
        assertEquals(listOf(4, 100, 7), imported.placements.map { it.repetition.defaultCount })
        assertEquals(listOf(99, 12, 5), imported.placements.map { it.repetition.ijtihadiCount })
        assertEquals(listOf("99", "12", "5"), imported.placements.map { it.repetition.sourceIjtihadiTextAr })
        assertEquals(EditorialStatus.VERIFIED, imported.dhikr.first().editorialStatus)
        assertEquals(EditorialStatus.IJTIHAD, imported.dhikr.last().editorialStatus)
        assertEquals(imported.placements.first().dhikrId, imported.placements.last().dhikrId)
        assertEquals("أَوَّلًا: المجموعة الأولى", imported.placements.first().subgroupTitleAr)
        assertEquals("أذكار الصباح", imported.placements.first().sectionTitleAr)
        assertEquals("أذكار المساء", imported.placements.last().sectionTitleAr)
    }

    @Test fun importsConsolidatedMembershipMatrixAndUsesSectionSheetsForPlacementDetails() {
        val aggregateHeaders = listOf(
            "", "مُسَلْسَلٌ", "الذِّكْرُ", "الْأَعْدَادُ الِافْتِرَاضِيَّةُ",
            "الْأَعْدَادُ الِاجْتِهَادِيَّةُ", "الْفَائِدَةُ", "السَّنَدُ", "التَّوْثِيقُ",
            "مُلَاحَظَةُ التَّوْثِيقِ", "أذكار الصباح", "أذكار المساء",
            "مقترح - خصائص التطبيق", "الأقسام (نصًا)"
        )
        val aggregate = inlineWorksheet(listOf(
            aggregateHeaders,
            listOf("", "1", "ذكر مكرر", "أَرْبَعُ مَرَّاتٍ", "99", "فائدة أولى", "مصدر أول", "موثوق", "", "✓", "✓", "", "أذكار الصباح، أذكار المساء"),
            listOf("", "2", "ذكر اجتهادي", "مِائَةَ مَرَّةٍ", "13", "فائدة ثانية", "مصدر ثان", "اجتهاد", "", "✓", "", "", "أذكار الصباح"),
            listOf("", "3", "مقترح تقني", "مرجع تقني", "7", "وصف تقني", "خارطة التطوير", "اجتهاد", "", "", "", "✓", "مقترح - خصائص التطبيق")
        ))
        val sectionHeaders = listOf(
            "", "مُسَلْسَلٌ", "الذِّكْرُ", "الْأَعْدَادُ الِافْتِرَاضِيَّةُ",
            "الْأَعْدَادُ الِاجْتِهَادِيَّةُ", "الْفَائِدَةُ", "السَّنَدُ", "التَّوْثِيقُ", "مُلَاحَظَةُ التَّوْثِيقِ"
        )
        val morning = inlineWorksheet(listOf(
            listOf("أذكار الصباح"), sectionHeaders, listOf("", "مجموعة صباحية"),
            listOf("", "1", "ذكر مكرر", "أَرْبَعُ مَرَّاتٍ", "99", "فائدة أولى", "مصدر أول", "موثوق", ""),
            listOf("", "2", "ذكر اجتهادي", "مِائَةَ مَرَّةٍ", "13", "فائدة ثانية", "مصدر ثان", "اجتهاد", "")
        ))
        val evening = inlineWorksheet(listOf(
            listOf("أذكار المساء"), sectionHeaders,
            listOf("", "1", "ذكر مكرر", "سَبْعُ مَرَّاتٍ", "5", "فائدة مساء", "مصدر مساء", "موثوق", "")
        ))
        val bytes = workbookWithNamedSheets(listOf(
            "فهرس الأذكار والإحصائيات" to inlineWorksheet(listOf(listOf("فهرس"), listOf("ملخص"))),
            "الشيت المجمع الشامل" to aggregate,
            "أذكار الصباح" to morning,
            "أذكار المساء" to evening
        ))

        val imported = AdhkarXlsxImporter.importDraft(bytes, "consolidated-v10-test")

        assertEquals(2, imported.dhikr.size)
        assertEquals(3, imported.placements.size)
        assertEquals(listOf(4, 100, 7), imported.placements.map { it.repetition.defaultCount })
        assertEquals(listOf(99, 13, 5), imported.placements.map { it.repetition.ijtihadiCount })
        assertEquals(listOf("99", "13", "5"), imported.placements.map { it.repetition.sourceIjtihadiTextAr })
        assertEquals("مجموعة صباحية", imported.placements.first().subgroupTitleAr)
        assertEquals(null, imported.placements.last().subgroupTitleAr)
        assertEquals(EditorialStatus.VERIFIED, imported.dhikr.first().editorialStatus)
        assertEquals(EditorialStatus.IJTIHAD, imported.dhikr.last().editorialStatus)
        assertEquals(true, imported.batch.sourceDescription.contains("خصائص التطبيق"))
    }

    @Test fun rejectsCategoryWorksheetWithoutRecognizedHeaderInsteadOfSkippingIt() {
        val validCategory = inlineWorksheet(listOf(
            listOf("الذكر", "عدد المرات", "الفائدة", "السند"),
            listOf("ذكر صحيح", "3", "فضل", "مصدر")
        ))
        val malformedCategory = inlineWorksheet(listOf(
            listOf("مسلسل", "وصف", "ملاحظات"),
            listOf("1", "بيانات غير متوافقة", "ورقة محتوى")
        ))

        val error = assertThrows(IllegalArgumentException::class.java) {
            AdhkarXlsxImporter.importDraft(
                workbookWithNamedSheets(listOf(
                    "أذكار الصباح" to validCategory,
                    "أذكار المساء" to malformedCategory
                )),
                "missing-header-batch"
            )
        }

        assertEquals(true, error.message.orEmpty().contains("أذكار المساء"))
        assertEquals(true, error.message.orEmpty().contains("صف عناوين واضح"))
    }

    @Test fun rejectsCategoryWorksheetWithoutRequiredMetadataColumns() {
        val validCategory = inlineWorksheet(listOf(
            listOf("الذكر", "عدد المرات", "الفائدة", "السند"),
            listOf("ذكر صحيح", "3", "فضل", "مصدر")
        ))
        val malformedCategory = inlineWorksheet(listOf(
            listOf("الذكر", "مسلسل"),
            listOf("ذكر ناقص البيانات", "1")
        ))

        val error = assertThrows(IllegalArgumentException::class.java) {
            AdhkarXlsxImporter.importDraft(
                workbookWithNamedSheets(listOf(
                    "أذكار الصباح" to validCategory,
                    "أذكار المساء" to malformedCategory
                )),
                "missing-metadata-batch"
            )
        }

        assertEquals(true, error.message.orEmpty().contains("أذكار المساء"))
        assertEquals(true, error.message.orEmpty().contains("عمود بيانات أساسي"))
    }

    @Test fun rejectsEmptyCategoryWorksheetInsteadOfReturningPartialImport() {
        val validCategory = inlineWorksheet(listOf(
            listOf("الذكر", "عدد المرات", "الفائدة", "السند"),
            listOf("ذكر صحيح", "3", "فضل", "مصدر")
        ))
        val emptyCategory = inlineWorksheet(listOf(
            listOf("الذكر", "عدد المرات", "الفائدة", "السند")
        ))

        val error = assertThrows(IllegalArgumentException::class.java) {
            AdhkarXlsxImporter.importDraft(
                workbookWithNamedSheets(listOf(
                    "أذكار الصباح" to validCategory,
                    "أذكار المساء" to emptyCategory
                )),
                "empty-category-batch"
            )
        }

        assertEquals(true, error.message.orEmpty().contains("أذكار المساء"))
        assertEquals(true, error.message.orEmpty().contains("دون أي أذكار"))
    }

    private fun workbookWithNamedSheets(sheets: List<Pair<String, String>>): ByteArray {
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            val workbookXml = buildString {
                append("""<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets>""")
                sheets.forEachIndexed { index, sheet ->
                    append("<sheet name=\"").append(xmlEscape(sheet.first)).append("\" sheetId=\"").append(index + 1)
                        .append("\" r:id=\"rId").append(index + 1).append("\"/>")
                }
                append("</sheets></workbook>")
            }
            val relationshipsXml = buildString {
                append("""<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""")
                sheets.forEachIndexed { index, _ ->
                    append("<Relationship Id=\"rId").append(index + 1)
                        .append("\" Target=\"worksheets/sheet").append(index + 1)
                        .append(".xml\" Type=\"worksheet\"/>")
                }
                append("</Relationships>")
            }
            zip.put("xl/workbook.xml", workbookXml)
            zip.put("xl/_rels/workbook.xml.rels", relationshipsXml)
            sheets.forEachIndexed { index, sheet -> zip.put("xl/worksheets/sheet${index + 1}.xml", sheet.second) }
        }
        return output.toByteArray()
    }

    private fun inlineWorksheet(rows: List<List<String>>): String = buildString {
        append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>""")
        rows.forEachIndexed { rowIndex, row ->
            append("<row r=\"").append(rowIndex + 1).append("\">")
            row.forEachIndexed { column, value ->
                val letter = ('A'.code + column).toChar()
                append("<c r=\"").append(letter).append(rowIndex + 1).append("\" t=\"inlineStr\"><is><t>")
                    .append(xmlEscape(value)).append("</t></is></c>")
            }
            append("</row>")
        }
        append("</sheetData></worksheet>")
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
            val targetMode = if (externalTarget) " TargetMode=\"External\"" else ""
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
