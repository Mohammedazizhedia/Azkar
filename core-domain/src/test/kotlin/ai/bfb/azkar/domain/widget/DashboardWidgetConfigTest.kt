package ai.bfb.azkar.domain.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DashboardWidgetConfigTest {
    @Test fun widgetThemeContractIncludesAllTwelveDigitalAndGlassPresets() {
        assertEquals(33, DashboardWidgetTheme.entries.size)
        assertEquals(DashboardWidgetTheme.EMERALD_DIGITAL, DashboardWidgetTheme.entries[21])
        assertEquals(DashboardWidgetTheme.NIGHT_DIGITAL, DashboardWidgetTheme.entries[26])
        assertEquals(DashboardWidgetTheme.MINT_GLASS, DashboardWidgetTheme.entries[27])
        assertEquals(DashboardWidgetTheme.SMOKE_GLASS, DashboardWidgetTheme.entries[32])
    }

    @Test fun QuranWirdProgressIsAnAvailableIndependentWidgetElement() {
        assertEquals(true, DashboardWidgetElement.QURAN_WIRD_PROGRESS in DashboardWidgetElement.entries)
    }

    @Test fun independentInstancesCanHaveDifferentLayoutsAndElements() {
        val compact = DashboardWidgetConfig(
            appWidgetId = 10,
            layout = DashboardWidgetLayout.COMPACT,
            elements = listOf(DashboardWidgetElement.CLOCK)
        )
        val expanded = DashboardWidgetConfig(
            appWidgetId = 11,
            layout = DashboardWidgetLayout.EXPANDED,
            elements = listOf(DashboardWidgetElement.PRAYER_TIMES, DashboardWidgetElement.NEXT_PRAYER)
        )
        assertEquals(DashboardWidgetLayout.COMPACT, compact.layout)
        assertEquals(DashboardWidgetLayout.EXPANDED, expanded.layout)
    }

    @Test fun rejectsDuplicateElements() {
        assertThrows(IllegalArgumentException::class.java) {
            DashboardWidgetConfig(
                appWidgetId = 1,
                elements = listOf(DashboardWidgetElement.CLOCK, DashboardWidgetElement.CLOCK)
            )
        }
    }

    @Test fun linkedCounterRequiresStablePlacementIdWhenProvided() {
        val linked = DashboardWidgetConfig(
            appWidgetId = 12,
            elements = listOf(DashboardWidgetElement.LINKED_COUNTER),
            linkedDhikrPlacementId = "morning-ayat-al-kursi"
        )
        assertEquals("morning-ayat-al-kursi", linked.linkedDhikrPlacementId)
        assertThrows(IllegalArgumentException::class.java) {
            DashboardWidgetConfig(appWidgetId = 13, linkedDhikrPlacementId = " ")
        }
    }

    @Test fun backgroundOpacityIsBounded() {
        assertThrows(IllegalArgumentException::class.java) {
            DashboardWidgetConfig(appWidgetId = 1, backgroundOpacityPercent = 101)
        }
    }

    @Test fun widgetBackgroundCanBeGlassOrTransparent() {
        assertEquals(DashboardWidgetBackground.GLASS, DashboardWidgetConfig(appWidgetId = 2, backgroundStyle = DashboardWidgetBackground.GLASS).backgroundStyle)
        assertEquals(DashboardWidgetBackground.TRANSPARENT, DashboardWidgetConfig(appWidgetId = 3, backgroundStyle = DashboardWidgetBackground.TRANSPARENT).backgroundStyle)
    }

    @Test fun canvasSupportsGridAndFreeformWithIndependentElementSettings() {
        val element = WidgetCanvasElement(
            id = "dhikr-counter-main", kind = WidgetCanvasElementKind.DHIKR_COUNTER,
            x = 10, y = 20, width = 80, height = 30,
            linkedPlacementId = "morning-subhanallah", arabicFontFamily = "Amiri",
            latinFontFamily = "Inter", opacityPercent = 85
        )
        val config = DashboardWidgetConfig(
            appWidgetId = 40, canvasLayoutMode = WidgetCanvasLayoutMode.FREEFORM,
            canvasElements = listOf(element), arabicFontFamily = "Amiri", latinFontFamily = "Inter"
        )
        assertEquals(WidgetCanvasLayoutMode.FREEFORM, config.canvasLayoutMode)
        assertEquals("morning-subhanallah", config.canvasElements.single().linkedPlacementId)
        assertEquals(85, config.canvasElements.single().opacityPercent)
    }

    @Test fun canvasRejectsElementsOutsideNormalizedBoundsAndDuplicateIds() {
        assertThrows(IllegalArgumentException::class.java) {
            WidgetCanvasElement(id = "outside", kind = WidgetCanvasElementKind.CLOCK, x = 90, width = 20)
        }
        val duplicate = WidgetCanvasElement(id = "same", kind = WidgetCanvasElementKind.CLOCK)
        assertThrows(IllegalArgumentException::class.java) {
            DashboardWidgetConfig(appWidgetId = 41, canvasElements = listOf(duplicate, duplicate))
        }
    }

    @Test fun rotatingDhikrIntervalRespectsAndroidWidgetRefreshMinimum() {
        assertEquals(900, WidgetCanvasElement(id = "rotation", kind = WidgetCanvasElementKind.DHIKR_ROTATING).rotationIntervalSeconds)
        assertThrows(IllegalArgumentException::class.java) {
            WidgetCanvasElement(id = "too-fast", kind = WidgetCanvasElementKind.DHIKR_ROTATING, rotationIntervalSeconds = 60)
        }
    }

    @Test fun hijriAdjustmentIsBounded() {
        assertThrows(IllegalArgumentException::class.java) {
            DashboardWidgetConfig(appWidgetId = 1, hijriAdjustmentDays = 3)
        }
    }
    @Test fun widgetFontPresetsOfferDistinctArabicAndLatinSystemFamilies() {
        assertEquals(11, WidgetFontPreset.arabicChoices.size)
        assertEquals(8, WidgetFontPreset.latinChoices.size)
        assertEquals(11, WidgetFontPreset.arabicChoices.distinct().size)
        assertEquals(8, WidgetFontPreset.latinChoices.distinct().size)
        assertEquals(5, WidgetFontPreset.bundledArabicChoices.size)
        assertEquals(2, WidgetFontPreset.bundledLatinChoices.size)
        assertEquals(WidgetFontPreset.ARABIC_KUFI, WidgetFontPreset.arabicChoices[2])
        assertEquals(WidgetFontPreset.LATIN_SERIF, WidgetFontPreset.latinChoices[3])
    }

    @Test fun rotatingDhikrCanBeFrozenOrAdvancedByConfiguredInterval() {
        assertEquals(-1, WidgetContentRotation.index(0, 0L, 900, true))
        assertEquals(0, WidgetContentRotation.index(4, 0L, 900, false))
        assertEquals(0, WidgetContentRotation.index(4, 899L, 900, true))
        assertEquals(1, WidgetContentRotation.index(4, 900L, 900, true))
        assertEquals(2, WidgetContentRotation.index(4, 1_800L, 900, true))
        assertEquals(1, WidgetContentRotation.index(4, 86_400L, 86_400, true))
        assertEquals(0, WidgetContentRotation.index(4, 900L, 60, true))
    }

}


class WidgetDesignModelTest {
    @Test fun designIsIndependentFromInstalledWidgetIds() {
        val design = WidgetDesign(
            id = "design-1", name = "لوحة الصباح",
            config = DashboardWidgetConfig(appWidgetId = 0, canvasElements = listOf(
                WidgetCanvasElement("clock", WidgetCanvasElementKind.CLOCK)
            ))
        )
        assertEquals(0, design.config.appWidgetId)
        assertEquals("لوحة الصباح", design.name)
    }

    @Test fun designRejectsInvalidIdentityNameAndBoundWidgetConfig() {
        val valid = DashboardWidgetConfig(appWidgetId = 0)
        assertThrows(IllegalArgumentException::class.java) { WidgetDesign("", "تصميم", valid) }
        assertThrows(IllegalArgumentException::class.java) { WidgetDesign("id", " ", valid) }
        assertThrows(IllegalArgumentException::class.java) { WidgetDesign("id", "x".repeat(61), valid) }
        assertThrows(IllegalArgumentException::class.java) {
            WidgetDesign("id", "تصميم", valid.copy(appWidgetId = 42))
        }
    }
}
