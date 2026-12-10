package ai.bfb.azkar

import ai.bfb.azkar.data.prayer.SharedPreferencesPrayerAccountabilityRepository
import ai.bfb.azkar.domain.prayer.FardPrayer
import ai.bfb.azkar.domain.prayer.MissedPrayerReason
import ai.bfb.azkar.domain.prayer.PrayerAccountabilityEngine
import ai.bfb.azkar.domain.prayer.PrayerOutcome
import ai.bfb.azkar.domain.prayer.accountabilityDateForPrayer
import androidx.core.app.NotificationCompat

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import android.provider.Settings
import ai.bfb.azkar.data.widget.SharedPreferencesPrayerDashboardRepository
import ai.bfb.azkar.domain.widget.PrayerDashboardPreferences
import ai.bfb.azkar.domain.widget.PrayerName
import ai.bfb.azkar.domain.widget.PrayerTimeSource
import ai.bfb.azkar.domain.widget.PrayerTimeCalculator
import ai.bfb.azkar.domain.widget.PrayerCoordinates
import java.time.LocalDate
import java.time.LocalTime
import java.time.DayOfWeek
import java.time.ZoneId
import java.time.ZonedDateTime
import org.json.JSONObject

internal fun shouldReplayDeferredPrayerFollowUp(
    triggerAtMillis: Long,
    nowMillis: Long,
    maxAgeMillis: Long = 6L * 60L * 60L * 1000L
): Boolean = triggerAtMillis > 0L && triggerAtMillis <= nowMillis &&
    nowMillis - triggerAtMillis <= maxAgeMillis

internal fun shouldShowPrayerFollowUpForOutcome(outcome: PrayerOutcome): Boolean =
    outcome == PrayerOutcome.NOT_RECORDED || outcome == PrayerOutcome.NOT_YET

internal enum class IqamaReminderMode { DISABLED, AFTER_ADHAN, FIXED_TIME }

internal data class IqamaReminderSetting(
    val mode: IqamaReminderMode = IqamaReminderMode.DISABLED,
    val delayMinutes: Int = 15,
    val fixedTime: String = "19:00"
) {
    init {
        require(delayMinutes in 5..120)
        require(runCatching { LocalTime.parse(fixedTime) }.isSuccess) { "وقت الإقامة الثابت يجب أن يكون بصيغة HH:mm" }
    }

    fun reminderAt(prayerAt: ZonedDateTime): ZonedDateTime? = when (mode) {
        IqamaReminderMode.DISABLED -> null
        IqamaReminderMode.AFTER_ADHAN -> prayerAt.plusMinutes(delayMinutes.toLong())
        IqamaReminderMode.FIXED_TIME -> {
            val target = ZonedDateTime.of(prayerAt.toLocalDate(), LocalTime.parse(fixedTime), prayerAt.zone)
            target.takeIf { it.isAfter(prayerAt) }
        }
    }
}

private val IQAMA_PRAYERS = listOf(
    PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA
)

internal data class PrayerAutomationPreferences(
    val enabledPrayers: Set<PrayerName> = setOf(PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA),
    val prayerNotifications: Boolean = false,
    val iqamaSettings: Map<PrayerName, IqamaReminderSetting> = emptyMap(),
    val smartSilentMode: Boolean = false,
    val fridayModeEnabled: Boolean = false,
    val fridayQuietMinutesBefore: Int = 20,
    val fridaySilentDurationMinutes: Int = 90,
    val silentDurationMinutes: Int = 15,
    val reminderMinutesBefore: Int = 10,
    val adhanEnabled: Boolean = false,
    val adhanPrayers: Set<PrayerName> = setOf(PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA),
    val adhanAudioUris: Map<PrayerName, String> = emptyMap(),
    val adhanVolumePercent: Int = 85
) {
    init {
        require(silentDurationMinutes in 5..120)
        require(fridayQuietMinutesBefore in 0..60)
        require(fridaySilentDurationMinutes in 30..180)
        require(reminderMinutesBefore in 0..60)
        require(iqamaSettings.keys.all { it in IQAMA_PRAYERS })
        require(adhanVolumePercent in 0..100)
        require(adhanAudioUris.values.all { it.isNotBlank() })
    }

    fun iqamaSettingFor(prayer: PrayerName): IqamaReminderSetting =
        iqamaSettings[prayer] ?: IqamaReminderSetting()

    fun hasIqamaReminder(): Boolean =
        iqamaSettings.values.any { it.mode != IqamaReminderMode.DISABLED }
}

