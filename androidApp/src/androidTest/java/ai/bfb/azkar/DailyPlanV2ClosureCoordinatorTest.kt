package ai.bfb.azkar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.data.dailyplan.*
import ai.bfb.azkar.domain.dailyplan.*
import ai.bfb.azkar.domain.prayer.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors

@RunWith(AndroidJUnit4::class)
class DailyPlanV2ClosureCoordinatorTest {
    @Test fun closesExactProjectionAndAllProgressThenRejectsEveryLiveWrite() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.of(2099, 8, 17)
        val closurePrefs = context.getSharedPreferences("test_v2_closure_archive", Context.MODE_PRIVATE)
        val rulesPrefs = context.getSharedPreferences("test_v2_closure_rules", Context.MODE_PRIVATE)
        val datePrefs = context.getSharedPreferences("test_v2_closure_date_progress", Context.MODE_PRIVATE)
        val dhikrPrefs = context.getSharedPreferences("test_v2_closure_dhikr_progress", Context.MODE_PRIVATE)
        val prayerPrefs = context.getSharedPreferences("test_v2_closure_prayer_progress", Context.MODE_PRIVATE)
        listOf(closurePrefs, rulesPrefs, datePrefs, dhikrPrefs, prayerPrefs).forEach { it.edit().clear().commit() }

        val closureStore = DailyPlanClosureStore(context, closurePrefs)
        val ruleStore = DailyPlanRuleStore(context, rulesPrefs)
        val dateProgress = DailyPlanDateProgressStore(context, datePrefs, closureStore)
        val dhikrProgress = DailyPlanDhikrProgressStore(context, dhikrPrefs, closureStore)
        val prayerProgress = DailyPlanV2PrayerProgressStore(context, prayerPrefs, closureStore)
        val archiveStore = DailyPlanV2ClosureArchiveStore(context, closureStore)

        val adhkar = PlanItem(
            id = "adhkar-item", axis = PlanAxis.ADHKAR, title = "ذكر تجريبي",
            canonicalContentId = "canonical-dhikr", target = 2
        )
        val quran = PlanItem(
            id = "quran-item", axis = PlanAxis.QURAN, title = "صفحتان",
            target = 2, quranTarget = QuranPlanTarget(QuranPlanTargetKind.PAGES, "1-2")
        )
        val prayer = PlanItem(
            id = "prayer-item", axis = PlanAxis.PRAYER, title = "هدف ركعات",
            target = 2
        )
        ruleStore.save(
            DailyPlanRuleBundle(
                routines = listOf(
                    RoutineTemplateRule(
                        id = "v2-test-rule", revision = 1, placement = PlanPlacement.UNSPECIFIED,
                        items = listOf(adhkar, quran, prayer), activeFrom = date
                    )
                )
            )
        )

        dhikrProgress.apply(date, "canonical-dhikr", "event-1", DailyPlanDhikrProgressStore.Action.INCREMENT)
        dateProgress.recordProjectedQuranPage(
            date, "v2-test-rule:quran-item", "quran-item", 1, 1, 2
        )
        dateProgress.setTaskProgress(date, "v2-test-rule:prayer-item", 1, 2)
        val typedPrayer = PrayerAccountabilityDay.empty(date).copy(
            prayers = PrayerAccountabilityDay.empty(date).prayers.map { record ->
                if (record.prayer == FardPrayer.FAJR) record.copy(
                    outcome = PrayerOutcome.ON_TIME,
                    adhanResponseCompleted = true,
                    duaAfterAdhanCompleted = true
                ) else record
            },
            night = NightPrayerRecord(date, shafAndWitrRakaat = 3, qiyamRakaat = 4)
        )
        prayerProgress.save(typedPrayer)

        val coordinator = DailyPlanV2ClosureCoordinator(
            context, ruleStore, closureStore, dateProgress, dhikrProgress, prayerProgress, archiveStore
        )
        val achievementRepository = DailyPlanV2AchievementRepository(closureStore, coordinator, archiveStore)
        val liveAchievement = achievementRepository.aggregate(AchievementPeriod.DAY, date, date, "UTC")
        assertEquals(0, liveAchievement.closedDays)
        assertEquals(3, liveAchievement.totalItems)

