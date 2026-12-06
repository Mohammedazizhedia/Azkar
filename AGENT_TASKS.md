# Azkar Agents — Active Task Board

**Repository:** https://github.com/Mohammedazizhedia/Azkar  
**Coordinator:** Central Project Manager (ChatGPT)  
**Baseline checked:** 2026-12-06  
**Current branch:** `main`  
**Current HEAD:** `65dedaa41e82367eafb9fc31d8a20040bd4c41ff`  
**Product version:** `0.3.0-dev` · **Build:** `10`

> This board defines specialist workstreams and ownership boundaries. It does not claim that independent background agents or parallel workers have been launched. Work is coordinated centrally, with separate reviews and explicit acceptance gates.

## Global rules

- [ ] Inspect existing implementation and tests before changing code.
- [ ] Preserve counters, notes, favorites, custom groups, trash, widget settings, content revisions, and existing package identity.
- [ ] Never silently alter Quranic/prophetic text, diacritics, virtues, sources, or attribution.
- [ ] Imported religious content remains DRAFT / unverified until human review.
- [ ] Keep Android evaluation output Debug-only. Do not generate Release APKs.
- [ ] Do not increment BUILD_NUMBER for documentation or source edits; increment only for an explicitly requested evaluation build.
- [ ] No build dispatch until the user requests an evaluation build.
- [ ] Do not claim device, emulator, Huawei trust, or HarmonyOS validation without evidence.
- [ ] Keep changes small, tested, and documented. Avoid concurrent edits to the large `MainActivity.kt`.

## Specialist workstreams

### A — Central Project Manager / Integrator
- [ ] Reconcile stale status fields across `PROJECT_STATE.md`, `README.md`, `docs/HANDOVER.md`, `docs/ROADMAP.md`, and `docs/RELEASE_HISTORY.md`.
- [ ] Keep this board and the master GitHub roadmap issue synchronized.
- [ ] Review cross-feature dependencies and approve integration only after tests.

### B — Content Import & Adhkar Agent — P0
- [ ] Reproduce file import with JSON, CSV, XLSX from Android SAF on Samsung and Huawei providers.
- [ ] Verify MIME type, display-name fallback, URI read access, file-size limits, Arabic UTF-8/BOM, and error visibility.
- [ ] Test real Excel/LibreOffice XLSX files, including shared strings, inline strings, blank cells, multiple worksheets, and provider variations.
- [ ] Verify imported packages stage as DRAFT and never overwrite approved content or user counters.
- [ ] Add instrumentation tests for picker-to-stage flow and error/cancel cases.
- [ ] Improve parsing off the main thread if measurements show blocking; keep UI state updates on the main dispatcher.
- [ ] Preserve all source text verbatim; do not load the user's next adhkar batch until it is supplied.

### C — Prayer & Adhan Agent — P0
- [ ] Audit the complete prayer setup flow: city, coordinates, timezone, calculation method, Asr method, adjustments, and manual fallback.
- [ ] Compare calculated times with official Egyptian city/date tables across multiple seasons and cities.
- [ ] Test alarm scheduling, exact/inexact fallback, reboot, timezone/date changes, Doze, and permission denial.
- [ ] Test selected audio URI persistence, foreground playback, stop/completion, audio focus, and per-prayer mapping.
- [ ] Keep calculations clearly labelled as estimates; do not imply official certification.
- [ ] Document HarmonyOS-native Adhan as a separate implementation.

### D — Android Architecture & Runtime Agent
- [ ] Map the 67 Kotlin production files and identify oversized presentation/state boundaries.
- [ ] Review lifecycle, state restoration, background work, exceptions, and startup behavior.
- [ ] Extract small, testable components incrementally; do not rewrite the app wholesale.
- [ ] Preserve application ID `ai.bfb.azkar` and Debug suffix `.debug`.

### E — UI/UX & Accessibility Agent
- [ ] Validate Arabic-first RTL on phone and tablet, including landscape and font scaling.
- [ ] Audit Home Studio, Daily Plan, adhkar tree, reading/counter, Settings Studio, Prayer Dashboard, and Widget Studio.
- [ ] Verify each visible control has a working action and clear feedback.
- [ ] Check contrast, touch targets, screen-reader labels, text clipping, scrolling, and empty/error states.
- [ ] Keep the approved Spiritual Futurism direction and avoid large decorative whitespace.

