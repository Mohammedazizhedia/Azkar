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
        assertEquals(579, imported.placements.size)
        assertEquals(28, imported.placements.mapNotNull { it.sectionId }.distinct().size)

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
