package ai.bfb.azkar

import ai.bfb.azkar.domain.content.*
import ai.bfb.azkar.domain.settings.FontFamilyChoice
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal fun dailyPlanAdhkarProgressLabel(target: Int, achieved: Int): String =
    "${target.coerceAtLeast(1)} / ${achieved.coerceAtLeast(0)}"

internal fun dailyPlanAdhkarIsComplete(target: Int, achieved: Int): Boolean =
    achieved >= target.coerceAtLeast(1)

/**
 * Dedicated Daily Plan presentation. It intentionally does not delegate its layout
 * to AdhkarReadingCard: plan cards have a compact group header, a focused reading
 * surface, and the agreed target-first counter (target / achieved).
 *
 * The long parameter list mirrors the existing call-site contract so session actions,
 * target editing and accessibility settings remain owned by the Daily Plan route.
 */
@Composable
internal fun DailyPlanAdhkarCard(
    dhikr: Dhikr,
    sequenceNumber: Int = 1,
    showVerificationColors: Boolean = true,
    verificationColorStyle: String = "SIDE_BAR",
    onEditDhikr: (Dhikr) -> Unit,
    onDismissCompleted: () -> Unit,
    onReorderDrop: (String) -> Unit,
    isReorderTarget: Boolean,
    onReorderTargetChanged: (String?) -> Unit,
    reorderListState: androidx.compose.foundation.lazy.LazyListState,
    reorderVisibleIds: List<String>,
    target: Int,
    count: Int,
    targetOptions: List<Int>,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    note: String,
    onSaveNote: (String) -> Unit,
    onMoveToTrash: () -> Unit,
    fontScale: Float,
    fontFamilyChoice: FontFamilyChoice,
    letterSpacing: Float,
    lineSpacing: Float,
    cardCornerRadius: Float,
    reduceMotion: Boolean,
    palette: Palette,
    onLongPressSelect: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onResetCounter: () -> Unit,
    onSetTarget: (Int) -> Unit,
    focusMode: Boolean = false,
    showManagementActions: Boolean = false,
    showReorderHandle: Boolean = false,
    threeDimensionalStyle: Boolean = true,
    targetFirstCounter: Boolean = true,
    stopAtTarget: Boolean = true,
    compactCompletionLabel: Boolean = true,
    allowTargetChange: Boolean = true,
    useCustomAdhkarTextColor: Boolean = true
) {
    val corner = RoundedCornerShape(cardCornerRadius.coerceIn(8f, 30f).dp)
    val bodyColor = ensureContrast(
        if (useCustomAdhkarTextColor) palette.adhkarText else palette.accent,
        listOf(palette.background, palette.surface),
        minimum = 4.5
    )
    val isCompleted = dailyPlanAdhkarIsComplete(target, count)
    val progressColor = if (isCompleted) Color(0xFF45A889) else palette.accent
    val textPresentation = androidx.compose.runtime.remember(dhikr.id, dhikr.text) {
        presentDhikrText(dhikr.text)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(corner)
            .background(palette.surface)
            .border(1.4.dp, palette.accent.copy(alpha = 0.62f), corner)
            .drawWithContent {
                drawContent()
                if (threeDimensionalStyle) {
                    val edge = 3.dp.toPx()
                    drawRoundRect(
                        color = palette.accent.copy(alpha = 0.42f),
                        topLeft = androidx.compose.ui.geometry.Offset(edge, edge),
                        size = androidx.compose.ui.geometry.Size(size.width - edge * 2, size.height - edge * 2),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius((cardCornerRadius - 3f).coerceAtLeast(5f).dp.toPx()),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2.dp.toPx())
                    )
                    drawLine(
                        color = palette.accent.copy(alpha = 0.78f),
                        start = androidx.compose.ui.geometry.Offset(10.dp.toPx(), size.height - 2.dp.toPx()),
                        end = androidx.compose.ui.geometry.Offset(size.width - 10.dp.toPx(), size.height - 2.dp.toPx()),
                        strokeWidth = 2.dp.toPx()
                    )
                    drawLine(
                        color = palette.accent.copy(alpha = 0.50f),
                        start = androidx.compose.ui.geometry.Offset(size.width - 2.dp.toPx(), 10.dp.toPx()),
                        end = androidx.compose.ui.geometry.Offset(size.width - 2.dp.toPx(), size.height - 10.dp.toPx()),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    dhikr.categoryLabel.ifBlank { "أذكار الخطة اليومية" },
                    color = palette.accent,
                    fontSize = (11 * fontScale).sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    dhikr.title.ifBlank { "ذكر $sequenceNumber" },
                    color = bodyColor,
                    fontSize = (14 * fontScale).sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        if (isCompleted) "مكتمل" else "قيد الإنجاز",
                        color = ensureContrast(progressColor, listOf(palette.surface)),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    androidx.compose.foundation.layout.Box(
                        Modifier.size(8.dp)
                            .clip(CircleShape)
                            .background(if (isCompleted) progressColor else Color.Transparent)
                            .border(1.dp, progressColor, CircleShape)
                    )
                }
                Text(
                    dailyPlanAdhkarProgressLabel(target = target, achieved = count),
                    color = ensureContrast(palette.muted, listOf(palette.surface, palette.background)),
                    fontSize = 9.sp
                )
            }
        }

        AdhkarTextSurface(
            leadingText = textPresentation.leadingText,
            basmala = textPresentation.basmala,
            content = textPresentation.displayContent,
            referenceLabel = textPresentation.referenceLabel,
            fontScale = fontScale,
            lineSpacing = lineSpacing,
            letterSpacing = letterSpacing,
            fontFamilyChoice = fontFamilyChoice,
            backgroundColor = palette.background,
            accentColor = palette.accent,
            textColor = bodyColor,
            mutedColor = palette.muted,
            onLongPressSelect = onLongPressSelect,
            itemKey = dhikr.id
        )

        if (focusMode) {
            // Preserve the existing focused counter interaction and its circular tap target.
            AdhkarCounterSection(
                itemKey = "daily-plan:${dhikr.id}",
                target = target,
                count = count,
                targetOptions = targetOptions,
                sourceDefaultCount = dhikr.sourceDefaultCount,
                ijtihadiTarget = dhikr.ijtihadiTarget,
                focusMode = true,
                showManagementActions = showManagementActions,
                allowTargetChange = allowTargetChange,
                fontScale = fontScale,
                palette = palette.copy(accent = progressColor, adhkarText = bodyColor),
                onIncrement = onIncrement,
                onDecrement = onDecrement,
                onResetCounter = onResetCounter,
                onSetTarget = onSetTarget,
                targetFirst = targetFirstCounter,
                stopAtTarget = stopAtTarget
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    dhikr.virtue.takeIf { !it.isNullOrBlank() }?.let {
                        Text(
                            it,
                            color = ensureContrast(palette.muted, listOf(palette.surface, palette.background)),
                            fontSize = (10 * fontScale).sp,
                            lineHeight = (16 * fontScale).sp,
                            textAlign = TextAlign.End
                        )
                    }
                    dhikr.source.takeIf { !it.isNullOrBlank() }?.let {
                        Text(
                            it,
                            color = ensureContrast(palette.accent, listOf(palette.surface, palette.background)),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.End
                        )
                    }
                }
                AdhkarCounterSection(
                    itemKey = "daily-plan:${dhikr.id}",
                    target = target,
                    count = count,
                    targetOptions = targetOptions,
                    sourceDefaultCount = dhikr.sourceDefaultCount,
                    ijtihadiTarget = dhikr.ijtihadiTarget,
                    focusMode = false,
                    showManagementActions = showManagementActions,
                    allowTargetChange = allowTargetChange,
                    fontScale = fontScale,
                    palette = palette.copy(accent = progressColor, adhkarText = bodyColor),
                    onIncrement = onIncrement,
                    onDecrement = onDecrement,
                    onResetCounter = onResetCounter,
                    onSetTarget = onSetTarget,
                    targetFirst = targetFirstCounter,
                    stopAtTarget = stopAtTarget,
                    showTasbeehButton = false,
                    compactCounterWidth = true
                )
            }
            Button(
                onClick = onIncrement,
                enabled = !stopAtTarget || count < target,
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(AzkarVisualTokens.BUTTON_RADIUS_DP.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = progressColor.copy(alpha = 0.20f),
                    contentColor = ensureContrast(palette.text, listOf(palette.surface), minimum = 4.5)
                )
            ) {
                Text(
                    if (count >= target) { if (stopAtTarget) "اكتمل" else "اكتمل الورد" } else "اضغط للتسبيح",
                    fontSize = (13 * fontScale).sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(1.dp))
    }
}
