package ai.bfb.azkar.domain.content

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class AzkarEncyclopediaJsonImporterTest {
    private fun originalSourceFile(): File {
        val candidates = listOf(
            File("../docs/content/source/azkar_encyclopedia.source.v1.json"),
            File("docs/content/source/azkar_encyclopedia.source.v1.json")
        )
        return candidates.firstOrNull { it.isFile }
            ?: error("Original encyclopedia source fixture was not found.")
    }

    @Test
    fun originalSourceImportsWithoutLosingContentTaxonomyOrCountWording() {
        val sourceText = originalSourceFile().readText(Charsets.UTF_8)
        assertTrue(AzkarEncyclopediaJsonImporter.isSourceFormat(sourceText))

        val imported = AzkarEncyclopediaJsonImporter.importDraft(
            sourceText,
            "azkar-encyclopedia-2026-12-05"
        )
        val bundled = ContentPackageJsonCodec.decode(
            File("src/main/assets/content/azkar-encyclopedia-draft.v1.json")
                .readText(Charsets.UTF_8)
        )

        assertEquals(bundled, imported)
        assertEquals(235, imported.dhikr.size)
        assertEquals(235, imported.placements.size)
        assertEquals(BatchStatus.DRAFT, imported.batch.status)
        assertEquals(235, imported.dhikr.count {
            it.editorialStatus == EditorialStatus.USER_SUBMITTED_UNVERIFIED
        })
        assertEquals(
            setOf("morning", "evening", "after_prayer", "sleep", "occasions", "ruqyah", "daily_awrad", "hijab_verses"),
            imported.placements.mapNotNull { it.sectionId }.toSet()
        )
        assertEquals(18, imported.placements.mapNotNull { it.subgroupId }.distinct().size)
        assertEquals(160, imported.placements.count {
            it.repetition.selectionPolicy == CountSelectionPolicy.FIXED
        })
        assertEquals(40, imported.placements.count {
            it.repetition.selectionPolicy == CountSelectionPolicy.USER_SELECTABLE
        })
        assertEquals(35, imported.placements.count {
            it.repetition.selectionPolicy == CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED
        })

        assertEquals(bundled.dhikr.map { Triple(it.id, it.bodyAr, it.virtueAr to it.referenceText) },
            imported.dhikr.map { Triple(it.id, it.bodyAr, it.virtueAr to it.referenceText) })
        assertEquals(bundled.placements.map {
            listOf(
                it.id, it.collection, it.position, it.repetition, it.sectionId,
                it.sectionTitleAr, it.subgroupId, it.subgroupTitleAr, it.sourceItemId
            )
        }, imported.placements.map {
            listOf(
                it.id, it.collection, it.position, it.repetition, it.sectionId,
                it.sectionTitleAr, it.subgroupId, it.subgroupTitleAr, it.sourceItemId
            )
        })
    }

    @Test
    fun importerRejectsDeclaredTotalThatDoesNotMatchActualItems() {
        val invalid = originalSourceFile().readText(Charsets.UTF_8)
            .replaceFirst("\"total\": 235", "\"total\": 234")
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
}
