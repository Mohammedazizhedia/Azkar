package ai.bfb.azkar

import android.content.Context
import ai.bfb.azkar.domain.dailyplan.PlanDayKind
import org.json.JSONObject
import java.time.LocalDate

/**
 * User-managed Eid dates used only when creating a future daily-plan archive.
 * Existing closure snapshots remain immutable and are never rewritten by edits here.
 */
internal class DailyPlanSpecialDateStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )

    fun load(): Map<LocalDate, PlanDayKind> = synchronized(LOCK) {
        val raw = preferences.getString(KEY_EID_DATES, "{}") ?: "{}"
        val json = try {
            JSONObject(raw)
        } catch (failure: Exception) {
            throw IllegalStateException("بيانات تواريخ الأعياد تالفة؛ لم نستخدم تصنيفاً افتراضياً.", failure)
        }
        buildMap {
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val date = runCatching { LocalDate.parse(key) }.getOrElse { failure ->
                    throw IllegalStateException("تاريخ عيد غير صالح في الإعدادات: $key", failure)
                }
                val kind = runCatching { PlanDayKind.valueOf(json.getString(key)) }.getOrElse { failure ->
                    throw IllegalStateException("نوع مناسبة غير صالح للتاريخ $date", failure)
                }
                require(kind == PlanDayKind.EID_FITR || kind == PlanDayKind.EID_ADHA) {
                    "يسمح بتسجيل عيد الفطر أو عيد الأضحى فقط."
                }
                put(date, kind)
            }
        }
    }

    fun set(date: LocalDate, kind: PlanDayKind) = synchronized(LOCK) {
        require(kind == PlanDayKind.EID_FITR || kind == PlanDayKind.EID_ADHA) {
            "يسمح بتسجيل عيد الفطر أو عيد الأضحى فقط."
        }
        val updated = load().toMutableMap().apply { put(date, kind) }
        persist(updated)
    }

    fun remove(date: LocalDate) = synchronized(LOCK) {
        val updated = load().toMutableMap()
        if (updated.remove(date) != null) persist(updated)
    }

    private fun persist(dates: Map<LocalDate, PlanDayKind>) {
        val json = JSONObject()
        dates.toSortedMap().forEach { (date, kind) -> json.put(date.toString(), kind.name) }
        check(preferences.edit().putString(KEY_EID_DATES, json.toString()).commit()) {
            "تعذر حفظ تواريخ الأعياد."
        }
    }

    private companion object {
        val LOCK = Any()
        const val PREFERENCES_NAME = "azkar_daily_plan_special_dates_v1"
        const val KEY_EID_DATES = "eid_dates_v1"
    }
}
