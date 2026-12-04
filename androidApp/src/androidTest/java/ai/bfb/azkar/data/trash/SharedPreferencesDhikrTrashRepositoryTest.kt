package ai.bfb.azkar.data.trash

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesDhikrTrashRepositoryTest {
    private lateinit var repository: SharedPreferencesDhikrTrashRepository

    @Before fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences(SharedPreferencesDhikrTrashRepository.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
        repository = SharedPreferencesDhikrTrashRepository(context)
    }

    @Test fun supportsTrashRestoreAndThirtyDayExpiry() {
        val now = 1_000_000_000L
        repository.moveToTrash("d1", now)
        assertTrue("d1" in repository.hiddenIds())
        assertEquals(1, repository.loadAll().size)
        repository.restore("d1")
        assertFalse("d1" in repository.hiddenIds())

        repository.moveToTrash("d2", now)
        val removed = repository.pruneExpired(now + SharedPreferencesDhikrTrashRepository.RETENTION_MILLIS + 1)
        assertEquals(1, removed)
        assertTrue("d2" in repository.hiddenIds())
        assertTrue(repository.loadAll().isEmpty())
    }

    @Test fun movingBackToTrashClearsPermanentHiddenState() {
        repository.moveToTrash("d1", 1000)
        repository.pruneExpired(1000 + SharedPreferencesDhikrTrashRepository.RETENTION_MILLIS + 1)
        assertTrue("d1" in repository.hiddenIds())
        repository.moveToTrash("d1", 2000)
        assertTrue(repository.loadAll().any { it.dhikrId == "d1" })
    }
}
