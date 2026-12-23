package ai.bfb.azkar

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.Modifier

/**
 * Shared visual tokens for Azkar themes; the first palette is the approved Emerald Sanctuary default.
 * Keep UI colors, spacing, radii, and motion timings here rather than inside screens.
 */
internal data class Palette(
    val name: String,
    val background: Color,
    val surface: Color,
    val accent: Color,
    val text: Color,
    val muted: Color,
    val glassGlow: Float = 0.24f
)

internal val palettes = listOf(
    Palette("ملاذ الزمرد", Color(0xFFF3F1E9), Color(0xFFFFFFFF), Color(0xFF8A6B35), Color(0xFF1C2D25), Color(0xFF637168)),
    Palette("نيلي قمري", Color(0xFFF0F3FA), Color(0xFFFFFFFF), Color(0xFF405A91), Color(0xFF1B2638), Color(0xFF59677D)),
    Palette("رمال الفجر", Color(0xFFF7F1E6), Color(0xFFFFFCF5), Color(0xFF8A6838), Color(0xFF29291F), Color(0xFF777568)),
    Palette("أفق اليشم", Color(0xFFEDF6F0), Color(0xFFFFFFFF), Color(0xFF28745B), Color(0xFF18352B), Color(0xFF526D60)),
    Palette("هالة السبج", Color(0xFFF0F1F2), Color(0xFFFFFFFF), Color(0xFF4A5862), Color(0xFF20262B), Color(0xFF5D6870)),
    Palette("لؤلؤ ومريمية", Color(0xFFF3F5EF), Color(0xFFFFFFFF), Color(0xFF617D67), Color(0xFF25342D), Color(0xFF65766B)),
    Palette("برقوق الشفق", Color(0xFFF6F0F7), Color(0xFFFFFFFF), Color(0xFF80528A), Color(0xFF34243A), Color(0xFF766A7A)),
    Palette("ليل الصحراء", Color(0xFFF6F0E3), Color(0xFFFFFCF5), Color(0xFF8A6A35), Color(0xFF302819), Color(0xFF75684F)),
    Palette("تناغم المريمية", Color(0xFFEAF1E8), Color(0xFFFFFFFF), Color(0xFF527458), Color(0xFF25362B), Color(0xFF66776A)),
    Palette("وردة المساء", Color(0xFFF8EFF0), Color(0xFFFFFFFF), Color(0xFF985B67), Color(0xFF3B292D), Color(0xFF806B70)),
    Palette("رمادي هادئ", Color(0xFFEFF1F3), Color(0xFFFFFFFF), Color(0xFF526C7B), Color(0xFF20262C), Color(0xFF606B73)),
    Palette("بيج ناعم", Color(0xFFF4EBDD), Color(0xFFFFFCF6), Color(0xFF8A6945), Color(0xFF332D25), Color(0xFF786B5C)),
    Palette("لافندر الشفق", Color(0xFFF3EFF8), Color(0xFFFFFFFF), Color(0xFF745A91), Color(0xFF30263F), Color(0xFF756A84)),
    Palette("وردي غباري", Color(0xFFF4E8E8), Color(0xFFFFFBFB), Color(0xFF9C5D69), Color(0xFF3B292D), Color(0xFF806B70)),
    Palette("دفء الكثبان", Color(0xFFF0E5D2), Color(0xFFFFFAF0), Color(0xFF8C6531), Color(0xFF382E20), Color(0xFF78664F)),
    Palette("ضباب مائي", Color(0xFFE7F3F1), Color(0xFFFFFFFF), Color(0xFF347B74), Color(0xFF1D3836), Color(0xFF55736F)),
    Palette("زمرد رقمي", Color(0xFFE9F5F0), Color(0xFFFFFFFF), Color(0xFF087F68), Color(0xFF12352D), Color(0xFF52766B)),
    Palette("سماء رقمية", Color(0xFFECF5FA), Color(0xFFFFFFFF), Color(0xFF2479A7), Color(0xFF173247), Color(0xFF587589)),
    Palette("ذهب رقمي", Color(0xFFF8F2E5), Color(0xFFFFFCF5), Color(0xFF9A702C), Color(0xFF382D1C), Color(0xFF796B50)),
    Palette("بنفسج رقمي", Color(0xFFF3EFF9), Color(0xFFFFFFFF), Color(0xFF7654A6), Color(0xFF302442), Color(0xFF756887)),
    Palette("طبيعة رقمية", Color(0xFFEEF4E9), Color(0xFFFFFFFF), Color(0xFF557C42), Color(0xFF283A25), Color(0xFF697B62)),
    Palette("ليل رقمي", Color(0xFFECEFF6), Color(0xFFFFFFFF), Color(0xFF465B8D), Color(0xFF222B43), Color(0xFF66738D)),
    Palette("زجاج النعناع", Color(0xFFEAF5F1), Color(0xFFFFFFFF), Color(0xFF55988A), Color(0xFF24443D), Color(0xFF718E87)),
    Palette("زجاج السماء", Color(0xFFEDF5F8), Color(0xFFFFFFFF), Color(0xFF6798B0), Color(0xFF263F4C), Color(0xFF718A96)),
    Palette("زجاج اللافندر", Color(0xFFF2F0F7), Color(0xFFFFFFFF), Color(0xFF8877A7), Color(0xFF393248), Color(0xFF81798D)),
    Palette("زجاج اللؤلؤ", Color(0xFFF5F4F0), Color(0xFFFFFFFF), Color(0xFF9A9A91), Color(0xFF3D3E3A), Color(0xFF81827B)),
    Palette("زجاج المريمية", Color(0xFFF0F3EC), Color(0xFFFFFFFF), Color(0xFF81957C), Color(0xFF344334), Color(0xFF788675)),
    Palette("زجاج الدخان", Color(0xFFEFF1F3), Color(0xFFFFFFFF), Color(0xFF788692), Color(0xFF303A43), Color(0xFF75808A)),
    Palette("Aurora A", Color(0xFFEEF3F8), Color(0xFFFFFFFF), Color(0xFF0E9F8E), Color(0xFF0E1A2B), Color(0xFF64748B)),
    Palette("Aurora B", Color(0xFFF6F3FB), Color(0xFFFFFFFF), Color(0xFF6D4AFF), Color(0xFF1B1433), Color(0xFF7A7396))
)

