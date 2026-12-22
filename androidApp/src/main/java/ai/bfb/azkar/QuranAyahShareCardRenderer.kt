package ai.bfb.azkar

import android.content.Context
import android.content.Intent
import android.content.ClipData
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import ai.bfb.azkar.domain.quran.QuranAyahSharePayload
import ai.bfb.azkar.domain.quran.QuranAyahShareTemplate
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

/**
 * Creates a framed share card without rewriting or normalizing the Quran text.
 * A verified Mushaf font can be injected after its redistribution terms are confirmed.
 */
internal data class QuranAyahShareCardCustomization(
    val backgroundIndex: Int = 0,
    val fontScale: Float = 1f,
    val frameThickness: Float = 1f,
    val ornamentEnabled: Boolean = true
)

internal object QuranAyahShareCardRenderer {
    private const val MAX_CARD_HEIGHT = 4096

    private data class Style(
        val top: Int,
        val bottom: Int,
        val ink: Int,
        val accent: Int,
        val frame: Int
    )

    private fun style(template: QuranAyahShareTemplate, backgroundIndex: Int): Style {
        val base = when (template) {
        QuranAyahShareTemplate.MADINAH_CLASSIC ->
            Style(0xFFF7F4EC.toInt(), 0xFFE9E0CF.toInt(), 0xFF18332D.toInt(), 0xFF9B7B43.toInt(), 0xFFB79A63.toInt())
        QuranAyahShareTemplate.ORNATE_FRAME ->
            Style(0xFFFAF1DF.toInt(), 0xFFEAD8B7.toInt(), 0xFF3A2A1B.toInt(), 0xFF946B2D.toInt(), 0xFF9C7134.toInt())
        QuranAyahShareTemplate.MINIMAL_ELEGANT ->
            Style(0xFFF4F6F4.toInt(), 0xFFE7ECE9.toInt(), 0xFF1C302B.toInt(), 0xFF3E7162.toInt(), 0xFFB6C8C0.toInt())
        QuranAyahShareTemplate.NIGHT_SKY ->
            Style(0xFF14212D.toInt(), 0xFF202F40.toInt(), 0xFFF5F1E8.toInt(), 0xFFD4B779.toInt(), 0xFF8C9BAA.toInt())
        QuranAyahShareTemplate.WARM_PARCHMENT ->
            Style(0xFFF1E3C9.toInt(), 0xFFE4D1AE.toInt(), 0xFF392D20.toInt(), 0xFF8C6531.toInt(), 0xFFB28A55.toInt())
        QuranAyahShareTemplate.STORY_VERTICAL ->
            Style(0xFF102A27.toInt(), 0xFF24463E.toInt(), 0xFFF7F4EC.toInt(), 0xFFD6B779.toInt(), 0xFF9C875B.toInt())
        }
        return when (backgroundIndex.coerceIn(0, 3)) {
            1 -> Style(0xFF102A27.toInt(), 0xFF24463E.toInt(), 0xFFF7F4EC.toInt(), 0xFFD6B779.toInt(), 0xFF9C875B.toInt())
            2 -> Style(0xFF101A2A.toInt(), 0xFF26364A.toInt(), 0xFFF7F1E8.toInt(), 0xFFD8B56C.toInt(), 0xFF9AA9B8.toInt())
            3 -> Style(0xFFFFFFFF.toInt(), 0xFFF1F4F1.toInt(), 0xFF173A31.toInt(), 0xFF9B7B43.toInt(), 0xFFC6A45D.toInt())
            else -> base
        }
    }

    fun render(
        context: Context,
        payload: QuranAyahSharePayload,
        template: QuranAyahShareTemplate,
        customization: QuranAyahShareCardCustomization = QuranAyahShareCardCustomization()
    ): File = renderInternal(context, payload, template, null, customization)

