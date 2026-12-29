package ai.bfb.azkar
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ai.bfb.azkar.data.calendar.IslamicCalendarPreferencesStore
import ai.bfb.azkar.domain.calendar.IslamicCalendarEngine
import ai.bfb.azkar.domain.content.ContentPackage
import ai.bfb.azkar.domain.content.DhikrContent
import ai.bfb.azkar.domain.content.DhikrPlacement
import ai.bfb.azkar.domain.content.DhikrCollection
import ai.bfb.azkar.domain.content.RepetitionDefinition
import ai.bfb.azkar.domain.content.CountSelectionPolicy
import ai.bfb.azkar.domain.content.ContentProvenance
import ai.bfb.azkar.domain.content.ProvenanceKind
import ai.bfb.azkar.domain.dailyplan.PlanRecurrence
import ai.bfb.azkar.domain.dailyplan.PlanPlacement
import ai.bfb.azkar.domain.groups.UserDhikrSourceSelection
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.MonthDay
import java.util.Locale

internal data class DailyPlanGroupMembership(
    val sourceSelections: List<UserDhikrSourceSelection>,
    val directDhikrIds: List<String>
)

internal fun resolveDailyPlanGroupMembership(
    sourceGroups: List<AdhkarSourceGroupOption>,
    selectedCanonicalIds: List<String>
): DailyPlanGroupMembership {
    val selected = selectedCanonicalIds.distinct()
    val sourceSelections = buildList {
        sourceGroups.forEach { sourceGroup ->
            if (sourceGroup.itemIds.isNotEmpty() && sourceGroup.itemIds.all { it in selected }) {
                add(UserDhikrSourceSelection(sourceGroup.id))
            } else {
                sourceGroup.subgroups.forEach { subgroup ->
                    if (subgroup.itemIds.isNotEmpty() && subgroup.itemIds.all { it in selected }) {
                        add(UserDhikrSourceSelection(sourceGroup.id, subgroup.id))
                    }
                }
            }
        }
    }.distinct()
    val referencedSourceIds = sourceSelections.flatMap { selection ->
        val sourceGroup = sourceGroups.singleOrNull { it.id == selection.groupId }
        if (selection.subgroupId == null) sourceGroup?.itemIds.orEmpty()
        else sourceGroup?.subgroups?.singleOrNull { it.id == selection.subgroupId }?.itemIds.orEmpty()
    }.toSet()
    return DailyPlanGroupMembership(
        sourceSelections = sourceSelections,
        directDhikrIds = selected.filterNot { it in referencedSourceIds }
    )
}

