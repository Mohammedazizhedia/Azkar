package ai.bfb.azkar

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.Instant
import java.time.ZonedDateTime
import ai.bfb.azkar.data.dailyplan.DailyPlanOperationalDayPreferencesStore
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleStore
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.data.dailyplan.DailyPlanProjectionCoordinator
import ai.bfb.azkar.data.dailyplan.DailyPlanDateProgressStore
import ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgressStore
import ai.bfb.azkar.data.dailyplan.DailyPlanDateResolution
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.ProjectedPlanItem
import ai.bfb.azkar.data.widget.SharedPreferencesPrayerDashboardRepository
import ai.bfb.azkar.domain.dailyplan.OperationalDayMode
import ai.bfb.azkar.domain.widget.prayerTimesFor

/**
 * Local reminders for the user's saved daily plan. The rolling next two
 * operational dates are scheduled; saving a plan replaces pending reminders.
 */
internal fun shouldDeliverDailyPlanReminder(
    taskExists: Boolean,
    isDhikr: Boolean,
    taskCompleted: Boolean,
    isPriority: Boolean,
    missedReminder: Boolean
): Boolean = taskExists && !taskCompleted &&
    (!missedReminder || (isDhikr && isPriority))

internal fun dailyPlanReminderTriggerAtMillis(
    date: LocalDate,
    time: LocalTime,
    zone: ZoneId,
    leadMinutes: Long
): Long = LocalDateTime.of(date, time).atZone(zone).toInstant().toEpochMilli() - leadMinutes * 60_000L

internal fun shouldDeliverPlanReminderWithSettings(
    remindersEnabled: Boolean,
    missedReminder: Boolean,
    missedRemindersEnabled: Boolean
): Boolean = remindersEnabled && (!missedReminder || missedRemindersEnabled)

internal fun shouldReplayDeferredPlanReminder(
    triggerAtMillis: Long,
    nowMillis: Long,
    maxAgeMillis: Long = 12L * 60L * 60L * 1000L
): Boolean = triggerAtMillis > 0L && triggerAtMillis <= nowMillis &&
    nowMillis - triggerAtMillis <= maxAgeMillis

internal fun hasDhikrTaskMembers(singleDhikrId: String?, groupedDhikrCount: Int): Boolean =
    !singleDhikrId.isNullOrBlank() || groupedDhikrCount > 0

internal fun shouldScheduleMissedDhikrReminder(
    remindersEnabled: Boolean,
    isDhikr: Boolean,
    isPriority: Boolean,
    isCompleted: Boolean,
    missedAtMillis: Long,
    nowMillis: Long
): Boolean = remindersEnabled && isDhikr && isPriority && !isCompleted && missedAtMillis > nowMillis

internal object DailyPlanAlarmScheduler {
    private const val PREFS = "azkar_daily_plan_alarm_ids"
    private const val PLAN_PREFS = "azkar_daily_plans_v1"
    private const val ACTION = "ai.bfb.azkar.DAILY_PLAN_REMINDER"
    private const val PENDING_PREFS = "azkar_daily_plan_pending_reminders"
    private const val PENDING_KEY = "pending"

