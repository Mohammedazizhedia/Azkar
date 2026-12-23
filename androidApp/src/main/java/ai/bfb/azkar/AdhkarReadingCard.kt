package ai.bfb.azkar

import ai.bfb.azkar.domain.content.*
import ai.bfb.azkar.domain.settings.FontFamilyChoice
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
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
    target: Int, count: Int, targetOptions: List<Int>,
    isFavorite: Boolean, onToggleFavorite: () -> Unit,
    note: String, onSaveNote: (String) -> Unit,
    onMoveToTrash: () -> Unit,
    fontScale: Float, fontFamilyChoice: FontFamilyChoice, letterSpacing: Float, lineSpacing: Float, cardCornerRadius: Float, reduceMotion: Boolean, palette: Palette,
    onLongPressSelect: () -> Unit,
    onIncrement: () -> Unit, onDecrement: () -> Unit, onResetCounter: () -> Unit, onSetTarget: (Int) -> Unit,
    focusMode: Boolean = false,
    showManagementActions: Boolean = true,
    showReorderHandle: Boolean = showManagementActions
) {
    var swipeDistance by remember(dhikr.id) { mutableFloatStateOf(0f) }
    val verificationColor = editorialStatusColor(dhikr.editorialStatus)
    // Give the actual Arabic body its own theme-derived color instead of leaving all card content monochrome.
    val readingContentColor = ensureContrast(palette.accent, listOf(palette.background), minimum = 4.5)

    Column(
        Modifier.fillMaxWidth()
            .then(if (reduceMotion) Modifier else Modifier.animateContentSize())
            .shadow(9.dp, RoundedCornerShape(cardCornerRadius.dp), clip = false)
            .clip(RoundedCornerShape(cardCornerRadius.dp))
            .background(Brush.verticalGradient(listOf(palette.surface, palette.accent.copy(alpha = .055f), palette.surface)))
            .border(
                if (isReorderTarget) 2.5.dp else if (showVerificationColors && verificationColorStyle == "BORDER") 1.5.dp else 1.dp,
                if (isReorderTarget) palette.accent.copy(alpha = .95f)
                else if (showVerificationColors && verificationColorStyle == "BORDER") verificationColor.copy(alpha = .82f)
                else palette.accent.copy(alpha = .58f),
                RoundedCornerShape(cardCornerRadius.dp)
            )
            .drawWithContent {
                drawContent()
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
        // Three fixed visual zones keep the completion marker centered on both phones and tablets.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        dhikr.categoryLabel,
                        color = palette.accent,
                        fontSize = (9 * fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "ذكر $sequenceNumber",
                        color = palette.muted,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        dhikr.title,
                        modifier = Modifier.weight(1f, fill = false),
                        color = readingContentColor,
                        fontSize = (10 * fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val statusColor = if (count >= target) {
                ensureContrast(androidx.compose.ui.graphics.Color(0xFF2F8068), listOf(palette.surface))
            } else palette.muted
            Box(
                modifier = Modifier.width(84.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.width(7.dp).height(1.dp).background(statusColor.copy(alpha = .9f)))
                    Box(Modifier.width(7.dp).height(1.dp).background(statusColor.copy(alpha = .9f)))
                    Text(
                        if (count >= target) "مكتملة" else "غير مكتملة",
                        color = statusColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Box(Modifier.size(8.dp).clip(CircleShape).background(statusColor))
                }
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    if (showManagementActions) {
                        AdhkarManagementSection(
                            item = dhikr,
                            isFavorite = isFavorite,
                            note = note,
                            palette = palette,
                            onToggleFavorite = onToggleFavorite,
                            onSaveNote = onSaveNote,
                            onEditDhikr = onEditDhikr,
                            onMoveToTrash = onMoveToTrash
                        )
                    }
                    if (showReorderHandle) {
                        Box(
                            modifier = Modifier.size(30.dp).clip(CircleShape)
                                .background(palette.background.copy(alpha = .62f))
                                .dhikrReorderDragHandle(
                                    dhikrId = dhikr.id,
                                    listState = reorderListState,
                                    visibleIds = reorderVisibleIds,
                                    onDrop = onReorderDrop,
                                    onTargetChanged = onReorderTargetChanged
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.DragHandle,
                                contentDescription = "اضغط مطولًا واسحب لإعادة ترتيب الذكر",
                                tint = palette.muted,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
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
        AdhkarCounterSection(
            itemKey = dhikr.id,
            target = target,
            count = count,
            targetOptions = targetOptions,
            sourceDefaultCount = dhikr.sourceDefaultCount,
            ijtihadiTarget = dhikr.ijtihadiTarget,
            focusMode = focusMode,
            showManagementActions = showManagementActions,
            allowTargetChange = showManagementActions,
            fontScale = fontScale,
            palette = palette,
            onIncrement = onIncrement,
            onDecrement = onDecrement,
            onResetCounter = onResetCounter,
            onSetTarget = onSetTarget
        )
    }


}
