package ai.bfb.azkar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleBundle
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleStore
import ai.bfb.azkar.data.dailyplan.DailyPlanQuranRuleRepository
import ai.bfb.azkar.domain.dailyplan.*
import ai.bfb.azkar.domain.prayer.FardPrayer
import ai.bfb.azkar.domain.prayer.PrayerPlanGoal
import ai.bfb.azkar.domain.prayer.PrayerPlanGoalType
import ai.bfb.azkar.domain.prayer.PrayerPlanQuranPassage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.MonthDay
import java.time.LocalTime

@RunWith(AndroidJUnit4::class)
class DailyPlanRuleStoreTest {
    @Test fun routineScheduledRulesAndDateOverridesRoundTripAcrossStoreInstances() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val original = prefs.getString("rule_bundle_v1", null)
        val date = LocalDate.of(2026, 12, 18)
        val bundle = DailyPlanRuleBundle(
            routines = listOf(
                RoutineTemplateRule(
                    id = "daily-morning", revision = 2, placement = PlanPlacement.MORNING,
                    items = listOf(PlanItem("dhikr-1", PlanAxis.ADHKAR, "ذكر الصباح", "catalogue-1", target = 3, completed = 2, legacyPayload = LegacyDailyPlanTaskPayload(legacyKind = "COLLECTION", detail = "مجموعة أصلية", dhikrIds = listOf("d1", "d2"), reminderMinutes = 7, benefit = "فضل", source = "مصدر", priority = true, prayerName = "FAJR", prayerSubtask = "RAWATIB_BEFORE", scheduleDayOffset = 1, legacyTaskTarget = 2, quranTargetKind = "PAGES", quranTargetReference = "من 10 إلى 12"))),
                    recurrence = PlanRecurrence.Weekly(date, setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY))
                )
            ),
            scheduledRules = listOf(
                ScheduledPlanRule(
                    id = "friday-kahf", placement = PlanPlacement.QURAN,
                    items = listOf(
                        PlanItem("kahf", PlanAxis.QURAN, "سورة الكهف", scheduledAt = "20:30", quranTarget = QuranPlanTarget(QuranPlanTargetKind.SURAH, "الكهف")),
                        PlanItem("legacy-kahf", PlanAxis.QURAN, "الكهف القديم", legacyPayload = LegacyDailyPlanTaskPayload(
                            legacyKind = "QURAN_SURAH", detail = "الكهف", quranTargetKind = "SURAH", quranTargetReference = "الكهف"
                        ))
                    ),
                    recurrence = PlanRecurrence.Weekly(date, setOf(DayOfWeek.FRIDAY), 2)
                ),
                ScheduledPlanRule(
                    id = "monthly-task", placement = PlanPlacement.PRAYER,
                    items = listOf(
                        PlanItem(
                            id = "extra",
                            axis = PlanAxis.PRAYER,
                            title = "قيام الليل",
                            target = 8,
                            prayerGoal = PrayerPlanGoal(
                                type = PrayerPlanGoalType.QIYAM,
                                rakaatTarget = 8,
                                associatedPrayer = FardPrayer.ISHA,
                                quranPassage = PrayerPlanQuranPassage(18, 1, 10),
                                executionTime = LocalTime.of(1, 30),
                                notes = "ورد ليلي"
                            )
                        )
                    ),
                    recurrence = PlanRecurrence.Monthly(date, 18, 1)
                ),
                ScheduledPlanRule(
                    id = "yearly-task", placement = PlanPlacement.QURAN,
                    items = listOf(PlanItem("annual", PlanAxis.QURAN, "ورد سنوي")),
                    recurrence = PlanRecurrence.Yearly(date, month = 12, dayOfMonth = 18)
                ),
                ScheduledPlanRule(
                    id = "monthly-multi-day", placement = PlanPlacement.QURAN,
                    items = listOf(PlanItem("monthly-days", PlanAxis.QURAN, "ورد أيام الشهر")),
                    recurrence = PlanRecurrence.MonthlyDays(date, setOf(13, 14, 15))
                ),
                ScheduledPlanRule(
                    id = "yearly-multi-day", placement = PlanPlacement.MORNING,
                    items = listOf(PlanItem("yearly-days", PlanAxis.ADHKAR, "ورد المناسبات السنوية")),
                    recurrence = PlanRecurrence.YearlyDays(
                        date, setOf(MonthDay.of(1, 1), MonthDay.of(8, 15), MonthDay.of(2, 29))
                    )
                )
            ),
            dateOverrides = listOf(
                PlanDateOverride(
                    date, disabledRuleIds = setOf("monthly-task"),
                    removedItemIds = setOf("dhikr-1"),
                    additions = listOf(PlanItem("personal", PlanAxis.ADHKAR, "ذكر شخصي"))
                )
            )
        )
        try {
            DailyPlanRuleStore(context).save(bundle)
            val restored = DailyPlanRuleStore(context).load()
            assertEquals(bundle.routines, restored.routines.map { rule ->
                rule.copy(items = rule.items.map { it.copy(completed = 2) })
            })
            val expectedScheduledRules = bundle.scheduledRules.map { rule ->
                rule.copy(items = rule.items.map { item ->
                    if (item.id == "legacy-kahf") item.copy(
                        quranTarget = QuranPlanTarget(QuranPlanTargetKind.SURAH, "الكهف")
                    ) else item
                })
            }
            assertEquals(expectedScheduledRules, restored.scheduledRules)
            assertEquals(
                PrayerPlanGoal(
                    type = PrayerPlanGoalType.QIYAM,
                    rakaatTarget = 8,
                    associatedPrayer = FardPrayer.ISHA,
                    quranPassage = PrayerPlanQuranPassage(18, 1, 10),
                    executionTime = LocalTime.of(1, 30),
                    notes = "ورد ليلي"
                ),
                restored.scheduledRules.single { it.id == "monthly-task" }.items.single().prayerGoal
            )
            assertEquals(QuranPlanTarget(QuranPlanTargetKind.SURAH, "الكهف"), restored.scheduledRules.first().items[0].quranTarget)
            assertEquals("20:30", restored.scheduledRules.first().items[0].scheduledAt)
            assertEquals(QuranPlanTarget(QuranPlanTargetKind.SURAH, "الكهف"), restored.scheduledRules.first().items[1].quranTarget)
            assertEquals(PlanRecurrence.MonthlyDays(date, setOf(13, 14, 15)), restored.scheduledRules.single { it.id == "monthly-multi-day" }.recurrence)
            assertEquals(
                PlanRecurrence.YearlyDays(date, setOf(MonthDay.of(1, 1), MonthDay.of(8, 15), MonthDay.of(2, 29))),
                restored.scheduledRules.single { it.id == "yearly-multi-day" }.recurrence
            )
            assertEquals(bundle.dateOverrides, restored.dateOverrides)
            assertEquals(0, restored.routines.single().items.single().completed)
            val legacy = restored.routines.single().items.single().legacyPayload!!
            assertEquals(7, legacy.reminderMinutes)
            assertTrue(legacy.priority)
            assertEquals("FAJR", legacy.prayerName)
            assertEquals("RAWATIB_BEFORE", legacy.prayerSubtask)
            assertEquals(1, legacy.scheduleDayOffset)
            assertEquals("PAGES", legacy.quranTargetKind)
            assertEquals("من 10 إلى 12", legacy.quranTargetReference)
            val raw = requireNotNull(DailyPlanRuleStore(context).rawBundle())
            assertTrue(!raw.contains("completedDhikrIds"))
            assertTrue(!raw.contains("legacyTaskCompleted"))
            assertTrue(raw.contains("\"quranTarget\""))
        } finally {
            val editor = prefs.edit()
            if (original == null) editor.remove("rule_bundle_v1") else editor.putString("rule_bundle_v1", original)
            editor.commit()
        }
    }

    @Test fun planOwnedAdhkarGroupsRoundTripAndLegacyGroupItemsArePurged() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("plan_owned_adhkar_group_cleanup_test", Context.MODE_PRIVATE)
        val original = prefs.getString("rule_bundle_v1", null)
        val originalArchive = prefs.getString("legacy_adhkar_group_rule_bundle_archive_v1", null)
        val date = LocalDate.of(2026, 12, 26)
        val newMember = PlanItem(
            id = "new-member",
            axis = PlanAxis.ADHKAR,
            title = "ذكر جديد",
            canonicalContentId = "v11:dhikr-new",
            sourcePlacementId = "v11:placement-new",
            adhkarGroupId = "plan-group-new",
            adhkarGroupName = "أذكار السفر",
            adhkarProgressContextId = "plan-group-new"
        )
        val oldLinkedGroup = PlanItem(
            id = "legacy-group-link",
            axis = PlanAxis.ADHKAR,
            title = "مجموعة قديمة",
            adhkarGroupId = "user-group-old",
            adhkarProgressContextId = "user-group-old"
        )
        val oldPlanOwnedGroup = PlanItem(
            id = "legacy-plan-owned-group",
            axis = PlanAxis.ADHKAR,
            title = "مجموعة قديمة مسماة",
            adhkarGroupId = "plan-adhkar-group-legacy",
            adhkarGroupName = "أذكار الصباح القديمة",
            adhkarProgressContextId = "plan-adhkar-group-legacy"
        )
        try {
            val store = DailyPlanRuleStore(context, prefs)
            store.save(
                DailyPlanRuleBundle(
                    routines = listOf(
                        RoutineTemplateRule(
                            id = "new-group-rule",
                            revision = 1,
                            placement = PlanPlacement.THROUGHOUT_DAY,
                            items = listOf(newMember, oldLinkedGroup, oldPlanOwnedGroup),
                            activeFrom = date,
                            recurrence = PlanRecurrence.Daily
                        )
                    )
                )
            )

            val restored = store.load()
            val members = restored.routines.single().items
            assertEquals(listOf("new-member"), members.map { it.id })
            assertEquals("أذكار السفر", members.single().adhkarGroupName)
            val persisted = requireNotNull(store.rawBundle())
            assertTrue(persisted.contains("\"adhkarGroupName\":\"أذكار السفر\""))
            assertTrue(!persisted.contains("legacy-group-link"))
            assertTrue(!persisted.contains("user-group-old"))
            assertTrue(!persisted.contains("plan-adhkar-group-legacy"))
            val archived = requireNotNull(prefs.getString("legacy_adhkar_group_rule_bundle_archive_v1", null))
            assertTrue(archived.contains("legacy-group-link"))
            assertTrue(archived.contains("user-group-old"))
            assertTrue(archived.contains("plan-adhkar-group-legacy"))
        } finally {
            val editor = prefs.edit()
            if (original == null) editor.remove("rule_bundle_v1") else editor.putString("rule_bundle_v1", original)
            if (originalArchive == null) editor.remove("legacy_adhkar_group_rule_bundle_archive_v1")
            else editor.putString("legacy_adhkar_group_rule_bundle_archive_v1", originalArchive)
            editor.commit()
        }
    }

    @Test fun corruptRuleBundleIsNeverSilentlyReplacedBySave() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val original = prefs.getString("rule_bundle_v1", null)
        val corrupt = """{"schemaVersion":999,"routines":[]}"""
        try {
            prefs.edit().putString("rule_bundle_v1", corrupt).commit()
            val store = DailyPlanRuleStore(context)
            var readFailed = false
            try { store.load() } catch (_: IllegalStateException) { readFailed = true }
            assertTrue(readFailed)
            var writeFailed = false
            try { store.save(DailyPlanRuleBundle()) } catch (_: IllegalStateException) { writeFailed = true }
            assertTrue(writeFailed)
            assertEquals(corrupt, store.rawBundle())
        } finally {
            val editor = prefs.edit()
            if (original == null) editor.remove("rule_bundle_v1") else editor.putString("rule_bundle_v1", original)
            editor.commit()
        }
    }

    @Test fun migrationOverrideIsIsolatedRetrySafeAndRemovable() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2097, 8, 19)
        val migrationId = "a".repeat(64)
        val key = "migration_stage_rule_${migrationId}_${date}"
        val original = prefs.getString(key, null)
        val liveOriginal = prefs.getString("rule_bundle_v1", null)
        val override = PlanDateOverride(date, additions = listOf(PlanItem("legacy-1", PlanAxis.QURAN, "ورد")))
        try {
            val store = DailyPlanRuleStore(context)
            store.stageMigrationOverride(migrationId, override)
            store.stageMigrationOverride(migrationId, override)
            assertEquals(override, DailyPlanRuleStore(context).loadStagedMigrationOverride(migrationId, date))
            assertEquals(liveOriginal, DailyPlanRuleStore(context).rawBundle())
            store.removeStagedMigrationOverride(migrationId, date)
            assertEquals(null, store.loadStagedMigrationOverride(migrationId, date))
        } finally {
            val editor = prefs.edit()
            if (original == null) editor.remove(key) else editor.putString(key, original)
            editor.commit()
        }
    }
    @Test fun legacyRoutineWithoutRecurrenceLoadsAsDaily() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val original = prefs.getString("rule_bundle_v1", null)
        val legacy = """{"schemaVersion":1,"routines":[{"id":"legacy-daily","revision":0,"placement":"QURAN","activeFrom":null,"activeUntil":null,"enabled":true,"items":[{"id":"legacy-item","axis":"QURAN","title":"ورد قديم","target":1,"completed":0}]}],"scheduledRules":[],"dateOverrides":[]}"""
        try {
            prefs.edit().putString("rule_bundle_v1", legacy).commit()
            val restored = DailyPlanRuleStore(context).load()
            assertEquals(PlanRecurrence.Daily, restored.routines.single().recurrence)
            assertTrue(restored.routines.single().appliesOn(LocalDate.of(2030, 1, 1)))
        } finally {
            val editor = prefs.edit()
            if (original == null) editor.remove("rule_bundle_v1") else editor.putString("rule_bundle_v1", original)
            editor.commit()
        }
    }

    @Test fun repositoryPersistsWeeklyQuranRoutineWithoutTouchingV1Stores() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_daily_plan_rules_v1", Context.MODE_PRIVATE)
        val original = prefs.getString("rule_bundle_v1", null)
        val date = LocalDate.of(2120, 12, 13)
        val item = PlanItem(
            id = "kahf-weekly",
            axis = PlanAxis.QURAN,
            title = "سورة الكهف",
            quranTarget = QuranPlanTarget(QuranPlanTargetKind.SURAH, "18")
        )
        try {
            val repository = DailyPlanQuranRuleRepository(
                DailyPlanRuleStore(context),
                ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore(context)
            )
            val created = repository.createRoutineRule(
                date = date,
                ruleId = "kahf-every-friday",
                item = item,
                recurrence = PlanRecurrence.Weekly(date, setOf(DayOfWeek.FRIDAY))
            )
            assertEquals(PlanPlacement.QURAN, created.placement)
            assertEquals(PlanRecurrence.Weekly(date, setOf(DayOfWeek.FRIDAY)), created.recurrence)
            val restored = DailyPlanRuleStore(context).load().routines.single { it.id == created.id }
            assertEquals(created, restored)
            assertEquals(QuranPlanTarget(QuranPlanTargetKind.SURAH, "18"), restored.items.single().quranTarget)
        } finally {
            val editor = prefs.edit()
            if (original == null) editor.remove("rule_bundle_v1") else editor.putString("rule_bundle_v1", original)
            editor.commit()
        }
    }

}
