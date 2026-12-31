## 2026-12-31 — Quran navigation icon migration
- Extended the single semantic vector icon catalog into standalone app-level back navigation and Quran calendar month navigation.
- Home, centers dashboard/overview, loading fallback navigation, and calendar month controls now render the same theme-tinted vector artwork.
- Existing text labels remain for accessibility and clarity; no APK, emulator, or merge to main.
- Exact-head verification is required for commit `3b139cd` and documentation follow-up.

## 2026-12-31 — Quran vector icon foundation
- Replaced text-glyph values in the existing `QuranIcons` catalog with stable semantic IDs and added one theme-tinted Compose vector renderer; no new icon dependency or parallel catalog.
- Migrated the standalone home, center dashboard, and center overview icon call sites to the shared vector renderer. Mushaf page artwork and Quran text rendering remain untouched.
- Exact-head Kotlin, unit tests, Android test compilation, and lint are pending for this icon migration. No APK, emulator, or merge to `main`.

## 2026-12-31 — Unified multi-theme and semantic UI pass
- Confirmed one persisted `QuranAppTheme` / `QuranThemePalette` governs the standalone Quran app: 16 theme families, each with System / Light / Dark modes.
- Added centralized semantic success, warning, and danger colors to the shared palette; Tasmee status and reader completion states now follow the selected light/dark contrast instead of fixed hex colors.
- Completed the remaining center-dashboard icon bindings: Tafsir and navigation arrows now use stable `QuranIcons` tokens. Removed obsolete local theme imports from the home screen; `QuranStandaloneActivity` remains the single app-level `QuranAppTheme` entry point.
- Audited standalone home, dashboard, reader, dialogs, calendar, downloads, plans, recitations, library, statistics, and settings: application chrome uses `MaterialTheme` / shared palette. Mushaf page-paper and Tajweed content colors remain deliberately independent.
- CI before this final pass passed Kotlin, unit tests, Android test compilation, and lint on commit `a398898bd5e33d3f4adde24b368cbc5cc30b0154`; exact-head verification for this pass is pending. No APK, emulator, or merge to `main`.

## 2026-12-31 — Theme contrast and scaffold audit
- Completed the source audit of standalone Quran UI colors and replaced remaining application-chrome colors with shared Material roles.
- Dark and light palette accents were adjusted for readable text contrast while retaining each theme's intended color identity.
- Corrected the shared center scaffold background to use the theme background role rather than the foreground text role.
- Preserved semantic status colors, Tajweed/content colors, and explicit Quran paper overrides.
- Exact-head Kotlin/tests/lint verification pending. No APK, emulator, or merge to main.

## 2026-12-31 — App-wide theme rollout
- The selected 16-family theme palette now drives all standalone Quran application screens, including calendar, plan details, personal library, statistics, recitations, downloads, translation libraries, study libraries, search, bookmark/note dialogs, home, center dashboards, and reader chrome.
- Fixed remaining screen-local dark backgrounds and foreground colors by routing them through MaterialTheme color roles; semantic error/success and Quran-specific Tajweed/page content colors remain semantic/content-owned.
- The theme selector persists family and System / Light / Dark mode in the Quran-only preference namespace.
- Exact-head verification is pending. No APK, emulator, or merge to main.

## 2026-12-31 — Multi-theme integration and compile repair
- Confirmed the standalone Quran app already has one `QuranAppTheme` / `QuranThemePalette` source with 16 coordinated theme families and System / Light / Dark modes; no duplicate theme engine or parallel settings path was added.
- Theme selection remains persisted in the standalone Quran preference namespace and is intended to apply across home, centers, dialogs, reader chrome, and study surfaces. Quran page paper and Tajweed/content colors remain independent.
- Repaired missing `MaterialTheme` imports in `QuranCenterScreens.kt` and `QuranHifzPracticeScreen.kt`, the exact compile failures reported by workflow `52999772788`.
- Exact-head verification is pending after these fixes. No APK, emulator, or merge to `main`.

## Active visual system — 2026-12-31
- A single QuranAppTheme / QuranThemePalette source owns app-wide colors and selected theme state.
- 16 theme families each support System, Light, and Dark mode; selection persists in quran_standalone_theme_v1.
- All screens, dialogs, center cards, and reader chrome consume MaterialTheme or shared composable visual tokens. Quran page paper override remains a separate reader-content preference.
- Current work is on standalone-quran-app; no APK, emulator, or merge to main.