internal val darkPalettes = listOf(
    Palette("ملاذ الزمرد", Color(0xFF0A100E), Color(0xFF16211C), Color(0xFFB99A5B), Color(0xFFF5F2E9), Color(0xFF9AA99F)),
    Palette("نيلي قمري", Color(0xFF101827), Color(0xFF202D42), Color(0xFF9CC7D8), Color(0xFFF3F5FA), Color(0xFFB8C3D2)),
    Palette("رمال الفجر", Color(0xFF29251E), Color(0xFF3B3429), Color(0xFFE0BD80), Color(0xFFFFF7E9), Color(0xFFD1C3AA)),
    Palette("أفق اليشم", Color(0xFF123D36), Color(0xFF1D4C42), Color(0xFF9DD3B8), Color(0xFFF1F8F3), Color(0xFFB8D0C3)),
    Palette("هالة السبج", Color(0xFF111418), Color(0xFF242A30), Color(0xFFB9C5C0), Color(0xFFF3F5F4), Color(0xFFA5AFAB)),
    Palette("لؤلؤ ومريمية", Color(0xFF202B25), Color(0xFF2D3A32), Color(0xFFB2C7A9), Color(0xFFF6F7F1), Color(0xFFC3CEC4)),
    Palette("برقوق الشفق", Color(0xFF271D31), Color(0xFF392B43), Color(0xFFD0A9D9), Color(0xFFF7F0FA), Color(0xFFC9B8D0)),
    Palette("ليل الصحراء", Color(0xFF252016), Color(0xFF3A3020), Color(0xFFE0B96D), Color(0xFFFFF5DF), Color(0xFFD2C4A6)),
    Palette("تناغم المريمية", Color(0xFF1F3025), Color(0xFF304535), Color(0xFFA8C6A5), Color(0xFFE7EFE5), Color(0xFFB9C9BA)),
    Palette("وردة المساء", Color(0xFF2B2025), Color(0xFF403038), Color(0xFFE5A9AE), Color(0xFFFFF2F1), Color(0xFFD5C1C4)),
    Palette("رمادي هادئ", Color(0xFF20262C), Color(0xFF303941), Color(0xFFA9C1D0), Color(0xFFF0F2F4), Color(0xFFC0C9CE)),
    Palette("بيج ناعم", Color(0xFF302A22), Color(0xFF42392E), Color(0xFFD1B28A), Color(0xFFF4EBDD), Color(0xFFCFC2B0)),
    Palette("لافندر الشفق", Color(0xFF27213A), Color(0xFF39314F), Color(0xFFD5B6E8), Color(0xFFF7F0FA), Color(0xFFC9B8D0)),
    Palette("وردي غباري", Color(0xFF34262B), Color(0xFF49353C), Color(0xFFE0A0AA), Color(0xFFFFF1F2), Color(0xFFD6BEC2)),
    Palette("دفء الكثبان", Color(0xFF382E20), Color(0xFF4A3C29), Color(0xFFE0B77A), Color(0xFFF0E1C7), Color(0xFFD0C0A5)),
    Palette("ضباب مائي", Color(0xFF1D3836), Color(0xFF294A46), Color(0xFF8FC8C0), Color(0xFFE4F2EF), Color(0xFFB5D0CC)),
    Palette("زمرد رقمي", Color(0xFF102D29), Color(0xFF1B4039), Color(0xFF73D4B5), Color(0xFFE7F7F1), Color(0xFFB3CEC3)),
    Palette("سماء رقمية", Color(0xFF142B3C), Color(0xFF203F54), Color(0xFF8ED5F2), Color(0xFFEAF6FC), Color(0xFFB7D0DC)),
    Palette("ذهب رقمي", Color(0xFF302719), Color(0xFF473922), Color(0xFFE6C17D), Color(0xFFFFF6E6), Color(0xFFD5C4A5)),
    Palette("بنفسج رقمي", Color(0xFF292039), Color(0xFF3B2F50), Color(0xFFC5A8F0), Color(0xFFF5F0FC), Color(0xFFC9BBD8)),
    Palette("طبيعة رقمية", Color(0xFF202F25), Color(0xFF304536), Color(0xFFB2D49A), Color(0xFFF0F7EB), Color(0xFFC1D0B6)),
    Palette("ليل رقمي", Color(0xFF172138), Color(0xFF263552), Color(0xFFA8C4F5), Color(0xFFF0F4FF), Color(0xFFBAC6DF)),
    Palette("زجاج النعناع", Color(0xFF203A36), Color(0xFF2D4C46), Color(0xFF9BD9CA), Color(0xFFEAF8F4), Color(0xFFBED4CE)),
    Palette("زجاج السماء", Color(0xFF203746), Color(0xFF304C5D), Color(0xFFA8D7E8), Color(0xFFEDF7FB), Color(0xFFC1D5DE)),
    Palette("زجاج اللافندر", Color(0xFF302A3C), Color(0xFF433B52), Color(0xFFCAB9E6), Color(0xFFF5F0FB), Color(0xFFD0C5DD)),
    Palette("زجاج اللؤلؤ", Color(0xFF343638), Color(0xFF484B4D), Color(0xFFD1D0C7), Color(0xFFF7F6F1), Color(0xFFD0D0CA)),
    Palette("زجاج المريمية", Color(0xFF29372D), Color(0xFF3A4A3D), Color(0xFFB8CBB1), Color(0xFFF1F6EF), Color(0xFFC9D4C4)),
    Palette("زجاج الدخان", Color(0xFF242D35), Color(0xFF36414B), Color(0xFFB5C3CE), Color(0xFFF0F4F7), Color(0xFFC2CCD3)),
    Palette("Aurora A", Color(0xFF060B14), Color(0xFF0E1626), Color(0xFF2DD4BF), Color(0xFFE8EEF8), Color(0xFF8A9AB5)),
    Palette("Aurora B", Color(0xFF07050F), Color(0xFF120E24), Color(0xFF8B6CFF), Color(0xFFF2EEFF), Color(0xFF9A91C0))
)

