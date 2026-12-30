package ai.bfb.azkar

import android.content.Context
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily as ComposeFontFamily
import androidx.glance.text.FontFamily as GlanceFontFamily
import androidx.compose.ui.unit.sp

internal data class WidgetFontOption(val id: String, val label: String)
internal val arabicWidgetFontOptions = listOf(
    WidgetFontOption(WidgetFontPreset.ARABIC_SYSTEM, "النظام الافتراضي"),
    WidgetFontOption(WidgetFontPreset.ARABIC_NASKH, "نسخي كلاسيكي"),
    WidgetFontOption(WidgetFontPreset.ARABIC_KUFI, "كوفي واضح"),
    WidgetFontOption(WidgetFontPreset.ARABIC_CONDENSED, "مكثّف عصري"),
    WidgetFontOption(WidgetFontPreset.ARABIC_MONO, "أحادي تقني"),
    WidgetFontOption(WidgetFontPreset.ARABIC_CURSIVE, "انسيابي"),
    WidgetFontOption(WidgetFontPreset.ARABIC_AMIRI_QURAN, "أميري قرآني • مخصص"),
    WidgetFontOption(WidgetFontPreset.ARABIC_IBM_PLEX, "IBM Plex Arabic • مخصص"),
    WidgetFontOption(WidgetFontPreset.ARABIC_NOTO_NASKH, "Noto Naskh • مخصص"),
    WidgetFontOption(WidgetFontPreset.ARABIC_NOTO_KUFI, "Noto Kufi • مخصص"),
    WidgetFontOption(WidgetFontPreset.ARABIC_READEX, "Readex Pro • مخصص")
)
internal val latinWidgetFontOptions = listOf(
    WidgetFontOption(WidgetFontPreset.LATIN_SYSTEM, "System"),
    WidgetFontOption(WidgetFontPreset.LATIN_SANS, "Sans"),
    WidgetFontOption(WidgetFontPreset.LATIN_CONDENSED, "Sans Condensed"),
    WidgetFontOption(WidgetFontPreset.LATIN_SERIF, "Serif"),
    WidgetFontOption(WidgetFontPreset.LATIN_MONO, "Monospace"),
    WidgetFontOption(WidgetFontPreset.LATIN_CURSIVE, "Cursive"),
    WidgetFontOption(WidgetFontPreset.LATIN_READEX, "Readex Pro • Bundled"),
    WidgetFontOption(WidgetFontPreset.LATIN_IBM_PLEX, "IBM Plex • Bundled")
)

/** System families stay native; bundled typefaces are rasterized for Glance RemoteViews. */
internal fun widgetGlanceFontFamily(preset: String?, arabic: Boolean): GlanceFontFamily = when (preset) {
    WidgetFontPreset.ARABIC_NASKH, WidgetFontPreset.LATIN_SERIF -> GlanceFontFamily.Serif
    WidgetFontPreset.ARABIC_KUFI -> GlanceFontFamily("sans-serif-medium")
    WidgetFontPreset.LATIN_SANS -> GlanceFontFamily.SansSerif
    WidgetFontPreset.ARABIC_CONDENSED, WidgetFontPreset.LATIN_CONDENSED -> GlanceFontFamily("sans-serif-condensed")
    WidgetFontPreset.ARABIC_MONO, WidgetFontPreset.LATIN_MONO -> GlanceFontFamily.Monospace
    WidgetFontPreset.ARABIC_CURSIVE, WidgetFontPreset.LATIN_CURSIVE -> GlanceFontFamily.Cursive
    else -> GlanceFontFamily.SansSerif
}

internal fun widgetPreviewFontFamily(context: Context, preset: String?, arabic: Boolean): ComposeFontFamily =
    AzkarFonts.widgetComposeFamily(context, preset) ?: when (preset) {
        WidgetFontPreset.ARABIC_NASKH, WidgetFontPreset.LATIN_SERIF -> ComposeFontFamily.Serif
        WidgetFontPreset.ARABIC_KUFI -> ComposeFontFamily(Typeface.create("sans-serif-medium", Typeface.NORMAL))
        WidgetFontPreset.LATIN_SANS -> ComposeFontFamily.SansSerif
        WidgetFontPreset.ARABIC_CONDENSED, WidgetFontPreset.LATIN_CONDENSED ->
            ComposeFontFamily(Typeface.create("sans-serif-condensed", Typeface.NORMAL))
        WidgetFontPreset.ARABIC_MONO, WidgetFontPreset.LATIN_MONO -> ComposeFontFamily.Monospace
        WidgetFontPreset.ARABIC_CURSIVE, WidgetFontPreset.LATIN_CURSIVE -> ComposeFontFamily.Cursive
        else -> ComposeFontFamily.SansSerif
    }

@Composable
internal fun WidgetFontSelector(title: String, selectedId: String?, options: List<WidgetFontOption>, arabic: Boolean, onSelected: (String) -> Unit) {
    var expanded by remember(title) { mutableStateOf(false) }
    val selected = options.firstOrNull { it.id == selectedId } ?: options.first()
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(title)
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text(selected.label) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option.label) }, onClick = { onSelected(option.id); expanded = false })
            }
        }
        Text(if (arabic) "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ" else "The quick brown fox • 0123456789",
            style = TextStyle(fontFamily = widgetPreviewFontFamily(context, selected.id, arabic), fontSize = 17.sp))
    }
}
