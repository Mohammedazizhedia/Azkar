package ai.bfb.azkar
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ai.bfb.azkar.domain.content.ContentPackage
import ai.bfb.azkar.domain.dailyplan.PlanRecurrence
import ai.bfb.azkar.domain.dailyplan.PlanPlacement
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

private enum class CleanAdhkarRepeat { ONCE, DAILY, WEEKLY, MONTHLY, YEARLY }

/** New, isolated group-first authoring flow. No legacy group-link or composite-group controls. */
@Composable
internal fun DailyPlanAdhkarRuleEditorDialog(
    activeDate: LocalDate, sourcePackage: ContentPackage?,
    initialRoutine: Boolean = true, initialRecurrence: PlanRecurrence? = null,
    initialActiveUntil: LocalDate? = null, initialSelection: List<SelectedAdhkarPlacement> = emptyList(),
    existingPlacementIds: Set<String> = emptySet(), initialSchedulePlacement: PlanPlacement = PlanPlacement.MORNING,
    initialScheduledAt: String? = null, initialLinkedGroupId: String? = null,
    onDismiss: () -> Unit,
    onSave: (List<SelectedAdhkarPlacement>, PlanPlacement, String?, PlanRecurrence?, LocalDate?, String?, NewCompositeGroupDraft?) -> String?
) {
    if (initialLinkedGroupId != null) {
        LegacyDailyPlanAdhkarRuleEditorDialog(
            activeDate = activeDate,
            sourcePackage = sourcePackage,
            initialRoutine = initialRoutine,
            initialRecurrence = initialRecurrence,
            initialActiveUntil = initialActiveUntil,
            initialSelection = initialSelection,
            existingPlacementIds = existingPlacementIds,
            initialSchedulePlacement = initialSchedulePlacement,
            initialScheduledAt = initialScheduledAt,
            initialLinkedGroupId = initialLinkedGroupId,
            onDismiss = onDismiss,
            onSave = onSave
        )
        return
    }
    val context = LocalContext.current
    val creating = initialSelection.isEmpty()
    var groupName by remember { mutableStateOf("") }
    var nameAccepted by remember { mutableStateOf(!creating) }
    var search by remember { mutableStateOf("") }
    var repeat by remember(initialRecurrence) { mutableStateOf(when (initialRecurrence) {
        is PlanRecurrence.Once -> CleanAdhkarRepeat.ONCE
        is PlanRecurrence.Weekly -> CleanAdhkarRepeat.WEEKLY
        is PlanRecurrence.Monthly, is PlanRecurrence.MonthlyDays -> CleanAdhkarRepeat.MONTHLY
        is PlanRecurrence.Yearly -> CleanAdhkarRepeat.YEARLY
        PlanRecurrence.Daily -> CleanAdhkarRepeat.DAILY
        else -> if (initialRoutine) CleanAdhkarRepeat.DAILY else CleanAdhkarRepeat.ONCE
    }) }
    var planPlacement by remember { mutableStateOf(initialSchedulePlacement) }
    var time by remember { mutableStateOf(initialScheduledAt.orEmpty()) }
    var untilText by remember { mutableStateOf(initialActiveUntil?.toString().orEmpty()) }
    var days by remember { mutableStateOf((initialRecurrence as? PlanRecurrence.Weekly)?.daysOfWeek ?: setOf(activeDate.dayOfWeek)) }
    var error by remember { mutableStateOf<String?>(null) }
    val selected = remember(initialSelection) { mutableStateMapOf<String, Boolean>().apply { initialSelection.forEach { put(it.placement.id, true) } } }
    val canonical = sourcePackage?.dhikr?.associateBy { it.id }.orEmpty()
    val placements = sourcePackage?.placements.orEmpty().filter { p ->
        val d = canonical[p.dhikrId] ?: return@filter false
        search.isBlank() || d.titleAr.contains(search, true) || d.bodyAr.contains(search, true) ||
            p.sectionTitleAr.orEmpty().contains(search, true) || p.subgroupTitleAr.orEmpty().contains(search, true)
    }.sortedWith(compareBy({ it.sectionTitleAr.orEmpty() }, { it.subgroupTitleAr.orEmpty() }, { it.position }))
    val chosen = sourcePackage?.placements.orEmpty().filter { selected[it.id] == true }
    val until = untilText.trim().takeIf { it.isNotEmpty() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val recurrence: PlanRecurrence? = when (repeat) {
        CleanAdhkarRepeat.ONCE -> PlanRecurrence.Once(activeDate)
        CleanAdhkarRepeat.DAILY -> PlanRecurrence.Daily
        CleanAdhkarRepeat.WEEKLY -> days.takeIf { it.isNotEmpty() }?.let { PlanRecurrence.Weekly(activeDate, it) }
        CleanAdhkarRepeat.MONTHLY -> PlanRecurrence.MonthlyDays(activeDate, setOf(activeDate.dayOfMonth))
        CleanAdhkarRepeat.YEARLY -> PlanRecurrence.Yearly(activeDate, activeDate.monthValue, activeDate.dayOfMonth)
    }
    fun pickTime() {
        val initial = runCatching { LocalTime.parse(time) }.getOrDefault(LocalTime.of(7, 30))
        TimePickerDialog(context, { _, h, m -> time = "%02d:%02d".format(Locale.US, h, m) }, initial.hour, initial.minute, false).show()
    }
    val validUntil = untilText.isBlank() || (until != null && until >= activeDate)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (creating && !nameAccepted) "اسم مجموعة الأذكار" else if (creating) "اختيار محتويات المجموعة" else "تعديل أذكار الخطة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (creating && !nameAccepted) {
                    Text("ابدأ باسم المجموعة، ثم اختر محتوياتها من موسوعة V11.")
                    OutlinedTextField(value = groupName, onValueChange = { groupName = it.take(80) }, label = { Text("اسم المجموعة") }, singleLine = true)
                } else {
                    if (creating) Text("المجموعة: " + groupName, color = MaterialTheme.colorScheme.primary)
                    OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("بحث في الأذكار") }, singleLine = true)
                    if (sourcePackage == null) Text("تعذر تحميل موسوعة الأذكار V11.", color = MaterialTheme.colorScheme.error)
                    else LazyColumn(Modifier.fillMaxWidth().heightIn(max = 300.dp)) {
                        val sections = placements.groupBy { it.sectionTitleAr?.takeIf { title -> title.isNotBlank() } ?: "أذكار متنوعة" }
                        sections.forEach { (section, entries) ->
                            item {
                                val ids = entries.map { it.id }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = ids.isNotEmpty() && ids.all { selected[it] == true }, onCheckedChange = { checked -> ids.forEach { selected[it] = checked } })
                                    Text(section, style = MaterialTheme.typography.titleSmall)
                                }
                            }
                            entries.groupBy { it.subgroupTitleAr?.takeIf { title -> title.isNotBlank() } ?: "بدون مجموعة فرعية" }.forEach { (subgroup, subgroupEntries) ->
                                item {
                                    val ids = subgroupEntries.map { it.id }
                                    Row(Modifier.padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = ids.isNotEmpty() && ids.all { selected[it] == true }, onCheckedChange = { checked -> ids.forEach { selected[it] = checked } })
                                        Text(subgroup, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                                items(subgroupEntries, key = { it.id }) { p ->
                                    val content = canonical[p.dhikrId]
                                    Row(Modifier.fillMaxWidth().clickable { selected[p.id] = selected[p.id] != true }.padding(start = 30.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = selected[p.id] == true, onCheckedChange = { selected[p.id] = it })
                                        Column { Text(content?.titleAr.orEmpty()); Text(content?.bodyAr.orEmpty(), style = MaterialTheme.typography.bodySmall, maxLines = 2) }
                                    }
                                }
                            }
                        }
                    }
                    Text("موعد التنفيذ", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilterChip(selected = planPlacement == PlanPlacement.MORNING, onClick = { planPlacement = PlanPlacement.MORNING }, label = { Text("صباحًا") })
                        FilterChip(selected = planPlacement == PlanPlacement.EVENING, onClick = { planPlacement = PlanPlacement.EVENING }, label = { Text("مساءً") })
                        FilterChip(selected = planPlacement == PlanPlacement.THROUGHOUT_DAY, onClick = { planPlacement = PlanPlacement.THROUGHOUT_DAY }, label = { Text("خلال اليوم") })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) { Text("الوقت: " + if (time.isBlank()) "غير محدد" else time); TextButton(onClick = ::pickTime) { Text("تحديد الوقت") } }
                    Text("التكرار", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        FilterChip(selected = repeat == CleanAdhkarRepeat.ONCE, onClick = { repeat = CleanAdhkarRepeat.ONCE }, label = { Text("مرة") })
                        FilterChip(selected = repeat == CleanAdhkarRepeat.DAILY, onClick = { repeat = CleanAdhkarRepeat.DAILY }, label = { Text("يومي") })
                        FilterChip(selected = repeat == CleanAdhkarRepeat.WEEKLY, onClick = { repeat = CleanAdhkarRepeat.WEEKLY }, label = { Text("أسبوعي") })
                        FilterChip(selected = repeat == CleanAdhkarRepeat.MONTHLY, onClick = { repeat = CleanAdhkarRepeat.MONTHLY }, label = { Text("شهري") })
                        FilterChip(selected = repeat == CleanAdhkarRepeat.YEARLY, onClick = { repeat = CleanAdhkarRepeat.YEARLY }, label = { Text("سنوي") })
                    }
                    if (repeat == CleanAdhkarRepeat.WEEKLY) Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        DayOfWeek.values().forEach { day -> FilterChip(selected = day in days, onClick = { days = if (day in days) days - day else days + day }, label = { Text(day.getDisplayName(java.time.format.TextStyle.SHORT, Locale("ar"))) }) }
                    }
                    OutlinedTextField(value = untilText, onValueChange = { untilText = it }, label = { Text("تاريخ نهاية التكرار YYYY-MM-DD (اختياري)") }, singleLine = true)
                    if (!validUntil) Text("تاريخ النهاية غير صالح.", color = MaterialTheme.colorScheme.error)
                    if (creating && chosen.isEmpty()) Text("اختر ذكرًا واحدًا على الأقل.", color = MaterialTheme.colorScheme.error)
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = if (creating && !nameAccepted) groupName.isNotBlank() else sourcePackage != null && chosen.isNotEmpty() && recurrence != null && validUntil, onClick = {
                if (creating && !nameAccepted) nameAccepted = true
                else {
                    val result = if (creating) onSave(emptyList(), planPlacement, time.ifBlank { null }, recurrence, until, null, NewCompositeGroupDraft(groupName.trim(), emptyList(), chosen.map { it.dhikrId }.distinct()))
                    else onSave(chosen.mapNotNull { p -> canonical[p.dhikrId]?.let { d ->
                        val old = initialSelection.firstOrNull { it.placement.id == p.id }
                        SelectedAdhkarPlacement(d, p, old?.targetCountOverride, old?.adhkarGroupId)
                    } }, planPlacement, time.ifBlank { null }, recurrence, until, initialLinkedGroupId, null)
                    error = result
                }
            }) { Text(if (creating && !nameAccepted) "تأكيد الاسم" else if (creating) "حفظ المجموعة" else "حفظ التعديل") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
