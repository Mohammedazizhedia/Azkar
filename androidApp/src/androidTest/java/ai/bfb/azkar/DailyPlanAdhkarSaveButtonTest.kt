package ai.bfb.azkar

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import ai.bfb.azkar.domain.content.BatchStatus
import ai.bfb.azkar.domain.content.ContentBatch
import ai.bfb.azkar.domain.content.ContentPackage
import ai.bfb.azkar.domain.content.ContentProvenance
import ai.bfb.azkar.domain.content.DhikrCollection
import ai.bfb.azkar.domain.content.DhikrContent
import ai.bfb.azkar.domain.content.DhikrPlacement
import ai.bfb.azkar.domain.content.ProvenanceKind
import ai.bfb.azkar.domain.content.RepetitionDefinition
import ai.bfb.azkar.domain.content.CountSelectionPolicy
import ai.bfb.azkar.domain.dailyplan.PlanPlacement
import ai.bfb.azkar.domain.dailyplan.PlanRecurrence
import ai.bfb.azkar.data.dailyplan.DailyPlanClosureStore
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleAuthoringRepository
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleDraft
import ai.bfb.azkar.data.dailyplan.DailyPlanRuleStore
import ai.bfb.azkar.data.dailyplan.AdhkarPlanItemFactory
import androidx.test.platform.app.InstrumentationRegistry
import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class DailyPlanAdhkarSaveButtonTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun tappingSaveCallsPersistenceCallbackWithSelectedDhikrAndSchedule() {
        val dhikr = DhikrContent(
            id = "v13:save-test",
            titleAr = "ذكر اختبار الحفظ",
            bodyAr = "نص ذكر للاختبار",
            provenance = ContentProvenance(
                kind = ProvenanceKind.EDITORIAL_SOURCE,
                batchId = "test-batch"
            )
        )
        val placement = DhikrPlacement(
            id = "placement-save-test",
            dhikrId = dhikr.id,
            collection = DhikrCollection.GENERAL,
            position = 1,
            repetition = RepetitionDefinition(
                defaultCount = 3,
                selectionPolicy = CountSelectionPolicy.FIXED
            ),
            sectionId = "test-group",
            sectionTitleAr = "مجموعة الاختبار"
        )
        val source = ContentPackage(
            schemaVersion = ContentPackage.CURRENT_SCHEMA_VERSION,
            contentVersion = "test",
            batch = ContentBatch(
                id = "test-batch",
                revision = 1,
                status = BatchStatus.APPROVED,
                sourceDescription = "Instrumentation test fixture"
            ),
            dhikr = listOf(dhikr),
            placements = listOf(placement)
        )
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val rulePreferences = context.getSharedPreferences("daily_plan_save_button_test_rules", Context.MODE_PRIVATE)
        val closurePreferences = context.getSharedPreferences("daily_plan_save_button_test_closures", Context.MODE_PRIVATE)
        rulePreferences.edit().clear().commit()
        closurePreferences.edit().clear().commit()
        val ruleStore = DailyPlanRuleStore(context, rulePreferences)
        val authoringRepository = DailyPlanRuleAuthoringRepository(
            ruleStore,
            DailyPlanClosureStore(context, closurePreferences)
        )

        composeRule.setContent {
            MaterialTheme {
                DailyPlanAdhkarRuleEditorDialog(
                    activeDate = LocalDate.of(2026, 12, 30),
                    sourcePackage = source,
                    initialRoutine = true,
                    initialSelection = listOf(SelectedAdhkarPlacement(dhikr, placement, null)),
                    initialScheduledAt = "07:30",
                    onDismiss = {},
                    onSave = { selections, _, _, _, planPlacement, scheduledAt, recurrence, activeUntil, _ ->
                        val selection = selections.single()
                        val item = AdhkarPlanItemFactory.fromCanonical(
                            content = selection.content,
                            placement = selection.placement,
                            planItemId = "test-plan-item",
                            targetCountOverride = 3,
                            adhkarGroupId = "test-group",
                            adhkarProgressContextId = "test-group"
                        ).copy(scheduledAt = scheduledAt, adhkarGroupName = "مجموعة اختبار")
                        authoringRepository.addRules(
                            LocalDate.of(2026, 12, 30),
                            listOf(
                                DailyPlanRuleDraft(
                                    ruleId = "test-plan-rule",
                                    placement = planPlacement,
                                    item = item,
                                    recurrence = recurrence,
                                    activeUntil = activeUntil
                                )
                            )
                        )
                        null
                    }
                )
            }
        }

        composeRule.onNodeWithText("حفظ التعديل").performClick()
        composeRule.runOnIdle {
            val savedRule = ruleStore.load().routines.single()
            val savedItem = savedRule.items.single()
            assertEquals("test-plan-rule", savedRule.id)
            assertEquals(dhikr.id, savedItem.canonicalContentId)
            assertEquals("07:30", savedItem.scheduledAt)
            assertEquals("test-group", savedItem.adhkarGroupId)
            assertEquals(0, savedItem.completed)
            assertEquals(PlanPlacement.MORNING, savedRule.placement)
            assertEquals(PlanRecurrence.Daily, savedRule.recurrence)
        }
    }
}
