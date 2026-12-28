# Quran Replacement — Closed Roadmap

## Gate 0 — Discovery, current-reader completion and baseline (current)
- [x] First-pass inventory of 146 Quran-related paths, major reader/store/worker files, specs and tests.
- [x] Source-level inventory of current Mushaf foundations and major blockers (Pass 2).
- [x] Verify Penpot-ready Quran Reader board, component board, semantic tokens, Mushaf preview and approved frame asset exist.
- [x] Compare ready Mushaf projects: Quran.ws QVP, WARATTIL, Mushaf Imad and Quran for Android; record license and adoption decisions.
- [x] Lock one canonical implementation/two hosts and retain current reader as rollback.
- [x] Record Azkar existing calendar/time reuse rule and standalone calendar adapter boundary.
- [x] Define future sync scope and security boundary without implementing cloud sync.
- [x] Focused Gradle/module/dependency baseline audit; document current two-module graph and QVP dependency pin.
- [x] Trace key Azkar date/time/calendar/daily-plan integration points; document the required host adapter contract.
- [x] Inspect content branch catalogs/reports and record package IDs, versions, reported hashes, coverage and known alignment exceptions.
- [ ] Complete transitive dependency and call-site review of every Quran source/helper/resource/test/worker.
- [ ] Build complete feature parity matrix: complete / partial / hidden / broken / absent.
- [ ] Verify every QVP/QVL page package and inner asset against signed release manifest; exact 604-page inventory.
- [ ] Validate Quran text/ayah/page/word mapping, including documented segmentation exceptions.
- [ ] Recompute package hashes from actual binary bytes and verify the signed catalog cryptographically.
- [ ] Verify every tafsir/translation/word/tajweed package's edition, source, coverage, rights and offline behavior.
- [ ] Complete MP3Quran v4 rights, redirect, timing, download, offline and device audit.
- [ ] Complete Share Studio visual/functional acceptance and reflections privacy decision.
- [ ] Fix and prove normal/expanded/focus page viewport utilization on phone/tablet.
- [ ] Verify page gestures, crash paths, settings persistence, RTL, accessibility and landscape.
- [ ] Map V2 daily-plan Quran items to exact targets, session progress, completion and reminders using Azkar's existing calendar/time source.
- [ ] Define data migration and rollback for bookmarks, last position, sessions, progress, notes, awrad, khatma, settings and downloaded packages.
- [ ] Record copy/adapt/rebuild decision for each component.
- **Exit:** current Mushaf P0/P1 checks closed; signed-off feature parity, data/licenses, calendar contract and two-host architecture.

## Gate 1 — Reusable core and two hosts
- [ ] Extract platform-neutral Quran domain/validation/search/target logic into reusable Quran core.
- [ ] Define ports/adapters for calendar/time, storage, notifications, navigation, audio and downloads.
- [ ] Extract Android Quran data, page stores/installers, study packages, audio and workers into reusable modules.
- [ ] Split monolithic reader into page surface, text reader, navigation, study, audio, share and settings components.
- [ ] Azkar host calendar adapter delegates to the existing Azkar calendar/time system; no parallel calendar.
- [ ] Standalone host calendar adapter operates without Azkar runtime.
- [ ] Add Azkar integration path and standalone Android host/build task.
- [ ] Standalone host has unique app identity, storage namespace, preferences, DB and independent lifecycle.
- [ ] Both hosts use the same Quran implementation and versioned data contracts.
- [ ] Keep current Mushaf intact as rollback; do not change `main`.
- **Exit:** both hosts compile and launch independently using the same canonical Quran modules.

## Gate 2 — Mushaf parity and reading foundation
- [ ] Preserve every current Mushaf feature and behavior; fix known defects.
- [ ] Verify Quran text and complete 604-page QVP Mushaf with paired letter layers where licensed.
- [ ] Pages/Text separation and atomic page switching.
- [ ] Correct normal/expanded/focus viewport behavior on phone/tablet.
- [ ] Traditional original style default; optional Azkar 3D/ornament style.
- [ ] Search, surah/juz/hizb/page navigation, last position, bookmarks and progress.
- **Exit:** feature parity checklist passes; content/page mappings pass integrity tests.

