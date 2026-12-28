package ai.bfb.azkar.data.quran

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.quran.MushafPaperTheme
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesQuranReadingSettingsRepositoryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val preferences = context.getSharedPreferences(
        "azkar_quran_reading_settings_v1",
        Context.MODE_PRIVATE
    )
    private val repository = SharedPreferencesQuranReadingSettingsRepository(context)

    @Test
    fun defaultMushafPaperIsPureWhite() {
        preferences.edit().clear().commit()

        assertEquals(MushafPaperTheme.PURE_WHITE, repository.loadReading().paperTheme)
    }

    @Test
    fun legacyThemeChoicesThatCannotRenderOnPrintedMushafMigrateToWhite() {
        listOf("FOLLOW_AZKAR", "NIGHT_DARK").forEach { legacyTheme ->
            preferences.edit()
                .putString("reading_preferences", """{"paperTheme":"$legacyTheme"}""")
                .commit()

            assertEquals(MushafPaperTheme.PURE_WHITE, repository.loadReading().paperTheme)
        }
    }

    @Test
    fun supportedLightPaperThemePersists() {
        preferences.edit().clear().commit()
        repository.saveReading(repository.loadReading().copy(paperTheme = MushafPaperTheme.SOFT_SEPIA))

        assertEquals(MushafPaperTheme.SOFT_SEPIA, repository.loadReading().paperTheme)
    }

    @Test
    fun everySupportedTafsirChoicePersists() {
        listOf("ar.muyassar", "ar.saddi", "ar.ibn-kathir", "ar.tabari", "ar.baghawi").forEach { tafsirId ->
            preferences.edit().clear().commit()
            val selected = repository.loadReading().copy(selectedTafsirId = tafsirId)

            repository.saveReading(selected)

            assertEquals(tafsirId, repository.loadReading().selectedTafsirId)
        }
    }

    @Test
    fun unsupportedSavedTafsirFallsBackToMuyassar() {
        preferences.edit()
            .putString("reading_preferences", """{"selectedTafsirId":"ar.unknown"}""")
            .commit()

        assertEquals("ar.muyassar", repository.loadReading().selectedTafsirId)
    }
}
