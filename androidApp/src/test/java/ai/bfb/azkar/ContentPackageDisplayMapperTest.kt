package ai.bfb.azkar

import ai.bfb.azkar.domain.content.BatchStatus
import ai.bfb.azkar.domain.content.ContentBatch
import ai.bfb.azkar.domain.content.ContentPackage
import ai.bfb.azkar.domain.content.ContentProvenance
import ai.bfb.azkar.domain.content.CountSelectionPolicy
import ai.bfb.azkar.domain.content.DhikrCollection
import ai.bfb.azkar.domain.content.DhikrContent
import ai.bfb.azkar.domain.content.DhikrPlacement
import ai.bfb.azkar.domain.content.EditorialStatus
import ai.bfb.azkar.domain.content.ProvenanceKind
import ai.bfb.azkar.domain.content.RepetitionDefinition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentPackageDisplayMapperTest {
    @Test
    fun mapsPlacementsInCollectionAndPositionOrderPreservingIdentityAndCounts() {
        val packageContent = ContentPackage(
            schemaVersion = ContentPackage.CURRENT_SCHEMA_VERSION,
            contentVersion = "test-v1",
            batch = ContentBatch("batch-1", 1, BatchStatus.DRAFT, "test fixture"),
            dhikr = listOf(
                DhikrContent(
                    id = "canonical-morning",
                    titleAr = "ذكر",
                    bodyAr = "نص ذكر الصباح",
                    virtueAr = "فضل",
                    referenceText = "مصدر",
                    editorialStatus = EditorialStatus.VERIFIED,
                    provenance = ContentProvenance(ProvenanceKind.USER_FILE, "batch-1")
                ),
                DhikrContent(
                    id = "canonical-evening",
                    titleAr = "ذكر المساء",
                    bodyAr = "نص ذكر المساء",
                    provenance = ContentProvenance(ProvenanceKind.USER_FILE, "batch-1")
                )
            ),
            placements = listOf(
                DhikrPlacement(
                    id = "placement-evening",
                    dhikrId = "canonical-evening",
                    collection = DhikrCollection.EVENING,
                    position = 1,
                    repetition = RepetitionDefinition(3, selectionPolicy = CountSelectionPolicy.FIXED)
                ),
                DhikrPlacement(
                    id = "placement-morning",
                    dhikrId = "canonical-morning",
                    collection = DhikrCollection.MORNING,
                    position = 2,
                    repetition = RepetitionDefinition(
                        defaultCount = null,
                        options = listOf(3, 5),
                        selectionPolicy = CountSelectionPolicy.USER_SELECTABLE,
                        sourceTextAr = "ثلاث أو خمس مرات"
                    ),
                    sectionId = "morning-custom",
                    sectionTitleAr = "صباح مخصص",
                    subgroupId = "morning-subgroup",
                    subgroupTitleAr = "بعد الاستيقاظ"
                )
            )
        )

        val mapped = packageContent.toDisplayAdhkar()

        assertEquals(listOf("placement-morning", "placement-evening"), mapped.map { it.id })
        val morning = mapped.first()
        assertEquals("canonical-morning", morning.canonicalDhikrId)
        assertEquals("ذكر رقم 2", morning.title)
        assertEquals("نص ذكر الصباح", morning.text)
        assertEquals("فضل", morning.virtue)
        assertEquals("مصدر", morning.source)
        assertEquals(3, morning.initialTarget)
        assertEquals(null, morning.sourceDefaultCount)
        assertEquals(listOf(3, 5), morning.targetOptions)
        assertEquals("morning-custom", morning.categoryId)
        assertEquals("صباح مخصص", morning.categoryLabel)
        assertEquals("morning-subgroup", morning.subgroupId)
        assertEquals("بعد الاستيقاظ", morning.subgroupLabel)
        assertEquals("ثلاث أو خمس مرات", morning.repetitionDescription)
        assertEquals(EditorialStatus.VERIFIED, morning.editorialStatus)
        assertFalse(morning.repetitionNeedsReview)
    }

    @Test
    fun usesSourceCollectionLabelsAndFallbackSourceText() {
        val packageContent = ContentPackage(
            schemaVersion = ContentPackage.CURRENT_SCHEMA_VERSION,
            contentVersion = "test-v1",
            batch = ContentBatch("batch-2", 1, BatchStatus.DRAFT, "test fixture"),
            dhikr = listOf(
                DhikrContent(
                    id = "canonical",
                    titleAr = "عنوان",
                    bodyAr = "نص",
                    provenance = ContentProvenance(ProvenanceKind.USER_FILE, "batch-2")
                )
            ),
            placements = listOf(
                DhikrPlacement(
                    id = "placement",
                    dhikrId = "canonical",
                    collection = DhikrCollection.GENERAL,
                    position = 1,
                    repetition = RepetitionDefinition(1, selectionPolicy = CountSelectionPolicy.FIXED)
                )
            )
        )

        val mapped = packageContent.toDisplayAdhkar().single()

        assertEquals("general", mapped.categoryId)
        assertEquals("أذكار عامة", mapped.categoryLabel)
        assertEquals("لم يُدرج مصدر لهذا الذكر في الحزمة.", mapped.source)
        assertEquals(1, mapped.initialTarget)
        assertTrue(mapped.targetOptions.isEmpty())
    }

    @Test
    fun collectionLabelsKeepExistingArabicFallbacks() {
        assertEquals("أذكار الصباح", collectionLabel("morning"))
        assertEquals("أذكار الأحوال والمناسبات", collectionLabel("occasions"))
        assertEquals("أذكار", collectionLabel("unknown"))
    }
}
