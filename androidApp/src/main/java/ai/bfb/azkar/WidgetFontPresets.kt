package ai.bfb.azkar

import android.graphics.Typeface
import ai.bfb.azkar.domain.widget.WidgetFontPreset
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp

internal data class WidgetFontOption(val id: String, val label: String)
internal val arabicWidgetFontOptions = listOf(
    WidgetFontOption(WidgetFontPreset.ARABIC_SYSTEM, "النظام الافتراضي"),
    WidgetFontOption(WidgetFontPreset.ARABIC_NASKH, "نسخي كلاسيكي"),
    WidgetFontOption(WidgetFontPreset.ARABIC_KUFI, "كوفي واضح"),
    WidgetFontOption(WidgetFontPreset.ARABIC_CONDENSED, "مكثّف عصري"),
    WidgetFontOption(WidgetFontPreset.ARABIC_MONO, "أحادي تقني"),
    WidgetFontOption(WidgetFontPreset.ARABIC_CURSIVE, "انسيابي")
)
internal val latinWidgetFontOptions = listOf(
    WidgetFontOption(WidgetFontPreset.LATIN_SYSTEM, "System"),
    WidgetFontOption(WidgetFontPreset.LATIN_SANS, "Sans"),
    WidgetFontOption(WidgetFontPreset.LATIN_CONDENSED, "Sans Condensed"),
    WidgetFontOption(WidgetFontPreset.LATIN_SERIF, "Serif"),
    WidgetFontOption(WidgetFontPreset.LATIN_MONO, "Monospace"),
    WidgetFontOption(WidgetFontPreset.LATIN_CURSIVE, "Cursive")
)

/** Glance 1.1.x exposes Android system families in RemoteViews; custom app fonts are not supported. */
internal fun widgetSystemFontFamily(preset: String?, arabic: Boolean): FontFamily = when (preset) {
    WidgetFontPreset.ARABIC_NASKH, WidgetFontPreset.LATIN_SERIF -> FontFamily.Serif
    WidgetFontPreset.ARABIC_KUFI, WidgetFontPreset.LATIN_SANS -> FontFamily.SansSerif
    WidgetFontPreset.ARABIC_CONDENSED, WidgetFontPreset.LATIN_CONDENSED ->
        FontFamily(Typeface.create("sans-serif-condensed", Typeface.NORMAL))
    WidgetFontPreset.ARABIC_MONO, WidgetFontPreset.LATIN_MONO -> FontFamily.Monospace
    WidgetFontPreset.ARABIC_CURSIVE, WidgetFontPreset.LATIN_CURSIVE -> FontFamily.Cursive
    WidgetFontPreset.ARABIC_SYSTEM, WidgetFontPreset.LATIN_SYSTEM, null -> FontFamily.Default
    else -> if (arabic) FontFamily.SansSerif else FontFamily.SansSerif
}

@Composable
internal fun WidgetFontSelector(title: String, selectedId: String?, options: List<WidgetFontOption>, arabic: Boolean, onSelected: (String) -> Unit) {
    var expanded by remember(title) { mutableStateOf(false) }
    val selected = options.firstOrNull { it.id == selectedId } ?: options.first()
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(title)
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text(selected.label) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option.label) }, onClick = { onSelected(option.id); expanded = false })
            }
        }
        Text(if (arabic) "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ" else "The quick brown fox • 0123456789",
            style = TextStyle(fontFamily = widgetSystemFontFamily(selected.id, arabic), fontSize = 17.sp))
    }
}
