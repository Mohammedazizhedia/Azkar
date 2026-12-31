package ai.bfb.azkar.quran.ui

import ai.bfb.azkar.domain.quran.QuranAyahReference
import ai.bfb.azkar.domain.quran.QuranMemorizationSession
import ai.bfb.azkar.domain.quran.QuranWordMask
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun QuranHifzEntryDialog(
    surahAyahCount: (Int) -> Int,
    onDismiss: () -> Unit,
    onStart: (QuranAyahReference) -> Unit
) {
    var surah by remember { mutableStateOf("1") }
    var ayah by remember { mutableStateOf("1") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تحديد موضع الحفظ") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.OutlinedTextField(
                    surah, { surah = it.filter(Char::isDigit); error = null },
                    label = { Text("رقم السورة (1–114)") }, singleLine = true
                )
                androidx.compose.material3.OutlinedTextField(
                    ayah, { ayah = it.filter(Char::isDigit); error = null },
                    label = { Text("رقم الآية") }, singleLine = true
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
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
            }) { Text("ابدأ الحفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
fun QuranHifzPracticeScreen(
    reference: QuranAyahReference,
    ayahText: String,
    session: QuranMemorizationSession,
    onSessionChange: (QuranMemorizationSession) -> Unit,
    onMarkResult: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val words = remember(ayahText) { ayahText.trim().split(Regex("\\s+")).filter(String::isNotBlank) }
    val currentMask = session.wordMasks.firstOrNull { it.reference == reference }
        ?: QuranWordMask(reference, words.indices.toSet())
    var showExitConfirmation by remember { mutableStateOf(false) }
    val revealedCount = currentMask.revealedWordIndexes.size
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { showExitConfirmation = true }) { Text("رجوع", color = MaterialTheme.colorScheme.primary) }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("جلسة الحفظ", color = MaterialTheme.colorScheme.primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("سورة ${reference.surah} • آية ${reference.ayah}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                }
                Text("${revealedCount}/${currentMask.hiddenWordIndexes.size}", color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
            }
            Card(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "اضغط على كل موضع لإظهار الكلمة تدريجيًا.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp,
                        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
                    )
                    words.forEachIndexed { index, word ->
                        val isHidden = index in currentMask.hiddenWordIndexes && index !in currentMask.revealedWordIndexes
                        TextButton(
                            onClick = {
                                val nextMask = currentMask.copy(revealedWordIndexes = currentMask.revealedWordIndexes + index)
                                onSessionChange(session.copy(wordMasks = session.wordMasks.filterNot { it.reference == reference } + nextMask))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (isHidden) "ـــــــــ" else word,
                                color = if (isHidden) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                                fontSize = 22.sp, textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        val reset = currentMask.copy(revealedWordIndexes = emptySet())
                        onSessionChange(session.copy(wordMasks = session.wordMasks.filterNot { it.reference == reference } + reset))
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("إخفاء الكل") }
                Button(
                    onClick = {
                        val reveal = currentMask.copy(revealedWordIndexes = currentMask.hiddenWordIndexes)
                        onSessionChange(session.copy(wordMasks = session.wordMasks.filterNot { it.reference == reference } + reveal))
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("إظهار الكل") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { onMarkResult(false) }, modifier = Modifier.weight(1f)) { Text("أحتاج مراجعة") }
                Button(onClick = { onMarkResult(true) }, modifier = Modifier.weight(1f)) { Text("أتقنت الحفظ") }
            }
        }
    }
    if (showExitConfirmation) {
        AlertDialog(
            onDismissRequest = { showExitConfirmation = false },
            title = { Text("حفظ تقدم الجلسة؟") },
            text = { Text("سيتم الاحتفاظ بالكلمات التي كشفتها لتكمل لاحقًا.") },
            confirmButton = { TextButton(onClick = { showExitConfirmation = false; onBack() }) { Text("حفظ والعودة") } },
            dismissButton = { TextButton(onClick = { showExitConfirmation = false }) { Text("متابعة") } }
        )
    }
}