internal class PrayerAutomationRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("azkar_prayer_automation", Context.MODE_PRIVATE)
    fun load(): PrayerAutomationPreferences {
        // One-time migration preserves the old global setting for all five prayers.
        // Existing per-prayer values always win if a partially migrated install is encountered.
        if (!prefs.getBoolean("iqama_per_prayer_migrated", false)) {
            val legacyEnabled = prefs.getBoolean("iqama_reminder", false)
            val legacyDelay = prefs.getInt("iqama_delay_minutes", 15).coerceIn(5, 60)
            val migration = prefs.edit()
            IQAMA_PRAYERS.forEach { prayer ->
                val modeKey = "iqama_mode_${prayer.name}"
                if (!prefs.contains(modeKey)) {
                    migration.putString(modeKey, if (legacyEnabled) IqamaReminderMode.AFTER_ADHAN.name else IqamaReminderMode.DISABLED.name)
                    migration.putInt("iqama_delay_${prayer.name}", legacyDelay)
                    migration.putString("iqama_fixed_time_${prayer.name}", "19:00")
                }
            }
            check(migration.putBoolean("iqama_per_prayer_migrated", true).commit()) {
                "تعذر ترحيل إعدادات تذكير الإقامة القديمة"
            }
        }
        val names = prefs.getStringSet("enabled_prayers", null)
        val iqamaSettings = IQAMA_PRAYERS.associateWith { prayer ->
            val mode = runCatching {
                IqamaReminderMode.valueOf(prefs.getString("iqama_mode_${prayer.name}", null) ?: IqamaReminderMode.DISABLED.name)
            }.getOrDefault(IqamaReminderMode.DISABLED)
            IqamaReminderSetting(
                mode = mode,
                delayMinutes = prefs.getInt("iqama_delay_${prayer.name}", 15).coerceIn(5, 120),
                fixedTime = prefs.getString("iqama_fixed_time_${prayer.name}", "19:00")
                    ?.takeIf { runCatching { LocalTime.parse(it) }.isSuccess } ?: "19:00"
            )
        }
        return PrayerAutomationPreferences(
            enabledPrayers = names?.mapNotNull { runCatching { PrayerName.valueOf(it) }.getOrNull() }?.toSet() ?: PrayerAutomationPreferences().enabledPrayers,
            prayerNotifications = prefs.getBoolean("prayer_notifications", false),
            iqamaSettings = iqamaSettings,
            smartSilentMode = prefs.getBoolean("smart_silent_mode", false),
            fridayModeEnabled = prefs.getBoolean("friday_mode_enabled", false),
            fridayQuietMinutesBefore = prefs.getInt("friday_quiet_before", 20).coerceIn(0, 60),
            fridaySilentDurationMinutes = prefs.getInt("friday_silent_duration", 90).coerceIn(30, 180),
            silentDurationMinutes = prefs.getInt("silent_duration_minutes", 15).coerceIn(5, 120),
            reminderMinutesBefore = prefs.getInt("reminder_minutes_before", 10).coerceIn(0, 60),
            adhanEnabled = prefs.getBoolean("adhan_enabled", false),
            adhanPrayers = prefs.getStringSet("adhan_prayers", null)
                ?.mapNotNull { runCatching { PrayerName.valueOf(it) }.getOrNull() }?.toSet()
                ?: PrayerAutomationPreferences().adhanPrayers,
            adhanAudioUris = PrayerName.values().mapNotNull { prayer ->
                prefs.getString("adhan_audio_uri_${prayer.name}", null)?.takeIf { it.isNotBlank() }?.let { prayer to it }
            }.toMap(),
            adhanVolumePercent = prefs.getInt("adhan_volume_percent", 85).coerceIn(0, 100)
        )
    }
    fun save(value: PrayerAutomationPreferences) {
        val editor = prefs.edit()
            .putStringSet("enabled_prayers", value.enabledPrayers.map { it.name }.toSet())
            .putBoolean("prayer_notifications", value.prayerNotifications)
            .putBoolean("iqama_per_prayer_migrated", true)
            .putBoolean("smart_silent_mode", value.smartSilentMode)
            .putBoolean("friday_mode_enabled", value.fridayModeEnabled)
            .putInt("friday_quiet_before", value.fridayQuietMinutesBefore)
            .putInt("friday_silent_duration", value.fridaySilentDurationMinutes)
            .putInt("silent_duration_minutes", value.silentDurationMinutes)
            .putInt("reminder_minutes_before", value.reminderMinutesBefore)
            .putBoolean("adhan_enabled", value.adhanEnabled)
            .putStringSet("adhan_prayers", value.adhanPrayers.map { it.name }.toSet())
            .putInt("adhan_volume_percent", value.adhanVolumePercent)
        IQAMA_PRAYERS.forEach { prayer ->
            val setting = value.iqamaSettingFor(prayer)
            editor.putString("iqama_mode_${prayer.name}", setting.mode.name)
                .putInt("iqama_delay_${prayer.name}", setting.delayMinutes)
                .putString("iqama_fixed_time_${prayer.name}", setting.fixedTime)
        }
        PrayerName.values().forEach { prayer ->
            val key = "adhan_audio_uri_${prayer.name}"
            val uri = value.adhanAudioUris[prayer]
            if (uri == null) editor.remove(key) else editor.putString(key, uri)
        }
        check(editor.commit()) { "تعذر حفظ إعدادات تنبيهات الصلاة" }
    }
}

