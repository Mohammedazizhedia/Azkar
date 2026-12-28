package ai.bfb.azkar

import ai.bfb.azkar.domain.content.*
import ai.bfb.azkar.domain.settings.FontFamilyChoice
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow

internal fun dailyPlanAdhkarProgressLabel(target: Int, achieved: Int): String =
    "${target.coerceAtLeast(1)} / ${achieved.coerceAtLeast(0)}"

internal fun dailyPlanAdhkarIsComplete(target: Int, achieved: Int): Boolean =
    achieved >= target.coerceAtLeast(1)

internal fun dailyPlanAdhkarShowsQuickComplete(target: Int, achieved: Int): Boolean =
    target >= 100 && achieved < target

internal fun dailyPlanAdhkarHeaderTitle(title: String, sequenceNumber: Int): String? {
    val resolved = title.ifBlank { "ذكر $sequenceNumber" }
    return resolved.takeIf { it.length <= 24 }
}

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
    totalCount: Int = 0,
    onCompleteTarget: (() -> Unit)? = null,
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
    useCustomAdhkarTextColor: Boolean = true,
    dailyPlanPresentation: Boolean = true
) {
    val corner = RoundedCornerShape(cardCornerRadius.coerceIn(8f, 30f).dp)
    val bodyColor = ensureContrast(
        if (useCustomAdhkarTextColor) palette.adhkarText else palette.accent,
        listOf(palette.background, palette.surface),
        minimum = 4.5
    )
    val isCompleted = dailyPlanAdhkarIsComplete(target, count)
    val verificationColor = editorialStatusColor(dhikr.editorialStatus)
    val swipeDistance = remember(dhikr.id) { mutableFloatStateOf(0f) }
    val completionColor = if (isCompleted) Color(0xFF45A889) else palette.accent
    val textPresentation = androidx.compose.runtime.remember(dhikr.id, dhikr.text) {
        presentDhikrText(dhikr.text)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (reduceMotion) Modifier else Modifier.animateContentSize())
            .clip(corner)
            .background(palette.surface)
            .border(if (isReorderTarget) 2.5.dp else if (showVerificationColors && verificationColorStyle == "BORDER") 1.6.dp else 1.dp,
                if (isReorderTarget) palette.accent else if (showVerificationColors && verificationColorStyle == "BORDER") verificationColor.copy(alpha = .85f) else palette.accent.copy(alpha = .62f), corner)
            .drawWithContent {
                drawContent()
                if (showVerificationColors && verificationColorStyle == "SIDE_BAR") {
                    drawLine(color = verificationColor.copy(alpha = .95f),
                        start = androidx.compose.ui.geometry.Offset(2.dp.toPx(), 12.dp.toPx()),
                        end = androidx.compose.ui.geometry.Offset(2.dp.toPx(), size.height - 12.dp.toPx()),
                        strokeWidth = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                }
                if (isReorderTarget) {
                    drawLine(color = palette.accent, start = androidx.compose.ui.geometry.Offset(10.dp.toPx(), 2.dp.toPx()),
                        end = androidx.compose.ui.geometry.Offset(size.width - 10.dp.toPx(), 2.dp.toPx()), strokeWidth = 4.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round)
                }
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
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .pointerInput(dhikr.id, count, target) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, amount -> swipeDistance.floatValue += amount },
                    onDragEnd = { if (count >= target && kotlin.math.abs(swipeDistance.floatValue) > 90f) onDismissCompleted(); swipeDistance.floatValue = 0f },
                    onDragCancel = { swipeDistance.floatValue = 0f }
                )
            },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
            val compactHeader = maxWidth < 390.dp
            val actions: @Composable () -> Unit = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                    if (showManagementActions) {
                        AdhkarManagementSection(item = dhikr, isFavorite = isFavorite, note = note, palette = palette,
                            onToggleFavorite = onToggleFavorite, onSaveNote = onSaveNote,
                            onEditDhikr = onEditDhikr, onMoveToTrash = onMoveToTrash)
                    }
                    if (showReorderHandle) {
                        androidx.compose.foundation.layout.Box(
                            Modifier.size(30.dp).clip(CircleShape).background(palette.background.copy(alpha = .62f))
                                .dhikrReorderDragHandle(dhikrId = dhikr.id, listState = reorderListState,
                                    visibleIds = reorderVisibleIds, onDrop = onReorderDrop, onTargetChanged = onReorderTargetChanged),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DragHandle, contentDescription = "إعادة ترتيب الذكر", tint = palette.muted, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
            val metadata: @Composable () -> Unit = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${dhikr.categoryLabel.ifBlank { if (dailyPlanPresentation) "أذكار الخطة اليومية" else "الأذكار" }} • ذكر $sequenceNumber",
                        color = palette.accent, fontSize = (11 * fontScale).sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    dailyPlanAdhkarHeaderTitle(dhikr.title, sequenceNumber)?.let { headerTitle ->
                        Text(headerTitle, color = bodyColor, fontSize = (14 * fontScale).sp,
                            fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Clip)
                    }
                }
            }
            val status: @Composable () -> Unit = {
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(if (isCompleted) { if (compactCompletionLabel) "اكتمل" else "مكتمل" } else { if (compactCompletionLabel) "غير مكتمل" else "غير مكتملة" }, color = ensureContrast(completionColor, listOf(palette.surface)),
                            fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        androidx.compose.foundation.layout.Box(Modifier.size(14.dp).clip(CircleShape)
                            .background(if (isCompleted) Color(0xFF2E9D72) else Color.Transparent)
                            .border(1.6.dp, if (isCompleted) Color(0xFF2E9D72) else palette.muted, CircleShape),
                            contentAlignment = Alignment.Center) {
                            if (isCompleted) Text("✓", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black, lineHeight = 10.sp)
                        }
                    }
                    Text(if (targetFirstCounter || dailyPlanPresentation) dailyPlanAdhkarProgressLabel(target, count) else "$count / $target",
                        color = palette.muted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            if (compactHeader) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        androidx.compose.foundation.layout.Box(Modifier.weight(1f)) { metadata() }
                        actions()
                    }
                    status()
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    androidx.compose.foundation.layout.Box(Modifier.weight(1f)) { metadata() }
                    status()
                    actions()
                }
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

        AdhkarCounterSection(
                itemKey = if (dailyPlanPresentation) "daily-plan:${dhikr.id}" else dhikr.id,
                target = target,
                count = count,
                totalCount = totalCount,
                targetOptions = targetOptions,
                sourceDefaultCount = dhikr.sourceDefaultCount,
                ijtihadiTarget = dhikr.ijtihadiTarget,
                focusMode = focusMode,
                showManagementActions = showManagementActions,
                allowTargetChange = allowTargetChange,
                fontScale = fontScale,
                palette = palette.copy(adhkarText = bodyColor),
                onIncrement = onIncrement,
                onDecrement = onDecrement,
                onResetCounter = onResetCounter,
                onSetTarget = onSetTarget,
                targetFirst = targetFirstCounter || dailyPlanPresentation,
                stopAtTarget = stopAtTarget,
                showTasbeehButton = false,
                compactCounterWidth = true
            )
        if (dailyPlanAdhkarShowsQuickComplete(target, count) && onCompleteTarget != null) {
            Button(
                onClick = { onCompleteTarget() },
                modifier = Modifier.fillMaxWidth().height(38.dp),
                shape = RoundedCornerShape(AzkarVisualTokens.BUTTON_RADIUS_DP.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent.copy(alpha = 0.16f),
                    contentColor = ensureContrast(palette.text, listOf(palette.surface), minimum = 4.5)
                )
            ) { Text("إكمال الهدف", fontSize = (12 * fontScale).sp, fontWeight = FontWeight.Bold) }
        }
        if (!focusMode) {
            Button(
                onClick = onIncrement,
                enabled = !stopAtTarget || count < target,
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(AzkarVisualTokens.BUTTON_RADIUS_DP.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent.copy(alpha = 0.20f),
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
        AdhkarDetailsSection(
            itemKey = dhikr.id,
            virtue = dhikr.virtue,
            source = dhikr.source,
            editorialStatusLabel = when (dhikr.editorialStatus) {
                EditorialStatus.VERIFIED -> "موثّق"
                EditorialStatus.IJTIHAD -> "اجتهادي"
                EditorialStatus.UNDER_REVIEW -> "قيد المراجعة"
                EditorialStatus.REJECTED -> "مرفوض"
                EditorialStatus.USER_SUBMITTED_UNVERIFIED -> "غير موثّق"
            },
            repetitionDescription = dhikr.repetitionDescription,
            repetitionNeedsReview = dhikr.repetitionNeedsReview,
            sourceDefaultCount = dhikr.sourceDefaultCount,
            ijtihadiTarget = dhikr.ijtihadiTarget,
            fontScale = fontScale,
            backgroundColor = palette.background,
            accentColor = palette.accent,
            textColor = bodyColor,
            mutedColor = palette.muted,
            statusColor = if (showVerificationColors) ensureContrast(verificationColor, listOf(palette.surface)) else palette.muted
        )
    }
}