        val closed = coordinator.close(date, "UTC", 4_100_000_000_000L)
        assertEquals(3, closed.totalItemCount)
        assertEquals(3, closed.recordedItemCount)
        assertEquals(closed, archiveStore.load(date))
        assertTrue(closed.sha256.matches(Regex("[a-f0-9]{64}")))
        assertTrue(closed.prayerAccountabilityJson.contains("duaAfterAdhanCompleted"))
        assertTrue(closed.prayerAccountabilityJson.contains("qiyamRakaat"))
        assertTrue(closureStore.isClosed(date))

        val retry = coordinator.close(date, "UTC", 4_100_000_000_100L)
        assertEquals(closed, retry)

        val projectionCoordinator = DailyPlanProjectionCoordinator(ruleStore, closureStore)
        assertTrue(projectionCoordinator.resolve(date) is DailyPlanDateResolution.ClosedV2)

        val achievement = achievementRepository.aggregate(AchievementPeriod.DAY, date, date, "UTC")
        assertEquals(1, achievement.closedDays)
        assertEquals(3, achievement.totalItems)
        assertFalse(achievement.overallScore.isNaN())

        assertTrue(runCatching {
            dateProgress.setTaskCompleted(date, "v2-test-rule:prayer-item", false)
        }.isFailure)
        assertTrue(runCatching {
            dhikrProgress.apply(date, "canonical-dhikr", "event-2", DailyPlanDhikrProgressStore.Action.INCREMENT)
        }.isFailure)
        assertTrue(runCatching {
            prayerProgress.save(PrayerAccountabilityDay.empty(date))
        }.isFailure)

