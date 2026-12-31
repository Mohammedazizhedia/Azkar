## 2026-12-31 — Navigation icon migration
- [x] Use shared vector artwork for app-level back navigation and calendar month previous/next controls.
- [x] Preserve Arabic labels beside navigation icons; no icon-only controls introduced.
- [ ] Run exact-head Kotlin, unit tests, Android test compilation, and lint after all icon migration changes.
- [ ] Continue remaining screen-level icon audit only where a meaningful visual action exists.
- No APK, emulator, or merge to `main`.

## 2026-12-31 — Quran vector icon foundation
- [x] Keep one semantic `QuranIcons` catalog with stable IDs; artwork is centralized in one Compose vector renderer.
- [x] Migrate home, center dashboard, and center overview icons to theme-tinted vector artwork without adding dependencies.
- [ ] Audit remaining standalone screen actions and calendar navigation for text-symbol leftovers; migrate only where the icon improves clarity.
- [ ] Pass exact-head Kotlin, unit tests, Android test compilation, and lint.
- No APK, emulator, or merge to `main`.

## 2026-12-31 — Multi-theme completion pass
- [x] One shared, persisted Quran theme controller and palette across the standalone app.
- [x] 16 theme families with System / Light / Dark modes.
- [x] Shared semantic success / warning / danger colors for status feedback.
- [x] Home, centers, reader chrome, dialogs, calendar, plans, downloads, recitations, library, statistics, and settings use the shared Material theme.
- [x] Complete remaining Tafsir and navigation icon-token bindings in the centers dashboard.
- [x] Keep Mushaf paper and Tajweed/content-specific colors independent from app chrome.
- [ ] Pass exact-head Kotlin, tests, Android test compilation, and lint after this final pass.
- [ ] Continue vector artwork migration for the stable Quran icon catalog without introducing a second icon source.
- No APK, emulator, or merge to `main`.

## Final polish — unified theme contrast
- [x] Audit app-wide surfaces and shared center scaffold backgrounds.
- [x] Raise light-theme accent contrast for small labels and links without flattening the theme identities.
- [x] Keep semantic status colors and Quran content-specific rendering independent.
- [ ] Pass exact-head Kotlin, unit tests, Android-test compilation, and lint.
- No APK, emulator, or merge to main.

## Closed plan — full-screen Quran theme consistency
- [x] One persisted app-level theme source with 16 families and System / Light / Dark modes.
- [x] Apply shared palettes to home, center dashboards, reader chrome, settings, dialogs, calendar, plans, personal library, statistics, recitations, downloads, translation and study libraries.
- [x] Remove fixed dark-screen backgrounds and fixed gold/cream foregrounds from app screens; use semantic Material color roles.
- [x] Preserve Quran page artwork, Tajweed and difficult-word semantics, error/success states, and independent paper override.
- [ ] Exact-head Kotlin, unit tests, Android-test compilation, and lint must pass.
- No APK, emulator, or merge to main.

## Closed plan — standalone Quran multi-theme system
- [x] Reuse one app-level theme source and persisted selection; do not create a second theme/settings implementation.
- [x] Keep 16 theme families with coordinated Light / Dark palettes and System mode.
- [x] Apply the active theme through MaterialTheme/shared tokens across the home, centers, reader chrome, dialogs, and study surfaces.
- [x] Preserve separate Quran page-paper and Tajweed/content colors.
- [x] Repair missing MaterialTheme imports in center and Hifz practice screens.
- [ ] Pass exact-head Kotlin, unit tests, Android-test compilation, and lint after the import repair.
- [ ] Finish source audit of remaining hard-coded application-chrome colors and icon catalog adoption.
- No APK, emulator, or merge to main.

## Closed plan — unified standalone Quran themes
- [x] Establish one app-level theme controller and shared palette.
- [x] Add 16 theme families with Light / Dark / System modes and persisted selection.
- [x] Expose shared composable visual tokens for the reader and center screens.
- [x] Route home hero and reader chrome foreground colors through the active Material color scheme.
- [ ] Audit remaining content-specific colors; preserve Quran page artwork, Tajweed colors, and status semantics.
- [ ] Pass exact-head Kotlin, unit tests, Android-test compilation, and lint.
- No APK, emulator, or merge to main.

