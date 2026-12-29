package ai.bfb.azkar.quran.standalone

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import ai.bfb.azkar.domain.quran.QuranCalendarTimeHost
import ai.bfb.azkar.domain.quran.QuranScheduleRule
import ai.bfb.azkar.domain.quran.QuranStudyPlan
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/** Standalone host owns its own time zone and reminder work; it never calls Azkar scheduling. */
class QuranStandaloneCalendarTimeHost(context: Context) : QuranCalendarTimeHost {
    private val appContext = context.applicationContext

    override fun operationalDate(epochMillis: Long): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate()

    override fun zoneId(): String = ZoneId.systemDefault().id

    override suspend fun scheduleReminder(plan: QuranStudyPlan, date: LocalDate): String? {
        if (!plan.schedule.reminderEnabled || plan.schedule.preferredTime == null) return null
        require(plan.schedule.occursOn(date)) { "تاريخ التذكير لا يطابق جدول الخطة." }
        val name = uniqueWorkName(plan.id)
        enqueueForDate(appContext, name, plan.title, plan.id, plan.schedule, date, ExistingWorkPolicy.KEEP)
        return name
    }

    override suspend fun cancelReminder(reminderId: String) {
        if (reminderId.isNotBlank()) WorkManager.getInstance(appContext).cancelUniqueWork(reminderId)
    }

    companion object {
        internal const val CHANNEL_ID = "quran_study_reminders"
        private const val KEY_WORK_NAME = "quran_work_name"
        private const val KEY_PLAN_ID = "quran_plan_id"
        private const val KEY_TITLE = "quran_plan_title"
        private const val KEY_RECURRENCE = "quran_recurrence"
        private const val KEY_START_DATE = "quran_start_date"
        private const val KEY_END_DATE = "quran_end_date"
        private const val KEY_WEEKDAYS = "quran_weekdays"
        private const val KEY_TIME = "quran_preferred_time"

        internal fun uniqueWorkName(planId: String): String = "quran-plan-reminder-$planId"

        private fun buildInput(
            workName: String,
            planId: String,
            title: String,
            rule: QuranScheduleRule
        ): Data = Data.Builder()
            .putString(KEY_WORK_NAME, workName)
            .putString(KEY_PLAN_ID, planId)
            .putString(KEY_TITLE, title)
            .putString(KEY_RECURRENCE, rule.recurrence.name)
            .putString(KEY_START_DATE, rule.startDate.toString())
            .putString(KEY_END_DATE, rule.endDate?.toString().orEmpty())
            .putString(KEY_WEEKDAYS, rule.weekdays.sorted().joinToString(","))
            .putString(KEY_TIME, requireNotNull(rule.preferredTime).toString())
            .build()

        private fun enqueueForDate(
            context: Context,
            workName: String,
            title: String,
            planId: String,
            rule: QuranScheduleRule,
            date: LocalDate,
            policy: ExistingWorkPolicy
        ) {
            val time = requireNotNull(rule.preferredTime)
            val target = date.atTime(time).atZone(ZoneId.systemDefault()).toInstant()
            val delay = Duration.between(Instant.now(), target).toMillis().coerceAtLeast(0L)
            val request = OneTimeWorkRequestBuilder<QuranPlanReminderWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(buildInput(workName, planId, title, rule))
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(workName, policy, request)
        }

        internal fun enqueueNext(context: Context, input: Data, date: LocalDate, rule: QuranScheduleRule) {
            val workName = input.getString(KEY_WORK_NAME) ?: return
            val planId = input.getString(KEY_PLAN_ID) ?: return
            val title = input.getString(KEY_TITLE) ?: "ورد قرآني"
            enqueueForDate(context, workName, title, planId, rule, date, ExistingWorkPolicy.APPEND_OR_REPLACE)
        }

        internal fun scheduleFromWorker(context: Context, input: Data, rule: QuranScheduleRule) {
            val today = LocalDate.now(ZoneId.systemDefault())
            val next = generateSequence(today.plusDays(1)) { it.plusDays(1) }
                .take(3_660)
                .firstOrNull(rule::occursOn)
                ?: return
            enqueueNext(context, input, next, rule)
        }

        internal fun showNotification(context: Context, planId: String, title: String) {
            val manager = context.getSystemService(NotificationManager::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                manager.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "تذكيرات القرآن", NotificationManager.IMPORTANCE_DEFAULT)
                )
            }
            val notification = Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("موعد وردك القرآني")
                .setContentText(title)
                .setAutoCancel(true)
                .build()
            manager.notify(planId.hashCode(), notification)
        }

        internal fun decodeRule(input: Data): QuranScheduleRule? = runCatching {
            val recurrence = ai.bfb.azkar.domain.quran.QuranRecurrence.valueOf(
                requireNotNull(input.getString(KEY_RECURRENCE))
            )
            val start = LocalDate.parse(requireNotNull(input.getString(KEY_START_DATE)))
            val end = input.getString(KEY_END_DATE)?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) }
            val weekdays = input.getString(KEY_WEEKDAYS).orEmpty()
                .split(',').filter { it.isNotBlank() }.map(String::toInt).toSet()
            val time = LocalTime.parse(requireNotNull(input.getString(KEY_TIME)))
            QuranScheduleRule(recurrence, start, end, weekdays, time, reminderEnabled = true)
        }.getOrNull()
    }
}

class QuranPlanReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val planId = inputData.getString("quran_plan_id") ?: return Result.failure()
        val title = inputData.getString("quran_plan_title") ?: "ورد قرآني"
        val rule = QuranStandaloneCalendarTimeHost.decodeRule(inputData) ?: return Result.failure()
        val today = LocalDate.now(ZoneId.systemDefault())
        if (rule.occursOn(today)) {
            QuranStandaloneCalendarTimeHost.showNotification(applicationContext, planId, title)
        }
        QuranStandaloneCalendarTimeHost.scheduleFromWorker(applicationContext, inputData, rule)
        return Result.success()
    }
}
