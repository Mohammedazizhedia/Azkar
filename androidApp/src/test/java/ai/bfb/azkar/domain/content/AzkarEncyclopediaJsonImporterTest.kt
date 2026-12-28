package ai.bfb.azkar.domain.content

import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class AzkarEncyclopediaJsonImporterTest {
    private fun expectedImportedBlankNameCount(root: JSONObject): Int {
        val master = root.getJSONArray("master_items")
        return (0 until master.length()).count { index ->
            val item = master.getJSONObject(index)
            val groups = item.optJSONArray("groups")
            val technicalOnly = groups != null && groups.length() > 0 &&
                (0 until groups.length()).all { groups.getString(it) == "مقترح - خصائص التطبيق" }
            !item.has("duplicateOf") && !technicalOnly && item.optString("name").isBlank()
        }
    }

    private fun approvedV13SourceFile(): File {
        val source = File("src/main/assets/content/azkar-encyclopedia-v13.source.json")
        return source.takeIf { it.isFile }
            ?: error("The approved V13 encyclopedia source asset was not found.")
    }

    @Test
    fun approvedV13SourceImportsAllCanonicalRecordsAndMergedPrayerGroups() {
        val sourceText = approvedV13SourceFile().readText(Charsets.UTF_8)
        val root = JSONObject(sourceText)
        assertTrue(AzkarEncyclopediaJsonImporter.isSourceFormat(sourceText))
        val imported = AzkarEncyclopediaJsonImporter.importDraft(sourceText, "azkar-encyclopedia-v13-test")
        assertEquals(439, root.getInt("total_unique_items"))
        assertEquals(452, root.getInt("total_master_records"))
        assertEquals(29, root.getJSONArray("group_catalog").length())
        assertEquals(439, imported.dhikr.size)
        assertEquals(649, imported.placements.size)
        assertEquals("encyclopedia-v13", imported.contentVersion)
        assertEquals(27, imported.placements.mapNotNull { it.sectionId }.distinct().size)
        val prayer = imported.placements.filter { it.sectionId == "group_021" }
        assertEquals(24, prayer.size)
        assertEquals(setOf("أذكار وأدعية الصلاة"), prayer.mapNotNull { it.sectionTitleAr }.toSet())
        assertEquals(6, prayer.flatMap { it.subgroupIds }.distinct().size)
        assertEquals(24, prayer.map { it.dhikrId }.distinct().size)
        assertFalse(imported.placements.any { it.sectionId in setOf("group_018", "group_022") })
        assertTrue(imported.placements.none { it.sectionTitleAr.orEmpty().contains("خصائص التطبيق") })
        assertEquals(imported.dhikr.map { it.id }.toSet(), imported.placements.map { it.dhikrId }.toSet())
        assertTrue(imported.placements.all { it.subgroupIds.size == it.subgroupTitlesAr.size })
        val multiSubgroupPlacement = imported.placements.single { it.sectionId == "group_001" && it.sourceItemId == 17 }
        assertEquals(3, multiSubgroupPlacement.subgroupIds.size)
        assertEquals(3, multiSubgroupPlacement.subgroupTitlesAr.size)
    }

    @Test
    fun v13RecordsWithoutSourceRepetitionCountsAreImportedWithDefaultOneWithoutInventingSourceText() {
        val root = JSONObject(approvedV13SourceFile().readText(Charsets.UTF_8))
        val master = root.getJSONArray("master_items")
        val missingCountIds = (0 until master.length())
            .map { master.getJSONObject(it) }
            .filter { it.optString("default_count").isBlank() }
            .map { it.getInt("id") }
            .toSet()
        assertTrue("V13 should exercise records without an explicit source count", missingCountIds.isNotEmpty())

        val imported = AzkarEncyclopediaJsonImporter.importDraft(root.toString(), "v13-unspecified-count-test")
        val affectedPlacements = imported.placements.filter { it.sourceItemId in missingCountIds }
        assertTrue(affectedPlacements.isNotEmpty())
        assertTrue(affectedPlacements.all { it.repetition.defaultCount == 1 })
        assertTrue(affectedPlacements.all { it.repetition.sourceTextAr == null })
    }

    @Test
    fun v13HadithQudsiGroupAndNightPrayerDhikr449AreVisibleInTheirDeclaredPositions() {
        val sourceText = approvedV13SourceFile().readText(Charsets.UTF_8)
        val imported = AzkarEncyclopediaJsonImporter.importDraft(sourceText, "v13-visible-groups-test")
        val hadithPlacements = imported.placements.filter { it.sectionId == "group_029" }
        assertEquals(24, hadithPlacements.size)
        assertTrue(hadithPlacements.all { it.sectionTitleAr == "الأحاديث القدسية" })
        assertEquals(24, hadithPlacements.map { it.dhikrId }.distinct().size)

        val nightPrayer = imported.dhikr.single { it.id == "encyclopedia-v13-449" }
        assertEquals("دعاء إقبال الليل وإدبار النهار", nightPrayer.titleAr)
        val nightPrayerPlacements = imported.placements.filter { it.dhikrId == nightPrayer.id }
        assertEquals(setOf("أذكار الصباح", "أذكار المساء"), nightPrayerPlacements.mapNotNull { it.sectionTitleAr }.toSet())
        assertEquals(2, nightPrayerPlacements.size)
    }

    @Test
    fun v13DuplicateSource342ResolvesToTheExistingCanonicalRecord198WithoutDuplicateDisplay() {
        val sourceText = approvedV13SourceFile().readText(Charsets.UTF_8)
        val root = JSONObject(sourceText)
        val source342 = (0 until root.getJSONArray("master_items").length())
            .map { root.getJSONArray("master_items").getJSONObject(it) }
            .single { it.getInt("id") == 342 }
        assertEquals(198, source342.getInt("duplicateOf"))

        val imported = AzkarEncyclopediaJsonImporter.importDraft(sourceText, "v13-alias-resolution-test")
        assertTrue(imported.dhikr.any { it.id == "encyclopedia-v13-198" })
        assertFalse(imported.dhikr.any { it.id == "encyclopedia-v13-342" })
        assertEquals(1, imported.dhikr.count { it.id == "encyclopedia-v13-198" })
    }

    @Test
    fun v13PreservesEverySourceAliasAndItsProvenanceWithoutCreatingDuplicateRuntimeItems() {
        val root = JSONObject(approvedV13SourceFile().readText(Charsets.UTF_8))
        val master = root.getJSONArray("master_items")
        val aliases = (0 until master.length()).map { master.getJSONObject(it) }
            .filter { it.has("duplicateOf") }
            .associate { it.getInt("id") to it.getInt("duplicateOf") }
        assertEquals(
            mapOf(52 to 53, 159 to 158, 210 to 280, 305 to 225, 342 to 198,
                344 to 343, 409 to 281, 410 to 282, 411 to 191, 414 to 324,
                416 to 23, 472 to 457, 473 to 459),
            aliases
        )

        val canonical198 = (0 until master.length()).map { master.getJSONObject(it) }
            .single { it.getInt("id") == 198 }
        assertTrue((0 until canonical198.getJSONArray("source_ids").length())
            .map { canonical198.getJSONArray("source_ids").getInt(it) }.contains(342))
        assertTrue((0 until canonical198.getJSONArray("count_variants").length())
            .map { canonical198.getJSONArray("count_variants").getJSONObject(it).getInt("source_id") }
            .contains(342))

        val imported = AzkarEncyclopediaJsonImporter.importDraft(
            root.toString(), "v13-source-alias-provenance-test"
        )
        assertEquals(439, imported.dhikr.size)
        assertEquals(649, imported.placements.size)
        assertFalse(imported.dhikr.any { it.id == "encyclopedia-v13-342" })
        assertTrue(imported.dhikr.any { it.id == "encyclopedia-v13-198" })
        assertEquals(649, imported.placements.map { it.id }.distinct().size)
    }

    @Test
    fun knownNormalizedTextPairsRemainSeparateUntilContextualReview() {
        val root = JSONObject(originalSourceFile().readText(Charsets.UTF_8))
        val master = root.getJSONArray("master_items")
        val ids = (0 until master.length()).map { master.getJSONObject(it).getInt("id") }.toSet()
        val reviewPairs = listOf(191 to 411, 198 to 342, 210 to 280, 409 to 281, 410 to 282, 225 to 305)
        reviewPairs.forEach { (left, right) ->
            assertTrue("review candidate $left must remain preserved", left in ids)
            assertTrue("review candidate $right must remain preserved", right in ids)
        }
        val pending342 = (0 until master.length()).map { master.getJSONObject(it) }.single { it.getInt("id") == 342 }
        assertFalse("198/342 must remain separate until Ahmad numbering is reconciled", pending342.has("duplicateOf"))
        assertEquals("pending", pending342.getJSONObject("quality_review").getString("status"))
        assertTrue(pending342.getJSONObject("quality_review").getString("note").contains("20428"))
    }

    @Test
    fun importedQualityRecordsUseOpenCountsAndPreserveExplicitIjtihadiTargets() {
        val source = originalSourceFile().readText(Charsets.UTF_8)
        val imported = AzkarEncyclopediaJsonImporter.importDraft(source, "v13-quality-counts-test")
        fun repetition(sourceId: Int) = imported.placements.first { it.sourceItemId == sourceId }.repetition
        val hundred = repetition(191)
        assertEquals(100, hundred.defaultCount)
        assertEquals(listOf(10, 100), hundred.options)
        assertEquals(CountSelectionPolicy.USER_SELECTABLE, hundred.selectionPolicy)
        assertEquals(3, hundred.ijtihadiCount)
        val open = repetition(247)
        assertEquals(1, open.defaultCount)
        assertTrue(open.flexible)
        assertEquals(CountSelectionPolicy.USER_SELECTABLE, open.selectionPolicy)
        val salat = repetition(272)
        assertTrue(salat.flexible)
        assertEquals(CountSelectionPolicy.USER_SELECTABLE, salat.selectionPolicy)
        listOf(6, 27, 40, 71, 72, 79, 84, 105, 107, 110, 113, 121, 125, 127, 136, 147, 148, 166, 169, 171, 172, 173, 223, 240, 251, 257, 312, 313, 326, 334, 351, 366, 249, 252, 259, 261).forEach { id ->
            assertEquals("item $id runtime default count", 1, repetition(id).defaultCount)
        }
        listOf(136, 223, 257).forEach { id ->
            assertEquals("item $id ijtihadi count remains separate", 3, repetition(id).ijtihadiCount)
        }
        assertEquals("«اللَّهُمَّ عَافِنِي فِي بَدَنِي، اللَّهُمَّ عَافِنِي فِي سَمْعِي، اللَّهُمَّ عَافِنِي فِي بَصَرِي، لَا إِلَهَ إِلَّا أَنْتَ. اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْكُفْرِ وَالْفَقْرِ، وَأَعُوذُ بِكَ مِنْ عَذَابِ الْقَبْرِ، لَا إِلَهَ إِلَّا أَنْتَ».",
            imported.dhikr.single { it.id == "encyclopedia-v13-198" }.bodyAr)
        assertTrue(imported.dhikr.any { it.id == "encyclopedia-v13-342" })
        assertEquals(3, imported.placements.single { it.sourceItemId == 342 }.repetition.defaultCount)
    }

    @Test
    fun reviewedCountCorrectionsKeepSourceVariantsAndDoNotPromoteUnsupportedCounts() {
        val root = JSONObject(originalSourceFile().readText(Charsets.UTF_8))
        val master = root.getJSONArray("master_items")
        fun item(id: Int) = (0 until master.length()).map { master.getJSONObject(it) }.single { it.getInt("id") == id }

        val tahlil = item(191)
        assertTrue(tahlil.getString("default_count").contains("100 مرة في اليوم"))
        assertTrue(tahlil.getString("default_count").contains("10 مرات"))
        assertTrue(tahlil.getString("source").contains("أَبُو دَاوُدَ (5077)"))
        assertFalse(tahlil.getString("default_count").contains("مرة عند الكسل"))
        assertEquals(listOf(10, 100), (0 until tahlil.getJSONObject("count_settings")
            .getJSONObject("default").getJSONArray("options").length()).map {
            tahlil.getJSONObject("count_settings").getJSONObject("default").getJSONArray("options").getInt(it)
        })
        assertEquals(3, tahlil.getInt("ijtihadi_count"))
        assertTrue(tahlil.getJSONArray("count_variants").getJSONObject(0).getString("count").contains("عِنْدَ الْكَسَلِ"))

        val dhikr247 = item(247)
        assertEquals("1", dhikr247.getString("numeric_count"))
        assertEquals("3", dhikr247.getString("source_numeric_count_original"))
        assertEquals(1, dhikr247.getJSONObject("count_settings").getJSONObject("default").getInt("value"))
        assertTrue(dhikr247.getJSONObject("count_settings").getJSONObject("default").getBoolean("flexible"))
        assertTrue(dhikr247.getJSONArray("count_variants").getJSONObject(0).getString("count").contains("ثَلَاثَ"))

        val morningEvening = item(192).getString("default_count")
        assertTrue(morningEvening.contains("100 مرة في اليوم"))
        assertTrue(morningEvening.contains("حين يصبح وحين يمسي"))
        listOf(272, 278, 279, 280, 281, 282).forEach { id ->
            val record = item(id)
            assertEquals(1, record.getJSONObject("count_settings").getJSONObject("default").getInt("value"))
            assertTrue(record.getJSONObject("count_settings").getJSONObject("default").getBoolean("flexible"))
            assertTrue(record.getString("default_count").contains("لا يثبت"))
            assertTrue(record.has("quality_review"))
        }

        val blankNamed = item(342)
        assertEquals("", blankNamed.getString("name"))
        assertTrue(blankNamed.getString("text").startsWith("اللَّهُمَّ عَافِنِي فِي بَدَنِي"))
        assertTrue(blankNamed.getJSONObject("quality_review").getString("note").contains("20428"))
        assertTrue(blankNamed.getJSONObject("quality_review").getString("note").contains("20430"))
        assertEquals("pending", blankNamed.getJSONObject("quality_review").getString("status"))
        assertTrue(blankNamed.getJSONObject("quality_review").getString("note").contains("الاسم الفارغ"))
        assertFalse(blankNamed.has("duplicateOf"))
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
    fun importerRejectsDeclaredTotalThatDoesNotMatchActualItems() {
        val invalidRoot = JSONObject(originalSourceFile().readText(Charsets.UTF_8))
        invalidRoot.put("total_unique_items", invalidRoot.getInt("total_unique_items") - 1)
        val invalid = invalidRoot.toString()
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
    fun repetitionParserPreservesLegacyAlternativesAndOpenEndedCounts() {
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
        assertEquals(null, third.ijtihadiCount)
    }

    @Test
    fun repetitionParserDoesNotSynthesizeAnIjtihadiCount() {
        assertEquals(null, AzkarEncyclopediaJsonImporter.parseRepetition("أربع مرات").ijtihadiCount)
        assertEquals(null, AzkarEncyclopediaJsonImporter.parseRepetition("ثلاث مرات").ijtihadiCount)
        assertEquals(null, AzkarEncyclopediaJsonImporter.parseRepetition("عدد مفتوح").ijtihadiCount)
    }

    @Test
    fun importerDoesNotSynthesizeIjtihadiCountsFromSourceDefaults() {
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
