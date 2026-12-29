package ai.bfb.azkar.data.settings

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.settings.AccessibilitySettings
import ai.bfb.azkar.domain.settings.AdhkarCardDesign
import ai.bfb.azkar.domain.settings.AppSettings
import ai.bfb.azkar.domain.settings.AppearanceMode
import ai.bfb.azkar.domain.settings.CompletionBehavior
import ai.bfb.azkar.domain.settings.GlassMaterial
import ai.bfb.azkar.domain.settings.HomeAppearanceSettings
import ai.bfb.azkar.domain.settings.HomeCardStyle
import ai.bfb.azkar.domain.settings.HomeCardOverride
import ai.bfb.azkar.domain.settings.HomeIconFamily
import ai.bfb.azkar.domain.settings.HomeDensity
import ai.bfb.azkar.domain.settings.HomeThemeMode
import ai.bfb.azkar.domain.settings.HomeBackgroundFit
import ai.bfb.azkar.domain.settings.FontFamilyChoice
import ai.bfb.azkar.domain.settings.ThemeId
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesSettingsRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val preferences = context.getSharedPreferences(
        SharedPreferencesSettingsRepository.PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )
    private lateinit var repository: SharedPreferencesSettingsRepository

    @Before
    fun setUp() {
        preferences.edit().clear().commit()
        repository = SharedPreferencesSettingsRepository(context, preferences)
    }

    @After
    fun tearDown() {
        preferences.edit().clear().commit()
    }

    @Test
    fun legacyPaletteIsIgnoredAndUnifiedThemeIsAlwaysSelected() {
        assertEquals(ThemeId.OBSIDIAN_HALO, repository.load().themeId)
        preferences.edit().putInt("palette", 0).putString("theme_id", "MOONLIT_INDIGO").commit()
        assertEquals(ThemeId.OBSIDIAN_HALO, repository.load().themeId)
    }

    @Test
    fun readsExistingLegacySettingsWithoutLosingValues() {
        preferences.edit()
            .putInt("palette", 1)
            .putFloat("font_scale", 1.25f)
            .putInt("global_target", 50)
            .commit()

        val settings = repository.load()

        assertEquals(ThemeId.OBSIDIAN_HALO, settings.themeId)
        assertEquals(1.25f, settings.accessibility.fontScale)
        assertEquals(50, settings.globalRepetitionDefault)
        assertEquals(AppearanceMode.SYSTEM, settings.appearanceMode)
    }

    @Test
    fun migratesLegacyHardCodedThirtyThreeButPreservesNewExplicitChoice() {
        preferences.edit().putInt("global_target", 33).commit()

        assertEquals(1, repository.load().globalRepetitionDefault)
        assertEquals(1, preferences.getInt("global_target", 0))

        repository.save(AppSettings(globalRepetitionDefault = 33))
        assertEquals(33, repository.load().globalRepetitionDefault)
    }

    @Test
    fun savesAndReloadsTypedSettings() {
        val expected = AppSettings(
            appearanceMode = AppearanceMode.DARK,
            themeId = ThemeId.OBSIDIAN_HALO,
            accessibility = AccessibilitySettings(
                fontScale = 1.35f,
                glassEnabled = true,
                glassOpacity = 0.64f,
                glassGlow = 0.82f,
                glassMaterial = GlassMaterial.CRYSTAL,
                glassIconScale = 1.3f,
                reduceMotion = true,
                hapticsEnabled = false,
                soundEnabled = true
            ),
            globalRepetitionDefault = 99,
            completionBehavior = CompletionBehavior.HIDE_WITH_UNDO,
            keepScreenOnInFocusMode = true
        )

        repository.save(expected)

        assertEquals(expected, repository.load())
        // Legacy palette storage is retired on every save.
        org.junit.Assert.assertFalse(preferences.contains("palette"))
        org.junit.Assert.assertFalse(preferences.contains("theme_id"))
    }

    @Test
    fun newGlassThemesAndMaterialPreferencesRoundTrip() {
        val expected = AppSettings(
            themeId = ThemeId.OBSIDIAN_HALO,
            accessibility = AccessibilitySettings(glassOpacity = 0.58f, glassGlow = 0.91f, glassMaterial = GlassMaterial.LIQUID, glassIconScale = 0.9f)
        )
        repository.save(expected)
        assertEquals(expected, repository.load())
    }

    @Test
    fun homeAppearanceOverridesAndImageLibraryRoundTrip() {
        val home = HomeAppearanceSettings(
            backgroundHex = "",
            surfaceHex = "",
            accentHex = "",
            cardStyle = HomeCardStyle.GLASS,
            cardOpacity = 0.68f,
            cardCornerRadius = 26f,
            iconFamily = HomeIconFamily.ILLUSTRATED,
            iconScale = 1.25f,
            followGlobalTypography = false,
            fontScale = 1.3f,
            fontFamily = FontFamilyChoice.IBM_PLEX_ARABIC,
            cardPaddingDp = 18f,
            sectionSpacingDp = 16f,
            density = HomeDensity.COMPACT,
            backgroundImageUris = listOf("content://media/image/11", "content://media/image/12"),
            selectedBackgroundImageUri = "content://media/image/12",
            backgroundPositionX = 0.2f,
            backgroundPositionY = 0.8f,
            backgroundFit = HomeBackgroundFit.FIT,
            overlayHex = "#0A100E",
            overlayOpacity = 0.52f,
            themeMode = HomeThemeMode.FOLLOW_GLOBAL,
            textHex = "",
            mutedHex = "",
            fontWeight = 800,
            lineHeightMultiplier = 1.25f,
            letterSpacingEm = 0.03f,
            cardOverrides = mapOf(
                "today_plan" to HomeCardOverride(
                    style = HomeCardStyle.OUTLINED,
                    opacity = 0.74f,
                    fontScale = 1.2f,
                    iconScale = 1.1f
                )
            )
        )
        val expected = AppSettings(homeAppearance = home)

        repository.save(expected)

        assertEquals(expected, repository.load())
        org.junit.Assert.assertFalse(preferences.contains("home_background_hex_v1"))
        org.junit.Assert.assertFalse(preferences.contains("home_surface_hex_v1"))
        org.junit.Assert.assertFalse(preferences.contains("home_accent_hex_v1"))
        org.junit.Assert.assertFalse(preferences.contains("home_overlay_hex_v1"))
        org.junit.Assert.assertFalse(preferences.contains("home_theme_mode_v1"))
        org.junit.Assert.assertFalse(preferences.contains("home_text_hex_v1"))
        org.junit.Assert.assertFalse(preferences.contains("home_muted_hex_v1"))
    }

    @Test
    fun cardDesignPreferenceRoundTripsAndDefaultsToNewDesign() {
        assertEquals(AdhkarCardDesign.NEW, repository.load().accessibility.adhkarCardDesign)
        repository.save(AppSettings(accessibility = AccessibilitySettings(adhkarCardDesign = AdhkarCardDesign.CLASSIC)))
        assertEquals(AdhkarCardDesign.CLASSIC, repository.load().accessibility.adhkarCardDesign)
        repository.save(AppSettings(accessibility = AccessibilitySettings(adhkarCardDesign = AdhkarCardDesign.NEW)))
        assertEquals(AdhkarCardDesign.NEW, repository.load().accessibility.adhkarCardDesign)
    }

    @Test
    fun everyCompletionBehaviorRoundTrips() {
        CompletionBehavior.values().forEach { behavior ->
            repository.save(AppSettings(completionBehavior = behavior))
            assertEquals(behavior, repository.load().completionBehavior)
        }
    }

    @Test
    fun wrongStoredTypeFailsWithoutReplacingExistingPreference() {
        preferences.edit().putString("global_target", "not-an-integer").commit()

        org.junit.Assert.assertThrows(ClassCastException::class.java) {
            repository.load()
        }
        assertEquals("not-an-integer", preferences.getString("global_target", null))
    }

    @Test
    fun malformedEnumValuesFallBackSafely() {
        preferences.edit()
            .putString("appearance_mode", "NOT_A_MODE")
            .putString("completion_behavior", "UNKNOWN")
            .putString("theme_id", "UNKNOWN_THEME")
            .commit()

        val settings = repository.load()

        assertEquals(AppearanceMode.SYSTEM, settings.appearanceMode)
        assertEquals(CompletionBehavior.KEEP_VISIBLE, settings.completionBehavior)
        assertEquals(ThemeId.OBSIDIAN_HALO, settings.themeId)
    }
}
