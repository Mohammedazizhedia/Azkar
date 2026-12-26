package ai.bfb.azkar.ui.groups

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import ai.bfb.azkar.domain.groups.UserDhikrSourceSelectionResolver
import ai.bfb.azkar.domain.personal.PersonalDhikrRecord
import ai.bfb.azkar.domain.personal.PersonalDhikrSourceKind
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
    onAddPersonalDhikr: ((PersonalDhikrRecord) -> Boolean)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val controller = remember(context) {
        UserDhikrGroupManagementController(
            SharedPreferencesUserDhikrGroupRepository(context.applicationContext)
        )
    }
    val initial = remember(controller) { runCatching { controller.load() } }
    var tree by remember(controller) { mutableStateOf(initial.getOrNull() ?: UserDhikrGroupTree(emptyList())) }
    var error by remember(controller) { mutableStateOf(initial.exceptionOrNull()?.message) }
    var expanded by remember { mutableStateOf<Set<String>>(emptySet()) }
    var editingGroup by remember { mutableStateOf<UserDhikrGroup?>(null) }
    var creatingParentId by remember { mutableStateOf<String?>(null) }
    var groupName by remember { mutableStateOf("") }
    var groupDescription by remember { mutableStateOf("") }
    var groupColor by remember { mutableStateOf("#2F8F78") }
    var memberOrder by remember { mutableStateOf<List<String>>(emptyList()) }
    val groupColorOptions = listOf("#2F8F78", "#3976B8", "#8B68B8", "#C16C83", "#C18A43", "#568A62", "#477E91", "#6D7788")
    var groupEditorOpen by remember { mutableStateOf(false) }
    var includedGroupSelection by remember { mutableStateOf<List<String>>(emptyList()) }
    var sourceSelections by remember { mutableStateOf<List<UserDhikrSourceSelection>>(emptyList()) }
    var expandedSourceGroupIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var effectiveMemberOrder by remember { mutableStateOf<List<String>>(emptyList()) }
    var memberSelection by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showNewDhikrDialog by remember { mutableStateOf(false) }
    var newDhikrTitle by remember { mutableStateOf("") }
    var newDhikrText by remember { mutableStateOf("") }
    var newDhikrCount by remember { mutableStateOf("1") }
    var newDhikrNotes by remember { mutableStateOf("") }
    var newDhikrSource by remember { mutableStateOf(PersonalDhikrSourceKind.MANUAL) }
    var newDhikrSourceLabel by remember { mutableStateOf("") }
    var newDhikrAuth by remember { mutableStateOf("") }
    var newDhikrError by remember { mutableStateOf<String?>(null) }
    var pendingDelete by remember { mutableStateOf<UserDhikrGroup?>(null) }
    var reparentMenuId by remember { mutableStateOf<String?>(null) }
    val groupBounds = remember { mutableStateMapOf<String, Rect>() }
    val groupListState = rememberLazyListState()
    var groupListViewport by remember { mutableStateOf(0f to 0f) }
    val latestTree by rememberUpdatedState(tree)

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
    fun orderedSiblings(parentId: String?): List<UserDhikrGroup> =
        tree.groups.filter { it.parentId == parentId }.sortedBy { it.position }

    fun resolveSelectedSourceIds(
        selections: List<UserDhikrSourceSelection>,
        directIds: List<String>
    ): List<String> = UserDhikrSourceSelectionResolver.resolveOrderedIds(
        selections = selections,
        directDhikrIds = directIds
    ) { selection ->
        val group = sourceGroups.singleOrNull { it.id == selection.groupId }
            ?: return@resolveOrderedIds null
        if (selection.subgroupId == null) group.itemIds
        else group.subgroups.singleOrNull { it.id == selection.subgroupId }?.itemIds
    }

    fun orderedDirectIds(): List<String> =
        memberOrder.filter { it in memberSelection } + (memberSelection - memberOrder.toSet()).toList()

    val resolvedMemberIds = remember(sourceSelections, memberSelection, memberOrder, sourceGroups) {
        runCatching { resolveSelectedSourceIds(sourceSelections, orderedDirectIds()) }.getOrDefault(emptyList())
    }
    val finalMemberOrder = (
        effectiveMemberOrder.filter { it in resolvedMemberIds } +
            resolvedMemberIds.filterNot { it in effectiveMemberOrder }
        ).distinct()

    fun groupDragModifier(groupId: String, parentId: String?): Modifier {
        val siblingIds = latestTree.groups.filter { it.parentId == parentId }
            .sortedBy { it.position }.map { it.id }
        return Modifier.unifiedAdhkarDragHandle(
            itemId = groupId,
            handleCenter = groupBounds[groupId]?.center?.y ?: 0f,
            targetIds = siblingIds,
            resolveTarget = { draggedCenterY ->
                siblingIds.asSequence()
                    .mapNotNull { siblingId ->
                        groupBounds[siblingId]?.let { siblingId to kotlin.math.abs(it.center.y - draggedCenterY) }
                    }.minByOrNull { it.second }?.first
            },
            onDrop = { targetId ->
                val currentIds = latestTree.groups.filter { it.parentId == parentId }
                    .sortedBy { it.position }.map { it.id }
                val reordered = ai.bfb.azkar.domain.groups.UnifiedAdhkarReorderPolicy
                    .moveWithinScope(currentIds, groupId, targetId)
                mutate { controller.reorderSiblings(parentId, reordered) }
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
                Text("إدارة الأذكار والمجموعات", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("أنشئ مجموعات رئيسية وفرعية، ثم أدرج الأذكار داخل كل مجموعة.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
            Text("${tree.groups.size}/100", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        }
        Button(
            onClick = {
                editingGroup = null
                creatingParentId = null
                groupName = ""
                groupDescription = ""
                groupColor = "#2F8F78"
                memberSelection = emptySet()
                memberOrder = emptyList()
                includedGroupSelection = emptyList()
                sourceSelections = emptyList()
                expandedSourceGroupIds = emptySet()
                effectiveMemberOrder = emptyList()
                groupEditorOpen = true
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = error == null && tree.groups.size < SharedPreferencesUserDhikrGroupRepository.MAX_GROUPS
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(7.dp))
            Text("إنشاء مجموعة رئيسية")
        }
        if (error != null) {
            Text("تعذر تحميل المجموعات أو حفظها. لم يتم تجاوز الخطأ أو استبدال البيانات.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
            OutlinedButton(onClick = { refresh() }, modifier = Modifier.fillMaxWidth()) {
                Text("إعادة المحاولة")
            }
        } else if (tree.groups.isEmpty()) {
            Text("لا توجد مجموعات بعد. أنشئ مجموعة رئيسية للبدء؛ ويمكنك إضافة مجموعات فرعية لاحقًا.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        } else {
            LazyColumn(
                state = groupListState,
                modifier = Modifier.fillMaxWidth().heightIn(max = 410.dp).onGloballyPositioned { coordinates ->
                    val top = coordinates.positionInRoot().y
                    groupListViewport = top to (top + coordinates.size.height)
                },
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(orderedSiblings(null), key = { it.id }) { root ->
                    val children = orderedSiblings(root.id)
                    val isExpanded = root.id in expanded
                    GroupManagementRow(
                        group = root,
                        subtitle = "${root.dhikrIds.size} ذكر • ${root.sourceSelections.size} مصدر V12 • ${root.includedGroupIds.size} مجموعة مخصصة • ${children.size} فرعية",
                        expanded = isExpanded,
                        onExpand = { expanded = if (isExpanded) expanded - root.id else expanded + root.id },
                        onRename = { editingGroup = root; creatingParentId = null; groupName = root.name; groupDescription = root.description; groupColor = root.colorHex; memberSelection = root.directDhikrIds.toSet(); memberOrder = root.directDhikrIds; includedGroupSelection = root.includedGroupIds; sourceSelections = root.sourceSelections; expandedSourceGroupIds = root.sourceSelections.map { it.groupId }.toSet(); effectiveMemberOrder = root.dhikrIds; groupEditorOpen = true },
                        onDelete = { pendingDelete = root },
                        onCreateChild = { creatingParentId = root.id; editingGroup = null; groupName = ""; groupDescription = ""; groupColor = root.colorHex; memberSelection = emptySet(); memberOrder = emptyList(); includedGroupSelection = emptyList(); sourceSelections = emptyList(); expandedSourceGroupIds = emptySet(); effectiveMemberOrder = emptyList(); groupEditorOpen = true },
                        dragHandleModifier = groupDragModifier(root.id, null),
                        onBoundsChanged = groupBoundsCallback(root.id),
                        onReparent = null
                    )
                    if (isExpanded) {
                        children.forEach { child ->
                            Row(Modifier.fillMaxWidth().padding(start = 22.dp)) {
                                GroupManagementRow(
                                    group = child,
                                    subtitle = "${child.dhikrIds.size} ذكر • ${child.sourceSelections.size} مصدر V12 • ${child.includedGroupIds.size} مجموعة مخصصة",
                                    expanded = false,
                                    onExpand = {},
                                    onRename = { editingGroup = child; creatingParentId = null; groupName = child.name; groupDescription = child.description; groupColor = child.colorHex; memberSelection = child.directDhikrIds.toSet(); memberOrder = child.directDhikrIds; includedGroupSelection = child.includedGroupIds; sourceSelections = child.sourceSelections; expandedSourceGroupIds = child.sourceSelections.map { it.groupId }.toSet(); effectiveMemberOrder = child.dhikrIds; groupEditorOpen = true },
                                    onDelete = { pendingDelete = child },
                                    onCreateChild = {},
                                    dragHandleModifier = groupDragModifier(child.id, root.id),
                                    onBoundsChanged = groupBoundsCallback(child.id),
                                    onReparent = { reparentMenuId = child.id }
                                )
                            }
                            DropdownMenu(
                                expanded = reparentMenuId == child.id,
                                onDismissRequest = { reparentMenuId = null }
                            ) {
                                orderedSiblings(null).filter { it.id != root.id }.forEach { target ->
                                    DropdownMenuItem(
                                        text = { Text("نقل إلى ${target.name}") },
                                        onClick = {
                                            reparentMenuId = null
                                            mutate { controller.moveSubgroup(child.id, target.id, System.currentTimeMillis()) }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (groupEditorOpen) {
        AlertDialog(
            onDismissRequest = { groupEditorOpen = false; editingGroup = null; creatingParentId = null; groupName = ""; memberSelection = emptySet(); memberOrder = emptyList(); includedGroupSelection = emptyList(); sourceSelections = emptyList(); expandedSourceGroupIds = emptySet(); effectiveMemberOrder = emptyList() },
            title = { Text(when { editingGroup != null -> "تعديل المجموعة"; creatingParentId != null -> "إنشاء مجموعة فرعية"; else -> "إنشاء مجموعة رئيسية" }) },
            text = {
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
                Text("مجموعات الموسوعة V12", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Text("اختر مجموعة كاملة أو افتحها لاختيار مجموعات فرعية. تُحفظ المراجع فقط، ويُعرض كل ذكر مرة واحدة.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 190.dp)) {
                    sourceGroups.forEach { source ->
                        val wholeSelected = sourceSelections.any { it.groupId == source.id && it.subgroupId == null }
                        val sourceExpanded = source.id in expandedSourceGroupIds
                        item(key = "v12-group:${source.id}") {
                            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = wholeSelected,
                                    onCheckedChange = { checked ->
                                        sourceSelections = if (checked) {
                                            sourceSelections.filterNot { it.groupId == source.id } + UserDhikrSourceSelection(source.id)
                                        } else sourceSelections.filterNot { it.groupId == source.id }
                                    }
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
                        if (sourceExpanded) source.subgroups.forEach { subgroup ->
                            val subgroupSelected = sourceSelections.any {
                                it.groupId == source.id && it.subgroupId == subgroup.id
                            }
                            item(key = "v12-subgroup:${source.id}:${subgroup.id}") {
                                Row(
                                    Modifier.fillMaxWidth().padding(start = 20.dp).clickable {
                                        sourceSelections = if (subgroupSelected) {
                                            sourceSelections.filterNot { it.groupId == source.id && it.subgroupId == subgroup.id }
                                        } else {
                                            sourceSelections.filterNot { it.groupId == source.id && it.subgroupId == null } +
                                                UserDhikrSourceSelection(source.id, subgroup.id)
                                        }
                                    }.padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = subgroupSelected,
                                        onCheckedChange = { checked ->
                                            sourceSelections = if (checked) {
                                                sourceSelections.filterNot { it.groupId == source.id && it.subgroupId == null } +
                                                    UserDhikrSourceSelection(source.id, subgroup.id)
                                            } else sourceSelections.filterNot { it.groupId == source.id && it.subgroupId == subgroup.id }
                                        }
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(subgroup.name, fontSize = 11.sp)
                                        Text("${subgroup.itemIds.size} ذكر", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                Text("المجموعات المخصصة المحفوظة", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Text("اختر مجموعات محفوظة لتكوين هذه المجموعة، ثم أضف أو أزل الأذكار الفردية. الذكر الواحد يظل محفوظًا مرة واحدة.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                val currentGroupId = editingGroup?.id
                val excludedIds = buildSet {
                    if (currentGroupId != null) {
                        add(currentGroupId)
                        var parentId = tree.groups.singleOrNull { it.id == currentGroupId }?.parentId
                        while (parentId != null) {
                            add(parentId)
                            parentId = tree.groups.singleOrNull { it.id == parentId }?.parentId
                        }
                        var changed: Boolean
                        do {
                            changed = false
                            tree.groups.filter { candidate ->
                                candidate.parentId in this || candidate.includedGroupIds.any { it in this }
                            }.forEach { candidate ->
                                if (add(candidate.id)) changed = true
                            }
                        } while (changed)
                    }
                }
                val composableGroups = tree.groups.filter {
                    it.id !in excludedIds || it.id in includedGroupSelection
                }
                    .sortedWith(compareBy<UserDhikrGroup> { it.position }.thenBy { it.name })
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 150.dp)) {
                    items(composableGroups, key = { "included:${it.id}" }) { candidate ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                includedGroupSelection = if (candidate.id in includedGroupSelection) {
                                    includedGroupSelection - candidate.id
                                } else {
                                    includedGroupSelection + candidate.id
                                }
                            }.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = candidate.id in includedGroupSelection,
                                onCheckedChange = { checked ->
                                    includedGroupSelection = if (checked) includedGroupSelection + candidate.id
                                    else includedGroupSelection - candidate.id
                                }
                            )
                            Column(Modifier.weight(1f)) {
                                Text(candidate.name, fontSize = 12.sp)
                                Text("${candidate.dhikrIds.size} ذكر • ${candidate.sourceSelections.size} مصدر V12 • ${candidate.includedGroupIds.size} مجموعة", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            }
                        }
                    }
                }
                Text("المكتبة الموحدة — إضافة مباشرة", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Text("اختر ذكرًا إضافيًا من المكتبة، أو أضف ذكرًا جديدًا. لن تُنسخ نصوص الأذكار داخل المجموعة.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                Text("لون المجموعة", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    groupColorOptions.forEach { hex ->
                        val swatch = Color(android.graphics.Color.parseColor(hex))
                        androidx.compose.foundation.layout.Box(
                            Modifier.size(30.dp).background(swatch, CircleShape)
                                .clickable { groupColor = hex }
                                .then(if (groupColor == hex) Modifier.padding(3.dp) else Modifier)
                        )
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
                    onAddNewDhikr = if (onAddPersonalDhikr != null) ({
                        newDhikrTitle = ""
                        newDhikrText = ""
                        newDhikrCount = "1"
                        newDhikrNotes = ""
                        newDhikrSource = PersonalDhikrSourceKind.MANUAL
                        newDhikrSourceLabel = ""
                        newDhikrAuth = ""
                        newDhikrError = null
                        showNewDhikrDialog = true
                    }) else null,
                    maxHeight = 300
                )
                Text("الترتيب النهائي للأذكار", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Text("يمكنك إعادة ترتيب الأذكار الناتجة من كل المصادر قبل الحفظ.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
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
            },
            confirmButton = {
                TextButton(
                    enabled = groupName.isNotBlank(),
                    onClick = {
                        val target = editingGroup
                        val parent = creatingParentId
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
                                parentId = parent,
                                orderedDhikrIds = orderedMembers,
                                nowEpochMillis = now,
                                includedGroupIds = includedGroupSelection,
                                directDhikrIds = orderedDirectMembers,
                                sourceSelections = sourceSelections
                            )
                        }
                        if (saved) {
                            groupEditorOpen = false
                            editingGroup = null
                            creatingParentId = null
                            groupName = ""
                            memberSelection = emptySet()
                            memberOrder = emptyList()
                            includedGroupSelection = emptyList()
                            sourceSelections = emptyList()
                            expandedSourceGroupIds = emptySet()
                            effectiveMemberOrder = emptyList()
                        }
                    }
                ) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { groupEditorOpen = false; editingGroup = null; creatingParentId = null; groupName = ""; memberSelection = emptySet(); memberOrder = emptyList(); includedGroupSelection = emptyList(); sourceSelections = emptyList(); expandedSourceGroupIds = emptySet(); effectiveMemberOrder = emptyList() }) { Text("إلغاء") } }
        )
    }

    if (showNewDhikrDialog) {
        AlertDialog(
            onDismissRequest = { showNewDhikrDialog = false },
            title = { Text("إضافة ذكر جديد للمجموعة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("سيُحفظ الذكر مرة واحدة في مكتبتك الشخصية، ثم يُضاف إلى المجموعة الحالية.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    OutlinedTextField(
                        value = newDhikrTitle,
                        onValueChange = { newDhikrTitle = it.take(120) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("عنوان الذكر (اختياري)") }
                    )
                    OutlinedTextField(
                        value = newDhikrText,
                        onValueChange = { newDhikrText = it.take(100_000) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 6,
                        label = { Text("نص الذكر") }
                    )
                    OutlinedTextField(
                        value = newDhikrCount,
                        onValueChange = { newDhikrCount = it.filter(Char::isDigit).take(7) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("عدد التكرار الافتراضي") }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        androidx.compose.material3.FilterChip(
                            selected = newDhikrSource == PersonalDhikrSourceKind.MANUAL,
                            onClick = { newDhikrSource = PersonalDhikrSourceKind.MANUAL },
                            label = { Text("كتابة يدوية") }
                        )
                        androidx.compose.material3.FilterChip(
                            selected = newDhikrSource == PersonalDhikrSourceKind.EXTERNAL,
                            onClick = { newDhikrSource = PersonalDhikrSourceKind.EXTERNAL },
                            label = { Text("مصدر خارجي") }
                        )
                    }
                    if (newDhikrSource == PersonalDhikrSourceKind.EXTERNAL) {
                        OutlinedTextField(
                            value = newDhikrSourceLabel,
                            onValueChange = { newDhikrSourceLabel = it.take(300) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("اسم المصدر (اختياري)") }
                        )
                    }
                    OutlinedTextField(
                        value = newDhikrNotes,
                        onValueChange = { newDhikrNotes = it.take(4_000) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3,
                        label = { Text("الفضل أو الملاحظات (اختياري)") }
                    )
                    OutlinedTextField(
                        value = newDhikrAuth,
                        onValueChange = { newDhikrAuth = it.take(1_000) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3,
                        label = { Text("التخريج أو ملاحظة التحقق (اختياري)") }
                    )
                    newDhikrError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = newDhikrText.isNotBlank() && newDhikrCount.toIntOrNull()?.let { it in 1..1_000_000 } == true,
                    onClick = {
                        val now = System.currentTimeMillis()
                        val record = PersonalDhikrRecord(
                            id = "personal:" + UUID.randomUUID().toString(),
                            title = newDhikrTitle.trim().takeIf { it.isNotEmpty() },
                            text = newDhikrText.trim(),
                            defaultRepetitionCount = newDhikrCount.toInt(),
                            benefitOrNotes = newDhikrNotes.trim().takeIf { it.isNotEmpty() },
                            sourceKind = newDhikrSource,
                            sourceLabel = newDhikrSourceLabel.trim().takeIf { it.isNotEmpty() },
                            authenticationNote = newDhikrAuth.trim().takeIf { it.isNotEmpty() },
                            createdAtEpochMillis = now,
                            updatedAtEpochMillis = now
                        )
                        val saved = runCatching { onAddPersonalDhikr?.invoke(record) == true }.getOrDefault(false)
                        if (saved) {
                            memberSelection = memberSelection + record.id
                            memberOrder = (memberOrder + record.id).distinct()
                            showNewDhikrDialog = false
                        } else {
                            newDhikrError = "تعذر حفظ الذكر الجديد. لم تتم إضافته إلى المجموعة."
                        }
                    }
                ) { Text("حفظ وإضافة للمجموعة") }
            },
            dismissButton = { TextButton(onClick = { showNewDhikrDialog = false }) { Text("إلغاء") } }
        )
    }


    pendingDelete?.let { group ->
        val hasChildren = tree.groups.any { it.parentId == group.id }
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("حذف المجموعة؟") },
            text = { Text(if (hasChildren) "سيتم حذف المجموعة وكل مجموعاتها الفرعية من التنظيم فقط. لن تُحذف الأذكار الأصلية أو تقدم العدّ." else "سيتم حذف المجموعة من التنظيم فقط. لن تُحذف الأذكار الأصلية أو تقدم العدّ.") },
            confirmButton = {
                TextButton(onClick = {
                    mutate { controller.delete(group.id, deleteSubgroups = hasChildren) }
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
    expanded: Boolean,
    onExpand: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onCreateChild: () -> Unit,
    dragHandleModifier: Modifier,
    onBoundsChanged: (Rect) -> Unit,
    onReparent: (() -> Unit)?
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
        if (onReparent == null) {
            IconButton(onClick = onExpand, modifier = Modifier.size(34.dp)) {
                Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = "توسيع أو طي المجموعات الفرعية")
            }
        } else {
            Icon(Icons.Default.Folder, contentDescription = null, tint = tint, modifier = Modifier.padding(horizontal = 7.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(group.name, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        }
        Icon(Icons.Default.DragHandle, contentDescription = "اسحب لترتيب المجموعة",
            modifier = Modifier.size(30.dp).then(dragHandleModifier))
        if (onReparent == null) {
            IconButton(onClick = onCreateChild, modifier = Modifier.size(30.dp)) { Icon(Icons.Default.Add, contentDescription = "إضافة مجموعة فرعية") }
        } else {
            IconButton(onClick = onReparent, modifier = Modifier.size(30.dp)) { Icon(Icons.Default.SwapHoriz, contentDescription = "نقل المجموعة الفرعية") }
        }
        IconButton(onClick = onRename, modifier = Modifier.size(30.dp)) { Icon(Icons.Default.Edit, contentDescription = "إعادة تسمية") }
        IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) { Icon(Icons.Default.DeleteOutline, contentDescription = "حذف") }
    }
}
