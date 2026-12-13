package ai.bfb.azkar.data.dailyplan

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.dailyplan.*
import org.json.JSONArray
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate

/** Versioned persistence for rule definitions. Daily progress remains in DailyPlanStore. */
data class DailyPlanRuleBundle(
    val routines: List<RoutineTemplateRule> = emptyList(),
    val scheduledRules: List<ScheduledPlanRule> = emptyList(),
    val dateOverrides: List<PlanDateOverride> = emptyList()
) {
    init {
        val ids = routines.map { it.id } + scheduledRules.map { it.id }
        require(ids.distinct().size == ids.size) { "معرّفات قواعد الخطة يجب أن تكون فريدة." }
        require(dateOverrides.map { it.date }.distinct().size == dateOverrides.size) {
            "لا يمكن حفظ أكثر من استثناء واحد للتاريخ نفسه."
        }
    }
}

/**
 * Additive store: it never edits legacy date-keyed plans or immutable closure snapshots.
 * A malformed/unknown schema is surfaced and never replaced by an empty bundle.
 */
class DailyPlanRuleStore(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) {
    @Synchronized
    fun load(): DailyPlanRuleBundle {
        val raw = preferences.getString(KEY_BUNDLE, null) ?: return DailyPlanRuleBundle()
        return try {
            decode(JSONObject(raw))
        } catch (failure: Exception) {
            throw IllegalStateException(
                "تعذر قراءة قواعد الخطة اليومية؛ احتفظنا بالبيانات الأصلية ولم نستبدلها.",
                failure
            )
        }
    }

    @Synchronized
    fun save(bundle: DailyPlanRuleBundle) {
        // Refuse to overwrite a corrupt or newer payload without an explicit recovery flow.
        val existing = preferences.getString(KEY_BUNDLE, null)
        if (existing != null) load()
        val encoded = encode(bundle).toString()
        check(preferences.edit().putString(KEY_BUNDLE, encoded).commit()) {
            "تعذر حفظ قواعد الخطة اليومية."
        }
    }

    @Synchronized
    fun rawBundle(): String? = preferences.getString(KEY_BUNDLE, null)

    private fun encode(bundle: DailyPlanRuleBundle) = JSONObject().apply {
        put("schemaVersion", SCHEMA_VERSION)
        put("routines", JSONArray().apply { bundle.routines.forEach { put(encodeRoutine(it)) } })
        put("scheduledRules", JSONArray().apply { bundle.scheduledRules.forEach { put(encodeScheduled(it)) } })
        put("dateOverrides", JSONArray().apply { bundle.dateOverrides.forEach { put(encodeOverride(it)) } })
    }

    private fun decode(root: JSONObject): DailyPlanRuleBundle {
        require(root.getInt("schemaVersion") == SCHEMA_VERSION) { "Unsupported daily-plan rule schema" }
        val routines = root.getJSONArray("routines").let { array ->
            (0 until array.length()).map { decodeRoutine(array.getJSONObject(it)) }
        }
        val scheduled = root.getJSONArray("scheduledRules").let { array ->
            (0 until array.length()).map { decodeScheduled(array.getJSONObject(it)) }
        }
        val overrides = root.getJSONArray("dateOverrides").let { array ->
            (0 until array.length()).map { decodeOverride(array.getJSONObject(it)) }
        }
        return DailyPlanRuleBundle(routines, scheduled, overrides)
    }

    private fun encodeRoutine(rule: RoutineTemplateRule) = JSONObject().apply {
        put("id", rule.id)
        put("revision", rule.revision)
        put("placement", rule.placement.name)
        put("activeFrom", rule.activeFrom?.toString())
        put("activeUntil", rule.activeUntil?.toString())
        put("enabled", rule.enabled)
        put("items", encodeItems(rule.items))
    }

    private fun decodeRoutine(json: JSONObject) = RoutineTemplateRule(
        id = json.getString("id"),
        revision = json.getInt("revision"),
        placement = PlanPlacement.valueOf(json.getString("placement")),
        items = decodeItems(json.getJSONArray("items")),
        activeFrom = json.optString("activeFrom").takeIf { it.isNotBlank() && it != "null" }?.let(LocalDate::parse),
        activeUntil = json.optString("activeUntil").takeIf { it.isNotBlank() && it != "null" }?.let(LocalDate::parse),
        enabled = json.getBoolean("enabled")
    )

