## 2026-12-31 — [verify] Quran navigation icon migration
- Migrated app-level return and calendar month navigation controls to the shared semantic vector icon renderer while retaining Arabic labels.
- No APK, emulator, or merge to main. Exact-head verification required.

## 2026-12-31 — [verify] Quran semantic vector icon foundation
- Replaced temporary glyph values with stable semantic IDs in the single `QuranIcons` catalog and added a theme-tinted Compose vector renderer without new dependencies.
- Migrated home, center dashboard, and center overview icon artwork to the shared renderer; no duplicate icon source or new screen path was created.
- Exact-head Kotlin/tests/Android-test compilation/lint verification requested by this commit. No APK, emulator, or merge to main.

## 2026-12-31 — [verify] Unified Quran themes, semantic status colors, and icon tokens
- Centralized success, warning, and danger status colors in the existing `QuranThemePalette`; Tasmee and reader completion states now follow the selected theme mode.
- Bound remaining Tafsir and navigation glyphs to the stable `QuranIcons` catalog; removed obsolete local theme imports from the home screen.
- Audited all standalone Quran application screens: app chrome follows the shared Material theme; Mushaf paper and Tajweed content colors remain independent.
- Exact-head Kotlin/tests/lint verification requested. No APK, emulator, or merge to `main`.

## 2026-12-31 — [verify] Quran theme contrast and scaffold audit
- Dark/light theme accent pairs were tuned so accent labels and links remain readable on light surfaces.
- Fixed the shared center scaffold to use the app background color instead of the foreground text color.
- Preserved Quran page paper override, Tajweed/difficult-word meaning, and semantic success/error states.
- Exact-head Kotlin/tests/lint verification requested. No APK, emulator, or merge to main.

## 2026-12-31 — [verify] Quran theme applied across standalone app
- Migrated every standalone screen family from the old fixed dark palette to the shared app-level Material color scheme: calendar, plans, personal library, statistics, recitations, downloads, translation library, tafsir/word-meaning libraries, search, bookmark/note dialogs, home, dashboards, and reader chrome.
- Preserved Quran page artwork and independent paper preference, Tajweed and difficult-word highlighting semantics, plus semantic error/success colors.
- Removed invalid leftover theme-color constants from the translation screen and corrected calendar empty-state foreground contrast.
- Exact-head Kotlin/tests/lint verification is requested. No APK, emulator, or merge to main.

## 2026-12-31 — [verify] Quran theme consistency and compile repair
- Confirmed the existing standalone Quran theme architecture provides 16 coordinated theme families, each with System / Light / Dark mode support, through one persisted app-level theme source.
- Kept Quran page-paper, Tajweed, and content-specific colors independent from application chrome.
- Fixed missing `MaterialTheme` imports in `QuranCenterScreens.kt` and `QuranHifzPracticeScreen.kt`, resolving the exact compiler errors reported by run `52999772788`.
- Requested fresh exact-head Kotlin/tests/lint verification. No APK, emulator, or merge to main.

## 2026-12-31 — [verify] Unified Quran theme system
- Added one persisted theme controller and palette source for the standalone Quran app; the selected family and light/dark/system mode are shared by every Compose screen and reader chrome.
- Added 16 distinct theme families, each with coordinated light and dark palettes; Emerald Sanctuary and Deep Obsidian Matte remain first-class presets.
- Replaced the former screen-local fixed visual token source with composable tokens backed by the active palette. Reader paper/content data remains independent from app chrome preferences.
- Theme choice is stored in the standalone Quran preferences namespace and does not touch Azkar settings or reader progress.
- Follow-up palette pass routes home hero and reader chrome foreground colors through the active Material color scheme.
- Exact-head Kotlin/tests/lint verification is requested by this checkpoint. No APK, emulator, or merge to main.

## 2026-12-31 — [verify] Quran exact-head CI passed
- Exact-head workflow `52896101957` passed on `40b1138a0051e69c1b81ef4bfc245ac8b79e652d`.
- Pinned Quran source validation, QVP, Tajweed, Quranics V5 word meanings, deterministic Tanzil package build/upload, unit tests, Android test compilation, Kotlin compilation, and lint all passed.
- Closed the Tanzil source reliability/license validation gate and the full-history Tasmee statistics verification gate.
- APK and emulator jobs were skipped. Physical-device acceptance, Tasmee performance profiling, and recitation redistribution rights remain open.

