package ai.bfb.azkar

import ai.bfb.azkar.domain.content.*
import ai.bfb.azkar.domain.settings.FontFamilyChoice
import ai.bfb.azkar.domain.settings.AdhkarCardDesign
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Current reading card for all adhkar entry points.
 * Presentation is composed from the new text, source, details, management and counter sections.
 * Session mutations and persistence remain owned by the calling route.
 */
@Composable
internal fun AdhkarReadingCard(
    dhikr: Dhikr,
    sequenceNumber: Int = 1,
    showVerificationColors: Boolean = true,
    verificationColorStyle: String = "SIDE_BAR",
    onEditDhikr: (Dhikr) -> Unit,
    onDismissCompleted: () -> Unit,
    onReorderDrop: (String) -> Unit,
    isReorderTarget: Boolean,
    onReorderTargetChanged: (String?) -> Unit,
    reorderListState: LazyListState,
    reorderVisibleIds: List<String>,
    target: Int, count: Int, totalCount: Int = 0, targetOptions: List<Int>,
    isFavorite: Boolean, onToggleFavorite: () -> Unit,
    note: String, onSaveNote: (String) -> Unit,
    onMoveToTrash: () -> Unit,
    fontScale: Float, fontFamilyChoice: FontFamilyChoice, letterSpacing: Float, lineSpacing: Float, cardCornerRadius: Float, reduceMotion: Boolean, palette: Palette,
    onLongPressSelect: () -> Unit,
    onIncrement: () -> Unit, onDecrement: () -> Unit, onResetCounter: () -> Unit, onSetTarget: (Int) -> Unit,
    onCompleteTarget: (() -> Unit)? = null,
    focusMode: Boolean = false,
    showManagementActions: Boolean = true,
    showReorderHandle: Boolean = showManagementActions,
    threeDimensionalStyle: Boolean = false,
    targetFirstCounter: Boolean = false,
    stopAtTarget: Boolean = false,
    compactCompletionLabel: Boolean = false,
    allowTargetChange: Boolean = showManagementActions,
    useCustomAdhkarTextColor: Boolean = false,
    dailyPlanPresentation: Boolean = false,
    cardDesign: AdhkarCardDesign = AdhkarCardDesign.NEW
) {
    var swipeDistance by remember(dhikr.id) { mutableFloatStateOf(0f) }
    val verificationColor = editorialStatusColor(dhikr.editorialStatus)
    val darkGoldRelief = palette.background.red + palette.background.green + palette.background.blue < 1.5f &&
        palette.accent.isMatteGoldAccent()
    val goldRelief = matteGold3D(palette.accent, darkGoldRelief)
    // Give the actual Arabic body its own theme-derived color instead of leaving all card content monochrome.
    val readingContentColor = ensureContrast(
        palette.text,
        listOf(palette.background, palette.surface), minimum = 4.5
    )

    // Daily Plan has its own dedicated card. Keep the ordinary reader card isolated
    // for all non-plan routes and switch only the plan-session presentation here.
    if (cardDesign == AdhkarCardDesign.NEW) {
        DailyPlanAdhkarCard(
            dhikr = dhikr,
            sequenceNumber = sequenceNumber,
            showVerificationColors = showVerificationColors,
            verificationColorStyle = verificationColorStyle,
            onEditDhikr = onEditDhikr,
            onDismissCompleted = onDismissCompleted,
            onReorderDrop = onReorderDrop,
            isReorderTarget = isReorderTarget,
            onReorderTargetChanged = onReorderTargetChanged,
            reorderListState = reorderListState,
            reorderVisibleIds = reorderVisibleIds,
            target = target,
            count = count,
            totalCount = totalCount,
            targetOptions = targetOptions,
            isFavorite = isFavorite,
            onToggleFavorite = onToggleFavorite,
            note = note,
            onSaveNote = onSaveNote,
            onMoveToTrash = onMoveToTrash,
            fontScale = fontScale,
            fontFamilyChoice = fontFamilyChoice,
            letterSpacing = letterSpacing,
            lineSpacing = lineSpacing,
            cardCornerRadius = cardCornerRadius,
            reduceMotion = reduceMotion,
            palette = palette.copy(adhkarText = ensureContrast(palette.adhkarText, listOf(palette.background, palette.surface), minimum = 4.5)),
            onLongPressSelect = onLongPressSelect,
            onIncrement = onIncrement,
            onDecrement = onDecrement,
            onResetCounter = onResetCounter,
            onSetTarget = onSetTarget,
            onCompleteTarget = onCompleteTarget,
            focusMode = focusMode,
            showManagementActions = showManagementActions,
            showReorderHandle = showReorderHandle,
            threeDimensionalStyle = true,
            targetFirstCounter = targetFirstCounter || dailyPlanPresentation,
            stopAtTarget = stopAtTarget || dailyPlanPresentation,
            compactCompletionLabel = compactCompletionLabel || dailyPlanPresentation,
            allowTargetChange = allowTargetChange,
            useCustomAdhkarTextColor = true,
            dailyPlanPresentation = dailyPlanPresentation
        )
        return
    }

    Column(
        Modifier.fillMaxWidth()
            .then(if (reduceMotion) Modifier else Modifier.animateContentSize())
            .clip(RoundedCornerShape(cardCornerRadius.dp))
            .background(palette.surface)
            .border(
                BorderStroke(
                    if (isReorderTarget) 2.5.dp else if (showVerificationColors && verificationColorStyle == "BORDER") 1.5.dp else 1.dp,
                    when {
                        isReorderTarget && darkGoldRelief -> goldRelief.brush()
                        isReorderTarget -> SolidColor(palette.accent.copy(alpha = .95f))
                        showVerificationColors && verificationColorStyle == "BORDER" -> SolidColor(verificationColor.copy(alpha = .82f))
                        darkGoldRelief -> goldRelief.brush()
                        else -> SolidColor(palette.accent.copy(alpha = .58f))
                    }
                ),
                RoundedCornerShape(cardCornerRadius.dp)
            )
            .drawWithContent {
                drawContent()
                if (threeDimensionalStyle) {
                    val inset = 3.dp.toPx()
                    drawRoundRect(
                        brush = if (darkGoldRelief) goldRelief.brush() else Brush.linearGradient(listOf(palette.accent.copy(alpha = .48f), palette.accent.copy(alpha = .48f))),
                        topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                        size = androidx.compose.ui.geometry.Size(size.width - inset * 2, size.height - inset * 2),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius((cardCornerRadius - 2f).coerceAtLeast(4f).dp.toPx()),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.4.dp.toPx())
                    )
                    drawLine(
                        color = if (darkGoldRelief) goldRelief.deepShade.copy(alpha = .92f) else palette.accent.copy(alpha = .72f),
                        start = androidx.compose.ui.geometry.Offset(8.dp.toPx(), size.height - 2.dp.toPx()),
                        end = androidx.compose.ui.geometry.Offset(size.width - 8.dp.toPx(), size.height - 2.dp.toPx()),
                        strokeWidth = 2.dp.toPx()
                    )
                    drawLine(
                        color = if (darkGoldRelief) goldRelief.shade.copy(alpha = .86f) else palette.accent.copy(alpha = .42f),
                        start = androidx.compose.ui.geometry.Offset(size.width - 2.dp.toPx(), 8.dp.toPx()),
                        end = androidx.compose.ui.geometry.Offset(size.width - 2.dp.toPx(), size.height - 8.dp.toPx()),
                        strokeWidth = 2.dp.toPx()
                    )
                }
                if (isReorderTarget) {
                    val inset = 8.dp.toPx()
                    drawLine(
                        color = palette.accent,
                        start = androidx.compose.ui.geometry.Offset(inset, 2.dp.toPx()),
                        end = androidx.compose.ui.geometry.Offset(size.width - inset, 2.dp.toPx()),
                        strokeWidth = 4.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
            }
            .padding(horizontal = 12.dp, vertical = 15.dp)
            .pointerInput(dhikr.id, count, target) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, amount -> swipeDistance += amount },
                    onDragEnd = {
                        if (count >= target && kotlin.math.abs(swipeDistance) > 90f) onDismissCompleted()
                        swipeDistance = 0f
                    },
                    onDragCancel = { swipeDistance = 0f }
                )
            }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    AdhkarReadingHeaderMetadata(dhikr, sequenceNumber, readingContentColor, palette, fontScale)
                }
                AdhkarReadingHeaderActions(
                    dhikr, showManagementActions, showReorderHandle, isFavorite, note, palette,
                    onToggleFavorite, onSaveNote, onEditDhikr, onMoveToTrash,
                    reorderListState, reorderVisibleIds, onReorderDrop, onReorderTargetChanged
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AdhkarReadingHeaderStatus(
                    count, target, palette, Modifier,
                    compactCompletionLabel || dailyPlanPresentation
                )
            }
        }
        Spacer(Modifier.height(5.dp))
        val textPresentation = remember(dhikr.id, dhikr.text) { presentDhikrText(dhikr.text) }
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
            emphasizedTextColor = palette.adhkarText,
            textColor = readingContentColor,
            mutedColor = palette.muted,
            onLongPressSelect = onLongPressSelect,
            itemKey = dhikr.id
        )
        Spacer(Modifier.height(6.dp))
        val editorialStatusLabel = when (dhikr.editorialStatus) {
            ai.bfb.azkar.domain.content.EditorialStatus.VERIFIED -> "موثّق"
            ai.bfb.azkar.domain.content.EditorialStatus.IJTIHAD -> "اجتهادي"
            ai.bfb.azkar.domain.content.EditorialStatus.UNDER_REVIEW -> "قيد المراجعة"
            ai.bfb.azkar.domain.content.EditorialStatus.REJECTED -> "مرفوض"
            ai.bfb.azkar.domain.content.EditorialStatus.USER_SUBMITTED_UNVERIFIED -> "غير موثّق"
        }
        AdhkarCounterSection(
            itemKey = dhikr.id,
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
            palette = palette,
            onIncrement = onIncrement,
            onDecrement = onDecrement,
            onResetCounter = onResetCounter,
            onSetTarget = onSetTarget,
            targetFirst = targetFirstCounter || dailyPlanPresentation,
            stopAtTarget = stopAtTarget || dailyPlanPresentation,
            quickCompleteAction = if (dailyPlanAdhkarShowsQuickComplete(target, count) && onCompleteTarget != null) {
                {
                    Button(
                        onClick = onCompleteTarget,
                        modifier = Modifier.width(76.dp).height(38.dp)
                            .matteGoldReliefButton(palette, cornerRadiusDp = AzkarVisualTokens.BUTTON_RADIUS_DP.toFloat()),
                        shape = RoundedCornerShape(AzkarVisualTokens.BUTTON_RADIUS_DP.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (darkGoldRelief) Color.Transparent else palette.accent.copy(alpha = .16f),
                            contentColor = ensureContrast(palette.text, listOf(palette.surface), minimum = 4.5)
                        )
                    ) { Text("إتمام", fontSize = (12 * fontScale).sp, fontWeight = FontWeight.Bold) }
                }
            } else null
        )

        AdhkarDetailsSection(
            itemKey = dhikr.id,
            virtue = dhikr.virtue,
            source = dhikr.source,
            editorialStatusLabel = editorialStatusLabel,
            repetitionDescription = dhikr.repetitionDescription,
            repetitionNeedsReview = dhikr.repetitionNeedsReview,
            sourceDefaultCount = dhikr.sourceDefaultCount,
            ijtihadiTarget = dhikr.ijtihadiTarget,
            fontScale = fontScale,
            backgroundColor = palette.background,
            accentColor = palette.accent,
            textColor = readingContentColor,
            mutedColor = palette.muted,
            statusColor = if (showVerificationColors) ensureContrast(verificationColor, listOf(palette.surface)) else palette.muted
        )
    }


}

