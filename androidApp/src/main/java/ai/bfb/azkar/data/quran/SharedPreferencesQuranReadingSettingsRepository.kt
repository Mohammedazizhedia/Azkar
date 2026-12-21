package ai.bfb.azkar.data.quran

import android.content.Context
import ai.bfb.azkar.domain.quran.MushafPaperTheme
import ai.bfb.azkar.domain.quran.QuranReadingPreferences
import ai.bfb.azkar.domain.quran.QuranScheduledSurahRule
import ai.bfb.azkar.domain.quran.QuranWirdScheduleConfig
import ai.bfb.azkar.domain.quran.QuranWirdUnit
import ai.bfb.azkar.domain.quran.QuranRuleRecurrence
import org.json.JSONArray
import org.json.JSONObject
import java.time.DayOfWeek

/** Persists only Mushaf presentation and Quran-wird preferences; never touches reading progress or bookmarks. */
class SharedPreferencesQuranReadingSettingsRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("azkar_quran_reading_settings_v1", Context.MODE_PRIVATE)

    fun loadReading(): QuranReadingPreferences {
        val raw = prefs.getString(KEY_READING, null) ?: return QuranReadingPreferences()
        val json = JSONObject(raw)
        return QuranReadingPreferences(
            paperTheme = runCatching { MushafPaperTheme.valueOf(json.optString("paperTheme")) }.getOrDefault(MushafPaperTheme.PURE_WHITE).let { saved -> if (saved == MushafPaperTheme.FOLLOW_AZKAR || saved == MushafPaperTheme.NIGHT_DARK) MushafPaperTheme.PURE_WHITE else saved },
            landscapeEnabled = json.optBoolean("landscapeEnabled", false),
            tajweedEnabled = json.optBoolean("tajweedEnabled", true),
            highlightDifficultWords = json.optBoolean("highlightDifficultWords", true),
            difficultWordColorIndex = json.optInt("difficultWordColorIndex", 0).coerceIn(0, 5),
            selectedTafsirId = json.optString("selectedTafsirId", "ar.muyassar")
                .takeIf { it in setOf("ar.muyassar", "ar.saddi", "ar.ibn-kathir", "ar.tabari", "ar.baghawi") } ?: "ar.muyassar",
            showSurahVirtueBanner = json.optBoolean("showSurahVirtueBanner", true),
            autoCompleteWirdOnReachEnd = json.optBoolean("autoCompleteWirdOnReachEnd", true)
        )
    }

    fun saveReading(value: QuranReadingPreferences) {
        val json = JSONObject()
            .put("paperTheme", value.paperTheme.name)
            .put("landscapeEnabled", value.landscapeEnabled)
            .put("tajweedEnabled", value.tajweedEnabled)
            .put("highlightDifficultWords", value.highlightDifficultWords)
            .put("difficultWordColorIndex", value.difficultWordColorIndex)
            .put("selectedTafsirId", value.selectedTafsirId)
            .put("showSurahVirtueBanner", value.showSurahVirtueBanner)
            .put("autoCompleteWirdOnReachEnd", value.autoCompleteWirdOnReachEnd)
        check(prefs.edit().putString(KEY_READING, json.toString()).commit()) { "تعذر حفظ إعدادات المصحف." }
    }

    fun loadWird(): QuranWirdScheduleConfig {
        val raw = prefs.getString(KEY_WIRD, null) ?: return QuranWirdScheduleConfig()
        val json = JSONObject(raw)
        val rules = json.optJSONArray("fixedAndDayRules")?.let(::decodeRules)
            ?: QuranWirdScheduleConfig.defaultRecommendedRules()
        val unit = runCatching { QuranWirdUnit.valueOf(json.optString("variableUnit")) }.getOrDefault(QuranWirdUnit.PAGES)
        return QuranWirdScheduleConfig(
            enabled = json.optBoolean("enabled", true),
            variableUnit = unit,
            variableAmountPerDay = json.optInt("variableAmountPerDay", 10).coerceIn(1, unit.maxTotal),
            currentCursor = json.optInt("currentCursor", 1).coerceIn(1, unit.maxTotal),
            variablePreferredTimeHHmm = json.optString("variablePreferredTimeHHmm", "20:00")
                .takeIf { it.matches(Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d$")) } ?: "20:00",
            fixedAndDayRules = rules
        )
    }

    fun saveWird(value: QuranWirdScheduleConfig) {
        val rules = JSONArray()
        value.fixedAndDayRules.forEach { rule ->
            rules.put(JSONObject()
                .put("id", rule.id)
                .put("surahNumber", rule.surahNumber)
                .put("surahNameAr", rule.surahNameAr)
                .put("daysOfWeek", JSONArray(rule.daysOfWeek.map { it.name }))
                .put("preferredTimeHHmm", rule.preferredTimeHHmm)
                .put("enabled", rule.enabled)
                .put("recurrence", rule.recurrence.name)
                .put("dayOfMonth", rule.dayOfMonth)
                .put("monthOfYear", rule.monthOfYear))
        }
        val json = JSONObject()
            .put("enabled", value.enabled)
            .put("variableUnit", value.variableUnit.name)
            .put("variableAmountPerDay", value.variableAmountPerDay)
            .put("currentCursor", value.currentCursor)
            .put("variablePreferredTimeHHmm", value.variablePreferredTimeHHmm)
            .put("fixedAndDayRules", rules)
        check(prefs.edit().putString(KEY_WIRD, json.toString()).commit()) { "تعذر حفظ إعدادات الورد القرآني." }
    }

    private fun decodeRules(array: JSONArray): List<QuranScheduledSurahRule> = buildList {
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            runCatching {
                val days = item.optJSONArray("daysOfWeek")?.let { values ->
                    buildSet {
                        for (i in 0 until values.length()) add(DayOfWeek.valueOf(values.getString(i)))
                    }
                }.orEmpty()
                QuranScheduledSurahRule(
                    id = item.getString("id"),
                    surahNumber = item.getInt("surahNumber"),
                    surahNameAr = item.getString("surahNameAr"),
                    daysOfWeek = days,
                    preferredTimeHHmm = item.optString("preferredTimeHHmm", "21:00"),
                    enabled = item.optBoolean("enabled", true),
                    recurrence = runCatching { QuranRuleRecurrence.valueOf(item.optString("recurrence")) }
                        .getOrDefault(if (days.isEmpty()) QuranRuleRecurrence.DAILY else QuranRuleRecurrence.WEEKLY),
                    dayOfMonth = item.optInt("dayOfMonth", 1).coerceIn(1, 28),
                    monthOfYear = item.optInt("monthOfYear", 1).coerceIn(1, 12)
                )
            }.getOrNull()?.let(::add)
        }
    }

    private companion object {
        const val KEY_READING = "reading_preferences"
        const val KEY_WIRD = "wird_schedule"
    }
}
