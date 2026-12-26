package ai.bfb.azkar

import androidx.compose.foundation.clickable
import ai.bfb.azkar.ui.reorder.unifiedAdhkarDragHandle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.Icon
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
    val subgroupTitle: String = "بدون مجموعة فرعية"
)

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
    maxHeight: Int = 340
) {
    val memberBounds = remember { mutableStateMapOf<String, Rect>() }
    var search by remember { mutableStateOf("") }
    val filtered = remember(options, search) {
        val query = search.trim()
        if (query.isBlank()) options
        else options.filter { option ->
            option.title.contains(query, ignoreCase = true) ||
                option.body.contains(query, ignoreCase = true) ||
                option.sectionTitle.contains(query, ignoreCase = true) ||
                option.subgroupTitle.contains(query, ignoreCase = true)
        }
    }
    val sections = remember(filtered) { filtered.groupBy { it.sectionTitle.ifBlank { "أذكار متنوعة" } } }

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
                sections.forEach { (section, sectionOptions) ->
                    val sectionIds = sectionOptions.map { it.id }.toSet()
                    item(key = "section:$section") {
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                onSelectionChange(
                                    if (sectionIds.all { it in selectedIds }) selectedIds - sectionIds
                                    else selectedIds + sectionIds
                                )
                            }.padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = sectionIds.isNotEmpty() && sectionIds.all { it in selectedIds },
                                onCheckedChange = { checked ->
                                    onSelectionChange(if (checked) selectedIds + sectionIds else selectedIds - sectionIds)
                                }
                            )
                            Text(section, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                    sectionOptions.groupBy { it.subgroupTitle.ifBlank { "بدون مجموعة فرعية" } }
                        .forEach { (subgroup, subgroupOptions) ->
                            val subgroupIds = subgroupOptions.map { it.id }.toSet()
                            item(key = "subgroup:$section:$subgroup") {
                                Row(
                                    Modifier.fillMaxWidth().padding(start = 13.dp).clickable {
                                        onSelectionChange(
                                            if (subgroupIds.all { it in selectedIds }) selectedIds - subgroupIds
                                            else selectedIds + subgroupIds
                                        )
                                    }.padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = subgroupIds.isNotEmpty() && subgroupIds.all { it in selectedIds },
                                        onCheckedChange = { checked ->
                                            onSelectionChange(if (checked) selectedIds + subgroupIds else selectedIds - subgroupIds)
                                        }
                                    )
                                    Text(subgroup, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                            items(subgroupOptions, key = { "member:${it.id}" }) { option ->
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
                                                if (option.id in selectedIds) selectedIds - option.id
                                                else selectedIds + option.id
                                            )
                                        }.padding(start = 28.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = option.id in selectedIds,
                                        onCheckedChange = { checked ->
                                            onSelectionChange(
                                                if (checked) selectedIds + option.id else selectedIds - option.id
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
                                    if (option.id in selectedIds && onReorder != null) {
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
