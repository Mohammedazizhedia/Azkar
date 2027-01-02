package ai.bfb.azkar.quran.standalone

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** Starts the main app only when there is no unreported fatal crash. */
class QuranStandaloneGateActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as QuranStandaloneApplication
        val report = app.lastCrashReport()
        if (report.isNullOrBlank()) {
            openQuran()
            return
        }
        setContent {
            MaterialTheme {
                CrashReportScreen(
                    report = report,
                    onRetry = {
                        app.clearLastCrashReport()
                        openQuran()
                    }
                )
            }
        }
    }

    private fun openQuran() {
        startActivity(Intent(this, QuranStandaloneActivity::class.java))
        finish()
    }
}

@Composable
private fun CrashReportScreen(report: String, onRetry: () -> Unit) {
    val context = LocalContext.current
    Surface {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("تم رصد عطل عند تشغيل المصحف", style = MaterialTheme.typography.headlineSmall)
            Text(
                "التقرير محفوظ داخل التطبيق. انسخه وأرسله هنا حتى نصلح السبب الفعلي بدل التخمين.",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Quran crash report", report))
                }
            ) {
                Text("نسخ تقرير العطل")
            }
            OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onRetry) {
                Text("محاولة تشغيل المصحف مرة أخرى")
            }
            Text(
                report,
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