## 2026-12-28 — Mushaf viewport comparison corrections
- Applied the supplied page-531 comparison as a layout-only correction: removed nested default-stage page insets, tightened the native reader header and footer, and reduced footer spacing while preserving the green surah identity and all page metadata.
- Kept the native QVP printed-page rendering and verse geometry intact; no Quran text, page assets, or V13 content changed.
- Fixed a Daily Plan effect key that referenced an out-of-scope `presentation` value; it now keys only off `selectedWorkspace`, which is in scope and resets groups when entering View.
- Exact-main verification is required after these changes. No APK or emulator.

## 2026-12-28 — [verify] Mushaf magnify-mode correction
- Fixed the native QVP host calling `zoomToStep(1)` while presentation stages requested `MAGNIFY`. QVP's step command changes the zoom state back to `STEPPED`, so the expanded page could reflow instead of remaining the original printed page under native magnification.
- The host now skips step commands while `MAGNIFY` is active and retains normal step selection in the other zoom modes.
- This fixes the source-level mode conflict; it does not establish that the 70% viewport issue is solved. Actual page-area utilization remains pending device review. No APK or emulator.

## 2026-12-28 — V13 and Mushaf review APK Build 41
- Closed the V13-only source baseline at revision 16 and documented the future JSON update contract: fixed dataset identity, monotonically increasing revision, immutable canonical IDs, matrix integrity, review/diff/approval, and restart persistence.
- Removed the final obsolete version-specific assertion from the encyclopedia codec test; the test now verifies V13's independent IDs only.
- Exact-main verification run `52277090700` passed unit tests, Android-test compilation, Kotlin compilation, and lint.
- Updated the APK workflow naming and built signed Debug APK `Azkar_v13.0.0_build41_debug.apk` from main; run `52278536291` passed package, version, and signature verification.
- Application ID: `ai.bfb.azkar.debug`; signing certificate SHA-256: `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`.
- APK SHA-256: `a62e4c5ab461cf2a1f0ed9fa1d57915fa2b292cda44a4655459894af1776a066`; size: 35,856,177 bytes.
- Quran reader candidate includes Normal/Expand/Focus native page stages; the signed catalog and 604-page Madinah package are available. Physical-device viewport and gesture acceptance remains with the user.
- No emulator was run.

## 2026-12-28 — Final V13-only documentation cleanup
- Rewrote the V13 workspace contract around the sole active dataset and its JSON update process.
- Removed retired-version comparisons from all V13 batch notes; repository paths, active code, V13 source metadata, and current project docs no longer contain the retired version.
- Exact-main verification is requested by this commit. No APK or emulator.

## 2026-12-28 — V13-only encyclopedia baseline and update lifecycle
- Advanced the dataset metadata to revision 16 and removed obsolete lineage/merge references from the V13 JSON without changing record texts, source citations, count variants, memberships, or editorial states.
- Made V13 the only bundled/runtime encyclopedia and removed the retired source, schema, validator, workflow, and import-test files.
- Changed imported record IDs to the independent `encyclopedia-v13-###` namespace; no old-ID migration is required.
- Added a one-time clean-baseline reset for stored encyclopedia package snapshots. It does not touch unrelated app data; V11 draft packages may remain.
- Kept the existing in-app JSON file picker, matrix importer, draft staging, record review, diff, and approval workflow.
- Fixed startup installation so a user-selected V13 revision remains current after app restart instead of being silently replaced by the bundled seed.
- Added regression coverage for the clean baseline and user-selected update persistence.
- Exact-main verification of these changes is pending. No APK or emulator.

## 2026-12-28 — Inline counters for expanded Daily Plan groups
- Added per-adhkar achieved counts and direct plus/minus controls inside expanded group previews.
- Mutations use the existing daily progress store, date, and group context, then refresh the dashboard.
- Group creation verifies persisted membership by reading it back and rolls back a newly created group if saving the related plan rules fails.
- A previous exact-main verification passed on workflow run `52270044378`; the latest V13-only cleanup changes still need a fresh verification.
- No APK or emulator.

