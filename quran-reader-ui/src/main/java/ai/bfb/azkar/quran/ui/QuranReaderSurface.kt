package ai.bfb.azkar.quran.ui

import ai.bfb.azkar.quranws.QuranWsPageSurface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class QuranReaderSurfacePage(
    val pageNumber: Int,
    val surahName: String = "مصحف المدينة",
    val juzNumber: Int? = null,
    val hizbNumber: Int? = null,
    val pageBytes: ByteArray,
    val letterLayerBytes: ByteArray?,
    val tajweedSchemeBytes: ByteArray? = null,
    val ornamentsBytes: ByteArray? = null,
    val selectedAyahs: Set<Pair<Int, Int>> = emptySet(),
    val highlightWordKeys: Set<String> = emptySet(),
    val highlightWordTextByKey: Map<String, String> = emptyMap()
) {
    init {
        require(pageNumber in 1..604 && surahName.isNotBlank())
        require(pageBytes.isNotEmpty())
    }
}

data class QuranReaderAppearance(
    val presentationStage: Int = 0,
    val zoomStep: Int = 0,
    val tajweedEnabled: Boolean = false,
    val marker3dEnabled: Boolean = true,
    val marker3dDepth: Float = 1f,
    val surahFramesEnabled: Boolean = true,
    val surahHeader3dEnabled: Boolean = true,
    val ornamentsEnabled: Boolean = true,
    val paperColorArgb: Int = -1,
    val ornamentStyle: String = "mushaf-hafs-madinah-kabir"
) {
    init {
        require(presentationStage in 0..2 && zoomStep in 0..4)
        require(marker3dDepth in 0.5f..1.8f)
    }
}

/**
 * Shared reader chrome around the verified QVP page renderer.
 * The host supplies page data, persistence, audio, tafsir and navigation callbacks.
 */
