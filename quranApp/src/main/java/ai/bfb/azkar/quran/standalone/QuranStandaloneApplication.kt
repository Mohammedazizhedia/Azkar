package ai.bfb.azkar.quran.standalone

import android.app.Application
import androidx.work.Configuration

/**
 * Explicit WorkManager configuration for the standalone Quran process.
 *
 * The launcher activity creates repositories that use WorkManager during its first
 * composition. Providing the configuration through AndroidX Startup guarantees that
 * WorkManager is initialized before those repositories are constructed.
 */
class QuranStandaloneApplication : Application(), Configuration.Provider {
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()
}
