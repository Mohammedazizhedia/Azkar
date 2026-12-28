## 2026-12-28 — Expanded Daily Plan groups now support inline counters
- Expanded group rows now show the effective target and achieved count, with direct increment/decrement controls.
- Counter mutations use the same `DailyPlanDhikrProgressStore`, operational date, and per-group progress context as the full Daily Plan card; each mutation refreshes the projection so group progress stays synchronized.
- The full adhkar session action remains available for complete reading/details. No APK build or emulator run.
- Exact-main verification is required before treating this source change as accepted; device checks remain open for persistence, shared-membership behavior, and responsive layout.

## 2026-12-28 — Daily Plan group/save consistency update
- Added per-group expand/collapse state and inline adhkar preview rows in `DailyPlanDashboardV2Preview.kt`; full-group opening remains available.
- Group creation now reads the persisted group back and validates name, canonical membership, direct membership, and source selections before saving daily-plan rules.
- Combined group/rule save is guarded so a failure triggers best-effort rollback of the newly created group.
- Exact-main workflow `52264256006` passed: unit tests, Android test compilation, Kotlin compilation, and lint. No APK build and no emulator run.
- Remaining acceptance is device-level: reopen the plan and confirm rules persist, validate counters/progress and expand/collapse on tablet/phone. Inline preview currently displays text and target; it is not a replacement for the full counter session.

## 2026-12-28 — V13 subgroup visibility root cause and fix
- Root cause of partially missing adhkar inside subgroups: the V13 importer already retained all subgroup IDs/titles in `DhikrPlacement.subgroupIds/subgroupTitlesAr`, but the reader projection copied only the first subgroup into the UI `Dhikr` model. Landing counts, drawer navigation, subgroup filters, and batch subgroup selection also inspected only the primary subgroup.
- Updated the reader projection and all user-facing subgroup navigation/filter/count paths to preserve and use every subgroup membership. A dhikr remains a single placement in its parent collection, while appearing in each source-defined subgroup it belongs to.
- Added regression coverage that every imported canonical record has at least one placement, subgroup ID/title arrays remain aligned, and a known three-subgroup source record keeps all three memberships.
- This is a reader/navigation fix; it does not change V13 source JSON, dhikr text, counts, provenance, or the six-group prayer consolidation.
- Exact-main verification pending. No APK build or emulator run.

## 2026-12-28 — Quran reader readability and difficult-word response
- Implemented a source-level correction in `QuranWsPageSurface`: difficult-word overlays now apply with zero transition duration, and exact QVP word identity plus source text are checked in one page-word pass. This removes the intentional 260 ms color fade and avoids a second full-page key pass; actual device timing still needs user verification.
- Compacted the single-word meaning card: content-width layout, maximum width 360 dp for long meanings, smaller corner radius, and reduced internal spacing/padding. It no longer forces a full-width card; long Arabic meanings wrap within the bounded width.
- These changes are on `main`; no APK build, emulator, or device test was run. Continue the broader accepted Quran work: actual screen-area utilization across the existing three stages, Arabic font size/weight/clarity/contrast, and atomic page transitions. Do not mark the whole Quran readability scope complete until exact-main verification and device review.

## 2026-12-28 — V13 prayer collections consolidated; visibility verification requested
- Consolidated the runtime presentation of the source collections "أذكار الصلاة", "أدعية الصلاة", and "أذكار وأدعية الصلاة" into one parent collection using the existing stable parent ID `group_021`. The original V13 JSON/source catalog remains unchanged for audit; V12 import behavior is unchanged.
- The merged prayer collection contains 24 unique canonical adhkar across six curated subgroups: after-prayer adhkar, supplications for refuge and humility, post-prayer protective surahs, opening supplications, bowing/prostration adhkar, and the supplication between prostrations.
- Runtime V13 totals after consolidation: 439 canonical records, 649 placements, 27 displayed parent groups, and 108 runtime subgroup IDs. The raw source still records 29 groups / 651 memberships; the two duplicate prayer memberships are collapsed only in the runtime view.
- Added unit and Android asset-import assertions for the merged group and exact prayer subgroup coverage. Exact-main verification is requested; no APK or emulator was requested or started.

## 2026-12-28 — V13 APK build request after passing verification
- Exact-main verification passed on `ba979de4e4e60e3e24ee93ccc6db96f2950fa197` (unit tests, Android test compilation, Kotlin compilation, and lint).
- User requested an APK containing the approved V13 adhkar. Triggering the pinned-signing Debug APK build from main; emulator remains disabled.

## 2026-12-28 — V13 importer missing-count compatibility fix
- Diagnosed the verification failure: 26 V13 source records (including Hadith Qudsi entries) legitimately omit `default_count`; the importer previously threw `JSONObject["default_count"] not found`, causing the V13 install path to fail and leaving the old local draft visible.
- Updated the matrix importer to retain these records with the established default repetition count of 1 while keeping sourceTextAr null and recording that the source did not specify a count. No source text, count evidence, or records were fabricated or deleted.
- Added a regression test covering every V13 master record without an explicit default_count.
- Commits: importer fix `7ad698e49490adb063bf3df9fb5811dd7b97b76a`; regression test `185a7837d06974754f630a73de7b1c1fc1988d83`.
- Exact-main verification must pass before APK packaging. User explicitly requested an APK with V13 adhkar; emulator remains disabled.

## 2026-12-28 — V13 APK packaging request
- User requested an installable APK for manual testing of the already-approved V13 baseline (13.0.0, BUILD_NUMBER 40); no new content is in scope.
- The previous exact-main verification run 52155067707 passed, but it predates the latest 2026-12-28 source correction. This `[build]` commit requests fresh verification plus the pinned-signing Debug APK from the resulting exact main commit. Emulator remains disabled.

## 2026-12-28 — V13 draft selection and historical draft labeling
- Fixed the content-management screen selecting an obsolete saved draft: its preferred V13 filter expected the obsolete contentVersion `encyclopedia-v13-draft`, while the current importer emits `encyclopedia-v13`. It now prefers the actual V13 content version first, before consulting the stale saved-selection preference.
- Historical V12/older staged packages remain preserved and selectable, but are labeled as historical saved versions rather than being confused with the active V13 reference draft.
- Independently checked the bundled V13 JSON membership matrix: 452 master rows, 439 canonical IDs after resolving 13 aliases, 29 groups, 651 group memberships, and complete coverage across the 110 subgroups. The source matrix and subgroup catalog matched with no membership mismatches.
- MainActivity change committed directly to main at `5162ac67df01672364b9cc3fbe3849e2ac642c2e`.
- Android compilation, unit/instrumentation tests, and on-device display confirmation are still pending. A verification-only run is requested by this [verify] commit; APK packaging and emulator execution remain disabled.

## 2026-12-27 — Daily Plan adhkar link-only correction and group editor stability
- Follow-up: Daily Plan now reloads the V13 user-group tree when the settings group revision changes and resolves each link's member IDs from the live saved group, so additions/removals in group settings are reflected when reopening the linked group. The plan's old projected member rows are only a compatibility fallback when no saved group record exists.


- Changed V2 Daily Plan presentation so grouped adhkar are represented by a compact group link/progress summary; individual adhkar cards and counters are opened from the linked adhkar list instead of being duplicated inside the plan.
- Converted legacy/direct adhkar rows in the plan into grouped link actions, preserving their date/rule references and opening the exact selected members through the existing session route.
- Kept V13 as the source label for group selection; V12 remains historical compatibility content.
- Stabilized the group editor dialog content as one bounded layout to reduce layout/scroll constraint failures. This is a source-level mitigation, not yet a confirmed device crash resolution; no crash trace was supplied.
- Changes committed directly to `main` through `99b0c617f477d609742a2ed91f23965a190791e2`. Kotlin/Android tests and device reproduction remain pending. No APK built and no emulator run.

## 2026-12-27 — User-approved V13 application baseline

- User explicitly approved V13 as the application's target encyclopedia after the V13 content update. V13 is the sole bundled runtime source in MainActivity; repository VERSION is 13.0.0 and BUILD_NUMBER is 40. The management center resolves its displayed version/count from the active package. V12 remains preserved as the prior-release source and test fixture only.
- V13 source revision 15 is the official baseline: 452 master rows, 439 canonical unique records, 29 parent groups, 651 runtime placements, 110 subgroups, and 24 Hadith Qudsi texts. The source validation workflow passed at commit 5a60b76b8be281b03e06e8c9837c9994c649ad04.
- Android importer unit coverage now asserts 439 canonical records, 651 placements, 29 groups, Hadith Qudsi visibility, item 449 in morning/evening, and alias 342→198. The Android instrumentation asset-import test checks V13 lineage IDs. Exact-current-main Android verification is pending; no successful run is yet confirmed for HEAD 28c6f3b9147cc222289694f5a31bb73360357aff.
- Preserve the distinction between release acceptance and per-dhikr authenticity status: V13 contains 379 `verified` records plus 60 records with other review/ijtihad states. User approval selects V13 as the application baseline; it does not rewrite those individual editorial statuses or claim all 439 texts are verified.
- Compatibility item still open: V12 canonical ID 342 is now an alias to 198. The source record and its source evidence remain in V13, but migration of any existing user state keyed to `encyclopedia-v12-342`/old placement IDs into canonical V13 ID 198 has not been implemented or proven. Do not claim zero-loss migration until favorites, notes, counters, sessions, and activity history have dedicated tests.
- V12 source JSON is untouched. No APK built and no emulator run.

## 2026-12-27 — V13/V12 comparison and compatibility audit

- Direct source comparison: V12 = 388 source records, 422 master rows, 412 unique canonical items, 28 groups, 623 runtime placements. V13 = 388 source records, 452 master rows, 439 unique canonical items, 29 groups, 651 runtime placements.
- V13 adds 28 unique canonical items: IDs 446–448 (three Quran supplications), ID 449 (night/day transition supplication in morning and evening groups), and 24 Hadith Qudsi texts in group_029 (IDs 450–471, 474–475). Source rows 472 and 473 are aliases of 457 and 459, not new texts.
- No source master rows were removed. Ten prior aliases remain; V13 adds alias links 342→198, 472→457, and 473→459. Existing canonical records 411/412 remain text/source/count stable; review metadata for 198 and 342 was reconciled. Group membership changes: Quran supplications +3, morning +1, evening +1, istighfar group 31→30 canonical items because 342 resolves to 198; the new Hadith Qudsi group contains 24 items.
- V13 active Android source is the V13 asset. V12 JSON remains untouched. The importer intentionally retains the encyclopedia-v12 ID namespace for lineage compatibility; this is an ID namespace, not the active content version.
- Compatibility gap discovered: old V12 canonical ID 342 becomes alias 342→198 in V13. The importer emits only canonical ID 198 and its new placement IDs, so existing per-placement favorites/notes/progress or lifetime totals keyed to old ID 342 may not automatically follow. V12 source itself and user preference stores are not deleted, but alias-key migration is still required before declaring zero-loss compatibility.
- V13 importer unit tests added for 439 canonical items, 651 placements, 29 groups, Hadith Qudsi group visibility, ID 449 in morning/evening, and alias resolution 342→198. Existing Android instrumentation test also imports bundled V13. Exact-main test workflow pending.
- No APK or emulator. Do not declare final V13 release approval until alias user-data migration is implemented/tested and exact-main unit tests, Android-test compilation, Kotlin compilation, and lint pass.

## 2026-12-27 — V13 13.0.0 promoted as the active app encyclopedia

- User-approved scope: no new adhkar, groups, or content additions; integrate the existing V13 revision 15 and adopt it officially.
- Active Android asset: `androidApp/src/main/assets/content/azkar-encyclopedia-v13.source.json`, dataset `azkar-encyclopedia-v13`, release `13.0.0`, content revision 15, blob `64c5f64c5b653456a1c026c23e8130065f661352`.
- V13 totals: 452 master records, 439 canonical unique items, 29 parent groups, 24 distinct Hadith Qudsi texts, 651 runtime group placements, 26 parent items without a source subgroup.
- V12 source asset remains unchanged at `androidApp/src/main/assets/content/azkar-encyclopedia-v12.source.json` (blob `43af6a365513d27a1f353cccdc67b608685bd0e1`) as prior-release reference/rollback source.
- MainActivity now loads V13. Daily Plan source selection and labels use V13. Matrix importer recognizes V13 as a V12 descendant and preserves the original `encyclopedia-v12-<id>` lineage IDs for existing counters, favorites, notes, and sessions; imported package version is `encyclopedia-v13`.
- Added Android instrumentation coverage for V13 import totals, group/subgroup references, record 475, duplicate aliases 472/473, and stable legacy IDs. The V12 asset import test remains as a historical compatibility check.
- App `VERSION` set to `13.0.0`; `BUILD_NUMBER` left unchanged pending an explicitly requested APK build.
- No new content was added. Exact-main Android verification for the promotion is pending. No APK was built and no emulator was run.

## 2026-12-27 — V12 runtime content visibility investigation

- Inspected the V12 asset azkar-encyclopedia-v12.source.json (412 canonical unique records / 422 master rows / 623 runtime placements) and the Android startup loader.
- Confirmed two UI/runtime defects: the management-center banner was hard-coded to V11 / 291, and a V12 import/install exception caused contentPackages to become empty even if a readable previous local package existed.
- Patched startup loading to retain the last readable installed package if the authoritative V12 refresh fails; the V12 error remains exposed instead of silently blanking the reader.
- Replaced the hard-coded management banner with the actual loaded package version and canonical record count; the personal-customization description now refers to the active encyclopedia.
- Changes are on main, latest commit at this checkpoint: def3fd71156b8a6afb990022efe2491dab25e964.
- Verification gap: the prior release-candidate run skipped Android instrumentation, including the bundled-V12 asset import test. Source inspection and JSON matrix checks are not a substitute for running that integration test on the exact candidate. Do not claim the user's device issue is fully resolved until the new code is compiled and V12 asset import/runtime loading is verified.
- V12 remains the active source. V13 remains a separate draft; user intends to merge it only after its review is complete. No V13 merge/wiring, APK build, or emulator run was performed in this investigation.

## 2026-12-27 — Current verified checkpoint (documentation reconciled to main 608e9a4a3e66)

- Repository head inspected: `608e9a4a3e6603ff201a02e6f0fbd456decff580` on `main`; latest documentation-only commits record V13 revision 15.
- V13 JSON: `androidApp/src/main/assets/content/azkar-encyclopedia-v13.source.json`, blob SHA `331a772091e03ac37cf9ab78f9196dff14ff7271`, draft `13.0.0-draft.15`.
- V13 totals: 452 master records, 439 canonical unique items, 29 parent groups, 24 distinct Hadith Qudsi texts in `group_029`, 651 runtime group placements, 26 parent items without a source subgroup.
- Latest content addition: record 475 (Abu Hurayrah; Bukhari 7485), with the related Muslim 2637 wording kept as a documented parallel variant, not blended. Exact JSON validation PASS on commit `0c7d36c815b6cc3221113c280395a44eca5baa62`, Actions run 52150856455.
- V13 remains `draft-not-merged`; V12 remains the only active Android content source and its JSON blob remains `43af6a365513d27a1f353cccdc67b608685bd0e1`. Do not merge or wire V13 into Android.
- Operational-day setting/counter-ledger implementation is present in source: app-wide Midnight 00:00 / Fajr-to-Fajr / Maghrib-to-Maghrib, one-time legacy preference migration, SQLite event ledger, shared in-app/widget event routing, daily and lifetime totals. The feature is implementation-aligned, but exact-main Android verification remains an open gate; do not call it release-verified.
- The latest Android Verification and Release Candidate run associated with the inspected head was skipped (run 52151045772); Android verification was also cancelled by workflow concurrency around the V13 revision-15 update. No APK was built and no emulator was run.
- **Next closed-plan gate:** trigger and observe unit tests, Kotlin compilation, Android-test compilation, and debug/release lint on one exact current `main` SHA. No APK/emulator unless explicitly requested.
- **V13 next content pass:** continue source-based review of distinct Hadith Qudsi texts and remaining Quranic/daily adhkar coverage; audit duplicates and source/count/virtue separately. Preserve every source row, wording variant, classification, and prior review; no invented counts/virtues and no taxonomy changes without approval.

## 2026-12-27 — Unified operational-day setting and counter ledger (implementation aligned; verification pending)

- Starting source: `main` commit `efc0335372431950d4799a01f4b807f80fab6e1f` (V12 remains active; V13 remains isolated and unmerged).
- One app-wide setting exposes Midnight 00:00, Fajr-to-Fajr, and Maghrib-to-Maghrib. The shared repository migrates the former Daily Plan preference only after read-back verification; an existing shared choice wins and the legacy key is retired.
- The shared operational-date resolver uses the saved prayer schedule and configured timezone for Fajr/Maghrib. If the required prayer schedule is unavailable, daily attribution is withheld rather than silently substituting midnight; lifetime counting continues.
- SQLite is the atomic ledger for replay-protected events, operational-day totals, canonical lifetime totals, and the all-adhkar lifetime total. In-app/focus/Daily Plan reader actions and Glance widget actions are connected; presentation resets do not write counter deltas.
- Daily and all-time totals are displayed on the home dashboard. Legacy canonical lifetime totals are migrated once as a non-lowering baseline; missing historical daily buckets are not fabricated.
- Existing coverage includes setting migration/precedence/corrupt-value preservation, exact Fajr/Maghrib/midnight boundaries, event replay, same-day undo, day rollover, unresolved prayer boundaries, legacy-total migration, and widget event routing.
- **Open gate:** run exact-main Android unit tests, Kotlin compilation, Android-test compilation, and debug/release lint. The latest ordinary push checks were skipped by the workflow's `[verify]` gate. No APK or emulator.

- Verification trigger commit: `ae38f2c4d225aee9539d8a4aaa2485effd91cb4f`; waiting for the corresponding Actions run to appear. This request runs verification only (no APK, no emulator).

## 2026-12-27 — V13 revision 9: three verified Hadith Qudsi additions

- V13 draft is now `13.0.0-draft.9`, revision 9; JSON blob SHA `8714e6eb4826b08e71a33db441b75995c7e6d463`.
- Added records 465–467 to independent curated-runtime group `group_029`: patience through loss of eyesight (Bukhari 5653), reward for bearing the loss of a beloved close person (Bukhari 6424), and Allah's dialogue with the people of Paradise about His everlasting pleasure (Bukhari 7518/Muslim 2829).
- Hadith Qudsi section now has 18 study texts (450–467). Each has narrator, source/number, grading, editorial notes, and references. No devotional counts or timings are assigned.
- V13 totals: 444 master records, 433 canonical records; runtime group references 645. Source-matrix memberships and original classifications unchanged.
- Content commit `4f50c8407b2657d1174143ef68e7d13340888b8d`; batch report: `docs/content/V13_REVISION_9_HADITH_QUDSI_BATCH_4.md`.
- V12 remains unchanged and canonical. V13 remains isolated and unmerged. V13 schema and semantic validation passed for exact JSON commit `4f50c8407b2657d1174143ef68e7d13340888b8d`: [GitHub Actions run 52142934485](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52142934485). No APK or emulator.

## 2026-12-27 — Atomic counter ledger finalized

- The SQLite ledger is now the single atomic source for event replay protection, operational-day totals, canonical lifetime totals, and the app-wide lifetime total. Legacy canonical totals are imported once and never lowered during migration.
- In-app counters and Glance widget increment/decrement actions use the same event identity and atomic ledger. Optional recent-activity history is written after the core aggregate, so a history-write failure cannot discard a valid tap.
- When Fajr/Maghrib cannot resolve, the event is stored with an unresolved-date marker: canonical and app-wide lifetime totals still advance exactly once, while no invented daily bucket is created. The dashboard surfaces the prayer-time/timezone issue.
- App-wide totals refresh from SQLite periodically, including taps made from a widget while the app is backgrounded.
- Added regression coverage for unresolved operational dates, same-day undo, replayed event IDs, rollover, and legacy lifetime migration.
- Exact-main Android verification is pending; no APK or emulator.

## 2026-12-27 — Unified adhkar progress and counter totals

- Session resume: Daily Plan counters reload the same date, group context, canonical dhikr, and saved count. Instrumentation coverage verifies the session gateway and date-scoped progress persistence.
- Reset: the reader requires explicit confirmation before resetting the visible counter. Presentation reset clears the active count only; date-scoped cumulative totals and event IDs are preserved.
- Completion: when the selected session members reach their targets, active presentation counters are cleared automatically while cumulative totals remain saved. Store tests cover scoped and unscoped completion.
- Permanent totals: accepted increments/decrements are recorded with shared event IDs; canonical lifetime totals are persisted off the UI thread and summed for the app-wide total.
- Operational day: one shared setting supports 12 AM, Fajr-to-Fajr, or Maghrib-to-Maghrib. The SQLite aggregate ledger stores daily buckets and unique event IDs without deleting earlier dates; decrement/undo adjusts the current operational-day net total. The dashboard does not silently substitute device midnight when prayer-boundary resolution fails.
- Glance widget increment/decrement actions now update the activity history, operational-day aggregate, and canonical lifetime total using the same event identity. The outside-app bubble is a show/hide interaction, not a counter tap.
- Tests cover resume/persistence, reset-vs-total behavior, session completion, group contexts, daily rollover, same-day undo, and duplicate event replay.
- Remaining gate: observe successful Android verification on the exact current main head. No APK build or emulator was run.

## 2026-12-27 — V13 revision 8: five verified Hadith Qudsi additions

- V13 draft is now `13.0.0-draft.8`, revision 8; JSON blob SHA `cc09fc49f1edfbefb865b6a75880785cebebe60d`.
- Added records 460–464 to the independent curated-runtime group `group_029`: spending (Bukhari 5352/Muslim 993), those who love one another for Allah's sake (Muslim 2566), the prohibition on cursing time (Bukhari 4826/Muslim 2246), mercy preceding/overcoming wrath (Bukhari 3194/Muslim 2751), and divine majesty (Abu Dawud 4090 with Muslim 2620 wording variant).
- Hadith Qudsi section now has 15 records (450–464). Each has narrator, source/number, grading, editorial notes, and references. Wording variants are preserved; no devotional counts or timings are assigned.
- V13 totals: 441 master records, 430 canonical records. Source-matrix memberships and original classifications unchanged.
- Exact revision-8 validation passed on corrected JSON commit `bb8db7815d2fc5775adc5d2b6c68976792ab68a3`: [GitHub Actions run 52139641282](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52139641282).
- V12 remains unchanged and canonical for the app. V13 remains isolated and unmerged. Android verification was cancelled by workflow conditions and APK workflow was skipped; no APK or emulator.
- Batch report: `docs/content/V13_REVISION_8_HADITH_QUDSI_BATCH_3.md`.

## 2026-12-27 — V13 revision 4 Quranic coverage expansion

- V13 draft `13.0.0-draft.4`, revision 4; JSON blob SHA `2c2cd3ea08cd66119ddb4902d7d3e6634d0235fc`.
- Added records 446–448 for Al-A'raf 7:143 (Musa's contextual request), Taha 20:45 (Musa and Harun's joint plea), and An-Naml 27:19 (Sulayman's supplication).
- Reused existing records 108/109 (Al-Qasas 28:21/24); 109 was added to the Mushaf-order subgroup, 108 to the existing hardship/relief subgroup. No duplicate text created.
- Current totals: 425 master records, 414 canonical items, 28 groups / 625 runtime group references, 110 subgroups / 707 references, Prophet-dua index 51.
- No source-matrix membership or V12 changes. V13 remains isolated from Android runtime; validation run must be observed before calling CI passed.

## 2026-12-27 — V13 revision 3: 316/412 reviewed and retained separately

- Reviewed the wording and contexts against Abu Dawud 3767, Tirmidhi 1858, Bukhari 5376, and Muslim 2022.
- Decision: retain 316 and 412 as separate canonical records. Record 316 focuses on the formula said after forgetting the initial basmala; record 412 combines the initial basmala with the forgetfulness instruction. The transmitted wording also differs.
- No text, source citation, count, ID, group/subgroup membership, alias, or taxonomy changed. All V13 totals remain unchanged.
- V13 is still `draft-not-merged`; V12 remains unchanged and canonical for the app. No APK or emulator.

## 2026-12-27 — V13 revision 2 content reconciliation

- V13 draft is now `13.0.0-draft.2`, revision 2; JSON blob SHA `4e19ecf56631e5b9b71df0a726ac83b13528113d`.
- Resolved the exact duplicate pair 198/342 in V13 only. Source review confirms Musnad Ahmad 20430, not 20428, for this narration; Abu Dawud 5090 independently preserves the three-times morning/evening context. Record 342 remains intact as a source alias to canonical 198, including original citation in `source_citation_original`, original count/source variants and source membership evidence.
- Reconciled V13 totals: 388 source rows; 422 master rows; 411 canonical items; 6 explicit aliases; 28 groups / 622 runtime references; 110 subgroups / 698 references; 274 curated subgroup references; Prophet-dua index 48; max ID 445.
- Manual exact-file semantic checks passed: unique IDs, resolvable alias graph/no cycles, canonical group parity, subgroup parent coverage, icon presence, derived counters, and V13 dataset/schema identity.
- V13 Actions workflow is active, but no completed V13 Actions run has been confirmed yet. Do not describe CI as passed until a run is observed.
- Pair 316/412 remains a wording/context variant and is intentionally not merged.
- V12 remains unchanged and canonical for Android; no V13 merge, app wiring, APK, or emulator.

## 2026-12-27 — V13 isolated draft initialized

- Created independent V13 dataset at `androidApp/src/main/assets/content/azkar-encyclopedia-v13.source.json`; it is explicitly `draft-not-merged`.
- V13 baseline is an exact content-preserving copy of V12 revision 7, source blob SHA `43af6a365513d27a1f353cccdc67b608685bd0e1`.
- V13 metadata: `13.0.0-draft.1`, revision 1, schema 3. Baseline counts: 388 source rows, 422 master rows, 412 canonical items, 28 groups / 623 references, 110 subgroups / 699 references, Prophet-dua index 48, highest ID 445.
- Added independent V13 schema, semantic validator, and GitHub Actions workflow. V13 is not wired into Android assets/import tests and cannot affect the app's active V12 content.
- Added `docs/content/AZKAR_V13_WORKSPACE.md` with immutable base SHA, delta-only future merge rules, and V13 roadmap.
- V12 remains unchanged and is still the only canonical in-app dataset. No content additions or merges have been made in this V13 baseline; V13 validation run is pending.

## 2026-12-27 — V13 isolated draft observed; V12 remains canonical

- A separate V13 draft workspace has since been added to `main` from the exact V12 revision 7 base SHA `43af6a365513d27a1f353cccdc67b608685bd0e1`.
- V13 is explicitly `draft-not-merged`; it does not replace or modify the active V12 asset. Keep V12 as the app source of truth and do not merge V13 deltas or change app asset references without a separate explicit approval.
- Preserve the V13 base SHA, change ledger, schema, and dedicated validator. Any future merge must be a reviewed delta, never a blind full-file replacement.
- The V12 revision 7 content and importer test fixes remain the release candidate scope. This documentation-only V13 workspace does not alter the APK payload.

## 2026-12-27 — V12 revision 7 current state

- Canonical JSON: `androidApp/src/main/assets/content/azkar-encyclopedia-v12.source.json`, revision 7, blob SHA `43af6a365513d27a1f353cccdc67b608685bd0e1`.
- Computed source snapshot: 388 source rows; 422 master rows; 412 canonical items; 10 preserved aliases; 28 groups / 623 runtime references; 110 subgroups / 699 references (42 source-derived / 424 references; 68 curated / 275 references); Prophet-dua index 48; max ID 445.
- Revision 7 corrected only the unsupported sihr/possession specificity in record 262's benefit, preserving the original benefit in `source_benefit_original`. No dhikr text, source, count, group, subgroup, or taxonomy changed.
- V12 semantic validator passed run 52121309690 on the revision 7 JSON commit.
- Four stale importer test failures from the revision 6 run were traced and fixed: source punctuation for 198, unsupported benefit assertion for 262, pending 198/342 review-note expectation, and a hard-coded 411 total in the invalid-total test.
- Final Android verification/build is triggered after this documentation update. APK handoff requires all tests, Android test compilation, Kotlin compilation, lint, and pinned signing checks to pass on the exact release SHA, then APK package/version/certificate/checksum verification.
- Emulator remains disabled. Remote JSON manifest/download/staging/approval/atomic activation/rollback remain documented but not implemented; bundled content changes still require an APK.

## 2026-12-27 — V12 current release gate and future-update contract

- Canonical V12 asset on `main`: revision 5; JSON blob SHA `c902e086992671bb0a50023ed55dd20ad43bd4f2`.
- Snapshot: schema 3; 388 source rows; 422 master rows; 411 unique items; 28 groups / 622 references; 110 subgroups / 698 references; Prophet-dua index 48; highest allocated ID 445.
- Structural metadata correction changed only the derived curated subgroup-reference summary (279 → 274); no adhkar text, IDs, membership, counts, or taxonomy changed.
- Exact-main Android verification run 52119739290 is the current gate on `407130267e50f20058cd8ffdcc943ce02e8227bf`; signing-key verification succeeded, while tests/compile/lint were still running at last poll.
- User explicitly authorized a review APK. Build must use the pinned existing certificate and preserve update compatibility; no emulator.
- Future JSON updates must follow `docs/ADHKAR_V12_UPDATE_PROTOCOL.md`. Remote manifest/download/staging/diff approval/atomic activation/rollback are documented requirements, not yet implemented; until implemented, bundled asset updates require a new APK.
- Do not call V12 fully release-verified or hand off APK until the exact final SHA passes CI and APK package/version/signature/checksum are verified.

## Release gate trigger — exact-main verification and signed APK authorized

- User requested a review APK after validation. Run Android verification and signed APK packaging on this exact commit; emulator remains disabled.

## 2026-12-27 — V12 revision 5: corrected derived subgroup summary

- The V12 validator exposed a stale derived summary: curated_runtime subgroup references were 274 in the actual 68 curated subgroups, not 279 as previously declared.
- Corrected only subgroup_catalog_summary.curated_runtime_subgroup_memberships; no item text, ID, membership, group, subgroup, or count was changed.
- Bumped update_metadata.revision to 5 and appended a dataset_changelog entry. Current JSON blob SHA: c902e086992671bb0a50023ed55dd20ad43bd4f2.
- The previous V12 validation correctly failed on revision 4 due to this mismatch. Revision 5 validation and the Android verification/build must pass on the same final main SHA before APK handoff.

## 2026-12-27 — V12 source-of-truth reconciliation and importer regression repair

- Re-read the current main asset at blob SHA e3e0cef86ac73d00df54e4dc335af88edc48b44c; its actual counters are schema 3, release 12.0.1 revision 4, 388 source rows, 422 master rows, and 411 unique canonical items. Highest allocated ID is 445.
- Recalculated the actual taxonomy: 28 main groups / 622 runtime references; 110 subgroups / 698 subgroup references; the Prophetic Duas index is 48 positions. All main-group and subgroup icons are present. Master IDs are unique; all group/subgroup references resolve; no repeated item IDs occur inside a single group or subgroup; duplicateOf has 11 aliases and resolves without missing targets or cycles under the validator/importer rules.
- Found stale importer test expectations from an earlier snapshot (401/412, 612, 109, 669, and older Prophet index counts). Updated AzkarEncyclopediaJsonImporterTest and ContentPackageJsonCodecTest to use current V12 summary counters or the current audited values. Exact-main verification is still required; no test pass is claimed yet.
- Navigation audit: the current bottom navigation exposes Home, Adhkar, Prayer, Quran, and Settings; the active daily-plan surface is DailyPlanDashboardV2. The active MainActivity does not reference DailyPlanLegacyPresentationAdapter or LegacyDailyPlanTaskMapper. Lossless V1 compatibility payload/mapping classes remain in core-domain for migration/data preservation; they are not evidence of an active V1 screen. Do not delete them or claim 100% legacy-code removal until all call sites, persisted-data migration paths, and route reachability are verified.
- The previous verification run on 86d6c97fa873a51e30d01bd7787ad3ceb4cf13f2 was cancelled while main was receiving newer commits. Final verification must run on the final exact SHA. APK remains pending that gate; no emulator requested or run.

## 2026-12-27 — Complete the six known Quranic prophet-dua coverage gaps

- Added canonical records 430–435 for Zakariyya 3:38, Ibrahim 14:37, Shu'ayb 7:89, Musa 7:151 and 28:16, and Sulayman 38:35. The entries contain the actual supplication wording only; narrative wording such as «فغفر له» in Al-Qasas 28:16 is not presented as part of Musa's utterance.
- Extended `group_002_sub_07` (أدعية الأنبياء) from 32 to 38 indexed positions, now covering 14 prophets. Reused the existing «أدعية القرآن» parent group; no new taxonomy path or duplicate subgroup was created.
- All six records cite Quran.com verse pages, use open counts with 1 as a UI default only, and carry item-level review notes. No fixed devotional count or special virtue is claimed.
- Corrected runtime metadata: `total_master_records=412` distinguishes all preserved master rows from `total_source_records=388`; `total_unique_items=401` is the canonical count after aliases. Canonical `group_ids` now agree with the 612 runtime group-catalog references; original alias/source memberships remain preserved in `groups` and provenance fields.
- Updated the importer to validate master row count separately and compare group/subgroup catalogs against canonicalized alias memberships. Updated importer and Android asset tests for 401 canonical records, 612 placements, 109 subgroups, 669 subgroup references, and 38 prophet-index entries.
- JSON structural read-back: 412 unique master IDs, 401 canonical IDs, 28 parent groups, 612 group references, 109 subgroups, 669 subgroup references; all group/subgroup references resolve and no alias IDs remain in runtime group IDs.
- Exact-main CI is pending after the verification commits; do not mark the milestone verified until it passes. No APK or emulator.## 2026-12-27 — Prophetic comprehensive supplication index refinement

- Added existing canonical record 302 to the curated “Jawaami' al-du'a al-nabawi” subgroup alongside 303, 306, and 310. No text was copied and no original membership was removed.
- Updated subgroup totals: 108 subgroups, 631 subgroup references (414 source-derived + 217 curated).
- This is a cross-reference only; canonical item count and parent group totals are unchanged.

## 2026-12-27 — V12 Quranic supplication coverage extension

- Audited the existing 50-item Quranic supplications parent group and found seven useful missing supplication passages.
- Added canonical runtime records 423–429: Al-Baqarah 2:127–129 (Ibrahim and Ismail), Ibrahim 14:35 (security and tawhid), Ghafir 40:9 (protection from evil), Al-Qamar 54:10 (Nuh's distress supplication), and Ash-Shu'ara 26:169 (Lut's supplication).
- Added two thematic subgroups: Ibrahim/Ismail supplications (4 records) and prophets' supplications in distress (2 records); expanded the Mushaf-ordered subgroup and the forgiveness/mercy subgroup.
- All seven entries are verified Quranic text references, open-count with UI default 1 only; no devotional count, special timing, or unsupported virtue is assigned. No source-matrix memberships changed.
- Updated totals: 406 master rows, 395 unique canonical items (382 canonical source records + 13 curated runtime additions), 11 preserved aliases, 28 parent groups, 606 runtime group references, 108 subgroups, and 630 subgroup references (414 source-derived + 216 curated).
- Structural checks passed: all group and subgroup references resolve, no alias IDs appear in runtime group references, and all seven new IDs are unique.
- No APK or emulator. JSON-only milestone.

## 2026-12-27 — V12 canonical deduplication and ordered dhikr sequence

- Supersedes the earlier same-day count snapshot below.
- Resolved five exact-text pairs into one canonical record each: 416→23 (Quran 3:26), 210→280 (Subhan Allah), 409→281 (Alhamdulillah), 410→282 (Allahu Akbar), and 411→191 (tahlil completion). All five alias rows remain intact with their text, names, source evidence, count variants, and provenance.
- Preserved count differences by context using group/subgroup count overrides; the unrestricted dhikr defaults remain unchanged. Morning/evening Quran 3:26 stays open-count; after-prayer tasbih/tahmid/takbir are 33 each and the completion tahlil is once.
- Added `sequence_catalog` with `sequence_post_prayer_tasbih_100`: four ordered canonical steps, 33+33+33+1 = 100, sourced to Sahih Muslim 597a. It references canonical IDs and stores no duplicate dhikr text.
- Corrected runtime group/subgroup references for all prior aliases as well: 52→53, 159→158, 305→225, 342→198, 344→343, 414→324. Original alias/source rows remain preserved.
- Final counts: 399 master rows; 388 unique canonical items (382 canonical source records + 6 curated runtime items); 11 preserved alias rows; 28 parent groups; 599 runtime group references (576 canonicalized source placements + 23 curated placements); 106 subgroups; 616 subgroup references (407 source-derived + 209 curated).
- Only unresolved wording variant: 316/412 (Tirmidhi 1858 vs Abu Dawud 3767 wording; 412 also includes the initial basmala context from Bukhari 5376/Muslim 2022). Kept separate; no text or source was discarded.
- Two placements remain intentionally without a suitable subgroup: 343 under the Rizq parent and 196 under Travel. No forced reclassification.
- Structural checks passed: no alias IDs in runtime group/subgroup references, all references resolve to canonical records in their parent groups, unique subgroup IDs, and all sequence steps resolve.
- No APK or emulator. JSON-only change; app consumption of the new sequence/count-override metadata remains a later integration task.

## 2026-12-27 — V12 thematic subgroup coverage completion

- Audited all 28 parent groups and their unassigned item placements.
- Added 39 curated thematic subgroups with 96 references to existing canonical records; no dhikr text or canonical record was copied or created in this pass.
- Reduced parent items without a suitable subgroup from 98 to 2. Record 343 (Istikhara) remains unassigned under the Rizq parent, and record 196 (general refuge) remains unassigned under Travel; neither was forced into an unrelated thematic branch.
- Final structure: 399 master rows, 393 unique items (383 canonical source records + 10 curated runtime additions), 28 parent groups, 605 runtime group references, 106 subgroups (42 source-derived + 64 curated), and 620 subgroup references (410 source-derived + 210 curated).
- Resolved two exact duplicates without deleting source rows: 342 → 198 (same Abu Dawud 5090 supplication, same count/context) and 414 → 324 (same Muslim 1342 return-from-travel remembrance). Both original rows remain complete aliases with their names, texts, references, counts and provenance.
- Kept five exact-text/count-context conflicts pending rather than merging incorrectly: 23/416, 210/280, 281/409, 282/410, and 191/411. Kept the 316/412 wording/source-variant pair pending hadith wording reconciliation.
- Preserved all master records, source matrix memberships, parent group item lists, texts, source references, counts, and editorial verdicts. No source reclassification or deletion.
- JSON structural validation passed: unique subgroup IDs, unique item IDs within each subgroup, valid canonical references, and every subgroup item remains in its original parent group.
- No APK or emulator. Content-only change; app CI remains a separate acceptance gate.

## 2026-12-27 — Quranic light, sovereignty, insight, and opening verses

- Added canonical Quranic records 415–422: An-Nur 24:35; Ali 'Imran 3:26; Al-An'am 6:104; Yusuf 12:108; Al-Hajj 22:46; Al-Qiyamah 75:14; Al-Fath 48:1; and Fatir 35:2.
- Linked records 415–416 into both morning and evening adhkar and the daily awrad. Added three daily subgroups: light/sovereignty (415–416), insight/seeing (417–420), and opening/mercy/victory (422, 421, 144, 145).
- All eight entries are canonical library records; no verse text is duplicated inside group payloads. No source-matrix memberships or original parent-group taxonomy were changed.
- No fixed devotional count or special prophetic timing is claimed for these verses. Count is open; the numeric 1 is only the UI default.
- Structural validation: 399 master rows, 395 unique items (384 canonical source records + 11 curated runtime additions), 28 parent groups, 606 group-catalog references (603 canonical runtime placements), 67 subgroups, and 524 subgroup references (410 source-derived + 114 curated). Morning and evening each have a separate curated light/sovereignty subgroup; the daily group has three curated branches.
- Quran text references: Quran.com for 24:35, 3:26, 6:104, 12:108, 22:46, 75:14, 48:1, and 35:2.
- Existing exact-main verification run 52066272963 failed in Android unit tests before this content change; its failure is documented separately and must not be represented as passing. No APK or emulator.

## 2026-12-27 — Daily Plan Legacy presentation isolation

- Added `DailyPlanLegacyPresentationAdapter` in core-domain as the single read-only boundary for historical task payloads needed by V2 presentation.
- The adapter exposes typed Adhkar membership/snapshot data and native `QuranPlanTarget`; unknown historical Quran target kinds fail closed, and native V2 targets take precedence.
- Removed every direct `legacyPayload` read from `DailyPlanDashboardV2Preview.kt`. V2 UI now consumes only the typed adapter result.
- Added four domain tests for deduplicated legacy Adhkar membership, snapshot preservation, Quran target conversion/native precedence, and unknown target rejection.
- Legacy reads remain only in the adapter, serialization/deserialization, and migration mapper/coordinator. These are compatibility and migration boundaries, not active UI authoring paths.
- Historical migration journal, staged progress, closure snapshots, and legacy source records remain preserved. No data deletion, APK, or emulator.
- Exact-main verification is required for this change; do not mark closed until unit tests, Kotlin compilation, Android test compilation, and lint pass.

## 2026-12-27 — V12 multi-group content and subgroup expansion

- Purification: reused canonical record 320 for the post-wudu shahada and supplication; linked existing restroom entry/exit records 236 and 237 without duplication.
- Food and drink: added record 412 for saying “Bismillah” before eating and “Bismillah awwalahu wa akhirahu” if the initial remembrance is forgotten (Bukhari 5376; Muslim 2022; Abu Dawud 3767; Tirmidhi 1858).
- Illness: added record 413 for the supplication when visiting a sick person, preserving the hadith's seven repetitions and context (Abu Dawud 3106; Tirmidhi 2083).
- Travel: added record 414 for the return-from-travel remembrance (Muslim 1342).
- Added 13 curated subgroups to surface existing Quranic supplications, rizq verses/duas, ruqya/protection entries, and post-prayer adhkar. Source-derived memberships and all 28 parent groups remain intact; weak reports remain clearly labeled.
- Current content totals: 391 master rows, 387 canonical dhikr, 594 runtime group references (591 canonical placements), 62 subgroups (42 source-derived + 20 curated), and 510 subgroup references; 98 parent items remain unassigned to a subgroup and are preserved in their parent groups.
- Exact-main CI is the acceptance gate; APK packaging and emulator execution remain off.

## 2026-12-26 — V12 duplicate resolution and quality closeout

- Source JSON retains 388 source rows and 579 original matrix memberships. Three explicitly linked duplicate aliases (52→53, 159→158, 344→343) now import as 385 canonical dhikr and 576 non-duplicated group placements; original source rows and group matrix remain unchanged.
- Closed the 12 V12 quality follow-ups with explicit per-record resolution notes and evidence references. Records 52/159 remain source aliases of 53/158; 342 retains its full text and intentionally blank name; count pathways for 191/192 are separated; unsupported fixed counts are not promoted for 249 and 272–282. Original count variants and annotations remain preserved.
- Open/flexible repetition settings now import as user-selectable instead of being accidentally fixed at one.
- Added unit coverage for duplicate alias resolution, canonical placement union, source matrix retention, complete reviewed wording, safe count options and ijtihadi preservation; updated Android asset acceptance counts.
- No source row, original excerpt, source reference or group membership was deleted/reclassified. No APK and no emulator.

## 2026-12-26 — Calendar axis indicators and V12 audit

- Unified calendar cells now show planned counts by axis: Adhkar (ذ), Quran (ق), and Prayer (ص), for future projections and archived/live snapshots. Screen-reader descriptions include all three counts.
- Added domain coverage for carrying per-axis counts through the calendar projection; the monthly store round-trip fixture now uses 13, 14 and 15.
- Exact-head verification must be run from a commit marked [verify]. The previous calendar-indicator push was skipped because its commit message did not include the workflow trigger.
- V12 audit on main: 388 canonical records, 579 active placements, 28 active groups, 357 detailed review records linked to all 388 canonical records, and zero pending review records. Editorial classification: 342 verified, 39 ijtihad, 7 rejected. No content was deleted.
- V12 quality follow-ups: 12 resolved with explicit decisions; zero pending. Three other records retain explicit text-omission markers, and 15 ijtihadi forms remain reference-exempt. Preserve these markers and source evidence; do not silently normalize or delete them.
- No APK and no emulator.

## 2026-12-26 — Shared monthly day picker

- Replaced free-text monthly day entry with one shared selectable 1–31 day grid used by Adhkar, Quran and Prayer editors.
- Multiple selections such as 13, 14 and 15 are stored as `PlanRecurrence.MonthlyDays`; selecting the same day toggles it off. Invalid empty selections cannot be saved.
- Extended the domain regression case to explicitly cover the 13th, 14th and 15th across consecutive months.
- Calendar selection remains open and refreshes the selected day's requirements below it.
- No APK and no emulator.

## 2026-12-26 — Unified Daily Plan calendar

- The single month calendar remains open after selecting a date; the selected date's complete Adhkar, Quran and Prayer requirements refresh directly below it.
- Daily, weekly and monthly recurrence rules feed the same date projection/calendar. Monthly multi-day selection (for example 13, 14 and 15) is supported in the Adhkar, Quran and Prayer authoring flows through `PlanRecurrence.MonthlyDays`.
- Calendar cells retain verified historical/today progress and planned future counts; unavailable dates remain explicitly unavailable.
- Code commits: `6e15b73` and `7f5d476`.
- Exact-main CI and schedule save/restore verification remain open. No APK and no emulator.

## 2026-12-26 — Daily Plan schedule editor pass

- Adhkar monthly recurrence now stores one or more selected days (1–31); it no longer silently schedules only the start-date day.
- Adhkar yearly recurrence now stores the independently selected month/day.
- Quran and Prayer yearly recurrence now store an independently selected month/day. The existing domain policy skips 29 February in non-leap years.
- Confirmed `MainActivity.kt` imports and installs `androidApp/src/main/assets/content/azkar-encyclopedia-v12.source.json` as the active content package for Daily Plan. Corrected active Daily Plan and unified group-editor specs from V11 to V12.
- Code commits: `8bcf4dd` (Adhkar monthly/yearly), `797e093` (Quran yearly), `beaf4b1` (Prayer yearly). Documentation commits: `b862861`, `ce09410`, `634ea3d`, `329111a`.
- Latest verification must be read from the newest Actions run for this exact main head. Previous run `52001786581` is still in progress on an older head and does not verify these changes.
- Remaining Daily Plan gates: exact-head CI, schedule serialization/edit/reopen tests, Quran reader return and large cards, per-axis progress isolation, and Huawei tablet/phone acceptance.
- No APK and no emulator.

## 2026-12-26 — Target/progress isolation acceptance test

- Added an instrumentation test that changes an ijtihadi target from 3 to 7 while the achieved daily progress remains 4.
- This locks the requirement that ijtihadi rules alter the target only, never the achieved count.
- Combined with the reversible V12 source-selection fix and V12-only test cleanup, run the full verification gate on this main head.
- No APK and no emulator.

## 2026-12-26 — V12 source selection hardening

- Replaced stale V11-dependent tests with V12 source assertions and isolated merge fixtures.
- Added a domain-level reversible selection operation for whole V12 groups and their subgroups; the editor now delegates all check/uncheck transitions to it.
- Added tests for parent deselection, subgroup replacement, independent sibling selections, and re-selection.
- Latest code commits: `36473f5`, `6cf54a5`, `3d7c780`.
- Awaiting `[verify]` CI on this main head. No APK and no emulator.
- Count rules remain target-count-only; next acceptance check is confirming that completed/achieved counts are never rewritten by ijtihadi target rules.

## 2026-12-26 — V12 verification rerun queued

- Replaced two stale V11-dependent unit-test fixtures with V12 source assertions and source-independent merger fixtures; V11 asset is no longer required by active tests.
- Test updates: `43a6d1c` and `e770c85`.
- Exact-main verification is queued from this documentation commit. Do not close until Kotlin compilation, unit tests, Android test compilation and lint all pass.
- Count conflict/per-group override behavior remains open; no APK or emulator.

## 2026-12-26 — Verification rerun gate

- Fixed the V12 subgroup membership index declaration in the importer and passed V12 source-group options from the content-owning scope into SettingsDialog.
- Added a regression test proving a changed legacy V1 projection blocks migration without deleting either legacy copy or writing V5.
- Current acceptance status remains open until the latest [verify] run passes; count conflict/override behavior still requires its own implementation and tests.
- No APK or emulator.

## 2026-12-26 — Final hierarchy removal pass

- Removed hierarchy fields and indentation from the Adhkar landing list; the drawer, batch selector, reader collection routing and editor now use the same flat `usergroup:` route.
- The old `custom:` collection route is no longer used. Old V1/V2 preference keys remain only in the isolated migration/archive code; no legacy repository or editor is active.
- V12 group/subgroup source references and personal-library references remain the only composition inputs.
- Still open before closure: verify the full CI suite, validate V12 import counts on the installed asset, and complete count-conflict/per-group override handling. No APK/emulator.

## 2026-12-26 — Flat V12 groups / legacy removal

- The active group editor, reader collection routing, batch selection, drawer, drag ordering and count context now use one flat user-group model.
- User-created child groups and custom-group-to-custom-group inclusion are removed. V12 source groups/subgroups remain selectable by stable source IDs; personal dhikr remain canonical library records referenced by ID.
- Storage moved from `azkar_custom_groups` to `azkar_user_groups`, schema v5. The old preference namespace and V1/V2 keys are used only for one-time migration; legacy keys are cleared only after the V5 payload validates and commits.
- Old group hierarchy/inclusion is flattened during migration without deleting group records or canonical dhikr. The V12 source JSON remains untouched.
- No APK or emulator. Do not close the refactor until GitHub Actions verifies unit tests, Android test compilation, Kotlin compilation and lint.

## 2026-12-26 — V12-only flat user-group system

- Replaced the nested user-group tree with flat independent groups. Each group stores canonical dhikr IDs, ordered V12 source group/subgroup references, and direct personal-library IDs.
- Removed user-created child groups and custom-group-to-custom-group composition from the editor, reader ordering, batch selection, drawer and count-rule context.
- Removed the parallel `CustomDhikrGroup` domain model and SharedPreferences repository, plus the recursive composite-group resolver.
- Introduced group-store schema v5. Old V1/V2 payloads are read only by the one-time migration, flattened into independent groups, and old keys are cleared only after V5 commits successfully. Legacy V2/V1 projection mismatches fail closed and preserve both payloads.
- V12 source JSON and taxonomy are unchanged. Canonical dhikr records are not deleted. No APK or emulator.
- Verification is required after this refactor; do not mark closed until Kotlin compilation, unit tests, Android test compilation and lint pass.

## 2026-12-26 — V12-backed flat custom-group workflow

- V12 is installed as the active content package. The previous active package is preserved in approved/staged history; switching source does not mark V12 editorially approved.
- The group UI now creates flat custom groups from V12 source groups/subgroups plus direct canonical library IDs. Source selections and the resolved de-duplicated item order are persisted; text is never copied into a custom group.
- The group editor supports final manual ordering and inline personal-Dhikr creation. User-authored Dhikr is saved once in the app's personal library overlay, then referenced by ID from groups and the combined library view.
- User-group storage is schema V5. Legacy V1/V2 hierarchical group data is flattened once with cycle protection and de-duplication. Before retiring operational legacy preference keys, the raw V1/V2 payloads and V1 projection hash are retained in recovery archive keys.
- Nested user-group creation/reparenting and the old parallel group store are no longer active UI paths. Legacy source data remains recoverable.
- V12 import validates source group/subgroup membership against the master records; daily-plan selection now de-duplicates repeated placements by canonical Dhikr ID.
- Current V12 has no seeded source-group count overrides/rules. Custom-group count override inheritance/conflict UI is still open; do not treat the count-conflict requirement as complete.
- Exact-head CI verification remains pending. No APK or emulator.

## 2026-12-26 — V12 source-group composition wiring

- Global group create/edit now offers V12 source groups and expandable source subgroups, alongside saved user groups and the canonical library fallback.
- Source selections are stored as stable V12 group/subgroup references in user-group schema v4. Direct library IDs remain separate; the resolved canonical membership list is ordered and deduplicated.
- The direct library picker now exposes one option per canonical record, removing legacy placement-ID duplicates from group authoring.
- Legacy user-group schema v2/v3 remains readable without losing existing member IDs. No V12 source text or taxonomy was modified.
- V12 import validates group-catalog membership against the master matrix, validates subgroup membership coverage, and protects stable V12 subgroup IDs from legacy projection overwrite.
- Count-conflict resolution, complete cross-source manual ordering, and exact-head CI remain open. No APK or emulator.

## 2026-12-26 — V12 activated as the app's authoritative adhkar source

- Verified the exact V12 asset blob on `main`: `00f46d5afd9c9475bbb84d6250a2977d06ce5e85`. The source JSON itself was not changed or duplicated.
- Switched the active app loader and Daily Plan source labels from the missing V11 asset to `azkar-encyclopedia-v12.source.json`.
- Updated matrix import to retain V12's stable `group_###` and `group_###_sub_##` IDs, official group order, and every overlapping subgroup membership.
- Added V12 count parsing for authoritative default values/options, explicit ijtihadi values (excluding fallback values), flexible-count metadata, and per-component counts for multi-part adhkar.
- Blank source names now remain blank; no generated title or internal ID is substituted.
- Extended package codec/validation for multi-subgroup references and component-count metadata. Updated V12 importer tests and replaced V11 asset-dependent tests with an inline legacy compatibility fixture.
- **Not complete yet:** custom-group creation still needs to be wired to V12 source groups/subgroups, canonical-ID resolution, ordered deduplication, count inheritance/conflict prompts, and direct library fallback. The existing legacy group manager has not yet been retired from the active UI.
- Verification gate: exact-main unit tests, Android test compilation, Kotlin compilation, and lint pending. No APK or emulator.

## 2026-12-26 — Unified group composition editor

- Merged saved-group composition and direct dhikr selection into the same create/edit flow; removed the separate “include groups” dialog and its duplicate row action.
- Group creation/edit now saves name, description, color, ordered direct dhikr IDs, and ordered included-group IDs in one repository write.
- Existing groups remain references (not copied records); a dhikr remains one personal-library record even when reused by multiple groups.
- The editor prevents selecting the current group, its parent/child path, and groups that would create a composition cycle. Existing selected memberships remain visible so they can be removed.
- Added a domain regression test for saving a composed group and direct members atomically.
- No canonical V12 taxonomy, source group, personal dhikr record, or historical group data was deleted or reclassified. No APK or emulator.
- This group-editor checkpoint predates the V12 source-activation work recorded above; its earlier verification status does not describe the current V12 integration.

## 2026-12-26 — V12 count integrity and group-label correction

- Preserved the existing 388 canonical records, 28 source groups, 579 memberships, 42 subgroups, and empty initial custom-group collection.
- Corrected the custom-group label rule: use an authored dhikr name only; when the name is blank, keep it blank and show the dhikr text only as a content preview. Never expose internal IDs as user-facing names.
- Confirmed source subgroup headings can overlap; preserve all original placements and deduplicate only in a composed custom group's resolved canonical item list.
- Normalized the editable count for IDs 187 and 205 to the explicit Arabic source count (4), while retaining the legacy numeric_count values unchanged and recording the discrepancy.
- Added explicit component counts for multi-part items 207, 244, 253, and 268 so different phrases retain their distinct repetition counts.
- GitHub read-back validation passed: 388 unique records, 28 groups, 579 memberships, 42 subgroups, no source-group or subgroup coverage errors, and no invalid default/ijtihadi count settings. No adhkar text or records deleted.
- JSON commit: `1dc31d4`; verified blob: `00f46d5afd9c9475bbb84d6250a2977d06ce5e85`.

---

## 2026-12-26 — V12 subgroup index and composite-group schema

- Extended the canonical V12 JSON additively; retained all 388 canonical item payloads, all 28 source groups, 579 source memberships, and the legacy `by_sheet` compatibility projection.
- Added a source-derived subgroup index: 42 named subgroups across 28 parent groups, with canonical item-ID references only. The 171 group entries without explicit source-subgroup labels remain visible at parent-group level and are recorded as unassigned; no reclassification was performed.
- Added an empty `custom_groups` collection and a schema for composing groups/subgroups, ordered deduplicated canonical membership, direct-library fallback, manual reordering, and explicit resolution of conflicting inherited counts.
- Count precedence for composed groups: target override → unambiguous selected-source override → ijtihadi value → default. Seeded ijtihadi fallbacks remain editable defaults, not sourced/authenticated ijtihadi recommendations.
- Read-back validation passed: 388 unique IDs, 28 groups, 579 memberships, no subgroup coverage errors, no missing default/ijtihadi effective counts, no group-ID mismatch. Commit: `1aaaebd`.

---

## 2026-12-26 — Exact-head verification passed

- Exact `main` head `c965427133dda4e25cefa77c4226b4c20ba50f0d` passed the `Android Verification and Release Candidate` workflow (`51944339465`).
- Kotlin compilation, unit tests, Android test compilation, and lint all passed; reports uploaded.
- Stable signing-key verification, APK build, and emulator instrumentation were skipped by workflow design. No APK was produced and no emulator was run.
- Remaining acceptance gate: install/test on phone and Huawei MatePad (portrait/landscape), verify the full Create/View/Done flow and Quran reader return behavior. Build an APK only after explicit user request.

## 2026-12-26 — Responsive schedule selectors and named Adhkar cards

- Wrapped schedule-frequency choices into two responsive rows so the five options fit phone widths without horizontal clipping.
- Elevated named Adhkar group headers into colored 3D cards and increased the group title size; member adhkar continue to use the dedicated Daily Plan reading card.
- The create-axis cards, Adhkar group cards, and Quran target cards now have restrained 3D depth and axis-specific color accents.
- Latest commits: `45bcb01`, `c62f9c3`, `c3ffaab`, `6728546`. No APK or emulator. Exact-head CI pending.

---

## 2026-12-26 — Final UI vocabulary and colored card pass

- Removed the remaining user-visible legacy routine wording from Quran and Prayer editors and success messages; all three axes now describe schedules by occurrence/frequency only.
- Prayer execution time uses an AM/PM picker and displays AM/PM while retaining canonical 24-hour persistence.
- Creation axis cards now use restrained 3D elevation and axis-specific tint; Quran target cards use stronger depth, prominent canonical labels, and full-card navigation.
- V1 remains explicitly migration-only. No old V1 task/dashboard code is active in the Daily Plan navigation path; historical payloads and recovery data remain preserved.
- Latest source commits: `38bebfc`, `8e88203`, `cfc7dfe`, `2ab81b5`. Exact-head verification will be run after this documentation checkpoint. No APK or emulator.

---

## 2026-12-26 — Daily Plan reader continuity and selector completion

- The group-first Adhkar selector is complete for this pass: name first, collapsed V11 sections/subgroups, multiple existing group selection, individual adhkar selection, and combined membership saved into one named group.
- Removed the unused after-selection group creation dialog; one authoritative name-first flow remains.
- Quran card click and explicit Open action both save the last-opened projection; the plan saves scroll offset and date synchronously before reader navigation. Workspace and selected axis are also persisted on selection.
- The reader returns to the same plan date, workspace, axis, scroll offset, and highlighted Quran group. Completion uses the date-scoped task flag or the full page-range progress.
- Adhkar groups retain their chosen name and use the dedicated Adhkar reading card for members. V1 dashboard/task structures remain migration-only and are not active UI.
- Latest commits: `a55f3be`, `e31569c`, `2171249`, `a81c069`, `9244384`, `f832799`, `f467562`. Exact-head verification pending. No APK or emulator.

---

## 2026-12-26 — Daily Plan group selector and legacy isolation checkpoint

- New Adhkar group flow now confirms the group name first, then opens the V11 selector. Sections and subgroups start collapsed; selection can combine multiple existing groups/subgroups and individual canonical adhkar in one new group.
- Removed the obsolete post-selection group-name dialog so there is only one group-first creation path.
- Marked `DailyPlanDashboardScreen.kt` as V1 migration/compatibility-only. V2 remains the only active Daily Plan UI; V1 historical models are retained, not deleted or used for authoring/progress.
- Prayer time picker now uses AM/PM and displays the selected time in AM/PM while preserving 24-hour storage.
- Quran View uses prominent tappable 3D cards, persisted reader-return state, last-opened card highlighting, and completion indication.
- Latest implementation commits include `a81c069`, `9244384`, `f832799`, `f467562`, `2171249`, `65657b5`. Exact-head verification is pending. No APK or emulator.

---

## 2026-12-26 — Daily Plan Quran cards and reader return state

- Quran targets now render as larger, colored 3D cards; the full card opens the Quran reader directly when its target is trusted.
- The card title resolves to the canonical Surah/Juz/Hizb/page-range label. Completed page targets show a visible check and **اكتمل**.
- Persisted Daily Plan UI state now restores the selected date, Create/View/Achievement workspace, selected axis, scroll offset, and last-opened Quran projection after returning from the reader or recreating the screen.
- MainActivity records the plan date before opening Quran so reader Back returns to the same day.
- Source commits: `2140aeb`, `c49e1fd`, `6ea11e8`, `6fa3dc5`, `83e962b`, `51cbae7`. Exact-head verification pending. No APK or emulator.

---

## 2026-12-26 — Daily Plan group-first schedule redesign (active)

- Replaced Quran and Prayer's separate routine/non-routine creation buttons with one create action per axis.
- Replaced the visible routine/non-routine choice in Adhkar, Quran, and Prayer editors with one schedule selector: once, daily, weekly, monthly, yearly.
- New Adhkar creation now asks for and confirms the group name before opening the encyclopedia selector. The save path composes the new named group from selected canonical V11 adhkar and selected existing group membership, then links that group into the plan.
- Selection mode changes preserve chosen groups and adhkar so the user can combine group and individual membership.
- Kept existing V2 rule stores, date-scoped progress, closure/archive, prayer accountability, and V1 read-only migration components unchanged.
- Code commits: `a97850b`, `a2dfc66`, `b6d95e1`, `15f0d48`, `46dd4b4`. Specification: `docs/daily-plan/DAILY_PLAN_GROUP_SCHEDULE_REDESIGN_2026-12-26.md`.
- **Verification:** exact-head CI requested by `[verify]`; pending. No APK or emulator was run.

---

## 2026-12-26 — Unified Adhkar card design

- Added a persisted app-wide Adhkar card design preference: `NEW` is the default; `CLASSIC` restores the previous reading-card presentation. The switch is available in Appearance Studio.
- Routed the shared Adhkar reading entry point through the new card design for ordinary reading and Daily Plan sessions while retaining the previous card implementation as the fallback.
- Completed the new card's missing behavior: favorite/note/edit/trash actions, reorder handle, completed-card swipe dismissal, source/virtue/repetition and editorial-status details, verification indicator modes, responsive header, target/count controls, and reduced-motion handling.
- Kept counter/session mutations delegated to the existing route callbacks; card selection is presentation-only and does not migrate or rewrite Adhkar records or progress.
- Added domain-default and SharedPreferences round-trip coverage for the design preference.
- **Verification status:** verification-only GitHub Actions run `51930993462` is in progress for Kotlin compilation, unit tests, Android test compilation and lint. APK and emulator jobs are skipped; no APK has been built.

# 2026-12-26 — Restore V11 runtime source for Daily Plan compatibility

- Restored `azkar-encyclopedia-v11.source.json` as the active startup content source. Existing Daily Plan rules retain their V11 canonical IDs, so they can resolve their linked adhkar again.
- V12 remains preserved as a separate asset and is not loaded into the active content package until its documentation/review and explicit merge approval are complete.
- The content-source label now identifies V11 as active and V12 as pending; no V12 records were merged or modified.
- Source fix: `7f11227`. Exact-head Kotlin/tests/lint verification pending. No APK or emulator run.

---

# 2026-12-26 — Daily Plan card routing corrected

- Separated the ordinary Adhkar reader presentation from the Daily Plan presentation at the shared reader boundary.
- Daily Plan sessions now route to `DailyPlanAdhkarCard`; ordinary adhkar collections continue to use `AdhkarReadingCard`.
- Daily Plan card now receives the selected adhkar text color with contrast enforcement; the dedicated card retains the agreed target-first counter and completion circle/checkmark.
- Source commits: `8348b92`, `72055c1`, `c32a0c6`. Exact-head verification is pending; no APK or emulator run for this routing correction.

---

# 2026-12-26 — Daily Plan Adhkar card text themes

- Added six selectable writing-color themes for the Daily Plan Adhkar card: Emerald, Blue, Turquoise, Purple, Burgundy, and Amber.
- Theme selection reuses the existing persisted `customAdhkarTextHex` preference; no new storage key or data migration was introduced. The existing custom color picker remains available.
- Contrast protection remains active in the card so selected colors are adjusted when needed for readability on the current card surfaces.
- Source commit: `98f3419`. Kotlin compilation, unit tests, Android test compilation, and lint are pending for the exact current `main` head. No APK or emulator was run.

---

# 2026-12-26 — V12 authenticity review completed; correction phase pending

- Completed a record-by-record source audit of all 388 canonical V12 records. Detailed evidence and decisions are in [V12_DHIKR_AUTHENTICITY_AUDIT_2026-12-26.md](docs/content/V12_DHIKR_AUTHENTICITY_AUDIT_2026-12-26.md).
- The audit separates: sahih/hasan texts; weak or disputed reports; mawquf athar; non-prophetic awrad; wording variants; unsupported counts/times/virtues; duplicates; and incomplete/composite texts.
- The 14 incomplete Quranic texts and three truncated supplications have now been completed in V12 JSON. The three Quls are represented as separate complete records (177,179,181); duplicate rows 52/159/344 and composite row 342 remain for consolidation/splitting.
- No content correction has yet been applied to the V12 JSON. Do not treat the audit itself as a completed app-data migration.
- Next: update the canonical JSON with verified wording/source/count/context while preserving source IDs and all original group memberships; separate disputed/weak/ijtihadi entries from the verified set; complete Quran text from a trusted Mushaf source; then run importer and regression tests.
- Existing V11 asset remains preserved. No APK was built and no emulator was run.

---

- Verification follow-up: restored the missing closing brace in the general Settings default-count section after removing duplicate ijtihadi controls. Re-run Kotlin/tests/lint before treating this work as verified.
## 2026-12-25 — Daily Plan visibility + single ijtihadi settings owner

- Corrected the Daily Plan reader's Compose visibility cache dependencies: session-hidden and session-dismissed member sets now invalidate the visible adhkar projection. Completion still resets only active presentation counters; target values and cumulative totals remain unchanged.
- Consolidated all ijtihadi controls (global enable, conditional rules, group targets, and placement overrides) into the single management page opened from **إدارة الأذكار**. Removed the duplicate controls from the general Settings dialog; existing preference keys and saved values are retained.
- The management-center entry is labeled **الأعداد الاجتهادية** and lists the global switch, rules, group targets, and individual overrides.
- Added a regression test that models a completed group's temporary hidden/dismissed members being cleared before re-entry.
- Group-target writes now use synchronous persistence plus read-back verification and surface failures without crashing the screen.
- Group-level draft values now use the same first-member source suggestion as the displayed group rows.
- Changes are on `main`. Exact-head Kotlin compilation, unit tests, Android test compilation, and lint are pending; no APK or emulator was run.

---

## 2026-12-25 — Correction: Daily Plan Adhkar card redesign

- The earlier reuse-based implementation did not satisfy the requested visual redesign. Its historical description below is superseded.
- Added a dedicated `DailyPlanAdhkarCard` composable and switched the active Daily Plan V2 Adhkar display to it; it no longer delegates its card layout to `AdhkarReadingCard`.
- The dedicated card uses the existing persisted `customAdhkarTextHex` setting through the resolved palette, applies contrast protection, and keeps the target-first counter contract (`target / achieved`, e.g. `10 / 2`).
- Existing app text, secondary text, and adhkar text color pickers plus SharedPreferences persistence were confirmed in source; no duplicate settings store was added.
- Adhkar creation remains a single entry action. Recurrence/one-time selection stays inside the same editor; the separate routine/non-routine buttons remain limited to Quran and Prayer.
- Exact-head Kotlin compilation, unit tests, Android test compilation, and lint are pending. No emulator was run. A new APK is not yet validated.

## 2026-12-25 — Daily Plan Adhkar reading-card refinement

- Reused the established `AdhkarReadingCard` in Daily Plan instead of introducing a parallel card component; existing reader content and layout remain the base.
- Daily Plan card header now shows the saved user-group name, the member's order within that group, and the dhikr title.
- Daily Plan counter displays target first then completed (for example, `10 / 2`), opens target editing from the target number, and stops incrementing once the target is reached; completion is labeled `اكتمل`.
- Added a restrained 3D edge treatment for this Daily Plan card only: layered outline/edge strokes, with no shadow. Other Adhkar reader entry points keep their existing presentation.
- Target edits persist through the existing V2 Adhkar rule repository. Quran, Prayer, and bubble behavior were not changed.
- Source changes are on `main`; exact-head Kotlin/tests/lint verification is queued by the following `[verify]` commit. No APK or emulator was run.

## Current status correction — 2026-12-25

- Daily Plan Adhkar responsive review, including phone-width group cards and appointment editor, is complete; earlier pending labels in historical entries below are superseded.
- Previous-day progress is date-isolated and retained through closure snapshots; reset behavior is covered by regression tests.
- Product code at `7c899d9` passed Kotlin compilation, unit tests, Android test compilation, and lint in run `51761583136`. The 10 commits through `814b51c` contain no Kotlin product-source changes, only build/workflow and documentation updates.
- Do not reopen merged historical PRs or repeat completed reviews. Remaining work belongs only to the explicitly unfinished Adhkar experience redesign items.
- No new APK or emulator run is authorized by this correction.

# Current project state — 2026-12-25

## Active scope: Adhkar experience + Daily Plan Adhkar

- Main remains the only active implementation line; Quran and Prayer behavior are out of scope.
- Per-dhikr custom targets are now honored when starting Daily Plan sessions.
- Progress has separate active counters and date-scoped cumulative totals. Completion resets presentation counters only; cumulative daily totals and event IDs remain stored.
- Contextual resets are scoped to completed members in the active group context, preserving other group members.
- Group cards use cumulative totals; long group names can wrap on small screens.
- Appointment edit source is carried as `PlanRuleOrigin`, preserving routine vs scheduled identity regardless of recurrence.
- Regression test added for contextual reset isolation and total preservation.
- Verification-only CI is queued for the exact latest `main` head. No APK or emulator has been run.

## 2026-12-25 — Daily Plan verification and legacy-source audit

- Verified commit `c2178db12166cc9542d225f4fbafc06047f91164`: Kotlin compilation, unit tests, Android test compilation, and Android lint all completed successfully in [run 51727498352](https://github.com/Mohammedazizhedia/Azkar/actions/runs/51727498352).
- Quran offline tafsir collection and atomic publication completed successfully in [run 51727498215](https://github.com/Mohammedazizhedia/Azkar/actions/runs/51727498215).
- Legacy audit confirms `DailyPlanMigrationDryRun` and `DailyPlanVerifiedMigrationReader` are the active V1-to-V2 compatibility path. They read the original `azkar_daily_plans_v1` payload and map it through `LegacyDailyPlanTaskRecord` / `LegacyDailyPlanTaskMapper`; do not remove these migration components or the typed legacy payload.
- `DailyPlanDashboardScreen.kt` contains no Compose screen and is not the V2 runtime entry. Its old `DailyPlanTask` helpers and `DailyPlanStore` remain exercised by unit/instrumentation tests, but are not the active migration reader. Their test migration is a separate cleanup task; do not delete the file until the old-store tests are replaced or explicitly retired with equivalent coverage.
- Next: complete static responsive review for phone widths, then plan a narrow legacy-test migration. No APK or emulator was run.

## Responsive Daily Plan breakpoint regression

- The Create workspace now routes its 660dp three-column breakpoint through a small pure layout decision helper.
- Unit coverage pins the behavior immediately below, at, and above the breakpoint so future layout edits do not silently change phone/tablet behavior.
- No visual device validation, APK build, or emulator run is claimed.

## 2026-12-24 — Responsive Daily Plan container pass

- Replaced the ineffective wide-screen width constraint on the V2 Daily Plan root with a full-viewport background container and a centered, scrollable content column.
- The content now uses the available width on phones and caps at 1080dp, centered on wider tablet layouts.
- Static review confirms Create switches to three columns at 660dp and stacks below that; View and Achievement retain their four-way filters.
- This is a source-level responsive correction only. Device-level visual confirmation remains pending; no APK or emulator was run.
- Request Kotlin compilation, unit tests, Android test compilation, and lint only.

## 2026-12-24 — Final no-APK quality verification

- Verify the current appointment-management implementation and its regression tests at the exact current main head.
- Run unit tests, Kotlin compilation, Android test compilation, and lint only.
- Do not build an APK or run emulator tests. Do not push further commits while this run is active, to avoid the workflow's branch concurrency cancellation.

## 2026-12-24 — Scheduled-item isolation and appointment counters

- Fixed scheduled-rule editing so changing one Adhkar item's recurrence/end date splits that item from sibling items, preserving the siblings' original schedule.
- Applied the same per-item isolation rule to group-link edits in both routine and scheduled rules.
- Added an Android regression test for scheduled-rule recurrence isolation.
- Appointment "active" count now counts enabled appointments, including future-start appointments, while the list itself continues to exclude expired one-time and expired-ended rules.
- Requesting no-APK quality verification for this pass.

## 2026-12-24 — Request quality verification (no APK)

- Final appointment-management pass includes filters, accurate counts, recurrence hydration and persistence, isolated per-item schedule edits, and regression coverage.
- Request Kotlin/unit/Android-test-compilation/lint verification only.
- APK and emulator execution remain intentionally excluded.

## 2026-12-24 — Keep appointment schedule edits isolated

- When changing recurrence/end date for one item inside a multi-item Adhkar rule, the repository now splits that item into its own rule. Sibling adhkar retain their original recurrence and date range.
- Added regression coverage proving the edited item receives the new weekly rule while the sibling remains daily.
- Quality verification is still pending; no APK or emulator run.

## 2026-12-24 — Verify appointment edit lifecycle (no APK)

- The appointment filter, recurrence hydration, recurrence persistence, and regression test changes are on main.
- Request the configured quality workflow for Kotlin compilation, unit tests, Android test compilation, and lint only.
- Do not run emulator or package an APK.

## 2026-12-24 — Appointment editing lifecycle completed in source

- Editing from My Appointments now loads the original recurrence, start/end range, and one-time date into the editor.
- Saving an edit persists recurrence and end-date changes through DailyPlanAdhkarRuleRepository; moving an item between placements keeps the schedule on the moved rule.
- Existing recurrence anchors and interval settings are preserved when the user leaves recurrence settings unchanged.
- The editor does not offer a misleading one-time conversion for an already recurring rule; a one-time appointment can still be converted to a routine.
- Added an Android instrumentation regression test for recurrence and end-date persistence.
- CI verification is still pending; no APK or emulator run.

## 2026-12-24 — Request no-APK quality verification

- Appointment list filters and recurrence-aware editor hydration are now on main.
- Triggering the repository's explicit `[verify]` workflow path for Kotlin compilation, unit tests, Android test compilation, and lint only.
- APK packaging and emulator jobs are intentionally not requested.

## 2026-12-24 — Complete the appointment-management surface (in progress)

- Added in-screen filters for all, due today, other active days, and paused appointments, with live counts and filter-specific empty states.
- The Adhkar editor now hydrates the saved recurrence kind, selected weekdays/month days/yearly date, and active-until date when editing an existing appointment. One-time appointments show their saved occurrence date.
- Existing rule mutation behavior remains authoritative: editing the item does not silently replace the rule's recurrence or delete the source dhikr/group.
- Remaining UI completion: validate the full authoring/edit lifecycle in CI, then review the full plan workspace for unfinished visual and responsive states.
- No APK or emulator run.

## 2026-12-24 — Legacy Daily Plan source audit and first safe cleanup

- Audited every Kotlin/Java production source under `androidApp/src/main` for references to the legacy dashboard models, helpers, and store.
- Confirmed `MainActivity` launches `DailyPlanDashboardV2Screen`; `DailyPlanDashboardScreen.kt` contains no Compose screen (`@Composable`) and is not the runtime dashboard entry.
- Removed the unreferenced `DailyPlanSchedulePreferencesStore` (29 lines) after finding only its declaration in production sources and no test references. Retained `DailyPlanSchedulePreferences`, which remains covered by unit tests.
- Kept the remaining legacy task models/helpers and `DailyPlanStore`: existing unit and instrumentation tests still exercise them. Deleting or moving the entire file now would break test coverage; migrate those tests to the V2/domain replacements before removing the compatibility source.
- No APK or emulator was run. CI verification for this cleanup commit is pending.

## 2026-12-24 — Cross-screen shading audit deepened

- Re-audited current main runtime wiring and expanded docs/architecture/CROSS_SCREEN_SHADING_AUDIT.md with exact causes and final implementation contract.
- Confirmed defaults: glassEnabled=false, glassOpacity=0.76, glassGlow=0.24; when glass is enabled, MainActivity propagates material-adjusted opacity/glow into Prayer and the shared glass primitive couples opacity/glow to both gradient tint and a minimum 0.5dp shadow.
- Confirmed unconditional minimum shadows: AzkarGlassIconTile(enabled=true) adds 0.5dp even at glow=0; HomeQuickAction adds at least 1dp. Daily Plan V2 axis cards and selected segments add 1dp; outer workspace surfaces are explicitly flat. Home ELEVATED card styles can add 5dp/6dp.
- Confirmed Adhkar reader shadow(0dp) is not the cause; its alpha gradients can still appear as shading. Prayer countdown shadow is explicitly zero, so shading must be separated into shadow vs fill/gradient/tint.
- Permanent fix: independent fill/tint/glow/shadow/state channels, shared explicit depth tokens, zero-shadow defaults, no inferred elevation from opacity/glow/enabled, remove unconditional minimum shadows, avoid nested elevation stacking, preserve intentional 3D via borders/surface contrast.
- Scope remains documentation + investigation only: no UI source changed, no APK/emulator/device validation. Full source-wide inventory and visual acceptance remain open.

## 2026-12-24 — Cross-screen shading audit accepted

- Added the application-wide shading investigation as GitHub issue [#250](https://github.com/Mohammedazizhedia/Azkar/issues/250) and `docs/architecture/CROSS_SCREEN_SHADING_AUDIT.md`.
- Initial source audit found coupled shadow/gradient behavior in `AzkarGlassSurface`, icon-tile shadows, a minimum shadow in `HomeQuickAction`, explicit 5dp/6dp home-card elevation, and alpha gradients in Adhkar reading surfaces. Prayer sections reuse the shared glass primitive; the countdown Surface explicitly has zero shadow.
- `DAILY_PLAN_CARD_ELEVATION_DP=7` is declared, but its active call sites are not yet proven; do not treat the declaration alone as a runtime cause.
- Root-cause audit and permanent shared fix remain open. No visual source changes, APK build, emulator, or device validation in this acceptance step.

## 2026-12-24 — Matrix ordering joined to the shared domain policy

- Added `moveBlockBefore` to the shared domain ordering policy for logical section/subgroup blocks, with unit coverage for block order and invalid self-targets.
- Matrix group headers now use the shared horizontal drag engine and the shared block-order policy; matrix members use the shared same-list move policy.
- This closes the remaining identified Adhkar-specific direct drag implementation outside the shared engine. Non-Adhkar gestures are left untouched.
- Final verification must run against the new source head below.

---

## 2026-12-24 — Final verification trigger for unified Adhkar reorder

- Final source follow-up: shared drag now keeps the source row as a valid target, so long-press/release without moving does not reorder an arbitrary neighbor; target updates during auto-scroll only begin after actual pointer movement.
- Finalized horizontal matrix-header migration and added edge auto-scroll to both group-tree and member-editor lists.
- Removed obsolete direct gesture imports/helpers and nullable fallbacks from shared ordering calls.
- Final source head before this verification marker: `fb8cc38a2df518f2e079cc897d01a1fcd31b2300`.
- Run verification only: Kotlin unit tests, Android test compilation, Kotlin compilation and debug/release lint. No APK/emulator.
- Physical-device acceptance remains pending.

---

## 2026-12-24 — Unified Adhkar reorder system (shared UI migration, verification pending)

- One shared Compose drag lifecycle now handles vertical and horizontal Adhkar reordering, including start, pointer tracking, source-row targeting, drop, cancellation, and optional edge auto-scroll.
- Migrated landing collections/subgroups/user groups, user-group management tree, selected-member editor, reader list, drawer categories and matrix group headers.
- Added edge auto-scroll to reader, drawer, group-management tree and group-member list where a scroll state is available.
- Routed category, subgroup, reader, group-tree and member moves through the shared ordering policy or its validated controller adapter.
- Removed superseded direct drag gesture implementations from migrated Adhkar surfaces and the unused generic helper. The shared engine retains one direct Compose gesture detector.
- Source-row targeting prevents a long-press without a meaningful move from selecting an arbitrary neighboring row.
- Recursive composite ownership validation remains in the reader save path; cross-owner drops are rejected.
- A prior verification attempt was superseded/cancelled before SDK setup and did not execute tests or compilation. A fresh `[verify]` run is being triggered for the final source state. No APK/emulator is included.
- Physical-device drag acceptance remains open.

---

## 2026-12-24 — Unified Adhkar reorder system (shared UI migration)

- Added one shared Compose drag lifecycle in `androidApp/.../ui/reorder/UnifiedAdhkarDragHandle.kt`, supporting vertical and horizontal axes, common start/track/target/drop/cancel handling, and an optional 16ms edge-scroll callback.
- Migrated the redesigned Adhkar landing collections/subgroups/user groups, user-group management tree, selected-member editor, reader list reorder, drawer category reorder, and horizontal group-matrix header reorder to the shared gesture engine.
- Migrated drawer category/subgroup/reader/group ordering operations to `UnifiedAdhkarReorderPolicy.moveWithinScope`; group-management persistence continues through the validated sibling-tree controller.
- Added edge auto-scroll to reader, drawer, and user-group management scroll surfaces.
- Removed the superseded direct drag implementations from the landing, group-management, reader, drawer, matrix-header and unused generic reorder helper paths. Non-Adhkar gesture code was not changed.
- Recursive composite ownership validation remains active for reader drops; same-owner guard prevents cross-group reorder.
- Pending verification: this commit is marked `[verify]` to run unit tests, Kotlin compilation, Android test compilation and debug/release lint only. No APK or emulator is requested.
- Physical-device drag acceptance remains outstanding; CI success alone cannot prove gesture feel or device-specific pointer behavior.

---

## 2026-12-24 — Unified Adhkar reorder system (active)

- Decision: retain the existing validated group-tree persistence operation as the closest sound base, but replace independent drag implementations with one shared reorder lifecycle. No restart from zero and no destructive deletion.
- Added `docs/architecture/UNIFIED_ADHKAR_REORDER.md` with the contract, migration plan and acceptance gate.
- Added `UnifiedAdhkarReorderPolicy` in core-domain for stable-ID moves, same-sibling-scope validation, exact membership validation, and visible-order merging; added focused unit tests.
- Routed user-group sibling validation and reader/group-session order merging through the shared policy.
- Added recursive group ownership resolution across nested subgroups and included composite groups; reader reorder validation now uses the full resolved group closure instead of only direct children.
- Legacy UI gesture paths are still present pending migration. Landing, group-management, member-editor and drawer gesture implementations have not yet been unified.
- Verification status: source changes committed on main; no test run has yet confirmed these new changes. CI workflow runs for the latest source did not start the verification workflow (it was skipped). No APK or emulator was run.
- Latest implementation commit at this state: `8c0032f8ccfbd09901460ab686ce366f52378eb5`.

---

## 2026-12-24 — Composite groups and Daily Plan links (implementation progress)

- Canonical user groups now support ordered `includedGroupIds` references (schema V3; V2 remains readable), recursive expansion, canonical-ID de-duplication, and rejection of missing references/cycles across subgroup and composite edges.
- Group management includes a picker to include other saved groups without copying members; existing child groups remain unchanged.
- Daily Plan authoring supports selecting an existing group or creating a named composite group from selected existing groups. It saves the canonical group first, then a reference-only link with independent placement, scheduled time, recurrence and active range; if link persistence fails, the newly created group is rolled back. Existing `updateGroupLink` edits only the link.
- Daily Plan View now renders reference-only group links as openable canonical groups. Legacy per-Dhikr rules/progress remain stored but are no longer rendered through the old mixed group presentations.
- Added domain coverage for recursive composition, order, de-duplication and cycle safety; added an Android repository test for two independent schedules referencing the same canonical group and sharing the same progress context.
- Added an Android instrumentation compatibility test that creates a new canonical group link and asserts the pre-existing legacy rule, date-scoped progress ledger and unrelated frozen closure snapshot remain byte-for-byte unchanged.
- The preceding verification run reached Kotlin compilation, unit tests and Android test compilation, then failed at Android Lint. The first lint issue was traced to the focus-counter map assignment; that assignment is now split into explicit mutable-map update statements to avoid the indentation false-positive.
- A fresh verification-only workflow is required against the latest `main` head. Do not claim this phase closed until Kotlin compilation, unit tests, Android test compilation and debug/release lint all pass. No APK or emulator is intended.
- Main head at this update: `69844967176ddfcc4b27208a72f5c85f3e61fb86` (dashboard compatibility rendering); latest create-from-plan and test changes are recorded in subsequent main commits.

---

## 2026-12-24 — Daily Plan group-isolation guardrail (historical prerequisite)

- The save-side mutation that appended selected Dhikr IDs into existing groups was removed on main in commits 86b2997 and 9564110. This prerequisite is now incorporated into the composite-group/link implementation summarized at the top of this file.

---

## 2026-12-24 — Daily Plan performance pass (partial)

- User reports the Daily Plan is still very slow and some Adhkar groups do not appear in View.
- Confirmed structural bottleneck: the dashboard screen uses a full-height Column with verticalScroll, and the V2 View eagerly composes every section, group and adhkar card in nested forEach loops. The approved fix requires a lazy-list rendering refactor; do not mark performance resolved from lookup micro-optimizations alone.
- Applied a safe first pass on main (97e183deb60ebaf3a286e5282621f8a8ae9e5711): presentation now buckets projected items by placement once; group sibling IDs are precomputed by parent; the primary V11 placement for each canonical dhikr is indexed once. Existing group order, placement semantics, progress contexts and counter stores are unchanged.
- Remaining work: convert the Daily Plan View into a genuinely lazy, keyed list while preserving all selected groups, drag/drop hit testing, subgroup hierarchy, and date-scoped counters. Verify no nested unbounded LazyColumn is introduced. Add regression coverage for complete group visibility and stable ordering. No build, tests, emulator or device acceptance is claimed for this pass.

---

## 2026-12-24 — Daily Plan performance investigation (in progress)

- User reported very slow Daily Plan rendering and missing Adhkar groups in View.
- Optimized Quran lookup preparation: Juz/Hizb opening references are now indexed from the installed Mushaf Ayah list instead of rescanning the full list separately for every index.
- Optimized Adhkar rendering lookups: canonical V11 records, placements by ID, placements by canonical Dhikr ID, and display Dhikr options are indexed once per content revision rather than repeatedly searching lists inside each rendered plan item.
- Commits on main: 5a0f72cb505a1651932be91effe10cba9302cde0 (Quran indexes), c55f1f223aa4dbc48372aaa3d445e62ed4c05f28 (Adhkar indexes). An intermediate commit 6f24ad8 was immediately corrected before further work; do not treat it as the final implementation.
- Group visibility is not yet closed: current View renders groups represented by projected Adhkar items, grouped by (user group ID, progress context). Need trace why the user's saved/selected groups are absent from the date projection and add regression coverage before claiming all groups are shown.
- Performance is only partially optimized. The main dashboard still composes the full View tree inside a vertically scrolling Column; a lazy rendering pass and profiling/build verification remain open.
- No APK, build, test, emulator, or device acceptance is claimed for these commits.

## 2026-12-24 — Adhkar card visual correction pass 2

- User rejected the prior card pass because the visible colors/design were missing, the tasbih action card and reset control were removed, and the reading body area was too small.
- Corrected on main:
  - Restored a visible theme-accent 3D card treatment and stronger border; reading surface now has a colored gradient/border and increased internal space, with larger Arabic text and line height.
  - Completion marker now places both short dashes before the completion word, with its status dot after the word, centered in the header.
  - Restored the personal counter reset icon in the footer row.
  - Restored the progress indicator and full-width tasbih action card below the counter.
  - Footer remains one horizontal LTR row: minus, current/target, plus, reset. Target editing remains by tapping the number.
- Updated files: AdhkarReadingCard.kt, AdhkarCounterSection.kt, AdhkarTextSurface.kt.
- This pass is source-complete but not yet build-verified or device-accepted. Build 32 is the next APK-only gate; Build 31 is superseded for this visual correction.
- No test suite or emulator task is included.

---

## 2026-12-24 — Adhkar reading-card layout specification implemented

- Applied the user's explicit card layout on main:
  - One horizontal header line with three balanced zones: group + dhikr sequence/title on the right, completion state with flanking dashes and status dot centered, and existing management/reorder actions on the left. Edit remains in the upper-left header controls.
  - Dhikr text retains the full reading area below the header.
  - Source, virtue, and count metadata remain in the collapsed details section beneath the text.
  - Footer counter is a single left-aligned LTR control row: minus, personal count/target (tap to change target), plus. The duplicate large increment button and separate progress strip were removed from the normal card footer; reset remains available in target options with confirmation.
- Updated files: AdhkarReadingCard.kt, AdhkarManagementSection.kt, AdhkarCounterSection.kt. Existing callbacks/persistence and focus-mode counter behavior remain unchanged.
- Commits: f1ac480 (initial card header/footer), 156679a (counter row), 160e075 (compact tools), a677f09 (centered three-zone header), 7d8bc6b (left header controls), b5ec7e4 (metadata width handling).
- Build 30 passed APK assembly, package/version/signature verification and artifact upload, but its source predates this card-layout batch. It is not the requested card-layout candidate.
- Build 31 is required for the new card layout. No tests or emulator tasks are included; user device review is still pending.

---

## 2026-12-24 — Device screenshot defects and corrective pass

- Reviewed the user's Build 29 device screenshots. Daily Plan V2 had excessive nested elevation/shadows and weak muted-text contrast; the Adhkar aggregate progress ratio was visually reversed by RTL bidi ordering; the bottom navigation overlay intruded into the reader viewport.
- Corrected Daily Plan shell/header/workspace/card elevations to restrained depth, removed excess icon glow, strengthened card description/action contrast, and reduced selected-tab depth. No plan persistence, progress, routing, or data behavior was changed.
- Forced the aggregate repetitions ratio to render left-to-right and reserved reader viewport height above the bottom navigation; retained the normal list scroll behavior.
- Source commits: 2894cf1 (Daily Plan depth/contrast), b2109b4 (progress bidi order), 9a110c9 (reader viewport), f3c5153 (remaining Daily Plan shadows).
- Build 29 completed successfully on exact SHA 866c92feb8b236658be28fbc08e368da9d2faaa4; package/version/signature verification and artifact upload passed. It predates the screenshot corrections and is not the candidate for acceptance.
- Build 30 is the next APK-only compile/package/version/stable-signature gate. No tests or emulator tasks are included. User device acceptance remains pending.

---

## 2026-12-24 — View workspace phone fit + accessible reorder targets

- Build 27 remains the latest completed APK gate. Build 28 was superseded/cancelled during the Gradle assemble step after a newer main push; signing identity verification had passed, but Build 28 produced no APK and is not treated as a compile result.
- Daily Plan View group actions no longer require horizontal scrolling; user-group action chips stack within the section width and the overall screen remains vertically scrollable.
- Both group and adhkar drag handles now expose a 48dp touch target while keeping the visible grip icon at 24dp. Drag/reorder calculations continue to use the center of the actual touch target.
- Added the missing Compose Box import for the new touch-target wrapper.
- The responsive Create cards and axis-specific Achievement progress surfaces remain in main. Build 29 will compile and sign the complete latest head.
- Remaining acceptance: verify View group layout, all 8 phone/tablet × portrait/landscape × light/dark configurations, and actual device behavior. Do not claim device acceptance yet.

---


## 2026-12-24 — Daily Plan responsive Create + Achievement visual pass

- Build 27 completed successfully on exact main (148e01bf93a62e7d2b98c044781aee8389461124). APK package/version/signing checks passed: ai.bfb.azkar.debug, 0.3.0-dev-debug, versionCode 27; stable signing certificate SHA-256 remains 57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c. No tests or emulator ran.
- Daily Plan Create now uses a reusable axis-card component. On wide layouts (>=660dp) Adhkar/Quran/Prayer cards are arranged side-by-side; on narrow layouts they stack vertically. Routine and non-routine actions remain unchanged, as does the prayer-settings action.
- Achievement now renders a distinct axis-colored progress surface for each axis, with a separate progress track and completed/target figures. Period aggregation and stored progress are unchanged.
- Centralized Daily Plan geometry tokens in AzkarVisualTokens; axis accent contrast target raised to 4.5. Removed stacked duplicate elevation so matte cards keep controlled depth.
- Context7 checked the Material3 LinearProgressIndicator lambda/trackColor API before use.
- Source commits after Build 27: d5245ca (responsive Create), 7d016ab (axis Achievement cards), ef22ef4 (shared geometry tokens), bdd5bdd (contrast + tokens), e4a6a1f (controlled surface depth).
- Next: Build 28 exact-main compile and signed APK verification. Device review across phone/tablet and light/dark remains open; no visual acceptance is claimed yet.

---


## 2026-12-24 — Emerald Sanctuary visual pass + Daily Plan V2 (implementation in progress)

- Continued from the latest main head; no branch, route, data schema, dependency, package ID, signing key, or Quran/Mushaf changes.
- Daily Plan V2 now uses a raised outer workspace surface, a layered hero/date/navigation header, elevated Create cards, elevated View groups/items, a raised Achievement summary, and a selected-state depth treatment for workspace tabs.
- Daily Plan axis accents now adapt between light and dark surfaces: emerald for Adhkar, matte gold for Quran, and calm blue for Prayer. Existing Create / View / Achievement behavior, projection, progress, date closure, and archive stores remain unchanged.
- Adhkar reader cards now have stronger 3D elevation and a more defined theme frame; the personal counter strip has a raised tinted surface. Existing reader state, counts, targets, source details, and session callbacks are unchanged.
- Build 26 failed during Kotlin compilation because AdhkarCounterSection.kt used Modifier.background without importing the extension. Added the missing import on main; stable signing-key verification had passed, but no APK was produced.
- Relevant source commits: 66cd9ca (compile fix), 05074e7 (Daily Plan surfaces), 012a73a (reader elevation), c964170 (counter surface), ea2a9fc (Daily Plan hero/date), b26d560 (light/dark axis colors).
- Next gate: Build 27 exact-main compile + signed APK verification. Device acceptance in both appearance modes and phone/tablet layouts remains open; do not mark the visual identity fully accepted until that review is completed.

---


## 2026-12-24 — Adhkar content colors + Daily Plan V2 visual correction (in progress)

- Confirmed the active adhkar reader and Daily Plan V2 route are wired, but the prior V2 implementation had only the three workspace tabs and a mostly single-accent/flat presentation; the approved visual direction was not fully applied. This gap is now explicitly tracked rather than treated as complete.
- Adhkar cards now use a contrast-checked theme accent for the Arabic body, title, virtue/source details, and completed state. The personal counter uses a tinted strip with separately colored completed and target values; focus-mode count follows the same contrast rule.
- Daily Plan V2 now has a framed date/header area, distinct axis colors for Adhkar/Quran/Prayer, tinted Create cards, and axis-colored View group borders, headings, progress controls, drag affordances, and embedded adhkar cards. Existing Create/View/Achievement workspaces, projection, progress stores, closure/archive behavior, and navigation are unchanged.
- Source commits: 445208e, fd53f3e, 6c9a761, 809b08c, d9c318c, 45b2387, 94051cf. Compile/device acceptance is still pending; do not claim this visual pass is runtime-verified.
- Next: compile exact main, inspect the rendered plan/card surfaces in light and dark modes, then issue Build 26 for device review. No tests/emulator are part of the APK-only workflow.

---

## 2026-12-23 — Adhkar reader polish, drag/drop hit area, and ijtihadi target retention

- Restored the personal counter to a single-line **completed / target** presentation; tightened footer spacing and slightly increased the reading card's top/bottom breathing room.
- Centered the completion label between two short horizontal rules on one line.
- Expanded the drag handle to a 44dp touch target and aligned reorder hit-testing with the exact rendered list; persisted order remains in the existing category/subgroup/user-group stores.
- Fixed global/category target reconciliation to use the already-resolved ijtihadi count for each placement, preserving conditional-rule and placement overrides instead of replacing them with source/default counts.
- Added focused planner regression coverage for placement/rule ijtihadi target retention. No data schema, package ID, signing key, Quran surface, or navigation change.
- Build 24 completed successfully from main with package/version/signature verification and artifact upload; it did not include these new corrections. Build 25 is the next APK-only verification gate; no tests or emulator are run by that workflow.

---

## 2026-12-23 — Preserve personal targets + completed-list reset cycle

- Continued directly on `main`; latest source fix: re-entering the same adhkar route from Home now triggers the queued reset. Manual subgroup reset no longer cancels a pending parent-collection reset.
- Personal per-placement target loading now honors an existing `target_<placementId>` value even if an older `custom_<placementId>` marker is absent. Target edits from the reader and settings now use synchronous SharedPreferences commits so the chosen value is durably written before the UI reports it as saved.
- Added a completed-list reset preference, enabled by default, with two scopes: **العامة والفرعية** (a subgroup follows its parent; all members reset only after the complete parent collection is left and opened again) and **الفرعية فقط** (each subgroup resets independently after its own completion/exit/re-entry).
- Incomplete lists keep their completed/remaining state. A completed list is queued on exit, then its counters are set to zero and completed/dismissed placements are shown again only on the next entry. The target overrides and historical counter activity are not reset.
- Added a settings action to reset one subgroup independently. It clears that subgroup's session progress/hidden state while preserving its target values and historical activity.
- Daily Plan date/context sessions and Prayer handoff sessions are excluded from this global collection reset path; their existing session gateways remain authoritative.
- Reused the existing `progress_<placementId>` keys, existing visibility-history repository, and existing Adhkar experience preference store. No new route, branch, storage schema, dependency, content rewrite, or package/signing change.
- Source-level review only. No compile, tests, APK, emulator, or device validation was run. Runtime acceptance remains pending.

---

## 2026-12-23 — Build 22 compile gate and corrective pass

- Build 22 used main commit `7e1148b08f6ce1f12717f4ce0e9e16184f46fe3a`; stable debug signing-key verification passed, but Kotlin compilation failed before APK verification or upload.
- Compiler findings: missing Compose `padding` import in `AdhkarCounterSection.kt`; missing `FontFamilyChoice` import in `AdhkarTextSurface.kt`; one stale `DailyPlanDhikrCard` call in `DailyPlanDashboardV2Preview.kt`.
- Corrected those three source references on main. Build 22 produced no APK. The corrective source has not yet passed a fresh compile; Build 23 is the next verification gate.
- No tests or emulator were run.

---

## 2026-12-23 — Remove obsolete subgroup-list state

- Removed the subgroup-list calculation that became unused when the intermediate legacy subgroup screen was retired.
- Kept subgroup ordering and selection behavior in the active landing/drawer owners; no content or progress state was removed.
- Source-level inspection only; no build, compile, tests, APK, emulator, or device validation.

---

## 2026-12-23 — Retire the legacy adhkar subgroup route

- Removed the old `adhkarBrowseLevel == 1` subgroup-list presentation from the active `MainActivity` content path.
- All collection/subgroup selection now stays on the redesigned landing or opens the selected reader directly; returning from a reader returns to the redesigned landing, not the retired intermediate list.
- Replaced the remaining gradient shells in `AdhkarLandingScreen` and `AdhkarReaderScreen` with the shared matte surface treatment.
- Kept drawer shortcuts, V11 records, subgroup ordering, group membership, progress stores, session gateways, and reader actions intact. No data migration or parallel navigation architecture was added.
- Source-level checks: no `adhkarBrowseLevel = 1` / `== 1` references remain in `MainActivity`; the old subgroup branch and both screen gradients are absent. No build, compile, tests, APK, emulator, or device validation was run.

---

## 2026-12-23 — Remove legacy adhkar card from the active build path

- Extracted the active reading card into `AdhkarReadingCard.kt` as the single card renderer used by the adhkar reader and Daily Plan adapter.
- Replaced the former gradient/legacy card shell with the current matte elevated surface; retained the new text, source metadata, details, management, counter, reorder, selection, and completion behaviors.
- Removed the old `DhikrCard` implementation from `MainActivity.kt` and removed the unused legacy `GreetingPanel`.
- Renamed the Daily Plan adapter to `DailyPlanAdhkarReadingCard`; all active call sites now point to the replacement renderer.
- Kept V11 content, canonical/placement data, session gateways, counter stores, personalizations, favorites, notes, trash, and visibility history intact. This is a presentation-layer replacement, not a data migration.
- Source-level inspection confirms no `DhikrCard` or `GreetingPanel` symbol remains in the active Kotlin sources checked. Build/compile/tests/APK/emulator/device validation have not been run; do not treat this as runtime-verified.

---

## 2026-12-23 — Reusable adhkar management controls

- Extracted favorite, personal note, personal edit, move-up/down, and move-to-trash presentation into `AdhkarManagementSection.kt`.
- Preserved the existing owner callbacks for favorite persistence, note save/delete, personal Dhikr copy editing, ordering, and trash/undo flow. The component owns only dialog/menu presentation state.
- Kept drag/drop reorder handle and completion swipe/dismiss behavior in the active card; neither behavior was moved or changed in this step.
- Wired the existing `DhikrCard` to the reusable management section and removed its corresponding local dialog/editor state.
- The legacy card remains active while parity is completed and reviewed. No build, tests, APK, emulator, or device validation was run.

---

## 2026-12-23 — Reusable dhikr counter controls

- Extracted the personal counter presentation and its dialogs into `AdhkarCounterSection.kt`, then wired the active card to it.
- Preserved focus-mode tap-to-increment, circular progress, decrement, reset confirmation, optional target editing, standard increment/decrement/reset controls, progress bar, and completion button.
- Preserved source-provided repetition option selection and the existing `onSetTarget` callback semantics; the component does not write to storage or own progress.
- Counter reset and target edits remain delegated to the existing session/card callbacks. Dialog visibility is keyed by the stable dhikr ID; target text refreshes when the target changes.
- The new component receives the current `target`, `count`, and session callbacks, so global and Daily Plan counter gateways remain the owners of progress.
- The legacy card remains active until favorite, note, personal edit, trash/undo, completion dismissal, and reorder behaviors are similarly covered and the replacement reader is reviewed end-to-end.
- No build, tests, APK, emulator or device validation was run.

---

## 2026-12-23 — Reusable expandable virtue/source details

- Extracted the expandable virtue/source area into `AdhkarDetailsSection.kt` and wired the active `DhikrCard` to use it.
- Preserved the collapsed-by-default behavior and the same expand/collapse labels.
- Preserved virtue text, source text, editorial status label/color, repetition description, and the repetition-review warning.
- The section owns only its local expanded/collapsed presentation state; it does not change source records, editorial status, personal counts, or persistence.
- The current legacy card remains active until the replacement reader reaches full behavior parity.
- No build, tests, APK, emulator or device validation was run.

---

## 2026-12-23 — Reusable Arabic dhikr reading surface

- Extracted the Arabic reading area into `AdhkarTextSurface.kt` and wired the active `DhikrCard` to use it.
- Preserved the existing presentation inputs: leading/context text, optional basmala, formatted dhikr content, optional reference label, selected Arabic font, font scale, line spacing, letter spacing, matte inner surface, accent/text/muted colors.
- Preserved long-press selection on the main reading text through the existing `onLongPressSelect` callback.
- The component is presentation-only: it does not own counters, targets, completion, favorites, notes, edits, ordering, or persistence. This keeps the replacement card able to reuse the reading surface without duplicating session logic.
- The legacy `DhikrCard` remains active; this is a second extraction step, not the full card replacement.
- No build, tests, APK, emulator or device validation was run.

---

## 2026-12-23 — Adhkar card behavior inventory + reusable source metadata

- Audited the active `DhikrCard` call site and implementation before changing its presentation. The current card still owns the legacy visual body, so it remains in place until the replacement can cover the full behavior contract.
- Recorded the behavior contract for the replacement: personal counter increment/decrement/reset/target edit and source target options; focus-mode counter; favorite; personal note save/delete; personal text/title/virtue/source edit; move-to-trash with undo/restore; completed-item dismissal with undo; completion hide/undo behavior; long-press selection; drag/drop reorder plus existing up/down actions; source/virtue details; source repetition metadata; verification indicator; haptics/sound; and completion progress.
- Extracted the source repetition facts into reusable `AdhkarSourceMetadata.kt` and wired the existing card to it. It continues to show source default count, source ijtihadi count, source repetition description/options and review warning separately from the personal target/progress. This is a presentation extraction only; no content, count, or persistence semantics changed.
- The extracted component is a building block for the replacement reader, not completion of the card redesign. Legacy `DhikrCard` remains active until every behavior above is represented in the new presentation and entry paths are covered.
- No build, tests, APK, emulator or device validation was run.

---

## 2026-12-23 — Adhkar landing coverage follow-up

- Extended the new landing to render saved user groups in `UserDhikrGroupTreeValidator.ordered` hierarchy order, including one-level subgroup indentation and each group's current member count. Selecting a user group opens the same existing `custom:<groupId>` reader context; no group membership or storage changes.
- Canonical collection cards now expand/collapse their subgroup choices in place; subgroup taps open that exact subgroup, and “عرض المجموعة” opens all items. Leaf collections open directly. This avoids sending the new landing back through the old level-1 subgroup chooser.
- Existing personal-group ordering and management remain owned by the current group repository/management UI; this landing displays the persisted order and does not add a second reorder store.
- The level-2 reader progress header and existing `DhikrCard` callbacks remain in place. The old per-dhikr card body is still a known unfinished presentation migration.
- No build/tests/APK/emulator/device validation was run.

---

## 2026-12-23 — Adhkar replacement UI, first live slice

- Added and wired `AdhkarLandingScreen.kt`: the main Adhkar entry now uses the new landing presentation for canonical V11 collections, with count chips, favorite shortcut, expandable subgroups, direct collection/open-all actions and the existing drag-reorder callback.
- Added `AdhkarReaderScreen.kt` and integrated it at the top of the active group/session list. It shows the current collection/session, item completion, completed repetitions, target repetitions and progress, with a direct focus-mode toggle.
- Home shortcuts, Daily Plan and Prayer paths that already enter the shared Adhkar route now receive the reader progress surface at level 2; their existing return/session state and gateway-backed counter operations remain owned by MainActivity.
- Existing `DhikrCard` remains underneath the new reader summary for this slice so favorite, notes, source/virtue, edit/trash, reorder, target, completion, haptics and counter behavior are not lost. **The legacy per-dhikr card presentation has not yet been retired**; the next slice must replace/restyle that body while preserving those callbacks, then close the level-1 subgroup screen and user-group landing coverage.
- No V11 source, counter key, group tree, daily-plan projection or prayer data was changed. No build, tests, APK, emulator or device validation was run.

---

## 2026-12-23 — Adhkar new-reader UI audit (source-confirmed)

- Rechecked the current `main` source after commit `15c2912691796baa430cf7e9baa39a1089d16aef` before starting UI work.
- Confirmed there is **no implemented replacement Adhkar landing/reader screen** yet. `AdhkarReaderScreen.kt` and `AdhkarLandingScreen.kt` are listed as future files in the readiness plan but do not exist in the Android source directory.
- Existing paired 3D collection cards and Daily Plan group chooser are prior navigation/picker improvements only. They still lead to `MainActivity`'s legacy `adhkarBrowseLevel` list route.
- Existing `DhikrCard` is a feature-rich legacy card (text, source/virtue, favorite, notes, management actions and counter); it is not the replacement reader experience. Preserve its behaviors during migration, but do not treat it as the new screen.
- Next implementation slice: add the actual unified Adhkar landing + group-content + focused-reader presentation, then connect it to the already committed typed launch request and gateway. Do not redirect routes until the new screen can preserve all required actions and return state.
- No Kotlin source changed in this audit checkpoint. No build, tests, APK, emulator or device run.

---

## 2026-12-23 — External entry-point audit closed

- Completed the remaining external entry-point check: `AzkarWidget.kt` currently exposes linked-counter increment/decrement actions only; no widget navigation/deep link to the Adhkar reader was found. `OutsideAppDhikrBubbleService` owns a separate overlay and persistent notification with stop/restore controls; it does not currently launch the in-app reader. Daily Plan reminder notification remains the confirmed external task deep link.
- Phase 0 route inventory is now complete for the current known Home, bottom navigation, Daily Plan, Prayer, reminder notification, widget and bubble paths. State ownership/performance inventory and regression checklist remain open.
- No source implementation changes, build, tests, APK or emulator were run.

## 2026-12-23 — Phase 0 route audit checkpoint

- Confirmed the Home destination is currently a large dashboard with many shortcuts/progress cards; it is not yet the approved four-module home.
- Confirmed bottom navigation currently has five destinations (Home, Adhkar, Prayer, Quran, Settings) and omits Daily Plan as a first-class destination. Settings should remain a secondary utility, not displace one of the four approved modules.
- Confirmed Home morning/evening/after-prayer/favorites shortcuts enter the existing Adhkar browser by setting collection and `adhkarBrowseLevel`; the Adhkar bottom-nav callback clears competing destinations but leaves the current browse level/state in place.
- Confirmed Daily Plan V2 group action calls `onOpenAdhkar`; MainActivity resolves placement IDs, begins a date/group-scoped session, then sets `adhkarBrowseLevel = 2` and routes to the legacy Adhkar list/reader. V2 also shows an extra group-level TextButton (“عرض المجموعة”) while individual `DailyPlanDhikrCard` items remain visible.
- Confirmed prayer-dashboard `onOpenPrayerDhikr` also sets the legacy Adhkar route at browse level 2 and relies on boolean return flags to restore Prayer Dashboard.
- Confirmed notification launch contract: `DailyPlanAlarmScheduler` creates a MainActivity PendingIntent with `open_daily_plan`, `open_plan_task_id`, `open_plan_task_dhikr_id`, and `open_plan_task_date`; MainActivity resolves that task and enters the same legacy Adhkar route. Preserve these extras or provide a backward-compatible adapter.
- Confirmed in-app and outside-app bubble implementations are separate supporting surfaces. They must remain optional and must not become a second reader/navigation architecture.
- Daily Plan task model already includes adhkar morning/evening/collection/free dhikr, Quran surah/juz/hizb/pages, obligatory prayer, and prayer-related routines. Preserve these typed task kinds and V2 projection/progress/closure stores.
- Performance review is source-only: MainActivity owns a large amount of route and Adhkar state; HomeDashboard has a 1-second clock loop for prayer countdown and derives daily-plan completion on a minute key; Home callback progress calculations filter the full adhkar list. These are candidates for isolation/measurement, not confirmed runtime bottlenecks. No profiler/device measurement was run.
- No Kotlin/source code changed in this audit checkpoint; no build, tests, APK or emulator were run.

## 2026-12-23 — Product decisions locked: four-section home + unified daily plan + full Adhkar replacement

- User-approved product decisions: **Home = four** (Prayer, Mushaf/Quran, Adhkar, Daily Plan); **Daily Plan = all task domains** (prayer, Quran, morning/evening adhkar, user dhikr groups/awrād, custom tasks); **Adhkar = replace** (retire the legacy browsing/reading presentation as an entry path; every entry point must lead directly into the redesigned experience).
- No APK/build, emulator, new branch, package-ID change, signing change, canonical content rewrite, or data migration is authorized by this decision.
- Current main baseline: `491337b86c0d74c49b78d2fb3561db6ef28dbab7` (Build 21). Build 21 workflow run `51347295602` completed successfully as an APK-only run; it did not run tests or an emulator. Physical-device visual acceptance remains unverified.
- Audit finding: the Daily Plan V2 callback `onOpenAdhkar` in `MainActivity.kt` currently prepares the selected dhikr session, sets `adhkarBrowseLevel = 2`, closes the plan and hands control to the existing Adhkar browsing route. This is the concrete legacy-route seam to replace; the paired 3D group cards in Build 21 are not the new reader.
- Existing foundations to preserve: V11 canonical content and placement IDs; user-group tree and group-scoped progress; ijtihadi count resolution; hidden/restore history and Trash separation; existing Daily Plan V2 projection, date/progress/closure/reminder stores; existing Prayer Dashboard and accepted Mushaf reader.
- This product decision supersedes older descriptions that treated the Adhkar redesign as only a drawer/list/bubble enhancement or treated the legacy reader as an acceptable fallback.
- Detailed authoritative scope and closed execution gates: `docs/APP_EXPERIENCE_REDESIGN_DECISIONS_2026-12-23.md`.

---

## 2026-12-23 — Adhkar collection navigation + Daily Plan group chooser redesign

- Kept all V11 top-level adhkar collections in the browse index even when every member is hidden or completed; visibility no longer removes the collection entry itself.
- Replaced the old single-row collection tile with paired 3D cards: the main collection card occupies about 69% of the row, and a matching “عرض المجموعة” card opens all entries in that collection. Subgroup expansion, drag ordering, and hidden/completed item semantics remain intact.
- Daily Plan V2 adhkar picker now presents morning/evening as prominent paired cards, opens source sections by default, and shows saved user groups as paired 3D selection/view cards. The view card previews existing group members without changing the selected destination group.
- Group membership continues through the existing user-group repository and group-scoped progress context; no new group store, canonical content edits, or counter migrations.
- Source commits: browse UI `675fc946471c40d6924bcfa38c1bae7faf3c568c`; plan group cards `5e4908d3b968d5433d91331f5e302f0b239f8f83`; default-open section picker `3d693beaed6954fd95cabf17d919dd2682841bbd`.
- Build 21 is queued from the exact mainline source. APK-only workflow; no tests and no emulator. Device acceptance remains pending.

---

## 2026-12-23 — Build 20 signed APK success

- Built from source commit `c0e0979500ef662d88070d28d1d813ef3c0bf52a` on `main`; workflow run [#51340801602](https://github.com/Mohammedazizhedia/Azkar/actions/runs/51340801602) completed successfully.
- APK: `Azkar_v0.3.0-dev_build20_debug.apk`; application ID `ai.bfb.azkar.debug`; version `0.3.0-dev`; build `20`.
- Stable signing-key verification and final package/version/signature verification passed. Certificate SHA-256: `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`.
- APK SHA-256: `9cd1cf499c301112ff1278107af3acb616b920a2a2b4091f742d2a57924f318d`. Artifact `azkar-build20-debug-apk` (ID `17665599780`) is retained through 2027-01-06.
- APK-only workflow: no tests and no emulator. User installation and visual acceptance on phone and tablet remain pending.

---

## 2026-12-23 — Build 20 Kotlin compile follow-up (historical failure; resolved by success checkpoint above)

- The first mainline recovery build removed the missing resolver-scope and progress-model import errors, then exposed two Kotlin smart-cast errors when reading the cross-module nullable `adhkarProgressContextId` property.
- Replaced those property smart casts with safe nullable context extraction in the group completion summary and V2 adhkar card counter. Group-scoped counters still take precedence when a context ID exists; legacy canonical counts remain the fallback only for blank/missing context IDs.
- Build 20 run `51340136869` on `6eb60b9` failed at Kotlin compilation; no APK artifact was created in that attempt. The nullable-property fixes were committed in `c0e0979`; the subsequent Build 20 run succeeded as recorded above.

---

## 2026-12-23 — Mushaf three-stage page presentation and Build 20 recovery (implementation checkpoint; superseded by success checkpoint above)

- Source base: `main` at `24dad0412c17e87f16ebbb05c9daeec07ac781fb`, including merged Daily Plan V2 group-context updates (PR #249) and recurring reminder work.
- Stage 1 is the default Hafs reader with existing settings, the original reader chrome, and near-zero external/page-card margins. Stage 2 hides the top toolbar, retains the page frame and Juz/Hizb/page/Surah footer cards, and expands the page viewport. Stage 3 hides reader chrome and both page-card frames for page-only focus. Pinch stage changes occur at the fitted printed page; native zoom/reflow remains available when zoomed.
- Page bytes, verse order, printed page layout, user preferences, QVP zoom-step preference, Quran data, and non-reader features remain unchanged. Stage selection is temporary and resets to the default when the reader is reopened.
- Repaired the resolver-scope and progress-model import errors found in the failed Build 20 attempt; the remaining cross-module smart-cast errors and successful retry are recorded in the newer checkpoints above.
- At the time of this checkpoint, Build 20 on `fcc6f46` had failed during Kotlin compilation and Build 19 was the last successful signed APK. Build 20 later succeeded from `c0e0979`.
- Phone/tablet visual acceptance remains pending until installation. Continue on `main`; no new branch or parallel reader implementation.

---

## 2026-12-23 — Daily Plan V2 recurring reminder window checkpoint

- Reviewed the V2 alarm path end to end: saved projection → local-time trigger (10-minute lead) → receiver re-resolves the current open-date projection and completion ledger before notifying.
- Notification permission, app-level notification disablement, and channel disablement are checked. When unavailable, the reminder is deferred for up to 12 hours and replayed on app resume after permission/settings are restored. Boot/time/time-zone/exact-alarm/package-replacement events rebuild the rolling schedule.
- Fixed a recurrence gap: the daily operational-boundary refresh is now scheduled whenever plan reminders are enabled, even if no item is due today or tomorrow. Weekly/monthly/yearly occurrences can therefore enter the rolling two-day alarm window instead of being missed indefinitely.
- Exact alarms are used only when permitted; otherwise the scheduler uses the inexact idle-allowed fallback. No emulator was run.
- Historical release boundary at this checkpoint: exact-head verification and APK packaging were pending. Build 20 subsequently succeeded; physical-device acceptance remains with the user after installation.

## 2026-12-23 — Main branch checkpoint

Daily Plan V2 Adhkar group-context work is now merged into `main` (PR #249, merge commit `226a2d3`). The dashboard now persists selected V11 canonical dhikr IDs into the selected existing user-group tree, appending only missing members. Group shortcuts follow the saved hierarchy order; items within a group follow the saved membership order. The implementation reuses `SharedPreferencesUserDhikrGroupRepository` and existing group operations; no parallel group system was introduced.

At the time of the merge checkpoint, verification and APK packaging were pending. Build 20 subsequently passed; remaining V2 work includes drag-and-drop ordering, ijtihadi target-rule precedence, and occurrence lifecycle. Continue directly on `main`.

---

## 2026-12-23 — Daily Plan V2 Adhkar group-context implementation (historical pre-merge note; superseded)

Historical implementation note from before PR #249 merged into `main`; the authoritative merged state is recorded in the Main branch checkpoint above. The current slice reuses the existing user-owned group tree and V2 authoring/progress stores. V2 plan items now carry optional group/progress-context IDs; projection deduplication is group-aware; the authoring dialog can select an existing group; the same source placement can be added to multiple groups; and schema-2 date-scoped counters keep independent counts per group while preserving schema-1 canonical counts.

The V2 card counter and completion summary now read/write the selected item's group context. Full-screen reader shortcuts are split per user group, and the reader's load/save/undo counter path receives the same context ID. Legacy ungrouped items continue using the canonical date-scoped counter. No group repository migration or V1 writes were introduced.

Historical pre-merge validation note: at that time only source edits had been made. PR #249 later merged into `main`; the merged group membership/order state and subsequent verification boundary are recorded in the newer checkpoints above. Remaining V2 work continues from the current mainline roadmap.

---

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

## 2026-12-22 — Latest-main integration and Q3 reference

- Preserved the previous excellent reference checkpoint as `baseline/Q3-reference-2026-12-22` at commit `da2f7cf7dc89603e310d6b1887b39ad0d3c72fdb`. This branch is a read-only rollback/reference point; Q1 remains preserved separately.
- Ported the still-missing PR #230 behaviors onto current `main`: per-surah fallback for incomplete offline catalogs, direct transition to Quran View after saving a Quran plan item, tap-anywhere dropdown opening for Surah/Juz/Hizb fields, explicit Juz expand/open labels, and direct ayah share actions from the medallion/share icon.
- Kept newer mainline behavior where it supersedes the old PR: requested share-text syntax and optional source/license attachment remain authoritative; no old PR code was copied over those newer paths.
- Working branch: `fix/q3-latest-main-quran-dailyplan-2026-12-22`. Source changes are committed; no tests have been run and no APK has been built yet.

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

## 2026-12-22 — Build 20 verification gate

- Current source: `main`; user-facing source fixes are present through `e8d4f38df032d52cfc4a10aa746f87a985e09c60`; current documentation/release head is being advanced for Build 20.
- Exact-head quality workflow #51044987805 passed: unit tests, Kotlin debug/release compilation, Android test-source compilation, and debug/release lint. The workflow ran on `558188e580f78394569a4c30d5e4509cd0ce6cc0`; no APK was produced by that verification run.
- Build number reserved as 20; version remains `0.3.0-dev`; package ID and signing certificate remain unchanged.
- Source fixes: remove Hizb header badge; put Juz/Hizb on one non-wrapping footer row; 3D page-number card harmonized with Surah frame; remove 3D ayah medallions; exact Quran share syntax; repeatable next-ayah selection; one-line selection count; scrollable share studio; centered, content-sized share image; Quran saved-items list in Create editor with show/hide.
- Daily Plan View → Surah → Mushaf crash is still unverified. The V2 handoff is guarded/logged, but the reader runtime failure after mounting is not declared fixed. Emulator/device acceptance is required.
- Next gate: run emulator instrumentation and produce Build 20 only if the workflow gates pass. Then verify the View → Surah path on the user's device. Q1 remains untouched.

---

## 2026-12-22 — Post-Build 19 acceptance corrections

- Current source checkpoint: `main` at `48fd52264ac9d2fe1ec8f6127e40bb0b1994be41`.
- Quran reader: floating/header Hizb badge removed; Juz and Hizb share one non-wrapping footer line; page number uses the raised 3D card matching the Surah frame; ayah-number 3D medallion is disabled.
- Sharing: text uses `{آية القرآن} [اسم السورة : رقم الآية]`; long-press menu can add the next ayah repeatedly; selected-state text is constrained to one line; customization panel scrolls; share-card content block is centered and its height remains content-driven.
- Daily Plan V2: the existing Quran surah/wird list (Quran-axis items only, with routine/one-time labels) is now shown inside the Create editor behind an expand/collapse control instead of outside the editor.
- User-reported crash remains an open acceptance defect: choosing a Surah from the View workspace opens the Mushaf and then the app stops. The V2 handoff now validates the session, logs handoff exceptions, and returns to the plan on a caught failure; this does not prove a reader/runtime crash is fixed.
- No APK was built from this checkpoint. Build 19 predates these source changes and must not be used to judge them.
- Required next gate: exact-head Kotlin/unit tests, Android test compilation and lint; then install and verify the new source on the user's device. Physical-device acceptance is still pending.

---

## 2026-12-22 — Build 19 user-acceptance repair batch

- Latest `main` head: `e8d4f38df032d52cfc4a10aa746f87a985e09c60` (Q2; Q1 untouched). The last source-behavior change is `6c530c5337bde3ebd9ac96fd4873c4b0444c403d`; later commits are verification marker and single-ayah preview correction.
- Mushaf header: removed the floating Hizb badge and removed the Hizb label from the upper Juz card.
- Mushaf footer: Juz and Hizb now share one wider, single-line card; page number now has a raised 3D card matching the surah/Juz visual family. The 3D ayah-number overlay and its settings UI were removed; native verse numbering remains.
- Ayah selection: the next-ayah action is explicitly an add action and can be repeated; selected count/actions are constrained to one horizontally scrollable line.
- Text share: long-press and selection share use the requested `{ayah text} [surah : number]` format; optional Quran text can be omitted while the reference remains.
- Share studio: customization dialog is vertically scrollable and selected ayat are previewed above the options. The renderer already computes image height from content (minimum template height plus required content height); this remains in place.
- Daily Plan V2 creation: the surah/Quran-items list now reads all saved Quran rules, not only items projected on the currently selected date, and has a clear show/hide control.
- Daily Plan → Mushaf: guarded synchronous session/route handoff failures, retained the plan on failure, and added an error log. This is not proof that the reported post-open device crash is fixed; physical-device retest and stack trace remain necessary if it persists.
- No APK was built in this batch. Build 19 remains the last installable artifact; exact-head source verification is pending. Do not claim device acceptance.

---

## 2026-12-22 — Build 19 verified checkpoint

- Source of truth: `main`, commit `f40d59e23613ef31cd7f9857c08b0b19909ab350`.
- Build 19 APK-only workflow #51033612975 completed successfully on this exact source head. Assemble, stable signing-key check, package/version/signature verification, and artifact upload all passed.
- APK identity: `ai.bfb.azkar.debug`, version `0.3.0-dev`, build `19`; signing certificate SHA-256 remains `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`.
- Artifact #17536488371; APK SHA-256 `db3ab6f2d8c2ca193bd58c469604986de1df181f229aeae31a6f69764bc112b6`.
- Source-level work in this pass is complete: tafsir validator correction; QVP-aligned 3D ayah markers and settings; long-press Share/Listen/Note; player reveal/hide gestures; Juz/Hizb 3D header; share text/image controls and content-driven image sizing; no circular image ornament; surah/ayah reference retained; consistent preview/direct/ZIP customization.
- Build is verified, not device-tested. No automated tests or emulator tasks ran. User acceptance remains open for install, visible Mushaf page, tafsir package installation, player gestures/controls, marker settings and share output.
- Q1 remains preserved; no Q1 changes. No new source paths were added.

---

## 2026-12-22 — Q2 final source pass (build validation pending)

- Added a raised 3D ayah-number medallion overlay using QVP's own ayah-mark geometry and live page line transforms; it follows the native page rather than estimating verse positions.
- Added independent enable/disable and depth controls in Mushaf reading appearance settings; the existing color palette still controls marker color.
- The overlay refreshes after page changes, layout changes, zoom/pan gestures and settings changes, and reuses drawing paints to limit per-frame work.
- Share-card height now grows or shrinks with actual content within a template-specific minimum, instead of retaining the old fixed poster height.
- Removed the remaining circular ornament from the share image. Text export always includes the surah/ayah reference even when Quran text is unchecked. Multi-image ZIP export now uses the same selected background/font/frame/ornament customization as preview and sharing.
- Latest source head is being validated with the signed Build 19 APK workflow. No device acceptance is claimed until installation and interaction checks are performed.

---

## 2026-12-22 — Quran reader/share repair pass (Q2; source only)

- Latest work is on the existing `main` branch; Q1 baseline remains untouched. No new source paths or branches were created.
- Tafsir failure root cause found in the validator: it required the license review date string `2026-12-16` inside each package LICENSE.txt, while the existing package generator does not embed that review-date literal. Removed only that non-source requirement; pinned archive SHA-256, source/license identity and URL, manifest metadata, per-surah checksums and coverage validation remain.
- Reworked the existing long-press ayah dialog into three 3D actions: Share, Listen and Note. Listen reveals the existing Quran player and starts the selected ayah.
- Existing QVP page surface now observes vertical swipes without consuming them: swipe up reveals the player; swipe down hides it. The reader row retains remaining height when the player is hidden.
- Replaced the plain Juz/Hizb label in the text-reader header with a compact 3D card using the existing reader appearance controls.
- Unified text/image share selection in the existing share dialog. Content toggles cover Quran text, translation, local tafsir and word meanings; image mode retains existing template choices and preview. Quranic text uses `﴿ ﴾`; the reference follows as `(سورة الاسم: رقم الآية)`.
- Image renderer removes the lower ornamental circle, sizes height to content, and wraps translation/tafsir publisher metadata within the frame. The existing share studio also exposes four background presets, font scale, frame thickness and the top-ornament toggle; preview refreshes after committed adjustments.
- Remaining: 3D treatment for the in-page ayah numeral and its independent settings control; exact-head compile/source validation and device acceptance for gestures, player, sharing and tafsir installation.
- No APK build, automated tests, emulator or device validation performed in this pass.

---

## 2026-12-22 — Daily Plan V2 Quran consolidation and APK request

- Current source of truth: `main`; pre-consolidation source head `58d01a4a357156c74da4a7f8d8bf2a4b5016255d`. Q1 remains preserved at `baseline/Q1-build19-9517fa5`.
- The Q2 Quran-reader repair branch is an ancestor of current `main` (main is 51 commits ahead; no Q2-only commits remain to merge). Keep Q1 baseline unchanged.
- Daily Plan V2 Quran authoring uses one editor for routine and one-time entries: daily/weekly/monthly/yearly recurrence, selected weekdays/month days, optional end date, optional time, Surah/Juz/Hizb/page-range targets. The V2 repository persists routine and one-time rules separately.
- Surah selection is an inline searchable list (name or number) rather than a popup nested in the dialog. Quran package decode and target-page resolution run on IO, not the UI thread.
- Removed the unused duplicate standalone `QuranWirdScheduleEditor.kt`; removed its orphaned imports. The Daily Plan V2 Quran authoring path remains.
- Source commits: `394c7a900a6d70c8c61364dfa91f2ba41d3d49f1` (remove obsolete imports), `b6b4b23b6eec5408a3f7ffa1d460e7d34bbcd36c` (remove duplicate editor). Build request is attached to the final handover update.
- APK requested by user. Await Build 19 APK-only Actions result on the final `[build-apk]` commit. No tests/emulator/device acceptance are implied by APK assemble.
- Preserve application ID `ai.bfb.azkar.debug`, VERSION/BUILD_NUMBER and stable signing identity. Q1 baseline is not overwritten.

---

## 2026-12-22 — Q1/Q2 Quran reader recovery (source repair; no APK)

- Q1's retained Actions artifact is #17480412993 (`azkar-build19-debug-apk`); Q2's earlier artifact is #17515463803. Neither artifact was rebuilt or replaced during this repair.
- Native QVP long-press now resolves the first selected word when QVP reports a multi-word/whole-ayah selection, rather than requiring exactly one selected word. Both native view creation and update callbacks use the same behavior.

- Q1 is preserved at commit `9517fa5b365d3b06b4bd71d64746455387adbff0` on `baseline/Q1-build19-9517fa5`; its Build 19 workflow run #50901171493 succeeded. Do not rewrite or delete this baseline.
- Q2 is the updated Build 19 source at `2582d79ea1b72ba0ab362bbbbeb182d12df0dcc3` (workflow #50984958956); the current main documentation head is `f1ec2dff0b61d83ce368ff462e919abd52194940`.
- Active repair branch: `fix/Q2-quran-reader-recovery`; latest repair branch head: `4408bb345462df4bd5eddee85afa0bd8312e9e11`.
- Quran page loading now probes the selected page directly instead of requiring both page 1 and page 604 to exist before any page can render. This prevents a missing endpoint page from suppressing a valid current page.
- The media player is gated by an explicit Listen action from the ayah long-press menu, remains in the reserved area below the page, and can be disabled in Quran appearance settings. Its controls are compacted.
- Quran appearance settings now persist independent switches for the page card, Quran-text card, Surah-name card and media player. The ayah action dialog is scrollable so its complete action list remains reachable.
- Source review only. No APK, tests, emulator or physical-device validation was run. Package ID, VERSION, BUILD_NUMBER and signing identity are unchanged. Device acceptance remains open.

---

## 2026-12-21 — V2-only Daily Plan runtime cutover (merged)

- Runtime cleanup merge commit: `94c05001453b57750c97fd92d7ab8b542ab8061f`; PR #228 merged by squash from base `5c0c46aed5fa574f6a0623a1091d7ae2adcf4e05`.
- Cleanup PR: [#228](https://github.com/Mohammedazizhedia/Azkar/pull/228) merged; no active cleanup branch remains.
- The app now exposes only the V2 daily-plan workspace: the old dashboard composable and navigation route are removed; the home summary reads V2 projections/progress; notification deep links resolve V2 projection IDs; reminder scheduling and receiver validation are V2-only; Quran widget progress reads the V2 projection-scoped page ledger.
- Removed V1-only calendar provider/month source and the obsolete V1 closure coordinator with their isolated tests. The V1 dashboard UI tail was removed from `DailyPlanDashboardScreen.kt`; its remaining task/store model is retained solely as a read-only historical migration source.
- Legacy source records, migration fingerprints/journal/readback, and old closed-day archive compatibility are intentionally retained to protect existing user data. They are not an app-facing fallback or an editable V1 route. No user data was deleted or rewritten.
- Visible V1 labels and fallback entry points were removed from the V2 workspace and active reminder/closure messages.
- Source inspection only. No tests, APK build, emulator, or physical-device validation were run. Package ID, VERSION, BUILD_NUMBER, and signing identity were not changed.
- Next: continue V2 feature closure and gather the remaining user observations before one requested APK.

---


## 2026-12-21 — Existing Mushaf settings hub and page-layout repair

- Latest main: `f89a69304c58716de29f41347036bdc1172c7d64`.
- PR #214 merged: extended the existing `QuranReaderScreen.kt` Mushaf settings dialog with direct access to the already-existing page identity/ornament editor, difficult-word colors, tafsir selection, download center and recitation picker. No replacement screen or new source file.
- PR #215 merged: corrected the reader Row hierarchy. The Madinah image-page branch had been nested inside the text-reader container; its `Modifier.weight` was therefore outside the RowScope and the image-page branch could be skipped when the study pane was closed.
- Build 18 attempt #50848695285 failed at Kotlin compilation on `QuranReaderScreen.kt:892` because of that RowScope error. A fresh Build 18 attempt #50849938736 is running on the corrected main commit.
- Release identity remains VERSION `0.3.0-dev`, BUILD_NUMBER `18`, application ID `ai.bfb.azkar.debug`, and the existing pinned signing certificate. No emulator or test suite was run.
- Device acceptance remains open. The existing dialog links are restored, but the full approved per-element customization design (surah title/number, ayah marker, index and juz ornaments/colors) is not yet complete or accepted.
 
---

## 2026-12-21 — Build 17 final return-route correction (active PR #212)

- Latest main base: `89c9593b59514e2ed4367002606b5a3805f4a8c4`. Build 16 V2 legacy-date authoring repair is merged in commit `533d7d2738255ddd2cc5c96033dab692bf0448e2`.
- Build 16 APK-only run #50815544347 succeeded on commit `533d7d2738255ddd2cc5c96033dab692bf0448e2`; artifact #17442459580 (`azkar-build16-debug-apk`). It is an intermediate artifact, not the final requested APK: source review found the legacy-plan Back action did not return to the originating V2 date.
- PR #212 adds a dedicated return flag: opening the preserved V1 plan from V2 and pressing Back returns to the same V2 date. Normal V1 entry/back behavior remains unchanged.
- Build 17 is the final candidate after PR #212 merges. VERSION `0.3.0-dev`, BUILD_NUMBER `17`, application ID `ai.bfb.azkar.debug`, stable debug signing fingerprint unchanged.
- The V2 fallback repair never auto-migrates or overwrites V1 data. Corrupt/mismatched/incomplete migration payloads remain fail-closed.
- 201 branch refs were reviewed; old refs remain preserved, no branch history was deleted. `quran-content` remains a separate content-publishing source. Latest mainline cleanup removed the temporary Build 16 archive-index files; do not claim those files are present.
- No emulator or test suite has been run. Build 17 must pass APK assemble/package/version/signature verification.
- Device acceptance remains open: today's V2 Create/View, return from legacy plan, visible Mushaf page, reader session/counters and phone/tablet layout.

---

## 2026-12-21 — Build 16 V2 legacy-date authoring repair (merged)

- Latest main base: `0e16489fb94493cb52774bdd66a0fc4b8760b951`. Build 15 PR #209 and duplicate-handler cleanup PR #210 are merged.
- Build 15 APK-only run #50813271412 succeeded; artifact #17442938905; APK SHA-256 `d4697d41fe7ba32dea37f57e82268da792ab4ad26e11493f5b6c15f8eb1a5aa6`. It is an intermediate build, not the final requested APK, because the V2 legacy-date authoring gate was still open.
- Root cause of "today is empty / cannot create or view": `DailyPlanVerifiedMigrationReader` returned `LegacyFallback` when V1 data existed without an exact-date verified migration journal. The V2 presentation then hid Create / View / Achievement and exposed only the legacy-plan button.
- Build 16 repair: preserve V1 data and its fallback route, but expose an independent V2 projection and all three V2 workspaces for safely unmigrated legacy dates. The UI labels the old plan as separately preserved; no automatic migration or overwrite occurs.
- Corrupt data, mismatched dates, incomplete staged migration payloads and fingerprint conflicts remain fail-closed.
- Active integration: Build 16 legacy-date authoring repair is merged to `main`; no separate archive index is required.
- Release identity: VERSION `0.3.0-dev`, BUILD_NUMBER `16`, application ID `ai.bfb.azkar.debug`, stable debug signing fingerprint unchanged.
- No emulator or test suite has been run. Build 16 must pass the APK-only assemble/package/version/signature gate before delivery.
- Device acceptance remains open: visible Mushaf page, same-date plan creation/view, separate legacy access, correct adhkar reader/counters and phone/tablet layout.

---

## 2026-12-21 — Build 15 merged checkpoint

- Base: latest main `d5d681c4aedbbe1ff23e69124bd7ce3d0d5d2e10`. Build 14 remains available from run #50810190902, artifact `17442310639`, SHA-256 `72eed2d68283d8e2a6e97fff1d48e935fac4c16762885ec5b9e56169556d11e0`.
- Confirmed the single Android system-Back handler for the Adhkar shelf: Back follows the same hierarchy as the toolbar arrow, returns from a dhikr list to its subgroup, then from subgroup to collection, and returns correctly to the originating Daily Plan V2/legacy plan/prayer session. PR #210 removed the duplicate handler introduced during consolidation; the original handler remains.
- Added safe editing of an adhkar's plan period. When moving one item from a multi-item rule, only that item is split into a new rule; siblings remain in place and the moved item's canonical ID and completed count are preserved. Closed-date mutation protection remains active.
- Daily Plan previous/next day actions now synchronize selected date with calendar focus/month; scheduled times display AM/PM.
- Quran wird time field opens the 12-hour picker from the full field and displays AM/PM.
- Quranpedia tafsir download validation now uses streamed byte count and pinned SHA-256 without requiring HTTP Content-Length. Tajweed mismatch diagnostics show expected/actual fingerprints; strict digest validation remains.
- IBM Plex Sans Arabic is the default UI font; Readex Pro remains selectable and Amiri Quran remains dedicated to Quran text.
- Release identity for this follow-up: `VERSION=0.3.0-dev`, `BUILD_NUMBER=15`; application ID and stable debug signing certificate are unchanged.
- Build 15 APK succeeded in Actions run #50813271412 on source SHA `1f4a7b9ffc0762ac784622385c2c74f556af45e6`; artifact #17442938905 (`azkar-build15-debug-apk`) contains `Azkar_v0.3.0-dev_build15_debug.apk`. APK SHA-256: `d4697d41fe7ba32dea37f57e82268da792ab4ad26e11493f5b6c15f8eb1a5aa6`. Verified package `ai.bfb.azkar.debug`, version `0.3.0-dev`, build 15 and signing certificate SHA-256 `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`. Build succeeded; no tests or emulator ran. Device acceptance remains open; no 100% runtime claim until actual device review.

---

## 2026-12-21 — Current main: Daily Plan and Mushaf repair batch

- Code merge commit: `aefa8dd43a5bbd06a8973430797a9f2656ffeefa`; PR #206 and compile follow-up PR #207 are merged. Earlier PR #202 (Mushaf package refresh) and PR #203 (immersive adhkar chrome) are also merged. Superseded PR #204 was closed and not merged.
- Mushaf: all entry points now clear competing full-screen routes; verified page images are sufficient even when optional letter layers are unavailable; page download completion refreshes the reader inventory.
- Daily Plan today: verified migration fallback remains non-destructive; its action opens the exact selected date in the legacy dashboard and clears overlapping routes, so saved tasks and add/edit controls are reachable.
- Adhkar reader: plan placements identify displayed cards; canonical dhikr IDs own date-scoped progress and counters. Session order is preserved, counter updates/undo use canonical keys, and the session hides dashboard/management chrome.
- Counts/layout/schedule: duplicate completion checkbox removed; repetition counter is the completion source. Missing/non-positive count defaults to 1; explicit selectable options and plan overrides are retained. Compact toolbar stacks; morning/evening/sleep settings use explicit clock pickers.
- `VERSION=0.3.0-dev`, `BUILD_NUMBER=14`; application ID and stable debug signing identity unchanged. Build 14 run #50810190902 completed successfully: APK assembly, package/version/signature verification, and artifact upload all passed. Artifact ID `17442310639`; APK SHA-256 `72eed2d68283d8e2a6e97fff1d48e935fac4c16762885ec5b9e56169556d11e0`. No tests or emulator. Do not distribute Build 13 as current.
- Device acceptance remains open: actual Mushaf page, today's plan view/add/edit, immersive adhkar order/counts, and tablet/phone layout must be confirmed on the user's device before claiming 100% runtime acceptance.

---

## 2026-12-21 — Close Daily Plan V2 and Mushaf regressions (active branch)

- Branch: `fix/daily-plan-v2-structure-and-selection-2026-12-21`, based on main after PR #190.
- Daily Plan V2 now routes each saved V11 adhkar record through the shared `DailyPlanDhikrCard` / ordinary `DhikrCard`, with the same font, spacing, radius, verification color, and motion settings as the ordinary group reader. Date-scoped V2 repetition actions remain connected to the V2 progress ledger; member completion remains a separate control.
- V11 picker preselects placements already present in the selected date projection. Existing placements are shown as saved; only newly selected placements are passed to additive `addRules`, so saved rules are not resubmitted or overwritten.
- Mushaf frame rendering remains disabled in both reader paths; the reader menu exposes direct Mushaf settings access, including when reader chrome is hidden.
- Orientation is now scoped to the Mushaf reader only; the rest of the app retains the device's original orientation.
- PR #191 merged to main at `fab5bd8a6ab0032aac39630fea51b5138ac57700`; compile follow-up PR #192 merged at `c7f1f7cc02a04b6e2990f3685652212b2e862a98` to add the missing `FontFamilyChoice` import. Build 13 APK-only run `50777926305` is pending/running on the final main commit. The earlier run on the pre-import commit is superseded. No emulator or test suite requested or run.
- Remaining device acceptance: confirm one frame-free portrait Mushaf page and reachable settings; confirm Daily Plan morning/evening groups use the ordinary adhkar cards; reopen V11 picker and verify existing checks plus append-only additions.

## 2026-12-21 — Daily Plan V2 adhkar rendering and workspace consistency (active)

- Follow-up branch: `fix/daily-plan-v2-adhkar-reader-consistency-2026-12-21`, based on current main after PR #185.
- V2 selected adhkar now render their full Arabic body using the same Quran/adhkar text normalization and reader-scale typography as the ordinary adhkar reader.
- The renderer resolves the canonical record when the V11 package is available and falls back to the immutable body/benefit/source snapshot stored on the plan item when the package lookup is unavailable; it no longer depends on the currently installed draft package to display saved text.
- Dhikr member resolution also includes the singular legacy dhikr ID, preventing valid saved items from disappearing from the V2 reader list when the plural list is absent.
- Create / View / Achievement workspace selectors and the View / Achievement subselectors now share the same Emerald Sanctuary segmented-card treatment.
- Pending: review/build from this exact branch, merge, then verify the selected adhkar text and the three workspaces on the user's device. Full visual acceptance is not claimed before device review.

## 2026-12-21 — Daily Plan, Mushaf and Settings recovery (active)

- Repair branch: `fix/daily-plan-mushaf-settings-recovery-2026-12-21`; PR #185 merged to main at `1f6a246884ad7579298cd6a82d1428966ac19ebb`, based on PR #184 merge `b018554474421e479d9558541bc9b39d1e6aeac1`.
- Daily Plan V2: replace the duplicate per-item missing-count prompts with one numeric field that applies only to selected V11 placements without a numeric source default; source-defined counts remain unchanged. Existing explicit overrides are preserved when editing.
- Preserve V11 collection placement when creating mixed selections: Morning stays in Morning, Evening stays in Evening, after-prayer adhkar are placed through the day, and the editor's chosen period applies to General items.
- After saving new adhkar rules, the existing V2 screen switches directly to the Adhkar View workspace and refreshes the date projection.
- V2 View: restore the approved matte emerald/gold card treatment on each projected plan item without changing rule/progress stores.
- Mushaf: request layout + redraw after the QVP native page view attaches/updates; guard native view initialization/update failures with a visible Arabic fallback instead of an empty white surface.
- Settings: remove content-size animation from the dialog and explicitly apply RTL to its dialog composition to prevent layout-direction/size shifts.
- Scope boundary: no V1 store changes, no data migration, no package/signing/version changes. No emulator or test suite run. Build 13 APK-only run `50762691102` is assembling the merged commit; device acceptance is still pending, so do not claim the blank Mushaf is resolved until the device shows the actual page.
- The approved V2 visual contract remains broader than this repair batch; this batch restores card-level presentation and closes the immediate usability regressions, not the full eight-configuration visual acceptance gate.

---

## 2026-12-21 — Daily Plan V2 four-point closure pass (source-only)

- Branch: `fix/daily-plan-v2-four-point-closure-2026-12-21`, based on main `58abddd3062fc480f86550dafe8904e72df93f63`.
- Save/readback: rule bundle, date-progress snapshot and date-scoped Dhikr counter now verify persisted data before returning success; typed prayer ledger already verifies canonical readback.
- Progress: V2 daily view now exposes date-scoped Dhikr repetition controls; member selection remains separate. Built-in prayer completion reads/writes the typed V2 prayer ledger; Quran progress remains keyed by date + projection ID.
- Lifecycle: selected-date navigation, operational-date refresh, month calendar, recurring projection, immutable V2 close/archive and open/closed Achievement aggregation are already present in source.
- Migration: per-date V1 dry-run/fingerprint/staging/journal/readback/verified-reader safeguards are present. V1 source remains intact; global retirement/cutover is intentionally blocked pending device parity, rollback-window review and explicit approval.
- No tests, emulator, APK or physical-device validation were run. Source-level only. See `docs/daily-plan/V2_FOUR_POINT_CLOSURE_2026-12-21.md`.

---

## 2026-12-21 — Penpot V2 screen implementation pass (PR #179 merged)

- Active branch: `design/penpot-followup-mainline-2026-12-21`, based on current main `58abddd3062fc480f86550dafe8904e72df93f63`. PR #179 merge commit: `79b154242158e2a0230ee9f7aecb21cdebfb1e1e`.
- Applied the canonical Emerald Sanctuary semantic colors, default dark theme, 16dp/20dp card radii and matte geometric canvas.
- Home reordered to progress-first; morning and Quran quick cards lead into the next-prayer card, with evening/activity access retained.
- Daily Plan progress hero and selectable seven-day achievement calendar now follow the Penpot hierarchy.
- Adhkar Management hub now follows the V11/group/matrix/count/review action hierarchy; the existing membership matrix and revision workflow remain the underlying behavior.
- Settings now has the Emerald Sanctuary hero and shortcuts for Home appearance, Quran reader settings, curtain/bubble, saved accent colors and local content revision history. Up to eight saved accent colors persist locally.
- Quran now defaults to portrait; optional landscape is a persisted setting. Existing reader content, pure-white page and approved independent ornament are preserved.
- Prayer follow-up now includes a Saturday-first Hijri/Gregorian month grid, date jump, row-to-date navigation and confirmed per-prayer ±30-minute correction applied to both manual and calculated schedules.
- Remaining: whole-app encrypted backup (current local revision shortcut covers content revisions only), hosted Penpot workspace import, Qibla card comparison, and phone/tablet visual acceptance.
- No tests, emulator, APK or physical-device validation were run, per user instruction. This branch is source-level work, not device-validated.
- PR #179 merged to main at `79b154242158e2a0230ee9f7aecb21cdebfb1e1e` with `[skip ci]`; no tests, emulator or APK were run. Remaining gaps stay open as separate follow-up work.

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

2026-12-19 — Penpot handoff and Emerald Compose integration merged

- PR #165 merged to `main` at `171df9f0a8403111963220c2823c29851b646097`; repository-side Penpot SVG/component/tokens handoff is present. Pure-white Mushaf token is `#FFFFFF` in shared, light and dark tokens and both SVG sources. The Penpot workspace import itself is not claimed.
- PR #166 merged to `main` at `c25b46c72d395152e52366e76261815c5ad72021`; initial Android Compose integration adds the Emerald geometric home background and matte/opaque defaults while retaining the explicit glass preference. Existing saved `glassEnabled=true` values are not forcibly migrated.
- Exact-head PR checks for both branches passed Kotlin/unit tests, Android test compilation, Kotlin compilation and lint; stable Debug signing-key verification passed. Instrumentation and APK jobs were skipped on these PR events. No APK was built.
- Remaining design acceptance: apply and visually verify Penpot spacing, typography, cards, dividers and controls on Quran Reader, Daily Plan, Adhkar Management, Prayer and Settings in light/dark and phone/tablet layouts; verify optional glass and pure-white Mushaf behavior on device.
- Next gate: complete those screen integrations and visual/device acceptance, then run full main/release verification. Build APK only after design acceptance is complete.
---

## 2026-12-19 — Build 13 emulator runner correction

- The first serialized TCG smoke run booted Android but failed before executing tests: AGP could not start its EmulatorConsole connection; report showed 0 tests and instrumentation process crash. Do not classify this as an application test failure.
- Replaced the AGP `connectedDebugAndroidTest` invocation with explicit ADB installation of the app/test APKs and `am instrument` execution. The runner requires a successful test-count summary and rejects instrumentation failure markers.
- Build 13 release workflow is being retriggered from main after this CI-only correction. No APK is ready until the full suite and pinned signing/package checks pass.

---

## 2026-12-19 — Build 13 candidate from merged V2 main

- Main baseline: `dfcf9fe458476d9b9a3076b39f9f4f3692663fc8` before this release-candidate checkpoint.
- Merged after exact-head Kotlin/unit-test, Android-test compilation, lint and stable signing verification: PR #153 (resumable offline recitation library), #155 (offline tafsir/difficult-word packages and reader refresh), #156 (V2 achievement validation and daily-plan frame removal), #158 (canonical Hijri offset migration), #160 (Mushaf paper + Adhkar bubble motion/sound settings), and #154 (V2 status/roadmap documentation).
- The merged Mushaf changes default printed pages to pure white, migrate unsupported legacy paper choices safely, and persist supported paper settings. Bubble settings now expose motion enable/disable and saved sound behavior for chain appearances; reading expansion pauses bubble drift.
- PR #157 was closed without merge; its Maven mirror/retry work is present in the merged Android CI configuration. PR #161's CI-only follow-up is still open; the POSIX runner, serialized emulator gate, release-only full instrumentation suite, and APK gate are already on main through the merged branches.
- PR #159 remains open and unmerged because its old branch conflicts with the updated main. It contains Penpot-ready SVG/tokens and handoff documentation only; it is not app runtime code and is excluded from this APK.
- Candidate metadata is `VERSION=0.3.0-dev`, `BUILD_NUMBER=13`. This commit triggers the release-candidate workflow from main. No APK is considered ready until the full Android instrumentation suite, stable signing check, APK assembly, package/version checks, and artifact upload all succeed.
- Physical-device acceptance (Huawei MatePad/Android phone), actual offline package install/playback, and Penpot import/native visual acceptance remain separate follow-up gates; CI success does not claim those device/design checks.

---

## 2026-12-19 — Quran/settings/Wird integration merged (PR #146)

- PR #146 merged to `main` at `47d0f8bc286a40b5376de314004a5f3d9ae3be49`; PR #147 (opaque Adhkar management surface) is also merged.
- Exact-head PR verification run `50478854124` passed: stable Debug signing-key verification, Quran.ws QVP data-v0.7.0 validation, Tanzil source-package validation, unit tests, Android test compilation, Kotlin Debug/Release compilation, and Debug/Release lint. The APK job is intentionally skipped on pull-request events. Post-merge main verification run `50479856958` is running separately.
- Quran Tajweed uses the QVP engine with all 604 QVL letter layers and the official Dar al-Ma'arifa QTD1 v0.3.0 scheme; the reader applies letter-level styles only after matching data is installed.
- Four licensed/attributed Quranpedia tafsir archives are built, SHA-256 verified, and published on `quran-content`: Al-Baghawi 6,236/6,236; Al-Sa'di 6,236/6,236; Al-Tabari 6,236/6,236; Ibn Kathir (Dar al-Kutub edition) 6,228/6,236. The eight missing Ibn Kathir ayahs are explicitly listed in the catalog; reader lookup falls back to the live source for uncovered ayahs.
- The app now has a WorkManager installer, private atomic package store, lazy per-surah lookup/cache, selected-edition reader integration, and online fallback. CI validates compilation and tests; actual in-app download/install/offline playback still needs device acceptance.
- Settings remains on the current destination; global repetition fallback migrates legacy 33 to 1 once; Mushaf paper chips show real samples; Quran Wird supports canonical surah selection, clock picker and daily/weekly/monthly/yearly recurrence with future-date sequential projection.
- Build 12 remains the previous artifact. Build 13 is the next update-compatible candidate using the same pinned Debug signing certificate; no Build 13 APK is claimed until the main build workflow succeeds.
- Still open: full 114-surah reciter offline library manager (pause/resume/delete/offline playback), editable layer-rich Figma handoff, and physical-device acceptance on Huawei MatePad/Android phone. Do not mark these complete without evidence.

---

# 2026-12-19 — Quran focus reader refinement (PR pending)
- Quran reader now has one default focus-reading surface with no alternate full-toolbar reading mode.
- Reader actions/settings moved into the compact upper-right hamburger menu; top metadata shows Juz on the right and Surah on the left; page number remains in a small footer.
- Pinch zoom scales the page and reveals the optional ornamental frame only after zoom-in; ordinary reading keeps the frame hidden and the page area maximized.
- Android Back exits the Quran reader. Exact-head CI and device acceptance remain pending; no build or merge is claimed.

---

## 2026-12-19 — Daily Plan input, stability and Quran download reliability (PR pending)

- Source base: `main` at `e89dd6abae11bf0188aa124ed61b0461370d6268`. Work is isolated on `fix/daily-plan-date-time-and-quran-download-ux-2026-12-19`.
- Daily Plan adhkar, Quran and prayer-goal editors, plus task editing, now accept typed time input as well as an explicit native time-picker action. Arabic/Persian digits are normalized; both `HH:mm` and compact `HHmm` are accepted. Routine end dates remain manually editable and now also have a calendar-picker action. Missing execution time is explicitly optional and does not block a valid save. Task-detail editing in the dashboard also has a time picker.
- Root cause of periodic V2 plan flicker: the operational-date polling coroutine incremented the projection refresh token every 60 seconds even when the operational date had not changed. It now refreshes only on an actual operational-date change (or the selected date transition).
- Quran offline package verification pins were stale versus the published artifacts. Updated Quranics v5 word-meaning SHA-256 to `4eeb3f8fd8457e83bd669c981d4c52d67db098f924a473b17d7038e83c63d748` and QuranEnc Al-Muyassar v1.0.1 SHA-256 to `0cd9df4eab11564531a4b831ab9e08cd6ad78a274e2855eb52dfeb2ad7f6613f`, matching the corresponding reports published with quran-content commit `5bfce84a4f8bbf616a3f8eb3b316ac039b2513aa`. Package sizes remain unchanged.
- The reader no longer presents raw Quranpedia GZIP dumps as in-app installers. It directs users to the Download Center for the currently supported, verified offline packages. Al-Sa'di, Al-Tabari, Ibn Kathir and Al-Baghawi remain online/source-only until their own licensed package, installer, store and reader integration are implemented.
- The entire Quran page area behind the ornamental frame is now opaque white; the frame remains an independent overlay and does not tint the Quran paper.
- Added unit coverage for Arabic/Persian digit normalization and compact time input.
- Verification status: source changes committed to the work branch; exact-head CI and device acceptance are pending. No merge or new APK is claimed.

---

## 2026-12-19 — V2 integration checkpoint and Build 11

- PR #139 was merged into `main` after exact-head Android Verification and Release Candidate run `50441366596` passed. Merge commit: `4f92460b2378567b07d44923bdd5c9c593b5877f`.
- The passing run completed stable Debug signing verification and Kotlin/unit tests, Android test-source compilation, Kotlin compilation, lint, and Quran source-package validation. Its APK job was skipped because it was a pull-request event.
- Build 11 is being produced from the merged V2 main line using the existing pinned Debug signing certificate. This build does not imply physical-device acceptance.
- Quranpedia live meanings/tafsir embeds and download links are present. Offline meanings/tafsir installation is NOT complete: the current GZIP links do not install data into Azkar; the tafsir decoder is not wired to a downloader/store/reader; whole-page difficult-word highlighting only works when verified word records are already in the installed Quran package. No dataset alignment or full coverage is claimed.
- Quran multi-ayah image/text sharing and six templates are implemented, but physical share-target/device validation remains outstanding. Translation/tafsir overlays, style presets, and long-selection pagination remain follow-up work.
- Figma source-layer extraction and editable design-to-Compose handoff are blocked by the connected Figma Starter monthly MCP call limit. The screenshot audit remains documentation only; no claim of editable Figma import is made.
- Physical acceptance on Huawei MatePad and Android phone remains outstanding and cannot be inferred from CI.

## Quran share implementation checkpoint
- Reader selection mode now offers separate image sharing and plain-text sharing for selected ayahs, alongside the existing add-to-Azkar action.
- Multi-ayah image composition orders verses by surah/ayah and labels each boundary; existing six templates remain available, including vertical 9:16 Story.
- Exact Quran strings are passed through unchanged. Translation is currently omitted from batch image composition rather than silently attaching only the first ayah's translation.
- Remaining: per-ayah optional translation/tafsir, style editor and saved presets, Save-to-device, multi-card pagination for long selections, and physical-device validation.
- No APK, merge, or CI success is claimed for this checkpoint.

## 2026-12-19 — Quran search/share checkpoint
- Active branch: `fix/v2-primary-ux-stability-2026-12-19`.
- Search now has a dedicated search-only Arabic normalizer for unvowelled input and common spelling variants; the exact source ayah string remains unchanged in results.
- Regression tests cover no-tashkeel queries, hamza/alif variants, alif maqsura/ya, ta marbuta/ha, tatweel and spacing noise.
- Sharing is not yet complete: current image rendering accepts one ayah payload and six templates. Multi-ayah image/text output, rich optional metadata, editor/preset persistence, and verified device save/share still need implementation and tests.
- No merge or APK is claimed. Exact-head CI and physical-device acceptance remain required.

## 2026-12-19 — Quran recitation and reciter integration
- Added deterministic timing-parser tests: the basmalah timing row (`ayah: 0`) is skipped, exact verse starts are returned, and missing verse timings throw instead of guessing.
- Added an Arabic MP3Quran reciter/riwayah catalogue in the Quran reader, with persisted selection and surah coverage validation.
- Added chapter streaming and verse-start seeking using the selected recording's published ayah timing endpoint. Tapping an ayah or word selects the playback target; the reader control starts from that ayah. Audio is streamed (not downloaded) and playback is released when the reader leaves.
- Source contract: the player now loads `/api/v3/ayat_timing/reads`, whose records provide the timing-read `id`, reciter `name`, `rewaya`, `folder_url`, and `soar_count`; the selected timing-read ID is passed to `/api/v3/ayat_timing?surah=&read=`. This deliberately avoids confusing the separate `/reciters` catalogue ID with the timing-read ID. If the selected read has no timing for the requested ayah, playback is refused rather than seeking to a guessed position.
- Added URL/coverage unit tests. Exact-head CI is pending. No APK is claimed.

## 2026-12-19 — Automatic difficult-word highlighting bridge
- Added a stable `QuranWordMeaning.qvpWordKey` identity (`surah:ayah:word-in-ayah`) and connected verified local word-meaning records to the native Quran.ws QVP page renderer.
- The QVP page now pre-highlights every `isDifficultWord` record on the currently displayed page using the user-selected highlight color; disabling the preference sends no keys. Both framed and unframed Mushaf rendering paths use the same key set. This is an end-to-end renderer bridge for records already present in a verified offline Quran package.
- Important boundary: the installed Quran text package currently does not automatically acquire Quranpedia meanings. The official source schema/importer and exact record alignment still need to be completed; no claim is made that all Quran words are already colored in the user's installed app.
- Added a focused domain assertion for the QVP word-key identity. Exact-head CI and device validation are pending.

## 2026-12-19 — Live Quranpedia ayah study integration
- Added an in-app official Quranpedia embed panel for the selected ayah, with native tabs for word meanings and the selected tafsir edition. Both tablet study pane and phone study dialog use the same live source panel.
- Tapping a Mushaf word with no installed local word-meaning record now opens the corresponding ayah study panel and applies the QVP selection highlight to the tapped word. This is tap-selection highlighting, not automatic classification of every difficult word.
- The selected tafsir edition maps to Quranpedia book IDs (Ibn Kathir 136, Tabari 4, Sa'di 3, Muyassar 2012). The source is live/online; no tafsir or meanings package is installed offline by this panel. Official embed documentation: https://api.quranpedia.net/embed-docs.
- Exact-head CI, Android device validation and pinned-key APK build are pending.

## 2026-12-19 — Quran word-meaning and tafsir source links
- Added visible official Quranpedia source download actions in the Quran reader for the word-meaning dump and individually identified tafsir dumps (Al-Baghawi #2, Al-Sa'di #3, Al-Tabari #4, and one named Muyassar edition #2012), plus the official full catalogue.
- Important boundary: these actions open the provider's external .gz files in the browser; they do not install them into Azkar. Difficult-word highlighting remains inactive until a licensed word-span dataset, importer, verified offset mapping and local store are integrated. Tafsir remains unavailable offline until its signed package installer and reader path are connected.

## 2026-12-19 — CI compile fix
- Diagnosed the previous Android verification failure: `DailyPlanDashboardV2Preview.kt` used `Modifier.size(...)` without importing `androidx.compose.foundation.layout.size`.
- Added the missing Compose import. The pure-white Quran page renderer change is in the same active V2 branch.
- Fix commit: `d631a78674506688a63ef56514e768330a788169`. Re-run exact-head CI and signed APK build are pending.

## 2026-12-19 — Pure-white Quran page surface
- Set the native Quran.ws Mushaf page renderer paper color to opaque pure white (`#FFFFFF`) at view creation and reassert it during Compose updates, independent of the app's light/dark theme. This changes the printed page surface only; surrounding app chrome and the independently configurable ornamental frame remain separate.
- Code commit: `eed20b7ee1b907c28760ae2dddb14308698ff84e`. Exact-head CI/build and device visual acceptance remain pending; no APK or merge is claimed.

## 2026-12-19 — Daily Plan and Prayer frame cleanup
- Removed the enclosing outlined frame from the V2 Daily Plan workspace; the screen now relies on the app surface and spacing rather than a large perimeter stroke.
- Refined the Daily Plan identity with a dedicated semantic plan icon, clearer title/subtitle hierarchy, and matching semantic icons for Adhkar, Quran and Prayer creation sections.
- Corrected the shared glass surface primitive so `borderWidth = 0.dp` truly omits the border modifier. This applies to Prayer dashboard cards that explicitly request borderless surfaces and removes accidental hairline outlines.
- Source change only at this checkpoint. Exact-head CI and visual acceptance on tablet/phone, light/dark remain pending; PR #139 is open Draft and unmerged. No APK generated.


## 2026-12-18 — V2 Dhikr management center integration (verification pending)
- Added a single management hub reachable from Settings and the side curtain, with routes to daily adhkar, encyclopedia/membership matrix, Hijri occasions, conditional ijtihadi count rules, and group/counter settings.
- Matrix supports parent/subgroup creation and rename, independent memberships, group and per-group dhikr drag ordering, move semantics that retain placement IDs, and copy semantics that allocate new IDs and snapshot the selected source's effective count.
- Added optional schema-v1 `groupOrder` with legacy decode compatibility, immutable staged revision persistence, and review diff/fingerprint coverage.
- Importer supports optional source timing notes and structured occasion triggers; personal text/timing edits remain device-local. Verified the current V11 JSON asset contains no `whenToSay`/`occasionTriggers` fields, so no occasion-to-dhikr links are fabricated. The calendar screen can show calendar events; linked adhkar appear when explicit metadata is supplied.
- Existing V2 ijtihadi rule engine/repository is reused; no synthetic source ijtihadi count is introduced. Counter progress, daily-plan progress, signing, application ID and version/build remain unchanged.
- Branch: `feature/v2-adhkar-management-center-2026-12-18`; PR #138 targets `rebuild/clean-application-2026-12-11`. Latest branch head: `f5afbd49a2100fd56e0a84f7bb08b83108bc50d9` (documentation-only changes after the latest app-code commit `717046a8f91c37f8e157d6c12c2042c9861b5393`). Exact-head CI run [#50378632050](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50378632050) is pending. PR remains Draft/open/unmerged. No APK has been built.


## 2026-12-19 — V2-first separation and UX stability workstream
- User direction: V2 is the intended primary application experience; V1 must be isolated as a legacy/fallback implementation, not mixed into V2 routes, UI state, persistence, or editors. Preserve V1 data and code until V2 acceptance and migration/recovery gates pass; do not delete V1 or cut production routing prematurely.
- Confirmed source gaps on the V2 management branch: the Adhkar plan editor currently renders a flat per-placement checkbox list (no hierarchical group accordion / select-whole-group interaction); Adhkar and Quran scheduled-time controls currently accept typed `HH:mm` text instead of opening a time picker; the Daily Encyclopedia Manager callback is explicitly a personal-edit path and must not be mistaken for applying canonical encyclopedia/matrix revisions.
- Daily Plan flicker fix PR #136 is merged into the rebuild base (`bca2e412839f975420b45ed9bae2ad3a8daa32b7`). This addresses a known initialization refresh loop, but the user's remaining instability report keeps runtime/device acceptance open.
- Quran Surah-index crash is a release-blocking defect reported on device. The inspected selector uses a dropdown over 1..114; the crash source is not yet isolated. Reproduce and trace the full V2 launch → target selection → Quran package/index → reader route before changing code; do not guess at the cause.
- Management-center behavior is not accepted as complete until each edit has an explicit scope (personal override vs canonical staged revision), save/readback, active-package application, and UI refresh test. No silent success state.
- Active work branch: `fix/v2-primary-ux-stability-2026-12-19`, created from PR #138 head `b8bc23e51742afca063d0eb4bb655e396de4fc86`. PR #138 remains Draft/open/unmerged. This checkpoint records the defects and acceptance contract; it does not claim these fixes are implemented or verified.


## 2026-12-19 — V2 UX implementation checkpoint (PR #139)
- Implemented nested section/subgroup accordions in the daily-plan adhkar selector. Parent and subgroup checkboxes select/deselect all descendants; individual dhikr selection and count overrides remain available after expansion.
- Replaced free-text `HH:mm` fields in adhkar and Quran plan editors with tappable Android clock dialogs, including clear-time action.
- Hardened Quran surah selection: filters invalid index entries, uses stable keys, validates destination page and page content before changing reader state, and shows a recoverable message when metadata is incomplete. This is defensive hardening; the exact device crash root cause still requires reproduction/logcat.
- Matrix save now creates a new staged revision, applies that exact revision to the active on-device package as DRAFT, verifies readback (batch/revision/dhikr/placements), refreshes active consumers, and explicitly preserves unapproved status. The management center labels personal edits separately from canonical encyclopedia/matrix changes.
- PR #139 opened as Draft against `rebuild/clean-application-2026-12-11`: https://github.com/Mohammedazizhedia/Azkar/pull/139. Exact-head CI run #50404321128 is queued/in progress. No merge or APK yet.

- V1/V2 UI boundary: removed the legacy V1 shortcut from the V2 dashboard header. V1 implementation and stored data remain preserved as a fallback; no destructive migration or deletion was performed.
- Group accordion keys now use source collection/section/subgroup IDs rather than display labels, preventing same-named groups from collapsing into one selector group.
- Latest source head: `2118f867dec71b46a33e30d4afd763cd0bf76c71`. Latest exact-head PR CI run: #50404593604 (pending at last check).

## 2026-12-19 — Daily Plan uses canonical adhkar cards
- Expanded every grouped Daily Plan adhkar membership into an individual card using the same `DhikrCard` renderer used by the morning/evening reader: Arabic text presentation, title, source/virtue details, verification indicator, counter controls, completion state, and progress bar.
- The plan card reuses the app's active accessibility font scale and font family. Catalog-management actions (edit source text, move to trash, favorite, notes, and catalogue reordering) are hidden in the plan context to prevent accidental edits to canonical content; counter increment/decrement/reset remain date-scoped to the Daily Plan ledger.
- Canonical dhikr IDs are de-duplicated across the selected day's groups. The first scheduled group owns the visible card and its placement/count target; underlying saved task memberships are not rewritten by this display projection.
- Added unit coverage for grouped expansion, canonical duplicate suppression, group ownership/order, and preserving non-adhkar tasks.
- Verification pending: exact-head CI, counter/closure instrumentation, and visual acceptance on tablet/phone. This is a display projection only; it does not migrate or delete plan records.

## 2026-12-19 — Dhikr rule activation wired into Management Center
- Audited the count-rule path from the management hub through the standalone rule editor, the main adhkar target resolver, and the V11 placement matrix. Rule matching uses immutable source counts; global rules reach all eligible packaged and personal adhkar, group/subgroup rules use stable placement scopes, and placement overrides remain highest priority. Manual per-dhikr targets remain protected.
- Fixed a discoverability/activation gap: rules could be saved in the center while the app-wide ijtihadi-count mode remained disabled in Settings, making the saved rules appear ineffective. The center now exposes the activation switch and reports whether saved rules are active or merely stored.
- Enabling/disabling from the center updates all non-manually-customized adhkar targets and synchronizes Daily Plan targets without resetting counter progress. The rule set and per-placement overrides are retained when the mode is turned off.
- Commits: `2a85ab5` (center switch/status) and `b5813a3` (MainActivity wiring). Exact-head CI is running; no APK, merge, device acceptance, or version/signing change.

## 2026-12-18 — V2 archive detail latest checkpoint
- Added read-only per-item archive cards and axis filters. The archive view decodes only the immutable V2 snapshot, including date-scoped progress, Quran page ranges/visited pages, and Prayer goal/accountability metadata.
- The decoder test covers Adhkar counts, Quran with and without visited pages, and Prayer goal progress/metadata. The live Quran action resolves stored target types against the installed offline corpus and opens the resolved range.
- The latest PR branch head includes the archive UI, parser fixes and tests. Exact-head Android Verification is pending; no successful test/build claim is made until GitHub completes it.
- PR #124 remains Draft/open/unmerged. No APK, migration, V2 production activation, or V1/main/package/signing/version change.

## 2026-12-18 — Archive detail latest exact-head gate
- Archive Quran progress now uses the frozen page range as the target even before the first visit; when visited-page records exist, the frozen ledger range remains authoritative.
- Archive test fixture now includes two Quran items (one started and one unread) and asserts correct target/progress for both.
- Latest source/test head: `ee4a2129fd31df24a0bbcdc0f41d13a35a7cb261`. Android Verification workflow #3451 (run ID `50235698010`) is pending for this head; no pass/fail claim yet.
- PR #124 remains Draft/open/unmerged. No APK, migration, V2 production activation, or V1/main/package/signing/version change.

## 2026-12-18 — V2 closed archive detail implementation
- Added `DailyPlanV2ClosedArchiveDetails.kt` and wired it only to the immutable `ClosedV2` presentation. It reads the frozen snapshot JSON; it does not access live rules or expose edit actions.
- The archive has All/Adhkar/Quran/Prayer filters and renders frozen item title, axis, placement, origin, target/progress, Quran target and visited pages, and Prayer typed goal/associated prayer/Quran passage/notes and accountability progress.
- Added `DailyPlanV2ClosedArchiveDetailsTest` for archive decoding across all three axes.
- Inspected MainActivity's live Quran callback: it resolves stored SURAH/JUZ/HIZB/PAGES targets against the installed offline Quran corpus, creates the V2 session context, and opens the resolved first page. This path is source-reviewed, not yet device-accepted.
- Latest implementation commits: archive UI `a8088b7fec30933fe77da07f954f6abcc7bc499c`, metadata/progress decoder fix `74748adfafb251b3ec3419fec360d8a64e18a002`, decoder test seam `b5df74994c93428ab3f367f5477ba2583a51944d`, test `e4cbb73b3812b902121855d977b7d472c5bc3e3f`. Exact-head CI is pending; no successful test/build claim yet.
- PR #124 remains Draft/open/unmerged. No APK, migration, production V2 activation, or V1/main/package/signing/version change.

## 2026-12-18 — Latest V2 progress-control and verification checkpoint
- Latest app-code commit: `079b6a5d8a93a83cef3b1a7bd6df26c2a4155453` (Compose BOM alignment for Android UI tests); preceding code/test commits add Quran target display, typed Prayer goal details, axis empty state, reusable progress controls and Compose interaction tests.
- Exact app-code validation: workflow #3439 is pending for this head. Run #3424 failed with the diagnosed nullable cross-module smart-cast and private helper errors. Repair commit `a690c447bf16abe274fd803ea114f2081e8934b8` addressed those compiler errors; run #3425 on that earlier repair commit remains in progress. Run #3438 was cancelled when superseded.
- UI tests cover task completion accessibility/toggling and bounded progress counter behavior, including clamping. CI must still compile/run the new test sources before they count as verified.
- V2 ClosedV2 currently shows immutable aggregate counts/score; detailed read-only axis/item archive rendering remains open.
- PR #124 remains Draft/open/unmerged. No APK, migration, V2 production activation, or V1/main/package/signing/version change.

## 2026-12-18 — V2 axis detail and UI interaction tests
- Added Quran target details to View using the persisted typed target or legacy payload; Surah names are resolved only from the installed index.
- Added Prayer typed-goal details (goal category, associated prayer, optional Quran passage, notes) and retained date-scoped rakaat progress updates.
- Added selected-axis empty state.
- Extracted `DailyPlanV2TaskCompletionControl` and `DailyPlanV2UnitProgressControl`; added `DailyPlanV2ProgressControlsTest` for accessible completion toggling and bounded progress actions. Added Compose UI test dependencies under the existing Compose BOM.
- Latest code/test commit: `afeb9172321abffe1817515c51feff089f592af5`. Exact-head CI has not yet been returned; these changes are not yet verified by CI.
- PR #124 remains Draft/open/unmerged. No APK, migration, V2 production activation, or V1/main/package/signing/version change.

## 2026-12-18 — V2 exact-head compile failure and repair
- Exact-head workflow #3424 on `6e09cd8152594d124b2efd81ee47a60cf4338686` failed in Kotlin compilation. Reported errors: four smart-cast failures for cross-module nullable `sourceRuleId` and one inaccessible file-private `editorialStatusLabel` call.
- Repair commit: `a690c447bf16abe274fd803ea114f2081e8934b8`. The reorder block now uses a local nullable snapshot; the editorial status is rendered without calling the private helper.
- Stable Debug certificate verification passed in #3424; Kotlin/tests/lint failed; APK job was skipped. No APK produced.
- Fresh exact-head CI for `a690c447bf16abe274fd803ea114f2081e8934b8` has not yet appeared in the workflow lookup. Treat the repair as source-only until a new run passes.
- PR #124 remains Draft/open/unmerged. V1/main, package ID, signing identity, VERSION, BUILD_NUMBER and production routing remain unchanged. No migration or cutover.

## 2026-12-18 — V2 interaction follow-up
- Latest code commit: `f10af682eb038a947d24f0608cd92b5fb528b5ed`.
- V2 Adhkar View now resolves member IDs against the installed canonical content package and shows title, full text on demand, placement hierarchy, source count wording, and editorial status. Date-scoped completion checkboxes still write to the V2 progress store.
- The change is source-reviewed only at this checkpoint. Exact-head CI, Android runtime interaction tests, phone/tablet responsive checks, and closed-day archive acceptance remain pending.
- PR #124 remains Draft/open and unmerged; V1 and `main` remain untouched. No APK, production activation, or migration.

## 2026-12-18 — V2 category-to-mode wiring

- Create now connects all three axes to both authoring modes:
  - Adhkar → Routine / Non-routine → V11 placement editor.
  - Quran → Routine / Non-routine → Quran target editor.
  - Prayer → Routine / Non-routine → typed Prayer goal editor. The separate prayer-default settings action remains available.
- The selected mode is passed to each editor as its initial state; existing in-editor mode controls remain available.
- Category cards share a responsive stacked hierarchy and equal-width actions, aligned with the approved Emerald Sanctuary visual contract.
- **Verified in source only:** route wiring and initial-mode parameters are present. Eight responsive/theme screenshot checks, actual device acceptance and exact-head CI are not yet verified.
- PR #124 remains Draft/open/unmerged; V1 and `main` remain unchanged. No APK, data migration, production V2 activation, package/signing/version change.

## 2026-12-18 — V2 visual implementation slice 2

- V2 Create now presents separate Adhkar, Quran and Prayer cards.
- V2 View now filters the displayed list by axis.
- Achievement period selector now calls the existing V2 aggregation engine for DAY/WEEK/MONTH/YEAR and displays the selected range and closed-day coverage.
- The view still contains identifier-based dhikr rows in some cases; canonical text/benefit/source presentation and complete reading interactions remain unfinished.
- Latest code commit: `3db68c800c1f3b021cba395c424d7ce6d043a26e`.
- No Actions workflow run or commit status was returned for this exact head. Compilation and tests are therefore unverified.
- PR #124 remains Draft/open/unmerged; V1/main, data migration, package/signing, VERSION and BUILD_NUMBER unchanged. No APK or cutover.

## 2026-12-18 — V2 visual implementation slice 1

- Applied the first approved visual slice to `DailyPlanDashboardV2Preview.kt`: centered responsive content width (max 1080dp), adaptive margins, 26dp elevated workspace card and subtle theme-aware border.
- The change is limited to the standalone V2 destination; no V1 route/store/data behavior was changed.
- Exact-head CI has not appeared for code commit `b30c9f3b8d13f2c4695003fa14e2aeae83c7d515`; no compile/test pass is claimed.
- Remaining visual work: reusable V2 components, workspace and axis hierarchy, separate View destinations, Achievement periods, all 8 phone/tablet × orientation × theme checks.
- PR #124 remains open and Draft; V1/main remain unchanged. No APK, merge, migration, cutover, package/signing change, VERSION or BUILD_NUMBER change.

## 2026-12-18 — Approved V2 visual direction adopted

- User approved the generated Azkar V2 visual concept and authorized its use as the application design reference.
- Design contract: `docs/daily-plan/V2_VISUAL_DESIGN_APPROVAL.md`.
- Scope is V2 Daily Plan only. Apply the Emerald Sanctuary language and responsive behavior across phone/tablet portrait/landscape and light/dark.
- Implementation is not yet complete. The current V2 Compose destination remains a functional staging surface, not a visually accepted final UI.
- Figma MCP write calls remain rate-limited; no editable Figma screen set is claimed.
- Active branch remains `rebuild/clean-application-2026-12-11`; PR #124 remains Draft/open/unmerged. V1 and `main` remain unchanged.
- No APK, data migration, production cutover, package/signing change, VERSION or BUILD_NUMBER change.

## 2026-12-18 — Quran V2 rule management (CI pending)

- Active PR: #124 (Draft/open); active branch: `rebuild/clean-application-2026-12-11`.
- Quran V2 View now exposes edit, delete and reorder actions for existing Quran items.
- Editing preserves the stable item ID and separate progress ledger. If page progress exists, the Quran target cannot be changed; title/time remain editable.
- Deletion is item-scoped, removes an empty parent rule automatically, and preserves sibling items. All mutations pass through the existing open-date closure guard.
- Ordering handles both multi-item rules and single-item Quran rules without reordering other axes.
- Added Android instrumentation coverage for single-item and multi-item rule ordering/removal.
- Parent exact-head run #50220329270 passed on `aec30ee`; it predates this batch. Exact-head CI for the current final code head is pending; do not treat parent CI as validation.
- V1 remains production-authoritative. PR #124 remains Draft and unmerged. No APK or device acceptance is claimed.

---

## 2026-12-18 — V2 scheduled authoring and reminder integration (CI pending)

- Active branch: `rebuild/clean-application-2026-12-11`; code head: `ab614845e2ccc4ab4dea8268f7b8fb611dc5fb5a`.
- Reused existing `PlanItem.scheduledAt`: Adhkar and Quran V2 editors accept optional validated HH:mm; Prayer goal `executionTime` is mirrored into the common item schedule field.
- Adhkar plan period is now independently selectable (Morning / Evening / Throughout day / Flexible), separate from V11 source collection and placement. V2 View displays scheduled time and the free-period label.
- Shared Adhkar/Prayer authoring and Quran repository boundaries validate time strings. Added Android persistence/readback, invalid-time, and V2 reminder-progress tests.
- Existing projection already carries the original `PlanItem`, including `scheduledAt`; no new time model or schema migration was introduced.
- V2 reminders now resolve open V2 projections, schedule timed items through the existing AlarmManager, and revalidate projection identity, schedule time, completion, and closure at delivery. Completion checks use V2 Dhikr member/count, Quran page/task, and Prayer task ledgers. Deferred notifications retain the V2 marker. V2 workspace changes reschedule alarms.
- V1 reminder storage and receiver validation remain unchanged. No V1 data mutation, APK, signing change, package-ID change, merge or production migration.
- CI has not yet passed for this batch. Workflow runs on earlier intermediate commits were cancelled as the PR head advanced; latest code head must receive a fresh exact-head verification.
- Still open: runtime device verification of alarms/reboot/OEM restrictions/permission/timezone-DST; exact start/end time windows distinct from one scheduled time or a broad period; runtime diagnosis of continuous text movement; device acceptance before PR #124 merge.

## 2026-12-18 — V2 authoring time/period parity (CI pending)

- Active branch: `rebuild/clean-application-2026-12-11`; implementation commits: `9e73d533c883e692303748a23438d41ee52a4f22`, `c5a23842236855dd066d70bd5c4df2c77f45c58a`, `4f07634984376ca886daaa75536adb274107cd02`, `455e8a424e42c147d33d916dbd7fd5b9f1a68646`, `70a88dffe77746d86d16023529f054b3356220dd`, `ac8d84faa8c0e105da3b42d55d2ce60437659b03`, `71cc8f9c02263de00c66053237fb91d43189bfbe`, `44331e08b449985b29fa1b226b1161e2b48b5b4e`.
- Reused existing `PlanItem.scheduledAt` rather than adding another time model. Adhkar and Quran V2 editors now accept optional 24-hour HH:mm; Prayer's existing `PrayerPlanGoal.executionTime` is copied into the same item-level field.
- Adhkar authoring now separates source collection/category from plan scheduling period (Morning / Evening / Throughout day / Flexible). The selected period controls V2 placement; canonical V11 content and source placement IDs remain unchanged.
- V2 View displays valid item scheduled time, including Prayer goal execution time fallback.
- Added validation at both shared Adhkar/Prayer authoring and Quran repository boundaries; added persistence/readback and invalid-time tests.
- Confirmed V2 projection carries the original `PlanItem`, including `scheduledAt`; no new projection field or schema migration is needed.
- Exact-head PR workflow #50217879333 is pending for head `44331e08b449985b29fa1b226b1161e2b48b5b4e`; no pass is claimed yet. APK build remains skipped.
- Still open: connect V2 rule projections and V2 progress/closure validation to the existing alarm scheduler/receiver; add reminder delivery tests for one-time/routine items, cancellation, timezone/DST and closed dates. Exact start/end time windows (distinct from one scheduled time or a broad period) are not implemented. Runtime diagnosis of continuous text movement and physical-device acceptance remain open.
- V1 reminder store and V1 behavior were not modified. No APK generated; PR #124 remains Draft/open/unmerged.

## 2026-12-17 — Adhkar/Quran routine end-date authoring (CI pending)

- Active branch head: `e7cf3c78542707016e373c258204d3b52104e54d`.
- Added optional end-date entry and validation to the Adhkar and Quran routine editors; selected plan date remains the start date.
- Passed `activeUntil` through the V2 dashboard callbacks into the existing closure-guarded authoring/persistence boundary. Extended repository instrumentation coverage to assert the date survives persistence.
- Exact-head workflow #3377 passed on `0c5728a72d36738ef7a71a67c44e11439889ed9a`: stable signing-key verification, Kotlin, unit tests, Android test compilation, lint and Quran source package all succeeded. APK job skipped intentionally.
- Intraday time windows remain unsupported by the current rule schema and are still open; no fake UI field was added. Continuous text movement root cause and device acceptance remain open.
- No APK generated; PR #124 remains Draft/open/unmerged; V1 and user data untouched.

---

## V2 route follow-up — operational-day rollover

- Source follow-up commit: `1ad994e40cabb4c4185d7b37a31c2b6b5a69cc0a`.
- Standalone V2 route now re-evaluates the configured operational-day boundary every 60 seconds. If the user is still viewing the previously current day, the route advances to the newly resolved operational date; manually selected historical/future dates are preserved.
- This is source-level implementation only. Exact-head CI and device behavior remain unverified.

---

## 2026-12-17 — V2 separated from V1 dashboard (verification pending)

- Active branch: `rebuild/clean-application-2026-12-11`; exact source head at this checkpoint: `efac42c3d70949819ba8dd97c49092e6898e3df9`.
- Added a standalone `DailyPlanDashboardV2Screen` destination. It owns selected operational date, V2 projection loading/refresh, and its own header/date navigation.
- Home Daily Plan entry and notification entry now route to V2. The old V1 dashboard no longer embeds the V2 preview card or its preview preference toggle.
- V1 remains available through an explicit `V1` fallback entry. V2 Quran launch now returns to the V2 workspace and retains its date/projection session context.
- The standalone workspace is vertically scrollable. The V2 component has been renamed from preview-card terminology to workspace-content terminology.
- This is a routing/layout separation, **not feature-complete V2 acceptance**: axis authoring, full Create/View/Achievement behavior, reminder integration, migration parity/recovery, stable interaction diagnosis and device acceptance remain open.
- Exact-head Android verification run [#50143585020](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50143585020) is pending. No APK was built; no merge, V1 data mutation, package-ID/signing change, or production migration is claimed.
- Next: wait for exact-head CI; fix reported compile/test issues. Then complete the three workspace flows and validate interaction stability before any APK/device acceptance.

---

## 2026-12-17 — Latest V2 closure verification
- PR #128 head `4ca868e5119d7644d680eb03b060ea20066dace2` passed exact-head GitHub Actions run #50076067058. Both workflow jobs passed: stable Debug certificate verification and the Kotlin/unit-test/Android-test-compilation/lint/Quran-package validation job.
- Earlier corrected-head run #50074864207 also passed. The previous missing-import failure is therefore repaired and verified.
- APK job was skipped; no APK was built. No merge, V1 write, package-ID change, signing change or production V2 switch occurred.
- Current boundary: V2 closure/archive/Achievement data layer and read-only closed-day preview are implemented and CI-verified. The full Create/View/Achievement destination navigation is still not implemented; preview remains gated and V1 remains authoritative.
- Next task: implement the shared destination shell and wire V2 Create/View/Achievement incrementally with V2-only persistence, stable date/projection identity, readback tests and LegacyFallback. Follow with prayer reminder runtime, migration parity/recovery and physical-device acceptance.

---

## Prayer V2 compile repair — 2026-12-17
- CI #3275 failed at Kotlin compilation on two smart-cast expressions (`DailyPlanRuleStore.kt` and `DailyPlanPrayerRoutineRepository.kt`), not on signing or Quran package validation.
- Both expressions now bind nullable date properties to local values before comparison.
- Integrated prayer settings and custom-goal editor work is now on the active PR #124 branch. Fresh exact-head CI is required; do not claim success until it completes.

---

## Typed prayer goal authoring — gated V2 preview checkpoint (2026-12-17)
- Added `PrayerPlanGoal` / `PrayerPlanQuranPassage` and optional `PlanItem.prayerGoal`, restricted to Prayer-axis items.
- V2 rule-store schema remains backward-compatible: old items without `prayerGoal` load unchanged; new metadata serializes type, rakaat target, associated prayer, Surah/ayah range, execution time and notes.
- Added domain validation and Android round-trip coverage.
- Added a gated preview dialog for one-time and recurring prayer goals. Ayah bounds are structurally checked (including the general 286 maximum) but must still be checked against the exact installed Surah metadata before reader launch.
- Exact-head CI and device acceptance pending. No V1 writes, production cutover, APK or merge.

---

## Prayer routine settings UI — gated preview checkpoint (2026-12-17)
- Added `PrayerRoutineSettingsDialog.kt`: Arabic RTL settings grouped into worship categories and five prayer associations, with independent Show and Enable controls.
- Connected `DailyPlanDashboardV2Preview.kt` to seed the approved defaults for an open V2 date, load preferences, save dated enablement changes, and filter hidden default items from the preview.
- This is still the opt-in V2 preview, not the production Daily Plan dashboard. No V1 writes or production cutover.
- Exact-head CI and visual acceptance remain pending. Custom prayer-goal fields, reminder state machine integration, Prayer View and Achievement remain open.

---

## V2 progress mutation foundation — 2026-12-16
- Added `setTaskCompleted(date, taskId, completed)` and `setDhikrMemberCompleted(date, taskId, dhikrId, completed)` to `DailyPlanDateProgressStore`.
- Both use the shared mutation lock and `closureStore.withOpenDate`; writes are exact/idempotent, date-scoped, and preserve Quran-page progress. Undoing a Dhikr member clears the parent task-completed flag.
- Added instrumentation regression coverage for repeated writes, member undo, date isolation and Quran-ledger preservation.
- Source commits: `4ef87996f6fcee8c0c7d8f837891977f1efabeb6`, `16860972a5bf13d96c9becbda3e7b56a5de01fbe`.
- Exact-head CI for `16860972a5bf13d96c9becbda3e7b56a5de01fbe` has not yet appeared in the PR workflow query; no CI/test pass is claimed. This is a storage API foundation only, not dashboard integration or V2 activation.

---

## User decision — V2 becomes the active Daily Plan target; tafsir deferred (2026-12-16)

- User explicitly authorized moving the Daily Plan to V2 and postponing tafsir integration/merge.
- Active scope is now V2 Daily Plan cutover: lossless V1 migration, V2-native dashboard/read path, V2-native edits and progress/session writes, calendar/date navigation, and immutable closure, with per-date V1 fallback whenever verification is incomplete.
- V1 data remains preserved as rollback source. No device-local data has been migrated by this GitHub work; staging code is not proof of user-device migration.
- Tafsir corpus acquisition, offline package integration and reader UI are parked. Existing isolated domain groundwork may remain on the branch but must not block the Daily Plan V2 batch or be represented as a downloadable feature. PR #124 must not be merged until the tafsir scope is explicitly separated or excluded.
- Do not turn the current read-only preview into the production dashboard: it does not support V2 writes, editing, session callbacks or closure. The cutover must use a V2-native path and retain explicit LegacyFallback.
- `main`, app ID, signing, VERSION and BUILD_NUMBER remain unchanged. No APK unless requested/needed for acceptance.

---

## Tafsir domain groundwork — 2026-12-16

- Added `TafsirOfflinePackage` and `TafsirAyahEntry` in `:core-domain` as an isolated, source-preserving model, separate from Quran text.
- Validation covers surah/ayah bounds, nonblank commentary, non-empty package, and duplicate ayah keys. Lookup and coverage count are exposed.
- Added unit tests for lookup, missing entry, invalid references, blank commentary, and duplicates.
- Commit: `4255d46107d166d97d131021ba7414f91575e10e`. Exact-head CI has not yet been observed; do not claim compile/test success until the matching run completes.
- This is groundwork only: no commentary corpus, download worker, UI, catalog publication, or redistribution rights are present. Content Sync credentials and provider terms remain required before a real edition is downloadable.
- Run #3116 remains pending on older head `5847b744a3698370dd957e4df1625f4e84df42fb`; older run #3113 still occupies the PR verification lane. Do not cancel it; wait for the queue.
- PR #124 remains Draft/open/unmerged; main unchanged. No APK, Release build, merge, or version/build-number change.

---

## CI repair checkpoint — 2026-12-16

- Exact-head workflow #3112 failed at Android Kotlin compilation, not at Quran source validation or signing. The compiler reported QuranOrnamentalFrame.kt:103:56 Unresolved reference 'rotate' in Debug and Release compilation.
- Root cause: the Compose DrawScope.rotate extension was invoked as a fully qualified static function. Fixed by importing androidx.compose.ui.graphics.drawscope.rotate and calling the extension inside the Canvas draw scope.
- Fix commit: a74e6654c786fdf8e383be86332503c0ac37cf42. A fresh exact-head CI run is required; no pass or APK is claimed yet.
- Run #3112: https://github.com/Mohammedazizhedia/Azkar/actions/runs/49659697998 — failed; APK job skipped. The stable Debug signing-certificate check and Quran source-package checks passed.
- PR #124 remains Draft/open/unmerged; main unchanged. No Release build, merge, or version/build-number change.
- Tafsir offline installation and verified tajweed source/rendering remain open; no credentials or redistribution permission have been assumed.

---

## Quran ornamental medallion refinement — 2026-12-16

- Replaced the plain diamond ayah-number ornament with an eight-petal rosette, concentric outlines and a two-tone center to echo the approved emerald/gold manuscript frame.
- Source commit: `a8ca6cef75a044bac68fe421c186d0b9574adf4c`. This is a code change only; visual acceptance and Kotlin/Android CI are still required.
- Previous frame integration run #3110 was cancelled (not passed). No APK is available from that run.
- Tafsir offline packages and real tajweed word-level data remain blocked on verified provider access, exact redistribution terms, and implementation of dedicated download/install/store paths. No fabricated source or nonfunctional download button will be shipped.

---

## Quran frame integration — 2026-12-15 23:20 Egypt

- **Integrated approved frame asset into Android resources:** `androidApp/src/main/res/drawable-nodpi/quran_ornamental_frame_approved.webp` (192×288 WebP, transparent center) generated from the exact Library source `Ornate Green and Gold Islamic Manuscript Frame.png` (2,592,106-byte original).
- `QuranOrnamentalFrame.kt` now renders the approved artwork resource instead of the temporary geometric placeholder. The source Quran page remains a separate layer; frame opacity and layout controls remain active.
- Visual review of the transparent-center composite confirms the green/gold floral border, arch, side medallions and footer are preserved. The compact asset is a first integrated pass; device-scale sharpness and all settings must still be verified on tablet and phone.
- Previous CI #3108 was **cancelled**, not pending or successful. It ran against stale commit `7768840d682059268f15069365d9ca9cc7b1424f`; PR head had already advanced. New source commit: `428dc676214a09eb12513235d7f7cac24a3f9f41`. Exact-head CI has not yet been reported.
- Tafsir download/offline storage and verified tajweed data/rendering remain open. No APK delivered, no merge, no Release build, and no V2 activation.

---

## Quran repair batch — frame rendering foundation (2026-12-15 23:15 Egypt)

- Added a dedicated Compose image-overlay layer for the Mushaf frame; the Quran page/content remains a separate layer and the overlay has a transparent center.
- Added a scalable emerald/gold Android vector drawable as a temporary rendering resource and connected opacity, thickness and ornament-density settings to the overlay layout.
- **Not accepted as final visual delivery:** this vector is only a temporary structural placeholder and does not reproduce the exact approved ornate reference artwork from Library. The exact emerald/gold floral asset still must replace it. Style/color selectors are not yet fully wired to distinct artwork variants and must not be marked complete.
- Exact-head PR workflow [#3108](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49648984025) is pending on source commit `7768840d682059268f15069365d9ca9cc7b1424f`. No build/test pass is claimed yet.
- Tafsir package download/offline storage and actual tajweed data/rendering remain open. No merge, Release APK or V2 activation.

## Verification update — 2026-12-15 21:02 UTC

- Exact-head source: `935aa9b0111796649c05e728b8d4079b916eb036`.
- GitHub Actions run [#3103](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49642902791): **SUCCESS**. Kotlin/tests/Android test compilation/Lint/Quran source package checks passed; stable Debug signing-certificate verification passed; Debug APK job completed successfully.
- Artifacts: `azkar-debug-apk-3103`, `azkar-quality-reports`, and `azkar-quran-offline-package-tanzil-v1.1`.
- This does not close user acceptance: no physical-device verification yet; tafsir/tajweed download and offline storage remain unimplemented; approved emerald/gold frame asset is not yet integrated.
- PR #124 remains Draft/open/unmerged; `main` unchanged; no Release build or V2 activation. Version/build remain unchanged.

---

## User acceptance repair batch — 2026-12-15

- User device feedback: Daily Plan display is not working; Quran has no working tafsir download or tajweed coloring; current ornamental frame is visually unacceptable and does not match the previously approved emerald/gold Islamic design.
- Root cause — Daily Plan: `selectedPlanLoad` was keyed by `planReloadToken`, but displayed `tasks` state was keyed only by `selectedDate`; reloads could therefore load fresh data without refreshing the rendered list. Fixed by keying task state on both date and reload token in commit `dc50a3799225293f2ed50d3957259cce61ab091f`.
- Quran download audit: the download card enables only `quran_text` and `madinah_pages`; `tafsir`, `translation`, and `tajweed_word_meanings` are listed but have no worker/store/install path. The configured `quran-content/catalog.json` is absent from this branch (404), so the default catalog cannot provide packages.
- Tajweed audit: text rendering applies `QuranAyahDisplay.tajweedRanges`, but the active Mushaf page is a raster page and the current verified data path does not supply tajweed ranges; toggles alone cannot color the page.
- Frame audit: `QuranOrnamentalFrame.kt` currently draws basic rectangles, circles, and diamonds; it is rejected. Exact approved source image was found in Library as `Ornate Green and Gold Islamic Manuscript Frame.png` (emerald/gold floral frame with ivory center); use that exact artwork as the overlay source.
- Exact-head CI #3097 for the Daily Plan fix is pending. No new APK, merge, or V2 activation. `main` remains unchanged; V1 remains authoritative. VERSION and BUILD_NUMBER unchanged.

---

## Grouped Dhikr achievement scoring — CI pending (2026-12-15)

- Removed synthetic grouped-task target 1000 from closure axis scoring.
- Grouped tasks now expand into one PlanItem per unique canonical Dhikr ID. Each member uses its own date-scoped count and individual repetition target; missing grouped-member target defaults to 1. Single Dhikr tasks keep their configured target.
- Task-level snapshot remains card-count based; axis scoring is based on actual member repetition units. Unequal-target test now expects 4/7 for counts 3/3 and 1/4.
- CI #3053 is running for the duplicate-import repair; this scoring change is on the newer head and requires its own CI.
- No UI integration, V2 activation, APK, Release, or merge. V1 remains authoritative.

---

## Live achievement projection — Android test compile repair (2026-12-15)

- CI #3052 failed at `compileDebugAndroidTestKotlin`: `DailyPlanAchievementRepositoryTest.kt` imported `DailyPlanTask` and `DailyTaskKind` twice. This was a test-source import error, not a production Kotlin/API failure.
- Removed only the duplicate imports. Exact-head CI must pass before accepting the live projection slice.
- Quran source-package validation and pinned Debug keystore verification passed; APK job skipped; no APK produced.
- Grouped Dhikr target semantics remain an open correctness gate: closure currently assigns a synthetic target of 1000 to a grouped task. Do not wire achievements into UI until replaced with a mathematically consistent calculation using member targets.
- V1 remains authoritative. No UI integration, V2 activation, APK, Release or merge.

---

## Live achievement projection — CI compile repair in progress (2026-12-15)

- Exact-head CI [#3051](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49497837427) failed on source head `fdb055b3f1b0e6fd6b84b019f8b4d65288c6c9b2` in both Debug and Release Kotlin compilation.
- Root cause: public `aggregateCurrent` exposed internal parameter types `DailyPlanTask` and `QuranTaskPageProgress`. The method is an internal production bridge, so its visibility is corrected to `internal`; no domain contract or UI behavior changes.
- Quran source-package validation and stable Debug signing-certificate check passed; the APK job was skipped. No APK was produced.
- Live projection is **not accepted** until exact-head CI passes. V1 remains authoritative; no UI integration, V2 activation, APK, Release or merge.
- Next gate: verify the visibility repair on exact-head CI, then inspect grouped Dhikr target semantics before any production wiring.

---

## Daily Plan — migration coordinator and duplicate-page guard VERIFIED (2026-12-14 19:46 UTC)

- **Verified source head:** `522ca16e525ed1a237f4c8dbec8e3738cde69ed7`.
- **Exact-head CI:** [#49374103802](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49374103802) — **SUCCESS**. Stable user-provided Debug signing-certificate check, Kotlin/unit tests, Android test compilation, Lint, Quran catalog signing, QVP and Tanzil source-package checks passed.
- **Migration coordinator:** stages date-specific V1 task definitions, task progress and Quran page progress into isolated migration keys; reads both ledgers back; fingerprints the staged payload; and advances the journal through VERIFIED without committing or activating V2.
- **Data-integrity correction:** duplicate visited Quran pages are now rejected before Set conversion in both dry-run validation and exact payload read; regression coverage is included.
- **Safety limits:** Debug APK job skipped; no APK/Release output. No V1 source mutation, V2 live-read switch, device acceptance or PR merge. V1 remains authoritative; PR #124 remains Draft/open; main unchanged.
- **Next closed task:** design and test a read-only projection bridge that combines recurring rules with verified staged legacy date overrides and date-scoped progress, while preserving closed-day snapshots and legacy fallback. Do not activate UI writes or migrate live data until parity tests pass.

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

## Exact-head verification — Dhikr/task identity parity — 2026-12-14 07:43 UTC

- **Status: COMPLETE / VERIFIED.** Latest source head: `82c94c1be814ca8d9b9dcab6c5c0cf377be8e81b`.
- Exact-head GitHub Actions run [#49235172625](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49235172625) completed successfully at 07:43:46 UTC.
- Both required jobs passed: stable user-provided Debug signing-certificate verification, and Kotlin/unit tests/Android test-source compilation/Lint/Quran catalog signing + QVP/Tanzil package validation.
- The optional Debug APK job was **skipped**; no APK or Release artifact was produced.
- Dry Run now validates archived task identity and canonical Dhikr identity, duplicate IDs, frozen Dhikr membership, count/target bounds, and the existing Quran/prayer/closure parity. Regression test rejects a frozen Dhikr outside archived group membership and verifies source immutability.
- PR #124 remains Draft/open/unmerged; `main` is unchanged. V1 remains authoritative. No migration write, V2 live-read switch, device acceptance or merge occurred.
- **Closed task:** exact-head CI gate for the Dhikr/task identity parity batch.
- **Next bounded task:** implement a deterministic migration journal and staged readback/recovery protocol. Exit only when repeat/restart/rollback tests pass and V1 remains byte-for-byte unchanged. Do not create another progress store.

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

## Main Settings crash-containment implementation — 2026-12-13

- Active branch head at source batch: `194bab4dfb150914723bc8390e0c3a5d9da5edc8`; PR #124 remains Draft/open and unmerged; `main` is unchanged.
- Source audit located the complete settings callback fan-out: global target update → per-item Compose map replacement → Dhikr lookup and completion derivation → DailyPlanStore JSON read/write → alarm cancellation/rescheduling.
- Important failure path: `DailyPlanStore.setDhikrCompletions()` propagates closed-day and corrupt-plan failures. The Settings callback previously invoked it without a catch, allowing an exception to escape the UI callback. This is a credible crash path, not yet confirmed as the user's exact device failure.
- Implemented: completion reconciliation now runs on `Dispatchers.IO`, is serialized by a coroutine Mutex to preserve rapid update ordering, catches errors and reports them to the user; item lookup is built once; global target map is published once.
- Regression coverage added for individual/group completion updates, partial group state, reopening a group member, preserving metadata/unrelated tasks, and rejecting grouped writes to closed days.
- Commits: `4e8bc4f377c6ec8f22cae273ab2b98871d024d50`, `2799b1741a4377bcba9fa5f6f770b184bedf6708`, `194bab4dfb150914723bc8390e0c3a5d9da5edc8`.
- Exact-head Actions run [#49096580908](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49096580908) was pending at last check; no test/build pass is claimed. No APK or device test. Need Logcat/device reproduction before declaring root cause or acceptance.
- Preserve progress semantics, closed-day immutability, corrupt payloads, settings keys, app identity and signing. Do not merge PR #124 without explicit approval.

---

## Exact-head CI repair checkpoint — 2026-12-11

- Run `48856758079` confirmed stable Debug-keystore verification and Quran source-package validation succeeded; Kotlin compile failed on two integration omissions: missing placement occasionTriggers wiring and missing `IslamicCalendarEngine.dayFor`.
- Repair batch adds the optional trigger field through model/codec/strict validator/schema and restores the day resolver API with focused tests.
- This is a compile repair only; groupOrder remains excluded, user-owned group persistence/preferences remain untouched, and no APK is produced.
- Branch remains isolated; `main` is unchanged. Re-run exact-head CI before acceptance.

---

## Executable migration checkpoint — 2026-12-11

- First application-code migration committed: `d8a78eced7e73c3f3b952bccebf734ccaf02bdf0` on `rebuild/clean-application-2026-12-11`.
- Added Kotlin/JVM `:core-domain` and moved V1 content models, JSON codec, strict validator, plus pure model/validator tests. Existing package names and V1 JSON contract remain unchanged.
- Android app now depends on `:core-domain`; importer/V11 fixture integration test remains in `androidApp` because the importer and bundled asset are still app-owned.
- Draft PR #124 opened for exact-head verification. CI run `48831295922` queued/in progress at last check; no passing result claimed yet.
- No APK or Release artifact produced. `main` remains unchanged at `189c471dcf6932bc8c57a896dddc6657093b8651`; no user-data/preferences/content assets or application identity changed.
- Next: resolve any exact-head CI failures, then extract the next dependency-safe pure domain slice. Do not bulk-move MainActivity or Android services before call-site and lifecycle mapping.

---

## Clean rebuild — optimization gate checkpoint (2026-12-11)

- Added mandatory standard: `docs/rebuild/ARCHITECTURE_OPTIMIZATION_STANDARD.md`.
- All workstreams must review architecture, responsiveness, memory, CPU/battery, storage, network/offline, security, reliability, accessibility, RTL/LTR, compatibility and maintainability before migration.
- Numeric performance budgets are not fabricated; first establish repeatable baselines on representative phone/tablet devices, then set measurable thresholds.
- Current implementation status is unchanged: no application source has been migrated; no tests/build/CI/APK/device acceptance were performed in this documentation batch.
- Build policy remains unchanged: no build/APK work until separately authorized; Debug only if later authorized; no Release output.

---

## Clean rebuild — latest verified checkpoint (2026-12-11)

- Active branch: `rebuild/clean-application-2026-12-11`.
- Immutable source baseline: `main@189c471dcf6932bc8c57a896dddc6657093b8651`; `main` remains unchanged at that SHA.
- V1 contract audit report was committed as `c391d05808ea79192a225ca791f9101251fc7393`; subsequent commits in this batch only updated governance documentation.
- Baseline inventory: 343 files / 463 tree entries; 108 branches; 96 PRs returned in the observed GitHub listings.
- Android baseline: one `:androidApp` module; Kotlin 2.0.21, AGP 8.7.3, JDK 17, SDK 35 / min 26; app ID `ai.bfb.azkar`, version `0.3.0-dev`, build 10.
- MainActivity baseline: 8,377 lines. Decomposition map exists; call-site/state graph remains incomplete.
- Group/content domain: Pass B review completed. PR #123 group model = REWORK; PR #122 opaque groupOrder = REWORK; placement operations = DEFER/REWORK; existing custom groups = preserve as legacy input.
- Target ownership: source taxonomy stays in versioned content package; user groups and all personal progress/settings stay in separate user-owned storage.
- V2 content contract is drafted in `docs/rebuild/CONTENT_PACKAGE_V2_DESIGN.md`; draft JSON Schema and synthetic fixture are committed under `docs/rebuild/drafts/`. JSON Schema semantic validation, real V1 golden fixtures, and implementation remain pending.
- PR #122 importer review: explicit timing/occasion metadata and no-invented-ijtihadi-count behavior are valuable; generic `ذكر` title fallback is a regression. Both JSON/XLSX importer candidates are REWORK until useful fallback labels and fixture coverage are restored.
- Exact-head CI verified: PR #122 run `48786019437` FAILED. Root cause localized to `MainActivity.kt:4557:5`: `ModalBottomSheet` in `AppearanceSheet` is called without the required experimental Material API opt-in; both Debug and Release Kotlin compile tasks failed. The APK job was skipped. PR #123 run `48810070199` PASSED verification; APK job skipped. Neither result is CI for the clean rebuild branch. PR #123 run `48810070199` PASSED its Kotlin/tests/lint verification; APK job skipped. Neither result is CI for the clean rebuild branch.
- No application source code migrated or modified. No build, CI, APK, device test, merge, archive deletion, or release is claimed.
- Next: finalize V2 schema/fixtures, map every V1 importer/exporter and preference key, then proceed to clean architecture skeleton.

---

# Azkar — Project State (Clean Rebuild)

**Updated:** 2026-12-11 (Egypt time)  
**Active branch:** `rebuild/clean-application-2026-12-11`  
**Source baseline:** `main@189c471dcf6932bc8c57a896dddc6657093b8651`

## Current objective
Rebuild Azkar on a clean, isolated branch by double-reviewing all candidate files/features and migrating only proven, compatible work. The original `main` baseline and historical branches remain read-only references until acceptance.

## Verified governance state
- Dedicated branch exists: `rebuild/clean-application-2026-12-11`.
- Branch was created from the exact `main` commit `189c471dcf6932bc8c57a896dddc6657093b8651`.
- The original `main` branch was not modified by this initialization.
- No whole-PR import is authorized by default; PR #122 is not to be copied wholesale.
- Previously identified comparison scope included 64 files; that is a starting review set, not proof that the entire repository inventory is complete.
- Two-pass review is mandatory for every migration candidate.
- Old code/data may be archived or deleted only after new-build acceptance and verified archival.

## Protected invariants
- Preserve all approved user-facing functionality and user data.
- Preserve offline-first behavior, Arabic RTL, accessibility, phone/tablet usability, and content provenance.
- Preserve application ID, signing identity, VERSION and BUILD_NUMBER unless the user explicitly approves a change.
- Debug-only build policy remains in force; do not produce Release artifacts.
- Religious content remains subject to independent editorial/source verification; technical import validation is not religious authentication.
- Do not claim build, CI, APK, installation, device acceptance, merge, or deletion without exact evidence.

## Work status
- Roadmap: initialized in `ROADMAP.md`.
- File-level decision ledger: `docs/rebuild/FILE_MIGRATION_LEDGER.md`.
- Rebuild protocol: `docs/rebuild/REBUILD_PROTOCOL.md`.
- Task tracker: `TASK_TRACKER.md`.
- Inventory: pending.
- Migration: not started.
- Build/test: not run as part of this initialization.

## Next action
Complete a full repository/branch/PR inventory, then populate the migration ledger with evidence-backed candidates before changing application source.

---

> **Current project memory index:** [docs/MEMORY_INDEX.md](docs/MEMORY_INDEX.md). Use it for cross-workstream routing; verify live GitHub/CI state before acting.

## قرار مرجعي موثق — موسوعة الأذكار V11 (2026-12-10)

- **القرار التقني:** اعتماد V11 بوصفها المصدر المرجعي الوحيد لموسوعة الأذكار المضمنة في التطبيق. لا تستبدلها بـV10 أو بحزم 235 سجلًا القديمة، ولا تعدّل المصدر الأصلي أو تعيد تطبيعه بصمت.
- **المصدر:** `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`.
- **بصمة Git blob الحالية:** `2d83b10d6f82bab92ed3ace96bf4e5f6e5d9a3ce`؛ تم التحقق من تطابقها مع الملف الموجود على `main`.
- **خط الأساس النهائي للاستيراد:** 288 سجل ذكر / 347 موضع عرض / 25 قسمًا / صفر مواضع غير مصنفة. المصدر الخام يحتفظ بـ291 سجلًا؛ استُبعد ID 69 و196 (سورة الملك المكررة) وID 260 (خصائص تقنية) من بطاقات الأذكار فقط، مع إبقاء السجلات الأصلية في JSON.
- **إثبات الدمج:** PR [#55](https://github.com/Mohammedazizhedia/Azkar/pull/55) مدمج في `main` بتاريخ 2026-12-09 الساعة 12:34:40 ظهرًا بتوقيت مصر؛ merge commit `b78834b51d60119af6f93d7488744f086f8abed9`.
- **التحقق الآلي:** CI [run #48278133672](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48278133672) نجح على رأس PR النهائي. وظيفة APK كانت Skipped؛ لا يوجد ادعاء ببناء APK أو اختبار استيراد SAF على جهاز فعلي.
- **حد الاعتماد:** الاعتماد هنا تقني/بنيوي لمسار المصدر والاستيراد فقط. تظل الحالة التحريرية/الدينية `DRAFT` إلى أن توثق مراجعة بشرية مستقلة لكل نص ومصدر وحديث وفضيلة وتخريج. وسوم «موثوق» الموروثة من الملف ليست إثباتًا مستقلًا.
- **مراجع التنفيذ:** [تقرير التسليم V11](docs/content/V11_PR55_HANDOVER_2026-12-09.md)، [تقرير مراجعة الاستيراد](docs/content/ENCYCLOPEDIA_IMPORT_REVIEW.md)، [PR #55](https://github.com/Mohammedazizhedia/Azkar/pull/55).
- هذا القرار لا يغيّر هوية الحزمة أو VERSION/BUILD_NUMBER أو التوقيع، ولا يعلن اكتمال مراجعة دينية أو قبولًا على جهاز.

---

## Verified checkpoint — signed Quran catalog published (2026-12-10)

- Manual GitHub Actions run [#48434660875](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48434660875) for **Publish signed Quran content catalog (no APK)** completed with conclusion `success`; all steps succeeded, including Tanzil package validation, pinned Quran.ws 604-page archive validation, Ed25519 catalog signing, and publication to `quran-content`.
- Verified `quran-content` branch contains `catalog.json`, `catalog.json.sig`, `catalog.json.sha256`, and `tanzil-hafs-uthmani-v1_1.zip`. The raw catalog, signature and checksum URLs returned content successfully.
- Published catalog version `1.2` includes Tanzil Uthmani v1.1 Hafs text and Quran.ws Madinah Hafs pages `data-v0.7.0` (604 pages). The Quran.ws archive remains hosted at its pinned upstream release URL.
- Stable catalog URL: https://raw.githubusercontent.com/Mohammedazizhedia/Azkar/quran-content/catalog.json
- Workflow explicitly did not build an APK. No new APK, Release build, installation, or physical-device acceptance is claimed. Next: validate Download Center fetch/signature acceptance and package download/install/offline reading on Huawei MatePad 2023 and an Android phone, then build Debug only when the user requests it and the source is ready.

---

## Verified checkpoint — Quran reader/catalog integration merged (2026-12-10)

- PR [#83](https://github.com/Mohammedazizhedia/Azkar/pull/83) merged to main via squash commit `0005c08684d4f77bac24add76a95a39022ef26a3`; PR head was `760597e7f32b8e311b08697f95bd3ad0a9b13837`.
- Exact-head CI [run #2306](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48423136455) succeeded: Gradle/SDK setup, Kotlin compilation, unit tests, Android test compilation, lint, Quran catalog builder/signature tests, pinned Quran.ws archive validation and Tanzil package validation all passed.
- Stable Debug signing certificate check passed. APK build was skipped; no new APK exists from this run. No device acceptance is claimed.
- The supplied URL is present as Download Center default on main. The `quran-content` branch still does not exist; catalog URL is not live (404), and no signed catalog has been published.
- Publishing remains blocked until the dedicated `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64` GitHub Actions secret is available and the manual `publish_catalog=true` workflow is run. The private key must never be sent in chat. The current GitHub connector exposes no workflow-dispatch action, so manual dispatch cannot be performed from this session.
- Next: verify/configure the dedicated publisher secret in GitHub Settings (without revealing it), manually run the publisher workflow, verify both `catalog.json` and `catalog.json.sig`, then produce a Debug APK and test download/install/offline reading on tablet and phone.

---

## 2026-12-10 — User-provided signed catalog URL wired into Download Center

- The supplied stable URL is now the default catalog URL in `QuranDownloadCenterRepository`; a previously saved custom URL remains respected and the field remains editable.
- Download Center explains signature verification and that catalog publication is still pending.
- GitHub confirms the `quran-content` branch does not yet exist (raw catalog URL currently returns 404). Do not claim the catalog is live or downloads are available.
- Exact-head CI for latest code/docs is pending: [run #48423058284](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48423058284). PR #83 remains Draft and unmerged.
- After CI success, review and merge; then manually publish the signed catalog. This requires the dedicated Ed25519 secret already described in `docs/quran/CATALOG_PUBLISHING.md`; no secret was read or changed.

---

## Mushaf pages — current integration checkpoint (2026-12-10)

- Active consolidated Draft PR: [#83](https://github.com/Mohammedazizhedia/Azkar/pull/83), based directly on main `03a6c94379858dd31eb38ceb688b4fa9ed31e437`.
- Reader wiring: loads the separately installed Quran.ws `data-v0.7.0` QVP page from `QuranWsPageStore` off the UI thread and displays it through `QuranWsPageSurface`; page navigation and Daily Plan page progress remain connected. Tanzil text storage is not replaced.
- Publisher wiring: adds the pinned `madinah_pages` entry to the Ed25519-signed catalog only after exact archive size/SHA-256 checks and the full upstream 604-page/internal-file verification.
- PR #82 was closed as superseded after its reader change was copied into PR #83; no code was discarded.
- Exact-head Actions run for the consolidated PR is queued/pending; no CI success is claimed yet.
- Catalog publication still requires `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64` matching the Android-pinned Ed25519 public key and an explicit manual `publish_catalog=true` dispatch. No key was accessed and no catalog was published.
- No merge, APK, Release output, or physical-device acceptance is claimed. Preserve VERSION/build, application ID and Android signing identity.
- Next: exact-head CI, code review, merge after gates pass, confirm/configure the dedicated catalog secret without exposing it in chat, manually publish, then test download/install/read offline on Huawei MatePad 2023 and an Android phone.

---

## Daily Plan Dhikr session navigation — implementation batch (2026-12-09)

- Work branch: `feature/daily-plan-dhikr-session-mainline-2026-12-09`, created from current `main` HEAD `38e9312941b46ae9314fe23d3c532cb348081f8e`; the older `feature/daily-plan-dhikr-session-2026-12-07` is divergent (33 ahead / 394 behind) and is reference-only, not merged.
- Replaced single-item routing with a date-scoped unified session containing every Dhikr task in that selected date's plan. Session membership is resolved against canonical V11 IDs, de-duplicated, unknown IDs discarded, and rendered in canonical source order using the normal Dhikr list/card UI.
- Counter/target/progress storage remains keyed by canonical Dhikr ID. Returning with system Back or the list toolbar returns to the same plan date; the exact selected date is retained rather than reducing the return target to Today/Tomorrow only.
- Added JVM tests for cross-group session membership, canonical ordering, duplicate IDs, non-Dhikr tasks and unknown IDs.
- CI has not yet been observed for this branch. This is a focused navigation implementation batch, **not completion of all Issue #24**. Session-only visibility/undo, reminder scheduling, missed-task reporting, rollover and device acceptance remain to be verified/implemented as applicable. No APK or device test is claimed.
- Scope guard: no prayer, Mushaf/QVP, widget, bubble or curtain implementation changes; V11 remains the sole bundled Dhikr content source.

---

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

## Current authoritative coordinator state — 2026-12-09

- **Observed main HEAD:** `0f7b233469531e9efc3b3b563917e5e1680bb72d`.
- **Daily Plan integration branch:** `integration/daily-plan-mainline-2026-12-09`, based directly on the observed main HEAD; source transplant commit: `b4aa2aae6becdae30f952cf0a6417ecf631a4473`.
- **Review PR:** [#73](https://github.com/Mohammedazizhedia/Azkar/pull/73), open Draft, unmerged; review the latest Actions run against the exact current PR HEAD before acceptance.
- **PR #43 reference state:** open, Draft, unmerged; head `2ed659e3bee2880f7de2cd94bd912b3ed51bc74e`, base `9dda899b7c9fd0fa46b07caf7d7048a84dfb1187`. Current compare against main: 120 commits ahead / 145 behind, diverged, not mergeable. Do not merge or rebase that branch.
- **Transferred scope:** 14 Daily Plan/calendar Kotlin source and test files plus `docs/DAILY_PLAN.md`. The current-main `MainActivity.kt` was preserved; its existing Daily Plan callbacks and `QuranWirdTargetResolver` contract were checked against the transferred screen signature. No MainActivity change was needed.
- **Preserved scope:** all mainline Quran.ws/QVP installer and Quran source work, V11 content, prayer changes, outside-app bubble/curtain integration, Android workflow, version/build identity and signing configuration remain inherited from main. No bubble/curtain implementation file was changed.
- **UI source included:** full-screen vertical scrolling for the Daily Plan page and a visible Hijri-calendar action; these are source-level changes, not device-accepted UI.
- **Exact-head validation passed:** Actions run [#2243](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48373303823), run ID `48373303823`, completed `success` on exact PR HEAD `aea40c66567e4472539b5237e69f3184ebdde34c` (2026-12-09 18:41:17 UTC). Kotlin compilation, 362 JVM tests (0 failures / 0 ignored), Android instrumentation-source compilation, Debug+Release lint (0 errors; 36 warnings), Quran.ws Hafs QVP data-v0.7.0 verification, Tanzil offline package validation/upload, and stable Debug keystore fingerprint verification all passed. The instrumentation tests were compiled, not run on a physical device. APK job was skipped; no APK was produced. Reports artifact `azkar-quality-reports` (ID `16322756041`) and Quran package artifact (ID `16318158834`) are available until 2026-12-23.
- **Remaining acceptance:** review the complete feature behavior and test on Huawei MatePad 2023 and an Android phone; CI success does not prove runtime/device behavior.
- **Delivery boundary:** no APK, Release artifact, merge, version/build change, package-ID change, signing-key change, or physical-device acceptance is claimed.
- **Canonical ownership:** `main` remains the source of truth for all existing product code and cross-workstream state; this integration branch owns only the proposed Daily Plan/calendar delta until review and merge. Detailed feature behavior is owned by `docs/DAILY_PLAN.md`.

---

## Coordinator checkpoint — 2026-12-08 18:30 UTC

**Main SHA recorded at this historical checkpoint:** `8d315638a4c4488fa488c6fb76a5c6dc787dc692`. Product version `0.3.0-dev`; build/versionCode `10`; Debug only. No Release build is authorized.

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

## Daily Plan & Dhikr — expanded implementation checkpoint (2026-12-07)

- Focused tracker: [Issue #25](https://github.com/Mohammedazizhedia/Azkar/issues/25); draft PR: [#26](https://github.com/Mohammedazizhedia/Azkar/pull/26).
- Branch: `feature/daily-plan-dhikr-experience-2026-12-07`; current branch head: `a83ceacb5b80db70cb16f252fd1294ae346f8393`.
- Added since first slice: unique undo event identity; paint behind status/navigation bar insets before safe-area padding; compact labeled reorder menus for categories/custom groups/group members/plan tasks; benefit and source fields on date-bound Dhikr tasks; two priority Dhikr slots per plan; settings controls for normal plan reminders and optional missed-priority reminders; missed reminder after the scheduled due time; Today/Tomorrow launch routing from notifications.
- First CI validation: Actions run #1740 succeeded on earlier SHA `cbca52bc81b9c5fa710b74d319d79b8b4523817d` (JVM tests, instrumentation source compilation, lint, Debug APK assembly, signature/metadata verification and artifact upload). APK SHA-256: `470936ce2e30277d3039b2a05d9e22f5a039102565f54496cdfcea8f09580417`. This build does **not** contain the later changes listed above.
- **Latest checkpoint validation is pending:** no CI result or APK is claimed for `a83ceacb...`. Physical device acceptance remains pending.
- Version remains 0.3.0-dev / build 10; Debug only. No Release build.

## Focused implementation in progress — Daily Plan & Dhikr (2026-12-07)

- User approved a focused workstream limited to Daily Plan and Dhikr experience; Mushaf, prayer, widgets, and unrelated settings/features are out of scope.
- Tracker: [Issue #25](https://github.com/Mohammedazizhedia/Azkar/issues/25), linked from master roadmap Issue #1.
- Branch: `feature/daily-plan-dhikr-experience-2026-12-07`; current branch head at this checkpoint: `75069cb74a83d98120f3d632ff37ea61423d748c`.
- Source changes staged in this branch: bounded in-session Dhikr completion undo model and tests; visible multi-step Undo control; reopening/changing Dhikr lists restores temporary hidden completions without changing counter history; plan task navigation carries its selected date into completion synchronization; Tomorrow save confirmation clarifies midnight rollover; Dhikr toolbar secondary actions moved into a labeled dropdown.
- Existing stable-ID group selection, overlapping-selection deduplication, date-keyed Today/Tomorrow storage, and midnight date rollover were present before this workstream; they still require focused regression and device validation.
- **Validation status:** no CI test/lint/build result exists for this branch yet; no new APK has been produced; no phone/tablet acceptance has been performed. Do not mark any of these changes complete until the PR workflow passes.
- Product version remains 0.3.0-dev / build 10; Debug only.

# Azkar — Project State

**Last updated:** 2026-12-07 14:32 UTC  
**Product version:** 0.3.0-dev  
**Build number / Android versionCode:** 10  
**Repository:** https://github.com/Mohammedazizhedia/Azkar  
**Branch:** main  
**Latest merged change:** PR #22 — https://github.com/Mohammedazizhedia/Azkar/pull/22  
**Merge commit:** 38b23c18d41c280ae33c74a8007d8e3ad20156ef

## Current verified state
- V11 is the sole bundled adhkar encyclopedia source: `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`, copied from Dropbox `/AZKAR/Alzekr Encyclopedia/موسوعة_الأذكار_الشاملة_V11.json`.
- The bundled title is normalized to V11. The source declares 291 master records; the importer excludes the one technical application-feature record and stages 290 dhikr records.
- Importer regression assertions: 349 placements total, 348 assigned to sections and one retained as unassigned; 25 distinct section IDs. Source reliability labels are preserved as metadata and are not treated as independent religious verification.
- Old V10/V10_2/235-placement source packages and legacy seed data are not merged into the active startup content. The one-time migration replaces old content package revisions while keeping counters, favorites, notes, and personalization in separate stores.
- JSON source importer supports the V11 `master_items` / `total_unique_items` / `by_sheet` matrix format; canonical user-import JSON is schema v1 and remains a separate format. CSV/XLSX import paths and Arabic repetition parsing include regression coverage; real device/provider import acceptance is still pending.
- PR #22 was merged into main at `38b23c18d41c280ae33c74a8007d8e3ad20156ef`.
- GitHub Actions Android Build run #1736 (run ID `47837461222`) completed successfully on 2026-12-07. The Debug APK, versioned ZIP, metadata/checksum package, and quality reports were uploaded. Verified APK: `Azkar_v0.3.0-dev_build10_debug.apk`; application ID `ai.bfb.azkar.debug`; version `0.3.0-dev`; build/versionCode `10`; SHA-256 `58c27092fe66add4ac353fd94974aeaa5a231a90ac30b374e4449d48c3652e0f`. Artifacts expire 2026-12-21.
- No Release APK was built. Physical installation and runtime acceptance on Huawei MatePad/Samsung devices have not been verified by this CI run.
- The V11 source is bundled as DRAFT content. No religious verification or editorial approval is implied.

## Immediate remaining gates
1. Test JSON, CSV, and XLSX import end-to-end through Android's Storage Access Framework on real Huawei/Samsung devices, including MIME type and display-name variations.
2. Review importer diagnostics and user-visible errors for malformed/unsupported files; legacy XLS remains unsupported.
3. Complete Mushaf acceptance. Dropbox `/AZKAR/Elmoshaf` contains the integration prompt and consolidated code reference only; no Quran text/page package, tafsir, tajweed data, glossary, translation, or recitation audio assets were found there.
4. Validate prayer/Adhan delivery, RTL phone/tablet UI, accessibility, widget actions, and data safety on physical devices.

---

> Historical checkpoints below are retained for traceability. Any older status, branch, build, or validation statement below is superseded by the verified execution record above.

**Last updated:** 2026-12-07 11:20 UTC
**Product version:** 0.3.0-dev  
**Build number:** 10  
**Android versionCode:** 10  
**Repository:** https://github.com/Mohammedazizhedia/Azkar  
**Visibility:** Public · **Branch:** feature/mushaf-json-merge-2026-12-07 (PR #21; not merged)
**Interactive execution roadmap:** https://github.com/Mohammedazizhedia/Azkar/issues/1
**Roadmap mirror:** `docs/ROADMAP.md` · **Active phase:** P0 — reproduce and repair adhkar file import  
**Current native implementation:** Android Kotlin + Jetpack Compose + Glance  
**Approved platform scope:** Android Native + HarmonyOS Native (separate implementation)

## Latest branch execution — 2026-12-07 11:20 UTC
- Active review branch: `feature/mushaf-json-merge-2026-12-07`; PR #21 remains draft/open and is not merged.
- **Single adhkar source:** `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`, sourced from the user's `موسوعة_الأذكار_الشاملة_V11.json` (declared 291 unique master records).
- Removed the older draft/source copies, the legacy seed batch, the old imported Dropbox DRAFT package, and the JSON merge implementation. The branch's content asset folder now contains only the V11 source JSON.
- App startup imports this source directly. A one-time local migration removes previous content-package revisions and installs the V11 DRAFT; counters, favorites, notes, and personalization remain in their separate stores. The migration marker prevents later launches from overwriting subsequent user revisions for the same source batch.
- The previous PR implementation that merged V11 with the legacy 235-placement package is superseded and must not be merged.
- No CI validation or APK has been produced for this branch yet. Target remains `0.3.0-dev`, build 10, Debug only.

## Current truth
The latest code-bearing source checkpoint is `ea25f9134fd90ccb32a86d1410d70661b5456404` (version 0.3.0-dev / build 10). It adds a V10-aware multi-sheet XLSX intake path, consolidated membership-matrix import, exact-text canonical deduplication, dynamic section discovery, subgroup metadata recovery, the opt-in ijtihadi count mode, persisted per-section/per-subgroup ijtihadi overrides, and configurable editorial-status markers. Regression-test sources were added for 100 dynamic JSON sections and V10-style XLSX structure. No build or tests have been run for this checkpoint. The V10 workbook's own index reports 322 placements / 264 unique materials, while some individual worksheet row totals conflict with that index; the new importer treats the consolidated membership matrix as authoritative and excludes the app-feature proposal from countable dhikr. The original XLSX has not yet been imported through the app or approved as content. The last verified evaluation build remains GitHub Actions #1325 on source commit `24fcb2c7bf67748a2b81ea38a70761750b65c8c5`: 151 JVM tests passed, instrumentation-test sources compiled, lint had 0 errors / 33 warnings, Debug APK assembly, package/version/signature verification, and APK/ZIP/checksum uploads succeeded. Emulator instrumentation execution was skipped, and Samsung/Huawei physical-device acceptance remains pending. No current-HEAD APK or test pass is claimed.

## Implemented source features (build-10 source checkpoint; physical-device validation pending)
- Content schema v1, JSON codec/validator, revision staging, review, fingerprint-gated approval, approved snapshots, rollback, and bundled DRAFT fallback.
- First batch: 47 canonical records and 46 placements (24 morning / 22 evening). Religious text, virtues, and references remain user-submitted and not independently reviewed.
- Counter progress repository retaining legacy preference keys; sheet-derived initial repetition defaults and selectable alternatives (latest parser audit: 174 fixed, 42 selectable, 38 open/conditional/editorial-review entries); progress-preserving target changes; persistent global/category/subgroup/per-item target inheritance; group-wide target editing; list completion policies with Undo; Focus Mode recovery and session history.
- Daily-plan and Home preview show the linked dhikr text rather than numbered encyclopedia titles; existing schedule, reminder, progress, and completion settings are unchanged.
- Leaf categories can be configured to open directly; categories with subgroups retain the hierarchy and existing show-all action.
- Unified dhikr-card presentation for Quranic braces, centered basmala, surah/ayah reference footer, and category/subgroup path; source and virtue remain available in the existing expandable details section.
- Custom groups support create/edit/name/description/color/member selection and reorder; duplicate names are rejected without changing existing IDs or order.
- Favorites and per-dhikr local notes (notes are currently plaintext on-device).
- Multi-select individual adhkar, select the current collection, select multiple built-in groups and custom groups, save selected adhkar as custom groups, share via Android Sharesheet, and export TXT, Markdown, JSON, CSV, and HTML. CSV includes UTF-8 BOM and spreadsheet formula-injection mitigation.
- Reading-screen selection mode now exposes Save as Group, Export, and Share directly in a compact action panel, alongside Select All and Clear; batch actions are disabled when nothing is selected. Completed dhikr cards show a small completion indicator beside the title when the personal counter reaches its target. These are presentation/usability changes only.
- CSV and JSON import into DRAFT content packages; XLSX intake iterates eligible category worksheets and excludes index/consolidated/development-map sheets. Real-workbook/provider compatibility validation remains open.
- Custom dhikr groups in a separate local store.
- 30-day soft-delete trash with restore, Undo after deletion, and expired-item hiding. Canonical seed content is not mutated.
- Counter event history, daily/7-day/30-day summaries, 7-day activity bars, and current streak calculation.
- Widget Studio with multiple independent AppWidget IDs, per-instance layouts/elements/theme/text selections, text editor, pinning, ordering, preview, Arabic date/clock, Hijri date adjustment, and manual/calculated prayer schedule settings.
- Dashboard widget: Arabic weekday, clock, Gregorian date, Umm al-Qura Hijri date, prayer timetable, next prayer, remaining time, selected independent text, and per-instance theme/layout choices.
- Offline solar prayer-time calculation options: Egyptian General Authority, Umm al-Qura, Muslim World League, North America, and Karachi; Standard/Hanafi Asr and high-latitude twilight rules. Widget Studio can request coarse/fine location permission only after the user taps its location action; manual coordinate entry remains available. Calculated values are estimates and require local verification. Polar sunrise/sunset cases fail safely instead of fabricating values.
- App-linked widget counter element with +/− actions reading/writing the canonical counter repository and recording counter activity.
- Twenty-eight named app theme directions are available (16 legacy + 12 approved digital/glass themes), each with Light and Dark palette variants and System/Light/Dark appearance modes. Widget Studio has corresponding theme mappings. Palette contrast, color consistency across every screen, and tablet rendering still require a full visual review.
- Accessibility controls for font scaling, reduce motion, and counter haptics. Full accessibility audit remains pending.
- WorkManager best-effort widget refresh request every 15 minutes, plus the provider's 30-minute periodic fallback. Android may defer work; countdown is not minute-accurate.


## Latest update — 2026-12-07 (after build 10 baseline)

- Version remains `0.3.0-dev`; build number and Android versionCode remain `10`. No version bump or build was initiated.
- XLSX import now discovers section columns dynamically and uses the consolidated sheet's membership checkmarks to build the actual placements. Individual category sheets are consulted for order, subgroup headings, and local repetition wording.
- The import pipeline deduplicates exact matching dhikr text into canonical records while retaining separate placements, source references, editorial status, and source ijtihadi wording.
- The source workbook's index declares 322 placements / 264 unique materials. Because some section-sheet row counts do not match the index, the consolidated matrix is authoritative. The single app-feature proposal is not surfaced as a dhikr card.
- The current app content is not silently replaced. Imported V10 content remains a DRAFT and must pass the existing review/approval flow. User counters, personal target overrides, favorites, notes, custom groups, and ordering remain separate.
- Ijtihadi mode is off by default. It applies only when enabled; existing normal targets and completed progress are preserved. Per-section and per-subgroup overrides are independent.
- Editorial marker styles are side bar, corner mark, and colored border; each can be disabled globally. Textual status labels remain visible in expanded details.
- Tests are authored but unexecuted; no APK exists for this source checkpoint.

## Important boundaries and known limitations
- The approved bilingual launcher artwork is present at `brand/icon/azkar-launcher-original.png`; generated density-specific launcher PNGs and adaptive/round launcher resources are committed. `AndroidManifest.xml` references both `@mipmap/ic_launcher` and `@mipmap/ic_launcher_round`. The artwork currently in the repository was recovered from the previously shared Dropbox copy; it has not been verified byte-for-byte against the separate Google Drive file.
- Stage 3 final screen mockups, accessibility review, and final on-device visual approval remain open.
- App theme palettes are preliminary; contrast, RTL, typography, tablet layouts, and real device rendering require validation.
- Prayer calculation is offline and approximate; it is not a substitute for the user's official local timetable. Location is opt-in from Widget Studio and only used to fill coordinates after a user action; manual entry is also supported. No background location tracking or live official timetable feed is implemented. Local-file Adhan playback and prayer scheduling source now exist, but device delivery/playback is not yet validated.
- Widget countdown refresh is best effort, not per-minute exact. Launcher resize and device-specific widget layouts have not been tested.
- App-linked widget actions and per-instance linked-counter configuration are source-implemented but not yet built or device-tested.
- Direct XLSX import iterates category worksheets and excludes index/consolidated/development-map sheets to avoid duplicate records; real-workbook/provider compatibility validation remains open.
- Content batch 1 remains DRAFT / unverified. No religious verification or approval is claimed.
- Quran task progress now fails visibly on malformed stored JSON and refuses to overwrite it; regression instrumentation source was added but remains unexecuted. Weekly history currently degrades malformed historical-day progress to zero in its summary and needs a separate visible integrity indicator.
- Notes, counters, custom groups, widget content, and preferences are local-only. Notes are plaintext; encryption, backup, and sync are not implemented.
- No complete Quran/Hafs, tafsir, recitation, Qibla, or Hijri data package with licensing/source checks is bundled.
- Native HarmonyOS app/widget source is not present yet.
- Professional additions (Azkar Intelligence, Smart Counter Recovery, Universal Widget Actions beyond the linked counter, Content Integrity Center, design preset marketplace, compatibility engine) are not complete.

## Build and signing
- Android application ID: `ai.bfb.azkar`; Debug adds `.debug` and is distributed as `ai.bfb.azkar.debug`.
- Current product version/build: `0.3.0-dev` / `10`; Gradle reads the root `VERSION` and `BUILD_NUMBER` files.
- Evaluation workflow is Debug-only. Do not build or distribute a Release APK in this phase.
- Last successful evaluation run: [Android Build #1325](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47672548672), source commit `24fcb2c7bf67748a2b81ea38a70761750b65c8c5`.
- Run #1325: 151 JVM tests passed; instrumentation sources compiled; emulator execution was skipped; lint had 0 errors / 33 warnings; Debug APK, version metadata, signature verification, ZIP, manifest, and checksums uploaded.
- Source changes after build #1325 include importer provider detection/IO staging and CSV repetition safeguards, Quran reflection and sequential wird logic, and additional regression-test sources. These changes have not been executed or validated by a current-HEAD build.
- Build 10 Debug signing certificate differs from build 8. Do not assume update-over-install compatibility and do not recommend uninstalling before backing up user data. A stable protected signing key and device-side fingerprint comparison remain required.
- Huawei security reputation, actual installation, emulator instrumentation execution, and physical-device acceptance have not been verified.

## Immediate validation and remaining work
1. Reproduce the reported adhkar file-import failure end-to-end on Android Storage Access Framework providers before changing the importer; add picker-to-stage instrumentation coverage.
2. Verify JSON, CSV, and real XLSX workbooks (including Huawei provider MIME/display-name behavior), DRAFT staging, error visibility, and data preservation. Legacy .xls is explicitly unsupported.
3. Complete prayer and Adhan validation: multi-date/city comparison with official Egyptian tables, alarm delivery, URI permission persistence, audio focus, Doze, reboot, and timezone changes.
4. Run the manual emulator-backed instrumentation workflow only when authorized; physical Samsung/Huawei testing remains a separate acceptance gate.
5. Complete responsive phone/tablet RTL, typography, accessibility, Home/Daily Plan, Settings Studio, widget, and Quran acceptance.
6. Keep HarmonyOS native development as a separate ArkTS/ArkUI deliverable; no native HarmonyOS source is present yet.
7. Continue security/privacy review, including plaintext local notes, backup/restore design, signing continuity, and corrupt-storage recovery.
8. Use `AGENT_TASKS.md` and `docs/AGENT_EXECUTION_PLAN_2026-12-06.md` as the centralized work board and execution plan. Do not dispatch a build until the user explicitly requests an evaluation build.
## Data safety invariants
- Never overwrite counter progress, favorites, notes, sessions, custom groups, trash, or widget configuration during content imports or seed updates.
- A new imported content package is always DRAFT. Only explicit review and fingerprint-gated approval may update the active package.
- Preserve Quranic/Arabic body text exactly as entered; never claim religious verification without a genuine editorial review.
- Do not silently reset unreadable user-owned storage.
- Do not commit keystores, passwords, API tokens, or private signing data.

## Next-session handover
Read this file, docs/HANDOVER.md, ROADMAP.md, docs/TEST_PLAN.md, and docs/WIDGET_STUDIO_SPEC.md before editing. Start by checking the latest CI run for current HEAD. Continue from the active source state above; do not rely on historical CI runs.



- Sharing now offers the same five formats as export (TXT, Markdown, JSON content package, CSV, HTML) through Android Sharesheet. Personal notes are excluded by default; the optional note switch applies to TXT/Markdown/CSV/HTML, while JSON remains a canonical-content DRAFT package.
- Added a technical Content Integrity Report for current/staged packages: unverified record count, missing references/virtues, duplicate-body groups, and unlinked placements. It explicitly does not claim religious verification.
- Added offline Qibla bearing calculation and a configurable widget element. It uses manually entered coordinates and true-north bearing only; no magnetic compass sensor is implemented.

## User-requested premium appearance and preset compositions — 2026-12-04
- The user requires widgets as a first-class feature on Samsung S25 Ultra and Android tablets, with multiple instances, multiple sizes, distinct combinations, and per-instance control of colors, fonts, content, and actions. HarmonyOS 4.2 requires a separate native implementation and validation.
- Added per-instance background modes: SOLID, GLASS, and TRANSPARENT, plus adjustable opacity (20–100%). GLASS is a translucent color layer, not a live blurred backdrop; launcher rendering of alpha/transparent backgrounds varies and must be device-tested.
- Added ready-made composition presets in Widget Studio: Time & Date, Prayer Board, Full Daily Dashboard, Texts & Adhkar, Dhikr Counter, and Prayer & Qibla. Each preset remains editable through element selection and reordering.
- The widget configuration repository reads older records with safe defaults (solid, 78% opacity) and persists new appearance fields per AppWidget ID.
- New unit and instrumentation assertions cover background mode/opacity; sources are authored only until the current HEAD build and test run completes.
- Do not claim glass blur, per-minute countdown, resize compatibility, or S25 Ultra/tablet validation until verified on the actual launchers/devices.



## CI evidence — intermediate source checkpoint
- Run 47414578430 succeeded on commit 023bedda7c99d23c8d44f23f4314d6fb3d0fbd6a (build 5 / 0.3.0-dev): 59 JVM unit tests passed, Android lint completed with 0 errors and 9 warnings, Debug APK and signed Release APK packaging succeeded. Release artifact SHA-256 was checked against the workflow checksum file.
- This run predates the later Qibla, content-integrity, multi-format share dialog, local smart suggestions, build-6 version bump, and the new emulator/signature-verification workflow steps. It is **not** evidence that current HEAD is validated.
- Current source version is 0.3.0-dev / build 6. The latest HEAD still needs a fresh full CI run, including emulator instrumentation and apksigner verification.
- Lint warnings included the missing custom launcher icon resource and dependency/target API notices. The exact bilingual icon selected by the user is still not available as a repository image asset.


## Quran and prayer implementation increment — 2026-12-04
- Added Quran package provenance contract: Hafs 'an Asim, Uthmani script, required source/license/version, 114 surahs, 6,236 ayahs, and SHA-256 metadata. Added SHA-256 verification before a future package loader can expose data.
- Added exact ayah text model, page/juz/hizb metadata, bounded tajweed ranges, and search-only Arabic normalization. The original ayah string is never mutated by search normalization.
- Added optional tafsir package metadata contract for Ibn Kathir, al-Tabari, al-Sa'di, and al-Muyassar; exact edition and redistribution licensing must be verified before download/bundling.
- Added per-prayer corrections (-30 to +30 minutes) for Fajr, Dhuhr, Asr, Maghrib, and Isha. Values persist backward-compatibly and are editable in Widget Studio; applied to manual and calculated widget schedules.
- Prayer calculation remains an estimate; local authority cross-check, DST boundary tests, optional location integration, Adhan, compass, and Hijri source/convention remain open.
- No complete Quran corpus, Mushaf page images, tajweed color dataset, tafsir corpus, recitation audio, package installer, or Quran reader UI is included yet. Do not claim Quran/Tafsir completion.
- Added docs/QURAN_TAFSIR_SOURCES.md and docs/PRAYER_ENGINE.md to record source/license/accuracy gates.



- Added direct XLSX workbook import for the first worksheet alongside CSV and JSON. It has compressed/uncompressed size limits, entry/path limits, secure XML parser settings, macro-workbook rejection, formula-cell rejection, and converts imported rows into DRAFT / USER_SUBMITTED_UNVERIFIED content packages.


## Appearance and reading preferences — 2026-12-05
- Added persisted font-family choice (system, sans-serif, serif, monospace), font scaling, line-spacing control, and card-corner-radius preference to the settings model.
- Added editable custom HEX accent and background colors; valid values are persisted locally and applied to the active palette while preserving all sixteen built-in themes. Clearing either field restores the selected theme's original color.
- The main dhikr reading cards now apply the selected font family, line-spacing multiplier, and adjustable corner radius. Other screens may still use their existing typography styles; broader typography consistency and physical-device review remain pending.
- These changes are source edits only until the current GitHub Actions build and tests complete. No APK is being represented as verified yet.


## Visual identity consolidation — 2026-12-05
- Expanded the app Material 3 color scheme from a small subset to coordinated primary, secondary, tertiary, surface/background, variant, on-colors, and outline roles derived from the selected palette.
- The Android status and navigation bars now follow the active light/dark palette, including matching system icon contrast.
- Theme tiles now preview a miniature sample surface and typography, plus both light/dark accent colors and a selected-state marker; the appearance studio includes a live reading-card preview using the current font scale, line spacing, and card radius.
- These are source-level visual refinements. Device screenshots, contrast checks across all dialogs/screens, widget theme parity, and CI verification are still required before calling the visual identity complete.
- Follow-up build corrections: fixed malformed preference-key declarations and removed unsupported `enabled` arguments from Material 3 navigation drawer items, preserving guarded click behavior.

## Contrast audit and cross-screen visual unification — 2026-12-05
- Audited all 16 built-in Light and Dark palettes using WCAG relative luminance/contrast calculations for primary text, muted text, and accent against the page background and card surface.
- The initial audit found several Light muted/accent combinations below the 4.5:1 normal-text target (lowest observed 4.12:1). Added runtime contrast correction that minimally adjusts muted/accent foreground colors against both the selected page background and card surface; Material 3 on-colors now choose the higher-contrast black/white foreground.
- The Glance widget now uses the exact same shared 16 Light/Dark palette definitions as the app, including the selected app theme, system/light/dark appearance, and custom HEX accent/background when set to Follow App. Widget text/accent/muted colors are contrast-corrected against the opaque widget base. Custom app backgrounds also derive a nearby card surface and recalculate text contrast; system-bar icon polarity follows the actual background luminance.
- Widget refresh dispatch was corrected to update each Glance ID directly; the previous implementation recursively called itself and could overflow the stack when a refresh was requested.
- Added shared visual measurements and `AzkarAppearanceProvider`. Prayer, Quran, and Widget Studio now inherit the user's global font scale and font-family preference. Prayer cards and Quran ayah cards use the user's adjustable card radius; Quran ayah line spacing follows the global line-spacing preference. Both screens receive the app's active background/surface/accent/text/muted palette from the main shell.
- Remaining visual validation: screenshot review on phone/tablet, checks under custom HEX colors, all dialogs/controls and large-font settings, and contrast when a widget is configured with GLASS/TRANSPARENT backgrounds. Transparent widget contrast cannot be guaranteed against arbitrary launcher wallpapers.
- The latest historical CI run 47484305774 failed during JVM unit tests and subsequent APK build; it predates these visual changes and did not produce APK artifacts. A fresh [build] run is required before any build or install claim.
- The shared typography provider constructs a new Compose density using the device density and the user's font-scale multiplier; this is included in the current build verification checkpoint.
- Verification result: GitHub Actions run 47485022495 failed at Kotlin compilation. Exact errors: `window` was referenced without resolving the Activity window in the composable, and `QuranAyahInteractionCard` did not receive `cardCornerRadius`/`lineSpacing`. Both were corrected in commits `aeef57ecdd45a6a19027e69b82a1367695fc3e97` and `2117be5b74e98ad0906a4ca119ecb550640bf306`. A fresh build is required to verify these fixes.

## Latest handover — 2026-12-05 05:45 UTC
- GitHub main branch includes the contrast audit and cross-screen unification changes described above.
- Fixed two compiler errors reported by CI run 47485022495: system bars now use the Activity window obtained from LocalView context; Quran ayah cards now receive the shared card-radius and line-spacing parameters from QuranReaderScreen.
- Next validation: rerun CI with [build], inspect all Kotlin/test failures, then verify debug/release APK generation and signing. Physical-device visual review remains outstanding.


## Custom group studio — 2026-12-05
- Added custom-group metadata for an optional description and an individually selected six-digit HEX color. Existing saved groups remain readable through backward-compatible defaults (`#2F8F78`).
- Added a dedicated manager under Settings → Groups: create a group, edit its name/description/color/membership, search adhkar while selecting members, preview the selected color, and delete only the group after confirmation.
- Added a ten-color curated palette, group count limit display (100), empty state, and colored group markers in the group picker.
- Deleting a custom group removes only its grouping record; original adhkar, counters, favorites, and other user data remain untouched.
- The older drawer-based group editor remains available for membership/order management. Color and description are editable in the new Settings studio.
- Source changes are committed in `fb8d333`, `5b0d54b`, `88120e9`, and `ce8cb39`.
- Current validation: Android CI was started for the Settings studio commit (`47486389886`) and was still in Gradle setup at handover. The final interpolation/color-marker follow-up is newer than that run; a fresh build is required for the exact latest HEAD. No APK or device validation is claimed.

- Compatibility follow-up: the legacy drawer editor now preserves the saved description and color when changing group names or membership. This prevents older edit flows from resetting the new appearance metadata.
- Exact latest source after that compatibility fix: `aaf6fd5`. A new CI run is required for this exact HEAD; earlier in-progress runs target earlier commits.


## Repository and group safety audit — 2026-12-05
- Removed 24 obsolete tracked files in commit `f951cc2`: the entire nested `extracted/Azkar_Android_0.1.0` project snapshot and the stale `Azkar_Android_0.2.0-dev.zip` archive. Neither is part of the root Gradle build; the current root project is the only active Android source.
- Exact duplicate blob audit found no duplicated current Kotlin source files. The duplicate seed JSON is intentionally retained as documentation/source and packaged runtime asset. Identical launcher square/round PNGs and adaptive XMLs are retained as separate Android resource names.
- Custom group edits now replace the existing item in-place rather than moving it to the end of the user's custom order.
- Group storage read failures are now surfaced explicitly with a retry action; creation is blocked while storage cannot be read, rather than silently presenting corrupted/unreadable data as an empty list.
- Color swatch tap targets were increased to 44dp.
- Added Android instrumentation coverage for editing without reordering, description/color persistence, and backward-compatible defaults for legacy groups.
- Latest source changes need a fresh CI run; earlier JVM test success applies to the earlier source checkpoint only.


## Latest audit handover — 2026-12-05 06:10 UTC
- Repository hygiene cleanup: `f951cc223e7b233728138372f7a32669132c2c94` removed the obsolete nested 0.1.0 snapshot and stale 0.2.0-dev ZIP archive.
- Group safety follow-ups: `b3ba00fccab80940e035fa7878232326bceca7bf` adds explicit storage-read error/retry handling and 44dp color targets; `4ca200b4a8a605b93f5694ba5a35017657ca43c3` preserves group ordering on edits; `5ec46bdb3f3cdb389fb758e8c4da956c631682a9` adds Android instrumentation coverage for edit ordering, metadata persistence, and legacy defaults.
- Documentation corrected: README now reflects the committed bilingual launcher asset and opt-in location permission; HANDOVER was replaced with the current version baseline; historical validation evidence remains in docs/PROJECT_STATUS.md.
- The earlier CI run `47486463943` passed JVM unit tests but was still executing Android instrumentation on its older source SHA `b281d891`. It does not include the above group safety changes.
- This handover commit is marked `[build]` to run current-HEAD unit tests, emulator instrumentation, lint, Debug/Release packaging, signing verification, and artifact upload. Do not report completion until the run and artifacts are inspected.

- Removed obsolete `.github/workflows/bootstrap-signing-key.yml` and `.github/workflows/extract-azkar.yml`. Signing secrets are already configured; ZIP-based extraction is no longer part of the workflow.
- Refactored custom-group serialization into one persistence helper and added duplicate stored group-ID detection. The UI now shows a safe read error rather than treating unreadable data as an empty collection.
- The Android build workflow now has `contents: read` permission and verifies already-committed launcher assets. It no longer downloads the icon during builds or pushes generated commits to `main`.
- Added `dist/`, APK, AAB, and APKS output patterns to `.gitignore`.


## Repository hardening — final pre-validation checkpoint
- Removed the obsolete 0.1.0 nested project snapshot, stale 0.2.0 ZIP, one-time signing bootstrap workflow, and ZIP extraction workflow. The repository now has one active Android build workflow and one root Gradle project.
- Exact blob scan after cleanup: no duplicated current Kotlin source files. Retained only intentional duplicate assets (documentation/runtime seed JSON; separate square/round Android launcher resource names).
- Custom group repository serialization is centralized in one helper. Duplicate stored group IDs fail closed without clearing data. Edits preserve existing group order; UI surfaces read errors with retry and disables create until storage is readable; color targets are 44dp.
- Added Android instrumentation tests for group appearance persistence, edit-order preservation, legacy metadata defaults, and duplicate stored IDs not erasing preferences.
- Build is now reproducible and least-privilege: Android workflow uses `contents: read`, verifies committed icon assets without network access or generated commits, and no longer runs obsolete bootstrap/extract flows.
- Added `dist/`, APK, AAB, and APKS outputs to `.gitignore`.
- The older run `47487319337` targets pre-hardening commit `b3f4677`; JVM tests passed there, emulator instrumentation was still running. It does not validate the latest workflow or persistence refactor.
- This commit is the current-HEAD validation trigger. Inspect all test, emulator, lint, build, signing, and artifact steps before reporting a verified result.


## Storage-failure safety follow-up — 2026-12-05
- Widget Studio no longer silently treats unreadable prayer settings as defaults: it displays a warning, blocks save, and provides a retry that restores the persisted form values.
- Widget Studio's independent text library now surfaces initial read errors, disables adding new content until a successful reload, and provides a retry action. Failed refreshes remain non-destructive.
- Added an instrumentation test proving malformed prayer settings remain stored after a failed read.
- Prayer repository documentation now accurately describes user-initiated location selection in Widget Studio.
- These latest changes post-date the queued run `47487662284`; a new current-HEAD build is required after this commit.


## Additional persistence and recovery audit — 2026-12-05
- Focus-session storage now fails closed on malformed active-session/history data instead of silently returning null/empty history. Finishing a session cannot replace malformed history with a new partial history.
- Main UI surfaces focus-session storage failures, blocks starting another session until a successful reload, catches persistence/finish failures, and preserves the saved active session on history errors.
- App settings load failures are surfaced with a retry action. All settings writes are routed through a guarded persistence helper and are blocked while the stored settings cannot be read, preventing default settings from overwriting existing preferences.
- Main-screen custom-group selection now shows a read error and retry instead of silently hiding saved groups; it refreshes the home list after Settings group edits.
- Added Android instrumentation tests for corrupt focus state/history and malformed app settings remaining intact.
- Latest current-source changes post-date run `47487878458`; trigger a fresh build on this exact HEAD and inspect instrumentation, lint, APK packaging, signatures, and artifacts.


- CI now compiles `:androidApp:compileDebugAndroidTestKotlin` before emulator startup, so instrumentation source errors are caught even if the hosted emulator later times out.
- Current-HEAD validation run `47488346325` targets source `a70c7549`; it began JVM tests after setup/signing/icon checks. The workflow-only follow-up adds the pre-emulator test compilation gate and triggers a new run.


- Current latest-HEAD workflow run: `47488459882` for `ece61ff76a1b4772039bfc820b428aa158ae865f`; in progress at Gradle setup on last check. It includes the new instrumentation-test compile gate before emulator startup.


## Counter responsiveness fix — 2026-12-05
- Diagnosed a concrete main-thread stall in the counter path: each increment/decrement synchronously parsed the complete counter-activity JSON history and rewrote it with `SharedPreferences.commit()`. With up to 20,000 retained events, this work ran directly from the tap callback and could freeze the UI.
- Counter activity events now update the in-memory statistics immediately and persist on `Dispatchers.IO`; initial analytics history loading/pruning also runs on IO rather than during composition.
- Removed an unused smart-suggestion calculation that rebuilt candidate objects and sorted the full adhkar collection on every counter progress change. The value had no consumers in the UI.
- Triggered a fresh Android CI build for this source change. This improves a confirmed freeze risk, but a real-device ANR/crash is not claimed fixed until the user verifies the new build and, if it still occurs, provides the exact reproduction step or Android crash report.

- Follow-up commit `0313d71`: counter-triggered Glance refreshes are debounced for 400 ms and dispatched on `Dispatchers.IO`, coalescing rapid taps. This is an additional current-HEAD source change requiring a fresh CI run.


## Latest user acceptance feedback — 2026-12-05 07:31 UTC
- User rejected the current build as not yet professional/complete and reported: incorrect timezone and prayer times not loading; Quran lacks a download link and tafsir; visual design lacks professional polish and a clear Home destination; daily/tomorrow tasks must be scheduled, interactive, and deep-link to their exact sections; no live Qibla compass; custom group creation/editing is not discoverable or usable; no widget appears on the user's tablet.
- User reiterates the requirement for 30 or more genuinely different widget designs. Color variants alone do not count.
- Added the detailed, acceptance-oriented brief at `docs/USER_REWORK_BRIEF_2026-12-05.md`. It defines behaviors, acceptance tests, implementation order, and truth/licensing constraints. This documentation commit does not mean these features are implemented.
- Rework priorities: stability/current build; professional Home/navigation and discoverable group management; correct timezone/prayer loading and live sensor compass; actual widget discovery plus 30+ distinct presets; licensed Quran download/reader and tafsir; scheduled interactive daily plans/deep links; physical-tablet acceptance.
- Existing implementation facts remain: prayer engine is offline/manual-coordinate and approximate; no complete Quran/tafsir package or reader download flow is present; Qibla bearing is numeric only, not a sensor compass; Glance source exists but tablet launcher visibility is unverified; group manager source exists but user-facing discoverability/usability needs device acceptance.


## Reference-app direction — 2026-12-05 07:43 UTC
- User selected Athanotify (`com.athanotify`) as the prayer-times/Adhan/Qibla UX reference: https://play.google.com/store/apps/details?id=com.athanotify .
- User selected Wadiget (`com.wadiget`) as the widget gallery/editor/customization UX reference: https://play.google.com/store/apps/details?id=com.wadiget .
- Reviewed the public Google Play listings and available screenshot/gallery material. Athanotify's relevant patterns include a prominent next-prayer countdown, readable highlighted prayer schedule, selectable Egypt calculation method, per-prayer alarms/reminders, Qibla compass, Hijri calendar and weekly/monthly timetable. Wadiget's relevant patterns include a browseable gallery, faithful live previews, a visual editor, per-instance styling/content/tap actions, mixed/free layouts, and Arabic-first widgets.
- Detailed acceptance requirements and design notes are recorded in `docs/USER_REWORK_BRIEF_2026-12-05.md`. This is reference research/documentation only; none of these new functions are claimed implemented by this update.
- Preserve the existing Azkar brand and original widget compositions. Do not copy proprietary source, artwork, logos, or exact templates. Maintain the user's hard requirement for more than 30 (minimum 31) materially different widget compositions; palette/font/opacity variants do not count.
- Next implementation focus remains a redesigned prayer screen and a real Widget Gallery/editor, followed by device-level widget discovery/pinning/resize validation. Prayer accuracy and Android background/alarm constraints must be independently tested and disclosed.

## Home phase 1 — first implementation checkpoint — 2026-12-05
- Commit: `5e34de68230432f6c8437213b85ca5f857717ed9`.
- Reworked the Home header area with a compact, horizontally scrollable quick-access strip for Quran, prayer, widgets, daily plan/statistics, and custom groups.
- Each shortcut is wired to the existing destination/state flow; the drawer remains available as a secondary full navigation surface.
- Quick actions inherit the active Azkar palette, use restrained surface/border treatment, and keep the dhikr list/counter as the primary content below them.
- Existing counter progress, targets, saved preferences, custom group storage, and the 16 light/dark palette definitions were not intentionally modified.
- Scope is an initial navigation/layout pass, not the completed visual redesign. The next UI pass should refine hierarchy and spacing based on tablet/phone layouts and user review.
- Validation status: source committed; no build/test result is claimed for this checkpoint until a fresh GitHub Actions run completes against this commit.
- CI trigger: a full current-HEAD validation run is requested by the following documentation-only commit marked `[build]`; inspect the resulting run before treating this UI pass as build-verified.

## Home quick actions — follow-up — 2026-12-05
- Commit: `6871844ce76132c568d43dc114ebd38a7e7a564f`.
- Added a dedicated `الأذكار` shortcut that opens the existing navigation drawer so the user can choose the available dhikr collections.
- Added a dedicated `الإعدادات` shortcut wired to the existing settings screen.
- Both actions use the shared palette-aware quick-action component; no storage schema or dhikr/counter data was changed.
- Build/test status remains pending until the current CI run for the latest source revision completes.

## Home navigation refinement — 2026-12-05
- The seven Home quick actions remain available in a horizontally scrollable row, now rendered as compact 42dp icon-and-label chips instead of 82×66dp tiles. This returns vertical space to the primary adhkar list and counter without removing any shortcut.
- This is a source change only until the current-HEAD CI run completes and the screen is reviewed on the user's tablet.

## Home screen completion pass — 2026-12-05
- Commit: `5b1df72a6c32ca610bee2dc28e7c5361dce55986`.
- Kept all seven palette-aware quick actions and the compact horizontal chip treatment.
- Added a compact collection-progress panel with completed/total dhikr and a progress indicator. The total is computed from the selected collection (including completed-but-hidden items) while excluding trashed entries, so the completion behavior does not distort the progress denominator.
- Added a designed empty state for an empty favorites list or a collection with no currently visible adhkar, including a direct route back to section browsing.
- No counter values, repetition targets, saved notes, favorites, custom groups, or content records are rewritten by this UI pass.
- CI validation is required against this exact source commit; device visual acceptance remains pending on the user's tablet.
- Follow-up source correction: progress summary now interpolates both completed and total counts correctly (commit `5e6646fc9ff2af0fb0c0230bfcfecabf465af3e1`).


## Prayer phase 2 — live timezone and sensor compass checkpoint — 2026-12-05
- Added `QiblaCompass.kt`: uses Android's rotation-vector sensor, converts magnetic heading to true-north heading using the local geomagnetic declination, and rotates the Qibla needle relative to the live device heading. Shows sensor availability, heading, and accuracy/calibration guidance; falls back to the numeric true-north bearing when the sensor is unavailable.
- Updated `PrayerDashboardScreen.kt` to calculate and display the schedule using `ZoneId.systemDefault()` rather than the saved time-zone string. The current device zone ID is visible in the prayer header; this follows device timezone/DST changes instead of silently using an outdated saved zone.
- Existing location selection and Egypt calculation method remain available through the existing prayer settings panel in Widget Studio. Existing stored coordinates, manual schedule, offsets, and user preferences are not reset.
- This is a source implementation checkpoint, not completion of all prayer requirements. Individual Adhan/Iqama alarms, notification channels/permissions, weekly/monthly timetable, saved cities, location-derived timezone resolution, official Egyptian timetable cross-check, and physical sensor/device validation remain open. Prayer calculations remain estimates until independently checked against a trusted local authority.
- Build/test/device status: pending a fresh current-HEAD GitHub Actions run and physical tablet verification. Do not claim the compass has been calibrated or that prayer times are officially accurate.

- Follow-up correction before CI: both the dashboard clock/date and the calculation engine now use `ZoneId.systemDefault()`; previously the clock had been corrected but the calculated schedule still read the saved zone ID. This ensures one consistent device-local zone in both display and astronomical calculation.


## Prayer experience — Athanotify-inspired implementation checkpoint — 2026-12-05
- Added opt-in prayer automation preferences in `PrayerAutomation.kt`: per-prayer selection for Fajr/Dhuhr/Asr/Maghrib/Isha, pre-prayer reminder offset (0–60 minutes), prayer-time notification, smart quiet-mode toggle, and quiet duration (5–120 minutes).
- Added Android alarm scheduling for the next 31 local days. It uses exact-and-idle alarms when Android grants exact-alarm access and an inexact idle-compatible fallback otherwise. Alarms are refreshed after prayer schedule changes and after boot, device time/time-zone changes, app updates, or exact-alarm access changes.
- Added a pre-prayer reminder notification and a separate notification at the actual prayer time, plus a dedicated monochrome notification icon and Android 13+ notification permission flow.
- Added optional Smart Quiet Mode. With the user's special Notification Policy access, it applies Android Do Not Disturb (interruption filter NONE) at the configured prayer time and attempts to restore the previously active interruption filter after the selected duration. It preserves an active quiet-until deadline while schedules are refreshed. This is Android Do Not Disturb, not a guarantee that every OEM's ringer/media/alarm channels become fully silent.
- Added explicit in-app controls and permission links in the prayer dashboard. Alerts and quiet mode are OFF by default; no sound-mode change or notification is enabled until the user opts in and saves.
- Updated Widget Studio's prayer schedule save path to refresh prayer alarms after schedule/location/calculation settings change.
- No custom Adhan audio download/selection, Iqama countdown/reminder, Friday/Taraweeh schedule, flip-to-silence gesture, per-prayer sound profiles, weekly/monthly timetable UI, or Egypt official timetable validation is complete yet.
- Validation: current-head GitHub Actions build and unit tests are pending. Physical tablet verification is also pending; DND policy access, exact-alarm access, notification permission, reboot/time-zone recovery, and automatic restoration must be verified on the actual tablet before enabling Smart Quiet Mode for daily use.

- Scheduler refinement: prayer-time notification and quiet-mode entry now share one exact event per prayer (rather than competing alarms at the same timestamp), with a separate pre-prayer reminder and a separate quiet-mode restore event. This reduces same-minute alarm contention. The dashboard no longer reschedules repeatedly while the user drags a settings slider; scheduling occurs on screen entry, explicit save, and system recovery broadcasts.

- Final compile-readiness review added the missing Android `Context` import used by the prayer dashboard's permission-state checks. The current build run below is for the full feature checkpoint; a later tiny import-only fix is included in the follow-up build trigger.


## Prayer phase 2 — Iqama reminder checkpoint — 2026-12-05
- Added a separate opt-in Iqama reminder for each enabled prayer, scheduled relative to the calculated/manual prayer time.
- Added a configurable delay from 5 to 60 minutes (5-minute increments); default is 15 minutes and the feature is OFF by default.
- Iqama reminders use a distinct notification title/body and independent notification IDs, and respect Android 13+ notification permission.
- The reminder is a configurable elapsed-time notification after prayer time; it is not a live mosque timetable or a claim about a particular mosque's actual Iqama time. Users must set a suitable delay for their locality.
- No Adhan audio playback or licensed audio package is included in this checkpoint.
- Validation: JVM unit tests passed on the preceding source checkpoint. Android instrumentation execution failed in the hosted workflow; APK packaging was still running at the time of this update. This new Iqama source change requires a fresh current-HEAD build before it can be considered build-verified.

- CI trigger for the Iqama reminder implementation: current source checkpoint is requested for full build/test validation by the following [build] documentation commit. Inspect instrumentation, Debug/Release packaging, signature verification, and APK artifacts before reporting the result.


## Prayer phase 2 — Iqama settings UI correction — 2026-12-05
- Corrected the prayer dashboard layout so the Iqama reminder switch and delay slider are presented as their own controls, separate from Smart Quiet Mode. The prior nesting placed the Iqama controls inside the quiet-mode row and could produce confusing alignment on narrow screens.
- Corrected the dashboard's initial scheduling guard to include Iqama-only configurations. Previously, a user who enabled only Iqama reminders could save and schedule them, but the screen-entry refresh condition did not include that setting.
- This is a source correction only. The current CI run for the earlier Iqama checkpoint does not include this correction; a new build is required. No device-level UI or alarm-delivery verification is claimed.
- Android's official alarm guidance notes that inexact idle-compatible alarms can be delayed by Doze/battery restrictions; exact scheduling requires the user's special Alarms & reminders access on supported Android versions. The app therefore continues to disclose the inexact fallback rather than promise exact delivery when permission is unavailable.

- Current-HEAD validation trigger: the follow-up [build] commit requests JVM tests, Android instrumentation compilation/execution, Debug and signed Release APK packaging, signature checks, and artifact upload for the Iqama UI/scheduling correction above. Inspect the run and artifacts before reporting validation.


## Prayer phase 2 — weekly and monthly timetable UI — 2026-12-05
- Added an in-dashboard timetable with a weekly view (Saturday through Friday) and a monthly view covering every date in the current local calendar month.
- Each day displays Fajr, Sunrise, Dhuhr, Asr, Maghrib, and Isha using the same saved prayer-time source and calculation settings as the daily dashboard. The current date is visually distinguished.
- The view respects the device-local date/time zone and the existing 12/24-hour display preference. Manual schedules remain manual; calculated schedules remain estimates and are explicitly labeled as requiring local-authority verification.
- This is a presentation layer over the existing prayer calculation engine; it does not add a new official timetable source, GPS auto-detection, or claim Egypt's official timetable has been independently validated.
- Validation: source changes require a new current-HEAD CI run. No APK or physical tablet verification is claimed yet.

- Current-HEAD validation trigger: the following [build] commit requests JVM tests, Android instrumentation compilation/execution, Debug and signed Release APK builds, APK signature verification, and artifact upload for the weekly/monthly timetable UI and the preceding Iqama UI correction. Check the new run before reporting results.


## Prayer notification sound controls — 2026-12-05
- Replaced the single shared Android prayer-notification channel with five independent channels, one for each of Fajr, Dhuhr, Asr, Maghrib, and Isha. Prayer alerts, pre-prayer reminders, and Iqama reminders for a prayer use that prayer's channel.
- Added a per-prayer "إعداد الصوت" action in the dashboard. It opens Android's channel notification settings so the user can select the available notification sound and vibration behavior separately for each prayer. The channel is created before its settings screen is opened.
- Android owns notification-channel sound configuration after channel creation; the app does not claim to bundle or play a licensed Adhan recording. Existing users may need to configure the new channels once in Android settings.
- This is a source implementation checkpoint. It still needs current-HEAD CI validation and physical-device verification across Android versions/OEM settings screens. The previous run built and signature-verified Debug/Release APKs but its hosted emulator did not boot, so instrumentation execution was unavailable.


- Current-HEAD validation trigger for per-prayer Android notification channels and sound-settings shortcuts: this [build] commit requests JVM tests, instrumentation-test compilation/execution, lint, Debug/Release APK packaging, signing verification, and artifact upload. The previous run's only failed step was hosted emulator startup; Debug/Release APK packaging and signature checks passed.

- Follow-up source review caught and corrected the Iqama notification builder still referencing the legacy shared channel; it now uses the matching prayer-specific channel as well. This fix post-dates the initial trigger and is included in the next [build] validation commit.


## 2026-12-05 — Dedicated home dashboard correction
- Added a dedicated Arabic-first home dashboard as the default launch surface in `MainActivity`, instead of leaving the previous adhkar list screen as the first screen.
- Dashboard provides direct entry cards for morning adhkar, evening adhkar, after-prayer adhkar, favorites, Quran reader, prayer dashboard, widgets, and settings.
- Returning from the prayer, Quran, and widget screens now returns to the home dashboard.
- Existing content repositories, counter progress, settings, and feature screens remain in place; this is a navigation/home-surface change, not a replacement of stored data.
- Validation status: source change committed; CI must verify compilation and APK creation. Prior workflow `47501463421` built Debug and signed Release APKs and verified signatures, but its emulator instrumentation step failed because the emulator did not boot before timeout. This is an infrastructure/test-environment failure, not evidence that instrumentation assertions failed. Physical tablet verification remains pending.

## Approved visual identity — 2026-12-05 — 12 customizable themes
- User approved two coordinated theme families for the Azkar app: (1) Modern Islamic Digital with six distinct palettes/visual personalities, and (2) Soft Glass Digital with six calm, translucent/frosted-glass palettes. These are twelve theme presets under one consistent Modern Islamic Digital brand language, not twelve unrelated UI systems.
- Modern Islamic Digital family: Emerald Digital (default direction), Sky Digital, Gold Digital, Violet Digital, Nature Digital, and Night Digital.
- Soft Glass Digital family: Mint Glass, Sky Glass, Lavender Glass, Pearl Glass, Sage Glass, and Smoke Glass. The glass family must expose user-adjustable opacity, with a global default and optional per-component overrides where practical; preserve text/icon contrast and legibility at every supported opacity.
- Both families must support professional customization: theme selection with live previews, Light/Dark appearance where appropriate, adjustable transparency for glass surfaces, coordinated accent/background colors, and persistence of user choices. Existing theme/palette options and user settings must not be destructively removed during migration.
- User explicitly rejected the previously shown generic thin-line topic icons as visually mismatched. Do not reuse those icons as-is. Create a coherent custom icon language aligned with the app's digital/glass visual system: consistent geometry, optical weight, corner treatment, active/selected states, and scalable silhouettes. Icons should communicate Quran, adhkar collections, prayer, tasbih/counter, favorites, widgets, and settings while remaining restrained and immediately recognizable. Avoid decorative icon clutter.
- Islamic identity should appear through restrained crescent, mosque, and Mushaf motifs integrated into the interface, while technology is expressed through refined digital surfaces, progress indicators, subtle motion, and interaction—not excessive neon or visual noise.
- This entry records an approved design direction and implementation requirements only. It does not claim the twelve themes, theme studio, opacity controls, or redesigned icon set are implemented or device-validated. Next design gate: show a coherent theme-picker and representative Home/Adhkar/Quran screen concepts before applying the visual-system implementation. Preserve all existing user data and the approved Arabic launcher icon.

## Approved app-wide glass identity — 2026-12-05
- User explicitly approved applying a coordinated transparent/glass visual language across the **entire Azkar app**, not only the icons. This supersedes any interpretation that glass is limited to the Soft Glass theme family or widget backgrounds.
- Keep both approved theme families and all twelve presets: six Modern Islamic Digital palettes (Emerald, Sky, Gold, Violet, Nature, Night) and six Soft Glass Digital palettes (Mint, Sky, Lavender, Pearl, Sage, Smoke). Preserve existing palette choices and user preferences; do not remove or silently rename existing options during migration.
- The app-wide glass language must coordinate navigation, app bars, cards, buttons, dialogs, menus, tabs, icon containers, counters, Quran reading surfaces, prayer screens, daily plan, settings, and widget gallery/configuration. Use consistent material depth, translucency, edge highlights, restrained refraction, radii, spacing, typography, and active/selected states. Avoid a patchwork of unrelated glass treatments or excessive neon.
- Icons must use a premium custom transparent/glass treatment in the same visual language, with recognizable Islamic/product symbols, consistent optical scale and geometry, and refined light/refraction. The earlier basic icon concepts are a direction only; improve craftsmanship and detail without changing the approved glass direction.
- Add user-facing customization in Settings / Appearance Studio: choose any of the 12 presets with live preview; app-wide glass/transparency amount; glass material (frosted, crystal, liquid, clear); glow/highlight intensity; coordinated accent/background colors; component-level overrides where practical; icon size/shape and active-state treatment; typography/font scaling, card radius and background treatment; light/dark/system mode where supported; reduced-motion option; save, reset, and persistent preferences. Global values should cascade, while explicit per-component overrides take precedence.
- Readability and accessibility are mandatory: enforce text/icon contrast against the effective composited surface at supported opacity values; provide safe opacity bounds/fallback surfaces; preserve RTL and Arabic shaping; respect large text and reduce-motion preferences. Do not promise blur/refraction on Android surfaces or launchers where the platform cannot render it faithfully.
- Widgets must share the brand language but retain launcher-safe transparency/contrast behavior and per-widget-instance customization; do not claim arbitrary wallpaper contrast can be guaranteed.
- Implementation begins with a reusable app-wide appearance/material foundation and a shared glass-surface/icon component system, then migrate representative Home, Adhkar, Quran, Prayer, Settings and widget surfaces incrementally. Keep behavior, navigation, content, counter progress, and user data unchanged.
- This is an approved product/design requirement and an implementation kickoff record, **not a claim that the redesign is already implemented or validated**. Keep updating this file after each meaningful implementation increment and run CI on committed build checkpoints. The existing Android app is the initial target; any separate HarmonyOS implementation remains a distinct future workstream.
- Next execution step: inspect the current appearance/settings/theme architecture and implement the shared glass design tokens/components first, then migrate screens in small buildable increments with screenshots and contrast/device validation.

## Glass identity implementation — first foundation increment — 2026-12-05
- Added backward-compatible glass appearance preferences to AccessibilitySettings: enabled/disabled, opacity (0.35–0.95), glow intensity (0–1), and material choice (FROSTED / CRYSTAL / LIQUID / CLEAR). Defaults enable restrained frosted glass. Existing installations load safe defaults when these keys are absent.
- Persisted the new values in SharedPreferencesSettingsRepository; settings remain separate from counters, dhikr content, favorites, notes, sessions, custom groups, trash, and widget records.
- Added controls to Appearance Studio for enabling the shared glass treatment, selecting a material preset, adjusting opacity, and adjusting highlight/glow intensity. Values save immediately through the existing settings repository.
- Applied the selected glass opacity/material factor to the shared app palette surface, and used the glow value for the shared bottom navigation edge and Home quick-action elevation. This is the first reusable visual foundation, not yet a complete app-wide glass migration.
- Added unit coverage for defaults, customization, and supported opacity/glow bounds.
- Important limitations of this increment: material selection currently changes the shared translucency factor only; true frosted blur, crystal refraction, and liquid-glass lighting are not implemented. Glow is currently applied only to the shared navigation/quick-action treatment. The full twelve-preset selector and custom glass icon set are not implemented yet; the existing sixteen legacy palette entries are retained without destructive migration. Component-specific overrides, Home tile migration, dialogs, Quran/Prayer screens, and widget parity remain follow-up work.
- Contrast correction now evaluates the composited shared surface against the active background before choosing text/accent foregrounds. Full WCAG audit at every opacity, custom wallpaper/launcher contrast, large-font checks, RTL review, and physical tablet screenshots remain required.
- Source files changed: domain/settings/AppSettings.kt, data/settings/SharedPreferencesSettingsRepository.kt, MainActivity.kt, and AppSettingsTest.kt.
- This source increment requires a fresh current-HEAD CI run; no build, APK, or device verification is claimed until Actions completes and the artifact is inspected.

## Glass component and Home migration — 2026-12-05
- Added reusable Compose primitives in androidApp/src/main/java/ai/bfb/azkar/GlassComponents.kt: AzkarGlassSurface and AzkarGlassIconTile. They use layered translucent gradients, controlled highlights, consistent rounded geometry, border refraction cues, and restrained elevation. They do not claim real-time backdrop blur or optical refraction.
- Migrated the Home dashboard's eight destination tiles to the shared glass surface and glass icon-tile primitives. The saved glow preference is now passed into the Home tiles, so opacity and glow are not hardcoded there.
- This is the first screen-level adoption of the reusable material. Home welcome panel, header, other screens, dialogs, Quran/Prayer surfaces, custom semantic icon artwork, and widget instances still need migration. Existing generic Material icons remain placeholders until the custom glass icon family is designed and integrated.
- Preserve existing navigation callbacks and stored data; no content/counter/settings data was reset by this UI migration.
- A new current-HEAD CI run is required for these changes; no successful build or tablet appearance check is claimed yet.
- CI trigger for the complete source checkpoint through commit bfd61ae: the following [build] documentation commit requests current-HEAD unit tests, Android lint, instrumentation, Debug and signed Release APK packaging, and signature verification. Earlier in-progress run 47506140221 targets commit 10796f5 and does not include the later GlassComponents.kt or Home tile migration; it must not be treated as validation of those later changes.

## App-wide glass rollout — second implementation increment — 2026-12-05
- Added twelve approved presets to the existing theme model and both light/dark palette sets: Modern Islamic Digital (Emerald, Sky, Gold, Violet, Nature, Night) and Soft Glass Digital (Mint, Sky, Lavender, Pearl, Sage, Smoke). The app now has 28 theme presets total: the 16 previously available palettes remain intact, and the 12 new approved presets are appended without changing legacy enum identifiers or stored values.
- Appearance Studio now presents the 16 legacy designs separately, followed by the two new six-theme families. Existing theme persistence remains name-based and backward compatible.
- Extended the widget theme contract with the same 12 new presets. Widget Studio exposes their Arabic labels, native Glance widgets resolve each preset to the corresponding light/dark app palette, and FOLLOW_APP widgets inherit the global glass opacity when global glass mode is enabled. Explicit per-widget GLASS/TRANSPARENT/SOLID settings continue to take precedence.
- Migrated all six Prayer Dashboard cards to AzkarGlassSurface; migrated Quran ayah cards; migrated the Widget Studio reusable panels; migrated Daily Plan progress/history/task panels; and added layered glass treatment to Adhkar cards. Home dashboard tiles continue to use shared glass surfaces and icon tiles.
- Added persisted glass icon scaling (0.8x–1.4x) to AccessibilitySettings and Appearance Studio, wired into all eight Home dashboard icon tiles. The saved opacity, glow, material and icon scale values remain independent of content and counter storage.
- Added/updated unit and instrumentation tests for 28 theme IDs, widget theme options, glass scale bounds and persistence, and widget config persistence with a new glass preset.
- Limitations still explicit: current icon glyphs are existing Material symbols presented in the shared glass tile treatment; the final bespoke 12-symbol Islamic digital glass artwork pack has not yet replaced them. Frosted blur, optical crystal refraction and liquid-glass backdrop distortion are not implemented; the shared material is layered translucent gradients/highlights and elevation. App widget rendering uses Glance-safe alpha surfaces and cannot guarantee live wallpaper blur. Component-specific opacity overrides, full settings/dialog/header migration, and complete tablet visual/contrast audit remain.
- Changed source includes AppSettings.kt, SharedPreferencesSettingsRepository.kt, MainActivity.kt, GlassComponents.kt, PrayerDashboardScreen.kt, QuranReaderScreen.kt, WidgetStudioScreen.kt, DailyPlanDashboardScreen.kt, DashboardWidgetConfig.kt, AzkarWidget.kt, and related settings/widget tests.
- A fresh build is required for the latest HEAD. Previous CI run 47506281307 targets an earlier source commit and is not validation of the current 12-theme, widget, Quran/Prayer, Daily Plan or icon-scale changes. No latest APK/build/device success is claimed until a current-HEAD Actions run completes and artifacts/signatures are checked.

## Glass controls and cross-surface follow-up — 2026-12-05
- Added a persisted glass icon scale setting (0.8x–1.4x) and live slider in Appearance Studio; all eight Home dashboard destination icons now use the same saved size, glow, and glass state. Added unit and Android persistence coverage for the new setting.
- Extended native launcher widget theme selection to include all twelve new digital/glass palettes (31 widget modes total including FOLLOW_APP/LIGHT/DARK and 16 legacy palettes). Widget instances retain independent theme/background/opacity settings; FOLLOW_APP uses the app's global glass opacity when enabled and returns to an opaque background when disabled.
- Applied a safe opaque fallback to shared Compose glass surfaces and icon tiles when the global glass switch is off. Prayer and Quran screens now consume the effective resolved glass state rather than bypassing the master switch. Widget Studio panels and Daily Plan cards preserve full-width layout inside the shared glass component.
- Latest source changes include icon-scale preference/persistence, all eight Home tile wiring, new widget theme enum and exhaustive mappings, app widget follow-app alpha, and global glass-off fallback fixes.
- Validation caveat: run 47507307309 was triggered before these latest follow-up commits and does not validate them. The next [build] documentation commit requests a fresh CI run for the complete current HEAD; no APK or successful build is claimed yet.

## Home shell glass polish — 2026-12-05
- Extended the reusable glass system to the Home welcome panel and all bottom-navigation icons. Bottom-navigation glyphs now sit inside centered glass icon tiles; all eight Home destination tiles use the persisted icon scale and glow consistently.
- Corrected the global glass-off fallback: shared surfaces now accept fully opaque alpha=1.0 without clamping it back into the translucent range, and the shared icon tile can render a non-glass fallback. Prayer/Quran receive the resolved palette opacity/glow; Widget Studio cards also respect the global off state.
- Current-HEAD CI run 47507501949 was triggered before this final Home shell polish and therefore does not validate the latest change. A new build checkpoint is required.

## CI correction — glass fallback brush — 2026-12-05
- CI for the previous checkpoint identified a Compose API mismatch in the opaque fallback: Brush.solidColor was unresolved. Replaced those calls with the supported SolidColor brush implementation in GlassComponents.kt.
- The earlier run 47507501949 therefore failed during Kotlin compilation before unit tests/instrumentation/build artifacts could validate the redesign. This was a compile-time API issue, not a runtime or data migration failure.
- A fresh [build] checkpoint is required for the correction and all current source changes; do not treat prior CI as passing.


## Custom Azkar glass icon family — 2026-12-05
- Added a dedicated semantic icon renderer to the shared glass component layer. The family contains 12 original vector-drawn symbols: Morning sun, Evening crescent, Prayer niche, Favorites heart, Quran book, Prayer times clock, Widgets grid, Settings rosette, Tasbih beads, Qibla compass, Daily plan calendar, and Collections folder.
- Replaced the eight Home dashboard destination glyphs with the bespoke symbols while preserving all tile navigation callbacks, labels, layout, saved icon scaling, glow, and glass treatment.
- The artwork is drawn with Compose vector primitives at runtime, so it scales cleanly on the tablet and does not add bitmap density variants. Existing launcher icon artwork is untouched.
- This is a source implementation checkpoint only. The last Actions run 47507780356 failed before validating the SolidColor correction because the workflow head still contained three unresolved Brush.solidColor calls. The source correction now replaces all occurrences. No new build was triggered here, per the pre-final-build tablet review request.
- Tablet visual review remains pending: install a preview build when requested/available, then inspect home dashboard in portrait and landscape, Arabic labels at default/large font, all 12 palettes, glass on/off, and low/high opacity. Capture screenshots and adjust spacing, icon weight, contrast, and tile proportions before the final signed Release build.
- Known limitation: these are custom scalable vector-drawn symbols with a consistent stroke language and glass tile container; they are not photorealistic 3D glass objects and do not implement live backdrop blur/refraction.


## Prayer and settings audit — 2026-12-05
- Reviewed the current settings/theme and prayer source. The app currently exposes 28 app palettes (16 legacy + 12 approved digital/glass themes), light/dark/system modes, global glass enable/material/opacity/glow/icon scale, font family/scale/line spacing, card radius, custom accent/background, reduce motion, haptics, and repetition/completion preferences. Full tablet contrast, per-screen consistency, and screen-by-screen persistence/interaction audit remain open.
- Prayer setup had a missing discoverability path: the dashboard's setup action opens Widget Studio, where prayer settings are embedded among widget controls. Added an offline Egypt city selector to those settings rather than inventing a GPS-derived exact location.
- Fixed timezone inconsistency: the dashboard and alarm scheduler now honor the saved IANA timezone. Previously, calculations used the system timezone even when a different prayer timezone was stored.
- Added a regression test for Cairo versus UTC local clock conversion. Source edits and tests are authored but have not been executed; no build or release verification is claimed.
- Prayer calculation remains estimated. City-centre coordinates and Egyptian angle settings require comparison with current official Egyptian local timetables before acceptance.


## Follow-up prayer/settings audit — 2026-12-05
- Added Egypt city-centre presets to the prayer setup controls and corrected prayer dashboard, timetable generation, and alarm scheduling to consistently use the saved IANA timezone rather than silently reverting to the device timezone.
- Added a return path from prayer dashboard -> prayer setup in Widget Studio -> prayer dashboard, so the user does not lose the screen context after editing prayer settings.
- Added a Cairo official-reference fixture for 2026-12-05. The current offline calculator differs from the Egyptian Survey Authority sample by up to 2 minutes in the tested prayers; this is only a single-date smoke check, not proof of official equivalence.
- Official reference sources: https://www.esa.gov.eg/praytimes.aspx and https://www.dar-alifta.org/ar/prayer. The app still labels calculated schedules as estimates; no official API/feed or signed timetable dataset is bundled.
- Settings audit: the 28 palettes, appearance mode, glass material/opacity/glow/icon scale, font family/scale/line spacing, card radius, custom accent/background, reduce-motion, haptics, repetition defaults, completion behavior, and focus keep-screen-on preference exist. Remaining gaps: full tablet and per-screen visual review; consistent application of every typography/glass preference across all screens; true live backdrop blur/refraction; dedicated sound preference behavior is not wired; no single reset-all appearance action; and full high-contrast/accessibility verification.
- The source and regression tests have been updated, but no new CI/build was triggered because the requested tablet review must happen before the final build. These edits remain unverified by compiler/tests until the next validation run.


## Settings workflow completion increment — 2026-12-05
- The main Settings dialog now reads the same persisted prayer configuration used by the prayer dashboard and displays today's six saved times (Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha), location, date, and whether the source is calculated or manual. It includes a refresh action and a direct entry to prayer location/time configuration.
- Added a separate direct entry to prayer notifications and Smart DND controls. The Settings -> prayer setup and Settings -> prayer dashboard routes now return to Settings when the user presses Back; prayer dashboard -> setup still returns to the dashboard.
- The next general-settings increment adds a confirmation-protected "reset all appearance settings" action. It resets theme, appearance mode, font, custom colors, glass settings, spacing, and card radius without changing prayer settings, counters, or adhkar content.
- These changes are committed to main. No build/test run was triggered, preserving the tablet-review-before-build constraint. Code has been inspected for route wiring and saved-settings data flow; compiler validation remains pending.


## Prayer times visibility and settings navigation — 2026-12-05
- Added a live "Today's prayer times" preview inside the prayer setup card itself. It recalculates immediately when the user changes the city, coordinates, timezone, calculation method, Asr rule, high-latitude rule, or minute offsets; manual schedules are previewed from the entered six times. This avoids leaving the calculated-mode manual input boxes blank as the only visible time fields.
- Added a saved-times summary to the main Settings dialog, reading the same SharedPreferences prayer record used by the dashboard, and showing all six times plus city/date/source. Added explicit shortcuts for location/calculation settings and prayer notifications/Smart DND.
- Preserved navigation context: entering prayer settings from the Settings dialog returns to Settings; entering the prayer dashboard from Settings and then opening its setup returns through the dashboard to Settings.
- Added a confirmation-protected reset-all-appearance action as the next general settings increment. It resets appearance only and preserves prayer settings and user content/counters.
- Still not built or compiler-verified; the tablet review remains a prerequisite before the final build as requested.


## Prayer settings visibility and next settings increment — 2026-12-05
- Moved the complete prayer setup card to the top of Widget Studio so city, timezone, calculation method, and the live six-time preview are visible before widget configuration. Updated the heading to “إعدادات مواقيت الصلاة”.
- Added a dedicated “الصلاة” tab in the main Settings dialog. It shows the six saved times, date, location, and source, refreshes its date/time calculation every minute, and links directly to location/calculation setup and prayer notification controls. The settings dialog reads the same persisted prayer record as the dashboard.
- The Settings -> prayer setup route preserves and returns to the Settings dialog. The prayer dashboard -> setup route still returns to the dashboard.
- Continued the next appearance/accessibility setting: the previously persisted but unused soundEnabled preference now has a visible toggle in Appearance Studio and plays the Android click sound on counter increment and decrement when enabled. It follows Android's system sound-effects policy. Haptics remain independently controlled.
- Added a default-off assertion for the sound preference; the existing repository round-trip test already covers persistence of soundEnabled.
- No build or tests have been executed for these latest edits. Tablet review remains before final build as requested.


## Settings and theme completion checkpoint — 2026-12-05
- Completed the remaining repetition-settings audit for category and individual overrides. Clearing a category override now restores each dhikr's own source-provided initial repetition count instead of forcing the global numeric default onto every dhikr. Clearing an individual override now restores its category override, or that dhikr's source-provided initial count when no category override exists.
- Updated the Arabic labels and helper text so the settings UI accurately distinguishes source-provided initial counts, category overrides, and per-dhikr overrides. Counter progress remains stored independently from the target; changing a target does not erase completed progress.
- Clarified the classic theme group label. The Appearance Studio exposes all 28 approved palettes (16 classic + 6 Modern Islamic Digital + 6 Soft Glass Digital), with light/dark variants, appearance mode, glass material/opacity/glow/icon scale, typography, spacing, card radius, custom colors, motion, haptics, sound, and reset-to-default controls.
- Settings/theme source checkpoint committed. Next action is the requested Android CI build: unit tests, instrumentation tests, lint, debug APK, signed release APK, and signature/version checks. Build result and APK artifacts must be checked before calling the build successful.
- Important limitation: true live backdrop blur/refraction and complete tablet/device visual verification remain outstanding; current glass treatment is layered translucent surfaces, highlights, borders, and shadows.


## Quran reader implementation increment — 2026-12-05
- Added offline Arabic search over the verified installed Quran package. Search ignores diacritics through the existing search-only normalizer, supports multiple terms, and returns the unchanged original ayah text. The domain search engine supports optional surah/page/juz filters; the current UI exposes free-text search and recent queries.
- Added a local search history capped at 20 entries and a local ayah bookmark store. The reader now exposes search and bookmark panels, and each ayah card can add/remove its bookmark.
- Added JVM unit coverage for diacritic-insensitive search, multi-term matching, filters, empty queries, result limits, and exact source text preservation.
- No root/lemma search is claimed; it requires a separately licensed Arabic morphology dataset. Search currently navigates to the result's page, not an exact word/ayah scroll offset. Filter controls, page jump, bookmark notes/folders, and reading-history timeline remain open.
- Search and bookmarks are local-only. No sync or cloud backup is implemented.
- The current Quran source remains user-installed through the offline package picker; no complete Quran, Madinah page art/font, tajweed, tafsir corpus, or recitation is bundled.
- See docs/QURAN_SEARCH_BOOKMARKS_SPEC.md and the updated docs/QURAN_READER_INTERACTION_SPEC.md.
- Changes after the settings build checkpoint have not yet been built or tested on device. Do not claim current HEAD is validated.

## Android CI run #953 — 2026-12-05
- Run 47513411347 on commit 7fface894c8b385708b88264b3093a55a86ef0db completed with overall failure because the hosted Android emulator did not boot before timeout (adb connection refused on emulator port 5554).
- JDK/Gradle/Android SDK setup, release keystore validation, launcher asset checks, JVM unit tests, Android test compilation, Debug/Release APK build, APK signature verification, version metadata verification, checksum preparation, and APK artifact uploads completed successfully.
- The emulator instrumentation test step did not execute to completion; no instrumentation pass is claimed. This run predates the Quran search/bookmark changes above.
- Current HEAD therefore still requires a fresh build, lint, JVM tests, emulator instrumentation, and real-device review.


## Quran reader navigation increment — 2026-12-05
- Added direct page-number jump with validation for pages 1–604.
- Exposed surah, page, and juz filters in the offline search dialog, with explicit range validation and clear Arabic validation feedback.
- Search still uses diacritic-insensitive word/phrase matching; root/lemma search remains unavailable until a separately licensed morphology dataset is selected.
- Current UI navigates search hits to their page; exact ayah/word scroll targeting is still pending.
- These changes are source-only and have not been compiled or tested after the previous CI run.


## Product-owner design review and recovery plan — 2026-12-05
- The product owner reported the latest installed build has significant visual and interaction defects: home tiles/icons are poorly spaced and oversized; icon frames and parent-card borders are excessively thick and not independently controllable; there is no reliable route back to Home from adhkar; adhkar cards lack a professional content hierarchy; settings navigation/color treatment is weak; long-press does not select a dhikr for copy/share; daily plan is too basic; prayer-times UI is not professional; and widget layouts are visually primitive.
- Treat this as a product-level design recovery, not a color-only polish pass. A detailed, screen-by-screen design and acceptance plan is now recorded in docs/DESIGN_RECOVERY_AND_EXPERIENCE_OVERHAUL.md.
- Primary Quran reference explicitly confirmed by the product owner: Madarsoft Madinah Mushaf app, https://play.google.com/store/apps/details?id=com.madarsoft.quran. Use it as an interaction/experience benchmark only; do not copy proprietary assets, code, or restricted data.
- Additional explicit Quran requirement: visually color-mark difficult/less-common words; tapping a marked word opens a contextual menu. Retain ayah long-press contextual actions, verified word meanings, tafsir, bookmarks, copy/share, and audio when licensed content packages are available. Provide a color legend and enable/disable control. Do not display fake Quran content or claim unavailable content is installed.
- The reference listing describes Madinah Mushaf reading, offline reading/audio, multiple tafsir options, long-press ayah actions, bookmarks, and reading customization. The requested difficult-word color-and-tap-menu behavior is an explicit Azkar product requirement.
- Priority implementation order: (1) fix Home return and long-press selection/copy/share, (2) normalize shared icon/card primitives and settings navigation, (3) redesign Home and adhkar cards, (4) rebuild the daily plan as an actionable dynamic dashboard, (5) redesign prayer times, (6) redesign actual widget families, (7) align Quran interactions to the Madarsoft benchmark, then (8) phone/tablet visual regression and accessibility review.
- The user has stated the current build completed and reported the defects from that build. The previous source checkpoint is not yet fixed by this audit commit. No new build or compiler/device verification is claimed by this entry.
- The Canva connector is available if a separate visual concept/mockup is useful; code implementation and repository documentation remain the delivery target.


## First interaction and visual recovery patch — 2026-12-05
- Added an Android BackHandler for the adhkar browsing state: pressing system Back now clears any active multi-selection and returns to the Home dashboard instead of leaving the user trapped in the adhkar screen.
- Added long-press selection to the Arabic dhikr text. A long press enters selection mode and selects that dhikr; the existing batch-selection UI remains responsible for the copy/share actions. A normal tap/counter action is not repurposed.
- Reduced the shared glass icon-tile border from a fixed 1 dp to a separately configurable border width (default 0.5 dp), and reduced the icon-tile shadow. Reduced the shared glass-surface border to a separately configurable 0.6 dp default and softened its shadow. This addresses the oversized nested frame treatment at the shared component level rather than patching individual tiles.
- Reduced Home dashboard tile minimum height from 112 dp to 104 dp, icon tile from 38 dp to 34 dp, and semantic icon from 25 dp to 22 dp; the existing glassIconScale setting remains applied.
- Quran interaction now opens the contextual word-action menu when the user taps a highlighted difficult word. The menu exposes “معنى الكلمة”, “التفسير”, and “استمع للكلمة”; the long-press route remains available. The word meaning action opens its verified source/licence details.
- Important: these are source changes only. No compile, unit test, APK, or device validation has yet been run for these commits. The next build must verify compilation and regression behavior before the patch is called complete.
- Still open: professional redesign of the daily plan, prayer dashboard, adhkar card hierarchy, settings navigation, responsive widget families, and full Home composition. The plan and acceptance criteria are in docs/DESIGN_RECOVERY_AND_EXPERIENCE_OVERHAUL.md.


## Widget, settings, and prayer experience refinement — 2026-12-05
- Reworked the prayer dashboard's next-prayer hero: location and Gregorian/Hijri date metadata are separated from the main prayer focus; the next prayer name and time are emphasized; a live hours/minutes/seconds countdown is shown in a compact accent surface.
- Reworked today's prayer list into distinct, comfortable rows. The next prayer is highlighted with an accent marker and a clear "القادمة" label. The source note remains visible so calculated schedules are not mistaken for an official timetable.
- Reworked settings section navigation into horizontally scrollable tabs with a minimum comfortable touch width, preventing four Arabic labels from being squeezed into narrow equal-width slots.
- Improved Widget Studio cards with more consistent inner spacing, reduced glow, and a calmer rounded surface treatment.
- Improved Glance widget composition by giving each selected content module a quiet independent surface and making its inner padding/gaps respond to Compact versus Standard/Expanded layout. Existing content selection, order, themes, prayer calculations, and linked counter callbacks remain in place.
- CI run #975 built Debug and signed Release APKs and uploaded the artifacts, but its unit-test step failed on one Quran search test: the test searched for "المتقين" although the stored ayah token is "لِلْمُتَّقِينَ" (the extra prefixed lam means that exact substring is not present). The test query was changed to "هدى", which is present in the same Juz 2 fixture; a new workflow run must confirm the correction.
- These UI refinements have been committed to main. Compilation, unit tests, APK installation, widget pinning/resizing, and visual review on the user's tablet are not yet verified for this refinement round.


## Verification request — 2026-12-05
- A fresh Android CI build is requested after the widget, settings, prayer dashboard, and Quran search test updates.
- Expected checks: Kotlin compilation, JVM unit tests, Android lint, Debug APK, signed Release APK, APK signature/metadata verification.
- The prior run #975 is historical evidence only; its successful APK packaging did not make the full job green because the unit-test stage failed.


## Aurora Bento redesign and widget template catalog — 2026-12-05
- App technology confirmed: Kotlin + Jetpack Compose; launcher widgets use Jetpack Glance. No Capacitor, React, or Flutter layer is present.
- Selected app visual direction: B / Aurora Bento. Added a single Kotlin token source for A and B light/dark palettes, gradients, responsive widths, radii, spacing, Quran type scale, and motion duration. Main app uses B tokens while preserving the saved light/dark mode and custom accent/background overrides.
- Bundled offline fonts from Google Fonts under OFL: Readex Pro variable font for Arabic UI and Amiri Quran for ayah display. Font assets are base64-encoded text assets, decoded once to app-private storage at runtime; OFL license texts are bundled alongside them. No DejaVu Sans reference was added.
- Added a five-destination bottom navigation (Home, Adhkar, Prayer, Quran, Settings), removed the old horizontal shortcut strip from the Adhkar header, and reserved bottom safe-area space in the scrolling content.
- Home dashboard rebuilt as responsive Bento cards: dynamic next-prayer card from the existing local prayer repository/calculator, morning/evening completion progress from the existing counter state, a 7-day streak indicator derived from recorded positive counter events, and a Quran resume card using the existing saved page preference.
- Adhkar focus presentation now displays one selected dhikr, uses a 190dp tappable circular counter, shows page dots, supports horizontal swipe navigation, and keeps the existing counter persistence/increment/decrement/target-update callbacks unchanged. Dhikr deletion moved into the overflow menu; favorite and note actions remain visible.
- Prayer dashboard now uses an Aurora gradient next-prayer card, horizontal prayer-time cards, and a Canvas solar arc derived from the existing sunrise-to-maghrib times. Existing schedule calculation, weekly/monthly timetable, Qibla, and prayer automation logic are retained.
- Settings dialog expanded into a responsive full-height panel capped at 720dp. Existing settings values, preference keys, counters, and completion behaviors are retained.
- Widget Studio now loads a JSON catalog of 24 templates, filters by category, allows A/B theme choice, previews the selected template with an Android Canvas renderer, and applies the selected template ID/layout/content elements/theme to the existing per-widget configuration.
- Added A/B widget palettes. Launcher widgets use the shared Canvas background renderer for Aurora A/B surfaces, while existing Glance text/action elements continue to render the live widget content and preserve the existing counter callback behavior.
- Added templateId as an optional widget-config field with backward-compatible default null; existing saved widget configs remain readable. Widget configuration storage remains the existing SharedPreferences JSON store.
- Scope limitations still open: the widget's text/content layout is still rendered by Glance rather than a single coordinate-driven Canvas/RemoteViews renderer; element touch zones are still Glance actions rather than per-template JSON hit regions; encrypted widget JSON settings and remote template pack import are not implemented; HarmonyOS HAP/service-card output is not part of this Android project. Device pinning, resizing, RTL visual review, font rendering, and performance on the user's tablet remain to be tested.
- The previous CI run #984 failed during Kotlin compilation on the prior prayer/Glance background patches. Those compiler errors were addressed (missing Compose clip import and invalid Glance background overload). A new build is requested after this redesign commit; no success is claimed until CI reports green.

- Build verification request: run the Android CI pipeline for the complete Aurora Bento redesign commit set.


## Kotlin compile fixes after CI run #1034 — 2026-12-05
- CI #1034 exposed four integration issues: invalid DrawScope import, missing Foundation background import at the time of that run, a stale Context argument passed to the Canvas background helper, and missing horizontal-scroll imports in Widget Studio.
- Corrected the Canvas helper call to match its current signature, removed the invalid import, added the Foundation import, and added horizontal-scroll imports.
- Preserved user-selected custom screen backgrounds while keeping Aurora radial highlights.
- Removed an unsupported clickable Surface parameter.
- A fresh full build is requested; the previous run is not considered a successful build.

- Build verification request #2: run unit tests, lint, instrumentation compilation, Debug APK, and signed Release APK after the CI #1034 compiler fixes.


## Quran unit-test fixture correction — 2026-12-05
- The latest CI run compiled the redesigned app successfully, but the JVM test stage failed because the Quran test fixture labels its sample ayah as Juz 1 while the assertion filtered Juz 2. The query term itself was corrected earlier; the filter was now aligned to the fixture's stored Juz 1 metadata.
- This is test-fixture metadata only; no Quran search behavior or app logic was changed.
- A new full CI run is requested with this correction included.


## Widget theme contract test correction — 2026-12-05
- Latest run `47542457257` on `720cc69c738bfe4f2b8913ac12d2060cbe7a166f` executed 113 JVM tests; 112 passed and one failed because `DashboardWidgetConfigTest` expected 31 widget themes and outdated enum indexes while the current enum contains 33 entries.
- Corrected the test contract to assert 33 entries and the actual positions of `EMERALD_DIGITAL`, `NIGHT_DIGITAL`, `MINT_GLASS`, and `SMOKE_GLASS`. No production widget behavior was changed.
- Fix commit: `abd7dd05192508f9ebb87a7f3b30201d63e396e5`.
- Current-HEAD validation run `47548711615` is queued for that commit. Do not claim the fix is verified until the run completes; emulator instrumentation and physical-device acceptance remain open.


## User-directed UX/UI redesign — 2026-12-05
- User feedback after installing the build: visual design improved substantially, but overall organization and usability remain poor; prayer screen is still traditional-looking, spacing and margins are too large, typography controls are missing from the user experience, settings are weak, and adhkar cannot be edited/reordered.
- Created the implementation/acceptance tracker: [Issue #2 — UX/UI Rework](https://github.com/Mohammedazizhedia/Azkar/issues/2), linked from master roadmap Issue #1.
- Required design direction: Spiritual Futurism, restrained glass, contemporary Islamic geometry, calm gradients, compact content-first layouts, responsive RTL, offline Arabic fonts; preserve all approved calm theme directions and existing user data.
- Audit finding: PrayerDashboardScreen currently stacks several large vertical cards, horizontally scrolls the prayer-time tiles, and expands a long weekly/monthly timetable. AppSettings has some underlying font-scale/family/line-spacing fields, but user-facing typography customization remains insufficient. Content schema separates canonical dhikr from placements, which should permit editing/order management without resetting counter state.
- No UI source changes are claimed in this checkpoint. The dedicated issue is the execution contract; implementation must be committed and validated in focused increments.

## UX/UI requirements added — 2026-12-05
- User explicitly requires a progressive accordion hierarchy for adhkar: **الأذكار → المجموعات الرئيسية → المجموعات الفرعية → الأذكار**. Do not render the full adhkar catalogue as one long list by default. Main groups are the initial view; expand/collapse arrows reveal child levels; selecting a group opens its scoped content.
- Apply progressive disclosure, compact spacing, and swipe/expand interactions to long or dense prayer, settings, and adhkar screens. Swipe must never be the only way to operate a control; provide visible arrow/button alternatives and preserve scroll/counter gestures.
- Visual composition, density, and use of available screen space are core product requirements, not decorative polish. Keep key information visible and secondary detail collapsed until requested.
- Tracked in [UX/UI Rework Issue #2](https://github.com/Mohammedazizhedia/Azkar/issues/2). These are requirements only; no implementation is claimed by this documentation update.

## Progressive adhkar browser — implementation checkpoint
- Source commit `a28492922f01158488620c3bf7e6fdbb65a92495` adds a hierarchical browsing flow: initial main-group index, swipe- and arrow-expandable subgroup previews, subgroup-to-adhkar navigation, explicit back navigation, and a compact favorites entry. The full adhkar list is no longer the default screen.
- Existing dhikr cards, counter repository, favorites, notes, completion policy, and trash filtering remain the content path for the opened subgroup; this change does not rewrite religious text or user counter storage.
- CI run [#1074](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47558734853) is validating this commit. Do not mark the UX issue complete or distribute an APK until build/tests/artifacts are verified and the user tests the interface on-device.
- Follow-up source increments: `66df05a48a691d1524ea065ddef6e843ad4dc75d` makes the solar path, timetable, and prayer-alert controls collapsible/swipe-expandable; `1dd97581d1b3b94af04d5fe681043d10988913cb` adds horizontal-swipe navigation between Settings sections. Core prayer time and next-prayer summary remain visible. These changes await current-HEAD CI and device acceptance.
- Final navigation polish commit `577db3a83e5f69f4699c0b46c71145d76872d0d6` fixes the root heading when returning from favorites. Current source includes the accordion, swipe gestures, prayer section collapse, and settings-tab swipe navigation. Latest CI run is [#1080](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47559137871); it remains in progress.


## Settings Studio typography increment — 2026-12-05
- Source commit c855185dbb6fe3e3eea4bd4ac6679f3df0fc007b expands the persisted accessibility font-scale contract from 85–160% to 80–200%; existing saved values remain valid and repository clamping now uses the updated model constants.
- Source commit 3a44ad3cc4349071c5d11c31e732a0d652ae3523 adds a dedicated typography control card in the appearance studio: 80–200% slider, one-tap 80/100/120/150/175/200% presets, live Arabic dhikr preview, and current percentage. It also surfaces Appearance Studio directly from the General settings section instead of burying it under Prayer.
- This is the first Settings Studio vertical slice, not completion: section accordions/IA, live preview of all controls, font-role separation, and phone/tablet acceptance remain open. Current-HEAD CI must pass before distributing a build.


## Settings Studio — collapsible information architecture — 2026-12-05
- Source commit 21c46ecee201a721095ba7c219c69075e4f87d2a reorganizes Appearance Studio into four progressive-disclosure groups: theme/colors, glass surfaces, typography/reading, and accessibility/custom colors. Theme and typography are open initially; glass and accessibility stay collapsed until requested.
- Preserves the approved theme palette families, appearance mode, glass material/opacity/glow/icon scale, font family, 80–200% size presets, line spacing, card radius, custom colors, motion/haptics/sound controls, and reset confirmation.
- Current-HEAD CI run https://github.com/Mohammedazizhedia/Azkar/actions/runs/47560991316 is queued. This is still a first Studio pass; test the layout on the user's tablet before marking acceptance complete.


## RTL + Settings Studio icon pass — 2026-12-05
- CI run 47560991316 failed at JVM unit tests only: AppSettingsTest.fontScaleRejectsValuesOutsideBoundsAndNonFiniteValues still asserted the old 0.85–1.60 limits. Both Debug and signed Release APK build/signature/artifact steps succeeded on that SHA; do not describe the run as fully green.
- Test expectations updated to reject 0.79 and 2.01, matching the documented 0.80–2.00 range (commit f7deef47ec4344d9bbda8d98cda976e0b941912e).
- Commit d6f25d9dbdb93cd6726e02ddec0bdb9d12734c3a sets Compose root LayoutDirection.Rtl for the complete app, and adds dedicated icons to all four Appearance Studio section headers plus key controls (appearance mode, glass material, font family, font size, line spacing, card radius). Manifest already had supportsRtl=true.
- Current-head validation: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47562107494. Do not share a new APK until unit tests pass and RTL is reviewed on the tablet.


- Follow-up commit bfabf133533c16ed8a34cb01b05f8adaa3e04112 extends the icon treatment to remaining Appearance Studio controls: glass opacity/glow/icon scale, custom accent/background color inputs, reduced motion, haptics, and sound. Current CI run is triggered by this latest source commit; check latest run before distribution.


## Independent Quran typography control — 2026-12-05
- Added `quranFontScale` (80–200%, default 100%) as a separate persisted preference; legacy installations default safely to 100% without changing the existing adhkar/UI scale.
- Appearance Studio now exposes a dedicated Quran-size slider and six presets. `QuranReaderScreen` applies this value to the verified Quran text only; changing it does not alter adhkar font size or the rest of the interface.
- Source commits: `aa4e700`, `67a4482`, `a0e9af0`, `a930df4`, `2fdb9ff`. Latest-head Android Build #1122: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47563393190 (pending at documentation checkpoint). Tablet visual acceptance remains open.


### Settings Studio — Quran typography preview refinement (2026-12-05)
- The Quran preview inside Appearance Studio now uses the bundled offline Amiri Quran font (`AzkarFonts.amiriQuran`) instead of the platform default, and its preview line height is tuned for Quranic glyphs.
- This is a preview-only refinement; the persisted Quran size control remains independent from adhkar size. No religious source text or content data was changed.
- Commit: `234dab02c6d1cad453aac41cf99625335f4b0760`.
- GitHub Actions run: `47563605361` (queued at checkpoint; not yet validated). Do not mark Settings Studio complete until build, tests, and tablet acceptance pass.


## Settings Studio — independent reading presets — 2026-12-05
- Updated the reading preset contract so the three quick presets (Balanced, Comfortable, Enlarged) change only adhkar font size, line spacing, and UI font family. They no longer overwrite the separately persisted Quran font scale.
- Updated the explanatory copy and selected-state logic to match the independent Quran control and avoid implying that one preset changes both reading domains.
- Source commit: 47ff114f53bab773dd9b130d921d1119ba268be9.
- A fresh current-HEAD Android CI run is required; previous run #1133 validates the earlier Quran parameter wiring commit only. Device/tablet review remains pending.


## Settings Studio — line-spacing quick controls — 2026-12-05
- Added four one-tap line-spacing presets (Compact 90%, Balanced 100%, Comfortable 120%, Wide 140%) alongside the existing fine-grained slider. The control writes through the same validated settings repository and retains the 0.85–1.60 slider range.
- Source commit: 5c11260ae52ddcbccc6fe23e22045a9297ff929f.
- Current-HEAD CI is required; no APK or device acceptance is claimed yet.


## Daily plan and counter usability increment — 2026-12-06
- Promoted the daily worship plan to a primary home-dashboard card. It summarizes today's saved tasks, their completion count/percentage, scheduled times, and opens the full plan.
- Daily plan remains date-keyed: tomorrow's saved plan is loaded as today's plan when the local date changes. Task times and per-task reminder lead time are shown in the plan.
- Added local Android alarm scheduling for today's and tomorrow's incomplete plan tasks. Saving or opening the plan refreshes pending reminders; reminders are restored after reboot, time changes, timezone changes, package replacement, or exact-alarm permission changes. Tapping a reminder opens the daily plan screen. Android 13+ notification permission is requested from the plan screen when needed. Exact delivery still depends on Android alarm/notification permissions and device power policy.
- Added a per-dhikr explicit reset-to-zero action. It preserves the target, saves zero through the canonical counter repository, refreshes linked widgets, and records the negative counter event.
- Added a setting to show completed adhkar again, plus a distinct hide-on-swipe policy alongside automatic hide-on-completion, keep-visible, and advance-with-undo.
- Added a parent-category action to show every dhikr in the category, including entries organized under subgroups, without removing the subgroup organization.
- Default plan times: morning 06:00, evening 16:00, Quran 20:00; user can edit each task time and reminder lead.
- This is source-only until a fresh current-HEAD build, tests, APK signing, and device checks succeed. No release or device validation is claimed.
- User also requested restoration of a previously supplied custom theme code. The prior context retains the app's Spiritual Futurism design direction but does not contain the exact custom theme source/name/color values; do not invent it. Request the original snippet or screenshot before reconstructing that specific theme.


- Follow-up integrity fix: daily-plan adhkar tasks now synchronize their completed state with the actual per-dhikr counter in normal and Focus Mode counting. Decrementing below target or resetting the counter reopens the plan task; reset also restores a previously hidden/swiped completed dhikr to the visible list. Changing a dhikr target recalculates the linked plan task state.


- Home-screen follow-up: added a dedicated compact **خطة الغد** entry alongside today's plan, showing the number of tomorrow's tasks and completed tasks. It opens the plan directly on tomorrow's date; when the calendar day changes, that date-keyed plan naturally becomes today's plan.

- Counter undo safety: undoing automatic hide/advance completion now also reopens the corresponding daily-plan task when the counter drops below its target.


## Aurora A/B theme library increment — 2026-12-06
- Confirmed the app is native Android Kotlin + Jetpack Compose + Glance.
- Added additive theme IDs `AURORA_A` and `AURORA_B`; all 28 existing theme IDs remain present and in their original order. Matching light/dark palette entries are available through Appearance Studio.
- Centralized the existing 30 light/dark app palettes (28 legacy + A/B) in `AzkarVisualTokens.kt` alongside shared spacing, radius, motion, touch-target, Quran typography, and A/B color tokens. Existing screen references continue to resolve through the shared palette lists.
- Corrected Aurora B muted/gold light tokens to the requested values. A/B palette values follow the supplied specifications.
- Fixed the Android emulator action's instrumentation command: the previous multiline conditional was split by the runner and failed with a shell parse error before Gradle tests ran. New workflow run #1208 is queued; no CI pass is claimed yet.
- Scope is a design-system/theme foundation increment, not completion of the full HYBRID screen redesign. The bundled offline fonts currently include Readex Pro and Amiri Quran; IBM Plex Sans Arabic is not yet bundled, so do not claim the A typography requirement is complete. Keep the existing font choices and user settings until a licensed/offline IBM Plex asset is added and verified.
- No counter, prayer-time, Qibla, Quran, widget, group, backup, or user-data logic was intentionally changed.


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


## Offline Arabic typography update — 2026-12-06
- Bundled IBM Plex Sans Arabic (Regular/Medium/SemiBold/Bold), Noto Naskh Arabic, and Noto Kufi Arabic as offline base64 font assets; retained Readex Pro and Amiri Quran.
- Added font selection choices for UI and adhkar independently. The selected UI family is applied to the home dashboard and screens already using the shared appearance provider; the adhkar body font is selected separately.
- Added the corresponding SIL Open Font License notices alongside the bundled font assets.
- Corrected the stale theme-count unit test: Aurora A and Aurora B are additive, so the expected theme count is now 30, not 28.
- Validation is pending on the next explicit [build] workflow run. Previous run #1232 failed its JVM test phase because that stale assertion still expected 28 themes; APK assembly and signature checks did succeed in that run, but the workflow as a whole was not green.


## Typography integration follow-up — 2026-12-06
- The selected UI font now applies at the main app content root, including the home dashboard, adhkar navigation, daily plan and settings; nested prayer/Quran/widget appearance providers continue to respect the same saved choice.
- The prior SYSTEM/SANS saved values continue to resolve to the existing bundled Readex Pro face; new IBM Plex Arabic, Noto Naskh Arabic and Noto Kufi Arabic selections are additive.
- This exact HEAD is queued for full [build] CI validation after correcting the stale 28-theme unit assertion.


- Added separate live previews for the selected UI font and selected adhkar font in Settings > typography, so the two choices can be compared before saving.

## CI instrumentation reliability follow-up — 2026-12-06
- Inspected exact current-head run #1259 (47616797799, source 5af720e): JVM unit tests passed; instrumentation test compilation passed; lint, Debug/Release packaging, APK signature/metadata verification, and all artifact uploads passed. The only failed step was emulator instrumentation, terminated by the 20-minute action timeout after the emulator took an unusually long time to boot. No application test assertion failure was reported in the available log.
- Verified artifacts exist and are unexpired: Debug APK, signed Release APK, quality reports, and SHA-256 checksum artifact. Run #1259 remains a failed workflow overall because instrumentation did not complete.
- Added scripts/run-android-instrumentation.sh to verify emulator boot state and always capture logcat diagnostics on exit/interruption.
- Increased the emulator instrumentation step timeout from 20 to 45 minutes and emulator boot timeout from 600 to 1200 seconds. Workflow run #1261 (47620294949) validates these changes on source ee48b33; status was in progress at this update.
- GitHub Actions run #1260 (47620286971) was skipped because it was the intermediate diagnostics-script commit without the [build] trigger. The application BUILD_NUMBER was incremented deliberately from 6 to 7 for the current HYBRID review APK; workflow run numbers and Android versionCode remain separate.
- Phase 0 remains open until a current-head run completes instrumentation, lint, Debug/Release packaging, signature verification, and artifact upload. Do not mark device/tablet acceptance complete from CI alone.

## Remaining UX/UI work — active scope
- Preserve the implemented group-first accordion, daily plan/tomorrow plan, live per-task progress, reset-to-zero behavior, completion visibility policy, focus mode, Aurora A/B palettes, offline font library, and existing settings/data keys.
- Outstanding user acceptance work is tracked in Issue #2: complete navigation audit; finish compact HYBRID home/adhkar/prayer/settings layouts; finish prayer dashboard visual redesign while retaining calculations; finish Settings Studio search/profiles/undo and section organization; verify adhkar edit/reorder flows and data safety; review RTL, typography and tablet layouts; run accessibility and physical-device checks.
- The previously supplied custom theme source is not present in the repository/history available to this session. Do not fabricate or replace it; retain existing themes and request its original snippet/image only when that specific theme is being restored.

## Documentation sync for extended instrumentation validation — 2026-12-06
- Repository handover, roadmap, and project-state records were synchronized after adding the instrumentation diagnostics wrapper and longer emulator test window.
- Source changes remain limited to CI reliability; no application behavior or user data schema was changed in this checkpoint.
- Run #1261 validates the workflow change on the code commit before this documentation-only sync. A fresh [build] run is triggered for the exact current HEAD so the validation result can be tied to the canonical repository state.


## Content-store validation and accessibility scale fix — 2026-12-06
- Diagnosed the current-head instrumentation failures from the actual test report and logcat: the JSON codec writes nullable `batch.submittedAt` and `batch.changeSummary` as explicit JSON null, while the validator incorrectly treated those two fields as non-null strings. This made valid staged revisions unreadable and caused 11 LocalContentPackageStore instrumentation failures.
- Corrected the validator to accept null for those nullable model fields and aligned `docs/content/CONTENT_SCHEMA_V1.schema.json` with the codec's actual nullable contract. Added a JVM regression test for null batch metadata. This preserves the existing data model and stored revisions; it does not weaken required fields or unknown-field checks.
- Corrected appearance font scaling to honor the full supported 0.80x–2.00x range in `AccessibilitySettings`, instead of the previous 0.85x–1.60x clamp. Added boundary and out-of-range unit tests.
- Exact source fixes are committed on `main`; current-head CI run is being monitored. Do not distribute the earlier #1265 APK as the fixed build: it predates these fixes. Use only artifacts from a successful run on the latest commit.
- The current visual increment remains partial: compact HYBRID home/prayer/settings layouts, Settings Studio, and device/tablet acceptance remain open. No completion claim is made for those screens.


## HYBRID dashboard visual pass — 2026-12-06
- Home dashboard: switched secondary surfaces and the tomorrow-plan card to solid theme surfaces; replaced the oversized full-width gradient prayer banner with a compact solid next-prayer card, aligned time and progress, and preserved the existing countdown/calculation source.
- Prayer dashboard: replaced the large gradient upcoming-prayer block with a solid compact card; changed today's prayer times from a horizontal scroller into a six-row vertical list with a clear next-prayer highlight. Existing calculation settings, weekly/monthly table, sun arc, Qibla and alert scheduling remain in place.
- Appearance Studio: made its four section panels use the theme's solid surface instead of translucent nested panels; all existing glass controls remain available and were not removed.
- Commits: `d5cc298` (home), `810b8aa` (prayer), `f4f986d` (appearance panels). The latest source commit is `f4f986d4ed9182aa23807ab5d9ea0621653a1161`; validation must be read from a workflow run built on this exact or later HEAD.
- This is a screen-level visual pass, not final acceptance. Tablet/device QA, Settings Studio deeper audit, adhkar group/focus flow QA, and remaining widget/Quran work are still open.


## Test build 7 — 2026-12-06
- `BUILD_NUMBER` is now `7` (versionName remains `0.3.0-dev`) so the next signed APK can install as an update over the prior app build.
- Current source includes the content validator fix, 80%–200% font scaling, solid HYBRID home/prayer/appearance panels, and vertical six-prayer list.
- Latest build for the exact build-7 source is Actions run #1280: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47625557017. It is in progress; no APK is available from this run yet. Do not distribute artifacts from earlier SHAs as the build-7 package.


## Home compact pass and emulator stability update — 2026-12-06
- Home dashboard tightened for Aurora A: prayer card now uses the smaller A radius, compact 30sp time, narrower progress indicator, and the neutral line token; tomorrow-plan card now uses an opaque surface. The non-flat surface2 no longer uses translucent surface alpha, preventing the washed/translucent cards previously reported.
- Investigated instrumentation failure in run #1273: the emulator's Android system_server was killed, followed by `DeadSystemException` and `cmd: Can't find service: package` during test APK installation. This is an emulator/system-image resource failure, not a Kotlin assertion. Switched the test AVD from `google_apis` to the plain Android `default` image and reduced configured guest RAM to 1536M to reduce background Google services and memory pressure. The project does not depend on Google Play services for these tests.
- Home UI and emulator configuration changes are committed to main. Validate the latest commit through the new workflow before declaring instrumentation green. Debug and signed Release APKs from #1273 exist, with JVM tests, lint, APK packaging, signature and metadata verification passing; instrumentation remains failed on that run.
- Remaining HYBRID work (Prayer/Qibla final visual acceptance, Settings Studio completion, full device/tablet review) remains open.


## Settings Studio visual pass — 2026-12-06
- Settings dialog section navigation now shows a distinct icon beside each section label (General, Prayer, Groups, Dhikr list), improving scanability and satisfying the per-item icon requirement.
- Settings panels and section strip now use opaque surfaces rather than translucent background overlays; saved preferences, section state, and setting callbacks are unchanged.
- Android CI now has a per-branch concurrency group with cancellation of superseded builds, preventing multiple full emulator builds from competing for the same GitHub runner.
- These changes are committed on `main`; verify the newest CI run before sharing its APK.


## 2026-12-06 — Follow-up UX patch (awaiting validation)
- Added safe system-bar insets to the main content, temporary completed-card visibility reset on home return, home-card opacity binding, clickable daily-plan task rows, target-aware completion percentage, and local-midnight plan-date refresh.
- Previous verified baseline: Android Build run #1293 succeeded on commit 0d030b32e00dab9f9cc9fdd458cb82c922f897a8. This new patch is not yet validated.
- Preserve existing counter activity records and all daily/weekly/monthly/yearly achievement history. Do not reset or migrate analytics as part of these UI fixes.


## 2026-12-06 — Build 8
- App version: 0.3.0-dev.
- Previous app build number: 7. Current candidate build number: 8.
- Development workflow now packages Debug APK only. Release APK output is intentionally disabled until the user asks to resume release builds.
- The UX patch at 936858c3e5946a27d155f3bf3150f0aed5b3de20 has not yet passed CI; the build-only follow-up commit will run full tests, instrumentation, lint, and Debug packaging.


## Authoritative continuation update — 2026-12-06 11:33 UTC
- Latest user instruction: do not start or request any build. Continue source edits, repository cleanup, requirements consolidation, and roadmap maintenance only until explicitly asked to build.
- Preserve the improved current UI direction; do not roll back prior visual work.
- Latest UX requirements: portrait adhkar header must clear system status bar; hidden completed adhkar reappear after Home while current-session Undo and count remain intact; home transparency visibly affects cards; daily-plan rows open the selected dhikr/Quran task; tomorrow's date-keyed plan becomes today's after local midnight; preserve daily/weekly/monthly/yearly history.
- UX source commit 936858c3e5946a27d155f3bf3150f0aed5b3de20 includes safe insets, system-Back hide restoration, home opacity, task-row navigation, target-aware percentage, and midnight refresh. Source-only follow-up 4c7f33a adds hide restoration to bottom-navigation Home. These edits are not build- or device-validated.
- App version remains 0.3.0-dev; last recorded app build remains 7. A previously staged build 8 was not built and has been reverted. Do not increment BUILD_NUMBER until a new installable build is explicitly requested.
- Actions #1295 (run ID 47643755919) had already started before the no-build instruction. Do not trigger another run; its outcome is not physical-device acceptance.
- Consolidated requirements and source/validation audit: docs/MASTER_REQUIREMENTS.md.


## Daily-plan group and individual dhikr selection — 2026-12-06
- New user requirement recorded in docs/DAILY_PLAN_SELECTION_SPEC.md: both Today and Tomorrow must support adding a whole adhkar group at once, while allowing individual dhikr selection and deselection inside an expanded group.
- Plan tasks must persist stable dhikrId identity, never list position or array index. Group selection resolves member IDs at confirmation time; later reordering/renaming must not change which dhikr a task opens.
- Prevent duplicate dhikr tasks within the same plan date. Keep Today and Tomorrow isolated; preserve task timing/reminders, completion, counter progress, event log, and all historical records.
- **Status: requirement saved; source implementation and automated/device validation are pending.** No build was run or requested.


## Daily Plan multi-group picker implementation — 2026-12-06
- Source implementation added in androidApp/src/main/java/ai/bfb/azkar/DailyPlanDashboardScreen.kt.
- The same picker is used for the currently selected date (Today or Tomorrow). It presents expandable main groups and expandable subgroups, with checkboxes to select a whole group/subgroup and independent checkboxes for individual adhkar.
- Multiple main groups and subgroups can be selected in one pass. Individual adhkar can be excluded after selecting a parent group. The picker displays the selected count and includes Select All / Clear All.
- Selection is held by stable Dhikr.id values; task creation writes that ID to DailyPlanTask.dhikrId. The plan task opens the selected dhikr by that ID, not by list index/order.
- Added mergeDailyPlanTasksByDhikrId to prevent duplicate dhikr tasks within the same date while retaining non-dhikr tasks and existing task records.
- Added JVM test cases for same-date duplicate prevention, stable identity under reordered input, and preserving Quran/non-dhikr tasks.
- **Status: source and test code authored on main; tests/build/device validation not run.** No build was triggered; version remains 0.3.0-dev / build 7.

## Daily Plan group management — 2026-12-06
- Added rename controls to each adhkar group in the Today/Tomorrow plan summary. Renaming updates the display/group label on its plan tasks while preserving each task ID, stable dhikrId, completion, schedule, and reminder lead.
- Added move-up/move-down controls for a whole plan group. All dhikr tasks belonging to that group move together; their internal order is preserved. Non-dhikr tasks keep their relative placement/slots, and no counter or achievement records are rewritten.
- Added pure helper functions and JVM test cases for rename invariants, whole-group reordering, internal order preservation, and boundary behavior. Tests have not been run.
- Source-only change on main. No build, CI dispatch, or device validation was performed. Version remains 0.3.0-dev / build 7.
- Follow-up safety: renaming to another existing group name is rejected to avoid silently merging two distinct groups. Added a regression test; still unrun.

## Daily Plan individual-task editing — 2026-12-06
- Added an edit action to each task row: change the task's plan title, scheduled time, and reminder lead (0–60 minutes). Saving uses the existing date-keyed store and reschedules upcoming alarms.
- Added up/down controls for a dhikr within its own group only. The group membership and other groups' order are not changed by the operation.
- Task editing deliberately does not edit canonical dhikr text, stable dhikrId, target count, live counter progress, completion state, or group name. Existing task ID is retained.
- Added JVM regression tests for preserved task identity/progress fields, title/reminder validation, and within-group reorder. Tests are authored but not run.
- Source-only; no build, CI dispatch, or device validation. Version remains 0.3.0-dev / build 7.

## Home Studio requirements — 2026-12-06
- User requested a complete Home appearance control center: transparency, colors, themes, fonts, background, coherent icon families, icon size, and Home card styling.
- Detailed scope and acceptance criteria are in `docs/HOME_STUDIO_SPEC.md`.
- Existing global appearance settings must remain compatible; add Home-only overrides with explicit inheritance and safe reset behavior.
- **Status: spec and roadmap recorded; implementation pending.** No build/tests/device validation performed for this request. Version 0.3.0-dev / build 7 unchanged.

## Home Studio — first source implementation slice (2026-12-06)
- Added a separate `HomeAppearanceSettings` model; global appearance and Home-only overrides are stored independently.
- Persisted Home background/surface/accent HEX values, card style (solid/glass/outlined/elevated), glass opacity, radius, icon family treatment/scale, and optional Home-only font family/scale with versioned SharedPreferences keys and safe defaults.
- Appearance Sheet now includes an expandable Home Studio section with live controls and a sample card, including a Home-only reset action.
- Home dashboard consumes these values for its page background, card surfaces, accent, corner radii, card outlines/elevation, semantic icon treatments, and optional typography override.
- Added AppSettingsTest cases for Home defaults and validation. Tests are authored but not executed.
- Remaining: photo background/crop/overlay, true separate icon artwork packs, per-card overrides, Home-specific theme mode/palette, preview Apply/Cancel transaction, density/padding controls, contrast guard for arbitrary user colors, and phone/tablet acceptance.
- Source commits: `f22f49e`, `6030f1d`, `fdf5d6f`, `0a9d67c`, `931db9a`, `95ffe0f`, `d29af76`, `c4d3702` (tests).
- No build/CI/test/device validation. Version remains 0.3.0-dev / build 7.

## Home Studio source review follow-up — 2026-12-06
- Preserved the original positional constructor order of `AppSettings` by placing the new Home settings property last, reducing compatibility risk for existing callers.
- Added Home-surface contrast adjustment for text, muted text, and accent roles against the selected Home background and effective card surface. This is a source-level safeguard; arbitrary color combinations still require visual review.
- Still no build/test execution or device validation.


## Home Studio continuation — 2026-12-06
- Added Home-only card padding, section spacing, and Compact / Comfortable / Spacious density preferences to the typed settings model.
- Added versioned SharedPreferences persistence with backward-compatible defaults.
- Wired layout controls through the Appearance Sheet and across the Home dashboard's main cards, plan cards, progress cards, Quran/activity cards, and quick-action cards.
- Added domain test cases for new defaults and range validation. They are authored but **not run**.
- Source review removed a duplicate border named argument from the next-prayer card. This was a textual source correction, not compile verification.
- Still open in Home Studio: device image background and crop/overlay, true icon artwork packs, per-card overrides, Home-only theme mode/palette, transactional Apply/Cancel, full typography controls, and accessibility/device review.
- No build, tests, CI dispatch, or device validation. **Version 0.3.0-dev / build 7 unchanged.**


## Home Studio persistence follow-up — 2026-12-06
- Completed settings-repository read/write wiring for the full HomeAppearanceSettings contract: image library/selection, fit and overlay, Home theme mode, text/muted colors, font weight, line height, letter spacing, and per-card override map.
- Added JSON encode/decode for bounded image lists and per-card override values; preference keys are versioned and legacy defaults remain intact.
- Commit: `3cda278eb2e6e5f68cf909f011cc2574f0d89245`.
- UI/rendering completeness remains open; this is not a claim that crop positioning, text protection, actual icon art packs, per-card editor, or theme/typography controls are finished.
- No build, tests, CI, or device validation. Version 0.3.0-dev / build 7 unchanged.

## Home Studio source implementation — 2026-12-06
- Background: crop focal X/Y controls are persisted and applied consistently in preview and live Home; Fit/Crop/Fill remain selectable. Protective overlay is clamped to 25–85% in the model, preference adapter, UI, preview and live rendering.
- Icon system: five existing artwork treatments are now routed through the main prayer/plan/Quran/progress/feature card icon placements.
- Per-card editor: supports style, opacity, corner radius, padding, inner spacing, surface/accent colors, text scale and icon scale. Reset removes only the selected card's overrides.
- Home theme and typography: Home Light/Dark/Follow-global mode, foreground colors, font family/scale/weight, line height and letter spacing are connected to dashboard rendering; sample preview uses custom colors and typography.
- Transaction: Apply saves the Home draft; Cancel discards the draft and newly imported images and closes the editor.
- Added domain validation tests for focal point, overlay minimum, and per-card scales. Tests have not been run.
- Still required before declaring fully accepted: test/build after user authorization and physical phone/tablet review (crop framing, RTL, landscape, large font, contrast). No build/test/CI/device validation. Version 0.3.0-dev / build 7 unchanged.


## Complete Home Studio source implementation — 2026-12-06

### Delivered in Android source
- **Private image library:** multi-select import from the device; copies images into the app-private `filesDir/home-backgrounds` directory (no broad media permission); up to 12 entries, 20 MB per imported image; thumbnail gallery; select/remove; bounded bitmap decoding for thumbnails, preview, and dashboard.
- **Image composition:** Crop / Fit / Fill bounds, horizontal and vertical focal-point sliders, configurable overlay color and opacity, plus an automatic minimum protective overlay when a photo is active. Failed or missing images fall back to the selected Home color theme.
- **Real icon artwork families:** existing bespoke semantic artwork, outlined Material artwork, duotone treatment, a custom Islamic geometric star motif with distinct outlined glyphs, and a soft filled glyph set. All `AzkarIconKind` values are mapped in both vector sets.
- **Per-card customization:** 11 Home cards have independent overrides for style, opacity, radius, inner padding, spacing, accent/surface colors, font scale, and icon scale. Missing override values inherit the general Home Studio setting; each card can be reset independently.
- **Independent Home theme:** Follow global, Light, or Dark with Home-specific background/surface/text/muted/accent values.
- **Transactional editing:** Home controls update an in-memory draft. The preview reflects the draft; Apply writes settings first and only then removes replaced private image assets; Cancel restores the saved draft and removes newly imported uncommitted images. Closing the sheet without Apply discards the draft.
- **Typography:** Home font family and scale (or global inheritance), weight 400–900, line-height multiplier 0.9–1.6, and letter spacing -0.02–0.12 em. Amiri is included among the Arabic font choices.
- **Accessibility safeguards:** WCAG contrast adjustment for primary text (4.5:1) and supporting/accent roles (3:1 where used for non-body roles); per-card text contrast recalculation; photo overlay protection; bounded image decode; scrollable settings controls and 76 dp image thumbnails. The dashboard content remains width-constrained for larger displays.

### Validation and remaining acceptance
- [x] Source model, validation bounds, versioned persistence, UI controls, dashboard wiring, and documentation updated.
- [x] JVM test cases added for defaults, image URI/focal-point bounds, theme, typography, icon family, and card override validation.
- [ ] Run tests/build only after the user's explicit authorization.
- [ ] Device QA on a narrow phone and a tablet: import/restore/remove images, memory behavior, RTL, large font scaling, all card overrides, screen-reader labels, and contrast on real photographs.
- [ ] HarmonyOS native implementation remains a separate platform task; this batch is Android Compose only.

**No build, tests, CI, or device checks were run. Product version remains 0.3.0-dev; build/versionCode remains 7.**

## Cross-screen source audit — 2026-12-06
- Shared typography provider now wraps Content Management, Daily Plan, Settings, Appearance Studio, and bottom navigation. Existing wrappers remain on Adhkar, Home, Prayer, Quran, and Widget Studio.
- Prayer setup was a broken route: its setup buttons previously opened Widget Studio. Added an in-screen setup dialog with calculated/manual source, Egyptian General Authority/Umm al-Qura/MWL/North America/Karachi methods, Asr standard/Hanafi, high-latitude rule, coordinates/time zone, manual HH:mm timetable, minute adjustments, 24-hour preference, validation, and local persistence. MainActivity no longer routes this action to Widget Studio.
- Fixed malformed Home prayer-card Surface call (extra closing parenthesis) found during source delimiter review.
- Static delimiter checks pass for MainActivity.kt and PrayerDashboardScreen.kt after these edits. This is not a compiler or build result.
- Remaining: full functional regression, permission/notification checks, responsive visual QA on phone/tablet, and CI/build after explicit authorization. No build/tests/CI/device validation. Version 0.3.0-dev / build 7 unchanged.


## Versioned APK/ZIP and Huawei install-trust follow-up — 2026-12-06
- Kept `VERSION=0.3.0-dev` and `BUILD_NUMBER=7`; no increment was made.
- Made the in-app navigation-drawer version block more legible and included version, build number, and installed application ID.
- Updated the manual-only Debug workflow to retain the versioned APK and additionally package a versioned ZIP containing the APK, build manifest, APK checksum, and signing-certificate report. A separate ZIP checksum is produced. Artifact names include version/build.
- Added `docs/HUAWEI_INSTALL_TRUST.md` documenting the current Debug identity, sideloading/debug-signing warning causes, stable publisher-signing requirements, Huawei false-positive review path, and the system boundary around any "open anyway" choice.
- Workflow/source edits are not build evidence. No build, tests, CI, APK/ZIP generation, signing-key change, or Huawei device verification was performed.
- Important: the current Debug variant uses application ID `ai.bfb.azkar.debug`; do not change application ID or signing key as a quick fix. Compare the existing installed APK certificate fingerprint before any signing transition.


## Prayer accuracy and scheduling hardening — 2026-12-06
- Prayer setup now offers an offline Egyptian city selector populated from the curated `EgyptPrayerCities` list. Choosing a city fills its display name, `Africa/Cairo` time zone, latitude, and longitude together; coordinates remain editable for finer local accuracy.
- Prayer settings changes now always reconcile scheduled alarms when a saved prayer configuration exists. This also runs when all prayer automation switches are off, allowing old alarms to be cancelled rather than left stale.
- Prayer automation now maintains a rolling seven-day window instead of pre-scheduling 31 days. A dedicated local-midnight refresh alarm replenishes the window; ordinary prayer events do not cancel same-minute sibling alarms. This reduces the worst-case number of pending AlarmManager events when notifications, iqama, and smart silent mode are all enabled.
- Solar equation seasonal angle now uses the actual Gregorian year length, including leap years.
- Added unit-test source for leap-year chronological output and Cairo timezone/DST offset behavior. Tests were authored but not run.
- Calculation remains an offline astronomical estimate; the Egyptian General Authority option uses the configured Egyptian angles and should be compared with the user's local official timetable before relying on it. Manual timetable remains available.
- No build, tests, CI, or device validation. Version 0.3.0-dev / build 7 unchanged.

- Added `docs/PRAYER_TIMING_ACCURACY.md` and a Cairo 2026-12-06 regression fixture using the Egyptian Survey Authority's published table (Fajr 05:05, sunrise 06:37, Dhuhr 11:46, Asr 14:36, Maghrib 16:55, Isha 18:17; max 2-minute tolerance). The test is authored, not run. Official reference: https://www.esa.gov.eg/praytimes.aspx.


## Home Studio illustrated icon pack — 2026-12-06
- Added `HomeIconFamily.ILLUSTRATED` as a distinct Home Studio choice. It draws twelve icon-specific Canvas illustrations (sun, crescent, mosque, heart, widgets, settings, open Quran, clock, tasbih, Qibla compass, daily plan, collections) instead of reusing a Material glyph with only a different background/container.
- Existing Home Studio source already includes device photo import/library (up to 12 internal copies), crop/fit/focal position, protective overlay, independent Home theme/colors/typography, global card layout, and per-card overrides/reset. These remain source-level features pending runtime QA.
- Added a model test for the new icon family; test not run.
- Static delimiter scan passed for MainActivity.kt and AppSettings.kt; not a Kotlin compiler check.
- No build, tests, CI, or device validation. Version 0.3.0-dev / build 7 unchanged.


## Daily Plan notification/progress audit — 2026-12-06
- Fixed the Home dashboard's daily-plan percentage to use live per-dhikr target overrides, matching the completed-task count and individual task progress.
- Daily Plan reminders now use a dedicated local-midnight refresh alarm to advance the today/tomorrow window. Ordinary task reminders no longer reschedule the whole window, preventing same-minute tasks from cancelling one another. Notification denial does not affect the independent midnight refresh.
- No build, tests, CI, or device validation. Version 0.3.0-dev / build 7 unchanged.


## Qibla compass orientation audit — 2026-12-06
- Qibla sensor heading now remaps the rotation-vector matrix according to the current display rotation (0/90/180/270) before deriving azimuth. This addresses the prior portrait-only assumption and improves tablet/landscape behavior.
- Hardware compass behavior still requires physical validation and calibration on each device; no sensor tests/build/device QA were run.

- Daily Plan notifications now use the full positive task-ID hash as the notification ID instead of a 10-bit bucket, reducing collisions when many tasks have reminders.


## Daily Plan exact-dhikr navigation correction — 2026-12-06
- Replaced the fixed 220 ms delay and stale captured `visibleAdhkar` lookup with a state-driven `LaunchedEffect` that waits for the selected collection/subgroup list to recompute, then scrolls to the exact stable dhikr ID.
- Direct plan navigation now always opens the individual dhikr level, including items without a subgroup. It temporarily reveals only the selected completed card from session-hidden/dismissed sets without changing count, completion history, or event log.
- No build/tests/device validation. Version 0.3.0-dev / build 7 unchanged.


## Home Studio selected-card preview — 2026-12-06
- Updated the live sample preview to reflect the selected card override (style, surface/accent, opacity, radius, padding, font scale, and icon scale), not only the global Home style. Preview text contrast is recalculated against the selected card's composed surface.
- No build/tests/device validation. Version 0.3.0-dev / build 7 unchanged.

- Corrected Home Studio preview typography inheritance: preview now follows global font scale/family when the Home page is set to inherit, and uses Home-specific values only when independent. Solid-background preview also uses the selected Home background color.


## Home ↔ Daily Plan back-navigation correction — 2026-12-06
- Added origin-aware back behavior for Daily Plan. Opening Today/Tomorrow Plan from Home now returns directly to Home when Back is pressed; opening the plan from the Adhkar navigation drawer returns to the previous Adhkar screen. Notification-launched plans also return to Home.
- This avoids the prior intermediate jump to the Adhkar list after leaving a plan opened from Home.
- No build/tests/device validation. Version 0.3.0-dev / build 7 unchanged.


## Prayer accountability integration — 2026-12-06
- Reviewed the two user-provided Dropbox Markdown references: the unified Adhan/prayer/accountability product prompt and the three-stage sample-code bundle.
- Reused the existing `ai.bfb.azkar` package, existing prayer time engine, existing prayer dashboard, and existing rolling alarm scheduler. No parallel app, package ID, scheduler, or prayer calculator was introduced.
- Added a separate pure-domain prayer accountability model: five obligatory prayers, self-reported outcomes (not recorded / not yet / in congregation / on time / explicitly missed), missed-prayer reasons and make-up tracking (free-text notes intentionally deferred until encrypted notes storage), the twelve commonly listed confirmed rawatib rakahs as per-prayer before/after counts, and separate Shaf/Witr and Qiyam counts.
- Added an isolated versioned SharedPreferences repository that stores one atomic JSON snapshot per local date and a separate post-prayer follow-up configuration. It does not rewrite counters, adhkar, notes, content, settings, or widget stores.
- Added a collapsible accountability panel to the existing Prayer Dashboard with editable daily records, reason selection, make-up status, rawatib counters, Shaf/Witr and Qiyam counters, default 30-minute follow-up, per-prayer enable/disable and optional per-prayer delay, and day/week/month/year summaries.
- Extended the existing rolling seven-day prayer scheduler to schedule follow-up notifications using the selected prayer timezone and current prayer calculation source. Same-day follow-up remains schedulable after the prayer time if the configured delay has not yet elapsed. When exact-alarm access is unavailable, the existing inexact fallback remains in use.
- The follow-up notification body opens the Prayer Dashboard with the accountability panel expanded. Its one-tap actions record congregation / on-time / not-yet outcomes in the scheduled local-date record; not-yet is not counted as missed. A missed state must be selected explicitly in the panel. No automatic prayer status is inferred or recorded without a user action.
- Source-only work. Domain tests were added but not run. No Gradle build, CI run, APK/ZIP, instrumentation, or device validation was performed. Version remains `0.3.0-dev`; build/versionCode remains `7`.
- Religious-content note: the panel is a personal tracking tool, not a fatwa or judgement. Hadith wording, rawatib presentation, and school-specific variations require qualified review before being presented as definitive religious guidance.

- Added a dedicated `PRAYER_ACCOUNTABILITY` element and an accountability template to the existing per-instance Android Glance Widget Studio. The widget reads the same daily repository and shows recorded Fard count, congregation/on-time/not-yet/missed counts, and rawatib progress; notification actions request a one-time widget refresh through WorkManager. The existing prayer, Qibla, selected-text, and linked-dhikr widget architecture remains in place.


## Offline Adhan audio implementation — 2026-12-06
- Added per-prayer local audio URI selection through the system document picker, persisted URI grants, individual prayer toggles, playback volume, test-play and stop controls.
- Added a dedicated mediaPlayback foreground service using the existing prayer alarm receiver/scheduler, Android audio focus, a persistent stop notification, and no network access or system-volume override.
- Added foreground-service manifest permissions and a push-triggered [build] CI gate while preserving manual workflow dispatch.
- Candidate build number advanced from 7 to 9 because build 8 was already generated on an earlier source checkpoint and must not be reused.
- Source changes are committed only after all related files and documentation are updated. Build/test/device validation must be read from the new current-HEAD workflow run; do not treat prior build 8 as validation.
- Adhan playback uses a user-selected local recording; no copyrighted recording is bundled. Android implementation only; HarmonyOS native playback remains separate.
- Huawei/Samsung device validation, exact alarm/Doze/reboot tests, audio-focus tests, and accessibility review remain required.


## Evaluation candidate — build 10 (2026-12-06)
- Build 9 did not produce an APK: CI found one failing Cairo DST assertion and three Compose `produceState` lint errors; the build step was therefore blocked.
- Corrected the DST regression assertion to verify the actual seasonal local-time offset shift and replaced the three non-emitting image `produceState` calls with remembered state plus `LaunchedEffect` image loading.
- Also corrected the daily-plan padding overloads, prayer-screen scrolling import, and prayer-accountability JSON encoder return type.
- Build 10 is the next evaluation candidate. Its current-HEAD JVM tests, lint, Debug APK build, version metadata, ZIP and checksums must all pass before distributing it.
- Offline Adhan audio source implementation is present; actual alarms, URI permission persistence, audio focus, Huawei/Samsung install and playback still require physical-device acceptance.
- User will provide the approved Adhkar content package; until received and validated, the current content set is not declared final.

- Build 10 CI trigger: source/test fixes and evaluation metadata are now on main; run the debug-only quality gate on this exact HEAD.


## Build 10 evaluation result — 2026-12-06
- CI workflow: Android Build #1325 — SUCCESS. Source commit: `24fcb2c7bf67748a2b81ea38a70761750b65c8c5`.
- Version: `0.3.0-dev`; build number / Android `versionCode=10`; Android `versionName=0.3.0-dev-debug`; application ID `ai.bfb.azkar.debug`.
- JVM unit tests: 151 passed, 0 failed, 0 ignored.
- Android instrumentation sources: compiled successfully. Emulator-backed execution was skipped on the fast push build; it remains available through manual workflow dispatch and is not claimed as passed.
- Android lint: 0 errors, 33 non-blocking warnings. Warnings mainly concern dependency freshness, redundant SDK guards given minSdk 26, target-SDK freshness, and duplicate launcher icon resources.
- Debug APK assembly, APK signature verification, application ID/version metadata verification, versioned APK ZIP, build manifest, and SHA-256 upload: all succeeded.
- APK SHA-256: `2fdaa2627114a6fd948f7389a8c88916a148cccf376b41d019feb91e8a0a162d`.
- Evaluation ZIP SHA-256: `502bd658495262b2be746f0fe5b4c213627807b4740871a481d330e755c9e4d1`.
- Debug certificate SHA-256: `9c8301bda85eec22ad1b89bdeb875cec33388639f10dbd4a1ce0a5fa19113fa5`.
- Important signing note: the Debug certificate differs from the older build 8 certificate (`d249d260818796e80e9cb688916671033b433cc05c2d6cf1670e9947fc186384`). Android may reject an in-place update from that earlier APK. Do not uninstall an existing app with important local data before exporting/backing it up. A stable signing key must be configured for future update continuity.
- This is a Debug evaluation build, not a production release. Huawei security reputation and physical-device install/playback are not verified by CI.
- Device acceptance still open: Samsung S25 Ultra, Huawei MatePad, Adhan local URI persistence/playback, exact alarms/Doze/reboot/timezone behavior, and HarmonyOS-native playback.


## Centralized specialist-agent execution — 2026-12-06
- Added `AGENT_TASKS.md` and `docs/AGENT_EXECUTION_PLAN_2026-12-06.md` to coordinate bounded specialist workstreams under one project manager.
- Workstreams: integration, adhkar/content import, prayer/Adhan, Android architecture, UI/UX/accessibility, data safety/security, QA/compatibility, and HarmonyOS feasibility.
- This is a centrally coordinated work model; it does not claim independent background agents have been deployed.
- Current P0 task: reproduce and repair the reported adhkar file-import failure with picker-to-stage tests.
- Current version/build remain `0.3.0-dev` / `10`; no new build was dispatched as part of this audit.


## Coordination checkpoint — 2026-12-06 17:30 UTC
- Current GitHub main HEAD: `3fa4794b5d546183906cf85eaa32f990f14b7d2f`; commits since the last app source checkpoint are documentation-only.
- Latest documentation pushes Actions #1340–#1345 were skipped by the manual-only build workflow; no new app build or tests were run. Last verified app build remains 0.3.0-dev/build 10, run #1325, source SHA `24fcb2c7bf67748a2b81ea38a70761750b65c8c5`.
- Added specialist roles for encyclopedia editorial/source verification, Settings Studio, Quran/mushaf integrity, and cross-app visual system. These are centrally coordinated workstreams, not independently running background agents.
- Next sequence: reproduce import defect; complete workbook audit and source verification; export validated attributed JSON; import as DRAFT and test approval/data preservation. No workbook edit, content export, or app merge has yet occurred.
- Workbook editing remains blocked by the prior analysis-tool availability failure; uploaded source was not readable as parsed text through Files. Do not claim completion or use guessed text. Build remains gated on explicit user request.


## Import repair checkpoint — 2026-12-06 17:55 UTC
- Inspected the exact uploaded XLSX package structure (read-only): 12 sheets; category data is in sheets 3–11, with an index at sheet 1, a duplicate consolidated sheet at sheet 2, and a development map at sheet 12. Category sheet headers are مسلسل، الذكر، عدد المرات، الفائدة، السند، التوثيق، ملاحظة التوثيق.
- Confirmed importer mismatch: previous implementation read only the first worksheet and required separate title/body columns. This workbook's first sheet is not a data sheet and category sheets use one الذكر column.
- Committed multi-sheet importer and regression test to main. It skips index/consolidated/map sheets, imports matching category sheets, preserves exact text cells and provenance, stores source/benefit/file status/note, and flags nonnumeric repetition wording for editorial review.
- Also ported CSV groupName support and aligned JSON staging cap to 10 MiB, matching the file picker.
- Commits in this repair sequence: 9ecd476, e636fe4, eaedafe, e40cf6f, 75320bd, 15c8c2a, 090e497, 0513e2e, b237c66 (all on main; latest SHA must be checked before further edits).
- Validation remains pending: no Gradle/JVM tests, CI, APK build, Android SAF/device import, edited workbook, JSON content export, or app content merge. Track verification in issue #4.
- Quran package reader already has checksum/license/114-surah/6236-ayah/604-page integrity checks in domain models and repository; source dataset installation and device acceptance remain open. Tafsir and recitation assets are not installed.
- SettingsDialog currently has General, Prayer, Groups and Individual Dhikr sections; AppearanceSheet has collapsible theme/typography/home studio panels. Audit of all setting persistence and screen coverage remains open.
- Issues #4–#7 track import validation, Quran integrity, Settings Studio and visual system. Draft PR #3 was closed as superseded (not merged) after porting its changes to main.
- No new build was dispatched; keep build number/version unchanged.


## Workstream routing addendum — 2026-12-06 18:02 UTC
- Editorial workbook verification and reviewed XLSX/JSON export: Issue #8.
- Importer validation remains Issue #4; expected source count is 271 records across the nine category sheets.
- Specialist audit issues: Quran #5, Settings #6, visual system #7.
- Latest verified main HEAD at this checkpoint: cbde6440d22a6127456b359ee182afb13c3d4f8a. Latest Actions #1369–#1371 were documentation-only and skipped. No build/test run has been performed for the new importer changes.


## Coordination snapshot — 2026-12-06 19:45 UTC
- Repository branch: `main`; latest coordinated HEAD recorded in `AGENT_TASKS.md`: `65dedaa41e82367eafb9fc31d8a20040bd4c41ff`.
- Product identity is unchanged: `VERSION=0.3.0-dev`, `BUILD_NUMBER=10`, Android application ID `ai.bfb.azkar` (Debug suffix `.debug`). Do not increment the build number or dispatch a build without the user's explicit request.
- Last verified Android evaluation remains Build 10 / Actions #1325 on source commit `24fcb2c7bf67748a2b81ea38a70761750b65c8c5`: 151 JVM tests passed; instrumentation sources compiled but emulator execution was skipped; lint reported 0 errors / 33 warnings; Debug APK/ZIP and checksums were uploaded. This is not proof that the later source tree or devices are validated.
- Dropbox Mushaf references were fetched in full from `/AZKAR/Elmoshaf/`: `برومبت دمج تجربة المصحف والورد اليومي في تطبيق أذكار.md` and `الكود الكامل المجمع بصيغة Markdown.md`. They are review inputs, not merged code.
- Accepted for adaptation: Mushaf paper themes, difficult-word metadata, ayah action sheet, source-attributed tafsir/asbab packages, durable ayah reflections, sequential/fixed Quran wird, Daily Plan/Glance integration, and SHA-256 package verification as part of the existing package lifecycle.
- Rejected as-is / requires redesign: in-memory-only reflection store; simplistic Canvas Arabic share renderer; cursor range truncation/wrap defects; page/juz/hizb bridge fallback to Surah 1/Ayah 1; and unverified surah-virtue / targhib-tarhib alert text. Do not add religious claims without verified sources and editorial approval.
- Existing Quran workstream is Issue #5; do not create a duplicate. Existing importer issue #4, encyclopedia editorial issue #8, settings issue #6, visual audit issue #7, and Settings Dropbox review issue #9 remain open.
- Current P0: reproduce and validate the Android SAF file-import path (JSON/CSV/XLSX) and validate prayer/Adhan scheduling/audio. The multi-sheet XLSX source fix is committed but not yet verified by current-HEAD tests or device flow.
- Current project-wide validation gaps: no full current-HEAD CI after the latest source batches, no physical Samsung/Huawei acceptance, no confirmed Huawei warning diagnosis, no verified licensed Quran data/tafsir/recitation packages, and no native HarmonyOS source.
- Roadmap checklist snapshot: 47 of 102 items marked source-implemented (46%). This is a source checklist ratio only; it is not a quality, test, or release-readiness score. Stage-level ratios are recorded in `ROADMAP.md`.
- Planning estimate (not a promise): 2–4 weeks for a carefully validated Android evaluation candidate and priority UX closure; 5–8 weeks for a broader Android v1 candidate, subject to licensed Quran assets and physical-device testing; native HarmonyOS parity is a separate 4–8+ week track after Android contracts stabilize.
- No source code, Quran text, user data, package identity, or build number was changed in this documentation update. No APK build or device test was run.


## Source implementation checkpoint — 2026-12-06 19:55 UTC
- Current source checkpoint before this documentation sync: `46b390f46f50ddc4b77a09ce679890ea91811a89` on `main`.
- Product identity remains `0.3.0-dev`, build `10`; package/application ID unchanged. No build number increment.
- Importer repair batch: new `ContentImportFormat` detects XLSX from ZIP signature and JSON/CSV from content when providers return generic MIME/name; SAF reading, detection, parsing, decoding and repository staging now run on `Dispatchers.IO`; DRAFT-only staging and 10 MiB bound remain. New detector tests were authored.
- Quran Dropbox adaptation: added `QuranAyahReflection`, local persistent repository, and reader action/editor for personal ayah reflections; added sequential Quran wird slice generation with correct wrap-around and exact Surah/Ayah index resolution. Added model, repository instrumentation, and wird-engine tests.
- These are source changes and authored tests only. No Gradle test, CI run, APK build, emulator run, or physical-device test has been completed for this checkpoint.
- Security limitation: reflections are currently stored in app-private SharedPreferences without encryption. Keep them local; do not include in cloud sync or backup until encrypted storage and export policy are implemented.
- Quran gaps remain: sequential engine is not yet linked to Daily Plan/Glance; no licensed tafsir/asbab/recitation packages installed; share-card Arabic font/shaping still needs visual QA; full corpus fixtures and real package integration are pending.
- Import gaps remain: real SAF picker-to-stage path must be tested on Samsung/Huawei with actual JSON, CSV and XLSX documents; provider-specific errors are not yet reproduced.
- No Quran text, supplied workbook, approved content, user data, version, package ID, or build number was changed.


## Follow-up source delta — 2026-12-06 20:00 UTC
- Latest source checkpoint: `073e983b280bc962728f4ae927b16c8d60c45700` on `main`.
- Tightened Quran wird corpus validation to reject non-sequential ayah order, duplicates, and surah gaps; added a regression case.
- Tightened CSV detection so semicolon-delimited text is not misidentified as CSV while the parser supports comma-separated files only.
- All new test files remain authored but unexecuted. The push workflow for the preceding source checkpoint was skipped; no successful current-source CI is available.
- Version/build remain `0.3.0-dev / 10`. No APK or device test.


## Executive execution directive — 2026-12-06 19:55 UTC
The user has authorized closure of genuinely completed work and parallel execution across the remaining specialist tracks. No feature-level issue is to be closed on source implementation alone. The latest recorded source additions (import provider detection/IO staging; Quran reflections and sequential wird engine) have authored tests but have not yet been executed against current HEAD. They remain implementation-complete / validation-pending, not accepted.
- P0 parallel: importer SAF validation; prayer-time and Adhan runtime/accuracy validation; encyclopedia editorial/source review (no content approval before evidence).
- P1 parallel: Quran/Mushaf integrity and Daily Plan integration; Settings Studio persistence/RTL audit; cross-app visual/responsive audit; architecture and data-safety review; QA regression matrix.
- HarmonyOS is a separate ArkTS/ArkUI architecture and implementation stream; Android APK compatibility is not native HarmonyOS support.
- Central integration rule: isolate file ownership, avoid concurrent edits to MainActivity/shared settings, require focused tests and review before merging.
- Completion rule: close only after acceptance evidence. The Dropbox reference comparison subtask is complete; the wider Settings/Dropbox issue remains open.
- Version/build remain 0.3.0-dev / 10. No build or APK was generated by this directive.


## Source review increment — 2026-12-06 20:16 UTC
- Importer safety fix: CSV repetition text that cannot be parsed as a positive number is now preserved verbatim and marked `EDITORIAL_REVIEW_REQUIRED` instead of silently becoming a fixed count of 1. Arabic-Indic digits are parsed as numeric counts while the original source text is retained.
- Source commit: `a93a0388fd0c6b6c0b3bc3e0ed724d598900ed5f`; regression test commit: `9b0a93fa7dba0f6ba3e5246c5450611ca11ff68b`.
- The XLSX importer currently processes eligible category worksheets, not only the first worksheet; index/consolidated/development-map sheets are excluded. Existing tests include multi-sheet mapping.
- **Not yet validated:** these newest tests have not been executed; SAF picker-to-stage instrumentation and real Samsung/Huawei provider tests are still missing. No build or APK was dispatched. Keep version/build at `0.3.0-dev / 10`.
- Prayer/Adhan static review confirms the local mediaPlayback service and alarm/reschedule source declarations. Android background-FGS policy, persisted URI permissions, Doze, reboot/timezone, audio focus, and physical-device behavior remain acceptance gates.


### 2026-12-06 — CSV repetition integrity follow-up
- Imported non-numeric repetition wording is retained verbatim and marked `EDITORIAL_REVIEW_REQUIRED` with `defaultCount = null`; no numeric repetition is invented.
- Arabic-Indic and Eastern Arabic-Indic digits are normalized for numeric parsing while original source text is retained.
- Regression coverage added for both cases. Test execution remains pending; workflow is manual-only and was not dispatched to avoid producing an APK.
- Source: `ddbb818b80bab545fc685ddc3a669bf45d1844bc`; tests: `2530a7b55c882b259271db0c0b4a08bd6ad92b4a`.
- Version/build unchanged: `0.3.0-dev / 10`.


## Parallel source checkpoint — 2026-12-06 20:28 UTC
- Confirmed `VERSION=0.3.0-dev` and `BUILD_NUMBER=10`; no version/build change.
- Added importer regression cases for Eastern Arabic-Indic numerals and ambiguous count wording with explicit selectable alternatives. The original wording remains preserved; no count is inferred from the phrase.
- Added Quran wird regression cases for Surah-boundary continuity, corpus-end semantics, wrap-around, and invalid ranges.
- Test sources are authored but unexecuted. The current-source Gradle suite, SAF picker-to-stage tests, and Samsung/Huawei device acceptance remain pending.
- Prayer/Adhan work remains static-review/calibration pending; no new prayer calculation change was made in this batch.
- No APK/build dispatched; no user data or Quran/adhkar source content modified; no issues closed.
- Source test commits: `74f31ca9cb0ee0c2b64ea1a43a461fb1b38add37`, `2c59bea6c68ff10bc0155e8f69d3529d8de4c843`.


## Settings Studio persistence test increment — 2026-12-06 20:31 UTC
- Added an Android instrumentation round-trip test for Home appearance settings and per-card overrides using the existing `SharedPreferencesSettingsRepository`.
- Covered custom colors, card style/opacity, icon family, typography, image library/selection, background position/fit, overlay, Home theme, and per-card overrides.
- Test has not been executed. The UI control-to-model audit and actual emulator/phone/tablet checks remain open. No settings storage implementation changed.
- Test commit: `56147c89b0211a5594679a8a4e5a340a2c709673`; no build/APK or version change.


## Adhan diagnostics continuation — 2026-12-06
- Added structured Android log diagnostics when the prayer alarm receiver cannot launch the adhan foreground service; the selected content URI is deliberately excluded from log messages.
- Added service diagnostics for foreground initialization exceptions, denied audio focus, MediaPlayer preparation/playback failures, and MediaPlayer error callbacks. Cleanup behavior remains in place.
- Code commits: `6c62a36c1bd1c6a27edf12cd9c4ae48231c83783` and `e6efb21eefb804b28688df7363f3502503c6a70d`.
- This is observability work, not proof that Android 14+, Doze, Huawei, Samsung, persisted URI permissions, or actual audio playback now pass. No tests were run, no APK was built, and version/build remain `0.3.0-dev` / `10`.
- Next validation: build and run current-HEAD JVM/lint/instrumentation compile gates after explicit authorization; then inspect device logs and test URI access, alarm delivery, focus transitions, and playback on physical Huawei/Samsung devices.


## Quran daily-plan navigation continuation — 2026-12-06
- Added `QuranWirdTargetResolver` to resolve a daily-plan target to its first Madinah Mushaf page using the installed validated Quran package: Surah (number or normalized Arabic name), Juz (1–30), Hizb (1–60, mapped from quarter metadata), and page range (start/end 1–604).
- Arabic-Indic and Eastern Arabic-Indic digits are normalized for target lookup. Invalid, missing, reversed, or unavailable targets fail closed; no page-1 fallback is used.
- Daily plan now passes the selected Quran task to navigation. MainActivity loads the installed offline package, resolves the target, and opens QuranReaderScreen at that page. The reader persists the selected page using its existing last-read-page preference.
- Added JVM test source for surah-name/number, Arabic digits, Juz, Hizb, page-range, and invalid-target behavior.
- Source commits: `080c6b7e541ec994354113858dc86ead76fc9859`, `e97892534ca1234f83eaa3d836ce47745cde00d3`, `66211581040290e5192564822a150658f4968024`, `cd1c582322a4a6108f2c26a17ab989c6abcb22ba`, `a14b9ae6190f0efd6c3ee780500d787edb106b3f`.
- Scope limit: this connects a task to its starting page and uses the reader's global last-read-page persistence. Per-task read-range progress/completion synchronization is not implemented yet. The resolver tests and current source have NOT been executed by CI; no APK was built. Version/build remain `0.3.0-dev` / `10`.


## Quran target-range resolution — 2026-12-06
- Extended the Quran daily-plan resolver to return the complete page interval, not only the first page, for Surah, Juz, Hizb, and explicit page-range tasks.
- Surah/Juz/Hizb intervals are derived from all matching ayahs in the installed Quran corpus; page-range tasks use the requested bounds and require matching corpus content. Missing targets fail closed.
- Added regression coverage for full Surah/Juz/Hizb/page intervals and retained the existing start-page API for navigation compatibility.
- Commits: `ba086b92ff336f45281a05c929f8926d7dd5df5e`, `1513b210f78c39b0ca6f30ea09fcca74992ee8fb`.
- Tests have not been executed and no build/APK was produced. Version/build remain `0.3.0-dev / 10`.


## Quran daily-plan reading progress — 2026-12-06
- Added date/task-keyed local persistence for Quran page visits, storing the task's resolved first/last page and a distinct set of visited pages.
- The reader reports the task's opening page and subsequent page changes only after the task's target page has been loaded. Visits outside the assigned interval are ignored.
- Daily Plan displays visited pages and derives task completion from every page in the assigned range having been opened; the Quran checkbox is display-only. Weekly history uses the same computed progress.
- The selected plan date is passed into the reader, so switching between today and tomorrow records progress against the correct date.
- Added JVM test source for distinct-page counting, range filtering, completion, and avoiding manual-checkbox completion. Tests have not been executed; persistence instrumentation and physical-device testing remain pending.
- Code commits: `043f9f175070fbc653580915ed1c73a0115e2468`, `1494be342102b8628fe0861c4431b42a44c72f92`, `740724c98cc90034f568ca5afd6dbfb601f3cd57`, `4c772e37439828dde64b2f4ed167c974068bd48b`, `1bd4dd2d469bcfe2fd1ef35bf47b036cae6f1b59`, `c0745de0fa1b0e28ef6fd3260e9b868e3535fe15`, `f16e13835beb560d6113c7f6411aae8774c7a629`, `74c91ee7fd05ccb4a4779210290e135692342038`, `46af32646882134087cb72fbeb83d25043614a33`, `d8a55720eca0965e25518ec485784321b6fa4e4d`.
- Important semantics: this records pages opened in the reader, not proof that the user read or understood every ayah. Version/build remain `0.3.0-dev / 10`; no APK built.

- Added Android instrumentation test source for a SharedPreferences round-trip of Quran task page progress, including duplicate/out-of-range page handling. The test preserves any pre-existing plan/preferences and has not been executed.
- Instrumentation test commit: `538fea7dcddcc2e973a5872ae4f9593653c40a66`; safety correction commit: `695c3df94ffc8c55f02aea62b3e22c524978d893`.


## Quran reader return-navigation correction — 2026-12-06
- Static review found that opening a Quran task from Daily Plan hid the plan, but the reader's Back action always returned Home. The user therefore could not immediately see the page-progress just recorded for that task.
- Corrected reader Back routing: when a task context exists, Back restores Daily Plan; a standalone reader still returns Home. Switching destinations through bottom navigation now clears the task/date/page-range context so a later standalone Quran session cannot inherit a stale task.
- Commits: `00d65d3dc4c787eab4ecd97e04b7b24386941042`, `8e94758856e1004dfe9eb4bd25e572c063ce47a7`.
- Static source change only. Tests, lint, current-HEAD build, and physical-device behavior have not been verified. Version/build remain `0.3.0-dev / 10`; no APK or workflow dispatch.

## Additional importer integrity finding — 2026-12-06
- Review of `AdhkarXlsxImporter.importDraft` at source checkpoint `a139dcfc029098eb0adf07a6eac2987802dae372` found that a worksheet parse exception is silently skipped for multi-sheet workbooks. This can stage an incomplete DRAFT package without clearly reporting a failed category sheet.
- Tracked as open P0 issue #12. Required behavior: fail with a worksheet-specific error or require explicit confirmation of a complete skipped-sheet report; add regression tests. No fix or test pass is claimed.

## XLSX importer correction — 2026-12-06
- `AdhkarXlsxImporter.importDraft` no longer silently skips a malformed/missing eligible worksheet in a multi-sheet workbook. It now fails the import with a worksheet-specific error, preventing a partial package from appearing successful. Explicit index/consolidated/taxonomy exclusions are unchanged.
- Added regression test source for a valid morning sheet plus malformed evening sheet; expected result is an exception naming the evening sheet, not a partial DRAFT package.
- Source commit `eb023768778e4ef6915ad204f5799d6f054de701`; test commit `1b1802f8982ad236c29caf719c8c3ebe6a0ea925`.
- Tests, lint, compile, and device-level picker/import validation have not been run. Issue #12 remains open. Version/build unchanged: `0.3.0-dev / 10`; no APK generated.

## Content package storage integrity — 2026-12-06
- `LocalContentPackageStore.readIfExists` no longer conflates malformed/unreadable package JSON with a missing file. Corrupt files now surface an explicit error and are preserved.
- Staging cannot replace an unreadable existing revision. Draft activation and rollback validate the current package before writing a replacement; approval also fails safely when current content is corrupt.
- Added instrumentation test source for corrupt staged/current file preservation. Not executed.
- Source commit `fb58b5eb5209bcb10e07d7b98b7948042e4461f2`; test commits `2c8a6cf3cbde6c42ea4c5373ba57628c7197a110`, `6ce2fa61814512790c5940ff660a61dba2787e1d`.
- Issue #13 open pending test execution, lint/compile, and content-management UI/device validation. Version/build unchanged: `0.3.0-dev / 10`; no APK.

## Strict UTF-8 import handling — 2026-12-06
- SAF CSV and JSON intake now use a strict UTF-8 decoder. Invalid byte sequences fail with an actionable Arabic message rather than silently becoming U+FFFD replacement characters that could corrupt Arabic text.
- UTF-8 BOM is removed explicitly before CSV/JSON parsing. Added unit test source for Arabic diacritics, malformed bytes, and BOM behavior.
- MainActivity commit `dfba7e4f5f9591d4bbfcaf48c24903e301cc6374`; decoder commit `9b803577b1dc8f624240430b45273821bb02e090`; test commit `e3c5af646a1bb678f9c6c6ee511cb8416087b32e`.
- Tests, lint, compile, and actual SAF-provider validation remain unexecuted. Issue #4 remains open. Version/build unchanged: `0.3.0-dev / 10`; no APK generated.

## CSV importer quote-boundary correction — 2026-12-06
- Replaced permissive quote toggling in the CSV parser with explicit quoted/unquoted/closed-quote handling. A quote inside an unquoted field and non-whitespace characters after a closing quote now produce a visible parse error instead of silently changing column boundaries.
- Escaped quotes and newlines inside quoted Arabic text remain supported. Added regression test source for malformed quotes, trailing data after a closing quote, and multiline content.
- Source commits: `6ca34960e5cb36af6af538fc015200bb88ee38fe`, `eebdc72ca43b0bec8a723854b5a53a8f7a85dda8`; test commit: `6ee27997453d8334098da538c727447c9ac43260`.
- Tests, lint, compile, and Android SAF validation remain unexecuted. Issue #4 stays open; version/build unchanged: `0.3.0-dev / 10`; no APK generated.

## Daily Plan saved-data protection — 2026-12-06
- Corrupt saved task JSON is no longer interpreted as an empty plan. Reads now surface a date-specific integrity error; saves validate the existing payload first and refuse to overwrite it.
- Selected-day UI displays the error. Weekly history marks unreadable days explicitly and warns that those dates are excluded from its progress calculation.
- Copying a plan and dhikr completion updates use guarded reads. Added instrumentation test source that verifies corrupt raw JSON survives a rejected replacement save unchanged.
- Source commits `c54dbdd8f90ac9f68ad7ec0e5428f8d33077708c`, `136a3fd87c0c48331a55acff2ba9af5d04a2e2cc`; test commit `ea805fb7070edcaf3efef0d7a81d79165837436d`.
- Added backup-gated recovery: export the exact raw JSON through Android's document picker, then explicitly confirm replacing the corrupt date with an empty plan. Reset is refused if the stored value changed after export. Instrumentation test source covers successful matching-backup reset and stale-backup rejection. Test execution, lint, compile, and device checks remain pending. Issue #11 remains open. Version/build unchanged: `0.3.0-dev / 10`; no APK generated.
- Recovery source commit `ba92f77d3c316c265722bbdc4d0a29375d18865f`; recovery test commit `ad06f4d4057337b7eca9d327861859b5626459a2`.


## 2026-12-06 verified Debug evaluation build
- GitHub Actions run `47706432584` succeeded on source commit `a42d16e8b6591eebe209a789ee5e2e5de3d8918f`.
- 188/188 JVM unit tests passed; Android instrumentation Kotlin compilation passed; emulator instrumentation execution was skipped for the push-triggered run.
- Debug lint and APK assembly passed; APK signature and version metadata were verified. Lint reported 33 warnings and 0 errors.
- Generated artifacts: `Azkar_v0.3.0-dev_build10_debug.apk` and `Azkar_v0.3.0-dev_build10_debug.zip`. APK SHA-256 `2baa11e440a308d19a4a51647947465f19dba0c7696118236e9070e5dc872e0d`; ZIP SHA-256 `dbc1e20536e655a0dc20110b1d0b16219d7d02ae86cd2c92db69af5d9dd37654`.
- Version/build remain `0.3.0-dev / 10`. This is a development Debug build, not a production release.

## Current source changes after Build 10 — not yet validated
- MainActivity surfaces content-store read errors, shows a retryable integrity warning, and avoids staging bundled fallback content when saved content cannot be read: `abdfaeb6ee78485f4b3cfb5921ea9e37aff803da`.
- Content Management catches failures during initial current/staged/approved reads and revision refresh, shows an integrity warning, and blocks new imports until storage can be read: `71249f8b45132375f3874e6559aba9b408dd4e5b`.
- These two commits are newer than the source commit used for Build 10 and require a fresh test/build run before inclusion in a later evaluation package.


## User state continuity — 2026-12-06
- App display identity currently uses `DhikrPlacement.id`. Counter progress, favorites, notes, personalization, and ordering use this placement ID as their key.
- Unchanged placement IDs preserve user state across content package revisions. Removed keys are not automatically deleted, but a replacement placement with a different ID does not inherit those values automatically.
- The content diff now exposes removed placement IDs and shows a pre-approval warning. Source commits: `7f464c880ad3f0f8571f24af397481708b723c39`, `37901723d199bdde2ad29c5fd3e6db4ffb309384`, `dc9ff1ff14371f8da0dabaf26598407d8617e632`.
- Issue #14 tracks a deterministic identity/alias and explicit migration preview. No automatic or heuristic migration has been implemented. New changes are not yet tested or included in Build 10.


## Prayer screen visual refinement — 2026-12-06
- User reported thick, distracting grey-blue frames around Prayer screen panels.
- Removed the outline from the next-prayer countdown card and the selected prayer-time row; removed the outline from expandable section headers.
- Disabled the shared glass border on every Prayer dashboard glass panel (setup, sun path, today's times, timetable, automation, qibla), preserving their surface fill, spacing, content, and accent highlight.
- Removed the outer outline from the Prayer Accountability card and cleaned its unused import.
- Source paths: `androidApp/src/main/java/ai/bfb/azkar/PrayerDashboardScreen.kt`, `androidApp/src/main/java/ai/bfb/azkar/PrayerAccountabilityPanel.kt`.
- This is a visual-only source change; not yet built or tested on emulator/device. Keep the app's selected theme colors and all Prayer functionality unchanged.


## Prayer dashboard visual follow-up — 2026-12-07
- Removed the prominent outline from the bottom edit-prayer-settings action by switching it to a borderless accent text action.
- Source commit: `294905ba40ef7c1af38a340f42fee6c70cbb15ff`.
- Source-only; no build/test/device validation yet. Version/build unchanged: `0.3.0-dev / 10`.


## Prayer times row de-cluttering — 2026-12-07
- Removed the repeated inner row surfaces from non-selected prayer times by making their backgrounds transparent; retained the subtle accent fill for the upcoming prayer.
- Source commit: `df8e07b207985dd94ac53fd791a5f14847885db6`.
- This is source-only and has not yet been built or tested. Version/build remain `0.3.0-dev / 10`.

## Super Master Advisor governance — 2026-12-06
- The user selected an advisory-only operating model for Azkar. The user remains the sole final decision-maker; the advisor analyzes, coordinates specialist perspectives, recommends the best option, explains trade-offs/risks, and requests approval before implementation or consequential action.
- No autonomous project decisions, background execution claims, recurring automation, or New Chat control are authorized by this policy.
- Read-only repository/issue/CI review and preparation of proposals are permitted. Source/product changes, commits, build dispatches, releases, migrations, content approvals, identity/signing changes, and destructive or externally visible actions require explicit user authorization.
- Immutable safeguards: never delete/disable the app or repository; never delete or silently overwrite user data/content/history; never change package identity or signing identity; never alter version/build or dispatch a build without specific approval; Debug-only evaluation remains the default; never claim unverified tests/builds/device results; preserve rollback/recovery.
- Canonical policy: `docs/SUPER_MASTER_ADVISOR.md`. User retains the right to accept, reject, or override recommendations.



## Latest execution checkpoint — 2026-12-07

- Latest adhkar source file was inspected: 253 source records across eight sheets; it matches the previous repository source v2 record-for-record in text, count, benefit, and source.
- Added application source asset v3 with 254 DRAFT records: the original 253 plus user-specified Salat al-Madad, tagged IJTIHAD and grouped under الصلاة على النبي. No default repetition count is imposed.
- Importer now accepts the optional editorialStatus field and maps ijtihad to EditorialStatus.IJTIHAD; after-prayer subgroup mapping supports الصلاة على النبي.
- Instrumentation test updated to assert 254 records and both ijtihad entries/subgroup placement. Not yet executed.
- Normal Debug workflow is capped at 20 minutes (Gradle task timeout 15 minutes) and no longer boots an emulator; it still runs JVM unit tests, compiles Android instrumentation tests, runs lint, and assembles Debug APK.
- Pending: collate a complete source for الصلاة المشيشية and the requested أحزاب النصر والبحر والإخفاء وفتح الأقفال; visually verify the basmala presentation on devices.
- No APK/ZIP build was triggered. VERSION and BUILD_NUMBER unchanged.


## V10 workbook handoff — 2026-12-07 07:50 UTC
- Correct source file located in Dropbox: `/AZKAR/Alzekr Encyclopedia/موسوعة_الأذكار_الشاملة_V10_محدث.xlsx` (129,039 bytes; modified 2026-12-07 06:30:42 UTC).
- Workbook index: 26 content/proposal sections; 322 section placements; 264 unique materials in the consolidated sheet. The index classifies 294 placements as `موثوق`, 4 as `غير موثق`, and 24 as `اجتهاد`. These are source-file labels, not independent religious verification.
- Existing Android XLSX importer on source checkpoint `ea25f9134fd90ccb32a86d1410d70661b5456404` already includes V10 title-row handling, consolidated membership matrix, dynamic section columns, section-sheet subgroup/count recovery, exact-text deduplication, and excludes the technical-only `مقترح - خصائص التطبيق` row from countable adhkar.
- **Not yet done:** the V10 workbook has not been run through Android SAF and staged into the app's local DRAFT content repository. Do not claim workbook data is bundled/merged into the app until that succeeds. The next real acceptance step is import the exact V10 file on-device, verify counts/sections/text/repetition and DRAFT staging, then build/validate current HEAD.
- Current main HEAD before this handoff: `9bcf99edfdbf7598d9a12267386721d1f403fc1f`. Latest source-bearing checkpoint: `ea25f9134fd90ccb32a86d1410d70661b5456404`. Product version/build remain `0.3.0-dev / 10`.


## V11 JSON integration and matrix editing — 2026-12-07
- User approved `موسوعة_الأذكار_الشاملة_V11.json` as the active import source. The exact uploaded JSON is now bundled at `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`; app startup routes it through the encyclopedia importer and stages it as DRAFT. Existing current/approved content is not overwritten automatically.
- Importer now supports the V11 shape (`master_items`, `total_unique_items`, `by_sheet`) and uses `master_items.groups` as the authoritative membership matrix. Display group names are normalized; the technical application-features record is excluded.
- Source declares 291 unique records. One technical-only record is excluded, leaving 290 dhikr records. The matrix yields 347 group memberships across 25 groups; one additional dhikr has no matrix membership and is retained as an unassigned row. Total staged placements: 348.
- Source discrepancy is preserved and documented: the category `by_sheet` lists 346 item rows, while the consolidated matrix has 347 non-technical membership marks. Two matrix memberships do not appear in the category sheets, and source item 69 appears in a category sheet with no matrix mark. Per user direction, matrix marks control membership; item 69 remains unassigned rather than being silently assigned.
- Source reliability labels are retained as source metadata; `موثوق` is not converted into an independently verified editorial status. The source's `اجتهاد` label remains a distinct editorial status.
- Content Management now exposes a searchable, horizontally scrollable checkbox matrix. Editing membership creates a new immutable DRAFT revision and preserves canonical text, benefits, sources, and repetition definitions.
- Daily-plan merging now deduplicates repeated dhikr IDs across overlapping selected groups and repairs legacy duplicates without dropping Quran tasks. Date rollover refreshes at local midnight and on app resume, without moving or resetting date-keyed progress/history.
- Tests were authored for V11 import, matrix revision persistence, and overlapping-group deduplication. They have not yet been executed. No build was run; version/build remain `0.3.0-dev / 10`.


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


## Execution update — 2026-12-07 11:32 UTC
- User explicitly authorized fixing, merging, and producing the evaluation APK.
- PR #21 was moved from Draft to Ready for review to permit validation. It is still open and not merged.
- Current PR head before this status update: `2723116497aa31f9310a092a0bfbd3fd81278965`; comparison with `main` reports 59 commits ahead and 6 behind (diverged), so GitHub currently reports the PR as not mergeable. Reconcile the six base-branch commits and resolve any conflicts before merge.
- Confirmed the sole V11 source asset exists at `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`; parsed source declares 291 unique records, with one technical-only row excluded from dhikr import. No legacy JSON source is to be merged.
- No workflow run exists for the current PR head and no current-head APK is available yet. Do not merge or report a build as successful until the Debug-only verification workflow passes and its versioned APK/ZIP artifacts are available.
- Product version remains `0.3.0-dev`; build/versionCode remain `10`; Release builds remain out of scope.


## Merge blocker detail — 2026-12-07 11:34 UTC
- Compared the common ancestor against both `main` and the feature branch. The branches have overlapping edits in 19 paths, including `MainActivity.kt`, `DailyPlanDashboardScreen.kt`, Quran reader/package code, importers, tests, and project documentation. A blind tree overwrite would discard or silently replace concurrent main-branch work; it is not a safe merge strategy.
- The connected GitHub actions available in this session expose PR metadata, file/commit operations, run inspection, and artifact download, but no branch-update/rebase or workflow-dispatch action. The base-branch workflow on `main` is manual-dispatch or push-to-main only; marking the PR ready did not create a CI run.
- Required next gate: reconcile/rebase the PR against current `main`, then manually dispatch the Debug-only workflow against the reconciled branch (or add an authorized PR validation trigger), confirm all tests/lint/APK checks, and only then merge. No APK is claimed.


## 2026-12-07 — V11 content source

- The latest Dropbox upload `موسوعة_الأذكار_الشاملة_V11.json` is the sole bundled encyclopedia source: `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`.
- The uploaded V11 records, sheets, and `by_sheet` mapping are structurally identical to the previously reviewed V10_2 dataset; only the title was normalized to V11. 291 unique source records; the importer excludes the one technical app-feature record, leaving 290 dhikr records.
- No V10/V10_2/235-item legacy JSON assets are used by the app.
- Validation and Debug APK build are pending CI; do not label a build as successful before the workflow finishes.


## Prayer / Adhan / Qibla master brief — 2026-12-08

- Added `docs/PRAYER_EXPERIENCE_MASTER_SPEC.md` as the consolidated product and implementation baseline for the built-in prayer experience.
- Created [Issue #27 — Prayer UX redesign](https://github.com/Mohammedazizhedia/Azkar/issues/27), covering compact Qibla layout, previous/next prayer context, location methods, licensed Adhan catalogue, iqama, Friday/quiet profiles, and Daily Plan integration.
- Updated [Issue #10](https://github.com/Mohammedazizhedia/Azkar/issues/10) with a link to the master spec. Issue #10 remains open for calculation/scheduling/audio runtime and physical-device validation.
- Source audit confirms the oversized Qibla panel comes from a full-width parent `AzkarGlassSurface` plus `QiblaCompass`'s `fillMaxWidth()`; the dial itself is fixed at 216dp. Both parent and child constraints must be corrected.
- Existing implementation already has prayer calculation methods, manual coordinates, Egypt city-centre presets, next-prayer countdown, five-prayer list, local per-prayer Adhan audio URIs, alarm/iqama/smart-silent scheduling, and date-scoped accountability with rawatib/Qiyam/Shaf-Witr tracking.
- Gaps recorded: previous-prayer state, true configured iqama countdown, global online city search, optional platform location flow, curated licensed 4–5 (maximum 10) downloadable Adhan catalogue, Friday profile, and first-class Tomorrow Daily Plan prayer routine.
- Daily Plan target baseline: five Fard prayers in congregation; first congregation is a separate user target; twelve rawatib (2 before Fajr, 4 before + 2 after Dhuhr, 2 after Maghrib, 2 after Isha), plus configurable Qiyam and Shaf/Witr.
- Widget Studio remains explicitly deferred to the final cross-domain integration phase. No source code, app version, build number, or APK was changed/dispatched in this documentation batch.
- Version remains `0.3.0-dev` / build `10`; device acceptance is not claimed.


## Prayer execution prompt expanded — 2026-12-08

- Authoritative execution prompt and detailed phased roadmap: `docs/PRAYER_MASTER_EXECUTION_PROMPT.md`.
- Supporting product spec: `docs/PRAYER_EXPERIENCE_MASTER_SPEC.md`.
- Prayer workstream tracked in Issue #27; Dhikr plan navigation defect separately tracked in Issue #24; prayer runtime validation remains Issue #10.
- Expanded prayer bundle requirements: five Fard prayers with primary congregation goal; three primary outcomes (in congregation / on time alone / missed), plus neutral not-yet/not-recorded/excused states; first congregation is a separate target; twelve rawatib; Adhan response; dua after Adhan asking Al-Wasilah; post-prayer adhkar linked to canonical Azkar records; Qiyam; Shaf/Witr; per-prayer evaluation and separate Fard/Sunnah analytics.
- User-reported Dhikr navigation defect recorded: tapping a saved plan task currently reopens the plan/dashboard instead of the selected Dhikr list/session. Expected behavior and regression tests added to Issue #24.
- Dropbox folder link was resolved as `/AZKAR/Elmoshaf` (folder name Elmoshaf). Four Markdown files are present and concern Mushaf integration/compiled Quran code/instructions; no Adhan-specific audio files or Adhan prompt material were found in this folder. A Dropbox search for Arabic Adhan/prayer terms and English `adhan audio` returned no matching files. No other Adhan-specific Dropbox URL was recoverable from available prior conversation context; do not claim that the shared folder contained Adhan assets.
- Public product research benchmarked Athanotify, Pillars and Muslim Pro; feature selection and Azkar-specific value-add decisions are documented in the master prompt.
- No app source code changed in this documentation batch. No APK built or dispatched. Version remains `0.3.0-dev` / build `10`; physical device acceptance remains pending.


## Prayer bundle + Dhikr navigation additions — 2026-12-08

- Daily Plan prayer bundle now explicitly includes Adhan response, the post-Adhan dua asking Allah for Al-Wasilah, and after-prayer adhkar linked to canonical Azkar records.
- The current Library content source `azkar-encyclopedia-v10_2.source.json` contains an `أذكار الصلاة` category (14 records per indexed metadata) with source/reliability fields; use its canonical records rather than copying dhikr text into Prayer. Audit individual source/count fields before surfacing them.
- The Adhan-response and post-Adhan Al-Wasilah dua were not found in the Dropbox Elmoshaf folder or the searched V10_2 snippets; do not assume they are already present. Source and verify these texts before adding content.
- User-reported Dhikr task navigation issue is separately tracked in Issue #24: tapping a saved plan item must open the selected normal Dhikr list/session, not the plan dashboard.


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


### Prayer automation follow-up — 2026-12-08
- Added foreground reconciliation for expired quiet-mode restoration. If DND policy access is unavailable when the restoration alarm fires, the previous-filter snapshot is retained; reopening the app or returning from system settings retries restoration.
- The retry still respects a manual DND change: if the active interruption filter is no longer Azkar's `INTERRUPTION_FILTER_NONE`, stale metadata is cleared without overriding the user's newer selection.
- Source change only; tests, lint, build, and device validation have not been run.


### IANA time-zone selection — 2026-12-08
- Prayer setup now offers a searchable dropdown of valid Java/Android IANA time-zone IDs while retaining manual entry. The field explicitly tells users to select the city time zone rather than assuming the device time zone.
- Saving still validates the selected ID with `ZoneId.of`; city search and GPS do not silently guess a remote city's time zone.
- Source-only; compile and device verification remain pending.


### Boot-time quiet-mode recovery and settings-independent restoration — 2026-12-08
- Prayer alarm rescheduling now recreates an active quiet-mode end alarm before attempting to load prayer-time settings. Clearing or corrupting the prayer schedule no longer prevents restoration from being scheduled.
- Boot/time/time-zone/package/exact-alarm receiver now attempts expired quiet-mode restoration before rebuilding prayer and Daily Plan alarms.
- Active quiet state remains scheduled to end after reboot; expired state is restored immediately when notification-policy access is available. Manual DND changes remain protected by the shared restore guard.
- Source-only; no automated or device validation performed.


## 2026-12-08 — Verified prayer build checkpoint

- Latest feature source commit: `145ca9ee0edd400c1fb63d705cd95f1fef087b52` on `feature/prayer-experience-implementation`.
- CI run `47995164087` succeeded. Tasks passed: JVM unit tests, Android test Kotlin compilation, Android lint, and Debug APK assembly.
- Test report: 238 passed, 0 failed, 0 ignored. Lint passed with non-fatal warnings; warnings are not represented as zero findings.
- Debug APK produced and checksum verified: `Azkar_v0.3.0-dev_build10_debug.apk`, `ai.bfb.azkar.debug`, version `0.3.0-dev`, build/versionCode `10`, SHA-256 `055f5d1a406365b60c945cd0ae2b668e2700d52932af59c60193af1b9de1fc6c`.
- Debug ZIP and build metadata artifacts generated. No Release build and no physical-device acceptance.
- PR #28 remains open/unmerged. Known prayer scope gaps: per-prayer iqama modes (disabled/delay/fixed time), complete individually tracked prayer task bundle, saved/global location and verified timezone workflow, licensed Adhan catalogue/download/integrity flow, and device validation.
- Existing source still has one global iqama enable/delay setting. Do not mark iqama configuration complete until the per-prayer model, persistence migration, scheduling, countdown/UI, and tests are implemented.


## 2026-12-08 — Prayer/Iqama CI checkpoint

- Per-prayer iqama reminder configuration is implemented on `feature/prayer-experience-implementation`: disabled, delay after adhan, or fixed local clock time; legacy global settings migrate once to each prayer.
- CI run `47999550368` succeeded on PR head `9adec20d9ff38d7b31e6c5b91b22af57fccacab6` (merge-preview source commit `c961afdc07c956386e55d25ec18c91c9d1dd8d2c`).
- Verification report: 242 unit tests, 0 failures, 0 ignored; debug APK assembled and signed; lint passed with non-fatal dependency/target SDK warnings.
- APK SHA-256: `659233c4a05669def3c938acb169cb3cd6b360dc11778cdda5d992041dd297f2`; package ID `ai.bfb.azkar.debug`; version `0.3.0-dev`; build 10.
- Signature comparison against the preceding build confirmed changing runner-generated debug certificates. Workflow now supports stable Debug signing through Actions secret `AZKAR_DEBUG_KEYSTORE_BASE64`; until configured, CI will continue to produce ephemeral-signature APKs. No Release build and no physical-device acceptance are claimed.
- User feedback deferred for later: daily plan did not roll over at the reported “12 م” boundary; prayer card reduced visibility of existing adhkar/Quran tasks. Do not redesign the daily plan until the user supplies the requested specification.


## Latest verified prayer checkpoint — 2026-12-08

- Feature branch head: `d900165eb33a9de4100af15dbfd296b0f0d2ecca`.
- CI run `48002542275` completed successfully: 245 unit tests / 0 failures / 0 ignored; Android test Kotlin compilation, lint, Debug APK assembly, signature verification, and packaging passed.
- Current Debug artifact: `0.3.0-dev` / build 10 / `ai.bfb.azkar.debug`; SHA-256 `86120ed96e04f2675c2349ba172d13e6ade96b8d70e683cee9e76dff2288511a`.
- Per-prayer iqama configuration, Adhan playback focus replacement cleanup, and prayer accountability completion tracking are present on this branch.
- Important install blocker: the artifact is marked `ephemeral` because the stable Debug signing secret has not been added. Do not give this artifact to the user as an in-place update; the signer changes per CI run until the one-time secret setup is complete.
- Daily-plan rollover and layout concerns remain deferred until the user supplies the redesign requirements. PR #28 remains open and unmerged; physical-device acceptance remains outstanding.


## 2026-12-08 — Integrated prayer, Mushaf, and signing work (verification pending)

- Integration branch: `work/prayer-mushaf-download-center-integration`; it is based on the prayer experience workstream and includes the Mushaf Download Center implementation from the separate work branch.
- Daily Plan now supports selecting individual fard prayers and individual prayer subtasks: fard prayer, adhan response, dua after adhan, first jamaah, rawatib before/after, post-prayer adhkar, Qiyam, and Shaf/Witr. Prayer-managed completion is read from the date-specific prayer accountability record; Qiyam and Shaf/Witr use the saved night-prayer record. Repeated task selections are deduplicated.
- Prayer setup now supports saving multiple local locations and reusing/deleting them. Existing global Geocoder search, explicit current-location action, IANA timezone selector, and coordinate/time validation remain in place.
- Mushaf Download Center now loads a publisher-signed catalog, validates catalog metadata, connects package cards to WorkManager state/progress, supports cancel/resume when HTTP Range is available, enforces Wi-Fi-only by default, checks available storage, validates signed size/SHA-256 and package ID, and offers installed-package details/removal plus existing ZIP import.
- The primary installer is intentionally limited to `quran_text`. Tafsir, translations, Madinah page images, tajweed metadata, and recitations remain gated until separate stores/readers and exact redistributable licenses are verified.
- The release test APK workflow is manual-only and uses the existing `AZKAR_KEYSTORE_BASE64`, `AZKAR_KEYSTORE_PASSWORD`, `AZKAR_KEY_ALIAS`, and `AZKAR_KEY_PASSWORD` secrets. PR verification compiles/tests/lints without producing an APK. No replacement signing key is generated.
- Current verification state: code committed to this integration branch; no CI run has validated this combined tree yet; no APK has been built from it; no physical-device update test has been performed; no PR merge to main has occurred.
- Keep `VERSION=0.3.0-dev`, `BUILD_NUMBER=10`, and `applicationId=ai.bfb.azkar` unchanged.


## 2026-12-08 — Content source compliance checkpoint

- CI #1852 passed on PR #30 after fixing the Compose import and parser test byte/string handling. The run performed tests, compilation, and lint only; it did not build an APK.
- The Download Center standalone Quran-text route now accepts only the verified Tanzil source/license/riwaya and checks the embedded package manifest against signed catalog metadata.
- KFGQPC official vector-source software-use permission is verified; 604 rendered pages are not yet packaged or integrated.
- Quran Foundation resources must use authenticated Content Sync, not standalone ZIP redistribution. Backend credentials and a deployed relay are still required.
- No production signed catalog endpoint, no merged PR, and no APK from the combined branch.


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


## Adhkar Experience Redesign — 2026-12-08 (approved workstream)
- User-approved choices: soap-bubble affordance appears both inside the app and outside it as an explicitly enabled Android overlay; Adhkar drawer uses edge gesture plus a visible in-context control; hidden-adhkar management includes Show All, sequential Undo, and a durable chronological history.
- Work is isolated on branch feature/adhkar-experience-redesign-2026-12-08, created from the current main branch. No changes have been merged to main.
- Added docs/ADHKAR_EXPERIENCE_REDESIGN_MASTER_PROMPT.md, docs/ADHKAR_EXPERIENCE_REDESIGN_SPEC.md, and docs/ADHKAR_EXPERIENCE_ROADMAP.md.
- P0 repository audit: MainActivity.kt contains a root-level ModalNavigationDrawer whose content currently includes links to Prayer, Settings, Mushaf, Widget Studio, Content Management and other destinations. The toolbar menu button is in the shared content root. Drawer route gating and Adhkar-only presentation therefore require a deliberate navigation refactor, not a cosmetic width adjustment.
- Existing collection ordering is stored under adhkar_category_order; per-dhikr ordering is delegated to SharedPreferencesDhikrPersonalizationRepository. Reuse stable placement IDs and existing ordering APIs; do not duplicate ordering state.
- Existing completed-card hiding uses date-scoped hidden_completed_YYYY-MM-DD and dismissed_completed_YYYY-MM-DD preferences. The immediate completionUndoStack is Compose in-memory state and is not a durable audit log. Manual trash/hidden IDs use SharedPreferencesDhikrTrashRepository and must remain separate from reversible visibility actions.
- Existing source-derived repetition is already mapped in ContentPackage.toDisplayAdhkar via placement repetition.defaultCount/options; preserve this precedence and audit the remaining global 33 fallback rather than changing it blindly.
- Existing Quran-aware display logic is in DhikrTextPresentation.kt. Inspect stored markers and renderer behavior before changing wrappers.
- First coding slice authored on this branch: domain visibility operation model with HIDE/RESTORE/SHOW_ALL, timestamped undo markers and inverse commands; SharedPreferences JSON repository with schema version 1 and bounded history; JVM unit tests for reverse chronology, restore semantics, empty history, duplicate IDs and retention.
- IMPORTANT: visibility-history code is currently a foundation only. It is not yet wired into MainActivity hide/restore/show-all actions. The new tests are authored but have not been executed; no build, lint, APK, or device validation is claimed.
- Product version remains 0.3.0-dev / Build 10, Debug-only. No version, package ID, signing configuration, secrets, or main branch were changed.

- P1 follow-up implementation (branch head through c9cd000): visibility history now loads off the main thread, records HIDE and SHOW_ALL operations with exact prior hidden/dismissed channel snapshots, persists an audit history, exposes per-collection Show All, sequential Undo, and a chronological history dialog. The existing immediate completion Undo remains and is linked to its corresponding visibility operation where possible.
- Hidden completed/dismissed IDs are no longer cleared simply by switching groups or returning Home; explicit Show All or Undo now controls restoration. Manual Trash remains separate.
- P2 initial route safety: ModalNavigationDrawer edge gestures and the visible menu trigger are now enabled only when the current destination is the Adhkar browsing experience. A route change closes the drawer.
- Domain logic was separately compiled with the installed Kotlin compiler and a small smoke test passed (undo Show All restores exact channels, reverse chronology and stale snackbar guard). This was a local smoke test of the domain logic, NOT the Gradle/JUnit suite and NOT a full Android build.
- Current limitations: the drawer contents are still the old navigation-drawer presentation; hierarchical accordion redesign, drag-and-drop ordering, bubble, clock/color/opacity preferences, repetition/template audit remain unfinished. Gradle tests, lint, Compose compilation, CI and APK are not yet verified for this branch head.

- Drawer follow-up: narrowed the drawer sheet maximum width to 340dp and added expandable subgroup rows with nested dhikr entries. Selecting a nested dhikr switches to its subgroup and requests scrolling to that placement. The full drag-and-drop reorder interaction is still pending.
- Visibility history now stores the original date bucket (scopeKey) for the legacy date-scoped hidden/dismissed preferences. Undo of an older day's operation marks the history event reversed without applying it to today's visibility set. Overlapping legacy hidden/dismissed membership is normalized when recording a snapshot so a Show All action cannot crash.

- P2 follow-up: removed Prayer, Mushaf, Settings, Widget Studio and Content Management destinations from the Adhkar drawer; retained Adhkar-specific tools such as custom-group management, visibility history, trash and focus session. Drawer section rows now use Material semantic icons. Added long-press drag handles for category order and within-group dhikr order.
- Ordering safety fix: subgroup reorder now uses a subgroup-specific persistence key with fallback to the legacy category order. The personalization repository merges reordered IDs into their existing slots so hidden/unrelated placements are not discarded. Added JVM test source for this merge behavior.

- P3 UI follow-up: shared toolbar height increased to 56dp, Adhkar count subtitles enlarged to 12sp/medium weight, and the four-action menu trigger received a compact accent-tinted surface. Category/subgroup count labels were also enlarged for phone readability.
- P4 partial: added persisted app-level SYSTEM / 12-hour / 24-hour preference. It drives the Prayer dashboard, Home dashboard prayer-time labels, daily-plan scheduled-time labels, and prayer-time preview in Settings. The old per-prayer clock checkbox was removed from the Prayer setup UI; stored legacy preference remains for compatibility.
- P4 partial: glass, Home card, per-card and Home image-overlay opacity models, persisted values and sliders now support the complete 0–100% range. Text contrast remains computed separately. Added boundary-test source.
- P4 partial: added a visual HSV gradient color picker with a two-dimensional saturation/value field, rainbow hue strip, saturation/brightness sliders and a selected-color preview. Global accent/background, Home background/surface/accent/text/muted/overlay and per-card accent/surface controls now use the visual picker; HEX input is tucked under advanced controls. Picker persistence is debounced to avoid a write on every drag frame.
- Tests authored for clock mode selection and opacity boundaries. These tests have NOT been run via Gradle. No Android compile, lint, CI, APK or device validation is recorded for the current branch head.


## 2026-12-08 — Adhkar UX scope expansion and first code contract
- User approved the expanded final interaction specification: bubble tap expands, long-press glass-pop hides, drag moves, edge flick docks to dormant; bubble supports in-app/external visibility, OS-limited lock-screen attempt, full visual/schedule/haptics/sound settings and morning/evening/prayer triggers.
- User approved two-edge curtain gestures, independent curtain/hamburger visibility controls, drawer layout settings (list/compact/grid), dropdown hierarchy and drag/drop ordering.
- User approved drag/drop adhkar and group ordering, rename support for editable group/category display names, and hidden-item long-press Restore All plus two independent automatic restoration policies.
- Updated docs/ADHKAR_EXPERIENCE_REDESIGN_MASTER_PROMPT.md, docs/ADHKAR_EXPERIENCE_REDESIGN_SPEC.md, and docs/ADHKAR_EXPERIENCE_ROADMAP.md on the feature branch.
- Added domain/experience/AdhkarExperiencePreferences.kt: typed bubble preferences with bounds, bubble gesture state reducer, curtain preferences and pure hidden-restoration policy helper.
- Added domain/experience/AdhkarExperiencePreferencesTest.kt covering opacity bounds, tap/long-press/flick/dormant transitions, two-edge curtain settings and independent restore policies.
- IMPORTANT: this is a domain-contract increment only. New preferences are not yet wired into AppSettings/UI or a persistence repository; the new tests have not been executed. Existing UI still uses the earlier drawer affordance and has not yet received the new both-edge/settings behavior. Bubble visual/overlay/scheduling is not implemented. No Android build, lint, CI, APK or device validation is claimed.
- Continue on feature/adhkar-experience-redesign-2026-12-08; keep main untouched. Version 0.3.0-dev, BUILD_NUMBER 10, application ID ai.bfb.azkar; Debug only.


## 2026-12-08 — Persistence and Restore All implementation increment
- Added AdhkarExperiencePreferencesRepository contract and SharedPreferencesAdhkarExperiencePreferencesRepository. Bubble, curtain and restoration preferences are stored under a dedicated additive preference file; no existing app settings, counter, content or signing keys are changed. External overlay and trigger scheduling defaults remain opt-in.
- Added Android instrumentation test source for preference round-trip, safe defaults and malformed JSON preservation. It has not been executed.
- Wired long-press detection to the existing visibility Undo button. A normal tap still invokes the original one-step Undo. Long press records a global SHOW_ALL history operation and restores known hidden/dismissed placement IDs while preserving counters and Trash.
- Bubble reducer now supports explicit RESTORE from HIDDEN; normal TAP cannot revive a dismissed bubble.
- Validation remains pending: no Gradle tests, Android compile, lint, CI, APK or physical-device run for the latest head. Preference UI integration, two-edge drawer, drawer settings, auto-restore event wiring, rename aliases, and bubble renderer/overlay/scheduling remain open.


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


## 2026-12-08 — Drag-and-drop gap audit
- Re-inspected the exact feature-branch source. The adhkar drag handle currently performs repeated 48 px threshold swaps; this is not free-position drop ordering.
- Custom-group member and category tile ordering still rely on move-up/move-down actions. Full drag/drop across dhikr, subgroup, group/category and custom-group scopes remains a required implementation task.
- Added explicit acceptance scenarios to `docs/TEST_PLAN.md` and clarified the open work in `docs/ADHKAR_EXPERIENCE_ROADMAP.md`.
- No source implementation or build validation was performed in this audit batch. Current head still has no GitHub Actions run or commit status evidence.

## 2026-12-08 — Custom-group ordering implementation checkpoint
- Added long-press stable-ID drag/drop for members inside the custom-group editor. Reordering is staged in editor state and is saved only when the group is saved; cancelled drags do not write.
- Added long-press stable-ID drag/drop for the custom-group list in Settings, persisted through the existing custom-group repository reorder operation. Raise/lower menu actions remain as accessible alternatives.
- The separate batch-selection list still exposes step-based group ordering and is not yet upgraded to drag/drop.
- Source commits: 1bd9bc4 (members), b8cd5cb (groups). Roadmap entry added.
- Validation remains outstanding: no latest-head Gradle test, Android compile, lint, CI, Debug APK or device QA is confirmed. Do not treat source changes as build success.

## 2026-12-08 coordination and latest Adhkar work
- Cross-conversation ownership confirmed: this feature branch owns Adhkar experience changes; the project-owner conversation is keeping `MainActivity.kt` and Adhkar/curtain/bubble scope untouched. Quran widget work remains isolated in PR #38.
- Latest implementation adds saved subgroup-order parity in the side curtain and drag/drop reordering in the multi-group selection dialog's custom-group list.
- Latest branch head after source and roadmap updates: `caf85e5814c92760bc3f24fee487c76eb1c1dcce`.
- PR #31 remains open Draft and unmerged. No rebase, merge, cherry-pick or write to `main`.
- Validation is pending: no CI runs/statuses on the exact head; no confirmed Gradle compile/tests/lint, APK or device QA.


## 2026-12-08 — Reorder engine follow-up (supersedes earlier gap notes)

- Existing free-position drag/drop was re-confirmed in source for dhikr cards, root categories, browse subgroups, custom-group members, Settings custom groups and the batch-selection custom-group list. Do not reimplement these surfaces.
- Side-curtain subgroup rows have a reorder handle and use the same persisted subgroup order as browse, but still use threshold-based up/down movement rather than free-position drop.
- Updated the shared free-position gesture helper to anchor the drag using the actual touch offset within its 22dp handle, instead of always starting at the source row centre.
- Added small-step auto-scroll near the top and bottom viewport edges; target resolution is refreshed against visible stable IDs while scrolling.
- End/cancel semantics retained: only a valid changed target invokes the persistence callback; cancellation clears transient target state without saving.
- Source commits: `701a62b`, `eda6137`. Current PR head at this checkpoint: `eda6137b5c1b4e13a7e3bceba6df3517413578ca`.
- Remaining: insertion-line indicator (target-card border is still the current cue), pointer/scroll tests, Kotlin/Compose compilation, lint, exact-head CI, Debug APK and physical-device QA. None is claimed complete.
- No rebase, merge, cherry-pick or write to `main`; preserve package ID, VERSION, BUILD_NUMBER and signing configuration.


## 2026-12-08 — Drag insertion feedback update

- Added a visible horizontal insertion line at the top of the active target card, matching the current "insert before target" reorder semantics.
- Marker is wired into dhikr cards, browse root categories/subgroups, custom-group members, batch-selection custom groups and Settings custom groups; existing outline feedback remains.
- Commits: `36406bf`, `f852f5c`.
- Side-curtain category/subgroup ordering remains a separate gap: its content is hosted in a vertically scrolling Column, and handles still perform threshold-based up/down movement. Do not claim free-position drag/drop there yet.
- Exact-head compilation/tests/lint/CI/APK/device QA remain unverified.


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
- Artifact: `azkar-debug-apk-1911`, artifact ID `16221432493`, available until 2026-12-22 21:46 UTC. ZIP SHA-256: `64371bf24f677316dda4d04064c89dc914fbd3a6763a51a8b115eaa3b3f8e418`.
- Extracted APK filename: `Azkar_v0.3.0-dev_build10_debug.apk`; size 25,588,568 bytes. Independently calculated APK SHA-256: `5cb5b3a5ce199996165886008db2032a43e361284958188c273480c9d8db47dc`, matching the `SHA256SUMS.txt` entry inside the artifact ZIP.
- Quality reports artifact ID `16221941251`; Tanzil offline source package artifact ID `16217764820` (308,457 bytes). These are separate artifacts, not APK contents.
- No Release APK was generated, no release signing secrets were used, and VERSION/BUILD_NUMBER/application ID were not changed. No physical-device installation or interaction test is claimed.
- Next acceptance: install and test on Huawei MatePad 2023 and a current Android phone; verify update/install behavior, RTL, curtain/bubble gestures, reorder persistence, counters/Undo/history, notifications, Quran offline reading and prayer/Adhan behavior. If an existing Debug installation refuses to update, do not uninstall before backing up local data; signing continuity with older Debug builds has not been established.


## 2026-12-09 — External Android Dhikr Bubble handover (PR #50)

- Independent workstream: [PR #50](https://github.com/Mohammedazizhedia/Azkar/pull/50), branch `feature/outside-app-dhikr-bubble-2026-12-09`, Issue [#48](https://github.com/Mohammedazizhedia/Azkar/issues/48). Latest reviewed head: `0612f606b9e657183aa389bcc01119e1486f7bc2`; open Draft, not merged.
- Scope reported by the branch: Android `WindowManager` / `TYPE_APPLICATION_OVERLAY` service, overlay-permission gate, user-started `specialUse` foreground service and persistent notification, foreground/background visibility lifecycle, tap expand/collapse, long-press hide animation, drag/dock position persistence, and reuse of existing appearance/current-dhikr preferences.
- Exact-head workflow [#1994](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48232683722), run ID `48232683722`, matches PR #50 head and was **in progress** at this checkpoint. Environment setup, Quran publisher/signing tests and Tanzil package validation/upload had passed; the combined unit tests, Android test compilation, Kotlin compilation and lint step was still running. Do not mark CI passed until this exact-head run completes.
- Earlier workflow [#1992](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48232523174) passed but targets an older commit and is not evidence for the current head.
- PR [#47](https://github.com/Mohammedazizhedia/Azkar/pull/47) remains a separate open Draft branch (`fix/curtain-disabled-entrypoints-2026-12-09`). Its `MainActivity.kt` changes overlap lifecycle work in PR #50; integration must preserve both behaviors through a reviewed combined diff. PR #31 remains open and untouched.
- Ownership boundary for the bubble/curtain workstream: do not independently edit `MainActivity.kt`, `AndroidManifest.xml`, `AdhkarExperienceSettingsSection.kt`, `OutsideAppDhikrBubbleService.kt`, or `OutsideAppBubbleActivationPolicy.kt` while PR #50 is active. Coordinate any necessary shared-file change on the owning branch.
- Acceptance still required: physical Huawei MatePad 2023 and Android phone testing; grant/revoke overlay permission; notification Restore/Stop; foreground/background lifecycle; tap/long-press/drag/dock; teardown and OEM/battery behavior. No APK was built and no device acceptance is claimed.
- Android only. HarmonyOS requires a separate ArkUI implementation. Lock-screen visibility and boot auto-start are not promised. Review Android `specialUse` foreground-service/store policy before release.
- No merge, APK build, download, version/build change, package-ID change, or release action was performed for this handover. Preserve `0.3.0-dev` / build `10` and Debug-only policy.


## 2026-12-09 — Bubble + curtain coordinated implementation

- Isolated integration branch `integration/bubble-curtain-coordination-main-2026-12-09` is based on current `main` (`51a8fc703997eb6e8d99dbd8d717645255aac0e3`), retaining its latest project-state documentation.
- Ports the Android outside-app bubble implementation from PR #50 and combines both curtain entry-point guards from PR #47 in `MainActivity.kt`. Bubble lifecycle, permission reconciliation, and current-dhikr synchronization are retained; both hamburger entry points require `curtainPreferences.enabled && curtainPreferences.showHamburgerTrigger`.
- Original PR branches #47 and #50 are unchanged. CI and physical-device QA remain pending. No APK/Release, package ID, version/build number, or signing changes.

## 2026-12-09 — Bubble/curtain review follow-up

- Static review found and fixed a lifecycle-duration bug: the external bubble's duration had been counted while Azkar was foreground, potentially stopping the service before the user left the app. The timer now runs only during the background display window and is paused on foreground return.
- Notification Stop now persists the outside-app switch as disabled, preventing a later `onResume`/Compose sync from restarting it.
- External bubble now honors motion and haptic preferences.
- Removed misleading inactive settings controls for lock-screen visibility, scheduled triggers/quiet hours, and curtain reduced-motion. Persisted fields remain untouched for compatibility.
- Exact-head CI and Huawei MatePad 2023/Android phone QA are pending; no APK or Release was built.
- Additional fixes: the curtain now opens only from the enabled physical edge(s), not from arbitrary horizontal drags in the list; rotation/configuration changes no longer briefly show the external bubble; service sync re-reads persisted preferences to respect notification Stop even when UI state is stale.


## 2026-12-09 — Additional curtain gesture hardening

- Static review found that the previous `detectHorizontalDragGestures` recognizer began tracking horizontal drags across the whole content column, even though it only opened the drawer after checking the starting edge. This could compete with horizontal card gestures (including swipe-to-dismiss).
- Replaced it with an edge-filtered pointer sequence: require an unconsumed down event, accept only enabled physical edge starts, wait for horizontal touch slop, and open only after a completed drag in the configured direction. Middle-of-content gestures are left to child controls.
- Commit: `0705e9deedd5c37582ab8beaea38cd59b7f97ef5`. Pending exact-head CI and physical-device touch testing; no APK or merge.


## 2026-12-09 — Notification-to-settings state consistency

- Static review found that notification Stop correctly persisted `showOutsideApp=false`, but an already-composed settings section could retain its old local Compose snapshot and display the external-bubble switch as ON until the screen was recreated.
- Added a SharedPreferences change listener in `AdhkarExperienceSettingsSection` to reload bubble, curtain, and restoration preferences when the backing store changes; listener is removed on disposal.
- Commit: `597be291047acb6a66778f7719ebd23dbf558f81`. CI and physical-device validation pending; no APK/merge.


## 2026-12-09 — Notification Restore after process reclamation

- Static lifecycle review found that `ACTION_RESTORE` could recreate the service after Android reclaimed its process. In that case the old implementation skipped `startForegroundCompat()` in the action branch and the service's default `appForeground=true` suppressed rendering even though no Activity was active.
- Fixed by promoting the service before non-STOP command dispatch and defaulting a newly created service to background until an explicit Activity start intent says otherwise. Existing live-service foreground/background state remains controlled by lifecycle actions.
- Commits: `1084a3cff86507f5e4e62d449da4f88b25855c8d`, `8db9a2cc33ee50f1b2daf08c6b69c49e53a51e34`. CI/device QA pending.


## 2026-12-09 — Quranic ayah card formatting (PR #61)

- Created Draft PR [#61](https://github.com/Mohammedazizhedia/Azkar/pull/61) from `fix/quran-ayah-card-format-no-wrapper-braces-2026-12-09`.
- Corrected `DhikrTextPresentation.displayContent` so Quranic ayah text is not re-wrapped in outer curly braces.
- Corrected the parser to remove source-markup braces around the ayah body after basmala separation; this is important for V11 records 77 (Al-Falaq) and 78 (An-Nas), where the basmala precedes the braced ayah body.
- Added JVM regression tests for ordinary Quranic text, basmala-separated text, Al-Falaq, and An-Nas. Verse numbers and surah/ayah references remain intact.
- V11 source JSON remains unchanged. This is a presentation-only patch; no content verification is implied.
- Exact-head CI has not yet been observed; no APK or device QA is claimed. Keep PR Draft pending CI and visual QA.


## 2026-12-09 — Quran ayah card presentation guard refinement (PR #61)

- Confirmed the adhkar card UI in `MainActivity.kt` renders `textPresentation.displayContent` from `presentDhikrText`.
- Tightened post-basmala brace removal: strip the markup pair only when an explicit Quranic reference is present, preserving literal braces in text without such a reference.
- Added a regression test for the no-reference case. V11 source JSON remains untouched.
- Latest branch head: pending exact-head GitHub Actions verification; no local Gradle test/build, APK, device QA, or merge is claimed.


## 2026-12-09 — اعتماد مصدر نص حفص العثماني وحجم الحزمة

- اعتماد Tanzil Uthmani v1.1 مصدراً لمتن القرآن في طبقة النص، مع الحفاظ الحرفي على النص وإشعار الترخيص والرابط.
- حزمة CI المولدة في Workflow #1911 / commit `cfc9190e9888a66cab53148533dc20601d67f273`: artifact `azkar-quran-offline-package-tanzil-v1.1`، حجمه 308,457 bytes (نحو 301 KiB / 0.29 MiB)؛ هذا حجم artifact الخارجي وليس قياس APK أو الحجم النهائي بعد التثبيت. ينتهي في 2026-12-22 21:37 UTC.
- تنزيلها من Actions run: https://github.com/Mohammedazizhedia/Azkar/actions/runs/48167204272 ثم تنزيل artifact وفكّه للحصول على `tanzil-hafs-uthmani-v1_1.zip`.
- منشئ الحزمة يعيد جلب XML من Tanzil عبر POST مضبوط؛ بيانات الصفحات منفصلة ومثبتة من metadata v1.0 (77,234 bytes، SHA-256 موثق).
- تحذير: المقارنة المسجلة وجدت 56/6,236 اختلافاً في تعيين الآيات للصفحات و25/604 اختلافاً في بدايات الصفحات مقابل مرجع KFGQPC المشتق؛ اعتماد النص لا يعني اعتماد مطابقة الصفحات. تظل المطابقة الرسمية للصفحات بوابة مفتوحة.
- لم يُنشر catalog دائم، ولم يتغير default catalog URL، ولم يُبنَ APK أو تتغير VERSION/BUILD_NUMBER/package ID أو أسرار توقيع التطبيق. النشر الدائم ينتظر سر Ed25519 المنفصل المطابق للمفتاح العام وموافقة النشر.
- التقرير التفصيلي: `docs/quran/TANZIL_HAFS_TEXT_ADOPTION_2026-12-09.md`.

## V11 encyclopedia import — coordinator update (2026-12-09)

- PR [#55](https://github.com/Mohammedazizhedia/Azkar/pull/55) is the active V11 importer/store workstream. Its branch has been synchronized with current main using a merge commit; shared state/roadmap/changelog files were retained from main and updated additively.
- Final source-import baseline: **288 canonical adhkar / 347 placements / 25 sections / 0 unclassified placements**. One separate supplemental test record yields 289/348. V11 source IDs 69 and 196 are duplicate Surah Al-Mulk records and ID 260 is technical; all three remain untouched in the source JSON but are excluded from adhkar cards. Al-Mulk belongs to the independent Quran/Mushaf source.
- master_items.groups is authoritative; by_sheet adds optional subgroup headings only for unique exact matches. IDs 221/224 remain at the proposed Quran-dua section root without guessed subgroup assignments. Proposed labels, blank virtues (262/263), distinct pairs (91/200 and 120/246), and original repetition wording are preserved.
- First authoritative-source migration is now non-destructive: it preserves an existing current package and every staged/approved package, stages the source as an immutable revision, and selects a collision-free revision when the source batch ID already exists. It sets the authoritative package current only when no current package exists. Android instrumentation regressions cover these cases.
- Al-Mulk fingerprint normalization accepts legacy braces and canonical Quranic ornaments so the unified-bracket V11 source update does not break duplicate routing.
- CI run #48273577325 is running on the synchronized PR merge ref; signing-secret verification passed. JVM/Android test compilation/lint and Quran package validation remain pending at this checkpoint. No APK or device SAF acceptance is claimed. Keep V11 DRAFT pending independent religious/editorial review.


## V11 Quran formatting coverage — 2026-12-09

- Unified Quranic wrapper work from PR #64 has been integrated into the active V11 work branch together with the importer safety fix.
- Source scan: 120 standalone Quranic records plus 24 embedded Quranic quotations in composite IDs 190, 240, 252, 261, 262 and 263; **144 canonical wrapper pairs across 126 source records**.
- Only outer delimiter characters changed. All 291 master rows remain, and all non-text fields were compared and found identical. Final source blob SHA: `2d83b10d6f82bab92ed3ace96bf4e5f6e5d9a3ce`.
- Regression coverage checks no referenced Quran passage retains the legacy curly wrapper and verifies the canonical wrapper count. Exact-head CI for the combined V11/import/formatting change is required before merge; no APK or device acceptance is claimed.


## PR #55 final review checkpoint — 2026-12-09

- Final parser review found and fixed a case where an ordinary adhkar wrapped entirely in literal `{ }` could be misclassified as Quranic. Legacy curly wrappers now require a parsed surah/ayah reference; explicit Quran ornaments remain canonical. Regression tests cover whole-string literal braces and external references.
- The V11 import baseline is fixed at 288 records / 347 placements / 25 sections / 0 unclassified. Older provisional counts are superseded; 289/348 is only a supplemental test-fixture count.
- The Android workflow now exposes only a manual Debug APK option; no Release APK job or dispatch input remains.
- Latest PR #55 head: `de1a9f0734fea6b9650f3c82da828a70424ce00e`. Exact-head Actions run #48276518066 must be checked after the documentation-only head update; the prior exact head was still pending. The V11 package remains DRAFT pending religious review and physical SAF acceptance.
- Signing continuity remains blocked: current user keystore fingerprint `57fd77f3...` differs from inspected Build 10 certificate `baf36530...`. No APK is released until update compatibility is resolved safely.


## V11 by_sheet exact-match preservation — 2026-12-09

- Propagated the canonical Quran wrapper changes from master_items into all 638 by_sheet item projections using exact old-body → normalized-body mapping.
- Verified 638/638 projection rows match a master_items body; 0 unmatched, 0 legacy curly wrappers, 313 canonical Quran wrapper pairs across repeated projections.
- No projection membership/order or non-text fields changed. Final source blob SHA: `2d83b10d6f82bab92ed3ace96bf4e5f6e5d9a3ce`.


## PR #55 — V11 Quran routing and safe content refresh merged (2026-12-09 10:34 UTC)

- PR [#55](https://github.com/Mohammedazizhedia/Azkar/pull/55) was marked ready for review and merged into `main` at **10:34:40 UTC**.
- Merge commit: `b78834b51d60119af6f93d7488744f086f8abed9`.
- PR head merged: `98385b58255fadfa5308eb4275b7df2d2f7dc7a0`; base: `main`.
- Scope: 44 changed files / 121 commits, including V11 importer and content-store preservation, Quran text-wrapper normalization and sheet projections, bubble/shared settings/manifest paths, prayer automation, and shared project documentation. These paths were merged together at the user's explicit direction.
- Exact-head GitHub Actions run [#48278133672](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48278133672) passed the main verification job (Gradle unit tests, Android test-source compilation, Kotlin compilation, lint analysis, Quran catalog/package tests, and offline Tanzil package validation). One nullable JSONArray Kotlin warning was logged and did not fail the run. The PR event skipped APK assembly; this run produced no APK.
- V11 importer baseline in source tests: **288 adhkar records / 347 placements / 25 sections / 0 unclassified placements**. Duplicate Surah Al-Mulk copies (source IDs 69 and 196) are excluded from adhkar import and reserved for Quran/Mushaf routing; technical properties row 260 is excluded.
- Quran normalization: canonical ornaments `﴿ ... ﴾`; 144 Quran wrapper pairs across 126 master records; all 638 `by_sheet` item projections match master bodies; no legacy curly wrappers remain in the checked source projections. This is formatting/routing validation, not religious authentication.
- Import-store migration is designed to preserve existing current, staged and approved user packages and create immutable revisions; physical-device import/preservation acceptance remains outstanding.
- Signing blocker remains: configured certificate fingerprint prefix `57fd77f3...` differs from inspected Build 10 certificate prefix `baf36530...`. Do not change the user's existing signing secrets or bypass the compatibility guard. No APK was built by PR CI and no install-over-existing-app has been verified.
- Post-merge CI inspection: PR-head verification passed in run #48278133672. The merge commit and both follow-up documentation commits each received push workflow runs #48282560854, #48282655055 and #48282663951, but all jobs were skipped because the workflow only runs verification on push commits whose message contains `[build]`; the build job is manual-dispatch-only. A deliberate main-branch verification run is still needed; no post-merge test pass is claimed.
- Resolve signing mismatch only with a verified, user-approved key recovery/migration path; perform SAF import and data-preservation acceptance on Huawei MatePad 2023 and Samsung S25 Ultra; complete independent source-by-source Quran/hadith/virtue review before promoting content from DRAFT. Version/build/package identity remain unchanged; Debug only; no Release build.


## Post-merge CI trigger analysis — 2026-12-09

- Inspected `.github/workflows/build-android.yml`: on `push` to `main`, the verification job runs only when the head commit message contains `[build]`; the Debug APK job runs only for `workflow_dispatch` with `build_debug_apk=true`.
- Push runs #48282560854 (merge commit), #48282655055 (PROJECT_STATE update), and #48282663951 (ROADMAP update) completed with `skipped` jobs. This is workflow gating, not a test failure and not a successful post-merge verification.
- Exact PR-head run #48278133672 remains the successful code verification evidence. A post-merge main verification is still outstanding. Do not trigger APK assembly until the Build 10 signing certificate mismatch is resolved.


## Post-merge main verification passed — 2026-12-09 10:43 UTC

- Main-branch workflow run [#48283109163](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48283109163) completed successfully against commit `9c54fb5071002107ad07a8550ed008ef30ae64a0`.
- Passed: Quran catalog builder/Ed25519 tests, Tanzil offline package build/validation, Gradle unit tests, Android test-source compilation, Debug/Release Kotlin compilation and Debug/Release lint. No APK was assembled; the Debug APK job was skipped by design.
- Artifacts: validated Tanzil package ID `16273222928`; quality reports ID `16272503197` (both expire 2026-12-23 UTC).
- Non-blocking warnings remain: deprecated Android/Compose APIs (including notification/location/display APIs and directional icons), three unchecked generic casts in `SharedPreferencesAdhkarExperiencePreferencesRepository.kt`, one nullable JSONArray access in `AzkarEncyclopediaAssetImportTest.kt`, and GitHub Actions Node 20/setup-java deprecation notices. No build failure resulted. These should be handled in focused follow-up cleanup, not mixed into this merge.
- Signing remains blocked: canonical configured Debug cert `57fd77f3...` differs from inspected installed Build 10 cert `baf36530...`. Do not change secrets, bypass the install-compatibility guard, or build an update APK until verified key continuity is restored.
- Physical-device SAF import/preservation and UI acceptance remain outstanding; content remains DRAFT pending independent religious review.


## Debug signing continuity — clean-install baseline approved (2026-12-09 10:55 UTC)

- User explicitly approved that the next Debug installation may be a clean install after uninstalling the currently installed Build 10; local app data may be lost unless backed up first.
- The existing GitHub signing secrets remain unchanged. The canonical Debug certificate SHA-256 is pinned to `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c` in `docs/DEBUG_SIGNING_CERT_SHA256`.
- Updated `docs/INSTALLED_DEBUG_CERT_SHA256` to the same fingerprint as the approved clean-install baseline. This aligns the existing workflow compatibility guard with the user's explicit clean-install approval; it does not replace or regenerate the signing key.
- Future Debug APKs must continue to verify against this exact certificate fingerprint. Never rotate the four existing signing secrets or update the pin without explicit user approval. No APK has yet been built or delivered from this new baseline.
- Next: manually dispatch `.github/workflows/build-android.yml` with `build_debug_apk=true`; require successful signing verification and inspect the APK certificate before sharing. Debug only; no Release APK.


## Quran.ws Android integration — first code slice (2026-12-09)

- A separate feature branch now adds the published Quran.ws Hafs text library and QVP Android renderer dependencies, a read-only Hafs source adapter, a Compose host for verified QVP page bytes, and boundary tests.
- This is not yet wired into the existing Quran reader: the signed `madinah_pages` package store/installer and immutable QVP data manifest pin are still required.
- Existing Tanzil text source, package identity, version/build number, signing keys and Release configuration are unchanged.
- Exact-head CI and device acceptance are pending. No APK, installed page bundle, production catalog entry, or merge is claimed.
- Full source/licence/version caveats and gates: `docs/quran/QURAN_WS_INTEGRATION.md`.


## Quran.ws QVP page-store and upstream CI gate (2026-12-09)

- Added a read-only `QuranWsPageStore` for installed QVP1 pages. It checks 1–604 bounds, QVP1 magic/version, and the embedded page number before handing bytes to the renderer. It is not an installer and does not replace signed-package validation.
- Added tests for page-store bounds/header checks and all 604 Quran.ws Hafs text pages plus total surah ayah count.
- Added a CI verifier for the pinned Quran.ws `data-v0.7.0` archive: outer size/SHA-256, safe tar inventory, VERSION.json per-file digests, 604 page headers, sidecars, atlas and surah-name coverage.
- The exact final branch head still requires a fresh workflow run. No APK, page archive install, signed `madinah_pages` installer, reader-route switch or device acceptance is claimed.


## Quran.ws Mushaf foundation — 2026-12-09

- PR [#67](https://github.com/Mohammedazizhedia/Azkar/pull/67) was squash-merged into `main` as `3ee1dd2fceeaa6e3980c4687937709ba1ae5e172`.
- Exact-head CI [#48318643211](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48318643211) completed successfully: Kotlin/unit tests, Android test-source compilation, lint, and pinned Quran.ws page-package validation passed. The APK job was skipped; no APK was produced.
- Integrated Quran.ws Hafs text adapter, pinned QVP Android renderer AAR, Compose page surface, and guarded installed-page store. This is a foundation, not a finished reader or an installed page package.
- CI validated the pinned 604-page upstream archive on its runner. The app still has no signed `madinah_pages` catalog entry, dedicated download worker/UI, or reader routing.
- PR #68 was closed as superseded after the stacked comparison became polluted by the merged foundation. A clean-base installer PR [#69](https://github.com/Mohammedazizhedia/Azkar/pull/69) now contains only the six-file installer delta. Its exact-head verification is pending.
- PR #69 also fixes the installer compile errors found by the failed #68 run: the missing `verifyPageInventory` closing brace and the QVP header-size constant. Header validation now requires the full 64-byte header expected by `QuranWsPageStore`.
- Open gates: exact-head installer CI; run the word-sidecar verifier against all 604 real release sidecars; publish a signed `madinah_pages` catalog entry and dedicated downloader; integrate page rendering/navigation; visual/device acceptance. No APK or device acceptance is claimed.
- Product version remains `0.3.0-dev`, build 10; Debug only. Package ID and signing certificate remain unchanged.


## Quran.ws Madinah installer merged and verified — 2026-12-09 14:50 UTC

- PR [#69](https://github.com/Mohammedazizhedia/Azkar/pull/69) was squash-merged to `main` as `3f6eed072a3b8d550313da894328013fe778315b` (source head `bc3fa571de145bbbfb5f2bf51eb02fe0d01fd742`).
- Exact-head CI [#48324057139](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48324057139) passed: pinned Quran.ws archive verification, Gradle unit tests, Debug/Release Kotlin compilation, Android test-source compilation, and Debug/Release lint. Stable Debug signing-certificate verification also passed.
- Downloaded the CI quality-report artifact and inspected the HTML test reports: `reconcilesAll604RealReleaseWordSidecarsAgainstHafsPageIdentitiesWhenCiArchiveIsAvailable` **passed** against the actual pinned release archive; all 604 sidecars reconciled with the quran-text Hafs page word identities. Installer synthetic success and publisher-digest rejection tests also passed.
- The secure TAR.GZ installer is now on main. It validates pinned outer size/SHA-256, safe TAR members, exact VERSION.json inventory and internal hashes, 604 QVP page files/sidecars, 114 surah-name assets, required assets, and 64-byte QVP1 headers before staged activation with rollback.
- Still not complete: signed `madinah_pages` catalog publication, dedicated HTTPS-restricted TAR.GZ download worker/UI, connecting installer to the worker, reader routing/navigation/bookmark integration, and visual/device acceptance. The existing `quran_text` ZIP path remains separate and must not be loosened for TAR.GZ.
- No APK was produced in this PR CI; APK job was skipped. No physical-device test is claimed. Version/build remain `0.3.0-dev` / 10, package identity and stable Debug signing certificate remain unchanged; Debug only.


## 2026-12-10 — Dedicated Quran catalog signing key merged; publication pending

- PR [#85](https://github.com/Mohammedazizhedia/Azkar/pull/85) was squash-merged to main as `1ce87f93673277fe87e2071290544249231dff1c`; main HEAD verified at that commit.
- Exact-head Actions run [#2329](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48431109062) succeeded. Stable Debug certificate check, Kotlin/unit tests, Android test-source compilation, lint, Ed25519 catalog tests, pinned Quran.ws archive verification and Tanzil package validation passed. APK job was skipped; no APK was built.
- Android now pins the newly provisioned dedicated Ed25519 catalog public key. Matching secret was added by the user as `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64`; its private value was not read or exposed.
- Publisher workflow `.github/workflows/publish-quran-catalog.yml` is manual-only and requires `main` plus `publish_catalog=true`. The available GitHub connection has no workflow-dispatch action, so this session could not start it.
- Verified after merge: branch `quran-content` is still absent; both raw `catalog.json` and `catalog.json.sig` URLs return 404. **Catalog is not published.**
- Next action: open Actions → “Publish signed Quran content catalog (no APK)” → Run workflow on `main` with `publish_catalog=true`; then verify branch, catalog, signature and stable raw URL. No APK/version/build/package/signing changes were made.


## Verified checkpoint — Download Center app-side review (2026-12-10)

- Published catalog checksum and Ed25519 detached signature independently verified against the Android-pinned public key.
- Static review confirms separate authenticated download/install paths for Tanzil `quran_text` ZIP and Quran.ws `madinah_pages` TAR.GZ, with the reader refreshing page-package state when the Download Center closes.
- Exact code CI passed on PR #83 run #48423136455 and PR #85 run #48431109062; APK jobs were skipped. Current main HEAD `4d27a89e5ef9c878367212a221f2d588e8aafa49` is documentation-only; push run #48438903676 was skipped by workflow gating.
- Remaining review gaps: Installed tab omits the separately installed Madinah page package; no unit tests currently exercise either download worker's HTTP lifecycle/resume/error paths. No APK, runtime, or device acceptance is claimed. Debug smoke-test build can be triggered from Actions with `build_debug_apk=true` when ready; Release remains unauthorized.
- Detailed findings: `docs/quran/DOWNLOAD_CENTER_IMPLEMENTATION_STATUS.md`.

 
## Bubble consolidation branch — 2026-12-10
- Integration branch: `integration/bubble-consolidation-2026-12-10`, created directly from current main SHA `f4f6138cda5ba8c3b36c31767f7cc5a32da88157`.
- Consolidated the five Android source files from PR #84 and PR #86:
  - `ChainOfBubblesOverlay.kt`
  - `AdhkarExperienceSettingsSection.kt`
  - `OutsideAppDhikrBubbleService.kt`
  - `data/experience/SharedPreferencesAdhkarExperiencePreferencesRepository.kt`
  - `domain/experience/AdhkarExperiencePreferences.kt`
- Current-main changes were preserved, including the updated Quran catalog public key in `androidApp/build.gradle.kts`; that file was not copied from either older PR branch.
- The integration branch has not yet passed exact-head CI or produced a Debug APK. No physical-device verification is complete. PR #84 and #86 remain open until the consolidated branch is validated and merged.
- No changes were made to counters, dhikr content, IDs, scheduling semantics, package identity, version/build numbers, or signing configuration.


## Side curtain continuation — PR #88 synchronized with bubble merge (2026-12-10)
- PR #88 branch `fix/curtain-cards-icons-reorder-current-mainline-2026-12-10` is being synchronized against main after PR #87 merged as `176f9aa27385d75888a993577953ac816ef91b97`.
- The original #88 branch had stale copies of the four shared bubble preference/settings/test files. Those copies reverted the 45-second default, 15–180-second range, Lavender selector and related regression tests. They are being reconciled without dropping #88's curtain defaults (72% width / 18dp icons) or `CurtainOrder.moveBefore`.
- Curtain implementation remains in MainActivity: semantic card/icon rendering, scoped reorder operations, stable target matching, and controlled edge auto-scroll (8px per 16ms tick). Exact-head CI must be rerun after synchronization.
- PR #88 remains Draft/open and is not approved for merge. No APK/build or physical-device acceptance is claimed. No changes to package ID, version/build, signing, counters, Quran or prayer semantics.


## Daily Plan / prayer integration from PR #80 — selective mainline port (2026-12-10)

- Integration branch: `integration/daily-plan-mainline-2026-12-10`, created from main after PR #88 merge and synchronized with the latest main documentation checkpoint.
- Selectively ported the Daily Plan and prayer code/tests from PR #80 onto current main. PR #80 itself remains open and unchanged.
- Included grouped V11 Morning/Evening/Sleep routines, future-date seeding, schedule offsets, canonical Dhikr membership/progress, copy-to-tomorrow handling, session-local hide/undo, missed-task ordering, closure snapshots, and target-change completion synchronization.
- Included deferred Daily Plan reminder recovery (12-hour freshness window), deferred post-prayer follow-up recovery (6-hour window), stale-state checks, prayer-outcome suppression, detailed missed-prayer history, and collapsible prayer branches.
- Completed the Daily Plan prayer-task route so the selected prayer name is passed into PrayerDashboardScreen and the matching branch opens expanded. Quran task routing was compared with current main and preserved unchanged.
- Three MainActivity patch hunks that overlapped the already-merged PR #88 curtain UI were intentionally not copied; current-main curtain implementation remains authoritative.
- Corrected two invalid test fixtures from PR #80: their synthetic `now` values were smaller than the 12-hour/6-hour subtraction, producing negative timestamps rejected by the production predicate. Tests now use a positive epoch large enough to exercise the exact boundary.
- Exact-head CI for this integration branch is still required. No APK was built, no device acceptance is claimed, and no package ID/version/build/signing changes were made.
- Mushaf remains as-is; the existing Quran task-to-reader route and offline package requirement are preserved. No Quran publisher/workflow files were copied from PR #80 because the relevant Quran integration is already on main.


## Daily Plan / Prayer integration — selective PR #80 port (2026-12-10)

- Integration branch: `integration/daily-plan-mainline-2026-12-10`, based on current main after PR #88 and synchronized with the latest main documentation checkpoint.
- Selectively ported Daily Plan reminder replay/closure behavior, grouped routines/progress, session visibility/undo, prayer follow-up/accountability behavior, and regression tests from PR #80. The original PR #80 branch remains untouched and unmerged.
- Prayer task routing now passes the selected prayer name from the task to the accountability panel, which expands that prayer's row. General accountability entry remains an overview.
- Two reminder replay test fixtures now use a positive synthetic timestamp large enough to cover their 12-hour/6-hour look-back windows; production time validation was not relaxed.
- Quran reader routing is preserved from main; no Mushaf redesign or PR #80 Quran publisher/workflow transplant.
- **Status: integration branch only; exact-head CI and review pending. No merge, APK build, Release build, or device acceptance is claimed.**

## Verified checkpoint — V1 content and user-data contract audit (2026-12-11)

- Added `docs/rebuild/CONTENT_V1_CONTRACT_AUDIT_2026-12-11.md` after inspecting exact baseline blobs for V1 models, JSON codec, runtime validator, V1 JSON Schema, encyclopedia JSON importer, XLSX importer, selected-record exporter, custom-group persistence, and Dhikr personalization.
- V1 package invariants: unique canonical Dhikr IDs, unique placement IDs, valid placement-to-Dhikr references, strict object-field validation, and count-policy validation. V1 taxonomy remains duplicated inline on placements and lacks a package-wide canonical group graph consistency check.
- User groups remain separate from source content: SharedPreferences file `azkar_custom_groups`, key `custom_dhikr_groups_v1`; personalization file `azkar_dhikr_personalization` with `edit_<id>` and `order_<scope>` keys. These are protected legacy inputs; no destructive migration is approved.
- Current `DhikrExporter` JSON path serializes selected records by converting them through CSV import into a new draft package. It is not a full-fidelity backup of the source package; define a separate package backup/restore contract.
- V1 model/codec/schema/validator should remain available unchanged as a compatibility surface; implement V2 through explicit version dispatch and parity tests.
- Evidence boundary: static source inspection only. No tests, schema semantic validation, build, CI, APK, device test, or application source migration occurred.
- Next: inspect importer/exporter call sites and actual persisted preference usage; construct real V1 golden fixtures and V2 positive/negative fixtures; then complete architecture/data contract review.



## Clean rebuild — executable migration update (2026-12-11)

- Active branch: `rebuild/clean-application-2026-12-11`; immutable baseline remains `main@189c471dcf6932bc8c57a896dddc6657093b8651`.
- Latest branch/PR #124 head: `ca1e76d7700e97007a31618d0b5dda5c0f3d8666`; PR remains Draft and targets `main`. The original `main` branch remains unchanged.
- Extracted the V1 content domain, Daily Plan engine, user-owned custom-group model, Quran package/Wird domain, app settings contracts, and prayer/calculation/date domain into Kotlin/JVM `:core-domain`.
- Latest verified tree count in `:core-domain`: 15 production Kotlin files and 15 Kotlin test files. These are file counts, not feature-completion or quality percentages.
- Prayer migration commits: `4310b781d65226ef489c15168a5fed45bf048f2b`, `685b152e2d83f88f4f09c0c5a0b0d3e2f3a5974a`, and `ca1e76d7700e97007a31618d0b5dda5c0f3d8666`.
- Exact-head Actions run `48836356202` was pending at this checkpoint; earlier runs on superseded heads were cancelled or still running. No passing result is claimed for the current head.
- No APK was produced. No Release output, merge, device acceptance, archive deletion, user-data migration, package ID, version/build, or signing change is claimed.
- Next: verify exact-head CI, resolve any compile/test/lint failures, then continue with dependency-safe pure domain slices and architecture-boundary review.


## Clean rebuild — latest executable migration checkpoint (2026-12-11)

- Active branch and Draft PR #124 head: `91e37c7322882aadcb348f249dc92e9753a50f92` at the time of this checkpoint.
- Immutable baseline and unchanged `main`: `189c471dcf6932bc8c57a896dddc6657093b8651`.
- `:core-domain` now contains 18 production Kotlin files and 18 Kotlin test files, including content, Daily Plan, user-group, Quran, settings, prayer, calculation, date, saved-location and widget contracts.
- Latest migration commits include prayer/domain extractions `4310b781`, `685b152e`, `ca1e76d7`, saved-location extraction `821f6c82`, and widget contracts `91e37c73`.
- Exact-head CI run `48836749001` was pending at checkpoint. Earlier runs on superseded commits were cancelled; run `48835375283` on `1d36c7a` remained in progress and is not evidence for the current head.
- No APK, Release artifact, merge, device acceptance, archive deletion, preference migration, user-data mutation, app ID/version/build/signing change is claimed.
- PR #124 description and rebuild ledger/roadmap/tracker are synchronized with this migration scope.


## Clean rebuild — latest domain extraction checkpoint (2026-12-11)

- Latest source head: `3b49ae5fa3ece03eea0f09b049e5b2900e59371b` (documentation sync follows as a separate commit).
- Added counter progress/repetition rules, counter analytics, Islamic calendar engine, focus session state/summary, smart suggestions and reversible visibility history to `:core-domain` with tests.
- Added bubble preferences/reducer, selector and activation policy with tests; Android overlay controller/window/service remain app-layer responsibilities.
- Added pure content import format detection, integrity report, package diff/merger and strict UTF-8 decoding to `:core-domain`. Importer adapters and V11 asset integration tests remain in Android app tests by design.
- Module inventory after source moves: 32 production Kotlin files + 32 Kotlin test files.
- Latest exact-head CI is expected to rerun on every new commit; cancelled/superseded runs do not validate this tree. No passing CI/build is claimed.
- No APK/Release artifact, merge, device acceptance, archive deletion, data migration, app ID/version/build/signing change is claimed.


## Prayer dashboard integration verified — 2026-12-11

- Integrated the latest reviewed prayer dashboard chain (#99 → #110 → #111 → #112) into the clean rebuild; branch head at integration: `9f138d38dd8833725ad833798fcc8557f6f99b03`.
- Dashboard countdown remains independently refreshed every second; parent dashboard refresh aligns to 15-second boundaries, with midnight/date mismatch protection.
- Extracted `PrayerTimesResolver.kt` and `PrayerExpandableHeader.kt`; added `PrayerDashboardRefreshPolicyTest`.
- Retained the nullable-coordinate smart-cast fix required by the new module boundary. No prayer settings repository, preference keys, calculation method, persisted settings, app identity, version, or signing data were intentionally changed.
- Exact-head Actions run [48841446040](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48841446040) completed successfully: Kotlin/tests/lint/Quran-source validation job passed; stable Debug-keystore verification passed; Debug APK job was skipped. No APK was produced.
- Draft PR #124 remains open; original main is unchanged. Source/CI acceptance only; device-level prayer behavior and full feature acceptance remain pending.


## Quran ayah contracts — selective domain migration (2026-12-11)
- Moved `QuranAyahReflection.kt` and `QuranWordMeaning.kt` with their existing JVM unit tests into `:core-domain`.
- Both production/test pairs were SHA-identical to immutable `main@189c471dcf6932bc8c57a896dddc6657093b8651` before transfer; package names and APIs remain unchanged.
- Kept `SharedPreferencesQuranAyahReflectionRepository`, Android reader/rendering, and persistence untouched in `:androidApp`.
- No Quran text, translation, license metadata, bookmarks, reflections, settings, or user data were changed.
- Exact-head CI is required before accepting the migration; no APK or Release artifact is produced.

**Current module inventory:** 35 production Kotlin files + 34 Kotlin test files in `:core-domain` after the prepared Quran ayah-contract transfer. Exact-head CI for this latest batch is pending; previous successful CI validates only its own source SHA. Main remains unchanged and PR #124 remains Draft.


## Quran offline package model and validation tests (2026-12-11)
- Moved `QuranOfflinePackage.kt` and its existing `QuranOfflinePackageTest.kt` into `:core-domain` without content changes; both source files were SHA-identical to immutable `main` before transfer.
- The package contract now sits beside the already-migrated Quran package manifest/ayah models and Quran word-meaning/share contracts. It validates full 114-surah/6,236-ayah distribution, all 604 Madinah pages, 30 Juz, 240 Hizb quarters, exact word offsets, Tajweed ranges and licensed translation coverage.
- Android Quran package installation/storage, readers, renderers and persisted user settings remain in `:androidApp`; no installed Quran data or user state was modified.
- Exact-head CI for this additional migration is pending; no APK or Release artifact is produced.

**Prepared module inventory:** 36 production Kotlin files + 35 Kotlin test files in `:core-domain` after this chained source move. This is a file count, not a feature-completion percentage.


## Azkar count rules and Hijri occasion domain migration (2026-12-11)

| Source group | Origin | Technical/integration review | Disposition | Evidence |
|---|---|---|---|---|
| Ijtihadi count rule engine + 13 unit tests | PR #103 head 810cdc0c17d3d1bbddc9a94e7254c6b64accde97 | Pure Kotlin/JVM; placement override > most-specific matching rule > explicit legacy source-file ijtihadi count > source count; rules match immutable source count; disabled rules ignored; conflicting equal-scope rules rejected. | MIGRATED to core-domain; app persistence/UI remain Android-owned. | Exact-head CI pending. |
| Hijri occasion matcher/resolver + tests | PR #103 head 810cdc0c17d3d1bbddc9a94e7254c6b64accde97 | Pure Kotlin/JVM; explicit structured triggers only; uses existing IslamicCalendarEngine and content trigger contracts; bounded 1..366 day window and -2..+2 offset. | MIGRATED to core-domain; Android occasion screen and preferences remain app-owned. | Exact-head CI pending. |

Current prepared core-domain inventory: 39 production Kotlin files + 38 Kotlin test files. This is a file count, not a feature-completion percentage. No user data, persistence keys, app identity, version, signing configuration, or APK outputs were changed.


## Hijri trigger dependency repair (2026-12-11)
- CI `48854930233` failed during Kotlin compilation because the occasion matcher could not resolve `HijriOccasionTrigger` and its enum.
- Migrated the source-backed trigger contract into `:core-domain` on the staging branch; exact-head CI is still required before acceptance.
- Prepared core-domain inventory: 40 production Kotlin files + 38 Kotlin test files. This count is not a whole-project migration percentage.
- No APK was produced, no merge occurred, and `main` remains unchanged.


## Verified exact-head CI — 2026-12-11

- Commit e60e4602645d7646543b468fca13f2a69c94ae8c passed workflow run [48858276681](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48858276681).
- Passed: Quran catalog builder/Ed25519 tests, Quran.ws Hafs QVP pinned-release verification, Tanzil offline source package validation, Android unit tests, Android test Kotlin compilation, Debug/Release Kotlin compilation, and Debug/Release Lint.
- Stable user-provided Debug signing certificate verification passed.
- Debug APK job was explicitly skipped; no APK/Release was generated. CI uploaded the test/Lint report artifact.
- A follow-up commit on work/content-v1-codec-contract-2026-12-11 adds codec round-trip coverage and makes the V1 schema accept null occasionTriggers consistently with the existing validator. It is not yet part of PR #124 and still needs its own CI.
- PR #124 remains Draft/open; main remains unchanged. Runtime/device acceptance is still pending.


## Dhikr placement hardening — staging only (2026-12-11)

- Staging branch work/dhikr-placement-domain-2026-12-11 contains new source taxonomy and placement move/copy domain code plus focused tests.
- Source taxonomy is distinct from user-owned collections; empty source sections/subgroups are valid. Destination subgroup must exist and belong to the selected section; titles are resolved from taxonomy.
- Move preserves placement ID and repetition fields; copy uses a new ID. User progress remains external and keyed by placement identity.
- Position normalization is based on stored position with stable input-index tie handling.
- No exact-head CI has run for this branch yet. It is not part of PR #124 and must not be called accepted.
- Existing SharedPreferences custom-group keys and user-group records remain untouched. User-owned hierarchical groups are a separate next domain/data migration.


## Hierarchical dhikr management — staging checkpoint (2026-12-11)

- Source taxonomy and placement move/copy operations are staged in work/dhikr-placement-domain-2026-12-11 with focused domain tests. Move preserves placement ID and repetition metadata; copy creates a new placement ID; destination groups are validated against taxonomy.
- User-owned groups now have a distinct UserDhikrGroupTree model, operations, and strict V2 JSON codec. Empty groups/subgroups are supported; IDs, parent links, sibling positions, timestamps, membership and appearance are validated.
- LegacyCustomDhikrGroupMigration maps V1 records in their original array order and preserves ID, name, membership, timestamps, description and color. Duplicate legacy names are retained rather than causing data loss.
- SharedPreferencesUserDhikrGroupRepository reads V2 when present; otherwise it reads the existing V1 repository. Saves atomically write V2 plus a flattened V1 downgrade projection. Empty groups and subgroup structure remain fully represented in V2; V1 projection omits empty roots and flattens subgroup members into their root.
- A corrupt V2 value is surfaced as an error; the adapter does not silently fall back to V1 or overwrite either key.
- Exact-head CI has not yet run for this staging branch. No UI/DI call sites are connected and no preference data has been modified on a device.


## Hierarchical user-group downgrade conflict guard — 2026-12-11
- Pre-change exact-head CI run 48862715096 completed successfully: Kotlin/unit tests, Android test compilation, Debug/Release Kotlin compilation, Lint, Quran source validation and stable Debug-keystore verification passed; APK job was skipped.
- SharedPreferencesUserDhikrGroupRepository now stores SHA-256 of the exact V1 compatibility projection in the same SharedPreferences commit as V1 and V2.
- When V2 exists, load decodes V2 and verifies that current V1 still matches the recorded projection fingerprint. Missing V1, missing fingerprint, or mismatch throws an explicit fail-closed error; neither stored version is overwritten or automatically selected for reconciliation.
- Corrupt V2 remains a codec failure before projection checks.
- Android tests cover changed V1 preservation, missing fingerprint, unchanged projection, and corrupt V2.
- This protection change requires a new exact-head CI run. Repository is still not connected to DI/UI; no device preferences or user data were read/written; no APK/Release, merge, or main update.


## User-group management command layer — 2026-12-11
- Added `UserDhikrGroupManagementController` in core-domain as the single application-facing command facade for loading and mutating the V2 user-owned hierarchy.
- Commands cover create, rename, sibling reorder, subgroup reparent, add/remove/move dhikr, and explicit group/subtree deletion. Operations are validated by `UserDhikrGroupOperations` before repository persistence.
- Added unit tests for persisted hierarchy/stable IDs, reorder/reparent/delete, and no persistence after invalid commands.
- Existing UI remains V1-backed in two MainActivity paths. Do not enable V2 writes from UI until both paths migrate together; otherwise the V1 fingerprint will correctly report a conflict.
- Exact-head CI for this batch pending. No device data touched; no APK/Release, merge, or main update.


## Exact-head CI and MainActivity group-management audit — 2026-12-11
- Exact-head CI run [48878583446](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48878583446) passed for commit 41d7f2c6cd7169e114b12af148fb4b9c882cb08f. Kotlin/tests, Android test compilation, Debug/Release Kotlin compilation, Lint, Quran source checks, and stable Debug-keystore verification passed; APK job skipped.
- MainActivity audit confirms two separate V1-backed UI state owners: batch/custom-group selection and Settings group management.
- Direct V1 operations across both flows include reads, reorder, upsert and delete. The selection flow also edits member order and group details; Settings owns description/color editing and group delete confirmation.
- V2 controller is not yet wired to either UI path. Do not permit mixed V1/V2 writes.
- Next batch: coordinated all-callsite conversion to V2, hierarchy-aware Settings and selection, and regression tests. Device data remains untouched; no APK/Release, merge, or main update.


## Hierarchical group selection domain contract — 2026-12-11
- Added `UserDhikrGroupTreeSelection` to resolve stable Dhikr IDs from V2 hierarchy selections.
- Root selection includes the root's own Dhikr plus direct subgroup members; subgroup selection is scoped to that subgroup. Overlapping selections deduplicate IDs; empty groups are valid.
- Four focused unit tests cover root, subgroup, overlap, and empty behavior.
- This is domain groundwork only; MainActivity still uses V1 UI paths until the coordinated UI conversion. No device data touched.


## Verified checkpoint — 2026-12-12

- Active branch head `cfac882e614f1b144397ea96d50ddb51fdfa1f26` passed exact-head CI run [48889416568](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48889416568).
- Kotlin/unit tests, Android test compilation, Kotlin compilation, Lint, Quran source-package validation, and stable Debug-keystore verification succeeded.
- Debug APK job was skipped; no APK or Release output was created.
- The V2 hierarchical selection contract is verified, but not yet connected to MainActivity. Both Settings management and batch-selection UI still use independent V1 repositories; they must be migrated together before any V2 UI write is enabled.
- Branch remains isolated in Draft PR #124; `main` is unchanged. No device data/preferences were read or modified, and no migration was run.
- Next execution: inspect exact state/composable boundaries and V2 APIs, then implement the unified V2-backed management and selection UI with tests and exact-head CI.


## Verified CI checkpoint — 2026-12-12 (f7dd752)
- Exact-head workflow [48891240600](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48891240600) completed successfully on `f7dd752996d0d55c09bf7f7bf73e435a3112cd85`.
- Kotlin/unit tests, Android test compilation, Kotlin compilation, Lint, Quran catalog/QVP/Tanzil validation, and stable Debug-keystore verification passed.
- APK job was skipped; no APK or Release artifact was produced.
- MainActivity was re-audited. The batch-selection flow and Settings management flow still use the legacy V1 repository independently, with direct load/reorder/upsert/delete callsites. The V2 controller and tree-selection resolver are domain/storage groundwork only; neither is wired to the UI.
- Required next step is a single coordinated V1-to-V2 UI conversion. Do not permit V2 UI writes while any legacy V1 mutation path remains active.
- No device preferences or user data were read or changed; no migration, APK, Release, merge, or main update.


## Approved single-owner feature architecture — 2026-12-12
- User approved one canonical destination for similar functions, with lightweight contextual shortcuts elsewhere.
- Settings → Dhikr Management is the only group-management/write owner; selection browses/selects the V2 hierarchy and links to the manager; counter/focus retains counting and progress.
- Management UI is lazy-loaded; screens share the V2 controller/repository and targeted state updates rather than duplicate mutable state.
- This is an approved decision, not a claim that UI conversion is complete. Both V1-backed call paths remain to be migrated together.
- Exact-head CI run 48896884933 passed Kotlin/unit tests, Android test compilation, Kotlin compilation, Lint, Quran source validation and stable Debug-keystore verification; APK job skipped. No APK/Release output.
- No device preferences/data read or changed; no migration, merge, main update, deletion or archive.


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

 
## Authoritative execution checkpoint — 2026-12-12 (Quran + Prayer audit)

- Verified branch head before this documentation update: `1a95973cbccd7d2875b1d3ac6fd06e526f737502`.
- Exact-head Actions run [48954485235](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48954485235) succeeded: stable Debug signing verification, Kotlin/unit tests, Android test-source compilation, Kotlin compilation, lint, Quran catalog/QVP/Tanzil source validation, and update-compatible Debug APK assembly/signature verification.
- Debug artifact `azkar-debug-apk-2747` was produced. CI/build success is not physical-device acceptance.
- Coordinated V2 group-management UI integration is present: MainActivity has one V2 management-panel call and zero references to `SharedPreferencesCustomDhikrGroupRepository` or `CustomDhikrGroupSelection`. Settings owns mutations; batch selection is read-only. Device preferences were not read or migrated.
- Quran catalog branch `quran-content` contains signed catalog v1.2 and checksum. It lists Tanzil Hafs Uthmani v1.1 and Quran.ws Madinah Hafs data-v0.7.0. QuranReaderScreen opens QuranDownloadCenterDialog; its cards call QuranDownloadCenterRepository.enqueueDownload and schedule category-specific WorkManager workers. Source wiring is confirmed; real-device download/install/offline-read is not.
- Quran audit risks: metered downloads are opt-in and default to unmetered-only (work can remain queued on a metered connection); primary text worker disables HTTP redirects and accepts only 2xx; failure UI gives a generic message instead of detailed worker diagnostics. These are audit findings, not a confirmed diagnosis of the user's device failure.
- Prayer audit: current branch screen has a one-second countdown child, 15-second parent refresh, date-rollover guard, and yesterday/today/tomorrow schedule resolution. This is chiefly a calculation/refresh refactor, not the larger visible prayer-page redesign requested. Device visual acceptance remains open.
- Next: add Quran redirect/network/failure diagnostics and deterministic tests; verify signed catalog fetch → package fetch → checksum → install → offline read. Separately deliver the visible prayer-card/layout redesign while preserving calculation, location, alarms and accountability.
- No merge, main update, Release build, device data mutation, or physical-device acceptance is claimed.

 
## User-reported Quran install comparison — 2026-12-12 09:31Z

- User reports that the two Quran packages did not download after updating the existing app, but both downloaded after deleting the app and performing a clean install.
- This is a strong differential observation: the content catalog/source and download path can work on the device in a clean-install state. It shifts priority toward update-path state, persisted WorkManager jobs/preferences, package destination/metadata, or storage permission/path migration. It does not yet identify which one caused the failure.
- Important: uninstalling may erase app-private data. Do not ask the user to uninstall again or repeat this as a troubleshooting step.
- Next: reproduce update-over-existing-install with the same signed Debug key and preserve app data; inspect WorkManager unique-work policy, persisted download state, package destination/metadata migration, and retry/reconciliation logic. Capture diagnostic state before and after update without deleting packages or user data.
- User reports that both Quran packages are now downloaded on the clean installation. No claim that update-in-place is fixed.

## Project state — Quran update-path remediation (2026-12-12)

The Download Center now exposes an explicit restart action for persisted ENQUEUED/BLOCKED WorkManager requests. Explicit re-enqueue uses ExistingWorkPolicy.REPLACE so an old queued request can no longer silently win under KEEP. RUNNING work still exposes pause/cancel rather than replacement. Added unit coverage for queued/blocked versus running/terminal state classification. This is a code-level mitigation for the update-in-place symptom, not a confirmed root-cause diagnosis. Exact-head CI and device update-over-existing verification are pending; preserve app data and do not uninstall for diagnosis.

## Verification and prayer UI batch (2026-12-12)

The first exact-head verification run failed because the new WorkManager waiting-state helper was not imported into QuranDownloadCenterDialog.kt. That import was added. During review, unconditional ExistingWorkPolicy.REPLACE was identified as unsafe because repeated taps could replace active work; the repository now defaults to KEEP and accepts restartWaitingWork=true only from the explicit queued/blocked restart action. PrayerCountdownCard received a first visual compaction pass (reduced padding, spacing, type scale and progress-bar height); this is a limited visible improvement, not a full prayer-page redesign. Latest exact-head CI and device verification remain pending.


## 2026-12-12 — Verified Debug build and prayer resolver consolidation

- Exact-head workflow [#2761](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48961441113) completed successfully on `aae23295cc7182cf20e78b07e4257d8452204ed4`.
- Kotlin/unit tests, Android test compilation, Kotlin compilation, Lint, Quran source validation, stable Debug-keystore verification, APK identity/version/signature checks and APK artifact upload all succeeded.
- Update-compatible Debug artifact: `azkar-debug-apk-2761`; available from the workflow Artifacts section. It is a Debug build, not a Release build.
- Follow-up prayer refactor commits `48e1ceba7d3af2b96c12770dd8715c3af2616275` and `d4c8928c31f71af9ce3470c50b8cc949f59fad95` remove duplicate timetable construction from Settings by reusing `prayerTimesFor`, and add manual/calculated resolver tests.
- CI for the follow-up commits is pending. The earlier green run does not validate these later changes.
- No prayer settings, calculation policy, user data, app ID, version/build number or signing identity changed. PR #124 remains open/Draft; `main` remains unchanged. Full prayer settings UI extraction and device update-in-place Quran acceptance remain pending.


## 2026-12-12 — Prayer automation domain boundary

- Extracted Android-independent prayer automation settings/rules and their JVM tests into `:core-domain`.
- Retained Android storage migration, alarms, receivers, notifications, and DND in `:androidApp`.
- No persisted preference schema or user data changed. Exact-head source validation remains pending; no APK was built.


## 2026-12-12 — Prayer automation extraction commit

- Source migration commit: `3db1cf0325bad48627f3bffa6f5935669db51d46` on `rebuild/clean-application-2026-12-11`.
- Workflow #2765's successful no-APK quality job tested parent `214470d`, not this extraction commit. The new commit remains unvalidated by exact-head CI.
- No APK was requested or included in this commit.

## 2026-12-12 — Exact-head prayer migration validation

- Workflow #2766 passed on prayer automation extraction commit `3db1cf0`: Kotlin/unit tests, Android test compilation, Kotlin compilation, Lint, Quran source-package validation and stable Debug signing verification succeeded. It produced `azkar-debug-apk-2766`; this artifact is not from the latest branch head.
- Workflow #2769 passed on current branch head `8597a44` with the same quality checks and stable keystore verification. APK assembly was skipped under the manual-only policy.
- Prayer automation domain extraction is now exact-head CI verified. Android persistence/migration, alarms, receivers, notifications and DND remain platform-side.
- Prayer settings UI extraction from `SettingsDialog` is still pending. Do not move it mechanically: first preserve the one-minute clock refresh, time-zone-derived date, shared `prayerTimesFor` resolver, error handling, manual refresh, and navigation to Widget Studio and Prayer Dashboard.
- No physical-device acceptance, Quran update-over-existing fix confirmation, APK at current head, PR merge or main update is claimed.



## 2026-12-12 — Exact-head verification and coordinated V2 group UI

- Verified current branch head `f56f28aa13c736e80e7261f1bcc40a7a69c79438` with GitHub Actions run [48999526225](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48999526225): Kotlin/unit tests, Android test compilation, Debug/Release Kotlin compilation, Lint, Quran source-package validation, and stable Debug-keystore verification passed.
- The manual-only Debug APK job was skipped. This run produced no APK and no Release artifact.
- The coordinated custom-group V2 UI integration is present on this head: Settings → Groups uses `UserDhikrGroupManagementPanel`; batch selection reads the V2 tree; the old `SharedPreferencesCustomDhikrGroupRepository` and `CustomDhikrGroupSelection` references are absent from `MainActivity.kt`.
- The integration includes hierarchical groups, subgroup management, membership editing and ordering, while group operations do not delete canonical dhikr records or counter progress.
- This is source/CI verification only. Phone/tablet usability, RTL/accessibility, and backup-first migration acceptance remain pending; no device preferences were read or migrated.
- Quran update-over-existing-install remains unresolved at device level. The queued/blocked restart mitigation is not proof of a root-cause fix.
- PR #124 remains Draft/open and unmerged; `main` remains unchanged.


## Quran package install resilience audit — 2026-12-12

- Source review found the text-package installer stages a new archive, renames the current package to `.bak`, then renames staging into place and deletes the backup.
- The normal success path is checksum-verified before install, but the repository `load()` path does not currently reconcile a leftover `.bak` after process death between the two renames. A crash in that narrow window can leave the active package path absent even though the previous package backup remains.
- No dedicated repository-level test for this install/recovery sequence was found in the current Kotlin test tree.
- This is a separately identified crash-recovery risk, not a proven explanation for the user's update-in-place download symptom. Do not claim the download regression is fixed.
- Next: add deterministic recovery behavior and tests for interrupted replacement (backup only, staging+backup, active+backup, corrupt active+valid backup), then run exact-head CI. Preserve the user's installed data and do not diagnose by uninstalling.


## Quran package crash-recovery implementation — 2026-12-12

- Implemented a verified-file recovery helper for the text Quran package. On load/install, a valid active archive wins and a stale backup is discarded; if the active file is missing or invalid and the backup fully decodes, the backup is restored. An invalid active file is quarantined before restoration.
- Staging files are never promoted by recovery alone. A new install validates the persisted staging bytes before replacing the active file and validates the activated file before deleting the previous-package backup.
- Package removal now deletes active, backup and incomplete staging files so a later recovery pass cannot resurrect a deliberately removed package.
- Added JVM tests for backup-only restoration, active+backup precedence, corrupt-active+valid-backup recovery, and refusing to promote staging when active and backup are invalid.
- Source commits: `79bbd5e`, `4b5c419`, and `1f491dd` on the rebuild branch. Exact-head workflow [#49019065891](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49019065891) passed on `14d4a710`: Android unit tests, Android test compilation, Debug/Release Kotlin compilation, Debug/Release Lint, Quran source validation and stable Debug signing verification. APK assembly was skipped. A fifth test was then added for staging + valid backup; exact-head CI for the newer test commit is pending.
- This hardens text-package replacement only. It does not prove or resolve the separate two-package update-over-existing download symptom. Device verification with app data preserved remains pending; no APK, PR merge, or main update was performed.

- Follow-up safety review: if active and backup cannot be reconciled, install now aborts rather than deleting a possibly valid backup. Latest source commit: `1f491dd`.

- Latest test-coverage commit: `73811d7c3d720fff019203f0f413554ea1a5f423`; the suite now contains five recovery tests, including the staging + recoverable-backup state. Await exact-head CI before declaring the five-test suite verified.


## Quran page-package crash recovery — 2026-12-12

- Extended crash recovery to the separate Quran.ws Madinah QVP page installer. It discovers uniquely named backup/staging directories left by interrupted replacement.
- A backup is restored only after verifying the full VERSION.json identity/format, exact file inventory, every internal SHA-256 digest, and the required 604-page QVP inventory/headers. Invalid active directories are quarantined when a verified backup can be restored.
- A valid active directory wins and stale backups/staging folders are cleaned. Staging directories are never promoted. The reader now invokes recovery only when a backup candidate exists, so normal page reads avoid a full-package verification pass.
- Added four installer recovery tests: backup-only + staging recovery through the reader, active + backup precedence, corrupt-active + valid-backup restoration, and refusal to promote staging when the only backup is invalid.
- Latest code head: `055b3fe7f582b4b8f8a1b0ca7386bca1cad6651d`. Exact-head CI is queued/pending; do not claim this second installer change or the five-test text recovery suite passed yet.
- Earlier workflow [#49019065891](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49019065891) passed on `14d4a710`, covering the first four text-package recovery tests and the Android/Kotlin/Lint/Quran source checks. It predates the fifth text recovery test and all QVP recovery changes.
- No APK was built. PR #124 remains Draft/open; `main` remains unchanged. Both Quran package families still require update-over-existing device validation with app data preserved.


## Quran recovery test hardening — latest code checkpoint

- Added a process-wide recovery lock for the QVP page installer so concurrent page-store readers cannot race while restoring the same backup directory.
- Expanded QVP installer recovery coverage to seven tests, including concurrent reader recovery.
- Latest code commit: `0487673e00048cc8b28081dd0ab453ae8b6dd0cd`. Exact-head CI run is pending; no result is claimed for this latest code.
- Earlier successful workflow #49019065891 covers only the text ZIP installer state before its fifth test and before all QVP recovery changes.


## Quran page read/replacement serialization — 2026-12-13

- Added one shared process-wide package lock accessor in `QuranWsMadinahPagesInstaller`; `QuranWsPageStore.readPageBytes()` now holds that same lock for file lookup, read and QVP header validation, preventing a read from observing the directory swap during installation/recovery.
- Added a deterministic latch-based regression test proving a page reader waits while the shared package lock is held, then completes after release.
- Code commits: `5b03deb058f74dda6abb3555c5da596d52d082e9`, `d4f61527a742089554b9ea1436002cb2eff6b653`, `1b5d3978bc15d61f5f0c95bb9563b1ac96725708`. Current branch/PR head: `1b5d3978bc15d61f5f0c95bb9563b1ac96725708`.
- Prior exact-head workflow #2802 passed on parent `b817793`; it does not validate these three new commits. Exact-head CI for the new read-lock change is pending/not yet visible. No APK was produced by #2802; its APK job was skipped.
- PR #124 remains Draft/open and unmerged; `main` remains unchanged. No device test or APK is claimed.


## Verified Debug build checkpoint — 2026-12-13

- Current branch head: `42bc5ec978c7e95c18d426169bd34b7593621cba` on `rebuild/clean-application-2026-12-11`.
- Exact-head GitHub Actions run [#2810](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49081892132) completed successfully: stable Debug keystore verification, Kotlin/unit tests, Android test compilation, Kotlin compilation, Lint, Quran source-package validation and Debug APK assembly.
- Artifact: `azkar-debug-apk-2810`, artifact ID `16663301898`, expires 2026-12-27. APK identity: `ai.bfb.azkar.debug`; version `0.3.0-dev`; build 10; SHA-256 `cc099e0b9b8165a11591d5ce4181cfe50cf887fd0b489a719f4cd7d99bfeef87`.
- APK signing certificate SHA-256: `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`, matching the pinned project Debug certificate.
- This proves CI build/signing, not physical-device install/update acceptance. Device data preservation, Quran offline end-to-end, prayer UX, import/backup, RTL/accessibility, responsive layout and feature parity remain open.
- PR #124 remains Draft/open and unmerged; `main` remains unchanged; no Release output was produced.

## User acceptance checkpoint — Build 10 Quran and settings blockers (2026-12-13)

- User reported: dark-mode Quran page and writing both appear dark/unreadable; Mushaf formatting is incomplete; tafsir and word-meaning downloads/search are unavailable; horizontal swipe cannot change pages; saving settings closes the app.
- Created GitHub Issue [#125](https://github.com/Mohammedazizhedia/Azkar/issues/125) as the canonical acceptance blocker record.
- Initial branch-source audit at `984e2a72f190c5d5bcca0c496b91dcbfea5aa472` found no horizontal page-swipe gesture in `QuranReaderScreen.kt`. Its tafsir dialog explicitly states licensed tafsir text is not installed. Current catalog/download implementation supports primary Quran text and Madinah page artwork; tafsir and word meanings are not yet downloadable categories.
- Settings repository persists via `SharedPreferences.Editor.commit()` and the caller catches persistence exceptions; this does not prove the reported closure cause. A device stack trace/reproduction is required before making a root-cause claim.
- No source fix or new APK has been made for these reports yet. PR #124 remains Draft/open; `main` remains unchanged. Keep app ID, version/build, signing, preference keys and user data protected. Device acceptance remains open.


## Main Settings save-path audit — 2026-12-13
- User clarified the reported closure occurs from the main Settings screen, not Appearance settings.
- `MainActivity.kt`: `persistAppSettings()` wraps `settingsRepository.save()` in `runCatching`; most SettingsDialog switches save immediately. The `حفظ وإغلاق` action persists the global repetition value and then calls `onDismiss`, which is expected to dismiss the dialog.
- `SharedPreferencesSettingsRepository.save()` persists the full settings set via synchronous `SharedPreferences.Editor.commit()` from Compose/UI callbacks. This is a confirmed main-thread responsiveness risk, not proof of the reported app/process closure.
- No source change or root-cause claim. Acceptance remains blocked pending exact reproduction and Android crash/ANR evidence, including the exact control/action and whether the Activity exits, only the dialog dismisses, or the process crashes.


## Main Settings save-button fan-out trace — 2026-12-13 (continued)
- The explicit `حفظ وإغلاق` button in `SettingsDialog` invokes `onSetGlobal` before dismissing the dialog.
- The `onSetGlobal` callback in `MainActivity.kt` updates `globalTarget`, copies the new value into `AppSettings`, synchronously calls `persistAppSettings()`, recalculates targets for the affected adhkar across `allAdhkar`, then calls `syncDailyPlanDhikrTargets(changedItems.map { it.id })`.
- `syncDailyPlanDhikrTargets()` constructs a completion-update map for the changed items and calls `DailyPlanStore.setDhikrCompletions(...)` on the caller thread. Thus the Save & Close path does more than save one preference: it performs a potentially broad, synchronous daily-plan reconciliation on the UI callback. This is a concrete performance/crash investigation lead, but the implementation of `DailyPlanStore` and a device stack trace are still needed before attributing the closure to it.
- Do not change target/progress semantics. Next implementation should isolate persistence/reconciliation safely, preserve current progress, and add tests for large adhkar sets and daily-plan completion consistency before shipping.


## Main Settings save responsiveness — 2026-12-13
- Latest source change: `e78dcce9b6a189ff2f318dbab12a435225a1fa09`. Settings snapshots are now persisted through a coroutine on `Dispatchers.IO`, serialized by a `Mutex` to preserve request order during rapid changes.
- This addresses synchronous `SharedPreferences.commit()` blocking the UI. It is a responsiveness safeguard, **not a confirmed root-cause fix** for the user's report that saving closes the app.
- Daily-plan completion persistence in `syncDailyPlanDhikrTargets()` was already dispatched to IO; target filtering/snapshot preparation still runs in the UI callback.
- Validation status: no exact-head CI result, new APK, or physical-device reproduction has been confirmed yet. Keep the settings-closure acceptance gate open until logs and device testing establish the outcome.


## Main Settings investigation checkpoint — 2026-12-13 (exact-head CI)
- [x] Exact-head workflow #2825 passed on `2fddbe3407cc0444b56c9a5e5260f46d73933441`: stable Debug-signing verification, unit tests, Android test compilation, Kotlin compilation, lint and Quran source validation. [Actions run](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49100653401).
- [x] Confirmed the main `SettingsDialog` “حفظ وإغلاق” action calls `onSetGlobal` before dismissing the dialog. That callback updates the global repetition default, recalculates non-custom adhkar targets across `allAdhkar`, then requests daily-plan completion reconciliation.
- [x] Confirmed the typed `AppSettings` save is now dispatched to `Dispatchers.IO` and serialized with a `Mutex`. Also confirmed `syncDailyPlanDhikrTargets()` already performs `DailyPlanStore.setDhikrCompletions()` on `Dispatchers.IO`; only ID filtering, target/progress snapshot construction and completion-map preparation remain in the UI callback. This supersedes any earlier wording that described the DailyPlanStore disk operation itself as running on the caller/UI thread.
- [ ] Add focused regression coverage for the main Settings global-target Save & Close fan-out, including a large adhkar set and unchanged current progress.
- [ ] Reproduce on the user's Android/Huawei device and inspect Logcat/ANR evidence. CI success is not proof that the reported app closure is fixed.
- No new APK was produced, no physical-device test was performed, and PR #124 remains Draft/open and unmerged.


## Main Settings bulk-target work — 2026-12-13 (continued)
- [x] Move the global repetition target fan-out out of the Settings button callback: large-list filtering and target-map construction now run on `Dispatchers.Default`; the immutable settings snapshot is persisted on `Dispatchers.IO`.
- [x] Serialize consecutive global-target recalculations with a dedicated `Mutex`, then publish one merged target map on the UI dispatcher.
- [x] Move daily-plan completion lookup/map construction for the affected Dhikr IDs to `Dispatchers.Default`; JSON/store persistence remains on `Dispatchers.IO` and serialized by the existing daily-plan mutex.
- [x] Preserve the existing target precedence: custom per-dhikr targets remain untouched; normal category/subgroup overrides remain protected when ijtihadi counts are off; ijtihadi subgroup/section overrides retain their original precedence when enabled.
- [ ] Exact-head CI for source commit `292e81de12983d6c3dea207c0efe9daeab69a253` is pending (workflow #2828: [Actions](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49109892526)).
- [ ] Add deterministic regression coverage for rapid global-target changes, large adhkar collections and preservation of current progress; inspect exact-head CI results before proceeding.
- [ ] Reproduce the user's reported app closure on device and inspect Logcat/ANR evidence. No root cause or device-level fix is claimed.
- No APK was produced; PR #124 remains Draft/open and unmerged; `main` is unchanged.


## Main Settings stability task — verification checkpoint (2026-12-13)
- Task remains one end-to-end acceptance item: Task → Plan → Patch → Test → Verify → Done. Do not split the user-facing task into a changelog of microtasks.
- [x] Patch: Settings persistence is serialized and dispatched to IO; global and category target fan-out and Daily Plan completion-map preparation run off the UI thread; individual/bulk plan writes and reminder rescheduling run off the UI thread.
- [x] Regression coverage: eight deterministic unit tests cover global/category target precedence, custom-target protection, ijtihadi precedence, Daily Plan completion boundaries, unchanged progress, unknown/empty IDs, and a 10,000-Dhikr collection.
- [x] Exact-head CI passed on `c0c498bc94383a0887b71b1e1cd10829f756d94c`, workflow #2829: stable Debug keystore verification, Quran source/package validation, unit tests, Android test compilation, Debug/Release Kotlin compilation, and Debug/Release lint. [Actions run](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49111722291).
- [ ] Device verification remains open: reproduce the original Main Settings Save & Close action on the user's Android/Huawei device and inspect Logcat/ANR if it still closes. CI success alone is not device acceptance or proof of root cause.
- No APK was built: workflow #2829's APK job was skipped because it was a verification run, not a Debug-build dispatch. No Release build was made.
- PR #124 remains Draft/open and unmerged; `main` is unchanged. Do not mark this task Done until device verification is complete.


## Daily Plan redesign target — 2026-12-13

- User approved a complete redesign as one integrated initiative: **إعداد الخطة / عرض الخطة / الإنجاز**, plus dedicated **تقويم الخطة** beneath the three primary cards.
- Canonical specification: `docs/DAILY_PLAN_REDESIGN_TARGET_2026-12-13.md`; tracking: [Issue #126](https://github.com/Mohammedazizhedia/Azkar/issues/126).
- Core model: persistent routine templates project automatically onto every operational day; non-routine entries are scheduled for selected dates, weekdays or recurrence rules. The old Today/Tomorrow manual-plan paradigm is superseded by a date-driven calendar projection.
- Setup axes: adhkar, Quran and prayer. Routine adhkar has three configurable periods (morning, evening, during the day), with user-selected groups/subgroups/individual items and reminders. Personal adhkar remains user-owned and must not mutate V11.
- Execution reuses existing adhkar sessions/counters, Quran reader/QuranWirdEngine and prayer accountability; preserve exact return context. Progress reports number of adhkar cards and total repetitions as separate units.
- Calendar composes routine rules + scheduled rules + date overrides, including recurrence such as Al-Kahf every Friday. Closed-day history is immutable.
- Boundary modes recorded as Maghrib→Maghrib, Fajr→Isha (latest wording; post-Isha-to-midnight attribution unresolved), and midnight→midnight. Prior 2026-12-10 decision named midnight/Fajr/Maghrib; do not silently implement ambiguous semantics.
- This is currently a product specification/documentation checkpoint only. No app source/UI has yet changed for Issue #126; no APK/build was requested or run; no PR merge.
- Next: audit DailyPlanEngine, dashboard, DailyPlanStore, closure snapshots, prayer repository, QuranWirdEngine and preference keys; design additive/versioned migration before implementation.


## Daily Plan boundary decision — confirmed 2026-12-13

The three modes are Midnight→midnight, Fajr→next Fajr, and Maghrib→next Maghrib. In Fajr mode, after-Isha time remains in the same operational day until next Fajr. The earlier ambiguity is resolved. Canonical specification and Issue #126 were updated. Implementation remains pending.


## Daily Plan implementation checkpoint — 2026-12-13
- First UI implementation commit: `f27ea6f339c8c610f69dd7de6329044d83e85ca3` on `rebuild/clean-application-2026-12-11`.
- Added `DailyPlanLaunchPanel.kt` with adaptive three-card layout and a separate Calendar section; integrated it into `DailyPlanDashboardScreen.kt`.
- Setup opens the existing add-task dialog; Progress reads existing selected-date summary/closure values; Calendar selects a date. No parallel progress engine or storage introduced.
- Status: initial UI slice only. Existing Today/Tomorrow and per-date storage remain and are not yet replaced by routine/scheduled rules. Personal adhkar authoring, operational-day engine, calendar projection, execution return-state, dual adhkar metrics and comprehensive tests are outstanding.
- Workflow run `49128275823` was created for this commit; exact-head result must be checked before claiming validation. No APK, Release, merge, or device test.


## Daily Plan domain foundation — 2026-12-13
- Commit `0ccb8c58a7a6e0478a103a701b10ce6f3679a3b9` adds `RoutineTemplateRule`, `ScheduledPlanRule`, `PlanDateOverride`, `DailyPlanProjectionEngine`, and `OperationalDayResolver` in `:core-domain` with focused JVM tests.
- Supported schedule rules in this slice: one-time, selected weekdays with interval weeks, and monthly day-of-month. Hijri recurrence is intentionally not fabricated; it awaits integration with the existing Hijri calendar resolver.
- Projection is read-only, preserves rule/source provenance and placement, deduplicates canonical adhkar within the same placement, and resets projected completion to zero.
- Operational windows are timezone-aware and half-open: midnight→midnight, Fajr→next Fajr (after Isha remains before the next Fajr close), and previous Maghrib→selected-date Maghrib.
- Not yet integrated with Android stores, closure snapshots, or UI rule editing. Tests are authored but exact-head CI has not yet completed. No APK, Release, merge, or device acceptance.


## Daily Plan rule persistence checkpoint — 2026-12-13
- Commit `b807860017606335e19e6a41dfd9bfb5068b7669` adds `DailyPlanRuleStore` in `androidApp/data/dailyplan` with schema version 1 and a separate preferences namespace `azkar_daily_plan_rules_v1`.
- It persists routine templates, one-time/weekly/biweekly/monthly scheduled rules and date overrides. Rule definitions do not own daily completion; decoded items start at zero.
- Corrupt or unknown-schema data causes a visible failure and is not silently replaced by an empty bundle. The store does not write legacy `azkar_daily_plans_v1` records or immutable `azkar_daily_plan_closures_v1` snapshots.
- Instrumentation tests cover round-trip and corruption protection; CI for exact head `b807860017606335e19e6a41dfd9bfb5068b7669` is queued/pending. This store is not yet wired into the dashboard projection or editors.


## Global Adhkar library and Quran-to-Adhkar requirement — 2026-12-13

- User clarified that creating a Dhikr must be a global Adhkar-library function, not an item-creation shortcut confined to the Daily Plan.
- Existing user-owned group hierarchy/management is already present in the branch (UserDhikrGroupTree and UserDhikrGroupManagementController); reuse it for creating/selecting root groups and subgroups. Do not create a competing group system.
- New work required: durable personal Dhikr content records in a separate versioned repository, stable identity and source provenance, unified resolution alongside immutable V11 records, and safe group/plan/trash references.
- New Mushaf flow: select one or more ayat and add them to an existing or newly created Adhkar group. For multiple ayat, user chooses one record per ayah or one combined record. Preserve exact verified Uthmani text, order, surah/ayah identity and package attribution; imported Quran wording is read-only and V11/Quran package remain unchanged.
- This is a product/architecture decision only at this checkpoint; no personal-content repository, Mushaf export UI, tests, build, APK, device validation or CI pass is claimed. Next: audit current Dhikr model/catalog resolver, group membership resolution, counter identity, trash/recovery and Mushaf selection state before schema/code changes.


## Personal Dhikr authoring and Quran export checkpoint — 2026-12-13

- Added durable user-owned PersonalDhikrLibrary with strict schema-v1 JSON codec and AtomicFile persistence under app-private files. Corrupt/unknown-schema data is surfaced and cannot be silently replaced by an empty library. Fixed the canonical storage path to avoid a duplicated directory segment.
- Added Settings UI to create/edit manual and external-source Dhikr, including source/locator, notes/authentication metadata and default count. Quran-derived records are shown read-only for exact wording; title, notes and target remain editable.
- Integrated personal records into the unified Adhkar list under "أذكاري", with their stable IDs and counters. Existing packaged V11 records and data remain separate and unchanged.
- Added explicit multi-ayah selection in the Mushaf. Selected ayat can be exported as one personal Dhikr record using exact ordered text from the installed verified package and full package/source/license provenance. Existing share long-press and word-study gestures are preserved.
- Added destination selection after export: existing personal group or general personal library. Group assignment references the same record ID; failed group assignment leaves the record safely in the library.
- Domain/instrumentation tests cover round-trip, source metadata, selected-ayah ordering, text mismatch, unknown schema and corrupt storage. CI for the initial persistence slice passed; CI for the full UI/export commit is still pending.
- Remaining: first-class user-group destinations in the main drawer; edit/reorder/soft-delete lifecycle and reconciliation with trash/favorites/notes; manual group selection and cross-screen state refresh tests; phone/tablet RTL/accessibility tests. No APK, Release, merge or device acceptance.


## Personal group navigation and library usability checkpoint — 2026-12-13

- Added live user-group tree loading/refresh in the main application state. Group create/edit/member/reorder operations notify the host view so drawer navigation refreshes without restarting the app.
- Added a first-class "مجموعاتي" section to the main curtain. Root groups and subgroups open their own collection view; selecting a root includes direct members and subgroup members through the existing stable-ID resolver.
- Integrated custom group selection into visible Adhkar, progress totals, hidden-item scope and collection-change handling. Personal Dhikr records remain the same records/counters when viewed from a group; membership does not clone content or progress.
- Kept group tree read failures visible and non-destructive. If a group tree cannot be loaded, the app does not fabricate an empty tree or overwrite the saved data.
- Improved the personal library with search over title/text/source/locator and visible benefit/notes plus user-entered authentication notes.
- Existing CI for commit 8e19680d2524175745a9f71c7f100475dcc7458c passed. The group-navigation integration is under exact-head CI run 49137293519; personal-library search and final small follow-up fixes are staged in the next commit and will receive their own exact-head validation after the current run.
- Remaining: lifecycle/restore semantics for personal records, complete cross-screen group refresh acceptance, phone/tablet RTL and TalkBack tests. No APK, Release, merge or device acceptance.


## Group member ordering checkpoint — 2026-12-13

- Group views now preserve the user's explicit member order and subgroup order. Selecting a root yields its direct members followed by its subgroups in their configured positions; selecting a subgroup yields only its own ordered members.
- Overlapping memberships are de-duplicated while preserving first occurrence. The group view does not pass through category-level reorder rules, so user-defined group ordering is not silently replaced.
- Added domain tests for root/subgroup order and stable de-duplication. Exact-head CI will validate the combined group-navigation, personal-library search and ordering changes.


## Daily Plan V1 → V2 compatibility audit — 2026-12-13

- Audited the legacy date-keyed `DailyPlanTask` / `DailyPlanStore`, current V2 `PlanItem`, rule projection contracts and `DailyPlanRuleStore` on the rebuild branch.
- Found a blocking schema gap: V1 grouped Dhikr membership/per-member completion, prayer identity/subtask, Quran target kind/range/page progress, reminder lead, priority, schedule-day offset and source/benefit metadata cannot all be represented by the current generic V2 `PlanItem`.
- The new rule store stores definitions only; it does not migrate legacy date-keyed progress, Quran page progress or closure snapshots.
- Recorded the lossless migration contract and staged sequence in `docs/rebuild/DAILY_PLAN_V1_V2_MIGRATION_GAP_2026-12-13.md`.
- **No migration executed; no real-device preferences read or changed; no V1 key deleted; no closure snapshot rewritten; no V2 read-path switch; no APK/build/CI/device acceptance claimed.**
- Next: extend typed V2 payloads and progress references, then implement dry-run mapping, parity tests, journaled/idempotent migration and verified readback while retaining V1 rollback data.


## Daily Plan V2 typed legacy payload slice — 2026-12-13

- Added platform-neutral `LegacyDailyPlanTaskPayload` to retain V1 task kind/detail, individual and grouped Dhikr IDs, per-member completion references, reminder lead, benefit/source, priority, prayer identity/subtask and schedule-day offset.
- Attached the optional typed payload to V2 `PlanItem`; the rule store now serializes/deserializes it while continuing to force rule-definition completion to zero.
- Added a separate validated `LegacyQuranPageProgress` contract for date-scoped page ranges and visited pages; it is intentionally not stored as part of a recurring rule.
- Added domain tests for metadata preservation through projection, independent completion reset, valid Quran page progress and invalid membership/page rejection.
- Exact-head CI is required. No V1-to-V2 migration, real-device preference access, Quran progress transfer, dashboard read-path switch, APK or device acceptance is claimed. The legacy payload is a compatibility slice, not yet the complete migration adapter.


## 2026-12-13 — Quran Download Center installed-package visibility

- The Installed tab previously showed only the primary `quran_text` package, even when the separate Quran.ws Madinah page package was installed and already usable by the reader.
- Updated `QuranDownloadCenterDialog.kt` to check the verified Madinah page store off the UI thread when the Installed tab opens/refreshes, and display the 604-page `data-v0.7.0` package independently from the Tanzil text package.
- The two package types remain separate: page-package visibility does not imply that the primary text package is installed, and the existing text-package removal action still targets only the text package.
- This is a UI visibility correction only. No package data, download worker, installer, reader routing, or user preferences were changed. A dedicated Madinah package removal action is intentionally not added until worker-cancellation and installer-lock coordination are implemented and tested.
- Commit: `0005f419ae2e6fcc53199baec91599ecbc8276e7`. Exact-head CI has not yet been verified. No APK, device test, merge, or main-branch update is claimed.


## 2026-12-13 — Daily Plan UX design batch
- Added `docs/DAILY_PLAN_UX_DESIGN_SPEC_2026-12-13.md` as the visual/interaction companion to the approved functional target and Issue #126.
- Redesigned `DailyPlanLaunchPanel.kt`: compact responsive hierarchy, tablet three-column cards, phone two-plus-one layout, explicit no-plan state, real progress only when tasks exist, and separate calendar entry.
- Existing callbacks and repositories remain the owners of navigation/data; no counters, prayer records, Quran progress, or closure logic changed.
- This is the landing-surface design batch only. Build/Run/Progress/Calendar dedicated workspaces and V1/V2 daily-progress migration remain open. No CI/build/device validation or merge is claimed.


## 2026-12-13 — Corrected Daily Plan implementation checkpoint

The prior short checkpoint understated already implemented work. This reconciled record supersedes it.

**Existing V1 product path already contains:** selected-date/Today-Tomorrow tasks; automatic legacy adhkar routines and Quran wird generation; adhkar group/member selection and existing counter linkage; per-date Quran page progress; prayer task links and PrayerAccountabilityRepository; reminder/priority handling; weekly summary; closure snapshots and read/corruption safeguards; task editing/reordering and the established Adhkar/Quran/Prayer navigation paths. Do not rebuild these features.

**Shared Adhkar work already implemented in this branch:** versioned personal Dhikr library and local store; manual/external-source authoring; unified “أذكاري”; stable identity and group-tree integration; explicit Mushaf multi-ayah selection/export with exact installed Uthmani text and package provenance. This is global Adhkar infrastructure and is reused by Daily Plan. Personal-record deletion/trash UI and complete reference safeguards remain open.

**New Daily Plan V2 foundations already implemented:** pure rule/projection domain (routine, scheduled, one-off/weekly/biweekly/monthly, date overrides, placement/source-aware deduplication, operational-day resolver); separate versioned DailyPlanRuleStore with corruption protection; typed legacy payload slice on PlanItem and validated Quran page-progress contract.

**Critical integration gap:** the legacy DailyPlanDashboardScreen.kt still owns the live user flow. Direct source inspection confirms it has no call sites/imports for DailyPlanRuleStore, DailyPlanProjectionEngine, OperationalDayResolver or PlanRecurrence. Therefore V2 rules are not yet powering the visible plan. The new landing panel is presentation-only: View points to the existing list below, Progress opens a summary dialog, and Calendar opens a generic date picker. Do not report the four target workspaces complete.

**Migration status:** no V1→V2 migration, dry-run, parity report, journal, Quran page-progress transfer, readback or V2 read-path switch. The typed compatibility payload is only a first schema slice. Keep V1 and closure snapshots untouched.

**Next execution order:** production projection coordinator → complete typed V1 mapping and Quran progress storage → dry-run/parity/journaled migration → Setup → Run → Progress → dedicated Plan Calendar → operational-boundary integration → exact-head CI and acceptance. No APK, Release, merge or device acceptance in this phase.


## 2026-12-13 — Daily Plan V1 compatibility mapping batch
- Added pure `LegacyDailyPlanTaskMapper` for all 17 V1 `DailyTaskKind` values (4 Adhkar, 4 Quran and 9 prayer task kinds (17 total); mapping is exhaustive against the serialized enum). Unknown values fail closed.
- Preserved grouped Dhikr IDs/member completion, task-level completion/target as metadata distinct from V2 completion, prayer identity/subtask, Quran target discriminator/reference, scheduled time, reminders, priority, benefit/source and day offset.
- Expanded rule-store codec and instrumentation round-trip test for the new metadata; added domain tests for all task-kind mappings, grouped completion, Quran/prayer preservation and invalid/unknown inputs.
- This remains a compatibility adapter only: no V1 data was read or migrated, no Quran page progress was transferred, and no dashboard read-path changed.


## 2026-12-13 — Daily Plan projection/progress foundation batch
- Added `DailyPlanDateProgressStore`: versioned, date-keyed Quran visited-page staging persistence with page-range/duplicate validation, corruption fail-closed behavior and closed-date write guard. It does not replace the existing Quran reader progress source and has not received migrated user data.
- Added `DailyPlanProjectionCoordinator`: composes the V2 rule bundle for an open selected date; for a closed date it returns the immutable closure snapshot rather than recomputing from current rules.
- Added instrumentation tests for date isolation, corrupt-data preservation, projection resolution and closed-date immutability.
- Dashboard remains on V1. No V1 progress was copied, no migration journal/dry-run/parity has run, and no UI workspace has been switched to V2.


## 2026-12-13 — Daily Plan read-only migration dry-run
- Added `DailyPlanMigrationDryRun` to enumerate all date keys in the legacy V1 preferences, validate/map task payloads, validate Quran visited-page records, inspect closure state and report per-date counts/errors plus a stable SHA-256 source fingerprint.
- The dry-run is read-only; instrumentation tests verify the source preference values remain byte-for-byte unchanged, repeated fingerprints remain stable, and unknown task kinds are surfaced as errors.
- No V2 migration writes, journal, parity/readback or rollback occurred. V1 remains the production path.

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


## Verified checkpoint — deterministic migration journal domain model — 2026-12-14 08:07 UTC

- **Status: COMPLETE / VERIFIED (domain state-machine slice only).** Exact-head Actions run [#49238039154](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49238039154) passed on `f057751aa73417bc814a2083198701abdfcd980d` at 08:07:27 UTC.
- Both required jobs passed: stable user-provided Debug signing-certificate verification, and Kotlin/unit tests/Android test-source compilation/Lint/Quran source-package validation.
- The optional Debug APK job was **skipped**. No APK or Release artifact was produced.
- Deterministic journal identity, source-fingerprint validation, PREPARED/STAGED/VERIFIED/COMMITTED/ROLLED_BACK transitions, idempotent staging, exact readback verification, interrupted-stage recovery, pre-commit rollback and malformed/drift/mismatch rejection are covered by domain tests.
- Scope limit: this closes only the platform-neutral domain model and tests. Android durable journal persistence, coordinator integration, actual V2 staged writes/readback, restart recovery against persistent storage, rollback integration and V1 byte-for-byte migration proof remain open.
- No fourth progress store: the journal stores metadata/fingerprints only. A shared write lock must coordinate migration with progress edits and day closure across the existing stores.
- PR #124 remains Draft/open/unmerged; V1 remains authoritative; no migration write, V2 live-read switch, APK, device acceptance or merge occurred.
- **Next bounded task:** implement the Android persistent journal adapter using existing app-private persistence, canonical serialization and SHA-256; prove round-trip, corruption/version fail-closed behavior and deterministic record identity. Do not start live migration until coordinator/readback/recovery tests pass.



## Verified checkpoint — date-scoped achievement and closure integrity — 2026-12-15

- Exact-head CI run [#3057](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49513531399) passed on `e393eff99f977cf7256265e8f3a22491d5010a2c`: Kotlin/unit tests, Android test-source compilation, Lint, Quran source-package validation and stable Debug-keystore verification succeeded. The APK job was skipped; no APK/Release artifact was produced.
- The date-scoped Dhikr ledger is connected to the Daily Plan session in MainActivity: session open reads the selected operational date; session count changes persist through `DailyPlanDhikrProgressStore.apply(SET)` with unique event IDs; session state updates only after persistence succeeds.
- `DailyPlanAchievementRepository.aggregateCurrent` reads the same date ledger, rejects non-current operational dates, and does not supply a live summary when an immutable closure exists. Historical periods load immutable closure snapshots.
- Grouped closure scoring expands unique canonical Dhikr IDs into per-member PlanItems, uses each member's repetition target, falls back to target 1 when a grouped member has no configured target, and clamps scored count to target. Repeated canonical IDs across groups contribute once to axis scoring.
- Existing JVM tests cover unequal targets (4/7), current-day ledger projection, historical/global-counter isolation, archive precedence, date guards and grouped member snapshots. Additional regression tests for missing-target fallback/count clamping and overlapping groups were authored in the current batch; they are **pending exact-head CI**.
- No V2 activation, migration writes, device acceptance, APK, Release or merge. PR #124 remains Draft/open; V1 remains the authoritative plan/task source. Version `0.3.0-dev`, build `10`.
- Next closed gate: exact-head CI for the two new grouped-scoring regression tests. If green, close this scoring/ledger integrity slice and proceed to calendar-month projection and date-specific achievement markers. Do not wire new UI until ledger/archive semantics are verified.


## 2026-12-15 — Month calendar domain slice (implementation pending CI)
- Exact-head CI #3058 passed on `c670704375aac1d5d1192439f4c98b4b24eef4c3`; Kotlin/tests, Android test compilation, lint, Quran validation and stable Debug signing verification passed. APK job was skipped.
- Added a platform-neutral month calendar projection contract and JVM regression tests for Gregorian month coverage, Hijri labels, selected-date stability, historical closure/unavailable states, today-only live ledger, and future planned-only markers.
- The domain engine requires the caller to supply operationalToday from the configured resolver; it does not infer the operational date from the device clock.
- This is not yet a verified milestone: exact-head CI for the new files is pending. Android data adapter and UI wiring remain separate tasks.
- V1 remains authoritative. No migration writes, V2 activation, APK, Release, device acceptance, version/build change, or merge.


## 2026-12-15 — Calendar source adapter added (CI pending)
- Exact-head CI #3058 passed on calendar-domain foundation commit `c9bbb216de5de923a542c8e8cb3a9d3f1d6fb557` (run [49544908994](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49544908994)); APK job skipped.
- Refined calendar progress semantics to `recordedItemCount` (not "completed" count), matching the closure archive's recorded-item metric.
- Added `DailyPlanMonthCalendarDataSource`: historical dates read immutable closure snapshots only; missing snapshots are unavailable; current date is delegated to an explicit live provider; future dates are delegated to an explicit V1 schedule provider.
- The adapter intentionally does not read V2 rules or migration staging. Concrete V1 providers are not wired yet; do not claim end-to-end calendar data integration.
- Exact-head CI for this adapter and the refined domain/tests is pending. No UI wiring, V2 activation, migration writes, APK, Release, device acceptance, version/build change, or merge.


## 2026-12-15 — Calendar adapter source-boundary tests (CI pending)
- Added Android instrumentation tests proving historical closure data wins, missing history stays unavailable, only operational today invokes the live provider, and future dates invoke the future-plan provider without progress markers.
- Added a fail-closed regression: a corrupt historical closure must throw and preserve the original stored payload; it must not be downgraded to "unavailable".
- The source adapter still requires concrete V1 provider implementations before end-to-end integration. No V2 reads, UI wiring, APK or merge.


## 2026-12-15 — Concrete V1 calendar providers (implementation batch)
- Exact-head CI #3061 passed on `75380e4d9e4cb49814b10c1c94786fc8a3ab2690` ([run 49548801007](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49548801007)); stable Debug keystore verification, Kotlin/unit tests, Android test compilation, lint, and Quran source-package validation succeeded. APK job skipped.
- Added `DailyPlanV1CalendarProviders`: live today reads V1 plan, date-scoped Dhikr ledger, Quran page progress, and prayer accountability, then reuses `DailyPlanClosureCoordinator.createSnapshot` for metric parity without writing a closure.
- Future projection is read-only, combines persisted V1 tasks with generated adhkar defaults, includes legacy Quran recurrence only for tomorrow, and exposes planned counts only. It never reads future progress.
- This provider batch is authored but awaits exact-head CI and dedicated provider integration tests. Calendar UI is still not wired. V1 remains authoritative; no APK, Release, V2 activation, version/build change, or merge.


## 2026-12-15 — Monthly calendar dashboard integration (CI pending)
- Exact-head CI #3063 passed on provider commit `b8d83d73b73c4787d14638998dd49151796fc23b` ([run 49553884307](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49553884307)); Kotlin/unit tests, Android test compilation, Debug/Release compilation and lint, Quran source validation, and stable Debug-keystore verification passed. APK job skipped.
- Added the month calendar dialog to the Daily Plan dashboard. It navigates months, selects a date, and displays date-source-specific metrics: immutable historical closure, today's live progress, unavailable history, and future planned-only counts. Selecting a day opens the existing selected-date dashboard flow.
- Corrected future planned-item counting to count unique Dhikr members and non-Dhikr tasks without inventing six implicit prayer items. Added focused Android tests for both cases.
- Today's provider now overlays active in-memory Dhikr session counts on the persisted daily ledger when the session date matches operational today.
- Latest code head `fc24d500981809de35585928b390d4c1dd6a926d`; exact-head CI #3065 is pending (run `49564849951`). No UI/device acceptance is claimed until it passes. No APK, Release, V2 activation, version/build change, or merge.

## 2026-12-15 — Quran reader redesign audit
- The user's screenshot identifies a persistent bottom-navigation overlap, oversized reader header, excessive fixed UI, and missing usable page-swipe behavior in the installed APK.
- The approved redesign contract is documented at `docs/rebuild/QURAN_READER_REDESIGN_SPEC_2026-12-15.md`, using Madar Software's Madinah Mushaf app as the interaction reference while retaining Azkar's own visual identity.
- Current source audit: immersive mode is manually activated; bottom navigation is hidden only while immersive mode is true; the inspected Madinah page-surface pointer input does not implement horizontal page turning. The share renderer already has a single-ayah 1080x1920 Story template; multi-ayah export, full customization editor and save-to-device flow remain outstanding.
- Actual Figma screen authoring is blocked by the Figma MCP Starter-plan rate limit; design is not complete. No Quran reader code changed in this documentation batch.
- PR #124 remains draft/open/unmerged. No V2 activation, version/build change, APK, or device acceptance is claimed.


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

## 2026-12-16 — Native V2 Quran target model added; verification pending

- Current active work remains on `rebuild/clean-application-2026-12-11` and PR #124. `main` and V1 remain untouched.
- Native `QuranPlanTarget` metadata is now part of `PlanItem`; the existing V2 rule store persists it additively and can derive it from older legacy payloads on Quran-axis items.
- Legacy mapper, V2 preview, and reader launch now prefer native metadata. Missing/blank references still fail closed.
- Added mapper and rule-store round-trip assertions. No CI run for the exact latest head has yet been confirmed; no APK or device acceptance is claimed.
- Next gate: run exact-head CI, fix any compile/test failures, then support native target entry in V2 authoring and validate the reader cycle on device.


## Prayer Axis — approved requirements and first implementation slice (2026-12-17)

- User approved the Prayer Axis scope: default routine categories include the five obligatory prayers, applicable Rawatib, adhan response/dua, Duha, Qiyam, Shaf/Witr and post-prayer adhkar; settings must allow each category/item to be shown/hidden or enabled/disabled.
- User approved custom one-time and recurring prayer goals, including rakaat counts and optional Surah/ayah targets.
- User approved pre-prayer notification at 15 minutes by default; accountability reminders at +30/+60/+120 minutes, stopping on a recorded outcome or the next prayer; post-prayer adhkar reminders starting after a recorded prayer with a 30-minute first delay and stopping on completion or the next prayer.
- Added `docs/daily-plan/PRAYER_AXIS_SPEC.md` and linked the approved requirements into the V2 product spec and execution tracker.
- First code slice: `PrayerAutomationPreferences.reminderMinutesBefore` and the missing-preference fallback now default to 15. Existing explicit preference values are preserved.
- Added a pure domain reminder timing resolver for +30/+60/+120-minute accountability reminders, with filtering for past events, recorded outcomes and the next-prayer boundary; added unit tests and a repository default test.
- **Not yet implemented:** Android alarm wiring for the 30/60/120 sequence; post-prayer adhkar reminder timestamps/cadence; V2 prayer defaults/editor/view/achievement; lossless V1 prayer subtask mapping. Exact-head CI is required before claiming the code slice verified.
- PR #124 remains Draft/unmerged; `main`, package ID, signing identity, VERSION and BUILD_NUMBER unchanged. No APK or device migration.


## Prayer axis — compatibility inventory and V2 default template (2026-12-17)

- Audited V1 DailyTaskKind: PRAYER_FARD, PRAYER_ADHAN_RESPONSE, PRAYER_WASILA_DUA, PRAYER_FIRST_JAMAAH, PRAYER_RAWATIB_BEFORE, PRAYER_RAWATIB_AFTER, PRAYER_POST_ADHKAR, PRAYER_QIYAM, PRAYER_SHAF_WITR.
- Audited V1 prayer accountability fields: outcome/missed reason/makeup, Rawatib before/after counts, additional Nawafil rakaat, adhan response, dua after adhan, first-Jamaah and post-prayer adhkar; NightPrayerRecord stores Qiyam and Shaf/Witr rakaat.
- V2 legacy mapping preserves the original task kind, prayerName/prayerSubtask, target and other task metadata. Duha is absent from V1 and is specified as a V2-native default/custom item.
- Added PrayerRoutineDefaults.kt: 28 stable default entries with Rawatib targets sourced from existing FardPrayer values; all approved categories and per-prayer visibility/enablement default on. This is a domain contract only, not yet stored or projected into the daily plan.
- The pre-prayer default is 15 minutes; explicit existing preferences are preserved. The pure accountability reminder schedule is 30/60/120 minutes with outcome/next-prayer filtering.
- Current exact-head CI must be checked before claiming compilation/tests. No runtime scheduler integration, V2 production activation, migration, APK, or merge.


## Prayer axis — persisted settings checkpoint (2026-12-17)

- Added `SharedPreferencesPrayerRoutinePreferencesRepository` for the approved default prayer routine settings.
- Stores category-level and per-prayer visibility separately from enablement; new installs default all approved items on.
- Strict schema validation protects existing preferences from accidental overwrite; corrupt or unsupported data fails closed.
- Added Android instrumentation tests for defaults, independent toggle round-trip and corruption preservation.
- Current PR head: `c078e2b2cf6ea3f711684a88eb33c1074ebaf0c9`; exact-head workflow run #3270 is pending. No test/compile pass is claimed yet.
- Still open: connect settings to V2 default rule projection and UI; implement prayer-specific V2 metadata/editor/view/history; wire reminder alarms and post-prayer adhkar timestamps; device acceptance.


## Prayer axis — V2 rule-seeding checkpoint (2026-12-17)

- Current implementation commit: `bd8822ffa27c6c8bf75cd98578278dbe71e2850a`.
- Added `DailyPlanPrayerRoutineRepository.ensureDefaults(date)` to create the approved 28 default daily rules in the V2 rule store, with stable IDs and Rawatib rakaat targets.
- Seeding honors saved enabled preferences; category/prayer visibility remains a separate presentation concern.
- Repeat calls are idempotent; a partial/unknown default set fails closed; seeding is blocked for closed dates. No V1 mutation.
- Android instrumentation tests added. Exact-head Actions run has not yet appeared in the workflow-run query; compilation and tests are not claimed as passing.
- Remaining: versioned preference changes for open/future dates, display visibility filtering, Prayer custom-goal editor, View/Achievement integration, alarm wiring, post-prayer adhkar timing.


## Latest verification follow-up
- Numeric prayer-goal progress was added in commit `d69ee98` (date-scoped completed units, bounded by target, and backward-compatible progress schema).
- CI run [50047560830](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50047560830) verified Quran source packaging and stable signing, but Kotlin compilation failed because the Compose preview smart-cast a nullable cross-module `PrayerPlanGoal` property.
- Fixed by capturing `item.prayerGoal` into a local value before branching in commit `cf49af5`. Re-verification is required; do not treat numeric progress as CI-approved until that run passes.


## Latest V2 Prayer progress checkpoint — 2026-12-17

- Commit `d69ee98` added date-scoped bounded numeric task progress (`completedUnits`) and schema-4 encoding with backward-compatible schema-2/3 decoding; the V2 preview renders typed prayer rakaat goals with +/− controls.
- Commit `cf49af5` fixes a Kotlin nullable cross-module smart-cast issue by capturing `item.prayerGoal` locally before branching.
- Current PR head: `63c275c8ab2555124992994ebfb53fee1b2a6852`. Workflow [50048848482](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50048848482) is testing code commit `cf49af5`; stable Debug keystore verification passed, Kotlin/tests/lint is still running. Latest head workflow [50048913944](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50048913944) is queued for `63c275c`.
- Audit boundary: V1 `DailyPlanAchievementRepository` and `DailyPlanClosureCoordinator` are not V2-compatible; they read legacy task/counter/Quran/prayer-accountability sources and cannot freeze V2 projection IDs or V2 date progress. Do not wire them into V2.
- Next: implement a V2 date read model, then a V2 immutable closure snapshot/coordinator, then V2 achievement aggregation and the separate View/Achievement screens. Closed dates must read only frozen V2 snapshots; open dates may project current rules + date progress. Preserve the existing V1 closure schema and behavior.
- PR #124 remains Draft/unmerged; `main` unchanged. No APK, migration, production activation, or device acceptance.



## V1→V2 migration audit — corrected status (2026-12-17)

A partial V1→V2 bridge already exists on this branch; this supersedes earlier notes that described migration as entirely unimplemented:
- `LegacyDailyPlanTaskMapper` maps 17 V1 task kinds and retains grouped Dhikr membership/completion references, prayer identity/subtask, Quran target metadata, schedule/reminder/source metadata. Task completion is kept out of reusable V2 rule definitions and transferred separately as date-scoped progress.
- `DailyPlanMigrationDryRun` is read-only and fingerprints source data per date.
- `DailyPlanMigrationCoordinator.stageAndVerifyAll()` stages V1 task overrides and Quran/task progress under migration-scoped keys, checks source stability, reads the staged values back, and records a verified fingerprint. Tests assert V1 source values remain unchanged. The coordinator currently stages/verifies; no production cutover is performed.
- `DailyPlanVerifiedMigrationReader` checks current V1 source fingerprint + verified journal + staged fingerprint before returning a V2 projection; otherwise it returns `LegacyFallback`.
- The reader is instantiated by the production dashboard code but called only when the explicit `v2PreviewEnabled` toggle is true. Thus the existing dashboard remains V1-authoritative and the V2 path is preview-only/off by default.
- Known gaps: prayer-day records cause explicit V1 fallback; V1 closed snapshots are returned as legacy immutable closure records rather than migrated V2 closure archives; V2 Achievement/history is not bridged; no production read-path switch or migration commit/cutover.

**Do not rebuild the bridge from scratch.** Continue from these existing components and close the missing data domains and acceptance gates before any production activation.

## 2026-12-17 — Latest migration work checkpoint
- Added `docs/daily-plan/V1_V2_PRAYER_MIGRATION_PROTOCOL.md` on the active rebuild branch.
- The protocol preserves the complete typed V1 prayer-accountability day as an independent migration payload; it explicitly forbids flattening outcomes, missed reasons, makeup, Rawatib, Adhan/dua, Jamaah, post-prayer adhkar, Nawafil, Qiyam, and Shaf/Witr into generic task completion.
- This is a design/contract checkpoint, not code migration. Prayer dates still fall back to V1 until staged storage, fingerprint/readback, and recovery tests are implemented.
- V1 remains authoritative; PR #124 remains Draft/unmerged. No APK produced.

## 2026-12-17 — Typed prayer migration integration checkpoint
The typed prayer migration stage is now connected to the existing V1→V2 migration bridge:
- V1 dry-run reads the full `PrayerAccountabilityDay` only when a persisted day key exists.
- A separate migration-scoped SharedPreferences store holds the typed day; it does not write the V1 prayer repository or live V2 progress ledger.
- The staged fingerprint includes all per-prayer fields and night-prayer counts. When prayer is absent, the old fingerprint byte sequence is unchanged.
- The coordinator stages and reads back the prayer payload, explicitly compares the typed canonical value with V1, and removes only the current migration's prayer stage on safe rollback.
- The verified reader rejects absent or tampered stages and exposes verified prayer data separately on the open V2 read model.
- Instrumentation test source was added for full-field parity, read projection, tamper rejection, and V1 preservation.
**Status: implementation present, exact-head CI pending.** V1 remains authoritative. No production read switch, closure archive migration, Achievement cutover, APK, or merge.

## V2 Closure / Achievement checkpoint — 2026-12-17
- Implementation branch: `work/v2-closure-archive-audit-2026-12-17`.
- Added live typed V2 prayer progress, closure coordinator, immutable archive composition, V2 Achievement aggregation, and V2 closed-date resolution.
- The V2 archive preserves projection identity, placement, item targets/metadata, date progress, adhkar event/count ledger, and full typed prayer payload. SHA-256 is checked on read.
- V2 archive marker shares the existing closure preferences file; the common open-date gate rejects V1-closed and V2-closed dates.
- Exact-head CI is pending. V1 remains production-authoritative; no merge, APK, package/signing change, or V2 production switch.

### Latest V2 closure refinements
- Progress scoring reads the same stable `projectionId` used by the V2 preview and Quran reader, preventing silent zero-progress archives caused by source-ID mismatches.
- Adhkar member checkmarks, typed Fard/Rawatib/adhan/dua/post-prayer/night prayer records, and custom numeric prayer goals have axis-specific scoring.
- MISSED and NOT_YET Fard outcomes do not count as completed.
- Instrumentation now includes concurrent close/write serialization, V1/V2 closure conflict, changed archive retry rejection, live Achievement, and immutable archived Achievement.
- Latest exact-head verification is pending; no merge, APK, or V2 production activation.

### V2 closed-day presentation
The immutable V2 archive now flows through `DailyPlanDateResolution.ClosedV2`, `DailyPlanDashboardSource.ClosedV2`, and `DailyPlanDashboardV2Presentation.ClosedV2`. The opt-in preview renders the frozen totals and score without edit controls. Source and presentation adapter tests cover exact snapshot retention. Full destination navigation and device acceptance remain open; V1 remains production-authoritative.


## 2026-12-17 — V2 closure data-layer status correction

The V2 closure and Achievement data layer is implemented on work/v2-closure-archive-audit-2026-12-17: typed live prayer progress, immutable V2 archive with SHA-256, shared close/write boundary, projection-scoped axis scoring, V2 Achievement aggregation, V2-closed date resolution and read-only closed-day preview presentation. The expanded instrumentation source covers concurrency, archive corruption/digest, V1/V2 conflicts, changed retries, typed prayer scoring, and Achievement.

Verification:
- CI [#50067735268](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50067735268) passed on 824291c66fa97f2f813054cc14ed61568296fd3b for stable Debug certificate, Quran source package, Kotlin/unit tests, Android test compilation and lint. APK build was skipped.
- Exact-head CI [#50070665013](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50070665013) is pending for c3e90b28c84d311417033a2bd5b2c2fad997aba4.

This closes the data-layer implementation slice, not V2 product acceptance. Full Create/View/Achievement navigation, prayer alarm runtime integration, V1→V2 historical parity/recovery, and Huawei/phone device acceptance remain open. V1 remains authoritative. PR #128 is Draft/open; PR #124 remains separate and unmerged. No APK or production activation.


## 2026-12-17 — V2 closure exact-head correction
- Verified on `work/v2-closure-archive-audit-2026-12-17`: live typed prayer ledger, V2 immutable archive, shared close/write lock, SHA-256 validation, V2 Achievement aggregator, closed-day resolution and read-only preview presentation exist in code.
- CI run #50071212824 failed only at Android instrumentation Kotlin compilation because the migration test omitted the import for `PrayerAccountabilityCanonical`; source log identified unresolved references at lines 150–161.
- Fix committed as `dbd057691738e6b5d41fc6bc93b32882eefae1d1`; tracker correction committed as `5ba8a7b251112d877dec871adaf89a366d9c63bd`. Exact-head CI must verify the corrected tree.
- Product status remains incomplete: Create/View/Achievement destination navigation, real-device acceptance, reminder runtime integration and V1→V2 history parity/recovery remain open. V1 remains production-authoritative. No APK or merge.


## 2026-12-17 — Confirmed V2 closure UI
- Added a user-confirmed close action to the gated V2 preview. It is disabled until approved prayer defaults for the selected date are initialized; successful close reloads the selected date into the immutable read-only state.
- Changelog and task tracker updated.
- PR #128 remains Draft/open against the rebuild branch. Exact-head CI #50075786246 is pending after the superseded run was cancelled. No APK, merge, or production V2 activation.


## 2026-12-18 — Daily Plan V2 Calendar implementation checkpoint
- The month calendar is wired into the opt-in V2 destination rather than reusing the V1 calendar provider.
- Calendar date selection changes the V2 dashboard's selected date; month paging does not mutate the selected plan date until a day is tapped.
- V2 facts are source-gated: immutable V2 archive for past dates, lock-consistent V2 preview for today, V2 projection count for future dates. Missing V2 evidence is rendered as unavailable.
- Gregorian and estimated Hijri day labels are shown; the domain contract retains bounded Hijri adjustment support. The screen currently uses the default zero-day offset pending connection to the existing user adjustment setting.
- The prior CI failure in `DailyPlanV2ProgressControlsTest` was addressed by using `assertIsDisplayed` instead of the unresolved `assertExists` import.
- Exact-head CI and device acceptance are pending. V1 remains authoritative; PR #124 remains Draft/open/unmerged. No APK, migration, cutover, or package/signing/version change.

## 2026-12-19 — Figma screenshot audit carried into rebuild source of truth
- Transferred `docs/FIGMA_VISUAL_AUDIT_2026-12-13.md` from the former PR #127 documentation branch.
- The audit records the nine screens visible in the supplied composite, maps them to native Compose landmarks, and explicitly separates screenshot observations from unverified Figma variables/components.
- Figma MCP source-layer extraction remains a separate pending task; the audit is not represented as a completed editable Figma export.
- PR #127's unique audit document is now present on the rebuild line; the old PR can be closed as superseded after confirming the transferred file.


## 2026-12-19 — Quran source links and download actions (verification pending)

- Added a Download Center action that downloads the Quranics word-segment archive to the public Downloads folder: `quranics-words-v5-20261125.zip`. The source states 77k word segments, four-language glosses, CC BY 4.0 for the glosses, and GPL for morphology. This file is NOT yet imported or installed in Azkar; no difficult-word color coverage is claimed.
- Added links to QUL Arabic Tafsir Muyassar and Tafsir As-Saadi resource pages (JSON/SQLite choices), and to the QUL recitation library. The QUL JSON grouping format differs from Azkar's `entries[]` package format; no offline tafsir install is claimed.
- Added a reader DownloadManager action for the currently selected reciter's current surah MP3 to Downloads. This is a public Downloads file, not an Azkar private/offline audio package.
- Added `docs/quran/OPEN_CONTENT_AND_DESIGN_SOURCES_2026-12-19.md` with source/license decisions and CC0/Apache visual resources. No third-party vector asset has yet been imported into the app or Figma.
- Build/CI for these exact source changes is pending at the latest Actions run; no device acceptance is claimed.



## 2026-12-19 — Offline difficult-word package generated and wired (CI pending)

- Generated and published `quranics-hafs-word-meanings-v5.zip` on `quran-content`: SHA-256 `00b85ff2e15ca2447a6019c96d3e6e7adeff49a0b5ccad2cc34af77bca82b829`, 889,638 bytes. Package version: `1.1+quranics-v5-20261125`.
- Source audit: 6,232 of 6,236 ayahs aligned; 77,383 word positions checked; 76,524 have Arabic glosses; 17,769 low-frequency word occurrences selected (same exact word form appears no more than twice). Four ayahs with different word segmentation and two orthographic word positions are intentionally excluded to avoid wrong coloring.
- GPL morphology columns are excluded from the generated app package; Arabic glosses and word references are attributed to Quranics under CC BY 4.0.
- Added a pinned-SHA WorkManager installer using `QuranOfflinePackageRepository.install`, so the package replaces the active Hafs package atomically and the reader automatically uses its word meanings. Exact-head Android CI is pending; no device acceptance is claimed yet.
- QUL Arabic tafsir resource pages and recitation library are linked. Tafsir offline install/reader lookup is not implemented yet. Reciter surah download saves to public Downloads; offline private-library installation is not claimed.
- Free design alternatives are registered in `docs/quran/OPEN_CONTENT_AND_DESIGN_SOURCES_2026-12-19.md` (CC0 SVG and Apache 2.0 icon sources). Figma remains blocked by the connected Starter limit; no editable Figma file is claimed.



## 2026-12-19 — Offline tafsir integration added (CI pending)

- Built and published the complete QuranEnc Al-Muyassar offline package: `quran-content/tafsir-al-muyassar-v1.0.1.zip`; 6,236 ayahs, source version 1.0.1, 582,039 bytes, SHA-256 `8065d91d7ba4d054791481731a13c8c2bcd26f4a1fa00868eaef22f0eb3ffe20`.
- Source: QuranEnc.com, official reuse terms `https://quranenc.com/en/home/api/terms`. Original commentary and footnotes are preserved; app stores the decoded package atomically in private storage and renders commentary offline by ayah.
- Added a pinned-SHA WorkManager downloader/installer and Download Center UI card. QUL Saadi and other editions remain external links only until their individual adapters and offline installers are implemented.
- Word-meaning package remains active candidate: 17,769 low-frequency word occurrences with exact Hafs offsets, excluding four segmentation-exception ayahs and two orthographic exceptions.
- Reciter download saves the selected surah to Downloads; no full reciter library has been copied into private app storage.
- Build 12 exact-head Android CI and device acceptance remain pending. Figma editable layers remain blocked; CC0/Apache source alternatives are documented, not yet imported as a complete design file.



## 2026-12-19 — CI verification trigger repair (PR #140)
- Removed the `[build]` commit-message condition from the `verify` job so ordinary pushes execute Kotlin/unit tests, Android test compilation and lint instead of being skipped.
- APK creation remains separately gated by manual dispatch or explicit `[build]` push; this repair does not request or produce an APK.
- PR #140 is open and unmerged. Exact PR-head workflow result is pending; no verification pass is claimed.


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


## 2026-12-19 — Consolidated Azkar V2 open-workstreams correction

This entry supersedes the earlier 2026-12-19 notes below where they say that tafsir installers, difficult-word installation, or the full reciter library do not exist. Those older entries describe earlier intermediate commits, not the current mainline.

- Active implementation PRs: #151 share studio, #152 editable Emerald Sanctuary SVG/Figma handoff, #153 resumable full reciter library, #155 offline tafsir/difficult-word entry points, #156 V2 Achievement/date integrity + daily-plan outer-shell visual correction, #157 transient Maven CI retry, and #158 unified Hijri offset preferences. PR #150 is superseded by #153. Exact heads, CI runs, and remaining acceptance gates are tracked in docs/EXECUTION_CHECKPOINT_2026-12-19.md.
- Offline tafsir: five in-app packages/installers now exist (Muyassar, Saadi, Tabari, Baghawi, Ibn Kathir book #331). Three Quranpedia editions cover 6,236/6,236 ayahs; Ibn Kathir #331 covers 6,228/6,236 with eight explicit gaps. The separate book #136 dump has 6,057 records and is not the installed edition. #155 repairs direct reader entry points, metered-network policy, cancellation cleanup, and the #331 coverage floor. CI and device/airplane-mode acceptance remain open.
- Difficult words: the installed candidate is the separate Tanzil Hafs Uthmani v1.1 + Quranics v5 package, not the Quranpedia meanings dump. It uses exact QVP word keys and UTF-16 offsets validated against unchanged ayah text; 6,232 ayahs, 76,524 glosses and 17,769 rare-word highlights are reported, with four segmentation-exception ayahs and two orthographic exceptions deliberately excluded. #155 repairs the direct in-app installer route and cancellation cleanup. Device highlighting acceptance remains open.
- Reciters: #153 implements a private sequential library using exact per-reciter timed-surah coverage, validated range/resume behavior, timing verification, and recovery-safe storage. The recitation adapter has been migrated to MP3Quran API v4 using stable recitation codes and published surah coverage; exact-head Android verification and physical playback acceptance remain open. Exact-head Android verification is pending; physical playback acceptance remains open.
- Share studio: #151 implements per-ayah attribution, optional translation/tafsir, multi-card rendering and batch captions. Exact-head quality checks passed; emulator instrumentation is running; real share-target/device acceptance remains open.
- Figma: #152 commits editable SVG boards/tokens and native vector assets. The actual SVG payload import into the Figma canvas is not verified; the connected write operation hit a connector call limit. Do not describe the Figma canvas as complete.
- Daily Plan V2: the home action routes to V2, not the legacy statistics plan. The V2 archive/read model already exists; #156 hardens the existing repository in DailyPlanV2ClosureCoordinator.kt (no duplicate class), prevents historical live-preview reconstruction, validates archived axes/overall score, and blends the V2 page shell into the app background. PrayerDashboardScreen currently has no explicit gray border: its glass surfaces use borderWidth = 0.dp; physical visual confirmation remains open. V1 remains production-authoritative; no production cutover.
- CI: #157 adds bounded retry for transient Maven 429/5xx resolution failures. Do not treat a source PR, source-collector success, Kotlin compile, or emulator smoke as physical-device acceptance.
- Branch audit: recent settings/Wird, Quran source-assets, CSV importer, CI-trigger and V11 audit branches were compared with main; their useful changes are already present or their versions are stale. Do not merge those branches wholesale.
- No distributable APK has been produced in this workstream. Preserve package identity, signing certificate and approved icon; build only after verified merges and release gates.


## 2026-12-19 — Remaining V2 product backlog after the active PR batch

The following are genuine roadmap items beyond PRs #151–#157; they are not included in the current implementation batch and must not be reported as complete:

- Daily Plan V2 workspaces: current source already exposes CREATE, VIEW, ACHIEVEMENT and Calendar; the V2 Quran plan launch carries the exact projection/session context, records page progress and returns to the originating date/projection. Remaining acceptance is on-device authoring, open/read/return/reopen and progress verification, plus complete V1→V2 historical migration parity before any production cutover.
- Prayer axis runtime: the typed V2 prayer-goal/progress model and dashboard exist, but recurring reminder scheduling, per-category enable/visibility settings, custom prayer-goal editing and post-prayer adhkar reminder integration still require a closed implementation and tests.
- Hijri calendar: the separate Hijri occasions screen supports a persisted manual ±2-day offset. PR #158 unifies the legacy MainActivity key with IslamicCalendarPreferencesStore, migrates the existing value once and reports corrupt persisted values. A selectable moon-sighting authority/calculation method remains open before calling the calendar path complete.
- Personal Dhikr library: create/edit, notes, exact Quran-source provenance, group placement and repetition-target integration exist. Safe trash/restore/permanent-delete reference guards and personal favorites integration remain open; do not add destructive deletion without checking group and plan references.
- V2 Quran target authoring: the reader launch/session/progress bridge exists in source; finish native target authoring/editing, return-state/device acceptance and historical projection consistency.

These are the next closed workstreams after the current PR/CI batch. Preserve V1 as production authority until the migration and rollback gates pass.


## 2026-12-19 — Status correction after mainline refresh

- PR #151 is merged. PR #152 is closed unmerged; SVG sources remain a handoff, while the actual Figma canvas is not verified.
- PR #153 now uses the MP3Quran API v4 adapter with stable recitation codes and published surah coverage. Its latest exact-head Android workflow is pending; physical playback remains unverified.
- PR #154–#158 status and current exact-head CI evidence are maintained in `docs/EXECUTION_CHECKPOINT_2026-12-19.md`; emulator startup failures are recorded separately from app-test failures.
- V1 remains production-authoritative; no release APK or V2 production cutover is claimed.


## 2026-12-20 — Explicit release acceptance: Mushaf focus/frame and Quran interactions (OPEN)

The next Build 13 APK must include the complete accepted visual and interaction behavior below; no partial “background-only” implementation qualifies:
- Focus reading is landscape and uses the full available screen for the Mushaf. Header/footer are compact, with page number and Surah/Juz metadata kept readable.
- The chosen ornamental frame is visible immediately in focus mode when a frame is selected. The frame encloses the page and page-number area/medallion as one composition.
- Pinch zoom scales the page and ornament together and exposes the frame details clearly; no clipping, text obstruction or distortion.
- Frame selection/style/color/opacity/thickness must affect the rendered frame and persist.
- Difficult-word highlighting colors the actual Arabic word glyphs; selected ayahs are clearly highlighted.
- Selection toolbar actions (copy/text/share/image/download recovery) remain functional and preserve selection where package installation is needed.
- Daily Plan changes must save and read back correctly, with date navigation and progress verified.

Status: requirements recorded; implementation and visual/device acceptance are not yet proven. Existing geometric canvas behind a white Mushaf page is not evidence that the ornamental frame requirement is complete. PR #174 remains open/unmerged; no Build 13 APK is claimed.


---

## 2026-12-21 — Design source audit and archive

- [x] Compare all available Penpot/Figma handoff variants and branch histories against the current `main` source.
- [x] Confirm the canonical Penpot screen board, component library and semantic tokens on `main` are byte-identical (same Git blob SHAs) to the latest `design/penpot-assets-current-main-2026-12-19` branch assets.
- [x] Reject older `penpot-assets-mainline` and `azkar-v2-penpot-handoff` variants; they have older hashes and inconsistent Mushaf paper token history.
- [x] Pin canonical design paths, hashes, merge history, and no-substitution rules in `docs/design/DESIGN_SOURCE_OF_TRUTH.md`.
- [x] Preserve the superseded Figma-era README/SVG under `archive/design/legacy-figma/` rather than deleting them.
- [x] Close PR #177 without merging; its fallback palette/background change is not the Penpot implementation and is not an approved source.
- [ ] Continue full Penpot-to-Compose mapping and screen-level visual acceptance. No automated tests, emulator or APK for this audit.


## 2026-12-21 — Adhkar shelf system Back navigation fix (SOURCE PATCHED, NOT RUNTIME-VERIFIED)

- User-reported defect: pressing Android system Back while browsing Adhkar opened from the home screen exits/closes the app instead of navigating back within the shelf.
- Patched `MainActivity.kt` to give the Adhkar browse route an explicit system `BackHandler`: level 2 returns to level 1, level 1 returns to level 0, and daily-plan/prayer sessions return to their owning screen while preserving their session state.
- The existing top-bar back behavior remains unchanged. Patch is on `fix/adhkar-shelf-system-back-2026-12-21` pending PR review/merge.
- No emulator, automated tests, APK or device validation were run, per user instruction. Do not claim runtime verification.


## 2026-12-21 — Mushaf portrait/frame and Daily Plan wird grouping (in progress)

- Follow-up branch: `fix/mushaf-portrait-and-daily-wird-groups-2026-12-21`, based on main at `5b73f874da145d79d3f46dfd339835333d95922d`.
- Mushaf entry now requests portrait orientation regardless of a previously saved landscape preference; the settings copy/switch reflects the portrait-only behavior.
- The text-reader ornamental frame is disabled while Madinah image pages are active, because that branch renders its own frame. This prevents the two frame layers from stacking over the page.
- Daily Plan V2 morning/evening placement headings are now `أوراد الصباح` and `أوراد المساء`; each placement is wrapped in a first-class group surface while retaining per-item progress and management controls.
- The two unidentified square controls reported below the screen remain pending visual identification; do not remove or reinterpret them without the user's screenshot.
- Build/device acceptance is pending. No APK build or emulator run is claimed for this branch.


## 2026-12-21 — Mushaf frame/settings, V2 group rendering, additive V11 selection

- Follow-up branch: `fix/mushaf-settings-plan-group-selection-2026-12-21`, based on main at `5b1beb2a97c130414e4785a2700339fabb5cc6f6`.
- Mushaf ornamental frames are disabled in both the text-page and Madinah-image render paths. The frame-customization menu entry is removed.
- Mushaf settings are reachable from the reader menu through a direct `إعدادات المصحف` entry; when reader chrome is hidden, a persistent settings shortcut restores the toolbar and opens the menu.
- Daily Plan V2 now receives the app's canonical displayed adhkar and accessibility preferences, and renders each saved V11 dhikr through the same shared `DailyPlanDhikrCard` / `DhikrCard` component used by ordinary adhkar reading. V2 date-scoped repetition and completion ledgers remain the source of progress.
- When reopening the V11 picker to add more adhkar, placements already saved on the selected date are prechecked. Save filters out already-saved placement IDs and appends only new selections; if no new selection exists, the dialog explains that existing ✓ entries are already saved rather than surfacing a generic save failure.
- No build or device verification has been run on this branch yet. Build APK only after merge; no emulator requested.


## 2026-12-21 — Daily Plan full-screen adhkar and Mushaf menu recovery (SOURCE PATCHED, BUILD PENDING)

- Follow-up branch: `fix/daily-plan-fullscreen-adhkar-and-mushaf-menu-2026-12-21`.
- Daily Plan V2 placement groups now expose `عرض الأذكار` for morning/evening groups and open their date-scoped members in the ordinary Adhkar reader route. The reader uses the group title, full available width, and existing group controls (undo/history, focus mode, appearance and repetition tools); returning restores the V2 Daily Plan screen.
- Daily Plan V2 root content now fills the available phone width rather than wrapping to child intrinsic width, reducing narrow-screen row collisions.
- Mushaf menu touch target is 48dp in both visible and hidden-chrome states; the previous 28/36dp constrained rows could clip the minimum touch target and make settings hard to reach.
- Source changes are committed on the follow-up branch. No build, emulator or device verification has been run. Keep this work open until compile/build evidence and user device acceptance are available.


## 2026-12-21 — Build 18 Mushaf blank-page root-cause repair

- Confirmed root cause in `QuranReaderScreen.kt`: the native QVP page `Box` is a direct child of a `Row` but had only `fillMaxHeight()` and no width/weight. With no intrinsic width it could be measured at 0px; QVP `relayout()` explicitly returns when width or height is zero, leaving the page surface blank.
- Corrected the existing page container to use weight `1f` in normal reading and `0.36f` when the study pane occupies the other `0.64f`. No new source files, no alternate reader, and no page-data changes.
- PR #213 merged to main as `633e267f88a0bfe818419a4ac3ce6308e36906ae`.
- Build number advanced to 18; version remains `0.3.0-dev`; package ID and stable signing identity unchanged.
- Build 18 APK-only run `50848695285` is in progress. No emulator or tests requested. Physical-device acceptance remains pending.

## Current update — 2026-12-22 Quran reader batch

Main source baseline: `2582d79ea1b72ba0ab362bbbbeb182d12df0dcc3`.

- Added a complete in-reader media-control surface (play/pause, stop, seek, volume) and searchable reciter/riwayah and offline-surah pickers.
- Expanded long-press actions and both text/image sharing to support optional translation, tafsir, and available word meanings with attribution; centered verse text in share cards.
- Enabled the existing Quran ornamental-frame preference, added 3D page/navigation cards, and exposed a persisted cards on/off setting.
- Updated Quranpedia archive sizes, SHA-256 values, and package version from the verified 2026-12-21 catalog; separated base-dump and Ibn Kathir fallback-dump version checks.

**Verification status:** source changes are committed on `main`; exact-head Build 19 workflow `50984958956` is in progress. The prior run `50984572797` found malformed translation-tab syntax, corrected in `2582d79e`. No test suite or emulator was run. Device behavior and successful offline installation/readback of each tafsir package remain pending.

### Build 19 result — 2026-12-22
- Exact source commit built: `2582d79ea1b72ba0ab362bbbbeb182d12df0dcc3`.
- GitHub Actions run `50984958956` completed its APK assembly, package/version/signature verification, and artifact upload steps successfully: https://github.com/Mohammedazizhedia/Azkar/actions/runs/50984958956
- Artifact: `azkar-build19-debug-apk` (artifact `17515463803`).
- APK: `Azkar_v0.3.0-dev_build19_debug.apk`; application ID `ai.bfb.azkar.debug`; version `0.3.0-dev`; build `19`.
- APK SHA-256: `aea9977548f4fd90d71c077c40d14f509101dfaa6af80113c13153aa6b29eefe`.
- Stable signing certificate SHA-256 unchanged: `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`.
- No tests and no emulator were run. Real-device behavior and tafsir download/install/readback remain user acceptance items.


## Current work — 2026-12-22 Quran sharing and 3D completion (SOURCE ONLY)

- Active source of truth remains `main`; no side branch or parallel merge path was opened. The earlier Quran recovery branch is an ancestor of current `main`, so its fixes were already present.
- Extended the existing multi-ayah text-share action to use the same optional attachment flow as single-ayah sharing: available translation, locally installed tafsir, and available word meanings with source/license attribution. It validates tafsir availability for every selected ayah and preserves the selected set if the share operation fails.
- Kept image sharing in the existing template/preview workflow; no duplicate share implementation or new source file was created.
- Completed the existing 3D settings with a persisted depth multiplier (0.5×–1.8×). It scales elevation on the Mushaf page card, Quran text card, Surah card, Juz/Hizb navigation cards, and the in-reader media player. Existing master and per-card enable switches remain independent.
- Changes are source commits on `main`: `3d6ef51c06cc939c74f46a500f6810e63a06994b`, `480134eabb57340ee1dbe863dcc5b04e1fb3637a`, and `f3625f31c8220a967edb2a6af527866b4233b558`.
- **Not verified:** no compile, automated tests, emulator, device run, or APK build was performed. Do not mark UI/runtime acceptance complete until the user checks a future build.
- Remaining acceptance: test single/multi-ayah text and image sharing, translation/tafsir/word-meaning attachment combinations, export to Adhkar, notes, long-press behavior, reciter search/playback, and all 3D switches/depth persistence on the tablet/phone. Also finish any non-Quran V2 defects already tracked below; no new branch or APK is authorized by this update.

- Follow-up source correction `a3eddb5b6b7d1469c7b84304aa5715178941b044` moves all selected-ayah tafsir reads into the IO context before assembling the multi-share payload; no suspend call remains inside the non-suspending list transform.


### Workflow note — 2026-12-22
A push-triggered GitHub Actions run `50990918887` (`Build 19 APK (no tests)`) started automatically on source commit `a3eddb5b6b7d1469c7b84304aa5715178941b044`. At the latest check it was still in Android SDK setup; the APK assembly step had not started. This was not manually requested. The available GitHub connector exposes no workflow-cancel action, so cancellation must be done in GitHub Actions if the run is still active. Do not claim an APK was produced unless the run later confirms an artifact.


## 2026-12-22 — Mainline execution correction

- Active working branch: main only. No feature branch was created for the latest Quran sharing/3D work; existing Q1 rollback baseline remains preserved.
- The Adhkar shelf system Back handler is already in the current MainActivity on main. It handles level-2 → level-1 → level-0 navigation and restores the owning Daily Plan V2/Prayer session when applicable.
- Quran multi-ayah text sharing now uses the same optional translation/tafsir/word-meaning options as single-ayah sharing. Image sharing continues through the existing template/preview/renderer flow.
- Persisted 3D depth control is applied to page, text, Surah, Juz/Hizb navigation, and media-player cards. This is source-level styling, not visual/device acceptance.
- Build guard: .github/workflows/build13-apk-only.yml now requires manual workflow_dispatch or explicit [build-apk] in the commit message. Ordinary pushes to Android source will no longer assemble APKs.
- Incident record: run 50990918887 was automatically triggered by the prior Android source push and completed successfully, uploading artifact 17518489606. This contradicted the user's no-build instruction; no artifact is being offered or treated as accepted.
- No emulator or tests were run in this source-only pass. Device acceptance remains open.


- Workflow-guard verification: push run 50992952187 for guard commit 8c203d6b81ddf50c4ea8e4d39df9c2ac8b73bf3e completed with conclusion `skipped`; no APK job ran from the guard change. The separate Android Verification and Release Candidate workflow was also skipped for that commit.


## Quran media player and 3D follow-up — 2026-12-22 (SOURCE ONLY)
- Made the existing Quran media player visible by default whenever the verified Quran text package is available; it sits below the reading surface and above the page/navigation footer in both reader layouts. The ayah list now takes the remaining vertical space so it cannot push the player off-screen.
- Kept the existing player and recitation catalogue: play/pause, stop, seek/progress, volume slider plus increase/decrease controls, searchable reciter/riwayah selection, and offline-surah library remain in one control surface.
- Applied a subtle perspective tilt/depth layer to existing page, text, Juz/Hizb, Surah, footer, and media-player cards. Existing depth range and visibility controls remain; no new screen or source file was created.
- Synchronized UI playback state when Android audio focus is lost and clear MediaPlayer listeners before release.
- Source commits: `20d3aa116220b659738cfda9c8cc8a3cc1177e6e`, `90e540f14746117d35e792512823dff82da1087f`, `17a8640473d8006115eb162644392eca040da536`.
- Workflow run `50996340271` completed with conclusion `skipped`; all four jobs, including APK assembly, compile/tests, and emulator, were skipped. Build 19 APK-only run `50996340126` also skipped. No APK was built and no tests/emulator were run.
- Device/visual acceptance remains open. Next validation requires a user-authorized build and practical device review; do not claim the 3D appearance or audio playback has been verified at runtime.


## Daily Plan V2 Quran authoring repair — 2026-12-22 (SOURCE ONLY)
- Replaced the Surah/Juz/Hizb `DropdownMenu` popups inside the scrollable AlertDialog with an inline in-dialog selector. Surah selection now supports searching by Arabic name or number and does not open a second popup window that can be interpreted as an outside tap by the parent dialog.
- Removed the strict `surahNames.keys == (1..114).toSet()` gate and unsafe `getValue(number)` lookup. The picker always exposes 114 positions and uses a safe fallback label if an individual name is missing; installed package names remain preferred.
- Fixed the read-only selector to use a single explicit trailing action rather than nested click handlers; switching target type clears the previous search.
- Moved offline Quran ZIP loading/decoding and page-range resolution for a Daily Plan Quran task from the UI thread to `Dispatchers.IO`, with a duplicate-tap guard. This avoids blocking the app while parsing the full corpus when opening a selected Surah/Juz/Hizb/pages target.
- Commits: `026d17acf1a7fc8108cc3c67af46ed179c11e12c`, `044fd7d03bf8c60f1491734af06b893e2b21240e`, `309fd9d1c79aa5b12b7084ece3e1904343dffab3`, `377dae2c79fb7d35e6aa9b6273ff22b2be95d1ac`.
- Source inspection confirms the editor no longer contains `DropdownMenu`/unsafe map lookups and the plan-open path performs package decoding in IO. No build, tests, emulator, or device run was performed; acceptance remains open until runtime verification.


## 2026-12-22 — Quran plan authoring audit
- Existing V2 Quran authoring already contains separate routine/non-routine entry points, Surah/Juz/Hizb/page-range targets, recurrence choices (daily/weekly/monthly/yearly), and optional time selection. These were retained rather than recreated.
- Follow-up source fix on `main`: explicit time-picker button and missing Compose `padding` import in `DailyPlanQuranRuleEditorDialog.kt` (commit `9941c143b4196387b6d468423a59d72c59f360a6`).
- Still OPEN: exact-head compile/CI and device acceptance for opening both add paths, selecting each recurrence, saving and reading back the rule/time, date projection, and Quran launch/return. No APK or runtime verification in this pass.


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


## 2026-12-22 — Quran page / player resize overlap correction

- Repaired the image-page reader viewport so the native Quran page is clipped to its own weighted reading area; it can no longer paint into the Surah-name footer while the media-player dock expands or collapses.
- The existing QuranWsPageSurface host now explicitly requests QVP relayout and redraw when its AndroidView viewport dimensions change, keeping the page matrix and ayah-marker overlay aligned with the resized page.
- Existing Surah-card design and player placement are preserved; this change addresses their layout boundary rather than changing card styling or Quran content.
- Source commits: a9fc7288b4c86c0c7e229e85c4535e07eabed12a, 2e3af8f7a4ed3262fd3a25396b43575eddca8b03.
- No tests, emulator, APK build, or physical-device validation were run. Device-level visual acceptance remains open.


## 2026-12-22 — Surah title card moved into the Mushaf page
- Removed the Surah-name 3D card from the page footer; the footer now keeps only Juz/Hizb and page number.
- Added the 3D Surah-name plaque as an overlay inside the actual Mushaf page viewport, shown only when the displayed page begins a new Surah (ayah 1). This places the plaque over the printed Surah heading, with the page's existing Bismillah remaining below it.
- Uses the existing Surah-card 3D preference and picker action; no new source file or alternate Quran renderer.
- Pending visual confirmation of exact vertical alignment on device. No tests, emulator, or APK build were run.


## 2026-12-22 — Restore the three-item Mushaf footer and frame the existing page heading
- The Mushaf footer now keeps all three required items inside its shared 3D container: Juz/Hizb, page number, and Surah name. The Surah footer tile uses the existing Surah-card appearance preference and opens the existing Surah picker.
- Inside the page, the printed Surah heading is not recreated as Compose text. The previous text overlay was replaced with a transparent 3D outline plaque over the existing heading; the original page lettering and Bismillah remain the source artwork.
- Existing files only; no new renderer or source file. No tests, emulator, APK build, or device visual validation performed. Exact plaque alignment and visibility through the transparent layer remain for physical-device confirmation.


## 2026-12-22 — Native Surah heading frame pass

- Removed the empty, screen-fixed plaque that previously appeared near the top of the Madinah page. It did not follow QVP page geometry and could frame empty space instead of the printed heading.
- Added an independent persisted `إطار اسم السورة الأصلي` switch, wired to QVP `QvpPageView.surahFrames`. The native renderer now owns framing of original Surah headers on the page; no duplicate Surah text is introduced.
- Footer structure and its three 3D cards were not changed. Existing page-frame and card controls remain independent.
- No tests, emulator, or APK build were run. Device visual acceptance is still required for the native frame appearance and placement.


## Quran original ornaments — implementation in review
- Base: `main` at `5ad2d43dbdbe12d5e6f32cf687d82429d8da45cf`.
- Feature branch: `feat/qvp-original-mushaf-ornaments`.
- Source: Quran.ws QVP `data-v0.7.0/ornaments.qvo`, pinned by exact size and SHA-256; cached separately from the strict page inventory.
- Implemented on the feature branch: master enable, Hafs style choice, and independent ayah-mark / surah-header / page-frame toggles. The QVP surah band defaults off to preserve the accepted in-page 3D Surah-title cards.
- Native QVP rendering only; the legacy Compose frame is not layered over native QVP pages. Footer 3D cards and in-page 3D surah-title cards are unchanged.
- Review status: implementation branch only; no merge, APK, device visual acceptance, tests, or emulator run claimed.


## 2026-12-23 — Daily Plan V2 Adhkar workstream checkpoint

- Source of truth inspected: `main` at `2da9863f15757180f71253a118ac273346bbb82a`.
- Existing pieces confirmed: V2 V11 adhkar placement picker; recurring/one-time adhkar rule editor; date-scoped `DailyPlanDhikrProgressStore`; user-owned group tree/repository and management controller; existing V2 group surfaces; V2 reader route reuses the ordinary Adhkar card/reader component.
- Important implementation boundary: the current adhkar progress ledger is keyed by canonical dhikr ID. Before enabling the same dhikr in multiple groups with independent targets, add a stable occurrence/placement context key and a backward-compatible path for existing ledger entries. Do not simply replace or discard old counters.
- The rule editor already carries a target-count override value in its selection model; inspect and complete the actual editable rule UI and precedence before describing ijtihadi rules as finished.
- Current authoring supports source V11 placement selection and one-time/recurring rules; user-owned group management exists separately. Integration of those groups into the Daily Plan V2 authoring/projection lifecycle is the next implementation task.
- Accepted target semantics: ijtihadi settings affect the effective target only; never mutate completed count or historical progress. More specific group/dhikr placement rules override general rules.
- Accepted reset semantics: leaving/reopening does not reset progress. Each new scheduled occurrence may begin a fresh active counter, while prior date/occurrence progress remains in history. Session completion must not erase the date ledger.
- Implementation started on `feat/daily-plan-adhkar-group-context`: `PlanItem` now supports optional Adhkar group/progress-context IDs; rule serialization reads old records and round-trips the new fields; the progress ledger reads schema v1 and writes schema v2 with independent context counters while retaining legacy canonical counts. The factory accepts optional group/context metadata. Added regression test source for context isolation and legacy readback, plus factory metadata coverage. Tests were not run. UI authoring and reader/counter wiring remain open. No build/APK/device verification; APK workflow remains user-triggered only.


## 2026-12-23 — Daily Plan V2 drag-ordering checkpoint

- Latest main source commit: `2abf468ad261271971c2d60c2a94833af1cce97c`.
- Replaced arrow-only group ordering with long-press drag handles for top-level groups and subgroups; reordering is persisted through the existing `UserDhikrGroupManagementController.reorderSiblings` and existing group tree.
- Replaced arrow-only adhkar member ordering with long-press drag handles. Selected members appear in their saved order, and unselected items remain available below them; save continues through the existing membership repository path.
- No new group repository, schema, or app-facing flow was introduced. No APK, build, tests, lint, emulator, or device verification was run. Source-level interaction review remains pending.
- Next closed batch: implement general → group → per-placement ijtihadi target precedence without changing completed counts; then occurrence lifecycle/calendar persistence.


## 2026-12-23 — Daily Plan V2 ijtihadi target checkpoint

- Open V2 Adhkar projections now resolve their effective target using the existing ijtihadi rule engine and existing placement override storage.
- Rule scopes now include global rules, V11 section/subgroup scopes, and user-created group/subgroup scopes. Placement-specific overrides retain highest specificity through the existing resolver.
- Targets are recalculated when an open V2 date is resolved and when an Adhkar rule is authored/edited. Only `PlanItem.target` is changed in the projection; the contextual/date progress store and completed counts are not rewritten. Closed snapshots are not recalculated.
- Editing an existing V2 adhkar rule no longer mistakes its previously resolved target for a manual per-placement override; the current rule engine is consulted again.
- No tests, compilation, lint, emulator/device checks, or APK build were run. Next: audit date/occurrence-keyed progress and session completion/reset behavior before changing recurrence lifecycle.


## 2026-12-23 — Daily Plan V2 occurrence/session closure checkpoint

- Progress store schema advanced compatibly to v3. Schema 1 canonical counts and schema 2 contextual counts are read as both active and cumulative values; new writes persist active counters separately from date-scoped cumulative totals.
- Partial sessions keep active counts on exit/reopen. Completing every member in a group session clears only that context's active presentation counters, unhides all cards, and preserves cumulative totals. Manual display reset also preserves totals; decrement/undo adjusts totals by the actual count delta.
- Session undo state is keyed by date and group context, preventing a previous group's undo entry from writing into another group's counter.
- Calendar preview and immutable closure scoring use contextual cumulative totals. The closure progress payload records both active and cumulative maps; the archived target uses the same ijtihadi resolver as the open dashboard.
- Occurrence identity is date + projected rule/item identity + optional group context. A new date starts with a fresh ledger; partial progress and previous-date history remain. Existing operational-day preference remains the only day-boundary engine.
- Added instrumentation test source for schema-v3 migration, group total isolation, completed-session display reset, manual reset preserving totals, and fresh-date isolation. Tests/build/lint/device checks were not run.
- Latest integrated source commit before this documentation refresh: `d56ef86dbb3f46f377864cfc6860000f0eaf3ed6`.


## 2026-12-23 — Daily Plan V2 Adhkar lifecycle checkpoint

The current main source already contains recurrence projection for one-time, daily, weekly, monthly and yearly Adhkar rules. Each selected operational date has its own repetition ledger, so each due occurrence date starts with a fresh active count while prior dates remain intact. Completing a reader session clears only its active group-context display counters and preserves cumulative date totals. Closed-date writes remain blocked. The month calendar reads date-specific projection/history. Optional scheduled time is stored, but end-to-end alarm delivery and device acceptance remain open. No tests/build/APK were run for this checkpoint.


## 2026-12-23 — Reminder/progress context consistency

V2 Adhkar reminder completion now reads the same group-context counter as the visible group card and reader. This prevents another group or the legacy canonical counter from falsely marking the current group's scheduled item complete. Regression test source added; not run. Runtime/device acceptance remains open.


## 2026-12-23 — Group-scoped reminder completion alignment

- Updated V2 Adhkar reminder completion checks to use cumulative group-context totals rather than active presentation counters. A completed session that clears the visible count no longer triggers a false reminder.
- Added instrumentation/unit test source covering reminder suppression from cumulative group totals after an active-counter reset. Not run.
- Latest integrated source commit before this documentation refresh: `5e360dddb35a1bdd7c54f5885828187a7b30be5c`.


- Follow-up: session targets are loaded before the reader session begins; if all active counts already satisfy the current targets (including after a target reduction), the session is reconciled as complete on reopen and only active presentation counters are cleared. Schema-2 contextual counters now have explicit migration test source. No tests were run.


## 2026-12-23 — Current app experience redesign checkpoint

- Source of truth: GitHub `main`; audited head: `92585c8f9c53e86ec5700e03ffd6998825ea3892` before the documentation-only Phase 0 closure commits.
- Phase 0 route/state/data audit is complete. Detailed record: `docs/APP_EXPERIENCE_STATE_DATA_AUDIT_2026-12-23.md`.
- Confirmed architectural issue: app routing, legacy Adhkar browsing and Daily Plan/Prayer session handoffs are coupled inside `MainActivity.kt`. The new design must introduce one typed launch/return context before retiring legacy routes.
- Data safety invariants verified from source: global placement counters and Daily Plan date/context counters are separate ledgers; Daily Plan session reset preserves cumulative totals; closed dates reject writes; V2 user-group tree is canonical and protects itself against stale/corrupt V1 projection data.
- Existing tests cover Daily Plan date/context isolation, replay safety, closure immutability, session reset/totals, group repository compatibility and reminder completion. These tests were inspected but not run in this audit.
- Performance observations are source-level candidates only; no profiler/device measurements were performed.
- No Kotlin source changed. No tests, build, APK, emulator or device validation was run. Do not build unless explicitly requested.
- Next work: implementation-readiness review and exact file/component boundary, followed by a small typed-route/launch-context batch with focused tests before any UI entry-point migration.


## 2026-12-23 — First Adhkar launch-contract implementation checkpoint

- Source implementation is now underway on `main`; source checkpoint before this documentation update: `bff7eb7ea5eb75b66885ee85bb75d9a0bce6732d`.
- Added `core-domain/.../navigation/AdhkarLaunchRequest.kt` with typed origin, ordered placement IDs, canonical mapping, per-placement target overrides, counter mode, captured plan date and return token.
- Added `AdhkarSessionGateway.kt` with separate adapters for global placement counters and Daily Plan date/context progress. Date-wide Daily Plan tasks retain the existing null-context behavior; custom groups keep their exact context.
- `MainActivity.kt` now captures typed launch context for Daily Plan task and notification handoffs, while continuing to render the legacy Adhkar route. Return clears the pending request.
- Added JVM and instrumentation test source. **Not run**; no Gradle build, APK, emulator or device validation was performed.
- Daily Plan grouped handoff metadata is now wired: group ID and progress-context ID are passed independently; groups with different contexts are split into separate launch batches; all projected task IDs are retained and the return token carries the group plus first task anchor. The UI does not yet restore a measured scroll offset because the current dashboard callback exposes no scroll-state owner.
- Next: static review and close the launch-context handoff gaps, then run the focused tests only when build/test execution is explicitly authorized. Do not switch Home, Prayer or bottom navigation yet.
- Build remains prohibited unless explicitly requested. Latest recorded APK remains Build 21.


## 2026-12-23 — Daily Plan grouped handoff metadata checkpoint

- Extended the immutable launch request with taskIds so one group-reader session can retain every projected task ID while preserving the singular task field for notification/single-task entry.
- Daily Plan dashboard callback now passes groupId, the item's actual adhkarProgressContextId, and projected task IDs independently. Items are grouped by both group and progress context, preventing a mixed-context batch from sharing the wrong ledger.
- MainActivity now captures those values in the request and return token; the singular task and first-task anchor are set only when applicable.
- Added JVM test source for group/context separation and duplicate/conflicting task IDs. Not run.
- No direct route replacement, build, APK, emulator or device validation. Build remains prohibited unless explicitly requested; latest recorded APK remains Build 21.


## 2026-12-23 — Daily Plan reader gateway integration checkpoint

- Active Daily Plan sessions now instantiate the typed gateway from the captured request and use it for session count reads and SET mutations; date and context are fixed at launch.
- Existing cumulative-total semantics are preserved through the gateway's adjustTotal flag. Per-item presentation reset does not reduce totals; full-session completion still calls the existing resetActiveSession store operation.
- All reader exit paths clear the active gateway. Older paths without a typed launch continue through the existing direct-store fallback.
- Added instrumentation test source for presentation-only reset. Not run. No build, APK, emulator or device run.
- Next: connect the global-placement reader path to the same gateway abstraction, then implement the new reader UI against that session contract. Do not replace the legacy reader until both paths and return behavior are validated.


## 2026-12-23 — Global Adhkar gateway integration checkpoint

- Global progress map initialization now reads through GlobalPlacementAdhkarSessionGateway.
- Standard Adhkar increment/decrement/reset, completion undo, focus-mode increment/decrement and count preservation during target edits now write through the gateway.
- Existing SharedPreferencesCounterProgressRepository and progress_<placementId> key format are unchanged; widget refresh and analytics callbacks remain in place.
- Added instrumentation test source for global SET/decrement/reset. Not run.
- The Daily Plan and global counter paths now both use the gateway abstraction, but the new reader UI is not yet wired to these operations. Legacy UI remains active until the replacement is integrated and validated.
- No build, APK, emulator or device run. Latest recorded APK remains Build 21.


## Adhkar reader UI — first visual replacement pass (2026-12-23)

- Updated the existing active `DhikrCard` surface in `MainActivity.kt`: removed the glossy glass-gradient treatment in favor of a restrained matte layered surface, a quieter gold edge, and clearer title hierarchy.
- Kept the same composable and callback contract; counter persistence, target editing, favorites, notes, edit/trash, completion dismissal, and reorder actions remain on their existing paths.
- This is the first visual pass, not completion of the full reader redesign. Responsive layout refinement and entry/return-state acceptance remain open.
- No build, tests, APK, emulator, or device validation was run.


## 2026-12-23 — Adhkar reader visual pass 2

- [x] Give the Arabic dhikr text its own inset matte reading surface with a restrained accent edge; preserve long-press selection, Arabic text presentation, basmala, and reference rendering.
- [x] Align the reader summary panel with the matte visual system and reduce the previous accent-glow gradient.
- [x] Keep all existing card callbacks and counter/session persistence paths unchanged.
- [ ] Continue responsive phone/tablet and light/dark review, then connect remaining Home/Prayer/reminder origins and return restoration.
- Source commits: `4c16f47c4699c4ddc7688b6ce5b7c7ef46cd6e95`, `0ec666bec54b79551463f1c1e923a7232e6e820f`.
- Source-only review; no tests, compilation, APK, emulator, or device validation was performed.


## 2026-12-23 — Adhkar responsive layout pass

- [x] Separate favorite, note, and management-menu actions from the title/status row so narrow phone widths do not compress the dhikr title.
- [x] Keep drag reorder and completion status visible in the title row; all management actions remain available in their own row.
- [x] Reflow reader metrics below 390 dp into two compact metrics plus a full-width progress metric; retain the three-column layout on wider screens.
- [x] Preserve existing counter, target, note, favorite, edit, trash, reorder and long-press callbacks.
- [ ] Review light/dark contrast and tablet layout on an actual device after an approved build.
- Source commits: `51619f08910603ad90865216f0bbf390dde3d995`, `56a4ed4f8bdfff4ca7dca17b2f3cdff052e9bd20`.
- Source-level inspection only; no compilation, tests, APK, emulator or device validation.


## 2026-12-23 — Adhkar landing visual alignment

- [x] Replace the landing hero's accent-heavy linear gradient with a restrained matte vertical surface and subtle gold edge.
- [x] Reduce card shadow elevation slightly while retaining clear hierarchy and touch targets.
- [x] Keep landing navigation, collection expansion, favorites and drag callbacks unchanged.
- [ ] Complete visual acceptance for light/dark themes and tablet widths on device.
- Source commit: `e0ad9a0456978af91dbe777d48492bf4778bb2d2`.
- Source-only review; no compilation, tests, APK, emulator or device validation.

## 2026-12-23 — Adhkar source-count visibility (collapsed card)

- The ordinary Adhkar card now always shows the original/default repetition count as compact metadata, independently of the expandable virtue/source details.
- The label explicitly distinguishes the source default from the active personal/effective target shown by the counter; missing source defaults are shown as “غير محدد” rather than inferred.
- This is display-only: no V11 content, target resolution, user overrides, counter progress, or persistence keys were changed.
- Source commit: `b710d7fc908140004958b6e75c60e25522635bee`.
- Source-level review only; no tests, compilation, APK, emulator, or device validation.

## 2026-12-23 — Prayer-to-Adhkar typed handoff

- Prayer post-prayer Adhkar now captures `AdhkarLaunchRequest` with `PRAYER_POST_PRAYER`, ordered placement IDs, canonical mapping, resolved target snapshots, `GLOBAL_PLACEMENT` counter mode, and a Prayer return token focused on the first placement.
- The Prayer handoff continues using the existing global placement counter ledger; it does not enter the Daily Plan date/context store.
- The Adhkar toolbar back arrow now honors the Prayer return destination, clears the active handoff state, and returns to Prayer just like system Back.
- Source commit: `80e8ec8b1e3382e43b377798cc3fcfab2b4b4c31`.
- Source-level checks confirmed the Prayer origin, global ledger mode, return token, toolbar return branch, and persistent collapsed-card source count. No tests, compilation, APK, emulator, or device validation.
- Home morning/evening/favorites shortcuts and the general Adhkar landing still use legacy browse navigation; they remain the next handoff/replacement target.

## 2026-12-23 — Home and Adhkar landing typed navigation

- Added one global-session launch builder for Home shortcuts and the redesigned Adhkar landing. It captures ordered placement IDs, canonical IDs, effective target snapshots, origin, collection/group identity, and the existing global-placement counter mode.
- Home morning/evening/after-prayer/favorites shortcuts now launch with `HOME_SHORTCUT` and a Home return destination.
- Landing collection, all-items, subgroup, favorites, and user-group entry points now launch with `ADHKAR_LANDING` and an Adhkar landing return destination. User-group placements retain tree display order.
- Both toolbar Back and system Back now honor those return destinations. Landing returns restore the captured LazyColumn index and pixel offset after the landing list is re-mounted.
- Source commits: `130ca23667c25286cf701f9790a4d6734225ee12` and `eec2dc0ac137846a00c84f673e06fb2baefb4ae6`.
- Source-level checks passed for all four Home origins, landing origins, canonical identity, target snapshots, global counter mode, both return paths, and scroll restoration. No tests, compilation, APK, emulator, or device validation.

## 2026-12-23 — Prayer system-Back handoff cleanup

- Fixed the system Back return branch for Prayer-origin Adhkar sessions: it now clears `activeAdhkarLaunchRequest` and `activeAdhkarSessionGateway` before restoring the Prayer dashboard.
- This aligns system Back with the existing Adhkar toolbar Back behavior and prevents stale Prayer launch context from leaking into the next reader session.
- Home shortcut and Adhkar landing entry points were reviewed and already create typed global-placement launch requests; no duplicate navigation path was added.
- Source commit: `5071abf885b8923ae0db5910e20e7c83ceae7ca9`.
- Source-level inspection only; no tests, compilation, APK, emulator, or device validation.

## 2026-12-23 — Folded source repetition metadata

- Expanded the always-visible repetition summary in `DhikrCard`: source default count, recorded ijtihadi count when present, source repetition description, and a review warning when the source count policy requires editorial review.
- These fields remain visible while the virtue/source details section is collapsed; the expanded details still retain their full explanation.
- Display-only change: no source package, V11 records, user target overrides, target selection, or counter state was modified.
- Source commit: `c25a4212c67cb5b9242df0436314304f72b04e92`.
- Source-level inspection only; no tests, compilation, APK, emulator, or device validation.

## 2026-12-23 — Daily Plan effective-target fallback

- When a Daily Plan task does not provide an explicit target, the session now falls back to `effectiveDefaultTarget(...)` rather than the raw package `initialTarget`.
- Applied consistently to task target resolution, the reader progress summary, and the individual DhikrCard target display.
- Explicit task targets still take precedence. Source default and source ijtihadi values remain informational metadata; this does not rewrite source records or user overrides.
- Source commit: `5eb9694e98fc9b796948768167bd2857b5a3c031`.
- Source-level review only; no tests, compilation, APK, emulator, or device validation.

## 2026-12-23 — Folded source repetition options

- The compact folded repetition summary now also lists source-provided selectable repetition options, separately from the current personal target.
- Source default count, recorded ijtihadi count, source repetition description, selectable options, and editorial-review warning remain visible without opening the virtue/source details.
- Source commit: `2814679d5dafa988d2fc4125f27dd1fa69db5dd4`.
- Display-only; no V11 content, target selection, or counter data changed. No tests, compilation, APK, emulator, or device validation.


## 2026-12-23 — Adhkar navigation and landing repair

- Replaced the weak collection list with a distinct raised-card landing layout; collection title opens the complete collection in the redesigned reader, while the separate chevron expands only its subgroups.
- Removed the redundant standalone “عرض المجموعة” action.
- Fixed all five remaining legacy level-1 routes: home shortcuts and curtain category actions now open the redesigned reader directly; no `adhkarBrowseLevel = 1` route remains.
- Normalized landing transitions for collections, subgroups, favorites, and personal groups through the existing collection-change handling; typed launch/session and V11 data contracts remain in place.
- Removed the obsolete `open_leaf_groups_directly` setting path, which no longer controlled any valid route.
- Source commits: `29b8293`, `b8c07bc`, `7d07ce9`, `5691a98`, `bb9de98`.
- Build 24 is the next APK validation gate. No emulator or device validation is claimed.


## 2026-12-23 — Adhkar card refinement on main

- Reworked the active adhkar card header: collection name, sequence number within the displayed group, recorded dhikr title, completion state, and compact favorite/edit/more actions now share one header row.
- Moved source default count, registered ijtihadi count, source repetition statement, virtue, and source reference into the expandable details area.
- Removed the separate target-edit icon. Tapping the target opens a labeled chooser for source, ijtihadi, source-provided options, or a custom target; completed repetitions and reset remain separate.
- Reduced card/text-surface padding while retaining content-driven card height and the existing 3D/matte visual identity.
- The card palette continues to inherit the selected light/dark theme palette and custom colors from the existing Appearance settings; no duplicate color-setting store was added.
- Preserved the existing global and Daily Plan progress gateways, V11 content, favorite/note/edit/trash actions, completion handling, and group ordering. No storage migration or new route was introduced.
- Source-only update on main. No tests, build, APK, emulator, or device validation were run, as requested.

- Follow-up safeguard: the target chooser is enabled only on cards whose existing route owns target edits; Daily Plan cards continue to use their established plan-target editor, avoiding a no-op selection path.


## 2026-12-23 — Cross-screen drag-and-drop ordering

- Added long-press drag handles to the redesigned Adhkar landing for top-level collections, source subgroups, and user-owned root/subgroups. Each hierarchy level reorders only among its own siblings and persists to its existing order store.
- Connected the Daily Plan group shortcuts to the same user-group tree order, so reordering a group in the plan, landing, or group manager updates the shared hierarchy. User-group reader sessions now expose the reorder handle even when management actions are hidden; drops are restricted to the same owning group.
- Kept reader and side-curtain Adhkar drag ordering, and corrected custom-group reader persistence so it updates the owning group membership order instead of writing to an unrelated category personalization key. Hidden members retain their slots; cross-group drops are rejected.
- Added drag ordering to the personal Adhkar library and persist the visible reordered subset while preserving records hidden by the current search.
- The existing group-management panel already had drag gestures for root/subgroup siblings and selected members; it remains the authoritative editor and uses the same persisted group tree.
- No new project path, storage schema, dependency, or data migration was added. Existing user group, subgroup, collection, personalization, and personal-library stores remain in use.
- Source commits: `c0ac4fe`, `78f2499`, `6f8b7a1`, `7a411ff`, `40e82ed`, `5bf2492`, `cbd8ea6`, `2b3705d`, `1c11261`, `a7dab1b`, `9c5568e`, `6453949`, `2c9c614`, `0fde6d5`.
- Source-level inspection only. No tests, compilation, APK, emulator, or device validation were run.

- Follow-up review: all drop handlers now insert immediately before the hovered sibling (consistent with landing/curtain ordering), rather than shifting past the hovered row when dragging downward. Main head at review: `c9ca1de4ad0be3ea11f0ee8e40706bd5f015a39e` (24 commits ahead of the prior confirmed baseline, no divergence). Changed paths: 9 existing files only.

- Final interaction cleanup: removed the legacy “تحريك لأعلى/لأسفل” menu actions and their callback path; reordering is now performed by the drag handle rather than arrow commands. Final source head before documentation commits: `d56bd45cd4ebd65145e5c324c4ed6237e508bcf9`; comparison against the previous confirmed baseline shows 30 commits ahead, 0 behind, and 10 existing files changed.

- Daily Plan follow-through: added direct drag/drop for Adhkar rule items (same section and rule origin) and for individual members of user-defined groups. Reordering uses the existing open-date mutation lock, updates the existing rule store or canonical user-group tree, and preserves closed-date protection. Removed the Adhkar-specific up/down controls; Quran and prayer ordering controls are unchanged.
- Final source head for this implementation pass: `e7aa757d448bf810ba5a7ebcdc17dc175cf7a517` (35 commits ahead, 0 behind the prior confirmed baseline; 11 existing files changed). No tests, compilation, APK, emulator, or device validation.

## 2026-12-24 — Daily Plan correction pass (in progress)

- Adhkar completion marker now uses one state-colored dot before the completion label; removed the two dash marks. Increased the visible accent fill and removed the card's outer shadow.
- Reduced nested Daily Plan task-card shadows and strengthened per-axis card fills/borders.
- Daily Plan Quran editor now resolves Surah names from the installed Mushaf package; Juz and Hizb labels derive their opening Surah/Ayah from the installed 604-page Hafs index, and the same labels appear in the task cards.
- Added long-press drag/drop ordering for multiple Quran items inside the same routine/scheduled rule, using the existing rule repository reorder APIs. Single-item Quran rule ordering and prayer-goal ordering still need drag/drop coverage; date overrides remain protected.
- Source commits: `b4129c5`, `7d5b804`, `be73fab`, `8e51cff`, `217371e`, `5b495a4`, `48f74a2`.
- Remaining: complete drag/drop for Quran peer rules and prayer goals; audit Daily Plan create/edit/delete/progress/calendar flows and all axis cards; refine visual identity after source audit. No tests, compile, APK, emulator, or device acceptance claimed.
- Follow-up: added drag/drop ordering across Quran peer rules in the same placement/origin, in addition to ordering multiple items inside a rule; selected Juz/Hizb fields now also show their Mushaf opening references. Source commits: `d2060c4`, `ea9e48d`, `bf72ee4`.
- Prayer-goal follow-up: added drag/drop ordering for user-authored prayer-goal peer rules within the same placement/origin; built-in prayer rows and date overrides remain excluded. Source commits: `64673e7`, `70f070d`.


### Daily Plan performance follow-up — 2026-12-24
- Added memoized filtering for each projected section and memoized per-section indexes for prayer-goal peers, Quran rule/item peers, ungrouped Adhkar rule peers, drag targets, and user-group member IDs.
- Replaced repeated per-card full-section filters/lookups with indexed access; retained existing drag/drop peer constraints and progress-context grouping.
- This is a targeted composition-work reduction, not the full lazy-rendering conversion. The dashboard still uses a vertically scrolling Column and still composes the full content tree.
- Missing selected Adhkar groups remain an open projection/display investigation; this change does not claim that issue is fixed.
- No manual APK build or device test was performed. GitHub Actions automatically queued its configured push workflows for commit `c1109b4`; the Android verification workflow was skipped at the time of inspection.
- Source commits: `bf01959`, `37e56f3`, `c1109b4`.

### Daily Plan follow-up — group membership and recomposition (2026-12-24)
- Fixed a real group-membership restriction: a V11 placement may now be used in different user-owned Adhkar groups, while duplicate use inside the same group remains blocked. The authoring validation now matches the editor's existing `groupId|placementId` identity rule.
- Added an Android instrumentation regression test covering reuse across two groups and rejection of a duplicate within one group.
- Memoized dashboard presentation conversion, Adhkar grouping/order, group progress aggregation, and item counts/visibility checks. Daily Plan projection now resolves applicable routine/scheduled rules once and reuses those lists for candidates and active IDs.
- Lazy list conversion remains open; the current screen still composes its full scroll content. No successful Android build or test run is claimed.
- Source commits: `d628e48`, `a8ef16d`, `43babe9`, `03b1c32`, `7915e40`.

## 2026-12-24 — Daily Plan V11 source bootstrap fix

- Root cause: the Daily Plan editor received V11 only from the local `LocalContentRepository` current/staged package. The authoritative JSON asset bundled in the APK was never imported by this screen, so a fresh install or device without a prior content import produced `sourcePackage == null` and displayed “تعذر تحميل موسوعة الأذكار V11”.
- Fixed on `main`: when no installed/staged matrix package exists, Daily Plan now reads `content/azkar-encyclopedia-v11.source.json` from app assets, converts it with `AzkarEncyclopediaJsonImporter.importDraft`, installs it as the authoritative local draft, then resolves the package for the editor. Failures are logged instead of silently disappearing.
- Source commits: `8473250` (bootstrap) and `59f2b8f` (importer wiring).
- Existing imported/current packages are preserved by `LocalContentPackageStore.installAuthoritativeDraft`; this is not a destructive reset of user content.
- Existing asset import instrumentation coverage verifies the bundled V11 conversion shape (288 canonical adhkar records / 347 placements after Quran/technical routing). This run has not been executed for the new bootstrap path. No APK or device validation is claimed.

### Daily Plan — canonical Adhkar group links (2026-12-24)
- Added a dedicated “ربط مجموعة فعلية” mode to Adhkar authoring. It persists one Adhkar plan item with the canonical user-group ID and shared progress context; it does not copy member Dhikr into plan rules.
- The existing Daily Plan rule engine remains the schedule owner for date, placement, time, recurrence, and active-until. Editing a group link retains recurrence/active range and updates its placement/time.
- The Adhkar section now renders only explicit canonical group links and hides the three legacy mixed Adhkar presentations. Legacy plan rules and progress remain stored and untouched; a plan with no linked group shows an empty-state prompt.
- The plan editor can create a named composite group, choose existing groups to include, save the group into the canonical group tree, and create the schedule link in the same authoring action. If the plan-link write fails, the just-created group is rolled back when safe.
- Group open resolves current recursive membership and canonical de-duplication across different source placements. The normal target resolver remains responsible for default/ijtihadi targets.
- Added instrumentation coverage for group-link persistence/edit behavior and canonical ID de-duplication tests. No tests, compilation, APK, emulator, or device validation have been run.
- Source commits: 2172b25, ea433be, dee096b, 40cdfde, f2c7cba, 4f7ed7e, 2b21f4f, 1282d94, 9c5d5aa, 51c094f, 0baa055, ed251a9, 3307f0d, 6203d50, 13f95f2, 698cbbc.
- Follow-up commits: 71cfaf7 (create-composite authoring), 6c4c67f (persist new group before plan link with rollback), 40160ba and f215972 (refresh shared group-tree indexes), 7715c8f (preserve selected inclusion order), 23db813 and e000a0f/7f0f756 (subgroup/canonical/create regression coverage), a7ceaec (selection-level canonical de-dup test).

- Follow-up commit `0ee0d81`: added instrumentation coverage asserting that adding a canonical group link leaves existing legacy plan rules, date-scoped Dhikr progress, and frozen closure snapshots unchanged. The test is committed but not executed; Android verification remains pending.

- Added an explicit `[verify]` push trigger to run unit tests, Kotlin/Android test compilation, and lint without emulator execution or APK packaging. `[build]` remains the separate explicit APK gate.


## 2026-12-24 — Composite Adhkar group-link compile correction

- CI on `486d513d` exposed a missing callback parameter in `DailyPlanDashboardV2Content`: the new-group create/rollback path called `onUserGroupTreeChanged` without the callback being threaded from the parent screen. This also caused downstream Kotlin type-inference diagnostics at the rollback lambda.
- Fixed on `main` in `19b45b927bddf1dc0713943fdaf5ca208bd9885f` by passing the existing callback into the content composable and declaring its defaulted parameter. No group data, plan rules, counters, or Quran behavior changed.
- The failed verification attempt was superseded/cancelled after the fix commit; a fresh verification-only run is required. No APK or emulator was run by this change.


## 2026-12-24 — Focus counter lint correction

- The verification run at `bc44d61` completed Kotlin compilation, unit tests, and Android test compilation, then failed on Android Lint's `SuspiciousIndentation` diagnostic in the focus-mode increment callback at `MainActivity.kt:4276`.
- Replaced the map-plus assignment with an explicit mutable-map update at `c779f8c` to avoid the lint parser ambiguity. Counter semantics and persistence are unchanged.
- The push-triggered verification workflow for `c779f8c` was skipped by workflow conditions; a dedicated `[verify]` run is required. APK and emulator jobs remained skipped.


## 2026-12-24 — Unified Adhkar drag verification passed

- Verification run `51584039664` on `main` / `8177185db1ef779e8e94dfdf48bee832e00c0a95` completed successfully: unit tests, Android test compilation, Kotlin compilation, and Android Lint.
- Final source audit confirms the only `detectDragGesturesAfterLongPress` implementation in the migrated Adhkar surfaces is inside `UnifiedAdhkarDragHandle.kt`; landing collections, group management/member lists, reader, drawer ordering, and matrix ordering delegate to the shared engine. Matrix section ordering uses the shared block policy.
- Emulator instrumentation and APK jobs were skipped by design. Device drag/persistence acceptance remains open; no APK was built.


## 2026-12-24 — Second shading investigation pass

- Confirmed a shared root-background routing mismatch: default theme is EMERALD_SANCTUARY, but MainActivity routes every theme except AURORA_A through auroraBackground; that function paints radial gradients at 28%/16% alpha in dark mode despite its comment saying Emerald screens must not use it.
- Additional confirmed sources: AdhkarLanding cards at 4dp/5dp/7dp; Daily Plan Adhkar editor dialog surfaces at 5dp/8dp shadow and 1dp/3dp tonal elevation; Prayer routine inset surface alpha 0.55 + tonal 1dp; Adhkar details alpha 0.55 and Adhkar text multi-stop gradient.
- Home background image protection overlay defaults to 0.38 alpha but applies only to Home with an image. Dialog/drawer/sheet scrims are conditional while modal UI is open. No app-wide Window dimAmount/FLAG_DIM_BEHIND assignment found in inspected MainActivity setup.
- Full technical evidence and prioritization are in docs/architecture/CROSS_SCREEN_SHADING_AUDIT.md. Root background mismatch is now P0 isolation test; do not patch blindly before a visual A/B proof.

## 2026-12-24 — Cross-screen shading remediation

Started implementation on `main` from `c00df760`. Corrected Emerald Sanctuary root background routing and decoupled shared glass shadows from opacity/glow; explicit shadow elevation now defaults to zero. No file deletion is approved yet; dead-file cleanup remains gated on reference/build/asset verification. No APK or emulator run.


## 2026-12-24 — shading remediation pass 2

Expanded the cross-screen fix: removed root radial haze from all legacy themes; shared glass fills are opaque; removed translucent card fills and drop/tonal elevation across Adhkar, Daily Plan, Prayer and app-shell surfaces while preserving semantic selection colors, borders and image-background controls. Removed six unreachable private MainActivity composables and their unused imports. No whole-file deletion approved without complete reachability/build-input proof. No APK or emulator run.


## Exact-head verification request — 2026-12-24

Source remediation head before this record: `58012c79bab352d3eed81c8e5d79ab7895bb1ff3`. Request the repository's no-APK verification path for unit tests, Kotlin compilation and lint only. Emulator and APK build gates are not requested.


## 2026-12-24 — final shading sweep

Removed remaining tonal elevation from Quran study/download/recitation surfaces and translucent base fills from Widget Studio. Preserved Quran page visuals, selected-ayah colors, custom widget opacity and image overlays. Whole-file deletion remains deferred because current candidates are active routes, migration compatibility or archived evidence; six unreachable private composables have already been removed from MainActivity.


## 2026-12-24 — Shading remediation closeout candidate

- Completed the remaining screen-level sweep: `AzkarVisualTokens.auroraBackground` is now a solid base fill, so MainActivity, Prayer, and Quran routes cannot reintroduce full-screen radial haze. Emerald Sanctuary retains its dedicated background treatment.
- Shared Glass surfaces now use opaque fills, zero default drop shadow, and preserved border/semantic tint. Adhkar landing cards, Daily Plan editor/preview surfaces, Prayer surfaces, app-shell cards, Quran study/download/recitation dialogs, and Widget Studio base surfaces have had unintended shadow/translucent overlays removed.
- Removed the final 5dp Daily Plan group-preview shadow. Preserved intentional selected-state colors, Quran Mushaf page/border presentation, user-selected image backgrounds, widget opacity controls, and modal-only scrims.
- Dead-code cleanup: removed six unreachable private composables from MainActivity and their now-unused imports. No whole file met the safe deletion proof gate; migration compatibility, active routes, assets, tests, CI inputs and archives remain protected.
- Current source head: pending this verification-marker commit. No APK or emulator run. Exact-head unit tests, Kotlin/test compilation and lint are required before calling the source remediation verified.


## Verification target update — 2026-12-24

Latest source head includes the final zero-elevation correction in the Daily Plan group preview. Request the no-APK verification workflow against this updated `main` head; do not run emulator or package APK.


## 2026-12-24 — opaque tile follow-up

- Fixed the remaining shared icon-tile alpha overlays by blending accent with the caller's opaque theme surface; all call sites now pass their actual surface color.
- Removed the last identified Daily Plan accent-bar alpha fill.
- The shared Glass controls remain functional as opaque tint/border adjustments; opacity and glow no longer trigger shadow or translucent haze.
- Whole-file cleanup remains intentionally limited: six unreachable private composables were removed from MainActivity. No full source file was deleted because current candidates remain active routes, migration compatibility or archived evidence outside the build.
- Verification target: exact main head after the [verify] documentation commit. Unit tests, Kotlin compilation, Android test compilation and lint only. APK and emulator gates are not requested.


## 2026-12-24 — final root/panel shading pass

- Daily Plan section header and task-card accent fills now blend opaquely with their theme surface instead of exposing parent colors through alpha overlays.
- Home dashboard no longer paints the residual low-alpha accent gradient behind content in non-Emerald themes.
- User-selected home image protection overlay, semantic progress/selection states, Mushaf page visuals and local counter-control styling remain intentionally functional.
- Source changes are on main; exact-head no-APK verification is pending.



## 2026-12-24 — Focus counter and floating-bubble correction

- The focus-mode circular counter center now uses a solid accent fill rather than a gradient that could appear shaded; progress/count/target/tap behavior is unchanged.
- Removed 22dp in-app orb shadow, 14dp chain-bubble shadow and 10dp outside-app Android View elevation.
- Bubble appearance and behavior remain: gradients/highlights/borders, opacity, motion, gestures, scrolling and notifications.
- No APK/emulator/device validation. Exact-head no-APK verification pending.


Verification trigger: exact-head [verify] for focus-counter and floating-bubble shading changes; unit tests, Kotlin compilation, Android test compilation and lint only. APK and emulator jobs remain disabled.

## 2026-12-24 — Daily Plan launch surface and CI closure

- Replaced translucent backgrounds in the Daily Plan launch hero badge, empty-plan prompt, calendar row and launch cards with opaque theme surfaces. Highlighting remains through the accent border, not a translucent fill.
- Removed the redundant zero-dp shadow modifier/import from the shared AdhkarReadingCard.
- Quran reader card elevations remain intentionally enabled where they implement the approved 3D Mushaf/card presentation; selection/progress tints and modal-only scrims remain semantic/functional.
- Corrected Kotlin syntax cleanup is on main. Exact-head no-APK verification succeeded for commit ed8c4f71; newer source changes are pending their own verification.
- No APK, emulator or device validation performed.


## 2026-12-24 — Cross-screen surface alpha root-cause fix

- Found the remaining shared cause of the shading/bleed-through effect: `MainActivity` assigned an alpha-bearing `glassSurface` directly to the global theme palette. Any ordinary Compose surface using `palette.surface` could therefore reveal content beneath it, making unrelated cards and screens look shaded even when they had no shadow modifier.
- The global palette now receives the pre-composited opaque `effectiveGlassSurface`. Saved glass opacity remains meaningful as an opaque color blend, while dedicated Glass components continue receiving the configured opacity/glow treatment. No feature settings or interactions were removed.
- This addresses the confirmed app-wide alpha leak; remaining local semantic tints and intentional Quran page depth are preserved. Device visual acceptance is still required to rule out platform/display-specific effects.
- No APK or emulator run. Exact-head no-APK verification required.


## 2026-12-24 — My Appointments on main

- Connected the existing My Appointments surface to the V2 Adhkar schedule rules; the screen remains an independent schedule-management view, not a second schedule store.
- Fixed pause/delete for future one-time appointments: mutations now lock the appointment's effective date and match the rule/item identity without incorrectly filtering against today's active range.
- Added one-time appointment date and active-from/active-until context to appointment cards.
- Preserved library content and progress records when a schedule is deleted. No APK or emulator run; exact-head no-APK verification remains required.
- Legacy `DailyPlanDashboardScreen.kt` was not deleted: the active V2 route still calls `currentDailyPlanOperationalDate` from that file. Extract shared date-resolution utilities and prove all remaining references/build inputs before removing the old source path.


## 2026-12-24 — Adhkar appointments center, first implementation

- Added a dedicated full-screen “مواعيدي” management surface reachable from the Daily Plan V2 header.
- The list is sourced from the existing V2 rule bundle and intentionally filters to PlanAxis.ADHKAR; Quran and Prayer schedules are not changed.
- Displays active, due-today, and paused counts; recurrence, placement, time, and status for each upcoming or recurring Adhkar rule.
- Added pause/resume and delete actions. Deleting removes the schedule rule/item only; it does not delete the linked Dhikr or group from the library.
- “Add appointment” reuses the existing Adhkar authoring flow; “Edit” reopens the existing item editor.
- Mutations are guarded by the existing date-closure lock and use the existing rule store. No parallel schedule database was introduced.
- Exact-head verification is required. This is source-only work: no APK, emulator, or device test was run.


Verification trigger: exact-main [verify] for the Adhkar appointments center first implementation. Run unit tests, Android test compilation, Kotlin compilation, and lint only. APK packaging and emulator execution remain disabled.


## 2026-12-24 — Operational date resolver isolation
- Extracted `currentDailyPlanOperationalDate` and `resolveDailyPlanOperationalDate` into `androidApp/src/main/java/ai/bfb/azkar/DailyPlanOperationalDate.kt`.
- The V2 dashboard continues to call the same shared API; the legacy dashboard source no longer owns this cross-route dependency.
- This is a safe preparatory refactor only: the remaining declarations in `DailyPlanDashboardScreen.kt` still require a full reference audit before any deletion.
- No APK or emulator run was performed. Exact-head no-APK CI is being rerun after this refactor.


## 2026-12-25 — Daily Plan Adhkar group presentation

- Replaced the small inline “view group” links with individual Adhkar group cards showing each group's own member count, completed count, percentage and progress bar.
- Preserved group-specific progress contexts, group opening behavior, membership ordering and drag-reordering behavior.
- No Quran, Prayer, reader, content-package or schedule logic was changed.
- Isolated the external Quran-source publishing workflow: automatic push/PR runs now require a change to `tools/build_quranpedia_tafsir_packages.py`; manual dispatch remains available. Adhkar-only commits no longer start that external collection/publish workflow.
- APK and emulator jobs were not run. Exact-head no-APK verification is requested by the following documentation-only [verify] trigger commit.

## 2026-12-25 — Adhkar group progress-context correction

- Individual Daily Plan Adhkar cards now read completion counts from each card's actual `adhkarProgressContextId`, falling back to the group ID only when no separate context exists.
- Target resolution remains group-scoped; group ordering, membership, opening behavior and counters are unchanged.
- No Quran or Prayer behavior changed. No APK build or emulator run was requested; exact-head no-APK verification is pending.


## 2026-12-25 — Appointment source preservation

- `MyAppointmentEntry` now carries the actual `PlanRuleOrigin` from the source collection (`routines` or `scheduledRules`).
- Editing now uses that persisted origin directly; recurrence type is no longer used as a proxy. This prevents recurring scheduled entries from being edited through the routine path.
- Group-card progress-context correction remains in place. No Quran or Prayer behavior changed.
- Exact-head no-APK verification pending. No APK build or emulator run requested.


## 2026-12-25 — Daily Adhkar progress and target alignment

- Group-linked target overrides are now resolved with the actual user-group ID and passed into the reader session, so the reader's per-member target and auto-completion threshold match the group card and ijtihadi rules.
- Group completion summaries now read only the group's contextual counter ledger; unscoped/global daily counts can no longer falsely mark a group member complete.
- Completing a plan reader session resets only the active presentation counters. For unscoped sessions, reset is limited to that session's canonical member IDs; other unscoped daily progress remains intact. Cumulative daily totals remain preserved.
- Manual reset from the in-plan reading card now clears the active count without subtracting already recorded daily totals.
- Daily progress remains date-scoped. Previous-day ledgers are retained, and day closure archives both cumulative and active contextual counts for historical review.
- Added an Android test covering scoped reset of an unscoped session while preserving other members and cumulative totals. Exact-head no-APK verification pending; no APK or emulator run.

## 2026-12-25 — Daily Adhkar presentation continuation
- Main: `8ccf50ae1505724e1542a9d46edb29e0e0b3f249` clarifies schedule editor copy only; recurrence/storage behavior is unchanged.
- The editor supports once-only, daily, weekly, monthly, and yearly recurrence; each selected canonical adhkar is persisted as an independent rule, so later edits can change one item's schedule without changing others. Group links remain a separate one-link rule.
- V11 source asset currently contains 291 master rows. The existing authenticity review queue is triage, not independent authentication. Do not rewrite sacred text, source attribution, virtues, or counts as a cosmetic task; preserve source wording and review editorial classification separately.
- Verification run `51744740827` targets the preceding presentation-doc commit and remains separate from this copy-only commit. Trigger fresh verification for the current main head after this update. No APK or emulator.
- Verification request: current main head includes the schedule-label clarification; run Kotlin tests, Android test compilation, and lint only (no APK/emulator).
- Latest narrow-screen pass: `AdhkarLandingScreen.kt` now caps subgroup and saved-group titles at two lines with ellipsis, preserving count, open, and reorder affordances. Commit `8797a5c6d38d42721f0811055f7bbf84726cf092`.
- Verification-only request after narrow-screen title change: run Kotlin unit tests, Android test compilation, Kotlin compilation and lint; no APK/emulator.


## 2026-12-25 — Adhkar reader responsive and V11 audit

- Reader header now switches below 380dp to a two-row compact arrangement: metadata and management/reorder actions stay together, while completion status gets a dedicated line. Wider layouts keep the centered three-zone header. Commit: `c4b8bce851e685c9a091d7a3a2e4016471b4cbb1`.
- Static source review confirms reader order: metadata/actions, Arabic text surface, counter, then expandable virtue/source details. Narrow-phone layout is source-reviewed only; device-level visual acceptance remains pending.
- V11 source integrity: 291 master rows; importer regression tests assert 288 canonical adhkar, 347 placements across 25 groups. The 31 multi-group memberships in the raw matrix are intentional references; user-group selection deduplicates canonical IDs while preserving first display order.
- Importer test records two by-sheet membership rows without exact subgroup projection; canonical memberships remain preserved and no subgroup is guessed. Source wording is not rewritten.
- The source reliability field is preserved separately as hadith-grade metadata; the importer does not convert a source label of “موثوق” into independent app verification. Keep provenance and editorial review status distinct.
- Verification-only CI must target the current head with `[verify]`; no APK build or emulator run.


## 2026-12-25 — Reader compile correction and weekly schedule layout

- The first narrow-reader-header commit exposed a stray literal source token at the end of `AdhkarReadingCard.kt`; exact-head CI reported a Kotlin syntax error at line 287. Removed the stray token in `5cd1b6b`.
- Weekly recurrence day chips in `DailyPlanAdhkarRuleEditorDialog.kt` now render in two compact rows (4 + 3), avoiding a single seven-chip horizontal row on narrow phones while preserving the Saturday-to-Friday order and multi-select behavior. Commit: `7754a43`.
- Verification of these latest commits is pending; do not treat the reader change or weekly layout as CI-verified until the exact-head workflow succeeds.
- No APK was built and no emulator was run.


## 2026-12-25 — Verification correction

- Fixed the trailing invalid escape at the end of `AdhkarReadingCard.kt` that caused Kotlin parsing to fail at EOF. The earlier CI failure was a source syntax error, not a test assertion failure.
- Weekly recurrence day chips are arranged in two rows (4 + 3), avoiding a single over-wide row on narrow phones.
- Re-run exact-head verification before treating the reader layout change as complete.


## 2026-12-25 — Daily Adhkar verification result
- Exact current `main` head `7c899d9ba3d0bdc05116e978d7b10657b3747975` passed GitHub Actions run `51761583136`: Kotlin compilation, unit tests, Android test compilation, and lint all succeeded.
- The linked-group card source review confirms group member count, completed count, percentage/progress bar, drag reorder, and open action. Progress summaries read date-scoped cumulative/contextual totals and resolve each member's target.
- `MyAppointmentsScreen` source review confirms active/today/other-days/paused filters, pause/resume, and delete-this-schedule-only confirmation.
- No APK was built and no emulator/instrumentation test was run. Phone/tablet visual acceptance remains pending.

## 2026-12-25 — Build 33 and legacy boundary

- Current product code was already merged on `main` at `d06ad594baae4ce18453c3d44625abf0b0b22f51`; the four commits since the prior verified code head `7c899d9` changed documentation only.
- `BUILD_NUMBER` is now 33. The APK-only workflow is configured as Build 33 and triggered from main commit `5e23f577e112e71d21c2806e9eb90139f561e32d`.
- The workflow retains the established stable debug keystore and verifies its certificate against both repository fingerprints, package ID, version code/name, and SHA-256 before uploading.
- Build 33 run `51777886625` produced a provisional artifact before the current scope reconciliation. It is not an approved acceptance build and must not be treated as the user's next test build. No new APK was authorized in the 2026-12-25 audit.
- Legacy boundary: V2 is the only active Daily Plan UI. `DailyPlanDashboardScreen.kt` and old task/store helpers remain only for existing test compatibility; the V1-to-V2 typed migration reader remains for saved user data. Retirement conditions are documented in `docs/architecture/DAILY_PLAN_V2_LEGACY_BOUNDARY.md`.
- No old compatibility source was deleted or reconnected to runtime navigation.


## 2026-12-25 — Daily Plan V2 Adhkar deep consolidation audit

- Scope is limited to Adhkar authoring, display, group navigation, counters/progress, and recurrence inside Daily Plan V2. Quran, Prayer, and bubble work are excluded.
- Audited the active `main` implementation in `DailyPlanDashboardV2Preview.kt` and `DailyPlanAdhkarRuleEditorDialog.kt`. The active screen uses V2 projection data, responsive creation cards (three columns at widths >=660dp; stacked layout below that), date navigation/calendar, and separate Create/View/Achievement workspaces.
- Confirmed the V2 Adhkar view resolves saved user-group links from the existing group tree in display order; presents group headers and member cards; opens a group reader with selected date, target map, group label, group ID, and progress context; and supports group/member ordering. Member counters use date-scoped progress with group context; increment, decrement, and reset are wired, with reset not adjusting cumulative totals.
- Confirmed the editor uses V11 canonical records and explicit placements; filters Morning/Evening/After-Prayer/General/All; expands section/subgroup hierarchy; prevents duplicate placements within the selected group; defaults missing source counts to 1; preserves source text/provenance; supports individual placements, links to saved groups, and composite groups; and exposes period, optional AM/PM time, one-off or daily/weekly/monthly/yearly recurrence, and optional end date.
- Reconciled legacy work rather than merging old snapshots. PR #41 is the integrated Adhkar redesign lineage; PR #228 makes V2 the only active daily-plan runtime; PR #249 carries group identity and scoped progress. Current `main` has the newer group-context, reader, counter, recurrence, and appointment behavior absent from older branch snapshots.
- Compared the relevant branch families, including `feature/daily-plan-dhikr-experience-*`, `feature/daily-plan-dhikr-session-*`, `feature/daily-plan-accountability-*`, `feature/daily-plan-session-visibility-*`, `feat/daily-plan-adhkar-group-context`, `feature/v2-adhkar-management-center-*`, `fix/daily-plan-adhkar-counter-card-*`, `fix/daily-plan-adhkar-immersive-*`, the `fix/daily-plan-v2-*` family, date/time and reader follow-ups, and the old mainline integration branches. The candidate changes either already exist in a newer form on `main`, are superseded by V2 behavior, or belong to retired V1/Quran/Prayer scope. No required Adhkar behavior was identified that should be cherry-picked or merged from those stale snapshots.
- No Daily Plan Adhkar PR is open. Historical PRs are not being reopened. The only open PR returned by the repository search (#241) concerns the Mushaf and is outside this scope; it is intentionally untouched.
- `main` remains the sole source of truth. Do not merge/rebase old branches or create a new work branch. The GitHub connection available for this session supports branch listing/comparison but exposes no branch-delete operation; therefore remote branch refs have NOT been deleted and are not falsely marked deleted. They are retired from this workstream; physical ref cleanup still requires a GitHub branch-delete action.
- This was a source-level audit, not device acceptance. No new Kotlin source changes, CI run, emulator, or APK build were performed.


## 2026-12-25 — Unified Daily Plan Adhkar authoring entry

- Replaced the Adhkar creation card's separate routine/non-routine actions with one **إضافة أذكار** action. Scheduling is configured inside the Adhkar editor for a one-time appearance or daily/weekly/monthly/yearly recurrence.
- Renamed the editor's schedule choices to describe timing (متكرر / مرة واحدة), not user/task categories. Existing recurrence, selected dates, optional time, and end-date behavior remain intact.
- Quran and Prayer creation flows are intentionally unchanged. Internal V2 routine/scheduled storage origins remain preserved for compatibility and safe editing; they are not exposed as Adhkar categories.
- No APK, emulator, or CI run was started.


## 2026-12-25 — Adhkar picker list presentation
- Reorganized the V11 Adhkar picker into nested section, subgroup, and individual dhikr cards with layered 3D edge strips; zero drop shadows and zero tonal elevation.
- Each dhikr card displays the source default repetition count as a compact ×N chip. Source wording for repetition is retained when present; missing numeric defaults display ×1. No separate add-count action is introduced.
- Existing filters, group selection, deduplication, editorial status, and recurrence behavior remain unchanged.

## 2026-12-25 — Text color settings and Daily Plan editor repair

- Added three independent persisted text-color preferences: app primary text, app secondary text, and Daily Plan Adhkar card body text. Empty values inherit the selected theme.
- Appearance Studio now exposes dedicated color pickers for all three roles and resets them with the app's theme colors. Updates persist immediately through the existing SettingsRepository.
- Main theme text roles use contrast correction against active background and surface colors. Daily Plan Adhkar cards opt into the dedicated dhikr text role; other Adhkar reader cards retain their previous color behavior.
- Repaired the malformed AlertDialog/text/Column nesting in `DailyPlanAdhkarRuleEditorDialog.kt` that caused cascading Compose/Kotlin errors.
- Fixed the extra closing brace that had moved the editor body outside its Compose `Column` scope. The correction is committed on `main`; exact-head Kotlin/unit-test/Android-test-compilation/lint verification is now required before packaging. APK build is user-authorized; emulator remains excluded.

- Final verification trigger: exact current `main` head must pass Kotlin compilation, unit tests, Android test compilation, and lint before the user-authorized signed APK is packaged. Emulator remains excluded.

## 2026-12-25 — Daily Plan Adhkar card layout and color pass

- Preserved the complete existing card header data and its order; only the completion presentation changed to a filled status circle when the target is reached and an outlined empty circle while incomplete.
- Reordered the card body to: existing header → dhikr text → one shared row with virtue/source on the right and the unchanged target-first counter on the left → Tasbeeh button.
- Kept the counter actions, target editing, reset confirmation, progress bar, and focus-mode interaction intact. The ordinary Adhkar counter default layout is unchanged.
- Mapped card text to the existing persisted settings: dhikr text, secondary virtue text, source/accent text, and app accent. Completion green is isolated to the header status only; it no longer recolors the counter or Tasbeeh action.
- Source and unit-test changes are on main. Exact-head verification and APK packaging are being run; no emulator.


## 2026-12-25 — Build 36 handoff

- Build number advanced to 36 on `main` for the user-requested APK handoff.
- Included scope: current Daily Plan Adhkar card layout and configurable app/adhkar text colors, plus all previously verified `main` changes.
- Build gate: exact-head Kotlin compilation, unit tests, Android test compilation, lint, stable signing-key verification, then signed APK packaging.
- Emulator is excluded. Do not mark Build 36 complete until the APK artifact and signature/version metadata are verified.


## 2026-12-26 — Daily Plan group creation correction

- Root cause found in the active V2 editor: its “new group” action only composed already-existing groups. It did not create a regular group from the dhikr selected in the same Daily Plan flow; with no saved groups, this made group creation effectively unavailable there.
- Fixed on `main`: the Adhkar editor now offers “إنشاء مجموعة من الأذكار المحددة”, asks for a name, deduplicates canonical V11 dhikr IDs, and submits a group-link draft. The Dashboard persists those IDs on the new user group and links that group into the selected date/schedule.
- Existing canonical dhikr records remain single-source; groups contain references only. Existing composite-group behavior is retained.
- Commits: `33ebdd8` (editor flow), `2cbfeac` (persist membership), `96116ab` / `29c759d` (domain test coverage).
- Build 36 was not a functional implementation commit: its source diff only reserved the build number and updated documentation. Do not treat Build 36 as visual acceptance of the card or color changes.
- Current verification status: not yet run on this exact head. No APK or emulator.


## 2026-12-26 — Active V2 group-card wiring

- Further audit found the dedicated `DailyPlanAdhkarCard` component was not used by the active linked-group rendering path. The V2 screen rendered only a compact group summary and “فتح المجموعة”; this explains why the agreed card layout did not appear in the user's normal plan view.
- Fixed the active group presentation to resolve each member from the canonical V11 record and render the dedicated card directly under the group summary. Counter increments, decrements, and reset use the selected plan date plus the group's progress context; card text receives the existing persisted `palette.adhkarText` role.
- Group manager options now include canonical IDs plus legacy placement-ID aliases to keep both new canonical groups and older saved memberships editable.
- Source commits: `068264c` (active card rendering), `c341f35` (canonical/legacy group-manager options).
- Source-level integration is complete; exact-head Kotlin/unit-test/Android-test-compilation/lint verification has not yet been observed. No APK/emulator.


- Existing-group authoring is now canonical as well: when V11 placements are selected with an existing group chosen, the editor merges their canonical content IDs into that group's membership and links the group once. Legacy placement IDs are normalized to canonical IDs during that membership update; the group repository snapshot is restored if plan-rule persistence fails.
- Ungrouped one-off Adhkar items now render as Daily Plan cards; items already represented by a linked group are not rendered a second time.


- Canonical group IDs are now handled end-to-end: the Daily Plan group preview resolves canonical records directly; “add group contents” maps each record to one V11 display placement; the main Adhkar reader maps group canonical IDs back to display placements and restores visibility against those placements. This preserves legacy placement-ID groups while making new groups canonical.
- Final active view path now renders group members and direct one-off items using `DailyPlanAdhkarCard`; selected-group additions update the group tree and create/reuse one group link. Primary/secondary app text and dedicated card-body text remain independently persisted and are passed through contrast correction.


## V12 source reconciliation — 2026-12-26

- Active app model remains the existing 28 master-matrix groups and 579 placements; no group reclassification was activated.
- Audited the 26 actual workbook group tabs separately: 605 source rows, 588 canonical placements after same-tab deduplication, and 591 after the approved split of source record 210. This projection is stored under `source_sheet_projection`.
- Nineteen master records are absent from the 26 actual tabs but retain their original master-matrix group memberships.
- Source record 210 is split into 210/409/410/411 in the source-tab audit projection at positions 17–20 of `أذكار وأدعية الصلاة`; new IDs do not alias source ID 210.
- Importer now honors active master-matrix local numbers and avoids applying the V11-only Al-Mulk fingerprint check to V12 record 69.
- Quran text gate remains open: 181 referenced records, 27 with omission markers. No text was guessed. Exact-head verification is queued/running; no APK or emulator.
- Taxonomy choice (28 master groups vs 26 actual tabs) requires user approval before changing the active app groups.
- Audit: `docs/content/V12_SOURCE_MEMBERSHIP_AND_QURAN_AUDIT_2026-12-26.md`.


## 2026-12-26 — Daily Plan Adhkar card status

- Updated `DailyPlanAdhkarCard.kt` on `main` in commit `ff103f426281c51c5433f2dd897f152ccd175d86`.
- Header now shows completion status only (`مكتمل` / `غير مكتمل`); the duplicate target/achieved label was removed.
- The dedicated counter row still displays target first, virtue/source remain alongside it, and the tasbeeh action remains below.
- This is a source-level correction only. Compilation/test verification is pending; no APK or emulator was run.

## 2026-12-26 — Daily Plan completion marker

- [x] Enlarged the card-header completion indicator to a clear 14dp circle: filled green for `مكتمل`, empty outlined circle for `غير مكتمل`.
- [x] Kept the existing status text and all other header fields/layout unchanged.
- [ ] Exact-main Kotlin compilation, unit tests, Android test compilation, and lint; no APK or emulator.

- Follow-up: the filled green `مكتمل` circle now contains a centered white check mark; the hollow `غير مكتمل` circle remains unchanged.


## 2026-12-26 — V12 editorial status integration

- V12 canonical source now carries editorialStatus for all 388 records: 90 verified, 252 under_review, 39 ijtihad, 7 rejected.
- Importer now maps explicit V12 editorialStatus values to VERIFIED / UNDER_REVIEW / IJTIHAD / REJECTED, retaining the legacy fallback for older assets.
- Android asset-import test asserts representative status mappings (verified, rejected, ijtihad, under_review).
- The status layer is conservative: only records with no blocking wording/source/count/context issue were marked verified. Data corrections and full Quran/dua text completion remain pending.
- No APK built; no emulator run.


## 2026-12-26 — V12 text completion update

- Completed the 14 Quranic texts that were actually incomplete; removed stray ellipsis markers from 10 complete verses. The remaining markers are limited to two partial duplicate rows (52,159) and composite row 342.
- Completed the full supplications in IDs 305 (sleep), 343 (istikhara; source corrected to Bukhari 1166), and 350 (Arafah; grade remains disputed).
- Added verificationSource to the corrected records and duplicateOf markers for 52→53, 159→158, and 344→343. No records or group memberships were deleted/changed.
- Editorial status counts: 90 verified, 252 under_review, 39 ijtihad, 7 rejected.
- Importer maps editorialStatus; Android asset-import test includes representative status checks and completed-record checks.
- ID 342 remains a composite to split. Duplicate consolidation is flagged but not yet applied. No APK built; no emulator run.


## Current content status — 2026-12-26

- V12 source has 90 verified, 252 under_review, 39 ijtihad, and 7 rejected records.
- The 14 incomplete Quranic texts and three truncated supplications have been completed in JSON. Two partial duplicate rows (52,159) and composite record 342 remain to consolidate/split.


## Daily-plan adhkar card text themes — 2026-12-26

- Six selectable text-color presets are present in the daily-plan card appearance settings: emerald, blue, turquoise, purple, burgundy, and amber.
- Presets use the existing persisted adhkar text-color preference; the custom HEX picker remains available.
- The daily-plan card completion indicator remains a filled green circle with a white check when complete, and an empty outlined circle when incomplete.
- Header, target/achieved counter order, and card geometry were not changed by this theme addition.
- CI verification is pending; no APK or emulator run was performed.


## 2026-12-26 — User-requested APK build

- User explicitly requested the next update-compatible Debug APK.
- Build gate is authorized for the current `main` state; V12 remains excluded from the active runtime source until its separate approval gate.
- The release workflow must complete Kotlin/tests/lint and stable signing-key verification before packaging. No emulator run is authorized.


## 2026-12-26 — Adhkar group-first correction
- Observed APK feedback: name confirmation appeared, but the old Adhkar picker remained after confirmation.
- Root cause: the name dialog was added without gating the old authoring dialog; legacy split-mode and destination-group controls were still rendered.
- Main commit `bfb994a3bffd5932163d357eec2c996ef11915e8` gates the selector behind name confirmation and hides legacy creation controls from the new-group path. Selection is a collapsed V11 hierarchy (section / subgroup / individual dhikr); saving creates one named canonical group and links it through V2.
- Verification workflow must run on the updated source head. No device acceptance is claimed; no APK has been rebuilt for this correction yet.


## Current handoff — 2026-12-26 (adhkar group authoring)
- Latest authoring isolation commits: `9934a579`, `595ed631`, `09825f6f` on `main`.
- New creation path: `DailyPlanAdhkarGroupFirstDialog.kt` (group name first; V11 section/subgroup/item selection; schedule and recurrence).
- Former mixed editor renamed to `LegacyDailyPlanAdhkarRuleEditorDialog` and retained for existing legacy linked-group edits only. New-group creation no longer enters that code path.
- Data and migration readers were not deleted; the isolation target is the authoring UI/call path, preserving old saved data.
- Status: source separation and static symbol audit completed; automated compile/test and device verification are still pending. No APK has been built for this change.


## Latest handoff — 2026-12-26: Daily Plan adhkar group replacement
- Active creation component: `DailyPlanAdhkarGroupFirstDialog.kt` only.
- Removed `DailyPlanAdhkarRuleEditorDialog.kt` (the mixed legacy editor), `NewCompositeGroupDraft`, legacy group selection/delegation and `DailyPlanAdhkarRuleRepository.updateGroupLink`.
- New group storage: V2 plan rules; every member carries `adhkarGroupId`, `adhkarGroupName`, and its own V11 canonical/source-placement IDs. No global user-group tree is used by Daily Plan creation or display.
- Selection reset: all new-group entry points clear stale edit state and increment `adhkarEditorSession`; the editor keys all selection and schedule state to that session. New groups start with zero selected items and all checks can be removed.
- Legacy active V2 group-linked members are purged by `DailyPlanRuleStore.load()`; only records with no group identity or with the new plan-owned group name survive. Immutable closed-day archives are not rewritten.
- New test: `planOwnedAdhkarGroupsRoundTripAndLegacyGroupItemsArePurged`.
- Status: implementation committed; CI verification pending. No APK built and no emulator run.


## 2026-12-26 — Unified adhkar group editor kickoff
- Baseline: main commit `532c0dcf0956b0bf5547f5530fb9f7b68db1a855`.
- Approved scope: one shared create/edit experience for Daily Plan groups and all user-created adhkar groups; group name first, reversible member selection, edit preloading, add-new-personal-dhikr, and removal of duplicate legacy editors after migration.
- Preserve one canonical dhikr record with group membership by ID; preserve source text, IDs, counts, progress, and historical closures.
- Keep Daily Plan persistence behind its V2 plan adapter; share authoring UI/validation without unsafe cross-store migration. Canonical encyclopedia taxonomy is unchanged and remains approval-gated.
- Specification: `docs/daily-plan/UNIFIED_ADHKAR_GROUP_EDITOR_2026-12-26.md`.
- [x] Added shared `AdhkarGroupMemberPicker.kt` with search, reversible individual/section/subgroup selection, and selection retained outside filtered results.
- [x] Integrated the shared picker into `DailyPlanAdhkarGroupFirstDialog.kt`.
- [ ] Integrate the same picker/editor into `UserDhikrGroupManagementPanel`; merge details and member editing into one edit path.
- [ ] Add new personal dhikr directly from the shared picker and select it immediately.
- [ ] Audit/migrate all remaining group create/edit entry points; remove old paths only after caller migration.
- Status: partial implementation committed; global manager integration, add-new-dhikr, regression tests and exact-head CI remain pending. No APK or emulator.

## 2026-12-26 — Unified group editor implementation update
- Shared picker is now integrated into both Daily Plan and the global user-group manager.
- Global create/edit is one dialog: name, description, color, members, and order. The old separate member-edit dialog/button has been removed.
- Group details and ordered member IDs are saved by one controller mutation; regression tests cover atomic create/edit and duplicate member/name rejection.
- New personal dhikr can be created from the global group member picker, saved once to the personal library, and selected immediately. Daily Plan's picker now also includes existing personal-library dhikr through stable synthetic placement references; the canonical record remains in the personal library.
- Canonical V11/V12 taxonomy and existing records remain unchanged. Daily Plan still uses its V2 persistence adapter.
- Latest main: `5d4456e393133b56fbf68c6de02a9be94f9f2fa1`.
- Verification: run `51987032990` is in progress; previous run `51986768524` exposed a public/internal visibility error, corrected in the latest commit. No APK or emulator.

## Unified user adhkar groups — 2026-12-27
- Daily-plan group creation now persists through `UserDhikrGroupManagementController` and `SharedPreferencesUserDhikrGroupRepository`, using the same canonical user-group ID and membership records as the main group manager.
- Daily-plan-created groups store canonical V12 dhikr IDs once as direct membership; plan items reference the same group ID. Failed plan-rule persistence attempts roll back the just-created shared group.
- V12 quality audit now records `resolution_code` and `source_evidence_preserved` for all 12 follow-ups. The count-path regression assertion checks Abu Dawud in the source field, where the citation is actually stored.
- Verification pending for commits `0498ddc`, `6ffec71`, and `8855541`. No APK or emulator run.

## Current handoff — 2026-12-27: unified adhkar groups (latest)

- Latest implementation head before this handoff: `9eb3469f7a3f2aa6ba64902305955c602d7389fa` on `main`.
- Both entry points now use the same `UserDhikrGroupManagementController` and `SharedPreferencesUserDhikrGroupRepository`: the global group manager and Daily Plan.
- Daily Plan new-group creation receives the active V12 `ContentPackage`. Complete V12 source groups/subgroups are stored as `UserDhikrSourceSelection` references; only selected items not covered by those references are stored as direct canonical members. Duplicate canonical IDs are removed.
- V12 placement/content maps are preferred when rendering and editing plan entries. V11 remains only as a compatibility reader/editor for previously saved V11 placement IDs; new group authoring does not use V11.
- Added regression tests for whole-group references, subgroup references plus direct members, partial selection behavior, and legacy rule archival.
- Legacy plan-owned IDs beginning `plan-adhkar-group-` and old linked items without a group name are removed from the active V2 rule bundle. Before cleanup, the original raw rule bundle is saved once under the inert archive key `legacy_adhkar_group_rule_bundle_archive_v1`; it is not read by projection. Existing progress keys are not deleted.
- The old global group preference namespace `azkar_custom_groups` is consulted only by the one-time V1/V2 migration in `SharedPreferencesUserDhikrGroupRepository`; successful migration writes V5, archives old payloads, and clears old keys. Integrity failures preserve both stores.
- Remaining compatibility scope: historical date-keyed Daily Plan payloads, `LegacyDailyPlanTaskMapper`, `DailyPlanLegacyPayload`, migration staging/journal data, and immutable closure snapshots remain. The current migration coordinator stages and verifies; do not delete these paths or claim complete historical migration until a lossless commit/readback and progress/closure acceptance test exists.
- Exact-head CI for the latest code is pending. No APK was built and no emulator was run.

### 2026-12-27 — Unified adhkar group save scope
- Fixed the Daily Plan group-save callback to instantiate and use the shared `UserDhikrGroupManagementController` within the callback's own scope; rollback uses the same controller instance.
- The change is committed on `main` as `249ef321d677e037f0f775d3259f5352847f347e`.
- Kotlin/unit-test/lint verification is pending; no APK build or emulator run was requested or performed.

### 2026-12-27 — Daily Plan/group-manager persistence parity test
- Added an Android unit regression test that derives V12 source/subgroup references from Daily Plan selections, saves them through `UserDhikrGroupManagementController`, reloads the group, and verifies canonical IDs, direct IDs, and source references survive unchanged.
- Test commit: `4ca18492d1b116a226fc3f07fb0bbde9d53676af`. Exact-main verification is now queued by the `[verify]` commit; no APK or emulator.


## 2026-12-27 — V12 full structural audit
- Audited the current V12 source JSON on `main`; report: `docs/content/V12_FULL_AUDIT_2026-12-27.md`.
- Confirmed 388 preserved master/source-history records, 385 canonical dhikr, 28 parent groups, 44 subgroups (42 source-derived + 2 curated), and consistent master↔group membership references.
- Confirmed 3 explicit source aliases, 42 intentionally blank names, 357 linked editorial-review records, and 6 normalized-text pairs requiring contextual review rather than automatic merging.
- 171 parent-group placements remain unassigned to a subgroup; they are not missing from parent groups. Taxonomy changes remain approval-gated.
- No content or taxonomy was changed; no APK/emulator.

## 2026-12-27 — Legacy isolation checkpoint and compiler correction

- Fixed the nullable cross-module `adhkarGroupId` smart-cast in `DailyPlanRuleStore.isLegacyAdhkarGroupItem` by capturing the property once before validation. Code commit: `426e96a`.
- Reconfirmed the only routed Daily Plan screen in `MainActivity` is `DailyPlanDashboardV2Screen`; `DailyPlanDashboardScreen.kt` is a non-routed V1 compatibility shell.
- The old global-group preference keys (`custom_dhikr_groups_v1/v2`) are confined to the one-time migration/archive adapter. The active group repository persists the canonical V5 store and archives the legacy payload before clearing old keys.
- Legacy date-keyed plan payloads, their mapper, staged migration journal/progress, and immutable closure snapshots remain isolated compatibility/read-only sources. They are not eligible for deletion until a lossless migration acceptance test proves preservation of adhkar progress, Quran page progress, prayer records, and closed-day snapshots.
- Active V2 still contains explicit legacy read fallbacks for previously saved entries; new authoring must not add new legacy payload dependencies. Full legacy removal is therefore **not closed**.
- Exact-main CI is required after the compiler correction. No APK build or emulator run.


## 2026-12-27 — V12 audit regression tests aligned with runtime catalog
- Corrected stale V12 test expectations: `group_catalog` is the 589-reference runtime catalog (not the 579-reference source matrix); `subgroup_catalog` contains 44 total subgroups (42 source-derived + 2 curated runtime). Imported canonical source placements remain 576 and imported source subgroups remain 42.
- Added assertions for exact `master_items[].group_ids` ↔ `group_catalog[].item_ids` parity, unique subgroup IDs, valid parent/item references, required evidence/count metadata, and preservation of six contextual duplicate-review pairs.
- Updated unit and instrumentation assertions only; no V12 content was changed. Verification workflow is being triggered with `[verify]`; no APK or emulator.


## 2026-12-27 — V12 duplicate-pair contextual review
- Corrected the subgroup-reference audit count: 432 total references = 410 in 42 source-derived subgroups + 22 in 2 curated runtime subgroups. The 171 unassigned references are still valid parent-group members, not missing dhikr.
- Reviewed all six normalized-text pairs. Five remain separate/on hold because counts, contexts, or source numbering differ. Pair 225/305 is the only clear canonical-merge candidate: same full dua, one-time count, Muslim 2713, and shared review; merge would preserve both source IDs and union memberships while correcting the unsupported sorcery/envy benefit wording from record 225.
- No content or group memberships were changed during this review. The 225/305 merge remains a provenance-preserving follow-up, not an automatic deletion.

## 2026-12-27 — V12 matrix assertion correction

- CI run `52054662329` completed with 5 unit-test failures; Kotlin compilation and Android test compilation passed.
- Retrieved the published Gradle test report. Failures were stale V12 expected placement/membership counts: source importer produced 586 placements while 3 tests expected 576; the group membership expectation was already corrected on current main from 579 to 589.
- Updated remaining placement expectations to 586 in `AzkarEncyclopediaJsonImporterTest` and `ContentPackageJsonCodecTest`. Canonical source JSON was not modified.
- New V2 adhkar authoring remains free of legacy payload writes. Migration/read compatibility paths remain isolated pending lossless legacy progress and closure archive parity tests.
- Re-run unit tests, Android test compilation, Kotlin compilation and lint on the latest main before closing this checkpoint. No APK build or emulator.

## 2026-12-27 — V12 canonical duplicate resolution 225/305

- Confirmed 225 and 305 are the same complete dua, same Muslim 2713 source, same one-time count, and same linked editorial review.
- Canonicalized 225; retained the complete source row 305 with `duplicateOf: 225`, original name/text/benefit/source/group rows, and source identity.
- Canonical 225 now records source IDs 225 and 305 and both count variants. Its unsupported sorcery/envy-specific benefit was corrected; the original benefit remains in `source_benefit_original`.
- V12 now declares 384 canonical dhikr across 388 preserved source-history rows and four explicit aliases (52→53, 159→158, 344→343, 305→225). No source row or membership was deleted.
- Runtime canonical placements remain 586 (576 source-derived + 10 curated); source matrix references remain 579. The importer resolves 305 into 225 and unions all three group placements.
- Updated V12 structural audit and regression tests. Exact-main CI is the remaining gate. No APK or emulator.

## 2026-12-27 — V12 daily ruqya JSON refinement

- Updated the authoritative V12 JSON on main (blob `cdbaa128a7850315e04b081adf7ea43f2999c651`).
- Split the curated daily-plan subgroup into two consecutive collections: Quranic verses included in ruqya related to sihr (IDs 1, 8, 17, 19, 43, 48, 84, 179), followed by general ruqya/supplications accompanying ruqya (IDs 249, 252, 259, 261, 262). Existing canonical records are referenced; no text payloads were copied.
- Corrected unsupported benefit claims for 249, 252, 259 and 261; preserved each prior benefit in `source_benefit_original`.
- Corrected unsupported fixed-three defaults for 249, 252, 259 and 261 to an app default of one; preserved original source count variants and documented that the default is not a Sunnah-specific count.
- Updated subgroup catalog to 45 total (42 source-derived + 3 curated), while preserving 432 subgroup references and full parent coverage.
- Record 305 remains a source-history alias of canonical 225; importer regression tests assert that it never becomes a second displayed dhikr.
- Regression tests now cover the split, preserved variants and corrected counts. Exact-main CI remains the acceptance gate. No APK or emulator.

## 2026-12-27 — V12 second count-consistency sweep

- Updated V12 source blob to `48fa2146ccb0ff1fef59008d5923f5ea6e9c80a3`.
- Found 32 additional records whose completed editorial review explicitly rejected a fixed count, while their runtime default still displayed three or “one or three.” Corrected their operational default to one.
- Together with the four ruqya records corrected in the previous pass, 36 records now align with the review's no-fixed-count decision.
- Preserved original source count wording in `source_default_count_original` and `count_variants`. Explicit ijtihadi counts 3 for records 136, 223 and 257 remain separate and unchanged.
- Added importer regression assertions for all 36 defaults and the three retained ijtihadi alternatives. A scan for review text rejecting fixed counts versus a still-fixed 3/7/100 default returned no remaining matches.
- The 384 canonical records, 388 source-history rows, 28 groups, 586 runtime placements and 45 subgroups remain unchanged. Exact-main CI is pending; no APK or emulator.


## 2026-12-27 — Adhkar side curtain UX pass

- Audited the active curtain in `MainActivity.kt` and its existing experience-preferences section; kept the existing screen, preference namespace, and saved ordering data.
- Removed the hamburger/menu-button opening path and the empty-state “browse sections” button. The curtain is opened from the enabled physical screen edges only.
- Added reverse swipe-to-close from the drawer's inner edge; vertical scrolling and drag handles remain separate.
- Unified the visual language of list categories, subgroups, and action cards with larger rounded surfaces, clearer selected states, and more legible icon/title sizing.
- Added drag-and-drop reordering for personal adhkar groups using the existing canonical group repository and reorder policy; category, subgroup, and dhikr reorder paths remain in place.
- Updated curtain settings copy and edge toggles to match the edge-only interaction; legacy `showHamburgerTrigger` storage is retained for backward compatibility but is no longer surfaced or used by the UI.
- Prevented a blank curtain item state: the icon/label settings now always leave at least one visible identifier, and the settings guidance matches the actual inner-edge close gesture.
- No new screens, source paths, preference keys, or JSON changes. Exact-main Kotlin/tests/Android-test-compilation/lint verification is pending; no APK or emulator.


## 2026-12-27 — Curtain legacy-layout removal

- Re-reviewed the live drawer implementation and found that persisted `LIST` / `COMPACT_LIST` presentation values still selected the legacy vertical category layout; the settings screen also continued to expose all three presentation modes.
- Made the drawer use one canonical card presentation regardless of older saved values, removed the legacy layout selector from settings, and normalize future curtain preference saves to `GRID_CARDS`.
- Refined shared action/personal-group cards and subgroup cards so the same rounded, outlined, selected-state language is used throughout the drawer.
- Kept existing navigation, group/category/subgroup/dhikr ordering, edge gestures, preference storage namespace, and screen route unchanged. No JSON or new screen/path.
- Verification is required on this exact main head. Previous run `52096673735` failed only in 11 V12 importer/content tests; Kotlin compilation and Android test compilation had completed before unit-test failure. No APK or emulator.


## 2026-12-27 — Curtain renderer cleanup

- Removed the dormant legacy vertical-list renderer from `MainActivity.kt`; the active curtain now has one card/grid category renderer, not a hidden fallback branch.
- Removed the redundant raise/lower category menu actions because drag handles are the single reorder interaction; category rename remains available.
- The prior compatibility fix still ignores saved `LIST` / `COMPACT_LIST` values and the settings UI no longer exposes those modes.
- The same existing drawer route, ordering persistence, and group data remain in use. No new screen/path and no JSON change.
- Exact-main `[verify]` is the acceptance gate; no APK or emulator.


## 2026-12-27 — Daily Plan implementation audit

- Active route verified as V2 only: Create / View / Achievement. Removed the dormant routine/non-routine dual-action renderer from the creation axis card.
- Confirmed Adhkar name-first group creation uses V12 and writes schedule/time into V2; corrected stale V11 wording in the V2 presentation.
- Quran view cards, reader launch, page progress and completion check are present; multi-target named Quran group authoring remains open.
- Prayer defaults/settings/custom goal editor are connected; approved prayer-time reminder sequence remains open.
- Archived the unused legacy launch panel. V1 dashboard remains archived. V1 historical data is preserved; unverified dates are kept out of V2 until migration parity is proven, with the reason now surfaced in the UI.
- Verification: run 52097971973 compiled Kotlin but failed 11 V12 importer/content tests (228 passed); latest exact-main verification is required. No APK/emulator.


## 2026-12-27 — V12 source import blocker confirmed

- Read-only audit of bundled V12 found `master_items` = 406 while `total_source_records` = 388 and `total_unique_items` = 395; canonical count after `duplicateOf` resolution is 395.
- Importer strict count validation throws before package installation. Additional parity scan found 12 group-catalog membership mismatches and 11 subgroup coverage mismatches.
- MainActivity consequently receives no active V12 package; the Daily Plan Adhkar source picker cannot load. Added a visible import diagnostic on the Adhkar creation card.
- JSON was not modified; importer validation was not weakened. Reconcile V12 source separately before enabling the picker.

## تحديث 2026-12-27 — فهرس أدعية الأنبياء
- أضيف فرع «أدعية الأنبياء» 🕊️ داخل مجموعة «أدعية القرآن» في `azkar-encyclopedia-v12.source.json`.
- الفهرس يربط 30 موضعًا قرآنيًا موجودًا بالفعل عبر 13 نبيًا، دون إنشاء سجلات نصية مكررة أو تغيير عضويات مصفوفة المصدر.
- أضيف حقل `icon` إلى بيانات الفرع، وعُدّل عرض قائمة الفروع لإظهار 🕊️ بجوار «أدعية الأنبياء».
- العدد والتوقيت مفتوحان؛ لا يُنسب للفهرس فضل أو تخصيص تعبدي مستقل.
- إحصاءات الفروع بعد التحديث: 109 فروع، 414 عضوية مصدرية، و249 إحالة تشغيلية موضوعية.
- التحقق المطلوب التالي: تشغيل اختبارات استيراد V12 واختبارات واجهة قائمة الأذكار عبر CI.

## تحديث 2026-12-27 — أيقونات المجموعات ومراجعة أدعية الأنبياء
- أضيف حقل `icon` إلى جميع المجموعات الرئيسية الـ28 وجميع الفروع الفرعية الـ109 في JSON.
- أصبحت قائمة الأذكار تقرأ رموز المجموعات والفروع من ملف V12 نفسه وتعرضها بدل رموز المجلد/السهم العامة.
- راجعنا فهرس أدعية الأنبياء: 32 موضعًا، مع إزالة إحالتين جزئيتين متداخلتين (61 و65) والإبقاء على السجلين الأشمل (60 و66)، وإضافة الدعاء النبوي «ربنا آتنا في الدنيا حسنة» (12) لثبوته في الصحيحين.
- وُضّح في وصف الفهرس الفرق بين الدعاء القرآني الصريح، والدعاء المأمور به للنبي ﷺ، والدعاء الثابت في السنة.
- أضيفت اختبارات تغطي وجود الأيقونات وعدد عناصر الفهرس ومنع تكرار الإحالات.
- لم يُبنَ APK؛ انتظار نتيجة تحقق GitHub Actions.


### تغطية ناقصة رُصدت خارج السجلات الحالية
- توجد أدعية قرآنية أخرى لأنبياء غير ممثلة بعد كسجلات مستقلة في مصدر V12، منها: إبراهيم (14:37)، زكريا (3:38)، موسى (7:151، 28:16)، شعيب (7:89)، وسليمان (38:35). سُجلت كفجوات تغطية ولم تُنشأ لها نصوص جديدة في هذه الدفعة.


## 2026-12-27 — Deep Obsidian Matte Home isolation

- Confirmed Deep Obsidian Matte as the Home visual direction: matte near-black / warm ivory with restrained non-glossy gold; light mode uses warm ivory and muted gold.
- Removed the duplicate legacy «ورد اليوم» hero; the single canonical «الخطة اليومية» card remains and retains its live V2 progress and task preview.
- Removed the duplicate «آخر موضع قراءة» card; the Quran quick-access card remains the single resume entry and still displays the saved page.
- Replaced Aurora-named Home card renderers with Deep Obsidian Home progress/action renderers and removed the Emerald/Aurora-specific Home background branch.
- Preserved the existing Home route, actions, data, Home Studio overrides, image background support, and all non-Home routes. No new screen, route, source path, JSON edit, or V1 data deletion.
- Historical V1 data and verified-migration safeguards remain isolated in their existing migration layer; they are not rendered as a fallback Home dashboard.
- Verification/device acceptance pending on the exact commit. No APK or emulator.


## إغلاق مسار الرئيسية وتجهيز دمج V12 — 2026-12-27

- أُغلقت تعديلات تنفيذ الرئيسية على main وفق مرجع Deep Obsidian Matte، مع عزل بقايا واجهة V1 المرئية والإبقاء على بيانات V1 وضمانات الترحيل.
- تحقق المصدر على commit e18d01c4d8e845d2918194dedfbeb90a4c1a12b1 من إزالة بطاقات V1 المكررة وأسماء Aurora القديمة ومسار Emerald/Aurora الخاص بالرئيسية.
- انتهى GitHub Actions run 52103584196 بالفشل في testDebugUnitTest: اكتمل 239 اختبارًا، نجح 228 وفشل 11 اختبارًا تخص استيراد/توافق موسوعة V12. فحوصات Kotlin compilation وAndroid test compilation وLint اكتملت، وفحص مصدر القرآن والأيقونة نجح.
- لم يُبنَ APK ولم يُشغّل محاكي. ملف V12 الحالي لم يُعدّل في هذا الإغلاق؛ ننتظر ملف V12 الذي سيقدمه المستخدم لدمجه ومطابقة اختبارات الاستيراد.
- مسار بناء APK القادم جاهز من ناحية Workflow: يتطلب التحقق الناجح ومفتاح Debug الثابت المطابق للبصمة المثبتة، ويحافظ على هوية التطبيق والتوقيع القابل للتحديث. لن يبدأ البناء قبل دمج V12.
- نقطة الاستئناف الوحيدة: استلام V12 ← تدقيق الفروقات والعضويات والمعرفات دون فقد أو تكرار ← إصلاح الاختبارات ← تحقق كامل ← بناء APK واحد قابل للتحديث.


## V13 revision 5 — 2026-12-27

- Added canonical record 449: «اللهم إن هذا إقبال ليلك وإدبار نهارك وأصوات دعاتك فاغفر لي»; cited Abu Dawud 530 and Tirmidhi 3589.
- The report is disputed in grading (Al-Albani: weak; Ibn Hajar: hasan). Its reported occasion is the Maghrib adhan. It is linked to both morning and evening collections at the user's request, but the morning placement is explicitly organizational only and does not claim an established morning Sunnah.
- Added empty expandable main category «الأحاديث القدسية» (group_029). No Qudsi text was inserted before individual source and grading review.
- V13 remains an independent draft; V12 and the app's canonical dataset remain unchanged. V13 validation passed in GitHub Actions run 52128246658.
- Commit: 0dc8fc27ab3ae2e27cf421d6ff75a3da22f40800.


## V13 revision 6 — Hadith Qudsi batch 1 — 2026-12-27

- Added seven reviewed Hadith Qudsi records 450–456 to the dedicated group_029: Muslim 2577 (Abu Dharr), Bukhari 7405/Muslim 2675 (Abu Hurayrah), Bukhari 6502 (Abu Hurayrah), Bukhari 6491/Muslim 131 (Ibn Abbas), Muslim 395 (Abu Hurayrah), Tirmidhi 3540 (Anas), and Bukhari 1904/Muslim 1151 (Abu Hurayrah).
- Recorded narrator, exact collection reference, grading, source links, and known wording variants separately. Tirmidhi 3540 retains both al-Tirmidhi's “hasan gharib” and al-Albani's “sahih” assessment.
- These are reading/study texts, not repeated adhkar; no devotional repetition count or timing was assigned.
- Added seven records as curated runtime memberships only. Source matrix, all earlier records, and original classifications remain unchanged. V12 remains unchanged; V13 remains an independent unmerged draft.
- GitHub Actions V13 validation: PASS — run 52128705162.
- Commit: ba0374a7ca64992d9156810801cc6da1546dab1e.


## V13 revision 7 — Hadith Qudsi batch 2 — 2026-12-27

- Added three further verified Hadith Qudsi records 457–459: «أعددت لعبادي الصالحين» (Bukhari 3244 / Muslim 2824), «أنا أغنى الشركاء عن الشرك» (Muslim 2985), and «إذا أحب عبدي لقائي» (Bukhari 7504 / Muslim 2685).
- Recorded narrators, source references, grading, and context/wording notes. All are study texts, not repeated adhkar; no devotional count or timing is assigned.
- V13 now contains 10 Hadith Qudsi entries (IDs 450–459), 436 master records, and 425 unique canonical records. Source matrix and earlier records remain unchanged.
- GitHub Actions V13 validation: PASS — run 52128894185. Android verification/build jobs were skipped; no APK was built.
- V12 remains unchanged and canonical for the app; V13 remains an independent unmerged draft.
- Commit: 6150ab423eaf8e22d11cb1892ae97fe1c8430420.

## 2026-12-27 — Unified counter system: approved behavior and implementation gate

- Confirmed V12 remains the only Android runtime content source. V13 stays a separate draft under work; do not merge it or redirect the app until the user explicitly approves a completed V13.
- Approved one app-wide operational-day preference with exactly three choices: midnight (00:00 / 12:00 AM), Fajr-to-Fajr, and Maghrib-to-Maghrib. The selected choice must govern every daily counter and daily summary, not only Daily Plan. Preserve and migrate the existing Daily Plan preference without resetting user data.
- Approved counter layers: (1) independent progress for each dhikr placement inside each group, (2) daily total across all successful dhikr increments within the selected operational day, (3) lifetime total per canonical dhikr across its group placements, and (4) one app-wide lifetime total across all adhkar. The app-wide total increments once per accepted tap and is corrected by a genuine undo/decrement; presentation reset, hiding completed items, group reset, and operational-day rollover must not erase lifetime history.
- Daily rollover changes only the daily aggregation window; it must not clear placement progress, canonical lifetime totals, or the app-wide lifetime total. Hide/show is presentation-only. Reset actions must state their scope and never silently erase another counter layer.
- Implementation is not yet complete. Current code has a Daily Plan-only operational-day preference, canonical lifetime totals, and an activity event log pruned to 365 days; it does not yet provide one global preference across all counter surfaces or a durable all-time aggregate. Do not report this specification as shipped until code, migration, tests, and UI are verified.
- Approved behavior documented in docs/UNIFIED_ADHKAR_COUNTER_SYSTEM_SPEC.md. V12 remains active; V13 remains isolated. The three operational-day choices are midnight (00:00), Fajr-to-Fajr, and Maghrib-to-Maghrib for the whole app. The counter contract includes per-placement, daily aggregate, canonical lifetime, and app-wide lifetime totals. Implementation and tests remain pending; do not describe this as shipped.

## 2026-12-27 — Legacy settings retirement requirement
- The new shared operational-day setting must be the only live setting. Migrate the old Daily Plan preference once, verify persistence, then remove/deactivate old controls and runtime reads. Never keep parallel settings or sync loops. Preserve unrelated preferences and all counter history. Implementation pending.

## 2026-12-27 — Prayer-aware unified operational-day implementation started
- Added `OperationalDaySettingsRepository` as the shared app-wide source for the three approved modes. It performs a one-time migration from `azkar_daily_plan_operational_day_v1`, verifies the new value, gives an existing shared value precedence, and retires only the old operational-day preference key.
- Added the app Settings selector for midnight, Fajr-to-Fajr, and Maghrib-to-Maghrib. Fajr/Maghrib boundaries resolve from the saved prayer schedule and its configured timezone; no fixed clock times are used.
- Daily Plan date resolution and the home weekly adhkar activity grouping now use the shared operational date. Existing exact-boundary tests cover Fajr, Maghrib, and midnight; instrumentation tests cover migration and new-value precedence.
- This is a partial implementation checkpoint. All adhkar counter surfaces, durable daily/global aggregates, undo/replay guarantees, and full regression verification remain open. V12 remains active; V13 remains isolated.

## 2026-12-27 — Counter integration progress
- Counter event IDs are now shared with canonical lifetime updates, and canonical lifetime writes are serialized off the UI thread. Completion undo records a matching negative lifetime delta.
- The home activity chart, streak, and displayed daily total use the prayer-aware operational date. The displayed all-adhkar lifetime total is derived from the persisted canonical lifetime totals.
- The daily home total is currently derived from the retained activity-event history (maximum 20,000 events); a separate durable daily aggregate ledger and full replay/undo transaction across all stores remain open. Do not call the counter system fully closed yet.

- Operational-day coverage also now uses the shared prayer-aware date for completion hide/dismiss day keys and plan deep-link date defaults. Fajr/Maghrib choices are disabled until prayer settings are configured; midnight remains available.

- Operational-date calculation is separated from preference migration: the legacy-to-shared preference migration runs off the UI thread, while date-only reads use the already loaded shared mode. Plan deep links wait for the shared mode load before choosing their default date.

## 2026-12-27 — Durable daily counter aggregate added
- Added SQLite-backed operational-day daily totals with a persistent event-ID ledger. A repeated event ID is ignored; daily increments/decrements are committed transactionally with the ledger, and rollover preserves prior days.
- Counter event IDs now feed both the activity history and the daily aggregate. Home's displayed daily total is loaded from the durable aggregate, not reconstructed from the bounded activity list. The weekly chart still uses retained activity history.
- The app-wide lifetime display remains the sum of persisted canonical lifetime totals. Canonical lifetime writes remain a separate SharedPreferences transaction; fully atomic cross-store daily/canonical/global event application is still an open hardening item.

- Retired the obsolete `DailyPlanOperationalDayPreferencesStore` runtime class and its store-specific test. The only remaining legacy-key read is the verified one-time migration inside `OperationalDaySettingsRepository`; the old store is no longer available as a second live settings source.

- The legacy canonical-lifetime baseline reconciliation (`ensureLifetimeTotalAtLeast`) is now executed on the IO dispatcher from the item lifecycle; no synchronous SharedPreferences commit is performed on the reading-card composition path.

## 2026-12-27 — Atomic counter ledger integration
- Extended the SQLite ledger to persist placement/event identity, daily operational-date totals, canonical lifetime totals, and the app-wide lifetime total in one transaction. The event ID is the single replay-protection key across all three aggregate layers.
- Migrates existing canonical lifetime totals plus summed legacy placement baselines once, only after canonical adhkar content is loaded. It does not invent historical daily totals. Existing SharedPreferences data remains intact as migration source; new lifetime writes use SQLite.
- Ordinary adhkar, Daily Plan sessions, focus mode, manual decrement, and completion undo now submit placement + canonical identity through the same atomic ledger. Reset/hide/day rollover do not write lifetime deltas.
- Added tests for migration, atomic totals, duplicate event replay, decrement, day rollover, and persistence across repository reopen. Full exact-main CI is still required.

- If prayer settings are temporarily unavailable, the ledger records canonical/app-wide lifetime changes with an explicit unresolved-date sentinel while withholding a fabricated daily date. Core aggregate transaction is committed before the optional bounded analytics history.

- The same generated event ID is now passed to the placement-progress gateway, Daily Plan session progress store, completion-undo token, activity history, and atomic aggregate ledger for accepted increments/decrements/undo. This lets each persistent store reject a replay of the same action; placement progress remains stored in its existing repository while daily/canonical/app-wide aggregates commit together in SQLite.


## 2026-12-27 — Kotlin integration repair; exact-main verification requested

- Fixed the home dashboard contract by passing its operational-day history map from the owning app state; weekly activity/streak calculations now receive their actual input.
- Fixed linked Glance widget canonical identity to use the content model's canonical `id` (the model does not expose `canonicalDhikrId`).
- Removed the obsolete Daily Plan-only operational-day preference reader from reminder scheduling. The scheduler now reads `OperationalDaySettingsRepository` and uses the shared resolver; when Fajr/Maghrib prayer settings cannot resolve the date, reminders are withheld instead of silently falling back to midnight.
- The prior verification run `52145901011` failed at Kotlin compilation. Its actionable diagnostics were these three integration defects; follow-on type-inference errors in the dashboard were cascading from the missing history parameter.
- Re-run Android unit tests, Android test compilation, Kotlin compilation, and debug/release lint on the repaired `main`. No APK and no emulator.


## 2026-12-27 — V12 release APK requested [build]

- User explicitly requested an installable APK containing the current application changes and keeping V12 as the active runtime encyclopedia.
- Exact starting main head: `bf6a377afeed73c4c41fa31bd8cb2a362081f8ae`. The five commits since the last successful Android verification only changed the independent V13 draft and its documentation; V12 source and Android application code were unchanged.
- The latest completed Android verification on `287869a4c68808231cab7cdb161041c5d5472754` passed the full configured unit-test, Android-test compilation, Kotlin compilation, and debug/release lint step. The later V13-only commits do not alter that tested Android/V12 source.
- Trigger a pinned-certificate, update-compatible Debug APK build from current `main`. Emulator execution remains disabled. V12 remains the only app runtime content; V13 remains a separate unmerged draft.
- Release is not complete until the workflow succeeds, the APK artifact is present, and its package/version/signature checks pass.


## 2026-12-28 — Quran Reader phase-one update

- Updated `androidApp/src/main/java/ai/bfb/azkar/QuranReaderScreen.kt` so native Pages mode retains the last complete page while the next QVP page and optional letter layer load.
- The destination page bytes, letter sidecar, and rendered page identity are committed together after a successful read. A failed read no longer clears the current page or marks the installed page inventory unavailable.
- Page-specific taps, long-presses, highlights, selection and swipe actions are disabled during the short interval where the retained page differs from the requested page; the header/footer identify the page actually rendered.
- Source change committed to `main`: `18633f009ae42be84b01dc05fc73dc3168f264d0`.
- Not yet verified by Android compilation or on Huawei/phone hardware. No APK or emulator run was performed.
- Phase-one remaining: actual viewport/fit measurement and optimization, plus explicit persisted Pages/Text mode and initial-load suppression of Text Reader fallback.


## 2026-12-28 — Quran Reader expanded-stage fit

- Added a `fillHeight` option to `QuranWsPageSurface` and enabled it only for presentation stages 1 and 2. QVP opens line leading to occupy available viewport height; it does not stretch glyphs or change the printed page aspect ratio.
- Default stage 0 remains unchanged. Existing user word zoom setting remains independent and is passed through unchanged.
- Commits: `c0865cc0949a987595921b595d9fe5126ad0d6e3` (surface) and `b916a99ae341ea82245abaeb1b65e65a370f6069` (reader wiring).
- Device-level visual fit is not yet measured; compile/CI and Huawei/phone acceptance remain pending. No APK or emulator run.


## 2026-12-28 — Quran Reader Pages/Text separation

- Added persisted `quran_reader_content_mode` with `pages` as the default and an explicit Pages/Text choice in Quran appearance settings.
- Pages mode no longer falls through to ayah-card Text Reader during initial page loading. It keeps the loading/error surface until a native page is ready; Text mode is selected intentionally and remains selected.
- The side study pane is available only in Pages mode when a native page is already present.
- Captured the requested page number for each disk read and ignore late success/failure results if the user has already selected a different page.
- Source commit: `a5b5881900dc5914b85e3b3c4cd95ad43ecfff1c`.
- Android compilation and physical-device acceptance have not been run. No APK or emulator was produced.
- Still open in phase one: measure and optimize actual QVP viewport fit on phone/tablet in portrait/landscape; no screen-area target is claimed yet.

- Follow-up correction: the optional letter-layer sidecar is now read using the same captured `requestedPage` as the page bytes, preventing a late request from pairing a page with another page's letter layer. Commit: `c3029a9527f4bf64e8b26fc0d6a34f854c15c8f2`.


## 2026-12-28 — Quran viewport-fit audit

- Rechecked `QuranReaderScreen.kt` and `QuranWsPageSurface.kt` against QVP v0.11.0 source. The current `fillHeight` option distributes printed line leading over the available height; it does not increase the fitted page scale.
- QVP's native printed-page fit deliberately fits both viewport width and height, preserving the complete page and its aspect ratio. This explains why unused screen bands remain on mismatched phone/tablet aspect ratios.
- Existing stage 1 and stage 2 currently share the same QVP fit geometry; stage 2 only removes chrome/frame and requests fill-height leading. Stage 3 removes further distractions but still uses the same fit constraint.
- Next implementation gate: define a page-width/focus viewport with vertical pan while preserving horizontal page turns, word taps, long-press ayah selection, page ornaments, and all 604 page boundaries. Avoid external scale transforms or cropping as a shortcut.
- No runtime code behavior changed in this audit; no Android compile, emulator, APK, or device test was run.


## 2026-12-28 — V13 is the only active encyclopedia
- Decision: V13 is the sole active/runtime encyclopedia and the only version eligible for activation, approval, or rollback through the content-management UI.
- V12 remains preserved as an internal historical archive only. It is excluded from active fallback, staged selection, approved-version history, import into the current workflow, activation, and rollback. No V12 archive files are deleted.
- If V13 cannot be read or installed, the app reports the V13 loading error and does not silently display a legacy V12 package.
- Non-V13 user imports may remain saved as drafts for later processing, but cannot replace the active V13 package.
- Keep the V13 content version label `encyclopedia-v13`. Its stable record IDs intentionally retain the `encyclopedia-v12-` lineage prefix to preserve counters, favorites, notes, and sessions; this is ID compatibility, not V12 content.
- Runtime fallback and content-management selection/activation guards were updated on `main`. Verification is pending; no APK or emulator run was requested or started.


## 2026-12-28 — Quran viewport expansion implementation (source-only)

- QuranWsPageSurface now accepts a presentation stage. Stage 0 preserves the user's saved zoom step and existing continuous mode; stages 1/2 switch to QVP MAGNIFY and request the first shipped page zoom step, clamped per page.
- QVP MAGNIFY scales the original printed page without reflowing its rows. No external Compose/graphics-layer scaling or bitmap crop is used.
- Stage 1 exposes compact controls for normal view and full focus. Stage 2 removes the footer/frame chrome and provides a small return-to-expanded control.
- Because QVP pans a magnified page on horizontal drags, a narrow edge-start horizontal swipe now invokes the existing next/previous page callback; body drags remain available for pan. Stage 0 retains the normal QVP page-turn gesture.
- The viewport implementation has not yet passed compile/CI or device acceptance. The actual zoom factor varies by page; verify usefulness and safe clamping on all 604 pages and on phone/tablet portrait/landscape. No APK/emulator was produced or run.


- Follow-up hardening: queued QVP zoom applications now verify that the requested page, mode, and zoom step are still current before applying, preventing a late posted zoom from overwriting a newer page/stage.
- Stage 1 footer metadata widths are reduced responsively so the normal/expanded controls do not force the page footer beyond a phone-width viewport.
