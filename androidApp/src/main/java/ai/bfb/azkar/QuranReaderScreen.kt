package ai.bfb.azkar

// [verify] Exact-main quality gate after final Daily Plan effect scope correction and Mushaf viewport documentation; no runtime behavior change.

import ai.bfb.azkar.data.quran.QuranOfflinePackageRepository
import ai.bfb.azkar.domain.settings.IconStyleOption
import ai.bfb.azkar.icons.AzkarIconTokens
import ai.bfb.azkar.icons.AzkarSemanticIcon
import ai.bfb.azkar.icons.resolveAzkarIconDrawable
import ai.bfb.azkar.data.quran.QuranRecitationLibraryStore
import ai.bfb.azkar.data.quran.TafsirOfflinePackageStore
import ai.bfb.azkar.data.quranws.QuranWsPageStore
import ai.bfb.azkar.data.quranws.QuranWsOrnamentsRepository
import ai.bfb.azkar.data.quranws.QuranWsTajweedSchemeStore
import ai.bfb.azkar.quranws.QuranWsPageSurface
import ai.bfb.azkar.data.quran.QuranReaderLibraryStore
import ai.bfb.azkar.data.quran.SharedPreferencesQuranAyahReflectionRepository
import ai.bfb.azkar.domain.quran.QuranAyahDisplay
import ai.bfb.azkar.domain.quran.QuranAyahGestureResolver
import ai.bfb.azkar.domain.quran.QuranAyahLongPressTarget
import ai.bfb.azkar.domain.quran.QuranAyahSharePayload
import ai.bfb.azkar.domain.quran.QuranAyahReflection
import ai.bfb.azkar.domain.quran.QuranAyahShareTemplate
import ai.bfb.azkar.domain.quran.QuranTafsirAttribution
import ai.bfb.azkar.domain.quran.TafsirPackageManifest
import ai.bfb.azkar.domain.quran.QuranAyahWordMeanings
import ai.bfb.azkar.domain.quran.QuranWordMeaning
import ai.bfb.azkar.domain.quran.TajweedRule
import ai.bfb.azkar.domain.quran.QuranBookmark
import ai.bfb.azkar.domain.quran.QuranSearchEngine
import ai.bfb.azkar.domain.quran.QuranSearchHit
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import android.widget.Toast
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import android.graphics.BitmapFactory
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale

private fun Modifier.quran3dLayer(depth: Float, enabled: Boolean = true): Modifier =
    if (!enabled) this else graphicsLayer {
        val strength = depth.coerceIn(0.5f, 1.8f)
        cameraDistance = 28f * density
        rotationX = 0.75f * strength
        rotationY = -0.35f * strength
        translationY = (-1.1f * strength).dp.toPx()
    }

private fun Color.luminanceForStudyCard(): Float =
    (0.2126f * red + 0.7152f * green + 0.0722f * blue)

private fun tajweedRuleColor(rule: TajweedRule): Color = when (rule) {
    TajweedRule.GHUNNAH -> Color(0xFF218A63)
    TajweedRule.IDGHAM -> Color(0xFF2876B8)
    TajweedRule.IQLAB -> Color(0xFF9A5AB5)
    TajweedRule.IKHFA -> Color(0xFFB87926)
    TajweedRule.QALQALAH -> Color(0xFFC34F55)
    TajweedRule.MADD -> Color(0xFF267F9B)
    TajweedRule.LAFZ_JALALAH -> Color(0xFF9A6A21)
    TajweedRule.OTHER -> Color(0xFF526D87)
}


internal val madinahSurahNames = listOf("", "الفاتحة", "البقرة", "آل عمران", "النساء", "المائدة", "الأنعام", "الأعراف", "الأنفال", "التوبة", "يونس", "هود", "يوسف", "الرعد", "إبراهيم", "الحجر", "النحل", "الإسراء", "الكهف", "مريم", "طه", "الأنبياء", "الحج", "المؤمنون", "النور", "الفرقان", "الشعراء", "النمل", "القصص", "العنكبوت", "الروم", "لقمان", "السجدة", "الأحزاب", "سبأ", "فاطر", "يس", "الصافات", "ص", "الزمر", "غافر", "فصلت", "الشورى", "الزخرف", "الدخان", "الجاثية", "الأحقاف", "محمد", "الفتح", "الحجرات", "ق", "الذاريات", "الطور", "النجم", "القمر", "الرحمن", "الواقعة", "الحديد", "المجادلة", "الحشر", "الممتحنة", "الصف", "الجمعة", "المنافقون", "التغابن", "الطلاق", "التحريم", "الملك", "القلم", "الحاقة", "المعارج", "نوح", "الجن", "المزمل", "المدثر", "القيامة", "الإنسان", "المرسلات", "النبأ", "النازعات", "عبس", "التكوير", "الانفطار", "المطففين", "الانشقاق", "البروج", "الطارق", "الأعلى", "الغاشية", "الفجر", "البلد", "الشمس", "الليل", "الضحى", "الشرح", "التين", "العلق", "القدر", "البينة", "الزلزلة", "العاديات", "القارعة", "التكاثر", "العصر", "الهمزة", "الفيل", "قريش", "الماعون", "الكوثر", "الكافرون", "النصر", "المسد", "الإخلاص", "الفلق", "الناس")
private val madinahSurahStartPages = intArrayOf(1, 2, 50, 77, 106, 128, 151, 177, 187, 208, 221, 235, 249, 255, 262, 267, 282, 293, 305, 312, 322, 332, 342, 350, 359, 367, 377, 385, 396, 404, 411, 415, 418, 428, 434, 440, 446, 453, 458, 467, 477, 483, 489, 496, 499, 502, 507, 511, 515, 518, 520, 523, 526, 528, 531, 534, 537, 542, 545, 549, 551, 553, 554, 556, 558, 560, 562, 564, 566, 568, 570, 572, 574, 575, 577, 578, 580, 582, 583, 585, 586, 587, 587, 589, 590, 591, 591, 592, 593, 594, 595, 595, 596, 596, 597, 597, 598, 598, 599, 599, 600, 600, 601, 601, 601, 602, 602, 602, 603, 603, 603, 604, 604, 604)
private val madinahJuzStartPages = intArrayOf(1, 22, 42, 62, 82, 102, 121, 142, 162, 182, 201, 222, 242, 262, 282, 302, 322, 342, 362, 382, 402, 422, 442, 462, 482, 502, 522, 542, 562, 582)

private fun madinahSurahNumberForPage(pageNumber: Int): Int =
    madinahSurahStartPages.indexOfLast { it <= pageNumber.coerceIn(1, 604) }.plus(1).coerceIn(1, 114)

private fun madinahJuzNumberForPage(pageNumber: Int): Int =
    madinahJuzStartPages.indexOfLast { it <= pageNumber.coerceIn(1, 604) }.plus(1).coerceIn(1, 30)

private data class DifficultWordColor(val label: String, val value: Color)
private data class AyahMarkerColor(val label: String, val value: Color)
private data class AyahSelectionColor(val label: String, val value: Color)
private val ayahSelectionColors = listOf(
    AyahSelectionColor("أخضر", Color(0xFF1B6B4B)),
    AyahSelectionColor("أزرق", Color(0xFF1565C0)),
    AyahSelectionColor("فيروزي", Color(0xFF008577)),
    AyahSelectionColor("ذهبي", Color(0xFFB7791F)),
    AyahSelectionColor("بنفسجي", Color(0xFF6A1B9A)),
    AyahSelectionColor("أحمر", Color(0xFFC62828))
)
private val ayahMarkerColors = listOf(
    AyahMarkerColor("أزرق واضح", Color(0xFF1565C0)),
    AyahMarkerColor("برتقالي", Color(0xFFD84315)),
    AyahMarkerColor("بنفسجي", Color(0xFF6A1B9A)),
    AyahMarkerColor("فيروزي داكن", Color(0xFF00796B)),
    AyahMarkerColor("قرمزي", Color(0xFFC62828)),
    AyahMarkerColor("وردي داكن", Color(0xFFAD1457))
)
private val difficultWordColors = listOf(
    DifficultWordColor("ذهبي", Color(0xFF8A5A00)),
    DifficultWordColor("فيروزي", Color(0xFF00695C)),
    DifficultWordColor("وردي هادئ", Color(0xFFB4234A)),
    DifficultWordColor("بنفسجي", Color(0xFF6B3FA0)),
    DifficultWordColor("أزرق", Color(0xFF1D4ED8)),
    DifficultWordColor("أخضر", Color(0xFF2E7D32))
)

private fun tafsirBookId(selectedTafsirId: String): Int = when (selectedTafsirId) {
    "ar.ibn-kathir" -> 331
    "ar.tabari" -> 4
    "ar.saddi" -> 3
    "ar.baghawi" -> 2
    else -> 2012
}

private fun tafsirPackageId(selectedTafsirId: String): String = when (selectedTafsirId) {
    "ar.ibn-kathir" -> TafsirOfflinePackageStore.QURANPEDIA_IBN_KATHIR_PACKAGE_ID
    "ar.tabari" -> TafsirOfflinePackageStore.QURANPEDIA_TABARI_PACKAGE_ID
    "ar.saddi" -> TafsirOfflinePackageStore.QURANPEDIA_SAADI_PACKAGE_ID
    "ar.baghawi" -> TafsirOfflinePackageStore.QURANPEDIA_BAGHAWI_PACKAGE_ID
    else -> TafsirOfflinePackageStore.AL_MUYASSAR_PACKAGE_ID
}

private fun tafsirDisplayName(tafsirId: String): String = when (tafsirId) {
    "ar.ibn-kathir" -> "ابن كثير — دار الكتب العلمية"
    "ar.tabari" -> "تفسير الطبري"
    "ar.saddi" -> "تفسير السعدي"
    "ar.baghawi" -> "تفسير البغوي"
    else -> "التفسير الميسر"
}

@Composable
private fun TafsirEditionSelector(
    selectedId: String,
    onSelect: (String) -> Unit,
    accent: Color,
    text: Color
) {
    val editions = listOf(
        "ar.muyassar" to "الميسر",
        "ar.ibn-kathir" to "ابن كثير",
        "ar.tabari" to "الطبري",
        "ar.saddi" to "السعدي",
        "ar.baghawi" to "البغوي"
    )
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        editions.forEach { (id, label) ->
            FilterChip(
                selected = selectedId == id,
                onClick = { onSelect(id) },
                label = { Text(label, fontSize = 10.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent.copy(alpha = .16f),
                    selectedLabelColor = text
                )
            )
        }
    }
}

private fun shareTafsirAttribution(
    commentary: String,
    manifest: TafsirPackageManifest,
    surahNumber: Int,
    ayahNumber: Int
): QuranTafsirAttribution =
    QuranTafsirAttribution.fromVerifiedManifest(commentary, manifest, surahNumber, ayahNumber)


@Composable
private fun rememberOfflineTafsirCommentary(
    store: TafsirOfflinePackageStore,
    packageId: String,
    surahNumber: Int,
    ayahNumber: Int
): String? {
    var commentary by remember(store, packageId, surahNumber, ayahNumber) { mutableStateOf<String?>(null) }
    LaunchedEffect(store, packageId, surahNumber, ayahNumber) {
        commentary = withContext(Dispatchers.IO) {
            store.commentaryFor(packageId, surahNumber, ayahNumber)
        }
    }
    return commentary
}

@Composable
private fun rememberTafsirCoverage(
    store: TafsirOfflinePackageStore,
    packageId: String,
    refreshKey: Boolean
): Int {
    var coverage by remember(store, packageId) { mutableIntStateOf(0) }
    LaunchedEffect(store, packageId, refreshKey) {
        coverage = withContext(Dispatchers.IO) { store.coverageCount(packageId) }
    }
    return coverage
}

/**
 * Reader shell and interaction renderer. Actual ayah content is supplied only by a
 * verified offline Quran package; the screen never invents sample Quran text.
 */
