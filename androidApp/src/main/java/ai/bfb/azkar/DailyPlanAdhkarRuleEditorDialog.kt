package ai.bfb.azkar

import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ai.bfb.azkar.domain.content.ContentPackage
import ai.bfb.azkar.domain.content.DhikrCollection
import ai.bfb.azkar.domain.content.DhikrContent
import ai.bfb.azkar.domain.content.DhikrPlacement
import ai.bfb.azkar.domain.dailyplan.PlanRecurrence
import ai.bfb.azkar.domain.dailyplan.PlanPlacement
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.time.DayOfWeek
import java.time.LocalDate

internal data class SelectedAdhkarPlacement(
    val content: DhikrContent,
    val placement: DhikrPlacement,
    val targetCountOverride: Int?
)

internal fun formatDailyPlanTimeForDisplay(value: String): String =
    runCatching {
        LocalTime.parse(value).format(DateTimeFormatter.ofPattern("hh:mm a", Locale.US))
    }.getOrDefault(value)

internal fun showDailyPlanTimePicker(
    context: Context,
    currentValue: String,
    onSelected: (String) -> Unit
) {
    val initial = runCatching { LocalTime.parse(currentValue) }.getOrDefault(LocalTime.of(7, 30))
    TimePickerDialog(
        context,
        { _, hour, minute -> onSelected("%02d:%02d".format(Locale.US, hour, minute)) },
        initial.hour,
        initial.minute,
        false
    ).show()
}

private enum class AdhkarBrowseFilter { MORNING, EVENING, ALL }
private enum class AdhkarRoutineKind { DAILY, WEEKLY, MONTHLY, YEARLY }

