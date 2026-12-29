package ai.bfb.azkar

import android.text.Html
import ai.bfb.azkar.domain.quran.QuranAyahSharePayload
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TafsirEditionSelector(selectedId: String, onSelect: (String) -> Unit, accent: Color, text: Color) {
    val editions = listOf(
        "ar.muyassar" to "الميسر", "ar.ibn-kathir" to "ابن كثير",
        "ar.tabari" to "الطبري", "ar.saddi" to "السعدي", "ar.baghawi" to "البغوي"
    )
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        editions.forEach { (id, label) ->
            FilterChip(
                selected = selectedId == id,
                onClick = { onSelect(id) },
                label = { Text(label, fontSize = 10.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accent.copy(alpha = .16f),
                    selectedLabelColor = text
                )
            )
        }
    }
}

/** Host passes commentary only after verifying the installed offline edition. */
@Composable
fun OfflineTafsirContent(commentary: String, editionLabel: String, surface: Color, text: Color, accent: Color, muted: Color) {
    val darkSurface = surface.luminance() < .5f
    Card(
        colors = CardDefaults.cardColors(containerColor = if (darkSurface) Color(0xFF102F29) else Color(0xFFF2F7F3)),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Color(0xFFC5A45D).copy(alpha = .72f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.fillMaxWidth().heightIn(max = 340.dp).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.width(4.dp).height(30.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFD1AE63)))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("التفسير", color = Color(0xFFD1AE63), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("$editionLabel • دون إنترنت", color = muted, fontSize = 10.sp)
                }
            }
            HorizontalDivider(color = Color(0xFFC5A45D).copy(alpha = .35f))
            Text(
                Html.fromHtml(commentary, Html.FROM_HTML_MODE_COMPACT).toString(),
                color = if (darkSurface) Color(0xFFE7F1EC) else Color(0xFF24483D),
                fontSize = 14.sp, lineHeight = 25.sp,
                style = androidx.compose.ui.text.TextStyle(textDirection = androidx.compose.ui.text.style.TextDirection.Rtl)
            )
        }
    }
}

@Composable
fun QuranReaderMediaPlayer(
    reciterName: String, recitationName: String, isPlaying: Boolean, isStarting: Boolean,
    positionMs: Int, durationMs: Int, volume: Float, error: String?,
    onPlayPause: () -> Unit, onStop: () -> Unit, onSeek: (Int) -> Unit,
    onVolumeChange: (Float) -> Unit, onChooseReciter: () -> Unit, onOpenLibrary: () -> Unit,
    accent: Color, depthMultiplier: Float = 1f
) {
    val safeDuration = durationMs.coerceAtLeast(0)
    val progress = if (safeDuration > 0) positionMs.coerceIn(0, safeDuration).toFloat() / safeDuration else 0f
    fun timeLabel(value: Int): String {
        val seconds = value.coerceAtLeast(0) / 1000
        return "%d:%02d".format(seconds / 60, seconds % 60)
    }
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF8F1)),
        border = BorderStroke(1.dp, Color(0xFFC7A45D).copy(alpha = .75f)),
        elevation = CardDefaults.cardElevation(defaultElevation = (3f * depthMultiplier.coerceIn(0.5f, 1.8f)).dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("مشغل القرآن", color = Color(0xFF76551D), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text(if (recitationName.isBlank()) reciterName else "$reciterName • $recitationName", color = Color(0xFF33483F), fontSize = 10.sp, maxLines = 1)
                }
                TextButton(onClick = onChooseReciter) { Text("القارئ", color = accent, fontSize = 11.sp) }
                TextButton(onClick = onOpenLibrary) { Text("التنزيلات", color = accent, fontSize = 11.sp) }
            }
            Slider(value = progress, onValueChange = { if (safeDuration > 0) onSeek((it * safeDuration).toInt()) }, enabled = safeDuration > 0, modifier = Modifier.fillMaxWidth().height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(timeLabel(positionMs), color = Color(0xFF52645B), fontSize = 9.sp)
                Spacer(Modifier.weight(1f))
                Text(timeLabel(safeDuration), color = Color(0xFF52645B), fontSize = 9.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onVolumeChange((volume - 0.1f).coerceAtLeast(0f)) }) { Text("−", color = accent, fontSize = 17.sp) }
                Text("الصوت", color = Color(0xFF52645B), fontSize = 10.sp)
                Slider(value = volume.coerceIn(0f, 1f), onValueChange = onVolumeChange, modifier = Modifier.weight(1f).height(22.dp))
                TextButton(onClick = { onVolumeChange((volume + 0.1f).coerceAtMost(1f)) }) { Text("+", color = accent, fontSize = 17.sp) }
                Button(onClick = onPlayPause, enabled = !isStarting) {
                    Text(when { isStarting -> "جارٍ التجهيز"; isPlaying -> "إيقاف مؤقت"; else -> "تشغيل" }, fontSize = 10.sp)
                }
                TextButton(onClick = onStop, enabled = isPlaying || isStarting || positionMs > 0) { Text("إيقاف", color = accent, fontSize = 10.sp) }
            }
            if (error != null) Text(error, color = Color(0xFFB3261E), fontSize = 10.sp)
        }
    }
}

@Composable
fun QuranTranslationStudyCard(payload: QuranAyahSharePayload, surface: Color, text: Color, accent: Color, muted: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = surface),
        border = BorderStroke(1.dp, accent.copy(alpha = .45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("ترجمة الآية", color = accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            val translation = payload.translation
            if (translation == null) Text("لا توجد ترجمة مثبتة ومرخّصة لهذه الآية حاليًا.", color = muted, fontSize = 11.sp)
            else {
                Text(translation.text, color = text, fontSize = 15.sp, lineHeight = 24.sp)
                Text("${translation.translatorOrPublisher} • ${translation.edition}", color = accent, fontSize = 10.sp)
                Text("${translation.sourceUrl}\n${translation.licenseName} • ${translation.licenseUrl}", color = muted, fontSize = 9.sp)
            }
        }
    }
}
