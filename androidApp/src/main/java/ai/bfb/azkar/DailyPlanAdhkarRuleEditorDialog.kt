package ai.bfb.azkar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ai.bfb.azkar.domain.content.ContentPackage
import ai.bfb.azkar.domain.content.DhikrCollection
import ai.bfb.azkar.domain.content.DhikrContent
import ai.bfb.azkar.domain.content.DhikrPlacement
import ai.bfb.azkar.domain.dailyplan.PlanRecurrence
import ai.bfb.azkar.domain.dailyplan.PlanPlacement
import ai.bfb.azkar.data.groups.SharedPreferencesUserDhikrGroupRepository
import ai.bfb.azkar.domain.groups.UserDhikrGroupTreeValidator
import ai.bfb.azkar.domain.groups.UserDhikrGroupTreeSelection
import java.time.LocalTime
import java.time.DayOfWeek
import java.time.LocalDate

internal data class NewCompositeGroupDraft(
    val name: String,
    val includedGroupIds: List<String>,
    /** Canonical dhikr IDs selected from V11; never duplicate the content record. */
    val dhikrIds: List<String> = emptyList()
)

internal data class SelectedAdhkarPlacement(
    val content: DhikrContent,
    val placement: DhikrPlacement,
    val targetCountOverride: Int?,
    val adhkarGroupId: String? = null
)

private enum class AdhkarBrowseFilter { MORNING, EVENING, AFTER_PRAYER, GENERAL, ALL }
private enum class AdhkarRoutineKind { DAILY, WEEKLY, MONTHLY, YEARLY }

