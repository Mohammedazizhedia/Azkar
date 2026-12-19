package ai.bfb.azkar.quranws

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import ws.quran.qvp.QvpPage
import ws.quran.qvp.QvpEngine
import ws.quran.qvp.QvpTajweed
import ws.quran.qvp.QvpPageView
import ws.quran.qvp.QvpHighlightStyle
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
    modifier: Modifier = Modifier,
    onWordTap: ((wordKey: String) -> Boolean)? = null,
    highlightWordColorRgba: Int = 0xFFE1A3B8.toInt(),
    /** Exact QVP word identities to pre-highlight from verified word-meaning records. */
    highlightWordKeys: Set<String> = emptySet(),
    ayahMarkColorRgba: Int = 0xFFD5B36AFF.toInt(),
    onPageSwipe: ((delta: Int) -> Unit)? = null,
    onEmptyPageTap: (() -> Unit)? = null
) {
    val page = remember(pageBytes, letterLayerBytes) {
        QvpPage(pageBytes).also { decoded ->
            if (letterLayerBytes != null) runCatching { decoded.attachLetters(letterLayerBytes) }
        }
    }
    val tajweed = remember(tajweedSchemeBytes) {
        tajweedSchemeBytes?.let { bytes -> runCatching { QvpEngine.loadTajweed(bytes) }.getOrNull() }
    }
    var tajweedStyleHandle by remember(page) { mutableIntStateOf(0) }
    val viewRef = remember { mutableStateOf<QvpPageView?>(null) }
    val latestOnWordTap = rememberUpdatedState(onWordTap)
    val latestHighlightWordColor = rememberUpdatedState(highlightWordColorRgba)
    val latestDifficultWordKeys = rememberUpdatedState(highlightWordKeys)
    val latestAyahMarkColor = rememberUpdatedState(ayahMarkColorRgba)
    val latestOnPageSwipe = rememberUpdatedState(onPageSwipe)
    val latestOnEmptyPageTap = rememberUpdatedState(onEmptyPageTap)

    AndroidView(
        modifier = modifier,
        factory = { context ->
            QvpPageView(context).also { view ->
                viewRef.value = view
                // Render the Quran paper itself as pure white, independent of app theme.
                view.paperColor = android.graphics.Color.WHITE
                view.page = page
                view.onWordTap = { word, _ ->
                    val shouldHighlight = latestOnWordTap.value?.invoke(word.wordKey) == true
                    if (shouldHighlight) {
                        runCatching {
                            page.highlight(
                                page.target(word.wordKey),
                                QvpHighlightStyle(band = latestHighlightWordColor.value, transitionMs = 140)
                            )
                            view.invalidate()
                        }
                    }
                }
                view.onSwipe = { delta -> latestOnPageSwipe.value?.invoke(delta) }
            view.onEmptyTap = { latestOnEmptyPageTap.value?.invoke() }
                view.onEmptyTap = { latestOnEmptyPageTap.value?.invoke() }
            }
        },
        update = { view ->
            // Re-assert the paper colour on every update so dark app themes cannot tint the mushaf.
            if (view.paperColor != android.graphics.Color.WHITE) view.paperColor = android.graphics.Color.WHITE
            if (view.page !== page) view.page = page
            view.onWordTap = { word, _ ->
                val shouldHighlight = latestOnWordTap.value?.invoke(word.wordKey) == true
                if (shouldHighlight) {
                    runCatching {
                        page.highlight(
                            page.target(word.wordKey),
                            QvpHighlightStyle(band = latestHighlightWordColor.value, transitionMs = 140)
                        )
                        view.invalidate()
                    }
                }
            }
            view.onSwipe = { delta -> latestOnPageSwipe.value?.invoke(delta) }
        }
    )

    LaunchedEffect(page, ayahMarkColorRgba) {
        page.theme(QvpTheme(ayahMark = latestAyahMarkColor.value, numeral = latestAyahMarkColor.value))
        viewRef.value?.invalidate()
    }

    LaunchedEffect(page, tajweed, tajweedEnabled) {
        if (tajweedStyleHandle != 0) runCatching { page.removeStyle(tajweedStyleHandle) }
        tajweedStyleHandle = if (tajweedEnabled && tajweed != null && page.hasLetters()) {
            runCatching { page.styleTajweed(tajweed) }.getOrDefault(0)
        } else {
            0
        }
        viewRef.value?.invalidate()
    }

    DisposableEffect(tajweed) {
        onDispose { runCatching { tajweed?.close() } }
    }

    LaunchedEffect(page, highlightWordKeys, highlightWordColorRgba) {
        latestDifficultWordKeys.value.forEach { wordKey ->
            if (wordKey.matches(Regex("^[1-9][0-9]{0,2}:[1-9][0-9]{0,2}:[1-9][0-9]{0,2}$"))) {
                runCatching {
                    page.highlight(page.target(wordKey), QvpHighlightStyle(band = latestHighlightWordColor.value, transitionMs = 0))
                }
            }
        }
        viewRef.value?.invalidate()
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
