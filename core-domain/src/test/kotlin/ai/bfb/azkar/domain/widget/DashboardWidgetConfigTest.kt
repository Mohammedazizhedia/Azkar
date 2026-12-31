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
        assertEquals(true, config.canvasCompositionEnabled)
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

    @Test fun legacyWidgetElementsConvertToOneUnifiedCanvasComposition() {
        val legacy = DashboardWidgetConfig(
            appWidgetId = 77,
            elements = DashboardWidgetElement.entries.toList(),
            selectedContentIds = listOf("saved-dhikr", "saved-ayah")
        )

        val migrated = legacy.toCanvasComposition()

        assertEquals(true, migrated.canvasCompositionEnabled)
        assertEquals(
            listOf(
                WidgetCanvasElementKind.WEEKDAY,
                WidgetCanvasElementKind.CLOCK,
                WidgetCanvasElementKind.GREGORIAN_DATE,
                WidgetCanvasElementKind.HIJRI_DATE,
                WidgetCanvasElementKind.PRAYER_TIMES,
                WidgetCanvasElementKind.NEXT_PRAYER,
                WidgetCanvasElementKind.COUNTDOWN,
                WidgetCanvasElementKind.PRAYER_ACCOUNTABILITY,
                WidgetCanvasElementKind.SELECTED_CONTENT,
                WidgetCanvasElementKind.DHIKR_COUNTER,
                WidgetCanvasElementKind.QIBLA,
                WidgetCanvasElementKind.QURAN_PROGRESS
            ),
            migrated.canvasElements.map { it.kind }
        )
        assertEquals(listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11), migrated.canvasElements.map { it.zIndex })
        assertEquals(100, migrated.canvasElements.sumOf { it.height })
        assertEquals(true, migrated.canvasElements.first { it.kind == WidgetCanvasElementKind.PRAYER_TIMES }.height > migrated.canvasElements.first { it.kind == WidgetCanvasElementKind.WEEKDAY }.height)
        assertEquals(100, migrated.canvasElements.first().width)
        assertEquals(100, migrated.canvasElements.last().x + migrated.canvasElements.last().width)
    }

    @Test fun enabledCanvasCanIntentionallyContainNoElements() {
        val empty = DashboardWidgetConfig(appWidgetId = 78).copy(
            canvasCompositionEnabled = true,
            canvasElements = emptyList()
        )
        assertEquals(true, empty.canvasCompositionEnabled)
        assertEquals(true, empty.canvasElements.isEmpty())
    }

    @Test fun canvasCounterCardsKeepTheirOwnPlacementSelections() {
        val elements = listOf(
            WidgetCanvasElement(
                id = "counter-morning",
                kind = WidgetCanvasElementKind.DHIKR_COUNTER,
                linkedPlacementIds = listOf("morning-a", "shared")
            ),
            WidgetCanvasElement(
                id = "counter-evening",
                kind = WidgetCanvasElementKind.DHIKR_COUNTER,
                linkedPlacementIds = listOf("evening-b", "shared")
            ),
            WidgetCanvasElement(
                id = "counter-empty",
                kind = WidgetCanvasElementKind.DHIKR_COUNTER
            )
        )

        val selections = widgetDhikrPlacementIdsByCanvasElement(elements, "legacy-default")

        assertEquals(listOf("morning-a", "shared"), selections["counter-morning"])
        assertEquals(listOf("evening-b", "shared"), selections["counter-evening"])
        assertEquals(emptyList<String>(), selections["counter-empty"])
    }

    @Test fun legacyCounterFallbackIsUsedOnlyForSingleCanvasCounter() {
        val single = listOf(
            WidgetCanvasElement(id = "counter", kind = WidgetCanvasElementKind.DHIKR_COUNTER)
        )
        val multiple = single + WidgetCanvasElement(
            id = "counter-two", kind = WidgetCanvasElementKind.DHIKR_COUNTER
        )

        assertEquals(
            listOf("legacy-placement"),
            widgetDhikrPlacementIdsByCanvasElement(single, "legacy-placement")["counter"]
        )
        assertEquals(
            emptyList<String>(),
            widgetDhikrPlacementIdsByCanvasElement(multiple, "legacy-placement")["counter-two"]
        )
    }

    @Test fun overlappingSavedGroupsRenderEachCanonicalDhikrOnlyOnce() {
        data class LinkedDhikr(val placementId: String, val canonicalId: String)
        val selected = listOf(
            LinkedDhikr("morning-placement", "v13:shared"),
            LinkedDhikr("evening-placement", "v13:shared"),
            LinkedDhikr("general-placement", "v13:unique"),
            LinkedDhikr("legacy-blank-a", ""),
            LinkedDhikr("legacy-blank-b", " ")
        )

        val rendered = distinctWidgetDhikrItemsByCanonicalId(selected) { it.canonicalId }

        assertEquals(
            listOf("morning-placement", "general-placement", "legacy-blank-a", "legacy-blank-b"),
            rendered.map { it.placementId }
        )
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
