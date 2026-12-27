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

    @Before fun setUp() {
        context.deleteDatabase(OperationalDayCounterAggregateRepository.DATABASE_NAME)
        repository = OperationalDayCounterAggregateRepository(context)
    }

    @After fun tearDown() {
        repository.close()
        context.deleteDatabase(OperationalDayCounterAggregateRepository.DATABASE_NAME)
    }

    @Test fun persistsDailyTotalAndIgnoresReplayedEventIds() {
        assertEquals(1, repository.apply("tap-1", "2026-12-27", 1))
        assertEquals(2, repository.apply("tap-2", "2026-12-27", 1))
        assertEquals(2, repository.apply("tap-2", "2026-12-27", 1))
        val reopened = OperationalDayCounterAggregateRepository(context)
        assertEquals(2, reopened.loadDailyTotal("2026-12-27"))
        reopened.close()
    }

    @Test fun decrementCorrectsOnlyItsOperationalDateAndNeverGoesNegative() {
        repository.apply("tap-1", "2026-12-27", 1)
        assertEquals(0, repository.apply("undo-1", "2026-12-28", -1))
        assertEquals(1, repository.loadDailyTotal("2026-12-27"))
        assertEquals(0, repository.loadDailyTotal("2026-12-28"))
    }

    @Test fun sameDayDecrementAndUndoReduceThatDayNetTotal() {
        assertEquals(1, repository.apply("tap-same-day", "2026-12-27", 1))
        assertEquals(0, repository.apply("undo-same-day", "2026-12-27", -1))
        assertEquals(0, repository.loadDailyTotal("2026-12-27"))
        assertEquals(0, repository.apply("extra-undo", "2026-12-27", -1))
    }

    @Test fun replayedEventCannotBeMovedToAnotherOperationalDay() {
        assertEquals(1, repository.apply("stable-event", "2026-12-27", 1))
        assertEquals(1, repository.apply("stable-event", "2026-12-28", 1))
        assertEquals(1, repository.loadDailyTotal("2026-12-27"))
        assertEquals(0, repository.loadDailyTotal("2026-12-28"))
    }

    @Test fun dayRolloverDoesNotErasePreviousDailyAggregate() {
        repository.apply("tap-1", "2026-12-27", 1)
        repository.apply("tap-2", "2026-12-28", 1)
        assertEquals(1, repository.loadDailyTotal("2026-12-27"))
        assertEquals(1, repository.loadDailyTotal("2026-12-28"))
    }
}