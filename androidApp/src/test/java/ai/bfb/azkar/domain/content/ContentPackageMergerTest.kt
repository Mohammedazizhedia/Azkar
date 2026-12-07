package ai.bfb.azkar.domain.content

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentPackageMergerTest {
    @Test
    fun mergesDropbox235RecordsIntoV10WithoutDuplicateBodiesOrLostPlacements() {
        val v10Source = File("src/main/assets/content/azkar-encyclopedia-v10_2.source.json")
            .readText(Charsets.UTF_8)
        val legacyPackage = ContentPackageJsonCodec.decode(
            File("src/main/assets/content/azkar-encyclopedia-draft.v1.json").readText(Charsets.UTF_8)
        )
        val v10Package = AzkarEncyclopediaJsonImporter.importDraft(v10Source, "v10-merge-fixture")

        val merged = ContentPackageMerger.mergeDrafts(
            primary = v10Package,
            secondary = legacyPackage,
            batchId = "azkar-encyclopedia-merged-test"
        )

        assertEquals(BatchStatus.DRAFT, merged.batch.status)
        assertEquals(389, merged.dhikr.size)
        assertEquals(584, merged.placements.size)
        assertEquals(merged.dhikr.size, merged.dhikr.map { it.bodyAr }.distinct().size)
        assertEquals(merged.dhikr.size, merged.dhikr.map { it.id }.distinct().size)
        assertEquals(merged.placements.size, merged.placements.map { it.id }.distinct().size)
        assertTrue(merged.placements.all { placement -> merged.dhikr.any { it.id == placement.dhikrId } })
        assertTrue(merged.dhikr.any { it.id == v10Package.dhikr.first().id })
        assertTrue(merged.placements.any { it.id.startsWith("merged-") })
        assertFalse(merged.dhikr.any { it.editorialStatus == EditorialStatus.VERIFIED && it.provenance.batchId == "azkar-encyclopedia-merged-test" })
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
