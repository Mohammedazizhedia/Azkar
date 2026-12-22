package ai.bfb.azkar.quranws

// Exact-head Build 19 validation trigger; no runtime behavior change.

import ai.bfb.azkar.data.quranws.QuranWsTajweedScheme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.view.View
import kotlin.math.max
import ws.quran.qvp.QvpPage
import ws.quran.qvp.QvpDecorationKind
import ws.quran.qvp.QvpWord
import ws.quran.qvp.QvpLayer
import ws.quran.qvp.Selector
import ws.quran.qvp.QvpPageView
import ws.quran.qvp.QvpZoomMode
import ws.quran.qvp.QvpTheme

/**
 * Hosts the Quran.ws native vector page renderer inside Compose.
 *
 * The caller owns page-byte loading, integrity verification and package lifecycle. This view
 * only owns the decoded native page handle and releases it when the input page changes or leaves
 * composition. Do not pass unverified network bytes to this composable.
 */
@Composable
fun QuranWsPageSurface(
    pageBytes: ByteArray,
    letterLayerBytes: ByteArray? = null,
    tajweedSchemeBytes: ByteArray? = null,
    tajweedEnabled: Boolean = false,
    paperColorArgb: Int = android.graphics.Color.WHITE,
    modifier: Modifier = Modifier,
    zoomStep: Int = 0,
    onWordTap: ((wordKey: String) -> Boolean)? = null,
    onWordLongPress: ((wordKey: String) -> Unit)? = null,
    highlightWordColorRgba: Int = 0xE1A3B8FF.toInt(),
    /** Exact QVP word identities to pre-highlight from verified word-meaning records. */
    highlightWordKeys: Set<String> = emptySet(),
    /** Exact source word strings keyed by the same QVP identity; mismatches are never highlighted. */
    highlightWordTextByKey: Map<String, String> = emptyMap(),
    selectedAyahs: Set<Pair<Int, Int>> = emptySet(),
    selectionColorRgba: Int = 0x1B6B4BFF.toInt(),
    ayahMarkColorRgba: Int = 0xFFD5B36AFF.toInt(),
    onPageSwipe: ((delta: Int) -> Unit)? = null,
    onEmptyPageTap: (() -> Unit)? = null,
    onVerticalSwipe: ((direction: Int) -> Unit)? = null,
    ayahMarker3dEnabled: Boolean = true,
    ayahMarker3dDepth: Float = 1f,
    surahNameCard3dEnabled: Boolean = true,
    surahNameCard3dDepth: Float = 1f,
    onSurahNameTap: (() -> Unit)? = null
) {
    val page = remember(pageBytes, letterLayerBytes) {
        runCatching {
            QvpPage(pageBytes).also { decoded ->
                if (letterLayerBytes != null) runCatching { decoded.attachLetters(letterLayerBytes) }
            }
        }.getOrNull()
    }
    if (page == null) {
        androidx.compose.material3.Text(
            text = "تعذر فك صفحة المصحف. أعد تحميل الصفحة أو أعد تثبيت حزمة الصفحات المعتمدة.",
            modifier = modifier
        )
        return
    }
    val tajweedScheme = remember(tajweedSchemeBytes) {
        tajweedSchemeBytes?.let { bytes ->
            runCatching { QuranWsTajweedScheme.parse(bytes) }.getOrNull()
        }
    }
    val tajweedStyleHandles = remember(page) { mutableStateOf(emptyList<Int>()) }
    val difficultWordStyleHandles = remember(page) { mutableStateOf(emptyList<Int>()) }
    val selectedAyahStyleHandles = remember(page) { mutableStateOf(emptyList<Int>()) }
    val viewRef = remember { mutableStateOf<QvpPageView?>(null) }
    val markerOverlayRef = remember { mutableStateOf<AyahMarker3dOverlay?>(null) }
    val surahNameOverlayRef = remember { mutableStateOf<SurahName3dOverlay?>(null) }
    val latestMarker3dEnabled = rememberUpdatedState(ayahMarker3dEnabled)
    val latestMarker3dDepth = rememberUpdatedState(ayahMarker3dDepth)
    val latestSurahNameCardEnabled = rememberUpdatedState(surahNameCard3dEnabled)
    val latestSurahNameCardDepth = rememberUpdatedState(surahNameCard3dDepth)
    val latestMarkerColor = rememberUpdatedState(ayahMarkColorRgba)
    val latestPaperColor = rememberUpdatedState(paperColorArgb)
    var appliedZoomStep by remember(page) { mutableIntStateOf(Int.MIN_VALUE) }
    val latestOnWordTap = rememberUpdatedState(onWordTap)
    val latestOnWordLongPress = rememberUpdatedState(onWordLongPress)
    val latestOnSurahNameTap = rememberUpdatedState(onSurahNameTap)
    val latestHighlightWordColor = rememberUpdatedState(highlightWordColorRgba)
    val latestDifficultWordKeys = rememberUpdatedState(highlightWordKeys)
    val latestDifficultWordTexts = rememberUpdatedState(highlightWordTextByKey)
    val latestSelectedAyahs = rememberUpdatedState(selectedAyahs)
    val latestSelectionColor = rememberUpdatedState(selectionColorRgba)
    val latestAyahMarkColor = rememberUpdatedState(ayahMarkColorRgba)
    val latestOnPageSwipe = rememberUpdatedState(onPageSwipe)
    val latestOnEmptyPageTap = rememberUpdatedState(onEmptyPageTap)
    val latestOnVerticalSwipe = rememberUpdatedState(onVerticalSwipe)

    AndroidView(
        modifier = modifier,
        factory = { context ->
            FrameLayout(context).apply {
                setBackgroundColor(paperColorArgb)
                runCatching {
                    QvpPageView(context).also { view ->
                        viewRef.value = view
                        view.paperColor = paperColorArgb
                        view.page = page
                        view.zoomMode = QvpZoomMode.CONTINUOUS
                        view.onWordTap = { word, _ ->
                            latestOnWordTap.value?.invoke(word.wordKey)
                        }
                        view.onDecorationTap = { decoration, _ ->
                            if (decoration.decoration == QvpDecorationKind.SURAH_NAME) latestOnSurahNameTap.value?.invoke()
                        }
                        view.onSelectionChanged = { selectedWordIndices ->
                            if (selectedWordIndices.isNotEmpty()) {
                                // A long press may select one word or a whole verse range.
                                // Resolve the first selected word back to its ayah in both cases.
                                page.words.getOrNull(selectedWordIndices.first())?.wordKey?.let { wordKey ->
                                    latestOnWordLongPress.value?.invoke(wordKey)
                                }
                            }
                        }
                        view.onSwipe = { delta -> latestOnPageSwipe.value?.invoke(delta) }
                        view.onEmptyTap = { latestOnEmptyPageTap.value?.invoke() }
                        var touchStartX = 0f
                        var touchStartY = 0f
                        view.setOnTouchListener { _, event ->
                            markerOverlayRef.value?.invalidate()
                            surahNameOverlayRef.value?.invalidate()
                            when (event.actionMasked) {
                                android.view.MotionEvent.ACTION_DOWN -> {
                                    touchStartX = event.x
                                    touchStartY = event.y
                                }
                                android.view.MotionEvent.ACTION_UP -> {
                                    val deltaX = event.x - touchStartX
                                    val deltaY = event.y - touchStartY
                                    if (kotlin.math.abs(deltaY) >= 72f && kotlin.math.abs(deltaY) > kotlin.math.abs(deltaX) * 1.2f) {
                                        latestOnVerticalSwipe.value?.invoke(if (deltaY < 0f) -1 else 1)
                                    }
                                }
                            }
                            false
                        }
                        addView(view, FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        ))
                        markerOverlayRef.value = AyahMarker3dOverlay(context, page, view, ayahMarkColorRgba, paperColorArgb, ayahMarker3dEnabled, ayahMarker3dDepth)
                        addView(markerOverlayRef.value, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
                        surahNameOverlayRef.value = SurahName3dOverlay(context, page, view, surahNameCard3dEnabled, surahNameCard3dDepth)
                        addView(surahNameOverlayRef.value, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
                        view.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                            markerOverlayRef.value?.invalidate()
                            surahNameOverlayRef.value?.invalidate()
                        }
                        // The media-player dock animates the available page height. Explicitly
                        // request a fresh native QVP layout whenever the AndroidView viewport
                        // changes so its page matrix and ayah-marker overlay follow that height.
                        addOnLayoutChangeListener { _, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
                            if ((right - left) != (oldRight - oldLeft) || (bottom - top) != (oldBottom - oldTop)) {
                                view.requestLayout()
                                view.postInvalidateOnAnimation()
                                markerOverlayRef.value?.invalidate()
                                surahNameOverlayRef.value?.invalidate()
                            }
                        }
                        // QVP may receive its page before AndroidView is attached.
                        view.post {
                            view.requestLayout()
                            if (view.zoomSteps.isNotEmpty()) {
                                view.zoomToStep(zoomStep.coerceIn(0, view.zoomSteps.lastIndex))
                                appliedZoomStep = zoomStep
                            }
                            view.invalidate()
                            markerOverlayRef.value?.invalidate()
                            surahNameOverlayRef.value?.invalidate()
                        }
                    }
                }.onFailure {
                    markerOverlayRef.value = null
            viewRef.value = null
                    addView(TextView(context).apply {
                        text = "تعذر تشغيل عارض صفحة المصحف. أعد تحميل الصفحة."
                        textSize = 16f
                        gravity = android.view.Gravity.CENTER
                        setTextColor(android.graphics.Color.DKGRAY)
                        setPadding(24, 24, 24, 24)
                    }, FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    ))
                }
            }
        },
        update = { container ->
            container.setBackgroundColor(paperColorArgb)
            viewRef.value?.let { view ->
                runCatching {
                    if (view.paperColor != paperColorArgb) view.paperColor = paperColorArgb
                    if (view.page !== page) view.page = page
                    if (view.zoomMode != QvpZoomMode.CONTINUOUS) view.zoomMode = QvpZoomMode.CONTINUOUS
                    view.requestLayout()
                    if (appliedZoomStep != zoomStep) {
                        view.post {
                            if (view.zoomSteps.isNotEmpty()) {
                                view.zoomToStep(zoomStep.coerceIn(0, view.zoomSteps.lastIndex))
                                appliedZoomStep = zoomStep
                            }
                        }
                    }
                    view.postInvalidateOnAnimation()
                    markerOverlayRef.value?.updatePage(page)
                    markerOverlayRef.value?.updateStyle(latestMarkerColor.value, latestPaperColor.value, latestMarker3dEnabled.value, latestMarker3dDepth.value)
                    markerOverlayRef.value?.invalidate()
                    surahNameOverlayRef.value?.updateStyle(latestSurahNameCardEnabled.value, latestSurahNameCardDepth.value)
                    surahNameOverlayRef.value?.updatePage(page)
                    surahNameOverlayRef.value?.invalidate()
                    view.onWordTap = { word, _ ->
                        latestOnWordTap.value?.invoke(word.wordKey)
                    }
                    view.onDecorationTap = { decoration, _ ->
                        if (decoration.decoration == QvpDecorationKind.SURAH_NAME) latestOnSurahNameTap.value?.invoke()
                    }
                    view.onSelectionChanged = { selectedWordIndices ->
                        if (selectedWordIndices.isNotEmpty()) {
                                // A long press may select one word or a whole verse range.
                                // Resolve the first selected word back to its ayah in both cases.
                                page.words.getOrNull(selectedWordIndices.first())?.wordKey?.let { wordKey ->
                                    latestOnWordLongPress.value?.invoke(wordKey)
                                }
                            }
                    }
                    view.onSwipe = { delta -> latestOnPageSwipe.value?.invoke(delta) }
                    view.onEmptyTap = { latestOnEmptyPageTap.value?.invoke() }
                }.onFailure {
                    viewRef.value = null
                    container.removeAllViews()
                    container.addView(TextView(container.context).apply {
                        text = "تعذر تشغيل عارض صفحة المصحف. أعد تحميل الصفحة."
                        textSize = 16f
                        gravity = android.view.Gravity.CENTER
                        setTextColor(android.graphics.Color.DKGRAY)
                        setPadding(24, 24, 24, 24)
                    }, FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    ))
                }
            }
        }
    )

    LaunchedEffect(page, ayahMarkColorRgba, paperColorArgb, ayahMarker3dEnabled, ayahMarker3dDepth) {
        page.theme(QvpTheme(ayahMark = latestAyahMarkColor.value, numeral = latestAyahMarkColor.value))
        viewRef.value?.postInvalidateOnAnimation()
        markerOverlayRef.value?.updateStyle(ayahMarkColorRgba, paperColorArgb, ayahMarker3dEnabled, ayahMarker3dDepth)
        markerOverlayRef.value?.invalidate()
    }

    LaunchedEffect(page, tajweedScheme, tajweedEnabled) {
        tajweedStyleHandles.value.forEach { handle ->
            runCatching { page.removeStyle(handle) }
        }
        tajweedStyleHandles.value = if (tajweedEnabled && tajweedScheme != null && page.hasLetters()) {
            runCatching { tajweedScheme.applyTo(page) }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        viewRef.value?.postInvalidateOnAnimation()
    }

    LaunchedEffect(page, highlightWordKeys, highlightWordTextByKey, highlightWordColorRgba) {
        difficultWordStyleHandles.value.forEach { handle ->
            runCatching { page.removeStyle(handle) }
        }
        val exactKeys = exactQvpWordKeys(page.words, latestDifficultWordTexts.value)
            .intersect(latestDifficultWordKeys.value)
        val handles = page.words.asSequence()
            .filter { it.wordKey in exactKeys }
            .mapNotNull { word ->
                runCatching {
                    page.style(
                        Selector.word(word.index),
                        latestHighlightWordColor.value,
                        transitionMs = 260,
                        layer = QvpLayer.THEME
                    ).takeIf { it != 0 }
                }.getOrNull()
            }
            .toList()
        difficultWordStyleHandles.value = handles
        viewRef.value?.postInvalidateOnAnimation()
    }

    LaunchedEffect(page, selectedAyahs, selectionColorRgba) {
        selectedAyahStyleHandles.value.forEach { handle ->
            runCatching { page.removeStyle(handle) }
        }
        val handles = latestSelectedAyahs.value.mapNotNull { (surah, ayah) ->
            runCatching {
                page.style(
                    Selector.ayah(surah, ayah),
                    latestSelectionColor.value,
                    transitionMs = 0,
                    layer = QvpLayer.SELECTION
                ).takeIf { it != 0 }
            }.getOrNull()
        }
        selectedAyahStyleHandles.value = handles
        viewRef.value?.postInvalidateOnAnimation()
    }

    DisposableEffect(page) {
        onDispose {
            viewRef.value?.let { view ->
                if (view.page === page) view.page = null
            }
            page.close()
            viewRef.value = null
        }
    }
}