    private fun encodeScheduled(rule: ScheduledPlanRule) = JSONObject().apply {
        put("id", rule.id)
        put("placement", rule.placement.name)
        put("activeFrom", rule.activeFrom?.toString())
        put("activeUntil", rule.activeUntil?.toString())
        put("enabled", rule.enabled)
        put("items", encodeItems(rule.items))
        put("recurrence", encodeRecurrence(rule.recurrence))
    }

    private fun decodeScheduled(json: JSONObject) = ScheduledPlanRule(
        id = json.getString("id"),
        placement = PlanPlacement.valueOf(json.getString("placement")),
        items = decodeItems(json.getJSONArray("items")),
        recurrence = decodeRecurrence(json.getJSONObject("recurrence")),
        activeFrom = json.optString("activeFrom").takeIf { it.isNotBlank() && it != "null" }?.let(LocalDate::parse),
        activeUntil = json.optString("activeUntil").takeIf { it.isNotBlank() && it != "null" }?.let(LocalDate::parse),
        enabled = json.getBoolean("enabled")
    )

    private fun encodeRecurrence(value: PlanRecurrence) = JSONObject().apply {
        when (value) {
            is PlanRecurrence.Once -> {
                put("type", "ONCE")
                put("date", value.date.toString())
            }
            is PlanRecurrence.Weekly -> {
                put("type", "WEEKLY")
                put("anchorDate", value.anchorDate.toString())
                put("daysOfWeek", JSONArray().apply { value.daysOfWeek.sortedBy { it.value }.forEach { put(it.value) } })
                put("intervalWeeks", value.intervalWeeks)
            }
            is PlanRecurrence.Monthly -> {
                put("type", "MONTHLY")
                put("anchorDate", value.anchorDate.toString())
                put("dayOfMonth", value.dayOfMonth)
                put("intervalMonths", value.intervalMonths)
            }
        }
    }

    private fun decodeRecurrence(json: JSONObject): PlanRecurrence =
        when (json.getString("type")) {
            "ONCE" -> PlanRecurrence.Once(LocalDate.parse(json.getString("date")))
            "WEEKLY" -> {
                val days = json.getJSONArray("daysOfWeek")
                PlanRecurrence.Weekly(
                    anchorDate = LocalDate.parse(json.getString("anchorDate")),
                    daysOfWeek = (0 until days.length()).map { DayOfWeek.of(days.getInt(it)) }.toSet(),
                    intervalWeeks = json.getInt("intervalWeeks")
                )
            }
            "MONTHLY" -> PlanRecurrence.Monthly(
                anchorDate = LocalDate.parse(json.getString("anchorDate")),
                dayOfMonth = json.getInt("dayOfMonth"),
                intervalMonths = json.getInt("intervalMonths")
            )
            else -> error("Unknown daily-plan recurrence type")
        }

    private fun encodeOverride(value: PlanDateOverride) = JSONObject().apply {
        put("date", value.date.toString())
        put("disabledRuleIds", JSONArray().apply { value.disabledRuleIds.sorted().forEach { put(it) } })
        put("removedItemIds", JSONArray().apply { value.removedItemIds.sorted().forEach { put(it) } })
        put("additions", encodeItems(value.additions))
    }

    private fun decodeOverride(json: JSONObject) = PlanDateOverride(
        date = LocalDate.parse(json.getString("date")),
        disabledRuleIds = json.getJSONArray("disabledRuleIds").toStringSet(),
        removedItemIds = json.getJSONArray("removedItemIds").toStringSet(),
        additions = decodeItems(json.getJSONArray("additions"))
    )

