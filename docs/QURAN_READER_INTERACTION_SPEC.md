# Quran Reader — Word Actions, Tafsir, and Ayah Image Sharing

Status: interaction contract / implementation in progress; this document does not claim a completed Mushaf reader.

## Madinah-style reading experience
- Target: Hafs 'an Asim, Uthmani script, page-based navigation matching the Madinah Mushaf (604 pages).
- Page-faithful layout, script/font, page-to-ayah mapping, and tajweed page assets must come from a verified source with redistribution terms checked for the exact asset release.
- Never synthesize page layout by inserting line breaks into Quran text and call it a Madinah page.
- Keep exact Quran text immutable. Search normalization and visual overlays must be separate data layers.

## Difficult-word interaction — two distinct gestures
- A separately licensed word-level dataset supplies exact word spans, Arabic meaning, source, edition, and license.
- Difficult words are visually distinguished using a configurable accessible color/style and an optional legend.
- A **single tap** on a highlighted word opens its concise Arabic meaning in a popover or bottom sheet.
- A **long press on that highlighted word** opens a word-specific action menu with:
  1. **التفسير** — open the tafsir for the ayah containing this word, allowing selection among installed licensed editions.
  2. **اقرأها** — read the selected word aloud using the selected offline Quran recitation/audio source when available; otherwise clearly show that the audio package is not installed. Do not synthesize or claim a canonical recitation from generic TTS.
- Word actions must keep the exact selected word and its surah/ayah identity.
- Meaning spans must match the exact verse substring before display. Invalid offsets, missing provenance, or mismatched source text are rejected.
- Color is a visual cue only; do not color words based on heuristic linguistic guesses.
- The user can turn highlighting off and adjust its color/contrast. Include a visible legend and preview.

## Ayah interaction and image sharing — separate gesture
- A **long press on the ayah itself** opens the ayah share-options panel. This is distinct from long-pressing an individual highlighted word.
- Offer multiple polished image templates: Madinah-inspired classic, ornate frame, minimal square, calm night, warm parchment, and vertical story. Templates may offer different frames, backgrounds, typography, and aspect ratios, but may never alter Quran text.
- Required image-card content: Arabic surah name and number, ayah number, exact Uthmani ayah text, and—only if selected—an installed rights-verified translation with translator/publisher, edition, source, and license attribution.
- Provide preview before opening Android Sharesheet. Let the user choose image template and output shape; retain a text-share alternative.
- Arabic writing must be properly shaped and right-aligned; preserve all diacritics and Quranic marks. Use a verified font with redistribution permission. Never draw Quran text using an unverified fallback font or strip marks to fit.
- Include the Quran text source attribution/link in the share output. If Tanzil text is used, retain its required copyright notice and attribution.

## Tafsir
- From the word action menu, the Tafsir action opens the containing ayah's tafsir and lets the reader choose among installed editions: Ibn Kathir, al-Tabari, al-Sa'di, and optional al-Muyassar.
- Each edition is an independent optional offline package with exact edition/publisher, source URL, redistribution license, checksum, and attribution.
- Do not show an edition as available until its details and package integrity are verified.
- Display publisher text verbatim unless the specific license permits adaptation.

## Group adhkar sharing
- Reuse the existing in-app multi-selection and Android Sharesheet export path for one or more selected adhkar and custom groups.
- Preserve selection order and group boundaries. Available export formats include TXT, Markdown, JSON DRAFT, CSV, and HTML; JSON exports remain DRAFT and never auto-approve imported religious content.
- Include collection name, dhikr text, reference, virtue, and repetition target where available. Do not silently omit selected items.

## Acceptance tests
- Tapping a highlighted word resolves only its own meaning; tapping elsewhere does nothing.
- Long-pressing a highlighted word offers Tafsir and Read Aloud, not ayah-share actions.
- Long-pressing an ayah opens the image-share template chooser and preserves surah/ayah identity.
- Share card includes surah name and number, ayah number, unchanged Arabic text, and optional attributed translation.
- Template preview verifies frame, RTL, diacritics, Quranic marks, font fallback, large text, dark mode, and image export on phone and tablet.
- No unlicensed word meanings, tafsir, translation, font, page image, or audio is bundled.


## Offline search and personal reading library — implementation checkpoint
- The reader now searches the installed verified package without network access. Matching ignores Quranic diacritics and uses search-only normalization; the exact source string is always returned for display.
- Multi-term phrase search is implemented, and the domain engine accepts surah, page, and juz filters. The current UI exposes free-text search and recent queries; visible filter controls and root/lemma search are not yet implemented.
- Search history stores up to 20 recent queries locally.
- Ayah bookmarks can be toggled from the verse card and revisited from a local bookmarks panel.
- Search/bookmark persistence is local-only. Cloud sync, exact ayah scroll targeting, notes/folders, and reading-history timeline remain open.
- See `docs/QURAN_SEARCH_BOOKMARKS_SPEC.md` for acceptance criteria and remaining work.


## Implementation update — 2026-12-07