/**
 * Raised cards are anchored to QVP's actual SURAH_NAME decoration bounds. The same per-line
 * matrix as the native renderer maps those page-space bounds through fit, pan, pinch and reflow.
 * The fill stays translucent so the publisher-printed Arabic name remains the only name shown.
 */
private class SurahName3dOverlay(
    context: android.content.Context,
    private var page: QvpPage,
    private val pageView: QvpPageView,
    enabled: Boolean,
    depth: Float
) : View(context) {
    private var isEnabled = enabled
    private var extrusion = depth.coerceIn(0.5f, 1.8f)
    private val matrix = android.graphics.Matrix()
    private val bounds = RectF()
    private val card = RectF()
    private val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.argb(78, 20, 35, 28) }
    private val face = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.argb(28, 255, 250, 232) }
    private val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.6f; color = android.graphics.Color.rgb(198, 157, 76) }
    private val highlight = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 0.65f; color = android.graphics.Color.argb(190, 255, 255, 244) }

    init { isClickable = false; isFocusable = false; setWillNotDraw(false) }

    fun updatePage(value: QvpPage) { page = value; invalidate() }
    fun updateStyle(enabled: Boolean, depth: Float) {
        isEnabled = enabled
        extrusion = depth.coerceIn(0.5f, 1.8f)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!isEnabled || !page.isOpen) return
        page.decorations.asSequence()
            .filter { it.decoration == QvpDecorationKind.SURAH_NAME && it.line >= 0 }
            .forEach { decoration ->
                val lineMatrix = runCatching { pageView.lineMatrix(decoration.line, matrix) }.getOrNull() ?: return@forEach
                bounds.set(decoration.x0, decoration.y0, decoration.x1, decoration.y1)
                lineMatrix.mapRect(bounds)
                if (bounds.width() <= 1f || bounds.height() <= 1f) return@forEach
                val padX = (bounds.width() * 0.12f).coerceIn(5f, 15f)
                val padY = (bounds.height() * 0.24f).coerceIn(3f, 9f)
                card.set(bounds.left - padX, bounds.top - padY, bounds.right + padX, bounds.bottom + padY)
                val radius = (card.height * 0.24f).coerceIn(5f, 12f)
                val depth = (1.1f * extrusion).coerceIn(0.6f, 2.2f)
                canvas.drawRoundRect(RectF(card).apply { offset(depth, depth * 1.35f) }, radius, radius, shadow)
                canvas.drawRoundRect(card, radius, radius, face)
                canvas.drawRoundRect(card, radius, radius, rim)
                val inner = RectF(card).apply { inset(2f, 2f) }
                canvas.drawRoundRect(inner, (radius - 1f).coerceAtLeast(2f), (radius - 1f).coerceAtLeast(2f), highlight)
            }
    }
}

