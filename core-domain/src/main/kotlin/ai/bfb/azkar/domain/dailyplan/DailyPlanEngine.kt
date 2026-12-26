package ai.bfb.azkar.domain.dailyplan

import ai.bfb.azkar.domain.prayer.PrayerPlanGoal
import java.time.DayOfWeek
import java.time.LocalDate

/** Stable, platform-neutral contracts for the Daily Plan & Accountability engine. */
enum class PlanDayKind { ORDINARY, FRIDAY, EID_FITR, EID_ADHA }

enum class PlanAxis { PRAYER, ADHKAR, QURAN }

/** First-class, lossless target metadata for a V2 Quran plan item. */
enum class QuranPlanTargetKind { SURAH, JUZ, HIZB, PAGES }

data class QuranPlanTarget(val kind: QuranPlanTargetKind, val reference: String) {
    init { require(reference.isNotBlank()) { "Quran target reference must not be blank." } }
}

data class PlanWeights(
    val prayer: Double = 0.45,
    val adhkar: Double = 0.30,
    val quran: Double = 0.25
) {
    init {
        require(prayer.isFinite() && adhkar.isFinite() && quran.isFinite()) {
            "Plan weights must be finite numbers"
        }
        require(prayer >= 0.0 && adhkar >= 0.0 && quran >= 0.0)
        require(prayer + adhkar + quran > 0.0)
    }

    fun normalized(): PlanWeights {
        val total = prayer + adhkar + quran
        return PlanWeights(prayer / total, adhkar / total, quran / total)
    }
}

data class PlanItem(
    val id: String,
    val axis: PlanAxis,
    val title: String,
    val canonicalContentId: String? = null,
    val target: Int = 1,
    val completed: Int = 0,
    val scheduledAt: String? = null,
    val sourceTemplateId: String? = null,
    /** Optional V1 compatibility details; recurring definitions never own completion. */
    val legacyPayload: LegacyDailyPlanTaskPayload? = null,
    /** Native V2 target; legacyPayload remains a migration/round-trip compatibility layer. */
    val quranTarget: QuranPlanTarget? = null,
    /** Stable source matrix placement ID; distinguishes valid memberships of one canonical record. */
    val sourcePlacementId: String? = null,
    /** Optional user-owned group identity; null keeps legacy/source collection behavior. */
    val adhkarGroupId: String? = null,
    /** Name of a group created directly inside the Daily Plan. */
    val adhkarGroupName: String? = null,
    /** Stable per-group/per-placement counter context; null preserves the legacy canonical counter. */
    val adhkarProgressContextId: String? = null,
    /** Typed metadata for a user-authored Prayer-axis goal. */
    val prayerGoal: PrayerPlanGoal? = null
) {
    init {
        require(id.isNotBlank())
        require(title.isNotBlank())
        require(target > 0)
        require(completed >= 0)
        require(canonicalContentId == null || canonicalContentId.isNotBlank())
        require(sourcePlacementId == null || sourcePlacementId.isNotBlank())
        require(adhkarGroupId == null || adhkarGroupId.isNotBlank())
        require(adhkarGroupName == null || adhkarGroupName.isNotBlank())
        require(adhkarGroupName == null || adhkarGroupId != null)
        require(adhkarProgressContextId == null || adhkarProgressContextId.isNotBlank())
        require((adhkarGroupId == null && adhkarProgressContextId == null) || axis == PlanAxis.ADHKAR) {
            "Only Adhkar-axis plan items may carry group/progress context metadata."
        }
        require(quranTarget == null || axis == PlanAxis.QURAN) {
            "Only Quran-axis plan items may carry a Quran target."
        }
        require(prayerGoal == null || axis == PlanAxis.PRAYER) {
            "Only Prayer-axis plan items may carry prayer-goal metadata."
        }
    }

    val progress: Double get() = (completed.toDouble() / target).coerceIn(0.0, 1.0)
}

data class DailyPlan(
    val date: LocalDate,
    val dayKind: PlanDayKind,
    val items: List<PlanItem>,
    val isCustomized: Boolean,
    val templateRevision: Int
) {
    init {
        require(templateRevision >= 0)
        require(items.map { it.id }.distinct().size == items.size) {
            "Daily plan item IDs must be unique"
        }
    }
}

data class AxisScore(
    val axis: PlanAxis,
    val completedUnits: Int,
    val targetUnits: Int,
    val score: Double
)

data class AccountabilitySummary(
    val date: LocalDate,
    val axes: List<AxisScore>,
    val overallScore: Double,
    val recordedItemCount: Int,
    val totalItemCount: Int,
    val isClosed: Boolean
)

data class CoachSignal(
    val axis: PlanAxis,
    val itemId: String,
    val suggestion: String
)

/**
 * Rolling-plan resolution is deliberately read-only. A date-specific snapshot wins;
 * otherwise the current default template is materialized for that date. Closing a day
 * must persist its own snapshot and summary; it must never rewrite historical snapshots.
 */
