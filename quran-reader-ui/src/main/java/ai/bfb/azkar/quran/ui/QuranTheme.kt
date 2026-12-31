package ai.bfb.azkar.quran.ui

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme

/** One persisted visual system for every standalone Quran screen and reader surface. */
enum class QuranThemeFamily(val title: String) {
    EMERALD_SANCTUARY("الزمرد الهادئ"),
    DEEP_OBSIDIAN("الأوبسيديان المطفي"),
    OCEAN_TEAL("المحيط الفيروزي"),
    ROYAL_SAPPHIRE("الياقوت الأزرق"),
    AMETHYST_NIGHT("الأماثيست"),
    ROSE_GARDEN("حديقة الورد"),
    TERRACOTTA("الطين الدافئ"),
    OLIVE_GROVE("غابة الزيتون"),
    DESERT_SAND("رمال الصحراء"),
    GRAPHITE("الجرافيت"),
    MIDNIGHT_BLUE("ليل أزرق"),
    BURGUNDY("العقيق العنابي"),
    TURQUOISE("الفيروز"),
    LAVENDER("الخزامى"),
    ANTIQUE_COPPER("النحاس العتيق"),
    MONOCHROME("أحادي هادئ")
}

enum class QuranThemeMode(val title: String) {
    SYSTEM("تلقائي"), LIGHT("فاتح"), DARK("داكن")
}

@Immutable
data class QuranThemeSelection(
    val family: QuranThemeFamily = QuranThemeFamily.EMERALD_SANCTUARY,
    val mode: QuranThemeMode = QuranThemeMode.SYSTEM
)

