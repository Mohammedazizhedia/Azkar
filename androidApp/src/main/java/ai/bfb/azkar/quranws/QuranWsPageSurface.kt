package ai.bfb.azkar.quranws

import ai.bfb.azkar.data.quranws.QuranWsTajweedScheme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import ws.quran.qvp.QvpPage
import ws.quran.qvp.QvpWord
import ws.quran.qvp.QvpLayer
import ws.quran.qvp.Selector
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
    paperColorArgb: Int = android.graphics.Color.WHITE,
    modifier: Modifier = Modifier,
    onWordTap: ((wordKey: String) -> Boolean)? = null,
    highlightWordColorRgba: Int = 0xFFE1A3B8.toInt(),
    /** Exact QVP word identities to pre-highlight from verified word-meaning records. */
    highlightWordKeys: Set<String> = emptySet(),
    /** Exact source word strings keyed by the same QVP identity; mismatches are never highlighted. */
    highlightWordTextByKey: Map<String, String> = emptyMap(),
    ayahMarkColorRgba: Int = 0xFFD5B36AFF.toInt(),
    onPageSwipe: ((delta: Int) -> Unit)? = null,
    onEmptyPageTap: (() -> Unit)? = null
) {
    val page = remember(pageBytes, letterLayerBytes) {
        QvpPage(pageBytes).also { decoded ->
            if (letterLayerBytes != null) runCatching { decoded.attachLetters(letterLayerBytes) }
        }
    }
    val tajweedScheme = remember(tajweedSchemeBytes) {
        tajweedSchemeBytes?.let { bytes ->
            runCatching { QuranWsTajweedScheme.parse(bytes) }.getOrNull()
        }
    }
    val tajweedStyleHandles = remember(page) { mutableStateOf(emptyList<Int>()) }
    val viewRef = remember { mutableStateOf<QvpPageView?>(null) }
    val latestOnWordTap = rememberUpdatedState(onWordTap)
    val latestHighlightWordColor = rememberUpdatedState(highlightWordColorRgba)
    val latestDifficultWordKeys = rememberUpdatedState(highlightWordKeys)
    val latestDifficultWordTexts = rememberUpdatedState(highlightWordTextByKey)
    val latestAyahMarkColor = rememberUpdatedState(ayahMarkColorRgba)
    val latestOnPageSwipe = rememberUpdatedState(onPageSwipe)
    val latestOnEmptyPageTap = rememberUpdatedState(onEmptyPageTap)

    AndroidView(
        modifier = modifier,
        factory = { context ->
            QvpPageView(context).also { view ->
                viewRef.value = view
                // Render the selected readable Mushaf paper colour; the default is pure white.
                view.paperColor = paperColorArgb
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
            }
        },
        update = { view ->
            // Re-assert the paper colour on every update so dark app themes cannot tint the mushaf.
            if (view.paperColor != paperColorArgb) view.paperColor = paperColorArgb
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
            view.onEmptyTap = { latestOnEmptyPageTap.value?.invoke() }
        }
    )

    LaunchedEffect(page, ayahMarkColorRgba) {
        page.theme(QvpTheme(ayahMark = latestAyahMarkColor.value, numeral = latestAyahMarkColor.value))
        viewRef.value?.invalidate()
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
        viewRef.value?.invalidate()
    }

    LaunchedEffect(page, highlightWordKeys, highlightWordTextByKey, highlightWordColorRgba) {
        val exactKeys = exactQvpWordKeys(page.words, latestDifficultWordTexts.value)
            .intersect(latestDifficultWordKeys.value)
        exactKeys.forEach { wordKey ->
            runCatching {
                page.highlight(page.target(wordKey), QvpHighlightStyle(band = latestHighlightWordColor.value, transitionMs = 0))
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

/** A meaning span is eligible only when its exact word text matches the same QVP word identity. */
internal fun exactQvpWordKeys(
    pageWords: List<QvpWord>,
    expectedTextByKey: Map<String, String>
): Set<String> = pageWords.asSequence()
    .filter { word -> expectedTextByKey[word.wordKey] == word.text }
    .map { it.wordKey }
    .toSet()