- Added independent persisted Mushaf paper themes (follow-app, cream, white, sepia, and night), a persisted difficult-word highlight color, and switches for tajweed overlays and difficult-word highlighting.
- Added checksummed optional `tajweed-ranges.json` package support. Exact UTF-16 ranges are validated against the unchanged ayah string and are exposed to the reader; the reader only colors ranges supplied by the installed package.
- Added a configurable sequential Quran wird generator for pages, hizb, juz, or surahs, plus weekday-specific fixed-surah rules. Today/tomorrow plan generation appends only missing tasks, keeps existing plan entries/progress, schedules reminders, and advances the variable cursor after all variable tasks are fully read when enabled.
- Added exact-text DRAFT package merging for the original Dropbox 235-record JSON and the current V10 source. Exact matching bodies share one canonical record; all section placements remain distinct; primary V10 identifiers remain stable; duplicate source benefits/references are retained together; no religious approval is implied.
- The official page-faithful Madinah artwork/font, complete Quran text ZIP, tafsir corpora, licensed word glossary, translation, and recitation audio are still separate assets and are not bundled by this code change. See `docs/quran/MUSHAF_INTEGRATION_STATUS.md`.


## 2026-12-28 — difficult-word response and compact definition card
- Verified difficult-word styles must be applied without an artificial fade delay after the page and its glossary data are ready. Match both the stable QVP word key and the exact source word text; never highlight by heuristic or approximate text matching.
- Keep the style application to one pass over the current page words where practical. If a noticeable delay remains, profile glossary availability/page readiness separately from rendering rather than hiding it with a timer.
- The single-word meaning card should size to its content, use a bounded maximum width for longer Arabic definitions, and avoid oversized empty margins. Longer meanings wrap naturally and remain readable; the card must not obscure the Mushaf page unnecessarily.
- Acceptance: check first open, rapid page turns, short/long definitions, phone/tablet, portrait/landscape, and light/dark. Source-level implementation is present; device acceptance is still pending.


## 2026-12-28 — Atomic native-page transitions

- In Pages mode, keep the last fully decoded QVP page and its matching letter sidecar attached while the destination page is read from disk.
- Publish destination bytes, letter sidecar, and rendered page number together only after the read succeeds; never clear the visible page to trigger a Text Reader fallback.
- While the visible page number differs from the requested page, disable page-specific word/ayah actions and page-turn gestures so stale-page hit targets cannot act on destination-page metadata.
- On destination read failure, preserve the last readable page and expose the error state rather than blanking the reader.
- Remaining in phase one: measured viewport/fit optimization on phone/tablet and a deterministic Pages/Text mode selection with no initial-load fallback flash. No device-level acceptance is claimed.


## 2026-12-28 — Expanded page-height fit

- Presentation stages 1 and 2 now request QVP `fillHeight` so printed line leading can use otherwise-unused viewport height while glyph geometry and the printed page aspect ratio remain unchanged.
- Stage 0 retains the original printed leading and fit. Stage 2 continues to remove the frame/chrome as already specified.
- This is a source-level layout change; actual viewport measurements and visual acceptance on phone/tablet portrait/landscape remain pending. Do not claim the screen-area target is met until device captures are reviewed.


## 2026-12-28 — Explicit Pages/Text reader modes

- The reader exposes a persisted viewer choice in Quran appearance settings: **Pages** (original Madinah/QVP page images) or **Text** (ayah cards). Pages is the default for existing and new installs unless a saved valid choice says otherwise.
- The selected mode is stable across page turns and app restarts. Loading a Pages destination must never render the Text reader as a temporary fallback.
- Pages mode retains the last rendered page while the next page is read. The page bytes, optional letter sidecar, and rendered page number are published together; a late result from a superseded page request is ignored.
- Text mode intentionally renders the ayah-card reader and does not automatically switch back to Pages.
- When Pages mode has no ready page, show a loading/error state rather than an empty or alternate reader surface.
- Acceptance remains pending: verify saved mode after process restart, rapid page turns, missing/corrupt page, first install, and both modes on phone/tablet in portrait/landscape.


## 2026-12-28 — QVP viewport-fit audit

- Audited the app's three presentation stages against the QVP v0.11.0 Android renderer and its layout contract.
- Confirmed that the current `fillHeight` flag changes printed line leading only; it does not increase the fitted page scale. Stages 1 and 2 therefore share the same page-fit geometry today, with stage 2 additionally hiding the frame/chrome.
- QVP's printed-page fit intentionally keeps the entire page visible by fitting both viewport width and height (fit scale never exceeds 1), preserving the printed page but leaving letterboxing when the viewport and Mushaf aspect ratios differ.
- A true full-width focus stage must deliberately support vertical page panning while preserving page-turn gestures, word/ayah taps, long-press selection, ornaments, and page integrity. Do not simulate this with `graphicsLayer` scaling or crop the page without a complete navigation/gesture solution.
- No runtime change or device-acceptance claim is made by this audit. The fit/scroll design remains open for implementation and phone/tablet portrait/landscape measurement.


## 2026-12-28 — QVP expanded/focus viewport implementation

- Added a dedicated presentation-stage input to the native QVP surface. Stage 0 keeps the existing continuous reader mode and the user's saved QVP zoom step.
- Stages 1 and 2 use QVP's native MAGNIFY mode at the first shipped zoom step. This scales the original printed page without reflowing its rows or using an external Compose scale transform.
- Stage 1 keeps the reader's compact page footer and exposes direct controls to return to normal or enter full focus. Stage 2 removes the footer/frame chrome and retains a small return control.
- In magnify mode, QVP treats horizontal movement as page panning. A narrow edge-start horizontal swipe is therefore routed to the existing page-turn callback; horizontal movement from the page body remains native pan.
- The first zoom step is clamped to the steps available on each page. If a page ships no higher step, it safely remains at the printed fit.
- This is a source implementation only. Compile/CI, gesture regression, viewport measurements, and physical phone/tablet acceptance remain open. Confirm that the first shipped magnification gives a useful scale on all 604 pages before closing this task.
