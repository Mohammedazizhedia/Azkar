package ai.bfb.azkar

import ai.bfb.azkar.domain.settings.FontFamilyChoice

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Reusable Arabic reading surface shared by the current and replacement dhikr cards.
 * Presentation is intentionally isolated from counters, personal targets and persistence.
 */
@Composable
internal fun AdhkarTextSurface(
    leadingText: String,
    basmala: String?,
    content: String,
    referenceLabel: String?,
    fontScale: Float,
    lineSpacing: Float,
    letterSpacing: Float,
    fontFamilyChoice: FontFamilyChoice,
    backgroundColor: Color,
    accentColor: Color,
    emphasizedTextColor: Color,
    textColor: Color,
    mutedColor: Color,
    onLongPressSelect: () -> Unit,
    itemKey: String
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val selectedFont = AzkarFonts.forChoice(context, fontFamilyChoice)
    // Multi-tone reading: the body remains high-contrast, while the divine name
    // receives a restrained, contrast-safe gold emphasis in both theme modes.
    val bodyContrastColor = ensureContrast(textColor, listOf(backgroundColor), minimum = 4.5)
    val emphasizedColor = ensureContrast(emphasizedTextColor, listOf(backgroundColor), minimum = 4.5)
    val accentContrastColor = ensureContrast(accentColor, listOf(backgroundColor), minimum = 4.5)
    val mutedContrastColor = ensureContrast(mutedColor, listOf(backgroundColor), minimum = 4.5)
    val richContent = buildAnnotatedString {
        append(content)
        Regex("اللّٰه|اللَّه|الله|ﷲ|ﷻ").findAll(content).forEach { match ->
            addStyle(
                SpanStyle(color = emphasizedColor, fontWeight = FontWeight.Bold),
                match.range.first,
                match.range.last + 1
            )
        }
    }
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(backgroundColor)
            .border(1.2.dp, accentColor.copy(alpha = .38f), RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        val readingModifier = Modifier.fillMaxWidth().padding(vertical = 9.dp)
            .pointerInput(itemKey) { detectTapGestures(onLongPress = { onLongPressSelect() }) }
        if (leadingText.isNotBlank()) {
            Text(
                leadingText,
                color = mutedContrastColor,
                fontSize = (12 * fontScale).sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        basmala?.let {
            Text(
                it,
                color = accentContrastColor,
                fontSize = (18 * fontScale).sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                fontFamily = selectedFont,
                modifier = Modifier.fillMaxWidth().padding(top = 5.dp, bottom = 2.dp)
            )
        }
        Text(
            richContent,
            color = bodyContrastColor,
            fontSize = (27 * fontScale).sp,
            lineHeight = (45 * fontScale * lineSpacing).sp,
            letterSpacing = (letterSpacing * fontScale).sp,
            fontWeight = if (fontFamilyChoice == FontFamilyChoice.AMIRI_QURAN) FontWeight.Bold else FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            fontFamily = selectedFont,
            modifier = readingModifier
        )
        referenceLabel?.let {
            Text(
                it,
                color = accentContrastColor,
                fontSize = (11 * fontScale).sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 4.dp)
            )
        }
    }
}