    internal fun notificationsAvailable(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) return false
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (!manager.areNotificationsEnabled()) return false
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            manager.getNotificationChannel("azkar_daily_plan_reminders")?.importance != NotificationManager.IMPORTANCE_NONE
    }

    internal fun deferReminder(context: Context, intent: Intent) {
        val payload = JSONObject()
            .put("triggerAt", intent.getLongExtra("reminder_trigger_at", System.currentTimeMillis()))
            .put("task_title", intent.getStringExtra("task_title"))
            .put("task_detail", intent.getStringExtra("task_detail"))
            .put("task_time", intent.getStringExtra("task_time"))
            .put("reminder_minutes", intent.getIntExtra("reminder_minutes", 0))
            .put("task_id", intent.getStringExtra("task_id"))
            .put("task_date", intent.getStringExtra("task_date"))
            .put("task_dhikr_id", intent.getStringExtra("task_dhikr_id"))
            .put("missed_reminder", intent.getBooleanExtra("missed_reminder", false))
            .put("task_benefit", intent.getStringExtra("task_benefit"))
            .put("task_source", intent.getStringExtra("task_source"))
            .put("open_plan_task_id", intent.getStringExtra("open_plan_task_id"))
            .put("is_v2_plan_task", intent.getBooleanExtra("is_v2_plan_task", false))
        val prefs = context.getSharedPreferences(PENDING_PREFS, Context.MODE_PRIVATE)
        val pending = prefs.getStringSet(PENDING_KEY, emptySet()).orEmpty().toMutableSet()
        pending += payload.toString()
        prefs.edit().putStringSet(PENDING_KEY, pending).apply()
    }

    internal fun deliverPendingIfPermitted(context: Context) {
        val prefs = context.getSharedPreferences(PENDING_PREFS, Context.MODE_PRIVATE)
        val settings = context.getSharedPreferences("azkar_preferences", Context.MODE_PRIVATE)
        if (!settings.getBoolean("daily_plan_reminders_enabled", true)) {
            prefs.edit().remove(PENDING_KEY).apply()
            return
        }
        if (!notificationsAvailable(context)) return
        val pending = prefs.getStringSet(PENDING_KEY, emptySet()).orEmpty().toSet()
        if (pending.isEmpty()) return
        val remaining = mutableSetOf<String>()
        pending.forEach { raw ->
            val payload = runCatching { JSONObject(raw) }.getOrNull() ?: return@forEach
            if (!shouldReplayDeferredPlanReminder(payload.optLong("triggerAt", 0L), System.currentTimeMillis())) return@forEach
            val replay = Intent(context, DailyPlanAlarmReceiver::class.java).setAction(ACTION)
                .putExtra("task_title", payload.optString("task_title"))
                .putExtra("task_detail", payload.optString("task_detail"))
                .putExtra("task_time", payload.optString("task_time"))
                .putExtra("reminder_minutes", payload.optInt("reminder_minutes", 0))
                .putExtra("task_id", payload.optString("task_id"))
                .putExtra("task_date", payload.optString("task_date"))
                .putExtra("task_dhikr_id", payload.optString("task_dhikr_id"))
                .putExtra("missed_reminder", payload.optBoolean("missed_reminder", false))
                .putExtra("task_benefit", payload.optString("task_benefit"))
                .putExtra("task_source", payload.optString("task_source"))
                .putExtra("open_plan_task_id", payload.optString("open_plan_task_id"))
                .putExtra("is_v2_plan_task", payload.optBoolean("is_v2_plan_task", false))
            try {
                DailyPlanAlarmReceiver().onReceive(context.applicationContext, replay)
            } catch (_: Exception) {
                remaining += raw
            }
        }
        prefs.edit().putStringSet(PENDING_KEY, remaining).apply()
    }

    fun scheduleUpcoming(context: Context) {
        val app = context.applicationContext
        val manager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelExisting(app, manager)
        val remindersEnabled = app.getSharedPreferences("azkar_preferences", Context.MODE_PRIVATE)
            .getBoolean("daily_plan_reminders_enabled", true)
        if (!remindersEnabled) {
            app.getSharedPreferences(PENDING_PREFS, Context.MODE_PRIVATE).edit().remove(PENDING_KEY).apply()
            return
        }
        val now = System.currentTimeMillis()
        val operationalPreferences = runCatching {
            DailyPlanOperationalDayPreferencesStore(app).load()
        }.getOrDefault(ai.bfb.azkar.data.dailyplan.DailyPlanOperationalDayPreferences())
        val prayerPreferences = runCatching {
            SharedPreferencesPrayerDashboardRepository(app).load()
        }.getOrNull()
        val zone = prayerPreferences?.let { runCatching { ZoneId.of(it.timeZoneId) }.getOrNull() }
            ?: ZoneId.systemDefault()
        val mode = operationalPreferences.mode
        val operationalToday = runCatching {
            if (mode == OperationalDayMode.MIDNIGHT_TO_MIDNIGHT) Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
            else {
                val config = requireNotNull(prayerPreferences)
                resolveDailyPlanOperationalDate(Instant.ofEpochMilli(now), mode, zone) { date -> prayerTimesFor(config, date) }
            }
        }.getOrDefault(Instant.ofEpochMilli(now).atZone(zone).toLocalDate())
        val missedRemindersEnabled = app.getSharedPreferences("azkar_preferences", Context.MODE_PRIVATE)
            .getBoolean("missed_dhikr_reminders_enabled", false)
        val scheduledIds = mutableSetOf<String>()
        for (offset in 0..1) {
            val date = operationalToday.plusDays(offset.toLong())
            val raw = app.getSharedPreferences(PLAN_PREFS, Context.MODE_PRIVATE).getString(date.toString(), null) ?: continue
            val tasks = runCatching { JSONArray(raw) }.getOrNull() ?: continue
            for (index in 0 until tasks.length()) {
                val task = runCatching { tasks.getJSONObject(index) }.getOrNull() ?: continue
                if (task.optBoolean("completed", false)) continue
                val time = runCatching { LocalTime.parse(task.optString("scheduledTime")) }.getOrNull() ?: continue
                val taskId = task.optString("id").takeIf { it.isNotBlank() } ?: continue
                val title = task.optString("title", "مهمة من خطة اليوم")
                val detail = task.optString("detail")
                val benefit = task.optString("benefit")
                val source = task.optString("source")
                val dhikrId = task.optString("dhikrId").takeIf { it.isNotBlank() }
                val lead = task.optInt("reminderMinutes", 10).coerceIn(0, 60).toLong()
                val dueDate = dailyPlanTaskDueDate(date, task.optInt("scheduleDayOffset", 0))
                val dueAt = LocalDateTime.of(dueDate, time).atZone(zone).toInstant().toEpochMilli()
                val triggerAt = dailyPlanReminderTriggerAtMillis(dueDate, time, zone, lead)
                if (triggerAt > now) {
                    val requestCode = ("$date:$taskId:scheduled").hashCode() and 0x7fffffff
                    val intent = Intent(app, DailyPlanAlarmReceiver::class.java)
                        .setAction(ACTION)
                        .putExtra("task_title", title)
                        .putExtra("task_detail", detail)
                        .putExtra("task_time", time.toString())
                        .putExtra("reminder_minutes", lead.toInt())
                        .putExtra("task_id", taskId)
                        .putExtra("task_date", date.toString())
                        .putExtra("reminder_trigger_at", triggerAt)
                        .putExtra("task_dhikr_id", dhikrId)
                        .putExtra("open_plan_task_id", taskId)
                    val pending = PendingIntent.getBroadcast(
                        app, requestCode, intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && manager.canScheduleExactAlarms()) {
                        manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
                    } else {
                        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
                    }
                    scheduledIds += requestCode.toString()
                }
                // Only explicitly prioritized Dhikr tasks receive the additional
                // gentle missed-task reminder. Quran tasks are not changed here.
                val missedAt = dueAt + 30L * 60_000L
                if (shouldScheduleMissedDhikrReminder(
                        remindersEnabled = missedRemindersEnabled,
                        isDhikr = hasDhikrTaskMembers(dhikrId, task.optJSONArray("dhikrIds")?.length() ?: 0),
                        isPriority = task.optBoolean("priority", false),
                        isCompleted = task.optBoolean("completed", false),
                        missedAtMillis = missedAt,
                        nowMillis = now
                    )) {
                        val requestCode = ("$date:$taskId:missed").hashCode() and 0x7fffffff
                        val missedIntent = Intent(app, DailyPlanAlarmReceiver::class.java)
                            .setAction(ACTION)
                            .putExtra("task_title", title)
                            .putExtra("task_detail", detail)
                            .putExtra("task_time", time.toString())
                            .putExtra("task_id", taskId)
                            .putExtra("task_date", date.toString())
                            .putExtra("reminder_trigger_at", missedAt)
                            .putExtra("task_dhikr_id", dhikrId)
                            .putExtra("missed_reminder", true)
                            .putExtra("task_benefit", benefit)
                            .putExtra("task_source", source)
                        val missedPending = PendingIntent.getBroadcast(
                            app, requestCode, missedIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && manager.canScheduleExactAlarms()) {
                            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, missedAt, missedPending)
                        } else {
                            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, missedAt, missedPending)
                        }
                        scheduledIds += requestCode.toString()
                    }
                }
            }
        // V2 has its own projection and progress ledgers. Reuse the same AlarmManager
        // and notification receiver, but never read or mutate V1 task storage for V2.
        scheduleV2Upcoming(app, manager, zone, operationalToday, now, scheduledIds)

        if (scheduledIds.isNotEmpty()) {
            // Refresh the rolling two-day window at the configured operational boundary.
            val refreshAtInstant = runCatching {
                when (mode) {
                    OperationalDayMode.MIDNIGHT_TO_MIDNIGHT ->
                        operationalToday.plusDays(1).atStartOfDay(zone).toInstant()
                    OperationalDayMode.FAJR_TO_FAJR -> {
                        val config = requireNotNull(prayerPreferences)
                        val date = operationalToday.plusDays(1)
                        ZonedDateTime.of(date, prayerTimesFor(config, date).fajr, zone).toInstant()
                    }
                    OperationalDayMode.MAGHRIB_TO_MAGHRIB -> {
                        val config = requireNotNull(prayerPreferences)
                        ZonedDateTime.of(operationalToday, prayerTimesFor(config, operationalToday).maghrib, zone).toInstant()
                    }
                }
            }.getOrDefault(operationalToday.plusDays(1).atStartOfDay(zone).toInstant())
            val refreshDate = operationalToday.plusDays(1)
            val refreshAt = refreshAtInstant.toEpochMilli()
            val refreshId = ("window-refresh:$refreshDate").hashCode() and 0x7fffffff
            val refreshIntent = Intent(app, DailyPlanAlarmReceiver::class.java)
                .setAction(ACTION)
                .putExtra("window_refresh", true)
            val refreshPending = PendingIntent.getBroadcast(
                app, refreshId, refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && manager.canScheduleExactAlarms()) {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, refreshAt, refreshPending)
            } else {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, refreshAt, refreshPending)
            }
            scheduledIds += refreshId.toString()
        }
        app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putStringSet("ids", scheduledIds).apply()
    }

    private fun scheduleV2Upcoming(
        context: Context,
        manager: AlarmManager,
        zone: ZoneId,
        operationalToday: LocalDate,
        nowMillis: Long,
        scheduledIds: MutableSet<String>
    ) {
        val closureStore = DailyPlanClosureStore(context)
        val ruleStore = DailyPlanRuleStore(context)
        val coordinator = DailyPlanProjectionCoordinator(ruleStore, closureStore)
        val dateProgress = DailyPlanDateProgressStore(context, closureStore = closureStore)
        val dhikrProgress = DailyPlanDhikrProgressStore(context, closureStore = closureStore)
        for (offset in 0..1) {
            val date = operationalToday.plusDays(offset.toLong())
            val resolution = runCatching { coordinator.resolve(date) }.getOrNull()
            val open = resolution as? DailyPlanDateResolution.Open ?: continue
            open.projection.items.forEach { projected ->
                val item = projected.item
                val rawTime = item.scheduledAt ?: item.prayerGoal?.executionTime?.toString() ?: return@forEach
                val time = runCatching { LocalTime.parse(rawTime) }.getOrNull() ?: return@forEach
                if (isV2ReminderItemCompleted(date, projected, dateProgress, dhikrProgress)) return@forEach
                val dueAt = LocalDateTime.of(date, time).atZone(zone).toInstant().toEpochMilli()
                if (dueAt <= nowMillis) return@forEach
                // If the plan is authored inside the normal 10-minute lead window,
                // schedule the reminder promptly instead of silently dropping it.
                val triggerAt = dailyPlanReminderTriggerAtMillis(date, time, zone, 10L)
                    .coerceAtLeast(nowMillis + 1_000L)
                val requestCode = ("v2:$date:${projected.projectionId}:scheduled").hashCode() and 0x7fffffff
                val axisLabel = when (item.axis) {
                    PlanAxis.ADHKAR -> "ذكر"
                    PlanAxis.QURAN -> "ورد قرآني"
                    PlanAxis.PRAYER -> "هدف صلاة"
                }
                val dhikrId = item.canonicalContentId.orEmpty()
                val intent = Intent(context, DailyPlanAlarmReceiver::class.java)
                    .setAction(ACTION)
                    .putExtra("is_v2_plan_task", true)
                    .putExtra("task_title", item.title)
                    .putExtra("task_detail", axisLabel)
                    .putExtra("task_time", time.toString())
                    .putExtra("reminder_minutes", 10)
                    .putExtra("task_id", projected.projectionId)
                    .putExtra("task_date", date.toString())
                    .putExtra("reminder_trigger_at", triggerAt)
                    .putExtra("task_dhikr_id", dhikrId)
                    .putExtra("open_plan_task_id", projected.projectionId)
                val pending = PendingIntent.getBroadcast(
                    context, requestCode, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && manager.canScheduleExactAlarms()) {
                    manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
                } else {
                    manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
                }
                scheduledIds += requestCode.toString()
            }
        }
    }

    internal fun isV2ReminderItemCompleted(
        date: LocalDate,
        projected: ProjectedPlanItem,
        dateProgressStore: DailyPlanDateProgressStore,
        dhikrProgressStore: DailyPlanDhikrProgressStore
    ): Boolean {
        val item = projected.item
        val task = dateProgressStore.loadTaskProgress(date)[projected.projectionId]
        return when (item.axis) {
            PlanAxis.ADHKAR -> {
                val ids = item.legacyPayload?.dhikrIds.orEmpty().ifEmpty {
                    listOfNotNull(item.canonicalContentId)
                }
                if (ids.isEmpty()) {
                    task?.taskCompleted == true || (task?.completedUnits ?: 0) >= item.target
                } else {
                    val counts = dhikrProgressStore.load(date)
                    task?.taskCompleted == true || ids.all { id ->
                        id in task?.completedDhikrIds.orEmpty() || counts.count(id) >= item.target
                    }
                }
            }
            PlanAxis.QURAN -> {
                val pages = dateProgressStore.loadProjectedQuranPageProgress(date)[projected.projectionId]
                pages?.isComplete == true ||
                    task?.taskCompleted == true || (task?.completedUnits ?: 0) >= item.target
            }
            PlanAxis.PRAYER ->
                task?.taskCompleted == true || (task?.completedUnits ?: 0) >= item.target
        }
    }

    private fun cancelExisting(context: Context, manager: AlarmManager) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.getStringSet("ids", emptySet()).orEmpty().forEach { raw ->
            val id = raw.toIntOrNull() ?: return@forEach
            val pending = PendingIntent.getBroadcast(
                context, id, Intent(context, DailyPlanAlarmReceiver::class.java).setAction(ACTION),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pending != null) { manager.cancel(pending); pending.cancel() }
        }
        prefs.edit().remove("ids").apply()
    }
}

