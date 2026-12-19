package ai.bfb.azkar

import ai.bfb.azkar.domain.quran.QuranRuleRecurrence
import ai.bfb.azkar.domain.quran.QuranScheduledSurahRule
import ai.bfb.azkar.domain.quran.QuranSurahCatalog
import ai.bfb.azkar.domain.quran.QuranWirdScheduleConfig
import ai.bfb.azkar.domain.quran.QuranWirdUnit
import android.app.TimePickerDialog
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val quranWirdWeekDays = listOf(
    DayOfWeek.SATURDAY to "السبت",
    DayOfWeek.SUNDAY to "الأحد",
    DayOfWeek.MONDAY to "الإثنين",
    DayOfWeek.TUESDAY to "الثلاثاء",
    DayOfWeek.WEDNESDAY to "الأربعاء",
    DayOfWeek.THURSDAY to "الخميس",
    DayOfWeek.FRIDAY to "الجمعة"
)
private val quranWirdMonths = listOf(
    "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
)
private val quranWirdTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
internal fun QuranWirdScheduleEditor(
    config: QuranWirdScheduleConfig,
    onChange: (QuranWirdScheduleConfig) -> Unit,
    surface: Color,
    text: Color,
    accent: Color,
    muted: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var surahMenuExpanded by remember { mutableStateOf(false) }
    var selectedSurahNumber by remember { mutableStateOf(67) }
    var recurrenceMenuExpanded by remember { mutableStateOf(false) }
    var selectedRecurrence by remember { mutableStateOf(QuranRuleRecurrence.DAILY) }
    var selectedDays by remember { mutableStateOf(setOf(DayOfWeek.FRIDAY)) }
    var selectedDayOfMonth by remember { mutableStateOf(1) }
    var selectedMonthOfYear by remember { mutableStateOf(1) }
    var selectedTime by remember { mutableStateOf("21:00") }
    var dayMenuExpanded by remember { mutableStateOf(false) }
    var monthMenuExpanded by remember { mutableStateOf(false) }

    fun pickTime(initial: String, onPicked: (String) -> Unit) {
        val parsed = runCatching { LocalTime.parse(initial, quranWirdTimeFormatter) }.getOrDefault(LocalTime.of(21, 0))
        TimePickerDialog(
            context,
            { _, hour, minute -> onPicked("%02d:%02d".format(hour, minute)) },
            parsed.hour,
            parsed.minute,
            true
        ).show()
    }

    Column(
        modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("جدولة الورد القرآني", color = accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("توليد الورد تلقائيًا", color = text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Text("ينشئ التطبيق حصة كل يوم ويحافظ على موضع التقدم.", color = muted, fontSize = 10.sp)
                    }
                    Switch(checked = config.enabled, onCheckedChange = { onChange(config.copy(enabled = it)) })
                }
                HorizontalDivider(color = accent.copy(alpha = .16f))
                Text("الورد المتتابع اليومي", color = text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuranWirdUnit.values().forEach { unit ->
                        FilterChip(
                            selected = config.variableUnit == unit,
                            onClick = {
                                onChange(config.copy(
                                    variableUnit = unit,
                                    variableAmountPerDay = config.variableAmountPerDay.coerceAtMost(unit.maxTotal),
                                    currentCursor = config.currentCursor.coerceAtMost(unit.maxTotal)
                                ))
                            },
                            label = { Text(unit.labelAr, fontSize = 10.sp) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = config.variableAmountPerDay.toString(),
                        onValueChange = { raw ->
                            raw.filter(Char::isDigit).take(4).toIntOrNull()
                                ?.takeIf { it in 1..config.variableUnit.maxTotal }
                                ?.let { onChange(config.copy(variableAmountPerDay = it)) }
                        },
                        modifier = Modifier.weight(1f),
                        label = { Text("الكمية اليومية") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = config.currentCursor.toString(),
                        onValueChange = { raw ->
                            raw.filter(Char::isDigit).take(4).toIntOrNull()
                                ?.takeIf { it in 1..config.variableUnit.maxTotal }
                                ?.let { onChange(config.copy(currentCursor = it)) }
                        },
                        modifier = Modifier.weight(1f),
                        label = { Text("بداية الورد") },
                        singleLine = true
                    )
                }
                val start = config.currentCursor
                val end = ((start - 1 + config.variableAmountPerDay - 1) % config.variableUnit.maxTotal) + 1
                val tomorrowStart = ((start - 1 + config.variableAmountPerDay) % config.variableUnit.maxTotal) + 1
                val tomorrowEnd = ((tomorrowStart - 1 + config.variableAmountPerDay - 1) % config.variableUnit.maxTotal) + 1
                Text(
                    "مثال حسب إعداداتك: اليوم $start–$end، وغدًا $tomorrowStart–$tomorrowEnd. يتقدم الموضع تلقائيًا بعد إكمال حصة اليوم.",
                    color = muted,
                    fontSize = 10.sp,
                    lineHeight = 16.sp
                )
                OutlinedButton(onClick = { pickTime(config.variablePreferredTimeHHmm) { onChange(config.copy(variablePreferredTimeHHmm = it)) } }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Schedule, contentDescription = null)
                    Spacer(Modifier.width(7.dp))
                    Text("موعد الورد: ${config.variablePreferredTimeHHmm}")
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = surface), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("الأوراد الثابتة بالسور", color = accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("اختر السورة بالاسم والرقم، ثم حدد موعدها وتكرارها. كل قاعدة مستقلة ويمكن إيقافها أو حذفها.", color = muted, fontSize = 10.sp, lineHeight = 16.sp)
                config.fixedAndDayRules.forEach { rule ->
                    QuranFixedSurahRuleCard(
                        rule = rule,
                        surface = surface,
                        text = text,
                        accent = accent,
                        muted = muted,
                        onChange = { updated ->
                            onChange(config.copy(fixedAndDayRules = config.fixedAndDayRules.map { if (it.id == rule.id) updated else it }))
                        },
                        onDelete = { onChange(config.copy(fixedAndDayRules = config.fixedAndDayRules.filterNot { it.id == rule.id })) },
                        onPickTime = { initial, picked -> pickTime(initial, picked) }
                    )
                }
                HorizontalDivider(color = accent.copy(alpha = .16f))
                Text("إضافة ورد سورة", color = text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Box {
                    OutlinedButton(onClick = { surahMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("$selectedSurahNumber • ${QuranSurahCatalog.name(selectedSurahNumber)}")
                    }
                    DropdownMenu(expanded = surahMenuExpanded, onDismissRequest = { surahMenuExpanded = false }) {
                        QuranSurahCatalog.namesAr.forEachIndexed { index, name ->
                            DropdownMenuItem(
                                text = { Text("${index + 1} • $name") },
                                onClick = { selectedSurahNumber = index + 1; surahMenuExpanded = false }
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("التكرار", color = text, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    Box {
                        OutlinedButton(onClick = { recurrenceMenuExpanded = true }) { Text(selectedRecurrence.labelAr) }
                        DropdownMenu(expanded = recurrenceMenuExpanded, onDismissRequest = { recurrenceMenuExpanded = false }) {
                            QuranRuleRecurrence.values().forEach { frequency ->
                                DropdownMenuItem(text = { Text(frequency.labelAr) }, onClick = {
                                    selectedRecurrence = frequency
                                    if (frequency == QuranRuleRecurrence.WEEKLY && selectedDays.isEmpty()) selectedDays = setOf(DayOfWeek.FRIDAY)
                                    recurrenceMenuExpanded = false
                                })
                            }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = { pickTime(selectedTime) { selectedTime = it } }) { Text(selectedTime) }
                }
                if (selectedRecurrence == QuranRuleRecurrence.WEEKLY) {
                    Text("أيام التكرار", color = muted, fontSize = 10.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        quranWirdWeekDays.forEach { (day, label) ->
                            FilterChip(
                                selected = day in selectedDays,
                                onClick = { selectedDays = if (day in selectedDays) selectedDays - day else selectedDays + day },
                                label = { Text(label, fontSize = 9.sp) }
                            )
                        }
                    }
                }
                if (selectedRecurrence == QuranRuleRecurrence.MONTHLY || selectedRecurrence == QuranRuleRecurrence.YEARLY) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("يوم", color = muted, fontSize = 10.sp)
                        Box {
                            OutlinedButton(onClick = { dayMenuExpanded = true }) { Text(selectedDayOfMonth.toString()) }
                            DropdownMenu(expanded = dayMenuExpanded, onDismissRequest = { dayMenuExpanded = false }) {
                                (1..28).forEach { day ->
                                    DropdownMenuItem(text = { Text(day.toString()) }, onClick = { selectedDayOfMonth = day; dayMenuExpanded = false })
                                }
                            }
                        }
                        if (selectedRecurrence == QuranRuleRecurrence.YEARLY) {
                            Text("الشهر", color = muted, fontSize = 10.sp)
                            Box {
                                OutlinedButton(onClick = { monthMenuExpanded = true }) { Text(quranWirdMonths[selectedMonthOfYear - 1]) }
                                DropdownMenu(expanded = monthMenuExpanded, onDismissRequest = { monthMenuExpanded = false }) {
                                    quranWirdMonths.forEachIndexed { index, month ->
                                        DropdownMenuItem(text = { Text(month) }, onClick = { selectedMonthOfYear = index + 1; monthMenuExpanded = false })
                                    }
                                }
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        val days = if (selectedRecurrence == QuranRuleRecurrence.WEEKLY) selectedDays else emptySet()
                        if (selectedRecurrence != QuranRuleRecurrence.WEEKLY || days.isNotEmpty()) {
                            val rule = QuranScheduledSurahRule(
                                id = "rule_${selectedSurahNumber}_${System.currentTimeMillis().toString(36)}",
                                surahNumber = selectedSurahNumber,
                                surahNameAr = QuranSurahCatalog.name(selectedSurahNumber),
                                daysOfWeek = days,
                                preferredTimeHHmm = selectedTime,
                                recurrence = selectedRecurrence,
                                dayOfMonth = selectedDayOfMonth,
                                monthOfYear = selectedMonthOfYear
                            )
                            onChange(config.copy(fixedAndDayRules = config.fixedAndDayRules + rule))
                        }
                    },
                    enabled = selectedRecurrence != QuranRuleRecurrence.WEEKLY || selectedDays.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("إضافة السورة إلى جدول الورد") }
            }
        }
    }
}

@Composable
private fun QuranFixedSurahRuleCard(
    rule: QuranScheduledSurahRule,
    surface: Color,
    text: Color,
    accent: Color,
    muted: Color,
    onChange: (QuranScheduledSurahRule) -> Unit,
    onDelete: () -> Unit,
    onPickTime: (String, (String) -> Unit) -> Unit
) {
    var recurrenceExpanded by remember(rule.id) { mutableStateOf(false) }
    var dayExpanded by remember(rule.id) { mutableStateOf(false) }
    var monthExpanded by remember(rule.id) { mutableStateOf(false) }
    Card(colors = CardDefaults.cardColors(containerColor = surface.copy(alpha = .72f)), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("${rule.surahNumber} • ${rule.surahNameAr}", color = text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text(rule.recurrence.labelAr, color = muted, fontSize = 9.sp)
                }
                Switch(checked = rule.enabled, onCheckedChange = { onChange(rule.copy(enabled = it)) })
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "حذف", tint = muted) }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    OutlinedButton(onClick = { recurrenceExpanded = true }) { Text(rule.recurrence.labelAr, fontSize = 10.sp) }
                    DropdownMenu(expanded = recurrenceExpanded, onDismissRequest = { recurrenceExpanded = false }) {
                        QuranRuleRecurrence.values().forEach { frequency ->
                            DropdownMenuItem(text = { Text(frequency.labelAr) }, onClick = {
                                val days = if (frequency == QuranRuleRecurrence.WEEKLY && rule.daysOfWeek.isEmpty()) setOf(DayOfWeek.FRIDAY) else rule.daysOfWeek
                                onChange(rule.copy(recurrence = frequency, daysOfWeek = days))
                                recurrenceExpanded = false
                            })
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = { onPickTime(rule.preferredTimeHHmm) { onChange(rule.copy(preferredTimeHHmm = it)) } }) {
                    Icon(Icons.Default.Schedule, contentDescription = null)
                    Text(rule.preferredTimeHHmm, fontSize = 10.sp)
                }
                Spacer(Modifier.weight(1f))
                if (rule.recurrence == QuranRuleRecurrence.MONTHLY || rule.recurrence == QuranRuleRecurrence.YEARLY) {
                    Box {
                        OutlinedButton(onClick = { dayExpanded = true }) { Text("يوم ${rule.dayOfMonth}", fontSize = 9.sp) }
                        DropdownMenu(expanded = dayExpanded, onDismissRequest = { dayExpanded = false }) {
                            (1..28).forEach { day -> DropdownMenuItem(text = { Text(day.toString()) }, onClick = { onChange(rule.copy(dayOfMonth = day)); dayExpanded = false }) }
                        }
                    }
                }
                if (rule.recurrence == QuranRuleRecurrence.YEARLY) {
                    Box {
                        OutlinedButton(onClick = { monthExpanded = true }) { Text(quranWirdMonths[rule.monthOfYear - 1], fontSize = 9.sp) }
                        DropdownMenu(expanded = monthExpanded, onDismissRequest = { monthExpanded = false }) {
                            quranWirdMonths.forEachIndexed { index, month ->
                                DropdownMenuItem(text = { Text(month) }, onClick = { onChange(rule.copy(monthOfYear = index + 1)); monthExpanded = false })
                            }
                        }
                    }
                }
            }
            if (rule.recurrence == QuranRuleRecurrence.WEEKLY) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    quranWirdWeekDays.forEach { (day, label) ->
                        FilterChip(
                            selected = day in rule.daysOfWeek,
                            onClick = {
                                val days = if (day in rule.daysOfWeek) rule.daysOfWeek - day else rule.daysOfWeek + day
                                if (days.isNotEmpty()) onChange(rule.copy(daysOfWeek = days))
                            },
                            label = { Text(label, fontSize = 9.sp) }
                        )
                    }
                }
            }
        }
    }
}
