package ai.bfb.azkar.data.dailyplan

import android.content.Context
import ai.bfb.azkar.domain.dailyplan.DailyPlanMigrationJournalEntry
import ai.bfb.azkar.domain.dailyplan.LegacyDailyPlanTaskMapper
import ai.bfb.azkar.domain.dailyplan.PlanDateOverride
import java.time.LocalDate

data class DailyPlanMigrationExecutionReport(
    val verifiedDates: List<LocalDate>,
    val alreadyCommittedDates: List<LocalDate>
)

/**
 * Stages and verifies one legacy operational date at a time.
 * Staging keys are inert: no live V2 key, historical source, closure snapshot,
 * or application read path is changed by this coordinator.
 */
class DailyPlanMigrationCoordinator(
    context: Context,
    private val dryRun: DailyPlanMigrationDryRun = DailyPlanMigrationDryRun(context.applicationContext),
    private val ruleStore: DailyPlanRuleStore = DailyPlanRuleStore(context.applicationContext),
    private val progressStore: DailyPlanDateProgressStore = DailyPlanDateProgressStore(context.applicationContext),
    private val journalStore: DailyPlanMigrationJournalStore = DailyPlanMigrationJournalStore(context.applicationContext),
    private val prayerStageStore: DailyPlanPrayerMigrationStageStore = DailyPlanPrayerMigrationStageStore(context.applicationContext)
) {
    fun stageAndVerifyAll(): DailyPlanMigrationExecutionReport =
        DailyPlanMutationLock.withLock {
            val inventory = dryRun.run()
            require(inventory.isLosslesslyMappable) {
                "Daily Plan migration is blocked: " + inventory.datesWithErrors + " date(s) failed lossless validation."
            }
            val verified = mutableListOf<LocalDate>()
            val committed = mutableListOf<LocalDate>()
            inventory.dates.forEach { diagnostic ->
                val date = diagnostic.date
                val sourceFingerprint = diagnostic.sourceSha256
                val journal = journalStore.prepare(date, sourceFingerprint)
                val payload = dryRun.readLegacyDatePayload(date)
                val override = PlanDateOverride(
                    date = date,
                    additions = payload.tasks.map(LegacyDailyPlanTaskMapper::toPlanItem)
                )
                val taskProgress = payload.tasks.associate { task ->
                    task.id to LegacyDailyPlanTaskMapper.toProgress(task)
                }.toSortedMap()

                if (journal.state == DailyPlanMigrationJournalEntry.State.COMMITTED) {
                    val readBack = readBack(journal.migrationId, date)
                    check(fingerprint(date, readBack.first, readBack.second) == journal.stagedFingerprint) {
                        "Committed staged data is missing or has drifted for " + date + "."
                    }
                    committed += date
                    return@forEach
                }

                try {
                    val current = currentDiagnostic(date)
                    check(current.sourceSha256 == sourceFingerprint && current.isLosslesslyMappable) {
                        "Historical source changed or became invalid before staging " + date + "."
                    }
                    if (journal.state == DailyPlanMigrationJournalEntry.State.PREPARED) {
                        ruleStore.stageMigrationOverride(journal.migrationId, override)
                        progressStore.stageMigrationProgress(
                            journal.migrationId, date, payload.quranPageProgress, taskProgress
                        )
                        payload.prayerDay?.let { prayerStageStore.stage(journal.migrationId, it) }
                        val stagedFingerprint = fingerprint(
                            date, override,
                            DailyPlanStagedProgressSnapshot(
                                quranPageProgress = payload.quranPageProgress,
                                taskProgress = taskProgress,
                                prayerDay = payload.prayerDay
                            )
                        )
                        journalStore.save(journal.stage(current.sourceSha256, stagedFingerprint))
                    }

                    val afterStage = currentDiagnostic(date)
                    check(afterStage.sourceSha256 == sourceFingerprint && afterStage.isLosslesslyMappable) {
                        "Historical source changed during staging " + date + "."
                    }
                    val readBack = readBack(journal.migrationId, date)
                    val sourcePrayerDay = payload.prayerDay
                    val stagedPrayerDay = readBack.second.prayerDay
                    check((sourcePrayerDay == null && stagedPrayerDay == null) ||
                        (sourcePrayerDay != null && stagedPrayerDay != null &&
                            PrayerAccountabilityCanonical.serialize(sourcePrayerDay) ==
                            PrayerAccountabilityCanonical.serialize(stagedPrayerDay))
                    ) { "Typed prayer migration readback differs from the historical source for $date." }
                    val readBackFingerprint = fingerprint(date, readBack.first, readBack.second)
                    val currentJournal = journalStore.load(journal.migrationId)
                        ?: error("Migration journal disappeared for " + date + ".")
                    when (currentJournal.state) {
                        DailyPlanMigrationJournalEntry.State.STAGED ->
                            journalStore.save(currentJournal.verify(afterStage.sourceSha256, readBackFingerprint))
                        DailyPlanMigrationJournalEntry.State.VERIFIED ->
                            check(currentJournal.stagedFingerprint == readBackFingerprint) {
                                "Previously verified staged data changed for " + date + "."
                            }
                        else -> error("Unexpected migration state " + currentJournal.state + " for " + date + ".")
                    }
                    verified += date
                } catch (failure: Exception) {
                    val unchanged = runCatching {
                        currentDiagnostic(date).sourceSha256 == sourceFingerprint
                    }.getOrDefault(false)
                    if (unchanged) {
                        runCatching { ruleStore.removeStagedMigrationOverride(journal.migrationId, date) }
                        runCatching { progressStore.removeStagedMigrationProgress(journal.migrationId, date) }
                        runCatching { prayerStageStore.remove(journal.migrationId, date) }
                        val latest = runCatching { journalStore.load(journal.migrationId) }.getOrNull()
                        if (latest != null && latest.state in setOf(
                                DailyPlanMigrationJournalEntry.State.PREPARED,
                                DailyPlanMigrationJournalEntry.State.STAGED,
                                DailyPlanMigrationJournalEntry.State.VERIFIED
                            )
                        ) runCatching { journalStore.save(latest.rollback(sourceFingerprint)) }
                    }
                    throw IllegalStateException(
                        "Daily Plan migration stopped safely at " + date + "; historical records remain unchanged.",
                        failure
                    )
                }
            }
            DailyPlanMigrationExecutionReport(verified, committed)
        }

    private fun currentDiagnostic(date: LocalDate): DailyPlanDateMigrationDiagnostic =
        dryRun.run().dates.singleOrNull { it.date == date }
            ?: error("Historical source date disappeared during migration: " + date + ".")

    private fun readBack(
        migrationId: String,
        date: LocalDate
    ): Pair<PlanDateOverride, DailyPlanStagedProgressSnapshot> {
        val override = ruleStore.loadStagedMigrationOverride(migrationId, date)
            ?: error("Staged rule override is missing for " + date + ".")
        val progress = progressStore.loadStagedMigrationProgressSnapshot(migrationId, date)
            ?: error("Staged progress snapshot is missing for " + date + ".")
        val prayerDay = prayerStageStore.load(migrationId, date)
        return override to progress.copy(prayerDay = prayerDay)
    }

    private fun fingerprint(
        date: LocalDate,
        override: PlanDateOverride,
        progress: DailyPlanStagedProgressSnapshot
    ): String = DailyPlanStagedFingerprint.compute(date, override, progress)
}
