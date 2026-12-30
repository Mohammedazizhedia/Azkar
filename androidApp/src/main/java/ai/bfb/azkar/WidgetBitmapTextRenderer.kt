package ai.bfb.azkar

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.TextUtils

/**
 * Renders bundled app typefaces into bounded bitmap text for Glance RemoteViews.
 * StaticLayout delegates Arabic shaping, joining, bidi and diacritic placement to Android's text engine.
 */
internal object WidgetBitmapTextRenderer {
    private const val MAX_LINES = 4
    private const val MAX_BITMAP_HEIGHT_PX = 640

    fun render(
        value: String,
        widthPx: Int,
        textSizePx: Int,
        color: Int,
        typeface: Typeface
    ): Bitmap {
        require(value.isNotBlank())
        val width = widthPx.coerceIn(48, 1600)
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            this.textSize = textSizePx.coerceIn(10, 192).toFloat()
            this.color = color
            this.typeface = typeface
            this.textAlign = Paint.Align.LEFT
        }
        val layout = StaticLayout.Builder.obtain(value, 0, value.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_RTL)
            .setIncludePad(true)
            .setMaxLines(MAX_LINES)
            .setEllipsize(TextUtils.TruncateAt.END)
            .build()
        val height = layout.height.coerceIn(1, MAX_BITMAP_HEIGHT_PX)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).apply {
            drawColor(android.graphics.Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR)
            layout.draw(this)
        }
        return bitmap
    }
}