/** Schedules a rolling seven-day local window; a midnight alarm refreshes it. Exact alarms are used when Android grants access. */
internal object PrayerAlarmScheduler {
    private const val ACTION_ALERT = "ai.bfb.azkar.PRAYER_ALERT"
    private const val ACTION_REMINDER = "ai.bfb.azkar.PRAYER_REMINDER"
    private const val ACTION_IQAMA = "ai.bfb.azkar.PRAYER_IQAMA"
    private const val ACTION_POST_PRAYER_FOLLOWUP = "ai.bfb.azkar.PRAYER_POST_FOLLOWUP"
    private const val ACTION_QUIET_END = "ai.bfb.azkar.PRAYER_QUIET_END"
    private const val ACTION_FRIDAY_QUIET_START = "ai.bfb.azkar.PRAYER_FRIDAY_QUIET_START"
    private const val ACTION_WINDOW_REFRESH = "ai.bfb.azkar.PRAYER_WINDOW_REFRESH"
    private const val TRACKING_PREFS = "azkar_prayer_alarm_ids"
    private const val FOLLOW_UP_PENDING_PREFS = "azkar_prayer_followup_pending"
    private const val FOLLOW_UP_PENDING_KEY = "pending"

    internal fun deferPostPrayerFollowUp(
        context: Context,
        prayer: PrayerName,
        delayMinutes: Int,
        scheduledAtMillis: Long,
        accountabilityPrayerAtMillis: Long
    ) {
        val payload = JSONObject()
            .put("prayer", prayer.name)
            .put("delayMinutes", delayMinutes)
            .put("scheduledAtMillis", scheduledAtMillis)
            .put("accountabilityPrayerAtMillis", accountabilityPrayerAtMillis)
        val prefs = context.getSharedPreferences(FOLLOW_UP_PENDING_PREFS, Context.MODE_PRIVATE)
        val pending = prefs.getStringSet(FOLLOW_UP_PENDING_KEY, emptySet()).orEmpty().toMutableSet()
        pending += payload.toString()
        prefs.edit().putStringSet(FOLLOW_UP_PENDING_KEY, pending).apply()
    }

