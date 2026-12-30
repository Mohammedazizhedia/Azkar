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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
        val persistedPlanItems = mutableListOf<SelectedAdhkarPlacement>()
        var persistedSchedule: Triple<PlanPlacement, String?, PlanRecurrence?>? = null

        composeRule.setContent {
            MaterialTheme {
                DailyPlanAdhkarRuleEditorDialog(
                    activeDate = LocalDate.of(2026, 12, 30),
                    sourcePackage = source,
                    initialRoutine = true,
                    initialSelection = listOf(SelectedAdhkarPlacement(dhikr, placement, null)),
                    initialScheduledAt = "07:30",
                    onDismiss = {},
                    onSave = { selections, _, _, _, planPlacement, scheduledAt, recurrence, _, _ ->
                        persistedPlanItems.clear()
                        persistedPlanItems.addAll(selections)
                        persistedSchedule = Triple(planPlacement, scheduledAt, recurrence)
                        null
                    }
                )
            }
        }

        composeRule.onNodeWithText("حفظ التعديل").performClick()
        composeRule.runOnIdle {
            assertEquals(listOf(dhikr.id), persistedPlanItems.map { it.content.id })
            assertNotNull(persistedSchedule)
            assertEquals(PlanPlacement.MORNING, persistedSchedule?.first)
            assertEquals("07:30", persistedSchedule?.second)
            assertEquals(PlanRecurrence.Daily, persistedSchedule?.third)
        }
    }
}
