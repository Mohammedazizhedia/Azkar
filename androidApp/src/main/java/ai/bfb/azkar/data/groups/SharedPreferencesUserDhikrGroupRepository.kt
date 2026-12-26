package ai.bfb.azkar.data.groups

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest
import ai.bfb.azkar.domain.groups.UserDhikrGroupJsonCodec
import ai.bfb.azkar.domain.groups.UserDhikrGroupRepository
import ai.bfb.azkar.domain.groups.UserDhikrGroupTree
import org.json.JSONArray
import org.json.JSONObject

/**
 * Sole persistence owner for user-created groups. Old V1/V2 keys are read only
 * during one-time migration, then cleared after the new V5 payload is committed.
 */
class SharedPreferencesUserDhikrGroupRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
) : UserDhikrGroupRepository {

    @Synchronized
    override fun loadTree(): UserDhikrGroupTree {
        preferences.getString(KEY_GROUPS_V5, null)?.let {
            return UserDhikrGroupJsonCodec.decode(it)
        }

        val oldV2 = preferences.getString(KEY_GROUPS_V2, null)
        if (oldV2 != null) {
            verifyLegacyProjectionHasNotChanged()
            val migrated = UserDhikrGroupJsonCodec.decode(oldV2)
            saveTree(migrated)
            return migrated
        }

        val oldV1 = preferences.getString(KEY_GROUPS_V1, null)
        if (oldV1 != null) {
            val migrated = UserDhikrGroupJsonCodec.decodeLegacyV1(oldV1)
            saveTree(migrated)
            return migrated
        }
        return UserDhikrGroupTree(emptyList())
    }

    @Synchronized
    override fun saveTree(tree: UserDhikrGroupTree) {
        require(tree.groups.size <= MAX_GROUPS) { "Maximum user group count reached" }
        val canonical = UserDhikrGroupJsonCodec.encode(tree)
        val oldV2 = preferences.getString(KEY_GROUPS_V2, null)
        val oldV1 = preferences.getString(KEY_GROUPS_V1, null)
        val oldV1Hash = preferences.getString(KEY_GROUPS_V1_PROJECTION_SHA256, null)
        val editor = preferences.edit().putString(KEY_GROUPS_V5, canonical)

        // Keep immutable recovery snapshots before retiring the operational legacy keys.
        if (oldV2 != null && preferences.getString(KEY_GROUPS_V2_ARCHIVE, null) == null) {
            editor.putString(KEY_GROUPS_V2_ARCHIVE, oldV2)
        }
        if (oldV1 != null && preferences.getString(KEY_GROUPS_V1_ARCHIVE, null) == null) {
            editor.putString(KEY_GROUPS_V1_ARCHIVE, oldV1)
        }
        if (oldV1Hash != null && preferences.getString(KEY_GROUPS_V1_PROJECTION_SHA256_ARCHIVE, null) == null) {
            editor.putString(KEY_GROUPS_V1_PROJECTION_SHA256_ARCHIVE, oldV1Hash)
        }
        check(editor
            .remove(KEY_GROUPS_V2)
            .remove(KEY_GROUPS_V1)
            .remove(KEY_GROUPS_V1_PROJECTION_SHA256)
            .commit()) {
            "Unable to persist the unified user group data and legacy recovery snapshots"
        }
    }

    private fun verifyLegacyProjectionHasNotChanged() {
        val oldProjection = preferences.getString(KEY_GROUPS_V1, null) ?: return
        val expected = preferences.getString(KEY_GROUPS_V1_PROJECTION_SHA256, null)
            ?: throw IllegalStateException(
                "Old group data has an unverified V1 projection; both copies are preserved for recovery"
            )
        check(sha256(oldProjection) == expected) {
            "Old group data changed after V2 was saved; both copies are preserved for recovery"
        }
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_custom_groups"
        const val KEY_GROUPS_V5 = "user_dhikr_groups_v5"
        const val KEY_GROUPS_V2 = "custom_dhikr_groups_v2"
        const val KEY_GROUPS_V1_PROJECTION_SHA256 = "custom_dhikr_groups_v1_projection_sha256"
        const val KEY_GROUPS_V2_ARCHIVE = "custom_dhikr_groups_v2_archive"
        const val KEY_GROUPS_V1_ARCHIVE = "custom_dhikr_groups_v1_archive"
        const val KEY_GROUPS_V1_PROJECTION_SHA256_ARCHIVE = "custom_dhikr_groups_v1_projection_sha256_archive"
        private const val KEY_GROUPS_V1 = "custom_dhikr_groups_v1"
        const val MAX_GROUPS = 100

        private fun sha256(value: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { byte -> "%02x".format(byte) }
        }
    }
}
