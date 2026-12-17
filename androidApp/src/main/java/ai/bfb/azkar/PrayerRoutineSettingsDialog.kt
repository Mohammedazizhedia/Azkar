package ai.bfb.azkar

import ai.bfb.azkar.domain.prayer.FardPrayer
import ai.bfb.azkar.domain.prayer.PrayerRoutineCategory
import ai.bfb.azkar.domain.prayer.PrayerRoutinePreferences
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * V2 prayer routine controls. Visibility and enablement are deliberately
 * independent: hiding an item never disables its schedule or removes history.
 */
@Composable
internal fun PrayerRoutineSettingsDialog(
    palette: Palette,
    initial: PrayerRoutinePreferences,
    onDismiss: () -> Unit,
    onSave: (PrayerRoutinePreferences) -> Unit
) {
    var value by remember(initial) { mutableStateOf(initial) }
    val categories = PrayerRoutineCategory.entries
    val prayers = FardPrayer.entries

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("تنظيم مهام الصلاة", color = palette.text, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Text(
                    "تحكم في ظهور المهام واحتسابها ضمن الروتين اليومي.",
                    color = palette.muted,
                    fontSize = 11.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().height(440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingsGroupCard(palette, "مجموعات العبادة", "إظهار المجموعة لا يعني تفعيلها تلقائيًا.") {
                    categories.forEachIndexed { index, category ->
                        PreferenceRow(
                            title = categoryLabel(category),
                            subtitle = categoryDescription(category),
                            visible = category in value.visibleCategories,
                            enabled = category in value.enabledCategories,
                            palette = palette,
                            onVisible = { checked ->
                                value = value.copy(
                                    visibleCategories = value.visibleCategories.toggle(category, checked)
                                )
                            },
                            onEnabled = { checked ->
                                value = value.copy(
                                    enabledCategories = value.enabledCategories.toggle(category, checked)
                                )
                            }
                        )
                        if (index != categories.lastIndex) HorizontalDivider(color = palette.accent.copy(alpha = .10f))
                    }
                }
                SettingsGroupCard(palette, "تخصيص الصلوات الخمس", "يطبق الاختيار على المهام المرتبطة بكل صلاة.") {
                    prayers.forEachIndexed { index, prayer ->
                        PreferenceRow(
                            title = prayer.arabicLabel,
                            subtitle = "الفرض والسنن والأذان والأذكار المرتبطة",
                            visible = prayer in value.visiblePrayers,
                            enabled = prayer in value.enabledPrayers,
                            palette = palette,
                            onVisible = { checked ->
                                value = value.copy(visiblePrayers = value.visiblePrayers.toggle(prayer, checked))
                            },
                            onEnabled = { checked ->
                                value = value.copy(enabledPrayers = value.enabledPrayers.toggle(prayer, checked))
                            }
                        )
                        if (index != prayers.lastIndex) HorizontalDivider(color = palette.accent.copy(alpha = .10f))
                    }
                }
                Text(
                    "التغييرات تسري من التاريخ المختار فصاعدًا، ولا تعدّل الأيام المغلقة أو سجل الإنجاز السابق.",
                    color = palette.muted,
                    fontSize = 10.sp,
                    lineHeight = 15.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(value) }) {
                Text("حفظ التعديلات", color = palette.accent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = palette.muted) }
        }
    )
}

@Composable
private fun SettingsGroupCard(
    palette: Palette,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.background.copy(alpha = .55f),
        tonalElevation = 1.dp
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = palette.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = palette.muted, fontSize = 10.sp)
            content()
        }
    }
}

@Composable
private fun PreferenceRow(
    title: String,
    subtitle: String,
    visible: Boolean,
    enabled: Boolean,
    palette: Palette,
    onVisible: (Boolean) -> Unit,
    onEnabled: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = palette.muted, fontSize = 9.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text("إظهار", color = palette.muted, fontSize = 10.sp)
                Switch(checked = visible, onCheckedChange = onVisible)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("تفعيل", color = palette.muted, fontSize = 10.sp)
                Switch(checked = enabled, onCheckedChange = onEnabled)
            }
        }
    }
}

private fun <T> Set<T>.toggle(item: T, checked: Boolean): Set<T> =
    if (checked) this + item else this - item

private fun categoryLabel(value: PrayerRoutineCategory): String = when (value) {
    PrayerRoutineCategory.OBLIGATORY -> "الصلوات المفروضة"
    PrayerRoutineCategory.RAWATIB_BEFORE -> "السنن القبلية"
    PrayerRoutineCategory.RAWATIB_AFTER -> "السنن البعدية"
    PrayerRoutineCategory.ADHAN_RESPONSE -> "ترديد الأذان"
    PrayerRoutineCategory.DUA_AFTER_ADHAN -> "دعاء ما بعد الأذان"
    PrayerRoutineCategory.POST_PRAYER_ADHKAR -> "أذكار ما بعد الصلاة"
    PrayerRoutineCategory.DUHA -> "صلاة الضحى"
    PrayerRoutineCategory.QIYAM -> "قيام الليل"
    PrayerRoutineCategory.SHAF_WITR -> "الشفع والوتر"
}

private fun categoryDescription(value: PrayerRoutineCategory): String = when (value) {
    PrayerRoutineCategory.OBLIGATORY -> "متابعة أداء الفروض الخمسة"
    PrayerRoutineCategory.RAWATIB_BEFORE -> "الرواتب المرتبطة بما قبل الفريضة"
    PrayerRoutineCategory.RAWATIB_AFTER -> "الرواتب المرتبطة بما بعد الفريضة"
    PrayerRoutineCategory.ADHAN_RESPONSE -> "متابعة إجابة المؤذن"
    PrayerRoutineCategory.DUA_AFTER_ADHAN -> "الدعاء الوارد عقب الأذان"
    PrayerRoutineCategory.POST_PRAYER_ADHKAR -> "الأذكار بعد تسجيل إتمام الصلاة"
    PrayerRoutineCategory.DUHA -> "ورد الضحى اليومي"
    PrayerRoutineCategory.QIYAM -> "ورد قيام الليل"
    PrayerRoutineCategory.SHAF_WITR -> "ورد الشفع والوتر"
}
