package ai.bfb.azkar.domain.content

import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class AzkarEncyclopediaJsonImporterTest {
    private fun originalSourceFile(): File {
        val source = File("src/main/assets/content/azkar-encyclopedia-v11.source.json")
        return source.takeIf { it.isFile }
            ?: error("The authoritative V11 encyclopedia source asset was not found.")
    }

    @Test
    fun originalSourceImportsWithoutLosingContentTaxonomyOrCountWording() {
        val sourceText = originalSourceFile().readText(Charsets.UTF_8)
        assertTrue(AzkarEncyclopediaJsonImporter.isSourceFormat(sourceText))

        val imported = AzkarEncyclopediaJsonImporter.importDraft(
            sourceText,
            "azkar-encyclopedia-v11-test"
        )

        assertEquals(288, imported.dhikr.size)
        assertEquals(347, imported.placements.size)
        assertEquals(347, imported.placements.count { it.sectionId != null })
        assertEquals(0, imported.placements.count { it.sectionId == null })
        assertEquals(25, imported.placements.mapNotNull { it.sectionId }.distinct().size)
        assertEquals(BatchStatus.DRAFT, imported.batch.status)
        assertTrue(imported.dhikr.all { it.bodyAr.isNotBlank() && it.referenceText?.isNotBlank() == true })
        assertTrue(imported.dhikr.none { it.bodyAr.contains("حقل نوع المادة") })
        assertTrue(imported.placements.none { it.sectionTitleAr.orEmpty().contains("خصائص التطبيق") })
    }

    @Test
    fun allV11BySheetProjectionBodiesMatchCanonicalMasterAfterWrapperNormalization() {
        val root = JSONObject(originalSourceFile().readText(Charsets.UTF_8))
        val master = root.getJSONArray("master_items")
        val masterTexts = buildSet {
            var masterPairs = 0
            for (index in 0 until master.length()) {
                val body = master.getJSONObject(index).getString("text")
                add(body)
                assertFalse("No legacy Quran wrapper may remain in a master row",
                    body.contains("{") || body.contains("}"))
                masterPairs += Regex("﴿[^﴿﴾]+﴾").findAll(body).count()
            }
            assertEquals(144, masterPairs)
        }
        val bySheet = root.getJSONObject("by_sheet")
        val sheetNames = bySheet.keys()
        var projectionRows = 0
        var canonicalPairs = 0
        while (sheetNames.hasNext()) {
            val entries = bySheet.getJSONArray(sheetNames.next())
            for (index in 0 until entries.length()) {
                val entry = entries.optJSONObject(index) ?: continue
                if (entry.optString("type") != "item") continue
                val body = entry.optString("text")
                projectionRows++
                assertTrue("Every by_sheet body must exactly match master_items", masterTexts.contains(body))
                assertFalse("No legacy Quran wrapper may remain in a by_sheet projection",
                    body.contains("{") || body.contains("}"))
                canonicalPairs += Regex("﴿[^﴿﴾]+﴾").findAll(body).count()
            }
        }
        assertEquals(638, projectionRows)
        assertEquals(313, canonicalPairs)
    }

    @Test
    fun canonicalJsonTemplateImportsWithOptionalEditorialFieldsBlank() {
        val candidates = listOf(
            File("../docs/content/templates/azkar-import.template.json"),
            File("docs/content/templates/azkar-import.template.json")
        )
        val template = candidates.firstOrNull { it.isFile }?.readText(Charsets.UTF_8)
            ?: error("Canonical Azkar JSON template was not found.")
        val imported = AzkarEncyclopediaJsonImporter.importDraft(template, "canonical-template-test")
        assertEquals(2, imported.dhikr.size)
        assertEquals(2, imported.placements.size)
        assertEquals(null, imported.dhikr.last().virtueAr)
    }

    @Test
    fun importerAcceptsAdditionalSectionsWithoutAFixedSectionLimit() {
        val source = """
            {
              "title": "اختبار أقسام ديناميكية",
              "total": 2,
              "sheets": [
                {
                  "sheet": "قسم جديد خارج القائمة القديمة",
                  "total": 2,
                  "groups": [
                    {
                      "group": "مجموعة فرعية جديدة",
                      "items": [
                        {"id": 1, "text": "ذكر تجريبي أول", "count": "مَرَّةً وَاحِدَةً", "benefit": "فائدة", "source": "مصدر", "editorialStatus": "موثوق"},
                        {"id": 2, "text": "ذكر تجريبي ثان", "count": "مَرَّةً وَاحِدَةً", "benefit": "فائدة", "source": "مصدر", "editorialStatus": "اجتهاد"}
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val imported = AzkarEncyclopediaJsonImporter.importDraft(source, "dynamic-sections-test")
        assertEquals(2, imported.dhikr.size)
        assertEquals(2, imported.placements.size)
        assertEquals("قسم جديد خارج القائمة القديمة", imported.placements.first().sectionTitleAr)
        assertEquals("مجموعة فرعية جديدة", imported.placements.first().subgroupTitleAr)
        assertEquals(EditorialStatus.VERIFIED, imported.dhikr.first().editorialStatus)
        assertEquals(EditorialStatus.IJTIHAD, imported.dhikr.last().editorialStatus)
        assertTrue(imported.placements.all { it.collection == DhikrCollection.GENERAL })
    }

    @Test
    fun bundledV11SourceImportsTheFullMatrixWithoutTechnicalFeatureContent() {
        val source = File("src/main/assets/content/azkar-encyclopedia-v11.source.json").readText(Charsets.UTF_8)
        val imported = AzkarEncyclopediaJsonImporter.importDraft(source, "v11-bundled-source-test")
        assertEquals(288, imported.dhikr.size)
        assertEquals(347, imported.placements.size)
        assertEquals(347, imported.placements.count { it.sectionId != null })
        assertEquals(0, imported.placements.count { it.sectionId == null })
        assertEquals(25, imported.placements.mapNotNull { it.sectionId }.distinct().size)
        assertTrue(imported.dhikr.none { it.bodyAr.contains("حقل نوع المادة") })
        assertTrue(imported.placements.any {
            it.sectionTitleAr == "مقترح — أدعية القرآن" && it.sectionId?.startsWith("proposed-") == true
        })
        assertTrue(imported.placements.none { it.sectionTitleAr == "أدعية القرآن" })
        assertEquals(null, imported.dhikr.single { it.id == "encyclopedia-v11-262" }.virtueAr)
        assertEquals(null, imported.dhikr.single { it.id == "encyclopedia-v11-263" }.virtueAr)
        listOf(221, 224).forEach { sourceId ->
            val placement = imported.placements.single {
                it.sourceItemId == sourceId && it.sectionTitleAr == "مقترح — أدعية القرآن"
            }
            assertEquals(null, placement.subgroupTitleAr)
        }
        assertTrue(imported.batch.sourceDescription.orEmpty().contains("2 موضعًا بلا صف مطابق"))
        assertTrue(imported.batch.changeSummary.orEmpty().contains("تم الاحتفاظ بعضويات master_items"))
        assertEquals(BatchStatus.DRAFT, imported.batch.status)
    }

    @Test
    fun bothSurahAlMulkSourceCopiesRemainInV11ButAreNotImportedAsDhikr() {
        val sourceText = originalSourceFile().readText(Charsets.UTF_8)
        val root = org.json.JSONObject(sourceText)
        val master = root.getJSONArray("master_items")
        val sourceItems = (0 until master.length()).map { master.getJSONObject(it) }
        val surahAlMulk = sourceItems.single { it.getInt("id") == 69 }
        val sleepDuplicate = sourceItems.single { it.getInt("id") == 196 }
        fun normalizedSurahText(value: String): String =
            java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFD)
                .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")
                .replace(Regex("\\s+"), "")
                .removePrefix("بسماللهالرحمنالرحيم")

        assertTrue(surahAlMulk.getString("text").contains("الملك"))
        assertEquals(
            normalizedSurahText(surahAlMulk.getString("text")),
            normalizedSurahText(sleepDuplicate.getString("text"))
        )

        val imported = AzkarEncyclopediaJsonImporter.importDraft(
            sourceText,
            "v11-quran-routing-test"
        )

        assertEquals(288, imported.dhikr.size)
        assertEquals(347, imported.placements.size)
        assertFalse(imported.dhikr.any { it.id == "encyclopedia-v11-069" })
        assertFalse(imported.dhikr.any { it.id == "encyclopedia-v11-196" })
        assertFalse(imported.placements.any { it.sourceItemId == 69 || it.sourceItemId == 196 })
        assertTrue(imported.placements.all { it.sectionId != null })
        assertTrue(imported.batch.sourceDescription.orEmpty().contains("سورة الملك"))
        assertTrue(imported.batch.sourceDescription.orEmpty().contains("69 و196"))
        assertTrue(imported.batch.sourceDescription.orEmpty().contains("0 صفوفًا غير مطابقة"))
        assertEquals(BatchStatus.DRAFT, imported.batch.status)
    }

    @Test
    fun importerRejectsDeclaredTotalThatDoesNotMatchActualItems() {
        val invalid = originalSourceFile().readText(Charsets.UTF_8)
            .replaceFirst(Regex("\"total_unique_items\"\\s*:\\s*291"), "\"total_unique_items\": 290")
        assertThrows(IllegalArgumentException::class.java) {
            AzkarEncyclopediaJsonImporter.importDraft(invalid, "invalid-encyclopedia")
        }
    }

    @Test
    fun originalFormatDetectionDoesNotMisclassifyApplicationPackages() {
        val appPackage = ContentPackageJsonCodec.encode(
            ContentPackage(
                schemaVersion = 1,
                contentVersion = "test-v1",
                batch = ContentBatch("test-batch", 1, BatchStatus.DRAFT, "fixture"),
                dhikr = emptyList(),
                placements = emptyList()
            )
        )
        assertEquals(false, AzkarEncyclopediaJsonImporter.isSourceFormat(appPackage))
    }
    @Test
    fun repetitionParserAcceptsVocalizedAndUnvocalizedArabicWithoutChangingSourceText() {
        val vocalized = AzkarEncyclopediaJsonImporter.parseRepetition("ثَلَاثَ مَرَّاتٍ")
        val unvocalized = AzkarEncyclopediaJsonImporter.parseRepetition("ثلاث مرات")
        assertEquals(3, vocalized.defaultCount)
        assertEquals(3, unvocalized.defaultCount)
        assertEquals(CountSelectionPolicy.FIXED, unvocalized.selectionPolicy)
        assertEquals("ثلاث مرات", unvocalized.sourceTextAr)
        val hundred = AzkarEncyclopediaJsonImporter.parseRepetition("مئة مرة")
        assertEquals(100, hundred.defaultCount)
    }

    @Test
    fun repetitionParserPreservesV11AlternativesAndOpenEndedCounts() {
        val tenOrHundredOrOne = "عَشْرَ مَرَّاتٍ أَوْ مِائَةَ مَرَّةٍ (أَوْ مَرَّةً عِنْدَ الْكَسَلِ)"
        val first = AzkarEncyclopediaJsonImporter.parseRepetition(tenOrHundredOrOne)
        assertEquals(10, first.defaultCount)
        assertEquals(listOf(10, 100, 1), first.options)
        assertEquals(CountSelectionPolicy.USER_SELECTABLE, first.selectionPolicy)
        assertEquals(tenOrHundredOrOne, first.sourceTextAr)

        val tenOrHundred = "عَشْرَ مَرَّاتٍ أَوْ مِائَةَ مَرَّةٍ فِي الْيَوْمِ"
        val second = AzkarEncyclopediaJsonImporter.parseRepetition(tenOrHundred)
        assertEquals(10, second.defaultCount)
        assertEquals(listOf(10, 100), second.options)
        assertEquals(CountSelectionPolicy.USER_SELECTABLE, second.selectionPolicy)
        assertEquals(tenOrHundred, second.sourceTextAr)

        val hundredOrMore = "يُكْثِرُ مِنْهَا (مِائَةَ مَرَّةٍ أَوْ أَكْثَرَ)"
        val third = AzkarEncyclopediaJsonImporter.parseRepetition(hundredOrMore)
        assertEquals(null, third.defaultCount)
        assertTrue(third.options.isEmpty())
        assertEquals(CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED, third.selectionPolicy)
        assertEquals(hundredOrMore, third.sourceTextAr)
        assertEquals(7, third.ijtihadiCount)
    }

    @Test
    fun suggestedIjtihadiCountFollowsTheSpecifiedDefaults() {
        assertEquals(4, suggestedIjtihadiCount(4))
        assertEquals(7, suggestedIjtihadiCount(7))
        assertEquals(100, suggestedIjtihadiCount(100))
        assertEquals(7, suggestedIjtihadiCount(1))
        assertEquals(7, suggestedIjtihadiCount(3))
        assertEquals(7, suggestedIjtihadiCount(10))
        assertEquals(7, suggestedIjtihadiCount(null))
    }

    @Test
    fun importerAssignsSeparateIjtihadiCountsWithoutChangingSourceDefaults() {
        val source = """
            {
              "title": "اختبار العدد الاجتهادي",
              "total": 4,
              "sheets": [{
                "sheet": "قسم الأعداد",
                "total": 4,
                "groups": [{
                  "group": null,
                  "items": [
                    {"id": 1, "text": "ذكر أربعة", "count": "أَرْبَعُ مَرَّاتٍ", "benefit": "فائدة", "source": "مصدر"},
                    {"id": 2, "text": "ذكر مائة", "count": "مِائَةَ مَرَّةٍ", "benefit": "فائدة", "source": "مصدر"},
                    {"id": 3, "text": "ذكر سبعة", "count": "سَبْعُ مَرَّاتٍ", "benefit": "فائدة", "source": "مصدر"},
                    {"id": 4, "text": "ذكر ثلاثة", "count": "ثَلَاثُ مَرَّاتٍ", "benefit": "فائدة", "source": "مصدر"}
                  ]
                }]
              }]
            }
        """.trimIndent()
        val imported = AzkarEncyclopediaJsonImporter.importDraft(source, "ijtihadi-defaults-test")
        assertEquals(listOf(4, 100, 7, 3), imported.placements.map { it.repetition.defaultCount })
        assertEquals(listOf(null, null, null, null), imported.placements.map { it.repetition.ijtihadiCount })
    }

    @Test
    fun importerPreservesAnExplicitIjtihadiCountAndItsSourceWording() {
        val source = """
            {
              "title": "اختبار عدد اجتهادي صريح",
              "total": 1,
              "sheets": [{
                "sheet": "قسم مخصص",
                "total": 1,
                "groups": [{
                  "group": null,
                  "items": [
                    {"id": 1, "text": "ذكر مخصص", "count": "مَرَّةً وَاحِدَةً", "ijtihadiCount": 13, "sourceIjtihadiTextAr": "ثلاث عشرة مرة اجتهادًا", "benefit": "فائدة", "source": "مصدر"}
                  ]
                }]
              }]
            }
        """.trimIndent()
        val repetition = AzkarEncyclopediaJsonImporter.importDraft(source, "explicit-ijtihadi-test").placements.single().repetition
        assertEquals(1, repetition.defaultCount)
        assertEquals(13, repetition.ijtihadiCount)
        assertEquals("ثلاث عشرة مرة اجتهادًا", repetition.sourceIjtihadiTextAr)
    }

    @Test
    fun importerHasNoHardCodedSectionCountLimit() {
        val sections = (1..100).joinToString(",") { index ->
            """{"sheet":"قسم ديناميكي $index","total":1,"groups":[{"group":null,"items":[{"id":1,"text":"ذكر $index","count":"مَرَّةً وَاحِدَةً","benefit":"فائدة","source":"مصدر"}]}]}"""
        }
        val source = """{"title":"مئة قسم اختباري","total":100,"sheets":[$sections]}"""
        val imported = AzkarEncyclopediaJsonImporter.importDraft(source, "one-hundred-sections-test")
        assertEquals(100, imported.placements.size)
        assertEquals(100, imported.placements.mapNotNull { it.sectionId }.distinct().size)
    }


    @Test
    fun matrixImportReportsMissingSubgroupProjectionWithoutDroppingMembership() {
        val source = """
            {
              "title": "موسوعة اختبار مصفوفية",
              "total_unique_items": 2,
              "sheets": ["الشيت المجمع الشامل", "مجموعة اختبار", "مقترح - خصائص التطبيق"],
              "master_items": [
                {
                  "id": 1, "text": "ذكر تجريبي", "default_count": "مَرَّةً وَاحِدَةً",
                  "custom_count": "", "benefit": "فائدة", "source": "مصدر",
                  "reliability": "غير متحقق", "note": "",
                  "groups": ["مجموعة اختبار"]
                },
                {
                  "id": 2, "text": "سطر تقني", "default_count": "مرجع تقني",
                  "custom_count": "", "benefit": "ملاحظة", "source": "مصدر تقني",
                  "reliability": "اجتهاد", "note": "",
                  "groups": ["مقترح - خصائص التطبيق"]
                }
              ],
              "by_sheet": {
                "مجموعة اختبار": [
                  {"type": "section", "title": "مجموعة اختبار"}
                ]
              }
            }
        """.trimIndent()

        val imported = AzkarEncyclopediaJsonImporter.importDraft(source, "matrix-projection-gap-test")

        assertEquals("encyclopedia-matrix-draft", imported.contentVersion)
        assertEquals(1, imported.dhikr.size)
        assertEquals(1, imported.placements.size)
        assertEquals("مجموعة اختبار", imported.placements.single().sectionTitleAr)
        assertEquals(null, imported.placements.single().subgroupTitleAr)
        assertTrue(imported.batch.sourceDescription.orEmpty().contains("موسوعة اختبار مصفوفية"))
        assertTrue(imported.batch.sourceDescription.orEmpty().contains("1 موضعًا بلا صف مطابق"))
        assertTrue(imported.batch.changeSummary.orEmpty().contains("تم الاحتفاظ بعضويات master_items"))
        assertEquals(BatchStatus.DRAFT, imported.batch.status)
    }

    @Test
    fun matrixImportDoesNotGuessSubgroupWhenDuplicateTextsMakeProjectionAmbiguous() {
        val source = """
            {
              "title": "اختبار النصوص المتطابقة",
              "total_unique_items": 3,
              "sheets": ["الشيت المجمع الشامل", "مجموعة اختبار", "مقترح - خصائص التطبيق"],
              "master_items": [
                {
                  "id": 1, "text": "ذكر متكرر", "default_count": "مَرَّةً وَاحِدَةً",
                  "custom_count": "", "benefit": "فائدة أولى", "source": "مصدر أول",
                  "reliability": "غير متحقق", "note": "", "groups": ["مجموعة اختبار"]
                },
                {
                  "id": 2, "text": "ذكر متكرر", "default_count": "ثَلَاثَ مَرَّاتٍ",
                  "custom_count": "", "benefit": "فائدة ثانية", "source": "مصدر ثان",
                  "reliability": "غير متحقق", "note": "", "groups": ["مجموعة اختبار"]
                },
                {
                  "id": 3, "text": "سطر تقني", "default_count": "مرجع تقني",
                  "custom_count": "", "benefit": "ملاحظة", "source": "مصدر تقني",
                  "reliability": "اجتهاد", "note": "", "groups": ["مقترح - خصائص التطبيق"]
                }
              ],
              "by_sheet": {
                "مجموعة اختبار": [
                  {"type": "section", "title": "مجموعة فرعية"},
                  {"type": "item", "serial": 1, "text": "ذكر متكرر"}
                ]
              }
            }
        """.trimIndent()

        val imported = AzkarEncyclopediaJsonImporter.importDraft(source, "matrix-ambiguous-text-test")

        assertEquals(2, imported.dhikr.size)
        assertEquals(2, imported.placements.size)
        assertTrue(imported.placements.all { it.subgroupTitleAr == null })
        assertTrue(imported.batch.changeSummary.orEmpty().contains("1 صفوفًا ملتبسة"))
        assertEquals(BatchStatus.DRAFT, imported.batch.status)
    }

    @Test
    fun matrixImportUsesExplicitWorkbookIjtihadiCountAndDoesNotInventMissingValues() {
        val source = """
            {
              "title": "اختبار أعداد Excel الاجتهادية",
              "total_unique_items": 2,
              "sheets": ["الشيت المجمع الشامل", "أذكار الصباح"],
              "master_items": [
                {
                  "id": 1, "text": "ذكر بعدده الاجتهادي", "default_count": "ثَلَاثَ مَرَّاتٍ",
                  "custom_count": "١١", "benefit": "فائدة", "source": "مصدر",
                  "reliability": "غير متحقق", "note": "", "groups": ["أذكار الصباح"]
                },
                {
                  "id": 2, "text": "ذكر بلا عدد اجتهادي", "default_count": "مَرَّةً وَاحِدَةً",
                  "custom_count": "", "benefit": "فائدة", "source": "مصدر",
                  "reliability": "غير متحقق", "note": "", "groups": ["أذكار الصباح"]
                }
              ],
              "by_sheet": {}
            }
        """.trimIndent()
        val imported = AzkarEncyclopediaJsonImporter.importDraft(source, "excel-ijtihadi-provenance-test")
        val explicit = imported.placements.single { it.sourceItemId == 1 }.repetition
        val absent = imported.placements.single { it.sourceItemId == 2 }.repetition
        assertEquals(3, explicit.defaultCount)
        assertEquals(11, explicit.ijtihadiCount)
        assertEquals("١١", explicit.sourceIjtihadiTextAr)
        assertEquals(null, absent.ijtihadiCount)
    }

    @Test
    fun importerPreservesWhenToSayAndStructuredOccasionTriggersForLegacyPackages() {
        val source = """
            {
              "title": "اختبار المناسبات",
              "total": 1,
              "sheets": [{
                "sheet": "قسم مخصص",
                "total": 1,
                "groups": [{
                  "group": null,
                  "items": [{
                    "id": 1, "text": "ذكر الجمعة", "count": "مَرَّةً وَاحِدَةً",
                    "benefit": "فائدة", "source": "مصدر",
                    "whenToSay": "يوم الجمعة",
                    "occasionTriggers": [{"id":"friday","type":"weekday","weekdayIso":5,"labelAr":"الجمعة"}]
                  }]
                }]
              }]
            }
        """.trimIndent()
        val placement = AzkarEncyclopediaJsonImporter.importDraft(source, "occasion-legacy-import-test").placements.single()
        assertEquals("يوم الجمعة", placement.timingNoteAr)
        assertEquals(1, placement.occasionTriggers.size)
        assertEquals(HijriOccasionTriggerType.WEEKDAY, placement.occasionTriggers.single().type)
        assertEquals(5, placement.occasionTriggers.single().weekdayIso)
    }

    @Test
    fun matrixImportPreservesWhenToSayAndStructuredOccasionTriggers() {
        val source = """
            {
              "title": "اختبار مناسبات V11",
              "total_unique_items": 1,
              "sheets": ["الشيت المجمع الشامل", "أذكار الجمعة"],
              "master_items": [{
                "id": 1, "text": "ذكر الجمعة", "default_count": "مَرَّةً وَاحِدَةً",
                "custom_count": "", "benefit": "فائدة", "source": "مصدر",
                "reliability": "غير متحقق", "note": "",
                "when_to_say": "يوم الجمعة",
                "occasion_triggers": [{"id":"friday","type":"weekday","weekdayIso":5,"labelAr":"الجمعة"}],
                "groups": ["أذكار الجمعة"]
              }],
              "by_sheet": {}
            }
        """.trimIndent()
        val placement = AzkarEncyclopediaJsonImporter.importDraft(source, "occasion-v11-import-test").placements.single()
        assertEquals("يوم الجمعة", placement.timingNoteAr)
        assertEquals(HijriOccasionTriggerType.WEEKDAY, placement.occasionTriggers.single().type)
    }

}