@Composable
private fun DailyPlanSharedCalendarPickerDialog(
    initialDate: LocalDate,
    minimumDate: LocalDate,
    onDismiss: () -> Unit,
    onSelectDate: (LocalDate) -> Unit
) {
    val context = LocalContext.current
    val offsetDays = remember(context) {
        runCatching { IslamicCalendarPreferencesStore(context).loadOffsetDays() }.getOrDefault(0)
    }
    var selectedDate by remember(initialDate) { mutableStateOf(initialDate) }
    var visibleMonth by remember(initialDate, offsetDays) {
        mutableStateOf(IslamicCalendarEngine.monthFor(initialDate, offsetDays))
    }
    val month = remember(visibleMonth, offsetDays) {
        IslamicCalendarEngine.month(visibleMonth.first, visibleMonth.second, offsetDays)
    }
    val weekdays = listOf("سبت", "أحد", "اثن", "ثلا", "أرب", "خمي", "جمع")
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(.96f),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("تقويم التطبيق", style = MaterialTheme.typography.titleLarge)
                Text("اختر تاريخ الانتهاء من التقويم الهجري الموحد", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = {
                        visibleMonth = IslamicCalendarEngine.shiftMonth(visibleMonth.first, visibleMonth.second, -1)
                    }) { Text("‹ السابق") }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${IslamicCalendarEngine.monthNames[month.hijriMonth - 1]} ${month.hijriYear} هـ",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            month.days.first().gregorianDate.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy", Locale("ar", "EG"))),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    TextButton(onClick = {
                        visibleMonth = IslamicCalendarEngine.shiftMonth(visibleMonth.first, visibleMonth.second, 1)
                    }) { Text("التالي ›") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    weekdays.forEach { label ->
                        Text(label, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                    }
                }
                val cells: List<ai.bfb.azkar.domain.calendar.IslamicCalendarDay?> =
                    List(month.leadingEmptyCells) { null } + month.days
                val weeks = cells.chunked(7).map { week -> week + List(7 - week.size) { null } }
                weeks.forEach { week ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        week.forEach { day ->
                            if (day == null) {
                                Spacer(Modifier.weight(1f).height(48.dp))
                            } else {
                                val isSelected = day.gregorianDate == selectedDate
                                val isBeforeStart = day.gregorianDate < minimumDate
                                Column(
                                    modifier = Modifier.weight(1f).height(48.dp)
                                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .45f)
                                        )
                                        .clickable(enabled = !isBeforeStart) { selectedDate = day.gregorianDate }
                                        .padding(vertical = 3.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        day.hijriDay.toString(),
                                        color = if (isBeforeStart) MaterialTheme.colorScheme.onSurface.copy(alpha = .28f)
                                            else if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        day.gregorianDate.dayOfMonth.toString(),
                                        color = if (isBeforeStart) MaterialTheme.colorScheme.onSurface.copy(alpha = .22f)
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
                Text(
                    "المحدد: ${selectedDate} • ${IslamicCalendarEngine.hijriDateLabel(selectedDate, offsetDays)}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("إلغاء") }
                    TextButton(
                        enabled = selectedDate >= minimumDate,
                        onClick = { onSelectDate(selectedDate) }
                    ) { Text("اختيار التاريخ") }
                }
            }
        }
    }
}

internal data class SelectedAdhkarPlacement(
    val content: DhikrContent,
    val placement: DhikrPlacement,
    val targetCountOverride: Int?,
    val adhkarGroupId: String? = null,
    val adhkarGroupName: String? = null
)


internal fun personalDhikrContent(item: Dhikr): DhikrContent = DhikrContent(
    id = item.canonicalDhikrId,
    titleAr = item.title.ifBlank { "ذكر شخصي" },
    bodyAr = item.text,
    virtueAr = item.virtue.takeIf { it.isNotBlank() },
    referenceText = item.source.takeIf { it.isNotBlank() },
    provenance = ContentProvenance(
        kind = ProvenanceKind.USER_MESSAGE,
        batchId = "personal-dhikr-library",
        sourceLocator = item.source.takeIf { it.isNotBlank() }
    )
)

internal fun personalDhikrPlacement(item: Dhikr, position: Int): DhikrPlacement = DhikrPlacement(
    id = "personal-placement:${item.id}",
    dhikrId = item.canonicalDhikrId,
    collection = DhikrCollection.GENERAL,
    position = position.coerceAtLeast(1),
    repetition = RepetitionDefinition(
        defaultCount = item.initialTarget.coerceAtLeast(1),
        selectionPolicy = CountSelectionPolicy.FIXED
    ),
    sectionId = "personal-library",
    sectionTitleAr = "أذكاري الشخصية"
)

private enum class CleanAdhkarRepeat { ONCE, DAILY, WEEKLY, MONTHLY, YEARLY }