    internal fun deliverPendingPostPrayerFollowUpsIfPermitted(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) return
        if (!manager.areNotificationsEnabled()) return
        val prefs = context.getSharedPreferences(FOLLOW_UP_PENDING_PREFS, Context.MODE_PRIVATE)
        val pending = prefs.getStringSet(FOLLOW_UP_PENDING_KEY, emptySet()).orEmpty().toSet()
        if (pending.isEmpty()) return
        val remaining = mutableSetOf<String>()
        pending.forEach { raw ->
            val payload = runCatching { JSONObject(raw) }.getOrNull() ?: return@forEach
            val prayer = runCatching { PrayerName.valueOf(payload.optString("prayer")) }.getOrNull() ?: return@forEach
            val scheduledAt = payload.optLong("scheduledAtMillis", 0L)
            if (!shouldReplayDeferredPrayerFollowUp(scheduledAt, System.currentTimeMillis())) return@forEach
            val config = runCatching {
                SharedPreferencesPrayerAccountabilityRepository(context).loadFollowUpConfig()
            }.getOrDefault(ai.bfb.azkar.domain.prayer.PostPrayerFollowUpConfig())
            if (!config.isEnabledFor(FardPrayer.valueOf(prayer.name))) return@forEach
            val channelId = PrayerAlarmReceiver.ensurePrayerNotificationChannel(context, prayer)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                manager.getNotificationChannel(channelId)?.importance == NotificationManager.IMPORTANCE_NONE
            ) {
                remaining += raw
                return@forEach
            }
            val replay = Intent(context, PrayerAlarmReceiver::class.java)
                .setAction(ACTION_POST_PRAYER_FOLLOWUP)
                .putExtra("prayer_name", prayer.name)
                .putExtra("duration_minutes", payload.optInt("delayMinutes", 30))
                .putExtra("scheduled_at_millis", scheduledAt)
                .putExtra("accountability_prayer_at_millis", payload.optLong("accountabilityPrayerAtMillis", scheduledAt))
            try {
                PrayerAlarmReceiver().onReceive(context.applicationContext, replay)
            } catch (_: Exception) {
                remaining += raw
            }
        }
        prefs.edit().putStringSet(FOLLOW_UP_PENDING_KEY, remaining).apply()
    }

    fun scheduleUpcoming(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelPreviouslyScheduled(context, alarmManager)
        val ids = mutableSetOf<String>()
        val quietState = context.getSharedPreferences("azkar_prayer_quiet_restore", Context.MODE_PRIVATE)
        val activeQuietUntil = quietState.getLong("quiet_until", 0L)
        // Restoration is independent from prayer-time settings. Preserve it even if
        // the user clears or corrupts the schedule while a quiet interval is active.
        if (quietState.contains("previous_filter") && activeQuietUntil > System.currentTimeMillis()) {
            schedule(context, alarmManager, activeQuietUntil, ACTION_QUIET_END, PrayerName.ISHA, 0, ids)
        }
        val prayerSettings = runCatching { SharedPreferencesPrayerDashboardRepository(context).load() }.getOrNull()
        if (prayerSettings == null) {
            context.getSharedPreferences(TRACKING_PREFS, Context.MODE_PRIVATE).edit().putStringSet("ids", ids).apply()
            return
        }
        val automation = PrayerAutomationRepository(context).load()
        val followUpConfig = runCatching { SharedPreferencesPrayerAccountabilityRepository(context).loadFollowUpConfig() }.getOrDefault(ai.bfb.azkar.domain.prayer.PostPrayerFollowUpConfig())
        val zone = runCatching { ZoneId.of(prayerSettings.timeZoneId) }.getOrElse { ZoneId.systemDefault() }
        val now = ZonedDateTime.now(zone)
        val hasAdhanPrayer = automation.adhanEnabled && automation.adhanPrayers.any { automation.adhanAudioUris[it] != null }
        if (!(automation.enabledPrayers.isNotEmpty() || automation.hasIqamaReminder() || hasAdhanPrayer || followUpConfig.enabled || automation.fridayModeEnabled) ||
            !(automation.prayerNotifications || automation.hasIqamaReminder() || automation.smartSilentMode || hasAdhanPrayer || followUpConfig.enabled || automation.fridayModeEnabled)
        ) {
            context.getSharedPreferences(TRACKING_PREFS, Context.MODE_PRIVATE).edit().putStringSet("ids", ids).apply()
            return
        }
        // Keep the pending-alarm count comfortably below Android's per-app alarm limit.
        // Each fired prayer event replenishes the rolling seven-day window.
        for (offset in 0..6) {
            val date = LocalDate.now(zone).plusDays(offset.toLong())
            val day = runCatching { calculateDay(prayerSettings, date, zone) }.getOrNull() ?: continue
            if (date.dayOfWeek == DayOfWeek.FRIDAY && automation.fridayModeEnabled) {
                val dhuhrAt = ZonedDateTime.of(date, day.dhuhr, zone)
                val quietStart = dhuhrAt.minusMinutes(automation.fridayQuietMinutesBefore.toLong())
                val quietEnd = dhuhrAt.plusMinutes(automation.fridaySilentDurationMinutes.toLong())
                if (quietEnd.isAfter(now)) {
                    val startAt = if (quietStart.isAfter(now)) quietStart else now.plusSeconds(2)
                    if (quietEnd.isAfter(startAt)) {
                        val quietEndMillis = quietEnd.toInstant().toEpochMilli()
                        schedule(
                            context, alarmManager, startAt.toInstant().toEpochMilli(),
                            ACTION_FRIDAY_QUIET_START, PrayerName.DHUHR,
                            automation.fridaySilentDurationMinutes, ids, quietEndMillis
                        )
                        schedule(context, alarmManager, quietEndMillis, ACTION_QUIET_END, PrayerName.DHUHR, 0, ids)
                    }
                }
            }
            for (prayer in listOf(PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA)) {
                val prayerAutomationEnabled = prayer in automation.enabledPrayers
                val adhanScheduled = automation.adhanEnabled && prayer in automation.adhanPrayers && automation.adhanAudioUris[prayer] != null
                val prayerAt = ZonedDateTime.of(date, day.prayerTime(prayer), zone)
                val accountabilityPrayer = FardPrayer.valueOf(prayer.name)
                val followUpScheduled = followUpConfig.isEnabledFor(accountabilityPrayer)
                val iqamaSetting = automation.iqamaSettingFor(prayer)
                val iqamaAt = iqamaSetting.reminderAt(prayerAt)
                // Iqama is independent of the separate prayer-notification/smart-silent selection.
                if (iqamaAt != null && iqamaAt.isAfter(now)) {
                    schedule(context, alarmManager, iqamaAt.toInstant().toEpochMilli(), ACTION_IQAMA, prayer, 0, ids)
                }
                if (!prayerAutomationEnabled && !adhanScheduled && !followUpScheduled) continue
                // Schedule the follow-up even when the prayer time has passed, as long
                // as its configured delay has not elapsed yet.
                if (followUpScheduled) {
                    val delayMinutes = followUpConfig.delayFor(accountabilityPrayer)
                    val followUpAt = prayerAt.plusMinutes(delayMinutes.toLong())
                    if (followUpAt.isAfter(now)) {
                        schedule(context, alarmManager, followUpAt.toInstant().toEpochMilli(), ACTION_POST_PRAYER_FOLLOWUP, prayer, delayMinutes, ids, accountabilityPrayerAtMillis = prayerAt.toInstant().toEpochMilli())
                    }
                }
                if (!prayerAt.isAfter(now)) continue
                if (prayerAutomationEnabled && automation.prayerNotifications && automation.reminderMinutesBefore > 0) {
                    val reminderAt = prayerAt.minusMinutes(automation.reminderMinutesBefore.toLong())
                    if (reminderAt.isAfter(now)) schedule(context, alarmManager, reminderAt.toInstant().toEpochMilli(), ACTION_REMINDER, prayer, 0, ids)
                }
                if ((prayerAutomationEnabled && (automation.prayerNotifications || automation.smartSilentMode)) || adhanScheduled) {
                    // One exact event per prayer avoids competing same-minute alarms during Doze.
                    schedule(context, alarmManager, prayerAt.toInstant().toEpochMilli(), ACTION_ALERT, prayer, 0, ids)
                }
                if (prayerAutomationEnabled && automation.smartSilentMode) {
                    schedule(context, alarmManager, prayerAt.plusMinutes(automation.silentDurationMinutes.toLong()).toInstant().toEpochMilli(), ACTION_QUIET_END, prayer, 0, ids)
                }
            }
        }
        // A single midnight refresh safely replenishes the rolling window without
        // cancelling another prayer event that happens at the same minute.
        val refreshAt = LocalDate.now(zone).plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        schedule(context, alarmManager, refreshAt, ACTION_WINDOW_REFRESH, PrayerName.FAJR, 0, ids)
        context.getSharedPreferences(TRACKING_PREFS, Context.MODE_PRIVATE).edit().putStringSet("ids", ids).apply()
    }

    private fun calculateDay(settings: PrayerDashboardPreferences, date: LocalDate, zone: ZoneId) =
        if (settings.source == PrayerTimeSource.CALCULATED) {
            PrayerTimeCalculator.calculate(date, zone, PrayerCoordinates(requireNotNull(settings.latitude), requireNotNull(settings.longitude)),
                settings.calculationMethod, settings.asrMethod, settings.highLatitudeRule, settings.minuteAdjustments)
        } else {
            ai.bfb.azkar.domain.widget.PrayerTimesDay(date, java.time.LocalTime.parse(requireNotNull(settings.manualFajr)),
                java.time.LocalTime.parse(requireNotNull(settings.manualSunrise)), java.time.LocalTime.parse(requireNotNull(settings.manualDhuhr)),
                java.time.LocalTime.parse(requireNotNull(settings.manualAsr)), java.time.LocalTime.parse(requireNotNull(settings.manualMaghrib)),
                java.time.LocalTime.parse(requireNotNull(settings.manualIsha)), "جدول يدوي • " + settings.locationLabel)
        }

    private fun schedule(
        context: Context,
        manager: AlarmManager,
        atMillis: Long,
        action: String,
        prayer: PrayerName,
        duration: Int,
        ids: MutableSet<String>,
        quietUntilMillis: Long? = null,
        accountabilityPrayerAtMillis: Long? = null
    ) {
        val requestCode = (("${prayer.name}:$action:$atMillis").hashCode() and 0x7fffffff)
        val intent = Intent(context, PrayerAlarmReceiver::class.java).setAction(action)
            .putExtra("prayer_name", prayer.name)
            .putExtra("duration_minutes", duration)
            .putExtra("scheduled_at_millis", atMillis)
        if (quietUntilMillis != null) intent.putExtra("quiet_until_millis", quietUntilMillis)
        if (accountabilityPrayerAtMillis != null) intent.putExtra("accountability_prayer_at_millis", accountabilityPrayerAtMillis)
        val pending = PendingIntent.getBroadcast(context, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && manager.canScheduleExactAlarms()) {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending)
        } else {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending)
        }
        ids += requestCode.toString() + "|" + action
    }

    private fun cancelPreviouslyScheduled(context: Context, manager: AlarmManager) {
        val prefs = context.getSharedPreferences(TRACKING_PREFS, Context.MODE_PRIVATE)
        prefs.getStringSet("ids", emptySet()).orEmpty().forEach { raw ->
            val parts = raw.split("|", limit = 2)
            val id = parts.firstOrNull()?.toIntOrNull() ?: return@forEach
            val action = parts.getOrNull(1) ?: return@forEach
            val pending = PendingIntent.getBroadcast(context, id, Intent(context, PrayerAlarmReceiver::class.java).setAction(action),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
            if (pending != null) { manager.cancel(pending); pending.cancel() }
        }
        prefs.edit().remove("ids").apply()
    }

    internal fun reschedule(context: Context) = scheduleUpcoming(context)

    internal fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}

