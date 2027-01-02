package ai.bfb.azkar

import androidx.compose.foundation.clickable
import ai.bfb.azkar.ui.reorder.unifiedAdhkarDragHandle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ai.bfb.azkar.domain.content.ContentPackage

internal data class AdhkarSourceSubgroupOption(
    val id: String,
    val name: String,
    val itemIds: List<String>
)

internal data class AdhkarSourceGroupOption(
    val id: String,
    val name: String,
    val itemIds: List<String>,
    val subgroups: List<AdhkarSourceSubgroupOption>
)

internal fun ContentPackage.toAdhkarSourceGroupOptions(): List<AdhkarSourceGroupOption> =
    placements.filter { !it.sectionId.isNullOrBlank() && !it.sectionTitleAr.isNullOrBlank() }
        .groupBy { it.sectionId!! }
        .map { (groupId, rawPlacements) ->
            val groupPlacements = rawPlacements.sortedBy { it.position }
            val subgroupRows = groupPlacements.flatMap { placement ->
                placement.subgroupIds.mapIndexed { index, subgroupId ->
                    Triple(subgroupId, placement.subgroupTitlesAr.getOrNull(index).orEmpty(), placement.dhikrId)
                }
            }
            val subgroups = subgroupRows.groupBy { it.first }.map { (subgroupId, rows) ->
                AdhkarSourceSubgroupOption(subgroupId, rows.first().second, rows.map { it.third }.distinct())
            }
            AdhkarSourceGroupOption(
                id = groupId,
                name = groupPlacements.first().sectionTitleAr.orEmpty(),
                itemIds = groupPlacements.map { it.dhikrId }.distinct(),
                subgroups = subgroups
            )
        }
        .sortedWith(compareBy<AdhkarSourceGroupOption> {
            it.id.substringAfterLast('_').toIntOrNull() ?: Int.MAX_VALUE
        }.thenBy { it.name })

internal data class AdhkarGroupMemberOption(
    val id: String,
    val title: String,
    val body: String = "",
    val sectionTitle: String = "أذكار متنوعة",
    val subgroupTitle: String = "بدون مجموعة فرعية",
    val sectionId: String = sectionTitle,
    val subgroupId: String = subgroupTitle,
    val selectionId: String = id
)

/** Deduplicate canonical V13 dhikr IDs before they become LazyColumn keys. */
internal fun distinctDhikrMemberOptions(
    options: List<AdhkarGroupMemberOption>
): List<AdhkarGroupMemberOption> = options.distinctBy { it.id }

/**
 * Shared, reversible member picker for every user-created adhkar group editor.
 * Selection is controlled by the caller so a search/filter change never drops
 * members that are currently selected but not visible.
 */
