package ai.bfb.azkar.data.user

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ai.bfb.azkar.Dhikr
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesDhikrPersonalizationRepositoryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val preferences by lazy {
        context.getSharedPreferences("azkar_dhikr_personalization", Context.MODE_PRIVATE)
    }

    @Before
    fun clearPreferences() {
        check(preferences.edit().clear().commit())
    }

    @Test
    fun savesAndRestoresWhenToSayPersonalization() {
        val repository = SharedPreferencesDhikrPersonalizationRepository(context)
        val original = Dhikr(
            id = "placement-1",
            title = "ذكر رقم 1",
            text = "نص الذكر",
            virtue = "الفائدة",
            source = "المصدر",
            initialTarget = 3,
            timingNoteAr = "عند رؤية الهلال"
        )
        repository.save(original.copy(timingNoteAr = "عند دخول شهر رمضان"))
        val restored = SharedPreferencesDhikrPersonalizationRepository(context).apply(original)
        assertEquals("عند دخول شهر رمضان", restored.timingNoteAr)
    }

    @Test
    fun legacyPersonalizationWithoutTimingKeepsImportedSourceTiming() {
        preferences.edit()
            .putString("edit-placement-2", """{"title":"عنوان شخصي"}""")
            .commit()
        val original = Dhikr(
            id = "placement-2",
            title = "العنوان الأصلي",
            text = "نص الذكر",
            virtue = "",
            source = "",
            initialTarget = 1,
            timingNoteAr = "بعد صلاة الفجر"
        )
        val restored = SharedPreferencesDhikrPersonalizationRepository(context).apply(original)
        assertEquals("عنوان شخصي", restored.title)
        assertEquals("بعد صلاة الفجر", restored.timingNoteAr)
    }
}
