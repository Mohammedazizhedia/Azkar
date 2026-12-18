package ai.bfb.azkar.domain.content

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentPackageMergerTest {
    @Test
    fun mergesSupplementalDraftIntoV11WithoutImportingSupersededSources() {
        val v11Source = File("src/main/assets/content/azkar-encyclopedia-v11.source.json")
            .readText(Charsets.UTF_8)
        val v11Package = AzkarEncyclopediaJsonImporter.importDraft(v11Source, "v11-primary-test")
        val supplemental = samplePackage("supplemental", "ذكر إضافي للاختبار", "supplemental-item")

        val merged = ContentPackageMerger.mergeDrafts(
            primary = v11Package,
            secondary = supplemental,
            batchId = "v11-supplemental-merge-test"
        )

        assertEquals(BatchStatus.DRAFT, merged.batch.status)
        assertEquals(289, merged.dhikr.size)
        assertEquals(348, merged.placements.size)
        assertEquals(merged.dhikr.size, merged.dhikr.map { it.bodyAr }.distinct().size)
        assertEquals(merged.dhikr.size, merged.dhikr.map { it.id }.distinct().size)
        assertEquals(merged.placements.size, merged.placements.map { it.id }.distinct().size)
        assertTrue(merged.dhikr.any { it.id == v11Package.dhikr.first().id })
        assertTrue(merged.dhikr.any { it.id == "supplemental-item" })
        assertTrue(merged.placements.all { placement -> merged.dhikr.any { it.id == placement.dhikrId } })
    }

    @Test
    fun mergePreservesPrimaryGroupOrderBeforeAddingAnyNewGroupKeys() {
        val primary = samplePackage("primary", "same text", "primary-id").copy(
            groupOrder = listOf(
                "subgroup:section-primary:subgroup-primary",
                "section:section-primary"
            )
        )
        val secondary = samplePackage("secondary", "same text", "secondary-id")
        val merged = ContentPackageMerger.mergeDrafts(primary, secondary, "merge-test")
        assertEquals(primary.groupOrder, merged.groupOrder)
    }

    @Test
    fun rejectsApprovedInputsAndPreservesExistingPrimaryIdentifiers() {
        val primary = samplePackage("primary", "same text", "primary-id")
        val secondary = samplePackage("secondary", "same text", "secondary-id")
        val merged = ContentPackageMerger.mergeDrafts(primary, secondary, "merge-test")
        assertEquals(listOf("primary-id"), merged.dhikr.map { it.id })
        assertEquals(2, merged.placements.size)
        assertEquals("primary-id", merged.placements.last().dhikrId)
        assertNotEquals(primary.placements.first().id, merged.placements.last().id)
        assertEquals(setOf("section-primary"), merged.placements.map { it.sectionId }.toSet())
        assertEquals(setOf("subgroup-primary"), merged.placements.map { it.subgroupId }.toSet())
        assertEquals(listOf(1, 2), merged.placements.map { it.position })
    }

    private fun samplePackage(batchId: String, body: String, itemId: String): ContentPackage {
        val item = DhikrContent(
            id = itemId,
            titleAr = itemId,
            bodyAr = body,
            provenance = ContentProvenance(ProvenanceKind.USER_FILE, batchId, "source")
        )
        return ContentPackage(
            schemaVersion = 1,
            contentVersion = "test",
            batch = ContentBatch(batchId, 1, BatchStatus.DRAFT, "test"),
            dhikr = listOf(item),
            placements = listOf(
                DhikrPlacement(
                    id = "$batchId-placement",
                    dhikrId = itemId,
                    collection = DhikrCollection.GENERAL,
                    position = 1,
                    repetition = RepetitionDefinition(1, selectionPolicy = CountSelectionPolicy.FIXED),
                    sectionId = "section-$batchId",
                    sectionTitleAr = "أذكار الصباح",
                    subgroupId = "subgroup-$batchId",
                    subgroupTitleAr = "بعد الفجر"
                )
            )
        )
    }
}