## 2026-12-31 — Exact-head verification closure
- Exact-head workflow `52896101957` passed on `40b1138a0051e69c1b81ef4bfc245ac8b79e652d`: pinned Quran source validation, QVP, Tajweed, Quranics word meanings, Tanzil offline package build/upload, unit tests, Android test compilation, Kotlin compilation, and lint all succeeded.
- APK build, emulator instrumentation, and keystore verification were skipped; no device acceptance is claimed.
- The Tasmee full-history count correction and deterministic Tanzil package validation are now CI-verified.
- Remaining acceptance gates: phone/tablet portrait/landscape validation, on-device Tasmee inference/resource profiling, and documented redistribution rights before enabling recitation downloads. No merge to `main`.

# Project State — 2026-12-28

## Source of truth
- Repository: `Mohammedazizhedia/Azkar`
- Active branch for the standalone Quran application: `standalone-quran-app` (the Azkar `main` branch is out of scope for this work).
- This file, `ROADMAP.md`, and `CHANGELOG.md` describe the current project state. No alternate encyclopedia source is active.

## Adhkar encyclopedia — V13
- Sole bundled source: `androidApp/src/main/assets/content/azkar-encyclopedia-v13.source.json`.
- Dataset identity: `azkar-encyclopedia-v13`; release version `13.0.0`; revision **16**; schema version **3**.
- Source totals: 452 master records, 439 canonical unique adhkar, 29 parent groups, 110 subgroups, 651 source membership references.
- Runtime import totals: 439 canonical records, 649 placements, 27 parent groups, 108 subgroup IDs.
- Prayer runtime collection: 24 unique adhkar across 6 subgroups.
- All source records, text, source evidence, repetition metadata, group memberships, subgroup memberships, aliases, and editorial states are retained.
- Runtime IDs use the independent `encyclopedia-v13-###` namespace. The app has no fallback to another encyclopedia dataset.
- First V13 clean-baseline initialization clears old encyclopedia package snapshots only. It does not touch Quran data, prayer data, unrelated app preferences, or other application storage.
- V11 remains a draft input only; it is not an active runtime source.

## V13 JSON update lifecycle
- The existing Content Management screen accepts a JSON file from device storage.
- Import stages a DRAFT, validates it, shows record-level review and a diff, then requires approval before activation.
- A user-selected V13 revision remains active after app restart; the bundled seed does not silently overwrite it.
- This in-app JSON import/update path does not require a new APK.

### Required update contract
- Keep `update_metadata.dataset_id` fixed as `azkar-encyclopedia-v13`.
- Keep `release_version` in the `13.x.y` family; increment `revision` monotonically from the current value **16** for every accepted update.
- Keep root `schema_version` equal to `update_metadata.schema_version`; keep `minimum_app_content_schema_version` explicit.
- Required root fields: `title`, `schema_version`, `total_unique_items`, `total_source_records`, `total_master_records`, `master_items`, `group_catalog`, `subgroup_catalog`, `update_metadata`, and `update_contract`.
- Keep canonical IDs immutable and never reuse them; append new records with the next unused integer ID. Use `duplicateOf` only for a source-supported alias with retained evidence.
- `master_items[]` is the canonical record store. Groups and subgroups are many-to-many references; do not duplicate record payloads inside groups.
- Preserve existing source text, references, count variants, group classification, and editorial evidence unless the new JSON explicitly contains an approved correction.
- Recompute all declared totals, matrix audits, subgroup coverage, and changelog entries in the same update.
- Validate schema, IDs, alias cycles, group/matrix parity, subgroup coverage, and application import before activation.
- Keep old approved revisions available for review/rollback. Never overwrite user progress during content activation.
- The JSON schema and validator are the authoritative machine-readable contract: `docs/schemas/azkar-encyclopedia-v13.schema.json` and `scripts/validate_azkar_encyclopedia_v13.py`.

