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
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * Local reminders for the user's saved daily plan. Only today and tomorrow are
 * scheduled; saving a plan replaces the previous pending reminders.
 */
internal object DailyPlanAlarmScheduler {
    private const val PREFS = "azkar_daily_plan_alarm_ids"
    private const val PLAN_PREFS = "azkar_daily_plans_v1"
    private const val ACTION = "ai.bfb.azkar.DAILY_PLAN_REMINDER"

    fun scheduleUpcoming(context: Context) {
        val app = context.applicationContext
        val manager = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelExisting(app, manager)
        val now = System.currentTimeMillis()
        val zone = ZoneId.systemDefault()
        val reminderPreferences = app.getSharedPreferences("azkar_preferences", Context.MODE_PRIVATE)
        val dhikrRemindersEnabled = reminderPreferences.getBoolean("daily_plan_dhikr_reminders_enabled", true)
        val missedDhikrRemindersEnabled = reminderPreferences.getBoolean("daily_plan_missed_dhikr_reminders_enabled", false)
        val scheduledIds = mutableSetOf<String>()
        for (offset in 0..1) {
            val date = LocalDate.now(zone).plusDays(offset.toLong())
            val raw = app.getSharedPreferences(PLAN_PREFS, Context.MODE_PRIVATE).getString(date.toString(), null) ?: continue
            val tasks = runCatching { JSONArray(raw) }.getOrNull() ?: continue
            for (index in 0 until tasks.length()) {
                val task = runCatching { tasks.getJSONObject(index) }.getOrNull() ?: continue
                if (task.optBoolean("completed", false)) continue
                // The global Dhikr reminder switch does not affect Quran tasks.
                if (task.optString("dhikrId").isNotBlank() && !dhikrRemindersEnabled) continue
                val time = runCatching { LocalTime.parse(task.optString("scheduledTime")) }.getOrNull() ?: continue
                val lead = task.optInt("reminderMinutes", 10).coerceIn(0, 60).toLong()
                val taskId = task.optString("id").takeIf { it.isNotBlank() } ?: continue
                val title = task.optString("title", "مهمة من خطة اليوم")
                val detail = task.optString("detail")
                val isDhikrTask = task.optString("dhikrId").isNotBlank()

                val triggerAt = LocalDateTime.of(date, time).atZone(zone).minusMinutes(lead).toInstant().toEpochMilli()
                if (triggerAt > now) {
                    val requestCode = ("$date:$taskId:reminder").hashCode() and 0x7fffffff
                    val intent = Intent(app, DailyPlanAlarmReceiver::class.java)
                        .setAction(ACTION)
                        .putExtra("task_title", title)
                        .putExtra("task_detail", detail)
                        .putExtra("task_time", time.toString())
                        .putExtra("reminder_minutes", lead.toInt())
                        .putExtra("task_id", taskId)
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

                if (isDhikrTask && missedDhikrRemindersEnabled) {
                    val missedAt = LocalDateTime.of(date, time).atZone(zone).plusMinutes(5).toInstant().toEpochMilli()
                    if (missedAt > now) {
                        val missedRequestCode = ("$date:$taskId:missed").hashCode() and 0x7fffffff
                        val missedIntent = Intent(app, DailyPlanAlarmReceiver::class.java)
                            .setAction(ACTION)
                            .putExtra("missed_task", true)
                            .putExtra("task_date", date.toString())
                            .putExtra("task_id", taskId)
                            .putExtra("task_title", title)
                            .putExtra("task_detail", detail)
                        val missedPending = PendingIntent.getBroadcast(
                            app, missedRequestCode, missedIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && manager.canScheduleExactAlarms()) {
                            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, missedAt, missedPending)
                        } else {
                            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, missedAt, missedPending)
                        }
                        scheduledIds += missedRequestCode.toString()
                    }
                }
            }
        }
        val tomorrow = LocalDate.now(zone).plusDays(1)
        val tomorrowPlanRaw = app.getSharedPreferences(PLAN_PREFS, Context.MODE_PRIVATE).getString(tomorrow.toString(), null)
        val hasTomorrowPlan = runCatching { JSONArray(tomorrowPlanRaw ?: "[]").length() > 0 }.getOrDefault(false)
        if (scheduledIds.isNotEmpty() || hasTomorrowPlan) {
            // Refresh the two-day reminder window at midnight. If tomorrow has a
            // saved plan, the receiver also announces that it is now today's plan.
            val refreshDate = tomorrow
            val refreshAt = refreshDate.atStartOfDay(zone).toInstant().toEpochMilli()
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

private fun notifyDailyPlanActivated(context: Context) {
    if (Build.VERSION.SDK_INT >= 33 &&
        context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
    ) return
    val today = LocalDate.now(ZoneId.systemDefault())
    val preferences = context.getSharedPreferences("azkar_daily_plans_v1", Context.MODE_PRIVATE)
    val taskCount = runCatching {
        JSONArray(preferences.getString(today.toString(), null) ?: "[]").length()
    }.getOrDefault(0)
    if (taskCount == 0) return

    val state = context.getSharedPreferences("azkar_daily_plan_alarm_ids", Context.MODE_PRIVATE)
    val marker = "activated_$today"
    if (state.getBoolean(marker, false)) return
    if (!state.edit().putBoolean(marker, true).commit()) return

    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val channelId = "azkar_daily_plan_reminders"
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        manager.createNotificationChannel(
            NotificationChannel(channelId, "تذكيرات خطة الورد", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "تنبيه عند بدء خطة اليوم الجديدة"
            }
        )
    }
    val launch = Intent(context, MainActivity::class.java)
        .putExtra("open_daily_plan", true)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    val contentIntent = PendingIntent.getActivity(
        context, 8402, launch,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(context, channelId)
        else Notification.Builder(context)
    builder.setSmallIcon(R.drawable.ic_notification_prayer)
        .setContentTitle("خطة اليوم جاهزة")
        .setContentText("بدأ يوم جديد بخطتك • $taskCount مهمة")
        .setCategory(Notification.CATEGORY_REMINDER)
        .setAutoCancel(true)
        .setContentIntent(contentIntent)
        .setPriority(Notification.PRIORITY_DEFAULT)
    manager.notify(("daily-plan-activated:$today").hashCode() and 0x7fffffff, builder.build())
}

private fun notifyMissedDhikrTask(context: Context, intent: Intent) {
    if (Build.VERSION.SDK_INT >= 33 &&
        context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
    ) return
    val preferences = context.getSharedPreferences("azkar_preferences", Context.MODE_PRIVATE)
    if (!preferences.getBoolean("daily_plan_dhikr_reminders_enabled", true) ||
        !preferences.getBoolean("daily_plan_missed_dhikr_reminders_enabled", false)
    ) return

    val date = runCatching { LocalDate.parse(intent.getStringExtra("task_date")) }.getOrNull() ?: return
    val taskId = intent.getStringExtra("task_id")?.takeIf { it.isNotBlank() } ?: return
    val raw = context.getSharedPreferences("azkar_daily_plans_v1", Context.MODE_PRIVATE).getString(date.toString(), null) ?: return
    val stillPending = runCatching {
        val tasks = JSONArray(raw)
        (0 until tasks.length()).any { index ->
            val task = tasks.getJSONObject(index)
            task.optString("id") == taskId &&
                task.optString("dhikrId").isNotBlank() &&
                !task.optBoolean("completed", false)
        }
    }.getOrDefault(false)
    if (!stillPending) return

    val state = context.getSharedPreferences("azkar_daily_plan_alarm_ids", Context.MODE_PRIVATE)
    val marker = "missed_notified:$date:$taskId"
    if (state.getBoolean(marker, false)) return
    if (!state.edit().putBoolean(marker, true).commit()) return

    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val channelId = "azkar_daily_plan_reminders"
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        manager.createNotificationChannel(
            NotificationChannel(channelId, "تذكيرات خطة الورد", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "تذكيرات الأذكار المخطط لها"
            }
        )
    }
    val launch = Intent(context, MainActivity::class.java)
        .putExtra("open_daily_plan", true)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    val contentIntent = PendingIntent.getActivity(
        context, ("missed-plan:$date:$taskId").hashCode(), launch,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val title = intent.getStringExtra("task_title") ?: "وردك المحدد"
    val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(context, channelId)
        else Notification.Builder(context)
    builder.setSmallIcon(R.drawable.ic_notification_prayer)
        .setContentTitle("لم يُسجّل إنجاز الذكر بعد موعده")
        .setContentText("$title • يمكنك استكماله الآن")
        .setCategory(Notification.CATEGORY_REMINDER)
        .setAutoCancel(true)
        .setContentIntent(contentIntent)
        .setPriority(Notification.PRIORITY_DEFAULT)
    manager.notify(("missed-dhikr:$date:$taskId").hashCode() and 0x7fffffff, builder.build())
}

internal class DailyPlanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.getBooleanExtra("window_refresh", false)) {
            notifyDailyPlanActivated(context.applicationContext)
            DailyPlanAlarmScheduler.scheduleUpcoming(context.applicationContext)
            return
        }
        if (intent.getBooleanExtra("missed_task", false)) {
            notifyMissedDhikrTask(context.applicationContext, intent)
            return
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) return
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
        val launch = Intent(context, MainActivity::class.java)
            .putExtra("open_daily_plan", true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val contentIntent = PendingIntent.getActivity(
            context, 8401, launch,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(context, channelId)
            else Notification.Builder(context)
        builder.setSmallIcon(R.drawable.ic_notification_prayer)
            .setContentTitle(if (lead > 0) "اقترب موعد: $title" else "حان موعد: $title")
            .setContentText(listOf(detail, time).filter { it.isNotBlank() }.joinToString(" • "))
            .setCategory(Notification.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .setPriority(Notification.PRIORITY_HIGH)
        val notificationId = intent.getStringExtra("task_id").orEmpty().hashCode() and 0x7fffffff
        manager.notify(notificationId, builder.build())
    }
}