@Immutable
data class QuranThemePalette(
    val primary: Color,
    val onPrimary: Color,
    val accent: Color,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val readerBackground: Color,
    val readerText: Color,
    val success: Color,
    val warning: Color,
    val danger: Color
) {
    companion object {
        fun forFamily(family: QuranThemeFamily, dark: Boolean): QuranThemePalette {
            data class Seed(
                val lightPrimary: Long, val darkPrimary: Long,
                val lightAccent: Long, val darkAccent: Long,
                val lightBackground: Long, val darkBackground: Long,
                val lightSurface: Long, val darkSurface: Long,
                val lightText: Long, val darkText: Long
            )
            val seed = when (family) {
                QuranThemeFamily.EMERALD_SANCTUARY -> Seed(0xFF144D3A,0xFFD5B879,0xFF8A641E,0xFFD5B879,0xFFF6F4EF,0xFF111714,0xFFFFFFFF,0xFF1A241F,0xFF202923,0xFFECE8DD)
                QuranThemeFamily.DEEP_OBSIDIAN -> Seed(0xFF29251F,0xFFE0C27C,0xFF785B25,0xFFE0C27C,0xFFF1EEE7,0xFF090A0B,0xFFFFFFFF,0xFF151719,0xFF25231F,0xFFF0EBDD)
                QuranThemeFamily.OCEAN_TEAL -> Seed(0xFF075B62,0xFF8AD8D2,0xFF86502B,0xFFE5B978,0xFFEEF7F5,0xFF0C1B1D,0xFFFFFFFF,0xFF17292B,0xFF193537,0xFFE0F0ED)
                QuranThemeFamily.ROYAL_SAPPHIRE -> Seed(0xFF244A83,0xFFAFC9F2,0xFF856222,0xFFE2C27D,0xFFF1F4FA,0xFF101827,0xFFFFFFFF,0xFF1B2940,0xFF202D43,0xFFE6ECF7)
                QuranThemeFamily.AMETHYST_NIGHT -> Seed(0xFF62447D,0xFFD5B7F0,0xFF704A83,0xFFE1B8E8,0xFFF6F1F8,0xFF191322,0xFFFFFFFF,0xFF282035,0xFF35263E,0xFFF0E5F5)
                QuranThemeFamily.ROSE_GARDEN -> Seed(0xFF8B465B,0xFFF0B8C7,0xFF8A4558,0xFFE8B99B,0xFFFAF1F2,0xFF211419,0xFFFFFFFF,0xFF302027,0xFF452B34,0xFFF5E8EC)
                QuranThemeFamily.TERRACOTTA -> Seed(0xFF98513A,0xFFEAB69A,0xFF85442E,0xFFE4C18B,0xFFFAF2EB,0xFF211711,0xFFFFFFFF,0xFF30231B,0xFF472D23,0xFFF3E8DE)
                QuranThemeFamily.OLIVE_GROVE -> Seed(0xFF59633A,0xFFC7D18B,0xFF5E642D,0xFFE0C47A,0xFFF5F5EB,0xFF171A11,0xFFFFFFFF,0xFF252A1B,0xFF343A25,0xFFEDF0D9)
                QuranThemeFamily.DESERT_SAND -> Seed(0xFF8A6740,0xFFE5C79A,0xFF78572F,0xFFE5C58C,0xFFFAF4E9,0xFF20190F,0xFFFFFFFF,0xFF302719,0xFF463723,0xFFF4EAD7)
                QuranThemeFamily.GRAPHITE -> Seed(0xFF48515A,0xFFC4CFD8,0xFF56636E,0xFFD2B77A,0xFFF1F3F5,0xFF111519,0xFFFFFFFF,0xFF20272D,0xFF27323B,0xFFE5EBEF)
                QuranThemeFamily.MIDNIGHT_BLUE -> Seed(0xFF263D68,0xFFA9C4F5,0xFF3E5887,0xFFE0C27D,0xFFF0F3FA,0xFF0C1322,0xFFFFFFFF,0xFF18243A,0xFF202F4B,0xFFE3EAF8)
                QuranThemeFamily.BURGUNDY -> Seed(0xFF713746,0xFFE2AFC0,0xFF814255,0xFFE0C18A,0xFFFAF1F3,0xFF1C1015,0xFFFFFFFF,0xFF2B1B22,0xFF3D2630,0xFFF2E4E9)
                QuranThemeFamily.TURQUOISE -> Seed(0xFF087C78,0xFF8BE0D5,0xFF08706C,0xFFE2C38B,0xFFEDF8F6,0xFF0B1B1A,0xFFFFFFFF,0xFF172C2A,0xFF173B38,0xFFE0F2ED)
                QuranThemeFamily.LAVENDER -> Seed(0xFF625B91,0xFFC9C3F2,0xFF5E568F,0xFFE0C18B,0xFFF4F2FA,0xFF171525,0xFFFFFFFF,0xFF242238,0xFF302E4A,0xFFEBE9F8)
                QuranThemeFamily.ANTIQUE_COPPER -> Seed(0xFF80563F,0xFFE0B69A,0xFF854E2F,0xFFE6B78E,0xFFF7F1EB,0xFF1D1511,0xFFFFFFFF,0xFF2C211B,0xFF3F2D23,0xFFF1E5DA)
                QuranThemeFamily.MONOCHROME -> Seed(0xFF414141,0xFFE0E0E0,0xFF595959,0xFFBDBDBD,0xFFF3F3F3,0xFF101010,0xFFFFFFFF,0xFF202020,0xFF262626,0xFFEAEAEA)
            }
            val primary = Color((if (dark) seed.darkPrimary else seed.lightPrimary).toULong())
            val accent = Color((if (dark) seed.darkAccent else seed.lightAccent).toULong())
            val background = Color((if (dark) seed.darkBackground else seed.lightBackground).toULong())
            val surface = Color((if (dark) seed.darkSurface else seed.lightSurface).toULong())
            val text = Color((if (dark) seed.darkText else seed.lightText).toULong())
            return QuranThemePalette(
                primary = primary,
                onPrimary = if (dark) Color(0xFF151515) else Color.White,
                accent = accent,
                background = background,
                surface = surface,
                surfaceVariant = if (dark) Color(0xFF293139) else Color(0xFFECE9E1),
                onSurface = text,
                onSurfaceVariant = if (dark) Color(0xFFB9C1C8) else Color(0xFF68716F),
                readerBackground = background,
                readerText = text,
                success = if (dark) Color(0xFFB8D1A2) else Color(0xFF2E6B43),
                warning = if (dark) Color(0xFFE0C78F) else Color(0xFF8A641E),
                danger = if (dark) Color(0xFFFFA49B) else Color(0xFFB3261E)
            )
        }
    }
}