## 2026-12-28 — V13 full visibility and prayer collection
- Restored every source-defined subgroup membership in the reader, landing counts, navigation, filters, reorder, and batch selection.
- Consolidated the prayer presentation into «أذكار وأدعية الصلاة»: 24 unique adhkar across six runtime subgroups.
- Runtime totals: 439 canonical records, 649 placements, 27 parent groups, and 108 subgroup IDs. Source totals remain 452 master records, 439 canonical records, 29 parent groups, and 651 membership references.
- No V13 source text or editorial status was changed.

## 2026-12-28 — Quran Reader source updates
- Kept the last readable native page visible while the next page and optional letter layer load.
- Added an explicit persisted Pages/Text mode; Pages is the default and no longer falls through to text cards during loading.
- Added native QVP magnification for expanded/focus stages and guarded deferred zoom against stale page requests.
- Actual viewport fit and gesture behavior still require physical-device validation. No APK or emulator.

## 2026-12-28 — Daily Plan and Mushaf usability corrections
- Daily Plan: returning to the View workspace now resets adhkar group expansion so every group starts collapsed.
- Daily Plan: all adhkar previews now sit inside one parent group card; members have no separate cards or navigation links. The single group action opens the complete group using its canonical, deduplicated membership.
- Mushaf: the tablet study split is shown only when a verified text package exists and the pane is actually active; otherwise the page uses the full viewport and study details fall back to a dialog.
- Mushaf: Back now unwinds selection, focus, and presentation stages before leaving the reader; explicit exit controls restore the normal reader.
- No encyclopedia V13 content, taxonomy, or memberships were changed. No APK or emulator run was requested or started.


## 2026-12-29 — Standalone Quran center discoverability
- Audited all 16 dashboard destinations against standalone navigation and confirmed each has a dedicated screen or explicit overview fallback.
- Dashboard search now matches section headings in addition to center titles/descriptions; section rows use stable keys.
- Removed a duplicate Material3 TextButton import from the standalone downloads screen.
- Exact-head CI is pending a dedicated `[verify]` commit. No APK or emulator.


## 2026-12-29 — [fix] Quran reader Kotlin compilation
- Fixed the exact CI-reported compile error in `QuranReaderSurface.kt` by removing the invalid direct import of the Compose `weight` scope extension; existing calls remain within their Row/Column scopes.
- Root failure was confirmed in both Debug and Release variants in workflow run `52517240356`; other Quran package/source verification steps in that run passed.
- Fix commit: `d9bab3a268f0581435e6d09c056dd3c4fe3d9acf`. Exact-head verification is pending. No APK or emulator.

- Exact-head verification trigger: this documentation-only commit requests Kotlin/tests/lint CI; APK and emulator gates remain off.


## 2026-12-29 — Standalone Quran host compile repair
- Corrected the compilation defects reported by exact-head run `52519696534` in the standalone Activity: Compose scope import, missing read-state variables, local-function ordering, suspend topic-link loading, dialog branch separators, and calendar destination exhaustiveness.
- Added an atomic topic deletion operation that also removes its ayah links.
- Moved the QVP word-alignment test to `:quran-reader-ui`, where the tested internal helper is defined; removed duplicate recitation catalog tests from `:androidApp` because the parser test suite is already owned by `:quran-data`.
- Implementation commit: `8528e1c880d9496f5a6098e7220922f3a8d3f83a`. This commit requests exact-head verification; no APK or emulator.



## 2026-12-29 — Standalone Quran viewport stages and compile fixes
- Fixed the two exact compiler errors from workflow run `52524435902`: suspend memorization-session loading inside a sequence lambda, and instrumentation access to the recitation partial-file promotion method.
- Reworked the reader stages: Normal keeps the full controls; Expand removes the secondary navigation and compacts the top/bottom bars; Focus hides reader chrome and keeps floating Back, page picker, settings, and search actions.
- Removed `fillHeight` from Focus because it changes printed line spacing rather than enlarging the printed page. The page now receives the maximum viewport available in each stage while preserving its native aspect and layout.
- Exact-head verification is pending. No APK or emulator.

- Exact-head verification trigger for viewport and compiler repairs; no APK or emulator.
- Added staged Back behavior from Focus to Expand to Normal before leaving the reader; Focus suppresses status chrome to maximize page area.

- Exact-head verification trigger for staged reader Back and Focus viewport cleanup. No APK or emulator.


