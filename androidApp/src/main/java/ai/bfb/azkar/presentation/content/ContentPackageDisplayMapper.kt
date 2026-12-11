package ai.bfb.azkar

import ai.bfb.azkar.domain.content.ContentPackage
import ai.bfb.azkar.domain.content.CountSelectionPolicy
import ai.bfb.azkar.domain.content.DhikrCollection
import ai.bfb.azkar.domain.content.DhikrPlacement

/** Converts canonical content placements into the existing presentation model without changing IDs or count semantics. */
internal fun ContentPackage.toDisplayAdhkar(): List<Dhikr> {
    val byId = dhikr.associateBy { it.id }
    return placements.sortedWith(compareBy<DhikrPlacement>({ it.collection.ordinal }, { it.position }))
        .mapNotNull { placement ->
            val item = byId[placement.dhikrId] ?: return@mapNotNull null
            Dhikr(
                id = placement.id,
                title = if (item.titleAr == "ذكر") "ذكر رقم ${placement.position}" else item.titleAr,
                text = item.bodyAr,
                virtue = item.virtueAr.orEmpty(),
                source = item.referenceText ?: "لم يُدرج مصدر لهذا الذكر في الحزمة.",
                initialTarget = placement.repetition.defaultCount
                    ?: placement.repetition.options.firstOrNull() ?: 1,
                sourceDefaultCount = placement.repetition.defaultCount,
                ijtihadiTarget = placement.repetition.ijtihadiCount,
                targetOptions = if (placement.repetition.selectionPolicy == CountSelectionPolicy.USER_SELECTABLE) {
                    placement.repetition.options.distinct()
                } else emptyList(),
                categoryId = placement.sectionId ?: when (placement.collection) {
                    DhikrCollection.MORNING -> "morning"
                    DhikrCollection.EVENING -> "evening"
                    DhikrCollection.AFTER_PRAYER -> "after_prayer"
                    DhikrCollection.GENERAL -> "general"
                },
                categoryLabel = placement.sectionTitleAr ?: collectionLabel(when (placement.collection) {
                    DhikrCollection.MORNING -> "morning"
                    DhikrCollection.EVENING -> "evening"
                    DhikrCollection.AFTER_PRAYER -> "after_prayer"
                    DhikrCollection.GENERAL -> "general"
                }),
                subgroupId = placement.subgroupId,
                subgroupLabel = placement.subgroupTitleAr,
                repetitionDescription = placement.repetition.sourceTextAr ?: placement.repetition.noteAr,
                repetitionNeedsReview = placement.repetition.selectionPolicy == CountSelectionPolicy.EDITORIAL_REVIEW_REQUIRED,
                editorialStatus = item.editorialStatus,
                canonicalDhikrId = item.id,
                timingNoteAr = placement.timingNoteAr,
                occasionTriggers = placement.occasionTriggers
            )
        }
}

internal fun collectionLabel(id: String): String = when (id) {
    "morning" -> "أذكار الصباح"
    "evening" -> "أذكار المساء"
    "after_prayer" -> "أذكار الصلاة"
    "sleep" -> "أذكار النوم"
    "occasions" -> "أذكار الأحوال والمناسبات"
    "ruqyah" -> "رقية العين والحسد والسحر"
    "daily_awrad" -> "الأوراد اليومية"
    "hijab_verses" -> "أذكار وآيات الحجب"
    "general" -> "أذكار عامة"
    "favorites" -> "المفضلة"
    else -> "أذكار"
}
