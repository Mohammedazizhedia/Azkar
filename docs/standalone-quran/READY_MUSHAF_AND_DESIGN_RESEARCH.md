# Ready Mushaf Projects and Design Assets — Research Pass 2

Research date: 2026-12-28

## Decision

A complete open-source Mushaf app and reusable Android Mushaf libraries do exist. However, the best foundation for this project is still the current Azkar integration of Quran.ws QVP, because it already provides native vector rendering, word/letter hit-testing, exact word identities and a verified package workflow. Replacing it wholesale would duplicate work and risk losing Azkar's study, sharing, audio and daily-plan integrations.

Use external projects as audited references or selectively reusable components only where they solve a proven gap.

## Candidate comparison

| Candidate | What is ready | License / risk | Decision |
|---|---|---|---|
| [Quran.ws Quran Engine](https://github.com/quran-ws/quran-engine) + [Quran Text](https://github.com/quran-ws/quran-text) | 604-page native vector Mushaf, exact word/letter interaction, selection, search, zoom/reflow, tajweed styling and platform bindings. The Android QVP 0.11.0 renderer is already pinned and integrated in Azkar. | Engine code is MIT. Page/artwork and text are separately sourced from KFGQPC and have their own terms; Quran.ws documents digital/software reuse and redistribution conditions. | **Primary renderer and data contract. Keep and finish this.** Validate the exact page release and notices. |
| [WARATTIL](https://github.com/nresan/warattil) | Complete Android/iOS app source: 604-page Mushaf, daily wird, khatma progress, hifz map, tafsir al-Muyassar, rare-word meanings, search, bookmarks, audio, share and Android widget. | App source MIT, but its third-party notice says bundled KFGQPC text/tafsir/fonts are non-commercial and must remain unchanged. Repository currently exposes a single public release commit (2026-09-25), so public history/independent validation is limited. | **Strong functional reference, not a drop-in replacement.** Do not reuse its bundled Quran/tafsir/fonts in Azkar unless the exact rights are separately cleared. Inspect architecture and feature behavior selectively. |
| [Mushaf Imad Android](https://github.com/YahiaRagae/mushaf-imad-android) | Android library + demo app; 604 pages, immersive fit, RTL page turning, landscape scroll, audio/player, verse highlighting, search, bookmarks and themes. Version 0.3.0 published with a ready demo APK. | Library MIT. It adds Realm, Koin, Media3 and other dependencies; its bundled Quran data and upstream-derived assets require their own license review. | **Useful layout/player reference.** Do not add as a second renderer unless a small isolated proof shows a clear advantage over QVP. |
| [Quran for Android](https://github.com/quran/quran_android) | Mature complete Android Quran app with page images, translations, tafsir, bookmarks and recitation support. | GPL-3.0. Copying code into Azkar may impose copyleft/source-distribution obligations; its page images and other content have separate permissions. | **Reference only; no direct code transplant.** |
| [Quran Images 604 pages](https://github.com/Miftah-Fentaw/Quran-Images) | Ready 604-page PNG/WebP page image set. | Repository advertises MIT, but verify the origin/rights of the underlying Mushaf artwork separately. Raster pages duplicate QVP and lose word/letter-native hit-testing. | **Not selected.** Keep as a fallback comparison set only if exact rights and visual fidelity are proven. |
| [Quran Tajweed Engine](https://github.com/TheAbubakrAbu/Quran-Tajweed-Engine) | Offline text/tajweed dataset and recitation index with many precomputed annotations. | Its data is extracted/repackaged from another app; inspect every upstream notice and attribution before bundling. | **Candidate for comparison only**, not an automatic data source. |

## Why QVP is the better base

- The app already integrates the QVP Android 0.11.0 renderer with a pinned AAR SHA-256.
- QVP uses vector page data rather than static screenshots and supports exact word hit-testing, word/ayah selection, styling and optional letter layers.
- Quran.ws publishes versioned data releases and documents the relationship between page files, letter sidecars, atlas and ornaments.
- The current Azkar reader already adapts QVP callbacks to difficult-word highlighting, ayah selection, tajweed, ornaments and its own reader state.
- Replacing this with a static image app would make future word-synchronized audio, memorization masks and exact selection harder, not easier.

References: [Quran.ws engine](https://github.com/quran-ws/quran-engine), [QVP API](https://github.com/quran-ws/quran-engine/blob/main/docs/API.md), [Quran.ws data terms](https://github.com/quran-ws/quran-engine/blob/main/docs/DATA.md), [Quran.ws release/CDN model](https://github.com/quran-ws/quran-engine/blob/main/docs/CDN.md).

## Designs — confirmed available in the repository

The design source is present; we do **not** need to invent a new visual direction or recreate the existing design files.

Canonical Penpot-ready assets:
- `design/penpot-import/azkar-v2-emerald-sanctuary.svg`: five RTL screen boards, including the Quran Reader.
- `design/penpot-import/azkar-v2-component-library.svg`: editable vector component board, including reader/recitation/share patterns.
- `design/penpot-import/tokens.json`: semantic dark/light palettes, typography, RTL, spacing, radii and white Mushaf paper.
- `docs/design/mushaf-visual-preview.html`: responsive Mushaf visual preview and interaction reference.
- `androidApp/src/main/res/drawable-nodpi/quran_ornamental_frame_approved.webp`: approved frame asset used separately from the white Quran page.

The canonical file hashes and superseded design variants are recorded in `docs/design/DESIGN_SOURCE_OF_TRUTH.md`. Use those exact current `main` assets, not the old Figma-era or earlier Penpot versions.

Important distinction:
- The repository contains editable SVG/token sources ready to import into Penpot.
- It does not prove that a hosted Penpot workspace/file has already been imported and populated.
- The Quran Reader board uses explanatory placeholder text in the page area, not Quran text and not a functioning prototype.
- The approved Quran ornament is a separate runtime asset; it must not be baked into or alter the Quran page.

## Recommended reuse policy

1. Keep QVP as the canonical Mushaf renderer and validate its 604-page release.
2. Use WARATTIL as a feature/UX checklist for daily wird, memorization map, offline privacy and share patterns; do not reuse its non-commercial bundled content.
3. Use Mushaf Imad as a comparative reference for page fit, immersive toolbar and landscape behavior; avoid adding its full dependency stack unless proven necessary.
4. Use the Penpot-ready Azkar boards and tokens as the design authority. Update the Quran Reader board only when the audit finds a missing screen/state; do not start another parallel Figma design.
5. Complete the current reader's viewport, data, study, audio, share, daily-plan and migration gaps before extracting the shared Quran modules and standalone APK host.

## Sources

- [Quran.ws engine](https://github.com/quran-ws/quran-engine)
- [Quran.ws text](https://github.com/quran-ws/quran-text)
- [WARATTIL source](https://github.com/nresan/warattil)
- [WARATTIL third-party notices](https://github.com/nresan/warattil/blob/main/THIRD_PARTY_NOTICES.md)
- [Mushaf Imad library](https://github.com/YahiaRagae/mushaf-imad-android)
- [Quran for Android](https://github.com/quran/quran_android)
- [King Fahd Complex digital releases](https://qurancomplex.gov.sa/)