/**
 * Optional raised ayah-number medallions. Positions come from QVP's canonical ayah-mark
 * geometry and the live line matrix, so pan/zoom/reflow never guesses page coordinates.
 */
private class AyahMarker3dOverlay(
    context: android.content.Context,
    private var page: QvpPage,
    private val pageView: QvpPageView,
    rgba: Int,
    paperColor: Int,
    enabled: Boolean,
    depth: Float
) : View(context) {
    private var markerRgba = rgba
    private var paper = paperColor
    private var isEnabled = enabled
    private var extrusion = depth.coerceIn(0.5f, 1.8f)
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paperPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.argb(105, 0, 0, 0) }
    private val border = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.25f }
    private val number = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("serif", Typeface.BOLD)
    }
    private val point = FloatArray(2)

    init {
        isClickable = false
        isFocusable = false
        setWillNotDraw(false)
    }

    fun updatePage(value: QvpPage) {
        page = value
        invalidate()
    }

    fun updateStyle(rgba: Int, paperColor: Int, enabled: Boolean, depth: Float) {
        markerRgba = rgba
        paper = paperColor
        isEnabled = enabled
        extrusion = depth.coerceIn(0.5f, 1.8f)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!isEnabled || !page.isOpen) return
        val marks = runCatching { page.ayahMarks() }.getOrDefault(emptyList())
        marks.forEach { mark ->
            val matrix = runCatching { pageView.lineMatrix(mark.line) }.getOrNull() ?: return@forEach
            point[0] = mark.cx
            point[1] = mark.cy
            matrix.mapPoints(point)
            val radius = max(7f, matrix.mapRadius(mark.r))
            val coverRadius = radius * 1.22f
            paperPaint.color = paper
            canvas.drawCircle(point[0], point[1], coverRadius, paperPaint)
            val offset = max(1f, radius * 0.13f * extrusion)
            canvas.drawCircle(point[0] + offset, point[1] + offset, radius * 1.02f, shadow)
            val color = ((markerRgba ushr 8) or ((markerRgba and 0xFF) shl 24))
            val red = android.graphics.Color.red(color)
            val green = android.graphics.Color.green(color)
            val blue = android.graphics.Color.blue(color)
            val light = android.graphics.Color.rgb(
                (red + (255 - red) * 0.30f).toInt(),
                (green + (255 - green) * 0.30f).toInt(),
                (blue + (255 - blue) * 0.30f).toInt()
            )
            val dark = android.graphics.Color.rgb((red * 0.58f).toInt(), (green * 0.58f).toInt(), (blue * 0.58f).toInt())
            fill.shader = LinearGradient(point[0] - radius, point[1] - radius, point[0] + radius, point[1] + radius, light, dark, Shader.TileMode.CLAMP)
            canvas.drawCircle(point[0], point[1], radius, fill)
            fill.shader = null
            border.color = android.graphics.Color.argb(220, 255, 255, 255)
            canvas.drawCircle(point[0], point[1], radius * 0.88f, border)
            val digits = mark.ayah.toString().map { ch -> if (ch in '0'..'9') "٠١٢٣٤٥٦٧٨٩"[ch - '0'] else ch }.joinToString("")
            number.color = if ((red * 299 + green * 587 + blue * 114) / 1000 > 150) android.graphics.Color.rgb(20, 48, 40) else android.graphics.Color.WHITE
            number.textSize = radius * 1.02f
            val baseline = point[1] - (number.ascent() + number.descent()) / 2f
            canvas.drawText(digits, point[0], baseline, number)
        }
    }
}

/** A meaning span is eligible only when its exact word text matches the same QVP word identity. */
internal fun exactQvpWordKeys(
    pageWords: List<QvpWord>,
    expectedTextByKey: Map<String, String>
): Set<String> = pageWords.asSequence()
    .filter { word -> expectedTextByKey[word.wordKey] == word.text }
    .map { it.wordKey }
    .toSet()
