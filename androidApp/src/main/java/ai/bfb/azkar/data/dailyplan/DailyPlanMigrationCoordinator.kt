package ai.bfb.azkar.data.dailyplan

import android.content.Context
import ai.bfb.azkar.domain.dailyplan.DailyPlanMigrationJournalEntry
import ai.bfb.azkar.domain.dailyplan.LegacyDailyPlanTaskMapper
import ai.bfb.azkar.domain.dailyplan.PlanDateOverride
import java.security.MessageDigest
import java.time.LocalDate

data class DailyPlanMigrationExecutionReport(
    val verifiedDates: List<LocalDate>,
    val alreadyCommittedDates: List<LocalDate>
)

/**
 * Stages and verifies one legacy operational date at a time.
 * Staging keys are inert: no live V2 key, V1 source, prayer record, closure snapshot,
 * or application read path is changed by this coordinator.
 */
class DailyPlanMigrationCoordinator(
    context: Context,
    private val dryRun: DailyPlanMigrationDryRun = DailyPlanMigrationDryRun(context.applicationContext),
    private val ruleStore: DailyPlanRuleStore = DailyPlanRuleStore(context.applicationContext),
    private val progressStore: DailyPlanDateProgressStore = DailyPlanDateProgressStore(context.applicationContext),
    private val journalStore: DailyPlanMigrationJournalStore = DailyPlanMigrationJournalStore(context.applicationContext)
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
                        "V1 source changed or became invalid before staging " + date + "."
                    }
                    if (journal.state == DailyPlanMigrationJournalEntry.State.PREPARED) {
                        ruleStore.stageMigrationOverride(journal.migrationId, override)
                        progressStore.stageMigrationProgress(
                            journal.migrationId, date, payload.quranPageProgress, taskProgress
                        )
                        val stagedFingerprint = fingerprint(
                            date, override,
                            DailyPlanStagedProgressSnapshot(payload.quranPageProgress, taskProgress)
                        )
                        journalStore.save(journal.stage(current.sourceSha256, stagedFingerprint))
                    }

                    val afterStage = currentDiagnostic(date)
                    check(afterStage.sourceSha256 == sourceFingerprint && afterStage.isLosslesslyMappable) {
                        "V1 source changed during staging " + date + "."
                    }
                    val readBack = readBack(journal.migrationId, date)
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
                        val latest = runCatching { journalStore.load(journal.migrationId) }.getOrNull()
                        if (latest != null && latest.state in setOf(
                                DailyPlanMigrationJournalEntry.State.PREPARED,
                                DailyPlanMigrationJournalEntry.State.STAGED,
                                DailyPlanMigrationJournalEntry.State.VERIFIED
                            )
                        ) runCatching { journalStore.save(latest.rollback(sourceFingerprint)) }
                    }
                    throw IllegalStateException(
                        "Daily Plan migration stopped safely at " + date + "; V1 remains authoritative.",
                        failure
                    )
                }
            }
            DailyPlanMigrationExecutionReport(verified, committed)
        }

    private fun currentDiagnostic(date: LocalDate): DailyPlanDateMigrationDiagnostic =
        dryRun.run().dates.singleOrNull { it.date == date }
            ?: error("V1 source date disappeared during migration: " + date + ".")

    private fun readBack(
        migrationId: String,
        date: LocalDate
    ): Pair<PlanDateOverride, DailyPlanStagedProgressSnapshot> {
        val override = ruleStore.loadStagedMigrationOverride(migrationId, date)
            ?: error("Staged rule override is missing for " + date + ".")
        val progress = progressStore.loadStagedMigrationProgressSnapshot(migrationId, date)
            ?: error("Staged progress snapshot is missing for " + date + ".")
        return override to progress
    }

    private fun fingerprint(
        date: LocalDate,
        override: PlanDateOverride,
        progress: DailyPlanStagedProgressSnapshot
    ): String {
        val taskState = progress.taskProgress.toSortedMap().entries.joinToString("|") { (id, value) ->
            id + ":" + value.taskCompleted + ":" + value.completedDhikrIds.sorted().joinToString(",")
        }
        val quranState = progress.quranPageProgress.sortedBy { it.taskId }.joinToString("|") { value ->
            value.taskId + ":" + value.firstPage + ":" + value.lastPage + ":" +
                value.visitedPages.sorted().joinToString(",")
        }
        val canonical = buildString {
            append(date).append('\n')
            append(override.date).append('\n')
            override.additions.forEach { append(it.toString()).append('\n') }
            append("quran=").append(quranState).append('\n')
            append("tasks=").append(taskState)
        }
        return MessageDigest.getInstance("SHA-256")
            .digest(canonical.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }
}
