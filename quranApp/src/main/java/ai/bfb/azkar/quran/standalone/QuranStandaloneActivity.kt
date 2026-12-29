package ai.bfb.azkar.quran.standalone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import ai.bfb.azkar.domain.quran.QuranPlanKind
import ai.bfb.azkar.domain.quran.QuranPlanStatus
import ai.bfb.azkar.domain.quran.QuranStudyPlan
import ai.bfb.azkar.quran.ui.QuranAppTheme
import ai.bfb.azkar.quran.ui.QuranCenter
import ai.bfb.azkar.quran.ui.QuranCenterDestination
import ai.bfb.azkar.quran.ui.QuranCenterOverviewScreen
import ai.bfb.azkar.quran.ui.QuranCentersDashboard
import ai.bfb.azkar.quran.ui.QuranPlanEditorDialog
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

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
                val scope = rememberCoroutineScope()
                var summary by remember { mutableStateOf(StandaloneCenterSummary()) }
                var plans by remember { mutableStateOf<List<QuranStudyPlan>>(emptyList()) }
                var selectedCenter by remember { mutableStateOf<QuranCenterDestination?>(null) }
                var readerOpen by remember { mutableStateOf(false) }
                var editorKind by remember { mutableStateOf<QuranPlanKind?>(null) }
                var loadError by remember { mutableStateOf<String?>(null) }

                suspend fun refreshCenterData() {
                    try {
                        plans = host.studyRepository.plans()
                        val mastery = host.studyRepository.mastery()
                        val attempts = host.studyRepository.tasmeeAttempts()
                        val topics = host.studyRepository.topics()
                        summary = StandaloneCenterSummary(
                            plans = plans.size,
                            activePlans = plans.count { it.status == QuranPlanStatus.ACTIVE },
                            masteredAyahs = mastery.size,
                            dueReviews = mastery.count {
                                it.nextReviewAtEpochMillis?.let { due -> due <= System.currentTimeMillis() } == true
                            },
                            tasmeeAttempts = attempts.size,
                            topics = topics.size
                        )
                        loadError = null
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (failure: Exception) {
                        loadError = failure.message ?: "تعذر تحميل بيانات مراكز القرآن."
                    }
                }

                LaunchedEffect(host) { refreshCenterData() }
                BackHandler(enabled = editorKind != null) { editorKind = null }
                BackHandler(enabled = editorKind == null && selectedCenter != null) { selectedCenter = null }
                BackHandler(enabled = editorKind == null && selectedCenter == null && readerOpen) { readerOpen = false }

                val center = selectedCenter
                if (readerOpen && center == null) {
                    QuranStandaloneReaderScreen(
                        host = host,
                        onBack = { readerOpen = false },
                        onOpenCenter = { selectedCenter = it }
                    )
                } else if (center == null) {
                    QuranCentersDashboard(
                        onOpenCenter = {
                            if (it == QuranCenterDestination.MUSHAF) readerOpen = true
                            else selectedCenter = it
                        },
                        statusSummary = loadError ?: summary.dashboardLabel()
                    )
                } else {
                    val kind = center.toPlanKind()
                    val relevantPlans = plans.filter { kind != null && it.kind == kind }
                    QuranCenterOverviewScreen(
                        center = center.toOverviewCenter(),
                        onBack = { selectedCenter = null },
                        statusSummary = loadError ?: summary.forCenter(center),
                        savedPlans = relevantPlans.map { it.title },
                        onCreatePlan = if (kind == null) null else ({ editorKind = kind })
                    )
                }

                editorKind?.let { kind ->
                    val now = System.currentTimeMillis()
                    QuranPlanEditorDialog(
                        kind = kind,
                        today = host.calendarTime.operationalDate(now),
                        nowEpochMillis = now,
                        onDismiss = { editorKind = null },
                        onSave = { plan ->
                            scope.launch {
                                try {
                                    host.studyRepository.savePlan(plan)
                                    refreshCenterData()
                                    editorKind = null
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (failure: Exception) {
                                    loadError = failure.message ?: "تعذر حفظ الخطة."
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

private fun QuranCenterDestination.toPlanKind(): QuranPlanKind? = when (this) {
    QuranCenterDestination.WIRD -> QuranPlanKind.WIRD
    QuranCenterDestination.KHATMAH -> QuranPlanKind.KHATMAH
    QuranCenterDestination.HIFZ -> QuranPlanKind.HIFZ
    QuranCenterDestination.MURAJAAH -> QuranPlanKind.MURAJAAH
    else -> null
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
