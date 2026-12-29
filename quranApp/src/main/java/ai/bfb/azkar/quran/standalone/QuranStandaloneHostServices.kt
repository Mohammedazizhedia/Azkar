package ai.bfb.azkar.quran.standalone

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import ai.bfb.azkar.domain.quran.QuranCalendarTimeHost
import ai.bfb.azkar.domain.quran.QuranRecurrence
import ai.bfb.azkar.domain.quran.QuranScheduleRule
import ai.bfb.azkar.domain.quran.QuranStudyPlan
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/** Standalone owns its own DataStore namespace and local calendar/reminder adapter. */
class QuranStandaloneHostServices(context: Context) {
    val studyRepository = ai.bfb.azkar.data.quran.QuranStudyCenterDataStore(
        context.applicationContext,
        storageNamespace = "standalone"
    )
    val calendarTime: QuranCalendarTimeHost = StandaloneQuranCalendarTimeHost(context.applicationContext)
}

/** One unique work chain per plan. Each firing schedules only the next occurrence. */
class StandaloneQuranCalendarTimeHost(context: Context) : QuranCalendarTimeHost {
    private val appContext = context.applicationContext
    private val workManager = WorkManager.getInstance(appContext)
    private val zone: ZoneId get() = ZoneId.systemDefault()

    override fun operationalDate(epochMillis: Long): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()

    override fun zoneId(): String = zone.id

    override suspend fun scheduleReminder(plan: QuranStudyPlan, date: LocalDate): String? {
        if (!plan.schedule.reminderEnabled || plan.schedule.preferredTime == null) return null
        val uniqueName = reminderWorkName(plan.id)
        enqueue(appContext, uniqueName, plan.title, plan.id, plan.schedule, date, ExistingWorkPolicy.KEEP, oneOff = !plan.schedule.occursOn(date))
        return uniqueName
    }

    override suspend fun cancelReminder(reminderId: String) {
        if (reminderId.startsWith(PREFIX)) workManager.cancelUniqueWork(reminderId)
    }

    companion object {
        const val PREFIX = "quran-standalone-reminder-"
        fun reminderWorkName(planId: String) = "$PREFIX$planId"

        fun inputData(workName: String, planId: String, title: String, rule: QuranScheduleRule, date: LocalDate, oneOff: Boolean): Data =
            workDataOf(
                StandaloneQuranReminderWorker.KEY_WORK_NAME to workName,
                StandaloneQuranReminderWorker.KEY_PLAN_ID to planId,
                StandaloneQuranReminderWorker.KEY_PLAN_TITLE to title,
                StandaloneQuranReminderWorker.KEY_DATE to date.toString(),
                StandaloneQuranReminderWorker.KEY_RECURRENCE to rule.recurrence.name,
                StandaloneQuranReminderWorker.KEY_START_DATE to rule.startDate.toString(),
                StandaloneQuranReminderWorker.KEY_END_DATE to rule.endDate?.toString().orEmpty(),
                StandaloneQuranReminderWorker.KEY_WEEKDAYS to rule.weekdays.sorted().joinToString(","),
                StandaloneQuranReminderWorker.KEY_TIME to requireNotNull(rule.preferredTime).toString(),
                StandaloneQuranReminderWorker.KEY_ONE_OFF to oneOff
            )

        fun enqueue(
            context: Context,
            workName: String,
            title: String,
            planId: String,
            rule: QuranScheduleRule,
            date: LocalDate,
            policy: ExistingWorkPolicy,
            oneOff: Boolean = false
        ) {
            val at = date.atTime(requireNotNull(rule.preferredTime)).atZone(ZoneId.systemDefault()).toInstant()
            val delay = Duration.between(Instant.now(), at).toMillis().coerceAtLeast(0L)
            val request = OneTimeWorkRequestBuilder<StandaloneQuranReminderWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(inputData(workName, planId, title, rule, date, oneOff))
                .addTag(PREFIX + planId)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(workName, policy, request)
        }

        fun enqueueNext(context: Context, input: Data, rule: QuranScheduleRule, nextDate: LocalDate) {
            val workName = input.getString(StandaloneQuranReminderWorker.KEY_WORK_NAME) ?: return
            val planId = input.getString(StandaloneQuranReminderWorker.KEY_PLAN_ID) ?: return
            val title = input.getString(StandaloneQuranReminderWorker.KEY_PLAN_TITLE) ?: "ورد قرآني"
            enqueue(context, workName, title, planId, rule, nextDate, ExistingWorkPolicy.APPEND_OR_REPLACE)
        }

        fun decodeRule(input: Data): QuranScheduleRule? = runCatching {
            val recurrence = QuranRecurrence.valueOf(requireNotNull(input.getString(StandaloneQuranReminderWorker.KEY_RECURRENCE)))
            val startDate = LocalDate.parse(requireNotNull(input.getString(StandaloneQuranReminderWorker.KEY_START_DATE)))
            val endDate = input.getString(StandaloneQuranReminderWorker.KEY_END_DATE)
                ?.takeIf(String::isNotBlank)?.let { LocalDate.parse(it) }
            val weekdays = input.getString(StandaloneQuranReminderWorker.KEY_WEEKDAYS).orEmpty()
                .split(',').filter(String::isNotBlank).map(String::toInt).toSet()
            val time = LocalTime.parse(requireNotNull(input.getString(StandaloneQuranReminderWorker.KEY_TIME)))
            QuranScheduleRule(recurrence, startDate, endDate, weekdays, time, reminderEnabled = true)
        }.getOrNull()

        fun nextDate(rule: QuranScheduleRule, after: LocalDate): LocalDate? =
            generateSequence(after.plusDays(1)) { it.plusDays(1) }
                .take(3_660)
                .firstOrNull(rule::occursOn)

        fun showNotification(context: Context, planId: String, title: String, date: String) {
            val manager = context.getSystemService(NotificationManager::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                manager.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "تذكيرات القرآن", NotificationManager.IMPORTANCE_DEFAULT)
                )
            }
            val intent = Intent(context, QuranStandaloneActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                planId.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
                .setContentTitle("موعد الورد القرآني")
                .setContentText("$title • $date")
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()
            try {
                if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                    NotificationManagerCompat.from(context).notify(
                        (planId.hashCode() and 0x7fffffff).coerceAtLeast(1),
                        notification
                    )
                }
            } catch (_: SecurityException) {
                // Permission is optional; the plan remains valid and reminders can be enabled later.
            }
        }

        const val CHANNEL_ID = "quran_standalone_reminders_v1"
    }
}