## Gate 3 — Azkar calendar, awrad, daily plan and data continuity
- [ ] Integrate Quran awrad with existing Azkar daily plan; no duplicate Quran plan.
- [ ] Reuse Azkar's existing calendar/time/date result for all integrated schedules/reminders.
- [ ] Build awrad center: multiple plans, custom targets, multi-session progress, completion history, reports and controlled catch-up.
- [ ] Build khatma plans and connect them to actual reading sessions.
- [ ] Ensure opening a page never marks reading complete; only actual recorded progress counts.
- [ ] Migrate bookmarks, last position, sessions, progress, notes, awrad, khatma and preferences safely.
- [ ] Add tested rollback path.
- **Exit:** Azkar calendar contract, daily plan and migration acceptance pass without data loss or duplicate scheduling.

## Gate 4 — Quran encyclopedia and study
- [ ] Ayah selection, notes/reflections, multi-ayah share and preview.
- [ ] Tafsir framework and verified editions.
- [ ] Word meanings, roots, difficult words and tajweed overlays.
- [ ] Translation, i'rab/grammar, asbab al-nuzul, similar ayat and approved datasets.
- **Exit:** every dataset has provenance/license/coverage verification and correct offline behavior.

## Gate 5 — Recitation, memorization and revision
- [ ] Reader catalog and riwaya metadata.
- [ ] Playback, controls, queues/playlists, repeat, ayah and word timing when reliable.
- [ ] Download, integrity validation, storage controls and offline playback.
- [ ] Memorization/repetition and khatma workflows.
- [ ] Hide-page/hide-word/reveal-on-tap, partial masking, randomized and sequence tests.
- [ ] Audio tasmee' only with documented Arabic recognition limits; no unsupported tajweed accuracy claims.
- **Exit:** player, memorization and offline workflows pass tests without overlapping Mushaf content.

## Gate 6 — Interoperability and future sync readiness (local only)
- [ ] Stable IDs and versioned schemas for sessions, awrad, khatma, bookmarks, notes and memorization attempts.
- [ ] Append-only progress events and deterministic aggregate derivation.
- [ ] Durable local outbox-ready repository interfaces; no network sync.
- [ ] Export/import contract and migration tests.
- [ ] Conflict policy, tombstones, timezone semantics and Azkar/standalone namespace boundaries documented.
- [ ] No cloud provider/account/network transfer until separately reviewed and approved.
- **Exit:** local data model is sync-ready, fully offline, and migration/export tests pass.

## Gate 7 — Full quality gate and user acceptance
- [ ] Phone/tablet, portrait/landscape, light/dark, RTL, large-font and accessibility audit.
- [ ] Quran/data/source integrity; package install/update/remove/recovery tests.
- [ ] Compile both Azkar host and standalone host; unit tests, lint, dependency/license/security review.
- [ ] Measure startup, page rendering/navigation, memory, battery and storage.
- [ ] Device acceptance including Huawei MatePad 2023 / HarmonyOS 4.2 when authorized.
- [ ] Standalone APK produced only when explicitly requested.
- [ ] User review and explicit approval of replacement.
- **Exit:** all P0/P1 defects closed; user accepts candidate; then selectively merge approved implementation into `main`, keeping rollback until stable.

## Future Gate 8 — Optional cloud synchronization (not part of current implementation)
- [ ] Select provider only after privacy, security, cost, data residency and deletion review.
- [ ] Approve account/device-linking and opt-in UX.
- [ ] Implement encrypted, idempotent sync for reading position and sessions.
- [ ] Extend to awrad, khatma, memorization/revision, bookmarks, notes and explicitly approved Azkar progress.
- [ ] Test concurrent devices, offline conflicts, retries, restore, revocation and deletion.
- **Exit:** user can pause/revoke sync and resume on another device without losing progress.

