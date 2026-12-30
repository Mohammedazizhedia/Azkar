package ai.bfb.azkar

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.graphics.Typeface
import androidx.compose.ui.graphics.toArgb
import ai.bfb.azkar.domain.widget.DashboardWidgetTheme
import ai.bfb.azkar.domain.settings.ThemeId
import kotlin.math.max

/**
 * Shared Android Canvas drawing primitives for widget templates.
 * The same background renderer is used by launcher widgets and the studio preview.
 */
internal object WidgetTemplateCanvasRenderer {
    private fun Palette.toCanvasColors(): AzkarVisualTokens.Colors = AzkarVisualTokens.Colors(
        background = background,
        surface = surface,
        surface2 = androidx.compose.ui.graphics.lerp(surface, background, 0.18f),
        line = muted.copy(alpha = 0.28f),
        text = text,
        muted = muted,
        primary = accent,
        secondary = secondary,
        gold = accent
    )


    fun renderBackground(
        theme: DashboardWidgetTheme,
        isDark: Boolean,
        widthPx: Int,
        heightPx: Int,
        opacity: Float = 1f,
        palette: Palette = AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, isDark)
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx.coerceAtLeast(1), heightPx.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val colors = palette.toCanvasColors()
        val bounds = RectF(0f, 0f, widthPx.toFloat(), heightPx.toFloat())
        val radius = minOf(widthPx, heightPx) * 0.12f
        val base = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.surface.copy(alpha = opacity).toArgb() }
        canvas.drawRoundRect(bounds, radius, radius, base)
        val gradient = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, widthPx.toFloat(), heightPx.toFloat(),
                colors.primary.copy(alpha = if (isDark) 0.28f else 0.16f).toArgb(),
                colors.secondary.copy(alpha = if (isDark) 0.20f else 0.12f).toArgb(),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(bounds, radius, radius, gradient)
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1f, widthPx * 0.003f)
            color = colors.line.copy(alpha = 0.9f).toArgb()
        }
        canvas.drawRoundRect(
            RectF(border.strokeWidth, border.strokeWidth, widthPx - border.strokeWidth, heightPx - border.strokeWidth),
            radius, radius, border
        )
        return bitmap
    }

    fun renderPreview(
        context: Context,
        template: WidgetTemplateSummary,
        theme: DashboardWidgetTheme,
        isDark: Boolean,
        widthPx: Int = 720,
        heightPx: Int = 360,
        palette: Palette = AzkarVisualTokens.paletteFor(ThemeId.OBSIDIAN_HALO, isDark)
    ): Bitmap {
        val bitmap = renderBackground(theme, isDark, widthPx, heightPx, palette = palette)
        val canvas = Canvas(bitmap)
        val colors = palette.toCanvasColors()
        val horizontalPadding = widthPx * 0.07f
        val contentWidth = widthPx - horizontalPadding * 2
        val types = template.elementTypes
        val slotHeight = (heightPx * 0.78f / max(1, types.size)).coerceAtLeast(30f)
        types.forEachIndexed { index, type ->
            val centerY = heightPx * 0.12f + slotHeight * (index + 0.5f)
            when (type) {
                "ring", "counter", "progress_bar" -> {
                    val radius = minOf(slotHeight * 0.42f, widthPx * 0.12f)
                    val center = android.graphics.PointF(widthPx / 2f, centerY)
                    val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = max(5f, radius * 0.16f)
                        color = colors.primary.copy(alpha = .20f).toArgb()
                    }
                    val progress = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeCap = Paint.Cap.ROUND
                        strokeWidth = track.strokeWidth
                        color = colors.primary.toArgb()
                    }
                    canvas.drawCircle(center.x, center.y, radius, track)
                    canvas.drawArc(center.x - radius, center.y - radius, center.x + radius, center.y + radius, -90f, 245f, false, progress)
                    drawCenteredText(canvas, "٣٣ / ١٠٠", centerY, contentWidth, max(20f, slotHeight * .26f), colors.text.toArgb(), AzkarFonts.readexTypeface(context), 600)
                }
                "streak_dots" -> {
                    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.primary.copy(alpha = .78f).toArgb() }
                    val gap = widthPx * .045f
                    val side = minOf(slotHeight * .32f, widthPx * .06f)
                    val total = 7 * side + 6 * gap
                    val start = (widthPx - total) / 2f
                    repeat(7) { day ->
                        val x = start + day * (side + gap)
                        canvas.drawRoundRect(x, centerY - side / 2, x + side, centerY + side / 2, side * .22f, side * .22f, dotPaint)
                    }
                }
                else -> {
                    val text = when (type) {
                        "time" -> "١٢:٤٥"
                        "date" -> "السبت • ٥ ديسمبر"
                        "hijri" -> "١٤٤٨ هـ"
                        "prayer_next" -> "الصلاة القادمة • العصر"
                        "prayer_row", "prayer_list" -> "الفجر     الظهر     العصر     المغرب     العشاء"
                        "prayer_accountability" -> "المحاسبة • جماعة ٣/٥ • في الوقت ٤/٥"
                        "dhikr_text" -> "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ"
                        "ayah" -> "وَاذْكُر رَّبَّكَ كَثِيرًا"
                        "qibla" -> "اتجاه القبلة"
                        "battery" -> "حالة البطارية"
                        "weather" -> "حالة الطقس"
                        "custom_text" -> "ذكر أو عبارة من اختيارك"
                        "countdown" -> "باقٍ على الصلاة"
                        else -> "أذكار • الصلاة • التقدّم"
                    }
                    val isAyah = type == "ayah"
                    val size = when (type) {
                        "time" -> slotHeight * .58f
                        "prayer_next" -> slotHeight * .42f
                        "ayah", "dhikr_text" -> slotHeight * .40f
                        else -> slotHeight * .32f
                    }
                    drawCenteredText(
                        canvas, text, centerY, contentWidth, size,
                        if (type == "time" || type == "prayer_next") colors.primary.toArgb() else colors.text.toArgb(),
                        if (isAyah) AzkarFonts.amiriQuranTypeface(context) else AzkarFonts.readexTypeface(context),
                        if (type == "time" || type == "prayer_next") 700 else 500
                    )
                }
            }
        }
        return bitmap
    }

    private fun drawCenteredText(
        canvas: Canvas,
        value: String,
        centerY: Float,
        width: Float,
        size: Float,
        color: Int,
        typeface: Typeface,
        weight: Int
    ) {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size.coerceAtLeast(12f)
            this.color = color
            this.typeface = Typeface.create(typeface, if (weight >= 600) Typeface.BOLD else Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val layout = StaticLayout.Builder.obtain(value, 0, value.length, paint, width.toInt().coerceAtLeast(1))
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setIncludePad(false)
            .setMaxLines(2)
            .build()
        canvas.save()
        canvas.translate((canvas.width - layout.width) / 2f, centerY - layout.height / 2f)
        layout.draw(canvas)
        canvas.restore()
    }
}