@Composable
private fun AdhkarReadingHeaderMetadata(
    dhikr: Dhikr,
    sequenceNumber: Int,
    readingContentColor: androidx.compose.ui.graphics.Color,
    palette: Palette,
    fontScale: Float
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            "ذكر $sequenceNumber",
            color = palette.muted,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        Text(
            dhikr.title,
            modifier = Modifier.weight(1f),
            color = readingContentColor,
            fontSize = (11 * fontScale).sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AdhkarReadingHeaderStatus(
    count: Int,
    target: Int,
    palette: Palette,
    modifier: Modifier,
    compactLabel: Boolean = false
) {
    val statusColor = if (count >= target) {
        ensureContrast(palette.success, listOf(palette.surface))
    } else palette.muted
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(statusColor))
            Text(if (count >= target) { if (compactLabel) "اكتمل" else "مكتملة" } else { if (compactLabel) "غير مكتمل" else "غير مكتملة" }, color = statusColor,
                fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun AdhkarReadingHeaderActions(
    dhikr: Dhikr,
    showManagementActions: Boolean,
    showReorderHandle: Boolean,
    isFavorite: Boolean,
    note: String,
    palette: Palette,
    onToggleFavorite: () -> Unit,
    onSaveNote: (String) -> Unit,
    onEditDhikr: (Dhikr) -> Unit,
    onMoveToTrash: () -> Unit,
    reorderListState: LazyListState,
    reorderVisibleIds: List<String>,
    onReorderDrop: (String) -> Unit,
    onReorderTargetChanged: (String?) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(0.dp)) {
        if (showManagementActions) {
            AdhkarManagementSection(
                item = dhikr, isFavorite = isFavorite, note = note, palette = palette,
                onToggleFavorite = onToggleFavorite, onSaveNote = onSaveNote,
                onEditDhikr = onEditDhikr, onMoveToTrash = onMoveToTrash
            )
        }
        if (showReorderHandle) {
            Box(
                modifier = Modifier.size(30.dp).clip(CircleShape)
                    .background(palette.background.copy(alpha = .62f))
                    .dhikrReorderDragHandle(
                        dhikrId = dhikr.id, listState = reorderListState, visibleIds = reorderVisibleIds,
                        onDrop = onReorderDrop, onTargetChanged = onReorderTargetChanged
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.DragHandle, contentDescription = "اضغط مطولًا واسحب لإعادة ترتيب الذكر",
                    tint = palette.muted, modifier = Modifier.size(17.dp))
            }
        }
    }
}
