package ai.bfb.azkar.quran.ui

import ai.bfb.azkar.OfflineTafsirContent
import androidx.compose.foundation.lazy.items

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class QuranTafsirEditionOption(val id: String, val label: String)

@Composable
fun QuranTafsirStudyScreen(
    editions: List<QuranTafsirEditionOption>,
    selectedEditionId: String?,
    surahNumber: String,
    ayahNumber: String,
    commentary: String?,
    editionLabel: String,
    errorMessage: String?,
    onSelectEdition: (String) -> Unit,
    onSurahChange: (String) -> Unit,
    onAyahChange: (String) -> Unit,
    onLookup: () -> Unit,
    onOpenDownloads: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onBack) { Text("رجوع") }
            Text("مركز التفسير", color = Color(0xFFC6A66A), fontSize = 18.sp)
            TextButton(onClick = onOpenDownloads) { Text("التنزيلات") }
        }
        if (editions.isEmpty()) {
            Text("لا توجد نسخة تفسير مثبتة دون اتصال.")
            Button(onClick = onOpenDownloads) { Text("افتح مركز تنزيل التفاسير") }
        } else {
            Text("اختر التفسير المثبت")
            QuranTafsirEditionSelector(editions, selectedEditionId, onSelectEdition)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = surahNumber, onValueChange = onSurahChange,
                    label = { Text("السورة") }, singleLine = true, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = ayahNumber, onValueChange = onAyahChange,
                    label = { Text("الآية") }, singleLine = true, modifier = Modifier.weight(1f)
                )
                Button(onClick = onLookup, enabled = selectedEditionId != null) { Text("عرض") }
            }
            errorMessage?.let { Text(it, color = Color(0xFFB3261E), fontSize = 11.sp) }
            if (commentary != null) {
                OfflineTafsirContent(
                    commentary = commentary,
                    editionLabel = editionLabel,
                    surface = Color(0xFF17201B),
                    text = Color(0xFFE8EEE8),
                    accent = Color(0xFFC6A66A),
                    muted = Color(0xFFB7B7A9)
                )
            } else {
                Text("أدخل رقم السورة والآية لعرض التفسير المحفوظ على الجهاز.", color = Color(0xFF777777), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun QuranTafsirEditionSelector(
    editions: List<QuranTafsirEditionOption>,
    selectedId: String?,
    onSelect: (String) -> Unit
) {
    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(editions, key = { it.id }) { edition ->
            androidx.compose.material3.FilterChip(
                selected = selectedId == edition.id,
                onClick = { onSelect(edition.id) },
                label = { Text(edition.label, fontSize = 10.sp) }
            )
        }
    }
}
