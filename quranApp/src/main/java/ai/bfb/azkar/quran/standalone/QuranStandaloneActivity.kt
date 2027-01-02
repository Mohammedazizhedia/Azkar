package ai.bfb.azkar.quran.standalone

import androidx.compose.material3.MaterialTheme
import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.work.WorkInfo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.fillMaxSize
import ai.bfb.azkar.data.quran.QuranOfflinePackageRepository
import ai.bfb.azkar.data.quran.QuranReaderLibraryStore
import ai.bfb.azkar.data.quran.QuranDownloadCatalogContract
import ai.bfb.azkar.data.quran.QuranDownloadCatalogItem
import ai.bfb.azkar.data.quranws.QuranWsMadinahPackageContract
import ai.bfb.azkar.data.quranws.QuranWsPageStore
import ai.bfb.azkar.data.quranws.QuranWsTajweedSchemeStore
import ai.bfb.azkar.data.quranws.QuranWsOrnamentsRepository
import ai.bfb.azkar.domain.quran.QuranAyah
import ai.bfb.azkar.domain.quran.QuranAyahReference
import ai.bfb.azkar.domain.quran.QuranBookmark
import ai.bfb.azkar.domain.quran.QuranOrdinal
import ai.bfb.azkar.domain.quran.QuranReadingEvent
import ai.bfb.azkar.domain.quran.QuranReaderNote
import ai.bfb.azkar.domain.quran.QuranStudyCenterCoordinator
import ai.bfb.azkar.domain.quran.QuranHifzMastery
import ai.bfb.azkar.domain.quran.QuranMaskMode
import ai.bfb.azkar.domain.quran.QuranMemorizationSession
import ai.bfb.azkar.domain.quran.QuranMemorizationMistake
import ai.bfb.azkar.domain.quran.QuranWordMask
import ai.bfb.azkar.domain.quran.QuranWordMeaning
import ai.bfb.azkar.domain.quran.QuranPlanKind
import ai.bfb.azkar.domain.quran.QuranPlanStatus
import ai.bfb.azkar.domain.quran.QuranProgressSnapshot
import ai.bfb.azkar.domain.quran.QuranStudyCenterEngine
import ai.bfb.azkar.domain.quran.QuranStudyPlan
import ai.bfb.azkar.domain.quran.QuranSearchEngine
import ai.bfb.azkar.domain.quran.QuranSearchHit
import ai.bfb.azkar.domain.quran.QuranTopic
import ai.bfb.azkar.domain.quran.QuranTopicAyahLink
import ai.bfb.azkar.domain.quran.QuranTasmeeAttempt
import ai.bfb.azkar.domain.quran.TextComparisonStatus
import ai.bfb.azkar.domain.quran.QuranTargetUnit
import ai.bfb.azkar.domain.quran.QuranTargetRange
import ai.bfb.azkar.quran.ui.QuranAppTheme
import ai.bfb.azkar.quran.ui.QuranIcons
import ai.bfb.azkar.quran.ui.QuranVectorIcon
import ai.bfb.azkar.quran.ui.QuranCenterDestination
import ai.bfb.azkar.quran.ui.QuranCenterOverviewScreen
import ai.bfb.azkar.quran.ui.QuranCentersDashboard
import ai.bfb.azkar.quran.ui.QuranContentCenterScreen
import ai.bfb.azkar.quran.ui.QuranContentCardState
import ai.bfb.azkar.quran.ui.QuranHifzCenterScreen
import ai.bfb.azkar.quran.ui.QuranHifzEntryDialog
import ai.bfb.azkar.quran.ui.QuranHifzPracticeScreen
import ai.bfb.azkar.quran.ui.QuranReaderAppearance
import ai.bfb.azkar.quran.ui.QuranReaderSurface
import ai.bfb.azkar.quran.ui.QuranReaderSurfacePage
import ai.bfb.azkar.quran.ui.QuranPlanCardState
import ai.bfb.azkar.quran.ui.QuranPlanEditorDialog
import ai.bfb.azkar.quran.ui.QuranReviewCardState
import ai.bfb.azkar.quran.ui.QuranTasmeeCardState
import ai.bfb.azkar.quran.ui.QuranTasmeeRecordDialog
import ai.bfb.azkar.quran.ui.QuranTasmeeAttemptReviewDialog
import ai.bfb.azkar.quran.ui.QuranTasmeeCenterScreen
import ai.bfb.azkar.quran.ui.QuranTopicsCenterScreen
import ai.bfb.azkar.quran.ui.QuranTopicEditorDialog
import ai.bfb.azkar.quran.ui.QuranTopicAyahDialog
import ai.bfb.azkar.quran.ui.QuranTopicDetailDialog
import ai.bfb.azkar.quran.ui.QuranTopicCardState
import ai.bfb.azkar.quran.ui.QuranWirdCenterScreen
import ai.bfb.azkar.quran.ui.QuranWordMeaningDialog
import ai.bfb.azkar.quranws.QuranWsHafsTextSource
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class QuranStandaloneActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuranAppTheme {
                val host = remember { QuranStandaloneHostServices(applicationContext) }
                val recitationPlayer = remember { ai.bfb.azkar.QuranAyahAudioPlayer(applicationContext) }
                var recitationPlayerLabel by remember { mutableStateOf<String?>(null) }
                var recitationPlayerPlaying by remember { mutableStateOf(false) }
                DisposableEffect(recitationPlayer) {
                    onDispose { recitationPlayer.release() }
                }
                val downloadRepository = remember { QuranStandaloneDownloadRepository(applicationContext) }
                val readerSettingsStore = remember { QuranStandaloneReaderSettingsStore(applicationContext) }
                val readerLibraryStore = remember { QuranReaderLibraryStore(applicationContext, "quran_standalone_reader_library_v1") }
                val scope = rememberCoroutineScope()
                val asrRecognitionService = remember { QuranTasmeeAsrRecognitionService(applicationContext) }
                DisposableEffect(asrRecognitionService) {
                    onDispose { scope.launch { asrRecognitionService.close() } }
                }
                var plans by remember { mutableStateOf<List<QuranStudyPlan>>(emptyList()) }
                var mastery by remember { mutableStateOf<List<QuranHifzMastery>>(emptyList()) }
                var attempts by remember { mutableStateOf<List<ai.bfb.azkar.domain.quran.QuranTasmeeAttempt>>(emptyList()) }
                var downloadCatalog by remember { mutableStateOf<List<QuranDownloadCatalogItem>>(emptyList()) }
                var installedPackages by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
                var downloadWorkInfos by remember { mutableStateOf<Map<String, WorkInfo?>>(emptyMap()) }
                var downloadCatalogError by remember { mutableStateOf<String?>(null) }
                var downloadCatalogLoading by remember { mutableStateOf(true) }
                var readerAppearance by remember { mutableStateOf(readerSettingsStore.load()) }
                var readerPageNumber by remember { mutableStateOf(readerSettingsStore.lastPage()) }
                var readerPageOpenedAtEpochMillis by remember { mutableStateOf(System.currentTimeMillis()) }
                var readerPageOpenedAt by remember { mutableStateOf(0L) }
                var readerCorpus by remember { mutableStateOf<List<QuranAyah>>(emptyList()) }
                var readerPageReadConfirmed by remember { mutableStateOf(false) }
                var showSearch by remember { mutableStateOf(false) }
                var pendingOptionalAsset by remember { mutableStateOf<String?>(null) }
                var searchQuery by remember { mutableStateOf("") }
                var searchResults by remember { mutableStateOf<List<QuranSearchHit>>(emptyList()) }
                var searchError by remember { mutableStateOf<String?>(null) }
                var bookmarkEditorOpen by remember { mutableStateOf(false) }
                var bookmarkLabelDraft by remember { mutableStateOf("") }
                var bookmarkTarget by remember { mutableStateOf<QuranAyahReference?>(null) }
                var bookmarkPage by remember { mutableStateOf(1) }
                var bookmarkError by remember { mutableStateOf<String?>(null) }
                var noteEditorOpen by remember { mutableStateOf(false) }
                var noteDraft by remember { mutableStateOf("") }
                var noteTarget by remember { mutableStateOf<QuranAyahReference?>(null) }
                var notePage by remember { mutableStateOf(1) }
                var noteError by remember { mutableStateOf<String?>(null) }
                var readerPage by remember { mutableStateOf<QuranReaderSurfacePage?>(null) }
                var readerLoading by remember { mutableStateOf(false) }
                var readerError by remember { mutableStateOf<String?>(null) }
                var selectedWordMeaning by remember { mutableStateOf<QuranWordMeaning?>(null) }
                var showPagePicker by remember { mutableStateOf(false) }
                var pagePickerText by remember { mutableStateOf("1") }
                var topics by remember { mutableStateOf<List<QuranTopic>>(emptyList()) }
                var topicLinkCounts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
                var selectedTopic by remember { mutableStateOf<QuranTopic?>(null) }
                var selectedTopicLinks by remember { mutableStateOf<List<QuranTopicAyahLink>>(emptyList()) }
                var showTopicEditor by remember { mutableStateOf(false) }
                var showTopicAyahEditor by remember { mutableStateOf(false) }
                var selectedCenter by remember { mutableStateOf<QuranCenterDestination?>(null) }
                var calendarReturnCenter by remember { mutableStateOf<QuranCenterDestination?>(null) }
                var editorKind by remember { mutableStateOf<QuranPlanKind?>(null) }
                var selectedPlan by remember { mutableStateOf<QuranStudyPlan?>(null) }
                var pendingHifzPlanId by remember { mutableStateOf<String?>(null) }
                var pendingHifzReference by remember { mutableStateOf<QuranAyahReference?>(null) }
                var showHifzEntry by remember { mutableStateOf(false) }
                var showHifzPlanList by remember { mutableStateOf(false) }
                var activeHifzSession by remember { mutableStateOf<QuranMemorizationSession?>(null) }
                var activeHifzReference by remember { mutableStateOf<QuranAyahReference?>(null) }
                var activeHifzText by remember { mutableStateOf("") }
                var showCalendar by remember { mutableStateOf(false) }
                var showTasmeeRecorder by remember { mutableStateOf(false) }
                var isRecording by remember { mutableStateOf(false) }
                var isTasmeeRecognizing by remember { mutableStateOf(false) }
                var tasmeeStatusMessage by remember { mutableStateOf<String?>(null) }
                var pendingTasmeeReferences by remember { mutableStateOf<List<QuranAyahReference>>(emptyList()) }
                var selectedTasmeeAttempt by remember { mutableStateOf<QuranTasmeeAttempt?>(null) }
                val audioPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                    if (granted && startTasmeeRecording()) isRecording = true
                    else Toast.makeText(this, "يلزم السماح بالميكروفون لبدء التسميع.", Toast.LENGTH_SHORT).show()
                }
                val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                    if (!granted) Toast.makeText(this, "يمكن تفعيل إشعارات الأوراد من إعدادات التطبيق.", Toast.LENGTH_LONG).show()
                }

                suspend fun loadReaderPage(pageNumber: Int) {
                    readerLoading = true
                    readerPage = null
                    readerError = null
                    try {
                        // The page archive version is pinned in the installer contract.
                        // Reading an already-installed Mushaf must not depend on a live signed
                        // catalog fetch or its transient network state.
                        val pageVersion = QuranWsMadinahPackageContract.VERSION
                        val packageData = withContext(Dispatchers.IO) { host.offlineQuranPackageRepository.load() }
                        readerCorpus = packageData?.ayahs.orEmpty()
                        if (packageData == null) {
                            readerError = "النص القرآني العثماني غير مثبت. افتح التنزيلات وثبّت حزمة النص من Tanzil."
                        }
                        fun appendReaderStatus(message: String) {
                            readerError = listOfNotNull(readerError, message).joinToString(" • ")
                        }
                        if (packageData != null &&
                            (!packageData.manifest.includesWordMeanings || packageData.wordMeanings.isEmpty())
                        ) {
                            appendReaderStatus(
                                "ألوان الكلمات الصعبة تحتاج تثبيت حزمة «معاني الكلمات القرآنية — Quranics v5» من مركز التنزيل."
                            )
                        }
                        // Tanzil supplies page metadata and word meanings. The QVP words sidecar
                        // separately supplies the printed page's Uthmani/QPC text forms.
                        val pageAyahs = packageData?.page(pageNumber).orEmpty()
                        val firstPageAyah = pageAyahs.firstOrNull()?.ayah
                        val headerSurahNumber = firstPageAyah?.surahNumber
                            ?: QuranWsHafsTextSource.surahNumberForPage(pageNumber)
                        val headerSurahName = packageData?.surahArabicNames?.get(headerSurahNumber)
                            ?: QuranWsHafsTextSource.surahArabicName(headerSurahNumber)
                        val headerJuzNumber = firstPageAyah?.juzNumber
                            ?: QuranWsHafsTextSource.juzNumberForPage(pageNumber)
                        val headerHizbNumber = firstPageAyah?.hizbQuarter?.let { (it + 3) / 4 }
                        val pageWordHighlights = pageAyahs
                            .mapNotNull { display ->
                                packageData?.wordMeanings?.get(display.ayah.surahNumber to display.ayah.ayahNumber)
                            }
                            .flatMap { it.difficultWordHighlights().entries }
                            .associate { it.toPair() }
                        val directory = File(filesDir, "quran-ws/madinah-pages-$pageVersion")
                        val pageAssets = withContext(Dispatchers.IO) {
                            runCatching { QuranWsPageStore(directory).readPageAssets(pageNumber) }
                                .getOrElse { failure ->
                                    throw IllegalStateException(
                                        "صفحات مصحف المدينة غير مثبتة أو تالفة. افتح التنزيلات وثبّت حزمة الصفحات.",
                                        failure
                                    )
                                }
                        }
                        val tajweedBytes = if (readerAppearance.tajweedEnabled) {
                            runCatching {
                                withContext(Dispatchers.IO) {
                                    QuranWsTajweedSchemeStore(applicationContext).readSchemeBytes()
                                }
                            }.onFailure { appendReaderStatus("تعذر قراءة بيانات التجويد المثبتة: ${it.message}") }.getOrNull()
                                .also { if (it == null) appendReaderStatus("بيانات التجويد غير مثبتة.") }
                        } else null
                        val ornamentBytes = if (readerAppearance.ornamentsEnabled) {
                            runCatching {
                                QuranWsOrnamentsRepository(File(filesDir, "quran-ws")).readInstalledBytes()
                            }.onFailure { appendReaderStatus("تعذر قراءة الزخارف المثبتة: ${it.message}") }.getOrNull()
                                .also { if (it == null) appendReaderStatus("زخارف المصحف غير مثبتة.") }
                        } else null
                        readerPage = QuranReaderSurfacePage(
                            pageNumber = pageNumber,
                            surahName = headerSurahName,
                            juzNumber = headerJuzNumber,
                            hizbNumber = headerHizbNumber,
                            pageBytes = pageAssets.pageBytes,
                            letterLayerBytes = pageAssets.letterLayerBytes,
                            wordSidecarBytes = pageAssets.wordSidecarBytes,
                            tajweedSchemeBytes = tajweedBytes,
                            ornamentsBytes = ornamentBytes,
                            highlightWordKeys = pageWordHighlights.keys,
                            highlightWordTextByKey = pageWordHighlights
                        )
                        readerPageOpenedAt = System.currentTimeMillis()
                        readerPageOpenedAtEpochMillis = System.currentTimeMillis()
                        readerPageReadConfirmed = false
                    } catch (error: Exception) {
                        readerError = error.message ?: "تعذر تحميل صفحة المصحف."
                    } finally {
                        readerLoading = false
                    }
                }

                suspend fun refreshDownloadCatalog() {
                    downloadCatalogLoading = true
                    try {
                        val items = withContext(Dispatchers.IO) { downloadRepository.loadCatalog() }
                        val pinned = downloadRepository.pinnedContentPackages()
                        val installed = withContext(Dispatchers.IO) {
                            items.associate { it.packageId to downloadRepository.isInstalled(it) } +
                                pinned.associate { "pinned:${it.packageId}" to downloadRepository.isPinnedContentInstalled(it.packageId) } +
                                (QuranTasmeeAsrPackageContract.PACKAGE_ID to downloadRepository.isTasmeeAsrInstalled())
                        }
                        downloadCatalog = items
                        installedPackages = installed
                        downloadCatalogError = null
                    } catch (error: Exception) {
                        downloadCatalogError = error.message ?: "تعذر تحميل كتالوج التنزيل."
                    } finally {
                        downloadCatalogLoading = false
                    }
                }

                suspend fun refreshDownloadWorkInfo() {
                    val items = downloadCatalog
                    val pinned = downloadRepository.pinnedContentPackages()
                    val snapshot = withContext(Dispatchers.IO) {
                        val work = items.associate { it.packageId to downloadRepository.workInfo(it) } +
                            pinned.associate { "pinned:${it.packageId}" to downloadRepository.pinnedContentWorkInfo(it.packageId) } +
                            (QuranTasmeeAsrPackageContract.PACKAGE_ID to downloadRepository.tasmeeAsrWorkInfo())
                        val installed = items.associate { it.packageId to downloadRepository.isInstalled(it) } +
                            pinned.associate { "pinned:${it.packageId}" to downloadRepository.isPinnedContentInstalled(it.packageId) } +
                            (QuranTasmeeAsrPackageContract.PACKAGE_ID to downloadRepository.isTasmeeAsrInstalled())
                        work to installed
                    }
                    downloadWorkInfos = snapshot.first
                    installedPackages = snapshot.second
                }

                suspend fun refreshCenterData() {
                    plans = host.studyRepository.plans(includeArchived = true)
                    mastery = host.studyRepository.mastery()
                    attempts = host.studyRepository.tasmeeAttempts()
                    topics = host.studyRepository.topics()
                    val counts = linkedMapOf<String, Int>()
                    topics.forEach { topic -> counts[topic.id] = host.studyRepository.topicLinks(topic.id).size }
                    topicLinkCounts = counts
                    if (activeHifzSession == null) {
                        var resumable: QuranMemorizationSession? = null
                        for (plan in plans) {
                            if ((plan.kind == QuranPlanKind.HIFZ || plan.kind == QuranPlanKind.MURAJAAH) &&
                                plan.status == QuranPlanStatus.ACTIVE
                            ) {
                                resumable = host.studyRepository.memorizationSessions(plan.id).firstOrNull()
                                if (resumable != null) break
                            }
                        }
                        if (resumable != null) {
                            val reference = resumable.currentReference ?: resumable.references.firstOrNull()
                            if (reference != null) {
                                activeHifzSession = resumable
                                activeHifzReference = reference
                                activeHifzText = QuranWsHafsTextSource.ayahText(reference.surah, reference.ayah)
                            }
                        }
                    }
                }

                suspend fun analyzeTasmeeAttempt(attempt: QuranTasmeeAttempt) {
                    isTasmeeRecognizing = true
                    tasmeeStatusMessage = "جارٍ تجهيز التسجيل وتشغيل التحليل الصوتي محليًا…"
                    try {
                        val recording = attempt.privateRecordingLocation?.let(::File)
                            ?: error("ملف التسجيل الخاص غير مرتبط بهذه الجلسة.")
                        require(recording.isFile && recording.length() > 0L) {
                            "ملف التسجيل غير موجود على هذا الجهاز. سجّل جلسة جديدة."
                        }
                        check(downloadRepository.isTasmeeAsrInstalled()) {
                            "بيانات محرك التسميع غير مثبتة. افتح مركز التنزيل وثبّت الحزمة أولًا."
                        }
                        val recognition = asrRecognitionService.recognize(recording)
                        host.studyRepository.saveTasmeeAttempt(
                            QuranTasmeeAttemptReviewMapper.apply(attempt, recognition)
                        )
                        refreshCenterData()
                        tasmeeStatusMessage = if (recognition.match == null) {
                            "اكتمل التحليل، لكن لم يتم العثور على موضع مطابق بدرجة ثقة كافية. يمكنك مراجعة النص أو إعادة التسجيل."
                        } else {
                            "اكتمل التحليل المحلي وحُفظت نتيجة المطابقة للمراجعة."
                        }
                    } catch (error: Exception) {
                        runCatching {
                            host.studyRepository.saveTasmeeAttempt(
                                attempt.copy(textComparisonStatus = TextComparisonStatus.UNAVAILABLE)
                            )
                        }
                        refreshCenterData()
                        tasmeeStatusMessage = "تعذر تحليل التسجيل: ${error.message ?: "خطأ غير محدد"}. التسجيل الأصلي ما زال محفوظًا ويمكن إعادة المحاولة."
                    } finally {
                        isTasmeeRecognizing = false
                    }
                }

                suspend fun recordReaderPage(pageNumber: Int) {
                    val startedAt = readerPageOpenedAt
                    val completedAt = System.currentTimeMillis()
                    if (readerPageReadConfirmed && readerPageNumber == pageNumber) return
                    if (startedAt <= 0L || completedAt - startedAt < 5_000L || readerCorpus.isEmpty()) return
                    val pageAyahs = readerCorpus.withIndex().filter { it.value.pageNumber == pageNumber }
                    if (pageAyahs.isEmpty()) return
                    val activePlans = plans.filter { it.status == QuranPlanStatus.ACTIVE }
                    val coordinator = QuranStudyCenterCoordinator(host.studyRepository, host.calendarTime, readerCorpus)
                    val today = host.calendarTime.operationalDate(completedAt)
                    activePlans.forEach { plan ->
                        withContext(Dispatchers.IO) {
                            coordinator.materializeSchedule(plan.id, today, today.plusDays(30))
                        }
                    }
                    // Keep general reading history even when the user has no active plan.
                    // Assign progress only to plans that actually have an entry scheduled today.
                    val assignedPlanIds = withContext(Dispatchers.IO) {
                        activePlans.filter { plan ->
                            host.studyRepository.dailyEntries(plan.id, today, today).isNotEmpty()
                        }.map { it.id }.toSet()
                    }
                    val event = QuranReadingEvent(
                        sessionId = "standalone-page-$pageNumber-$startedAt",
                        startedAtEpochMillis = startedAt,
                        completedAtEpochMillis = completedAt,
                        firstOrdinal = QuranOrdinal(pageAyahs.first().index + 1),
                        lastOrdinal = QuranOrdinal(pageAyahs.last().index + 1),
                        verifiedRead = true,
                        assignedPlanIds = assignedPlanIds
                    )
                    withContext(Dispatchers.IO) { coordinator.recordVerifiedReading(event) }
                    readerPageOpenedAt = 0L
                    refreshCenterData()
                }

                suspend fun startHifzSession(planId: String, reference: QuranAyahReference) {
                    val text = QuranWsHafsTextSource.ayahText(reference.surah, reference.ayah)
                    val wordCount = text.trim().split(Regex("\\s+")).count(String::isNotBlank)
                    val existing = host.studyRepository.memorizationSessions(planId)
                        .firstOrNull { reference in it.references }
                    val session = (existing ?: QuranMemorizationSession(
                        planId = planId,
                        mode = QuranMaskMode.PROGRESSIVE,
                        references = listOf(reference),
                        wordMasks = listOf(QuranWordMask(reference, (0 until wordCount).toSet())),
                        startedAtEpochMillis = System.currentTimeMillis()
                    )).copy(currentReference = reference)
                    host.studyRepository.saveMemorizationSession(session)
                    activeHifzSession = session
                    activeHifzReference = reference
                    activeHifzText = text
                }

                suspend fun schedulePlanReminder(plan: QuranStudyPlan) {
                    if (!plan.schedule.reminderEnabled) return
                    if (Build.VERSION.SDK_INT >= 33 &&
                        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    val today = host.calendarTime.operationalDate(System.currentTimeMillis())
                    val from = if (today.isBefore(plan.schedule.startDate)) plan.schedule.startDate else today
                    val through = plan.schedule.endDate ?: from.plusYears(10)
                    val next = QuranStudyCenterEngine.scheduledDates(plan, from, through).firstOrNull()
                    if (next != null) host.calendarTime.scheduleReminder(plan, next)
                }

                suspend fun confirmReaderPageRead(pageToConfirm: Int, startedAtEpochMillis: Long) {
                    if (readerPageReadConfirmed && readerPageNumber == pageToConfirm) return
                    val completedAt = System.currentTimeMillis()
                    if (completedAt - startedAtEpochMillis < 5_000L) {
                        readerError = "اقرأ الصفحة أولًا ثم اعتمد إنجازها."
                        return
                    }
                    val corpus = withContext(Dispatchers.IO) { QuranOfflinePackageRepository(applicationContext).load() }
                        ?: error("ثبّت حزمة نص القرآن لتسجيل تقدم القراءة.")
                    val pageAyahs = corpus.page(pageToConfirm).map { it.ayah }
                    val firstAyah = pageAyahs.firstOrNull() ?: error("لا توجد آيات في الصفحة المحددة.")
                    val lastAyah = pageAyahs.last()
                    val firstIndex = corpus.ayahs.indexOfFirst { it.surahNumber == firstAyah.surahNumber && it.ayahNumber == firstAyah.ayahNumber }
                    val lastIndex = corpus.ayahs.indexOfLast { it.surahNumber == lastAyah.surahNumber && it.ayahNumber == lastAyah.ayahNumber }
                    require(firstIndex >= 0 && lastIndex >= firstIndex) { "تعذر مطابقة الصفحة مع ترتيب المصحف." }
                    val coordinator = QuranStudyCenterCoordinator(host.studyRepository, host.calendarTime, corpus.ayahs)
                    val today = host.calendarTime.operationalDate(completedAt)
                    plans.filter { it.status == QuranPlanStatus.ACTIVE }.forEach { plan ->
                        coordinator.materializeSchedule(plan.id, today, today.plusDays(30))
                    }
                    val assignedPlans = plans.filter { it.status == QuranPlanStatus.ACTIVE }.filter { plan ->
                        host.studyRepository.dailyEntries(plan.id, today, today).isNotEmpty()
                    }.map { it.id }.toSet()
                    val event = QuranReadingEvent(
                        sessionId = "standalone-page-$pageToConfirm-$startedAtEpochMillis",
                        startedAtEpochMillis = startedAtEpochMillis,
                        completedAtEpochMillis = completedAt,
                        firstOrdinal = QuranOrdinal(firstIndex + 1),
                        lastOrdinal = QuranOrdinal(lastIndex + 1),
                        verifiedRead = true,
                        assignedPlanIds = assignedPlans
                    )
                    coordinator.recordVerifiedReading(event)
                    if (readerPageNumber == pageToConfirm && readerPageOpenedAtEpochMillis == startedAtEpochMillis) readerPageReadConfirmed = true
                    readerError = "تم تسجيل قراءة الصفحة ${pageToConfirm} وتحديث الأهداف المرتبطة."
                    refreshCenterData()
                }
                fun maybeAutoRecordPageBeforeLeaving() {
                    val pageToConfirm = readerPageNumber
                    val openedAt = readerPageOpenedAtEpochMillis
                    if (!readerPageReadConfirmed && System.currentTimeMillis() - openedAt >= 15_000L) {
                        scope.launch {
                            runCatching { confirmReaderPageRead(pageToConfirm, openedAt) }
                                .onFailure { readerError = it.message ?: "تعذر تسجيل تقدم القراءة." }
                        }
                    }
                }
                LaunchedEffect(host, selectedCenter) {
                    refreshCenterData()
                    if (selectedCenter == null || selectedCenter in setOf(
                        QuranCenterDestination.DOWNLOADS, QuranCenterDestination.TAFSIR,
                        QuranCenterDestination.TRANSLATIONS, QuranCenterDestination.WORD_MEANINGS,
                        QuranCenterDestination.TASMEE
                    )) refreshDownloadCatalog()
                }
                LaunchedEffect(readerPageNumber) { readerSettingsStore.saveLastPage(readerPageNumber) }
                LaunchedEffect(selectedCenter) {
                    if (selectedCenter == null || selectedCenter == QuranCenterDestination.MUSHAF) {
                        readerAppearance = readerSettingsStore.load()
                    }
                }
                LaunchedEffect(selectedCenter, downloadCatalog) {
                    if (selectedCenter in setOf(
                        QuranCenterDestination.DOWNLOADS, QuranCenterDestination.TAFSIR,
                        QuranCenterDestination.TRANSLATIONS, QuranCenterDestination.WORD_MEANINGS,
                        QuranCenterDestination.TASMEE
                    )) {
                        while (true) { refreshDownloadWorkInfo(); delay(1_200) }
                    }
                }
                DisposableEffect(selectedCenter, readerPageNumber) {
                    onDispose {
                        if (selectedCenter == QuranCenterDestination.MUSHAF) {
                            scope.launch { recordReaderPage(readerPageNumber) }
                        }
                    }
                }

                // Only optional page assets require a data reload. Presentation, zoom, paper
                // and marker changes are rendered in place by QuranReaderSurface.
                LaunchedEffect(
                    selectedCenter,
                    readerPageNumber,
                    readerAppearance.tajweedEnabled,
                    readerAppearance.ornamentsEnabled
                ) {
                    if (selectedCenter == QuranCenterDestination.MUSHAF) loadReaderPage(readerPageNumber)
                }
                BackHandler(enabled = editorKind != null) { editorKind = null }
                BackHandler(enabled = selectedPlan != null) { selectedPlan = null }
                BackHandler(enabled = showTopicEditor) { showTopicEditor = false }
                BackHandler(enabled = showTopicAyahEditor) { showTopicAyahEditor = false }
                BackHandler(enabled = selectedTopic != null) { selectedTopic = null }
                BackHandler(enabled = selectedTasmeeAttempt != null) { selectedTasmeeAttempt = null }
                BackHandler(enabled = showTasmeeRecorder) { showTasmeeRecorder = false }
                BackHandler(enabled = isRecording) { }
                BackHandler(enabled = showHifzPlanList) { showHifzPlanList = false }
                BackHandler(enabled = showHifzEntry) { showHifzEntry = false }
                BackHandler(enabled = activeHifzSession != null) { activeHifzSession = null; activeHifzReference = null }
                BackHandler(enabled = selectedWordMeaning != null) { selectedWordMeaning = null }
                BackHandler(enabled = showPagePicker) { showPagePicker = false }
                BackHandler(enabled = showCalendar) { showCalendar = false }
                BackHandler(enabled = editorKind == null && selectedPlan == null && activeHifzSession == null && !showHifzEntry && !showHifzPlanList && !showCalendar && selectedCenter != null) {
                    selectedCenter = null
                }

                androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
                val center = selectedCenter
                if (center == null) {
                    val activeCount = plans.count { it.status == QuranPlanStatus.ACTIVE }
                    QuranCentersDashboard(
                        onOpenCenter = { selectedCenter = it },
                        statusSummary = "خطط نشطة: $activeCount • مواضع حفظ: ${mastery.size} • جلسات تسميع: ${attempts.size}"
                    )
                } else {
                    when (center) {
                        QuranCenterDestination.MUSHAF -> {
                            val page = readerPage
                            if (page != null) {
                                QuranReaderSurface(
                                    page = page,
                                    appearance = readerAppearance,
                                    statusMessage = readerError,
                                    onAppearanceChange = { updated ->
                                        val missingAsset = when {
                                            updated.tajweedEnabled && !readerAppearance.tajweedEnabled &&
                                                !QuranWsTajweedSchemeStore(applicationContext).isInstalled() -> "tajweed"
                                            updated.ornamentsEnabled && !readerAppearance.ornamentsEnabled &&
                                                !QuranWsOrnamentsRepository(File(filesDir, "quran-ws")).isInstalled() -> "ornaments"
                                            else -> null
                                        }
                                        if (missingAsset != null) {
                                            pendingOptionalAsset = missingAsset
                                        } else {
                                            // Only the Tajweed/ornament asset toggles are page-load keys.
                                            // Other appearance changes update the current QVP view in place.
                                            readerAppearance = updated
                                            readerSettingsStore.save(updated)
                                        }
                                    },
                                    onBack = { maybeAutoRecordPageBeforeLeaving(); selectedCenter = null },
                                    onPageSwipe = { delta ->
                                        maybeAutoRecordPageBeforeLeaving()
                                        readerPageNumber = (readerPageNumber + delta).coerceIn(1, 604)
                                    },
                                    onOpenPagePicker = { pagePickerText = readerPageNumber.toString(); showPagePicker = true },
                                    onOpenSearch = { showSearch = true; searchError = null },
                                    onOpenBookmarkLibrary = { selectedCenter = QuranCenterDestination.PERSONAL_LIBRARY },
                                    onOpenTafsir = { selectedCenter = QuranCenterDestination.TAFSIR },
                                    onOpenRecitations = { selectedCenter = QuranCenterDestination.RECITATIONS },
                                    onOpenDownloads = { selectedCenter = QuranCenterDestination.DOWNLOADS },
                                    onOpenTasmee = { selectedCenter = QuranCenterDestination.TASMEE },
                                    onRequestOrnamentsDownload = { pendingOptionalAsset = "ornaments" },
                                    onRequestTajweedDownload = { pendingOptionalAsset = "tajweed" },
                                    onSaveNote = {
                                        scope.launch {
                                            runCatching {
                                                val corpus = withContext(Dispatchers.IO) { QuranOfflinePackageRepository(applicationContext).load() }
                                                    ?: error("ثبّت حزمة نص القرآن لإضافة ملاحظة مرتبطة بآية.")
                                                val ayah = corpus.page(readerPageNumber).firstOrNull()?.ayah
                                                    ?: error("لا توجد آية في الصفحة الحالية.")
                                                noteTarget = QuranAyahReference(ayah.surahNumber, ayah.ayahNumber)
                                                notePage = readerPageNumber
                                                noteDraft = ""
                                                noteError = null
                                                noteEditorOpen = true
                                            }.onFailure { readerError = it.message ?: "تعذر فتح محرر الملاحظات." }
                                        }
                                    },
                                    onSaveBookmark = {
                                        scope.launch {
                                            runCatching {
                                                val corpus = withContext(Dispatchers.IO) { QuranOfflinePackageRepository(applicationContext).load() }
                                                    ?: error("ثبّت حزمة نص القرآن لحفظ موضع دقيق.")
                                                val ayah = corpus.page(readerPageNumber).firstOrNull()?.ayah
                                                    ?: error("لا توجد آية في الصفحة الحالية.")
                                                bookmarkTarget = QuranAyahReference(ayah.surahNumber, ayah.ayahNumber)
                                                bookmarkPage = readerPageNumber
                                                bookmarkLabelDraft = ""
                                                bookmarkError = null
                                                bookmarkEditorOpen = true
                                            }.onFailure {
                                                Toast.makeText(this@QuranStandaloneActivity, it.message ?: "تعذر حفظ الموضع.", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    },
                                    onMarkPageRead = if (readerPageReadConfirmed) null else ({ scope.launch { runCatching { confirmReaderPageRead(readerPageNumber, readerPageOpenedAtEpochMillis) }.onFailure { readerError = it.message ?: "تعذر تسجيل القراءة." } } }),
                                    onWordTap = { wordKey ->
                                        scope.launch {
                                            selectedWordMeaning = withContext(Dispatchers.IO) {
                                                val parts = wordKey.split(":").mapNotNull(String::toIntOrNull)
                                                if (parts.size != 3) null else QuranOfflinePackageRepository(applicationContext).load()
                                                    ?.wordMeanings?.get(parts[0] to parts[1])?.words?.firstOrNull { it.wordIndex == parts[2] }
                                            }
                                            if (selectedWordMeaning == null) readerError = "نزّل حزمة معاني الكلمات لعرض شرح هذه الكلمة."
                                        }
                                        true
                                    },
                                    onWordLongPress = { wordKey ->
                                        scope.launch {
                                            selectedWordMeaning = withContext(Dispatchers.IO) {
                                                val parts = wordKey.split(":").mapNotNull(String::toIntOrNull)
                                                if (parts.size != 3) null else QuranOfflinePackageRepository(applicationContext).load()
                                                    ?.wordMeanings?.get(parts[0] to parts[1])?.words?.firstOrNull { it.wordIndex == parts[2] }
                                            }
                                            if (selectedWordMeaning == null) readerError = "نزّل حزمة معاني الكلمات لعرض شرح هذه الكلمة."
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else if (readerLoading) {
                                Column(Modifier.fillMaxSize()) {
                                    TextButton(onClick = { selectedCenter = null }) {
                                        androidx.compose.foundation.layout.Row(
                                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
                                        ) {
                                            QuranVectorIcon(QuranIcons.Back, tint = MaterialTheme.colorScheme.secondary, size = 18.dp)
                                            Text("رجوع")
                                        }
                                    }
                                    Text("جارٍ تحميل صفحة المصحف…")
                                }
                            } else {
                                val pagePackages = downloadCatalog.filter { it.category == QuranWsMadinahPackageContract.CATEGORY }
                                QuranContentCenterScreen(
                                    title = "صفحات مصحف المدينة",
                                    packages = pagePackages.map { item ->
                                        val installed = installedPackages[item.packageId] == true
                                        QuranContentCardState(
                                            id = item.packageId,
                                            title = item.title,
                                            sourceEdition = "${item.sourceName} • ${item.edition.ifBlank { item.version }} • ${item.licenseName}",
                                            coverageLabel = item.description,
                                            sizeLabel = "%.1f MB".format(item.sizeBytes / (1024.0 * 1024.0)),
                                            statusLabel = if (installed) "مثبتة • الإصدار ${item.version}" else "تحتاج تنزيلًا وتحققًا",
                                            canDownload = !installed,
                                            canRemove = false
                                        )
                                    },
                                    onDownload = { id ->
                                        pagePackages.firstOrNull { it.packageId == id }?.let { item ->
                                            scope.launch(Dispatchers.IO) {
                                                runCatching { downloadRepository.enqueue(item) }
                                                    .onFailure { readerError = it.message }
                                                refreshDownloadCatalog()
                                            }
                                        }
                                    },
                                    onRemove = {},
                                    modifier = Modifier.fillMaxSize(),
                                    errorMessage = readerError
                                )
                            }
                        }
                        QuranCenterDestination.WIRD -> {
                            QuranStandalonePlansScreen(
                                host = host,
                                kind = QuranPlanKind.WIRD,
                                onBack = { scope.launch { refreshCenterData(); selectedCenter = null } },
                                onOpenDownloads = { selectedCenter = QuranCenterDestination.DOWNLOADS },
                                onOpenCalendar = { calendarReturnCenter = QuranCenterDestination.WIRD; selectedCenter = QuranCenterDestination.CALENDAR }
                            )
                        }
                        QuranCenterDestination.KHATMAH -> {
                            QuranStandalonePlansScreen(
                                host = host,
                                kind = QuranPlanKind.KHATMAH,
                                onBack = { scope.launch { refreshCenterData(); selectedCenter = null } },
                                onOpenDownloads = { selectedCenter = QuranCenterDestination.DOWNLOADS },
                                onOpenCalendar = { calendarReturnCenter = QuranCenterDestination.KHATMAH; selectedCenter = QuranCenterDestination.CALENDAR }
                            )
                        }
                        QuranCenterDestination.HIFZ, QuranCenterDestination.MURAJAAH -> {
                            if (showHifzPlanList) {
                                QuranStandalonePlansScreen(
                                    host = host,
                                    kind = if (center == QuranCenterDestination.MURAJAAH) QuranPlanKind.MURAJAAH else QuranPlanKind.HIFZ,
                                    onBack = { scope.launch { refreshCenterData(); showHifzPlanList = false } },
                                    onOpenDownloads = { selectedCenter = QuranCenterDestination.DOWNLOADS },
                                    onOpenCalendar = { calendarReturnCenter = center; selectedCenter = QuranCenterDestination.CALENDAR }
                                )
                            } else {
                            val session = activeHifzSession
                            val reference = activeHifzReference
                            if (session != null && reference != null) {
                                QuranHifzPracticeScreen(
                                    reference = reference,
                                    ayahText = activeHifzText,
                                    session = session,
                                    onSessionChange = { updated ->
                                        activeHifzSession = updated
                                        scope.launch { host.studyRepository.saveMemorizationSession(updated) }
                                    },
                                    onMarkResult = { successful ->
                                        scope.launch {
                                            val reviewedAt = System.currentTimeMillis()
                                            session.references.forEach { itemReference ->
                                                val current = mastery.firstOrNull { it.reference == itemReference } ?: QuranHifzMastery(itemReference)
                                                host.studyRepository.saveMastery(QuranStudyCenterEngine.recordReview(current, successful, reviewedAt))
                                            }
                                            host.studyRepository.deleteMemorizationSession(session.id)
                                            activeHifzSession = null
                                            activeHifzReference = null
                                            refreshCenterData()
                                        }
                                    },
                                    onBack = { activeHifzSession = null; activeHifzReference = null },
                                    onReferenceChange = { nextReference ->
                                        activeHifzReference = nextReference
                                        activeHifzText = QuranWsHafsTextSource.ayahText(nextReference.surah, nextReference.ayah)
                                        val updated = session.copy(currentReference = nextReference)
                                        activeHifzSession = updated
                                        scope.launch { host.studyRepository.saveMemorizationSession(updated) }
                                    },
                                    onExpandScope = { mode ->
                                        scope.launch {
                                            try {
                                                val packageData = withContext(Dispatchers.IO) {
                                                    requireNotNull(host.offlineQuranPackageRepository.load()) { "حزمة نص القرآن غير مثبتة." }
                                                }
                                                val currentAyah = packageData.ayahs.firstOrNull {
                                                    it.surahNumber == reference.surah && it.ayahNumber == reference.ayah
                                                } ?: error("تعذر تحديد موضع الآية في فهرس المصحف.")
                                                val target = when (mode) {
                                                    QuranMaskMode.PAGE -> QuranTargetRange(QuranTargetUnit.PAGE, currentAyah.pageNumber)
                                                    QuranMaskMode.SURAH -> QuranTargetRange(QuranTargetUnit.SURAH, reference.surah)
                                                    else -> error("نطاق الحفظ غير مدعوم.")
                                                }
                                                val references = QuranStudyCenterEngine.resolveTargetReferences(target, packageData.ayahs)
                                                require(references.isNotEmpty()) { "النطاق المحدد لا يحتوي على آيات." }
                                                val existingMasks = session.wordMasks.associateBy { it.reference }
                                                val masks = references.map { itemReference ->
                                                    val count = QuranWsHafsTextSource.ayahText(itemReference.surah, itemReference.ayah)
                                                        .trim().split(Regex("\\s+")).count(String::isNotBlank)
                                                    val allWordIndexes = (0 until count).toSet()
                                                    existingMasks[itemReference]?.copy(hiddenWordIndexes = allWordIndexes)
                                                        ?: QuranWordMask(itemReference, allWordIndexes)
                                                }
                                                val updated = session.copy(mode = mode, references = references, wordMasks = masks, currentReference = references.first())
                                                withContext(Dispatchers.IO) { host.studyRepository.saveMemorizationSession(updated) }
                                                activeHifzSession = updated
                                                activeHifzReference = references.first()
                                                activeHifzText = QuranWsHafsTextSource.ayahText(references.first().surah, references.first().ayah)
                                            } catch (failure: Exception) {
                                                Toast.makeText(this@QuranStandaloneActivity, failure.message ?: "تعذر إنشاء جلسة متعددة الآيات.", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                val now = System.currentTimeMillis()
                                val due = mastery.filter { it.nextReviewAtEpochMillis?.let { time -> time <= now } == true }
                                val average = if (mastery.isEmpty()) 0 else mastery.sumOf { it.masteryPercent } / mastery.size
                                QuranHifzCenterScreen(
                                    dueReviews = due.map { item ->
                                        QuranReviewCardState(
                                            key = "${item.reference.surah}:${item.reference.ayah}",
                                            referenceLabel = "سورة ${item.reference.surah} • آية ${item.reference.ayah}",
                                            masteryPercent = item.masteryPercent,
                                            dueLabel = "مستحقة الآن"
                                        )
                                    },
                                    overallMasteryPercent = average,
                                    onStartNewMemorization = {
                                        val kind = if (center == QuranCenterDestination.MURAJAAH) QuranPlanKind.MURAJAAH else QuranPlanKind.HIFZ
                                        val activePlan = plans.firstOrNull { it.kind == kind && it.status == QuranPlanStatus.ACTIVE }
                                        if (activePlan == null) editorKind = kind
                                        else { pendingHifzPlanId = activePlan.id; showHifzEntry = true }
                                    },
                                    onStartReview = { key ->
                                        val parts = key.split(":")
                                        val reference = QuranAyahReference(parts[0].toInt(), parts[1].toInt())
                                        val kind = if (center == QuranCenterDestination.MURAJAAH) QuranPlanKind.MURAJAAH else QuranPlanKind.HIFZ
                                        val activePlan = plans.firstOrNull { it.kind == kind && it.status == QuranPlanStatus.ACTIVE }
                                        if (activePlan == null) {
                                            pendingHifzReference = reference
                                            editorKind = kind
                                        } else scope.launch { startHifzSession(activePlan.id, reference) }
                                    },
                                    onStartRandomTest = {
                                        val weakest = mastery.randomOrNull()
                                        if (weakest != null) {
                                            val kind = if (center == QuranCenterDestination.MURAJAAH) QuranPlanKind.MURAJAAH else QuranPlanKind.HIFZ
                                            val activePlan = plans.firstOrNull { it.kind == kind && it.status == QuranPlanStatus.ACTIVE }
                                            if (activePlan == null) { pendingHifzReference = weakest.reference; editorKind = kind }
                                            else scope.launch { startHifzSession(activePlan.id, weakest.reference) }
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize(),
                                    onOpenPlans = { showHifzPlanList = true },
                                    title = if (center == QuranCenterDestination.MURAJAAH) "مركز المراجعة" else "مركز الحفظ الجديد",
                                    subtitle = if (center == QuranCenterDestination.MURAJAAH)
                                        "مراجعة المواضع المستحقة وتثبيت الحفظ" else "حفظ جديد وإتقان تدريجي للآيات",
                                    plansButtonLabel = if (center == QuranCenterDestination.MURAJAAH) "خطط المراجعة" else "خطط الحفظ",
                                    canStartRandomTest = mastery.isNotEmpty()
                                )
                            }
                            }
                        }
                        QuranCenterDestination.TAFSIR -> {
                            QuranStandaloneTafsirScreen(
                                onBack = { selectedCenter = null },
                                onOpenDownloads = { selectedCenter = QuranCenterDestination.DOWNLOADS }
                            )
                        }
                        QuranCenterDestination.TRANSLATIONS -> {
                            QuranStandaloneTranslationsScreen(
                                onBack = { selectedCenter = null },
                                onOpenDownloads = { selectedCenter = QuranCenterDestination.DOWNLOADS }
                            )
                        }
                        QuranCenterDestination.WORD_MEANINGS -> {
                            QuranStandaloneWordMeaningsScreen(
                                onBack = { selectedCenter = null },
                                onOpenDownloads = { selectedCenter = QuranCenterDestination.DOWNLOADS }
                            )
                        }
                        QuranCenterDestination.DOWNLOADS -> {
                            val pinnedPackages = downloadRepository.pinnedContentPackages()
                            val entries = buildList {
                                downloadCatalog.forEach { item ->
                                    val work = downloadWorkInfos[item.packageId]
                                    val state = work?.state
                                    val installed = installedPackages[item.packageId] == true
                                    val supportedInstaller = item.category in setOf(QuranDownloadCatalogContract.CATEGORY_QURAN_TEXT, QuranWsMadinahPackageContract.CATEGORY, "tafsir", QuranDownloadCatalogContract.CATEGORY_TAJWEED_WORD_MEANINGS)
                                    val downloading = state == WorkInfo.State.ENQUEUED || state == WorkInfo.State.RUNNING || state == WorkInfo.State.BLOCKED
                                    val progressValue = work?.progress?.getInt("download_progress", -1)?.takeIf { it >= 0 }
                                    add(QuranStandaloneDownloadEntry(
                                        id = item.packageId,
                                        title = item.title,
                                        source = "${item.sourceName} • ${item.edition.ifBlank { item.version }} • ${item.licenseName}",
                                        coverage = item.description,
                                        sizeLabel = "%.1f MB".format(item.sizeBytes / (1024.0 * 1024.0)),
                                        status = when {
                                            installed -> "مثبتة • ${item.version}"
                                            !supportedInstaller -> "المصدر ظاهر، لكن لا يوجد مثبت معتمد لهذا النوع بعد"
                                            downloading -> "جارٍ التنزيل ${progressValue ?: 0}%"
                                            state == WorkInfo.State.FAILED -> work?.outputData?.getString("download_error")?.let { "فشل التنزيل: $it" } ?: "فشل التنزيل — يمكن إعادة المحاولة"
                                            state == WorkInfo.State.CANCELLED -> "أُلغي التنزيل"
                                            else -> "غير مثبتة"
                                        },
                                        progress = progressValue?.div(100f),
                                        installed = installed,
                                        downloading = downloading,
                                        canDownload = supportedInstaller && !installed && !downloading,
                                        canRemove = item.category == QuranDownloadCatalogContract.CATEGORY_QURAN_TEXT || item.category == "tafsir",
                                        pinned = false
                                    ))
                                }
                                pinnedPackages.filterNot { pinned ->
                                    downloadCatalog.any { it.packageId == pinned.packageId && it.category == pinned.category }
                                }.forEach { item ->
                                    val entryId = "pinned:${item.packageId}"
                                    val work = downloadWorkInfos[entryId]
                                    val state = work?.state
                                    val installed = installedPackages[entryId] == true
                                    val downloading = state == WorkInfo.State.ENQUEUED || state == WorkInfo.State.RUNNING || state == WorkInfo.State.BLOCKED
                                    val progressValue = work?.progress?.getInt("download_progress", -1)?.takeIf { it >= 0 }
                                    add(QuranStandaloneDownloadEntry(
                                        id = entryId,
                                        title = item.title,
                                        source = item.sourceEdition,
                                        coverage = item.coverageLabel,
                                        sizeLabel = "%.1f MB".format(item.sizeBytes / (1024.0 * 1024.0)),
                                        status = when {
                                            installed -> "مثبتة • ${item.version}"
                                            downloading -> "جارٍ التنزيل ${progressValue ?: 0}%"
                                            state == WorkInfo.State.FAILED -> work?.outputData?.getString("download_error")?.let { "فشل التنزيل: $it" } ?: "فشل التنزيل — يمكن إعادة المحاولة"
                                            state == WorkInfo.State.CANCELLED -> "أُلغي التنزيل"
                                            else -> "غير مثبتة"
                                        },
                                        progress = progressValue?.div(100f),
                                        installed = installed,
                                        downloading = downloading,
                                        canDownload = !installed && !downloading,
                                        // Word meanings are stored in the same verified archive as the Uthmani text.
                                        // Removing this row must not accidentally remove the text package too.
                                        canRemove = item.category == "tafsir",
                                        pinned = true,
                                        packageId = item.packageId
                                    ))
                                }
                                if (downloadCatalog.none { it.category.contains("translation", ignoreCase = true) || it.packageId.contains("translation", ignoreCase = true) }) {
                                    add(QuranStandaloneDownloadEntry(
                                        id = "translation-package-pending",
                                        title = "ترجمات معاني القرآن",
                                        source = "QuranEnc.com • شروط إعادة نشر موثقة",
                                        coverage = "اختر ترجمة ونزّل نسختها الكاملة بعد التحقق من 6,236 آية.",
                                        sizeLabel = "غير متاح",
                                        status = "افتح مركز الترجمات لاختيار النسخة وتنزيلها",
                                        progress = null,
                                        installed = false,
                                        downloading = false,
                                        canDownload = false,
                                        canRemove = false,
                                        pinned = false
                                    ))
                                }
                                if (downloadCatalog.none { it.category.contains("recitation", ignoreCase = true) || it.packageId.contains("recitation", ignoreCase = true) }) {
                                    add(QuranStandaloneDownloadEntry(
                                        id = "recitation-downloads-pending",
                                        title = "تنزيل التلاوات دون اتصال",
                                        source = "حقوق إعادة التوزيع: قيد التحقق",
                                        coverage = "يتطلب اعتماد حقوق كل قارئ وتسجيل قبل إتاحة التنزيل.",
                                        sizeLabel = "غير متاح",
                                        status = "التنزيل متوقف لحين التحقق من الحقوق",
                                        progress = null,
                                        installed = false,
                                        downloading = false,
                                        canDownload = false,
                                        canRemove = false,
                                        pinned = false
                                    ))
                                }
                                run {
                                    val id = QuranTasmeeAsrPackageContract.PACKAGE_ID
                                    val work = downloadWorkInfos[id]
                                    val state = work?.state
                                    val installed = installedPackages[id] == true
                                    val downloading = state == WorkInfo.State.ENQUEUED ||
                                        state == WorkInfo.State.RUNNING || state == WorkInfo.State.BLOCKED
                                    val progressValue = work?.progress?.getInt("download_progress", -1)
                                        ?.takeIf { it >= 0 }
                                    val expectedBytes = QuranTasmeeAsrPackageContract.EXPECTED_SIZE_BYTES
                                    val packageReady = expectedBytes in 1..QuranTasmeeAsrPackageContract.MAX_PACKAGE_BYTES &&
                                        QuranTasmeeAsrPackageContract.SHA256.matches(Regex("^[a-fA-F0-9]{64}$"))
                                    add(QuranStandaloneDownloadEntry(
                                        id = id,
                                        title = "بيانات نموذج التسميع دون اتصال",
                                        source = "Tilawi FastConformer • النموذج الصوتي — ARM64",
                                        coverage = "حزمة بيانات اختيارية للنموذج فقط؛ محرك ONNX Runtime مضمّن داخل التطبيق. المعالجة محلية ولا يُرفع الصوت أو النص.",
                                        sizeLabel = if (packageReady) "%.1f MB".format(expectedBytes / (1024.0 * 1024.0)) else "قيد تجهيز الحزمة",
                                        status = when {
                                            installed -> "مثبتة • ${QuranTasmeeAsrPackageContract.VERSION}"
                                            downloading -> "جارٍ التنزيل ${progressValue ?: 0}%"
                                            state == WorkInfo.State.FAILED -> work?.outputData?.getString("download_error")?.let { "فشل التنزيل: $it" } ?: "فشل التنزيل — يمكن إعادة المحاولة"
                                            state == WorkInfo.State.CANCELLED -> "أُلغي التنزيل"
                                            packageReady -> "تنزيل اختياري يدوي • يحتاج اتصال Wi-Fi"
                                            else -> "لم تُنشر الحزمة بعد"
                                        },
                                        progress = progressValue?.div(100f),
                                        installed = installed,
                                        downloading = downloading,
                                        canDownload = packageReady && !installed && !downloading,
                                        canRemove = installed,
                                        pinned = true
                                    ))
                                }
                            }
                            QuranStandaloneDownloadsScreen(
                                entries = entries,
                                catalogError = downloadCatalogError,
                                catalogLoading = downloadCatalogLoading,
                                availableStorageLabel = "%.1f MB".format(downloadRepository.availableStorageBytes() / (1024.0 * 1024.0)),
                                onBack = { selectedCenter = null },
                                onOpenTranslations = { selectedCenter = QuranCenterDestination.TRANSLATIONS },
                                onRetry = { scope.launch { refreshDownloadCatalog() } },
                                onDownload = { entry ->
                                    scope.launch(Dispatchers.IO) {
                                        runCatching {
                                            when {
                                                entry.id == QuranTasmeeAsrPackageContract.PACKAGE_ID -> downloadRepository.enqueueTasmeeAsr()
                                                entry.pinned -> downloadRepository.enqueuePinnedContent(entry.packageId)
                                                else -> downloadCatalog.firstOrNull { it.packageId == entry.id }?.let { downloadRepository.enqueue(it) }
                                            }
                                                ?: error("الحزمة لم تعد موجودة في الكتالوج الحالي.")
                                        }.onFailure { downloadCatalogError = it.message ?: "تعذر بدء التنزيل." }
                                        refreshDownloadCatalog()
                                        refreshDownloadWorkInfo()
                                    }
                                },
                                onCancel = { entry ->
                                    scope.launch(Dispatchers.IO) {
                                        when {
                                            entry.id == QuranTasmeeAsrPackageContract.PACKAGE_ID -> downloadRepository.cancelTasmeeAsr()
                                            entry.pinned -> downloadRepository.cancelPinnedContent(entry.packageId)
                                            else -> downloadCatalog.firstOrNull { it.packageId == entry.id }?.let { downloadRepository.cancel(it) }
                                        }
                                        refreshDownloadWorkInfo()
                                    }
                                },
                                onRemove = { entry ->
                                    scope.launch(Dispatchers.IO) {
                                        runCatching {
                                            when {
                                                entry.id == QuranTasmeeAsrPackageContract.PACKAGE_ID -> {
                                                    asrRecognitionService.close()
                                                    downloadRepository.removeTasmeeAsr()
                                                }
                                                entry.pinned -> downloadRepository.removePinnedTafsir(entry.packageId)
                                                else -> downloadCatalog.firstOrNull { it.packageId == entry.id }?.let { downloadRepository.remove(it) }
                                            }
                                                ?: error("الحزمة لم تعد موجودة في الكتالوج الحالي.")
                                        }.onFailure { downloadCatalogError = it.message ?: "تعذرت إزالة الحزمة." }
                                        refreshDownloadCatalog()
                                    }
                                }
                            )
                        }
                        QuranCenterDestination.TASMEE -> {
                            QuranTasmeeCenterScreen(
                                attempts = attempts.map { item ->
                                    QuranTasmeeCardState(
                                        id = item.id,
                                        title = item.references.joinToString { "سورة ${it.surah} • آية ${it.ayah}" },
                                        dateLabel = java.time.Instant.ofEpochMilli(item.createdAtEpochMillis).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString(),
                                        durationLabel = if (item.durationMillis >= 60_000) "${item.durationMillis / 60_000} دقيقة" else "${item.durationMillis / 1_000} ثانية",
                                        mistakeCount = item.mistakes.size,
                                        hasPrivateRecording = item.privateRecordingLocation != null,
                                        comparisonStatusLabel = when (item.textComparisonStatus) {
                                            TextComparisonStatus.NOT_RUN -> "لم تُجرَ مقارنة"
                                            TextComparisonStatus.ASSISTIVE_ONLY -> "مساعدة فقط دون اعتماد آلي"
                                            TextComparisonStatus.UNAVAILABLE -> "غير متاحة في النسخة الحالية"
                                        }
                                    )
                                },
                                onRecord = { tasmeeStatusMessage = null; showTasmeeRecorder = true },
                                recognitionPackageInstalled = installedPackages[QuranTasmeeAsrPackageContract.PACKAGE_ID] == true,
                                isRecognitionRunning = isTasmeeRecognizing,
                                statusMessage = tasmeeStatusMessage,
                                onOpenDownloads = { selectedCenter = QuranCenterDestination.DOWNLOADS },
                                onAnalyze = { id ->
                                    val attempt = attempts.firstOrNull { it.id == id }
                                    if (attempt == null) {
                                        tasmeeStatusMessage = "تعذر العثور على جلسة التسميع المطلوبة."
                                    } else {
                                        scope.launch { analyzeTasmeeAttempt(attempt) }
                                    }
                                },
                                onReplay = { id ->
                                    attempts.firstOrNull { it.id == id }?.privateRecordingLocation?.let(::playTasmeeRecording)
                                },
                                onDelete = { id ->
                                    scope.launch {
                                        val attempt = attempts.firstOrNull { it.id == id }
                                        attempt?.privateRecordingLocation?.let { location ->
                                            runCatching {
                                                deleteTasmeeRecordingFile(location)
                                            }
                                        }
                                        host.studyRepository.deleteTasmeeRecording(id)
                                        refreshCenterData()
                                    }
                                },
                                modifier = Modifier.fillMaxSize(),
                                onReview = { id -> selectedTasmeeAttempt = attempts.firstOrNull { it.id == id } }
                            )
                        }
                        QuranCenterDestination.RECITATIONS -> {
                            QuranStandaloneRecitationsScreen(
                                player = recitationPlayer,
                                onPlaybackChanged = { label, playing ->
                                    recitationPlayerLabel = label
                                    recitationPlayerPlaying = playing
                                },
                                onBack = { selectedCenter = null }
                            )
                        }
                        QuranCenterDestination.TOPICS -> {
                            QuranTopicsCenterScreen(
                                topics = topics.map { topic ->
                                    QuranTopicCardState(topic.id, topic.title, topic.description, topicLinkCounts[topic.id] ?: 0, topic.edition, topic.tags)
                                },
                                onOpenTopic = { id ->
                                    scope.launch {
                                        selectedTopic = topics.firstOrNull { it.id == id }
                                        selectedTopicLinks = host.studyRepository.topicLinks(id)
                                    }
                                },
                                modifier = Modifier.fillMaxSize(),
                                onCreateTopic = { selectedTopic = null; showTopicEditor = true }
                            )
                        }
                        QuranCenterDestination.PERSONAL_LIBRARY -> {
                            QuranStandalonePersonalLibraryScreen(
                                store = readerLibraryStore,
                                studyRepository = host.studyRepository,
                                onBack = { selectedCenter = null },
                                onOpenPage = { page -> readerPageNumber = page; selectedCenter = QuranCenterDestination.MUSHAF },
                                onSearch = { query -> searchQuery = query; selectedCenter = QuranCenterDestination.MUSHAF; showSearch = true }
                            )
                        }
                        QuranCenterDestination.CALENDAR -> {
                            QuranStandaloneCalendarScreen(
                                host = host,
                                onBack = {
                                    selectedCenter = calendarReturnCenter
                                    calendarReturnCenter = null
                                },
                                onOpenPlanCenter = { kind ->
                                    calendarReturnCenter = null
                                    selectedCenter = when (kind) {
                                        QuranPlanKind.WIRD -> QuranCenterDestination.WIRD
                                        QuranPlanKind.KHATMAH -> QuranCenterDestination.KHATMAH
                                        QuranPlanKind.HIFZ -> QuranCenterDestination.HIFZ
                                        QuranPlanKind.MURAJAAH -> QuranCenterDestination.MURAJAAH
                                    }
                                }
                            )
                        }
                        QuranCenterDestination.STATISTICS -> {
                            QuranStandaloneStatisticsScreen(
                                repository = host.studyRepository,
                                calendarTime = host.calendarTime,
                                onBack = { selectedCenter = null }
                            )
                        }
                        QuranCenterDestination.SETTINGS -> {
                            QuranStandaloneSettingsScreen(
                                store = readerSettingsStore,
                                onBack = { selectedCenter = null }
                            )
                        }
                        else -> QuranCenterOverviewScreen(
                            center = center.toOverviewCenter(),
                            onBack = { selectedCenter = null },
                            savedPlans = plans.filter { it.kind == center.toPlanKind() }.map { it.title },
                            onCreatePlan = center.toPlanKind()?.let { kind -> { editorKind = kind } }
                        )
                    }
                }
                    recitationPlayerLabel?.let { label ->
                        androidx.compose.material3.Card(
                            modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            colors = androidx.compose.material3.CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            androidx.compose.foundation.layout.Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text("التلاوة مستمرة", color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp)
                                    Text(label, color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp, maxLines = 1)
                                }
                                TextButton(onClick = {
                                    val changed = if (recitationPlayerPlaying) {
                                        recitationPlayer.pause()
                                    } else {
                                        recitationPlayer.resume()
                                    }
                                    if (changed) recitationPlayerPlaying = !recitationPlayerPlaying
                                }) {
                                    Text(if (recitationPlayerPlaying) "إيقاف مؤقت" else "استئناف")
                                }
                                TextButton(onClick = {
                                    recitationPlayer.stop()
                                    recitationPlayerLabel = null
                                    recitationPlayerPlaying = false
                                }) { Text("إيقاف") }
                            }
                        }
                    }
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
                                host.studyRepository.savePlan(plan)
                                schedulePlanReminder(plan)
                                refreshCenterData()
                                editorKind = null
                                if (kind == QuranPlanKind.HIFZ || kind == QuranPlanKind.MURAJAAH) {
                                    pendingHifzPlanId = plan.id
                                    val pendingReference = pendingHifzReference
                                    if (pendingReference != null) {
                                        pendingHifzReference = null
                                        startHifzSession(plan.id, pendingReference)
                                    } else showHifzEntry = true
                                }
                            }
                        }
                    )
                }

                selectedPlan?.let { plan ->
                    AlertDialog(
                        onDismissRequest = { selectedPlan = null },
                        title = { Text(plan.title) },
                        text = {
                            Text("${plan.kind.name} • ${plan.target.unit} ${plan.target.start}–${plan.target.endInclusive}\n${plan.schedule.recurrence.name} • ${plan.schedule.startDate}")
                        },
                        confirmButton = { TextButton(onClick = { selectedPlan = null }) { Text("إغلاق") } },
                        dismissButton = {
                            TextButton(onClick = {
                                scope.launch {
                                    host.calendarTime.cancelReminder(StandaloneQuranCalendarTimeHost.reminderWorkName(plan.id))
                                    host.studyRepository.deletePlan(plan.id)
                                    selectedPlan = null
                                    refreshCenterData()
                                }
                            }) { Text("حذف الخطة") }
                        }
                    )
                }



                if (showHifzEntry) {
                    QuranHifzEntryDialog(
                        surahAyahCount = QuranWsHafsTextSource::surahAyahCount,
                        onDismiss = { showHifzEntry = false },
                        onStart = { reference ->
                            val planId = pendingHifzPlanId ?: plans.firstOrNull {
                                (it.kind == QuranPlanKind.HIFZ || it.kind == QuranPlanKind.MURAJAAH) &&
                                    it.status == QuranPlanStatus.ACTIVE
                            }?.id
                            if (planId != null) {
                                showHifzEntry = false
                                scope.launch { startHifzSession(planId, reference) }
                            }
                        }
                    )
                }

                selectedTasmeeAttempt?.let { attempt ->
                    QuranTasmeeAttemptReviewDialog(
                        attempt = attempt,
                        surahAyahCount = QuranWsHafsTextSource::surahAyahCount,
                        onDismiss = { selectedTasmeeAttempt = null },
                        onSaveMistake = { mistake ->
                            scope.launch {
                                host.studyRepository.saveTasmeeAttempt(
                                    attempt.copy(mistakes = attempt.mistakes + mistake)
                                )
                                selectedTasmeeAttempt = null
                                refreshCenterData()
                            }
                        }
                    )
                }

                if (showTasmeeRecorder) {
                    QuranTasmeeRecordDialog(
                        surahAyahCount = QuranWsHafsTextSource::surahAyahCount,
                        onDismiss = { showTasmeeRecorder = false },
                        onStart = { references ->
                            pendingTasmeeReferences = references
                            showTasmeeRecorder = false
                            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                isRecording = startTasmeeRecording()
                            } else {
                                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    )
                }

                if (isRecording) {
                    AlertDialog(
                        onDismissRequest = { },
                        title = { Text("التسجيل جارٍ") },
                        text = { Text("${pendingTasmeeReferences.joinToString("، ") { "سورة ${it.surah} • آية ${it.ayah}" }}\nالتسجيل محفوظ محليًا ولن يُرفع.") },
                        confirmButton = {
                            Button(onClick = {
                                val result = stopTasmeeRecording()
                                isRecording = false
                                val references = pendingTasmeeReferences
                                if (result != null && references.isNotEmpty()) {
                                    val (file, duration) = result
                                    val planId = plans.firstOrNull {
                                        (it.kind == QuranPlanKind.HIFZ || it.kind == QuranPlanKind.MURAJAAH) &&
                                            it.status == QuranPlanStatus.ACTIVE
                                    }?.id
                                    scope.launch {
                                        val attempt = QuranTasmeeAttempt(
                                            id = UUID.randomUUID().toString(),
                                            planId = planId,
                                            references = references,
                                            privateRecordingLocation = file.absolutePath,
                                            durationMillis = duration,
                                            mistakes = emptyList(),
                                            textComparisonStatus = TextComparisonStatus.NOT_RUN,
                                            createdAtEpochMillis = System.currentTimeMillis()
                                        )
                                        host.studyRepository.saveTasmeeAttempt(attempt)
                                        pendingTasmeeReferences = emptyList()
                                        refreshCenterData()

                                        val asrInstalled = withContext(Dispatchers.IO) {
                                            downloadRepository.isTasmeeAsrInstalled()
                                        }
                                        if (asrInstalled) {
                                            analyzeTasmeeAttempt(attempt)
                                        } else {
                                            tasmeeStatusMessage = "تم حفظ التسجيل محليًا. نزّل بيانات محرك التسميع من مركز التنزيل ثم استخدم «تحليل التسجيل» لهذه الجلسة."
                                        }
                                    }
                                }
                            }) { Text("إيقاف وحفظ") }
                        }
                    )
                }

                if (showTopicEditor) {
                    QuranTopicEditorDialog(
                        existing = selectedTopic,
                        onDismiss = { showTopicEditor = false },
                        onSave = { topic ->
                            scope.launch {
                                host.studyRepository.saveTopic(topic)
                                showTopicEditor = false
                                selectedTopic = topic
                                refreshCenterData()
                                selectedTopicLinks = host.studyRepository.topicLinks(topic.id)
                            }
                        }
                    )
                }

                if (showTopicAyahEditor) {
                    QuranTopicAyahDialog(
                        surahAyahCount = QuranWsHafsTextSource::surahAyahCount,
                        onDismiss = { showTopicAyahEditor = false },
                        onSave = { reference, relation ->
                            val topic = selectedTopic
                            if (topic != null) scope.launch {
                                val updated = selectedTopicLinks.filterNot { it.reference == reference } +
                                    QuranTopicAyahLink(topic.id, reference, relation)
                                host.studyRepository.replaceTopicLinks(topic.id, updated)
                                selectedTopicLinks = updated
                                showTopicAyahEditor = false
                                refreshCenterData()
                            }
                        }
                    )
                }

                if (!showTopicEditor && !showTopicAyahEditor) selectedTopic?.let { topic ->
                    QuranTopicDetailDialog(
                        topic = topic,
                        links = selectedTopicLinks,
                        onDismiss = { selectedTopic = null },
                        onAddAyah = { showTopicAyahEditor = true },
                        onEdit = { showTopicEditor = true },
                        onDelete = {
                            scope.launch {
                                host.studyRepository.deleteTopic(topic.id)
                                selectedTopic = null
                                selectedTopicLinks = emptyList()
                                refreshCenterData()
                            }
                        },
                        onRemoveAyah = { reference ->
                            scope.launch {
                                val updated = selectedTopicLinks.filterNot { it.reference == reference }
                                host.studyRepository.replaceTopicLinks(topic.id, updated)
                                selectedTopicLinks = updated
                                refreshCenterData()
                            }
                        }
                    )
                }

                selectedWordMeaning?.let { meaning ->
                    QuranWordMeaningDialog(
                        meaning = meaning,
                        onDismiss = { selectedWordMeaning = null },
                        onOpenTafsir = {
                            selectedWordMeaning = null
                            selectedCenter = QuranCenterDestination.TAFSIR
                        }
                    )
                }

                pendingOptionalAsset?.let { asset ->
                    val title = if (asset == "tajweed") "بيانات ألوان التجويد" else "زخارف المصحف"
                    AlertDialog(
                        onDismissRequest = { pendingOptionalAsset = null },
                        title = { Text("تنزيل $title؟") },
                        text = {
                            Text("هذه بيانات إضافية اختيارية وليست ضمن التطبيق الأساسي. لن يبدأ أي تنزيل إلا بعد موافقتك، ويمكنك متابعة قراءة المصحف دونها.")
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                pendingOptionalAsset = null
                                scope.launch {
                                    try {
                                        withContext(Dispatchers.IO) {
                                            if (asset == "tajweed") {
                                                QuranWsTajweedSchemeStore(applicationContext).install()
                                            } else {
                                                QuranWsOrnamentsRepository(File(filesDir, "quran-ws")).loadBytes()
                                                    ?: error("تعذر تنزيل زخارف المصحف.")
                                            }
                                        }
                                        readerAppearance = if (asset == "tajweed") {
                                            readerAppearance.copy(tajweedEnabled = true)
                                        } else {
                                            readerAppearance.copy(ornamentsEnabled = true)
                                        }
                                        readerSettingsStore.save(readerAppearance)
                                        loadReaderPage(readerPageNumber)
                                    } catch (failure: Exception) {
                                        readerError = failure.message ?: "تعذر تنزيل البيانات الاختيارية."
                                    }
                                }
                            }) { Text("تنزيل وتفعيل") }
                        },
                        dismissButton = {
                            TextButton(onClick = { pendingOptionalAsset = null }) { Text("ليس الآن") }
                        }
                    )
                }

                if (showPagePicker) {
                    AlertDialog(
                        onDismissRequest = { showPagePicker = false },
                        title = { Text("الانتقال إلى صفحة") },
                        text = {
                            androidx.compose.material3.OutlinedTextField(
                                value = pagePickerText,
                                onValueChange = { pagePickerText = it.filter(Char::isDigit).take(3) },
                                label = { Text("رقم الصفحة من 1 إلى 604") },
                                singleLine = true
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                val requested = pagePickerText.toIntOrNull()
                                if (requested != null && requested in 1..604) {
                                    scope.launch { recordReaderPage(readerPageNumber); readerPageNumber = requested }
                                    showPagePicker = false
                                } else readerError = "رقم الصفحة يجب أن يكون بين 1 و604."
                            }) { Text("انتقال") }
                        },
                        dismissButton = { TextButton(onClick = { showPagePicker = false }) { Text("إلغاء") } }
                    )
                }

                if (showCalendar) {
                    val today = host.calendarTime.operationalDate(System.currentTimeMillis())
                    val upcoming = plans.filter { it.status == QuranPlanStatus.ACTIVE }.flatMap { plan ->
                        val through = plan.schedule.endDate ?: today.plusDays(60)
                        QuranStudyCenterEngine.scheduledDates(plan, maxOf(today, plan.schedule.startDate), through)
                            .take(12).map { date -> "$date • ${plan.title}" }
                    }.sorted()
                    AlertDialog(
                        onDismissRequest = { showCalendar = false },
                        title = { Text("تقويم الأوراد والختمات") },
                        text = { Text(upcoming.ifEmpty { listOf("لا توجد مواعيد مجدولة حاليًا.") }.joinToString("\n")) },
                        confirmButton = { TextButton(onClick = { showCalendar = false }) { Text("إغلاق") } }
                    )
                }
                if (showSearch) {
                    AlertDialog(
                        onDismissRequest = { showSearch = false },
                        title = { Text("البحث في القرآن") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                androidx.compose.material3.OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    label = { Text("كلمة أو عبارة من القرآن") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(onClick = {
                                    scope.launch {
                                        try {
                                            val corpus = withContext(Dispatchers.IO) { QuranOfflinePackageRepository(applicationContext).load() }
                                                ?: error("ثبّت حزمة نص القرآن من مركز التنزيل أولًا.")
                                            withContext(Dispatchers.IO) { readerLibraryStore.recordSearch(searchQuery) }
                                            searchResults = withContext(Dispatchers.Default) { QuranSearchEngine.search(corpus.ayahs, searchQuery, limit = 100) }
                                            searchError = if (searchResults.isEmpty()) "لا توجد نتائج مطابقة." else null
                                        } catch (failure: Exception) {
                                            searchError = failure.message ?: "تعذر البحث في المصحف."
                                            searchResults = emptyList()
                                        }
                                    }
                                }, enabled = searchQuery.isNotBlank()) { Text("بحث") }
                                searchError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                                    items(searchResults, key = { it.surahNumber.toString() + ":" + it.ayahNumber }) { hit ->
                                        Column(Modifier.fillMaxWidth().clickable {
                                            readerPageNumber = hit.pageNumber
                                            selectedCenter = QuranCenterDestination.MUSHAF
                                            showSearch = false
                                        }.padding(vertical = 7.dp)) {
                                            Text(hit.exactArabicText, color = MaterialTheme.colorScheme.onSurface)
                                            Text("سورة ${hit.surahNumber} • آية ${hit.ayahNumber} • صفحة ${hit.pageNumber}", color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = { TextButton(onClick = { showSearch = false }) { Text("إغلاق") } }
                    )
                }
                if (bookmarkEditorOpen) {
                    AlertDialog(
                        onDismissRequest = { bookmarkEditorOpen = false },
                        title = { Text("حفظ موضع في مكتبتي") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                bookmarkTarget?.let { Text("سورة ${it.surah} • آية ${it.ayah} • صفحة $bookmarkPage", color = MaterialTheme.colorScheme.secondary) }
                                androidx.compose.material3.OutlinedTextField(
                                    value = bookmarkLabelDraft,
                                    onValueChange = { bookmarkLabelDraft = it.take(80); bookmarkError = null },
                                    label = { Text("اسم الموضع (اختياري)") },
                                    placeholder = { Text("مثال: مراجعة آيات الصبر") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                bookmarkError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                val reference = bookmarkTarget
                                if (reference == null) bookmarkError = "تعذر تحديد موضع الحفظ."
                                else {
                                    scope.launch {
                                        try {
                                            withContext(Dispatchers.IO) {
                                                readerLibraryStore.saveBookmark(QuranBookmark(
                                                    surahNumber = reference.surah,
                                                    ayahNumber = reference.ayah,
                                                    pageNumber = bookmarkPage,
                                                    label = bookmarkLabelDraft.trim(),
                                                    createdAtEpochMillis = System.currentTimeMillis()
                                                ))
                                            }
                                            bookmarkEditorOpen = false
                                            Toast.makeText(this@QuranStandaloneActivity, "تم حفظ الموضع في مكتبتك.", Toast.LENGTH_SHORT).show()
                                        } catch (failure: Exception) {
                                            bookmarkError = failure.message ?: "تعذر حفظ الموضع."
                                        }
                                    }
                                }
                            }) { Text("حفظ") }
                        },
                        dismissButton = { TextButton(onClick = { bookmarkEditorOpen = false }) { Text("إلغاء") } }
                    )
                }
                if (noteEditorOpen) {
                    AlertDialog(
                        onDismissRequest = { noteEditorOpen = false },
                        title = { Text("ملاحظة قرآنية") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                noteTarget?.let { Text("سورة ${it.surah} • آية ${it.ayah}", color = MaterialTheme.colorScheme.secondary) }
                                androidx.compose.material3.OutlinedTextField(
                                    value = noteDraft,
                                    onValueChange = { noteDraft = it; noteError = null },
                                    label = { Text("اكتب ملاحظتك الخاصة") },
                                    minLines = 4,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                noteError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                val reference = noteTarget
                                val body = noteDraft.trim()
                                if (reference == null || body.isBlank()) {
                                    noteError = "اكتب الملاحظة أولًا."
                                } else {
                                    val now = System.currentTimeMillis()
                                    scope.launch {
                                        try {
                                            withContext(Dispatchers.IO) {
                                                readerLibraryStore.saveNote(QuranReaderNote(
                                                    id = UUID.randomUUID().toString(),
                                                    surahNumber = reference.surah,
                                                    ayahNumber = reference.ayah,
                                                    pageNumber = notePage,
                                                    content = body,
                                                    createdAtEpochMillis = now,
                                                    updatedAtEpochMillis = now
                                                ))
                                            }
                                            noteEditorOpen = false
                                            Toast.makeText(this@QuranStandaloneActivity, "تم حفظ الملاحظة في مكتبتك الخاصة.", Toast.LENGTH_SHORT).show()
                                        } catch (failure: Exception) {
                                            noteError = failure.message ?: "تعذر حفظ الملاحظة."
                                        }
                                    }
                                }
                            }) { Text("حفظ") }
                        },
                        dismissButton = { TextButton(onClick = { noteEditorOpen = false }) { Text("إلغاء") } }
                    )
                }
            }
        }
    }
    private var mediaRecorder: MediaRecorder? = null
    private var recordingFile: File? = null
    private var recordingStartedAt: Long = 0L
    private var mediaPlayer: MediaPlayer? = null

    private fun startTasmeeRecording(): Boolean {
        if (mediaRecorder != null) return false
        val directory = File(filesDir, "quran-tasmee-recordings")
        if (!directory.exists() && !directory.mkdirs()) return false
        val output = File(directory, "tasmee-${System.currentTimeMillis()}.m4a")
        var lastError: Exception? = null
        // Prefer the model's native 16 kHz input; fall back to a widely supported AAC rate if needed.
        for ((sampleRate, bitRate) in listOf(16_000 to 64_000, 44_100 to 96_000)) {
            var recorder: MediaRecorder? = null
            try {
                val activeRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(this) else MediaRecorder()
                recorder = activeRecorder
                activeRecorder.setAudioSource(MediaRecorder.AudioSource.MIC)
                activeRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                activeRecorder.setAudioChannels(1)
                activeRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                activeRecorder.setAudioEncodingBitRate(bitRate)
                activeRecorder.setAudioSamplingRate(sampleRate)
                activeRecorder.setOutputFile(output.absolutePath)
                activeRecorder.prepare()
                activeRecorder.start()
                mediaRecorder = activeRecorder
                recordingFile = output
                recordingStartedAt = System.currentTimeMillis()
                return true
            } catch (error: Exception) {
                lastError = error
                runCatching { recorder?.release() }
                output.delete()
            }
        }
        Toast.makeText(this, "تعذر بدء التسجيل: ${lastError?.localizedMessage ?: "خطأ غير معروف"}", Toast.LENGTH_LONG).show()
        return false
    }

    private fun stopTasmeeRecording(): Pair<File, Long>? {
        val recorder = mediaRecorder ?: return null
        val file = recordingFile
        val duration = (System.currentTimeMillis() - recordingStartedAt).coerceAtLeast(0L)
        val stopped = runCatching { recorder.stop() }.isSuccess
        runCatching { recorder.reset() }
        runCatching { recorder.release() }
        mediaRecorder = null
        recordingFile = null
        recordingStartedAt = 0L
        if (!stopped || file == null || !file.isFile || file.length() == 0L) {
            file?.delete()
            Toast.makeText(this, "التسجيل قصير جدًا أو لم يُحفظ.", Toast.LENGTH_SHORT).show()
            return null
        }
        return file to duration
    }

    private fun playTasmeeRecording(location: String) {
        runCatching {
            mediaPlayer?.release()
            val uri = if (location.startsWith("content://")) Uri.parse(location) else Uri.fromFile(File(location))
            val player = MediaPlayer()
            player.setDataSource(this, uri)
            player.setOnPreparedListener { it.start() }
            player.setOnCompletionListener {
                it.release()
                if (mediaPlayer === it) mediaPlayer = null
            }
            player.setOnErrorListener { current, _, _ ->
                current.release()
                if (mediaPlayer === current) mediaPlayer = null
                true
            }
            mediaPlayer = player
            player.prepareAsync()
        }.onFailure {
            Toast.makeText(this, "تعذر تشغيل التسجيل.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteTasmeeRecordingFile(location: String) {
        runCatching {
            if (location.startsWith("content://")) contentResolver.delete(Uri.parse(location), null, null)
            else File(location).delete()
        }
    }

    override fun onDestroy() {
        mediaRecorder?.let { recorder ->
            runCatching { recorder.stop() }
            runCatching { recorder.release() }
            recordingFile?.delete()
        }
        mediaRecorder = null
        mediaPlayer?.release()
        mediaPlayer = null
        super.onDestroy()
    }

}

private fun toPlanCardState(plan: QuranStudyPlan): QuranPlanCardState {
    val unit = when (plan.target.unit) {
        QuranTargetUnit.AYAH -> "آية"
        QuranTargetUnit.PAGE -> "صفحة"
        QuranTargetUnit.SURAH -> "سورة"
        QuranTargetUnit.JUZ -> "جزء"
        QuranTargetUnit.HIZB -> "حزب"
    }
    val recurrence = when (plan.schedule.recurrence.name) {
        "ONCE" -> "مرة واحدة"
        "DAILY" -> "يومي"
        "WEEKLY" -> "أسبوعي"
        "MONTHLY" -> "شهري"
        "YEARLY" -> "سنوي"
        else -> "أيام مخصصة"
    }
    val target = if (plan.target.start == plan.target.endInclusive) "$unit ${plan.target.start}"
        else "$unit ${plan.target.start}–${plan.target.endInclusive}"
    return QuranPlanCardState(
        id = plan.id,
        title = plan.title,
        kindLabel = if (plan.kind == QuranPlanKind.KHATMAH) "ختمة" else "ورد",
        targetLabel = target,
        scheduleLabel = "$recurrence • من ${plan.schedule.startDate}" +
            (plan.schedule.endDate?.let { " إلى $it" } ?: ""),
        progressPercent = 0,
        completedLabel = "سجل القراءة لم يُربط بعد",
        isPaused = plan.status == QuranPlanStatus.PAUSED
    )
}

private fun QuranCenterDestination.toPlanKind(): QuranPlanKind? = when (this) {
    QuranCenterDestination.WIRD -> QuranPlanKind.WIRD
    QuranCenterDestination.KHATMAH -> QuranPlanKind.KHATMAH
    QuranCenterDestination.HIFZ -> QuranPlanKind.HIFZ
    QuranCenterDestination.MURAJAAH -> QuranPlanKind.MURAJAAH
    else -> null
}

private fun QuranCenterDestination.toOverviewCenter(): ai.bfb.azkar.quran.ui.QuranCenter = when (this) {
    QuranCenterDestination.MUSHAF -> ai.bfb.azkar.quran.ui.QuranCenter.MUSHAF
    QuranCenterDestination.WIRD -> ai.bfb.azkar.quran.ui.QuranCenter.WIRD
    QuranCenterDestination.KHATMAH -> ai.bfb.azkar.quran.ui.QuranCenter.KHATMAH
    QuranCenterDestination.HIFZ -> ai.bfb.azkar.quran.ui.QuranCenter.HIFZ
    QuranCenterDestination.MURAJAAH -> ai.bfb.azkar.quran.ui.QuranCenter.MURAJAAH
    QuranCenterDestination.TASMEE -> ai.bfb.azkar.quran.ui.QuranCenter.TASmee
    QuranCenterDestination.TAFSIR, QuranCenterDestination.TRANSLATIONS, QuranCenterDestination.WORD_MEANINGS -> ai.bfb.azkar.quran.ui.QuranCenter.TAFSIR
    QuranCenterDestination.TOPICS -> ai.bfb.azkar.quran.ui.QuranCenter.TOPICS
    QuranCenterDestination.RECITATIONS -> ai.bfb.azkar.quran.ui.QuranCenter.AUDIO
    QuranCenterDestination.DOWNLOADS -> ai.bfb.azkar.quran.ui.QuranCenter.DOWNLOADS
    QuranCenterDestination.PERSONAL_LIBRARY -> ai.bfb.azkar.quran.ui.QuranCenter.LIBRARY
    QuranCenterDestination.STATISTICS -> ai.bfb.azkar.quran.ui.QuranCenter.REPORTS
    QuranCenterDestination.SETTINGS -> ai.bfb.azkar.quran.ui.QuranCenter.SETTINGS
    QuranCenterDestination.CALENDAR -> ai.bfb.azkar.quran.ui.QuranCenter.WIRD
}
