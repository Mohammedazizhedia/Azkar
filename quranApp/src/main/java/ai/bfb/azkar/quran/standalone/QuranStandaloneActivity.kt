package ai.bfb.azkar.quran.standalone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ai.bfb.azkar.quran.ui.QuranAppTheme
import ai.bfb.azkar.quran.ui.QuranCenter
import ai.bfb.azkar.quran.ui.QuranCenterDestination
import ai.bfb.azkar.quran.ui.QuranCenterOverviewScreen
import ai.bfb.azkar.quran.ui.QuranCentersDashboard

private data class StandaloneCenterSummary(
    val plans: Int = 0,
    val activePlans: Int = 0,
    val masteredAyahs: Int = 0,
    val dueReviews: Int = 0,
    val tasmeeAttempts: Int = 0,
    val topics: Int = 0
) {
    fun dashboardLabel(): String =
        "الخطط النشطة $activePlans / $plans  •  مراجعات مستحقة $dueReviews  •  جلسات التسميع $tasmeeAttempts"

    fun forCenter(center: QuranCenterDestination): String? = when (center) {
        QuranCenterDestination.WIRD, QuranCenterDestination.KHATMAH ->
            "المحفوظ محليًا: $plans خطة • النشطة: $activePlans"
        QuranCenterDestination.HIFZ, QuranCenterDestination.MURAJAAH ->
            "مواضع الحفظ المسجلة: $masteredAyahs • مراجعات مستحقة: $dueReviews"
        QuranCenterDestination.TASMEE -> "جلسات التسميع المسجلة: $tasmeeAttempts"
        QuranCenterDestination.TOPICS -> "موضوعاتك المحفوظة: $topics"
        else -> null
    }
}

class QuranStandaloneActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuranAppTheme {
                val host = remember { QuranStandaloneHostServices(applicationContext) }
                var summary by remember { mutableStateOf(StandaloneCenterSummary()) }
                var selectedCenter by remember { mutableStateOf<QuranCenterDestination?>(null) }

                LaunchedEffect(host) {
                    val plans = host.studyRepository.plans()
                    val mastery = host.studyRepository.mastery()
                    val attempts = host.studyRepository.tasmeeAttempts()
                    val topics = host.studyRepository.topics()
                    summary = StandaloneCenterSummary(
                        plans = plans.size,
                        activePlans = plans.count { it.status.name == "ACTIVE" },
                        masteredAyahs = mastery.size,
                        dueReviews = mastery.count {
                            it.nextReviewAtEpochMillis?.let { due -> due <= System.currentTimeMillis() } == true
                        },
                        tasmeeAttempts = attempts.size,
                        topics = topics.size
                    )
                }

                BackHandler(enabled = selectedCenter != null) { selectedCenter = null }
                val center = selectedCenter
                if (center == null) {
                    QuranCentersDashboard(
                        onOpenCenter = { selectedCenter = it },
                        statusSummary = summary.dashboardLabel()
                    )
                } else {
                    QuranCenterOverviewScreen(
                        center = center.toOverviewCenter(),
                        onBack = { selectedCenter = null },
                        statusSummary = summary.forCenter(center)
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