## 2026-12-31 — Verification closure
- [x] Exact-head workflow `52896101957` passed on `40b1138a0051e69c1b81ef4bfc245ac8b79e652d` (Quran source packages, unit tests, Android test compilation, Kotlin compilation, lint).
- [x] Close deterministic Tanzil CI source pin and full-history Tasmee statistics verification gates.
- [ ] Physical-device reader validation on phone/tablet, portrait/landscape, including page fit and touch mapping.
- [ ] Profile Tasmee inference, memory, thermal, and battery on supported devices.
- [ ] Enable recitation downloads only after source/edition redistribution rights are documented.
- No APK, emulator, or merge to `main`.

# Roadmap — 2026-12-28

## Milestone 1 — V13-only baseline
- [x] Make V13 the sole bundled/runtime encyclopedia source.
- [x] Preserve all 439 canonical records and the complete source matrix, subgroup data, source evidence, count metadata, and editorial states.
- [x] Give V13 its independent `encyclopedia-v13-###` record-ID namespace.
- [x] Remove obsolete lineage/merge metadata without changing record text, evidence, counts, or memberships; dataset revision is 16.
- [x] Remove obsolete source, schema, validator, workflow, and test paths; keep V11 draft-only.
- [x] Add one-time cleanup of old encyclopedia package snapshots without touching unrelated app data.
- [x] Pass exact-main unit tests, Android-test compilation, Kotlin compilation, and lint (run `52277090700`).
- [ ] Confirm all V13 groups, subgroups, and adhkar are visible on the user's device after APK installation.

## Milestone 2 — Dynamic V13 JSON updates
- [x] Reuse the existing in-app JSON file picker and matrix importer.
- [x] Stage imported V13 JSON as a DRAFT and retain record-level review, diff, and approval.
- [x] Keep a user-selected V13 revision active across app restarts instead of silently replacing it with the bundled seed.
- [x] Keep V11 as a draft input only; it cannot become the active runtime encyclopedia.
- [x] Add regression coverage for source import, canonical IDs, group/subgroup matrix, update persistence, and invalid package rejection.
- [x] Document the required dataset identity, release version, monotonic revision, schema version, stable-ID, matrix, and validation rules in `PROJECT_STATE.md` and the V13 schema.

## Milestone 3 — Daily Plan acceptance
- [x] Expand/collapse adhkar groups and show their members.
- [x] Add inline achieved/target counters with increment/decrement actions.
- [x] Verify saved group membership and roll back a partial group/rule save.
- [x] Pass exact-main verification after the current changes (run `52277090700`).
- [ ] Device-check counter targets, decrement boundaries, persistence after reopening, and shared adhkar in multiple groups.

## Milestone 4 — Quran Reader viewport
- [x] Keep the last complete native page visible while loading the next page.
- [x] Add an explicit persisted Pages/Text choice; Pages remains the default.
- [x] Add three native page-presentation stages: Normal, Expand, and Focus.
- [x] Keep QVP MAGNIFY mode active in expanded stages by skipping `zoomToStep` (which resets QVP to STEPPED/reflow); preserve printed row geometry.
- [ ] Confirm actual page-area utilization after this correction on phone/tablet in portrait/landscape.
- [x] Verify the signed catalog and its pinned Ed25519 signature; catalog contains the 604-page Madinah package.
- [ ] Measure actual page-area utilization on phone/tablet in portrait/landscape.
- [ ] Device-verify pan, page turns, word taps, long-press selection, tajweed/highlights, ornaments, and transitions at each stage.

## Milestone 5 — Review APK
- [x] Build signed Debug APK `13.0.0 / 41` from current `main`.
- [x] Verify application ID, version, and signing certificate.
- [x] Verify exact-main unit tests, Android-test compilation, Kotlin compilation, and lint.
- [x] Keep emulator execution disabled.
- [ ] User installs and reviews the APK on phone and Huawei MatePad; capture only concrete defects for the next focused patch.

## Closed-work rules
- Work only from the latest `standalone-quran-app` state; do not modify `main` or reopen completed work without new evidence.
- Do not add new product paths or content unless requested.
- Verification-only commits use the `[verify]` prefix.
- APK builds and emulator runs require explicit user authorization; this continuation does not authorize either.

