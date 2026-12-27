package ai.bfb.azkar.domain.content

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AzkarEncyclopediaV12AssetImportTest {
    @Test
    fun bundledV12SourceImportsCanonicalDhikrAndPreservesGroupPlacements() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val json = context.assets.open("content/azkar-encyclopedia-v12.source.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(json)
        assertEquals(401, root.getInt("total_unique_items"))
        assertEquals(388, root.getInt("total_source_records"))
        assertEquals(412, root.getInt("total_master_records"))
        assertEquals(412, root.getJSONArray("master_items").length())
        assertEquals(28, root.getJSONArray("group_catalog").length())
        assertEquals(612, (0 until root.getJSONArray("group_catalog").length()).sumOf { index ->
            root.getJSONArray("group_catalog").getJSONObject(index).getJSONArray("item_ids").length()
        })
        assertEquals(109, (0 until root.getJSONArray("subgroup_catalog").length()).sumOf { index ->
            root.getJSONArray("subgroup_catalog").getJSONObject(index).getJSONArray("subgroups").length()
        })
        assertTrue(AzkarEncyclopediaJsonImporter.isSourceFormat(json))

        val imported = AzkarEncyclopediaJsonImporter.importDraft(json, "asset-v12-test")
        assertEquals(401, imported.dhikr.size)
        assertEquals(612, imported.placements.size)
        assertEquals(28, imported.placements.mapNotNull { it.sectionId }.distinct().size)
        assertEquals(109, imported.placements.flatMap { it.subgroupIds }.distinct().size)
        assertFalse(imported.dhikr.any { it.id in setOf("encyclopedia-v12-052", "encyclopedia-v12-159", "encyclopedia-v12-305", "encyclopedia-v12-344") })
        assertEquals(612, imported.placements.map { it.sectionId to it.dhikrId }.distinct().size)
        assertEquals("encyclopedia-v12", imported.contentVersion)
        assertEquals(39, imported.dhikr.count { it.titleAr.isBlank() })
        assertTrue(imported.placements.any { it.sectionId == "group_001" })
        assertTrue(imported.placements.any { it.subgroupIds.contains("group_001_sub_01") })
        assertEquals(2, imported.placements.first { it.sourceItemId == 191 && it.sectionId == "group_001" }.subgroupIds.size)
        assertEquals("", imported.dhikr.single { it.id == "encyclopedia-v12-4" }.titleAr)
        val multiPart = imported.placements.first { it.sourceItemId == 207 }.repetition
        assertTrue(multiPart.requiresComponentCounts)
        assertEquals(listOf(3, 1), multiPart.defaultComponents.map { it.value })
        val explicitIjtihadi = imported.placements.first { it.sourceItemId == 12 }.repetition
        assertEquals(3, explicitIjtihadi.ijtihadiCount)
        val fallbackIjtihadi = imported.placements.first { it.sourceItemId == 1 }.repetition
        assertEquals(null, fallbackIjtihadi.ijtihadiCount)

        assertEquals(
            EditorialStatus.VERIFIED,
            imported.dhikr.single { it.id == "encyclopedia-v12-17" }.editorialStatus
        )
        assertEquals(
            EditorialStatus.VERIFIED,
            imported.dhikr.single { it.id == "encyclopedia-v12-330" }.editorialStatus
        )
        assertEquals(
            EditorialStatus.VERIFIED,
            imported.dhikr.single { it.id == "encyclopedia-v12-333" }.editorialStatus
        )
        assertEquals(
            EditorialStatus.VERIFIED,
            imported.dhikr.single { it.id == "encyclopedia-v12-343" }.editorialStatus
        )
        assertEquals(
            EditorialStatus.VERIFIED,
            imported.dhikr.single { it.id == "encyclopedia-v12-177" }.editorialStatus
        )
        assertEquals(
            EditorialStatus.VERIFIED,
            imported.dhikr.single { it.id == "encyclopedia-v12-179" }.editorialStatus
        )
        assertEquals(
            EditorialStatus.VERIFIED,
            imported.dhikr.single { it.id == "encyclopedia-v12-181" }.editorialStatus
        )
        assertEquals(
            EditorialStatus.VERIFIED,
            imported.dhikr.single { it.id == "encyclopedia-v12-203" }.editorialStatus
        )
        assertEquals(
            EditorialStatus.VERIFIED,
            imported.dhikr.single { it.id == "encyclopedia-v12-217" }.editorialStatus
        )
        assertEquals(
            EditorialStatus.VERIFIED,
            imported.dhikr.single { it.id == "encyclopedia-v12-219" }.editorialStatus
        )
        assertEquals(
            EditorialStatus.VERIFIED,
            imported.dhikr.single { it.id == "encyclopedia-v12-229" }.editorialStatus
        )

        assertEquals(
            EditorialStatus.USER_SUBMITTED_UNVERIFIED,
            imported.dhikr.single { it.id == "encyclopedia-v12-366" }.editorialStatus
        )
        assertEquals(
            EditorialStatus.IJTIHAD,
            imported.dhikr.single { it.id == "encyclopedia-v12-373" }.editorialStatus
        )
        assertEquals(
            EditorialStatus.VERIFIED,
            imported.dhikr.single { it.id == "encyclopedia-v12-350" }.editorialStatus
        )

        assertEquals(355, imported.dhikr.count { it.editorialStatus == EditorialStatus.VERIFIED })
        assertEquals(0, imported.dhikr.count { it.editorialStatus == EditorialStatus.UNDER_REVIEW })
        assertEquals(39, imported.dhikr.count { it.editorialStatus == EditorialStatus.IJTIHAD })
        assertEquals(0, imported.dhikr.count { it.editorialStatus == EditorialStatus.REJECTED })
        assertEquals(7, imported.dhikr.count { it.editorialStatus == EditorialStatus.USER_SUBMITTED_UNVERIFIED })

        val completedQuranIds = listOf(4, 14, 45, 50, 56, 57, 99, 115, 118, 149, 156, 160, 162, 168, 180)
        completedQuranIds.forEach { sourceId ->
            val body = imported.dhikr.single { it.id == "encyclopedia-v12-$sourceId" }.bodyAr
            assertFalse("Quran text $sourceId still contains an ellipsis", body.contains("..."))
            assertFalse("Quran text $sourceId still contains an ellipsis", body.contains("…"))
        }

        val sourceSheetProjection = root.getJSONObject("source_sheet_projection")
        val prayerSheetRows = sourceSheetProjection.getJSONArray("أذكار وأدعية الصلاة")
        val prayerItems = (0 until prayerSheetRows.length())
            .map { prayerSheetRows.getJSONObject(it) }
            .filter { it.optString("type") == "item" }
        assertEquals(29, prayerItems.size)
        assertEquals((1..29).toList(), prayerItems.map { it.getInt("serial") })
        assertEquals(listOf(17, 18, 19, 20), prayerItems
            .filter { it.optInt("canonical_id") in setOf(210, 409, 410, 411) }
            .map { it.getInt("serial") })
        assertEquals(591, sourceSheetProjection.keys().asSequence()
            .map { sourceSheetProjection.getJSONArray(it) }
            .sumOf { array -> (0 until array.length()).count { array.getJSONObject(it).optString("type") == "item" } })

        val splitPrayerDhikr = setOf(
            "سُبْحَانَ اللَّهِ",
            "الْحَمْدُ لِلَّهِ",
            "اللَّهُ أَكْبَرُ",
            "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ"
        )
        assertTrue(splitPrayerDhikr.all { body -> imported.dhikr.any { it.bodyAr == body } })
        assertTrue(imported.dhikr.all { it.bodyAr.isNotBlank() })

        val groupIcons = root.getJSONArray("group_catalog")
        assertEquals(28, (0 until groupIcons.length()).count {
            groupIcons.getJSONObject(it).optString("icon").isNotBlank()
        })
        val subgroupIcons = root.getJSONArray("subgroup_catalog")
        assertEquals(109, (0 until subgroupIcons.length()).sumOf { index ->
            val subgroups = subgroupIcons.getJSONObject(index).getJSONArray("subgroups")
            (0 until subgroups.length()).count { subgroups.getJSONObject(it).optString("icon").isNotBlank() }
        })
        val prophets = (0 until subgroupIcons.length())
            .map { subgroupIcons.getJSONObject(it) }
            .flatMap { group ->
                val children = group.getJSONArray("subgroups")
                (0 until children.length()).map { children.getJSONObject(it) }
            }.single { it.optString("id") == "group_002_sub_07" }
        assertEquals("🕊️", prophets.getString("icon"))
        assertEquals(38, prophets.getJSONArray("item_ids").length())
        val prophetsIds = (0 until prophets.getJSONArray("item_ids").length())
            .map { prophets.getJSONArray("item_ids").getInt(it) }
        assertEquals(prophetsIds.distinct().size, prophetsIds.size)
        assertFalse(61 in prophetsIds)
        assertFalse(65 in prophetsIds)
        assertTrue(12 in prophetsIds)
        assertTrue(95 in prophetsIds)
        assertTrue(98 in prophetsIds)
        assertTrue(73 in prophetsIds)
        assertTrue(prophetsIds.containsAll(listOf(430, 431, 432, 433, 434, 435)))
        assertTrue(prophets.getJSONObject("item_notes").getString("432").contains("شعيب عليه السلام"))
        assertTrue(prophets.getJSONObject("item_notes").getString("432").contains("لا يثبت لهذا الدعاء عدد مخصوص"))
    }
}
