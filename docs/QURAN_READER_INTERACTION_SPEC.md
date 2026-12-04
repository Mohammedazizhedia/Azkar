# Quran Reader — Word Meanings, Tafsir, and Sharing

Status: implementation contract / not a claim of a completed Mushaf reader.

## Madinah-style reading experience
- Target Hafs 'an Asim, Uthmani script, page-based navigation matching the Madinah Mushaf (604 pages).
- Page-faithful layout, script/font, page-to-ayah mapping, and any tajweed page assets must come from a verified source with redistribution terms checked for the exact asset release.
- Never synthesize page layout by inserting line breaks into the Quran text and call it a Madinah page.
- Keep the exact Quran text immutable. Search normalization and visual overlays must be separate data layers.

## Difficult-word interaction
- A separately licensed word-level dataset supplies exact word spans, Arabic meaning, source, edition, and license.
- Difficult words are visually distinguished using a configurable accessible color/style and an optional legend.
- A normal tap on a highlighted word opens a concise meaning popover/bottom sheet.
- Long-press opens a contextual menu: Tafsir for the ayah, share ayah, copy word, bookmark ayah.
- Meaning spans must match the exact verse substring before display. Invalid offsets, missing provenance, or mismatched source text are rejected.
- Color is a visual cue only; do not color words based on heuristic linguistic guesses.
- The user can turn highlighting off and adjust its color/contrast.

## Ayah share image
- Generate a high-resolution share card from a typed payload, not by editing Quran source text.
- Required: Arabic surah name, surah number, ayah number, exact Uthmani ayah text, optional translation, translator/publisher, edition, and source attribution.
- Translation is optional and only appears when the user has selected an installed, rights-verified edition. Never generate an unlabelled AI translation.
- Offer image sharing and text sharing through Android Sharesheet. Keep the Quran text legible, preserve diacritics and marks, and verify RTL/font rendering before release.
- Include Tanzil source attribution/link when Tanzil text is used, and retain its required copyright notice in the distributed package.

## Tafsir
- From an ayah action sheet, let the reader choose among installed editions: Ibn Kathir, al-Tabari, al-Sa'di, and optional al-Muyassar.
- Each edition is an independent optional offline package with exact edition/publisher, source URL, redistribution license, checksum, and attribution.
- Do not show an edition as downloadable/available until those details and package integrity are verified.
- Display the selected publisher's text verbatim unless the specific license permits adaptation.

## Group adhkar sharing
- Reuse the existing multi-selection and Android Sharesheet export path for one or more selected adhkar and custom groups.
- The share sheet should offer TXT, Markdown, HTML, and JSON DRAFT export, with collection name, dhikr text, reference, virtue, and repetition target where available.
- JSON exports remain DRAFT and must never auto-approve imported religious content.
- Preserve selection order and group boundaries; do not silently omit selected items.

## Acceptance tests
- Exact word offsets are validated against source verse strings.
- Tapping a highlighted word resolves only its own meaning; tapping elsewhere does nothing.
- Long-press actions route to the selected ayah and preserve surah/ayah identity.
- Share payload includes surah, ayah number, unchanged Arabic text, and translation attribution when selected.
- RTL, diacritics, Quranic marks, font fallback, large text, dark mode, and image export are checked on phone and tablet.
- No unlicensed word meanings, tafsir, translation, font, page image, or audio is bundled.
