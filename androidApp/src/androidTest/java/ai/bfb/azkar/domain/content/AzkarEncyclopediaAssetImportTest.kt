package ai.bfb.azkar.domain.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AzkarEncyclopediaAssetImportTest {
    @Test
    fun legacyV11MatrixSourceRemainsImportableWithoutBundlingAnOldEncyclopediaCopy() {
        val body = "سُبْحَانَ اللَّهِ"
        val json = """
            {
              "title": "موسوعة الأذكار V11 legacy fixture",
              "total_unique_items": 1,
              "sheets": ["أذكار الصباح"],
              "master_items": [{
                "id": 1,
                "name": "",
                "text": "$body",
                "benefit": "",
                "source": "رواية صحيحة",
                "reliability": "موثوق",
                "default_count": "ثلاث مرات",
                "groups": ["أذكار الصباح"],
                "editorialStatus": "verified"
              }],
              "by_sheet": {
                "أذكار الصباح": [
                  {"type": "section", "title": "أذكار الصباح"},
                  {"type": "item", "text": "$body"}
                ]
              }
            }
        """.trimIndent()

        assertTrue(AzkarEncyclopediaJsonImporter.isSourceFormat(json))
        val imported = AzkarEncyclopediaJsonImporter.importDraft(json, "legacy-v11-fixture")
        assertEquals("encyclopedia-v11-001", imported.dhikr.single().id)
        assertEquals("", imported.dhikr.single().titleAr)
        assertEquals(1, imported.placements.size)
        assertEquals("morning", imported.placements.single().sectionId)
    }
}
