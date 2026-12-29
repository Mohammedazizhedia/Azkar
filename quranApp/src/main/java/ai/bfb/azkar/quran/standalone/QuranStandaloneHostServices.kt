package ai.bfb.azkar.quran.standalone

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.app.PendingIntent
import android.content.Intent
import ai.bfb.azkar.domain.quran.QuranCalendarTimeHost
import ai.bfb.azkar.domain.quran.QuranStudyPlan
import ai.bfb.azkar.data.quran.QuranOfflinePackageRepository
import ai.bfb.azkar.data.quranws.QuranWsPageStore
import java.io.File

/** Standalone owns its own DataStore namespace and local calendar/reminder adapter. */
class QuranStandaloneHostServices(context: Context) {
    val studyRepository = ai.bfb.azkar.data.quran.QuranStudyCenterDataStore(
        context.applicationContext,
        storageNamespace = "standalone"
    )
    val calendarTime: QuranCalendarTimeHost = StandaloneQuranCalendarTimeHost(context.applicationContext)
    val offlineQuranPackageRepository = QuranOfflinePackageRepository(
        context.applicationContext,
        File(context.filesDir, "quran")
    )
    fun pageStore(): QuranWsPageStore = QuranWsPageStore(
        File(context.filesDir, "quran-ws/madinah-pages-data-v0.7.0")
    )
}

class StandaloneQuranCalendarTimeHost(context: Context) : QuranCalendarTimeHost {
    private val appContext = context.applicationContext
    private val workManager = WorkManager.getInstance(appContext)
    private val zone: ZoneId get() = ZoneId.systemDefault()

    override fun operationalDate(epochMillis: Long): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()

    override fun zoneId(): String = zone.id

    override suspend fun scheduleReminder(plan: QuranStudyPlan, date: LocalDate): String? {
        if (!plan.schedule.reminderEnabled) return null
        val preferredTime = plan.schedule.preferredTime ?: return null
        val reminderInstant = date.atTime(preferredTime).atZone(zone).toInstant()
        val delay = Duration.between(Instant.now(), reminderInstant).toMillis()
        if (delay <= 0L) return null

        val uniqueName = reminderWorkName(plan.id, date)
        val input = workDataOf(
            StandaloneQuranReminderWorker.KEY_PLAN_ID to plan.id,
            StandaloneQuranReminderWorker.KEY_PLAN_TITLE to plan.title,
            StandaloneQuranReminderWorker.KEY_DATE to date.toString()
        )
        val request = OneTimeWorkRequestBuilder<StandaloneQuranReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(input)
            .addTag(TAG)
            .addTag(uniqueName)
            .build()
        workManager.enqueueUniqueWork(uniqueName, ExistingWorkPolicy.REPLACE, request)
        return uniqueName
    }

    override suspend fun cancelReminder(reminderId: String) {
        if (reminderId.startsWith(PREFIX)) workManager.cancelUniqueWork(reminderId)
    }

    private fun reminderWorkName(planId: String, date: LocalDate) = "$PREFIX$planId-$date"

    private companion object {
        const val PREFIX = "quran-standalone-reminder-"
        const val TAG = "quran-standalone-reminders"
    }
}

class StandaloneQuranReminderWorker(
    context: Context,
    parameters: WorkerParameters
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val planTitle = inputData.getString(KEY_PLAN_TITLE)?.takeIf(String::isNotBlank) ?: return Result.failure()
        val date = inputData.getString(KEY_DATE)?.takeIf(String::isNotBlank) ?: return Result.failure()
        val notificationManager = applicationContext.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notificationManager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "تذكيرات القرآن", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val intent = Intent(applicationContext, QuranStandaloneActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            inputData.getString(KEY_PLAN_ID).orEmpty().hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .setContentTitle("موعد الورد القرآني")
            .setContentText("$planTitle • $date")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        return try {
            if (NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()) {
                NotificationManagerCompat.from(applicationContext).notify(
                    (inputData.getString(KEY_PLAN_ID).orEmpty().hashCode() and 0x7fffffff).coerceAtLeast(1),
                    notification
                )
            }
            Result.success()
        } catch (_: SecurityException) {
            Result.success()
        }
    }

    companion object {
        const val KEY_PLAN_ID = "plan_id"
        const val KEY_PLAN_TITLE = "plan_title"
        const val KEY_DATE = "plan_date"
        private const val CHANNEL_ID = "quran_standalone_reminders_v1"
    }
}
