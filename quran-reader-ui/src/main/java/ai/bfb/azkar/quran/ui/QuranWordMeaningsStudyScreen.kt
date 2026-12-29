package ai.bfb.azkar.quran.ui

import ai.bfb.azkar.domain.quran.QuranWordMeaning
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun QuranWordMeaningsStudyScreen(
    hasOfflinePackage: Boolean,
    surahNumber: String,
    ayahNumber: String,
    words: List<QuranWordMeaning>,
    errorMessage: String?,
    onSurahChange: (String) -> Unit,
    onAyahChange: (String) -> Unit,
    onLookup: () -> Unit,
    onSelectWord: (QuranWordMeaning) -> Unit,
    onOpenDownloads: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onBack) { Text("رجوع") }
            Text("معاني الكلمات", color = Color(0xFFC6A66A), fontSize = 18.sp)
            TextButton(onClick = onOpenDownloads) { Text("التنزيلات") }
        }
        if (!hasOfflinePackage) {
            Text("حزمة معاني الكلمات غير مثبتة.")
            Button(onClick = onOpenDownloads) { Text("تنزيل معاني الكلمات") }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(surahNumber, onSurahChange, label = { Text("السورة") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(ayahNumber, onAyahChange, label = { Text("الآية") }, singleLine = true, modifier = Modifier.weight(1f))
                Button(onClick = onLookup) { Text("عرض") }
            }
            errorMessage?.let { Text(it, color = Color(0xFFB3261E), fontSize = 11.sp) }
            if (words.isEmpty()) Text("اختر سورة وآية لعرض معاني الكلمات المرتبطة بالنص.")
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(words, key = { it.qvpWordKey }) { word ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF17201B))) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(word.exactWord, color = Color(0xFFE6D4A8), fontSize = 18.sp)
                            Text(word.meaningArabic, color = Color(0xFFE8EEE8), fontSize = 14.sp)
                            Text("${word.sourceName} • ${word.edition} • ${word.licenseName}", color = Color(0xFFB7B7A9), fontSize = 9.sp)
                            TextButton(onClick = { onSelectWord(word) }) { Text("تفاصيل المصدر") }
                        }
                    }
                }
            }
        }
    }
}
