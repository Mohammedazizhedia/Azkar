package ai.bfb.azkar.quran.ui

import ai.bfb.azkar.domain.quran.QuranWordMeaning
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun QuranWordMeaningDialog(
    meaning: QuranWordMeaning,
    onDismiss: () -> Unit,
    onOpenTafsir: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(meaning.exactWord) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(meaning.meaningArabic)
                Text("سورة ${meaning.surahNumber} • آية ${meaning.ayahNumber} • كلمة ${meaning.wordIndex}", fontSize = 10.sp)
                Text("المصدر: ${meaning.sourceName} • ${meaning.edition}", fontSize = 10.sp)
                Text("الترخيص: ${meaning.licenseName}", fontSize = 10.sp)
                Text(meaning.sourceUrl, fontSize = 9.sp)
                Text(meaning.licenseUrl, fontSize = 9.sp)
            }
        },
        confirmButton = { TextButton(onClick = onOpenTafsir) { Text("فتح التفسير") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إغلاق") } }
    )
}
