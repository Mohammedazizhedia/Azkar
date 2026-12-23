## 2026-12-23 — Daily Plan V2 reminder scheduling closure

- [x] Review V2 reminder creation, local-time/lead calculation, completion re-check, notification channel and runtime-permission gates.
- [x] Confirm deferred notification replay on app resume after notification permission or channel settings are restored.
- [x] Confirm boot, time, time-zone, exact-alarm-permission and app-replacement events rebuild the upcoming schedule.
- [x] Fix recurring-rule starvation: schedule the next operational-day window refresh whenever reminders are enabled, even when the current two-day projection contains no scheduled item. Weekly/monthly/yearly due dates can now be discovered by the rolling window.
- [ ] Exact-head automated verification and APK-only packaging remain pending. No emulator is to be run. Physical-device acceptance follows APK delivery.

## 2026-12-23 — Latest Daily Plan V2 main checkpoint

- [x] Group membership and progress-context identity are wired to the existing user-group tree and schema-v3 progress ledger.
- [x] Replace arrow ordering with long-press drag-and-drop for root groups, subgroups, and selected adhkar members.
- [x] Resolve open-date Adhkar targets through the existing ijtihadi engine: global, V11 section/subgroup, user-group, and per-placement scopes.
- [x] Apply the same resolved target to dashboard projection, calendar preview, and immutable day-close scoring.
- [x] Separate active session counters from date-scoped cumulative totals. Partial sessions retain active progress; full session completion resets only the display counters and unhides cards; totals remain for calendar/archive scoring and reminder suppression.
- [x] Scope session undo state to date + group context. New operational dates receive fresh counters; prior dates and closed snapshots remain intact. Reopening a session already complete under its current target also clears only active presentation counters.
- [x] Add instrumentation source coverage for schema-v3 migration, independent group totals, completed-session reset, preserved totals, and new-date isolation.
- [ ] Exact-head build/test/lint and physical-device acceptance remain unrun. No APK was built.

This checkpoint supersedes earlier 2026-12-23 entries below that still list drag ordering, target precedence, or occurrence lifecycle as open. Continue directly on main; no new branch or parallel workstream.

---

## 2026-12-23 — Daily Plan V2 Adhkar group-context batch
- [x] Extend the existing V2 PlanItem identity with optional user-group and progress-context IDs; keep old records readable.
- [x] Include group identity in Adhkar projection deduplication so one canonical dhikr can appear in multiple user groups.
- [x] Connect the existing user-group hierarchy to the V2 Adhkar authoring dialog; select a destination group without creating a parallel group system.
- [x] Scope duplicate-placement checks to the selected group, allowing the same V11 placement to be added to another group.
- [x] Persist group-scoped repetition counters in schema 2 while retaining schema 1 canonical counts and history.
- [x] Wire V2 card counters, completion summaries, increment/decrement/reset actions to the group progress context.
- [x] Open full-screen Adhkar reading per selected user group and keep its count load/save/undo actions on that same date-scoped context.
- [ ] Exact-head CI, Android test-source compilation, lint and static review.
- [ ] Finish persisting the selected V11 canonical records as group membership and honor the saved group hierarchy/order throughout the plan display.
- [ ] Complete ijtihadi target-rule precedence and schedule-occurrence lifecycle.
- No tests, emulator/device checks, APK build, or merge were run. PR #249 remains Draft/open; main is unchanged.

---

## 2026-12-19 — Build 13 release candidate
- [x] Merge PR #153 offline recitation library to main.
- [x] Merge PR #155 offline tafsir and difficult-word package flow to main.
- [x] Merge PR #156 daily-plan achievement validation and frame correction to main.
- [x] Merge PR #158 Hijri preference migration to main.
- [x] Merge PR #160 Mushaf paper and Adhkar bubble settings fixes to main.
- [x] Merge PR #154 V2 status documentation to main.
- [x] Keep PR #159 design-only Penpot handoff outside the APK until its branch conflict and import acceptance are resolved.
- [ ] Pass full Android instrumentation suite for Build 13.
- [ ] Produce and verify Build 13 APK using the pinned existing signing key.
- [ ] Physical-device acceptance on tablet and phone.

---

## 2026-12-18 — V2 approved detail work
- [x] Quran target details and navigation to the exact offline Quran range.
- [x] Prayer typed-goal details and saved progress in View.
- [x] Immutable V2 archive per-item details with axis filters, frozen metadata and snapshot-backed progress.
- [x] Archive decoder test for Adhkar, Quran (read/unread ranges) and Prayer.
- [ ] Pass exact-head Android Verification on the latest PR branch head.
- [ ] Complete physical-device acceptance and responsive/theme matrix; no APK/merge/cutover before gates pass.

## 2026-12-18 — Final archive detail verification gate
- [x] Restore Quran target page counts for both read and unread archived ranges.
- [x] Cover read and unread Quran archive ranges in the decoder test; retain Adhkar and Prayer detail assertions.
- [ ] Await exact-head workflow #3451 on `ee4a2129fd31df24a0bbcdc0f41d13a35a7cb261`.
- [ ] Physical-device acceptance remains open; no APK/merge/cutover before gates pass.

## 2026-12-18 — Implement approved V2 detail items
- [x] Render Quran target details and route the live View action to the exact resolved offline Quran range.
- [x] Render typed Prayer goal details and saved numeric/accountability progress in View.
- [x] Render immutable V2 archive per-item details with axis filters and snapshot-backed progress/metadata.
- [x] Add focused archive-decoder test covering Adhkar, Quran and Prayer.
- [ ] Pass exact-head CI for the latest archive UI/test changes.
- [ ] Complete device acceptance and the phone/tablet × portrait/landscape × light/dark matrix before APK/merge/cutover.

## 2026-12-18 — V2 progress controls and current exact-head gate
- [x] Extract reusable V2 task completion and unit-progress controls.
- [x] Add Compose UI tests for accessible checkbox toggle, increment/decrement boundaries and clamping.
- [x] Add the Compose BOM to the Android test configuration.
- [ ] Complete workflow #3439 for app-code head `079b6a5d8a93a83cef3b1a7bd6df26c2a4155453`; #3424 failed and #3425 is still running on the earlier compile-repair commit.
- [ ] Add read-only per-axis/item details to the immutable V2 closed-day archive view.
- [ ] Complete physical-device flow and responsive/theme acceptance before any APK/merge/cutover.

## 2026-12-18 — V2 Quran/Prayer View detail and progress controls
- [x] Display stored Quran target details in View; resolve Surah names from the installed index only.
- [x] Display typed Prayer goal details and retain date-scoped rakaat progress controls.
- [x] Show a clear empty state when the chosen axis has no visible items.
- [x] Extract reusable completion/progress controls and add Compose UI tests for checkbox toggling and bounded unit progress.
- [ ] Pass exact-head CI on the latest branch head (includes compile repair, View detail and UI test changes).
- [ ] Complete device acceptance for all three axes, achievement periods, closure/archive, RTL and responsive/theme matrix.

## 2026-12-18 — Repair V2 dashboard compile errors
- [x] Read exact-head CI #3424 logs and isolate the Kotlin compiler errors.
- [x] Replace unstable cross-module `sourceRuleId` smart casts with a local nullable value used by both reorder callbacks.
- [x] Remove the inaccessible private editorial-status formatter call.
- [ ] Pass a fresh exact-head CI run for `a690c447bf16abe274fd803ea114f2081e8934b8`.
- [ ] Add real Compose interaction tests for Adhkar/Quran/Prayer View paths where the test seam can be isolated safely.
- [ ] Complete phone/tablet and light/dark device acceptance; no APK/merge/cutover before gates pass.

## 2026-12-18 — V2 View canonical-content binding
- [x] Resolve Adhkar View member IDs against the installed canonical content package.
- [x] Display canonical Arabic title and placement hierarchy; reveal full dhikr text, source count wording and editorial status on demand.
- [x] Keep member completion tied to date-scoped V2 progress.
- [ ] Pass exact-head CI for the new commit.
- [ ] Run end-to-end device checks for Create → View → progress → Achievement → close/archive on phone and tablet, light and dark.
- [ ] Confirm Quran and Prayer axis detail screens and empty/partial/completed/closed states on device.

## 2026-12-18 — Quran V2 rule management (exact-head CI pending)

- [x] Connected edit, delete, and reorder actions to Quran items in the V2 View workspace.
- [x] Edits retain the stable PlanItem ID and date-scoped progress; changing the Quran target is blocked after page progress exists.
- [x] Routine edits/deletions explain their effect on open-date occurrences; immutable closed-day archives remain unchanged.
- [x] Delete removes only the selected item; an empty rule is removed automatically, while sibling items remain.
- [x] Reorder moves items within multi-item Quran rules, or moves a single-item rule among Quran peers in the same placement.
- [x] Added Android repository tests for ordering, item deletion, sibling preservation and rule removal.
- [ ] Exact-head CI for the final management batch is pending. Earlier parent run #50220329270 passed on aec30ee; it does not validate these changes.
- [ ] Device acceptance remains open. No APK, merge, or V2 production cutover.

---

## 2026-12-17 — V2 closure exact-head CI passed
- [x] Exact-head workflow #50076067058 passed on `4ca868e5119d7644d680eb03b060ea20066dace2`: stable Debug certificate verification, Quran source package validation, unit tests, Android test compilation, Kotlin compilation and lint all succeeded.
- [x] Earlier corrected-head workflow #50074864207 also passed after the missing `PrayerAccountabilityCanonical` import was added.
- [x] APK job was skipped in both runs; no APK was produced.
- [ ] Next closed slice: inspect and implement the shared Create → View → Achievement destination shell without changing V1 routing. Wire one axis at a time through V2-only repositories, then add date/projection/readback and navigation tests.
- [ ] Follow with physical-device acceptance, prayer reminder runtime integration, and V1 history parity/recovery. No production cutover until every gate passes.
- PR #128 remains Draft/open/unmerged; `main`, package ID and signing remain unchanged.

---

## 2026-12-17 — Prayer implementation compile repair
- [x] CI #3275 identified two cross-module Kotlin smart-cast errors in routine-version date validation.
- [x] Replaced unstable property smart casts with local nullable date values.
- [ ] Re-run exact-head CI on the integrated branch head; then fix any remaining failures.

---

## 2026-12-17 — Typed prayer goals and V2 editor (verification pending)
- [x] Added `PrayerPlanGoal` with type (Nafl/Qiyam/Witr/Custom), rak'ah target, optional associated prayer, optional Surah/ayah passage, execution time and notes.
- [x] Added `PlanItem.prayerGoal` with Prayer-axis-only validation and backward-compatible V2 rule-store serialization.
- [x] Added domain validation and Android rule-store round-trip coverage.
- [x] Added a V2 preview editor for one-time or Daily/Weekly/Monthly/Yearly prayer goals; Quran passage selection uses the installed 114-Surah index when available and numeric fallback otherwise.
- [ ] Exact-head CI; corpus-specific ayah bound validation before reader launch; device acceptance.
- No V1 writes, APK, merge or production cutover.

---

