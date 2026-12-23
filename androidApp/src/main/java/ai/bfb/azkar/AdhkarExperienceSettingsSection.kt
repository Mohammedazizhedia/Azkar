package ai.bfb.azkar

import android.content.Intent
import android.net.Uri
import android.provider.Settings

import ai.bfb.azkar.data.experience.SharedPreferencesAdhkarExperiencePreferencesRepository
import ai.bfb.azkar.domain.experience.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** User-facing controls for the additive Adhkar experience preference store. */
@Composable
internal fun AdhkarExperienceSettingsSection(
    adhkar: List<Dhikr>,
    onResetSubgroup: (String, String) -> Unit
) {
    val context = LocalContext.current
    val repository = remember(context) {
        SharedPreferencesAdhkarExperiencePreferencesRepository(context.applicationContext)
    }
    var bubble by remember(repository) {
        mutableStateOf(runCatching { repository.loadBubble() }.getOrDefault(DhikrBubblePreferences()))
    }
    var savedBubble by remember(repository) { mutableStateOf(bubble) }
    var curtain by remember(repository) {
        mutableStateOf(runCatching { repository.loadCurtain() }.getOrDefault(AdhkarCurtainPreferences()))
    }
    var restoration by remember(repository) {
        mutableStateOf(runCatching { repository.loadRestoration() }.getOrDefault(HiddenAdhkarRestorationPreferences()))
    }
    var storageError by remember { mutableStateOf<String?>(null) }
    var showSubgroupResetPicker by remember { mutableStateOf(false) }
    val subgroupResetOptions = remember(adhkar) {
        adhkar.filter { !it.subgroupId.isNullOrBlank() }
            .groupBy { it.categoryId to requireNotNull(it.subgroupId) }
            .map { (key, items) ->
                Triple(key.first, key.second, "${items.first().categoryLabel} — ${items.first().subgroupLabel ?: key.second}")
            }
            .sortedBy { it.third }
    }

    // The persistent notification can disable the outside-app bubble while this screen
    // remains composed in the background. Observe the same preference file so the switch
    // reflects that durable change when the user returns, instead of showing a stale ON state.
    DisposableEffect(context, repository) {
        val preferences = context.getSharedPreferences(
            SharedPreferencesAdhkarExperiencePreferencesRepository.PREFERENCES_NAME,
            android.content.Context.MODE_PRIVATE
        )
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            runCatching { repository.loadBubble() }.onSuccess { latest ->
                if (bubble == savedBubble) bubble = latest
                savedBubble = latest
            }
            runCatching { repository.loadCurtain() }.onSuccess { curtain = it }
            runCatching { repository.loadRestoration() }.onSuccess { restoration = it }
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    var showOverlayPermissionDialog by remember { mutableStateOf(false) }
    var pendingOverlayEnable by remember { mutableStateOf(false) }
    fun saveBubble(next: DhikrBubblePreferences) {
        // Bubble Studio edits remain a draft until the user explicitly applies them.
        bubble = next
        storageError = null
    }
    fun applyBubbleDraft() {
        runCatching { repository.saveBubble(bubble) }
            .onSuccess {
                savedBubble = bubble
                storageError = null
                OutsideAppDhikrBubbleService.sync(
                    context.applicationContext, bubble, null, appForeground = true
                )
            }
            .onFailure { storageError = it.message ?: "تعذر حفظ إعدادات الفقاعة" }
    }
    fun cancelBubbleDraft() {
        bubble = savedBubble
        storageError = null
    }
    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (pendingOverlayEnable) {
            pendingOverlayEnable = false
            if (Settings.canDrawOverlays(context)) {
                saveBubble(bubble.copy(showOutsideApp = true))
            } else {
                storageError = "لم يُمنح إذن الظهور فوق التطبيقات؛ ستظل الفقاعة الخارجية متوقفة."
            }
        }
    }

    fun saveCurtain(next: AdhkarCurtainPreferences) {
        runCatching { repository.saveCurtain(next) }
            .onSuccess { curtain = next; storageError = null }
            .onFailure { storageError = it.message ?: "تعذر حفظ إعدادات الستارة" }
    }
    fun saveRestoration(next: HiddenAdhkarRestorationPreferences) {
        runCatching { repository.saveRestoration(next) }
            .onSuccess { restoration = next; storageError = null }
            .onFailure { storageError = it.message ?: "تعذر حفظ إعدادات الاستعادة" }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("فقاعة الذكر", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text("فقاعة زجاجية شفافة بألوان هادئة وحركة انسيابية. الضغطة تفتحها، والضغط المطول ينفذ تأثير الانفجار الزجاجي ثم يخفيها.", style = MaterialTheme.typography.bodySmall)
                PreferenceSwitchRow("تفعيل الفقاعة", "المفتاح الرئيسي لإظهار الفقاعة.", bubble.enabled) {
                    saveBubble(bubble.copy(enabled = it))
                }
                PreferenceSwitchRow("داخل تطبيق Azkar", "تظهر أثناء تصفح الأذكار وباقي صفحات التطبيق المسموح بها.", bubble.showInApp) {
                    saveBubble(bubble.copy(showInApp = it))
                }
                PreferenceSwitchRow(
                    "خارج التطبيق",
                    if (Settings.canDrawOverlays(context)) "الإذن متاح على هذا الجهاز." else "يحتاج إذن الظهور فوق التطبيقات؛ لن تعمل الفقاعة قبل منحه.",
                    bubble.showOutsideApp && Settings.canDrawOverlays(context)
                ) { enabled ->
                    if (!enabled) {
                        saveBubble(bubble.copy(showOutsideApp = false))
                    } else if (Settings.canDrawOverlays(context)) {
                        saveBubble(bubble.copy(showOutsideApp = true))
                    } else {
                        pendingOverlayEnable = true
                        showOverlayPermissionDialog = true
                    }
                }
                Text(
                    "الظهور فوق شاشة القفل غير مضمون؛ Android والشركة المصنعة يتحكمان في ذلك. لن نعرض مفتاحًا يوحي بضمان وظيفة غير مدعومة حاليًا.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                PreferenceSliderRow("الشفافية", "${bubble.opacityPercent}%", bubble.opacityPercent.toFloat(), 0f..100f) {
                    saveBubble(bubble.copy(opacityPercent = it.toInt().coerceIn(0, 100)))
                }
                PreferenceSliderRow("حجم الفقاعة", "${bubble.sizeDp} dp", bubble.sizeDp.toFloat(), 40f..160f) {
                    saveBubble(bubble.copy(sizeDp = it.toInt().coerceIn(40, 160)))
                }
                PreferenceSwitchRow(
                    "إظهار الأذكار الطويلة في الفقاعات",
                    "متوقف افتراضيًا: تُستبعد الأذكار الطويلة من الفقاعة الداخلية والخارجية والسلسلة. عند التفعيل يظهر النص كاملًا دون قص، مع تمرير رأسي مريح داخل الفقاعة.",
                    bubble.longTextDisplayEnabled
                ) { enabled ->
                    saveBubble(bubble.copy(longTextDisplayEnabled = enabled))
                }
                PreferenceSliderRow("مدة الظهور", "${bubble.durationMinutes} دقيقة", bubble.durationMinutes.toFloat(), 1f..240f) {
                    saveBubble(bubble.copy(durationMinutes = it.toInt().coerceIn(1, 240)))
                }
                Text("ألوان الفقاعة", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(BubblePalette.AURORA, BubblePalette.PEARL, BubblePalette.OCEAN, BubblePalette.LAVENDER).forEach { palette ->
                        FilterChip(
                            selected = bubble.palette == palette,
                            onClick = { saveBubble(bubble.copy(palette = palette)) },
                            label = { Text(when (palette) {
                                BubblePalette.AURORA -> "شفق"
                                BubblePalette.PEARL -> "لؤلؤ"
                                BubblePalette.OCEAN -> "محيط"
                                BubblePalette.LAVENDER -> "لافندر"
                                else -> palette.name
                            }) }
                        )
                    }
                }
                Text("سلسلة الفقاعات — Chain of Bubbles", style = MaterialTheme.typography.titleSmall)
                PreferenceSwitchRow(
                    "تفعيل سلسلة الفقاعات داخل التطبيق",
                    "تُطلق فقاعات تحمل أذكارًا مختلفة من أسفل الشاشة. يمكن إيقافها في أي وقت.",
                    bubble.chainEnabled
                ) { saveBubble(bubble.copy(chainEnabled = it)) }
                PreferenceSliderRow(
                    "الفاصل بين السلاسل",
                    "${bubble.chainIntervalSeconds} ثانية",
                    bubble.chainIntervalSeconds.toFloat(),
                    5f..600f
                ) { saveBubble(bubble.copy(chainIntervalSeconds = it.toInt().coerceIn(5, 600))) }
                PreferenceSliderRow(
                    "عدد الفقاعات في السلسلة",
                    "${bubble.bubblesPerChain}",
                    bubble.bubblesPerChain.toFloat(),
                    1f..20f
                ) { saveBubble(bubble.copy(bubblesPerChain = it.toInt().coerceIn(1, 20))) }
                PreferenceSliderRow(
                    "أقصى عدد ظاهر معًا",
                    "${bubble.maxConcurrentBubbles}",
                    bubble.maxConcurrentBubbles.toFloat(),
                    1f..10f
                ) { saveBubble(bubble.copy(maxConcurrentBubbles = it.toInt().coerceIn(1, 10))) }
                PreferenceSliderRow(
                    "عدد السلاسل",
                    if (bubble.chainCount == 0) "مستمر" else "${bubble.chainCount}",
                    bubble.chainCount.toFloat(),
                    0f..100f
                ) { saveBubble(bubble.copy(chainCount = it.toInt().coerceIn(0, 100))) }
                PreferenceSliderRow(
                    "حجم فقاعات السلسلة",
                    "${bubble.chainBubbleSizeDp} dp",
                    bubble.chainBubbleSizeDp.toFloat(),
                    32f..120f
                ) { saveBubble(bubble.copy(chainBubbleSizeDp = it.toInt().coerceIn(32, 120))) }
                PreferenceSliderRow(
                    "مدة صعود الفقاعة — تحكم في السرعة",
                    "${bubble.chainRiseDurationSeconds} ثانية (الأطول أبطأ)",
                    bubble.chainRiseDurationSeconds.toFloat(),
                    15f..180f
                ) { saveBubble(bubble.copy(chainRiseDurationSeconds = it.toInt().coerceIn(15, 180))) }
                Text(
                    "تُطبق إعدادات السلسلة والصوت والحركة مع زر تطبيق التغييرات. يتوقف تحرك الفقاعة مؤقتًا أثناء فتح نص الذكر للقراءة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("الحركة", style = MaterialTheme.typography.labelLarge)
                PreferenceSwitchRow(
                    "تفعيل الحركة",
                    "يطبق نمط الحركة على الفقاعة الفردية والسلسلة والفقاعة الخارجية.",
                    bubble.motionEnabled
                ) { saveBubble(bubble.copy(motionEnabled = it)) }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(BubbleMotion.STILL, BubbleMotion.GENTLE_DRIFT, BubbleMotion.WIND_FLOAT).forEach { motion ->
                        FilterChip(
                            selected = bubble.motion == motion,
                            onClick = { saveBubble(bubble.copy(motion = motion)) },
                            label = { Text(when (motion) {
                                BubbleMotion.STILL -> "ثابتة"
                                BubbleMotion.GENTLE_DRIFT -> "انسيابية"
                                BubbleMotion.WIND_FLOAT -> "تحركها الرياح"
                            }) }
                        )
                    }
                }
                PreferenceSwitchRow("الاهتزاز اللمسي", "اهتزاز خفيف عند التفاعل مع الفقاعة.", bubble.hapticsEnabled) {
                    saveBubble(bubble.copy(hapticsEnabled = it))
                }
                PreferenceSwitchRow("التنبيه الصوتي", "صوت خفيف عند التفاعل مع الفقاعة وعند ظهور كل فقاعة في السلسلة.", bubble.soundEnabled) {
                    saveBubble(bubble.copy(soundEnabled = it))
                }
                Text(
                    "التذكير التلقائي في أوقات الصباح والمساء والصلاة وفترة الهدوء لم يُربط بعد بمحرك الجدولة؛ أُخفيت مفاتيحه مؤقتًا حتى لا تظهر خيارات لا تنفّذ فعلًا.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = { applyBubbleDraft() }, enabled = bubble != savedBubble) {
                        Text("تطبيق التغييرات")
                    }
                    TextButton(onClick = { cancelBubbleDraft() }, enabled = bubble != savedBubble) {
                        Text("إلغاء")
                    }
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("الستارة الجانبية", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text("قائمة تنقل خاصة بتصفح الأذكار، ويمكن فتحها بالسحب من الحافتين.", style = MaterialTheme.typography.bodySmall)
                PreferenceSwitchRow("تفعيل الستارة", "إظهار أو إخفاء الستارة بالكامل.", curtain.enabled) { enabled ->
                    val needsRightEdge = enabled && !curtain.openFromRightEdge && !curtain.openFromLeftEdge && !curtain.showHamburgerTrigger
                    saveCurtain(curtain.copy(enabled = enabled, openFromRightEdge = curtain.openFromRightEdge || needsRightEdge))
                }
                PreferenceSwitchRow("السحب من اليمين", "فتح الستارة من الحافة اليمنى.", curtain.openFromRightEdge) {
                    val nextRight = it
                    val nextLeft = curtain.openFromLeftEdge
                    saveCurtain(curtain.copy(
                        openFromRightEdge = nextRight,
                        enabled = curtain.enabled && (nextRight || nextLeft || curtain.showHamburgerTrigger)
                    ))
                }
                PreferenceSwitchRow("السحب من اليسار", "فتح الستارة من الحافة اليسرى.", curtain.openFromLeftEdge) {
                    val nextLeft = it
                    val nextRight = curtain.openFromRightEdge
                    saveCurtain(curtain.copy(
                        openFromLeftEdge = nextLeft,
                        enabled = curtain.enabled && (nextRight || nextLeft || curtain.showHamburgerTrigger)
                    ))
                }
                PreferenceSwitchRow("إظهار زر الثلاث شرط", "اختياري؛ يمكن الاعتماد على السحب فقط.", curtain.showHamburgerTrigger) {
                    val next = it
                    saveCurtain(curtain.copy(
                        showHamburgerTrigger = next,
                        enabled = curtain.enabled && (next || curtain.openFromRightEdge || curtain.openFromLeftEdge)
                    ))
                }
                Text("طريقة العرض", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(DrawerPresentation.LIST, DrawerPresentation.COMPACT_LIST, DrawerPresentation.GRID_CARDS).forEach { mode ->
                        FilterChip(
                            selected = curtain.presentation == mode,
                            onClick = { saveCurtain(curtain.copy(presentation = mode)) },
                            label = { Text(when (mode) {
                                DrawerPresentation.LIST -> "قائمة"
                                DrawerPresentation.COMPACT_LIST -> "قائمة مضغوطة"
                                DrawerPresentation.GRID_CARDS -> "شبكة"
                            }) }
                        )
                    }
                }
                PreferenceSwitchRow("إظهار الأيقونات", "التحكم في ظهور أيقونات عناصر الستارة.", curtain.showIcons) {
                    saveCurtain(curtain.copy(showIcons = it))
                }
                PreferenceSwitchRow("إظهار أسماء العناصر", "إظهار أو إخفاء عناوين القوائم.", curtain.showLabels) {
                    saveCurtain(curtain.copy(showLabels = it))
                }
                PreferenceSliderRow("عرض الستارة", "${curtain.widthPercent.coerceIn(60, 84)}%", curtain.widthPercent.coerceIn(60, 84).toFloat(), 60f..84f) {
                    saveCurtain(curtain.copy(widthPercent = it.toInt().coerceIn(60, 84)))
                }
                PreferenceSliderRow("حجم الأيقونات", "${curtain.iconSizeDp.coerceIn(16, 24)} dp", curtain.iconSizeDp.coerceIn(16, 24).toFloat(), 16f..24f) {
                    saveCurtain(curtain.copy(iconSizeDp = it.toInt().coerceIn(16, 24)))
                }
                Text(
                    "التحكم في تقليل حركة انتقالات الستارة مؤجل؛ لن يظهر كمفتاح قبل ربطه فعليًا بحركة الفتح والإغلاق.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("استعادة الأذكار المخفية", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text("تحكم في استعادة الظهور وتصفير إنجاز القائمة، دون حذف الأذكار أو تغيير أهدافها.", style = MaterialTheme.typography.bodySmall)
                PreferenceSwitchRow("استعادة عند الخروج من فئة غير مكتملة", "يعيد إظهار المخفي عند مغادرة الفئة قبل إكمال أذكارها.", restoration.restoreWhenLeavingIncompleteCategory) {
                    saveRestoration(restoration.copy(restoreWhenLeavingIncompleteCategory = it))
                }
                PreferenceSwitchRow("استعادة عند الخروج والعودة", "يعيد إظهار الأذكار المخفية عند مغادرة الفئة ثم فتحها مرة أخرى دون تصفير العدادات.", restoration.restoreWhenLeavingAndReturning) {
                    saveRestoration(restoration.copy(restoreWhenLeavingAndReturning = it))
                }
                PreferenceSwitchRow(
                    "تصفير القائمة المكتملة عند العودة",
                    "لا يحدث التصفير إلا بعد اكتمال كل أذكار القائمة والخروج منها ثم فتحها مرة أخرى. القوائم غير المكتملة تحتفظ بتقدمها.",
                    restoration.resetCompletedListOnReentry
                ) {
                    saveRestoration(restoration.copy(resetCompletedListOnReentry = it))
                }
                Text("نطاق إعادة التصفير", style = MaterialTheme.typography.labelLarge)
                Text(
                    if (restoration.resetScope == AdhkarCompletedListResetScope.ALL_COLLECTIONS)
                        "العامة والفرعية: تظل الفرعيات على حالها حتى تكتمل القائمة الرئيسية كلها، ثم تُعاد جميعها عند الرجوع."
                    else
                        "الفرعية فقط: كل مجموعة فرعية تُصفّر وتظهر من جديد بعد اكتمالها والخروج منها ثم فتحها.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = restoration.resetScope == AdhkarCompletedListResetScope.ALL_COLLECTIONS,
                        onClick = { saveRestoration(restoration.copy(resetScope = AdhkarCompletedListResetScope.ALL_COLLECTIONS)) },
                        label = { Text("العامة والفرعية") }
                    )
                    FilterChip(
                        selected = restoration.resetScope == AdhkarCompletedListResetScope.SUBGROUPS_ONLY,
                        onClick = { saveRestoration(restoration.copy(resetScope = AdhkarCompletedListResetScope.SUBGROUPS_ONLY)) },
                        label = { Text("الفرعية فقط") }
                    )
                }
                TextButton(
                    onClick = { showSubgroupResetPicker = true },
                    enabled = subgroupResetOptions.isNotEmpty()
                ) { Text("تصفير مجموعة فرعية منفردة") }
                Text("التصفير يمسح إنجاز الجلسة فقط؛ لا يغيّر العدد المستهدف أو إجمالي التكرارات التاريخي.", style = MaterialTheme.typography.bodySmall)
                Text("زر التراجع العادي يحتفظ بوظيفته الحالية. الضغط المطول عليه يستعيد جميع الأذكار المخفية.", style = MaterialTheme.typography.bodySmall)
            }
        }
        if (showSubgroupResetPicker) {
        AlertDialog(
            onDismissRequest = { showSubgroupResetPicker = false },
            title = { Text("اختيار مجموعة فرعية للتصفير") },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    subgroupResetOptions.forEach { (categoryId, subgroupId, label) ->
                        TextButton(
                            onClick = {
                                onResetSubgroup(categoryId, subgroupId)
                                showSubgroupResetPicker = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(label) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSubgroupResetPicker = false }) { Text("إغلاق") }
            }
        )
    }

    if (showOverlayPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showOverlayPermissionDialog = false; pendingOverlayEnable = false },
            title = { Text("السماح بظهور فقاعة الذكر") },
            text = {
                Text("سيظهر عنصر عائم صغير فوق التطبيقات الأخرى لتذكيرك بالذكر. يمكنك إيقافه في أي وقت من إعدادات Azkar أو من إشعاره المستمر. Android سيطلب منك منح الإذن يدويًا من صفحة النظام.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showOverlayPermissionDialog = false
                    overlayPermissionLauncher.launch(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                    )
                }) { Text("فتح إعدادات الإذن") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showOverlayPermissionDialog = false
                    pendingOverlayEnable = false
                }) { Text("ليس الآن") }
            }
        )
    }

    if (storageError != null) {
            Text(storageError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun PreferenceSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun PreferenceSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(valueLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}
