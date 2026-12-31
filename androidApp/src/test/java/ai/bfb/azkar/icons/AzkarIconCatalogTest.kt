package ai.bfb.azkar.icons

import ai.bfb.azkar.domain.settings.IconStyleOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AzkarIconCatalogTest {
    @Test fun catalogIdsAreUnique() {
        assertEquals(AzkarIconCatalog.items.size, AzkarIconCatalog.items.map { it.id }.distinct().size)
    }

    @Test fun completePackCatalogHasAllApprovedSemanticIcons() {
        val expected = setOf(
            "ic_adhkar_morning", "ic_adhkar_evening", "ic_adhkar_daily_awraad",
            "ic_quran_mushaf", "ic_prayer_times", "ic_daily_plan", "ic_widgets_gallery",
            "ic_settings_downloads", "ic_prayer_fajr", "ic_prayer_dhuhr", "ic_prayer_asr",
            "ic_prayer_maghrib", "ic_prayer_isha", "ic_prayer_sunnah", "ic_plan_completed",
            "ic_plan_progress", "ic_settings_general", "ic_settings_appearance",
            "ic_settings_privacy", "ic_settings_accessibility", "ic_action_search",
            "ic_action_share", "ic_action_download"
        )
        assertEquals(expected, AzkarIconCatalog.items.map { it.id }.toSet())
    }

    @Test fun everyCatalogIconResolvesAcrossAllGlobalStyles() {
        AzkarIconCatalog.items.forEach { spec ->
            IconStyleOption.values().forEach { style ->
                assertNotNull("${spec.id} / $style", resolveAzkarIconDrawable(spec.id, style))
            }
        }
    }

    @Test fun eachIconHasThreeDistinctPackagedStyleResources() {
        AzkarIconCatalog.items.forEach { spec ->
            val line = resolveAzkarIconDrawable(spec.id, IconStyleOption.REFINED_LINE)
            val filled = resolveAzkarIconDrawable(spec.id, IconStyleOption.FILLED)
            val threeD = resolveAzkarIconDrawable(spec.id, IconStyleOption.SUBTLE_3D)
            assertNotNull(spec.id, line)
            assertNotNull(spec.id, filled)
            assertNotNull(spec.id, threeD)
            assertNotEquals("${spec.id}: line vs filled", line, filled)
            assertNotEquals("${spec.id}: line vs 3D", line, threeD)
            assertNotEquals("${spec.id}: filled vs 3D", filled, threeD)
        }
    }

    @Test fun unknownIconsFailClosed() {
        assertNull(resolveAzkarIconDrawable("ic_unknown", IconStyleOption.REFINED_LINE))
    }
}
