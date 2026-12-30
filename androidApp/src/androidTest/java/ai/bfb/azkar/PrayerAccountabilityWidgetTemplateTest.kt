package ai.bfb.azkar

import androidx.test.core.app.ApplicationProvider
import android.content.Context
import ai.bfb.azkar.domain.widget.DashboardWidgetElement
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class PrayerAccountabilityWidgetTemplateTest {
    @Test fun catalogContainsAccountabilityTemplateMappedToLiveWidgetElement() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val template = WidgetTemplateCatalog.load(context).first { it.id == "prayer-accountability" }
        assertEquals(
            listOf(DashboardWidgetElement.PRAYER_ACCOUNTABILITY, DashboardWidgetElement.NEXT_PRAYER),
            template.elements
        )
    }
    @Test fun applyingTemplateWritesTheUnifiedCanvasInsteadOfLegacyOnlyElements() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val template = WidgetTemplateCatalog.load(context).first { it.id == "prayer-accountability" }

        val applied = template.applyTo(
            ai.bfb.azkar.domain.widget.DashboardWidgetConfig(appWidgetId = 909)
        )

        assertEquals(true, applied.canvasCompositionEnabled)
        assertEquals(
            listOf(
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.PRAYER_ACCOUNTABILITY,
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.NEXT_PRAYER
            ),
            applied.canvasElements.map { it.kind }
        )
        assertEquals(ai.bfb.azkar.domain.widget.WidgetCanvasLayoutMode.FREEFORM, applied.canvasLayoutMode)
        assertEquals(4, applied.canvasElements.first().x)
        assertEquals(4, applied.canvasElements.first().y)
        assertEquals(92, applied.canvasElements.first().width)
        assertEquals(34, applied.canvasElements.first().height)
        assertEquals(14, applied.canvasElements.first().fontSizeSp)
        assertEquals(ai.bfb.azkar.domain.widget.DashboardWidgetBackground.GLASS, applied.backgroundStyle)
        assertEquals(92, applied.backgroundOpacityPercent)
    }


    @Test fun templateCatalogMapsBatteryQuranAndDhikrToDedicatedCanvasKinds() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val templates = WidgetTemplateCatalog.load(context)
        val battery = templates.first { it.id == "battery-clock" }.canvasElements
        val ayah = templates.first { it.id == "ayah-day" }.canvasElements
        val dhikr = templates.first { it.id == "dhikr-prayer" }.canvasElements

        assertEquals(true, battery.any { it.kind == ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.BATTERY })
        assertEquals(ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.QURAN_VERSE, ayah.single().kind)
        assertEquals(true, dhikr.any { it.kind == ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.DHIKR_STATIC })
    }

    @Test fun everyCatalogTemplateHasAValidCanvasComposition() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val templates = WidgetTemplateCatalog.load(context)

        assertEquals(true, templates.size >= 24)
        templates.forEach { template ->
            assertEquals(true, template.canvasElements.isNotEmpty())
            template.canvasElements.forEach { element ->
                assertEquals(true, element.x + element.width <= 100)
                assertEquals(true, element.y + element.height <= 100)
            }
        }
    }

}