/** Daily Plan links a group owned by the unified manager; schedule settings remain plan-owned. */
@Composable
internal fun DailyPlanAdhkarRuleEditorDialog(
    activeDate: LocalDate, sourcePackage: ContentPackage?,
    personalDhikrOptions: List<Dhikr> = emptyList(),
    libraryDhikrOptions: List<Dhikr> = emptyList(),
    initialRoutine: Boolean = true, initialRecurrence: PlanRecurrence? = null,
    initialActiveUntil: LocalDate? = null, initialSelection: List<SelectedAdhkarPlacement> = emptyList(),
    selectionSession: Int = 0, initialSchedulePlacement: PlanPlacement = PlanPlacement.MORNING,
    initialScheduledAt: String? = null,
    onDismiss: () -> Unit,
    onSave: (List<SelectedAdhkarPlacement>, PlanPlacement, String?, PlanRecurrence?, LocalDate?, List<String>) -> String?
) {
    val context = LocalContext.current
    var linkedGroupIds by remember(selectionSession) { mutableStateOf<Set<String>>(emptySet()) }
    var expandedSavedGroupIds by remember(selectionSession) { mutableStateOf<Set<String>>(emptySet()) }
    var groupSelectionConfirmed by remember(selectionSession) { mutableStateOf(false) }
    val userGroupRepository = remember(context) {
        ai.bfb.azkar.data.groups.SharedPreferencesUserDhikrGroupRepository(context.applicationContext)
    }
    val initialSavedGroups = remember(context, selectionSession) {
        runCatching { userGroupRepository.loadTree().groups }
    }
    var savedUserGroups by remember(context, selectionSession) {
        mutableStateOf(initialSavedGroups.getOrDefault(emptyList()))
    }
    var savedGroupsLoadError by remember(context, selectionSession) {
        mutableStateOf(initialSavedGroups.exceptionOrNull()?.message)
    }
    val linkedGroups = savedUserGroups.filter { it.id in linkedGroupIds }
    val linking = groupSelectionConfirmed && linkedGroups.isNotEmpty()
    val choosingSavedGroup = initialSelection.isEmpty() && !groupSelectionConfirmed
    var repeat by remember(selectionSession, initialRecurrence, initialRoutine) { mutableStateOf(when (initialRecurrence) {
        is PlanRecurrence.Once -> CleanAdhkarRepeat.ONCE
        is PlanRecurrence.Weekly -> CleanAdhkarRepeat.WEEKLY
        is PlanRecurrence.Monthly, is PlanRecurrence.MonthlyDays -> CleanAdhkarRepeat.MONTHLY
        is PlanRecurrence.Yearly, is PlanRecurrence.YearlyDays -> CleanAdhkarRepeat.YEARLY
        PlanRecurrence.Daily -> CleanAdhkarRepeat.DAILY
        else -> if (initialRoutine) CleanAdhkarRepeat.DAILY else CleanAdhkarRepeat.ONCE
    }) }
    var planPlacement by remember(selectionSession, initialSchedulePlacement) { mutableStateOf(initialSchedulePlacement) }
    var time by remember(selectionSession, initialScheduledAt) { mutableStateOf(initialScheduledAt.orEmpty()) }
    var untilText by remember(selectionSession, initialActiveUntil) { mutableStateOf(initialActiveUntil?.toString().orEmpty()) }
    var days by remember(selectionSession, initialRecurrence, activeDate) { mutableStateOf((initialRecurrence as? PlanRecurrence.Weekly)?.daysOfWeek ?: setOf(activeDate.dayOfWeek)) }
    var monthDays by remember(selectionSession, initialRecurrence, activeDate) {
        mutableStateOf((initialRecurrence as? PlanRecurrence.MonthlyDays)?.daysOfMonth?.sorted()?.joinToString("، ") ?: activeDate.dayOfMonth.toString())
    }
    var yearlyDates by remember(selectionSession, initialRecurrence, activeDate) {
        mutableStateOf(when (val recurrence = initialRecurrence) {
            is PlanRecurrence.YearlyDays -> recurrence.days
            is PlanRecurrence.Yearly -> setOf(MonthDay.of(recurrence.month, recurrence.dayOfMonth))
            else -> setOf(MonthDay.from(activeDate))
        })
    }
    var error by remember(selectionSession) { mutableStateOf<String?>(null) }
    val selected = remember(selectionSession, initialSelection) { mutableStateMapOf<String, Boolean>().apply { initialSelection.forEach { put(it.placement.id, true) } } }
    val personalContent = personalDhikrOptions.map(::personalDhikrContent)
    val canonical = (sourcePackage?.dhikr.orEmpty() + personalContent).associateBy { it.id }
    val canonicalIdAliases = remember(libraryDhikrOptions) {
        buildMap {
            libraryDhikrOptions.forEach { item ->
                put(item.id, item.canonicalDhikrId)
                put(item.canonicalDhikrId, item.canonicalDhikrId)
            }
        }
    }
    fun canonicalIdFor(value: String): String = canonicalIdAliases[value] ?: value
    val personalPlacements = personalDhikrOptions.mapIndexed { index, item ->
        personalDhikrPlacement(item, index + 1)
    }
    val placements = (sourcePackage?.placements.orEmpty() + personalPlacements)
        .map { placement -> placement.copy(dhikrId = canonicalIdFor(placement.dhikrId)) }
        .filter { it.dhikrId in canonical }
        .sortedWith(compareBy({ it.sectionTitleAr.orEmpty() }, { it.subgroupTitleAr.orEmpty() }, { it.position }))
    // A linked dhikr stays independent in each selected user group, even when
    // the same canonical V13 record belongs to more than one group.
    fun resolveSavedGroupMembers(group: ai.bfb.azkar.domain.groups.UserDhikrGroup): List<SelectedAdhkarPlacement> =
        group.dhikrIds.mapNotNull { storedId ->
            val canonicalId = canonicalIdFor(storedId)
            val content = canonical[canonicalId] ?: return@mapNotNull null
            val placement = placements.firstOrNull { it.dhikrId == canonicalId } ?: return@mapNotNull null
            SelectedAdhkarPlacement(content, placement, null, group.id, group.name)
        }.distinctBy { it.content.id }

    val chosen = if (linking) {
        linkedGroups.flatMap(::resolveSavedGroupMembers)
    } else {
        placements.filter { selected[it.id] == true }.distinctBy { it.dhikrId }.mapNotNull { placement ->
            canonical[placement.dhikrId]?.let { SelectedAdhkarPlacement(it, placement, null) }
        }
    }
    val groupMembershipComplete = linking && linkedGroups.all { group ->
        val resolvedIds = chosen.filter { it.adhkarGroupId == group.id }.map { it.content.id }.toSet()
        resolvedIds == group.dhikrIds.map(::canonicalIdFor).toSet()
    }
    val until = untilText.trim().takeIf { it.isNotEmpty() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val monthTokens = monthDays.split(',', '،', ' ')
    val parsedMonthDays = monthTokens.mapNotNull { it.trim().toIntOrNull() }.toSet()
    val validMonthlyDays = parsedMonthDays.isNotEmpty() && parsedMonthDays.all { it in 1..31 } &&
        monthTokens.all { it.isBlank() || it.trim().toIntOrNull() != null }
    val recurrence: PlanRecurrence? = when (repeat) {
        CleanAdhkarRepeat.ONCE -> PlanRecurrence.Once(activeDate)
        CleanAdhkarRepeat.DAILY -> PlanRecurrence.Daily
        CleanAdhkarRepeat.WEEKLY -> days.takeIf { it.isNotEmpty() }?.let { PlanRecurrence.Weekly(activeDate, it) }
        CleanAdhkarRepeat.MONTHLY -> if (validMonthlyDays) PlanRecurrence.MonthlyDays(activeDate, parsedMonthDays) else null
        CleanAdhkarRepeat.YEARLY -> yearlyDates.takeIf { it.isNotEmpty() }?.let { PlanRecurrence.YearlyDays(activeDate, it) }
    }
    fun pickTime() {
        val initial = runCatching { LocalTime.parse(time) }.getOrDefault(LocalTime.of(7, 30))
        TimePickerDialog(context, { _, h, m -> time = "%02d:%02d".format(Locale.US, h, m) }, initial.hour, initial.minute, false).show()
    }
    var showUntilCalendar by remember(selectionSession) { mutableStateOf(false) }
    if (showUntilCalendar) {
        DailyPlanSharedCalendarPickerDialog(
            initialDate = until ?: activeDate,
            minimumDate = activeDate,
            onDismiss = { showUntilCalendar = false },
            onSelectDate = { date ->
                untilText = date.toString()
                showUntilCalendar = false
            }
        )
    }
    fun pickUntilDate() {
        showUntilCalendar = true
    }
    val validUntil = untilText.isBlank() || (until != null && until >= activeDate)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (choosingSavedGroup) "اختيار المجموعات المحفوظة" else if (linking) "ربط مجموعات محفوظة بالخطة" else "تعديل ذكر الخطة") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("موعد ظهور الأذكار", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(selected = planPlacement == PlanPlacement.MORNING, onClick = { planPlacement = PlanPlacement.MORNING }, label = { Text("صباحًا") })
                    FilterChip(selected = planPlacement == PlanPlacement.EVENING, onClick = { planPlacement = PlanPlacement.EVENING }, label = { Text("مساءً") })
                    FilterChip(selected = planPlacement == PlanPlacement.THROUGHOUT_DAY, onClick = { planPlacement = PlanPlacement.THROUGHOUT_DAY }, label = { Text("خلال اليوم") })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("الوقت: " + if (time.isBlank()) "إلزامي" else time, modifier = Modifier.weight(1f))
                    TextButton(onClick = ::pickTime) { Text(if (time.isBlank()) "اختيار الوقت *" else "تغيير الوقت") }
                }
                if (time.isBlank()) Text("اختيار الوقت مطلوب قبل المتابعة.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Text("تاريخ الانتهاء", style = MaterialTheme.typography.titleSmall)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = untilText,
                        onValueChange = { untilText = it.filter { ch -> ch.isDigit() || ch == '-' }.take(10) },
                        modifier = Modifier.weight(1f),
                        label = { Text("YYYY-MM-DD (اختياري)") },
                        singleLine = true
                    )
                    TextButton(onClick = ::pickUntilDate) { Text("تقويم التطبيق") }
                    if (untilText.isNotBlank()) TextButton(onClick = { untilText = "" }) { Text("مسح") }
                }
                Text("هذا الحقل غير إلزامي: اتركه فارغًا ليستمر التكرار دون تاريخ نهاية.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                if (!validUntil) Text("تاريخ النهاية يجب أن يكون صحيحًا ولا يسبق تاريخ البداية.", color = MaterialTheme.colorScheme.error)
                if (choosingSavedGroup) {
                    Text("اختر المجموعات التي تريد ربطها بالخطة. ظهور المجموعة في القائمة لا يعني إضافتها؛ الربط يتم فقط بعد تحديدها والمتابعة.")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("المجموعات المحفوظة", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                        TextButton(onClick = {
                            runCatching { userGroupRepository.loadTree().groups }
                                .onSuccess {
                                    savedUserGroups = it
                                    linkedGroupIds = linkedGroupIds.intersect(it.map { group -> group.id }.toSet())
                                    groupSelectionConfirmed = false
                                    savedGroupsLoadError = null
                                }
                                .onFailure { savedGroupsLoadError = it.message ?: "تعذر تحميل المجموعات المحفوظة" }
                        }) { Text("تحديث") }
                    }
                    savedGroupsLoadError?.let { Text("تعذر قراءة المجموعات المحفوظة: $it", color = MaterialTheme.colorScheme.error) }
                    if (savedUserGroups.isEmpty() && savedGroupsLoadError == null) {
                        Text("لا توجد مجموعات محفوظة. أنشئ مجموعة تحتوي على أذكار من إدارة المجموعات والأذكار، ثم اضغط تحديث.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text("يمكنك اختيار أكثر من مجموعة؛ وسيظل عدّ كل مجموعة مستقلًا.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 320.dp)) {
                            savedUserGroups.forEach { group ->
                                val checked = group.id in linkedGroupIds
                                val expanded = group.id in expandedSavedGroupIds
                                val resolvedMembers = resolveSavedGroupMembers(group)
                                val expectedCount = group.dhikrIds.map(::canonicalIdFor).distinct().size
                                val canLink = expectedCount > 0 && resolvedMembers.size == expectedCount
                                item(key = "saved-group:${group.id}") {
                                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = checked,
                                            enabled = canLink,
                                            onCheckedChange = { value ->
                                                linkedGroupIds = if (value) linkedGroupIds + group.id else linkedGroupIds - group.id
                                            }
                                        )
                                        Column(Modifier.weight(1f).clickable {
                                            expandedSavedGroupIds = if (expanded) expandedSavedGroupIds - group.id else expandedSavedGroupIds + group.id
                                        }) {
                                            Text(group.name, color = MaterialTheme.colorScheme.onSurface)
                                            Text(
                                                when {
                                                    expectedCount == 0 -> "مجموعة فارغة • أضف أذكارًا من الإدارة"
                                                    canLink -> "${resolvedMembers.size} ذكر متاح • جاهزة للربط"
                                                    else -> "${resolvedMembers.size} من ${expectedCount} ذكر متاح • راجع محتوى المجموعة"
                                                },
                                                color = if (canLink) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        IconButton(onClick = {
                                            expandedSavedGroupIds = if (expanded) expandedSavedGroupIds - group.id else expandedSavedGroupIds + group.id
                                        }) {
                                            Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = if (expanded) "طي محتويات المجموعة" else "عرض محتويات المجموعة")
                                        }
                                    }
                                }
                                if (expanded) {
                                    if (resolvedMembers.isEmpty()) {
                                        item(key = "saved-group-empty:${group.id}") {
                                            Text("لا توجد عناصر قابلة للقراءة من مصدر V13 الحالي داخل هذه المجموعة.", modifier = Modifier.padding(start = 54.dp, bottom = 5.dp), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                        }
                                    } else {
                                        items(resolvedMembers, key = { "saved-group-member:${group.id}:${it.content.id}" }) { member ->
                                            Column(Modifier.fillMaxWidth().padding(start = 54.dp, top = 2.dp, bottom = 4.dp)) {
                                                Text(member.content.titleAr, style = MaterialTheme.typography.bodySmall)
                                                Text(member.content.bodyAr, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, maxLines = 2)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Text("المحدد: ${linkedGroupIds.size} مجموعة", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    if (linking) {
                        Text("المجموعات المحددة: ${linkedGroups.joinToString("، ") { it.name }}", color = MaterialTheme.colorScheme.primary)
                        TextButton(onClick = { groupSelectionConfirmed = false }) { Text("تغيير المجموعات") }
                    }
                    if (sourcePackage == null && personalDhikrOptions.isEmpty()) {
                        Text("تعذر تحميل موسوعة الأذكار V13.", color = MaterialTheme.colorScheme.error)
                    } else if (linking) {
                        Text("محتويات المجموعة محفوظة في الإدارة الموحدة ولا يمكن تعديلها من الخطة اليومية.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 220.dp)) {
                            items(chosen, key = { "${it.adhkarGroupId.orEmpty()}:${it.content.id}" }) { selection ->
                                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    Text(selection.content.titleAr, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        "${selection.adhkarGroupName.orEmpty()} • ${selection.content.bodyAr}",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    } else {
                        AdhkarGroupMemberPicker(
                            options = placements.mapNotNull { placement ->
                                canonical[placement.dhikrId]?.let { content ->
                                    AdhkarGroupMemberOption(
                                        id = placement.id,
                                        title = content.titleAr,
                                        body = content.bodyAr,
                                        sectionTitle = placement.sectionTitleAr ?: "أذكار متنوعة",
                                        subgroupTitle = placement.subgroupTitleAr ?: "بدون مجموعة فرعية"
                                    )
                                }
                            },
                            selectedIds = selected.filterValues { it }.keys,
                            onSelectionChange = { next ->
                                placements.forEach { placement ->
                                    selected[placement.id] = placement.id in next
                                }
                            },
                            maxHeight = 300
                        )
                    }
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
                    if (repeat == CleanAdhkarRepeat.MONTHLY) {
                        DailyPlanMonthlyDayPicker(
                            selectedDays = parsedMonthDays,
                            onSelectionChange = { monthDays = it.sorted().joinToString(",") }
                        )
                        if (!validMonthlyDays) Text("اختر يومًا واحدًا على الأقل من 1 إلى 31.", color = MaterialTheme.colorScheme.error)
                    }
                    if (repeat == CleanAdhkarRepeat.YEARLY) {
                        Text("اختر تاريخًا واحدًا أو أكثر، وسيتكرر كل تاريخ سنويًا.")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = {
                                android.app.DatePickerDialog(
                                    context,
                                    { _, year, month, day -> yearlyDates = yearlyDates + MonthDay.of(month + 1, day) },
                                    activeDate.year, activeDate.monthValue - 1, activeDate.dayOfMonth
                                ).show()
                            }) { Text("إضافة تاريخ سنوي") }
                            Text("${yearlyDates.size} تاريخ محدد", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (yearlyDates.isEmpty()) {
                            Text("اختر تاريخًا سنويًا واحدًا على الأقل.", color = MaterialTheme.colorScheme.error)
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                yearlyDates.sortedWith(compareBy<MonthDay>({ it.monthValue }, { it.dayOfMonth })).forEach { day ->
                                    FilterChip(
                                        selected = true,
                                        onClick = { yearlyDates = yearlyDates - day },
                                        label = { Text("%02d/%02d ×".format(Locale.US, day.dayOfMonth, day.monthValue)) }
                                    )
                                }
                            }
                        }
                        Text("29 فبراير يتكرر في السنوات الكبيسة فقط.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (!linking && chosen.isEmpty()) Text("اختر ذكرًا واحدًا على الأقل.", color = MaterialTheme.colorScheme.error)
                    if (linking && !groupMembershipComplete) {
                        Text("بعض محتويات مجموعة أو أكثر غير متاحة ضمن مصدر V13 الحالي؛ لم يتم إنشاء روابط ناقصة.", color = MaterialTheme.colorScheme.error)
                    }
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = time.isNotBlank() && validUntil && recurrence != null &&
                    (if (choosingSavedGroup) linkedGroupIds.isNotEmpty()
                    else if (linking) groupMembershipComplete && chosen.isNotEmpty()
                    else chosen.isNotEmpty()) &&
                    (repeat != CleanAdhkarRepeat.YEARLY || yearlyDates.isNotEmpty()),
                onClick = {
                    if (choosingSavedGroup) {
                        groupSelectionConfirmed = true
                    } else {
                        val selections = if (linking) chosen else chosen.map { selection ->
                            val old = initialSelection.firstOrNull { it.placement.id == selection.placement.id }
                            selection.copy(
                                targetCountOverride = old?.targetCountOverride,
                                adhkarGroupId = old?.adhkarGroupId,
                                adhkarGroupName = old?.adhkarGroupName
                            )
                        }
                        error = onSave(selections, planPlacement, time, recurrence, until, linkedGroupIds.toList())
                    }
                }
            ) {
                Text(
                    when {
                        choosingSavedGroup -> "متابعة"
                        linking -> "ربط المجموعات المحددة بالخطة"
                        else -> "حفظ التعديل"
                    }
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