### F — Data Safety & Security Agent
- [ ] Inventory every persistence store and user-owned field.
- [ ] Test malformed/corrupt storage recovery without silently replacing data with empty defaults.
- [ ] Review backup policy, plaintext notes, URI permissions, imported-file limits, and logs.
- [ ] Review Android permissions and Huawei installation/signing continuity.
- [ ] Never request, expose, or commit secrets or signing material.

### G — QA & Compatibility Agent
- [ ] Review all 30 JVM test files and 15 instrumentation test files; identify missing coverage.
- [ ] Maintain a reproducible regression matrix for import, counters, groups, Daily Plan, prayer, Adhan, widgets, and settings.
- [ ] Run JVM tests, instrumentation, lint, and Debug build only when authorized.
- [ ] Separate CI evidence from real Samsung/Huawei device acceptance.

### H — HarmonyOS Feasibility Agent
- [ ] Confirm native HarmonyOS source is absent from the current repository.
- [ ] Produce a separate ArkTS/ArkUI architecture and feature parity plan.
- [ ] Do not represent Android APK compatibility as a native HarmonyOS implementation.

## Execution order and exit gates

1. **P0 — Baseline and documentation integrity:** align status to version 0.3.0-dev/build 10; preserve the known CI evidence and signing warning.
2. **P0 — File import:** reproduce the reported failure end-to-end; add tests before changing the import pipeline.
3. **P0 — Prayer and Adhan runtime:** audit scheduling/audio behavior and calculation accuracy; device checks remain explicitly pending.
4. **P1 — Core adhkar and data safety:** verify hierarchy, edits/reordering, target-count preservation, swipe-to-hide/Undo, favorites, trash, custom groups, and persistence.
5. **P1 — Home/Daily Plan and Settings Studio:** verify reminder lifecycle, exact task navigation, customization persistence, RTL, and tablet layout.
6. **P1 — Widgets and Quran:** validate multi-instance behavior, widget actions, offline content integrity, and source/licensing boundaries.
7. **P2 — Accessibility, performance, privacy/security, and compatibility:** close critical/high findings and document accepted limitations.
8. **P2 — HarmonyOS native plan:** separate ArkTS/ArkUI implementation and device test strategy.
9. **Evaluation gate:** only after user authorization, dispatch Debug-only workflow, record exact SHA, results, APK/ZIP artifacts, checksums, and signing fingerprint. Physical-device acceptance is separate.

## Verified baseline facts

- Repository is public and connected with read/write permission; default branch is `main`.
- Current HEAD is `65dedaa41e82367eafb9fc31d8a20040bd4c41ff`.
- The last verified source/build commit is `24fcb2c7bf67748a2b81ea38a70761750b65c8c5`; the eight commits between it and current HEAD changed documentation files only.
- GitHub Actions run #1325 succeeded on build commit `24fcb2c`: 151 JVM tests passed; instrumentation sources compiled; emulator execution was skipped; lint had 0 errors and 33 warnings; Debug APK, version metadata, signature verification, ZIP, and checksums were uploaded.
- Version `0.3.0-dev`; `BUILD_NUMBER=10`; Android Debug application ID `ai.bfb.azkar.debug`.
- Debug signing certificate differs from build 8. Do not assume update-over-install compatibility; do not tell the user to uninstall before backing up local data.
- Import source supports JSON, CSV, and first-worksheet XLSX; legacy `.xls` is explicitly unsupported. Android picker-to-stage flow has no dedicated instrumentation coverage in the current test tree.
- Prayer calculations are offline estimates; multi-date/multi-city official comparison and device scheduling tests remain open.
- Local Adhan audio selection/playback source exists; physical playback and alarm behavior are not verified.
- The repository contains Android Kotlin/Compose source only; no native HarmonyOS/ArkTS source was found.

## Current active item

**B-01: Reproduce and repair the reported adhkar file-import failure.**

Do not mark complete until the exact failure is reproduced or isolated, the fix has automated coverage, and a current authorized validation run passes.
