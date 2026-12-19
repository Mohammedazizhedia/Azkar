package ai.bfb.azkar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureSnapshot
import ai.bfb.azkar.data.dailyplan.DailyPlanMigrationDryRun
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanMigrationDryRunTest {
    @Test fun dryRunMapsLegacyTasksAndQuranProgressWithoutChangingSourcePreferences() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_daily_plan_migration_source", Context.MODE_PRIVATE)
        val date = LocalDate.of(2098, 8, 9)
        val plan = """[{"id":"morning","kind":"MORNING","title":"أذكار الصباح","detail":"","target":2,"completed":false,"dhikrIds":["a","b"],"completedDhikrIds":["a"],"scheduledTime":"06:00","reminderMinutes":5}]"""
        val quran = """{"quran-1":{"first":10,"last":12,"visited":[10,12]}}"""
        val oldPlan = prefs.getString(date.toString(), null)
        val oldQuran = prefs.getString("quran_progress_$date", null)
        try {
            prefs.edit().putString(date.toString(), plan).putString("quran_progress_$date", quran).commit()
            val dryRun = DailyPlanMigrationDryRun(
                context, prefs, DailyPlanClosureStore(context,
                    context.getSharedPreferences("test_daily_plan_migration_closures", Context.MODE_PRIVATE))
            )
            val first = dryRun.run()
            val diagnostic = first.dates.single()
            assertEquals(1, first.totalLegacyTasks)
            assertEquals(1, first.totalMappedTasks)
            assertEquals(1, first.totalMappedTaskProgress)
            assertEquals(1, diagnostic.mappedTaskProgressCount)
            assertEquals(1, diagnostic.quranProgressCount)
            assertTrue(diagnostic.isLosslesslyMappable)
            assertFalse(diagnostic.isClosed)
            assertEquals(diagnostic.sourceSha256, dryRun.run().dates.single().sourceSha256)
            assertEquals(plan, prefs.getString(date.toString(), null))
            assertEquals(quran, prefs.getString("quran_progress_$date", null))
        } finally {
            restore(prefs, date.toString(), oldPlan)
            restore(prefs, "quran_progress_$date", oldQuran)
        }
    }

    @Test fun lossyLegacyTaskNormalizationIsRejectedByDryRun() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_daily_plan_migration_lossy_fields", Context.MODE_PRIVATE)
        val date = LocalDate.of(2098, 8, 12)
        val original = prefs.getString(date.toString(), null)
        val invalidPlans = listOf(
            """[{"id":"duplicate-members","kind":"MORNING","title":"ذكر","target":1,"dhikrIds":["a","a"]}]""",
            """[{"id":"zero-target","kind":"QURAN_SURAH","title":"سورة","target":0}]""",
            """[{"id":"high-reminder","kind":"QURAN_SURAH","title":"سورة","target":1,"reminderMinutes":90}]""",
            """[{"id":"bad-offset","kind":"QURAN_SURAH","title":"سورة","target":1,"scheduleDayOffset":2}]""",
            """[{"id":"bad-time","kind":"QURAN_SURAH","title":"سورة","target":1,"scheduledTime":"99:99"}]""",
            """[{"id":"duplicate-completed","kind":"MORNING","title":"ذكر","target":1,"dhikrIds":["a"],"completedDhikrIds":["a","a"]}]"""
        )
        try {
            invalidPlans.forEach { payload ->
                prefs.edit().putString(date.toString(), payload).commit()
                val diagnostic = DailyPlanMigrationDryRun(context, prefs).run().dates.single()
                assertEquals(1, diagnostic.legacyTaskCount)
                assertEquals(0, diagnostic.mappedTaskCount)
                assertFalse(diagnostic.isLosslesslyMappable)
                assertTrue(diagnostic.errors.isNotEmpty())
                assertEquals(payload, prefs.getString(date.toString(), null))
            }
        } finally {
            restore(prefs, date.toString(), original)
        }
    }


    @Test fun completedDhikrOutsideTaskMembershipIsRejectedByDryRun() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_daily_plan_migration_invalid_completed_membership", Context.MODE_PRIVATE)
        val date = LocalDate.of(2098, 8, 16)
        val plan = """[{"id":"group-task","kind":"COLLECTION","title":"مجموعة","target":2,"dhikrIds":["member-a","member-b"],"completedDhikrIds":["not-a-member"]}]"""
        val original = prefs.getString(date.toString(), null)
        try {
            prefs.edit().putString(date.toString(), plan).commit()
            val diagnostic = DailyPlanMigrationDryRun(context, prefs).run().dates.single()
            assertEquals(1, diagnostic.legacyTaskCount)
            assertEquals(0, diagnostic.mappedTaskCount)
            assertEquals(0, diagnostic.mappedTaskProgressCount)
            assertFalse(diagnostic.isLosslesslyMappable)
            assertTrue(diagnostic.errors.any { it.contains("Completed Dhikr IDs must belong") })
            assertEquals(plan, prefs.getString(date.toString(), null))
        } finally {
            restore(prefs, date.toString(), original)
        }
    }

    @Test fun unknownTaskKindIsReportedAndDoesNotBecomeMappable() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_daily_plan_migration_unknown", Context.MODE_PRIVATE)
        val date = LocalDate.of(2098, 8, 10)
        val plan = """[{"id":"unknown","kind":"UNKNOWN_KIND","title":"مهمة","target":1}]"""
        val old = prefs.getString(date.toString(), null)
        try {
            prefs.edit().putString(date.toString(), plan).commit()
            val report = DailyPlanMigrationDryRun(context, prefs).run()
            val diagnostic = report.dates.single()
            assertEquals(1, diagnostic.legacyTaskCount)
            assertEquals(0, diagnostic.mappedTaskCount)
            assertFalse(diagnostic.isLosslesslyMappable)
            assertTrue(diagnostic.errors.isNotEmpty())
            assertEquals(plan, prefs.getString(date.toString(), null))
        } finally {
            restore(prefs, date.toString(), old)
        }
    }


    @Test fun invalidQuranRangesAreReportedWithoutCountingProgressAsMigratable() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_daily_plan_migration_invalid_quran", Context.MODE_PRIVATE)
        val date = LocalDate.of(2098, 8, 11)
        val key = "quran_progress_$date"
        val original = prefs.getString(key, null)
        val invalidPayloads = listOf(
            """{"bad-first":{"first":0,"last":2,"visited":[1]}}""",
            """{"reversed":{"first":12,"last":10,"visited":[]}}""",
            """{"outside":{"first":10,"last":12,"visited":[9]}}""",
            """{"outside-end":{"first":10,"last":12,"visited":[13]}}""",
            """{"duplicate-page":{"first":10,"last":12,"visited":[10,10]}}"""
        )
        try {
            invalidPayloads.forEach { payload ->
                prefs.edit().putString(key, payload).commit()
                val report = DailyPlanMigrationDryRun(context, prefs).run()
                val diagnostic = report.dates.single()
                assertEquals(0, diagnostic.quranProgressCount)
                assertFalse(diagnostic.isLosslesslyMappable)
                assertTrue(diagnostic.errors.any { it.startsWith("quran[") })
                assertEquals(payload, prefs.getString(key, null))
            }
        } finally {
            restore(prefs, key, original)
        }
    }


    @Test fun duplicateTaskIdsAreReportedAsNonMigratable() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("test_daily_plan_migration_duplicate_ids", Context.MODE_PRIVATE)
        val date = LocalDate.of(2098, 8, 12)
        val plan = """[{"id":"same","kind":"QURAN_PAGES","title":"ورد أول","target":1},{"id":"same","kind":"QURAN_JUZ","title":"ورد ثان","target":1}]"""
        val original = prefs.getString(date.toString(), null)
        try {
            prefs.edit().putString(date.toString(), plan).commit()
            val report = DailyPlanMigrationDryRun(context, prefs).run()
            val diagnostic = report.dates.single()
            assertEquals(2, diagnostic.legacyTaskCount)
            assertEquals(1, diagnostic.mappedTaskCount)
            assertFalse(diagnostic.isLosslesslyMappable)
            assertTrue(diagnostic.errors.any { it.contains("Duplicate legacy task ID") })
            assertEquals(plan, prefs.getString(date.toString(), null))
        } finally {
            restore(prefs, date.toString(), original)
        }
    }


    @Test fun dryRunFingerprintsPrayerRecordsAndRecognizesImmutableClosureSnapshot() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val legacy = context.getSharedPreferences("test_daily_plan_migration_prayer_legacy", Context.MODE_PRIVATE)
        val prayer = context.getSharedPreferences("azkar_prayer_accountability_v1", Context.MODE_PRIVATE)
        val closures = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2098, 8, 13)
        val prayerKey = "day_$date"
        val closureKey = "closed_$date"
        val oldPrayer = prayer.getString(prayerKey, null)
        val oldClosure = closures.getString(closureKey, null)
        try {
            ai.bfb.azkar.data.prayer.SharedPreferencesPrayerAccountabilityRepository(context, prayer)
                .saveDay(ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay.empty(date))
            val emptyPrayerDay = ai.bfb.azkar.domain.prayer.PrayerAccountabilityDay.empty(date)
            val frozenPrayerRecords = org.json.JSONArray().apply {
                emptyPrayerDay.prayers.forEach { record ->
                    put(org.json.JSONObject()
                        .put("prayer", record.prayer.name)
                        .put("outcome", record.outcome.name)
                        .put("missedReason", org.json.JSONObject.NULL)
                        .put("makeupCompleted", record.makeupCompleted)
                        .put("rawatibBeforeCompleted", record.rawatibBeforeCompleted)
                        .put("rawatibAfterCompleted", record.rawatibAfterCompleted)
                        .put("additionalNawafilRakaat", record.additionalNawafilRakaat)
                        .put("adhanResponseCompleted", record.adhanResponseCompleted)
                        .put("duaAfterAdhanCompleted", record.duaAfterAdhanCompleted)
                        .put("firstJamaahCompleted", record.firstJamaahCompleted)
                        .put("postPrayerAdhkarCompleted", record.postPrayerAdhkarCompleted))
                }
            }
            val frozenProgress = org.json.JSONObject()
                .put("date", date.toString())
                .put("items", org.json.JSONArray())
                .put("dhikrCounters", org.json.JSONArray())
                .put("quranPageProgress", org.json.JSONArray())
                .put("implicitPrayerProgress", org.json.JSONArray())
                .put("prayerDay", org.json.JSONObject()
                    .put("date", date.toString())
                    .put("prayers", frozenPrayerRecords)
                    .put("night", org.json.JSONObject()
                        .put("shafAndWitrRakaat", 0)
                        .put("qiyamRakaat", 0)))
            val snapshot = DailyPlanClosureSnapshot(
                date = date,
                timezoneId = "Africa/Cairo",
                closedAtEpochMillis = 1_797_000_000_003,
                planJson = "[]",
                axisScores = emptyList(),
                overallScore = 0.0,
                recordedItemCount = 0,
                totalItemCount = 0,
                progressSnapshotJson = frozenProgress.toString()
            )
            DailyPlanClosureStore(context, closures).close(snapshot)

            val dryRun = DailyPlanMigrationDryRun(
                context = context,
                legacyPreferences = legacy,
                closureStore = DailyPlanClosureStore(context, closures),
                prayerPreferences = prayer,
                closurePreferences = closures
            )
            val report = dryRun.run()
            val diagnostic = report.dates.single()
            assertEquals(date, diagnostic.date)
            assertEquals(5, diagnostic.prayerRecordCount)
            assertTrue(diagnostic.hasClosureSnapshot)
            assertTrue(diagnostic.isClosed)
            assertTrue(diagnostic.isLosslesslyMappable)
            val firstHash = diagnostic.sourceSha256
            assertEquals(firstHash, dryRun.run().dates.single().sourceSha256)

            val changedPrayerDay = emptyPrayerDay.replace(
                emptyPrayerDay.record(ai.bfb.azkar.domain.prayer.FardPrayer.FAJR).copy(
                    outcome = ai.bfb.azkar.domain.prayer.PrayerOutcome.ON_TIME
                )
            )
            ai.bfb.azkar.data.prayer.SharedPreferencesPrayerAccountabilityRepository(context, prayer)
                .saveDay(changedPrayerDay)
            val drifted = dryRun.run().dates.single()
            assertFalse(drifted.isLosslesslyMappable)
            assertTrue(drifted.errors.any { it.contains("Frozen prayer record differs") })
            assertTrue(firstHash != drifted.sourceSha256)
        } finally {
            restore(prayer, prayerKey, oldPrayer)
            restore(closures, closureKey, oldClosure)
        }
    }

    @Test fun dryRunRejectsFrozenDhikrIdentityOutsideArchivedGroupMembership() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val legacy = context.getSharedPreferences("test_daily_plan_migration_dhikr_membership", Context.MODE_PRIVATE)
        val closures = context.getSharedPreferences("test_daily_plan_migration_dhikr_membership_closures", Context.MODE_PRIVATE)
        val date = LocalDate.of(2098, 8, 15)
        val closureKey = "closed_$date"
        val plan = """[{"id":"group-task","kind":"COLLECTION","title":"مجموعة","detail":"","target":2,"completed":false,"dhikrIds":["member-a","member-b"],"completedDhikrIds":["member-a"]}]"""
        val oldPlan = legacy.getString(date.toString(), null)
        val oldClosure = closures.getString(closureKey, null)
        try {
            legacy.edit().putString(date.toString(), plan).commit()
            val frozenProgress = org.json.JSONObject()
                .put("date", date.toString())
                .put("items", org.json.JSONArray().put(org.json.JSONObject()
                    .put("taskId", "group-task")
                    .put("axis", "ADHKAR")
                    .put("targetUnits", 1000)
                    .put("completedUnits", 0)
                    .put("progress", 0.0)
                    .put("canonicalContentId", org.json.JSONObject.NULL)))
                .put("dhikrCounters", org.json.JSONArray().put(org.json.JSONObject()
                    .put("contentId", "not-a-member")
                    .put("count", 1)
                    .put("target", 2)))
                .put("quranPageProgress", org.json.JSONArray())
                .put("implicitPrayerProgress", org.json.JSONArray())
                .put("prayerDay", org.json.JSONObject.NULL)
            val snapshot = DailyPlanClosureSnapshot(
                date = date,
                timezoneId = "Africa/Cairo",
                closedAtEpochMillis = 1_797_000_000_015,
                planJson = plan,
                axisScores = emptyList(),
                overallScore = 0.0,
                recordedItemCount = 0,
                totalItemCount = 1,
                progressSnapshotJson = frozenProgress.toString()
            )
            DailyPlanClosureStore(context, closures).close(snapshot)

            val diagnostic = DailyPlanMigrationDryRun(
                context = context,
                legacyPreferences = legacy,
                closureStore = DailyPlanClosureStore(context, closures),
                prayerPreferences = context.getSharedPreferences("test_daily_plan_migration_dhikr_prayer", Context.MODE_PRIVATE),
                closurePreferences = closures
            ).run().dates.single()

            assertFalse(diagnostic.isLosslesslyMappable)
            assertTrue(diagnostic.errors.any { it.contains("Frozen Dhikr identities differ") })
            assertEquals(plan, legacy.getString(date.toString(), null))
            assertEquals(snapshot.progressSnapshotJson, DailyPlanClosureStore(context, closures)
                .load(date)?.progressSnapshotJson)
        } finally {
            restore(legacy, date.toString(), oldPlan)
            restore(closures, closureKey, oldClosure)
        }
    }

    @Test fun malformedPrayerAndClosureSourcesFailClosedWithoutBeingOverwritten() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val legacy = context.getSharedPreferences("test_daily_plan_migration_corrupt_sources", Context.MODE_PRIVATE)
        val prayer = context.getSharedPreferences("azkar_prayer_accountability_v1", Context.MODE_PRIVATE)
        val closures = context.getSharedPreferences("azkar_daily_plan_closures_v1", Context.MODE_PRIVATE)
        val date = LocalDate.of(2098, 8, 14)
        val prayerKey = "day_$date"
        val closureKey = "closed_$date"
        val badPrayer = "{not-json"
        val badClosure = "{not-json"
        val oldPrayer = prayer.getString(prayerKey, null)
        val oldClosure = closures.getString(closureKey, null)
        try {
            prayer.edit().putString(prayerKey, badPrayer).commit()
            closures.edit().putString(closureKey, badClosure).commit()
            val report = DailyPlanMigrationDryRun(
                context = context,
                legacyPreferences = legacy,
                closureStore = DailyPlanClosureStore(context, closures),
                prayerPreferences = prayer,
                closurePreferences = closures
            ).run()
            val diagnostic = report.dates.single()
            assertFalse(diagnostic.isLosslesslyMappable)
            assertTrue(diagnostic.isClosed)
            assertTrue(diagnostic.errors.any { it.startsWith("prayer:") })
            assertTrue(diagnostic.errors.any { it.startsWith("closure:") })
            assertEquals(badPrayer, prayer.getString(prayerKey, null))
            assertEquals(badClosure, closures.getString(closureKey, null))
        } finally {
            restore(prayer, prayerKey, oldPrayer)
            restore(closures, closureKey, oldClosure)
        }
    }

    private fun restore(prefs: android.content.SharedPreferences, key: String, value: String?) {
        val editor = prefs.edit()
        if (value == null) editor.remove(key) else editor.putString(key, value)
        editor.commit()
    }
}
