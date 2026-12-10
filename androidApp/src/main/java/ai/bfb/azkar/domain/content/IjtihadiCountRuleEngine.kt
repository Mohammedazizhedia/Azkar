package ai.bfb.azkar.domain.content

/** User-authored rule; sourceCount always means the immutable source count. */
data class IjtihadiCountRule(
    val id: String,
    val sourceCount: Int,
    val ijtihadiCount: Int,
    val groupIds: Set<String> = emptySet(),
    val enabled: Boolean = true
) {
    init {
        require(id.isNotBlank())
        require(sourceCount > 0)
        require(ijtihadiCount > 0)
        require(groupIds.none { it.isBlank() })
    }
    val isGlobal: Boolean get() = groupIds.isEmpty()
}

enum class DhikrCountOrigin { PLACEMENT_OVERRIDE, IJTIHADI_RULE, SOURCE_FILE_IJTIHADI, SOURCE }

data class ResolvedDhikrCount(
    val sourceCount: Int?,
    val effectiveCount: Int?,
    val origin: DhikrCountOrigin,
    val appliedRuleId: String? = null
)

class ConflictingIjtihadiCountRulesException(message: String) : IllegalArgumentException(message)

/**
 * Precedence: placement override > most-specific matching rule > explicit legacy source-file ijtihadi count > source count.
 * Rule matching always uses the source count, never a previous rule's output.
 */
object IjtihadiCountRuleEngine {
    fun validate(rules: List<IjtihadiCountRule>) {
        require(rules.map { it.id }.distinct().size == rules.size) {
            "Ijtihadi rule IDs must be unique"
        }
        val enabled = rules.filter { it.enabled }
        for (i in enabled.indices) {
            val left = enabled[i]
            for (j in i + 1 until enabled.size) {
                val right = enabled[j]
                if (left.sourceCount != right.sourceCount || left.ijtihadiCount == right.ijtihadiCount) continue
                val bothGlobal = left.isGlobal && right.isGlobal
                val overlaps = !left.isGlobal && !right.isGlobal &&
                    left.groupIds.any { it in right.groupIds }
                val nestedScopes = left.groupIds.containsAll(right.groupIds) ||
                    right.groupIds.containsAll(left.groupIds)
                val conflictingScopes = overlaps && (!nestedScopes || left.groupIds == right.groupIds)
                if (bothGlobal || conflictingScopes) {
                    throw ConflictingIjtihadiCountRulesException(
                        "Conflicting rules " + left.id + " and " + right.id +
                            " have overlapping, equally scoped targets for source count " + left.sourceCount + "."
                    )
                }
            }
        }
    }

    fun resolve(
        sourceCount: Int?,
        groupId: String?,
        rules: List<IjtihadiCountRule>,
        placementOverride: Int? = null,
        sourceFileIjtihadiCount: Int? = null,
        placementGroupIds: Set<String> = emptySet(),
        placementGroupDepths: Map<String, Int> = emptyMap()
    ): ResolvedDhikrCount {
        require(placementOverride == null || placementOverride > 0)
        require(sourceFileIjtihadiCount == null || sourceFileIjtihadiCount > 0)
        require(placementGroupDepths.values.all { it > 0 })
        validate(rules)
        if (placementOverride != null) {
            return ResolvedDhikrCount(sourceCount, placementOverride, DhikrCountOrigin.PLACEMENT_OVERRIDE)
        }
        if (sourceCount == null) {
            return if (sourceFileIjtihadiCount != null) {
                ResolvedDhikrCount(null, sourceFileIjtihadiCount, DhikrCountOrigin.SOURCE_FILE_IJTIHADI)
            } else {
                ResolvedDhikrCount(null, null, DhikrCountOrigin.SOURCE)
            }
        }
        val matching = rules.mapNotNull { rule ->
            if (!rule.enabled || rule.sourceCount != sourceCount) return@mapNotNull null
            if (rule.isGlobal) return@mapNotNull rule to (0 to 0)
            val matchingIds = rule.groupIds.filter { it == groupId || it in placementGroupIds }
            if (matchingIds.isEmpty()) return@mapNotNull null
            val depth = matchingIds.maxOf { placementGroupDepths[it] ?: 1 }
            rule to (depth to -rule.groupIds.size)
        }
        if (matching.isEmpty()) {
            return if (sourceFileIjtihadiCount != null) {
                ResolvedDhikrCount(sourceCount, sourceFileIjtihadiCount, DhikrCountOrigin.SOURCE_FILE_IJTIHADI)
            } else {
                ResolvedDhikrCount(sourceCount, sourceCount, DhikrCountOrigin.SOURCE)
            }
        }
        val bestSpecificity = matching.map { it.second }
            .maxWithOrNull(compareBy<Pair<Int, Int>>({ it.first }, { it.second }))!!
        val winners = matching.filter { it.second == bestSpecificity }.map { it.first }
        val outputs = winners.map { it.ijtihadiCount }.distinct()
        if (outputs.size > 1) {
            throw ConflictingIjtihadiCountRulesException(
                "Equally specific matching rules disagree for source count " + sourceCount
            )
        }
        val winner = winners.first()
        return ResolvedDhikrCount(
            sourceCount, winner.ijtihadiCount, DhikrCountOrigin.IJTIHADI_RULE, winner.id
        )
    }

}
