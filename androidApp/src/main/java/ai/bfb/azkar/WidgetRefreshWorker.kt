package ai.bfb.azkar

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import ai.bfb.azkar.data.weather.MetNoWeatherRepository
import ai.bfb.azkar.data.widget.SharedPreferencesDashboardWidgetConfigRepository
import ai.bfb.azkar.data.widget.SharedPreferencesPrayerDashboardRepository
import ai.bfb.azkar.domain.widget.WidgetCanvasElementKind
import java.util.concurrent.TimeUnit

/** Best-effort refresh for clock and prayer countdown; Android may defer execution. */
class WidgetRefreshWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = runCatching {
        val hasWeatherElement = runCatching {
            SharedPreferencesDashboardWidgetConfigRepository(applicationContext).loadAll()
                .any { config -> config.canvasElements.any { it.visible && it.kind == WidgetCanvasElementKind.WEATHER } }
        }.getOrDefault(false)
        if (hasWeatherElement) {
            val location = runCatching { SharedPreferencesPrayerDashboardRepository(applicationContext).load() }.getOrNull()
            val latitude = location?.latitude
            val longitude = location?.longitude
            if (latitude != null && longitude != null) {
                MetNoWeatherRepository.refreshIfStale(
                    applicationContext, latitude, longitude, location.locationLabel
                )
            }
        }
        updateAllAzkarWidgets(applicationContext)
        Result.success()
    }.getOrElse {
        Result.retry()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "azkar_dashboard_widget_refresh_v1"

        fun ensureScheduled(context: Context) {
            val request = PeriodicWorkRequestBuilder<WidgetRefreshWorker>(
                15, TimeUnit.MINUTES
            ).build()
            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun requestRefresh(context: Context) {
            val request = OneTimeWorkRequestBuilder<WidgetRefreshWorker>().build()
            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                "azkar_dashboard_widget_refresh_once",
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
