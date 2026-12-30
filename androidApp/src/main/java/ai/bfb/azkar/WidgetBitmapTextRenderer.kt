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
import android.util.LruCache

/**
 * Renders bundled app typefaces into bounded bitmap text for Glance RemoteViews.
 * StaticLayout delegates Arabic shaping, joining, bidi and diacritic placement to Android's text engine.
 */
internal object WidgetBitmapTextRenderer {
    private const val MAX_LINES = 4
    private const val MAX_BITMAP_HEIGHT_PX = 384
    private const val MAX_BITMAP_WIDTH_PX = 1200
    private val bitmapCache = object : LruCache<String, Bitmap>(3 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun render(
        value: String,
        widthPx: Int,
        textSizePx: Int,
        color: Int,
        typeface: Typeface
    ): Bitmap {
        require(value.isNotBlank())
        val width = widthPx.coerceIn(48, MAX_BITMAP_WIDTH_PX)
        val size = textSizePx.coerceIn(10, 192)
        val cacheKey = "${typeface.hashCode()}|${width}|${size}|${color}|${value}"
        synchronized(bitmapCache) { bitmapCache.get(cacheKey) }?.let { return it }
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            this.textSize = size.toFloat()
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
        synchronized(bitmapCache) { bitmapCache.put(cacheKey, bitmap) }
        return bitmap
    }
}
