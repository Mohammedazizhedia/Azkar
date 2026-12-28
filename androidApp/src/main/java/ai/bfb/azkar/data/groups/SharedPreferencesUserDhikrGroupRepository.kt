package ai.bfb.azkar.data.groups

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest
import ai.bfb.azkar.domain.groups.UserDhikrGroupJsonCodec
import ai.bfb.azkar.domain.groups.UserDhikrGroupRepository
import ai.bfb.azkar.domain.groups.UserDhikrGroupTree

/**
 * The only active persistence owner for user-created groups.
 * The old preference namespace is consulted solely for one-time migration.
 */
class SharedPreferencesUserDhikrGroupRepository(
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE),
    private val legacyPreferences: SharedPreferences = context.applicationContext
        .getSharedPreferences(LEGACY_PREFERENCES_NAME, Context.MODE_PRIVATE)
) : UserDhikrGroupRepository {

    @Synchronized
    override fun loadTree(): UserDhikrGroupTree {
        preferences.getString(KEY_GROUPS_V5, null)?.let { encoded ->
            // V5 is the canonical store once present. A stale or changed legacy
            // projection must never make current groups unreadable; keep that
            // legacy copy untouched unless its integrity can still be verified.
            val current = UserDhikrGroupJsonCodec.decode(encoded)
            clearLegacyStoreIfVerified()
            return current
        }

        val oldV2 = legacyPreferences.getString(KEY_GROUPS_V2, null)
        if (oldV2 != null) {
            verifyLegacyProjectionHasNotChanged()
            val migrated = UserDhikrGroupJsonCodec.decode(oldV2)
            saveTree(migrated)
            return migrated
        }

        val oldV1 = legacyPreferences.getString(KEY_GROUPS_V1, null)
        if (oldV1 != null) {
            val migrated = UserDhikrGroupJsonCodec.decodeLegacyV1(oldV1)
            saveTree(migrated)
            // V1 has no projection hash; after successful decode and V5 commit,
            // archive the exact source snapshot and clear only that migrated copy.
            clearLegacyStore()
            return migrated
        }
        return UserDhikrGroupTree(emptyList())
    }

    @Synchronized
    override fun saveTree(tree: UserDhikrGroupTree) {
        require(tree.groups.size <= MAX_GROUPS) { "Maximum user group count reached" }
        val canonical = UserDhikrGroupJsonCodec.encode(tree)
        check(preferences.edit().putString(KEY_GROUPS_V5, canonical).commit()) {
            "Unable to persist the unified user group data"
        }
        clearLegacyStoreIfVerified()
    }

    private fun clearLegacyStoreIfVerified() {
        runCatching {
            verifyLegacyProjectionHasNotChanged()
            clearLegacyStore()
        }
    }

    private fun verifyLegacyProjectionHasNotChanged() {
        val oldProjection = legacyPreferences.getString(KEY_GROUPS_V1, null) ?: return
        val expected = legacyPreferences.getString(KEY_GROUPS_V1_PROJECTION_SHA256, null)
            ?: throw IllegalStateException(
                "Old group data has an unverified V1 projection; both copies are preserved for recovery"
            )
        check(sha256(oldProjection) == expected) {
            "Old group data changed after V2 was saved; both copies are preserved for recovery"
        }
    }

    private fun clearLegacyStore() {
        val oldV1 = legacyPreferences.getString(KEY_GROUPS_V1, null)
        val oldV2 = legacyPreferences.getString(KEY_GROUPS_V2, null)
        val oldV1Hash = legacyPreferences.getString(KEY_GROUPS_V1_PROJECTION_SHA256, null)
        val archive = preferences.edit()
        if (oldV1 != null && !preferences.contains(KEY_GROUPS_V1_ARCHIVE)) {
            archive.putString(KEY_GROUPS_V1_ARCHIVE, oldV1)
        }
        if (oldV2 != null && !preferences.contains(KEY_GROUPS_V2_ARCHIVE)) {
            archive.putString(KEY_GROUPS_V2_ARCHIVE, oldV2)
        }
        if (oldV1Hash != null && !preferences.contains(KEY_GROUPS_V1_PROJECTION_SHA256_ARCHIVE)) {
            archive.putString(KEY_GROUPS_V1_PROJECTION_SHA256_ARCHIVE, oldV1Hash)
        }
        check(archive.commit()) { "New groups were saved, but legacy recovery snapshots could not be archived" }
        check(legacyPreferences.edit()
            .remove(KEY_GROUPS_V1)
            .remove(KEY_GROUPS_V2)
            .remove(KEY_GROUPS_V1_PROJECTION_SHA256)
            .commit()) { "New groups were saved, but old group storage could not be cleared" }
    }

    companion object {
        const val PREFERENCES_NAME = "azkar_user_groups"
        const val LEGACY_PREFERENCES_NAME = "azkar_custom_groups"
        const val KEY_GROUPS_V5 = "user_dhikr_groups_v5"
        const val KEY_GROUPS_V2 = "custom_dhikr_groups_v2"
        const val KEY_GROUPS_V1_PROJECTION_SHA256 = "custom_dhikr_groups_v1_projection_sha256"
        const val KEY_GROUPS_V1_ARCHIVE = "legacy_custom_dhikr_groups_v1_archive"
        const val KEY_GROUPS_V2_ARCHIVE = "legacy_custom_dhikr_groups_v2_archive"
        const val KEY_GROUPS_V1_PROJECTION_SHA256_ARCHIVE = "legacy_custom_dhikr_groups_v1_projection_sha256_archive"
        const val KEY_GROUPS_V1 = "custom_dhikr_groups_v1"
        const val MAX_GROUPS = 1_000

        private fun sha256(value: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { byte -> "%02x".format(byte) }
        }
    }
}
