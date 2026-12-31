package ai.bfb.azkar.icons

import ai.bfb.azkar.domain.settings.IconStyleOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AzkarIconCatalogTest {
    @Test fun catalogIdsAreUnique() {
        assertEquals(AzkarIconCatalog.items.size, AzkarIconCatalog.items.map { it.id }.distinct().size)
    }

    @Test fun suppliedIconsResolveAcrossEveryStyle() {
        listOf("ic_adhkar_morning", "ic_adhkar_evening", "ic_prayer_times", "ic_daily_plan", "ic_widgets_gallery").forEach { id ->
            IconStyleOption.values().forEach { style -> assertNotNull("$id / $style", resolveAzkarIconDrawable(id, style)) }
        }
    }

    @Test fun missingQuranArtworkDoesNotInventOrResolveAnAsset() {
        assertNull(resolveAzkarIconDrawable("ic_quran_mushaf", IconStyleOption.REFINED_LINE))
    }
}