        listOf(closurePrefs, rulesPrefs, datePrefs, dhikrPrefs, prayerPrefs).forEach { it.edit().clear().commit() }
    }



    @Test fun completedSingleDhikrOccurrenceSatisfiesItsFullRepetitionTarget() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.of(2099, 8, 19)
        val closurePrefs = context.getSharedPreferences("test_v2_adhkar_target_closure", Context.MODE_PRIVATE)
        val rulesPrefs = context.getSharedPreferences("test_v2_adhkar_target_rules", Context.MODE_PRIVATE)
        val datePrefs = context.getSharedPreferences("test_v2_adhkar_target_progress", Context.MODE_PRIVATE)
        val dhikrPrefs = context.getSharedPreferences("test_v2_adhkar_target_dhikr", Context.MODE_PRIVATE)
        val prayerPrefs = context.getSharedPreferences("test_v2_adhkar_target_prayer", Context.MODE_PRIVATE)
        listOf(closurePrefs, rulesPrefs, datePrefs, dhikrPrefs, prayerPrefs).forEach { it.edit().clear().commit() }
        try {
            val closure = DailyPlanClosureStore(context, closurePrefs)
            val rules = DailyPlanRuleStore(context, rulesPrefs)
            val progress = DailyPlanDateProgressStore(context, datePrefs, closure)
            val dhikr = DailyPlanDhikrProgressStore(context, dhikrPrefs, closure)
            val prayer = DailyPlanV2PrayerProgressStore(context, prayerPrefs, closure)
            val item = PlanItem(
                id = "single-dhikr", axis = PlanAxis.ADHKAR, title = "ذكر بعدد ثلاث",
                canonicalContentId = "canonical-single", target = 3,
                legacyPayload = LegacyDailyPlanTaskPayload(
                    legacyKind = "ADHKAR", detail = "ذكر", dhikrIds = listOf("canonical-single")
                )
            )
            rules.save(DailyPlanRuleBundle(routines = listOf(
                RoutineTemplateRule(
                    id = "single-dhikr-rule", revision = 1, placement = PlanPlacement.MORNING,
                    items = listOf(item), activeFrom = date
                )
            )))
            progress.setDhikrMemberCompleted(date, "single-dhikr-rule:single-dhikr", "canonical-single", true)
            val archive = DailyPlanV2ClosureArchiveStore(context, closure)
            val coordinator = DailyPlanV2ClosureCoordinator(
                context, rules, closure, progress, dhikr, prayer, archive
            )
            val snapshot = coordinator.close(date, "UTC", 4_100_000_000_200L)
            val axes = org.json.JSONArray(snapshot.axisScoresJson)
            val adhkarScore = (0 until axes.length()).map { axes.getJSONObject(it) }
                .single { it.getString("axis") == "ADHKAR" }
            assertEquals(3, adhkarScore.getInt("completedUnits"))
            assertEquals(3, adhkarScore.getInt("targetUnits"))
            assertEquals(1.0, adhkarScore.getDouble("score"), 0.0)
        } finally {
            listOf(closurePrefs, rulesPrefs, datePrefs, dhikrPrefs, prayerPrefs).forEach { it.edit().clear().commit() }
        }
    }

    @Test fun prayerTaskCheckboxCountsWhenTypedOutcomeHasNotBeenRecorded() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.of(2099, 8, 18)
        val closurePrefs = context.getSharedPreferences("test_v2_prayer_checkbox_closure", Context.MODE_PRIVATE)
        val rulesPrefs = context.getSharedPreferences("test_v2_prayer_checkbox_rules", Context.MODE_PRIVATE)
        val datePrefs = context.getSharedPreferences("test_v2_prayer_checkbox_progress", Context.MODE_PRIVATE)
        val prayerPrefs = context.getSharedPreferences("test_v2_prayer_checkbox_typed", Context.MODE_PRIVATE)
        listOf(closurePrefs, rulesPrefs, datePrefs, prayerPrefs).forEach { it.edit().clear().commit() }
        try {
            val closure = DailyPlanClosureStore(context, closurePrefs)
            val rules = DailyPlanRuleStore(context, rulesPrefs)
            val progress = DailyPlanDateProgressStore(context, datePrefs, closure)
            val prayer = DailyPlanV2PrayerProgressStore(context, prayerPrefs, closure)
            rules.save(DailyPlanRuleBundle(routines = listOf(
                RoutineTemplateRule(
                    id = "prayer-default-fard-fajr-rule", revision = 1,
                    placement = PlanPlacement.PRAYER,
                    items = listOf(PlanItem("prayer-default-fard-fajr", PlanAxis.PRAYER, "صلاة الفجر")),
                    activeFrom = date
                )
            )))
            progress.setTaskCompleted(date, "prayer-default-fard-fajr-rule:prayer-default-fard-fajr", true)
            val archive = DailyPlanV2ClosureArchiveStore(context, closure)
            val coordinator = DailyPlanV2ClosureCoordinator(
                context, rules, closure, progress,
                DailyPlanDhikrProgressStore(context, context.getSharedPreferences("test_v2_prayer_checkbox_dhikr", Context.MODE_PRIVATE), closure),
                prayer, archive
            )
            val snapshot = coordinator.close(date, "UTC", 4_100_000_000_201L)
            val axes = org.json.JSONArray(snapshot.axisScoresJson)
            val prayerScore = (0 until axes.length()).map { axes.getJSONObject(it) }
                .single { it.getString("axis") == "PRAYER" }
            assertEquals(1, prayerScore.getInt("completedUnits"))
            assertEquals(1, prayerScore.getInt("targetUnits"))
            assertEquals(1.0, prayerScore.getDouble("score"), 0.0)
        } finally {
            listOf(closurePrefs, rulesPrefs, datePrefs, prayerPrefs,
                context.getSharedPreferences("test_v2_prayer_checkbox_dhikr", Context.MODE_PRIVATE)
            ).forEach { it.edit().clear().commit() }
        }
    }

    @Test fun concurrentCloseAndProgressWriteCannotSplitTheArchiveBoundary() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.of(2099, 8, 20)
        val closurePrefs = context.getSharedPreferences("test_v2_race_closure", Context.MODE_PRIVATE)
        val rulesPrefs = context.getSharedPreferences("test_v2_race_rules", Context.MODE_PRIVATE)
        val progressPrefs = context.getSharedPreferences("test_v2_race_progress", Context.MODE_PRIVATE)
        listOf(closurePrefs, rulesPrefs, progressPrefs).forEach { it.edit().clear().commit() }
        val closureStore = DailyPlanClosureStore(context, closurePrefs)
        val ruleStore = DailyPlanRuleStore(context, rulesPrefs)
        val progressStore = DailyPlanDateProgressStore(context, progressPrefs, closureStore)
        ruleStore.save(
            DailyPlanRuleBundle(
                routines = listOf(
                    RoutineTemplateRule(
                        id = "race-rule", revision = 1, placement = PlanPlacement.PRAYER,
                        items = listOf(PlanItem("race-task", PlanAxis.PRAYER, "مهمة")),
                        activeFrom = date
                    )
                )
            )
        )
        val coordinator = DailyPlanV2ClosureCoordinator(
            context, ruleStore = ruleStore, closureStore = closureStore,
            dateProgressStore = progressStore
        )
        val start = CountDownLatch(1)
        val pool = Executors.newFixedThreadPool(2)
        try {
            val write = pool.submit<Boolean> {
                start.await()
                runCatching { progressStore.setTaskCompleted(date, "race-rule:race-task", true) }.isSuccess
            }
            val close = pool.submit<DailyPlanV2ClosureSnapshot> {
                start.await()
                coordinator.close(date, "UTC", 4_100_000_000_300L)
            }
            start.countDown()
            val writeSucceeded = write.get()
            val snapshot = close.get()
            val taskProgress = org.json.JSONObject(snapshot.progressJson)
                .getJSONObject("dateProgress").getJSONArray("taskProgress")
            val archivedCompleted = if (taskProgress.length() == 0) false
                else taskProgress.getJSONObject(0).getBoolean("taskCompleted")
            assertEquals(writeSucceeded, archivedCompleted)
            assertTrue(runCatching {
                progressStore.setTaskCompleted(date, "race-rule:race-task", false)
            }.isFailure)
        } finally {
            pool.shutdownNow()
            listOf(closurePrefs, rulesPrefs, progressPrefs).forEach { it.edit().clear().commit() }
        }
    }

    @Test fun v1ClosedDateCannotBeReplacedByV2Archive() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.of(2099, 8, 21)
        val closurePrefs = context.getSharedPreferences("test_v2_v1_conflict_closure", Context.MODE_PRIVATE)
        val rulesPrefs = context.getSharedPreferences("test_v2_v1_conflict_rules", Context.MODE_PRIVATE)
        listOf(closurePrefs, rulesPrefs).forEach { it.edit().clear().commit() }
        val closureStore = DailyPlanClosureStore(context, closurePrefs)
        val legacySnapshot = DailyPlanClosureSnapshot(
            date = date, timezoneId = "UTC", closedAtEpochMillis = 4_100_000_000_400L,
            planJson = "[]", axisScores = emptyList(), overallScore = 0.0,
            recordedItemCount = 0, totalItemCount = 0
        )
        closureStore.close(legacySnapshot)
        val coordinator = DailyPlanV2ClosureCoordinator(
            context, ruleStore = DailyPlanRuleStore(context, rulesPrefs), closureStore = closureStore
        )
        assertTrue(runCatching { coordinator.close(date, "UTC", 4_100_000_000_500L) }.isFailure)
        assertEquals(legacySnapshot, closureStore.load(date))
        listOf(closurePrefs, rulesPrefs).forEach { it.edit().clear().commit() }
    }


    @Test fun prayerAxisScoringUsesTypedFardRawatibAdhanAndNightRecords() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.of(2099, 8, 19)
        val closurePrefs = context.getSharedPreferences("test_v2_prayer_score_closure", Context.MODE_PRIVATE)
        val rulesPrefs = context.getSharedPreferences("test_v2_prayer_score_rules", Context.MODE_PRIVATE)
        val prayerPrefs = context.getSharedPreferences("test_v2_prayer_score_progress", Context.MODE_PRIVATE)
        listOf(closurePrefs, rulesPrefs, prayerPrefs).forEach { it.edit().clear().commit() }
        val closureStore = DailyPlanClosureStore(context, closurePrefs)
        val ruleStore = DailyPlanRuleStore(context, rulesPrefs)
        val items = listOf(
            PlanItem("prayer-default-fard-fajr", PlanAxis.PRAYER, "الفجر"),
            PlanItem("prayer-default-fard-dhuhr", PlanAxis.PRAYER, "الظهر"),
            PlanItem("prayer-default-rawatib-before-fajr", PlanAxis.PRAYER, "سنة الفجر", target = 2),
            PlanItem("prayer-default-adhan-response-fajr", PlanAxis.PRAYER, "ترديد الأذان"),
            PlanItem("prayer-default-adhan-dua-fajr", PlanAxis.PRAYER, "دعاء الأذان"),
            PlanItem("prayer-default-post-adhkar-fajr", PlanAxis.PRAYER, "أذكار الصلاة"),
            PlanItem("prayer-default-qiyam", PlanAxis.PRAYER, "قيام الليل"),
            PlanItem("prayer-default-shaf-witr", PlanAxis.PRAYER, "الشفع والوتر")
        )
        ruleStore.save(
            DailyPlanRuleBundle(
                routines = listOf(
                    RoutineTemplateRule(
                        id = "prayer-default:test", revision = 1, placement = PlanPlacement.PRAYER,
                        items = items, activeFrom = date
                    )
                )
            )
        )
        val prayerStore = DailyPlanV2PrayerProgressStore(
            context, prayerPrefs, closureStore
        )
        val day = PrayerAccountabilityDay.empty(date).copy(
            prayers = PrayerAccountabilityDay.empty(date).prayers.map { record ->
                when (record.prayer) {
                    FardPrayer.FAJR -> record.copy(
                        outcome = PrayerOutcome.ON_TIME,
                        rawatibBeforeCompleted = 2,
                        adhanResponseCompleted = true,
                        duaAfterAdhanCompleted = true,
                        postPrayerAdhkarCompleted = true
                    )
                    FardPrayer.DHUHR -> record.copy(outcome = PrayerOutcome.MISSED)
                    else -> record
                }
            },
            night = NightPrayerRecord(date, shafAndWitrRakaat = 3, qiyamRakaat = 4)
        )
        prayerStore.save(day)
        val coordinator = DailyPlanV2ClosureCoordinator(
            context,
            ruleStore = ruleStore,
            closureStore = closureStore,
            prayerProgressStore = prayerStore
        )
        val closed = coordinator.close(date, "Africa/Cairo", 4_100_000_000_200L)
        val scores = org.json.JSONArray(closed.axisScoresJson)
        val prayerScore = (0 until scores.length()).map { scores.getJSONObject(it) }
            .single { it.getString("axis") == "PRAYER" }
        assertEquals(8, prayerScore.getInt("completedUnits"))
        assertEquals(9, prayerScore.getInt("targetUnits"))
        listOf(closurePrefs, rulesPrefs, prayerPrefs).forEach { it.edit().clear().commit() }
    }


    @Test fun typedPrayerLedgerRoundTripsAllFivePrayersAndNightFields() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val date = LocalDate.of(2099, 8, 18)
        val prefs = context.getSharedPreferences("test_v2_prayer_ledger_roundtrip", Context.MODE_PRIVATE)
        val closurePrefs = context.getSharedPreferences("test_v2_prayer_ledger_closures", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        closurePrefs.edit().clear().commit()
        val store = DailyPlanV2PrayerProgressStore(context, prefs, DailyPlanClosureStore(context, closurePrefs))
        val expected = PrayerAccountabilityDay.empty(date).copy(
            prayers = PrayerAccountabilityDay.empty(date).prayers.map { record ->
                if (record.prayer == FardPrayer.DHUHR) record.copy(
                    outcome = PrayerOutcome.MISSED,
                    missedReason = MissedPrayerReason.DELAY,
                    makeupCompleted = true,
                    rawatibBeforeCompleted = 4,
                    rawatibAfterCompleted = 2,
                    additionalNawafilRakaat = 6,
                    adhanResponseCompleted = true,
                    duaAfterAdhanCompleted = true,
                    postPrayerAdhkarCompleted = true
                ) else record
            },
            night = NightPrayerRecord(date, 5, 9)
        )
        store.save(expected)
        val actual = store.load(date)
        assertEquals(PrayerAccountabilityCanonical.serialize(expected), PrayerAccountabilityCanonical.serialize(actual))
        prefs.edit().clear().commit()
        closurePrefs.edit().clear().commit()
    }
}
