package ai.bfb.azkar.domain.dailyplan

import java.security.MessageDigest
import java.time.LocalDate

/**
 * Durable migration state for one V1 operational date.
 *
 * This is metadata only: it never stores or mutates user progress. A caller may
 * stage data in the existing V2 stores only after PREPARED, and may enable the
 * V2 read gate only after VERIFIED/COMMITTED according to the migration protocol.
 */
data class DailyPlanMigrationJournalEntry(
    val migrationId: String,
    val date: LocalDate,
    val sourceFingerprint: String,
    val schemaVersion: Int,
    val attemptNumber: Int = 1,
    val state: State = State.PREPARED,
    val stagedFingerprint: String? = null
) {
    enum class State { PREPARED, STAGED, VERIFIED, COMMITTED, ROLLED_BACK }

    init {
        require(migrationId == stableMigrationId(date, sourceFingerprint, schemaVersion, attemptNumber)) {
            "Migration ID does not match the source identity."
        }
        require(isSha256(sourceFingerprint)) { "Source fingerprint must be a lowercase SHA-256." }
        require(schemaVersion > 0)
        require(attemptNumber > 0)
        require(stagedFingerprint == null || isSha256(stagedFingerprint)) {
            "Staged fingerprint must be a lowercase SHA-256."
        }
        require(
            when (state) {
                State.PREPARED, State.ROLLED_BACK -> stagedFingerprint == null
                State.STAGED, State.VERIFIED, State.COMMITTED -> stagedFingerprint != null
            }
        ) { "Migration state and staged fingerprint are inconsistent." }
    }

    fun stage(currentSourceFingerprint: String, newStagedFingerprint: String): DailyPlanMigrationJournalEntry {
        requireSourceUnchanged(currentSourceFingerprint)
        require(isSha256(newStagedFingerprint))
        return when (state) {
            State.PREPARED -> copy(state = State.STAGED, stagedFingerprint = newStagedFingerprint)
            State.STAGED -> {
                require(stagedFingerprint == newStagedFingerprint) {
                    "A retry produced different staged data for the same source fingerprint."
                }
                this
            }
            else -> error("Only a prepared or already-staged migration can be staged.")
        }
    }

    fun verify(currentSourceFingerprint: String, readBackFingerprint: String): DailyPlanMigrationJournalEntry {
        requireSourceUnchanged(currentSourceFingerprint)
        require(stagedFingerprint == readBackFingerprint) {
            "V2 readback does not match the staged fingerprint."
        }
        return when (state) {
            State.STAGED -> copy(state = State.VERIFIED)
            State.VERIFIED, State.COMMITTED -> this
            else -> error("Only staged data can be verified.")
        }
    }

    fun commit(currentSourceFingerprint: String, readBackFingerprint: String): DailyPlanMigrationJournalEntry {
        requireSourceUnchanged(currentSourceFingerprint)
        require(stagedFingerprint == readBackFingerprint) {
            "Commit is blocked because V2 readback differs from the staged fingerprint."
        }
        return when (state) {
            State.VERIFIED -> copy(state = State.COMMITTED)
            State.COMMITTED -> this
            else -> error("Commit requires a verified migration.")
        }
    }

    /** Roll back only an uncommitted staging attempt; V1 remains the source of truth. */
    fun rollback(currentSourceFingerprint: String): DailyPlanMigrationJournalEntry {
        requireSourceUnchanged(currentSourceFingerprint)
        return when (state) {
            State.PREPARED, State.STAGED, State.VERIFIED ->
                copy(state = State.ROLLED_BACK, stagedFingerprint = null)
            State.ROLLED_BACK -> this
            State.COMMITTED -> error("A committed migration requires an explicit compensating migration.")
        }
    }

    /**
     * Deterministic restart recovery. A staged payload is accepted only when its
     * readback hash exactly matches the journal; missing/mismatched readback fails closed.
     */
    fun recover(
        currentSourceFingerprint: String,
        stagedReadBackFingerprint: String?
    ): DailyPlanMigrationJournalEntry {
        requireSourceUnchanged(currentSourceFingerprint)
        return when (state) {
            State.PREPARED, State.ROLLED_BACK -> this
            State.STAGED -> {
                require(stagedReadBackFingerprint != null && stagedReadBackFingerprint == stagedFingerprint) {
                    "Interrupted staging could not be verified; recovery is blocked."
                }
                copy(state = State.VERIFIED)
            }
            State.VERIFIED -> {
                require(stagedReadBackFingerprint != null && stagedReadBackFingerprint == stagedFingerprint) {
                    "Verified staging is missing or has drifted; recovery is blocked."
                }
                this
            }
            State.COMMITTED -> {
                require(stagedReadBackFingerprint == stagedFingerprint) {
                    "Committed V2 data no longer matches its journal."
                }
                this
            }
        }
    }

    private fun requireSourceUnchanged(current: String) {
        require(current == sourceFingerprint) {
            "V1 source changed after the migration journal was prepared; refusing to continue."
        }
    }

    companion object {
        fun prepare(date: LocalDate, sourceFingerprint: String, schemaVersion: Int = 1, attemptNumber: Int = 1) =
            DailyPlanMigrationJournalEntry(
                migrationId = stableMigrationId(date, sourceFingerprint, schemaVersion, attemptNumber),
                date = date,
                sourceFingerprint = sourceFingerprint,
                schemaVersion = schemaVersion,
                attemptNumber = attemptNumber
            )

        private fun stableMigrationId(date: LocalDate, sourceFingerprint: String, schemaVersion: Int, attemptNumber: Int): String {
            val input = "azkar-daily-plan-migration|$schemaVersion|$date|$sourceFingerprint|attempt=$attemptNumber"
            return MessageDigest.getInstance("SHA-256")
                .digest(input.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
        }

        private fun isSha256(value: String) = value.matches(Regex("[0-9a-f]{64}"))
    }
}
