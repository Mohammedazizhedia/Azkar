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
class AzkarEncyclopediaV13AssetImportTest {
    @Test
    fun bundledV13SourceImportsOfficialContentAndPreservesV12LineageIds() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val json = context.assets.open("content/azkar-encyclopedia-v13.source.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(json)

        assertEquals("azkar-encyclopedia-v13", root.getJSONObject("update_metadata").getString("dataset_id"))
        assertEquals(15, root.getJSONObject("update_metadata").getInt("revision"))
        assertEquals(452, root.getInt("total_master_records"))
        assertEquals(439, root.getInt("total_unique_items"))
        assertEquals(29, root.getJSONObject("group_catalog_summary").getInt("group_count"))
        assertEquals(651, root.getJSONObject("group_catalog_summary").getInt("runtime_membership_reference_count"))
        assertTrue(AzkarEncyclopediaJsonImporter.isSourceFormat(json))

        val imported = AzkarEncyclopediaJsonImporter.importDraft(json, "asset-v13-test")
        assertEquals("encyclopedia-v13", imported.contentVersion)
        assertEquals(439, imported.dhikr.size)
        assertEquals(649, imported.placements.size)
        assertEquals(27, imported.placements.mapNotNull { it.sectionId }.distinct().size)
        assertEquals(108, imported.placements.flatMap { it.subgroupIds }.distinct().size)
        val prayer = imported.placements.filter { it.sectionId == "group_021" }
        assertEquals(24, prayer.size)
        assertEquals(6, prayer.flatMap { it.subgroupIds }.distinct().size)
        assertEquals(24, prayer.map { it.dhikrId }.distinct().size)
        assertFalse(imported.placements.any { it.sectionId in setOf("group_018", "group_022") })

        // V13 is based on V12: retain lineage IDs so existing user progress remains addressable.
        assertTrue(imported.dhikr.any { it.id == "encyclopedia-v12-001" })
        assertTrue(imported.dhikr.any { it.id == "encyclopedia-v12-475" })
        assertFalse(imported.dhikr.any { it.id in setOf("encyclopedia-v12-472", "encyclopedia-v12-473") })
        assertTrue(imported.placements.any { it.sourceItemId == 475 && it.sectionId == "group_029" })
        assertTrue(imported.dhikr.all { it.id.startsWith("encyclopedia-v12-") })
    }
}