@Composable
fun QuranReaderSurface(
    page: QuranReaderSurfacePage,
    appearance: QuranReaderAppearance,
    onAppearanceChange: (QuranReaderAppearance) -> Unit,
    onBack: () -> Unit,
    onPageSwipe: (Int) -> Unit,
    onOpenPagePicker: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenBookmarkLibrary: () -> Unit,
    onOpenTafsir: () -> Unit,
    onOpenRecitations: () -> Unit,
    onOpenDownloads: () -> Unit,
    statusMessage: String? = null,
    onWordTap: ((String) -> Boolean)? = null,
    onWordLongPress: ((String) -> Unit)? = null,
    onEmptyPageTap: (() -> Unit)? = null,
    onVerticalSwipe: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier,
    onMarkPageRead: (() -> Unit)? = null,
    onSaveBookmark: (() -> Unit)? = null,
    onSaveNote: (() -> Unit)? = null
) {
    var settingsOpen by remember { mutableStateOf(false) }
    val handleReaderBack = {
        if (appearance.presentationStage > 0) {
            onAppearanceChange(appearance.copy(presentationStage = appearance.presentationStage - 1))
        } else {
            onBack()
        }
    }
    BackHandler(enabled = appearance.presentationStage > 0) { handleReaderBack() }
    Surface(modifier = modifier.fillMaxSize(), color = Color(0xFF101512)) {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
                if (appearance.presentationStage < 2) {
                    Row(
                        Modifier.fillMaxWidth().background(Color(0xFF171E19))
                            .padding(horizontal = 10.dp, vertical = if (appearance.presentationStage == 1) 3.dp else 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TextButton(onClick = handleReaderBack) { Text("رجوع", color = Color(0xFFC6A66A), fontSize = 10.sp) }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(page.surahName, color = Color(0xFFF5F0E4), fontSize = if (appearance.presentationStage == 1) 12.sp else 14.sp)
                            Text(
                                if (page.juzNumber != null && page.hizbNumber != null) "الجزء ${page.juzNumber} • الحزب ${page.hizbNumber}" else "رواية حفص • مصحف المدينة",
                                color = Color(0xFFB7B7A9), fontSize = 8.sp
                            )
                        }
                        if (appearance.presentationStage == 0) {
                            TextButton(onClick = onOpenSearch) { Text("بحث", color = Color(0xFFC6A66A), fontSize = 10.sp) }
                        }
                        TextButton(onClick = { settingsOpen = true }) { Text("إعدادات", color = Color(0xFFC6A66A), fontSize = 10.sp) }
                    }
                }
                if (appearance.presentationStage < 2) statusMessage?.let { message ->
                    Text(
                        message,
                        modifier = Modifier.fillMaxWidth().background(Color(0xFF332B1B))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        color = Color(0xFFE0C78F),
                        fontSize = 9.sp,
                        maxLines = 2
                    )
                }
                if (appearance.presentationStage == 0) {
                    Row(
                        Modifier.fillMaxWidth().background(Color(0xFF1B211D)).padding(horizontal = 8.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onOpenBookmarkLibrary) { Text("المحفوظات", color = Color(0xFFE0C78F), fontSize = 10.sp) }
                        TextButton(onClick = onOpenTafsir) { Text("التفسير", color = Color(0xFFE0C78F), fontSize = 10.sp) }
                        TextButton(onClick = onOpenRecitations) { Text("القراء", color = Color(0xFFE0C78F), fontSize = 10.sp) }
                        TextButton(onClick = onOpenDownloads) { Text("التنزيلات", color = Color(0xFFE0C78F), fontSize = 10.sp) }
                    }
                }
                BoxedReaderPage(
                    page = page,
                    appearance = appearance,
                    onAppearanceChange = onAppearanceChange,
                    onPageSwipe = onPageSwipe,
                    onWordTap = onWordTap,
                    onWordLongPress = onWordLongPress,
                    onEmptyPageTap = onEmptyPageTap,
                    onVerticalSwipe = onVerticalSwipe,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                if (appearance.presentationStage < 2) {
                    HorizontalDivider(color = Color(0xFF665638).copy(alpha = .6f))
                    Row(
                        Modifier.fillMaxWidth().background(Color(0xFF171E19))
                            .padding(horizontal = 8.dp, vertical = if (appearance.presentationStage == 1) 1.dp else 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (appearance.presentationStage == 0) {
                            Text("مصحف المدينة • حفص", color = Color(0xFFB7B7A9), fontSize = 9.sp)
                        }
                        TextButton(onClick = onOpenPagePicker) {
                            Text("صفحة ${page.pageNumber} / 604", color = Color(0xFFC6A66A), fontSize = 10.sp)
                        }
                        if (appearance.presentationStage == 0 && onSaveBookmark != null) {
                            TextButton(onClick = onSaveBookmark) { Text("حفظ", color = Color(0xFFE0C78F), fontSize = 8.sp) }
                        }
                        if (appearance.presentationStage == 0 && onSaveNote != null) {
                            TextButton(onClick = onSaveNote) { Text("ملاحظة", color = Color(0xFFE0C78F), fontSize = 8.sp) }
                        }
                        if (appearance.presentationStage == 0 && onMarkPageRead != null) {
                            TextButton(onClick = onMarkPageRead) { Text("تمت القراءة", color = Color(0xFFB8D1A2), fontSize = 8.sp) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                            TextButton(onClick = { onPageSwipe(-1) }) { Text("السابق", color = Color(0xFFE0C78F), fontSize = 9.sp) }
                            TextButton(onClick = { onPageSwipe(1) }) { Text("التالي", color = Color(0xFFE0C78F), fontSize = 9.sp) }
                        }
                    }
                }
            }
            if (appearance.presentationStage == 2) {
                Row(
                    modifier = Modifier.align(Alignment.TopStart)
                        .background(Color(0xDD171E19), RoundedCornerShape(bottomEnd = 12.dp))
                        .padding(horizontal = 3.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = handleReaderBack) { Text("رجوع", color = Color(0xFFE0C78F), fontSize = 10.sp) }
                    TextButton(onClick = onOpenPagePicker) { Text("${page.pageNumber}/604", color = Color(0xFFE0C78F), fontSize = 10.sp) }
                    TextButton(onClick = { settingsOpen = true }) { Text("إعدادات", color = Color(0xFFE0C78F), fontSize = 10.sp) }
                    TextButton(onClick = onOpenSearch) { Text("بحث", color = Color(0xFFE0C78F), fontSize = 10.sp) }
                }
            }
        }
    }

    if (settingsOpen) {
        AlertDialog(
            onDismissRequest = { settingsOpen = false },
            containerColor = Color(0xFF1B211D),
            title = { Text("إعدادات عرض المصحف", color = Color(0xFFE0C78F)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("مساحة الصفحة", color = Color.White, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("طبيعي", "توسيع", "تركيز").forEachIndexed { index, label ->
                            if (appearance.presentationStage == index) {
                                Button(onClick = { onAppearanceChange(appearance.copy(presentationStage = index)) }) { Text(label, fontSize = 10.sp) }
                            } else {
                                OutlinedButton(onClick = { onAppearanceChange(appearance.copy(presentationStage = index)) }) { Text(label, fontSize = 10.sp) }
                            }
                        }
                    }
                    SettingToggle("ألوان التجويد", appearance.tajweedEnabled) {
                        onAppearanceChange(appearance.copy(tajweedEnabled = it))
                    }
                    SettingToggle("إطار السورة", appearance.surahFramesEnabled) {
                        onAppearanceChange(appearance.copy(surahFramesEnabled = it))
                    }
                    SettingToggle("زخارف المصحف", appearance.ornamentsEnabled) {
                        onAppearanceChange(appearance.copy(ornamentsEnabled = it))
                    }
                    SettingToggle("علامات الآيات ثلاثية الأبعاد", appearance.marker3dEnabled) {
                        onAppearanceChange(appearance.copy(marker3dEnabled = it))
                    }
                    Text("عمق العلامة", color = Color.White, fontSize = 11.sp)
                    Slider(
                        value = appearance.marker3dDepth,
                        onValueChange = { onAppearanceChange(appearance.copy(marker3dDepth = it)) },
                        valueRange = 0.5f..1.8f
                    )
                }
            },
            confirmButton = { TextButton(onClick = { settingsOpen = false }) { Text("تم", color = Color(0xFFC6A66A)) } }
        )
    }
}

@Composable
private fun BoxedReaderPage(
    page: QuranReaderSurfacePage,
    appearance: QuranReaderAppearance,
    onAppearanceChange: (QuranReaderAppearance) -> Unit,
    onPageSwipe: (Int) -> Unit,
    onWordTap: ((String) -> Boolean)?,
    onWordLongPress: ((String) -> Unit)?,
    onEmptyPageTap: (() -> Unit)?,
    onVerticalSwipe: ((Int) -> Unit)?,
    modifier: Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .background(Color(0xFF101512))
            // Normal keeps the comfortable inset. Expand uses the full viewport while retaining
            // the page frame; Focus removes both the frame and all outer chrome.
            .padding(
                horizontal = if (appearance.presentationStage == 0) 5.dp else 0.dp,
                vertical = if (appearance.presentationStage == 0) 4.dp else 0.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        if (appearance.presentationStage < 2 && appearance.surahFramesEnabled) {
            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2B3029)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC6A66A).copy(alpha = .75f))
            ) {}
        }
        QuranWsPageSurface(
            pageBytes = page.pageBytes,
            letterLayerBytes = page.letterLayerBytes,
            tajweedSchemeBytes = page.tajweedSchemeBytes,
            tajweedEnabled = appearance.tajweedEnabled && page.tajweedSchemeBytes != null,
            paperColorArgb = appearance.paperColorArgb,
            modifier = Modifier.fillMaxSize().padding(
                when {
                    !appearance.surahFramesEnabled || appearance.presentationStage == 2 -> 0.dp
                    appearance.presentationStage == 1 -> 1.dp
                    else -> 3.dp
                }
            ),
            zoomStep = appearance.zoomStep,
            presentationStage = appearance.presentationStage,
            // Stage 1 uses QVP's native fill-height layout: open line leading to the available
            // viewport while keeping the printed glyph size and page proportions intact.
            // Stage 0 stays at the exact printed fit; Stage 2 removes chrome and the frame.
            fillHeight = appearance.presentationStage == 1,
            onWordTap = onWordTap,
            onWordLongPress = onWordLongPress,
            highlightWordKeys = page.highlightWordKeys,
            highlightWordTextByKey = page.highlightWordTextByKey,
            selectedAyahs = page.selectedAyahs,
            onPageSwipe = onPageSwipe,
            onEmptyPageTap = onEmptyPageTap,
            onVerticalSwipe = onVerticalSwipe,
            onPresentationPinchAtFit = { direction ->
                onAppearanceChange(appearance.copy(presentationStage = (appearance.presentationStage + direction).coerceIn(0, 2)))
                true
            },
            ayahMarker3dEnabled = appearance.marker3dEnabled,
            ayahMarker3dDepth = appearance.marker3dDepth,
            surahFramesEnabled = appearance.surahFramesEnabled,
            surahHeader3dEnabled = appearance.surahHeader3dEnabled,
            ornamentsBytes = page.ornamentsBytes,
            ornamentsEnabled = appearance.ornamentsEnabled && page.ornamentsBytes != null
        )
    }
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(label, color = Color.White, fontSize = 11.sp)
    }
}