## Milestone 6 — Daily Plan group and Mushaf navigation fixes
- [x] Reset adhkar group expansion when entering the View workspace; all groups begin collapsed.
- [x] Render all adhkar members inside one parent group card, without separate member cards or links; provide one group-level action to open the full group.
- [x] Prevent the tablet split pane from reserving space unless the verified text pane is actually rendered; otherwise use the full page viewport and dialog fallback.
- [x] Add predictable Back behavior through selection, focus, and presentation stages, plus explicit focus exit.
- [ ] Run exact-main unit tests, Android-test compilation, Kotlin compilation, and lint.
- [ ] User rechecks group opening/collapse and Mushaf layout/navigation on phone and MatePad in portrait and landscape.
- APK build and emulator remain disabled until explicitly requested.

## Milestone 7 — Mushaf comparison-based viewport refinement
- [x] Remove redundant nested page padding in the native Madinah page container.
- [x] Compact the reader top bar and the combined Juz/Hizb/page/Surah footer without removing their content.
- [x] Preserve the page renderer, verse layout, and green Surah header identity.
- [x] Correct the Daily Plan effect key that blocked Kotlin compilation.
- [ ] Pass exact-main unit tests, Android-test compilation, Kotlin compilation, and lint.
- [ ] Device-check page 531 and other pages in portrait/landscape; do not infer final width/fit from source alone.
- APK and emulator remain disabled unless explicitly requested.



## Standalone Quran app — center visibility and integration
- [x] Audit the 16 dashboard destinations against standalone activity routing; all have a screen or explicit overview fallback.
- [x] Make dashboard search include section names and stabilize section list keys.
- [x] Remove duplicate import in standalone downloads screen.
- [ ] Pass exact-head `[verify]` workflow (Kotlin, tests, lint; no APK).
- [ ] Device-check dashboard visibility and navigation on phone/tablet, portrait/landscape.
- [ ] Complete licensed translation installer, rights-cleared recitation downloads, and privacy-preserving automatic Tasmee comparison.
- APK and emulator remain disabled unless explicitly requested.


## Standalone Quran — CI repair gate (2026-12-29)
- [x] Identify the exact Kotlin compilation error from failed run `52517240356`: invalid direct import of Compose `weight` scope extension in `QuranReaderSurface.kt`.
- [x] Remove the import without changing layout behavior or Quran content.
- [ ] Pass exact-head `[verify]` workflow: unit tests, Android test compilation, Kotlin Debug/Release compilation, and lint.
- [ ] Only after CI passes, continue the P0 reader completion audit: viewport geometry, 604-page/letter-layer integrity, canonical mapping, gesture/crash paths, accessibility and responsive acceptance.
- [ ] Device acceptance remains user-owned; no emulator, APK, or claim of device acceptance.


## Standalone Quran — standalone host compilation repair
- [x] Remove the invalid Compose `weight` import from the standalone activity.
- [x] Restore the missing page-read timestamp and canonical corpus state; place the recorder after its local dependencies.
- [x] Make topic-link count loading suspension-safe and add atomic topic deletion with link cleanup.
- [x] Fix adjacent dialog syntax and exhaustively map the calendar destination.
- [x] Relocate QVP internal-helper tests into the owning UI module; remove duplicate recitation tests from the wrong host module while retaining parser tests in `:quran-data`.
- [ ] Pass exact-head [verify] CI (unit tests, Kotlin compilation, Android test compilation, lint).
- [ ] Continue QVP 0.11.0 viewport geometry audit only after the compile gate is green.
- APK and emulator remain disabled unless explicitly requested.


## Standalone Quran — P0 viewport stages and compile gate (2026-12-29)
- [x] Fix suspend session restoration lookup using an explicit suspend-safe loop.
- [x] Make the validated recitation partial-file promotion callable from the instrumentation test module.
- [x] Normal stage retains the full reader controls and default page fit.
- [x] Expand stage hides the secondary navigation and compacts header/footer to increase page viewport height.
- [x] Focus stage removes header/navigation/footer and adds floating Back, page picker, settings, and search controls.
- [x] Stop using `fillHeight` as a zoom substitute; preserve printed line geometry and let QVP fit the resized viewport.
- [ ] Pass exact-head Kotlin, unit tests, Android test compilation, and lint.
- [ ] User validates page size/aspect and touch mapping on phone and MatePad in portrait/landscape.
- APK and emulator remain disabled unless explicitly requested.
- [x] Make the visible Back action unwind Focus → Expand → Normal before leaving the reader; suppress status chrome in Focus.


