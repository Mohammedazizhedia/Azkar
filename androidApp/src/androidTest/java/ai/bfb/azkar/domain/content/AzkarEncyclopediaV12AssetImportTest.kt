package ai.bfb.azkar.domain.content

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.assertEquals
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
        assertEquals(388, root.getInt("total_unique_items"))
        assertEquals(388, root.getJSONArray("master_items").length())

        val imported = AzkarEncyclopediaJsonImporter.importDraft(json, "asset-v12-test")
        assertEquals(388, imported.dhikr.size)
        assertEquals(610, imported.placements.size)
        assertEquals(26, imported.placements.mapNotNull { it.sectionId }.distinct().size)


        val prayerPlacements = imported.placements
            .filter { it.sectionId == "after_prayer" }
            .sortedBy { it.position }
        assertEquals(29, prayerPlacements.size)
        assertEquals((1..29).toList(), prayerPlacements.map { it.position })
        assertEquals(17, prayerPlacements.first { it.sourceItemId == 210 }.position)
        assertEquals(18, prayerPlacements.first { it.sourceItemId == 409 }.position)
        assertEquals(19, prayerPlacements.first { it.sourceItemId == 410 }.position)
        assertEquals(20, prayerPlacements.first { it.sourceItemId == 411 }.position)
        assertEquals(591, root.getJSONObject("by_sheet").keys().asSequence()
            .map { root.getJSONObject("by_sheet").getJSONArray(it) }
            .sumOf { array -> (0 until array.length()).count { array.getJSONObject(it).optString("type") == "item" } })

        val splitPrayerDhikr = setOf(
            "سُبْحَانَ اللَّهِ",
            "الْحَمْدُ لِلَّهِ",
            "اللَّهُ أَكْبَرُ",
            "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ"
        )
        assertTrue(splitPrayerDhikr.all { body -> imported.dhikr.any { it.bodyAr == body } })
        assertTrue(imported.dhikr.all { it.bodyAr.isNotBlank() })
    }
}
