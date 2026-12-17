package ai.bfb.azkar.data.dailyplan

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay
import java.time.LocalDate

/**
 * Live V2 typed prayer-accountability ledger.
 *
 * It is deliberately separate from the V1 accountability store and the migration-only
 * staging preferences. Every write is serialized with day closure and cannot mutate
 * an already archived date.
 */
class DailyPlanPrayerProgressStore(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE),
    private val closureStore: DailyPlanClosureStore = DailyPlanClosureStore(context.applicationContext),
    private val codec: DailyPlanPrayerMigrationStageStore =
        DailyPlanPrayerMigrationStageStore(context.applicationContext)
) {
    fun load(date: LocalDate): PrayerAccountabilityDay = DailyPlanMutationLock.withLock {
        val raw = preferences.getString(key(date), null) ?: return@withLock PrayerAccountabilityDay.empty(date)
        try {
            codec.decodeLivePayload(date, raw)
        } catch (failure: Exception) {
            throw IllegalStateException(
                "تعذر قراءة محاسبة الصلاة V2 ليوم $date؛ احتفظنا بالبيانات الأصلية ولم نستبدلها.",
                failure
            )
        }
    }

    fun save(day: PrayerAccountabilityDay): PrayerAccountabilityDay =
        DailyPlanMutationLock.withLock {
            closureStore.withOpenDate(day.date) {
                val encoded = codec.encodeLivePayload(day)
                check(preferences.edit().putString(key(day.date), encoded).commit()) {
                    "تعذر حفظ محاسبة الصلاة V2 ليوم ${day.date}"
                }
                val readBack = codec.decodeLivePayload(day.date, preferences.getString(key(day.date), null)
                    ?: error("Prayer accountability payload disappeared after save."))
                check(readBack == day) { "Prayer accountability read-back mismatch." }
                readBack
            }
        }

    fun update(date: LocalDate, transform: (PrayerAccountabilityDay) -> PrayerAccountabilityDay): PrayerAccountabilityDay =
        DailyPlanMutationLock.withLock {
            closureStore.withOpenDate(date) {
                val next = transform(load(date))
                require(next.date == date) { "Prayer accountability update cannot change its date." }
                val encoded = codec.encodeLivePayload(next)
                check(preferences.edit().putString(key(date), encoded).commit()) {
                    "تعذر حفظ محاسبة الصلاة V2 ليوم $date"
                }
                val readBack = codec.decodeLivePayload(date, preferences.getString(key(date), null)
                    ?: error("Prayer accountability payload disappeared after update."))
                check(readBack == next) { "Prayer accountability read-back mismatch." }
                readBack
            }
        }

    fun archiveJson(date: LocalDate): String = DailyPlanMutationLock.withLock {
        codec.encodeLivePayload(load(date))
    }

    fun rawDate(date: LocalDate): String? =
        DailyPlanMutationLock.withLock { preferences.getString(key(date), null) }

    private fun key(date: LocalDate) = "day_$date"

    private companion object {
        const val PREFERENCES_NAME = "azkar_daily_plan_v2_prayer_progress_v1"
    }
}