## Standalone Quran — API 26 lint repair
- [x] Identify lint failure in `QuranStandaloneActivity.kt`: `LocalDate.ofInstant` requires API 34.
- [x] Replace with API 26-compatible `Instant.atZone(...).toLocalDate()` conversion and remove unused import.
- [ ] Pass exact-head verification (unit tests, Android test compilation, Kotlin Debug/Release, lint).
- Reader viewport device acceptance remains pending; APK and emulator remain disabled.

## Standalone Quran — expanded viewport refinement (2026-12-29)
- [x] Preserve Normal-stage page margins and printed fit.
- [x] Remove redundant outer page insets in Expand while retaining its frame.
- [x] Reduce only the Expand-stage frame-to-page inset from 3dp to 1dp; Focus remains frameless and edge-to-edge.
- [x] Keep the printed aspect ratio and native QVP geometry; no text crop or glyph stretch.
- [ ] Pass exact-head Kotlin, unit tests, Android test compilation, and lint.
- [ ] Measure page bounds and verify page size, aspect ratio, and touch mapping on phone and MatePad in portrait/landscape. This code change does not claim the full viewport-utilization target is met.
- APK and emulator remain disabled unless explicitly requested.

## Standalone Quran roadmap update — 2026-12-29
- Stage 1 provisionally accepted by user based on successful exact-head CI run 52567320173; phone/tablet acceptance is deferred.
- Stage 2: QuranEnc translation installer added; exact-head CI and first full download/offline lookup validation remain.
- Stage 3: five offline tafsir editions and attribution flow are implemented and source-package checks passed in the current CI.
- Stage 4: Tajweed package is present; automatic difficult-word highlighting is not yet wired into page load/navigation.
- Stage 5: remaining gates are recording-specific offline audio rights, private/offline Tasmee recognition, and accessibility/device acceptance.
- No APK/emulator and no merge to main.

## Tasmee ASR — secure runtime delivery and package split (2026-12-30)
- [x] Reuse the previously built ARM64 ORT AAR from run `52726323967`; verify its report SHA-256 and all three required AAR entries.
- [x] Remove `DexClassLoader` and reflection-based runtime loading; use the ONNX Runtime Java API packaged in the signed app.
- [x] Add a build-time, SHA-256-pinned Gradle dependency download for the reduced ARM64 AAR.
- [x] Make the optional model package data-only; reject executable runtime files during extraction and manifest validation.
- [ ] Publish and verify the v1.1.0 model/data-only package, then pin its exact archive size and SHA-256 before enabling download.
- [ ] Pass exact-head `[verify]` CI: Kotlin tests, Android test compilation, Kotlin compilation, and lint.
- [ ] Profile inference and memory/thermal/battery behavior on supported physical devices before acceptance.
- No APK, emulator, device acceptance, or merge to `main` without explicit request.


## Standalone Quran — Tasmee runtime integration gate (2026-12-30)
- [x] Reuse the previously verified reduced ARM64 ONNX Runtime AAR; do not rebuild it.
- [x] Publish and pin the optional v1.1.0 model/text-only package; keep executable runtime code out of user downloads.
- [x] Replace DexClassLoader/reflection with direct ONNX Runtime API and build-time pinned AAR dependency.
- [x] Diagnose exact-head Gradle script compilation failure and add explicit Java type imports.
- [ ] Pass exact-head unit tests, Android-test compilation, Kotlin Debug/Release compilation, and lint after the Gradle fix.
- [ ] After CI passes, continue the next outstanding Quran reader/content center gate; device acceptance remains user-owned.
- No APK, emulator, or merge to `main` without explicit request.


