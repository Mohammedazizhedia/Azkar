package ai.bfb.azkar.domain.groups

data class CustomDhikrGroup(
    val id: String,
    val name: String,
    val dhikrIds: List<String>,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
) {
    init {
        require(id.isNotBlank())
        require(name.isNotBlank() && name.length <= 80)
        require(dhikrIds.isNotEmpty())
        require(dhikrIds.all { it.isNotBlank() })
        require(dhikrIds.distinct().size == dhikrIds.size)
        require(createdAtEpochMillis > 0)
        require(updatedAtEpochMillis >= createdAtEpochMillis)
    }
}

interface CustomDhikrGroupRepository {
    fun loadAll(): List<CustomDhikrGroup>
    fun upsert(group: CustomDhikrGroup)
    fun reorder(ids: List<String>)
    fun delete(id: String)
}

/** Resolves selected custom-group keys ("custom:<id>") to stable dhikr IDs. */
object CustomDhikrGroupSelection {
    fun resolveDhikrIds(
        groups: List<CustomDhikrGroup>,
        selectedGroupKeys: Set<String>
    ): Set<String> = groups.asSequence()
        .filter { "custom:${it.id}" in selectedGroupKeys }
        .flatMap { it.dhikrIds.asSequence() }
        .toSet()
}