@Immutable
data class QuranThemeController(
    val selection: QuranThemeSelection,
    val isDark: Boolean,
    val palette: QuranThemePalette,
    val select: (QuranThemeSelection) -> Unit
)

val LocalQuranThemeController = compositionLocalOf<QuranThemeController> {
    error("QuranThemeController is only available inside QuranAppTheme.")
}
private val LocalQuranThemePalette = compositionLocalOf<QuranThemePalette> {
    error("QuranThemePalette is only available inside QuranAppTheme.")
}

/** Theme tokens are composable so reader chrome and every center follow the selected palette. */
object QuranVisualTokens {
    val emerald: Color @Composable get() = LocalQuranThemePalette.current.primary
    val emeraldDeep: Color @Composable get() = LocalQuranThemePalette.current.primary
    val emeraldSoft: Color @Composable get() = LocalQuranThemePalette.current.accent
    val gold: Color @Composable get() = LocalQuranThemePalette.current.accent
    val goldMuted: Color @Composable get() = LocalQuranThemePalette.current.accent
    val paper: Color @Composable get() = LocalQuranThemePalette.current.readerBackground
    val surface: Color @Composable get() = LocalQuranThemePalette.current.surface
    val ink: Color @Composable get() = LocalQuranThemePalette.current.onSurface
    val muted: Color @Composable get() = LocalQuranThemePalette.current.onSurfaceVariant
    val darkBackground: Color @Composable get() = LocalQuranThemePalette.current.background
    val darkSurface: Color @Composable get() = LocalQuranThemePalette.current.surface
    val darkElevated: Color @Composable get() = LocalQuranThemePalette.current.surfaceVariant
    val darkText: Color @Composable get() = LocalQuranThemePalette.current.onSurface
    val success: Color @Composable get() = LocalQuranThemePalette.current.success
    val warning: Color @Composable get() = LocalQuranThemePalette.current.warning
    val danger: Color @Composable get() = LocalQuranThemePalette.current.danger
}

@Composable
fun QuranAppTheme(content: @Composable () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val systemDark = isSystemInDarkTheme()
    var selection by remember {
        mutableStateOf(
            runCatching {
                val prefs = context.getSharedPreferences("quran_standalone_theme_v1", Context.MODE_PRIVATE)
                QuranThemeSelection(
                    family = QuranThemeFamily.valueOf(prefs.getString("family", QuranThemeFamily.EMERALD_SANCTUARY.name)!!),
                    mode = QuranThemeMode.valueOf(prefs.getString("mode", QuranThemeMode.SYSTEM.name)!!)
                )
            }.getOrDefault(QuranThemeSelection())
        )
    }
    val dark = when (selection.mode) {
        QuranThemeMode.SYSTEM -> systemDark
        QuranThemeMode.LIGHT -> false
        QuranThemeMode.DARK -> true
    }
    val palette = QuranThemePalette.forFamily(selection.family, dark)
    val controller = QuranThemeController(selection, dark, palette) { next ->
        selection = next
        context.getSharedPreferences("quran_standalone_theme_v1", Context.MODE_PRIVATE).edit()
            .putString("family", next.family.name)
            .putString("mode", next.mode.name)
            .apply()
    }
    val scheme = if (dark) darkColorScheme(
        primary = palette.primary, onPrimary = palette.onPrimary,
        secondary = palette.accent, onSecondary = palette.onPrimary,
        tertiary = palette.accent, background = palette.background,
        surface = palette.surface, onSurface = palette.onSurface,
        onBackground = palette.onSurface, surfaceVariant = palette.surfaceVariant,
        onSurfaceVariant = palette.onSurfaceVariant
    ) else lightColorScheme(
        primary = palette.primary, onPrimary = palette.onPrimary,
        secondary = palette.accent, onSecondary = Color.White,
        tertiary = palette.accent, background = palette.background,
        surface = palette.surface, onSurface = palette.onSurface,
        onBackground = palette.onSurface, surfaceVariant = palette.surfaceVariant,
        onSurfaceVariant = palette.onSurfaceVariant
    )
    CompositionLocalProvider(
        LocalQuranThemePalette provides palette,
        LocalQuranThemeController provides controller
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
