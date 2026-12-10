package ai.bfb.azkar.domain.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IjtihadiCountRuleEngineTest {
    @Test fun sourceCountIsUsedWhenNoRuleMatches() {
        val result = IjtihadiCountRuleEngine.resolve(3, "morning", emptyList())
        assertEquals(3, result.effectiveCount)
        assertEquals(DhikrCountOrigin.SOURCE, result.origin)
    }

    @Test fun globalRuleMatchesOriginalSourceCount() {
        val result = IjtihadiCountRuleEngine.resolve(1, "morning", listOf(IjtihadiCountRule("one-to-three", 1, 3)))
        assertEquals(3, result.effectiveCount)
        assertEquals("one-to-three", result.appliedRuleId)
    }

    @Test fun groupScopedRuleOverridesGlobalRule() {
        val rules = listOf(IjtihadiCountRule("global", 7, 9), IjtihadiCountRule("morning", 7, 11, setOf("morning")))
        assertEquals(11, IjtihadiCountRuleEngine.resolve(7, "morning", rules).effectiveCount)
        assertEquals(9, IjtihadiCountRuleEngine.resolve(7, "evening", rules).effectiveCount)
    }

    @Test fun parentGroupRuleAppliesToSubgroupsAndSubgroupRuleTakesPrecedence() {
        val rules = listOf(
            IjtihadiCountRule("morning-all", 7, 9, setOf("morning")),
            IjtihadiCountRule("morning-subgroup", 7, 11, setOf("morning-subgroup"))
        )
        val result = IjtihadiCountRuleEngine.resolve(
            sourceCount = 7,
            groupId = null,
            rules = rules,
            placementGroupIds = setOf("morning", "morning-subgroup"),
            placementGroupDepths = mapOf("morning" to 1, "morning-subgroup" to 2)
        )
        assertEquals(11, result.effectiveCount)
        assertEquals("morning-subgroup", result.appliedRuleId)
    }

    @Test fun narrowerMultiGroupRuleOverridesBroaderRuleWithinSameLevel() {
        val rules = listOf(
            IjtihadiCountRule("morning-evening", 7, 9, setOf("morning", "evening")),
            IjtihadiCountRule("morning-only", 7, 11, setOf("morning"))
        )
        val result = IjtihadiCountRuleEngine.resolve(
            sourceCount = 7,
            groupId = null,
            rules = rules,
            placementGroupIds = setOf("morning"),
            placementGroupDepths = mapOf("morning" to 1)
        )
        assertEquals(11, result.effectiveCount)
        assertEquals("morning-only", result.appliedRuleId)
    }

    @Test fun rulesDoNotChainTheirResults() {
        val rules = listOf(IjtihadiCountRule("seven-to-eleven", 7, 11), IjtihadiCountRule("eleven-to-thirteen", 11, 13))
        val result = IjtihadiCountRuleEngine.resolve(7, "morning", rules)
        assertEquals(11, result.effectiveCount)
        assertEquals("seven-to-eleven", result.appliedRuleId)
    }

    @Test fun placementOverrideHasHighestPriority() {
        val result = IjtihadiCountRuleEngine.resolve(1, "morning", listOf(IjtihadiCountRule("rule", 1, 3)), 5)
        assertEquals(5, result.effectiveCount)
        assertEquals(DhikrCountOrigin.PLACEMENT_OVERRIDE, result.origin)
    }

    @Test fun unknownSourceCountDoesNotInventATarget() {
        val result = IjtihadiCountRuleEngine.resolve(null, "morning", listOf(IjtihadiCountRule("rule", 1, 3)))
        assertNull(result.effectiveCount)
        assertEquals(DhikrCountOrigin.SOURCE, result.origin)
    }

    @Test fun sourceFileIjtihadiCountIsPreservedWhenNoRuleMatches() {
        val result = IjtihadiCountRuleEngine.resolve(
            sourceCount = 7,
            groupId = "morning",
            rules = emptyList(),
            sourceFileIjtihadiCount = 11
        )
        assertEquals(11, result.effectiveCount)
        assertEquals(DhikrCountOrigin.SOURCE_FILE_IJTIHADI, result.origin)
    }

    @Test fun matchingRuleOverridesLegacySourceFileIjtihadiCount() {
        val result = IjtihadiCountRuleEngine.resolve(
            sourceCount = 7,
            groupId = "morning",
            rules = listOf(IjtihadiCountRule("seven-to-thirteen", 7, 13)),
            sourceFileIjtihadiCount = 11
        )
        assertEquals(13, result.effectiveCount)
        assertEquals(DhikrCountOrigin.IJTIHADI_RULE, result.origin)
    }

    @Test fun explicitSourceFileIjtihadiCountWorksWhenSourceDefaultIsUnspecified() {
        val result = IjtihadiCountRuleEngine.resolve(
            sourceCount = null,
            groupId = "morning",
            rules = emptyList(),
            sourceFileIjtihadiCount = 7
        )
        assertEquals(7, result.effectiveCount)
        assertEquals(DhikrCountOrigin.SOURCE_FILE_IJTIHADI, result.origin)
    }

    @Test fun disabledRulesAreIgnored() {
        val rule = IjtihadiCountRule("disabled", 3, 7, enabled = false)
        assertEquals(3, IjtihadiCountRuleEngine.resolve(3, "morning", listOf(rule)).effectiveCount)
    }

    @Test(expected = ConflictingIjtihadiCountRulesException::class)
    fun overlappingEqualSpecificityRulesWithDifferentResultsAreRejected() {
        IjtihadiCountRuleEngine.validate(listOf(
            IjtihadiCountRule("first", 7, 9, setOf("morning", "sleep")),
            IjtihadiCountRule("second", 7, 11, setOf("morning", "evening"))
        ))
    }

    @Test fun moreSpecificRuleOverridesGeneralRule() {
        val rules = listOf(IjtihadiCountRule("all", 7, 9), IjtihadiCountRule("morning", 7, 11, setOf("morning")))
        IjtihadiCountRuleEngine.validate(rules)
        assertEquals(11, IjtihadiCountRuleEngine.resolve(7, "morning", rules).effectiveCount)
    }
}
