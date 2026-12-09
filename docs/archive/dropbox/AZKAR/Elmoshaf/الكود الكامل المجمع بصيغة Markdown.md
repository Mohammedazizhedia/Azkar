<!-- Archived verbatim from Dropbox on 2026-12-09. Original path: /AZKAR/Elmoshaf/الكود الكامل المجمع بصيغة Markdown.md. Original modified: 2026-12-06T19:20:29Z. Historical reference only; verify against current Azkar source before reuse. -->

# الكود الكامل المجمع لتجربة المصحف والورد اليومي في تطبيق أذكار (`ai.bfb.azkar.quran`)

يحتوي هذا الملف على كامل الكود المرجعي للدفعات الأربع (النماذج، محرك الورد المركب، الخواطر والتحقق من `SHA-256`، نافذة التفاعل مع الآية والكلمات الصعبة ورسم بطاقة المشاركة، ربط خطط اليوم والغد والتنبيهات والويدجت، وشاشة الإعدادات المدمجة).

---

## 1. الدفعة الأولى: النماذج ومحرك توليد الورد اليومي المركب

```kotlin
package ai.bfb.azkar.quran

import java.time.DayOfWeek
import java.time.LocalDate

enum class MushafPaperTheme(val labelAr: String, val backgroundHex: String, val inkHex: String) {
    FOLLOW_AZKAR("متوافق مع ثيم أذكار", "", ""),
    MUSHAF_CREAM("ورق مصحف كريمي", "#FBF6E9", "#1E1B16"),
    PURE_WHITE("أبيض ناصع", "#FFFFFF", "#121417"),
    SOFT_SEPIA("بني هادئ (سيبيا)", "#F3E7D3", "#2A2118"),
    NIGHT_DARK("ليلي داكن", "#121518", "#EAECEF")
}

data class MushafReadingPreferences(
    val paperTheme: MushafPaperTheme = MushafPaperTheme.MUSHAF_CREAM,
    val tajweedEnabled: Boolean = true,
    val highlightDifficultWords: Boolean = true,
    val difficultWordColorHex: String = "#B85D19",
    val selectedTafsirId: String = "ar.muyassar",
    val showSurahVirtueBanner: Boolean = true,
    val autoCompleteWirdOnReachEnd: Boolean = true
)

data class QuranLocationRef(
    val surahNumber: Int,
    val surahNameAr: String,
    val startAyah: Int,
    val endAyah: Int = startAyah,
    val pageNumber: Int? = null,
    val juzNumber: Int? = null,
    val hizbNumber: Int? = null
) {
    fun formatCitationAr(): String {
        return if (startAyah == endAyah) {
            "سورة $surahNameAr : آية $startAyah"
        } else {
            "سورة $surahNameAr : الآيات $startAyah - $endAyah"
        }
    }
}

data class AyahReflection(
    val id: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val noteText: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
)

data class VerifiedCommentaryEntry(
    val sourceId: String,
    val sourceTitleAr: String,
    val authorAr: String,
    val licenseOrProvenance: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val textAr: String
)

data class SurahVirtueInfo(
    val surahNumber: Int,
    val surahNameAr: String,
    val virtueSummaryAr: String,
    val sourceReferenceAr: String,
    val targhibTarhibAlertAr: String,
    val isEditorialVerified: Boolean = false
)

enum class VariableWirdUnit(val labelAr: String, val maxTotal: Int) {
    PAGES("صفحة", 604),
    HIZB("حزب", 60),
    JUZ("جزء", 30),
    SURAHS("سورة", 114)
}

data class ScheduledSurahRule(
    val id: String,
    val surahNumber: Int,
    val surahNameAr: String,
    val daysOfWeek: Set<DayOfWeek> = emptySet(),
    val preferredTimeHHmm: String = "21:00",
    val enabled: Boolean = true
) {
    fun appliesTo(date: LocalDate): Boolean {
        if (!enabled) return false
        return daysOfWeek.isEmpty() || daysOfWeek.contains(date.dayOfWeek)
    }
}

data class QuranWirdScheduleConfig(
    val enabled: Boolean = true,
    val variableUnit: VariableWirdUnit = VariableWirdUnit.PAGES,
    val variableAmountPerDay: Int = 10,
    val currentCursor: Int = 1,
    val variablePreferredTimeHHmm: String = "20:00",
    val fixedAndDayRules: List<ScheduledSurahRule> = defaultRecommendedRules()
) {
    companion object {
        fun defaultRecommendedRules(): List<ScheduledSurahRule> = listOf(
            ScheduledSurahRule(
                id = "rule_mulk_daily",
                surahNumber = 67,
                surahNameAr = "الملك",
                daysOfWeek = emptySet(),
                preferredTimeHHmm = "22:00"
            ),
            ScheduledSurahRule(
                id = "rule_waqiah_daily",
                surahNumber = 56,
                surahNameAr = "الواقعة",
                daysOfWeek = emptySet(),
                preferredTimeHHmm = "21:30"
            ),
            ScheduledSurahRule(
                id = "rule_kahf_friday",
                surahNumber = 18,
                surahNameAr = "الكهف",
                daysOfWeek = setOf(DayOfWeek.FRIDAY),
                preferredTimeHHmm = "10:00"
            ),
            ScheduledSurahRule(
                id = "rule_baqarah_sat_tue",
                surahNumber = 2,
                surahNameAr = "البقرة",
                daysOfWeek = setOf(DayOfWeek.SATURDAY, DayOfWeek.TUESDAY),
                preferredTimeHHmm = "17:00"
            )
        )
    }
}

data class GeneratedQuranWirdItem(
    val stableTaskId: String,
    val date: LocalDate,
    val titleAr: String,
    val subtitleAr: String,
    val scheduledTimeHHmm: String,
    val isVariableSequential: Boolean,
    val targetSurahNumber: Int? = null,
    val targetPage: Int? = null,
    val targetJuz: Int? = null,
    val targetHizb: Int? = null,
    val rangeStart: Int,
    val rangeEnd: Int,
    val targhibTarhibReminderAr: String? = null
)

object QuranWirdPlanGenerator {

    fun generateForDate(
        config: QuranWirdScheduleConfig,
        targetDate: LocalDate,
        dayOffset: Int = 0,
        virtuesBySurah: Map<Int, SurahVirtueInfo> = emptyMap()
    ): List<GeneratedQuranWirdItem> {
        if (!config.enabled) return emptyList()

        val items = mutableListOf<GeneratedQuranWirdItem>()

        if (config.variableAmountPerDay > 0) {
            val max = config.variableUnit.maxTotal
            val safeCursor = ((config.currentCursor - 1).coerceAtLeast(0) % max) + 1
            val start = (((safeCursor - 1) + (dayOffset * config.variableAmountPerDay)) % max) + 1
            val end = (start + config.variableAmountPerDay - 1).coerceAtMost(max)

            val rangeLabel = if (start == end) {
                "${config.variableUnit.labelAr} $start"
            } else {
                "من ${config.variableUnit.labelAr} $start إلى $end"
            }

            items += GeneratedQuranWirdItem(
                stableTaskId = "quran_wird_var_${targetDate}_${config.variableUnit.name}_$start",
                date = targetDate,
                titleAr = "الورد القرآني المتتابع ($rangeLabel)",
                subtitleAr = "ورد متغير يومي (${config.variableAmountPerDay} ${config.variableUnit.labelAr})",
                scheduledTimeHHmm = config.variablePreferredTimeHHmm,
                isVariableSequential = true,
                targetPage = if (config.variableUnit == VariableWirdUnit.PAGES) start else null,
                targetHizb = if (config.variableUnit == VariableWirdUnit.HIZB) start else null,
                targetJuz = if (config.variableUnit == VariableWirdUnit.JUZ) start else null,
                targetSurahNumber = if (config.variableUnit == VariableWirdUnit.SURAHS) start else null,
                rangeStart = start,
                rangeEnd = end
            )
        }

        config.fixedAndDayRules
            .filter { it.appliesTo(targetDate) }
            .forEach { rule ->
                val virtue = virtuesBySurah[rule.surahNumber]
                val scheduleTag = if (rule.daysOfWeek.isEmpty()) "ورد يومي ثابت" else "ورد مجدول"
                items += GeneratedQuranWirdItem(
                    stableTaskId = "quran_wird_rule_${targetDate}_${rule.id}",
                    date = targetDate,
                    titleAr = "قراءة سورة ${rule.surahNameAr}",
                    subtitleAr = virtue?.virtueSummaryAr ?: scheduleTag,
                    scheduledTimeHHmm = rule.preferredTimeHHmm,
                    isVariableSequential = false,
                    targetSurahNumber = rule.surahNumber,
                    rangeStart = rule.surahNumber,
                    rangeEnd = rule.surahNumber,
                    targhibTarhibReminderAr = virtue?.targhibTarhibAlertAr
                )
            }

        return items
    }

    fun advanceCursorAfterCompletion(config: QuranWirdScheduleConfig): QuranWirdScheduleConfig {
        if (config.variableAmountPerDay <= 0) return config
        val max = config.variableUnit.maxTotal
        val currentStart = ((config.currentCursor - 1).coerceAtLeast(0) % max) + 1
        val currentEnd = (currentStart + config.variableAmountPerDay - 1).coerceAtMost(max)
        val nextCursor = if (currentEnd >= max) 1 else currentEnd + 1
        return config.copy(currentCursor = nextCursor)
    }
}
```

