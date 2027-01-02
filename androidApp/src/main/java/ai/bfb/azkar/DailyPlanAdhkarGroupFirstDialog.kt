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

/** Include saved personal-library items when resolving a saved group for the daily plan. */
internal fun dailyPlanPersonalOptions(
    planOptions: List<Dhikr>,
    libraryOptions: List<Dhikr>,
    sourceCanonicalIds: Set<String>
): List<Dhikr> = (planOptions + libraryOptions)
    .distinctBy { it.canonicalDhikrId }
    .filterNot { it.canonicalDhikrId in sourceCanonicalIds }

private enum class CleanAdhkarRepeat { ONCE, DAILY, WEEKLY, MONTHLY, YEARLY }

/** Group-first authoring: select V13 tree members, save the group in the unified manager, and link it to the plan. */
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
    onSave: (List<SelectedAdhkarPlacement>, String?, List<UserDhikrSourceSelection>, List<String>, PlanPlacement, String?, PlanRecurrence?, LocalDate?, String?) -> String?
) {
    val context = LocalContext.current
    val initialLinkedGroupId = remember(initialSelection) {
        initialSelection.map { it.adhkarGroupId }.distinct().singleOrNull()?.takeIf { !it.isNullOrBlank() }
    }
    var linkedGroupId by remember(selectionSession, initialSelection) { mutableStateOf(initialLinkedGroupId) }
    var showSavedGroups by remember(selectionSession) { mutableStateOf(false) }
    val savedUserGroups = remember(context, selectionSession) {
        runCatching {
            ai.bfb.azkar.data.groups.SharedPreferencesUserDhikrGroupRepository(context.applicationContext).loadTree().groups
        }.getOrDefault(emptyList())
    }
    val linkedGroup = linkedGroupId?.let { id -> savedUserGroups.singleOrNull { it.id == id } }
    val linking = linkedGroupId != null
    val creating = initialSelection.isEmpty() && !linking
    var groupName by remember(selectionSession) { mutableStateOf("") }
    var nameAccepted by remember(selectionSession, initialSelection) { mutableStateOf(!creating) }
    var repeat by remember(selectionSession, initialRecurrence, initialRoutine) { mutableStateOf(when (initialRecurrence) {
        is PlanRecurrence.Once -> CleanAdhkarRepeat.ONCE
        is PlanRecurrence.Weekly -> CleanAdhkarRepeat.WEEKLY
        is PlanRecurrence.Monthly, is PlanRecurrence.MonthlyDays -> CleanAdhkarRepeat.MONTHLY
        is PlanRecurrence.Yearly -> CleanAdhkarRepeat.YEARLY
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
    var yearlyDate by remember(selectionSession, initialRecurrence, activeDate) {
        mutableStateOf((initialRecurrence as? PlanRecurrence.Yearly)?.let { runCatching { LocalDate.of(2000, it.month, it.dayOfMonth) }.getOrNull() } ?: activeDate)
    }
    var error by remember(selectionSession) { mutableStateOf<String?>(null) }
    val sourceCanonicalIds = sourcePackage?.dhikr.orEmpty().map { it.id }.toSet()
    val availablePersonalOptions = remember(personalDhikrOptions, libraryDhikrOptions, sourceCanonicalIds) {
        dailyPlanPersonalOptions(personalDhikrOptions, libraryDhikrOptions, sourceCanonicalIds)
    }
    val personalContent = availablePersonalOptions.map(::personalDhikrContent)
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
    val sourceGroups = remember(sourcePackage, canonicalIdAliases) {
        sourcePackage?.toAdhkarSourceGroupOptions().orEmpty().map { group ->
            group.copy(
                itemIds = group.itemIds.map(::canonicalIdFor).distinct(),
                subgroups = group.subgroups.map { subgroup ->
                    subgroup.copy(itemIds = subgroup.itemIds.map(::canonicalIdFor).distinct())
                }
            )
        }
    }
    val personalPlacements = availablePersonalOptions.mapIndexed { index, item ->
        personalDhikrPlacement(item, index + 1)
    }
    val placements = (sourcePackage?.placements.orEmpty() + personalPlacements)
        .map { placement -> placement.copy(dhikrId = canonicalIdFor(placement.dhikrId)) }
        .filter { it.dhikrId in canonical }
        .sortedWith(compareBy({ it.sectionTitleAr.orEmpty() }, { it.subgroupTitleAr.orEmpty() }, { it.position }))
    // Existing plan rows are edited one dhikr at a time; preserve that row's
    // selection while retaining its group identity. Multi-member editor sessions
    // refresh from the canonical manager so group-level edits never use stale members.
    val selected = remember(selectionSession, initialSelection, linkedGroup?.dhikrIds) {
        mutableStateMapOf<String, Boolean>().apply {
            val refreshGroupMembers = initialSelection.size > 1 && linkedGroup != null
            val memberIds = if (refreshGroupMembers) {
                linkedGroup!!.dhikrIds.map(::canonicalIdFor).toSet()
            } else {
                initialSelection.map { it.content.id }.toSet()
            }
            placements.filter { it.dhikrId in memberIds }.forEach { put(it.id, true) }
        }
    }
    // A canonical V13 record can have several source placements. Keep one
    // plan entry per canonical record even when the user selected multiple sources.
    val chosen = placements.filter { selected[it.id] == true }.distinctBy { it.dhikrId }
    val resolvedLinkedMemberIds = linkedGroup?.dhikrIds.orEmpty().map(::canonicalIdFor).toSet()
    val requiresCompleteGroupMembership = linking || initialSelection.size > 1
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
        CleanAdhkarRepeat.YEARLY -> PlanRecurrence.Yearly(activeDate, yearlyDate.monthValue, yearlyDate.dayOfMonth)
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
    fun pickUntilDate() { showUntilCalendar = true }
    fun pickTime() {
        val initial = runCatching { LocalTime.parse(time) }.getOrDefault(LocalTime.of(7, 30))
        TimePickerDialog(context, { _, h, m -> time = "%02d:%02d".format(Locale.US, h, m) }, initial.hour, initial.minute, false).show()
    }
    val validUntil = untilText.isBlank() || (until != null && until >= activeDate)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (creating && !nameAccepted) "اسم مجموعة الأذكار" else if (creating) "اختيار محتويات المجموعة" else if (linking) "ربط مجموعة محفوظة بالخطة" else "تعديل أذكار الخطة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (creating && !nameAccepted) {
                    if (showSavedGroups) {
                        Text("اختر مجموعة محفوظة أو مجموعة من موسوعة V13.")
                        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 260.dp)) {
                            if (savedUserGroups.isEmpty() && sourceGroups.isEmpty()) {
                                item { Text("لا توجد مجموعات متاحة حاليًا.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            }
                            if (savedUserGroups.isNotEmpty()) {
                                item { Text("مجموعاتك المحفوظة", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge) }
                                items(savedUserGroups, key = { "saved:${it.id}" }) { group ->
                                    TextButton(onClick = {
                                        linkedGroupId = group.id
                                        groupName = group.name
                                        selected.clear()
                                        val ids = group.dhikrIds.map(::canonicalIdFor).toSet()
                                        placements.filter { it.dhikrId in ids }.forEach { selected[it.id] = true }
                                        nameAccepted = true
                                        showSavedGroups = false
                                    }, modifier = Modifier.fillMaxWidth()) {
                                        Column(Modifier.fillMaxWidth()) {
                                            Text(group.name, color = MaterialTheme.colorScheme.onSurface)
                                            Text("${group.dhikrIds.size} ذكر • ربط مباشر بنفس المجموعة", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                            if (sourceGroups.isNotEmpty()) {
                                item { Text("مجموعات موسوعة V13", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge) }
                                items(sourceGroups, key = { "source:${it.id}" }) { group ->
                                    TextButton(onClick = {
                                        linkedGroupId = null
                                        groupName = group.name
                                        selected.clear()
                                        val ids = group.itemIds.toSet()
                                        placements.filter { it.dhikrId in ids }.forEach { selected[it.id] = true }
                                        nameAccepted = true
                                        showSavedGroups = false
                                    }, modifier = Modifier.fillMaxWidth()) {
                                        Column(Modifier.fillMaxWidth()) {
                                            Text(group.name, color = MaterialTheme.colorScheme.onSurface)
                                            Text("${group.itemIds.size} ذكر • يُضاف لمدير المجموعات ثم يُربط بالخطة", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                        TextButton(onClick = { showSavedGroups = false }) { Text("رجوع لإنشاء مجموعة جديدة") }
                    } else {
                        Text("ابدأ باسم المجموعة، ثم اختر محتوياتها من موسوعة V13.")
                        OutlinedTextField(value = groupName, onValueChange = { groupName = it.take(80) }, label = { Text("اسم المجموعة") }, singleLine = true)
                        TextButton(onClick = { showSavedGroups = true }) { Text("أو اربط مجموعة محفوظة بالخطة") }
                    }
                } else {
                    if (creating || linking) Text("المجموعة: " + groupName, color = MaterialTheme.colorScheme.primary)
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
                    if (time.isBlank()) Text("اختيار الوقت مطلوب قبل الربط.", color = MaterialTheme.colorScheme.error)
                    Text("تاريخ الانتهاء", style = MaterialTheme.typography.titleSmall)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(if (untilText.isBlank()) "بلا تاريخ نهاية" else untilText, modifier = Modifier.weight(1f))
                        TextButton(onClick = ::pickUntilDate) { Text("تقويم التطبيق") }
                        if (untilText.isNotBlank()) TextButton(onClick = { untilText = "" }) { Text("مسح") }
                    }
                    Text("التاريخ اختياري؛ اتركه فارغًا ليستمر التكرار بلا نهاية.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    if (!validUntil) Text("تاريخ النهاية يجب أن يكون صحيحًا ولا يسبق بداية الخطة.", color = MaterialTheme.colorScheme.error)
                    if (creating) {
                        if (sourcePackage == null && availablePersonalOptions.isEmpty()) {
                            Text("تعذر تحميل موسوعة الأذكار V13.", color = MaterialTheme.colorScheme.error)
                        } else {
                            AdhkarGroupMemberPicker(
                                options = placements.flatMap { placement ->
                                    val content = canonical[placement.dhikrId] ?: return@flatMap emptyList()
                                    val memberships = placement.subgroupIds.mapIndexed { index, subgroupId ->
                                        subgroupId to placement.subgroupTitlesAr.getOrNull(index).orEmpty()
                                    }.ifEmpty { listOf("ungrouped" to "بدون مجموعة فرعية") }
                                    memberships.map { (subgroupId, subgroupTitle) ->
                                        AdhkarGroupMemberOption(
                                            id = "${placement.id}::tree::${subgroupId}",
                                            selectionId = placement.id,
                                            title = content.titleAr,
                                            body = content.bodyAr,
                                            sectionTitle = placement.sectionTitleAr ?: "أذكار متنوعة",
                                            subgroupTitle = subgroupTitle.ifBlank { "بدون مجموعة فرعية" },
                                            sectionId = placement.sectionId ?: "miscellaneous",
                                            subgroupId = subgroupId
                                        )
                                    }
                                },
                                selectedIds = selected.filterValues { it }.keys,
                                onSelectionChange = { next -> placements.forEach { selected[it.id] = it.id in next } },
                                maxHeight = 320,
                                collapsibleTree = true
                            )
                        }
                    } else if (linking) {
                        Text("المجموعة المحفوظة: $groupName", color = MaterialTheme.colorScheme.primary)
                        Text("سيتم ربط محتوياتها كما هي دون تعديلها.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 180.dp)) {
                            items(chosen, key = { it.id }) { placement ->
                                val content = canonical[placement.dhikrId]
                                if (content != null) Column(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                    Text(content.titleAr)
                                    Text(content.bodyAr, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                }
                            }
                        }
                    } else if (sourcePackage == null && personalDhikrOptions.isEmpty()) {
                        Text("تعذر تحميل موسوعة الأذكار V13.", color = MaterialTheme.colorScheme.error)
                    } else {
                        AdhkarGroupMemberPicker(
                            options = placements.flatMap { placement ->
                                val content = canonical[placement.dhikrId] ?: return@flatMap emptyList()
                                val memberships = placement.subgroupIds.mapIndexed { index, subgroupId ->
                                    subgroupId to placement.subgroupTitlesAr.getOrNull(index).orEmpty()
                                }.ifEmpty { listOf("ungrouped" to "بدون مجموعة فرعية") }
                                memberships.map { (subgroupId, subgroupTitle) ->
                                    AdhkarGroupMemberOption(
                                        id = "${placement.id}::tree::${subgroupId}",
                                        selectionId = placement.id,
                                        title = content.titleAr,
                                        body = content.bodyAr,
                                        sectionTitle = placement.sectionTitleAr ?: "أذكار متنوعة",
                                        subgroupTitle = subgroupTitle.ifBlank { "بدون مجموعة فرعية" },
                                        sectionId = placement.sectionId ?: "miscellaneous",
                                        subgroupId = subgroupId
                                    )
                                }
                            },
                            selectedIds = selected.filterValues { it }.keys,
                            onSelectionChange = { next ->
                                val current = selected.filterValues { it }.keys
                                val selectedPlacement = (next - current).firstOrNull() ?: next.firstOrNull()
                                placements.forEach { placement -> selected[placement.id] = placement.id == selectedPlacement }
                            },
                            maxHeight = 320,
                            collapsibleTree = true
                        )
                    }
                    Text("التكرار", style = MaterialTheme.typography.titleSmall)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        FilterChip(
                            selected = repeat == CleanAdhkarRepeat.DAILY,
                            onClick = { repeat = CleanAdhkarRepeat.DAILY },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("يومي") }
                        )
                        FilterChip(
                            selected = repeat == CleanAdhkarRepeat.ONCE,
                            onClick = { repeat = CleanAdhkarRepeat.ONCE },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("مرة واحدة") }
                        )
                        FilterChip(
                            selected = repeat == CleanAdhkarRepeat.WEEKLY,
                            onClick = { repeat = CleanAdhkarRepeat.WEEKLY },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("أسبوعي") }
                        )
                        FilterChip(
                            selected = repeat == CleanAdhkarRepeat.MONTHLY,
                            onClick = { repeat = CleanAdhkarRepeat.MONTHLY },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("شهري") }
                        )
                        FilterChip(
                            selected = repeat == CleanAdhkarRepeat.YEARLY,
                            onClick = { repeat = CleanAdhkarRepeat.YEARLY },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("سنوي") }
                        )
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("موعد التكرار السنوي: %02d/%02d".format(Locale.US, yearlyDate.dayOfMonth, yearlyDate.monthValue))
                            TextButton(onClick = {
                                android.app.DatePickerDialog(
                                    context,
                                    { _, year, month, day -> yearlyDate = LocalDate.of(year, month + 1, day) },
                                    yearlyDate.year, yearlyDate.monthValue - 1, yearlyDate.dayOfMonth
                                ).show()
                            }) { Text("اختيار اليوم والشهر") }
                        }
                        Text("29 فبراير يتكرر في السنوات الكبيسة فقط.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    
                    if (creating && chosen.isEmpty()) Text("اختر ذكرًا واحدًا على الأقل.", color = MaterialTheme.colorScheme.error)
                    if (requiresCompleteGroupMembership && linkedGroup != null && chosen.map { it.dhikrId }.toSet() != resolvedLinkedMemberIds) {
                        Text("بعض محتويات المجموعة غير متاحة ضمن مصدر V13 الحالي؛ لم يتم إنشاء رابط ناقص.", color = MaterialTheme.colorScheme.error)
                    }
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = if (creating && !nameAccepted) groupName.isNotBlank() else (sourcePackage != null || availablePersonalOptions.isNotEmpty()) && chosen.isNotEmpty() && time.isNotBlank() && recurrence != null && validUntil && (linkedGroupId == null || linkedGroup != null && (!requiresCompleteGroupMembership || resolvedLinkedMemberIds == chosen.map { it.dhikrId }.toSet())), onClick = {
                if (creating && !nameAccepted) nameAccepted = true
                else {
                    val selections = chosen.mapNotNull { p -> canonical[p.dhikrId]?.let { d ->
                        val old = initialSelection.firstOrNull { it.placement.id == p.id }
                        SelectedAdhkarPlacement(d, p, old?.targetCountOverride, old?.adhkarGroupId, old?.adhkarGroupName)
                    } }
                    val membership = resolveDailyPlanGroupMembership(
                        sourceGroups = sourcePackage?.toAdhkarSourceGroupOptions().orEmpty().map { sourceGroup ->
                            sourceGroup.copy(
                                itemIds = sourceGroup.itemIds.map(::canonicalIdFor).distinct(),
                                subgroups = sourceGroup.subgroups.map { subgroup ->
                                    subgroup.copy(itemIds = subgroup.itemIds.map(::canonicalIdFor).distinct())
                                }
                            )
                        },
                        selectedCanonicalIds = selections.map { it.content.id }
                    )
                    error = onSave(
                        selections, groupName.trim().takeIf { creating }, membership.sourceSelections,
                        membership.directDhikrIds, planPlacement, time, recurrence, until, linkedGroupId
                    )
                }
            }) { Text(if (creating && !nameAccepted) "تأكيد الاسم" else if (creating) "حفظ المجموعة" else if (linking) "ربط المجموعة بالخطة" else "حفظ التعديل") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
