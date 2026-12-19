package ai.bfb.azkar

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Rule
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
import java.util.UUID

@Composable
internal fun IjtihadiCountRulesScreen(
    adhkar: List<Dhikr>,
    useIjtihadiCounts: Boolean,
    onSetUseIjtihadiCounts: (Boolean) -> Unit,
    onBack: () -> Unit,
    onRulesChanged: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember(context) { SharedPreferencesIjtihadiCountRulesRepository(context.applicationContext) }
    val initialRulesLoad = remember(repository) { runCatching { repository.loadRules() } }
    var rules by remember(repository) { mutableStateOf(initialRulesLoad.getOrDefault(emptyList())) }
    var sourceCountText by remember { mutableStateOf("") }
    var targetCountText by remember { mutableStateOf("") }
    var selectedGroupIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var error by remember { mutableStateOf(initialRulesLoad.exceptionOrNull()?.message) }
    var info by remember { mutableStateOf<String?>(null) }
    val groups = remember(adhkar) {
        buildList {
            adhkar.forEach { item ->
                add(item.categoryId to item.categoryLabel)
                item.subgroupId?.let { add(it to (item.subgroupLabel ?: it)) }
            }
        }.distinctBy { it.first }
    }
    BackHandler { onBack() }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "رجوع") }
            Column(Modifier.weight(1f)) {
                Text("قواعد الأعداد الاجتهادية", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("قواعد صريحة حسب العدد الأصلي والمجموعة، دون تغيير المصدر أو التقدم.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
            }
            Icon(Icons.Default.Rule, tint = MaterialTheme.colorScheme.primary, contentDescription = null)
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("تطبيق القواعد على الأذكار", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(
                        if (useIjtihadiCounts) "مفعّل: القواعد تعمل على كل المواضع غير المخصصة يدويًا."
                        else "متوقف: القواعد محفوظة لكنها لن تغيّر الأعداد حتى تفعيلها.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
                Switch(checked = useIjtihadiCounts, onCheckedChange = { enabled ->
                    onSetUseIjtihadiCounts(enabled)
                    info = if (enabled) "تم تفعيل القواعد وإعادة تطبيقها على الأذكار غير المخصصة يدويًا."
                    else "تم إيقاف تطبيق القواعد؛ لم تُحذف أي قاعدة أو تخصيص."
                    error = null
                })
            }
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("إضافة قاعدة", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("مثال: إذا كان العدد الأصلي 3 فاجعل العدد الاجتهادي 7. اترك المجموعات دون تحديد لتطبيق القاعدة على جميع المجموعات.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(sourceCountText, { sourceCountText = it.filter(Char::isDigit).take(5) }, Modifier.weight(1f), label = { Text("العدد الأصلي") }, singleLine = true)
                    OutlinedTextField(targetCountText, { targetCountText = it.filter(Char::isDigit).take(5) }, Modifier.weight(1f), label = { Text("العدد الاجتهادي") }, singleLine = true)
                }
                Text("نطاق التطبيق", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    groups.forEach { (id, label) ->
                        FilterChip(selected = id in selectedGroupIds, onClick = { selectedGroupIds = if (id in selectedGroupIds) selectedGroupIds - id else selectedGroupIds + id }, label = { Text(label, fontSize = 10.sp) })
                    }
                }
                Button(onClick = {
                    val source = sourceCountText.toIntOrNull()
                    val target = targetCountText.toIntOrNull()
                    if (source == null || source < 1 || target == null || target < 1) {
                        error = "أدخل عددين صحيحين أكبر من صفر."
                    } else {
                        val next = rules + IjtihadiCountRule(UUID.randomUUID().toString(), source, target, selectedGroupIds)
                        runCatching { IjtihadiCountRuleEngine.validate(next); repository.saveRules(next) }
                            .onSuccess {
                                rules = next; sourceCountText = ""; targetCountText = ""; selectedGroupIds = emptySet()
                                error = null; info = if (useIjtihadiCounts) "تم حفظ القاعدة وتطبيقها على الأذكار غير المخصصة يدويًا." else "تم حفظ القاعدة. فعّل تطبيق القواعد من المفتاح أعلاه لتغيير الأعداد."; onRulesChanged()
                            }
                            .onFailure { error = it.message ?: "تعذر حفظ القاعدة." }
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("حفظ القاعدة") }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                info?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
            }
        }
        Text("القواعد المحفوظة (${rules.size})", fontWeight = FontWeight.Bold)
        if (rules.isEmpty()) {
            Text("لا توجد قواعد مضافة. الأعداد الأصلية تظل كما وردت في المصدر.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                rules.forEach { rule ->
                    Card(shape = RoundedCornerShape(13.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("إذا كان العدد ${rule.sourceCount} ← ${rule.ijtihadiCount}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(if (rule.isGlobal) "كل المجموعات" else rule.groupIds.mapNotNull { id -> groups.firstOrNull { it.first == id }?.second ?: id }.joinToString(" • "), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            }
                            Switch(checked = rule.enabled, onCheckedChange = { enabled ->
                                val next = rules.map { if (it.id == rule.id) it.copy(enabled = enabled) else it }
                                runCatching { repository.saveRules(next) }.onSuccess { rules = next; onRulesChanged() }.onFailure { error = it.message ?: "تعذر تحديث القاعدة." }
                            })
                            IconButton(onClick = {
                                val next = rules.filterNot { it.id == rule.id }
                                runCatching { repository.saveRules(next) }.onSuccess { rules = next; onRulesChanged(); error = null }.onFailure { error = it.message ?: "تعذر حذف القاعدة." }
                            }) { Icon(Icons.Default.DeleteOutline, contentDescription = "حذف القاعدة") }
                        }
                    }
                }
            }
        }
        HorizontalDivider()
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.End)) { Text("رجوع") }
    }
}
