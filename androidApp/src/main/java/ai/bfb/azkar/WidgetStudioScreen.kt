package ai.bfb.azkar

import ai.bfb.azkar.domain.settings.IconStyleOption
import ai.bfb.azkar.icons.AzkarIconTokens
import ai.bfb.azkar.icons.AzkarSemanticIcon

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import ai.bfb.azkar.data.widget.SharedPreferencesDashboardWidgetConfigRepository
import ai.bfb.azkar.data.groups.SharedPreferencesUserDhikrGroupRepository
import ai.bfb.azkar.data.widget.SharedPreferencesWidgetDesignRepository
import ai.bfb.azkar.data.widget.SharedPreferencesPrayerDashboardRepository
import ai.bfb.azkar.data.widget.SharedPreferencesWidgetContentLibrary
import ai.bfb.azkar.data.quran.QuranOfflinePackageRepository
import ai.bfb.azkar.domain.quran.QuranOfflinePackage
import ai.bfb.azkar.domain.widget.DashboardWidgetConfig
import ai.bfb.azkar.domain.widget.toCanvasComposition
import ai.bfb.azkar.domain.widget.WidgetDesign
import ai.bfb.azkar.domain.widget.DashboardWidgetBackground
import ai.bfb.azkar.domain.widget.DashboardWidgetLayout
import ai.bfb.azkar.domain.widget.DashboardWidgetTheme
import ai.bfb.azkar.domain.settings.ThemeId
import ai.bfb.azkar.domain.widget.WidgetCanvasLayoutMode
import ai.bfb.azkar.domain.widget.WidgetCanvasLayoutEngine
import ai.bfb.azkar.domain.widget.WidgetCanvasElement
import ai.bfb.azkar.domain.widget.WidgetCanvasElementKind
import ai.bfb.azkar.domain.widget.WidgetFontPreset
import ai.bfb.azkar.domain.widget.AsrJuristicMethod
import ai.bfb.azkar.domain.widget.HighLatitudeRule
import ai.bfb.azkar.domain.widget.PrayerDashboardPreferences
import ai.bfb.azkar.domain.widget.PrayerMinuteAdjustments
import ai.bfb.azkar.domain.widget.parsePrayerMinuteAdjustment
import ai.bfb.azkar.domain.widget.PrayerCalculationMethod
import ai.bfb.azkar.domain.widget.PrayerTimeSource
import ai.bfb.azkar.domain.widget.EgyptPrayerCities
import ai.bfb.azkar.domain.widget.PrayerTimeCalculator
import ai.bfb.azkar.domain.widget.PrayerCoordinates
import ai.bfb.azkar.domain.widget.PrayerTimesDay
import ai.bfb.azkar.domain.widget.PrayerName
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import ai.bfb.azkar.domain.widget.WidgetContentItem
import ai.bfb.azkar.domain.widget.WidgetContentKind
import java.util.UUID
import java.time.ZoneId
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalContext

