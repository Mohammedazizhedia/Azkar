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
class AzkarEncyclopediaAssetImportTest {
    @Test
    fun QuranWrappersAreCanonicalInMasterRowsAndEveryBySheetProjectionMatches() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val root = JSONObject(
            context.assets.open("content/azkar-encyclopedia-v11.source.json")
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
        )
        val items = root.getJSONArray("master_items")
        val masterTexts = buildSet {
            var masterPairs = 0
            val legacyReferencedPassage = Regex("""\{[^{}]+\}\s*\[[^\]]+[:：]\s*[^\]]+\]""")
            for (index in 0 until items.length()) {
                val text = items.getJSONObject(index).optString("text")
                add(text)
                assertFalse("Legacy Quran wrapper remains in master ID ${items.getJSONObject(index).optInt("id")}",
                    legacyReferencedPassage.containsMatchIn(text))
                masterPairs += Regex("﴿[^﴿﴾]+﴾").findAll(text).count()
            }
            assertEquals(144, masterPairs)
        }

        val bySheet = root.getJSONObject("by_sheet")
        var projectionRows = 0
        var projectionPairs = 0
        for (sheetIndex in 0 until bySheet.length()) {
            val entries = bySheet.getJSONArray(bySheet.names().getString(sheetIndex))
            for (entryIndex in 0 until entries.length()) {
                val entry = entries.optJSONObject(entryIndex) ?: continue
                if (entry.optString("type") != "item") continue
                val text = entry.optString("text")
                projectionRows++
                assertTrue("by_sheet projection must exactly match a master_items body", masterTexts.contains(text))
                assertFalse("Legacy Quran wrapper remains in by_sheet", text.contains("{") || text.contains("}"))
                projectionPairs += Regex("﴿[^﴿﴾]+﴾").findAll(text).count()
            }
        }
        assertEquals(638, projectionRows)
        assertEquals(313, projectionPairs)
    }

    @Test
    fun bundledV11SourceImportsOnlyAdhkarAndLeavesSurahAlMulkForMushaf() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val json = context.assets.open("content/azkar-encyclopedia-v11.source.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val master = JSONObject(json).getJSONArray("master_items")
        val surahAlMulk = (0 until master.length())
            .map { master.getJSONObject(it) }
            .single { it.getInt("id") == 69 }

        assertTrue(surahAlMulk.getString("text").contains("الملك"))

        val imported = AzkarEncyclopediaJsonImporter.importDraft(json, "asset-v11-test")

        assertEquals(288, imported.dhikr.size)
        assertEquals(347, imported.placements.size)
        assertEquals(25, imported.placements.mapNotNull { it.sectionId }.distinct().size)
        assertTrue(imported.placements.all { it.sectionId != null })
        assertFalse(imported.dhikr.any { it.id == "encyclopedia-v11-069" })
        assertFalse(imported.dhikr.any { it.id == "encyclopedia-v11-196" })
        assertFalse(imported.placements.any { it.sourceItemId == 69 || it.sourceItemId == 196 })
        assertTrue(imported.dhikr.none { it.bodyAr.contains("حقل نوع المادة") })
        assertTrue(imported.placements.any {
            it.sectionTitleAr == "مقترح — أدعية القرآن" && it.sectionId?.startsWith("proposed-") == true
        })
        assertEquals(null, imported.dhikr.single { it.id == "encyclopedia-v11-262" }.virtueAr)
        assertEquals(null, imported.dhikr.single { it.id == "encyclopedia-v11-263" }.virtueAr)
        assertEquals(BatchStatus.DRAFT, imported.batch.status)
    }
}