@Composable
internal fun DailyPlanAdhkarRuleEditorDialog(
    activeDate: LocalDate,
    sourcePackage: ContentPackage?,
    initialRoutine: Boolean = true,
    initialRecurrence: PlanRecurrence? = null,
    initialActiveUntil: LocalDate? = null,
    initialSelection: List<SelectedAdhkarPlacement> = emptyList(),
    existingPlacementIds: Set<String> = emptySet(),
    initialSchedulePlacement: PlanPlacement = PlanPlacement.MORNING,
    initialScheduledAt: String? = null,
    initialLinkedGroupId: String? = null,
    onDismiss: () -> Unit,
    onSave: (List<SelectedAdhkarPlacement>, PlanPlacement, String?, PlanRecurrence?, LocalDate?, String?, NewCompositeGroupDraft?) -> String?
) {
    var filter by remember { mutableStateOf(AdhkarBrowseFilter.ALL) }
    var saveError by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var routine by remember(initialRoutine) { mutableStateOf(initialRoutine) }
    var routineKind by remember(initialRecurrence) {
        mutableStateOf(when (initialRecurrence) {
            is PlanRecurrence.Weekly -> AdhkarRoutineKind.WEEKLY
            is PlanRecurrence.Monthly, is PlanRecurrence.MonthlyDays -> AdhkarRoutineKind.MONTHLY
            is PlanRecurrence.Yearly -> AdhkarRoutineKind.YEARLY
            else -> AdhkarRoutineKind.DAILY
        })
    }
    var weekdays by remember(activeDate, initialRecurrence) {
        mutableStateOf((initialRecurrence as? PlanRecurrence.Weekly)?.daysOfWeek ?: setOf(activeDate.dayOfWeek))
    }
    var monthDays by remember(activeDate, initialRecurrence) {
        mutableStateOf(when (initialRecurrence) {
            is PlanRecurrence.MonthlyDays -> initialRecurrence.daysOfMonth.sorted().joinToString("،")
            is PlanRecurrence.Monthly -> initialRecurrence.dayOfMonth.toString()
            else -> activeDate.dayOfMonth.toString()
        })
    }
    var activeUntilText by remember(initialActiveUntil) { mutableStateOf(initialActiveUntil?.toString().orEmpty()) }
    var schedulePlacement by remember(initialSchedulePlacement) { mutableStateOf(initialSchedulePlacement) }
    var scheduledAtText by remember(initialScheduledAt) { mutableStateOf(initialScheduledAt.orEmpty()) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val userGroupTree = remember(context) {
        runCatching { SharedPreferencesUserDhikrGroupRepository(context.applicationContext).loadTree() }.getOrNull()
    }
    val userGroups = remember(userGroupTree) {
        userGroupTree?.let { UserDhikrGroupTreeValidator.ordered(it.groups) }.orEmpty()
    }
    var selectedGroupId by remember(initialSelection) {
        mutableStateOf(initialSelection.firstOrNull()?.adhkarGroupId)
    }
    var previewUserGroupId by remember { mutableStateOf<String?>(null) }
    var linkExistingGroup by remember(initialLinkedGroupId) { mutableStateOf(initialLinkedGroupId != null) }
    var linkedGroupId by remember(initialLinkedGroupId) { mutableStateOf(initialLinkedGroupId) }
    var createCompositeGroupOpen by remember { mutableStateOf(false) }
    var compositeGroupName by remember { mutableStateOf("") }
    var compositeGroupSelection by remember { mutableStateOf<List<String>>(emptyList()) }
    var pendingCompositeGroup by remember { mutableStateOf<NewCompositeGroupDraft?>(null) }
    var createSelectedGroupOpen by remember { mutableStateOf(false) }
    var selectedGroupName by remember { mutableStateOf("") }
    val needsNewGroupName = initialSelection.isEmpty() && initialLinkedGroupId == null
    var groupNameConfirmed by remember(initialSelection, initialLinkedGroupId) {
        mutableStateOf(!needsNewGroupName)
    }
    val expandedSections = remember { mutableStateMapOf<String, Boolean>() }
    val expandedSubgroups = remember { mutableStateMapOf<String, Boolean>() }
    val selected = remember(initialSelection, existingPlacementIds) {
        mutableStateMapOf<String, Boolean>().apply {
            initialSelection.forEach { put(it.placement.id, true) }
        }
    }
    val initialCountOverrides = remember(initialSelection) { initialSelection.associate { it.placement.id to it.targetCountOverride } }

    val canonical = sourcePackage?.dhikr?.associateBy { it.id }.orEmpty()
    val placements = sourcePackage?.placements.orEmpty()
        .filter { placement ->
            when (filter) {
                AdhkarBrowseFilter.MORNING -> placement.collection == DhikrCollection.MORNING
                AdhkarBrowseFilter.EVENING -> placement.collection == DhikrCollection.EVENING
                AdhkarBrowseFilter.AFTER_PRAYER -> placement.collection == DhikrCollection.AFTER_PRAYER
                AdhkarBrowseFilter.GENERAL -> placement.collection == DhikrCollection.GENERAL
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
    val existingRecurrenceUnchanged = when (val original = initialRecurrence) {
        PlanRecurrence.Daily -> routineKind == AdhkarRoutineKind.DAILY
        is PlanRecurrence.Weekly -> routineKind == AdhkarRoutineKind.WEEKLY && weekdays == original.daysOfWeek
        is PlanRecurrence.Monthly -> routineKind == AdhkarRoutineKind.MONTHLY && parsedMonthDays == setOf(original.dayOfMonth)
        is PlanRecurrence.MonthlyDays -> routineKind == AdhkarRoutineKind.MONTHLY && parsedMonthDays == original.daysOfMonth
        is PlanRecurrence.Yearly -> routineKind == AdhkarRoutineKind.YEARLY
        else -> false
    }
    val recurrence = if (!routine) null else if (existingRecurrenceUnchanged) initialRecurrence else when (routineKind) {
        AdhkarRoutineKind.DAILY -> PlanRecurrence.Daily
        AdhkarRoutineKind.WEEKLY -> weekdays.takeIf { it.isNotEmpty() }?.let { PlanRecurrence.Weekly(activeDate, it) }
        AdhkarRoutineKind.MONTHLY -> if (validMonthDays) PlanRecurrence.MonthlyDays(activeDate, parsedMonthDays) else null
        AdhkarRoutineKind.YEARLY -> PlanRecurrence.Yearly(activeDate, activeDate.monthValue, activeDate.dayOfMonth)
    }
    fun isExistingInSelectedGroup(placement: DhikrPlacement): Boolean =
        "${selectedGroupId ?: "ungrouped"}|${placement.id}" in existingPlacementIds
    val chosen = sourcePackage?.placements.orEmpty().filter { selected[it.id] == true }
    val newlyChosen = chosen.filterNot(::isExistingInSelectedGroup)
    val activeUntil = activeUntilText.trim().takeIf { it.isNotEmpty() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val activeUntilValid = !routine || activeUntilText.isBlank() || (activeUntil != null && activeUntil >= activeDate)
    val scheduledAt = scheduledAtText.trim().takeIf { it.isNotEmpty() }
    val scheduledAtValid = scheduledAt == null || runCatching { LocalTime.parse(scheduledAt) }.isSuccess
    val scheduledAtDisplay = scheduledAt?.let {
        runCatching {
            LocalTime.parse(it).format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.US))
        }.getOrNull()
    }.orEmpty()
    // Missing source counts default silently to one repetition.
    val canSave = (if (linkExistingGroup) ((linkedGroupId != null && userGroups.any { it.id == linkedGroupId }) || pendingCompositeGroup != null) else sourcePackage != null && newlyChosen.isNotEmpty()) && (!linkExistingGroup || newlyChosen.isEmpty() || needsNewGroupName) && (!routine || recurrence != null) && activeUntilValid && scheduledAtValid && (!needsNewGroupName || (groupNameConfirmed && selectedGroupName.isNotBlank()))
    val saveBlockReason = when {
        linkExistingGroup && linkedGroupId == null && pendingCompositeGroup == null -> "اختر مجموعة محفوظة أو أنشئ مجموعة جديدة."
        linkExistingGroup && newlyChosen.isNotEmpty() && !needsNewGroupName -> "ألغِ تحديد الأذكار الفردية قبل ربط المجموعة."
        !linkExistingGroup && sourcePackage == null -> "تعذر تحميل موسوعة الأذكار V11."
        !linkExistingGroup && chosen.isEmpty() -> "حدد ذكرًا واحدًا على الأقل."
        !linkExistingGroup && newlyChosen.isEmpty() -> "كل المواضع المحددة محفوظة بالفعل في هذه المجموعة ✓. اختر أذكارًا جديدة أو غيّر المجموعة."
        !scheduledAtValid -> "اختر وقتًا صحيحًا بصيغة AM / PM."
        !activeUntilValid -> "تاريخ نهاية التكرار غير صالح."
        routine && recurrence == null && routineKind == AdhkarRoutineKind.WEEKLY -> "اختر يومًا واحدًا على الأقل للتكرار الأسبوعي."
        routine && recurrence == null && routineKind == AdhkarRoutineKind.MONTHLY -> "أدخل أيامًا صحيحة من 1 إلى 31."
        else -> null
    }
    fun openScheduledTimePicker() {
        val initial = runCatching { LocalTime.parse(scheduledAtText) }.getOrDefault(LocalTime.of(7, 30))
        android.app.TimePickerDialog(
            context,
            { _, hour, minute -> scheduledAtText = "%02d:%02d".format(java.util.Locale.US, hour, minute) },
            initial.hour,
            initial.minute,
            false
        ).show()
    }

    if (createSelectedGroupOpen) {
        val selectedCanonicalDhikrIds = chosen.mapNotNull { canonical[it.dhikrId]?.id }.distinct()
        AlertDialog(
            onDismissRequest = { createSelectedGroupOpen = false },
            title = { Text("حفظ الأذكار في مجموعة جديدة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = selectedGroupName,
                        onValueChange = { selectedGroupName = it.take(80) },
                        label = { Text("اسم المجموعة") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "${selectedCanonicalDhikrIds.size} ذكرًا فريدًا. سيُحفظ كل ذكر مرة واحدة بمعرّفه الأصلي، ويمكن استخدام المجموعة في الخطة دون نسخ المحتوى.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = selectedGroupName.isNotBlank() && selectedCanonicalDhikrIds.isNotEmpty(),
                    onClick = {
                        pendingCompositeGroup = NewCompositeGroupDraft(
                            name = selectedGroupName.trim(),
                            includedGroupIds = emptyList(),
                            dhikrIds = selectedCanonicalDhikrIds
                        )
                        linkedGroupId = null
                        linkExistingGroup = true
                        selected.clear()
                        createSelectedGroupOpen = false
                    }
                ) { Text("إنشاء وربط بالخطة") }
            },
            dismissButton = { TextButton(onClick = { createSelectedGroupOpen = false }) { Text("إلغاء") } }
        )
    }

    if (createCompositeGroupOpen) {
        AlertDialog(
            onDismissRequest = { createCompositeGroupOpen = false },
            title = { Text("إنشاء مجموعة أذكار مركبة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = compositeGroupName,
                        onValueChange = { compositeGroupName = it.take(80) },
                        label = { Text("اسم المجموعة") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("اختر المجموعات التي ستضمها. سيظل كل محتوى في مجموعته الأصلية، ويُزال تكرار الذكر عند العرض.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 240.dp)) {
                        items(userGroups, key = { it.id }) { group ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    compositeGroupSelection = if (group.id in compositeGroupSelection) compositeGroupSelection - group.id else compositeGroupSelection + group.id
                                }.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = group.id in compositeGroupSelection,
                                    onCheckedChange = { checked ->
                                        compositeGroupSelection = if (checked) compositeGroupSelection + group.id else compositeGroupSelection - group.id
                                    }
                                )
                                Text(group.name, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = compositeGroupName.isNotBlank() && compositeGroupSelection.isNotEmpty(),
                    onClick = {
                        val orderedIds = compositeGroupSelection.filter { id -> userGroups.any { it.id == id } }
                        pendingCompositeGroup = NewCompositeGroupDraft(compositeGroupName.trim(), orderedIds)
                        linkedGroupId = null
                        linkExistingGroup = true
                        createCompositeGroupOpen = false
                    }
                ) { Text("اعتماد المجموعة") }
            },
            dismissButton = { TextButton(onClick = { createCompositeGroupOpen = false }) { Text("إلغاء") } }
        )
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
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("طريقة الإضافة للخطة", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(selected = !linkExistingGroup, onClick = { linkExistingGroup = false; linkedGroupId = null }, label = { Text("اختيار أذكار") })
                            FilterChip(selected = linkExistingGroup, onClick = { linkExistingGroup = true }, label = { Text("اختيار مجموعات") })
                        }
                        if (linkExistingGroup) {
                            Text("الرابط يحفظ معرّف المجموعة فقط؛ محتوياتها تُقرأ من المجموعة الأصلية دائمًا، وتحديثها ينعكس هنا دون نسخ أو تكرار.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 180.dp)) {
                                items(userGroups, key = { it.id }) { group ->
                                    FilterChip(selected = linkedGroupId == group.id, onClick = { linkedGroupId = group.id; pendingCompositeGroup = null }, label = { Text(group.name) })
                                }
                            }
                            TextButton(onClick = {
                                compositeGroupName = ""
                                compositeGroupSelection = emptyList()
                                createCompositeGroupOpen = true
                            }) { Text("إنشاء مجموعة مركبة جديدة") }
                            pendingCompositeGroup?.let { draft ->
                                Text(if (draft.dhikrIds.isNotEmpty()) "مجموعة جديدة: ${draft.name} • ${draft.dhikrIds.size} ذكر" else "مجموعة مركبة: ${draft.name} • ${draft.includedGroupIds.size} مجموعات مضمومة", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                            }
                        } else if (sourcePackage != null) {
                            Text("المجموعة الجديدة: ${selectedGroupName}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if (linkExistingGroup) {
                    Text("ستُضاف المجموعة كرابط واحد قابل للفتح؛ لا تُنسخ عناصرها إلى الخطة.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                } else if (sourcePackage == null) {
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
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf(
                            AdhkarBrowseFilter.MORNING to "أذكار الصباح",
                            AdhkarBrowseFilter.EVENING to "أذكار المساء"
                        ).forEach { (period, label) ->
                            Surface(
                                modifier = Modifier.weight(1f).clickable { filter = period },
                                shape = RoundedCornerShape(15.dp),
                                color = if (filter == period) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                tonalElevation = 0.dp,
                                shadowElevation = 0.dp,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = if (filter == period) .58f else .20f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 13.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(if (filter == period) "محدد" else "اضغط للعرض", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        FilterChip(selected = filter == AdhkarBrowseFilter.AFTER_PRAYER, onClick = { filter = AdhkarBrowseFilter.AFTER_PRAYER }, label = { Text("بعد الصلاة") })
                        FilterChip(selected = filter == AdhkarBrowseFilter.GENERAL, onClick = { filter = AdhkarBrowseFilter.GENERAL }, label = { Text("الأوراد العامة") })
                        FilterChip(selected = filter == AdhkarBrowseFilter.ALL, onClick = { filter = AdhkarBrowseFilter.ALL }, label = { Text("الكل") })
                    }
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
                                val allSectionSelected = sectionPlacements.all { selected[it.id] == true || isExistingInSelectedGroup(it) }
                                val sectionExpanded = expandedSections[sectionKey] != false
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = .30f))
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth()
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .32f))
                                                .padding(horizontal = 10.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = allSectionSelected,
                                                onCheckedChange = { checked -> sectionPlacements.forEach { selected[it.id] = checked } }
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(sectionTitle, style = MaterialTheme.typography.titleSmall)
                                                Text(
                                                    "${sectionPlacements.size} ذكرًا • ${sectionPlacements.count { selected[it.id] == true || isExistingInSelectedGroup(it) }} محدد",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            TextButton(onClick = { expandedSections[sectionKey] = !sectionExpanded }) {
                                                Text(if (sectionExpanded) "طي" else "فتح")
                                            }
                                        }
                                        if (sectionExpanded) {
                                            val subgroupGroups = sectionPlacements.groupBy { it.subgroupId ?: "direct" }
                                            Column(
                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalArrangement = Arrangement.spacedBy(7.dp)
                                            ) {
                                                subgroupGroups.forEach { (subgroupId, subgroupPlacements) ->
                                                    val subgroupTitle = subgroupPlacements.first().subgroupTitleAr?.takeIf(String::isNotBlank)
                                                        ?: "أذكار المجموعة"
                                                    val subgroupKey = "$sectionKey::$subgroupId"
                                                    val subgroupExpanded = expandedSubgroups[subgroupKey] == true
                                                    val allSubgroupSelected = subgroupPlacements.all { selected[it.id] == true || isExistingInSelectedGroup(it) }
                                                    Surface(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        shape = RoundedCornerShape(15.dp),
                                                        color = MaterialTheme.colorScheme.surface,
                                                        tonalElevation = 0.dp,
                                                        shadowElevation = 0.dp,
                                                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = .22f))
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp),
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Checkbox(
                                                                    checked = allSubgroupSelected,
                                                                    onCheckedChange = { checked -> subgroupPlacements.forEach { selected[it.id] = checked } }
                                                                )
                                                                Column(modifier = Modifier.weight(1f)) {
                                                                    Text(subgroupTitle, style = MaterialTheme.typography.bodyMedium)
                                                                    Text(
                                                                        "${subgroupPlacements.size} ذكر • ${subgroupPlacements.count { selected[it.id] == true || isExistingInSelectedGroup(it) }} محدد",
                                                                        style = MaterialTheme.typography.labelSmall,
                                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                    )
                                                                }
                                                                TextButton(onClick = { expandedSubgroups[subgroupKey] = !subgroupExpanded }) {
                                                                    Text(if (subgroupExpanded) "طي" else "عرض")
                                                                }
                                                            }
                                                            if (subgroupExpanded) {
                                                                Column(
                                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 2.dp),
                                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                                ) {
                                                                    subgroupPlacements.forEach placementLoop@ { placement ->
                                                                        val item = canonical[placement.dhikrId] ?: return@placementLoop
                                                                        val isSelected = selected[placement.id] == true || isExistingInSelectedGroup(placement)
                                                                        Surface(
                                                                            modifier = Modifier.fillMaxWidth(),
                                                                            shape = RoundedCornerShape(13.dp),
                                                                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = .42f)
                                                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .28f),
                                                                            tonalElevation = 0.dp,
                                                                            shadowElevation = 0.dp,
                                                                            border = androidx.compose.foundation.BorderStroke(
                                                                                1.dp,
                                                                                MaterialTheme.colorScheme.primary.copy(alpha = if (isSelected) .48f else .16f)
                                                                            )
                                                                        ) {
                                                                            Column(
                                                                                modifier = Modifier.fillMaxWidth().padding(9.dp),
                                                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                                                            ) {
                                                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                                                    Checkbox(
                                                                                        checked = isSelected,
                                                                                        onCheckedChange = { checked -> selected[placement.id] = checked }
                                                                                    )
                                                                                    Text(item.titleAr, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                                                                    Surface(
                                                                                        shape = RoundedCornerShape(9.dp),
                                                                                        color = MaterialTheme.colorScheme.primaryContainer,
                                                                                        tonalElevation = 0.dp,
                                                                                        shadowElevation = 0.dp,
                                                                                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = .34f))
                                                                                    ) {
                                                                                        Text(
                                                                                            "×${placement.repetition.defaultCount?.takeIf { it > 0 } ?: 1}",
                                                                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                                                                            style = MaterialTheme.typography.labelLarge,
                                                                                            color = MaterialTheme.colorScheme.primary,
                                                                                            fontWeight = FontWeight.Bold
                                                                                        )
                                                                                    }
                                                                                }
                                                                                Text(item.bodyAr, modifier = Modifier.padding(start = 42.dp), style = MaterialTheme.typography.bodySmall, maxLines = 3)
                                                                                val sourceCountText = placement.repetition.sourceTextAr ?: placement.repetition.noteAr
                                                                                if (!sourceCountText.isNullOrBlank()) {
                                                                                    Text(
                                                                                        "العدد في المصدر: $sourceCountText",
                                                                                        modifier = Modifier.padding(start = 42.dp),
                                                                                        style = MaterialTheme.typography.labelSmall,
                                                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                                    )
                                                                                }
                                                                                if (isExistingInSelectedGroup(placement)) {
                                                                                    Text(
                                                                                        "موجود بالفعل في المجموعة — لن يُضاف مرة أخرى",
                                                                                        modifier = Modifier.padding(start = 42.dp),
                                                                                        style = MaterialTheme.typography.labelSmall,
                                                                                        color = MaterialTheme.colorScheme.tertiary
                                                                                    )
                                                                                }
                                                                                Text(
                                                                                    editorialStatusLabel(item.editorialStatus),
                                                                                    modifier = Modifier.padding(start = 42.dp),
                                                                                    style = MaterialTheme.typography.labelSmall,
                                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                                )
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                            Box(
                                                                modifier = Modifier.fillMaxWidth().height(3.dp)
                                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = .16f))
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        Box(
                                            modifier = Modifier.fillMaxWidth().height(3.dp)
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = .20f))
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Text("مجموعة الأذكار التي ستُضاف إليها", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "اختر مجموعة محفوظة مثل الصباح أو المساء أو مجموعاتك اليومية. كارت العرض يفتح محتويات المجموعة دون تغيير الاختيار.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        userGroups.forEach { group ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier.weight(2.2f).clickable { selectedGroupId = group.id },
                                    shape = RoundedCornerShape(17.dp),
                                    color = if (selectedGroupId == group.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp,
                                    border = androidx.compose.foundation.BorderStroke(
                                        if (selectedGroupId == group.id) 1.7.dp else 1.dp,
                                        MaterialTheme.colorScheme.primary.copy(alpha = if (selectedGroupId == group.id) .62f else .20f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 13.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text((if (group.parentId != null) "↳ " else "") + group.name, style = MaterialTheme.typography.titleSmall)
                                            Text("${userGroupTree?.let { UserDhikrGroupTreeSelection.resolveDhikrIdsInDisplayOrder(
                                    it,
                                    setOf(group.id),
                                    canonicalIdFor = { memberId ->
                                        sourcePackage?.placements?.firstOrNull { placement -> placement.id == memberId }?.dhikrId ?: memberId
                                    }
                                ).size } ?: group.dhikrIds.size} ذكر محفوظ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text(if (selectedGroupId == group.id) "محدد ✓" else "اختيار", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Surface(
                                    modifier = Modifier.weight(1f).clickable {
                                        previewUserGroupId = if (previewUserGroupId == group.id) null else group.id
                                    },
                                    shape = RoundedCornerShape(17.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = .20f))
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 11.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text("◉", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                                        Text(if (previewUserGroupId == group.id) "إخفاء العرض" else "عرض المجموعة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                            if (previewUserGroupId == group.id) {
                                val resolvedGroupIds = userGroupTree?.let {
                                    UserDhikrGroupTreeSelection.resolveDhikrIdsInDisplayOrder(
                                        it,
                                        setOf(group.id),
                                        canonicalIdFor = { memberId ->
                                            sourcePackage?.placements?.firstOrNull { placement -> placement.id == memberId }?.dhikrId
                                                ?: memberId
                                        }
                                    )
                                }.orEmpty()
                                val previewItems = resolvedGroupIds.mapNotNull { canonicalId ->
                                    canonical[canonicalId]?.let { canonicalId to it }
                                }
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(15.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .55f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = .18f))
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(11.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("محتويات ${group.name}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                        if (previewItems.isEmpty()) {
                                            Text("المجموعة فارغة حاليًا أو تحتوي على مواضع غير موجودة في حزمة V11 الحالية.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        } else {
                                            TextButton(onClick = {
                                                resolvedGroupIds.forEach { canonicalId ->
                                                    sourcePackage?.placements?.firstOrNull { it.dhikrId == canonicalId }?.let { placement ->
                                                        selected[placement.id] = true
                                                    }
                                                }
                                                selectedGroupId = group.id
                                            }) { Text("إضافة محتويات المجموعة للخطة") }
                                            previewItems.take(8).forEachIndexed { index, (_, item) ->
                                                Text("${index + 1}. ${item.titleAr}", style = MaterialTheme.typography.bodySmall)
                                            }
                                            if (previewItems.size > 8) Text("و${previewItems.size - 8} أذكار أخرى…", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                        FilterChip(
                            selected = selectedGroupId == null,
                            onClick = { selectedGroupId = null },
                            label = { Text("بدون مجموعة") }
                        )
                    }
                    Text(
                        "سيُحفظ الذكر داخل المجموعة المختارة، ويظل عدّاده مستقلًا عن ظهوره في مجموعة أخرى.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("فترة الذكر في الخطة", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "أذكار الصباح والمساء تُحفظ تلقائيًا في فترتها الأصلية. الاختيار أدناه يُستخدم للأوراد العامة وما لا يرتبط بفترة.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        FilterChip(selected = schedulePlacement == PlanPlacement.MORNING, onClick = { schedulePlacement = PlanPlacement.MORNING }, label = { Text("صباحًا") })
                        FilterChip(selected = schedulePlacement == PlanPlacement.EVENING, onClick = { schedulePlacement = PlanPlacement.EVENING }, label = { Text("مساءً") })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        FilterChip(selected = schedulePlacement == PlanPlacement.THROUGHOUT_DAY, onClick = { schedulePlacement = PlanPlacement.THROUGHOUT_DAY }, label = { Text("على مدار اليوم") })
                        FilterChip(selected = schedulePlacement == PlanPlacement.UNSPECIFIED, onClick = { schedulePlacement = PlanPlacement.UNSPECIFIED }, label = { Text("بدون فترة") })
                    }
                    OutlinedTextField(
                        value = scheduledAtDisplay,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().clickable { openScheduledTimePicker() },
                        singleLine = true,
                        label = { Text("موعد التنفيذ (اختياري)") },
                        placeholder = { Text("اضغط في أي مكان لاختيار الساعة") },
                        trailingIcon = { TextButton(onClick = { openScheduledTimePicker() }) { Text("اختيار الساعة") } },
                        isError = scheduledAtText.isNotBlank() && !scheduledAtValid
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("الوقت يظهر بنظام AM / PM، ويُحفظ داخليًا بصيغة 24 ساعة.", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        if (scheduledAtText.isNotBlank()) TextButton(onClick = { scheduledAtText = "" }) { Text("مسح الوقت") }
                    }
                    if (!scheduledAtValid) Text("الوقت المحفوظ غير صالح؛ اختره من الساعة مرة أخرى.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    if (chosen.any { it.repetition.defaultCount == null }) {
                        Text(
                            "أي ذكر لا يحدد المصدر عدد تكراره يظهر بالعدد الافتراضي ×1.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text("جدولة الظهور", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        FilterChip(selected = !routine, onClick = { routine = false }, label = { Text("مرة واحدة") })
                        FilterChip(selected = routine && routineKind == AdhkarRoutineKind.DAILY, onClick = { routine = true; routineKind = AdhkarRoutineKind.DAILY }, label = { Text("يومي") })
                        FilterChip(selected = routine && routineKind == AdhkarRoutineKind.WEEKLY, onClick = { routine = true; routineKind = AdhkarRoutineKind.WEEKLY }, label = { Text("أسبوعي") })
                        FilterChip(selected = routine && routineKind == AdhkarRoutineKind.MONTHLY, onClick = { routine = true; routineKind = AdhkarRoutineKind.MONTHLY }, label = { Text("شهري") })
                        FilterChip(selected = routine && routineKind == AdhkarRoutineKind.YEARLY, onClick = { routine = true; routineKind = AdhkarRoutineKind.YEARLY }, label = { Text("سنوي") })
                    }
                    Text(
                        if (routine) "سيظهر وفق التكرار الذي تحدده." else "سيظهر مرة واحدة في التاريخ المحدد.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (routine) {
                        OutlinedTextField(
                            value = activeUntilText,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("آخر تاريخ للتكرار (اختياري، YYYY-MM-DD)") },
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
                            FilterChip(selected = routineKind == AdhkarRoutineKind.DAILY, onClick = { routineKind = AdhkarRoutineKind.DAILY }, label = { Text("يومي") })
                            FilterChip(selected = routineKind == AdhkarRoutineKind.WEEKLY, onClick = { routineKind = AdhkarRoutineKind.WEEKLY }, label = { Text("أسبوعي") })
                            FilterChip(selected = routineKind == AdhkarRoutineKind.MONTHLY, onClick = { routineKind = AdhkarRoutineKind.MONTHLY }, label = { Text("شهري") })
                            FilterChip(selected = routineKind == AdhkarRoutineKind.YEARLY, onClick = { routineKind = AdhkarRoutineKind.YEARLY }, label = { Text("سنوي") })
                        }
                        when (routineKind) {
                            AdhkarRoutineKind.DAILY -> Text("يتكرر يوميًا ابتداءً من " + activeDate + ".", style = MaterialTheme.typography.bodySmall)
                            AdhkarRoutineKind.WEEKLY -> {
                                val weeklyDays = listOf(
                                    DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY,
                                    DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY,
                                    DayOfWeek.FRIDAY
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    listOf(weeklyDays.take(4), weeklyDays.drop(4)).forEach { rowDays ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            rowDays.forEach { day ->
                                                FilterChip(
                                                    selected = day in weekdays,
                                                    onClick = { weekdays = if (day in weekdays) weekdays - day else weekdays + day },
                                                    label = { Text(adhkarDayLabel(day)) }
                                                )
                                            }
                                        }
                                    }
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
                                "يتكرر سنويًا في " + (initialRecurrence as? PlanRecurrence.Yearly)?.let { "${it.dayOfMonth}/${it.month}" }
                                    .orEmpty().ifBlank { "${activeDate.dayOfMonth}/${activeDate.monthValue}" } + ".",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    } else {
                        Text(
                            (initialRecurrence as? PlanRecurrence.Once)?.let { "موعد الظهور المحفوظ: ${it.date}." }
                                ?: "موعد واحد في هذا التاريخ دون تكرار.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Column(horizontalAlignment = Alignment.End) {
                saveError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                if (!canSave && saveError == null) {
                    saveBlockReason?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
                TextButton(enabled = canSave, onClick = {
                    if (linkExistingGroup && !needsNewGroupName) {
                        saveError = onSave(emptyList(), schedulePlacement, scheduledAt, recurrence, activeUntil, linkedGroupId, pendingCompositeGroup)
                        return@TextButton
                    }
                    if (needsNewGroupName) {
                        val groupDraft = NewCompositeGroupDraft(
                            name = selectedGroupName.trim(),
                            includedGroupIds = pendingCompositeGroup?.includedGroupIds
                                ?: linkedGroupId?.let { listOf(it) }
                                ?: selectedGroupId?.let { listOf(it) }.orEmpty(),
                            dhikrIds = chosen.mapNotNull { canonical[it.dhikrId]?.id }.distinct()
                        )
                        saveError = onSave(emptyList(), schedulePlacement, scheduledAt, recurrence, activeUntil, null, groupDraft)
                        return@TextButton
                    }
                    if (linkExistingGroup) {
                        saveError = onSave(emptyList(), schedulePlacement, scheduledAt, recurrence, activeUntil, linkedGroupId, pendingCompositeGroup)
                        return@TextButton
                    }
                    // Existing checked placements stay visible but are never re-saved.
                    val result = newlyChosen.map { placement ->
                        SelectedAdhkarPlacement(
                            content = canonical.getValue(placement.dhikrId),
                            placement = placement,
                            targetCountOverride = initialCountOverrides[placement.id],
                            adhkarGroupId = selectedGroupId
                        )
                    }
                    if (needsNewGroupName) {
                        val groupDraft = NewCompositeGroupDraft(
                            name = selectedGroupName.trim(),
                            includedGroupIds = selectedGroupId?.let(::listOf).orEmpty(),
                            dhikrIds = chosen.mapNotNull { canonical[it.dhikrId]?.id }.distinct()
                        )
                        saveError = onSave(emptyList(), schedulePlacement, scheduledAt, recurrence, activeUntil, null, groupDraft)
                    } else {
                        saveError = onSave(result, schedulePlacement, scheduledAt, recurrence, activeUntil, null, null)
                    }
                }) { Text(if (linkExistingGroup) "حفظ وربط المجموعة" else "حفظ الأذكار المحددة") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
    if (needsNewGroupName && !groupNameConfirmed) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("إنشاء مجموعة أذكار") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ابدأ باسم المجموعة. بعد اعتماد الاسم ستظهر لك قائمة الأذكار لاختيار ما تريد إضافته.")
                    OutlinedTextField(
                        value = selectedGroupName,
                        onValueChange = { selectedGroupName = it.take(80) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("اسم المجموعة") },
                        placeholder = { Text("مثال: أذكار السفر") }
                    )
                }
            },
            confirmButton = {
                TextButton(enabled = selectedGroupName.isNotBlank(), onClick = { groupNameConfirmed = true; compositeGroupName = selectedGroupName.trim() }) {
                    Text("اعتماد الاسم")
                }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
        )
    }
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
