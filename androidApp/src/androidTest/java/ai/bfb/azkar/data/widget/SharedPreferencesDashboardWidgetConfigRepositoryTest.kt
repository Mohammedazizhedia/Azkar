package ai.bfb.azkar.data.widget

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.widget.DashboardWidgetConfig
import ai.bfb.azkar.domain.widget.DashboardWidgetBackground
import ai.bfb.azkar.domain.widget.DashboardWidgetElement
import ai.bfb.azkar.domain.widget.DashboardWidgetLayout
import ai.bfb.azkar.domain.widget.DashboardWidgetTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesDashboardWidgetConfigRepositoryTest {
    private lateinit var context: Context
    private lateinit var repository: SharedPreferencesDashboardWidgetConfigRepository

    @Before fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(
            SharedPreferencesDashboardWidgetConfigRepository.PREFERENCES_NAME, Context.MODE_PRIVATE
        ).edit().clear().commit()
        repository = SharedPreferencesDashboardWidgetConfigRepository(context)
    }

    @Test fun multipleInstancesKeepIndependentConfiguration() {
        val first = DashboardWidgetConfig(
            appWidgetId = 101,
            layout = DashboardWidgetLayout.COMPACT,
            theme = DashboardWidgetTheme.MOONLIT_INDIGO,
            elements = listOf(DashboardWidgetElement.CLOCK)
        )
        val second = DashboardWidgetConfig(
            appWidgetId = 202,
            layout = DashboardWidgetLayout.EXPANDED,
            theme = DashboardWidgetTheme.SMOKE_GLASS,
            elements = listOf(DashboardWidgetElement.PRAYER_TIMES, DashboardWidgetElement.COUNTDOWN, DashboardWidgetElement.PRAYER_ACCOUNTABILITY, DashboardWidgetElement.QURAN_WIRD_PROGRESS),
            selectedContentIds = listOf("personal-reminder"),
            linkedDhikrPlacementId = "morning-ayat-al-kursi",
            backgroundStyle = DashboardWidgetBackground.GLASS,
            backgroundOpacityPercent = 64
        )
        repository.save(first)
        repository.save(second)
        assertEquals(first, repository.load(101))
        assertEquals(second, repository.load(202))
    }

    @Test fun deletingOneInstanceDoesNotDeleteAnother() {
        repository.save(DashboardWidgetConfig(appWidgetId = 101))
        repository.save(DashboardWidgetConfig(appWidgetId = 202))
        repository.delete(101)
        assertEquals(null, repository.load(101))
        assertEquals(202, repository.load(202)?.appWidgetId)
    }
}
