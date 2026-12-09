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
- Official QVP Android renderer release `qvp-android-0.11.0.aar` — fetched from the Quran.ws GitHub release URL during the Gradle build and verified against SHA-256 `3205091a23a0d4b722c939424e9835957456ad82283096b2a3de43c7a8679393` before it enters the compile classpath.
- The Gradle task reuses a cached AAR only when its digest matches; a stale/corrupt cache is replaced only after the downloaded bytes pass the pinned digest check. The AAR is not committed to the app repository.

The Maven Central index inspected during this work listed only `qvp-android:0.3.0`, which is older than the current engine source. Rather than silently pin that older wrapper or assume that 0.11.0 exists on Maven Central, the build uses the exact official 0.11.0 release asset and its GitHub-published digest. CI must still prove that the AAR resolves, compiles and works with the selected QVP data release.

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

## Pinned upstream QVP data candidate — data-v0.7.0

The upstream GitHub release metadata for `quran-ws/quran-engine` identifies:

- Tag: `data-v0.7.0`
- Full Hafs/KFGQPC page archive: `quran-engine-pages-hafs-kfgqpc.tar.gz`
- Published size: 51,834,293 bytes
- Published GitHub asset digest: `sha256:ea87660242ebdbffa9aad5014d3b055536df60f4472f9630dd196bc5cd9e0a04`
- Asset URL: `https://github.com/quran-ws/quran-engine/releases/download/data-v0.7.0/quran-engine-pages-hafs-kfgqpc.tar.gz`
- The release also lists a separate `ornaments.qvo` asset (1,242,834 bytes; SHA-256 `ce509302fb1d2da595e7fcb4ff3174c589b28d303c83a6a2a5d3ad173d9635c9`) and page/letter sample assets. Do not assume the optional ornaments or letter layers are part of the main archive without inspecting its internal manifest.

**Important:** these are publisher release metadata values, not a locally downloaded-and-recomputed hash. The binary archive could not be materialized in this execution environment, so no extraction, internal `VERSION.json` inspection, page-count audit, or page-level checksum validation is claimed. This exact archive is now the candidate input for the next verification run. Before creating an Azkar catalog entry, download it in a permitted build environment, verify the published outer SHA-256 before extraction, then verify every internal file against `VERSION.json`.

The separate QVP Android 0.11.0 AAR is pinned in Gradle to its official release digest:
`3205091a23a0d4b722c939424e9835957456ad82283096b2a3de43c7a8679393`.

## Installed-page read boundary

- Added `QuranWsPageStore` as a read-only accessor for an already installed package. It reads root-level `NNN.qvp` files, enforces page bounds 1–604, checks the `QVP1` magic, format version 1, and that the embedded page number matches its filename.
- Added JVM tests for valid page access, invalid bounds, mismatched embedded page numbers, and bad magic.
- The store intentionally does not claim archive/signature/hash validation and is not an installer. It must only receive the final directory produced by the future dedicated signed `madinah_pages` installer after checking the outer archive digest, internal `VERSION.json` hashes, all 604 QVP pages, and atlas coverage.

## CI verification of the upstream page archive

- Added `scripts/verify-quran-ws-page-package.py` and wired it into `.github/workflows/build-android.yml`.
- The CI gate downloads only the pinned `data-v0.7.0` release asset, checks the exact outer size and SHA-256 before opening the archive, rejects unsafe/non-regular tar entries, validates `VERSION.json` and its per-file digests, and checks all 604 QVP1 page headers/numbers, 604 word sidecars, 114 surah-name QVP/SVG assets, atlas files, and optional letter-layer/ornament metadata.
- This verifies the published data package in CI without copying the 51.8 MB page archive into the app repository or APK. The package installer still needs a separate signed `madinah_pages` workflow.


## 2026-12-09 — Foundation merged; page installer remains under review

- PR #67 merged to main as `3ee1dd2fceeaa6e3980c4687937709ba1ae5e172`. Exact-head CI #48318643211 passed Kotlin/unit tests, Android test-source compilation, lint, and pinned QVP archive validation; APK job was skipped.
- Quran.ws text adapter, QVP renderer dependency/Compose host, and installed-page reader boundary are now on main. This is not yet a complete Mushaf reader.
- Dedicated installer work is isolated in clean-base PR #69. PR #68 was closed as superseded. PR #69 exact-head CI is the merge gate.
- No signed `madinah_pages` catalog, download worker/UI, actual 604-sidecar reconciliation, reader routing, APK, or physical-device acceptance is complete.


## Secure page installer merged and sidecar identity verified — 2026-12-09

- PR #69 merged to `main` as `3f6eed072a3b8d550313da894328013fe778315b`; it adds the dedicated Quran.ws Madinah TAR.GZ installer without changing the Tanzil `quran_text` ZIP path.
- Exact-head CI [#48324057139](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48324057139) passed archive validation, unit tests, Kotlin compilation, Android test-source compilation and lint.
- The downloaded CI test report confirms that all 604 real upstream `.words.json` sidecars reconcile exactly with the word identities assigned to each page by `Mushaf.hafs()`. The QVP key's last component is treated as a 1-based index within its ayah and mapped to the shared quran-text word number.
- The installer is implemented and merged, but no signed `madinah_pages` catalog item or dedicated download worker/UI is wired yet. No live reader route has switched to QVP pages; no APK or physical-device acceptance is claimed.
- Next gates: signed catalog publication, dedicated TAR.GZ download lifecycle, reader integration preserving state/bookmarks/Daily Plan, and device/offline visual acceptance.
