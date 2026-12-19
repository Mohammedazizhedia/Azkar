# Quran Ayah Share Studio — Acceptance

## Scope
- One selected ayah renders one PNG card.
- Multiple selected ayahs are deduplicated and ordered by surah then ayah.
- Every selected ayah receives its own card; translation and tafsir are attached to that ayah only.
- Attribution includes the exact source and license URLs supplied by the payload.
- Long translation/tafsir content expands the card up to the renderer's safe height limit; it must never be silently clipped.
- The template and include-translation/include-tafsir preferences persist.
- Share sends all generated PNGs through Android Sharesheet.
- Save of one ayah uses the Storage Access Framework PNG document picker.
- Save of multiple ayahs creates one ZIP containing every card, then writes that archive through the Storage Access Framework.

## Automated evidence
- Domain tests cover attribution and caption integrity.
- Android renderer instrumentation tests cover canonical ordering, one-card-per-ayah output, long attributed text sizing, and ZIP contents.
- Exact-head Android verification must pass Kotlin compilation, unit tests, Android test compilation, lint, and emulator instrumentation.

## Device acceptance
- Open the preview and confirm the first-card indicator for multi-ayah selections.
- Save a single card and a multi-card ZIP; verify file names and image readability.
- Share to at least one messaging app and one image/social app; confirm every card is attached and captions preserve ayah boundaries.
- Verify Arabic shaping, attribution legibility, and long tafsir on phone and tablet.

No claim of device acceptance is made by source tests alone.
