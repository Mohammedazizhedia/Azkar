package ai.bfb.azkar.data.groups

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.groups.CustomDhikrGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesCustomDhikrGroupRepositoryTest {
    private lateinit var repository: SharedPreferencesCustomDhikrGroupRepository
    private lateinit var context: Context

    @Before fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(SharedPreferencesCustomDhikrGroupRepository.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
        repository = SharedPreferencesCustomDhikrGroupRepository(context)
    }

    @Test fun savesUpdatesAndDeletesCustomGroup() {
        val now = System.currentTimeMillis()
        val group = CustomDhikrGroup("g1", "أذكاري", listOf("d1", "d2"), now, now)
        repository.upsert(group)
        assertEquals(group, repository.loadAll().single())
        val renamed = group.copy(name = "مجموعة جديدة", updatedAtEpochMillis = now + 1)
        repository.upsert(renamed)
        assertEquals("مجموعة جديدة", repository.loadAll().single().name)
        repository.delete("g1")
        assertTrue(repository.loadAll().isEmpty())
    }

    @Test fun preservesCustomGroupOrderAndReordersIt() {
        val now = System.currentTimeMillis()
        repository.upsert(CustomDhikrGroup("g1", "الأولى", listOf("d1"), now, now))
        repository.upsert(CustomDhikrGroup("g2", "الثانية", listOf("d2"), now, now))
        repository.reorder(listOf("g2", "g1"))
        assertEquals(listOf("g2", "g1"), repository.loadAll().map { it.id })
    }

    @Test fun editingGroupPreservesItsPositionAndPersistsAppearance() {
        val now = System.currentTimeMillis()
        repository.upsert(CustomDhikrGroup("g1", "الأولى", listOf("d1"), now, now))
        repository.upsert(CustomDhikrGroup("g2", "الثانية", listOf("d2"), now, now))
        repository.upsert(CustomDhikrGroup("g3", "الثالثة", listOf("d3"), now, now))

        repository.upsert(
            CustomDhikrGroup(
                id = "g2",
                name = "الثانية المعدلة",
                dhikrIds = listOf("d2", "d4"),
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now + 1,
                description = "وصف المجموعة",
                colorHex = "#3976B8"
            )
        )

        val groups = repository.loadAll()
        assertEquals(listOf("g1", "g2", "g3"), groups.map { it.id })
        assertEquals("وصف المجموعة", groups[1].description)
        assertEquals("#3976B8", groups[1].colorHex)
    }

    @Test fun loadsLegacyGroupsWithDefaultAppearance() {
        val now = System.currentTimeMillis()
        val legacy = org.json.JSONArray().put(
            org.json.JSONObject()
                .put("id", "legacy")
                .put("name", "مجموعة قديمة")
                .put("dhikrIds", org.json.JSONArray().put("d1"))
                .put("createdAt", now)
                .put("updatedAt", now)
        )
        context.getSharedPreferences(SharedPreferencesCustomDhikrGroupRepository.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit().putString("custom_dhikr_groups_v1", legacy.toString()).commit()

        val loaded = repository.loadAll().single()
        assertEquals("", loaded.description)
        assertEquals("#2F8F78", loaded.colorHex)
    }

    @Test fun rejectsDuplicateStoredGroupIdsWithoutClearingData() {
        val now = System.currentTimeMillis()
        fun legacyGroup(id: String) = org.json.JSONObject()
            .put("id", id)
            .put("name", "مجموعة")
            .put("dhikrIds", org.json.JSONArray().put("d1"))
            .put("createdAt", now)
            .put("updatedAt", now)
        val raw = org.json.JSONArray()
            .put(legacyGroup("duplicate"))
            .put(legacyGroup("duplicate"))
            .toString()
        val prefs = context.getSharedPreferences(
            SharedPreferencesCustomDhikrGroupRepository.PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )
        prefs.edit().putString("custom_dhikr_groups_v1", raw).commit()

        org.junit.Assert.assertThrows(IllegalStateException::class.java) {
            repository.loadAll()
        }
        assertEquals(raw, prefs.getString("custom_dhikr_groups_v1", null))
    }

    @Test fun rejectsDuplicateGroupNamesButAllowsRenamingTheSameGroup() {
        val now = System.currentTimeMillis()
        repository.upsert(CustomDhikrGroup("g1", "أذكار الصباح", listOf("d1"), now, now))
        repository.upsert(CustomDhikrGroup("g2", "أذكار المساء", listOf("d2"), now, now))

        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            repository.upsert(CustomDhikrGroup("g3", "أذكار الصباح", listOf("d3"), now, now))
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            repository.upsert(CustomDhikrGroup("g3", "أَذْكَارُ الْمَسَاءِ", listOf("d3"), now, now))
        }

        repository.upsert(repository.loadAll().first().copy(name = "صباحي", updatedAtEpochMillis = now + 1))
        assertEquals("صباحي", repository.loadAll().first().name)
        assertEquals(listOf("g1", "g2"), repository.loadAll().map { it.id })
    }

    @Test fun rejectsDuplicateMembersAndEmptyGroups() {
        val now = System.currentTimeMillis()
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            CustomDhikrGroup("g1", "مجموعة", listOf("d1", "d1"), now, now)
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            CustomDhikrGroup("g2", "مجموعة", emptyList(), now, now)
        }
    }
}