@Composable
internal fun WidgetStudioScreen(
    adhkarOptions: List<Dhikr>,
    background: Color,
    surface: Color,
    accent: Color,
    text: Color,
    muted: Color,
    themePalette: Palette,
    iconStyle: IconStyleOption,
    onBack: () -> Unit,
    isDarkAppearance: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    BackHandler(onBack = onBack)
    val library = remember(context) { SharedPreferencesWidgetContentLibrary(context.applicationContext) }
    val configs = remember(context) { SharedPreferencesDashboardWidgetConfigRepository(context.applicationContext) }
    val designRepository = remember(context) { SharedPreferencesWidgetDesignRepository(context.applicationContext) }
    var savedDesigns by remember(designRepository) { mutableStateOf(runCatching { designRepository.loadAll() }.getOrDefault(emptyList())) }
    var designNameDraft by remember { mutableStateOf("تصميم جديد") }
    var designLibraryError by remember { mutableStateOf<String?>(null) }
    val widgetTemplates = remember(context) { runCatching { WidgetTemplateCatalog.load(context) }.getOrDefault(emptyList()) }
    var selectedTemplateCategory by remember { mutableStateOf("all") }
    var selectedTemplateId by remember { mutableStateOf<String?>("today-board") }
    val savedDhikrGroups = remember(context) { runCatching { SharedPreferencesUserDhikrGroupRepository(context.applicationContext).loadTree().groups }.getOrDefault(emptyList()) }
    val prayerRepository = remember(context) { SharedPreferencesPrayerDashboardRepository(context.applicationContext) }
    val initialPrayerSettingsLoad = remember(prayerRepository) { runCatching { prayerRepository.load() } }
    val savedPrayerSettings = initialPrayerSettingsLoad.getOrNull()
    var prayerSettingsLoadError by remember(prayerRepository) {
        mutableStateOf(initialPrayerSettingsLoad.exceptionOrNull()?.message)
    }
    var prayerLocation by remember { mutableStateOf(savedPrayerSettings?.locationLabel.orEmpty()) }
    var prayerTimeZone by remember { mutableStateOf(savedPrayerSettings?.timeZoneId ?: ZoneId.systemDefault().id) }
    var prayerFajr by remember { mutableStateOf(savedPrayerSettings?.manualFajr.orEmpty()) }
    var prayerSunrise by remember { mutableStateOf(savedPrayerSettings?.manualSunrise.orEmpty()) }
    var prayerDhuhr by remember { mutableStateOf(savedPrayerSettings?.manualDhuhr.orEmpty()) }
    var prayerAsr by remember { mutableStateOf(savedPrayerSettings?.manualAsr.orEmpty()) }
    var prayerMaghrib by remember { mutableStateOf(savedPrayerSettings?.manualMaghrib.orEmpty()) }
    var prayerIsha by remember { mutableStateOf(savedPrayerSettings?.manualIsha.orEmpty()) }
    var asrMethod by remember { mutableStateOf(savedPrayerSettings?.asrMethod ?: AsrJuristicMethod.STANDARD) }
    var highLatitudeRule by remember { mutableStateOf(savedPrayerSettings?.highLatitudeRule ?: HighLatitudeRule.MIDDLE_OF_NIGHT) }
    var use24HourClock by remember { mutableStateOf(savedPrayerSettings?.use24HourClock ?: true) }
    var prayerSource by remember { mutableStateOf(savedPrayerSettings?.source ?: PrayerTimeSource.MANUAL) }
    var calculationMethod by remember { mutableStateOf(savedPrayerSettings?.calculationMethod ?: PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY) }
    var latitudeText by remember { mutableStateOf(savedPrayerSettings?.latitude?.toString().orEmpty()) }
    var longitudeText by remember { mutableStateOf(savedPrayerSettings?.longitude?.toString().orEmpty()) }
    var locationMessage by remember { mutableStateOf<String?>(null) }
    var showEgyptCityMenu by remember { mutableStateOf(false) }
    val locationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.any { it }) requestAzkarDeviceLocation(context) { location ->
            if (location == null) locationMessage = "تعذر الحصول على موقع حالي. فعّل GPS أو أدخل الإحداثيات يدويًا."
            else {
                latitudeText = location.latitude.toString()
                longitudeText = location.longitude.toString()
                prayerLocation = "موقعي الحالي"
                prayerSource = PrayerTimeSource.CALCULATED
                locationMessage = "تم تحديد الموقع؛ اختر طريقة الحساب ثم احفظ الإعدادات."
            }
        } else locationMessage = "لم يتم منح إذن الموقع. يمكنك إدخال الإحداثيات يدويًا." 
    }
    var adjustFajr by remember { mutableStateOf(savedPrayerSettings?.minuteAdjustments?.fajr?.toString() ?: "0") }
    var adjustDhuhr by remember { mutableStateOf(savedPrayerSettings?.minuteAdjustments?.dhuhr?.toString() ?: "0") }
    var adjustAsr by remember { mutableStateOf(savedPrayerSettings?.minuteAdjustments?.asr?.toString() ?: "0") }
    var adjustMaghrib by remember { mutableStateOf(savedPrayerSettings?.minuteAdjustments?.maghrib?.toString() ?: "0") }
    var adjustIsha by remember { mutableStateOf(savedPrayerSettings?.minuteAdjustments?.isha?.toString() ?: "0") }

    fun applyPrayerSettings(settings: PrayerDashboardPreferences?) {
        prayerLocation = settings?.locationLabel.orEmpty()
        prayerTimeZone = settings?.timeZoneId ?: ZoneId.systemDefault().id
        prayerFajr = settings?.manualFajr.orEmpty()
        prayerSunrise = settings?.manualSunrise.orEmpty()
        prayerDhuhr = settings?.manualDhuhr.orEmpty()
        prayerAsr = settings?.manualAsr.orEmpty()
        prayerMaghrib = settings?.manualMaghrib.orEmpty()
        prayerIsha = settings?.manualIsha.orEmpty()
        asrMethod = settings?.asrMethod ?: AsrJuristicMethod.STANDARD
        highLatitudeRule = settings?.highLatitudeRule ?: HighLatitudeRule.MIDDLE_OF_NIGHT
        use24HourClock = settings?.use24HourClock ?: true
        prayerSource = settings?.source ?: PrayerTimeSource.MANUAL
        calculationMethod = settings?.calculationMethod ?: PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY
        latitudeText = settings?.latitude?.toString().orEmpty()
        longitudeText = settings?.longitude?.toString().orEmpty()
        adjustFajr = settings?.minuteAdjustments?.fajr?.toString() ?: "0"
        adjustDhuhr = settings?.minuteAdjustments?.dhuhr?.toString() ?: "0"
        adjustAsr = settings?.minuteAdjustments?.asr?.toString() ?: "0"
        adjustMaghrib = settings?.minuteAdjustments?.maghrib?.toString() ?: "0"
        adjustIsha = settings?.minuteAdjustments?.isha?.toString() ?: "0"
        locationMessage = null
    }
    val widgetIds = remember(context) {
        AppWidgetManager.getInstance(context).getAppWidgetIds(
            ComponentName(context, AzkarWidgetReceiver::class.java)
        ).toList().sorted()
    }
    LaunchedEffect(widgetIds) {
        runCatching {
            configs.loadAll().filterNot { it.appWidgetId in widgetIds }
                .forEach { configs.delete(it.appWidgetId) }
        }
    }
    var selectedWidgetId by remember(widgetIds) { mutableStateOf(widgetIds.firstOrNull()) }
    val initialConfigResult = remember(selectedWidgetId) {
        selectedWidgetId?.let { id -> runCatching { configs.load(id) } }
    }
    var configError by remember(selectedWidgetId) {
        mutableStateOf(initialConfigResult?.exceptionOrNull()?.message)
    }
    var config by remember(selectedWidgetId) {
        mutableStateOf(
            if (initialConfigResult?.isFailure == true) null
            else selectedWidgetId?.let { initialConfigResult?.getOrNull() ?: DashboardWidgetConfig(appWidgetId = it).toCanvasComposition() }
        )
    }
    val independentThemeId = when (config?.theme) {
        DashboardWidgetTheme.PEARL_SAGE -> ThemeId.PEARL_AND_SAGE
        DashboardWidgetTheme.LIGHT, DashboardWidgetTheme.DARK, DashboardWidgetTheme.FOLLOW_APP, null -> ThemeId.OBSIDIAN_HALO
        else -> runCatching { ThemeId.valueOf(requireNotNull(config).theme.name) }.getOrDefault(ThemeId.OBSIDIAN_HALO)
    }
    val followsAppTheme = config?.followAppTheme != false
    val independentThemeDark = when (config?.theme) {
        DashboardWidgetTheme.LIGHT -> false
        DashboardWidgetTheme.DARK -> true
        else -> isDarkAppearance
    }
    val independentWidgetPalette = remember(independentThemeId, independentThemeDark) { AzkarVisualTokens.paletteFor(independentThemeId, independentThemeDark) }
    val widgetThemeVariant = if (followsAppTheme) DashboardWidgetTheme.FOLLOW_APP else config?.theme ?: DashboardWidgetTheme.OBSIDIAN_HALO
    val previewWidgetDark = if (followsAppTheme) isDarkAppearance else independentThemeDark
    val previewWidgetPalette = if (followsAppTheme) themePalette else independentWidgetPalette
    var selectedCanvasElementId by remember(selectedWidgetId) { mutableStateOf<String?>(null) }
    var canvasTextColorDraft by remember(selectedCanvasElementId) { mutableStateOf("") }
    var canvasBackgroundColorDraft by remember(selectedCanvasElementId) { mutableStateOf("") }
    val initialContentLoad = remember(library) { runCatching { library.loadAll() } }
    var contentItems by remember(library) {
        mutableStateOf(initialContentLoad.getOrDefault(emptyList()))
    }
    var contentLoadError by remember(library) {
        mutableStateOf(initialContentLoad.exceptionOrNull()?.message)
    }
    var showEditor by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<WidgetContentItem?>(null) }
    var editorTitle by remember { mutableStateOf("") }
    var editorBody by remember { mutableStateOf("") }
    var editorReference by remember { mutableStateOf("") }
    var editorKind by remember { mutableStateOf(WidgetContentKind.DHIKR) }
    var showWidgetMenu by remember { mutableStateOf(false) }
    var showDhikrMenu by remember { mutableStateOf(false) }
    var showCanvasContentMenu by remember { mutableStateOf(false) }
    var quranPackage by remember(context) { mutableStateOf<QuranOfflinePackage?>(null) }
    var quranPackageLoading by remember(context) { mutableStateOf(true) }
    var quranPackageError by remember(context) { mutableStateOf<String?>(null) }
    var quranSurah by remember(selectedCanvasElementId) { mutableStateOf(1) }
    var quranAyah by remember(selectedCanvasElementId) { mutableStateOf(1) }
    var showQuranSurahMenu by remember { mutableStateOf(false) }
    var showQuranAyahMenu by remember { mutableStateOf(false) }
    LaunchedEffect(context) {
        quranPackageLoading = true
        val result = withContext(Dispatchers.IO) {
            runCatching { QuranOfflinePackageRepository(context.applicationContext).load() }
        }
        quranPackage = result.getOrNull()
        quranPackageError = result.exceptionOrNull()?.message
        quranPackageLoading = false
    }
    var message by remember(library) { mutableStateOf(initialContentLoad.exceptionOrNull()?.message) }

    fun refreshItems() {
        runCatching { library.loadAll() }
            .onSuccess {
                contentItems = it
                contentLoadError = null
            }
            .onFailure {
                contentLoadError = it.message ?: "تعذر قراءة مكتبة المحتوى"
                message = contentLoadError
            }
    }

    fun openEditor(item: WidgetContentItem?) {
        editingItem = item
        editorTitle = item?.title.orEmpty()
        editorBody = item?.body.orEmpty()
        editorReference = item?.sourceOrReference.orEmpty()
        editorKind = item?.kind ?: WidgetContentKind.DHIKR
        showEditor = true
    }

    fun moveItem(item: WidgetContentItem, delta: Int) {
        val ordered = contentItems.sortedWith(compareByDescending<WidgetContentItem> { it.isPinned }
            .thenBy { it.sortOrder }.thenByDescending { it.updatedAtEpochMillis }).toMutableList()
        val from = ordered.indexOfFirst { it.id == item.id }
        val to = from + delta
        if (from !in ordered.indices || to !in ordered.indices) return
        val moving = ordered.removeAt(from)
        ordered.add(to, moving)
        val now = System.currentTimeMillis()
        ordered.forEachIndexed { index, value ->
            library.upsert(value.copy(sortOrder = index, updatedAtEpochMillis = now))
        }
        refreshItems()
    }

    Column(
        Modifier.fillMaxSize().background(background).padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = text)
            }
            AzkarSemanticIcon(AzkarIconTokens.WIDGETS_GALLERY, iconStyle, "استوديو الويدجت", tint = accent, modifier = Modifier.size(25.dp))
            Column(Modifier.weight(1f)) {
                Text("استوديو الويدجت", color = text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("محتوى مستقل ولوحات متعددة قابلة للتخصيص", color = muted, fontSize = 11.sp)
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item {
                StudioCard(surface, accent) {
                    Text("كيف تستخدم الويدجت؟", color = text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("الويدجت بطاقة صغيرة تظهر على الشاشة الرئيسية وتتيح لك رؤية الذكر أو مواقيت الصلاة دون فتح التطبيق.", color = muted, fontSize = 11.sp, lineHeight = 17.sp)
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("١", color = accent, fontWeight = FontWeight.Bold)
                        Text("اضغط مطولًا على مساحة فارغة في الشاشة الرئيسية للهاتف.", color = text, fontSize = 11.sp)
                    }
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("٢", color = accent, fontWeight = FontWeight.Bold)
                        Text("اختر «الأدوات» أو Widgets من القائمة التي تظهر.", color = text, fontSize = 11.sp)
                    }
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("٣", color = accent, fontWeight = FontWeight.Bold)
                        Text("ابحث عن «أذكار»، ثم اسحب الأداة إلى المكان المناسب.", color = text, fontSize = 11.sp)
                    }
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("٤", color = accent, fontWeight = FontWeight.Bold)
                        Text("ارجع إلى هذا الاستوديو لاختيار القالب والمحتوى وتنسيق الأداة.", color = text, fontSize = 11.sp)
                    }
                    Text(
                        "يمكنك الإضافة يدويًا من قائمة الأدوات في الشاشة الرئيسية، أو استخدام زر الإضافة المباشرة داخل إعدادات النسخة.",
                        color = muted,
                        fontSize = 10.sp,
                        lineHeight = 15.sp
                    )
                }
            }
            item {
                StudioCard(surface, accent) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("مكتبة القوالب", color = text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("24 قالبًا • صلاة وتسبيح وذكر وتاريخ وساعة وتقدّم", color = muted, fontSize = 10.sp)
                        }
                        Text("24", color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    }
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("all" to "الكل", "prayer" to "الصلاة", "tasbih" to "التسبيح", "dhikr" to "الذكر", "date" to "التاريخ", "clock" to "الساعة", "progress" to "التقدم").forEach { (key, label) ->
                            FilterChip(
                                selected = selectedTemplateCategory == key,
                                onClick = { selectedTemplateCategory = key },
                                label = { Text(label, fontSize = 10.sp) }
                            )
                        }
                    }
                    Text(if (config?.followAppTheme != false) "ألوان القالب تتبع ثيم التطبيق." else "ألوان القالب مستقلة عن ثيم التطبيق.", color = muted, fontSize = 10.sp)
                    widgetTemplates.firstOrNull { it.id == selectedTemplateId }?.let { preview ->
                        WidgetTemplatePreview(preview, widgetThemeVariant, previewWidgetDark, previewWidgetPalette, Modifier.fillMaxWidth())
                    }
                    val filteredTemplates = widgetTemplates.filter { selectedTemplateCategory == "all" || it.category == selectedTemplateCategory }
                    filteredTemplates.chunked(2).forEach { pair ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { template ->
                                val selected = selectedTemplateId == template.id || config?.templateId == template.id
                                Surface(
                                    onClick = {
                                        selectedTemplateId = template.id
                                        val current = config
                                        if (current != null) {
                                            runCatching {
                                                val updated = template.applyTo(current, widgetThemeVariant)
                                                configs.save(updated)
                                                config = updated
                                                scope.launch { runCatching { updateAllAzkarWidgets(context) } }
                                            }.onSuccess { message = "تم تطبيق قالب «${template.nameArabic}» على الودجة المحددة." }
                                                .onFailure { message = it.message ?: "تعذر تطبيق القالب." }
                                        } else {
                                            message = "تم اختيار «${template.nameArabic}». أضف ودجة Azkar إلى الشاشة الرئيسية ثم افتح الاستوديو لتطبيق القالب عليها."
                                        }
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = 76.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) accent.copy(alpha = .14f) else background,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) accent.copy(alpha = .72f) else accent.copy(alpha = .12f))
                                ) {
                                    Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(template.nameArabic, color = text, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        Text(template.nameEnglish, color = muted, fontSize = 9.sp, maxLines = 1)
                                        Text(template.sizes.joinToString(" • "), color = accent, fontSize = 9.sp)
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                    if (widgetTemplates.isEmpty()) {
                        Text("تعذر تحميل كتالوج القوالب المضمّن.", color = muted, fontSize = 11.sp)
                    }
                }
            }
            item {
                StudioCard(surface, accent) {
                    Text("إعدادات مواقيت الصلاة", color = text, fontWeight = FontWeight.Bold)
                    Text("يمكنك إدخال جدول يدوي أو حساب الأوقات دون خدمات Google باستخدام الإحداثيات. الحساب تقريبي وقد يختلف عن تقويم الجهة الرسمية؛ راجع النتائج محليًا.", color = muted, fontSize = 11.sp, lineHeight = 17.sp)
                    if (prayerSettingsLoadError != null) {
                        Text(
                            "تعذر قراءة إعدادات الصلاة المحفوظة. لن نسمح بحفظ إعدادات افتراضية فوق البيانات الحالية.",
                            color = MaterialTheme.colorScheme.error, fontSize = 11.sp, lineHeight = 16.sp
                        )
                        OutlinedButton(
                            onClick = {
                                runCatching { prayerRepository.load() }
                                    .onSuccess { settings ->
                                        applyPrayerSettings(settings)
                                        prayerSettingsLoadError = null
                                    }
                                    .onFailure { prayerSettingsLoadError = it.message ?: "تعذر قراءة إعدادات الصلاة" }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Icon(Icons.Default.Refresh, contentDescription = null); Spacer(Modifier.width(6.dp)); Text("إعادة قراءة الإعدادات") }
                    }
                    OutlinedTextField(prayerLocation, { prayerLocation = it.take(100) }, label = { Text("المدينة / الموقع اليدوي") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(prayerTimeZone, { prayerTimeZone = it.take(80) }, label = { Text("المنطقة الزمنية (مثال: Africa/Cairo)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedButton(
                        onClick = { showEgyptCityMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("اختيار مدينة مصرية جاهزة") }
                    DropdownMenu(expanded = showEgyptCityMenu, onDismissRequest = { showEgyptCityMenu = false }) {
                        EgyptPrayerCities.all.forEach { city ->
                            DropdownMenuItem(
                                text = { Text(city.name) },
                                onClick = {
                                    prayerLocation = city.name
                                    latitudeText = city.latitude.toString()
                                    longitudeText = city.longitude.toString()
                                    prayerTimeZone = city.timeZoneId
                                    prayerSource = PrayerTimeSource.CALCULATED
                                    calculationMethod = PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY
                                    locationMessage = "تم اختيار إحداثيات مركز ${city.name}. راجع فروق موقعك المحلي قبل الاعتماد."
                                    showEgyptCityMenu = false
                                }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = prayerSource == PrayerTimeSource.MANUAL, onClick = { prayerSource = PrayerTimeSource.MANUAL }, label = { Text("جدول يدوي") })
                        FilterChip(selected = prayerSource == PrayerTimeSource.CALCULATED, onClick = { prayerSource = PrayerTimeSource.CALCULATED }, label = { Text("حساب تلقائي") })
                    }
                    Text("الموقع ومواقيت الصلاة", color = text, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = {
                        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        if (fine || coarse) requestAzkarDeviceLocation(context) { location ->
                            if (location == null) locationMessage = "تعذر الحصول على موقع حالي. فعّل خدمة الموقع أو أدخل الإحداثيات يدويًا."
                            else {
                                latitudeText = location.latitude.toString()
                                longitudeText = location.longitude.toString()
                                prayerLocation = "موقعي الحالي"
                                prayerSource = PrayerTimeSource.CALCULATED
                                locationMessage = "تم تحديد الموقع. احفظ الإعدادات لتحديث مواقيت اليوم والغد."
                            }
                        } else locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
                    }, modifier = Modifier.fillMaxWidth()) { Text("تحديد موقعي تلقائيًا") }
                    locationMessage?.let { Text(it, color = muted, fontSize = 11.sp) }
                    Text("إحداثيات الحساب والقبلة (يمكن تعديلها يدويًا)", color = muted, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(latitudeText, { latitudeText = it.take(16) }, label = { Text("خط العرض") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(longitudeText, { longitudeText = it.take(16) }, label = { Text("خط الطول") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    if (prayerSource == PrayerTimeSource.CALCULATED) {
                        Text("طريقة الحساب", color = muted, fontSize = 11.sp)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            PrayerCalculationMethod.values().filter { it != PrayerCalculationMethod.MANUAL }.chunked(2).forEach { row ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    row.forEach { method ->
                                        FilterChip(
                                            selected = calculationMethod == method,
                                            onClick = { calculationMethod = method },
                                            label = { Text(when (method) {
                                                PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY -> "الهيئة المصرية"
                                                PrayerCalculationMethod.UMM_AL_QURA -> "أم القرى"
                                                PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE -> "رابطة العالم الإسلامي"
                                                PrayerCalculationMethod.NORTH_AMERICA -> "أمريكا الشمالية"
                                                PrayerCalculationMethod.KARACHI -> "كراتشي"
                                                PrayerCalculationMethod.MANUAL -> "يدوي"
                                            }, fontSize = 10.sp) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    val livePrayerPreview = remember(
                        prayerSource, calculationMethod, asrMethod, highLatitudeRule,
                        latitudeText, longitudeText, prayerTimeZone,
                        adjustFajr, adjustDhuhr, adjustAsr, adjustMaghrib, adjustIsha,
                        prayerFajr, prayerSunrise, prayerDhuhr, prayerAsr, prayerMaghrib, prayerIsha
                    ) {
                        runCatching {
                            val zone = ZoneId.of(prayerTimeZone)
                            val date = LocalDate.now(zone)
                            if (prayerSource == PrayerTimeSource.CALCULATED) {
                                PrayerTimeCalculator.calculate(
                                    date, zone,
                                    PrayerCoordinates(
                                        requireNotNull(latitudeText.toDoubleOrNull()) { "أدخل خط العرض الصحيح." },
                                        requireNotNull(longitudeText.toDoubleOrNull()) { "أدخل خط الطول الصحيح." }
                                    ),
                                    calculationMethod, asrMethod, highLatitudeRule,
                                    PrayerMinuteAdjustments(
                                        parsePrayerMinuteAdjustment(adjustFajr),
                                        parsePrayerMinuteAdjustment(adjustDhuhr),
                                        parsePrayerMinuteAdjustment(adjustAsr),
                                        parsePrayerMinuteAdjustment(adjustMaghrib),
                                        parsePrayerMinuteAdjustment(adjustIsha)
                                    )
                                )
                            } else {
                                PrayerTimesDay(
                                    date,
                                    LocalTime.parse(prayerFajr),
                                    LocalTime.parse(prayerSunrise),
                                    LocalTime.parse(prayerDhuhr),
                                    LocalTime.parse(prayerAsr),
                                    LocalTime.parse(prayerMaghrib),
                                    LocalTime.parse(prayerIsha),
                                    "جدول يدوي • $prayerLocation"
                                )
                            }
                        }
                    }
                    StudioCard(surface, accent) {
                        Text("معاينة مواقيت اليوم", color = text, fontWeight = FontWeight.Bold)
                        Text(
                            if (prayerSource == PrayerTimeSource.CALCULATED) "تتحدث المعاينة فور تغيير المدينة أو الإحداثيات أو طريقة الحساب أو التصحيحات." else "معاينة الجدول اليدوي قبل الحفظ.",
                            color = muted, fontSize = 10.sp, lineHeight = 15.sp
                        )
                        if (livePrayerPreview.isSuccess) {
                            val day = livePrayerPreview.getOrThrow()
                            val timeFormat = DateTimeFormatter.ofPattern(if (use24HourClock) "HH:mm" else "hh:mm a", Locale("ar", "EG"))
                            listOf(
                                PrayerName.FAJR to day.fajr,
                                PrayerName.SUNRISE to day.sunrise,
                                PrayerName.DHUHR to day.dhuhr,
                                PrayerName.ASR to day.asr,
                                PrayerName.MAGHRIB to day.maghrib,
                                PrayerName.ISHA to day.isha
                            ).chunked(3).forEach { row ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    row.forEach { (name, time) ->
                                        Column(
                                            Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                                .background(background).padding(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(name.arabicLabel, color = muted, fontSize = 10.sp)
                                            Text(time.format(timeFormat), color = text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            Text("تاريخ المعاينة: ${day.date} • ${day.sourceLabel}", color = muted, fontSize = 10.sp)
                        } else {
                            Text(livePrayerPreview.exceptionOrNull()?.message ?: "أكمل بيانات الموقع والأوقات لعرض المعاينة.", color = muted, fontSize = 11.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(prayerFajr, { prayerFajr = it.take(5) }, enabled = prayerSource == PrayerTimeSource.MANUAL, label = { Text("الفجر HH:mm") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(prayerSunrise, { prayerSunrise = it.take(5) }, enabled = prayerSource == PrayerTimeSource.MANUAL, label = { Text("الشروق HH:mm") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(prayerDhuhr, { prayerDhuhr = it.take(5) }, enabled = prayerSource == PrayerTimeSource.MANUAL, label = { Text("الظهر HH:mm") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(prayerAsr, { prayerAsr = it.take(5) }, enabled = prayerSource == PrayerTimeSource.MANUAL, label = { Text("العصر HH:mm") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(prayerMaghrib, { prayerMaghrib = it.take(5) }, enabled = prayerSource == PrayerTimeSource.MANUAL, label = { Text("المغرب HH:mm") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(prayerIsha, { prayerIsha = it.take(5) }, enabled = prayerSource == PrayerTimeSource.MANUAL, label = { Text("العشاء HH:mm") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Text("طريقة العصر", color = muted, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = asrMethod == AsrJuristicMethod.STANDARD, onClick = { asrMethod = AsrJuristicMethod.STANDARD }, label = { Text("شافعي / قياسي") })
                        FilterChip(selected = asrMethod == AsrJuristicMethod.HANAFI, onClick = { asrMethod = AsrJuristicMethod.HANAFI }, label = { Text("حنفي") })
                    }
                    Text("قاعدة خطوط العرض العالية", color = muted, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        HighLatitudeRule.values().forEach { rule ->
                            FilterChip(
                                selected = highLatitudeRule == rule,
                                onClick = { highLatitudeRule = rule },
                                label = { Text(when (rule) {
                                    HighLatitudeRule.MIDDLE_OF_NIGHT -> "منتصف الليل"
                                    HighLatitudeRule.ONE_SEVENTH -> "سبع الليل"
                                    HighLatitudeRule.ANGLE_BASED -> "حسب الزاوية"
                                }, fontSize = 9.sp) }
                            )
                        }
                    }
                    Text("تصحيح دقائق كل صلاة (من -30 إلى +30)", color = muted, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(adjustFajr, { adjustFajr = it.filter { ch -> ch == '-' || ch.isDigit() }.take(3) }, label = { Text("الفجر") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(adjustDhuhr, { adjustDhuhr = it.filter { ch -> ch == '-' || ch.isDigit() }.take(3) }, label = { Text("الظهر") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(adjustAsr, { adjustAsr = it.filter { ch -> ch == '-' || ch.isDigit() }.take(3) }, label = { Text("العصر") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(adjustMaghrib, { adjustMaghrib = it.filter { ch -> ch == '-' || ch.isDigit() }.take(3) }, label = { Text("المغرب") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(adjustIsha, { adjustIsha = it.filter { ch -> ch == '-' || ch.isDigit() }.take(3) }, label = { Text("العشاء") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(use24HourClock, { use24HourClock = it })
                        Text("استخدام نظام 24 ساعة", color = text, fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            runCatching {
                                prayerRepository.save(
                                    PrayerDashboardPreferences(
                                        locationLabel = prayerLocation,
                                        timeZoneId = prayerTimeZone,
                                        source = prayerSource,
                                        calculationMethod = if (prayerSource == PrayerTimeSource.MANUAL) PrayerCalculationMethod.MANUAL else calculationMethod,
                                        asrMethod = asrMethod,
                                        highLatitudeRule = highLatitudeRule,
                                        use24HourClock = use24HourClock,
                                        manualFajr = prayerFajr.takeIf { prayerSource == PrayerTimeSource.MANUAL },
                                        manualSunrise = prayerSunrise.takeIf { prayerSource == PrayerTimeSource.MANUAL },
                                        manualDhuhr = prayerDhuhr.takeIf { prayerSource == PrayerTimeSource.MANUAL },
                                        manualAsr = prayerAsr.takeIf { prayerSource == PrayerTimeSource.MANUAL },
                                        manualMaghrib = prayerMaghrib.takeIf { prayerSource == PrayerTimeSource.MANUAL },
                                        manualIsha = prayerIsha.takeIf { prayerSource == PrayerTimeSource.MANUAL },
                                        latitude = latitudeText.toDoubleOrNull(),
                                        longitude = longitudeText.toDoubleOrNull(),
                                        minuteAdjustments = PrayerMinuteAdjustments(
                                            fajr = parsePrayerMinuteAdjustment(adjustFajr),
                                            dhuhr = parsePrayerMinuteAdjustment(adjustDhuhr),
                                            asr = parsePrayerMinuteAdjustment(adjustAsr),
                                            maghrib = parsePrayerMinuteAdjustment(adjustMaghrib),
                                            isha = parsePrayerMinuteAdjustment(adjustIsha)
                                        )
                                    )
                                )
                                PrayerAlarmScheduler.scheduleUpcoming(context.applicationContext)
                                message = if (prayerSource == PrayerTimeSource.MANUAL) "تم حفظ جدول الصلاة اليدوي." else "تم حفظ إعداد الحساب الفلكي. راجع النتائج مع الجهة المحلية."
                                scope.launch { runCatching { updateAllAzkarWidgets(context) } }
                            }.onFailure { message = it.message ?: "راجع بيانات أوقات الصلاة." }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = prayerSettingsLoadError == null
                    ) { Text("حفظ إعدادات أوقات الصلاة") }
                }
            }
            item {
                StudioCard(surface, accent) {
                    Text("نسخ الويدجت المثبتة", color = text, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    if (widgetIds.isEmpty()) {
                        Text(
                            "لم يتم إضافة ويدجت أذكار إلى الشاشة الرئيسية بعد. أضف الويدجت من قائمة الويدجت في مشغّل الهاتف، ثم ارجع هنا لتخصيص كل نسخة.",
                            color = muted, fontSize = 12.sp, lineHeight = 19.sp
                        )
                    } else {
                        Box {
                            OutlinedButton(onClick = { showWidgetMenu = true }) {
                                Text("معرّف النسخة: ${selectedWidgetId ?: "-"}", color = text)
                            }
                            DropdownMenu(expanded = showWidgetMenu, onDismissRequest = { showWidgetMenu = false }) {
                                widgetIds.forEach { id ->
                                    DropdownMenuItem(
                                        text = { Text("نسخة الويدجت $id") },
                                        onClick = {
                                            selectedWidgetId = id
                                            val loaded = runCatching { configs.load(id) }
                                            configError = loaded.exceptionOrNull()?.message
                                            config = if (loaded.isSuccess) {
                                                loaded.getOrNull() ?: DashboardWidgetConfig(appWidgetId = id).toCanvasComposition()
                                            } else null
                                            showWidgetMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        Text("كل نسخة لها إعداداتها وتجميعتها الخاصة.", color = muted, fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            val manager = AppWidgetManager.getInstance(context)
                            val accepted = runCatching {
                                manager.requestPinAppWidget(
                                    ComponentName(context, AzkarWidgetReceiver::class.java),
                                    null,
                                    null
                                )
                            }.getOrElse {
                                message = "تعذر إرسال طلب إضافة الويدجت: ${it.message ?: "خطأ غير معروف"}"
                                false
                            }
                            if (accepted) {
                                message = "أُرسل طلب إضافة نسخة إلى مشغّل الشاشة. أكمل الموافقة هناك، ثم أعد فتح الاستوديو لتخصيص النسخة الجديدة."
                            } else if (message == null) {
                                message = "لم يقبل مشغّل الشاشة طلب الإضافة. يمكنك إضافة الويدجت من قائمة الويدجت يدويًا."
                            }
                        },
                        enabled = AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("إضافة نسخة جديدة للشاشة الرئيسية")
                    }
                    if (!AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported) {
                        Text(
                            "مشغّل الشاشة لا يدعم طلب الإضافة المباشر؛ استخدم قائمة الويدجت في المشغّل.",
                            color = muted, fontSize = 10.sp
                        )
                    }
                }
            }
            if (configError != null) {
                item {
                    StudioCard(surface, accent) {
                        Text("تعذر قراءة إعدادات هذه النسخة", color = text, fontWeight = FontWeight.Bold)
                        Text(configError.orEmpty(), color = muted, fontSize = 11.sp)
                        Text("لن نعيد تهيئة الإعدادات تلقائيًا حتى لا نفقد بيانات محفوظة.", color = muted, fontSize = 10.sp)
                    }
                }
            }
            if (config != null) {
                item {
                    StudioCard(surface, accent) {
                        Text("التصميم والحجم", color = text, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("اختر مساحة العرض", color = muted, fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            DashboardWidgetLayout.values().forEach { layout ->
                                FilterChip(
                                    selected = config!!.layout == layout,
                                    onClick = { config = config!!.copy(layout = layout) },
                                    label = { Text(when (layout) {
                                        DashboardWidgetLayout.COMPACT -> "مصغّر"
                                        DashboardWidgetLayout.STANDARD -> "متوسط"
                                        DashboardWidgetLayout.EXPANDED -> "موسّع"
                                    }) }
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config!!.followAppTheme, onCheckedChange = { enabled -> config = config!!.copy(followAppTheme = enabled, theme = if (!enabled && config!!.theme == DashboardWidgetTheme.FOLLOW_APP) DashboardWidgetTheme.OBSIDIAN_HALO else config!!.theme) })
                            Column(Modifier.weight(1f)) {
                                Text("استخدام ثيم التطبيق للويدجت", color = text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Text(if (config!!.followAppTheme) "مفعّل افتراضيًا: تتبع الويدجت الثيم وألوانه المخصصة." else "متوقف: تستخدم الويدجت ألوانها المستقلة مع بقاء تخصيصات عناصرها محفوظة.", color = muted, fontSize = 10.sp, lineHeight = 15.sp)
                            }
                        }
                        Text("معرض ثيمات الويدجت", color = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            if (config!!.followAppTheme) "اختر ثيمًا مستقلًا لإيقاف متابعة ثيم التطبيق تلقائيًا، أو اترك الخيار السابق مفعّلًا."
                            else "اختر لوحة ألوان مستقلة؛ كل اختيار له معاينة لونية مباشرة.",
                            color = muted,
                            fontSize = 10.sp
                        )
                            DashboardWidgetTheme.values().filterNot { it == DashboardWidgetTheme.FOLLOW_APP }.chunked(2).forEach { themePair ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    themePair.forEach { theme ->
                                        val themeId = if (theme == DashboardWidgetTheme.PEARL_SAGE) ThemeId.PEARL_AND_SAGE
                                            else runCatching { ThemeId.valueOf(theme.name) }.getOrDefault(ThemeId.OBSIDIAN_HALO)
                                        val colors = AzkarVisualTokens.paletteFor(themeId, previewWidgetDark)
                                        Surface(
                                            onClick = { config = config!!.copy(followAppTheme = false, theme = theme) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (config!!.theme == theme) accent.copy(alpha = .14f) else background,
                                            border = androidx.compose.foundation.BorderStroke(
                                                if (config!!.theme == theme) 2.dp else 1.dp,
                                                if (config!!.theme == theme) accent else muted.copy(alpha = .24f)
                                            )
                                        ) {
                                            Column(Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                                Text(widgetThemeArabicLabel(theme), color = text, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    listOf(colors.background, colors.surface, colors.accent, colors.text).forEach { swatch ->
                                                        Box(Modifier.weight(1f).height(9.dp).clip(RoundedCornerShape(5.dp)).background(swatch))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (themePair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        Text("شفافية وخلفية الويدجت", color = muted, fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            DashboardWidgetBackground.values().forEach { style ->
                                FilterChip(
                                    selected = config!!.backgroundStyle == style,
                                    onClick = { config = config!!.copy(backgroundStyle = style) },
                                    label = { Text(when (style) {
                                        DashboardWidgetBackground.SOLID -> "مصمتة"
                                        DashboardWidgetBackground.GLASS -> "زجاجية"
                                        DashboardWidgetBackground.TRANSPARENT -> "شفافة"
                                    }, fontSize = 10.sp) }
                                )
                            }
                        }
                        if (config!!.backgroundStyle != DashboardWidgetBackground.SOLID) {
                            Text("درجة ظهور الخلفية: ${config!!.backgroundOpacityPercent}%", color = text, fontSize = 11.sp)
                            Slider(
                                value = config!!.backgroundOpacityPercent.toFloat(),
                                onValueChange = { value ->
                                    config = config!!.copy(backgroundOpacityPercent = value.toInt().coerceIn(20, 100))
                                },
                                valueRange = 20f..100f
                            )
                            Text("قد يختلف تأثير الشفافية حسب مشغّل الشاشة الرئيسية. تأثير الزجاج هنا طبقة لونية شبه شفافة وليس تمويهًا حيًا للخلفية.", color = muted, fontSize = 10.sp, lineHeight = 15.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("ضبط التاريخ الهجري: ${config!!.hijriAdjustmentDays} يوم", color = text, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            TextButton(
                                onClick = { config = config!!.copy(hijriAdjustmentDays = (config!!.hijriAdjustmentDays - 1).coerceAtLeast(-2)) },
                                enabled = config!!.hijriAdjustmentDays > -2
                            ) { Text("-") }
                            TextButton(
                                onClick = { config = config!!.copy(hijriAdjustmentDays = (config!!.hijriAdjustmentDays + 1).coerceAtMost(2)) },
                                enabled = config!!.hijriAdjustmentDays < 2
                            ) { Text("+") }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(config!!.useArabicDigits, { config = config!!.copy(useArabicDigits = it) })
                            Text("الأرقام العربية", color = text, fontSize = 12.sp)
                            Spacer(Modifier.width(12.dp))
                            Checkbox(config!!.showSeconds, { config = config!!.copy(showSeconds = it) })
                            Text("إظهار الثواني", color = text, fontSize = 12.sp)
                        }
                    }
                }
                item {
                    StudioCard(surface, accent) {
                        Text("مصنع الويدجت • مساحة التصميم", color = text, fontWeight = FontWeight.Bold)
                        Text("أضف المكونات ثم اسحبها إلى الموضع المناسب.", color = muted, fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(config!!.canvasLayoutMode == WidgetCanvasLayoutMode.SMART_GRID, { config = config!!.copy(canvasLayoutMode = WidgetCanvasLayoutMode.SMART_GRID) }, label = { Text("شبكة ذكية") })
                            FilterChip(config!!.canvasLayoutMode == WidgetCanvasLayoutMode.FREEFORM, { config = config!!.copy(canvasLayoutMode = WidgetCanvasLayoutMode.FREEFORM) }, label = { Text("تحريك حر") })
                            TextButton(onClick = { config = config!!.copy(canvasCompositionEnabled = true, canvasElements = emptyList()); selectedCanvasElementId = null }) { Text("فارغة") }
                        }
                        if (config!!.canvasLayoutMode == WidgetCanvasLayoutMode.FREEFORM) {
                            Text(
                                "التحريك الحر يدعم التداخل والطبقات؛ قد تختلف الأبعاد الظاهرة قليلًا حسب حجم الويدجت ومشغّل الشاشة.",
                                color = muted,
                                fontSize = 10.sp
                            )
                        }
                        WidgetFactoryCanvas(config!!.canvasElements, selectedCanvasElementId, accent, text, muted,
                            layoutMode = config!!.canvasLayoutMode,
                            contentItems = contentItems,
                            onSelect = { selectedCanvasElementId = it },
                            onMove = { id, dx, dy -> config = config!!.copy(canvasElements = config!!.canvasElements.map { e ->
                                if (e.id == id) e.copy(x = (e.x + dx).coerceIn(0, 100 - e.width), y = (e.y + dy).coerceIn(0, 100 - e.height)) else e
                            }) })
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("إضافة مكونات", color = text, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("المضاف: ${config!!.canvasElements.size}", color = accent, fontSize = 10.sp)
                            Text(
                                "المتاح: ${(WidgetCanvasLayoutEngine.MAX_CANVAS_ELEMENTS - config!!.canvasElements.size).coerceAtLeast(0)} من 24 • النسخ والإضافة يتوقفان عند الامتلاء",
                                color = muted,
                                fontSize = 10.sp
                            )
                        }
                        WidgetCanvasElementKind.values().toList().chunked(2).forEach { kinds ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                kinds.forEach { kind ->
                                    OutlinedButton(
                                        onClick = {
                                            val added = WidgetCanvasLayoutEngine.createNextElement(
                                                config!!.canvasElements,
                                                kind,
                                                UUID.randomUUID().toString()
                                            )
                                            if (added != null) {
                                                config = config!!.copy(
                                                    canvasCompositionEnabled = true,
                                                    canvasElements = config!!.canvasElements + added
                                                )
                                                selectedCanvasElementId = added.id
                                            }
                                        },
                                        enabled = config!!.canvasElements.size < WidgetCanvasLayoutEngine.MAX_CANVAS_ELEMENTS,
                                        modifier = Modifier.weight(1f)
                                    ) { Text(canvasElementLabel(kind), fontSize = 10.sp) }
                                }
                            }
                        }
                        val selected = config!!.canvasElements.firstOrNull { it.id == selectedCanvasElementId }
                        if (selected != null) {
                            HorizontalDivider(color = accent.copy(alpha = .2f))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("خصائص العنصر المحدد", color = accent, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                                TextButton(
                                    enabled = config!!.canvasElements.size < WidgetCanvasLayoutEngine.MAX_CANVAS_ELEMENTS,
                                    onClick = {
                                        val placement = WidgetCanvasLayoutEngine.createNextElement(
                                            config!!.canvasElements,
                                            selected.kind,
                                            UUID.randomUUID().toString()
                                        )
                                        if (placement != null) {
                                            val copy = selected.copy(
                                                id = placement.id,
                                                x = placement.x,
                                                y = placement.y,
                                                width = placement.width,
                                                height = placement.height,
                                                zIndex = placement.zIndex
                                            )
                                            config = config!!.copy(canvasElements = config!!.canvasElements + copy)
                                            selectedCanvasElementId = copy.id
                                        }
                                    }
                                ) { Text("نسخ") }
                                TextButton(onClick = {
                                    config = config!!.copy(canvasElements = config!!.canvasElements.filterNot { it.id == selected.id })
                                    selectedCanvasElementId = null
                                }) { Text("حذف") }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextButton(
                                    onClick = { config = config!!.copy(canvasElements = WidgetCanvasLayoutEngine.moveLayer(config!!.canvasElements, selected.id, 1)) },
                                    enabled = config!!.canvasElements.any { it.zIndex > selected.zIndex }
                                ) { Text("إحضار للأمام") }
                                TextButton(
                                    onClick = { config = config!!.copy(canvasElements = WidgetCanvasLayoutEngine.moveLayer(config!!.canvasElements, selected.id, -1)) },
                                    enabled = config!!.canvasElements.any { it.zIndex < selected.zIndex }
                                ) { Text("إرسال للخلف") }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(selected.visible, { visible -> config = config!!.copy(canvasElements = config!!.canvasElements.map { if (it.id == selected.id) it.copy(visible = visible) else it }) })
                                Text("إظهار العنصر", color = text)
                            }
                            OutlinedTextField(
                                value = canvasTextColorDraft.ifBlank { selected.textColorArgb?.let { "#%06X".format(Locale.ROOT, it and 0xFFFFFF) }.orEmpty() },
                                onValueChange = { raw ->
                                    canvasTextColorDraft = raw.take(7)
                                    val parsed = raw.trim().removePrefix("#").takeIf { it.length == 6 }?.toLongOrNull(16)
                                    if (parsed != null) config = config!!.copy(canvasElements = config!!.canvasElements.map {
                                        if (it.id == selected.id) it.copy(textColorArgb = (0xFF000000L or parsed).toInt()) else it
                                    })
                                },
                                label = { Text("لون النص • HEX") },
                                placeholder = { Text("#FFD700") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = canvasBackgroundColorDraft.ifBlank { selected.backgroundColorArgb?.let { "#%06X".format(Locale.ROOT, it and 0xFFFFFF) }.orEmpty() },
                                onValueChange = { raw ->
                                    canvasBackgroundColorDraft = raw.take(7)
                                    val parsed = raw.trim().removePrefix("#").takeIf { it.length == 6 }?.toLongOrNull(16)
                                    if (parsed != null) config = config!!.copy(canvasElements = config!!.canvasElements.map {
                                        if (it.id == selected.id) it.copy(backgroundColorArgb = (0xFF000000L or parsed).toInt()) else it
                                    })
                                },
                                label = { Text("لون الخلفية • HEX") },
                                placeholder = { Text("#101010") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("ألوان سريعة للنص", color = muted, fontSize = 10.sp)
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("#C2933B", "#1B664D", "#F6F4EF", "#FFFFFF", "#171717", "#74A9CF", "#D98B9B").forEach { hex ->
                                    FilterChip(
                                        selected = selected.textColorArgb == runCatching { android.graphics.Color.parseColor(hex) }.getOrNull(),
                                        onClick = {
                                            val argb = android.graphics.Color.parseColor(hex)
                                            config = config!!.copy(canvasElements = config!!.canvasElements.map { if (it.id == selected.id) it.copy(textColorArgb = argb) else it })
                                        },
                                        label = { Text(hex, fontSize = 9.sp) }
                                    )
                                }
                            }
                            Text("ألوان سريعة للخلفية", color = muted, fontSize = 10.sp)
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("#101010", "#144D3A", "#F6F4EF", "#FFFFFF", "#252525", "#DDEBF2", "#E9DCC7").forEach { hex ->
                                    FilterChip(
                                        selected = selected.backgroundColorArgb == runCatching { android.graphics.Color.parseColor(hex) }.getOrNull(),
                                        onClick = {
                                            val argb = android.graphics.Color.parseColor(hex)
                                            config = config!!.copy(canvasElements = config!!.canvasElements.map { if (it.id == selected.id) it.copy(backgroundColorArgb = argb) else it })
                                        },
                                        label = { Text(hex, fontSize = 9.sp) }
                                    )
                                }
                            }
                            TextButton(onClick = {
                                config = config!!.copy(canvasElements = config!!.canvasElements.map {
                                    if (it.id == selected.id) it.copy(textColorArgb = null, backgroundColorArgb = null) else it
                                })
                                canvasTextColorDraft = ""
                                canvasBackgroundColorDraft = ""
                            }) { Text("استعادة ألوان الثيم") }
                            Text("خطوط العنصر المحدد", color = text, fontWeight = FontWeight.SemiBold)
                            Text("يمكنك تخصيص الخط لهذا العنصر فقط، أو تركه يتبع خطوط الويدجت العامة.", color = muted, fontSize = 10.sp)
                            WidgetFontSelector(
                                "الخط العربي للعنصر",
                                selected.arabicFontFamily ?: config!!.arabicFontFamily ?: WidgetFontPreset.ARABIC_KUFI,
                                arabicWidgetFontOptions,
                                true
                            ) { preset ->
                                config = config!!.copy(canvasElements = config!!.canvasElements.map {
                                    if (it.id == selected.id) it.copy(arabicFontFamily = preset) else it
                                })
                            }
                            WidgetFontSelector(
                                "الخط الإنجليزي للعنصر",
                                selected.latinFontFamily ?: config!!.latinFontFamily ?: WidgetFontPreset.LATIN_SANS,
                                latinWidgetFontOptions,
                                false
                            ) { preset ->
                                config = config!!.copy(canvasElements = config!!.canvasElements.map {
                                    if (it.id == selected.id) it.copy(latinFontFamily = preset) else it
                                })
                            }
                            TextButton(onClick = {
                                config = config!!.copy(canvasElements = config!!.canvasElements.map {
                                    if (it.id == selected.id) it.copy(arabicFontFamily = null, latinFontFamily = null) else it
                                })
                            }) { Text("استخدام خطوط الويدجت العامة") }
                            if (selected.kind == WidgetCanvasElementKind.FREE_TEXT) {
                                OutlinedTextField(
                                    value = selected.text.orEmpty(),
                                    onValueChange = { value -> config = config!!.copy(canvasElements = config!!.canvasElements.map { if (it.id == selected.id) it.copy(text = value.take(10_000)) else it }) },
                                    label = { Text("النص المعروض") },
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 2
                                )
                            }
                            LaunchedEffect(selected.id, selected.contentId) {
                                val reference = selected.contentId?.takeIf { it.startsWith("quran:") }
                                val parts = reference?.removePrefix("quran:")?.split(":")
                                if (parts?.size == 2) {
                                    parts[0].toIntOrNull()?.takeIf { it in 1..114 }?.let { quranSurah = it }
                                    parts[1].toIntOrNull()?.takeIf { it > 0 }?.let { quranAyah = it }
                                }
                            }
                            if (selected.kind == WidgetCanvasElementKind.DHIKR_STATIC) {
                                val choices = contentItems.filter { it.kind == WidgetContentKind.DHIKR }
                                Box {
                                    OutlinedButton(onClick = { showCanvasContentMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                        val chosen = choices.firstOrNull { it.id == selected.contentId }
                                        Text(if (chosen == null) "اختيار ذكر محفوظ" else "الذكر: ${chosen.title}", maxLines = 1)
                                    }
                                    DropdownMenu(expanded = showCanvasContentMenu, onDismissRequest = { showCanvasContentMenu = false }) {
                                        choices.forEach { item ->
                                            DropdownMenuItem(text = { Text(item.title, maxLines = 1) }, onClick = {
                                                config = config!!.copy(canvasElements = config!!.canvasElements.map {
                                                    if (it.id == selected.id) it.copy(contentId = item.id, text = null) else it
                                                })
                                                showCanvasContentMenu = false
                                            })
                                        }
                                    }
                                }
                                if (choices.isEmpty()) Text("أضف ذكرًا إلى مكتبة المحتوى أولًا.", color = muted, fontSize = 10.sp)
                            }
                            if (selected.kind == WidgetCanvasElementKind.QURAN_VERSE) {
                                val installed = quranPackage
                                if (quranPackageLoading) {
                                    Text("جارٍ فحص حزمة المصحف المثبّتة…", color = muted, fontSize = 11.sp)
                                } else if (installed == null) {
                                    Text("لا توجد حزمة مصحف مثبتة. نزّل حزمة حفص وثبّتها من مركز التنزيلات أولًا. لن يُحفظ نص قرآني يدوي.", color = muted, fontSize = 11.sp, lineHeight = 17.sp)
                                    quranPackageError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 9.sp) }
                                } else {
                                    val surahName = installed.surahArabicNames[quranSurah] ?: "السورة"
                                    val ayahCount = installed.ayahs.count { it.surahNumber == quranSurah }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Box(Modifier.weight(1f)) {
                                            OutlinedButton(onClick = { showQuranSurahMenu = true }, modifier = Modifier.fillMaxWidth()) { Text("${quranSurah}. ${surahName}", maxLines = 1) }
                                            DropdownMenu(expanded = showQuranSurahMenu, onDismissRequest = { showQuranSurahMenu = false }) {
                                                (1..114).forEach { number ->
                                                    DropdownMenuItem(text = { Text("${number}. ${installed.surahArabicNames[number].orEmpty()}") }, onClick = {
                                                        quranSurah = number; quranAyah = 1; showQuranSurahMenu = false
                                                    })
                                                }
                                            }
                                        }
                                        Box(Modifier.weight(1f)) {
                                            OutlinedButton(onClick = { showQuranAyahMenu = true }, modifier = Modifier.fillMaxWidth()) { Text("الآية: ${quranAyah}", maxLines = 1) }
                                            DropdownMenu(expanded = showQuranAyahMenu, onDismissRequest = { showQuranAyahMenu = false }) {
                                                (1..ayahCount.coerceAtLeast(1)).forEach { number ->
                                                    DropdownMenuItem(text = { Text("الآية ${number}") }, onClick = { quranAyah = number; showQuranAyahMenu = false })
                                                }
                                            }
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            config = config!!.copy(canvasElements = config!!.canvasElements.map {
                                                if (it.id == selected.id) it.copy(contentId = "quran:${quranSurah}:${quranAyah}", text = null) else it
                                            })
                                            message = "تم ربط الويدجت بالآية المختارة من حزمة المصحف."
                                        },
                                        enabled = installed.ayahs.any { it.surahNumber == quranSurah && it.ayahNumber == quranAyah },
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text("ربط الآية بالويدجت") }
                                    val linked = selected.contentId?.removePrefix("quran:")?.split(":")?.mapNotNull { it.toIntOrNull() }
                                    if (linked?.size == 2) Text("المرجع الحالي: ${installed.surahArabicNames[linked[0]].orEmpty()} • آية ${linked[1]}", color = accent, fontSize = 10.sp)
                                }
                            }
                            if (selected.kind == WidgetCanvasElementKind.DHIKR_COUNTER) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = selected.useDailyPlanAdhkar,
                                        onCheckedChange = { enabled ->
                                            config = config!!.copy(canvasElements = config!!.canvasElements.map {
                                                if (it.id == selected.id) it.copy(useDailyPlanAdhkar = enabled) else it
                                            })
                                        }
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text("ربط تلقائي بالخطة اليومية", color = text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Text("يقرأ أذكار اليوم ويحدّث سجل الخطة نفسه.", color = muted, fontSize = 10.sp)
                                    }
                                }
                                val linkedIds = selected.linkedPlacementIds.ifEmpty { selected.linkedPlacementId?.let(::listOf).orEmpty() }
                                if (!selected.useDailyPlanAdhkar) Box {
                                    OutlinedButton(onClick = { showDhikrMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                        Text("الأذكار/المجموعات المرتبطة: ${linkedIds.size}", maxLines = 1)
                                    }
                                    DropdownMenu(expanded = showDhikrMenu, onDismissRequest = { showDhikrMenu = false }) {
                                        savedDhikrGroups.forEach { group ->
                                            val groupPlacementIds = adhkarOptions.filter { it.canonicalDhikrId in group.dhikrIds }.distinctBy { it.canonicalDhikrId }.map { it.id }
                                            DropdownMenuItem(
                                                text = { Text("مجموعة: ${group.name} (${groupPlacementIds.size})") },
                                                onClick = {
                                                    val next = (linkedIds + groupPlacementIds).distinctBy { placementId ->
                                                        adhkarOptions.firstOrNull { it.id == placementId }?.canonicalDhikrId ?: placementId
                                                    }.take(80)
                                                    config = config!!.copy(canvasElements = config!!.canvasElements.map {
                                                        if (it.id == selected.id) it.copy(linkedPlacementId = next.firstOrNull(), linkedPlacementIds = next) else it
                                                    })
                                                }
                                            )
                                        }
                                        Divider()
                                        adhkarOptions.forEach { item ->
                                            val checked = item.id in linkedIds
                                            DropdownMenuItem(
                                                text = { Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Checkbox(checked = checked, onCheckedChange = null)
                                                    Text(item.title, maxLines = 1)
                                                } },
                                                onClick = {
                                                    val next = if (checked) linkedIds - item.id else (linkedIds + item.id).distinctBy { placementId ->
                                                        adhkarOptions.firstOrNull { it.id == placementId }?.canonicalDhikrId ?: placementId
                                                    }.take(80)
                                                    config = config!!.copy(canvasElements = config!!.canvasElements.map {
                                                        if (it.id == selected.id) it.copy(linkedPlacementId = next.firstOrNull(), linkedPlacementIds = next) else it
                                                    })
                                                }
                                            )
                                        }
                                    }
                                }
                                if (!selected.useDailyPlanAdhkar) {
                                    Text("كل ذكر يحتفظ بعدّاده المستقل؛ يمكنك إضافة مجموعة محفوظة أو اختيار أذكار متعددة.", color = muted, fontSize = 10.sp)
                                } else {
                                    Text("يستخدم إسقاط V2 لليوم التشغيلي وسجل التكرارات المؤرخ مع سياق المجموعة.", color = accent, fontSize = 10.sp)
                                }
                            }
                            if (selected.kind == WidgetCanvasElementKind.DHIKR_ROTATING) {
                                Text("مدة التبديل: ${selected.rotationIntervalSeconds / 60} دقيقة", color = muted, fontSize = 10.sp)
                                Slider(
                                    value = selected.rotationIntervalSeconds.toFloat().coerceIn(900f, 86_400f),
                                    onValueChange = { value -> config = config!!.copy(canvasElements = config!!.canvasElements.map {
                                        if (it.id == selected.id) it.copy(rotationIntervalSeconds = (value.toInt() / 900 * 900).coerceIn(900, 86_400)) else it
                                    }) },
                                    valueRange = 900f..86_400f,
                                    steps = 94
                                )
                            }
                            Text("حجم الخط", color = muted)
                            Slider(selected.fontSizeSp.toFloat(), { v -> config = config!!.copy(canvasElements = config!!.canvasElements.map { if (it.id == selected.id) it.copy(fontSizeSp = v.toInt()) else it }) }, valueRange = 8f..64f)
                            Text("الشفافية", color = muted)
                            Slider(selected.opacityPercent.toFloat(), { v -> config = config!!.copy(canvasElements = config!!.canvasElements.map { if (it.id == selected.id) it.copy(opacityPercent = v.toInt()) else it }) }, valueRange = 0f..100f)
                            Text("العرض", color = muted)
                            Slider(selected.width.toFloat(), { v -> config = config!!.copy(canvasElements = config!!.canvasElements.map { if (it.id == selected.id) it.copy(width = v.toInt().coerceIn(10, 100 - it.x)) else it }) }, valueRange = 10f..100f)
                            Text("الارتفاع", color = muted)
                            Slider(selected.height.toFloat(), { v -> config = config!!.copy(canvasElements = config!!.canvasElements.map { if (it.id == selected.id) it.copy(height = v.toInt().coerceIn(8, 100 - it.y)) else it }) }, valueRange = 8f..100f)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(config!!.motionEnabled, { config = config!!.copy(motionEnabled = it) })
                            Text("التبديل الدوري للمحتوى", color = text)
                            Text(
                                if (config!!.motionEnabled) "تتغير الأذكار تلقائيًا حسب المدة المحددة (كل 15 دقيقة كحد أدنى)." else "التبديل متوقف؛ سيبقى أول ذكر في القائمة ظاهرًا.",
                                color = muted,
                                fontSize = 10.sp
                            )
                        }
                        Text("خطوط الويدجت", color = text, fontWeight = FontWeight.Bold)
                        Text("اختيارات فعلية من خطوط النظام؛ تُطبّق تلقائيًا حسب لغة النص داخل الويدجت.", color = muted, fontSize = 11.sp)
                        WidgetFontSelector("الخط العربي", config!!.arabicFontFamily ?: WidgetFontPreset.ARABIC_KUFI, arabicWidgetFontOptions, true) { config = config!!.copy(arabicFontFamily = it) }
                        WidgetFontSelector("الخط الإنجليزي", config!!.latinFontFamily ?: WidgetFontPreset.LATIN_SANS, latinWidgetFontOptions, false) { config = config!!.copy(latinFontFamily = it) }
                    }
                }
                item {
                    StudioCard(surface, accent) {
                        Text("مكتبة التصميمات المستقلة", color = text, fontWeight = FontWeight.Bold)
                        Text("احفظ التصميم مرة واحدة، ثم طبّقه على أي ويدجت مثبّت. المكتبة منفصلة عن معرّفات الويدجتات.", color = muted, fontSize = 11.sp)
                        OutlinedTextField(
                            value = designNameDraft,
                            onValueChange = { designNameDraft = it.take(60) },
                            label = { Text("اسم التصميم") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                runCatching {
                                    val current = config ?: error("لا توجد لوحة حالية للحفظ")
                                    val design = WidgetDesign(
                                        id = UUID.randomUUID().toString(),
                                        name = designNameDraft.trim(),
                                        config = current.copy(appWidgetId = 0)
                                    )
                                    designRepository.save(design)
                                    savedDesigns = designRepository.loadAll()
                                    designLibraryError = null
                                }.onFailure { designLibraryError = it.message ?: "تعذر حفظ التصميم" }
                            },
                            enabled = config != null && designNameDraft.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("حفظ التصميم الحالي") }
                        designLibraryError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                        if (savedDesigns.isEmpty()) {
                            Text("لا توجد تصميمات محفوظة بعد.", color = muted, fontSize = 11.sp)
                        } else {
                            savedDesigns.forEach { design ->
                                Divider(color = muted.copy(alpha = 0.2f))
                                Text(design.name, color = text, fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(
                                        onClick = {
                                            val targetId = selectedWidgetId
                                            if (targetId != null) {
                                                config = design.config.copy(appWidgetId = targetId)
                                                selectedCanvasElementId = null
                                                designLibraryError = null
                                            } else designLibraryError = "أضف ويدجت إلى الشاشة الرئيسية أولًا لتطبيق التصميم."
                                        },
                                        enabled = selectedWidgetId != null
                                    ) { Text("تطبيق") }
                                    TextButton(onClick = {
                                        runCatching {
                                            designRepository.save(
                                                design.copy(id = UUID.randomUUID().toString(), name = "${design.name} - نسخة")
                                            )
                                            savedDesigns = designRepository.loadAll()
                                            designLibraryError = null
                                        }.onFailure { designLibraryError = it.message ?: "تعذر تكرار التصميم" }
                                    }) { Text("تكرار") }
                                    TextButton(onClick = {
                                        runCatching {
                                            val current = config ?: error("لا توجد لوحة حالية")
                                            designRepository.save(design.copy(config = current.copy(appWidgetId = 0)))
                                            savedDesigns = designRepository.loadAll()
                                            designLibraryError = null
                                        }.onFailure { designLibraryError = it.message ?: "تعذر تحديث التصميم" }
                                    }, enabled = config != null) { Text("تحديث من الحالي") }
                                    TextButton(onClick = {
                                        runCatching {
                                            designRepository.delete(design.id)
                                            savedDesigns = designRepository.loadAll()
                                            designLibraryError = null
                                        }.onFailure { designLibraryError = it.message ?: "تعذر حذف التصميم" }
                                    }) { Text("حذف") }
                                }
                            }
                        }
                    }
                }
                item {
                    StudioCard(surface, accent) {
                        Text("النصوص المختارة", color = text, fontWeight = FontWeight.Bold)
                        if (contentItems.isEmpty()) {
                            Text("أضف آية أو ذكرًا أو نص تذكير مستقلًا من القسم التالي.", color = muted, fontSize = 11.sp)
                        }
                        contentItems.forEach { item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = item.id in config!!.selectedContentIds,
                                    onCheckedChange = { checked ->
                                        val selected = if (checked) config!!.selectedContentIds + item.id
                                            else config!!.selectedContentIds - item.id
                                        config = config!!.copy(selectedContentIds = selected.distinct().take(8))
                                    }
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(item.title.ifBlank { kindLabel(item.kind) }, color = text, fontSize = 12.sp)
                                    Text(item.body, color = muted, fontSize = 10.sp, maxLines = 2)
                                }
                            }
                        }
                    }
                }
                item {
                    StudioCard(surface, accent) {
                        Text("معاينة توزيع التصميم", color = text, fontWeight = FontWeight.Bold)
                        Text("معاينة شكلية للمحتوى والألوان والإحداثيات؛ القيم الحية تُحسم عند عرض الويدجت على الشاشة الرئيسية.", color = muted, fontSize = 10.sp)
                        WidgetFactoryCanvas(
                            elements = config!!.canvasElements,
                            selectedElementId = selectedCanvasElementId,
                            accent = accent,
                            text = text,
                            muted = muted,
                            layoutMode = config!!.canvasLayoutMode,
                            contentItems = contentItems,
                            onSelect = { selectedCanvasElementId = it },
                            onMove = { id, dx, dy ->
                                config = config!!.copy(canvasElements = config!!.canvasElements.map { element ->
                                    if (element.id == id) element.copy(
                                        x = (element.x + dx).coerceIn(0, 100 - element.width),
                                        y = (element.y + dy).coerceIn(0, 100 - element.height)
                                    ) else element
                                })
                            },
                            canvasHeight = 180.dp
                        )
                        Text("المعاينة تمثل توزيع اللوحة؛ العرض النهائي يتأثر بمقاس الويدجت ومشغّل الشاشة.", color = muted, fontSize = 10.sp)
                    }
                }
                item {
                    Button(
                        onClick = {
                            runCatching {
                                configs.save(config!!)
                                message = "تم حفظ إعدادات النسخة ${config!!.appWidgetId}."
                                scope.launch { runCatching { updateAllAzkarWidgets(context) } }
                            }.onFailure { message = it.message ?: "تعذر حفظ إعدادات الويدجت." }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("حفظ إعدادات هذه النسخة") }
                    Text(
                        "يُحفظ التصميم لكل ويدجت بشكل مستقل، ثم تُرسل إعداداته إلى الويدجت المثبت على الشاشة الرئيسية.",
                        color = muted, fontSize = 10.sp, lineHeight = 16.sp
                    )
                }
            }
            item {
                StudioCard(surface, accent) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("مكتبة النصوص المستقلة", color = text, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { openEditor(null) }, enabled = contentLoadError == null) {
                            Icon(Icons.Default.Add, contentDescription = "إضافة نص", tint = if (contentLoadError == null) accent else muted)
                        }
                    }
                    Text("آيات ونصوص وأذكار شخصية؛ لا تُغيّر مكتبة الأذكار أو العداد.", color = muted, fontSize = 11.sp)
                    if (contentLoadError != null) {
                        Text("تعذر قراءة المكتبة المحفوظة. لم نحذف أي بيانات؛ أعد المحاولة قبل تعديل المحتوى.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                        OutlinedButton(onClick = { refreshItems() }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("إعادة قراءة المكتبة")
                        }
                    }
                    contentItems.forEach { item ->
                        HorizontalDivider(color = accent.copy(alpha = .16f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
                                Text(item.title.ifBlank { kindLabel(item.kind) }, color = text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text(item.body, color = muted, fontSize = 11.sp, maxLines = 3)
                                item.sourceOrReference?.let { Text(it, color = accent, fontSize = 10.sp) }
                            }
                            IconButton(onClick = {
                                library.upsert(item.copy(isPinned = !item.isPinned, updatedAtEpochMillis = System.currentTimeMillis()))
                                refreshItems()
                                scope.launch { runCatching { updateAllAzkarWidgets(context) } }
                            }) { Icon(Icons.Default.PushPin, contentDescription = "تثبيت", tint = if (item.isPinned) accent else muted) }
                            IconButton(onClick = { moveItem(item, -1) }) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = "لأعلى", tint = accent)
                            }
                            IconButton(onClick = { moveItem(item, 1) }) {
                                Icon(Icons.Default.ArrowDownward, contentDescription = "لأسفل", tint = accent)
                            }
                            IconButton(onClick = { openEditor(item) }) {
                                Icon(Icons.Default.Edit, contentDescription = "تعديل", tint = accent)
                            }
                            IconButton(onClick = {
                                library.delete(item.id)
                                config = config?.copy(selectedContentIds = config!!.selectedContentIds - item.id)
                                config?.let { runCatching { configs.save(it) } }
                                refreshItems()
                                scope.launch { runCatching { updateAllAzkarWidgets(context) } }
                            }) { Icon(Icons.Default.Delete, contentDescription = "حذف", tint = muted) }
                        }
                    }
                }
            }
        }
    }

    if (message != null) {
        AlertDialog(
            onDismissRequest = { message = null },
            confirmButton = { TextButton(onClick = { message = null }) { Text("حسنًا") } },
            text = { Text(message.orEmpty()) }
        )
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(if (editingItem == null) "إضافة نص مستقل" else "تعديل النص") },
            text = {
                Column(Modifier.heightIn(max = 480.dp).widthIn(max = 520.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        WidgetContentKind.values().filter { it != WidgetContentKind.QURAN_VERSE }.forEach { kind ->
                            FilterChip(
                                selected = editorKind == kind,
                                onClick = { editorKind = kind },
                                label = { Text(kindLabel(kind), fontSize = 10.sp) }
                            )
                        }
                    }
                    OutlinedTextField(editorTitle, { editorTitle = it.take(120) }, label = { Text("العنوان (اختياري)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        editorBody, { editorBody = it.take(10_000) },
                        label = { Text("النص كما تريد عرضه") },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                        minLines = 4
                    )
                    OutlinedTextField(editorReference, { editorReference = it.take(500) }, label = { Text("المصدر أو المرجع (اختياري)") }, modifier = Modifier.fillMaxWidth())
                    if (editorKind == WidgetContentKind.QURAN_VERSE) {
                        Text("إضافة آيات حرة متوقفة. اختر السورة والآية من حزمة المصحف المثبّتة داخل إعدادات عنصر القرآن.", color = muted, fontSize = 10.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = editorBody.isNotBlank() && editorKind != WidgetContentKind.QURAN_VERSE,
                    onClick = {
                        val old = editingItem
                        val now = System.currentTimeMillis()
                        runCatching {
                            library.upsert(
                                WidgetContentItem(
                                    id = old?.id ?: UUID.randomUUID().toString(),
                                    kind = editorKind,
                                    title = editorTitle.trim(),
                                    body = editorBody,
                                    sourceOrReference = editorReference.takeIf { it.isNotBlank() },
                                    createdAtEpochMillis = old?.createdAtEpochMillis ?: now,
                                    updatedAtEpochMillis = now,
                                    isPinned = old?.isPinned ?: false,
                                    sortOrder = old?.sortOrder ?: contentItems.size
                                )
                            )
                            refreshItems()
                            scope.launch { runCatching { updateAllAzkarWidgets(context) } }
                            showEditor = false
                        }.onFailure { message = it.message ?: "تعذر حفظ النص." }
                    }
                ) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text("إلغاء") } }
        )
    }
}



@Composable
private fun WidgetFactoryCanvas(
    elements: List<WidgetCanvasElement>,
    selectedElementId: String?,
    accent: Color,
    text: Color,
    muted: Color,
    layoutMode: WidgetCanvasLayoutMode,
    contentItems: List<WidgetContentItem> = emptyList(),
    onSelect: (String) -> Unit,
    onMove: (String, Int, Int) -> Unit,
    canvasHeight: androidx.compose.ui.unit.Dp = 260.dp
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().height(canvasHeight)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black.copy(alpha = .16f))
            .border(1.dp, accent.copy(alpha = .42f), RoundedCornerShape(18.dp))
    ) {
        val density = LocalDensity.current
        val canvasHeightPx = maxHeight
        val visibleElements = elements.filter { it.visible }
        val rows = WidgetCanvasLayoutEngine.arrange(visibleElements, layoutMode)
        if (visibleElements.isEmpty()) {
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Default.Add, contentDescription = null, tint = accent)
                Text("لوحة فارغة • أضف أول مكوّن", color = text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("يمكنك ترتيب العناصر داخل هذه المساحة", color = muted, fontSize = 10.sp)
            }
        } else {
            var previousBottom = 0
            Column(Modifier.fillMaxSize()) {
                rows.forEach { row ->
                    val gap = (row.top - previousBottom).coerceAtLeast(0)
                    if (gap > 0) Spacer(Modifier.height(canvasHeightPx * (gap / 100f)))
                    previousBottom = maxOf(previousBottom, row.top + row.height)
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth().height(canvasHeightPx * (row.height / 100f))
                    ) {
                        row.elements.sortedWith(compareBy<WidgetCanvasElement> { it.zIndex }.thenBy { it.id }).forEach { element ->
                            val selected = element.id == selectedElementId
                            Box(
                                modifier = Modifier
                                    .offset(
                                        x = maxWidth * (element.x / 100f),
                                        y = canvasHeightPx * ((element.y - row.top).coerceAtLeast(0) / 100f)
                                    )
                                    .width(maxWidth * (element.width / 100f))
                                    .height(canvasHeightPx * (element.height / 100f))
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        (element.backgroundColorArgb?.let(::Color) ?: accent.copy(alpha = if (selected) .30f else .16f))
                                            .copy(alpha = (element.opacityPercent / 100f).coerceIn(0f, 1f))
                                    )
                                    .border(
                                        if (selected) 2.dp else 1.dp,
                                        (element.textColorArgb?.let(::Color) ?: accent).copy(alpha = .72f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .pointerInput(element.id, maxWidth, maxHeight) {
                                        detectDragGestures { change, dragAmount ->
                                            change.consume()
                                            val dx = (dragAmount.x / density.density / maxWidth.value * 100f).roundToInt()
                                            val dy = (dragAmount.y / density.density / canvasHeightPx.value * 100f).roundToInt()
                                            if (dx != 0 || dy != 0) onMove(element.id, dx, dy)
                                        }
                                    }
                                    .clickable { onSelect(element.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                val previewText = when (element.kind) {
                                    WidgetCanvasElementKind.FREE_TEXT -> element.text?.take(64) ?: "نص مخصص"
                                    WidgetCanvasElementKind.DHIKR_STATIC -> contentItems.firstOrNull { it.id == element.contentId }?.body?.take(64)
                                        ?: element.text?.take(64) ?: "ذكر محفوظ"
                                    WidgetCanvasElementKind.DHIKR_COUNTER -> if (element.useDailyPlanAdhkar) "عداد الخطة اليومية" else "عداد الأذكار"
                                    WidgetCanvasElementKind.DHIKR_ROTATING -> "ذكر متغير"
                                    WidgetCanvasElementKind.QURAN_VERSE -> "آية قرآنية"
                                    WidgetCanvasElementKind.CLOCK -> "١٢:٣٠"
                                    WidgetCanvasElementKind.WEEKDAY -> "الجمعة"
                                    WidgetCanvasElementKind.GREGORIAN_DATE -> "التاريخ الميلادي"
                                    WidgetCanvasElementKind.HIJRI_DATE -> "التاريخ الهجري"
                                    WidgetCanvasElementKind.CALENDAR_MONTH -> "التقويم الشهري"
                                    WidgetCanvasElementKind.PRAYER_TIMES -> "الفجر • الظهر • العصر"
                                    WidgetCanvasElementKind.NEXT_PRAYER -> "الصلاة القادمة"
                                    WidgetCanvasElementKind.COUNTDOWN -> "الوقت المتبقي"
                                    WidgetCanvasElementKind.QURAN_PROGRESS -> "ورد القرآن"
                                    WidgetCanvasElementKind.QIBLA -> "اتجاه القبلة"
                                    WidgetCanvasElementKind.WEATHER -> "الطقس"
                                    WidgetCanvasElementKind.BATTERY -> "البطارية"
                                    WidgetCanvasElementKind.PRAYER_ACCOUNTABILITY -> "متابعة الصلاة"
                                    WidgetCanvasElementKind.SELECTED_CONTENT -> "محتوى مختار"
                                    WidgetCanvasElementKind.DIVIDER -> "فاصل"
                                    WidgetCanvasElementKind.SPACER -> "مسافة"
                                }
                                val previewOpacity = (element.opacityPercent / 100f).coerceIn(0f, 1f)
                                val previewTextColor = element.textColorArgb?.let(::Color) ?: text
                                val previewBackground = element.backgroundColorArgb?.let(::Color)
                                    ?: accent.copy(alpha = if (selected) .30f else .16f)
                                if (previewText.isNotBlank()) {
                                    Text(
                                        previewText,
                                        color = previewTextColor.copy(alpha = previewOpacity),
                                        fontSize = element.fontSizeSp.coerceIn(8, 18).sp,
                                        maxLines = 2,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun canvasElementLabel(kind: WidgetCanvasElementKind): String = when (kind) {
    WidgetCanvasElementKind.CLOCK -> "الساعة"
    WidgetCanvasElementKind.WEEKDAY -> "اليوم"
    WidgetCanvasElementKind.GREGORIAN_DATE -> "التاريخ الميلادي"
    WidgetCanvasElementKind.HIJRI_DATE -> "التاريخ الهجري"
    WidgetCanvasElementKind.CALENDAR_MONTH -> "التقويم الشهري"
    WidgetCanvasElementKind.PRAYER_TIMES -> "مواقيت الصلاة"
    WidgetCanvasElementKind.NEXT_PRAYER -> "الصلاة القادمة"
    WidgetCanvasElementKind.COUNTDOWN -> "الوقت المتبقي"
    WidgetCanvasElementKind.DHIKR_STATIC -> "ذكر ثابت"
    WidgetCanvasElementKind.DHIKR_ROTATING -> "ذكر متغير"
    WidgetCanvasElementKind.DHIKR_COUNTER -> "عداد الأذكار"
    WidgetCanvasElementKind.QURAN_VERSE -> "آية قرآنية"
    WidgetCanvasElementKind.QURAN_PROGRESS -> "تقدم الورد"
    WidgetCanvasElementKind.QIBLA -> "القبلة"
    WidgetCanvasElementKind.PRAYER_ACCOUNTABILITY -> "محاسبة الصلاة"
    WidgetCanvasElementKind.SELECTED_CONTENT -> "النصوص المختارة"
    WidgetCanvasElementKind.WEATHER -> "الطقس"
    WidgetCanvasElementKind.BATTERY -> "البطارية"
    WidgetCanvasElementKind.FREE_TEXT -> "نص حر"
    WidgetCanvasElementKind.DIVIDER -> "فاصل"
    WidgetCanvasElementKind.SPACER -> "مسافة"
}


@Composable
private fun WidgetTemplatePreview(
    template: WidgetTemplateSummary,
    theme: DashboardWidgetTheme,
    isDark: Boolean,
    palette: Palette,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap = remember(template.id, theme, isDark, palette) {
        WidgetTemplateCanvasRenderer.renderPreview(context, template, theme, isDark, palette = palette).asImageBitmap()
    }
    Image(
        bitmap = bitmap,
        contentDescription = "معاينة قالب ${template.nameArabic}",
        modifier = modifier.height(148.dp).clip(RoundedCornerShape(18.dp)),
        contentScale = ContentScale.FillBounds
    )
}

@Composable
private fun StudioCard(surface: Color, accent: Color, content: @Composable ColumnScope.() -> Unit) {
    AzkarGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        tint = surface.copy(alpha = 1f),
        accent = accent,
        opacity = surface.alpha.coerceIn(0f, 1f),
        glow = if (surface.alpha < 0.999f) 0.16f else 0f,
        cornerRadius = 20.dp
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

private fun kindLabel(kind: WidgetContentKind): String = when (kind) {
    WidgetContentKind.QURAN_VERSE -> "آية / قرآن"
    WidgetContentKind.DHIKR -> "ذكر"
    WidgetContentKind.FREE_TEXT -> "تذكير"
}

@Suppress("MissingPermission")
private fun requestAzkarDeviceLocation(context: Context, onResult: (Location?) -> Unit) {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val provider = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
        .firstOrNull { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
    if (provider == null) { onResult(null); return }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        manager.getCurrentLocation(provider, null, context.mainExecutor) { onResult(it) }
    } else {
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) { onResult(location); runCatching { manager.removeUpdates(this) } }
            @Deprecated("Deprecated in API 29") override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
            override fun onProviderEnabled(provider: String) = Unit
            override fun onProviderDisabled(provider: String) = Unit
        }
        runCatching { manager.requestSingleUpdate(provider, listener, Looper.getMainLooper()) }
            .onFailure { onResult(null) }
    }
}


private fun widgetThemeArabicLabel(theme: DashboardWidgetTheme): String = when (theme) {
    DashboardWidgetTheme.LIGHT -> "فاتح"
    DashboardWidgetTheme.DARK -> "داكن"
    DashboardWidgetTheme.AURORA_A -> "الشفق A"
    DashboardWidgetTheme.AURORA_B -> "الشفق B"
    DashboardWidgetTheme.EMERALD_SANCTUARY -> "السكينة الزمردية"
    DashboardWidgetTheme.MOONLIT_INDIGO -> "نيلي قمري"
    DashboardWidgetTheme.DAWN_SANDSTONE -> "رمال الفجر"
    DashboardWidgetTheme.JADE_HORIZON -> "أفق اليشم"
    DashboardWidgetTheme.OBSIDIAN_HALO -> "هالة السبج"
    DashboardWidgetTheme.PEARL_SAGE -> "اللؤلؤ والمريمية"
    DashboardWidgetTheme.TWILIGHT_PLUM -> "برقوق الغسق"
    DashboardWidgetTheme.DESERT_NIGHT -> "ليل الصحراء"
    DashboardWidgetTheme.SAGE_HARMONY -> "تناغم المريمية"
    DashboardWidgetTheme.EVENING_ROSE -> "ورد المساء"
    DashboardWidgetTheme.SERENE_GRAY -> "رمادي هادئ"
    DashboardWidgetTheme.SOFT_BEIGE -> "بيج ناعم"
    DashboardWidgetTheme.TWILIGHT_LAVENDER -> "لافندر الغسق"
    DashboardWidgetTheme.DUSTY_ROSE -> "وردي ترابي"
    DashboardWidgetTheme.DUNE_WARMTH -> "دفء الكثبان"
    DashboardWidgetTheme.MIST_AQUA -> "ضباب مائي"
    DashboardWidgetTheme.EMERALD_DIGITAL -> "زمرد رقمي"
    DashboardWidgetTheme.SKY_DIGITAL -> "سماء رقمية"
    DashboardWidgetTheme.GOLD_DIGITAL -> "ذهب رقمي"
    DashboardWidgetTheme.VIOLET_DIGITAL -> "بنفسج رقمي"
    DashboardWidgetTheme.NATURE_DIGITAL -> "طبيعة رقمية"
    DashboardWidgetTheme.NIGHT_DIGITAL -> "ليل رقمي"
    DashboardWidgetTheme.MINT_GLASS -> "زجاج نعناعي"
    DashboardWidgetTheme.SKY_GLASS -> "زجاج سماوي"
    DashboardWidgetTheme.LAVENDER_GLASS -> "زجاج لافندر"
    DashboardWidgetTheme.PEARL_GLASS -> "زجاج لؤلؤي"
    DashboardWidgetTheme.SAGE_GLASS -> "زجاج مريمي"
    DashboardWidgetTheme.SMOKE_GLASS -> "زجاج دخاني"
    DashboardWidgetTheme.FOLLOW_APP -> "ثيم التطبيق"
}
