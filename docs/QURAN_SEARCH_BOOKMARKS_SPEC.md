# Quran Reader — Search and Personal Library

Status: first implementation increment committed; current-HEAD build and device validation pending.

## Implemented in this increment
- Offline Arabic search runs against the installed, integrity-checked Quran package. It supports word/phrase matching and multiple terms; all terms must match the same ayah.
- Search normalization removes Quranic diacritics and applies the existing search-only Arabic letter normalization. The original Uthmani ayah string is returned unchanged and remains the only display/share text.
- The search engine accepts optional surah, Madinah page, and juz filters. The current reader dialog exposes free-text search; filter controls are the next UI increment.
- Search results show surah, ayah, page, and exact source text. Selecting a result opens its page.
- Recent searches are kept locally on the device (up to 20 entries), with duplicate queries moved to the top.
- Ayah bookmarks can be toggled from each ayah card and revisited from the bookmarks panel. Bookmarks are keyed by surah/ayah and saved locally.

## Explicit limitations
- Root/lemma search is not implemented. It requires a separately sourced, licensed Arabic morphology dataset; substring matching must not be described as root search.
- Search history and bookmarks are local-only; no account sync, cloud backup, or cross-device sync is implemented.
- Search currently navigates to the matching page, not an exact highlighted word/ayah scroll position. A separate page-number jump is available from the current-page label.
- Page/juz/surah filter controls, page-number jump, bookmark labels/notes/folders, and reading-history timeline remain follow-up work.
- No Quran text is embedded by this feature. Search is available only after the user installs a complete verified offline Quran package.

## Acceptance checks before release
- Verify search with tashkeel and without tashkeel; displayed text must remain byte-for-byte/source-string unchanged.
- Verify multi-term matching, empty query, result cap, and surah/page/juz filters at the domain layer.
- Verify bookmarks survive process death and can be toggled without duplicates.
- Verify recent search history remains bounded to 20 and can be cleared.
- Verify search and bookmarks on phone and tablet, RTL, large fonts, and dark theme.
- Run JVM tests, Android lint, emulator instrumentation, and a real-device smoke test.
