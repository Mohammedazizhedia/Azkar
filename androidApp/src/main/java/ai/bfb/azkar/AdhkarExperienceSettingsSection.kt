package ai.bfb.azkar

import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import java.util.Locale

import ai.bfb.azkar.data.experience.SharedPreferencesAdhkarExperiencePreferencesRepository
import ai.bfb.azkar.domain.experience.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
internal fun AdhkarExperienceSettingsSection() {
    val context = LocalContext.current
    val repository = remember(context) {
        SharedPreferencesAdhkarExperiencePreferencesRepository(context.applicationContext)
    }
    var bubble by remember(repository) {
        mutableStateOf(runCatching { repository.loadBubble() }.getOrDefault(DhikrBubblePreferences()))
    }
    var curtain by remember(repository) {
        mutableStateOf(runCatching { repository.loadCurtain() }.getOrDefault(AdhkarCurtainPreferences()))
    }
    var restoration by remember(repository) {
        mutableStateOf(runCatching { repository.loadRestoration() }.getOrDefault(HiddenAdhkarRestorationPreferences()))
    }
    var storageError by remember { mutableStateOf<String?>(null) }
    var showOverlayPermissionDialog by remember { mutableStateOf(false) }
    var pendingOverlayEnable by remember { mutableStateOf(false) }
    fun saveBubble(next: DhikrBubblePreferences) {
        runCatching { repository.saveBubble(next) }
            .onSuccess {
            bubble = next
            storageError = null
            OutsideAppDhikrBubbleService.sync(
                context.applicationContext, next, "سبحان الله وبحمده", appForeground = true
            )
        }
            .onFailure { storageError = it.message ?: "تعذر حفظ إعدادات الفقاعة" }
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
                PreferenceSliderRow("مدة الظهور", "${bubble.durationMinutes} دقيقة", bubble.durationMinutes.toFloat(), 1f..240f) {
                    saveBubble(bubble.copy(durationMinutes = it.toInt().coerceIn(1, 240)))
                }
                Text("ألوان الفقاعة", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(BubblePalette.AURORA, BubblePalette.PEARL, BubblePalette.OCEAN).forEach { palette ->
                        FilterChip(
                            selected = bubble.palette == palette,
                            onClick = { saveBubble(bubble.copy(palette = palette)) },
                            label = { Text(when (palette) {
                                BubblePalette.AURORA -> "شفق"
                                BubblePalette.PEARL -> "لؤلؤ"
                                BubblePalette.OCEAN -> "محيط"
                                else -> palette.name
                            }) }
                        )
                    }
                }
                Text("الحركة", style = MaterialTheme.typography.labelLarge)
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
                PreferenceSwitchRow("الاهتزاز اللمسي", "تنبيه اهتزازي عند موعد الذكر أو التفاعل.", bubble.hapticsEnabled) {
                    saveBubble(bubble.copy(hapticsEnabled = it))
                }
                PreferenceSwitchRow("التنبيه الصوتي", "صوت مستقل يمكن إيقافه.", bubble.soundEnabled) {
                    saveBubble(bubble.copy(soundEnabled = it))
                }
                Text("مواعيد الظهور", style = MaterialTheme.typography.labelLarge)
                PreferenceSwitchRow("أذكار الصباح", "إظهار الفقاعة عند موعد أذكار الصباح.", bubble.morningTriggerEnabled) {
                    saveBubble(bubble.copy(morningTriggerEnabled = it))
                }
                PreferenceSwitchRow("أذكار المساء", "إظهار الفقاعة عند موعد أذكار المساء.", bubble.eveningTriggerEnabled) {
                    saveBubble(bubble.copy(eveningTriggerEnabled = it))
                }
                PreferenceSwitchRow("مواقيت الصلاة", "إظهار الفقاعة عند دخول وقت الصلاة.", bubble.prayerTriggerEnabled) {
                    saveBubble(bubble.copy(prayerTriggerEnabled = it))
                }
                PreferenceTimeRow("موعد أذكار الصباح", bubble.morningTimeMinuteOfDay) {
                    TimePickerDialog(context, { _, hour, minute ->
                        saveBubble(bubble.copy(morningTimeMinuteOfDay = hour * 60 + minute))
                    }, bubble.morningTimeMinuteOfDay / 60, bubble.morningTimeMinuteOfDay % 60, true).show()
                }
                PreferenceTimeRow("موعد أذكار المساء", bubble.eveningTimeMinuteOfDay) {
                    TimePickerDialog(context, { _, hour, minute ->
                        saveBubble(bubble.copy(eveningTimeMinuteOfDay = hour * 60 + minute))
                    }, bubble.eveningTimeMinuteOfDay / 60, bubble.eveningTimeMinuteOfDay % 60, true).show()
                }
                PreferenceSwitchRow("فترة الهدوء", "احترام وقت الهدوء عند جدولة التنبيهات.", bubble.quietHoursEnabled) {
                    saveBubble(bubble.copy(quietHoursEnabled = it))
                }
                if (bubble.quietHoursEnabled) {
                    PreferenceTimeRow("بداية الهدوء", bubble.quietStartMinuteOfDay) {
                        TimePickerDialog(context, { _, hour, minute ->
                            saveBubble(bubble.copy(quietStartMinuteOfDay = hour * 60 + minute))
                        }, bubble.quietStartMinuteOfDay / 60, bubble.quietStartMinuteOfDay % 60, true).show()
                    }
                    PreferenceTimeRow("نهاية الهدوء", bubble.quietEndMinuteOfDay) {
                        TimePickerDialog(context, { _, hour, minute ->
                            saveBubble(bubble.copy(quietEndMinuteOfDay = hour * 60 + minute))
                        }, bubble.quietEndMinuteOfDay / 60, bubble.quietEndMinuteOfDay % 60, true).show()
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
                PreferenceSliderRow("عرض الستارة", "${curtain.widthPercent}%", curtain.widthPercent.toFloat(), 60f..90f) {
                    saveCurtain(curtain.copy(widthPercent = it.toInt().coerceIn(60, 90)))
                }
                PreferenceSliderRow("حجم الأيقونات", "${curtain.iconSizeDp} dp", curtain.iconSizeDp.toFloat(), 16f..32f) {
                    saveCurtain(curtain.copy(iconSizeDp = it.toInt().coerceIn(16, 32)))
                }
                PreferenceSwitchRow("تقليل الحركة", "استخدام انتقالات أخف للستارة.", curtain.reduceMotion) {
                    saveCurtain(curtain.copy(reduceMotion = it))
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("استعادة الأذكار المخفية", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text("إعدادان مستقلان؛ لا يغيّران تقدم العدّ ولا يحذفان أي ذكر.", style = MaterialTheme.typography.bodySmall)
                PreferenceSwitchRow("استعادة عند الخروج من فئة غير مكتملة", "يعيد إظهار المخفي عند مغادرة الفئة قبل إكمال أذكارها.", restoration.restoreWhenLeavingIncompleteCategory) {
                    saveRestoration(restoration.copy(restoreWhenLeavingIncompleteCategory = it))
                }
                PreferenceSwitchRow("استعادة عند الخروج والعودة", "يعيد إظهار الأذكار المخفية عند مغادرة الفئة ثم فتحها مرة أخرى.", restoration.restoreWhenLeavingAndReturning) {
                    saveRestoration(restoration.copy(restoreWhenLeavingAndReturning = it))
                }
                Text("زر التراجع العادي يحتفظ بوظيفته الحالية. الضغط المطول عليه يستعيد جميع الأذكار المخفية.", style = MaterialTheme.typography.bodySmall)
            }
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
private fun PreferenceTimeRow(
    title: String,
    minuteOfDay: Int,
    onClick: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium)
        TextButton(onClick = onClick) {
            Text(String.format(Locale.ROOT, "%02d:%02d", minuteOfDay / 60, minuteOfDay % 60))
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