@Composable
internal fun DailyPlanAdhkarRuleEditorDialog(
    activeDate: LocalDate,
    sourcePackage: ContentPackage?,
    initialRoutine: Boolean = true,
    initialSelection: List<SelectedAdhkarPlacement> = emptyList(),
    initialSchedulePlacement: PlanPlacement = PlanPlacement.MORNING,
    initialScheduledAt: String? = null,
    saveError: String? = null,
    onDismiss: () -> Unit,
    onSave: (List<SelectedAdhkarPlacement>, PlanPlacement, String?, PlanRecurrence?, LocalDate?) -> Unit
) {
    var filter by remember { mutableStateOf(AdhkarBrowseFilter.ALL) }
    var query by remember { mutableStateOf("") }
    var routine by remember(initialRoutine) { mutableStateOf(initialRoutine) }
    var routineKind by remember { mutableStateOf(AdhkarRoutineKind.DAILY) }
    var weekdays by remember { mutableStateOf(setOf(activeDate.dayOfWeek)) }
    var monthDays by remember { mutableStateOf(activeDate.dayOfMonth.toString()) }
    var activeUntilText by remember { mutableStateOf("") }
    var schedulePlacement by remember(initialSchedulePlacement) { mutableStateOf(initialSchedulePlacement) }
    var scheduledAtText by remember(initialScheduledAt) { mutableStateOf(initialScheduledAt.orEmpty()) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val expandedSections = remember { mutableStateMapOf<String, Boolean>() }
    val expandedSubgroups = remember { mutableStateMapOf<String, Boolean>() }
    val selected = remember(initialSelection) { mutableStateMapOf<String, Boolean>().apply { initialSelection.forEach { put(it.placement.id, true) } } }
    val countOverrides = remember(initialSelection) { mutableStateMapOf<String, String>().apply { initialSelection.forEach { it.targetCountOverride?.let { count -> put(it.placement.id, count.toString()) } } } }

    val canonical = sourcePackage?.dhikr?.associateBy { it.id }.orEmpty()
    val placements = sourcePackage?.placements.orEmpty()
        .filter { placement ->
            when (filter) {
                AdhkarBrowseFilter.MORNING -> placement.collection == DhikrCollection.MORNING
                AdhkarBrowseFilter.EVENING -> placement.collection == DhikrCollection.EVENING
                AdhkarBrowseFilter.ALL -> true
            }
        }
        .filter { placement ->
            val item = canonical[placement.dhikrId] ?: return@filter false
            query.isBlank() || item.titleAr.contains(query, true) ||
                item.bodyAr.contains(query, true) ||
                placement.sectionTitleAr.orEmpty().contains(query, true) ||
                placement.subgroupTitleAr.orEmpty().contains(query, true)
        }
        .sortedWith(compareBy<DhikrPlacement>({ it.sectionTitleAr.orEmpty() }, { it.subgroupTitleAr.orEmpty() }, { it.position }))

    val monthTokens = monthDays.split(',', '،', ' ')
    val parsedMonthDays = monthTokens.mapNotNull { it.trim().toIntOrNull() }.toSet()
    val validMonthDays = parsedMonthDays.isNotEmpty() &&
        parsedMonthDays.all { it in 1..31 } &&
        monthTokens.all { it.isBlank() || it.trim().toIntOrNull() != null }
    val recurrence = if (!routine) null else when (routineKind) {
        AdhkarRoutineKind.DAILY -> PlanRecurrence.Daily
        AdhkarRoutineKind.WEEKLY -> weekdays.takeIf { it.isNotEmpty() }?.let { PlanRecurrence.Weekly(activeDate, it) }
        AdhkarRoutineKind.MONTHLY -> if (validMonthDays) PlanRecurrence.MonthlyDays(activeDate, parsedMonthDays) else null
        AdhkarRoutineKind.YEARLY -> PlanRecurrence.Yearly(activeDate, activeDate.monthValue, activeDate.dayOfMonth)
    }
    val chosen = sourcePackage?.placements.orEmpty().filter { selected[it.id] == true }
    val missingCountPlacements = chosen.filter { placement ->
        val override = countOverrides[placement.id]?.trim()?.toIntOrNull()
        placement.repetition.defaultCount == null && (override == null || override <= 0)
    }
    val invalidCountOverrides = chosen.filter { placement ->
        val raw = countOverrides[placement.id]?.trim().orEmpty()
        raw.isNotEmpty() && (raw.toIntOrNull() ?: 0) <= 0
    }
    val activeUntil = activeUntilText.trim().takeIf { it.isNotEmpty() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val activeUntilValid = !routine || activeUntilText.isBlank() || (activeUntil != null && activeUntil >= activeDate)
    val scheduledAt = scheduledAtText.trim().takeIf { it.isNotEmpty() }
    val scheduledAtValid = scheduledAt == null || runCatching { LocalTime.parse(scheduledAt) }.isSuccess
    val canSave = sourcePackage != null && chosen.isNotEmpty() && (!routine || recurrence != null) && activeUntilValid && scheduledAtValid &&
        chosen.all { placement ->
            val raw = countOverrides[placement.id]?.trim()
            val overrideCount = raw?.toIntOrNull()
            if (placement.repetition.defaultCount == null) overrideCount != null && overrideCount > 0
            else raw.isNullOrEmpty() || (overrideCount != null && overrideCount > 0)
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("اختيار الأذكار من موسوعة V11") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "اختَر مواضع الموسوعة كما هي. كل موضع يحتفظ بمعرّفه ومجموعته ونص العدد الأصلي.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (sourcePackage == null) {
                    Text(
                        "لم أعثر على حزمة V11 المصفوفية المحفوظة على الجهاز. لن أستخدم قائمة بديلة أو بيانات تخمينية.",
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Text(
                        sourcePackage.dhikr.size.toString() + " سجلًا أصليًا • " +
                            sourcePackage.placements.size + " موضعًا • " + chosen.size + " محدد",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        "حالة المصدر: " + sourcePackage.batch.status + " — " + sourcePackage.batch.sourceDescription,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        FilterChip(modifier = Modifier.heightIn(min = 40.dp), selected = filter == AdhkarBrowseFilter.ALL, onClick = { filter = AdhkarBrowseFilter.ALL }, label = { Text("كل الموسوعة") })
                        FilterChip(modifier = Modifier.heightIn(min = 40.dp), selected = filter == AdhkarBrowseFilter.MORNING, onClick = { filter = AdhkarBrowseFilter.MORNING }, label = { Text("الصباح") })
                        FilterChip(modifier = Modifier.heightIn(min = 40.dp), selected = filter == AdhkarBrowseFilter.EVENING, onClick = { filter = AdhkarBrowseFilter.EVENING }, label = { Text("المساء") })
                    }
                    Text("كل الموسوعة تشمل الأوراد اليومية والأذكار العامة وأذكار الصلاة، ويمكن إدراجها صباحًا أو مساءً أو خلال اليوم.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("بحث بالذكر أو المجموعة") }
                    )
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 330.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        val sectionGroups = placements.groupBy { "${it.collection.name}:${it.sectionId ?: "collection"}" }
                        sectionGroups.forEach { (sectionKey, sectionPlacements) ->
                            val firstSectionPlacement = sectionPlacements.first()
                            val sectionTitle = firstSectionPlacement.sectionTitleAr?.takeIf(String::isNotBlank)
                                ?: when (firstSectionPlacement.collection) {
                                    DhikrCollection.MORNING -> "أذكار الصباح"
                                    DhikrCollection.EVENING -> "أذكار المساء"
                                    DhikrCollection.AFTER_PRAYER -> "أذكار الصلاة"
                                    DhikrCollection.GENERAL -> "أذكار عامة"
                                }
                            item(key = "section:$sectionKey") {
                                val allSectionSelected = sectionPlacements.all { selected[it.id] == true }
                                val sectionExpanded = expandedSections[sectionKey] == true
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = allSectionSelected,
                                            onCheckedChange = { checked ->
                                                sectionPlacements.forEach { selected[it.id] = checked }
                                                if (checked) {
                                                    expandedSections[sectionKey] = true
                                                    sectionPlacements.filter { it.repetition.defaultCount == null }.forEach { placement ->
                                                        expandedSubgroups["$sectionKey::${placement.subgroupId ?: "direct"}"] = true
                                                    }
                                                }
                                            }
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(sectionTitle, style = MaterialTheme.typography.titleSmall)
                                            Text("${sectionPlacements.size} ذكرًا • ${sectionPlacements.count { selected[it.id] == true }} محدد", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        TextButton(onClick = { expandedSections[sectionKey] = !sectionExpanded }) {
                                            Text(if (sectionExpanded) "طي المجموعة" else "فتح المجموعة")
                                        }
                                    }
                                    if (sectionExpanded) {
                                        val subgroupGroups = sectionPlacements.groupBy { it.subgroupId ?: "direct" }
                                        subgroupGroups.forEach { (subgroupId, subgroupPlacements) ->
                                            val subgroupTitle = subgroupPlacements.first().subgroupTitleAr?.takeIf(String::isNotBlank) ?: "أذكار المجموعة"
                                            val subgroupKey = "$sectionKey::$subgroupId"
                                            val subgroupExpanded = expandedSubgroups[subgroupKey] == true
                                            val allSubgroupSelected = subgroupPlacements.all { selected[it.id] == true }
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(start = 18.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Checkbox(
                                                    checked = allSubgroupSelected,
                                                    onCheckedChange = { checked ->
                                                        subgroupPlacements.forEach { selected[it.id] = checked }
                                                        if (checked && subgroupPlacements.any { it.repetition.defaultCount == null }) {
                                                            expandedSubgroups[subgroupKey] = true
                                                        }
                                                    }
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(subgroupTitle, style = MaterialTheme.typography.bodyMedium)
                                                    Text("${subgroupPlacements.size} ذكر • ${subgroupPlacements.count { selected[it.id] == true }} محدد", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                TextButton(onClick = { expandedSubgroups[subgroupKey] = !subgroupExpanded }) {
                                                    Text(if (subgroupExpanded) "طي" else "فتح")
                                                }
                                            }
                                            if (subgroupExpanded) {
                                                subgroupPlacements.forEach placementLoop@ { placement ->
                                                    val item = canonical[placement.dhikrId] ?: return@placementLoop
                                                    Column(
                                                        modifier = Modifier.fillMaxWidth().padding(start = 36.dp, top = 3.dp, bottom = 5.dp),
                                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Checkbox(
                                                                checked = selected[placement.id] == true,
                                                                onCheckedChange = { checked -> selected[placement.id] = checked }
                                                            )
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(item.titleAr, style = MaterialTheme.typography.bodyMedium)
                                                                Text(placement.repetition.defaultCount?.let { "العدد الافتراضي ×$it" } ?: "العدد يحتاج تحديدًا", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                                            }
                                                        }
                                                        Text(item.bodyAr, modifier = Modifier.padding(start = 44.dp), style = MaterialTheme.typography.bodySmall, maxLines = 3)
                                                        val sourceCountText = placement.repetition.sourceTextAr ?: placement.repetition.noteAr
                                                        if (!sourceCountText.isNullOrBlank()) {
                                                            Text("صياغة العدد في المصدر: $sourceCountText", modifier = Modifier.padding(start = 44.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                        }
                                                        Text(editorialStatusLabel(item.editorialStatus), modifier = Modifier.padding(start = 44.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                        if (selected[placement.id] == true) {
                                                            OutlinedTextField(
                                                                value = countOverrides[placement.id].orEmpty(),
                                                                onValueChange = { value -> countOverrides[placement.id] = value.filter(Char::isDigit).take(4) },
                                                                modifier = Modifier.fillMaxWidth().padding(start = 44.dp),
                                                                singleLine = true,
                                                                label = { Text(if (placement.repetition.defaultCount == null) "العدد مطلوب (المصدر لا يحدد رقمًا)" else "تجاوز العدد الافتراضي (اختياري)") },
                                                                placeholder = { Text(placement.repetition.defaultCount?.toString() ?: "أدخل العدد") },
                                                                isError = !countOverrides[placement.id].isNullOrBlank() && (countOverrides[placement.id]?.toIntOrNull() ?: 0) <= 0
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
                    }
                    Text("موعد إدراج الذكر في الخطة — مستقل عن تصنيف الموسوعة", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        FilterChip(modifier = Modifier.heightIn(min = 40.dp), selected = schedulePlacement == PlanPlacement.MORNING, onClick = { schedulePlacement = PlanPlacement.MORNING }, label = { Text("صباحًا") })
                        FilterChip(modifier = Modifier.heightIn(min = 40.dp), selected = schedulePlacement == PlanPlacement.EVENING, onClick = { schedulePlacement = PlanPlacement.EVENING }, label = { Text("مساءً") })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        FilterChip(modifier = Modifier.heightIn(min = 40.dp), selected = schedulePlacement == PlanPlacement.THROUGHOUT_DAY, onClick = { schedulePlacement = PlanPlacement.THROUGHOUT_DAY }, label = { Text("خلال اليوم") })
                        FilterChip(modifier = Modifier.heightIn(min = 40.dp), selected = schedulePlacement == PlanPlacement.UNSPECIFIED, onClick = { schedulePlacement = PlanPlacement.UNSPECIFIED }, label = { Text("بدون فترة محددة") })
                    }
                    OutlinedTextField(
                        value = formatDailyPlanTimeForDisplay(scheduledAtText),
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().clickable {
                            showDailyPlanTimePicker(context, scheduledAtText) { scheduledAtText = it }
                        },
                        singleLine = true,
                        label = { Text("الساعة") },
                        placeholder = { Text("اضغط هنا لاختيار الساعة") },
                        isError = scheduledAtText.isNotBlank() && !scheduledAtValid
                    )
                    Text("الوقت اختياري؛ اتركه فارغًا إذا لم تكن تريد موعدًا محددًا.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    if (chosen.isEmpty()) Text("حدد ذكرًا واحدًا على الأقل حتى يتاح الحفظ.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    if (missingCountPlacements.isNotEmpty()) Text("لا يمكن الحفظ بعد: ${missingCountPlacements.size} موضعًا لا يحدد المصدر عدده. أدخل العدد في الحقول التي ظهرت داخل المجموعات.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    if (invalidCountOverrides.isNotEmpty()) Text("الأعداد المخصصة يجب أن تكون أرقامًا أكبر من صفر.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    if (!scheduledAtValid) Text("صيغة الساعة غير صالحة؛ اخترها من الحقل مرة أخرى.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    if (routine && recurrence == null) Text("أكمل اختيار أيام أو تواريخ التكرار قبل الحفظ.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    saveError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    Text("التكرار", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(modifier = Modifier.heightIn(min = 44.dp), selected = routine, onClick = { routine = true }, label = { Text("يتكرر تلقائيًا") })
                        FilterChip(modifier = Modifier.heightIn(min = 44.dp), selected = !routine, onClick = { routine = false }, label = { Text("مرة واحدة فقط") })
                    }
                    if (routine) {
                        OutlinedTextField(
                            value = activeUntilText,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("تاريخ نهاية الروتين (اختياري، YYYY-MM-DD)") },
                            placeholder = { Text("اضغط لاختيار التاريخ من التقويم") },
                            trailingIcon = {
                                TextButton(onClick = {
                                    val initial = runCatching { LocalDate.parse(activeUntilText) }.getOrDefault(activeDate.plusDays(1))
                                    android.app.DatePickerDialog(
                                        context,
                                        { _, year, month, day ->
                                            activeUntilText = "%04d-%02d-%02d".format(java.util.Locale.US, year, month + 1, day)
                                        },
                                        initial.year,
                                        initial.monthValue - 1,
                                        initial.dayOfMonth
                                    ).show()
                                }) { Text("التقويم") }
                            },
                            isError = !activeUntilValid
                        )
                        if (!activeUntilValid) Text("تاريخ النهاية يجب أن يكون صحيحًا ولا يسبق تاريخ البداية.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            FilterChip(modifier = Modifier.heightIn(min = 40.dp), selected = routineKind == AdhkarRoutineKind.DAILY, onClick = { routineKind = AdhkarRoutineKind.DAILY }, label = { Text("يومي") })
                            FilterChip(modifier = Modifier.heightIn(min = 40.dp), selected = routineKind == AdhkarRoutineKind.WEEKLY, onClick = { routineKind = AdhkarRoutineKind.WEEKLY }, label = { Text("أسبوعي") })
                            FilterChip(modifier = Modifier.heightIn(min = 40.dp), selected = routineKind == AdhkarRoutineKind.MONTHLY, onClick = { routineKind = AdhkarRoutineKind.MONTHLY }, label = { Text("شهري") })
                            FilterChip(modifier = Modifier.heightIn(min = 40.dp), selected = routineKind == AdhkarRoutineKind.YEARLY, onClick = { routineKind = AdhkarRoutineKind.YEARLY }, label = { Text("سنوي") })
                        }
                        when (routineKind) {
                            AdhkarRoutineKind.DAILY -> Text("يتكرر يوميًا ابتداءً من " + activeDate + ".", style = MaterialTheme.typography.bodySmall)
                            AdhkarRoutineKind.WEEKLY -> Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                listOf(
                                    DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY,
                                    DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY,
                                    DayOfWeek.FRIDAY
                                ).forEach { day ->
                                    FilterChip(
                                        modifier = Modifier.heightIn(min = 40.dp),
                                        selected = day in weekdays,
                                        onClick = { weekdays = if (day in weekdays) weekdays - day else weekdays + day },
                                        label = { Text(adhkarDayLabel(day)) }
                                    )
                                }
                            }
                            AdhkarRoutineKind.MONTHLY -> OutlinedTextField(
                                value = monthDays,
                                onValueChange = { monthDays = it.filter { c -> c.isDigit() || c == ',' || c == '،' || c.isWhitespace() }.take(40) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                label = { Text("أيام الشهر: 1، 15، 30") },
                                isError = monthDays.isNotBlank() && !validMonthDays
                            )
                            AdhkarRoutineKind.YEARLY -> Text(
                                "يتكرر سنويًا في " + activeDate.dayOfMonth + "/" + activeDate.monthValue + ".",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    } else {
                        Text("يُضاف لهذا التاريخ فقط دون تكرار تلقائي.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = canSave, onClick = {
                val result = chosen.map { placement ->
                    SelectedAdhkarPlacement(
                        content = canonical.getValue(placement.dhikrId),
                        placement = placement,
                        targetCountOverride = countOverrides[placement.id]?.trim()?.takeIf { it.isNotEmpty() }?.toInt()
                    )
                }
                onSave(result, schedulePlacement, scheduledAt, recurrence, activeUntil)
            }) { Text("حفظ الأذكار المحددة") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}


private fun editorialStatusLabel(status: ai.bfb.azkar.domain.content.EditorialStatus): String = when (status) {
    ai.bfb.azkar.domain.content.EditorialStatus.VERIFIED -> "الحالة التحريرية: موثّق"
    ai.bfb.azkar.domain.content.EditorialStatus.UNDER_REVIEW -> "الحالة التحريرية: قيد المراجعة"
    ai.bfb.azkar.domain.content.EditorialStatus.IJTIHAD -> "الحالة التحريرية: اجتهادي"
    ai.bfb.azkar.domain.content.EditorialStatus.REJECTED -> "الحالة التحريرية: مرفوض"
    ai.bfb.azkar.domain.content.EditorialStatus.USER_SUBMITTED_UNVERIFIED -> "الحالة التحريرية: غير متحقق منه"
}

private fun adhkarDayLabel(day: DayOfWeek): String = when (day) {
    DayOfWeek.SATURDAY -> "سبت"
    DayOfWeek.SUNDAY -> "أحد"
    DayOfWeek.MONDAY -> "إثن"
    DayOfWeek.TUESDAY -> "ثلا"
    DayOfWeek.WEDNESDAY -> "أرب"
    DayOfWeek.THURSDAY -> "خمي"
    DayOfWeek.FRIDAY -> "جمع"
}