internal object AzkarVisualTokens {
    const val CARD_RADIUS_DP = 16
    const val LARGE_CARD_RADIUS_DP = 20
    const val A_CARD_RADIUS_DP = 22
    const val B_CARD_RADIUS_DP = 26
    const val A_BUTTON_RADIUS_DP = 16
    const val B_ICON_BUTTON_RADIUS_DP = 999
    const val MIN_TOUCH_TARGET_DP = 44
    const val REDUCED_MOTION_DURATION_MS = 0
    const val BUTTON_RADIUS_DP = 16
    const val ICON_TOUCH_TARGET_DP = 44
    const val SCREEN_HORIZONTAL_PADDING_DP = 18
    const val SECTION_GAP_DP = 16
    const val CARD_GAP_DP = 12
    const val CONTENT_MAX_WIDTH_DP = 720
    const val MOTION_DURATION_MS = 200
    const val QURAN_FONT_SIZE_SP = 22
    const val QURAN_LINE_HEIGHT_SP = 45

    // Daily Plan V2: shared matte-card geometry and depth.
    const val DAILY_PLAN_OUTER_RADIUS_DP = 26
    const val DAILY_PLAN_CARD_RADIUS_DP = 20
    const val DAILY_PLAN_CARD_ELEVATION_DP = 7
    const val DAILY_PLAN_SECTION_GAP_DP = 12
    const val DAILY_PLAN_AXIS_GAP_DP = 10
    const val DAILY_PLAN_ACCENT_BAR_HEIGHT_DP = 4
    const val DAILY_PLAN_MIN_TOUCH_TARGET_DP = 48

