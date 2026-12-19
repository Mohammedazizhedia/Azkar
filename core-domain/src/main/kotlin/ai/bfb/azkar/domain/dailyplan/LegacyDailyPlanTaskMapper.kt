package ai.bfb.azkar.domain.dailyplan

/**
 * Platform-neutral representation of the legacy Android DailyPlanTask.
 * Keep enum values as their serialized V1 names so unknown values fail closed.
 */
data class LegacyDailyPlanTaskRecord(
    val id: String,
    val kind: String,
    val title: String,
    val detail: String,
    val target: Int,
    val completed: Boolean,
    val dhikrId: String? = null,
    val dhikrIds: List<String> = emptyList(),
    val completedDhikrIds: Set<String> = emptySet(),
    val scheduledTime: String? = null,
    val reminderMinutes: Int = 10,
    val benefit: String? = null,
    val source: String? = null,
    val priority: Boolean = false,
    val prayerName: String? = null,
    val prayerSubtask: String? = null,
    val scheduleDayOffset: Int = 0
)

/**
 * Lossless metadata adapter only. It does not calculate completion from counter values,
 * and it deliberately leaves V2 progress at zero until date-scoped state is migrated.
 */
object LegacyDailyPlanTaskMapper {
    private val adhkarKinds = setOf("MORNING", "EVENING", "COLLECTION", "FREE_DHIKR")
    private val quranKinds = setOf("QURAN_SURAH", "QURAN_JUZ", "QURAN_HIZB", "QURAN_PAGES")
    private val prayerKinds = setOf(
        "PRAYER_FARD", "PRAYER_ADHAN_RESPONSE", "PRAYER_WASILA_DUA",
        "PRAYER_FIRST_JAMAAH", "PRAYER_RAWATIB_BEFORE", "PRAYER_RAWATIB_AFTER",
        "PRAYER_POST_ADHKAR", "PRAYER_QIYAM", "PRAYER_SHAF_WITR"
    )

    fun toPlanItem(record: LegacyDailyPlanTaskRecord): PlanItem {
        require(record.id.isNotBlank() && record.title.isNotBlank())
        require(record.target > 0)
        require(record.reminderMinutes in 0..60)
        require(record.scheduleDayOffset in 0..1)
        val axis = when (record.kind) {
            in adhkarKinds -> PlanAxis.ADHKAR
            in quranKinds -> PlanAxis.QURAN
            in prayerKinds -> PlanAxis.PRAYER
            else -> error("Unknown legacy DailyTaskKind: ${record.kind}")
        }
        val members = record.dhikrIds.distinct()
        require(members.size == record.dhikrIds.size) { "Duplicate legacy Dhikr membership." }
        require(record.completedDhikrIds.all { it in members }) {
            "Completed Dhikr IDs must belong to the legacy task membership."
        }
        require(record.dhikrId == null || record.dhikrId.isNotBlank())
        if (axis == PlanAxis.ADHKAR) {
            require(record.dhikrId != null || members.isNotEmpty()) {
                "Legacy Adhkar task has no stable Dhikr identity."
            }
        }
        val quranTargetKind = when (record.kind) {
            "QURAN_SURAH" -> "SURAH"
            "QURAN_JUZ" -> "JUZ"
            "QURAN_HIZB" -> "HIZB"
            "QURAN_PAGES" -> "PAGES"
            else -> null
        }
        val payload = LegacyDailyPlanTaskPayload(
            legacyKind = record.kind,
            detail = record.detail,
            dhikrId = record.dhikrId,
            dhikrIds = members,
            reminderMinutes = record.reminderMinutes,
            benefit = record.benefit,
            source = record.source,
            priority = record.priority,
            prayerName = record.prayerName,
            prayerSubtask = record.prayerSubtask,
            scheduleDayOffset = record.scheduleDayOffset,
            legacyTaskTarget = record.target,
            quranTargetKind = quranTargetKind,
            quranTargetReference = record.detail.takeIf { quranTargetKind != null }
        )
        val nativeQuranTarget = quranTargetKind
            ?.takeIf { !payload.quranTargetReference.isNullOrBlank() }
            ?.let { kind ->
                QuranPlanTarget(
                    kind = QuranPlanTargetKind.valueOf(kind),
                    reference = requireNotNull(payload.quranTargetReference)
                )
            }
        return PlanItem(
            id = record.id,
            axis = axis,
            title = record.title,
            canonicalContentId = record.dhikrId,
            target = record.target,
            completed = 0,
            scheduledAt = record.scheduledTime,
            legacyPayload = payload,
            quranTarget = nativeQuranTarget
        )
    }

    /** Extract completion into a date-scoped ledger, never into the reusable rule. */
    fun toProgress(record: LegacyDailyPlanTaskRecord): LegacyDailyPlanTaskProgress {
        require(record.completedDhikrIds.all { it in record.dhikrIds }) {
            "Completed Dhikr IDs must belong to the task membership."
        }
        return LegacyDailyPlanTaskProgress(record.completed, record.completedDhikrIds)
    }

    /** Apply only progress explicitly loaded for the projected date. */
    fun toLegacyRecord(
        projected: ProjectedPlanItem,
        progress: LegacyDailyPlanTaskProgress = LegacyDailyPlanTaskProgress()
    ): LegacyDailyPlanTaskRecord {
        val item = projected.item
        val payload = requireNotNull(item.legacyPayload) {
            "Projected item has no V1 compatibility payload; refusing lossy conversion."
        }
        require(item.completed == 0) {
            "Projected rule items must not carry daily progress."
        }
        require(item.target == payload.legacyTaskTarget) {
            "V2 target differs from the preserved V1 target."
        }
        val expectedAxis = when (payload.legacyKind) {
            in adhkarKinds -> PlanAxis.ADHKAR
            in quranKinds -> PlanAxis.QURAN
            in prayerKinds -> PlanAxis.PRAYER
            else -> error("Unknown legacy DailyTaskKind: ${payload.legacyKind}")
        }
        require(item.axis == expectedAxis) { "V2 axis differs from the preserved V1 kind." }
        require(item.canonicalContentId == payload.dhikrId) {
            "Canonical Dhikr identity differs from the preserved V1 identity."
        }
        require(progress.completedDhikrIds.all { it in payload.dhikrIds }) {
            "Completed Dhikr IDs must belong to the projected task membership."
        }
        return LegacyDailyPlanTaskRecord(
            id = item.id,
            kind = payload.legacyKind,
            title = item.title,
            detail = payload.detail,
            target = payload.legacyTaskTarget,
            completed = progress.taskCompleted,
            dhikrId = payload.dhikrId,
            dhikrIds = payload.dhikrIds,
            completedDhikrIds = progress.completedDhikrIds,
            scheduledTime = item.scheduledAt,
            reminderMinutes = payload.reminderMinutes,
            benefit = payload.benefit,
            source = payload.source,
            priority = payload.priority,
            prayerName = payload.prayerName,
            prayerSubtask = payload.prayerSubtask,
            scheduleDayOffset = payload.scheduleDayOffset
        )
    }
}
