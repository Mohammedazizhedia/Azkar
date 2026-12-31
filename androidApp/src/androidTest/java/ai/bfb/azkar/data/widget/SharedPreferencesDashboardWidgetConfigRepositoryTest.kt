package ai.bfb.azkar.data.widget

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.widget.DashboardWidgetConfig
import ai.bfb.azkar.domain.widget.DashboardWidgetBackground
import ai.bfb.azkar.domain.widget.DashboardWidgetElement
import ai.bfb.azkar.domain.widget.DashboardWidgetLayout
import ai.bfb.azkar.domain.widget.DashboardWidgetTheme
import ai.bfb.azkar.domain.widget.WidgetCanvasLayoutMode
import ai.bfb.azkar.domain.widget.WidgetCanvasElement
import ai.bfb.azkar.domain.widget.WidgetCanvasElementKind
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesDashboardWidgetConfigRepositoryTest {
    private lateinit var context: Context
    private lateinit var repository: SharedPreferencesDashboardWidgetConfigRepository

    @Before fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(
            SharedPreferencesDashboardWidgetConfigRepository.PREFERENCES_NAME, Context.MODE_PRIVATE
        ).edit().clear().commit()
        repository = SharedPreferencesDashboardWidgetConfigRepository(context)
    }

    @Test fun multipleInstancesKeepIndependentConfiguration() {
        val first = DashboardWidgetConfig(
            appWidgetId = 101,
            layout = DashboardWidgetLayout.COMPACT,
            theme = DashboardWidgetTheme.MOONLIT_INDIGO,
            elements = listOf(DashboardWidgetElement.CLOCK)
        )
        val second = DashboardWidgetConfig(
            appWidgetId = 202,
            layout = DashboardWidgetLayout.EXPANDED,
            theme = DashboardWidgetTheme.SMOKE_GLASS,
            elements = listOf(DashboardWidgetElement.PRAYER_TIMES, DashboardWidgetElement.COUNTDOWN, DashboardWidgetElement.PRAYER_ACCOUNTABILITY, DashboardWidgetElement.QURAN_WIRD_PROGRESS),
            selectedContentIds = listOf("personal-reminder"),
            linkedDhikrPlacementId = "morning-ayat-al-kursi",
            backgroundStyle = DashboardWidgetBackground.GLASS,
            backgroundOpacityPercent = 64
        )
        repository.save(first)
        repository.save(second)
        assertEquals(first, repository.load(101))
        assertEquals(second, repository.load(202))
    }

    @Test fun canvasCompositionAndTypographyRoundTripPerWidgetInstance() {
        val config = DashboardWidgetConfig(
            appWidgetId = 303,
            canvasLayoutMode = WidgetCanvasLayoutMode.FREEFORM,
            canvasCompositionEnabled = true,
            canvasElements = listOf(
                WidgetCanvasElement(
                    id = "prayer-panel",
                    kind = WidgetCanvasElementKind.PRAYER_TIMES,
                    x = 12, y = 18, width = 76, height = 42,
                    visible = true, zIndex = 2,
                    arabicFontFamily = "Amiri",
                    latinFontFamily = "Inter",
                    fontSizeSp = 18,
                    textColorArgb = 0xFFFFD700.toInt(),
                    backgroundColorArgb = 0xFF101010.toInt(),
                    opacityPercent = 82
                )
            ),
            arabicFontFamily = "Amiri",
            latinFontFamily = "Inter",
            motionEnabled = false
        )
        repository.save(config)
        assertEquals(config, repository.load(303))
    }

    @Test fun appThemeInheritanceCanBeDisabledPerWidgetAndDefaultsToEnabled() {
        repository.save(DashboardWidgetConfig(appWidgetId = 404))
        repository.save(DashboardWidgetConfig(appWidgetId = 405, followAppTheme = false))
        assertEquals(true, repository.load(404)?.followAppTheme)
        assertEquals(false, repository.load(405)?.followAppTheme)
    }

    @Test fun oneCounterCardCanPersistMultipleDhikrPlacements() {
        val config = DashboardWidgetConfig(
            appWidgetId = 808,
            canvasCompositionEnabled = true,
            canvasElements = listOf(
                WidgetCanvasElement(
                    id = "multi-dhikr",
                    kind = WidgetCanvasElementKind.DHIKR_COUNTER,
                    linkedPlacementId = "morning-first",
                    linkedPlacementIds = listOf("morning-first", "evening-second", "general-third")
                )
            )
        )
        repository.save(config)
        val loaded = requireNotNull(repository.load(808))
        assertEquals(
            listOf("morning-first", "evening-second", "general-third"),
            loaded.canvasElements.single().linkedPlacementIds
        )
        assertEquals(config, loaded)
    }

    @Test fun multipleCounterCardsPersistIndependentSelections() {
        val config = DashboardWidgetConfig(
            appWidgetId = 809,
            canvasCompositionEnabled = true,
            canvasElements = listOf(
                WidgetCanvasElement(
                    id = "morning-counter",
                    kind = WidgetCanvasElementKind.DHIKR_COUNTER,
                    linkedPlacementIds = listOf("morning-a", "shared"),
                    useDailyPlanAdhkar = true
                ),
                WidgetCanvasElement(
                    id = "evening-counter",
                    kind = WidgetCanvasElementKind.DHIKR_COUNTER,
                    linkedPlacementIds = listOf("evening-b", "shared")
                )
            )
        )

        repository.save(config)

        val restored = requireNotNull(repository.load(809))
        assertEquals(config, restored)
        assertEquals(true, restored.canvasElements.first { it.id == "morning-counter" }.useDailyPlanAdhkar)
        assertEquals(false, restored.canvasElements.first { it.id == "evening-counter" }.useDailyPlanAdhkar)
        assertEquals(
            listOf("morning-a", "shared"),
            restored.canvasElements.first { it.id == "morning-counter" }.linkedPlacementIds
        )
        assertEquals(
            listOf("evening-b", "shared"),
            restored.canvasElements.first { it.id == "evening-counter" }.linkedPlacementIds
        )
    }

    @Test fun deletingOneInstanceDoesNotDeleteAnother() {
        repository.save(DashboardWidgetConfig(appWidgetId = 101))
        repository.save(DashboardWidgetConfig(appWidgetId = 202))
        repository.delete(101)
        assertEquals(null, repository.load(101))
        assertEquals(202, repository.load(202)?.appWidgetId)
    }
    @Test fun legacySavedConfigurationMigratesToCanvasOnFirstReadAndKeepsSettings() {
        val preferences = context.getSharedPreferences(
            SharedPreferencesDashboardWidgetConfigRepository.PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )
        preferences.edit().putString(
            "dashboard_widget_configs_v1",
            """[{"appWidgetId":505,"layout":"EXPANDED","theme":"MOONLIT_INDIGO","elements":["CLOCK","PRAYER_TIMES","QURAN_WIRD_PROGRESS","LINKED_COUNTER"],"selectedContentIds":["saved-dhikr"],"useArabicDigits":false,"hijriAdjustmentDays":1,"showSeconds":true,"linkedDhikrPlacementId":"morning-main","backgroundStyle":"GLASS","backgroundOpacityPercent":64}]"""
        ).commit()

        val migrated = requireNotNull(repository.load(505))

        assertEquals(505, migrated.appWidgetId)
        assertEquals(true, migrated.canvasCompositionEnabled)
        assertEquals(
            listOf(
                WidgetCanvasElementKind.CLOCK,
                WidgetCanvasElementKind.PRAYER_TIMES,
                WidgetCanvasElementKind.QURAN_PROGRESS,
                WidgetCanvasElementKind.DHIKR_COUNTER
            ),
            migrated.canvasElements.map { it.kind }
        )
        assertEquals(listOf("saved-dhikr"), migrated.selectedContentIds)
        assertEquals("morning-main", migrated.linkedDhikrPlacementId)
        assertEquals(DashboardWidgetLayout.EXPANDED, migrated.layout)
        assertEquals(DashboardWidgetTheme.MOONLIT_INDIGO, migrated.theme)
        assertEquals(DashboardWidgetBackground.GLASS, migrated.backgroundStyle)
        assertEquals(64, migrated.backgroundOpacityPercent)
        assertEquals(false, migrated.useArabicDigits)
        assertEquals(1, migrated.hijriAdjustmentDays)
        assertEquals(true, migrated.showSeconds)

        val persisted = org.json.JSONArray(
            requireNotNull(preferences.getString("dashboard_widget_configs_v1", null))
        ).getJSONObject(0)
        assertEquals(true, persisted.getBoolean("canvasCompositionEnabled"))
        assertEquals(4, persisted.getJSONArray("canvasElements").length())
    }

    @Test fun savingLegacyConfigurationAlwaysWritesCanvasComposition() {
        repository.save(
            DashboardWidgetConfig(
                appWidgetId = 707,
                elements = listOf(DashboardWidgetElement.CLOCK, DashboardWidgetElement.PRAYER_TIMES)
            )
        )

        val saved = requireNotNull(repository.load(707))
        assertEquals(true, saved.canvasCompositionEnabled)
        assertEquals(
            listOf(WidgetCanvasElementKind.CLOCK, WidgetCanvasElementKind.PRAYER_TIMES),
            saved.canvasElements.map { it.kind }
        )
    }

    @Test fun explicitlyEmptyCanvasPersistsAsFactoryComposition() {
        val config = DashboardWidgetConfig(
            appWidgetId = 606,
            canvasCompositionEnabled = true,
            canvasElements = emptyList()
        )
        repository.save(config)
        assertEquals(config, repository.load(606))
    }

    @Test fun savedCanvasConfigurationWithoutNewFlagKeepsUsingCanvasRenderer() {
        val preferences = context.getSharedPreferences(
            SharedPreferencesDashboardWidgetConfigRepository.PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )
        preferences.edit().putString(
            "dashboard_widget_configs_v1",
            """[{"appWidgetId":506,"layout":"STANDARD","theme":"FOLLOW_APP","elements":["CLOCK"],"selectedContentIds":[],"canvasElements":[{"id":"clock","kind":"CLOCK","x":0,"y":0,"width":100,"height":100}]}]"""
        ).commit()

        assertEquals(true, repository.load(506)?.canvasCompositionEnabled)
    }

}