    /** Multi-ayah composition preserves each canonical ayah string and labels its boundary. */
    fun render(
        context: Context,
        payloads: List<QuranAyahSharePayload>,
        template: QuranAyahShareTemplate,
        customization: QuranAyahShareCardCustomization = QuranAyahShareCardCustomization()
    ): File {
        require(payloads.isNotEmpty()) { "اختر آية واحدة على الأقل." }
        val ordered = payloads.distinctBy { it.surahNumber to it.ayahNumber }
            .sortedWith(compareBy<QuranAyahSharePayload> { it.surahNumber }.thenBy { it.ayahNumber })
        val first = ordered.first()
        val combinedText = ordered.joinToString("\n\n") { item ->
            "﴿${item.exactArabicText}﴾\n(سورة ${item.surahArabicName}: ${item.ayahNumber})"
        }
        val batch = first.copy(surahArabicName = "آيات مختارة", exactArabicText = combinedText, translation = null, tafsir = null)
        return renderInternal(context, batch, template, "${ordered.size} آيات مختارة", customization)
    }

    /** Large selections are split into one-ayah cards so translations and tafsir stay attributed per verse. */
    fun renderPages(
        context: Context,
        payloads: List<QuranAyahSharePayload>,
        template: QuranAyahShareTemplate,
        customization: QuranAyahShareCardCustomization = QuranAyahShareCardCustomization()
    ): List<File> {
        require(payloads.isNotEmpty()) { "اختر آية واحدة على الأقل." }
        val ordered = payloads.distinctBy { it.surahNumber to it.ayahNumber }
            .sortedWith(compareBy<QuranAyahSharePayload> { it.surahNumber }.thenBy { it.ayahNumber })
        require(ordered.size <= 30) { "يمكن إنشاء 30 بطاقة كحد أقصى في العملية الواحدة." }
        return ordered.map { render(context, it, template, customization) }
    }

