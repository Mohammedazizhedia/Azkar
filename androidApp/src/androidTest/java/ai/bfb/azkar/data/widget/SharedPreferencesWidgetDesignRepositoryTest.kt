package ai.bfb.azkar.data.widget

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.widget.DashboardWidgetConfig
import ai.bfb.azkar.domain.widget.DashboardWidgetElement
import ai.bfb.azkar.domain.widget.DashboardWidgetLayout
import ai.bfb.azkar.domain.widget.DashboardWidgetTheme
import ai.bfb.azkar.domain.widget.WidgetDesign
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesWidgetDesignRepositoryTest {
    private lateinit var context: Context
    private lateinit var repository: SharedPreferencesWidgetDesignRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(
            SharedPreferencesWidgetDesignRepository.PREFERENCES_NAME,
            Context.MODE_PRIVATE
        ).edit().clear().commit()
        repository = SharedPreferencesWidgetDesignRepository(context)
    }

    @Test
    fun multipleSavedDesignsRoundTripWithIndependentConfigurations() {
        val first = WidgetDesign(
            id = "design-clock",
            name = "Clock",
            config = DashboardWidgetConfig(
                appWidgetId = 0,
                layout = DashboardWidgetLayout.COMPACT,
                theme = DashboardWidgetTheme.MOONLIT_INDIGO,
                elements = listOf(DashboardWidgetElement.CLOCK)
            )
        )
        val second = WidgetDesign(
            id = "design-prayers",
            name = "Prayer board",
            config = DashboardWidgetConfig(
                appWidgetId = 0,
                layout = DashboardWidgetLayout.EXPANDED,
                theme = DashboardWidgetTheme.SMOKE_GLASS,
                elements = listOf(DashboardWidgetElement.PRAYER_TIMES, DashboardWidgetElement.COUNTDOWN),
                selectedContentIds = listOf("saved-reminder")
            )
        )

        repository.save(first)
        repository.save(second)

        assertEquals(listOf(first, second), repository.loadAll())
    }

    @Test
    fun updatingOneDesignDoesNotOverwriteAnotherDesign() {
        val first = WidgetDesign(
            id = "design-one",
            name = "One",
            config = DashboardWidgetConfig(appWidgetId = 0, elements = listOf(DashboardWidgetElement.CLOCK))
        )
        val second = WidgetDesign(
            id = "design-two",
            name = "Two",
            config = DashboardWidgetConfig(appWidgetId = 0, elements = listOf(DashboardWidgetElement.PRAYER_TIMES))
        )
        repository.save(first)
        repository.save(second)

        val updated = first.copy(
            name = "One updated",
            config = first.config.copy(theme = DashboardWidgetTheme.EMERALD_SANCTUARY)
        )
        repository.save(updated)

        assertEquals(listOf(updated, second), repository.loadAll())
    }

    @Test
    fun deletingOneDesignLeavesOtherDesignAvailable() {
        val first = WidgetDesign(
            id = "design-one",
            name = "One",
            config = DashboardWidgetConfig(appWidgetId = 0)
        )
        val second = WidgetDesign(
            id = "design-two",
            name = "Two",
            config = DashboardWidgetConfig(
                appWidgetId = 0,
                theme = DashboardWidgetTheme.DAWN_SANDSTONE,
                elements = listOf(DashboardWidgetElement.HIJRI_DATE)
            )
        )
        repository.save(first)
        repository.save(second)

        repository.delete(first.id)

        assertEquals(listOf(second), repository.loadAll())
    }
}
