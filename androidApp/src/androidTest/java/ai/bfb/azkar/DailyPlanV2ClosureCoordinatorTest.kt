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
        dateProgress.setTaskProgress(date, "prayer-item", 1, 2)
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

        val achievement = DailyPlanV2AchievementRepository(closureStore, coordinator, archiveStore)
            .aggregate(AchievementPeriod.DAY, date, "UTC")
        assertEquals(1, achievement.closedDays)
        assertEquals(3, achievement.totalItems)
        assertFalse(achievement.overallScore.isNaN())

        assertTrue(runCatching {
            dateProgress.setTaskCompleted(date, "prayer-item", false)
        }.isFailure)
        assertTrue(runCatching {
            dhikrProgress.apply(date, "canonical-dhikr", "event-2", DailyPlanDhikrProgressStore.Action.INCREMENT)
        }.isFailure)
        assertTrue(runCatching {
            prayerProgress.save(PrayerAccountabilityDay.empty(date))
        }.isFailure)

        listOf(closurePrefs, rulesPrefs, datePrefs, dhikrPrefs, prayerPrefs).forEach { it.edit().clear().commit() }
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
                if (record.prayer == FardPrayer.FAJR) record.copy(
                    outcome = PrayerOutcome.ON_TIME,
                    rawatibBeforeCompleted = 2,
                    adhanResponseCompleted = true,
                    duaAfterAdhanCompleted = true,
                    postPrayerAdhkarCompleted = true
                ) else record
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
        assertEquals(7, prayerScore.getInt("completedUnits"))
        assertEquals(7, prayerScore.getInt("targetUnits"))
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
