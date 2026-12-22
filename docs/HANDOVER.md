## 2026-12-22 — Refresh pinned Quranpedia package downloads

- Updated the Android download worker's pinned archive sizes and SHA-256 values for all four Quranpedia tafsir packages to match the newly published `quran-content` artifacts generated from the official manifest.
- This is required because the worker uses pinned values directly and does not read `tafsir-catalog.json`; without this update it would reject the newly published archives before installation.
- The new Ibn Kathir package is 6,236/6,236 ayahs with the exact eight supplemental references from book 136, and its archive hash/size now match the published catalog.
- No tests, emulator checks, or APK build were run.

---

## 2026-12-22 — Quranpedia manifest-based source validation

- Root cause confirmed from the failed GitHub Actions log: package generation stopped in `validate_freshness` because the global Quranpedia changes feed was truncated at its 1,000-row cap. The feed also contained changes for selected books even though their current official per-file dumps were already rebuilt and included those changes.
- Replaced the global-delta gate with authoritative per-file checks against the current Quranpedia manifest: exact file size, SHA-256, Arabic source identity, book ID, and agreement between each dump's `license.version` and manifest `built_at`. The truncated global feed is no longer treated as proof that verified official dumps are stale.
- Package provenance now records both the per-book dump build timestamp and the official manifest generation timestamp. The Android installer validates those provenance fields rather than requiring a delta-feed watermark.
- Ibn Kathir generation now requires the exact eight approved missing ayah keys and verifies that book 136 supplies non-empty text for each; it will not silently substitute additional or different verses.
- No tests, emulator checks, or APK build were run. The external-source collection workflow is the intended post-merge package-generation and publication step.
 
---

## 2026-12-22 — Ibn Kathir validation and in-reader tafsir switching

- Kept the saved default tafsir preference intact. The reader now has a separate session-only active tafsir selection; changing editions while viewing an ayah does not overwrite the saved default.
- Added the same five-edition selector to the in-reader tafsir chooser and both ayah-study layouts. Each newly opened tafsir view starts from the saved default, and the reader can switch editions without leaving the ayah.
- Corrected Ibn Kathir package validation to retain the pinned primary source book 331, supplemental source book 136, the exact eight supplemental ayah keys, Arabic/source/license checks, pinned archive SHA-256, per-surah checksums, and full coverage. Supplemental publisher/edition/editor display strings are now required to be present rather than compared against brittle hard-coded spellings.
- Replaced generic validation failures with specific messages so any remaining package mismatch identifies the failed requirement.
- No tests, emulator checks, or APK build were run.

---

## 2026-12-22 — Q3 reference and latest-main integration

- Q3 reference: branch `baseline/Q3-reference-2026-12-22`, commit `da2f7cf7dc89603e310d6b1887b39ad0d3c72fdb` (the exact main checkpoint before this integration). Keep it intact for comparison/rollback.
- Latest-main integration branch: `fix/q3-latest-main-quran-dailyplan-2026-12-22`.
- Ported only missing/non-conflicting PR #230 behavior. Newer Quran sharing syntax and optional source/license control remain unchanged.
- No automated tests were run, per user instruction. APK has not yet been built in this handover.

---

## 2026-12-22 — Quran sharing UI follow-up

- Long-press ayah actions retain the repeated “إضافة الآية التالية” flow; selected ayahs can be shared as text or image and the selection counter remains single-line.
- Text share format retains the requested braces and surah/ayah label: `{النص القرآني} [اسم السورة : رقم الآية]`.
- Share customization content is constrained to a shorter scrollable viewport so controls remain reachable; background chips scroll horizontally.
- Share preview is centered in its available area, and the card renderer calculates image height from verse/supplemental content with a 4096px safety ceiling.
- No tests were run and no APK was built.

---

## 2026-12-22 — Daily Plan Quran route and Mushaf follow-up

- Current source checkpoint: `main` at `37f5b2c1caeb08abfa7c61cd660e19c7154d5ab2` (documentation entry is committed immediately after this checkpoint).
- Mushaf footer: the Juz/Hizb card has a wider 144dp minimum and remains one non-wrapping line. Page number and Surah name retain their 3D cards.
- Ayah marker: preserve the existing green/native Quran frame and its existing customization. Do not replace it or remove its frame; the added 3D overlay remains disabled.
- Daily Plan V2: reader state initializes directly from the selected Quran target page rather than first loading the previously read page. Projected page-progress persistence now runs on IO instead of blocking the reader UI thread.
- Quran creation editor: each saved Quran item now has its own show/hide switch for its target and origin details; the overall list expand/collapse remains.
- The View → Surah → Mushaf close report is not declared fully closed without device confirmation; the route's stale-page initialization and synchronous progress write have been corrected in source.
- No tests were run and no APK was built in this follow-up. Q1 remains untouched; no new source paths were created.

---

## Handover — Build 20 candidate and emulator gate (2026-12-22)

- Build number reserved: `20`; version remains `0.3.0-dev`; package remains `ai.bfb.azkar.debug`; stable signing certificate pin is unchanged.
- Latest completed quality gate: workflow #51044987805 on exact source head `558188e580f78394569a4c30d5e4509cd0ce6cc0`. Unit tests, Kotlin debug/release compilation, Android test-source compilation, and debug/release lint all passed. That run intentionally did not produce an APK.
- Source corrections are in the existing files and include the requested header/footer hierarchy, page-number 3D card, removal of ayah-number 3D, text-share syntax, repeated next-ayah selection, one-line selection label, scrollable share controls, centered/content-sized image composition, and Quran target list in the Create editor.
- Daily Plan View → Surah → Mushaf crash remains an open runtime defect. Handoff failures are logged and guarded, but the post-mount crash is not claimed fixed without a clean emulator/device launch and user acceptance.
- This commit requests the gated emulator + Build 20 workflow. The APK must only be accepted if quality, emulator, package identity, and pinned signing checks pass.
- Q1 baseline is preserved; no new application source paths were created.

---

## Handover — Post-Build 19 acceptance corrections (2026-12-22)

- Current source: `main` at `48fd52264ac9d2fe1ec8f6127e40bb0b1994be41`.
- User-tested Build 19 feedback has been translated into source corrections: Mushaf header/footer hierarchy, page-number 3D treatment, removal of ayah 3D treatment, share-text format, long-press next-ayah selection, one-line selection label, scrollable share customization, centered/content-sized share card, and Quran list moved into the Create editor.
- The Daily Plan View → Surah → Mushaf crash is still an open runtime defect. V2 session handoff exceptions are logged and fall back to the plan, but a crash after reader mount needs device/logcat evidence and is not claimed fixed.
- Build 19 predates this source checkpoint. No APK was built in this pass.
- Next: run exact-head Kotlin/unit tests, compile Android test sources, run lint; then build only after verification is green and validate on device.

## Handover — post-Build 19 acceptance repair batch (2026-12-22)

- Current branch: `main`; latest head: `e8d4f38df032d52cfc4a10aa746f87a985e09c60`. The behavior changes are in the preceding commits; the latest adds the single-ayah preview fallback.
- Implemented in existing files only:
  - `QuranReaderScreen.kt`: removed floating/header Hizb badge and ayah-number 3D settings/overlay use; Juz + Hizb share a wider no-wrap footer card; page number is raised 3D and uses the same gold/cream framing; selection toolbar is horizontally scrollable with a one-line count and repeatable “add next ayah”; text share format updated; share studio scrolls and previews selected ayat.
  - `DailyPlanDashboardV2Preview.kt`: creation list now reads all Quran rule items from the V2 rule store, not only the current-date projection.
  - `MainActivity.kt`: guarded and logged synchronous session/route handoff failures when opening Quran from V2.
- Existing renderer already calculates image height from actual content and minimum template height; no fixed-height regression was introduced.
- No APK built. Build 19 is not a test artifact for this newer source.
- Open acceptance gate: verify exact-head compile/tests/lint, then device-check all visual/share/create/view behaviors. The reported crash after entering Mushaf from a selected Daily Plan Quran item is not declared fixed until reproduced/retested; if it persists, collect the crash stack trace/logcat.

---

## Handover — Build 19 verified (2026-12-22)

- Current source: `main` at `f40d59e23613ef31cd7f9857c08b0b19909ab350`.
- Build 19 APK-only workflow #51033612975 succeeded on the exact source head. All nine job steps passed, including stable signing-key verification, APK assembly, package/version/signature checks and artifact upload.
- Artifact: #17536488371 (`azkar-build19-debug-apk`). APK SHA-256: `db3ab6f2d8c2ca193bd58c469604986de1df181f229aeae31a6f69764bc112b6`.
- Identity: `ai.bfb.azkar.debug`, `0.3.0-dev`, build `19`; pinned signing certificate SHA-256: `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`.
- This closes the source/build gate. It does not close device acceptance: no test suite, emulator or physical device was run.
- Device checklist: Mushaf page visibility/stability; tafsir download/install; long-press Share/Listen/Note; player placement and swipe gestures; play/pause/seek/volume/reciter; 3D ayah marker toggle/depth; text/image/multi-image ZIP share and customizations.
- Q1 baseline remains untouched. No new source files or branches were created in this repair pass.

---

## Handover — Q2 final Mushaf/share pass (2026-12-22)

- QVP-backed 3D ayah medallions use canonical ayah-mark geometry and the live line matrix; settings expose an enable switch and depth control while retaining the existing marker color palette.
- Share-card height is content-driven with per-template minimums; no fixed poster height is forced for short content.
- All circular ornaments are removed from the image card.
- Text shares retain the surah/ayah reference when the Quran text toggle is off.
- Multi-card ZIP rendering receives the same customization object as preview/direct share.
- Build validation is pending on the exact latest main commit; device verification is still required.

---

## Handover — Q2 Mushaf interactions and share studio (2026-12-22)

- Source of truth: existing `main`; no branch or new source path created. Q1 baseline remains untouched.
- Tafsir: removed the invalid requirement for the license policy review date literal `2026-12-16`, which the current package generator does not put in LICENSE.txt. Archive SHA-256, source/license identity and URL, manifest fields, per-surah checksums and coverage requirements remain.
- Long press: three 3D primary actions only — Share, Listen, Note. Listen reveals the existing player and starts the selected ayah.
- Player: QVP surface observes vertical gestures without consuming them; upward swipe reveals, downward swipe hides. Reader area expands when the player is hidden.
- Header: Juz/Hizb now use a compact 3D card and existing appearance controls.
- Share: one existing dialog selects text or image, then Quran text / translation / tafsir / word meanings. Image mode includes existing template selection and preview. References use `(سورة الاسم: رقم الآية)` after the verse in Quranic brackets.
- Image card: removed the lower circle; metadata is wrapped to the content width; calculated card height adapts to content. Existing studio now offers background presets, font scale, frame thickness and top-ornament control.
- Open: independent 3D ayah numeral effect/settings and exact-head compile/device acceptance. No APK, automated tests or emulator run during this pass.

---

## Handover — Daily Plan V2 Quran consolidation and requested APK (2026-12-22)

- Source of truth: `main`. Before this consolidation, main was `58d01a4a357156c74da4a7f8d8bf2a4b5016255d`.
- Q2 Quran-reader repair branch is fully contained in main's history (main ahead by 51 commits; no Q2-only commits remain). Q1 Build 19 remains preserved at `baseline/Q1-build19-9517fa5`.
- Daily Plan V2 contains the single Quran authoring flow. Routine: daily, weekly with weekday selection, monthly with selected month days, yearly. One-time: selected date only. Optional time and optional routine end date are supported.
- Targets: Surah, Juz, Hizb, page range. Surah picker is inline/searchable; Quran package loading/page resolution is off the UI thread.
- V2 save wiring: routine -> `createRoutineRule`; one-time -> `addOneTimeRule`; both trigger projection refresh after successful save.
- Removed the unused duplicate `QuranWirdScheduleEditor.kt` and four orphaned imports from MainActivity. No duplicate screen or replacement source file added.
- Relevant commits: `394c7a900a6d70c8c61364dfa91f2ba41d3d49f1`, `b6b4b23b6eec5408a3f7ffa1d460e7d34bbcd36c`.
- **APK requested.** The final documentation commit is marked `[build-apk]` to start Build 19 APK-only workflow. Wait for successful assemble and package/version/signature checks, then attach the uploaded artifact. This workflow does not run tests or emulator.
- Device acceptance remains open for routine/one-time create-save-display, recurrence/time, Quran target opening and return navigation.

---

## Handover — Q1/Q2 Quran reader recovery (2026-12-22; no APK)

- Preserved artifact references: Q1 artifact #17480412993; earlier Q2 artifact #17515463803. No artifact was rebuilt or replaced in this pass.
- Native QVP long-press accepts multi-word selections by resolving the first selected word to its ayah; both AndroidView factory and update callbacks are aligned.

- **Q1 baseline:** Build 19 from commit `9517fa5b365d3b06b4bd71d64746455387adbff0`; successful Actions run #50901171493. Preserved on `baseline/Q1-build19-9517fa5`.
- **Q2 source:** updated Build 19 from commit `2582d79ea1b72ba0ab362bbbbeb182d12df0dcc3`; successful Actions run #50984958956. Main's current docs-only head when repair started: `f1ec2dff0b61d83ce368ff462e919abd52194940`.
- **Active repair:** `fix/Q2-quran-reader-recovery`, latest repair branch head `4408bb345462df4bd5eddee85afa0bd8312e9e11`. No changes were pushed to main and no APK workflow was triggered.
- Page inventory no longer requires both endpoint pages (1 and 604); the reader probes and loads the selected page directly.
- Player is hidden until Listen is chosen from the ayah menu; appearance settings independently control the player, page card, Quran-text card and Surah-name card. Ayah actions scroll vertically.
- Remaining source review: verify all share/export callbacks and inspect the exact final diff. Then device acceptance is still required for visible page rendering, ayah long-press, media controls/placement and independent appearance toggles.
- No APK, tests, emulator or physical-device validation were run. Do not build until the user separately asks.

---

## Handover — V2-only Daily Plan runtime cleanup (2026-12-21)

