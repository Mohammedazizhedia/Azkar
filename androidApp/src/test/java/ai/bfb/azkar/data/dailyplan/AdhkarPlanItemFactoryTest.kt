package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.content.ContentProvenance
import ai.bfb.azkar.domain.content.DhikrCollection
import ai.bfb.azkar.domain.content.DhikrContent
import ai.bfb.azkar.domain.content.DhikrPlacement
import ai.bfb.azkar.domain.content.EditorialStatus
import ai.bfb.azkar.domain.content.ProvenanceKind
import ai.bfb.azkar.domain.content.RepetitionDefinition
import ai.bfb.azkar.domain.content.CountSelectionPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AdhkarPlanItemFactoryTest {
    private val content = DhikrContent(
        id = "encyclopedia-v11-001",
        titleAr = "ذكر الاختبار",
        bodyAr = "النص الأصلي للذكر",
        virtueAr = "الفضل كما ورد",
        referenceText = "صحيح البخاري",
        editorialStatus = EditorialStatus.USER_SUBMITTED_UNVERIFIED,
        provenance = ContentProvenance(ProvenanceKind.USER_FILE, "v11")
    )

    @Test
    fun preservesCanonicalIdentityTextBenefitSourceAndOriginalCountWording() {
        val placement = DhikrPlacement(
            id = "placement-1",
            dhikrId = content.id,
            collection = DhikrCollection.MORNING,
            position = 1,
            repetition = RepetitionDefinition(
                defaultCount = 3,
                selectionPolicy = CountSelectionPolicy.FIXED,
                sourceTextAr = "ثَلَاثَ مَرَّاتٍ"
            )
        )

        val item = AdhkarPlanItemFactory.fromCanonical(content, placement, "plan-item-1")

        assertEquals(content.id, item.canonicalContentId)
        assertEquals(placement.id, item.sourcePlacementId)
        assertEquals(content.titleAr, item.title)
        assertEquals(3, item.target)
        assertEquals(content.id, item.legacyPayload?.dhikrId)
        assertEquals(listOf(content.id), item.legacyPayload?.dhikrIds)
        assertEquals(content.virtueAr, item.legacyPayload?.benefit)
        assertEquals(content.referenceText, item.legacyPayload?.source)
        assertEquals(true, item.legacyPayload?.detail?.contains(content.bodyAr))
        assertEquals(true, item.legacyPayload?.detail?.contains("ثَلَاثَ مَرَّاتٍ"))
    }

    @Test
    fun missingSourceCountDefaultsToOneAndStillAllowsExplicitOverride() {
        val placement = DhikrPlacement(
            id = "placement-2",
            dhikrId = content.id,
            collection = DhikrCollection.GENERAL,
            position = 2,
            repetition = RepetitionDefinition(
                defaultCount = null,
                selectionPolicy = CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED,
                sourceTextAr = "مَا تَيَسَّرَ"
            )
        )

        val defaultedItem = AdhkarPlanItemFactory.fromCanonical(content, placement, "plan-item-2")
        assertEquals(1, defaultedItem.target)

        val item = AdhkarPlanItemFactory.fromCanonical(
            content,
            placement,
            "plan-item-2-explicit",
            targetCountOverride = 7
        )

        assertEquals(7, item.target)
        assertEquals(true, item.legacyPayload?.detail?.contains("مَا تَيَسَّرَ"))
        assertEquals(true, item.legacyPayload?.detail?.contains("عدد التكرار المعتمد لهذه الخطة: 7"))

        val selectablePlacement = placement.copy(
            id = "placement-2-selectable",
            repetition = RepetitionDefinition(
                defaultCount = null,
                selectionPolicy = CountSelectionPolicy.USER_SELECTABLE,
                options = listOf(5, 7)
            )
        )
        val selectableItem = AdhkarPlanItemFactory.fromCanonical(
            content, selectablePlacement, "plan-item-2-selectable"
        )
        assertEquals(5, selectableItem.target)
    }

    @Test
    fun rejectsNonPositiveCountOverride() {
        val placement = DhikrPlacement(
            id = "placement-3",
            dhikrId = content.id,
            collection = DhikrCollection.MORNING,
            position = 3,
            repetition = RepetitionDefinition(
                defaultCount = 3,
                selectionPolicy = CountSelectionPolicy.FIXED
            )
        )
        assertThrows(IllegalArgumentException::class.java) {
            AdhkarPlanItemFactory.fromCanonical(
                content,
                placement,
                "plan-item-3",
                targetCountOverride = 0
            )
        }
    }

    @Test
    fun carriesOptionalGroupAndProgressContextWithoutChangingCanonicalIdentity() {
        val placement = DhikrPlacement(
            id = "placement-grouped",
            dhikrId = content.id,
            collection = DhikrCollection.GENERAL,
            position = 4,
            repetition = RepetitionDefinition(
                defaultCount = 3,
                selectionPolicy = CountSelectionPolicy.FIXED
            )
        )
        val item = AdhkarPlanItemFactory.fromCanonical(
            content = content,
            placement = placement,
            planItemId = "plan-item-grouped",
            adhkarGroupId = "user-group-1",
            adhkarProgressContextId = "group-1:placement-grouped"
        )
        assertEquals(content.id, item.canonicalContentId)
        assertEquals("user-group-1", item.adhkarGroupId)
        assertEquals("group-1:placement-grouped", item.adhkarProgressContextId)
    }

    @Test
    fun rejectsPlacementThatReferencesAnotherCanonicalRecord() {
        val placement = DhikrPlacement(
            id = "placement-wrong",
            dhikrId = "encyclopedia-v11-999",
            collection = DhikrCollection.MORNING,
            position = 1,
            repetition = RepetitionDefinition(
                defaultCount = 1,
                selectionPolicy = CountSelectionPolicy.FIXED
            )
        )
        assertThrows(IllegalArgumentException::class.java) {
            AdhkarPlanItemFactory.fromCanonical(content, placement, "plan-item-4")
        }
    }
}
