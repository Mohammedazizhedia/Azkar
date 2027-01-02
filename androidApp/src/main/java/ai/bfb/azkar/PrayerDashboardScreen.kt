package ai.bfb.azkar

import ai.bfb.azkar.domain.settings.IconStyleOption
import ai.bfb.azkar.icons.AzkarIconTokens
import ai.bfb.azkar.icons.AzkarSemanticIcon

import ai.bfb.azkar.domain.prayer.IqamaReminderMode
import ai.bfb.azkar.domain.prayer.IqamaReminderSetting
import ai.bfb.azkar.domain.prayer.PrayerAutomationPreferences

import ai.bfb.azkar.data.widget.SharedPreferencesPrayerDashboardRepository
import ai.bfb.azkar.data.widget.SharedPreferencesPrayerLocationsRepository
import ai.bfb.azkar.domain.widget.*
import ai.bfb.azkar.domain.prayer.PrayerDhikrBundles
import ai.bfb.azkar.domain.prayer.FardPrayer
import ai.bfb.azkar.domain.settings.TimeFormatPreference
import java.time.LocalDate
import java.time.YearMonth
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import android.Manifest
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.NotificationManager
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions

@Composable
internal fun PrayerDashboardScreen(
    background: Color, surface: Color, accent: Color, text: Color, muted: Color,
    onBack: () -> Unit, cardCornerRadius: Float,
    glassOpacity: Float = 0.76f, glassGlow: Float = 0.24f,
    isDarkAppearance: Boolean = false,
    openAccountabilityInitially: Boolean = false,
    initialAccountabilityPrayer: FardPrayer? = null,
    timeFormatPreference: TimeFormatPreference,
    iconStyle: IconStyleOption,
    onOpenPrayerDhikr: (List<String>) -> Unit = {}
) {
    val context = LocalContext.current
    val darkGoldRelief = isDarkAppearance && background.red + background.green + background.blue < 1.5f &&
        accent.isMatteGoldAccent()
    val goldRelief = matteGold3D(accent, darkGoldRelief)
    val goldBorder = if (darkGoldRelief) goldRelief.brush() else Brush.linearGradient(listOf(accent.copy(alpha = .32f), accent.copy(alpha = .32f)))
    val repository = remember(context) { SharedPreferencesPrayerDashboardRepository(context.applicationContext) }
    val initialSettingsResult = remember(repository) { runCatching { repository.load() } }
    var settings by remember(repository) { mutableStateOf(initialSettingsResult.getOrNull()) }
    var settingsError by remember(repository) { mutableStateOf(initialSettingsResult.exceptionOrNull()?.message) }
    var showPrayerSetup by remember { mutableStateOf(settings == null) }
    val automationRepository = remember(context) { PrayerAutomationRepository(context.applicationContext) }
    var automation by remember(automationRepository) { mutableStateOf(automationRepository.load()) }
    var automationMessage by remember { mutableStateOf<String?>(null) }
    var adhanTargetPrayer by remember { mutableStateOf<PrayerName?>(null) }
    val adhanAudioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val targetPrayer = adhanTargetPrayer
        if (uri != null && targetPrayer != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                automation = automation.copy(adhanAudioUris = automation.adhanAudioUris + (targetPrayer to uri.toString()))
                automationMessage = "تم ربط ملف الأذان بصلاة ${targetPrayer.arabicLabel}."
            }.onFailure {
                automationMessage = "تعذر حفظ صلاحية ملف الصوت. اختر الملف مرة أخرى."
            }
        }
        adhanTargetPrayer = null
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        automationMessage = if (granted) "تم السماح بتنبيهات الصلاة." else "إذن الإشعارات غير متاح؛ يمكنك تغييره من إعدادات النظام."
    }
    val notificationManager = remember(context) { context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager }
    val alarmManager = remember(context) { context.getSystemService(Context.ALARM_SERVICE) as AlarmManager }
    val notificationsGranted = Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    val quietPermissionGranted = notificationManager.isNotificationPolicyAccessGranted
    val exactAlarmsGranted = Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()
    LaunchedEffect(settings) {
        // Always reconcile alarms after a settings change, including the all-disabled
        // state, so previously scheduled reminders are cancelled instead of going stale.
        if (settings != null) PrayerAlarmScheduler.scheduleUpcoming(context.applicationContext)
    }
    var clock by remember { mutableLongStateOf(System.currentTimeMillis()) }
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) {
        while (true) {
            clock = System.currentTimeMillis()
            // Keep next-prayer highlighting responsive without invalidating the
            // whole dashboard every second. The countdown card remains one-second precise.
            delay(prayerDashboardRefreshDelayMillis(clock))
        }
    }
    val now = remember(settings, clock) {
        settings?.let {
            // Prayer calculations follow the device time zone, including DST and travel changes.
            runCatching { Instant.ofEpochMilli(clock).atZone(ZoneId.of(it.timeZoneId)) }.getOrNull()
        }
    }
    val scheduleResult = remember(settings, now?.toLocalDate()) {
        runCatching {
            val config = requireNotNull(settings) { "لم يتم إعداد مواقيت الصلاة بعد." }
            val date = requireNotNull(now?.toLocalDate())
            val yesterday = prayerTimesFor(config, date.minusDays(1))
            val today = prayerTimesFor(config, date)
            val tomorrow = prayerTimesFor(config, date.plusDays(1))
            Triple(yesterday, today, tomorrow)
        }
    }
    val current = if (now != null && scheduleResult.isSuccess) {
        val (_, today, tomorrow) = scheduleResult.getOrThrow()
        Triple(now, today, PrayerCountdownCalculator.nextPrayer(now, today, tomorrow))
    } else null
    val formatter = clockFormatter(timeFormatPreference, context)
    var showMonthlyTimetable by remember { mutableStateOf(false) }
    var showSolarDetails by remember { mutableStateOf(false) }
    var showAdhanFollowUp by remember { mutableStateOf(false) }
    var showTimetableDetails by remember { mutableStateOf(false) }
    var showAutomationDetails by remember { mutableStateOf(false) }
    var showPrayerCalendarDialog by remember { mutableStateOf(false) }
    var selectedPrayerCalendarDate by remember { mutableStateOf<LocalDate?>(null) }
    var prayerCalendarMonth by remember { mutableStateOf(YearMonth.now()) }
    var calendarFocusPrayer by remember { mutableStateOf<PrayerName?>(null) }
    var editingPrayerTime by remember { mutableStateOf<PrayerName?>(null) }
    var adjustmentDraft by remember(editingPrayerTime, settings) {
        mutableStateOf(editingPrayerTime?.let { settings?.minuteAdjustments?.valueFor(it)?.toString() } ?: "0")
    }
    val selectedCalendarSchedule = remember(settings, selectedPrayerCalendarDate) {
        val config = settings
        val date = selectedPrayerCalendarDate
        if (config == null || date == null) null
        else runCatching { prayerTimesFor(config, date) }.getOrNull()
    }
    val editingPrayerBaseTime = remember(settings, editingPrayerTime, now?.toLocalDate()) {
        val config = settings
        val prayer = editingPrayerTime
        val date = now?.toLocalDate() ?: LocalDate.now()
        if (config == null || prayer == null || prayer == PrayerName.SUNRISE) null
        else runCatching {
            prayerTimesFor(config.copy(minuteAdjustments = PrayerMinuteAdjustments()), date).prayerTime(prayer)
        }.getOrNull()
    }
    Column(
        (if (isEmeraldSanctuaryBackground(background)) Modifier.fillMaxSize().emeraldSanctuaryBackground(background, surface, accent)
         else Modifier.fillMaxSize().background(background))
            .padding(horizontal = AzkarDesignTokens.SCREEN_HORIZONTAL_PADDING_DP.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = text) }
            AzkarSemanticIcon(AzkarIconTokens.PRAYER_TIMES, iconStyle, "الصلاة والقبلة", tint = accent, modifier = Modifier.size(25.dp))
            Column(Modifier.weight(1f)) {
                Text("الصلاة والقبلة", color = text, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("لوحة يومية مستقلة لمواقيت الصلاة", color = muted, fontSize = 12.sp)
            }
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 112.dp)) {
            if (initialAccountabilityPrayer != null && settings != null && current != null) {
                item {
                    PrayerAccountabilityPanel(
                        date = current.first.toLocalDate(),
                        openInitially = true,
                        initialPrayer = initialAccountabilityPrayer,
                        surface = surface,
                        accent = accent,
                        text = text,
                        muted = muted,
                        onFollowUpConfigChanged = { PrayerAlarmScheduler.scheduleUpcoming(context.applicationContext) },
                        onOpenPrayerDhikr = onOpenPrayerDhikr
                    )
                }
            } else if (settings == null || current == null) {
                item {
                    AzkarGlassSurface(modifier = Modifier.fillMaxWidth(), tint = surface.copy(alpha = 1f), accent = accent, opacity = glassOpacity, glow = glassGlow, cornerRadius = cardCornerRadius.coerceIn(8f, 30f).dp, borderWidth = 0.8.dp) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("ابدأ بإعداد مواقيت الصلاة", color = text, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text(settingsError ?: scheduleResult.exceptionOrNull()?.message ?: "اختر جدولًا يدويًا أو أدخل إحداثيات الموقع وطريقة الحساب.", color = muted, fontSize = 13.sp)
                            Button(onClick = { showPrayerSetup = true }, modifier = Modifier.fillMaxWidth()) { Text("فتح إعدادات المواقيت") }
                        }
                    }
                }
            } else {
                val now = current.first
                val today = current.second
                val next = current.third
                val schedule = scheduleResult.getOrThrow()
                item {
                    PrayerCountdownCard(
                        settings = requireNotNull(settings),
                        yesterday = schedule.first,
                        today = schedule.second,
                        tomorrow = schedule.third,
                        automation = automation,
                        onScheduleDateMismatch = { clock = System.currentTimeMillis() },
                        formatter = formatter,
                        surface = surface,
                        accent = accent,
                        text = text,
                        muted = muted
                    )
                }

                item {
                    AzkarGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        tint = surface.copy(alpha = 1f),
                        accent = accent,
                        opacity = glassOpacity,
                        glow = glassGlow,
                        cornerRadius = 16.dp,
                        borderWidth = 0.8.dp
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text("أذكار الصلاة", color = text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("افتح أذكار الصلاة المناسبة، مع الاحتفاظ بالنصوص والمصادر والأعداد من موسوعة الأذكار المعتمدة.", color = muted, fontSize = 11.sp)
                            val prayers = listOf(
                                PrayerName.FAJR,
                                PrayerName.DHUHR,
                                PrayerName.ASR,
                                PrayerName.MAGHRIB,
                                PrayerName.ISHA
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                prayers.take(3).forEach { prayer ->
                                    OutlinedButton(
                                        onClick = { onOpenPrayerDhikr(PrayerDhikrBundles.forPrayer(prayer).map { it.placementId }) },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                                    ) { Text(prayer.arabicLabel, fontSize = 11.sp, maxLines = 1) }
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                prayers.drop(3).forEach { prayer ->
                                    OutlinedButton(
                                        onClick = { onOpenPrayerDhikr(PrayerDhikrBundles.forPrayer(prayer).map { it.placementId }) },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                                    ) { Text(prayer.arabicLabel, fontSize = 11.sp, maxLines = 1) }
                                }
                                OutlinedButton(
                                    onClick = { onOpenPrayerDhikr(listOf(PrayerDhikrBundles.afterWitr.placementId)) },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                                ) { Text("الوتر", fontSize = 11.sp, maxLines = 1) }
                            }
                        }
                    }
                }
                item {
                    PrayerExpandableHeader(
                        title = "الاستجابة للأذان والدعاء بعده",
                        subtitle = "تذكير بالذكر الوارد بعد الأذان",
                        expanded = showAdhanFollowUp,
                        accent = accent, text = text, muted = muted,
                        onToggle = { showAdhanFollowUp = it }
                    )
                }
                if (showAdhanFollowUp) {
                    item {
                        AzkarGlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            tint = surface.copy(alpha = 1f),
                            accent = accent,
                            opacity = glassOpacity,
                            glow = glassGlow,
                            cornerRadius = 16.dp,
                            borderWidth = 0.8.dp
                        ) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("أجب المؤذن بمثل ما يقول، وعند الحيعلتين قل: لا حول ولا قوة إلا بالله، ثم صلِّ على النبي ﷺ.", color = text, fontSize = 13.sp, lineHeight = 21.sp)
                                HorizontalDivider(color = muted.copy(alpha = .18f))
                                Text("الدعاء بعد الأذان", color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    "اللهم رب هذه الدعوة التامة، والصلاة القائمة، آتِ محمدًا الوسيلة والفضيلة، وابعثه مقامًا محمودًا الذي وعدته.",
                                    color = text,
                                    fontSize = 16.sp,
                                    lineHeight = 28.sp
                                )
                                Text("المصدر: صحيح البخاري، حديث 614.", color = muted, fontSize = 10.sp)
                            }
                        }
                    }
                }
                item {
                    PrayerExpandableHeader(
                        title = "مسار الشمس اليوم",
                        subtitle = "عرض حركة الشروق والغروب",
                        expanded = showSolarDetails,
                        accent = accent, text = text, muted = muted,
                        onToggle = { showSolarDetails = it }
                    )
                }
                if (showSolarDetails) {
                item {
                    val sunriseSeconds = today.sunrise.toSecondOfDay().toFloat()
                    val sunsetSeconds = today.maghrib.toSecondOfDay().toFloat()
                    val currentSeconds = now.toLocalTime().toSecondOfDay().toFloat()
                    val sunProgress = ((currentSeconds - sunriseSeconds) / (sunsetSeconds - sunriseSeconds).coerceAtLeast(1f)).coerceIn(0f, 1f)
                    AzkarGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        tint = surface,
                        accent = accent,
                        opacity = 1f,
                        glow = 0f,
                        cornerRadius = 16.dp,
                        borderWidth = 0.8.dp
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("مسار الشمس اليوم", color = text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            SolarArc(
                                progress = sunProgress,
                                primary = accent,
                                secondary = accent.copy(alpha = .72f),
                                track = muted.copy(alpha = .32f)
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("الشروق ${today.sunrise.format(formatter)}", color = muted, fontSize = 10.sp)
                                Text("الغروب ${today.maghrib.format(formatter)}", color = muted, fontSize = 10.sp)
                            }
                        }
                    }
                }

                }
                item {
                    AzkarGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        tint = surface.copy(alpha = 1f),
                        accent = accent,
                        opacity = glassOpacity,
                        glow = glassGlow,
                        cornerRadius = 16.dp,
                        borderWidth = 0.8.dp
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = {
                                    selectedPrayerCalendarDate = today.date
                                    prayerCalendarMonth = YearMonth.from(today.date)
                                    calendarFocusPrayer = null
                                    showPrayerCalendarDialog = true
                                }, contentPadding = PaddingValues(0.dp)) {
                                    Text("مواقيت اليوم", color = text, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                }
                                Text("حسب إعداداتك • اضغط على الصلاة لعرض تقويمها", color = muted, fontSize = 10.sp)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                PrayerName.values().forEach { prayer ->
                                    val isNextPrayer = prayer == next.name
                                    Surface(
                                        onClick = {
                                            selectedPrayerCalendarDate = today.date
                                            prayerCalendarMonth = YearMonth.from(today.date)
                                            calendarFocusPrayer = prayer
                                            showPrayerCalendarDialog = true
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(AzkarVisualTokens.CARD_RADIUS_DP.dp),
                                        color = if (isNextPrayer) accent.copy(alpha = .10f) else surface,
                                        border = BorderStroke(
                                            if (isNextPrayer && darkGoldRelief) 0.9.dp else 1.dp,
                                            if (isNextPrayer && darkGoldRelief) goldRelief.brush()
                                            else Brush.linearGradient(
                                                listOf(
                                                    (if (isNextPrayer) accent else muted).copy(alpha = if (isNextPrayer) .34f else .14f),
                                                    (if (isNextPrayer) accent else muted).copy(alpha = if (isNextPrayer) .34f else .14f)
                                                )
                                            )
                                        )
                                    ) {
                                        Row(
                                            Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("●", color = if (isNextPrayer) accent else muted, fontSize = 10.sp)
                                            Spacer(Modifier.width(10.dp))
                                            Text(prayer.arabicLabel, color = if (isNextPrayer) accent else text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                            if (isNextPrayer) Text("القادمة", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Spacer(Modifier.width(8.dp))
                                            TextButton(
                                                onClick = { if (prayer != PrayerName.SUNRISE) editingPrayerTime = prayer },
                                                enabled = prayer != PrayerName.SUNRISE,
                                                contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp)
                                            ) {
                                                Text(today.prayerTime(prayer).format(formatter), color = text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                            Text(
                                if (settings?.source == PrayerTimeSource.CALCULATED) "المواقيت محسوبة وفق طريقة الحساب المختارة، وقد تختلف عن الإعلان الرسمي المحلي."
                                else "المواقيت مأخوذة من الجدول اليدوي المحفوظ.",
                                color = muted,
                                fontSize = 10.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }

                item {
                    PrayerExpandableHeader(
                        title = "جدول المواقيت",
                        subtitle = if (showMonthlyTimetable) "عرض الشهر" else "عرض الأسبوع",
                        expanded = showTimetableDetails,
                        accent = accent, text = text, muted = muted,
                        onToggle = { showTimetableDetails = it }
                    )
                }
                if (showTimetableDetails) {
                item {
                    val timetableStart = if (showMonthlyTimetable) {
                        now.toLocalDate().withDayOfMonth(1)
                    } else {
                        now.toLocalDate().minusDays(((now.dayOfWeek.value + 1) % 7).toLong())
                    }
                    val timetableDates = if (showMonthlyTimetable) {
                        List(now.toLocalDate().lengthOfMonth()) { timetableStart.plusDays(it.toLong()) }
                    } else {
                        List(7) { timetableStart.plusDays(it.toLong()) }
                    }
                    AzkarGlassSurface(modifier = Modifier.fillMaxWidth(), tint = surface.copy(alpha = 1f), accent = accent, opacity = glassOpacity, glow = glassGlow, cornerRadius = 16.dp, borderWidth = 0.8.dp) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("جدول المواقيت", color = text, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { showMonthlyTimetable = false }) {
                                    Text("الأسبوع", color = if (!showMonthlyTimetable) accent else muted, fontWeight = if (!showMonthlyTimetable) FontWeight.Bold else FontWeight.Normal)
                                }
                                TextButton(onClick = { showMonthlyTimetable = true }) {
                                    Text("الشهر", color = if (showMonthlyTimetable) accent else muted, fontWeight = if (showMonthlyTimetable) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                            Text(
                                if (showMonthlyTimetable) timetableStart.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale("ar", "EG")))
                                else "من السبت إلى الجمعة",
                                color = muted, fontSize = 11.sp
                            )
                            timetableDates.forEachIndexed { index, date ->
                                val day = runCatching { prayerTimesFor(requireNotNull(settings), date) }.getOrNull()
                                if (day != null) {
                                    Column(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            ArabicDashboardDate.weekday(date) + " • " + date.format(DateTimeFormatter.ofPattern("dd/MM", Locale("ar", "EG"))) +
                                                if (date == now.toLocalDate()) " • اليوم" else "",
                                            color = if (date == now.toLocalDate()) accent else text,
                                            fontWeight = FontWeight.SemiBold, fontSize = 12.sp
                                        )
                                        listOf(
                                            listOf(PrayerName.FAJR, PrayerName.SUNRISE, PrayerName.DHUHR),
                                            listOf(PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA)
                                        ).forEach { group ->
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                group.forEach { prayer ->
                                                    Column(Modifier.weight(1f)) {
                                                        Text(prayer.arabicLabel, color = muted, fontSize = 9.sp)
                                                        Text(day.prayerTime(prayer).format(formatter), color = text, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (index != timetableDates.lastIndex) HorizontalDivider(color = muted.copy(alpha = .14f))
                                } else {
                                    Text("تعذر حساب مواقيت " + date.toString(), color = muted, fontSize = 11.sp)
                                }
                            }
                            Text(
                                if (settings?.source == PrayerTimeSource.CALCULATED) "الأوقات تقديرية وتحتاج مراجعة الجهة الرسمية المحلية."
                                else "الأوقات من الجدول اليدوي المحفوظ.",
                                color = muted, fontSize = 10.sp
                            )
                        }
                    }
                }
                }
                item { PrayerAccountabilityPanel(date = current.first.toLocalDate(), openInitially = openAccountabilityInitially, initialPrayer = initialAccountabilityPrayer, surface = surface, accent = accent, text = text, muted = muted, onFollowUpConfigChanged = { PrayerAlarmScheduler.scheduleUpcoming(context.applicationContext) }, onOpenPrayerDhikr = onOpenPrayerDhikr) }
                item {
                    PrayerExpandableHeader(
                        title = "التنبيهات والصامت الذكي",
                        subtitle = "الإشعارات والصامت والإقامة والصلاحيات",
                        expanded = showAutomationDetails,
                        accent = accent, text = text, muted = muted,
                        onToggle = { showAutomationDetails = it }
                    )
                }
                if (showAutomationDetails) {
                item {
                    AzkarGlassSurface(modifier = Modifier.fillMaxWidth(), tint = surface.copy(alpha = 1f), accent = accent, opacity = glassOpacity, glow = glassGlow, cornerRadius = 16.dp, borderWidth = 0.8.dp) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("التنبيهات والصامت الذكي", color = text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("تنبيه قبل الصلاة، ثم تفعيل وضع عدم الإزعاج وقت الصلاة وإرجاع وضع الهاتف السابق تلقائيًا بعد المدة التي تحددها.", color = muted, fontSize = 12.sp, lineHeight = 18.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("تنبيهات الصلاة", color = text, fontWeight = FontWeight.SemiBold)
                                    Text("إشعار قبل الأذان بمدة تختارها", color = muted, fontSize = 11.sp)
                                }
                                Switch(checked = automation.prayerNotifications, onCheckedChange = { automation = automation.copy(prayerNotifications = it) })
                            }
                            HorizontalDivider(color = muted.copy(alpha = .18f))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("تشغيل الأذان الصوتي دون اتصال", color = text, fontWeight = FontWeight.SemiBold)
                                    Text("شغّل ملفًا صوتيًا محفوظًا على جهازك عند دخول وقت الصلاة", color = muted, fontSize = 11.sp)
                                }
                                Switch(checked = automation.adhanEnabled, onCheckedChange = { automation = automation.copy(adhanEnabled = it) })
                            }
                            Text("تخصيص صوت الأذان لكل صلاة", color = muted, fontSize = 12.sp)
                            val adhanPrayerChoices = listOf(PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA)
                            adhanPrayerChoices.forEach { prayer ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = prayer in automation.adhanPrayers,
                                            onCheckedChange = { checked ->
                                                automation = automation.copy(adhanPrayers = if (checked) automation.adhanPrayers + prayer else automation.adhanPrayers - prayer)
                                            },
                                            enabled = automation.adhanEnabled
                                        )
                                        Text(prayer.arabicLabel, color = text, modifier = Modifier.weight(1f), fontSize = 12.sp)
                                        TextButton(
                                            enabled = automation.adhanEnabled,
                                            onClick = {
                                                adhanTargetPrayer = prayer
                                                adhanAudioPicker.launch(arrayOf("audio/*"))
                                            }
                                        ) { Text(if (automation.adhanAudioUris[prayer] == null) "اختيار ملف" else "تغيير الملف") }
                                        TextButton(
                                            enabled = automation.adhanEnabled && automation.adhanAudioUris[prayer] != null,
                                            onClick = {
                                                runCatching {
                                                    AdhanPlaybackService.start(context, prayer, requireNotNull(automation.adhanAudioUris[prayer]), automation.adhanVolumePercent)
                                                    automationMessage = "بدأ اختبار صوت أذان ${prayer.arabicLabel}."
                                                }.onFailure { automationMessage = "تعذر تشغيل الملف الصوتي على هذا الجهاز." }
                                            }
                                        ) { Text("تجربة") }
                                    }
                                    Text(
                                        if (automation.adhanAudioUris[prayer] == null) "لم يتم اختيار ملف صوتي لهذه الصلاة" else "ملف محلي محفوظ • يعمل دون إنترنت",
                                        color = muted, fontSize = 10.sp, modifier = Modifier.padding(start = 44.dp)
                                    )
                                }
                            }
                            Text("مستوى صوت الأذان: ${automation.adhanVolumePercent}%", color = text, fontSize = 12.sp)
                            Slider(
                                value = automation.adhanVolumePercent.toFloat(),
                                onValueChange = { automation = automation.copy(adhanVolumePercent = (it / 5f).toInt() * 5) },
                                valueRange = 0f..100f, steps = 19, enabled = automation.adhanEnabled
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { AdhanPlaybackService.stop(context) }) { Text("إيقاف الأذان الجاري") }
                            }
                            Text("يُحترم مستوى صوت الجهاز وتركيز الصوت. قد تمنع إعدادات عدم الإزعاج أو قيود الشركة المصنّعة التشغيل في بعض الحالات.", color = muted, fontSize = 10.sp, lineHeight = 15.sp)
                            HorizontalDivider(color = muted.copy(alpha = .18f))
                            Text("تذكير الإقامة لكل صلاة", color = text, fontWeight = FontWeight.SemiBold)
                            Text("اختر لكل صلاة: إيقاف، بعد الأذان بمدة، أو موعدًا ثابتًا. الموعد هنا تذكير شخصي وليس توقيت إقامة المسجد.", color = muted, fontSize = 11.sp, lineHeight = 16.sp)
                            listOf(PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA).forEach { prayer ->
                                val setting = automation.iqamaSettingFor(prayer)
                                Column(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                        .background(surface)
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(prayer.arabicLabel, color = text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf(
                                            IqamaReminderMode.DISABLED to "إيقاف",
                                            IqamaReminderMode.AFTER_ADHAN to "بعد الأذان",
                                            IqamaReminderMode.FIXED_TIME to "وقت ثابت"
                                        ).forEach { (mode, label) ->
                                            TextButton(
                                                onClick = {
                                                    val updated = setting.copy(mode = mode)
                                                    automation = automation.copy(iqamaSettings = automation.iqamaSettings + (prayer to updated))
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(label, fontSize = 10.sp, color = if (setting.mode == mode) accent else muted)
                                            }
                                        }
                                    }
                                    when (setting.mode) {
                                        IqamaReminderMode.DISABLED -> Text("التذكير متوقف لهذه الصلاة.", color = muted, fontSize = 10.sp)
                                        IqamaReminderMode.AFTER_ADHAN -> {
                                            Text("بعد الأذان بـ ${setting.delayMinutes} دقيقة", color = text, fontSize = 11.sp)
                                            Slider(
                                                value = setting.delayMinutes.toFloat(),
                                                onValueChange = { value ->
                                                    val updated = setting.copy(delayMinutes = value.toInt().coerceIn(5, 120))
                                                    automation = automation.copy(iqamaSettings = automation.iqamaSettings + (prayer to updated))
                                                },
                                                valueRange = 5f..120f, steps = 22
                                            )
                                        }
                                        IqamaReminderMode.FIXED_TIME -> {
                                            val fixed = runCatching { LocalTime.parse(setting.fixedTime) }.getOrDefault(LocalTime.of(19, 0))
                                            TextButton(onClick = {
                                                TimePickerDialog(
                                                    context,
                                                    { _, hour, minute ->
                                                        val updated = setting.copy(fixedTime = "%02d:%02d".format(Locale.ROOT, hour, minute))
                                                        automation = automation.copy(iqamaSettings = automation.iqamaSettings + (prayer to updated))
                                                    },
                                                    fixed.hour, fixed.minute, true
                                                ).show()
                                            }) {
                                                Text("اختيار الموعد الثابت: ${setting.fixedTime}", color = accent, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("الصامت الذكي", color = text, fontWeight = FontWeight.SemiBold)
                                    Text("يستخدم عدم الإزعاج؛ يتطلب إذن الوصول الخاص", color = muted, fontSize = 11.sp)
                                }
                                Switch(checked = automation.smartSilentMode, onCheckedChange = { automation = automation.copy(smartSilentMode = it) })
                            }
                            HorizontalDivider(color = muted.copy(alpha = .16f))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("وضع الجمعة", color = text, fontWeight = FontWeight.SemiBold)
                                    Text("صامت تلقائي حول الظهر يوم الجمعة فقط", color = muted, fontSize = 11.sp)
                                }
                                Switch(checked = automation.fridayModeEnabled, onCheckedChange = { automation = automation.copy(fridayModeEnabled = it) })
                            }
                            Text("بدء الصامت قبل الظهر: ${automation.fridayQuietMinutesBefore} دقيقة", color = text, fontSize = 12.sp)
                            Slider(
                                value = automation.fridayQuietMinutesBefore.toFloat(),
                                onValueChange = { automation = automation.copy(fridayQuietMinutesBefore = (it / 5f).toInt() * 5) },
                                valueRange = 0f..60f, steps = 11, enabled = automation.fridayModeEnabled
                            )
                            Text("مدة الصامت بعد الظهر: ${automation.fridaySilentDurationMinutes} دقيقة", color = text, fontSize = 12.sp)
                            Slider(
                                value = automation.fridaySilentDurationMinutes.toFloat(),
                                onValueChange = { automation = automation.copy(fridaySilentDurationMinutes = ((it / 5f).toInt() * 5).coerceIn(30, 180)) },
                                valueRange = 30f..180f, steps = 29, enabled = automation.fridayModeEnabled
                            )
                            Text("الصلاة التي تريد تفعيل الإشعارات والصامت الذكي لها", color = muted, fontSize = 12.sp)
                            val prayerChoices = listOf(PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA)
                            prayerChoices.chunked(2).forEach { group ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    group.forEach { prayer ->
                                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(checked = prayer in automation.enabledPrayers, onCheckedChange = { checked ->
                                                automation = automation.copy(enabledPrayers = if (checked) automation.enabledPrayers + prayer else automation.enabledPrayers - prayer)
                                            })
                                            Text(prayer.arabicLabel, color = text, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                            Text("صوت إشعار كل صلاة", color = muted, fontSize = 12.sp)
                            Text("افتح إعدادات قناة الصلاة لاختيار الصوت والاهتزاز من أندرويد. لكل صلاة قناة مستقلة؛ وقد تختلف الخيارات حسب إصدار الجهاز.", color = muted, fontSize = 11.sp, lineHeight = 16.sp)
                            prayerChoices.forEach { prayer ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(prayer.arabicLabel, color = text, modifier = Modifier.weight(1f), fontSize = 12.sp)
                                    TextButton(onClick = {
                                        runCatching { PrayerAlarmReceiver.openPrayerChannelSettings(context, prayer) }
                                            .onFailure { automationMessage = "تعذر فتح إعدادات صوت ${prayer.arabicLabel}." }
                                    }) { Text("إعداد الصوت") }
                                }
                            }
                            Text("التنبيه قبل الصلاة: " + automation.reminderMinutesBefore + " دقيقة", color = text, fontSize = 12.sp)
                            Slider(value = automation.reminderMinutesBefore.toFloat(), onValueChange = {
                                automation = automation.copy(reminderMinutesBefore = (it / 5f).toInt() * 5)
                            }, valueRange = 0f..60f, steps = 11, enabled = automation.prayerNotifications)
                            Text("مدة وضع عدم الإزعاج: " + automation.silentDurationMinutes + " دقيقة", color = text, fontSize = 12.sp)
                            Slider(value = automation.silentDurationMinutes.toFloat(), onValueChange = {
                                automation = automation.copy(silentDurationMinutes = ((it / 5f).toInt() * 5).coerceIn(5, 120))
                            }, valueRange = 5f..120f, steps = 22, enabled = automation.smartSilentMode)
                            HorizontalDivider(color = muted.copy(alpha = .18f))
                            Text("صلاحيات أندرويد المطلوبة", color = text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(if (notificationsGranted) "الإشعارات مفعّلة" else "إذن الإشعارات مطلوب", color = if (notificationsGranted) accent else muted, modifier = Modifier.weight(1f), fontSize = 11.sp)
                                if (!notificationsGranted) TextButton(onClick = {
                                    if (Build.VERSION.SDK_INT >= 33) notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }) { Text("السماح") }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(if (quietPermissionGranted) "صلاحية عدم الإزعاج متاحة" else "يلزم السماح لـ Azkar بالتحكم في عدم الإزعاج", color = if (quietPermissionGranted) accent else muted, modifier = Modifier.weight(1f), fontSize = 11.sp)
                                if (!quietPermissionGranted) TextButton(onClick = {
                                    runCatching { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                                }) { Text("فتح الإعدادات") }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(if (exactAlarmsGranted) "التنبيهات الدقيقة مسموحة" else "السماح بالتنبيهات الدقيقة يحسّن الالتزام بالموعد", color = if (exactAlarmsGranted) accent else muted, modifier = Modifier.weight(1f), fontSize = 11.sp)
                                if (!exactAlarmsGranted) TextButton(onClick = { PrayerAlarmScheduler.openExactAlarmSettings(context) }) { Text("سماح") }
                            }
                            automationMessage?.let { Text(it, color = muted, fontSize = 11.sp) }
                            Button(onClick = {
                                runCatching {
                                    automationRepository.save(automation)
                                    PrayerAlarmScheduler.scheduleUpcoming(context.applicationContext)
                                    automationMessage = if ((automation.smartSilentMode || automation.fridayModeEnabled) && !quietPermissionGranted) {
                                        "تم الحفظ. فعّل صلاحية عدم الإزعاج حتى يعمل الصامت الذكي."
                                    } else if (!exactAlarmsGranted) {
                                        "تم الحفظ؛ قد تتأخر التنبيهات لأن أندرويد لم يمنح إذن التنبيهات الدقيقة."
                                    } else "تم حفظ الإعدادات وجدولة تنبيهات الأيام القادمة."
                                }.onFailure { automationMessage = it.message ?: "تعذر حفظ الإعدادات." }
                            }, modifier = Modifier.fillMaxWidth()) { Text("حفظ وجدولة التنبيهات") }
                        }
                    }
                }
                }
                item {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        AzkarGlassSurface(
                            modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth(),
                            tint = surface.copy(alpha = 1f),
                            accent = accent,
                            opacity = glassOpacity,
                            glow = glassGlow,
                            cornerRadius = AzkarDesignTokens.STANDARD_CARD_RADIUS_DP.dp,
                            borderWidth = 0.8.dp
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("اتجاه القبلة", color = text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                val config = settings
                                val latitude = config?.latitude
                                val longitude = config?.longitude
                                val coords = if (latitude != null && longitude != null) PrayerCoordinates(latitude, longitude) else null
                                if (coords == null) {
                                    Text("أضف إحداثيات موقعك يدويًا من إعدادات المواقيت لحساب اتجاه القبلة.", color = muted, fontSize = 13.sp)
                                } else {
                                    QiblaCompass(
                                        qiblaBearing = QiblaBearingCalculator.bearingFrom(coords),
                                        coordinates = coords,
                                        accent = accent,
                                        text = text,
                                        muted = muted
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Text(
                        if (settings?.source == PrayerTimeSource.CALCULATED)
                            "المواقيت محسوبة دون اتصال، وهي تقديرية ويجب مطابقتها مع الجهة الرسمية المحلية. " + today.sourceLabel
                        else "المواقيت من الجدول اليدوي الذي أدخلته. راجعها دوريًا مع الجهة الرسمية المحلية.",
                        color = muted, fontSize = 11.sp
                    )
                    TextButton(onClick = { showPrayerSetup = true }, modifier = Modifier.fillMaxWidth()) { Text("تعديل الموقع وطريقة الحساب والمواقيت", color = accent) }
                }
            }
        }
    }
    if (showPrayerSetup) {
        PrayerSetupDialog(
            initial = settings,
            externalError = settingsError,
            onDismiss = { if (settings != null) showPrayerSetup = false },
            onSave = { next ->
                runCatching {
                    prayerTimesFor(next, now?.toLocalDate() ?: LocalDate.now())
                    repository.save(next)
                }
                    .onSuccess {
                        settings = next
                        settingsError = null
                        showPrayerSetup = false
                    }
                    .onFailure { error ->
                        settingsError = error.message ?: "تعذر حفظ إعدادات الصلاة"
                    }
            }
        )
    }
    if (showPrayerCalendarDialog) {
        val date = selectedPrayerCalendarDate ?: LocalDate.now()
        val month = prayerCalendarMonth
        val firstDayOffset = (month.atDay(1).dayOfWeek.value + 1) % 7
        val cellCount = ((firstDayOffset + month.lengthOfMonth() + 6) / 7) * 7
        AlertDialog(
            onDismissRequest = { showPrayerCalendarDialog = false },
            title = {
                Text(
                    calendarFocusPrayer?.let { "تقويم ${it.arabicLabel}" } ?: "تقويم مواقيت الصلاة",
                    color = text,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = {
                            val nextMonth = month.minusMonths(1)
                            prayerCalendarMonth = nextMonth
                            selectedPrayerCalendarDate = nextMonth.atDay(date.dayOfMonth.coerceAtMost(nextMonth.lengthOfMonth()))
                        }) { Text("‹") }
                        Text(month.atDay(1).format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale("ar", "EG"))) + " • " + ArabicDashboardDate.hijriUmmAlQura(month.atDay(1)), color = text, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        TextButton(onClick = {
                            val nextMonth = month.plusMonths(1)
                            prayerCalendarMonth = nextMonth
                            selectedPrayerCalendarDate = nextMonth.atDay(date.dayOfMonth.coerceAtMost(nextMonth.lengthOfMonth()))
                        }) { Text("›") }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        listOf("س", "ح", "ن", "ث", "ر", "خ", "ج").forEach { label ->
                            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Text(label, color = muted, fontSize = 9.sp) }
                        }
                    }
                    repeat(cellCount / 7) { week ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            repeat(7) { weekday ->
                                val dayNumber = week * 7 + weekday - firstDayOffset + 1
                                if (dayNumber in 1..month.lengthOfMonth()) {
                                    val cellDate = month.atDay(dayNumber)
                                    val selected = cellDate == date
                                    Surface(
                                        onClick = { selectedPrayerCalendarDate = cellDate },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(9.dp),
                                        color = if (selected) accent.copy(alpha = .18f) else surface,
                                        border = BorderStroke(1.dp, if (selected) accent.copy(alpha = .72f) else muted.copy(alpha = .12f))
                                    ) {
                                        Column(
                                            Modifier.padding(vertical = 5.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(1.dp)
                                        ) {
                                            Text(dayNumber.toString(), color = if (selected) accent else text, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                                            Text(HijrahDate.from(cellDate).get(ChronoField.DAY_OF_MONTH).toString(), color = muted, fontSize = 8.sp)
                                        }
                                    }
                                } else {
                                    Box(Modifier.weight(1f).height(34.dp))
                                }
                            }
                        }
                    }
                    TextButton(onClick = {
                        DatePickerDialog(
                            context,
                            { _, year, monthIndex, day ->
                                selectedPrayerCalendarDate = LocalDate.of(year, monthIndex + 1, day)
                                prayerCalendarMonth = YearMonth.of(year, monthIndex + 1)
                            },
                            date.year,
                            date.monthValue - 1,
                            date.dayOfMonth
                        ).show()
                    }, modifier = Modifier.fillMaxWidth()) { Text("الانتقال إلى تاريخ محدد") }
                    Text(
                        ArabicDashboardDate.weekday(date) + " • " +
                            ArabicDashboardDate.gregorian(date) + " • " +
                            ArabicDashboardDate.hijriUmmAlQura(date) + " هـ",
                        color = accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    HorizontalDivider(color = muted.copy(alpha = .18f))
                    selectedCalendarSchedule?.let { day ->
                        PrayerName.values().forEach { prayer ->
                            val focused = prayer == calendarFocusPrayer
                            Row(
                                Modifier.fillMaxWidth()
                                    .background(if (focused) accent.copy(alpha = .10f) else Color.Transparent, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(prayer.arabicLabel, color = if (focused) accent else text, fontSize = 12.sp, fontWeight = if (focused) FontWeight.Bold else FontWeight.Medium)
                                Text(day.prayerTime(prayer).format(formatter), color = text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } ?: Text("تعذر حساب مواقيت هذا التاريخ وفق الإعدادات المحفوظة.", color = muted, fontSize = 11.sp)
                }
            },
            confirmButton = { TextButton(onClick = { showPrayerCalendarDialog = false }) { Text("إغلاق") } },
            containerColor = surface
        )
    }
    editingPrayerTime?.let { prayer ->
        val config = settings
        val currentOffset = config?.minuteAdjustments?.valueFor(prayer) ?: 0
        val parsedOffset = adjustmentDraft.toIntOrNull()?.takeIf { it in -30..30 }
        val previewTime = editingPrayerBaseTime?.plusMinutes((parsedOffset ?: 0).toLong())
        AlertDialog(
            onDismissRequest = { editingPrayerTime = null },
            title = { Text("تصحيح وقت ${prayer.arabicLabel}", color = text, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("الوقت الأساسي: ${editingPrayerBaseTime?.format(formatter) ?: "—"}", color = muted, fontSize = 12.sp)
                    Text("التصحيح المحفوظ: $currentOffset دقيقة", color = muted, fontSize = 11.sp)
                    OutlinedTextField(
                        value = adjustmentDraft,
                        onValueChange = { value ->
                            if (value.isEmpty() || value == "-" || value.toIntOrNull() != null) {
                                adjustmentDraft = value
                                settingsError = null
                            }
                        },
                        label = { Text("التصحيح بالدقائق") },
                        supportingText = { Text("من -30 إلى +30 دقيقة") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        singleLine = true
                    )
                    settingsError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 10.sp) }
                    Text(
                        if (parsedOffset == null) "أدخل رقمًا صحيحًا بين -30 و+30."
                        else "الوقت بعد التصحيح: ${previewTime?.format(formatter) ?: "—"}",
                        color = if (parsedOffset == null) MaterialTheme.colorScheme.error else accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = config != null && parsedOffset != null && editingPrayerBaseTime != null,
                    onClick = {
                        val updated = requireNotNull(config).copy(
                            minuteAdjustments = requireNotNull(config).minuteAdjustments.withValue(prayer, requireNotNull(parsedOffset))
                        )
                        runCatching {
                            prayerTimesFor(updated, now?.toLocalDate() ?: LocalDate.now())
                            repository.save(updated)
                        }.onSuccess {
                            settings = updated
                            settingsError = null
                            editingPrayerTime = null
                        }.onFailure {
                            settingsError = it.message ?: "تعذر تطبيق تصحيح الوقت."
                        }
                    }
                ) { Text("تأكيد التعديل") }
            },
            dismissButton = { TextButton(onClick = { editingPrayerTime = null }) { Text("إلغاء") } },
            containerColor = surface
        )
    }
}

private fun PrayerMinuteAdjustments.valueFor(prayer: PrayerName): Int = when (prayer) {
    PrayerName.FAJR -> fajr
    PrayerName.DHUHR -> dhuhr
    PrayerName.ASR -> asr
    PrayerName.MAGHRIB -> maghrib
    PrayerName.ISHA -> isha
    PrayerName.SUNRISE -> 0
}

private fun PrayerMinuteAdjustments.withValue(prayer: PrayerName, minutes: Int): PrayerMinuteAdjustments = when (prayer) {
    PrayerName.FAJR -> copy(fajr = minutes)
    PrayerName.DHUHR -> copy(dhuhr = minutes)
    PrayerName.ASR -> copy(asr = minutes)
    PrayerName.MAGHRIB -> copy(maghrib = minutes)
    PrayerName.ISHA -> copy(isha = minutes)
    PrayerName.SUNRISE -> this
}

@Composable
private fun PrayerCountdownCard(
    settings: PrayerDashboardPreferences,
    yesterday: PrayerTimesDay,
    today: PrayerTimesDay,
    tomorrow: PrayerTimesDay,
    automation: PrayerAutomationPreferences,
    onScheduleDateMismatch: () -> Unit,
    formatter: DateTimeFormatter,
    surface: Color,
    accent: Color,
    text: Color,
    muted: Color
) {
    var clock by remember(settings.timeZoneId) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(settings.timeZoneId) {
        while (true) {
            clock = System.currentTimeMillis()
            delay(1_000)
        }
    }
    val now = remember(clock, settings.timeZoneId) {
        runCatching { Instant.ofEpochMilli(clock).atZone(ZoneId.of(settings.timeZoneId)) }.getOrNull()
    } ?: return
    // The child clock can cross midnight just before the minute-aligned parent refreshes
    // its date-scoped schedules. Never pass a mismatched date to the strict calculator.
    val scheduleDateMatches = today.date == now.toLocalDate()
    LaunchedEffect(scheduleDateMatches, today.date, now.toLocalDate()) {
        if (!scheduleDateMatches) onScheduleDateMismatch()
    }
    if (!scheduleDateMatches) return
    val next = PrayerCountdownCalculator.nextPrayer(now, today, tomorrow)
    val lastPrayer = PrayerCountdownCalculator.previousPrayer(now, yesterday, today)
    val seconds = next.remaining.seconds.coerceAtLeast(0)
    val intervalSeconds = java.time.Duration.between(lastPrayer.at, next.at).seconds.coerceAtLeast(1)
    val elapsedSeconds = lastPrayer.elapsed.seconds.coerceIn(0, intervalSeconds)
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val remainingSeconds = seconds % 60
    val darkGoldRelief = surface.red + surface.green + surface.blue < 1.5f && accent.isMatteGoldAccent()
    val goldRelief = matteGold3D(accent, darkGoldRelief)
    val goldBorder = if (darkGoldRelief) goldRelief.brush()
        else Brush.linearGradient(listOf(accent.copy(alpha = .32f), accent.copy(alpha = .32f)))
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AzkarVisualTokens.LARGE_CARD_RADIUS_DP.dp),
        color = surface,
        border = BorderStroke(if (darkGoldRelief) 0.9.dp else 1.dp, goldBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("الصلاة القادمة", color = muted, fontSize = 10.sp)
                    Text(next.name.arabicLabel, color = text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Text(next.at.format(formatter), color = accent, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("المتبقي على الأذان", color = muted, fontSize = 10.sp)
                Text("${hours.toString().padStart(2, '0')} س  ${minutes.toString().padStart(2, '0')} د  ${remainingSeconds.toString().padStart(2, '0')} ث", color = text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("الصلاة السابقة", color = muted, fontSize = 10.sp)
                Text("${lastPrayer.name.arabicLabel} • ${lastPrayer.at.format(formatter)} • منذ ${lastPrayer.elapsed.toHours()} س ${(lastPrayer.elapsed.seconds % 3600) / 60} د", color = text, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            }
            val nextIqamaSetting = automation.iqamaSettingFor(next.name)
            val nextIqamaAt = nextIqamaSetting.reminderAt(next.at)
            if (nextIqamaAt != null) {
                val iqamaSeconds = java.time.Duration.between(now, nextIqamaAt).seconds.coerceAtLeast(0)
                val iqamaHours = iqamaSeconds / 3600
                val iqamaMinutes = (iqamaSeconds % 3600) / 60
                val iqamaRemainder = iqamaSeconds % 60
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("تذكير الإقامة الشخصي • ${next.name.arabicLabel}", color = muted, fontSize = 11.sp)
                    Text(
                        "${iqamaHours.toString().padStart(2, '0')} س ${iqamaMinutes.toString().padStart(2, '0')} د ${iqamaRemainder.toString().padStart(2, '0')} ث",
                        color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
                    )
                }
                val iqamaDescription = when (nextIqamaSetting.mode) {
                    IqamaReminderMode.AFTER_ADHAN -> "بعد الأذان بـ ${nextIqamaSetting.delayMinutes} دقيقة حسب إعدادك."
                    IqamaReminderMode.FIXED_TIME -> "موعد ثابت ${nextIqamaSetting.fixedTime} حسب التوقيت المحلي."
                    IqamaReminderMode.DISABLED -> ""
                }
                Text("$iqamaDescription وليس موعد إقامة المسجد.", color = muted, fontSize = 10.sp)
            }
            LinearProgressIndicator(
                progress = { (elapsedSeconds.toFloat() / intervalSeconds.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                color = accent,
                trackColor = muted.copy(alpha = .16f)
            )
            HorizontalDivider(color = muted.copy(alpha = .16f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(settings.locationLabel, color = muted, fontSize = 9.sp)
                Text(ArabicDashboardDate.weekday(now.toLocalDate()) + " • " + ArabicDashboardDate.gregorian(now.toLocalDate()) + " • " + ArabicDashboardDate.hijriUmmAlQura(now.toLocalDate()) + " هـ", color = muted, fontSize = 10.sp)
            }
            Text("التوقيت المحلي • ${now.zone.id}", color = muted, fontSize = 9.sp)
        }
    }
}

@Composable
private fun PrayerSetupDialog(
    initial: PrayerDashboardPreferences?,
    externalError: String?,
    onDismiss: () -> Unit,
    onSave: (PrayerDashboardPreferences) -> Unit
) {
    val context = LocalContext.current
    var location by remember(initial) { mutableStateOf(initial?.locationLabel ?: "القاهرة") }
    var timeZone by remember(initial) { mutableStateOf(initial?.timeZoneId ?: "Africa/Cairo") }
    val savedLocationsRepository = remember(context) { SharedPreferencesPrayerLocationsRepository(context.applicationContext) }
    val savedLocationsResult = remember(savedLocationsRepository) { runCatching { savedLocationsRepository.load() } }
    var savedLocations by remember(savedLocationsRepository) { mutableStateOf(savedLocationsResult.getOrDefault(emptyList())) }
    var savedLocationsError by remember(savedLocationsRepository) { mutableStateOf(savedLocationsResult.exceptionOrNull()?.message) }
    var showSavedLocations by remember { mutableStateOf(false) }
    var source by remember(initial) { mutableStateOf(initial?.source ?: PrayerTimeSource.CALCULATED) }
    var method by remember(initial) { mutableStateOf(initial?.calculationMethod?.takeIf { it != PrayerCalculationMethod.MANUAL } ?: PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY) }
    var asrMethod by remember(initial) { mutableStateOf(initial?.asrMethod ?: AsrJuristicMethod.STANDARD) }
    var highLatitude by remember(initial) { mutableStateOf(initial?.highLatitudeRule ?: HighLatitudeRule.MIDDLE_OF_NIGHT) }
    var latitude by remember(initial) { mutableStateOf((initial?.latitude ?: 30.0444).toString()) }
    var longitude by remember(initial) { mutableStateOf((initial?.longitude ?: 31.2357).toString()) }
    var use24Hour by remember(initial) { mutableStateOf(initial?.use24HourClock ?: true) }
    var fajr by remember(initial) { mutableStateOf(initial?.manualFajr.orEmpty()) }
    var sunrise by remember(initial) { mutableStateOf(initial?.manualSunrise.orEmpty()) }
    var dhuhr by remember(initial) { mutableStateOf(initial?.manualDhuhr.orEmpty()) }
    var asr by remember(initial) { mutableStateOf(initial?.manualAsr.orEmpty()) }
    var maghrib by remember(initial) { mutableStateOf(initial?.manualMaghrib.orEmpty()) }
    var isha by remember(initial) { mutableStateOf(initial?.manualIsha.orEmpty()) }
    var adjustFajr by remember(initial) { mutableStateOf((initial?.minuteAdjustments?.fajr ?: 0).toString()) }
    var adjustDhuhr by remember(initial) { mutableStateOf((initial?.minuteAdjustments?.dhuhr ?: 0).toString()) }
    var adjustAsr by remember(initial) { mutableStateOf((initial?.minuteAdjustments?.asr ?: 0).toString()) }
    var adjustMaghrib by remember(initial) { mutableStateOf((initial?.minuteAdjustments?.maghrib ?: 0).toString()) }
    var adjustIsha by remember(initial) { mutableStateOf((initial?.minuteAdjustments?.isha ?: 0).toString()) }
    var showEgyptCities by remember { mutableStateOf(false) }
    var showTimeZoneOptions by remember { mutableStateOf(false) }
    var citySearchQuery by remember { mutableStateOf("") }
    var citySearchResults by remember { mutableStateOf<List<android.location.Address>>(emptyList()) }
    var citySearchMessage by remember { mutableStateOf<String?>(null) }
    var isSearchingCities by remember { mutableStateOf(false) }
    var locateAfterPermission by remember { mutableStateOf(false) }
    var locationStatus by remember { mutableStateOf<String?>(null) }
    val citySearchScope = rememberCoroutineScope()
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) locateAfterPermission = true
        else locationStatus = "لم يتم منح إذن الموقع. يمكنك إدخال الإحداثيات يدويًا."
    }
    LaunchedEffect(locateAfterPermission) {
        if (locateAfterPermission) {
            locateAfterPermission = false
            val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers = if (fineGranted) {
                listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            } else if (coarseGranted) {
                listOf(LocationManager.NETWORK_PROVIDER)
            } else emptyList()
            val provider = providers.firstOrNull { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
            if (provider == null) {
                locationStatus = "فعّل خدمات الموقع في الجهاز، أو أدخل الإحداثيات يدويًا."
            } else {
                locationStatus = "جارٍ تحديد موقعك الحالي…"
                fun applyLocation(fix: Location) {
                    location = "موقعي الحالي"
                    latitude = fix.latitude.toString()
                    longitude = fix.longitude.toString()
                    source = PrayerTimeSource.CALCULATED
                    locationStatus = "تم تحديد الإحداثيات. تأكد من المنطقة الزمنية قبل الحفظ."
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    runCatching {
                        manager.getCurrentLocation(provider, null, context.mainExecutor) { fix ->
                            if (fix != null) applyLocation(fix)
                            else locationStatus = "لم يصل موقع حديث. تحقق من GPS أو جرّب البحث عن المدينة."
                        }
                    }.onFailure { locationStatus = "تعذر تحديد الموقع: ${it.message}" }
                } else {
                    runCatching {
                        manager.requestSingleUpdate(provider, object : LocationListener {
                            override fun onLocationChanged(fix: Location) = applyLocation(fix)
                            @Deprecated("Deprecated in Android") override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                            override fun onProviderEnabled(provider: String) {}
                            override fun onProviderDisabled(provider: String) {}
                        }, Looper.getMainLooper())
                    }.onFailure { locationStatus = "تعذر تحديد الموقع: ${it.message}" }
                }
            }
        }
    }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إعداد مواقيت الصلاة") },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(location, { location = it }, label = { Text("اسم المدينة أو الموقع") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { showSavedLocations = true },
                            enabled = savedLocations.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("المواقع المحفوظة (${savedLocations.size})") }
                        DropdownMenu(
                            expanded = showSavedLocations,
                            onDismissRequest = { showSavedLocations = false },
                            modifier = Modifier.heightIn(max = 300.dp)
                        ) {
                            savedLocations.forEach { saved ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(saved.name)
                                            Text(
                                                "${String.format(Locale.US, "%.4f", saved.latitude)}, ${String.format(Locale.US, "%.4f", saved.longitude)} • ${saved.timeZoneId}",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    },
                                    onClick = {
                                        location = saved.name
                                        latitude = saved.latitude.toString()
                                        longitude = saved.longitude.toString()
                                        timeZone = saved.timeZoneId
                                        source = PrayerTimeSource.CALCULATED
                                        showSavedLocations = false
                                        locationStatus = "تم اختيار الموقع المحفوظ."
                                    },
                                    trailingIcon = {
                                        TextButton(onClick = {
                                            runCatching { savedLocationsRepository.remove(saved.name) }
                                                .onSuccess {
                                                    savedLocations = savedLocationsRepository.load()
                                                    savedLocationsError = null
                                                }
                                                .onFailure { savedLocationsError = it.message ?: "تعذر حذف الموقع المحفوظ." }
                                        }) { Text("حذف") }
                                    }
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            runCatching {
                                SavedPrayerLocation(
                                    name = location.trim(),
                                    latitude = latitude.toDouble(),
                                    longitude = longitude.toDouble(),
                                    timeZoneId = ZoneId.of(timeZone.trim()).id
                                ).also(savedLocationsRepository::save)
                            }.onSuccess {
                                savedLocations = savedLocationsRepository.load()
                                savedLocationsError = null
                                locationStatus = "تم حفظ الموقع على هذا الجهاز."
                            }.onFailure {
                                savedLocationsError = it.message ?: "تعذر حفظ الموقع."
                            }
                        },
                        enabled = source == PrayerTimeSource.CALCULATED &&
                            location.isNotBlank() && latitude.toDoubleOrNull() != null && longitude.toDoubleOrNull() != null &&
                            runCatching { ZoneId.of(timeZone.trim()) }.isSuccess
                    ) { Text("حفظ") }
                }
                Text("المواقع المحفوظة محلية على هذا الجهاز فقط.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                savedLocationsError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                OutlinedTextField(
                    value = citySearchQuery,
                    onValueChange = { citySearchQuery = it },
                    label = { Text("ابحث عن مدينة أو منطقة حول العالم") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    enabled = citySearchQuery.isNotBlank() && !isSearchingCities,
                    onClick = {
                        citySearchScope.launch {
                            isSearchingCities = true
                            citySearchMessage = null
                            val search = withContext(Dispatchers.IO) {
                                runCatching {
                                    if (!Geocoder.isPresent()) emptyList()
                                    else Geocoder(context, Locale.getDefault())
                                        .getFromLocationName(citySearchQuery.trim(), 5).orEmpty()
                                }
                            }
                            isSearchingCities = false
                            citySearchResults = search.getOrNull().orEmpty()
                            citySearchMessage = when {
                                search.isFailure -> "تعذر البحث عبر خدمة المواقع في هذا الجهاز. يمكنك إدخال الإحداثيات يدويًا."
                                citySearchResults.isEmpty() -> "لم يعثر النظام على نتائج. جرّب اسم المدينة باللغة الإنجليزية أو أدخل الإحداثيات."
                                else -> "اختر نتيجة لتعبئة الإحداثيات. راجع المنطقة الزمنية يدويًا قبل الحفظ."
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (isSearchingCities) "جارٍ البحث…" else "بحث عن الموقع") }
                citySearchResults.forEach { address ->
                    val resultLabel = listOfNotNull(
                        address.locality,
                        address.subAdminArea,
                        address.adminArea,
                        address.countryName
                    ).distinct().joinToString("، ").ifBlank { address.featureName ?: citySearchQuery }
                    TextButton(
                        onClick = {
                            location = resultLabel
                            latitude = address.latitude.toString()
                            longitude = address.longitude.toString()
                            source = PrayerTimeSource.CALCULATED
                            citySearchResults = emptyList()
                            citySearchMessage = "تم تعبئة الإحداثيات. لم تُحدَّد المنطقة الزمنية تلقائيًا؛ تأكد من اختيارها يدويًا."
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("$resultLabel • ${String.format(Locale.US, "%.4f", address.latitude)}, ${String.format(Locale.US, "%.4f", address.longitude)}")
                    }
                }
                citySearchMessage?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp) }
                OutlinedButton(
                    onClick = {
                        val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        if (fineGranted || coarseGranted) locateAfterPermission = true
                        else locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("استخدم موقعي الحالي") }
                locationStatus?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp) }
                Box(Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { showEgyptCities = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("اختيار مدينة مصرية لتعبئة الإحداثيات تلقائيًا")
                    }
                    DropdownMenu(expanded = showEgyptCities, onDismissRequest = { showEgyptCities = false }) {
                        EgyptPrayerCities.all.forEach { city ->
                            DropdownMenuItem(
                                text = { Text(city.name) },
                                onClick = {
                                    location = city.name
                                    timeZone = city.timeZoneId
                                    latitude = city.latitude.toString()
                                    longitude = city.longitude.toString()
                                    showEgyptCities = false
                                }
                            )
                        }
                    }
                }
                Box(Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = timeZone,
                        onValueChange = { timeZone = it },
                        label = { Text("المنطقة الزمنية للمدينة (IANA)") },
                        supportingText = { Text("اختر منطقة المدينة نفسها، لا تفترض أنها منطقة الجهاز. مثال: Africa/Cairo") },
                        singleLine = true,
                        trailingIcon = {
                            TextButton(onClick = { showTimeZoneOptions = true }) { Text("القائمة") }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    val matchingZones = remember(timeZone) {
                        ZoneId.getAvailableZoneIds()
                            .filter { zoneId -> timeZone.isBlank() || zoneId.contains(timeZone.trim(), ignoreCase = true) }
                            .sorted()
                            .take(60)
                    }
                    DropdownMenu(
                        expanded = showTimeZoneOptions,
                        onDismissRequest = { showTimeZoneOptions = false },
                        modifier = Modifier.heightIn(max = 280.dp)
                    ) {
                        matchingZones.forEach { zoneId ->
                            DropdownMenuItem(
                                text = { Text(zoneId) },
                                onClick = {
                                    timeZone = zoneId
                                    showTimeZoneOptions = false
                                }
                            )
                        }
                        if (matchingZones.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("لا توجد نتائج؛ يمكنك كتابة معرّف IANA صحيح يدويًا") },
                                onClick = { showTimeZoneOptions = false }
                            )
                        }
                    }
                }
                Text("مصدر المواقيت", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = source == PrayerTimeSource.CALCULATED, onClick = { source = PrayerTimeSource.CALCULATED }, label = { Text("حساب فلكي") })
                    FilterChip(selected = source == PrayerTimeSource.MANUAL, onClick = { source = PrayerTimeSource.MANUAL }, label = { Text("جدول يدوي") })
                }
                if (source == PrayerTimeSource.CALCULATED) {
                    OutlinedTextField(latitude, { latitude = it }, label = { Text("خط العرض") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(longitude, { longitude = it }, label = { Text("خط الطول") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    Text("طريقة الحساب", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        PrayerCalculationMethod.values().filter { it != PrayerCalculationMethod.MANUAL }.forEach { option ->
                            FilterChip(selected = method == option, onClick = { method = option }, label = { Text(option.arabicLabel()) })
                        }
                    }
                    Text("طريقة حساب العصر", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = asrMethod == AsrJuristicMethod.STANDARD, onClick = { asrMethod = AsrJuristicMethod.STANDARD }, label = { Text("قياسي") })
                        FilterChip(selected = asrMethod == AsrJuristicMethod.HANAFI, onClick = { asrMethod = AsrJuristicMethod.HANAFI }, label = { Text("حنفي") })
                    }
                    Text("قاعدة خطوط العرض المرتفعة", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        HighLatitudeRule.values().forEach { option ->
                            FilterChip(selected = highLatitude == option, onClick = { highLatitude = option }, label = { Text(option.arabicLabel()) })
                        }
                    }
                    Text("تصحيح الدقائق (من -30 إلى +30)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    listOf(
                        "الفجر" to adjustFajr, "الظهر" to adjustDhuhr, "العصر" to adjustAsr,
                        "المغرب" to adjustMaghrib, "العشاء" to adjustIsha
                    ).forEach { (label, value) ->
                        OutlinedTextField(
                            value = value,
                            onValueChange = { next ->
                                when (label) {
                                    "الفجر" -> adjustFajr = next
                                    "الظهر" -> adjustDhuhr = next
                                    "العصر" -> adjustAsr = next
                                    "المغرب" -> adjustMaghrib = next
                                    else -> adjustIsha = next
                                }
                            },
                            label = { Text(label) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Text("أدخل المواقيت المعتمدة من الجهة المحلية لديك بصيغة HH:mm.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    listOf(
                        "الفجر" to fajr, "الشروق" to sunrise, "الظهر" to dhuhr,
                        "العصر" to asr, "المغرب" to maghrib, "العشاء" to isha
                    ).forEach { (label, value) ->
                        OutlinedTextField(
                            value = value,
                            onValueChange = { next ->
                                when (label) {
                                    "الفجر" -> fajr = next
                                    "الشروق" -> sunrise = next
                                    "الظهر" -> dhuhr = next
                                    "العصر" -> asr = next
                                    "المغرب" -> maghrib = next
                                    else -> isha = next
                                }
                            },
                            label = { Text("$label (HH:mm)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                }
                (error ?: externalError)?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val result = runCatching {
                    require(location.isNotBlank()) { "أدخل اسم المدينة أو الموقع." }
                    val zone = ZoneId.of(timeZone.trim())
                    val coordinates = if (source == PrayerTimeSource.CALCULATED) {
                        PrayerCoordinates(
                            requireNotNull(latitude.toDoubleOrNull()) { "خط العرض غير صحيح." },
                            requireNotNull(longitude.toDoubleOrNull()) { "خط الطول غير صحيح." }
                        )
                    } else null
                    val adjustments = PrayerMinuteAdjustments(
                        fajr = parsePrayerMinuteAdjustment(adjustFajr),
                        dhuhr = parsePrayerMinuteAdjustment(adjustDhuhr),
                        asr = parsePrayerMinuteAdjustment(adjustAsr),
                        maghrib = parsePrayerMinuteAdjustment(adjustMaghrib),
                        isha = parsePrayerMinuteAdjustment(adjustIsha)
                    )
                    val next = PrayerDashboardPreferences(
                        locationLabel = location.trim(),
                        timeZoneId = zone.id,
                        source = source,
                        calculationMethod = if (source == PrayerTimeSource.CALCULATED) method else PrayerCalculationMethod.MANUAL,
                        asrMethod = asrMethod,
                        highLatitudeRule = highLatitude,
                        use24HourClock = use24Hour,
                        manualFajr = fajr.takeIf { source == PrayerTimeSource.MANUAL },
                        manualSunrise = sunrise.takeIf { source == PrayerTimeSource.MANUAL },
                        manualDhuhr = dhuhr.takeIf { source == PrayerTimeSource.MANUAL },
                        manualAsr = asr.takeIf { source == PrayerTimeSource.MANUAL },
                        manualMaghrib = maghrib.takeIf { source == PrayerTimeSource.MANUAL },
                        manualIsha = isha.takeIf { source == PrayerTimeSource.MANUAL },
                        latitude = coordinates?.latitude,
                        longitude = coordinates?.longitude,
                        minuteAdjustments = adjustments
                    )
                    if (source == PrayerTimeSource.CALCULATED) {
                        PrayerTimeCalculator.calculate(LocalDate.now(zone), zone, requireNotNull(coordinates), method, asrMethod, highLatitude, adjustments)
                    }
                    next
                }
                result.onSuccess(onSave).onFailure { error = it.message ?: "راجع البيانات المدخلة." }
            }) { Text("حفظ الإعدادات") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

private fun PrayerCalculationMethod.arabicLabel(): String = when (this) {
    PrayerCalculationMethod.EGYPTIAN_GENERAL_AUTHORITY -> "الهيئة المصرية العامة للمساحة"
    PrayerCalculationMethod.UMM_AL_QURA -> "أم القرى"
    PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE -> "رابطة العالم الإسلامي"
    PrayerCalculationMethod.NORTH_AMERICA -> "أمريكا الشمالية"
    PrayerCalculationMethod.KARACHI -> "كراتشي"
    PrayerCalculationMethod.MANUAL -> "يدوي"
}

private fun HighLatitudeRule.arabicLabel(): String = when (this) {
    HighLatitudeRule.MIDDLE_OF_NIGHT -> "منتصف الليل"
    HighLatitudeRule.ONE_SEVENTH -> "سبع الليل"
    HighLatitudeRule.ANGLE_BASED -> "حسب الزاوية"
}


@Composable
private fun SolarArc(
    progress: Float,
    primary: Color,
    secondary: Color,
    track: Color
) {
    Canvas(Modifier.fillMaxWidth().height(122.dp)) {
        val left = 16.dp.toPx()
        val right = size.width - left
        val base = size.height - 12.dp.toPx()
        val peak = 12.dp.toPx()
        val curve = Path().apply {
            moveTo(left, base)
            quadraticTo(size.width / 2f, peak, right, base)
        }
        drawPath(curve, track, style = Stroke(width = 6.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
        val t = progress.coerceIn(0f, 1f)
        val x = left + (right - left) * t
        val oneMinus = 1f - t
        val y = oneMinus * oneMinus * base + 2f * oneMinus * t * peak + t * t * base
        drawCircle(primary.copy(alpha = .20f), radius = 17.dp.toPx(), center = Offset(x, y))
        drawCircle(secondary, radius = 9.dp.toPx(), center = Offset(x, y))
        drawCircle(Color.White.copy(alpha = .92f), radius = 3.dp.toPx(), center = Offset(x, y))
    }
}


/** Keeps parent dashboard refreshes aligned to 15-second boundaries without rapid retry loops. */
internal fun prayerDashboardRefreshDelayMillis(clockMillis: Long): Long =
    (15_000L - (clockMillis % 15_000L)).coerceAtLeast(250L)
