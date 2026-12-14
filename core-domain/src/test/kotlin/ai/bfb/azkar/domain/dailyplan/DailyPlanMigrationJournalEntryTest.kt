package ai.bfb.azkar.domain.dailyplan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

class DailyPlanMigrationJournalEntryTest {
    private val date = LocalDate.of(2026, 12, 14)
    private val source = "a".repeat(64)
    private val staged = "b".repeat(64)

    @Test fun migrationIdentityIsDeterministicForSameDateSourceAndSchema() {
        val first = DailyPlanMigrationJournalEntry.prepare(date, source)
        val retry = DailyPlanMigrationJournalEntry.prepare(date, source)
        assertEquals(first, retry)
        assertNotEquals(first.migrationId, DailyPlanMigrationJournalEntry.prepare(date.plusDays(1), source).migrationId)
        assertNotEquals(first.migrationId, DailyPlanMigrationJournalEntry.prepare(date, "c".repeat(64)).migrationId)
        assertNotEquals(first.migrationId, DailyPlanMigrationJournalEntry.prepare(date, source, attemptNumber = 2).migrationId)
    }

    @Test fun stageVerifyCommitIsIdempotentAndRequiresExactReadback() {
        val prepared = DailyPlanMigrationJournalEntry.prepare(date, source)
        val stagedEntry = prepared.stage(source, staged)
        assertEquals(stagedEntry, stagedEntry.stage(source, staged))
        assertThrows(IllegalArgumentException::class.java) { stagedEntry.stage(source, "c".repeat(64)) }
        assertThrows(IllegalArgumentException::class.java) { stagedEntry.verify(source, "c".repeat(64)) }

        val verified = stagedEntry.verify(source, staged)
        assertEquals(verified, verified.verify(source, staged))
        val committed = verified.commit(source, staged)
        assertEquals(DailyPlanMigrationJournalEntry.State.COMMITTED, committed.state)
        assertEquals(committed, committed.commit(source, staged))
    }

    @Test fun sourceDriftBlocksEveryForwardTransition() {
        val entry = DailyPlanMigrationJournalEntry.prepare(date, source)
        assertThrows(IllegalArgumentException::class.java) { entry.stage("c".repeat(64), staged) }
    }

    @Test fun interruptedStagingRecoversOnlyAfterMatchingReadback() {
        val interrupted = DailyPlanMigrationJournalEntry.prepare(date, source).stage(source, staged)
        assertThrows(IllegalArgumentException::class.java) { interrupted.recover(source, null) }
        assertThrows(IllegalArgumentException::class.java) { interrupted.recover(source, "c".repeat(64)) }
        assertEquals(
            DailyPlanMigrationJournalEntry.State.VERIFIED,
            interrupted.recover(source, staged).state
        )
    }

    @Test fun rollbackIsIdempotentAndCommittedStateRequiresCompensation() {
        val prepared = DailyPlanMigrationJournalEntry.prepare(date, source)
        val rolledBack = prepared.stage(source, staged).rollback(source)
        assertEquals(DailyPlanMigrationJournalEntry.State.ROLLED_BACK, rolledBack.state)
        assertEquals(rolledBack, rolledBack.rollback(source))
        assertEquals(
            DailyPlanMigrationJournalEntry.State.ROLLED_BACK,
            rolledBack.recover(source, null).state
        )
        val committed = prepared.stage(source, staged).verify(source, staged).commit(source, staged)
        assertThrows(IllegalStateException::class.java) { committed.rollback(source) }
    }

    @Test fun malformedFingerprintsAreRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            DailyPlanMigrationJournalEntry.prepare(date, "not-a-sha")
        }
    }
}
