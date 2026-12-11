package ai.bfb.azkar.data.groups

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest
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
        if (current != null) {
            // Decode first so corrupt canonical data remains a clear codec failure.
            val tree = UserDhikrGroupJsonCodec.decode(current)
            verifyLegacyProjectionHasNotChanged()
            return tree
        }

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
                .putString(KEY_GROUPS_V1_PROJECTION_SHA256, sha256(legacyJson))
                .commit()
        ) { "Unable to persist user group tree" }
    }

    /**
     * An older app version can still edit V1 while V2 exists. Never silently
     * prefer stale V2 or import a lossy V1 projection: surface the conflict and
     * preserve both values for an explicit recovery/reconciliation flow.
     */
    private fun verifyLegacyProjectionHasNotChanged() {
        val currentV1 = preferences.getString(KEY_GROUPS_V1, null)
            ?: throw IllegalStateException(
                "Legacy dhikr groups are missing while V2 exists; explicit recovery is required"
            )
        val expectedFingerprint = preferences.getString(KEY_GROUPS_V1_PROJECTION_SHA256, null)
            ?: throw IllegalStateException(
                "Legacy dhikr groups have no V2 projection fingerprint; explicit recovery is required"
            )
        val actualFingerprint = sha256(currentV1)
        check(actualFingerprint == expectedFingerprint) {
            "Legacy dhikr groups changed after the last V2 save; explicit reconciliation is required"
        }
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
                groups.put(
                    JSONObject()
                        .put("id", root.id)
                        .put("name", root.name)
                        .put("dhikrIds", JSONArray(memberIds))
                        .put("createdAt", root.createdAtEpochMillis)
                        .put("updatedAt", root.updatedAtEpochMillis)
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
        const val KEY_GROUPS_V1_PROJECTION_SHA256 = "custom_dhikr_groups_v1_projection_sha256"
        private const val KEY_GROUPS_V1 = "custom_dhikr_groups_v1"
        const val MAX_GROUPS = 100

        private fun sha256(value: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
            return digest.joinToString(separator = "") { byte -> "%02x".format(byte) }
        }
    }
}
