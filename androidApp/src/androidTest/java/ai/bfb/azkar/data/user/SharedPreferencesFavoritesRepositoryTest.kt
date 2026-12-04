package ai.bfb.azkar.data.user

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesFavoritesRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val preferences = context.getSharedPreferences(
        SharedPreferencesFavoritesRepository.PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )
    private val counterPreferences = context.getSharedPreferences("azkar_preferences", Context.MODE_PRIVATE)
    private lateinit var repository: SharedPreferencesFavoritesRepository

    @Before
    fun setUp() {
        preferences.edit().clear().commit()
        repository = SharedPreferencesFavoritesRepository(context, preferences)
    }

    @After
    fun tearDown() {
        preferences.edit().clear().commit()
    }

    @Test
    fun addsAndRemovesStablePlacementFavorites() {
        repository.setFavorite("morning-01", true)
        repository.setFavorite("evening-03", true)
        assertEquals(setOf("morning-01", "evening-03"), repository.loadAll())

        repository.setFavorite("morning-01", false)
        assertEquals(setOf("evening-03"), repository.loadAll())
    }

    @Test
    fun favoriteChangesDoNotTouchCounterOrSettingsStores() {
        counterPreferences.edit().putInt("progress_morning-01", 2).commit()
        repository.setFavorite("morning-01", true)
        assertEquals(2, counterPreferences.getInt("progress_morning-01", -1))
    }
}