@Composable
internal fun AdhkarGroupMemberPicker(
    options: List<AdhkarGroupMemberOption>,
    selectedIds: Set<String>,
    onSelectionChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    onAddNewDhikr: (() -> Unit)? = null,
    orderedSelectedIds: List<String> = selectedIds.toList(),
    onReorder: ((List<String>) -> Unit)? = null,
    memberActions: @Composable (String) -> Unit = {},
    maxHeight: Int = 340,
    collapsibleTree: Boolean = false
) {
    val memberBounds = remember { mutableStateMapOf<String, Rect>() }
    var search by remember { mutableStateOf("") }
    var expandedSections by remember { mutableStateOf<Set<String>>(emptySet()) }
    var expandedSubgroups by remember { mutableStateOf<Set<String>>(emptySet()) }
    // The V13 index can project one canonical dhikr through multiple placements.
    // LazyColumn keys must remain unique across the entire picker, not just per section.
    val uniqueOptions = remember(options) { distinctDhikrMemberOptions(options) }
    val filtered = remember(uniqueOptions, search) {
        val query = search.trim()
        if (query.isBlank()) uniqueOptions
        else uniqueOptions.filter { option ->
            option.title.contains(query, ignoreCase = true) ||
                option.body.contains(query, ignoreCase = true) ||
                option.sectionTitle.contains(query, ignoreCase = true) ||
                option.subgroupTitle.contains(query, ignoreCase = true)
        }
    }
    val sections = remember(filtered) { filtered.groupBy { it.sectionId.ifBlank { it.sectionTitle.ifBlank { "أذكار متنوعة" } } } }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("اختيار الأذكار", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            onAddNewDhikr?.let {
                androidx.compose.material3.TextButton(onClick = it) { Text("إضافة ذكر جديد") }
            }
        }
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("ابحث في الأذكار") }
        )
        Text(
            "المحدد: ${selectedIds.size} • الظاهر: ${filtered.size}",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall
        )
        if (filtered.isEmpty()) {
            Text("لا توجد نتائج مطابقة.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = maxHeight.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                sections.forEach { (sectionKey, sectionOptions) ->
                    val section = sectionOptions.first().sectionTitle.ifBlank { "أذكار متنوعة" }
                    val sectionIds = sectionOptions.map { it.selectionId }.toSet()
                    item(key = "section:$sectionKey") {
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = sectionIds.isNotEmpty() && sectionIds.all { it in selectedIds },
                                onCheckedChange = { checked ->
                                    onSelectionChange(if (checked) selectedIds + sectionIds else selectedIds - sectionIds)
                                }
                            )
                            Text(section, modifier = Modifier.weight(1f).clickable { expandedSections = if (sectionKey in expandedSections) expandedSections - sectionKey else expandedSections + sectionKey }, style = MaterialTheme.typography.titleSmall)
                            if (collapsibleTree) {
                                IconButton(onClick = {
                                    expandedSections = if (sectionKey in expandedSections) expandedSections - sectionKey else expandedSections + sectionKey
                                }) {
                                    Icon(
                                        if (sectionKey in expandedSections || search.isNotBlank()) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (sectionKey in expandedSections) "طي المجموعة" else "فتح المجموعة"
                                    )
                                }
                            }
                        }
                    }
                    val sectionIsExpanded = !collapsibleTree || sectionKey in expandedSections || search.isNotBlank()
                    if (sectionIsExpanded) sectionOptions.groupBy { it.subgroupId.ifBlank { it.subgroupTitle.ifBlank { "بدون مجموعة فرعية" } } }
                        .forEach { (subgroupId, subgroupOptions) ->
                            val subgroup = subgroupOptions.first().subgroupTitle.ifBlank { "بدون مجموعة فرعية" }
                            val subgroupIds = subgroupOptions.map { it.selectionId }.toSet()
                            val subgroupKey = "$sectionKey:$subgroupId"
                            val isUngrouped = subgroupId == "ungrouped"
                            if (!collapsibleTree || !isUngrouped) item(key = "subgroup:$subgroupKey") {
                                Row(
                                    Modifier.fillMaxWidth().padding(start = 13.dp, top = 3.dp, bottom = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = subgroupIds.isNotEmpty() && subgroupIds.all { it in selectedIds },
                                        onCheckedChange = { checked ->
                                            onSelectionChange(if (checked) selectedIds + subgroupIds else selectedIds - subgroupIds)
                                        }
                                    )
                                    Text(subgroup, modifier = Modifier.weight(1f).clickable { expandedSubgroups = if (subgroupKey in expandedSubgroups) expandedSubgroups - subgroupKey else expandedSubgroups + subgroupKey }, style = MaterialTheme.typography.labelLarge)
                                    if (collapsibleTree) {
                                        IconButton(onClick = {
                                            expandedSubgroups = if (subgroupKey in expandedSubgroups) expandedSubgroups - subgroupKey else expandedSubgroups + subgroupKey
                                        }) {
                                            Icon(
                                                if (subgroupKey in expandedSubgroups || search.isNotBlank()) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = if (subgroupKey in expandedSubgroups) "طي القسم الفرعي" else "فتح القسم الفرعي"
                                            )
                                        }
                                    }
                                }
                            }
                            if (!collapsibleTree || isUngrouped || subgroupKey in expandedSubgroups || search.isNotBlank()) items(subgroupOptions, key = { "member:${it.id}" }) { option ->
                                Row(
                                    Modifier.fillMaxWidth()
                                        .onGloballyPositioned { coordinates ->
                                            val position = coordinates.positionInRoot()
                                            memberBounds[option.id] = Rect(
                                                position.x, position.y,
                                                position.x + coordinates.size.width,
                                                position.y + coordinates.size.height
                                            )
                                        }
                                        .clickable {
                                            onSelectionChange(
                                                if (option.selectionId in selectedIds) selectedIds - option.selectionId
                                                else selectedIds + option.selectionId
                                            )
                                        }.padding(start = 28.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = option.selectionId in selectedIds,
                                        onCheckedChange = { checked ->
                                            onSelectionChange(
                                                if (checked) selectedIds + option.selectionId else selectedIds - option.selectionId
                                            )
                                        }
                                    )
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(option.title, style = MaterialTheme.typography.bodyMedium)
                                        if (option.body.isNotBlank()) {
                                            Text(
                                                option.body,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                    if (option.selectionId in selectedIds && onReorder != null) {
                                        val ordered = orderedSelectedIds.filter { it in selectedIds }
                                        Icon(
                                            Icons.Default.DragHandle,
                                            contentDescription = "اسحب لترتيب الذكر",
                                            modifier = Modifier.size(28.dp).unifiedAdhkarDragHandle(
                                                itemId = option.id,
                                                handleCenter = memberBounds[option.id]?.center?.y ?: 0f,
                                                targetIds = ordered,
                                                resolveTarget = { draggedCenterY ->
                                                    ordered.asSequence().mapNotNull { candidate ->
                                                        memberBounds[candidate]?.let { bounds ->
                                                            candidate to kotlin.math.abs(bounds.center.y - draggedCenterY)
                                                        }
                                                    }.minByOrNull { it.second }?.first
                                                },
                                                onDrop = { targetId ->
                                                    val next = ordered.toMutableList()
                                                    val from = next.indexOf(option.id)
                                                    val to = next.indexOf(targetId)
                                                    if (from >= 0 && to >= 0 && from != to) {
                                                        val moving = next.removeAt(from)
                                                        next.add(to, moving)
                                                        onReorder(next)
                                                    }
                                                },
                                                onTargetChanged = {}
                                            )
                                        )
                                    }
                                    memberActions(option.id)
                                }
                            }
                        }
                }
            }
        }
    }
}
