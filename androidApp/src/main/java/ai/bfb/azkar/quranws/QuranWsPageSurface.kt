package ai.bfb.azkar.quranws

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
import ws.quran.qvp.QvpPage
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
    onVerticalSwipe: ((direction: Int) -> Unit)? = null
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
    var appliedZoomStep by remember(page) { mutableIntStateOf(Int.MIN_VALUE) }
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
                        // QVP may receive its page before AndroidView is attached.
                        view.post {
                            view.requestLayout()
                            if (view.zoomSteps.isNotEmpty()) {
                                view.zoomToStep(zoomStep.coerceIn(0, view.zoomSteps.lastIndex))
                                appliedZoomStep = zoomStep
                            }
                            view.invalidate()
                        }
                    }
                }.onFailure {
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

    LaunchedEffect(page, ayahMarkColorRgba) {
        page.theme(QvpTheme(ayahMark = latestAyahMarkColor.value, numeral = latestAyahMarkColor.value))
        viewRef.value?.postInvalidateOnAnimation()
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

/** A meaning span is eligible only when its exact word text matches the same QVP word identity. */
internal fun exactQvpWordKeys(
    pageWords: List<QvpWord>,
    expectedTextByKey: Map<String, String>
): Set<String> = pageWords.asSequence()
    .filter { word -> expectedTextByKey[word.wordKey] == word.text }
    .map { it.wordKey }
    .toSet()
