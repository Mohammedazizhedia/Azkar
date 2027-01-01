package ai.bfb.azkar.quran.ui

import ai.bfb.azkar.domain.quran.QuranAyahReference
import ai.bfb.azkar.domain.quran.QuranTopic
import ai.bfb.azkar.domain.quran.QuranTopicAyahLink
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun QuranTopicEditorDialog(existing: QuranTopic? = null, onDismiss: () -> Unit, onSave: (QuranTopic) -> Unit) {
    var title by remember(existing?.id) { mutableStateOf(existing?.title.orEmpty()) }
    var description by remember(existing?.id) { mutableStateOf(existing?.description.orEmpty()) }
    var sourceName by remember(existing?.id) { mutableStateOf(existing?.sourceName.orEmpty()) }
    var sourceUrl by remember(existing?.id) { mutableStateOf(existing?.sourceUrl.orEmpty()) }
    var edition by remember(existing?.id) { mutableStateOf(existing?.edition.orEmpty()) }
    var tags by remember(existing?.id) { mutableStateOf(existing?.tags?.joinToString(", ").orEmpty()) }
    var error by remember(existing?.id) { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "إضافة موضوع قرآني" else "تعديل الموضوع") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(title, { title = it; error = null }, label = { Text("عنوان الموضوع") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("وصف مختصر") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(sourceName, { sourceName = it; error = null }, label = { Text("المصدر") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(sourceUrl, { sourceUrl = it; error = null }, label = { Text("رابط المصدر HTTPS") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(edition, { edition = it; error = null }, label = { Text("الطبعة / الإصدار") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(tags, { tags = it }, label = { Text("وسوم مفصولة بفواصل") }, modifier = Modifier.fillMaxWidth())
                error?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error, fontSize = 11.sp) }
            }
        },
        confirmButton = {
            Button(onClick = {
                runCatching {
                    require(title.isNotBlank() && sourceName.isNotBlank() && edition.isNotBlank()) { "العنوان والمصدر والطبعة مطلوبة." }
                    require(sourceUrl.startsWith("https://")) { "رابط المصدر يجب أن يبدأ بـ HTTPS." }
                    val normalizedTags = tags.split(',').map { it.trim() }.filter(String::isNotBlank).toSet()
                    existing?.copy(title = title.trim(), description = description.trim(), sourceName = sourceName.trim(),
                        sourceUrl = sourceUrl.trim(), edition = edition.trim(), tags = normalizedTags)
                        ?: QuranTopic(title = title.trim(), description = description.trim(), sourceName = sourceName.trim(),
                            sourceUrl = sourceUrl.trim(), edition = edition.trim(), tags = normalizedTags)
                }.onSuccess(onSave).onFailure { error = it.message ?: "راجع بيانات الموضوع." }
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
fun QuranTopicAyahDialog(surahAyahCount: (Int) -> Int, onDismiss: () -> Unit, onSave: (QuranAyahReference, String) -> Unit) {
    var surah by remember { mutableStateOf("1") }
    var ayah by remember { mutableStateOf("1") }
    var relation by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ربط آية بالموضوع") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(surah, { surah = it.filter(Char::isDigit); error = null }, label = { Text("رقم السورة") })
                OutlinedTextField(ayah, { ayah = it.filter(Char::isDigit); error = null }, label = { Text("رقم الآية") })
                OutlinedTextField(relation, { relation = it }, label = { Text("ملاحظة العلاقة (اختياري)") })
                error?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error, fontSize = 11.sp) }
            }
        },
        confirmButton = {
            Button(onClick = {
                runCatching {
                    val s = surah.toInt()
                    val a = ayah.toInt()
                    require(a in 1..surahAyahCount(s)) { "رقم الآية غير موجود في السورة." }
                    QuranAyahReference(s, a)
                }.onSuccess { onSave(it, relation.trim()) }.onFailure { error = it.message ?: "راجع الموضع." }
            }) { Text("إضافة") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
fun QuranTopicDetailDialog(
    topic: QuranTopic,
    links: List<QuranTopicAyahLink>,
    onDismiss: () -> Unit,
    onAddAyah: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onRemoveAyah: (QuranAyahReference) -> Unit = {}
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(topic.title) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(topic.description)
                Text("المصدر: ${topic.sourceName} • ${topic.edition}", fontSize = 11.sp)
                Text(topic.sourceUrl, fontSize = 10.sp)
                Text("مواضع الآيات: ${links.size}", fontSize = 12.sp)
                links.forEach { link ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text(
                            "سورة ${link.reference.surah} • آية ${link.reference.ayah}${link.relation.takeIf(String::isNotBlank)?.let { " — $it" }.orEmpty()}",
                            modifier = Modifier.weight(1f),
                            fontSize = 11.sp
                        )
                        TextButton(onClick = { onRemoveAyah(link.reference) }) { Text("فك الربط") }
                    }
                }
                if (links.isEmpty()) Text("لم تُربط آيات بهذا الموضوع بعد.")
            }
        },
        confirmButton = { TextButton(onClick = onAddAyah) { Text("ربط آية") } },
        dismissButton = {
            TextButton(onClick = onEdit) { Text("تعديل") }
            TextButton(onClick = onDelete) { Text("حذف") }
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        }
    )
}
