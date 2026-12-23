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
    showVerificationColors: Boolean = true,
    verificationColorStyle: String = "SIDE_BAR",
    onEditDhikr: (Dhikr) -> Unit,
    onDismissCompleted: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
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
    showManagementActions: Boolean = true
) {
    var swipeDistance by remember(dhikr.id) { mutableFloatStateOf(0f) }
    val verificationColor = editorialStatusColor(dhikr.editorialStatus)

    Column(
        Modifier.fillMaxWidth()
            .then(if (reduceMotion) Modifier else Modifier.animateContentSize())
            .shadow(8.dp, RoundedCornerShape(cardCornerRadius.dp), clip = false)
            .clip(RoundedCornerShape(cardCornerRadius.dp))
            .background(palette.surface)
            .border(
                if (isReorderTarget) 2.5.dp else if (showVerificationColors && verificationColorStyle == "BORDER") 1.5.dp else 1.dp,
                if (isReorderTarget) palette.accent.copy(alpha = .95f)
                else if (showVerificationColors && verificationColorStyle == "BORDER") verificationColor.copy(alpha = .82f)
                else palette.accent.copy(alpha = .22f),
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
            .padding(horizontal = 16.dp, vertical = 14.dp)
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showVerificationColors && verificationColorStyle == "SIDE_BAR") {
                Box(Modifier.width(4.dp).height(22.dp).clip(RoundedCornerShape(4.dp)).background(verificationColor))
                Spacer(Modifier.width(8.dp))
            }
            if (showVerificationColors && verificationColorStyle == "CORNER") {
                Box(Modifier.size(8.dp).clip(CircleShape).background(verificationColor))
                Spacer(Modifier.width(7.dp))
            }
            Text(dhikr.title, color = palette.accent, fontSize = (15 * fontScale).sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (showManagementActions) {
                Icon(
                    Icons.Default.DragHandle,
                    contentDescription = "اسحب لإعادة ترتيب الذكر",
                    tint = palette.muted,
                    modifier = Modifier.size(22.dp).dhikrReorderDragHandle(
                        dhikrId = dhikr.id,
                        listState = reorderListState,
                        visibleIds = reorderVisibleIds,
                        onDrop = onReorderDrop,
                        onTargetChanged = onReorderTargetChanged
                    )
                )
            }
            if (count >= target) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.accent.copy(alpha = .13f)
                ) {
                    Row(
                        Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = palette.accent, modifier = Modifier.size(13.dp))
                        Text("مكتمل", color = palette.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

        }
        if (showManagementActions) {
            AdhkarManagementSection(
                item = dhikr,
                isFavorite = isFavorite,
                note = note,
                palette = palette,
                onToggleFavorite = onToggleFavorite,
                onSaveNote = onSaveNote,
                onEditDhikr = onEditDhikr,
                onMoveUp = onMoveUp,
                onMoveDown = onMoveDown,
                onMoveToTrash = onMoveToTrash
            )
        }
        Spacer(Modifier.height(5.dp))
        Text(
            buildString {
                append(dhikr.categoryLabel)
                dhikr.subgroupLabel?.takeIf { it.isNotBlank() }?.let { append(" / ").append(it) }
            },
            color = palette.muted, fontSize = (10 * fontScale).sp, lineHeight = (15 * fontScale).sp,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )
        AdhkarSourceMetadata(
            sourceDefaultCount = dhikr.sourceDefaultCount,
            ijtihadiTarget = dhikr.ijtihadiTarget,
            repetitionDescription = dhikr.repetitionDescription,
            targetOptions = targetOptions,
            repetitionNeedsReview = dhikr.repetitionNeedsReview,
            fontScale = fontScale,
            mutedColor = palette.muted
        )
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
            textColor = palette.text,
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
            fontScale = fontScale,
            backgroundColor = palette.background,
            accentColor = palette.accent,
            textColor = palette.text,
            mutedColor = palette.muted,
            statusColor = if (showVerificationColors) ensureContrast(verificationColor, listOf(palette.surface)) else palette.muted
        )
        AdhkarCounterSection(
            itemKey = dhikr.id,
            target = target,
            count = count,
            targetOptions = targetOptions,
            focusMode = focusMode,
            showManagementActions = showManagementActions,
            fontScale = fontScale,
            palette = palette,
            onIncrement = onIncrement,
            onDecrement = onDecrement,
            onResetCounter = onResetCounter,
            onSetTarget = onSetTarget
        )
    }


}
