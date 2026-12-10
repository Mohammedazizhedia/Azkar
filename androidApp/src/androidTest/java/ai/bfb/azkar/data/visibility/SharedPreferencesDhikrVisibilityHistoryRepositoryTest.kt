package ai.bfb.azkar.data.visibility

import ai.bfb.azkar.domain.visibility.DhikrVisibilityOperation
import ai.bfb.azkar.domain.visibility.DhikrVisibilityOperationKind
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesDhikrVisibilityHistoryRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val preferences = context.getSharedPreferences(
        SharedPreferencesDhikrVisibilityHistoryRepository.PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )
    private lateinit var repository: SharedPreferencesDhikrVisibilityHistoryRepository

    @Before
    fun setUp() {
        preferences.edit().clear().commit()
        repository = SharedPreferencesDhikrVisibilityHistoryRepository(context, preferences)
    }

    @After
    fun tearDown() {
        preferences.edit().clear().commit()
    }

    @Test
    fun visibilityHistoryRoundTripsUndoSnapshotsAndScope() {
        val expected = listOf(
            DhikrVisibilityOperation(
                id = "restore-1",
                kind = DhikrVisibilityOperationKind.RESTORE,
                collectionId = "morning",
                placementIds = listOf("a", "b"),
                scopeKey = "2026-12-10",
                occurredAtEpochMillis = 100L,
                previouslyHiddenPlacementIds = listOf("a"),
                previouslyDismissedPlacementIds = listOf("b"),
                undoneAtEpochMillis = 150L
            )
        )

        repository.save(expected)

        assertEquals(expected, repository.load())
    }

    @Test
    fun legacySchemaOneEntriesWithoutVisibilitySnapshotsRemainReadable() {
        val legacy = """{"schemaVersion":1,"operations":[{"id":"legacy-1","kind":"HIDE","collectionId":"morning","placementIds":["a"],"scopeKey":"2026-12-09","occurredAtEpochMillis":100}]}"""
        preferences.edit().putString("visibility_history_v1", legacy).commit()

        val loaded = repository.load()

        assertEquals(1, loaded.size)
        assertEquals("legacy-1", loaded.single().id)
        assertEquals(emptyList<String>(), loaded.single().previouslyHiddenPlacementIds)
        assertEquals(emptyList<String>(), loaded.single().previouslyDismissedPlacementIds)
    }

    @Test
    fun unsupportedSchemaIsRejectedWithoutChangingStoredPayload() {
        val unsupported = """{"schemaVersion":99,"operations":[]}"""
        preferences.edit().putString("visibility_history_v1", unsupported).commit()

        assertThrows(IllegalArgumentException::class.java) { repository.load() }
        assertEquals(unsupported, preferences.getString("visibility_history_v1", null))
    }

    @Test
    fun malformedHistoryIsNotSilentlyTreatedAsEmpty() {
        val malformed = "{not-json"
        preferences.edit().putString("visibility_history_v1", malformed).commit()

        assertThrows(org.json.JSONException::class.java) { repository.load() }
        assertEquals(malformed, preferences.getString("visibility_history_v1", null))
    }

    @Test
    fun historyLimitAndUniqueOperationIdsAreEnforcedBeforePersistence() {
        val valid = DhikrVisibilityOperation(
            id = "same",
            kind = DhikrVisibilityOperationKind.HIDE,
            collectionId = "morning",
            placementIds = listOf("a"),
            occurredAtEpochMillis = 100L
        )
        assertThrows(IllegalArgumentException::class.java) {
            repository.save(listOf(valid, valid))
        }
        val tooMany = (0..500).map { index ->
            valid.copy(id = "op-$index", placementIds = listOf("placement-$index"))
        }
        assertThrows(IllegalArgumentException::class.java) { repository.save(tooMany) }
        assertEquals(emptyList<DhikrVisibilityOperation>(), repository.load())
    }
}
