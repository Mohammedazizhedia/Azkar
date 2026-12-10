package ai.bfb.azkar

import ai.bfb.azkar.data.prayer.SharedPreferencesPrayerAccountabilityRepository
import ai.bfb.azkar.domain.prayer.*
import ai.bfb.azkar.domain.prayer.PrayerDhikrBundles
import android.content.Context
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters
import java.time.format.DateTimeFormatter

@Composable
internal fun PrayerAccountabilityPanel(
    date: LocalDate,
    openInitially: Boolean = false,
    initialPrayer: FardPrayer? = null,
    surface: Color,
    accent: Color,
    text: Color,
    muted: Color,
    onFollowUpConfigChanged: () -> Unit,
    onOpenPrayerDhikr: (List<String>) -> Unit = {}
) {
    val context = LocalContext.current
    val repository = remember(context) {
        SharedPreferencesPrayerAccountabilityRepository(context.applicationContext)
    }
    val initial = remember(repository, date) { runCatching { repository.loadDay(date) } }
    var day by remember(repository, date) {
        mutableStateOf(initial.getOrNull() ?: PrayerAccountabilityDay.empty(date))
    }
    val initialConfigLoad = remember(repository) { runCatching { repository.loadFollowUpConfig() } }
    var config by remember(repository) {
        mutableStateOf(initialConfigLoad.getOrDefault(PostPrayerFollowUpConfig()))
    }
    var expanded by remember { mutableStateOf(openInitially) }
    var expandedPrayer by remember(date, initialPrayer) { mutableStateOf(initialPrayer) }
    var reasonMenuPrayer by remember { mutableStateOf<FardPrayer?>(null) }
    var storageError by remember {
        mutableStateOf(initial.exceptionOrNull()?.message)
    }
    var configError by remember { mutableStateOf(initialConfigLoad.exceptionOrNull()?.message) }
    var selectedPeriod by remember { mutableStateOf(PrayerAnalyticsPeriod.DAY) }
    val summary = remember(day) { PrayerAccountabilityEngine.summarize(listOf(day)) }
    val periodRange = remember(date, selectedPeriod) {
        when (selectedPeriod) {
            PrayerAnalyticsPeriod.DAY -> date to date
            PrayerAnalyticsPeriod.WEEK -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) to
                date.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
            PrayerAnalyticsPeriod.MONTH -> date.withDayOfMonth(1) to date.withDayOfMonth(date.lengthOfMonth())
            PrayerAnalyticsPeriod.YEAR -> date.withDayOfYear(1) to date.withDayOfYear(date.lengthOfYear())
        }
    }
    val periodLoad = remember(repository, periodRange, day) {
        runCatching { repository.loadRecordedDays(periodRange.first, periodRange.second) }
    }
    val periodDays = remember(periodLoad, day) {
        val stored = periodLoad.getOrDefault(emptyList())
        (stored.filterNot { it.date == day.date } + if (day.date in periodRange.first..periodRange.second) listOf(day) else emptyList())
            .sortedBy { it.date }
    }
    val periodSummary = remember(periodDays) { PrayerAccountabilityEngine.summarize(periodDays) }
    val missedRecords = remember(periodDays) { missedPrayerRecords(periodDays) }
    var showAllMissedRecords by remember(date, selectedPeriod) { mutableStateOf(false) }

    fun saveDay(updated: PrayerAccountabilityDay) {
        if (storageError != null) return
        runCatching { repository.saveDay(updated) }
            .onSuccess { day = updated; storageError = null }
            .onFailure { storageError = it.message ?: "تعذر حفظ المحاسبة" }
    }
    fun updateRecord(updated: PrayerAccountabilityRecord) {
        saveDay(day.replace(updated))
    }
    fun saveConfig(updated: PostPrayerFollowUpConfig) {
        if (initialConfigLoad.isFailure) return
        runCatching { repository.saveFollowUpConfig(updated) }
            .onSuccess { config = updated; configError = null; onFollowUpConfigChanged() }
            .onFailure { configError = it.message ?: "تعذر حفظ إعدادات المتابعة" }
    }

    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = surface),
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                Modifier.fillMaxWidth().clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("المحاسبة والمتابعة", color = text, fontWeight = FontWeight.Bold)
                    Text(
                        "تم تسجيل ${summary.recordedFards} من 5 • لم أصل بعد ${summary.notYetCount} • فائت ${summary.missedCount}",
                        color = muted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "طي المحاسبة" else "فتح المحاسبة",
                    tint = accent
                )
            }
            if (storageError != null) {
                Text("تعذر تحميل بعض بيانات هذا اليوم: $storageError. أوقفنا التعديل لحماية السجل الأصلي.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if (expanded) {
                HorizontalDivider(color = muted.copy(alpha = 0.18f))
                Text("تسجيل الفروض الخمسة", color = text, fontWeight = FontWeight.SemiBold)
                Text("التسجيل اختياري وقابل للتعديل في أي وقت؛ التطبيق لا يصدر حكماً شرعياً على الحالة.", color = muted, style = MaterialTheme.typography.bodySmall)
                FardPrayer.entries.forEach { prayer ->
                    val record = day.record(prayer)
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().clickable { expandedPrayer = if (expandedPrayer == prayer) null else prayer },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(prayer.arabicLabel, color = text, fontWeight = FontWeight.SemiBold)
                                Text(
                                    when (record.outcome) {
                                        PrayerOutcome.IN_JAMAAH -> "تمت في جماعة"
                                        PrayerOutcome.ON_TIME -> "تمت في الوقت"
                                        PrayerOutcome.MISSED -> "فائتة"
                                        PrayerOutcome.NOT_YET -> "لم أصل بعد"
                                        PrayerOutcome.NOT_RECORDED -> "لم يُسجل بعد"
                                    },
                                    color = muted,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Icon(
                                if (expandedPrayer == prayer) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (expandedPrayer == prayer) "طي تفاصيل الصلاة" else "فتح تفاصيل الصلاة",
                                tint = accent
                            )
                        }
                        if (expandedPrayer == prayer) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            PrayerOutcome.entries.filter { it != PrayerOutcome.NOT_RECORDED }.forEach { outcome ->
                                val label = when (outcome) {
                                    PrayerOutcome.NOT_YET -> "لم أصل بعد"
                                    PrayerOutcome.IN_JAMAAH -> "جماعة"
                                    PrayerOutcome.ON_TIME -> "في الوقت"
                                    PrayerOutcome.MISSED -> "فائت"
                                    PrayerOutcome.NOT_RECORDED -> "—"
                                }
                                FilterChip(
                                    selected = record.outcome == outcome,
                                    onClick = {
                                        updateRecord(
                                            PrayerAccountabilityEngine.setOutcome(
                                                record,
                                                outcome,
                                                if (outcome == PrayerOutcome.MISSED) record.missedReason ?: MissedPrayerReason.DELAY else null
                                            )
                                        )
                                    },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (record.outcome == PrayerOutcome.IN_JAMAAH) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = record.firstJamaahCompleted,
                                    onCheckedChange = {
                                        updateRecord(PrayerAccountabilityEngine.setFirstJamaahCompleted(record, it))
                                    }
                                )
                                Text("تحقيق هدف الجماعة الأولى", color = text, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = record.adhanResponseCompleted,
                                onCheckedChange = { updateRecord(record.copy(adhanResponseCompleted = it)) }
                            )
                            Text("الاستجابة للأذان", color = text, style = MaterialTheme.typography.bodySmall)
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = record.duaAfterAdhanCompleted,
                                onCheckedChange = { updateRecord(record.copy(duaAfterAdhanCompleted = it)) }
                            )
                            Text("دعاء الوسيلة بعد الأذان", color = text, style = MaterialTheme.typography.bodySmall)
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = record.postPrayerAdhkarCompleted,
                                onCheckedChange = { updateRecord(record.copy(postPrayerAdhkarCompleted = it)) }
                            )
                            Text("أذكار ما بعد الصلاة", color = text, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                            TextButton(
                                onClick = {
                                    onOpenPrayerDhikr(PrayerDhikrBundles.forPrayer(prayer.prayerName).map { it.placementId })
                                }
                            ) { Text("فتح الأذكار") }
                        }
                        if (record.outcome == PrayerOutcome.MISSED) {
                            Box {
                                TextButton(onClick = { reasonMenuPrayer = prayer }) {
                                    Text("السبب: ${record.missedReason?.labelAr ?: "اختر السبب"}")
                                }
                                DropdownMenu(
                                    expanded = reasonMenuPrayer == prayer,
                                    onDismissRequest = { reasonMenuPrayer = null }
                                ) {
                                    MissedPrayerReason.entries.forEach { reason ->
                                        DropdownMenuItem(
                                            text = { Text(reason.labelAr) },
                                            onClick = {
                                                updateRecord(record.copy(missedReason = reason))
                                                reasonMenuPrayer = null
                                            }
                                        )
                                    }
                                }
                            }
                            Text(
                                record.missedReason?.preventionTipAr.orEmpty(),
                                color = muted,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("تم قضاء الفرض", color = text, modifier = Modifier.weight(1f))
                                Switch(
                                    checked = record.makeupCompleted,
                                    onCheckedChange = {
                                        updateRecord(PrayerAccountabilityEngine.setMakeupCompleted(record, it))
                                    }
                                )
                            }
                        }
                        RakaatStepper(
                            label = "نوافل إضافية",
                            value = record.additionalNawafilRakaat,
                            maximum = 200,
                            accent = accent,
                            text = text,
                            muted = muted,
                            onChange = { updateRecord(record.copy(additionalNawafilRakaat = it)) }
                        )
                        if (prayer.rawatibRequired > 0) {
                            if (prayer.rawatibBeforeRequired > 0) {
                                RakaatStepper(
                                    label = "الراتبة قبل الفرض",
                                    value = record.rawatibBeforeCompleted,
                                    maximum = prayer.rawatibBeforeRequired,
                                    accent = accent,
                                    text = text,
                                    muted = muted,
                                    onChange = { updateRecord(PrayerAccountabilityEngine.setRawatib(record, before = it)) }
                                )
                            }
                            if (prayer.rawatibAfterRequired > 0) {
                                RakaatStepper(
                                    label = "الراتبة بعد الفرض",
                                    value = record.rawatibAfterCompleted,
                                    maximum = prayer.rawatibAfterRequired,
                                    accent = accent,
                                    text = text,
                                    muted = muted,
                                    onChange = { updateRecord(PrayerAccountabilityEngine.setRawatib(record, after = it)) }
                                )
                            }
                        }
                        }
                        }
                        if (prayer != FardPrayer.entries.last()) HorizontalDivider(color = muted.copy(alpha = 0.12f))
                    }
                }
                if (initialPrayer == null) {
                Text(
                    "السنن الرواتب: ${summary.rawatibCompletedRakaat} / ${summary.rawatibRequiredRakaat} ركعة مسجلة اليوم",
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "استجابة الأذان: ${summary.adhanResponseCount} • دعاء الوسيلة: ${summary.duaAfterAdhanCount} • الجماعة الأولى: ${summary.firstJamaahCount} • أذكار ما بعد الصلاة: ${summary.postPrayerAdhkarCount}",
                    color = muted,
                    style = MaterialTheme.typography.bodySmall
                )
                HorizontalDivider(color = muted.copy(alpha = 0.18f))
                Text("الشفع والوتر وقيام الليل", color = text, fontWeight = FontWeight.SemiBold)
                RakaatStepper(
                    label = "الشفع والوتر",
                    value = day.night.shafAndWitrRakaat,
                    maximum = 11,
                    accent = accent,
                    text = text,
                    muted = muted,
                    onChange = { saveDay(day.copy(night = day.night.copy(shafAndWitrRakaat = it))) }
                )
                RakaatStepper(
                    label = "قيام الليل",
                    value = day.night.qiyamRakaat,
                    maximum = 200,
                    accent = accent,
                    text = text,
                    muted = muted,
                    onChange = { saveDay(day.copy(night = day.night.copy(qiyamRakaat = it))) }
                )
                HorizontalDivider(color = muted.copy(alpha = 0.18f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Alarm, contentDescription = null, tint = accent)
                    Column(Modifier.weight(1f).padding(start = 8.dp)) {
                        Text("متابعة بعد الأذان", color = text, fontWeight = FontWeight.SemiBold)
                        Text("المدة الافتراضية 30 دقيقة، ويمكن تغييرها", color = muted, style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = config.enabled,
                        onCheckedChange = { saveConfig(config.copy(enabled = it)) }
                    )
                }
                Text("بعد ${config.defaultDelayMinutes} دقيقة", color = text, style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = config.defaultDelayMinutes.toFloat(),
                    onValueChange = { value ->
                        val minutes = ((value / 5f).toInt() * 5).coerceIn(5, 180)
                        config = config.copy(defaultDelayMinutes = minutes)
                    },
                    onValueChangeFinished = { saveConfig(config) },
                    valueRange = 5f..180f,
                    steps = 34,
                    enabled = config.enabled
                )
                Text("تخصيص المتابعة لكل صلاة", color = text, fontWeight = FontWeight.SemiBold)
                FardPrayer.entries.forEach { prayer ->
                    val hasCustomDelay = prayer in config.perPrayerDelayMinutes
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(prayer.arabicLabel, color = text, modifier = Modifier.weight(1f))
                        Text("تفعيل", color = muted, style = MaterialTheme.typography.labelSmall)
                        Switch(
                            checked = prayer !in config.disabledPrayers,
                            onCheckedChange = { enabled ->
                                val disabled = if (enabled) config.disabledPrayers - prayer else config.disabledPrayers + prayer
                                saveConfig(config.copy(disabledPrayers = disabled))
                            },
                            enabled = config.enabled
                        )
                        Text("مدة خاصة", color = muted, style = MaterialTheme.typography.labelSmall)
                        Switch(
                            checked = hasCustomDelay,
                            onCheckedChange = { custom ->
                                val delays = if (custom) config.perPrayerDelayMinutes + (prayer to config.defaultDelayMinutes)
                                    else config.perPrayerDelayMinutes - prayer
                                saveConfig(config.copy(perPrayerDelayMinutes = delays))
                            },
                            enabled = config.enabled && prayer !in config.disabledPrayers
                        )
                    }
                    if (hasCustomDelay) {
                        Text("بعد ${config.delayFor(prayer)} دقيقة", color = muted, style = MaterialTheme.typography.labelSmall)
                        Slider(
                            value = config.delayFor(prayer).toFloat(),
                            onValueChange = { value ->
                                val delays = config.perPrayerDelayMinutes + (prayer to ((value / 5f).toInt() * 5).coerceIn(5, 180))
                                config = config.copy(perPrayerDelayMinutes = delays)
                            },
                            onValueChangeFinished = { saveConfig(config) },
                            valueRange = 5f..180f,
                            steps = 34,
                            enabled = config.enabled && prayer !in config.disabledPrayers
                        )
                    }
                }
                if (configError != null) Text("تعذر تحميل أو حفظ إعدادات المتابعة: $configError. لن نستبدل الإعدادات التالفة تلقائيًا.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                HorizontalDivider(color = muted.copy(alpha = 0.18f))
                Text("التحليلات والإحصاءات", color = text, fontWeight = FontWeight.SemiBold)
                periodLoad.exceptionOrNull()?.message?.let { Text("تعذر تحميل سجل الفترة: $it", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PrayerAnalyticsPeriod.entries.forEach { period ->
                        FilterChip(
                            selected = selectedPeriod == period,
                            onClick = { selectedPeriod = period },
                            label = { Text(period.labelAr, maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text(
                    "المسجل: ${periodSummary.recordedFards} • لم أصل بعد: ${periodSummary.notYetCount} • الجماعة: ${periodSummary.jamaahPercent}% • في الوقت إجمالًا: ${periodSummary.onTimePercent}%",
                    color = text,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "الفوائت: ${periodSummary.missedCount} • غير المقضية: ${periodSummary.unresolvedMissedCount}",
                    color = muted,
                    style = MaterialTheme.typography.bodySmall
                )
                if (missedRecords.isEmpty()) {
                    Text("لا توجد صلوات فائتة مسجلة في هذه الفترة.", color = muted, style = MaterialTheme.typography.bodySmall)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("سجل الصلوات الفائتة", color = text, fontWeight = FontWeight.SemiBold)
                        missedRecords.take(if (showAllMissedRecords) missedRecords.size else 5).forEach { missed ->
                            Column(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    "${missed.prayer.arabicLabel} • ${missed.date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}",
                                    color = text,
                                    fontWeight = FontWeight.Medium,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    "السبب: ${missed.missedReason?.labelAr ?: "غير محدد"} • القضاء: ${if (missed.makeupCompleted) "تم" else "لم يتم"}",
                                    color = muted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                missed.missedReason?.preventionTipAr?.let {
                                    Text("خطوة مقترحة: $it", color = muted, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            HorizontalDivider(color = muted.copy(alpha = 0.10f))
                        }
                        if (missedRecords.size > 5) {
                            TextButton(onClick = { showAllMissedRecords = !showAllMissedRecords }) {
                                Text(if (showAllMissedRecords) "عرض أقل" else "عرض كل الفوائت (${missedRecords.size})")
                            }
                        }
                    }
                }
                Text(
                    "الرواتب: ${periodSummary.rawatibCompletedRakaat} / ${periodSummary.rawatibRequiredRakaat} • النوافل: ${periodSummary.additionalNawafilRakaat} • الوتر: ${periodSummary.shafAndWitrRakaat} • القيام: ${periodSummary.qiyamRakaat}",
                    color = muted,
                    style = MaterialTheme.typography.bodySmall
                )

                }
            }
        }
    }
}

@Composable
private fun RakaatStepper(
    label: String,
    value: Int,
    maximum: Int,
    accent: Color,
    text: Color,
    muted: Color,
    onChange: (Int) -> Unit
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        IconButton(onClick = { onChange((value - 1).coerceAtLeast(0)) }, enabled = value > 0) {
            Icon(Icons.Default.Remove, contentDescription = "تقليل")
        }
        Text("$value", color = text, fontWeight = FontWeight.Bold)
        IconButton(onClick = { onChange((value + 1).coerceAtMost(maximum)) }, enabled = value < maximum) {
            Icon(Icons.Default.Add, contentDescription = "زيادة", tint = accent)
        }
        Text("/ $maximum", color = muted, style = MaterialTheme.typography.labelSmall)
    }
}
