package ai.bfb.azkar.quran.ui

import ai.bfb.azkar.domain.quran.QuranAyahReference
import ai.bfb.azkar.domain.quran.QuranMemorizationSession
import ai.bfb.azkar.domain.quran.QuranMaskMode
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
    onReferenceChange: (QuranAyahReference) -> Unit,
    onExpandScope: (QuranMaskMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val words = remember(ayahText) { ayahText.trim().split(Regex("\\s+")).filter(String::isNotBlank) }
    val storedMask = session.wordMasks.firstOrNull { it.reference == reference }
    val currentMask = storedMask ?: when (session.mode) {
        QuranMaskMode.SELECTED_WORDS -> QuranWordMask(reference, emptySet())
        else -> QuranWordMask(reference, words.indices.toSet())
    }
    var showExitConfirmation by remember { mutableStateOf(false) }
    val revealedCount = currentMask.revealedWordIndexes.size
    val hiddenCount = currentMask.hiddenWordIndexes.size
    val completedAyahCount = session.references.count { itemReference ->
        val mask = session.wordMasks.firstOrNull { it.reference == itemReference }
        mask != null && mask.revealedWordIndexes.containsAll(mask.hiddenWordIndexes)
    }
    fun saveMask(mask: QuranWordMask, mode: QuranMaskMode = session.mode) {
        onSessionChange(
            session.copy(
                mode = mode,
                wordMasks = session.wordMasks.filterNot { it.reference == reference } + mask
            )
        )
    }
    fun changeMode(mode: QuranMaskMode) {
        val mask = when (mode) {
            QuranMaskMode.SELECTED_WORDS -> QuranWordMask(reference, emptySet())
            QuranMaskMode.FULL_AYAH, QuranMaskMode.PROGRESSIVE ->
                QuranWordMask(reference, words.indices.toSet())
            QuranMaskMode.PAGE, QuranMaskMode.SURAH -> currentMask
        }
        saveMask(mask, mode)
    }
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { showExitConfirmation = true }) { Text("رجوع", color = MaterialTheme.colorScheme.primary) }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("جلسة الحفظ", color = MaterialTheme.colorScheme.primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("سورة ${reference.surah} • آية ${reference.ayah}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                }
                Text(
                    if (session.mode == QuranMaskMode.SELECTED_WORDS) "مخفية: $hiddenCount"
                    else "كشف: $revealedCount/$hiddenCount",
                    color = MaterialTheme.colorScheme.secondary,
                    fontSize = 11.sp,
                    modifier = Modifier.semantics {
                        contentDescription = if (session.mode == QuranMaskMode.SELECTED_WORDS) {
                            "عدد الكلمات المحددة للإخفاء: $hiddenCount"
                        } else {
                            "تم كشف $revealedCount كلمة من أصل $hiddenCount"
                        }
                    }
                )
            }
            if (session.mode == QuranMaskMode.PAGE || session.mode == QuranMaskMode.SURAH) {
                val currentIndex = session.references.indexOf(reference).coerceAtLeast(0)
                Text(
                    if (session.mode == QuranMaskMode.PAGE) "جلسة صفحة كاملة • ${session.references.size} آية" else "جلسة سورة كاملة • ${session.references.size} آية",
                    color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                )
                Text("تم كشف $completedAyahCount من ${session.references.size} آية", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { if (currentIndex > 0) onReferenceChange(session.references[currentIndex - 1]) }, enabled = currentIndex > 0) { Text("الآية السابقة") }
                    Text("${currentIndex + 1} / ${session.references.size}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    TextButton(onClick = { if (currentIndex < session.references.lastIndex) onReferenceChange(session.references[currentIndex + 1]) }, enabled = currentIndex < session.references.lastIndex) { Text("الآية التالية") }
                }
                Text("اضغط على الكلمات لإظهارها، والتنقل بين الآيات يحفظ تقدم كل آية تلقائيًا.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            } else {
                Text("طريقة التسميع", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        QuranMaskMode.PROGRESSIVE to "تدريجي",
                        QuranMaskMode.FULL_AYAH to "الآية كاملة",
                        QuranMaskMode.SELECTED_WORDS to "كلمات مختارة"
                    ).forEach { (mode, label) ->
                        if (session.mode == mode) {
                            Button(onClick = { }, enabled = false, modifier = Modifier.weight(1f)) { Text(label, fontSize = 10.sp) }
                        } else {
                            OutlinedButton(onClick = { changeMode(mode) }, modifier = Modifier.weight(1f)) { Text(label, fontSize = 10.sp) }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { onExpandScope(QuranMaskMode.PAGE) }, modifier = Modifier.weight(1f)) { Text("تدريب الصفحة") }
                    OutlinedButton(onClick = { onExpandScope(QuranMaskMode.SURAH) }, modifier = Modifier.weight(1f)) { Text("تدريب السورة") }
                }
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
                        when (session.mode) {
                            QuranMaskMode.PROGRESSIVE -> "اضغط على الكلمة لإظهارها تدريجيًا."
                            QuranMaskMode.FULL_AYAH -> "الآية مخفية بالكامل. استخدم زر إظهار الآية أو إخفائها."
                            QuranMaskMode.SELECTED_WORDS -> "اضغط على الكلمات التي تريد إخفاءها، واضغط مجددًا لإظهارها."
                            QuranMaskMode.PAGE, QuranMaskMode.SURAH -> "اضغط على الكلمة لإظهارها تدريجيًا."
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp,
                        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
                    )
                    if (session.mode == QuranMaskMode.FULL_AYAH) {
                        Text(
                            if (currentMask.revealedWordIndexes.containsAll(currentMask.hiddenWordIndexes)) words.joinToString(" ") else "ــــــــــــــــــــــــــــــــــــــــ",
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp).semantics {
                                contentDescription = if (currentMask.revealedWordIndexes.containsAll(currentMask.hiddenWordIndexes)) {
                                    "الآية ظاهرة بالكامل"
                                } else {
                                    "الآية مخفية بالكامل"
                                }
                            },
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 24.sp, textAlign = TextAlign.Center
                        )
                    } else {
                        words.forEachIndexed { index, word ->
                            val isHidden = index in currentMask.hiddenWordIndexes && index !in currentMask.revealedWordIndexes
                            TextButton(
                                onClick = {
                                    when (session.mode) {
                                        QuranMaskMode.PROGRESSIVE, QuranMaskMode.PAGE, QuranMaskMode.SURAH -> {
                                            val next = currentMask.copy(revealedWordIndexes = currentMask.revealedWordIndexes + index)
                                            saveMask(next)
                                        }
                                        QuranMaskMode.SELECTED_WORDS -> {
                                            val nextHidden = if (index in currentMask.hiddenWordIndexes) currentMask.hiddenWordIndexes - index else currentMask.hiddenWordIndexes + index
                                            val nextRevealed = currentMask.revealedWordIndexes - index
                                            saveMask(currentMask.copy(hiddenWordIndexes = nextHidden, revealedWordIndexes = nextRevealed))
                                        }
                                        else -> Unit
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().semantics {
                                    contentDescription = when {
                                        isHidden -> "كلمة مخفية رقم ${index + 1}، اضغط لإظهارها"
                                        session.mode == QuranMaskMode.SELECTED_WORDS -> "كلمة رقم ${index + 1}: $word، اضغط لإخفائها"
                                        else -> "كلمة رقم ${index + 1}: $word، تم كشفها"
                                    }
                                },
                                enabled = session.mode == QuranMaskMode.SELECTED_WORDS || isHidden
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
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        val reset = when (session.mode) {
                            QuranMaskMode.SELECTED_WORDS -> currentMask.copy(hiddenWordIndexes = emptySet(), revealedWordIndexes = emptySet())
                            else -> currentMask.copy(revealedWordIndexes = emptySet())
                        }
                        saveMask(reset)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(if (session.mode == QuranMaskMode.SELECTED_WORDS) "إظهار الكلمات" else "إخفاء الكل") }
                Button(
                    onClick = {
                        val reveal = currentMask.copy(revealedWordIndexes = currentMask.hiddenWordIndexes)
                        saveMask(reveal)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(if (session.mode == QuranMaskMode.FULL_AYAH) "إظهار الآية" else "إظهار الكل") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { onMarkResult(false) }, modifier = Modifier.weight(1f)) { Text(if (session.mode == QuranMaskMode.PAGE || session.mode == QuranMaskMode.SURAH) "أحتاج مراجعة الجلسة" else "أحتاج مراجعة") }
                Button(onClick = { onMarkResult(true) }, modifier = Modifier.weight(1f)) { Text(if (session.mode == QuranMaskMode.PAGE || session.mode == QuranMaskMode.SURAH) "أتقنت الجلسة" else "أتقنت الحفظ") }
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
