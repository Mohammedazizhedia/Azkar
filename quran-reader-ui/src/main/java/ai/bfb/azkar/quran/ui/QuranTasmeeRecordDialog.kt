package ai.bfb.azkar.quran.ui

import ai.bfb.azkar.domain.quran.QuranAyahReference
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp

@Composable
fun QuranTasmeeRecordDialog(
    surahAyahCount: (Int) -> Int,
    onDismiss: () -> Unit,
    onStart: (QuranAyahReference) -> Unit
) {
    var surah by remember { mutableStateOf("1") }
    var ayah by remember { mutableStateOf("1") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("بدء جلسة التسميع") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(surah, { surah = it.filter(Char::isDigit); error = null }, label = { Text("رقم السورة") }, singleLine = true)
                OutlinedTextField(ayah, { ayah = it.filter(Char::isDigit); error = null }, label = { Text("رقم الآية") }, singleLine = true)
                Text("سيُحفظ التسجيل محليًا على هذا الجهاز فقط.",)
                error?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(onClick = {
                runCatching {
                    val surahNumber = surah.toInt()
                    val ayahNumber = ayah.toInt()
                    require(ayahNumber in 1..surahAyahCount(surahNumber)) { "رقم الآية غير موجود في السورة." }
                    QuranAyahReference(surahNumber, ayahNumber)
                }.onSuccess(onStart).onFailure { error = it.message ?: "راجع رقم السورة والآية." }
            }) { Text("ابدأ التسجيل") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
