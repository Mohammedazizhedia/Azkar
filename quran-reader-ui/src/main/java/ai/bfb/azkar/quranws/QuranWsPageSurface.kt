package ai.bfb.azkar.quranws

import ai.bfb.azkar.data.quranws.QuranWsTajweedScheme
import ai.bfb.azkar.domain.quran.quranWordTextEquivalent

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
import android.graphics.RectF
import android.graphics.Paint
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.view.View
import android.view.ScaleGestureDetector
import kotlin.math.max
import ws.quran.qvp.QvpPage
import ws.quran.qvp.QvpWord
import ws.quran.qvp.QvpLayer
import ws.quran.qvp.Selector
import ws.quran.qvp.QvpPageView
import ws.quran.qvp.QvpZoomMode
import ws.quran.qvp.QvpTheme
import ws.quran.qvp.QvpOrnaments
import ws.quran.qvp.QvpDressSpec
import ws.quran.qvp.QvpOrnamentRef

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
    wordSidecarBytes: ByteArray? = null,
    tajweedSchemeBytes: ByteArray? = null,
    tajweedEnabled: Boolean = false,
    paperColorArgb: Int = android.graphics.Color.WHITE,
    modifier: Modifier = Modifier,
    zoomStep: Int = 0,
    /** 0 = original print fit; 1/2 = expanded/focus presentation using QVP magnification. */
    presentationStage: Int = 0,
    /** Open printed line leading to use the available viewport height without stretching glyphs. */
    fillHeight: Boolean = false,
    onWordTap: ((wordKey: String) -> Boolean)? = null,
    onWordLongPress: ((wordKey: String) -> Unit)? = null,
    highlightWordColorRgba: Int = 0xE1A3B8FF.toInt(),
    /** Exact QVP word identities to pre-highlight from verified word-meaning records. */
    highlightWordKeys: Set<String> = emptySet(),
    /** Verified source words keyed by the same QVP identity; only optional Arabic marks are normalized. */
    highlightWordTextByKey: Map<String, String> = emptyMap(),
    selectedAyahs: Set<Pair<Int, Int>> = emptySet(),
    selectionColorRgba: Int = 0x1B6B4BFF.toInt(),
    ayahMarkColorRgba: Int = 0xFFD5B36AFF.toInt(),
    onPageSwipe: ((delta: Int) -> Unit)? = null,
    onEmptyPageTap: (() -> Unit)? = null,
    onVerticalSwipe: ((direction: Int) -> Unit)? = null,
    /** Called at the fitted printed page: +1 advances a presentation stage, -1 returns one stage. */
    onPresentationPinchAtFit: ((direction: Int) -> Boolean)? = null,
    ayahMarker3dEnabled: Boolean = true,
    ayahMarker3dDepth: Float = 1f,
    surahFramesEnabled: Boolean = true,
    surahHeader3dEnabled: Boolean = true,
    ornamentsBytes: ByteArray? = null,
    ornamentsEnabled: Boolean = true,
    ornamentStyle: String = "mushaf-hafs-madinah-kabir",
    ornamentAyahMarksEnabled: Boolean = true,
    ornamentSurahHeaderEnabled: Boolean = true,
    ornamentPageFrameEnabled: Boolean = true
) {
    val decodedPage = remember(
        pageBytes, letterLayerBytes, wordSidecarBytes, ornamentsBytes, ornamentsEnabled, ornamentStyle,
        ornamentAyahMarksEnabled, ornamentSurahHeaderEnabled, ornamentPageFrameEnabled
    ) {
        runCatching {
            val decoded = QvpPage(pageBytes)
            try {
                // The QVP words sidecar supplies rasm_uthmani/qpc text forms used by
                // word highlighting and text lookup. Attach it before the letter layer.
                if (wordSidecarBytes != null) {
                    val attachedWords = decoded.attachWords(wordSidecarBytes)
                    check(attachedWords > 0) {
                        "Mushaf word sidecar could not be attached."
                    }
                }
                if (letterLayerBytes != null) {
                    check(decoded.attachLetters(letterLayerBytes)) {
                        "Mushaf letter layer could not be attached."
                    }
                }
                val ornamentsApplied = if (ornamentsEnabled && ornamentsBytes != null) {
                    runCatching {
                        QvpOrnaments(ornamentsBytes).use { set ->
                            decoded.dress(
                                set,
                                QvpDressSpec(
                                    style = ornamentStyle,
                                    ayahMark = if (ornamentAyahMarksEnabled) null else QvpOrnamentRef.None,
                                    surahHeader = if (ornamentSurahHeaderEnabled) null else QvpOrnamentRef.None,
                                    pageFrame = if (ornamentPageFrameEnabled) null else QvpOrnamentRef.None
                                )
                            ) != null
                        }
                    }.getOrDefault(false)
                } else false
                decoded to ornamentsApplied
            } catch (failure: Throwable) {
                decoded.close()
                throw failure
            }
        }.getOrNull()
    }
    val page = decodedPage?.first
    val ornamentsApplied = decodedPage?.second == true
    // Never suppress QVP's original surah frames unless the optional QVO dress succeeded.
    val showNativeSurahFrames = surahFramesEnabled &&
        !(ornamentsApplied && ornamentSurahHeaderEnabled)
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
    val wordAccessibilityRef = remember { mutableStateOf<QuranWsWordAccessibility?>(null) }
    val markerOverlayRef = remember { mutableStateOf<AyahMarker3dOverlay?>(null) }
    val latestMarker3dEnabled = rememberUpdatedState(ayahMarker3dEnabled)
    val latestMarker3dDepth = rememberUpdatedState(ayahMarker3dDepth)
    val latestSurahFramesEnabled = rememberUpdatedState(showNativeSurahFrames)
    val latestSurahHeader3dEnabled = rememberUpdatedState(surahHeader3dEnabled)
    val latestMarkerColor = rememberUpdatedState(ayahMarkColorRgba)
    val latestPaperColor = rememberUpdatedState(paperColorArgb)
    var appliedZoomStep by remember(page) { mutableIntStateOf(Int.MIN_VALUE) }
    // Keep one predictable zoom policy in every presentation stage. QVP's STEPPED
    // mode uses the page's shipped zoom table and reflows rows without inventing levels.
    // Focus/expanded stages gain viewport space by removing reader chrome, not by
    // silently replacing the user's saved zoom step with a fixed magnification.
    val requestedZoomMode = QvpZoomMode.STEPPED
    // Expanded and Focus are real readable-size stages: each raises the minimum QVP reflow step.
    // A manually selected larger zoom remains in force when it exceeds the presentation floor.
    val requestedZoomStep = quranPresentationZoomStep(presentationStage, zoomStep)
    val latestRequestedZoomMode = rememberUpdatedState(requestedZoomMode)
    val latestRequestedZoomStep = rememberUpdatedState(requestedZoomStep)
    val latestOnWordTap = rememberUpdatedState(onWordTap)
    val latestOnWordLongPress = rememberUpdatedState(onWordLongPress)
    val latestHighlightWordColor = rememberUpdatedState(highlightWordColorRgba)
    val latestDifficultWordKeys = rememberUpdatedState(highlightWordKeys)
    val latestDifficultWordTexts = rememberUpdatedState(highlightWordTextByKey)
    val latestSelectedAyahs = rememberUpdatedState(selectedAyahs)
    val latestSelectionColor = rememberUpdatedState(selectionColorRgba)
    val latestAyahMarkColor = rememberUpdatedState(ayahMarkColorRgba)
    val latestOnPageSwipe = rememberUpdatedState(onPageSwipe)
    val latestOnEmptyPageTap = rememberUpdatedState(onEmptyPageTap)
    val latestOnVerticalSwipe = rememberUpdatedState(onVerticalSwipe)
    val latestOnPresentationPinchAtFit = rememberUpdatedState(onPresentationPinchAtFit)

    AndroidView(
        modifier = modifier,
        factory = { context ->
            FrameLayout(context).apply {
                setBackgroundColor(paperColorArgb)
                runCatching {
                    QvpPageView(context).also { view ->
                        wordAccessibilityRef.value = QuranWsWordAccessibility(this@apply, view)
                        viewRef.value = view
                        view.paperColor = paperColorArgb
                        view.surahFrames = showNativeSurahFrames
                        view.page = page
                        view.zoomMode = requestedZoomMode
                        view.fillHeight = fillHeight
                        view.onWordTap = { word, _ ->
                            latestOnWordTap.value?.invoke(word.wordKey)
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
                        var touchHadMultiplePointers = false
                        var presentationPinchAtStageBase = false
                        var presentationPinchHandled = false
                        val presentationScaleDetector = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                            override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
                                val availableSteps = view.zoomSteps.size
                                val selectedStep = requestedZoomStep.coerceIn(0, availableSteps)
                                val stageBaseStep = presentationStage.coerceIn(0, availableSteps)
                                presentationPinchAtStageBase = selectedStep == stageBaseStep &&
                                    view.zoom.step == selectedStep
                                presentationPinchHandled = false
                                return true
                            }

                            override fun onScale(detector: ScaleGestureDetector): Boolean {
                                if (!presentationPinchHandled && presentationPinchAtStageBase) {
                                    // Pinch outward to expand the presentation; pinch inward to return.
                                    val direction = when {
                                        detector.scaleFactor > 1.005f -> 1
                                        detector.scaleFactor < 0.995f -> -1
                                        else -> 0
                                    }
                                    if (direction != 0) {
                                        presentationPinchHandled = true
                                        if (latestOnPresentationPinchAtFit.value?.invoke(direction) == true) {
                                            // Stop QVP's own pinch only for the stage-switch gesture.
                                            // Normal zoom/reflow and all one-finger interactions remain intact.
                                            view.zoomEnabled = false
                                        }
                                    }
                                }
                                return true
                            }

                            override fun onScaleEnd(detector: ScaleGestureDetector) {
                                view.zoomEnabled = true
                                presentationPinchAtStageBase = false
                                presentationPinchHandled = false
                            }
                        })
                        view.setOnTouchListener { _, event ->
                            if (event.actionMasked == android.view.MotionEvent.ACTION_POINTER_DOWN) {
                                touchHadMultiplePointers = true
                            }
                            presentationScaleDetector.onTouchEvent(event)
                            markerOverlayRef.value?.invalidate()
                            wordAccessibilityRef.value?.refresh()
                            when (event.actionMasked) {
                                android.view.MotionEvent.ACTION_DOWN -> {
                                    touchStartX = event.x
                                    touchStartY = event.y
                                    touchHadMultiplePointers = false
                                }
                                android.view.MotionEvent.ACTION_UP -> {
                                    if (!touchHadMultiplePointers) {
                                        val deltaX = event.x - touchStartX
                                        val deltaY = event.y - touchStartY
                                        if (kotlin.math.abs(deltaY) >= 72f && kotlin.math.abs(deltaY) > kotlin.math.abs(deltaX) * 1.2f) {
                                            latestOnVerticalSwipe.value?.invoke(if (deltaY < 0f) -1 else 1)
                                        }
                                        // QVP correctly pans a magnified printed page on horizontal drags.
                                        // Reserve a narrow edge gesture for page turns so reading navigation
                                        // remains available without sacrificing horizontal pan in the page body.
                                        val edgeWidth = 28f * resources.displayMetrics.density
                                        val startedAtEdge = touchStartX <= edgeWidth || touchStartX >= width - edgeWidth
                                        if (view.zoomMode == QvpZoomMode.MAGNIFY &&
                                            startedAtEdge &&
                                            kotlin.math.abs(deltaX) >= 72f &&
                                            kotlin.math.abs(deltaX) > kotlin.math.abs(deltaY) * 1.2f
                                        ) {
                                            latestOnPageSwipe.value?.invoke(if (deltaX > 0f) 1 else -1)
                                        }
                                    }
                                    touchHadMultiplePointers = false
                                    view.zoomEnabled = true
                                }
                                android.view.MotionEvent.ACTION_CANCEL -> {
                                    touchHadMultiplePointers = false
                                    view.zoomEnabled = true
                                }
                            }
                            false
                        }
                        addView(view, FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        ))
                        markerOverlayRef.value = AyahMarker3dOverlay(context, page, view, ayahMarkColorRgba, paperColorArgb, ayahMarker3dEnabled, ayahMarker3dDepth, surahHeader3dEnabled)
                        addView(markerOverlayRef.value, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
                        view.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> markerOverlayRef.value?.invalidate() }
                        // The media-player dock animates the available page height. Explicitly
                        // request a fresh native QVP layout whenever the AndroidView viewport
                        // changes so its page matrix and ayah-marker overlay follow that height.
                        addOnLayoutChangeListener { _, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
                            if ((right - left) != (oldRight - oldLeft) || (bottom - top) != (oldBottom - oldTop)) {
                                view.requestLayout()
                                view.postInvalidateOnAnimation()
                                markerOverlayRef.value?.invalidate()
                                wordAccessibilityRef.value?.refresh()
                            }
                        }
                        // QVP may receive its page before AndroidView is attached.
                        view.post {
                            view.requestLayout()
                            if (view.page === page &&
                                view.zoomMode == latestRequestedZoomMode.value &&
                                requestedZoomStep == latestRequestedZoomStep.value
                            ) {
                                if (latestRequestedZoomMode.value == QvpZoomMode.MAGNIFY) {
                                    // MAGNIFY scales the printed page as-is. zoomToStep would
                                    // switch QVP to STEPPED and reflow the printed rows.
                                    appliedZoomStep = latestRequestedZoomStep.value
                                } else if (view.zoomSteps.isNotEmpty()) {
                                    val targetStep = latestRequestedZoomStep.value.coerceIn(0, view.zoomSteps.size)
                                    view.zoomToStep(targetStep)
                                    wordAccessibilityRef.value?.refresh()
                                    appliedZoomStep = targetStep
                                }
                            }
                            view.invalidate()
                            markerOverlayRef.value?.invalidate()
                            wordAccessibilityRef.value?.refresh()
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
                    if (view.surahFrames != latestSurahFramesEnabled.value) view.surahFrames = latestSurahFramesEnabled.value
                    if (view.page !== page) {
                        view.page = page
                        appliedZoomStep = Int.MIN_VALUE
                    }
                    if (view.zoomMode != requestedZoomMode) {
                        view.zoomMode = requestedZoomMode
                        appliedZoomStep = Int.MIN_VALUE
                    }
                    if (view.fillHeight != fillHeight) {
                        view.fillHeight = fillHeight
                        view.relayout()
                        view.resetView()
                        appliedZoomStep = Int.MIN_VALUE
                    }
                    view.requestLayout()
                    wordAccessibilityRef.value?.refresh()
                    if (appliedZoomStep != requestedZoomStep) {
                        view.post {
                            if (view.page === page &&
                                view.zoomMode == latestRequestedZoomMode.value &&
                                requestedZoomStep == latestRequestedZoomStep.value
                            ) {
                                if (latestRequestedZoomMode.value == QvpZoomMode.MAGNIFY) {
                                    // MAGNIFY scales the printed page as-is. zoomToStep would
                                    // switch QVP to STEPPED and reflow the printed rows.
                                    appliedZoomStep = latestRequestedZoomStep.value
                                } else if (view.zoomSteps.isNotEmpty()) {
                                    val targetStep = latestRequestedZoomStep.value.coerceIn(0, view.zoomSteps.size)
                                    view.zoomToStep(targetStep)
                                    wordAccessibilityRef.value?.refresh()
                                    appliedZoomStep = targetStep
                                }
                            }
                        }
                    }
                    view.postInvalidateOnAnimation()
                    markerOverlayRef.value?.updatePage(page)
                    markerOverlayRef.value?.updateStyle(latestMarkerColor.value, latestPaperColor.value, latestMarker3dEnabled.value, latestMarker3dDepth.value, latestSurahHeader3dEnabled.value)
                    markerOverlayRef.value?.invalidate()
                    view.onWordTap = { word, _ ->
                        latestOnWordTap.value?.invoke(word.wordKey)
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

    LaunchedEffect(page, ayahMarkColorRgba, paperColorArgb, ayahMarker3dEnabled, ayahMarker3dDepth, surahFramesEnabled, surahHeader3dEnabled) {
        viewRef.value?.let { view ->
            if (view.surahFrames != latestSurahFramesEnabled.value) view.surahFrames = latestSurahFramesEnabled.value
            view.postInvalidateOnAnimation()
        }
        page.theme(QvpTheme(ayahMark = latestAyahMarkColor.value, numeral = latestAyahMarkColor.value))
        viewRef.value?.postInvalidateOnAnimation()
        markerOverlayRef.value?.updateStyle(ayahMarkColorRgba, paperColorArgb, ayahMarker3dEnabled, ayahMarker3dDepth, surahHeader3dEnabled)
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
        // Apply the verified word overlay in the same render cycle as page readiness.
        // A delayed color transition made the user perceive the glossary as loading late.
        val expectedText = latestDifficultWordTexts.value
        val enabledKeys = latestDifficultWordKeys.value
        val displayedTextByKey = page.words.associate { word ->
            word.wordKey to page.wordForm(word.index).ifBlank { word.text }
        }
        val eligibleKeys = exactQvpWordKeys(page.words, expectedText, displayedTextByKey)
        val handles = page.words.asSequence()
            .filter { word -> word.wordKey in enabledKeys && word.wordKey in eligibleKeys }
            .mapNotNull { word ->
                runCatching {
                    page.style(
                        Selector.word(word.index),
                        latestHighlightWordColor.value,
                        transitionMs = 0,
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
                    // Keep multi-ayah selection visible while the selection UI is active.
                    // QVP's transient SELECTION layer can be covered until that UI is dismissed.
                    layer = QvpLayer.THEME
                ).takeIf { it != 0 }
            }.getOrNull()
        }
        selectedAyahStyleHandles.value = handles
        viewRef.value?.postInvalidateOnAnimation()
    }

    DisposableEffect(page) {
        onDispose {
            // A replacement page may already be attached by AndroidView.update before
            // this previous page's effect is disposed. Clear shared references only if
            // this exact page is still attached; otherwise keep the live view handle.
            val attachedView = viewRef.value
            if (attachedView?.page === page) {
                attachedView.page = null
                viewRef.value = null
                markerOverlayRef.value = null
            }
            page.close()
        }
    }
}

/** Minimum QVP stepped zoom required by the selected presentation stage. */
internal fun quranPresentationZoomStep(presentationStage: Int, manualZoomStep: Int): Int {
    require(presentationStage in 0..2)
    require(manualZoomStep in 0..3)
    return maxOf(presentationStage, manualZoomStep)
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
    depth: Float,
    surahHeader3dEnabled: Boolean
) : View(context) {
    private var markerRgba = rgba
    private var paper = paperColor
    private var isEnabled = enabled
    private var isSurahHeader3dEnabled = surahHeader3dEnabled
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
    private val surahCardShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = android.graphics.Color.argb(88, 38, 27, 12)
    }
    private val surahCardRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = android.graphics.Color.argb(205, 185, 154, 91)
    }

    init {
        isClickable = false
        isFocusable = false
        setWillNotDraw(false)
    }

    fun updatePage(value: QvpPage) {
        page = value
        invalidate()
    }

    fun updateStyle(rgba: Int, paperColor: Int, enabled: Boolean, depth: Float, surahHeader3dEnabled: Boolean) {
        markerRgba = rgba
        paper = paperColor
        isEnabled = enabled
        isSurahHeader3dEnabled = surahHeader3dEnabled
        extrusion = depth.coerceIn(0.5f, 1.8f)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!page.isOpen) return
        val density = resources.displayMetrics.density
        if (isEnabled) {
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
        // QVP supplies exact, live geometry for every printed surah heading on this page.
        // Draw only the raised card edge and extrusion above the ink; never cover the Quran title.
        if (isSurahHeader3dEnabled) {
            surahCardShadow.strokeWidth = 4f * density * extrusion
            surahCardRim.strokeWidth = 1.15f * density
            page.surahHeadersView().forEach { header ->
                val left = pageView.viewOx + header.x0 * pageView.viewScale
                val top = pageView.viewOy + header.y0 * pageView.viewScale
                val right = pageView.viewOx + header.x1 * pageView.viewScale
                val bottom = pageView.viewOy + header.y1 * pageView.viewScale
                if (right - left < 8f * density || bottom - top < 5f * density) return@forEach
                val pad = 2.2f * density
                val radius = 5.5f * density
                val shadowRect = RectF(left - pad + 1.8f * density, top - pad + 2.8f * density,
                    right + pad + 1.8f * density, bottom + pad + 2.8f * density)
                val rimRect = RectF(left - pad, top - pad, right + pad, bottom + pad)
                canvas.drawRoundRect(shadowRect, radius, radius, surahCardShadow)
                canvas.drawRoundRect(rimRect, radius, radius, surahCardRim)
            }
        }
    }
}

/** A meaning span is eligible only when the same QVP identity has a matching Uthmani form. */
internal fun exactQvpWordKeys(
    pageWords: List<QvpWord>,
    expectedTextByKey: Map<String, String>,
    displayedTextByKey: Map<String, String> = pageWords.associate { it.wordKey to it.text }
): Set<String> = pageWords.asSequence()
    .filter { word ->
        expectedTextByKey[word.wordKey]?.let { expected ->
            displayedTextByKey[word.wordKey]?.let { displayed ->
                quranWordTextEquivalent(expected, displayed)
            } == true
        } == true
    }
    .map { it.wordKey }
    .toSet()
