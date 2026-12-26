package ai.bfb.azkar.domain.groups

/**
 * Flattens V12 source-group/subgroup references and direct library IDs into one
 * stable canonical membership list. Source records are referenced, never copied.
 */
object UserDhikrSourceSelectionResolver {
    fun resolveOrderedIds(
        selections: List<UserDhikrSourceSelection>,
        directDhikrIds: List<String>,
        membersFor: (UserDhikrSourceSelection) -> List<String>?
    ): List<String> {
        require(selections.distinct().size == selections.size) {
            "V12 source selections must be unique"
        }
        require(directDhikrIds.all { it.isNotBlank() } &&
            directDhikrIds.distinct().size == directDhikrIds.size) {
            "Direct library IDs must be nonblank and unique"
        }
        val resolved = linkedSetOf<String>()
        selections.forEach { selection ->
            val members = membersFor(selection)
                ?: throw IllegalArgumentException("V12 source selection is not available: ${selection.groupId}")
            require(members.all { it.isNotBlank() }) { "V12 source membership contains a blank canonical ID" }
            resolved.addAll(members)
        }
        resolved.addAll(directDhikrIds)
        return resolved.toList()
    }
}
