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
    }

}
