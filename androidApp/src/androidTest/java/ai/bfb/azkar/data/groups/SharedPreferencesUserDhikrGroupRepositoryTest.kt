package ai.bfb.azkar.data.groups

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.groups.UserDhikrGroup
import ai.bfb.azkar.domain.groups.UserDhikrGroupTree
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesUserDhikrGroupRepositoryTest {
    private lateinit var context: Context
    private lateinit var preferences: android.content.SharedPreferences
    private lateinit var repository: SharedPreferencesUserDhikrGroupRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        preferences = context.getSharedPreferences(
            SharedPreferencesUserDhikrGroupRepository.PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )
        preferences.edit().clear().commit()
        repository = SharedPreferencesUserDhikrGroupRepository(context, preferences)
    }

    @Test
    fun readsLegacyV1GroupsWithoutChangingTheirStoredJson() {
        val now = System.currentTimeMillis()
        val raw = org.json.JSONArray().put(
            org.json.JSONObject()
                .put("id", "legacy")
                .put("name", "مجموعة قديمة")
                .put("dhikrIds", org.json.JSONArray().put("d1").put("d2"))
                .put("createdAt", now)
                .put("updatedAt", now + 1)
                .put("description", "وصف")
                .put("colorHex", "#123456")
        ).toString()
        preferences.edit().putString("custom_dhikr_groups_v1", raw).commit()

        val loaded = repository.loadTree().groups.single()
        assertEquals("legacy", loaded.id)
        assertEquals(listOf("d1", "d2"), loaded.dhikrIds)
        assertEquals("وصف", loaded.description)
        assertEquals("#123456", loaded.colorHex)
        assertEquals(raw, preferences.getString("custom_dhikr_groups_v1", null))
        assertTrue(preferences.getString(SharedPreferencesUserDhikrGroupRepository.KEY_GROUPS_V2, null) == null)
    }

    @Test
    fun savesCanonicalV2AndWritesLossyOnlyV1CompatibilityProjection() {
        val now = System.currentTimeMillis()
        val tree = UserDhikrGroupTree(listOf(
            UserDhikrGroup("root", "الرئيسية", listOf("d1"), now, now, position = 0),
            UserDhikrGroup("child", "فرعية", listOf("d2"), now, now, parentId = "root", position = 0),
            UserDhikrGroup("empty", "فارغة", emptyList(), now, now, position = 1)
        ))
        repository.saveTree(tree)

        assertEquals(tree, repository.loadTree())
        val legacy = SharedPreferencesCustomDhikrGroupRepository(context, preferences).loadAll()
        assertEquals(listOf("root"), legacy.map { it.id })
        assertEquals(listOf("d1", "d2"), legacy.single().dhikrIds)
        assertTrue(preferences.getString(SharedPreferencesUserDhikrGroupRepository.KEY_GROUPS_V2, null) != null)
    }

    @Test
    fun changedV1ProjectionFailsClosedAndPreservesBothVersions() {
        val now = System.currentTimeMillis()
        repository.saveTree(UserDhikrGroupTree(listOf(
            UserDhikrGroup("root", "الأصلية", listOf("d1"), now, now, position = 0)
        )))
        val originalV2 = preferences.getString(
            SharedPreferencesUserDhikrGroupRepository.KEY_GROUPS_V2, null
        )
        val changedV1 = org.json.JSONArray().put(
            org.json.JSONObject()
                .put("id", "root")
                .put("name", "تعديل من إصدار قديم")
                .put("dhikrIds", org.json.JSONArray().put("d1").put("d2"))
                .put("createdAt", now)
                .put("updatedAt", now + 1)
        ).toString()
        preferences.edit().putString("custom_dhikr_groups_v1", changedV1).commit()

        assertThrows(IllegalStateException::class.java) { repository.loadTree() }
        assertEquals(originalV2, preferences.getString(
            SharedPreferencesUserDhikrGroupRepository.KEY_GROUPS_V2, null
        ))
        assertEquals(changedV1, preferences.getString("custom_dhikr_groups_v1", null))
    }

    @Test
    fun v2WithoutProjectionFingerprintFailsClosed() {
        val now = System.currentTimeMillis()
        repository.saveTree(UserDhikrGroupTree(listOf(
            UserDhikrGroup("root", "مجموعة", listOf("d1"), now, now, position = 0)
        )))
        preferences.edit().remove(
            SharedPreferencesUserDhikrGroupRepository.KEY_GROUPS_V1_PROJECTION_SHA256
        ).commit()

        assertThrows(IllegalStateException::class.java) { repository.loadTree() }
        assertTrue(preferences.getString(
            SharedPreferencesUserDhikrGroupRepository.KEY_GROUPS_V2, null
        ) != null)
    }

    @Test
    fun corruptV2DoesNotFallBackToV1OrOverwriteLegacyData() {
        val now = System.currentTimeMillis()
        val legacy = org.json.JSONArray().put(
            org.json.JSONObject()
                .put("id", "legacy")
                .put("name", "قديمة")
                .put("dhikrIds", org.json.JSONArray().put("d1"))
                .put("createdAt", now)
                .put("updatedAt", now)
        ).toString()
        preferences.edit()
            .putString("custom_dhikr_groups_v1", legacy)
            .putString(SharedPreferencesUserDhikrGroupRepository.KEY_GROUPS_V2, "{broken")
            .commit()

        assertThrows(org.json.JSONException::class.java) { repository.loadTree() }
        assertEquals(legacy, preferences.getString("custom_dhikr_groups_v1", null))
        assertEquals("{broken", preferences.getString(SharedPreferencesUserDhikrGroupRepository.KEY_GROUPS_V2, null))
    }
}