- Runtime cleanup merge commit: `94c05001453b57750c97fd92d7ab8b542ab8061f`; PR #228 merged from base `5c0c46aed5fa574f6a0623a1091d7ae2adcf4e05`.
- [PR #228](https://github.com/Mohammedazizhedia/Azkar/pull/228) is merged; cleanup branch is closed.
- The old Daily Plan dashboard UI and route are removed. Home summary, V2 deep-link resolution, reminder scheduling/receiver validation, and Quran widget progress now use V2 projections/ledgers.
- Removed V1-only month-calendar provider/source and old closure coordinator. The historical task/store model remains only because the verified migration reader needs the original serialized records; it is no longer an app-facing screen or fallback.
- Migration journal/fingerprint/readback and legacy archive compatibility remain intact; no old keys or user records were deleted or rewritten.
- No tests, APK, emulator, or physical-device validation were run. Package ID, VERSION, BUILD_NUMBER and signing remain unchanged.
- Next: continue V2 feature closure; do not build until the remaining Daily Plan observations are collected and integrated.

---


## Handover — Existing Mushaf settings and Build 18 retry (2026-12-21)

- Current main: `f89a69304c58716de29f41347036bdc1172c7d64`.
- PR #214 merged commit `28907750c8632fac160bb4256566b6863eab3dce`: extended the existing settings dialog in `QuranReaderScreen.kt` to route to existing settings surfaces. No replacement screen or new source file.
- PR #215 merged commit `f89a69304c58716de29f41347036bdc1172c7d64`: moved the Madinah page branch out of the text-reader container and back into the parent Row, fixing the `Modifier.weight` RowScope compilation error and restoring the intended sibling layout.
- Build 18 first attempt #50848695285 failed at Kotlin compilation at `QuranReaderScreen.kt:892`; corrected retry #50849938736 is running. Use its result before claiming the APK is ready.
- VERSION `0.3.0-dev`, BUILD_NUMBER `18`, package `ai.bfb.azkar.debug`; preserve the pinned signing certificate. No emulator or test suite run.
- Device acceptance is still required. The complete approved per-element Mushaf customization (surah title/number, ayah marker, index and juz ornament/color controls) remains open; do not describe the current settings dialog as fully complete.

---

## Handover — Build 17 V2 legacy return route (2026-12-21)

- Current main base for PR #212: `89c9593b59514e2ed4367002606b5a3805f4a8c4`.
- Build 16 V2 date authoring repair merged in commit `533d7d2738255ddd2cc5c96033dab692bf0448e2`.
- Build 16 APK-only run #50815544347 succeeded; artifact #17442459580 (`azkar-build16-debug-apk`). It is an intermediate build and must not be delivered as final because the V1 fallback return route needed correction.
- PR #212 branch: `fix/v2-legacy-return-route-2026-12-21`. It tracks when V1 is opened from V2 and returns Back to the same V2 date.
- Build 17 identity: VERSION `0.3.0-dev`, BUILD_NUMBER `17`, application ID `ai.bfb.azkar.debug`; preserve the pinned stable debug signing certificate.
- No tests/emulator run. After PR #212 merge, Build 17 APK-only workflow must pass assemble and package/version/signature verification.
- Device acceptance remains required for V2 today creation/view, V1 return loop, visible Mushaf rendering and phone/tablet layout.

---

## Handover — Build 16 V2 legacy-date repair (merged checkpoint)

- Current main base at branch creation: `0e16489fb94493cb52774bdd66a0fc4b8760b951`.
- Build 15 PR #209 and cleanup PR #210 are merged. Build 15 APK-only run #50813271412 succeeded; artifact #17442938905; APK SHA-256 `d4697d41fe7ba32dea37f57e82268da792ab4ad26e11493f5b6c15f8eb1a5aa6`. It is not the final requested APK.
- Active branch: `fix/v2-plan-legacy-date-authoring-build16-2026-12-21`.
- Root cause: the verified migration reader returned `LegacyFallback` when V1 data existed but no exact-date verified migration journal existed. The V2 UI then hid Create / View / Achievement.
- Repair: new `OpenWithLegacyFallback` resolution permits independent V2 authoring/projection while retaining the V1 plan and an explicit legacy access card. No data migration or overwrite is performed.
- Fail-closed behavior remains for corrupt data, date mismatch, incomplete staged payloads and fingerprint conflicts.
- Build 16 identity: VERSION `0.3.0-dev`, BUILD_NUMBER `16`, application ID `ai.bfb.azkar.debug`; preserve the pinned stable debug signing certificate.
- No tests/emulator run. Build 16 APK-only workflow must compile and verify package/version/signature. Device acceptance is still required for Mushaf and Daily Plan.
- Next: review/merge Build 16, build the APK, then close remaining V2 UI/visual issues #126, #132, #133 and #135 only with real acceptance evidence.

---

## Handover — Build 15 merged checkpoint (2026-12-21)

- Integration branch: `fix/azkar-build15-final-mainline-2026-12-21`, based directly on latest main `d5d681c4aedbbe1ff23e69124bd7ce3d0d5d2e10`.
- Build 14 is already verified from Actions run #50810190902 / artifact #17442310639. This follow-up is Build 15; do not overwrite or relabel Build 14.
- The single Android system-Back handler inside the Adhkar shelf mirrors toolbar Back and restores the originating plan/prayer route for active sessions. PR #210 removed the duplicate handler; the original handler remains.
- Added adhkar period editing; moving one member splits only that member, retains siblings and preserves completed count/canonical ID.
- Daily Plan date navigation updates calendar focus/month; scheduled times display AM/PM. Quran wird time field is fully clickable and opens a 12-hour picker.
- Tafsir downloader checks streamed byte count + pinned SHA-256 without requiring Content-Length. Tajweed strict digest checks remain; mismatch errors include expected/actual fingerprints.
- IBM Plex Sans Arabic is default UI font; Readex Pro remains selectable and Amiri Quran remains dedicated to Quran text.
- Release identity: VERSION 0.3.0-dev / BUILD_NUMBER 15. Package ID and stable signing certificate unchanged.
- Build 15 APK-only workflow succeeded: run #50813271412, artifact #17442938905, APK SHA-256 `d4697d41fe7ba32dea37f57e82268da792ab4ad26e11493f5b6c15f8eb1a5aa6`. Package/version/build/signing checks passed. No tests or emulator ran. Device acceptance remains separate.

---

## 2026-12-21 — Main handover after PR #206

- Code merge commit: `aefa8dd43a5bbd06a8973430797a9f2656ffeefa`. PR #206 and compile follow-up #207 merged; PR #202 and #203 are merged. PR #204 is superseded/closed.
- Build candidate: `0.3.0-dev`, Build 14, application ID `ai.bfb.azkar.debug`. Stable Debug certificate SHA-256 remains the pinned existing value; package ID and signing identity were not changed.
- Build 14 workflow #50810190902 completed successfully: `:androidApp:assembleDebug`, package/version/signature verification, and artifact upload all passed. Artifact ID `17442310639`; APK SHA-256 `72eed2d68283d8e2a6e97fff1d48e935fac4c16762885ec5b9e56169556d11e0`. No test tasks or emulator tasks were run.
- Do not distribute the earlier Build 13 artifact. Deliver only the Build 14 artifact after the workflow succeeds and the exact artifact is downloaded/verified.
- Code changes include Mushaf route and page-refresh repair; explicit current-date legacy fallback; placement/canonical ID separation for the plan reader; canonical date-scoped counter writes/undo; immersive chrome; one counter completion source; default count 1; responsive toolbar and schedule clock pickers.
- Physical-device acceptance is still required. Do not claim 100% runtime verification until the user sees the actual Mushaf page, today's saved plan and create/edit path, ordered full-screen adhkar and correct counts on the target tablet/phone.

---

## 2026-12-21 — Daily Plan V2 four-point closure pass

- Branch: `fix/daily-plan-v2-four-point-closure-2026-12-21`; base main `58abddd3062fc480f86550dafe8904e72df93f63`.
- Persistence now verifies readback for rule bundles, date-progress snapshots and Dhikr counter events. Typed prayer ledger retains its canonical readback verification.
- V2 UI now reads/writes daily Dhikr repetitions separately from member-selection completion. Built-in prayer checkboxes use the typed prayer ledger as their source of truth; custom prayer goals and Duha remain task-progress items.
- The existing operational-day/date-navigation/calendar/recurrence/closure/archive/achievement flow was inspected and retained; V2 closure remains immutable and read-only after close.
- V1 migration remains guarded by per-date source fingerprints, staging, journal transitions, staged readback and verified-reader rechecks. No V1 source data is deleted or rewritten. Final global cutover remains blocked on real-device parity and explicit approval.
- No tests, emulator, APK or physical-device validation were run. This is source-level work only. Detailed record: `docs/daily-plan/V2_FOUR_POINT_CLOSURE_2026-12-21.md`.

---

## 2026-12-20 — Build 13 acceptance repairs (verification pending)

- Active repair branch: `fix/build13-mushaf-daily-plan-ux-2026-12-20`, based on `fix/ci-isolate-legacy-azkar-packages`. No merge to `main` and no APK build.
- Daily Plan adhkar editor now defaults to all V11 collections, exposes Morning/Evening/After-prayer/General filters, and shows count inputs for selected placements without a source default instead of silently blocking Save. The time picker is 12-hour with AM/PM display; the entire time field opens it. Routine/day-only choices are labeled with their effect.
- Daily Plan date text opens the month calendar; previous/next day actions now have explicit labels. Emerald Sanctuary geometric background is applied to the Daily Plan canvas.
- Quran Reader: single-finger page swipes are no longer intercepted by the pinch detector; pinch zoom is two-finger-only and manual zoom controls remain in the menu. Surah and Juz labels are clickable selectors, with 114 surahs and 30 juz. Reader chrome/footer is compact and the Emerald Sanctuary texture stays behind the opaque white Mushaf page.
- Quranpedia tafsir validation pins were updated to the audited dump/license versions (dump `2026-12-12`, license `2026-12-16`), including the Ibn Kathir fallback metadata. The stale fallback dump-version check was also aligned.
- Tajweed edition digest is pinned to the canonical digest computed from the official `quran-ws/quran-tajweed` `editions/hafs-quran-text.json` using the upstream `editionDigest` canonicalization. The installer remains on published QTD v0.3.0; exact CDN payload compatibility must still be verified.
- Penpot source remains the editable SVG/token handoff under `design/penpot-import/`, not a native hosted Penpot workspace. The two affected screens now use the geometric Emerald Sanctuary treatment; other screen-level matching and workspace import remain open.
- Pending gates: exact-head Kotlin/unit tests, Android test compilation, Kotlin Debug/Release compilation, lint, CI artifact/package checks, runtime download/parse verification for tafsir and Tajweed, emulator/device touch verification, and physical phone/tablet visual acceptance. Font complaint remains unspecified and is not changed by guesswork.

---

## Handover — Penpot and Emerald Sanctuary merge (2026-12-19)

- PR #165 merged: `171df9f0a8403111963220c2823c29851b646097` (Penpot source handoff and corrected white Mushaf tokens).
- PR #166 merged: `c25b46c72d395152e52366e76261815c5ad72021` (initial Emerald Sanctuary Android Compose integration).
- Current `main`: `c25b46c72d395152e52366e76261815c5ad72021`.
- Both exact-head verification workflows passed Kotlin/unit tests, Android test compilation, Kotlin compilation and lint; stable Debug signing verification passed. Instrumentation and APK jobs were skipped for PR events; no APK exists from this work.
- Important boundaries: Penpot source assets are in the repository, but have not been imported into the user's external Penpot workspace. The app integration currently covers the shared Emerald palette, matte defaults and home geometric background; detailed screen-level fidelity is not complete. A saved `glassEnabled=true` preference remains unchanged.
- Next: apply/verify detailed design on Quran Reader, Daily Plan, Adhkar Management, Prayer and Settings; test light/dark and phone/tablet; then run full main/release verification. Do not build APK before this acceptance gate.
---

## Handover — 2026-12-19 — Build 13 preparation

- PR #146 merged to `main`: `47d0f8bc286a40b5376de314004a5f3d9ae3be49`. PR #147 is merged as well.
- Exact-head PR Android Verification run `50478854124` passed, including stable signing-key check, Quran.ws QVP package validation, Tanzil package validation, unit tests, Android test compilation, Kotlin Debug/Release compilation and Debug/Release lint. APK build was skipped on the PR event.
- External Quran source run `50479857042` succeeded, including `publish_tafsir_packages`; four Quranpedia ZIPs and `tafsir-catalog.json` are published on `quran-content`.
- Tafsir coverage: Al-Baghawi 6,236/6,236; Al-Sa'di 6,236/6,236; Al-Tabari 6,236/6,236; Ibn Kathir — Dar al-Kutub 6,228/6,236. Eight missing ayahs are catalogued; do not imply complete offline Ibn Kathir coverage.
- `VERSION` remains `0.3.0-dev`; `BUILD_NUMBER` advanced from 12 to 13 for the next update-compatible Debug APK. Existing application identity and pinned Debug certificate are unchanged.
- Post-merge main verification run `50479856958` was in progress at handover. The Build 13 push workflow must pass verification and APK signing checks before distributing the artifact.
- Still open: actual device installation/offline tests, full 114-surah reciter download manager with pause/resume/delete/offline playback, editable Figma layers, and Huawei/Android phone acceptance. No claim of completion for these items.

---

## Handover — Quran V2 rule management (2026-12-18)

- Active PR: #124, Draft/open; active branch: `rebuild/clean-application-2026-12-11`.
- The V2 View workspace now offers edit, item-scoped delete and reorder for Quran rules.
- Stable item IDs are preserved during edits. Reading progress stays in its separate date-scoped ledger; changing a target after progress exists is rejected.
- Delete removes only the selected Quran item, retains sibling items, and removes the rule only when it becomes empty.
- Reorder moves an item within a multi-item rule, or moves a single-item rule among Quran rules in the same placement.
- Routine changes affect open-date projections; immutable closed-day archives remain unchanged. All writes use the selected-date closure guard.
- Android tests were added for ordering and item deletion. Parent CI #50220329270 passed on `aec30ee`, but does not cover this batch. Exact-head CI for the final code commit is pending.
- No APK, merge, production V2 activation, or device acceptance. V1 remains authoritative.

---

## Handover — V2 scheduled authoring and reminder integration (2026-12-18)

- Active branch: `rebuild/clean-application-2026-12-11`.
- Latest code head: `ab614845e2ccc4ab4dea8268f7b8fb611dc5fb5a`.
- Reused existing `PlanItem.scheduledAt`; no duplicate clock-time model or schema migration. Adhkar and Quran V2 editors accept optional HH:mm. Prayer goal `executionTime` is mirrored into the shared item field.
- Adhkar period selector is independent of V11 source collection: Morning / Evening / Throughout day / Flexible. V2 View shows scheduled time.
- Shared Adhkar/Prayer authoring and Quran repository validate HH:mm. Android tests cover persistence/readback, invalid time rejection, and completion gates for Dhikr counter/member checkboxes, Quran projected pages, and Prayer task progress.
- V2 reminder scheduler reads open V2 projections and uses the existing AlarmManager. Receiver re-resolves the V2 item and checks identity/time, V2 completion ledgers and closure state before notification. Deferred notifications retain V2 marker. V2 changes trigger rescheduling.
- V1 reminder store and validation path unchanged. Workflow runs on intermediate commits were cancelled while the PR head advanced; exact-head CI still required. No APK generated.
- Remaining: device verification of OEM restrictions, exact-alarm permissions, reboot, timezone/DST and duplicate suppression; exact start/end time windows if required; diagnose continuous text movement; device acceptance. PR #124 remains Draft/open/unmerged.
  
---


## Handover — V2 scheduled time and Adhkar period authoring (2026-12-18)

- Active branch: `rebuild/clean-application-2026-12-11`.
- Reused the existing `PlanItem.scheduledAt` field; no duplicate clock-time model or schema migration introduced.
- Added optional HH:mm inputs to Adhkar and Quran V2 editors. Existing Prayer `executionTime` now also populates `PlanItem.scheduledAt`.
- Added Adhkar plan period selection independent of V11 source collection: Morning / Evening / Throughout day / Flexible. The selected period maps to existing `PlanPlacement`; canonical content IDs and source placement IDs are preserved.
- V2 View displays the scheduled time; repository boundaries validate time format. Added Android persistence/readback and invalid-time coverage.
- Current implementation head before docs: `44331e08b449985b29fa1b226b1161e2b48b5b4e`. PR workflow #50217879333 was pending at handover; do not claim CI pass until exact-head result is inspected.
- Remaining: V2-specific reminder scheduling and receiver validation using V2 projection/progress/closure state; timezone/DST, stale-task, closed-day and duplicate-delivery tests; separate exact start/end windows if still required; diagnose continuous text movement; device acceptance.
- V1 reminder scheduler/store unchanged. No APK, merge, migration or production cutover.
  
---


## Handover — V2 routine end-date authoring (2026-12-17)

- Active branch: `rebuild/clean-application-2026-12-11`; latest head `e7cf3c78542707016e373c258204d3b52104e54d`.
- Added optional ISO end-date entry and validation in Adhkar and Quran routine editors. The selected plan date remains the start date; end date is passed to existing V2 persistence and projection rules.
- Extended `DailyPlanRuleAuthoringRepositoryTest` to verify the persisted end date is read back.
- Exact-head workflow #3377 passed on `0c5728a72d36738ef7a71a67c44e11439889ed9a`: signing-key verification, Kotlin, unit tests, Android test compilation, lint and Quran source package succeeded. APK job skipped; device acceptance remains open.
- Remaining: intraday time-window schema + projection + persistence + UI/tests; runtime diagnosis of the reported continuous text movement; full V2 device acceptance.
- No APK generated; PR #124 remains Draft/open/unmerged; no V1 mutation or production migration.

---

## V2 route follow-up — operational-day rollover

- Follow-up source commit: `1ad994e40cabb4c4185d7b37a31c2b6b5a69cc0a`.
- Added a 60-second operational-date recheck to the standalone V2 route. It advances the selected date only when it still equals the previously resolved operational day, preserving deliberate historical/future navigation.
- Exact-head CI/device validation still pending.

---

## 2026-12-17 — Standalone V2 Daily Plan destination split (verification pending)

- Active branch: `rebuild/clean-application-2026-12-11`.
- Current head: `efac42c3d70949819ba8dd97c49092e6898e3df9`.
- Added independent `DailyPlanDashboardV2Screen` in `DailyPlanDashboardV2Preview.kt` (the component has been renamed to `DailyPlanDashboardV2Content`; file rename is still cosmetic follow-up). The route owns operational date selection, projection resolver/loading and refresh.
- Home and notification entry now open V2. V1 no longer renders the V2 card. V1 remains reachable through the explicit fallback button.
- V2 Quran opening sets a return flag; the reader's Back action restores the V2 route instead of dropping to Home/V1.
- Exact-head workflow [#50143585020](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50143585020) is pending. Do not claim compilation/tests until it completes.
- Still incomplete: full Create/View/Achievement authoring and display coverage, interaction stability/root-cause confirmation, prayer reminder runtime, migration parity/recovery and device acceptance.
- No APK, merge, V1 mutation, data migration, package-ID or signing change.
- Next: inspect exact-head CI, repair any failures, then finish workspace flows before requesting device validation.

---

## 2026-12-17 — V2 closure verification handoff

- Active branch: `work/v2-closure-archive-audit-2026-12-17`.
- PR #128: Draft/open/unmerged; latest head `4ca868e5119d7644d680eb03b060ea20066dace2`.
- Exact-head CI #50076067058 passed: stable Debug certificate, Quran source package, unit tests, Android test compilation, Kotlin compilation and lint. Corrected predecessor #50074864207 also passed.
- APK job was skipped. No APK, merge, production V2 activation, V1 mutation, package-ID change or signing-key change.
- Implemented/verified slice: live typed V2 prayer progress, immutable V2 closure archive with SHA-256 verification, shared close/write guard, V2 Achievement aggregation, closed-date resolution and read-only closed-day preview.
- Still open: full Create → View → Achievement destination navigation and end-to-end write/read; device acceptance; prayer reminder runtime integration; V1→V2 history parity/recovery.
- Next action: inspect MainActivity's existing Daily Plan entry and introduce a separate V2 destination shell behind the existing opt-in gate. Keep V1 routing untouched; wire each axis through the shared V2 authoring boundary and V2 projection/progress stores. Do not promote the preview or enable production routing until acceptance gates pass.

---

## Handover — Prayer compile repair and integrated UI batch (2026-12-17)

- PR #124 active branch was fast-forwarded from `b14bfed183c7caf0cd2a8847c1c6f2df89685560` to `7ca279de76311ba6a381b848f5436452a9609dbf`.
- CI #3275 failed at Kotlin compilation with two cross-module smart-cast errors: `DailyPlanRuleStore.kt:27` and `DailyPlanPrayerRoutineRepository.kt:113`. Stable Debug signing check passed; APK job skipped.
- Fixed both expressions by storing nullable date properties in local vals before comparison.
- The integrated batch includes the prayer routine settings dialog, custom prayer goal model/editor, V2 rule-store serialization/readback tests, and docs. This integrated head has not yet passed CI.
- PR #124 remains Draft/unmerged; main unchanged. No APK, merge or production cutover.

---

## Handover — Typed prayer goal editor (2026-12-17)

- Work branch: `work/prayer-routine-ui-2026-12-17`, based on PR #124 head `b14bfed183c7caf0cd2a8847c1c6f2df89685560`.
- Added typed `PrayerPlanGoal` and `PrayerPlanQuranPassage`, attached as optional `PlanItem.prayerGoal` for Prayer-axis items only. V2 rule-store encode/decode is backward-compatible and an Android round-trip test covers all metadata fields.
- Added preview-only authoring for Nafl/Qiyam/Witr/Custom goals with rakaat, optional associated prayer, optional Surah/ayah range, optional HH:mm execution time, notes, and Non-routine or Daily/Weekly/Monthly/Yearly recurrence.
- Surah names use the installed Quran package index when present; numeric fallback is allowed, but reader launch must validate actual ayah count against the installed corpus.
- This batch remains on the work branch and has not been CI-verified or merged into PR #124. No V1 writes, APK or production cutover.
- Next: finish exact-head CI on PR #124; then integrate the staged UI/model batch, run CI on the new PR head, fix failures, and connect prayer View/achievement plus the reminder state machine.

---

## Handover — Prayer routine settings preview (2026-12-17)

- Work branch: `work/prayer-routine-ui-2026-12-17`, based on PR #124 head `b14bfed183c7caf0cd2a8847c1c6f2df89685560`.
- Added an Arabic RTL dialog for category-level and per-prayer visibility/enablement. Connected it only to the gated V2 preview; preview seeds the 28 approved daily prayer defaults for an open date and applies preference changes as dated rule revisions.
- Hidden items are filtered from preview presentation only; they are not deleted or disabled. Enablement changes are closure-guarded and preserve prior date versions. V1 remains untouched.
- This work is not yet on PR #124 and has not been CI-verified. PR #124 remains Draft/unmerged; do not merge or activate V2. No APK.
- Next: wait for PR #124 exact-head CI; then integrate this UI batch into the working branch, run exact-head CI, and inspect any compile/test failures. Follow with typed special prayer goals and separate reminder automation integration.

---

## Handover update — 2026-12-15 21:02 UTC

- Source verification head: `935aa9b0111796649c05e728b8d4079b916eb036`.
- Exact-head Actions [#3103](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49642902791) **SUCCESS**. Kotlin/unit tests, Android test compilation, Lint, Quran source package checks, stable Debug signing-certificate verification and Debug APK build all passed.
- Debug artifact: `azkar-debug-apk-3103` (not yet accepted as a user-facing candidate because the known Quran frame/tafsir/tajweed gaps remain).
- Daily Plan reload state-key repair is covered by successful source validation; physical-device behavior still needs confirmation.
- Quran gaps remain open: no working tafsir/tajweed package worker/store/installer; the active raster Mushaf page does not receive tajweed ranges; the approved Library frame artwork is not integrated.
- Next execution order: integrate approved frame artwork without obscuring Quran page; implement licensed/authenticated Content Sync and offline snapshot storage; connect tajweed rendering; run exact-head CI and device acceptance; then build the next Debug candidate.
- PR #124 remains Draft/open/unmerged; `main` unchanged; no Release build or V2 activation.

---

## Handover — user acceptance repair, 2026-12-15

- Active branch: `rebuild/clean-application-2026-12-11`; PR #124 Draft/open/unmerged; `main` unchanged.
- Latest code fix: `dc50a3799225293f2ed50d3957259cce61ab091f` changes `DailyPlanDashboardScreen.kt` task state key from selected date only to selected date + reload token. Reason: `selectedPlanLoad` refreshed on token changes but rendered `tasks` state did not, leaving stale UI after reload. Exact-head CI #3097 pending.
- Quran download center audit: only Quran text and Madinah page packages have working enqueue paths. Tafsir/translation/tajweed entries are explicitly non-downloadable in `CatalogPackageCard`; repository `when(category)` has only the two install paths. Default signed catalog file `quran-content/catalog.json` is not present on branch.
- Preferred source selected: Quran Foundation Content Sync. Official docs confirm support for `quran_core` and `tafsirs`; `quran_core` includes word-level `text_uthmani_tajweed`, and the font guide documents nested rule markup and QCF V4 Tajweed pages. Content Sync requires app registration/credentials and a refresh at least every seven days when connectivity permits. No credentials or sync client are currently configured. Do not embed private credentials in APK.
- QuranEnc provides Arabic tafsir API endpoints, but remains secondary until offline redistribution rights/package format are confirmed.
- Tajweed: reader currently colors only supplied `tajweedRanges`; raster Mushaf page surface has no rule-color data. Implement Content Sync text markup parsing first; do not infer offsets. QCF V4 page rendering is a separate option requiring exact fonts/assets and license checks.
- Ornamental frame: current `QuranOrnamentalFrame.kt` is a procedural rectangle/circle/diamond placeholder and is rejected. Exact approved artwork is available in Library as `Ornate Green and Gold Islamic Manuscript Frame.png`; a related rendered page reference is `Illuminated Surah Al-Fatiha Page.png`. The frame was materialized locally and its central ivory panel was made transparent for overlay testing; it has not yet been committed into the GitHub repository. Do not ask user to re-upload.
- Next order: close Daily Plan CI and functional regression; implement licensed tafsir offline package; integrate verified tajweed source; replace frame and visually validate; build Debug APK only after these pass. No merge, Release, or V2 activation without explicit approval and acceptance.
- VERSION and BUILD_NUMBER unchanged.

---

## Handover — 2026-12-15

- Branch `rebuild/clean-application-2026-12-11`; previous code head `9725b547de69f2eb0b2dff2cd2251ea64d81197a`; PR #124 remains Draft/open.
- Duplicate imports in achievement instrumentation tests were fixed in `b245246`; CI #3053 was triggered for that head.
- Grouped Dhikr closure scoring was then changed to expand unique canonical members into PlanItems using each member's own repetition target and date-scoped count. Synthetic target 1000 removed; task-level snapshot remains member-card based. Unequal-target test expects 4/7.
- Current branch also contains documentation commits. Re-run/check CI for the latest exact head before accepting the scoring change. Inspect grouped target fallback and overlapping canonical IDs before production wiring.
- No UI integration, V2 activation, APK, Release, device acceptance or merge. VERSION 0.3.0-dev and BUILD_NUMBER 10 unchanged.

---

## Handover — 2026-12-15

- Branch: `rebuild/clean-application-2026-12-11`; previous head: `0cae2ec986e055e90df192b8bf90da204250de2f`; PR #124 remains Draft/open and must not be merged without approval.
- CI #3052 failed only at `compileDebugAndroidTestKotlin` due to duplicate imports of `DailyPlanTask` and `DailyTaskKind`; the test file now keeps one of each.
- Re-run exact-head CI. If green, inspect grouped Dhikr closure scoring: replace synthetic target 1000 with an internally consistent calculation based on member targets, including unequal-target tests.
- No UI integration, V2 activation, APK, Release or device acceptance. Keep VERSION 0.3.0-dev and BUILD_NUMBER 10 unchanged.

---

## Handover — 2026-12-15

- Start from branch `rebuild/clean-application-2026-12-11`, previous head `fdb055b3f1b0e6fd6b84b019f8b4d65288c6c9b2`, PR #124 (Draft/open; do not merge).
- CI #3051 failed because `DailyPlanAchievementRepository.aggregateCurrent` was public while accepting internal `DailyPlanTask` and `QuranTaskPageProgress`. The fix changes only this method to `internal`.
- Re-run exact-head CI. If green, close this compile-repair gate and inspect grouped Dhikr target semantics in `DailyPlanClosureCoordinator`; its current grouped-task target placeholder is 1000 and must not be wired into achievement production flow as-is.
- Keep V1 authoritative; no UI integration, V2 activation, APK, Release, device acceptance or merge. Keep VERSION 0.3.0-dev and BUILD_NUMBER 10 unchanged.

---

## Handover — Daily Plan migration coordinator VERIFIED (2026-12-14 19:46 UTC)

- Branch: `rebuild/clean-application-2026-12-11`; PR #124 Draft/open/unmerged.
- Verified head: `522ca16e525ed1a237f4c8dbec8e3738cde69ed7`; exact-head CI [#49374103802](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49374103802) **SUCCESS**.
- Migration stages legacy date overrides + task and Quran progress into inert keys, reads them back, fingerprints and records VERIFIED. It does not commit or activate V2.
- Duplicate Quran visited pages fail closed; regression test included.
- Stable Debug certificate, Kotlin/unit tests, Android test compilation, Lint and Quran/QVP/Tanzil checks passed. APK job skipped; no APK/Release.
- V1 remains authoritative; no live switch, device acceptance, or merge. Main unchanged.
- **Next:** implement a read-only projection bridge that composes routine/scheduled rules with verified staged per-date overrides and progress; closed dates must resolve to immutable snapshots. Test duplicate suppression and V1 fallback before UI wiring.

---

## Daily Plan — shared mutation lock and retry policy VERIFIED (2026-12-14 08:53 UTC)

- **Verified source head:** `99f923fa8433a217351b2dfb79106bb2c5da7d38`.
- **Exact-head CI:** [#49246080862](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49246080862) — **SUCCESS**. Debug signing-certificate verification, Kotlin/unit tests, Android test compilation, Lint and all configured source-package checks passed.
- **Shared serialization:** `DailyPlanMutationLock` now guards closure, date-scoped Quran progress, Dhikr progress, rule persistence and migration-journal operations. The monitor is reentrant for a future coordinator to hold across the complete stage/verify/commit/rollback sequence.
- **Concurrency test:** verified that a rule-store write blocks while a closure/open-date critical section owns the shared lock.
- **Durable retry policy:** each journal attempt has an `attemptNumber` included in its SHA-256 migration identity. Active attempts are reused; committed attempts remain terminal; after rollback, the next prepare persists attempt N+1 with a new ID and preserves the rolled-back record. Journal record schema is version 2; unknown/corrupt records fail closed.
- **Regression tests:** retry after rollback, distinct attempt identity, and cross-store lock serialization all passed in exact-head CI.
- **Safety limits:** the Debug APK job was **skipped**. No APK or Release artifact; no migration coordinator execution, V1→V2 data write, V2 live-read switch, device acceptance or merge. V1 remains authoritative; PR #124 remains Draft/open.
- **Next closed task:** implement the migration coordinator under the shared lock: re-fingerprint V1 sources, stage into the existing stores, read back and verify, recover interrupted attempts, and roll back safely. Then prove V1 source bytes remain unchanged before any live-read gate.

---

## Handover — exact-head parity verification — 2026-12-14

- Current branch head: `82c94c1be814ca8d9b9dcab6c5c0cf377be8e81b`.
- Exact-head Actions [#49235172625](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49235172625): **SUCCESS**, completed 07:43:46 UTC.
- Stable Debug signing-certificate verification passed; Kotlin, unit tests, Android test compilation, Lint and Quran source-package validation passed.
- Optional Debug APK job skipped. No APK/Release artifact.
- Dhikr/task identity parity task is closed. Next: deterministic migration journal with source re-fingerprint, idempotent staging, readback, interrupted-run recovery and rollback.
- Keep V1 authoritative; no migration write, V2 live switch, merge or device acceptance is claimed. PR #124 remains Draft/open.

## Daily Plan progress-ledger and operational-day batch — 2026-12-13

**Branch:** `rebuild/clean-application-2026-12-11`  
**PR:** #124 (Draft/open; not merged)  
**Source checkpoint before this documentation update:** `63a0c7d0eaf89e1cc395bb62867cf37944a82216`  
**Exact-head Actions run:** [#49176492697](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49176492697) — Pending at last observation.

### Implemented in source
- Added date-keyed `DailyPlanDhikrProgressStore` under `azkar_daily_plan_dhikr_progress_v1`; it isolates plan-session counts by date from ordinary global Adhkar counters.
- Supports increment, decrement, reset and exact-count restoration; validates schema/date/counts, deduplicates recent event IDs, and fails closed on corrupt data.
- Every plan-session card still uses the existing Dhikr card UI, but its displayed count and actions use the selected plan date's ledger. Ordinary Adhkar browsing continues using the existing global counter.
- Completion undo, target edits, reset and decrement preserve the plan/global separation. Target edits do not erase the current plan-session count.
- Default routine projection no longer seeds a new date from global counters or copies previous-day completion. Current/future task progress, group progress, weekly summaries and achievement use the date ledger.
- Achievement keeps completed-card count separate from repetition count/target. Historical repetitions remain unavailable unless the date has a ledger-backed closure snapshot.
- Closure reads the daily ledger while holding the shared day-write lock and freezes it into the immutable closure snapshot. `dhikrProgressSourceVersion` distinguishes ledger-backed history from older records; no historical backfill guesses are made.
- Added a persisted operational-day boundary setting: midnight→midnight, Fajr→next Fajr, or Maghrib→next Maghrib. Fajr/Maghrib modes require the user's saved prayer timetable. Reminder scheduling uses the same selected boundary for its rolling two-day window.

### Verification and limits
- Added JVM tests for independent operational-day transitions, date-ledger progress/achievement semantics, global-counter contamination prevention, historical closure counts and exact-count undo; added Android instrumentation coverage for ledger persistence/corruption/closure and operational-day preference persistence.
- Exact-head CI is still pending; do not infer success from older commits.
- No APK, device test, V1→V2 migration write, V2 live-read switch, merge, or Release output has occurred.
- The four-stage product is not complete yet. V2 routine/scheduled rule authoring UI and selected-date projection integration remain open; the existing V1 Calendar/Update paths must be reused and parity-checked, not recreated.
- Next: complete rule setup and recurrence UI, wire the V2 selected-date projection behind the reversible read gate, finish migration journal/parity/recovery, and then verify Quran/Prayer/Dhikr integration end-to-end.

## Main Settings crash-containment handover — 2026-12-13

**Branch:** `rebuild/clean-application-2026-12-11`  
**Source batch head:** `194bab4dfb150914723bc8390e0c3a5d9da5edc8`  
**Issue:** [#125](https://github.com/Mohammedazizhedia/Azkar/issues/125)

The Settings global repetition callback previously performed daily-plan JSON reconciliation and reminder rescheduling synchronously. A closed or corrupt plan could throw from `setDhikrCompletions` into the UI callback without containment. The source batch now:
- computes completion updates from a single ID lookup and stable target/progress snapshots;
- moves plan reconciliation and alarm work to `Dispatchers.IO`;
- serializes queued settings updates with a coroutine Mutex;
- catches failures and surfaces a user-visible message instead of propagating the exception from the Settings callback;
- publishes the global target map once.

Regression tests cover individual and grouped completion changes, partial groups, reopening a member, metadata preservation, and closed-day rejection.

**Verification gate:** Actions run [#49096580908](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49096580908) was pending at last observation. Do not claim CI pass until exact-head success. No APK or device validation. Obtain device Logcat/ANR evidence and repeat the exact Settings action. If a stack trace points elsewhere, continue from that evidence rather than treating this hardening as proven root-cause repair.

Do not change app identity, version/build, signing, preference keys, user data, or merge PR #124 without approval.

---

## تسليم مرجعية موسوعة الأذكار V11 — 2026-12-10

**المصدر المرجعي الوحيد:** `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`  
**Git blob SHA:** `2d83b10d6f82bab92ed3ace96bf4e5f6e5d9a3ce`  
**الدمج:** PR #55، merge commit `b78834b51d60119af6f93d7488744f086f8abed9`، 2026-12-09 12:34:40 بتوقيت مصر.  
**CI:** run #48278133672 ناجح؛ APK job تخطاه workflow.

خط الأساس 288 سجلًا / 347 موضع عرض / 25 قسمًا / صفر غير مصنف. احتفظ بسجلات المصدر الخام الـ291 كما هي؛ استبعاد ID 69 و196 و260 يخص إسقاط بطاقات الأذكار، لا حذفها من JSON.

**حدود القبول:** V11 معتمدة تقنيًا كمصدر التطبيق. لا تعتبر المراجعة البنيوية أو وسم «موثوق» في المصدر اعتمادًا دينيًا. المراجعة العلمية البشرية لكل مادة، واختبار الاستيراد عبر SAF على جهاز فعلي، ما زالا مفتوحين. لا يوجد APK أو اختبار جهاز مثبت في هذا التسليم.

المراجع: [PR #55](https://github.com/Mohammedazizhedia/Azkar/pull/55) | [V11 handover](content/V11_PR55_HANDOVER_2026-12-09.md) | [import review](content/ENCYCLOPEDIA_IMPORT_REVIEW.md).

---

## 2026-12-10 — Quran reader/catalog integration merged

PR #83 is merged to main as `0005c08684d4f77bac24add76a95a39022ef26a3`. Exact-head CI #2306 passed Kotlin/tests/lint, catalog builder/signature tests, pinned Quran.ws archive validation and Tanzil package validation. The stable Debug certificate check passed; APK build was skipped. The default Download Center URL is in main, but the `quran-content` branch/catalog is not published and the URL still returns 404. Next gate: dedicated Ed25519 publisher secret + manual `publish_catalog=true` workflow; then verify catalog/signature, build Debug APK and perform tablet/phone offline acceptance. No device test or APK delivery is claimed.

---

## Daily Plan Dhikr session navigation — 2026-12-09

A clean implementation branch from current main now routes Dhikr plan tasks into a unified normal Dhikr session spanning selected main groups/subgroups. Membership is resolved against V11 canonical IDs, de-duplicated, and rendered in source order. Back returns to the exact originating plan date. Two JVM tests were added; CI is pending. This does not close Issue #24 or device acceptance. Do not merge the old divergent 2026-12-07 feature branch.

## Latest verified checkpoint — Daily Plan and Hijri calendar merged (2026-12-09 19:56 UTC)

- **Authoritative main HEAD:** `aa0292077118722577cf0dde8cf3d8fa2c86a111` (merge commit for PR #73; first parent `128f77c35fd7b63a754f6afa57df330f67992c15`).
- **PR #73:** [feat: integrate Daily Plan and Hijri calendar on current main](https://github.com/Mohammedazizhedia/Azkar/pull/73) is merged; merge commit `aa0292077118722577cf0dde8cf3d8fa2c86a111`. It merged 21 changed files (+2,462 / -63).
- **PR #43:** closed without merge; it remains a historical source/reference only. Its divergent branch was not merged or rebased.
- **Exact-HEAD CI:** [run #2249](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48387286609), run ID `48387286609`, succeeded on `d56e2a80f148010cb47ac420505bd6a32aaa5a68`, the exact PR #73 head before merge.
  - Stable Debug keystore/certificate verification passed.
  - Quran.ws Hafs QVP `data-v0.7.0` archive passed pinned outer SHA-256 `ea87660242ebdbffa9aad5014d3b055536df60f4472f9630dd196bc5cd9e0a04`, full inventory/internal hashes, 604 QVP1 pages, 604 word sidecars, 114 surah-name QVP/SVG assets and 604 letter layers.
  - Tanzil offline source package validation and artifact upload passed.
  - Gradle unit tests, Debug/Release Kotlin compilation, Android instrumentation-source compilation, Debug/Release lint completed successfully; Gradle reported `BUILD SUCCESSFUL` (68 actionable tasks).
  - Quality report artifact: `azkar-quality-reports`, ID `16328471089`; Tanzil package artifact: `azkar-quran-offline-package-tanzil-v1.1`, ID `16327835029`. Both are temporary Actions artifacts with expiry 2026-12-23.
  - Instrumentation sources were compiled, not executed on a device. APK job was skipped; **no APK was built or delivered**.
- **Acceptance still open:** verify runtime behavior, Hijri selection/offset and manual Eid precedence, closed-day immutability, adhkar/Quran/prayer navigation, RTL, scrolling and phone/tablet layout on Huawei MatePad 2023 and an Android phone.
- **Quran integration boundary:** Daily Plan Quran task routing still resolves the target via the existing offline corpus and `QuranWirdTargetResolver`. QVP package verification does not mean Quran.ws/QVP is already the active reader source; reader integration remains a separate task.
- **Identity preserved:** `VERSION=0.3.0-dev`, `BUILD_NUMBER=10`, application ID `ai.bfb.azkar`, and existing signing identity remain unchanged. No Release build or physical-device acceptance is claimed.
- This checkpoint supersedes the earlier pre-merge status entries below; those entries are retained as historical audit records.

## Latest handover — Daily Plan clean-main integration (2026-12-09)

- Current main baseline at integration start: `0f7b233469531e9efc3b3b563917e5e1680bb72d`.
- Integration branch: `integration/daily-plan-mainline-2026-12-09`; source transplant commit: `b4aa2aae6becdae30f952cf0a6417ecf631a4473`.
- Draft review PR [#73](https://github.com/Mohammedazizhedia/Azkar/pull/73) is open against main. Always inspect Actions for the latest exact PR HEAD; do not use a result from an earlier commit.
- PR #43 remains an untouched historical Draft/unmerged branch at `2ed659e3bee2880f7de2cd94bd912b3ed51bc74e`; it diverges 120 ahead / 145 behind current main. Do not merge/rebase it.
- Transferred 14 Daily Plan/calendar Kotlin source and test files plus `docs/DAILY_PLAN.md`. No unrelated source files were transplanted.
- Current-main `MainActivity.kt` was retained. Static signature inspection confirms the transferred `DailyPlanDashboardScreen` callback contract matches the current invocation; Quran navigation continues through the current `QuranWirdTargetResolver` and installed offline Quran package.
- Quran.ws/QVP installer, V11 content, prayer code, outside-app bubble/curtain, workflow, signing, VERSION and BUILD_NUMBER are inherited unchanged from main. No bubble/curtain source files were edited.
- Exact-head Actions run [#2243](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48373303823) completed successfully on `aea40c66567e4472539b5237e69f3184ebdde34c` at 18:41:17 UTC. It passed 362 JVM tests (0 failures/0 ignored), Kotlin compilation, Android instrumentation-source compilation, Debug and Release lint (0 errors; 36 warnings), Quran.ws Hafs QVP verification, Tanzil offline package validation/upload and stable Debug signing verification.
- CI artifact `azkar-quality-reports` (ID `16322756041`) was inspected. Android instrumentation sources were compiled but not run. APK build job was skipped; no APK was produced.
- **Next:** review runtime behavior and test calendar selection, Eid override precedence, closed-day immutability, dhikr/Quran navigation, RTL, scrolling and phone/tablet layouts on Huawei MatePad 2023 and an Android phone. Keep PR Draft until those gates are reviewed.
- No physical-device acceptance, merge, release, version/build change, package-ID change or signing-key change is claimed.

---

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

## Prayer experience — verification checkpoint (2026-12-08)

- Active branch: `feature/prayer-experience-implementation`; PR [#28](https://github.com/Mohammedazizhedia/Azkar/pull/28) is open and unmerged. No changes have been merged into `main`.
- Product version remains `0.3.0-dev`; build/versionCode remains `10`. Debug only; no Release APK.
- Implemented source includes the prayer dashboard/countdown, previous-prayer calculation, responsive Qibla integration, five-prayer accountability, rawatib and night-prayer records, V11 post-prayer adhkar navigation, per-prayer iqama modes (disabled / delay after Adhan / fixed local time), legacy global-iqama migration, Friday quiet mode, smart quiet restoration, local Adhan playback, and date-specific Prayer & Sunnah summary in Daily Plan.
- Location source includes Android current-location selection, platform Geocoder lookup, manual coordinates and offline Egypt city presets. The time zone remains user-verified; a timezone-database-backed global city/saved-location selector is still open.
- Daily Plan currently has date-specific prayer-accountability summary and navigation; individually scheduled prayer-time tasks have not yet been implemented.
- Code checkpoint `d900165eb33a9de4100af15dbfd296b0f0d2ecca`: Android Build run #1829 passed (JVM tests, lint, instrumentation-source compilation, Debug APK assembly, signature/metadata verification and packaging). This does not constitute physical-device acceptance.
- Added Android instrumentation tests for iqama legacy migration, partial migration precedence and independent per-prayer persistence in commit `be33ece0291ea60f68bb57ccf2f6c6c8d1457d4f`. Android Build run #1834 is currently in progress; instrumentation tests are compiled by CI but are not executed on a physical device by this workflow.
- Remaining acceptance: individual prayer tasks in Daily Plan; timezone database and saved locations; licensed downloadable Adhan/voice catalogue; full prayer-bundle review; smart-silent restoration edge cases; and physical acceptance on Huawei MatePad 2023 and Samsung S25 Ultra.
- Do not merge PR #28 until CI succeeds and remaining acceptance blockers are reviewed. Do not claim physical-device validation.

## Daily Plan & Dhikr — merged and CI-validated (2026-12-07)

- PR [#26](https://github.com/Mohammedazizhedia/Azkar/pull/26) was squash-merged into `main` as commit `c5465fa8d71bb7d28f30c59fe90cfbd49384027b`.
- CI run [#1776](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47894715943) passed on the PR merge ref `e819d272644d3e13e84b39d35b64f60928f5a5e0`.
- JVM unit tests: **226 passed, 0 failures, 0 ignored**. Android instrumentation Kotlin sources compiled successfully; instrumentation execution and physical device acceptance were not performed.
- Debug lint: **0 errors, 34 warnings**. Debug APK assembly, signature verification, package ID and version metadata checks passed.
- Delivered artifact: `Azkar_v0.3.0-dev_build10_debug.apk`; package ID `ai.bfb.azkar.debug`; Android versionName `0.3.0-dev-debug`; versionCode `10`.
- APK SHA-256: `e9448689fbfa8face8b0ba28e77692b3751a951f01870c39c25c60e97ef9342a`.
- Version remains **0.3.0-dev / Build 10**; Debug only. No Release APK was built.
- Issue [#25](https://github.com/Mohammedazizhedia/Azkar/issues/25) remains open only for physical phone/tablet acceptance: RTL layout, group switching/restoration, multi-step Undo, date-specific Today/Tomorrow behavior, notifications and permission/exact-alarm behavior.

## Handover — Daily Plan & Dhikr expanded checkpoint (2026-12-07)

- Tracker: [Issue #25](https://github.com/Mohammedazizhedia/Azkar/issues/25); draft PR: [#26](https://github.com/Mohammedazizhedia/Azkar/pull/26).
- Code checkpoint: `a83ceacb5b80db70cb16f252fd1294ae346f8393` on `feature/daily-plan-dhikr-experience-2026-12-07`; documentation commits follow this code checkpoint.
- In scope only: date-specific Today/Tomorrow Dhikr plan, stable-ID group selection/deduplication, date-aware Dhikr navigation, completion/undo/visibility, Dhikr ordering controls, benefit/source display, priority selection and Dhikr reminders.
- Current code includes multi-step undo with unique event IDs; restore visibility when changing/reopening Dhikr lists; date-aware plan completion sync; reorder menus; benefit/source fields; two priority Dhikr limit; settings toggles for ordinary plan reminders and missed-priority reminders; optional follow-up reminder 30 minutes after due; notification tap routes to Today/Tomorrow plan; system-bar background/inset ordering correction.
- The successful Actions run #1740 (run ID `47863453770`) validated earlier SHA `cbca52bc81b9c5fa710b74d319d79b8b4523817d`: JVM unit tests, instrumentation source compilation, lint, Debug APK assembly, signature/version metadata verification and artifact uploads all passed. APK SHA-256: `470936ce2e30277d3039b2a05d9e22f5a039102565f54496cdfcea8f09580417`. This artifact predates the expanded priority/reminder/inset/reorder changes and must not be presented as the latest build.
- Latest code checkpoint `a83ceacb...` has not yet been validated. Wait for a fresh Actions run on the latest PR head before sharing an APK.
- Product version remains 0.3.0-dev / build 10. Debug only. No Release APK.
- Physical acceptance still required on phone/tablet for status-bar appearance, undo interactions, task-date routing, notification permission/delivery, exact-alarm fallback and RTL reorder menus.

## Handover — focused Daily Plan & Dhikr workstream (2026-12-07)

- Active tracker: [Issue #25](https://github.com/Mohammedazizhedia/Azkar/issues/25), linked from [master roadmap Issue #1](https://github.com/Mohammedazizhedia/Azkar/issues/1).
- Active branch: `feature/daily-plan-dhikr-experience-2026-12-07`.
- Scope boundary: Dhikr selection/aggregation, Today/Tomorrow plan, date-aware deep links, completion/undo/visibility, Dhikr list controls, Dhikr reminders and achievement reporting only. Do not modify Mushaf, prayer, widgets, or unrelated settings.
- Current implementation increments: multi-step in-session undo state + visible Undo control; restore temporarily hidden completed items when switching/reopening Dhikr lists; plan task navigation passes selected date into completion synchronization; clearer Tomorrow-save/midnight rollover message; labeled Dhikr toolbar dropdown.
- New pure helper and tests: `DhikrCompletionUndo.kt` and `DhikrCompletionUndoTest.kt`.
- Existing plan group selection, stable-ID deduplication, date-keyed Today/Tomorrow records and midnight date rollover were already present in source; they are not newly invented in this batch and still need regression validation.
- Current product version/build: 0.3.0-dev / build 10. Debug only.
- **No current-branch CI result, APK, merge, or physical-device acceptance is verified yet.** The next step is to open/review the PR and inspect the automatic workflow for JVM tests, instrumentation compilation, lint and Debug APK. Do not provide an APK until the exact PR SHA passes.

## Handover update — 2026-12-07 07:50 UTC

The correct workbook is V10, not V9: `/AZKAR/Alzekr Encyclopedia/موسوعة_الأذكار_الشاملة_V10_محدث.xlsx` (129,039 bytes; modified 2026-12-07 06:30:42 UTC). Do not ask the user to re-upload it and do not substitute V9. The workbook index reports 26 sections, 322 placements, and 264 unique materials. Existing importer code at source checkpoint `ea25f9134fd90ccb32a86d1410d70661b5456404` supports the V10 consolidated matrix and section worksheets. The actual workbook has **not** yet been imported through Android SAF or staged in the app's DRAFT repository. Build version remains `0.3.0-dev`, build 10; Debug only.

# Handover — Azkar

**Last updated:** 2026-12-07 11:20 UTC  
**Repository:** https://github.com/Mohammedazizhedia/Azkar  
**Branch:** `feature/mushaf-json-merge-2026-12-07` (PR #21; not merged) · **Visibility:** Public  
**Version:** `0.3.0-dev` · **Build number / versionCode:** `10`  
**Application ID:** `ai.bfb.azkar`  
**Canonical status file:** [PROJECT_STATE.md](../PROJECT_STATE.md)

## Current source baseline
- Native Android: Kotlin, Jetpack Compose, Material 3, and Glance.
- The root Gradle project is the only active build source.
- The old nested `extracted/Azkar_Android_0.1.0` project and stale `Azkar_Android_0.2.0-dev.zip` archive were removed in commit `f951cc2`; obsolete bootstrap-signing and ZIP-extraction workflows were also removed.
- The selected bilingual launcher source image is `brand/icon/azkar-launcher-original.png`. Its source came from the previously shared Dropbox copy; byte-for-byte identity with the separate Google Drive file has not been verified.
- Custom group manager supports create/edit/name/description/color/member search/delete and reorder. Duplicate names are rejected; edit operations preserve stable group IDs and list position. Existing groups remain backward-compatible with default appearance metadata.
- Daily-plan selection lists, task rows, and Home preview display the linked dhikr body instead of its numbered source title; schedule, reminders, counters, and completion behavior are unchanged.
- Settings can open categories with no subgroups directly. Categories with subgroups retain the hierarchy and the explicit show-all action.
- Dhikr cards use a shared Quran-aware text presentation parser: curly braces are displayed around Quranic text, basmala is centered separately, and trailing surah/ayah citations appear beneath the text. Category/subgroup path is shown on each card.
- Custom group edits preserve list position; unreadable group storage is shown as an error and is not silently treated as empty; color swatches have 44dp hit areas.
- Build workflow permissions are read-only; it validates committed launcher resources without downloading or pushing generated artwork. The one-time bootstrap workflow was removed because signing secrets already exist.

## Latest source checkpoint
- Latest code-bearing source checkpoint: `ea25f9134fd90ccb32a86d1410d70661b5456404` (0.3.0-dev / build 10). Added V10 consolidated-matrix XLSX import, exact-text canonical deduplication, dynamic section discovery, subgroup metadata recovery, ijtihadi count mode and per-group overrides, plus three editorial marker styles and a disable switch. Regression-test sources were added; current source has not been built or tested.

## Latest validation facts
- The last verified evaluation build remains Actions #1325 on source `24fcb2c7`; 151 JVM tests passed, instrumentation sources compiled, lint had 0 errors / 33 warnings, Debug APK/signature/metadata/checksum artifacts were uploaded, but emulator instrumentation execution was skipped.
- Earlier source checkpoint `b27dfe7e6854907475a9380da78bb343c3d1f857` introduced sheet-derived repetition defaults and group-wide target editing; the current source checkpoint and its additional changes are recorded above. Current-source tests and build have not been run.
- The Actions run triggered by the latest documentation-only push is skipped; it does not validate the source checkpoint. No APK is claimed for current source.
- Physical tablet acceptance, widget resizing/refresh, prayer time local accuracy, and user-reported crash reproduction remain open.

## Engineering guardrails
- Repetition inheritance is per-dhikr override > subgroup override > category override > sheet-provided default > unresolved placeholder. Group-wide edits preserve completed counts and explicit per-dhikr overrides.
- Preserve user-owned counters, favorites, notes, custom groups, sessions, trash, and widget settings. The V11 one-time content migration may replace old content-package revisions only; it must not reset those separate user stores.
- Keep only `azkar-encyclopedia-v11.source.json` as the packaged adhkar source. Do not reintroduce legacy content copies or merge them with V11.
- Keep the documentation copy and packaged runtime content asset separate unless the content pipeline is deliberately changed.
- Never commit keystores, passwords, API tokens, or signing material. Preserve the existing release signing identity.
- Religious content remains DRAFT/unverified until human review; do not imply religious validation.
- Prayer calculations are estimates; optional location permission is requested only after a user action in Widget Studio.

## Continue
1. Read [PROJECT_STATE.md](../PROJECT_STATE.md), [TEST_PLAN.md](TEST_PLAN.md), [ARCHITECTURE.md](ARCHITECTURE.md), and [WIDGET_STUDIO_SPEC.md](WIDGET_STUDIO_SPEC.md).
2. Check the latest Actions run for the exact current `main` SHA.
3. Fix any test, lint, instrumentation, compile, signing, or artifact issue before giving the user an APK.
4. Continue device testing only with a verified artifact and preserve update-over-install signing continuity.


## Current validation run — 2026-12-05
- Latest current-HEAD run: `47488459882`, commit `ece61ff76a1b4772039bfc820b428aa158ae865f`. It has started and was in Gradle setup at the last check.
- This run includes the pre-emulator `:androidApp:compileDebugAndroidTestKotlin` gate and the latest focus-session/settings/group/widget-storage safeguards.
- Previous run `47488346325` targets the earlier source `a70c7549`; it predates the workflow compile gate. Do not use its result as validation of the latest HEAD.


## Latest continuation checkpoint — 2026-12-05
- Current `main` fix commit: `abd7dd05192508f9ebb87a7f3b30201d63e396e5` (`[build] fix widget theme contract test for 33 presets`).
- Previous run `47542457257` built and signed Debug/Release APKs and passed APK signature/metadata verification, but overall failed because 1 of 113 JVM tests asserted an obsolete 31-theme count and stale enum indexes. Instrumentation was skipped after the test failure.
- The test now expects 33 widget theme entries and their actual enum positions. No production code changed in this correction.
- New current-HEAD Actions run `47548711615` was queued for the fix commit at handover. Check its result before relying on the correction or distributing its APK artifacts.
- Continue Stage 3 visual acceptance using `docs/USER_ACCEPTANCE_REWORK_2026-12-05.md`: the user-facing issues (crowded home, incomplete group management, dense settings, missing daily-plan dashboard, absent automatic prayer location, and tablet widget discovery) are release blockers. Do not claim the launcher icon is updated; the exact user-selected original image must be supplied for resource replacement.


### Reading usability follow-up — 2026-12-05
- Selection mode now presents Save as Group, Export, and Share directly inside the reading screen, alongside Select All and Clear. Batch actions are disabled for an empty selection; the drawer actions remain available as before.
- Dhikr cards show a compact “مكتمل” indicator beside the title when the personal counter reaches its target. No counter, target, or completion-behavior logic was changed.
- Implementation commit: `2092d1256f3a1c5ae8c9d8270de1394a16cee3c8`.
- A new current-HEAD build is required; earlier runs cannot validate this follow-up.

## Reading-toolbar selection improvement — 2026-12-05
- Added a visible checklist action to the dhikr reading toolbar so users can enter/exit selection mode without opening the navigation drawer.
- Exiting selection mode clears only the temporary selection set; it does not modify saved groups, content, favorites, or counter progress.
- Existing group manager already supports rename, group ordering, and member ordering; these remain part of the user acceptance path and must be exercised on device.
- Implementation commit: `7f52382b0e18fb7ba7606ea7ab952fb39063e788`.
- Request a full current-HEAD validation including JVM tests, instrumentation, lint, Debug and signed Release packaging, and APK signature verification. Physical tablet acceptance remains separate.

## Current-HEAD validation — reading usability follow-up
- Source change: `2092d1256f3a1c5ae8c9d8270de1394a16cee3c8`; project-state documentation: `7c95aa61505569146e834f2c54f719cb81b13e3c`.
- This checkpoint requires a fresh full build, emulator instrumentation, lint, Debug and signed Release APK packaging, signature/metadata verification, and checksum/artifact upload.
- The previous run `47549383513` targets the earlier source commit and must not be treated as validation for this checkpoint.

## Canonical execution roadmap — 2026-12-05
- Interactive master checklist: https://github.com/Mohammedazizhedia/Azkar/issues/1
- Concise repository mirror: `docs/ROADMAP.md`
- Mandatory execution order: phase 0 baseline/CI validation → phase 1 reading and counter → phase 2 home and daily plan → phase 3 content/groups → phase 4 settings/themes/accessibility → phase 5 prayer/widgets → phase 6 Quran/supporting features → phase 7 quality/security/performance → phase 8 release/handoff.
- Update the issue checkboxes, roadmap mirror, `PROJECT_STATE.md`, and this handover after each completed implementation step. Do not start the next phase before the active phase's exit gate is satisfied.
- Current active phase: 0. Current build #1059 targets `41ea68ccf2ed9cb4a9ed448901d20df6c12ff1f9`; check https://github.com/Mohammedazizhedia/Azkar/actions/runs/47549837793 before proceeding.


## Current CI follow-up — 2026-12-05 18:05 UTC
- Inspected Android Build #1059 on `41ea68ccf2ed9cb4a9ed448901d20df6c12ff1f9`.
- JVM unit tests: passed. Instrumentation test compilation: passed. Emulator instrumentation execution: failed. Debug/Release build step: still running at last poll; signature verification and artifact uploads had not started. Artifact listing was empty at that poll.
- The job-log endpoint did not yet provide downloadable logs while the run remained in progress. Do not guess at the instrumentation cause or alter production behavior without the test report/logcat.
- Phase 0 remains active and blocked. Next action: retrieve the completed run's diagnostics and finish APK/signature/artifact verification before phase 1.


## UX/UI redesign direction — 2026-12-05
- User's post-install review identifies app-wide usability problems: navigation/organization, prayer-screen visual hierarchy, excessive margins, lack of accessible typography controls, weak settings IA, and missing edit/reorder flows for adhkar.
- Execution tracker: https://github.com/Mohammedazizhedia/Azkar/issues/2; linked from master roadmap Issue #1.
- Treat the redesign as a product-level UX correction, not a color-only refresh. Follow Spiritual Futurism, content-first compact spacing, responsive RTL, offline font families and distinct typography controls, modern Settings Studio, and complete adhkar/group CRUD + ordering.
- Preserve all approved calm theme directions, counters, notes, favorites, groups, trash, widget preferences, and content provenance. No religious text may be silently normalized or claimed verified.
- Initial source audit: PrayerDashboardScreen has multiple large stacked cards and a long timetable; font configuration fields exist in AppSettings but need a proper user-facing studio; content schema separates canonical records and placements.
- No implementation changes are claimed yet. Start by reviewing existing navigation/settings/content flows and implement one coherent vertical slice at a time with tests and current-HEAD CI.

## User interaction requirements — 2026-12-05
- The adhkar browser must be a progressive tree: **الأذكار → main groups → subgroup accordion → adhkar**. Never dump the complete adhkar catalogue into one default screen/list.
- Long prayer, settings, and adhkar screens should use compact layouts and progressive expand/collapse; swipe gestures may complement explicit controls but must not be the only interaction or conflict with vertical scrolling/counter taps.
- Screen-space efficiency and overall visual composition are acceptance criteria, not optional styling.
- Requirements are recorded in [Issue #2 — UX/UI Rework](https://github.com/Mohammedazizhedia/Azkar/issues/2). No source implementation has yet been made for this follow-up.

## Progressive adhkar navigation implementation — 2026-12-05
- Implemented source commit `a28492922f01158488620c3bf7e6fdbb65a92475`: group-first landing screen, expand/collapse arrows and horizontal swipe gestures for subgroup previews, tap-through to subgroup adhkar, back-level control, and favorites shortcut. The initial screen no longer renders the entire adhkar catalogue.
- Existing `DhikrCard` and counter actions are retained for the opened list; this increment does not alter sacred text, saved counts, favorites, notes, or trash records.
- Current validation: [Android Build #1074](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47558734853) is in progress. Wait for all CI gates and then request phone/tablet visual acceptance; no APK is approved yet.
- Prayer dashboard follow-up `66df05a48a691d1524ea065ddef6e843ad4dc75d`: solar path, weekly/monthly timetable, and notification/smart-silent controls are collapsed by default and can be expanded by tap or horizontal swipe; primary prayer summary and daily prayer times remain visible.
- Settings follow-up `1dd97581d1b3b94af04d5fe681043d10988913cb`: horizontal swipe moves between the four existing settings tabs; visible tab controls remain available. Current-HEAD CI is pending; do not claim validation or APK readiness.
- Navigation polish `577db3a83e5f69f4699c0b46c71145d76872d0d6` corrects the root title when returning from Favorites. Current-HEAD CI run [#1080](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47559137871) remains in progress; do not distribute an APK until the run is green and artifacts are verified.


## Settings Studio — first implementation increment — 2026-12-05
- Expanded the persisted font-scale range to 80–200% (model constants updated; the existing SharedPreferences adapter already clamps through those constants, so legacy values are retained).
- Added an Arabic live-preview typography panel with direct percentage readout and quick presets at 80, 100, 120, 150, 175, and 200 percent.
- Added a direct General-tab entry to Appearance Studio; it is no longer discoverable only from the Prayer section.
- Commits: c855185dbb6fe3e3eea4bd4ac6679f3df0fc007b, 3a44ad3cc4349071c5d11c31e732a0d652ae3523. This remains a partial Settings Studio increment; CI and device acceptance are pending.


## Settings Studio — collapsible groups — 2026-12-05
- Commit 21c46ecee201a721095ba7c219c69075e4f87d2a reorganizes Appearance Studio into four collapsible groups: theme/colors, glass surfaces, typography/reading, and accessibility/custom colors. Theme and typography are expanded initially; less-used glass/accessibility controls are collapsed.
- Existing controls and theme families are retained, including font family, 80–200% scale presets, line spacing, card radius, custom colors, reduced motion, haptics, sound, and reset confirmation.
- Current-HEAD CI: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47560991316 (queued at checkpoint). Device acceptance remains open.


## RTL and Settings Studio icon update — 2026-12-05
- Diagnosed CI #1100: JVM tests failed only because AppSettingsTest retained old font-scale bounds; Debug and signed Release APK build, signature verification, and artifacts succeeded on that commit.
- Updated the test to validate the 80–200% scale bounds (f7deef47ec4344d9bbda8d98cda976e0b941912e).
- Enforced RTL at the root Compose composition using LayoutDirection.Rtl; Android manifest already declares supportsRtl. Added meaningful icons to all four Appearance Studio section headers and the key appearance/glass/typography controls (d6f25d9dbdb93cd6726e02ddec0bdb9d12734c3a).
- Current-head CI run: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47562107494. Tablet acceptance pending.


- Follow-up `bfabf133533c16ed8a34cb01b05f8adaa3e04112` adds matching icons beside the remaining appearance controls (glass opacity/glow/icon size, custom colors, reduced motion, haptics, and sound). Latest source commit triggers a fresh CI run; check it before distribution.


## Settings Studio — independent Quran typography — 2026-12-05
- Added a separate Quran font scale preference from 80% to 200%, default 100%, stored under `quran_font_scale` and validated in `AccessibilitySettings`.
- Added a dedicated slider and six quick presets in Appearance Studio, with clear Arabic copy explaining that this affects Quran text only.
- Passed the setting into `QuranReaderScreen`; the verified Quran text size now scales independently. Existing adhkar scale remains unchanged.
- Commits: `aa4e700`, `67a4482`, `a0e9af0`, `a930df4`, `2fdb9ff`.
- Current-head CI #1122: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47563393190. Await result and tablet acceptance before considering this increment validated.


### Settings Studio — Quran typography preview refinement (2026-12-05)
- The Quran preview inside Appearance Studio now uses the bundled offline Amiri Quran font (`AzkarFonts.amiriQuran`) instead of the platform default, and its preview line height is tuned for Quranic glyphs.
- This is a preview-only refinement; the persisted Quran size control remains independent from adhkar size. No religious source text or content data was changed.
- Commit: `234dab02c6d1cad453aac41cf99625335f4b0760`.
- GitHub Actions run: `47563605361` (queued at checkpoint; not yet validated). Do not mark Settings Studio complete until build, tests, and tablet acceptance pass.


## Aurora A/B theme library increment — 2026-12-06
- Confirmed the app is native Android Kotlin + Jetpack Compose + Glance.
- Added additive theme IDs `AURORA_A` and `AURORA_B`; all 28 existing theme IDs remain present and in their original order. Matching light/dark palette entries are available through Appearance Studio.
- Centralized the existing 30 light/dark app palettes (28 legacy + A/B) in `AzkarVisualTokens.kt` alongside shared spacing, radius, motion, touch-target, Quran typography, and A/B color tokens. Existing screen references continue to resolve through the shared palette lists.
- Corrected Aurora B muted/gold light tokens to the requested values. A/B palette values follow the supplied specifications.
- Fixed the Android emulator action's instrumentation command: the previous multiline conditional was split by the runner and failed with a shell parse error before Gradle tests ran. New workflow run #1208 is queued; no CI pass is claimed yet.
- Scope is a design-system/theme foundation increment, not completion of the full HYBRID screen redesign. The bundled offline fonts currently include Readex Pro and Amiri Quran; IBM Plex Sans Arabic is not yet bundled, so do not claim the A typography requirement is complete. Keep the existing font choices and user settings until a licensed/offline IBM Plex asset is added and verified.
- No counter, prayer-time, Qibla, Quran, widget, group, backup, or user-data logic was intentionally changed.


### Next implementation sequence
1. Verify workflow #1208 and inspect the instrumentation runner result.
2. Complete the HYBRID Compose screen work in small screen-by-screen increments; keep B focus mode and A palette as the hybrid default while retaining selectable A and B theme presets.
3. Bundle IBM Plex Sans Arabic (400/500/600/700) as an offline asset before assigning it to A; retain Readex Pro and Amiri Quran.
4. Replace remaining translucent/outlined prayer surfaces with the shared solid token surface where appropriate, and inspect the reported wide frame on device before changing its geometry.
5. Revisit daily-plan task progress against the actual counter target and add focused tests for reset/undo/hide/show-completed flows.
6. Ask for the original custom theme snippet/screenshot before restoring that specific user-provided theme; do not reconstruct it from memory.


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


## 2026-12-06 — Arabic fonts
The app now bundles IBM Plex Sans Arabic in four weights, Noto Naskh Arabic, and Noto Kufi Arabic. Existing Readex Pro and Amiri Quran assets remain intact. UI typography and adhkar typography have separate saved selections. Font assets are loaded from app assets to private storage on first use, so the choices work offline. The previous workflow's only JVM test failure was an outdated assertion expecting 28 themes after the two Aurora presets were added; the test now expects 30 and verifies both new IDs. Re-run the full workflow before treating this increment as validated.

## CI instrumentation reliability follow-up — 2026-12-06
- Exact run #1259 (47616797799, SHA 5af720e) passed JVM tests and instrumentation-test compilation; lint, Debug/Release APK builds, APK signature/metadata checks, and artifact uploads succeeded. Emulator instrumentation alone timed out after 20 minutes while the emulator boot was unusually slow; no assertion failure was identified in the available log.
- Added scripts/run-android-instrumentation.sh to check sys.boot_completed and collect logcat diagnostics even when the test command exits or is interrupted.
- Increased instrumentation step timeout to 45 minutes and emulator boot timeout to 1200 seconds. Current validation run #1261 (47620294949, SHA ee48b33) was in progress at this handover update.
- Run #1260 was skipped because the intermediate script-only commit did not contain the [build] trigger. Android app BUILD_NUMBER is still 6; Actions run number is not the same as versionCode.
- Do not proceed past phase 0 until the new current-head workflow completes all CI gates. Physical phone/tablet acceptance remains separate.

## Active UX/UI work
- Preserve existing data and features. Continue HYBRID design as A-style screen composition/colors with B-style Focus Mode; retain all 30 app theme directions and the bundled offline fonts (Readex Pro, Amiri Quran, IBM Plex Sans Arabic, Noto Naskh Arabic, Noto Kufi Arabic).
- Existing source increments include hierarchical adhkar browsing, collapsible prayer/settings sections, daily plan and tomorrow plan, live counter progress, counter reset/undo consistency, completion visibility settings, Focus Mode, and separate UI/adhkar font choices.
- Remaining Issue #2 work: navigation simplification, complete compact screen-by-screen redesign, prayer visual hierarchy, Settings Studio completion, editing/reordering adhkar and groups, typography/RTL/contrast/accessibility review, and phone/tablet acceptance.
- The exact earlier custom-theme code is not available in the current repo/history; do not invent it. Preserve existing theme choices until the original source is supplied.


## Content-store and accessibility regression fix — 2026-12-06
- Current-head instrumentation run #1265 did not merely time out: the emulator completed all 47 tests and reported 11 failures in `LocalContentPackageStoreTest`. Logcat identified the cause: nullable `batch.submittedAt` / `batch.changeSummary` values were encoded as JSON null, but the validator rejected null for these optional model fields. The resulting staged packages could not be read.
- Fixed the validator and aligned the JSON schema with the codec's nullable metadata contract; added a JVM regression test covering explicit null values. Required metadata and strict unknown-field validation remain unchanged.
- Fixed `AzkarAppearanceProvider` so user font scale 0.80x–2.00x is honored, matching `AccessibilitySettings`; added tests for boundaries and clamping.
- Latest fixes are committed to `main`. Wait for a successful CI run tied to the exact latest SHA before sharing a replacement APK. Artifacts from run #1265 predate the fixes and must not be represented as fixed.
- HYBRID visual work remains in progress: home/prayer/settings compact layouts, Settings Studio and physical phone/tablet review are still open.


## HYBRID home, prayer and appearance visual pass — 2026-12-06
- Home: solid secondary/tomorrow surfaces and a compact solid next-prayer card; the countdown and calculation logic were preserved.
- Prayer: solid upcoming-prayer card and a vertical six-prayer list with next prayer highlighted. Weekly/monthly timetable, sun path, Qibla and alert settings remain intact.
- Appearance Studio: four section panels are solid surfaces; existing glass settings remain available.
- Commits: `d5cc298`, `810b8aa`, `f4f986d`. The current latest source head is `f4f986d4ed9182aa23807ab5d9ea0621653a1161`. Only use an APK artifact from a successful workflow for this head or a later one.
- Remaining: physical-device and tablet acceptance, complete Settings Studio review, adhkar interaction QA, widget studio, and remaining offline Quran/backup items. Not yet complete.


## Test build 7 — 2026-12-06
- `BUILD_NUMBER` is now `7` (versionName remains `0.3.0-dev`) so the next signed APK can install as an update over the prior app build.
- Current source includes the content validator fix, 80%–200% font scaling, solid HYBRID home/prayer/appearance panels, and vertical six-prayer list.
- Latest build for the exact build-7 source is Actions run #1280: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47625557017. It is in progress; no APK is available from this run yet. Do not distribute artifacts from earlier SHAs as the build-7 package.


## Home layout and emulator test environment — 2026-12-06
- Home dashboard compact pass: solid surfaces (including tomorrow plan), Aurora A neutral borders, 22dp A card radius, 30sp prayer time and shorter progress bar. This addresses the earlier complaint about translucent/oversized home cards without changing prayer calculations or plan data.
- Run #1273: JVM tests passed, instrumentation test compilation passed, lint passed, Debug/Release APKs built, signature/metadata verification passed, and all APK/checksum/report artifacts uploaded. Instrumentation failed because Android `system_server` died in the emulator; logcat shows `DeadSystemException`, then `Can't find service: package` while installing the test APK. No Kotlin assertion was reported in this attempt.
- Changed emulator test image to Android `default` (no Google APIs) and guest RAM to 1536M to reduce background services/memory use. Confirm the latest run before marking phase 0 green.
- Continue prayer/Qibla and Settings Studio visual work and test on a physical Android device/tablet. No claim of full visual acceptance yet.


## Settings Studio and CI queue refinement — 2026-12-06
- Settings section tabs now have matching icons and settings cards use solid surfaces. No setting keys, persisted values, or callbacks were changed.
- CI runs are serialized per branch; a new build cancels superseded runs so only the latest commit consumes emulator resources.
- Continue final visual QA on Settings, Prayer/Qibla, and tablet widths; current APK artifact from #1273 is build-valid but its instrumentation run failed due emulator system-server death.


## 2026-12-06 — Next validation handover
- UX patch is based on the previously successful main-branch commit 0d030b32e00dab9f9cc9fdd458cb82c922f897a8: safe system-bar insets; temporary hide reset on home return; home opacity binding; plan-row navigation; target-aware percentage; midnight local-date refresh.
- Inspect the new Android Build workflow run and every job, including instrumentation. Do not distribute a new debug APK until CI status and artifact are verified.
- Physical acceptance: portrait phone and tablet header/tap targets; hide a completed dhikr, use Undo before leaving, then return home and reopen to confirm it reappears with its count intact; change Appearance Studio opacity and confirm home cards respond; tap a plan item and verify the correct destination; leave the plan open across midnight and verify tomorrow's date becomes today.
- Existing analytics/counter records must remain intact; verify daily, weekly, monthly, and yearly history after the patch.


## 2026-12-06 — Debug build 8
- App version remains 0.3.0-dev. BUILD_NUMBER advances from 7 to 8.
- Build workflow changed to Debug-only packaging and artifact upload; no Release APK is produced for this test cycle.
- The UX patch commit 936858c3e5946a27d155f3bf3150f0aed5b3de20 triggered run #1294 but was skipped because its commit message lacked [build]. This follow-up commit includes [build] to run validation.
- Verify workflow run result and artifact before telling the user a new APK is ready.


## 2026-12-06 — Mandatory handover after requirements consolidation
1. Read docs/MASTER_REQUIREMENTS.md first. It consolidates user requirements and distinguishes source-implemented, partial, open, and unverified work.
2. Read this file, PROJECT_STATE.md, ROADMAP.md, docs/DECISIONS.md, and docs/USER_ACCEPTANCE_REWORK_2026-12-05.md.
3. Latest user instruction: do not build anything. Continue code edits and GitHub maintenance only. Do not dispatch or trigger Actions. Existing #1295 was already active before this instruction.
4. App version is 0.3.0-dev; BUILD_NUMBER remains 7. Increment only when a new installable build is explicitly requested.
5. Restore hidden completed adhkar on both system Back and bottom-navigation Home. Preserve current-session Undo and all counts/events/achievement history.
6. Next source-only work: audit daily-plan persistence for editable/reorderable tasks, scheduled reminders, date-key continuity, and analytics retention; then complete adhkar/group edit/reorder workflows and Settings Studio controls. Keep the improved visual direction.
7. Do not claim portrait header, opacity, daily-plan navigation, midnight rollover, or analytics retention have passed device acceptance.


## 2026-12-06 — Daily Plan group-selection handover
- Read docs/DAILY_PLAN_SELECTION_SPEC.md before implementing this requirement.
- Implement the same picker for Today and Tomorrow: expandable groups, select-whole-group action, per-dhikr checkboxes, and mixed selection with individual exclusions.
- Persist dhikrId as the task identity. Never store or resolve a task by list position/index. Existing tasks must continue to open the same dhikr after source group reorder or dhikr rename.
- Prevent duplicate dhikr tasks within a date and do not cross-mutate Today/Tomorrow or historical days.
- Preserve reminder settings, task completion, counter state, counter events, and analytics history.
- The requirement is recorded but **not yet implemented or validated**. User's standing instruction: source/GitHub work only; do not trigger or run builds unless explicitly requested.


## 2026-12-06 — Daily Plan multi-group picker source implementation
- Implemented in DailyPlanDashboardScreen.kt. The selected-date dialog is shared by Today and Tomorrow.
- Main groups and subgroups expand/collapse; selecting a parent selects its current member dhikr IDs. Individual items can then be unchecked. Multiple groups may be mixed in one selection.
- All selections use Dhikr.id and persist to DailyPlanTask.dhikrId. Never refactor this to a list index or visible order.
- mergeDailyPlanTasksByDhikrId prevents same-date duplicate dhikr entries while preserving non-dhikr tasks.
- Unit tests were added in DailyPlanTaskProgressTest.kt but have not been run. Do not claim compile/runtime success.
- Next: inspect diff, run tests only after explicit build authorization, then verify Today/Tomorrow isolation, RTL/touch targets, stable navigation, and reminders on phone/tablet. Keep version 0.3.0-dev / build 7 until a new build is explicitly requested.

## 2026-12-06 — Daily Plan group rename/reorder source update
- DailyPlanDashboardScreen.kt now exposes per-group rename, move-up, and move-down actions in the selected date's adhkar-group summary. The same screen serves Today and Tomorrow.
- Group rename updates `DailyPlanTask.detail` for that group's dhikr tasks; task IDs and stable `dhikrId` values remain unchanged. Schedule/reminder/completion fields are copied intact.
- Group movement reorders the full set of member dhikr tasks as a unit and preserves the member order. Quran/non-dhikr tasks retain their relative order and positions among non-dhikr slots.
- Added JVM tests for rename preservation, group movement, member order, and boundary behavior. They have not been executed.
- Do not claim compile/runtime success. No build/CI/device validation was run. Keep 0.3.0-dev / build 7.
- Next: inspect current diff for duplicate display-name collision behavior, run tests only after explicit build authorization, then validate rename/reorder persistence and reminders on phone/tablet.
- Follow-up guard: duplicate group display names are rejected during rename to prevent two separate groups from silently collapsing into one summary group. A JVM regression test was added; it remains unrun.

## 2026-12-06 — Daily Plan individual task controls
- DailyPlanDashboardScreen.kt now has an edit action on each task row. It edits the task's plan title, scheduledTime, and reminderMinutes; the save path persists to the currently selected date and calls DailyPlanAlarmScheduler.scheduleUpcoming.
- Each dhikr row has up/down controls. `moveDailyPlanTaskWithinGroup` swaps the item with its adjacent member in the same `detail` group; it does not intentionally move it into another group.
- `updateDailyPlanTaskDetails` rejects blank titles and reminder values outside 0–60; UI validates time as HH:mm or blank.
- Editing is plan-local: it does not change canonical dhikr text, dhikrId, target, completed state, counter values, or group label.
- Regression tests authored in DailyPlanTaskProgressTest.kt; not executed. No build or device validation. Keep 0.3.0-dev / build 7.

## Home Studio handover — 2026-12-06
- Read `docs/HOME_STUDIO_SPEC.md` before implementation.
- User wants controls for Home transparency, theme/colors, fonts, background, icon families/size, and card appearance.
- Audit existing appearance preferences/provider and Home screen first; avoid duplicate settings and preserve all existing theme IDs/user selections.
- Implement Home-only inheritance/overrides, live preview, Apply/Cancel/Reset, and per-card customization with safe versioned persistence.
- No build, no Actions dispatch, no tests run, no BUILD_NUMBER increment until explicitly authorized. Current version/build: 0.3.0-dev / 7.

## Home Studio — source implementation checkpoint (2026-12-06)
- Home-only appearance model, persistence, and first UI wiring are now present in source. See `docs/HOME_STUDIO_SPEC.md`.
- Implemented: background/surface/accent HEX colors, solid/glass/outlined/elevated cards, opacity, corner radius, semantic icon treatment/scale, optional independent Home font family/scale, sample preview tile, and Home-only reset.
- Domain tests were added but not run. No build/CI/device validation. Keep version 0.3.0-dev / build 7.
- Next: inspect compile-sensitive Compose changes, complete image background and true icon packs, per-card overrides, spacing/density, contrast protection, and transactional Apply/Cancel. Do not build until user explicitly authorizes.

## Home Studio review notes — 2026-12-06
- Home appearance is stored independently and the new AppSettings property is last in the constructor to preserve existing positional compatibility.
- Home foreground text/muted/accent colors use a contrast adjustment against the custom background and blended card surface.
- This does not replace WCAG/device review. No build, tests, or device validation have been performed.


## Home Studio continuation — 2026-12-06
- Home Studio now includes persistent card padding, section spacing, and three density presets in addition to the previously recorded colors, card styles, radius, icon treatment/scale, and typography controls.
- The latest source edits are recorded in the repository history; tests/build/device validation have not been run.
- Remaining Home Studio scope is explicitly listed in docs/HOME_STUDIO_SPEC.md. Do not mark the feature complete until the image background, real icon packs, per-card overrides, transactional preview, typography controls, and accessibility/device checks are addressed.
- Build policy remains source/doc-only. Do not trigger CI or change version/build number without the user's explicit instruction.


## Home Studio persistence follow-up — 2026-12-06
- Commit `3cda278eb2e6e5f68cf909f011cc2574f0d89245` completes persistence for image references/selection, image fit and overlay, Home-only theme mode, text colors, typography metrics, and per-card overrides.
- JSON decoding is bounded and validates image-reference shape and card override keys/values; defaults preserve older installs.
- Do not infer UI completeness from persistence: crop focal point, protected overlay rendering, icon artwork catalogs, per-card editing UI, theme rendering, typography controls, and accessibility/device review remain open.
- No build/test/CI/device validation. Do not trigger builds. Version 0.3.0-dev / build 7 unchanged.

## Home Studio source implementation handover — 2026-12-06
- Current source now includes image focal-point X/Y controls, consistent preview/live image alignment, selectable image fit, and a 25–85% protective overlay.
- Five icon artwork treatments are connected across primary dashboard icon placements. Per-card controls include visual style, opacity, radius, padding, spacing, colors, text scale and icon scale; global settings remain fallback and reset-to-global removes the selected override.
- Home-only theme mode and foreground colors are applied; font family, scale, weight, line-height and letter spacing are reflected in the preview/live dashboard.
- Apply saves the draft. Cancel closes the editor after discarding unsaved settings and cleaning up newly imported draft images.
- Tests were extended but are not run. No build/CI/device validation. Version 0.3.0-dev / build 7 unchanged.
- Next gate is source review plus authorized test/build, followed by physical phone/tablet review. Do not claim device acceptance before that review.


## Home Studio handover — 2026-12-06
- The Android Compose Home Studio source now includes app-private multi-image backgrounds (12 max / 20 MB each), crop/focal positioning/overlay, five icon artwork families, per-card inheritance/overrides for 11 dashboard cards, independent Home theme, and expanded typography.
- Home Studio edits are staged in memory; Apply persists before cleaning replaced private assets, Cancel/close discards the draft and its newly imported images.
- Model tests were added but not run. No Gradle build, CI run, or physical device QA was performed.
- Remaining acceptance: device testing on phone and tablet, photo permission/storage lifecycle checks, large text and screen-reader checks, and native HarmonyOS parity.
- Preserve the source-only policy: do not build or increment version/build without explicit user instruction. Version 0.3.0-dev / build 7.

## Cross-screen review handover — 2026-12-06
- Shared typography now reaches Content Management, Daily Plan, Settings, Appearance Studio and bottom navigation in addition to the main Adhkar/Home/Prayer/Quran/Widget screens.
- Prayer setup was previously misrouted into Widget Studio. It now opens an in-screen editor, validates the schedule, and persists via SharedPreferencesPrayerDashboardRepository.
- Corrected an extra parenthesis in the Home prayer card Surface call. Static delimiter checks passed for the modified MainActivity and PrayerDashboardScreen source files; no compiler/build claim.
- Continue source-only review unless the user explicitly authorizes a build. Do not change VERSION or BUILD_NUMBER. Remaining gate: regression of every action and physical device QA on phone/tablet.


## Version/artifact and Huawei warning handover — 2026-12-06
- User requires the app version to be visible in the APK/ZIP deliverables and reports Huawei marks the APK as a threat, requesting an option to open it.
- Current source: VERSION 0.3.0-dev, BUILD_NUMBER 7; Gradle uses these for versionName/versionCode and BuildConfig. Debug application ID is `ai.bfb.azkar.debug` (suffix from build.gradle.kts); base application ID remains `ai.bfb.azkar`.
- Updated drawer version block shows version, build number, and installed application ID with stronger visual hierarchy.
- Updated `.github/workflows/build-android.yml` to remain manual-dispatch only and Debug-only. On a future authorized run it creates a versioned APK plus a ZIP containing APK, BUILD-INFO, SHA256SUMS, and SIGNATURE-INFO; ZIP gets its own checksum and artifact names include version/build.
- Read `docs/HUAWEI_INSTALL_TRUST.md` before any signing change. Do not promise or attempt to force an "open anyway" choice; the system installer/security center owns that UI. A debug signature/sideloading warning cannot be solved by hiding app behavior.
- Do not change application ID or signing identity until the fingerprint of the already-installed APK is known. A signing mismatch can block update-over-install. Never commit signing material.
- No build, tests, CI, APK/ZIP output, signing-key change, or Huawei device validation. Keep version 0.3.0-dev/build 7.
- Next evidence needed: exact Huawei warning text and the security app/engine that displays it; current installed APK certificate fingerprint; then plan a stable publisher signing path without uninstalling or losing app data.


## Prayer accuracy/scheduling follow-up — 2026-12-06
- `PrayerDashboardScreen.kt`: added an offline Egyptian city dropdown. A selected city fills name/timezone/latitude/longitude; user can still edit coordinates and timezone. No runtime location permission is requested by this selector.
- The prayer screen's `LaunchedEffect(settings)` now calls scheduler reconciliation for every non-null saved settings state, even if notification/iqama/smart-silent options are all off. Scheduler cancellation runs before checking selected prayers, so obsolete pending alarms are removed.
- `PrayerAutomation.kt`: prayer scheduler now creates a rolling 7-day window rather than 31 days; a dedicated local-midnight refresh alarm replenishes the window without cancelling same-minute sibling events. This avoids the previous worst-case pending-alarm volume when several automation modes are enabled.
- `PrayerTimeCalculator.kt`: seasonal solar angle uses `date.lengthOfYear()` so leap years use 366 days.
- Added unexecuted regression tests for chronological times on leap/common-year dates and Cairo DST offset.
- Still needs real-reference calibration: calculated method is an offline solar estimate; verify against official Egyptian authority timetable for Cairo/Giza and other cities before claiming minute-level accuracy. Device location, exact alarm permissions, reboot, time/timezone change and seven-day rolling replenishment need physical QA.
- No tests/build/CI/device validation. Version 0.3.0-dev / build 7 unchanged.

- Official calibration reference: Egyptian Survey Authority page `https://www.esa.gov.eg/praytimes.aspx`; Cairo 2026-12-06 table added to `PrayerTimeCalculatorTest.kt` (05:05, 06:37, 11:46, 14:36, 16:55, 18:17; tolerance 2 minutes). Details in `docs/PRAYER_TIMING_ACCURACY.md`. This test has not been run.


## Home Studio illustrated icon follow-up — 2026-12-06
- `HomeIconFamily.ILLUSTRATED` added and surfaced in Home Studio as "رسومات أصلية".
- `HomeDashboardSemanticIcon` now has a dedicated `HomeIllustratedIcon` Canvas branch with icon-specific art for morning, evening, prayer, favorites, widgets, settings, Quran, time, tasbih, Qibla, plan, and collections.
- Existing families remain unchanged. Persistence uses enum names, and the new enum member is appended to preserve prior stored values.
- Added an unexecuted model test. Static delimiter scan passed for MainActivity/AppSettings; no compile or runtime verification.
- Home Studio already has source wiring for photo library, crop/fit/focal positioning, overlay, per-card style/opacity/radius/spacing/padding/color/font/icon overrides and reset-to-global. Runtime QA still pending.
- No build/tests/CI/device validation. Version 0.3.0-dev / build 7 unchanged.


## Daily Plan audit follow-up — 2026-12-06
- `MainActivity.kt`: Home daily-plan percentage now calls `dailyPlanTaskProgress(task, counterProgress, counterTargets)`, so the headline percentage uses the same current per-dhikr target overrides as the completed count and task rows.
- `DailyPlanAlarmScheduler.kt`: a dedicated local-midnight refresh alarm advances the today/tomorrow window. Normal task reminders do not reschedule the whole set, avoiding collisions when multiple tasks share a reminder time. The refresh is independent of POST_NOTIFICATIONS permission.
- Tests/build/device QA not run. Version 0.3.0-dev / build 7 unchanged.

- `QiblaCompass.kt`: rotation-vector matrix now remaps axes for display rotation 0/90/180/270 before reading azimuth; this removes the portrait-only assumption. Must be checked with actual sensor hardware and landscape/tablet orientation.

- Daily Plan reminder notification IDs now use the positive 31-bit task-ID hash instead of a 10-bit range, reducing overwrite collisions for larger plans.

- `MainActivity.kt`: Daily Plan → dhikr navigation no longer sleeps 220 ms and reads a stale captured list. It stores a pending stable dhikr ID and a `LaunchedEffect` waits for `visibleAdhkar` to recompute before scrolling. It now sets browse level 2 even for dhikr with no subgroup. Only the selected completed item is removed from session hide/dismiss sets; counter and history remain unchanged.

- Home Studio preview now resolves selected card style/surface/opacity/radius/padding/accent/font/icon overrides and contrast. It is still source-only; verify preview parity against the actual Home dashboard during device QA.

- Home preview now uses the global font family/scale when Home typography follows global settings, and independent Home font settings otherwise; solid-color preview uses the configured Home background.

- `MainActivity.kt`: introduced `returnHomeAfterStatistics`. Home Today/Tomorrow cards and notification-launched Daily Plan return to Home on Back; drawer-launched plan returns to the previous Adhkar view. The selected task's direct navigation still leaves the plan and opens the dhikr/Quran screen.


## Prayer accountability source batch — 2026-12-06
- Source files added:
  - `domain/prayer/PrayerAccountability.kt` — pure models and state/summary rules.
  - `data/prayer/SharedPreferencesPrayerAccountabilityRepository.kt` — isolated local per-day JSON snapshots and follow-up settings.
  - `PrayerAccountabilityPanel.kt` — collapsible daily UI and period summaries.
  - `domain/prayer/PrayerAccountabilityTest.kt` — domain tests authored, not run.
- Existing files integrated:
  - `PrayerDashboardScreen.kt` embeds the panel.
  - `PrayerAutomation.kt` schedules post-prayer follow-up through the existing seven-day rolling scheduler.
- Follow-up is off by default to avoid unsolicited notifications; when enabled its default delay is 30 minutes. It supports per-prayer disable and optional custom delay. If notification permission is unavailable, no notification is shown; no permission is bypassed.
- Notification body tap now launches the Prayer Dashboard with the accountability panel expanded. Three notification actions record congregation / on-time / not-yet directly in the scheduled local-date record; the not-yet state is not counted as missed. The panel remains available for editing the structured reason and make-up state. Free-text notes are intentionally excluded until encrypted notes storage is implemented.
- The accountability repository uses its own SharedPreferences namespace and a schema version. Do not merge it into the general settings blob or change existing user preference keys.
- No new package/application ID, no duplicate alarm receiver, no copied sample calculator, no build-number change, and no generated artifacts. Tests/build/CI/device validation are pending.

- Widget integration: `DashboardWidgetElement.PRAYER_ACCOUNTABILITY`, Glance rendering in `AzkarWidget.kt`, Widget Studio preset/element label, canvas template preview, and catalog template `prayer-accountability`. It uses the same accountability repository and widget instance configuration; no additional AppWidgetProvider or static placeholder widget was added.
- `WidgetRefreshWorker.requestRefresh(context)` enqueues a best-effort one-time refresh after notification actions. WorkManager/widget delivery timing is system-controlled.


## Offline Adhan audio — 2026-12-06
- Added per-prayer local audio selection, persistent URI access, individual prayer toggles, playback gain, test-play/stop controls, and an Android mediaPlayback foreground service.
- The service uses the existing PrayerAlarmReceiver event and prayer scheduler, requests audio focus, pauses/resumes on transient focus changes, stops on permanent focus loss/completion, and exposes a stop action in its ongoing notification.
- No network audio, bundled recording, forced system volume, or DND bypass. User-selected local audio only.
- Build number is advanced to 9; run a fresh current-HEAD [build] workflow before distributing. Previous build 8 is stale relative to current main.
- Verify URI permission persistence, all five prayer mappings, alarm delivery, stop/completion, focus changes, denied permissions, reboot/timezone changes, and Huawei/Samsung behavior. HarmonyOS requires a separate native implementation.


## Build 10 handover — 2026-12-06
- Current verified evaluation build: `0.3.0-dev`, build 10, Debug package ID `ai.bfb.azkar.debug`.
- Run #1325 succeeded: 151/151 JVM tests passed; instrumentation sources compiled; emulator execution was skipped on push; lint reported 0 errors and 33 warnings; Debug APK and ZIP metadata/signature/checksum verification succeeded.
- APK and ZIP hashes, certificate fingerprint, and run source commit are recorded in `docs/BUILD_REVIEW_2026-12-06.md`.
- Adhan audio implementation is committed: local audio per prayer, persisted URI access, independent prayer toggles, playback gain, test-play/stop, foreground mediaPlayback service, and audio focus.
- The APK is a Debug build. Its signing certificate differs from build 8; do not assume in-place update compatibility. Back up app data before any uninstall/reinstall. Establish a stable protected signing key for future update continuity.
- Still required: manual emulator-backed instrumentation dispatch, physical Samsung/Huawei install and playback tests, Huawei warning review, exact-alarm/Doze/reboot/timezone checks, and HarmonyOS-native audio implementation.


## Centralized agent handover — 2026-12-06
- Active board: [`AGENT_TASKS.md`](../AGENT_TASKS.md).
- Execution plan: [`docs/AGENT_EXECUTION_PLAN_2026-12-06.md`](AGENT_EXECUTION_PLAN_2026-12-06.md).
- Current priority: reproduce the user's report that adhkar file import is not working; inspect the complete Android document-picker → URI read → format detection → parser → DRAFT stage path and add instrumentation tests.
- Last verified evaluation: build 10 / run #1325 on source SHA `24fcb2c`; 151 JVM tests passed, lint 0 errors / 33 warnings, instrumentation sources compiled, emulator execution skipped, Debug APK/ZIP and checksums uploaded.
- Debug certificate differs from build 8; do not promise update-over-install or advise uninstalling without a data backup.
- No new build was dispatched. Keep Debug-only and wait for explicit user authorization before the next build.


## Handover — Encyclopedia integration and expanded team — 2026-12-06 17:30 UTC
- User explicitly requests that, after the encyclopedia workbook is completed, reviewed, and documented, its content be extracted and merged into the Azkar app.
- Four workstreams added: I (encyclopedia editorial/source verification), J (Settings Studio), K (Quran/mushaf integrity), L (visual system/cross-app UI). They are centrally coordinated roles; do not claim independent background execution.
- Required content pipeline: immutable original workbook → reviewed version with source/status/worksheet-row/category metadata → attributed schema-versioned JSON package → DRAFT import → human review/approval → app integration with preservation and regression tests.
- User agreed to include al-Mishishiyya, Salat al-In'am, and the named Hizbs in the candidate/research register. This does not authorize invented or uncertain text: exact source/edition and wording must be recorded; unresolved items stay pending. Fath al-Aqfal remains unverified until a credible source is located.
- Salat al-Madad remains user-supplied ijtihadi wording, not a Prophetic hadith. Preserve it and label accurately.
- Current board: `AGENT_TASKS.md`; execution plan: `docs/AGENT_EXECUTION_PLAN_2026-12-06.md`; master roadmap: Issue #1.
- Latest main HEAD checked: `3fa4794b5d546183906cf85eaa32f990f14b7d2f`. Actions #1340–#1345 skipped (documentation pushes). Last verified app CI remains build 10 / run #1325 on `24fcb2c`; no current build dispatched.
- No workbook modification, content package export, or app merge has yet happened. The uploaded XLSX parsed content was not available through Files and the prior Excel editing attempt was blocked. Resume from the exact uploaded source; do not infer unseen cells.


## Handover update — 2026-12-06 17:55 UTC
- Exact uploaded XLSX inspected read-only: 12 worksheets; sheets 3–11 are nine category tables; sheet 1 is index, sheet 2 consolidated duplicate view, sheet 12 development map. Category columns: مسلسل، الذكر، عدد المرات، الفائدة، السند، التوثيق، ملاحظة التوثيق.
- Root cause: previous XLSX importer read only sheet 1 and required separate title/body columns; workbook category sheets have a single الذكر text column.
- Main now includes multi-sheet XLSX intake, skipping index/consolidated/map, preserving exact text, source, benefit, file documentation status/note and worksheet/row provenance; nonnumeric repetition wording is held for editorial review. Regression tests were added.
- CSV groupName alias and JSON 10 MiB staging cap are also now on main.
- Draft PR #3 was closed as superseded; its changes were ported directly to main, not merged from the PR.
- Validation remains pending: run unit/full JVM suite, test the exact workbook via SAF on Android, verify all nine categories and expected record count, no duplicate consolidated records, no text loss, and no impact to existing user data. See issue #4.
- Content editorial review, revised XLSX, attributed JSON export and app merge are not done. Keep all content DRAFT until human review and approval.
- Quran offline package validation code is present, but the actual source package is not bundled/installed by this audit. Tafsir and audio recitation remain unavailable.
- SettingsDialog has General/Prayer/Groups/Each Dhikr sections; AppearanceSheet contains collapsible studios. Full control-to-persistence audit remains open.
- No APK build dispatched; do not increment version/build number.


## Workstream routing addendum — 2026-12-06 18:02 UTC
- Editorial workbook verification and reviewed XLSX/JSON export: Issue #8.
- Importer validation remains Issue #4; expected source count is 271 records across the nine category sheets.
- Specialist audit issues: Quran #5, Settings #6, visual system #7.
- Latest verified main HEAD at this checkpoint: cbde6440d22a6127456b359ee182afb13c3d4f8a. Latest Actions #1369–#1371 were documentation-only and skipped. No build/test run has been performed for the new importer changes.


## Handover — 2026-12-06 19:55 UTC
- Source checkpoint before docs sync: `46b390f46f50ddc4b77a09ce679890ea91811a89`; product version/build remain `0.3.0-dev / 10`.
- Import flow now has a new content-based detector for generic SAF provider MIME/name responses and runs read/parse/decode/stage work on IO dispatcher. Existing DRAFT-only lifecycle and 10 MiB limit are preserved. New tests are authored but not run.
- Next import verification: run unit suite; test JSON, CSV and multi-sheet XLSX through actual Android document picker on Huawei MatePad and Samsung; capture URI provider MIME/display-name and error details; verify expected record count and no approved-content or progress loss.
- Quran now has local durable ayah reflection data and an ayah-sheet editor, plus a sequential wird slice engine with wrap-around and exact ayah lookup. Unit/instrumentation tests are authored but not run.
- Reflection storage is plain app-private SharedPreferences, not encrypted. Do not sync or back it up until encryption and privacy policy are implemented.
- Quran remaining: Daily Plan/Glance bridge, full corpus fixture/boundary tests, verified licensed tafsir/asbab/recitation, and Arabic-safe share-card typography review.
- No Gradle tests, CI, APK build, emulator, or device test was run. No build number, version, package ID, Quran text, workbook or approved content was changed.


## Follow-up handover — 2026-12-06 20:00 UTC
- Latest source checkpoint is `073e983b280bc962728f4ae927b16c8d60c45700`.
- Quran index validation now rejects duplicate/non-sequential ayahs and regression tests include a missing-surah gap.
- Import detector is intentionally aligned to comma-delimited CSV; semicolon-delimited files are not falsely accepted.
- All new tests are source-only at this point. No successful current-source CI, Gradle test, APK, or device acceptance is available.


## Executive handover — 2026-12-06 19:55 UTC
- User authorized closing only genuinely accepted work and parallel execution of remaining specialist workstreams.
- Current implementation additions recorded in AGENT_TASKS.md have not yet passed current-HEAD test/device validation; do not close Issues #4 or #5 on code presence alone.
- Completed Dropbox settings-reference inspection/comparison is a closed subtask. The settings implementation matrix and floating-bubble feasibility work remain open; Issue #9 remains open.
- Run workstreams with non-overlapping file ownership. Central integration must review changed files, tests, risks, and dependency effects before merging.
- No autonomous background agent execution is evidenced by the repository board. Do not represent task allocation as background agents running.
- Keep version 0.3.0-dev / build 10. Do not dispatch a build or claim a new APK until explicitly authorized.


## Adhan diagnostics continuation — 2026-12-06
- The alarm receiver now logs foreground-service launch failures without logging the selected audio content URI.
- The playback service now logs foreground initialization exceptions, audio-focus denial, MediaPlayer setup/preparation/start errors, and MediaPlayer error callbacks. Cleanup paths remain active.
- Source commits: `6c62a36c1bd1c6a27edf12cd9c4ae48231c83783`, `e6efb21eefb804b28688df7363f3502503c6a70d`.
- These logs improve diagnosis only; they do not prove Android 14+, Doze, reboot, provider URI persistence, or Huawei/Samsung playback. No current-HEAD tests/build/APK are claimed. Version/build remain `0.3.0-dev` / `10`.


## Quran daily-plan navigation — 2026-12-06
- Daily-plan Quran tasks are now resolved against the installed offline Quran package and open the reader at the exact starting page for Surah, Juz, Hizb, or page-range targets.
- Target resolution accepts Arabic-Indic/Eastern Arabic-Indic digits, matches Surah names against package metadata, and rejects missing/invalid targets rather than silently opening page 1.
- Reader persists the resulting page with the existing last-read-page preference. This is a starting-location integration only; per-task read-range progress/completion sync is not yet implemented.
- Implementation commits: `080c6b7e541ec994354113858dc86ead76fc9859`, `e97892534ca1234f83eaa3d836ce47745cde00d3`, `66211581040290e5192564822a150658f4968024`, `cd1c582322a4a6108f2c26a17ab989c6abcb22ba`, `a14b9ae6190f0efd6c3ee780500d787edb106b3f`.
- Test source added but not executed; no current-HEAD build/APK is claimed. Version/build remain `0.3.0-dev` / `10`.


## Quran target-range resolver — 2026-12-06
- Resolver now returns `QuranWirdPageRange(firstPage, lastPage)` for all four task kinds, while preserving `resolveStartPage` for the existing navigation path.
- Surah, Juz, and Hizb bounds are calculated from all matching ayahs in the installed corpus; explicit page tasks use their entered range and require matching corpus records.
- Regression tests cover full intervals and invalid/missing targets. Source commits: `ba086b92ff336f45281a05c929f8926d7dd5df5e`, `1513b210f78c39b0ca6f30ea09fcca74992ee8fb`.
- Tests/build remain pending. Per-task progress persistence and reader-to-plan synchronization are still not implemented. Version/build remain `0.3.0-dev / 10`.


## Quran daily-plan progress integration — 2026-12-06
- Daily plan passes the exact selected date and task identity to the reader. Reader records the opening page and subsequent page changes against that task only after the initial target page is applied.
- `DailyPlanStore` persists distinct visited page numbers under a date/task key with the resolved range. Out-of-range visits are ignored; changing the target range resets incompatible stored progress.
- Daily Plan shows `opened pages / total pages`, derives Quran task completion from the full range, disables manual checkbox completion for Quran tasks, and includes computed completion in the weekly indicator.
- This is explicitly a page-open tracker, not proof of reading. JVM regression tests were added but not executed; no instrumentation test/build/APK or physical-device test is claimed.
- Next: execute current-HEAD unit/lint/instrumentation compile checks, add repository round-trip tests, and verify reader navigation/progress restoration on phone and tablet. Version/build remain `0.3.0-dev / 10`.

- Added `DailyPlanStoreTest` instrumentation source to verify Quran page progress survives repository reload and ignores duplicate/out-of-range visits. The test uses an isolated future date/random task ID and restores any prior preference values. It remains unexecuted.


## Quran reader return-navigation correction — 2026-12-06
- Fixed the Daily Plan → Quran → Back path: it now returns to the originating plan instead of Home, allowing the persisted page-visit progress to be seen immediately. Standalone Quran reader still returns Home.
- Cleared active Quran task/date/range state when switching destinations through bottom navigation, preventing a stale task context from carrying into another reader session.
- Commits: `00d65d3dc4c787eab4ecd97e04b7b24386941042`, `8e94758856e1004dfe9eb4bd25e572c063ce47a7`.
- Not yet validated by tests, lint, build, or device testing. Keep version/build `0.3.0-dev / 10`; no APK/build workflow dispatched.


## Repository status reconciliation — 2026-12-06 21:17 UTC
- Latest code-bearing source checkpoint: `a14b9ae6190f0efd6c3ee780500d787edb106b3f`.
- Current `main` HEAD: `a56accd5b44a1567d04757356c19716b2239446c` (documentation-only commit after the source checkpoint).
- Current-HEAD Actions run #1483 (`47701835328`) concluded `skipped`; it is not validation evidence.
- Quran task page tracking and reader return-navigation corrections are source-implemented but not verified by current-HEAD tests, lint, build, or device testing.
- Importer end-to-end reproduction and prayer/Adhan runtime acceptance remain open. No workflow dispatch or APK generation was performed. Version/build remain `0.3.0-dev / 10`.


## Quran progress integrity correction — 2026-12-06 21:20 UTC
- Current code-bearing `main` checkpoint: `a139dcfc029098eb0adf07a6eac2987802dae372`.
- `DailyPlanStore.loadQuranProgress` now rejects malformed JSON, invalid ranges, and out-of-range page entries rather than silently returning empty progress. `recordQuranPage` consequently aborts without replacing the corrupt stored payload.
- Daily Plan shows the read error for the selected date. Weekly history still uses a zero-progress fallback for malformed historical dates; a visible historical-integrity indicator remains open.
- Added instrumentation source `corruptQuranProgressIsReportedAndNeverOverwritten`; it is not executed. Current-source tests/lint/build/device validation remain pending. No APK generated; version/build remain `0.3.0-dev / 10`.


## Daily Plan data-integrity follow-up — 2026-12-06
- Historical finding at source checkpoint `a139dcfc029098eb0adf07a6eac2987802dae372`: malformed saved JSON was converted to `emptyList()`. The defect is now corrected in the source; see the backup-gated recovery entry below. Issue [#11](https://github.com/Mohammedazizhedia/Azkar/issues/11) remains open pending test execution and device validation.

## XLSX partial-import safety correction — 2026-12-06
- Source fix: `AdhkarXlsxImporter.importDraft` now aborts on a missing or malformed eligible worksheet and includes that worksheet's name in the error. It no longer silently drops a category sheet and returns the remaining records as a normal DRAFT package. Intentional index/consolidated/taxonomy exclusions remain explicit.
- Added a multi-sheet regression test source: one valid category plus malformed second category must fail and name the second sheet.
- Commits: source `eb023768778e4ef6915ad204f5799d6f054de701`; test `1b1802f8982ad236c29caf719c8c3ebe6a0ea925`.
- Not yet executed: focused tests, full JVM suite, lint/compile, SAF picker-to-stage, or physical Samsung/Huawei validation. Keep issue #12 open until acceptance evidence exists. No build/APK; version/build remain `0.3.0-dev / 10`.

## Content package storage integrity — 2026-12-06
- Static review found corrupt package JSON was returned as null by `readIfExists`, making an unreadable existing revision indistinguishable from an absent file. `stage()` could overwrite it; activation/rollback also needed to validate the current snapshot.
- Corrupt files now raise an explicit integrity error; only missing files return null. Staging, activation, approval, and rollback fail safely without replacing corrupt content.
- Added instrumentation test source for preserving corrupt staged/current files. Source `fb58b5eb5209bcb10e07d7b98b7948042e4461f2`; tests `2c8a6cf3cbde6c42ea4c5373ba57628c7197a110`, `6ce2fa61814512790c5940ff660a61dba2787e1d`.
- Issue [#13](https://github.com/Mohammedazizhedia/Azkar/issues/13) remains open. Tests, lint/compile, and UI/device validation not run. No APK; version/build remain `0.3.0-dev / 10`.

## Strict UTF-8 import handling — 2026-12-06
- SAF CSV/JSON input now uses a strict UTF-8 decoder with malformed/unmappable input reporting. This prevents silent replacement-character corruption of Arabic source text.
- UTF-8 BOM is removed explicitly before parsing; test source covers Arabic diacritics, invalid byte sequences, and BOM.
- MainActivity commit `dfba7e4f5f9591d4bbfcaf48c24903e301cc6374`; decoder commit `9b803577b1dc8f624240430b45273821bb02e090`; tests `e3c5af646a1bb678f9c6c6ee511cb8416087b32e`.
- Tests, lint/compile, and SAF provider/device validation remain unexecuted. Issue #4 remains open; no build/APK; version/build remain `0.3.0-dev / 10`.

## CSV parser integrity correction — 2026-12-06
- Static review found the CSV parser toggled quote state whenever it encountered a double quote, including quotes embedded in unquoted fields. Malformed input could therefore be accepted with shifted cell boundaries.
- Parser now tracks quoted and post-closing-quote states, rejects quotes inside unquoted fields and unexpected trailing characters, and preserves escaped quotes/multiline cells.
- Regression test source covers malformed quoting and multiline Arabic text.
- Source commits: `6ca34960e5cb36af6af538fc015200bb88ee38fe`, `eebdc72ca43b0bec8a723854b5a53a8f7a85dda8`; test commit: `6ee27997453d8334098da538c727447c9ac43260`.
- Not executed: focused tests, full JVM suite, lint/compile, or real-file SAF validation. Issue #4 remains open; no build/APK; version/build remain `0.3.0-dev / 10`.

## Daily Plan data-loss protection — 2026-12-06
- `DailyPlanStore.load(date)` now surfaces malformed task JSON/fields as an integrity error; it no longer silently returns an empty list.
- `save(date, ...)` first validates the existing saved payload and refuses to replace corrupt data. Copy-from-today and completion updates also use guarded reads.
- Selected-day UI displays the load error; weekly history marks unreadable days with `!` and an integrity warning rather than silently calculating zero progress.
- Added instrumentation test source that writes malformed JSON, asserts load/save fail, and verifies the exact original raw value remains stored.
- Commits: source `c54dbdd8f90ac9f68ad7ec0e5428f8d33077708c`, weekly marker `136a3fd87c0c48331a55acff2ba9af5d04a2e2cc`, test `ea805fb7070edcaf3efef0d7a81d79165837436d`.
- Added backup-gated recovery: export the exact raw JSON through Android's document picker, then explicitly confirm replacing the corrupt date with an empty plan. The reset verifies that the stored value still matches the exported copy. Added instrumentation test source for matching-backup reset and stale-backup rejection.
- Recovery source commit `ba92f77d3c316c265722bbdc4d0a29375d18865f`; recovery test commit `ad06f4d4057337b7eca9d327861859b5626459a2`.
- Not yet executed: instrumentation, full JVM suite, lint/compile, or physical-device testing. No build/APK; version/build remain `0.3.0-dev / 10`.


## Debug evaluation build request — 2026-12-06
- User authorized creating an evaluation build from the current `main` source after the content-store integrity changes.
- Requested output: Debug APK and versioned ZIP only; keep `VERSION=0.3.0-dev` and `BUILD_NUMBER=10` unchanged.
- Run the repository's Android Build workflow, including its configured tests, lint, APK verification, and artifact packaging. Record actual outcomes and any failures after the run completes.


## Debug build compile fixes — 2026-12-06
- First authorized build run `47705569197` exposed compile errors: missing `QuranWirdPageRange` import in `MainActivity.kt`, and nullable default count being concatenated into CSV selectable options.
- Fixed the import and retained the already validated non-null CSV options list without adding a nullable default.
- Fix commits: `7965a770f4810b2e7d31aa5349f24e90bd033ca7`, `e885cd382391c25035b72b481ea3908a54ee4f40`.
- Re-run the Debug build and record actual test/build results; version/build remain `0.3.0-dev / 10`.


## Debug build test fixes — 2026-12-06
- Second build run `47705889763` compiled and produced a verified Debug APK/ZIP, but the JVM suite reported 5 failures out of 188.
- Four failures shared a CSV importer defect: blank/ambiguous repetition counts were incorrectly marked FIXED despite having no numeric default. They now require editorial review; selectable alternatives remain non-null and unchanged.
- The remaining failure came from a Daily Plan test fixture labelling a generic non-dhikr task as a Quran page task; the fixture now uses COLLECTION. Quran-specific tests explicitly retain QURAN_PAGES.
- Fix commits: `7eb1c6029069881100e3018f38c906b5712f6ca3`, `78159a36291a4773e89c48f146264986cfcecca6`.
- Re-run tests and rebuild; version/build remain `0.3.0-dev / 10`.


## Verified evaluation build 10 — 2026-12-06
- Successful GitHub Actions run: `47706432584` — https://github.com/Mohammedazizhedia/Azkar/actions/runs/47706432584
- Source commit built: `a42d16e8b6591eebe209a789ee5e2e5de3d8918f`; current subsequent UI source fixes are in `abdfaeb6ee78485f4b3cfb5921ea9e37aff803da` and `71247f8b45132375f3874e6559aba9b408dd4e5b` and are NOT included in this APK.
- JVM unit tests: 188/188 passed. Android instrumentation Kotlin compilation passed. Emulator instrumentation execution was skipped because this run was push-triggered, not manual-dispatch.
- Debug lint and APK assembly passed; APK signature and package version metadata verification passed. 33 lint warnings, 0 lint errors.
- Output: `Azkar_v0.3.0-dev_build10_debug.apk` and `Azkar_v0.3.0-dev_build10_debug.zip`. APK SHA-256: `2baa11e440a308d19a4a51647947465f19dba0c7696118236e9070e5dc872e0d`. ZIP SHA-256: `dbc1e20536e655a0dc20110b1d0b16219d7d02ae86cd2c92db69af5d9dd37654`.
- Artifacts are retained by GitHub Actions until 2026-12-20. Version/build unchanged: `0.3.0-dev / 10`.

## Content integrity UI follow-up — 2026-12-06
- Main content loading now retains and surfaces read failures rather than silently swallowing them. Bundled fallback content may remain visible as a temporary read-only fallback, with a visible warning and retry action; fallback staging is blocked while saved content is unreadable.
- Content Management initial reads and revision refreshes now capture storage failures and show an integrity warning. Import is blocked while the store cannot be read, protecting existing corrupt revisions.
- Source commits: `abdfaeb6ee78485f4b3cfb5921ea9e37aff803da`, `71247f8b45132375f3874e6559aba9b408dd4e5b`. Not yet rebuilt or tested; these changes are not in Build 10.


## User-state continuity review — 2026-12-06
- Confirmed that visible dhikr IDs are placement IDs (`DhikrPlacement.id`), and counter progress, favorites, notes, and per-dhikr edits/order are stored separately under those IDs. When a placement ID is unchanged across package revisions, these values remain associated.
- Removed placement keys are not automatically deleted from preference stores, but if a new package assigns a different ID they do not automatically attach to the replacement item. No heuristic migration is safe yet because one canonical dhikr can have multiple placements.
- Content diff now exposes removed placement IDs and warns before approval that saved progress/favorites/notes/edits may not transfer: `7f464c880ad3f0f8571f24af397481708b723c39`, `37901723d199bdde2ad29c5fd3e6db4ffb309384`, `dc9ff1ff14371f8da0dabaf26598407d8617e632`.
- Created issue #14 for a deterministic, reviewable migration policy, with tests for safe/ambiguous matches and cross-feature continuity: https://github.com/Mohammedazizhedia/Azkar/issues/14
- Do not claim automatic migration. The warning and new diff property are source-only and have not yet been rebuilt/tested.


## Prayer screen visual refinement — 2026-12-06
- User reported thick, distracting grey-blue frames around Prayer screen panels.
- Removed the outline from the next-prayer countdown card and the selected prayer-time row; removed the outline from expandable section headers.
- Disabled the shared glass border on every Prayer dashboard glass panel (setup, sun path, today's times, timetable, automation, qibla), preserving their surface fill, spacing, content, and accent highlight.
- Removed the outer outline from the Prayer Accountability card and cleaned its unused import.
- Source paths: `androidApp/src/main/java/ai/bfb/azkar/PrayerDashboardScreen.kt`, `androidApp/src/main/java/ai/bfb/azkar/PrayerAccountabilityPanel.kt`.
- This is a visual-only source change; not yet built or tested on emulator/device. Keep the app's selected theme colors and all Prayer functionality unchanged.


## Prayer dashboard visual follow-up — 2026-12-07
- Replaced the bottom outlined edit-settings button with a borderless accent `TextButton`; action and destination are unchanged.
- Source commit: `294905ba40ef7c1af38a340f42fee6c70cbb15ff`.
- Combined with the previous cleanup, Prayer dashboard cards/sections no longer draw the thick grey-blue outlines reported by the user. The remaining outlined text fields are confined to the setup dialog where field boundaries communicate input affordances.
- Not yet built, linted, or tested on a device. Keep `VERSION=0.3.0-dev` and `BUILD_NUMBER=10`.


### Prayer times row de-cluttering — 2026-12-07
- Changed non-selected prayer-time rows to transparent backgrounds so the main times card reads as one clean surface rather than nested grey-blue boxes. The upcoming prayer still has a subtle accent highlight.
- Source commit: `df8e07b207985dd94ac53fd791a5f14847885db6`.
- Not yet built, linted, or device-tested. Keep version/build `0.3.0-dev / 10`.

## Super Master Advisor governance — 2026-12-06
- Operating mode is advisory only, as explicitly chosen by the user. The user is the final decision-maker; do not treat this role as autonomous execution authority.
- The advisor may perform read-only repository/issue/CI review and prepare decision briefs. Wait for explicit authorization before source/product changes, commits, build dispatch, publication, data migration, religious-content approval, or consequential/destructive actions.
- Never delete/disable the app or repository; never delete or silently overwrite user data; never change package/signing identity; do not change version/build or dispatch a build without specific approval.
- No recurring automation or always-on background work is authorized. Do not claim independent agents or continuous monitoring.
- Read `docs/SUPER_MASTER_ADVISOR.md` for the full approval model and required decision-brief format.
- Version/build remain `0.3.0-dev / 10`; this documentation update does not validate source code or create a new APK.



## 2026-12-07 handover

Latest content asset is `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json` (254 records, DRAFT). Original 253 records preserved; Salat al-Madad is IJTIHAD; Salat al-Inam awaits exact text/source and grouped under الصلاة على النبي. See `docs/ADHKAR_CONTENT_INTEGRATION.md`. Fast Debug workflow has a 20-minute job cap; no build was triggered. Pending source collation: Mashishiyya and the requested ahzab; pending UI validation: visually verify the standalone centered basmala on target devices.


## Latest continuation — 2026-12-07 (build 10 remains unchanged)
- V10 workbook index: 322 placements / 264 unique materials. Some individual worksheet tabs contain inconsistent row totals; the consolidated membership matrix is the import authority. The technical `مقترح - خصائص التطبيق` item is excluded from countable dhikr cards; its material-type, timing, search-tag, source-link, and audio-reading fields are tracked as roadmap work.
- XLSX importer: detects the title/header row, discovers section columns dynamically (up to the XLSX format's native column ceiling, with a total-cell safety budget), reads source/default/ijtihadi wording, maps source editorial states, and creates separate canonical records and section placements. Section tabs enrich placement order and subgroup labels.
- Count policy: initial ijtihadi value is 4/7/100 only when the parsed default is 4/7/100; otherwise 7. Source ijtihadi wording is retained. The mode is opt-in/off by default and has separate persisted overrides for each section/subgroup.
- Verification markers: green verified, amber unverified, purple ijtihad, blue under review, red rejected; selectable side bar/corner/border and a global off switch.
- Existing content is not replaced automatically. V10 import remains DRAFT until the user reviews and approves it. User progress and personal overrides remain separate.
- Tests and build were not run; no APK was generated. Version/build remain 0.3.0-dev / 10.


## Handover update — 2026-12-07 08:30 UTC
- User approved `موسوعة_الأذكار_الشاملة_V11.json` as the source. The exact JSON is bundled as `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`; startup importer stages it as DRAFT and does not replace an existing current package automatically.
- V11 importer reads `master_items.groups` as the authoritative matrix. 291 source records include one technical-only record (excluded), leaving 290 dhikr. There are 25 groups and 347 non-technical membership marks; one dhikr is retained unassigned. Category-sheet `by_sheet` rows disagree (346 vs 347 matrix marks), so matrix marks are authoritative per user instruction.
- Added in-app matrix editing and immutable DRAFT revision storage. Group display names omit the source proposal prefix. The technical feature row is not a dhikr.
- Daily Plan now deduplicates dhikr by stable ID across overlapping group selections and refreshes local date at midnight/on resume without moving or resetting historical data.
- Test sources were updated but not executed. No build was run. Keep version/build at `0.3.0-dev / 10` until a successful, explicitly authorized build.


## Final GitHub checkpoint — 2026-12-07
- Current `main` HEAD: `ad829bd87bd090039b21d77c50d43b8c43af0411`.
- The V11 source asset is `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`; the previous v3 source asset remains in the repository for rollback/reference.
- The matrix importer/UI and Daily Plan changes are source commits only. Automated tests have not been run and no APK/build artifact is claimed. Version/build remain `0.3.0-dev / 10`.


## 2026-12-07 — Consolidated carry-over from 2026-12-06 (Widgets / Prayer / Quran / Settings)

This checkpoint records source changes already present on `main` and separates them from unvalidated or still-missing work. Specialist labels remain review workstreams, not autonomous background agents.

### Widgets / Glance
- Existing Android Widget Studio source includes multiple independent AppWidget instances, per-instance layout/elements/theme/text choices, preview/pinning/order, Arabic clock/date/Hijri date, prayer timetable/next prayer/countdown, selected text, and linked dhikr counter actions.
- Existing refresh is best-effort (WorkManager request about every 15 minutes plus provider fallback); Android may defer it. Minute-accurate countdown is not guaranteed.
- **Still open from yesterday:** connect Quran wird tasks and their task-specific page progress to Glance; validate widget instance isolation, actions, resize/layout, backgrounds/transparency and refresh on real launchers/devices. HarmonyOS requires a separate native ArkTS/ArkUI widget.
- Do not call Widget Studio complete based on source presence alone.

### Prayer / Adhan
- Existing source includes offline solar calculation choices, Asr/high-latitude rules, manual coordinate/timetable fallback, per-prayer schedule/audio mapping, local-URI foreground media playback, audio focus and cleanup, exact/inexact alarm fallback, and boot/date/time/timezone rescheduling.
- 2026-12-06/07 visual cleanup removed distracting outlines from Prayer panels, selected/upcoming rows and edit-settings action; non-selected prayer rows now share the main surface.
- **Still open:** official Egyptian timetable comparisons across cities/seasons; URI permission persistence; Android 14+ foreground-service start restrictions; exact/inexact delivery under Doze; reboot/timezone/force-stop/permission-denial paths; audio focus and Huawei/Samsung playback. Keep calculated times labelled as estimates.
- Source commits include `6f0609d`, `6c62a36`, `e6efb21`, `294905b`, and `df8e07b`. These do not constitute device validation.

### Quran / Mushaf
- Existing source includes a local ayah-reflection repository and reader write/edit/delete action; sequential fixed/variable wird engine; full page-range resolver for Surah/Juz/Hizb/page targets; Daily Plan navigation into the reader; date/task-scoped unique page-open progress; and return-to-origin navigation when leaving the reader.
- Page-range tests, boundary tests, instrumentation persistence tests and progress tests were authored. They have not been executed.
- **Still open:** connect the Quran wird/progress to Glance; verify page/juz/hizb boundaries against the actual licensed corpus; verify the installed offline corpus provenance, riwaya/script, 6,236 ayahs, 114 surahs, page map and checksums; encrypt reflections before backup/sync; test on phone/tablet. Progress currently records pages opened in range, not proof of reading or reflection.
- Tafsir, asbab and audio recitation remain unavailable until sourced/licensed packages are verified. Never generate or silently repair Quran text.
- Relevant source commits include `ba086b9`, `1513b21`, `695c3df`, `00d65d3`, and `8e94758`.

### Settings Studio / Home Studio
- Existing settings work includes a collapsible Appearance Studio, typed settings repository over existing preferences, global typography and Quran/adhkar font scaling, Home theme, backgrounds/image-library URIs, background positioning/fit/overlay, card style/opacity, icon-family selection, and per-card overrides.
- An Android instrumentation round-trip test was authored for Home Studio custom colors, card style/opacity, icon family, typography, image-library URI/selection, background fit/position/overlay, Home theme and per-card overrides.
- **Still open:** finish the control → model → persistence → preview/reset matrix; verify every visible control is live; ensure global and per-screen/per-card inheritance and reset isolation; audit RTL, icons/descriptions, contrast and tablet layout. The test is not run, and device evidence is absent.
- Keep existing SharedPreferences stores; do not introduce a duplicate DataStore or destructive migration.

### Validation and governance
- Current product version remains `0.3.0-dev`; build/versionCode remain `10`.
- No new build or APK is authorized by this checkpoint. Tests listed above remain authored/unexecuted unless a later run explicitly records otherwise.
- Keep issues #5 (Quran), #6 (Settings), #7 (cross-app UI), and #10 (Prayer/Adhan) open until their acceptance evidence is attached.
- The coordinator integrates specialist findings centrally; no autonomous or always-on agent execution is claimed.


## Latest content handover — V11

Use only `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`. It comes from the user's latest Dropbox upload on 2026-12-07. The uploaded content matches the previously reviewed V10_2 records, sheets, and group mappings exactly; the internal title was normalized to V11. The importer uses the V11 asset and V11 content version. One technical app-feature record is excluded; 290 dhikr records are imported.


## Handover — Prayer workstream expanded 2026-12-08

Read first: `docs/PRAYER_MASTER_EXECUTION_PROMPT.md`, then `docs/PRAYER_EXPERIENCE_MASTER_SPEC.md`.

- Continue Issue #27 in phases; first reproduce and fix the oversized Qibla parent/child layout.
- Reuse current calculator, scheduler, playback service and accountability repository.
- Integrate prayer bundles in the existing Daily Plan, not a duplicate database.
- Issue #24 contains a separate user-reported defect: tapping a Dhikr plan task reopens the plan instead of the selected Dhikr list/session. Fix and test navigation independently.
- Dropbox shared folder reviewed: `/AZKAR/Elmoshaf`; its four Markdown files are Mushaf material. No Adhan-specific files/audio were found.
- No code/build/device validation performed in this planning update. Version 0.3.0-dev / build 10 remains unchanged.


## 2026-12-08 — Prayer implementation batch 1

Implementation branch: `feature/prayer-experience-implementation` (based on `main` at `a21e4bff695955e54bfe215e2a3b84f199ebb16b`).

### Implemented in source
- Constrained and centered the Qibla card to a maximum width of 380dp; constrained compass content to 320dp to remove the oversized empty horizontal area.
- Added a domain calculation for the previous obligatory prayer and elapsed time, including yesterday's Isha before today's Fajr. Added unit coverage for both boundary cases.
- Replaced the dashboard's fixed 12-hour progress assumption with progress measured between the previous and next obligatory prayers.
- Added a live countdown to the user's configured personal iqama reminder. The UI explicitly says this is a user-defined reminder after Adhan, not a verified mosque iqama time.
- Added configurable Friday quiet mode around Dhuhr, including lead time and duration, persisted preferences, scheduled activation, and restoration handling. Quiet-mode restoration alarms are retained even when all automations are subsequently disabled.
- Added an expandable Adhan response and post-Adhan supplication reminder, citing Sahih al-Bukhari 614.
- Added worldwide place lookup through the Android platform Geocoder; selected results fill coordinates. The time zone remains a user-verified field because Geocoder does not reliably provide an IANA time-zone identifier. Manual coordinate entry and Egypt offline city presets remain available.

### Files changed
- `androidApp/src/main/AndroidManifest.xml`
- `androidApp/src/main/java/ai/bfb/azkar/PrayerAutomation.kt`
- `androidApp/src/main/java/ai/bfb/azkar/PrayerDashboardScreen.kt`
- `androidApp/src/main/java/ai/bfb/azkar/QiblaCompass.kt`
- `androidApp/src/main/java/ai/bfb/azkar/domain/widget/PrayerDashboardData.kt`
- `androidApp/src/test/java/ai/bfb/azkar/PrayerAutomationPreferencesTest.kt`
- `androidApp/src/test/java/ai/bfb/azkar/domain/widget/PrayerDashboardDataTest.kt`

### Not yet completed / verification status
- A timezone database-backed global city selector, downloadable licensed Adhan catalogue, per-prayer bundled voice catalogue, post-prayer adhkar session integration, and full Daily Plan prayer bundles remain pending. Native current-device location selection is now implemented with Android LocationManager and runtime permission handling; city lookup uses the platform Geocoder. Both paths require the user to verify the IANA time zone before saving.
- No Gradle tests, lint, device checks, or APK build have been run in this batch. The repository's PR workflow automatically assembles a Debug APK, so no PR was opened and no build was triggered without separate authorization.
- Version remains `0.3.0-dev`, Build `10`; no version/build metadata was changed.


## 2026-12-08 — Prayer implementation batch 2

- Prayer follow-up notifications now expose the three requested recorded outcomes as Android notification actions: congregation, on-time alone, and missed. The neutral “not yet” state remains available in the accountability screen rather than consuming a fourth notification action that Android may hide.
- Fixed cross-midnight attribution: a post-prayer follow-up is recorded against the local calendar date of the original prayer time, not the later notification delivery date. Added a pure date helper and a regression test for a 23:50 prayer whose 30-minute follow-up arrives after midnight.
- Added `PrayerDhikrBundles`, a canonical-ID-only map against `azkar-encyclopedia-v11.source.json`: pre-salam content (ID 111), common post-salam content (IDs 104–109 and 112), the special Fajr/Maghrib dhikr (ID 113), and the separate post-Witr dhikr (ID 110). The mapping deliberately does not copy text, counts, benefits, sources, or reliability metadata. Shared morning/evening adhkar (IDs 11, 76–78) are not duplicated into the post-prayer sequence.
- Added unit tests for bundle uniqueness, phase placement, Fajr/Maghrib-only inclusion, and Witr separation.

### Remaining integration
- The canonical bundle mapping is implemented and tested in source, but its interactive session UI/deep link and Daily Plan prayer-bundle presentation are not yet wired. Do not describe the post-prayer adhkar session as complete until the UI uses these IDs and the user can open/complete them.
- The full Gradle test suite, lint, physical device checks, and APK build have still not been run in this workstream.


## 2026-12-08 — Prayer implementation batch 3

- Connected the prayer dashboard to the V11 post-prayer content. The dashboard now exposes separate entry points for Fajr, Dhuhr, Asr, Maghrib, Isha, and Witr; each opens the corresponding filtered dhikr session, and Back returns to the prayer dashboard.
- Corrected the bundle references to the actual V11 placement IDs (encyclopedia-v11-NNN--after_prayer). The source IDs alone are not the IDs used by the app's displayed placements; this correction prevents empty/missing prayer sessions. The bundle continues to reference content only and does not duplicate editorial text or metadata.
- Added a prayer-and-sunnah summary card to the Daily Plan. It reads the selected date's prayer accountability record, shows the five fard prayers with configured times when available, displays recorded outcome states, and summarizes rawatib, Shaf/Witr, and Qiyam. Opening the card routes to the prayer dashboard with accountability expanded. The card remains a summary of the existing accountability source of truth, not a second independent prayer-completion store.
- Added no new audio assets and no unlicensed recordings. City/time-zone limitations from prior batches remain: a selected remote city's IANA time zone still requires user verification.
- Source edits and unit-test expectations are committed on this feature branch only. No Gradle tests, lint, APK build, or physical-device checks have been run. No PR was opened or merged; 0.3.0-dev / Build 10 remain unchanged.

### Remaining work
- Run the full JVM test suite and Android lint/build after authorization; verify the prayer session opens every referenced V11 placement and Back navigation on-device.
- Verify the prayer-aware Daily Plan scoring with the added regression suite and device checks; fard and rawatib progress is now derived from the existing accountability repository as the single source of truth.
- Complete IANA time-zone selection/verification, licensed Adhan catalogue/downloads, and review smart-silent/Friday-mode restoration interactions.


## 2026-12-08 — Prayer / Daily Plan integration batch 4

- Removed the stale duplicate prayer-card block and redundant repository state from DailyPlanDashboardScreen. The previous duplicate referenced an obsolete callback name and duplicated the newer dedicated prayer summary. The surviving card is wired to the current onOpenPrayerAccountability callback.
- Daily Plan progress now incorporates the five fard accountability outcomes and the twelve-rakah rawatib baseline in its completion percentage, alongside the existing dhikr and Quran tasks. Jamaah/on-time count as completed; missed fards count as missed and incomplete; rawatib contributes a 0..1 partial fraction.
- Neutral prayer states (NOT_RECORDED and NOT_YET) are excluded from the fard percentage denominator until the user records a final outcome. They remain visible as neutral labels in the prayer summary card and are not silently classified as missed.
- Weekly completion bars now include the available prayer-accountability progress for each date. The seven-day count includes the five fard slots and the rawatib item when prayer data is readable.
- Daily Plan prayer summary now displays configured prayer times from the saved prayer settings when available, and safely shows a dash when no prayer schedule is configured. The nullable settings load is handled without crashing.
- The completion summary card was retained/restored and now explains that Qiyam and Shaf/Witr are shown as rakah records without inventing a target. Their counts remain visible in the prayer card but are not scored until the user-defined goal semantics are specified.
- Added DailyPlanPrayerProgressTest coverage for completed fards/rawatib, missed and neutral prayer outcomes, and the no-prayer-data fallback. Tests have been added but not run.

### Remaining work
- Integrate user-selectable Qiyam and Shaf/Witr goals only after agreeing clear target semantics; do not assume a fixed nightly target.
- Continue reviewing quiet-mode overlap, manual DND changes, permission revocation, and restoration reliability.
- Complete explicit IANA timezone selection/verification and a license-checked Adhan audio catalogue/download workflow.
- Run JVM tests, lint, and debug build only when build/test execution is authorized; physical-device validation remains outstanding. No APK, PR, merge, or release was performed in this batch.


## 2026-12-08 — Prayer automation hardening batch 5

- Quiet-mode start now validates the intended end timestamp before saving the user's previous interruption-filter snapshot. A delayed/expired start alarm can no longer create a stale restoration snapshot without actually entering quiet mode.
- Quiet-mode restoration now checks whether the current interruption filter is still the app's quiet filter. If the user changed DND to another mode during the quiet interval, Azkar preserves that newer choice and clears its stale restoration metadata instead of overwriting the user's manual change.
- The prayer-aware Daily Plan completion calculation treats NOT_RECORDED and NOT_YET fard states as neutral and excludes them from the fard denominator. A missed fard remains incomplete and is separately counted as missed. Rawatib contributes partial progress against the 12-rakah baseline.
- Added regression tests for prayer-aware progress and neutral fard states. No tests, lint, build, or device validation have been executed in this batch.

### Remaining work
- Verify quiet-mode restoration on Android versions/devices, including permission revocation and device reboot; the current manual-DND guard protects explicit filter changes that are observable at restore time.
- Decide whether and how users configure Qiyam and Shaf/Witr targets before counting them as completion goals; current UI records rakaat without imposing a default.
- Complete IANA time-zone selection/verification and the license-checked Adhan audio catalogue/download workflow.
- Run JVM tests, lint, and debug build only after explicit build/test authorization. No APK, PR, merge, or release was performed.


### Latest continuation — quiet-mode permission recovery (2026-12-08)
- `PrayerAutomation.kt`: extracted `restorePrayerQuietModeIfExpired(context)` as the shared restoration routine. It retains the saved prior filter while notification-policy access is unavailable, then retries after access returns. It clears stale state without restoring if the user has changed DND away from the app's quiet filter.
- `MainActivity.kt`: invokes the reconciliation routine from `onResume`, covering app reopen and return from system settings after permission recovery.
- Commits: `c88bd046f85d15c856239b9efab8352f03dcea73` and `8dcd03866e9124623ce005650050ef08484f5d16`.
- No tests, lint, build, APK, PR, or merge were performed. Physical-device validation remains required.


### IANA time-zone picker continuation (2026-12-08)
- `PrayerDashboardScreen.kt` now provides a searchable dropdown from `ZoneId.getAvailableZoneIds()` in the prayer setup dialog. Manual entry remains supported; the selected zone is validated before save. GPS/geocoder results still do not imply a time zone, and the UI explicitly asks the user to select the city zone rather than assuming the device zone.
- Commit: `d708f5cfead00725dd1cc0b39649a8e545871b95`.
- Compile/test/device validation remains pending.


### Boot recovery continuation — 2026-12-08
- `PrayerAutomation.kt`: `PrayerAlarmScheduler.scheduleUpcoming` now initializes the alarm manager and preserves the active quiet-end alarm before loading prayer settings. If settings are missing/corrupt, it saves the restoration alarm ID and exits without dropping restoration.
- `PrayerBootReceiver` now calls `restorePrayerQuietModeIfExpired` before rebuilding prayer and Daily Plan schedules for boot/time/time-zone/package/exact-alarm permission events.
- Commit: `85853370ec61c1d25bb2e3718d63b4c68ebf967c`.
- No tests, lint, APK build, PR, merge, or device validation.


## 2026-12-08 — Latest verified prayer build handover

- Source head: `145ca9ee0edd400c1fb63d705cd95f1fef087b52` (`feature/prayer-experience-implementation`).
- Successful CI run: `47995164087`; testDebugUnitTest (238 tests, 0 failures), compileDebugAndroidTestKotlin, lintDebug, and assembleDebug all passed. Lint has non-fatal warnings.
- Debug APK: `Azkar_v0.3.0-dev_build10_debug.apk`; package `ai.bfb.azkar.debug`; version `0.3.0-dev`; build 10; SHA-256 `055f5d1a406365b60c945cd0ae2b668e2700d52932af59c60193af1b9de1fc6c`.
- APK signature verified using v2 scheme with Android Debug certificate. Debug ZIP and build metadata/checksums were produced. No Release APK.
- CI is not device acceptance. Huawei MatePad 2023 and Samsung S25 Ultra still require user-side testing.
- PR #28 is open and intentionally not merged. Before merge, continue with per-prayer iqama modes, prayer bundle task separation, global/saved location and timezone workflow, licensed Adhan catalogue, and device acceptance.
- Preserve `0.3.0-dev` / build `10`; do not increment without user approval.


## Stable Debug signing handover — 2026-12-08

The user reported that Android required uninstalling the previous Debug app before installing the next build. Comparing the two build metadata artifacts confirmed the cause: the package ID remained `ai.bfb.azkar.debug`, but the default runner-generated Android Debug signing certificate changed between runs (previous SHA-256 certificate fingerprint `71180311bc29abdf3e8d7da2a961530bbb460aaa49221033bd61f00f7312281b`; current run fingerprint `bf0acc38a716f4103454516b7faa57b35ffa4fb7c2d125f55687371633c338b2`).

The build workflow now supports a stable **Debug-only** keystore through the GitHub Actions secret `AZKAR_DEBUG_KEYSTORE_BASE64`. If the secret is absent, CI deliberately falls back to the runner-generated key and labels the build as ephemeral; such an APK is not guaranteed to install over the previous Debug APK. The stable Debug key must never be reused for Release signing. Production/release signing remains separate and is not configured by this change.

A one-time repository maintainer action is required: add the supplied base64 keystore content as the repository Actions secret `AZKAR_DEBUG_KEYSTORE_BASE64`. Keystore alias: `azkar-debug`; store/key password: `azkar-debug-only`. Do not commit the keystore or base64 content into the public repository.


## 2026-12-08 — verified build and next handoff

CI run `48002542275` succeeded for branch head `d900165eb33a9de4100af15dbfd296b0f0d2ecca`. The quality report records 245 unit tests, 0 failures, and 0 ignored tests. Android test Kotlin compilation, lint, Debug APK assembly, APK signature verification, and packaging all passed.

The generated Debug APK is version `0.3.0-dev`, build 10, application ID `ai.bfb.azkar.debug`, SHA-256 `86120ed96e04f2675c2349ba172d13e6ade96b8d70e683cee9e76dff2288511a`. The signature continuity field is `ephemeral`, not stable. The previous build fingerprints differed, which explains the uninstall requirement. One-time setup is documented in `docs/DEBUG_SIGNING_SETUP.md`; a base64 keystore file was generated for the project and provided separately in the conversation. Never commit that file or its contents to this public repository.

The latest code also adds per-prayer iqama modes and independent scheduling, notification text per mode, recovery for invalid saved clock values, distinct Adhan response / dua / first-jamaah / post-prayer adhkar tracking, canonical V11 post-prayer bundle launch, and audio-focus cleanup when replacing playback.

Next:
1. Ask the repository maintainer to add the single Actions secret described in `docs/DEBUG_SIGNING_SETUP.md`, then rerun the Debug workflow and verify the metadata says `stable`.
2. Continue the prayer/Adhan acceptance review: exact-alarm permission behavior, DND restore after manual override/reboot/revocation, per-prayer adhan playback with persisted content URI, and Huawei/Samsung background restrictions.
3. Complete remaining prayer scope: location/city search, verified calculator fixtures, first-jamaah goals and statistics review, and licensed Adhan library provenance.
4. Keep PR #28 open until remaining scope blockers are resolved; do not merge to main or produce a Release APK without explicit approval.
5. Defer daily-plan redesign and midnight/noon rollover semantics until the user provides the intended specification.


## 2026-12-08 — Integrated prayer, Mushaf, and signing work (verification pending)

- Integration branch: `work/prayer-mushaf-download-center-integration`; it is based on the prayer experience workstream and includes the Mushaf Download Center implementation from the separate work branch.
- Daily Plan now supports selecting individual fard prayers and individual prayer subtasks: fard prayer, adhan response, dua after adhan, first jamaah, rawatib before/after, post-prayer adhkar, Qiyam, and Shaf/Witr. Prayer-managed completion is read from the date-specific prayer accountability record; Qiyam and Shaf/Witr use the saved night-prayer record. Repeated task selections are deduplicated.
- Prayer setup now supports saving multiple local locations and reusing/deleting them. Existing global Geocoder search, explicit current-location action, IANA timezone selector, and coordinate/time validation remain in place.
- Mushaf Download Center now loads a publisher-signed catalog, validates catalog metadata, connects package cards to WorkManager state/progress, supports cancel/resume when HTTP Range is available, enforces Wi-Fi-only by default, checks available storage, validates signed size/SHA-256 and package ID, and offers installed-package details/removal plus existing ZIP import.
- The primary installer is intentionally limited to `quran_text`. Tafsir, translations, Madinah page images, tajweed metadata, and recitations remain gated until separate stores/readers and exact redistributable licenses are verified.
- The release test APK workflow is manual-only and uses the existing `AZKAR_KEYSTORE_BASE64`, `AZKAR_KEYSTORE_PASSWORD`, `AZKAR_KEY_ALIAS`, and `AZKAR_KEY_PASSWORD` secrets. PR verification compiles/tests/lints without producing an APK. No replacement signing key is generated.
- Current verification state: code committed to this integration branch; no CI run has validated this combined tree yet; no APK has been built from it; no physical-device update test has been performed; no PR merge to main has occurred.
- Keep `VERSION=0.3.0-dev`, `BUILD_NUMBER=10`, and `applicationId=ai.bfb.azkar` unchanged.


## 2026-12-08 — Download Center legal/source handover

- Standalone quran_text is restricted to Tanzil Project / CC BY 3.0 / Hafs an Asim; signed catalog metadata must match the embedded package manifest.
- KFGQPC official vector source rights are verified for software use, but the 604-page image package and reader mode remain unfinished.
- Quran Foundation content covered by Content Sync must not be distributed as standalone packages. It needs authenticated API credentials held by a backend relay and a seven-day refresh schedule.
- QuranEnc translation packages require per-edition compliance with no modification, attribution, version/transcript metadata, corrections reporting, and update conditions. No tafsir license is assumed.
- CI #1852 passed verification without APK. Do not dispatch the release APK job until the catalog host/signing key and required content modes are ready and the user has reviewed the completion report.


## 2026-12-08 — Verified integration merged to main

- PR #30 merged to main at commit 245a46be2cf02c3f65757f02bd633170554bc382. It consolidates all changed paths from prayer PR #28 and Mushaf PR #29 plus the Download Center integrity/UI work.
- PR #28 is incorporated in main; PR #29 was closed as superseded by the consolidated merge.
- CI workflow #1853 succeeded on the exact PR head: unit tests, Android test-source compilation, Debug/Release Kotlin compilation, Debug/Release lint, and Tanzil source-package validation.
- CI artifacts contain quality reports and the verified Tanzil offline source package only. No APK was built or uploaded.
- Prayer Daily Plan includes independently selectable prayer/subtask items and reads completion from the selected date's prayer accountability records. Prayer setup includes locally saved locations.
- Download Center includes signed catalog parsing, Tanzil-only provenance allowlisting, package-manifest source/license/version/riwaya matching, WorkManager download progress/cancel/resume, storage checks, installed-package management, and ZIP import.
- Remaining before a trial APK: publish a durable signed catalog/package host; confirm/provision the matching Ed25519 catalog signing private key (separate from the Android app keystore); complete KFGQPC 604-page image rendering/QA and reader integration; configure authenticated Quran Foundation Content Sync backend credentials; approve exact translation/tafsir/audio sources and their legal paths.
- Do not build an APK until these Download Center gates are resolved and the user has reviewed the completion report.
- Keep VERSION=0.3.0-dev, BUILD_NUMBER=10, and applicationId=ai.bfb.azkar unchanged. No physical-device update-over-existing-app test has been performed.


## Verified execution update — 2026-12-08 18:46 UTC

- **XLSX fail-closed repair merged:** PR #34 merged as `8e5f94eb2a51185a29607de08db2ded32b08b6e9` after exact-head CI #1865 passed Kotlin compilation, JVM tests, Android test compilation and lint. Added worksheet-specific failure for missing headers, missing count/benefit/source columns and empty eligible category sheets. No APK was built. Issues #4 and #12 remain open for actual workbook import through Android SAF and Huawei/Samsung device acceptance.
- **Quran catalog publishing:** PR #33 remains draft. Exact-head CI #1864 passed catalog builder/signature tests, Tanzil package validation, JVM tests, Android test compilation, Kotlin compilation and lint. The APK job was skipped. No signing secret was accessed and no catalog was published.
- **Quran wird widget:** PR #35 remains draft and exact-head CI is pending. It adds a Glance element backed by the existing date-keyed DailyPlanStore, with exact task-ID matching and no inferred page range or second progress store.
- **Prayer/Adhan:** source audit is documented in issue #10. Multi-city/season official fixtures and physical Huawei/Samsung alarm/audio evidence remain outstanding.
- **Daily Plan/Dhikr:** stable-ID multi-select and deduplication exist. Mixed-category plan-session navigation remains incomplete because the current MainActivity callback opens one item's original category/subgroup rather than all selected date-plan Dhikr IDs. This shared-file change is held until the separate Bubble/Curtain conversation's ownership window is clear.
- **Scope boundary:** Bubble and side-curtain implementation remains with the user's separate conversation. Do not modify its files here.
- **Version/build:** preserve `0.3.0-dev` / build `10`; Debug only. No APK or Release artifact was created in this batch.
- **No PR other than #34 was merged in this batch.** No physical-device acceptance is claimed.


## Clean current-main catalog publisher PR

- Restores the manual-only signed Tanzil catalog publisher and its Ed25519/provenance unit tests on a branch based on the latest main.
- Android verification CI now runs the publisher unit tests before validating the offline source package.
- Publication requires the matching dedicated Ed25519 secret and explicit authorization. No signing secret was accessed and no catalog was published.
- APK job remains skipped; this is not an APK or release change.


## 2026-12-08 19:43 UTC — Verified continuation checkpoint

- PR #36 (signed Tanzil catalog publisher) merged to `main` at `c3f6b662245733485bbad264ffb9876b3749e5e2`. Exact-head CI #1877 succeeded: publisher/signature unit tests, Tanzil package validation, JVM tests, Android test compilation, Kotlin compilation and lint. APK job was skipped. No catalog signing secret was accessed and no catalog was published; the manual publish workflow still requires the dedicated `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64` secret and explicit authorization.
- Quran-wird Glance work was moved from stale PR #37 to clean current-main PR #38 (`feature/quran-wird-widget-clean-after-catalog-2026-12-08`) after #36 merged. Old PR #37 is closed as superseded. PR #38 contains only the widget implementation/tests (no duplicated status-doc edits); exact-head CI run #1880 is in progress. Do not merge until that run succeeds and the diff is reviewed.
- The widget reads the existing date-keyed `DailyPlanStore`, matches Quran progress by exact task ID, and does not infer page ranges or create a second progress store. Huawei/Samsung launcher resize/refresh acceptance remains outstanding.
- XLSX fail-closed importer fix PR #34 remains merged at `8e5f94eb2a51185a29607de08db2ded32b08b6e9`; actual Android SAF workbook import and device acceptance are still open.
- Prayer/Adhan multi-city/season fixtures and physical alarm/audio evidence remain open. Daily Plan mixed-category session navigation remains held because it touches shared `MainActivity` while the separate Bubble/Curtain work is active.
- Bubble/Curtain ownership remains with the separate conversation; no files from that workstream were changed here.
- Preserve `VERSION=0.3.0-dev`, `BUILD_NUMBER=10`, and `applicationId=ai.bfb.azkar`. No APK was built, no Release output was created, no device test was claimed, and no production catalog was published.


## Handover — Adhkar Experience Redesign (2026-12-08)
Read first:
1. docs/ADHKAR_EXPERIENCE_REDESIGN_MASTER_PROMPT.md
2. docs/ADHKAR_EXPERIENCE_REDESIGN_SPEC.md
3. docs/ADHKAR_EXPERIENCE_ROADMAP.md
4. docs/ARCHITECTURE.md and docs/DESIGN_SYSTEM.md

- Work branch: feature/adhkar-experience-redesign-2026-12-08 (branched from current main).
- Approved: bubble both in-app and opt-in external Android overlay; drawer by gesture plus visible control; hidden management with Show All + sequential Undo + full durable history.
- P0 audit: MainActivity.kt uses an app-root ModalNavigationDrawer and a shared toolbar/menu control; drawer currently contains navigation to non-Adhkar screens. Existing completion hidden IDs are date-scoped; completionUndoStack is in-memory; trash IDs are held by a separate trash repository. Category ordering already exists, and per-dhikr order belongs to SharedPreferencesDhikrPersonalizationRepository. Repetition is mapped from source placement metadata in toDisplayAdhkar. Quran text renderer is DhikrTextPresentation.kt.
- First code slice: domain visibility action model, versioned SharedPreferences repository, and JVM test source are added. Not wired into current UI actions yet.
- No tests or build have been executed for this branch head. No APK exists for this workstream. Keep 0.3.0-dev / Build 10 and Debug-only.
- Next: wire visibility log to hide/restore/show-all, add UI for chronological history and sequential undo, test persistence across restart, then gate and redesign the drawer.

- Follow-up implementation: P1 visibility history now records HIDE and SHOW_ALL with exact prior hidden/dismissed channel snapshots, supports per-collection Show All, sequential Undo and a history dialog. The existing immediate completion Undo remains. Hidden completed/dismissed IDs now persist across collection/Home navigation.
- Drawer gesture and menu trigger are route-gated to Adhkar browsing only; navigation away closes the drawer. Drawer visual/hierarchy redesign is still pending.
- Domain Kotlin smoke test passed in the local environment; Gradle/JUnit, lint, Android compilation, CI and APK are not verified.

- Drawer follow-up: 340dp max width and expandable subgroup accordions with nested dhikr rows are implemented. Selecting a nested row sets the selected subgroup and pending placement scroll target. Drag-and-drop reorder and full drawer visual refinement remain open.
- Visibility operations now carry the original daily scope. Undo from a previous date marks the history entry reversed without applying its state snapshot to the current day's hidden/dismissed sets. Snapshot construction normalizes overlapping legacy hidden/dismissed membership.

- The Adhkar drawer no longer contains app-wide Prayer/Mushaf/Settings/Widget Studio/Content Management destinations. It retains Adhkar-specific tools. Category rows use semantic icons; long-press drag handles were added for category and dhikr ordering.
- Subgroup order now uses an independent preference scope, with legacy category-order fallback. Saving a reordered subset merges into existing slots to preserve hidden/unrelated placement positions. JVM test source added; actual Gradle execution is still pending.

- P3 partial: shared toolbar is 56dp; count subtitles are 12sp/medium; four-action menu trigger has an accent-tinted surface.
- P4 partial: AppSettings persists TimeFormatPreference (SYSTEM/HOUR_12/HOUR_24). It is passed to HomeDashboardScreen, PrayerDashboardScreen and DailyPlanDashboardScreen and used in the Settings prayer preview. Prayer setup's local 24h checkbox was removed; legacy field remains stored for compatibility.
- P4 partial: opacity ranges widened to 0..1 in models, repository decoding and controls. Added AzkarGradientColorPicker and replaced primary HEX inputs across global and Home/per-card color customization. HEX remains under advanced toggles. Updates are debounced 180ms.
- Test sources for clock mode, opacity boundaries, visibility history and placement ordering are present. None has been run by Gradle yet; no Android build/CI/APK validation is claimed.


## Handover — Adhkar experience scope expansion (2026-12-08)
Read the updated docs/ADHKAR_EXPERIENCE_REDESIGN_MASTER_PROMPT.md, docs/ADHKAR_EXPERIENCE_REDESIGN_SPEC.md, and docs/ADHKAR_EXPERIENCE_ROADMAP.md first.

- Active branch: feature/adhkar-experience-redesign-2026-12-08; PR #31 remains draft/open and is not merged.
- New domain contract files: androidApp/src/main/java/ai/bfb/azkar/domain/experience/AdhkarExperiencePreferences.kt and androidApp/src/test/java/ai/bfb/azkar/domain/experience/AdhkarExperiencePreferencesTest.kt.
- Bubble: tap expands; long-press glass-pop hides; drag moves; edge flick docks. Settings contract includes opacity, size, palette, motion, duration, morning/evening/prayer triggers, haptics, sound and OS-limited lock-screen attempt.
- Curtain: both-edge gestures; independent master visibility and hamburger visibility; List/compact/grid layouts and other display preferences; hierarchy and reorder.
- Hidden items: retain short Undo; long-press Restore All; independent restore-on-exit-incomplete and restore-on-leave-return policies.
- Group/category: drag reorder within parent scope; rename user-owned labels/aliases without mutating canonical source taxonomy or stable IDs.
- Current implementation status: only the domain contracts and test source are added in this latest increment. Not yet wired to Compose UI, AppSettings persistence, Android overlay, notification scheduling or actual auto-restore use cases. Tests have not run; no build/CI/APK/device verification is claimed.
- Next: integrate preferences into the persisted settings model/repository and Settings UI; implement long-press Restore All with durable visibility history; wire auto-restore events; implement drawer preferences/two-edge gesture safely; then bubble rendering and overlay lifecycle. Add tests per phase.
- Do not merge to main, change version/build/package ID/signing, or claim a build. Keep 0.3.0-dev / build 10, Debug-only.


### Latest implementation batch — 2026-12-08
- Added SharedPreferencesAdhkarExperiencePreferencesRepository in a separate preference namespace. It round-trips bubble/curtain/hidden-restoration options and fails visibly on malformed JSON rather than overwriting the stored value.
- Added instrumentation test source for preference round-trip/defaults/malformed data; not executed.
- Existing Undo button now has a long-press path to restore all known hidden/dismissed adhkar across collections via one durable SHOW_ALL operation. Short tap remains the original one-step Undo.
- Explicit bubble RESTORE transition now reopens a bubble after long-press dismissal; tap alone does not.
- Remaining integration: add these preferences to Settings UI; implement both-edge curtain gestures and independent trigger toggles; Bubble Studio UI/rendering/Android overlay/schedule; automatic hidden restoration triggers; category display aliases; verify actual drag gesture.
- No Gradle tests/compile/lint/CI/APK/device run is recorded for the latest head.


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


## 2026-12-08 — Compact-list density and bubble integration follow-up
- Compact-list mode now reduces drawer text/icon sizing and outer list padding while preserving the selected custom icon-size control.
- Updated the PR summary to distinguish the initial in-app bubble renderer from unfinished external-overlay, scheduling, final glass-fragment animation and device-QA work.
- The workflow definition is `.github/workflows/build-android.yml`; it runs unit tests, Android-test Kotlin compilation, lint and Debug APK assembly for pull requests targeting `main`. No Actions run is currently recorded for this draft PR head, so no compile/test/APK result is claimed.


## 2026-12-08 — Bubble schedule time controls
- Added persisted minute-of-day values for morning and evening bubble reminders (defaults 06:00 and 16:00) and retained configurable quiet-hours start/end values (defaults 22:00–06:00).
- Added native time-picker controls for morning, evening and quiet-hours boundaries in Bubble Settings.
- Extended the additive JSON preference repository with backward-compatible defaults for the new fields.
- Added JVM bounds tests and Android instrumentation round-trip coverage for reminder/quiet-hour times.
- These are preference controls only: the actual notification/overlay scheduler still needs to consume them, respect quiet hours and handle Android exact-alarm/notification permission state. No build or test execution is claimed.

## 2026-12-08 — Custom-group drag/drop handover
- Latest implementation slice adds a keyed, bounded LazyColumn for custom-group members in the editor. Stable dhikr IDs identify source and target; valid drop updates editor order and saving the group persists it through the existing upsert. Existing move-up/down and remove actions remain.
- Settings custom-group list now uses a keyed, bounded LazyColumn with stable group IDs; valid drop persists through customGroupRepository.reorder. Move-up/down remains available.
- The separate batch-selection group list still has step-only group controls and remains a UI consistency follow-up.
- Next: re-fetch exact latest head and source, review LazyColumn/AlertDialog scrolling and pointer cancellation, verify group/member round-trip persistence, then run exact-head Gradle unit tests, Android compilation, lint and Debug APK workflow. Device QA must follow; no validation is currently claimed.
- Commits: 1bd9bc4 (members), b8cd5cb (custom groups); roadmap documentation commit 28256da.

## 2026-12-08 — handover update
- Ownership boundary confirmed with project-owner conversation: Adhkar experience branch owns `MainActivity.kt` Adhkar/curtain work; other conversation avoids that scope. PR #38 Quran wird widget remains separate.
- Latest source changes: side-curtain subgroup ordering now follows the saved subgroup order; custom groups in batch-selection dialog now support drag/drop via existing repository reorder API.
- Branch head: `caf85e5814c92760bc3f24fee487c76eb1c1dcce`; PR #31 open Draft, unmerged.
- Do not rebase/merge/cherry-pick until divergence and exact conflicts are reviewed with project owner. No exact-head CI, Gradle validation, APK or device QA has been confirmed.


## 2026-12-08 — Shared reorder helper update
- Before modifying code, re-fetched the feature branch and confirmed free-position drag/drop already exists for dhikr cards, root categories, browse subgroups, custom-group members, Settings custom groups and batch-selection custom groups.
- The side-curtain subgroup list has persisted-order parity and a handle, but still uses threshold-based step movement. It has not been converted to free-position insertion.
- Shared helper now offsets its starting drag anchor by the finger's actual position within the 22dp handle and auto-scrolls the active LazyColumn in small steps near viewport edges, re-resolving visible stable-ID targets during scroll.
- Successful changed drop is still the only path that calls the persistence callback; cancellation clears target state.
- Source commits: `701a62b`, `eda6137b5c1b4e13a7e3bceba6df3517413578ca`. Latest confirmed PR head at this point: `eda6137b5c1b4e13a7e3bceba6df3517413578ca`.
- Remaining: insertion-line indicator (target-card outline remains), Compose pointer/scroll tests, exact-head Gradle compile/tests/lint, CI, Debug APK and device QA. Do not claim any of these without results.
- Keep PR #31 open and isolated. No rebase/merge/cherry-pick or write to `main`.


## 2026-12-08 — Insertion marker handover
- The active drop target now shows a horizontal line at its top edge, visually indicating insertion immediately before that item. Wired to dhikr cards, browse category/subgroup cards, custom-group member editor, batch-selection custom groups and Settings custom groups.
- Commits: `36406bf5924492987d3971dd28e88102fd159ec7`, `f852f5c514fe310f917e5a18b4f5f3ee4961ced6`.
- Side-curtain categories/subgroups are not yet on the free-position helper: the drawer is a vertically scrolling Column, and its handles remain threshold-based. A safe conversion needs a separate drawer scrolling/layout refactor.
- No exact-head compile, tests, lint, CI, APK or device QA is claimed.


## 2026-12-08 — Side-curtain free-position reorder (source update)
- Added free-position long-press drag/drop for category rows in the curtain's List and Compact-list presentations. Stable category IDs resolve the nearest measured row center; successful drops persist through the existing category-order preference. A top insertion marker identifies the target.
- Added the same interaction for subgroup rows, scoped to the currently selected parent category and persisted through the existing subgroup-order preference. A top insertion marker identifies the target.
- Existing move-up/down menu actions remain as fallback. Grid-card category presentation still uses explicit move-up/down controls and is not included in free-position drag.
- Source-level implementation only: no Gradle compile/tests/lint, Actions, APK or device validation has run for this commit. Pointer-coordinate behavior, off-screen targets and scrolling need runtime QA before acceptance.


## 2026-12-08 — Clean Adhkar integration checkpoint
- Integration candidate: `integration/adhkar-experience-main-sync-2026-12-08` (PR #41), based on current main after Quran/widget fixes #38, #39 and #40 were merged.
- Reconstructed all 31 changed paths from PR #31 on current main without merging/rebasing/cherry-picking its divergent 242-commit history; original PR #31 remains open and untouched.
- Three-way integration preserves current prayer accountability navigation, prayer tasks in Daily Plan, Quran reader and widget work.
- Curtain category/subgroup drag uses stable pointer-input keys and measured root-coordinate targets; added edge auto-scroll for the curtain and free-position category drag in Grid-cards. Main adhkar and custom-group reorder use the existing nearest-visible-target helper with list auto-scroll.
- First exact-head CI attempt exposed compile errors in the new bubble pointer bounds, missing DrawerPresentation/scrollBy imports and stale list-switch restoration calls. Fixes were committed to the integration branch; the latest head still requires a fresh exact-head CI result.
- Remaining acceptance: external Android overlay/lock-screen service and scheduled bubble reminders; physical-device gesture QA; final reduced-motion/burst QA; confirm persisted reorder after reopening on phone/tablet. No APK was built or produced.
- Guardrails unchanged: application ID `ai.bfb.azkar`, version `0.3.0-dev`, build number `10`; no signing secrets or catalog publishing used.


## 2026-12-08 — Adhkar integration merged to main
- The clean integration candidate PR #41 was merged to main at `cfc9190e9888a66cab53148533dc20601d67f273`. It was based directly on main `da5b1f9f111d4a18b609448b180ef16165f53af4`, compared 16 commits ahead / 0 behind, and did not merge/rebase/cherry-pick the divergent history of PR #31.
- Exact-head PR validation run #1910 (`48164812506`) succeeded: publisher/signature checks, Tanzil source package validation, JVM tests, Android test-source compilation, Kotlin Debug/Release compilation, and Debug/Release lint. Gradle reported BUILD SUCCESSFUL (67 tasks). No APK was produced by that PR run.
- Main push workflow #1911 (`48167204272`) was triggered by the merge commit's explicit `[build]` marker. It is running the full verification gate first; the Debug APK job starts only after that gate succeeds. No APK is available until artifact upload completes.
- PR #31 remains open/Draft and untouched as the original feature-work provenance branch. Its changes are integrated through PR #41; do not merge PR #31.
- Earlier merged work remains in place: #34 XLSX fail-closed repair, #36 signed Quran catalog publisher, #38 Quran-wird widget, #39 Quran word-tap correction, #40 bounded offline package reads, and #30 prayer/Mushaf integration. PR #29's Focus Mode, Study Lens, TalkBack action and tablet side pane are present on main through #30. Old PRs #32/#33, #35/#37 and #21 are superseded by newer merged work.
- Remaining gates: physical phone/tablet QA; external bubble overlay permission/lifecycle and actual scheduled reminder delivery; drag cancellation/auto-scroll/persistence and gesture-conflict testing; final reduced-motion/burst visual QA; full 604-page KFGQPC page-image reader; licensed optional Quran packages; SAF import/device acceptance; Prayer/Adhan multi-city seasonal and alarm/audio acceptance.
- Keep version `0.3.0-dev`, build `10`, release application ID `ai.bfb.azkar`, and Debug suffix identity `ai.bfb.azkar.debug`. No Release APK, signing-key change, or catalog publication was performed.


## 2026-12-08 21:47 UTC — Debug evaluation APK built and verified (Workflow #1911)

- Main push Workflow #1911 (`48167204272`) completed successfully on application source commit `cfc9190e9888a66cab53148533dc20601d67f273`. The later main commits in this checkpoint are documentation-only and do not change the built application source.
- Verification job passed: Quran catalog/signature tests, Tanzil offline source-package validation, JVM unit tests, Android test-source compilation, Debug/Release Kotlin compilation, and Debug/Release lint. The Gradle verification build reported BUILD SUCCESSFUL in 6m18s.
- Debug APK job passed all steps: `assembleDebug`, package/version identity verification, and artifact upload. Verified package metadata: application ID `ai.bfb.azkar.debug`, versionCode `10`, versionName `0.3.0-dev-debug`. The release-signed APK job was skipped.
- Artifact: `azkar-debug-apk-1911`, artifact ID `16221432473`, available until 2026-12-22 21:46 UTC. ZIP SHA-256: `64371bf24f677316dda4d04064c89dc914fbd3a6763a51a8b115eaa3b3f8e418`.
- Extracted APK filename: `Azkar_v0.3.0-dev_build10_debug.apk`; size 25,588,568 bytes. Independently calculated APK SHA-256: `5cb5b3a5ce199996165886008db2032a43e361284958188c273480c9d8db47dc`, matching the `SHA256SUMS.txt` entry inside the artifact ZIP.
- Quality reports artifact ID `16221941251`; Tanzil offline source package artifact ID `16217764820` (308,457 bytes). These are separate artifacts, not APK contents.
- No Release APK was generated, no release signing secrets were used, and VERSION/BUILD_NUMBER/application ID were not changed. No physical-device installation or interaction test is claimed.
- Next acceptance: install and test on Huawei MatePad 2023 and a current Android phone; verify update/install behavior, RTL, curtain/bubble gestures, reorder persistence, counters/Undo/history, notifications, Quran offline reading and prayer/Adhan behavior. If an existing Debug installation refuses to update, do not uninstall before backing up local data; signing continuity with older Debug builds has not been established.


## 2026-12-09 — External Android Dhikr Bubble handover

- PR #50: https://github.com/Mohammedazizhedia/Azkar/pull/50 — branch `feature/outside-app-dhikr-bubble-2026-12-09`, head `0612f606b9e657183aa389bcc01119e1486f7bc2`, Draft/open; Issue #48.
- Exact-head CI #1994 (run ID `48232683722`) is still in progress at this checkpoint. The main Kotlin/unit-test/Android-test-compilation/lint step has not completed. CI #1992 is an older-head success only.
- PR #47 separately fixes disabled curtain entry points; both PRs touch `MainActivity.kt`. A future integration must reconcile the curtain entry guards and bubble lifecycle synchronization in one reviewed file. Do not merge blindly.
- Do not edit these active workstream files from the coordinator branch without explicit coordination: `MainActivity.kt`, `AndroidManifest.xml`, `AdhkarExperienceSettingsSection.kt`, `OutsideAppDhikrBubbleService.kt`, `OutsideAppBubbleActivationPolicy.kt`.
- No APK was built; no Huawei/Samsung physical-device test is complete. Overlay permission grant/revoke, notification Restore/Stop, foreground/background lifecycle, gestures, teardown and OEM behavior remain acceptance items.
- Android implementation only. HarmonyOS requires native ArkUI work. No lock-screen visibility or boot auto-start is guaranteed. Review `specialUse` foreground-service policy before release.
- No PR merge, APK build/download, or release action is authorized by this handover. Keep version `0.3.0-dev`, build `10`, and current package identity unchanged.


## Handover — Bubble + curtain coordination (2026-12-09)

- Clean integration branch: `integration/bubble-curtain-coordination-main-2026-12-09`, based on current main `51a8fc703997eb6e8d99dbd8d717645255aac0e3`.
- Ports PR #50 Android overlay implementation and preserves `MainActivity.kt` bubble `onStart`/`onStop`, `onResume` permission/settings reconciliation, and current-dhikr/preferences synchronization. It also applies PR #47's `curtainPreferences.enabled && curtainPreferences.showHamburgerTrigger` guard to the main adhkar hamburger and empty-state browse-categories action.
- Original PR #47 and #50 branches were not modified. No force-push, merge, APK/Release, package ID, version/build-number, or signing changes.
- CI and physical QA remain pending. Test Huawei MatePad 2023 and a current Android phone for overlay grant/revocation, foreground/background, Restore/Stop, touch/drag/long-press, and curtain gestures/disabled-state behavior.

## Handover — Bubble/curtain static review fixes (2026-12-09)

- Latest reviewed integration branch: `integration/bubble-curtain-coordination-main-2026-12-09`.
- Fixed external bubble timer semantics so duration begins on background visibility and pauses while Azkar is foreground.
- Notification Stop now persists outside-app display disabled; lifecycle synchronization will not restart it.
- External bubble now uses configured motion and haptics.
- Removed misleading UI toggles for unsupported lock-screen request, unimplemented scheduled triggers/quiet hours, and unimplemented curtain reduced-motion. Existing preference fields were retained for compatibility.
- Exact-head CI must be rerun; physical QA on Huawei MatePad 2023 and an Android phone remains mandatory. No APK/Release, merge, version, build number, package ID, or signing change was made.
- Curtain gestures now use explicit configurable left/right edge detection; generic drawer swipe recognition is disabled to prevent accidental opening from the middle of content.
- Activity configuration changes (including tablet rotation) no longer trigger a false background state. Service sync reads durable preferences before starting, so a stale UI snapshot cannot undo notification Stop.


## Handover — Curtain gesture interception fix (2026-12-09)

- Commit `0705e9deedd5c37582ab8beaea38cd59b7f97ef5` updates `MainActivity.kt` on the coordinated integration branch.
- The previous recognizer observed horizontal drags across the entire content column and only filtered by edge at drag end; that could consume horizontal swipes intended for adhkar cards. The replacement checks the initial down position first, requires an unconsumed down, and only then participates in horizontal touch-slop/drag handling for the enabled physical edge.
- Exact-head CI and physical touch QA remain pending. No APK/Release, merge, package ID, version/build number, or signing change.


## Handover — Notification/settings preference synchronization (2026-12-09)

- Commit `597be291047acb6a66778f7719ebd23dbf558f81` adds a SharedPreferences listener to `AdhkarExperienceSettingsSection` so an external notification Stop action is reflected in the UI when returning to an already-composed settings screen.
- Listener reloads the additive experience preference snapshots and unregisters on disposal. Verify there are no duplicate listeners/leaks during settings navigation and that the external switch visibly turns OFF after Stop.
- Exact-head CI and device QA pending. No APK/Release, merge, package ID, version/build-number, or signing changes.


## Handover — Restore after service process recreation (2026-12-09)

- Commits `1084a3cff86507f5e4e62d449da4f88b25855c8d` and `8db9a2cc33ee50f1b2daf08c6b69c49e53a51e34` harden the notification Restore path.
- Non-STOP commands promote the service to foreground before dispatch. A fresh service instance defaults to background; MainActivity start/resume synchronization explicitly passes foreground=true.
- Test notification Restore after the app process is reclaimed while Azkar is not visible. Also verify that opening Azkar still removes the outside overlay and that a live service preserves its current foreground/background state.
- Exact-head CI and physical-device QA pending. No APK/Release or merge.


## Handover — PR #55 post-merge verification (2026-12-09)

- PR #55 is merged to main at `b78834b51d60119af6f93d7488744f086f8abed9`.
- Main verification run #48283109163 passed against main commit `9c54fb5071002107ad07a8550ed008ef30ae64a0`: JVM tests, Android test-source compilation, Kotlin compilation, Debug/Release lint, Quran catalog tests, and Tanzil offline package validation.
- Artifacts: Tanzil offline package ID `16273222928`; quality reports ID `16272503197`. Both have 14-day retention from 2026-12-09.
- No APK was built. No Release artifact was built.
- Non-blocking warnings: deprecated Android/Compose APIs, unchecked casts in `SharedPreferencesAdhkarExperiencePreferencesRepository.kt`, nullable JSONArray test access in `AzkarEncyclopediaAssetImportTest.kt`, and GitHub Actions Node 20/setup-java deprecation notices. Follow up separately.
- Hard blocker for update APK: configured Debug certificate `57fd77f3...` does not match installed Build 10 certificate `baf36530...`. Do not alter secrets, create a replacement key, bypass guard, or uninstall the user's app. Recover the exact installed signing key or establish an explicitly approved migration/backup path first.
- Next acceptance: physical SAF import/preservation + device QA (Huawei MatePad 2023 and Samsung S25 Ultra); independent Quran/hadith/virtue source review. Keep V11 DRAFT pending that review.


## Handover — Debug signing key clean-install approval (2026-12-09 10:55 UTC)

- User approved a clean install for the next Debug APK: uninstalling the currently installed Build 10 is acceptable, with the understanding that local app data may be lost unless backed up first.
- Existing GitHub secrets were not changed: `AZKAR_KEYSTORE_BASE64`, `AZKAR_KEYSTORE_PASSWORD`, `AZKAR_KEY_ALIAS`, `AZKAR_KEY_PASSWORD`.
- Canonical signing certificate SHA-256 remains `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`. `docs/INSTALLED_DEBUG_CERT_SHA256` was updated to this same value to record the approved clean-install baseline and satisfy the workflow's existing guard.
- This is not key rotation: the current key is retained and must be used for all future Debug APKs. Never replace the secrets or fingerprint without explicit user approval.
- No APK has yet been built or delivered. Next action is a manual workflow dispatch with `build_debug_apk=true`, followed by verification of the produced APK certificate, package ID, version metadata and SHA-256. Debug only; no Release build.


## Handover — Quran.ws integration first slice (2026-12-09)

- Branch: `feature/quran-ws-mushaf-engine-integration-2026-12-09`.
- Added `ws.quran:quran-text:0.1.0` and `ws.quran:qvp-android:0.3.0`, `QuranWsHafsTextSource`, `QuranWsPageSurface`, and source-boundary tests.
- The QVP dependency is pinned to the published Maven Central version observed during this review. Quran Engine source changelog says 0.11.0 while the Maven Central index listed 0.3.0 as latest; verify exact API/data compatibility in CI before merge. Do not blindly change to 0.11.0.
- No QVP page data has been downloaded or installed; no reader route has been switched. The `madinah_pages` store/installer, pinned manifest, 604-page integrity tests, reader wiring and device QA remain open.
- Existing Tanzil source and all app identity/signing/version settings remain unchanged. No APK, release or merge claimed.
- See `docs/quran/QURAN_WS_INTEGRATION.md`.


## Handover — Quran.ws page-store and CI verification gate (2026-12-09)

- Added `QuranWsPageStore` (read-only, expects an already verified installed package) and tests for QVP1 magic/version/page-number and 604-page bounds.
- Added complete 604-page and 114-surah total-count checks to `QuranWsHafsTextSourceTest`.
- Added `scripts/verify-quran-ws-page-package.py` to CI. It pins `data-v0.7.0` outer size/hash and validates the internal manifest/file hashes, all QVP page headers, sidecars, atlas and surah-name coverage before any future app integration.
- Current branch still has no QVP data installed and no dedicated signed `madinah_pages` installer; existing Quran reader is not switched. Exact final-head CI is required before merge.
- No APK, package/version/signing changes or device acceptance.

## Handover — Mushaf download and reader integration (2026-12-10)

- Continue from Draft PR [#83](https://github.com/Mohammedazizhedia/Azkar/pull/83), which consolidates two parts: verified Quran.ws Madinah QVP page rendering in `QuranReaderScreen`, and adding the pinned `madinah_pages` package to the signed catalog publisher.
- Current PR base is main SHA `03a6c94379858dd31eb38ceb688b4fa9ed31e437`; PR #82 is closed as superseded and its reader change is included in #83.
- Do not merge until the exact current PR head passes Android verification CI and the complete diff is reviewed.
- Catalog publication requires the dedicated `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64` secret to match the Ed25519 public key pinned in Android. Never ask for or paste the private key in chat. Publication is manual-only and requires explicit dispatch.
- Once merged and published, use `https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/catalog.json` in the app's Download Center. The Quran.ws page archive itself remains hosted at its immutable upstream release URL.
- Remaining acceptance: actual download/install, page rendering and offline read on Huawei MatePad 2023 and Android phone. No APK, publication or device result is currently claimed.
- Preserve Tanzil text package/store, V11 adhkar source, app ID, VERSION/BUILD_NUMBER and Android signing identity.

## Handover — default Quran catalog URL (2026-12-10)

- The user supplied `https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/catalog.json`; PR #83 now sets it as the Download Center default through `QuranDownloadCenterRepository.DEFAULT_SIGNED_CATALOG_URL`.
- Existing saved custom URLs take precedence; the input remains editable.
- The raw URL currently returns 404 because the `quran-content` branch does not yet exist. This is expected until the signed publisher workflow runs successfully after merge.
- Latest CI run at the time of this note: [#48423058284](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48423058284), pending; PR #83 remains Draft/unmerged.
- Do not expose or request the Ed25519 private key in chat. Publication requires the repository secret `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64` matching Android's pinned public key and manual `publish_catalog=true` dispatch.
- After publication, verify both `catalog.json` and `catalog.json.sig`, then test update/download/install and offline page reading on tablet and phone. Do not claim success before those checks.


## 2026-12-10 — Quran catalog publishing handover

- PR #85 is merged to main as `1ce87f93673277fe87e2071290544249231dff1c`. Exact-head CI run #2329 passed; APK job skipped.
- User added the dedicated repository secret `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64`. Never read, print, or request its private value in chat.
- To publish: GitHub repository → Actions → “Publish signed Quran content catalog (no APK)” → Run workflow, select branch `main`, set `publish_catalog=true`.
- The current connector cannot dispatch workflows. At this handover, `quran-content` does not exist and raw `catalog.json` / `catalog.json.sig` return 404. Do not claim publication until the workflow succeeds and both files plus signature verification are confirmed.
- This publisher does not build an APK. Next after publication: verify stable URL and Download Center catalog/signature behavior, then Debug build/device acceptance separately.



## Handover — signed Quran catalog successfully published (2026-12-10)

- Publisher workflow [run #48434660875](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48434660875) completed successfully; all job steps passed.
- `quran-content` now exists and contains `catalog.json`, `catalog.json.sig`, `catalog.json.sha256` and `tanzil-hafs-uthmani-v1_1.zip`. The catalog and signature raw URLs were fetched successfully after publication.
- Catalog version 1.2 advertises Tanzil Uthmani v1.1 Hafs text and Quran.ws Madinah Hafs pages `data-v0.7.0` (604 pages). Stable URL: https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/catalog.json
- The publishing job validates the generated signature before publication; all signing and publish steps completed successfully. Do not expose the private key.
- This workflow builds no APK. Next owner: app integration/device QA — verify catalog retrieval and signature acceptance in Download Center, package download/install, and offline reading on Huawei MatePad 2023 and an Android phone. Debug APK only if separately requested; no Release build.

 
## Handover — Bubble consolidation (2026-12-10)
- Continue from branch `integration/bubble-consolidation-2026-12-10`, created from main SHA `f4f6138cda5ba8c3b36c31767f7cc5a32da88157`.
- Source changes transferred from PR #84/#86 are limited to five Android files: chain renderer, settings section, external overlay service, preferences repository, and preferences domain model.
- The consolidated chain renderer contains both the pause/resume reading behavior and the saved palette/opacity integration. The settings/repository/domain files contain the 45-second default and 15–180-second validated duration range. The external service no longer stops solely because the current dhikr candidate is blank.
- The current-main Quran catalog public key and unrelated main commits were preserved; do not copy older PR Gradle configuration over main.
- Previous PR #84 CI run #2325 and PR #86 CI run #2343 succeeded for their old heads, but PR #86's Debug APK job was skipped. Those results do not validate this new integration head.
- Next: inspect diff, wait for/run exact-head CI, produce Debug APK only after checks, inspect artifact/signing/package/version, then ask user to test on Android phone and Huawei MatePad 2023. No device test or merge is claimed.
- Keep PRs #84/#86 and their branches until the new PR is merged and the main branch is verified. Then close/delete superseded resources.


## Handover — PR #88 post-#87 synchronization (2026-12-10)
- Current main includes PR #87 merge commit `176f9aa27385d75888a993577953ac816ef91b97`.
- PR #88 originally branched from pre-#87 main and had stale versions of four overlapping files. Reconciliation must retain 45-second default, 15–180-second bounds, Lavender palette and #87 regression tests, while preserving #88's curtain 72%/18dp defaults and `CurtainOrder.moveBefore`.
- Curtain implementation remains Draft in PR #88. Next gate is exact-head CI on the synchronized branch, no APK. Then obtain explicit user/device acceptance before any merge.
- Keep #84/#86 open for traceability unless user explicitly authorizes closing them; leave #80 untouched.


## Handover — Daily Plan / prayer selective port from PR #80 (2026-12-10)

- Work branch: `integration/daily-plan-mainline-2026-12-10`.
- Branch started from post-PR #88 main commit `efdf42856b834a65b602f4c58a00e20a3a7f61ec`; latest main documentation commit `c4e1f1a99482cc4a1cbb960e96e6e90326ce91da` was merged into the integration branch.
- PR #80 remains open and untouched. The integration is selective because its source branch had diverged and contained unrelated Quran publisher/workflow changes.
- Ported the Daily Plan, prayer accountability, prayer automation, closure, reminder, and related regression-test changes. Three MainActivity hunks in old curtain UI sections were skipped because PR #88 already supplies the current curtain implementation.
- Added explicit selected-prayer routing: a Daily Plan prayer task passes its `prayerName`; MainActivity stores it; PrayerDashboardScreen receives it as `initialAccountabilityPrayer`; PrayerAccountabilityPanel expands that prayer.
- Existing Quran task routing was compared with current main and is unchanged. Do not redesign or replace the Mushaf.
- PR #80 CI run `48436387839` failed only two reminder-window assertions in 428 tests. The tests used `now=1,000,000` and `now=2,000,000`, making the 12-hour/6-hour boundary timestamps negative. Integration fixtures now use `100,000,000`; production freshness checks were not weakened.
- Next: create/update the integration PR and run exact-head no-APK CI. No APK, physical-device test, or merge is claimed. Keep PRs #84/#86 open; do not close them without explicit approval.


## 2026-12-10 — Daily Plan / Prayer selective PR #80 integration

- Working branch: `integration/daily-plan-mainline-2026-12-10`; original PR #80 remains untouched and unmerged.
- Scope transferred: reminder replay and closure safeguards; grouped Daily Plan routines/progress; session visibility/undo; prayer automation/accountability and selected-prayer navigation; related regression tests.
- Selected prayer task names are passed to `PrayerDashboardScreen.initialAccountabilityPrayer`, and the accountability panel expands the corresponding prayer. General entry remains non-specific.
- The two failing PR #80 reminder tests used synthetic `now` timestamps too small for their look-back subtraction. Their fixtures were moved to `100,000,000L`; production predicates were not changed.
- Existing Quran/Mushaf reader routing is preserved; no redesign or unrelated catalog workflow was transplanted.
- Current branch has not yet passed exact-head CI. No merge, APK, Release output, or device acceptance is claimed.
- Detailed file inventory and validation gates: [Daily Plan PR #80 integration handover](DAILY_PLAN_PR80_INTEGRATION_HANDOVER_2026-12-10.md).


## Handover — hierarchical user-group UI integration (2026-12-12)
- Continue on `rebuild/clean-application-2026-12-11`, PR #124 Draft, from exact head `f7dd752996d0d55c09bf7f7bf73e435a3112cd85`.
- Exact-head CI run [48891240600](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48891240600) passed Kotlin/unit tests, Android test compilation, Kotlin compilation, Lint, Quran source-package validation and stable Debug-keystore verification. APK job was skipped; no APK/Release was created.
- MainActivity audit confirms two V1-backed user-group UI flows: batch selection and Settings management. Both contain direct V1 reads and writes (load, reorder, upsert, delete). The V2 repository/controller and selection resolver are not yet connected to either flow.
- Next change must convert both flows together. Do not introduce V2 UI writes while any V1 mutation callsite remains.
- Target UI: expandable root/subgroup hierarchy; create, rename, reorder and reparent; member add/remove/move; explicit confirmation for subtree deletion; batch selection uses V2 root/subgroup semantics.
- Preserve legacy group IDs, Dhikr IDs, membership order, timestamps, descriptions and colors. Never delete canonical Dhikr records or reset progress.
- Do not read/write real device preferences or run migration; prepare backup-backed read-only inspection only after code and CI validation.
- Keep main unchanged, PR #124 unmerged, no APK/Release unless explicitly requested.


## Handover — approved single-owner group-management architecture (2026-12-12)
- User approved consolidating similar functionality into one canonical destination. See `docs/rebuild/DECISION_SINGLE_OWNER_FEATURE_ARCHITECTURE_2026-12-12.md`.
- Settings → Dhikr Management owns group creation/edit/reorder/reparent/member operations and confirmed subtree deletion.
- Selection UI is limited to hierarchy browsing, expand/collapse and selection, with a lightweight “Manage groups” shortcut. No embedded editor or group writes.
- Counter/focus screens keep count/progress and route management shortcuts to the canonical destination.
- Implement lazily; share V2 domain/controller/state, not a heavyweight composed screen. Avoid repeated reads/recomposition and preserve stable IDs/progress.
- Next: convert both MainActivity V1 flows together; eliminate all V1 writes in the same patch, then test hierarchy, selection, state refresh, RTL/responsive layout and exact-head CI. No device migration/write is authorized.
- Latest exact-head CI run 48896884933 passed; APK job skipped. No APK/Release, merge or main update.


## Exact-head CI checkpoint — 2026-12-12

- Commit verified: `3830b1a9dbdceb0993f3b56b9a3bfa76b65f7323` on `rebuild/clean-application-2026-12-11`.
- GitHub Actions run [#48898828764](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48898828764) completed successfully.
- Stable Debug-keystore verification: success.
- Kotlin, tests, lint, and Quran source-package validation: success; no failed steps reported.
- Update-compatible Debug APK job: skipped by policy. No APK or Release artifact was produced.
- The run validates this exact source head only. It does not establish physical-device acceptance or complete the Dhikr Management UI migration.

## 2026-12-12 — Coordinated V2 user-group UI integration

- Replaced both MainActivity V1 custom-group flows together: the Settings → Groups section now hosts the V2 management panel, and batch selection reads the V2 tree and uses UserDhikrGroupTreeSelection.
- Removed all SharedPreferencesCustomDhikrGroupRepository, CustomDhikrGroupSelection, and inline V1 group-editor/mutation references from MainActivity.kt. No V1 UI writer remains there.
- Added the hierarchical management panel: create root/subgroups, expand/collapse, rename, description/color editing, sibling ordering, subgroup reparenting, member search, add/remove, ordering, moving a dhikr between groups, and confirmed subtree deletion. Canonical dhikr records and counter progress are not deleted by group operations.
- Added controller commands for validated group details, dhikr ordering, and atomic membership replacement. Membership edits now use one repository save rather than one write per selected dhikr.
- Batch selection is read-only for custom groups; selecting a root includes its direct subgroup members and selecting a subgroup includes only its own members.
- No device preferences were read or migrated; V2 legacy conversion remains in-memory until a user-initiated save. No APK, Release, merge, or main update.
- Current code head at this checkpoint: 5c211156caa7699857d06473924ba3f6ed1b6be3. Exact-head CI run [48902323163](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48902323163) is pending behind the earlier verification run; do not treat the UI batch as validated until its exact-head run succeeds.
- Remaining: CI result, on-device phone/tablet review, accessibility/RTL checks, and explicit backup-first migration acceptance.

## Debug APK build request — 2026-12-12

- The user requested a downloadable Debug APK from the current rebuild branch.
- Workflow run #2743 validated the source and signing certificate, but its `build_debug_apk` dispatch input was not enabled; therefore no APK artifact was produced by that run.
- A subsequent push-triggered build is requested using the workflow's documented `[build]` commit-message gate. Preserve Debug-only output, current package/version/build identity and the pinned update-compatible signing certificate. Do not create a Release artifact or merge PR #124.


## 2026-12-12 — Current continuation point

- Branch: `rebuild/clean-application-2026-12-11`; PR #124 remains draft/unmerged; `main` is protected from this work.
- Prayer automation domain models/rules have been separated from Android persistence and system scheduling. Check exact-head CI for the extraction commit before continuing.
- Next: extract the Prayer section UI from `MainActivity` without changing repository ownership, saved settings, navigation callbacks, or the time resolver; then complete prayer source-version comparison and device acceptance.
- Do not create an APK unless explicitly requested or technically necessary. Current priority is source migration and no-APK validation.


## 2026-12-12 — Migration commit reference

- Prayer automation domain extraction: `3db1cf0325bad48627f3bffa6f5935669db51d46`.
- The currently successful no-APK quality job #2765 covers only parent `214470d`; run exact-head validation for the extraction commit before the next code refactor.
- No new APK build should be initiated unless the user requests it or a technical requirement makes it necessary.


## 2026-12-12 — APK build policy

- Removed automatic APK assembly from pull-request and commit-message triggers.
- Debug APK production now requires the explicit Actions `workflow_dispatch` input `build_debug_apk=true`.
- Routine migration commits and their Kotlin/test/lint verification must not produce APKs unless the user explicitly asks or a technical need is established.


## 2026-12-12 — Exact-head group integration and CI checkpoint

- Current branch head: `f56f28aa13c736e80e7261f1bcc40a7a69c79438`.
- Confirmed both MainActivity custom-group flows are V2-backed: Settings management panel and batch selection resolver.
- Confirmed no V1 custom-group repository or selection class references remain in MainActivity.
- Exact-head GitHub Actions run [48999526225](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48999526225) passed Kotlin/tests, Android test compilation, Kotlin compilation, Lint, Quran source validation and stable Debug-keystore verification.
- APK job was skipped; no APK/Release artifact was produced.
- Remaining acceptance: device review, RTL/accessibility, backup-first migration approval, Quran update-in-place regression, prayer redesign, and design-to-Compose integration.
- PR #124 remains Draft/open; do not merge or alter main without approval.


## Quran package install crash-recovery audit — 2026-12-12

- Reviewed `QuranDownloadCenterRepository`, `QuranPackageDownloadWorker`, `QuranOfflinePackageRepository` and the existing WorkManager state test.
- Confirmed explicit restart uses REPLACE only for ENQUEUED/BLOCKED work; normal enqueue remains KEEP. Worker uses a cache `.part` file, range resume, signed catalog metadata, SHA-256 verification and then calls the package installer.
- Identified a separate crash window in `QuranOfflinePackageRepository.install`: after renaming the old package to `.bak` and before promoting staging, process death can leave the active package path absent. Current `load()` does not recover that backup. No dedicated installer recovery test was found.
- This is a code-review finding, not a proven root cause of the update-in-place symptom. Add recovery and deterministic tests before marking install resilience complete.


## Quran text-package recovery implementation — 2026-12-12

- Latest source commit: `4b5c41944874b72541af43ec52b76cbf8bec24fa` on `rebuild/clean-application-2026-12-11`.
- `QuranPackageFileRecovery` validates active/backup candidates using the full package decoder. A valid active file takes precedence; otherwise a valid backup is restored, with invalid active bytes quarantined. A staging file is never promoted by recovery.
- Install now validates persisted staging and activated archive bytes before removing the previous backup. Explicit package removal also removes backup and staging files.
- Added `QuranPackageFileRecoveryTest` with four JVM tests. These tests have been authored but are not yet reported as executed.
- GitHub Actions lookup for the latest exact commit returned no workflow runs for either pull_request or push. Do not claim compilation/tests/CI passed until an exact-head run is observed.
- This is limited to `QuranOfflinePackageRepository` and does not identify the root cause of the two-package update-over-existing issue. Preserve user data; no uninstall, APK, merge, or main update.
- Next: obtain exact-head no-APK CI, fix any failures, then plan on-device update-over-existing tests for each Quran package independently.

- Follow-up safety guard committed as `1f491dda3475f4b68256d7836238d6b0f472eca3`: installation now refuses to clear a backup while an existing active file is invalid/unreconciled. Keep the prior backup intact in that case.


## Quran recovery verification update — 2026-12-12

- Workflow [#49019065891](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49019065891) completed successfully on exact source commit `14d4a710b0e33ff953ac04a1345c7a15d47d8ede`. Kotlin/unit tests, Android test compilation, Debug/Release Kotlin compilation, Debug/Release Lint, Quran catalog/source validation and stable Debug-keystore verification all passed. APK job was skipped.
- Added a fifth JVM recovery test on commit `73811d7c3d720fff019203f0f413554ea1a5f423`, covering the case where a valid backup and unverified staging file coexist. The latest test commit still requires its own exact-head CI run.
- Recovery implementation and tests are limited to the text-package installer. No claim that the separate update-over-existing two-package download issue is resolved. No APK, uninstall, data clear, PR merge or main update.


## Quran.ws QVP installer recovery implementation — 2026-12-12

- Added `QuranWsMadinahPagesInstaller.recoverInterruptedInstall()` to reconcile uniquely named `.backup-*` and `.staging-*` directories after process death.
- A candidate backup is eligible only after full `VERSION.json` identity/format validation, exact payload inventory, SHA-256 verification for every listed file, required asset checks and all 604 QVP page header checks.
- Valid active package takes precedence; invalid active content is quarantined if a verified backup can be restored. Staging is never promoted. `QuranWsPageStore` invokes recovery only if a backup candidate exists.
- Added four JVM tests in `QuranWsMadinahPagesInstallerTest`. Latest code commit `055b3fe7f582b4b8f8a1b0ca7386bca1cad6651d` is awaiting exact-head CI. Earlier run #49019065891 does not validate these changes.
- Text ZIP recovery has four CI-passed tests on commit `14d4a710`; the fifth text test and QVP changes are newer and need exact-head verification.
- No APK, uninstall, data clear, PR merge or main update. Device update-over-existing tests for both packages remain open.


## QVP concurrent recovery guard — 2026-12-12

- Recovery is now serialized with a process-wide lock shared by all `QuranWsMadinahPagesInstaller` instances, not merely an instance-level monitor.
- The QVP installer test suite now has seven cases, including two concurrent readers attempting recovery from the same backup.
- Latest code head `0487673e00048cc8b28081dd0ab453ae8b6dd0cd`; exact-head CI is pending. The earlier successful workflow #49019065891 does not cover this QVP code.


## Main Settings stability — handover (2026-12-13)
- Work is one closed-task workflow: Task → Plan → Patch → Test → Verify → Done. Current state is **Verify**, not Done.
- Exact code head: `c0c498bc94383a0887b71b1e1cd10829f756d94c` on `rebuild/clean-application-2026-12-11` / PR #124.
- Exact-head workflow #2829 passed: https://github.com/Mohammedazizhedia/Azkar/actions/runs/49111722291. It ran stable Debug-key verification, Quran package validation, unit tests, Android test compilation, Kotlin compilation and lint.
- Eight planner tests cover global/category target precedence, custom overrides, ijtihadi precedence, completion boundaries, unchanged progress, empty/unknown IDs and a 10,000-item list.
- Next required action: build a Debug APK from this exact branch/head with the pinned Debug key, install as an update without uninstalling the existing app, reproduce Main Settings → Save & Close on the user's device, and collect Logcat/ANR evidence if it still exits.
- Workflow #2829 did not build an APK; its Debug APK job was skipped. No device test is claimed. Keep PR #124 Draft/open; do not merge without approval.


## 2026-12-13 — Daily Plan redesign handover

**Tracking:** [Issue #126](https://github.com/Mohammedazizhedia/Azkar/issues/126)  
**Canonical target:** `docs/DAILY_PLAN_REDESIGN_TARGET_2026-12-13.md`  
**Branch:** `rebuild/clean-application-2026-12-11`

The user replaced the previous Today/Tomorrow-oriented plan concept with persistent routine templates and a date-driven calendar. The landing page has three primary cards (setup, display/execute, progress) and a dedicated calendar below. Setup has adhkar, Quran and prayer; each supports routine and non-routine scheduling. Adhkar routine has morning, evening and during-day periods. Personal adhkar must be creatable/editable without mutating V11. Execution reuses existing adhkar sessions, Quran reader and prayer flows. Quran Back restores the same date/task list. Progress reports both adhkar-card completion and total repetition completion, with prayer/Quran breakdowns. Calendar combines routine rules, scheduled rules and date overrides, including weekday recurrence such as Al-Kahf every Friday.

**Critical unresolved decision:** latest wording specifies Fajr→Isha, but earlier 2026-12-10 context confirmed midnight/Fajr/Maghrib as the three day-start modes; a separate earlier preference was Isha→next-Maghrib. The interval after Isha until midnight must be assigned explicitly. Do not implement boundary logic until semantics are reconciled.

**Current status:** specification and issue created only. No code implementation, CI, build, APK, merge or device test has been performed for Issue #126. Continue with read-only audit first; preserve data/keys/closure snapshots and protected app invariants.


## Boundary semantics resolved — 2026-12-13

The user confirmed three fixed modes: Midnight→midnight; Fajr→next Fajr (the after-Isha interval remains in the same day until next Fajr); and Maghrib→next Maghrib. Do not close at Isha. The canonical spec and Issue #126 now reflect this; engine implementation and tests are still pending.


## Daily Plan — implementation handover checkpoint (2026-12-13)

The first source-code slice is committed on the isolated PR branch at `f27ea6f339c8c610f69dd7de6329044d83e85ca3`. `DailyPlanLaunchPanel.kt` provides an adaptive Setup / View / Progress entry panel and separate Calendar entry, integrated into the existing dashboard. Setup delegates to the existing task-add flow; Progress reads existing summary/closure data; Calendar selects a date. Existing counters and repositories remain the sources of truth.

This is a visual/navigation starting point, not the requested full Daily Plan redesign. The legacy Today/Tomorrow behavior and per-date task storage are still present. Next work: audit and model persistent routine rules, scheduled rules, date overrides and daily projection; add personal adhkar creation and flexible morning/evening/during-day membership; preserve adhkar/Quran return navigation; connect prayer subtasks to existing accountability; separate adhkar-card counts from repetition counts; implement operational-day boundaries and safe migration; then test exact-head CI. No APK/Release, merge, or device acceptance is claimed.


## Daily Plan — domain foundation handover (2026-12-13)

The first platform-neutral domain slice is committed at `0ccb8c58a7a6e0478a103a701b10ce6f3679a3b9`. It defines routine templates, scheduled rules, date overrides, a read-only daily projection engine, and timezone-aware operational-day windows/date resolution. Recurrence currently supports one-time, weekly/biweekly and monthly dates. Hijri recurrence is deferred until it can use the existing Hijri calendar source rather than a fabricated conversion. Projected routine/scheduled items reset completion to zero, canonical Dhikr deduplication is scoped by placement, and provenance is retained.

JVM tests were added but are not yet verified passing. The domain types are not yet connected to Android persistence or the existing closure store. Next: inspect and specify versioned migration from date-keyed legacy SharedPreferences; integrate actual Fajr/Maghrib timetable and persisted mode; connect the UI and existing adhkar/Quran/prayer engines; verify no historical snapshot or user data is rewritten. No APK, Release, merge, or device acceptance.


## Daily Plan — rule persistence foundation (2026-12-13)

Commit `b807860017606335e19e6a41dfd9bfb5068b7669` adds a separate schema-v1 `DailyPlanRuleStore` for routine templates, scheduled rules and date overrides. It serializes one-time, weekly/biweekly and monthly recurrence. Rule items are stored as definitions and their daily `completed` values are reset to zero on load. Corrupt/unknown schema data is surfaced and not overwritten. The store is intentionally isolated from the legacy per-date task store and immutable closure archive.

Instrumentation tests cover round-trip and corruption protection but have not yet been reported passing. The rule store is not yet connected to dashboard date projection or editing UI. Next: integrate a projection/materialization coordinator that preserves current per-date progress and closure snapshots, then add routine/recurrence editors and personal Dhikr creation. No APK/Release or merge.


## Global personal Dhikr library + Mushaf export — handover (2026-12-13)

User clarification: personal Dhikr creation is global Adhkar-library functionality. Existing group hierarchy/management (UserDhikrGroupTree, UserDhikrGroupManagementController, SharedPreferencesUserDhikrGroupRepository, UserDhikrGroupManagementPanel) should be reused. The missing architectural piece is a separate, versioned user-owned content repository for personal Dhikr and a unified catalogue resolver; do not mutate V11 or duplicate existing canonical records/counters.

Mushaf export target: select one/multiple ayat, choose an existing or newly created root/subgroup, then save each ayah as a separate Dhikr or combine the selected ayat into one record. Preserve exact verified Uthmani text, selection order, surah/ayah references and Quran package/source attribution. Imported Quran wording is read-only; title/benefit/notes/count are user metadata. Reject missing/mismatched source text rather than falling back. Return to the same Mushaf page/position after saving.

Next audit before coding: Dhikr class and all catalogue construction/lookup callsites; group-member resolution; counter/personalization/trash repositories; Quran package ayah identity and current selection/gesture state; Daily Plan task adapters. Then design migration and tests. This checkpoint records requirements only: no implementation, build, APK, CI pass or device acceptance is claimed.


## Personal Dhikr + Quran export handover — 2026-12-13

Latest code checkpoint adds a durable personal Dhikr library, manual/external create/edit panel, unified "أذكاري" collection, explicit multi-ayah selection in the Mushaf, exact Uthmani export with package/source/license metadata, and a destination dialog for an existing user group or the general library. Quran-derived text is immutable while title/notes/count are editable. Existing ayah long-press share and word-study gestures remain intact.

Storage is AtomicFile-backed in app-private files with strict schema-v1 codec; corrupt/newer data is not silently replaced. Group membership references the personal record's stable ID. The V11 encyclopedia source package is not modified. The initial persistence CI run passed; exact-head CI for the integrated UI/export changes is pending.

Remaining work: first-class user group browsing in the main drawer; safe archive/delete/restore/reorder lifecycle; favorites/notes/trash/target/progress integration; cross-screen refresh and group assignment tests; phone/tablet RTL and accessibility acceptance. Do not build APK/Release or merge.


## Personal group navigation handover — 2026-12-13

The current branch adds first-class user-created group and subgroup navigation in the main curtain. The existing user-group tree is loaded into main state and refreshed after management operations and Quran-export group assignment. Group views resolve their member IDs through UserDhikrGroupTreeSelection and display the same Dhikr records/counters; they do not clone progress. Visible Adhkar, progress totals, hidden-item scope and collection-change handling include custom group selection. Read errors remain visible and do not replace saved content with empty defaults.

The personal library panel now supports search across title, text, source and locator, and shows benefit/notes and user-entered authentication metadata. This is not editorial verification.

CI run 49137293519 is validating the group navigation commit. A follow-up commit adds personal library search and a small dependency/ordering correction; push only after the running workflow completes, then validate the exact new head.

Next: validate favorite/note/trash visibility and counter continuity for personal IDs; design content-preserving archive/restore before enabling destructive deletion; run phone/tablet RTL and accessibility acceptance. No APK, Release, merge or device acceptance.


## Custom group ordering handover — 2026-12-13

Custom group views now resolve members in saved hierarchy/member order rather than catalog order. Root selection includes root members followed by its child groups according to saved positions; subgroup selection includes only its own members. Duplicate IDs are removed while preserving first occurrence. The main Adhkar view skips category-level reordering for custom groups so this ordering remains authoritative. Domain tests cover both root and subgroup ordering.


## Daily Plan V1 → V2 migration gate — 2026-12-13

The current V2 rule store is additive rule-definition persistence, not a migration of the legacy date-keyed task store. A source audit found that legacy `DailyPlanTask` carries grouped Dhikr IDs and per-member completion, prayer name/subtask, Quran target kinds and separate visited-page progress, reminders, priority, source/benefit and schedule-day offset. The current generic V2 `PlanItem` cannot represent all of these fields.

**Do not wire a lossy adapter or switch the dashboard read path yet.** First extend the V2 contract with typed task payloads and explicit references to authoritative Dhikr counter, prayer-accountability and Quran page-progress stores. Then add golden mapping fixtures, dry-run diagnostics, date-by-date parity, idempotent journaled migration and verified readback. Keep raw V1 values and immutable closure snapshots untouched until rollback and acceptance gates pass.

Detailed audit: `docs/rebuild/DAILY_PLAN_V1_V2_MIGRATION_GAP_2026-12-13.md`. This is a repository-source audit only; no real-device preferences were accessed or modified, no migration ran, and no APK/build/CI/device acceptance is claimed.


## Daily Plan V2 typed compatibility payload — 2026-12-13

A first typed compatibility slice is now committed: `LegacyDailyPlanTaskPayload` carries the V1 task kind/detail, Dhikr IDs and per-member completion references, reminder lead, benefit/source, priority, prayer identity/subtask and day offset. V2 `PlanItem` can optionally carry it, and `DailyPlanRuleStore` round-trips the field while continuing to reset definition completion to zero. `LegacyQuranPageProgress` separately validates date-scoped first/last/visited pages; it is not embedded in a recurring rule.

Tests cover metadata retention through projection, progress reset, valid page ranges and invalid references. Exact-head CI is required. This is not yet a migration adapter: no V1 data has been read or moved, no Quran page progress has been transferred, and the dashboard still must remain on its existing safe path until the complete migration and parity gates pass.


## 2026-12-13 — Quran Download Center installed-package visibility

- The Installed tab previously showed only the primary `quran_text` package, even when the separate Quran.ws Madinah page package was installed and already usable by the reader.
- Updated `QuranDownloadCenterDialog.kt` to check the verified Madinah page store off the UI thread when the Installed tab opens/refreshes, and display the 604-page `data-v0.7.0` package independently from the Tanzil text package.
- The two package types remain separate: page-package visibility does not imply that the primary text package is installed, and the existing text-package removal action still targets only the text package.
- This is a UI visibility correction only. No package data, download worker, installer, reader routing, or user preferences were changed. A dedicated Madinah package removal action is intentionally not added until worker-cancellation and installer-lock coordination are implemented and tested.
- Commit: `0005f419ae2e6fcc53199baec91599ecbc8276e7`. Exact-head CI has not yet been verified. No APK, device test, merge, or main-branch update is claimed.


## Handover — Daily Plan first priority (2026-12-13)
- Continue on `rebuild/clean-application-2026-12-11`, PR #124. Do not switch to Quran follow-up work until Daily Plan P0 acceptance gates are addressed.
- Canonical functional requirements: `docs/DAILY_PLAN_REDESIGN_TARGET_2026-12-13.md`, Issue #126. Visual/interaction blueprint: `docs/DAILY_PLAN_UX_DESIGN_SPEC_2026-12-13.md`.
- Latest design commit: `0a4b1da346fcd987571d18ef656ec365762bcd0d`; landing panel code commit: `425773f6a51468d4b6202683a6118d1fd67e7a4f`.
- Landing panel is a presentation-only update. Do not report the Daily Plan complete: Build/Run/Progress/Calendar dedicated flows and lossless V1 progress migration are still outstanding. No APK, device test or merge.


## Corrected Daily Plan handover — 2026-12-13

- Canonical requirements remain Issue #126 and docs/DAILY_PLAN_REDESIGN_TARGET_2026-12-13.md. The UX design companion does not supersede the functional target.
- Do not recreate existing legacy Daily Plan functionality or the global personal Dhikr/Mushaf export work. The current V1 dashboard already includes Dhikr/Quran/Prayer tasks, reminders, source progress and closure behavior.
- V2 domain rules/projection/resolver and DailyPlanRuleStore exist, but source inspection confirms they are not called from DailyPlanDashboardScreen.kt. The production coordinator/wiring is the next real code gate.
- The compatibility payload is partial. No V1→V2 migration, Quran progress transfer, dry-run, parity, journal, readback or V2 read-path switch exists.
- Landing panel callbacks: Setup opens existing add-task dialog; View leaves the legacy task list below; Progress opens a summary dialog; Calendar opens Android DatePickerDialog. Do not describe these as four finished workspaces.
- Execute in order: wire projection/store → complete migration contract and journal → Setup/Run/Progress/Calendar → day-boundary integration → exact-head CI and acceptance. No APK/Release/merge/device claim.


## Daily Plan compatibility batch — 2026-12-13
- Latest code includes `LegacyDailyPlanTaskMapper` for all 17 V1 task kinds, with fail-closed unknown-kind handling and tests. The payload now separately retains V1 task completion/target and Quran target kind/reference; the rule-store codec round-trips these fields.
- This closes the pure task-kind mapping slice only. Date-scoped Quran page-progress persistence, dry-run/parity/journal/readback/rollback and production projection wiring remain open. No migration or live dashboard switch has occurred.
- Continue on the same branch/PR. Do not touch Quran feature work outside the Daily Plan target; no APK/build/release/merge.


## Daily Plan date-progress / projection batch — 2026-12-13
- `DailyPlanDateProgressStore` now provides additive date-scoped Quran visited-page persistence for migration staging. It validates page ranges, refuses corrupt-schema overwrite and blocks writes to closed dates. No V1 data has been copied into it.
- `DailyPlanProjectionCoordinator` composes V2 rules for open dates and returns the immutable closure snapshot for closed dates. It is not yet wired to `DailyPlanDashboardScreen.kt`; V1 remains authoritative.
- Instrumentation tests were added. Exact-head CI is pending; do not claim test pass until Actions reports it. Remaining gates: migration dry-run/parity/journal/readback/rollback, dashboard wiring after parity, and the four complete workspaces.


## Daily Plan read-only dry-run batch — 2026-12-13
- `DailyPlanMigrationDryRun` now scans V1 date keys, validates task mappings and Quran visited-page records, checks closure state, and returns per-date counts/errors plus SHA-256 fingerprints. It performs no writes.
- Instrumentation tests confirm V1 preference values are unchanged and unknown task kinds fail closed. Exact-head CI is pending.
- Still required: deterministic/idempotent migration journal, V2 date writes, per-date parity/readback, rollback retention, then gated dashboard integration. No live data migration has occurred.

## Daily Plan — authoritative checkpoint 2026-12-13 21:58 Egypt

> This checkpoint supersedes earlier Daily Plan notes that describe Tomorrow as a separate product feature or mark Calendar/Update as unstarted without checking the existing work. Do not reimplement completed Update/Calendar work. The product has four required stages: Setup, Run, Achievement, Calendar. Both routine and non-routine task types participate in every relevant stage.

### Product rules (locked)
- **Routine:** configure a persistent template once; project it automatically onto every applicable operational day, including future days. Each date receives independent task progress. Routine edits affect open/future projections only; closed-day snapshots stay immutable.
- **Non-routine:** one-off dated tasks or explicitly recurring rules (selected weekdays/intervals/supported Hijri dates); show only on applicable dates. Never promote to daily routine implicitly.
- **Calendar:** select any date and show that date's routine projection + matching scheduled rules + date overrides, with source labels and historical progress. Calendar is not a Today/Tomorrow tab pair.
- **Achievement:** distinct Dhikr cards completed and total repetitions are separate measures; include Quran and prayer accountability, daily/weekly/monthly/yearly history and trends. Unrecorded prayer is neutral, not missed.
- Do not create a separate Tomorrow feature. Automatic future routine projection is a rule-engine behavior, not a Tomorrow workflow.
- Reuse existing V1 counters, prayer repository, Quran progress/reader and closure snapshots. Never introduce parallel counters or mutate closed history.

### Verified branch checkpoint
- PR #124 remains Draft/open, unmerged; branch `rebuild/clean-application-2026-12-11`; head `09e62d25dbcd2dd77eb300b10899f69ea63730bb` at review time.
- Implemented: V2 routine/scheduled/date-override domain + recurrence projection and operational-day boundaries; versioned rule store; V1 mapper for all 17 persisted task kinds; Quran date-progress staging store; read-only selected-date projection coordinator; read-only migration dry-run with per-date hashes and diagnostics.
- Exact-head CI for `09e62d25...` was queued/pending in the latest recorded issue comment; no pass is claimed.
- No V1 migration writes, live dashboard switch, APK, device acceptance, Release or merge is claimed.

### Next execution order (closed gates)
1. **V1 contract audit:** verify exact task JSON fields/keys, Quran progress serialization, closure snapshot semantics, prayer repository date keys and all V1 producers/consumers. No writes.
2. **Migration safety:** deterministic journal, source fingerprint recheck, per-date semantic parity (including grouped Dhikr/member completion, prayer subtask identity, Quran page progress), idempotent staging, readback, interruption recovery and rollback. Keep V1 authoritative until all gates pass.
3. **Live projection bridge:** integrate routine + scheduled + date overrides with selected-date dashboard behind a reversible read gate; materialize without duplicate IDs/counters; future routine projection must work beyond a single next-day special case.
4. **Setup workspaces:** Adhkar/Quran/Prayer × Routine/Non-routine editors, reuse global personal Dhikr library and existing Quran/prayer sources.
5. **Run workspace:** selected-date task execution and correct deep-link/Back restoration; preserve current counters and progress.
6. **Achievement workspace:** dual Adhkar units, Quran and prayer detail, historical periods and immutable snapshots.
7. **Calendar workspace:** complete selected-date calendar, recurrence/exception editing and Hijri/Gregorian context, reusing any already completed calendar/update components.
8. **Verification:** domain/storage/instrumentation/UI/navigation/RTL/accessibility/performance tests; exact-head CI; device acceptance only when authorized.

### Current gate
- The branch has foundations and migration diagnostics, not a complete Daily Plan. The next code batch is V1 source-contract/parity work; do not switch live reads or write migrated user data before the migration gates above pass.


## 2026-12-13 — Daily Plan migration and counter-source audit

- Repaired the migration dry-run date inventory compile error by collecting all date namespaces inside the mutable `buildSet` builder (code commit `9e2c8c6358644332dd7ec3263dea5154fb0d1622`).
- Exact-head run `49158453022` failed before the repair; the stable Debug-keystore check passed and APK assembly was skipped. Revalidation is pending; do not claim CI success.
- Audited Dhikr counters: current counter keys are global per placement, V1 plan JSON stores completion flags but not partial daily repetitions, and analytics events are bounded. Current/frozen global counts are not valid daily repetition totals.
- The dual-unit achievement helper is provisional and must be corrected. Next gate is a durable date-scoped Daily Plan progress source connected to every counter action route, with legacy historical repetitions unavailable when unsupported.
- Updated `ROADMAP.md`, `TASK_TRACKER.md`, and `docs/rebuild/DAILY_PLAN_V1_SOURCE_CONTRACT_AUDIT_2026-12-13.md`; Issue #126 comment added.
- PR #124 remains Draft/open/unmerged. V1 remains authoritative. No migration writes, live V2 switch, APK, device acceptance or Release occurred.


## Achievement correctness repair — 2026-12-13

- Corrected `summarizeDailyPlanAdhkarAchievement`: completed-card counts now aggregate every owning task and use only that date's persisted `completedDhikrIds` / task completion flags. Duplicate Dhikr IDs across groups no longer depend on the first owner.
- Removed use of current global `progress_<id>` values and frozen copies of those global values as daily repetition totals. Repetition and target totals remain explicitly unavailable until a date-scoped progress ledger is implemented and frozen at closure.
- Updated unit tests for current/historical global-counter contamination and duplicate ownership.
- Fixed the missing `DailyPlanClosureSnapshot` import in the migration instrumentation test. Commit: `dbbe59e557f273e7010e02a65feb00056add6fae`.
- Exact-head verification for the test import was running as of the checkpoint; the later achievement correction/test commits require their own exact-head CI result. No passing run is claimed.


## Verified checkpoint — deterministic migration journal domain model — 2026-12-14 08:07 UTC

- **Status: COMPLETE / VERIFIED (domain state-machine slice only).** Exact-head Actions run [#49238039154](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49238039154) passed on `f057751aa73417bc814a2083198701abdfcd980d` at 08:07:27 UTC.
- Both required jobs passed: stable user-provided Debug signing-certificate verification, and Kotlin/unit tests/Android test-source compilation/Lint/Quran source-package validation.
- The optional Debug APK job was **skipped**. No APK or Release artifact was produced.
- Deterministic journal identity, source-fingerprint validation, PREPARED/STAGED/VERIFIED/COMMITTED/ROLLED_BACK transitions, idempotent staging, exact readback verification, interrupted-stage recovery, pre-commit rollback and malformed/drift/mismatch rejection are covered by domain tests.
- Scope limit: this closes only the platform-neutral domain model and tests. Android durable journal persistence, coordinator integration, actual V2 staged writes/readback, restart recovery against persistent storage, rollback integration and V1 byte-for-byte migration proof remain open.
- No fourth progress store: the journal stores metadata/fingerprints only. A shared write lock must coordinate migration with progress edits and day closure across the existing stores.
- PR #124 remains Draft/open/unmerged; V1 remains authoritative; no migration write, V2 live-read switch, APK, device acceptance or merge occurred.
- **Next bounded task:** implement the Android persistent journal adapter using existing app-private persistence, canonical serialization and SHA-256; prove round-trip, corruption/version fail-closed behavior and deterministic record identity. Do not start live migration until coordinator/readback/recovery tests pass.



## Handover — 2026-12-15 date-ledger integrity

- Current branch: `rebuild/clean-application-2026-12-11`; verified head: `e393eff99f977cf7256265e8f3a22481d5010a2c`; PR #124 remains Draft/open/unmerged.
- CI #3057 passed on that exact head. APK assembly was skipped; no APK/Release output.
- MainActivity Daily Plan Dhikr session entry reads the selected date ledger; session count updates persist via `DailyPlanDhikrProgressStore.apply`. Current achievement reads this ledger; historical achievement reads immutable closure snapshots only.
- Grouped closure scoring deduplicates canonical members, uses each member's target, defaults missing grouped targets to 1 and clamps score units. New JVM regression tests cover missing target, over-target count and overlapping groups; they are not yet validated by CI.
- Next: inspect the new exact-head CI run; if green, close this milestone and proceed to selected-date month calendar projection and completion markers. Keep V1 authoritative; no V2 writes/activation, APK, Release or merge.


## Handover — 2026-12-15 month calendar foundation
- Starting head: `c670704375aac1d5d1192439f4c98b4b24eef4c3`; CI #3058 passed on that exact head and APK assembly was skipped.
- New files: `core-domain/src/main/kotlin/ai/bfb/azkar/domain/dailyplan/DailyPlanMonthCalendar.kt`, `core-domain/src/test/kotlin/ai/bfb/azkar/domain/dailyplan/DailyPlanMonthCalendarTest.kt`, and `docs/rebuild/DAILY_PLAN_MONTH_CALENDAR_CONTRACT_2026-12-15.md`.
- The domain contract separates today's live ledger, immutable historical closure/unavailable, and future planned-only data. Hijri labels use Java Hijrah chronology with a bounded display offset.
- Current new batch is authored but not verified; run exact-head CI before closing it.
- Next: Android month data adapter, with historical missing closure unavailable, today's live date ledgers only, and future rules projection only. Then boundary/source tests. Keep V1 authoritative; no migration writes, V2 activation, APK, Release or merge.


## Handover — 2026-12-15 calendar source adapter
- Foundation commit `c9bbb216de5de923a542c8e8cb3a9d3f1d6fb557` passed exact-head CI #3058 ([49544908994](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49544908994)); APK assembly was skipped.
- Current batch adds `androidApp/src/main/java/ai/bfb/azkar/data/dailyplan/DailyPlanMonthCalendarDataSource.kt` and refines core marker naming to `recordedItemCount`.
- Historical dates read closure snapshots only; missing archive is unavailable. Today and future plan counts use explicit provider interfaces that must be implemented from V1 stores. No V2 rule or staging reads are allowed.
- This batch is authored but not yet CI-verified. Next: inspect exact-head CI; if green, implement concrete V1 providers and adapter source-boundary tests. Keep V1 authoritative; no UI integration, migration writes, V2 activation, APK, Release or merge.


## Handover addendum — calendar adapter source tests
- Added `androidApp/src/androidTest/java/ai/bfb/azkar/data/dailyplan/DailyPlanMonthCalendarDataSourceTest.kt`.
- The test verifies historical closure precedence, missing archive unavailable state, exactly one live-today provider call, future-only provider calls, and fail-closed preservation of corrupt closure bytes.
- Exact-head CI is pending. Concrete V1 providers remain the next implementation task; no V2 reads or UI wiring.


## Handover — 2026-12-15 concrete V1 calendar providers
- Starting head `75380e4d9e4cb49814b10c1c94786fc8a3ab2690` passed exact-head CI #3061 ([49548801007](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49548801007)); APK job skipped.
- New source: `androidApp/src/main/java/ai/bfb/azkar/DailyPlanV1CalendarProviders.kt`.
- Live provider reads today's V1 tasks, date-scoped Dhikr ledger, Quran progress and prayer accountability, and reuses `DailyPlanClosureCoordinator.createSnapshot` without writing a closure.
- Future provider reads persisted tasks and generates default adhkar without saving. It projects legacy Quran recurrence only for tomorrow; farther future Quran recurrence is deliberately not guessed.
- This batch awaits exact-head CI and dedicated provider instrumentation tests. Next: test provider scoring/count parity and read-only behavior; then build selected-date detail model. Do not wire UI, activate V2, build APK, or merge.


## Handover — 2026-12-15 month calendar dashboard
- Exact-head CI passed for provider implementation `b8d83d73b73c4787d14638998dd49151796fc23b` ([49553884307](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49553884307)); APK job skipped.
- Added `DailyPlanMonthCalendarDialog` to `DailyPlanDashboardScreen`: month navigation, selectable dates, and separate display for historical closure, unavailable history, live today, and future planned counts.
- Fixed future count semantics (unique Dhikr members + non-Dhikr tasks; no synthetic six prayer entries) and added Android tests.
- Today's provider merges active session Dhikr progress over persisted counts for the matching operational date.
- Current head `fc24d500981809de35585928b390d4c1dd6a926d`; CI #3065 run `49564849951` pending. Next: inspect exact-head logs/results, repair only real failures, then run device acceptance and the full create/progress/closure/calendar refresh cycle. Do not produce APK, merge, activate V2 or change version/build without approval.

## Handover — 2026-12-15 Quran reader redesign audit
- Branch: `rebuild/clean-application-2026-12-11`; documentation commit `ef6acc9a6d0476af4aba17f05003cdb94498aa62` added `docs/rebuild/QURAN_READER_REDESIGN_SPEC_2026-12-15.md`.
- Reference inspected: Madar Software's [Mushaf al-Madinah Play listing](https://play.google.com/store/apps/details?id=com.madarsoft.quran). It describes Madinah Mushaf pages, offline reading/recitation, long-press tafsir (al-Muyassar, al-Sa'di, Ibn Kathir, al-Qurtubi, al-Tabari), text/background customization, bookmarks, portrait/landscape, and full Mushaf/list views.
- Source audit: `QuranReaderScreen.kt` has page image rendering, page arrows and manual focus mode; inspected pointer-input path only toggles controls on tap, not horizontal page turns. `MainActivity.kt` suppresses bottom navigation only while immersive mode is active. Current share renderer has one-ayah templates including 1080x1920 Story; multi-ayah export and full customization/save flow are not yet verified.
- Figma file was created but design authoring hit the Figma MCP Starter-plan rate limit. Do not call the Figma design complete; next design task is actual editable phone/tablet screens.
- Next: finish Figma screens, then implement immersive default, gestures, verified tafsir/word packages, and multi-ayah Story export. Keep PR #124 draft/unmerged, V1/V2 gates unchanged, and do not produce APK until exact-head CI/device gates and user approval.


## 2026-12-15 — دمج الإطار الزخرفي في قارئ المصحف

- أُضيف `QuranOrnamentalFrame.kt` كطبقة Compose مستقلة ترسم الإطار والزخارف هندسيًا، دون تعديل صورة صفحة المصحف أو نصها.
- دُمجت الطبقة حول صفحات المدينة المثبتة مع إزاحة مساحة الصفحة للداخل لحماية النص من التغطية.
- أُضيفت أربعة طرز (أندلسي، عثماني، مملوكي، مشربية) وخمس لوحات ألوان (زمردي/ذهبي، ذهبي، فيروزي، أزرق ملكي، عنابي).
- أُضيف التحكم في إظهار الإطار، والسُمك، وكثافة الزخارف، مع معاينة مؤقتة وتطبيق/إلغاء وحفظ محلي للإعدادات.
- ملفات التنفيذ: `androidApp/src/main/java/ai/bfb/azkar/QuranOrnamentalFrame.kt` و`QuranReaderScreen.kt`.
- commit التنفيذ: `046b2c81dfbc24bbc7e11030de0f0a6afd8c4602`.
- الحالة: الدمج البرمجي الأولي تم؛ التحقق الدقيق على CI وفحص العرض على الجهاز لم يكتمل بعد. لا APK ولا دمج PR ولا تغيير لـ`main` في هذه الدفعة.


## 2026-12-15 — استكمال زخارف أرقام الآيات والتحكم في الشفافية

- أُضيفت ميدالية زخرفية لرقم الآية في عرض بطاقات الآيات النصي، باستخدام نفس طراز الإطار ولوحة ألوانه وشفافيته.
- أُضيف تحكم الشفافية من 20% إلى 100% وحفظه محليًا مع بقية إعدادات الإطار.
- أرقام الآيات داخل صفحات مصحف المدينة المصوّرة تظل جزءًا من الصفحة الأصلية المعتمدة؛ لم نغطّها أو نعدّلها أو نولّد بديلًا لها.
- فحوص المصدر البنيوية أكدت وجود ربط الإطار، إعدادات الحفظ، معاينة التطبيق/الإلغاء، وميدالية الآية. لم يتوفر تشغيل CI أو بناء Android في هذه الجلسة؛ قبول العرض على الجهاز ما زال مطلوبًا.
- آخر كود قارئ: `5f2f66518aac8fdb3aac6925687b1911f0782194`؛ ملف الرسم: `18a2be6455b3758d6ab70146328be948523bf2c2`.
- لا APK، لا دمج PR، ولا تعديل لـ`main`.


## 2026-12-15 — إغلاق دفعة إصلاحات واجهة قارئ المصحف

- الوضع الافتراضي عند فتح القارئ أصبح وضع القراءة المركّزة، وتُرسل حالة immersive إلى التطبيق لإخفاء شريط التنقل السفلي الخاص بالتطبيق أثناء القراءة.
- اختُصر الرأس إلى شريط أدوات صغير يعرض رقم الصفحة، مع السابق/التالي وقائمة أدوات. يمكن إخفاء الشريط وإظهاره بالنقر على المساحة الفارغة في صفحة المصحف.
- مساحة صفحة المصحف أصبحت تأخذ المساحة المتبقية من الشاشة؛ أزيل الحشو السفلي القديم 112dp الذي كان يترك فراغًا كبيرًا ويحجز مساحة شريط التنقل رغم إخفائه.
- تقليب الصفحات موصول بواجهة QVP الأصلية عبر `onSwipe`. توثيق QVP 0.11.0 يحدد الإشارة +1 للصفحة التالية في ترتيب المصحف و-1 للسابقة؛ المحرك يحدد اتجاه السحب الفيزيائي بنفسه. أضيفت أيضًا أزرار السابق/التالي كبديل.
- أضيفت واجهة مظهر القراءة للتحكم في حجم الخط وتباعد السطور وحفظهما محليًا. هذه الخيارات تخص عرض الآيات النصي ولوحة الدراسة؛ صفحة المدينة المصوّرة تحتفظ بخطها وأبعادها الأصلية.
- ألوان الكلمات الصعبة أصبحت قابلة للفتح حتى قبل تثبيت حزمة المعاني، مع توضيح أن التمييز الفعلي يحتاج حزمة موثقة. التفسير والتلاوة يعرضان حالة عدم التثبيت صراحة ولا يعرضان محتوى مختلقًا.
- رُبطت زخارف الإطار وميداليات أرقام الآيات بلون الإطار وشفافيته.
- فحوص المصدر البنيوية لهذه الدفعة: موجودة (callbacks السحب/النقر، أزرار الصفحة، إخفاء الشريط، تفضيلات الخط، وقائمة الأدوات). فحص CI على أحدث رأس بعد الدفعة لم يُحسم بعد.
- ما زال مطلوبًا قبل إغلاق العيوب بالكامل: توفير حزمة معاني كلمات عربية موثقة ومرخصة، حزم تفسير وتلاوة ذات حقوق توزيع مثبتة، ثم اختبار فعلي على الهاتف والتابلت للتحقق من المساحات والسحب في الاتجاهين.
- لا APK في هذه الدفعة، ولا دمج PR، ولا تعديل لـ`main`.


## Handover — V2 Prayer numeric progress and next architecture boundary (2026-12-17)

- Numeric progress for typed Prayer goals is now date-scoped in `DailyPlanDateProgressStore`: `completedUnits` is bounded by target, completion is derived from the target, and writes are blocked after date closure. The progress JSON schema is 4; schema 2/3 decode paths remain available.
- `DailyPlanDashboardV2Preview` shows a rakaat stepper for `PrayerPlanGoal` items. The preview remains opt-in and is not the production dashboard.
- A nullable cross-module smart-cast compile issue was fixed in commit `cf49af5` by storing `item.prayerGoal` in a local variable.
- CI: [50048848482](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50048848482) is testing `cf49af5`; signing check passed, Kotlin/tests/lint was still running at handover. [50048913944](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50048913944) is queued for the current PR head `63c275c`.
- Important architecture finding: `DailyPlanAchievementRepository.aggregateCurrent` and `DailyPlanClosureCoordinator` are V1-only. They consume legacy tasks, counters, legacy Quran progress and prayer accountability; they do not snapshot V2 projected placements or `DailyPlanDateProgressStore`. Do not reuse them for V2.
- Next implementation: V2 date read model (Open/Closed/LegacyFallback), V2 atomic immutable closure snapshot covering projected items + task/member/numeric progress + projected Quran page visits, then V2 Achievement aggregation and the separate View/Achievement destinations. Preserve the existing schema-3 V1 archive and legacy behavior.
- PR #124 remains Draft/unmerged; `main` unchanged. No APK, migration, or production activation.



## Handover — V1→V2 bridge audit correction (2026-12-17)

- Confirmed an existing partial V1→V2 bridge in the active branch. Components: `LegacyDailyPlanTaskMapper`, `DailyPlanMigrationDryRun`, `DailyPlanMigrationJournalStore`, `DailyPlanMigrationCoordinator`, `DailyPlanVerifiedMigrationReader`, staged methods in `DailyPlanRuleStore` and `DailyPlanDateProgressStore`.
- Coordinator performs per-date staging and readback fingerprint verification while retaining V1 source values. The verified reader requires the live V1 source fingerprint and verified journal/staged fingerprint to match. Instrumentation tests cover V1 unchanged, verified projection readback, and fallback when no verified journal exists.
- `DailyPlanDashboardScreen` constructs the reader but calls it only when the explicit V2 preview toggle is enabled. The ordinary dashboard remains V1-authoritative; this is not a production migration/cutover.
- Gaps: prayer-day records explicitly fall back to V1; closure snapshots are not migrated into a V2 immutable archive; Achievement/history is not yet V2-native; no production read-path activation or full device acceptance.
- Continue the existing bridge; do not recreate it. Preserve the V1 source and closed history until parity, recovery, and acceptance gates pass.

## 2026-12-17 — Prayer migration handover
Continue the existing migration bridge; do not rebuild it. The new `docs/daily-plan/V1_V2_PRAYER_MIGRATION_PROTOCOL.md` locks the next implementation slice: add a migration-scoped store for the full typed `PrayerAccountabilityDay`, include all prayer/night fields in the staged fingerprint, verify full readback, and carry the typed day independently through the V2 read model. Keep `LegacyFallback` for every prayer date until the staged record is complete and verified. Preserve backward compatibility for no-prayer migration journal fingerprints. Never write V1 or flatten prayer accountability into generic tasks. After prayer staging, proceed to the independent V2 immutable closure archive and V2 Achievement. No production cutover, merge, or APK without gates/approval.

## Handover — typed prayer migration staging integration (2026-12-17)
- Continue from PR #124 branch `rebuild/clean-application-2026-12-11`; do not rebuild the migration bridge.
- Added `DailyPlanPrayerMigrationStageStore` and top-level `PrayerAccountabilityCanonical` serializer. Store is migrationId/date scoped and keeps the typed day independent of V1 and generic V2 progress.
- `DailyPlanLegacyDatePayload` now includes nullable `prayerDay`, populated only when the V1 `day_<date>` key exists. Dry-run errors still fail closed.
- `DailyPlanStagedProgressSnapshot` carries nullable typed prayer data. `DailyPlanStagedFingerprint` adds canonical prayer serialization only when present, preserving the previous bytes for dates without prayer data.
- Coordinator stages the prayer day, reads it back, compares every typed field canonically before journal VERIFIED, and rolls back only the current migration's prayer key when source is unchanged.
- Verified reader requires staged prayer data to match the current V1 day and journal fingerprint; otherwise it returns LegacyFallback. The Open V2 progress read model carries the typed day separately.
- Added instrumentation test coverage for all five prayers, missed reason/makeup, rawatib, nawafil, adhan response/dua, first jamaah, post-prayer adhkar, night counts, reader projection, tamper rejection, and unchanged V1 source.
- **Not yet verified:** exact-head CI and physical device instrumentation. Keep V1 authoritative and keep closed-date prayer snapshots on existing V1 history path. Next after CI/device acceptance: separate V2 immutable closure archive, then V2 Achievement. No APK, merge, or cutover.

## 2026-12-17 — V2 closure/achievement handover
Continue from branch `work/v2-closure-archive-audit-2026-12-17`. The live V2 typed prayer ledger, V2 closure coordinator, immutable archive composition, V2 Achievement aggregator, and V2 closed-date projection resolution have been added. Archive integrity uses SHA-256; closure composition is serialized by `DailyPlanMutationLock`. Instrumentation coverage has been added, but exact-head CI and expanded concurrency/corruption/timezone/V1 regression tests are still required. Do not merge, build an APK, change package/signing, or enable production V2 until verification and device acceptance pass.

### Latest closure scoring note
Use `projectionId` as the date-progress key when scoring each projected item; the V2 preview and Quran reader persist progress under that identity. The closure scorer now handles Adhkar member checkmarks, Quran visited pages, typed default prayer records, and custom numeric prayer goals. MISSED/NOT_YET Fard outcomes must remain incomplete. Tests cover the close/write race, V1/V2 archive isolation, changed retries, and live/closed Achievement. Continue with exact-head CI, remaining recovery/timezone regression coverage, and device acceptance; keep V1 authoritative.

### V2 closed-day display bridge
The selected-date resolver returns `ClosedV2` before V1 migration fallback. Dashboard source and presentation adapters preserve the exact V2 snapshot, and the opt-in preview renders the frozen V2 score read-only. Keep this preview-only; do not enable production V2 or merge before the remaining CI and device gates.


## 2026-12-17 — V2 closure data-layer handover update

Continue from work/v2-closure-archive-audit-2026-12-17, current head c3e90b28c84d311417033a2bd5b2c2fad997aba4, PR #128 Draft/open. The V2 closure/achievement data layer is present: DailyPlanV2PrayerProgressStore, DailyPlanV2ClosureCoordinator, DailyPlanV2ClosureArchiveStore, DailyPlanV2AchievementRepository, and the ClosedV2 resolution/presentation path. The shared mutation lock spans projection + progress reads + archive persistence; V2 archive digest/readback is validated. Expanded tests cover close/write concurrency, V1/V2 archive conflict, typed prayer fields/scoring, digest/corrupt marker, retries, Achievement and post-close write rejection.

CI #50067735268 passed on 824291c (stable signing certificate, Quran package, Kotlin/unit tests, Android test compilation, lint; APK skipped). Exact-head CI #50070665013 for current head c3e90b2 is pending. Do not report current-head success until it completes.

Next: close exact-head CI; then run device acceptance for date switching, progress, closure, reopening/history and timezone boundaries. Separately finish the user-facing Create/View/Achievement destinations, prayer reminder runtime scheduling, and V1→V2 historical migration parity/recovery. Keep V1 authoritative; no APK, merge or production V2 activation without gates and explicit approval.

## 2026-12-18 — V2 Dhikr management center handover
Continue from `feature/v2-adhkar-management-center-2026-12-18` at `2ba6d5610e1aad04c48b403135b328d28ad95f65`, targeting `rebuild/clean-application-2026-12-11`. PR #138 is Draft/open. The unified hub is wired from Settings and the side curtain. Its routes include daily adhkar personal management, the V11 content workspace and advanced membership matrix, Hijri occasions, conditional ijtihadi rules, and group/counter settings. The matrix supports parent/subgroup creation/rename, independent membership, group/per-group dhikr drag order, move (preserve placement ID), and copy (new ID + active count snapshot). Group order is optional/backward-compatible in schema v1 and included in staged revisions and review fingerprints. The importer accepts optional source timing notes and explicit structured occasion triggers; personal edits remain device-local.
 
**Source limitation verified:** the current V11 JSON asset contains no `whenToSay`/`occasionTriggers` fields. Do not fabricate occasion-to-dhikr links. The occasions screen displays calendar events; linked adhkar appear only when explicit source metadata is supplied.
 
Exact-head CI must pass Kotlin/unit tests, Android test compilation, lint and stable signing verification before merge. No APK has been built. After CI, inspect any failure, then merge and build a debug APK for device acceptance.


## Handover — CI verification trigger repair (2026-12-19)
- PR #140: https://github.com/Mohammedazizhedia/Azkar/pull/140
- Branch: `fix/ci-run-verification-on-every-push-2026-12-19`; head `69ba4e3ae146ffa57bbcf857b7f11c0569badaf7` at PR creation.
- Removed the `[build]` message condition from the `verify` job. Ordinary pushes should now run verification; APK job remains independently gated.
- Exact-head PR workflow result must be checked before merge. No APK, merge, signing change or package/version change is claimed.


## 2026-12-19 — Quran vector assets integrated
- Added original editable SVG rosette/divider sources and matching native Android VectorDrawable resources.
- Integrated the rosette identity mark and ornamental divider into the Quran Download Center Compose header.
- Exact-head CI passed on the source PR head (run 50451044042); this integration branch still requires its own exact-head verification after rebasing onto the current main.
- Figma file `https://www.figma.com/design/AXqKfvlWpRXpF1qR7S1vq7` exists but remains blank because the connected Starter monthly MCP call limit blocked design-layer import. No editable Figma handoff is claimed.


## 2026-12-19 — External Quran source collection
- Added a repository-hosted GitHub Actions collector for Quranpedia tafsir/meanings dumps and MP3Quran API v4 catalogues; source files are retained as a ZIP artifact, not committed into the app or treated as installed packages.
- Collector run 50451944077 completed successfully and uploaded artifact `Azkar-V2-External-Sources` (22,585,128 bytes; expires 2027-01-18). The artifact still requires content/license/coverage inspection before any offline package integration.
- Audio files are intentionally excluded; full private offline reciter-library installation remains open.


## 2026-12-19 — Quranpedia source audit and collector correction
- Inspected the actual downloaded GZIP/JSON payloads and Quranpedia license, not just the download URLs.
- Al-Sa'di (#3) and Al-Tabari (#4) each contain 6,236 unique ayah records; Ibn Kathir (#136) contains 6,057, so it is not yet a complete full-Quran edition.
- The meanings dump contains 4,799 ayah records and four distinct source books (20,244 word-meaning entries total). It has no canonical QVP word offset/index; do not use fuzzy matching to color the Mushaf.
- Quranpedia dump version is 2026-12-12; license version is 2026-12-16. Redistribution of dumps requires Quranpedia attribution and version information.
- Found and fixed a collector bug that treated the MP3Quran OpenAPI document as an invalid catalogue because it lacks a `data` field. Exact-head rerun is required to verify the corrected artifact.
- No offline tafsir/meanings package is installed in the app by this source-collection step.


## 2026-12-20 — User-confirmed Build 13 visual acceptance clarification (OPEN)

The user clarified that the next Build 13 APK must carry the complete Mushaf design, not only the Emerald background. Treat this as a hard acceptance gate:
1. Focus mode is landscape/full-screen for the Mushaf; reduce header/footer height so the page occupies the screen. Keep Surah/Juz labels and page number compact and readable.
2. When the user selects an ornamental frame, that exact frame must be visible in focus mode immediately. Do not leave the frame hidden after selection.
3. Frame surrounds the page and page-number medallion/area together. On pinch zoom, page and frame scale together and ornament details become visible without clipping or obscuring Quran text.
4. Persist frame selection and style controls (color/opacity/thickness) and verify after reopening.
5. Difficult-word colors apply to glyphs, not rectangles/bands; selected ayahs have a distinct state.
6. Verify selection, copy/text, image/text sharing and download recovery while preserving selected ayahs.
7. Daily Plan save/readback/date navigation/progress must pass persistence tests.

Do not mark this accepted from source inspection or CI alone. Required evidence: exact-head CI, emulator touch/zoom captures, and physical tablet/phone visual acceptance. This clarification is recorded as OPEN; it does not assert implementation is complete.


## 2026-12-20 — Build 13 emulator Kotlin runtime packaging repair

- Failed exact-head run: 50666160805; Kotlin/unit compilation, Android test compilation and lint passed, but emulator instrumentation failed at runner startup with repeated `NoClassDefFoundError` for `kotlin.collections.MapsKt` / `CollectionsKt`.
- Root cause class: debug target APK runtime classpath after R8 shrinking; this is distinct from emulator boot/ANR. Existing Kotlin keep rules did not prevent the missing runtime classes in the installed target APK.
- Repair: disable minification for the debug build type used by instrumentation. Release build configuration and signing setup are unchanged. Re-run exact-head verification and APK build before claiming success.


## 2026-12-21 — Adhkar shelf Back-navigation handoff

User clarified the affected route is the Adhkar shelf opened from the home screen. A focused source patch adds an explicit system Back handler so Back traverses the shelf levels and returns plan/prayer sessions to their originating screen. Branch: `fix/adhkar-shelf-system-back-2026-12-21`. Pending PR review/merge. No tests, emulator, APK or device validation were performed; runtime behavior remains unverified until user checks a future build.


## 2026-12-21 — Mushaf blank-page repair handover (Build 18)
- Root cause: the QVP native page host `Box` in `QuranReaderScreen.kt` was a `Row` child with `fillMaxHeight()` only. It had no width constraint or weight, so it could measure at zero width. Upstream `QvpPageView.relayout()` returns without a layout when width or height is zero; the page then appears blank.
- Fix: use `weight(1f)` for normal reading and `weight(0.36f)` beside the 64% study pane. Existing source file only; no new source files or alternate page renderer.
- PR #213 merged to main: `633e267f88a0bfe818419a4ac3ce6308e36906ae`.
- Build 18 APK-only run: `50848695285`, currently in progress at handover time. No emulator/tests run. User must confirm physical-device rendering; do not claim runtime acceptance before that.


## 2026-12-22 — Quran reader and Daily Plan V2 follow-up (PR #231)

- Opened draft PR #231 from `fix/quran-reader-dailyplan-v2-2026-12-22` against `main`.
- Text sharing now emits the exact canonical ayah text with `﴿ ﴾`, followed by a separate `[surah • ayah]` reference; single- and multi-ayah image cards use the same presentation.
- Added a sequential `الآية التالية` action, direct play/reciter actions from the ayah long-press menu, surah search/current-surah highlighting, and Juz-row expansion with two Hizb entries plus a separate open-Juz action.
- Daily Plan V2 now uses the existing 114-name surah list when the Quran text package is not installed. Existing Juz/Hizb and time controls were reused, not rewritten.
- No V1 runtime was restored. PR #231 was merged to `main` as `78cf03361bb024bf9830bc5483194d9c168df30d`. The first Build 19 workflow (`50925166702`) exposed a compile error that was fixed on `main`; the corrected Build 19 workflow (`50925649992`) succeeded and verified package/version/signature. The 2026-12-22 reader batch is a later update with its own build run tracked below. No tests, emulator, or device validation were run.

- Follow-up in the same draft PR: made the V2 Quran-target editor vertically scrollable so the time picker remains reachable, and made the whole surah/Juz/Hizb selector field open its list (not only the small trailing button). Target-kind changes now close stale menus.

## Handover — 2026-12-22 Quran reader batch

Source commit containing this batch: `2582d79ea1b72ba0ab362bbbbeb182d12df0dcc3` (subsequent documentation commits may advance `main`).

### Completed in source
- In-reader media player controls: play/pause, stop, seek, volume, reciter choice; reciter/riwayah search and search in offline recitation downloads.
- Long-press menu includes listening, note, tafsir/meanings/translation study, text share, image share, and export to Azkar.
- Text and image share options can attach available translation, installed tafsir, and available word meanings with source/licence attribution. Share-card Quran text is centered.
- Enabled existing frame preferences and added 3D page/navigation cards with a persisted master toggle; added a top Hizb dropdown and improved the expandable nested Hizb cards under each Juz, while retaining Juz and Surah navigation.
- Updated Quranpedia package size/SHA pins and package version, and separated the base-dump and Ibn Kathir fallback-dump validation versions, using `quran-content/tafsir-catalog.json` verified through 2026-12-21.

### Pending acceptance
- Exact-head Build 19 workflow `50984958956` is in progress; prior compile run `50984572797` found malformed translation-tab syntax, corrected in commit `2582d79e`. APK package/signature verification and artifact upload are pending.
- Device review of player placement/controls, 3D card density and settings, long-press flow, text/image shares, and Juz/Hizb navigation.
- Install, verify, read back, and airplane-mode check each tafsir edition (Muyassar, Baghawi, Saadi, Tabari, Ibn Kathir). The checksum metadata has been refreshed in source, but a successful device install has not yet been confirmed.
- No emulator and no test suite were run for this batch.

### Build 19 result — 2026-12-22
- Exact source commit built: `2582d79ea1b72ba0ab362bbbbeb182d12df0dcc3`.
- GitHub Actions run `50984958956` completed its APK assembly, package/version/signature verification, and artifact upload steps successfully: https://github.com/Mohammedazizhedia/Azkar/actions/runs/50984958956
- Artifact: `azkar-build19-debug-apk` (artifact `17515463803`).
- APK: `Azkar_v0.3.0-dev_build19_debug.apk`; application ID `ai.bfb.azkar.debug`; version `0.3.0-dev`; build `19`.
- APK SHA-256: `aea9977548f4fd90d71c077c40d14f509101dfaa6af80113c13153aa6b29eefe`.
- Stable signing certificate SHA-256 unchanged: `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`.
- No tests and no emulator were run. Real-device behavior and tafsir download/install/readback remain user acceptance items.


## Handover — 2026-12-22 Quran share + 3D depth follow-up

Continue directly from `main`; do not branch or create replacement files for this work.

- Multi-ayah text share now opens the existing options dialog and supports translation, local tafsir, and available word meanings per ayah. Tafsir must be installed and available for every selected ayah when that option is enabled; otherwise the user receives a specific error and can retry without losing selection.
- Single-ayah text share clears stale multi-selection state before opening the same dialog. Image share continues to use the existing template picker, preview, save/share renderer and attribution options.
- 3D depth is stored in `quran_3d_depth` (0.5–1.8, default 1.0), edited in the existing Mushaf appearance dialog, and applied to page/text/Surah cards, Juz/Hizb navigation cards, and the media-player card. Existing master and per-card toggles remain in place.
- Source commits: `3d6ef51c06cc939c74f46a500f6810e63a06994b`, `480134eabb57340ee1dbe863dcc5b04e1fb3637a`, `f3625f31c8220a967edb2a6af527866b4233b558`.
- No compile, tests, emulator, device validation, or APK build was run. Keep the roadmap acceptance items open until practical verification. Next: inspect the rest of the open V2 issues on `main`, finish source repairs in existing files, and update these same docs. Do not build an APK unless explicitly requested.

- Follow-up commit `a3eddb5b6b7d1469c7b84304aa5715178941b044` performs multi-ayah tafsir lookups in one IO-context association step before the synchronous payload map. This avoids placing a suspending context switch inside a regular collection transform.


### Build workflow guard — 2026-12-22
- Automatic push run: `50990918887` (`Build 19 APK (no tests)`), head `a3eddb5b6b7d1469c7b84304aa5715178941b044`. Last observed status: `in_progress`, Android SDK setup; APK assembly pending. This was triggered by the source push, not by a manual build request. The connected GitHub actions do not expose cancellation; if still active, cancel it from the Actions run page before assembly. No artifact is confirmed.


## Handover — mainline continuation and build guard (2026-12-22)

- Continue on main; do not create a side branch or duplicate source files for the current repair batch.
- The system Back handler for the Adhkar shelf is already present in current MainActivity.kt. It handles subgroup/list traversal and returns active Daily Plan V2/Prayer sessions to their owner.
- Quran multi-ayah text share uses the single-ayah attachment options (translation, installed local tafsir, available word meanings with attribution). Image sharing uses the existing template selector, preview, and renderer. Do not rebuild these flows in parallel.
- The 3D depth multiplier is persisted in quran_3d_depth and currently scales card elevation in the reader/navigation/player surfaces. Source-level completion is not equivalent to visual acceptance.
- Workflow guard commit: 8c203d6b81ddf50c4ea8e4d39df9c2ac8b73bf3e. The Build 19 workflow now runs only on explicit manual dispatch or commit message marker [build-apk]. Normal Android source pushes should not build an APK.
- Incident: run 50990918887 was automatically triggered by commit a3eddb5b6b7d1469c7b84304aa5715178941b044, completed successfully, and uploaded artifact 17518489606. This was unintended and is recorded for transparency; do not offer or treat that APK as accepted.
- No tests/emulator/device validation were run. Next work: continue source repair of the open V2 Create/View/progress/calendar items and the Quran share/player/3D acceptance list, using existing files and the main branch only. No APK unless explicitly requested.


- Workflow-guard verification: push run 50992952187 for guard commit 8c203d6b81ddf50c4ea8e4d39df9c2ac8b73bf3e completed with conclusion `skipped`; no APK job ran from the guard change. The separate Android Verification and Release Candidate workflow was also skipped for that commit.


## Handover — Quran persistent media player and 3D follow-up (2026-12-22)

Continue from `main`; no new branch or duplicate files were created.
- Existing Quran player is now shown by default when the verified Quran text package is loaded. It occupies the strip below the reading content and above the page footer in both reader layouts.
- The text-reader ayah list uses `weight(1f)` so the player remains visible instead of being pushed below a full-height list.
- The player retains play/pause, stop, seek/progress, volume slider and +/- controls, searchable reciter/riwayah picker, and offline-surah library. Selecting an ayah still sets the playback target; play without a manually selected ayah starts from the first displayed ayah.
- Existing 3D settings now add a subtle perspective layer to the existing page/text/navigation/footer/player cards in addition to the persisted depth/elevation multiplier.
- Audio-focus loss now updates the Compose playback state; MediaPlayer listeners are detached before release.
- Commits: `20d3aa116220b659738cfda9c8cc8a3cc1177e6e`, `90e540f14746117d35e792512823dff82da1087f`, `17a8640473d8006115eb162644392eca040da536`.
- Verification: push run `50996340271` and APK-only run `50996340126` both skipped; no APK, compile, tests, emulator, or device validation was performed. Keep device acceptance open. Do not build unless explicitly requested.


## Handover — Daily Plan V2 Quran authoring repair (2026-12-22)

Continue on `main` only. Existing files were repaired; no new branch or source file was created.
- `DailyPlanQuranRuleEditorDialog.kt`: Surah/Juz/Hizb selection is now rendered inline inside the same AlertDialog rather than a nested DropdownMenu popup. Surah list searches Arabic names and numbers. Missing map entries display a safe fallback label; no strict key-set check or `getValue` crash remains.
- The read-only selector uses one trailing button to expand/collapse; changing target kind clears the old search query.
- `MainActivity.kt`: opening a Quran plan task now loads/decodes the offline Quran package and resolves the target page range inside `withContext(Dispatchers.IO)`. A state guard prevents duplicate resolution taps. UI navigation and session state are updated only after the IO result returns.
- Commits: `026d17acf1a7fc8108cc3c67af46ed179c11e12c`, `044fd7d03bf8c60f1491734af06b893e2b21240e`, `309fd9d1c79aa5b12b7084ece3e1904343dffab3`, `377dae2c79fb7d35e6aa9b6273ff22b2be95d1ac`.
- No build, tests, emulator, or device validation. Verify authoring/save/open/return for one-time and recurring Surah/Juz/Hizb/page tasks after a user-authorized build; do not claim the crash is device-confirmed fixed yet.


## 2026-12-22 — Daily Plan V2 Quran authoring handoff
- Mainline commit: `9941c143b4196387b6d468423a59d72c59f360a6`.
- The existing `DailyPlanQuranRuleEditorDialog` and `DailyPlanQuranRuleRepository` already support one-time/non-routine entries and recurring rules; recurrence choices include daily, weekly weekdays, monthly day sets, and yearly. The existing time field is optional and persisted as `HH:mm`.
- Follow-up fix: explicit trailing action opens the existing `TimePickerDialog`; the inline target selector's Compose `padding` import is present.
- Do not recreate these flows. Remaining acceptance is compile/CI plus actual device verification of create/save/readback/projection/time/Quran open-return. No APK, tests, emulator, or device verification performed for this pass.


## 2026-12-22 — Quran plan single-entry cleanup and APK request

- Removed the duplicate standalone Quran-wird scheduling editor from Quran settings. Quran surah/juz/hizb/page-range authoring, one-time entries, recurring rules (daily/weekly/monthly/yearly), and optional time now belong to the Daily Plan V2 authoring flow only.
- Preserved existing Quran reading preferences, the auto-complete-on-reader setting, saved settings storage, and historical data; no saved daily-plan rules or progress were deleted.
- Renamed the home entry label from “خطة الورد اليومية” to “الخطة اليومية”; it remains the entry point and summary for Daily Plan V2, not a second scheduling engine.
- Existing V2 authoring controls remain in the plan setup workspace: separate routine/non-routine buttons, Surah/Juz/Hizb/page range selectors, search by Surah name/number, explicit time picker, recurrence selectors, and the existing V2 repositories for one-time/routine persistence.
- Source change: `60567f9e4a770534b1049b0de1286775170bb95a`.
- APK build is explicitly requested; run the gated APK-only workflow after the final source/doc commit. No tests or emulator are requested. Device-level save/readback and open/return acceptance remains pending until the APK is installed and exercised.


## 2026-12-22 — Quran reader stability and Daily Plan V2 authoring follow-up

- Removed the duplicate Quran media-player instance rendered inside the page-content overlay. The reader now keeps the single media-player placement below the reading content, preventing the player from being drawn over the page at the top.
- Strengthened the Surah-name control inside its dedicated 3D card so the title is centered and fully contained in the card hit area.
- Daily Plan V2 / Create / Quran now lists the Quran items already added for the selected date directly beneath the creation actions. The list has an explicit show/hide toggle and expands after a successful save.
- The previously removed standalone `QuranWirdScheduleEditor.kt` remains absent; Quran scheduling remains owned by the V2 authoring flow. The exact remaining UI element the user identifies as the duplicate daily-wird plan still requires pinpointing before deleting any live plan entry or home navigation.
- Source commits: `73f481453815e6d111ac9d06d879224e9770480c`, `cd05ff64cccfb28621ee3b6067ded5b88025efb8`, `f830c2a0b02b0f58e0d358de3072d57cdfbea2b6`.
- No APK built in this follow-up. Runtime/device acceptance remains pending; do not mark the Quran page fix as device-verified.


## 2026-12-22 — Quran reader layout stabilization

- Reworked the reader container so the page/text reader occupies the flexible upper region and the media player is a separate bottom row below it. The player no longer belongs to either temporary text fallback or image-page branch, avoiding the transient top placement and layout branch switch that hid the reader.
- The Surah selector is now rendered as a 3D card in both the fallback/text reader header and the image-page header, with its name inside the card and the full card clickable.
- The Quran creation list and show/hide toggle remain beneath the V2 Quran creation actions.
- The duplicate standalone `QuranWirdScheduleEditor.kt` remains deleted. V2 still uses `QuranWirdTargetResolver` to open the selected Surah/Juz/Hizb/page range at its correct Quran location; this resolver is not a second daily-wird UI and must remain.
- Source commit: `ea38d0da957b27926a986d904b1979e87c45cefb`.
- No APK built for this follow-up. Device acceptance and compile/build verification remain pending.


## Handover — Quran page and media-player resize overlap (2026-12-22)

- Continue from branch fix/quran-player-page-clipping-2026-12-22, based on current main.
- QuranReaderScreen.kt: the image-page viewport that hosts QuranWsPageSurface now uses clipToBounds(), separating the native page's drawing area from the Surah footer below it.
- QuranWsPageSurface.kt: the AndroidView host listens for viewport size changes and requests QVP relayout/redraw so the page and ayah-marker overlay track the available height while the player animates.
- Commits: a9fc7288b4c86c0c7e229e85c4535e07eabed12a and 2e3af8f7a4ed3262fd3a25396b43575eddca8b03.
- No tests, emulator, APK build, or physical-device validation were performed. Keep device visual acceptance open; do not claim runtime confirmation.


## Handover — Surah title 3D plaque placement (2026-12-22)
- Branch: `fix/surah-title-card-inside-mushaf-page-2026-12-22`.
- `QuranReaderScreen.kt`: removed the Surah-name card from the footer row and placed it as a top-centered overlay inside the Mushaf page viewport when the displayed page starts at ayah 1. It uses the existing 3D preference and opens the existing Surah picker. The original page artwork, including Bismillah, is not edited.
- Footer retains Juz/Hizb and page number only.
- No tests, emulator, or APK build were run. Confirm the plaque covers the printed Surah heading cleanly and leaves Bismillah visible on device; vertical offset may need visual adjustment.


## Handover — Three-item Mushaf footer + frame the existing Surah heading (2026-12-22)
- `QuranReaderScreen.kt` now renders the footer's three items together: Juz/Hizb, page number, and Surah name. The Surah item is a clickable 3D tile using the existing Surah-card preference.
- On a Surah-opening page, the in-page overlay no longer draws `سورة ...` text. It is now a transparent, fixed-size 3D plaque intended to frame the heading already present in the QVP page artwork; the existing Bismillah is untouched.
- No source files were added. No tests, emulator, or APK build were run. Device review must confirm that the transparent plaque aligns around the printed heading without obscuring it.


## Handover — QVP-native Surah-name 3D cards (2026-12-22)
- Branch: `fix/qvp-surah-name-3d-anchors-2026-12-22`, based on current main `6e2733ed967b02ad35cf996ff8f779e21b94dff8`.
- `QuranWsPageSurface.kt`: added a separate translucent 3D plaque overlay for every QVP decoration whose kind is `QvpDecorationKind.SURAH_NAME`. Bounds come from the decoration record and are transformed by `QvpPageView.lineMatrix(decoration.line)`; the overlay is invalidated on QVP touch, layout, and zoom activity. The publisher-printed Arabic lettering remains visible; no replacement title is drawn.
- `QuranReaderScreen.kt`: removed the fixed 152×34dp top-center plaque and passed the existing enable/depth preference into the native page surface. The footer retains Juz/Hizb, page number, and Surah name; the Surah tile now shares the neighboring light/gold/raised visual treatment.
- Source commits: `7aa7d7473dd99836fac7d3e0d8c11aaf5fe2193f`, `d3431305b198fa03b730d4ecdc7d82222e108800`, `b8f512e754dc3d35ae4eada16a1d387258201e16`, `55c0f6fb200ed8293f37e26f2b7d1ac81c4a5573`, `66fdceff0703fbbf9e9a4de7de84bd3fd2afb90f`.
- No tests, emulator, APK build, or physical-device review were performed. Device visual acceptance remains open; confirm the plaque does not obscure the printed title and that all source-provided Surah-name decorations are represented.
- This implementation supersedes prior handover notes describing a fixed top-centered plaque.