internal class DailyPlanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.getBooleanExtra("window_refresh", false)) {
            DailyPlanAlarmScheduler.scheduleUpcoming(context.applicationContext)
            return
        }
        val taskDate = intent.getStringExtra("task_date").orEmpty()
        val taskId = intent.getStringExtra("task_id").orEmpty()
        val taskDhikrId = intent.getStringExtra("task_dhikr_id").orEmpty()
        val missedReminder = intent.getBooleanExtra("missed_reminder", false)
        val reminderSettings = context.getSharedPreferences("azkar_preferences", Context.MODE_PRIVATE)
        if (!shouldDeliverPlanReminderWithSettings(
                remindersEnabled = reminderSettings.getBoolean("daily_plan_reminders_enabled", true),
                missedReminder = missedReminder,
                missedRemindersEnabled = reminderSettings.getBoolean("missed_dhikr_reminders_enabled", false)
            )
        ) return
        val isV2Task = intent.getBooleanExtra("is_v2_plan_task", false)
        val v2Current = if (isV2Task) runCatching {
            val date = LocalDate.parse(taskDate)
            val closureStore = DailyPlanClosureStore(context.applicationContext)
            val resolution = DailyPlanProjectionCoordinator(
                DailyPlanRuleStore(context.applicationContext), closureStore
            ).resolve(date) as? DailyPlanDateResolution.Open ?: return@runCatching null
            val projected = resolution.projection.items.firstOrNull { it.projectionId == taskId }
                ?: return@runCatching null
            val currentTime = projected.item.scheduledAt
                ?: projected.item.prayerGoal?.executionTime?.toString()
            if (currentTime != intent.getStringExtra("task_time")) return@runCatching null
            if (projected.item.canonicalContentId.orEmpty() != intent.getStringExtra("task_dhikr_id").orEmpty()) {
                return@runCatching null
            }
            val dateProgress = DailyPlanDateProgressStore(context.applicationContext, closureStore = closureStore)
            val dhikrProgress = DailyPlanDhikrProgressStore(context.applicationContext, closureStore = closureStore)
            val completed = DailyPlanAlarmScheduler.isV2ReminderItemCompleted(date, projected, dateProgress, dhikrProgress)
            projected to completed
        }.getOrNull() else null
        val currentTask = if (!isV2Task) runCatching {
            val raw = context.getSharedPreferences("azkar_daily_plans_v1", Context.MODE_PRIVATE)
                .getString(taskDate, null) ?: return@runCatching null
            val tasks = JSONArray(raw)
            (0 until tasks.length()).asSequence()
                .map { tasks.optJSONObject(it) }
                .filterNotNull()
                .firstOrNull { it.optString("id") == taskId }
        }.getOrNull() else null
        val currentDhikrId = if (isV2Task) {
            v2Current?.first?.item?.canonicalContentId.orEmpty()
        } else {
            currentTask?.optString("dhikrId")?.takeIf { it.isNotBlank() }.orEmpty()
        }
        if (isV2Task) {
            if (v2Current == null || v2Current.second) return
        } else {
            val isDhikr = currentDhikrId.isNotBlank() || (currentTask?.optJSONArray("dhikrIds")?.length() ?: 0) > 0
            if (!shouldDeliverDailyPlanReminder(
                    taskExists = currentTask != null && currentDhikrId == taskDhikrId,
                    isDhikr = isDhikr,
                    taskCompleted = currentTask?.optBoolean("completed", false) ?: true,
                    isPriority = currentTask?.optBoolean("priority", false) ?: false,
                    missedReminder = missedReminder
                )
            ) return
        }
        if (!DailyPlanAlarmScheduler.notificationsAvailable(context)) {
            DailyPlanAlarmScheduler.deferReminder(context, intent)
            return
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "azkar_daily_plan_reminders"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "تذكيرات خطة الورد", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "تنبيهات قبل مواعيد الأذكار والورد القرآني في خطتك اليومية"
                }
            )
        }
        val title = intent.getStringExtra("task_title") ?: "موعد وردك"
        val detail = intent.getStringExtra("task_detail").orEmpty()
        val time = intent.getStringExtra("task_time").orEmpty()
        val lead = intent.getIntExtra("reminder_minutes", 0)
        val benefit = intent.getStringExtra("task_benefit").orEmpty()
        val source = intent.getStringExtra("task_source").orEmpty()
        val launch = Intent(context, MainActivity::class.java)
            .putExtra("open_daily_plan", true)
            .putExtra("open_plan_task_dhikr_id", currentDhikrId)
            .putExtra("open_plan_task_id", intent.getStringExtra("open_plan_task_id") ?: taskId)
            .putExtra("open_plan_task_date", taskDate)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val launchRequestCode = ("open:$taskDate:$taskId").hashCode() and 0x7fffffff
        val contentIntent = PendingIntent.getActivity(
            context, launchRequestCode, launch,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(context, channelId)
            else Notification.Builder(context)
        val reminderTitle = if (missedReminder) "فاتك ذكر مهم: $title"
            else if (lead > 0) "اقترب موعد: $title" else "حان موعد: $title"
        val reminderText = if (missedReminder) {
            listOf(
                "لم يُسجّل إكمال هذا الذكر في موعده. يمكنك استكماله الآن.",
                benefit.takeIf { it.isNotBlank() }?.let { "الفائدة المذكورة في الموسوعة: $it" },
                source.takeIf { it.isNotBlank() }?.let { "المصدر: $it" }
            ).filterNotNull().joinToString(" • ")
        } else listOf(detail, time).filter { it.isNotBlank() }.joinToString(" • ")
        builder.setSmallIcon(R.drawable.ic_notification_prayer)
            .setContentTitle(reminderTitle)
            .setContentText(reminderText)
            .setStyle(Notification.BigTextStyle().bigText(reminderText))
            .setCategory(Notification.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .setPriority(Notification.PRIORITY_HIGH)
        val notificationId = intent.getStringExtra("task_id").orEmpty().hashCode() and 0x7fffffff
        manager.notify(notificationId, builder.build())
    }
}