class StandaloneQuranReminderWorker(
    context: Context,
    parameters: WorkerParameters
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val planId = inputData.getString(KEY_PLAN_ID)?.takeIf(String::isNotBlank) ?: return Result.failure()
        val title = inputData.getString(KEY_PLAN_TITLE)?.takeIf(String::isNotBlank) ?: return Result.failure()
        val date = inputData.getString(KEY_DATE)?.takeIf(String::isNotBlank)?.let {
            runCatching { LocalDate.parse(it) }.getOrNull()
        } ?: return Result.failure()
        val rule = StandaloneQuranCalendarTimeHost.decodeRule(inputData) ?: return Result.failure()
        val today = LocalDate.now(ZoneId.systemDefault())
        val oneOff = inputData.getBoolean(KEY_ONE_OFF, false)
        if (today == date && (oneOff || rule.occursOn(today))) {
            StandaloneQuranCalendarTimeHost.showNotification(applicationContext, planId, title, date.toString())
        }
        val next = StandaloneQuranCalendarTimeHost.nextDate(rule, today)
        if (next != null) {
            StandaloneQuranCalendarTimeHost.enqueueNext(applicationContext, inputData, rule, next)
        }
        return Result.success()
    }

    companion object {
        const val KEY_WORK_NAME = "quran_work_name"
        const val KEY_PLAN_ID = "plan_id"
        const val KEY_PLAN_TITLE = "plan_title"
        const val KEY_DATE = "plan_date"
        const val KEY_RECURRENCE = "recurrence"
        const val KEY_START_DATE = "start_date"
        const val KEY_END_DATE = "end_date"
        const val KEY_WEEKDAYS = "weekdays"
        const val KEY_TIME = "preferred_time"
        const val KEY_ONE_OFF = "one_off"
    }
}

/** Standalone-only reader preferences; never reads or mutates Azkar settings. */
class QuranStandaloneReaderPreferences(context: Context) {
    private val preferences = context.getSharedPreferences("quran_reader_standalone_v1", Context.MODE_PRIVATE)

    fun lastPage(): Int = preferences.getInt(KEY_LAST_PAGE, 1).coerceIn(1, 604)

    fun saveLastPage(page: Int) {
        require(page in 1..604)
        check(preferences.edit().putInt(KEY_LAST_PAGE, page).commit()) { "تعذر حفظ موضع القراءة." }
    }

    fun loadAppearance(): QuranReaderAppearance = QuranReaderAppearance(
        presentationStage = preferences.getInt("presentation_stage", 0).coerceIn(0, 2),
        zoomStep = preferences.getInt("zoom_step", 0).coerceIn(0, 4),
        tajweedEnabled = preferences.getBoolean("tajweed_enabled", false),
        marker3dEnabled = preferences.getBoolean("marker_3d_enabled", true),
        marker3dDepth = preferences.getFloat("marker_3d_depth", 1f).coerceIn(0.5f, 1.8f),
        surahFramesEnabled = preferences.getBoolean("surah_frames_enabled", true),
        surahHeader3dEnabled = preferences.getBoolean("surah_header_3d_enabled", true),
        ornamentsEnabled = preferences.getBoolean("ornaments_enabled", true),
        paperColorArgb = preferences.getInt("paper_color_argb", -1),
        ornamentStyle = preferences.getString("ornament_style", "mushaf-hafs-madinah-kabir").orEmpty()
    )

    fun saveAppearance(value: QuranReaderAppearance) {
        check(preferences.edit()
            .putInt("presentation_stage", value.presentationStage)
            .putInt("zoom_step", value.zoomStep)
            .putBoolean("tajweed_enabled", value.tajweedEnabled)
            .putBoolean("marker_3d_enabled", value.marker3dEnabled)
            .putFloat("marker_3d_depth", value.marker3dDepth)
            .putBoolean("surah_frames_enabled", value.surahFramesEnabled)
            .putBoolean("surah_header_3d_enabled", value.surahHeader3dEnabled)
            .putBoolean("ornaments_enabled", value.ornamentsEnabled)
            .putInt("paper_color_argb", value.paperColorArgb)
            .putString("ornament_style", value.ornamentStyle)
            .commit()) { "تعذر حفظ إعدادات عرض المصحف." }
    }

    private companion object {
        const val KEY_LAST_PAGE = "last_page"
    }
}
