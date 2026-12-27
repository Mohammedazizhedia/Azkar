package ai.bfb.azkar.domain.dailyplan

/**
 * Typed, read-only view of historical task metadata needed by the V2 dashboard.
 * This is the only presentation boundary allowed to inspect LegacyDailyPlanTaskPayload.
 * It does not migrate, mutate, or own operational progress.
 */
data class LegacyDailyPlanItemPresentation(
    val adhkarMemberIds: List<String>,
    val quranTarget: QuranPlanTarget?,
    val adhkarSnapshot: LegacyAdhkarSnapshot?
)

data class LegacyAdhkarSnapshot(
    val dhikrId: String?,
    val detail: String,
    val benefit: String?,
    val source: String?
)

object DailyPlanLegacyPresentationAdapter {
    fun from(item: PlanItem): LegacyDailyPlanItemPresentation {
        val payload = item.legacyPayload
        val members = buildList {
            addAll(payload?.dhikrIds.orEmpty())
            payload?.dhikrId?.let(::add)
            item.canonicalContentId?.let(::add)
        }.distinct()

        val legacyTarget = payload?.let { value ->
            val kind = when (value.quranTargetKind) {
                "SURAH" -> QuranPlanTargetKind.SURAH
                "JUZ" -> QuranPlanTargetKind.JUZ
                "HIZB" -> QuranPlanTargetKind.HIZB
                "PAGES" -> QuranPlanTargetKind.PAGES
                else -> null
            }
            val reference = value.quranTargetReference
            if (kind != null && !reference.isNullOrBlank()) QuranPlanTarget(kind, reference) else null
        }

        val snapshot = payload?.takeIf { item.axis == PlanAxis.ADHKAR && it.detail.isNotBlank() }?.let {
            LegacyAdhkarSnapshot(it.dhikrId, it.detail, it.benefit, it.source)
        }

        return LegacyDailyPlanItemPresentation(
            adhkarMemberIds = members,
            quranTarget = item.quranTarget ?: legacyTarget,
            adhkarSnapshot = snapshot
        )
    }
}
