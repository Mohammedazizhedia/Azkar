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
        val source = File("src/main/assets/content/azkar-encyclopedia-v12.source.json")
        return source.takeIf { it.isFile }
            ?: error("The approved V12 encyclopedia source asset was not found.")
    }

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

        val nightPrayer = imported.dhikr.single { it.id == "encyclopedia-v12-449" }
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
        assertTrue(imported.dhikr.any { it.id == "encyclopedia-v12-198" })
        assertFalse(imported.dhikr.any { it.id == "encyclopedia-v12-342" })
        assertEquals(1, imported.dhikr.count { it.id == "encyclopedia-v12-198" })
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
        assertFalse(imported.dhikr.any { it.id == "encyclopedia-v12-342" })
        assertTrue(imported.dhikr.any { it.id == "encyclopedia-v12-198" })
        assertEquals(649, imported.placements.map { it.id }.distinct().size)
    }

    @Test
    fun approvedV12SourceImportsAllCanonicalRecordsAndSourceMemberships() {
        val sourceText = originalSourceFile().readText(Charsets.UTF_8)
        val root = JSONObject(sourceText)
        assertTrue(AzkarEncyclopediaJsonImporter.isSourceFormat(sourceText))
        val imported = AzkarEncyclopediaJsonImporter.importDraft(sourceText, "azkar-encyclopedia-v12-test")
        assertEquals(JSONObject(sourceText).getInt("total_unique_items"), imported.dhikr.size)
        assertEquals(JSONObject(sourceText).getJSONObject("group_catalog_summary").getInt("runtime_membership_reference_count"), imported.placements.size)
        assertEquals(imported.placements.size, imported.placements.map { it.sectionId to it.dhikrId }.distinct().size)
        assertEquals(root.getJSONObject("group_catalog_summary").getInt("group_count"), imported.placements.mapNotNull { it.sectionId }.distinct().size)
        assertEquals(root.getJSONObject("group_catalog_summary").getInt("group_count"), imported.groupOrder.size)
        assertEquals("group_001", imported.groupOrder.first())
        assertEquals(JSONObject(sourceText).getJSONObject("subgroup_catalog_summary").getInt("subgroup_count"), imported.placements.flatMap { it.subgroupIds }.distinct().size)
        assertEquals(expectedImportedBlankNameCount(root), imported.dhikr.count { it.titleAr.isBlank() })
        assertEquals(BatchStatus.DRAFT, imported.batch.status)
        assertTrue(imported.dhikr.all { it.bodyAr.isNotBlank() && it.referenceText?.isNotBlank() == true })
        assertTrue(imported.placements.none { it.sectionTitleAr.orEmpty().contains("خصائص التطبيق") })
        assertEquals("encyclopedia-v12", imported.contentVersion)
    }

    @Test
    fun v12RuntimeGroupCatalogExactlyMatchesCanonicalMasterMemberships() {
        val root = JSONObject(originalSourceFile().readText(Charsets.UTF_8))
        val master = root.getJSONArray("master_items")
        val masterIds = (0 until master.length()).map { master.getJSONObject(it).getInt("id") }.toSet()
        val masterPairs = buildList {
            for (index in 0 until master.length()) {
                val item = master.getJSONObject(index)
                val groups = item.getJSONArray("group_ids")
                for (groupIndex in 0 until groups.length()) add(groups.getString(groupIndex) to item.getInt("id"))
            }
        }
        val catalog = root.getJSONArray("group_catalog")
        val catalogPairs = buildList {
            for (groupIndex in 0 until catalog.length()) {
                val group = catalog.getJSONObject(groupIndex)
                val ids = group.getJSONArray("item_ids")
                for (itemIndex in 0 until ids.length()) {
                    val itemId = ids.getInt(itemIndex)
                    assertTrue("group ${group.getString("id")} references missing master item $itemId", itemId in masterIds)
                    add(group.getString("id") to itemId)
                }
            }
        }
        assertEquals(root.getInt("total_master_records"), master.length())
        assertEquals(master.length(), masterIds.size)
        assertEquals(root.getJSONObject("group_catalog_summary").getInt("runtime_membership_reference_count"), masterPairs.size)
        assertEquals(masterPairs.size, catalogPairs.size)
        assertEquals(catalogPairs.size, catalogPairs.distinct().size)
        assertEquals(masterPairs.toSet(), catalogPairs.toSet())
        assertEquals(root.getJSONObject("group_catalog_summary").getInt("group_count"), catalog.length())
    }

    @Test
    fun v12SubgroupReferencesAreUniqueAndResolveWithoutDroppingParentMemberships() {
        val root = JSONObject(originalSourceFile().readText(Charsets.UTF_8))
        val master = root.getJSONArray("master_items")
        val masterIds = (0 until master.length()).map { master.getJSONObject(it).getInt("id") }.toSet()
        val groupCatalog = root.getJSONArray("group_catalog")
        val groupItemsById = buildMap {
            for (index in 0 until groupCatalog.length()) {
                val group = groupCatalog.getJSONObject(index)
                val ids = group.getJSONArray("item_ids")
                put(group.getString("id"), (0 until ids.length()).map { ids.getInt(it) }.toSet())
            }
        }
        val catalog = root.getJSONArray("subgroup_catalog")
        val subgroupIds = mutableListOf<String>()
        var subgroupReferenceCount = 0
        var sourceSubgroupCount = 0
        var curatedSubgroupCount = 0
        for (parentIndex in 0 until catalog.length()) {
            val parent = catalog.getJSONObject(parentIndex)
            val parentId = parent.getString("group_id")
            val parentItemIds = groupItemsById[parentId]
                ?: error("subgroup parent $parentId must exist")
            val coveredItemIds = mutableSetOf<Int>()
            val subgroups = parent.getJSONArray("subgroups")
            for (subgroupIndex in 0 until subgroups.length()) {
                val subgroup = subgroups.getJSONObject(subgroupIndex)
                subgroupIds += subgroup.getString("id")
                if (subgroup.optString("origin") == "curated_runtime") curatedSubgroupCount++ else sourceSubgroupCount++
                val itemIds = subgroup.getJSONArray("item_ids")
                val subgroupItems = (0 until itemIds.length()).map { itemIds.getInt(it) }
                assertEquals("subgroup ${subgroup.getString("id")} contains duplicate item IDs",
                    subgroupItems.size, subgroupItems.distinct().size)
                for (itemId in subgroupItems) {
                    assertTrue("subgroup ${subgroup.getString("id")} references missing item $itemId", itemId in masterIds)
                    assertTrue("subgroup ${subgroup.getString("id")} contains item $itemId outside parent $parentId",
                        itemId in parentItemIds)
                    coveredItemIds += itemId
                    subgroupReferenceCount++
                }
            }
            val unassigned = parent.optJSONArray("unassigned_item_ids") ?: org.json.JSONArray()
            val unassignedIds = (0 until unassigned.length()).map { unassigned.getInt(it) }
            assertEquals("parent $parentId has duplicate unassigned item IDs",
                unassignedIds.size, unassignedIds.distinct().size)
            assertTrue("parent $parentId has unassigned IDs outside its membership",
                unassignedIds.all { it in parentItemIds })
            coveredItemIds += unassignedIds
            assertEquals("subgroup projection must cover all parent items for $parentId",
                parentItemIds, coveredItemIds)
        }
        assertEquals(root.getJSONObject("subgroup_catalog_summary").getInt("subgroup_count"), subgroupIds.size)
        assertEquals(subgroupIds.size, subgroupIds.distinct().size)
        assertEquals(root.getJSONObject("subgroup_catalog_summary").getInt("source_derived_subgroup_count"), sourceSubgroupCount)
        assertEquals(subgroupIds.size - sourceSubgroupCount, curatedSubgroupCount)
        val subgroupSummary = root.getJSONObject("subgroup_catalog_summary")
        assertEquals(subgroupSummary.getInt("explicit_subgroup_memberships"), subgroupReferenceCount)
        val curatedMemberships = (0 until catalog.length()).sumOf { parentIndex ->
            val children = catalog.getJSONObject(parentIndex).getJSONArray("subgroups")
            (0 until children.length()).filter { children.getJSONObject(it).optString("origin") == "curated_runtime" }
                .sumOf { children.getJSONObject(it).getJSONArray("item_ids").length() }
        }
        assertEquals(subgroupSummary.getInt("curated_runtime_subgroup_memberships"), curatedMemberships)
        val unassignedCount = (0 until catalog.length()).sumOf { parentIndex ->
            catalog.getJSONObject(parentIndex).optJSONArray("unassigned_item_ids")?.length() ?: 0
        }
        assertEquals(subgroupSummary.getInt("group_items_without_source_subgroup"), unassignedCount)

        val daily = (0 until catalog.length()).map { catalog.getJSONObject(it) }
            .single { it.getString("group_id") == "group_001" }
        val dailySubgroups = daily.getJSONArray("subgroups")
        fun dailySubgroup(id: String) = (0 until dailySubgroups.length())
            .map { dailySubgroups.getJSONObject(it) }.single { it.getString("id") == id }
        assertEquals(listOf(1, 8, 17, 19, 43, 48, 84, 179),
            (0 until dailySubgroup("group_001_sub_12").getJSONArray("item_ids").length())
                .map { dailySubgroup("group_001_sub_12").getJSONArray("item_ids").getInt(it) })
        assertEquals(listOf(249, 252, 259, 261, 262),
            (0 until dailySubgroup("group_001_sub_13").getJSONArray("item_ids").length())
                .map { dailySubgroup("group_001_sub_13").getJSONArray("item_ids").getInt(it) })
        val purification = (0 until catalog.length()).map { catalog.getJSONObject(it) }
            .single { it.getString("group_id") == "group_027" }
        val purificationSubgroups = purification.getJSONArray("subgroups")
        val wudu = (0 until purificationSubgroups.length()).map { purificationSubgroups.getJSONObject(it) }
            .single { it.getString("id") == "group_027_sub_02" }
        assertEquals(listOf(236, 237),
            (0 until wudu.getJSONArray("item_ids").length()).map { wudu.getJSONArray("item_ids").getInt(it) })
        val postWudu = (0 until master.length()).map { master.getJSONObject(it) }.single { it.getInt("id") == 320 }
        assertTrue(postWudu.getString("text").contains("الْمُتَطَهِّرِينَ"))
        assertTrue(postWudu.getString("source").contains("مُسْلِمٌ (234)"))
        assertTrue(postWudu.getString("source").contains("التِّرْمِذِيُّ (55)"))
        val mealDhikr = (0 until master.length()).map { master.getJSONObject(it) }.single { it.getInt("id") == 412 }
        assertTrue(mealDhikr.getString("text").contains("بِسْمِ اللَّهِ أَوَّلَهُ وَآخِرَهُ"))
        assertTrue(mealDhikr.getString("source").contains("أَبُو دَاوُدَ (3767)"))
        val newCuratedIds = listOf(412, 413, 414, 430, 431, 432, 433, 434, 435, 436, 437, 438, 439, 440, 441, 442, 443, 444, 445)
        newCuratedIds.forEach { id ->
            assertTrue("curated record $id must be present", (0 until master.length()).any { master.getJSONObject(it).getInt("id") == id })
        }
        val newCuratedSubgroups = mapOf(
            "group_026_sub_02" to listOf(412),
            "group_028_sub_02" to listOf(413),
            "group_016_sub_02" to listOf(324)
        )
        newCuratedSubgroups.forEach { (subgroupId, expectedIds) ->
            val actual = (0 until catalog.length()).map { catalog.getJSONObject(it) }
                .flatMap { parent -> (0 until parent.getJSONArray("subgroups").length()).map { parent.getJSONArray("subgroups").getJSONObject(it) } }
                .single { it.getString("id") == subgroupId }
            assertEquals(expectedIds, (0 until actual.getJSONArray("item_ids").length()).map { actual.getJSONArray("item_ids").getInt(it) })
        }
        val prophetsSubgroup = (0 until catalog.length()).map { catalog.getJSONObject(it) }
            .flatMap { parent -> (0 until parent.getJSONArray("subgroups").length()).map { parent.getJSONArray("subgroups").getJSONObject(it) } }
            .single { it.getString("id") == "group_002_sub_07" }
        val completedProphetIds = (0 until prophetsSubgroup.getJSONArray("item_ids").length()).map { prophetsSubgroup.getJSONArray("item_ids").getInt(it) }
        assertTrue(completedProphetIds.containsAll((430..445).toList()))
        assertEquals(root.getJSONObject("prophet_dua_coverage_audit").getInt("current_indexed_positions"), completedProphetIds.size)
        val istighfarParent = (0 until catalog.length()).map { catalog.getJSONObject(it) }.single { it.getString("group_id") == "group_010" }
        val istighfarSubgroup = (0 until istighfarParent.getJSONArray("subgroups").length())
            .map { istighfarParent.getJSONArray("subgroups").getJSONObject(it) }.single { it.getString("id") == "group_010_sub_04" }
        assertTrue((0 until istighfarSubgroup.getJSONArray("item_ids").length()).any { istighfarSubgroup.getJSONArray("item_ids").getInt(it) == 342 })
        val expandedSubgroupIds = listOf(
            "group_002_sub_02", "group_002_sub_03", "group_002_sub_04",
            "group_005_sub_03", "group_005_sub_04", "group_005_sub_05",
            "group_006_sub_03", "group_006_sub_04", "group_006_sub_05", "group_006_sub_06",
            "group_018_sub_01", "group_018_sub_02", "group_018_sub_03"
        ).toSet()
        val allSubgroups = (0 until catalog.length()).flatMap { parent ->
            val children = catalog.getJSONObject(parent).getJSONArray("subgroups")
            (0 until children.length()).map { children.getJSONObject(it).getString("id") }
        }.toSet()
        assertTrue(allSubgroups.containsAll(expandedSubgroupIds))
    }

    @Test
    fun v12CanonicalRecordsKeepRequiredEvidenceAndCountMetadata() {
        val root = JSONObject(originalSourceFile().readText(Charsets.UTF_8))
        val master = root.getJSONArray("master_items")
        assertEquals(root.getInt("total_unique_items"), master.length() - (0 until master.length()).count { master.getJSONObject(it).has("duplicateOf") })
        for (index in 0 until master.length()) {
            val item = master.getJSONObject(index)
            val id = item.getInt("id")
            listOf("text", "plain_text", "source", "default_count").forEach { field ->
                assertTrue("item $id is missing $field", item.optString(field).isNotBlank())
            }
            assertTrue("item $id has no source IDs", (item.optJSONArray("source_ids")?.length() ?: 0) > 0)
            if (!item.has("duplicateOf")) {
                assertTrue("canonical item has no group membership", (item.optJSONArray("group_ids")?.length() ?: 0) > 0)
            } else {
                assertTrue("alias points to a missing canonical item",
                    (0 until master.length()).any { master.getJSONObject(it).getInt("id") == item.getInt("duplicateOf") })
            }
            assertTrue("item $id has no editorial status", item.optString("editorialStatus").isNotBlank())
            assertTrue("item $id has no count settings", item.has("count_settings") && !item.isNull("count_settings"))
            assertTrue("item $id has no editorial review", item.has("editorial_review") && !item.isNull("editorial_review"))
        }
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
    fun v12DuplicateAliasesResolveToOneCanonicalDhikrAndUnionPlacements() {
        val source = JSONObject(originalSourceFile().readText(Charsets.UTF_8))
        val imported = AzkarEncyclopediaJsonImporter.importDraft(source.toString(), "v12-duplicate-resolution-test")
        val ids = imported.dhikr.map { it.id }.toSet()
        val master = source.getJSONArray("master_items")
        val aliases = (0 until master.length()).map { master.getJSONObject(it) }.filter { it.has("duplicateOf") }
        val aliasIds = aliases.map { it.getInt("id") }.toSet()
        val canonicalIds = aliases.map { it.getInt("duplicateOf") }.toSet()
        aliasIds.forEach { aliasId ->
            val aliasKey = "encyclopedia-v12-" + aliasId.toString().padStart(3, '0')
            assertFalse("duplicate source row must not create a second canonical dhikr", aliasKey in ids)
        }
        canonicalIds.forEach { canonicalId ->
            val canonicalKey = "encyclopedia-v12-" + canonicalId.toString().padStart(3, '0')
            assertTrue("canonical target must remain", canonicalKey in ids)
        }
        assertTrue("record 342 remains independently importable while review is pending", "encyclopedia-v12-342" in ids)
        val runtimeRefs = source.getJSONObject("group_catalog_summary").getInt("runtime_membership_reference_count")
        assertEquals(runtimeRefs, imported.placements.size)
        assertEquals(imported.placements.size, imported.placements.map { it.sectionId to it.dhikrId }.distinct().size)
        assertTrue(imported.placements.none { it.sourceItemId in aliasIds })
        val canonical225 = (0 until source.getJSONArray("master_items").length())
            .map { source.getJSONArray("master_items").getJSONObject(it) }.single { it.getInt("id") == 225 }
        val alias305 = (0 until source.getJSONArray("master_items").length())
            .map { source.getJSONArray("master_items").getJSONObject(it) }.single { it.getInt("id") == 305 }
        assertEquals(225, alias305.getInt("duplicateOf"))
        assertEquals(listOf(225, 305), (0 until canonical225.getJSONArray("source_ids").length())
            .map { canonical225.getJSONArray("source_ids").getInt(it) })
        assertTrue(alias305.getString("text").isNotBlank())
        assertEquals("دعاء النوم", alias305.getString("name"))
        assertTrue(canonical225.getString("source_benefit_original").contains("سَاحِرٍ"))
        assertFalse(canonical225.getString("benefit").contains("سَاحِرٍ"))
        assertEquals(1, imported.dhikr.count { it.id == "encyclopedia-v12-225" })
        val canonicalPlacements = imported.placements.filter { it.dhikrId == "encyclopedia-v12-225" }
        assertEquals(3, canonicalPlacements.size)
        assertTrue(canonicalPlacements.any { it.sectionId == "group_011" })
        val catalog = source.getJSONArray("group_catalog")
        assertEquals(source.getJSONObject("group_catalog_summary").getInt("runtime_membership_reference_count"),
            (0 until catalog.length()).sumOf { catalog.getJSONObject(it).getJSONArray("item_ids").length() })
    }

    @Test
    fun v12QualityCorrectionsPreserveOriginalEvidenceAndExposeSafeCounts() {
        val root = JSONObject(originalSourceFile().readText(Charsets.UTF_8))
        val master = root.getJSONArray("master_items")
        fun item(id: Int) = (0 until master.length()).map { master.getJSONObject(it) }.single { it.getInt("id") == id }
        assertEquals(388, root.getInt("total_source_records"))
        assertEquals(422, root.getInt("total_master_records"))
        assertEquals(root.getInt("total_unique_items"), master.length() - (0 until master.length()).count { master.getJSONObject(it).has("duplicateOf") })
        assertTrue(item(342).getString("text").startsWith("اللَّهُمَّ عَافِنِي فِي بَدَنِي"))
        assertTrue(item(342).getString("source_text_original").contains(" / "))
        val oneHundred = item(191).getJSONObject("count_settings").getJSONObject("default")
        assertEquals(listOf(10, 100), (0 until oneHundred.getJSONArray("options").length()).map { oneHundred.getJSONArray("options").getInt(it) })
        assertEquals(3, item(191).getJSONObject("count_settings").getJSONObject("ijtihadi").getInt("value"))
        val open = item(247).getJSONObject("count_settings").getJSONObject("default")
        assertTrue(open.getBoolean("flexible"))
        assertTrue(item(247).getString("source_default_count_original").contains("ثَلَاثَ"))
        listOf(278, 279, 280, 281, 282).forEach { id ->
            assertTrue(item(id).getString("default_count").contains("لا يثبت"))
            assertTrue(item(id).has("source_name_original"))
        }
        assertEquals(listOf(342), (0 until root.getJSONObject("quality_resolution_audit").getJSONArray("quality_followup_record_ids").length())
            .map { root.getJSONObject("quality_resolution_audit").getJSONArray("quality_followup_record_ids").getInt(it) })
        assertEquals(true, root.getJSONObject("quality_resolution_audit").getBoolean("non_destructive"))
        val noFixedCountIds = listOf(6, 27, 40, 71, 72, 79, 84, 105, 107, 110, 113, 121, 125, 127, 136, 147, 148, 166, 169, 171, 172, 173, 223, 240, 251, 257, 312, 313, 326, 334, 351, 366, 249, 252, 259, 261)
        noFixedCountIds.forEach { id ->
            assertEquals("item $id should default to one without a sourced fixed count", 1, item(id).getInt("numeric_count"))
            assertTrue("item $id must preserve its source default", item(id).getString("source_default_count_original").isNotBlank())
            assertTrue("item $id must preserve original count variants", item(id).getJSONArray("count_variants").length() > 0)
        }
        listOf(136, 223, 257).forEach { id ->
            assertEquals("item $id explicit ijtihadi count must remain separate", 3, item(id).getInt("ijtihadi_count"))
            assertEquals(3, item(id).getJSONObject("count_settings").getJSONObject("ijtihadi").getInt("value"))
        }
        listOf(249, 252, 259, 261).forEach { id ->
            assertTrue("item $id must preserve the source benefit", item(id).getString("source_benefit_original").isNotBlank())
        }
        assertFalse(item(261).getString("benefit").contains("السحر"))
        assertFalse(item(261).getString("benefit").contains("الشياطين"))
        assertFalse(item(262).getString("benefit").contains("السحر"))
        assertFalse(item(262).getString("benefit").contains("الْمَسِّ"))
    }

    @Test
    fun importedQualityRecordsUseOpenCountsAndPreserveExplicitIjtihadiTargets() {
        val source = originalSourceFile().readText(Charsets.UTF_8)
        val imported = AzkarEncyclopediaJsonImporter.importDraft(source, "v12-quality-counts-test")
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
            imported.dhikr.single { it.id == "encyclopedia-v12-198" }.bodyAr)
        assertTrue(imported.dhikr.any { it.id == "encyclopedia-v12-342" })
        assertEquals(3, imported.placements.single { it.sourceItemId == 342 }.repetition.defaultCount)
    }

    @Test
    fun v12AllQualityFollowupsHaveExplicitNonDestructiveResolutions() {
        val root = JSONObject(originalSourceFile().readText(Charsets.UTF_8))
        val audit = root.getJSONObject("quality_resolution_audit")
        val resolvedIds = listOf(52, 159, 191, 192, 247, 272, 278, 279, 280, 281, 282, 305)
        assertEquals(listOf(342), (0 until audit.getJSONArray("quality_followup_record_ids").length())
            .map { audit.getJSONArray("quality_followup_record_ids").getInt(it) })
        assertEquals(resolvedIds, (0 until audit.getJSONArray("resolved_quality_followup_record_ids").length())
            .map { audit.getJSONArray("resolved_quality_followup_record_ids").getInt(it) })
        assertEquals(12, audit.getJSONArray("quality_followup_resolutions").length())
        assertFalse(audit.getBoolean("completed"))
        assertTrue(audit.getBoolean("non_destructive"))
        assertFalse(audit.getBoolean("group_membership_changed"))

        val pending342 = (0 until root.getJSONArray("master_items").length())
            .map { root.getJSONArray("master_items").getJSONObject(it) }.single { it.getInt("id") == 342 }
        assertEquals("pending", pending342.getJSONObject("quality_review").getString("status"))
        assertFalse(pending342.has("duplicateOf"))
        val resolutions = audit.getJSONArray("quality_followup_resolutions")
        assertEquals(resolvedIds, (0 until resolutions.length()).map {
            resolutions.getJSONObject(it).getInt("record_id")
        })
        for (index in 0 until resolutions.length()) {
            val resolution = resolutions.getJSONObject(index)
            assertEquals("resolved", resolution.getString("status"))
            assertTrue(resolution.getString("resolution_code").isNotBlank())
            assertTrue(resolution.getString("note").isNotBlank())
            assertTrue(resolution.getBoolean("source_evidence_preserved"))
        }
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
    fun bundledV12SourceImportsTheFullMatrixWithStableSourceGroupIds() {
        val source = originalSourceFile().readText(Charsets.UTF_8)
        val imported = AzkarEncyclopediaJsonImporter.importDraft(source, "v12-bundled-source-test")
        val root = JSONObject(source)
        assertEquals(root.getInt("total_unique_items"), imported.dhikr.size)
        assertEquals(root.getJSONObject("group_catalog_summary").getInt("runtime_membership_reference_count"), imported.placements.size)
        assertEquals(root.getJSONObject("group_catalog_summary").getInt("runtime_membership_reference_count"), imported.placements.count { it.sectionId != null })
        assertEquals(root.getJSONObject("group_catalog_summary").getInt("group_count"), imported.placements.mapNotNull { it.sectionId }.distinct().size)
        assertTrue(imported.placements.any { it.sectionId == "group_001" })
        assertTrue(imported.placements.any { it.subgroupIds.contains("group_001_sub_01") })
        assertEquals(expectedImportedBlankNameCount(root), imported.dhikr.count { it.titleAr.isBlank() })
        assertEquals(BatchStatus.DRAFT, imported.batch.status)
    }

    @Test
    fun v12SourceRecordsAreImportedByTheirCanonicalIdsWithoutV11OnlyFiltering() {
        val sourceText = originalSourceFile().readText(Charsets.UTF_8)
        val sourceItems = JSONObject(sourceText).getJSONArray("master_items")
        val imported = AzkarEncyclopediaJsonImporter.importDraft(sourceText, "v12-quran-routing-test")
        val importedIds = imported.dhikr.map { it.id }.toSet()
        assertEquals(JSONObject(sourceText).getInt("total_unique_items"), imported.dhikr.size)
        listOf(69, 196).forEach { sourceId ->
            if ((0 until sourceItems.length()).any { sourceItems.getJSONObject(it).optInt("id") == sourceId }) {
                assertTrue("V12 source item $sourceId must not be filtered by a V11-only exception",
                    "encyclopedia-v12-${sourceId.toString().padStart(3, '0')}" in importedIds)
            }
        }
        assertEquals(BatchStatus.DRAFT, imported.batch.status)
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
