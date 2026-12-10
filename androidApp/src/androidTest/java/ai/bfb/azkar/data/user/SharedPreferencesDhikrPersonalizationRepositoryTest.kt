package ai.bfb.azkar.data.user

import ai.bfb.azkar.Dhikr
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesDhikrPersonalizationRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val preferences = context.getSharedPreferences(
        "azkar_dhikr_personalization",
        Context.MODE_PRIVATE
    )
    private lateinit var repository: SharedPreferencesDhikrPersonalizationRepository

    @Before
    fun setUp() {
        preferences.edit().clear().commit()
        repository = SharedPreferencesDhikrPersonalizationRepository(context)
    }

    @After
    fun tearDown() {
        preferences.edit().clear().commit()
    }

    private fun dhikr(id: String, title: String = "Original $id") = Dhikr(
        id = id,
        title = title,
        text = "Original text",
        virtue = "Original virtue",
        source = "Original source",
        initialTarget = 3,
        categoryId = "morning"
    )

    @Test
    fun userEditsOverrideOnlyTheirMatchingDhikrAndSurviveRepositoryRecreation() {
        val original = dhikr("a")
        repository.save(original.copy(
            title = "Edited title",
            text = "Edited text",
            virtue = "Edited virtue",
            source = "Edited source"
        ))

        val recreated = SharedPreferencesDhikrPersonalizationRepository(context)

        assertEquals(
            original.copy(
                title = "Edited title",
                text = "Edited text",
                virtue = "Edited virtue",
                source = "Edited source"
            ),
            recreated.apply(original)
        )
        assertEquals(dhikr("b"), recreated.apply(dhikr("b")))
    }

    @Test
    fun orderingPersistsPerCategoryAndMergesOnlyMovedSlots() {
        val items = listOf(dhikr("a"), dhikr("b"), dhikr("c"), dhikr("d"))
        repository.saveOrder("morning", listOf("a", "b", "c", "d"))
        repository.saveOrder("morning", listOf("d", "b"))

        assertEquals(listOf("a", "d", "c", "b"), repository.ordered("morning", items).map { it.id })
        assertEquals(listOf("a", "b", "c", "d"), repository.ordered("evening", items).map { it.id })
    }

    @Test
    fun subgroupInheritsLegacyParentOrderBeforeSavingIndependentOrder() {
        val items = listOf(
            dhikr("a").copy(subgroupId = "one"),
            dhikr("b").copy(subgroupId = "two"),
            dhikr("c").copy(subgroupId = "one")
        )
        repository.saveOrder("morning", listOf("c", "b", "a"))

        val inherited = repository.ordered("morning::subgroup::one", listOf(items[0], items[2]))
        assertEquals(listOf("c", "a"), inherited.map { it.id })

        repository.saveOrder("morning::subgroup::one", listOf("a", "c"))
        assertEquals(listOf("a", "c"), repository.ordered("morning::subgroup::one", listOf(items[0], items[2])).map { it.id })
        assertEquals(listOf("c", "b", "a"), repository.ordered("morning", listOf(dhikr("a"), dhikr("b"), dhikr("c"))).map { it.id })
    }
}