## Daily Plan — current implementation
- Expandable/collapsible adhkar groups with inline item previews.
- Direct increment/decrement controls use the existing daily progress store and group/date context.
- Group creation verifies persisted membership by reading it back and rolls back a newly created group if the combined save fails.
- Exact-main verification passed: workflow run `52277090700`.
- Device acceptance remains open for group visibility, counter targets, decrement limits, persistence after reopening, and shared adhkar across groups.

## Quran Reader — current implementation
- Native Pages mode is the default; Text mode is an explicit persisted alternative.
- Presentation stages: **0 Normal** (default Hafs page fit), **1 Expand** (native magnification and reduced chrome), **2 Focus** (native magnification with the page frame removed).
- Expanded stages request QVP MAGNIFY mode and expanded line leading without changing glyph geometry. The host must not call `zoomToStep` while MAGNIFY is active: QVP's step command switches the page back to STEPPED/reflow mode. The Android host now skips that command in MAGNIFY mode.
- The page-area target is still unaccepted: stage controls/chrome and actual viewport utilization need device review; do not claim the 70% issue is solved from source inspection alone.
- During page transitions, the last complete native page remains visible until the destination page and sidecar are ready.
- The signed catalog is available at `https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/catalog.json`; its Ed25519 signature was verified against the public key pinned in Android. It lists the Hafs Quran text and the 604-page Madinah page package.
- The Madinah page archive is a one-time download of approximately 51.8 MB; after installation, page reading is offline.
- Source-level implementation and CI are complete. Actual viewport utilization, gestures, and rendering still require the user's phone/tablet review in portrait and landscape. Do not claim the screen-area target is met until that review.

## Review APK — Build 41
- Version: `13.0.0`; build: **41**; application ID: `ai.bfb.azkar.debug`.
- APK: `Azkar_v13.0.0_build41_debug.apk`; size: **35,856,177 bytes**.
- Signing certificate SHA-256: `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`.
- APK SHA-256: `a62e4c5ab461cf2a1f0ed9fa1d57915fa2b292cda44a4655459894af1776a066`.
- Build workflow run `52278536291` passed package, version, and signature verification. Exact-main code verification run `52277090700` passed unit tests, Android-test compilation, Kotlin compilation, and lint.
- The build workflow did not run tests or an emulator; the separate verification workflow passed. No emulator was run.

## Release constraints
- Do not build an APK unless explicitly requested.
- Do not run an emulator unless explicitly requested.
- Do not modify V13 content or taxonomy without a specific request.
- Keep standalone Quran work on `standalone-quran-app`; do not update `main`. Update this state, roadmap, and changelog with each meaningful milestone.

## Latest usability patch — 2026-12-28
- Daily Plan implementation commits: `2e6cf9017ab49dff550a809d1a0f35eaff914ce0` and `5b545fdf06f2f2cfe22c30f425529cc299033677`.
  - View workspace entry clears the expanded-group state.
  - All adhkar previews render inside one parent group card, with no separate member cards or links; the group-level `فتح المجموعة` action opens the complete canonical membership.
- Mushaf implementation commits: `4a3462c3bbb4f907958d8ea8eea18f61a93c60ce` and `a6e29251e8b4abba802839d91edd4fa721095950`.
  - Tablet study split requires an installed verified text package and an actually rendered study pane; otherwise the native page retains the full viewport and study details use the dialog fallback.
  - Back unwinds selection/focus/presentation states before exiting the reader; explicit focus-exit controls are visible.
- V13 source JSON, canonical records, groups, and memberships were not modified.
- Verification status: pending exact-main CI. No APK was built and no emulator was run.

## Mushaf viewport refinement — 2026-12-28
- Applied comparison-driven layout-only changes on `main`: removed redundant nested insets around the native page, reduced the reader header from 42dp to 40dp, and compacted the unified footer from 42dp to 38dp with tighter outer spacing.
- Preserved the page 531 Quran content, QVP native page renderer, green Surah header/ornament identity, and Juz/Hizb/page/Surah information.
- These changes increase the measured page viewport but are not yet device-accepted; page aspect-ratio fit and remaining width utilization must still be checked on phone/tablet in portrait and landscape.
- The latest CI failure exposed a Daily Plan `LaunchedEffect` key referencing `presentation.date` before `presentation` exists in scope. It has been corrected to key only on `selectedWorkspace`; exact-main verification is pending.
- No Quran content, V13 data, APK, or emulator state was changed.



