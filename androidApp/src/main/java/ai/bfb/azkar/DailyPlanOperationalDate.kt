package ai.bfb.azkar

import android.content.Context
import ai.bfb.azkar.data.dailyplan.DailyPlanOperationalDayPreferencesStore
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
 * Shared operational-day date resolution used by the current V2 plan route.
 * Kept outside the legacy dashboard source so that source can be retired safely.
 */
internal fun currentDailyPlanOperationalDate(
    context: Context,
    instant: Instant = Instant.now()
): LocalDate {
    val preferences = DailyPlanOperationalDayPreferencesStore(context.applicationContext).load()
    val prayerConfig = SharedPreferencesPrayerDashboardRepository(context.applicationContext).load()
    val zone = prayerConfig?.let { ZoneId.of(it.timeZoneId) } ?: ZoneId.systemDefault()
    if (preferences.mode == OperationalDayMode.MIDNIGHT_TO_MIDNIGHT) {
        return instant.atZone(zone).toLocalDate()
    }
    val config = requireNotNull(prayerConfig) {
        "اضبط مواقيت الصلاة أولاً لاستخدام حد الفجر أو المغرب."
    }
    return resolveDailyPlanOperationalDate(instant, preferences.mode, zone) { date ->
        prayerTimesFor(config, date)
    }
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