@Composable
internal fun QuranReaderScreen(
    background: Color,
    surface: Color,
    accent: Color,
    text: Color,
    muted: Color,
    iconStyle: IconStyleOption,
    onBack: () -> Unit,
    onImmersiveModeChange: (Boolean) -> Unit = {},
    cardCornerRadius: Float,
    lineSpacing: Float,
    quranFontScale: Float = 1.0f,
    tajweedEnabled: Boolean = true,
    highlightDifficultWords: Boolean = true,
    difficultWordColorIndex: Int = 0,
    onDifficultWordColorIndexChange: (Int) -> Unit = {},
    selectedTafsirId: String = "ar.muyassar",
    initialPage: Int? = null,
    activeQuranTaskId: String? = null,
    onQuranPageViewed: (Int) -> Unit = {},
    glassOpacity: Float = 0.76f,
    glassGlow: Float = 0.24f,
    isDarkAppearance: Boolean = false,
    paperColorArgb: Int = android.graphics.Color.WHITE,
    page: List<QuranAyahDisplay> = emptyList(),
    wordMeanings: Map<Pair<Int, Int>, QuranAyahWordMeanings> = emptyMap(),
    sharePayloads: Map<Pair<Int, Int>, QuranAyahSharePayload> = emptyMap(),
    onExportSelectedAyahs: (List<Pair<Int, Int>>) -> Unit = {}
) {
    val context = LocalContext.current
    val packageIoScope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current

    val prefs = remember(context) { context.getSharedPreferences("azkar_quran_reader", android.content.Context.MODE_PRIVATE) }
    val packageRepository = remember(context) { QuranOfflinePackageRepository(context.applicationContext) }
    val madinahPageDirectory = remember(context) { File(context.filesDir, "quran-ws/madinah-pages-data-v0.7.0") }
    val qvpOrnamentsRepository = remember(context) {
        QuranWsOrnamentsRepository(File(context.filesDir, "quran-ws"))
    }
    val tajweedSchemeStore = remember(context) { QuranWsTajweedSchemeStore(context.applicationContext) }
    var madinahPagesInstalled by remember(madinahPageDirectory) { mutableStateOf(false) }
    var madinahPageBytes by remember { mutableStateOf<ByteArray?>(null) }
    var madinahLetterLayerBytes by remember { mutableStateOf<ByteArray?>(null) }
    // Keep the last complete native page visible until the next page and its letter layer are ready.
    var madinahRenderedPageNumber by remember { mutableStateOf<Int?>(null) }
    var qvpOrnamentsBytes by remember { mutableStateOf<ByteArray?>(null) }
    var qvpOrnamentsLoadError by remember { mutableStateOf<String?>(null) }
    var tajweedSchemeBytes by remember { mutableStateOf<ByteArray?>(null) }
    var madinahPageError by remember { mutableStateOf<String?>(null) }
    var pageLoadAttempt by remember { mutableIntStateOf(0) }
    // The selected page is probed directly below. Do not gate the whole Mushaf on
    // pages 1 and 604 both being present; a valid current page must remain readable.
    val libraryStore = remember(context) { QuranReaderLibraryStore(context.applicationContext) }
    var libraryBookmarks by remember(libraryStore) { mutableStateOf(libraryStore.bookmarks()) }
    var isFocusMode by remember { mutableStateOf(false) }
    var readerChromeVisible by remember { mutableStateOf(true) }
    // Three temporary page-presentation stages; stage 0 is the unchanged Hafs default.
    var pagePresentationStage by remember { mutableIntStateOf(0) }
    // Pages and text are separate, persistent reader choices; never fall back between them during page loading.
    var quranContentMode by remember { mutableStateOf(prefs.getString("quran_reader_content_mode", "pages")?.takeIf { it == "pages" || it == "text" } ?: "pages") }
    var pagePresentationChromeBefore by remember { mutableStateOf(true) }
    var pagePresentationPlayerBefore by remember { mutableStateOf(false) }
    var showReaderToolsMenu by remember { mutableStateOf(false) }
    var showReaderAppearance by remember { mutableStateOf(false) }
    var readerFontScale by remember { mutableFloatStateOf(prefs.getFloat("reader_font_scale", quranFontScale).coerceIn(0.8f, 2f)) }
    var quranWordZoomStep by remember { mutableIntStateOf(prefs.getInt("quran_word_zoom_step", 0).coerceIn(0, 8)) }
    var readerLineSpacing by remember { mutableFloatStateOf(prefs.getFloat("reader_line_spacing", lineSpacing).coerceIn(0.85f, 1.6f)) }
    var draftReaderFontScale by remember { mutableFloatStateOf(readerFontScale) }
    var draftReaderLineSpacing by remember { mutableFloatStateOf(readerLineSpacing) }
    var showDownloadCenter by remember { mutableStateOf(false) }
    var downloadCenterInitialCategory by remember { mutableStateOf("all") }
    val tafsirOfflineStore = remember(context) { TafsirOfflinePackageStore(context.applicationContext) }
    var activeTafsirId by remember(selectedTafsirId) { mutableStateOf(selectedTafsirId) }
    val selectedTafsirPackageId = remember(selectedTafsirId) { tafsirPackageId(selectedTafsirId) }
    val activeTafsirPackageId = remember(activeTafsirId) { tafsirPackageId(activeTafsirId) }
    val offlineTafsirCoverage = rememberTafsirCoverage(
        store = tafsirOfflineStore,
        packageId = activeTafsirPackageId,
        refreshKey = showDownloadCenter
    )
    var studyTarget by remember { mutableStateOf<QuranAyahSharePayload?>(null) }
    var studyPaneAvailable by remember { mutableStateOf(false) }
    var studyAyahText by remember { mutableStateOf("") }
    var studyPageNumber by remember { mutableIntStateOf(1) }
    var studyWordMeanings by remember { mutableStateOf<List<QuranWordMeaning>>(emptyList()) }
    var studyContentSection by remember { mutableStateOf("meanings") }
    val reflectionRepository = remember(context) { SharedPreferencesQuranAyahReflectionRepository(context.applicationContext) }
    var showReflectionEditor by remember { mutableStateOf(false) }
    var reflectionTarget by remember { mutableStateOf<QuranAyahSharePayload?>(null) }
    var reflectionText by remember { mutableStateOf("") }
    var reflectionEditing by remember { mutableStateOf<QuranAyahReflection?>(null) }
    var reflectionError by remember { mutableStateOf<String?>(null) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var showBookmarksDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf(emptyList<QuranSearchHit>()) }
    var searchSurahFilter by remember { mutableStateOf("") }
    var searchPageFilter by remember { mutableStateOf("") }
    var searchJuzFilter by remember { mutableStateOf("") }
    var searchFilterError by remember { mutableStateOf<String?>(null) }
    var showPageJumpDialog by remember { mutableStateOf(false) }
    var pageJumpText by remember { mutableStateOf("") }
    var pageJumpError by remember { mutableStateOf<String?>(null) }
    var installedPackage by remember(packageRepository) { mutableStateOf<ai.bfb.azkar.domain.quran.QuranOfflinePackage?>(null) }
    var packageLoading by remember(packageRepository) { mutableStateOf(true) }
    var isPackageBusy by remember { mutableStateOf(false) }
    // A Daily Plan session must mount directly on its resolved target page.
    // Loading the previously read page first can mount an unrelated page before the target is ready.
    var selectedPage by remember(activeQuranTaskId, initialPage) {
        mutableIntStateOf((initialPage ?: prefs.getInt("last_read_page", 1)).coerceIn(1, 604))
    }
    fun refreshInstalledPackage(refreshPageInventory: Boolean = false) {
        packageIoScope.launch {
            packageLoading = true
            val refreshed = withContext(Dispatchers.IO) {
                runCatching { packageRepository.load() }.getOrNull() to
                    runCatching {
                        val pageStore = QuranWsPageStore(madinahPageDirectory)
                        pageStore.readPageBytes(selectedPage).isNotEmpty()
                    }.getOrDefault(false)
            }
            installedPackage = refreshed.first
            if (refreshPageInventory) madinahPagesInstalled = refreshed.second
            packageLoading = false
        }
    }
    LaunchedEffect(packageRepository) { refreshInstalledPackage() }
    var recitationOptions by remember { mutableStateOf<List<QuranRecitationOption>>(emptyList()) }
    var recitationLoadError by remember { mutableStateOf<String?>(null) }
    var recitationLoading by remember { mutableStateOf(true) }
    var showReciterPicker by remember { mutableStateOf(false) }
    var reciterSearchQuery by remember { mutableStateOf("") }
    var showRecitationLibrary by remember { mutableStateOf(false) }
    val recitationLibraryStore = remember(context) { QuranRecitationLibraryStore(context.applicationContext) }
    var selectedRecitationCode by remember { mutableStateOf(prefs.getString("quran_recitation_code", "").orEmpty()) }
    var selectedRecitationAyah by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var showQuranMediaPlayer by remember { mutableStateOf(false) }
    var isRecitationPlaying by remember { mutableStateOf(false) }
    var isRecitationStarting by remember { mutableStateOf(false) }
    var recitationError by remember { mutableStateOf<String?>(null) }
    var recitationPositionMs by remember { mutableIntStateOf(0) }
    var recitationDurationMs by remember { mutableIntStateOf(0) }
    var recitationVolume by remember { mutableFloatStateOf(0.8f) }
    val recitationScope = rememberCoroutineScope()
    val recitationPlayer = remember(context) { QuranAyahAudioPlayer(context.applicationContext) }
    DisposableEffect(recitationPlayer) { onDispose { recitationPlayer.release() } }
    LaunchedEffect(isRecitationPlaying) {
        while (isRecitationPlaying) {
            recitationPositionMs = recitationPlayer.currentPositionMs()
            recitationDurationMs = recitationPlayer.durationMs()
            delay(400)
        }
    }
    LaunchedEffect(Unit) {
        recitationLoading = true
        runCatching { withContext(Dispatchers.IO) { QuranRecitationCatalog.load(context) } }
            .onSuccess { options ->
                recitationOptions = options
                recitationLoadError = if (options.isEmpty()) "لم تُرجع مكتبة التلاوات تسجيلات متاحة." else null
                if (options.none { it.code == selectedRecitationCode }) {
                    selectedRecitationCode = options.firstOrNull()?.code.orEmpty()
                    if (selectedRecitationCode.isNotBlank()) prefs.edit().putString("quran_recitation_code", selectedRecitationCode).apply()
                }
            }
            .onFailure { recitationLoadError = it.message ?: "تعذر تحميل قائمة القراء." }
        recitationLoading = false
    }

    LaunchedEffect(selectedPage, madinahPagesInstalled, pageLoadAttempt) {
        val requestedPage = selectedPage
        // Do not clear the currently rendered page here: clearing it makes the UI fall back to
        // Text Reader for a frame (or for the whole disk read). Replace the page atomically below.
        madinahPageError = null
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val store = QuranWsPageStore(madinahPageDirectory)
                val pageBytes = store.readPageBytes(requestedPage)
                require(pageBytes.isNotEmpty()) { "ملف صفحة المصحف الحالية غير موجود أو فارغ." }
                val letterLayerBytes = runCatching { store.readLetterLayerBytes(requestedPage) }.getOrNull()
                pageBytes to letterLayerBytes
            }
        }
        result.onSuccess {
            // A slow read from an older request must never replace a newer selected page.
            if (selectedPage == requestedPage) {
                // Publish bytes, sidecar and page identity together in one Compose state turn.
                madinahPageBytes = it.first
                madinahLetterLayerBytes = it.second
                madinahRenderedPageNumber = requestedPage
                madinahPagesInstalled = true
                madinahPageError = null
            }
        }.onFailure {
            // Keep the last readable page; ignore failures belonging to a superseded request.
            if (selectedPage == requestedPage) madinahPageError = it.message ?: "تعذر تحميل صفحة المصحف."
        }
    }
    LaunchedEffect(showDownloadCenter) {
        if (!showDownloadCenter) {
            tajweedSchemeBytes = withContext(Dispatchers.IO) {
                runCatching { tajweedSchemeStore.readSchemeBytes() }.getOrNull()
            }
        }
    }
    var taskInitialPageReady by remember(activeQuranTaskId, initialPage) { mutableStateOf(activeQuranTaskId == null) }
    var packageError by remember { mutableStateOf<String?>(null) }
    val packagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            packageIoScope.launch {
                isPackageBusy = true
                packageError = null
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val input = context.contentResolver.openInputStream(uri)
                            ?: error("تعذر فتح ملف المصحف")
                        packageRepository.install(input)
                    }
                }
                result.onSuccess { pkg ->
                    installedPackage = pkg
                    selectedPage = 1
                    prefs.edit().putInt("last_read_page", 1).apply()
                    Toast.makeText(context, "تم تثبيت حزمة المصحف وحفظها للعمل دون إنترنت.", Toast.LENGTH_LONG).show()
                }.onFailure { failure ->
                    packageError = failure.message ?: "تعذر تثبيت حزمة المصحف"
                }
                isPackageBusy = false
                packageLoading = false
            }
        }
    }
    val activePackage = installedPackage
    LaunchedEffect(initialPage, activePackage, activeQuranTaskId, madinahPagesInstalled) {
        val requestedPage = initialPage
        if (requestedPage != null && (activePackage != null || madinahPagesInstalled) && requestedPage in 1..604) {
            selectedPage = requestedPage
            prefs.edit().putInt("last_read_page", requestedPage).apply()
            taskInitialPageReady = true
            if (activeQuranTaskId != null) onQuranPageViewed(requestedPage)
        }
    }
    LaunchedEffect(selectedPage, activeQuranTaskId, initialPage, madinahPagesInstalled) {
        if (taskInitialPageReady && activeQuranTaskId != null && (activePackage != null || madinahPagesInstalled) && initialPage != null && selectedPage != initialPage) onQuranPageViewed(selectedPage)
    }
    fun performQuranSearch(query: String = searchQuery) {
        val surah = searchSurahFilter.toIntOrNull()
        val pageNumber = searchPageFilter.toIntOrNull()
        val juz = searchJuzFilter.toIntOrNull()
        val invalid = (searchSurahFilter.isNotBlank() && (surah == null || surah !in 1..114)) ||
            (searchPageFilter.isNotBlank() && (pageNumber == null || pageNumber !in 1..604)) ||
            (searchJuzFilter.isNotBlank() && (juz == null || juz !in 1..30))
        if (invalid) {
            searchFilterError = "رقم السورة من 1 إلى 114، والصفحة من 1 إلى 604، والجزء من 1 إلى 30."
            searchResults = emptyList()
            return
        }
        searchFilterError = null
        searchResults = activePackage?.let {
            QuranSearchEngine.search(
                it.ayahs,
                query,
                ai.bfb.azkar.domain.quran.QuranSearchFilter(surah, pageNumber, juz)
            )
        }.orEmpty()
    }
    val activeWordMeanings = if (wordMeanings.isNotEmpty()) wordMeanings else activePackage?.wordMeanings.orEmpty()
    val displayedPage = page.ifEmpty { activePackage?.page(selectedPage).orEmpty() }
    val displayedSharePayloads = if (sharePayloads.isNotEmpty()) sharePayloads else {
        activePackage?.let { pkg ->
            pkg.page(selectedPage).associate { display ->
                (display.ayah.surahNumber to display.ayah.ayahNumber) to pkg.sharePayload(display.ayah)
            }
        }.orEmpty()
    }
    val selectedRecitation = recitationOptions.firstOrNull { it.code == selectedRecitationCode }
    val filteredRecitationOptions = remember(recitationOptions, reciterSearchQuery) {
        val query = reciterSearchQuery.trim()
        if (query.isBlank()) recitationOptions else recitationOptions.filter { option ->
            option.reciterName.contains(query, ignoreCase = true) ||
                option.recitationName.contains(query, ignoreCase = true) || option.code.contains(query, ignoreCase = true)
        }
    }
    val currentRecitationAyah = selectedRecitationAyah ?: displayedPage.firstOrNull()?.ayah?.let { it.surahNumber to it.ayahNumber }
    fun playCurrentRecitationAyah(targetOverride: Pair<Int, Int>? = null) {
        val recitation = selectedRecitation
        val target = targetOverride ?: currentRecitationAyah
        if (recitation == null || target == null) { recitationError = "اختر آية من المصحف أولًا."; return }
        recitationScope.launch {
            isRecitationStarting = true
            recitationError = null
            runCatching {
                val playback = withContext(Dispatchers.IO) {
                    val localClip = recitationLibraryStore.clipFileFor(recitation.code, target.first, target.second)
                    if (recitationLibraryStore.hasClip(recitation.code, target.first, target.second)) {
                        localClip.toURI().toString() to 0
                    } else {
                    val localAudio = recitationLibraryStore.fileFor(recitation.code, target.first)
                    if (recitationLibraryStore.isDownloaded(recitation.code, target.first)) {
                        val startMs = recitationLibraryStore.ayahStartMillis(recitation.code, target.first, target.second)
                            ?: error("لا يتوفر توقيت محلي موثّق لهذه الآية.")
                        localAudio.toURI().toString() to startMs
                    } else {
                        val startMs = QuranRecitationCatalog.ayahStartMillis(target.first, recitation.code, target.second)
                        QuranRecitationCatalog.surahAudioUrl(recitation.code, target.first) to startMs
                    }
                    }
                }
                recitationPlayer.play(playback.first, playback.second,
                    onPlaying = { playing ->
                        isRecitationPlaying = playing
                        isRecitationStarting = false
                        if (playing) recitationDurationMs = recitationPlayer.durationMs()
                        else if (recitationPlayer.durationMs() == 0) recitationPositionMs = 0
                        recitationPlayer.setVolume(recitationVolume)
                    },
                    onError = { message -> recitationError = message; isRecitationPlaying = false; isRecitationStarting = false })
            }.onFailure { isRecitationStarting = false; recitationError = it.message ?: "تعذر تشغيل الآية." }
        }
    }
    var selectedMeaning by remember { mutableStateOf<QuranWordMeaning?>(null) }
    val difficultWordTextByKeyForPage = remember(selectedPage, displayedPage, activeWordMeanings, highlightDifficultWords, selectedMeaning) {
        val difficultWords = if (!highlightDifficultWords) emptyMap() else displayedPage.flatMap { display ->
            activeWordMeanings[display.ayah.surahNumber to display.ayah.ayahNumber]
                ?.words?.filter { it.isDifficultWord }?.map { it.qvpWordKey to it.exactWord }.orEmpty()
        }.toMap()
        val selectedWord = selectedMeaning?.let { meaning ->
            meaning.qvpWordKey to meaning.exactWord
        }?.let { mapOf(it) }.orEmpty()
        difficultWords + selectedWord
    }
    val difficultWordKeysForPage = remember(difficultWordTextByKeyForPage) { difficultWordTextByKeyForPage.keys }
    var highlightColorIndex by remember(difficultWordColorIndex) {
        mutableIntStateOf(prefs.getInt("difficult_word_color", difficultWordColorIndex).coerceIn(difficultWordColors.indices))
    }
    var ayahMarkerColorIndex by remember { mutableIntStateOf(prefs.getInt("ayah_marker_color", 1).coerceIn(ayahMarkerColors.indices)) }
    // Selection highlight is independent from ayah-number/medallion colors.
    var ayahSelectionColorIndex by remember { mutableIntStateOf(prefs.getInt("ayah_selection_color", 0).coerceIn(ayahSelectionColors.indices)) }
    var showColorOptions by remember { mutableStateOf(false) }
    var showOrnamentalFrameSettings by remember { mutableStateOf(false) }
    var ornamentalFrameEnabled by remember { mutableStateOf(prefs.getBoolean("ornamental_frame_enabled", false)) }
    // Keep the new native ornament layer opt-in until it has passed device-level crash validation.
    var qvpOrnamentsEnabled by remember { mutableStateOf(prefs.getBoolean("qvp_ornaments_enabled", false)) }
    var qvpOrnamentStyle by remember { mutableStateOf(prefs.getString("qvp_ornament_style", "mushaf-hafs-madinah-kabir").orEmpty()) }
    var qvpAyahMarksEnabled by remember { mutableStateOf(prefs.getBoolean("qvp_ayah_marks_enabled", true)) }
    var qvpSurahHeaderEnabled by remember { mutableStateOf(prefs.getBoolean("qvp_surah_header_enabled", false)) }
    var qvpPageFrameEnabled by remember { mutableStateOf(prefs.getBoolean("qvp_page_frame_enabled", true)) }
    var quran3dCardsEnabled by remember { mutableStateOf(prefs.getBoolean("quran_3d_cards_enabled", true)) }
    var quran3dDepth by remember { mutableFloatStateOf(prefs.getFloat("quran_3d_depth", 1.0f).coerceIn(0.5f, 1.8f)) }
    var quranPageCard3dEnabled by remember { mutableStateOf(prefs.getBoolean("quran_page_card_3d_enabled", true)) }
    var quranTextCard3dEnabled by remember { mutableStateOf(prefs.getBoolean("quran_text_card_3d_enabled", true)) }
    var quranSurahCard3dEnabled by remember { mutableStateOf(prefs.getBoolean("quran_surah_card_3d_enabled", true)) }
    var surahHeaderFrameEnabled by remember { mutableStateOf(prefs.getBoolean("quran_surah_header_frame_enabled", true)) }
    var quranMediaPlayerEnabled by remember { mutableStateOf(prefs.getBoolean("quran_media_player_enabled", true)) }
    var ornamentalFrameStyle by remember { mutableIntStateOf(prefs.getInt("ornamental_frame_style", 0).coerceIn(0, 3)) }
    var ornamentalFrameColor by remember { mutableIntStateOf(prefs.getInt("ornamental_frame_color", 0).coerceIn(0, 4)) }
    var ornamentalFrameThickness by remember { mutableFloatStateOf(prefs.getFloat("ornamental_frame_thickness", 0.85f).coerceIn(0.65f, 1.8f)) }
    var ornamentalFrameDensity by remember { mutableFloatStateOf(prefs.getFloat("ornamental_frame_density", 0.85f).coerceIn(0.65f, 1.6f)) }
    var ornamentalFrameOpacity by remember { mutableFloatStateOf(prefs.getFloat("ornamental_frame_opacity", 0.68f).coerceIn(0.2f, 1f)) }
    var frameDraftEnabled by remember { mutableStateOf(ornamentalFrameEnabled) }
    var frameDraftQvpOrnamentsEnabled by remember { mutableStateOf(qvpOrnamentsEnabled) }
    var frameDraftQvpOrnamentStyle by remember { mutableStateOf(qvpOrnamentStyle) }
    var frameDraftQvpAyahMarksEnabled by remember { mutableStateOf(qvpAyahMarksEnabled) }
    var frameDraftQvpSurahHeaderEnabled by remember { mutableStateOf(qvpSurahHeaderEnabled) }
    var frameDraftQvpPageFrameEnabled by remember { mutableStateOf(qvpPageFrameEnabled) }
    var frameDraft3dCardsEnabled by remember { mutableStateOf(quran3dCardsEnabled) }
    var frameDraft3dDepth by remember { mutableFloatStateOf(quran3dDepth) }
    var frameDraftPageCard3dEnabled by remember { mutableStateOf(quranPageCard3dEnabled) }
    var frameDraftTextCard3dEnabled by remember { mutableStateOf(quranTextCard3dEnabled) }
    var frameDraftSurahCard3dEnabled by remember { mutableStateOf(quranSurahCard3dEnabled) }
    var frameDraftSurahHeaderFrameEnabled by remember { mutableStateOf(surahHeaderFrameEnabled) }
    var frameDraftMediaPlayerEnabled by remember { mutableStateOf(quranMediaPlayerEnabled) }
    var frameDraftStyle by remember { mutableIntStateOf(ornamentalFrameStyle) }
    var frameDraftColor by remember { mutableIntStateOf(ornamentalFrameColor) }
    var frameDraftThickness by remember { mutableFloatStateOf(ornamentalFrameThickness) }
    var frameDraftDensity by remember { mutableFloatStateOf(ornamentalFrameDensity) }
    var frameDraftOpacity by remember { mutableFloatStateOf(ornamentalFrameOpacity) }
    // Keep every dialog draft synchronized with the last committed preference values.
    val syncFrameDraftsFromSaved = {
        frameDraftEnabled = ornamentalFrameEnabled
        frameDraftQvpOrnamentsEnabled = qvpOrnamentsEnabled
        frameDraftQvpOrnamentStyle = qvpOrnamentStyle
        frameDraftQvpAyahMarksEnabled = qvpAyahMarksEnabled
        frameDraftQvpSurahHeaderEnabled = qvpSurahHeaderEnabled
        frameDraftQvpPageFrameEnabled = qvpPageFrameEnabled
        frameDraft3dCardsEnabled = quran3dCardsEnabled
        frameDraft3dDepth = quran3dDepth
        frameDraftPageCard3dEnabled = quranPageCard3dEnabled
        frameDraftTextCard3dEnabled = quranTextCard3dEnabled
        frameDraftSurahCard3dEnabled = quranSurahCard3dEnabled
        frameDraftSurahHeaderFrameEnabled = surahHeaderFrameEnabled
        frameDraftMediaPlayerEnabled = quranMediaPlayerEnabled
        frameDraftStyle = ornamentalFrameStyle
        frameDraftColor = ornamentalFrameColor
        frameDraftThickness = ornamentalFrameThickness
        frameDraftDensity = ornamentalFrameDensity
        frameDraftOpacity = ornamentalFrameOpacity
    }
    val selectedWordHighlightColor = difficultWordColors[highlightColorIndex.coerceIn(difficultWordColors.indices)].value
    val nativeWordHighlightColorRgba =
        ((selectedWordHighlightColor.red * 255).toInt() shl 24) or
        ((selectedWordHighlightColor.green * 255).toInt() shl 16) or
        ((selectedWordHighlightColor.blue * 255).toInt() shl 8) or
        (selectedWordHighlightColor.alpha * 255).toInt()
    LaunchedEffect(qvpOrnamentsEnabled, madinahPagesInstalled, qvpOrnamentsRepository) {
        if (!qvpOrnamentsEnabled || !madinahPagesInstalled) {
            qvpOrnamentsBytes = null
            qvpOrnamentsLoadError = null
        } else {
            val loaded = withContext(Dispatchers.IO) {
                runCatching { qvpOrnamentsRepository.loadBytes() }
            }
            qvpOrnamentsBytes = loaded.getOrNull()
            qvpOrnamentsLoadError = loaded.exceptionOrNull()?.message
                ?: if (loaded.getOrNull() == null) "ملف الزخارف الأصلي غير متاح حاليًا." else null
        }
    }
    val effectiveFrameColorIndex = if (showOrnamentalFrameSettings) frameDraftColor else ornamentalFrameColor
    val effectiveFrameOpacity = if (showOrnamentalFrameSettings) frameDraftOpacity else ornamentalFrameOpacity
    val ornamentalAyahAccent = when (effectiveFrameColorIndex) {
        1 -> Color(0xFFE1C47F)
        2 -> Color(0xFFB7D8C9)
        3 -> Color(0xFFD6B779)
        4 -> Color(0xFFE0B9A0)
        else -> Color(0xFFD5B36A)
    }.copy(alpha = effectiveFrameOpacity.coerceIn(0.2f, 1f))
    val ayahMarkerAccent = ayahMarkerColors[ayahMarkerColorIndex.coerceIn(ayahMarkerColors.indices)].value
    val nativeAyahMarkColorRgba =
        ((ayahMarkerAccent.red * 255).toInt() shl 24) or
        ((ayahMarkerAccent.green * 255).toInt() shl 16) or
        ((ayahMarkerAccent.blue * 255).toInt() shl 8) or
        (ayahMarkerAccent.alpha * 255).toInt()
    val ayahSelectionAccent = ayahSelectionColors[ayahSelectionColorIndex.coerceIn(ayahSelectionColors.indices)].value
    val nativeAyahSelectionColorRgba =
        ((ayahSelectionAccent.red * 255).toInt() shl 24) or
        ((ayahSelectionAccent.green * 255).toInt() shl 16) or
        ((ayahSelectionAccent.blue * 255).toInt() shl 8) or
        (ayahSelectionAccent.alpha * 255).toInt()
    var showSurahPicker by remember { mutableStateOf(false) }
    var surahSearchQuery by remember { mutableStateOf("") }
    var showJuzPicker by remember { mutableStateOf(false) }
    var expandedJuzNumber by remember { mutableIntStateOf(0) }
    var isAyahSelectionMode by remember { mutableStateOf(false) }
    var selectedAyahKeys by remember { mutableStateOf<Set<Pair<Int, Int>>>(emptySet()) }
    val resolveNativeWordTap: (String) -> Boolean = { wordKey ->
        val parts = wordKey.split(':')
        val surahNumber = parts.getOrNull(0)?.toIntOrNull()
        val ayahNumber = parts.getOrNull(1)?.toIntOrNull()
        val ayahKey = if (surahNumber != null && ayahNumber != null) surahNumber to ayahNumber else null
        if (isAyahSelectionMode) {
            // Native QVP word taps must participate in verse selection too; keep the
            // reader controls visible and do not open the study sheet while selecting.
            if (ayahKey != null) {
                selectedAyahKeys = when {
                    ayahKey in selectedAyahKeys -> selectedAyahKeys - ayahKey
                    selectedAyahKeys.size < 30 -> selectedAyahKeys + ayahKey
                    else -> {
                        Toast.makeText(context, "الحد الأقصى 30 آية في عملية المشاركة الواحدة.", Toast.LENGTH_SHORT).show()
                        selectedAyahKeys
                    }
                }
            }
            false
        } else {
            readerChromeVisible = !readerChromeVisible
            if (ayahKey != null) selectedRecitationAyah = ayahKey
            val meaning = if (parts.size == 3) {
                val wordIndex = parts[2].toIntOrNull()
                if (ayahKey != null && wordIndex != null) {
                    activeWordMeanings[ayahKey]?.words?.firstOrNull { it.wordIndex == wordIndex }
                } else null
            } else null
            if (meaning != null) {
                selectedMeaning = meaning
                false
            } else {
                val ayahDisplay = ayahKey?.let { key ->
                    displayedPage.firstOrNull { it.ayah.surahNumber == key.first && it.ayah.ayahNumber == key.second }
                }
                val payload = ayahKey?.let(displayedSharePayloads::get)
                if (ayahDisplay != null && payload != null) {
                    studyTarget = payload
                    studyAyahText = ayahDisplay.ayah.text
                    studyPageNumber = ayahDisplay.ayah.pageNumber
                    studyWordMeanings = activeWordMeanings[ayahKey]?.words.orEmpty()
                    studyContentSection = "meanings"
                } else if (activeWordMeanings.isEmpty()) {
                    Toast.makeText(context, "معاني الآية تُفتح من Quranpedia عند توفر بيانات نص الآية المثبتة.", Toast.LENGTH_SHORT).show()
                }
                false
            }
        }
    }
    var selectedWordMenu by remember { mutableStateOf<QuranWordMeaning?>(null) }
    var showTafsirChoices by remember { mutableStateOf(false) }
    var tafsirTargetWord by remember { mutableStateOf<QuranWordMeaning?>(null) }
    var showReadAloudNotice by remember { mutableStateOf(false) }
    var readAloudTargetWord by remember { mutableStateOf<QuranWordMeaning?>(null) }
    var selectedAyahMenu by remember { mutableStateOf<QuranAyahSharePayload?>(null) }
    val resolveNativeWordLongPress: (String) -> Unit = { wordKey ->
        if (!isAyahSelectionMode) {
            val parts = wordKey.split(':')
            val surahNumber = parts.getOrNull(0)?.toIntOrNull()
            val ayahNumber = parts.getOrNull(1)?.toIntOrNull()
            val ayahKey = if (surahNumber != null && ayahNumber != null) surahNumber to ayahNumber else null
            val payload = ayahKey?.let(displayedSharePayloads::get)
            if (ayahKey != null && payload != null) {
                selectedRecitationAyah = ayahKey
                selectedAyahMenu = payload
            } else {
                Toast.makeText(context, "تعذر تحديد بيانات الآية من حزمة النص المعتمدة.", Toast.LENGTH_SHORT).show()
            }
        }
    }
    var showTemplates by remember { mutableStateOf(false) }
    var showTextShareOptions by remember { mutableStateOf(false) }
    var textShareTarget by remember { mutableStateOf<QuranAyahSharePayload?>(null) }
    var textShareTargets by remember { mutableStateOf<List<QuranAyahSharePayload>>(emptyList()) }
    var selectedPayload by remember { mutableStateOf<QuranAyahSharePayload?>(null) }
    var selectedPayloads by remember { mutableStateOf<List<QuranAyahSharePayload>>(emptyList()) }
    var selectedTemplate by remember(prefs) {
        mutableStateOf(runCatching {
            QuranAyahShareTemplate.valueOf(prefs.getString("share_template", QuranAyahShareTemplate.MADINAH_CLASSIC.name)!!)
        }.getOrDefault(QuranAyahShareTemplate.MADINAH_CLASSIC))
    }
    var shareAsImage by remember(prefs) { mutableStateOf(prefs.getBoolean("share_as_image", true)) }
    var includeShareQuranText by remember(prefs) { mutableStateOf(prefs.getBoolean("share_include_quran_text", true)) }
    var shareBackgroundIndex by remember(prefs) { mutableIntStateOf(prefs.getInt("share_background_index", 0).coerceIn(0, 3)) }
    var shareFontScale by remember(prefs) { mutableFloatStateOf(prefs.getFloat("share_font_scale", 1f).coerceIn(0.75f, 1.4f)) }
    var shareFrameThickness by remember(prefs) { mutableFloatStateOf(prefs.getFloat("share_frame_thickness", 1f).coerceIn(0.5f, 2f)) }
    var shareOrnamentEnabled by remember(prefs) { mutableStateOf(prefs.getBoolean("share_ornament_enabled", true)) }
    var shareCustomizationRevision by remember { mutableIntStateOf(0) }
    val shareCardCustomization = QuranAyahShareCardCustomization(shareBackgroundIndex, shareFontScale, shareFrameThickness, shareOrnamentEnabled)
    var includeShareTranslation by remember(prefs) { mutableStateOf(prefs.getBoolean("share_include_translation", true)) }
    var includeShareTafsir by remember(prefs) { mutableStateOf(prefs.getBoolean("share_include_tafsir", false)) }
    var includeShareMeanings by remember(prefs) { mutableStateOf(prefs.getBoolean("share_include_meanings", false)) }
    var includeShareSources by remember(prefs) { mutableStateOf(prefs.getBoolean("share_include_sources", false)) }
    var readySharePayloads by remember { mutableStateOf<List<QuranAyahSharePayload>>(emptyList()) }
    var renderMessage by remember { mutableStateOf<String?>(null) }
    var previewFile by remember { mutableStateOf<File?>(null) }
    var previewImage by remember { mutableStateOf<ImageBitmap?>(null) }
    var pendingSaveFile by remember { mutableStateOf<File?>(null) }
    val saveShareImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        val file = pendingSaveFile
        if (uri != null && file != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { output -> file.inputStream().use { input -> input.copyTo(output) } }
                    ?: error("تعذر فتح ملف الحفظ.")
            }.onSuccess {
                Toast.makeText(context, "تم حفظ صورة الآية.", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, it.message ?: "تعذر حفظ الصورة.", Toast.LENGTH_LONG).show()
            }
        }
        pendingSaveFile = null
    }
    val saveShareArchiveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        val file = pendingSaveFile
        if (uri != null && file != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { output -> file.inputStream().use { input -> input.copyTo(output) } }
                    ?: error("تعذر فتح ملف الحفظ.")
            }.onSuccess {
                Toast.makeText(context, "تم حفظ جميع بطاقات الآيات في ملف ZIP.", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, it.message ?: "تعذر حفظ بطاقات الآيات.", Toast.LENGTH_LONG).show()
            }
        }
        pendingSaveFile = null
    }
    LaunchedEffect(showTemplates, selectedPayload, selectedPayloads, selectedTemplate, shareAsImage, includeShareQuranText, includeShareTranslation, includeShareTafsir, includeShareMeanings, selectedTafsirPackageId, activeWordMeanings, shareBackgroundIndex, shareOrnamentEnabled, shareCustomizationRevision) {
        if (showTemplates && (selectedPayload != null || selectedPayloads.isNotEmpty())) {
            runCatching {
                withContext(Dispatchers.IO) {
                    val sourcePayloads = if (selectedPayloads.isNotEmpty()) selectedPayloads else listOfNotNull(selectedPayload)
                    val tafsirManifest = if (includeShareTafsir) {
                        tafsirOfflineStore.installedManifest(selectedTafsirPackageId)
                    } else null
                    val prepared = sourcePayloads.map { payload ->
                        val tafsirText = if (includeShareTafsir && tafsirManifest != null) {
                            tafsirOfflineStore.commentaryFor(selectedTafsirPackageId, payload.surahNumber, payload.ayahNumber)
                        } else null
                        val meanings = if (includeShareMeanings) activeWordMeanings[payload.surahNumber to payload.ayahNumber]?.words.orEmpty() else emptyList()
                        val meaningSources = meanings.map { meaning ->
                            "${meaning.sourceName} • ${meaning.edition} • ${meaning.sourceUrl} • ${meaning.licenseName} • ${meaning.licenseUrl}"
                        }.distinct()
                        payload.copy(
                            exactArabicText = if (includeShareQuranText) payload.exactArabicText else "",
                            translation = if (includeShareTranslation) payload.translation else null,
                            tafsir = tafsirText?.let { textValue ->
                                tafsirManifest?.let { manifest -> shareTafsirAttribution(textValue, manifest, payload.surahNumber, payload.ayahNumber) }
                            },
                            wordMeanings = meanings.takeIf { it.isNotEmpty() }?.joinToString("\n") { "${it.exactWord}: ${it.meaningArabic}" },
                            wordMeaningsSource = meaningSources.takeIf { it.isNotEmpty() }?.joinToString("\n")
                        )
                    }
                    if (includeShareTafsir) {
                        if (tafsirManifest == null) {
                            error("لا توجد نسخة محلية مثبتة من التفسير المختار. ثبّت التفسير أولًا أو أوقف خيار إرفاق التفسير.")
                        }
                        val missingTafsir = prepared.filter { it.tafsir == null }
                        if (missingTafsir.isNotEmpty()) {
                            val missingLabels = missingTafsir.joinToString("، ") { "${it.surahArabicName} ${it.ayahNumber}" }
                            error("التفسير المحلي غير متاح لكل الآيات المحددة. الآيات غير المتاحة: $missingLabels")
                        }
                    }
                    // Render only the first card for the preview. The full set is rendered
                    // once on the actual Share or Save action to avoid 30-card duplicate work.
                    val file = if (shareAsImage) QuranAyahShareCardRenderer.render(context, prepared.first(), selectedTemplate, shareCardCustomization) else null
                    val bitmap = file?.let { BitmapFactory.decodeFile(it.absolutePath)?.asImageBitmap() }
                    if (shareAsImage && bitmap == null) error("تعذر تجهيز معاينة الصورة")
                    Triple(file, bitmap, prepared)
                }
            }.onSuccess { (file, bitmap, prepared) ->
                previewFile = file
                previewImage = bitmap
                readySharePayloads = prepared
                renderMessage = null
            }.onFailure { renderMessage = it.message ?: "تعذر تجهيز المعاينة" }
        } else {
            previewFile = null
            previewImage = null
            readySharePayloads = emptyList()
        }
    }
    DisposableEffect(Unit) {
        onImmersiveModeChange(true)
        onDispose { onImmersiveModeChange(false) }
    }
    BackHandler(enabled = true) {
        when {
            showReaderToolsMenu -> showReaderToolsMenu = false
            showDownloadCenter -> showDownloadCenter = false
            showReaderAppearance -> showReaderAppearance = false
            showSurahPicker -> showSurahPicker = false
            showJuzPicker -> showJuzPicker = false
            showPageJumpDialog -> showPageJumpDialog = false
            isAyahSelectionMode -> {
                isAyahSelectionMode = false
                selectedAyahKeys = emptySet()
                readerChromeVisible = true
            }
            isFocusMode -> {
                isFocusMode = false
                readerChromeVisible = true
            }
            pagePresentationStage == 2 -> {
                pagePresentationStage = 1
                readerChromeVisible = true
            }
            pagePresentationStage == 1 -> {
                pagePresentationStage = 0
                readerChromeVisible = true
                showQuranMediaPlayer = pagePresentationPlayerBefore
            }
            else -> onBack()
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val showStudyPane = quranContentMode == "pages" && madinahPageBytes != null && activePackage != null && pagePresentationStage == 0 && !isFocusMode && maxWidth >= 840.dp && studyTarget != null
        val nativePageTransitioning = madinahPageBytes != null && madinahRenderedPageNumber != selectedPage
        val nativeRenderedPageNumber = madinahRenderedPageNumber ?: selectedPage
        val nativeDisplayedPage = if (nativePageTransitioning) {
            activePackage?.page(nativeRenderedPageNumber).orEmpty()
        } else displayedPage
        val nativeCurrentHizbNumber = nativeDisplayedPage.firstOrNull()?.ayah?.hizbQuarter?.let { (it + 3) / 4 } ?: 0
        val onPagePresentationPinchAtFit: (Int) -> Boolean = { direction ->
            if (isAyahSelectionMode || showReaderAppearance || showDownloadCenter) {
                false
            } else {
                val nextStage = (pagePresentationStage + direction).coerceIn(0, 2)
                if (nextStage == pagePresentationStage) {
                    false
                } else {
                    if (pagePresentationStage == 0 && nextStage == 1) {
                        pagePresentationChromeBefore = readerChromeVisible
                        pagePresentationPlayerBefore = showQuranMediaPlayer
                        readerChromeVisible = false
                        showQuranMediaPlayer = false
                        showReaderToolsMenu = false
                    }
                    if (pagePresentationStage == 1 && nextStage == 0) {
                        readerChromeVisible = pagePresentationChromeBefore
                        showQuranMediaPlayer = pagePresentationPlayerBefore
                    }
                    pagePresentationStage = nextStage
                    true
                }
            }
        }
        val frameEnabled = if (showOrnamentalFrameSettings) frameDraftEnabled else ornamentalFrameEnabled
        val cardsEnabled = if (showOrnamentalFrameSettings) frameDraft3dCardsEnabled else quran3dCardsEnabled
        val effective3dDepth = if (showOrnamentalFrameSettings) frameDraft3dDepth else quran3dDepth
        val pageCard3dEnabled = cardsEnabled && (if (showOrnamentalFrameSettings) frameDraftPageCard3dEnabled else quranPageCard3dEnabled)
        val textCard3dEnabled = cardsEnabled && (if (showOrnamentalFrameSettings) frameDraftTextCard3dEnabled else quranTextCard3dEnabled)
        val surahCard3dEnabled = cardsEnabled && (if (showOrnamentalFrameSettings) frameDraftSurahCard3dEnabled else quranSurahCard3dEnabled)
        val nativeSurahHeaderFrameEnabled = if (showOrnamentalFrameSettings) frameDraftSurahHeaderFrameEnabled else surahHeaderFrameEnabled
        // Align the page 3D card to the native QVP frame when it is active.
        val nativePageFrameVisible = qvpOrnamentsEnabled && qvpOrnamentsBytes != null && qvpPageFrameEnabled
        val pageSurfaceCardInset = 0.dp
        SideEffect { studyPaneAvailable = showStudyPane }
        val currentHizbNumber = displayedPage.firstOrNull()?.ayah?.hizbQuarter?.let { (it + 3) / 4 } ?: 0
        Column(
            if (isEmeraldSanctuaryBackground(background)) Modifier.fillMaxSize().emeraldSanctuaryBackground(background, surface, accent)
            else Modifier.fillMaxSize().background(background)
        ) {
            Row(Modifier.weight(1f).fillMaxWidth()) {
            if (quranContentMode == "text" || showStudyPane) {
            Box(
                Modifier.weight(if (showStudyPane) 0.64f else 1f).fillMaxHeight()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, zoomChange, _ ->
                            readerFontScale = (readerFontScale * zoomChange).coerceIn(0.8f, 2f)
                            prefs.edit().putFloat("reader_font_scale", readerFontScale).apply()
                        }
                    }
            ) {
                QuranOrnamentalFrame(
                    modifier = Modifier.fillMaxSize(),
                    styleIndex = if (showOrnamentalFrameSettings) frameDraftStyle else ornamentalFrameStyle,
                    colorIndex = if (showOrnamentalFrameSettings) frameDraftColor else ornamentalFrameColor,
                    thickness = if (showOrnamentalFrameSettings) frameDraftThickness else ornamentalFrameThickness,
                    density = if (showOrnamentalFrameSettings) frameDraftDensity else ornamentalFrameDensity,
                    opacity = if (showOrnamentalFrameSettings) frameDraftOpacity else ornamentalFrameOpacity,
                    // The Madinah image-page branch draws its own frame below.
                    // Keep this text-reader frame off there to prevent two nested borders.
                    enabled = frameEnabled,
                    backgroundColor = Color.Transparent
                ) {
            Card(
                modifier = Modifier.fillMaxSize()
                    .quran3dLayer(effective3dDepth, textCard3dEnabled),
                shape = if (textCard3dEnabled) RoundedCornerShape(18.dp) else RoundedCornerShape(0.dp),
                colors = CardDefaults.cardColors(containerColor = if (textCard3dEnabled) Color.White else Color.Transparent),
                border = if (textCard3dEnabled) androidx.compose.foundation.BorderStroke(1.dp, accent) else null,
                elevation = CardDefaults.cardElevation(defaultElevation = if (textCard3dEnabled) (9f * effective3dDepth).dp else 0.dp)
            ) {
            Column(Modifier.fillMaxSize()) {
        val currentSurahNumber = displayedPage.firstOrNull()?.ayah?.surahNumber ?: madinahSurahNumberForPage(selectedPage)
        val currentJuzNumber = displayedPage.firstOrNull()?.ayah?.juzNumber ?: madinahJuzNumberForPage(selectedPage)
        if (isFocusMode) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { isFocusMode = false; readerChromeVisible = true }) {
                    Text("إنهاء وضع التركيز", color = accent, fontSize = 11.sp)
                }
            }
        }
        if (!readerChromeVisible) {
            // Keep a full-size, reachable menu target while reading chrome is hidden.
            // A 36dp row used to constrain Compose's 48dp minimum touch target and
            // made the only settings entry easy to clip or miss on phones.
            Row(
                Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { readerChromeVisible = true; showReaderToolsMenu = true },
                    modifier = Modifier.size(48.dp)
                ) {
                    AzkarSemanticIcon(AzkarIconTokens.QURAN_MUSHAF, iconStyle, "قائمة المصحف والإعدادات", tint = accent, modifier = Modifier.size(24.dp))
                }
            }
        }
        if (readerChromeVisible) {
        Row(Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box {
                IconButton(onClick = { showReaderToolsMenu = true }, modifier = Modifier.size(48.dp)) {
                    AzkarSemanticIcon(AzkarIconTokens.QURAN_MUSHAF, iconStyle, "قائمة المصحف والإعدادات", tint = accent)
                }
                DropdownMenu(expanded = showReaderToolsMenu, onDismissRequest = { showReaderToolsMenu = false }) {
                    DropdownMenuItem(text = { Text("البحث في القرآن") }, enabled = activePackage != null, onClick = { showReaderToolsMenu = false; showSearchDialog = true })
                    DropdownMenuItem(text = { Text("العلامات المرجعية") }, enabled = activePackage != null, onClick = { showReaderToolsMenu = false; showBookmarksDialog = true })
                    DropdownMenuItem(text = { Text("اختيار السورة") }, enabled = activePackage != null || madinahPagesInstalled, onClick = { showReaderToolsMenu = false; showSurahPicker = true })
                    DropdownMenuItem(text = { Text("اختيار الجزء") }, enabled = activePackage != null || madinahPagesInstalled, onClick = { showReaderToolsMenu = false; showJuzPicker = true })
                    DropdownMenuItem(text = { Text("إعدادات المصحف") }, onClick = {
                        showReaderToolsMenu = false
                        draftReaderFontScale = readerFontScale
                        draftReaderLineSpacing = readerLineSpacing
                        showReaderAppearance = true
                    })
                    DropdownMenuItem(text = { Text(if (isAyahSelectionMode) "إنهاء تحديد الآيات" else "تحديد الآيات") }, enabled = activePackage != null || madinahPagesInstalled, onClick = { showReaderToolsMenu = false; readerChromeVisible = true; isAyahSelectionMode = !isAyahSelectionMode; selectedAyahKeys = emptySet() })
                    DropdownMenuItem(text = { Text("مركز تنزيلات المصحف") }, onClick = {
                        showReaderToolsMenu = false
                        downloadCenterInitialCategory = "all"
                        showDownloadCenter = true
                    })
                    DropdownMenuItem(text = { Text("ألوان الكلمات الصعبة") }, onClick = { showReaderToolsMenu = false; showColorOptions = true })
                    DropdownMenuItem(text = { Text("اختيار التفسير") }, onClick = { showReaderToolsMenu = false; activeTafsirId = selectedTafsirId; showTafsirChoices = true })
                    DropdownMenuItem(text = { Text("اختيار القارئ والتلاوة") }, onClick = { showReaderToolsMenu = false; showReciterPicker = true })
                    DropdownMenuItem(text = { Text("تكبير الكلمات") }, enabled = readerFontScale < 2f || quranWordZoomStep < 8, onClick = { showReaderToolsMenu = false; readerFontScale = (readerFontScale + 0.1f).coerceAtMost(2f); quranWordZoomStep = (quranWordZoomStep + 1).coerceAtMost(8); prefs.edit().putFloat("reader_font_scale", readerFontScale).putInt("quran_word_zoom_step", quranWordZoomStep).apply() })
                    DropdownMenuItem(text = { Text("تصغير الكلمات") }, enabled = readerFontScale > 0.8f || quranWordZoomStep > 0, onClick = { showReaderToolsMenu = false; readerFontScale = (readerFontScale - 0.1f).coerceAtLeast(0.8f); quranWordZoomStep = (quranWordZoomStep - 1).coerceAtLeast(0); prefs.edit().putFloat("reader_font_scale", readerFontScale).putInt("quran_word_zoom_step", quranWordZoomStep).apply() })
                    DropdownMenuItem(text = { Text("الحجم الافتراضي للكلمات") }, enabled = readerFontScale != 1f || quranWordZoomStep != 0, onClick = { showReaderToolsMenu = false; readerFontScale = 1f; quranWordZoomStep = 0; prefs.edit().putFloat("reader_font_scale", 1f).putInt("quran_word_zoom_step", 0).apply() })
                    DropdownMenuItem(text = { Text("الانتقال إلى صفحة") }, onClick = {
                        showReaderToolsMenu = false
                        pageJumpText = selectedPage.toString()
                        showPageJumpDialog = true
                    })
                }
            }
            Card(
                modifier = Modifier.quran3dLayer(effective3dDepth, cardsEnabled)
                    .clickable(enabled = activePackage != null || madinahPagesInstalled) { showJuzPicker = true },
                shape = if (cardsEnabled) RoundedCornerShape(9.dp) else RoundedCornerShape(0.dp),
                colors = CardDefaults.cardColors(containerColor = if (cardsEnabled) surface else Color.Transparent),
                border = if (cardsEnabled) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC6A45D)) else null,
                elevation = CardDefaults.cardElevation(defaultElevation = if (cardsEnabled) (4f * effective3dDepth).dp else 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    Text("الجزء $currentJuzNumber", color = text, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                }
            }
            Spacer(Modifier.weight(1f))
            Card(
                modifier = Modifier.quran3dLayer(effective3dDepth, surahCard3dEnabled)
                    .clickable(enabled = activePackage != null || madinahPagesInstalled) { showSurahPicker = true },
                shape = if (surahCard3dEnabled) RoundedCornerShape(12.dp) else RoundedCornerShape(0.dp),
                colors = CardDefaults.cardColors(containerColor = if (surahCard3dEnabled) surface else Color.Transparent),
                border = if (surahCard3dEnabled) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC6A45D)) else null,
                elevation = CardDefaults.cardElevation(defaultElevation = if (surahCard3dEnabled) (6f * effective3dDepth).dp else 0.dp)
            ) {
                Text(
                    "سورة ${madinahSurahNames[currentSurahNumber]}",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    color = text,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp
                )
            }
        }
        }
        if (readerChromeVisible && isAyahSelectionMode) {
        HorizontalDivider(color = accent.copy(alpha = .18f))
        if (activePackage != null || madinahPagesInstalled) {
            if (!isAyahSelectionMode) Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (selectedPage > 1) { selectedPage--; prefs.edit().putInt("last_read_page", selectedPage).apply() } }, enabled = selectedPage > 1) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "الصفحة السابقة", tint = accent)
                }
                Text(
                    "صفحة $selectedPage من 604",
                    color = text,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f).clickable {
                        pageJumpText = selectedPage.toString()
                        showPageJumpDialog = true
                    },
                    textAlign = TextAlign.Center
                )
                IconButton(onClick = { if (selectedPage < 604) { selectedPage++; prefs.edit().putInt("last_read_page", selectedPage).apply() } }, enabled = selectedPage < 604) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "الصفحة التالية", tint = accent)
                }
            }
            if (activePackage != null && !isAyahSelectionMode) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { showReciterPicker = true }, enabled = !recitationLoading && recitationOptions.isNotEmpty(), modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp)) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(selectedRecitation?.reciterName ?: if (recitationLoading) "تحميل القراء…" else "اختيار القارئ", maxLines = 1, fontSize = 11.sp)
                            Text(selectedRecitation?.recitationName ?: "تلاوة السورة مع الانتقال إلى الآية", maxLines = 1, fontSize = 9.sp, color = muted)
                        }
                    }
                    Text(currentRecitationAyah?.let { "آية ${it.second}" } ?: "اختر آية", color = muted, fontSize = 10.sp)
                    IconButton(onClick = {
                        if (isRecitationPlaying || isRecitationStarting) { recitationPlayer.stop(); isRecitationPlaying = false; isRecitationStarting = false }
                        else playCurrentRecitationAyah()
                    }, enabled = selectedRecitation != null && currentRecitationAyah != null) {
                        Icon(if (isRecitationPlaying || isRecitationStarting) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = if (isRecitationPlaying || isRecitationStarting) "إيقاف التلاوة" else "استمع للآية", tint = accent)
                    }
                    IconButton(
                        onClick = { showRecitationLibrary = true },
                        enabled = selectedRecitation != null
                    ) {
                        AzkarSemanticIcon(AzkarIconTokens.ACTION_DOWNLOAD, iconStyle, "إدارة مكتبة التلاوات دون إنترنت", tint = accent)
                    }
                }
                recitationError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 10.sp, modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)) }
            }
            if (isAyahSelectionMode) {

                val packageForSelection = activePackage
                val selectedPayloadsForAction = if (packageForSelection == null) emptyList() else {
                    selectedAyahKeys.sortedWith(compareBy<Pair<Int, Int>> { it.first }.thenBy { it.second })
                        .mapNotNull { key ->
                            packageForSelection.ayahs.firstOrNull {
                                it.surahNumber == key.first && it.ayahNumber == key.second
                            }?.let(packageForSelection::sharePayload)
                        }
                }
                val canShareSelection = selectedAyahKeys.isNotEmpty() &&
                    selectedPayloadsForAction.size == selectedAyahKeys.size
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("المحدد: " + selectedAyahKeys.size + " آية", color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                    TextButton(onClick = { selectedAyahKeys = emptySet() }, enabled = selectedAyahKeys.isNotEmpty()) { Text("مسح") }
                    TextButton(onClick = { val last = selectedAyahKeys.maxWithOrNull(compareBy<Pair<Int, Int>> { it.first }.thenBy { it.second }); val next = last?.let { key -> packageForSelection?.ayahs?.firstOrNull { it.surahNumber > key.first || (it.surahNumber == key.first && it.ayahNumber > key.second) } }; if (next != null && selectedAyahKeys.size < 30) selectedAyahKeys = selectedAyahKeys + (next.surahNumber to next.ayahNumber) }, enabled = selectedAyahKeys.isNotEmpty() && selectedAyahKeys.size < 30 && packageForSelection != null) { Text("إضافة الآية التالية") }
                    TextButton(onClick = {
                        if (packageForSelection == null) {
                            downloadCenterInitialCategory = "all"
                            showDownloadCenter = true
                            Toast.makeText(context, "ثبّت حزمة نص القرآن المعتمدة أولًا، وسيظل تحديد الآيات محفوظًا.", Toast.LENGTH_LONG).show()
                        } else if (canShareSelection) {
                            selectedPayloads = selectedPayloadsForAction
                            selectedPayload = null
                            showTemplates = true
                        }
                    }, enabled = selectedAyahKeys.isNotEmpty()) { Text("مشاركة") }
                    TextButton(onClick = {
                        if (packageForSelection == null) {
                            downloadCenterInitialCategory = "all"
                            showDownloadCenter = true
                            Toast.makeText(context, "ثبّت حزمة نص القرآن المعتمدة أولًا لاستخراج نص الآيات.", Toast.LENGTH_LONG).show()
                        } else if (canShareSelection) {
                            selectedPayloads = selectedPayloadsForAction
                            selectedPayload = null
                            shareAsImage = false
                            showTemplates = true
                        }
                    }, enabled = selectedAyahKeys.isNotEmpty()) { Text("نص") }
                    Button(
                        onClick = {
                            if (selectedAyahKeys.isNotEmpty()) {
                                if (packageForSelection == null) {
                                    // Keep the selection and open the verified text package installer.
                                    downloadCenterInitialCategory = "all"
                                    showDownloadCenter = true
                                } else {
                                    onExportSelectedAyahs(selectedAyahKeys.toList())
                                    selectedAyahKeys = emptySet()
                                    isAyahSelectionMode = false
                                }
                            }
                        },
                        enabled = selectedAyahKeys.isNotEmpty()
                    ) { Text(if (packageForSelection == null) "تثبيت نص الآيات" else "إضافة للأذكار") }
                }
                if (selectedAyahKeys.isNotEmpty() && packageForSelection == null) {
                    Text(
                        "الصفحة متاحة للتحديد، لكن استخراج النص والمشاركة يحتاجان حزمة القرآن المعتمدة. اضغط مشاركة أو نص لفتح التثبيت مع الاحتفاظ بالتحديد.",
                        color = muted,
                        fontSize = 9.sp,
                        lineHeight = 13.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)
                    )
                }
            }
            if (!isFocusMode && !isAyahSelectionMode && activeWordMeanings.isEmpty()) {
                Text("تمييز الكلمات الصعبة ومعانيها والتفسير والتلاوة تحتاج حزمًا مستقلة موثقة لم تُثبت بعد.", color = muted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp), textAlign = TextAlign.Center)
            }
            if (!isFocusMode && !isAyahSelectionMode) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = {
                        isFocusMode = true
                    }) {
                        Text("بدون مشتتات • وضع التركيز", color = accent, fontSize = 12.sp)
                    }
                }
            }
            }
        }
        }
    }
}
    }
}
        if (madinahPageBytes != null && quranContentMode == "pages") {
            val framedSurahNumber = nativeDisplayedPage.firstOrNull()?.ayah?.surahNumber
                ?: madinahSurahNumberForPage(nativeRenderedPageNumber)
            val framedJuzNumber = nativeDisplayedPage.firstOrNull()?.ayah?.juzNumber
                ?: madinahJuzNumberForPage(nativeRenderedPageNumber)
            Box(
                Modifier.weight(if (showStudyPane) 0.36f else 1f).fillMaxHeight()
            ) {
                QuranOrnamentalFrame(
                    modifier = Modifier.fillMaxSize(),
                    styleIndex = if (showOrnamentalFrameSettings) frameDraftStyle else ornamentalFrameStyle,
                    colorIndex = if (showOrnamentalFrameSettings) frameDraftColor else ornamentalFrameColor,
                    thickness = if (showOrnamentalFrameSettings) frameDraftThickness else ornamentalFrameThickness,
                    density = if (showOrnamentalFrameSettings) frameDraftDensity else ornamentalFrameDensity,
                    opacity = if (showOrnamentalFrameSettings) frameDraftOpacity else ornamentalFrameOpacity,
                    // Native QVP pages carry their own original ornament layer; do not stack
                    // the legacy Compose frame around them.
                    enabled = false,
                    backgroundColor = Color.White
                ) {
                    Card(
                        modifier = Modifier.fillMaxSize()
                            .quran3dLayer(effective3dDepth, pageCard3dEnabled && pagePresentationStage < 2),
                        shape = if (pageCard3dEnabled && pagePresentationStage < 2) RoundedCornerShape(22.dp) else RoundedCornerShape(0.dp),
                        colors = CardDefaults.cardColors(containerColor = if (pageCard3dEnabled && pagePresentationStage < 2) Color(0xFFFFFEFA) else Color.Transparent),
                        border = if (pageCard3dEnabled && pagePresentationStage < 2) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC6A45D)) else null,
                        elevation = CardDefaults.cardElevation(defaultElevation = if (pageCard3dEnabled && pagePresentationStage < 2) (10f * effective3dDepth).dp else 0.dp)
                    ) {
                    Column(Modifier.fillMaxSize()) {
                        if (readerChromeVisible && !showStudyPane) {
                            Row(
                                Modifier.fillMaxWidth().height(40.dp).padding(horizontal = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box {
                                    IconButton(
                                        onClick = { showReaderToolsMenu = true },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        AzkarSemanticIcon(AzkarIconTokens.QURAN_MUSHAF, iconStyle, "قائمة المصحف ومشاركة الآيات", tint = Color(0xFF123D32))
                                    }
                                    DropdownMenu(expanded = showReaderToolsMenu, onDismissRequest = { showReaderToolsMenu = false }) {
                                        DropdownMenuItem(
                                            text = { Text(if (isAyahSelectionMode) "إنهاء تحديد الآيات" else "تحديد الآيات للمشاركة أو الأذكار") },
                                            enabled = activePackage != null || madinahPagesInstalled,
                                            onClick = {
                                                showReaderToolsMenu = false
                                                readerChromeVisible = true
                                                isAyahSelectionMode = !isAyahSelectionMode
                                                selectedAyahKeys = emptySet()
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("الانتقال إلى صفحة") },
                                            onClick = { showReaderToolsMenu = false; pageJumpText = selectedPage.toString(); showPageJumpDialog = true }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("إعدادات المصحف") },
                                            onClick = {
                                                showReaderToolsMenu = false
                                                draftReaderFontScale = readerFontScale
                                                draftReaderLineSpacing = readerLineSpacing
                                                showReaderAppearance = true
                                            }
                                        )
                                    }
                                }
                                Text("المصحف • صفحة $nativeRenderedPageNumber", color = Color(0xFF123D32), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f).clickable { pageJumpText = selectedPage.toString(); showPageJumpDialog = true })
                                IconButton(
                                    onClick = {
                                        draftReaderFontScale = readerFontScale
                                        draftReaderLineSpacing = readerLineSpacing
                                        showReaderAppearance = true
                                    },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    AzkarSemanticIcon(AzkarIconTokens.SETTINGS_APPEARANCE, iconStyle, "إعدادات المصحف", tint = Color(0xFF123D32))
                                }
                            }
                        }
                        // Keep the native QVP page inside its measured reading viewport.
                        // The player expands below this weighted region; clipping prevents the
                        // shrinking native page from painting over the Surah footer during resize.
                        Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                Card(
                    modifier = Modifier.fillMaxSize().padding(pageSurfaceCardInset)
                        .quran3dLayer(effective3dDepth, pageCard3dEnabled && pagePresentationStage < 2),
                    shape = if (pageCard3dEnabled && pagePresentationStage < 2) RoundedCornerShape(22.dp) else RoundedCornerShape(0.dp),
                    colors = CardDefaults.cardColors(containerColor = if (pageCard3dEnabled && pagePresentationStage < 2) Color(0xFFFFFEFA) else Color.Transparent),
                    border = if (pageCard3dEnabled && pagePresentationStage < 2) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC6A45D)) else null,
                    elevation = CardDefaults.cardElevation(defaultElevation = if (pageCard3dEnabled && pagePresentationStage < 2) (10f * effective3dDepth).dp else 0.dp)
                ) {
                QuranWsPageSurface(
                    pageBytes = madinahPageBytes!!,
                    letterLayerBytes = madinahLetterLayerBytes,
                    tajweedSchemeBytes = tajweedSchemeBytes,
                    tajweedEnabled = tajweedEnabled,
                    paperColorArgb = paperColorArgb,
                    modifier = Modifier.fillMaxSize(),
                    zoomStep = quranWordZoomStep,
                    presentationStage = pagePresentationStage,
                    // QVP magnify enlarges the original printed page without reflowing its rows.
                    // Focus stage keeps that scale while removing the remaining reader chrome.
                    fillHeight = pagePresentationStage > 0,
                    onWordTap = if (nativePageTransitioning) null else resolveNativeWordTap,
                    onWordLongPress = if (nativePageTransitioning) null else resolveNativeWordLongPress,
                    highlightWordColorRgba = nativeWordHighlightColorRgba,
                    highlightWordKeys = if (nativePageTransitioning) emptySet() else difficultWordKeysForPage,
                    highlightWordTextByKey = if (nativePageTransitioning) emptyMap() else difficultWordTextByKeyForPage,
                    selectedAyahs = if (nativePageTransitioning) emptySet() else selectedAyahKeys,
                    selectionColorRgba = nativeAyahSelectionColorRgba,
                    ayahMarkColorRgba = nativeAyahMarkColorRgba,
                    ayahMarker3dEnabled = false,
                    ayahMarker3dDepth = 1f,
                    surahFramesEnabled = nativeSurahHeaderFrameEnabled,
                    surahHeader3dEnabled = surahCard3dEnabled,
                    ornamentsBytes = qvpOrnamentsBytes,
                    ornamentsEnabled = qvpOrnamentsEnabled,
                    ornamentStyle = qvpOrnamentStyle,
                    ornamentAyahMarksEnabled = qvpAyahMarksEnabled,
                    ornamentSurahHeaderEnabled = qvpSurahHeaderEnabled,
                    ornamentPageFrameEnabled = qvpPageFrameEnabled && pagePresentationStage < 2,
                    onPresentationPinchAtFit = onPagePresentationPinchAtFit,
                    onEmptyPageTap = { if (!nativePageTransitioning && !isAyahSelectionMode) readerChromeVisible = !readerChromeVisible },
                    onVerticalSwipe = { direction ->
                        if (quranMediaPlayerEnabled && !isAyahSelectionMode && !isFocusMode && pagePresentationStage == 0) {
                            showQuranMediaPlayer = direction < 0
                        }
                    },
                    onPageSwipe = if (nativePageTransitioning) null else { delta ->
                        val nextPage = (selectedPage + delta).coerceIn(1, 604)
                        if (nextPage != selectedPage) {
                            selectedPage = nextPage
                            prefs.edit().putInt("last_read_page", nextPage).apply()
                        }
                    }
                )
                }
                        }
                        if (readerChromeVisible && isAyahSelectionMode) {
                            val packageForSelection = activePackage
                            val selectedPayloadsForAction = if (packageForSelection == null) emptyList() else {
                                selectedAyahKeys.sortedWith(compareBy<Pair<Int, Int>> { it.first }.thenBy { it.second })
                                    .mapNotNull { key ->
                                        packageForSelection.ayahs.firstOrNull {
                                            it.surahNumber == key.first && it.ayahNumber == key.second
                                        }?.let(packageForSelection::sharePayload)
                                    }
                            }
                            val canShareSelection = selectedAyahKeys.isNotEmpty() &&
                                selectedPayloadsForAction.size == selectedAyahKeys.size
                            Column(
                                Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.96f)).padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("المحدد: ${selectedAyahKeys.size} آية", color = Color(0xFF123D32), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                    TextButton(onClick = { selectedAyahKeys = emptySet() }, enabled = selectedAyahKeys.isNotEmpty()) { Text("مسح") }
                                    TextButton(onClick = { val last = selectedAyahKeys.maxWithOrNull(compareBy<Pair<Int, Int>> { it.first }.thenBy { it.second }); val next = last?.let { key -> packageForSelection?.ayahs?.firstOrNull { it.surahNumber > key.first || (it.surahNumber == key.first && it.ayahNumber > key.second) } }; if (next != null && selectedAyahKeys.size < 30) selectedAyahKeys = selectedAyahKeys + (next.surahNumber to next.ayahNumber) }, enabled = selectedAyahKeys.isNotEmpty() && selectedAyahKeys.size < 30 && packageForSelection != null) { Text("إضافة الآية التالية") }
                                    TextButton(
                                        onClick = {
                                            if (canShareSelection) {
                                                selectedPayloads = selectedPayloadsForAction
                                                selectedPayload = null
                                                showTemplates = true
                                            } else Toast.makeText(context, "ثبّت حزمة نص القرآن المعتمدة أولًا.", Toast.LENGTH_LONG).show()
                                        },
                                        enabled = selectedAyahKeys.isNotEmpty()
                                    ) { Text("مشاركة صورة") }
                                    TextButton(
                                        onClick = {
                                            if (canShareSelection) {
                                                selectedPayloads = selectedPayloadsForAction
                                                selectedPayload = null
                                                shareAsImage = false
                                                showTemplates = true
                                            } else Toast.makeText(context, "ثبّت حزمة نص القرآن المعتمدة أولًا.", Toast.LENGTH_LONG).show()
                                        },
                                        enabled = selectedAyahKeys.isNotEmpty()
                                    ) { Text("مشاركة نص") }
                                }
                                Button(
                                    onClick = {
                                        if (canShareSelection) {
                                            onExportSelectedAyahs(selectedAyahKeys.toList())
                                            selectedAyahKeys = emptySet()
                                            isAyahSelectionMode = false
                                        } else Toast.makeText(context, "ثبّت حزمة نص القرآن المعتمدة أولًا لإضافة الآيات.", Toast.LENGTH_LONG).show()
                                    },
                                    enabled = selectedAyahKeys.isNotEmpty(),
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("إضافة الآيات المحددة إلى الأذكار") }
                            }
                        }
                        if (readerChromeVisible || pagePresentationStage == 1) Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp).quran3dLayer(effective3dDepth, cardsEnabled),
                            shape = if (cardsEnabled) RoundedCornerShape(14.dp) else RoundedCornerShape(0.dp),
                            colors = CardDefaults.cardColors(containerColor = if (cardsEnabled) Color(0xFFFCFBF7) else Color.Transparent),
                            border = if (cardsEnabled) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC6A45D)) else null,
                            elevation = CardDefaults.cardElevation(defaultElevation = if (cardsEnabled) (6f * effective3dDepth).dp else 0.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth().height(38.dp).padding(horizontal = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Card(
                                    modifier = Modifier.quran3dLayer(effective3dDepth, cardsEnabled)
                                        .clickable { showJuzPicker = true },
                                    shape = if (cardsEnabled) RoundedCornerShape(9.dp) else RoundedCornerShape(0.dp),
                                    colors = CardDefaults.cardColors(containerColor = if (cardsEnabled) Color(0xFFFFFEFA) else Color.Transparent),
                                    border = if (cardsEnabled) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC6A45D)) else null,
                                    elevation = CardDefaults.cardElevation(defaultElevation = if (cardsEnabled) (4f * effective3dDepth).dp else 0.dp)
                                ) {
                                    Row(
                                        Modifier.widthIn(min = if (pagePresentationStage == 1) 108.dp else 144.dp).padding(horizontal = 6.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text("الجزء $framedJuzNumber", color = Color(0xFF123D32), fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        Spacer(Modifier.width(10.dp))
                                        Text("الحزب $nativeCurrentHizbNumber", color = Color(0xFF80612D), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                                    }
                                }
                                Card(
                                    modifier = Modifier.size(width = if (pagePresentationStage == 1) 44.dp else 52.dp, height = 34.dp)
                                        .quran3dLayer(effective3dDepth, pageCard3dEnabled)
                                        .clickable { pageJumpText = selectedPage.toString(); showPageJumpDialog = true },
                                    shape = if (pageCard3dEnabled) RoundedCornerShape(10.dp) else RoundedCornerShape(0.dp),
                                    colors = CardDefaults.cardColors(containerColor = if (pageCard3dEnabled) Color(0xFFFFFEFA) else Color.Transparent),
                                    border = if (pageCard3dEnabled) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC6A45D)) else null,
                                    elevation = CardDefaults.cardElevation(defaultElevation = if (pageCard3dEnabled) (6f * effective3dDepth).dp else 0.dp)
                                ) {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text(selectedPage.toString(), color = Color(0xFF123D32), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                    }
                                }
                                Card(
                                    modifier = Modifier.widthIn(min = if (pagePresentationStage == 1) 80.dp else 92.dp, max = if (pagePresentationStage == 1) 112.dp else 132.dp).height(34.dp)
                                        .quran3dLayer(effective3dDepth, surahCard3dEnabled)
                                        .clickable { showSurahPicker = true },
                                    shape = if (surahCard3dEnabled) RoundedCornerShape(9.dp) else RoundedCornerShape(0.dp),
                                    colors = CardDefaults.cardColors(containerColor = if (surahCard3dEnabled) Color(0xFFFFFEFA) else Color.Transparent),
                                    border = if (surahCard3dEnabled) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC6A45D)) else null,
                                    elevation = CardDefaults.cardElevation(defaultElevation = if (surahCard3dEnabled) (4f * effective3dDepth).dp else 0.dp)
                                ) {
                                    Box(
                                        Modifier.fillMaxSize().padding(horizontal = 5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "سورة ${madinahSurahNames[framedSurahNumber]}",
                                            color = Color(0xFF123D32),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                if (pagePresentationStage == 1) {
                                    Text(
                                        "عادي",
                                        modifier = Modifier.clickable {
                                            pagePresentationStage = 0
                                            readerChromeVisible = true
                                        }.padding(horizontal = 4.dp),
                                        color = Color(0xFF123D32),
                                        fontSize = 9.sp
                                    )
                                    Text(
                                        "تركيز",
                                        modifier = Modifier.clickable { pagePresentationStage = 2 }.padding(horizontal = 4.dp),
                                        color = Color(0xFF80612D),
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }
                    }
                }
                if (pagePresentationStage == 2) {
                    TextButton(
                        onClick = {
                            pagePresentationStage = 0
                            readerChromeVisible = true
                            showQuranMediaPlayer = pagePresentationPlayerBefore
                        },
                        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                    ) {
                        Text("خروج من وضع التركيز", color = Color(0xFF123D32), fontSize = 11.sp)
                    }
                }
            }
        } else if (quranContentMode == "pages" && madinahPageBytes == null) {
            Column(
                Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                resolveAzkarIconDrawable(AzkarIconTokens.QURAN_MUSHAF, iconStyle)?.let { Icon(painterResource(it), contentDescription = null, tint = accent, modifier = Modifier.size(58.dp)) }
                Spacer(Modifier.height(16.dp))
                Text(
                    when {
                        packageLoading -> "جارٍ فحص حزمة المصحف..."
                        isPackageBusy -> "جارٍ تجهيز حزمة المصحف..."
                        madinahPagesInstalled -> "تعذر فتح صفحة المصحف"
                        else -> "قارئ المصحف جاهز لربط الحزمة المعتمدة"
                    },
                    color = text, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    when {
                        packageLoading -> "يتم فحص الحزمة المحلية في الخلفية؛ ستظهر الصفحة عند اكتمال الفحص."
                        isPackageBusy -> "يتم التحقق من حزمة المصحف أو تحديثها في الخلفية."
                        madinahPagesInstalled -> madinahPageError
                            ?: "الحزمة موجودة، لكن الصفحة الحالية لم تُقرأ. جرّب الانتقال إلى صفحة أخرى أو أعد فتح القارئ."
                        else -> "لم تُثبت بعد حزمة صفحات مصحف المدينة أو حزمة النص القرآني. لن أعرض نصًا تجريبيًا على أنه مصحف."
                    },
                    color = muted, fontSize = 13.sp, lineHeight = 21.sp, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))
                if (packageLoading || isPackageBusy) {
                    CircularProgressIndicator(color = accent)
                }
                if (madinahPagesInstalled) {
                    OutlinedButton(
                        onClick = { pageLoadAttempt++ },
                        enabled = !packageLoading && !isPackageBusy
                    ) { Text("إعادة تحميل الصفحة") }
                }
                OutlinedButton(onClick = { showDownloadCenter = true }, enabled = !packageLoading && !isPackageBusy) { Text("فتح مركز تنزيل المصحف") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { packagePicker.launch(arrayOf("application/zip", "application/octet-stream")) }, enabled = !packageLoading && !isPackageBusy) { Text("استيراد حزمة نص المصحف") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { showColorOptions = true }) { Text("تخصيص لون الكلمات الصعبة") }
                Text("حزمة الصفحات تُثبّت في مخزن مستقل عن حزمة النص، ولا تستبدلها.", color = muted, fontSize = 10.sp, lineHeight = 16.sp, textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = if (isFocusMode) 4.dp else 8.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(displayedPage) { display ->
                    val key = display.ayah.surahNumber to display.ayah.ayahNumber
                    val meanings = activeWordMeanings[key]
                    val payload = displayedSharePayloads[key]
                    QuranAyahInteractionCard(
                        display = display,
                        meanings = meanings,
                        selectionMode = isAyahSelectionMode,
                        isSelected = key in selectedAyahKeys,
                        onSelectionToggle = {
                            selectedAyahKeys = when {
                                key in selectedAyahKeys -> selectedAyahKeys - key
                                selectedAyahKeys.size < 30 -> selectedAyahKeys + key
                                else -> {
                                    Toast.makeText(context, "الحد الأقصى 30 آية في عملية المشاركة الواحدة.", Toast.LENGTH_SHORT).show()
                                    selectedAyahKeys
                                }
                            }
                        },
                        highlightColor = difficultWordColors[highlightColorIndex].value,
                        surfaceColor = surface,
                        textColor = text,
                        accent = accent,
                        ornamentalStyleIndex = ornamentalFrameStyle,
                        ornamentalColorIndex = ornamentalFrameColor,
                        ornamentalOpacity = ornamentalFrameOpacity,
                        ayahMarkerColor = ayahMarkerAccent,
                        cardCornerRadius = cardCornerRadius,
                        lineSpacing = readerLineSpacing,
                        quranFontScale = readerFontScale,
                        tajweedEnabled = tajweedEnabled,
                        highlightDifficultWords = highlightDifficultWords,
                        glassOpacity = glassOpacity,
                        glassGlow = glassGlow,
                        onMeaning = { selectedMeaning = it },
                        onWordLongPress = { selectedWordMenu = it },
                        onAyahLongPress = { if (payload != null) { selectedRecitationAyah = key; selectedAyahMenu = payload } },
                        isBookmarked = libraryBookmarks.any { it.key == "${display.ayah.surahNumber}:${display.ayah.ayahNumber}" },
                        onBookmark = {
                            libraryStore.toggleBookmark(
                                QuranBookmark(
                                    surahNumber = display.ayah.surahNumber,
                                    ayahNumber = display.ayah.ayahNumber,
                                    pageNumber = display.ayah.pageNumber,
                                    createdAtEpochMillis = System.currentTimeMillis()
                                )
                            )
                            libraryBookmarks = libraryStore.bookmarks()
                        },
                        onAyahTap = {
                            readerChromeVisible = !readerChromeVisible
                            selectedRecitationAyah = key
                            if (payload != null) {
                                studyTarget = payload
                                studyAyahText = display.ayah.text
                                studyPageNumber = display.ayah.pageNumber
                                studyWordMeanings = meanings?.words.orEmpty()
                            }
                        }
                    )
                }
            }
            }
            if (readerChromeVisible && isFocusMode) {
                Box(
                    Modifier.fillMaxWidth().height(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "صفحة $selectedPage من 604",
                        color = muted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            if (showStudyPane) {
                val payload = studyTarget
                if (payload != null) {
                    Surface(
                        modifier = Modifier.weight(0.36f).fillMaxHeight().padding(start = 8.dp, top = 12.dp, end = 12.dp, bottom = 12.dp),
                        color = surface,
                        shape = RoundedCornerShape(20.dp),
                        tonalElevation = 0.dp
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(18.dp).verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("دراسة الآية", color = text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                    Text("${payload.surahArabicName} • الآية ${payload.ayahNumber} • الصفحة $studyPageNumber", color = muted, fontSize = 11.sp)
                                }
                                IconButton(onClick = { studyTarget = null }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "إغلاق لوحة الدراسة", tint = accent)
                                }
                            }
                            HorizontalDivider(color = accent.copy(alpha = .25f))
                            Text(
                                studyAyahText,
                                color = text,
                                fontSize = (AzkarVisualTokens.QURAN_FONT_SIZE_SP * readerFontScale).sp,
                                lineHeight = AzkarVisualTokens.QURAN_LINE_HEIGHT_SP.sp * readerLineSpacing.coerceIn(0.85f, 1.6f),
                                textAlign = TextAlign.Center,
                                style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = studyContentSection == "meanings",
                                    onClick = { studyContentSection = "meanings" },
                                    label = { Text("معاني الكلمات") }
                                )
                                FilterChip(
                                    selected = studyContentSection == "tafsir",
                                    onClick = { activeTafsirId = selectedTafsirId; studyContentSection = "tafsir" },
                                    label = { Text("التفسير") }
                                    )
                                    FilterChip(
                                        selected = studyContentSection == "translation",
                                        onClick = { studyContentSection = "translation" },
                                        label = { Text("الترجمة") }
                                )
                            }
                            if (studyContentSection == "tafsir") {
                                TafsirEditionSelector(
                                    selectedId = activeTafsirId,
                                    onSelect = { activeTafsirId = it },
                                    accent = accent,
                                    text = text
                                )
                            }
                            val offlineCommentary = rememberOfflineTafsirCommentary(
                                store = tafsirOfflineStore,
                                packageId = activeTafsirPackageId,
                                surahNumber = payload.surahNumber,
                                ayahNumber = payload.ayahNumber
                            )
                            if (studyContentSection == "translation") {
                                QuranTranslationStudyCard(payload, surface, text, accent, muted)
                            } else if (studyContentSection == "tafsir" && !offlineCommentary.isNullOrBlank()) {
                                OfflineTafsirContent(offlineCommentary, tafsirDisplayName(activeTafsirId), surface, text, accent, muted)
                            } else {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(22.dp),
                                    colors = CardDefaults.cardColors(containerColor = if (isDarkAppearance) Color(0xFF102F29) else Color(0xFFF2F7F3)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC5A45D).copy(alpha = .72f)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                                ) {
                                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("التفسير • ${payload.surahArabicName} — الآية ${payload.ayahNumber}", color = Color(0xFFD1AE63), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        QuranpediaAyahContent(
                                            surahNumber = payload.surahNumber,
                                            ayahNumber = payload.ayahNumber,
                                            section = studyContentSection,
                                            bookId = if (studyContentSection == "tafsir") tafsirBookId(activeTafsirId) else null,
                                            height = 390.dp
                                        )
                                        Text(
                                            if (studyContentSection == "tafsir" && offlineTafsirCoverage > 0) "التغطية المحلية: $offlineTafsirCoverage من 6236 آية؛ الآية غير المتاحة محليًا تُعرض من المصدر المباشر."
                                            else if (studyContentSection == "tafsir") "لا توجد نسخة محلية مثبتة لهذا التفسير؛ يعرض المصدر المباشر عند توفر الإنترنت."
                                            else "يحتاج عرض المحتوى المباشر إلى الاتصال بالإنترنت.",
                                            color = muted,
                                            fontSize = 10.sp,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }
                            }
                            if (studyWordMeanings.isNotEmpty()) {
                                HorizontalDivider(color = accent.copy(alpha = .25f))
                                Text("المعاني المثبتة محليًا", color = accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                studyWordMeanings.forEach { word ->
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(word.exactWord, color = accent, fontWeight = FontWeight.SemiBold)
                                        Text(word.meaningArabic, color = text, fontSize = 12.sp)
                                    }
                                }
                            }
                            Button(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    val existing = reflectionRepository.forAyah(payload.surahNumber, payload.ayahNumber).firstOrNull()
                                    reflectionTarget = payload
                                    reflectionEditing = existing
                                    reflectionText = existing?.text.orEmpty()
                                    reflectionError = null
                                    studyTarget = null
                                    showReflectionEditor = true
                                }
                            ) { Text("إضافة خاطرة شخصية") }
                        }
                    }
                }
            }
            }
            AnimatedVisibility(
                visible = activePackage != null && quranMediaPlayerEnabled && showQuranMediaPlayer && !isAyahSelectionMode && !isFocusMode,
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
                exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom)
            ) {
                QuranReaderMediaPlayer(
                    reciterName = selectedRecitation?.reciterName ?: "لم يتم اختيار قارئ",
                    recitationName = selectedRecitation?.recitationName.orEmpty(),
                    isPlaying = isRecitationPlaying,
                    isStarting = isRecitationStarting,
                    positionMs = recitationPositionMs,
                    durationMs = recitationDurationMs,
                    volume = recitationVolume,
                    error = recitationError,
                    onPlayPause = {
                        if (isRecitationPlaying) {
                            if (recitationPlayer.pause()) isRecitationPlaying = false
                        } else if (recitationPlayer.resume()) {
                            isRecitationPlaying = true
                        } else {
                            playCurrentRecitationAyah()
                        }
                    },
                    onStop = {
                        recitationPlayer.stop()
                        isRecitationPlaying = false
                        isRecitationStarting = false
                        recitationPositionMs = 0
                    },
                    onSeek = { position -> recitationPlayer.seekTo(position); recitationPositionMs = position },
                    onVolumeChange = { volume -> recitationVolume = volume; recitationPlayer.setVolume(volume) },
                    onChooseReciter = { showReciterPicker = true },
                    onOpenLibrary = { if (selectedRecitation != null) showRecitationLibrary = true },
                    accent = accent,
                    depthMultiplier = effective3dDepth
                )
            }
        }

    if (showReciterPicker) {
        AlertDialog(
            onDismissRequest = { showReciterPicker = false },
            title = { Text("اختيار القارئ والرواية", color = text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("اختر القارئ والرواية. يمكنك تنزيل السور وإيقاف التنزيل واستئنافه وحذف الملفات من مكتبتك الخاصة.", color = muted, fontSize = 11.sp, lineHeight = 16.sp)
                    if (selectedRecitation != null) {
                        OutlinedButton(onClick = { showReciterPicker = false; showRecitationLibrary = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Text("إدارة مكتبة السور دون إنترنت")
                        }
                    }
                    OutlinedTextField(
                        value = reciterSearchQuery,
                        onValueChange = { reciterSearchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("ابحث عن القارئ أو الرواية") },
                        placeholder = { Text("اسم القارئ أو الرواية") }
                    )
                    if (recitationOptions.isEmpty()) Text(recitationLoadError ?: "لا توجد تسجيلات متاحة.", color = muted)
                    else if (filteredRecitationOptions.isEmpty()) Text("لا توجد نتيجة مطابقة للبحث.", color = muted, fontSize = 11.sp)
                    LazyColumn(Modifier.heightIn(max = 430.dp)) {
                        items(filteredRecitationOptions, key = { it.code }) { option ->
                            val selected = option.code == selectedRecitationCode
                            TextButton(onClick = {
                                selectedRecitationCode = option.code; prefs.edit().putString("quran_recitation_code", option.code).apply()
                                            recitationError = null
                                recitationPlayer.stop()
                                isRecitationPlaying = false
                                showReciterPicker = false
                            }, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.fillMaxWidth()) {
                                    Text(option.reciterName, color = if (selected) accent else text, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, textAlign = TextAlign.Right)
                                    Text("${option.recitationName} • ${option.surahCount} سورة بتوقيت متاح", color = muted, fontSize = 10.sp, textAlign = TextAlign.Right)
                                }
                            }
                        }
                    }
                    recitationLoadError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 10.sp) }
                }
            },
            confirmButton = { TextButton(onClick = { showReciterPicker = false }) { Text("إغلاق") } },
            containerColor = surface
        )
    }

    if (showRecitationLibrary && selectedRecitation != null) {
        QuranRecitationLibraryDialog(
            recitationCode = selectedRecitation.code,
            reciterName = selectedRecitation.reciterName,
            recitationName = selectedRecitation.recitationName,
            surahCount = selectedRecitation.surahCount,
            publishedSurahs = selectedRecitation.availableSurahs,
            surface = surface,
            text = text,
            accent = accent,
            muted = muted,
            onDismiss = { showRecitationLibrary = false }
        )
    }

    if (showSearchDialog && activePackage != null) {

        AlertDialog(
            onDismissRequest = { showSearchDialog = false },
            title = { Text("البحث في القرآن", color = text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { value -> searchQuery = value },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("اكتب كلمة أو عبارة") }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = searchSurahFilter,
                            onValueChange = { searchSurahFilter = it.filter(Char::isDigit).take(3) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            label = { Text("سورة") }
                        )
                        OutlinedTextField(
                            value = searchPageFilter,
                            onValueChange = { searchPageFilter = it.filter(Char::isDigit).take(3) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            label = { Text("صفحة") }
                        )
                        OutlinedTextField(
                            value = searchJuzFilter,
                            onValueChange = { searchJuzFilter = it.filter(Char::isDigit).take(2) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            label = { Text("جزء") }
                        )
                    }
                    Button(onClick = { performQuranSearch() }, modifier = Modifier.fillMaxWidth()) { Text("بحث") }
                    searchFilterError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                    if (searchQuery.isBlank() && libraryStore.searchHistory().isNotEmpty()) {
                        Text("عمليات البحث الأخيرة", color = muted, fontSize = 11.sp)
                        libraryStore.searchHistory().take(8).forEach { recent ->
                            TextButton(onClick = {
                                searchQuery = recent
                                performQuranSearch(recent)
                            }) { Text(recent, color = text) }
                        }
                    }
                    if (searchQuery.isNotBlank()) {
                        Text("النتائج: ${searchResults.size}", color = muted, fontSize = 11.sp)
                        LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                            items(searchResults) { hit ->
                                TextButton(
                                    onClick = {
                                        libraryStore.recordSearch(searchQuery)
                                        selectedPage = hit.pageNumber
                                        prefs.edit().putInt("last_read_page", selectedPage).apply()
                                        showSearchDialog = false
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.fillMaxWidth()) {
                                        Text("سورة ${activePackage.surahArabicNames[hit.surahNumber].orEmpty()} • آية ${hit.ayahNumber} • صفحة ${hit.pageNumber}", color = accent, textAlign = TextAlign.Right)
                                        Text(hit.exactArabicText, color = text, maxLines = 2, textAlign = TextAlign.Right)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showSearchDialog = false }) { Text("إغلاق") } },
            containerColor = surface
        )
    }

    if (showBookmarksDialog && activePackage != null) {
        AlertDialog(
            onDismissRequest = { showBookmarksDialog = false },
            title = { Text("علاماتي المرجعية", color = text) },
            text = {
                if (libraryBookmarks.isEmpty()) {
                    Text("لم تحفظ أي موضع بعد. استخدم زر «حفظ» بجوار الآية لإضافتها هنا.", color = muted)
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                        items(libraryBookmarks) { bookmark ->
                            TextButton(
                                onClick = {
                                    selectedPage = bookmark.pageNumber
                                    prefs.edit().putInt("last_read_page", selectedPage).apply()
                                    showBookmarksDialog = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.fillMaxWidth()) {
                                    Text(
                                        "سورة ${activePackage.surahArabicNames[bookmark.surahNumber].orEmpty()} • آية ${bookmark.ayahNumber}",
                                        color = text,
                                        textAlign = TextAlign.Right
                                    )
                                    Text("صفحة ${bookmark.pageNumber}", color = muted, fontSize = 10.sp, textAlign = TextAlign.Right)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showBookmarksDialog = false }) { Text("إغلاق") } },
            containerColor = surface
        )
    }

    if (showPageJumpDialog) {
        AlertDialog(
            onDismissRequest = { showPageJumpDialog = false },
            title = { Text("الانتقال إلى صفحة", color = text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = pageJumpText,
                        onValueChange = { pageJumpText = it.filter(Char::isDigit).take(3); pageJumpError = null },
                        singleLine = true,
                        label = { Text("رقم الصفحة من 1 إلى 604") }
                    )
                    pageJumpError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val requested = pageJumpText.toIntOrNull()
                    if (requested != null && requested in 1..604) {
                        selectedPage = requested
                        prefs.edit().putInt("last_read_page", selectedPage).apply()
                        pageJumpError = null
                        showPageJumpDialog = false
                    } else {
                        pageJumpError = "أدخل رقم صفحة صحيحًا من 1 إلى 604."
                    }
                }) { Text("انتقال") }
            },
            dismissButton = { TextButton(onClick = { showPageJumpDialog = false }) { Text("إلغاء") } },
            containerColor = surface
        )
    }

    if (showSurahPicker && (activePackage != null || madinahPagesInstalled)) {
        val surahEntries = (1..114).map { number ->
            number to (activePackage?.surahArabicNames?.get(number)?.takeIf(String::isNotBlank)
                ?: madinahSurahNames[number])
        }.filter { (number, name) ->
            surahSearchQuery.isBlank() || number.toString().contains(surahSearchQuery.trim()) || name.contains(surahSearchQuery.trim(), ignoreCase = true)
        }
        val highlightedSurahNumber = displayedPage.firstOrNull()?.ayah?.surahNumber ?: madinahSurahNumberForPage(selectedPage)
        AlertDialog(
            onDismissRequest = { showSurahPicker = false },
            title = { Text("اختيار السورة", color = text) },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = surahSearchQuery,
                            onValueChange = { surahSearchQuery = it.take(40) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("ابحث باسم السورة أو رقمها") },
                            trailingIcon = { AzkarSemanticIcon(AzkarIconTokens.ACTION_SEARCH, iconStyle, "بحث عن سورة", tint = accent) }
                        )
                    }
                    item {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                                .background(accent.copy(alpha = 0.12f)).padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("رقم السورة", color = accent, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(0.22f), textAlign = TextAlign.Center)
                            Text("اسم السورة", color = accent, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(0.53f), textAlign = TextAlign.Center)
                            Text("رقم الصفحة", color = accent, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(0.25f), textAlign = TextAlign.Center)
                        }
                    }
                    items(surahEntries, key = { it.first }) { (number, name) ->
                        val destinationPage = activePackage?.ayahs
                            ?.firstOrNull { it.surahNumber == number }
                            ?.pageNumber ?: madinahSurahStartPages[number - 1]
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                                .background(if (number == highlightedSurahNumber) accent.copy(alpha = 0.16f) else Color.Transparent)
                                .clickable {
                                    val pageAvailable = activePackage?.page(destinationPage)?.isNotEmpty() == true || madinahPagesInstalled
                                    if (destinationPage in 1..604 && pageAvailable) {
                                        selectedPage = destinationPage
                                        prefs.edit().putInt("last_read_page", destinationPage).apply()
                                        showSurahPicker = false
                                    } else {
                                        Toast.makeText(context, "صفحات موضع السورة غير مثبتة بعد.", Toast.LENGTH_LONG).show()
                                    }
                                }.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (number == highlightedSurahNumber) "✓ $number" else number.toString(), color = if (number == highlightedSurahNumber) accent else muted, fontSize = 11.sp, fontWeight = if (number == highlightedSurahNumber) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.weight(0.22f), textAlign = TextAlign.Center)
                            Text(name, color = if (number == highlightedSurahNumber) accent else text, fontSize = 12.sp, fontWeight = if (number == highlightedSurahNumber) FontWeight.Bold else FontWeight.Medium, modifier = Modifier.weight(0.53f), textAlign = TextAlign.Center)
                            Text(destinationPage.toString(), color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.25f), textAlign = TextAlign.Center)
                        }
                        HorizontalDivider(color = accent.copy(alpha = 0.10f))
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showSurahPicker = false; surahSearchQuery = "" }) { Text("إغلاق") } },
            containerColor = surface
        )
    }

    if (showJuzPicker && (activePackage != null || madinahPagesInstalled)) {
        AlertDialog(
            onDismissRequest = { showJuzPicker = false },
            title = { Text("اختيار الجزء", color = text) },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items((1..30).toList(), key = { it }) { number ->
                        val destinationPage = madinahJuzStartPages[number - 1]
                        Column(Modifier.fillMaxWidth()) {
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp))
                                    .background(accent.copy(alpha = 0.07f)).padding(start = 6.dp, end = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = { expandedJuzNumber = if (expandedJuzNumber == number) 0 else number },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("الجزء $number — اضغط لعرض الحزبين", color = text, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Right)
                                }
                                IconButton(onClick = {
                                    expandedJuzNumber = if (expandedJuzNumber == number) 0 else number
                                }) {
                                    Text(if (expandedJuzNumber == number) "⌃" else "⌄", color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (expandedJuzNumber == number) {
                                TextButton(
                                    onClick = {
                                        val pageAvailable = activePackage?.page(destinationPage)?.isNotEmpty() == true || madinahPagesInstalled
                                        if (pageAvailable) {
                                            selectedPage = destinationPage
                                            prefs.edit().putInt("last_read_page", selectedPage).apply()
                                            showJuzPicker = false
                                        } else Toast.makeText(context, "صفحات هذا الجزء غير مثبتة بعد.", Toast.LENGTH_LONG).show()
                                    },
                                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp)
                                ) { Text("فتح بداية الجزء $number", color = accent) }
                                (1..2).forEach { half ->
                                    val hizbNumber = (number - 1) * 2 + half
                                    val firstQuarter = (hizbNumber - 1) * 4 + 1
                                    val hizbPage = activePackage?.ayahs
                                        ?.firstOrNull { it.hizbQuarter in firstQuarter..(firstQuarter + 3) }?.pageNumber
                                    Card(
                                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 2.dp, bottom = 2.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(containerColor = if (isDarkAppearance) Color(0xFF15241F) else Color(0xFFFAF7EE)),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .35f)),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                                    ) {
                                    Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp)) {
                                        TextButton(
                                            onClick = {
                                                if (hizbPage != null) {
                                                    selectedPage = hizbPage
                                                    prefs.edit().putInt("last_read_page", hizbPage).apply()
                                                    showJuzPicker = false
                                                } else {
                                                    Toast.makeText(context, "ثبّت حزمة النص القرآني لإظهار صفحة بداية الحزب بدقة.", Toast.LENGTH_LONG).show()
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                "الحزب $hizbNumber" + (hizbPage?.let { " — صفحة $it" } ?: ""),
                                                color = accent, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Right
                                            )
                                        }
                                    }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showJuzPicker = false }) { Text("إغلاق") } },
            containerColor = surface
        )
    }

    if (showReaderAppearance) {
        AlertDialog(
            onDismissRequest = { showReaderAppearance = false },
            title = { Text("مظهر القراءة والخط", color = text) },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("عارض المصحف", color = accent, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { quranContentMode = "pages"; prefs.edit().putString("quran_reader_content_mode", "pages").apply() },
                            enabled = quranContentMode != "pages",
                            modifier = Modifier.weight(1f)
                        ) { Text("صفحات المصحف") }
                        OutlinedButton(
                            onClick = { quranContentMode = "text"; prefs.edit().putString("quran_reader_content_mode", "text").apply() },
                            enabled = quranContentMode != "text",
                            modifier = Modifier.weight(1f)
                        ) { Text("بطاقات الآيات") }
                    }
                    Text(if (quranContentMode == "pages") "يعرض صفحات المصحف الأصلية، ويظل على الصفحة الحالية أثناء تجهيز الصفحة التالية." else "يعرض بطاقات الآيات النصية فقط، دون تبديل تلقائي إلى صفحات المصحف.", color = muted, fontSize = 10.sp, lineHeight = 15.sp)
                    HorizontalDivider(color = accent.copy(alpha = .18f))
                    Text("حجم الكلمات: ${(draftReaderFontScale * 100).toInt()}%", color = accent, fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = draftReaderFontScale,
                        onValueChange = { draftReaderFontScale = it },
                        valueRange = 0.8f..2f
                    )
                    Text("تباعد السطور: ${"%.2f".format(draftReaderLineSpacing)}", color = accent, fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = draftReaderLineSpacing,
                        onValueChange = { draftReaderLineSpacing = it },
                        valueRange = 0.85f..1.6f
                    )
                    Text("يتحكم التكبير في حجم الكلمات وإعادة توزيع السطور، لا في تكبير صورة الصفحة كلها.", color = muted, fontSize = 11.sp, lineHeight = 16.sp)

                    HorizontalDivider(color = accent.copy(alpha = .18f))
                    Text("لون رقم الآية والميدالية", color = accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("اختر لونًا واضحًا يظهر فوق خلفية الصفحة، ويُطبّق على أرقام الآيات وعلاماتها.", color = muted, fontSize = 10.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        ayahMarkerColors.forEachIndexed { index, item ->
                            Box(
                                Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(9.dp))
                                    .background(item.value)
                                    .border(if (ayahMarkerColorIndex == index) 3.dp else 1.dp, if (ayahMarkerColorIndex == index) text else item.value, RoundedCornerShape(9.dp))
                                    .clickable {
                                        ayahMarkerColorIndex = index
                                        prefs.edit().putInt("ayah_marker_color", index).apply()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (ayahMarkerColorIndex == index) Text("✓", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text(ayahMarkerColors[ayahMarkerColorIndex].label, color = text, fontSize = 10.sp)
                    HorizontalDivider(color = accent.copy(alpha = .18f))
                    Text("لون تمييز الآيات المختارة", color = accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("لون مؤقت يظهر أثناء اختيار عدة آيات، ويعود المصحف لطبيعته بعد المشاركة أو الإلغاء.", color = muted, fontSize = 10.sp, lineHeight = 15.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        ayahSelectionColors.forEachIndexed { index, item ->
                            Box(
                                Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(9.dp))
                                    .background(item.value)
                                    .border(if (ayahSelectionColorIndex == index) 3.dp else 1.dp, if (ayahSelectionColorIndex == index) text else item.value, RoundedCornerShape(9.dp))
                                    .clickable {
                                        ayahSelectionColorIndex = index
                                        prefs.edit().putInt("ayah_selection_color", index).apply()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (ayahSelectionColorIndex == index) Text("✓", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text("اللون الحالي: " + ayahSelectionColors[ayahSelectionColorIndex].label, color = text, fontSize = 10.sp)
                    HorizontalDivider(color = accent.copy(alpha = .18f))
                    Text("إعدادات المصحف الأخرى", color = accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    OutlinedButton(
                        onClick = {
                            readerFontScale = draftReaderFontScale.coerceIn(0.8f, 2f)
                            readerLineSpacing = draftReaderLineSpacing.coerceIn(0.85f, 1.6f)
                            prefs.edit()
                                .putFloat("reader_font_scale", readerFontScale)
                                .putFloat("reader_line_spacing", readerLineSpacing)
                                .apply()
                            showReaderAppearance = false
                            syncFrameDraftsFromSaved()
                            showOrnamentalFrameSettings = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("هوية الصفحة والزخارف") }
                    OutlinedButton(
                        onClick = {
                            readerFontScale = draftReaderFontScale.coerceIn(0.8f, 2f)
                            readerLineSpacing = draftReaderLineSpacing.coerceIn(0.85f, 1.6f)
                            prefs.edit().putFloat("reader_font_scale", readerFontScale)
                                .putFloat("reader_line_spacing", readerLineSpacing).apply()
                            showReaderAppearance = false
                            showColorOptions = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("ألوان الكلمات الصعبة") }
                    OutlinedButton(
                        onClick = {
                            readerFontScale = draftReaderFontScale.coerceIn(0.8f, 2f)
                            readerLineSpacing = draftReaderLineSpacing.coerceIn(0.85f, 1.6f)
                            prefs.edit().putFloat("reader_font_scale", readerFontScale)
                                .putFloat("reader_line_spacing", readerLineSpacing).apply()
                            showReaderAppearance = false
                            activeTafsirId = selectedTafsirId
                            showTafsirChoices = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("اختيار التفسير") }
                    OutlinedButton(
                        onClick = {
                            readerFontScale = draftReaderFontScale.coerceIn(0.8f, 2f)
                            readerLineSpacing = draftReaderLineSpacing.coerceIn(0.85f, 1.6f)
                            prefs.edit().putFloat("reader_font_scale", readerFontScale)
                                .putFloat("reader_line_spacing", readerLineSpacing).apply()
                            showReaderAppearance = false
                            downloadCenterInitialCategory = "all"
                            showDownloadCenter = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("مركز تنزيلات المصحف") }
                    OutlinedButton(
                        onClick = {
                            readerFontScale = draftReaderFontScale.coerceIn(0.8f, 2f)
                            readerLineSpacing = draftReaderLineSpacing.coerceIn(0.85f, 1.6f)
                            prefs.edit().putFloat("reader_font_scale", readerFontScale)
                                .putFloat("reader_line_spacing", readerLineSpacing).apply()
                            showReaderAppearance = false
                            showReciterPicker = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("القارئ والتلاوة") }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    readerFontScale = draftReaderFontScale.coerceIn(0.8f, 2f)
                    readerLineSpacing = draftReaderLineSpacing.coerceIn(0.85f, 1.6f)
                    prefs.edit()
                        .putFloat("reader_font_scale", readerFontScale)
                        .putFloat("reader_line_spacing", readerLineSpacing)
                        .apply()
                    showReaderAppearance = false
                }) { Text("تطبيق") }
            },
            dismissButton = {
                TextButton(onClick = { showReaderAppearance = false }) { Text("إلغاء") }
            },
            containerColor = surface
        )
    }

    if (showColorOptions) {
        AlertDialog(
            onDismissRequest = { showColorOptions = false },
            title = { Text("لون الكلمات الصعبة", color = text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("اختار لونًا واضحًا ومريحًا. اللون طبقة عرض فقط ولا يغيّر نص القرآن.", color = muted, fontSize = 12.sp)
                    if (activeWordMeanings.isEmpty()) {
                        Text("لا توجد حزمة معاني كلمات مثبتة بعد؛ لذلك لن تظهر ألوان على الآيات حتى يتم ربط البيانات بالعارض. لا نلوّن كلمات بالتخمين.", color = muted, fontSize = 11.sp, lineHeight = 16.sp)
                        Button(
                            onClick = {
                                showColorOptions = false
                                downloadCenterInitialCategory = "word_meanings"
                                showDownloadCenter = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("تنزيل وتفعيل معاني الكلمات داخل المصحف")
                        }
                        TextButton(onClick = {
                            uriHandler.openUri("https://api.quranpedia.net/dumps?lang=ar")
                        }) { Text("عرض المصدر الرسمي والترخيص والإصدار") }
                    }
                    difficultWordColors.forEachIndexed { index, item ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .background(surface).clickable {
                                    highlightColorIndex = index
                                    prefs.edit().putInt("difficult_word_color", index).apply()
                                    onDifficultWordColorIndexChange(index)
                                }.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(item.value).border(1.dp, accent.copy(alpha = .4f), RoundedCornerShape(8.dp)))
                            Spacer(Modifier.width(10.dp))
                            Text(item.label, color = text, modifier = Modifier.weight(1f))
                            RadioButton(selected = highlightColorIndex == index, onClick = {
                                highlightColorIndex = index
                                prefs.edit().putInt("difficult_word_color", index).apply()
                                onDifficultWordColorIndexChange(index)
                            })
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showColorOptions = false }) { Text("تم") } },
            containerColor = surface
        )
    }

    if (!studyPaneAvailable) studyTarget?.let { payload ->
        AlertDialog(
            onDismissRequest = { studyTarget = null },
            title = {
                Column {
                    Text("نافذة دراسة الآية", color = text, fontWeight = FontWeight.Bold)
                    Text("${payload.surahArabicName} • الآية ${payload.ayahNumber} • الصفحة ${studyPageNumber}", color = muted, fontSize = 11.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        studyAyahText,
                        color = text,
                        fontSize = (AzkarVisualTokens.QURAN_FONT_SIZE_SP * readerFontScale).sp,
                        lineHeight = AzkarVisualTokens.QURAN_LINE_HEIGHT_SP.sp * readerLineSpacing.coerceIn(0.85f, 1.6f),
                        textAlign = TextAlign.Center,
                        style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = studyContentSection == "meanings",
                            onClick = { studyContentSection = "meanings" },
                            label = { Text("معاني الكلمات") }
                        )
                        FilterChip(
                            selected = studyContentSection == "tafsir",
                            onClick = { activeTafsirId = selectedTafsirId; studyContentSection = "tafsir" },
                            label = { Text("التفسير") }
                            )
                            FilterChip(
                                selected = studyContentSection == "translation",
                                onClick = { studyContentSection = "translation" },
                                label = { Text("الترجمة") }
                        )
                    }
                    if (studyContentSection == "tafsir") {
                        TafsirEditionSelector(
                            selectedId = activeTafsirId,
                            onSelect = { activeTafsirId = it },
                            accent = accent,
                            text = text
                        )
                    }
                    val offlineCommentary = rememberOfflineTafsirCommentary(
                                store = tafsirOfflineStore,
                                packageId = activeTafsirPackageId,
                                surahNumber = payload.surahNumber,
                                ayahNumber = payload.ayahNumber
                            )
                    if (studyContentSection == "translation") {
                        QuranTranslationStudyCard(payload, surface, text, accent, muted)
                    } else if (studyContentSection == "tafsir" && !offlineCommentary.isNullOrBlank()) {
                        OfflineTafsirContent(offlineCommentary, tafsirDisplayName(activeTafsirId), surface, text, accent, muted)
                    } else {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = if (isDarkAppearance) Color(0xFF102F29) else Color(0xFFF2F7F3)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC5A45D).copy(alpha = .72f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("التفسير • ${payload.surahArabicName} — الآية ${payload.ayahNumber}", color = Color(0xFFD1AE63), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                QuranpediaAyahContent(
                                    surahNumber = payload.surahNumber,
                                    ayahNumber = payload.ayahNumber,
                                    section = studyContentSection,
                                    bookId = if (studyContentSection == "tafsir") tafsirBookId(activeTafsirId) else null,
                                    height = 340.dp
                                )
                                Text(
                                    if (studyContentSection == "tafsir" && offlineTafsirCoverage > 0) "التغطية المحلية: $offlineTafsirCoverage من 6236 آية؛ الآية غير المتاحة محليًا تُعرض من المصدر المباشر."
                                            else if (studyContentSection == "tafsir") "لا توجد نسخة محلية مثبتة لهذا التفسير؛ يعرض المصدر المباشر عند توفر الإنترنت."
                                    else "يحتاج عرض المحتوى المباشر إلى الاتصال بالإنترنت.",
                                    color = muted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                    if (studyWordMeanings.isNotEmpty()) {
                        HorizontalDivider(color = accent.copy(alpha = .25f))
                        Text("المعاني المثبتة محليًا", color = accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        studyWordMeanings.take(8).forEach { word ->
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(word.exactWord, color = accent, fontWeight = FontWeight.SemiBold)
                                Text(word.meaningArabic, color = text, fontSize = 12.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val existing = reflectionRepository.forAyah(payload.surahNumber, payload.ayahNumber).firstOrNull()
                    reflectionTarget = payload
                    reflectionEditing = existing
                    reflectionText = existing?.text.orEmpty()
                    reflectionError = null
                    studyTarget = null
                    showReflectionEditor = true
                }) { Text("إضافة خاطرة شخصية") }
            },
            dismissButton = {
                TextButton(onClick = { studyTarget = null }) { Text("إغلاق") }
            },
            containerColor = surface
        )
    }

    selectedMeaning?.let { meaning ->
        AlertDialog(
            onDismissRequest = { selectedMeaning = null },
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("معنى الكلمة", color = accent, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("من مفردات الآية", color = muted, fontSize = 10.sp)
                }
            },
            text = {
                Card(
                    modifier = Modifier.widthIn(max = 360.dp).wrapContentWidth(Alignment.CenterHorizontally),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isDarkAppearance) Color(0xFF102F29) else Color(0xFFF2F7F3)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC5A45D).copy(alpha = .72f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                ) {
                    Column(
                        Modifier.wrapContentWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFD8BD7A).copy(alpha = if (isDarkAppearance) .18f else .25f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD8BD7A).copy(alpha = .7f))
                        ) {
                            Column(Modifier.wrapContentWidth().padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text("الكلمة", color = Color(0xFFD8BD7A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    meaning.exactWord,
                                    color = if (isDarkAppearance) Color(0xFFF2D99A) else Color(0xFF79551A),
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.width(3.dp).height(42.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF5FAE91)))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("المعنى", color = Color(0xFF65B99A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    meaning.meaningArabic,
                                    color = if (isDarkAppearance) Color(0xFFE7F1EC) else Color(0xFF24483D),
                                    fontSize = 17.sp,
                                    lineHeight = 27.sp,
                                    style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selectedMeaning = null }) { Text("إغلاق", color = accent) } },
            containerColor = surface,
            shape = RoundedCornerShape(24.dp)
        )
    }

    selectedWordMenu?.let { meaning ->
        AlertDialog(
            onDismissRequest = { selectedWordMenu = null },
            title = { Text("خيارات الكلمة", color = text) },
            text = { Text(meaning.exactWord, color = accent, fontSize = 20.sp) },
            confirmButton = {
                Column(horizontalAlignment = Alignment.End) {
                    TextButton(onClick = {
                        selectedMeaning = meaning
                        selectedWordMenu = null
                    }) { Text("معنى الكلمة") }
                    TextButton(onClick = {
                        tafsirTargetWord = meaning
                        selectedWordMenu = null
                        activeTafsirId = selectedTafsirId
                        showTafsirChoices = true
                    }) { Text("التفسير") }
                    TextButton(onClick = {
                        readAloudTargetWord = meaning
                        selectedWordMenu = null
                        showReadAloudNotice = true
                    }) { Text("استمع للكلمة") }
                }
            },
            dismissButton = { TextButton(onClick = { selectedWordMenu = null }) { Text("إلغاء") } },
            containerColor = surface
        )
    }

    if (showTafsirChoices) {
        AlertDialog(
            onDismissRequest = { showTafsirChoices = false },
            title = { Text("اختيار التفسير", color = text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    tafsirTargetWord?.let { Text("الكلمة: ${it.exactWord}", color = accent, fontWeight = FontWeight.Bold) }
                    Text("التفسير الافتراضي المحفوظ: ${tafsirDisplayName(selectedTafsirId)}", color = muted, fontSize = 10.sp)
                    Text("التفسير المعروض الآن: ${tafsirDisplayName(activeTafsirId)}", color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    TafsirEditionSelector(
                        selectedId = activeTafsirId,
                        onSelect = { activeTafsirId = it },
                        accent = accent,
                        text = text
                    )
                    tafsirTargetWord?.let { target ->
                        TextButton(onClick = {
                            val key = target.surahNumber to target.ayahNumber
                            val display = displayedPage.firstOrNull { it.ayah.surahNumber == key.first && it.ayah.ayahNumber == key.second }
                            val payload = displayedSharePayloads[key]
                            if (display != null && payload != null) {
                                studyTarget = payload
                                studyAyahText = display.ayah.text
                                studyPageNumber = display.ayah.pageNumber
                                studyWordMeanings = activeWordMeanings[key]?.words.orEmpty()
                                studyContentSection = "tafsir"
                                showTafsirChoices = false
                                tafsirTargetWord = null
                            } else {
                                uriHandler.openUri("https://quranpedia.net/embed?surah=${target.surahNumber}&ayah=${target.ayahNumber}&type=tafsir&book=${tafsirBookId(activeTafsirId)}&lock=1")
                            }
                        }) { Text("عرض التفسير داخل المصحف") }
                    }
                    Text(
                        "يمكن تنزيل التفسير الميسر والسعدي والطبري والبغوي وابن كثير وتثبيتها داخل التطبيق. يتحقق التطبيق من بصمة كل حزمة وترخيصها وتغطية الآيات قبل اعتمادها، ثم تصبح متاحة دون إنترنت.",
                        color = muted,
                        fontSize = 11.sp,
                        lineHeight = 17.sp
                    )
                    Text(
                        if (offlineTafsirCoverage > 0) "الطبعة المختارة مثبتة محليًا: $offlineTafsirCoverage من 6,236 آية."
                        else "الطبعة المختارة غير مثبتة بعد؛ افتح مركز التنزيلات للوصول إلى الحزم المتاحة.",
                        color = if (offlineTafsirCoverage > 0) accent else muted,
                        fontSize = 10.sp
                    )
                    Button(
                        onClick = {
                            showTafsirChoices = false
                            downloadCenterInitialCategory = "tafsir"
                            showDownloadCenter = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Text("فتح مركز تنزيل وتثبيت الحزم المتاحة")
                    }
                    TextButton(onClick = {
                        uriHandler.openUri("https://api.quranpedia.net/dumps?lang=ar")
                    }) { Text("عرض مكتبة التفاسير الكاملة ومصادرها") }
                }
            },
            confirmButton = { TextButton(onClick = { showTafsirChoices = false; tafsirTargetWord = null }) { Text("إغلاق") } },
            containerColor = surface
        )
    }

    if (showReadAloudNotice) {
        AlertDialog(
            onDismissRequest = { showReadAloudNotice = false },
            title = { Text("اقرأها", color = text) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                readAloudTargetWord?.let { Text(it.exactWord, color = accent, fontSize = 20.sp) }
                Text("استمع إلى الآية كاملة بصوت القارئ المختار. يبدأ التسجيل من موضع الآية عند توفر توقيتاتها.", color = muted)
                TextButton(onClick = {
                    val target = readAloudTargetWord?.let { it.surahNumber to it.ayahNumber }
                    if (target != null) selectedRecitationAyah = target
                    showReadAloudNotice = false
                    playCurrentRecitationAyah(target)
                }, enabled = selectedRecitation != null) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Text("تشغيل الآية بالقارئ المختار")
                }
            } },
            confirmButton = { TextButton(onClick = { showReadAloudNotice = false; readAloudTargetWord = null }) { Text("إغلاق") } },
            containerColor = surface
        )
    }

    selectedAyahMenu?.let { payload ->
        AlertDialog(
            onDismissRequest = { selectedAyahMenu = null },
            title = {
                Card(
                    modifier = Modifier.fillMaxWidth().quran3dLayer(quran3dDepth, quran3dCardsEnabled),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isDarkAppearance) Color(0xFF17372F) else Color(0xFFFFFEFA)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC6A45D)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("خيارات الآية", color = accent, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("سورة ${payload.surahArabicName} • الآية ${payload.ayahNumber}", color = text, fontSize = 12.sp)
                    }
                }
            },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 340.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Card(
                        modifier = Modifier.fillMaxWidth().quran3dLayer(quran3dDepth, quran3dCardsEnabled),
                        shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .45f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                    ) {
                        TextButton(
                            modifier = Modifier.fillMaxWidth(),
                            enabled = activePackage?.ayahs?.any { it.surahNumber > payload.surahNumber || (it.surahNumber == payload.surahNumber && it.ayahNumber > payload.ayahNumber) } == true && selectedAyahKeys.size < 30,
                            onClick = {
                                val next = activePackage?.let { pkg ->
                                    pkg.ayahs.firstOrNull { it.surahNumber > payload.surahNumber || (it.surahNumber == payload.surahNumber && it.ayahNumber > payload.ayahNumber) }
                                }
                                if (next != null) {
                                    selectedAyahKeys = selectedAyahKeys + (payload.surahNumber to payload.ayahNumber) + (next.surahNumber to next.ayahNumber)
                                    isAyahSelectionMode = true
                                    readerChromeVisible = true
                                }
                                selectedAyahMenu = null
                            }
                        ) { Text("إضافة الآية التالية", color = text, fontWeight = FontWeight.Bold) }
                    }
                    Text("يمكن تكرار الإضافة لإلحاق الآيات التالية بالترتيب.", color = muted, fontSize = 10.sp)
                    Card(
                        modifier = Modifier.fillMaxWidth().quran3dLayer(quran3dDepth, quran3dCardsEnabled),
                        shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .45f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                    ) {
                        TextButton(modifier = Modifier.fillMaxWidth(), onClick = {
                            selectedPayload = payload
                            selectedPayloads = emptyList()
                            shareAsImage = true
                            selectedAyahMenu = null
                            showTemplates = true
                        }) { AzkarSemanticIcon(AzkarIconTokens.ACTION_SHARE, iconStyle, "مشاركة", tint = accent); Spacer(Modifier.width(8.dp)); Text("مشاركة", color = text, fontWeight = FontWeight.Bold) }
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth().quran3dLayer(quran3dDepth, quran3dCardsEnabled),
                        shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .45f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                    ) {
                        TextButton(modifier = Modifier.fillMaxWidth(), enabled = selectedRecitation != null && quranMediaPlayerEnabled, onClick = {
                            selectedRecitationAyah = payload.surahNumber to payload.ayahNumber
                            showQuranMediaPlayer = true
                            selectedAyahMenu = null
                            playCurrentRecitationAyah(payload.surahNumber to payload.ayahNumber)
                        }) { Icon(Icons.Default.PlayArrow, contentDescription = null, tint = accent); Spacer(Modifier.width(8.dp)); Text("استماع", color = text, fontWeight = FontWeight.Bold) }
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth().quran3dLayer(quran3dDepth, quran3dCardsEnabled),
                        shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .45f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                    ) {
                        TextButton(modifier = Modifier.fillMaxWidth(), onClick = {
                            val existing = reflectionRepository.forAyah(payload.surahNumber, payload.ayahNumber).firstOrNull()
                            reflectionTarget = payload
                            reflectionEditing = existing
                            reflectionText = existing?.text.orEmpty()
                            reflectionError = null
                            selectedAyahMenu = null
                            showReflectionEditor = true
                        }) { Icon(Icons.Default.Book, contentDescription = null, tint = accent); Spacer(Modifier.width(8.dp)); Text("ملاحظة", color = text, fontWeight = FontWeight.Bold) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selectedAyahMenu = null }) { Text("إغلاق") } },
            containerColor = surface
        )
    }

    if (showTextShareOptions && (textShareTarget != null || textShareTargets.isNotEmpty())) {
        val targets = if (textShareTargets.isNotEmpty()) textShareTargets else listOfNotNull(textShareTarget)
        AlertDialog(
            onDismissRequest = {
                showTextShareOptions = false
                textShareTarget = null
                textShareTargets = emptyList()
            },
            title = { Text(if (targets.size == 1) "خيارات مشاركة النص" else "خيارات مشاركة ${targets.size} آيات", color = text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (targets.size == 1) "${targets.first().surahArabicName} • الآية ${targets.first().ayahNumber}" else "سيتم إرفاق المحتوى المتاح لكل آية على حدة.", color = accent, fontWeight = FontWeight.Bold)
                    Text("حدد المحتوى الذي تريد إرفاقه مع نص الآيات.", color = muted, fontSize = 11.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includeShareTranslation, onCheckedChange = {
                            includeShareTranslation = it
                            prefs.edit().putBoolean("share_include_translation", it).apply()
                        })
                        Text("الترجمة المتاحة", color = text, fontSize = 11.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includeShareTafsir, onCheckedChange = {
                            includeShareTafsir = it
                            prefs.edit().putBoolean("share_include_tafsir", it).apply()
                        })
                        Text("التفسير المحلي المختار", color = text, fontSize = 11.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includeShareMeanings, onCheckedChange = {
                            includeShareMeanings = it
                            prefs.edit().putBoolean("share_include_meanings", it).apply()
                        })
                        Text("معاني الكلمات المتاحة", color = text, fontSize = 11.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includeShareSources, onCheckedChange = { includeShareSources = it; prefs.edit().putBoolean("share_include_sources", it).apply() })
                        Text("إرفاق المصادر والتراخيص", color = text, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showTextShareOptions = false
                    packageIoScope.launch {
                        runCatching {
                            val tafsirManifest = if (includeShareTafsir) withContext(Dispatchers.IO) {
                                tafsirOfflineStore.installedManifest(selectedTafsirPackageId)
                            } else null
                            if (includeShareTafsir && tafsirManifest == null) {
                                error("التفسير المختار غير مثبت. ثبّته أولًا أو أوقف خيار إرفاق التفسير.")
                            }
                            val tafsirByAyah = if (includeShareTafsir) withContext(Dispatchers.IO) {
                                targets.associateWith { target ->
                                    tafsirOfflineStore.commentaryFor(selectedTafsirPackageId, target.surahNumber, target.ayahNumber)
                                }
                            } else emptyMap()
                            val prepared = targets.map { target ->
                                val tafsirText = tafsirByAyah[target]
                                if (includeShareTafsir && tafsirText == null) {
                                    error("التفسير المحلي غير متاح للآية ${target.surahArabicName} ${target.ayahNumber}.")
                                }
                                val meanings = if (includeShareMeanings) activeWordMeanings[target.surahNumber to target.ayahNumber]?.words.orEmpty() else emptyList()
                                val sources = meanings.map { meaning ->
                                    "${meaning.sourceName} • ${meaning.edition} • ${meaning.sourceUrl} • ${meaning.licenseName} • ${meaning.licenseUrl}"
                                }.distinct()
                                target.copy(
                                    translation = if (includeShareTranslation) target.translation else null,
                                    tafsir = tafsirText?.let { value ->
                                        tafsirManifest?.let { manifest -> shareTafsirAttribution(value, manifest, target.surahNumber, target.ayahNumber) }
                                    },
                                    wordMeanings = meanings.takeIf { it.isNotEmpty() }?.joinToString("\n") { "${it.exactWord}: ${it.meaningArabic}" },
                                    wordMeaningsSource = sources.takeIf { it.isNotEmpty() }?.joinToString("\n")
                                )
                            }
                            prepared.joinToString("\n\n━━━━━━━━━━━━\n\n") { item ->
                                buildString {
                                    append("{").append(item.exactArabicText).append("} [").append(item.surahArabicName).append(" : ").append(item.ayahNumber).append("]")
                                    item.translation?.let { append("\n\nالترجمة:\n").append(it.text).append("\n").append(it.translatorOrPublisher).append(" • ").append(it.edition); if (includeShareSources) append("\n").append(it.sourceUrl).append(" • ").append(it.licenseName).append(" • ").append(it.licenseUrl) }
                                    item.tafsir?.let { append("\n\nالتفسير:\n").append(it.text).append("\n").append(it.authorOrPublisher).append(" • ").append(it.edition); if (includeShareSources) append("\n").append(it.sourceUrl).append(" • ").append(it.licenseName).append(" • ").append(it.licenseUrl) }
                                    item.wordMeanings?.let { append("\n\nمعاني الكلمات:\n").append(it) }
                                    if (includeShareSources) item.wordMeaningsSource?.let { append("\nمصادر المعاني:\n").append(it) }
                                    if (includeShareSources) {
                                        append("\n\nمصدر النص: ").append(item.quranTextSourceName).append(" • ").append(item.quranTextSourceUrl)
                                        append("\nترخيص النص: ").append(item.quranTextLicenseName).append(" • ").append(item.quranTextLicenseUrl)
                                    }
                                }
                            }
                        }.onSuccess { body ->
                            val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_TEXT, body)
                            }
                            context.startActivity(android.content.Intent.createChooser(send, if (targets.size == 1) "مشاركة نص الآية ومرفقاته" else "مشاركة نص الآيات ومرفقاتها"))
                            textShareTarget = null
                            textShareTargets = emptyList()
                        }.onFailure { error ->
                            Toast.makeText(context, error.message ?: "تعذرت مشاركة الآيات.", Toast.LENGTH_LONG).show()
                            showTextShareOptions = true
                        }
                    }
                }) { Text("مشاركة") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showTextShareOptions = false
                    textShareTarget = null
                    textShareTargets = emptyList()
                }) { Text("إلغاء") }
            },
            containerColor = surface
        )
    }

    if (showReflectionEditor && reflectionTarget != null) {
        val target = reflectionTarget!!
        AlertDialog(
            onDismissRequest = { showReflectionEditor = false },
            title = { Text("خواطري حول الآية", color = text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${target.surahArabicName} • الآية ${target.ayahNumber}", color = accent, fontWeight = FontWeight.Bold)
                    Text("هذه مساحة شخصية للتأمل، ولا تُعد تفسيرًا أو نقلًا عن مصدر شرعي.", color = muted, fontSize = 11.sp)
                    OutlinedTextField(
                        value = reflectionText,
                        onValueChange = { value ->
                            if (value.length <= QuranAyahReflection.MAX_TEXT_LENGTH) reflectionText = value
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        maxLines = 8,
                        label = { Text("اكتب خاطرتك") },
                        supportingText = { Text("${reflectionText.length}/${QuranAyahReflection.MAX_TEXT_LENGTH}") }
                    )
                    reflectionError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val content = reflectionText.trim()
                    if (content.isBlank()) {
                        reflectionError = "اكتب الملاحظة أولًا."
                    } else {
                        runCatching {
                            val previous = reflectionEditing
                            reflectionRepository.save(
                                QuranAyahReflection(
                                    id = previous?.id ?: java.util.UUID.randomUUID().toString(),
                                    surahNumber = target.surahNumber,
                                    ayahNumber = target.ayahNumber,
                                    text = content,
                                    createdAtEpochMillis = previous?.createdAtEpochMillis ?: System.currentTimeMillis(),
                                    updatedAtEpochMillis = System.currentTimeMillis()
                                )
                            )
                        }.onSuccess {
                            showReflectionEditor = false
                            reflectionTarget = null
                            reflectionEditing = null
                            reflectionText = ""
                            reflectionError = null
                            Toast.makeText(context, "تم حفظ خاطرتك على هذا الجهاز", Toast.LENGTH_SHORT).show()
                        }.onFailure {
                            reflectionError = it.message ?: "تعذر حفظ الخاطرة."
                        }
                    }
                }) { Text("حفظ") }
            },
            dismissButton = {
                Row {
                    if (reflectionEditing != null) {
                        TextButton(onClick = {
                            runCatching { reflectionRepository.delete(reflectionEditing!!.id) }
                                .onSuccess {
                                    showReflectionEditor = false
                                    reflectionTarget = null
                                    reflectionEditing = null
                                    reflectionText = ""
                                }
                                .onFailure { reflectionError = it.message ?: "تعذر حذف الخاطرة." }
                        }) { Text("حذف") }
                    }
                    TextButton(onClick = { showReflectionEditor = false }) { Text("إلغاء") }
                }
            },
            containerColor = surface
        )
    }

    if (showTemplates && (selectedPayload != null || selectedPayloads.isNotEmpty())) {
        val sharePreviewPayloads = if (selectedPayloads.isNotEmpty()) selectedPayloads else listOfNotNull(selectedPayload)
        AlertDialog(
            onDismissRequest = { showTemplates = false },
            title = { Text(if (selectedPayloads.isNotEmpty()) "تخصيص مشاركة الآيات (${selectedPayloads.size})" else "تخصيص مشاركة الآية", color = text) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 390.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text("ماذا تريد أن تشارك؟", color = accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    if (sharePreviewPayloads.isNotEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().heightIn(max = 116.dp).verticalScroll(rememberScrollState())
                                .background(surface, RoundedCornerShape(10.dp)).padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            sharePreviewPayloads.forEach { selected ->
                                Text(
                                    "{" + selected.exactArabicText + "} [" + selected.surahArabicName + " : " + selected.ayahNumber + "]",
                                    modifier = Modifier.fillMaxWidth(),
                                    color = text,
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 3
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = !shareAsImage, onClick = { shareAsImage = false; prefs.edit().putBoolean("share_as_image", false).apply() })
                        Text("نص", color = text, fontSize = 12.sp)
                        Spacer(Modifier.width(12.dp))
                        RadioButton(selected = shareAsImage, onClick = { shareAsImage = true; prefs.edit().putBoolean("share_as_image", true).apply() })
                        Text("صورة", color = text, fontSize = 12.sp)
                    }
                    Text("حدد المحتوى الذي تريد إرفاقه:", color = muted, fontSize = 11.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includeShareQuranText, onCheckedChange = { includeShareQuranText = it; prefs.edit().putBoolean("share_include_quran_text", it).apply() })
                        Text("النص القرآني", color = text, fontSize = 11.sp)
                    }
                    if (shareAsImage) previewImage?.let { image ->
                        Box(
                            modifier = Modifier.fillMaxWidth().heightIn(max = 210.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                image,
                                contentDescription = "معاينة تصميم صورة الآية",
                                modifier = Modifier.fillMaxWidth().heightIn(max = 210.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                        if (readySharePayloads.size > 1) {
                            Text("معاينة البطاقة الأولى من ${readySharePayloads.size} بطاقات؛ زر الحفظ ينشئ ملف ZIP يحتويها جميعًا.", color = muted, fontSize = 10.sp)
                        }
                    }
                    renderMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 10.sp) }
                    if (selectedPayloads.size > 2) {
                        Text("سيتم إنشاء بطاقة مستقلة لكل آية؛ وتبقى ترجمة كل آية وتفسيرها منسوبين إلى مصدرهما دون خلط.", color = muted, fontSize = 10.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includeShareTranslation, onCheckedChange = {
                            includeShareTranslation = it
                            prefs.edit().putBoolean("share_include_translation", it).apply()
                        })
                        Text("إرفاق الترجمة المتاحة لكل آية", color = text, fontSize = 11.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includeShareTafsir, onCheckedChange = {
                            includeShareTafsir = it
                            prefs.edit().putBoolean("share_include_tafsir", it).apply()
                        })
                        Text("إرفاق التفسير المحلي المختار مع المصدر والترخيص", color = text, fontSize = 11.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includeShareMeanings, onCheckedChange = {
                            includeShareMeanings = it
                            prefs.edit().putBoolean("share_include_meanings", it).apply()
                        })
                        Text("إرفاق معاني الكلمات المتاحة", color = text, fontSize = 11.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includeShareSources, onCheckedChange = { includeShareSources = it; prefs.edit().putBoolean("share_include_sources", it).apply() })
                        Text("إرفاق المصادر والتراخيص", color = text, fontSize = 11.sp)
                    }
                    if (shareAsImage) QuranAyahShareTemplate.values().forEach { template ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                                .background(if (selectedTemplate == template) accent.copy(alpha = .12f) else surface)
                                 .clickable { selectedTemplate = template; prefs.edit().putString("share_template", template.name).apply() }.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selectedTemplate == template, onClick = { selectedTemplate = template; prefs.edit().putString("share_template", template.name).apply() })
                            Column(Modifier.weight(1f)) {
                                Text(template.arabicName, color = text)
                                Text(template.aspectRatio, color = muted, fontSize = 10.sp)
                            }
                        }
                    }
                    if (shareAsImage) {
                        Text("الخلفية", color = accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            listOf("الافتراضية", "زمردية", "ليلية", "فاتحة").forEachIndexed { index, label ->
                                FilterChip(selected = shareBackgroundIndex == index, onClick = { shareBackgroundIndex = index; prefs.edit().putInt("share_background_index", index).apply(); shareCustomizationRevision++ }, label = { Text(label, fontSize = 9.sp) })
                            }
                        }
                        Text("حجم الخط · ${"%.2f".format(shareFontScale)}×", color = text, fontSize = 10.sp)
                        Slider(value = shareFontScale, onValueChange = { shareFontScale = it }, onValueChangeFinished = { prefs.edit().putFloat("share_font_scale", shareFontScale).apply(); shareCustomizationRevision++ }, valueRange = 0.75f..1.4f)
                        Text("سُمك الإطار · ${"%.2f".format(shareFrameThickness)}×", color = text, fontSize = 10.sp)
                        Slider(value = shareFrameThickness, onValueChange = { shareFrameThickness = it }, onValueChangeFinished = { prefs.edit().putFloat("share_frame_thickness", shareFrameThickness).apply(); shareCustomizationRevision++ }, valueRange = 0.5f..2f)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = shareOrnamentEnabled, onCheckedChange = { shareOrnamentEnabled = it; prefs.edit().putBoolean("share_ornament_enabled", it).apply(); shareCustomizationRevision++ })
                            Text("إظهار الزخرفة العلوية", color = text, fontSize = 10.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = {
                    val prepared = readySharePayloads
                    if (prepared.isNotEmpty()) {
                        packageIoScope.launch {
                            runCatching {
                                if (!shareAsImage) {
                                    val body = prepared.joinToString("\n\n━━━━━━━━━━━━\n\n") { item ->
                                        buildString {
                                            if (includeShareQuranText && item.exactArabicText.isNotBlank()) {
                                                append("{").append(item.exactArabicText).append("} ")
                                            }
                                            append("[").append(item.surahArabicName).append(" : ").append(item.ayahNumber).append("]")
                                            item.translation?.let { append("\n\nالترجمة:\n").append(it.text).append("\n").append(it.translatorOrPublisher).append(" • ").append(it.edition); if (includeShareSources) append("\n").append(it.sourceUrl).append(" • ").append(it.licenseName).append(" • ").append(it.licenseUrl) }
                                            item.tafsir?.let { append("\n\nالتفسير:\n").append(it.text).append("\n").append(it.authorOrPublisher).append(" • ").append(it.edition); if (includeShareSources) append("\n").append(it.sourceUrl).append(" • ").append(it.licenseName).append(" • ").append(it.licenseUrl) }
                                            item.wordMeanings?.let { append("\n\nمعاني الكلمات:\n").append(it) }
                                            if (includeShareSources) item.wordMeaningsSource?.let { append("\nمصادر المعاني:\n").append(it) }
                                            if (includeShareSources) {
                                                append("\n\nمصدر النص: ").append(item.quranTextSourceName).append(" • ").append(item.quranTextSourceUrl)
                                                append("\nترخيص النص: ").append(item.quranTextLicenseName).append(" • ").append(item.quranTextLicenseUrl)
                                            }
                                        }
                                    }
                                    val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(android.content.Intent.EXTRA_TEXT, body) }
                                    context.startActivity(android.content.Intent.createChooser(send, "مشاركة محتوى الآية كنص"))
                                } else {
                                    val files = withContext(Dispatchers.IO) { QuranAyahShareCardRenderer.renderPages(context, prepared, selectedTemplate, shareCardCustomization) }
                                    val caption = if (prepared.size > 1) QuranAyahSharePayload.batchCaption(prepared) else prepared.single().caption()
                                    QuranAyahShareCardRenderer.share(context, files, caption, if (files.size > 1) "مشاركة بطاقات الآيات (${files.size})" else "مشاركة صورة الآية")
                                }
                            }.onSuccess {
                                // Clear the temporary selection only after the share handoff succeeds.
                                selectedAyahKeys = emptySet()
                                isAyahSelectionMode = false
                            }.onFailure { renderMessage = it.message ?: "تعذر تجهيز المشاركة" }
                        }
                    }
                    showTemplates = false
                }) { Text("مشاركة") }
                if (shareAsImage) TextButton(onClick = {
                    val file = previewFile
                    if (file != null) {
                        if (readySharePayloads.size > 1) {
                            val prepared = readySharePayloads
                            packageIoScope.launch {
                                runCatching {
                                    withContext(Dispatchers.IO) {
                                        val pages = QuranAyahShareCardRenderer.renderPages(context, prepared, selectedTemplate, shareCardCustomization)
                                        createShareCardsArchive(context, pages)
                                    }
                                }.onSuccess { archive ->
                                    pendingSaveFile = archive
                                    saveShareArchiveLauncher.launch("azkar-ayahs-cards.zip")
                                }.onFailure {
                                    renderMessage = it.message ?: "تعذر تجهيز أرشيف البطاقات."
                                }
                            }
                        } else {
                            pendingSaveFile = file
                            saveShareImageLauncher.launch("azkar-ayah-share.png")
                        }
                    } else {
                        renderMessage = "انتظر حتى تكتمل معاينة الصورة."
                    }
                }, enabled = previewFile != null) { Text(if (readySharePayloads.size > 1) "حفظ كل البطاقات (ZIP)" else "حفظ الصورة") }
                }
            },
            dismissButton = { TextButton(onClick = { showTemplates = false }) { Text("إلغاء") } },
            containerColor = surface
        )
    }
    if (showOrnamentalFrameSettings) {
        AlertDialog(
            onDismissRequest = {
                syncFrameDraftsFromSaved()
                showOrnamentalFrameSettings = false
            },
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("هوية صفحة المصحف", color = text, fontWeight = FontWeight.Bold)
                    Text("زخارف أصلية من بيانات المصحف نفسه", color = muted, fontSize = 11.sp)
                }
            },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isDarkAppearance) Color(0xFF15241F) else Color(0xFFF4EBDD),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFB99A5B).copy(alpha = .45f))
                    ) {
                        Box(Modifier.fillMaxWidth().height(124.dp)) {
                            if (frameDraftEnabled) {
                                QuranOrnamentalFrame(
                                    modifier = Modifier.fillMaxSize().padding(5.dp),
                                    styleIndex = frameDraftStyle,
                                    colorIndex = frameDraftColor,
                                    thickness = frameDraftThickness,
                                    density = frameDraftDensity,
                                    opacity = frameDraftOpacity
                                ) {
                                    Column(
                                        Modifier.align(Alignment.Center),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("معاينة الإطار الاحتياطي", color = Color(0xFF123D32), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("خاص بوضع عرض النص الاحتياطي فقط", color = Color(0xFF76684F), fontSize = 9.sp)
                                    }
                                }
                            } else {
                                Column(
                                    Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("الإطار الاحتياطي متوقف", color = text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text("صفحات QVP تستخدم زخارف المصحف الأصلية", color = muted, fontSize = 9.sp)
                                }
                            }
                        }
                    }

                    Text("زخارف المصحف الأصلية · Quran.ws", color = accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(
                        "تُرسم داخل محرك المصحف نفسه، خلف حبر الصفحة، ولا تغطي نص القرآن. تُنزّل مرة واحدة وتُحفظ للعمل دون إنترنت.",
                        color = muted, fontSize = 10.sp, lineHeight = 15.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("تفعيل زخارف المصحف الأصلية", color = text, fontWeight = FontWeight.SemiBold)
                            Text("إطار الصفحة، شريط السورة، وعلامات الآيات", color = muted, fontSize = 10.sp)
                        }
                        Switch(checked = frameDraftQvpOrnamentsEnabled, onCheckedChange = { frameDraftQvpOrnamentsEnabled = it })
                    }
                    if (qvpOrnamentsLoadError != null) {
                        Text(qvpOrnamentsLoadError.orEmpty(), color = Color(0xFFB7791F), fontSize = 10.sp)
                    }
                    Text("طراز المصحف", color = accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    val qvpStyles = listOf(
                        "mushaf-hafs-madinah-kabir" to "مصحف المدينة · الكبير",
                        "mushaf-hafs-madinah-mumtaza" to "مصحف المدينة · الممتازة",
                        "mushaf-hafs-adi" to "حفص · المعتاد"
                    )
                    qvpStyles.chunked(2).forEach { rowStyles ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            rowStyles.forEach { (id, label) ->
                                val selected = frameDraftQvpOrnamentStyle == id
                                Surface(
                                    modifier = Modifier.weight(1f).clickable {
                                        frameDraftQvpOrnamentStyle = id
                                        frameDraftQvpOrnamentsEnabled = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) accent.copy(alpha = .12f) else surface,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) accent else accent.copy(alpha = .16f))
                                ) {
                                    Text(
                                        (if (selected) "✓ " else "۞ ") + label,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        color = text, fontSize = 10.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                            if (rowStyles.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                    listOf(
                        Triple("علامات الآيات الأصلية", frameDraftQvpAyahMarksEnabled) { value: Boolean -> frameDraftQvpAyahMarksEnabled = value },
                        Triple("شريط السورة الأصلي (اختياري)", frameDraftQvpSurahHeaderEnabled) { value: Boolean -> frameDraftQvpSurahHeaderEnabled = value },
                        Triple("إطار الصفحة", frameDraftQvpPageFrameEnabled) { value: Boolean -> frameDraftQvpPageFrameEnabled = value }
                    ).forEach { (label, checked, change) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(label, color = text, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Switch(checked = checked, onCheckedChange = change)
                        }
                    }
                    HorizontalDivider(color = accent.copy(alpha = .16f))
                    Text("إطار إضافي لوضع عرض النص الاحتياطي فقط", color = accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("الإطار اليدوي الاحتياطي", color = text, fontWeight = FontWeight.SemiBold)
                            Text("لا يُستخدم مع صفحات المصحف الأصلية QVP", color = muted, fontSize = 10.sp)
                        }
                        Switch(checked = frameDraftEnabled, onCheckedChange = { frameDraftEnabled = it })
                    }

                    HorizontalDivider(color = accent.copy(alpha = .16f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("إطار السورة المطبوع الأصلي", color = text, fontWeight = FontWeight.SemiBold)
                            Text("يظهر عند إيقاف شريط السورة المزخرف من QVP لتجنب تكرار الإطار", color = muted, fontSize = 10.sp)
                        }
                        Switch(checked = frameDraftSurahHeaderFrameEnabled, onCheckedChange = { frameDraftSurahHeaderFrameEnabled = it })
                    }
                    HorizontalDivider(color = accent.copy(alpha = .16f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("بطاقات الصفحة ثلاثية الأبعاد", color = text, fontWeight = FontWeight.SemiBold)
                            Text("إظهار أو إخفاء بطاقة الصفحة وإطارات الجزء والحزب واسم السورة", color = muted, fontSize = 10.sp)
                        }
                        Switch(checked = frameDraft3dCardsEnabled, onCheckedChange = { frameDraft3dCardsEnabled = it })
                    }
                    listOf(
                        Triple("بطاقة صفحة المصحف", frameDraftPageCard3dEnabled) { value: Boolean -> frameDraftPageCard3dEnabled = value },
                        Triple("بطاقة نص القرآن", frameDraftTextCard3dEnabled) { value: Boolean -> frameDraftTextCard3dEnabled = value },
                        Triple("بطاقة اسم السورة", frameDraftSurahCard3dEnabled) { value: Boolean -> frameDraftSurahCard3dEnabled = value }
                    ).forEach { (label, checked, change) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(label, color = text, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Switch(checked = checked, onCheckedChange = change)
                        }
                    }
                    Text("عمق الظلال والبروز · ${"%.2f".format(frameDraft3dDepth)}×", color = text, fontSize = 11.sp)
                    Slider(value = frameDraft3dDepth, onValueChange = { frameDraft3dDepth = it }, valueRange = 0.5f..1.8f)
                    HorizontalDivider(color = accent.copy(alpha = .16f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("مشغل القرآن", color = text, fontWeight = FontWeight.SemiBold)
                            Text("مشغل ثابت أسفل المصحف للتحكم في التلاوة والقارئ والصوت", color = muted, fontSize = 10.sp)
                        }
                        Switch(checked = frameDraftMediaPlayerEnabled, onCheckedChange = { frameDraftMediaPlayerEnabled = it })
                    }

                    Text("نمط الإطار الاحتياطي", color = accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    val frameStyles = listOf("أندلسي", "عثماني", "مملوكي", "مشربية")
                    frameStyles.chunked(2).forEachIndexed { rowIndex, labels ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            labels.forEachIndexed { columnIndex, label ->
                                val index = rowIndex * 2 + columnIndex
                                val selected = frameDraftStyle == index
                                Surface(
                                    modifier = Modifier.weight(1f).clickable { frameDraftStyle = index; frameDraftEnabled = true },
                                    shape = RoundedCornerShape(11.dp),
                                    color = if (selected) accent.copy(alpha = .12f) else surface,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (selected) accent else accent.copy(alpha = .16f)
                                    )
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Text(if (selected) "✓" else "۞", color = if (selected) accent else muted, fontSize = 13.sp)
                                        Text(label, color = text, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = accent.copy(alpha = .16f))
                    Text("ألوان الإطار الاحتياطي", color = accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    val frameColors = listOf(
                        "زمردي وذهبي" to Color(0xFF123D32),
                        "ذهبي" to Color(0xFFB88B3D),
                        "فيروزي" to Color(0xFF167C72),
                        "أزرق ملكي" to Color(0xFF315B86),
                        "عنابي" to Color(0xFF7A3546)
                    )
                    frameColors.chunked(3).forEachIndexed { rowIndex, colors ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            colors.forEachIndexed { columnIndex, item ->
                                val index = rowIndex * 3 + columnIndex
                                val selected = frameDraftColor == index
                                Surface(
                                    modifier = Modifier.weight(1f).clickable { frameDraftColor = index; frameDraftEnabled = true },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) accent.copy(alpha = .10f) else surface,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (selected) accent else accent.copy(alpha = .14f)
                                    )
                                ) {
                                    Column(
                                        Modifier.padding(vertical = 9.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            Modifier.size(20.dp).clip(RoundedCornerShape(50))
                                                .background(item.second)
                                                .border(1.dp, Color(0xFFB99A5B).copy(alpha = .8f), RoundedCornerShape(50))
                                        )
                                        Text(item.first, color = text, fontSize = 9.sp, maxLines = 1)
                                    }
                                }
                            }
                            repeat(3 - colors.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }

                    HorizontalDivider(color = accent.copy(alpha = .16f))
                    Text("تفاصيل الإطار الاحتياطي", color = accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("السُمك · ${"%.2f".format(frameDraftThickness)}", color = text, fontSize = 11.sp)
                    Slider(
                        value = frameDraftThickness,
                        onValueChange = { frameDraftThickness = it },
                        valueRange = 0.65f..1.8f
                    )
                    Text("الكثافة · ${"%.2f".format(frameDraftDensity)}", color = text, fontSize = 11.sp)
                    Slider(
                        value = frameDraftDensity,
                        onValueChange = { frameDraftDensity = it },
                        valueRange = 0.65f..1.6f
                    )
                    Text("الشفافية · ${(frameDraftOpacity * 100).toInt()}٪", color = text, fontSize = 11.sp)
                    Slider(
                        value = frameDraftOpacity,
                        onValueChange = { frameDraftOpacity = it },
                        valueRange = 0.2f..1f
                    )
                    Text(
                        "كل التغييرات تظهر مباشرة على المعاينة، وتظل طبقة الزخرفة منفصلة عن صورة الصفحة ونص القرآن.",
                        color = muted,
                        fontSize = 10.sp,
                        lineHeight = 15.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    ornamentalFrameEnabled = frameDraftEnabled
                    qvpOrnamentsEnabled = frameDraftQvpOrnamentsEnabled
                    qvpOrnamentStyle = frameDraftQvpOrnamentStyle
                    qvpAyahMarksEnabled = frameDraftQvpAyahMarksEnabled
                    qvpSurahHeaderEnabled = frameDraftQvpSurahHeaderEnabled
                    qvpPageFrameEnabled = frameDraftQvpPageFrameEnabled
                    quran3dCardsEnabled = frameDraft3dCardsEnabled
                    quran3dDepth = frameDraft3dDepth.coerceIn(0.5f, 1.8f)
                    quranPageCard3dEnabled = frameDraftPageCard3dEnabled
                    quranTextCard3dEnabled = frameDraftTextCard3dEnabled
                    quranSurahCard3dEnabled = frameDraftSurahCard3dEnabled
                    surahHeaderFrameEnabled = frameDraftSurahHeaderFrameEnabled
                    quranMediaPlayerEnabled = frameDraftMediaPlayerEnabled
                    showQuranMediaPlayer = quranMediaPlayerEnabled
                    ornamentalFrameStyle = frameDraftStyle
                    ornamentalFrameColor = frameDraftColor
                    ornamentalFrameThickness = frameDraftThickness
                    ornamentalFrameDensity = frameDraftDensity
                    ornamentalFrameOpacity = frameDraftOpacity
                    prefs.edit()
                        .putBoolean("ornamental_frame_enabled", ornamentalFrameEnabled)
                        .putBoolean("qvp_ornaments_enabled", qvpOrnamentsEnabled)
                        .putString("qvp_ornament_style", qvpOrnamentStyle)
                        .putBoolean("qvp_ayah_marks_enabled", qvpAyahMarksEnabled)
                        .putBoolean("qvp_surah_header_enabled", qvpSurahHeaderEnabled)
                        .putBoolean("qvp_page_frame_enabled", qvpPageFrameEnabled)
                        .putBoolean("quran_3d_cards_enabled", quran3dCardsEnabled)
                        .putFloat("quran_3d_depth", quran3dDepth)
                        .putBoolean("quran_page_card_3d_enabled", quranPageCard3dEnabled)
                        .putBoolean("quran_text_card_3d_enabled", quranTextCard3dEnabled)
                        .putBoolean("quran_surah_card_3d_enabled", quranSurahCard3dEnabled)
                        .putBoolean("quran_surah_header_frame_enabled", surahHeaderFrameEnabled)
                        .putBoolean("quran_media_player_enabled", quranMediaPlayerEnabled)
                        .putInt("ornamental_frame_style", ornamentalFrameStyle)
                        .putInt("ornamental_frame_color", ornamentalFrameColor)
                        .putFloat("ornamental_frame_thickness", ornamentalFrameThickness)
                        .putFloat("ornamental_frame_density", ornamentalFrameDensity)
                        .putFloat("ornamental_frame_opacity", ornamentalFrameOpacity)
                        .apply()
                    showOrnamentalFrameSettings = false
                }) { Text("حفظ المظهر") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        frameDraftEnabled = false
                        frameDraftQvpOrnamentsEnabled = false
                        frameDraftQvpOrnamentStyle = "mushaf-hafs-madinah-kabir"
                        frameDraftQvpAyahMarksEnabled = true
                        frameDraftQvpSurahHeaderEnabled = false
                        frameDraftQvpPageFrameEnabled = true
                        frameDraft3dCardsEnabled = true
                        frameDraft3dDepth = 1.0f
                        frameDraftPageCard3dEnabled = true
                        frameDraftTextCard3dEnabled = true
                        frameDraftSurahCard3dEnabled = true
                        frameDraftSurahHeaderFrameEnabled = true
                        frameDraftMediaPlayerEnabled = true
                        frameDraftStyle = 0
                        frameDraftColor = 0
                        frameDraftThickness = 0.85f
                        frameDraftDensity = 0.85f
                        frameDraftOpacity = 0.68f
                    }) { Text("استعادة الافتراضي") }
                    TextButton(onClick = {
                        syncFrameDraftsFromSaved()
                        showOrnamentalFrameSettings = false
                    }) { Text("إلغاء") }
                }
            },
            containerColor = surface
        )
    }
    if (showDownloadCenter) {
        QuranDownloadCenterDialog(
            surface = surface,
            text = text,
            accent = accent,
            muted = muted,
            initialContentCategory = downloadCenterInitialCategory,
            installedPackage = activePackage,
            onDismiss = {
                refreshInstalledPackage(refreshPageInventory = true)
                showDownloadCenter = false
            },
            onImport = {
                showDownloadCenter = false
                packagePicker.launch(arrayOf("application/zip", "application/octet-stream"))
            },
            onPackageInstalled = {
                // Refresh both the text package and the separate Madinah page inventory.
                // The previous callback refreshed only Quran text, leaving the reader's
                // page renderer disabled after a successful page download.
                refreshInstalledPackage(refreshPageInventory = true)
                packageError = null
                pageLoadAttempt++
            },
            onRemoveInstalled = {
                packageIoScope.launch {
                    isPackageBusy = true
                    val result = withContext(Dispatchers.IO) {
                        runCatching { packageRepository.removeInstalledPackage() }
                    }
                    result.onSuccess {
                        installedPackage = null
                        selectedPage = 1
                        prefs.edit().putInt("last_read_page", 1).apply()
                    }.onFailure { failure ->
                        packageError = failure.message ?: "تعذر حذف حزمة المصحف"
                    }
                    isPackageBusy = false
                }
            }
        )
    }
    packageError?.let { message ->
        AlertDialog(onDismissRequest = { packageError = null }, title = { Text("تعذر تثبيت المصحف") }, text = { Text(message) }, confirmButton = { TextButton(onClick = { packageError = null }) { Text("حسنًا") } })
    }
    renderMessage?.let { message ->
        AlertDialog(onDismissRequest = { renderMessage = null }, title = { Text("مشاركة الآية") }, text = { Text(message) }, confirmButton = { TextButton(onClick = { renderMessage = null }) { Text("حسنًا") } })
    }
}
}

@Composable
private fun QuranAyahInteractionCard(
    display: QuranAyahDisplay,
    meanings: QuranAyahWordMeanings?,
    selectionMode: Boolean,
    isSelected: Boolean,
    onSelectionToggle: () -> Unit,
    highlightColor: Color,
    surfaceColor: Color,
    textColor: Color,
    accent: Color,
    ornamentalStyleIndex: Int,
    ornamentalColorIndex: Int,
    ornamentalOpacity: Float,
    ayahMarkerColor: Color,
    cardCornerRadius: Float,
    lineSpacing: Float,
    quranFontScale: Float,
    tajweedEnabled: Boolean,
    highlightDifficultWords: Boolean,
    glassOpacity: Float,
    glassGlow: Float,
    onMeaning: (QuranWordMeaning) -> Unit,
    onWordLongPress: (QuranWordMeaning) -> Unit,
    onAyahLongPress: () -> Unit,
    isBookmarked: Boolean,
    onBookmark: () -> Unit,
    onAyahTap: () -> Unit
) {
    val quranFont = AzkarFonts.amiriQuran(LocalContext.current)
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    val annotated = remember(display.ayah.text, display.tajweedRanges, meanings, highlightColor, tajweedEnabled, highlightDifficultWords) {
        buildAnnotatedString {
            append(display.ayah.text)
            if (tajweedEnabled) {
                display.tajweedRanges.forEach { range ->
                    addStyle(
                        SpanStyle(color = tajweedRuleColor(range.rule), fontWeight = FontWeight.SemiBold),
                        range.startInclusive,
                        range.endExclusive
                    )
                }
            }
            if (highlightDifficultWords) {
                meanings?.words?.filter { it.isDifficultWord }?.forEach { word ->
                    addStyle(
                        SpanStyle(color = highlightColor, fontWeight = FontWeight.Bold),
                        word.startInclusive,
                        word.endExclusive
                    )
                }
            }
        }
    }
    val meaningAt = { offset: Int ->
        if (highlightDifficultWords) meanings?.meaningAtOffset(offset)?.takeIf { it.isDifficultWord } else null
    }
    AzkarGlassSurface(
        modifier = Modifier.fillMaxWidth().border(if (isSelected) 2.dp else 1.dp, if (isSelected) accent else accent.copy(alpha = 0.12f), RoundedCornerShape(cardCornerRadius.coerceIn(8f, 30f).dp)),
        tint = surfaceColor.copy(alpha = 1f),
        accent = accent,
        opacity = glassOpacity,
        glow = glassGlow,
        cornerRadius = cardCornerRadius.coerceIn(8f, 30f).dp
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("سورة ${display.ayah.surahNumber}", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.clickable(onClick = onAyahLongPress)) {
                QuranAyahVerseMedallion(
                    number = display.ayah.ayahNumber,
                    styleIndex = ornamentalStyleIndex,
                    colorIndex = ornamentalColorIndex,
                    opacity = ornamentalOpacity,
                    markerColor = ayahMarkerColor
                )
            }
            Spacer(Modifier.weight(1f))
            if (selectionMode) TextButton(onClick = onSelectionToggle, modifier = Modifier.widthIn(min = 58.dp), contentPadding = PaddingValues(horizontal = 3.dp, vertical = 0.dp)) { Text(if (isSelected) "محددة ✓" else "تحديد", color = if (isSelected) accent else textColor, fontSize = 10.sp, maxLines = 1, softWrap = false) }
            TextButton(onClick = onBookmark, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                Text(if (isBookmarked) "محفوظة" else "حفظ", color = accent, fontSize = 10.sp)
            }
            IconButton(onClick = onAyahLongPress, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.Share, contentDescription = "مشاركة الآية", tint = accent, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = annotated,
            modifier = Modifier.fillMaxWidth()
                .pointerInput(display.ayah, meanings, selectionMode) {
                    detectTapGestures(
                        onTap = { position ->
                            if (selectionMode) onSelectionToggle() else {
                                val offset = layoutResult?.getOffsetForPosition(position)
                                val meaning = offset?.let(meaningAt)
                                if (meaning != null) onMeaning(meaning) else onAyahTap()
                            }
                        },
                        onLongPress = { position ->
                            val offset = layoutResult?.getOffsetForPosition(position) ?: -1
                            when (val target = QuranAyahGestureResolver.resolveLongPress(offset, meanings)) {
                                is QuranAyahLongPressTarget.DifficultWord -> onWordLongPress(target.meaning)
                                QuranAyahLongPressTarget.WholeAyah -> onAyahLongPress()
                            }
                        }
                    )
                }
                .semantics {
                    customActions = buildList {
                        if (highlightDifficultWords) meanings?.words?.filter { it.isDifficultWord }?.forEach { word ->
                            add(CustomAccessibilityAction("معنى ${word.exactWord}") { onMeaning(word); true })
                            add(CustomAccessibilityAction("خيارات ${word.exactWord}") { onWordLongPress(word); true })
                        }
                        if (selectionMode) add(CustomAccessibilityAction(if (isSelected) "إلغاء تحديد الآية" else "تحديد الآية") { onSelectionToggle(); true })
                        else add(CustomAccessibilityAction("دراسة الآية") { onAyahTap(); true })
                        add(CustomAccessibilityAction("مشاركة الآية") { onAyahLongPress(); true })
                    }
                },
            color = textColor,
            fontSize = (AzkarVisualTokens.QURAN_FONT_SIZE_SP * quranFontScale).sp,
            lineHeight = AzkarVisualTokens.QURAN_LINE_HEIGHT_SP.sp * lineSpacing.coerceIn(0.85f, 1.6f),
            fontFamily = quranFont,
            textAlign = TextAlign.Center,
            style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl),
            onTextLayout = { layoutResult = it }
        )
        Spacer(Modifier.height(8.dp))
        Text(if (highlightDifficultWords) "اضغط على مساحة الآية لدراستها، وعلى الكلمة الملوّنة لمعناها، واضغط مطولًا للمشاركة أو الخيارات." else "اضغط على مساحة الآية لدراستها، واضغط مطولًا لمشاركتها.", color = accent, fontSize = 10.sp, lineHeight = 15.sp)
        }
    }
}


@Composable
private fun OfflineTafsirContent(
    commentary: String,
    editionLabel: String,
    surface: Color,
    text: Color,
    accent: Color,
    muted: Color
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if (surface.luminanceForStudyCard() < .5f) Color(0xFF102F29) else Color(0xFFF2F7F3)),
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC5A45D).copy(alpha = .72f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.fillMaxWidth().heightIn(max = 340.dp).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.width(4.dp).height(30.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFD1AE63)))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("التفسير", color = Color(0xFFD1AE63), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("$editionLabel • دون إنترنت", color = muted, fontSize = 10.sp)
                }
            }
            HorizontalDivider(color = Color(0xFFC5A45D).copy(alpha = .35f))
            Text(
                android.text.Html.fromHtml(commentary, android.text.Html.FROM_HTML_MODE_COMPACT).toString(),
                color = if (surface.luminanceForStudyCard() < .5f) Color(0xFFE7F1EC) else Color(0xFF24483D),
                fontSize = 14.sp,
                lineHeight = 25.sp,
                style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl)
            )
        }
    }
}
internal fun createShareCardsArchive(context: android.content.Context, files: List<File>): File {
    require(files.isNotEmpty()) { "لا توجد بطاقات لحفظها." }
    val directory = File(context.cacheDir, "quran-share")
    if (!directory.exists()) check(directory.mkdirs()) { "تعذر إنشاء مجلد بطاقات المشاركة." }
    val output = File(directory, "azkar-ayahs-cards.zip")
    val temporary = File(directory, output.name + ".part")
    try {
        ZipOutputStream(FileOutputStream(temporary)).use { zip ->
            files.forEachIndexed { index, file ->
                require(file.isFile && file.length() > 0L) { "إحدى بطاقات المشاركة غير متاحة." }
                zip.putNextEntry(ZipEntry("ayah-card-%02d.png".format(java.util.Locale.US, index + 1)))
                file.inputStream().use { input -> input.copyTo(zip) }
                zip.closeEntry()
            }
        }
        if (output.exists() && !output.delete()) error("تعذر استبدال أرشيف بطاقات المشاركة.")
        if (!temporary.renameTo(output)) error("تعذر حفظ أرشيف بطاقات المشاركة.")
        return output
    } catch (error: Exception) {
        temporary.delete()
        throw error
    }
}