object DailyPlanEngine {
    fun dayKind(date: LocalDate, eidDates: Map<LocalDate, PlanDayKind> = emptyMap()): PlanDayKind {
        val special = eidDates[date]
        if (special == PlanDayKind.EID_FITR || special == PlanDayKind.EID_ADHA) return special
        return if (date.dayOfWeek == DayOfWeek.FRIDAY) PlanDayKind.FRIDAY else PlanDayKind.ORDINARY
    }

    fun resolvePlan(
        date: LocalDate,
        savedSnapshot: DailyPlan?,
        rollingTemplate: List<PlanItem>,
        templateRevision: Int,
        eidDates: Map<LocalDate, PlanDayKind> = emptyMap()
    ): DailyPlan {
        if (savedSnapshot != null) {
            require(savedSnapshot.date == date) { "Snapshot date does not match requested date" }
            return savedSnapshot
        }
        return DailyPlan(
            date = date,
            dayKind = dayKind(date, eidDates),
            items = rollingTemplate.map { it.copy(completed = 0) },
            isCustomized = false,
            templateRevision = templateRevision
        )
    }

    /** Deduplicate only by trusted canonical IDs; similar text is not sufficient proof of identity. */
    fun deduplicate(items: List<PlanItem>): List<PlanItem> {
        val seen = HashSet<String>()
        return items.filter { item ->
            val key = item.canonicalContentId?.takeIf { it.isNotBlank() }
            item.axis != PlanAxis.ADHKAR || key == null || seen.add(key)
        }
    }

    fun summarize(
        plan: DailyPlan,
        weights: PlanWeights = PlanWeights(),
        isClosed: Boolean = false
    ): AccountabilitySummary {
        val normalized = weights.normalized()
        val scores = PlanAxis.entries.map { axis ->
            val axisItems = plan.items.filter { it.axis == axis }
            val target = axisItems.sumOf { it.target }
            val completed = axisItems.sumOf { it.completed.coerceAtMost(it.target) }
            AxisScore(axis, completed, target, if (target == 0) 0.0 else completed.toDouble() / target)
        }
        val scoreByAxis = scores.associate { it.axis to it.score }
        val activeWeights = mapOf(
            PlanAxis.PRAYER to normalized.prayer,
            PlanAxis.ADHKAR to normalized.adhkar,
            PlanAxis.QURAN to normalized.quran
        )
        val availableWeight = scores.filter { it.targetUnits > 0 }.sumOf { activeWeights.getValue(it.axis) }
        val overall = if (availableWeight == 0.0) 0.0 else
            scores.filter { it.targetUnits > 0 }.sumOf { scoreByAxis.getValue(it.axis) * activeWeights.getValue(it.axis) } / availableWeight
        return AccountabilitySummary(
            date = plan.date,
            axes = scores,
            overallScore = overall.coerceIn(0.0, 1.0),
            recordedItemCount = plan.items.count { it.completed > 0 },
            totalItemCount = plan.items.size,
            isClosed = isClosed
        )
    }

    /** One actionable suggestion only; never labels an unrecorded item as a confirmed failure. */
    fun nextPrayerCoach(
        candidates: List<PlanItem>,
        alreadySuggestedItemIds: Set<String> = emptySet()
    ): CoachSignal? {
        val next = candidates.firstOrNull {
            it.axis == PlanAxis.PRAYER && it.progress < 1.0 && it.id !in alreadySuggestedItemIds
        } ?: return null
        val suggestion = when {
            next.title.contains("الوسيلة") || next.title.contains("الأذان") ->
                "جهّز دعاء ما بعد الأذان كتذكير قصير قبل الصلاة القادمة."
            next.title.contains("جماعة") ->
                "اختر مسجداً أو رفيقاً للصلاة القادمة، واستعد للخروج قبل الإقامة."
            next.title.contains("سنة") ->
                "اربط السنة القبلية أو البعدية بالصلاة نفسها حتى يسهل تذكرها."
            else -> "اختر خطوة واحدة قابلة للتنفيذ للصلاة القادمة، ثم سجّلها عندما تتم."
        }
        return CoachSignal(PlanAxis.PRAYER, next.id, suggestion)
    }

    /** A day counts as consistent when its closed summary reaches the configured threshold. */
    fun consistencyStreak(
        summaries: List<AccountabilitySummary>,
        today: LocalDate,
        threshold: Double = 0.60
    ): Int {
        require(threshold in 0.0..1.0)
        val byDate = summaries.associateBy { it.date }
        // An open current day must not erase the streak earned through yesterday.
        // A closed current day is included and can reset the streak if below threshold.
        var date = if (byDate[today]?.isClosed == true) today else today.minusDays(1)
        var streak = 0
        while (true) {
            val summary = byDate[date]?.takeIf { it.isClosed } ?: break
            if (summary.overallScore < threshold) break
            streak++
            date = date.minusDays(1)
        }
        return streak
    }
}
