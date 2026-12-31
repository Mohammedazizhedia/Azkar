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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
    val highlightWordTextByKey: Map<String, String> = emptyMap(),
    val wordSidecarBytes: ByteArray? = null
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
    val marker3dEnabled: Boolean = false,
    val marker3dDepth: Float = 1f,
    val surahFramesEnabled: Boolean = true,
    val surahHeader3dEnabled: Boolean = false,
    val ornamentsEnabled: Boolean = true,
    val paperColorArgb: Int = -1,
    val ornamentStyle: String = "mushaf-hafs-madinah-kabir"
) {
    init {
        require(presentationStage in 0..2 && zoomStep in 0..3)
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
    onOpenTasmee: () -> Unit,
    onRequestOrnamentsDownload: () -> Unit,
    onRequestTajweedDownload: () -> Unit = {},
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
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
                if (appearance.presentationStage < 2) {
                    Row(
                        Modifier.fillMaxWidth().background(QuranVisualTokens.emeraldDeep)
                            .padding(horizontal = 10.dp, vertical = if (appearance.presentationStage == 1) 3.dp else 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TextButton(onClick = handleReaderBack) { Text("رجوع", color = QuranVisualTokens.goldMuted, fontSize = 10.sp) }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("القرآن الكريم", color = QuranVisualTokens.goldMuted, fontSize = 9.sp)
                            Text(page.surahName, color = MaterialTheme.colorScheme.onPrimary, fontSize = if (appearance.presentationStage == 1) 12.sp else 15.sp)
                            Text(
                                when {
                                    page.juzNumber != null && page.hizbNumber != null ->
                                        "الجزء ${page.juzNumber} • الحزب ${page.hizbNumber}"
                                    page.juzNumber != null -> "الجزء ${page.juzNumber} • رواية حفص"
                                    page.hizbNumber != null -> "الحزب ${page.hizbNumber} • رواية حفص"
                                    else -> "رواية حفص • مصحف المدينة"
                                },
                                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 8.sp
                            )
                        }
                        if (appearance.presentationStage == 0) {
                            TextButton(onClick = onOpenSearch) { Text("بحث", color = QuranVisualTokens.goldMuted, fontSize = 10.sp) }
                        }
                        TextButton(onClick = { settingsOpen = true }) { Text("إعدادات", color = QuranVisualTokens.goldMuted, fontSize = 10.sp) }
                    }
                }
                if (appearance.presentationStage < 2) statusMessage?.let { message ->
                    Row(
                        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            message,
                            modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                            color = QuranVisualTokens.goldMuted,
                            fontSize = 9.sp,
                            maxLines = 2
                        )
                        if (message.contains("صفحات مصحف المدينة غير مثبتة أو تالفة")) {
                            TextButton(onClick = onOpenDownloads) {
                                Text("تنزيل الصفحات", color = QuranVisualTokens.goldMuted, fontSize = 9.sp)
                            }
                        } else if (message.contains("النص القرآني العثماني غير مثبت")) {
                            TextButton(onClick = onOpenDownloads) {
                                Text("تنزيل النص", color = QuranVisualTokens.goldMuted, fontSize = 9.sp)
                            }
                        } else if (message.contains("ألوان الكلمات الصعبة تحتاج")) {
                            TextButton(onClick = onOpenDownloads) {
                                Text("تنزيل المعاني", color = QuranVisualTokens.goldMuted, fontSize = 9.sp)
                            }
                        }
                    }
                }
                if (appearance.presentationStage == 0) {
                    Row(
                        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 8.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onOpenBookmarkLibrary) { Text("المحفوظات", color = QuranVisualTokens.goldMuted, fontSize = 10.sp) }
                        TextButton(onClick = onOpenTafsir) { Text("التفسير", color = QuranVisualTokens.goldMuted, fontSize = 10.sp) }
                        TextButton(onClick = onOpenRecitations) { Text("القراء", color = QuranVisualTokens.goldMuted, fontSize = 10.sp) }
                        TextButton(onClick = onOpenDownloads) { Text("التنزيلات", color = QuranVisualTokens.goldMuted, fontSize = 10.sp) }
                        TextButton(onClick = onOpenTasmee) { Text("التسميع", color = QuranVisualTokens.goldMuted, fontSize = 10.sp) }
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
                    HorizontalDivider(color = QuranVisualTokens.goldMuted.copy(alpha = .6f))
                    Row(
                        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 8.dp, vertical = if (appearance.presentationStage == 1) 1.dp else 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (appearance.presentationStage == 0) {
                            Text("مصحف المدينة • حفص", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                        }
                        TextButton(onClick = onOpenPagePicker) {
                            Text("صفحة ${page.pageNumber} / 604", color = QuranVisualTokens.goldMuted, fontSize = 10.sp)
                        }
                        if (appearance.presentationStage == 0 && onSaveBookmark != null) {
                            TextButton(onClick = onSaveBookmark) { Text("حفظ", color = QuranVisualTokens.goldMuted, fontSize = 8.sp) }
                        }
                        if (appearance.presentationStage == 0 && onSaveNote != null) {
                            TextButton(onClick = onSaveNote) { Text("ملاحظة", color = QuranVisualTokens.goldMuted, fontSize = 8.sp) }
                        }
                        if (appearance.presentationStage == 0 && onMarkPageRead != null) {
                            TextButton(onClick = onMarkPageRead) { Text("تمت القراءة", color = QuranVisualTokens.success, fontSize = 8.sp) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                            TextButton(onClick = { onPageSwipe(-1) }) { Text("السابق", color = QuranVisualTokens.goldMuted, fontSize = 9.sp) }
                            TextButton(onClick = { onPageSwipe(1) }) { Text("التالي", color = QuranVisualTokens.goldMuted, fontSize = 9.sp) }
                        }
                    }
                }
            }
            if (appearance.presentationStage == 2) {
                Row(
                    modifier = Modifier.align(Alignment.TopStart)
                        .background(QuranVisualTokens.emeraldDeep, RoundedCornerShape(bottomEnd = 12.dp))
                        .padding(horizontal = 3.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = handleReaderBack) { Text("رجوع", color = QuranVisualTokens.goldMuted, fontSize = 10.sp) }
                    TextButton(onClick = onOpenPagePicker) { Text("${page.pageNumber}/604", color = QuranVisualTokens.goldMuted, fontSize = 10.sp) }
                    TextButton(onClick = { settingsOpen = true }) { Text("إعدادات", color = QuranVisualTokens.goldMuted, fontSize = 10.sp) }
                    TextButton(onClick = onOpenSearch) { Text("بحث", color = QuranVisualTokens.goldMuted, fontSize = 10.sp) }
                }
            }
        }
    }

    if (settingsOpen) {
        AlertDialog(
            onDismissRequest = { settingsOpen = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("إعدادات عرض المصحف", color = QuranVisualTokens.goldMuted) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("مساحة الصفحة", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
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
                    if (appearance.tajweedEnabled && page.tajweedSchemeBytes == null) {
                        Text("بيانات التجويد غير مثبتة أو تعذر قراءتها.", color = QuranVisualTokens.goldMuted, fontSize = 10.sp)
                        OutlinedButton(onClick = onRequestTajweedDownload) {
                            Text("إعادة تنزيل بيانات التجويد", fontSize = 10.sp)
                        }
                    }
                    SettingToggle("إطار السورة", appearance.surahFramesEnabled) {
                        onAppearanceChange(appearance.copy(surahFramesEnabled = it))
                    }
                    SettingToggle("زخارف المصحف", appearance.ornamentsEnabled) {
                        onAppearanceChange(appearance.copy(ornamentsEnabled = it))
                    }
                    if (page.ornamentsBytes == null) {
                        Text("الإطار الخارجي وزخارف رؤوس السور تحتاج الحزمة الإضافية؛ يظل إطار اسم السورة الأصلي ظاهرًا.", color = QuranVisualTokens.goldMuted, fontSize = 10.sp)
                        OutlinedButton(onClick = onRequestOrnamentsDownload) {
                            Text("تنزيل زخارف ورؤوس السور", fontSize = 10.sp)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { settingsOpen = false }) { Text("تم", color = QuranVisualTokens.goldMuted) } }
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
    Box(
        modifier = modifier
            .background(QuranVisualTokens.paper)
            .padding(
                horizontal = if (appearance.presentationStage == 0) 5.dp else 0.dp,
                vertical = if (appearance.presentationStage == 0) 4.dp else 0.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        QuranWsPageSurface(
            pageBytes = page.pageBytes,
            letterLayerBytes = page.letterLayerBytes,
            wordSidecarBytes = page.wordSidecarBytes,
            tajweedSchemeBytes = page.tajweedSchemeBytes,
            tajweedEnabled = appearance.tajweedEnabled && page.tajweedSchemeBytes != null,
            paperColorArgb = appearance.paperColorArgb,
            modifier = Modifier.fillMaxSize(),
            zoomStep = appearance.zoomStep,
            presentationStage = appearance.presentationStage,
            // Focus uses the same viewport-aware line leading as Expand, then gains more room
            // by removing chrome and the ornamental frame.
            fillHeight = appearance.presentationStage > 0,
            onWordTap = onWordTap,
            onWordLongPress = onWordLongPress,
            highlightWordKeys = page.highlightWordKeys,
            highlightWordTextByKey = page.highlightWordTextByKey,
            selectedAyahs = page.selectedAyahs,
            onPageSwipe = onPageSwipe,
            onEmptyPageTap = onEmptyPageTap,
            onVerticalSwipe = onVerticalSwipe,
            onPresentationPinchAtFit = { direction ->
                val nextStage = (appearance.presentationStage + direction).coerceIn(0, 2)
                if (nextStage != appearance.presentationStage) {
                    onAppearanceChange(appearance.copy(presentationStage = nextStage))
                    true
                } else {
                    // At either presentation boundary, leave the gesture to QVP's native zoom.
                    false
                }
            },
            ayahMarker3dEnabled = false,
            ayahMarker3dDepth = appearance.marker3dDepth,
            surahFramesEnabled = appearance.surahFramesEnabled,
            surahHeader3dEnabled = false,
            ornamentsBytes = page.ornamentsBytes,
            ornamentsEnabled = appearance.ornamentsEnabled && page.ornamentsBytes != null,
            // Let QVP place the selected mushaf frame in its native page geometry.
            // The old full-screen bitmap overlay was viewport-sized rather than page-sized,
            // so it drifted away from the printed text and clipped on different aspect ratios.
            ornamentPageFrameEnabled =
                appearance.presentationStage < 2 && appearance.ornamentsEnabled && page.ornamentsBytes != null
        )
    }
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(label, color = MaterialTheme.colorScheme.onPrimary, fontSize = 11.sp)
    }
}
