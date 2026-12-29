package ai.bfb.azkar.quran.standalone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ai.bfb.azkar.quran.ui.QuranAppTheme
import ai.bfb.azkar.quran.ui.QuranCenter
import ai.bfb.azkar.quran.ui.QuranCenterDestination
import ai.bfb.azkar.quran.ui.QuranCenterOverviewScreen
import ai.bfb.azkar.quran.ui.QuranCentersDashboard

class QuranStandaloneActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuranAppTheme {
                var selectedCenter by remember { mutableStateOf<QuranCenterDestination?>(null) }
                BackHandler(enabled = selectedCenter != null) { selectedCenter = null }
                val center = selectedCenter
                if (center == null) {
                    QuranCentersDashboard(onOpenCenter = { selectedCenter = it })
                } else {
                    QuranCenterOverviewScreen(
                        center = center.toOverviewCenter(),
                        onBack = { selectedCenter = null }
                    )
                }
            }
        }
    }
}

private fun QuranCenterDestination.toOverviewCenter(): QuranCenter = when (this) {
    QuranCenterDestination.MUSHAF -> QuranCenter.MUSHAF
    QuranCenterDestination.WIRD -> QuranCenter.WIRD
    QuranCenterDestination.KHATMAH -> QuranCenter.KHATMAH
    QuranCenterDestination.HIFZ -> QuranCenter.HIFZ
    QuranCenterDestination.MURAJAAH -> QuranCenter.MURAJAAH
    QuranCenterDestination.TASMEE -> QuranCenter.TASmee
    QuranCenterDestination.TAFSIR,
    QuranCenterDestination.TRANSLATIONS,
    QuranCenterDestination.WORD_MEANINGS -> QuranCenter.TAFSIR
    QuranCenterDestination.TOPICS -> QuranCenter.TOPICS
    QuranCenterDestination.RECITATIONS -> QuranCenter.AUDIO
    QuranCenterDestination.DOWNLOADS -> QuranCenter.DOWNLOADS
    QuranCenterDestination.PERSONAL_LIBRARY -> QuranCenter.LIBRARY
    QuranCenterDestination.STATISTICS -> QuranCenter.REPORTS
    QuranCenterDestination.SETTINGS -> QuranCenter.SETTINGS
}