---

## 2. الدفعة الثانية: الخواطر، التحقق من `SHA-256`، التفاعل مع الآية والكلمات الصعبة، ورسم بطاقة المشاركة

```kotlin
package ai.bfb.azkar.quran

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest

sealed interface PackageDownloadState {
    data object NotInstalled : PackageDownloadState
    data class Downloading(val progressPercent: Int, val bytesDownloaded: Long, val totalBytes: Long) : PackageDownloadState
    data class VerifyingChecksum(val progressPercent: Int = 99) : PackageDownloadState
    data object Installed : PackageDownloadState
    data class Failed(val reasonAr: String) : PackageDownloadState
}

enum class PackageCategory(val labelAr: String) {
    MUSHAF_PREVIEW("معاينة المصحف"),
    MUSHAF_JUZ_BUNDLE("أجزاء / سور المصحف"),
    TAFSIR_EDITION("تفسير معتمد"),
    ASBAB_AL_NUZUL("أسباب النزول"),
    DIFFICULT_WORDS("معاني الكلمات الصعبة"),
    SURAH_VIRTUES("فضل السور")
}

data class DownloadableQuranPackage(
    val packageId: String,
    val titleAr: String,
    val category: PackageCategory,
    val sourceName: String,
    val licenseName: String,
    val expectedSha256Hex: String,
    val estimatedSizeBytes: Long,
    val includedJuz: Set<Int> = emptySet(),
    val includedSurahs: Set<Int> = emptySet()
)

class AyahReflectionsStore {
    private val _reflections = MutableStateFlow<List<AyahReflection>>(emptyList())
    val reflections: StateFlow<List<AyahReflection>> = _reflections.asStateFlow()

    fun getReflectionsForAyah(surahNumber: Int, ayahNumber: Int): List<AyahReflection> {
        return _reflections.value.filter { it.surahNumber == surahNumber && it.ayahNumber == ayahNumber }
    }

    fun upsertReflection(
        surahNumber: Int,
        ayahNumber: Int,
        noteText: String,
        existingId: String? = null,
        nowMs: Long = System.currentTimeMillis()
    ): AyahReflection? {
        val cleaned = noteText.trim()
        if (cleaned.isEmpty()) return null

        val current = _reflections.value.toMutableList()
        val targetIndex = if (existingId != null) current.indexOfFirst { it.id == existingId } else -1

        val saved = if (targetIndex >= 0) {
            val old = current[targetIndex]
            old.copy(noteText = cleaned, updatedAtEpochMs = nowMs).also { current[targetIndex] = it }
        } else {
            AyahReflection(
                id = "refl_${surahNumber}_${ayahNumber}_$nowMs",
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                noteText = cleaned,
                createdAtEpochMs = nowMs,
                updatedAtEpochMs = nowMs
            ).also { current.add(0, it) }
        }

        _reflections.value = current
        return saved
    }

    fun deleteReflection(reflectionId: String) {
        _reflections.value = _reflections.value.filterNot { it.id == reflectionId }
    }
}

object PackageIntegrityVerifier {
    fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun verify(bytes: ByteArray, expectedSha256Hex: String): Boolean {
        val normalizedExpected = expectedSha256Hex.trim().lowercase()
        if (normalizedExpected.isBlank()) return false
        return sha256Hex(bytes) == normalizedExpected
    }
}

data class SelectedAyahSelection(
    val location: QuranLocationRef,
    val arabicText: String,
    val isBookmarked: Boolean = false
)

data class ShareToAzkarDraft(
    val suggestedTitleAr: String,
    val bodyTextAr: String,
    val referenceCitationAr: String,
    val surahNumber: Int,
    val startAyah: Int,
    val endAyah: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DifficultWordMeaningSheet(
    wordText: String,
    simplifiedMeaningAr: String,
    sourceLabelAr: String,
    onPlayWordAudio: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = wordText,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (onPlayWordAudio != null) {
                    OutlinedButton(onClick = { onPlayWordAudio(wordText) }) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("نطق الكلمة")
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = simplifiedMeaningAr,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Text(
                text = "المصدر: $sourceLabelAr",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MushafAyahActionSheet(
    selection: SelectedAyahSelection,
    availableTafsirs: List<String>,
    activeTafsirName: String,
    tafsirText: String?,
    asbabAlNuzulText: String?,
    existingReflections: List<AyahReflection>,
    onSelectTafsir: (String) -> Unit,
    onShareAsText: (String) -> Unit,
    onShareAsImage: (SelectedAyahSelection) -> Unit,
    onShareToAzkarGroups: (ShareToAzkarDraft) -> Unit,
    onToggleBookmark: (SelectedAyahSelection) -> Unit,
    onSaveReflection: (String) -> Unit,
    onPlayAyahAudio: (SelectedAyahSelection) -> Unit,
    onDismiss: () -> Unit
) {
    var activeTab by remember { mutableStateOf("actions") }
    var reflectionInput by remember { mutableStateOf(existingReflections.firstOrNull()?.noteText.orEmpty()) }

    val formattedShareText = remember(selection) {
        "﴿${selection.arabicText}﴾\n[${selection.location.formatCitationAr()}]"
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = selection.location.formatCitationAr(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = selection.arabicText,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(12.dp)
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = activeTab == "actions",
                    onClick = { activeTab = "actions" },
                    label = { Text("الإجراءات والمشاركة") }
                )
                FilterChip(
                    selected = activeTab == "tafsir",
                    onClick = { activeTab = "tafsir" },
                    label = { Text("التفسير") }
                )
                FilterChip(
                    selected = activeTab == "asbab",
                    onClick = { activeTab = "asbab" },
                    label = { Text("أسباب النزول") }
                )
                FilterChip(
                    selected = activeTab == "reflection",
                    onClick = { activeTab = "reflection" },
                    label = { Text("خاطرة (${existingReflections.size})") }
                )
            }

            HorizontalDivider()

            when (activeTab) {
                "actions" -> {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AyahQuickActionTile(
                            icon = Icons.AutoStories,
                            label = "التفسير",
                            onClick = { activeTab = "tafsir" }
                        )
                        AyahQuickActionTile(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            label = "أسباب النزول",
                            onClick = { activeTab = "asbab" }
                        )
                        AyahQuickActionTile(
                            icon = Icons.Default.Share,
                            label = "مشاركة نص",
                            onClick = { onShareAsText(formattedShareText) }
                        )
                        AyahQuickActionTile(
                            icon = Icons.Default.Image,
                            label = "مشاركة صورة",
                            onClick = { onShareAsImage(selection) }
                        )
                        AyahQuickActionTile(
                            icon = Icons.Default.PlaylistAdd,
                            label = "إضافة لمجموعات أذكار",
                            onClick = {
                                onShareToAzkarGroups(
                                    ShareToAzkarDraft(
                                        suggestedTitleAr = selection.location.formatCitationAr(),
                                        bodyTextAr = selection.arabicText,
                                        referenceCitationAr = selection.location.formatCitationAr(),
                                        surahNumber = selection.location.surahNumber,
                                        startAyah = selection.location.startAyah,
                                        endAyah = selection.location.endAyah
                                    )
                                )
                            }
                        )
                        AyahQuickActionTile(
                            icon = Icons.Default.BookmarkAdd,
                            label = if (selection.isBookmarked) "إزالة العلامة" else "علامة مرجعية",
                            onClick = { onToggleBookmark(selection) }
                        )
                        AyahQuickActionTile(
                            icon = Icons.Default.EditNote,
                            label = "إضافة خاطرة",
                            onClick = { activeTab = "reflection" }
                        )
                        AyahQuickActionTile(
                            icon = Icons.Default.VolumeUp,
                            label = "سماع الآية",
                            onClick = { onPlayAyahAudio(selection) }
                        )
                    }
                }

                "tafsir" -> {
                    if (availableTafsirs.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            availableTafsirs.forEach { mufassir ->
                                FilterChip(
                                    selected = mufassir == activeTafsirName,
                                    onClick = { onSelectTafsir(mufassir) },
                                    label = { Text(mufassir) }
                                )
                            }
                        }
                    }
                    Text(
                        text = tafsirText ?: "حزمة التفسير المحددة غير محمّلة بعد؛ يمكنك تحميلها من قسم المصحف في الإعدادات.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                "asbab" -> {
                    Text(
                        text = asbabAlNuzulText ?: "لا يوجد سبب نزول مسجل لهذه الآية أو لم يتم تحميل حزمة أسباب النزول بعد.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                "reflection" -> {
                    OutlinedTextField(
                        value = reflectionInput,
                        onValueChange = { reflectionInput = it },
                        label = { Text("اكتب خاطرتك أو فائدتك حول الآية") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                    Button(
                        onClick = {
                            onSaveReflection(reflectionInput)
                            onDismiss()
                        },
                        enabled = reflectionInput.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("حفظ الخاطرة")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AyahQuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val direction = LocalLayoutDirection.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 2.dp,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                textAlign = if (direction == LayoutDirection.Rtl) TextAlign.Right else TextAlign.Left
            )
        }
    }
}

object AyahShareCardRenderer {
    fun renderBitmap(
        selection: SelectedAyahSelection,
        backgroundColorHex: String = "#122620",
        accentColorHex: String = "#D4AF37",
        textColorHex: String = "#F8F6F0",
        widthPx: Int = 1080,
        heightPx: Int = 1350
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgColor = runCatching { Color.parseColor(backgroundColorHex) }.getOrDefault(Color.parseColor("#122620"))
        val accentColor = runCatching { Color.parseColor(accentColorHex) }.getOrDefault(Color.parseColor("#D4AF37"))
        val fgColor = runCatching { Color.parseColor(textColorHex) }.getOrDefault(Color.parseColor("#F8F6F0"))

        canvas.drawColor(bgColor)

        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            style = Paint.Style.STROKE
            strokeWidth = 4f
            alpha = 150
        }
        canvas.drawRoundRect(48f, 48f, (widthPx - 48).toFloat(), (heightPx - 48).toFloat(), 36f, 36f, framePaint)

        val citationPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 42f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(selection.location.formatCitationAr(), widthPx / 2f, 165f, citationPaint)

        val ayahPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fgColor
            textSize = 58f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val wrappedLines = wrapArabicText(
            text = "﴿ ${selection.arabicText} ﴾",
            paint = ayahPaint,
            maxWidth = widthPx - 160f
        )
        val lineHeight = 96f
        val startY = ((heightPx - (wrappedLines.size * lineHeight)) / 2f).coerceAtLeast(260f)
        wrappedLines.forEachIndexed { index, line ->
            canvas.drawText(line, widthPx / 2f, startY + (index * lineHeight), ayahPaint)
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fgColor
            alpha = 180
            textSize = 34f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("تطبيق أذكار • المصحف الشريف", widthPx / 2f, (heightPx - 105).toFloat(), footerPaint)

        return bitmap
    }

    private fun wrapArabicText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ").filter { it.isNotBlank() }
        if (words.isEmpty()) return listOf(text)
        val lines = mutableListOf<String>()
        var currentLine = StringBuilder()
        for (word in words) {
            val candidate = if (currentLine.isEmpty()) word else "${currentLine} $word"
            if (paint.measureText(candidate) <= maxWidth) {
                currentLine = StringBuilder(candidate)
            } else {
                if (currentLine.isNotEmpty()) lines.add(currentLine.toString())
                currentLine = StringBuilder(word)
            }
        }
        if (currentLine.isNotEmpty()) lines.add(currentLine.toString())
        return lines
    }
}
```

