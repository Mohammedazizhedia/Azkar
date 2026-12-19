package ai.bfb.azkar.domain.prayer

import ai.bfb.azkar.domain.widget.PrayerName
import java.time.Instant
import java.time.LocalTime
import java.time.ZonedDateTime

fun shouldReplayDeferredPrayerFollowUp(
    triggerAtMillis: Long,
    nowMillis: Long,
    maxAgeMillis: Long = 6L * 60L * 60L * 1000L
): Boolean = triggerAtMillis > 0L && triggerAtMillis <= nowMillis &&
    nowMillis - triggerAtMillis <= maxAgeMillis

fun shouldShowPrayerFollowUpForOutcome(outcome: PrayerOutcome): Boolean =
    outcome == PrayerOutcome.NOT_RECORDED || outcome == PrayerOutcome.NOT_YET

/**
 * Default accountability reminder offsets measured from the prayer time.
 * The Android scheduler must additionally cap each event at the next prayer boundary.
 */
data class PrayerAccountabilityReminderPolicy(
    val enabled: Boolean = true,
    val offsetsMinutes: List<Int> = listOf(30, 60, 120)
) {
    init {
        require(offsetsMinutes.distinct().size == offsetsMinutes.size)
        require(offsetsMinutes == offsetsMinutes.sorted())
        require(offsetsMinutes.all { it in 1..360 })
    }
}

/** Returns only future reminder instants before the next prayer, and none after an outcome is recorded. */
fun prayerAccountabilityReminderInstants(
    prayerAt: Instant,
    nextPrayerAt: Instant,
    now: Instant,
    outcome: PrayerOutcome,
    policy: PrayerAccountabilityReminderPolicy = PrayerAccountabilityReminderPolicy()
): List<Instant> {
    require(nextPrayerAt.isAfter(prayerAt)) { "The next prayer must follow the current prayer." }
    if (!policy.enabled || !shouldShowPrayerFollowUpForOutcome(outcome)) return emptyList()
    return policy.offsetsMinutes
        .map { prayerAt.plusSeconds(it * 60L) }
        .filter { it.isAfter(now) && it.isBefore(nextPrayerAt) }
}

enum class IqamaReminderMode { DISABLED, AFTER_ADHAN, FIXED_TIME }

data class IqamaReminderSetting(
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

val iqamaEligiblePrayers = listOf(
    PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA
)

data class PrayerAutomationPreferences(
    val enabledPrayers: Set<PrayerName> = setOf(PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA),
    val prayerNotifications: Boolean = false,
    val iqamaSettings: Map<PrayerName, IqamaReminderSetting> = emptyMap(),
    val smartSilentMode: Boolean = false,
    val fridayModeEnabled: Boolean = false,
    val fridayQuietMinutesBefore: Int = 20,
    val fridaySilentDurationMinutes: Int = 90,
    val silentDurationMinutes: Int = 15,
    val reminderMinutesBefore: Int = 15,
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
        require(iqamaSettings.keys.all { it in iqamaEligiblePrayers })
        require(adhanVolumePercent in 0..100)
        require(adhanAudioUris.values.all { it.isNotBlank() })
    }

    fun iqamaSettingFor(prayer: PrayerName): IqamaReminderSetting =
        iqamaSettings[prayer] ?: IqamaReminderSetting()

    fun hasIqamaReminder(): Boolean =
        iqamaSettings.values.any { it.mode != IqamaReminderMode.DISABLED }
}

