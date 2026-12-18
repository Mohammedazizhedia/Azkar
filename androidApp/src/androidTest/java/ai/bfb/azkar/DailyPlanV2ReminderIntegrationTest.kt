package ai.bfb.azkar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.data.dailyplan.DailyPlanDateProgressStore
import ai.bfb.azkar.data.dailyplan.DailyPlanDhikrProgressStore
import ai.bfb.azkar.domain.dailyplan.PlanAxis
import ai.bfb.azkar.domain.dailyplan.PlanItem
import ai.bfb.azkar.domain.dailyplan.PlanPlacement
import ai.bfb.azkar.domain.dailyplan.PlanRuleOrigin
import ai.bfb.azkar.domain.dailyplan.ProjectedPlanItem
import ai.bfb.azkar.domain.dailyplan.QuranPlanTarget
import ai.bfb.azkar.domain.dailyplan.QuranPlanTargetKind
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyPlanV2ReminderIntegrationTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()

    @Test fun adhkarReminderStopsAfterCanonicalDhikrTargetIsReached() {
        val date = LocalDate.of(2198, 3, 11)
        val closure = isolatedClosure(date)
        val dateProgress = DailyPlanDateProgressStore(
            context, context.getSharedPreferences("v2_reminder_date_$date", Context.MODE_PRIVATE), closure
        )
        val dhikrProgress = DailyPlanDhikrProgressStore(
            context, context.getSharedPreferences("v2_reminder_dhikr_$date", Context.MODE_PRIVATE), closure
        )
        val projected = ProjectedPlanItem(
            projectionId = "adhkar-rule:item",
            item = PlanItem("dhikr-item", PlanAxis.ADHKAR, "ذكر", canonicalContentId = "v11:dhikr:1", target = 3),
            placement = PlanPlacement.MORNING,
            origin = PlanRuleOrigin.ROUTINE,
            sourceRuleId = "adhkar-rule"
        )
        try {
            assertFalse(DailyPlanAlarmScheduler.isV2ReminderItemCompleted(date, projected, dateProgress, dhikrProgress))
            repeat(3) { index ->
                dhikrProgress.apply(
                    date, "v11:dhikr:1", "event-$index",
                    DailyPlanDhikrProgressStore.Action.INCREMENT
                )
            }
            assertTrue(DailyPlanAlarmScheduler.isV2ReminderItemCompleted(date, projected, dateProgress, dhikrProgress))
        } finally {
            context.getSharedPreferences("v2_reminder_date_$date", Context.MODE_PRIVATE).edit().clear().commit()
            context.getSharedPreferences("v2_reminder_dhikr_$date", Context.MODE_PRIVATE).edit().clear().commit()
        }
    }

    @Test fun adhkarMemberCheckboxStopsReminderForTheProjectedItem() {
        val date = LocalDate.of(2198, 3, 14)
        val closure = isolatedClosure(date)
        val dateProgress = DailyPlanDateProgressStore(
            context, context.getSharedPreferences("v2_reminder_member_$date", Context.MODE_PRIVATE), closure
        )
        val dhikrProgress = DailyPlanDhikrProgressStore(
            context, context.getSharedPreferences("v2_reminder_member_dhikr_$date", Context.MODE_PRIVATE), closure
        )
        val projected = ProjectedPlanItem(
            projectionId = "adhkar-group:item",
            item = PlanItem(
                "dhikr-group", PlanAxis.ADHKAR, "مجموعة أذكار", target = 1,
                legacyPayload = ai.bfb.azkar.domain.dailyplan.LegacyDailyPlanTaskPayload(
                    legacyKind = "COLLECTION", detail = "مجموعة", dhikrIds = listOf("d1", "d2")
                )
            ),
            placement = PlanPlacement.MORNING,
            origin = PlanRuleOrigin.ROUTINE,
            sourceRuleId = "adhkar-group"
        )
        try {
            assertFalse(DailyPlanAlarmScheduler.isV2ReminderItemCompleted(date, projected, dateProgress, dhikrProgress))
            dateProgress.setDhikrMemberCompleted(date, projected.projectionId, "d1", true)
            assertFalse(DailyPlanAlarmScheduler.isV2ReminderItemCompleted(date, projected, dateProgress, dhikrProgress))
            dateProgress.setDhikrMemberCompleted(date, projected.projectionId, "d2", true)
            assertTrue(DailyPlanAlarmScheduler.isV2ReminderItemCompleted(date, projected, dateProgress, dhikrProgress))
        } finally {
            context.getSharedPreferences("v2_reminder_member_$date", Context.MODE_PRIVATE).edit().clear().commit()
            context.getSharedPreferences("v2_reminder_member_dhikr_$date", Context.MODE_PRIVATE).edit().clear().commit()
        }
    }

    @Test fun quranReminderStopsOnlyAfterProjectedPageRangeIsComplete() {
        val date = LocalDate.of(2198, 3, 12)
        val closure = isolatedClosure(date)
        val dateProgress = DailyPlanDateProgressStore(
            context, context.getSharedPreferences("v2_reminder_quran_$date", Context.MODE_PRIVATE), closure
        )
        val dhikrProgress = DailyPlanDhikrProgressStore(
            context, context.getSharedPreferences("v2_reminder_quran_dhikr_$date", Context.MODE_PRIVATE), closure
        )
        val projected = ProjectedPlanItem(
            projectionId = "quran-rule:item",
            item = PlanItem(
                "quran-item", PlanAxis.QURAN, "ورد قرآني",
                quranTarget = QuranPlanTarget(QuranPlanTargetKind.PAGES, "10-11")
            ),
            placement = PlanPlacement.QURAN,
            origin = PlanRuleOrigin.ROUTINE,
            sourceRuleId = "quran-rule"
        )
        try {
            assertFalse(DailyPlanAlarmScheduler.isV2ReminderItemCompleted(date, projected, dateProgress, dhikrProgress))
            dateProgress.recordProjectedQuranPage(date, projected.projectionId, projected.item.id, 10, 10, 11)
            assertFalse(DailyPlanAlarmScheduler.isV2ReminderItemCompleted(date, projected, dateProgress, dhikrProgress))
            dateProgress.recordProjectedQuranPage(date, projected.projectionId, projected.item.id, 11, 10, 11)
            assertTrue(DailyPlanAlarmScheduler.isV2ReminderItemCompleted(date, projected, dateProgress, dhikrProgress))
        } finally {
            context.getSharedPreferences("v2_reminder_quran_$date", Context.MODE_PRIVATE).edit().clear().commit()
            context.getSharedPreferences("v2_reminder_quran_dhikr_$date", Context.MODE_PRIVATE).edit().clear().commit()
        }
    }

    @Test fun prayerReminderStopsWhenV2TaskProgressIsComplete() {
        val date = LocalDate.of(2198, 3, 13)
        val closure = isolatedClosure(date)
        val dateProgress = DailyPlanDateProgressStore(
            context, context.getSharedPreferences("v2_reminder_prayer_$date", Context.MODE_PRIVATE), closure
        )
        val dhikrProgress = DailyPlanDhikrProgressStore(
            context, context.getSharedPreferences("v2_reminder_prayer_dhikr_$date", Context.MODE_PRIVATE), closure
        )
        val projected = ProjectedPlanItem(
            projectionId = "prayer-rule:item",
            item = PlanItem("prayer-item", PlanAxis.PRAYER, "قيام الليل", target = 4),
            placement = PlanPlacement.PRAYER,
            origin = PlanRuleOrigin.ROUTINE,
            sourceRuleId = "prayer-rule"
        )
        try {
            assertFalse(DailyPlanAlarmScheduler.isV2ReminderItemCompleted(date, projected, dateProgress, dhikrProgress))
            dateProgress.setTaskProgress(date, projected.projectionId, completedUnits = 4, targetUnits = 4)
            assertTrue(DailyPlanAlarmScheduler.isV2ReminderItemCompleted(date, projected, dateProgress, dhikrProgress))
        } finally {
            context.getSharedPreferences("v2_reminder_prayer_$date", Context.MODE_PRIVATE).edit().clear().commit()
            context.getSharedPreferences("v2_reminder_prayer_dhikr_$date", Context.MODE_PRIVATE).edit().clear().commit()
        }
    }

    private fun isolatedClosure(date: LocalDate): DailyPlanClosureStore =
        DailyPlanClosureStore(
            context,
            context.getSharedPreferences("v2_reminder_closure_$date", Context.MODE_PRIVATE)
        )
}
