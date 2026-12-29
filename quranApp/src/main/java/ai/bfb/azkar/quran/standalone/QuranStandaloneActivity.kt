package ai.bfb.azkar.quran.standalone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ai.bfb.azkar.quran.ui.QuranAppTheme
import ai.bfb.azkar.quran.ui.QuranCenter
import ai.bfb.azkar.quran.ui.QuranCenterOverviewScreen
import ai.bfb.azkar.quran.ui.QuranHomeScreen

class QuranStandaloneActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuranAppTheme {
                var selectedCenter by remember { mutableStateOf<QuranCenter?>(null) }
                BackHandler(enabled = selectedCenter != null) { selectedCenter = null }
                val center = selectedCenter
                if (center == null) {
                    QuranHomeScreen(onOpenCenter = { selectedCenter = it })
                } else {
                    QuranCenterOverviewScreen(center = center, onBack = { selectedCenter = null })
                }
            }
        }
    }
}
