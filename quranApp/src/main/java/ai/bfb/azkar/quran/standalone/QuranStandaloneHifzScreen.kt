package ai.bfb.azkar.quran.standalone

import ai.bfb.azkar.data.quranws.QuranWsHafsTextSource
import ai.bfb.azkar.domain.quran.QuranAyahReference
import ai.bfb.azkar.domain.quran.QuranHifzMastery
import ai.bfb.azkar.domain.quran.QuranMaskMode
import ai.bfb.azkar.domain.quran.QuranMemorizationSession
import ai.bfb.azkar.domain.quran.QuranStudyCenterEngine
import ai.bfb.azkar.domain.quran.QuranSurahCatalog
import ai.bfb.azkar.domain.quran.QuranWordMask
import ai.bfb.azkar.quran.ui.QuranHifzCenterScreen
import ai.bfb.azkar.quran.ui.QuranHifzEntryDialog
import ai.bfb.azkar.quran.ui.QuranHifzPracticeScreen
import ai.bfb.azkar.quran.ui.QuranReviewCardState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId

private const val STANDALONE_HIFZ_SESSION_ID = "standalone-hifz"

@Composable
fun QuranStandaloneHifzScreen(
    host: QuranStandaloneHostServices,
    onBack: () -> Unit,
    onOpenDownloads: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var mastery by remember { mutableStateOf<List<QuranHifzMastery>>(emptyList()) }
    var corpus by remember { mutableStateOf<ai.bfb.azkar.domain.quran.QuranOfflinePackage?>(null) }
    var entryDialogOpen by remember { mutableStateOf(false) }
    var practiceReference by remember { mutableStateOf<QuranAyahReference?>(null) }
    var practiceSession by remember { mutableStateOf<QuranMemorizationSession?>(null) }
    var practiceText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    suspend fun refresh() {
        try {
            mastery = withContext(Dispatchers.IO) { host.studyRepository.mastery() }
            error = null
        } catch (failure: Exception) {
            error = failure.message ?: "تعذر تحميل سجل الحفظ."
        }
    }

    LaunchedEffect(host) {
        refresh()
        corpus = withContext(Dispatchers.IO) { host.offlineQuranPackageRepository.load() }
    }

    suspend fun openPractice(reference: QuranAyahReference) {
        val packageData = corpus ?: run {
            error = "ثبّت حزمة نص القرآن من مركز التنزيل قبل بدء الحفظ."
            return
        }
        val ayah = packageData.ayahs.firstOrNull {
            it.surahNumber == reference.surah && it.ayahNumber == reference.ayah
        } ?: run {
            error = "لم يتم العثور على الآية في حزمة النص المثبتة."
            return
        }
        val words = ayah.text.trim().split(Regex("\\s+")).filter(String::isNotBlank)
        val existing = withContext(Dispatchers.IO) {
            host.studyRepository.memorizationSessions(STANDALONE_HIFZ_SESSION_ID)
                .firstOrNull { reference in it.references }
        }
        val session = existing ?: QuranMemorizationSession(
            planId = STANDALONE_HIFZ_SESSION_ID,
            mode = QuranMaskMode.PROGRESSIVE,
            references = listOf(reference),
            wordMasks = listOf(QuranWordMask(reference, words.indices.toSet())),
            startedAtEpochMillis = System.currentTimeMillis()
        )
        withContext(Dispatchers.IO) { host.studyRepository.saveMemorizationSession(session) }
        practiceText = ayah.text
        practiceSession = session
        practiceReference = reference
        error = null
    }

    if (practiceReference != null && practiceSession != null) {
        QuranHifzPracticeScreen(
            reference = requireNotNull(practiceReference),
            ayahText = practiceText,
            session = requireNotNull(practiceSession),
            onSessionChange = { updated ->
                practiceSession = updated
                scope.launch { withContext(Dispatchers.IO) { host.studyRepository.saveMemorizationSession(updated) } }
            },
            onMarkResult = { successful ->
                val reference = requireNotNull(practiceReference)
                scope.launch {
                    try {
                        val current = mastery.firstOrNull { it.reference == reference } ?: QuranHifzMastery(reference)
                        val updated = QuranStudyCenterEngine.recordReview(current, successful, System.currentTimeMillis())
                        withContext(Dispatchers.IO) { host.studyRepository.saveMastery(updated) }
                        practiceReference = null
                        practiceSession = null
                        refresh()
                    } catch (failure: Exception) {
                        error = failure.message ?: "تعذر حفظ نتيجة جلسة الحفظ."
                    }
                }
            },
            onBack = { practiceReference = null; practiceSession = null }
        )
    } else {
        Surface(Modifier.fillMaxSize(), color = Color(0xFF101512)) {
            Column(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 6.dp)) {
                TextButton(onClick = onBack) { Text("رجوع", color = Color(0xFFC6A66A)) }
                error?.let { Text(it, color = Color(0xFFE6A09A), modifier = Modifier.padding(8.dp)) }
                if (corpus == null) {
                    Text("مركز الحفظ يحتاج حزمة نص القرآن المثبتة للعمل دون اتصال.",
                        color = Color(0xFFE7E0D1), modifier = Modifier.padding(12.dp))
                    TextButton(onClick = onOpenDownloads) { Text("فتح مركز التنزيل", color = Color(0xFFC6A66A)) }
                }
                val now = System.currentTimeMillis()
                val due = QuranStudyCenterEngine.dueReviews(mastery, now)
                QuranHifzCenterScreen(
                    dueReviews = due.map { item ->
                        QuranReviewCardState(
                            key = "${item.reference.surah}:${item.reference.ayah}",
                            referenceLabel = "سورة ${QuranSurahCatalog.name(item.reference.surah)} • آية ${item.reference.ayah}",
                            masteryPercent = item.masteryPercent,
                            dueLabel = item.nextReviewAtEpochMillis?.let {
                                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate().toString()
                            } ?: "مراجعة غير مجدولة"
                        )
                    },
                    overallMasteryPercent = if (mastery.isEmpty()) 0 else mastery.sumOf { it.masteryPercent } / mastery.size,
                    onStartNewMemorization = { entryDialogOpen = true },
                    onStartReview = { key ->
                        val parts = key.split(":")
                        if (parts.size == 2) scope.launch {
                            runCatching { openPractice(QuranAyahReference(parts[0].toInt(), parts[1].toInt())) }
                                .onFailure { error = it.message ?: "تعذر فتح موضع المراجعة." }
                        }
                    },
                    onStartRandomTest = {
                        val target = (due.ifEmpty { mastery }).minByOrNull { it.masteryPercent }
                        if (target != null) scope.launch { openPractice(target.reference) }
                        else error = "ابدأ بإضافة موضع للحفظ أولًا."
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (entryDialogOpen) {
        QuranHifzEntryDialog(
            surahAyahCount = QuranWsHafsTextSource::surahAyahCount,
            onDismiss = { entryDialogOpen = false },
            onStart = { reference ->
                entryDialogOpen = false
                scope.launch {
                    runCatching { openPractice(reference) }
                        .onFailure { error = it.message ?: "تعذر بدء جلسة الحفظ." }
                }
            }
        )
    }
}
