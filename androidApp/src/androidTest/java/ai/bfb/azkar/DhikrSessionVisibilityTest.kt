package ai.bfb.azkar

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DhikrSessionVisibilityTest {
    @Test fun reopeningListClearsOnlyTemporaryVisibilityKeys() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("azkar_visibility_test", Context.MODE_PRIVATE)
        val hiddenKey = "hidden_completed_test"
        val dismissedKey = "dismissed_completed_test"
        val progressKey = "counter_progress_test"
        val eventsKey = "counter_events_test"
        try {
            prefs.edit()
                .putStringSet(hiddenKey, setOf("dhikr-a", "dhikr-b"))
                .putStringSet(dismissedKey, setOf("dhikr-c"))
                .putInt(progressKey, 7)
                .putString(eventsKey, "[{event}]")
                .commit()

            clearCompletedDhikrVisibility(prefs, hiddenKey, dismissedKey)

            assertEquals(null, prefs.getStringSet(hiddenKey, null))
            assertEquals(null, prefs.getStringSet(dismissedKey, null))
            assertEquals(7, prefs.getInt(progressKey, 0))
            assertEquals("[{event}]", prefs.getString(eventsKey, null))
        } finally {
            prefs.edit().clear().commit()
        }
    }
}
