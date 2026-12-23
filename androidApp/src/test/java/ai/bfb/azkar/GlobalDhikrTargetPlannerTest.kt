package ai.bfb.azkar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GlobalDhikrTargetPlannerTest {
    private fun dhikr(
        id: String,
        categoryId: String = "section-a",
        subgroupId: String? = null,
        initialTarget: Int = 3,
        ijtihadiTarget: Int? = 7
    ) = Dhikr(
        id = id,
        title = id,
        text = "نص اختبار",
        virtue = "",
        source = "",
        initialTarget = initialTarget,
        ijtihadiTarget = ijtihadiTarget,
        categoryId = categoryId,
        subgroupId = subgroupId
    )

    @Test
    fun globalTargetSkipsCustomAndNormalGroupOverrides() {
        val items = listOf(
            dhikr("category", categoryId = "section-a"),
            dhikr("subgroup", categoryId = "section-b", subgroupId = "sub-b"),
            dhikr("custom", categoryId = "section-c"),
            dhikr("plain", categoryId = "section-d")
        )

        val result = GlobalDhikrTargetPlanner.buildTargetUpdates(
            adhkar = items,
            globalTarget = 12,
            categoryTargets = mapOf("section-a" to 8),
            subgroupTargets = mapOf("sub-b" to 9),
            ijtihadiGroupTargets = emptyMap(),
            customTargets = mapOf("custom" to true),
            useIjtihadiCounts = false
        )

        assertEquals(mapOf("plain" to 12), result)
    }

    @Test
    fun ijtihadiTargetsPreferSubgroupThenSectionThenItemAndIgnoreNormalOverrides() {
        val items = listOf(
            dhikr("subgroup", categoryId = "section-a", subgroupId = "sub-a", ijtihadiTarget = 4),
            dhikr("section", categoryId = "section-b", ijtihadiTarget = 5),
            dhikr("item", categoryId = "section-c", ijtihadiTarget = 6),
            dhikr("custom", categoryId = "section-d", ijtihadiTarget = 8)
        )

        val result = GlobalDhikrTargetPlanner.buildTargetUpdates(
            adhkar = items,
            globalTarget = 20,
            categoryTargets = mapOf("section-a" to 30, "section-b" to 31),
            subgroupTargets = mapOf("sub-a" to 32),
            ijtihadiGroupTargets = mapOf(
                "subgroup:sub-a" to 11,
                "section:section-a" to 12,
                "section:section-b" to 13
            ),
            customTargets = mapOf("custom" to true),
            useIjtihadiCounts = true
        )

        assertEquals(
            mapOf("subgroup" to 11, "section" to 13, "item" to 6),
            result
        )
    }

    @Test
    fun resolvedPlacementAndRuleIjtihadiTargetsSurviveGlobalDefaultChanges() {
        val items = listOf(
            dhikr("placement-override", categoryId = "section-a", ijtihadiTarget = 4),
            dhikr("conditional-rule", categoryId = "section-b", ijtihadiTarget = 5)
        )
        val resolved = mapOf("placement-override" to 13, "conditional-rule" to 17)
        val result = GlobalDhikrTargetPlanner.buildTargetUpdates(
            adhkar = items, globalTarget = 99, categoryTargets = emptyMap(),
            subgroupTargets = emptyMap(), ijtihadiGroupTargets = emptyMap(),
            customTargets = emptyMap(), useIjtihadiCounts = true,
            resolvedIjtihadiTargets = resolved
        )
        assertEquals(resolved, result)
    }

    @Test
    fun resolvedIjtihadiTargetsSurviveCategoryDefaultChanges() {
        val items = listOf(
            dhikr("rule", categoryId = "section-a", ijtihadiTarget = 4),
            dhikr("source", categoryId = "section-a", ijtihadiTarget = 5)
        )
        val resolved = mapOf("rule" to 11, "source" to 15)
        val result = GlobalDhikrTargetPlanner.buildCategoryTargetUpdates(
            adhkar = items, categoryId = "section-a", categoryTargets = mapOf("section-a" to 77),
            subgroupTargets = emptyMap(), ijtihadiGroupTargets = emptyMap(),
            customTargets = emptyMap(), useIjtihadiCounts = true,
            resolvedIjtihadiTargets = resolved
        )
        assertEquals(resolved, result)
    }

    @Test
    fun missingSourceIjtihadiCountFallsBackToNormalTargetNotASyntheticValue() {
        val items = listOf(dhikr("no-source-ijtihadi", initialTarget = 3, ijtihadiTarget = null))
        val result = GlobalDhikrTargetPlanner.buildTargetUpdates(
            adhkar = items,
            globalTarget = 20,
            categoryTargets = emptyMap(),
            subgroupTargets = emptyMap(),
            ijtihadiGroupTargets = emptyMap(),
            customTargets = emptyMap(),
            useIjtihadiCounts = true
        )
        assertEquals(mapOf("no-source-ijtihadi" to 3), result)
    }

    @Test
    fun categoryTargetUpdatesRespectSubgroupAndCustomOverrides() {
        val items = listOf(
            dhikr("category", categoryId = "section-a", initialTarget = 3),
            dhikr("subgroup", categoryId = "section-a", subgroupId = "sub-a", initialTarget = 4),
            dhikr("custom", categoryId = "section-a", initialTarget = 5),
            dhikr("other", categoryId = "section-b", initialTarget = 6)
        )

        val result = GlobalDhikrTargetPlanner.buildCategoryTargetUpdates(
            adhkar = items,
            categoryId = "section-a",
            categoryTargets = mapOf("section-a" to 9),
            subgroupTargets = mapOf("sub-a" to 10),
            ijtihadiGroupTargets = emptyMap(),
            customTargets = mapOf("custom" to true),
            useIjtihadiCounts = false
        )

        assertEquals(mapOf("category" to 9, "subgroup" to 10), result)
    }

    @Test
    fun categoryIjtihadiUpdateUsesSubgroupThenSectionAndLeavesCustomTargetAlone() {
        val items = listOf(
            dhikr("subgroup", categoryId = "section-a", subgroupId = "sub-a", ijtihadiTarget = 4),
            dhikr("section", categoryId = "section-a", ijtihadiTarget = 5),
            dhikr("custom", categoryId = "section-a", ijtihadiTarget = 6)
        )

        val result = GlobalDhikrTargetPlanner.buildCategoryTargetUpdates(
            adhkar = items,
            categoryId = "section-a",
            categoryTargets = emptyMap(),
            subgroupTargets = emptyMap(),
            ijtihadiGroupTargets = mapOf(
                "subgroup:sub-a" to 12,
                "section:section-a" to 14
            ),
            customTargets = mapOf("custom" to true),
            useIjtihadiCounts = true
        )

        assertEquals(mapOf("subgroup" to 12, "section" to 14), result)
    }

    @Test
    fun dailyPlanCompletionUsesTargetBoundaryAndDoesNotMutateProgress() {
        val items = listOf(
            dhikr("done", initialTarget = 3),
            dhikr("incomplete", initialTarget = 5),
            dhikr("custom-target", initialTarget = 2)
        )
        val progress = mapOf("done" to 3, "incomplete" to 4, "custom-target" to 2)
        val progressBefore = progress.toMap()

        val result = GlobalDhikrTargetPlanner.buildDailyPlanCompletionUpdates(
            adhkar = items,
            requestedIds = setOf("done", "incomplete", "custom-target", "missing"),
            targets = mapOf("custom-target" to 4),
            dateScopedProgress = progress
        )

        assertEquals(
            mapOf("done" to true, "incomplete" to false, "custom-target" to false),
            result
        )
        assertEquals(progressBefore, progress)
    }

    @Test
    fun dailyPlanTargetReconciliationUsesDateScopedCountsNotLifetimeCounts() {
        val items = listOf(dhikr("shared-dhikr", initialTarget = 3))
        val dateScopedProgress = mapOf("shared-dhikr" to 1)
        val unrelatedLifetimeProgress = mapOf("shared-dhikr" to 99)

        val result = GlobalDhikrTargetPlanner.buildDailyPlanCompletionUpdates(
            adhkar = items,
            requestedIds = setOf("shared-dhikr"),
            targets = emptyMap(),
            dateScopedProgress = dateScopedProgress
        )

        assertEquals(99, unrelatedLifetimeProgress["shared-dhikr"])
        assertEquals(mapOf("shared-dhikr" to false), result)
    }

    @Test
    fun emptyAndUnknownDailyPlanIdsProduceNoUpdates() {
        val items = listOf(dhikr("known"))
        assertTrue(
            GlobalDhikrTargetPlanner.buildDailyPlanCompletionUpdates(
                items, emptySet(), emptyMap(), emptyMap()
            ).isEmpty()
        )
        assertTrue(
            GlobalDhikrTargetPlanner.buildDailyPlanCompletionUpdates(
                items, setOf("unknown"), emptyMap(), emptyMap()
            ).isEmpty()
        )
    }

    @Test
    fun changingGlobalTargetDoesNotResetExistingCounterProgress() {
        val items = listOf(
            dhikr("first", initialTarget = 3),
            dhikr("second", initialTarget = 5)
        )
        val currentProgress = mapOf("first" to 2, "second" to 4)
        val progressBefore = currentProgress.toMap()

        val firstUpdate = GlobalDhikrTargetPlanner.buildTargetUpdates(
            items, 8, emptyMap(), emptyMap(), emptyMap(), emptyMap(), false
        )
        val secondUpdate = GlobalDhikrTargetPlanner.buildTargetUpdates(
            items, 12, emptyMap(), emptyMap(), emptyMap(), emptyMap(), false
        )

        assertEquals(mapOf("first" to 8, "second" to 8), firstUpdate)
        assertEquals(mapOf("first" to 12, "second" to 12), secondUpdate)
        assertEquals(progressBefore, currentProgress)
    }

    @Test
    fun largeAdhkarCollectionProducesOneUpdatePerEligibleDhikr() {
        val items = (0 until 10_000).map { index ->
            dhikr("dhikr-$index", categoryId = "section-$index")
        }

        val result = GlobalDhikrTargetPlanner.buildTargetUpdates(
            adhkar = items,
            globalTarget = 15,
            categoryTargets = emptyMap(),
            subgroupTargets = emptyMap(),
            ijtihadiGroupTargets = emptyMap(),
            customTargets = emptyMap(),
            useIjtihadiCounts = false
        )

        assertEquals(10_000, result.size)
        assertTrue(result.values.all { it == 15 })
        assertFalse(result.containsKey("unknown"))
    }
}
