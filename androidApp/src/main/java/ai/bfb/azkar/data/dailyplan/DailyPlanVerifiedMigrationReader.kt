package ai.bfb.azkar.data.dailyplan

import android.content.Context
import ai.bfb.azkar.domain.dailyplan.DailyPlanProjectionEngine
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanDateOverride
import java.time.LocalDate

/**
 * Read-only gate for V2 daily-plan projection.
 * Historical records remain read-only until the exact source and staged payload are verified.
 */
class DailyPlanVerifiedMigrationReader(
    private val dryRun: DailyPlanMigrationDryRun,
    private val ruleStore: DailyPlanRuleStore,
    private val progressStore: DailyPlanDateProgressStore,
    private val journalStore: DailyPlanMigrationJournalStore,
    private val closureStore: DailyPlanClosureStore,
    private val prayerStageStore: DailyPlanPrayerMigrationStageStore? = null
) {
    constructor(context: Context) : this(
        DailyPlanMigrationDryRun(context.applicationContext),
        DailyPlanRuleStore(context.applicationContext),
        DailyPlanDateProgressStore(context.applicationContext),
        DailyPlanMigrationJournalStore(context.applicationContext),
        DailyPlanClosureStore(context.applicationContext),
        DailyPlanPrayerMigrationStageStore(context.applicationContext)
    )

    fun resolve(date: LocalDate): DailyPlanDateResolution = DailyPlanMutationLock.withLock {
        try {
            // Immutable history has absolute precedence over all live and staged sources.
            closureStore.load(date)?.let { return@withLock DailyPlanDateResolution.Closed(it) }

            val diagnostic = dryRun.run().dates.singleOrNull { it.date == date }
            if (diagnostic?.isClosed == true || diagnostic?.hasClosureSnapshot == true) {
                return@withLock fallback("تعذر مطابقة حالة إغلاق اليوم مع سجل الإغلاق المحفوظ.")
            }
            if (diagnostic != null && diagnostic.errors.isNotEmpty()) {
                return@withLock fallback("فشل فحص بيانات الخطة المحفوظة: ${diagnostic.errors.joinToString("; ")}")
            }
            val hasLegacyPayload = diagnostic != null &&
                (diagnostic.legacyTaskCount > 0 || diagnostic.quranProgressCount > 0 || diagnostic.prayerRecordCount > 0)
            val rules = ruleStore.load()
            val currentOverride = rules.dateOverrides.singleOrNull { it.date == date }
            var stagedProgress = DailyPlanStagedProgressSnapshot(emptyList(), emptyMap())
            var effectiveOverride = currentOverride

            if (hasLegacyPayload) {
                if (!diagnostic!!.isLosslesslyMappable) {
                    return@withLock openV2AlongsideLegacy(
                        date,
                        rules,
                        currentOverride,
                        "توجد مهام قديمة لا يمكن ترحيلها بأمان؛ أبقيناها في الخطة السابقة وفتحنا مساحة V2 مستقلة."
                    )
                }
                val journal = journalStore.latestVerifiedForDate(date, diagnostic.sourceSha256)
                    ?: return@withLock openV2AlongsideLegacy(
                        date,
                        rules,
                        currentOverride,
                        "بيانات الخطة السابقة محفوظة ولم يكتمل توثيق ترحيلها؛ يمكنك إنشاء وعرض عناصر V2 دون تعديل الخطة القديمة."
                    )
                val stagedOverride = ruleStore.loadStagedMigrationOverride(journal.migrationId, date)
                    ?: return@withLock fallback("بيانات الاستثناء المرحّلة غير مكتملة.")
                val stagedBase = progressStore.loadStagedMigrationProgressSnapshot(journal.migrationId, date)
                    ?: return@withLock fallback("سجل تقدم الأذكار والقرآن المرحّل غير مكتمل.")
                val stagedPrayer = prayerStageStore?.load(journal.migrationId, date)
                val sourcePrayer = dryRun.readLegacyDatePayload(date).prayerDay
                check((stagedPrayer == null && sourcePrayer == null) ||
                    (stagedPrayer != null && sourcePrayer != null &&
                        PrayerAccountabilityCanonical.serialize(stagedPrayer) ==
                        PrayerAccountabilityCanonical.serialize(sourcePrayer))
                ) {
                    "بيانات الصلاة المرحّلة لا تطابق السجل المحفوظ."
                }
                val staged = stagedBase.copy(prayerDay = stagedPrayer)

                check(stagedOverride.date == date) { "تاريخ الاستثناء المرحّل غير مطابق." }
                val actualFingerprint = DailyPlanStagedFingerprint.compute(date, stagedOverride, staged)
                check(actualFingerprint == journal.stagedFingerprint) {
                    "بصمة البيانات المرحّلة لا تطابق سجل التحقق."
                }

                // Legacy additions have no explicit V2 placement field. Reject any
                // collision with active recurring content rather than guessing placement.
                val legacyCanonicalIds = stagedOverride.additions
                    .filter { it.axis == PlanAxis.ADHKAR }
                    .mapNotNull { it.canonicalContentId }
                    .toSet()
                val activeRuleCanonicalIds = (
                    rules.routines.filter { it.appliesOn(date) }.flatMap { it.items } +
                        rules.scheduledRules.filter { it.appliesOn(date) }.flatMap { it.items }
                    ).filter { it.axis == PlanAxis.ADHKAR }
                    .mapNotNull { it.canonicalContentId }
                    .toSet()
                check(legacyCanonicalIds.intersect(activeRuleCanonicalIds).isEmpty()) {
                    "تعارض محتوى أذكار مرحّل مع قواعد متكررة؛ يلزم حسم موضعه قبل العرض."
                }

                effectiveOverride = mergeOverrides(date, currentOverride, stagedOverride)
                stagedProgress = staged
            }

            val liveProgress = DailyPlanStagedProgressSnapshot(
                quranPageProgress = progressStore.loadQuranPageProgress(date),
                taskProgress = progressStore.loadTaskProgress(date),
                projectedQuranPageProgress = progressStore.loadProjectedQuranPageProgress(date)
            )
            val mergedProgress = mergeProgress(stagedProgress, liveProgress)
            val projection = DailyPlanProjectionEngine.project(
                date = date,
                routines = rules.routines,
                scheduledRules = rules.scheduledRules,
                override = effectiveOverride
            )
            DailyPlanDateResolution.Open(projection, mergedProgress)
        } catch (failure: Exception) {
            fallback(failure.message ?: failure.javaClass.simpleName)
        }
    }

    private fun openV2AlongsideLegacy(
        date: LocalDate,
        rules: DailyPlanRuleBundle,
        override: PlanDateOverride?,
        reason: String
    ): DailyPlanDateResolution.OpenWithLegacyFallback {
        val liveProgress = DailyPlanStagedProgressSnapshot(
            quranPageProgress = progressStore.loadQuranPageProgress(date),
            taskProgress = progressStore.loadTaskProgress(date),
            projectedQuranPageProgress = progressStore.loadProjectedQuranPageProgress(date)
        )
        val projection = DailyPlanProjectionEngine.project(
            date = date,
            routines = rules.routines,
            scheduledRules = rules.scheduledRules,
            override = override
        )
        return DailyPlanDateResolution.OpenWithLegacyFallback(
            projection = projection,
            progress = liveProgress,
            legacyReason = reason
        )
    }

    private fun mergeOverrides(
        date: LocalDate,
        current: PlanDateOverride?,
        staged: PlanDateOverride
    ): PlanDateOverride {
        require(staged.date == date && (current == null || current.date == date))
        val additions = current?.additions.orEmpty() + staged.additions
        require(additions.map { it.id }.distinct().size == additions.size) {
            "تعارض معرّفات الإضافات بين قواعد اليوم والبيانات المرحّلة."
        }
        return PlanDateOverride(
            date = date,
            disabledRuleIds = current?.disabledRuleIds.orEmpty() + staged.disabledRuleIds,
            removedItemIds = current?.removedItemIds.orEmpty() + staged.removedItemIds,
            additions = additions
        )
    }

    private fun mergeProgress(
        staged: DailyPlanStagedProgressSnapshot,
        live: DailyPlanStagedProgressSnapshot
    ): DailyPlanStagedProgressSnapshot {
        require(staged.taskProgress.keys.intersect(live.taskProgress.keys).isEmpty()) {
            "تعارض معرّفات تقدم المهام بين الترحيل والتقدم الحالي."
        }
        val stagedQuranIds = staged.quranPageProgress.map { it.taskId }.toSet()
        val liveQuranIds = live.quranPageProgress.map { it.taskId }.toSet()
        require(stagedQuranIds.intersect(liveQuranIds).isEmpty()) {
            "تعارض معرّفات تقدم القرآن بين الترحيل والتقدم الحالي."
        }
        require(staged.projectedQuranPageProgress.keys.intersect(live.projectedQuranPageProgress.keys).isEmpty()) {
            "تعارض هويات مواضع تقدم القرآن بين الترحيل والتقدم الحالي."
        }
        return DailyPlanStagedProgressSnapshot(
            quranPageProgress = (staged.quranPageProgress + live.quranPageProgress).sortedBy { it.taskId },
            taskProgress = (staged.taskProgress + live.taskProgress).toSortedMap(),
            projectedQuranPageProgress = (staged.projectedQuranPageProgress + live.projectedQuranPageProgress).toSortedMap(),
            prayerDay = staged.prayerDay ?: live.prayerDay
        )
    }

    private fun fallback(reason: String) = DailyPlanDateResolution.LegacyFallback(reason)
}