@Composable
private fun QuranReaderMediaPlayer(
    reciterName: String,
    recitationName: String,
    isPlaying: Boolean,
    isStarting: Boolean,
    positionMs: Int,
    durationMs: Int,
    volume: Float,
    error: String?,
    onPlayPause: () -> Unit,
    onStop: () -> Unit,
    onSeek: (Int) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onChooseReciter: () -> Unit,
    onOpenLibrary: () -> Unit,
    accent: Color,
    depthMultiplier: Float = 1f
) {
    val safeDuration = durationMs.coerceAtLeast(0)
    val progress = if (safeDuration > 0) positionMs.coerceIn(0, safeDuration).toFloat() / safeDuration else 0f
    fun timeLabel(value: Int): String {
        val seconds = value.coerceAtLeast(0) / 1000
        return "%d:%02d".format(seconds / 60, seconds % 60)
    }
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp).quran3dLayer(depthMultiplier),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF8F1)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC7A45D).copy(alpha = .75f)),
        elevation = CardDefaults.cardElevation(defaultElevation = (3f * depthMultiplier.coerceIn(0.5f, 1.8f)).dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("مشغل القرآن", color = Color(0xFF76551D), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text(
                        if (recitationName.isBlank()) reciterName else "$reciterName • $recitationName",
                        color = Color(0xFF33483F),
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
                TextButton(onClick = onChooseReciter) { Text("القارئ", color = accent, fontSize = 11.sp) }
                TextButton(onClick = onOpenLibrary) { Text("التنزيلات", color = accent, fontSize = 11.sp) }
            }
            Slider(
                value = progress,
                onValueChange = { if (safeDuration > 0) onSeek((it * safeDuration).toInt()) },
                enabled = safeDuration > 0,
                modifier = Modifier.fillMaxWidth().height(18.dp)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(timeLabel(positionMs), color = Color(0xFF52645B), fontSize = 9.sp)
                Spacer(Modifier.weight(1f))
                Text(timeLabel(safeDuration), color = Color(0xFF52645B), fontSize = 9.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onVolumeChange((volume - 0.1f).coerceAtLeast(0f)) }) { Text("−", color = accent, fontSize = 17.sp) }
                Text("الصوت", color = Color(0xFF52645B), fontSize = 10.sp)
                Slider(
                    value = volume.coerceIn(0f, 1f),
                    onValueChange = onVolumeChange,
                    modifier = Modifier.weight(1f).height(22.dp)
                )
                TextButton(onClick = { onVolumeChange((volume + 0.1f).coerceAtMost(1f)) }) { Text("+", color = accent, fontSize = 17.sp) }
                Button(onClick = onPlayPause, enabled = !isStarting) {
                    Text(when { isStarting -> "جارٍ التجهيز"; isPlaying -> "إيقاف مؤقت"; else -> "تشغيل" }, fontSize = 10.sp)
                }
                TextButton(onClick = onStop, enabled = isPlaying || isStarting || positionMs > 0) { Text("إيقاف", color = accent, fontSize = 10.sp) }
            }
            if (error != null) Text(error, color = Color(0xFFB3261E), fontSize = 10.sp)
        }
    }
}



@Composable
private fun QuranTranslationStudyCard(
    payload: QuranAyahSharePayload,
    surface: Color,
    text: Color,
    accent: Color,
    muted: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("ترجمة الآية", color = accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            val translation = payload.translation
            if (translation == null) {
                Text("لا توجد ترجمة مثبتة ومرخّصة لهذه الآية حاليًا.", color = muted, fontSize = 11.sp)
            } else {
                Text(translation.text, color = text, fontSize = 15.sp, lineHeight = 24.sp)
                Text("${translation.translatorOrPublisher} • ${translation.edition}", color = accent, fontSize = 10.sp)
                Text("${translation.sourceUrl}\n${translation.licenseName} • ${translation.licenseUrl}", color = muted, fontSize = 9.sp)
            }
        }
    }
}

