package ai.bfb.azkar

import android.content.Context
import ai.bfb.azkar.data.settings.OperationalDaySettingsRepository
import ai.bfb.azkar.data.widget.SharedPreferencesPrayerDashboardRepository
import ai.bfb.azkar.domain.dailyplan.OperationalDayMode
import ai.bfb.azkar.domain.dailyplan.OperationalDayResolver
import ai.bfb.azkar.domain.widget.PrayerTimesDay
import ai.bfb.azkar.domain.widget.prayerTimesFor
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Shared app-wide operational-day date resolution. Fajr and Maghrib boundaries are
 * derived from the saved prayer schedule and its configured timezone.
 */
internal fun currentDailyPlanOperationalDate(
    context: Context,
    instant: Instant = Instant.now()
): LocalDate {
    val mode = OperationalDaySettingsRepository(context.applicationContext).loadMode()
    return resolveOperationalDateForMode(context, mode, instant)
}

internal fun resolveOperationalDateForMode(
    context: Context,
    mode: OperationalDayMode,
    instant: Instant = Instant.now()
): LocalDate {
    val prayerConfig = SharedPreferencesPrayerDashboardRepository(context.applicationContext).load()
    val zone = prayerConfig?.let { ZoneId.of(it.timeZoneId) } ?: ZoneId.systemDefault()
    if (mode == OperationalDayMode.MIDNIGHT_TO_MIDNIGHT) return instant.atZone(zone).toLocalDate()
    val config = requireNotNull(prayerConfig) { "اضبط مواقيت الصلاة أولاً لاستخدام حد الفجر أو المغرب." }
    return resolveDailyPlanOperationalDate(instant, mode, zone) { date -> prayerTimesFor(config, date) }
}
internal fun resolveOperationalDateForMode(
}

internal fun resolveDailyPlanOperationalDate(
    instant: Instant,
    mode: OperationalDayMode,
    zone: ZoneId,
    prayerTimesForDate: (LocalDate) -> PrayerTimesDay
): LocalDate = OperationalDayResolver.operationalDateAt(
    instant = instant,
    mode = mode,
    zone = zone,
    fajrAt = { date -> ZonedDateTime.of(date, prayerTimesForDate(date).fajr, zone).toInstant() },
    maghribAt = { date -> ZonedDateTime.of(date, prayerTimesForDate(date).maghrib, zone).toInstant() }
)
