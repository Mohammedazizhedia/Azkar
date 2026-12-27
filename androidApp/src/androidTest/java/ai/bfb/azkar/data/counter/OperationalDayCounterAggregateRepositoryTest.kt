package ai.bfb.azkar.data.counter

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OperationalDayCounterAggregateRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private lateinit var repository: OperationalDayCounterAggregateRepository
    private val noLegacyTotals = emptyMap<String, Int>()

    @Before fun setUp() {
        context.deleteDatabase(OperationalDayCounterAggregateRepository.DATABASE_NAME)
        repository = OperationalDayCounterAggregateRepository(context)
    }

    @After fun tearDown() {
        repository.close()
        context.deleteDatabase(OperationalDayCounterAggregateRepository.DATABASE_NAME)
    }

    @Test fun persistsDailyCanonicalAndAppWideTotalsAndIgnoresReplayedEventIds() {
        val first = repository.apply("tap-1", "placement-a", "canonical-a", "2026-12-27", 1, noLegacyTotals)
        assertEquals(1, first.dailyTotal)
        assertEquals(1, first.canonicalLifetimeTotal)
        assertEquals(1L, first.appWideLifetimeTotal)
        val second = repository.apply("tap-2", "placement-b", "canonical-a", "2026-12-27", 1, noLegacyTotals)
        assertEquals(2, second.dailyTotal)
        assertEquals(2, second.canonicalLifetimeTotal)
        assertEquals(2L, second.appWideLifetimeTotal)
        val replay = repository.apply("tap-2", "placement-b", "canonical-a", "2026-12-27", 1, noLegacyTotals)
        assertEquals(2, replay.dailyTotal)
        assertEquals(2, replay.canonicalLifetimeTotal)
        assertEquals(2L, replay.appWideLifetimeTotal)
        val reopened = OperationalDayCounterAggregateRepository(context)
        assertEquals(2, reopened.loadDailyTotal("2026-12-27"))
        assertEquals(2, reopened.loadCanonicalLifetimeTotal("canonical-a"))
        assertEquals(2L, reopened.loadAppWideLifetimeTotal())
        reopened.close()
    }

    @Test fun decrementCorrectsCanonicalAndAppTotalsExactlyOnce() {
        repository.apply("tap-1", "placement-a", "canonical-a", "2026-12-27", 1, noLegacyTotals)
        val undo = repository.apply("undo-1", "placement-a", "canonical-a", "2026-12-28", -1, noLegacyTotals)
        assertEquals(1, repository.loadDailyTotal("2026-12-27"))
        assertEquals(0, undo.dailyTotal)
        assertEquals(0, undo.canonicalLifetimeTotal)
        assertEquals(0L, undo.appWideLifetimeTotal)
        val replay = repository.apply("undo-1", "placement-a", "canonical-a", "2026-12-28", -1, noLegacyTotals)
        assertEquals(0, replay.canonicalLifetimeTotal)
        assertEquals(0L, replay.appWideLifetimeTotal)
    }

    @Test fun sameDayUndoReducesDailyCanonicalAndAppWideTotals() {
        repository.apply("same-day-tap", "placement-a", "canonical-a", "2026-12-27", 1, noLegacyTotals)
        val undone = repository.apply("same-day-undo", "placement-a", "canonical-a", "2026-12-27", -1, noLegacyTotals)
        assertEquals(0, undone.dailyTotal)
        assertEquals(0, undone.canonicalLifetimeTotal)
        assertEquals(0L, undone.appWideLifetimeTotal)
        assertEquals(0, repository.loadDailyTotal("2026-12-27"))
    }

    @Test fun loadsPersistedDailyHistoryOnlyWithinRequestedDateRange() {
        repository.apply("history-1", "placement-a", "canonical-a", "2026-12-26", 1, noLegacyTotals)
        repository.apply("history-2", "placement-a", "canonical-a", "2026-12-27", 1, noLegacyTotals)
        repository.apply("history-3", "placement-a", "canonical-a", "2026-12-28", 1, noLegacyTotals)
        assertEquals(
            mapOf("2026-12-27" to 1, "2026-12-28" to 1),
            repository.loadDailyTotals("2026-12-27", "2026-12-28")
        )
    }

    @Test fun unresolvedPrayerBoundaryStillRecordsLifetimeWithoutInventingDailyBucket() {
        val unresolved = OperationalDayCounterAggregateRepository.UNRESOLVED_OPERATIONAL_DATE
        val snapshot = repository.apply(
            "tap-without-prayer-times", "placement-a", "canonical-a", unresolved, 1, noLegacyTotals
        )
        assertEquals(0, snapshot.dailyTotal)
        assertEquals(1, snapshot.canonicalLifetimeTotal)
        assertEquals(1L, snapshot.appWideLifetimeTotal)
        assertEquals(0, repository.loadDailyTotal(unresolved))

        val replayWithResolvedDate = repository.apply(
            "tap-without-prayer-times", "placement-a", "canonical-a", "2026-12-27", 1, noLegacyTotals
        )
        assertEquals(0, replayWithResolvedDate.dailyTotal)
        assertEquals(1, replayWithResolvedDate.canonicalLifetimeTotal)
        assertEquals(1L, replayWithResolvedDate.appWideLifetimeTotal)
        assertEquals(0, repository.loadDailyTotal("2026-12-27"))
    }

    @Test fun dayRolloverPreservesPriorDailyAggregateAndLifetimeTotals() {
        repository.apply("tap-1", "placement-a", "canonical-a", "2026-12-27", 1, noLegacyTotals)
        val nextDay = repository.apply("tap-2", "placement-a", "canonical-a", "2026-12-28", 1, noLegacyTotals)
        assertEquals(1, repository.loadDailyTotal("2026-12-27"))
        assertEquals(1, nextDay.dailyTotal)
        assertEquals(2, nextDay.canonicalLifetimeTotal)
        assertEquals(2L, nextDay.appWideLifetimeTotal)
    }

    @Test fun migratesExistingCanonicalLifetimeTotalsWithoutInventingDailyHistory() {
        val migrated = repository.migrateLegacyLifetimeTotals(mapOf("canonical-a" to 8, "canonical-b" to 3))
        assertEquals(11L, migrated.appWideLifetimeTotal)
        assertEquals(8, repository.loadCanonicalLifetimeTotal("canonical-a"))
        assertEquals(0, repository.loadDailyTotal("2026-12-27"))
    }

    @Test fun legacyProgressBaselineCanRaiseCanonicalAndAppTotalsButNeverLowerThem() {
        repository.migrateLegacyLifetimeTotals(mapOf("canonical-a" to 4))
        val raised = repository.ensureCanonicalTotalAtLeast("canonical-a", 7, mapOf("canonical-a" to 4))
        assertEquals(7, raised.canonicalLifetimeTotal)
        assertEquals(7L, raised.appWideLifetimeTotal)
        val unchanged = repository.ensureCanonicalTotalAtLeast("canonical-a", 2, mapOf("canonical-a" to 4))
        assertEquals(7, unchanged.canonicalLifetimeTotal)
        assertEquals(7L, unchanged.appWideLifetimeTotal)
    }
    @Test fun unresolvedPrayerScheduleDoesNotLoseLifetimeEvent() {
        val result = repository.apply(
            "tap-without-prayer-config", "placement-a", "canonical-a",
            OperationalDayCounterAggregateRepository.UNRESOLVED_OPERATIONAL_DATE, 1, noLegacyTotals
        )
        assertEquals(0, result.dailyTotal)
        assertEquals(1, result.canonicalLifetimeTotal)
        assertEquals(1L, result.appWideLifetimeTotal)
    }
}