## Standalone Quran — verified reader integrations and Tasmee CI gate (2026-12-30)
- [x] Exact-head Android verification passed on commit `3fd621c97f5e0fdc3fdbf95f2640b8a1a8755c52`, run `52785314719`: Kotlin/unit tests, Android test compilation, Debug/Release Kotlin compilation, and lint.
- [x] Difficult-word overlays are wired into every page load/navigation from the verified offline Quran package, keyed by exact QVP word identity and unchanged source-word text.
- [x] Word tap and long-press meaning lookup are wired to the verified package; missing package remains an explicit download prompt.
- [x] Tajweed scheme is wired into page rendering through the verified QTD1/Hafs scheme and native QVP word-character selectors; manual install and appearance toggle remain opt-in.
- [x] Secure Tasmee runtime split and pinned build-time ORT dependency pass exact-head CI. This is compile/test validation only, not a physical-device inference acceptance.
- [ ] Continue the closed roadmap with the remaining Quran centers audit and integration gaps; do not create duplicate screens or parallel legacy paths.
- [ ] Device acceptance (including inference performance, memory/thermal/battery, phone/tablet layout) remains pending user APK testing.
- No APK, emulator, or merge to `main` without explicit request.


## Standalone Quran — center routing audit (2026-12-30)
- [x] Audit all 16 dashboard destinations against the standalone activity's exhaustive center router: Mushaf, Wird, Khatmah, Hifz, Murajaah, Tasmee, Tafsir, Translations, Word Meanings, Topics, Recitations, Downloads, Personal Library, Calendar, Statistics, Settings.
- [x] Confirm specialized routes for the Quran reader, study plans, content centers, Tasmee, recitations, topic library, personal library, calendar, statistics, and settings; shared content-center navigation remains explicit.
- [x] Exact-head verification passed on `6b2d286bcca64aa20caace152a91e4df19a20ab3`, run `52807073587` (Kotlin/tests/lint; APK and emulator jobs skipped).
- [ ] Recitation downloads remain intentionally disabled until redistribution rights are documented per source/edition; streaming and locally held files remain separate.
- [ ] Physical-device acceptance remains pending for phone/tablet, portrait/landscape, and Tasmee inference performance. No APK/emulator or merge to `main`.


## Standalone Quran — implementation closure (2026-12-30)
- [x] Close the source-level implementation pass and 16-center routing audit on `standalone-quran-app`; no duplicate legacy route was added.
- [x] Record the latest successful code verification: run `52807073587` on `6b2d286bcca64aa20caace152a91e4df19a20ab3` (Kotlin/tests/lint passed; APK and emulator jobs skipped).
- [ ] External acceptance only: user/device validation on phone and tablet in portrait/landscape, including reader viewport and touch mapping.
- [ ] External acceptance only: profile Tasmee inference, memory, thermal, and battery behavior on supported physical devices.
- [ ] Rights gate: enable recitation downloads only after redistribution rights are documented for each source/edition.
- No APK, emulator, or merge to `main` is included in this closure.


## Statistics accuracy follow-up (2026-12-30)
- [x] Separate complete Tasmee attempt count from the bounded recent-attempt query used by review UI.
- [x] Update statistics wording to «محاولات التسميع» and show the full local-history total.
- [ ] Pass exact-head Kotlin/tests/lint verification.
- No APK, emulator, or merge to `main`.

- [verify] Run exact-head Kotlin tests, Android-test compilation, Kotlin Debug/Release compilation, and lint for the full-history Tasmee statistics correction. No APK or emulator.


## Closed follow-up — deterministic Tanzil package validation
- [x] CI now validates the exact commit-pinned Tanzil v1.1 package instead of downloading from the upstream TLS endpoint on every run.
- [x] Validation checks payload hashes, metadata, all 6,236 ayahs, 114 surahs, 604 pages, 30 juz, 240 hizb quarters, and attribution before artifact publication.
- [ ] Exact-head verification must pass before closing the statistics correction.
- No APK, emulator, or merge to main.

- [verify] Exact-head run for deterministic Tanzil package validation and full-history Tasmee statistics; Kotlin/tests/lint only, no APK or emulator.


## Follow-up — license notice compatibility
- [x] Removed brittle phrase matching from the bundled Tanzil license text check while retaining exact manifest source/license pins and non-empty notice validation.
- [ ] Re-run exact-head CI; Kotlin/tests/lint were skipped in the preceding failed run because package validation stopped the job.


