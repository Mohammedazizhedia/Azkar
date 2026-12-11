package ai.bfb.azkar

import ai.bfb.azkar.domain.content.HijriOccasionTrigger

internal data class Dhikr(
    val id: String,
    val title: String,
    val text: String,
    val virtue: String,
    val source: String,
    val initialTarget: Int,
    val sourceDefaultCount: Int? = initialTarget,
    val ijtihadiTarget: Int? = null,
    val targetOptions: List<Int> = emptyList(),
    val categoryId: String = "sample",
    val categoryLabel: String = "أذكار",
    val subgroupId: String? = null,
    val subgroupLabel: String? = null,
    val repetitionDescription: String? = null,
    val repetitionNeedsReview: Boolean = false,
    val editorialStatus: ai.bfb.azkar.domain.content.EditorialStatus = ai.bfb.azkar.domain.content.EditorialStatus.USER_SUBMITTED_UNVERIFIED,
    val canonicalDhikrId: String = id,
    val timingNoteAr: String? = null,
    val occasionTriggers: List<HijriOccasionTrigger> = emptyList()
)