---

## 3. الدفعة الثالثة: ربط الخطط، تنبيهات الترهيب والترغيب، وتنسيق ويدجت الآية

```kotlin
package ai.bfb.azkar.quran

import java.time.LocalDate

data class UnifiedPlanTaskItem(
    val id: String,
    val date: LocalDate,
    val titleAr: String,
    val subtitleAr: String,
    val timeHHmm: String,
    val isCompleted: Boolean,
    val progressFraction: Float,
    val quranDeepLink: QuranLocationRef? = null,
    val isQuranWird: Boolean = false,
    val alertMessageAr: String? = null
)

object QuranWirdPlanBridge {

    fun mapGeneratedItemsToPlanTasks(
        items: List<GeneratedQuranWirdItem>,
        completedTaskIds: Set<String>,
        partialProgressByTaskId: Map<String, Float> = emptyMap()
    ): List<UnifiedPlanTaskItem> {
        return items.map { item ->
            val done = completedTaskIds.contains(item.stableTaskId)
            val fraction = when {
                done -> 1.0f
                else -> (partialProgressByTaskId[item.stableTaskId] ?: 0.0f).coerceIn(0.0f, 0.99f)
            }
            val deepLink = QuranLocationRef(
                surahNumber = item.targetSurahNumber ?: 1,
                surahNameAr = if (item.isVariableSequential) {
                    "الورد (${item.rangeStart}-${item.rangeEnd})"
                } else {
                    item.titleAr.removePrefix("قراءة سورة ").trim()
                },
                startAyah = 1,
                endAyah = 1,
                pageNumber = item.targetPage,
                juzNumber = item.targetJuz,
                hizbNumber = item.targetHizb
            )
            UnifiedPlanTaskItem(
                id = item.stableTaskId,
                date = item.date,
                titleAr = item.titleAr,
                subtitleAr = item.subtitleAr,
                timeHHmm = item.scheduledTimeHHmm,
                isCompleted = done,
                progressFraction = fraction,
                quranDeepLink = deepLink,
                isQuranWird = true,
                alertMessageAr = item.targhibTarhibReminderAr
            )
        }
    }

    fun calculateOverallCompletionPercent(tasks: List<UnifiedPlanTaskItem>): Float {
        if (tasks.isEmpty()) return 0f
        val sum = tasks.sumOf { it.progressFraction.toDouble() }
        return ((sum / tasks.size) * 100.0).toFloat().coerceIn(0f, 100f)
    }
}

object SurahTarghibTarhibAlertBuilder {

    private val defaultAlertsBySurah: Map<Int, SurahVirtueInfo> = mapOf(
        67 to SurahVirtueInfo(
            surahNumber = 67,
            surahNameAr = "الملك",
            virtueSummaryAr = "ثلاثون آية تشفع لصاحبها حتى يُغفر له، وتنجي من عذاب القبر.",
            sourceReferenceAr = "رواه أبو داود والترمذي وحسّنه الألباني",
            targhibTarhibAlertAr = "ترغيب وترهيب: ورد سورة الملك لم يُقرأ بعد اليوم؛ لا تفوّت شفاعة الثلاثين آية وحرزها من عذاب القبر قبل النوم."
        ),
        56 to SurahVirtueInfo(
            surahNumber = 56,
            surahNameAr = "الواقعة",
            virtueSummaryAr = "ورد معتاد عند كثير من الصالحين لما ورد في فضل تلاوتها وتدبّرها.",
            sourceReferenceAr = "أثر منقول في كتب الفضائل (يُراعى الضبط العلمي)",
            targhibTarhibAlertAr = "تذكير بالورد: سورة الواقعة مجدولة في وردك اليومي ولم تُنجز بعد؛ اجعل لها نصيباً من وقتك اليوم."
        ),
        18 to SurahVirtueInfo(
            surahNumber = 18,
            surahNameAr = "الكهف",
            virtueSummaryAr = "من قرأها يوم الجمعة أضاء له من النور ما بين الجمعتين.",
            sourceReferenceAr = "رواه الحاكم والبيهقي وصحّحه الألباني",
            targhibTarhibAlertAr = "ترغيب وترهيب: يوم الجمعة يمضي وورد سورة الكهف لم يُقرأ؛ اغتنم نور ما بين الجمعتين قبل فوات اليوم."
        ),
        2 to SurahVirtueInfo(
            surahNumber = 2,
            surahNameAr = "البقرة",
            virtueSummaryAr = "أخذها بركة وتركها حسرة ولا تستطيعها البطلة.",
            sourceReferenceAr = "رواه مسلم",
            targhibTarhibAlertAr = "ترغيب وترهيب: سورة البقرة في وردك اليوم المجدول ولم تُستكمل؛ تذكّر أن أخذها بركة وتركها حسرة."
        )
    )

    fun getVirtueInfo(
        surahNumber: Int,
        customMap: Map<Int, SurahVirtueInfo> = emptyMap()
    ): SurahVirtueInfo? {
        return customMap[surahNumber] ?: defaultAlertsBySurah[surahNumber]
    }

    fun buildAlertMessage(task: UnifiedPlanTaskItem): String {
        if (task.alertMessageAr != null && task.alertMessageAr.isNotBlank()) {
            return task.alertMessageAr
        }
        val surahNum = task.quranDeepLink?.surahNumber
        val fromPreset = surahNum?.let { defaultAlertsBySurah[it]?.targhibTarhibAlertAr }
        return fromPreset ?: "تذكير بالورد: (${task.titleAr}) لم يُتمّ بعد ضمن خطة اليوم؛ بادر بإتمامه لتكتمل محاسبتك اليومية."
    }
}

data class QuranWidgetContentState(
    val surahNameAr: String,
    val ayahNumber: Int,
    val ayahTextAr: String,
    val noteOrVirtueAr: String? = null,
    val isFromDailyWird: Boolean = true
)

object QuranWidgetFormatter {
    fun formatSharePayload(state: QuranWidgetContentState): String {
        val base = "﴿${state.ayahTextAr}﴾\n[سورة ${state.surahNameAr} : آية ${state.ayahNumber}]"
        return if (!state.noteOrVirtueAr.isNullOrBlank()) {
            "$base\n${state.noteOrVirtueAr}"
        } else {
            base
        }
    }
}
```