## Operating rules
- Develop on `standalone-quran-app`; keep PROJECT_STATE, ROADMAP, CHECKPOINTS and CHANGELOG current.
- Begin every session from the latest verified checkpoint and re-check GitHub HEAD.
- Parallel work is allowed only across non-overlapping files/contracts; integrate through reviewed interfaces.
- No scope outside this closed plan without user approval.
- No APK builds, emulator sessions, or changes to `main` unless explicitly requested/approved.


## Latest execution update — Gate 0 / C2
- Source boundary review advanced; see `GATE0_DEPENDENCY_MAP.md` Pass 5 and `CHECKPOINTS.md` C2.
- Gate 0 is **not closed**. Do not start Gate 1 module extraction yet.
- Next bounded actions:
  1. Complete exhaustive source reference/resource/preference/worker registration closure.
  2. Obtain binary package payloads in a verifiable environment and recompute outer/inner hashes plus catalog signature.
  3. Resolve content rights and attribution per edition.
  4. Define the full reader preference/data migration inventory and safe standalone manifest.
  5. Then perform focused viewport/crash/gesture and daily-plan progress verification before Gate 1.


## Latest bounded execution — Gate 0 / Pass 6
- [x] Recheck both branch heads before work.
- [x] Trace reader-local preference families and identify separate Quran stores requiring migration.
- [x] Trace WorkManager request creation from Quran download and recitation dialogs to corresponding worker families.
- [x] Inspect current app manifest and QVP Gradle dependency/pinning boundary.
- [ ] Resolve GitHub compare ancestry inconsistency (ahead 49 / behind 1 but merge base equals main) with direct parent-chain evidence; no ref movement until resolved.
- [ ] Finish all preference read/write call sites, filesystem data directories, resource references, worker initialization/factory and navigation/lifecycle closure.
- [ ] Independently obtain package bytes, recompute outer/inner hashes and cryptographically verify catalog signature.
- [ ] Verify redistribution rights/attribution for each enabled content edition.
- Gate 0 remains open. No source extraction, APK, emulator, build or main update in this pass.


## Latest main sync — viewport correction
- [x] Inspect the five commits added to main after the previous baseline.
- [x] Review QVP MAGNIFY/STEPPED correction in QuranWsPageSurface.
- [x] Merge latest main into standalone-quran-app without conflicts; preserve the work branch as first parent.
- [x] Verify working branch is 55 ahead / 0 behind and differs from main only in the 13 standalone Quran documentation files.
- [ ] Await/record main's Kotlin, tests and lint check result.
- [ ] Verify actual page area, page geometry and gestures on phone/tablet portrait/landscape; source correction alone is insufficient.
- Gate 0 remains open.


## CI follow-up — separate mainline blocker
- [x] Inspect the completed main verification run and obtain the compiler diagnostic.
- [ ] Resolve DailyPlanDashboardV2Preview.kt:600:39 unresolved reference 'presentation' as a separately scoped Azkar daily-plan fix; keep it out of Quran extraction changes unless explicitly assigned.
- [ ] Re-run the no-APK verification gate after that blocker is corrected.
- [ ] Confirm QVP magnify behavior independently; current CI run did not complete Kotlin compilation.


## Latest source sync — viewport and touch-safe bars
- [x] Remove nested page insets that wasted available viewport.
- [x] Compact reader chrome while retaining usable touch sizing: top 40dp, footer 38dp, page/surah controls 34dp.
- [x] Correct Daily Plan effect key to selectedDate.
- [x] Merge latest main into standalone-quran-app; verify 68 ahead / 0 behind and docs-only delta.
- [ ] Record exact-main quality run 52310514220 after it completes; queued at last check.
- [ ] Measure real page-area utilization and verify page aspect ratio, touch targets and gestures on phone and MatePad, portrait and landscape.
- Gate 0 remains open; no APK/emulator.


