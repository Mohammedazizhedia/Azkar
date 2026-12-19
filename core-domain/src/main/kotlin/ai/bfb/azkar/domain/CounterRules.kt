package ai.bfb.azkar.domain

/**
 * Counter values are deliberately independent: changing the target never rewrites
 * completed progress. A completed value may temporarily exceed a lowered target.
 */
data class CounterProgress(
    val completed: Int,
    val target: Int
) {
    init {
        require(completed >= 0) { "completed must not be negative" }
        require(target >= 1) { "target must be positive" }
    }

    fun increment(): CounterProgress =
        if (completed < target) copy(completed = completed + 1) else this

    fun decrement(): CounterProgress =
        if (completed > 0) copy(completed = completed - 1) else this

    fun changeTarget(newTarget: Int): CounterProgress {
        require(newTarget >= 1) { "target must be positive" }
        return copy(target = newTarget)
    }

    val isComplete: Boolean
        get() = completed >= target
}

/**
 * Repetition inheritance order: item override > category override > global default.
 * Null means "inherit"; explicit values are never overwritten by parent changes.
 */
data class RepetitionSettings(
    val globalDefault: Int,
    val categoryOverrides: Map<String, Int> = emptyMap(),
    val itemOverrides: Map<String, Int> = emptyMap()
) {
    init {
        require(globalDefault >= 1) { "global default must be positive" }
        require(categoryOverrides.values.all { it >= 1 }) { "category values must be positive" }
        require(itemOverrides.values.all { it >= 1 }) { "item values must be positive" }
    }

    fun resolve(categoryId: String, itemId: String): Int =
        itemOverrides[itemId] ?: categoryOverrides[categoryId] ?: globalDefault

    fun withGlobalDefault(value: Int): RepetitionSettings {
        require(value >= 1)
        return copy(globalDefault = value)
    }

    fun withCategoryOverride(categoryId: String, value: Int?): RepetitionSettings {
        require(value == null || value >= 1)
        val updated = categoryOverrides.toMutableMap()
        if (value == null) updated.remove(categoryId) else updated[categoryId] = value
        return copy(categoryOverrides = updated)
    }

    fun withItemOverride(itemId: String, value: Int?): RepetitionSettings {
        require(value == null || value >= 1)
        val updated = itemOverrides.toMutableMap()
        if (value == null) updated.remove(itemId) else updated[itemId] = value
        return copy(itemOverrides = updated)
    }
}
