package ai.bfb.azkar

import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import ai.bfb.azkar.data.widget.SharedPreferencesDashboardWidgetConfigRepository
import android.appwidget.AppWidgetManager
import android.content.Context

class AzkarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AzkarWidget()

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        WidgetRefreshWorker.ensureScheduled(context)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val repository = SharedPreferencesDashboardWidgetConfigRepository(context)
        appWidgetIds.forEach(repository::delete)
    }
}