## Standalone Quran app — center discoverability pass (2026-12-29)
- Scope remains the `standalone-quran-app` branch; this state does not describe or authorize changes to `main`.
- Audited all 16 dashboard destinations against the standalone activity routing; each destination has a concrete screen or an explicit overview fallback.
- Dashboard search now matches section headings as well as center names and descriptions, so searching by a category such as «الصوت والمكتبة» no longer hides its centers. Section list items now have stable keys.
- Removed a duplicate Material3 `TextButton` import in the standalone downloads screen.
- Exact-head CI must run with the `[verify]` commit marker; no APK or emulator is authorized.
- Remaining acceptance: inspect dashboard visibility/navigation on phone and tablet; licensed translation installer, redistribution-cleared recitation downloads, automatic Tasmee comparison, and device acceptance remain open.


## Standalone Quran — CI repair (2026-12-29)
- Starting head: `046d0ff72764d08e8b934bdcae3b92bfd0aea988`; workflow run `52517240356` failed in both Debug and Release compilation of `:quran-reader-ui`.
- Root cause from the job log: `QuranReaderSurface.kt:13` imported the Row/Column `weight` scope extension directly, which Kotlin exposes as internal. Removed the invalid import; calls remain inside their existing Row/Column scopes.
- Fix commit: `d9bab3a268f0581435e6d09c056dd3c4fe3d9acf`. Exact-head verification is pending. No APK and no emulator.
- The prior workflow's Quran catalog, Quranics V5, QVP page package, tajweed payload, tafsir archive, and Tanzil package checks passed; the failure was in Kotlin compilation.


## Standalone Quran — standalone host compile repair (2026-12-29)
- Working branch remains `standalone-quran-app`; latest implementation commit: `8528e1c880d9496f5a6098e7220922f3a8d3f83a`.
- Fixed the exact compiler findings from run `52519696534`: removed the invalid direct Compose `weight` import from the standalone activity; added the missing page-read timestamp and canonical ayah corpus state; moved the page-read recorder below its local dependencies; changed suspend topic-link counting to an explicit suspend loop; corrected two adjacent dialog branches; added atomic topic deletion with its links; mapped the calendar destination exhaustively.
- Relocated the QVP word-alignment test into `:quran-reader-ui`, where the internal alignment helper is compiled, and made the pinned QVP artifact available to that module's test classpath. Removed stale duplicate recitation catalog tests from `:androidApp`; equivalent parser coverage remains in `:quran-data`.
- This is a source repair only. Exact-head CI has not yet validated the patch. No APK and no emulator.


## Standalone Quran — compile gate repair and reader presentation stages (2026-12-29)
- Exact-head workflow `52524435902` exposed two additional compile blockers: a suspend session lookup inside a non-suspending sequence lambda in `QuranStandaloneActivity`, and an instrumentation test calling the internal `QuranRecitationLibraryStore.promotePartial` from another module.
- Replaced the sequence flattening with an explicit suspend-safe loop and exposed the validated promotion operation to the instrumentation test module.
- Updated `QuranReaderSurface` presentation behavior: Normal retains full controls; Expand hides the secondary navigation and compacts header/footer; Focus hides all reader chrome and provides floating Back, page picker, settings, and search controls.
- Focus no longer enables QVP `fillHeight`; all stages preserve the printed page layout and allow QVP to fit the actual viewport rather than changing line spacing. Stage 2 also removes outer page padding.
- Implementation is on `standalone-quran-app` only. Exact-head Kotlin/tests/lint verification is pending. No APK or emulator.
- Focus controls now use a staged Back action: Focus → Expand → Normal → exit reader. Focus also suppresses nonessential status chrome to preserve the full page viewport.


## Standalone Quran — API 26 lint compatibility repair (2026-12-29)
- Exact-head workflow `52529477188` reached Kotlin compilation and tests, but lint failed on `LocalDate.ofInstant`, which requires API 34 while the app minimum is API 26.
- Replaced it with `Instant.atZone(...).toLocalDate()` and removed the now-unused `LocalDate` import; this keeps the date label behavior while using the older supported API surface.
- Fix commit: `5174d4fa5821d30e3ce6cf1441c786f230553db3`.
- Exact-head verification is pending. No APK or emulator.

