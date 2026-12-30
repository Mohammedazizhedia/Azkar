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
        palette: Palette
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
        palette: Palette
    ): Bitmap {
        val bitmap = renderBackground(theme, isDark, widthPx, heightPx, palette = palette)
        val canvas = Canvas(bitmap)
        val colors = palette.toCanvasColors()
        val horizontalPadding = widthPx * 0.07f
        val contentWidth = widthPx - horizontalPadding * 2
        template.canvasElements.forEach { element ->
            val left = widthPx * (element.x / 100f)
            val top = heightPx * (element.y / 100f)
            val regionWidth = widthPx * (element.width / 100f)
            val regionHeight = heightPx * (element.height / 100f)
            val centerX = left + regionWidth / 2f
            val centerY = top + regionHeight / 2f
            val sample = when (element.kind) {
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.CLOCK -> "١٢:٤٥"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.WEEKDAY -> "السبت"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.GREGORIAN_DATE -> "٥ ديسمبر"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.HIJRI_DATE -> "١٤٤٨ هـ"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.PRAYER_TIMES -> "الفجر • الظهر • العصر"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.NEXT_PRAYER -> "الصلاة القادمة • العصر"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.COUNTDOWN -> "باقٍ ٠٢:٣٠"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.DHIKR_STATIC -> "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.DHIKR_COUNTER -> "٣٣ / ١٠٠"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.QURAN_VERSE -> "وَاذْكُر رَّبَّكَ كَثِيرًا"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.QURAN_PROGRESS -> "ورد القرآن • ٣ / ٥"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.PRAYER_ACCOUNTABILITY -> "محاسبة الصلاة • ٣ / ٥"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.QIBLA -> "اتجاه القبلة"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.WEATHER -> "الطقس • ٢٤°"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.BATTERY -> "البطارية • ٨٥٪"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.FREE_TEXT -> element.text ?: "اكتب نصك"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.CALENDAR_MONTH -> "التقويم الهجري"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.DIVIDER -> "━━━━━━━━━━━━"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.SPACER -> ""
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.SELECTED_CONTENT -> "نص محفوظ"
                ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.DHIKR_ROTATING -> "ذكر متغير"
            }
            if (sample.isNotBlank()) {
                val isAyah = element.kind == ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.QURAN_VERSE
                val color = element.textColorArgb ?: if (element.kind == ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.CLOCK) {
                    colors.primary.toArgb()
                } else colors.text.toArgb()
                drawCenteredText(
                    canvas,
                    sample,
                    centerY,
                    regionWidth,
                    max(12f, element.fontSizeSp * 1.35f),
                    color,
                    if (isAyah) AzkarFonts.amiriQuranTypeface(context) else AzkarFonts.readexTypeface(context),
                    if (element.kind == ai.bfb.azkar.domain.widget.WidgetCanvasElementKind.CLOCK) 700 else 500,
                    centerX
                )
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
        weight: Int,
        centerX: Float = canvas.width / 2f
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
        canvas.translate(centerX - layout.width / 2f, centerY - layout.height / 2f)
        layout.draw(canvas)
        canvas.restore()
    }
}
