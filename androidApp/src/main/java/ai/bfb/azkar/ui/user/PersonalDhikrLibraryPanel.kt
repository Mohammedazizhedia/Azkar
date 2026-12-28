package ai.bfb.azkar.ui.user

import ai.bfb.azkar.domain.personal.PersonalDhikrRecord
import ai.bfb.azkar.domain.personal.PersonalDhikrSourceKind
import ai.bfb.azkar.dhikrReorderDragHandle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import java.util.UUID

@Composable
fun PersonalDhikrLibraryPanel(
    records: List<PersonalDhikrRecord>,
    storageError: String?,
    onSaveRecord: (PersonalDhikrRecord) -> Boolean,
    onReorderRecords: (List<String>) -> Unit = {},
    hiddenIds: Set<String> = emptySet(),
    onMoveToTrash: (String) -> Boolean = { false },
    modifier: Modifier = Modifier
) {
    var editing by remember { mutableStateOf<PersonalDhikrRecord?>(null) }
    var title by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    var count by remember { mutableStateOf("1") }
    var notes by remember { mutableStateOf("") }
    var sourceLabel by remember { mutableStateOf("") }
    var sourceLocator by remember { mutableStateOf("") }
    var authentication by remember { mutableStateOf("") }
    var sourceKind by remember { mutableStateOf(PersonalDhikrSourceKind.MANUAL) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var librarySearch by remember { mutableStateOf("") }
    var pendingTrash by remember { mutableStateOf<PersonalDhikrRecord?>(null) }

    fun clearEditor() {
        editing = null; title = ""; text = ""; count = "1"; notes = ""
        sourceLabel = ""; sourceLocator = ""; authentication = ""
        sourceKind = PersonalDhikrSourceKind.MANUAL; validationError = null
    }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("مكتبتي الشخصية للأذكار", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text("أنشئ ذكرًا من كتابتك أو أضفه من مصدر خارجي. وبعدها ضعه في مجموعة أو أكثر دون إنشاء نسخ منه.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        if (storageError != null) {
            Text("تعذر فتح مكتبة الأذكار الشخصية: " + storageError + ". أوقفنا الحفظ لحماية البيانات الموجودة.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
        }
        if (editing == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = sourceKind == PersonalDhikrSourceKind.MANUAL, onClick = { sourceKind = PersonalDhikrSourceKind.MANUAL }, label = { Text("كتابة ذكر") })
                FilterChip(selected = sourceKind == PersonalDhikrSourceKind.EXTERNAL, onClick = { sourceKind = PersonalDhikrSourceKind.EXTERNAL }, label = { Text("من مصدر خارجي") })
            }
        } else {
            Text(if (editing?.sourceKind == PersonalDhikrSourceKind.QURAN) "مستورد من المصحف — نص الآيات محفوظ كما ورد ولا يمكن تحريره." else "تعديل الذكر الشخصي", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        }
        OutlinedTextField(title, { title = it.take(120) }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("عنوان الذكر (اختياري)") })
        OutlinedTextField(text, { text = it.take(100_000) }, Modifier.fillMaxWidth(), minLines = 3, maxLines = 7, readOnly = editing?.isTextEditable == false, label = { Text("نص الذكر") })
        OutlinedTextField(count, { count = it.filter(Char::isDigit).take(7) }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("عدد التكرار الافتراضي") })
        OutlinedTextField(notes, { notes = it.take(4_000) }, Modifier.fillMaxWidth(), minLines = 2, maxLines = 4, label = { Text("الفضل أو الملاحظات (اختياري)") })
        if (editing?.sourceKind != PersonalDhikrSourceKind.QURAN) {
            OutlinedTextField(sourceLabel, { sourceLabel = it.take(300) }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("اسم المصدر (اختياري)") })
            OutlinedTextField(sourceLocator, { sourceLocator = it.take(2_048) }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("رابط أو موضع النص في المصدر (اختياري)") })
            OutlinedTextField(authentication, { authentication = it.take(1_000) }, Modifier.fillMaxWidth(), minLines = 2, maxLines = 3, label = { Text("التخريج أو ملاحظة التحقق (اختياري)") })
        } else {
            Text("المصدر: " + (editing?.quranSource?.sourceName.orEmpty()) + " • " + (editing?.sourceLocator.orEmpty()), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        }
        validationError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                enabled = storageError == null && text.isNotBlank() && count.toIntOrNull()?.let { it in 1..1_000_000 } == true,
                onClick = {
                    val now = System.currentTimeMillis()
                    val old = editing
                    val next = if (old == null) PersonalDhikrRecord(
                        id = "personal:" + UUID.randomUUID().toString(),
                        title = title.trim().takeIf { it.isNotEmpty() },
                        text = text.trim(),
                        defaultRepetitionCount = count.toInt(),
                        benefitOrNotes = notes.trim().takeIf { it.isNotEmpty() },
                        sourceKind = sourceKind,
                        sourceLabel = sourceLabel.trim().takeIf { it.isNotEmpty() },
                        sourceLocator = sourceLocator.trim().takeIf { it.isNotEmpty() },
                        authenticationNote = authentication.trim().takeIf { it.isNotEmpty() },
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    ) else old.copy(
                        title = title.trim().takeIf { it.isNotEmpty() },
                        text = if (old.isTextEditable) text.trim() else old.text,
                        defaultRepetitionCount = count.toInt(),
                        benefitOrNotes = notes.trim().takeIf { it.isNotEmpty() },
                        sourceKind = if (old.sourceKind == PersonalDhikrSourceKind.QURAN) old.sourceKind else sourceKind,
                        sourceLabel = if (old.sourceKind == PersonalDhikrSourceKind.QURAN) old.sourceLabel else sourceLabel.trim().takeIf { it.isNotEmpty() },
                        sourceLocator = if (old.sourceKind == PersonalDhikrSourceKind.QURAN) old.sourceLocator else sourceLocator.trim().takeIf { it.isNotEmpty() },
                        authenticationNote = authentication.trim().takeIf { it.isNotEmpty() },
                        updatedAtEpochMillis = maxOf(now, old.createdAtEpochMillis),
                        revision = old.revision + 1
                    )
                    runCatching { onSaveRecord(next) }.onSuccess { saved ->
                        if (saved) clearEditor() else validationError = "تعذر حفظ الذكر. راجع رسالة الخطأ أو حالة التخزين."
                    }.onFailure { validationError = it.message ?: "تعذر حفظ الذكر." }
                }
            ) { Text(if (editing == null) "حفظ الذكر في مكتبتي" else "حفظ التعديلات") }
            if (editing != null) TextButton(onClick = { clearEditor() }) { Text("إلغاء") }
        }
        Text("الأذكار المحفوظة (" + records.size + ")", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        if (records.size > 4) {
            OutlinedTextField(
                value = librarySearch,
                onValueChange = { librarySearch = it.take(100) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("ابحث في أذكاري") }
            )
        }
        val visibleRecords = remember(records, librarySearch, hiddenIds) {
            val activeRecords = records.filterNot { it.id in hiddenIds }
            val query = librarySearch.trim()
            if (query.isBlank()) activeRecords else activeRecords.filter { record ->
                record.title.orEmpty().contains(query, ignoreCase = true) ||
                    record.text.contains(query, ignoreCase = true) ||
                    record.sourceLabel.orEmpty().contains(query, ignoreCase = true) ||
                    record.sourceLocator.orEmpty().contains(query, ignoreCase = true)
            }
        }
        if (visibleRecords.isEmpty() && librarySearch.isBlank()) {
            Text("لا توجد أذكار نشطة في مكتبتك حاليًا. أضف ذكرًا هنا أو صدّر آيات من المصحف.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        } else if (visibleRecords.isEmpty()) {
            Text("لا توجد أذكار تطابق البحث.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        } else {
            val libraryListState = rememberLazyListState()
            LazyColumn(state = libraryListState, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                items(visibleRecords, key = { it.id }) { record ->
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))) {
                        Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(record.title ?: "ذكر شخصي", Modifier.weight(1f), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Icon(Icons.Default.DragHandle, contentDescription = "اسحب لإعادة ترتيب الذكر الشخصي", modifier = Modifier.size(28.dp).dhikrReorderDragHandle(
                                    dhikrId = record.id,
                                    listState = libraryListState,
                                    visibleIds = visibleRecords.map { it.id },
                                    onDrop = { targetId ->
                                        val reordered = visibleRecords.toMutableList()
                                        val from = reordered.indexOfFirst { it.id == record.id }
                                        val to = reordered.indexOfFirst { it.id == targetId }
                                        if (from >= 0 && to >= 0 && from != to) {
                                            val moving = reordered.removeAt(from)
                                            val targetAfterRemoval = reordered.indexOfFirst { it.id == targetId }
                                            if (targetAfterRemoval >= 0) {
                                                reordered.add(targetAfterRemoval, moving)
                                                onReorderRecords(reordered.map { it.id })
                                            }
                                        }
                                    },
                                    onTargetChanged = {}
                                ))
                                TextButton(onClick = {
                                    editing = record; title = record.title.orEmpty(); text = record.text
                                    count = record.defaultRepetitionCount.toString(); notes = record.benefitOrNotes.orEmpty()
                                    sourceLabel = record.sourceLabel.orEmpty(); sourceLocator = record.sourceLocator.orEmpty()
                                    authentication = record.authenticationNote.orEmpty(); sourceKind = record.sourceKind
                                    validationError = null
                                }) { Text("تعديل") }
                                TextButton(onClick = { pendingTrash = record }) { Text("حذف") }
                            }
                            Text(record.text, fontSize = 12.sp, maxLines = 3, color = MaterialTheme.colorScheme.onSurface)
                            record.benefitOrNotes?.takeIf { it.isNotBlank() }?.let {
                                Text("الفضل/ملاحظات: " + it, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            record.authenticationNote?.takeIf { it.isNotBlank() }?.let {
                                Text("التخريج/التحقق الذي أدخله المستخدم: " + it, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                when (record.sourceKind) {
                                    PersonalDhikrSourceKind.QURAN -> "من المصحف • " + record.sourceLocator.orEmpty() + " • التكرار " + record.defaultRepetitionCount
                                    PersonalDhikrSourceKind.EXTERNAL -> "مصدر خارجي: " + (record.sourceLabel ?: "غير محدد") + " • التكرار " + record.defaultRepetitionCount
                                    PersonalDhikrSourceKind.MANUAL -> "إضافة يدوية • التكرار " + record.defaultRepetitionCount
                                },
                                fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        pendingTrash?.let { record ->
            AlertDialog(
                onDismissRequest = { pendingTrash = null },
                title = { Text("نقل الذكر إلى سلة المحذوفات؟") },
                text = { Text("سيختفي الذكر من المكتبة والمجموعات النشطة، ويمكن استعادته من سلة المحذوفات خلال 30 يومًا.") },
                confirmButton = {
                    TextButton(onClick = {
                        val moved = runCatching { onMoveToTrash(record.id) }.getOrDefault(false)
                        if (moved) {
                            if (editing?.id == record.id) clearEditor()
                            pendingTrash = null
                        } else {
                            validationError = "تعذر نقل الذكر إلى سلة المحذوفات."
                        }
                    }) { Text("نقل إلى السلة") }
                },
                dismissButton = { TextButton(onClick = { pendingTrash = null }) { Text("إلغاء") } }
            )
        }

    }
}
