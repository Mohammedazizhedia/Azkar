package ai.bfb.azkar.quran.standalone

import android.app.Application
import android.os.Process
import androidx.work.Configuration
import androidx.work.WorkManager
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Owns WorkManager initialization and preserves fatal startup reports so the
 * launcher gate can show the actual failure on the next app start.
 */
class QuranStandaloneApplication : Application(), Configuration.Provider {
    private val crashReportFile: File
        get() = File(filesDir, "last_startup_crash.txt")

    override fun onCreate() {
        super.onCreate()
        installCrashReportHandler()

        // The manifest explicitly removes WorkManager's AndroidX Startup
        // initializer. Configuration.Provider alone does not initialize it;
        // initialize it here before the launcher can construct host services.
        WorkManager.initialize(this, workManagerConfiguration)
    }

    private fun installCrashReportHandler() {
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching {
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS Z", Locale.US).format(Date())
                val trace = java.io.StringWriter()
                error.printStackTrace(java.io.PrintWriter(trace))
                crashReportFile.writeText(
                    buildString {
                        appendLine("Quran standalone crash report")
                        appendLine("Time: $timestamp")
                        appendLine("Package: $packageName")
                        appendLine("Thread: ${thread.name} (id=${thread.id})")
                        appendLine("Android: ${android.os.Build.VERSION.RELEASE} (SDK ${android.os.Build.VERSION.SDK_INT})")
                        appendLine("Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}")
                        appendLine()
                        append(trace.toString())
                    }
                )
            }
            if (previousHandler != null) {
                previousHandler.uncaughtException(thread, error)
            } else {
                Process.killProcess(Process.myPid())
                kotlin.system.exitProcess(10)
            }
        }
    }

    fun lastCrashReport(): String? =
        runCatching { crashReportFile.takeIf { it.isFile }?.readText() }.getOrNull()

    fun clearLastCrashReport() {
        runCatching { crashReportFile.delete() }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()
}