    private fun renderInternal(context: Context, payload: QuranAyahSharePayload, template: QuranAyahShareTemplate, headerOverride: String?, customization: QuranAyahShareCardCustomization): File {
        val width = 1080
        val minimumHeight = when (template) {
            QuranAyahShareTemplate.MINIMAL_ELEGANT -> 720
            QuranAyahShareTemplate.STORY_VERTICAL -> 1080
            else -> 850
        }
        val colors = style(template, customization.backgroundIndex)
        val fontScale = customization.fontScale.coerceIn(0.75f, 1.4f)
        val frameThickness = customization.frameThickness.coerceIn(0.5f, 2f)
        val margin = 74f
        val headerY = margin + if (template == QuranAyahShareTemplate.STORY_VERTICAL) 150f else 118f

        val bodySize = when (template) {
            QuranAyahShareTemplate.MINIMAL_ELEGANT -> 46f
            QuranAyahShareTemplate.STORY_VERTICAL -> 58f
            else -> 52f
        } * fontScale
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.ink
            textSize = bodySize
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            // StaticLayout ALIGN_CENTER owns horizontal alignment; avoid applying
            // Paint.Align.CENTER a second time, which shifts RTL ayah text left.
        }
        val contentWidth = (width - margin * 2 - 100f).toInt()
        val displayVerseText = if (headerOverride == null) {
            if (payload.exactArabicText.isBlank()) "(سورة ${payload.surahArabicName}: ${payload.ayahNumber})"
            else "﴿${payload.exactArabicText}﴾\n(سورة ${payload.surahArabicName}: ${payload.ayahNumber})"
        } else payload.exactArabicText
        fun createVerseLayout(size: Float): StaticLayout {
            bodyPaint.textSize = size
            return StaticLayout.Builder.obtain(displayVerseText, 0, displayVerseText.length, bodyPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setIncludePad(true)
                .setLineSpacing(14f, 1.15f)
                .build()
        }
        var verseLayout = createVerseLayout(bodySize)

        val translationLayout = payload.translation?.let { translation ->
            val translationPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.ink
                textSize = 24f * fontScale
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            StaticLayout.Builder.obtain(translation.text, 0, translation.text.length, translationPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_LTR)
                .setIncludePad(true)
                .setLineSpacing(8f, 1.08f)
                .build()
        }

        val tafsirLayout = payload.tafsir?.let { tafsir ->
            val tafsirPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.ink
                textSize = 21f * fontScale
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            StaticLayout.Builder.obtain(tafsir.text, 0, tafsir.text.length, tafsirPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setIncludePad(true)
                .setLineSpacing(7f, 1.05f)
                .build()
        }
        val wordMeaningsLayout = payload.wordMeanings?.takeIf { it.isNotBlank() }?.let { meanings ->
            val meaningsPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.ink
                textSize = 20f * fontScale
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            StaticLayout.Builder.obtain(meanings, 0, meanings.length, meaningsPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setIncludePad(true)
                .setLineSpacing(7f, 1.05f)
                .build()
        }
        val sourcePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.accent
            textSize = 18f * fontScale
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        fun createMetadataLayout(value: String): StaticLayout =
            StaticLayout.Builder.obtain(value, 0, value.length, sourcePaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_RTL)
                .setIncludePad(true)
                .setLineSpacing(2f, 1f)
                .build()
        val translationMeta = payload.translation?.let { createMetadataLayout("${it.translatorOrPublisher} • ${it.edition}") }
        val tafsirMeta = payload.tafsir?.let { createMetadataLayout("${it.authorOrPublisher} • ${it.edition}") }
        val attributionText = buildString {
            append("مصدر النص: ").append(payload.quranTextSourceName).append(" • ").append(payload.quranTextSourceUrl)
            append("\nترخيص النص: ").append(payload.quranTextLicenseName).append(" • ").append(payload.quranTextLicenseUrl)
            payload.translation?.let {
                append("\nمصدر الترجمة: ").append(it.sourceUrl).append(" • ").append(it.licenseName).append(" • ").append(it.licenseUrl)
            }
            payload.tafsir?.let {
                append("\nمصدر التفسير: ").append(it.sourceUrl).append(" • ").append(it.licenseName).append(" • ").append(it.licenseUrl)
            }
            payload.wordMeaningsSource?.takeIf { it.isNotBlank() }?.let { append("\nمصدر معاني الكلمات: ").append(it) }
        }
        val attributionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.accent
            textSize = 17f * fontScale
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val attributionLayout = StaticLayout.Builder.obtain(attributionText, 0, attributionText.length, attributionPaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_LTR)
            .setIncludePad(true)
            .setLineSpacing(4f, 1f)
            .build()
        val supplementalHeight =
            (translationLayout?.height ?: 0) + (tafsirLayout?.height ?: 0) + (wordMeaningsLayout?.height ?: 0) +
                (translationMeta?.height ?: 0) + (tafsirMeta?.height ?: 0)
        val supplementalCount = listOfNotNull(translationLayout, tafsirLayout, wordMeaningsLayout).size
        val reservedFooter = attributionLayout.height + if (supplementalCount == 0) 95 else 155 + supplementalCount * 46
        val contentBottom = headerY + 120f + verseLayout.height + 72f +
            supplementalHeight + supplementalCount * 68f
        val requiredHeight = kotlin.math.ceil(contentBottom + 70f + attributionLayout.height + margin + 28f).toInt()
        require(requiredHeight <= MAX_CARD_HEIGHT) {
            "المحتوى أطول من مساحة بطاقة واحدة؛ أوقف إرفاق التفسير أو اختر آيات أقل."
        }
        val height = max(minimumHeight, requiredHeight)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), colors.top, colors.bottom, Shader.TileMode.CLAMP)
        })
        val frame = RectF(margin, margin, width - margin, height - margin)
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.frame
            style = Paint.Style.STROKE
            strokeWidth = (if (template == QuranAyahShareTemplate.ORNATE_FRAME) 8f else 4f) * frameThickness
        }
        val radius = if (template == QuranAyahShareTemplate.MINIMAL_ELEGANT) 22f else 34f
        canvas.drawRoundRect(frame, radius, radius, framePaint)
        if (template == QuranAyahShareTemplate.ORNATE_FRAME && customization.ornamentEnabled) {
            val inner = RectF(margin + 22f, margin + 22f, width - margin - 22f, height - margin - 22f)
            framePaint.strokeWidth = 2f * frameThickness
            canvas.drawRoundRect(inner, 24f, 24f, framePaint)
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.accent
            textSize = 42f * fontScale
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.ink
            textSize = 31f * fontScale
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(headerOverride ?: "سورة ${payload.surahArabicName}", width / 2f, headerY, titlePaint)
        canvas.drawText(if (headerOverride == null) "سورة رقم ${payload.surahNumber}  •  الآية ${payload.ayahNumber}" else "ترتيب الآيات محفوظ • نص المصحف كما ورد", width / 2f, headerY + 58f, metaPaint)
        val contentAreaTop = headerY + 120f
        val contentAreaBottom = height - margin - reservedFooter
        val availableBodyHeight = (contentAreaBottom - contentAreaTop).coerceAtLeast(180f)
        var resolvedBodySize = bodySize
        while (verseLayout.height + supplementalHeight + supplementalCount * 68f + 72f > availableBodyHeight && resolvedBodySize > 24f) {
            resolvedBodySize = (resolvedBodySize - 2f).coerceAtLeast(24f)
            verseLayout = createVerseLayout(resolvedBodySize)
        }
        val contentBlockHeight = verseLayout.height + supplementalHeight + supplementalCount * 68f + 72f
        val bodyTop = contentAreaTop + max(0f, (availableBodyHeight - contentBlockHeight) / 2f)
        canvas.save()
        canvas.translate((width - contentWidth) / 2f, bodyTop)
        verseLayout.draw(canvas)
        canvas.restore()

        var supplementalTop = bodyTop + verseLayout.height + 72f
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.accent; strokeWidth = 2f }
        translationLayout?.let { layout ->
            val top = minOf(height - margin - reservedFooter - layout.height - 54f, supplementalTop)
            canvas.drawLine(margin + 110f, top - 22f, width - margin - 110f, top - 22f, dividerPaint)
            canvas.save()
            canvas.translate((width - contentWidth) / 2f, top)
            layout.draw(canvas)
            canvas.restore()
            translationMeta?.let { meta ->
                canvas.save()
                canvas.translate((width - contentWidth) / 2f, top + layout.height + 10f)
                meta.draw(canvas)
                canvas.restore()
            }
            supplementalTop = top + layout.height + (translationMeta?.height ?: 0) + 44f
        }
        tafsirLayout?.let { layout ->
            val top = minOf(height - margin - reservedFooter - layout.height - 54f, supplementalTop)
            canvas.drawLine(margin + 110f, top - 22f, width - margin - 110f, top - 22f, dividerPaint)
            canvas.save()
            canvas.translate((width - contentWidth) / 2f, top)
            layout.draw(canvas)
            canvas.restore()
            tafsirMeta?.let { meta ->
                canvas.save()
                canvas.translate((width - contentWidth) / 2f, top + layout.height + 10f)
                meta.draw(canvas)
                canvas.restore()
            }
            supplementalTop = top + layout.height + (tafsirMeta?.height ?: 0) + 44f
        }
        wordMeaningsLayout?.let { layout ->
            val top = minOf(height - margin - reservedFooter - layout.height - 54f, supplementalTop)
            canvas.drawLine(margin + 110f, top - 22f, width - margin - 110f, top - 22f, dividerPaint)
            canvas.save()
            canvas.translate((width - contentWidth) / 2f, top)
            layout.draw(canvas)
            canvas.restore()
            canvas.drawText("معاني الكلمات", width / 2f, top + layout.height + 36f, sourcePaint)
        }
        canvas.save()
        canvas.translate((width - contentWidth) / 2f, height - margin - attributionLayout.height - 28f)
        attributionLayout.draw(canvas)
        canvas.restore()

        val directory = File(context.cacheDir, "quran-share").apply { mkdirs() }
        val output = File(directory, "ayah-${payload.surahNumber}-${payload.ayahNumber}-${template.name.lowercase()}.png")
        FileOutputStream(output).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        return output
    }

    fun share(context: Context, file: File, caption: String, chooserTitle: String = "مشاركة صورة الآية") =
        share(context, listOf(file), caption, chooserTitle)

    fun share(context: Context, files: List<File>, caption: String, chooserTitle: String = "مشاركة صور الآيات") {
        require(files.isNotEmpty())
        val uris = ArrayList(files.map { FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", it) })
        val send = if (uris.size == 1) Intent(Intent.ACTION_SEND) else Intent(Intent.ACTION_SEND_MULTIPLE)
        send.apply {
            type = "image/png"
            if (uris.size == 1) putExtra(Intent.EXTRA_STREAM, uris.first())
            else putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            putExtra(Intent.EXTRA_TEXT, caption)
            clipData = ClipData.newUri(context.contentResolver, "صور الآيات", uris.first()).apply {
                uris.drop(1).forEach { addItem(ClipData.Item(it)) }
            }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, chooserTitle))
    }
}
