# Quran.ws integration — Android Hafs text and vector Mushaf renderer

**Date:** 2026-12-09  
**Branch:** `feature/quran-ws-mushaf-engine-integration-2026-12-09`  
**Status:** first integration slice added; exact-head CI and device acceptance pending.

## Why this integration exists

Quran.ws is a set of distinct building blocks, not one interchangeable Quran JSON file:

- `quran-text`: source-attributed Hafs text with word-level identity, ayah/page/line boundaries, pause marks, juz and hizb layers.
- `quran-engine`: native vector page renderer (QVP) with touch, word hit-testing, selection, zoom and reflow.
- `quran-svg`: source vector pages and ayah geometry used upstream. Do not clone its complete 5+ GiB repository into Azkar; consume the versioned QVP data release instead.

The app keeps its current Tanzil text package and Quran repository intact during this staged integration. Quran.ws is introduced as a separately named source/renderer, not as a silent replacement.

## First implementation slice

### Dependencies

- `ws.quran:quran-text:0.1.0` — Maven Central Kotlin/JVM library; bundles the Hafs data and its font.
- `ws.quran:qvp-android:0.3.0` — Maven Central Android Canvas/JNI renderer.

The quran-engine source repository's current changelog documents source version 0.11.0, while the Maven Central version index inspected for this integration listed 0.3.0 as the latest published `qvp-android` artifact. The dependency is therefore pinned to the published artifact, not to an unpublished source version. Exact API/data compatibility must pass Azkar's own CI before this dependency is treated as production-ready. Do not silently change this pin to 0.11.0 unless that exact artifact is verified in Maven Central.

### Added source files

- `androidApp/src/main/java/ai/bfb/azkar/quranws/QuranWsHafsTextSource.kt`
  - Provides read-only access to Quran.ws Hafs page text, ayah text and per-surah ayah counts.
  - Enforces the declared 604-page / 114-surah / 6,236-ayah bounds.
- `androidApp/src/main/java/ai/bfb/azkar/quranws/QuranWsPageSurface.kt`
  - A Compose host around `QvpPageView`.
  - Receives page bytes from its caller; it does not fetch or trust network bytes.
  - Owns and closes the native `QvpPage` handle with the Compose lifecycle.
  - Exposes tapped word text without taking over Azkar navigation or reader state.
- `androidApp/src/test/java/ai/bfb/azkar/quranws/QuranWsHafsTextSourceTest.kt`
  - Exercises first/last page availability, the final surah boundary, a sample ayah, and invalid page bounds.

## Source and licence boundaries

### quran-text

The quran-ws notice says its original dataset, derived numbering/alignment, documentation and Kotlin client are CC BY 4.0, with a standing waiver of the attribution requirement for use inside a product. It explicitly says the Quran text and KFGQPC font are third-party material and remain under KFGQPC's own published terms. The KFGQPC terms reproduced in the quran-ws licence allow use in software and digital publishing; the restrictions concerning printing in the Kingdom and commercial import for sale still apply.

The quran-ws Hafs provenance names `UthmanicHafs-v-3.0.zip` / `UthmanicHafs-v-3.0.docx` and records source digest `cdec7341b7c684e7b8dd469c4b68988914d2784e924c7e6cbb9cb4b57c24f013`. This is not the same artifact as the separately published KFGQPC font ZIP digest `DB6329E457B912E012160EC1EAA5CF15BD2116F47EA0F466A6C8951EA5F95C29`.

### quran-engine / QVP data

The engine code is MIT. Its page data is separately versioned and retains the terms of its upstream KFGQPC artwork and the CC BY 4.0 polygon/metadata work. The QVP documentation identifies the target edition as the KFGQPC Madani Hafs mushaf, version 4 / 1441 AH, with 604 pages.

No page data, SVG archive, font, QVP bundle, ornaments, or letter layers have been downloaded or added to Azkar in this first slice. The renderer is not yet connected to the existing Quran screen because the signed `madinah_pages` package store/installer is not implemented.

## Required next integration gates

1. Run exact-head Android CI and resolve every dependency/API/compiler issue before merging this branch.
2. Pin one immutable QVP data release and fetch its manifest; record each file's exact byte size and SHA-256. Do not use a floating `latest` URL as the installed package identity.
3. Build a separate signed-catalog `madinah_pages` package and storage namespace. Do not pass page bundles through the existing `quran_text` installer or overwrite the Tanzil package.
4. Validate all 604 page files: page numbers, QVP magic/version, manifest size/hash, atlas coverage, ayah/page cross-reference, and any optional letter-layer/page digest pairing.
5. Add the reader data source that loads only verified installed page bytes into `QuranWsPageSurface`; persist page navigation through the existing Azkar reader state and preserve Daily Plan deep links/progress.
6. Keep the Quran.ws Hafs source and Tanzil source explicitly identifiable until the text/numbering comparison and product-source decision are documented. Never mix a word position from one edition with another edition's text.
7. Verify representative pages visually and test navigation, touch, selection, zoom, reflow, offline operation and memory lifecycle on Huawei MatePad 2023 and an Android phone.
8. Only after all gates pass, enable `madinah_pages` in the catalog and call the feature integrated. This PR does not change version/build number, package ID, signing keys, Release configuration or APK output.

## Current truthful status

The app now has a source adapter for Quran.ws Hafs and a Compose wrapper for its QVP renderer in the feature branch. This is an integration foundation, not a completed 604-page offline Mushaf. No QVP page data is installed, no existing reader route is switched to it, no catalog entry is published, and no APK/device acceptance is claimed.