## Standalone Quran — expanded viewport refinement (2026-12-29)
- Starting point: verified reader implementation at `0c9e8ed6d6051dcaddc4170798ce7c2ee1acd152` with exact-head CI run `52543339369` successful.
- Expanded stage now removes the extra outer 5dp/4dp page inset and reduces the retained frame-to-page inset from 3dp to 1dp. Normal keeps its original margins; Focus remains edge-to-edge with no frame.
- This safely gives the native QVP page more available width and height without changing page aspect ratio, cropping Quran content, stretching glyphs, or altering the printed line geometry. Expanded stage still uses QVP native fill-height spacing.
- Implementation commit: `495e75cd8ff978d94eaca1207f731427610e7bd8`. Exact-head CI is requested separately; physical viewport measurements on phone/tablet remain open. No APK or emulator.

## 2026-12-29 — Standalone Quran project checkpoint
- Stage 1 provisional acceptance is based on successful exact-head CI run 52567320173 for 36fdb0589d0a60b29484f2e90130458d38d45ffa; physical-device acceptance remains deferred.
- Stage 2 QuranEnc translation installer has been added on standalone-quran-app; it validates full Hafs coverage and retains source edition/version/footnotes. Exact-head CI is pending.
- Tafsir offline library remains available from verified pinned packages.
- Next: finish automatic difficult-word highlighting, then complete remaining center gates. No APK/emulator.

## Standalone Quran — Tasmee runtime security migration (2026-12-30)
- Confirmed and downloaded the already-built ONNX Runtime v1.28.0 ARM64 AAR from workflow run `52726323967`, artifact `18232202361`; no new AAR build is needed. The AAR is 2,014,268 bytes, SHA-256 `633b2d79bb7f55d06487bb46083057e23156078bd61d3d0bbe174bd7cb79ea99`, and contains `classes.jar`, `libonnxruntime.so`, and `libonnxruntime4j_jni.so`.
- Replaced the downloaded-code `DexClassLoader`/reflection runner with direct `ai.onnxruntime` API calls. Runtime classes and ARM64 libraries are now intended to ship inside the signed application.
- Added a build-time Gradle dependency downloader with exact AAR size and SHA-256 checks and temporary-file promotion. It does not download runtime code on the installed device.
- Split the optional user package: v1.1.0 contains only the model and text-side data. The installer and manifest validator reject JARs, native libraries, and runtime directories. The old v1.0.0 archive is not enabled for new installation.
- Workflow run `52780376884` is validating the model and assembling/publishing the new package using the previously verified AAR artifact; it does not rebuild ONNX Runtime.
- Exact-head Kotlin/tests/Android-test compilation/lint are still pending. The package download remains disabled until its final v1.1.0 size and SHA-256 are pinned. No APK, emulator, device inference, or merge to `main`.

