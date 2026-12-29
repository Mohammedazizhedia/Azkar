package ai.bfb.azkar.quran.ui

import ai.bfb.azkar.domain.quran.QuranAyahReference
import ai.bfb.azkar.domain.quran.QuranMemorizationMistake
import ai.bfb.azkar.domain.quran.QuranMistakeKind
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun QuranTasmeeMistakeDialog(
    surahAyahCount: (Int) -> Int,
    onDismiss: () -> Unit,
    onSave: (QuranMemorizationMistake) -> Unit
) {
    var surah by remember { mutableStateOf("1") }
    var ayah by remember { mutableStateOf("1") }
    var note by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf(QuranMistakeKind.OTHER) }
    var menuOpen by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل موضع خطأ") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(surah, { surah = it.filter(Char::isDigit); error = null }, label = { Text("رقم السورة") }, singleLine = true)
                OutlinedTextField(ayah, { ayah = it.filter(Char::isDigit); error = null }, label = { Text("رقم الآية") }, singleLine = true)
                TextButton(onClick = { menuOpen = true }) { Text("نوع الخطأ: ${kind.arabicLabel()}") }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    QuranMistakeKind.entries.forEach { option ->
                        DropdownMenuItem(text = { Text(option.arabicLabel()) }, onClick = { kind = option; menuOpen = false })
                    }
                }
                OutlinedTextField(note, { note = it.take(1_000) }, label = { Text("ملاحظة (اختياري)") }, minLines = 2)
                error?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error, fontSize = 11.sp) }
            }
        },
        confirmButton = {
            Button(onClick = {
                runCatching {
                    val s = surah.toInt()
                    val a = ayah.toInt()
                    require(a in 1..surahAyahCount(s)) { "رقم الآية غير موجود في السورة." }
                    QuranMemorizationMistake(
                        reference = QuranAyahReference(s, a),
                        kind = kind,
                        note = note.trim(),
                        occurredAtEpochMillis = System.currentTimeMillis()
                    )
                }.onSuccess(onSave).onFailure { error = it.message ?: "راجع موضع الخطأ." }
            }) { Text("حفظ الخطأ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

private fun QuranMistakeKind.arabicLabel(): String = when (this) {
    QuranMistakeKind.OMISSION -> "سقط"
    QuranMistakeKind.SUBSTITUTION -> "استبدال"
    QuranMistakeKind.ORDER -> "تقديم أو تأخير"
    QuranMistakeKind.REPETITION -> "تكرار"
    QuranMistakeKind.HESITATION -> "تردد"
    QuranMistakeKind.OTHER -> "أخرى"
}
