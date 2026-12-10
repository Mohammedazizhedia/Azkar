package ai.bfb.azkar.data.user

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.content.DhikrCountOrigin
import ai.bfb.azkar.domain.content.IjtihadiCountRule
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesIjtihadiCountRulesRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val preferences = context.getSharedPreferences(
        SharedPreferencesIjtihadiCountRulesRepository.PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )

    @Before
    fun setUp() {
        preferences.edit().clear().commit()
    }

    @After
    fun tearDown() {
        preferences.edit().clear().commit()
    }

    @Test
    fun rulesRoundTripAcrossRepositoryInstances() {
        val rules = listOf(
            IjtihadiCountRule("global-seven", 7, 11),
            IjtihadiCountRule("morning-one", 1, 3, setOf("morning"))
        )
        SharedPreferencesIjtihadiCountRulesRepository(context, preferences).saveRules(rules)
        assertEquals(rules, SharedPreferencesIjtihadiCountRulesRepository(context, preferences).loadRules())
    }

    @Test
    fun placementOverridesAreIndependentAndCanBeCleared() {
        val first = SharedPreferencesIjtihadiCountRulesRepository(context, preferences)
        first.savePlacementOverride("morning-dhikr", 13)
        first.savePlacementOverride("evening-dhikr", 100)

        val second = SharedPreferencesIjtihadiCountRulesRepository(context, preferences)
        assertEquals(mapOf("morning-dhikr" to 13, "evening-dhikr" to 100), second.loadPlacementOverrides())
        second.savePlacementOverride("morning-dhikr", null)
        assertEquals(mapOf("evening-dhikr" to 100), first.loadPlacementOverrides())
    }

    @Test
    fun resolutionUsesPlacementThenRuleThenLegacySourceThenOriginal() {
        val repository = SharedPreferencesIjtihadiCountRulesRepository(context, preferences)
        repository.saveRules(
            listOf(
                IjtihadiCountRule("global-seven", 7, 11),
                IjtihadiCountRule("morning-subgroup-seven", 7, 13, setOf("morning-subgroup"))
            )
        )
        assertEquals(
            13,
            repository.resolve(7, setOf("morning", "morning-subgroup"), "morning-1", 9, mapOf("morning" to 1, "morning-subgroup" to 2)).effectiveCount
        )
        assertEquals(
            11,
            repository.resolve(7, setOf("morning"), "morning-2", 9, mapOf("morning" to 1)).effectiveCount
        )
        assertEquals(
            9,
            repository.resolve(3, setOf("morning", "morning-subgroup"), "morning-1", 9, mapOf("morning" to 1, "morning-subgroup" to 2)).effectiveCount
        )
        repository.savePlacementOverride("morning-1", 15)
        val resolved = repository.resolve(7, setOf("morning", "morning-subgroup"), "morning-1", 9, mapOf("morning" to 1, "morning-subgroup" to 2))
        assertEquals(15, resolved.effectiveCount)
        assertEquals(DhikrCountOrigin.PLACEMENT_OVERRIDE, resolved.origin)
    }

    @Test
    fun copiedPlacementReceivesIndependentSnapshotOfSourceActiveCount() {
        val repository = SharedPreferencesIjtihadiCountRulesRepository(context, preferences)
        repository.savePlacementOverride("source-placement", 11)
        repository.initializeCopiedPlacementOverride("copied-placement", 11)

        repository.savePlacementOverride("source-placement", 15)
        assertEquals(15, repository.loadPlacementOverrides()["source-placement"])
        assertEquals(11, repository.loadPlacementOverrides()["copied-placement"])

        repository.savePlacementOverride("copied-placement", 13)
        assertEquals(15, repository.loadPlacementOverrides()["source-placement"])
        assertEquals(13, repository.loadPlacementOverrides()["copied-placement"])
    }

    @Test
    fun malformedOverridePayloadIsNotSilentlyOverwritten() {
        preferences.edit().putString("placement_overrides_v1", "{broken").commit()
        val repository = SharedPreferencesIjtihadiCountRulesRepository(context, preferences)
        assertThrows(IllegalStateException::class.java) {
            repository.savePlacementOverride("morning-1", 7)
        }
        assertEquals("{broken", preferences.getString("placement_overrides_v1", null))
    }

    @Test
    fun conflictingRulesAreRejectedBeforePersistence() {
        val repository = SharedPreferencesIjtihadiCountRulesRepository(context, preferences)
        assertThrows(IllegalArgumentException::class.java) {
            repository.saveRules(
                listOf(
                    IjtihadiCountRule("first", 7, 9, setOf("morning", "sleep")),
                    IjtihadiCountRule("second", 7, 11, setOf("morning", "evening"))
                )
            )
        }
        assertEquals(emptyList<IjtihadiCountRule>(), repository.loadRules())
    }
}
