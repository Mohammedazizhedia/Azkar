package ai.bfb.azkar.data.groups

import android.content.Context
import android.content.SharedPreferences
import ai.bfb.azkar.domain.groups.LegacyCustomDhikrGroupMigration
import ai.bfb.azkar.domain.groups.UserDhikrGroup
import ai.bfb.azkar.domain.groups.UserDhikrGroupJsonCodec
import ai.bfb.azkar.domain.groups.UserDhikrGroupRepository
import ai.bfb.azkar.domain.groups.UserDhikrGroupTree
import org.json.JSONArray
import org.json.JSONObject

/**
 * V2 is canonical. V1 is retained as a flattened compatibility projection for
 * older app versions; it is never used to overwrite a readable V2 tree.
 */
class SharedPreferencesUserDhikrGroupRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) : UserDhikrGroupRepository {
    private val legacyRepository = SharedPreferencesCustomDhikrGroupRepository(context, preferences)

    @Synchronized
    override fun loadTree(): UserDhikrGroupTree {
        val current = preferences.getString(KEY_GROUPS_V2, null)
        if (current != null) return UserDhikrGroupJsonCodec.decode(current)

        val legacy = legacyRepository.loadAll()
        return LegacyCustomDhikrGroupMigration.fromLegacy(legacy)
    }

    @Synchronized
    override fun saveTree(tree: UserDhikrGroupTree) {
        require(tree.groups.size <= MAX_GROUPS) { "Maximum user group count reached" }
        val canonicalJson = UserDhikrGroupJsonCodec.encode(tree)
        val legacyJson = encodeLegacyProjection(tree)
        check(
            preferences.edit()
                .putString(KEY_GROUPS_V2, canonicalJson)
                .putString(KEY_GROUPS_V1, legacyJson)
                .commit()
        ) { "Unable to persist user group tree" }
    }

    private fun encodeLegacyProjection(tree: UserDhikrGroupTree): String {
        val groups = JSONArray()
        val roots = tree.groups.filter { it.parentId == null }
            .sortedWith(compareBy<UserDhikrGroup> { it.position }.thenBy { it.id })
        roots.forEach { root ->
            val memberIds = (root.dhikrIds + tree.groups
                .filter { it.parentId == root.id }
                .sortedWith(compareBy<UserDhikrGroup> { it.position }.thenBy { it.id })
                .flatMap { it.dhikrIds }).distinct()
            // V1 cannot represent empty groups or subgroups. Keep the full tree in
            // V2 and flatten only non-empty roots for downgrade compatibility.
            if (memberIds.isNotEmpty()) {
                val projectedUpdatedAt = maxOf(
                    root.updatedAtEpochMillis,
                    tree.groups.filter { it.parentId == root.id }
                        .maxOfOrNull { it.updatedAtEpochMillis } ?: root.updatedAtEpochMillis
                )
                groups.put(
                    JSONObject()
                        .put("id", root.id)
                        .put("name", root.name)
                        .put("dhikrIds", JSONArray(memberIds))
                        .put("createdAt", root.createdAtEpochMillis)
                        .put("updatedAt", projectedUpdatedAt)
                        .put("description", root.description)
                        .put("colorHex", root.colorHex)
                )
            }
        }
        return groups.toString()
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_custom_groups"
        const val KEY_GROUPS_V2 = "custom_dhikr_groups_v2"
        private const val KEY_GROUPS_V1 = "custom_dhikr_groups_v1"
        const val MAX_GROUPS = 100
    }
}
