package ai.bfb.azkar

import ai.bfb.azkar.data.widget.SharedPreferencesPrayerDashboardRepository
import ai.bfb.azkar.domain.widget.*
import java.time.LocalDate
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

@Composable
internal fun PrayerDashboardScreen(
    background: Color, surface: Color, accent: Color, text: Color, muted: Color,
    onBack: () -> Unit, onOpenSetup: () -> Unit, cardCornerRadius: Float,
    glassOpacity: Float = 0.76f, glassGlow: Float = 0.24f,
    isDarkAppearance: Boolean = false
) {
    val context = LocalContext.current
    val repository = remember(context) { SharedPreferencesPrayerDashboardRepository(context.applicationContext) }
    val settingsResult = remember(repository) { runCatching { repository.load() } }
    val settings = settingsResult.getOrNull()
    val settingsError = settingsResult.exceptionOrNull()?.message
    val automationRepository = remember(context) { PrayerAutomationRepository(context.applicationContext) }
    var automation by remember(automationRepository) { mutableStateOf(automationRepository.load()) }
    var automationMessage by remember { mutableStateOf<String?>(null) }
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
        if (settings != null && (automation.prayerNotifications || automation.iqamaReminder || automation.smartSilentMode)) {
            PrayerAlarmScheduler.scheduleUpcoming(context.applicationContext)
        }
    }
    var clock by remember { mutableLongStateOf(System.currentTimeMillis()) }
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) {
        while (true) {
            clock = System.currentTimeMillis()
            delay(1_000)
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
            val today = prayerTimesFor(config, date)
            val tomorrow = prayerTimesFor(config, date.plusDays(1))
            today to tomorrow
        }
    }
    val current = if (now != null && scheduleResult.isSuccess) {
        val (today, tomorrow) = scheduleResult.getOrThrow()
        Triple(now, today, PrayerCountdownCalculator.nextPrayer(now, today, tomorrow))
    } else null
    val formatter = DateTimeFormatter.ofPattern(
        if (settings?.use24HourClock == false) "hh:mm a" else "HH:mm", Locale("ar", "EG")
    )
    var showMonthlyTimetable by remember { mutableStateOf(false) }
    var showSolarDetails by remember { mutableStateOf(false) }
    var showTimetableDetails by remember { mutableStateOf(false) }
    var showAutomationDetails by remember { mutableStateOf(false) }
    Column(
        with(AzkarVisualTokens) { Modifier.fillMaxSize().auroraBackground(isDarkAppearance, background) }
            .padding(horizontal = AzkarDesignTokens.SCREEN_HORIZONTAL_PADDING_DP.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = text) }
            Column(Modifier.weight(1f)) {
                Text("الصلاة والقبلة", color = text, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("لوحة يومية مستقلة لمواقيت الصلاة", color = muted, fontSize = 12.sp)
            }
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 112.dp)) {
            if (settings == null || current == null) {
                item {
                    AzkarGlassSurface(modifier = Modifier.fillMaxWidth(), tint = surface.copy(alpha = 1f), accent = accent, opacity = glassOpacity, glow = glassGlow, cornerRadius = cardCornerRadius.coerceIn(8f, 30f).dp) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("ابدأ بإعداد مواقيت الصلاة", color = text, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text(settingsError ?: scheduleResult.exceptionOrNull()?.message ?: "اختر جدولًا يدويًا أو أدخل إحداثيات الموقع وطريقة الحساب.", color = muted, fontSize = 13.sp)
                            Button(onClick = onOpenSetup, modifier = Modifier.fillMaxWidth()) { Text("فتح إعدادات المواقيت") }
                        }
                    }
                }
            } else {
                val now = current.first
                val today = current.second
                val next = current.third
                item {
                    val seconds = next.remaining.seconds.coerceAtLeast(0)
                    val hours = seconds / 3600
                    val minutes = (seconds % 3600) / 60
                    val remainingSeconds = seconds % 60
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(AzkarVisualTokens.CARD_RADIUS_DP.dp),
                        color = Color.Transparent
                    ) {
                        Column(
                            Modifier.fillMaxWidth()
                                .background(AzkarVisualTokens.primaryGradient(isDarkAppearance))
                                .padding(horizontal = 18.dp, vertical = 17.dp),
                            verticalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(settings?.locationLabel.orEmpty(), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(ArabicDashboardDate.weekday(now.toLocalDate()) + " • " + ArabicDashboardDate.gregorian(now.toLocalDate()), color = Color.White.copy(alpha = .82f), fontSize = 10.sp)
                                }
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("التاريخ الهجري", color = Color.White.copy(alpha = .82f), fontSize = 10.sp)
                                    Text(ArabicDashboardDate.hijriUmmAlQura(now.toLocalDate()) + " هـ", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            HorizontalDivider(color = Color.White.copy(alpha = .24f))
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("الصلاة القادمة", color = Color.White.copy(alpha = .82f), fontSize = 12.sp)
                                Text(next.name.arabicLabel, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                                Text(next.at.format(formatter), color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.ExtraBold)
                                Text("باقٍ على الأذان", color = Color.White.copy(alpha = .82f), fontSize = 11.sp)
                                Row(
                                    Modifier.clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = .16f))
                                        .padding(horizontal = 16.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(hours.toString().padStart(2, '0'), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                    Text("س", color = Color.White.copy(alpha = .82f), fontSize = 11.sp)
                                    Text(minutes.toString().padStart(2, '0'), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                    Text("د", color = Color.White.copy(alpha = .82f), fontSize = 11.sp)
                                    Text(remainingSeconds.toString().padStart(2, '0'), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                    Text("ث", color = Color.White.copy(alpha = .82f), fontSize = 11.sp)
                                }
                            }
                            LinearProgressIndicator(
                                progress = { (1f - (seconds / 43_200f)).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                                color = Color.White,
                                trackColor = Color.White.copy(alpha = .24f)
                            )
                            Text("التوقيت المحلي • ${now.zone.id}", modifier = Modifier.fillMaxWidth(), color = Color.White.copy(alpha = .82f), fontSize = 10.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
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
                        tint = AzkarVisualTokens.colors(isDarkAppearance).surface,
                        accent = accent,
                        opacity = 1f,
                        glow = 0f,
                        cornerRadius = AzkarVisualTokens.CARD_RADIUS_DP.dp
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("مسار الشمس اليوم", color = text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            SolarArc(
                                progress = sunProgress,
                                primary = AzkarVisualTokens.colors(isDarkAppearance).primary,
                                secondary = AzkarVisualTokens.colors(isDarkAppearance).secondary,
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
                        cornerRadius = AzkarDesignTokens.STANDARD_CARD_RADIUS_DP.dp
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
                                Text("مواقيت اليوم", color = text, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text("حسب إعداداتك", color = muted, fontSize = 10.sp)
                            }
                            Row(
                                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PrayerName.values().forEach { prayer ->
                                    val isNextPrayer = prayer == next.name
                                    Column(
                                        Modifier.width(104.dp).heightIn(min = 88.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(if (isNextPrayer) accent.copy(alpha = .16f) else AzkarVisualTokens.colors(isDarkAppearance).surface2)
                                            .padding(horizontal = 11.dp, vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(prayer.arabicLabel, color = if (isNextPrayer) accent else text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Text(today.prayerTime(prayer).format(formatter), color = text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        if (isNextPrayer) Text("القادمة", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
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
                    AzkarGlassSurface(modifier = Modifier.fillMaxWidth(), tint = surface.copy(alpha = 1f), accent = accent, opacity = glassOpacity, glow = glassGlow, cornerRadius = (AzkarDesignTokens.STANDARD_CARD_RADIUS_DP.dp)) {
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
                    AzkarGlassSurface(modifier = Modifier.fillMaxWidth(), tint = surface.copy(alpha = 1f), accent = accent, opacity = glassOpacity, glow = glassGlow, cornerRadius = (AzkarDesignTokens.STANDARD_CARD_RADIUS_DP.dp)) {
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("تذكير الإقامة", color = text, fontWeight = FontWeight.SemiBold)
                                    Text("تنبيه مستقل بعد دخول وقت الصلاة", color = muted, fontSize = 11.sp)
                                }
                                Switch(checked = automation.iqamaReminder, onCheckedChange = { automation = automation.copy(iqamaReminder = it) })
                            }
                            Text("موعد تذكير الإقامة: بعد " + automation.iqamaDelayMinutes + " دقيقة", color = text, fontSize = 12.sp)
                            Slider(value = automation.iqamaDelayMinutes.toFloat(), onValueChange = {
                                automation = automation.copy(iqamaDelayMinutes = (it / 5f).toInt() * 5)
                            }, valueRange = 5f..60f, steps = 10, enabled = automation.iqamaReminder)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("الصامت الذكي", color = text, fontWeight = FontWeight.SemiBold)
                                    Text("يستخدم عدم الإزعاج؛ يتطلب إذن الوصول الخاص", color = muted, fontSize = 11.sp)
                                }
                                Switch(checked = automation.smartSilentMode, onCheckedChange = { automation = automation.copy(smartSilentMode = it) })
                            }
                            Text("الصلاة التي تريد تفعيل التنبيه والصامت لها", color = muted, fontSize = 12.sp)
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
                                    automationMessage = if (automation.smartSilentMode && !quietPermissionGranted) {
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
                    AzkarGlassSurface(modifier = Modifier.fillMaxWidth(), tint = surface.copy(alpha = 1f), accent = accent, opacity = glassOpacity, glow = glassGlow, cornerRadius = (AzkarDesignTokens.STANDARD_CARD_RADIUS_DP.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("اتجاه القبلة", color = text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            val config = settings
                            val coords = if (config?.latitude != null && config.longitude != null) PrayerCoordinates(config.latitude, config.longitude) else null
                            if (coords == null) Text("أضف إحداثيات موقعك يدويًا من إعدادات المواقيت لحساب اتجاه القبلة.", color = muted, fontSize = 13.sp)
                            else QiblaCompass(
                                qiblaBearing = QiblaBearingCalculator.bearingFrom(coords),
                                coordinates = coords,
                                accent = accent,
                                text = text,
                                muted = muted
                            )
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
                    OutlinedButton(onClick = onOpenSetup, modifier = Modifier.fillMaxWidth()) { Text("تعديل الموقع وطريقة الحساب والمواقيت") }
                }
            }
        }
    }
}


@Composable
private fun PrayerExpandableHeader(
    title: String,
    subtitle: String,
    expanded: Boolean,
    accent: Color,
    text: Color,
    muted: Color,
    onToggle: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().animateContentSize()
            .pointerInput(expanded) {
                var drag = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, amount -> drag += amount },
                    onDragEnd = {
                        if (drag < -48f) onToggle(true)
                        else if (drag > 48f) onToggle(false)
                        drag = 0f
                    }
                )
            }
            .clickable { onToggle(!expanded) },
        shape = RoundedCornerShape(15.dp),
        color = accent.copy(alpha = .07f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .16f)),
        shadowElevation = 0.dp
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = muted, fontSize = 10.sp)
            }
            Icon(
                if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "طي القسم" else "فتح القسم",
                tint = accent
            )
        }
    }
}

internal fun prayerTimesFor(config: PrayerDashboardPreferences, date: LocalDate): PrayerTimesDay {
    if (config.source == PrayerTimeSource.CALCULATED) {
        return PrayerTimeCalculator.calculate(
            date, ZoneId.of(config.timeZoneId),
            PrayerCoordinates(requireNotNull(config.latitude), requireNotNull(config.longitude)),
            config.calculationMethod, config.asrMethod, config.highLatitudeRule, config.minuteAdjustments
        )
    }
    return PrayerTimesDay(
        date, LocalTime.parse(requireNotNull(config.manualFajr)),
        LocalTime.parse(requireNotNull(config.manualSunrise)), LocalTime.parse(requireNotNull(config.manualDhuhr)),
        LocalTime.parse(requireNotNull(config.manualAsr)), LocalTime.parse(requireNotNull(config.manualMaghrib)),
        LocalTime.parse(requireNotNull(config.manualIsha)), "جدول يدوي • " + config.locationLabel
    )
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
