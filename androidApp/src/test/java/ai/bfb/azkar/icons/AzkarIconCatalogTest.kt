package ai.bfb.azkar.icons

import ai.bfb.azkar.domain.settings.IconStyleOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AzkarIconCatalogTest {
    @Test fun catalogIdsAreUniqueAndMatchStableTokens() {
        val ids = AzkarIconCatalog.items.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
        assertEquals(AzkarIconCatalog.items.size, AzkarIconTokens::class.java.declaredFields.count {
            it.name !in setOf("VARIANT_LINE", "VARIANT_FILLED", "VARIANT_SUBTLE_3D") &&
                it.type == String::class.java
        })
        assertEquals(ids.toSet(), setOf(
            AzkarIconTokens.HOME, AzkarIconTokens.ADHKAR_MORNING, AzkarIconTokens.ADHKAR_EVENING,
            AzkarIconTokens.ADHKAR_DAILY_AWRAAD, AzkarIconTokens.ADHKAR_FAVORITES,
            AzkarIconTokens.ADHKAR_TASBIH, AzkarIconTokens.PRAYER_QIBLA, AzkarIconTokens.QURAN_MUSHAF,
            AzkarIconTokens.PRAYER_TIMES, AzkarIconTokens.DAILY_PLAN,
            AzkarIconTokens.WIDGETS_GALLERY, AzkarIconTokens.SETTINGS_DOWNLOADS,
            AzkarIconTokens.PRAYER_FAJR, AzkarIconTokens.PRAYER_DHUHR,
            AzkarIconTokens.PRAYER_ASR, AzkarIconTokens.PRAYER_MAGHRIB,
            AzkarIconTokens.PRAYER_ISHA, AzkarIconTokens.PRAYER_SUNNAH,
            AzkarIconTokens.PLAN_COMPLETED, AzkarIconTokens.PLAN_PROGRESS,
            AzkarIconTokens.SETTINGS_GENERAL, AzkarIconTokens.SETTINGS_APPEARANCE,
            AzkarIconTokens.SETTINGS_PRIVACY, AzkarIconTokens.SETTINGS_ACCESSIBILITY,
            AzkarIconTokens.ACTION_SEARCH, AzkarIconTokens.ACTION_SHARE,
            AzkarIconTokens.ACTION_DOWNLOAD
        ))
    }

    @Test fun legacyAliasesAreUniqueAndAllCatalogEntriesHaveArabicAndEnglishNames() {
        val aliases = AzkarIconCatalog.items.map { it.legacyDrawableName }
        assertEquals(aliases.size, aliases.distinct().size)
        AzkarIconCatalog.items.forEach { spec ->
            org.junit.Assert.assertTrue(spec.nameAr.isNotBlank())
            org.junit.Assert.assertTrue(spec.nameEn.isNotBlank())
            org.junit.Assert.assertTrue(spec.recommendedSizeDp > 0)
        }
    }

    @Test fun eachIconHasThreeDistinctPackagedStyleResources() {
        AzkarIconCatalog.items.forEach { spec ->
            assertNotEquals("${spec.id}: line vs filled", spec.lineRes, spec.filledRes)
            assertNotEquals("${spec.id}: line vs 3D", spec.lineRes, spec.subtle3dRes)
            assertNotEquals("${spec.id}: filled vs 3D", spec.filledRes, spec.subtle3dRes)
            assertEquals(spec.lineRes, resolveAzkarIconDrawable(spec.id, IconStyleOption.REFINED_LINE))
            assertEquals(spec.filledRes, resolveAzkarIconDrawable(spec.id, IconStyleOption.FILLED))
            assertEquals(spec.subtle3dRes, resolveAzkarIconDrawable(spec.id, IconStyleOption.SUBTLE_3D))
        }
    }

    @Test fun everyCatalogIconResolvesAcrossAllGlobalStyles() {
        AzkarIconCatalog.items.forEach { spec ->
            IconStyleOption.values().forEach { style ->
                assertNotNull("${spec.id} / $style", resolveAzkarIconDrawable(spec.id, style))
            }
        }
    }


    @Test fun homeToolIconsKeepTheirSemanticDomains() {
        assertEquals(AzkarIconDomain.ADHKAR_GROUP, AzkarIconCatalog.findById(AzkarIconTokens.ADHKAR_FAVORITES)?.domain)
        assertEquals(AzkarIconDomain.ADHKAR_GROUP, AzkarIconCatalog.findById(AzkarIconTokens.ADHKAR_TASBIH)?.domain)
        assertEquals(AzkarIconDomain.PRAYER, AzkarIconCatalog.findById(AzkarIconTokens.PRAYER_QIBLA)?.domain)
    }

    @Test fun everySettingsSectionUsesItsCanonicalSemanticIcon() {
        assertEquals(AzkarIconTokens.SETTINGS_GENERAL, AzkarIconCatalog.settingsSectionIconId("general"))
        assertEquals(AzkarIconTokens.SETTINGS_APPEARANCE, AzkarIconCatalog.settingsSectionIconId("appearance"))
        assertEquals(AzkarIconTokens.DAILY_PLAN, AzkarIconCatalog.settingsSectionIconId("day"))
        assertEquals(AzkarIconTokens.QURAN_MUSHAF, AzkarIconCatalog.settingsSectionIconId("quran"))
        assertEquals(AzkarIconTokens.SETTINGS_ACCESSIBILITY, AzkarIconCatalog.settingsSectionIconId("experience"))
        assertEquals(AzkarIconTokens.PRAYER_TIMES, AzkarIconCatalog.settingsSectionIconId("prayer"))
        assertEquals(AzkarIconTokens.SETTINGS_PRIVACY, AzkarIconCatalog.settingsSectionIconId("sources"))
        assertEquals(AzkarIconTokens.ADHKAR_DAILY_AWRAAD, AzkarIconCatalog.settingsSectionIconId("groups"))
        assertEquals(AzkarIconTokens.ADHKAR_MORNING, AzkarIconCatalog.settingsSectionIconId("items"))
        assertNull(AzkarIconCatalog.settingsSectionIconId("unknown"))
    }

    @Test fun unknownIconsFailClosed() {
        assertNull(resolveAzkarIconDrawable("ic_unknown", IconStyleOption.REFINED_LINE))
    }
}
