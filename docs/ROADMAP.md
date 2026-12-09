> Project-wide source map, all workstreams, prompts, branches, PRs/issues and acceptance gates: [Project Memory Index](MEMORY_INDEX.md). This file remains the detailed staged product roadmap.

## Coordinator checkpoint — 2026-12-08 18:30 UTC

**Authoritative current main:** `8d315638a4c4488fa488c6fb76a5c6dc787dc692`. Product version `0.3.0-dev`; build/versionCode `10`; Debug only. No Release build is authorized.

**Scope split:** Bubble and side-curtain work (PR #31 and its related files) is owned by the user's separate conversation. This coordinator must not edit, cherry-pick, merge, or reformat bubble/curtain implementation files. Remaining Azkar work stays here: Prayer/Adhan, Mushaf, core Dhikr and Daily Plan (excluding bubble/curtain), import/editorial safety, widgets, settings, visual system, integration and QA. Avoid simultaneous edits to shared files; coordinate through PRs and exact commit evidence. No independent background agents have reported; role assignments are review responsibilities, not proof of autonomous agents.

### Verified repository position
- Prayer implementation PR #28 and integration PR #30 are merged. PR #30 merge commit: `245a46be2cf02c3f65757f02bd633170554bc382`. Prayer runtime and UX issues #10 and #27 remain open for acceptance work; do not confuse merged source with physical-device validation.
- Daily Plan/Dhikr PR #26 is merged (commit `c5465fa8d71bb7d28f30c59fe90cfbd49384027b`). Issues #23, #24 and #25 remain open for follow-up/regression/device acceptance.
- Mushaf Download Center foundation is present in main through PR #30. It is not yet a completed, live download service: production catalog/package hosting, publication credentials, optional package stores and real-device/offline acceptance remain gates. Issue #5 remains open.
- Mushaf PR #29 is closed without merge. Its branch head `a895d879e70994227bf458d17047ac63ee420d66` is not safe to merge wholesale: compared with its then-current base `01b0109b4408d4e0554d5d4dc1b91252fb7eb9f9`, it diverged by 68 commits ahead and 143 behind; current main has advanced further. Re-audit individual changes against main before any selective recovery.
- Quran catalog publishing PR #32 is open, not merged. Its PR-head workflow #1856 completed successfully. This verifies that workflow run only; it does not prove catalog publication, secret availability, an APK artifact, or device acceptance. Do not dispatch publication until the required dedicated Ed25519 secret and explicit approval are confirmed.
- Adhkar XLSX import/editorial issues #4, #8 and #12 remain open. Source-level importer support is not proof of successful Android Storage Access Framework import on Huawei/Samsung devices.
- Widget Studio issue #15, Settings Studio issue #6, visual-system issue #7 and main UX issue #2 remain open.
- `VERSION` is `0.3.0-dev`; `BUILD_NUMBER` is `10`. Preserve package identity and signing continuity. Do not create Release APKs or claim a new APK without a verified artifact from the exact current source.

### Immediate execution order
1. Reconcile main's current Mushaf Download Center implementation with PR #32; review the PR's exact diff and checks, then decide whether it is safe to integrate. Do not publish until credentials and approval are confirmed.
2. Audit Prayer/Adhan source and tests against issues #10/#27; isolate scheduling, timezone, audio and restoration gaps.
3. Audit Daily Plan/Dhikr against issues #23–25, excluding bubble/curtain-owned code.
4. Reproduce and harden multi-sheet import and malformed-content preservation (#4, #8, #11–14); retain V11 as the active encyclopedia source and never replace it with an unapproved older JSON.
5. Audit widgets, settings and visual system with explicit shared-file ownership.
6. Run exact-head CI and collect device acceptance evidence. CI is not physical-device acceptance.

**This checkpoint is a repository audit and scope clarification, not a code/build/device-validation claim.**

## Daily Plan & Dhikr — merged and CI-validated (2026-12-07)

- PR [#26](https://github.com/Mohammedazizhedia/Azkar/pull/26) was squash-merged into `main` as commit `c5465fa8d71bb7d28f30c59fe90cfbd49384027b`.
- CI run [#1776](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47894715943) passed on the PR merge ref `e819d272644d3e13e84b39d35b64f60928f5a5e0`.
- JVM unit tests: **226 passed, 0 failures, 0 ignored**. Android instrumentation Kotlin sources compiled successfully; instrumentation execution and physical device acceptance were not performed.
- Debug lint: **0 errors, 34 warnings**. Debug APK assembly, signature verification, package ID and version metadata checks passed.
- Delivered artifact: `Azkar_v0.3.0-dev_build10_debug.apk`; package ID `ai.bfb.azkar.debug`; Android versionName `0.3.0-dev-debug`; versionCode `10`.
- APK SHA-256: `e9448689fbfa8face8b0ba28e77692b3751a951f01870c39c25c60e97ef9342a`.
- Version remains **0.3.0-dev / Build 10**; Debug only. No Release APK was built.
- Issue [#25](https://github.com/Mohammedazizhedia/Azkar/issues/25) remains open only for physical phone/tablet acceptance: RTL layout, group switching/restoration, multi-step Undo, date-specific Today/Tomorrow behavior, notifications and permission/exact-alarm behavior.

## Daily Plan & Dhikr — implementation expansion (2026-12-07)

- Tracker: [Issue #25](https://github.com/Mohammedazizhedia/Azkar/issues/25) · Draft review: [PR #26](https://github.com/Mohammedazizhedia/Azkar/pull/26).
- Added in the current branch after the first CI-validated slice: system-bar background/inset ordering correction; unique undo event IDs to prevent stale snackbars reversing the wrong completion; reorder menus replacing visible up/down arrow pairs; plan-task benefit/source retention; maximum two priority Dhikr tasks per date; settings switches for normal plan reminders and optional missed-priority reminders; missed reminder scheduling 30 minutes after due time; and notification routing to Today/Tomorrow plan.
- Missed notifications use only the source's stored benefit/reference wording and do not assert a definite loss of religious reward.
- **Current branch head:** `a83ceacb5b80db70cb16f252fd1294ae346f8393` (fresh verification pending). Build #1740 succeeded on earlier checkpoint `cbca52bc81b9c5fa710b74d319d79b8b4523817d`; it is not evidence for the latest code.
- Physical device verification of system bars, reorder menus, notification delivery, and Tomorrow deep links remains pending.

## Focused workstream — Daily Plan & Dhikr (2026-12-07)

- Tracker: [Issue #25](https://github.com/Mohammedazizhedia/Azkar/issues/25), linked from master [Issue #1](https://github.com/Mohammedazizhedia/Azkar/issues/1).
- Scope is deliberately limited to parent/subgroup/individual Dhikr selection, stable-ID deduplication, Today/Tomorrow plan behavior, date-aware plan deep links, completion/undo/visibility, Dhikr toolbar clarity, and Dhikr plan reminders/achievement reporting.
- Do not change Mushaf, prayer, widgets, or unrelated settings/features in this workstream.
- Current branch: `feature/daily-plan-dhikr-experience-2026-12-07`.
- First source slice: in-session completion undo stack + visible undo action; restore completed items when reopening/changing Dhikr lists; carry the selected plan date through task navigation; clearer tomorrow-save confirmation; consolidate Dhikr toolbar controls into a labeled menu.
- **Status:** implementation in progress; automated tests, lint, instrumentation compilation, Debug APK and physical-device acceptance are pending. Do not call this work complete or distribute a build yet.

# Azkar — Execution Roadmap

> **Live interactive checklist:** [Open the master roadmap issue](https://github.com/Mohammedazizhedia/Azkar/issues/1)  
> GitHub Issue checkboxes are the authoritative interactive progress tracker. Update them as work is completed.

## Execution contract
1. Work strictly in phase order. Do not start a later phase while the current phase has open exit criteria.
2. Each implementation step must include code review, focused tests, and a GitHub commit.
3. After each step, update Issue #1, this file, `PROJECT_STATE.md`, and `docs/HANDOVER.md` with the commit/build/result.
4. Application changes require current-HEAD validation: JVM tests, lint, instrumentation source compilation/execution where available, and Debug-only APK/signature/metadata verification when the user authorizes an evaluation build. Do not generate Release APKs in the current phase.
5. CI success is not device acceptance. Never claim physical-device validation without user testing.
6. Preserve all user data and the existing Debug signing continuity; do not advise uninstalling before data backup.

## Current execution position

| Field | Current value |
|---|---|
| Active phase | P0 — Importer reproduction and Prayer/Adhan runtime validation; current HEAD is not CI-verified |
| Next phase | 1 — Reading and counter experience |
| Last verified evaluation build | [Android Build #1325](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47672548672) |
| Verified build source | `24fcb2c7bf67748a2b81ea38a70761750b65c8c5` (not current HEAD) |
| Roadmap tracker | [Issue #1](https://github.com/Mohammedazizhedia/Azkar/issues/1) |

## New user-experience priority

A dedicated UX/UI redesign issue now governs the app-wide usability correction before feature expansion: [Issue #2 — UX/UI Rework](https://github.com/Mohammedazizhedia/Azkar/issues/2). It covers navigation, prayer dashboard, typography controls, Settings Studio, editable/reorderable adhkar, compact layouts, accessibility, and phone/tablet acceptance. Preserve user data and all approved calm theme directions.

## Phase sequence

0. **Baseline and validation** — close current CI, verify signed artifacts, record exact SHA and test results.
1. **Reading and counter** — visual acceptance, focus mode, progress preservation, selection, groups/export/share, favorites, notes, trash.
2. **Home and daily plan** — simplify dashboard, preserve date/progress/prayer, deliver a truthful daily-plan view.
3. **Content and groups** — complete custom-group lifecycle, safe import/export, DRAFT/review/approval/rollback safeguards.
4. **Settings, themes, accessibility** — reorganize settings, validate repetition defaults, theme contrast, RTL and accessibility.
5. **Prayer and widgets** — opt-in location, prayer-time accuracy disclosures, independent widgets, resize/refresh and tablet acceptance.
6. **Quran and supporting features** — last-position recovery, licensed content, explicit scope for incomplete features.
7. **Quality, security and performance** — permissions, local data, lifecycle, performance, accessibility and error handling.
8. **Release and handoff** — versioning, signed APK verification, upgrade/data-retention test, device acceptance, release notes and tag.

## Current work log

| 2026-12-07 | Located exact V10 workbook in Dropbox; importer source already supports V10 structure. Actual Android SAF import/DRAFT staging still pending. | Source checkpoint `ea25f913`; workbook modified 06:30 UTC | Located; not yet device-validated |

| Date | Work | Commit / build | Status |
|---|---|---|---|
| 2026-12-06 | Current source checkpoint and test additions | `e8442497`; Actions #47698092501 skipped | No current-HEAD tests/build evidence; Debug-only evaluation build not dispatched |

**Rule:** This file is a concise status mirror. The detailed interactive checklist, completion boxes, and phase gates live in [Issue #1](https://github.com/Mohammedazizhedia/Azkar/issues/1).

## Additional UX acceptance criteria — 2026-12-05
- Adhkar navigation is hierarchical and progressive: root → main groups → expandable subgroups → adhkar. The catalogue must not appear as one huge default list.
- Dense prayer/settings/adhkar surfaces use compact content-first layouts, progressive disclosure, and accessible expand/collapse controls; swipe is supplementary and must not conflict with scroll or counter gestures.
- Visual hierarchy, spacing, and effective use of screen area are functional acceptance criteria.
- Detailed checklist: [Issue #2](https://github.com/Mohammedazizhedia/Azkar/issues/2).

## UX implementation log — 2026-12-05
- Started Issue #2 with source commit `a28492922f01158488620c3bf7e6fdbb65a92475`: the adhkar home now opens on main groups, category arrows and horizontal swipe gestures expand/collapse subgroup previews, subgroup taps open their adhkar, and explicit back navigation returns one level. Favorites remain directly accessible. Existing counter/card behavior is retained.
- Validation is pending in [Android Build #1074](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47558734853). This is a first vertical slice, not completion of the overall UX redesign.
- Prayer screen compacting: secondary solar, timetable, and notification sections now use tap/swipe expand-collapse (`66df05a`).
- Settings: swipe navigation between the existing four tabs (`1dd9758`).
- These are initial source increments only; current-HEAD CI and real phone/tablet acceptance remain open.
- Favorites/back-navigation title polish: `577db3a`. Current-HEAD validation is [Android Build #1080](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47559137871), still running.


- Settings Studio increment (c855185, 3a44ad3): 80–200% font scale, six quick presets, Arabic live preview, and direct General-tab entry to Appearance Studio. CI and device acceptance pending; full Settings Studio remains open.


- Appearance Studio reorganized into four collapsible groups (theme, glass, typography, accessibility) in 21c46ece. Theme and typography open by default; other controls are progressively disclosed. CI/device acceptance pending.


- RTL pass: root Compose layout direction is now explicitly RTL; Settings Studio section headers and key controls now have meaningful icons. Test bounds updated for 80–200% scale. Current-head CI #1101 pending; device review still required.


- Follow-up `bfabf133` completes the icon pass for the remaining Appearance Studio controls (glass tuning, custom colors, motion, haptics, sound). Latest-head CI pending.


- Settings Studio typography increment: Quran text now has an independent persisted 80–200% size control and six presets, separate from adhkar and general UI scaling (`aa4e700`–`2fdb9ff`). Latest-head CI #1122 pending; tablet acceptance remains open.


### Settings Studio — Quran typography preview refinement (2026-12-05)
- The Quran preview inside Appearance Studio now uses the bundled offline Amiri Quran font (`AzkarFonts.amiriQuran`) instead of the platform default, and its preview line height is tuned for Quranic glyphs.
- This is a preview-only refinement; the persisted Quran size control remains independent from adhkar size. No religious source text or content data was changed.
- Commit: `234dab02c6d1cad453aac41cf99625335f4b0760`.
- GitHub Actions run: `47563605361` (queued at checkpoint; not yet validated). Do not mark Settings Studio complete until build, tests, and tablet acceptance pass.


## Design system increment — 2026-12-06
- Added Aurora A/B as additive theme choices and centralized legacy + new palettes in `AzkarVisualTokens.kt`.
- Hybrid design direction recorded: A screen composition and palette, B single-dhikr focus experience. This increment supplies tokens/palettes only; screen-by-screen visual redesign remains open.
- Workflow #1208 is queued after fixing the instrumentation runner's multiline shell invocation. Await CI before marking the phase gate.


## Daily-plan live task progress — 2026-12-06
- Connected the canonical live counter-progress map and current per-dhikr targets to the home daily-plan card and the full daily-plan screen.
- Each dhikr task now displays its actual count/target and a task-level progress bar; the overall plan percentage averages each task's fractional progress rather than treating every dhikr as only complete/not-complete.
- Resetting a counter to zero is reflected as 0% in the task and overall plan. Non-dhikr tasks retain their explicit completion checkbox semantics.
- Added JVM tests for partial progress, reset-to-zero, changed target handling, and non-dhikr completion.
- This increment reads existing counter state only; it does not change counter persistence or target mutation behavior. Validation is pending in the next current-HEAD workflow.


## HYBRID focus-mode visual slice — 2026-12-06
- Reworked the dedicated Focus Mode dialog to a 190dp circular progress control with a selected-theme color gradient, tappable center, decrement/increment controls, and horizontal swipe navigation between adhkar.
- The dhikr text uses the bundled offline Readex Pro font; Quran reader typography remains on the bundled Amiri Quran path.
- Aurora A now uses an opaque page background and opaque surfaces rather than the default layered glass treatment. Existing themes retain their previous glass preferences.
- This is the first HYBRID visual slice only. Main/adhkar/prayer/settings layout migration, IBM Plex Sans Arabic asset, and real-device review remain open.


## Typography follow-up — 2026-12-06
- [x] Add offline IBM Plex Sans Arabic (400/500/600/700).
- [x] Add offline Noto Naskh Arabic and Noto Kufi Arabic.
- [x] Retain existing Readex Pro and Amiri Quran fonts.
- [x] Expose independent UI and adhkar font choices in typography settings.
- [ ] Verify full JVM, instrumentation, lint, Debug APK and signed Release APK workflow after the font bundle changes.
- [ ] Review Arabic diacritic shaping, Quran text rendering and font scaling on a physical Android device.

## CI instrumentation reliability follow-up — 2026-12-06
- Run #1259 on 5af720e passed JVM tests, instrumentation compilation, lint, Debug/Release packaging, signature/metadata verification, and artifact upload. Emulator instrumentation alone timed out at the 20-minute step limit after unusually slow emulator boot; no test assertion failure was identified.
- Added scripts/run-android-instrumentation.sh for emulator boot verification and logcat capture; raised emulator boot timeout to 1200 seconds and instrumentation step timeout to 45 minutes.
- Run #1260 was skipped (intermediate commit without [build]). Run #1261 (47620294949, SHA ee48b33) is the active validation run at this checkpoint.
- Phase 0 exit gate remains open until all CI gates pass on the current source. Android BUILD_NUMBER remains 6; Actions run numbers are separate.

## UX/UI remaining work
- Continue Issue #2 after phase 0 validation: complete compact HYBRID screen layouts, prayer screen visual redesign, navigation audit, Settings Studio search/profiles/undo, safe adhkar editing/reordering, RTL/accessibility/contrast review, and physical phone/tablet acceptance.
- Keep all existing themes and data; retain current group-first adhkar navigation, daily plan, progress/counter safeguards, focus mode and offline Arabic font selections.
- Exact custom-theme source previously mentioned by the user is not in the repository/history currently available; do not recreate it by guessing.


## Regression fixes — 2026-12-06
- [x] Fix content package validator/codec mismatch for nullable batch metadata (`submittedAt`, `changeSummary`).
- [x] Align JSON schema with nullable batch metadata and add regression coverage.
- [x] Honor the full 80%–200% accessibility font scaling range and add boundary tests.
- [ ] Verify the exact latest commit through JVM tests, all Android instrumentation tests, lint, Debug/Release packaging, and signed artifact upload.
- [ ] Continue remaining HYBRID screen redesign and real-device/tablet acceptance; this checkpoint does not mark those tasks complete.


## HYBRID screen pass — 2026-12-06
- [x] Home: remove translucent secondary/tomorrow surfaces and compact the next-prayer card.
- [x] Prayer dashboard: solid next-prayer card and six-item vertical prayer-time list; preserve existing calculation and timetable logic.
- [x] Appearance Studio: solid section panels while retaining the optional glass controls.
- [ ] Validate all screens on a narrow Android phone and a tablet; verify RTL and large font sizes.
- [ ] Complete Settings Studio, adhkar accordion/focus flow QA, and widget studio.
- [ ] Verify CI on latest HEAD and publish the resulting test APK only after all required steps pass.


## Test build 7 — 2026-12-06
- `BUILD_NUMBER` is now `7` (versionName remains `0.3.0-dev`) so the next signed APK can install as an update over the prior app build.
- Current source includes the content validator fix, 80%–200% font scaling, solid HYBRID home/prayer/appearance panels, and vertical six-prayer list.
- Latest build for the exact build-7 source is Actions run #1280: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47625557017. It is in progress; no APK is available from this run yet. Do not distribute artifacts from earlier SHAs as the build-7 package.


## UI and CI stabilization — 2026-12-06
- [x] Compact Aurora A home prayer card and remove translucent treatment from tomorrow-plan and non-flat secondary surfaces.
- [x] Identify #1273 instrumentation failure as emulator system_server death, not a content assertion; reduce AVD memory and remove Google APIs image for instrumentation.
- [ ] Verify the latest workflow run with the new emulator image.
- [ ] Finish Prayer/Qibla HYBRID polish and Settings Studio, then validate RTL, phone/tablet layouts and touch targets on physical devices.


## Settings Studio polish — 2026-12-06
- [x] Add section icons and solid surfaces to Settings Studio without changing persisted settings.
- [x] Serialize same-branch Android builds and cancel superseded runs.
- [ ] Validate latest AOSP emulator run and publish latest APK artifacts.
- [ ] Complete remaining Prayer/Qibla and tablet visual acceptance.


## Executive execution directive — 2026-12-06 19:55 UTC
User authorization: close only work that has passed its acceptance gate; continue remaining workstreams in parallel under central integration. Implementation alone is not acceptance. Keep importer, Quran, prayer/Adhan, settings, visual UX, security, and HarmonyOS gates open until their evidence is recorded. Preserve 0.3.0-dev / build 10; no APK build is authorized by this directive.


## Prayer bundle + Dhikr navigation additions — 2026-12-08

- Daily Plan prayer bundle now explicitly includes Adhan response, the post-Adhan dua asking Allah for Al-Wasilah, and after-prayer adhkar linked to canonical Azkar records.
- The current Library content source `azkar-encyclopedia-v10_2.source.json` contains an `أذكار الصلاة` category (14 records per indexed metadata) with source/reliability fields; use its canonical records rather than copying dhikr text into Prayer. Audit individual source/count fields before surfacing them.
- The Adhan-response and post-Adhan Al-Wasilah dua were not found in the Dropbox Elmoshaf folder or the searched V10_2 snippets; do not assume they are already present. Source and verify these texts before adding content.
- User-reported Dhikr task navigation issue is separately tracked in Issue #24: tapping a saved plan item must open the selected normal Dhikr list/session, not the plan dashboard.


## 2026-12-08 — Prayer implementation decisions

- Keep the prayer work on a dedicated feature branch until source verification is complete; do not open a pull request while the only repository PR workflow automatically builds and packages a Debug APK.
- Use Android's platform Geocoder for optional city-name lookup instead of adding a Google Play Services dependency. A selected result only fills the city label and coordinates; the user must verify the IANA time zone. Manual coordinates remain the fallback on devices without a geocoder backend.
- Treat the iqama countdown as a personal reminder based on the user's configured delay. Never represent it as the actual mosque iqama schedule.
- Friday quiet mode is opt-in and independently configurable; preserve a restoration alarm so disabling automations cannot leave Do Not Disturb active indefinitely.
- Keep Adhan recordings user-selected and local until a catalogue's redistribution licences and attribution are verified. No unverified audio source is bundled.
- Keep the after-Adhan supplication in a sourced reminder card; do not duplicate it into the canonical adhkar dataset without the separate content-integrity review.


## 2026-12-08 — Prayer + Mushaf integration

- Daily Plan prayer tasks are now selectable per prayer and subtask and are linked to the saved prayer-accountability records.
- Prayer location presets are stored locally and can be selected or deleted; global search and timezone validation remain available.
- Download Center has signed catalog parsing, WorkManager lifecycle, integrity checks, package metadata, installed-package management, and ZIP import integration.
- Optional Quran content categories remain disabled until separately licensed package stores and readers exist.
- CI verification must not build an APK. Release-signed test APK is manual-only and uses the existing release keystore secrets.
- Combined CI and device verification remain pending; no APK has been generated from the integration branch.


## Verified execution update — 2026-12-08 18:46 UTC

- **XLSX fail-closed repair merged:** PR #34 merged as `8e5f94eb2a51185a29607de08db2ded32b08b6e9` after exact-head CI #1865 passed Kotlin compilation, JVM tests, Android test compilation and lint. Added worksheet-specific failure for missing headers, missing count/benefit/source columns and empty eligible category sheets. No APK was built. Issues #4 and #12 remain open for actual workbook import through Android SAF and Huawei/Samsung device acceptance.
- **Quran catalog publishing:** PR #33 remains draft. Exact-head CI #1864 passed catalog builder/signature tests, Tanzil package validation, JVM tests, Android test compilation, Kotlin compilation and lint. The APK job was skipped. No signing secret was accessed and no catalog was published.
- **Quran wird widget:** PR #35 remains draft and exact-head CI is pending. It adds a Glance element backed by the existing date-keyed DailyPlanStore, with exact task-ID matching and no inferred page range or second progress store.
- **Prayer/Adhan:** source audit is documented in issue #10. Multi-city/season official fixtures and physical Huawei/Samsung alarm/audio evidence remain outstanding.
- **Daily Plan/Dhikr:** stable-ID multi-select and deduplication exist. Mixed-category plan-session navigation remains incomplete because the current MainActivity callback opens one item's original category/subgroup rather than all selected date-plan Dhikr IDs. This shared-file change is held until the separate Bubble/Curtain conversation's ownership window is clear.
- **Scope boundary:** Bubble and side-curtain implementation remains with the user's separate conversation. Do not modify its files here.
- **Version/build:** preserve `0.3.0-dev` / build `10`; Debug only. No APK or Release artifact was created in this batch.
- **No PR other than #34 was merged in this batch.** No physical-device acceptance is claimed.


## 2026-12-08 — Adhkar Experience Redesign
- Approved decisions and phase plan: docs/ADHKAR_EXPERIENCE_REDESIGN_ROADMAP.md.
- P0 audit completed at source-inspection level: global drawer scope, transient completion undo, separate trash store, existing category/dhikr ordering repository, source repetition mapping and Quran-aware renderer identified.
- P1 first coding slice authored: visibility history domain model, SharedPreferences repository and unit tests. UI wiring and test execution remain open.
- Continue on feature/adhkar-experience-redesign-2026-12-08; do not merge or build an APK until exact-head validation.

- P1 implementation slice is now wired to the Adhkar UI: persistent HIDE/SHOW_ALL events, Show All per current collection, sequential Undo, and history dialog. Full validation remains open.
- P2 first safety slice: drawer gesture and visible trigger are route-gated to Adhkar only. Full hierarchy, visual redesign, responsive width and drag reorder remain open.

- P2 partial: Adhkar-only route gating, 340dp drawer width cap, expandable subgroup accordions and nested dhikr entries are implemented. Drag-and-drop ordering, category-level accordion polish, semantic icon set and visual card redesign remain open.

- P2 partial expanded: drawer is Adhkar-only, route-gated, compact, hierarchical (category → subgroup → dhikr), uses semantic icons and has drag handles for category/dhikr ordering. Visual acceptance and actual drag gesture QA remain open.

- P3 partial: shared top bar, count subtitle readability and four-action menu trigger refined. Device review and full screen-by-screen bar audit remain open.
- P4 partial: app-level clock format and 0–100% opacity controls are implemented; visual gradient color pickers replace primary HEX entry. Settings migration, test execution and visual QA remain open.


## 2026-12-08 — Settings UI integration checkpoint
- Added `AdhkarExperienceSettingsSection.kt` and connected it to the existing Settings dialog as a dedicated “الفقاعة والستارة” section.
- Added persisted controls for bubble master visibility, in-app/external modes, lock-screen request, 0–100 opacity, size, duration, palette presets, motion, haptics, sound, morning/evening/prayer triggers and quiet-hours toggle.
- Added persisted curtain controls for master visibility, right/left edge activation, optional hamburger visibility, List/compact-list/Grid modes, icon/label visibility, width, icon size and reduced motion.
- Added independent persisted controls for both hidden-item restoration policies.
- Updated defaults to reflect the user's approved everywhere + lock-screen request preference; bubble master switch remains off until explicitly enabled.
- Corrected curtain access-method validation so disabling every entry method also disables the curtain; re-enabling without a configured access method restores right-edge access.
- Source is committed to the feature branch. The Settings UI does not yet drive the live bubble renderer or runtime curtain gestures; scheduling and automatic restore execution are not wired.
- No exact-head Gradle tests, Android compile, lint, CI, APK or device verification is claimed yet.


## 2026-12-08 — Runtime curtain preference integration
- Main Adhkar navigation now reloads curtain preferences when Settings closes.
- Curtain master visibility now gates drawer gestures; hamburger trigger is hidden by default and appears only when its independent preference is enabled.
- Applied configured drawer width, icon visibility/size and label visibility to the Adhkar drawer.
- Kept the standard RTL edge gesture for the right edge and added a left-edge horizontal-swipe recognizer, gated by the Adhkar route and left-edge preference.
- Entry-method validation prevents an enabled curtain from becoming unreachable; disabling the last configured access method disables the curtain.
- Grid-card rendering is still pending: its preference is persisted, but the live drawer remains list-based. Full density application and gesture conflict QA are also pending.
- Bubble rendering/overlay/schedule delivery and automatic hidden-restore execution remain open. No latest-head Gradle, Android compile, lint, CI, APK or device validation is claimed.


## 2026-12-08 — Canonical category display aliases
- Added an edit-name action to each Adhkar category's existing options menu.
- Saving a category name writes a user-owned display alias under a separate preference key; it does not mutate source category titles, canonical content, IDs or citations.
- Added “استعادة الاسم الأصلي” to remove the alias and restore the source label.
- Drawer category labels and the Adhkar top-bar title now resolve the alias. Custom user-created group rename remains available through the existing group editor.
- Alias persistence/UI tests and phone/tablet validation remain pending; this code has not been compiled or executed by Gradle yet.


## 2026-12-08 — Automatic hidden restoration and curtain Grid
- Wired the two persisted hidden-restoration policies into Adhkar collection navigation.
- “Restore when leaving an incomplete category” checks the collection's saved progress against each dhikr's current target; when incomplete, it records a durable RESTORE visibility operation and restores only hidden/dismissed placements in that collection.
- “Restore when leaving and returning” tracks collections left during navigation and restores that collection on return. Home/dashboard exits are also tracked; the four home shortcuts call the same collection transition handler.
- Automatic RESTORE operations preserve the prior hidden/dismissed channels in history, so the existing one-step Undo can reverse the automatic restoration. Counter progress and Trash are not written by this path.
- Added a unit test that verifies Undo of an automatic RESTORE re-hides the exact previous placements in the original channels.
- Implemented the curtain GRID_CARDS presentation with two-column category tiles and per-tile menu actions for rename and ordered move up/down. List mode retains existing drag handles and menu; compact-list presentation remains a distinct stored preference but its density styling still needs finishing.
- Exact-head Gradle tests, Android compilation, lint, CI, APK and device validation remain pending. These changes are source-level only until the build workflow reports success.


## 2026-12-08 — In-app floating bubble renderer
- Added `DhikrFloatingBubbleOverlay.kt` and connected it to the app-level content overlay, controlled by the persisted master switch and in-app visibility preference.
- Initial renderer uses translucent multi-colour gradients, soft glass highlight/border/shadow, adjustable opacity and size, optional wind-like drift, and an expandable dhikr card sourced from the current visible adhkar.
- Single tap expands/collapses; long press triggers a scale/fade glass-pop and hides the bubble for the current app session; drag moves it and crossing the horizontal threshold docks it to the opposite edge. Haptic and click sound follow the saved toggles.
- Closing Settings reloads bubble preferences and restores a bubble dismissed during the current session when the feature remains enabled.
- This is an initial in-app renderer, not the final visual acceptance. It does not yet provide the external Android overlay service/permission flow, lock-screen behavior, schedule delivery, editable custom gradient, burst particle/glass-fragment effect, or HarmonyOS implementation.
- Build/tests/CI/APK/device verification remain unconfirmed; the PR is still draft and no Actions run exists for the current branch head.
