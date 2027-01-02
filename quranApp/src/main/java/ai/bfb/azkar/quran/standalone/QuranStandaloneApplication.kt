package ai.bfb.azkar.quran.standalone

import android.app.Application
import android.os.Process
import androidx.work.Configuration
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Explicit WorkManager configuration plus persistent last-crash capture.
 *
 * The launcher gate displays the saved report on the next start, before the
 * main Quran activity is entered again.
 */
class QuranStandaloneApplication : Application(), Configuration.Provider {
    private val crashReportFile: File
        get() = File(filesDir, "last_startup_crash.txt")

    override fun onCreate() {
        super.onCreate()
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching {
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS Z", Locale.US).format(Date())
                val report = buildString {
                    appendLine("Quran standalone crash report")
                    appendLine("Time: $timestamp")
                    appendLine("Package: $packageName")
                    appendLine("Thread: ${thread.name} (id=${thread.id})")
                    appendLine("Android: ${android.os.Build.VERSION.RELEASE} (SDK ${android.os.Build.VERSION.SDK_INT})")
                    appendLine("Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}")
                    appendLine()
                    error.printStackTrace(java.io.PrintWriter(java.io.StringWriter()).also { writer ->
                        // The full stack trace is appended below using a StringWriter.
                    })
                    val trace = java.io.StringWriter()
                    error.printStackTrace(java.io.PrintWriter(trace))
                    append(trace.toString())
                }
                crashReportFile.writeText(report)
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