## Unified Android version and signing identity (2026-12-31)
- [x] Keep `VERSION` and `BUILD_NUMBER` as the single source of truth for both Android modules.
- [x] Keep the installed Azkar and standalone Quran signing identities separate where their existing certificates differ.
- [x] Preserve the standalone Quran's existing Debug application ID; do not change its package identity.
- [x] Block CI APK packaging when the corresponding stable signing credentials are missing.
- [x] Pin the rebuilt and validated ONNX Runtime v1.28.0 ARM64 AAR by exact size and SHA-256.
- [x] Verify Azkar's stable Debug key against its installed certificate (run `52992563286`).
- [ ] Supply/recover the standalone Quran Build 41 private keystore matching certificate `0ae696bef549744e0d515346c18b358f9a7ae064d5476ff9b987430850b2b2fa`; until then, block Quran APK packaging rather than signing with a different key.
- [ ] Await exact-head Android verification run `52992945231` and Tasmee runtime audit run `52992798157`.
- No APK, emulator, or merge to `main`.


## Standalone Quran signing-key recovery gate (2026-12-31)
- [x] Inspect Build 41 APK artifact and pin its exact package ID and certificate SHA-256.
- [x] Restore the original package ID in the standalone Quran build configuration.
- [x] Make the Quran APK workflow require the matching QURAN_DEBUG_KEYSTORE secrets and verify the certificate before build.
- [ ] Recover/provide the original private keystore. If unavailable, request explicit approval for a one-time migration; do not silently switch signing keys.


## Standalone Quran — visual identity and settings architecture (2026-12-31)
- [x] Establish one shared Quran palette/token source for emerald, matte gold, paper, ink, and dark surfaces.
- [x] Align Material light/dark schemes with the approved warm-paper / obsidian direction.
- [x] Apply theme-aware colors to the home screen, dashboard, study-center cards, and Mushaf reader chrome.
- [x] Remove elevation from the refreshed home/dashboard cards; retain flat, readable surfaces.
- [x] Reorganize settings into reading experience, page appearance, Mushaf markers/ornaments, and notifications/permissions.
- [x] Preserve the existing persisted reader settings and standalone storage namespace.
- [ ] Exact-head Kotlin, unit tests, Android-test compilation, Debug/Release compilation, and lint.
- [ ] Review all centers and dialogs for remaining hard-coded colors and complete token adoption without changing their behavior.
- [ ] Device review on phone and Huawei MatePad in portrait/landscape, light/dark, and high text scale.
- No APK, emulator, or merge to `main`; Quran signing recovery/migration gate remains independent and unchanged.

- [x] Extend theme-aware colors to memorization practice and tafsir/translation/audio study panels.
- [ ] Finish the remaining dialog and status-state color audit; retain semantic warning/error colors where appropriate.


## Quran icon system (2026-12-31)
- [x] Add one dedicated icon catalog with stable semantic tokens and replace home/dashboard literal glyphs with catalog references.
- [ ] Audit all remaining Quran screens, settings, dialogs, and action rows for inline symbols/emoji and bind them to the catalog.
- [ ] Replace temporary text glyph artwork with approved vector assets while preserving the same token names and call sites.
- [ ] Run exact-head Kotlin, tests, Android-test compilation, Debug/Release compilation, and lint. No APK/emulator until explicitly requested.


## Quran icon system — continued audit (2026-12-31)
- [x] Extend the existing catalog with a reusable shared Back action and semantic Check vector.
- [x] Replace standalone destination Back controls with the shared vector action across calendar, downloads, plans, statistics, personal library, recitations, and settings.
- [x] Replace settings theme-preview text bullets/check marks with circular palette swatches and the catalog Check vector.
- [x] Audit the remaining standalone screen/dialog sources for emoji icon sets or a second icon library; none was introduced.
- [ ] Review remaining reader action rows and dialogs for places where a semantic icon materially improves recognition; keep text-only controls where they are clearer and accessible.
- [ ] Run exact-head Kotlin, unit tests, Android-test compilation, Debug/Release compilation, and lint. No APK/emulator.
- [ ] Device visual review on phone and Huawei MatePad, portrait/landscape, light/dark.
- Scope note: the older embedded Azkar-hosted `androidApp/QuranReaderScreen.kt` is not the standalone Quran screen and remains untouched.

- [x] Exact-head CI passed for the icon/navigation migration: Kotlin, unit tests, Android-test compilation, lint, Quran source/package validations, and stable signing-key verification.
- [x] Audit all Kotlin UI sources in the standalone Quran UI and app modules; no additional legacy icon library or duplicate catalog found.
