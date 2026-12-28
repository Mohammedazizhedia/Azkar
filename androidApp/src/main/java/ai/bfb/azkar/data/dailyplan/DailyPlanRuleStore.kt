package ai.bfb.azkar.data.dailyplan

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.dailyplan.*
import ai.bfb.azkar.domain.prayer.FardPrayer
import ai.bfb.azkar.domain.prayer.PrayerPlanGoal
import ai.bfb.azkar.domain.prayer.PrayerPlanGoalType
import ai.bfb.azkar.domain.prayer.PrayerPlanQuranPassage
import org.json.JSONArray
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.MonthDay
import java.time.LocalTime

/** Versioned persistence for V2 rule definitions. Daily progress is owned by the V2 date-scoped progress stores. */
data class DailyPlanRuleBundle(
    val routines: List<RoutineTemplateRule> = emptyList(),
    val scheduledRules: List<ScheduledPlanRule> = emptyList(),
    val dateOverrides: List<PlanDateOverride> = emptyList()
) {
    init {
        // A routine may have multiple non-overlapping revisions under one stable logical ID.
        // Stable IDs keep projection IDs (and therefore per-date progress keys) unchanged.
        routines.groupBy { it.id }.values.forEach { versions ->
            require(versions.map { it.revision }.distinct().size == versions.size) {
                "إصدارات قاعدة الروتين يجب أن تكون فريدة."
            }
            val ordered = versions.sortedBy { it.activeFrom ?: LocalDate.MIN }
            ordered.zipWithNext().forEach { (previous, next) ->
                val previousUntil = previous.activeUntil
                val nextFrom = next.activeFrom
                require(previousUntil != null && nextFrom != null && previousUntil < nextFrom) {
                    "إصدارات قاعدة الروتين الواحدة لا يجوز أن تتداخل."
                }
            }
        }
        val routineIds = routines.map { it.id }.toSet()
        val scheduledIds = scheduledRules.map { it.id }
        require(scheduledIds.distinct().size == scheduledIds.size && scheduledIds.none { it in routineIds }) {
            "معرّفات القواعد المجدولة والروتينية يجب أن تكون منفصلة."
        }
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
    fun load(): DailyPlanRuleBundle {
        DailyPlanMutationLock.withLock {
        val raw = preferences.getString(KEY_BUNDLE, null) ?: return DailyPlanRuleBundle()
        return try {
            val decoded = decode(JSONObject(raw))
            val cleaned = decoded.copy(
                routines = decoded.routines.mapNotNull { rule ->
                    val kept = rule.items.filterNot(::isLegacyAdhkarGroupItem)
                    rule.copy(items = kept).takeIf { kept.isNotEmpty() }
                },
                scheduledRules = decoded.scheduledRules.mapNotNull { rule ->
                    val kept = rule.items.filterNot(::isLegacyAdhkarGroupItem)
                    rule.copy(items = kept).takeIf { kept.isNotEmpty() }
                },
                dateOverrides = decoded.dateOverrides.map { override ->
                    override.copy(additions = override.additions.filterNot(::isLegacyAdhkarGroupItem))
                }
            )
            if (cleaned != decoded) {
                // Keep one inert recovery snapshot before removing obsolete group-linked
                // items from the active V2 rule bundle. The archive is never projected.
                if (!preferences.contains(KEY_LEGACY_GROUP_ITEMS_ARCHIVE)) {
                    check(preferences.edit().putString(KEY_LEGACY_GROUP_ITEMS_ARCHIVE, raw).commit()) {
                        "تعذر أرشفة روابط مجموعات الأذكار القديمة قبل عزلها."
                    }
                }
                check(preferences.edit().putString(KEY_BUNDLE, encode(cleaned).toString()).commit()) {
                    "تعذر تنظيف روابط مجموعات الأذكار القديمة."
                }
            }
            cleaned
        } catch (failure: Exception) {
            throw IllegalStateException(
                "تعذر قراءة قواعد الخطة اليومية؛ احتفظنا بالبيانات الأصلية ولم نستبدلها.",
                failure
            )
        }
    
        }
    }

    private fun isLegacyAdhkarGroupItem(item: PlanItem): Boolean {
        val groupId = item.adhkarGroupId
        return item.axis == PlanAxis.ADHKAR &&
            !groupId.isNullOrBlank() &&
            (groupId.startsWith("plan-adhkar-group-") || item.adhkarGroupName.isNullOrBlank())
    }

    fun save(bundle: DailyPlanRuleBundle) {
        DailyPlanMutationLock.withLock {
        // Refuse to overwrite a corrupt or newer payload without an explicit recovery flow.
        val existing = preferences.getString(KEY_BUNDLE, null)
        if (existing != null) load()
        val encoded = encode(bundle).toString()
        check(preferences.edit().putString(KEY_BUNDLE, encoded).commit()) {
            "تعذر حفظ قواعد الخطة اليومية."
        }
        val rawReadBack = preferences.getString(KEY_BUNDLE, null)
            ?: error("اختفى سجل قواعد الخطة بعد الحفظ.")
        val readBack = decode(JSONObject(rawReadBack))
        check(readBack == bundle) {
            "قواعد الخطة بعد الحفظ لا تطابق البيانات المطلوبة؛ لم نعتبر العملية ناجحة."
        }
    
        }
    }

    fun rawBundle(): String? = DailyPlanMutationLock.withLock { preferences.getString(KEY_BUNDLE, null) }

    /** Inert migration-only override; the live rule bundle is never changed. */
    fun stageMigrationOverride(migrationId: String, override: PlanDateOverride) {
        require(migrationId.matches(Regex("[a-f0-9]{64}"))) { "Invalid migration ID." }
        DailyPlanMutationLock.withLock {
            val key = "migration_stage_rule_${migrationId}_${override.date}"
            val encoded = JSONObject().put("schemaVersion", SCHEMA_VERSION)
                .put("date", override.date.toString()).put("override", encodeOverride(override)).toString()
            val existing = preferences.getString(key, null)
            if (existing != null) check(existing == encoded) { "Migration stage payload changed." }
            else check(preferences.edit().putString(key, encoded).commit()) { "Unable to stage migration override." }
        }
    }

    fun loadStagedMigrationOverride(migrationId: String, date: LocalDate): PlanDateOverride? {
        require(migrationId.matches(Regex("[a-f0-9]{64}"))) { "Invalid migration ID." }
        return DailyPlanMutationLock.withLock {
            val raw = preferences.getString("migration_stage_rule_${migrationId}_${date}", null) ?: return@withLock null
            try {
                val root = JSONObject(raw)
                require(root.getInt("schemaVersion") == SCHEMA_VERSION && root.getString("date") == date.toString())
                decodeOverride(root.getJSONObject("override")).also { require(it.date == date) }
            } catch (failure: Exception) {
                throw IllegalStateException("Unable to read staged migration override.", failure)
            }
        }
    }

    fun removeStagedMigrationOverride(migrationId: String, date: LocalDate) {
        require(migrationId.matches(Regex("[a-f0-9]{64}"))) { "Invalid migration ID." }
        DailyPlanMutationLock.withLock {
            check(preferences.edit().remove("migration_stage_rule_${migrationId}_${date}").commit())
        }
    }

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
        put("recurrence", encodeRecurrence(rule.recurrence))
        put("items", encodeItems(rule.items))
    }

    private fun decodeRoutine(json: JSONObject) = RoutineTemplateRule(
        id = json.getString("id"),
        revision = json.getInt("revision"),
        placement = PlanPlacement.valueOf(json.getString("placement")),
        items = decodeItems(json.getJSONArray("items")),
        activeFrom = json.optString("activeFrom").takeIf { it.isNotBlank() && it != "null" }?.let(LocalDate::parse),
        activeUntil = json.optString("activeUntil").takeIf { it.isNotBlank() && it != "null" }?.let(LocalDate::parse),
        enabled = json.getBoolean("enabled"),
        // Older schema-1 routine records had no recurrence field and mean every day.
        recurrence = json.optJSONObject("recurrence")?.let(::decodeRecurrence) ?: PlanRecurrence.Daily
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
            PlanRecurrence.Daily -> {
                put("type", "DAILY")
            }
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
            is PlanRecurrence.MonthlyDays -> {
                put("type", "MONTHLY_DAYS")
                put("anchorDate", value.anchorDate.toString())
                put("daysOfMonth", JSONArray().apply { value.daysOfMonth.sorted().forEach { put(it) } })
                put("intervalMonths", value.intervalMonths)
            }
            is PlanRecurrence.Yearly -> {
                put("type", "YEARLY")
                put("anchorDate", value.anchorDate.toString())
                put("month", value.month)
                put("dayOfMonth", value.dayOfMonth)
                put("intervalYears", value.intervalYears)
            }
            is PlanRecurrence.YearlyDays -> {
                put("type", "YEARLY_DAYS")
                put("anchorDate", value.anchorDate.toString())
                put("days", JSONArray().apply {
                    value.days.sortedWith(compareBy<MonthDay>({ it.monthValue }, { it.dayOfMonth })).forEach { day ->
                        put(JSONObject().put("month", day.monthValue).put("dayOfMonth", day.dayOfMonth))
                    }
                })
                put("intervalYears", value.intervalYears)
            }
        }
    }

    private fun decodeRecurrence(json: JSONObject): PlanRecurrence =
        when (json.getString("type")) {
            "DAILY" -> PlanRecurrence.Daily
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
            "MONTHLY_DAYS" -> {
                val days = json.getJSONArray("daysOfMonth")
                PlanRecurrence.MonthlyDays(
                    anchorDate = LocalDate.parse(json.getString("anchorDate")),
                    daysOfMonth = (0 until days.length()).map(days::getInt).toSet(),
                    intervalMonths = json.getInt("intervalMonths")
                )
            }
            "YEARLY" -> PlanRecurrence.Yearly(
                anchorDate = LocalDate.parse(json.getString("anchorDate")),
                month = json.getInt("month"),
                dayOfMonth = json.getInt("dayOfMonth"),
                intervalYears = json.getInt("intervalYears")
            )
            "YEARLY_DAYS" -> {
                val days = json.getJSONArray("days")
                PlanRecurrence.YearlyDays(
                    anchorDate = LocalDate.parse(json.getString("anchorDate")),
                    days = (0 until days.length()).map { index ->
                        val day = days.getJSONObject(index)
                        MonthDay.of(day.getInt("month"), day.getInt("dayOfMonth"))
                    }.toSet(),
                    intervalYears = json.getInt("intervalYears")
                )
            }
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
                put("sourcePlacementId", item.sourcePlacementId)
                put("adhkarGroupId", item.adhkarGroupId)
                put("adhkarGroupName", item.adhkarGroupName)
                put("adhkarProgressContextId", item.adhkarProgressContextId)
                put("target", item.target)
                put("scheduledAt", item.scheduledAt)
                put("sourceTemplateId", item.sourceTemplateId)
                item.quranTarget?.let { target ->
                    put("quranTarget", JSONObject().apply {
                        put("kind", target.kind.name)
                        put("reference", target.reference)
                    })
                }
                item.prayerGoal?.let { goal ->
                    put("prayerGoal", JSONObject().apply {
                        put("type", goal.type.name)
                        put("rakaatTarget", goal.rakaatTarget)
                        put("associatedPrayer", goal.associatedPrayer?.name)
                        goal.quranPassage?.let { passage ->
                            put("quranPassage", JSONObject().apply {
                                put("surahNumber", passage.surahNumber)
                                put("startAyah", passage.startAyah)
                                put("endAyah", passage.endAyah)
                            })
                        }
                        put("executionTime", goal.executionTime?.toString())
                        put("notes", goal.notes)
                    })
                }
                item.legacyPayload?.let { legacy ->
                    put("legacyPayload", JSONObject().apply {
                        put("legacyKind", legacy.legacyKind)
                        put("detail", legacy.detail)
                        put("dhikrId", legacy.dhikrId)
                        put("dhikrIds", JSONArray().also { ids -> legacy.dhikrIds.forEach(ids::put) })
                        put("reminderMinutes", legacy.reminderMinutes)
                        put("benefit", legacy.benefit)
                        put("source", legacy.source)
                        put("priority", legacy.priority)
                        put("prayerName", legacy.prayerName)
                        put("prayerSubtask", legacy.prayerSubtask)
                        put("scheduleDayOffset", legacy.scheduleDayOffset)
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
                sourcePlacementId = item.optString("sourcePlacementId").takeIf { it.isNotBlank() && it != "null" },
                adhkarGroupId = item.optString("adhkarGroupId").takeIf { it.isNotBlank() && it != "null" },
                adhkarGroupName = item.optString("adhkarGroupName").takeIf { it.isNotBlank() && it != "null" },
                adhkarProgressContextId = item.optString("adhkarProgressContextId").takeIf { it.isNotBlank() && it != "null" },
                target = item.getInt("target"),
                completed = 0,
                scheduledAt = item.optString("scheduledAt").takeIf { it.isNotBlank() && it != "null" },
                sourceTemplateId = item.optString("sourceTemplateId").takeIf { it.isNotBlank() && it != "null" },
                quranTarget = if (PlanAxis.valueOf(item.getString("axis")) == PlanAxis.QURAN) {
                    item.optJSONObject("quranTarget")?.let { target ->
                        QuranPlanTarget(
                            kind = QuranPlanTargetKind.valueOf(target.getString("kind")),
                            reference = target.getString("reference")
                        )
                    } ?: item.optJSONObject("legacyPayload")?.let { legacy ->
                        val kind = legacy.optString("quranTargetKind").takeIf { it.isNotBlank() && it != "null" }
                        val reference = legacy.optString("quranTargetReference").takeIf { it.isNotBlank() && it != "null" }
                        if (kind != null && reference != null) QuranPlanTarget(QuranPlanTargetKind.valueOf(kind), reference) else null
                    }
                } else null,
                prayerGoal = item.optJSONObject("prayerGoal")?.let { goal ->
                    PrayerPlanGoal(
                        type = PrayerPlanGoalType.valueOf(goal.getString("type")),
                        rakaatTarget = goal.getInt("rakaatTarget"),
                        associatedPrayer = goal.optString("associatedPrayer")
                            .takeIf { it.isNotBlank() && it != "null" }?.let(FardPrayer::valueOf),
                        quranPassage = goal.optJSONObject("quranPassage")?.let { passage ->
                            PrayerPlanQuranPassage(
                                surahNumber = passage.getInt("surahNumber"),
                                startAyah = if (passage.isNull("startAyah")) null else passage.getInt("startAyah"),
                                endAyah = if (passage.isNull("endAyah")) null else passage.getInt("endAyah")
                            )
                        },
                        executionTime = goal.optString("executionTime")
                            .takeIf { it.isNotBlank() && it != "null" }?.let { LocalTime.parse(it) },
                        notes = goal.optString("notes").takeIf { it.isNotBlank() && it != "null" }
                    )
                },
                legacyPayload = item.optJSONObject("legacyPayload")?.let { legacy ->
                    LegacyDailyPlanTaskPayload(
                        legacyKind = legacy.getString("legacyKind"),
                        detail = legacy.getString("detail"),
                        dhikrId = legacy.optString("dhikrId").takeIf { it.isNotBlank() && it != "null" },
                        dhikrIds = legacy.optJSONArray("dhikrIds")?.toStringList().orEmpty(),
                        reminderMinutes = legacy.optInt("reminderMinutes", 10),
                        benefit = legacy.optString("benefit").takeIf { it.isNotBlank() && it != "null" },
                        source = legacy.optString("source").takeIf { it.isNotBlank() && it != "null" },
                        priority = legacy.optBoolean("priority", false),
                        prayerName = legacy.optString("prayerName").takeIf { it.isNotBlank() && it != "null" },
                        prayerSubtask = legacy.optString("prayerSubtask").takeIf { it.isNotBlank() && it != "null" },
                        scheduleDayOffset = legacy.optInt("scheduleDayOffset", 0),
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
        const val KEY_LEGACY_GROUP_ITEMS_ARCHIVE = "legacy_adhkar_group_rule_bundle_archive_v1"
        const val SCHEMA_VERSION = 1
    }
}
