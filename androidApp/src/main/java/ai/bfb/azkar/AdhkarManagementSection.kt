package ai.bfb.azkar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Favorite, personal note, edit and trash controls; all mutations stay with the owning screen callbacks. */
@Composable
internal fun AdhkarManagementSection(
    item: Dhikr,
    isFavorite: Boolean,
    note: String,
    palette: Palette,
    onToggleFavorite: () -> Unit,
    onSaveNote: (String) -> Unit,
    onEditDhikr: (Dhikr) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onMoveToTrash: () -> Unit
) {
    var showNoteDialog by remember(item.id) { mutableStateOf(false) }
    var showTrashConfirm by remember(item.id) { mutableStateOf(false) }
    var showMoreMenu by remember(item.id) { mutableStateOf(false) }
    var showEditDhikr by remember(item.id) { mutableStateOf(false) }
    var editTitle by remember(item.id) { mutableStateOf(item.title) }
    var editText by remember(item.id) { mutableStateOf(item.text) }
    var editVirtue by remember(item.id) { mutableStateOf(item.virtue) }
    var editSource by remember(item.id) { mutableStateOf(item.source) }
    var noteText by remember(item.id, note) { mutableStateOf(note) }

    Row(
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggleFavorite) {
            Icon(
                if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                tint = if (isFavorite) palette.accent else palette.muted
            )
        }
        IconButton(onClick = {
            editTitle = item.title
            editText = item.text
            editVirtue = item.virtue
            editSource = item.source
            showEditDhikr = true
        }) {
            Icon(Icons.Default.Edit, contentDescription = "تعديل الذكر", tint = palette.accent)
        }
        androidx.compose.foundation.layout.Box {
            IconButton(onClick = { showMoreMenu = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = "المزيد", tint = palette.muted)
            }
            DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                DropdownMenuItem(
                    text = { Text("تعديل الذكر") },
                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                    onClick = {
                        showMoreMenu = false
                        editTitle = item.title
                        editText = item.text
                        editVirtue = item.virtue
                        editSource = item.source
                        showEditDhikr = true
                    }
                )
                DropdownMenuItem(
                    text = { Text("ملاحظتي") },
                    leadingIcon = { Icon(Icons.Default.Bookmark, contentDescription = null) },
                    onClick = { showMoreMenu = false; noteText = note; showNoteDialog = true }
                )
                DropdownMenuItem(
                    text = { Text("تحريك لأعلى") },
                    leadingIcon = { Icon(Icons.Default.ArrowUpward, contentDescription = null) },
                    onClick = { showMoreMenu = false; onMoveUp() }
                )
                DropdownMenuItem(
                    text = { Text("تحريك لأسفل") },
                    leadingIcon = { Icon(Icons.Default.ArrowDownward, contentDescription = null) },
                    onClick = { showMoreMenu = false; onMoveDown() }
                )
                DropdownMenuItem(
                    text = { Text("نقل إلى سلة المحذوفات") },
                    leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null) },
                    onClick = { showMoreMenu = false; showTrashConfirm = true }
                )
            }
        }
    }

    if (showEditDhikr) {
        AlertDialog(
            onDismissRequest = { showEditDhikr = false },
            title = { Text("تعديل الذكر", color = palette.text) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("التعديلات شخصية ومحفوظة على جهازك، ولا تغيّر النص الأصلي الموثق.", color = palette.muted, fontSize = 11.sp)
                    OutlinedTextField(editTitle, { editTitle = it }, label = { Text("عنوان الذكر") }, singleLine = true)
                    OutlinedTextField(editText, { editText = it }, label = { Text("نص الذكر") }, minLines = 3)
                    OutlinedTextField(editVirtue, { editVirtue = it }, label = { Text("الفائدة والفضل") }, minLines = 2)
                    OutlinedTextField(editSource, { editSource = it }, label = { Text("المصدر") }, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editTitle.isNotBlank() && editText.isNotBlank()) {
                        onEditDhikr(item.copy(title = editTitle.trim(), text = editText.trim(), virtue = editVirtue.trim(), source = editSource.trim()))
                    }
                    showEditDhikr = false
                }) { Text("حفظ التعديلات") }
            },
            dismissButton = { TextButton(onClick = { showEditDhikr = false }) { Text("إلغاء") } },
            containerColor = palette.surface
        )
    }

    if (showNoteDialog) {
        AlertDialog(
            onDismissRequest = { noteText = note; showNoteDialog = false },
            title = { Text("ملاحظتي على هذا الذكر", color = palette.text) },
            text = {
                Column {
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it.take(2000) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        maxLines = 7,
                        label = { Text("ملاحظة شخصية") }
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("تُحفظ الملاحظة محليًا على هذا الجهاز، ولا تُضاف إلى نص الذكر.", color = palette.muted, fontSize = 10.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { onSaveNote(noteText); showNoteDialog = false }) { Text("حفظ") }
            },
            dismissButton = {
                Row {
                    if (note.isNotBlank()) {
                        TextButton(onClick = { noteText = ""; onSaveNote(""); showNoteDialog = false }) { Text("حذف") }
                    }
                    TextButton(onClick = { noteText = note; showNoteDialog = false }) { Text("إلغاء") }
                }
            },
            containerColor = palette.surface
        )
    }

    if (showTrashConfirm) {
        AlertDialog(
            onDismissRequest = { showTrashConfirm = false },
            title = { Text("نقل الذكر إلى سلة المحذوفات؟", color = palette.text) },
            text = { Text("سيختفي من القوائم، ويمكنك استعادته خلال 30 يومًا من سلة المحذوفات. لن يُحذف النص الأصلي من حزمة المحتوى.", color = palette.muted) },
            confirmButton = { TextButton(onClick = { onMoveToTrash(); showTrashConfirm = false }) { Text("نقل إلى السلة") } },
            dismissButton = { TextButton(onClick = { showTrashConfirm = false }) { Text("إلغاء") } },
            containerColor = palette.surface
        )
    }
}