## 2026-12-17 — Prayer routine preferences UI (preview integration; verification pending)
- [x] Added an Arabic RTL settings dialog with separate visibility and enablement controls for the nine approved worship categories and the five prayer associations.
- [x] Connected the gated V2 preview to seed the 28 approved daily prayer rules, load saved preferences, apply dated enablement revisions, and filter hidden default items from the preview.
- [x] Visibility remains presentation-only; enablement creates non-overlapping dated rule revisions; closed dates remain guarded and V1 is untouched.
- [ ] Exact-head CI, preview/device visual acceptance, and persistence readback.
- [ ] Custom prayer-goal editor (nafl/qiyam/witr, rak'ah target, optional surah/ayah range and execution time), then View/Achievement integration.
- This remains gated preview work; no production dashboard cutover, APK or merge.

---

## 2026-12-17 — Shared V2 authoring boundary (verification pending)
- [x] Added `DailyPlanRuleAuthoringRepository` for one-time and recurring definitions across all three axes.
- [x] Added axis/placement validation: Adhkar supports morning/evening/throughout-day/free; Quran requires a native target and QURAN placement; Prayer requires PRAYER placement.
- [x] Writes are guarded by the shared mutation lock and immutable date-closure check; rule IDs are unique across routines and scheduled rules; progress is reset to zero.
- [x] Added Android persistence/closure/validation tests for Adhkar and Prayer authoring.
- [ ] Exact-head CI and device acceptance. The V2 Compose creation shell and V11 content selector are not yet connected to this repository.
- No V1 writes, APK, merge or production cutover.

---

## 2026-12-17 — Canonical Surah selector (verification pending)
- [x] Load the installed package's `surahArabicNames` map off the main thread in the V2 preview.
- [x] Offer a searchable-scroll dropdown list of all 114 Surahs using the exact names shipped inside the verified Quran package; selection stores the stable Surah number, not a copied name.
- [x] Preserve numeric fallback when no verified Quran package is installed; reader launch still fails closed until a valid package is installed.
- [ ] Exact-head CI and Android UI acceptance for this change.
- [ ] Juz/Hizb target picker polish, existing-rule edit/delete/reorder, then shared Create shell and Adhkar/Prayer.
- No APK, merge or production V2 cutover.

---

## 2026-12-16 — Quran target-to-reader repair (CI running)
- [x] Fixed V2 reader launch to pass the stable numeric `QuranPlanTarget.reference` into the installed-corpus resolver; user-authored display titles no longer control target lookup.
- [x] Added page start/end inputs with 1–604 bounds and end-at-or-after-start validation; persisted page targets use the resolver's supported two-number detail format.
- [x] Preserved V2-only projection-scoped reader session and V1 reader path.
- [x] Exact-head CI for the parent commit `23d0ba5` passed: [run #49905309399](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49905309399). This does not verify the new repair.
- [ ] Exact-head CI for `58b2d500fd5996135ecf9cace38edcb8f7194f16` is running: [run #49911348424](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49911348424).
- [ ] Canonical named target pickers, rule edit/delete/reorder UI, and device open/read/return/reopen acceptance remain open.
- No APK, merge, V2 production cutover, package-ID or signing change.

---

## Daily Plan V2 — unified workspaces execution tracker (2026-12-16)

Specification: [V2_DAILY_PLAN_PRODUCT_SPEC.md](docs/daily-plan/V2_DAILY_PLAN_PRODUCT_SPEC.md)

| ID | Task | Status | Exit evidence |
|---|---|---|---|
| DP2-001 | Approve product structure: Create / View / Achievement; three axes; Routine / Non-routine inside each axis | DONE — SPECIFIED | Product spec committed; no UI completion implied |
| DP2-002 | Define continuous recurrence semantics: Daily / selected weekdays / Monthly / Yearly | DONE — SPECIFIED | Product spec; implementation still open |
| DP2-003 | Extend routine rule domain and recurrence serialization compatibly | CODE COMPLETE — EXACT-HEAD CI PENDING | Daily/Weekly/Monthly/MonthlyDays/Yearly; routine recurrence field; schema-1 legacy Daily default; domain and Android store tests added |
| DP2-004 | Define monthly missing-day and yearly leap-day policies | CODE + POLICY COMPLETE — CI PENDING | Missing monthly dates are skipped; Feb 29 occurs only in leap years; boundary tests added |
| DP2-005 | Shared Create navigation and Routine / Non-routine entry for all axes | IN PROGRESS — SHARED V2 WRITE BOUNDARY ADDED | Generic closure-guarded repository now creates Adhkar/Prayer/Quran one-time and routine rules; Compose shell and axis-specific editors remain open |
| DP2-006 | V11 Adhkar selector, ordering, counts and duplicate protection | TODO | Canonical source integration tests |
| DP2-007 | Quran target and schedule authoring | IN PROGRESS — SURAH PICKER CONNECTED; CI RUNNING | Surah picker loads all 114 Arabic names from the checksum-verified installed Quran package; stored numeric IDs resolve through that same corpus; page ranges validate 1–604; Juz/Hizb selectors, rule management and device acceptance remain open |
| DP2-008 | Prayer-specific authoring with both modes | IN PROGRESS — SHARED REPOSITORY FOUNDATION | Generic V2 authoring repository enforces PRAYER placement and supports one-time/routine recurrence; prayer-specific fields and UI remain open |
| DP2-009 | Three independent View workspaces | TODO | Axis navigation and selected-date projection tests |
| DP2-010 | Achievement/history across all axes | IN PROGRESS — FOUNDATION ONLY | Date-scoped progress foundations exist; unified workspace and acceptance remain open |
| DP2-011 | Closure immutability, migration parity, V1 fallback | IN PROGRESS — SAFETY GATE | Existing foundations; full per-date device verification still required |
| DP2-012 | Exact-head CI and Huawei tablet/phone acceptance | TODO | Passing exact-head workflow and recorded device checklist |

**Next closed task:** finish canonical Surah/Juz/Hizb pickers and Quran rule edit/delete/reorder/readback. The page-range editor and numeric-target reader resolver are now connected; exact-head CI for this repair is running. Then build the shared Create shell and port Routine/Non-routine to Adhkar and Prayer. V1 remains production-authoritative.

---

## V2 Quran editor — first Compose authoring flow (2026-12-16)
- [x] Added a dedicated Arabic V2 Quran target dialog with Surah/Juz/Hizb/Pages selection and numeric range validation.
- [x] Connected one-time Quran rule creation directly to DailyPlanQuranRuleRepository and DailyPlanRuleStore; no V1 task conversion.
- [x] Guarded persistence through the selected date's DailyPlanClosureStore open-date boundary.
- [x] Refreshes the V2 source after successful creation; the first UI slice originally supported one-time rules only; recurring authoring was connected in the follow-up batch below.
- [x] Added Routine / Non-routine mode and Daily / Weekly / Monthly multi-day / Yearly recurrence controls.
- [x] Connected routine saves to createRoutineRule and one-time saves to addOneTimeRule; both use the V2 closure-guarded repository.
- [ ] Complete existing-rule edit/delete/reorder UI and Android persistence/closed-date regression tests; verify exact-head CI.
- [ ] Reader launch must still resolve each target against the installed verified Quran corpus; range input validation alone is not corpus verification.
- No APK, merge or production V2 cutover.

---

## V2 Quran editor — persistence boundary added (2026-12-16)
- [x] Added DailyPlanQuranRuleRepository for one-time rule creation and add/update/remove/reorder of Quran items in routine and scheduled V2 rules.
- [x] Every repository mutation runs inside DailyPlanClosureStore.withOpenDate and the shared reentrant mutation lock; V1 stores are not read or written.
- [x] Rule definitions persist through DailyPlanRuleStore; item progress is reset to zero and remains in the separate progress ledger.
- [ ] User-facing V2 editor UI and Android persistence/closed-date regression tests remain pending.
- [ ] Exact-head CI for editor commits is not yet visible. Prior CI #3206 passed; APK job skipped.
- [ ] No APK, merge, or production V2 cutover.

---

## V2 Quran rule editing core — implementation checkpoint (2026-12-16)
- [x] Added immutable V2 domain operations for creating a one-time Quran rule and adding, updating, removing and reordering Quran items in routine/scheduled rules.
- [x] Enforced Quran placement, Quran axis, native nonblank target metadata, stable item IDs, exact reorder permutations and zero progress in rule definitions.
- [x] Added focused unit tests for one-time rule creation, native target preservation, CRUD/reorder, invalid target/axis, identity changes and non-Quran rule rejection.
- [ ] Connect these operations to a dedicated V2 UI and DailyPlanRuleStore persistence.
- [ ] Add persistence-level closed-date guard and integration tests before exposing mutations; historical closed snapshots must remain immutable.
- [ ] Exact-head CI for commits e387bc8285b1c49993340614ce825688f1b218bf and 42d7cefbf2e3dd08c0853cbd49ef952d41abe372 has not appeared yet.
- [x] Prior exact-head CI #3206 passed: Kotlin/unit tests, Android test compilation, Lint, Quran package validation and stable Debug signing. APK job skipped.
- [ ] No APK, merge, V1 mutation or V2 cutover is claimed. PR #124 remains Draft/open.

---

## V2 Quran target editor — implementation boundary audit (2026-12-16)
- [x] Confirm first-class `QuranPlanTarget` / `QuranPlanTargetKind` exists in the V2 `PlanItem` model, with Quran-axis validation and nonblank reference validation.
- [x] Confirm `DailyPlanRuleStoreTest` covers native target round-trip and legacy payload migration into the native target field.
- [x] Confirm the existing add-task dialog still creates V1 `DailyPlanTask` values only; its Quran inputs (kind/title/detail) do not persist to `DailyPlanRuleStore` as V2-native items.
- [x] Confirm V2 preview launch resolves native target first and falls back to legacy target metadata.
- [ ] Build a V2-native editor path for create/edit/remove/reorder of Quran plan items, writing `RoutineTemplateRule`, `ScheduledPlanRule` or `PlanDateOverride` without routing the item through `DailyPlanTask`.
- [ ] Preserve date-closure guard, stable item identity, recurrence/placement, target kind/reference and reader resolver validation in that editor.
- [ ] Exact-head CI #3206 is running on the current docs checkpoint; stable Debug signing check and Quran source-package validations passed, Kotlin/tests/lint job still in progress.
- [ ] No APK, merge, V1 mutation or V2 cutover is claimed. PR #124 remains Draft/open.

## V2 progress write API — implementation checkpoint (2026-12-16)
- [x] Add exact V2 date-scoped task-completion mutation to `DailyPlanDateProgressStore`.
- [x] Add exact Dhikr-member completion/undo mutation; repeated writes are idempotent and unchecking clears the parent completion flag.
- [x] Mutations share `DailyPlanMutationLock`, reject closed dates through `closureStore.withOpenDate`, and preserve the other progress ledger (including Quran pages).
- [x] Add Android instrumentation regressions for idempotence, undo, cross-date isolation, Quran-ledger preservation, and rejection of every progress mutation after closure.
- [x] Exact-head CI #49789350901 passed on source head `c191f797020a8983ffc00654215eb55ebdbd61d2`; Kotlin/unit tests, Android test compilation, Lint, Quran source-package checks and stable Debug certificate verification all succeeded. APK job was skipped.
- [x] Add a further regression proving the same canonical Dhikr placed in morning and evening has independent progress under its distinct `projectionId`.
- [x] Exact-head CI #49814714023 passed on head `141841bb7bfb4d213266479ad87ea3e36722e4d1`, including the projection-placement test commit `f083b7f2123132c23bf8f83f80f00eb313192ec0`; Kotlin/unit tests, Android test-source compilation, Lint, Quran source-package checks and stable Debug certificate verification succeeded. APK job was skipped.
- [ ] Physical Android instrumentation execution and device acceptance remain pending; this CI compiled Android test sources but did not run them on a device/emulator.
- [ ] Connect V2 progress mutations to the V2-native dashboard and Dhikr/Quran session callbacks only after defining count/target semantics and preserving V1 fallback. V1 remains the production writer; no live cutover.

---

## User-approved V2 cutover — active batch (2026-12-16)

- [ ] Replace the optional read-only V2 preview with a V2-native production dashboard for verified dates.
- [ ] Keep per-date V1 fallback for prayer records, unmappable payloads, missing migration journals, fingerprint drift and any unsupported legacy field.
- [ ] Add V2-native write operations and connect Dhikr/Quran session lifecycle; do not route V2 items through `DailyPlanTask` conversion.
- [ ] Execute and verify staged migration on actual device data; preserve original V1 values and immutable closed snapshots.
- [ ] Complete calendar, date switching, rollover and closure parity.
- [ ] Pass exact-head CI and device acceptance before declaring V2 active for all dates.
- **Tafsir:** postponed; no corpus/package/reader integration in this batch. Existing domain groundwork remains parked and must be excluded from any merge intended to close V2 unless explicitly separated.
- **Current limitation:** existing `DailyPlanDashboardV2Preview` is read-only and still coexists with V1 as the production writer; it is not the requested cutover.

---

## User acceptance repair — verification update (2026-12-15 21:02 UTC)

- [x] Exact-head CI #3103 passed on `935aa9b0111796649c05e728b8d4079b916eb036`.
- [x] Stable Debug certificate check passed.
- [x] Debug APK artifact published: `azkar-debug-apk-3103`.
- [ ] Physical-device verification of Daily Plan reload behavior.
- [ ] Replace rejected ornamental Canvas frame with the approved image asset.
- [ ] Implement actual tafsir/tajweed download, integrity validation, local storage and offline reader integration.
- **Not accepted as final:** the current APK predates those Quran fixes; no merge or Release build.

---

## User acceptance repair — 2026-12-15

- [x] Identify Daily Plan reload invalidation defect; fix state key in `dc50a3799225293f2ed50d3957259cce61ab091f`.
- [ ] Exact-head CI #3097 and device verification.
- [ ] Quran tafsir download/store/offline reader: no worker/store currently exists for tafsir categories.
- [ ] Tajweed verified data package and range mapping: current source path does not supply ranges to the raster Mushaf page.
- [ ] Replace the rejected placeholder frame with the approved ornamental artwork.
- **No APK, merge, release, or V2 live activation from this batch yet.**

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

## Daily Plan — verified gate and next closed task (2026-12-14)

| Task | Status | Evidence / exit |
|---|---|---|
| Frozen task/Dhikr identity parity | **DONE — VERIFIED** | Commit `82c94c1b`; exact-head CI #49235172625 SUCCESS |
| Duplicate task/Dhikr membership rejection | **DONE — VERIFIED** | New instrumentation regression in the same exact-head run |
| Deterministic migration journal | TODO | Repeat/restart/rollback tests pass |
| V2 live projection bridge | LOCKED | Only after migration journal/readback/parity gates |
| Four Daily Plan workspaces and full device acceptance | IN PROGRESS / NOT ACCEPTED | UI, navigation, RTL, device evidence still required |

**No APK was produced** because the optional APK job was skipped. No V1 data was migrated or modified; no V2 live-read switch or merge occurred.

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

## Main Settings save-path implementation batch — 2026-12-13

- [x] Trace global repetition save path through daily-plan persistence and reminder rescheduling.
- [x] Move plan reconciliation, JSON persistence and reminder rescheduling off the UI thread.
- [x] Serialize queued settings-driven plan reconciliations and contain closed-day/corrupt-plan exceptions at the UI boundary.
- [x] Replace repeated per-Dhikr Compose map updates with one target-map publication.
- [x] Add JVM tests for individual/group completion state, partial completion, reopening a group member and preservation of task metadata.
- [x] Extend Android store regression coverage to reject grouped completion writes against a closed day.
- [ ] Exact-head Actions run [#49096580908](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49096580908) must complete successfully on source head `194bab4dfb150914723bc8390e0c3a5d9da5edc8`; pending at last check.
- [ ] Reproduce on device and inspect Logcat/ANR evidence; confirm the reported Settings closure is resolved.
- [ ] No APK produced in this batch; do not claim device acceptance or merge PR #124.

# Azkar Clean Rebuild — Task Tracker

Updated: 2026-12-11 (Egypt time)  
Branch: `rebuild/clean-application-2026-12-11`

| ID | Task | Status | Exit evidence |
|---|---|---|---|
| RB-000 | Establish isolated rebuild branch from immutable baseline | DONE | Branch exists at baseline commit |
| RB-001 | Publish roadmap, state, protocol, and migration ledger | DONE | Canonical governance files committed |
| RB-002 | Inventory all repository files on baseline | IN PROGRESS | Recursive tree complete: 463 entries / 343 files; semantic ownership/dependency classification pending |
| RB-003 | Inventory branches, PRs, CI runs, and workstreams | IN PROGRESS | 108 branches / 96 PRs listed; PR #122 compile blocker localized; PR #123 passed; full matrix pending |
| RB-004 | Map architecture, module dependencies, and entry points | IN PROGRESS | Initial module map and MainActivity responsibility regions recorded; call-site/state graph pending |
| RB-005 | Double-review each migration candidate | IN PROGRESS | Group taxonomy Pass B and importer slices reviewed; PR #122 missing Material3 opt-in localized; other candidates pending |
| RB-006 | Create/adjust clean architecture skeleton | IN PROGRESS | First executable module `:core-domain` committed; architecture expansion pending CI and further domain slices |
| RB-007 | Migrate approved feature batches with regression tests | IN PROGRESS | V1 content domain models/codec/validator and pure tests moved to `:core-domain`; PR #124 exact-head CI queued |
| RB-008 | Feature parity, security, data migration, and UX verification | TODO | Exact-head test report |
| RB-009 | Physical acceptance on target tablet and Android phone | TODO | Recorded device checklist/results |
| RB-010 | Archive old materials and retire duplicates | LOCKED | Only after RB-008/RB-009 and explicit acceptance |
| RB-011 | Finalize V2 content schema and golden migration fixtures | IN PROGRESS | V1 model/codec/runtime validator/schema contract inspected; draft V2 schema still lacks semantic validation and real V1 golden fixtures |
| RB-012 | Map legacy V1 importers/exporters and user preference keys | IN PROGRESS | Baseline JSON/XLSX importer, selected-record exporter, custom-group storage and personalization keys inspected; field/fixture and call-site matrix pending |
| RB-013 | Establish architecture-wide optimization and quality gates | IN PROGRESS | Mandatory standard committed; baseline metrics, architecture tests and per-workstream evidence remain pending |

## Rules
- Update this tracker after every completed execution batch.
- A task is DONE only when its exit evidence exists.
- Do not mark CI/device/build checks passed based on source inspection alone.
- Do not delete or overwrite source branches during inventory.

## Latest completed batch — V1 content and user-data contract audit
- Added `docs/rebuild/CONTENT_V1_CONTRACT_AUDIT_2026-12-11.md` from exact baseline source blobs.
- Confirmed V1 remains the compatibility boundary; V2 must be additive with explicit version dispatch.
- Confirmed user groups (`azkar_custom_groups` / `custom_dhikr_groups_v1`) and personalization (`azkar_dhikr_personalization`, `edit_<id>`, `order_<scope>`) are separate user-owned persistence surfaces.
- Identified that current JSON export is selected-record interchange rebuilt through CSV import, not a lossless full-package backup. A separate full-fidelity backup/restore contract is required.
- No application source changed; no schema validator, tests, build, CI, APK, or device test was run.


## Latest completed batch — Architecture & Optimization Standard
- Added `docs/rebuild/ARCHITECTURE_OPTIMIZATION_STANDARD.md` as a mandatory gate for every workstream.
- Covers architecture boundaries, runtime/UI performance, memory, CPU/battery, database/storage, network/sync, security, reliability, accessibility, localization, compatibility and maintainability.
- Numeric budgets are intentionally not guessed; they require reproducible baseline measurements on representative devices.
- No source code, tests, build, APK, CI or device state changed in this batch.


## Executable migration batch 1 — V1 content domain extraction
- Commit: `d8a78eced7e73c3f3b952bccebf734ccaf02bdf0`; PR #124 (Draft).
- Added Kotlin/JVM module `:core-domain`; moved `ContentModels`, `ContentPackageJsonCodec`, and `ContentPackageJsonValidator` without changing package names or V1 wire format.
- Moved pure model and validator tests into the new module. Kept the V11 importer/asset integration test in `androidApp` because its importer and asset remain app-layer responsibilities.
- Added `implementation(project(":core-domain"))` to Android app; retained app ID/version/signing/content assets/preferences.
- Exact-head CI run `48831295922` was queued/in progress at checkpoint; acceptance is pending result. No APK job requested; no Release artifact.


## Executable migration batches 2–4 — prayer domain and calculations
- Commits: `4310b781d65226ef489c15168a5fed45bf048f2b`, `685b152e2d83f88f4f09c0c5a0b0d3e2f3a5974a`, `ca1e76d7700e97007a31618d0b5dda5c0f3d8666`.
- Moved prayer accountability and prayer-dhikr reference models, dashboard prayer/date types, offline prayer-time calculation, Qibla bearing calculation, and Arabic/Hijri date formatting into `:core-domain`.
- Moved their existing unit tests alongside the production sources; preserved package names, public APIs, calculation behavior, and test fixtures.
- No Android services, UI, location permission handling, persistence implementation, prayer reminders, or user data were moved.
- Latest exact-head Actions run `48836356202` was pending at checkpoint; no CI success or build is claimed. No APK or Release artifact.


## Executable migration batches 5–6 — location and widget contracts
- Commits: `821f6c82362ef03bf81bebc68a270a4d55a0a5bf`, `91e37c7322882aadcb348f249dc92e9753a50f92`.
- Moved `SavedPrayerLocation` and added constructor validation tests for names, finite/ranged coordinates and time-zone IDs.
- Moved `DashboardWidgetConfig` and `WidgetContentItem` with their existing unit tests. Exact user-entered widget text remains preserved; configuration validation remains unchanged.
- Kept Android AppWidget runtime providers, rendering, scheduling, permissions and persistence implementations in `:androidApp`.
- Current `:core-domain` inventory: 18 production Kotlin files and 18 test files. Latest exact-head run `48836749001` was pending; no passing CI/build claim.


## Executed migration batches — counter, experience, and content policies
- `8f16a04f`: seven pure production/test pairs migrated (counter/repetition, analytics, calendar, focus session, suggestions, visibility history).
- `5a0c362d`: bubble experience preferences, selector and activation policy; three production sources and four associated tests migrated.
- `3b49ae5f`: four content policy/utility production sources moved; three pure unit tests moved. Importer/asset-dependent integration tests remain in Android test source set by design.
- Latest module inventory: 32 production Kotlin files + 32 Kotlin test files. Exact-head CI pending; no APK produced.


## Completed batch — latest prayer dashboard integration (2026-12-11)
- [x] Integrated reviewed prayer dashboard updates from PR chain #99/#110/#111/#112 into rebuild.
- [x] Preserved independent one-second countdown, aligned 15-second parent refresh and midnight/date mismatch handling.
- [x] Extracted `PrayerTimesResolver.kt` and `PrayerExpandableHeader.kt`; added refresh-policy unit tests.
- [x] Retained rebuild nullable-coordinate smart-cast fix.
- [x] Exact-head CI run `48841446040` passed Kotlin/tests/lint/Quran-source validation and stable Debug-keystore verification. Debug APK job skipped; no APK produced.
- [ ] Validate prayer behavior on representative phone/tablet devices and review settings/data parity before considering merge.


## Quran ayah contracts — selective domain migration (2026-12-11)
- Moved `QuranAyahReflection.kt` and `QuranWordMeaning.kt` with their existing JVM unit tests into `:core-domain`.
- Both production/test pairs were SHA-identical to immutable `main@189c471dcf6932bc8c57a896dddc6657093b8651` before transfer; package names and APIs remain unchanged.
- Kept `SharedPreferencesQuranAyahReflectionRepository`, Android reader/rendering, and persistence untouched in `:androidApp`.
- No Quran text, translation, license metadata, bookmarks, reflections, settings, or user data were changed.
- Exact-head CI is required before accepting the migration; no APK or Release artifact is produced.

Current `:core-domain` inventory after this prepared batch: 35 production Kotlin files + 34 Kotlin test files. This is a source-file count, not a feature-completion percentage. The new migration commit must receive exact-head CI before acceptance.


## Quran offline package model and validation tests (2026-12-11)
- Moved `QuranOfflinePackage.kt` and its existing `QuranOfflinePackageTest.kt` into `:core-domain` without content changes; both source files were SHA-identical to immutable `main` before transfer.
- The package contract now sits beside the already-migrated Quran package manifest/ayah models and Quran word-meaning/share contracts. It validates full 114-surah/6,236-ayah distribution, all 604 Madinah pages, 30 Juz, 240 Hizb quarters, exact word offsets, Tajweed ranges and licensed translation coverage.
- Android Quran package installation/storage, readers, renderers and persisted user settings remain in `:androidApp`; no installed Quran data or user state was modified.
- Exact-head CI for this additional migration is pending; no APK or Release artifact is produced.

Current prepared `:core-domain` inventory: 36 production Kotlin files + 35 Kotlin test files. CI pending on the eventual branch head; do not accept this batch before exact-head checks.


## Azkar count rules and Hijri occasion domain migration (2026-12-11)

| Source group | Origin | Technical/integration review | Disposition | Evidence |
|---|---|---|---|---|
| Ijtihadi count rule engine + 13 unit tests | PR #103 head 810cdc0c17d3d1bbddc9a94e7254c6b64accde97 | Pure Kotlin/JVM; placement override > most-specific matching rule > explicit legacy source-file ijtihadi count > source count; rules match immutable source count; disabled rules ignored; conflicting equal-scope rules rejected. | MIGRATED to core-domain; app persistence/UI remain Android-owned. | Exact-head CI pending. |
| Hijri occasion matcher/resolver + tests | PR #103 head 810cdc0c17d3d1bbddc9a94e7254c6b64accde97 | Pure Kotlin/JVM; explicit structured triggers only; uses existing IslamicCalendarEngine and content trigger contracts; bounded 1..366 day window and -2..+2 offset. | MIGRATED to core-domain; Android occasion screen and preferences remain app-owned. | Exact-head CI pending. |

Current prepared core-domain inventory: 39 production Kotlin files + 38 Kotlin test files. This is a file count, not a feature-completion percentage. No user data, persistence keys, app identity, version, signing configuration, or APK outputs were changed.


## Hierarchical group downgrade-conflict protection — 2026-12-11
- [x] Exact-head CI run 48862715096 passed Kotlin/unit tests, Android test compilation, Debug/Release Kotlin compilation and Lint, Quran source validation, and stable Debug-keystore verification; APK job skipped.
- [x] Added SHA-256 fingerprint of the exact V1 compatibility projection in the same SharedPreferences commit as V2 and V1.
- [x] V2 reads now fail closed if V1 changed, disappeared, or has no recorded fingerprint; corrupt V2 still fails at the codec boundary. Both stored payloads remain untouched on conflict.
- [x] Added Android regression tests for changed V1, missing fingerprint, unchanged projection, and corrupt V2.
- [ ] Run exact-head CI for this protection batch before UI/DI integration.
- [ ] After CI, inspect current Compose/navigation/state patterns and connect the hierarchical repository to the existing management screen without changing progress identity.
- No device preferences were read or changed; no APK, Release, merge, or main update.


## Management command layer — 2026-12-11
- [x] Added a platform-neutral `UserDhikrGroupManagementController` facade over the V2 repository and validated domain operations.
- [x] Added controller tests for create/rename/nested groups, stable IDs and membership, reorder/reparent, explicit subtree deletion, and no-save-on-invalid-command.
- [ ] Exact-head CI for this command-layer batch.
- [ ] Replace both legacy V1 UI call paths together before any V2 UI write is enabled; otherwise the downgrade fingerprint correctly detects a conflict.
- [ ] Build the hierarchy-aware settings and selection UI on the unified controller, then test on phone/tablet and RTL.


## Exact-head CI + management UI audit — 2026-12-11
- [x] Exact-head run 48878583446 passed on 41d7f2c6cd7169e114b12af148fb4b9c882cb08f: Kotlin/unit tests, Android test compilation, Debug/Release Kotlin compilation, Lint, Quran source checks, and stable Debug-keystore verification.
- [x] Confirm Debug APK job skipped; no APK or Release artifact.
- [x] Audit MainActivity: two independent V1-backed user-group state owners (selection/batch flow around lines 518–545 and Settings management around lines 5481–5533).
- [x] Enumerate direct V1 operations: loadAll, reorder, upsert, delete are used in both flows, including inline ordering/deletion in the selection dialog. No V2 UI write is enabled.
- [ ] Replace both state owners and every V1 mutation together with one V2 controller/repository state source.
- [ ] Render hierarchy in Settings and make group selection resolve root and subgroup membership without flattening away empty groups.
- [ ] Preserve existing group IDs, dhikr IDs, membership order, timestamps, descriptions, colors and all independent counter/progress state.
- [ ] Add migration/recovery handling for the V1 projection fingerprint conflict before any device write rollout.


## Hierarchical group selection contract — 2026-12-11
- [x] Add a V2 tree selection resolver: selecting a root includes its direct members and subgroup members; selecting a subgroup includes only its own members.
- [x] Deduplicate overlapping stable Dhikr IDs and safely handle empty groups/selections.
- [x] Add focused unit tests for root, subgroup, overlap, and empty cases.
- [ ] Wire the resolver into the batch-selection UI as part of the coordinated V1-to-V2 UI conversion.
- [ ] Add hierarchy-aware Settings UI and migrate all V1 mutation callsites together.


## Exact-head CI — hierarchical selection contract (2026-12-12)
- [x] Exact-head workflow run [48889416568](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48889416568) passed on `cfac882e614f1b144397ea96d50ddb51fdfa1f26`.
- [x] Kotlin/unit tests, Android test compilation, Kotlin compilation, Lint, Quran catalog/QVP/Tanzil source validation, and stable Debug-keystore verification all passed.
- [x] Debug APK job was skipped by policy; no APK or Release artifact was produced.
- [x] V2 tree selection resolver and its four focused unit tests are now CI-verified.
- [ ] Coordinate conversion of both MainActivity V1 group flows to the V2 controller/repository; remove every V1 write path in the same change.
- [ ] Add hierarchy-aware Settings and batch-selection UI, then test RTL and responsive phone/tablet behavior.
- No device preferences or user data were read or changed; no merge, deletion, archive, or `main` update.


## Exact-head CI checkpoint — 2026-12-12
- [x] Run [48891240600](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48891240600) completed successfully on exact head `f7dd752996d0d55c09bf7f7bf73e435a3112cd85`.
- [x] Kotlin/unit tests, Android test compilation, Kotlin compilation, Lint, Quran catalog/QVP/Tanzil source validation, and stable Debug-keystore verification passed.
- [x] APK job was skipped; no APK or Release artifact was produced.
- [x] Re-audited MainActivity V1 custom-group callsites: both batch selection and Settings management still read/write through `SharedPreferencesCustomDhikrGroupRepository`; V1 operations include load, reorder, upsert and delete.
- [ ] Replace both V1 UI flows in one coordinated change with the V2 repository/controller; no partial V2 write path.
- [ ] Add expandable root/subgroup management and V2-aware batch selection; preserve empty groups, stable Dhikr IDs, membership order, timestamps, descriptions and colors.
- [ ] Add focused UI/domain regression tests and exact-head CI; only then assess device migration using backup-backed read-only inspection.
- No device preferences/data read or modified; no APK, Release, merge, deletion, or main update.


## Approved architecture decision — single-owner feature functions (2026-12-12)
- [x] User approved one canonical owner per capability; Settings → Dhikr Management is the sole owner of group mutations.
- [x] Selection retains hierarchy browsing/expand-collapse/selection and a lightweight shortcut; no duplicate editor or V1/V2 writes.
- [x] Counter/focus screens retain counting/progress and route management shortcuts to the canonical destination.
- [x] Optimization constraints recorded: lazy manager, shared domain/controller, one tree state source, stable IDs, targeted updates, lazy lists, and measured performance.
- [ ] Convert both V1 UI paths together to the V2 controller/repository; eliminate every V1 writer in the same change.
- [ ] Implement canonical management UI and V2-aware selector, then add UI/state/performance tests and exact-head CI.
- Decision: `docs/rebuild/DECISION_SINGLE_OWNER_FEATURE_ARCHITECTURE_2026-12-12.md`.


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

 
## Active verification and visible UX tasks — 2026-12-12

- [x] MainActivity user-group management migrated to V2 controller/tree; batch selection is read-only and hierarchy-aware.
- [x] Exact-head verification and Debug APK artifact completed: run [48954485235](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48954485235).
- [x] Quran catalog publication and Download Center → WorkManager wiring confirmed by source inspection.
- [ ] Quran end-to-end device test: catalog/signature, network constraint, package transfer, hash, package validation, atomic install, offline reader.
- [ ] Improve Quran download diagnostics and test redirect/resume/failure paths.
- [ ] Prayer dashboard visible redesign; countdown refresh changes alone do not satisfy the visual redesign request.
- [ ] Phone/tablet RTL, accessibility, density and device acceptance.


## Exact-head verification and Debug APK — 2026-12-13

- [x] Latest exact-head workflow [#2810](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49081892132) completed successfully on `42bc5ec978c7e95c18d426169bd34b7593621cba`.
- [x] Stable Debug signing verification, Kotlin/unit tests, Android test compilation, Kotlin compilation, Lint, Quran QVP/Tanzil source validation and Debug APK assembly all succeeded.
- [x] Artifact `azkar-debug-apk-2810` was published (artifact ID `16663301898`; 29,785,552-byte ZIP; expires 2026-12-27).
- [x] APK metadata verified from the artifact: application ID `ai.bfb.azkar.debug`, version `0.3.0-dev`, APK versionName `0.3.0-dev-debug`, build 10; APK SHA-256 `cc099e0b9b8165a11591d5ce4181cfe50cf887fd0b489a719f4cd7d99bfeef87`; signing certificate SHA-256 matches the pinned project Debug certificate `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`.
- [ ] Install/update acceptance on Huawei MatePad 2023 and a supported Android phone with existing app data preserved; CI signature verification is not a substitute for device installation.
- [ ] End-to-end Quran package download/install/offline reader, prayer behavior, RTL/accessibility, responsive phone/tablet UX and import/backup recovery acceptance remain open.
- [ ] Continue full baseline parity inventory, remaining architecture/domain migration and visible UX redesign; this successful APK is an engineering checkpoint, not project completion.
- PR #124 remains Draft/open and unmerged; `main` remains unchanged. No Release build was produced.

## User acceptance findings — Build 10 Quran/settings blockers (2026-12-13)
- [x] Logged the user's five reported blockers in GitHub Issue [#125](https://github.com/Mohammedazizhedia/Azkar/issues/125).
- [x] Initial source audit: reader has no horizontal page-swipe gesture; tafsir UI is an informational placeholder; currently enabled signed catalog categories are Quran text and Madinah page artwork only.
- [ ] Fix and verify dark-mode contrast in both text and image-page reader paths without modifying authoritative Quran content/artwork.
- [ ] Complete Mushaf formatting and responsive phone/tablet review.
- [ ] Implement licensed, source-attributed tafsir and word-meaning data delivery, installation, search and ayah/word linking; do not expose nonfunctional placeholder downloads.
- [ ] Implement RTL-aware horizontal page swipes for both reader modes with regression tests.
- [ ] Reproduce settings-save app closure from a device stack trace, repair the root cause, and add regression coverage. Static inspection of SharedPreferences commit handling is not sufficient to identify the crash.
- [ ] Exact-head CI and physical-device acceptance remain required. No source fix or new APK is claimed in this documentation checkpoint.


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
- Commit `e78dcce9b6a189ff2f318dbab12a435225a1fa09` moves `SharedPreferencesSettingsRepository.save()` off the Compose main thread using the existing coroutine dispatcher, and serializes rapid snapshots with a `Mutex` so an older write cannot overtake a newer one.
- The existing `runCatching` error path is retained; this change reduces synchronous UI blocking but does **not** prove the reported app closure is fixed or identify its root cause.
- `syncDailyPlanDhikrTargets()` already performs the JSON/store reconciliation on `Dispatchers.IO`; its affected-item filtering and snapshot construction still happen on the UI callback. Do not describe the whole operation as synchronous disk I/O.
- [ ] Exact-head CI, instrumentation/unit tests, and physical-device reproduction are pending. No new APK or device acceptance is claimed.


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


## Closed-task workflow — Main Settings stability (single task)
**Task → Plan → Patch → Test → Verify → Done**

- [x] Plan and trace the Main Settings Save & Close callback and its persistence, target recalculation, and Daily Plan side effects.
- [x] Patch the main-thread work: settings save IO; serialized global/category target recalculation on Default; Daily Plan map preparation on Default; individual/bulk plan writes and reminder rescheduling on IO.
- [x] Add eight unit tests for target precedence, custom overrides, progress preservation, Daily Plan completion, unknown IDs, and a 10,000-item collection.
- [x] Exact-head CI passed on `c0c498bc94383a0887b71b1e1cd10829f756d94c` in workflow #2829. [CI details](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49111722291).
- [ ] Verify on the actual device, including Logcat/ANR capture if the closure persists.
- **Current acceptance:** Patch and CI gates pass; task is still In Verify, not Done. No APK was built; PR #124 remains Draft/open and unmerged.


## P0 — Daily Plan full redesign (Issue #126)

**Status:** Specification captured; implementation not started. **Branch:** `rebuild/clean-application-2026-12-11`.

- [x] Consolidate requirements in `docs/DAILY_PLAN_REDESIGN_TARGET_2026-12-13.md`.
- [x] Create tracking issue: https://github.com/Mohammedazizhedia/Azkar/issues/126.
- [ ] Audit domain engine, dashboard UI, stores, closure snapshots, recurrence, prayer/Quran/adhkar integrations and navigation context.
- [ ] Resolve day-boundary semantics (Maghrib→Maghrib; Fajr→Isha with post-Isha interval unresolved; midnight→midnight; compare prior decisions).
- [ ] Define backward-compatible persistence/migration; preserve closed-day snapshots and user data.
- [ ] Implement routine templates, scheduled rules, recurrence and date projection.
- [ ] Implement setup for adhkar (morning/evening/during-day + personal adhkar), Quran and prayer.
- [ ] Implement execution views with existing sessions/readers/prayer flows and exact Back restoration.
- [ ] Implement accountability with separate adhkar-card and repetition metrics plus Quran/prayer breakdown.
- [ ] Implement dedicated calendar and recurrence editing.
- [ ] Unit/integration/storage/navigation/RTL/accessibility/performance tests; exact-head CI.
- [ ] User acceptance on MatePad 2023 and Android phone. APK only after explicit request; no Release.

Treat all sub-items as one integrated initiative. Do not close Issue #126 or call the feature Done until every acceptance gate is met.


### Confirmed boundary decision (2026-12-13)

- [x] User confirmed Midnight→midnight, Fajr→next Fajr (including after Isha until next Fajr), and Maghrib→next Maghrib. The ambiguity is resolved; implementation and tests remain pending.


### Daily Plan implementation batch 1 — 2026-12-13
- [x] `f27ea6f339c8c610f69dd7de6329044d83e85ca3`: add adaptive launch panel with Setup / View / Progress and separate Calendar entry.
- [x] Connect Setup to existing task addition; Progress to existing date summary/closure; Calendar to selected-date navigation.
- [ ] Complete domain model for routine/scheduled rules, date overrides and daily projection.
- [ ] Add custom adhkar authoring and unrestricted adhkar selection across periods.
- [ ] Replace Today/Tomorrow semantics and implement the three confirmed operational-day modes.
- [ ] Finish Quran/prayer adapters, session/reader return-state, separate dhikr-card/repetition totals and immutable progress history.
- [ ] Verify exact-head CI and all acceptance tests. This batch is not feature-complete; no APK/Release or merge.


### Daily Plan implementation batch 2 — domain contracts (2026-12-13)
- [x] Add `RoutineTemplateRule`, `ScheduledPlanRule`, `PlanDateOverride` and `DailyPlanProjectionEngine`.
- [x] Add one-time, weekly/biweekly and monthly recurrence evaluation.
- [x] Add timezone-aware operational-day windows and date resolution for Midnight/Fajr/Maghrib boundaries.
- [x] Add JVM tests covering rules, date overrides, canonical deduplication and day-boundary semantics (authored; validation pending).
- [ ] Integrate with `DailyPlanStore`, prayer timetable source and immutable closure storage through a versioned migration.
- [ ] Complete user-facing routine/schedule editors, personal adhkar creation, execution routing, separate adhkar/repetition accounting and calendar UI.
- [ ] Exact-head CI and all acceptance gates remain required; no APK/Release or merge.


### Daily Plan implementation batch 3 — versioned persistence (2026-12-13)
- [x] Add `DailyPlanRuleStore` with versioned JSON persistence for routine/scheduled rules and date overrides.
- [x] Preserve existing per-date task storage and immutable closure snapshots by using a separate preference namespace.
- [x] Add round-trip and corrupt/unknown-schema protection instrumentation tests (execution pending).
- [ ] Integrate store with daily projection coordinator and existing task materialization without duplicating counters.
- [ ] Add explicit routine/scheduled editing UI and personal adhkar creation.
- [ ] Complete exact-head CI and acceptance tests; no APK/Release or merge.


### Global Adhkar library + Mushaf → Adhkar export (2026-12-13)
- [x] Clarify that personal Dhikr creation is global library functionality, not Daily Plan-only authoring.
- [x] Confirm reuse of existing user-owned root/subgroup tree and management controller; no parallel group editor.
- [x] Confirm separate-per-ayah or combined multi-ayah import, exact Quran text/provenance, destination group selection and read-only imported Quran wording.
- [ ] Audit canonical Dhikr model/catalog resolver, user group membership resolution, counter IDs, trash/recovery, Mushaf verse selection and reader return-state.
- [ ] Design/add versioned user-owned personal Dhikr records and unified catalogue resolution without modifying V11.
- [ ] Implement Mushaf selection → destination group (existing/new) → import flow with exact source validation and reader-state restoration.
- [ ] Integrate records with global Adhkar search/session/counters, Daily Plan selection, widgets where supported, and safe delete/recovery/reference handling.
- [ ] Add domain/storage/instrumentation/UI/RTL/offline/corruption tests and exact-head CI. No APK/Release or merge.


### Personal Dhikr and Quran export — 2026-12-13
- [x] Add a separate personal Dhikr domain library and strict versioned persistence.
- [x] Add AtomicFile-backed storage and refuse to overwrite corrupt or unknown-schema content.
- [x] Add manual/external Dhikr create/edit UI with source, locator, notes, authentication note and default count.
- [x] Surface personal records in the unified "أذكاري" collection with stable IDs and existing counter plumbing.
- [x] Add explicit multi-ayah selection mode in Mushaf without replacing share or word-study gestures.
- [x] Export exact ordered Uthmani ayat with package/source/license provenance and read-only Quran wording.
- [x] Offer an existing personal group or general library as export destination; preserve the record if group assignment fails.
- [ ] Validate exact-head CI for the integrated UI/export commit.
- [ ] Expose user-created groups as first-class main drawer destinations and test group edits/refresh across screens.
- [ ] Complete personal-record lifecycle (safe archive/delete, restore, reorder) and reconcile favorites, notes, trash, targets and progress.
- [ ] Run phone/tablet RTL, TalkBack, accessibility, offline and regression acceptance. No APK/Release or merge.


### Personal groups and library usability — 2026-12-13
- [x] Add live custom group tree state and refresh notification from group management.
- [x] Add main-curtain "مجموعاتي" navigation for root groups and subgroups.
- [x] Filter the existing Adhkar list and progress using group stable IDs; no duplicated counters.
- [x] Keep corrupt/unreadable group storage non-destructive and visibly reported.
- [x] Add personal library search and visible benefit/authentication notes.
- [ ] Exact-head CI for group navigation and personal library search.
- [ ] Validate favorites, notes, trash visibility and counter continuity for personal records.
- [ ] Implement recoverable personal-record lifecycle only after a content-preserving archive/restore design.
- [ ] Phone/tablet RTL, TalkBack and accessibility acceptance. No APK or merge.


### Group ordering regression guard — 2026-12-13
- [x] Resolve root + subgroup membership in explicit tree/member order.
- [x] Keep subgroup-only selection isolated.
- [x] Preserve first occurrence for overlapping membership IDs.
- [x] Add tests for group and member ordering.
- [ ] Exact-head CI; confirm reorder UX on phone/tablet. No APK.


## Daily Plan P0 — 2026-12-13
- [x] Canonical functional target documented and linked to Issue #126.
- [x] End-to-end UX / visual design specification added.
- [x] Landing panel refreshed with responsive layout and honest empty state.
- [ ] Build workspace and routine/scheduled editors.
- [ ] Run workspace and existing Adhkar/Quran/Prayer deep links.
- [ ] Progress dashboard with separate adhkar-card/repetition units and historical ranges.
- [ ] Dedicated plan calendar with projected rules, source labels and date overrides.
- [x] Pure V1→V2 mapper for all 17 persisted task kinds with fail-closed unknown values and lossless compatibility metadata tests.
- [x] Date-scoped Quran page-progress staging persistence with validation, corruption protection and closed-date write guard.
- [x] Read-only projection coordinator returns V2 projection for open dates and immutable closure snapshot for closed dates.
- [x] Read-only V1 dry-run inventory with source hashes, mapping diagnostics and closure checks.
- [ ] V2 migration writes, deterministic journal, date parity/readback/rollback and exact-head CI.


## Daily Plan — reconciled state (2026-12-13)

### Already done (do not repeat)
- [x] Existing V1 Daily Plan task/session/reminder/prayer/Quran/closure paths retained.
- [x] Global personal Dhikr library, unified “أذكاري”, group-tree integration and Mushaf exact-ayah export implementation.
- [x] V2 rule/projection domain and separate versioned rule store foundations.
- [x] Initial typed V1 compatibility payload and Quran page-progress contract.
- [x] Confirmed operational-day options and Fajr→Fajr semantics.
- [x] Landing panel visual refresh.

### Still open
- [ ] Wire rule store/projection into the live selected-date flow (currently no production call sites from dashboard).
- [x] Complete typed V1 task-kind mapping and metadata round-trip; [ ] Quran page progress persistence, dry-run, parity, idempotent journal, readback and rollback.
- [ ] Actual Setup, Run, Progress and dedicated Calendar workspaces; current launch actions are shortcuts/dialogs only.
- [ ] Full Adhkar period editor, Quran target editor, prayer hierarchy, recurrence/exception editor.
- [ ] Correct dual-unit progress (Dhikr cards vs repetitions) with historical day/week/month/year views.
- [ ] Operational-day preference + local prayer timetable integration and closure transition tests.
- [ ] Personal Dhikr delete/trash/reference safeguards and supported Hijri recurrence.
- [ ] Exact-head CI, unit/integration/storage failure tests, then device acceptance when authorized.


### Latest execution batch — 2026-12-13
- [x] Map every persisted V1 task kind to the correct V2 axis; reject unknown kinds.
- [x] Preserve grouped Dhikr membership/completion, task-level completion metadata, prayer linkage, Quran target type/reference and behavioral metadata.
- [x] Add mapper unit tests and rule-store codec round-trip coverage.
- [ ] Implement date-scoped Quran progress storage and dry-run migration coordinator.


### Latest implementation slice — 2026-12-13
- [x] Add date-scoped Quran progress staging store; do not migrate real user data yet.
- [x] Add projection coordinator with closed-date protection.
- [ ] Connect coordinator to dashboard only after migration parity gates; build Setup/Run/Progress/Calendar workspaces.


### Latest implementation slice — read-only migration diagnostics
- [x] Inventory V1 plan/Quran records by date without mutation.
- [x] Report unmappable task values and closure-read failures; fingerprint source payloads.
- [ ] Add migration journal and parity/readback; do not switch live reads yet.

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

## Daily Plan — latest execution batch (2026-12-13 22:07 Egypt)

- [x] Audit V1 plan JSON and Quran progress keys/shapes.
- [x] Harden dry-run Quran validation to match V1 reader bounds and visited-page checks.
- [x] Add instrumentation cases for invalid lower/upper page bounds and reversed ranges.
- [ ] Confirm exact-head CI for `5cf5097e21617da6e52e8116292699ad7b6e11ec` (run `49157303630`, Pending at checkpoint).
- [ ] Complete semantic parity coverage for all 17 task kinds, grouped Dhikr member state, prayer subtask identity, Quran progress and closure snapshots.
- [ ] Implement deterministic migration journal, source re-fingerprint, readback, interrupted-run recovery and rollback.
- [ ] Only then wire selected-date V2 projection behind a reversible gate.

No migration writes, live V2 switch, APK, device test or merge in this batch.

## Follow-up batch — duplicate identity protection (2026-12-13)

- Dry-run now tracks task IDs per date and reports duplicate IDs as migration errors; it does not silently map ambiguous task identities.
- Added an instrumentation test proving duplicate task IDs are rejected and the original V1 JSON remains byte-identical.
- Source audit confirmed prayer accountability is stored separately under `azkar_prayer_accountability_v1` (per-date `day_<date>` records) and must remain a separate source of truth, not be flattened into V2 task counters.
- Closure snapshots use schema 3 and preserve exact plan JSON plus frozen progress JSON. They remain immutable and are not regenerated from current rules.
- This batch remains read-only; no migration journal or V1/V2 write has been introduced.

## Daily Plan — full source integrity batch (2026-12-13)

- [x] Extend dry-run date inventory to include separate prayer-accountability and closure namespaces.
- [x] Include task, Quran, prayer and closure raw payloads in the per-date SHA-256 fingerprint.
- [x] Validate all five prayer identities and date semantics through the existing prayer domain/repository.
- [x] Validate immutable closure payload structure and exact frozen task JSON.
- [x] Compare frozen Quran page progress and frozen prayer/subtask/night records with their date-keyed source records; flag drift instead of silently accepting it.
- [x] Add instrumentation tests for source discovery, stable fingerprints, frozen prayer drift and malformed source preservation.
- [ ] Exact-head CI must pass; current run is not yet confirmed.
- [ ] Next: audit Dhikr counter-source keys and grouped completion parity; then deterministic migration journal, idempotent staging, readback, recovery and rollback.
- No V1→V2 writes, live V2 switch, APK, device test or merge in this batch.

## Daily Plan achievement integrity — separate Adhkar units (2026-12-13)

- [x] Add a domain-level summary helper that counts completed Dhikr cards separately from actual repetitions and their targets.
- [x] Current-day repetition metrics use the existing live counter repository values and per-Dhikr targets.
- [x] Closed historical days use frozen `dhikrCounters` from the immutable closure snapshot, never today's counters.
- [x] Historical days without a closure snapshot show completion-card counts but explicitly report repetition history as unavailable rather than fabricating values.
- [x] Display both measures in the selected-date achievement overview and progress dialog.
- [x] Add tests for grouped + individual Dhikr, live counter values, frozen historical counters and unavailable legacy repetition history.
- [ ] Exact-head CI and full UI/device acceptance remain open.


## Daily Plan — exact-head compile repair (2026-12-13)

- [x] Inspect exact-head CI failure `49158453022`; stable Debug-keystore verification passed and APK assembly remained skipped.
- [x] Identify Kotlin compile failure: attempted `add` calls occurred in `apply` on the immutable Set returned by `buildSet`.
- [x] Repair date inventory so task/Quran, prayer-accountability and closure keys are all added inside the mutable `buildSet` builder. Commit: `9e2c8c6358644332dd7ec3263dea5154fb0d1622`.
- [ ] Confirm exact-head CI on the repaired commit (and any docs-only follow-up head); no passing run is claimed yet.
- [ ] Continue Dhikr counter-source and grouped-completion parity audit.
- [ ] Then implement deterministic migration journal, source re-fingerprint, idempotent staging, readback, interrupted-run recovery and rollback.
- V1 remains authoritative. No migration writes, V2 dashboard switch, APK, device acceptance or merge.


## Daily Plan — Dhikr daily-progress parity blocker (2026-12-13)

- [x] Audit the existing counter source: `azkar_preferences/progress_<placementId>` is global, not date-scoped.
- [x] Confirm V1 plan JSON has completion flags/member IDs but no partial per-date repetition counts; the current date-progress staging store covers Quran only.
- [x] Confirm analytics events are bounded (20,000) and delta-limited; they are not a lossless migration source for daily repetitions.
- [ ] Correct the current achievement helper: global counter values and frozen global counter snapshots must not be represented as daily repetition totals.
- [ ] Design one date-scoped Daily Plan Dhikr progress ledger, wired through every supported counter mutation route, without replacing the existing global counter state.
- [ ] Add tests for operational-day boundaries, increment/decrement/reset/undo, future-day independence, historical unavailability and immutable closure snapshots.
- [ ] Keep historical V1 daily repetition totals unavailable when no trustworthy source exists; do not infer/backfill them.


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


## Daily Plan V2 — interactive progress preview (2026-12-16)

- [x] Add date-scoped task completion controls to the gated V2 preview.
- [x] Add per-member Dhikr completion controls for grouped V2 items.
- [x] Key progress by projected item identity (rule + item), avoiding collisions when a source item appears through multiple rules.
- [x] Keep closed-day presentation immutable and preserve V1 fallback routing.
- [ ] Exact-head CI for `74376932516d33d41e9558a6dc7aa005751f8f10` is pending; do not mark compile/tests verified until final result.
- [ ] Add focused regression tests for projected-item identity and mutation refusal on closed dates.
- [ ] Port V2 progress controls into production dashboard and Dhikr/Quran session lifecycle; production V1 remains authoritative until parity and migration gates pass.
- Preview remains explicitly gated and is not a production cutover. No APK, merge, or `main` change.


## Requested APK validation — 2026-12-16

- [x] Exact-head workflow run [#49762646884](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49762646884) completed successfully for commit `c88d819938eb3989de41efb2300ed1f5834cce2b`.
- [x] Stable user-provided Debug keystore and pinned certificate verification passed.
- [x] Quran source package checks, Kotlin compilation, unit tests, Android test compilation, and Debug/Release lint passed.
- [x] Update-compatible Debug APK assembled; APK identity/version/signing certificate verification passed.
- [x] Artifact uploaded as `azkar-debug-apk-3169` (GitHub Actions artifact ID `16982369661`; expires 2026-12-30).
- APK is a Debug validation build, not a production release; device acceptance remains outstanding.
- [x] Restored the APK job to explicit manual-only dispatch after producing the requested artifact. Commit: `25f708f75029f7a85d118a89644660e64e89e6d4`.
- PR #124 remains Draft/open/unmerged. `main` is unchanged. V1 remains authoritative; V2 production cutover and device migration are not claimed.

## Daily Plan V2 — session write-path boundary audit (2026-12-16)

- [x] Trace the production Dhikr-session entry point: dashboard `onOpenDhikrSession` calls `beginDailyPlanDhikrSession(date, orderedSessionIds)`.
- [x] Confirm the session counter reads from `DailyPlanDhikrProgressStore` and writes through `saveDailyPlanSessionCount`, using the captured session date; it does not seed from or overwrite the ordinary lifetime counter map.
- [x] Confirm the date-scoped Dhikr ledger rejects writes to closed dates through `DailyPlanClosureStore.withOpenDate`, serializes mutations under `DailyPlanMutationLock`, and records idempotency event IDs.
- [x] Trace Quran task entry and reader callbacks: production currently opens the verified page range and writes visited pages through `DailyPlanStore.recordQuranPage(date, taskId, page, firstPage, lastPage)` (V1).
- [x] Confirm the V2 staged progress store has separate date-scoped task/member and Quran-page mutation APIs, but production Quran reader callbacks do not yet write to that store. The V2 preview therefore does not yet represent complete production session parity.
- [x] Confirm the projection source adapter intentionally preserves full V2 `PlanItem` / `ProjectedPlanItem` identity and does not flatten it into V1 `DailyPlanTask`.
- [ ] Define a lossless V2 progress adapter for Dhikr and Quran that keys state by selected date + `projectionId` + source item/member identity; preserve multiple projections of one canonical Dhikr as independent placements.
- [ ] Define exact V1 compatibility/read-through behavior for existing open dates, closed snapshots, Quran range progress, grouped Dhikr members, and LegacyFallback before any production write routing changes.
- [ ] Add instrumentation coverage for end-to-end session entry → progress mutation → dashboard readback → reopen, including duplicate projections, closed-date rejection, Quran page range completion, and date switching.
- [ ] Only after the above passes, route one reversible production slice through V2 while retaining V1 fallback and an explicit rollback path.

**Boundary decision:** Do not change `MainActivity` session writes or the Quran reader callback in this audit batch. Dhikr session progress is already date-scoped; Quran remains V1-backed. No V1 data was migrated or rewritten, no V2 production switch, APK, device acceptance, merge, or `main` update occurred.

## Daily Plan V2 — projection-scoped Quran progress ledger (2026-12-16)

- [x] Add a V2 Quran page-progress record keyed by `projectionId`, retaining the source item ID and immutable resolved page range.
- [x] Keep legacy V1 task-keyed Quran progress readable and separate; do not merge two placements of the same Quran item.
- [x] Upgrade the shared date-progress JSON record from schema 2 to schema 3 while retaining schema-1 and schema-2 readers; existing data is upgraded only on an explicit write.
- [x] Preserve projected Quran progress through the V2 verified-read merge boundary and reject identity collisions rather than overwrite.
- [x] Extend the staged fingerprint for non-empty projected Quran state while preserving the prior canonical hash format when the new field is empty.
- [x] Keep migration-stage retries compatible with existing schema-2 payloads by comparing decoded payload identity rather than raw JSON serialization.
- [x] Add instrumentation coverage for two placements of the same Quran source item, idempotent page visits, range completion, source/range identity reuse rejection, closed-date rejection, legacy-ledger preservation and schema-2 upgrade.
- [x] Add a regression case proving schema-2 migration-stage retries remain idempotent after the schema-3 upgrade without rewriting the original staged bytes.
- [x] Add unit coverage that projected Quran page changes affect the staged fingerprint while map iteration order does not.
- [x] Exact-head CI #49843900790 passed on `2100c6f1103d348e21782eac6f85cf8ae0ce9a12`: stable Debug certificate verification, Kotlin/unit tests, Android test compilation, Lint, Quran catalog/signing checks, Quran.ws Hafs QVP validation and Tanzil source-package validation all succeeded. Debug APK job was skipped.
- [ ] Device/emulator instrumentation execution remains pending.
- [ ] Next: define how a V2 `projectionId` is carried from the V2 projected-plan item into Quran reader launch. Current production launch still supplies a V1 `DailyPlanTask` ID only; do not synthesize a V2 projection ID from that legacy ID. Then add explicit V2 reader session context (date + projectionId + source item + resolved range), verify reopen/readback and closure snapshot freezing, and only then plan reversible routing.
  
**Boundary:** This is a V2 data-layer slice only. The Quran reader callback and V1 production write path are unchanged; no live V2 switch, migration writes, APK, device acceptance, merge, or `main` update occurred.


## Quran reader callback boundary audit — 2026-12-16

- [x] Confirmed `QuranReaderScreen` currently accepts `activeQuranTaskId` and an `onQuranPageViewed(page)` callback, without a V2 projection identity.
- [x] Confirmed `MainActivity` production callback writes visited pages through `DailyPlanStore.recordQuranPage(date, task.id, page, firstPage, lastPage)` (V1).
- [x] Confirmed Daily Plan Quran launch currently stores a legacy `DailyPlanTask`, date and resolved range; no V2 `ProjectedPlanItem` identity is carried to the reader.
- [ ] Do not wire `recordProjectedQuranPage` until the projection identity is supplied by the V2 dashboard/session launch. A fabricated ID derived from a V1 task ID would collapse the V1/V2 identity boundary and could merge distinct placements.
- [ ] Next bounded implementation: add an explicit immutable V2 Quran reader session context at the V2 launch boundary and test context validation + page-range binding before adding a V2 callback. Keep the existing V1 callback untouched.

**Safety:** exact-head CI for the schema-3 ledger passed in #49843900790. CI compiled Android test sources but did not execute instrumentation on a physical device/emulator. No production V2 reader writes, data migration, APK, merge or `main` update occurred.


## V2 Quran reader session identity boundary — implementation added (2026-12-16)

- [x] Added platform-neutral immutable `QuranPlanSessionContext` carrying operational date, real V2 `projectionId`, source item ID and resolved inclusive page range.
- [x] Context factory accepts only `ProjectedPlanItem` values on the Quran axis; it does not derive V2 identity from a V1 task ID.
- [x] Added unit coverage for source/projection identity separation, duplicate canonical source in different placements, invalid axis, blank IDs and page-range validation.
- [ ] Exact-head CI for commits `75fedab4dd14e00244764cf6fb4de148c5862f94` and `06e5164aecb4292d58c6feed93053345b30b76da` is pending.
- [ ] Android reader launch still does not receive this context. The production V1 reader callback remains unchanged; do not route V2 page writes until the V2 dashboard launch path supplies the actual projected item.
- [ ] Next: test the V2 launch/session adapter and then add a separate V2 reader callback. Preserve V1 writer and V1 fallback until per-date parity is accepted.

**No device instrumentation, production cutover, data migration, APK, merge or main-branch update is claimed.**


## V2 Quran launch-path audit — 2026-12-16 (continued)

- [x] Confirmed the V2 dashboard is an opt-in preview (`azkar_daily_plan_v2_preview`, default disabled), not the production dashboard path.
- [x] Confirmed `DailyPlanDashboardV2PreviewCard` renders projected Quran items as text plus a generic completion checkbox; it has no Quran launch callback and cannot enter the reader.
- [x] Confirmed `ProjectedPlanItem` contains the real `projectionId`, `PlanItem`, placement and origin. `PlanItem.legacyPayload` can preserve exact V1 Quran target kind/reference/detail when supplied; target range must still be resolved against the installed verified Quran corpus.
- [x] Confirmed `DailyPlanDateProgressStore.recordProjectedQuranPage(date, projectionId, sourceItemId, page, firstPage, lastPage)` already rejects out-of-range pages, identity/range reuse and writes to closed dates.
- [x] Confirmed the existing production `DailyPlanDashboardScreen.onOpenQuran` and `MainActivity` reader callback are V1-only. They pass a `DailyPlanTask` ID and write via `DailyPlanStore.recordQuranPage`; these paths must remain unchanged.
- [ ] Implement the missing opt-in preview launch callback from `ProjectedPlanItem` through `DailyPlanDashboardScreen` to `MainActivity`; resolve only from exact typed Quran target metadata and the installed verified corpus.
- [ ] Add separate `QuranPlanSessionContext` state and a separate reader page callback that writes only to `recordProjectedQuranPage`; keep V1 callback independent.
- [ ] Remove the generic task-completion checkbox for Quran preview items once page-range progress is connected; display visited/target pages and completion from the projection-scoped ledger.
- [ ] Add Android instrumentation for launch → initial page → page visit → dashboard readback → close/reopen, plus closed-date rejection and duplicate projections.

**Verification:** Source audit only. No production code changed in this continuation; no exact-head CI run was triggered, no APK/device test, no V2 cutover, no merge, and no `main` update. GitHub connector exposes no workflow-dispatch action in this session, so do not report a CI run as started.

## 2026-12-16 — V2 Quran reader wiring (implementation added; verification pending)
- Added a separate ProjectedPlanItem launch callback from the V2 preview through DailyPlanDashboardScreen to MainActivity; the V1 DailyPlanTask callback remains separate.
- V2 launch resolves the target from preserved legacyPayload metadata against the installed verified Quran corpus. Missing or unsupported target metadata fails closed with a user-visible error.
- V2 reader session uses QuranPlanSessionContext with the actual projectionId and sourceItemId; visited pages write only through DailyPlanDateProgressStore.recordProjectedQuranPage.
- Reader back navigation returns to the daily plan for either V1 or V2 sessions and clears the active session state.
- V2 preview reads back projection-scoped Quran page progress and offers an explicit open-Quran action for Quran items.
- Existing instrumentation coverage exercises independent projected Quran placements, legacy ledger preservation, schema upgrade, and closed-date mutation rejection. The app-level open/read/return/reopen path still requires CI compilation and device validation.
- Code commits: cf42e6199004212e9c5141a1685186e80630de67, 48ebf249723e47d5069ee6aa2842d0883d5e9ba6, 6bcbf5591f9e182ecb60c4607bb64ee22686cce5, 22d595acb6af796772b3455770663a11eb6d7b1a, 49b48460d31c169b75c4e1cb22be301b17f86d9e.
- Verification boundary: Run #3188 passed before these code commits; no workflow run has yet been observed for head 49b48460d31c169b75c4e1cb22be301b17f86d9e. Do not count the new wiring as compiled or device-tested. No APK, merge, or V1 cutover.

- Follow-up guard: the V2 preview now exposes the reader action only when a supported Quran target kind and nonblank target reference are present. Native V2 Quran target metadata is still a separate model task; incomplete targets are intentionally not opened.

## Native V2 Quran target metadata — implementation added (2026-12-16; verification pending)

- [x] Added `QuranPlanTargetKind` and `QuranPlanTarget` to the platform-neutral V2 domain model.
- [x] Added optional `PlanItem.quranTarget`; validation rejects targets on non-Quran axes and blank references.
- [x] Legacy V1 Quran records map into the native V2 target when the original reference is nonblank; legacy payload remains intact for lossless round-trip.
- [x] DailyPlanRuleStore writes native target metadata and reads older schema-1 records by deriving it from the legacy payload only for Quran-axis items. No schema bump is required because the field is optional and additive.
- [x] V2 preview and reader launch prefer native target metadata and retain the legacy fallback.
- [x] Added mapper assertion and rule-store native-target round-trip coverage.
- [ ] Exact-head CI: Kotlin compile, unit tests, Android test compilation and lint.
- [ ] Device/emulator validation: open → read → return → reopen; verify V2 progress readback and no V1 ledger mutation.
- [ ] Add authoring/editor support so newly created V2 Quran items can supply the typed target directly; items without a target remain fail-closed.

**No APK, merge, V2 production cutover, device acceptance or `main` update is claimed.**

## 2026-12-17 — Prayer axis execution tracker

| ID | Task | Status | Exit evidence |
|---|---|---|---|
| PR2-001 | Approve Prayer axis scope and separate prayer-time service | DONE — SPECIFIED | `docs/daily-plan/PRAYER_AXIS_SPEC.md` |
| PR2-002 | Define routine defaults and settings visibility/enablement | DONE — SPECIFIED | Approved categories in Prayer spec; runtime preferences remain open |
| PR2-003 | Define custom one-time/routine prayer goals | DONE — SPECIFIED | Rakaat and optional verified Quran target in Prayer spec |
| PR2-004 | Set pre-prayer reminder default to 15 minutes | CODED — CI PENDING | Domain default + Android repository fallback changed; existing explicit stored values preserved |
| PR2-005 | Define accountability reminders at +30/+60/+120 minutes and stop conditions | DOMAIN CONTRACT CODED — CI PENDING | Pure domain schedule resolver and tests; Android alarms not yet wired |
| PR2-006 | Start post-prayer adhkar reminders only after recorded prayer | SPECIFIED — NOT CODED | Requires recorded-at timestamp and independent adhkar reminder state |
| PR2-007 | Inventory V1 prayer subtasks and map losslessly to V2 | TODO | Mapping matrix + compatibility tests |
| PR2-008 | V2 default routine generation and settings persistence | TODO | Store round-trip and projection tests |
| PR2-009 | Prayer Create editor (Routine/Non-routine/custom goals) | TODO | Compose UI + authoring/readback tests |
| PR2-010 | Prayer View and Achievement/history integration | TODO | Per-date progress and immutable closure tests |
| PR2-011 | Alarm scheduling, notification actions, reboot/timezone/next-prayer cancellation | TODO | Android alarm receiver/instrumentation tests |
| PR2-012 | Exact-head CI and Huawei/Android device acceptance | TODO | Passing exact-head workflow and device checklist |

**Next closed task:** inspect the exact V1 prayer task/subtask representation and build a lossless V1→V2 mapping matrix before implementing the Prayer editor or default projection. No V1 mutation or migration.


## 2026-12-17 — Prayer V1 compatibility and defaults

| ID | Task | Status | Exit evidence |
|---|---|---|---|
| PR2-001 | Approve Prayer axis scope and separate prayer-time service | DONE — SPECIFIED | `docs/daily-plan/PRAYER_AXIS_SPEC.md` |
| PR2-002 | Define routine defaults and settings visibility/enablement | DOMAIN CONTRACT CODED — CI PENDING | `PrayerRoutineDefaults.kt` defines 28 stable items and independent visibility/enabled policy; persistence/projection open |
| PR2-003 | Define custom one-time/routine prayer goals | DONE — SPECIFIED | Prayer spec: rakaat and optional verified Quran target |
| PR2-004 | Set pre-prayer reminder default to 15 minutes | CODED — CI PENDING | Domain default + Android repository fallback; explicit saved values preserved |
| PR2-005 | Define accountability reminders at +30/+60/+120 minutes and stop conditions | DOMAIN CONTRACT CODED — CI PENDING | Pure domain resolver + tests; Android alarms not wired |
| PR2-006 | Start post-prayer adhkar reminders only after recorded prayer | SPECIFIED — NOT CODED | Needs performed-at timestamp and separate adhkar reminder state |
| PR2-007 | Inventory V1 prayer task/subtask and accountability fields | DONE — INVENTORY | `PRAYER_V1_COMPATIBILITY_MATRIX.md`; all nine V1 task kinds and record fields identified |
| PR2-008 | V2 default routine generation and settings persistence/projection | IN PROGRESS — DOMAIN TEMPLATE | 28 stable domain items and visibility/enablement model; Android store and projection remain open |
| PR2-009 | Prayer Create editor (Routine/Non-routine/custom goals) | TODO | Compose UI + authoring/readback tests |
| PR2-010 | Prayer View and Achievement/history integration | TODO | Per-date progress and immutable closure tests |
| PR2-011 | Alarm scheduling, notification actions, reboot/timezone/next-prayer cancellation | TODO | Android alarm receiver/instrumentation tests |
| PR2-012 | Exact-head CI and Huawei/Android device acceptance | TODO | Passing exact-head workflow and device checklist |

**Next closed task:** add persistence/readback for PrayerRoutinePreferences and create the V2-native prayer default rule set behind the closure guard; then implement the custom Prayer Routine/Non-routine editor. Do not migrate or write V1.


## 2026-12-17 — Prayer routine preferences persistence
- [x] Added strict SharedPreferences persistence for PrayerRoutinePreferences (category + per-prayer visibility and enablement).
- [x] Missing settings return all approved categories/prayers visible and enabled.
- [x] Visibility and enabled state round-trip independently.
- [x] Unsupported/corrupt preferences fail closed and are not overwritten.
- [ ] Connect saved preferences to V2 default-rule projection and settings UI.
- [ ] Exact-head CI for current head `c078e2b2cf6ea3f711684a88eb33c1074ebaf0c9` is pending.
- [ ] Prayer alarm scheduling, post-prayer adhkar timestamps, Create/View/Achievement and device acceptance remain open.


- [x] Added `DailyPlanPrayerRoutineRepository.ensureDefaults(date)`: creates the 28 approved daily Prayer-axis routine rules exactly once in the V2 rule store, using stable IDs, `PlanPlacement.PRAYER`, date activation, and the saved enabled preferences.
- [x] Existing complete default sets are idempotent; partial/unknown sets fail closed without overwrite.
- [x] Seeding is guarded by `DailyPlanClosureStore.withOpenDate`; closed dates reject seeding and V1 remains untouched.
- [x] Added Android instrumentation tests for all 28 defaults, stable/idempotent seeding, Rawatib targets, independent visibility vs enablement, partial-set protection, and closed-date rejection.
- [ ] Settings changes still need a versioned rule update path so they affect open/future dates without rewriting prior open-date projections; visible filtering must be connected to the V2 display.
- [ ] Current exact-head CI for `bd8822ffa27c6c8bf75cd98578278dbe71e2850a` has not yet appeared in the workflow-run query; do not treat this commit as verified until it does.


## 2026-12-17 — V2 prayer progress and verification checkpoint

| ID | Task | Status | Exit evidence |
|---|---|---|---|
| PR2-013 | Persist bounded numeric progress for typed prayer goals | CODED — CI PENDING | `DailyPlanDateProgressStore.setTaskProgress` stores completed units by operational date, enforces 0..target, derives completion, and uses the shared closure guard; schema-4 reader retains schema-2/3 compatibility. |
| PR2-014 | Render typed rakaat progress in V2 preview | CODED — CI PENDING | Prayer goals use bounded +/− controls; other items retain checkbox behavior. |
| PR2-015 | Exact-head verification for numeric prayer progress | IN PROGRESS | Run [50048848482](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50048848482) is running against code commit `cf49af5`; stable Debug signing job passed; Kotlin/tests/lint job has not completed. Latest PR-head run [50048913944](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50048913944) targets `63c275c` and is queued. |
| V2- VIEW-001 | Build a V2-only date read model for Create/View/Achievement | DATA LAYER IMPLEMENTED; DESTINATION UI OPEN | Projection coordinator and dashboard source/presentation support Open, Closed V1, Closed V2; complete Create/View/Achievement destination navigation and device acceptance remain open. |
| V2- CLOSE-001 | Add immutable V2 closure snapshot and coordinator | IMPLEMENTED — EXACT-HEAD CI RETEST PENDING | Separate V2 archive, typed prayer ledger, lock-spanning coordinator, digest/readback, fail-closed closure marker and concurrency/corruption/V1-conflict tests are present. |
| V2- ACH-001 | Aggregate V2 achievement from closed snapshots + current open projection | IMPLEMENTED — EXACT-HEAD CI RETEST PENDING | `DailyPlanV2AchievementRepository` reads V2 immutable archives and only the current open V2 projection; V1 history is not fabricated. |

**Next closed task:** finish the shared Create → View → Achievement destination navigation and end-to-end V2 write/read workflow. Keep V1 authoritative until parity, recovery, exact-head CI and device acceptance pass. No production activation, migration, APK, or merge.


## 2026-12-17 — V2 Prayer progress and verification checkpoint

| ID | Task | Status | Exit evidence |
|---|---|---|---|
| PR2-013 | Persist bounded numeric progress for typed prayer goals | CODED — CI PENDING | `DailyPlanDateProgressStore.setTaskProgress` stores completed units by operational date, enforces 0..target, derives completion, and uses the shared closure guard; schema-4 reader retains schema-2/3 compatibility. |
| PR2-014 | Render typed rakaat progress in V2 preview | CODED — CI PENDING | Prayer goals use bounded +/− controls; other items retain checkbox behavior. |
| PR2-015 | Exact-head verification for numeric prayer progress | IN PROGRESS | Run [50048848482](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50048848482) is running against code commit `cf49af5`; stable Debug signing job passed; Kotlin/tests/lint job has not completed. Latest PR-head run [50048913944](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50048913944) targets `63c275c` and is queued. |
| V2-VIEW-001 | Build a V2-only date read model for Create/View/Achievement | DATA LAYER IMPLEMENTED; DESTINATION UI OPEN | Projection coordinator and dashboard source/presentation support Open, Closed V1, Closed V2; complete Create/View/Achievement destination navigation and device acceptance remain open. |
| V2-CLOSE-001 | Add immutable V2 closure snapshot and coordinator | IMPLEMENTED — EXACT-HEAD CI RETEST PENDING | Separate V2 archive, typed prayer ledger, lock-spanning coordinator, digest/readback, fail-closed closure marker and concurrency/corruption/V1-conflict tests are present. |
| V2-ACH-001 | Aggregate V2 achievement from closed snapshots + current open projection | TODO | Closed history is read only from immutable V2 snapshots; never reconstruct missing history or use V1 `DailyPlanAchievementRepository.aggregateCurrent`. |

**Next closed task:** finish the shared Create → View → Achievement destination navigation and end-to-end V2 write/read workflow. Keep V1 authoritative until parity, recovery, exact-head CI and device acceptance pass. No production activation, migration, APK, or merge.



## 2026-12-17 — V1→V2 migration path audit correction

**Status: PARTIAL PATH EXISTS; NOT A PRODUCTION CUTOVER.**
- `LegacyDailyPlanTaskMapper` maps all 17 persisted V1 task kinds to V2 axes and preserves compatibility metadata; completion is extracted separately into date-scoped progress.
- `DailyPlanMigrationDryRun` inventories V1 task/Quran/prayer/closure dates, validates mappability and computes per-date source fingerprints without writing V1.
- `DailyPlanMigrationCoordinator.stageAndVerifyAll()` stages task overrides and task/Quran progress under separate migration IDs, then verifies readback fingerprints using a durable journal. It leaves V1 values untouched. It reaches `VERIFIED` in the observed flow; this method does not perform a production commit/cutover.
- `DailyPlanVerifiedMigrationReader` is wired through `DailyPlanProjectionCoordinator` into `DailyPlanDashboardScreen` **only behind the opt-in V2 preview toggle**. Unverified/mismatched data falls back to V1.
- **Not covered by this bridge yet:** prayer-day records (reader explicitly falls back when prayer records exist), migration of immutable V1 closure snapshots into a V2 archive, full V2 Achievement history, and production read-path activation. The normal dashboard remains V1; V2 preview defaults off.
- Tests exist for stage/readback with V1 unchanged, verified read-only projection, and fallback without a verified journal. Exact-head CI and real-device acceptance remain required.

**Next:** close the missing prayer/closure/history mappings and verify the entire V2 Create→View→Achievement loop before considering any read-path switch. Do not rerun or duplicate a completed migration path; extend the existing coordinator, journal, staged stores and verified reader.

## 2026-12-17 — Lossless Prayer migration protocol locked
- [x] Added `docs/daily-plan/V1_V2_PRAYER_MIGRATION_PROTOCOL.md` to specify the exact extension to the existing V1→V2 bridge.
- [x] Locked the decision to stage the typed `PrayerAccountabilityDay` independently; do not flatten prayer accountability into generic task progress.
- [x] Defined source/staged fingerprint coverage, readback, rollback, backward compatibility for no-prayer journal entries, and fail-closed fallback behavior.
- [ ] Implement the migration-only prayer staging store and typed read model.
- [ ] Add tamper/source-drift/retry/rollback instrumentation tests; retain V1 unchanged.
- [ ] Only then allow verified reader to serve dates with prayer records. No production cutover.

## 2026-12-17 — Typed prayer migration staging integration (CI pending)
- [x] Added a dedicated migration-scoped store for the complete typed `PrayerAccountabilityDay`; V1 prayer preferences and live V2 progress remain separate.
- [x] Extended the read-only V1 payload to expose prayer data only when the original day key exists; malformed data remains a dry-run error.
- [x] Extended staged SHA-256 fingerprinting with every prayer record field and night-prayer counts. The canonical format is omitted when prayer data is absent, preserving old no-prayer fingerprints.
- [x] Integrated stage, readback, explicit typed-value comparison, and migration-scoped rollback into `DailyPlanMigrationCoordinator`.
- [x] The verified reader now requires the staged prayer day to match the current V1 typed day and carries it independently as `DailyPlanStagedProgressSnapshot.prayerDay`; missing/tampered/mismatched data remains `LegacyFallback`.
- [x] Added Android instrumentation coverage for all prayer fields, typed readback, reader projection, tamper rejection, and V1-source preservation.
- [ ] Exact-head CI and device instrumentation execution. Do not call this migration verified until CI succeeds.
- No migration cutover, V1 mutation, APK, PR merge, or production activation.

## 2026-12-17 — V2 immutable closure implementation slice
- [x] Add a separate live typed V2 PrayerAccountabilityDay ledger; migration staging remains isolated.
- [x] Expose a complete V2 date-progress read model and archive JSON without changing the existing progress schema.
- [x] Add V2 closure coordination that holds the shared mutation lock across projection, progress reads, scoring, and immutable archive write.
- [x] Preserve exact projected item identity/placement/targets and typed prayer payload in the V2 archive; archive uses SHA-256 integrity validation.
- [x] Resolve V2 closed dates before live projection and make the shared closure gate recognize V2 archives.
- [x] Add Android instrumentation coverage for archive retry, achievement aggregation, typed prayer round-trip, and post-close write rejection.
- [ ] Exact-head CI for the complete implementation branch; no compile/test/lint success claimed yet.
- [ ] Expand tests for concurrent close-vs-write, corrupted archive preservation, timezone transitions, every progress subtype, and V1 closure regression.
- [ ] Connect the V2 Achievement repository to the Create/View/Achievement destination UI after data-layer gates pass.
- [ ] Device acceptance for create → view → progress → close → history; no APK, merge, or production cutover before gates and approval.

### V2 closure final data-layer test expansion — 2026-12-17
- [x] Score progress by the stable `projectionId` used by the V2 preview/reader, not by source item ID.
- [x] Include completed Dhikr-member selections in Adhkar scoring.
- [x] Map typed prayer defaults to full prayer-accountability fields and prevent MISSED/NOT_YET Fard records from counting as completed.
- [x] Add tests for current-open Achievement, archived Achievement, typed prayer scoring, missed-prayer scoring, concurrent close-vs-write serialization, V1/V2 archive conflict, and changed archive retry rejection.
- [ ] Exact-head CI and emulator/device execution remain the final engineering gates for this data-layer batch.

### V2 closed-day presentation bridge — 2026-12-17
- [x] Extend the selected-date resolution and dashboard source model with an explicit immutable V2-closed state.
- [x] Carry the exact V2 archive snapshot through the dashboard presentation model.
- [x] Render V2 closed-day totals and frozen score in the opt-in V2 preview without enabling edits.
- [x] Add source/presentation tests for exact V2 snapshot retention.
- [ ] Keep full Create/View/Achievement destination wiring and device acceptance as separate rollout gates; V1 remains authoritative.


## 2026-12-17 — V2 closure/archive data layer: verification checkpoint

- [x] Live typed V2 prayer ledger remains separate from V1 preferences and migration staging (DailyPlanV2PrayerProgressStore).
- [x] Immutable V2 archive, atomic date marker, fail-closed corruption handling, SHA-256 integrity, idempotent close and changed-retry rejection.
- [x] Closure coordinator holds DailyPlanMutationLock across projection, all date-scoped progress reads, typed prayer read, axis scoring and archive write.
- [x] Axis-specific scoring consumes projection IDs, Adhkar counters/member selections, Quran page visits, numeric prayer goals and typed Fard/Rawatib/adhan/dua/post-prayer/night accountability.
- [x] V2 Achievement repository reads V2 immutable archives plus the current open V2 projection; it does not reconstruct missing history from V1.
- [x] Closed V2 dates resolve before live projection and render read-only in the opt-in preview.
- [x] Expanded instrumentation sources cover typed prayer round-trip/scoring, archive idempotency/digest mismatch/corrupt marker, concurrent close-vs-write, V1/V2 archive conflict, changed retry, live/closed Achievement, and post-close mutation rejection.
- [x] CI run [#50067735268](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50067735268) passed on code head 824291c66fa97f2f813054cc14ed61568296fd3b: stable Debug certificate verification, Quran package validation, Kotlin/unit tests, Android test compilation and lint. APK job skipped.
- [ ] Exact-head CI for current branch head c3e90b28c84d311417033a2bd5b2c2fad997aba4 is pending: [run #50070665013](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50070665013).
- [ ] Device acceptance on Huawei MatePad and phone: create → view → progress → close → history; confirm timezone/date rollover and frozen display.
- [ ] Full Create/View/Achievement destination wiring, V2 production cutover and V1 migration parity remain separate open tasks.

Status boundary: V2 closure/achievement data layer is implemented and passed one CI run. The current exact-head CI is pending; physical device acceptance and UI destination integration are not complete. V1 remains production-authoritative. No merge, APK, package-ID or signing change.


## 2026-12-17 — Exact-head CI failure and corrective checkpoint
- Current branch head before correction: `048c0d474d42332d4a549f408c415d8b3327fa26`.
- CI run [#50071212824](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50071212824) reached Kotlin/Android-test compilation; it failed because `DailyPlanMigrationCoordinatorTest.kt` referenced the internal canonical prayer serializer without importing it.
- Corrective commit: `dbd057691738e6b5d41fc6bc93b32882eefae1d1` adds the missing import only. Exact-head CI must rerun and pass before marking the batch verified.
- No APK was built; V1 remains authoritative and no merge/cutover occurred.


### Confirmed V2 day-close action — 2026-12-17
- [x] Added an explicit confirmation dialog before freezing an open V2 date; the action is enabled only after prayer defaults finish initializing.
- [x] On success, the existing lock-spanning coordinator persists the immutable archive and the dashboard reloads to the read-only V2-closed presentation.
- [x] Added the behavior to CHANGELOG.md.
- [ ] Exact-head PR CI run [#50075786246](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50075786246) is pending; prior run #50075354499 was cancelled when superseded.
- [ ] Full Create/View/Achievement destinations and device acceptance remain open. No production cutover, merge or APK.


## 2026-12-18 — V2 Calendar closed implementation batch
| ID | Task | Status | Exit evidence |
|---|---|---|---|
| V2-CAL-001 | Connect monthly calendar to V2 selected-date dashboard | CODED — CI PENDING | Calendar open/close, month navigation and day selection are wired to `selectedDate`. |
| V2-CAL-002 | Enforce V2-only historical/live/future facts | CODED — CI PENDING | `DailyPlanV2MonthCalendarDataSource` reads immutable V2 closures, live V2 preview and future V2 projection; unavailable evidence is explicitly marked. |
| V2-CAL-003 | Render month grid and Gregorian/Hijri labels | CODED — CI PENDING | New `DailyPlanV2MonthCalendarView.kt`; Compose tests cover day selection and both month-navigation actions. |
| V2-CAL-004 | Repair exact-head CI compile failure | CODED — CI PENDING | Replaced unresolved `assertExists` import/calls with `assertIsDisplayed` in the progress-controls test. |
| V2-CAL-005 | Exact-head CI and device acceptance | TODO | New exact-head workflow plus 8-state device matrix. |

Safety: V1 dashboard/data, main, package ID, signing identity, version/build number, migration state and production routing are unchanged. No APK or merge.

- Added Compose interaction tests for tapping an exact calendar day and invoking both month-navigation controls (`DailyPlanV2MonthCalendarViewTest`). Exact-head CI remains the acceptance gate.


## 2026-12-19 — Azkar V2 active closure batch

| ID | Workstream | Status | Exit evidence / remaining gate |
|---|---|---|---|
| AZV2-151 | Per-ayah share studio | CODED — QUALITY PASSED; EMULATOR RUNNING | Per-ayah source attribution, optional translation/tafsir, multi-card rendering and batch caption. Complete emulator run and real Save/Share receiver tests. |
| AZV2-152 | Emerald Sanctuary SVG/Figma handoff | CODED — QUALITY PASSED; EMULATOR RUNNING | Editable SVG boards/tokens and native vector sources committed. Actual Figma canvas import is not complete; connector write limit blocked the payload import. |
| AZV2-153 | Full offline reciter library | CODED — FIRST CI FAILED; COMPILE FIX COMMITTED; RETEST PENDING | Exact per-reciter timed-surah list, sequential bulk download, byte-range/resume validation, timing integrity and local storage. Run #50487604641 found a missing MaterialTheme import; fixed in 3f06c2ecd7950a4f5f21a7a7dcba256a6e23bcd4. Physical playback remains open; adapter is migrated to MP3Quran API v4 with stable recitation codes and published coverage; exact-head CI and physical playback acceptance remain open. |
| AZV2-155 | Offline tafsir and difficult-word entry points | CODED — SOURCE COLLECTION PASSED; ANDROID CI PENDING | Five tafsir packages/installers, book #331 coverage floor 6,228, direct reader routes, metered policy and cancellation cleanup. Difficult words use exact Tanzil/Quranics QVP offsets. Device install/airplane-mode/highlight checks remain open. |
| AZV2-156 | V2 Achievement integrity and daily-plan shell | CODED — EXACT-HEAD CI PENDING | Hardens the existing repository in DailyPlanV2ClosureCoordinator.kt; V2 archives only for history, preview only for operational today, strict axis/overall validation; blends outer page shell into app background. Prayer screen source has no explicit border. Device acceptance remains open. |
| AZV2-157 | CI transient dependency recovery | CODED — QUALITY PASSED; EMULATOR RUNNING | Bounded retry for Maven HTTP 429/5xx; merge only after exact-head emulator run. |
| AZV2-154 | Source-of-truth checkpoint | DOCS UPDATED — CI PENDING | Consolidated workstream register, source provenance, stale-branch audit and release gates in docs/EXECUTION_CHECKPOINT_2026-12-19.md. |
| AZV2-158 | Hijri calendar preference unification | CODED — EXACT-HEAD CI PENDING | IslamicCalendarPreferencesStore is canonical; legacy MainActivity offset migrates once, canonical value wins, corrupt values are surfaced. Device restart test and authority/method selector remain open. |

PR #150 is superseded by #153. Older notes in this tracker that say offline tafsir/word-meaning installers or the private reciter library do not exist are intermediate checkpoints and are superseded by this table. No APK or V2 production cutover is claimed. Keep V1 authoritative until migration parity, exact-head CI and device acceptance pass.


## 2026-12-19 — Remaining V2 product backlog after the active PR batch

The following are genuine roadmap items beyond PRs #151–#157; they are not included in the current implementation batch and must not be reported as complete:

- Daily Plan V2 workspaces: current source already exposes CREATE, VIEW, ACHIEVEMENT and Calendar; the V2 Quran plan launch carries the exact projection/session context, records page progress and returns to the originating date/projection. Remaining acceptance is on-device authoring, open/read/return/reopen and progress verification, plus complete V1→V2 historical migration parity before any production cutover.
- Prayer axis runtime: the typed V2 prayer-goal/progress model and dashboard exist, but recurring reminder scheduling, per-category enable/visibility settings, custom prayer-goal editing and post-prayer adhkar reminder integration still require a closed implementation and tests.
- Hijri calendar: the separate Hijri occasions screen supports a persisted manual ±2-day offset. PR #158 unifies the legacy preference key with IslamicCalendarPreferencesStore; a selectable moon-sighting authority/calculation method remains open.
- Personal Dhikr library: create/edit, notes, exact Quran-source provenance, group placement and repetition-target integration exist. Safe trash/restore/permanent-delete reference guards and personal favorites integration remain open; do not add destructive deletion without checking group and plan references.
- V2 Quran target authoring: the reader launch/session/progress bridge exists in source; finish native target authoring/editing, return-state/device acceptance and historical projection consistency.

These are the next closed workstreams after the current PR/CI batch. Preserve V1 as production authority until the migration and rollback gates pass.


## 2026-12-19 — Verified active workstream status refresh

| ID | Workstream | Current status | Next closure gate |
|---|---|---|---|
| AZV2-151 | Quran share studio | MERGED | Physical Save/Share receiver acceptance remains. |
| AZV2-152 | SVG/Figma handoff | CLOSED UNMERGED | SVG source handoff retained; actual Figma canvas import remains open. |
| AZV2-153 | Offline reciter library | API v4 CODED — EXACT-HEAD CI PENDING | Exact-head Android workflow, then MatePad/phone pause-resume-delete/offline playback. |
| AZV2-154 | Source-of-truth checkpoint | DOCS REFRESHED — EXACT-HEAD CI RERUN REQUIRED | Current-main sync and fresh exact-head workflow; no APK. |
| AZV2-155 | Tafsir/difficult-word entry points | CODED — KOTLIN/UNIT/LINT/SIGNING PASSED; EMULATOR BOOT FAILED | Rerun instrumentation on a working emulator and perform offline/device acceptance. |
| AZV2-156 | V2 Achievement integrity / page shell | CODED — KOTLIN/UNIT/LINT/SIGNING PASSED; EMULATOR BOOT FAILED | Rerun instrumentation and verify daily-plan historical/current behavior on device. |
| AZV2-157 | Maven transient retry | CODED — KOTLIN/UNIT/LINT/SIGNING PASSED; EMULATOR BOOT FAILED | Merge only after exact-head verification; ensure retry logic is actually exercised. |
| AZV2-158 | Hijri preference unification | CODED — KOTLIN/UNIT/LINT/SIGNING PASSED; EMULATOR BOOT FAILED | Rerun instrumentation, restart persistence, and implement/select authority method separately. |

All emulator failures above occurred before instrumentation because emulator-5554 did not boot. They are not app assertion failures. No release APK or V2 production cutover is claimed.


## 2026-12-23 — V2 Adhkar groups and lifecycle workstream

| ID | Task | Status | Closure evidence |
|---|---|---|---|
| ADH-V2-01 | Audit existing V2 authoring, group repository, reader reuse, progress ledger, and operational-day rules | DONE — SOURCE AUDIT | Existing V11 placement picker, recurring rule editor, date-scoped counter store, user group tree, and shared ordinary Adhkar card path identified on main. |
| ADH-V2-02 | Add user-group membership and occurrence-context identity to V2 adhkar rules | CODED — MAIN INTEGRATION; DEVICE REVIEW PENDING | Group-aware authoring/projection/reader context is wired; schema-v1/2 data migrates on read into schema-v3 active and cumulative counters. |
| ADH-V2-03 | Reuse ordinary Adhkar card/full-screen reader for all V2 groups | CODED — EXISTING PATH REUSED; DEVICE REVIEW PENDING | V2 group cards and full-screen shortcuts route through the existing ordinary Adhkar reader/card path. |
| ADH-V2-04 | Add ijtihadi target rules with general → group → placement/dhikr precedence | SOURCE CODED — MAIN INTEGRATION; REVIEW PENDING | Existing resolver is applied to open projections, calendar previews, and day-close scoring; target changes do not rewrite active or cumulative counts. |
| ADH-V2-05 | Add group scheduling and occurrence-based reset | SOURCE CODED — DATE/CONTEXT LIFECYCLE | Existing recurrence projection is keyed with date-scoped progress; partial sessions retain active counts, full completion resets active presentation only, and cumulative date totals remain. |
| ADH-V2-06 | Close partial/full progress, undo, calendar, and day-boundary acceptance | SOURCE CODED — REVIEW/DEVICE ACCEPTANCE OPEN | Contextual totals feed calendar preview and immutable closure scoring; undo is scoped to date/group context; existing operational-day boundary remains authoritative. |
| ADH-V2-07 | User APK/device acceptance | BLOCKED — USER TRIGGER | Do not build or dispatch APK workflow until user explicitly requests it. |
| ADH-V2-08 | Replace arrow ordering with drag-and-drop for groups and members | SOURCE CODED — REVIEW PENDING | Long-press drag handles reorder root/subgroups and selected adhkar members through the existing group controller; no build or tests run. |

Safety: continue from main; no V2 rewrite, no destructive migration, no V1 historical-data mutation, no Mushaf redesign, and no unsolicited APK/build.


## 2026-12-23 — Adhkar occurrence lifecycle source review

- Confirmed that routine and scheduled Adhkar rules already project against the selected date, including one-time, daily, selected-weekday, monthly-day and yearly recurrence.
- Confirmed the active repetition ledger is keyed by operational plan date; a later occurrence date starts with a fresh active count while the earlier date remains readable in its own ledger.
- Confirmed session completion clears only active presentation counts for the selected group context and preserves date totals; closed dates reject further writes.
- Existing regression source covers new-date isolation, contextual group counters, session-total preservation and closed-date mutation rejection. Tests remain unrun by instruction.
- Optional scheduledAt is persisted in the rule item; actual notification timing/receiver acceptance remains a separate gate and is not marked complete here.
- No second recurrence or day-boundary engine was introduced. No build, tests, emulator, device check or APK.


## 2026-12-23 — Group-scoped Adhkar reminder completion fix

- Fixed V2 reminder suppression to read the projected Adhkar item's own progress context, matching the counter shown in its user-created group.
- Added unit-test source proving a completed count in another group or the legacy canonical counter cannot incorrectly suppress this group's reminder; a completed group-context count does suppress it.
- Test source was added but not run. No build, emulator, device check or APK.