    data class Colors(
        val background: Color,
        val surface: Color,
        val surface2: Color,
        val line: Color,
        val text: Color,
        val muted: Color,
        val primary: Color,
        val secondary: Color,
        val gold: Color
    )

    val aLight = Colors(
        background = Color(0xFFEEF3F8),
        surface = Color(0xFFFFFFFF),
        surface2 = Color(0xFFF3F6FA),
        line = Color(0xFFDCE4EE),
        text = Color(0xFF0E1A2B),
        muted = Color(0xFF64748B),
        primary = Color(0xFF0E9F8E),
        secondary = Color(0xFF2F7BF0),
        gold = Color(0xFFB7892F)
    )

    val aDark = Colors(
        background = Color(0xFF060B14),
        surface = Color(0xFF0E1626),
        surface2 = Color(0xFF131D31),
        line = Color(0xFF1E2B44),
        text = Color(0xFFE8EEF8),
        muted = Color(0xFF8A9AB5),
        primary = Color(0xFF2DD4BF),
        secondary = Color(0xFF4C9AFF),
        gold = Color(0xFFE6C175)
    )

    // Canonical Penpot Emerald Sanctuary tokens. Aurora A remains a selectable legacy palette.
    val light = Colors(
        background = Color(0xFFF3F1E9),
        surface = Color(0xFFFFFFFF),
        surface2 = Color(0xFFF1EEE5),
        line = Color(0xFFD8D0BF),
        text = Color(0xFF1C2D25),
        muted = Color(0xFF637168),
        primary = Color(0xFF245443),
        secondary = Color(0xFF173C31),
        gold = Color(0xFF8A6B35)
    )

    val dark = Colors(
        background = Color(0xFF0A100E),
        surface = Color(0xFF16211C),
        surface2 = Color(0xFF1B2A23),
        line = Color(0xFF31483B),
        text = Color(0xFFF5F2E9),
        muted = Color(0xFF9AA99F),
        primary = Color(0xFF173C31),
        secondary = Color(0xFF10251F),
        gold = Color(0xFFB99A5B)
    )

    fun colors(isDark: Boolean): Colors = if (isDark) dark else light
    fun colorsA(isDark: Boolean): Colors = if (isDark) aDark else aLight

    fun paletteA(isDark: Boolean): Palette {
        val c = colorsA(isDark)
        return Palette(
            name = "Aurora A",
            background = c.background,
            surface = c.surface,
            accent = c.primary,
            text = c.text,
            muted = c.muted,
            glassGlow = 0.08f
        )
    }

    fun palette(isDark: Boolean): Palette {
        val c = colors(isDark)
        return Palette(
            name = "Emerald Sanctuary",
            background = c.background,
            surface = c.surface,
            // Penpot reserves gold for interactive accents; emerald remains the card/surface brand.
            accent = c.gold,
            text = c.text,
            muted = c.muted,
            glassGlow = 0.0f
        )
    }

    fun primaryGradient(isDark: Boolean): Brush {
        val c = colors(isDark)
        return Brush.linearGradient(listOf(c.primary, c.secondary))
    }

    fun screenGlow(isDark: Boolean): Brush {
        val c = colors(isDark)
        return Brush.linearGradient(listOf(c.background, c.surface, c.background))
    }

    fun Modifier.auroraBackground(isDark: Boolean, baseBackground: Color? = null): Modifier {
        val c = colors(isDark)
        // Legacy non-Emerald themes retain their radial atmosphere. Emerald Sanctuary
        // screens use emeraldSanctuaryBackground() and never enter this fallback.
        return background(baseBackground ?: c.background).drawBehind {
            drawRect(
                Brush.radialGradient(
                    colors = listOf(c.primary.copy(alpha = if (isDark) 0.28f else 0.16f), Color.Transparent),
                    center = Offset(0f, 0f),
                    radius = size.maxDimension * 0.92f
                )
            )
            drawRect(
                Brush.radialGradient(
                    colors = listOf(c.secondary.copy(alpha = if (isDark) 0.16f else 0.09f), Color.Transparent),
                    center = Offset(size.width, size.height),
                    radius = size.maxDimension * 0.82f
                )
            )
        }
    }
}
