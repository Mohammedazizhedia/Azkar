package ai.bfb.azkar.quran.ui

import ai.bfb.azkar.domain.quran.QuranAyahReference
import ai.bfb.azkar.domain.quran.QuranTasmeeAttempt
import ai.bfb.azkar.domain.quran.QuranTasmeeWordStatus
import ai.bfb.azkar.domain.quran.TextComparisonStatus
import ai.bfb.azkar.domain.quran.QuranMemorizationMistake
import ai.bfb.azkar.domain.quran.QuranMistakeKind
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun QuranTasmeeAttemptReviewDialog(
    attempt: QuranTasmeeAttempt,
    surahAyahCount: (Int) -> Int,
    onDismiss: () -> Unit,
    onSaveMistake: (QuranMemorizationMistake) -> Unit
) {
    var showMistakeEditor by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("مراجعة جلسة التسميع") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    when (attempt.textComparisonStatus) {
                        TextComparisonStatus.NOT_RUN -> "لم تُجرَ مقارنة آلية. يمكنك تثبيت محرك التسميع الاختياري من مركز التنزيل."
                        TextComparisonStatus.UNAVAILABLE -> "تعذر إكمال التحليل في هذه الجلسة."
                        TextComparisonStatus.ASSISTIVE_ONLY -> "نتيجة مساعدة فقط؛ لا تُعتمد وحدها للحكم على صحة التلاوة."
                    },
                    fontSize = 12.sp
                )
                attempt.scorePercent?.let { Text("دقة الكلمات التي وصل إليها: $it%") }
                    ?: Text("دقة الكلمات المقروءة: غير محسومة بالكامل")
                attempt.overallPercent?.let { Text("نتيجة المقطع كاملًا: $it%") }
                    ?: Text("نتيجة المقطع كاملًا: غير متاحة")
                Text("النص الذي التقطه المحرك", fontSize = 13.sp)
                Text(attempt.recognizedTranscript ?: "لا يوجد نص تعرف محفوظ لهذه الجلسة.", fontSize = 14.sp)
                if (attempt.wordFeedback.isNotEmpty()) {
                    Text("مراجعة الكلمات", fontSize = 13.sp)
                    attempt.wordFeedback.take(MAX_VISIBLE_WORD_FEEDBACK).forEach { word ->
                        val expected = word.expectedWord ?: "—"
                        val heard = word.recognizedWord ?: "—"
                        Text("${word.passageWordIndex + 1}. $expected  ←  $heard", fontSize = 14.sp)
                        Text(
                            "${word.status.arabicLabel()} • سورة ${word.reference.surah} • آية ${word.reference.ayah}",
                            fontSize = 11.sp,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (attempt.wordFeedback.size > MAX_VISIBLE_WORD_FEEDBACK) {
                        Text("يظهر أول $MAX_VISIBLE_WORD_FEEDBACK موضعًا؛ بقية الكلمات محفوظة ضمن الجلسة.")
                    }
                } else {
                    Text("لا توجد مطابقة موثوقة داخل الآيات المحددة، لذلك لم تُحتسب أخطاء أو درجة.")
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("إغلاق") } },
        dismissButton = {
            TextButton(onClick = { showMistakeEditor = true }) { Text("إضافة موضع يدوي") }
        }
    )
    if (showMistakeEditor) {
        QuranTasmeeMistakeDialog(
            surahAyahCount = surahAyahCount,
            onDismiss = { showMistakeEditor = false },
            onSave = {
                onSaveMistake(it)
                showMistakeEditor = false
            }
        )
    }
}

private fun QuranTasmeeWordStatus.arabicLabel(): String = when (this) {
    QuranTasmeeWordStatus.CORRECT -> "مطابقة"
    QuranTasmeeWordStatus.APPARENT_OMISSION -> "سقط محتمل"
    QuranTasmeeWordStatus.APPARENT_INSERTION -> "زيادة محتملة"
    QuranTasmeeWordStatus.UNCERTAIN -> "غير محسوم"
    QuranTasmeeWordStatus.UNATTEMPTED -> "لم يُقرأ بعد"
}

private const val MAX_VISIBLE_WORD_FEEDBACK = 120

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
