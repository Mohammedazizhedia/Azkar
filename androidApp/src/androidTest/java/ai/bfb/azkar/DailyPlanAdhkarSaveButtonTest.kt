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
import ai.bfb.azkar.data.groups.SharedPreferencesUserDhikrGroupRepository
import ai.bfb.azkar.domain.groups.UserDhikrGroupManagementController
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
    @Test
    fun savedUserGroupCanBeSelectedAndLinkedFromDailyPlanDialog() {
        val dhikr = DhikrContent(
            id = "v13:group-link-test",
            titleAr = "ذكر اختبار ربط المجموعة",
            bodyAr = "نص ذكر لاختبار ربط المجموعة",
            provenance = ContentProvenance(
                kind = ProvenanceKind.EDITORIAL_SOURCE,
                batchId = "group-link-test"
            )
        )
        val placement = DhikrPlacement(
            id = "placement-group-link-test",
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
                id = "group-link-test",
                revision = 1,
                status = BatchStatus.APPROVED,
                sourceDescription = "Saved group link instrumentation fixture"
            ),
            dhikr = listOf(dhikr),
            placements = listOf(placement)
        )
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val groupPreferences = context.getSharedPreferences(
            SharedPreferencesUserDhikrGroupRepository.PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )
        groupPreferences.edit().clear().commit()
        val groupController = UserDhikrGroupManagementController(
            SharedPreferencesUserDhikrGroupRepository(context)
        )
        groupController.saveGroup(
            groupId = null,
            newGroupId = "daily-plan-link-test-group",
            name = "مجموعة محفوظة للاختبار",
            description = "",
            colorHex = "#2F8F78",
            orderedDhikrIds = listOf(dhikr.id),
            directDhikrIds = listOf(dhikr.id),
            sourceSelections = emptyList(),
            nowEpochMillis = 1L
        )
        val rulePreferences = context.getSharedPreferences("daily_plan_saved_group_link_test_rules", Context.MODE_PRIVATE)
        val closurePreferences = context.getSharedPreferences("daily_plan_saved_group_link_test_closures", Context.MODE_PRIVATE)
        rulePreferences.edit().clear().commit()
        closurePreferences.edit().clear().commit()
        val ruleStore = DailyPlanRuleStore(context, rulePreferences)
        val authoringRepository = DailyPlanRuleAuthoringRepository(
            ruleStore,
            DailyPlanClosureStore(context, closurePreferences)
        )

        var linkedGroupId: String? = null
        var linkedCanonicalIds: List<String> = emptyList()
        composeRule.setContent {
            MaterialTheme {
                DailyPlanAdhkarRuleEditorDialog(
                    activeDate = LocalDate.of(2026, 12, 30),
                    sourcePackage = source,
                    initialRoutine = true,
                    initialScheduledAt = "07:30",
                    selectionSession = 41,
                    onDismiss = {},
                    onSave = { selections, _, _, _, planPlacement, scheduledAt, recurrence, activeUntil, selectedGroupId ->
                        linkedGroupId = selectedGroupId
                        linkedCanonicalIds = selections.map { it.content.id }
                        val savedGroup = groupController.load().groups.single { it.id == selectedGroupId }
                        val drafts = selections.mapIndexed { index, selection ->
                            val item = AdhkarPlanItemFactory.fromCanonical(
                                content = selection.content,
                                placement = selection.placement,
                                planItemId = "saved-group-link-item-$index",
                                targetCountOverride = 3,
                                adhkarGroupId = selectedGroupId,
                                adhkarProgressContextId = selectedGroupId
                            ).copy(
                                scheduledAt = scheduledAt,
                                adhkarGroupName = savedGroup.name
                            )
                            DailyPlanRuleDraft(
                                ruleId = "saved-group-link-rule-$index",
                                placement = planPlacement,
                                item = item,
                                recurrence = recurrence,
                                activeUntil = activeUntil
                            )
                        }
                        authoringRepository.addRulesAndVerify(LocalDate.of(2026, 12, 30), drafts)
                        null
                    }
                )
            }
        }

        composeRule.onNodeWithText("أو اربط مجموعة محفوظة بالخطة").performClick()
        composeRule.onNodeWithText("مجموعة محفوظة للاختبار").performClick()
        composeRule.onNodeWithText("ربط المجموعة بالخطة").performClick()

        composeRule.runOnIdle {
            assertEquals("daily-plan-link-test-group", linkedGroupId)
            assertEquals(listOf(dhikr.id), linkedCanonicalIds)
            val savedRule = ruleStore.load().routines.single()
            val savedItem = savedRule.items.single()
            assertEquals("daily-plan-link-test-group", savedItem.adhkarGroupId)
            assertEquals("مجموعة محفوظة للاختبار", savedItem.adhkarGroupName)
            assertEquals(dhikr.id, savedItem.canonicalContentId)
            assertEquals("07:30", savedItem.scheduledAt)
            assertEquals(PlanPlacement.MORNING, savedRule.placement)
            assertEquals(PlanRecurrence.Daily, savedRule.recurrence)
        }
        rulePreferences.edit().clear().commit()
        closurePreferences.edit().clear().commit()
        groupPreferences.edit().clear().commit()
    }


    @Test
    fun existingV13SourceGroupCanBeSelectedAndSentToDailyPlanLinkAction() {
        val dhikr = DhikrContent(
            id = "v13:source-group-link-test",
            titleAr = "ذكر اختبار مجموعة المصدر",
            bodyAr = "نص ذكر لاختبار مجموعة المصدر",
            provenance = ContentProvenance(
                kind = ProvenanceKind.EDITORIAL_SOURCE,
                batchId = "source-group-link-test"
            )
        )
        val placement = DhikrPlacement(
            id = "placement-source-group-link-test",
            dhikrId = dhikr.id,
            collection = DhikrCollection.GENERAL,
            position = 1,
            repetition = RepetitionDefinition(
                defaultCount = 3,
                selectionPolicy = CountSelectionPolicy.FIXED
            ),
            sectionId = "source-group-link-test",
            sectionTitleAr = "مجموعة مصدر V13 للاختبار"
        )
        val source = ContentPackage(
            schemaVersion = ContentPackage.CURRENT_SCHEMA_VERSION,
            contentVersion = "test",
            batch = ContentBatch(
                id = "source-group-link-test",
                revision = 1,
                status = BatchStatus.APPROVED,
                sourceDescription = "V13 source group linking fixture"
            ),
            dhikr = listOf(dhikr),
            placements = listOf(placement)
        )
        var savedName: String? = null
        var selectedCanonicalIds: List<String> = emptyList()
        var sourceGroupIds: List<String> = emptyList()
        var linkedGroupId: String? = "not-called"
        composeRule.setContent {
            MaterialTheme {
                DailyPlanAdhkarRuleEditorDialog(
                    activeDate = LocalDate.of(2026, 12, 30),
                    sourcePackage = source,
                    initialRoutine = true,
                    initialScheduledAt = "07:30",
                    selectionSession = 73,
                    onDismiss = {},
                    onSave = { selections, groupName, sourceSelections, _, _, _, _, _, selectedGroupId ->
                        savedName = groupName
                        selectedCanonicalIds = selections.map { it.content.id }
                        sourceGroupIds = sourceSelections.map { it.groupId }
                        linkedGroupId = selectedGroupId
                        null
                    }
                )
            }
        }

        composeRule.onNodeWithText("أو اربط مجموعة محفوظة بالخطة").performClick()
        composeRule.onNodeWithText("مجموعة مصدر V13 للاختبار").performClick()
        composeRule.onNodeWithText("حفظ المجموعة").performClick()

        composeRule.runOnIdle {
            assertEquals("مجموعة مصدر V13 للاختبار", savedName)
            assertEquals(listOf(dhikr.id), selectedCanonicalIds)
            assertEquals(listOf("source-group-link-test"), sourceGroupIds)
            assertEquals(null, linkedGroupId)
        }
    }


    @Test
    fun reopeningLinkedGroupForEditKeepsCanonicalGroupIdAndRefreshesMembers() {
        val first = DhikrContent(
            id = "v13:reopen-group-first",
            titleAr = "الذكر الأول",
            bodyAr = "نص الذكر الأول",
            provenance = ContentProvenance(kind = ProvenanceKind.EDITORIAL_SOURCE, batchId = "reopen-group")
        )
        val second = DhikrContent(
            id = "v13:reopen-group-second",
            titleAr = "الذكر الثاني",
            bodyAr = "نص الذكر الثاني",
            provenance = ContentProvenance(kind = ProvenanceKind.EDITORIAL_SOURCE, batchId = "reopen-group")
        )
        fun placement(id: String, dhikrId: String, position: Int) = DhikrPlacement(
            id = id,
            dhikrId = dhikrId,
            collection = DhikrCollection.GENERAL,
            position = position,
            repetition = RepetitionDefinition(defaultCount = 3, selectionPolicy = CountSelectionPolicy.FIXED),
            sectionId = "reopen-group",
            sectionTitleAr = "مجموعة الاختبار"
        )
        val firstPlacement = placement("reopen-first-placement", first.id, 1)
        val secondPlacement = placement("reopen-second-placement", second.id, 2)
        val source = ContentPackage(
            schemaVersion = ContentPackage.CURRENT_SCHEMA_VERSION,
            contentVersion = "test",
            batch = ContentBatch(
                id = "reopen-group",
                revision = 1,
                status = BatchStatus.APPROVED,
                sourceDescription = "Daily Plan group edit refresh fixture"
            ),
            dhikr = listOf(first, second),
            placements = listOf(firstPlacement, secondPlacement)
        )
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val groupPreferences = context.getSharedPreferences(
            SharedPreferencesUserDhikrGroupRepository.PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )
        val groupController = UserDhikrGroupManagementController(
            SharedPreferencesUserDhikrGroupRepository(context)
        )
        groupController.saveGroup(
            groupId = null,
            newGroupId = "daily-plan-reopen-group",
            name = "مجموعة يعاد فتحها",
            description = "",
            colorHex = "#2F8F78",
            orderedDhikrIds = listOf(first.id),
            directDhikrIds = listOf(first.id),
            sourceSelections = emptyList(),
            nowEpochMillis = 2L
        )
        try {
            // The group is edited in the unified manager after its first plan link.
            groupController.saveGroup(
                groupId = "daily-plan-reopen-group",
                newGroupId = "unused",
                name = "مجموعة يعاد فتحها",
                description = "تم تحديث العضوية",
                colorHex = "#2F8F78",
                orderedDhikrIds = listOf(first.id, second.id),
                directDhikrIds = listOf(first.id, second.id),
                sourceSelections = emptyList(),
                nowEpochMillis = 3L
            )
            val initialSelection = listOf(
                SelectedAdhkarPlacement(first, firstPlacement, 3, "daily-plan-reopen-group", "مجموعة يعاد فتحها")
            )
            val rulePreferences = context.getSharedPreferences("daily_plan_reopen_group_rules", Context.MODE_PRIVATE)
            val closurePreferences = context.getSharedPreferences("daily_plan_reopen_group_closures", Context.MODE_PRIVATE)
            rulePreferences.edit().clear().commit()
            closurePreferences.edit().clear().commit()
            val ruleStore = DailyPlanRuleStore(context, rulePreferences)
            val authoringRepository = DailyPlanRuleAuthoringRepository(
                ruleStore,
                DailyPlanClosureStore(context, closurePreferences)
            )
            val planDate = LocalDate.of(2026, 12, 31)
            var returnedGroupId: String? = null
            var returnedIds: List<String> = emptyList()
            composeRule.setContent {
                MaterialTheme {
                    DailyPlanAdhkarRuleEditorDialog(
                        activeDate = LocalDate.of(2026, 12, 31),
                        sourcePackage = source,
                        initialSelection = initialSelection,
                        initialRoutine = true,
                        initialScheduledAt = "07:30",
                        selectionSession = 91,
                        onDismiss = {},
                        onSave = { selections, _, _, _, planPlacement, scheduledAt, recurrence, activeUntil, selectedGroupId ->
                            returnedGroupId = selectedGroupId
                            returnedIds = selections.map { it.content.id }
                            val savedGroup = groupController.load().groups.single { it.id == selectedGroupId }
                            val drafts = selections.mapIndexed { index, selection ->
                                val item = AdhkarPlanItemFactory.fromCanonical(
                                    content = selection.content,
                                    placement = selection.placement,
                                    planItemId = "reopened-group-item-$index",
                                    targetCountOverride = selection.targetCountOverride,
                                    adhkarGroupId = selectedGroupId,
                                    adhkarProgressContextId = selectedGroupId
                                ).copy(
                                    scheduledAt = scheduledAt,
                                    adhkarGroupName = savedGroup.name
                                )
                                DailyPlanRuleDraft(
                                    ruleId = "reopened-group-rule-$index",
                                    placement = planPlacement,
                                    item = item,
                                    recurrence = recurrence,
                                    activeUntil = activeUntil
                                )
                            }
                            authoringRepository.addRulesAndVerify(planDate, drafts)
                            null
                        }
                    )
                }
            }

            composeRule.onNodeWithText("ربط المجموعة بالخطة").performClick()
            composeRule.runOnIdle {
                assertEquals("daily-plan-reopen-group", returnedGroupId)
                assertEquals(listOf(first.id, second.id), returnedIds)
                val saved = ruleStore.load().routines.single()
                assertEquals(2, saved.items.size)
                saved.items.forEach { item ->
                    assertEquals("daily-plan-reopen-group", item.adhkarGroupId)
                    assertEquals("daily-plan-reopen-group", item.adhkarProgressContextId)
                    assertEquals("مجموعة يعاد فتحها", item.adhkarGroupName)
                    assertEquals(0, item.completed)
                }
            }
        } finally {
            groupPreferences.edit().clear().commit()
            context.getSharedPreferences("daily_plan_reopen_group_rules", Context.MODE_PRIVATE).edit().clear().commit()
            context.getSharedPreferences("daily_plan_reopen_group_closures", Context.MODE_PRIVATE).edit().clear().commit()
        }
    }

}