## Gate 0 — storage and host boundary
- [x] Enumerate persistent page, ornament, text, tajweed, tafsir, audio, bookmark, reflection, reading-setting and download-center stores.
- [x] Identify cache-only share output and existing FileProvider path.
- [x] Record 38 reader preference keys requiring type/default-preserving migration.
- [x] Record current allowBackup=true and need for standalone-specific privacy/backup policy.
- [ ] Confirm merged manifest and AndroidX Startup/WorkManager default initialization on a real build.
- [ ] Complete full resource/lifecycle/reference closure and migration schema tests.
- [ ] Verify package payloads/signature/rights and physical-device viewport/gesture acceptance.


## Verification blocker — scope-correct daily-plan effect key
- [x] Read the exact CI compiler diagnostic and inspect the composable boundary.
- [x] Identify the correct date source exposed to the child: source?.date.
- [ ] Apply the scope-correct key LaunchedEffect(selectedWorkspace, source?.date) in the owning daily-plan source workflow.
- [ ] Rerun exact-head Kotlin, unit tests, Android test compilation and lint.
- [ ] Re-run QVP page package checks and perform physical-device viewport/gesture acceptance.
- No source patch was made in the Quran workstream.


## Latest verified checkpoint — 2026-12-28 (Pass 12)
- [x] Rechecked main and standalone branch heads.
- [x] Merged PR #251 from main into standalone-quran-app only; main was not changed by the merge.
- [x] Verified branch is 84 ahead / 0 behind; merge base equals main; only the 13 standalone Quran documentation paths differ.
- [x] Confirmed the final Daily Plan effect key on main is selectedWorkspace only; supersedes earlier selectedDate/source?.date notes.
- [x] Exact-main workflow 52311438277 passed Kotlin compilation, unit tests, Android-test compilation and lint.
- [ ] Complete source/resource/preference/worker/lifecycle closure and migration schema tests.
- [ ] Obtain and independently hash page/text/tafsir/tajweed/audio payloads; verify signatures and per-edition rights.
- [ ] Verify viewport area, page proportions, gestures and landscape on phone and MatePad.
- Gate 0 remains open. No APK, emulator, or Quran source extraction in this pass.



## Next bounded pass — Gate 0 / preference and viewport closure
- [x] Enumerate all 38 direct reader preference keys and identify the separate reading-settings/wird JSON store.
- [x] Trace stage 0/1/2 presentation flags through the Compose host and QVP surface.
- [ ] Build a complete read/write call-site matrix for all 38 keys and all separate Quran stores.
- [ ] Inspect QVP 0.11.0 layout behavior/source contract for fillHeight, MAGNIFY, fit matrix and reset semantics; do not add unsafe reflection.
- [ ] Define geometry acceptance metrics (content bounds, page aspect ratio, safe insets, width/height utilization) for phone/tablet portrait/landscape.
- [ ] Add automated geometry/contract tests where deterministic; physical device acceptance remains required for touch/gesture/rendering.
- [ ] Continue binary/signature/rights audit and merged-manifest startup verification.
- No runtime changes until the layout mechanism is proven; Gate 0 remains open.



## P0 viewport investigation — QVP 0.11.0 confirmed behavior
- [x] Verify upstream QVP 0.11.0 source tag and inspect fillHeight, MAGNIFY, fit matrix and layout conformance tests.
- [x] Confirm fillHeight affects vertical line leading only; it does not widen text or stretch glyphs.
- [x] Confirm stages 1/2 currently share MAGNIFY + fillHeight; stage 2 mainly removes frame/footer chrome.
- [ ] Add a deterministic geometry report for representative page numbers including page 1/opening, dense text pages, short pages, page 531 and final page.
- [ ] Report native content bounds, fitScale, fitX/fitY, contentW/contentH, viewport size and occupied-area ratio for phone/tablet portrait/landscape.
- [ ] Compare bordered vs borderless dress geometry; ensure no text, ornaments, ayah marks or hit areas are clipped.
- [ ] Only then implement a distinct stage-1/2 scale policy if measurements prove it necessary; retain page proportions and word/ayah interaction.



