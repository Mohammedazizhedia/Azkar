package ai.bfb.azkar.ui.groups

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Rect
import ai.bfb.azkar.ui.reorder.unifiedAdhkarDragHandle
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.bfb.azkar.data.groups.SharedPreferencesUserDhikrGroupRepository
import ai.bfb.azkar.AdhkarGroupMemberOption
import ai.bfb.azkar.AdhkarGroupMemberPicker
import ai.bfb.azkar.AdhkarSourceGroupOption
import ai.bfb.azkar.domain.groups.UserDhikrGroup
import ai.bfb.azkar.domain.groups.UserDhikrGroupManagementController
import ai.bfb.azkar.domain.groups.UserDhikrGroupTree
import ai.bfb.azkar.domain.groups.UserDhikrSourceSelection
import ai.bfb.azkar.domain.groups.UserDhikrSourceSelectionOperations
import ai.bfb.azkar.domain.groups.UserDhikrSourceSelectionResolver
import java.util.UUID

/**
 * The single owner UI for user-created dhikr groups. Selection surfaces only
 * browse this tree; all mutations are routed through the V2 controller here.
 */
@Composable
internal fun UserDhikrGroupManagementPanel(
    dhikrOptions: List<AdhkarGroupMemberOption>,
    sourceGroups: List<AdhkarSourceGroupOption> = emptyList(),
    onTreeChanged: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    // Source indexes may contain repeated projections of the same V13 group.
    // Keep stable unique keys so the editor LazyColumn cannot crash on duplicate keys.
    val uniqueSourceGroups = remember(sourceGroups) { sourceGroups.distinctBy { it.id } }
    val controller = remember(context) {
        UserDhikrGroupManagementController(
            SharedPreferencesUserDhikrGroupRepository(context.applicationContext)
        )
    }
    val initial = remember(controller) { runCatching { controller.load() } }
    var tree by remember(controller) { mutableStateOf(initial.getOrNull() ?: UserDhikrGroupTree(emptyList())) }
    var error by remember(controller) { mutableStateOf(initial.exceptionOrNull()?.message) }
    var expanded by remember { mutableStateOf<Set<String>>(emptySet()) }
    var groupSearch by remember { mutableStateOf("")}
    var editingGroup by remember { mutableStateOf<UserDhikrGroup?>(null) }
    var groupName by remember { mutableStateOf("") }
    var groupDescription by remember { mutableStateOf("") }
    var groupColor by remember { mutableStateOf("#2F8F78") }
    var memberOrder by remember { mutableStateOf<List<String>>(emptyList()) }
    val groupColorOptions = listOf("#2F8F78", "#3976B8", "#8B68B8", "#C16C83", "#C18A43", "#568A62", "#477E91", "#6D7788")
    var groupEditorOpen by remember { mutableStateOf(false) }
    var sourceSelections by remember { mutableStateOf<List<UserDhikrSourceSelection>>(emptyList()) }
    var expandedSourceGroupIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var expandedSourceSubgroupKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    var effectiveMemberOrder by remember { mutableStateOf<List<String>>(emptyList()) }
    var memberSelection by remember { mutableStateOf<Set<String>>(emptySet()) }
    var pendingDelete by remember { mutableStateOf<UserDhikrGroup?>(null) }
    val groupBounds = remember { mutableStateMapOf<String, Rect>() }
    val groupListState = rememberLazyListState()
    var groupListViewport by remember { mutableStateOf(0f to 0f) }
    val latestTree by rememberUpdatedState(tree)
    val visibleGroups = remember(tree.groups, groupSearch) {
        val query = groupSearch.trim()
        val ordered = tree.groups.sortedBy { it.position }
        if (query.isBlank()) ordered else ordered.filter { group ->
            group.name.contains(query, ignoreCase = true) || group.description.contains(query, ignoreCase = true)
        }
    }

    fun refresh() {
        runCatching { controller.load() }
            .onSuccess { tree = it; error = null; onTreeChanged() }
            .onFailure { error = it.message ?: "تعذرت قراءة مجموعات الأذكار" }
    }
    fun mutate(action: () -> UserDhikrGroupTree): Boolean {
        var saved = false
        runCatching(action)
            .onSuccess { tree = it; error = null; onTreeChanged(); saved = true }
            .onFailure {
                error = it.message ?: "تعذر حفظ التغيير"
                Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            }
        return saved
    }
    fun resolveSelectedSourceIds(
        selections: List<UserDhikrSourceSelection>,
        directIds: List<String>
    ): List<String> = UserDhikrSourceSelectionResolver.resolveOrderedIds(
        selections = selections,
        directDhikrIds = directIds
    ) { selection ->
        val group = uniqueSourceGroups.singleOrNull { it.id == selection.groupId }
            ?: return@resolveOrderedIds null
        if (selection.subgroupId == null) group.itemIds
        else group.subgroups.singleOrNull { it.id == selection.subgroupId }?.itemIds
    }

    fun orderedDirectIds(): List<String> =
        memberOrder.filter { it in memberSelection } + (memberSelection - memberOrder.toSet()).toList()

    fun setSourceGroupChecked(source: AdhkarSourceGroupOption, checked: Boolean) {
        val sourceIds = source.itemIds.toSet()
        sourceSelections = if (checked) {
            UserDhikrSourceSelectionOperations.setSelected(
                sourceSelections, UserDhikrSourceSelection(source.id), true
            )
        } else {
            sourceSelections.filterNot { it.groupId == source.id }
        }
        memberSelection = memberSelection - sourceIds
        memberOrder = memberOrder.filterNot { it in sourceIds }
    }

    fun setSourceSubgroupChecked(
        source: AdhkarSourceGroupOption,
        subgroup: ai.bfb.azkar.AdhkarSourceSubgroupOption,
        checked: Boolean
    ) {
        val subgroupIds = subgroup.itemIds.toSet()
        val parentSelected = sourceSelections.any { it.groupId == source.id && it.subgroupId == null }
        if (parentSelected) {
            // Convert the parent reference into explicit remaining members so the
            // user can include or exclude one child subgroup without losing siblings.
            val remainingParentIds = source.itemIds.filterNot { it in subgroupIds }
            memberSelection = (memberSelection - source.itemIds.toSet()) + remainingParentIds
            memberOrder = memberOrder.filterNot { it in source.itemIds.toSet() } + remainingParentIds
            sourceSelections = sourceSelections.filterNot { it.groupId == source.id } +
                (if (checked) listOf(UserDhikrSourceSelection(source.id, subgroup.id)) else emptyList())
        } else {
            sourceSelections = if (checked) {
                UserDhikrSourceSelectionOperations.setSelected(
                    sourceSelections, UserDhikrSourceSelection(source.id, subgroup.id), true
                )
            } else {
                sourceSelections.filterNot { it.groupId == source.id && it.subgroupId == subgroup.id }
            }
            memberSelection = memberSelection - subgroupIds
            memberOrder = memberOrder.filterNot { it in subgroupIds }
        }
    }

    fun setSourceItemChecked(
        source: AdhkarSourceGroupOption,
        scopeIds: List<String>,
        itemId: String,
        checked: Boolean
    ) {
        val scope = scopeIds.toSet()
        val selectedSourceScope = sourceSelections.firstOrNull { selection ->
            selection.groupId == source.id &&
                (selection.subgroupId == null ||
                    source.subgroups.any { it.id == selection.subgroupId && itemId in it.itemIds && scope == it.itemIds.toSet() })
        }
        if (selectedSourceScope != null) {
            val selectedIds = if (selectedSourceScope.subgroupId == null) source.itemIds.toSet()
                else source.subgroups.first { it.id == selectedSourceScope.subgroupId }.itemIds.toSet()
            val remaining = selectedIds - itemId
            sourceSelections = sourceSelections.filterNot { it == selectedSourceScope }
            val selectedAddition = if (checked) setOf(itemId) else emptySet()
            val orderedAddition = if (checked) listOf(itemId) else emptyList()
            memberSelection = (memberSelection - selectedIds) + remaining + selectedAddition
            memberOrder = memberOrder.filterNot { it in selectedIds } + remaining + orderedAddition
        } else {
            memberSelection = if (checked) memberSelection + itemId else memberSelection - itemId
            memberOrder = if (checked) (memberOrder + itemId).distinct() else memberOrder - itemId
        }
    }

    val memberResolution = remember(sourceSelections, memberSelection, memberOrder, uniqueSourceGroups) {
        runCatching { resolveSelectedSourceIds(sourceSelections, orderedDirectIds()) }
    }
    val resolvedMemberIds = memberResolution.getOrDefault(emptyList())
    val memberResolutionError = memberResolution.exceptionOrNull()?.message
    val finalMemberOrder = (
        effectiveMemberOrder.filter { it in resolvedMemberIds } +
            resolvedMemberIds.filterNot { it in effectiveMemberOrder }
        ).distinct()

    fun groupDragModifier(groupId: String): Modifier {
        val orderedIds = latestTree.groups.sortedBy { it.position }.map { it.id }
        return Modifier.unifiedAdhkarDragHandle(
            itemId = groupId,
            handleCenter = groupBounds[groupId]?.center?.y ?: 0f,
            targetIds = orderedIds,
            resolveTarget = { draggedCenterY ->
                orderedIds.asSequence().mapNotNull { id ->
                    groupBounds[id]?.let { id to kotlin.math.abs(it.center.y - draggedCenterY) }
                }.minByOrNull { it.second }?.first
            },
            onDrop = { targetId ->
                val currentIds = latestTree.groups.sortedBy { it.position }.map { it.id }
                val reordered = ai.bfb.azkar.domain.groups.UnifiedAdhkarReorderPolicy
                    .moveWithinScope(currentIds, groupId, targetId)
                mutate { controller.reorderGroups(reordered) }
            },
            onTargetChanged = { },
            onAutoScroll = { draggedPosition ->
                val (viewportTop, viewportBottom) = groupListViewport
                val direction = when {
                    draggedPosition < viewportTop + 52f -> -1
                    draggedPosition > viewportBottom - 52f -> 1
                    else -> 0
                }
                if (direction != 0) groupListState.scrollBy(direction * 10f)
            }
        )
    }

    fun groupBoundsCallback(groupId: String): (Rect) -> Unit = { groupBounds[groupId] = it }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("إدارة مجموعات الأذكار", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("كل مجموعة تُركّب من مجموعات V13 ومجموعاتها الفرعية، مع إمكانية الإضافة من المكتبة الموحدة.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("عدد المجموعات: ${tree.groups.size}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                TextButton(onClick = { refresh() }) { Text("تحديث") }
            }
        }
        Button(
            onClick = {
                editingGroup = null
                groupName = ""
                groupDescription = ""
                groupColor = "#2F8F78"
                memberSelection = emptySet()
                memberOrder = emptyList()
                sourceSelections = emptyList()
                expandedSourceGroupIds = emptySet()
                effectiveMemberOrder = emptyList()
                expandedSourceGroupIds = emptySet()
                expandedSourceSubgroupKeys = emptySet()
                groupEditorOpen = true
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = error == null && tree.groups.size < SharedPreferencesUserDhikrGroupRepository.MAX_GROUPS
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(7.dp))
            Text("إنشاء مجموعة")
        }
        if (tree.groups.isNotEmpty()) {
            OutlinedTextField(
                value = groupSearch,
                onValueChange = { groupSearch = it.take(80) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("ابحث عن مجموعة بالاسم") }
            )
            Text("المعروض ${visibleGroups.size} من ${tree.groups.size}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        }
        if (error != null) {
            Text(error.orEmpty(), color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
            OutlinedButton(onClick = { refresh() }, modifier = Modifier.fillMaxWidth()) { Text("إعادة المحاولة") }
        } else if (tree.groups.isEmpty()) {
            Text("لا توجد مجموعات بعد. أنشئ مجموعة من مصادر V13 أو من المكتبة الموحدة.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        } else if (visibleGroups.isEmpty()) {
            Text("لا توجد مجموعة بهذا الاسم.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        } else {
            LazyColumn(
                state = groupListState,
                modifier = Modifier.fillMaxWidth().heightIn(max = 410.dp).onGloballyPositioned { coordinates ->
                    val top = coordinates.positionInRoot().y
                    groupListViewport = top to (top + coordinates.size.height)
                },
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(visibleGroups, key = { it.id }) { group ->
                    GroupManagementRow(
                        group = group,
                        subtitle = "${group.dhikrIds.size} ذكر • ${group.sourceSelections.size} مصدر V13",
                        onRename = {
                            editingGroup = group
                            groupName = group.name
                            groupDescription = group.description
                            groupColor = group.colorHex
                            memberSelection = group.directDhikrIds.toSet()
                            memberOrder = group.directDhikrIds
                            sourceSelections = group.sourceSelections
                            expandedSourceGroupIds = emptySet()
                            effectiveMemberOrder = group.dhikrIds
                            expandedSourceGroupIds = emptySet()
                            expandedSourceSubgroupKeys = emptySet()
                            groupEditorOpen = true
                        },
                        onDelete = { pendingDelete = group },
                        dragHandleModifier = groupDragModifier(group.id),
                        onBoundsChanged = groupBoundsCallback(group.id)
                    )
                }
            }
        }
    }

    if (groupEditorOpen) {
        AlertDialog(
            onDismissRequest = { groupEditorOpen = false; editingGroup = null; groupName = ""; memberSelection = emptySet(); memberOrder = emptyList(); sourceSelections = emptyList(); expandedSourceGroupIds = emptySet(); expandedSourceSubgroupKeys = emptySet(); effectiveMemberOrder = emptyList() },
            title = { Text(if (editingGroup != null) "تعديل المجموعة" else "إنشاء مجموعة") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it.take(80) },
                    label = { Text("اسم المجموعة") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = groupDescription,
                    onValueChange = { groupDescription = it.take(240) },
                    label = { Text("وصف اختياري") },
                    minLines = 2,
                    maxLines = 3
                )
                Text("مجموعات الموسوعة V13", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Text("كل الشجرة مطوية افتراضيًا. افتح المجموعة ثم المجموعة الفرعية لعرض الأذكار واختيار المجموعة كاملة أو بعض الأذكار.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 280.dp)) {
                    uniqueSourceGroups.forEach { source ->
                        val wholeSelected = sourceSelections.any { it.groupId == source.id && it.subgroupId == null }
                        val sourceExpanded = source.id in expandedSourceGroupIds
                        item(key = "v13-group:${source.id}") {
                            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = wholeSelected,
                                    onCheckedChange = { checked -> setSourceGroupChecked(source, checked) }
                                )
                                Column(Modifier.weight(1f).clickable {
                                    expandedSourceGroupIds = if (sourceExpanded) expandedSourceGroupIds - source.id else expandedSourceGroupIds + source.id
                                }) {
                                    Text(source.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text("${source.itemIds.size} ذكر • ${source.subgroups.size} مجموعة فرعية", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                }
                                IconButton(onClick = {
                                    expandedSourceGroupIds = if (sourceExpanded) expandedSourceGroupIds - source.id else expandedSourceGroupIds + source.id
                                }) {
                                    Icon(
                                        if (sourceExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (sourceExpanded) "طي المجموعة" else "فتح المجموعة"
                                    )
                                }
                            }
                        }
                        if (sourceExpanded) {
                            source.subgroups.distinctBy { it.id }.forEach { subgroup ->
                                val subgroupKey = "${source.id}::${subgroup.id}"
                                val subgroupExpanded = subgroupKey in expandedSourceSubgroupKeys
                                val subgroupSelected = sourceSelections.any {
                                    it.groupId == source.id && (it.subgroupId == null || it.subgroupId == subgroup.id)
                                }
                                item(key = "v13-subgroup:${source.id}:${subgroup.id}") {
                                    Row(
                                        Modifier.fillMaxWidth().padding(start = 18.dp).padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = subgroupSelected,
                                            onCheckedChange = { checked -> setSourceSubgroupChecked(source, subgroup, checked) }
                                        )
                                        Column(Modifier.weight(1f).clickable {
                                            expandedSourceSubgroupKeys = if (subgroupExpanded) expandedSourceSubgroupKeys - subgroupKey else expandedSourceSubgroupKeys + subgroupKey
                                        }) {
                                            Text(subgroup.name, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                            Text("${subgroup.itemIds.size} ذكر", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                        }
                                        IconButton(onClick = {
                                            expandedSourceSubgroupKeys = if (subgroupExpanded) expandedSourceSubgroupKeys - subgroupKey else expandedSourceSubgroupKeys + subgroupKey
                                        }) {
                                            Icon(
                                                if (subgroupExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = if (subgroupExpanded) "طي المجموعة الفرعية" else "عرض أذكار المجموعة الفرعية"
                                            )
                                        }
                                    }
                                }
                                if (subgroupExpanded) {
                                    val subgroupOptions = dhikrOptions.filter { it.id in subgroup.itemIds }
                                    if (subgroupOptions.isEmpty()) {
                                        item(key = "v13-empty:$subgroupKey") {
                                            Text("محتوى المجموعة الفرعية غير متاح في فهرس V13.", modifier = Modifier.padding(start = 62.dp, top = 3.dp, bottom = 5.dp), color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                                        }
                                    } else {
                                        items(subgroupOptions, key = { "v13-member:$subgroupKey:${it.id}" }) { option ->
                                            val inheritedSelected = wholeSelected || sourceSelections.any {
                                                it.groupId == source.id && it.subgroupId == subgroup.id
                                            }
                                            val checked = inheritedSelected || option.id in memberSelection
                                            Row(
                                                Modifier.fillMaxWidth().padding(start = 48.dp, end = 4.dp, top = 1.dp, bottom = 1.dp)
                                                    .clickable {
                                                        setSourceItemChecked(source, subgroup.itemIds, option.id, !checked)
                                                    },
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Checkbox(
                                                    checked = checked,
                                                    onCheckedChange = { value ->
                                                        setSourceItemChecked(source, subgroup.itemIds, option.id, value)
                                                    }
                                                )
                                                Column(Modifier.weight(1f)) {
                                                    Text(option.title, fontSize = 11.sp)
                                                    if (option.body.isNotBlank()) Text(option.body, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            val subgroupMemberIds = source.subgroups.flatMap { it.itemIds }.toSet()
                            val ungroupedIds = source.itemIds.filterNot { it in subgroupMemberIds }
                            val ungroupedOptions = dhikrOptions.filter { it.id in ungroupedIds }
                            if (ungroupedOptions.isNotEmpty()) {
                                item(key = "v13-ungrouped-label:${source.id}") {
                                    Text("أذكار أخرى داخل المجموعة", modifier = Modifier.padding(start = 38.dp, top = 5.dp), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                items(ungroupedOptions, key = { "v13-direct:${source.id}:${it.id}" }) { option ->
                                    val checked = wholeSelected || option.id in memberSelection
                                    Row(
                                        Modifier.fillMaxWidth().padding(start = 48.dp, end = 4.dp, top = 1.dp, bottom = 1.dp).clickable {
                                            setSourceItemChecked(source, ungroupedIds, option.id, !checked)
                                        },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(checked = checked, onCheckedChange = { setSourceItemChecked(source, ungroupedIds, option.id, it) })
                                        Column(Modifier.weight(1f)) {
                                            Text(option.title, fontSize = 11.sp)
                                            if (option.body.isNotBlank()) Text(option.body, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Text("المكتبة الموحدة — إضافة مباشرة", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                memberResolutionError?.let { Text("تعذر ربط الاختيارات: $it", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                Text("اختر الأذكار الموجودة في المكتبة الموحدة. إنشاء الذكر وتعديله وحذفه يتم من إدارة الأذكار نفسها.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                Text("لون المجموعة", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Text("اختر لونًا واضحًا؛ الإطار يوضح اللون المحدد.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    groupColorOptions.forEach { hex ->
                        val swatch = Color(android.graphics.Color.parseColor(hex))
                        val selectedColor = groupColor.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier.size(40.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .border(
                                    width = if (selectedColor) 3.dp else 1.dp,
                                    color = if (selectedColor) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { groupColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedColor) Text("✓", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
                AdhkarGroupMemberPicker(
                    options = dhikrOptions,
                    selectedIds = memberSelection,
                    onSelectionChange = { next ->
                        val added = next - memberSelection
                        memberOrder = memberOrder.filter { it in next } + added.toList()
                        memberSelection = next
                    },
                    orderedSelectedIds = memberOrder,
                    onReorder = {
                        memberOrder = it
                        effectiveMemberOrder = resolveSelectedSourceIds(sourceSelections, it)
                    },
                    maxHeight = 300
                )
                Text(
                    "المحدد حاليًا: ${resolvedMemberIds.size} ذكر",
                    color = if (resolvedMemberIds.isEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (resolvedMemberIds.isEmpty()) {
                    Text("لا يمكن حفظ مجموعة فارغة. اختر مجموعة من V13 أو ذكرًا من المكتبة الموحدة أولًا.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                }
                Text("ترتيب الأذكار داخل المجموعة", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Text("رتّب الأذكار الناتجة من مجموعات V13 والمكتبة قبل الحفظ.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                if (finalMemberOrder.isEmpty()) {
                    Text("لم يتم اختيار أذكار بعد.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                } else {
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 150.dp)) {
                        items(finalMemberOrder, key = { "final-member:$it" }) { memberId ->
                            val index = finalMemberOrder.indexOf(memberId)
                            val option = dhikrOptions.firstOrNull { it.id == memberId }
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        option?.title?.takeIf { it.isNotBlank() }
                                            ?: option?.body.orEmpty().take(72),
                                        fontSize = 11.sp,
                                        maxLines = 2
                                    )
                                }
                                IconButton(
                                    enabled = index > 0,
                                    onClick = {
                                        val reordered = finalMemberOrder.toMutableList()
                                        val moved = reordered.removeAt(index)
                                        reordered.add(index - 1, moved)
                                        effectiveMemberOrder = reordered
                                    }
                                ) { Icon(Icons.Default.ArrowUpward, contentDescription = "تقديم الذكر") }
                                IconButton(
                                    enabled = index < finalMemberOrder.lastIndex,
                                    onClick = {
                                        val reordered = finalMemberOrder.toMutableList()
                                        val moved = reordered.removeAt(index)
                                        reordered.add(index + 1, moved)
                                        effectiveMemberOrder = reordered
                                    }
                                ) { Icon(Icons.Default.ArrowDownward, contentDescription = "تأخير الذكر") }
                            }
                        }
                    }
                }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = groupName.isNotBlank() && resolvedMemberIds.isNotEmpty(),
                    onClick = {
                        val target = editingGroup
                        val saved = mutate {
                            val now = System.currentTimeMillis()
                            val orderedDirectMembers = orderedDirectIds()
                            val resolvedMembers = resolveSelectedSourceIds(
                                sourceSelections, orderedDirectMembers
                            )
                            val orderedMembers = (
                                finalMemberOrder.filter { it in resolvedMembers } +
                                    resolvedMembers.filterNot { it in finalMemberOrder }
                                ).distinct()
                            controller.saveGroup(
                                groupId = target?.id,
                                newGroupId = UUID.randomUUID().toString(),
                                name = groupName.trim(),
                                description = groupDescription.trim(),
                                colorHex = groupColor,
                                orderedDhikrIds = orderedMembers,
                                nowEpochMillis = now,
                                directDhikrIds = orderedDirectMembers,
                                sourceSelections = sourceSelections
                            )
                        }
                        if (saved) {
                            groupEditorOpen = false
                            editingGroup = null
                            groupName = ""
                            memberSelection = emptySet()
                            memberOrder = emptyList()
                            sourceSelections = emptyList()
                            expandedSourceGroupIds = emptySet()
                            expandedSourceSubgroupKeys = emptySet()
                            effectiveMemberOrder = emptyList()
                        }
                    }
                ) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { groupEditorOpen = false; editingGroup = null; groupName = ""; memberSelection = emptySet(); memberOrder = emptyList(); sourceSelections = emptyList(); expandedSourceGroupIds = emptySet(); effectiveMemberOrder = emptyList() }) { Text("إلغاء") } }
        )
    }


    pendingDelete?.let { group ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("حذف المجموعة؟") },
            text = { Text("سيتم حذف المجموعة من التنظيم فقط. لن تُحذف الأذكار الأصلية أو تقدم العدّ.") },
            confirmButton = {
                TextButton(onClick = {
                    mutate { controller.delete(group.id) }
                    pendingDelete = null
                }) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("احتفاظ") } }
        )
    }
}

@Composable
private fun GroupManagementRow(
    group: UserDhikrGroup,
    subtitle: String,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    dragHandleModifier: Modifier,
    onBoundsChanged: (Rect) -> Unit
) {
    val tint = runCatching { Color(android.graphics.Color.parseColor(group.colorHex)) }
        .getOrDefault(MaterialTheme.colorScheme.primary)
    Row(
        Modifier.fillMaxWidth()
            .onGloballyPositioned { coordinates ->
                val position = coordinates.positionInRoot()
                onBoundsChanged(Rect(position.x, position.y,
                    position.x + coordinates.size.width, position.y + coordinates.size.height))
            }
            .background(tint.copy(alpha = .09f), RoundedCornerShape(12.dp)).padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).clickable(onClick = onRename)) {
            Text(group.name, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        }
        Icon(Icons.Default.DragHandle, contentDescription = "اسحب لترتيب المجموعة",
            modifier = Modifier.size(40.dp).then(dragHandleModifier))
        IconButton(onClick = onRename, modifier = Modifier.size(44.dp)) {
            Icon(Icons.Default.Edit, contentDescription = "تعديل المجموعة")
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
            Icon(Icons.Default.DeleteOutline, contentDescription = "حذف المجموعة")
        }
    }
}
