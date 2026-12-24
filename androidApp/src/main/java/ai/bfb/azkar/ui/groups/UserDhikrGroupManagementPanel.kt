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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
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
import ai.bfb.azkar.domain.groups.UserDhikrGroup
import ai.bfb.azkar.domain.groups.UserDhikrGroupManagementController
import ai.bfb.azkar.domain.groups.UserDhikrGroupTree
import java.util.UUID

/**
 * The single owner UI for user-created dhikr groups. Selection surfaces only
 * browse this tree; all mutations are routed through the V2 controller here.
 */
@Composable
fun UserDhikrGroupManagementPanel(
    dhikrOptions: List<Pair<String, String>>,
    onTreeChanged: () -> Unit = {},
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
    var movingDhikrId by remember { mutableStateOf<String?>(null) }
    var memberSearch by remember { mutableStateOf("") }
    val groupColorOptions = listOf("#2F8F78", "#3976B8", "#8B68B8", "#C16C83", "#C18A43", "#568A62", "#477E91", "#6D7788")
    var groupEditorOpen by remember { mutableStateOf(false) }
    var pendingMembersGroup by remember { mutableStateOf<UserDhikrGroup?>(null) }
    var pendingIncludedGroupsGroup by remember { mutableStateOf<UserDhikrGroup?>(null) }
    var includedGroupSelection by remember { mutableStateOf<List<String>>(emptyList()) }
    var memberSelection by remember { mutableStateOf<Set<String>>(emptySet()) }
    var pendingDelete by remember { mutableStateOf<UserDhikrGroup?>(null) }
    var reparentMenuId by remember { mutableStateOf<String?>(null) }
    val groupBounds = remember { mutableStateMapOf<String, Rect>() }
    val groupListState = rememberLazyListState()
    var groupListViewport by remember { mutableStateOf(0f to 0f) }
    val latestTree by rememberUpdatedState(tree)
    val memberBounds = remember { mutableStateMapOf<String, Rect>() }
    val memberListState = rememberLazyListState()
    var memberListViewport by remember { mutableStateOf(0f to 0f) }
    val latestMemberOrder by rememberUpdatedState(memberOrder)
    val latestMemberSelection by rememberUpdatedState(memberSelection)

    fun refresh() {
        runCatching { controller.load() }
            .onSuccess { tree = it; error = null; onTreeChanged() }
            .onFailure { error = it.message ?: "تعذرت قراءة مجموعات الأذكار" }
    }
    fun mutate(action: () -> UserDhikrGroupTree) {
        runCatching(action)
            .onSuccess { tree = it; error = null; onTreeChanged() }
            .onFailure {
                error = it.message ?: "تعذر حفظ التغيير"
                Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            }
    }
    fun orderedSiblings(parentId: String?): List<UserDhikrGroup> =
        tree.groups.filter { it.parentId == parentId }.sortedBy { it.position }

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
                        subtitle = "${root.dhikrIds.size} ذكر • ${children.size} مجموعة فرعية",
                        expanded = isExpanded,
                        onExpand = { expanded = if (isExpanded) expanded - root.id else expanded + root.id },
                        onRename = { editingGroup = root; creatingParentId = null; groupName = root.name; groupDescription = root.description; groupColor = root.colorHex; groupEditorOpen = true },
                        onMembers = { pendingMembersGroup = root; memberSelection = root.dhikrIds.toSet(); memberOrder = root.dhikrIds; memberSearch = "" },
                        onIncludeGroups = { pendingIncludedGroupsGroup = root; includedGroupSelection = root.includedGroupIds },
                        onDelete = { pendingDelete = root },
                        onCreateChild = { creatingParentId = root.id; editingGroup = null; groupName = ""; groupDescription = ""; groupColor = root.colorHex; groupEditorOpen = true },
                        dragHandleModifier = groupDragModifier(root.id, null),
                        onBoundsChanged = groupBoundsCallback(root.id),
                        onReparent = null
                    )
                    if (isExpanded) {
                        children.forEach { child ->
                            Row(Modifier.fillMaxWidth().padding(start = 22.dp)) {
                                GroupManagementRow(
                                    group = child,
                                    subtitle = "${child.dhikrIds.size} ذكر",
                                    expanded = false,
                                    onExpand = {},
                                    onRename = { editingGroup = child; creatingParentId = null; groupName = child.name; groupDescription = child.description; groupColor = child.colorHex; groupEditorOpen = true },
                                    onMembers = { pendingMembersGroup = child; memberSelection = child.dhikrIds.toSet(); memberOrder = child.dhikrIds; memberSearch = "" },
                                    onIncludeGroups = { pendingIncludedGroupsGroup = child; includedGroupSelection = child.includedGroupIds },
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
            onDismissRequest = { groupEditorOpen = false; editingGroup = null; creatingParentId = null; groupName = "" },
            title = { Text(when { editingGroup != null -> "إعادة تسمية المجموعة"; creatingParentId != null -> "إنشاء مجموعة فرعية"; else -> "إنشاء مجموعة رئيسية" }) },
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
            },
            confirmButton = {
                TextButton(
                    enabled = groupName.isNotBlank(),
                    onClick = {
                        val target = editingGroup
                        val parent = creatingParentId
                        mutate {
                            val now = System.currentTimeMillis()
                            if (target != null) controller.updateDetails(target.id, groupName.trim(), groupDescription.trim(), groupColor, now)
                            else controller.create(UUID.randomUUID().toString(), groupName.trim(), now, parentId = parent, description = groupDescription.trim(), colorHex = groupColor)
                        }
                        groupEditorOpen = false; editingGroup = null; creatingParentId = null; groupName = ""
                    }
                ) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { groupEditorOpen = false; editingGroup = null; creatingParentId = null; groupName = "" }) { Text("إلغاء") } }
        )
    }

    pendingIncludedGroupsGroup?.let { group ->
        val candidates = tree.groups.filter { it.id != group.id }
            .sortedWith(compareBy<UserDhikrGroup> { it.position }.thenBy { it.name })
        AlertDialog(
            onDismissRequest = { pendingIncludedGroupsGroup = null },
            title = { Text("ضم مجموعات إلى «${group.name}»") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("اختر أي مجموعات محفوظة لعرض محتوياتها داخل هذه المجموعة. لن يتم نسخ الأذكار أو تعديل المجموعات الأصلية، وسيُحذف التكرار تلقائيًا عند العرض.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                        items(candidates, key = { it.id }) { candidate ->
                            Row(Modifier.fillMaxWidth().clickable {
                                includedGroupSelection = if (candidate.id in includedGroupSelection) includedGroupSelection - candidate.id else includedGroupSelection + candidate.id
                            }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = candidate.id in includedGroupSelection, onCheckedChange = { checked ->
                                    includedGroupSelection = if (checked) includedGroupSelection + candidate.id else includedGroupSelection - candidate.id
                                })
                                Column(Modifier.weight(1f)) {
                                    Text(candidate.name, color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                                    Text("${candidate.dhikrIds.size} ذكر مباشر • ${candidate.includedGroupIds.size} مجموعة مضمومة", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val ordered = includedGroupSelection.filter { id -> candidates.any { it.id == id } }
                    mutate { controller.setIncludedGroups(group.id, ordered, System.currentTimeMillis()) }
                    pendingIncludedGroupsGroup = null
                }) { Text("حفظ المجموعات") }
            },
            dismissButton = { TextButton(onClick = { pendingIncludedGroupsGroup = null }) { Text("إلغاء") } }
        )
    }

    pendingMembersGroup?.let { group ->
        AlertDialog(
            onDismissRequest = { pendingMembersGroup = null },
            title = { Text("أذكار مجموعة «${group.name}»") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = memberSearch,
                        onValueChange = { memberSearch = it.take(80) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("ابحث عن ذكر") }
                    )
                    val filteredDhikrOptions = remember(dhikrOptions, memberSearch) {
                        val query = memberSearch.trim()
                        if (query.isBlank()) dhikrOptions else dhikrOptions.filter { it.second.contains(query, ignoreCase = true) }
                    }
                    val orderedDhikrOptions = remember(filteredDhikrOptions, memberSelection, memberOrder) {
                        filteredDhikrOptions.filter { it.first in memberSelection }
                            .sortedBy { memberOrder.indexOf(it.first).let { index -> if (index < 0) Int.MAX_VALUE else index } } +
                            filteredDhikrOptions.filterNot { it.first in memberSelection }
                    }
                    LazyColumn(
                        state = memberListState,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp).onGloballyPositioned { coordinates ->
                            val top = coordinates.positionInRoot().y
                            memberListViewport = top to (top + coordinates.size.height)
                        }
                    ) {
                    items(orderedDhikrOptions, key = { it.first }) { (id, title) ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                .onGloballyPositioned { coordinates ->
                                    val position = coordinates.positionInRoot()
                                    memberBounds[id] = Rect(position.x, position.y,
                                        position.x + coordinates.size.width, position.y + coordinates.size.height)
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = id in memberSelection,
                                onCheckedChange = { checked ->
                                    memberSelection = if (checked) memberSelection + id else memberSelection - id
                                    memberOrder = if (checked) (memberOrder + id).distinct() else memberOrder - id
                                }
                            )
                            Text(title, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                            if (id in memberSelection) {
                                Icon(
                                    Icons.Default.DragHandle,
                                    contentDescription = "اسحب لترتيب الذكر",
                                    modifier = Modifier.size(28.dp).unifiedAdhkarDragHandle(
                                        itemId = id,
                                        handleCenter = memberBounds[id]?.center?.y ?: 0f,
                                        targetIds = latestMemberOrder.filter { it in latestMemberSelection },
                                        resolveTarget = { draggedCenterY ->
                                            latestMemberSelection.asSequence()
                                                .mapNotNull { candidate -> memberBounds[candidate]?.let {
                                                    candidate to kotlin.math.abs(it.center.y - draggedCenterY)
                                                } }.minByOrNull { it.second }?.first
                                        },
                                        onDrop = { targetId ->
                                            val current = latestMemberOrder.filter { it in latestMemberSelection }.toMutableList()
                                            val reordered = ai.bfb.azkar.domain.groups.UnifiedAdhkarReorderPolicy
                                                .moveWithinScope(current, id, targetId)
                                            memberOrder = reordered + (latestMemberSelection - reordered.toSet()).toList()
                                        },
                                        onTargetChanged = {},
                                        onAutoScroll = { draggedPosition ->
                                            val (viewportTop, viewportBottom) = memberListViewport
                                            val direction = when {
                                                draggedPosition < viewportTop + 48f -> -1
                                                draggedPosition > viewportBottom - 48f -> 1
                                                else -> 0
                                            }
                                            if (direction != 0) memberListState.scrollBy(direction * 9f)
                                        }
                                    )
                                )
                                Box {
                                    IconButton(
                                        onClick = { movingDhikrId = id },
                                        enabled = tree.groups.any { it.id != group.id && id !in it.dhikrIds },
                                        modifier = Modifier.size(28.dp)
                                    ) { Icon(Icons.Default.SwapHoriz, contentDescription = "نقل الذكر إلى مجموعة أخرى") }
                                    DropdownMenu(
                                        expanded = movingDhikrId == id,
                                        onDismissRequest = { movingDhikrId = null }
                                    ) {
                                        tree.groups.filter { it.id != group.id && id !in it.dhikrIds }.forEach { destination ->
                                            DropdownMenuItem(
                                                text = { Text("نقل إلى ${destination.name}") },
                                                onClick = {
                                                    movingDhikrId = null
                                                    mutate { controller.moveDhikr(group.id, destination.id, id, System.currentTimeMillis()) }
                                                    memberSelection = memberSelection - id
                                                    memberOrder = memberOrder - id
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
            },
            confirmButton = {
                TextButton(onClick = {
                    mutate {
                        val ordered = memberOrder.filter { it in memberSelection } + (memberSelection - memberOrder.toSet()).toList()
                        controller.replaceDhikrMembers(group.id, ordered, System.currentTimeMillis())
                    }
                    pendingMembersGroup = null
                }) { Text("حفظ الأذكار") }
            },
            dismissButton = { TextButton(onClick = { pendingMembersGroup = null }) { Text("إلغاء") } }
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
    onMembers: () -> Unit,
    onIncludeGroups: () -> Unit,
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
        IconButton(onClick = onMembers, modifier = Modifier.size(30.dp)) { Icon(Icons.Default.GroupAdd, contentDescription = "إدارة الأذكار") }
        IconButton(onClick = onIncludeGroups, modifier = Modifier.size(30.dp)) { Icon(Icons.Default.FolderOpen, contentDescription = "ضم مجموعات أخرى") }
        if (onReparent == null) {
            IconButton(onClick = onCreateChild, modifier = Modifier.size(30.dp)) { Icon(Icons.Default.Add, contentDescription = "إضافة مجموعة فرعية") }
        } else {
            IconButton(onClick = onReparent, modifier = Modifier.size(30.dp)) { Icon(Icons.Default.SwapHoriz, contentDescription = "نقل المجموعة الفرعية") }
        }
        IconButton(onClick = onRename, modifier = Modifier.size(30.dp)) { Icon(Icons.Default.Edit, contentDescription = "إعادة تسمية") }
        IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) { Icon(Icons.Default.DeleteOutline, contentDescription = "حذف") }
    }
}
