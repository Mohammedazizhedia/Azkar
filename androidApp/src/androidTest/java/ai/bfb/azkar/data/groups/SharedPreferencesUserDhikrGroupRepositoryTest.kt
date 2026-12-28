package ai.bfb.azkar.data.groups

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.groups.UserDhikrGroup
import ai.bfb.azkar.domain.groups.UserDhikrGroupJsonCodec
import ai.bfb.azkar.domain.groups.UserDhikrGroupTree
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesUserDhikrGroupRepositoryTest {
    private lateinit var preferences: android.content.SharedPreferences
    private lateinit var legacyPreferences: android.content.SharedPreferences
    private lateinit var repository: SharedPreferencesUserDhikrGroupRepository

    @Before fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        preferences = context.getSharedPreferences(
            SharedPreferencesUserDhikrGroupRepository.PREFERENCES_NAME, Context.MODE_PRIVATE
        )
        legacyPreferences = context.getSharedPreferences(
            SharedPreferencesUserDhikrGroupRepository.LEGACY_PREFERENCES_NAME, Context.MODE_PRIVATE
        )
        preferences.edit().clear().commit()
        legacyPreferences.edit().clear().commit()
        repository = SharedPreferencesUserDhikrGroupRepository(context, preferences, legacyPreferences)
    }

    @Test fun migratesOldV1GroupsOnceAndRemovesOldKeys() {
        val now = System.currentTimeMillis()
        val old = org.json.JSONArray().put(org.json.JSONObject()
            .put("id", "old").put("name", "مجموعة قديمة")
            .put("dhikrIds", org.json.JSONArray().put("d1").put("d2"))
            .put("createdAt", now).put("updatedAt", now + 1)
            .put("description", "وصف").put("colorHex", "#123456")).toString()
        legacyPreferences.edit().putString("custom_dhikr_groups_v1", old).commit()

        val group = repository.loadTree().groups.single()
        assertEquals(listOf("d1", "d2"), group.dhikrIds)
        assertEquals("مجموعة قديمة", group.name)
        assertNotNull(preferences.getString(SharedPreferencesUserDhikrGroupRepository.KEY_GROUPS_V5, null))
        assertEquals(null, legacyPreferences.getString("custom_dhikr_groups_v1", null))
        assertEquals(null, legacyPreferences.getString("custom_dhikr_groups_v2", null))
        assertEquals(old, preferences.getString(SharedPreferencesUserDhikrGroupRepository.KEY_GROUPS_V1_ARCHIVE, null))
    }

    @Test fun migratesOldNestedAndIncludedGroupsIntoIndependentFlatGroups() {
        val now = System.currentTimeMillis()
        val old = """{"schemaVersion":4,"groups":[
            {"id":"root","name":"الرئيسية","dhikrIds":["a"],"createdAt":$now,"updatedAt":$now,"parentId":null,"position":0,"description":"","colorHex":"#2F8F78","includedGroupIds":["other"],"directDhikrIds":["a"],"sourceSelections":[]},
            {"id":"child","name":"فرعية","dhikrIds":["b"],"createdAt":$now,"updatedAt":$now,"parentId":"root","position":0,"description":"","colorHex":"#2F8F78","includedGroupIds":[],"directDhikrIds":["b"],"sourceSelections":[]},
            {"id":"other","name":"أخرى","dhikrIds":["c"],"createdAt":$now,"updatedAt":$now,"parentId":null,"position":1,"description":"","colorHex":"#2F8F78","includedGroupIds":[],"directDhikrIds":["c"],"sourceSelections":[]}
        ]]}"""
        legacyPreferences.edit()
            .putString("custom_dhikr_groups_v2", old)
            .putString("custom_dhikr_groups_v1", "[]")
            .putString("custom_dhikr_groups_v1_projection_sha256",
                java.security.MessageDigest.getInstance("SHA-256").digest("[]".toByteArray())
                    .joinToString("") { "%02x".format(it) })
            .commit()

        val groups = repository.loadTree().groups.associateBy { it.id }
        assertEquals(listOf("a", "b", "c"), groups.getValue("root").dhikrIds)
        assertEquals(listOf("b"), groups.getValue("child").dhikrIds)
        assertEquals(listOf("c"), groups.getValue("other").dhikrIds)
        assertEquals(3, groups.size)
        assertEquals(null, legacyPreferences.getString("custom_dhikr_groups_v2", null))
        assertEquals(old, preferences.getString(SharedPreferencesUserDhikrGroupRepository.KEY_GROUPS_V2_ARCHIVE, null))
        assertEquals("[]", preferences.getString(SharedPreferencesUserDhikrGroupRepository.KEY_GROUPS_V1_ARCHIVE, null))
    }

    @Test fun changedLegacyProjectionFailsClosedAndPreservesBothStores() {
        val now = System.currentTimeMillis()
        val oldV2 = """{"schemaVersion":3,"groups":[{"id":"g","name":"مجموعة","dhikrIds":["d1"],"createdAt":$now,"updatedAt":$now,"parentId":null,"position":0,"description":"","colorHex":"#2F8F78","includedGroupIds":[]}]}"""
        legacyPreferences.edit()
            .putString("custom_dhikr_groups_v2", oldV2)
            .putString("custom_dhikr_groups_v1", "[]")
            .putString("custom_dhikr_groups_v1_projection_sha256", "incorrect")
            .commit()

        assertThrows(IllegalStateException::class.java) { repository.loadTree() }
        assertEquals(oldV2, legacyPreferences.getString("custom_dhikr_groups_v2", null))
        assertEquals("[]", legacyPreferences.getString("custom_dhikr_groups_v1", null))
        assertEquals(null, preferences.getString(SharedPreferencesUserDhikrGroupRepository.KEY_GROUPS_V5, null))
    }

    @Test fun savesOnlyTheNewCanonicalStore() {
        val now = System.currentTimeMillis()
        val tree = UserDhikrGroupTree(listOf(
            UserDhikrGroup("a", "مجموعة أ", listOf("d1"), now, now, position = 0),
            UserDhikrGroup("b", "مجموعة ب", listOf("d2"), now, now, position = 1)
        ))
        repository.saveTree(tree)
        assertEquals(tree, repository.loadTree())
        assertNotNull(preferences.getString(SharedPreferencesUserDhikrGroupRepository.KEY_GROUPS_V5, null))
        assertEquals(null, legacyPreferences.getString("custom_dhikr_groups_v1", null))
        assertEquals(null, legacyPreferences.getString("custom_dhikr_groups_v2", null))
    }

    @Test fun canonicalV5RemainsUsableWhenLegacyProjectionHasChanged() {
        val now = System.currentTimeMillis()
        val canonical = UserDhikrGroupTree(listOf(
            UserDhikrGroup("current", "المجموعة الحالية", listOf("v13-d1"), now, now, position = 0)
        ))
        preferences.edit()
            .putString(SharedPreferencesUserDhikrGroupRepository.KEY_GROUPS_V5, UserDhikrGroupJsonCodec.encode(canonical))
            .commit()
        val oldV2 = """{"schemaVersion":3,"groups":[]}"""
        legacyPreferences.edit()
            .putString("custom_dhikr_groups_v1", "[]")
            .putString("custom_dhikr_groups_v2", oldV2)
            .putString("custom_dhikr_groups_v1_projection_sha256", "changed-after-migration")
            .commit()

        assertEquals(canonical, repository.loadTree())

        val edited = canonical.copy(groups = canonical.groups.map { it.copy(name = "تعديل المجموعة") })
        repository.saveTree(edited)
        assertEquals(edited, repository.loadTree())
        // The active V5 store stays writable; unverified legacy material is preserved, not deleted.
        assertEquals("[]", legacyPreferences.getString("custom_dhikr_groups_v1", null))
        assertEquals(oldV2, legacyPreferences.getString("custom_dhikr_groups_v2", null))
    }

    @Test fun corruptCanonicalDataFailsClosedWithoutRecreatingLegacyStorage() {
        preferences.edit().putString(SharedPreferencesUserDhikrGroupRepository.KEY_GROUPS_V5, "{broken").commit()
        assertThrows(org.json.JSONException::class.java) { repository.loadTree() }
        assertFalse(legacyPreferences.contains("custom_dhikr_groups_v1"))
        assertFalse(legacyPreferences.contains("custom_dhikr_groups_v2"))
    }
}