/**
 * Retries restoration when the app returns to the foreground after DND access
 * was revoked or the original restoration alarm could not complete.
 *
 * Stored state is retained while access is unavailable. If the user has
 * manually selected a different interruption filter, that newer choice wins.
 */
internal fun restorePrayerQuietModeIfExpired(context: Context) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val prefs = context.getSharedPreferences("azkar_prayer_quiet_restore", Context.MODE_PRIVATE)
    if (!prefs.contains("previous_filter") || !manager.isNotificationPolicyAccessGranted) return
    if (prefs.getLong("quiet_until", 0L) > System.currentTimeMillis()) return
    if (manager.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_NONE) {
        prefs.edit().remove("previous_filter").remove("quiet_until").apply()
        return
    }
    val previous = prefs.getInt("previous_filter", NotificationManager.INTERRUPTION_FILTER_ALL)
    runCatching { manager.setInterruptionFilter(previous) }
        .onSuccess { prefs.edit().remove("previous_filter").remove("quiet_until").apply() }
}

internal class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayer = runCatching { PrayerName.valueOf(intent.getStringExtra("prayer_name").orEmpty()) }.getOrNull() ?: return
        when (intent.action) {
            "ai.bfb.azkar.PRAYER_ALERT" -> {
                val automation = PrayerAutomationRepository(context).load()
                if (automation.prayerNotifications && prayer in automation.enabledPrayers) showPrayerNotification(context, prayer, false)
                if (automation.adhanEnabled && prayer in automation.adhanPrayers) {
                    val audioUri = automation.adhanAudioUris[prayer]
                    if (audioUri != null) {
                        runCatching {
                            AdhanPlaybackService.start(context, prayer, audioUri, automation.adhanVolumePercent)
                        }.onFailure { error ->
                            // Do not log the selected content URI; it may contain provider-specific identifiers.
                            Log.e("AzkarPrayerAlarm", "Unable to launch adhan playback for $prayer", error)
                        }
                    }
                }
                if (automation.smartSilentMode && prayer in automation.enabledPrayers) enterQuietMode(context, automation.silentDurationMinutes)
            }
            "ai.bfb.azkar.PRAYER_REMINDER" -> showPrayerNotification(context, prayer, true)
            "ai.bfb.azkar.PRAYER_IQAMA" -> showIqamaNotification(context, prayer)
            "ai.bfb.azkar.PRAYER_POST_FOLLOWUP" -> showPostPrayerFollowUpNotification(
                context,
                prayer,
                intent.getIntExtra("duration_minutes", 30),
                intent.getLongExtra("scheduled_at_millis", System.currentTimeMillis()),
                intent.getLongExtra("accountability_prayer_at_millis", intent.getLongExtra("scheduled_at_millis", System.currentTimeMillis()))
            )
            ACTION_RECORD_ACCOUNTABILITY -> recordAccountabilityOutcome(context, prayer, intent.getStringExtra("accountability_outcome"), intent.getStringExtra("accountability_date"))
            "ai.bfb.azkar.PRAYER_FRIDAY_QUIET_START" -> enterQuietMode(
                context,
                intent.getIntExtra("duration_minutes", 90),
                requireSmartSilentMode = false,
                scheduledAtMillis = intent.getLongExtra("scheduled_at_millis", System.currentTimeMillis()),
                quietUntilMillis = intent.getLongExtra("quiet_until_millis", 0L).takeIf { it > 0L }
            )
            "ai.bfb.azkar.PRAYER_QUIET_END" -> restoreAudioMode(context)
            "ai.bfb.azkar.PRAYER_WINDOW_REFRESH" -> PrayerAlarmScheduler.scheduleUpcoming(context.applicationContext)
        }
    }

    private fun showPrayerNotification(context: Context, prayer: PrayerName, reminder: Boolean) {
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val prayerChannelId = ensurePrayerNotificationChannel(context, prayer)
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val contentIntent = launch?.let { PendingIntent.getActivity(context, 9100, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE) }
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(context, prayerChannelId) else Notification.Builder(context)
        builder.setSmallIcon(R.drawable.ic_notification_prayer)
            .setContentTitle(if (reminder) "اقترب موعد صلاة ${prayer.arabicLabel}" else "حان وقت صلاة ${prayer.arabicLabel}")
            .setContentText(if (reminder) "استعد للصلاة • افتح أذكار لمتابعة المواقيت" else "حيّ على الصلاة • تقبّل الله طاعتكم")
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_ALARM).setContentIntent(contentIntent).setPriority(Notification.PRIORITY_HIGH)
        manager.notify(9101 + prayer.ordinal, builder.build())
    }

    private fun showPostPrayerFollowUpNotification(
        context: Context,
        prayer: PrayerName,
        delayMinutes: Int,
        scheduledAtMillis: Long,
        accountabilityPrayerAtMillis: Long
    ) {
        val config = runCatching { SharedPreferencesPrayerAccountabilityRepository(context).loadFollowUpConfig() }.getOrDefault(ai.bfb.azkar.domain.prayer.PostPrayerFollowUpConfig())
        val fard = FardPrayer.valueOf(prayer.name)
        if (!config.isEnabledFor(fard)) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = ensurePrayerNotificationChannel(context, prayer)
        val permissionGranted = Build.VERSION.SDK_INT < 33 ||
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val channelDisabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            manager.getNotificationChannel(channelId)?.importance == NotificationManager.IMPORTANCE_NONE
        if (!permissionGranted || !manager.areNotificationsEnabled() || channelDisabled) {
            PrayerAlarmScheduler.deferPostPrayerFollowUp(context, prayer, delayMinutes, scheduledAtMillis, accountabilityPrayerAtMillis)
            return
        }
        val prayerSettings = runCatching { SharedPreferencesPrayerDashboardRepository(context).load() }.getOrNull()
        val zone = runCatching { ZoneId.of(prayerSettings?.timeZoneId ?: ZoneId.systemDefault().id) }.getOrElse { ZoneId.systemDefault() }
        val accountabilityDate = accountabilityDateForPrayer(java.time.Instant.ofEpochMilli(accountabilityPrayerAtMillis), zone)
        val existingOutcome = runCatching {
            SharedPreferencesPrayerAccountabilityRepository(context).loadDay(accountabilityDate).record(fard).outcome
        }.getOrNull() ?: PrayerOutcome.NOT_RECORDED
        if (!shouldShowPrayerFollowUpForOutcome(existingOutcome)) return
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val contentIntent = launch?.let {
            it.putExtra("open_prayer_accountability", true)
            it.putExtra("open_prayer_name", prayer.name)
            PendingIntent.getActivity(context, 9300 + prayer.ordinal, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_prayer)
            .setContentTitle("متابعة صلاة ${prayer.arabicLabel}")
            .setContentText("مرّت $delayMinutes دقيقة على دخول الوقت. سجّل الحالة أو افتح المحاسبة؛ «لم أصل بعد» حالة محايدة.")
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .setContentIntent(contentIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .addAction(0, "في جماعة", accountabilityAction(context, prayer, accountabilityDate, PrayerOutcome.IN_JAMAAH))
            .addAction(0, "في الوقت", accountabilityAction(context, prayer, accountabilityDate, PrayerOutcome.ON_TIME))
            .addAction(0, "فاتتني", accountabilityAction(context, prayer, accountabilityDate, PrayerOutcome.MISSED))
        manager.notify(9301 + prayer.ordinal, builder.build())
    }

    private fun accountabilityAction(
        context: Context,
        prayer: PrayerName,
        accountabilityDate: java.time.LocalDate,
        outcome: PrayerOutcome
    ): PendingIntent {
        val intent = Intent(context, PrayerAlarmReceiver::class.java)
            .setAction(ACTION_RECORD_ACCOUNTABILITY)
            .putExtra("prayer_name", prayer.name)
            .putExtra("accountability_outcome", outcome.name)
            .putExtra("accountability_date", accountabilityDate.toString())
        val requestCode = (("accountability:${prayer.name}:${accountabilityDate}:${outcome.name}").hashCode() and 0x7fffffff)
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun recordAccountabilityOutcome(context: Context, prayer: PrayerName, rawOutcome: String?, rawDate: String?) {
        val outcome = runCatching { PrayerOutcome.valueOf(rawOutcome.orEmpty()) }.getOrNull() ?: return
        val prayerSettings = runCatching { SharedPreferencesPrayerDashboardRepository(context).load() }.getOrNull()
        val zone = runCatching { ZoneId.of(prayerSettings?.timeZoneId ?: ZoneId.systemDefault().id) }
            .getOrElse { ZoneId.systemDefault() }
        runCatching {
            val date = rawDate?.let { runCatching { java.time.LocalDate.parse(it) }.getOrNull() } ?: ZonedDateTime.now(zone).toLocalDate()
            val fard = FardPrayer.valueOf(prayer.name)
            val repository = SharedPreferencesPrayerAccountabilityRepository(context)
            val day = repository.loadDay(date)
            val current = day.record(fard)
            val updated = PrayerAccountabilityEngine.setOutcome(
                current,
                outcome,
                if (outcome == PrayerOutcome.MISSED) current.missedReason ?: MissedPrayerReason.DELAY else null
            )
            repository.saveDay(day.replace(updated))
            WidgetRefreshWorker.requestRefresh(context)
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(9301 + prayer.ordinal)
        }
    }

    private fun showIqamaNotification(context: Context, prayer: PrayerName) {
        val setting = PrayerAutomationRepository(context).load().iqamaSettingFor(prayer)
        if (setting.mode == IqamaReminderMode.DISABLED) return
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val prayerChannelId = ensurePrayerNotificationChannel(context, prayer)
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val contentIntent = launch?.let { PendingIntent.getActivity(context, 9200, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE) }
        val description = when (setting.mode) {
            IqamaReminderMode.DISABLED -> return
            IqamaReminderMode.AFTER_ADHAN -> "مرّت ${setting.delayMinutes} دقيقة بعد أذان الصلاة حسب إعدادك الشخصي"
            IqamaReminderMode.FIXED_TIME -> "حان موعد التذكير الشخصي المحدد ${setting.fixedTime}"
        }
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(context, prayerChannelId) else Notification.Builder(context)
        builder.setSmallIcon(R.drawable.ic_notification_prayer)
            .setContentTitle("تذكير بالإقامة • صلاة ${prayer.arabicLabel}")
            .setContentText(description)
            .setAutoCancel(true).setCategory(Notification.CATEGORY_REMINDER)
            .setContentIntent(contentIntent).setPriority(Notification.PRIORITY_HIGH)
        manager.notify(9201 + prayer.ordinal, builder.build())
    }

    private fun enterQuietMode(
        context: Context,
        durationMinutes: Int,
        requireSmartSilentMode: Boolean = true,
        scheduledAtMillis: Long = System.currentTimeMillis(),
        quietUntilMillis: Long? = null
    ) {
        val automation = PrayerAutomationRepository(context).load()
        if (requireSmartSilentMode && !automation.smartSilentMode) return
        if (!requireSmartSilentMode && !automation.fridayModeEnabled) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (!manager.isNotificationPolicyAccessGranted) return
        val prefs = context.getSharedPreferences("azkar_prayer_quiet_restore", Context.MODE_PRIVATE)
        // Reject stale/delayed start alarms before taking a snapshot of the user's
        // current DND state; otherwise an expired event can leave a stale snapshot.
        val until = if (quietUntilMillis != null) {
            quietUntilMillis
        } else {
            scheduledAtMillis + durationMinutes.coerceIn(5, 120) * 60_000L
        }
        if (until <= System.currentTimeMillis()) return
        if (!prefs.contains("previous_filter")) {
            val currentFilter = manager.currentInterruptionFilter
            val restorableFilter = if (currentFilter == NotificationManager.INTERRUPTION_FILTER_UNKNOWN) {
                NotificationManager.INTERRUPTION_FILTER_ALL
            } else currentFilter
            prefs.edit().putInt("previous_filter", restorableFilter).apply()
        }
        prefs.edit().putLong("quiet_until", maxOf(prefs.getLong("quiet_until", 0L), until)).apply()
        runCatching { manager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_NONE) }
    }

    private fun restoreAudioMode(context: Context) = restorePrayerQuietModeIfExpired(context)

    companion object {
        private const val ACTION_RECORD_ACCOUNTABILITY = "ai.bfb.azkar.RECORD_PRAYER_ACCOUNTABILITY"

        private fun channelId(prayer: PrayerName) = "azkar_prayer_${prayer.name.lowercase()}"

        internal fun ensurePrayerNotificationChannel(context: Context, prayer: PrayerName): String {
            val id = channelId(prayer)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.createNotificationChannel(
                    NotificationChannel(id, "تنبيهات صلاة ${prayer.arabicLabel}", NotificationManager.IMPORTANCE_HIGH).apply {
                        description = "تنبيهات الأذان والتذكير والإقامة لصلاة ${prayer.arabicLabel}"
                    }
                )
            }
            return id
        }

        internal fun openPrayerChannelSettings(context: Context, prayer: PrayerName) {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val id = ensurePrayerNotificationChannel(context, prayer)
                Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    .putExtra(Settings.EXTRA_CHANNEL_ID, id)
            } else {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}

internal class PrayerBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action in setOf(Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED,
                AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED, Intent.ACTION_MY_PACKAGE_REPLACED)) {
            // If the quiet interval expired while the device was off, restore as soon
            // as policy access is available; if it is still active, its end alarm is
            // re-created below even when prayer-time settings are missing.
            restorePrayerQuietModeIfExpired(context)
            PrayerAlarmScheduler.reschedule(context)
            DailyPlanAlarmScheduler.scheduleUpcoming(context)
        }
    }
}