## Standalone Quran — Tasmee secure runtime and optional package v1.1.0 (2026-12-30)
- Previously built ORT v1.28.0 ARM64 AAR was reused, not rebuilt: source workflow run `52726323967`, artifact `18232202361`. Verified AAR size `2,014,268`, SHA-256 `633b2d79bb7f55d06487bb46083057e23156078bd61d3d0bbe174bd7cb79ea99`; verified `classes.jar`, `libonnxruntime.so`, and `libonnxruntime4j_jni.so`.
- Runtime is now a SHA/size-pinned build-time Gradle dependency in `:quranApp`; inference uses direct `ai.onnxruntime` API. The downloaded optional package contains only model/text data; extraction and manifest validation reject JAR/native/runtime files.
- Published prerelease [Tasmee v1.1.0](https://github.com/Mohammedazizhedia/Azkar/releases/tag/tasmee-asr-package-v1.1.0). Package size `89,586,951` bytes, SHA-256 `bd414c1bf8b5be077d0852b10fa6da855fbe10b435a6af7cd480a12efd9964d8`; contents independently inspected and confirmed free of runtime/JAR/native files. Contract now pins these exact values.
- Workflow run `52780376884` completed successfully: model audit, package assembly, and release publication. It reused the prior AAR artifact and did not rebuild ONNX Runtime.
- Remaining gate: exact-head Kotlin/unit tests/Android-test compilation/lint. No APK, emulator, physical-device inference, or merge to `main`.
- Included the upstream ONNX Runtime v1.28.0 MIT license notice in the app assets. The Gradle dependency task rechecks the pinned AAR on each invocation and promotes the verified temporary file with an atomic move.


## Standalone Quran — Tasmee Gradle verification repair (2026-12-30)
- Tasmee model/data package v1.1.0 and separately pinned ORT AAR are published and verified; package size/SHA-256 are pinned in the app contract.
- Exact-head verification at commit `6c283da231b62762647dd7a63a245dd6d01e5b2e` exposed a Gradle Kotlin DSL script compilation issue: Java package references in the build script were not resolved as written. The failure occurred before Kotlin compilation; no app source or model validation failure was reported.
- Added explicit imports for URL, MessageDigest, Files, and StandardCopyOption and switched the build task to those imported types. Fix commit: `9d0afd0ecf0852dea8050f596e7b5e54dac03b82`.
- Exact-head verification must be rerun on this fix. Do not mark Tasmee runtime integration complete until unit tests, Android-test compilation, Kotlin Debug/Release compilation, and lint pass.
- No APK, emulator, physical-device inference, or merge to `main`.


## Standalone Quran — verified difficult words, Tajweed, and Tasmee CI (2026-12-30)
- Exact-head run `52785314719` passed on commit `3fd621c97f5e0fdc3fdbf95f2640b8a1a8755c52`: Kotlin/unit tests, Android test compilation, Debug/Release Kotlin compilation, and lint. APK and emulator jobs were skipped.
- Difficult-word highlights are built from the verified offline package on page load/navigation. Rendering receives exact QVP word keys and exact Arabic word strings; no fuzzy text matching is used.
- Word tap/long-press resolves meanings from the same verified package; absent package prompts a manual download.
- Tajweed uses the verified QTD1 Dar al-Ma'arifa/Hafs scheme, exact edition fingerprint, and QVP word-character selectors. The optional scheme is manually installed and controlled by reader appearance settings.
- Tasmee runtime now uses direct ONNX Runtime API with app-packaged native runtime and a separately downloadable data-only model package. CI success does not prove device inference or battery/thermal suitability.
- Next: audit remaining Quran centers and close only actual integration gaps. No APK, emulator, or merge to `main` unless explicitly requested.


## Standalone Quran — center routing audit (2026-12-30)
- Audited the dashboard's 16 declared destinations against `QuranStandaloneActivity` routing. Every destination has an explicit specialized screen or a shared, intentional content-center route; no duplicate legacy screen was introduced.
- The latest exact-head Android verification passed on `6b2d286bcca64aa20caace152a91e4df19a20ab3`, run `52807073587`. Kotlin, tests, and lint passed; emulator instrumentation and APK jobs were skipped.
- Recitation download is still a rights gate, not a technical omission: no new audio package is offered for download until redistribution rights are documented. Existing local playback/streaming paths remain separate.
- Remaining acceptance is physical-device layout and ASR resource/performance testing. No APK, emulator, or merge to `main`.


## Standalone Quran — implementation closure checkpoint (2026-12-30)
- Closed the current source-level implementation and integration pass on `standalone-quran-app`; the 16-center routing audit and the reader/content/Tasmee integrations recorded above are the delivered scope of this checkpoint.
- The latest code verification remains run `52807073587` on `6b2d286bcca64aa20caace152a91e4df19a20ab3` (Kotlin, tests, and lint passed). The current documentation-only head is `690e4033ddfe5fd288fa69f12b71eb15fba3f5b0`; its push workflow `52834817712` skipped all jobs because no verification was triggered for documentation-only changes. Do not represent that run as a pass.
- Remaining items are explicitly external acceptance/rights gates, not silently marked complete: physical phone/tablet checks (portrait/landscape and reader layout), on-device Tasmee inference/resource profiling, and documented redistribution rights before enabling recitation downloads.
- No APK was built, no emulator was run, and nothing was merged to `main`. Reopen implementation only for a concrete defect or after the stated acceptance gates produce evidence.


## Statistics history count correction (2026-12-30)
- Fixed the Tasmee statistics total: it now reads the exact count of all locally saved attempts, rather than treating the most recent 500-row display/query window as the complete history.
- Added a repository count contract with an exact DataStore implementation; recent-attempt retrieval remains bounded for review screens.
- Exact-head CI is required before marking this correction verified. No APK, emulator, or merge to `main`.


## 2026-12-31 — Tanzil CI source pin reliability
- Replaced the CI-time live Tanzil fetch with the reviewed 308,299-byte Tanzil v1.1 package already pinned in the read-only content-source commit.
- Added strict ZIP member, manifest, SHA-256, ayah/surah count, page/juz/hizb coverage, and attribution checks before atomically promoting the package to the workflow artifact path.
- The live-source builder remains available for an intentional reviewed refresh; normal verification no longer depends on Tanzil TLS availability.
- Exact-head Kotlin/tests/lint verification is pending. No APK, emulator, or merge to main.


## 2026-12-31 — Tanzil license validation correction
- The first offline-package verification correctly validated ZIP size, members, manifest, both payload SHA-256 pins, and Quran structure, but exposed an overly specific wording assumption in the license-text check.
- The validator now requires a non-empty bundled license notice and verifies the exact pinned source and license identifiers in the manifest; it does not assume a particular sentence or URL formatting inside the notice.
- Re-running exact-head CI before closing this change.


## 2026-12-31 — Unified versioning and stable signing policy
- Both Android application modules read the same repository-root `VERSION` and `BUILD_NUMBER`; current values remain `13.0.0` and `41`. No independent module version counters are introduced.
- The two app IDs retain separate signing identities because the installed Quran Build 41 certificate differs from the installed Azkar certificate. Azkar uses `AZKAR_DEBUG_KEYSTORE_*`; standalone Quran uses `QURAN_DEBUG_KEYSTORE_*`.
- Azkar Debug remains `ai.bfb.azkar.debug`; standalone Quran Debug preserves the existing `ai.bfb.azkar.quran.standalone` package ID. Do not add a `.debug` suffix to the standalone Quran package. Each installed package must retain its exact signing certificate.
- CI now refuses to package Debug/Release APKs if the corresponding complete signing credentials are absent, preventing a silently generated runner-specific certificate from being distributed.
- Verified Azkar Debug keystore in run `52992563286`: certificate SHA-256 `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`, matching its installed Build 41 pin. The previous standalone Quran Build 41 APK is signed by `0ae696bef549744e0d515346c18b358f9a7ae064d5476ff9b987430850b2b2fa`; its private key is not present in the repository. Quran APK packaging is now blocked unless a `QURAN_DEBUG_KEYSTORE_*` secret matching that exact certificate is supplied. Never substitute the Azkar key.
- Tasmee ORT v1.28.0 ARM64 AAR was rebuilt and validated: 4,422,521 bytes, SHA-256 `959ead804315e79c63bd2fe85a832013dff0a858278c85e9bb0991f14c15edad`. The release publication job revalidated the archive and uploaded it to prerelease `tasmee-asr-package-v1.1.0`.
- Gradle pin updated to this exact AAR. Latest exact-head Android verification run `52992945231` is in progress; the Tasmee runtime audit for the validated AAR pin is queued in run `52992798157`.
- No APK, emulator, or merge to `main`.


## 2026-12-31 — Quran signing identity preservation correction
- Inspected the actual Build 41 standalone Quran APK artifact, not just Gradle configuration. Its package ID is `ai.bfb.azkar.quran.standalone` and its certificate SHA-256 is `0ae696bef549744e0d515346c18b358f9a7ae064d5476ff9b987430850b2b2fa`.
- Reverted the accidental `.debug` package suffix so the package ID remains update-compatible. Standalone Quran now has its own QURAN_DEBUG_KEYSTORE secret contract and certificate pin; the build workflow checks the original certificate before producing any APK.
- The previous hosted-runner default debug keystore's private key was not saved in the artifact or repository. The matching private keystore must be provided as GitHub Secrets to preserve in-place updates. If it cannot be recovered, a one-time uninstall/reinstall is unavoidable to migrate to a new stable key; future builds will then remain update-compatible.
- Azkar's existing stable key was independently verified against its installed certificate. No APK or emulator was built/run.


## 2026-12-31 — Quran signing key availability check
- Exact CI check run `52992848059` confirmed that `QURAN_DEBUG_KEYSTORE_BASE64` is not configured; the update-compatible Quran APK job was skipped after the verification gate failed. No APK was produced.
- The old Quran Build 41 private signing key cannot be reconstructed from the APK; only its public certificate is available. Preserve the current package ID and keep builds blocked until the original keystore is recovered or the user explicitly approves a one-time signing-key migration.


## 2026-12-31 — Standalone Quran visual identity and settings reorganization
- Established the shared `QuranVisualTokens` palette in the existing Quran UI theme source: Emerald Sanctuary green, matte gold, warm paper, neutral ink, and coordinated dark surfaces.
- Updated the app Material theme to use the same token source in light and dark system modes; the light palette uses `#F6F4EF` / white / emerald / gold, while dark mode uses matte obsidian surfaces and readable warm text.
- Aligned the home screen, centers dashboard, study-center cards, and Mushaf reader chrome with Material theme colors. Removed card elevation from the home/dashboard surfaces; no heavy shadows or 3D styling are introduced.
- Reorganized standalone settings into four clear sections: reading experience, Mushaf page appearance, Mushaf markers/ornaments, and notifications/permissions. Preserved existing persisted controls and the standalone-only preferences namespace.
- Settings now use the active app theme rather than a hard-coded dark screen. Existing paper presets remain white, ivory, and dark; presentation stage, zoom, tajweed, ornaments, Surah frame, and notification permission remain available.
- Source edits are committed on `standalone-quran-app`; exact-head Kotlin/tests/lint verification is pending. No APK, emulator, or merge to `main`.
- Signing gate is unchanged: Azkar and Quran retain their installed certificate identities; Quran packaging remains blocked until the original Build 41 keystore is recovered or the user explicitly approves one-time migration.

- Extended shared-theme adoption to memorization practice and tafsir/translation/audio study panels; legacy fixed color blocks and depth effects were removed from these refreshed surfaces.


## 2026-12-31 — Central Quran icon catalog
- Added `quran-reader-ui/.../QuranIcons.kt` as the single source for Quran UI icon/glyph assets. Stable semantic tokens cover core centers, content, navigation, and planning.
- Replaced literal icon glyphs in the home-center model and centers dashboard with `QuranIcons.*` references, including shared Mushaf decorative marks.
- Future icon redesigns should replace the asset value in the catalog while keeping the semantic token name stable; screens must not introduce inline icon literals.
- This is the first centralized icon-binding pass for the current home/dashboard icon inventory. Remaining screen/dialog icon usage is to be audited before calling the migration complete. No APK or emulator.


## 2026-12-31 — Quran icon catalog expansion and standalone navigation audit
- Extended the existing semantic catalog with a reusable `QuranBackAction` and a vector `Check` token; all artwork remains centralized in `QuranIcons.kt`.
- Replaced text-only Back controls across standalone calendar, downloads, both plans views, statistics, personal library, recitations, and settings with the shared catalog action.
- Replaced the settings theme-preview bullet/check characters with real circular palette swatches and the catalog Check vector.
- Audited the remaining standalone UI/dialog files: no emoji icon set or duplicate icon library was introduced. Plain-text action labels remain text controls, not substitute icon assets. The older embedded Azkar-hosted `androidApp/QuranReaderScreen.kt` is outside the standalone Quran module and was deliberately left unchanged.
- Exact-head verification is now required for these changes. No APK, emulator, or merge to `main`.

## Verification update — 2026-12-31
- Exact-head CI for commit `3e8effdff8a6df601ed785182299224388960a34` passed: stable Debug keystore/certificate verification, Kotlin compilation, unit tests, Android-test compilation, lint, and Quran content/package validations.
- Emulator instrumentation and APK jobs were skipped as intended. No APK was built and no emulator was run.
- Follow-up source audit covered all Kotlin UI sources in `quran-reader-ui` and `quranApp`: no additional emoji/icon library or duplicate icon catalog was found. The left arrow in the Tasmee mistake row is a text comparison separator and remains text.