---

## 4. الدفعة الرابعة: شاشة إعدادات المصحف والورد المركب المدمجة في أذكار

```kotlin
package ai.bfb.azkar.quran

import android.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek

private val difficultWordColorSwatches = listOf(
    "#B85D19",
    "#8E24AA",
    "#00695C",
    "#AD1457",
    "#1565C0"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MushafAndWirdSettingsSection(
    readingPrefs: MushafReadingPreferences,
    wirdConfig: QuranWirdScheduleConfig,
    onUpdateReadingPrefs: (MushafReadingPreferences) -> Unit,
    onUpdateWirdConfig: (QuranWirdScheduleConfig) -> Unit,
    onOpenDownloadManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    var customSurahName by remember { mutableStateOf("") }
    var customSurahNumberText by remember { mutableStateOf("") }
    var variableAmountText by remember { mutableStateOf(wirdConfig.variableAmountPerDay.toString()) }
    var variableCursorText by remember { mutableStateOf(wirdConfig.currentCursor.toString()) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "إعدادات المصحف والورق والتجويد",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "لون ورق المصحف",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MushafPaperTheme.entries.forEach { paper ->
                        FilterChip(
                            selected = readingPrefs.paperTheme == paper,
                            onClick = { onUpdateReadingPrefs(readingPrefs.copy(paperTheme = paper)) },
                            label = { Text(paper.labelAr) }
                        )
                    }
                }

                SettingSwitchRow(
                    title = "إظهار وتلوين أحكام التجويد",
                    checked = readingPrefs.tajweedEnabled,
                    onCheckedChange = { onUpdateReadingPrefs(readingPrefs.copy(tajweedEnabled = it)) }
                )

                SettingSwitchRow(
                    title = "تمييز الكلمات الصعبة بلون مخصص",
                    checked = readingPrefs.highlightDifficultWords,
                    onCheckedChange = {
                        onUpdateReadingPrefs(readingPrefs.copy(highlightDifficultWords = it))
                    }
                )

                if (readingPrefs.highlightDifficultWords) {
                    Text(
                        text = "لون الكلمات الصعبة (الضغط عليها يفتح التفسير المبسط)",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        difficultWordColorSwatches.forEach { hex ->
                            val parsed = runCatching {
                                androidx.compose.ui.graphics.Color(Color.parseColor(hex))
                            }.getOrDefault(MaterialTheme.colorScheme.primary)
                            val selected = readingPrefs.difficultWordColorHex.equals(hex, ignoreCase = true)

                            Box(
                                modifier = Modifier
                                    .size(if (selected) 34.dp else 28.dp)
                                    .clip(CircleShape)
                                    .background(parsed)
                                    .clickable {
                                        onUpdateReadingPrefs(
                                            readingPrefs.copy(difficultWordColorHex = hex)
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(androidx.compose.ui.graphics.Color.White)
                                    )
                                }
                            }
                        }
                    }
                }

                SettingSwitchRow(
                    title = "إظهار بطاقة فضل السورة عند فتحها",
                    checked = readingPrefs.showSurahVirtueBanner,
                    onCheckedChange = {
                        onUpdateReadingPrefs(readingPrefs.copy(showSurahVirtueBanner = it))
                    }
                )

                SettingSwitchRow(
                    title = "إتمام الورد تلقائياً عند الوصول لنهاية النطاق",
                    checked = readingPrefs.autoCompleteWirdOnReachEnd,
                    onCheckedChange = {
                        onUpdateReadingPrefs(readingPrefs.copy(autoCompleteWirdOnReachEnd = it))
                    }
                )

                OutlinedButton(
                    onClick = onOpenDownloadManager,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("إدارة تحميل المصحف الجزئي والتفاسير وأسباب النزول")
                }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الورد اليومي المتغير المتسلسل",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Switch(
                        checked = wirdConfig.enabled,
                        onCheckedChange = { onUpdateWirdConfig(wirdConfig.copy(enabled = it)) }
                    )
                }

                Text(
                    text = "وحدة الورد المتغير",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    VariableWirdUnit.entries.forEach { unit ->
                        FilterChip(
                            selected = wirdConfig.variableUnit == unit,
                            onClick = {
                                val clampedCursor = wirdConfig.currentCursor.coerceIn(1, unit.maxTotal)
                                variableCursorText = clampedCursor.toString()
                                onUpdateWirdConfig(
                                    wirdConfig.copy(
                                        variableUnit = unit,
                                        currentCursor = clampedCursor
                                    )
                                )
                            },
                            label = { Text(unit.labelAr) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = variableAmountText,
                        onValueChange = { raw ->
                            variableAmountText = raw
                            raw.toIntOrNull()?.takeIf { it > 0 }?.let { amount ->
                                onUpdateWirdConfig(
                                    wirdConfig.copy(
                                        variableAmountPerDay = amount.coerceAtMost(wirdConfig.variableUnit.maxTotal)
                                    )
                                )
                            }
                        },
                        label = { Text("القدر اليومي (${wirdConfig.variableUnit.labelAr})") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = variableCursorText,
                        onValueChange = { raw ->
                            variableCursorText = raw
                            raw.toIntOrNull()?.takeIf { it > 0 }?.let { cursor ->
                                onUpdateWirdConfig(
                                    wirdConfig.copy(
                                        currentCursor = cursor.coerceIn(1, wirdConfig.variableUnit.maxTotal)
                                    )
                                )
                            }
                        },
                        label = { Text("البداية الحالية") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "سور ثابتة ومجدولة بالأيام",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = {
                            val merged = (wirdConfig.fixedAndDayRules + QuranWirdScheduleConfig.defaultRecommendedRules())
                                .distinctBy { it.id }
                            onUpdateWirdConfig(wirdConfig.copy(fixedAndDayRules = merged))
                        }
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("الافتراضية", modifier = Modifier.padding(start = 4.dp))
                    }
                }

                Text(
                    text = "مثال: الملك والواقعة يومياً، الكهف الجمعة، البقرة السبت والثلاثاء",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                wirdConfig.fixedAndDayRules.forEach { rule ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "سورة ${rule.surahNameAr}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = formatRuleScheduleAr(rule.daysOfWeek) + " • ${rule.preferredTimeHHmm}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = rule.enabled,
                            onCheckedChange = { isEnabled ->
                                val updated = wirdConfig.fixedAndDayRules.map {
                                    if (it.id == rule.id) it.copy(enabled = isEnabled) else it
                                }
                                onUpdateWirdConfig(wirdConfig.copy(fixedAndDayRules = updated))
                            }
                        )
                    }
                    HorizontalDivider()
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customSurahName,
                        onValueChange = { customSurahName = it },
                        label = { Text("اسم السورة") },
                        modifier = Modifier.weight(1.4f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = customSurahNumberText,
                        onValueChange = { customSurahNumberText = it },
                        label = { Text("رقمها") },
                        modifier = Modifier.weight(0.7f),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            val surahNum = customSurahNumberText.toIntOrNull()
                            val cleanName = customSurahName.trim()
                            if (surahNum != null && surahNum in 1..114 && cleanName.isNotEmpty()) {
                                val newRule = ScheduledSurahRule(
                                    id = "custom_rule_${surahNum}_${wirdConfig.fixedAndDayRules.size + 1}",
                                    surahNumber = surahNum,
                                    surahNameAr = cleanName,
                                    daysOfWeek = emptySet(),
                                    preferredTimeHHmm = "21:00"
                                )
                                onUpdateWirdConfig(
                                    wirdConfig.copy(fixedAndDayRules = wirdConfig.fixedAndDayRules + newRule)
                                )
                                customSurahName = ""
                                customSurahNumberText = ""
                            }
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "إضافة")
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun formatRuleScheduleAr(days: Set<DayOfWeek>): String {
    if (days.isEmpty()) return "كل يوم"
    return days.sortedBy { it.value }.joinToString(" و ") { day ->
        when (day) {
            DayOfWeek.SATURDAY -> "السبت"
            DayOfWeek.SUNDAY -> "الأحد"
            DayOfWeek.MONDAY -> "الإثنين"
            DayOfWeek.TUESDAY -> "الثلاثاء"
            DayOfWeek.WEDNESDAY -> "الأربعاء"
            DayOfWeek.THURSDAY -> "الخميس"
            DayOfWeek.FRIDAY -> "الجمعة"
        }
    }
}
```
