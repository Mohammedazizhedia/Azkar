package ai.bfb.azkar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
    maxHeight: Int = 340
) {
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
                                    Modifier.fillMaxWidth().clickable {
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
                                }
                            }
                        }
                }
            }
        }
    }
}
