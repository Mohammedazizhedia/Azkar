package ai.bfb.azkar.data.dailyplan

import ai.bfb.azkar.domain.content.DhikrContent
import ai.bfb.azkar.domain.content.DhikrPlacement
import ai.bfb.azkar.domain.dailyplan.LegacyDailyPlanTaskPayload
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanItem

/**
 * Builds a V2 plan item from a canonical V11 record and one explicit matrix placement.
 * The canonical ID is the deduplication identity; no text matching or source-count inference.
 */
object AdhkarPlanItemFactory {
    fun fromCanonical(
        content: DhikrContent,
        placement: DhikrPlacement,
        planItemId: String,
        targetCountOverride: Int? = null,
        adhkarGroupId: String? = null,
        adhkarProgressContextId: String? = null
    ): PlanItem {
        require(planItemId.isNotBlank()) { "معرّف عنصر الخطة مطلوب." }
        require(placement.dhikrId == content.id) {
            "موضع الموسوعة لا يشير إلى سجل الذكر المحدد."
        }
        require(targetCountOverride == null || targetCountOverride > 0) {
            "عدد التكرار المخصص يجب أن يكون أكبر من صفر."
        }

        val sourceDefault = placement.repetition.defaultCount?.takeIf { it > 0 }
            ?: placement.repetition.options.firstOrNull { it > 0 }
        // Missing or invalid source counts default to one; explicit source options and plan overrides win.
        val target = targetCountOverride ?: sourceDefault ?: 1
        val sourceCountText = placement.repetition.sourceTextAr
            ?: placement.repetition.noteAr
        val detail = buildString {
            append(content.bodyAr)
            if (!sourceCountText.isNullOrBlank()) {
                append("\n\nعدد التكرار كما ورد في المصدر: ")
                append(sourceCountText)
            }
            if (targetCountOverride != null && targetCountOverride != sourceDefault) {
                append("\n\nعدد التكرار المعتمد لهذه الخطة: ")
                append(targetCountOverride)
            }
            if (!placement.timingNoteAr.isNullOrBlank()) {
                append("\n\nالتوقيت كما ورد في المصدر: ")
                append(placement.timingNoteAr)
            }
        }

        return PlanItem(
            id = planItemId,
            axis = PlanAxis.ADHKAR,
            title = content.titleAr,
            canonicalContentId = content.id,
            sourcePlacementId = placement.id,
            adhkarGroupId = adhkarGroupId,
            adhkarProgressContextId = adhkarProgressContextId,
            target = target,
            legacyPayload = LegacyDailyPlanTaskPayload(
                legacyKind = "ADHKAR",
                detail = detail,
                dhikrId = content.id,
                dhikrIds = listOf(content.id),
                benefit = content.virtueAr,
                source = content.referenceText,
                legacyTaskTarget = target
            )
        )
    }
}