## Latest settings synchronization follow-up
- [x] Reviewed the six new mainline commits and identified the three code/test changes relevant to the standalone host.
- [x] Applied those changes selectively to standalone-quran-app.
- [x] Closed PR #252 unmerged after GitHub reported overlapping documentation conflicts; main was not changed.
- [ ] Run standalone-branch Kotlin compilation, unit tests, Android-test compilation and lint.
- [ ] Verify appearance reset defaults against initial state and persistence behavior.
- [ ] Device-check settings persistence and page 531 appearance.
- [ ] Continue viewport geometry report and Gate 0 closure.



## Tafsir preference persistence gate
- [x] Verify all five supported tafsir IDs are consistent across domain validation, repository fallback, reader package mapping and UI labels.
- [x] Add round-trip persistence coverage for all five IDs.
- [x] Add safe fallback coverage for an unsupported persisted tafsir ID.
- [ ] Run Android instrumentation test and Kotlin/lint verification on the standalone branch.
- [ ] Device-check tafsir selection, app restart, offline package lookup and edition switching.



## Tafsir package lifecycle — implementation status
- [x] Revalidate Quranpedia package integrity after process recreation before reporting installed coverage or returning commentary.
- [x] Resume immutable pinned archive downloads from a validated HTTP byte range after transient I/O interruption.
- [x] Keep final SHA-256 and package-manifest verification mandatory before atomic installation.
- [x] Add instrumentation fixtures for restart persistence and corrupted archive rejection.
- [ ] Run Android instrumentation, Kotlin compilation, unit tests and lint on the standalone branch.
- [ ] Device-check interruption/resume, cancel/restart, app process death, offline lookup, package switch, remove/reinstall and storage pressure on Huawei MatePad and phone.



## Standalone branch quality gate
- [x] Enable push-triggered `[verify]` checks for `standalone-quran-app`.
- [ ] Complete run #7216: Kotlin/unit tests, Android test compilation, debug/release lint.
- [ ] Address any CI failures before further runtime changes.
- APK packaging and emulator execution remain separate explicit gates and were not requested or run.

## Tafsir package lifecycle — verification follow-up
- [x] Correct the instrumentation-test API misuse that caused the first standalone CI failure.
- [x] Pass Kotlin compilation, JVM unit tests, Android-test compilation and lint on run #7237 (`52325872364`). Instrumentation fixtures were compiled, not executed on an emulator.
- [x] Add JVM tests for valid 206 range append and HTTP 200 restart when Range is ignored.
- [ ] Pass run #7242 (`52337272590`) on the test commit `da8ddc0dc06075704ba1df92ed308c53cd44c432`.
- [ ] Add malformed/mismatched Content-Range and interrupted-stream retention tests.
- [ ] Device-check interruption/resume, cancel/restart, process death, offline lookup, package switch, remove/reinstall and storage pressure on Huawei MatePad and phone.
- No APK or emulator unless explicitly requested.



## Gate 0 — latest execution note (2026-12-28)
- [x] Add JVM regression coverage for valid HTTP 206 append, HTTP 200 range-ignore restart, mismatched Content-Range rejection without modifying the partial file, and retention of bytes received before a transient stream interruption.
- [ ] Re-run CI against the new failure-path tests; the successful #7247 run predates these two additions.
- [ ] Continue package-byte/signature/rights evidence and full source/call-site closure. These downloader tests do not certify the remote package archives or their publishers.


## Gate 0 — source pin correction
- [x] Reconcile Quranpedia tafsir worker archive sizes and SHA-256 pins with the source branch catalog and file-size metadata.
- [x] Add a JVM regression test for all four pinned package specifications.
- [ ] Verify the updated worker and regression test in CI.
- [ ] Independently download/re-hash the archive bytes and verify signed catalog/provenance; metadata agreement is not a substitute for byte-level verification.
