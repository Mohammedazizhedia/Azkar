package ai.bfb.azkar

import ai.bfb.azkar.domain.settings.IconStyleOption
import ai.bfb.azkar.icons.AzkarIconTokens
import ai.bfb.azkar.icons.AzkarSemanticIcon

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun DailyEncyclopediaManagerScreen(
    adhkar: List<Dhikr>,
    iconStyle: IconStyleOption,
    onBack: () -> Unit,
    onSavePersonalEdit: (Dhikr) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var selectedSubgroup by remember { mutableStateOf<Pair<String, String>?>(null) }
    BackHandler { onBack() }
    var expandedItemId by remember { mutableStateOf<String?>(null) }
    var editingItem by remember { mutableStateOf<Dhikr?>(null) }

    val categories = remember(adhkar) {
        adhkar.groupBy { it.categoryId }.mapValues { (_, items) -> items.first().categoryLabel }
    }
    val subgroupOptions = remember(adhkar, selectedCategoryId) {
        adhkar.asSequence()
            .filter { selectedCategoryId == null || it.categoryId == selectedCategoryId }
            .filter { it.subgroupId != null }
            .groupBy { it.categoryId to it.subgroupId!! }
            .map { (key, items) -> key to (items.first().subgroupLabel ?: key.second) }
    }
    val filtered = remember(adhkar, query, selectedCategoryId, selectedSubgroup) {
        val normalized = query.trim()
        adhkar.filter { item ->
            (selectedCategoryId == null || item.categoryId == selectedCategoryId) &&
                (selectedSubgroup == null || (item.categoryId == selectedSubgroup!!.first && item.subgroupId == selectedSubgroup!!.second)) &&
                (normalized.isBlank() || item.title.contains(normalized, true) || item.text.contains(normalized, true) ||
                    item.virtue.contains(normalized, true) || item.source.contains(normalized, true))
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "رجوع")
            }
            Column(Modifier.weight(1f)) {
                Text("إدارة الأذكار اليومية", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("بحث وتصفية حسب المجموعة والفرعية وتحرير بياناتك الشخصية", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(
                    "التعديلات هنا شخصية ومحفوظة على هذا الجهاز؛ لا تغيّر ملف V12 المرجعي أو مصدر الذكر.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.take(120) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("ابحث في العنوان والنص والفائدة والمصدر") },
                    leadingIcon = { AzkarSemanticIcon(AzkarIconTokens.ACTION_SEARCH, iconStyle, null) },
                    trailingIcon = {
                        if (query.isNotBlank()) IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "مسح البحث")
                        }
                    }
                )
                Text("المجموعات الرئيسية", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { selectedCategoryId = null; selectedSubgroup = null },
                        label = { Text("الكل", fontSize = 10.sp) }
                    )
                    categories.entries.forEach { (id, label) ->
                        FilterChip(
                            selected = selectedCategoryId == id,
                            onClick = { selectedCategoryId = if (selectedCategoryId == id) null else id; selectedSubgroup = null },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
                if (subgroupOptions.isNotEmpty()) {
                    Text("المجموعات الفرعية", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = selectedSubgroup == null,
                            onClick = { selectedSubgroup = null },
                            label = { Text("كل الفرعيات", fontSize = 10.sp) }
                        )
                        subgroupOptions.forEach { (key, label) ->
                            FilterChip(
                                selected = selectedSubgroup == key,
                                onClick = { selectedSubgroup = if (selectedSubgroup == key) null else key },
                                label = { Text(label, fontSize = 10.sp) }
                            )
                        }
                    }
                }
                Text("النتائج: ${filtered.size} من ${adhkar.size}", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp)
            }
        }

        if (filtered.isEmpty()) {
            Text("لا توجد أذكار مطابقة. غيّر كلمات البحث أو عوامل التصفية.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(12.dp))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(
                                        item.categoryLabel + (item.subgroupLabel?.let { " / $it" } ?: ""),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 10.sp
                                    )
                                }
                                IconButton(onClick = { editingItem = item }) {
                                    Icon(Icons.Default.Edit, contentDescription = "تحرير ${item.title}")
                                }
                            }
                            Text(
                                item.text,
                                fontSize = 14.sp,
                                lineHeight = 24.sp,
                                maxLines = if (expandedItemId == item.id) Int.MAX_VALUE else 3
                            )
                            TextButton(onClick = {
                                expandedItemId = if (expandedItemId == item.id) null else item.id
                            }) {
                                Text(if (expandedItemId == item.id) "عرض أقل" else "عرض التفاصيل")
                            }
                            if (expandedItemId == item.id) {
                                if (item.virtue.isNotBlank()) Text("الفائدة: ${item.virtue}", fontSize = 11.sp)
                                if (item.source.isNotBlank()) Text("المصدر: ${item.source}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (!item.timingNoteAr.isNullOrBlank()) Text("وقت القول: ${item.timingNoteAr}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("العدد الحالي: ${item.initialTarget} • العدد الأصلي: ${item.sourceDefaultCount ?: "غير محدد"}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingItem != null) {
        val original = editingItem!!
        var title by remember(original.id) { mutableStateOf(original.title) }
        var body by remember(original.id) { mutableStateOf(original.text) }
        var virtue by remember(original.id) { mutableStateOf(original.virtue) }
        var source by remember(original.id) { mutableStateOf(original.source) }
        var timing by remember(original.id) { mutableStateOf(original.timingNoteAr.orEmpty()) }
        var error by remember(original.id) { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("تحرير بيانات الذكر") },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("هذه نسخة شخصية لهذا الموضع، مع بقاء النص المرجعي الأصلي محفوظًا.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    OutlinedTextField(title, { title = it.take(160) }, modifier = Modifier.fillMaxWidth(), label = { Text("اسم الذكر") }, singleLine = true)
                    OutlinedTextField(body, { body = it.take(12000) }, modifier = Modifier.fillMaxWidth(), label = { Text("نص الذكر") }, minLines = 4)
                    OutlinedTextField(virtue, { virtue = it.take(3000) }, modifier = Modifier.fillMaxWidth(), label = { Text("الفائدة والفضل") }, minLines = 2)
                    OutlinedTextField(source, { source = it.take(1200) }, modifier = Modifier.fillMaxWidth(), label = { Text("المصدر والتخريج") }, minLines = 2)
                    OutlinedTextField(timing, { timing = it.take(500) }, modifier = Modifier.fillMaxWidth(), label = { Text("وقت القول") }, minLines = 2)
                    if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isBlank() || body.isBlank()) {
                        error = "اسم الذكر ونصه لا يمكن أن يكونا فارغين."
                    } else {
                        onSavePersonalEdit(original.copy(
                            title = title.trim(),
                            text = body.trim(),
                            virtue = virtue.trim(),
                            source = source.trim(),
                            timingNoteAr = timing.trim().takeIf { it.isNotBlank() }
                        ))
                        editingItem = null
                    }
                }) { Text("حفظ التعديل الشخصي") }
            },
            dismissButton = { TextButton(onClick = { editingItem = null }) { Text("إلغاء") } }
        )
    }
}
