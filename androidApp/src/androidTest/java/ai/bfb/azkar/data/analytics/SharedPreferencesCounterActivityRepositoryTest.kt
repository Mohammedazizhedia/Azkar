package ai.bfb.azkar.data.analytics

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.analytics.CounterActivityEvent
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesCounterActivityRepositoryTest {
    private lateinit var repository: SharedPreferencesCounterActivityRepository

    @Before fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences(SharedPreferencesCounterActivityRepository.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
        repository = SharedPreferencesCounterActivityRepository(context)
    }

    @Test fun recordsAndPrunesEvents() {
        val first = CounterActivityEvent("1", "dhikr", 1, 1, 3, 1000)
        val second = CounterActivityEvent("2", "dhikr", -1, 0, 3, 2000)
        repository.record(first)
        repository.record(second)
        assertEquals(2, repository.loadAll().size)
        repository.prune(1500)
        assertEquals(listOf(second), repository.loadAll())
    }
}
