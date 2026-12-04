package ai.bfb.azkar.data.widget

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.domain.widget.WidgetContentItem
import ai.bfb.azkar.domain.widget.WidgetContentKind
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesWidgetContentLibraryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val preferences = context.getSharedPreferences(
        SharedPreferencesWidgetContentLibrary.PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )
    private lateinit var repository: SharedPreferencesWidgetContentLibrary

    @Before
    fun setUp() {
        preferences.edit().clear().commit()
        repository = SharedPreferencesWidgetContentLibrary(context, preferences)
    }

    @After
    fun tearDown() {
        preferences.edit().clear().commit()
    }

    @Test
    fun savesLoadsUpdatesAndDeletesUserOwnedQuranText() {
        val original = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
        val item = WidgetContentItem(
            id = "quran-1",
            kind = WidgetContentKind.QURAN_VERSE,
            title = "البسملة",
            body = original,
            sourceOrReference = "إدخال المستخدم",
            createdAtEpochMillis = 100L,
            updatedAtEpochMillis = 100L
        )
        repository.upsert(item)
        assertEquals(original, repository.loadAll().single().body)

        repository.upsert(item.copy(body = "نص معدّل", updatedAtEpochMillis = 200L))
        assertEquals("نص معدّل", repository.loadAll().single().body)

        repository.delete(item.id)
        assertEquals(emptyList<WidgetContentItem>(), repository.loadAll())
    }

    @Test
    fun preservesPinnedAndManualSortOrder() {
        val later = WidgetContentItem(
            id = "later", kind = WidgetContentKind.DHIKR, title = "لاحق",
            body = "ذكر لاحق", createdAtEpochMillis = 1L, updatedAtEpochMillis = 2L,
            sortOrder = 2
        )
        val earlier = WidgetContentItem(
            id = "earlier", kind = WidgetContentKind.FREE_TEXT, title = "سابق",
            body = "تذكير سابق", createdAtEpochMillis = 1L, updatedAtEpochMillis = 3L,
            sortOrder = 1, isPinned = true
        )
        repository.upsert(later)
        repository.upsert(earlier)
        assertEquals(listOf("earlier", "later"), repository.loadAll().map { it.id })
        repository.delete("earlier")
        assertEquals(2, repository.loadAll().single().sortOrder)
    }

    @Test
    fun keepsWidgetContentInItsOwnPreferenceStore() {
        val counterPrefs = context.getSharedPreferences("azkar_preferences", Context.MODE_PRIVATE)
        counterPrefs.edit().putInt("progress_test", 7).commit()
        repository.upsert(
            WidgetContentItem(
                id = "dhikr-1",
                kind = WidgetContentKind.DHIKR,
                title = "ذكر",
                body = "سبحان الله",
                createdAtEpochMillis = 1L,
                updatedAtEpochMillis = 1L
            )
        )
        assertEquals(7, counterPrefs.getInt("progress_test", 0))
        assertNull(counterPrefs.getString("widget_content_items_v1", null))
    }
}