## 2026-12-29 — [fix] Standalone Quran API 26 date conversion
- Fixed the exact lint error from workflow run `52529477188`: replaced API-34-only `LocalDate.ofInstant` with `Instant.atZone(...).toLocalDate()`, compatible with the app's API 26 minimum.
- Removed the unused `LocalDate` import. No reader layout, Quran content, or package behavior changed.
- Fix commit: `5174d4fa5821d30e3ce6cf1441c786f230553db3`. Exact-head verification pending. No APK or emulator.

- Exact-head verification trigger for the API 26 lint repair above; Kotlin/tests/lint only, no APK or emulator.

## 2026-12-29 — [fix] Expand-stage Mushaf viewport insets
- Reclaimed the available viewport in the expanded reader stage by removing redundant outer horizontal/vertical padding and reducing the retained frame inset from 3dp to 1dp.
- Normal-stage margins and Focus-stage edge-to-edge behavior remain unchanged. The printed page aspect ratio, Quran text, glyph proportions, and QVP line geometry are preserved.
- Implementation commit: `495e75cd8ff978d94eaca1207f731427610e7bd8`. Exact-head `[verify]` CI is requested by the following documentation checkpoint. No APK or emulator.

## 2026-12-29 — Standalone Quran
- Added the QuranEnc translation catalog and offline package workflow on standalone-quran-app.
- Downloads preserve original per-surah JSON and footnotes, validate 114 surahs / 6,236 Hafs ayahs, retain publisher/version metadata, and install atomically after source-version recheck.
- Exact-head CI and first full runtime download validation remain pending. No APK or emulator.

## 2026-12-30 — Tasmee ASR runtime security and package split
- Verified the existing reduced ONNX Runtime v1.28.0 ARM64 AAR from workflow run `52726323967` rather than rebuilding it. Confirmed the exact AAR size (2,014,268 bytes), SHA-256 (`633b2d79bb7f55d06487bb46083057e23156078bd61d3d0bbe174bd7cb79ea99`), Java API jar, and both required ARM64 native libraries.
- Replaced dynamic `DexClassLoader`/reflection loading with direct ONNX Runtime API usage. Added the AAR as a build-time, size- and SHA-pinned dependency so executable runtime code is packaged into the signed app, not downloaded to app-private storage.
- Changed the optional Tasmee archive to v1.1.0 and removed runtime JAR/native libraries from its builder. The installer and asset validator reject executable code in the optional archive.
- The v1.1.0 archive is not enabled until CI publishes it and its final size/SHA-256 are pinned. Exact-head Kotlin/tests/lint verification remains pending. No APK or emulator.