    private fun encodeItems(items: List<PlanItem>) = JSONArray().apply {
        items.forEach { item ->
            put(JSONObject().apply {
                put("id", item.id)
                put("axis", item.axis.name)
                put("title", item.title)
                put("canonicalContentId", item.canonicalContentId)
                put("target", item.target)
                put("scheduledAt", item.scheduledAt)
                put("sourceTemplateId", item.sourceTemplateId)
                item.legacyPayload?.let { legacy ->
                    put("legacyPayload", JSONObject().apply {
                        put("legacyKind", legacy.legacyKind)
                        put("detail", legacy.detail)
                        put("dhikrId", legacy.dhikrId)
                        put("dhikrIds", JSONArray().also { ids -> legacy.dhikrIds.forEach(ids::put) })
                        put("completedDhikrIds", JSONArray().also { ids -> legacy.completedDhikrIds.sorted().forEach(ids::put) })
                        put("reminderMinutes", legacy.reminderMinutes)
                        put("benefit", legacy.benefit)
                        put("source", legacy.source)
                        put("priority", legacy.priority)
                        put("prayerName", legacy.prayerName)
                        put("prayerSubtask", legacy.prayerSubtask)
                        put("scheduleDayOffset", legacy.scheduleDayOffset)
                        put("legacyTaskCompleted", legacy.legacyTaskCompleted)
                        put("legacyTaskTarget", legacy.legacyTaskTarget)
                        put("quranTargetKind", legacy.quranTargetKind)
                        put("quranTargetReference", legacy.quranTargetReference)
                    })
                }
                // Rule definitions never own daily progress.
                put("completed", 0)
            })
        }
    }

    private fun decodeItems(array: JSONArray): List<PlanItem> =
        (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            PlanItem(
                id = item.getString("id"),
                axis = PlanAxis.valueOf(item.getString("axis")),
                title = item.getString("title"),
                canonicalContentId = item.optString("canonicalContentId").takeIf { it.isNotBlank() && it != "null" },
                target = item.getInt("target"),
                completed = 0,
                scheduledAt = item.optString("scheduledAt").takeIf { it.isNotBlank() && it != "null" },
                sourceTemplateId = item.optString("sourceTemplateId").takeIf { it.isNotBlank() && it != "null" },
                legacyPayload = item.optJSONObject("legacyPayload")?.let { legacy ->
                    LegacyDailyPlanTaskPayload(
                        legacyKind = legacy.getString("legacyKind"),
                        detail = legacy.getString("detail"),
                        dhikrId = legacy.optString("dhikrId").takeIf { it.isNotBlank() && it != "null" },
                        dhikrIds = legacy.optJSONArray("dhikrIds")?.toStringList().orEmpty(),
                        completedDhikrIds = legacy.optJSONArray("completedDhikrIds")?.toStringSet().orEmpty(),
                        reminderMinutes = legacy.optInt("reminderMinutes", 10),
                        benefit = legacy.optString("benefit").takeIf { it.isNotBlank() && it != "null" },
                        source = legacy.optString("source").takeIf { it.isNotBlank() && it != "null" },
                        priority = legacy.optBoolean("priority", false),
                        prayerName = legacy.optString("prayerName").takeIf { it.isNotBlank() && it != "null" },
                        prayerSubtask = legacy.optString("prayerSubtask").takeIf { it.isNotBlank() && it != "null" },
                        scheduleDayOffset = legacy.optInt("scheduleDayOffset", 0),
                        legacyTaskCompleted = legacy.optBoolean("legacyTaskCompleted", false),
                        legacyTaskTarget = legacy.optInt("legacyTaskTarget", 1).coerceAtLeast(1),
                        quranTargetKind = legacy.optString("quranTargetKind").takeIf { it.isNotBlank() && it != "null" },
                        quranTargetReference = legacy.optString("quranTargetReference").takeIf { it.isNotBlank() && it != "null" }
                    )
                }
            )
        }

    private fun JSONArray.toStringList(): List<String> =
        (0 until length()).map { getString(it) }

    private fun JSONArray.toStringSet(): Set<String> =
        (0 until length()).map { getString(it) }.toSet()

    private companion object {
        const val PREFERENCES_NAME = "azkar_daily_plan_rules_v1"
        const val KEY_BUNDLE = "rule_bundle_v1"
        const val SCHEMA_VERSION = 1
    }
}
