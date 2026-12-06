package ai.bfb.azkar.data.quran

import androidx.test.core.app.ApplicationProvider
import android.content.Context
import ai.bfb.azkar.domain.quran.QuranAyahReflection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SharedPreferencesQuranAyahReflectionRepositoryTest {
    @Test fun savesReadsUpdatesAndDeletesReflectionAcrossRepositoryInstances() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("azkar_quran_reflections", Context.MODE_PRIVATE).edit().clear().commit()
        val first = SharedPreferencesQuranAyahReflectionRepository(context)
        val original = QuranAyahReflection(
            id = "reflection-persistence-test",
            surahNumber = 18,
            ayahNumber = 10,
            text = "تأمل شخصي",
            createdAtEpochMillis = 100L,
            updatedAtEpochMillis = 100L
        )
        first.save(original)

        val reopened = SharedPreferencesQuranAyahReflectionRepository(context)
        assertEquals("تأمل شخصي", reopened.forAyah(18, 10).single().text)

        reopened.save(original.copy(text = "تأمل محدث", updatedAtEpochMillis = 200L))
        assertEquals("تأمل محدث", first.forAyah(18, 10).single().text)

        first.delete(original.id)
        assertTrue(reopened.forAyah(18, 10).isEmpty())
    }
}