## 2026-12-30 — Tasmee ASR secure runtime and data-only package v1.1.0
- Reused the previously built reduced ONNX Runtime v1.28.0 ARM64 AAR (2,014,268 bytes; SHA-256 `633b2d79bb7f55d06487bb46083057e23156078bd61d3d0bbe174bd7cb79ea99`) and verified its Java API and both native JNI libraries.
- Removed downloaded executable runtime loading; the app now references ONNX Runtime directly, with the AAR downloaded and checksum-verified only during Gradle build.
- Published [Tasmee v1.1.0](https://github.com/Mohammedazizhedia/Azkar/releases/tag/tasmee-asr-package-v1.1.0), a model/text-only optional package (89,586,951 bytes; SHA-256 `bd414c1bf8b5be077d0852b10fa6da855fbe10b435a6af7cd480a12efd9964d8`). The archive was inspected and contains no JAR or native runtime files.
- Audit workflow `52780376884` passed using the existing AAR artifact. Exact-head Kotlin/tests/lint verification is the next gate. No APK or emulator.

- [verify] Exact-head Kotlin, tests, Android-test compilation and lint requested for the Tasmee runtime integration. No APK or emulator.
- Added the ONNX Runtime v1.28.0 MIT license notice to app assets. Hardened the Gradle dependency task so checksum validation cannot be skipped as up-to-date and the verified AAR is promoted atomically.

- [verify] Run exact-head Kotlin, unit-test, Android-test compilation and lint checks for all Tasmee security changes. No APK/emulator.


## 2026-12-30 — [verify] Tasmee Gradle build-script imports
- Exact-head run `52781370321` failed while compiling `quranApp/build.gradle.kts`: unresolved Java package/type references in the pinned AAR downloader task. Model audit and Quran source/package validations passed.
- Added explicit imports for `URL`, `MessageDigest`, `Files`, and `StandardCopyOption` in fix commit `9d0afd0ecf0852dea8050f596e7b5e54dac03b82`.
- This checkpoint requests exact-head Kotlin/tests/Android-test compilation/lint only; no APK or emulator.


## 2026-12-30 — [verify] Quran integrations and secure Tasmee runtime
- Exact-head run `52785314719` passed on `3fd621c97f5e0fdc3fdbf95f2640b8a1a8755c52`: Kotlin/unit tests, Android test compilation, Debug/Release Kotlin compilation, and lint. APK/emulator jobs were skipped.
- Confirmed difficult-word highlighting is connected to verified offline package data and exact QVP word keys; tap/long-press meaning lookup is connected to the same package.
- Confirmed optional QTD1 Tajweed data is parsed against the pinned Hafs edition and passed into QVP rendering; user must manually install/enable it.
- Confirmed secure Tasmee runtime integration compiles with the app-packaged ORT runtime; model data remains a manual optional download. Device inference is not yet accepted.
- Next closed stage: audit remaining Quran centers for missing integration only; no duplicate/legacy paths.


## 2026-12-30 — [verify] Tasmee download center wording
- Clarified that the optional download is model data only; the ONNX Runtime engine is already packaged in the signed app. This avoids implying that the 89.6 MB optional model archive contains or installs executable runtime code.
- Exact-head verification required; no APK or emulator.


## 2026-12-30 — [verify] Quran centers routing audit
- Audited all 16 dashboard destinations against the standalone activity router; all are explicitly routed to a dedicated or intentionally shared screen.
- Exact-head verification passed on `6b2d286bcca64aa20caace152a91e4df19a20ab3` (run `52807073587`): Kotlin/tests/lint passed; APK and emulator jobs were skipped.
- Confirmed recitation downloads remain intentionally gated on documented redistribution rights; no unlicensed audio package was enabled.


## 2026-12-30 — Standalone Quran implementation closure
- Closed the current source-level implementation pass and the 16-center routing audit on `standalone-quran-app`.
- Recorded the latest successful code verification: run `52807073587` on `6b2d286bcca64aa20caace152a91e4df19a20ab3` (Kotlin/tests/lint passed; APK and emulator jobs skipped).
- The subsequent documentation-only head `690e4033ddfe5fd288fa69f12b71eb15fba3f5b0` had push run `52834817712`, where all jobs were skipped; this is not counted as a verification pass.
- Device acceptance and recitation redistribution rights remain explicit external gates. No APK, emulator, or merge to `main`.


## 2026-12-30 — Quran statistics accuracy
- Added an exact local Tasmee attempt-count repository method, implemented directly against the complete stored history.
- Statistics now show «محاولات التسميع» and the full saved count instead of presenting the latest 500 attempts as a total.
- Exact-head verification pending; no APK or emulator.


## 2026-12-31 — Tanzil source validation made deterministic
- Fixed the CI failure caused by an expired certificate on the live Tanzil endpoint. Verification now consumes the reviewed package pinned in the workflow's read-only source checkout and validates its exact content hashes and structural coverage before publishing it.
- The optional live-source rebuild path remains available for deliberate source refreshes; routine CI no longer depends on external TLS availability.
- Exact-head Kotlin/tests/lint verification is pending. No APK or emulator.


## 2026-12-31 — Tanzil license notice validation
- Adjusted the pinned package validator to avoid brittle wording assumptions in the license notice while still requiring the notice to be present and the manifest to declare the expected Tanzil source and CC BY 3.0 license.
- Exact-head CI rerun requested; no APK or emulator.


## 2026-12-31 — Unified Android versioning and signing tracks
- Kept the repository-root `VERSION` and `BUILD_NUMBER` as the shared version source for Azkar and standalone Quran.
- Aligned standalone Quran signing inputs with the same stable Debug and Release credential names used by Azkar.
- Added a dedicated `.debug` application ID suffix for standalone Quran and CI guards that reject APK packaging without complete stable signing credentials.
- Rebuilt and validated the ONNX Runtime v1.28.0 ARM64 AAR (4,422,521 bytes; SHA-256 `959ead804315e79c63bd2fe85a832013dff0a858278c85e9bb0991f14c15edad`) and updated the Gradle pin.
- Exact-head verification and runtime audit are pending; no APK or emulator.


## 2026-12-31 — Preserve the installed standalone Quran signing identity
- Inspected the actual Build 41 APK artifact and recovered its exact package ID and signing certificate fingerprint.
- Reverted the .debug suffix to preserve package ID ai.bfb.azkar.quran.standalone.
- Added Quran-specific signing secret names and a no-APK verification gate pinned to the installed Build 41 certificate. The workflow refuses to package if the original key is missing or mismatched.
- Confirmed Azkar's existing stable Debug key separately matches its installed certificate. The two apps cannot safely share a new signing key without migrating the Quran installation once.
- No APK or emulator.


## 2026-12-31 — Quran signing key recovery gate confirmed
- CI confirmed the original Quran debug keystore secret is absent. The standalone Quran APK workflow now fails closed before packaging, and no incompatible APK is emitted.
- The Build 41 certificate fingerprint is preserved as the compatibility pin. Recovery of its private keystore or explicit approval for a one-time migration is required before another Quran APK can be built.


## 2026-12-31 — Standalone Quran visual identity and settings refresh
- Added a shared Quran visual-token palette and aligned the Material light/dark schemes with the Emerald Sanctuary direction: warm paper, emerald, matte gold, and coordinated obsidian surfaces.
- Updated the home screen, centers dashboard, study-center cards, and Mushaf reader chrome to follow theme colors; refreshed dashboard card surfaces are flat with no added shadows.
- Reorganized standalone settings into four focused sections while preserving the existing saved preferences and standalone storage boundary.
- Exact-head verification is pending. No APK or emulator.

## Signing clarification
- The standalone Quran application ID remains `ai.bfb.azkar.quran.standalone`; the earlier accidental `.debug` suffix was reverted.
- Azkar and Quran signing keys are separate today because their installed certificates differ. Do not use the Azkar key to sign a Quran update. Quran APK packaging stays blocked until its original Build 41 private keystore is recovered or a one-time migration is explicitly approved.


- [verify] Exact-head verification for the Quran visual identity/settings refresh. Run Kotlin, unit tests, Android-test compilation, Debug/Release compilation, and lint only; do not build an APK or run an emulator.

- Extended theme-aware styling to memorization practice and tafsir/translation/audio study panels; kept semantic error/success states distinct.
- [verify] Final exact-head verification for the complete Quran visual identity and settings pass. Kotlin, tests, Android-test compilation, Debug/Release compilation, and lint only; no APK or emulator.

- [verify] Final exact-head verification after the settings-label and visual identity refinements. Kotlin/tests/lint only; no APK or emulator.


## 2026-12-31 — Central Quran icon catalog
- Added a dedicated `QuranIcons.kt` catalog with stable semantic names for Mushaf, centers, content, and planning icons.
- Home-center definitions and the centers dashboard now reference catalog tokens instead of embedding icon glyphs. Replacing the artwork in one file updates all bound locations.
- Remaining screens/dialogs and replacement of temporary glyphs with vector assets remain in the icon audit roadmap.
- [verify] Verify the icon catalog and all call sites on the exact branch head. Kotlin/tests/lint only; no APK or emulator.

- [verify] Run exact-head source validation for centralized Quran icon bindings and visual/settings updates; no APK or emulator.


## 2026-12-31 — Quran icon catalog: shared navigation and settings previews
- Added the semantic `Check` vector and reusable `QuranBackAction` to the existing `QuranIcons.kt` source; no second icon source or dependency was added.
- Migrated standalone Back controls in calendar, downloads, plans, statistics, personal library, recitations, and settings to the shared vector action.
- Replaced settings theme-preview bullet/check glyphs with actual circular palette swatches and the semantic Check vector.
- Audited the remaining standalone UI/dialog files for emoji icon sets and duplicate icon libraries. The legacy Azkar-hosted reader is outside this standalone module and was not modified.
- [verify] Run exact-head Kotlin, unit tests, Android-test compilation, Debug/Release compilation, and lint only. No APK or emulator.

- [verify] Exact-head verification trigger for the shared Quran icon catalog/navigation and settings preview migration; no APK or emulator.

- Verification passed on exact head `3e8effdff8a6df601ed785182299224388960a34`: Kotlin, unit tests, Android-test compilation, lint, Quran source/package validation, and stable Debug signing-key verification. APK and emulator jobs were skipped.

- [verify] Final exact-head verification after recording the icon audit and CI result; no APK or emulator.
