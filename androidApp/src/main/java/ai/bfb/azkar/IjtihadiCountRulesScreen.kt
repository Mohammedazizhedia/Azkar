package ai.bfb.azkar

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.bfb.azkar.data.user.SharedPreferencesIjtihadiCountRulesRepository
import ai.bfb.azkar.domain.content.IjtihadiCountRule
import ai.bfb.azkar.domain.content.IjtihadiCountRuleEngine
import ai.bfb.azkar.domain.groups.UserDhikrGroup
import java.util.UUID

/** The single authoring surface for every ijtihadi count setting. */
@Composable
internal fun IjtihadiCountRulesScreen(
    adhkar: List<Dhikr>,
    userGroups: List<UserDhikrGroup>,
    useIjtihadiCounts: Boolean,
    groupTargets: Map<String, Int>,
    placementOverrides: Map<String, Int>,
    storageError: String?,
    onSetUseIjtihadiCounts: (Boolean) -> Unit,
    onSetGroupCount: (String, Int?) -> String?,
    onSetPlacementOverride: (String, Int?) -> String?,
    onSaveRules: (List<IjtihadiCountRule>) -> String?,
    onRulesChanged: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember(context) { SharedPreferencesIjtihadiCountRulesRepository(context.applicationContext) }
    val initialRulesLoad = remember(repository) { runCatching { repository.loadRules() } }
    var rules by remember(repository) { mutableStateOf(initialRulesLoad.getOrDefault(emptyList())) }
    var sourceCountText by remember { mutableStateOf("") }
    var targetCountText by remember { mutableStateOf("") }
    var selectedGroupIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var ruleError by remember { mutableStateOf(initialRulesLoad.exceptionOrNull()?.message) }
    var info by remember { mutableStateOf<String?>(null) }
    var placementSearch by remember { mutableStateOf("") }
    var placementDrafts by remember(placementOverrides) {
        mutableStateOf(placementOverrides.mapValues { it.value.toString() })
    }
    var groupDrafts by remember(groupTargets, adhkar) {
        mutableStateOf(buildMap {
            adhkar.groupBy { it.categoryId }.forEach { (id, items) ->
                val key = "section:$id"
                put(key, (groupTargets[key] ?: items.firstOrNull()?.ijtihadiTarget)?.toString().orEmpty())
            }
            adhkar.filter { it.subgroupId != null }.groupBy { it.subgroupId!! }.forEach { (id, items) ->
                val key = "subgroup:$id"
                put(key, (groupTargets[key] ?: items.firstOrNull()?.ijtihadiTarget)?.toString().orEmpty())
            }
        })
    }
    val scopes = remember(adhkar, userGroups) {
        buildList {
            adhkar.forEach { item ->
                add(item.categoryId to item.categoryLabel)
                item.subgroupId?.let { add(it to (item.subgroupLabel ?: it)) }
            }
            userGroups.forEach { add(it.id to ("مجموعة شخصية / " + it.name)) }
        }.distinctBy { it.first }
    }
    val groupRows = remember(adhkar) {
        buildList {
            adhkar.groupBy { it.categoryId }.forEach { (id, items) ->
                add(("section:$id") to items.first().categoryLabel)
            }
            adhkar.filter { it.subgroupId != null }.groupBy { it.subgroupId!! }.forEach { (id, items) ->
                add(("subgroup:$id") to (items.first().subgroupLabel ?: id))
            }
        }.distinctBy { it.first }
    }
    val placementItems = remember(adhkar, placementSearch) {
        adhkar.filter {
            placementSearch.isBlank() || it.title.contains(placementSearch, true) || it.text.contains(placementSearch, true)
        }.take(60)
    }
    BackHandler { onBack() }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "رجوع") }
            Column(Modifier.weight(1f)) {
                Text("إدارة الأعداد الاجتهادية", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("المكان الوحيد للتحكم في القواعد والأعداد المخصصة.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
            }
            Icon(Icons.Default.Rule, tint = MaterialTheme.colorScheme.primary, contentDescription = null)
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("اعتماد الأعداد الاجتهادية", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(
                        if (useIjtihadiCounts) "مفعّل: تُطبّق القواعد على المواضع غير المخصصة يدويًا."
                        else "متوقف: تظل إعداداتك محفوظة دون تطبيقها.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
                Switch(checked = useIjtihadiCounts, onCheckedChange = onSetUseIjtihadiCounts)
            }
        }

        if (storageError != null) {
            Text("تعذر تحميل بعض الإعدادات: $storageError. لم يتم استبدال البيانات المحفوظة.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("القواعد الشرطية", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("مثال: إذا كان العدد الأصلي 3 فاجعل العدد الاجتهادي 7. اترك النطاق فارغًا للتطبيق العام.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(sourceCountText, { sourceCountText = it.filter(Char::isDigit).take(5) }, Modifier.weight(1f), label = { Text("العدد الأصلي") }, singleLine = true)
                    OutlinedTextField(targetCountText, { targetCountText = it.filter(Char::isDigit).take(5) }, Modifier.weight(1f), label = { Text("العدد الاجتهادي") }, singleLine = true)
                }
                Text("نطاق التطبيق", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    scopes.forEach { (id, label) ->
                        FilterChip(
                            selected = id in selectedGroupIds,
                            onClick = { selectedGroupIds = if (id in selectedGroupIds) selectedGroupIds - id else selectedGroupIds + id },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
                Button(onClick = {
                    val source = sourceCountText.toIntOrNull()
                    val target = targetCountText.toIntOrNull()
                    if (source == null || source < 1 || target == null || target < 1) {
                        ruleError = "أدخل عددين صحيحين أكبر من صفر."
                    } else {
                        val next = rules + IjtihadiCountRule(UUID.randomUUID().toString(), source, target, selectedGroupIds)
                        runCatching { IjtihadiCountRuleEngine.validate(next) }
                            .onSuccess {
                                val saveError = onSaveRules(next)
                                if (saveError == null) {
                                    rules = next
                                    sourceCountText = ""
                                    targetCountText = ""
                                    selectedGroupIds = emptySet()
                                    ruleError = null
                                    info = "تم حفظ القاعدة."
                                    onRulesChanged()
                                } else ruleError = saveError
                            }
                            .onFailure { ruleError = it.message ?: "توجد قاعدة متعارضة." }
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("إضافة وحفظ القاعدة") }
                ruleError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                info?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
                HorizontalDivider()
                Text("القواعد المحفوظة (${rules.size})", fontWeight = FontWeight.Bold)
                if (rules.isEmpty()) {
                    Text("لا توجد قواعد مضافة.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                } else {
                    rules.forEach { rule ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("إذا كان العدد ${rule.sourceCount} ← ${rule.ijtihadiCount}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(if (rule.isGlobal) "كل الأذكار" else rule.groupIds.joinToString(" • ") { id -> scopes.firstOrNull { it.first == id }?.second ?: id }, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            }
                            Switch(checked = rule.enabled, onCheckedChange = { enabled ->
                                val next = rules.map { if (it.id == rule.id) it.copy(enabled = enabled) else it }
                                val saveError = onSaveRules(next)
                                if (saveError == null) { rules = next; ruleError = null; onRulesChanged() }
                                else ruleError = saveError
                            })
                            IconButton(onClick = {
                                val next = rules.filterNot { it.id == rule.id }
                                val saveError = onSaveRules(next)
                                if (saveError == null) { rules = next; ruleError = null; onRulesChanged() }
                                else ruleError = saveError
                            }) { Icon(Icons.Default.DeleteOutline, contentDescription = "حذف القاعدة") }
                        }
                    }
                }
            }
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("عدد اجتهادي لكل مجموعة", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("التخصيص هنا يسبق القاعدة العامة، ويمكن استعادة اقتراح المصدر في أي وقت.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                groupRows.forEach { (key, label) ->
                    val sourceSuggested = if (key.startsWith("subgroup:")) {
                        adhkar.firstOrNull { it.subgroupId == key.removePrefix("subgroup:") }?.ijtihadiTarget
                    } else {
                        adhkar.firstOrNull { it.categoryId == key.removePrefix("section:") }?.ijtihadiTarget
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text(if (groupTargets[key] != null) "عدد مخصص" else "اقتراح المصدر: ${sourceSuggested ?: "—"}", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedTextField(
                            value = groupDrafts[key].orEmpty(),
                            onValueChange = { groupDrafts = groupDrafts + (key to it.filter(Char::isDigit).take(5)) },
                            modifier = Modifier.width(82.dp),
                            singleLine = true,
                            label = { Text("العدد") }
                        )
                        IconButton(onClick = {
                            val value = groupDrafts[key]?.toIntOrNull()
                            if (value == null || value <= 0) ruleError = "أدخل عددًا صحيحًا أكبر من صفر."
                            else ruleError = onSetGroupCount(key, value)
                        }) { Icon(Icons.Default.Check, contentDescription = "حفظ العدد") }
                        IconButton(onClick = {
                            ruleError = onSetGroupCount(key, null)
                            if (ruleError == null) groupDrafts = groupDrafts + (key to (sourceSuggested?.toString().orEmpty()))
                        }, enabled = groupTargets.containsKey(key)) {
                            Icon(Icons.Default.Refresh, contentDescription = "استعادة اقتراح المصدر")
                        }
                    }
                }
            }
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("تخصيص عدد ذكر بعينه", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(
                    value = placementSearch,
                    onValueChange = { placementSearch = it.take(80) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("ابحث باسم الذكر أو نصه") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
                )
                placementItems.forEach { item ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(item.title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text("عدد المصدر: ${item.sourceDefaultCount ?: "غير محدد"}", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedTextField(
                            value = placementDrafts[item.id].orEmpty(),
                            onValueChange = { placementDrafts = placementDrafts + (item.id to it.filter(Char::isDigit).take(6)) },
                            modifier = Modifier.width(82.dp),
                            singleLine = true,
                            label = { Text("العدد") }
                        )
                        IconButton(onClick = {
                            val value = placementDrafts[item.id]?.toIntOrNull()
                            val error = if (value == null || value <= 0) "أدخل عددًا صحيحًا أكبر من صفر." else onSetPlacementOverride(item.id, value)
                            ruleError = error
                        }) { Icon(Icons.Default.Check, contentDescription = "حفظ التخصيص") }
                        IconButton(onClick = {
                            ruleError = onSetPlacementOverride(item.id, null)
                            if (ruleError == null) placementDrafts = placementDrafts - item.id
                        }, enabled = placementOverrides.containsKey(item.id)) {
                            Icon(Icons.Default.Refresh, contentDescription = "إزالة التخصيص")
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                if (placementItems.size == 60) Text("يعرض أول 60 نتيجة؛ ضيّق البحث للوصول إلى ذكر بعينه.", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.End)) { Text("رجوع") }
    }
}
