## 2026-12-28 — Direct counters inside expanded Daily Plan groups
- [x] Show achieved count beside the configured target for each adhkar in an expanded group.
- [x] Add inline increment/decrement controls backed by the existing daily progress store and the same group progress context used by full cards.
- [x] Refresh the plan projection after each counter mutation; keep the full-session action for complete adhkar interaction.
- [ ] Pass exact-main Kotlin/unit/Android-test compilation and lint.
- [ ] Device acceptance: verify target/achieved values, decrement boundaries, persistence after reopening, and shared adhkar in multiple groups.
- No APK build or emulator until explicitly requested.

## 2026-12-28 — Daily Plan group display and save consistency
- [x] Add expandable/collapsible group sections with inline adhkar summaries.
- [x] Verify saved user-group data by reading it back and comparing selected membership.
- [x] Roll back a newly created group if any part of the combined group/rule save fails.
- [x] Exact-main Kotlin compilation, unit tests, Android-test compilation, and lint passed on commit `773aa85a8c074845f19fd890ad81551c268164e2` (workflow run `52264256006`).
- [ ] Device acceptance: verify group expand/collapse, actual rule persistence after leaving/reopening the plan, and counters/progress behavior on the Huawei tablet and phone after an explicitly requested APK build.
- [ ] Replace the compact inline preview with the full ordinary adhkar card/session interaction if device review confirms that counters must be usable directly inside the expanded plan.

## 2026-12-28 — V13 full visibility follow-through
- [x] Preserve all subgroup IDs/titles from imported placements in the reader model.
- [x] Show each dhikr in every source-defined subgroup without duplicating it in its parent collection.
- [x] Update landing counts, drawer navigation, filters, subgroup reorder, and subgroup batch selection to use full membership lists.
- [x] Add regression coverage for complete canonical placement coverage and multi-subgroup records.
- [ ] Pass exact-main Kotlin/unit/Android-test compilation/lint verification.
- [ ] User confirms all groups and adhkar are visible on device after explicitly requested APK build.

## 2026-12-28 — Quran reader readability and difficult-word polish
- [x] Remove the deliberate 260 ms transition from verified difficult-word highlighting; validate exact word key and source text in one pass before applying styles.
- [x] Make the difficult-word meaning card content-sized with a 360 dp maximum width, reduced padding, and tighter spacing; preserve wrapping for longer meanings.
- [ ] Verify highlighting appears immediately on page open and page turns on phone and tablet; profile remaining latency if any.
- [ ] Verify the meaning card on short and long Arabic definitions, portrait/landscape, and light/dark themes.
- [ ] Complete the broader reader scope: fix actual page-area utilization in existing Normal/Expand/Focus stages, and improve Arabic font size, weight, clarity, and contrast without altering Mushaf layout.
- No APK or emulator until explicitly requested.

## 2026-12-28 — V13 prayer group and visibility correction
- [x] Consolidate "أذكار الصلاة" and "أدعية الصلاة" into "أذكار وأدعية الصلاة" in the V13 runtime presentation.
- [x] Arrange the 24 unique prayer adhkar into six subgroups without deleting source records or changing their texts/counts/references.
- [x] Preserve the original V13 JSON and V12 import behavior; normalize only V13 runtime taxonomy.
- [x] Add unit and Android asset-import regression assertions for 649 runtime placements and complete prayer-group coverage.
- [x] Normalize legacy by-sheet subgroup fallback keys after the V13 prayer merge so source projections cannot reintroduce split groups.
- [ ] Pass exact-main unit tests, Android-test compilation, Kotlin compilation, and lint.
- [ ] User confirms all 24 prayer adhkar and their six subgroups are visible on device after the next explicitly requested APK build.
- [ ] Investigate any remaining missing items by comparing loaded package placements with visible reader rows; do not hide or delete records to make counts match.

## 2026-12-28 — V13 import reliability
- [x] Identify why V13 loading fell back to historical drafts: importer threw on source records with no `default_count`.
- [x] Preserve records with unspecified source repetition counts using default count 1, without inventing source wording.
- [x] Add regression test for omitted-count V13 records.
- [ ] Pass exact-main unit tests, Android-test compilation, Kotlin compilation, and lint.
- [ ] Build APK containing V13 only after verification succeeds; emulator remains disabled.
- [ ] User verifies the V13 count and groups on device before closing the task.

## 2026-12-28 — V13 management-center visibility
- [x] Fix preferred draft lookup to match the importer's actual `encyclopedia-v13` version string.
- [x] Keep old 412/288 draft packages preserved while labeling them as historical saved versions.
- [x] Reconcile V13 source matrix: 439 canonical records, 651 placements, 29 groups, and 110 subgroups with no catalog membership mismatches.
- [ ] Run exact-main Kotlin compilation, unit tests, Android-test compilation, and lint.
- [ ] Confirm on device that the management center opens V13 (439 records) and the adhkar reader renders its 651 group placements. Build APK only when explicitly requested.

## 2026-12-27 — Daily Plan adhkar link-only and group editor stability
- [x] Resolve group-link membership from the current saved V13 group tree when the settings revision changes; retain a compatibility fallback for legacy plan groups without a saved group record.


- [x] Stop rendering full adhkar cards inside V2 Daily Plan group cards; keep group summary/progress and open the original adhkar list via link.
- [x] Route legacy/direct adhkar plan entries through the same link-to-session behavior instead of displaying the old embedded cards.
- [x] Align group selection labels with the approved V13 content source.
- [x] Bound the group editor dialog content in a single layout to mitigate the settings/group-editor layout crash.
- [ ] Run exact-main Kotlin/unit/instrumentation verification when permitted; no APK build or emulator.
- [ ] Confirm the group-settings crash is resolved on the user's device. Capture the crash stack trace if it persists; source change alone is not device proof.

## 2026-12-27 — V13 adopted baseline / release gates

- [x] Adopt V13 as the sole target bundled runtime source following explicit user approval.
- [x] Keep VERSION at 13.0.0 and show the active package's actual version/count in the management center.
- [x] Preserve V12 source as a historical reference and retain all V13 per-record editorial states without blanket verification.
- [x] Pass V13 source JSON/schema validation.
- [ ] Pass exact-current-main Android unit tests, Android test compilation, Kotlin compilation, and lint.
- [ ] Implement and verify non-destructive user-state migration for legacy ID 342 / placement references to canonical ID 198 across favorites, notes, counters, sessions, and activity history.
- [ ] Confirm V13 groups and adhkar render on-device after a user-requested APK build; do not build APK or run emulator without explicit request.

## 2026-12-27 — V13 final compatibility gate

- [x] Compare V12/V13 source records, canonical records, aliases, group catalog, placements, and count metadata.
- [x] Switch app source selection and visible active-version labeling to V13; retain V12 source JSON unchanged.
- [x] Add V13 importer tests for 439 canonical items, 651 placements, 29 groups, Hadith Qudsi, ID 449, and duplicate alias resolution.
- [ ] Implement and test non-destructive user-data migration for V12 ID 342 and its old placement keys to canonical V13 ID 198; include favorites, notes, placement counters, lifetime counters, and activity history.
- [ ] Pass exact-current-main unit tests, Android test compilation, Kotlin compilation, and lint.
- [ ] Verify V13 content load and group visibility on the final APK/device after the user explicitly requests a build.
- [ ] No APK or emulator unless explicitly requested.

## 2026-12-27 — Exact-main verification for official V13 promotion

- Run unit tests, Kotlin compilation, Android-test compilation, and debug/release lint on the complete V13-active main tree.
- This is verification only: no APK packaging and no emulator execution.
- V13 schema/semantic validator already passed for the promoted source commit; Android verification must pass on the final current main SHA before calling V13 release-ready.

## 2026-12-27 — Closed content scope; V13 official activation

- [x] Stop adding new adhkar, groups, or content; freeze content at V13 revision 15.
- [x] Promote V13 revision 15 as the official active Android encyclopedia (release 13.0.0).
- [x] Switch MainActivity and Daily Plan source to the V13 asset.
- [x] Preserve V12 JSON unchanged as the previous-release reference and rollback source.
- [x] Preserve V12-lineage stable IDs in V13 imports to avoid losing existing counters, favorites, notes, and sessions.
- [x] Add Android instrumentation coverage for V13 import and source-reference totals.
- [x] Set app VERSION to 13.0.0; leave BUILD_NUMBER unchanged until an APK build is explicitly requested.
- [ ] Pass exact-current-main Android unit tests, Kotlin compilation, Android-test compilation, and debug/release lint.
- [ ] After verification, prepare an APK only when explicitly requested. No emulator unless separately requested.

## 2026-12-27 — V12 no-content regression closure

- [x] Trace the V12 startup source path and identify the silent empty-list fallback on import/install failure.
- [x] Preserve the last readable local content package when the V12 refresh fails; keep the error visible for diagnosis.
- [x] Replace the management-center V11/291 hard-coded banner with actual active-package version and record count.
- [ ] Run exact-main Android verification and the bundled V12 asset import integration test.
- [ ] Confirm on the user's next APK/device test that the V12 reader and management matrix both show their loaded content.
- [ ] Keep V13 isolated until its review is complete and the user explicitly requests the merge. No APK or emulator until explicitly requested.


## 2026-12-27 — Exact-main verification trigger after V13 revision 15

- Request unit tests, Kotlin compilation, Android-test compilation, and debug/release lint against the complete current `main` tree.
- Verification only: no APK packaging and no emulator execution.

## 2026-12-27 — Current checkpoint: V13 revision 15 and operational-day verification gate

- [x] Reconcile V13 status to actual `main` JSON asset and current blob SHA.
- [x] Preserve V12 as the sole active Android content source; V13 remains independent and unmerged.
- [x] Complete V13 revision 15 content batch and observe schema/semantic validation PASS on exact JSON commit `0c7d36c815b6cc3221113c280395a44eca5baa62` (run 52150856455).
- [x] Record latest V13 totals: 452 master records, 439 canonical items, 29 parent groups, 24 distinct Hadith Qudsi texts, 651 runtime placements, 26 unassigned parent items.
- [x] Implement app-wide Midnight/Fajr/Maghrib operational-day choice, one-time migration, atomic SQLite event ledger, in-app/widget routing, and daily/lifetime aggregates in source.
- [ ] Pass exact-current-main Android unit tests, Kotlin compilation, Android-test compilation, and debug/release lint; prior observed release-candidate run was skipped/cancelled.
- [ ] Continue evidence-based V13 review in batches, checking text, attribution, count, virtue, and duplicates separately; preserve source records and original classifications.
- [ ] Keep V12 unchanged; no V13 merge, Android wiring, APK, or emulator without explicit approval.

## 2026-12-27 — Unified operational-day setting and counter ledger (implementation aligned; verification pending)

- [x] Keep V12 as the only active Android content source; leave V13 isolated and unmerged.
- [x] Use one app-wide Midnight/Fajr/Maghrib operational-day setting and migrate the legacy Daily Plan preference non-destructively.
- [x] Resolve Fajr/Maghrib boundaries from saved prayer times and timezone; do not invent a daily date when unavailable.
- [x] Persist replay-safe daily, canonical lifetime, and app-wide lifetime aggregates atomically in SQLite.
- [x] Connect ordinary reader, Daily Plan reader, focus mode, and Glance widget increment/decrement events to the ledger using shared event IDs.
- [x] Keep placement/session reset and hide/show behavior separate from lifetime aggregates; preserve old daily buckets on rollover.
- [x] Add migration, precedence, boundary, replay, undo, rollover, unresolved-date, and lifetime-baseline regression coverage.
- [ ] Pass exact-main Android unit tests, Kotlin compilation, Android-test compilation, and debug/release lint.
- [ ] Review all reports and close only against the exact verified main SHA. No APK or emulator unless separately requested.

## 2026-12-27 — V13 revision 9 Hadith Qudsi batch

- [x] Verify three additional Hadith Qudsi narrations against primary collections and hadith-reference records.
- [x] Add records 465–467 to `group_029` with narrators, sources, grading, wording/context notes, and references.
- [x] Preserve the study-only policy: no repetition count or devotional timing.
- [x] Update V13 metadata, change ledger, group/subgroup counters, and batch documentation.
- [x] Observe successful V13 schema/semantic validation for exact revision-9 commit `4f50c8407b2657d1174143ef68e7d13340888b8d` ([run 52142934485](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52142934485)).
- [ ] Continue source-based review of further distinct Hadith Qudsi narrations without duplication.
- [ ] Keep V12 unchanged; no V13 merge, app wiring, APK, or emulator without explicit approval.

## 2026-12-27 — Atomic counter ledger finalization

- [x] Store event IDs, operational-day totals, canonical lifetime totals, and app-wide lifetime total in one SQLite transaction.
- [x] Migrate legacy canonical lifetime totals once without lowering any existing value.
- [x] Route in-app and Glance widget increments/decrements through the same atomic ledger.
- [x] Keep lifetime counting active when prayer-boundary resolution fails; omit only the unresolved daily bucket.
- [x] Persist core aggregates before optional activity-history writes.
- [x] Add unresolved-date, same-day undo, replay, rollover, and migration tests.
- [ ] Observe successful Android verification for the exact current main head. APK remains unrequested and unbuilt.

## 2026-12-27 — Unified adhkar progress and counter totals

- [x] Resume Daily Plan sessions at the same date/context, dhikr, and saved count.
- [x] Require confirmation before resetting the active counter.
- [x] Auto-complete the selected session and clear only presentation counters; preserve cumulative totals and event IDs.
- [x] Persist canonical lifetime totals and show their app-wide sum.
- [x] Persist operational-day daily totals in SQLite with unique event IDs; retain prior day buckets and apply same-day decrement/undo.
- [x] Include Glance widget counter actions in activity, daily aggregate, and lifetime totals.
- [x] Add coverage for session persistence, completion/reset scope, rollover, decrement, and replay protection.
- [ ] Observe successful Android verification for the exact current main head; no APK build unless requested.

## 2026-12-27 — V13 revision 8 Hadith Qudsi batch

- [x] Verify five additional Hadith Qudsi narrations against primary hadith collections and hadith-reference records.
- [x] Add records 460–464 to `group_029` with narrators, sources, grading, wording-variant notes, and references.
- [x] Preserve the study-only policy: no repetition count or devotional timing.
- [x] Update V13 metadata, change ledger, group counters, and batch documentation.
- [x] Observe successful V13 schema/semantic validation for corrected revision-8 JSON commit `bb8db7815d2fc5775adc5d2b6c68976792ab68a3` ([run 52139641282](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52139641282)).
- [ ] Continue source-based review of further distinct Hadith Qudsi narrations without duplication.
- [ ] Keep V12 unchanged; no V13 merge, app wiring, APK, or emulator without explicit approval.

## 2026-12-27 — V13 revision 4 coverage pass

- [x] Verify and add Musa's contextual request at Al-A'raf 7:143 (446).
- [x] Verify and add the joint Musa/Harun plea at Taha 20:45 (447).
- [x] Verify and add Sulayman's supplication at An-Naml 27:19 (448).
- [x] Reuse existing Al-Qasas 28:21 and 28:24 records (108/109) without duplication; update curated subgroup references only.
- [ ] Confirm V13 schema + semantic workflow success for this exact JSON revision.
- [ ] Continue the remaining prophet/Quran coverage audit in V13 only.

## 2026-12-27 — V13 revision 3 review decision

- [x] Review the separate wording/context candidate 316/412 against the cited hadith sources.
- [x] Retain both records separately; no alias, merge, content change, or membership change.
- [ ] Continue Quranic/Prophetic coverage audit and daily adhkar source/count review in V13 only.

## 2026-12-27 — V13 revision 2 review pass

- [x] Resolve the pending exact duplicate candidate 198/342 in V13 after verifying the Musnad Ahmad reference number as 20430.
- [x] Preserve alias record 342 and its source provenance while canonicalizing runtime display to record 198.
- [x] Recompute V13 group/subgroup references, canonical totals, and quality audit state.
- [x] Run exact-file semantic parity checks for IDs, aliases, group/subgroup links, icons, and counters.
- [ ] Observe a successful GitHub Actions V13 workflow run on the latest exact main SHA.
- [ ] Continue reviewing the separate wording/context candidate 316/412; preserve both until a multi-variant model is justified.
- [ ] Continue Quranic/Prophetic coverage audit and daily adhkar source/count review in V13 only.
- [ ] Generate a delta-only merge report before any future V13-to-V12 merge.

## 2026-12-27 — V13 independent content track

- [x] Create a separate V13 JSON snapshot from the exact latest V12 revision 7 blob SHA.
- [x] Preserve V12 unchanged as the app's canonical dataset.
- [x] Add V13-specific schema, semantic validator, CI workflow, workspace rules, and future delta-merge policy.
- [x] Record the V12 base SHA and V13 revision-1 lineage metadata.
- [ ] Run and pass V13-specific schema + semantic validation on the current exact main SHA.
- [ ] Continue evidence-based content audit in V13 only: Quranic/Prophetic supplication completeness, daily adhkar source and count review, pending duplicate/count-context reconciliation, and icon/subgroup quality audit.
- [ ] For each V13 content batch, update JSON counters/audits/change ledger, run V13 CI, and record exact SHA.
- [ ] Before any future merge, generate an itemized V13-vs-V12 delta report and obtain approval for any taxonomy or unresolved religious-content decisions.
- [ ] Do not replace V12 wholesale, merge V13, wire V13 into Android, or build APK until explicitly approved.

## 2026-12-27 — Preserve isolated V13 draft boundary

- [x] Record the newly present V13 workspace as an independent `draft-not-merged` dataset based on V12 revision 7.
- [x] Keep V12 as the sole active app asset; do not merge V13 or redirect runtime imports without explicit approval.
- [ ] Complete V12 revision 7 Android verification and signed review APK from the exact final main SHA.
- [ ] Treat any later V13 merge as a reviewed delta against its recorded base SHA, with explicit approval for source/taxonomy/count changes.

## 2026-12-27 — V12 revision 7 release gate

- [x] Reconcile the actual latest JSON as revision 7 and recompute all source/master/canonical/group/subgroup totals.
- [x] Preserve all 10 source aliases and keep the pending 198/342 pair separate pending Ahmad-reference reconciliation.
- [x] Correct record 262's unsupported sihr/possession benefit specificity while preserving the original source benefit and all source evidence.
- [x] Pass the dedicated V12 semantic validator on revision 7.
- [x] Repair four stale importer regression assertions against the current source and pending-review decision.
- [ ] Pass exact-main Android unit tests, Kotlin compilation, Android test compilation, and debug/release lint.
- [ ] Build one signed, update-compatible review APK from that same verified SHA; validate package, version/build, pinned certificate, and SHA-256.
- [ ] Implement the future remote JSON update lifecycle: immutable manifest, HTTPS fetch, size/SHA/schema/semantic checks, staging diff, approval, atomic activation, rollback, and offline fallback.
- [ ] Add regression tests proving update/rollback preserves progress, favorites, notes, personal groups, daily plans, schedules, settings, and Quran reading position.
- [ ] Keep emulator disabled; user device acceptance follows APK handoff.

## 2026-12-27 — V12 release and future data-update plan

- [x] Keep V12 revision 5 as the sole canonical JSON source on `main`.
- [x] Correct protocol snapshot and document immutable IDs, canonical records, alias preservation, taxonomy approval gates, and source-vs-runtime counters.
- [x] Document future compatible update contract and explicitly mark remote updating as not yet implemented.
- [ ] Pass exact-main CI on the final SHA (V12 validation, unit tests, Kotlin compile, Android test compile, lint).
- [ ] Build one update-compatible signed review APK from that verified SHA; validate package, version/build, certificate, and SHA-256.
- [ ] Implement remote manifest + HTTPS download + SHA/schema/semantic validation + staged diff + approval + atomic activation + rollback + offline fallback, reusing existing content repository/store.
- [ ] Add regression tests proving update failure/rollback preserves user progress, favorites, notes, personal groups, daily plans, schedules, settings, and read position.
- [ ] Keep emulator/device tests disabled unless separately requested; user device acceptance follows APK handoff.

## 2026-12-27 — Revision 5 correction and final verification gate

- [x] Correct the stale curated subgroup-reference summary from 279 to the actual 274 references without changing content or taxonomy.
- [x] Bump V12 revision to 5 and record the metadata-only correction in dataset_changelog.
- [ ] Pass V12 semantic validation on revision 5.
- [ ] Pass Android unit tests, Kotlin compilation, Android test compilation, and lint on the final main SHA.
- [ ] Build and validate the signed review APK from that same SHA.

## 2026-12-27 — V12 baseline stabilized; exact-main verification pending

- [x] Re-read latest main and the canonical V12 JSON; record the actual blob SHA and recompute all structural counters.
- [x] Verify master ID uniqueness, alias targets, group/subgroup references, membership uniqueness, icon coverage, and Prophetic Duas index count against the actual asset.
- [x] Repair stale hard-coded V12 importer expectations in the importer and codec unit tests.
- [ ] Run V12 schema/semantic validation and the Android unit-test + Kotlin compile + Android test compile + lint workflow on one final main SHA.
- [ ] Complete a call-site/route audit for every retained V1 compatibility type and verify that no V1 screen or navigation route is reachable. Preserve migration adapters and user data; do not equate compatibility code with an active legacy UI.
- [ ] After verification succeeds, build the user-requested signed APK from that same verified SHA and validate package/version/signature/checksum before sharing it.
- [ ] Continue the closed plan: remote JSON update staging/approval/atomic activation/rollback, then full device review. No emulator unless separately requested.

## 2026-12-27 — Close the six known prophet-dua coverage gaps

- [x] Recheck the six uncovered Quranic locations against the verse text and context.
- [x] Add records 430–435: Zakariyya 3:38, Ibrahim 14:37, Shu'ayb 7:89, Musa 7:151 and 28:16, and Sulayman 38:35.
- [x] Extend the existing prophet-dua index from 32 to 38 positions across 14 prophets, without creating a parallel group or duplicating texts.
- [x] Preserve the Quranic source wording, distinguish spoken supplication from narrative context, and avoid unsupported counts or virtues.
- [x] Repair V12 master/canonical count metadata and alias-aware importer validation; align regression expectations with 401 canonical records, 612 group placements, 109 subgroups and 669 subgroup references.
- [ ] Pass exact-main CI (unit tests, Kotlin compilation, Android test compilation and lint). No APK or emulator.
- [ ] Continue a broader Mushaf-wide completeness review separately; these six known gaps are closed, not a claim that every possible Quranic supplication has been exhaustively indexed.

## 2026-12-27 — Prophetic comprehensive supplication index refinement

- Added existing canonical record 302 to the curated “Jawaami' al-du'a al-nabawi” subgroup alongside 303, 306, and 310. No text was copied and no original membership was removed.
- Updated subgroup totals: 108 subgroups, 631 subgroup references (414 source-derived + 217 curated).
- This is a cross-reference only; canonical item count and parent group totals are unchanged.

## 2026-12-27 — Quranic supplication coverage extension

- [x] Audit the current Quranic supplications group for missing Quranic prayers.
- [x] Add seven missing Quranic passages (2:127–129, 14:35, 40:9, 54:10, 26:169) as canonical records 423–429.
- [x] Add two thematic subgroups and extend Mushaf-ordered and forgiveness/mercy indexes.
- [x] Preserve open-count behavior and avoid invented timing, count, or special virtue.
- [x] Validate all group/subgroup references and update cumulative totals.
- [ ] Continue a full Quranic supplication coverage pass against the complete Mushaf index; review context and avoid extracting a phrase that changes its meaning.
- [ ] Continue prophetic supplications and daily-life adhkar coverage.

## 2026-12-27 — V12 canonical reuse and sequence support

- [x] Resolve exact-text aliases 416→23, 210→280, 409→281, 410→282, 411→191.
- [x] Preserve source rows and all count/source variants; apply context-specific count overrides.
- [x] Add ordered post-prayer tasbih sequence (33+33+33+1) using canonical references.
- [x] Canonicalize runtime references for existing aliases 52, 159, 305, 342, 344, and 414.
- [x] Validate group/subgroup/sequence references and recompute counts.
- [ ] Reconcile food wording/source variants 316/412 without flattening distinct hadith wordings.
- [ ] Integrate sequence_catalog and group/subgroup count overrides into the app runtime; do not claim UI support until code/tests confirm it.
- [ ] Continue primary-source coverage review for Quranic supplications, prophetic supplications, and daily-life adhkar.

## 2026-12-27 — V12 thematic subgroup coverage

- [x] Audit all 28 parent groups and their unassigned subgroup placements.
- [x] Add 39 curated thematic subgroups using 96 existing canonical placements.
- [x] Organize prayer, sleep, repentance, isti'adhah, Friday/seasons, family, salawat, travel, divine names, tasbih, hardship, prophetic supplications, weather, food, mosque, and funeral topics.
- [x] Reduce unassigned subgroup placements from 98 to 2 without forcing unrelated items into a branch.
- [x] Preserve parent group lists, source-matrix memberships, canonical records, text, sources, counts, and editorial statuses.
- [x] Validate subgroup IDs and canonical parent references.
- [x] Resolve exact duplicate pairs 342→198 and 414→324 while preserving full alias records.
- [x] Record unresolved count-context duplicate candidates and wording variants instead of merging them unsafely.
- [ ] Resolve remaining exact-text/count-context conflicts (23/416, 210/280, 281/409, 282/410, 191/411) using per-group count behavior.
- [ ] Reconcile wording/source variants 316/412 against primary hadith wording.
- [ ] Continue evidence-based content coverage review against primary Quran/hadith references before adding any new canonical text.
- No APK or emulator.

## 2026-12-27 — Quranic daily-ward expansion

- [x] Add An-Nur 24:35 and Ali 'Imran 3:26 as canonical records and link them to morning, evening, and daily adhkar.
- [x] Add daily insight/seeing verses (Al-An'am 6:104, Yusuf 12:108, Al-Hajj 22:46, Al-Qiyamah 75:14).
- [x] Add daily opening/mercy verses (Al-Fath 48:1 and Fatir 35:2) and reuse existing Al-Fath 48:20 and 48:24 records.
- [x] Add three daily subgroups and dedicated morning/evening light-and-sovereignty subgroups without changing source-matrix memberships or duplicating verse text.
- [x] Keep all verse repetition open; do not imply a special Sunnah count or timing.
- [ ] Reconcile the existing failing Android unit-test expectations and pass exact-main CI.
- No APK or emulator.

## 2026-12-27 — Daily Plan Legacy presentation isolation

- [x] Add a typed, read-only adapter for the legacy fields required by the V2 dashboard.
- [x] Move legacy Adhkar membership/snapshot and Quran target interpretation behind the adapter.
- [x] Remove direct `legacyPayload` references from the V2 dashboard UI.
- [x] Add domain regression tests for membership deduplication, snapshot retention, typed Quran targets, native-target precedence, and unknown-target rejection.
- [x] Keep migration, serialization, staged progress, and immutable closure history intact.
- [ ] Pass exact-main CI: unit tests, Kotlin compilation, Android test compilation, and lint.
- No APK or emulator.

## 2026-12-27 — V12 multi-group content and subgroup expansion

- Purification: reused canonical record 320 for the post-wudu shahada and supplication; linked existing restroom entry/exit records 236 and 237 without duplication.
- Food and drink: added record 412 for saying “Bismillah” before eating and “Bismillah awwalahu wa akhirahu” if the initial remembrance is forgotten (Bukhari 5376; Muslim 2022; Abu Dawud 3767; Tirmidhi 1858).
- Illness: added record 413 for the supplication when visiting a sick person, preserving the hadith's seven repetitions and context (Abu Dawud 3106; Tirmidhi 2083).
- Travel: added record 414 for the return-from-travel remembrance (Muslim 1342).
- Added 13 curated subgroups to surface existing Quranic supplications, rizq verses/duas, ruqya/protection entries, and post-prayer adhkar. Source-derived memberships and all 28 parent groups remain intact; weak reports remain clearly labeled.
- Current content totals: 391 master rows, 387 canonical dhikr, 594 runtime group references (591 canonical placements), 62 subgroups (42 source-derived + 20 curated), and 510 subgroup references; 98 parent items remain unassigned to a subgroup and are preserved in their parent groups.
- Exact-main CI is the acceptance gate. No APK and no emulator.

## 2026-12-26 — V12 duplicate resolution and quality closeout

- Source JSON retains 388 source-history rows and 579 original matrix memberships. Four explicit aliases (52→53, 159→158, 305→225, 344→343) import as 384 canonical dhikr and 586 canonical runtime placements; original source rows and matrix evidence remain preserved.
- Completed the 12 flagged quality follow-ups: restored the complete reviewed text for 342; clarified count paths for 191/192; removed unsupported fixed-count implications from 247 and 272–282; cleaned misleading display labels while retaining original names, count variants and source annotations.
- Open/flexible repetition settings now import as user-selectable instead of being accidentally fixed at one.
- Added unit coverage for duplicate alias resolution, canonical placement union, source matrix retention, complete reviewed wording, safe count options and ijtihadi preservation; updated Android asset acceptance counts.
- No source row, original excerpt, source reference or group membership was deleted/reclassified. No APK and no emulator.

## 2026-12-26 — Calendar axis indicators

- [x] Show per-day planned Adhkar, Quran and Prayer counts inside each calendar cell.
- [x] Include the three category counts in each day's accessibility description.
- [x] Carry category counts from future projections and immutable/live closure snapshots.
- [x] Add domain coverage for category-count projection and set the monthly save/restore fixture to 13, 14 and 15.
- [x] Close all 12 V12 quality follow-ups with per-record resolution notes, preserved source evidence and regression tests.
- [x] Correct record 247's effective numeric count to the approved flexible default of 1 while preserving original source count variants.
- [ ] Complete edit/reopen acceptance and remaining reader/progress/device gates.
- No APK or emulator.

## 2026-12-26 — Shared monthly day picker

- [x] Replace monthly free-text input with the same selectable 1–31 day grid in Adhkar, Quran and Prayer editors.
- [x] Support selecting multiple days, including 13, 14 and 15; toggle individual days off.
- [x] Add domain regression coverage for the selected dates across months.
- [x] Keep the unified calendar visible while the selected day's full plan refreshes below.
- [ ] Verify exact-main CI and schedule persistence/edit/reopen.
- No APK or emulator.

## 2026-12-26 — Unified Daily Plan calendar

- [x] Keep one calendar visible while selecting dates; show that date's complete Adhkar, Quran and Prayer plan below the calendar.
- [x] Route daily, weekly and monthly rules through the same date projection.
- [x] Confirm multi-day monthly recurrence (e.g. 13, 14, 15) in Adhkar, Quran and Prayer editors using `MonthlyDays`.
- [x] Improve calendar-day visual indicators so Adhkar, Quran and Prayer requirements are recognizable at a glance.
- [ ] Verify recurrence persistence/edit/reopen and exact-main CI.
- No APK or emulator.

## 2026-12-26 — Daily Plan schedule editor completion pass

- [x] Adhkar monthly recurrence now accepts one or more selected days (1–31), rather than silently using only the creation date.
- [x] Adhkar yearly recurrence now accepts an independent month/day from a calendar picker.
- [x] Quran yearly recurrence now accepts an independent month/day from a calendar picker.
- [x] Prayer yearly recurrence now accepts an independent month/day from a calendar picker.
- [x] Confirmed the Daily Plan source package is loaded from `azkar-encyclopedia-v12.source.json` in `MainActivity.kt`; active specification references corrected from V11 to V12.
- [ ] Verify latest exact-main CI run (Kotlin/unit tests/Android test compilation/lint).
- [ ] Verify schedule serialization round trips and edit/reopen state for all three axes.
- [ ] Complete reader-return, view-card, progress isolation, and device acceptance gates.
- No APK or emulator.

## 2026-12-26 — Reversible V12 source selection

- [x] Centralize parent-group/subgroup selection transitions in a domain operation.
- [x] Selecting a whole source group clears its prior subgroup selections; selecting a subgroup replaces the whole-group selection while preserving other selected subgroups.
- [x] Unchecking removes only the selected scope, so choices can be removed and re-added.
- [x] Add unit coverage for parent and subgroup check/uncheck transitions.
- [ ] Run full CI verification on the latest `main` head.
- [ ] Continue explicit per-placement count override and ijtihadi target-only acceptance checks.

## 2026-12-26 — V12-only verification rerun

- [x] Remove V11 source-file dependencies from the two failing unit tests.
- [x] Assert the canonical V12 import contract in the codec test: 388 records, 579 placements, 28 groups, 42 subgroups, and 42 intentionally blank authored names.
- [x] Make the content-merger test use isolated primary/supplemental fixtures rather than importing V11.
- [ ] Re-run exact-main Kotlin compilation, unit tests, Android test compilation, and lint.
- [ ] Implement and test explicit count-conflict resolution and per-group overrides.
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

## 2026-12-26 — Activate V12 in the app (implementation checkpoint)

- [x] Verify the official V12 asset blob fingerprint on `main`.
- [x] Switch the active app loader and Daily Plan source label to V12.
- [x] Import stable source group IDs, all 42 subgroup IDs, overlapping subgroup memberships, and official group order.
- [x] Preserve blank names without inventing labels or exposing source IDs.
- [x] Parse V12 default/ijtihadi count separation, editable fallback flags, flexible values, and multi-part count components.
- [x] Extend content-package JSON codec and strict validation for the new V12 metadata.
- [x] Update importer tests to use V12 and keep V11 compatibility covered by an inline fixture (no V11 asset copy).
- [ ] Exact-main Kotlin compilation, unit tests, Android test compilation, and lint.
- [ ] Replace active custom-group authoring with V12 group/subgroup references and a direct canonical-library fallback.
- [ ] Implement first-occurrence canonical-ID deduplication, stable order/reordering, per-group count overrides, component overrides, and explicit conflict resolution.
- [ ] Migrate or safely preserve existing user-created groups without losing user data; then remove legacy authoring entry points from the active UI.
- [ ] Verify add/remove/reselect/delete/reopen and old-data compatibility. No APK or emulator unless explicitly requested.

## 2026-12-26 — Unified group composition editor

- [x] Combine saved-group references and direct dhikr selection in one create/edit flow.
- [x] Remove the separate include-groups dialog and duplicate row action.
- [x] Persist group details, direct ordered members, and included group IDs atomically.
- [x] Prevent cyclic group selection while retaining existing selected groups for removal.
- [x] Add regression coverage for atomic composed-group creation.
- Exact-head verification remains pending for the latest implementation commit (`ec9192b`).
- [ ] Exact-main Kotlin compilation, unit tests, Android test compilation, and lint.
- [ ] Device acceptance on phone and MatePad. No APK or emulator unless explicitly requested.

## 2026-12-26 — V12 count integrity and display-label hardening

- [x] Keep missing authored dhikr names blank; show content preview separately and never expose internal IDs.
- [x] Preserve overlapping source-subgroup placements; deduplicate only when resolving a custom group's final membership.
- [x] Normalize editable counts for IDs 187 and 205 while retaining legacy source fields.
- [x] Add component-level counts for multi-part items 207, 244, 253, and 268.
- [x] Re-read GitHub main and validate 388 unique records, 28 groups, 579 memberships, 42 subgroups, and zero count/group coverage errors.
- [ ] Wire the app's group creator and reader to the component-count and blank-name behavior; verify custom-group count-conflict resolution.

---

## 2026-12-26 — V12 composite-group data foundation

- [x] Preserve the 388 canonical records and all 28 existing source groups without deletion or reclassification.
- [x] Add the 42 source-derived subgroup references and retain unassigned subgroup entries at their parent-group level.
- [x] Define custom composite groups using source group/subgroup references, canonical-ID deduplication, selection order, manual reordering, and library fallback.
- [x] Define safe count inheritance and explicit conflict resolution for composed groups.
- [x] Validate JSON read-back: 388 unique item IDs, 579 group memberships, 42 subgroups, zero subgroup coverage errors, zero missing count settings, zero group-ID mismatches.
- [ ] Wire the app's group creator and reader to this schema; verify no legacy group-creation path is invoked.

---

## 2026-12-26 — Exact-head verification passed

- Exact `main` head `c965427133dda4e25cefa77c4226b4c20ba50f0d` passed the `Android Verification and Release Candidate` workflow (`51944339465`).
- Kotlin compilation, unit tests, Android test compilation, and lint all passed; reports uploaded.
- Stable signing-key verification, APK build, and emulator instrumentation were skipped by workflow design. No APK was produced and no emulator was run.
- Remaining acceptance gate: install/test on phone and Huawei MatePad (portrait/landscape), verify the full Create/View/Done flow and Quran reader return behavior. Build an APK only after explicit user request.

## 2026-12-26 — Schedule validation hardening

- [x] Require at least one selected weekday for Quran weekly recurrence.
- [x] Include Quran schedule end-date validity in the save gate.
- [x] Confirm equivalent weekly/end-date validation in Adhkar and Prayer editors.
- [x] Exact-head Kotlin compilation, unit tests, Android test compilation, and lint passed on `c965427` (`51944339465`).
- [ ] Device acceptance on phone and MatePad; APK only after explicit request.

---

## 2026-12-26 — Phone responsiveness and named Adhkar cards

- [x] Wrap schedule choices into responsive rows for narrow phone screens.
- [x] Give saved Adhkar group headers larger titles, color tint, and 3D elevation.
- [x] Apply consistent restrained 3D depth to Create cards, Adhkar group cards, and Quran target cards.
- [ ] Exact-head Kotlin compilation, unit tests, Android test compilation, and lint.
- [ ] Device acceptance on phone and MatePad; APK only after explicit request.

---

## 2026-12-26 — Visual and terminology cleanup

- [x] Remove all user-visible routine/non-routine labels and replace them with schedule frequencies.
- [x] Apply restrained 3D elevation and axis-specific colors to Create cards.
- [x] Keep Quran target cards prominent, tappable, and highlighted on reader return.
- [x] Preserve Prayer's existing accounting while using the shared schedule vocabulary and AM/PM time display.
- [ ] Exact-head Kotlin compilation, unit tests, Android test compilation, and lint.
- [ ] User device acceptance on phone and MatePad. APK only after explicit request.

---

## 2026-12-26 — Daily Plan group-first flow and legacy boundary

- [x] Ask for and confirm the Adhkar group name before browsing the V11 encyclopedia.
- [x] Collapse encyclopedia sections and subgroups by default.
- [x] Allow combined selection of existing groups/subgroups and individual adhkar in the named group.
- [x] Remove the obsolete after-selection group-name flow.
- [x] Mark the V1 task/dashboard model as migration-only; keep V2 as the sole active Daily Plan UI.
- [x] Use AM/PM for Prayer time selection/display while preserving 24-hour storage.
- [x] Render saved Adhkar groups under the chosen group name with the dedicated Adhkar reading cards.
- [ ] Finish remaining visual polish for Adhkar group headers and the full View workspace.
- [ ] Run exact-head Kotlin compilation, unit tests, Android test compilation, and lint. No APK or emulator.

**Current status:** implementation checkpoint committed on `main`; exact-head CI is pending.

---

## 2026-12-26 — Quran group cards and return-state continuity

- [x] Show Quran targets as large, colored 3D cards with prominent canonical labels.
- [x] Open the Quran reader by tapping the card itself.
- [x] Persist and restore the selected plan date, workspace, axis, scroll offset, and last-opened card.
- [x] Mark completed Quran targets with a visible check and completion label.
- [x] Complete group-tree selection for multiple existing groups/subgroups and individual adhkar in one named group; all source sections/subgroups start collapsed.
- [ ] Run exact-head Kotlin compilation, unit tests, Android test compilation, and lint. No APK or emulator.

**Current status:** source implementation committed on `main`; exact-head verification is the next gate.

---

## 2026-12-26 — Daily Plan group-first schedule redesign

- [x] Replace Quran and Prayer's two creation actions with one action per axis.
- [x] Replace visible routine/non-routine choices with one-time/daily/weekly/monthly/yearly schedule choices inside each editor.
- [x] Ask for and confirm the new Adhkar group name before the encyclopedia selection flow.
- [x] Allow selected existing group membership and individual V11 canonical adhkar to be composed into the named group.
- [x] Preserve V2 stores, progress ledgers, closed-day archives, prayer-accountability records, and read-only V1 migration boundary.
- [ ] Complete the unified multi-group/subgroup/individual selector and collapsed-by-default hierarchy.
- [ ] Replace compact Quran rows with large named 3D cards and verify reader return-state/completion ring behavior.
- [ ] Run exact-head Kotlin compilation, unit tests, Android test compilation, and lint. No APK or emulator.

**Current status:** first implementation pass committed on `main`; verification pending. See `docs/daily-plan/DAILY_PLAN_GROUP_SCHEDULE_REDESIGN_2026-12-26.md` for the closed roadmap.

---

## 2026-12-26 — Adhkar card unification

- [x] Add global New / Classic card selection in Appearance Studio, defaulting to New.
- [x] Use the shared new presentation for standard Adhkar reading and Daily Plan Adhkar sessions.
- [x] Restore management actions, reorder, completion dismissal, verification state, source/virtue/repetition details, and responsive/reduced-motion behavior in the new card.
- [x] Persist the choice without touching content, counter, or session records; add default and persistence tests.
- [ ] Re-run Kotlin compilation, unit tests, Android test compilation, and lint after fixing swipe-state compilation errors. The `[build]` commit below triggers verification followed by the signed APK job; emulator remains disabled.

## 2026-12-26 — Daily Plan V11 source restoration

- [x] Restore V11 as active runtime source so saved Daily Plan references resolve to their original canonical adhkar IDs.
- [x] Keep V12 separate and inactive until documentation/review and merge approval are complete.
- [ ] Verify Kotlin compilation, tests, Android test compilation, and lint on the exact updated `main` head.
- [ ] Build APK only after explicit request and successful verification.

## 2026-12-26 — Daily Plan card routing

- [x] Isolate ordinary Adhkar card from Daily Plan card presentation.
- [x] Route Daily Plan reader sessions to `DailyPlanAdhkarCard`.
- [x] Connect the selected adhkar text color to the dedicated card with contrast protection.
- [ ] Verify exact-main Kotlin compilation, unit tests, Android test compilation, and lint.
- [ ] User device review after a future explicitly requested APK.

**Current status:** routing source committed; verification pending. No APK or emulator run.

---

## 2026-12-26 — Daily Plan card text color themes

- [x] Add multiple selectable writing-color presets for the Daily Plan Adhkar card.
- [x] Reuse the existing persisted adhkar text color preference; retain custom color selection.
- [x] Keep automatic contrast protection and leave card geometry/header/counter behavior unchanged.
- [ ] Run exact-main Kotlin compilation, unit tests, Android test compilation, and lint.
- [ ] Review the resulting card on device after the user installs a future explicitly requested APK.

**Current status:** source implementation committed as `98f3419`; quality gate pending. No APK or emulator was run.

---

## 2026-12-26 — V12 verified-content correction (next milestone)

- [x] Review all 388 canonical records and document source/wording/grade/count/time/context decisions.
- [x] Identify weak, disputed, mawquf, and ijtihadi entries that must not be labeled as verified Prophetic adhkar.
- [x] Identify duplicates, composite texts, unsupported counts, and timing/occasion mismatches.
- [ ] Apply approved corrections to the V12 canonical JSON on main; preserve source IDs and all original group memberships.
- [x] Complete the 14 incomplete Quranic texts identified in the audit using a trusted Mushaf source; remove stray ellipses from complete verses.
- [ ] Complete supplications 305, 343, and 350 from their verified source texts.
- [ ] Split composite records 342 and other mixed/variant texts; keep each narration wording tied to its own source.
- [ ] Consolidate duplicate canonical texts without losing source IDs, count variants, or group placements.
- [ ] Keep weak/disputed/ijtihadi entries clearly separate from the verified Prophetic set; do not label a mawquf athar as marfu.
- [ ] Update importer/tests and validate expected canonical records and group placements after migration.
- [ ] Run Kotlin compilation, unit tests, Android test compilation, and lint. No APK or emulator unless explicitly requested.

**Current status:** audit complete; data correction and app integration are the next closed milestone. Do not start unrelated UI work during this milestone.

---

## 2026-12-25 — Daily Plan visibility and ijtihadi settings ownership

- [x] Keep completion semantics: clear active presentation counters on full-group completion; preserve target counts and date-scoped cumulative totals.
- [x] Invalidate the visible adhkar projection when session-hidden or session-dismissed membership changes, so completed group members can reappear after reset/re-entry.
- [x] Consolidate ijtihadi enablement, conditional rules, group targets, and placement overrides under **إدارة الأذكار** only.
- [x] Remove duplicate ijtihadi controls from general Settings while retaining all existing saved preference keys/data.
- [x] Verify group-target writes with commit + read-back and display errors instead of crashing.
- [x] Add a completed-group visibility restoration regression test.
- [ ] Run exact-head Kotlin compilation, unit tests, Android test compilation, and lint. No APK or emulator.

---

## 2026-12-25 — Correct the Daily Plan Adhkar redesign

- [x] Add a dedicated `DailyPlanAdhkarCard`; stop reusing the legacy `AdhkarReadingCard` for the active Daily Plan V2 adhkar display.
- [x] Keep target-first progress semantics (`target / achieved`), target editing, progress actions, group title and adhkar content.
- [x] Use the persisted adhkar text-color setting in the dedicated card with contrast protection; retain existing primary and secondary text settings.
- [x] Keep one Adhkar add entry point; recurrence/one-time remains an editor choice, not a second creation path.
- [ ] Verify exact-main Kotlin compilation, unit tests, Android test compilation, and lint.
- [ ] Inspect the complete card and small-screen Create/View presentation after verification.
- [ ] Only then increment the build and produce the user-requested APK. No emulator.

## 2026-12-25 — Daily Plan Adhkar reader card

- [x] Reuse the established Adhkar reading card rather than create a parallel design.
- [x] Add group name and member sequence to the header while preserving the existing reader content.
- [x] Show target/completed in that order; tapping the target opens its editor and target changes persist through the V2 rule repository.
- [x] Stop the increment action at the target and show `اكتمل` only after reaching it.
- [x] Apply shadow-free layered 3D edges only to Daily Plan cards.
- [x] Keep Quran, Prayer, and bubble paths unchanged.
- [ ] Run exact-head Kotlin compilation, unit tests, Android test compilation, and lint only. No APK or emulator.

## 2026-12-25 — Status reconciliation (supersedes stale pending labels below)

- [x] Daily Plan Adhkar responsive review: completed; do not reopen phone-width review or group-card review as new work.
- [x] Appointment editor and narrow-screen presentation review: completed in the current work cycle.
- [x] Prior-day progress isolation: implemented in the date-scoped store and closure snapshots; covered by regression tests.
- [x] Exact product-code head verification: run [51761583136](https://github.com/Mohammedazizhedia/Azkar/actions/runs/51761583136) passed on `7c899d9`; compare confirms the 10 later commits through `814b51c` changed only build metadata/workflow and project documentation, not Kotlin product sources.
- [x] Daily Plan V2 remains the only active runtime. Do not reopen or re-merge historical PRs (#26, #78, #89, #139, #228, #249) as work items; they are provenance, not a current backlog.
- [ ] Remaining implementation is limited to the specific unfinished items in the active Adhkar experience redesign. Do not treat completed Daily Plan work or legacy test-retirement as blockers for that scope.
- No APK or emulator is authorized by this status correction.

---

## 2026-12-25 — Daily Adhkar progress and small-screen review

- [x] Preserve explicitly customized per-dhikr targets when opening Daily Plan sessions.
- [x] Separate active session counters from date-scoped cumulative achievement totals.
- [x] Display cumulative totals on linked-group cards after session completion/reset.
- [x] Scope contextual reset to completed member IDs; preserve other members and cumulative totals.
- [x] Add regression coverage for scoped reset and total preservation.
- [x] Allow long group names to wrap to two lines on narrow screens.
- [x] Preserve appointment rule origin when editing; do not infer origin from recurrence type.
- [ ] Run exact-head Kotlin compilation, unit tests, Android test compilation and lint.
- [ ] Finish responsive review of appointment editor and group cards on narrow phone widths.
- [ ] Confirm prior-day progress is isolated and remains readable when switching plan dates.
- No APK or emulator unless explicitly requested.

## 2026-12-25 — Daily Plan quality gate and legacy audit

- [x] Verify Kotlin compilation, unit tests, Android test compilation, and lint on the exact main head (commit `c2178db`).
- [x] Verify Quran offline tafsir package collection and publication.
- [x] Confirm the V1 migration reader still depends on typed legacy payload mapping; preserve this compatibility path.
- [ ] Complete static small-phone responsive review of Create / View / Achievement.
- [ ] Replace or retire tests that depend on the obsolete `DailyPlanStore` and legacy task helpers before removing `DailyPlanDashboardScreen.kt`.
- [ ] Re-run full call-site audit and CI after any legacy-source migration.

## 2026-12-24 — Appointment-management closeout (verification pending)

- [x] Add all/today/other-days/paused filters.
- [x] Preserve recurrence, date range, and saved appointment values when opening the editor.
- [x] Persist recurrence and end-date changes for existing Adhkar appointments.
- [x] Isolate one item's schedule changes from sibling items in routine and scheduled rules.
- [x] Apply the same isolation to linked-group rule edits.
- [x] Add routine and scheduled-rule regression tests.
- [ ] Confirm CI quality workflow for the latest commit.
- [ ] Finish responsive visual review of the complete Create / View / Achievement workspaces before declaring the full UI done.
- [ ] Resume legacy-source migration only after each remaining helper has a verified V2 or test-only replacement.

## 2026-12-24 — Schedule edit isolation

1. [x] Split an edited item from a shared rule when its recurrence or end date changes.
2. [x] Verify sibling items retain their original recurrence and active range in regression coverage.
3. [ ] Run Kotlin compilation, unit tests, Android test compilation, and lint in CI.

## 2026-12-24 — Appointment edit lifecycle

1. [x] Add appointment filters and accurate active-range counts.
2. [x] Hydrate saved recurrence, one-time date, and active-until values in the editor.
3. [x] Persist recurrence and end-date edits through the V2 repository.
4. [x] Preserve unchanged recurrence anchors and intervals.
5. [x] Add regression coverage for recurrence and end-date persistence.
6. [ ] Run Kotlin compilation, unit tests, Android test compilation, and lint in CI.
7. [ ] Complete responsive visual review of the entire Daily Plan workspace.

## 2026-12-24 — Appointment management UI completion

1. [x] Add appointment list filters: all / today / other active days / paused.
2. [x] Hydrate existing recurrence and active-until settings when editing an appointment.
3. [ ] Verify Kotlin compilation, unit tests, Android test compilation, and lint in CI.
4. [ ] Finish responsive and visual review of the complete Daily Plan workspace before closing the UI task.

## 2026-12-24 — Legacy Daily Plan isolation and removal

1. [x] Audit all Kotlin/Java production sources for references to the legacy dashboard support code.
2. [x] Confirm the runtime entry is Daily Plan V2 and the legacy-named file contains no Compose screen.
3. [x] Remove the unreferenced `DailyPlanSchedulePreferencesStore` while preserving its tested data model.
4. [ ] Migrate remaining legacy task/progress/store tests to the V2/domain implementation or dedicated test fixtures.
5. [ ] Re-run the full reference audit, then remove the legacy compatibility source only when production and test references are zero.

## 2026-12-24 — Cross-screen shading: detailed root-cause and release gate

- Issue #250 and docs/architecture/CROSS_SCREEN_SHADING_AUDIT.md now include verified runtime values and screen-level evidence.
- Confirmed causes include shared glass opacity/glow coupling to both gradients and a 0.5dp shadow; icon tiles with 0.5dp minimum shadow; HomeQuickAction with 1dp minimum; Daily Plan axis/selected surfaces at 1dp; optional Home ELEVATED cards at 5dp/6dp; Adhkar alpha gradients that mimic shading despite zero shadow.
- Next implementation sequence: (1) complete repository-wide inventory of shadow/tonal/gradient/overlay call sites, (2) introduce explicit shared surface/depth contract, (3) remove accidental defaults and duplicate nested depth, (4) keep approved 3D through border/edge/surface contrast, (5) add source-level regression checks and visual matrix review.
- This remains a release gate for Adhkar, Daily Plan, Prayer, Home, Settings and shared UI. No per-screen patching, no global flattening, no APK/emulator until explicitly requested.

## 2026-12-24 — Cross-screen shading audit accepted

- **Upcoming release: cross-screen shading root-cause audit and permanent fix** — issue #250. Inventory all shadow/tonal elevation/alpha-gradient/glow layers, trace runtime defaults and settings, separate shadow from tint/glow, remove accidental stacked depth while preserving intentional 3D cards, and verify phone/tablet × portrait/landscape × light/dark. See `docs/architecture/CROSS_SCREEN_SHADING_AUDIT.md`.
- This is an application-wide quality gate spanning Adhkar, Daily Plan, Prayer, Home, Settings, drawers, and shared components. No global flattening or per-screen-only patching.

## 2026-12-24 — Unified Adhkar reorder system (active)

1. [x] Audit independent reader, landing, group-management and member-editor reorder paths.
2. [x] Select validated group-tree persistence as the closest repairable base; document the unified contract.
3. [x] Add shared pure ordering rules and tests for same-scope validation, move semantics, exact membership and hidden-item-safe visible-order merging.
4. [x] Route reader persistence through shared merge policy and recursively resolve nested/composite ownership.
5. [x] Implement one shared Compose drag lifecycle with vertical/horizontal axes, source-row targeting, cancellation and optional edge auto-scroll.
6. [x] Migrate landing collections/subgroups/user groups, group-management siblings, member-editor ordering, reader placements, drawer categories and matrix headers.
7. [x] Route reorder operations through the shared domain policy and existing validated persistence adapters.
8. [x] Remove superseded direct gesture implementations from migrated Adhkar surfaces; preserve all legacy user data and serialized formats.
9. [ ] Run core/Android unit tests, Kotlin compilation, Android test compilation and debug/release lint on the final source head.
10. [ ] Archive any remaining obsolete implementation only after verification and a full call-site audit.
11. [ ] Physical-device acceptance: same-scope moves, nested groups, scrolling, cancel, save and reopen. No APK/emulator until explicitly requested.

**Current status:** unified source migration is complete for identified Adhkar reorder surfaces. Verification and device acceptance remain open.

---

## 2026-12-24 — Unified Adhkar reorder system (active)

1. [x] Inspect independent reader, landing, group-management and member-editor reorder paths.
2. [x] Select validated group-tree persistence as the closest repairable base; document the unified contract.
3. [x] Add shared pure ordering rules and tests for same-scope validation, move semantics, exact membership and hidden-item-safe visible-order merging.
4. [x] Route reader persistence through the shared merge policy and recursively resolve nested/composite ownership.
5. [x] Implement one shared Compose gesture lifecycle with vertical/horizontal axis support, stable target filtering, cancellation and target notification.
6. [x] Migrate landing collections/subgroups/user groups, group-management siblings, member-editor ordering, reader placements, drawer categories and matrix headers to the shared gesture engine.
7. [x] Add edge auto-scroll to the reader, drawer and group-management scroll containers.
8. [x] Route sibling ordering operations through the shared domain move policy; preserve the existing controller persistence adapter and legacy data.
9. [ ] Run core/Android tests, Kotlin compilation, Android test compilation and debug/release lint; resolve all failures before closing.
10. [ ] Archive/remove any remaining superseded paths only after the verification gate and full call-site audit; do not delete legacy data/history.
11. [ ] Physical-device acceptance for drag, drop, scroll, cancellation and persisted order after reopen. No APK/emulator until the user's explicit request.

**Current status:** shared gesture and domain foundations are integrated across the identified Adhkar reorder surfaces. CI and physical-device acceptance remain open.

---

## 2026-12-24 — Unified Adhkar reorder system (active)

1. [x] Inspect the independent reader, landing, group-management and member-editor reorder paths.
2. [x] Select the existing validated group-tree persistence operation as the closest repairable persistence base; document the unified contract.
3. [x] Add shared pure ordering rules and tests for same-scope validation, move semantics, exact membership and hidden-item-safe visible-order merging.
4. [x] Route reader order persistence through the shared merge policy and recursively resolve nested/composite group ownership.
5. [ ] Build one shared Compose drag lifecycle with one coordinate model, stable sibling scopes, target resolution, cancellation and edge auto-scroll.
6. [ ] Migrate landing collection/subgroup/user-group reorder and group-management sibling reorder to the shared drag lifecycle.
7. [ ] Migrate reader placement reorder and group-editor member ordering; persist member order through the same validated contract.
8. [ ] Migrate only the drawer/category reorder surfaces that are semantically part of Adhkar; preserve unrelated drawer behavior.
9. [ ] Archive superseded gesture code after all active call sites are migrated; do not delete legacy data or history.
10. [ ] Run core unit tests, Android compile/test compilation and lint; then close with explicit physical-device drag acceptance. No APK/emulator until the user's explicit request.

**Current status:** shared domain policy and recursive ownership foundation committed; UI gestures remain fragmented and the work is not complete.

---

## 2026-12-24 — Composite Adhkar groups + Daily Plan links (active)

1. [x] Extend the canonical group model/JSON codec/operations with ordered child-group references; retain V2 read compatibility and reject missing references/cycles.
2. [x] Resolve membership recursively in stable order and de-duplicate by canonical Dhikr ID.
3. [x] Add group-management UI to include existing groups without copying or mutating their content.
4. [x] Persist Daily Plan group links as a group ID reference with independent placement, time, recurrence and active date range.
5. [x] Support selecting an existing group in the Daily Plan editor; saving creates only a link, not a copied list of Dhikr items.
6. [x] Replace the old mixed Adhkar presentations with explicit reference-only links to canonical groups; legacy rule/progress records remain stored but are not rendered in the new View.
7. [x] Add coverage for independent schedule links to the same canonical group and shared progress context.
8. [x] Add create-new-group-from-plan flow (custom name + existing group selection); create the canonical composite group first, then persist the plan link, and roll back the new group if link saving fails.
9. [x] Add an Android instrumentation compatibility regression test asserting that adding a canonical group link leaves an existing legacy rule, date-scoped progress ledger and unrelated frozen closure snapshot byte-for-byte unchanged; no old rules or groups are deleted.
10. [ ] Run focused domain/Android tests, Android test compilation, Kotlin compilation and debug/release lint on the latest `main` head. The previous verification run failed at lint; the focus-counter map update was rewritten as explicit statements to remove the suspicious-indentation ambiguity. Close this step only after the fresh verification-only run succeeds. No APK/emulator until the user's explicit review gate.

---

## 2026-12-24 — Daily Plan performance (active)

1. [x] Audit the current View path and identify repeated projection/group/placement lookups.
2. [x] Apply safe pre-indexing on main (commit 97e183deb60ebaf3a286e5282621f8a8ae9e5711).
3. [ ] Refactor the Daily Plan View to lazy, stable-keyed rendering; retain every selected Adhkar group and its hierarchy.
4. [ ] Preserve drag/reorder geometry, progress context, counters, edit/delete actions, and tablet/phone behavior during the list refactor.
5. [ ] Add focused regression coverage for all selected groups, ordering, and progress identity.
6. [ ] Compile and run the relevant tests; request a new APK only at the user's explicit review gate.

## 2026-12-24 — Daily Plan speed + complete Adhkar group display

- [x] Replace repeated Juz/Hizb Ayah-list scans with indexed lookups.
- [x] Replace repeated per-item V11 Dhikr/placement/options searches with remembered indexes.
- [ ] Trace saved user-group membership through authoring, rule storage, date projection and View rendering; identify exactly why some groups are absent.
- [ ] Add regression tests proving all applicable saved Adhkar groups and their members appear in the correct order without merging distinct progress contexts.
- [ ] Reduce full-screen composition cost; evaluate a lazy dashboard list without changing drag/drop, nested scrolling, or progress behavior.
- [ ] Compile and run targeted tests; only then decide whether an APK is needed.
- Status: source optimizations committed on main; missing-group defect and overall responsiveness remain open.

## 2026-12-24 — Adhkar card correction pass 2

- [x] Restore visible card color treatment and elevated styling.
- [x] Increase the actual dhikr reading surface and its inner spacing.
- [x] Put both completion dashes before the completion word; keep the status dot after it and center the group.
- [x] Restore the tasbih progress bar and full-width tasbih action card.
- [x] Restore the personal counter reset control in the footer.
- [x] Keep footer controls on one line: minus, current/target, plus, reset.
- [ ] Build 32 and verify package/version/stable signing certificate.
- [ ] User device acceptance of color, card size, tasbih card and reset placement.
- Build 31 is superseded for this pass; do not use it for acceptance.

---

## 2026-12-24 — Adhkar card layout (user-approved exact arrangement)

- [x] Header is a single horizontal line with three zones: group/sequence/title on the right; completion state, dashes and status dot centered; management/reorder actions on the left.
- [x] Keep the edit control in the upper-left header actions.
- [x] Keep the dhikr body below the header with its full reading space.
- [x] Keep virtue/source/default-count and related metadata in the collapsed details section.
- [x] Footer counter is one horizontal left-aligned row: minus, current/target, plus. Tapping the value still opens target choices.
- [x] Preserve reset through a confirmed action in target options; keep focus-mode counter behavior unchanged.
- [ ] Build 31 and verify package/version/stable signing certificate.
- [ ] User device acceptance of the header alignment, text area, collapsed details and footer.
- Build 30 predates the card-layout changes and is not the acceptance APK.

---

## 2026-12-24 — Device screenshot defect correction

- [x] Review the user's actual Build 29 screenshots and record the visible defects.
- [x] Reduce stacked elevation across the Daily Plan shell, date/navigation surfaces, workspace container, axis cards and selected workspace state.
- [x] Improve contrast for Create-card descriptions and secondary actions.
- [x] Keep aggregate repetition numerator/denominator in left-to-right order inside the RTL reader.
- [x] Reserve the Adhkar reader viewport above the persistent bottom navigation so the bar no longer covers reading cards.
- [ ] Build 30 exact-main APK; verify package, version and stable signing certificate.
- [ ] User device review of Daily Plan and Adhkar reader after installing Build 30; close only after screenshot acceptance.
- Build 29 is successful but predates these corrections; it is not the acceptance candidate. No tests or emulator are included in the APK-only gate.

---

## 2026-12-24 — View workspace fit + accessible touch targets

- [x] Remove horizontal scrolling from View group action chips; allow them to stack within the available width.
- [x] Increase Daily Plan group and adhkar drag touch targets to 48dp without enlarging the visible grip.
- [x] Keep drag calculations anchored to the expanded target center.
- [ ] Build 29 exact-main compile, package/version verification and stable-signature check.
- [ ] Review View and Create on phone portrait/landscape and tablet portrait/landscape in light and dark (8 configurations).
- [ ] Verify no clipping, horizontal overflow, or touch targets below 48dp.
- [ ] Close remaining visual defects from device review before accepting the Emerald Sanctuary V2 implementation.

Build 28 was cancelled during assembly when a newer main push superseded it; it produced no APK and is not counted as a successful or failed compile. Build 27 is the last completed APK gate.

---


## 2026-12-24 — Daily Plan responsive Create + Achievement

- [x] Build 27 exact-main APK compile, package/version check and stable-signature verification.
- [x] Extract reusable Create axis cards for Adhkar, Quran and Prayer.
- [x] Show Create cards in three columns on wide layouts and stacked cards on narrow layouts.
- [x] Add distinct axis progress cards in Achievement without changing aggregation or persistence.
- [x] Centralize Daily Plan card geometry and tune axis accent contrast to 4.5.
- [x] Remove excessive stacked shadows; preserve restrained matte depth.
- [ ] Build 28 exact-main compile and signed APK verification.
- [ ] Review phone portrait/landscape and tablet portrait/landscape in both light and dark themes (8 configurations).
- [ ] Finish View workspace responsive pass and validate no clipped content or touch targets below 48dp.
- [ ] Close remaining visual defects from actual device review before visual acceptance.

Scope: main only; no new route, branch, dependency, schema, migration, package ID, signing key, or Mushaf change. Plan rules, progress stores, closure/archive and V1 fallback remain unchanged.

---


## 2026-12-24 — Emerald Sanctuary visual pass + Daily Plan V2

- [x] Restore the missing Compose background import that caused Build 26 compilation to fail.
- [x] Raise the Daily Plan V2 workspace and give its hero/date/navigation header a layered matte surface.
- [x] Add elevated Create cards for Adhkar, Quran, and Prayer without changing rule-authoring behavior.
- [x] Add depth to View group/item surfaces and the Achievement summary.
- [x] Use light/dark-aware axis accents: emerald / matte gold / calm blue.
- [x] Strengthen the Adhkar reading-card frame and personal-counter surface.
- [ ] Build 27: compile exact main, verify application ID/version/signature, and upload APK.
- [ ] Review actual rendering on phone and tablet in light and dark modes; verify contrast, spacing, clipping, and scroll behavior.
- [ ] Close any visual defects from device review before declaring the Emerald Sanctuary identity complete.

Scope: main only. No new route, branch, storage schema, migration, dependency, or Quran/Mushaf change. Plan rules, progress, completion, closure/archive, and session gateways are unchanged. Source styling is implemented; runtime/device acceptance is not yet claimed.

---


## 2026-12-24 — Content color + Daily Plan V2 visual correction

- [x] Apply theme-derived, contrast-checked color to Arabic dhikr body/title and source/virtue text.
- [x] Differentiate personal completed count, target, progress, and completed state in the adhkar card.
- [x] Add distinct Adhkar/Quran/Prayer accents and tinted Create cards in Daily Plan V2.
- [x] Apply axis color to View group framing, headings, progress controls, reorder affordances, and embedded adhkar cards.
- [x] Frame the Daily Plan date header and date navigation as elevated surfaces.
- [ ] Compile exact main and resolve any Kotlin/Compose issues.
- [ ] Review phone/tablet and light/dark rendering; confirm color contrast and no clipping.
- [ ] Build 26 APK-only after compile, verify package/version/signing identity and artifact.

Scope remains main only. No new branch, route, storage schema, migration, dependency, or Quran/Mushaf change. Daily Plan data/progress/closure behavior is unchanged; this is a presentation pass, not a claim that all responsive acceptance configurations are complete.

---

## 2026-12-23 — Adhkar reader correction batch

- [x] Put personal progress and target on one line; reduce personal-counter spacing and footer height.
- [x] Add a small amount of vertical breathing room to each adhkar card.
- [x] Center the completion label between two short rules on one line.
- [x] Increase the reorder handle hit target and align drag targets with the rendered reader list.
- [x] Preserve resolved ijtihadi placement/rule values when global or category defaults are recalculated.
- [x] Add planner regression tests for ijtihadi target retention.
- [ ] Build 25 APK-only and verify package, version, and stable signing identity.
- [ ] Device acceptance: confirm drag/drop movement and persistence; verify personal target and ijtihadi values remain unchanged after update.

All source changes are being made directly on main; no branch, new feature path, migration, or emulator. Build 24 is complete but predates this correction batch.

---

## 2026-12-23 — Completed-list reset + target retention

- [x] Preserve an existing personal target value even when an older custom-target marker is missing.
- [x] Commit reader/settings target edits durably; keep source defaults separate from personal targets.
- [x] Preserve incomplete-list progress when leaving and re-entering.
- [x] Queue reset only after the whole configured list is complete; reset and reveal it on the next entry.
- [x] Make subgroups follow the parent collection by default; offer a subgroup-only reset scope.
- [x] Add manual reset for one subgroup without changing its targets or historical activity.
- [x] Trigger queued reset when re-entering the same adhkar route from Home.
- [x] Keep a queued parent reset intact when manually resetting one subgroup.
- [x] Keep Daily Plan and Prayer session progress isolated from this global reset cycle.
- [ ] Compile and run focused tests; no build/tests were requested or run in this source-only pass.
- [ ] Validate complete/incomplete behavior and subgroup reset on phone and tablet.

Latest source fixes are on `main`; route re-entry and parent/subgroup pending-reset interactions received an additional source correction. Runtime verification remains pending. No new paths, branches, dependencies, or migrations.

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

- [x] Audit the active `DhikrCard` call site and implementation before changing its presentation.
- [x] Record the behavior contract: personal counter increment/decrement/reset/target edit and source target options; focus-mode counter; favorite; personal note save/delete; personal text/title/virtue/source edit; move-to-trash with undo/restore; completed-item dismissal with undo; completion hide/undo behavior; long-press selection; drag/drop reorder plus existing up/down actions; source/virtue details; source repetition metadata; verification indicator; haptics/sound; and completion progress.
- [x] Extract source repetition facts into reusable `AdhkarSourceMetadata.kt` and wire the existing card to it, keeping source counts/options/review warning separate from personal target/progress.
- [ ] Build the replacement dhikr card around the extracted metadata component and port the audited actions without changing their existing persistence/session callbacks.
- [ ] Switch the active reader to the replacement only after behavior parity is source-reviewed; then retire the old card body.
- [ ] Complete reader list/scroll-anchor restoration and entry/exit regression coverage.
- No build, tests, APK, emulator or device validation was run.

---

## 2026-12-23 — Adhkar landing group coverage follow-up

- [x] Display saved user groups in their persisted hierarchical order on the new landing.
- [x] Open saved user groups through the existing `custom:<groupId>` selection and progress context.
- [x] Expand/collapse canonical subgroups in the landing and open the selected subgroup directly.
- [x] Open all canonical collection entries directly without passing through the legacy level-1 subgroup screen.
- [ ] Replace the legacy `DhikrCard` visual body while preserving all existing actions and counter behavior.
- [ ] Complete the reader's full card/list layout and restore exact scroll anchor/offset on return.

---

## 2026-12-23 — Adhkar replacement UI, first live slice

- [x] Add and wire the new canonical collection landing instead of the old paired root collection rows.
- [x] Preserve collection ordering drag handles, expansion, subgroup opening, open-all action and favorites entry.
- [x] Add a reader progress surface showing collection/session, item completion, repetition progress and focus-mode action.
- [x] Reuse the typed launch/gateway-backed session and existing counter callbacks; do not create a second progress store.
- [ ] Replace the legacy `DhikrCard` presentation with the new reader card while preserving all management, verification, note, favorite, target, completion and reorder actions.
- [ ] Replace the remaining level-1 subgroup presentation and bring saved user groups into the landing with their hierarchy/order.
- [ ] Complete return-state restoration and verify all Home, Daily Plan, Prayer and notification entry/exit paths.
- [ ] Run focused tests/compile and device acceptance only at the approved validation gate; no APK requested in this slice.

**Current boundary:** the canonical landing and reader progress header are live in source. The legacy dhikr card body and subgroup chooser remain; do not call the redesign complete until both are replaced and parity is checked. No build/tests/APK/emulator.

---

## 2026-12-23 — Adhkar UI re-audit and next closed gate

- [x] Recheck `main` after the typed launch/gateway work before creating UI files.
- [x] Confirm no `AdhkarReaderScreen` or `AdhkarLandingScreen` replacement screen exists in the current Android source tree.
- [x] Distinguish prior 3D collection/group cards from the requested full reader redesign: those cards are navigation/picker improvements and still enter the legacy browse route.
- [x] Confirm `DhikrCard` remains the legacy card implementation with existing counter, note, favorite, source/virtue and management behaviors that must be preserved.
- [ ] Implement one actual Adhkar experience: landing/collections → group contents → focused reader, using existing V11 placements and typed launch/gateway contracts.
- [ ] Wire Daily Plan and Prayer first, then Home and bottom navigation; preserve return destination/date/group/task/focus metadata.
- [ ] Remove legacy route only after parity and regression gates are satisfied.

**Current stop point:** audit is complete; no new reader UI or route redirection has been committed in this checkpoint. Next work is implementation of the real screen, not another round of route documentation. No build/tests/APK/emulator.

---

## 2026-12-23 — Four-module product redesign audit checkpoint

- [x] Confirm mainline baseline and Build 21 workflow outcome.
- [x] Map primary Home, bottom-navigation, Daily Plan V2, Prayer Dashboard, and Daily Plan notification entry routes into Adhkar.
- [x] Identify the shared legacy route seam: Home shortcuts, Daily Plan V2 callback/deep link and Prayer Dashboard all feed MainActivity's existing `adhkarBrowseLevel` route.
- [x] Confirm the current bottom navigation omits Daily Plan and currently includes Settings as a fifth destination.
- [x] Confirm the plan's current group action includes an extra “عرض المجموعة” button alongside inline dhikr cards.
- [x] Inventory existing task axes and reusable V11/group/progress/closure foundations.
- [x] Complete external entry-point audit: widget only changes linked counters; outside-app bubble notification only stops/restores overlay; Daily Plan reminder is the confirmed external task deep link.
- [ ] Complete state ownership, recomposition/load hotspot and return/back-stack map before implementation.
- [ ] Start unified navigation contract only after Phase 0 is closed.

**Current decision:** do not edit the legacy Adhkar screen in isolation. First create a single reader launch context and route all entry points through it, then replace the presentation. No APK/build or emulator authorized.

---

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

## 2026-12-23 — Build 20 Kotlin compile follow-up

- [x] Replace cross-module nullable-property smart casts in group completion and V2 card counters with safe context extraction.
- [x] Build 20 APK from current `main`; package/version/signature verified and stable signing key retained. No tests or emulator.
- [ ] Install and check the three page stages on phone and tablet; confirm Adhkar and Daily Plan V2 behavior remains intact.

---

## 2026-12-23 — Mushaf three-stage presentation + mainline Build 20 recovery

- [x] Keep stage 1 as the default Hafs reader with existing settings and near-zero external/page-card spacing.
- [x] Add stage 2: keep the page frame and navigation footer cards, hide the top toolbar, and expand the page viewport.
- [x] Add stage 3: hide toolbar/footer and remove inner/outer card frames and the QVP page frame while preserving the printed page layout.
- [x] Use pinch transitions only at the fitted page; preserve native zoom/reflow while zoomed.
- [x] Repair Daily Plan V2 resolver scope and progress-model import errors from the failed Build 20 compile.
- [x] Exact-main Build 20 APK verification and stable-signature check; no emulator.
- [ ] User acceptance on phone and tablet: verify all three stages, no clipped Quran content, and unchanged adhkar/Daily Plan behavior.

---

## 2026-12-23 — Daily Plan V2 recurring reminder closure

- [x] Audit reminder scheduling and receiver validation against the current V2 projection and group-scoped progress ledger.
- [x] Keep notifications permission-aware and defer/replay reminders when notifications are unavailable.
- [x] Restore alarm windows after reboot, clock/time-zone changes, exact-alarm permission changes, and app replacement.
- [x] Ensure daily rolling-window refresh continues while reminders are enabled, including gaps before weekly/monthly/yearly recurrence dates.
- [x] APK-only Build 20 packaging from the resulting mainline source; no emulator. User physical-device acceptance is the next validation step.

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

## 2026-12-22 — Build 20 gate

- [x] Quran header/footer hierarchy, page-number 3D, and removal of ayah-number 3D.
- [x] Quran text-share syntax and repeatable next-ayah addition from long press.
- [x] One-line selected count and scrollable share customization.
- [x] Centered, content-driven share-card layout and selected-ayah preview.
- [x] All saved Quran rules listed inside Daily Plan Create with show/hide.
- [x] Exact-head quality gate passed on commit `558188e580f78394569a4c30d5e4509cd0ce6cc0`: unit tests, debug/release Kotlin compile, Android test compile, debug/release lint (workflow #51044987805).
- [ ] Emulator instrumentation and Build 20 APK: pending workflow.
- [ ] Physical-device acceptance, especially Daily Plan View → Surah → Mushaf crash: open. Handoff logging exists but does not prove the post-mount crash is fixed.

Build number reserved: 20; version `0.3.0-dev`. Do not close the crash item without a successful reader launch and navigation test.

---

## 2026-12-22 — Quran and Daily Plan acceptance follow-up

- [x] Remove the floating/header Hizb badge and move Juz + Hizb into one non-wrapping footer row.
- [x] Apply the 3D frame treatment to the page number; disable the mistaken 3D ayah medallions.
- [x] Match text-share output to `{verse} [Surah : ayah]`.
- [x] Add repeated next-ayah selection from the long-press action sheet; keep selection-state labels on one line.
- [x] Make share customization controls scrollable and center the full share-card content block while retaining content-driven card height.
- [x] Move the existing Quran surah/wird list into the Daily Plan Create editor with expand/collapse.
- [ ] Reproduce and close the reported crash when opening a Surah from Daily Plan View. Current source has guarded V2 session handoff/logging, but reader runtime/device acceptance is not yet verified.
- [ ] Run exact-head Kotlin tests, Android test compilation, and lint; then perform device acceptance. No APK is built in this checkpoint.

## 2026-12-22 — Post-Build 19 acceptance fixes

- [x] Remove the floating Hizb header badge and keep Juz/Hizb together in one non-wrapping footer row.
- [x] Move the raised 3D treatment from ayah numerals to the footer page number; match footer card framing.
- [x] Make selected-ayah controls single-line and support repeated sequential next-ayah additions.
- [x] Standardize text share to `{exact Quran text} [Surah : Ayah]`.
- [x] Make share customization controls vertically scrollable and show selected-ayah preview above them.
- [x] Make the Quran-items list in Daily Plan creation read all saved Quran rules, including items not projected on the selected date.
- [x] Add a guarded/logged failure path for synchronous Daily Plan → Mushaf session handoff.
- [ ] Exact-head Kotlin/tests/lint verification.
- [ ] Device acceptance: footer alignment, selected-ayah UX, text/image share centering and sizing, all saved surahs visible in Create, and selecting a surah from View without a crash. If the crash persists, capture the exception/logcat before changing unrelated code.

No APK was built. Build 19 is still the last available APK and does not contain this batch.

---

## 2026-12-22 — Build 19 release gate

- [x] Q2 source repairs committed on `main` at `f40d59e23613ef31cd7f9857c08b0b19909ab350`.
- [x] Build 19 APK assembled from the exact main head (Actions run #51033612975).
- [x] Stable signing key, package ID, version/build and APK signature verified.
- [x] APK artifact uploaded (#17536488371); APK SHA-256: `db3ab6f2d8c2ca193bd58c469604986de1df181f229aeae31a6f69764bc112b6`.
- [x] 3D ayah medallion and independent enable/depth settings implemented.
- [x] Share-card content sizing, reference retention, circle removal and consistent preview/direct/ZIP customization implemented.
- [ ] Device acceptance: install and verify visible page, tafsir installation, long-press actions, player swipe/show/hide and playback controls, marker settings, and text/image/multi-card sharing.
- [ ] Close remaining Daily Plan V2 and device-reported defects only after reproducing them on the current Build 19 APK.

Validation boundary: APK build/signature verified; automated tests, emulator and physical-device acceptance were not performed.

---

## 2026-12-22 — Q2 final Mushaf/share pass

- [x] Add a raised 3D ayah-number medallion based on QVP's ayah-mark geometry and live line transforms.
- [x] Add independent 3D marker enable/disable and depth controls in reader appearance settings.
- [x] Make share-card height content-driven with template-specific minimums (not fixed poster height).
- [x] Remove the remaining circular ornament from share images.
- [x] Keep surah/ayah reference in text sharing even when Quran text is not selected.
- [x] Apply the same image customization to preview, direct share and multi-card ZIP export.
- [ ] Complete signed APK build validation from the latest source head.
- [ ] Install and verify on device: tafsir install, long-press actions, swipe/player behavior, 3D marker settings and all share modes.

Validation boundary: source changes are committed; build/device acceptance remains pending.

---

## 2026-12-22 — Q2 Mushaf interactions and share studio

- [x] Trace the tafsir `Failed requirements` validator and remove the incorrect policy-review-date requirement absent from the package LICENSE generator; retain archive digest and source/license/package integrity checks.
- [x] Redesign long-press actions as 3D cards: Share, Listen, Note.
- [x] Listen opens the existing bottom Quran player and starts the selected ayah.
- [x] Observe vertical swipes without consuming QVP touch handling: upward reveals the player, downward hides it; the reading area takes the remaining height.
- [x] Replace the plain Juz/Hizb header text with a compact 3D card, reusing existing 3D settings.
- [x] Bring text/image output choice and content selection into the existing share studio; expose Quran text, translation, tafsir and word meanings.
- [x] Apply Quranic brackets `﴿ ﴾` and parenthesized surah/ayah reference in text and image output.
- [x] Remove the lower share-card ornament and wrap publisher/edition metadata inside the frame; image height remains content-driven.
- [x] Add share-image customization for background presets, font scale, frame thickness and optional top ornament.
- [ ] Implement the requested independent 3D ayah-number effect and its settings control.
- [ ] Compile exact main head and verify on device: tafsir package install, long-press layout, player swipe behavior, share text/image output and all template/content combinations.

Validation boundary: source changes only; no APK, tests, emulator or physical-device validation.

---

## 2026-12-22 — Close Quran authoring duplication and build requested APK

- [x] Keep one Quran authoring experience inside Daily Plan V2 for both routine and one-time entries.
- [x] Confirm source path exposes daily, weekly (weekday selection), monthly (month-day selection), and yearly recurrence; optional time and end date remain available.
- [x] Confirm supported targets: Surah, Juz, Hizb and page range.
- [x] Confirm save routes routine rules to `createRoutineRule` and one-time entries to `addOneTimeRule` in the V2 repository.
- [x] Keep inline searchable Surah picker and IO-bound Quran target resolution fixes.
- [x] Remove the unused duplicate standalone Quran wird editor; retain the V2 Daily Plan editor.
- [x] Confirm Q2 repair branch is already an ancestor of `main`; no isolated Q2 commits are left to merge.
- [ ] Build 19 APK-only workflow must pass assemble, package/version/signature verification and artifact upload.
- [ ] User acceptance on device: create routine and one-time entries, verify recurrence/time display, open the intended Quran location, and return to the same plan date.

Validation boundary: source wiring inspected; device behavior not yet verified. APK build does not run tests or emulator.

---

## 2026-12-22 — Q2 Quran reader recovery (no APK)

- [x] Resolve native QVP long-press for both single-word and multi-word/whole-ayah selections.

- [x] Preserve Q1 Build 19 at `baseline/Q1-build19-9517fa5` (commit `9517fa5b365d3b06b4bd71d64746455387adbff0`; successful workflow #50901171493).
- [x] Isolate Q2 repairs on `fix/Q2-quran-reader-recovery`; do not roll back or overwrite Q1.
- [x] Remove the all-or-nothing page inventory gate: load the selected verified page directly rather than requiring pages 1 and 604.
- [x] Show the Quran media player only after the user chooses Listen from the ayah action menu; add a persisted settings switch.
- [x] Add independent persisted controls for the page card, Quran text card and Surah-name card.
- [x] Make the long-press ayah action list scrollable on shorter screens.
- [ ] Source-level review of the complete Q2 diff and the remaining share/export callbacks.
- [ ] User device acceptance of page rendering, long-press actions, player placement and each independent appearance switch.
- [ ] Build only if separately requested; this repair pass must not trigger an APK build.

Validation boundary: code/documentation changes only; no build, tests, emulator or physical-device validation.

---

## 2026-12-21 — Daily Plan V2 is the only app-facing runtime

- [x] Remove the V1 dashboard composable and navigation entry.
- [x] Remove the V2-to-V1 fallback button and legacy return state.
- [x] Route the home progress summary through V2 projections and V2 date-scoped progress.
- [x] Schedule and validate reminders from V2 projections only; reject legacy reminder intents.
- [x] Read Quran widget progress by V2 projection identity.
- [x] Remove V1-only calendar provider/month source and obsolete closure coordinator.
- [x] Keep legacy data/migration records internally for safe historical recovery; do not delete user data.
- [x] Review and merge PR #228 (`94c05001453b57750c97fd92d7ab8b542ab8061f`).
- [ ] Complete remaining V2 creation/display/progress/calendar issues and user acceptance.
- [ ] Build one APK only after the user confirms the observation list is complete and the fixes are integrated.

Validation boundary: source review only; no automated tests, emulator, APK, or physical-device validation.

---


## 2026-12-21 — Build 18: existing Mushaf settings and page rendering

- [x] Extend the existing Mushaf settings dialog; do not create a replacement screen.
- [x] Connect the existing page identity/ornament editor, difficult-word colors, tafsir selection, download center and recitation picker from the current settings dialog.
- [x] Merge PR #214.
- [x] Correct the reader Row hierarchy so the Madinah image page is a sibling of the text reader and its width weight is measured in RowScope; merge PR #215.
- [x] Preserve VERSION `0.3.0-dev`, BUILD_NUMBER `18`, application ID and stable signing certificate.
- [ ] Build 18 retry #50849938736 must pass APK assemble, package/version/signature verification and artifact upload. The first attempt #50848695285 failed at Kotlin compilation on the RowScope error now corrected by PR #215.
- [ ] Device acceptance: confirm the Madinah page is visible, the settings menu opens, each existing settings route responds, and phone/tablet layouts remain correct.
- [ ] Complete the approved independent customization for surah title/number, ayah marker, index and juz ornaments/colors; the current existing editor is not yet the complete approved design.

---

## 2026-12-21 — Build 17: finish V2 legacy-date round trip

- [x] Merge Build 16 resolver/UI repair: safely unmigrated V1 dates now expose independent V2 Create / View / Achievement.
- [x] Preserve the original V1 plan and its progress; no automatic migration, overwrite or progress merge.
- [x] Build 16 APK-only run #50815544347 passed assemble, package/version/signature verification; artifact #17442459580 is intermediate, not final.
- [x] Find and fix the return path: opening the preserved V1 plan from V2 must return to the same selected V2 date, not the Adhkar shelf.
- [ ] Merge PR #212.
- [ ] Build 17 APK-only workflow must compile and verify package ID, version/build and stable signing fingerprint.
- [ ] User device acceptance: today's V2 plan can be created/viewed; opening the old plan and pressing Back returns to the same date; Mushaf visibly renders.
- [ ] Complete broader V2 visual/functional acceptance in issues #126, #132, #133 and #135; source-level changes do not equal device acceptance.

---

## 2026-12-21 — Build 16 merged: unblock V2 on unmigrated legacy dates

- [x] Confirm V1 migration gate caused the selected legacy date to fall back and hide V2 workspaces.
- [x] Keep corruption, date mismatch, incomplete staged payload and fingerprint failures fail-closed.
- [x] Add `OpenWithLegacyFallback` only for safe, unmigrated/unsupported legacy payloads.
- [x] Expose V2 Create / View / Achievement while retaining an explicit route to the untouched legacy plan.
- [x] Keep legacy and V2 progress stores separate; no implicit conversion, deletion or duplicate progress accounting.
- [x] Merge Build 16 PR #211.
- [x] Build 16 APK-only workflow #50815544347 passed compile, package ID, version/build and stable signing fingerprint.
- [ ] User device acceptance: today's date permits create/view, previous plan remains accessible, and Mushaf visibly renders.
- [ ] Complete broader V2 visual/functional acceptance in issues #126, #132, #133 and #135; source-level changes do not equal device acceptance.

---

## 2026-12-21 — Build 15 merged and built; device acceptance pending

### Implemented on the integration branch
- [x] Preserve Build 14 Mushaf/Daily Plan fixes and subsequent V2 progress-scope correction from latest main.
- [x] Keep one Android system-Back handler inside the Adhkar shelf hierarchy; PR #210 removes the duplicate while preserving subgroup/list and originating plan/prayer session returns.
- [x] Move an existing adhkar between plan periods without moving siblings or losing completed progress.
- [x] Synchronize Daily Plan day navigation with calendar focus/month; show scheduled times in AM/PM.
- [x] Make Quran wird time field fully clickable with a 12-hour AM/PM picker.
- [x] Validate tafsir by streamed byte count + pinned SHA-256 without relying on Content-Length.
- [x] Improve Tajweed expected/actual digest diagnostics without weakening verification.
- [x] Set IBM Plex Sans Arabic as default while retaining Readex Pro and Amiri Quran.
- [x] Add regression coverage for adhkar period movement and progress preservation.

### Release gate
- [x] Merge Build 15 integration PR #209 and remove duplicate handler via PR #210.
- [x] Build 15 APK-only workflow passes compile, package ID, version/build and signing-certificate verification (run #50813271412; artifact #17442938905).
- [ ] User verifies Mushaf opens and Adhkar shelf Back behavior on device.
- [ ] User verifies Daily Plan reader/counters/date/time flows on device.
- [ ] Complete phone/tablet and light/dark visual acceptance; CI cannot establish runtime UI acceptance.

### Remaining product roadmap
- [ ] Close remaining P0/P1 GitHub issues and workstreams without wholesale merging stale branches.
- [ ] Preserve V1 as production authority until V1→V2 migration parity and rollback gates are accepted.

---

## 2026-12-21 — Current repair batch (merged; Build 14 pending)

- [x] Fix all Mushaf entry routes to clear conflicting dashboards/management screens.
- [x] Refresh Madinah page inventory after verified download; optional letter layers do not block page display.
- [x] Make today's verified-migration fallback open the exact date in the legacy plan with clear view/add/edit action; preserve V1 data.
- [x] Resolve adhkar placement IDs for reader display and canonical IDs for counters/progress/undo; preserve selected group order.
- [x] Immersive plan reader hides dashboard chrome and management controls.
- [x] Remove duplicate completion checkbox; counter drives adhkar completion.
- [x] Default missing/invalid repetition count to 1; preserve explicit source options and plan overrides.
- [x] Make compact legacy plan toolbar responsive and expose 24-hour schedule pickers.
- [x] Merge PR #206 on main: `c4743af4e0b1d1f7303d64a0c1f0ad66c236c930`.
- [x] Build 14 APK-only workflow #50810190902: compile, package/version/signature verification, artifact upload all succeeded.
- [ ] Device acceptance: Mushaf page visibly renders; today's plan shows saved items and allows add/edit; selected adhkar appear in the full-screen reader in order with correct counts; tablet/phone layouts do not overlap.

---

## 2026-12-21 — Close Daily Plan V2 and Mushaf regressions (active branch)

- [x] Use the shared ordinary `DhikrCard` for V2 adhkar records, retaining V2 date-scoped counter persistence and separate member-completion state.
- [x] Pass ordinary reader font, spacing, card radius, motion, and verification-color settings into V2.
- [x] Precheck V11 placements already present on the selected date and submit only newly selected placements to additive rule creation.
- [x] Show a clear saved marker for previously added V11 placements and explain when every selected item is already saved.
- [x] Keep ornamental Mushaf frame disabled in both reader render paths and expose Mushaf settings from the reader menu, including hidden-chrome state.
- [x] Restrict portrait orientation to the Mushaf reader; do not lock all app screens.
- [x] Merge PR #191 and follow-up PR #192; current main commit: `c7f1f7cc02a04b6e2990f3685652212b2e862a98`.
- [ ] Build 13 APK-only run `50777926305`: confirm Kotlin compilation, package/version, and the unchanged stable signing certificate; no emulator or test suite.
- [ ] Device acceptance: Mushaf portrait/frame-free/settings reachable; Daily Plan morning/evening groups match ordinary adhkar cards; V11 picker preserves checked saved entries and adds new entries without overwrite.

## 2026-12-21 — Daily Plan V2 adhkar rendering and workspace consistency (active)

- [x] Render each selected adhkar as a full Arabic reader card, not only a title or metadata row.
- [x] Match the ordinary adhkar reader's text normalization, centered layout, 25sp body scale, and line spacing.
- [x] Keep saved adhkar visible when the V11 package lookup is unavailable by rendering the immutable body snapshot stored with the plan item.
- [x] Resolve the saved singular dhikr ID as well as the plural ID list and canonical ID.
- [x] Unify Create / View / Achievement and View / Achievement subselectors with the same segmented Emerald Sanctuary card style.
- [ ] Build and inspect this exact branch; merge only after successful build.
- [ ] Device acceptance: confirm selected adhkar text is visible and complete, and Create / View / Achievement remain visually consistent.

## 2026-12-21 — Daily Plan, Mushaf and Settings recovery (merged; APK build in progress)

- [x] Replace the duplicate missing-count prompts with one numeric input applied only to selected V11 placements lacking a source default.
- [x] Preserve source-defined repetition counts and existing per-item overrides during edits.
- [x] Preserve V11 collection placement in mixed selections: Morning → Morning, Evening → Evening, after-prayer → throughout day, General → chosen period.
- [x] After saving adhkar rules, open the V2 Adhkar View workspace and refresh the selected date projection.
- [x] Restore matte emerald/gold cards around projected V2 plan items.
- [x] Stabilize Settings dialog sizing and force RTL composition.
- [x] Request native QVP page layout/redraw after attachment and provide a visible fallback if native view setup throws.
- [ ] Exact-head Kotlin/Android compilation and source verification.
- [ ] Device acceptance: enter counts, save multi-group plan, confirm all selected items appear in View; check Settings opening/press response and RTL alignment; confirm Mushaf page renders instead of white surface.
- [ ] Complete the full approved Daily Plan V2 visual contract across Create/View/Achievement and phone/tablet light/dark layouts; current card restoration is not the full design acceptance.
- [x] Merge PR #185 to main at `1f6a246884ad7579298cd6a82d1428966ac19ebb`; Build 13 APK-only run `50762691102` is in progress. No tests or emulator run.
- [ ] Device acceptance remains open; do not claim the Mushaf blank-screen issue is closed until the actual page is visible on the user's device.

---

## 2026-12-21 — Daily Plan V2 four-point closure pass

- [x] Add persistence readback verification for V2 rule bundles, date progress and Dhikr repetition events; typed prayer persistence already verifies canonical readback.
- [x] Connect date-scoped Dhikr repetitions to the V2 daily view while keeping member-completion and global/lifetime counters separate.
- [x] Make built-in V2 prayer completion use the typed prayer ledger; keep custom prayer goals/Duha in their typed V2 task-progress path.
- [x] Confirm source lifecycle path: operational date, date navigation/calendar, recurrence projection, immutable closure/archive and Achievement aggregation.
- [x] Keep V1→V2 migration non-destructive: fingerprint, stage, read back and verify each date; fall back to V1 on mismatch.
- [ ] Final V1 retirement/cutover: requires date-by-date real-device parity, closed-history acceptance, rollback-window review and explicit approval. Do not delete or rewrite V1 keys before this gate.
- Validation: no tests/emulator/APK/device validation run by current instruction. Source-only branch; keep PR Draft pending review.

See `docs/daily-plan/V2_FOUR_POINT_CLOSURE_2026-12-21.md`.

---

## 2026-12-21 — Penpot screen implementation pass (PR #179 merged)

- [x] Use the canonical Penpot SVG/token package on main; no older Figma/Penpot variant substitution.
- [x] Apply Emerald Sanctuary semantic light/dark tokens, fresh-install dark default, matte geometric canvas and Penpot card radii.
- [x] Reorder Home to progress-first hierarchy and expose morning/Mushaf quick access before the prayer card.
- [x] Align Daily Plan hero and add a selectable seven-day achievement calendar.
- [x] Align Adhkar Management hub order with V11, group management, membership matrix, count rules and content review.
- [x] Add Settings hero/shortcuts and locally persisted saved accent-color swatches.
- [x] Set Quran portrait as default and add a persisted optional landscape preference; preserve pure-white page and separate approved frame.
- [ ] Implement a full encrypted backup/restore for all app data; current local content revision/rollback is narrower.
- [ ] Verify hosted Penpot workspace import and native component conversion.
- [x] Add prayer row-to-date navigation, Hijri/Gregorian month grid/date jump, and confirmed per-prayer minute correction for manual/calculated schedules.
- [ ] Finish Qibla card comparison against the separate approved prayer spec.
- [ ] Device visual acceptance (phone/tablet, light/dark, portrait/landscape, RTL). Do not run emulator/tests/APK until user authorizes.
- [x] Merge PR #179 at `79b154242158e2a0230ee9f7aecb21cdebfb1e1e` with `[skip ci]`; no tests, emulator or APK were run. Remaining backup/workspace/device-acceptance items remain open.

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

## 2026-12-19 — Penpot and Emerald Compose integration

- [x] Merge PR #165: Penpot-ready SVG screen references, editable component board, canonical tokens and handoff acceptance documentation.
- [x] Correct Mushaf paper token to `#FFFFFF` across shared/light/dark tokens and both SVG sources.
- [x] Merge PR #166: initial Emerald Sanctuary Compose background and matte/opaque defaults; glass remains an explicit preference.
- [x] Exact-head Kotlin/unit tests, Android test compilation, Kotlin compilation and lint passed for both PRs; stable Debug signing verification passed.
- [ ] Import SVG/tokens into the user's Penpot workspace and convert repeated patterns into native components.
- [ ] Apply detailed Penpot typography, spacing, card, divider and control specifications to Quran Reader, Daily Plan, Adhkar Management, Prayer and Settings.
- [ ] Verify light/dark and phone/tablet layouts, saved glass preference behavior and pure-white Mushaf on physical devices.
- [ ] Run full main/release verification after screen-level design work. APK remains deferred until this design gate is closed.


---

## 2026-12-19 — Build 13 closure checkpoint

### Merged to main
- [x] Offline recitation library code and resumable download queue (PR #153).
- [x] Offline tafsir/difficult-word package flow and reader attribution refresh (PR #155).
- [x] V2 daily-plan achievement validation and outer-frame removal (PR #156).
- [x] Canonical Hijri preference storage and legacy migration (PR #158).
- [x] Mushaf pure-white paper defaults and persisted paper settings (PR #160).
- [x] Adhkar bubble motion/sound controls and chain behavior (PR #160).
- [x] V2 roadmap/state checkpoint (PR #154).
- [x] Maven transient retry + serialized emulator/release instrumentation gate in main CI.

### Release gate — Build 13
- [ ] Full Android instrumentation suite on the merged main commit.
- [ ] Debug APK assembly with the existing pinned signing certificate.
- [ ] Verify package ID, version/build number, signing fingerprint and artifact upload.
- [ ] Install/update acceptance on Huawei MatePad and Android phone.
- [ ] Verify offline recitation, tafsir/word meanings, Mushaf paper and bubble settings on-device.

### Separate design follow-up
- [ ] Import and validate PR #159 Penpot SVG/tokens; this design-only branch is not merged and is not part of Build 13.

---

## Quran/settings/Wird integration — merged and CI-verified (2026-12-19)
- [x] Merge PR #146 (commit `47d0f8bc286a40b5376de314004a5f3d9ae3be49`) after exact-head CI success.
- [x] Keep Settings over the current destination; remove the hidden Adhkar layer behind it.
- [x] Migrate legacy global repetition value 33 to 1 exactly once while preserving later user choices.
- [x] Add real Mushaf paper color samples.
- [x] Integrate QVP letter-level Tajweed with 604 QVL layers and the verified QTD1 v0.3.0 scheme.
- [x] Add four Quranpedia offline tafsir archives and publish their verified ZIPs/catalog to `quran-content`; Al-Baghawi, Al-Sa'di and Al-Tabari are complete (6,236 ayahs each), Ibn Kathir Dar al-Kutub has 6,228/6,236 with eight explicitly catalogued gaps.
- [x] Wire WorkManager download, checksum/package validation, atomic private install, lazy per-surah reader lookup and online fallback for uncovered ayahs.
- [x] Add canonical 1–114 Surah picker, clock picker and daily/weekly/monthly/yearly Quran Wird recurrence; project sequential pages for future dates.
- [x] Exact-head PR CI `50478854124` passed: unit tests, Android test compilation, Kotlin Debug/Release compilation, lint Debug/Release and source package checks.
- [ ] Confirm post-merge main CI `50479856958` and produce update-compatible Build 13 APK with the pinned signing certificate.
- [ ] Install each tafsir package in-app and verify offline lookup/fallback on device; visually verify letter-level Tajweed on the actual Mushaf.
- [ ] Build full reciter offline library management: all 114 surahs, reliable pause/resume, deletion, storage accounting and offline playback.
- [ ] Complete the editable, layer-rich Figma handoff; current screenshot/source audit is not an editable Figma import.
- [ ] Physical acceptance on Huawei MatePad and Android phone (portrait/landscape, light/dark, navigation, downloads, audio lifecycle and Daily Plan stability).

---

# Quran focus reader refinement — 2026-12-19
- [x] Make focus reading the only Quran reader mode and the default on entry.
- [x] Move reader tools/settings into a compact upper-right hamburger menu.
- [x] Keep Juz on the right, Surah on the left and page number in a small persistent footer.
- [x] Keep ornamental frame hidden by default; reveal it when pinch-zooming the page.
- [ ] Exact-head Android CI, touch/zoom interaction tests, and tablet/phone visual acceptance.

---

## 2026-12-19 — Daily Plan and Quran reliability follow-up (verification pending)
- [x] Restore manual time entry and add explicit clock-picker actions in Adhkar/Quran plan editors and task editing.
- [x] Add manual date entry normalization and a calendar picker for routine end dates; keep execution time optional.
- [x] Remove the unconditional one-minute V2 projection refresh; poll refreshes only when the operational date changes.
- [x] Align Quranics v5 and QuranEnc Al-Muyassar pinned SHA-256 values with the published package reports.
- [x] Make the complete Quran page area behind the ornamental frame white.
- [x] Stop presenting raw Quranpedia GZIP files as app-installable packages.
- [ ] Exact-head CI, package-download/install verification, and visual/device acceptance on tablet and phone.
- [ ] Add licensed, independently verified offline packages/installers for Al-Sa'di, Al-Tabari, Ibn Kathir and Al-Baghawi.
- [ ] Verify actual whole-page difficult-word highlighting after installing Quranics v5.

---

## Quran multi-ayah sharing — progress
- [x] Share one selected ayah as image with existing templates, including 9:16 Story.
- [x] Select multiple ayahs and compose them into one image with clear surah/ayah boundaries.
- [x] Share selected ayahs as formatted plain text via Android Sharesheet.
- [x] Keep original ayah strings intact and sort selected verses in Quran order before export.
- [ ] Add optional translation/tafsir inclusion for each selected ayah with source attribution.
- [ ] Add typography/background/color/alignment editor and persistent custom presets.
- [ ] Add Save-to-device (SAF) action and verify file permissions/format.
- [ ] Improve long multi-ayah pagination so large selections can export as multiple cards without clipping.
- [ ] Validate WhatsApp/Instagram/other targets on device and run exact-head CI.

## 2026-12-19 — Arabic Quran search and ayah sharing
- [x] Remove tashkeel and Quranic combining marks from search matching only.
- [x] Normalize common Arabic spelling variants and ignore tatweel/punctuation/spacing noise.
- [x] Preserve the exact canonical ayah string in search hits; never normalize display/share text.
- [x] Add regression tests for unvowelled search and common spelling variants.
- [ ] Add search UI filter controls and result highlighting/navigation refinement.
- [ ] Complete multi-ayah image composition and formatted-text sharing/copy.
- [ ] Add optional verified translation/tafsir/source metadata, preview, device save, Android Sharesheet, and WhatsApp/Instagram handoff.
- [ ] Add background/font/color/alignment customization and persistent user presets.
- [ ] Verify no Quran text truncation/reordering/tashkeel loss; run CI and phone/tablet device acceptance.

## 2026-12-19 — Quran audio and reciter linkage
- [x] Test exact ayah timing extraction, basmalah-row handling, and missing-timing rejection.
- [x] Add selectable Arabic reciter/riwayah catalogue and persist selection.
- [x] Connect ayah tap/word listening to chapter audio and seek to the published ayah start time.
- [x] Use the dedicated timing-reads catalogue so the ID used for verse timings is the correct read ID, not a reciter/moshaf catalogue ID.
- [x] Refuse playback if timing for the requested ayah is unavailable; no guessed seek position.
- [x] Add tests for chapter URL formatting and coverage rejection.
- [ ] Verify the live MP3Quran response shape and actual playback on phone/tablet; test fallback/error states and background/lifecycle behavior.
- [ ] Complete Quranpedia meanings ingestion and exact Hafs/QVP word alignment before claiming whole-Mushaf difficult-word highlighting.
- [ ] Run full CI and produce a verified APK only after successful validation.

## 2026-12-19 — Difficult-word page rendering
- [x] Define the stable QVP word identity on each validated meaning record.
- [x] Feed verified difficult-word keys from the active local package into both native Mushaf page render paths.
- [x] Pre-highlight the full current page and honor the existing enable/disable and color preferences.
- [ ] Complete Quranpedia meanings ingestion from the official source and prove each record's word index/offset against the exact Hafs/QVP edition; do not enable guessed matches.
- [ ] Add integration tests with repeated-word verses and validate visible color on phone/tablet before closing the feature.

## 2026-12-19 — Quran meanings and tafsir integration
- [x] Embed official Quranpedia live ayah content inside the reader for word meanings and tafsir.
- [x] Connect Mushaf word tap to its ayah study panel and QVP selected-word highlight when local meaning metadata is absent.
- [x] Map the selected tafsir preference to a Quranpedia book ID and add an in-reader tafsir action.
- [ ] Verify automatic difficult-word classification and whole-page pre-highlighting against exact quran.ws word IDs; tap highlight is not a substitute.
- [ ] Implement checksum-verified offline meaning/tafsir download and installation, or clearly keep online-only behavior.
- [ ] Run exact-head CI, device validation and pinned-key APK build.

## 2026-12-19 — Quran words and tafsir follow-up
- [x] Add visible official source download links for word-meaning data and individually identified tafsir editions.
- [ ] Acquire and audit the exact word-meaning file; verify its schema and per-word alignment against the canonical Hafs text.
- [ ] Implement a signed, checksummed word-meaning package, local installer/store and verified span-to-ayah mapping before enabling highlights.
- [ ] Implement signed tafsir package downloads, installation, update/removal, and ayah/word tafsir rendering. Do not mark external browser downloads as installed.
- [ ] Run exact-head CI and device tests after integration.

## 2026-12-19 — Verification correction
- [x] Fix the missing Compose `size` extension import identified by the previous failed Kotlin compilation.
- [ ] Re-run exact-head Kotlin/tests/lint and verify the signed APK build.

## 2026-12-19 — Quran page paper
- [x] Set Quran.ws page renderer `paperColor` to opaque pure white (`#FFFFFF`) in both view creation and Compose updates.
- [ ] Verify exact-head CI and pinned signing certificate.
- [ ] Build the requested update-compatible APK only after verification passes.
- [ ] Visually validate page background and contrast in light/dark app themes on tablet and phone.

## 2026-12-19 — Visual frame cleanup
- [x] Remove the perimeter frame from the V2 Daily Plan workspace.
- [x] Establish a clearer Daily Plan header and consistent semantic icon identity for Adhkar, Quran and Prayer sections.
- [x] Make zero-width glass borders truly borderless, covering Prayer dashboard surfaces configured with `borderWidth = 0.dp`.
- [ ] Verify latest exact-head CI after the visual changes.
- [ ] Validate Daily Plan and Prayer on Huawei tablet/phone, portrait/landscape, light/dark; inspect screenshots for any remaining parent-level frame.


## 2026-12-18 — Dhikr management center → V2
- [x] Add a unified management hub reachable from Settings and the side curtain.
- [x] Connect daily adhkar management, the V11 content workspace/membership matrix, Hijri occasions, conditional ijtihadi rules, and group/counter settings.
- [x] Upgrade the matrix with parent/subgroup creation and rename, independent membership, move/copy behavior, group ordering and per-group dhikr ordering.
- [x] Persist optional group order in schema v1; retain compatibility with legacy packages and include order-only changes in review fingerprints.
- [x] Snapshot the selected source placement's effective count for copies; preserve existing placement IDs and progress for moves.
- [x] Import and display explicit source timing notes and structured occasion triggers; personal edits stay device-local.
- [ ] Pass exact-head Kotlin/unit tests, Android test compilation, lint and stable signing verification.
- [ ] Merge only after CI passes; then validate all hub routes and matrix interactions on tablet/phone. No APK has been built for this change.


## 2026-12-19 — V2 primary / V1 isolated: closed acceptance batch
- [ ] Isolate V1 routes, state, editors and persistence behind an explicit legacy boundary; V2 owns default launch/navigation and its own repositories. Preserve V1 data/code until migration, parity, rollback and device gates pass.
- [ ] Replace flat Adhkar per-item selection with RTL hierarchical accordions: parent group select-all; expand to subgroup select-all; expand further for individual dhikr selection; preserve selected IDs/count overrides when collapsing, searching or changing filters.
- [ ] Replace typed HH:mm fields in Adhkar and Quran editors with a tappable time control that opens a native-style time picker; save/read back the same canonical `HH:mm` value; support clear/no-time.
- [ ] Reproduce and fix the Quran Surah-index crash with tests for missing/incomplete index, valid 114-surah index, selection, target persistence and reader launch.
- [ ] Finish Daily Plan stability: verify the PR #136 initialization-loop repair plus repeated open/back/date-change/refresh/navigation and interaction on Huawei tablet and Android phone; no flicker, state reset or repeated recomposition-triggered navigation.
- [ ] Split Dhikr management into clearly scoped operations: (A) personal daily-plan visibility/selection and per-user overrides; (B) canonical V11 encyclopedia/membership matrix revisions. For B, implement explicit review → commit/apply → active-package reload → readback; prove that save changes the actual consumer, not only a draft or preview.
- [ ] Add end-to-end tests for group selection, time picker, management save/apply/readback, V2-only navigation and V1 isolation. Exact-head CI and device acceptance required.
- [ ] Only after all gates pass: promote V2 to primary production route and retain V1 as isolated fallback. No V1 deletion, data migration, package/signing/version change or PR merge without the established gates.


## 2026-12-19 — V2 UX stability batch implementation
- [x] Implement nested group/subgroup accordion selection with select-all and per-dhikr overrides in the daily-plan adhkar editor.
- [x] Replace manually typed schedule times with clock pickers in adhkar and Quran editors.
- [x] Add defensive validation and stable item keys to Quran surah navigation; device reproduction/root-cause validation remains open.
- [x] Make matrix save apply the saved revision to the active device package as DRAFT and verify exact readback before reporting success.
- [x] Clarify personal customization versus canonical encyclopedia/matrix management.
- [ ] Pass exact-head CI on PR #139; fix any compile/test/lint failures.
- [ ] Verify daily-plan stability and Quran index selection on physical devices with logs; confirm matrix changes are visible in the daily plan after save/reopen.
- [ ] Complete V1/V2 route and persistence isolation audit; do not delete V1 or merge until all acceptance gates pass.

- [x] Remove the V1 shortcut from the V2 dashboard; preserve the legacy implementation/data without mixing it into the V2 plan screen.
- [x] Use stable source IDs (collection/section/subgroup) for accordion state and selection groups.
- [ ] Verify latest exact-head CI run #50404593604 and fix any failures before merge.

## 2026-12-19 — Daily Plan uses canonical adhkar cards
- Expanded every grouped Daily Plan adhkar membership into an individual card using the same `DhikrCard` renderer used by the morning/evening reader: Arabic text presentation, title, source/virtue details, verification indicator, counter controls, completion state, and progress bar.
- The plan card reuses the app's active accessibility font scale and font family. Catalog-management actions (edit source text, move to trash, favorite, notes, and catalogue reordering) are hidden in the plan context to prevent accidental edits to canonical content; counter increment/decrement/reset remain date-scoped to the Daily Plan ledger.
- Canonical dhikr IDs are de-duplicated across the selected day's groups. The first scheduled group owns the visible card and its placement/count target; underlying saved task memberships are not rewritten by this display projection.
- Added unit coverage for grouped expansion, canonical duplicate suppression, group ownership/order, and preserving non-adhkar tasks.
- Verification pending: exact-head CI, counter/closure instrumentation, and visual acceptance on tablet/phone. This is a display projection only; it does not migrate or delete plan records.

## 2026-12-19 — Management Center rule activation
- [x] Expose the global ijtihadi-count activation state inside the Management Center rule screen so saved rules cannot silently remain inactive.
- [x] Wire activation/deactivation to recalculate every eligible packaged and personal adhkar target and synchronize Daily Plan targets; preserve manual per-dhikr and placement overrides and existing progress.
- [ ] Pass exact-head CI and verify the switch plus resulting targets on tablet/phone; retain PR #139 as Draft until all acceptance gates pass.

## 2026-12-18 — V2 archive detail exact-head gate
- [x] Implemented immutable per-item archive details and axis filters for Adhkar, Quran and Prayer.
- [x] Restored frozen target/progress values, including unread Quran page ranges and typed Prayer metadata/accountability.
- [x] Added archive decoder coverage for Adhkar counts, started/unread Quran ranges, and Prayer goal details/progress.
- [ ] Exact-head Android Verification for the current PR branch head is pending; do not count tests as passed until the latest run completes.
- [ ] Device acceptance remains open. No APK, merge, migration or V2 production cutover.

## 2026-12-18 — Archive detail final verification checkpoint
- [x] Corrected Quran page-range targets in the immutable archive, including unread ranges with zero progress and ranges whose page ledger is present.
- [x] Corrected the archive test fixture to distinguish multiple Quran items in the same closed day.
- [ ] Exact-head Android Verification workflow #3451 for source/test head `ee4a2129fd31df24a0bbcdc0f41d13a35a7cb261` is pending. Do not count tests as passed until it completes.
- The three approved detail slices are implemented in source; device acceptance remains open. No APK, merge, migration or production V2 cutover.

## 2026-12-18 — Closed V2 archive detail implementation
- [x] Implemented read-only archive detail cards for each frozen V2 projection item, with filters for all/Adhkar/Quran/Prayer.
- [x] Archive cards restore frozen title, axis, placement, routine/non-routine origin, target, and date-scoped completion from the snapshot payload; Quran cards include the stored target and visited-page count; Prayer cards include typed goal, associated prayer, Quran passage, notes and saved rakaat/accountability progress.
- [x] Added a focused archive-decoder instrumented test covering Adhkar counts, Quran page ranges/progress, and Prayer goal metadata/progress.
- [x] Verified the live Quran View action resolves the stored SURAH/JUZ/HIZB/PAGES target against the installed offline Quran package and opens the first page of that exact range.
- [ ] Exact-head CI for the archive implementation and tests is pending; no test/build success is claimed until GitHub completes the run.
- [ ] Physical-device acceptance and the full responsive/theme matrix remain open. No APK, merge, migration or V2 production cutover.

## 2026-12-18 — V2 interaction controls and current verification gate
- [x] Extract shared completion and bounded unit-progress controls for Adhkar, generic tasks and Prayer goals.
- [x] Add Compose UI tests for accessible completion toggling, increment/decrement boundaries and clamping out-of-range stored progress.
- [x] Align Android test dependencies with the project Compose BOM.
- [ ] Exact app-code head `079b6a5d8a93a83cef3b1a7bd6df26c2a4155453` is queued in Android Verification workflow #3439; no pass is claimed. Earlier #3424 failed on Kotlin compile errors; repair was applied, and #3425 on the repair-only parent remains in progress.
- [ ] Expand closed V2 archive View beyond its current immutable summary to read-only per-axis/item detail.
- [ ] Device acceptance, full end-to-end flow and 8-way responsive/theme review remain open. No APK, merge, migration or production V2 cutover.

## 2026-12-18 — V2 axis detail and progress interaction slice
- [x] V2 Quran View now displays the selected target (Surah name when the installed index resolves it, Juz, Hizb, or page range) from the persisted typed target or legacy payload.
- [x] V2 Prayer goal View now exposes typed goal category, associated prayer, optional Quran passage and notes alongside rakaat progress.
- [x] Added an explicit empty-state message when the selected View axis has no visible items.
- [x] Extracted reusable task-completion and unit-progress controls; added Compose UI tests for accessible checkbox toggling and bounded increment/decrement behavior.
- [ ] Fresh exact-head CI for the current branch head must pass before this code is considered verified.
- [ ] Full Create → View → progress → Achievement → close/archive runtime acceptance and phone/tablet × portrait/landscape × light/dark checks remain open.
- No APK, merge, migration or V2 production cutover.

## 2026-12-18 — V2 compile repair checkpoint
- [x] Diagnosed exact-head CI #3424 failure: cross-module nullable smart casts of `ProjectedPlanItem.sourceRuleId` in Quran reorder callbacks, plus a call to a file-private editorial-status formatter from another file.
- [x] Replaced unstable property smart casts with a local nullable snapshot and displayed the canonical editorial-status value without crossing the private helper boundary.
- [ ] Await fresh exact-head CI for repair commit `a690c447bf16abe274fd803ea114f2081e8934b8`; no pass is claimed until GitHub reports completion.
- [ ] Compose UI interaction coverage and device acceptance remain open. No APK, merge, migration or V2 production cutover.

## 2026-12-18 — V2 View interaction closure slice
- Connected Adhkar View rows to the canonical V11 content package: display the canonical Arabic title, original body, placement hierarchy, source count wording when available, and editorial verification status.
- Added an explicit expand/collapse action for the full canonical dhikr details; member completion remains date-scoped and refreshes from the V2 progress ledger.
- Remaining acceptance: exact-head CI, interactive device pass across Create → View → progress → Achievement → close/archive, and responsive/light-dark device screenshots. This slice does not close overall V2 acceptance.

## 2026-12-18 — V2 category authoring and visual alignment

- Create now exposes both **Routine** and **Non-routine** actions directly on each category card: Adhkar, Quran and Prayer.
- Each action opens its category editor with the selected mode preselected; users can still change the mode inside the editor.
- Adhkar retains V11 placement/count/source handling; Quran retains surah/juz/hizb/page-range targets; Prayer retains typed prayer-goal fields.
- Category cards now use one consistent stacked hierarchy, equal-width mode actions, readable labels and the existing theme-aware matte surface/accent treatment.
- Code-level alignment is implemented against `docs/daily-plan/V2_VISUAL_DESIGN_APPROVAL.md`. The eight phone/tablet × portrait/landscape × light/dark screenshot checks are still open; do not mark visual acceptance complete until those are inspected.
- Exact-head CI and device acceptance remain pending. V1/main, package/signing/version, data migration and production routing remain untouched; no APK or merge.

## 2026-12-18 — V2 visual implementation slice 2

- [x] Replace the staging headline/copy with product-facing Daily Plan language.
- [x] Organize Create actions into distinct Adhkar, Quran and Prayer cards.
- [x] Add axis filters to the V2 View workspace (All / Adhkar / Quran / Prayer).
- [x] Connect Achievement period selection to the existing V2 aggregation engine (Day / Week / Month / Year) and show range/closed-day context.
- [ ] Replace identifier-only dhikr rows with verified canonical text and complete the per-axis reading interactions.
- [ ] Finish component polish, responsive/theme review and exact-head CI/device acceptance.

---

## 2026-12-18 — V2 visual implementation slice 1

- [x] Apply a centered responsive content shell capped at 1080dp, with adaptive outer spacing, to the standalone V2 destination.
- [x] Upgrade the main V2 workspace surface to a 26dp elevated card with a restrained theme-aware accent border.
- [ ] Complete the approved component system and workspace/axis card hierarchy.
- [ ] Implement separate responsive View workspaces and complete Achievement period controls.
- [ ] Exact-head CI and visual checks remain pending; no test/build success is claimed.

---

## 2026-12-18 — Approved V2 visual design adopted

- [x] User approved the generated Azkar V2 visual concept and authorized its use as the app's visual reference.
- [x] Recorded the implementation contract, responsive acceptance matrix (phone/tablet × portrait/landscape × light/dark), component rules and release boundaries in [V2_VISUAL_DESIGN_APPROVAL.md](docs/daily-plan/V2_VISUAL_DESIGN_APPROVAL.md).
- [ ] Implement the visual system in V2 Compose screens; documentation approval is not implementation completion.
- [ ] Validate all 8 responsive/theme configurations, RTL, overflow, touch targets and state variants.
- [ ] Exact-head CI and Huawei MatePad/Android phone visual acceptance.
- Figma MCP write access is currently rate-limited; no editable Figma screen completion is claimed. The approved visual concept remains the design direction.
- V1, production routing, user data, package identity, signing, VERSION and BUILD_NUMBER remain unchanged. No APK, merge or cutover.

---

## 2026-12-18 — Quran V2 rule management

- [x] Add edit controls for existing Quran items while preserving stable IDs and separate progress.
- [x] Block Quran target changes once page-reading progress exists.
- [x] Add item-scoped deletion with automatic removal of empty rules and preservation of siblings.
- [x] Add reorder controls for multi-item rules and single-item Quran rules.
- [x] Keep all writes behind the existing selected-date closure guard.
- [x] Add Android persistence tests for ordering and deletion behavior.
- [ ] Exact-head CI for the final management batch; parent CI is not sufficient.
- [ ] Huawei MatePad/Android phone visual and interaction acceptance, including closed-day read-only behavior.

---

## 2026-12-18 — V2 scheduled authoring and reminder integration

- [x] Reuse `PlanItem.scheduledAt` for optional HH:mm in Adhkar and Quran editors.
- [x] Mirror Prayer goal `executionTime` into the common item-level schedule field.
- [x] Separate Adhkar plan period (Morning / Evening / Throughout day / Flexible) from V11 source collection.
- [x] Display scheduled time and free period in V2 View; validate time at both shared and Quran repository boundaries.
- [x] Add Android persistence/readback, invalid-time, and V2 reminder-progress tests.
- [x] Integrate V2 projected items with the existing AlarmManager; delivery rechecks open projection, item identity/time, completion and closure. Deferred delivery preserves V2 identity.
- [ ] Fresh exact-head CI on latest code head `ab614845e2ccc4ab4dea8268f7b8fb611dc5fb5a`; no pass claimed yet.
- [ ] Device verification: OEM background restrictions, exact-alarm permission/fallback, reboot/resume, timezone/DST, closed-day suppression and no duplicate delivery.
- [ ] Exact start/end time-window support remains separate from a single scheduled time and broad period.
- [ ] Diagnose continuous V2 text movement and complete Huawei tablet/Android phone acceptance before APK/merge gates.
- V1 reminder path unchanged; no APK, merge or production cutover.

---


## 2026-12-18 — V2 scheduled time and Adhkar period authoring

- [x] Reuse `PlanItem.scheduledAt` for optional 24-hour execution time in Adhkar and Quran editors.
- [x] Reuse Prayer `executionTime` and mirror it into the common item schedule field.
- [x] Separate V11 source collection from Adhkar plan period: Morning / Evening / Throughout day / Flexible.
- [x] Display scheduled time in V2 View; validate at authoring boundaries.
- [x] Add Android persistence/readback and invalid-time test coverage.
- [ ] Exact-head CI for head `44331e08b449985b29fa1b226b1161e2b48b5b4e` (run #50217879333) is pending.
- [ ] Integrate V2 rules/progress/closure with existing local alarm scheduler and receiver; test cancellation, stale/closed tasks, timezone/DST and no duplicate delivery. Do not change V1 behavior.
- [ ] Add explicit start/end time-window support only if still required beyond a single execution time and broad plan period.
- [ ] Diagnose continuous V2 text movement at runtime; complete Huawei tablet and Android phone acceptance before APK/merge gates.
- No APK, merge, V1 mutation or production cutover in this batch.

---


## 2026-12-17 — Routine end-date fields

- [x] Add optional end date to Adhkar routine authoring.
- [x] Add optional end date to Quran routine authoring.
- [x] Validate ISO date and reject end dates earlier than the selected start date.
- [x] Pass end date into V2 persistence; add readback assertion in repository instrumentation test.
- [x] Exact-head CI #3377 passed on `0c5728a72d36738ef7a71a67c44e11439889ed9a`: signing-key verification, Kotlin, unit tests, Android test compilation, lint and Quran source package. APK job skipped intentionally.
- [ ] Add intraday time-window support end-to-end (domain schema, persistence, projection semantics, authoring UI and tests). Current schema has no such field.
- [ ] Diagnose continuous text movement at runtime and complete device acceptance. No APK or merge before release gates.

---

## V2 route follow-up — operational-day boundary

- [x] Preserve the legacy route's operational-day rollover behavior in the standalone V2 destination with a minute-based boundary recheck.
- [ ] Verify this behavior on exact-head CI and on device, including Fajr/Maghrib day boundaries and manual date selection.

---

## 2026-12-17 — V2 standalone destination split (verification pending)

- [x] Create an independent V2 Daily Plan destination with its own date state, projection resolver and refresh lifecycle.
- [x] Route the Home Daily Plan entry and notification entry to V2.
- [x] Remove the embedded V2 preview card and preview toggle from the V1 dashboard.
- [x] Preserve V1 as an explicit fallback entry; V2 Quran reader return restores the V2 workspace.
- [x] Make the standalone workspace vertically scrollable and remove preview-only component naming.
- [ ] Exact-head CI [#50143585020](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50143585020) is pending; do not mark the code verified until it completes.
- [ ] Complete all Adhkar/Quran/Prayer authoring, View and Achievement paths; test persistence readback, closed-date guards, stable interaction and operational-day boundaries.
- [ ] Prayer reminder runtime, V1→V2 migration parity/recovery and Huawei tablet/Android phone acceptance remain release gates.
- No APK, merge or data migration in this batch.

---

## 2026-12-17 — V2 closure exact-head verification passed
- [x] Exact PR-head CI #50076067058 passed on `4ca868e5119d7644d680eb03b060ea20066dace2` (Kotlin, unit tests, Android test compilation, lint, Quran source package and stable Debug certificate checks).
- [x] APK build skipped by workflow policy; no APK generated.
- [ ] Next: shared Create → View → Achievement destination shell and end-to-end V2-only routing. Preserve V1 as production fallback; do not turn the opt-in preview into the production dashboard.
- [ ] Then: axis-specific Create/View flows and persistence readback; prayer reminder state machine; migration parity/recovery; Huawei tablet and Android phone acceptance.
- PR #128 remains Draft/open; no merge or production cutover.

---

## 2026-12-17 — Prayer rule-version compile repair
- [x] Corrected both Kotlin smart-cast errors reported by CI #3275 in `DailyPlanRuleStore` and `DailyPlanPrayerRoutineRepository`.
- [ ] Exact-head CI for the integrated prayer settings/custom-goal UI batch remains required.

---

## 2026-12-17 — Special prayer goal model/editor (verification pending)
- [x] Added typed prayer goal metadata: goal kind, rakaat target, optional associated Fard prayer, optional Surah/ayah passage, execution time and notes.
- [x] Added V2 rule-store serialization/readback coverage while preserving old records without prayer metadata.
- [x] Added gated preview authoring for one-time and recurring goals (Daily/Weekly/Monthly selected days/Yearly).
- [ ] Exact-head CI and device acceptance; verify selected ayah range against the installed Quran corpus before any reader launch.
- [ ] Connect typed prayer progress to View and Achievement; implement reminder state machine separately.

---

## 2026-12-17 — Prayer routine preferences UI (preview; verification pending)
- [x] Added a structured Arabic settings dialog separating item visibility from schedule enablement.
- [x] Added group-level controls for obligatory prayers, Rawatib, adhan response/dua, post-prayer adhkar, Duha, Qiyam and Shaf/Witr; added per-prayer visibility/enablement controls.
- [x] Connected the gated V2 preview to default seeding, preference persistence, dated rule revisions and visibility filtering.
- [ ] Exact-head CI and visual acceptance on Huawei tablet and Android phone.
- [ ] Special prayer goals with typed metadata and both one-time/recurring authoring; then Prayer View and Achievement/history.
- V1 remains authoritative; preview is not production cutover. No APK or merge.

---

## 2026-12-17 — Shared V2 rule authoring foundation (verification pending)
- [x] Added one shared closure-guarded authoring repository for Adhkar, Quran and Prayer, supporting one-time and recurring rules.
- [x] Enforced axis/placement contracts and globally unique rule IDs; rule progress is always reset on creation.
- [x] Added Android tests for Adhkar routine persistence, Prayer one-time persistence, invalid placement, duplicate IDs and closed-date rejection.
- [ ] Exact-head CI; next: V11 Adhkar content selector/editor, Prayer-specific fields, shared Create navigation, then View and Achievement.
- No APK, merge or V2 production cutover.

---

## 2026-12-17 — Canonical Quran Surah picker (implementation added; verification pending)
- [x] The V2 Quran editor now loads Surah Arabic names from the installed, integrity-checked offline Quran package on an IO dispatcher.
- [x] The selector lists all 114 Surahs from the package metadata and stores the selected numeric Surah ID; it does not maintain a second hand-written name list.
- [x] The reader resolver remains authoritative and resolves the numeric ID against the same installed package.
- [ ] Exact-head CI and device UI acceptance; Juz/Hizb selection polish and rule management remain open.
- No APK, merge or V2 production cutover.

---

## 2026-12-16 — Quran target resolver repair (latest code checkpoint)
- [x] V2 Quran authoring supports Routine / Non-routine and Daily / Weekly / Monthly selected-days / Yearly recurrence.
- [x] Page target editor now captures a validated start/end range (1–604).
- [x] V2 reader launch resolves Surah/Juz/Hizb/PAGES from the stable stored target reference against the installed verified Quran corpus; display titles are not used as lookup keys.
- [x] Parent exact-head CI passed on `23d0ba5` ([#49905309399](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49905309399)).
- [ ] Repair exact-head CI is running on `58b2d500fd5996135ecf9cace38edcb8f7194f16` ([#49911348424](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49911348424)).
- [ ] Canonical named selectors and existing-rule edit/delete/reorder remain open; then shared Create shell → Adhkar/Prayer editors → View → Achievement.
- V1 remains production-authoritative; no APK or merge.

---

## Approved Daily Plan V2 — unified Create / View / Achievement (2026-12-16)

**Full product specification:** [docs/daily-plan/V2_DAILY_PLAN_PRODUCT_SPEC.md](docs/daily-plan/V2_DAILY_PLAN_PRODUCT_SPEC.md)

- [ ] Create: Adhkar / Quran / Prayer; inside each axis: Routine / Non-routine.
- [x] Routine recurrence engine + Quran editor controls: Daily, Weekly (selected weekdays repeat every matching weekday continuously), Monthly (multiple selected days; missing dates skipped), Yearly (Feb 29 only in leap years). Domain/store tests and closure-guarded Quran routine persistence are committed; exact-head CI pending.
- [ ] Non-routine: date/time-bound by default; no implicit recurrence.
- [ ] Quran routine examples include Surah Al-Kahf every Friday and other Surahs on every selected weekday; canonical Surah/Juz/Hizb/page-range targets.
- [ ] Adhkar selector backed by canonical V11; preserve text, identity, count, provenance and ordering.
- [ ] Prayer uses the same Routine/Non-routine structure with prayer-specific time/action fields.
- [ ] View: three separate axis display workspaces. Achievement: independent progress and history across all axes.
- [ ] Immutable closed dates, per-date progress, conflict/deduplication checks, closure-guarded V2 writes, and per-date V1 fallback remain mandatory.

**Execution order:** recurrence contract/storage + first Quran recurrence controls are implemented; next close Quran target fidelity (canonical lists, page ranges, verified-corpus resolution, rule management), then shared Create shell and Adhkar/Prayer editors → View workspaces → Achievement/history → exact-head CI and device acceptance. PR #124 remains Draft; no production cutover or merge is implied.

---

## V2 Quran editor — Compose authoring slice (2026-12-16)
- [x] Added Arabic Compose dialog for creating a Quran target (Surah/Juz/Hizb/Pages) with basic numeric range validation.
- [x] Persists a one-time V2 ScheduledPlanRule through the guarded repository; dashboard reloads after save.
- [ ] Full rule management (edit/delete/reorder), recurring scheduling, Android persistence tests and device acceptance remain open.
- [ ] Exact-head CI for the latest UI changes is pending; no APK or V2 cutover.

---

## V2 Quran editor — persistence foundation checkpoint (2026-12-16)
- [x] Added closure-guarded persistence operations for one-time Quran rules and add/update/remove/reorder of Quran items in routine and scheduled rules.
- [x] Mutations use DailyPlanRuleStore and the shared lock with DailyPlanClosureStore; they never touch V1 storage or closed snapshots.
- [ ] Dedicated Compose editor UI, persistence instrumentation tests and reader/device acceptance remain open.
- [ ] Exact-head CI for the new editor code is pending; prior #3206 quality run passed with APK skipped.

---

## V2 Quran editor — core operations checkpoint (2026-12-16)
- [x] Add immutable domain operations for one-time Quran rules and add/update/remove/reorder inside routine and scheduled Quran rules.
- [x] Enforce native Quran target metadata, Quran-only placement, stable IDs, no rule-owned progress and exact reorder permutations.
- [x] Add unit coverage for creation, edit, deletion, reordering and invalid inputs.
- [ ] Build the dedicated V2 editor UI and connect it to DailyPlanRuleStore.
- [ ] Add persistence-level closure guard and readback/integration tests. Closed snapshots remain immutable.
- [ ] Exact-head CI for the new editor commits is pending; prior run #3206 passed the existing Kotlin/tests/Lint/Quran/signing suite, with APK skipped.
- Boundary: This is the V2 editing domain layer, not yet a user-facing editor. The existing V1 add-task dialog remains unchanged.

---

## V2 Quran target editor — next closed slice (2026-12-16)
- [x] Native Quran target contract exists and is serialized by the V2 rule store.
- [x] Legacy Quran target metadata is promoted on load and retained for compatibility.
- [x] V2 preview opens only items with supported, nonblank target metadata; native target takes precedence.
- [x] Source audit confirmed the current `AddDailyPlanTaskDialog` still writes V1 `DailyPlanTask` only. It is not a V2 editor and must not be relabelled as one.
- [ ] Add a dedicated V2 editor flow that persists Quran items directly to the correct V2 rule type (routine, scheduled rule, or date override).
- [ ] Support SURAH/JUZ/HIZB/PAGES with stable references; validate page ranges against the installed verified corpus before reader launch.
- [ ] Add create/edit/reopen/delete/reorder tests and ensure closed dates cannot be modified.
- [ ] Verify exact-head CI and device launch/read/return/reopen before declaring this slice closed.
- **Safety:** do not mirror writes into V1 as a substitute for V2 persistence; do not turn on the V2 production renderer before migration/readback parity. No APK or merge in this slice.

## V2 Quran reader session identity — next implementation slice (2026-12-16)
- [x] Define immutable context carrying date + actual V2 projectionId + source item ID + resolved page range.
- [x] Add core unit tests for identity isolation, Quran-only admission and page-range validation.
- [ ] Exact-head CI for the new context and tests.
- [ ] Carry the real projected item from V2 dashboard launch to the reader; never synthesize projectionId from V1 task ID.
- [ ] Add a separate V2 reader callback writing only to projection-scoped progress; retain V1 callback for V1/fallback dates.
- [ ] Verify reopen/readback, closed-day rejection and device acceptance before any per-date cutover.

## V2 cutover — progress mutation API foundation (2026-12-16)
- [x] Implement exact date-scoped V2 task-completion and Dhikr-member completion/undo writes.
- [x] Serialize writes with closure and preserve Quran page progress.
- [x] Add Android instrumentation regression for idempotence, undo and date isolation.
- [x] Exact-head CI #49843900790 passed on `2100c6f1103d348e21782eac6f85cf8ae0ce9a12` (Kotlin/tests, Android test compilation, Lint, Quran validation, stable Debug signing); APK skipped.
- [ ] Execute instrumentation on device/emulator.
- [ ] Connect dashboard controls and session callbacks to the V2 write API.
- [ ] Complete V2-native edit operations and then enable the verified-date renderer; keep V1 fallback until parity.

---

## Active priority — Daily Plan V2 cutover (user-approved 2026-12-16)

**Tafsir integration/merge is deferred** and is not a dependency for this batch.

1. [ ] Build the V2-native production dashboard renderer and date resolver; show V2 only for verified dates and route `LegacyFallback` dates to the intact V1 screen.
2. [ ] Complete V2-native mutations (create/edit/remove/reorder/target changes) without flattening grouped Dhikr, canonical placement, prayer subtask or Quran target metadata.
3. [ ] Connect Dhikr/Quran session launch, return, partial/full completion and date-scoped progress to V2; preserve existing prayer-accountability repository records. Quran reader callback is still V1-only and needs an explicit `projectionId` context from the V2 launch path.
4. [ ] Run the per-date V1 dry-run/stage/readback migration on device, verify source fingerprints and parity, and keep raw V1 keys untouched for rollback.
5. [ ] Connect calendar/date changes, daily rollover and immutable close-day snapshots to the V2-native path.
6. [ ] Add integration tests for Open/Closed/LegacyFallback, repeated migration, interrupted migration, session return, date switching, grouped completion, Quran page progress and closure.
7. [ ] Exact-head CI, then Huawei MatePad and phone walkthrough. Only then remove the preview label and declare V2 operational.

**Cutover rule:** V2 is the destination and active implementation path; V1 remains a per-date safety fallback until that date passes lossless migration and all required write paths. Never replace an unresolved date with an empty V2 plan. No global preference-key replacement or V1 deletion.

**Tafsir parking:** retain source records and isolated decoder groundwork, but do not acquire, package, merge into the reader, or make tafsir a release gate in this V2 batch.

---

## Closed implementation batch — offline tafsir domain contract (2026-12-16)
- [x] Add platform-neutral tafsir entry and package model, separate from Quran text.
- [x] Validate source references, non-empty commentary, package completeness minimum, and duplicate ayah keys.
- [x] Add focused unit tests for lookup, invalid references, missing entries, blank text and duplicate keys.
- [ ] Verify exact-head Kotlin/tests/Lint in GitHub Actions.
- [ ] Implement authenticated provider sync and a dedicated optional local package store after credentials and redistribution terms are verified.
- [ ] Add signed catalog/download/install UI only after source/license approval and integrity tests.
- [ ] Add verified Tajweed markup parsing and font-backed rendering; do not infer ranges.

**Acceptance gate:** this batch is code groundwork only. No downloadable tafsir edition or offline availability is claimed.

---

## Closed task — repair rosette Kotlin compilation (2026-12-16)
- [x] Inspect exact failed workflow #3112 and isolate the compiler error to QuranOrnamentalFrame.kt:103:56.
- [x] Replace invalid fully qualified rotate call with the imported Compose DrawScope.rotate extension.
- [ ] Run exact-head CI on fix commit and pass Kotlin, tests, Android test compilation, Lint and Quran source validation.
- [ ] Only after CI passes, dispatch Debug APK build for device validation; no Release APK.
- [ ] Then continue licensed offline tafsir and real tajweed data/rendering work.
- **Gate:** no APK, merge, or V2 activation before exact-head verification and device acceptance.

---

## Quran repair checkpoint — 2026-12-15 23:20 Egypt
- [x] Replace temporary geometric frame at runtime with the approved emerald/gold Library artwork as a transparent-center resource.
- [x] Preserve Quran page as a separate content layer and keep overlay opacity/layout controls.
- [ ] Validate sharpness, aspect ratio, text clearance, frame thickness/density/color controls on Huawei MatePad 2023 and phone.
- [ ] Implement licensed tafsir package download, integrity validation, atomic install, and offline reader.
- [ ] Integrate verified tajweed source data and render actual colored rules (not a toggle-only setting).
- [ ] Exact-head CI and device acceptance before candidate Debug APK.
- **CI note:** #3108 was cancelled on stale head `7768840d682059268f15069365d9ca9cc7b1424f`; new frame integration source commit `428dc676214a09eb12513235d7f7cac24a3f9f41` needs its own validation.
- **Guardrails:** PR #124 remains Draft/open; main unchanged; no merge, Release APK, or V2 live switch.

---

## Quran repair batch — frame rendering foundation (2026-12-15 23:15 Egypt)

- Added a dedicated Compose image-overlay layer for the Mushaf frame; the Quran page/content remains a separate layer and the overlay has a transparent center.
- Added a scalable emerald/gold Android vector drawable as a temporary rendering resource and connected opacity, thickness and ornament-density settings to the overlay layout.
- **Not accepted as final visual delivery:** this vector is only a temporary structural placeholder and does not reproduce the exact approved ornate reference artwork from Library. The exact emerald/gold floral asset still must replace it. Style/color selectors are not yet fully wired to distinct artwork variants and must not be marked complete.
- Exact-head PR workflow [#3108](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49648984025) is pending on source commit `7768840d682059268f15069365d9ca9cc7b1424f`. No build/test pass is claimed yet.
- Tafsir package download/offline storage and actual tajweed data/rendering remain open. No merge, Release APK or V2 activation.

## Acceptance repair gate — verification update 2026-12-15 21:02 UTC
- [x] Exact-head CI #3103 passed on `935aa9b0111796649c05e728b8d4079b916eb036`: Kotlin/tests/Android test compilation/Lint/Quran source validation, stable Debug certificate verification, and Debug APK build.
- [x] Debug artifact published as `azkar-debug-apk-3103`.
- [ ] Install and verify Daily Plan load/reload, empty/error states, and return-from-session behavior on the target tablet and phone.
- [ ] Integrate the exact approved emerald/gold frame artwork; current Canvas placeholder remains rejected.
- [ ] Implement a real licensed tafsir/tajweed sync + offline-store path; current UI categories do not yet have downloader/installer support.
- [ ] Re-run exact-head CI and physical-device acceptance after those source changes; only then issue a candidate APK for user acceptance.
- **Guardrail:** PR #124 remains Draft/open; no merge, Release build, or V2 live switch.

---

## Acceptance repair gate — 2026-12-15
- [x] Correct Daily Plan reload-state key so refreshed storage data reaches the rendered task list (`dc50a3799225293f2ed50d3957259cce61ab091f`).
- [ ] Pass exact-head CI #3097 and verify plan load/reload, empty-state, error-state, and returning-from-session flows.
- [ ] Register Azkar with Quran Foundation Developer Console; obtain app credentials without embedding secrets in APK.
- [ ] Implement Quran Foundation Content Sync for `quran_core` + selected Arabic `tafsirs`, with authenticated sync, integrity/version checks, atomic local snapshots, offline reads, and required 7-day refresh when connected.
- [ ] Render verified `text_uthmani_tajweed` rule markup in text mode; evaluate QCF V4 (`code_v2`, Mushaf 19) only if its exact fonts/assets and usage terms are integrated.
- [ ] Keep QuranEnc tafsir API as a secondary candidate until offline redistribution permission/package format is confirmed.
- [ ] Integrate the exact approved Library artwork `Ornate Green and Gold Islamic Manuscript Frame.png` as a transparent-center frame overlay; add matching ayah medallions and preserve thickness/density/opacity/color controls without covering Quran text.
- [ ] Run exact-head CI, installable Debug APK, and visual/functional device acceptance on tablet and phone before merge.
- **Guardrail:** no merge, Release build, or V2 live switch until acceptance gates pass.

---

## Current gate — 2026-12-15
- [ ] Pass CI #3053 for duplicate-import repair.
- [ ] Pass exact-head CI for grouped Dhikr scoring using per-content targets (unequal-target and duplicate-member cases).
- [ ] Verify immutable historical snapshots, current ledger projection, and closed-day precedence.
- [ ] Keep V1 authoritative until migration and source parity gates pass.

---

## Current gate — 2026-12-15
- [ ] Verify duplicate-import repair with exact-head CI.
- [ ] Replace synthetic grouped-Dhikr target with a consistent calculation based on per-content targets and test unequal member targets.
- [ ] Verify historical snapshots, current ledger, and closed-day precedence.
- [ ] Keep V1 authoritative until parity and migration gates pass.

## Current gate — 2026-12-15
- [ ] Repair CI #3051 Kotlin visibility failure in `DailyPlanAchievementRepository.aggregateCurrent`.
- [ ] Pass exact-head CI before closing the live achievement projection slice.
- [ ] Audit grouped Dhikr target calculation (remove placeholder target 1000; use actual per-content targets) before production wiring.
- [ ] Keep V1 dashboard authoritative until source parity and migration gates pass.

## 2026-12-14 — Daily Plan migration coordinator VERIFIED

- [x] Exact-head CI [#49374103802](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49374103802) **SUCCESS** on `522ca16e525ed1a237f4c8dbec8e3738cde69ed7`.
- [x] Migration coordinator stages per-date legacy task definitions and separate task/Quran progress in isolated migration keys.
- [x] Readback verifies staged rule + both progress ledgers and persists VERIFIED journal state; no COMMITTED state or live-read switch.
- [x] Duplicate Quran page IDs rejected before set normalization; regression test included.
- [x] Stable Debug signing-certificate check, Kotlin/unit tests, Android test compilation, Lint and Quran/QVP/Tanzil package validation passed.
- [x] Debug APK job skipped; no APK/Release output.
- [ ] Read-only V2 projection bridge: recurring rules + verified staged date overrides + date-scoped progress.
- [ ] Prove recurring and migrated items do not duplicate; closed dates resolve only immutable snapshots; preserve V1 fallback.
- [ ] Integrate display/calendar after read parity; monthly/yearly achievement aggregation; full day-cycle and device acceptance.
- **Guardrails:** V1 remains authoritative; no live data migration, V2 UI write switch, APK, device acceptance or merge. PR #124 Draft/open; main unchanged.

---

## 2026-12-14 — Daily Plan migration safety checkpoint

- [x] Shared process-wide mutation lock across closure, Quran date progress, Dhikr progress, rule store and migration journal.
- [x] Cross-store concurrency regression: rule mutation waits for closure critical section.
- [x] Durable migration attempt numbering and distinct retry identities after rollback.
- [x] Preserve rolled-back journal records; active attempts reuse; committed attempts remain terminal; corrupt journal data fails closed.
- [x] Exact-head CI [#49246080862](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49246080862) **SUCCESS** on `99f923fa8433a217351b2dfb79106bb2c5da7d38`.
- [x] Debug APK job skipped; no APK/Release output.
- [ ] Migration coordinator: source re-fingerprint, staged writes, readback verification, restart recovery and rollback under the shared lock.
- [ ] Prove V1 bytes unchanged; only then consider reversible V2 live-read bridge.
- [ ] Four Daily Plan workspaces, full UI/accessibility/navigation tests and device acceptance.
- **Guardrails:** V1 authoritative; no live-read switch, migration write, device acceptance or merge. PR #124 remains Draft/open.

## 2026-12-14 — Dhikr/task identity parity verified

- [x] Validate frozen task IDs and canonical Dhikr IDs against the exact archived V1 plan.
- [x] Reject duplicate task IDs and Dhikr counters outside archived group membership.
- [x] Preserve Quran, prayer-accountability and immutable closure parity checks.
- [x] Add regression test proving invalid frozen membership blocks migration without mutating source data.
- [x] Exact-head CI on `82c94c1be814ca8d9b9dcab6c5c0cf377be8e81b`: run [#49235172625](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49235172625) **SUCCESS** at 07:43:46 UTC; Debug keystore and Kotlin/tests/Android test compilation/Lint/Quran validation passed.
- [x] Confirm APK job skipped; no APK/Release generated.
- [ ] Deterministic migration journal, source re-fingerprint, idempotent staging, readback verification, interrupted-run recovery and rollback tests.
- [ ] Keep V1 authoritative; no V2 live switch until all migration gates pass.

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

## 2026-12-13 — Main Settings save-path hardening

- [x] Trace settings global-target callback through plan storage and alarm scheduling.
- [x] Move settings-triggered plan reconciliation and reminder scheduling to serialized background work.
- [x] Contain closed-day/corrupt-plan failures at the Settings callback boundary.
- [x] Add grouped/individual completion and closed-day regression coverage.
- [ ] Exact-head CI for `194bab4dfb150914723bc8390e0c3a5d9da5edc8` — pending.
- [ ] Device reproduction/Logcat validation and confirmation that saving Settings no longer closes the app.
- [ ] Debug-only APK only after CI success and when needed for device validation; no Release output.

# Azkar — Clean Rebuild Roadmap

**Last updated:** 2026-12-11 (Egypt time)  
**Active rebuild branch:** `rebuild/clean-application-2026-12-11`  
**Immutable source baseline:** `main` at `189c471dcf6932bc8c57a896dddc6657093b8651`  
**Rule:** the old implementation is a read-only source/reference until the new project passes all acceptance gates. No deletion or destructive cleanup before final verification.

## Mission and acceptance contract
Reconstruct Azkar as one clean, maintainable application by inventorying the old project, independently reviewing each candidate file/feature twice, migrating only validated work, rebuilding integration deliberately, and proving functional parity before retiring obsolete material. A newer timestamp or larger branch is not evidence of correctness.

## Phase 0 — Governance and baseline
- [x] Confirm the project is Azkar and establish a dedicated clean-rebuild branch from the exact `main` baseline.
- [x] Keep `main` unchanged as the read-only source baseline.
- [x] Record the no-delete-before-acceptance rule and the two-pass migration gate.
- [x] Verify branch head and preserve a reproducible baseline snapshot/tree inventory (463 tree entries / 343 files; baseline tree SHA recorded).
- [ ] Record app identity, version/build, signing, content provenance, and device/test constraints as protected invariants.

## Phase 1 — Repository and workstream inventory
- [x] Capture complete recursive baseline tree inventory (343 files; semantic ownership/dependency classification continues).
- [x] Capture 108 branches and 96 PRs returned by GitHub; classify priority workstreams (detailed review continues).
- [ ] Complete the workstream matrix for all 108 branches / 96 PRs, including CI and device evidence. (PR #122 failed exact-head verification; PR #123 passed; full matrix pending.)
- [ ] Identify duplicate, divergent, superseded, incomplete, and undocumented implementations.
- [x] Produce initial baseline module/architecture map and MainActivity responsibility-region map; [ ] complete call-site/state/dependency graph before code migration.

## Phase 2 — Double revision (per file and feature)
- [ ] Pass A — technical/source review: compare candidate against baseline and competing branches; inspect behavior, API, dependencies, tests, provenance, and change history. (Group/content and importer slices reviewed; full candidate set pending.)
- [ ] Pass B — independent integration review: verify architecture fit, call sites, data compatibility, regression risk, UX requirements, and test coverage. (Group/content domain Pass B completed; remaining candidates pending.)
- [ ] Assign every candidate one explicit disposition: `ACCEPT`, `REWORK`, `REJECT`, or `DEFER`, with evidence and rationale. (Group taxonomy candidates classified; broader PR review pending.)
- [ ] Record file-level decisions in `docs/rebuild/FILE_MIGRATION_LEDGER.md`; no implicit or bulk PR merges.

## Phase 3 — Clean architecture and project skeleton
- [ ] Define module boundaries, domain ownership, data contracts, navigation boundaries, design-system ownership, and platform adapters. (Source/user group ownership and V2 content contract drafted; full architecture remains pending.)
- [ ] Validate the draft V2 JSON Schema with a standards-compliant validator and real V1/V2 golden fixtures. (V1 model/codec/schema/runtime validator now inspected; schema parity and fixtures remain open.)
- [ ] Create only the required skeleton and architecture decision records after inventory.
- [ ] Preserve Android/Kotlin and any separately scoped HarmonyOS/ArkTS deliverables without claiming unsupported platform parity.
- [ ] Protect package identity, signing identity, version/build, offline-first behavior, RTL, accessibility, and user data unless explicitly approved otherwise.

## Phase 4 — Controlled migration and reconstruction
- [ ] Migrate only `ACCEPT` items in small dependency-aware batches.
- [ ] Rework accepted behavior where its old implementation violates the target architecture.
- [ ] Recreate integrations instead of copying monolithic or conflicting entry points blindly.
- [ ] Add/port regression tests with every behavior batch.
- [ ] Update roadmap, tracker, migration ledger, changelog, and project memory after each completed batch.

## Phase 5 — Verification and optimization
- [ ] Compile and test each increment on the exact branch head.
- [ ] Run unit, integration, lint, static-analysis, content-integrity, and architecture checks. (PR #122 exact-head failure localized to missing ExperimentalMaterial3Api opt-in on AppearanceSheet ModalBottomSheet; PR #123 passed; no checks run on rebuild branch.)
- [ ] Compare feature inventory against the source baseline; investigate every missing or changed behavior.
- [ ] Validate RTL, Arabic typography, accessibility, phone/tablet layouts, persistence, offline behavior, and migrations.
- [ ] Build Debug only when authorized and source readiness is established; no Release output without separate approval.
- [ ] Physical-device acceptance on Huawei MatePad 2023 and a supported Android phone remains distinct from CI.

## Phase 6 — Final acceptance and retirement
- [ ] Complete functional parity and data-safety review.
- [ ] Produce final CI/test/device evidence tied to exact commit SHA.
- [ ] Obtain explicit acceptance of the clean rebuild.
- [ ] Archive the old source/reference and migration evidence.
- [ ] Delete obsolete copies only after archive integrity and final acceptance are verified.

## Current execution checkpoint — updated 2026-12-13
- Phase 0 governance and isolated rebuild baseline: established; `main` remains the immutable source baseline.
- Phase 1 inventory: repository tree, branch/PR counts, priority PR comparisons, and initial architecture map recorded; semantic ownership/dependency classification and the complete workstream matrix remain in progress.
- Controlled source migration is active in `:core-domain`; the branch contains migrated domain models, policies, engines and tests, plus the V2 hierarchical user-group management integration.
- Latest exact-head workflow [#2810](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49081892132) passed on `42bc5ec978c7e95c18d426169bd34b7593621cba`, including Kotlin/tests, Android test compilation, lint, Quran source validation, stable Debug signing and manual Debug APK assembly. APK artifact `azkar-debug-apk-2810` is available.
- Physical-device acceptance, Quran end-to-end download/offline verification, prayer UX/device checks, RTL/accessibility review, content import/backup validation, and full feature parity remain open.
- PR #124 remains Draft/open and unmerged. `main` is unchanged. No Release build, destructive archive operation, or device-data migration is claimed.

## Operating rules
1. One canonical active roadmap and one canonical memory index; update in place.
2. Never overwrite the source baseline or destroy old material during comparison.
3. Do not transfer a whole PR/branch without file-level evidence.
4. Preserve source provenance and religious-content review status.
5. Every status change must cite a commit, CI run, test report, or explicit review evidence.
6. Record blockers honestly; do not mark planned work as completed.

---

## V11 — خط أساس الموسوعة المعتمد تقنيًا (2026-12-10)

- [x] تثبيت ملف V11 كمصدر JSON المرجعي الوحيد في التطبيق؛ blob SHA: `2d83b10d6f82bab92ed3ace96bf4e5f6e5d9a3ce`.
- [x] دمج PR #55 في main عبر `b78834b51d60119af6f93d7488744f086f8abed9`؛ CI النهائي #48278133672 ناجح.
- [x] اعتماد baseline الاستيراد: 288 سجلًا / 347 موضعًا / 25 قسمًا / صفر غير مصنف.
- [ ] اختبار استيراد JSON عبر منتقي الملفات (SAF) على Huawei MatePad 2023 وهاتف Android، والتحقق من عدم المساس ببيانات المستخدم.
- [ ] إتمام المراجعة العلمية المستقلة للنصوص والأحاديث والفضائل والتخريج، وتسجيل نتيجة كل مادة ومصدرها. حتى ذلك الحين تظل الحزمة DRAFT دينيًا ولا يجوز وسمها VERIFIED.
- [ ] بعد اختبار الجهاز والمراجعة التحريرية، حدّث حالة القبول دون تغيير بصمة المصدر إلا عبر PR مراجَع واختبارات جديدة.

تفاصيل الدمج والقرارات والاستثناءات في [تقرير تسليم V11](docs/content/V11_PR55_HANDOVER_2026-12-09.md) و[تقرير مراجعة الموسوعة](docs/content/ENCYCLOPEDIA_IMPORT_REVIEW.md).

---

## Verified checkpoint — Quran reader/catalog integration merged (2026-12-10)

- PR [#83](https://github.com/Mohammedazizhedia/Azkar/pull/83) is merged to main (squash commit `0005c08684d4f77bac24add76a95a39022ef26a3`).
- Exact-head CI [#2306](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48423136455) passed Kotlin/tests/lint, catalog signing tests, Quran.ws pinned archive validation and Tanzil package validation. APK job was skipped; no APK or device acceptance.
- The default catalog URL is now in main, but `quran-content` does not exist yet and the URL still returns 404. Signed publication is the next gate; it needs the dedicated Ed25519 secret and manual workflow dispatch.
- After publication, verify catalog + signature, then build Debug APK and test the 604-page download and offline reader on tablet/phone.

---

## Download Center URL integration — 2026-12-10

- Done in Draft PR #83: set the user-provided stable catalog URL as the default, retain editable URL input, and preserve existing saved custom URLs.
- Pending: exact-head CI [#48423058284](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48423058284), PR review/merge, dedicated catalog-signing secret availability, and manual signed publication.
- Current catalog URL returns 404 because `quran-content` is not yet published. No download is available until the signed catalog and signature files exist.

---

## Current Mushaf delivery gate — 2026-12-10

- In progress: consolidated PR [#83](https://github.com/Mohammedazizhedia/Azkar/pull/83) wires installed Quran.ws Madinah pages into the reader and adds the verified `madinah_pages` entry to the signed-catalog publishing workflow.
- Pending: exact-head CI and review; merge only after success.
- After merge: ensure the separate catalog-signing secret matches the Android-pinned Ed25519 key, then manually publish the catalog. Do not expose the private key in chat.
- Final acceptance: paste the published catalog URL in Download Center, download the 604-page package, and verify page rendering/offline reading on tablet and phone.
- No APK, publication, merge, or device acceptance is claimed yet.

---

## Daily Plan Dhikr session navigation — 2026-12-09

Implementation branch `feature/daily-plan-dhikr-session-mainline-2026-12-09` is based on current main. The task route now opens one unified normal Dhikr list for all selected Dhikr members of the chosen date, resolved by canonical V11 IDs and source order. Back returns to the same plan date. JVM regression tests were added; CI pending. Remaining Issue #24 work and phone/tablet acceptance stay open. The older 2026-12-07 branch is divergent and is not merged.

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

## Daily Plan and Hijri calendar — clean-main integration checkpoint (2026-12-09)

- [x] Create a clean integration branch directly from current main `0f7b233469531e9efc3b3b563917e5e1680bb72d`.
- [x] Open Draft review PR [#73](https://github.com/Mohammedazizhedia/Azkar/pull/73); do not merge until latest exact-head CI and review gates pass.
- [x] Transfer the Daily Plan dashboard, closure/archive layer, local Eid-date settings, offline Hijri calendar, domain engines, and their JVM/Android test sources from PR #43 without importing its stale branch ancestry.
- [x] Preserve current-main Quran.ws/QVP, V11, prayer, bubble/curtain, Android workflow, package identity, version/build, and signing files; keep current-main `MainActivity.kt` and its Quran resolver callback.
- [x] Exact-head PR verification passed on `aea40c66567e4472539b5237e69f3184ebdde34c` — Actions run [#2243](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48373303823): 362 JVM tests, Kotlin compilation, Android test-source compilation, Debug/Release lint (0 errors), Quran.ws QVP and Tanzil package checks, and stable Debug signing verification all passed.
- [x] Reviewed CI report artifact: 362 tests, 0 failures, 0 ignored; lint 0 errors and 36 warnings. Android instrumentation sources compiled but were not executed.
- [ ] Validate the actual calendar, plan navigation, and tablet/phone layouts on Huawei MatePad 2023 and an Android phone.
- No APK was built. Source transfer is not UI acceptance or feature completion.

---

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

# Azkar — Product & Engineering Roadmap

Last updated: 2026-12-07  
Repository: https://github.com/Mohammedazizhedia/Azkar

Legend: [x] source implemented (current-HEAD verification pending) · [ ] open / not yet implemented or validated.

## Stage 1 — Project foundation and content lifecycle
- [x] Android Kotlin / Compose application foundation.
- [x] Versioned content schema v1, JSON codec and strict validator.
- [x] Immutable staging, DRAFT → REVIEW, diff fingerprint, approval and rollback.
- [x] Bundled first batch as DRAFT preview (47 canonical / 46 placements).
- [ ] Independent editorial verification and approval of all religious text, virtue, and references.
- [ ] Detailed field-level diff UI and complete editorial audit trail.

## Stage 2 — Brand identity
- [x] Retain all 16 selected theme directions.
- [x] Four legacy palettes are wired into the current UI; the 16 directions remain candidates, not 16 fully implemented theme systems.
- [ ] Complete and validate all 16 Light / Dark / System theme variants across every screen.
- [x] Preliminary 16-theme widget palette mappings exist; visual contrast and launcher validation remain open.
- [ ] Final visual design approval, Arabic typography and diacritics review.
- [ ] Contrast audit for every palette and component.
- [ ] Obtain and integrate the user's exact bilingual Arabic/English launcher icon asset.

## Stage 3 — Screens and interaction design
- [x] Initial screen design and wireframe specifications.
- [x] Initial Home, collection filters, statistics dialog, settings dialog, content management, and Widget Studio source foundations (not accepted as finished UI).
- [ ] Final visual mockups and user review.
- [x] Daily-plan tasks display the linked dhikr text instead of numbered source titles; existing schedule/reminder/progress controls remain intact (device validation pending).
- [x] Configurable direct opening for categories without subgroups; categories with subgroups retain nested navigation and the show-all action.
- [x] Shared Quran-aware dhikr card template: curly-braced ayah text, centered basmala, and surah/ayah reference footer; source/virtue details remain expandable.
- [x] Custom-group create/edit validation rejects duplicate names and preserves stable group identity/order.
- [ ] Full responsive phone/tablet validation, RTL/LTR, font scaling, screen readers, and touch-target audit.

## Stage 4 — Architecture, settings, accessibility
- [x] Typed settings model and backward-compatible SharedPreferences adapter.
- [x] Opt-in ijtihadi count mode (off by default), separate per-section/per-subgroup ijtihadi overrides, and progress-preserving mode switching.
- [x] Editorial status markers with three selectable display styles and a global disable switch.
- [ ] Fully usable appearance settings UI: all 16 palettes, Light/Dark/System, typography, density, and per-screen preview. Typed model exists; current UI does not expose complete customization.
- [x] Font scaling, reduce motion, counter haptics, Focus Mode keep-screen-on.
- [ ] Durable database selection/migration and repository/state extraction from MainActivity.
- [ ] Sound settings and full accessibility implementation/audit.
- [ ] Automated migration and process-death tests for all user stores.

## Stage 5 — Adhkar, counters, groups, and content exchange
- [x] Counter progress persistence and target changes that preserve progress.
- [x] Selectable repetition alternatives and completion behavior with Undo.
- [x] Focus Mode active-session recovery and completed-session history.
- [x] Favorites and private per-dhikr notes.
- [x] Custom user groups stored separately from canonical content.
- [x] Multi-select individual adhkar and multiple built-in/custom groups.
- [x] Share selected content via Android Sharesheet.
- [x] Export selected adhkar as TXT, Markdown, JSON, CSV, and HTML.
- [x] CSV import to DRAFT packages and JSON import.
- [x] Dynamic category/section discovery without a fixed section-count ceiling; JSON importer test source covers 100 additional sections.
- [x] Thirty-day trash with restore and Undo; expired entries remain hidden.
- [x] Multi-sheet XLSX import source: Arabic title/header rows, default and ijtihadi count columns, status/source notes, subgroup headings, consolidated membership matrix, exact-text deduplication, and dynamic section columns.
- [ ] Import the user's V10 workbook on-device, confirm the consolidated 322-placement / 264-source-material index against the generated DRAFT, and complete editorial review before approval.
- [ ] Import/export round-trip and large-file/device tests.
- [x] V10_2 membership matrix source implementation: searchable rows, group columns, editable checkmarks, and immutable DRAFT revision persistence (build/device validation pending).
- [ ] Complete custom-group management, rename/reorder, and per-item reorder workflow.
- [ ] Tap-card selection mode, explicit Select all / Clear all for the current filtered list, and selection UX without relying on a small checkbox.
- [ ] Complete content library search, tags, filters, and editorial source drill-down.

## Stage 6 — Analytics and daily planning
- [x] Counter activity event log.
- [x] Daily, rolling 7-day, rolling 30-day totals and current streak.
- [x] Session history and duration summaries.
- [x] Today/Tomorrow plan task selection with multi-group selection, stable-ID duplicate prevention, date-keyed history, and local-midnight rollover source (tests/device validation pending).
- [ ] Reusable plan templates, advanced goals, and full reminder/analytics coverage.
- [ ] Full-screen analytics dashboard with planned-vs-completed percentages, per-task progress, weekly/monthly charts, plan history, and tomorrow-plan creation/copy/edit.
- [ ] Month/year reports, heatmaps, goal-vs-completion, timezone/DST edge tests.
- [ ] Smart Counter Recovery from validated activity snapshots.

## Stage 7 — Widgets and Widget Studio
- [x] Independent per-AppWidget-ID configuration.
- [x] Compact, standard, and expanded layout density options.
- [x] Arabic weekday, clock, Gregorian date, Umm al-Qura Hijri date and adjustment.
- [x] Prayer timetable, next prayer, countdown, and selected independent text.
- [x] Independent text editor with exact body preservation, source/reference, pinning, and reorder.
- [x] Manual prayer timetable settings and offline calculated prayer schedule options.
- [x] App-linked counter widget element with canonical counter repository +/− actions.
- [x] Sixteen preliminary widget theme mappings.
- [x] Best-effort WorkManager refresh request.
- [ ] Minute-level countdown freshness (subject to Android scheduling constraints; do not promise exact ticks).
- [ ] Confirm launcher widget discovery/add flow on a physical tablet; user currently reports no widget visible.
- [ ] Launcher resize, responsive layout, battery restrictions, process recreation, and multi-instance device validation.
- [ ] Save/import/export widget presets and templates.
- [ ] Universal widget actions and richer tap targets/actions.

## Stage 8 — Prayer and spiritual utilities
- [x] Offline solar calculation engine for Egyptian, Umm al-Qura, MWL, North America, and Karachi methods.
- [x] Per-prayer minute corrections (-30 to +30) persisted and exposed in Widget Studio for Fajr, Dhuhr, Asr, Maghrib, and Isha.
- [x] Standard/Hanafi Asr and high-latitude twilight rules.
- [x] Manual coordinate entry and timezone support; no location permission requested.
- [ ] Cross-check calculation results against trusted local timetables for multiple seasons/cities.
- [ ] Optional opt-in automatic device location provider and verified city database; current prayer dashboard requires manual coordinates.
- [x] Offline Qibla bearing calculation and widget display from manually entered coordinates.\n- [ ] Magnetic compass sensor/calibration, Adhan notifications, DST edge tests, and offline schedule cache.
- [ ] Hijri date source/region disclosure and calendar view.

## Stage 9 — Quran and recitation
- [x] Quran/Hafs and optional tafsir package provenance models, metadata validation, exact-text/search-only separation, and SHA-256 integrity verifier.
- [ ] Licensed offline Hafs Quran data package and page-faithful assets with checksum, source notice, and independent text validation.
- [ ] Search, bookmarks, reading progress, and khatma.
- [x] Tafsir edition package metadata contract for Ibn Kathir, al-Tabari, al-Sa'di, and optional al-Muyassar.
- [ ] Verify exact edition/publisher/redistribution license and integrate optional downloadable tafsir packages.
- [ ] Offline recitation with licensed audio and download controls.
- [ ] Exact text integrity and editorial verification pipeline.

## Stage 10 — Backup, sync, and security
- [ ] Encrypted backup/restore with user-controlled recovery key.
- [ ] WebDAV / Nextcloud and local-network QR/NSD sync.
- [ ] Optional user-owned relay and conflict-safe synchronization.
- [ ] Android Keystore integration and threat model.
- [ ] Encrypt sensitive notes and backups; assess database encryption.
- [ ] Security/privacy documentation and permission minimization.

## Stage 11 — Professional features and differentiation
- [x] Basic local time-aware adhkar suggestions using unfinished progress and favorites, without network access.\n- [ ] Advanced Azkar Intelligence with user-controlled routines, explainable recommendations, and privacy settings.
- [ ] Smart Counter Recovery and conflict detection.
- [ ] Universal Widget Actions.
- [x] Basic Content Integrity Report for technical metadata, missing fields, and duplicate-body indicators.\n- [ ] Full source/revision/provenance drill-down and editorial verification workflow.
- [ ] Local Design Presets Marketplace / importable presets.
- [ ] Device Compatibility Engine and widget layout diagnostics.
- [ ] Ramadan mode, child mode, encrypted dua journal, profiles, shortcuts, wearables where supported.

## Stage 12 — Quality, compatibility, and security validation
- [x] Unit tests authored for core models, content validation, export, CSV import, analytics, prayer calculation, and widget config.
- [x] Instrumentation tests authored for preference repositories, groups, trash, widget settings, and persistence.
- [x] Execute JVM unit tests and Android lint on commit `791bb47127cb8e915cfe5850e0f847c36843083a`: 104 tests passed, lint 0 errors / 10 warnings.
- [ ] Resolve Android instrumentation failure on emulator (run #661 attempt 2 also failed); JVM unit tests passed and Debug/signed Release packaging plus signature verification succeeded, but this is not a fully passing CI run.
- [ ] Execute instrumentation tests on the user's tablet.
- [ ] Accessibility, performance, migration, security, dependency review, SAST, SBOM, and MobSF.
- [ ] Verify Mode A contains no Google SDK/services.
- [ ] Native HarmonyOS application/widget implementation and validation.

## Stage 13 — Build, release, and delivery
- [x] Guarded GitHub Actions workflow and release signing configuration.
- [x] Workflow now includes unit tests and Android lint before packaging.
- [ ] Current-HEAD Debug and signed Release builds pass.
- [ ] Verify APK signatures, SHA-256 checksums, version metadata, and artifact contents.
- [ ] Install/update over the user's existing signed app without uninstalling.
- [ ] Arabic/English README, privacy policy, permissions, release notes, and support docs.
- [ ] Final user acceptance: **اعتمد**.

## Current validation state
All [x] entries above mean source implementation exists; they do not imply successful compilation, tests, or on-device behavior on the latest commit. The user reported on 2026-12-05 that the current UI is not acceptable: home reading area is crowded out, group management/selection is incomplete, settings are inadequate, analytics lacks daily plans/dashboard, automatic prayer location is absent, widgets are not visible on their tablet, the launcher icon is still old, and the app freezes/exits. These are release-blocking acceptance gaps. See docs/USER_ACCEPTANCE_REWORK_2026-12-05.md. The latest development changes still require current-HEAD CI and device verification. The first religious content batch remains DRAFT and unverified.



## Additional implementation checkpoint — 2026-12-04
- [x] Multi-format sharing as well as export through Android Sharesheet (TXT, Markdown, JSON DRAFT package, CSV, HTML).
- [x] Basic Content Integrity Report for technical metadata/duplicate checks; richer source/revision drill-down remains open.
- [x] Offline Qibla bearing calculation and dashboard widget display from manually entered coordinates.
- [ ] Compass sensor calibration/rotation and Qibla verification on physical devices.



- [x] Direct first-worksheet XLSX import with bounded ZIP/XML parsing, path checks, macro rejection, and formula-cell rejection. (Current source implementation; automated and real Excel compatibility tests still required.)


## Validation and security checkpoint — 2026-12-04
- XLSX importer source now rejects duplicate ZIP names, unsafe archive paths, macro-enabled content types, external worksheet relationships, and traversal in worksheet relationship targets; regression test cases were added.
- Latest run `47426942683` compiled production Kotlin and packaged Debug but failed in Android instrumentation before any test ran (0 tests; instrumentation process crashed). This is not a passing instrumentation run.
- CI retry configuration now uses Android API 34, explicit emulator memory/no-snapshot options, and failure logcat artifact capture. Current-HEAD unit tests, instrumentation, lint, signed Release packaging, APK signature checks, and device update-installation remain required.


## Quran UX reference checkpoint — 2026-12-04
- [x] User selected Madarsoft Quran (`com.madarsoft.quran`) as the primary Mushaf-reading UX benchmark.
- [ ] Deliver equivalent-quality page-based Mushaf reading, navigation, reading position, bookmarks/khatma, recitation/tafsir access, and reader controls within Azkar's own visual identity.
- [ ] Integrate official licensed Madinah page/font assets and a verified offline Quran package; implement page-faithful rendering and page-turn interaction.
- [ ] Integrate provenance-verified Tajweed/difficult-word metadata, tafsir editions, translations, and offline recitation packages.
- [ ] Generate an installable test APK for tablet feedback; keep emulator instrumentation status explicit and do not label a candidate build as a validated release.

## UX/UI implementation checkpoint — 2026-12-05
- Adhkar progressive navigation and swipe-expand group cards: `a284929` (source branch `main`).
- Prayer dashboard secondary sections collapse and expand by tap/swipe: `66df05a`.
- Settings tabs support horizontal swipe navigation: `1dd9758`.
- Current-HEAD CI is still required; phone/tablet acceptance and full Issue #2 completion remain open.
- Navigation polish commit `577db3a` fixes the root title when returning from favorites; latest current-HEAD CI run #1080 is still running.


## Settings Studio typography increment — 2026-12-05
- Font scaling now supports 80–200% with six quick presets and a live Arabic preview; General settings now links directly to Appearance Studio.
- Source commits: c855185, 3a44ad3. This is an initial slice only; full settings IA, collapsible sections, and device acceptance remain open.


## Settings Studio layout increment — 2026-12-05
- Appearance Studio now uses four expandable groups: theme/colors, glass surfaces, typography/reading, and accessibility/custom colors. Theme and typography are initially expanded to expose the most-used controls.
- Commit 21c46ece; current-head build #1100 is queued. Full device acceptance remains open.


## RTL + settings icons — 2026-12-05
- Root Compose direction explicitly set to RTL; settings section headings and key controls now include meaningful icons.
- Corrected stale unit-test bounds to match 80–200% font scale. Current-head CI run #1101 pending; no new APK distributed yet.


- Commit `bfabf133` extends meaningful icons to all remaining Appearance Studio controls. Latest-head CI pending.


- Settings Studio typography increment: Quran text now has an independent persisted 80–200% size control and six presets, separate from adhkar and general UI scaling (`aa4e700`–`2fdb9ff`). Latest-head CI #1122 pending; tablet acceptance remains open.


### Settings Studio — Quran typography preview refinement (2026-12-05)
- The Quran preview inside Appearance Studio now uses the bundled offline Amiri Quran font (`AzkarFonts.amiriQuran`) instead of the platform default, and its preview line height is tuned for Quranic glyphs.
- This is a preview-only refinement; the persisted Quran size control remains independent from adhkar size. No religious source text or content data was changed.
- Commit: `234dab02c6d1cad453aac41cf99625335f4b0760`.
- GitHub Actions run: `47563605361` (queued at checkpoint; not yet validated). Do not mark Settings Studio complete until build, tests, and tablet acceptance pass.


## 2026-12-06 — Consolidated requirements and current UX follow-up
- Canonical cross-conversation requirements and implementation/validation matrix: docs/MASTER_REQUIREMENTS.md.
- Latest user instruction: no builds. Source edits and GitHub documentation only until explicitly requested.
- Latest UX source changes: system-bar insets; temporarily hidden completed adhkar restore on system Back and bottom Home while preserving counts/Undo; home opacity binding; full-row daily-plan navigation; target-aware completion percentage; local-midnight plan-date refresh. Physical acceptance remains pending.
- Preserve daily/weekly/monthly/yearly achievement history and counter event records. No analytics reset or destructive plan migration.
- App version remains 0.3.0-dev; app build number remains 7. Do not increment until an installable build is explicitly requested.
- Actions run #1295 (ID 47643755919) had already started before the no-build instruction; do not trigger another build or distribute an artifact based only on that run.


## Daily Plan selection expansion — recorded 2026-12-06
- [ ] Add whole-group selection to both Today and Tomorrow plans.
- [ ] Add expandable per-dhikr checkboxes, with the ability to deselect individual items after selecting a group.
- [ ] Persist task identity by stable dhikrId, independent of group/list order and display name.
- [ ] Prevent duplicates per plan date; preserve progress, reminders, completion, and analytics history.
- [ ] Add unit/UI tests for group selection, partial selection, reorder/rename stability, and Today/Tomorrow isolation.
- [ ] Validate RTL and touch targets on phone and tablet.
- Specification: docs/DAILY_PLAN_SELECTION_SPEC.md. This is a requirement backlog item, not an implementation claim.


## Daily Plan selection expansion — implementation update 2026-12-06
- [x] Add whole-group selection to Today and Tomorrow using the selected-date plan dialog.
- [x] Add expandable main groups and subgroups with independent dhikr checkboxes and mixed selection/exclusion.
- [x] Persist selected task identity through stable dhikrId, not list position/index.
- [x] Prevent duplicate dhikr tasks per plan date while preserving non-dhikr tasks.
- [x] Add JVM unit cases for duplicate protection, stable identity, and Quran task retention (authored; not run).
- [ ] Run unit tests and compile after the user authorizes a build.
- [ ] Validate RTL, touch targets, and actual Today/Tomorrow behavior on phone and tablet.
- [ ] Verify task launch, reminders, and persisted plans on device.
- Specification: docs/DAILY_PLAN_SELECTION_SPEC.md. Source implementation is present; runtime validation remains pending.

## Daily Plan group management — implementation update 2026-12-06
- [x] Rename an adhkar group within the selected date's plan; update its member task labels without changing task IDs or dhikrId identity.
- [x] Move an entire group up/down in the plan while retaining the group's internal dhikr order.
- [x] Preserve scheduled times, reminder lead times, completion flags, stable dhikr links, and non-dhikr task records during group operations.
- [x] Add JVM tests for group rename preservation, group reordering, internal order, and move-boundary behavior (authored; not run).
- [ ] Run compile/tests only after explicit build authorization; validate the interactions on phone and tablet.
- Source implementation is present. Runtime and device validation remain pending; no build was triggered.

## Daily Plan individual task controls — implementation update 2026-12-06
- [x] Edit a task's plan display title, scheduled time, and reminder lead (0–60 minutes).
- [x] Reschedule upcoming alarms after a task edit is saved.
- [x] Move a dhikr task up/down within its own group while retaining its stable task ID and dhikrId.
- [x] Preserve canonical dhikr content, target count, counter progress, completion state, and group membership during plan-task edits.
- [x] Add JVM tests for edit preservation/validation and within-group movement (authored; not run).
- [ ] Compile/run tests after explicit build authorization; verify UI touch targets, persistence, and alarm behavior on phone/tablet.

## Home Studio — full dashboard personalization (2026-12-06)
- [x] Audit existing appearance model/provider and Home component wiring before adding preferences.
- [x] Implement safe, versioned Home-only overrides for background, colors/theme, typography, icon families/size, and card styles.
- [x] Add live preview with Apply/Cancel/Reset and per-card inheritance/override.
- [x] Add JVM test cases for validation and defaults (authored; execution and cancel/apply integration tests remain pending).
- [ ] Review RTL/LTR, phone/tablet layouts, contrast, image fallback, large fonts, and touch targets.
- Detailed acceptance checklist: `docs/HOME_STUDIO_SPEC.md`.
- Keep current compact HYBRID composition; no build or CI until the user explicitly authorizes it.

## Home Studio — implementation slice 1 (2026-12-06)
- [x] Add Home-only appearance model and safe versioned persistence without changing global preferences.
- [x] Add independent background/surface/accent HEX controls.
- [x] Add solid/glass/outlined/elevated card styles, opacity, and corner radius.
- [x] Add three semantic icon treatments and independent icon scale.
- [x] Add follow-global typography or Home-only font family/scale.
- [x] Wire Home settings to major Home dashboard cards and add a preview tile/reset action.
- [x] Add unit tests for defaults and validation (authored; not run).
- [x] Add private photo/image library, crop/focal point, and overlay controls.
- [x] Add separate icon artwork families with selected-state preview.
- [x] Add per-card overrides, padding/density/spacing, and Home-only theme mode/palette.
- [x] Add transactional preview/apply/cancel and contrast guard for custom colors.
- [ ] Review all Home surfaces, RTL/LTR, phone/tablet, large text, accessibility and persistence on device.
- No build or CI run; current version/build remains 0.3.0-dev / 7.

### Home Studio implementation follow-up
- [x] Preserve existing AppSettings positional constructor compatibility by appending the Home settings property.
- [x] Add a contrast-aware foreground safeguard for Home text and accent roles on custom surfaces.
- [ ] Validate real-world contrast and visual output on phone/tablet; source-level adjustment is not device acceptance.


## Home Studio — continuation 2026-12-06
- [x] Persist Home-only card padding, section spacing, and density presets.
- [x] Wire layout controls to the Home dashboard's major cards and quick-action cards.
- [x] Add test cases for defaults and validation bounds (execution pending).
- [ ] Device image background, crop/overlay, and safe fallback.
- [ ] True separate icon artwork catalogs and full Home icon mapping.
- [ ] Per-card overrides, Home-only theme palette/mode, transactional Apply/Cancel.
- [ ] Full Home typography controls, contrast/accessibility audit, responsive phone/tablet review.


### Home Studio persistence follow-up — 2026-12-06
- [x] Persist image-library references and selected background, image fit, overlay color/strength.
- [x] Persist Home-only theme mode, text/muted colors, font weight, line height, letter spacing.
- [x] Persist per-card override maps with bounded JSON decoding and versioned keys.
- [ ] Complete the corresponding controls and rendering: crop focal position, protected text overlay, independent icon artwork, per-card editor, Home theme application, and full typography preview.
- [ ] Accessibility and phone/tablet visual acceptance.
- No build/tests/CI. Version/build remain 0.3.0-dev / 7.

### Home Studio — implementation follow-up 2026-12-06
- [x] Add two-axis image focal positioning and use it in editor preview and live dashboard.
- [x] Apply a protective overlay with an enforced readable minimum and configurable color/strength.
- [x] Wire the five icon artwork treatments across the main dashboard icon placements.
- [x] Extend per-card overrides to text/icon scale and apply supported overrides in the dashboard.
- [x] Connect Home-only theme rendering and all Home typography controls to the preview/live dashboard.
- [x] Make Apply persist and Cancel discard the draft (including imported images not yet applied).
- [x] Add source-level validation tests (execution pending).
- [ ] Physical acceptance on Android phone and tablet, including RTL, landscape, large text, contrast and crop framing.
- No build/test/CI/device validation. Version/build remain 0.3.0-dev / 7.


## Home Studio — complete Android source implementation 2026-12-06
- [x] Multi-image import from device into app-private storage, up to 12 images / 20 MB each, with thumbnails and bounded decoding.
- [x] Crop / Fit / Fill, horizontal and vertical focal position, overlay color/opacity, and safe fallback.
- [x] Distinct icon artwork families: semantic, outlined, duotone, Islamic geometric, soft filled; all semantic kinds mapped.
- [x] Per-card overrides for 11 cards: style, opacity, radius, padding, spacing, accent/surface colors, font scale, icon scale; reset to general inheritance.
- [x] Independent Home Follow Global / Light / Dark theme and Home-specific colors.
- [x] Staged preview with Apply / Cancel; persist before deleting replaced private images; discard uncommitted imports on cancel/close.
- [x] Home typography family/scale, weight, line height, and letter spacing controls.
- [x] Source-level contrast safeguards and bounded image handling.
- [x] Add JVM tests for model defaults and validation (authored; not run).
- [ ] Run tests/build only after explicit user authorization; no CI dispatched.
- [ ] Validate phone/tablet, screen-reader behavior, large fonts, and contrast over real photographs on devices.
- [ ] Implement equivalent native Home Studio on HarmonyOS.

Source-only status: implementation is present in Android Compose. No build, tests, CI, or device validation were run. Version 0.3.0-dev / build 7 unchanged.

### Cross-screen audit follow-up — 2026-12-06
- [x] Extend shared typography provider to Content Management, Daily Plan, Settings, Appearance Studio and bottom navigation.
- [x] Repair Prayer setup action so it opens a functional local schedule editor rather than Widget Studio.
- [x] Add validation and persistence for calculated/manual prayer setup, location/time zone, methods, manual times and minute corrections.
- [x] Fix malformed Home prayer-card Surface syntax found by source delimiter review.
- [ ] Complete action-by-action regression across all dialogs, navigation routes, counter mutations, imports/exports, widgets and reminders.
- [ ] Phone/tablet visual/accessibility acceptance and authorized build/test/CI.
- No build/tests/CI/device validation. Version/build remain 0.3.0-dev / 7.


## Build identity and Huawei installation trust — 2026-12-06
- [x] Keep VERSION and BUILD_NUMBER as Gradle's single source of truth.
- [x] Make version, build number, and installed application ID clearer in the app navigation drawer.
- [x] Update manual Debug workflow to prepare versioned APK and ZIP package with build manifest, checksum, and signing-certificate report.
- [x] Document Huawei sideloading/debug-signing warning causes and safe false-positive remediation.
- [ ] Inspect the actual installed Huawei APK's signing fingerprint before selecting a stable signing configuration.
- [ ] Confirm whether the Huawei warning is from installer, Optimizer, Petal/AV scanning, or another engine using its exact message.
- [ ] After explicit build authorization, verify APK/ZIP metadata, signature, checksums, and artifact names.
- [ ] Validate a stable publisher-signed package through Huawei's normal review/distribution channel and test install/update on device.
- No build/CI/device validation. Version 0.3.0-dev / build 7 unchanged.


## Prayer accuracy and scheduling hardening — 2026-12-06
- [x] Add offline Egyptian city presets that populate city label, time zone, and coordinates.
- [x] Keep city coordinates editable for more precise local configuration.
- [x] Reconcile/cancel stale prayer alarms when prayer settings change, including when automation is disabled.
- [x] Replace 31-day pending alarm burst with a rolling seven-day schedule replenished by a dedicated local-midnight refresh alarm.
- [x] Account for leap-year length in solar seasonal-angle calculation.
- [x] Add source-level regression tests for leap-year output and Cairo DST offset.
- [ ] Compare calculated Cairo/Giza timings against current official Egyptian authority timetable across winter/summer dates and tune only from verified reference data.
- [ ] Add optional device-location acquisition with explicit permission, clear location preview, and manual city/coordinate fallback.
- [ ] Test notification permission, exact-alarm access, reboot, timezone/date changes, and rolling-window replenishment on Samsung and Huawei devices.
- No tests/build/CI/device validation. Version 0.3.0-dev / build 7 unchanged.

- [x] Add a dated Cairo reference fixture against the Egyptian Survey Authority's published 2026-12-06 times (test authored, not executed).
- [ ] Extend independent reference fixtures to Giza and more Egyptian cities and multiple seasonal dates.


## Home Studio icon artwork — 2026-12-06
- [x] Add a dedicated original illustrated icon family with unique artwork for the Home destinations and tools.
- [x] Preserve existing semantic/rounded/duotone/geometric/soft-filled families.
- [x] Add model-level test source for the new icon family.
- [ ] Review every icon at small/large scales and in both light/dark modes on phone/tablet.
- [ ] Add accessibility descriptions where icons are not paired with visible text.
- No build/tests/CI/device validation. Version 0.3.0-dev / build 7 unchanged.


## Daily Plan reminder and progress audit — 2026-12-06
- [x] Use live target overrides in Home daily-plan percentage calculation.
- [x] Advance today/tomorrow reminders with a dedicated local-midnight refresh alarm.
- [x] Keep midnight rollover independent of notification permission and avoid same-minute task-alarm collisions.
- [ ] Verify exact/inexact reminder delivery, denied-permission behavior, midnight rollover, and reboot rescheduling on Samsung and Huawei.
- No tests/build/CI/device validation. Version 0.3.0-dev / build 7 unchanged.

- [x] Remap Qibla compass sensor axes for current device display rotation.
- [ ] Validate heading accuracy, sensor calibration, and landscape behavior on Samsung S25 Ultra and Huawei MatePad.

- [x] Reduce Daily Plan reminder notification-ID collisions by deriving IDs from the full task ID.
- [ ] Verify multiple same-minute task reminders display independently.

- [x] Make Daily Plan → exact dhikr navigation state-driven rather than relying on a fixed delay and stale list snapshot.
- [x] Route directly to the individual dhikr level and temporarily reveal only the selected completed item without altering progress/history.
- [ ] Verify exact navigation from today/tomorrow plan for subgroup and non-subgroup items, including completed and hidden states.

- [x] Make the Home Studio preview reflect the selected card's individual overrides and contrast.
- [ ] Validate preview-vs-dashboard parity for every card override on phone/tablet and both themes.

- [x] Align Home Studio preview typography and background with the selected inheritance mode.

- [x] Preserve navigation origin when opening Daily Plan from Home versus the Adhkar drawer; Back returns to the correct parent.
- [ ] Verify Home/notification/drawer entry and exit paths on phone and tablet.


## Prayer accountability integration — 2026-12-06
- [x] Add isolated domain records for the five Fard prayers, self-reported outcome, missed reason, make-up state, rawatib, Shaf/Witr, and Qiyam.
- [x] Persist daily accountability snapshots separately from existing Azkar preferences and counters.
- [x] Add collapsible accountability UI to the existing Prayer Dashboard.
- [x] Add configurable post-prayer follow-up with a 30-minute default, per-prayer opt-out/override, and integration with the existing rolling prayer scheduler.
- [x] Add day/week/month/year summary calculations and domain tests (tests authored; execution pending).
- [x] Add one-tap notification actions for congregation / on-time / not-yet; missed remains a deliberate panel selection.
- [x] Route notification body taps to the Prayer Dashboard with the accountability panel expanded.
- [ ] Add multi-day persistence tests, alarm/notification behavior tests, and date/timezone boundary tests.
- [ ] Review religious wording and rawatib presentation with qualified references; support school-specific differences without presenting tracking choices as legal rulings.
- [ ] Validate on Android phone and Huawei tablet after the user authorizes a build; current source batch is not built or device-tested.

- [x] Add a Prayer Accountability element and template to the existing per-instance Glance Widget Studio; refresh widgets after notification actions (source implemented; device validation pending).

- [ ] Add offline Adhan audio playback, per-prayer sound selection, volume/quiet behavior, and audio-focus handling; this batch adds follow-up reminders, not Adhan audio playback.
- [ ] Add optional location acquisition with explicit Android permission and a no-Google implementation; current city/coordinate selection remains the safe manual baseline.
- [ ] Add direct navigation from the accountability panel to after-prayer adhkar and connect the prayer record with the daily plan without duplicating dhikr counters.


## Offline Adhan audio — source implementation 2026-12-06
- [x] Add per-prayer local audio file selection with persisted document URI permission.
- [x] Add independent Adhan enablement and per-prayer selection, playback gain, test-play, and stop action.
- [x] Add Android mediaPlayback foreground service with audio-focus handling and integrate with the existing prayer alarm receiver.
- [x] Ensure Adhan-only selection schedules independently of prayer notification/smart-silent checkboxes.
- [x] Add model tests for safe defaults, prayer mapping, volume bounds, and invalid local URI values (authored; execution pending).
- [ ] Run current-HEAD JVM, instrumentation, lint, and Debug build; inspect APK metadata/signature and uploaded ZIP/checksums.
- [ ] Test file permission persistence, audio focus, stop/completion, exact/inexact alarms, Doze, reboot, and time/timezone changes.
- [ ] Verify on Samsung S25 Ultra and Huawei MatePad; HarmonyOS-native playback remains a separate implementation.
- Specification: `docs/ADHAN_AUDIO_SPEC.md`.


## Final evaluation gate — candidate build 10 (2026-12-06)
- [x] Fix failing Cairo daylight-saving regression assertion without weakening the timezone-offset checks.
- [x] Replace three Compose image-loading `produceState` usages that did not emit values with state + `LaunchedEffect` loading.
- [x] Fix daily-plan padding overloads, prayer-screen scroll import, and prayer-accountability JSON encoder chaining.
- [ ] Current-HEAD JVM tests and Android lint pass.
- [ ] Debug APK builds and version metadata is verified; ZIP and SHA-256 manifest uploaded.
- [ ] Review all major app flows and complete physical-device checks on Samsung and Huawei.
- [ ] Import and validate the user's approved Adhkar package before content freeze.


## Build 10 evaluation status — 2026-12-06
- [x] Offline Adhan audio source implementation and preference tests.
- [x] Correct the Cairo DST regression test and Compose image-loading lint errors.
- [x] Fix daily-plan padding, prayer scroll import, and accountability JSON encoder compilation defects.
- [x] Build 10 Debug APK and versioned evaluation ZIP; 151 JVM tests passed; lint 0 errors; metadata/signature/checksums verified.
- [ ] Manual emulator-backed instrumentation execution.
- [ ] Samsung/Huawei physical install, update-signature continuity, alarm delivery, and Adhan playback acceptance.
- [ ] HarmonyOS-native Adhan service and audio selection.
- [ ] Finalize approved Adhkar content package after user supplies/approves it.


## Centralized specialist-agent execution — 2026-12-06
- [x] Inspect repository access, current branch, source tree, project metadata, workflow, latest CI run, importer implementations, prayer/Adhan source, and test coverage.
- [x] Add the centralized task board: `AGENT_TASKS.md`.
- [x] Add the detailed execution plan: `docs/AGENT_EXECUTION_PLAN_2026-12-06.md`.
- [x] Reconcile the top-level project state and handover to version 0.3.0-dev / build 10.
- [ ] Reproduce and repair the reported adhkar file-import failure; add picker-to-stage instrumentation coverage.
- [ ] Complete prayer/Adhan alarm, playback, and multi-city accuracy validation.
- [ ] Complete core adhkar, Daily Plan, Home Studio, Settings Studio, widget, Quran, accessibility, and data-safety acceptance.
- [ ] Produce a separate native HarmonyOS/ArkTS implementation plan and then source when Android contracts stabilize.
- [ ] Run the next Debug-only evaluation build only after explicit user authorization.

**Baseline evidence:** Android Build #1325 succeeded on source commit `24fcb2c`: 151 JVM tests passed, instrumentation sources compiled, emulator execution skipped, lint 0 errors / 33 warnings, Debug APK/ZIP and checksums uploaded. The eight commits after that source SHA through the audited HEAD changed documentation only. Physical-device acceptance remains pending.

**Current active task:** P0 — reproduce and repair the user's reported adhkar file-import failure. Do not guess the root cause before reproducing the complete Android document-picker → URI read → format detection → parse → DRAFT staging path.


## تحديث تنسيق الفريق وموسوعة الأذكار — 2026-12-06
- أضيفت مسارات مستقلة لمراجعة موسوعة الأذكار ومصادرها، Settings Studio، سلامة المصحف، والتصميم العام متعدد الشاشات. التفاصيل في `AGENT_TASKS.md` وخطة التنفيذ.
- خط سير الموسوعة أصبح: مراجعة كل ورقة وسجل ← توثيق المصدر والحالة ← تسوية الاختلافات دون حذف أو تخمين ← تصدير JSON موثق ← استيراد DRAFT ← مراجعة واعتماد ← دمج المحتوى المعتمد بالتطبيق.
- الحالة الفعلية الآن: لم يتم تعديل ملف Excel ولم يتم تصدير أو دمج محتواه بعد. إصلاح استيراد الملفات P0 ما زال مفتوحًا. لا تُعتبر أي مادة معتمدة قبل المراجعة البشرية.
- لا يوجد بناء جديد؛ آخر تحقق تطبيق موثق هو build 10 / Actions #1325 على SHA `24fcb2c`، أما Actions #1340–#1345 فكانت skipped لكونها دفعات توثيق فقط.


## تحديث التنفيذ — 2026-12-06 17:55 UTC
- **إصلاح الاستيراد:** تم تحديد سبب عدم توافق ملف Excel: المستورد القديم يقرأ الورقة الأولى فقط، بينما الورقة الأولى فهرس؛ كما أن أوراق الأقسام تستخدم عمود «الذكر» وحده. تم تعديل المستورد على main لقراءة أوراق الأقسام التسع وتجاوز الشيت المجمع لتفادي التكرار.
- أُضيف اختبار رجوع متعدد الأوراق، مع الحفاظ على النص العربي حرفيًا ومصدره وفائدته وحالة التوثيق وملاحظة التوثيق وموضعه. التكرارات غير الرقمية تبقى بحاجة لمراجعة بدل تخمينها.
- تم نقل دعم CSV groupName وتوحيد حد JSON إلى 10 MiB.
- **الحالة:** التغييرات المصدرية والاختبارات أُضيفت، لكن لم تُشغّل بعد. بوابة التحقق هي Issue #4؛ لا تعتبر الاستيراد مكتملًا حتى نجاح الاختبارات وتجربة Android SAF على الجهاز.
- **المصحف:** توجد بنية استيراد حزمة أوفلاين تتحقق من المصدر والترخيص والـchecksums وعدد الآيات والسور والصفحات؛ تثبيت الحزمة الفعلية واختبار الجهاز ما زالا مطلوبين. التفسير والتلاوة غير مثبتين.
- **الإعدادات والواجهة:** الإعدادات الحالية تضم عام/الصلاة/المجموعات/كل ذكر، واستوديو مظهر قابلًا للطي؛ المراجعة الشاملة لكل عنصر وسلوك RTL والتخصيص ما زالت مفتوحة.
- المتابعة التفصيلية: Issues #4–#7. لم يتم تشغيل بناء APK جديد.


## Live coordination snapshot — 2026-12-06 19:45 UTC

**Version/build:** `0.3.0-dev` / `10` (unchanged). **Branch:** `main`. Latest coordinated HEAD recorded by `AGENT_TASKS.md`: `65dedaa41e82367eafb9fc31d8a20040bd4c41ff`. Last verified application source remains `24fcb2c7bf67748a2b81ea38a70761750b65c8c5` / Actions #1325; do not confuse later documentation commits with a new build.

### Checklist progress snapshot
The 13-stage checklist above contains 102 primary items: 47 marked source-implemented and 55 still open (**46% source-checklist completion**). This is not a tested-feature or release-readiness percentage; many checked items still need current-HEAD CI and device acceptance.

| Stage | Source checklist | Main remaining gate |
|---|---:|---|
| Foundation/content lifecycle | 67% | Editorial verification, diff/audit trail |
| Brand identity | 43% | Full-screen Light/Dark, Arabic type and final approval |
| Screens/interaction | 50% | Phone/tablet RTL acceptance and final mockups |
| Architecture/settings/accessibility | 33% | Settings audit, persistence/migration, accessibility |
| Adhkar/counters/content exchange | 67% | SAF import tests, group/item management, search |
| Analytics/Daily Plan | 43% | Templates, charts, history and recovery |
| Widgets/Widget Studio | 64% | Device discovery, resize, templates and actions |
| Prayer/spiritual utilities | 63% | Official timetable comparison, alarm/Adhan device tests |
| Quran/recitation | 29% | Licensed corpus/assets, reader completion, tafsir/audio |
| Backup/sync/security | 0% | Encryption, recovery, WebDAV/Nextcloud and threat model |
| Professional differentiation | 29% | Intelligence, recovery, presets, compatibility engine |
| Quality/compatibility/security | 38% | Current CI, instrumentation, physical devices, security |
| Build/release/delivery | 29% | Current evaluation build, install/update, final acceptance |

### Dropbox Mushaf reference decision
- Full source and integration prompt fetched from `/AZKAR/Elmoshaf/`; review remains attached to Issue #5.
- Adapt, do not paste: paper themes, word-meaning/action-sheet UX, durable reflections, fixed/variable wird, Daily Plan and Glance linkage, package integrity metadata.
- Before integration, fix and test wrap-around semantics and true page/juz/hizb-to-ayah deep links; persist reflections using the app's existing data layer; use Arabic-safe share rendering and source/license provenance.
- Do not surface unverified virtues, fabricated reminders, tafsir, asbab, or difficult-word meanings. These remain unavailable until an identified source/edition and editorial approval exist.
- No duplicate Quran issue, settings store, reader screen, or package installer is to be created.

### Prioritized remaining execution and planning range
1. **P0 stabilization (2–4 working days):** reproduce Android SAF import failures, test JSON/CSV/multi-sheet XLSX and DRAFT safety; verify prayer/Adhan alarm/audio path and Egyptian timetable fixtures.
2. **Core experience (4–7 working days):** adhkar tree/group/item management, Daily Plan navigation/reminders/history, Settings Studio behavior, and phone/tablet RTL/accessibility corrections.
3. **Quran integration slice (5–8 working days after source mapping):** safe wird engine and tests, durable reflections, ayah actions, correct deep links, source-aware package/download UI, and existing Daily Plan/Glance integration. Licensed Quran/tafsir/audio data availability may extend this materially.
4. **Widgets, security and quality (5–10 working days):** physical launcher behavior, backup/recovery design, notes/privacy, current CI/instrumentation, performance/accessibility and regression closure.
5. **Evaluation candidate:** target 2–4 weeks for a Debug-only candidate after P0 and core acceptance; target 5–8 weeks for a broader Android v1 candidate. These are planning estimates, not guarantees, and depend on user/device testing and licensed content availability.
6. **Native HarmonyOS:** separate ArkTS/ArkUI architecture and implementation, estimated 4–8+ additional weeks for an initial parity track after Android contracts stabilize; device/API constraints may extend this.

**Next active work:** P0 import reproduction and prayer/Adhan validation, while the Quran specialist prepares a file-by-file integration map for Issue #5. Keep build 10 unchanged until the user explicitly asks for a new evaluation build.


## Execution checkpoint — 2026-12-06 19:55 UTC

**Source checkpoint:** `46b390f46f50ddc4b77a09ce679890ea91811a89` (before this documentation sync). **Version/build:** `0.3.0-dev / 10`, unchanged.

### Completed in source (not yet validated)
- [x] Add content-based file-type detection for generic Android SAF MIME/name providers (XLSX ZIP signature, JSON and CSV text detection).
- [x] Move selected-file read, parsing, decode and DRAFT staging off the Compose main thread.
- [x] Preserve 10 MiB bound and approved-content isolation.
- [x] Add unit tests for content type detection and generic provider metadata.
- [x] Add a persistent local Quran ayah-reflection model/repository and reader write/edit/delete action.
- [x] Add sequential wird slice engine with wrap-around and exact Surah/Ayah lookup; missing location is an explicit error.
- [x] Add model, repository instrumentation and wird-engine tests.

### Validation gates still open
- [ ] Run current-HEAD Gradle unit suite and Android lint; no CI run is present for the source checkpoint.
- [ ] Run Android instrumentation for reflection persistence.
- [ ] Test SAF file import on real Samsung and Huawei providers using JSON, CSV and the supplied multi-sheet XLSX; capture exact failure if any.
- [ ] Connect Quran wird engine to Daily Plan task model, task navigation and Glance widget using the installed verified Quran index.
- [ ] Add real-corpus range tests, including page/juz/hizb boundaries and end-of-Mushaf wrap.
- [ ] Move reflections to encrypted storage before cloud backup/sync; current local SharedPreferences implementation is not encrypted.
- [ ] Validate Arabic share-card typography/shaping and source/license attribution.
- [ ] Verify prayer/Adhan timetable and runtime on target devices; source tests/docs alone do not constitute device acceptance.

**Next execution order:** current-HEAD static/Gradle validation → SAF device reproduction → prayer/Adhan device checks → Daily Plan/Glance Quran bridge → Arabic share-card QA. Build 10 remains the baseline; no APK build is dispatched without explicit user request.


### Follow-up source delta — 2026-12-06 20:00 UTC
- [x] Tighten Quran corpus index checks and test rejection of gaps/duplicates.
- [x] Keep import format sniffing aligned with the actual comma-delimited CSV parser; unsupported semicolon text is no longer guessed as CSV.
- [ ] Run tests and lint on current source checkpoint `073e983b280bc962728f4ae927b16c8d60c45700`; no green run exists for this source batch. Previous push workflow was skipped.


## Executive parallel-execution directive — 2026-12-06 19:55 UTC
The user has authorized the project manager to close work only after its acceptance criteria are met and to coordinate the remaining workstreams in parallel. Parallel work must not bypass dependencies or validation.
- P0: importer end-to-end validation; Prayer/Adhan calculation and device-runtime validation; encyclopedia editorial review and source-attributed export.
- P1: Quran/Mushaf integrity and Daily Plan/Glance integration; Settings Studio behavior/persistence/RTL; cross-app visual and responsive audit; architecture and data safety.
- P2: accessibility, performance, security, compatibility, and the separate HarmonyOS Native plan.
- A source-complete item with tests not run or device acceptance pending is not closed.
- Preserve 0.3.0-dev / build 10. Do not dispatch an APK build without explicit user request.

## Project governance — 2026-12-06
- [x] Adopt user-led Super Master Advisor: analysis, specialist-perspective review, prioritization, recommendations, risks, and rollback proposals.
- [x] Preserve the user's final authority over every material product and technical decision.
- [ ] Use explicit approval gates before implementing source/product changes, dispatching builds, publishing artifacts, migrating data, approving religious content, or changing identity/signing/version.
- [x] Prohibit app/repository deletion or disablement and deletion/silent overwrite of user-owned data.
- Operating contract: `docs/SUPER_MASTER_ADVISOR.md`. This governance documentation does not change app source or validate a build.



## 2026-12-07 — Content integration checkpoint

- [x] Add latest encyclopedia source as app DRAFT v3, preserving original 253 entries exactly and appending only the supplied Salat al-Madad with IJTIHAD classification (254 total). Salat al-Inam remains pending exact wording/source.
- [x] Importer preserves IJTIHAD status and the الصلاة على النبي subgroup.
- [x] Add instrumentation assertions for source count and classification (source updated; execution pending).
- [x] Limit normal Debug workflow to 20 minutes and remove emulator boot from the standard build path.
- [ ] Collate and review a complete source for الصلاة المشيشية.
- [ ] Establish complete reliable texts for أحزاب النصر والبحر والإخفاء وفتح الأقفال.
- [x] Implement separate centered basmala rendering in adhkar cards.
- [ ] Visually verify basmala typography and spacing on MatePad/Samsung.


## 2026-12-07 — Content import and editorial display follow-up
- Source now supports consolidated V10 membership matrices as the authority for canonical-to-section placements; per-section worksheets provide subgroup/order/count details.
- The V10 workbook is not yet approved or bundled as active content. The next verification gate is importing the original XLSX on a device, reconciling its index counts, and reviewing the resulting DRAFT.


## V10 technical proposal captured separately
- [ ] Add structured material type (Quran / Hadith / Wird), timing, search tags, source-link metadata (including Durrar al-Sunniyyah where appropriate), and audio-reading metadata to content records and filters. This comes from the workbook's `مقترح - خصائص التطبيق` sheet and is intentionally not imported as a countable dhikr.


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


## Phase 6 — Quran/Mushaf and daily wird integration (2026-12-07)

- [x] Archive the Dropbox Mushaf prompt and consolidated Kotlin reference in `docs/quran/`.
- [x] Add persisted Mushaf paper themes and reader display preferences.
- [x] Add checksummed, source/license-attributed tajweed-range import support (data package itself still pending).
- [x] Add variable daily Quran wird generation across pages/hizb/juz/surahs and fixed weekday surah rules.
- [x] Connect generated Quran tasks to today/tomorrow plans, existing reminders, page progress, and once-only cursor advancement.
- [x] Merge the 235-placement Dropbox adhkar JSON with V10 as a single review DRAFT while retaining placements and source provenance.
- [ ] Acquire and verify complete licensed Quran text ZIP, official Madinah page/font assets, tajweed data, word glossary, tafsir editions, translation, and recitation audio.
- [ ] Integrate Quran widget content with Glance/Widget Studio.
- [ ] Complete tablet and phone visual/interaction acceptance for the Mushaf.
- [ ] Verify Actions run #47806199349 before accepting this batch as build-validated.


## Prayer experience redesign — 2026-12-08

- [ ] P0 compact Qibla compass: constrain the full-width parent surface and child column; responsive centered dial; phone/tablet/landscape/RTL evidence.
- [ ] Dashboard context: previous prayer, next prayer, live countdown, five Fard timetable, configured iqama countdown.
- [ ] Location wizard: opt-in Android platform location without Google SDK, global online city search, manual coordinates/timezone, saved locations and offline fallback.
- [ ] Adhan experience: 4–5 licensed featured recordings (maximum 10), permitted online preview, verified downloads and offline playback.
- [ ] Prayer automation: per-prayer reminders/audio, iqama delay/fixed-time modes, Friday profile, smart quiet profiles and reliable restoration.
- [ ] Daily Plan bridge: Tomorrow's five congregation-targeted Fard tasks, separate first-jama'ah target, twelve rawatib, Qiyam, Shaf/Witr, stable IDs and date-scoped completion.
- [ ] Verify calculation accuracy against Egyptian Survey Authority references across cities/seasons; keep estimates labelled and fail safely in unsupported high-latitude cases.
- [ ] Current-HEAD CI plus physical Huawei/Samsung acceptance before closing Issues #10/#27.

Master requirements: [docs/PRAYER_EXPERIENCE_MASTER_SPEC.md](docs/PRAYER_EXPERIENCE_MASTER_SPEC.md) · [Issue #27](https://github.com/Mohammedazizhedia/Azkar/issues/27) · [P0 validation Issue #10](https://github.com/Mohammedazizhedia/Azkar/issues/10).

**Scope lock:** Widget Studio implementation is deferred to the final cross-domain integration phase. No APK build/dispatch without explicit user authorization. Version/build remain 0.3.0-dev / 10.


## Prayer & Adhan master execution roadmap — 2026-12-08

Authoritative prompt: [docs/PRAYER_MASTER_EXECUTION_PROMPT.md](docs/PRAYER_MASTER_EXECUTION_PROMPT.md). Supporting spec: [docs/PRAYER_EXPERIENCE_MASTER_SPEC.md](docs/PRAYER_EXPERIENCE_MASTER_SPEC.md).

- [ ] Phase 0 — audit navigation, calculator, scheduler, persistence, permissions, test coverage and audio licensing; reproduce Qibla layout.
- [ ] Phase 1 — P0 compact Qibla parent/child constraints; dashboard previous/next prayer and countdown; responsive RTL phone/tablet.
- [ ] Phase 2 — global city search, opt-in Android platform location, manual/saved locations, offline calculation and Egypt multi-city/season accuracy fixtures.
- [ ] Phase 3 — per-prayer Adhan/notifications, 4–5 licensed featured audio files (maximum 10), download/verification/offline playback, iqama, Friday and safe quiet mode.
- [ ] Phase 4 — Daily Plan prayer bundles: five Fard, congregation and first-jama'ah targets, three core outcomes + neutral states, twelve rawatib, Adhan response, dua after Adhan, post-prayer adhkar, Qiyam, Shaf/Witr.
- [ ] Phase 5 — analytics, unit/instrumentation/UI tests, accessibility, Huawei/Samsung device acceptance and documentation.
- [ ] Final cross-domain phase — integrate Widget Studio only after Dhikr, Prayer and Mushaf contracts stabilize.

Issues: [#27 Prayer UX](https://github.com/Mohammedazizhedia/Azkar/issues/27), [#10 Prayer runtime validation](https://github.com/Mohammedazizhedia/Azkar/issues/10), [#24 Dhikr plan navigation/session](https://github.com/Mohammedazizhedia/Azkar/issues/24).

**Scope lock:** no widget implementation now; no APK build/dispatch without explicit authorization; version/build remain 0.3.0-dev / 10.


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


- [x] Add foreground retry for expired prayer quiet-mode restoration after DND policy access returns; preserve manual DND changes.
- [ ] Validate DND permission revocation/regrant and manual-filter changes on supported Android devices.

- [x] Add selectable IANA time-zone IDs to prayer setup while preserving manual entry and explicit city-zone verification.
- [ ] Verify zone selection, daylight-saving transitions, and prayer alarms across travel/time-zone changes on devices.

- [x] Keep active quiet-mode restoration alarm independent of prayer schedule availability and reconcile expired state during boot/time-change events.
- [ ] Validate reboot during active/expired quiet intervals, missing prayer settings, and revoked/regranted DND access on Android devices.


## Mushaf Download Center — implementation and release gates

- [x] Signed catalog loader and strict metadata parser.
- [x] WorkManager download lifecycle, progress, cancel/resume behavior, storage guard, Wi-Fi-only default, size/hash/package-ID validation.
- [x] Installed primary package details, removal confirmation, and existing ZIP import entry point.
- [ ] Publish a durable HTTPS catalog and package endpoint signed by the pinned Ed25519 publisher key.
- [ ] Verify and publish licensed Madinah page images, tafsir, translations, tajweed data, and recitation packages with separate storage/readers.
- [ ] Run combined prayer/Mushaf CI verification, then manually build the release-signed same-version test APK only after download-center acceptance gates pass.
- [ ] Test update installation over the currently installed app and verify existing data survives.


## Download Center — source and publishing gates

- [x] Signed catalog parser and WorkManager download lifecycle for the primary text package.
- [x] Tanzil-only source/license/riwaya allowlist and package-manifest provenance checks.
- [x] Verify KFGQPC official vector source permission for software use.
- [ ] Build and validate the 604-page KFGQPC image package and integrate it into the reader.
- [ ] Implement Quran Foundation Content Sync through a backend relay with seven-day refresh and private audio storage.
- [ ] Add licensed QuranEnc translation editions with full attribution/transcript/version requirements.
- [ ] Verify a tafsir edition's redistribution rights; do not enable unlicensed content.
- [ ] Publish a durable signed catalog and package hosting; then request approval for a same-version release-signed test APK.


## 2026-12-08 — Integration milestone

- [x] Consolidate prayer and Mushaf workstreams in PR #30 and merge to main (commit 245a46be2cf02c3f65757f02bd633170554bc382).
- [x] Verify combined tree in CI #1853 without producing an APK.
- [x] Preserve version 0.3.0-dev / build 10 / applicationId ai.bfb.azkar.
- [ ] Publish signed catalog and durable package hosting with the matching Ed25519 publisher key.
- [ ] Complete KFGQPC 604-page image pipeline and reader integration.
- [ ] Configure Quran Foundation Content Sync backend and verify exact translation/tafsir/audio rights.
- [ ] After the above, present a final change report and request approval before creating the same-version release-signed test APK.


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


## 2026-12-08 — Adhkar Experience Redesign
- Approved workstream and phase plan: docs/ADHKAR_EXPERIENCE_REDESIGN_ROADMAP.md.
- P0 audit completed at source-inspection level: global drawer scope, transient completion undo, separate trash store, existing category/dhikr ordering repository, source repetition mapping and Quran-aware renderer identified.
- P1 first coding slice authored: visibility history domain model, SharedPreferences repository and unit tests. UI wiring and test execution remain open.
- Continue on feature/adhkar-experience-redesign-2026-12-08; do not merge or build an APK until exact-head validation.

- P1 implementation slice is now wired to the Adhkar UI: persistent HIDE/SHOW_ALL events, Show All per current collection, sequential Undo, and history dialog. Full validation remains open.
- P2 first safety slice: drawer gesture and visible trigger are route-gated to Adhkar only. Full hierarchy, visual redesign, responsive width and drag reorder remain open.

- P2 partial: Adhkar-only route gating, 340dp drawer width cap, expandable subgroup accordions and nested dhikr entries are implemented. Drag-and-drop ordering, category-level accordion polish, semantic icon set and visual card redesign remain open.

- P2 partial expanded: drawer is Adhkar-only, route-gated, compact, hierarchical (category → subgroup → dhikr), uses semantic icons and has drag handles for category/dhikr ordering. Visual acceptance and actual drag gesture QA remain open.

- P3 partial: shared top bar, count subtitle readability and four-action menu trigger refined. Device review and full screen-by-screen bar audit remain open.
- P4 partial: app-level clock format and 0–100% opacity controls are implemented; visual gradient color pickers replace primary HEX entry. Settings migration, test execution and visual QA remain open.


## Adhkar UX scope expansion — 2026-12-08
- Approved bubble: iridescent multi-colour translucent bubble; tap expands; long-press glass-pop hides; drag moves; edge flick docks; settings for opacity 0–100%, size, colours, motion, schedule, morning/evening/prayer triggers, haptics and sound; lock-screen attempt only where OS permits.
- Approved curtain: swipe from both edges; configurable List/compact/grid presentation, independent hamburger visibility and curtain master toggle, icons/labels/density/width/motion settings, nested dropdowns and persisted reorder.
- Approved editing: drag/drop adhkar within group and groups/categories within parent; rename editable group/category labels through user-owned aliases where canonical taxonomy is immutable.
- Approved hidden behavior: preserve short Undo; long-press Undo restores all hidden; separate restore-on-exit-incomplete and restore-on-leave-return settings; log automatic restoration without changing counters or Trash.
- Feature branch: feature/adhkar-experience-redesign-2026-12-08. Prompt/spec/roadmap updated. Domain interaction contract and unit-test source added in commits a049d12e69f1f2f177806a78a94310c136813e6f and de8d5e00d357c294864c538be4b99d58d117789a.
- These new model/test files are an initial coding foundation only. They are not yet integrated into UI or persisted settings, and tests/build/CI/APK/device behavior are unverified.
- Keep version 0.3.0-dev / build 10 / application ID ai.bfb.azkar; no merge to main and no Release APK.


### Implementation increment — 2026-12-08 (not yet validated)
- Added typed bubble/curtain/restoration preference contracts and a SharedPreferences repository using a new isolated preference file; defaults keep external overlay and scheduled triggers opt-in.
- Added JVM test source for bubble reducer/policy contracts and Android instrumentation test source for preference round-trip, defaults and malformed-data preservation.
- Added long-press handling to the existing visibility Undo control: ordinary tap still calls the existing one-step Undo; long press records a global SHOW_ALL event and restores known hidden/dismissed adhkar without touching counters or Trash.
- Corrected bubble reducer so a hidden bubble can be restored explicitly while ordinary tap does not revive a dismissed bubble.
- No test, Compose compile, lint, CI, APK or device run has been executed for these latest commits. Bubble/curtain preferences are not yet wired into Settings UI; both-edge curtain gestures and visual bubble remain open.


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


## 2026-12-09 — External Android Dhikr Bubble workstream (PR #50)

**Status: implementation submitted; exact-head CI and device acceptance pending.**

- Tracker: [Issue #48](https://github.com/Mohammedazizhedia/Azkar/issues/48) · [PR #50](https://github.com/Mohammedazizhedia/Azkar/pull/50) · branch `feature/outside-app-dhikr-bubble-2026-12-09`.
- Scope: real Android overlay service, explicit overlay permission flow, user-started foreground service with persistent controls, app foreground/background lifecycle, tap/long-press/drag interactions and persisted placement. Android only; HarmonyOS native equivalent is a separate future task.
- Latest head: `0612f606b9e657183aa389bcc01119e1486f7bc2`. Exact-head CI #1994 is currently in progress; #1992 passed only on an older head. No APK or device validation.
- Dependency/coordination: curtain entry-point fix [PR #47](https://github.com/Mohammedazizhedia/Azkar/pull/47) is independent but overlaps `MainActivity.kt`. Preserve both changes during a reviewed integration; do not merge either blindly. PR #31 remains untouched.
- Protected shared files while this workstream is active: `MainActivity.kt`, `AndroidManifest.xml`, `AdhkarExperienceSettingsSection.kt`, `OutsideAppDhikrBubbleService.kt`, `OutsideAppBubbleActivationPolicy.kt`.
- Exit criteria: exact-head CI green; source/diff review; Huawei MatePad 2023 and Android phone tests for permission grant/revocation, foreground/background behavior, notification controls, tap/long-press/drag, teardown and OEM restrictions; review `specialUse` policy before release. No lock-screen or boot-auto-start guarantee.
- No merge/build/download is authorized by this roadmap entry. Keep Debug-only and preserve version/build/package identity.


## 2026-12-09 — Bubble + curtain integration checkpoint

- [x] Create a clean integration branch from the latest main without modifying source PR branches.
- [x] Port the outside-app bubble implementation and combine both curtain hamburger guards in `MainActivity.kt`.
- [ ] Confirm integration-branch CI (Kotlin, tests, lint, Quran package checks; no APK).
- [ ] Perform physical QA on Huawei MatePad 2023 and a current Android phone: overlay grant/revocation, foreground/background, notification Restore/Stop, tap/drag/long-press, and curtain edge gestures/disabled-state behavior.
- [ ] Coordinator approval required before merge. Keep all related PRs Draft until accepted.

## 2026-12-09 — Bubble/curtain static review follow-up

- [x] Review Android overlay service lifecycle, permission re-checks, notification actions, and curtain entry points.
- [x] Start external-bubble duration only while the app is backgrounded; cancel the timer when returning to Azkar.
- [x] Make notification Stop persistently disable outside-app display.
- [x] Wire external-bubble motion and haptic preferences into the overlay renderer.
- [x] Hide settings controls whose runtime behavior is not implemented (scheduled triggers/quiet hours, lock-screen request, reduced-motion); preserve stored fields.
- [ ] Run exact-head CI after review fixes (no APK jobs).
- [ ] Physical QA on Huawei MatePad 2023 and a current Android phone remains required before merge.
- [x] Restrict curtain opening to explicitly enabled left/right edge gestures; disable broad drawer swipe recognition.
- [x] Prevent configuration-change/rotation from being treated as app background.
- [x] Make service synchronization re-read durable preferences before start, protecting notification Stop from stale UI snapshots.


## 2026-12-09 — Curtain gesture regression prevention

- [x] Restrict custom curtain pointer handling to enabled physical-edge starts before claiming horizontal gestures.
- [x] Preserve horizontal swipe handling for adhkar cards and other content that starts away from the screen edges.
- [ ] Validate the Compose gesture implementation in exact-head CI.
- [ ] Verify edge gestures versus card swipe/dismiss on Huawei MatePad 2023 and an Android phone, in RTL and with each edge setting independently enabled/disabled.


## 2026-12-09 — Notification/settings state consistency

- [x] Keep the external-bubble settings switch synchronized with notification Stop even if the settings screen remains composed while the app is backgrounded.
- [x] Unregister preference listeners when the settings section is disposed.
- [ ] Validate notification Stop/return-to-settings state on Android 13+ and Huawei MatePad 2023.


## 2026-12-09 — Bubble service recreation resilience

- [x] Promote a recreated service before processing notification Restore/lifecycle commands.
- [x] Do not assume a newly created service has an active Azkar Activity; activity start intents provide the foreground state explicitly.
- [ ] Verify Restore after force-stop/process reclamation and notification interaction on supported Android versions and Huawei firmware.


## 2026-12-09 — Quran ayah display formatting (PR #61)

- [x] Preserve V11 source JSON unchanged.
- [x] Remove presentation-only outer braces from rendered Quranic text, including the case where basmala is a separate leading element.
- [x] Add JVM regression coverage for Al-Falaq (V11 ID 77), An-Nas (V11 ID 78), and generic ayah rendering.
- [ ] Confirm exact-head CI for PR #61.
- [ ] Verify card appearance on Huawei MatePad 2023 and an Android phone, including basmala, verse numbers, RTL alignment, and surah/ayah references.
- [ ] Keep PR Draft until CI and visual acceptance are complete. No APK or merge is claimed.


## 2026-12-09 — Quran ayah display parser boundary (PR #61)

- [x] Confirm the live adhkar card renders the shared presentation model output.
- [x] Limit post-basmala brace cleanup to records with an explicit Quranic reference.
- [x] Add regression coverage preserving literal braces when no Quranic reference exists.
- [ ] Run exact-head CI after the latest branch update.
- [ ] Verify visual output on Huawei MatePad 2023 and an Android phone.
- [ ] Keep PR Draft until CI and visual acceptance are complete; no APK or merge is claimed.


## 2026-12-09 — Quran text source and package sizing

- [x] Select Tanzil Uthmani v1.1 as the verbatim Hafs text source; retain attribution, CC BY 3.0 notice, and source link.
- [x] Record the generated CI artifact and download route: run #1911, artifact ID 16217764820, 308,457 bytes (about 301 KiB / 0.29 MiB for the Actions artifact wrapper; not APK size).
- [x] Document the reproducible official XML download settings and the separately pinned Tanzil metadata v1.0 checksum.
- [ ] Independently verify all 604 ayah/page boundaries against an edition-specific official KFGQPC source. Current comparison reports 56/6,236 ayah-to-page differences and 25/604 page-start differences; do not claim exact printed-Mushaf pagination yet.
- [ ] Configure and verify the separate Ed25519 catalog signing secret, publish the signed catalog/package, and verify the stable HTTPS URLs before setting the app default catalog URL.
- [ ] Verify package download/import/offline reading on Android phone and Huawei MatePad. No APK/device acceptance is implied by the CI artifact.
- Detailed report: `docs/quran/TANZIL_HAFS_TEXT_ADOPTION_2026-12-09.md`.

## 2026-12-09 — V11 import safety and Quran-only routing (updated)

**Status: PR #55 implementation updated and synchronized; exact-head CI running.**

- Final baseline is 288 adhkar / 347 placements / 25 sections / 0 unclassified. Supplemental test merge: 289/348. Source IDs 69 and 196 (duplicate Surah Al-Mulk) and technical ID 260 remain in the original JSON but are excluded from adhkar; Al-Mulk is served by the separate Quran/Mushaf source.
- master_items.groups remains authoritative for membership; by_sheet supplies optional subgroup headings only for unique exact matches. IDs 221/224 stay at the section root; no guessed subgroup labels.
- Import preserves proposed-category markers, blank virtues, similar-but-distinct records, and exact repetition wording.
- First source migration is fail-safe/non-destructive: preserve current, staged and approved packages; create a collision-free immutable source revision; only initialize current when no current package exists.
- Al-Mulk fingerprint matching strips legacy braces and canonical Quranic ornaments, preserving duplicate detection when the V11 source uses the unified ﴿ ﴾ format.
- Exit gates: exact-head CI green; inspect unit-test and lint reports; verify Android SAF import and Al-Mulk launch from Mushaf on physical devices; complete separate Quran/hadith/virtue review. Package remains DRAFT; no APK or device acceptance claimed.


## 2026-12-09 — Unified Quran wrappers in V11

- Integrated the PR #64 presentation rule into the active V11 branch. The canonical Quran wrapper is `﴿ ... ﴾`; ordinary adhkar braces remain untouched.
- Normalized 120 standalone Quranic records plus 24 embedded quotations in composite IDs 190, 240, 252, 261, 262 and 263: 144 pairs across 126 source records.
- Verified that all 291 master rows and all non-text fields remain intact. Source blob SHA: `2d83b10d6f82bab92ed3ace96bf4e5f6e5d9a3ce`.
- CI must validate the combined importer, store-migration and presentation changes before merge. Religious text/virtue verification and physical-device SAF/Mushaf acceptance remain separate gates.


## 2026-12-09 — PR #55 final review refinement

- [x] Preserve current/staged/approved user content during first V11 source migration; allocate immutable revisions without deleting user batches.
- [x] Fix ordinary adhkar literal-brace handling so only Quran-referenced legacy `{ }` wrappers are normalized; add regression tests.
- [x] Lock the V11 import baseline at 288/347/25/0 and explicitly supersede provisional historical counts.
- [x] Remove the unused Release APK workflow dispatch option; Debug-only artifact workflow remains.
- [ ] Wait for exact-head CI on PR #55 to pass all JVM, Android instrumentation compilation, Kotlin and lint tasks.
- [ ] Complete physical-device SAF import validation and independent Quran/hadith/virtue review; the V11 package remains DRAFT.
- [ ] Resolve Debug signing certificate continuity before producing an update APK: current secret certificate `57fd77f3...` differs from installed Build 10 certificate `baf36530...`.


## 2026-12-09 — Preserve exact by_sheet projections

- Synchronized all 638 by_sheet item-text projections with the normalized master_items bodies so subgroup mapping remains exact.
- Validation: 638/638 exact matches, 0 unmatched rows, 0 legacy curly wrappers, 313 canonical Quran wrapper pairs in repeated projections.
- Source blob SHA: `2d83b10d6f82bab92ed3ace96bf4e5f6e5d9a3ce`. No memberships, order, titles or non-text source fields changed.


## V11 encyclopedia + Quran routing — PR #55 merged (2026-12-09)

- [x] Merge PR [#55](https://github.com/Mohammedazizhedia/Azkar/pull/55) into `main` at `b78834b51d60119af6f93d7488744f086f8abed9` (user explicitly authorized full PR merge, including bubble/shared-settings/manifest and prayer-related paths).
- [x] V11 importer regression baseline: 288 records, 347 placements, 25 sections, zero unclassified placements.
- [x] Route duplicate Surah Al-Mulk source rows 69/196 to Quran/Mushaf rather than adhkar import; exclude technical properties row 260.
- [x] Normalize Quranic text wrappers to `﴿ ... ﴾` across master source and all 638 sheet item projections; preserve ordinary literal braces in non-Quran adhkar.
- [x] Add non-destructive content migration/revision protections and regression coverage for existing current/staged/approved content.
- [x] Exact PR-head CI run #48278133672 passed main verification; APK job was skipped for PR event.
- [x] Inspect post-merge workflow behavior: runs #48282560854/#48282655055/#48282663951 were skipped by the workflow's `[build]` push gate; this is not a post-merge test pass.
- [ ] Trigger and review a deliberate main-branch verification run (no APK).
- [ ] Physical Huawei/Samsung SAF import and preservation acceptance; confirm user batches survive and the V11 288/347 baseline is available.
- [ ] Resolve Build 10 signing certificate mismatch via verified, user-approved recovery/migration only; no key replacement or guard bypass. No APK is currently claimed.
- [ ] Complete independent religious source review; keep encyclopedia DRAFT until individually verified.
- [ ] Debug APK only after signing compatibility is proven; no Release APK.


## Post-merge CI gating clarification — 2026-12-09

- The Android workflow's `push` verification job is conditional on `[build]` in the commit message; normal documentation pushes are intentionally skipped. The APK job is separately restricted to manual dispatch with its explicit Debug build input enabled.
- PR #55 exact-head verification run #48278133672 passed. Post-merge `main` verification remains open; no APK should be built until Build 10 certificate compatibility is proven.


## Post-merge main verification — 2026-12-09

- [x] Run deliberate main verification: [Actions #2156 / #48283109163](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48283109163) passed.
- [x] Verify Quran catalog builder/Ed25519 tests and Tanzil offline package generation/validation.
- [x] Verify JVM unit tests, Android test-source compilation, Kotlin compilation, and Debug/Release lint.
- [x] Confirm no APK was produced; the manual Debug build job remained skipped.
- [ ] Triage non-blocking compiler warnings: unchecked generic casts in experience preferences; nullable JSONArray access in import test; deprecated Android/Compose APIs.
- [ ] Update GitHub Actions dependencies for Node 24-compatible action versions and setup-java v5.
- [ ] Resolve installed Build 10 signing certificate mismatch before any update-compatible Debug APK.
- [ ] Complete SAF import/preservation and visual/behavioral QA on Huawei MatePad 2023 and Samsung S25 Ultra.
- [ ] Finish independent Quran/hadith/virtue review; keep V11 DRAFT until approved.


## Stable Debug signing key — clean-install baseline approved (2026-12-09)

- [x] User approved a one-time clean install for the next Debug APK instead of updating the currently installed Build 10.
- [x] Keep the existing four GitHub signing secrets unchanged; pin the current certificate SHA-256 `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`.
- [x] Align `docs/INSTALLED_DEBUG_CERT_SHA256` with the canonical pinned certificate so the existing build guard accepts the approved clean-install baseline.
- [ ] Manually run the Android workflow with `build_debug_apk=true`; verify artifact signature, package identity, version metadata and APK checksum before delivery.
- [ ] Preserve this exact signing certificate for every subsequent Debug build; any future key rotation requires explicit user approval and a documented migration plan.
- [ ] Warn before uninstall: app-local data may be erased unless backed up. No Release APK.


## Quran.ws Mushaf integration — first slice (2026-12-09)

- [x] Add Quran.ws Hafs text adapter on a feature branch, with 604-page bounds and sample source tests.
- [x] Add a Compose host for the QVP Android page renderer; caller must supply bytes only after package integrity verification.
- [x] Record Quran.ws/KFGQPC licensing and provenance boundaries.
- [ ] Exact-head CI: dependency resolution, Kotlin compilation, JVM tests and lint.
- [ ] Pin and verify an immutable QVP page-data release and its manifest hashes.
- [ ] Implement a separate signed `madinah_pages` store/installer; never reuse the single-slot `quran_text` installer.
- [ ] Wire the existing reader and Daily Plan navigation to verified installed QVP pages; retain Tanzil as a separately identified text source until comparison/decision is complete.
- [ ] Verify 604-page coverage, atlas/ayah mapping, offline reading, lifecycle and visual parity on Huawei MatePad 2023 and Android phone.
- Details: `docs/quran/QURAN_WS_INTEGRATION.md`. No APK or merge is claimed.


## Quran.ws QVP page store and data integrity gate (2026-12-09)

- [x] Add read-only `QuranWsPageStore` with QVP1 header/page-number checks.
- [x] Add unit tests for page-store bounds, magic/version and filename/header consistency.
- [x] Expand Hafs text tests to cover all 604 pages and the sum of all 114 surah ayah counts.
- [x] Add a CI script for the pinned `data-v0.7.0` release: archive SHA/size, tar safety, VERSION.json hashes, page headers, sidecars and atlas/surah assets.
- [ ] Reopen PR to run exact-head CI on the final AAR download task and QVP package verifier.
- [ ] Implement separate signed `madinah_pages` store/installer and connect it to `QuranWsPageStore`.
- [ ] Wire QVP surface into existing reader with saved page position, word/ayah navigation and Daily Plan deep links.
- [ ] Verify page renderer and offline operation on Huawei MatePad 2023 and Android phone.


## Quran.ws Mushaf foundation — 2026-12-09

- [x] Merge Quran.ws Hafs text/QVP renderer foundation (PR #67; merge commit `3ee1dd2fceeaa6e3980c4687937709ba1ae5e172`). Exact-head CI #48318643211 passed Kotlin/unit tests, Android test-source compilation, lint, and pinned 604-page source archive validation; APK job skipped.
- [ ] Complete secure Madinah pages installer (PR #69, clean six-file delta; exact-head CI pending).
- [ ] Run exact page-sidecar identity reconciliation against all 604 actual upstream sidecars before enabling word taps.
- [ ] Add signed `madinah_pages` catalog publication and a separate TAR.GZ download worker; do not reuse the Tanzil `quran_text` ZIP path.
- [ ] Route installed QVP pages into the existing Quran reader while preserving bookmarks, reading progress and Daily Plan links.
- [ ] Perform offline, RTL, scaling, swipe and word-tap acceptance on Huawei MatePad 2023 and an Android phone.
- No APK was built from PR #67; version/build/package identity and signing key were not changed.


## Quran.ws Madinah installer — merged and CI-verified (2026-12-09)

- [x] Merge secure Quran.ws Madinah TAR.GZ installer (PR #69; squash commit `3f6eed072a3b8d550313da894328013fe778315b`).
- [x] Exact-head CI #48324057139 passed archive validation, unit tests, Debug/Release Kotlin compilation, Android test-source compilation and Debug/Release lint.
- [x] Verify all 604 actual upstream word sidecars against Quran.ws Hafs page allocations; test report confirms `reconcilesAll604RealReleaseWordSidecarsAgainstHafsPageIdentitiesWhenCiArchiveIsAvailable` passed.
- [x] Verify synthetic installer success and rejection of incorrect publisher digest.
- [ ] Publish a signed `madinah_pages` catalog entry using the separate Ed25519 catalog signing key; do not request or reuse Android APK signing secrets.
- [ ] Add a dedicated HTTPS/redirect-restricted TAR.GZ downloader and worker that validates signed catalog package identity/version/size/SHA and invokes the installer. Keep Tanzil `quran_text` ZIP handling unchanged.
- [ ] Connect installed QVP pages to the existing reader, preserving bookmarks, reading position, ayah/word navigation and Daily Plan deep links.
- [ ] Perform offline, RTL, scaling, swipe, word-tap, lifecycle and update acceptance on Huawei MatePad 2023 and an Android phone.
- No APK was built by PR #69 CI. Stable Debug certificate, package ID, version/build and Release configuration were not changed.


## Quran signed catalog publication — 2026-12-10

- [x] Merge dedicated Ed25519 key rotation PR #85: commit `1ce87f93673277fe87e2071290544249231dff1c`.
- [x] Exact-head CI run #2329 passed all verification jobs (Kotlin/tests/lint, catalog signature tests, Quran.ws pinned archive, Tanzil package, stable Debug certificate check); APK job skipped.
- [x] User confirmed adding `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64` to repository Actions secrets.
- [ ] Manually dispatch “Publish signed Quran content catalog (no APK)” on `main` with `publish_catalog=true`. Connector has no workflow-dispatch action; user must start this run in GitHub Actions.
- [ ] Verify `quran-content/catalog.json`, `catalog.json.sig`, and raw URL; currently branch and both files return 404.
- [ ] After publication, verify Download Center signature/catalog listing, then arrange Debug APK and device/offline acceptance. No APK or device test is claimed.



## 2026-12-10 — Quran catalog publication completed

- [x] Merge publisher and reader/catalog integration work (PR #83 and PR #85; see `PROJECT_STATE.md`).
- [x] Configure the dedicated Ed25519 publisher secret without exposing its value in chat.
- [x] Run the manual publisher workflow on `main`: [Actions run #48434660875](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48434660875) — success.
- [x] Verify `quran-content` branch and published catalog, signature, checksum and Tanzil ZIP.
- [ ] Verify Download Center catalog retrieval and Ed25519 signature acceptance in the app.
- [ ] Download/install the Tanzil and Madinah page packages and verify offline reading on Huawei MatePad 2023 and an Android phone.
- [ ] Build a Debug APK only after the app-side checks are ready and the user requests a build; no Release output.

 
## Bubble consolidation follow-up (2026-12-10)
- [x] Create a fresh integration branch from current main.
- [x] Transfer the bubble reading pause/speed control, saved palette/opacity rendering, and outside-app blank-text recovery into the new branch.
- [x] Preserve unrelated current-main commits and Quran catalog public-key update.
- [ ] Review final diff against current main and confirm only intended source/docs paths changed.
- [ ] Run exact-head CI (Kotlin/unit tests, Android test compilation, lint, and applicable quality checks).
- [ ] Produce Debug APK only after CI passes; verify package/version/build and stable Debug signing.
- [ ] Device-test speed 15/45/180 seconds, pause/resume while reading, all palettes, opacity endpoints, and external overlay lifecycle on phone and Huawei MatePad 2023.
- [ ] Merge the consolidated PR to main only after checks and user acceptance.
- [ ] Only after verifying the merge, close superseded PRs #84/#86 and delete their old branches if safe.


## Side curtain integration after PR #87 (2026-12-10)
- [x] Preserve PR #87 bubble rise default (45 seconds) and supported range (15–180 seconds) in the shared domain model, preferences repository, and settings UI.
- [x] Preserve #87 Lavender palette and rise-duration regression tests while retaining #88 curtain defaults (72% width, 18dp icons) and `CurtainOrder.moveBefore`.
- [ ] Confirm synchronized branch diff contains only intended curtain code/docs plus the four shared preference/settings/test files.
- [ ] Run exact-head no-APK CI on the synchronized PR #88 head.
- [ ] Keep PR #88 Draft; do not merge without explicit user authorization and successful CI.
- [ ] Complete drag/drop, RTL, accessibility, persistence and edge-scroll acceptance on Android phone and Huawei MatePad 2023. No APK unless separately authorized.


## Daily Plan / prayer selective integration — current gate (2026-12-10)

- [x] Create a clean integration branch from post-PR #88 main.
- [x] Reconcile latest main documentation changes without overwriting the Daily Plan code port.
- [x] Port grouped Morning/Evening/Sleep routines, shared canonical Dhikr progress, target-change synchronization, copy-to-tomorrow, closure snapshots, session hide/undo, and missed-task ordering.
- [x] Port deferred Daily Plan and prayer follow-up reminders with bounded replay windows and state revalidation.
- [x] Port detailed missed-prayer history and collapsible per-prayer accountability branches.
- [x] Route a Daily Plan prayer task to its matching prayer branch; preserve the existing Quran reader route unchanged.
- [x] Correct the two invalid synthetic-time test fixtures from PR #80.
- [ ] Run exact-head CI on the integration PR; investigate and fix any failures.
- [ ] Review all diffs against current main, including the three intentionally skipped PR #80 curtain-overlap hunks.
- [ ] After CI succeeds, request user review/approval before merge. No APK unless separately authorized; device acceptance remains a later step.


## Daily Plan / prayer selective integration from PR #80 — 2026-12-10

- [x] Create a clean integration branch from the post-PR #88 mainline; preserve the original PR #80 branch untouched.
- [x] Selectively port reminder replay, grouped routines/progress, closure snapshots, session visibility/undo, prayer automation/accountability, and associated tests.
- [x] Route a prayer task to the matching Fajr/Dhuhr/Asr/Maghrib/Isha accountability row.
- [x] Correct the two invalid negative-time test fixtures without weakening production guards.
- [x] Synchronize latest main documentation checkpoint.
- [ ] Run exact-head GitHub Actions CI and inspect every job/log.
- [ ] Resolve all CI/compiler/lint issues; perform final diff review.
- [ ] Merge only after successful checks and explicit user approval.
- [ ] Physical-device acceptance on Huawei MatePad 2023 and Android phone remains separate; no APK build unless explicitly requested (Debug only).

### Latest completed audit batch — 2026-12-11
- [x] Inspect baseline V1 content models, codec, runtime validator, published JSON Schema, JSON/XLSX importers, selected-record exporter, custom-group repository, and personalization repository.
- [x] Record V1 compatibility invariants and user-data ownership boundaries in `docs/rebuild/CONTENT_V1_CONTRACT_AUDIT_2026-12-11.md`.
- [x] Identify the selected-record JSON export vs full-package backup contract gap.
- [ ] Map all importer/exporter call sites and preference-key readers/writers; build migration fixtures and validator parity tests.
- [ ] Complete V2 schema semantic validation before approving implementation.



## Mandatory Architecture & Optimization Gate — 2026-12-11

- [x] Publish `docs/rebuild/ARCHITECTURE_OPTIMIZATION_STANDARD.md` as the mandatory cross-workstream review contract.
- [ ] Establish reproducible baseline measurements on representative phone/tablet hardware before setting numeric performance budgets.
- [ ] Apply the gate to every candidate before migration: architecture ownership, threading/lifecycle, memory/CPU/battery, storage/network, security, accessibility, RTL/LTR, compatibility and functional parity.
- [ ] Add architecture-boundary tests and performance regression checks as the clean skeleton is created.
- [ ] Record before/after evidence for material optimizations; do not mark code changes complete from design review alone.

**Execution rule:** no workstream is exempt. MainActivity decomposition, prayer, Quran, Daily Plan, adhkar/content, widgets, settings, import/export, sync and platform adapters must pass the same applicable gates. No build/APK work until separately authorized; Debug only if later authorized, never Release by default.


## Clean rebuild execution — 2026-12-11

- [x] Create Kotlin/JVM `:core-domain` and migrate the V1 content domain with pure tests (commit `d8a78eced7e73c3f3b952bccebf734ccaf02bdf0`).
- [x] Migrate Daily Plan engine, custom user-group domain, Quran package/Wird models and engines, and platform-neutral app settings contracts with their pure tests (commits recorded in branch history through `1d36c7a75996c7adb7c80882a988b6cb8bfde1b0`).
- [x] Migrate prayer accountability/bundles/dashboard data, prayer-time and Qibla calculators, and Arabic/Hijri dashboard date formatting with corresponding tests (commits `4310b781`, `685b152e`, `ca1e76d7`).
- [ ] Verify exact-head CI for `ca1e76d7700e97007a31618d0b5dda5c0f3d8666`; do not accept cancelled/superseded-head runs as evidence.
- [ ] Inspect and migrate the next pure domain slices only after dependency, Android-boundary, call-site and test review.
- [ ] Complete app integration, behavior parity, security, performance, accessibility, RTL/LTR and phone/tablet acceptance before any merge or archive cleanup.
- Current module count: 15 production Kotlin files + 15 Kotlin test files; this is not a completion percentage. No APK or Release artifact was produced.


## Clean rebuild — additional domain extraction (2026-12-11)

- [x] Extract saved-prayer-location validation into `:core-domain` and add focused boundary tests (commit `821f6c82`).
- [x] Extract widget configuration and user-owned widget-content contracts with existing regression tests (commit `91e37c73`).
- [x] Preserve Android AppWidget providers, rendering, scheduling, persistence adapters and location acquisition in `:androidApp`.
- [x] Record current module inventory: 18 production Kotlin files + 18 Kotlin test files.
- [ ] Verify exact-head CI on the latest branch head; prior cancelled or superseded runs do not count.
- [ ] Continue domain/data separation only after the exact-head compile/test/lint result and dependency review.


## Clean rebuild execution — additional domain slices

- [x] Extract counter/repetition rules and analytics with unit tests.
- [x] Extract Islamic calendar domain engine with tests.
- [x] Extract focus-session state and summary contracts with tests.
- [x] Extract smart suggestion and reversible visibility history policies with tests.
- [x] Extract bubble experience preferences, selection and activation policies with tests.
- [x] Extract content import-format detection, integrity reporting, package diff/merge and strict UTF-8 decoding.
- [x] Keep importer adapters and asset-dependent integration tests in Android layer.
- Current `:core-domain` inventory: 32 production Kotlin files + 32 Kotlin test files.
- [ ] Exact-head CI, Android integration and device acceptance remain pending.


## Prayer dashboard — latest source integration and CI checkpoint (2026-12-11)

- [x] Compare the active rebuild prayer screen with the newest reviewed prayer branch chain (#99/#110/#111/#112).
- [x] Transfer the latest dashboard refresh/countdown implementation, time resolver, expandable header and refresh-policy regression test.
- [x] Preserve the rebuild smart-cast correction across the extracted module boundary.
- [x] Exact-head CI run `48841446040` passed the Kotlin/tests/lint/Quran-source validation job and stable Debug-keystore verification.
- [x] Confirm the Debug APK job was skipped; no APK or Release artifact was produced.
- [ ] Complete phone/tablet runtime verification for countdown, midnight rollover, timezone/location changes, manual/calculated schedules, iqama and notifications.
- [ ] Recheck settings/data parity and all PR changes before any merge; PR #124 remains Draft/open and main remains unchanged.

**Verified branch head:** `9f138d38dd8833725ad833798fcc8557f6f99b03`. CI success does not substitute for device acceptance or full application acceptance.


## Quran ayah contracts — selective domain migration (2026-12-11)
- Moved `QuranAyahReflection.kt` and `QuranWordMeaning.kt` with their existing JVM unit tests into `:core-domain`.
- Both production/test pairs were SHA-identical to immutable `main@189c471dcf6932bc8c57a896dddc6657093b8651` before transfer; package names and APIs remain unchanged.
- Kept `SharedPreferencesQuranAyahReflectionRepository`, Android reader/rendering, and persistence untouched in `:androidApp`.
- No Quran text, translation, license metadata, bookmarks, reflections, settings, or user data were changed.
- Exact-head CI is required before accepting the migration; no APK or Release artifact is produced.

- Next: exact-head CI for this migration, then review the remaining Quran/settings/data contracts and importer/exporter call sites. Device-level prayer acceptance remains a separate gate.


## Quran offline package model and validation tests (2026-12-11)
- Moved `QuranOfflinePackage.kt` and its existing `QuranOfflinePackageTest.kt` into `:core-domain` without content changes; both source files were SHA-identical to immutable `main` before transfer.
- The package contract now sits beside the already-migrated Quran package manifest/ayah models and Quran word-meaning/share contracts. It validates full 114-surah/6,236-ayah distribution, all 604 Madinah pages, 30 Juz, 240 Hizb quarters, exact word offsets, Tajweed ranges and licensed translation coverage.
- Android Quran package installation/storage, readers, renderers and persisted user settings remain in `:androidApp`; no installed Quran data or user state was modified.
- Exact-head CI for this additional migration is pending; no APK or Release artifact is produced.

- After the Quran ayah contracts, migrate the pure offline-package validator and its existing tests. Run exact-head CI before acceptance.


## Azkar count rules and Hijri occasion domain migration (2026-12-11)

| Source group | Origin | Technical/integration review | Disposition | Evidence |
|---|---|---|---|---|
| Ijtihadi count rule engine + 13 unit tests | PR #103 head 810cdc0c17d3d1bbddc9a94e7254c6b64accde97 | Pure Kotlin/JVM; placement override > most-specific matching rule > explicit legacy source-file ijtihadi count > source count; rules match immutable source count; disabled rules ignored; conflicting equal-scope rules rejected. | MIGRATED to core-domain; app persistence/UI remain Android-owned. | Exact-head CI pending. |
| Hijri occasion matcher/resolver + tests | PR #103 head 810cdc0c17d3d1bbddc9a94e7254c6b64accde97 | Pure Kotlin/JVM; explicit structured triggers only; uses existing IslamicCalendarEngine and content trigger contracts; bounded 1..366 day window and -2..+2 offset. | MIGRATED to core-domain; Android occasion screen and preferences remain app-owned. | Exact-head CI pending. |

Current prepared core-domain inventory: 39 production Kotlin files + 38 Kotlin test files. This is a file count, not a feature-completion percentage. No user data, persistence keys, app identity, version, signing configuration, or APK outputs were changed.


## V1 contract repair — exact-head CI passed (2026-12-11)

- [x] Repair the migrated placement occasion-trigger model/codec/validator/schema wiring.
- [x] Restore the pure IslamicCalendarEngine.dayFor API required by the occurrence resolver.
- [x] Exact-head run [48858276681](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48858276681) passed unit tests, Android test compilation, Debug/Release Kotlin compilation, Debug/Release Lint, Quran source validation, and stable Debug signing-key verification.
- [x] Confirm Debug APK job skipped; no APK or Release artifact produced.
- [ ] Run exact-head CI for follow-up commit 9ff34003229dcd597b07ba2aabc271e606d5f9da (V1 codec round-trip test + nullable occasionTriggers schema parity).
- [ ] Continue the independent user-owned hierarchical dhikr-group model and placement-operation hardening; preserve legacy preference keys and user progress.
- [ ] Device acceptance remains pending; no merge or main-branch update.


## Dhikr encyclopedia management — placement-domain staging (2026-12-11)

- [x] Separate source-owned taxonomy model from user-owned collections at the domain boundary.
- [x] Support empty source sections/subgroups and validate parent ownership and sibling order.
- [x] Rebuild placement move/copy with canonical destination titles, duplicate checks, stable move identity, and new copy identity.
- [x] Add tests for ordering, hierarchy, duplicate membership, move/copy semantics, and legacy unsectioned placements.
- [ ] Run exact-head CI on work/dhikr-placement-domain-2026-12-11 before promotion to the rebuild branch.
- [ ] Design and test user-owned hierarchical group model and lossless migration from custom_dhikr_groups_v1 without clearing legacy storage.
- [ ] Integrate management operations with repositories/UI only after domain and persistence tests pass.


## User-owned hierarchical dhikr groups — staging (2026-12-11)

- [x] Keep the legacy CustomDhikrGroup model and V1 repository intact as a read/migration source.
- [x] Add a separate user-owned hierarchy supporting empty root groups and subgroups.
- [x] Add validation and operations for create, rename, sibling reorder, subgroup reparent, membership add/remove/move, and explicit subtree deletion.
- [x] Add strict V2 JSON encode/decode and lossless in-memory migration from legacy V1 records.
- [x] Add SharedPreferences V2 adapter with atomic V2 + flattened V1 compatibility writes and corrupt-V2 fail-safe behavior.
- [x] Add domain and Android storage tests.
- [ ] Exact-head CI for work/dhikr-placement-domain-2026-12-11.
- [ ] Wire repository into dependency injection and management UI only after CI passes; preserve progress keyed by Dhikr/placement IDs.
- [ ] Verify migration against real device preference data using a backup/read-only inspection before any write rollout.


## User-group downgrade conflict protection — 2026-12-11
- [x] Confirm exact-head CI for pre-protection head 43780be1918f71f456c2879fe60dfd70896b35ed passed (run 48862715096); APK job skipped.
- [x] Record SHA-256 of the exact V1 compatibility projection in the same atomic save as V2 and V1.
- [x] Fail closed on V1 mismatch, missing V1, or missing fingerprint; do not choose either version or overwrite stored values automatically.
- [x] Add Android regression tests for changed V1, missing fingerprint, unchanged V1, and corrupt V2.
- [ ] Exact-head CI for this protection commit.
- [ ] Only after green CI: map Compose/navigation/state ownership and integrate hierarchical group management into the existing UI.
- [ ] Keep device migration read-only until a backup-backed reconciliation plan is reviewed.


## Hierarchical user-group command layer — 2026-12-11
- [x] Add platform-neutral controller facade for all group and membership commands.
- [x] Add controller regression tests for successful and rejected commands.
- [ ] Validate this commit in exact-head CI.
- [ ] Migrate both V1 call sites in MainActivity in one coordinated change; no mixed V1/V2 writes.
- [ ] Render root/subgroup hierarchy, collapse/expand, subgroup create/rename/reparent, member add/remove/move, and sibling ordering.


## Immediate next batch — unified hierarchical user-group UI (2026-12-11)
- [x] Exact-head CI for controller commit 41d7f2c6cd7169e114b12af148fb4b9c882cb08f passed (run 48878583446); APK job skipped.
- [x] Audit both MainActivity V1 state owners and direct mutation callsites.
- [ ] Introduce one V2-backed UI state/controller instance for all user-group screens.
- [ ] Convert batch selection to support root and subgroup selection and resolve membership from the tree.
- [ ] Convert Settings management to hierarchical root/subgroup cards with expand/collapse, create, rename, reorder, reparent, member add/remove/move and guarded subtree deletion.
- [ ] Ensure every legacy V1 write path is removed or routed through the V2 controller in the same commit.
- [ ] Add tests for legacy migration fidelity and selection across root/subgroup groups.
- [ ] Only after exact-head CI, prepare backup-backed read-only device migration inspection; no writes until separately approved.


## Hierarchical group selection — next implementation slice
- [x] Define V2 tree-aware selection semantics for root and subgroup selections.
- [x] Cover stable ID de-duplication and empty-group behavior with unit tests.
- [ ] Replace V1 selection resolver and selection state with the V2 tree resolver.
- [ ] Convert settings management and every mutation callsite in the same UI integration batch.


## Hierarchical user-group selection — exact-head verification (2026-12-12)

- [x] V2 root/subgroup selection resolver and four focused tests committed at `cfac882e614f1b144397ea96d50ddb51fdfa1f26`.
- [x] Exact-head CI run [48889416568](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48889416568) passed Kotlin/tests, Android test compilation, Kotlin compilation, Lint, Quran source checks and stable Debug-keystore verification.
- [x] APK job skipped; no APK/Release output.
- [ ] Integrate the resolver into batch selection and migrate Settings management plus every legacy V1 mutation callsite together.
- [ ] Add hierarchy UI and verify accessibility, RTL, phone/tablet layouts and persistence recovery before device rollout.


## Exact-head CI checkpoint and UI integration gate — 2026-12-12
- [x] Exact-head run [48891240600](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48891240600) passed on `f7dd752996d0d55c09bf7f7bf73e435a3112cd85`.
- [x] Kotlin/unit tests, Android test compilation, Kotlin compilation, Lint, Quran source validation, and stable Debug-keystore verification passed.
- [x] APK job skipped; no APK or Release output.
- [x] Reconfirm both V1-backed UI flows and direct mutation callsites in MainActivity.
- [ ] Replace both flows together with one V2 repository/controller state source.
- [ ] Build root/subgroup expand-collapse management, create/rename/reorder/reparent, membership add/remove/move, and explicit subtree deletion.
- [ ] Convert batch selection to `UserDhikrGroupTreeSelection`; root selection includes direct and subgroup members, subgroup selection remains scoped.
- [ ] Test legacy V1 import fidelity, selection semantics, UI state, RTL, responsive layouts, and exact-head CI.
- [ ] Keep device migration read-only and backup-backed; no writes until separately approved.


## Approved single-owner feature architecture (2026-12-12)
- [x] Approve one canonical owner per feature capability.
- [x] Assign Settings → Dhikr Management as the sole owner of user-group mutations.
- [x] Keep selection UI focused on browsing/expand-collapse/selection with a lightweight manager shortcut.
- [x] Keep counter/focus UI focused on counting/progress; management shortcuts route to the canonical destination.
- [ ] Convert both V1-backed MainActivity flows together to one V2 repository/controller state source.
- [ ] Implement the lazy manager, hierarchy-aware selector, and targeted state refresh; remove duplicate editor/order/delete controls from selection.
- [ ] Test no mixed V1/V2 writes, root/subgroup selection, empty groups, stable IDs/progress, RTL, responsive layouts and navigation.
- [ ] Profile recomposition, memory, navigation latency and large-list scrolling before asserting optimization gains.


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

 
## Current execution priorities — 2026-12-12

- [x] V2 user-group management and read-only hierarchy selection integrated together; legacy V1 MainActivity mutation paths removed.
- [x] Exact-head CI and update-compatible Debug APK succeeded on head `1a95973cbccd7d2875b1d3ac6fd06e526f737502`, run [48954485235](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48954485235).
- [x] Confirm signed Quran catalog publication and Download Center → WorkManager wiring.
- [ ] Diagnose Quran download on device with detailed state/error output; test metered/unmetered policy, redirects, resume, checksum, atomic install, and offline reader load.
- [ ] Add automated tests for Quran download HTTP behavior and failure/retry paths; source-package validation is not runtime download acceptance.
- [ ] Redesign prayer dashboard visibly: compact cards, reduced wasted margins, clear next-prayer hierarchy, responsive phone/tablet layout; preserve prayer calculations and automation.
- [ ] Add prayer UI/regression checks for countdown rollover, location/time-zone changes, alarms, RTL, accessibility and screen density.
- [ ] Device acceptance on Huawei MatePad 2023 and an Android phone remains pending; keep device data untouched until backup-backed migration approval.

 
## New high-priority regression — Quran update-in-place — 2026-12-12

- [x] User confirmed both Quran packages download after a clean install.
- [ ] Reproduce the failure specifically when updating over an existing installation while preserving app data.
- [ ] Inspect WorkManager unique work / stale terminal work, persisted download records, package metadata and destination paths, and storage migration.
- [ ] Add regression coverage for upgrade from prior app state, retry/re-enqueue, and already-installed package reconciliation.
- [ ] Never use uninstall/reinstall as a diagnostic workaround; it risks user data.

## Quran update-in-place regression — remediation batch (2026-12-12)

- [x] Distinguish genuinely RUNNING work from persisted ENQUEUED/BLOCKED requests in the Download Center.
- [x] Expose explicit restart for queued/blocked requests; enqueue with REPLACE only after the user selects restart.
- [x] Add unit tests for WorkManager state classification.
- [ ] Exact-head CI: Kotlin compilation, unit tests, lint and Debug APK signing verification.
- [ ] Device test updating over the installed version while preserving data; verify both Quran packages download and open offline.
- [ ] Continue investigating partial-file reconciliation, package install metadata and worker failure diagnostics; this mitigation alone does not prove the root cause.

## Quran recovery and prayer compact UI (2026-12-12)

- [x] Fix helper import reported by Kotlin compilation.
- [x] Keep normal download enqueue idempotent with KEEP; use REPLACE only for explicit restart of queued/blocked work.
- [x] Compact the next-prayer countdown card without changing calculation, schedule, reminder, or location logic.
- [ ] Verify latest branch head with Kotlin compilation, unit tests and lint.
- [ ] Run update-over-existing device test with preserved app data and verify both Quran packages offline.
- [ ] Continue prayer dashboard redesign beyond the countdown card; device screenshots and responsive phone/tablet review still required.


## Prayer timetable consistency — follow-up batch (2026-12-12)

- [x] Verify the previous latest-head build and stable Debug signature: workflow #2761 passed and uploaded `azkar-debug-apk-2761`.
- [x] Replace the Settings → Prayer duplicate schedule calculation with the shared `prayerTimesFor` resolver.
- [x] Add unit tests for manual and calculated schedules through the shared resolver.
- [ ] Run exact-head CI for the two follow-up commits; the earlier successful workflow predates them.
- [ ] Extract the prayer settings UI from `MainActivity` only after mapping its state, callbacks, repositories and navigation contracts.
- [ ] Complete a source/version comparison of all prayer screen, settings, calculation, automation, adhan and qibla files before declaring prayer migration complete.
- [ ] Verify prayer screen/settings parity and Quran update-over-existing behavior on the tablet without uninstalling or clearing app data.


## Prayer automation responsibility split — 2026-12-12

- [x] Move Android-independent prayer automation models and rules into `:core-domain`.
- [x] Move pure JVM tests alongside the domain implementation.
- [x] Keep SharedPreferences migration, alarms, notifications, receivers and DND in the Android module.
- [ ] Validate the exact migration commit with Kotlin/JVM tests, Android test compilation and lint (no APK).
- [ ] Continue extracting prayer settings UI from `MainActivity` after this boundary is validated.
- [ ] Complete prayer source/version provenance and device acceptance before marking prayer migration complete.

## Prayer automation extraction — verification update (2026-12-12)

- [x] Validate the pure prayer automation domain extraction on exact migration commit `3db1cf0` (workflow #2766).
- [x] Validate current branch head `8597a44` (workflow #2769); APK job correctly skipped under manual-only policy.
- [ ] Extract the Prayer settings section from `SettingsDialog` after mapping clock lifecycle, time-zone date selection, shared resolver, repository/error states and navigation callbacks.
- [ ] Complete prayer file provenance/version comparison across dashboard, settings, calculations, automation, Adhan playback and Qibla.
- [ ] Verify prayer behavior and RTL/accessibility on the Huawei tablet and Android phone.
- [ ] Reproduce Quran update-over-existing behavior without uninstalling or clearing app data.



## 2026-12-12 — Current migration checkpoint

- [x] Coordinated custom-group V2 UI migration in both Settings and batch-selection flows; no V1 custom-group repository/selection references remain in `MainActivity.kt`.
- [x] Exact-head CI on `f56f28a` passed: Kotlin/tests, Android test compilation, Kotlin compilation, Lint, Quran source validation and stable Debug signing verification.
- [ ] Phone/tablet acceptance for hierarchical groups, drag/reorder, subgroup selection, RTL, accessibility and state refresh.
- [ ] Backup-first review and user-approved on-device migration; no device data has been changed.
- [ ] Quran update-over-existing-install acceptance with app data preserved.
- [ ] Prayer dashboard visual redesign and device checks; only the countdown card has a compacting pass.
- [ ] Complete design review and merge of the accepted Figma/Canva decisions into Compose before requesting a new APK.
- [ ] Debug APK remains manual-only; CI run 48999526225 skipped APK assembly and created no APK.


## Quran package install crash-recovery follow-up — 2026-12-12

- [x] Add recovery for interrupted text-package replacement when the previous package was renamed to `.bak` but staging was not promoted before process death.
- [x] Define deterministic handling for active + backup, backup-only, staging + backup, and corrupt-active + valid-backup states; staging is never promoted by recovery alone.
- [x] Add JVM regression tests for backup-only, active + backup, corrupt-active + valid-backup, and invalid active/backup with a valid staging file.
- [x] Ensure explicit package removal also deletes backup/staging files so recovery cannot resurrect a deliberately removed package.
- [x] Exact-head CI passed on `14d4a710` (workflow #49019065891), including Kotlin/unit tests, Android test compilation, compilation, lint, Quran source validation and stable Debug signing verification.
- [ ] Re-run exact-head CI after the fifth staging + backup regression test (`73811d7`); do not treat the earlier green run as validation of this additional test.
- [ ] Verify both Quran package families independently; this finding concerns the text-package repository and does not establish the cause of the two-package update issue.
- [ ] Keep the update-over-existing device test open until both packages download and open offline with user data preserved.


- [ ] Verify the text-package recovery path on-device and separately test both Quran package families during update-over-existing while preserving app data. The text-package recovery patch is not evidence that the two-package download regression is fixed.


## Quran.ws page package crash recovery — 2026-12-12

- [x] Add deterministic discovery of interrupted page-package backup/staging directories.
- [x] Restore only a backup whose manifest, complete file inventory, internal hashes and 604-page QVP inventory validate.
- [x] Invoke recovery from the page reader when a backup candidate exists; normal reads with no backup do not trigger full-package verification.
- [x] Add four recovery tests, including the reader-triggered backup-only restoration path.
- [ ] Run exact-head CI for both Quran recovery suites and the QVP installer changes; current head `055b3fe` is pending verification.
- [ ] Verify update-over-existing on device for the text ZIP and QVP page packages independently, preserving all app data.


- [x] Serialize QVP package recovery across concurrent readers.
- [x] Add concurrent-reader recovery regression coverage.
- [ ] Verify latest code head `0487673e` with exact-head CI (Kotlin/unit tests, Android compilation, lint and Quran source checks).


## 2026-12-13 — QVP page read/install race closure

- [x] Make QVP page reads share the installer's process-wide package lock across path resolution, file read and header validation.
- [x] Add a deterministic latch-based regression test for reader blocking during the package-lock critical section.
- [ ] Obtain exact-head CI for `1b5d3978bc15d61f5f0c95bb9563b1ac96725708`; workflow #2802 passed on parent `b817793` only.
- [ ] After exact-head validation, manually dispatch the Debug-only APK workflow and verify the uploaded artifact.
- [ ] Install/update-test the Debug APK on the Huawei MatePad with existing app data preserved; verify Quran offline pages and prayer flows.


## Latest verified checkpoint — 2026-12-13

- [x] Exact-head workflow #2810 passed on commit `42bc5ec978c7e95c18d426169bd34b7593621cba`; see [Actions run](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49081892132).
- [x] Debug APK artifact `azkar-debug-apk-2810` built and its application ID, version/build, APK SHA-256 and pinned signing certificate were inspected.
- [ ] Device installation/update test with existing app data preserved; no physical-device acceptance is inferred from CI.
- [ ] Remaining end-to-end Quran, prayer, import/backup, accessibility/RTL, responsive layout and full feature-parity gates remain open.
- PR #124 is still Draft/open; `main` is unchanged; no Release build was produced.

## New acceptance gate — Quran reader and settings feedback (2026-12-13)
- User-tested Debug Build 10 and reported five blockers: unreadable dark-mode Mushaf contrast, incomplete Mushaf formatting, no usable tafsir/word-meaning downloads or search, missing horizontal page-swipe navigation, and app closure when saving settings.
- Tracked as GitHub Issue [#125](https://github.com/Mohammedazizhedia/Azkar/issues/125). These are release-blocking acceptance items, not cosmetic polish.
- Initial code review confirms the reader has no page-swipe gesture; tafsir selection is a placeholder until licensed tafsir is installed; current signed catalog enables Quran text and Madinah page artwork, not tafsir/word-meaning datasets.
- Required order: reproduce/repair contrast and settings crash; implement RTL page gestures with tests; finish layout; design separate licensed content delivery/search for tafsir and word meanings. Do not advertise missing content as downloadable.
- No source changes, device crash reproduction, new APK, merge, or acceptance is claimed in this checkpoint.


## Main Settings save stability — 2026-12-13
- [x] Move typed app-settings persistence off the Compose main thread and serialize consecutive snapshots (`e78dcce9b6a189ff2f318dbab12a435225a1fa09`).
- [ ] Verify the change on exact-head CI and add/extend regression coverage for rapid consecutive settings saves.
- [ ] Reproduce the reported closure on the target device and inspect Logcat/ANR evidence; do not mark the crash fixed based only on the asynchronous persistence change.
- [ ] Keep existing preferences, target counts, and progress unchanged; no data reset or package/signing change.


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


## Current closed task — Main Settings stability (2026-12-13)
- **State:** Verify (not Done). Keep this as one end-to-end task, not separate microtasks.
- **Patch/Test complete:** Settings persistence and Daily Plan writes/scheduling moved off the UI thread; global/category target calculations are backgrounded and serialized; eight regression tests cover precedence, progress preservation, completion reconciliation and a 10,000-item list.
- **CI:** Exact-head workflow #2829 passed for `c0c498bc94383a0887b71b1e1cd10829f756d94c`: [Actions](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49111722291).
- **Remaining acceptance gate:** User-device reproduction and Logcat/ANR review. No APK built in this verification run; PR #124 is still Draft/open and unmerged.


## 2026-12-13 — P0 Daily Plan complete redesign target

- [x] Capture the complete user target in `docs/DAILY_PLAN_REDESIGN_TARGET_2026-12-13.md` and [Issue #126](https://github.com/Mohammedazizhedia/Azkar/issues/126).
- [x] Define four surfaces: setup, execution/display, progress/accountability, and dedicated plan calendar.
- [x] Define persistent routine templates vs date/weekday/recurrence-based non-routine rules for adhkar, Quran and prayer.
- [x] Define adhkar morning/evening/during-day periods, personal adhkar authoring, existing-session reuse, Quran reader return flow, prayer hierarchy, dual progress metrics and historical accountability.
- [x] Record the three day-boundary choices and preserve the unresolved Fajr-to-Isha attribution question.
- [ ] Audit DailyPlan domain/UI/store/preferences/call sites and design backward-compatible migration.
- [ ] Implement routine/scheduled rules and deterministic date projection with stable IDs and no duplicates.
- [ ] Integrate adhkar, prayer and Quran flows with existing sources of truth.
- [ ] Implement setup, execution, progress and calendar UI.
- [ ] Add recurrence, dual-metric progress, boundary, closure, corruption and navigation tests.
- [ ] Exact-head CI and user/device acceptance. No APK build requested or authorized in this phase.


### Boundary semantics confirmed — 2026-12-13

- [x] User confirmed Midnight→midnight, Fajr→next Fajr (after Isha remains within the same day), and Maghrib→next Maghrib. Implement and test all three against local prayer times/timezone.


### Daily Plan — first implementation slice (2026-12-13)
- [x] Add adaptive entry panel for Setup / View / Progress with a separate Calendar entry.
- [x] Wire the first entry actions to existing add-task flow, selected-date progress/closure data, and date selection.
- [ ] Replace Today/Tomorrow copying with persistent routine rules, scheduled rules, date overrides and a date-driven calendar projection.
- [ ] Add personal adhkar creation and flexible period membership (morning/evening/during-day).
- [ ] Preserve same adhkar session and Quran reader return state; connect prayer subtasks to original accountability records.
- [ ] Implement independent adhkar-card and repetition metrics, active-axis normalized weights, and immutable closure behavior.
- [ ] Implement and test Midnight/Fajr/Maghrib operational-day boundaries; add migration, corruption and regression tests.
- [ ] Complete exact-head CI and acceptance gates. No APK build requested or authorized.


### Daily Plan — domain foundation (2026-12-13)
- [x] Define platform-neutral routine, scheduled rule, date override and read-only daily projection contracts.
- [x] Add one-time, weekly/biweekly and monthly recurrence evaluation; preserve source provenance and placement-aware canonical Dhikr deduplication.
- [x] Add timezone-aware operational-day window/date resolver for Midnight, Fajr→Fajr and Maghrib→Maghrib.
- [ ] Validate new JVM tests on exact PR head; integrate actual local prayer timetable and persisted user boundary preference.
- [ ] Design and implement versioned migration from existing date-keyed SharedPreferences without touching immutable closure records.
- [ ] Connect routine/scheduled rules, custom adhkar, Quran, prayer and progress UI; implement calendar projection and full acceptance tests.


### Daily Plan — rule persistence foundation (2026-12-13)
- [x] Add a separate versioned rule store for routine templates, scheduled recurrence rules and date overrides.
- [x] Keep rule definitions separate from legacy per-date progress and immutable closure snapshots.
- [x] Refuse silent overwrite of corrupt or unknown-schema rule payloads; add persistence instrumentation tests.
- [ ] Validate exact-head CI and instrumentation tests.
- [ ] Connect the store to a date projection/materialization coordinator with safe edit semantics for open versus closed dates.
- [ ] Wire user-facing routine and recurrence editors, custom adhkar authoring and calendar projection.


### Global Adhkar library — personal content and Mushaf export (2026-12-13)
- [x] Product decision: personal Dhikr authoring belongs to the global Adhkar library, not Daily Plan.
- [x] Product decision: reuse the canonical user group tree; V11 stays immutable; personal content is separately persisted and referenced by stable IDs.
- [x] Product decision: export one/multiple exact Mushaf ayat into existing/new groups, with separate-per-ayah or combined-item choice and source provenance.
- [ ] Audit Dhikr domain/catalog loading, group membership resolution, counter repositories, trash/recovery and import/export paths before adding user-content persistence.
- [ ] Implement versioned personal Dhikr repository/model and a unified resolver that merges packaged canonical content with user-owned records without mutating either source.
- [ ] Add Mushaf selection/export UI, exact Uthmani text/provenance validation, destination group picker and return-state restoration.
- [ ] Integrate personal Dhikr with search, normal session/counters, Daily Plan selection and deletion-reference safety; add migration/storage/domain/UI tests.


### Personal Dhikr library and Quran export — 2026-12-13
- [x] Separate user-owned library and durable versioned local storage.
- [x] Create/edit manual and external-source Dhikr with provenance and default repetition.
- [x] Unified "أذكاري" collection with stable identity and existing counter plumbing.
- [x] Explicit Mushaf multi-ayah selection and exact-provenance export.
- [x] Select existing group or general library as export destination.
- [ ] First-class group browsing in the main drawer.
- [ ] Complete safe record lifecycle and favorites/notes/trash/target integration.
- [ ] Exact-head CI and phone/tablet RTL/accessibility acceptance.


### Personal groups and library usability — 2026-12-13
- [x] Browse user-created root groups and subgroups from the main curtain.
- [x] Resolve group members by stable Dhikr IDs without cloning counters/content.
- [x] Refresh navigation after group management and Quran-export group assignment.
- [x] Add personal-library search and show benefit/source-verification notes.
- [ ] Validate exact-head CI and cross-screen refresh after group mutations.
- [ ] Complete safe personal-record archive/delete/restore semantics and phone/tablet RTL/accessibility acceptance.


### Group member ordering — 2026-12-13
- [x] Preserve member order and subgroup order in custom group views.
- [x] De-duplicate overlapping memberships without changing first-seen order.
- [x] Add domain tests for root and subgroup display ordering.
- [ ] Exact-head CI and manual phone/tablet ordering acceptance.


### Daily Plan V1 → V2 migration compatibility gate — 2026-12-13

- [x] Inspect legacy `DailyPlanTask` / `DailyPlanStore`, V2 `PlanItem`, projection contracts and versioned rule store.
- [x] Identify fields that current V2 cannot represent losslessly; document the blocker and safe sequence in `docs/rebuild/DAILY_PLAN_V1_V2_MIGRATION_GAP_2026-12-13.md`.
- [ ] Extend V2 with typed Dhikr membership/member progress references, prayer identity/subtask, Quran target/range/page-progress references, reminders, priority, day offset and required metadata.
- [ ] Add golden legacy fixtures and deterministic mapping tests for every task kind; reject/report unknown or ambiguous values without discarding raw V1.
- [ ] Implement dry-run diagnostics, per-date parity checks, idempotent journaled migration and verified readback.
- [ ] Preserve V1 raw values and immutable closure snapshots through rollback window; switch dashboard reads only after acceptance.


### Daily Plan V2 typed compatibility payload — 2026-12-13

- [x] Define typed V1 task compatibility metadata for grouped Dhikr/member completion, prayer linkage, reminders, priority, day offset and source/benefit fields.
- [x] Carry the optional metadata on V2 `PlanItem` and persist it in the V2 rule codec without transferring daily completion into rule definitions.
- [x] Define a separate validated date-scoped Quran page-progress contract.
- [x] Add focused domain tests for preservation/reset and invalid references.
- [ ] Validate exact-head CI; add date-keyed Quran-progress storage/migration journal and golden V1 fixtures.
- [ ] Complete migration mapping, dry-run, parity/readback and reversible dashboard integration.


## 2026-12-13 — Quran Download Center installed-package visibility

- The Installed tab previously showed only the primary `quran_text` package, even when the separate Quran.ws Madinah page package was installed and already usable by the reader.
- Updated `QuranDownloadCenterDialog.kt` to check the verified Madinah page store off the UI thread when the Installed tab opens/refreshes, and display the 604-page `data-v0.7.0` package independently from the Tanzil text package.
- The two package types remain separate: page-package visibility does not imply that the primary text package is installed, and the existing text-package removal action still targets only the text package.
- This is a UI visibility correction only. No package data, download worker, installer, reader routing, or user preferences were changed. A dedicated Madinah package removal action is intentionally not added until worker-cancellation and installer-lock coordination are implemented and tested.
- Commit: `0005f419ae2e6fcc53199baec91599ecbc8276e7`. Exact-head CI has not yet been verified. No APK, device test, merge, or main-branch update is claimed.


## Daily Plan P0 — UX design checkpoint (2026-12-13)
- [x] Define end-to-end visual hierarchy and interaction model for Build, Run, Progress and Calendar in `docs/DAILY_PLAN_UX_DESIGN_SPEC_2026-12-13.md`.
- [x] Refresh the landing panel with responsive phone/tablet layout and honest empty/progress states.
- [ ] Implement dedicated Build workspace (routine + scheduled; Adhkar/Quran/Prayer).
- [ ] Implement Run workspace and return-context routing.
- [ ] Implement Progress analytics with separate Dhikr-card and repetition units.
- [ ] Implement dedicated Calendar with rule projection and date overrides.
- [ ] Complete lossless V1 daily-plan progress/Quran-page migration and exact-head verification.
- Do not resume Quran UI work until this P0 initiative reaches its acceptance gates. No APK or merge in this phase.


## 2026-12-13 — Daily Plan status reconciliation (supersedes earlier abbreviated checkpoints)

This is the reconciled status against Issue #126, the canonical functional target, the current PR source, and the implementation comments. Do not treat the landing-panel work as the start of the Daily Plan feature.

### Already implemented / present in the existing product path
- [x] Legacy date-keyed Daily Plan remains functional: selected-date tasks, Today/Tomorrow handling, adhkar task/group selection, editing/reordering, reminders and priority, existing Quran wird generation, prayer task/accountability links, and date-scoped completion/progress.
- [x] Existing source-of-truth integrations are present in the legacy dashboard: Dhikr counter state, PrayerAccountabilityRepository, QuranWird schedule/reader route and separate date-keyed Quran page progress.
- [x] Closure snapshot protections and read-failure safeguards exist in the legacy path; closed dates are not editable through its save path.
- [x] Personal Dhikr global library, separate versioned user-owned persistence, unified “أذكاري”, existing group-tree integration, and Mushaf multi-ayah export with exact Uthmani/provenance handling have implementation commits. This is shared Adhkar infrastructure, not work to recreate inside Daily Plan.
- [x] V2 domain foundations: routine/scheduled rules, one-off/weekly/biweekly/monthly recurrence, date overrides, deterministic date projection and timezone-aware Midnight/Fajr/Maghrib resolver.
- [x] Separate versioned rule store with corrupt/unknown-schema fail-closed behavior and instrumentation tests.
- [x] First typed V1 compatibility payload on V2 PlanItem, rule-codec round-trip and validated Quran page-progress value contract. This is not a migration.
- [x] Product decision confirmed: Fajr→next Fajr; post-Isha time remains within the same operational day. Midnight→midnight and Maghrib→next Maghrib are also confirmed.
- [x] Landing panel presentation refresh only; its current callbacks are still placeholders/shortcuts into the legacy UI, not complete destination workspaces.

### Actual open work — ordered execution gates
1. [x] Add read-only DailyPlanProjectionCoordinator that composes selected-date V2 rules and returns immutable closure snapshots for closed dates. [ ] Wire it into the selected-date dashboard only after parity gates; keep V1 as the live path meanwhile.
2. [x] Complete typed compatibility mapping for all 17 persisted V1 DailyTaskKind values and add separate date-scoped Quran page-progress staging persistence with corruption/closed-date safeguards. [ ] Add V1 migration fixtures, dry-run diagnostics and parity.
3. [x] Add read-only V1 dry-run inventory with per-date task/Quran counts, SHA-256 source fingerprint, mapper diagnostics and closure-state check. [ ] Implement deterministic migration IDs, idempotent journal, date-by-date parity/readback, rollback retention and immutable-closure verification. Do not switch V1 reads until all gates pass.
4. [ ] Build the actual Setup workspace: routine vs scheduled, three axes, Adhkar morning/evening/during-day placements, Quran target editor, prayer hierarchy, recurrence and date exceptions.
5. [ ] Build the actual Run workspace and restore the same date/period/Quran target/list position on return. Reuse existing Adhkar, Quran and Prayer flows.
6. [ ] Build the detailed Progress workspace: adhkar cards and repetitions as separate units, period breakdown, prayer/Quran source progress, day/week/month/year history and active-axis normalized weights.
7. [ ] Build the dedicated Plan Calendar; the current generic DatePickerDialog and Hijri calendar are not this feature. Show routine + scheduled + override sources and edit-one-date vs future-rule semantics.
8. [ ] Integrate operational-day preference with the saved local prayer timetable/timezone; verify recalculation/timezone transitions and single immutable closure.
9. [ ] Complete personal-library delete/trash/reference safeguards, Hijri recurrence only when a verified date source exists, and all accessibility/RTL/tablet acceptance.
10. [ ] Run exact-head CI and all unit/integration/storage-failure tests; then user-authorized real-device acceptance. No APK/Release/merge is authorized in this phase.

**Current stop:** rule engine and rule store exist but are not referenced by DailyPlanDashboardScreen.kt; the legacy dashboard does not import or call DailyPlanRuleStore, DailyPlanProjectionEngine or OperationalDayResolver. The current landing panel's “View” callback only announces that tasks are below, “Progress” opens a summary dialog, and “Calendar” opens a generic date picker. These are not the four completed workspaces.


### 2026-12-13 — V1 compatibility mapping implementation
- Added `LegacyDailyPlanTaskMapper` covering all 17 persisted V1 task kinds; unknown kinds and invalid member references fail closed.
- Expanded the typed payload to preserve legacy task completion/target separately from V2 progress and retain Quran target kind/reference.
- Extended `DailyPlanRuleStore` serialization and round-trip instrumentation coverage for the added metadata.
- Next: Quran page-progress persistence + migration dry-run/parity/journal; then production coordinator. V1 remains the live read/write path.


### 2026-12-13 — Date progress store and projection coordinator
- Added `DailyPlanDateProgressStore` for date-scoped Quran visited-page state; schema/version and range validation fail closed, and writes are blocked for closed dates. It is an additive staging store, not a live reader/counter replacement.
- Added `DailyPlanProjectionCoordinator`: open dates resolve through rules/projection; closed dates return the immutable closure snapshot without recomputing history.
- Added Android instrumentation tests for date isolation, corruption preservation, open-date projection and closed-date handling.
- No V1 data has been transferred. Dashboard wiring, dry-run/parity/journal/readback/rollback and the four actual workspaces remain open.


### 2026-12-13 — Read-only migration dry-run
- Added `DailyPlanMigrationDryRun`: inventories date-keyed V1 plan and Quran progress records without writing, maps every task through the strict compatibility mapper, reports errors/counts/closure state and emits a per-date SHA-256 fingerprint.
- Added instrumentation tests proving source preferences remain unchanged, hashes are stable and unknown kinds are reported rather than silently migrated.
- This is diagnostic only. No migration journal, V2 writes, parity/readback or rollback has been performed.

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

## Daily Plan execution update — 2026-12-13 22:07 Egypt

- Completed the V1 Quran page-progress validation hardening in the read-only dry-run: exact V1 reader bounds and visited-page containment are enforced; instrumentation cases cover invalid ranges.
- Current branch head at this note: `5cf5097e21617da6e52e8116292699ad7b6e11ec`.
- CI run `49157303630` for this exact head is Pending; no test pass is claimed.
- Next: verify semantic parity of V1 task payloads and date-scoped progress, then implement journal/readback/recovery/rollback. V1 remains authoritative; no migration writes or dashboard switch.

## Follow-up batch — duplicate identity protection (2026-12-13)

- Dry-run now tracks task IDs per date and reports duplicate IDs as migration errors; it does not silently map ambiguous task identities.
- Added an instrumentation test proving duplicate task IDs are rejected and the original V1 JSON remains byte-identical.
- Source audit confirmed prayer accountability is stored separately under `azkar_prayer_accountability_v1` (per-date `day_<date>` records) and must remain a separate source of truth, not be flattened into V2 task counters.
- Closure snapshots use schema 3 and preserve exact plan JSON plus frozen progress JSON. They remain immutable and are not regenerated from current rules.
- This batch remains read-only; no migration journal or V1/V2 write has been introduced.

## Daily Plan integrity checkpoint — 2026-12-13

The read-only migration audit now fingerprints all four date-scoped source domains: V1 task JSON, Quran page progress, separate prayer accountability and immutable closure snapshots. Frozen closure contents are checked against the corresponding date-keyed task/Quran/prayer sources. Any drift or malformed record blocks that date from migration; the tool does not repair or rewrite it. Remaining gates: Dhikr counter-source parity, exact-head CI, deterministic migration journal/readback/recovery/rollback, then reversible selected-date projection integration. V1 remains authoritative.

## Daily Plan achievement integrity — separate Adhkar units (2026-12-13)

- [x] Add a domain-level summary helper that counts completed Dhikr cards separately from actual repetitions and their targets.
- [x] Current-day repetition metrics use the existing live counter repository values and per-Dhikr targets.
- [x] Closed historical days use frozen `dhikrCounters` from the immutable closure snapshot, never today's counters.
- [x] Historical days without a closure snapshot show completion-card counts but explicitly report repetition history as unavailable rather than fabricating values.
- [x] Display both measures in the selected-date achievement overview and progress dialog.
- [x] Add tests for grouped + individual Dhikr, live counter values, frozen historical counters and unavailable legacy repetition history.
- [ ] Exact-head CI and full UI/device acceptance remain open.


## Daily Plan — compile repair checkpoint (2026-12-13)

- The exact-head CI run `49158453022` exposed a Kotlin compile error in the read-only migration date inventory: additions were made after the mutable `buildSet` scope had ended.
- Fixed in `9e2c8c6358644332dd7ec3263dea5154fb0d1622` by collecting task/Quran, prayer and closure dates within the builder.
- Exact-head revalidation is mandatory and remains open; do not advance the migration gate on the basis of this source edit alone.
- Continue in order: confirm CI → audit Dhikr counter-source/group completion parity → deterministic migration journal and recovery/rollback → reversible V2 projection integration → complete the four Daily Plan stages using existing Calendar/Update work.
- V1 remains the live authority. No user-data migration, dashboard switch, APK, device test or merge has occurred.


## Daily Plan — Dhikr date-scoped progress gate (2026-12-13)

The source audit found the existing Dhikr counter is global per placement ID, while V1 plan records only daily completion flags/member IDs. The bounded analytics event list is not a safe historical ledger. Therefore the current dual-unit achievement calculation is provisional and must not be treated as verified daily repetition totals.

Next: replace that assumption with a date-scoped Daily Plan progress ledger connected to all supported counter mutations, retain the global counter repository as the existing counter UI state, preserve operational-day boundaries and immutable closures, and report legacy historical repetition totals as unavailable where no trustworthy data exists. Do not create fabricated history or enable V2 reads/writes before parity and CI gates pass.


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



## 2026-12-15 — Achievement ledger and closure gate update

- [x] Confirmed date-scoped Dhikr ledger is read/written by Daily Plan Dhikr session entry and count-save routes in MainActivity.
- [x] Confirmed current achievement projection reads the date ledger and enforces `asOfDate == operational today`.
- [x] Confirmed immutable closure snapshots suppress live summaries for that date; historical aggregation reads archived snapshots only.
- [x] Confirmed grouped Dhikr axis scoring uses unique canonical members, each member's target, fallback target 1, and score clamping.
- [x] Exact-head CI #3057 passed on `e393eff99f977cf7256265e8f3a22491d5010a2c` (APK skipped).
- [ ] New regression tests for missing grouped targets, over-target counts and shared canonical IDs across groups: authored, awaiting exact-head CI.

### Next closed task
1. Get exact-head CI green for the new regression tests; repair only failures shown by that run.
2. If green, close the date-ledger/group-scoring integrity milestone.
3. Start the next bounded feature: month calendar projection with Gregorian/Hijri dates, selected-date routine + scheduled-rule projection, and clear completion markers sourced from that date's live ledger or immutable historical closure. No V2 live switch or migration writes.


## 2026-12-15 — Next slice: month calendar projection
- [x] Exact-head CI #3058 passed on `c670704375aac1d5d1192439f4c98b4b24eef4c3`; APK job skipped.
- [x] Add core month projection contract for Gregorian/Hijri labels and selected-date stability.
- [x] Enforce source semantics: operational today = live date ledger; historical = immutable closure or explicitly unavailable; future = planned-only with no progress.
- [ ] Pass exact-head CI for the month calendar domain/tests.
- [ ] Add Android adapter resolving each date from closure store, today's date-scoped Dhikr/task/Quran ledgers, and future rule projection.
- [ ] Test timezone/operational-day boundaries, month navigation across year boundaries, missing historical archives, and immutable closure precedence.
- [ ] Only after data parity and approval, integrate selected-date calendar UI. V1 remains authoritative; no V2 live switch, migration write, APK, Release or merge.


## 2026-12-15 — Calendar data-source adapter
- [x] Exact-head CI #3058 passed for the domain foundation on `c9bbb216de5de923a542c8e8cb3a9d3f1d6fb557`; APK job skipped.
- [x] Rename the calendar marker metric to `recordedItemCount` so it matches the archive's actual meaning.
- [x] Add an explicit adapter boundary: historical = immutable closure only; missing archive = unavailable; today = live provider; future = V1 schedule provider.
- [x] Keep V2 rules and inert migration staging out of this adapter while V1 remains authoritative.
- [ ] Pass exact-head CI for the adapter and revised domain tests.
- [ ] Implement concrete V1 live/future providers from existing V1 plan, Dhikr, Quran and prayer stores; validate operational date is supplied by the configured resolver.
- [ ] Add adapter tests for archive precedence, absent archive, provider invocation boundaries, month/year transitions and operational-day boundaries.
- [ ] After data parity and approval, wire selected-date UI. No V2 live switch, migration writes, APK, Release or merge.


### Calendar adapter regression coverage
- [x] Instrumentation test for immutable historical closure, unavailable missing archive, live-today provider isolation, and future planned-only provider isolation.
- [x] Corrupt historical archive test verifies fail-closed behavior and preservation of the original bytes.
- [ ] Exact-head CI for the adapter plus these Android test sources.
- [ ] Implement concrete V1 providers; do not wire UI before they are tested.


## 2026-12-15 — Concrete V1 month-calendar providers
- [x] Exact-head CI #3061 passed for the preceding adapter/source-boundary batch on `75380e4d9e4cb49814b10c1c94786fc8a3ab2690` ([49548801007](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49548801007)); APK job skipped.
- [x] Implement a read-only V1 live provider using the operational-date Dhikr ledger, V1 task plan, Quran progress, prayer accountability, and existing closure scoring semantics.
- [x] Implement future plan projection from persisted tasks and generated default adhkar; keep progress/achievement absent.
- [x] Keep legacy Quran recurrence projection bounded to tomorrow; farther future recurrence remains intentionally unprojected.
- [ ] Add dedicated instrumentation tests for concrete provider parity, read-only behavior, and source isolation.
- [ ] Pass exact-head CI for the concrete provider implementation.
- [ ] Build selected-date detail model and then calendar UI only after provider parity and explicit approval. No APK, Release, V2 activation, or merge.


## 2026-12-15 — Month calendar UI and provider parity
- [x] Add concrete V1 live/future provider bridge and keep historical dates closure-only.
- [x] Add month navigation and date selection to the Daily Plan dashboard; show source-specific progress/planned metrics.
- [x] Count future Dhikr members uniquely; do not fabricate implicit prayer items. Add focused tests.
- [x] Include active in-memory Dhikr session progress in today's live calendar facts.
- [ ] Pass exact-head CI for `fc24d500981809de35585928b390d4c1dd6a926d` (run [49564849951](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49564849951), pending).
- [ ] Run device-level acceptance across historical, today, future, month/year boundaries and Fajr/Maghrib operational-day boundaries.
- [ ] Validate create → display → progress recording → close/archive → calendar refresh as one end-to-end cycle. No APK, Release, V2 activation, or merge before explicit approval.

## 2026-12-15 — Quran reader and Story export redesign
- [x] Record the user's installed-APK defects and the approved Madar reference scope in `docs/rebuild/QURAN_READER_REDESIGN_SPEC_2026-12-15.md`.
- [x] Audit current reader source: manual focus mode currently gates bottom-navigation suppression; page image surface has previous/next buttons but no horizontal page-turn gesture in the inspected pointer-input path; current Story renderer supports one ayah in a 1080x1920 vertical template.
- [ ] Produce actual editable Figma phone/tablet screens; Figma MCP rate limit blocked authoring in this session. Empty Figma file is not accepted as a design deliverable.
- [ ] Make immersive reading the default while Quran reader is active; remove bottom navigation overlap and reduce header to compact revealable controls.
- [ ] Implement RTL-aware horizontal page turning in both directions and verify zoom/selection gesture conflicts.
- [ ] Verify and expose licensed tafsir and difficult-word meaning packages; keep unavailable states honest.
- [ ] Complete multi-ayah selection, customizable Story/Post export editor, preview, save-to-device, share-sheet and copy-text flows; add Quran text-integrity and overflow tests.
- [ ] Run exact-head CI, targeted tests, and phone/tablet device acceptance before the combined Debug APK gate. No PR merge, V2 activation, version/build change, or APK without the existing approvals.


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


## Quran projected-progress schema-3 — exact-head CI verified (2026-12-16)
- [x] Schema-3 date-progress ledger supports projection-scoped Quran pages and keeps legacy task-keyed progress separate.
- [x] Schema-1/schema-2 decode compatibility and migration-stage retry compatibility are covered.
- [x] Exact-head CI #49843900790 passed; APK job skipped.
- [ ] Device/emulator instrumentation execution remains pending.
- [ ] Carry a real V2 `projectionId` from projected plan selection into Quran reader launch; current V1 launch/callback is not sufficient and must remain unchanged until that context exists.


## 2026-12-16 — V2 Quran reader integration gap
- [x] Audit V2 preview and confirm Quran items are currently display-only; no reader launch callback exists.
- [x] Audit V1 production path and confirm it remains isolated from V2 projection identity and V2 page ledger.
- [ ] Add opt-in V2-only Quran launch callback carrying the exact `ProjectedPlanItem`.
- [ ] Resolve inclusive page range from preserved target metadata against the installed verified Quran corpus; fail closed when metadata is incomplete or ambiguous.
- [ ] Add a separate V2 reader session and page callback writing by date + projectionId + source item ID; never derive projection IDs from V1 task IDs.
- [ ] Replace generic Quran completion checkbox in preview with actual page progress and verify reopen/closed-day behavior.
- [ ] Run exact-head CI and device/emulator instrumentation before considering any production rollout. Keep V2 preview disabled by default and do not merge or build an APK without the relevant gate/approval.

## V2 Gate 1 update — 2026-12-16 (verification pending)
- [x] Add a separate V2 Quran launch callback carrying the real ProjectedPlanItem.
- [x] Resolve page range from preserved target metadata and the installed verified Quran corpus.
- [x] Persist viewed pages under projectionId using the V2 ledger; keep the V1 write path separate.
- [x] Return to the plan and clear either active reader-session identity on exit.
- [ ] Confirm Kotlin compilation, unit tests, and lint on the new branch head.
- [ ] Validate open → read pages → return → reopen on a real Android device.
- [ ] Verify preview progress readback and no V1 ledger mutation in an end-to-end run.
- Gate 1 remains open until the unchecked verification items pass.

- [ ] Add first-class native V2 Quran target metadata (rather than relying only on preserved V1 compatibility payload) before enabling reader launch for newly authored V2 Quran items.

## 2026-12-16 — Native V2 Quran target model (implementation added; verification pending)

- Added first-class `QuranPlanTarget` + `QuranPlanTargetKind` to the V2 domain model, with axis and nonblank-reference validation.
- Extended the existing rule JSON additively; older schema-1 entries are still decoded and native targets are derived from legacy payload only for Quran-axis items.
- Legacy mapper, V2 preview, and reader launch now use native target metadata first, with a safe legacy fallback.
- Added unit/instrumentation assertions for mapping and persistence round-trip.
- Remaining: exact-head CI, authoring/editor support for native targets, and device open/read/return/reopen acceptance. No APK or merge.

## 2026-12-17 — Prayer axis decisions approved

- Added the user-approved Prayer Axis specification at `docs/daily-plan/PRAYER_AXIS_SPEC.md`.
- Closed the distinction between Daily Plan Prayer (devotional tasks/accountability) and the separate prayer-times/notification service.
- Approved default routine categories, settings visibility/enablement, custom one-time/routine prayer goals, and reminder stop boundaries.
- Current code slice: 15-minute pre-prayer default and a tested pure 30/60/120-minute accountability reminder timing contract. Runtime scheduling, per-category settings, custom prayer editor, and post-prayer adhkar reminder integration remain open.
- PR #124 remains Draft/unmerged; V1 remains production-authoritative; no APK or migration.


## 2026-12-17 — Prayer axis: V1 inventory and V2 defaults
- Audited V1 prayer task kinds and accountability storage against the immutable production `main` branch.
- Added a V1→V2 compatibility matrix. All nine V1 prayer task kinds remain represented in the V2 legacy mapper; the mapper retains prayerName/prayerSubtask and target metadata.
- Confirmed Duha is absent from V1 task kinds; it will be a V2-native default, not a synthetic migrated V1 task.
- Added a V2 domain starter template of 28 stable entries: five Fard, applicable Rawatib, adhan response, dua after adhan, post-prayer adhkar, Duha, Qiyam, and Shaf/Witr.
- Added independent visibility and enablement contracts for category-level and per-prayer controls. Persistence and projection remain open.
- Exact-head CI is pending; no runtime behavior or device acceptance is claimed.


## Prayer axis implementation update — 2026-12-17
- V1 prayer task/accountability inventory and compatibility matrix are committed.
- V2 domain default template now defines 28 stable entries and independent visibility/enablement semantics.
- Prayer routine visibility/enablement now has a strict, isolated SharedPreferences repository with schema validation, default-on behavior and corruption-preserving failure semantics.
- Exact-head CI for the current implementation commit is pending. No Android UI, V2 rule projection, alarm integration or device acceptance is claimed.


## 2026-12-17 — Prayer default rules seeding
- Added a V2 repository that seeds the approved 28 Prayer routine defaults as daily rules with stable IDs.
- New default rules honor saved enabled/disabled preferences at creation time; visibility remains independent and is exposed as a presentation filter.
- Seeding is idempotent and fail-closed for partial/unknown existing sets. It is protected by the day-closure guard and never writes V1.
- Instrumentation tests added for seeding, stable identity, Rawatib targets, preferences and closed-date protection. Exact-head CI has not yet been observed for this commit.
- Open: versioned updates for future preference changes; connect visibility filter to V2 display; custom Prayer editor; reminders and post-prayer adhkar timestamps.


## 2026-12-17 — V2 Prayer progress and View/Achievement sequence

- Added date-scoped bounded numeric progress for typed prayer goals. `completedUnits` is stored in the V2 date progress payload; completion is derived from the configured rakaat target. The progress payload schema is now 4 and retains schema-2/3 decode compatibility.
- V2 preview displays a rakaat stepper for typed prayer goals; generic plan items keep their checkbox.
- Verification is pending: workflow [50048848482](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50048848482) is running on code commit `cf49af5`; signing verification passed, Kotlin/tests/lint remains in progress. Latest PR-head run [50048913944](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50048913944) targets `63c275c` and is queued.
- **Next implementation sequence:** (1) V2 date read model combining `DailyPlanProjectionCoordinator` and `DailyPlanDateProgressStore`; (2) V2 immutable close snapshot and coordinator, atomically freezing projection plus all V2 progress; (3) V2 Achievement aggregation from closed snapshots and current open projection; (4) wire the separate Create/View/Achievement destinations.
- Do not reuse V1 `DailyPlanAchievementRepository.aggregateCurrent` or `DailyPlanClosureCoordinator` for V2. Their inputs are legacy `DailyPlanTask`, counters, legacy Quran progress and prayer accountability, not V2 projected placement progress. Keep V1 closure schema and behavior backward compatible.
- No APK, merge, production activation, migration, or device acceptance is claimed.



## 2026-12-17 — V1→V2 migration status correction

The branch already contains a **partial, preview-gated V1→V2 bridge**: exhaustive task-kind mapper, read-only dry run with source hashes, migration journal, staged task/Quran progress stores, stage/readback verification coordinator, and a verified read-only V2 projection reader. The normal dashboard remains V1; the V2 reader is invoked only inside the opt-in preview path.

Remaining bridge gates: migrate/map prayer-day accountability without loss; define and verify V2 immutable historical closure archive; connect V2 Achievement to those snapshots; complete end-to-end parity and recovery tests; obtain exact-head CI and device acceptance. Do not duplicate existing mapper/coordinator/journal work or enable a production V2 read path before these gates.

## 2026-12-17 — Prayer migration protocol checkpoint
The exact implementation contract is now recorded in `docs/daily-plan/V1_V2_PRAYER_MIGRATION_PROTOCOL.md`. The bridge must stage the complete typed `PrayerAccountabilityDay` independently, include every field in its staged fingerprint, verify readback, and expose it separately in the V2 date read model. No generic-task flattening, no V1 writes, and no removal of `LegacyFallback` until the complete staged record is verified. Existing no-prayer migration fingerprints must remain compatible. Next: implement the isolated prayer staging store, coordinator/readback integration, typed read model, and tamper/recovery tests. No V2 production activation, APK, or merge.

## 2026-12-17 — V1→V2 typed prayer migration slice
- **Implementation added; verification pending:** prayer accountability now has its own migration-scoped stage store, deterministic full-field fingerprint contribution, coordinator readback/rollback integration, and verified-reader parity gate.
- The V2 read model carries `PrayerAccountabilityDay?` independently from generic task completion and Quran page progress.
- No-prayer dates retain the previous staged fingerprint serialization, preserving existing verified journal compatibility.
- Missing, malformed, tampered, or source-drifted prayer data stays on V1 fallback.
- **Next gate:** exact-head CI, then inspect/fix real failures and execute instrumentation/device acceptance. Only after this stage is accepted should work proceed to the independent V2 immutable closure archive and V2 Achievement.
- No production cutover, APK, merge, or V1 data deletion.

## V2 Closure & Achievement — data layer implemented; UI/device gates open (2026-12-17)
- Live typed V2 prayer-accountability storage is separate from V1 and migration staging.
- V2 closure coordinator composes the selected-date projection with adhkar, Quran, task, and typed prayer progress under the shared mutation lock, then writes a SHA-256-verified immutable archive.
- V2 closed dates are recognized by the common write guard and returned before live projection. V2 Achievement reads V2 archives plus the current open V2 projection only.
- Android instrumentation source covers archive idempotency, typed prayer round-trip/scoring, Achievement inclusion, post-close write rejection, concurrent close/write, corruption/digest, V1/V2 conflict and changed retries.
- Closed V2 archives travel through date resolution → dashboard source → presentation and render read-only in the opt-in preview.
- Data-layer implementation is complete. Exact-head CI is being corrected; no passing claim until the new head run succeeds.

### Remaining closed gates
1. Complete the shared Create → View → Achievement destination navigation and connect the existing V2 data layer end-to-end.
2. Complete exact-head CI and run emulator/device acceptance (Huawei MatePad + phone), including timezone/date-boundary checks.
3. Integrate prayer reminder runtime behavior and test stop/repeat boundaries.
4. Complete V1→V2 history parity/recovery and migration eligibility checks.
5. Only after all gates and explicit approval consider production V2 cutover. V1 remains authoritative; no APK or merge.


## 2026-12-18 — V2 month calendar integration
- [x] Connected the month calendar entry point to the V2 daily-plan destination; date selection reloads the selected V2 day.
- [x] Added a V2-only month facts source: past days read immutable V2 closures only, today reads the V2 live preview, future dates show V2 projected counts only.
- [x] Added explicit unavailable states for today/future when V2 evidence is absent; no V1 history or mutable historical progress is borrowed.
- [x] Added month navigation, Gregorian/Hijri labels, selected/today states, and per-day verified progress/planned-only metrics.
- [x] Fixed the existing Compose test assertion import that failed exact-head CI run #3455.
- [ ] Exact-head CI for this calendar batch and CI repair must pass before calling it verified.
- [ ] Device acceptance across phone/tablet, portrait/landscape, light/dark, and Hijri adjustment settings remains open. No APK, merge, V1/main change, or production cutover.

## 2026-12-19 — Figma audit transfer
- [x] Carry the screenshot-grounded nine-screen audit and native Compose mapping into `docs/FIGMA_VISUAL_AUDIT_2026-12-13.md` on the rebuild line.
- [ ] Extract and inspect editable Figma frames, variables, component variants, typography, effects and prototype interactions when connector access permits; do not claim the editable Figma library is complete until verified.
- [ ] Reconcile native Home, Adhkar, Dhikr reader, Tasbih, Favorites, Statistics, Widget Studio, Settings and Content Review screens against their actual Figma frames.


## CI reliability — 2026-12-19
- [x] Remove the commit-message gate that skipped normal push verification.
- [x] Keep APK creation independently gated; no unsolicited APK build.
- [ ] Confirm PR #140 exact-head CI passes, then merge the workflow repair.


## 2026-12-19 — Quran visuals and offline source collection
- [x] Author original editable SVG rosette/divider sources and matching native VectorDrawable assets; integrate into Quran Download Center header (source PR exact-head CI passed; integration-branch CI still required).
- [x] Add external Quran source collector and produce a validated ZIP artifact (22,585,128 bytes).
- [ ] Inspect every downloaded dump's identity, license, schema, coverage and verse/word alignment before packaging or enabling offline tafsir editions.
- [ ] Import/reconcile editable Figma frames/components when Figma connector capacity is available; current Figma file is blank, not a completed design handoff.
- [ ] Implement full private offline reciter library with integrity, cancellation/resume and playback tests.


## 2026-12-19 — Quranpedia source acceptance gates
- [x] Download and inspect official Quranpedia dumps and license.
- [x] Verify complete 6,236-ayah coverage for Al-Sa'di and Al-Tabari dumps.
- [x] Identify Ibn Kathir dump's 179-record shortfall and block a false full-coverage claim.
- [x] Identify four meaning-book schemas and reject unverified fuzzy word coloring.
- [x] Fix OpenAPI validation in the collector; [ ] verify a fresh artifact retains OpenAPI and has no false missing-file entry.
- [ ] Complete authorized Ibn Kathir coverage, offline package installers/readers, source updates, and device acceptance.


## 2026-12-19 — Azkar V2 consolidated closure status

Use docs/EXECUTION_CHECKPOINT_2026-12-19.md as the current exact-head register. The earlier Quranpedia/source-collection checklist below is an intermediate state and is superseded by this correction.

- [x] Add offline installers/readers for Muyassar, Saadi, Tabari, Baghawi and Ibn Kathir #331; package hashes, source metadata and coverage are checked. [ ] Exact-head CI and phone/tablet airplane-mode acceptance. Ibn Kathir #331 remains 6,228/6,236 with eight explicit gaps; do not fill from the different #136 edition.
- [x] Add the separate Tanzil/Quranics pre-aligned difficult-word package and exact QVP-offset rendering. Coverage is 6,232/6,236 ayahs and 17,769 selected rare-word highlights; four segmentation and two orthographic exceptions remain deliberately excluded. [ ] Verify install and visible highlighting on device.
- [x] Implement the private sequential reciter library with exact timed-surah coverage, range/resume and local timing verification in PR #153. [ ] Exact-head CI, emulator and device playback. [ ] Verify the MP3Quran API v4 adapter on the exact PR head, then complete emulator/device playback acceptance.
- [x] Implement per-ayah share studio and multi-card batch rendering in PR #151. [ ] Complete emulator run and real Save/Share receiver checks.
- [x] Commit editable SVG handoff/tokens and native vector sources in PR #152. [ ] Populate and verify the actual Figma canvas; SVG source files are not a completed Figma import.
- [x] Keep V2 home navigation on the V2 destination; harden archive-only historical Achievement and current-day-only preview in PR #156. [ ] Exact-head CI, full Create/View/Achievement/device acceptance and V1→V2 migration parity. V1 remains authoritative.
- [x] Remove the V2 daily-plan outer shell contrast; PrayerDashboardScreen source has no explicit border (borderWidth = 0.dp). [ ] Confirm the visual result on the actual phone/tablet build.
- [x] Add transient Maven 429/5xx retry behavior in PR #157. [ ] Exact-head CI and merge.
- [x] Unify Hijri manual-offset persistence and migrate the legacy preference key in PR #158. [ ] Exact-head CI, restart persistence/device check, and a selectable moon-sighting authority/calculation method.

No task is 100% closed until its exact-head checks, required device acceptance, and (for Figma) actual canvas import are verified. Do not build an APK before those gates.


## 2026-12-19 — Remaining V2 product backlog after the active PR batch

The following are genuine roadmap items beyond PRs #151–#157; they are not included in the current implementation batch and must not be reported as complete:

- Daily Plan V2 workspaces: current source already exposes CREATE, VIEW, ACHIEVEMENT and Calendar; the V2 Quran plan launch carries the exact projection/session context, records page progress and returns to the originating date/projection. Remaining acceptance is on-device authoring, open/read/return/reopen and progress verification, plus complete V1→V2 historical migration parity before any production cutover.
- Prayer axis runtime: the typed V2 prayer-goal/progress model and dashboard exist, but recurring reminder scheduling, per-category enable/visibility settings, custom prayer-goal editing and post-prayer adhkar reminder integration still require a closed implementation and tests.
- Hijri calendar: the separate Hijri occasions screen supports a persisted manual ±2-day offset. PR #158 unifies the legacy MainActivity key with IslamicCalendarPreferencesStore and migrates the existing value once. A selectable moon-sighting authority/calculation method remains open.
- Personal Dhikr library: create/edit, notes, exact Quran-source provenance, group placement and repetition-target integration exist. Safe trash/restore/permanent-delete reference guards and personal favorites integration remain open; do not add destructive deletion without checking group and plan references.
- V2 Quran target authoring: the reader launch/session/progress bridge exists in source; finish native target authoring/editing, return-state/device acceptance and historical projection consistency.

These are the next closed workstreams after the current PR/CI batch. Preserve V1 as production authority until the migration and rollback gates pass.


## 2026-12-19 — Current execution order correction

- [x] Merge Quran share studio PR #151.
- [x] Migrate the recitation adapter in PR #153 to MP3Quran API v4 stable recitation codes.
- [ ] Verify PR #153 exact-head Android CI and physical offline playback.
- [ ] Synchronize PRs #154–#158 with current main; do not merge stale branches wholesale.
- [ ] Resolve the CI emulator boot issue before treating instrumentation jobs as meaningful app-test results.
- [ ] Complete actual Figma canvas import; SVG sources alone are not Figma completion.
- [ ] Finish phone/tablet acceptance and V1→V2 migration parity before production cutover.


## 2026-12-20 — Closed Mushaf focus + ornamental-frame acceptance gate (OPEN)

This is a release-blocking requirement for the next Build 13 APK; it is not deferred to a later release.
- [ ] Focus mode uses the full available screen in landscape, with the Mushaf page as the dominant surface and no oversized header/footer.
- [ ] Header and footer are compact; Juz/Surah metadata and page number remain readable without taking space away from the page.
- [ ] The selected ornamental frame is visibly rendered in focus mode. Selecting a frame must immediately show that exact frame; a selection change must not leave the frame hidden.
- [ ] The frame composition encloses the Mushaf page and page-number medallion/area as one designed unit; it must not be a detached overlay or a generic background texture.
- [ ] Pinch zoom scales the Mushaf and its ornamental frame together; zooming in reveals the ornament detail clearly, without clipping, covering Quran text, or distorting the page.
- [ ] Frame style, color, opacity and thickness preferences are reflected in the actual rendered frame and persist after leaving/reopening the reader.
- [ ] Difficult-word colors style the word glyphs themselves (not a band/box); selected ayahs remain visibly distinct.
- [ ] Ayah selection, text extraction, image/text sharing and download-center recovery work without losing the current selection.
- [ ] Daily Plan create/edit/save/readback, date navigation and progress are verified against persisted data.

Acceptance evidence required: exact-head CI, emulator interaction tests, screenshots/video for focus landscape + selected frame + zoom states, and physical Huawei tablet/Android phone checks. Until these pass, the design and Build 13 APK are NOT accepted.


---

## 2026-12-21 — Design source audit and archive

- [x] Compare all available Penpot/Figma handoff variants and branch histories against the current `main` source.
- [x] Confirm the canonical Penpot screen board, component library and semantic tokens on `main` are byte-identical (same Git blob SHAs) to the latest `design/penpot-assets-current-main-2026-12-19` branch assets.
- [x] Reject older `penpot-assets-mainline` and `azkar-v2-penpot-handoff` variants; they have older hashes and inconsistent Mushaf paper token history.
- [x] Pin canonical design paths, hashes, merge history, and no-substitution rules in `docs/design/DESIGN_SOURCE_OF_TRUTH.md`.
- [x] Preserve the superseded Figma-era README/SVG under `archive/design/legacy-figma/` rather than deleting them.
- [x] Close PR #177 without merging; its fallback palette/background change is not the Penpot implementation and is not an approved source.
- [ ] Continue full Penpot-to-Compose mapping and screen-level visual acceptance. No automated tests, emulator or APK for this audit.


## 2026-12-21 — Adhkar shelf system Back (NEXT SOURCE FIX)

- [x] Add an explicit Android system Back handler for the Adhkar shelf hierarchy, including subgroup/list levels and daily-plan/prayer session return paths.
- [ ] Review and merge the focused PR.
- [ ] User to verify the fix on device when a later APK is available. No emulator, tests or APK requested/performed for this patch.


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


## 2026-12-21 — Daily Plan phone layout, full-screen adhkar, and Mushaf settings (NEXT ACCEPTANCE)

- [x] Add a `عرض الأذكار` action to morning/evening placement groups and route the selected date's saved members into the ordinary full-screen Adhkar reader.
- [x] Preserve the V2 date-scoped session progress and return path to the same Daily Plan screen; show `أوراد الصباح` / `أوراد المساء` in the reader title and retain group tools.
- [x] Remove the narrow-screen intrinsic-width wrapper from the V2 dashboard content and make the reader consume the full available horizontal space.
- [x] Restore a 48dp Mushaf menu touch target when reader chrome is hidden and visible.
- [ ] Build/compile the exact branch head and inspect any compiler errors (no emulator requested).
- [ ] User device acceptance: verify the two-line Daily Plan layout no longer collides, group reading uses the full screen with controls, and Mushaf settings menu opens.


## 2026-12-21 — Mushaf blank-page repair (Build 18)
- [x] Trace the native QVP page viewport and identify the zero-width `Row` child as the blank-page cause.
- [x] Fix the existing `QuranReaderScreen.kt` page container width without creating replacement files.
- [x] Merge PR #213 to `main` (`633e267f88a0bfe818419a4ac3ce6308e36906ae`).
- [x] Advance build number to 18 while retaining version, package ID and signing identity.
- [ ] Finish Build 18 APK/signature verification and upload.
- [ ] User device acceptance: confirm the Mushaf opens and page 1 renders; then test page navigation.


## 2026-12-22 — Quran reader and Daily Plan V2 follow-up (PR #231)

- [x] Correct plain-text ayah sharing to include the canonical Quran text and separate surah/ayah reference.
- [x] Apply the bracketed verse/reference layout to single- and multi-ayah share images.
- [x] Add sequential next-ayah selection, direct ayah playback/reciter actions, surah search/current-surah highlight, and expandable Juz/Hizb navigation.
- [x] Restore the V2 daily-plan surah list from the existing canonical names when the offline text package is absent.
- [x] Source review completed and PR #231 merged to `main` (`78cf03361bb024bf9830bc5483194d9c168df30d`).
- [x] Build 19 APK from the merged PR #231 source: run `50925649992` succeeded; package/version/signature verified with the stable signing key. The current 2026-12-22 reader batch is a later source update and has its own Build 19 compile run tracked below.
- [ ] Device acceptance: verify share text/image output, next-ayah selection, reciter playback, surah search/highlight, Juz/Hizb navigation, and V2 plan selection/time persistence.
- Status: source changes are on `main`; APK readiness is pending the exact-head build. No emulator/device acceptance claimed.

## 2026-12-22 — Quran reader controls, sharing, navigation, and tafsir integrity

**Implemented on `main` (source commit `2582d79ea1b72ba0ab362bbbbeb182d12df0dcc3`):**
- In-reader audio controls: play/pause, stop, seek, volume, reciter selection; searchable reciter/riwayah picker and searchable offline surah-download list.
- Ayah long-press actions: listen, note, text share, image share, study (tafsir/meanings/translation), and export to Azkar.
- Text/image sharing now supports optional translation, local tafsir, and available word meanings with source attribution; centered Quran text in image renderer.
- Enabled the configurable ornamental frame and added elevated 3D page/navigation cards with a settings toggle; added a top hizb selector and retained the juz/surah controls.
- Refreshed all four Quranpedia archive SHA-256/size pins and package version against `quran-content/tafsir-catalog.json` (`manifestVersion: 2026-12-21`); separated the base dump version (`2026-08-10`) from Ibn Kathir's fallback source dump version (`2026-12-12`) in store validation.

**Still open:** exact-head Build 19 CI run `50984958956` is compiling after the prior run `50984572797` exposed a malformed translation-tab insertion that was corrected in commit `2582d79e`; practical device acceptance for audio controls, 3D layout, share output, Juz/Hizb navigation, and install/readback of all five tafsir editions. Do not mark device acceptance complete before user verification. No emulator or test suite was run.

### Build 19 result — 2026-12-22
- Exact source commit built: `2582d79ea1b72ba0ab362bbbbeb182d12df0dcc3`.
- GitHub Actions run `50984958956` completed its APK assembly, package/version/signature verification, and artifact upload steps successfully: https://github.com/Mohammedazizhedia/Azkar/actions/runs/50984958956
- Artifact: `azkar-build19-debug-apk` (artifact `17515463803`).
- APK: `Azkar_v0.3.0-dev_build19_debug.apk`; application ID `ai.bfb.azkar.debug`; version `0.3.0-dev`; build `19`.
- APK SHA-256: `aea9977548f4fd90d71c077c40d14f509101dfaa6af80113c13153aa6b29eefe`.
- Stable signing certificate SHA-256 unchanged: `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`.
- No tests and no emulator were run. Real-device behavior and tafsir download/install/readback remain user acceptance items.


## 2026-12-22 — Quran sharing completion and 3D depth control (main)
- [x] Route multi-ayah text sharing through the existing attachment-options dialog instead of plain-text-only sharing.
- [x] Attach available translation, installed tafsir, and word meanings per selected ayah, retaining source and license details.
- [x] Preserve selected ayahs and surface a clear error when requested tafsir is missing for any selected ayah.
- [x] Add a persisted 0.5×–1.8× 3D depth control and apply it to page, text, Surah, Juz/Hizb navigation, and media-player cards.
- [x] Keep all work on `main` and reuse the existing Quran reader/share/settings files; no new branch or source file.
- [ ] Source compile/CI verification (not run in this user-authorized source-only pass).
- [ ] Device acceptance: single/multi text and image sharing, attachments, export-to-Adhkar, long-press, player, independent 3D switches and depth persistence.
- [ ] Continue remaining V2 defects from the existing roadmap; no APK build until explicitly requested.


- **Build-policy exception to watch:** push-triggered run `50990918887` started automatically on `main`; latest status observed was Android SDK setup, before APK assembly. It was not manually triggered, and no APK artifact was confirmed. Cancel it in GitHub Actions if still active; do not initiate another build.


## 2026-12-22 — Mainline consolidation and APK-trigger guard

- [x] Confirm the Adhkar shelf system-Back handler is already present on main; it traverses subgroup/list levels and restores Daily Plan V2 or Prayer sessions to their owning screen. No branch transplant was needed.
- [x] Review the current Quran single/multi text-share and image-template flows in the existing QuranReaderScreen.kt; keep the current implementation in place and do not duplicate it.
- [x] Complete the source-only multi-ayah text-share attachment path and persisted 3D depth control as recorded above.
- [x] Change the APK workflow so push events cannot assemble an APK by default. An APK job now runs only through explicit workflow_dispatch or a commit message containing [build-apk].
- [ ] Device acceptance remains open for Adhkar Back, Quran text/image sharing, attachment combinations, media playback, and 3D appearance. No device acceptance is inferred from source inspection or CI.
- [ ] Continue the remaining V2 Create/View/progress/calendar defects from the existing backlog; do not open a side branch and do not build unless explicitly requested.

**Unrequested automatic workflow incident:** push commit a3eddb5b6b7d1469c7b84304aa5715178941b044 triggered run 50990918887 before the workflow guard was added. It completed successfully and uploaded artifact 17518489606. This was an automatic repository workflow, not a requested build. The new guard prevents future source pushes from doing this by default.


- Workflow-guard verification: push run 50992952187 for guard commit 8c203d6b81ddf50c4ea8e4d39df9c2ac8b73bf3e completed with conclusion `skipped`; no APK job ran from the guard change. The separate Android Verification and Release Candidate workflow was also skipped for that commit.


## 2026-12-22 — Quran player placement and 3D depth follow-up (main)
- [x] Make the existing Quran media player persistent by default when the verified Quran text package is loaded.
- [x] Place the player directly below the reading surface and above the page footer in both reader layouts; let the ayah list consume only remaining height.
- [x] Keep play/pause, stop, seek, volume increase/decrease, searchable reciter selection, and offline-surah library in the same player.
- [x] Add subtle perspective/depth layering to existing Quran page/text/navigation/footer/player cards without creating parallel UI or new files.
- [x] Synchronize player state after audio-focus loss and detach MediaPlayer listeners during release.
- [x] Confirm the source push triggered no APK build: run 50996340126 and workflow run 50996340271 both concluded `skipped` (all four Android workflow jobs skipped).
- [ ] Device acceptance: verify player position on phone/tablet, reciter search, playback/pause/stop/seek/volume, offline playback, audio-focus interruption, and visual 3D depth/toggles. No APK, tests, emulator, or runtime verification was performed in this pass.


## 2026-12-22 — Daily Plan V2 Quran target selection repair (main)
- [x] Replace popup-based Surah/Juz/Hizb selection nested inside the editor dialog with an inline selector so option taps stay within the same dialog.
- [x] Add Surah search by name/number and safe fallback labels for incomplete name maps.
- [x] Remove unsafe `getValue(number)` and the brittle all-114-keys equality gate.
- [x] Move offline Quran package loading and target page-range resolution off the UI thread; guard against repeated taps while resolving.
- [ ] Runtime acceptance: add one-time and routine Surah, Juz, Hizb, and page-range items; verify save, display, open-at-first-page, return-to-plan, and no app closure/flicker. No build/tests/emulator/device run in this source-only pass.


## 2026-12-22 — Daily Plan V2 Quran authoring acceptance (OPEN)
- [x] Audit and retain the existing routine/non-routine authoring flow; no rewrite from scratch.
- [x] Preserve daily, weekly (weekday selection), monthly (day selection), yearly recurrence, and the existing optional time field.
- [x] Make the time-picker action explicit and repair the Compose selector padding import on `main`.
- [ ] Verify both add paths are visible and usable in the actual V2 screen; save/read back one-time and routine Surah/Juz/Hizb/page-range entries; verify each recurrence and time across dates; open the Quran at the expected location and return to the same plan date. No task is closed before exact-head CI and device acceptance.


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


## Quran reader visual closure — 2026-12-22

- [x] Remove the empty screen-positioned Surah plaque and replace it with QVP-native framing of the original printed Surah headings.
- [x] Add an independent saved enable/disable control for the Surah heading frame.
- [ ] Device review of native frame appearance across pages with one or multiple Surah headings; refine only if the real rendered output needs it.
- [ ] Review existing alternate page-border styles against the approved artwork before treating them as production-quality options.
- Footer's three-card composition remains unchanged.


## 2026-12-23 — Daily Plan V2 Adhkar groups, rules, and reset lifecycle (ACTIVE)

**Baseline verified on `main` at `2da9863f15757180f71253a118ac273346bbb82a`.** Continue the existing V2 implementation; no rewrite.

### Accepted behavior
- Add and manage multiple user-owned Adhkar groups and multiple canonical or personal adhkar in each group.
- A dhikr may be placed in more than one group. Preserve one canonical content record and stable placement/context identities; do not duplicate encyclopedia content.
- Render every group and dhikr using the same ordinary Adhkar reader/card experience, including full Arabic text, count controls, progress, and full-screen reading.
- Keep the original/source count separate from the effective target. Ijtihadi rules modify the target only; they never rewrite completed repetitions or historical progress.
- Rule precedence: general rule → group rule → per-dhikr/per-placement override. A more specific rule wins; retain the original source count and allow reset/revert of overrides.
- Group scheduling supports one-time and recurring appearances (daily/selected weekdays/month days/yearly), optional time, and the applicable morning/evening/throughout-day placement.
- Progress is retained when leaving/reopening the plan. A new scheduled occurrence gets a fresh occurrence counter while prior progress remains in history. Completing a session resets only its active presentation/session counter as explicitly configured; it does not erase the date ledger or lifetime/history totals.
- Operational-day boundary follows the existing user preference (midnight, Fajr, or Maghrib mode); do not introduce a second day-boundary engine.
- Preserve closed-day immutability, V1 historical records, stable package/signing identity, and existing Mushaf UI.

### Closed implementation batches
1. **Group and progress identity foundation (FIRST):** inspect existing group tree and V2 rule/progress wiring; add group membership/placement to V2 authoring; ensure the same canonical dhikr can appear in separate group contexts without sharing an unintended counter. Provide backward-compatible readback for existing date-scoped progress keys.
2. **Group authoring and ordinary reader parity:** create/rename/reorder/hide groups; add existing V11 placements or personal adhkar; reorder members; reuse the ordinary Adhkar card/reader component and keep the plan date/return path.
3. **Ijtihadi target rules:** general, group, and per-placement/dhikr rules; explicit precedence and source/effective target display; target-only recalculation; preserve completed count on target changes.
4. **Scheduling and occurrence lifecycle:** one-time/daily/weekly/monthly/yearly, optional time, morning/evening/custom timing; occurrence identity and fresh counters without deleting earlier progress; day-boundary integration.
5. **Progress, calendar, and closure:** partial completion, undo, session completion, next occurrence, historical read-only view, daily summaries and calendar consistency.
6. **Closed acceptance review:** source review and exact-head quality checks where appropriate; then stop for user APK request and device testing. No APK is built or workflow dispatched by the assistant.

### Exit criteria
- Add multiple groups and multiple adhkar; add one canonical dhikr to two groups and verify separate placement/count contexts.
- Confirm the ordinary reader design and full-width layout are reused.
- Change a target while partially complete; completed count remains unchanged and remaining count recalculates correctly.
- Leave/reopen, cross a scheduled occurrence and operational-day boundary; old progress remains readable and the new occurrence starts correctly.
- Complete/close a day; historical data remains immutable and V1 data remains untouched.
- No APK/build unless the user explicitly requests an APK for testing.

Current execution point: Group-context foundation is merged into `main`; the latest integrated source/test commit is `5e360dd`. V2 Adhkar authoring selects existing user groups; the same V11 placement may exist in multiple groups; card and full-screen reader counters use isolated group contexts; V11 canonical records are persisted as group membership; plan shortcuts and items follow saved group/member ordering. The existing group manager now has long-press drag handles for reordering root/subgroups and adhkar membership; arrow-only ordering controls were removed. Open V2 projections now resolve Adhkar targets from the existing ijtihadi engine, including global/source hierarchy, user-group scopes, and placement overrides; this recalculates targets only and leaves date/context progress ledgers untouched. Date/context occurrence lifecycle is now source-coded: partial sessions resume active counters, full completion resets only active presentation counters, already-complete sessions are reconciled on reopen, cumulative date totals remain, and new dates start fresh. Calendar preview, immutable day-close scoring, and completed-reminder suppression now consume contextual cumulative totals and the same resolved ijtihadi target. Next: source-level review of the integrated changes, then exact-head CI/device acceptance and any remaining calendar/progress defects. No tests, Android compilation, lint, device checks, or APK build have been performed.


## 2026-12-23 — Adhkar recurrence and progress lifecycle source checkpoint

- Recurrence projection is already present for one-time, daily, selected weekdays, monthly selected dates, and yearly dates.
- Progress is isolated by selected operational date and, for user-created groups, by group context. A new due date starts a fresh active counter without overwriting previous dates.
- Completing a session resets active display counters only; date totals and replay-protection history remain. Closed dates reject mutations.
- Remaining closure gates: review notification delivery for optional scheduledAt, inspect recurrence/calendar behavior in the running app, and complete user/device acceptance. Do not create a parallel recurrence or operational-day engine.


## 2026-12-23 — Reminder completion context correction

- V2 Adhkar reminder suppression now checks the item's group-scoped progress context, consistent with its displayed counter.
- Added test source for cross-group isolation and completion behavior. Not run; runtime/device acceptance remains open.


## 2026-12-23 — App experience redesign Phase 0 closed

- Product decisions remain locked: Home has four first-class destinations; Daily Plan is the unified day dashboard; Adhkar is a full replacement of the legacy browse/read experience.
- Read-only route/state/data audit completed against `main` @ `92585c8f9c53e86ec5700e03ffd6998825ea3892`.
- State ownership, back behavior, notification and Prayer handoffs, global-vs-plan counter invariants, user-group V2 protection, performance candidates and pre-migration regression checklist are recorded in `docs/APP_EXPERIENCE_STATE_DATA_AUDIT_2026-12-23.md`.
- Phase 0 is closed. No Kotlin source changes, tests, build, APK, emulator or device run occurred in this audit.
- Next: controlled implementation-readiness review, then introduce the typed navigation/launch context and global/Daily Plan counter adapters with focused tests. Do not redirect live entry points until those contracts are covered.
- Build remains prohibited unless the user explicitly requests it; the latest recorded APK artifact remains Build 21.


## 2026-12-23 — First Adhkar launch-contract implementation checkpoint

- [x] Add typed core-domain Adhkar launch/return request with ordered placement identity, canonical mapping, target overrides, origin and captured date/context.
- [x] Add separate global-placement and Daily Plan date/context session gateway adapters; preserve existing storage keys and date-wide null-context behavior.
- [x] Capture the typed request from existing Daily Plan task and notification entry points without replacing the legacy reader route.
- [x] Preserve collection identity, exact plan date, optional group context, placement-level targets and focused placement in the request; validate that notification return dates match the launched date.
- [x] Add JVM and instrumentation regression test source for request validation, ledger isolation, context separation and closed-date mutation rejection.
- [ ] Run focused tests and compile after explicit authorization; no tests/build were run in this checkpoint.
- [x] Extend Daily Plan callback with stable group ID, actual progress-context ID, all projected task IDs and a return anchor; split mixed-context batches to preserve counter isolation.
- [ ] Connect the captured return anchor to actual dashboard scroll restoration once the dashboard exposes a stable scroll-state owner.
- [ ] Integrate Prayer and Home launch origins, then replace the legacy Adhkar reader/landing and move to the approved four-destination navigation.
- No APK, emulator or device work is part of this stage. The latest recorded APK artifact remains Build 21.


### 2026-12-23 — Grouped Daily Plan handoff closed

- [x] Distinguish user-group identity from progress-context identity at the dashboard boundary.
- [x] Preserve all projected task IDs for multi-item group launches and a singular task ID for one-item launches.
- [x] Capture the group and first task anchor in the return token; no scroll offset is fabricated.
- [x] Keep mixed progress contexts in separate launch batches.
- [ ] Wire return-token restoration to a dashboard-owned scroll state.
- [x] Route active Daily Plan session reads/writes through the typed gateway while preserving presentation-only reset and cumulative totals.
- [ ] Run focused tests/compile only after explicit authorization. No build/APK/emulator/device run.


### 2026-12-23 — Daily Plan gateway integration closed

- [x] Instantiate the Daily Plan session adapter from the captured launch request.
- [x] Route active session count reads and writes through the adapter using the captured date/context.
- [x] Preserve presentation-only reset semantics (active count cleared, cumulative total retained) and existing full-session reset behavior.
- [x] Clear the gateway on all reader exits; retain direct-store fallback for legacy flows without a typed request.
- [ ] Connect ordinary global-placement counter reads/writes to the same session abstraction.
- [ ] Build the replacement Adhkar reader on this contract; keep current visible route until validation.
- No tests/build/APK/emulator/device run.


### 2026-12-23 — Global gateway integration closed

- [x] Global placement counts are initialized through the global gateway.
- [x] Standard reader mutations, completion undo and focus-mode counter writes use the gateway.
- [x] Preserve legacy placement storage keys and existing widget/analytics side effects.
- [x] Add global gateway mutation test source; not run.
- [ ] Build the new Adhkar reader UI on the unified session contract and migrate entry points only after validation.
- No tests/build/APK/emulator/device run.


### Adhkar experience replacement — active

- [x] First visual pass on the active dhikr card: matte layered surface, restrained gold border, clearer title hierarchy; existing interaction callbacks retained.
- [ ] Complete the redesigned reading layout for phone/tablet and light/dark modes.
- [ ] Verify all entry points (home, Daily Plan, prayer/reminder) use the typed launch contract and return to the originating group/item.
- [ ] Validate counter/session behavior and remove remaining legacy presentation only after acceptance.
- Validation status: source-only change; no build/tests/APK/emulator run.


### Adhkar experience replacement — visual pass 2 (2026-12-23)

- [x] Place Arabic dhikr text, basmala, and source reference inside a dedicated inset matte reading surface.
- [x] Align the reader summary header with the matte palette and restrained edge treatment.
- [ ] Finish responsive phone/tablet and light/dark refinement.
- [ ] Complete Home, Prayer, notification and Daily Plan typed handoffs/return restoration before retiring the legacy route.
- [ ] Run approved source/build/device acceptance only when explicitly requested; no APK is authorized in this pass.
- Source commits: `4c16f47c4699c4ddc7688b6ce5b7c7ef46cd6e95`, `0ec666bec54b79551463f1c1e923a7232e6e820f`.


### Adhkar experience replacement — responsive layout pass (2026-12-23)

- [x] Move favorite/note/management actions out of the title row to protect title space on narrow phones.
- [x] Adapt reader progress metrics to a compact two-row layout below 390 dp and a three-column layout on wider screens.
- [x] Preserve existing interactions and counter/session callbacks.
- [ ] Complete real-device light/dark and tablet acceptance after authorization.
- [ ] Finish remaining origin handoffs and return restoration before retiring legacy presentation.
- Source commits: `51619f08910603ad90865216f0bbf390dde3d995`, `56a4ed4f8bdfff4ca7dca17b2f3cdff052e9bd20`.
- No compilation, tests, APK, emulator or device validation in this pass.


### Adhkar experience replacement — landing visual alignment (2026-12-23)

- [x] Align the groups landing hero with the matte surface system and restrained accent edge.
- [x] Reduce excess card elevation without removing the established card hierarchy.
- [x] Preserve collection, subgroup, favorites and reorder behavior.
- [ ] Verify light/dark contrast and tablet presentation on device after authorization.
- Source commit: `e0ad9a0456978af91dbe777d48492bf4778bb2d2`.
- No build/tests/APK/emulator/device validation.

### Adhkar source-count visibility — 2026-12-23

- [x] Keep the source/default repetition count visible in the ordinary collapsed card, even while virtue/source details are folded.
- [x] Label it separately from the effective target and personal progress; display “غير محدد” when the source has no default count.
- [x] Keep this presentation-only; do not rewrite V11, target rules, overrides, or progress.
- [ ] Continue Home/Prayer typed launch handoffs and return-state restoration review.
- Source commit: `b710d7fc908140004958b6e75c60e25522635bee`.
- No tests, compilation, APK, emulator, or device validation.

### Prayer-to-Adhkar typed handoff — 2026-12-23

- [x] Capture Prayer post-prayer Adhkar as a typed `PRAYER_POST_PRAYER` launch with ordered placements and canonical IDs.
- [x] Keep Prayer on the existing global-placement counter ledger; preserve the resolved target snapshot without entering Daily Plan progress.
- [x] Restore Prayer from both toolbar Back and system Back, clearing the temporary handoff state.
- [ ] Route Home morning/evening/favorites shortcuts and general Adhkar landing through the typed contract where appropriate.
- [ ] Connect measured return restoration for origin list/group/item/scroll position before retiring legacy browse presentation.
- Source commit: `80e8ec8b1e3382e43b377798cc3fcfab2b4b4c31`.
- Source-level inspection only; no tests, compilation, APK, emulator, or device validation.

### Home and Adhkar landing typed navigation — 2026-12-23

- [x] Route Home morning, evening, after-prayer, and favorites shortcuts through the shared typed launch contract.
- [x] Route Adhkar landing collection/all-items/subgroup/favorites/user-group selections through `ADHKAR_LANDING`.
- [x] Capture canonical mapping, ordered placements, effective target snapshot, group identity, and the global placement counter mode without merging progress ledgers.
- [x] Honor Home/Adhkar return destinations from toolbar Back and system Back.
- [x] Restore the Adhkar landing list index and pixel offset after returning from its reader.
- [ ] Extend stable return-state restoration to other Adhkar drawer/collection navigation paths, then complete the old-reader replacement review.
- Source commits: `130ca23667c25286cf701f9790a4d6734225ee12`, `eec2dc0ac137846a00c84f673e06fb2baefb4ae6`.
- Source-level verification only; no tests, compilation, APK, emulator, or device validation.

### Prayer system-Back handoff cleanup — 2026-12-23

- [x] Clear the typed Prayer launch request and active session gateway on Android system Back, matching the toolbar Back path.
- [x] Confirm Home morning/evening/after-prayer/favorites shortcuts and Adhkar landing collection/favorites/user-group/subgroup entries already use the typed global-placement launch helper.
- [ ] Continue validating restoration and legacy reader responsibilities before retiring the old presentation.
- Source commit: `5071abf885b8923ae0db5910e20e7c83ceae7ca9`.
- No tests, compilation, APK, emulator, or device validation.

### Folded source repetition metadata — 2026-12-23

- [x] Keep source default count visible while virtue/source details are folded.
- [x] Also expose recorded ijtihadi count, source repetition description, and editorial-review warning in the compact folded summary.
- [x] Keep this informational only; do not apply it automatically over a user's selected target or alter counter progress.
- [ ] Continue the DhikrCard behavior audit and replace the legacy card presentation only after all existing actions are covered.
- Source commit: `c25a4212c67cb5b9242df0436314304f72b04e92`.
- No tests, compilation, APK, emulator, or device validation.

### Daily Plan effective-target fallback — 2026-12-23

- [x] Preserve explicit targets supplied by Daily Plan tasks.
- [x] When a task omits its target, resolve the active effective default (category/subgroup and ijtihadi rules) instead of falling back to the raw package initial value.
- [x] Use the same fallback in the session summary and individual reader card.
- [ ] Continue the DhikrCard behavior audit before retiring the legacy card presentation.
- Source commit: `5eb9694e98fc9b796948768167bd2857b5a3c031`.
- No tests, compilation, APK, emulator, or device validation.

### Folded source repetition options — 2026-12-23

- [x] Keep source-provided selectable repetition options visible in the folded card summary, distinct from the active personal target.
- Source commit: `2814679d5dafa988d2fc4125f27dd1fa69db5dd4`.
- No tests, compilation, APK, emulator, or device validation.


## 2026-12-23 — Adhkar navigation and landing repair

- Replaced the weak collection list with a distinct raised-card landing layout; collection title opens the complete collection in the redesigned reader, while the separate chevron expands only its subgroups.
- Removed the redundant standalone “عرض المجموعة” action.
- Fixed all five remaining legacy level-1 routes: home shortcuts and curtain category actions now open the redesigned reader directly; no `adhkarBrowseLevel = 1` route remains.
- Normalized landing transitions for collections, subgroups, favorites, and personal groups through the existing collection-change handling; typed launch/session and V11 data contracts remain in place.
- Removed the obsolete `open_leaf_groups_directly` setting path, which no longer controlled any valid route.
- Source commits: `29b8293`, `b8c07bc`, `7d07ce9`, `5691a98`, `bb9de98`.
- Build 24 is the next APK validation gate. No emulator or device validation is claimed.


## 2026-12-23 — Adhkar card UI refinement

- [x] Compact unified card header with group name, per-group sequence, recorded title, completion state, and management actions.
- [x] Fold source defaults and repetition statement into expandable virtue/source details.
- [x] Make target number the chooser entry point; distinguish source, ijtihadi, source options, and custom target while keeping progress/reset separate.
- [x] Reduce excess horizontal/vertical padding and retain content-driven card sizing.
- [x] Reuse the existing Appearance palette and individual color controls consistently across adhkar cards.
- [ ] Runtime/device acceptance remains intentionally pending; no build or tests were requested in this source-only pass.

- Follow-up safeguard: the target chooser is enabled only on cards whose existing route owns target edits; Daily Plan cards continue to use their established plan-target editor, avoiding a no-op selection path.


### Cross-screen drag-and-drop ordering — 2026-12-23

- [x] Real long-press drag/drop for top-level Adhkar collections and source subgroups on the redesigned landing.
- [x] Real drag/drop for user-owned root and subgroup order on the landing and in Daily Plan group shortcuts, persisted to the canonical group tree.
- [x] Keep group-member ordering consistent across the group manager, user-group reader, and Daily Plan group sessions; reject drops across different owning groups.
- [x] Preserve the existing side-curtain and standard reader drag ordering; repair custom-group reader persistence to write to the owning group order.
- [x] Add drag ordering to the personal Adhkar library, preserving non-visible records when search is active.
- [x] Reuse existing stores and models; no new route, schema, dependency, or migration.
- [ ] Runtime acceptance on phone and tablet remains pending. No tests, compilation, APK, emulator, or device validation were run in this pass.

- Follow-up: normalized drop insertion semantics across group manager, reader, personal library, and Daily Plan group chips. Main head: `c9ca1de4ad0be3ea11f0ee8e40706bd5f015a39e`; 9 existing paths changed, no new path or branch.

- Final interaction cleanup: removed the old up/down arrow reorder commands; drag handles are the reorder interaction. Source head reviewed: `d56bd45cd4ebd65145e5c324c4ed6237e508bcf9` (10 existing files changed; no new paths).

- [x] Add direct drag/drop for Adhkar task items in Daily Plan, with same-section and same-origin validation and closed-date protection.
- [x] Add direct drag/drop for individual Dhikr members within their user-defined group in Daily Plan; persist to the shared group tree.
- [x] Remove Adhkar up/down arrow ordering controls; keep unrelated Quran/prayer controls unchanged.
- [ ] Runtime acceptance remains pending; no tests, compilation, APK, emulator, or device validation were run.

### Daily Plan correction pass — 2026-12-24

- [x] Remove the two dash marks from Adhkar completion state; place a state-colored dot before the completion label.
- [x] Increase Adhkar card accent visibility and remove outer card shadow.
- [x] Remove nested Daily Plan task-card shadows and strengthen axis-specific fills/borders.
- [x] Resolve Surah names from the installed Mushaf metadata in the Quran editor.
- [x] Resolve Juz/Hizb opening references from installed Hafs ayah metadata and display them in Quran task cards.
- [x] Add drag/drop ordering for multiple Quran items inside the same routine/scheduled rule.
- [ ] Add drag/drop ordering for single-item Quran peer rules and user-defined prayer goals.
- [ ] Audit Daily Plan creation, editing, deletion, progress persistence, reset/closure, and calendar projections end-to-end.
- [ ] Complete visual identity across Adhkar/Quran/Prayer cards and confirm drag/drop runtime behavior on phone/tablet.
- No build, tests, APK, emulator, or device validation in this source-only pass.
- [x] Add drag/drop ordering across Quran peer rules in the same placement/origin, while retaining within-rule item ordering.
- [x] Show installed Mushaf start references in the selected Juz/Hizb controls, not only in the list.
- [x] Add drag/drop ordering for user-authored prayer-goal peer rules; built-in prayer rows and date overrides remain protected.


### Daily Plan performance — remaining work
- [x] Memoize projected section filtering by section, selected axis, and visible prayer IDs.
- [x] Pre-index drag/reorder peer collections and target lookup once per section instead of rescanning for each rendered card.
- [ ] Convert the large dashboard content to lazy composition without breaking drag/drop coordinates, hierarchy, or scroll behavior.
- [ ] Trace selected Adhkar groups through persistence and date projection; ensure every applicable selected group appears without merging distinct progress contexts.
- [ ] Verify Android build and targeted Daily Plan regression tests; do not treat source edits as runtime validation.

### Daily Plan performance and missing groups — updated
- [x] Cache dashboard presentation and repeated group/count calculations during recomposition.
- [x] Resolve applicable recurring and scheduled rules once per date projection instead of filtering them repeatedly.
- [x] Allow the same V11 source placement in distinct user groups, while preventing duplicates inside one group; add regression coverage.
- [ ] Convert the full dashboard scroll surface to lazy composition without breaking nested card layout, drag/drop coordinates, or tablet behavior.
- [ ] Run Android verification and the new instrumentation regression test; current workflow push conditions skip verification unless explicitly triggered.
- [ ] Validate the missing-group case against a real saved plan and device state before closing the issue.

## Daily Plan — V11 source availability (2026-12-24)

- [x] Diagnose why the Adhkar group editor reported that V11 was unavailable.
- [x] Bootstrap the bundled V11 JSON into the local content repository when no V11 package is installed or staged.
- [ ] Run Android verification and test the first-use path on a fresh install/device.
- [ ] Confirm the editor lists the complete V11 placements and can save a new group membership.

### Canonical Adhkar group links in Daily Plan — 2026-12-24
- [x] Add plan-authoring modes to link an existing group or create a named composite group from selected existing groups, then save the plan link without copying Dhikr members.
- [x] Store the group's plan link as one normal V2 Adhkar rule item; date, placement, time, recurrence, and active-until remain independent schedule metadata.
- [x] Support editing a group link while preserving its recurrence and active range.
- [x] Replace the three old Daily Plan Adhkar presentations with explicit canonical group links; retain legacy rule/progress data without rewriting it.
- [x] Resolve linked groups recursively and de-duplicate multiple placements by canonical Dhikr ID.
- [x] Add instrumentation/domain regression coverage for group link persistence, editing, and canonical de-duplication.
- [x] Add regression coverage that new group links do not rewrite existing legacy rules, progress ledgers, or frozen closure snapshots.
- [ ] Run core-domain and Android verification; inspect any compile/test failures before declaring complete.
- [ ] Verify a real existing plan with legacy Adhkar items, a new composite group, repeated schedules, counters, and return navigation on phone/tablet. No APK until explicitly requested.


## Current verification gate — 2026-12-24

- Fixed the focus-mode counter `SuspiciousIndentation` lint error in commit `c779f8c`.
- The `[fix]` push did not satisfy the verification workflow condition; dispatch a `[verify]`-tagged source/docs commit to run Kotlin, tests, Android test compilation and lint on current `main`.
- APK and emulator jobs must remain skipped until the user explicitly requests an APK.


## Unified Adhkar drag-and-drop — 2026-12-24

- [x] Consolidate Adhkar drag gesture lifecycle into `UnifiedAdhkarDragHandle`.
- [x] Migrate landing collections/groups, group tree and members, reader, drawer categories/subgroups, and matrix headers/members.
- [x] Apply shared same-scope and block-order policies; retain existing persistence formats and reject invalid cross-owner moves.
- [x] Verify source audit: no separate long-press drag detector remains in the migrated Adhkar surfaces.
- [x] GitHub verification run `51584039664` passed unit tests, Android test compilation, Kotlin compilation, and Lint on `main` commit `8177185`.
- [ ] Physical device acceptance: drag/reorder, nested groups, edge auto-scroll, cancellation, save/reopen persistence, and hidden-item order preservation.
- APK and emulator remain off until explicitly requested.


## 2026-12-24 — Shading audit: root background and conditional overlays

- P0: isolate MainActivity's root auroraBackground routing. Default Emerald Sanctuary currently enters the Aurora radial-gradient fallback even though the function's own comment excludes Emerald screens.
- P1: review Adhkar landing's explicit 4–7dp elevations, shared glass coupling/minimum shadows, and alpha-gradient fills.
- P2: review Daily Plan editor 5–8dp shadow / 1–3dp tonal surfaces and Prayer routine translucent inset surfaces. Modal scrims are expected only while dialogs/drawers/sheets are open.
- P3: compare device screenshots with HarmonyOS display filters/system overlays disabled; no source evidence yet of app-wide Window dimAmount or full-screen floating-bubble dimming.
- Release gate: diagnose persistent full-screen haze separately from card halos, inner tint, and modal-only dimming. See docs/architecture/CROSS_SCREEN_SHADING_AUDIT.md.

## Active work — 2026-12-24

- Cross-screen shading: first shared fixes committed on `main` (Emerald root background isolation; shared glass shadow opt-in defaults to zero). Continue auditing gradients, Material tonal overlays, screen-local elevation and transient state overlays.
- Repository cleanup: inventory all tracked files and references; remove only files proven unreachable from runtime, tests, resources, build scripts, CI, migration and documentation. Preserve historical archives and source evidence.
- Acceptance: compile/tests/CI before reporting code completion; no APK/emulator unless explicitly requested.


## Active work update — 2026-12-24

- Shading remediation pass 2: root backgrounds no longer paint full-screen radial haze; shared glass primitives use opaque fills and zero default drop shadow; active Adhkar, Daily Plan, Prayer and app-shell surfaces have translucent fills and explicit elevations removed. Preserve borders, semantic selection states, counters, drag targets, custom backgrounds and image protection overlays.
- Safe cleanup: removed six proven-unreachable private composables from `MainActivity.kt` and two imports. Whole-file deletion remains gated on reference, manifest/resource, test, Gradle and CI proof; preserve migration and archive inputs.
- Next gate: no-APK Gradle unit tests, Kotlin/test compilation and lint. No emulator or APK unless explicitly requested.


- Final shading sweep includes Quran study/download/recitation surfaces and Widget Studio. Explicit widget appearance controls and Quran page presentation remain intact.
- File cleanup gate: no entire source file has yet been proven unreachable. Preserve active V2 route, migration payload/mapper, tests, assets and archives; remove only after repository-wide reference and build-input validation.


## 2026-12-24 — Shading remediation and safe cleanup closeout candidate

- [x] Remove full-screen Aurora haze from shared background fallback and prevent route-level Prayer/Quran fallback from reintroducing it.
- [x] Make shared Glass fills opaque and default shadow elevation zero; remove accidental drop/tonal elevation and translucent panel fills across Adhkar, Daily Plan, Prayer, Quran utility dialogs, app shell and Widget Studio.
- [x] Preserve semantic selection, borders, Mushaf page/frame, custom image backgrounds, widget appearance controls and modal-only scrims.
- [x] Remove six unreachable private MainActivity composables and their obsolete imports.
- [x] Complete whole-file reachability review; no entire source file was proven safe to delete. Preserve migration payloads/mappers, active route files, resources, test fixtures, CI/build inputs and archives.
- [ ] Run exact-head no-APK Kotlin/unit-test/Android test compilation/lint verification. No emulator or APK unless explicitly requested.


## Shading remediation — final source sweep 2026-12-24

- [x] Shared Glass fills are opaque and drop shadow is explicit opt-in only.
- [x] Shared icon tiles use opaque theme-surface/accent blends; all three call sites pass the correct base surface.
- [x] Daily Plan accent bar no longer uses translucent fill.
- [x] Remove six unreachable private MainActivity composables and obsolete imports.
- [x] Keep active V2 dashboard, migration payload/mapper/tests, resources and archive evidence protected; no whole-file candidate passed the safe deletion proof.
- [x] Exact-head no-APK Kotlin/unit-test/Android test compilation/lint verification (passed on tested code head `7c899d9`).
- [ ] User visual acceptance on Huawei MatePad and phone. No APK/emulator unless explicitly requested.


## Final root and Daily Plan pass — 2026-12-24

- [x] Remove the residual Home dashboard ambient gradient from non-Emerald themes.
- [x] Replace Daily Plan section/task alpha fills with opaque theme-surface/accent blends.
- [x] Keep progress tracks, selection states, user image protection, Quran page visuals and modal-only scrims as intentional state/feature treatments.
- [x] Exact-head no-APK Kotlin/unit-test/Android test compilation/lint verification (passed on tested code head `7c899d9`).
- [ ] Visual acceptance on target tablet and phone remains pending; no APK or emulator requested.



## 2026-12-24 — Focus counter and bubble cleanup

- [x] Replace the focused-reading circular counter's shaded-looking gradient center with a solid accent fill without changing count/progress behavior.
- [x] Remove in-app orb, bubble-chain and outside-app bubble drop shadows/elevation while retaining highlights, gradients, opacity and interaction behavior.
- [ ] Run exact-head no-APK unit tests, Kotlin/Android test compilation and lint.
- [ ] Visual acceptance on Huawei MatePad and phone remains pending; no APK/emulator unless explicitly requested.

## 2026-12-24 — Remaining Daily Plan shading pass

- [x] Make Daily Plan launch hero badge, empty prompt, calendar row and action cards opaque; preserve highlighted action state using border treatment.
- [x] Remove redundant zero-elevation shadow modifier from shared AdhkarReadingCard.
- [x] Confirm Prayer dashboard, Widget Studio and Daily Plan dashboard have no direct nonzero drop-shadow/elevation declarations in reviewed files.
- [x] Preserve intentional Quran 3D card/page elevations and semantic selection/progress treatments.
- [ ] Run exact-head no-APK verification for the latest commits.
- [ ] Device visual acceptance remains pending; no APK/emulator unless explicitly requested.


## 2026-12-24 — Cross-screen surface alpha root-cause fix

- Found the remaining shared cause of the shading/bleed-through effect: `MainActivity` assigned an alpha-bearing `glassSurface` directly to the global theme palette. Any ordinary Compose surface using `palette.surface` could therefore reveal content beneath it, making unrelated cards and screens look shaded even when they had no shadow modifier.
- The global palette now receives the pre-composited opaque `effectiveGlassSurface`. Saved glass opacity remains meaningful as an opaque color blend, while dedicated Glass components continue receiving the configured opacity/glow treatment. No feature settings or interactions were removed.
- This addresses the confirmed app-wide alpha leak; remaining local semantic tints and intentional Quran page depth are preserved. Device visual acceptance is still required to rule out platform/display-specific effects.
- No APK or emulator run. Exact-head no-APK verification required.


## Exact-head verification trigger — 2026-12-24

- [x] Cross-screen palette surface alpha leak fixed by compositing the configured glass surface against the app background before assigning it to the shared palette.
- [ ] Verify this exact `main` head with Kotlin/unit tests, Android test compilation and lint only. APK packaging and emulator jobs remain disabled.
- [ ] Huawei MatePad and phone visual acceptance remains pending.


## 2026-12-24 — My Appointments implementation

- [x] Use the existing V2 rule store and appointment management screen; do not introduce a parallel scheduler.
- [x] Show one-time dates and active date ranges in appointment details.
- [x] Fix pause/delete for future one-time appointments using their effective date for closure locking.
- [x] Preserve library content and progress when deleting a schedule.
- [ ] Extract shared operational-date resolution from the legacy dashboard source before deleting that old source file; it is still imported by the active V2 route.
- [ ] Run exact-head no-APK unit tests, Kotlin compilation, Android test compilation and lint. No APK/emulator unless explicitly requested.


## Verification trigger — 2026-12-24

- [ ] Verify the My Appointments future-date mutation fix and schedule detail UI on this exact `main` head using unit tests, Kotlin compilation, Android test compilation and lint only. No APK packaging or emulator run.


## 2026-12-24 — Legacy-path retirement, safe step
- [x] Move shared operational-day date resolution out of `DailyPlanDashboardScreen.kt` into `DailyPlanOperationalDate.kt` without changing its API or behavior.
- [ ] Audit every remaining top-level declaration in the legacy dashboard file against all production and test call sites.
- [ ] Retire only the confirmed-dead UI path; preserve any shared logic until migrated and verified.
- [ ] Complete exact-head Kotlin, test-compilation, and lint verification before marking this milestone complete.
- Constraint: no APK build and no emulator unless explicitly requested.


## 2026-12-24 — Appointment boundary compile repair
- Fixed the V2 screen/content ownership boundary: appointment visibility is now passed into the content composable with an explicit state callback, and mutations request a parent refresh through the existing retry callback.
- Fixed nullable `activeUntil` cross-module smart-cast usage in appointment projection.
- CI on the preceding refactor commit exposed these compile errors; exact-head no-APK verification is required before considering this repair validated.


## 2026-12-24 — Appointment refresh lifecycle
- Added the parent's appointment revision token to the V2 content boundary so successful pause/delete operations reload the persisted appointment bundle even when the date projection compares equal.
- Verification must target the latest main head; earlier queued runs are superseded by subsequent commits.


## 2026-12-25 — Daily Plan Adhkar group cards

- [x] Isolate external Quran-source publishing from Adhkar-only commits; retain manual workflow dispatch and trigger automatic collection only when the Quran package builder changes.
- [x] Replace inline group links with independent Adhkar group progress cards while preserving each group's progress context and drag order.
- [ ] Run exact-head no-APK Kotlin/unit-test/Android test compilation/lint verification.
- [ ] Visual acceptance on phone and Huawei MatePad remains pending. No APK or emulator unless explicitly requested.


## 2026-12-25 — Appointment source preservation
- [x] Carry the actual rule origin into appointment entries and reuse it when opening the editor.
- [ ] Run exact-head no-APK Kotlin/unit-test/Android test compilation/lint verification.
- [ ] Complete phone/tablet visual acceptance for Adhkar group cards and the appointments center.
- Constraint: no APK build and no emulator unless explicitly requested.


## 2026-12-25 — Daily Adhkar progress integrity
- [x] Align group card targets, reader target overrides and ijtihadi group rules.
- [x] Prevent group summaries from reading another context's unscoped counters.
- [x] Preserve cumulative daily totals when manually resetting an in-plan counter.
- [x] Reset only the completed session's active counters; isolate unscoped sessions by their member IDs.
- [x] Preserve date-keyed previous-day progress and archive cumulative/active ledgers at closure.
- [x] Exact-head no-APK Kotlin/unit-test/Android test compilation/lint verification (passed on tested code head `7c899d9`).
- [ ] Phone/tablet visual acceptance remains pending. No APK or emulator unless explicitly requested.

## Daily Adhkar — next presentation increment (2026-12-25)
- [x] Clarify schedule editor labels without changing once/daily/weekly/monthly/yearly recurrence behavior.
- [ ] Complete responsive review of the adhkar landing, reader, and linked-group cards on narrow phones and tablets.
- [ ] Validate group opening, deduplication, counters, and per-group progress in the daily-plan display.
- [ ] Keep editorial text unchanged until each wording/source claim is reviewed; distinguish verified content from proposed material.
- [x] Keep long subgroup and saved-group names readable on narrow phones (two-line ellipsis; count and reorder controls retained).


## Adhkar experience — responsive reader and source integrity (2026-12-25)
- [x] Add a narrow-phone reader-header arrangement without removing management or reorder actions.
- [x] Confirm reader section order and source/import counts from the actual main-branch files and regression tests.
- [x] Confirm overlapping memberships are preserved while canonical selection removes duplicate dhikr IDs.
- [x] Run exact-head Kotlin/unit-test/Android test compilation/lint verification (passed on tested code head `7c899d9`; no APK).
- [ ] Complete phone/tablet visual acceptance on device; no APK or emulator unless explicitly requested.


## Responsive Adhkar — compile and weekly recurrence follow-up (2026-12-25)
- [x] Remove the stray Kotlin source token identified by CI in the reader header change.
- [x] Wrap the seven weekly recurrence day choices into two rows on narrow screens.
- [x] Verify current code head with Kotlin compilation, tests and lint (passed on `7c899d9`; later commits are documentation-only).
- [ ] Confirm the reader and weekly editor visually on phone and tablet; device acceptance remains pending.


## Verification follow-up (2026-12-25)
- [x] Remove Kotlin EOF syntax error from the Adhkar reader source.
- [x] Confirm weekly recurrence days wrap into two rows.
- [x] Verify code head with Kotlin tests, Android test compilation and lint (passed on `7c899d9`; later commits are documentation-only).


## Daily Adhkar — verification checkpoint (2026-12-25)
- [x] Exact-main Kotlin compilation, unit tests, Android test compilation and lint passed on `7c899d9` (run `51761583136`).
- [x] Source-review linked-group card counts, cumulative/contextual progress, target resolution, open action and reorder action.
- [x] Source-review appointment filters, pause/resume and schedule-only deletion behavior.
- [ ] Phone/tablet visual acceptance remains pending; no APK or emulator/instrumentation run.

## 2026-12-25 — Build 33 test handoff

- [x] Confirm latest Adhkar and Daily Plan Adhkar changes are already merged on `main`; the four commits after the previous verified code head are documentation-only.
- [x] Reserve build number 33 and switch the APK-only workflow to a fresh Build 33 artifact name.
- [x] Preserve stable installed-app signing identity checks; no signing configuration was replaced.
- [ ] Verify Build 33 APK assembly, package/version metadata, signing certificate, checksum, and artifact upload.
- [ ] User visual acceptance on phone and Huawei MatePad remains pending; no emulator is used.
- [x] Document V2 as the only active Daily Plan UI and keep V1 source only as migration/test compatibility until the retirement gate is met.


## Daily Plan V2 Adhkar — 2026-12-25 consolidation result

- **Closed as implemented on main:** V11 placement selection and group hierarchy; saved-group/composite-group links; duplicate prevention scoped to group; group-aware reader launch; date/context-scoped member counters (increment/decrement/reset); saved ordering; source-count fallback to 1; period/time selection; daily/weekly/monthly/yearly recurrence and optional end date; responsive phone/tablet creation layout.
- **No legacy branch merge required:** relevant old feature/fix branches are stale snapshots or V1/Quran/Prayer work. Their current Adhkar behaviors are superseded by the implementation on `main`. No required missing Adhkar behavior was found in the branch comparison.
- **Branch policy:** `main` only. No old PR is to be reopened. No Adhkar Daily Plan PR remains open. Remote branch refs remain present because this session's GitHub actions do not expose branch deletion; do not claim their refs were deleted.
- **Verification boundary:** source audit only. Device acceptance remains distinct; no APK, emulator, or new CI run was initiated.


## 2026-12-25 — Unified Adhkar authoring entry
- [x] Replace separate Adhkar routine/non-routine creation actions with one **إضافة أذكار** action.
- [x] Keep one-time and daily/weekly/monthly/yearly scheduling inside the Adhkar editor.
- [x] Preserve Quran and Prayer creation flows and existing V2 storage compatibility.
- [ ] Run exact-head no-APK Kotlin/unit-test/Android-test-compilation/lint verification.
- No APK or emulator unless explicitly requested.


- Verification request for the unified Adhkar authoring change: Kotlin compilation, unit tests, Android test compilation and lint only; APK packaging and emulator remain excluded.


## 2026-12-25 — Adhkar picker refinement
- [x] Organize the V11 selection list as collection → subgroup → dhikr cards.
- [x] Show the source repetition count on each dhikr card; retain source wording and ×1 fallback.
- [x] Use layered 3D borders/edge strips with zero shadow and zero tonal elevation.
- [ ] Exact-head Kotlin/unit-test/Android-test-compilation/lint verification pending; no APK or emulator.


- Exact-head verification trigger for the shadow-free 3D Adhkar picker and source repetition-count display; Kotlin compilation, unit tests, Android test compilation, and lint only. APK/emulator remain excluded.

- Verification trigger refreshed after the final import-only source correction; run Kotlin/unit tests/Android test compilation/lint on the exact latest `main` head, without APK or emulator.

## 2026-12-25 — App and adhkar text colors

- [x] Add persistent settings for primary app text, secondary app text, and Daily Plan Adhkar card text.
- [x] Add color pickers and theme-default reset in Appearance Studio; apply changes immediately.
- [x] Apply contrast correction against the current background/surface before rendering.
- [x] Repair the Daily Plan Adhkar editor dialog's malformed nesting.
- [ ] Exact-head Kotlin compilation, unit tests, Android test compilation and lint verification pending after the final dialog-scope correction.
- [ ] User-authorized signed APK packaging after verification passes; no emulator.

## Daily Plan Adhkar — card layout and color pass (2026-12-25)

- [x] Preserve all current header data/settings; adjust only the completion mark to filled/outlined states.
- [x] Keep dhikr text directly below the unchanged header.
- [x] Place virtue/source on the right and the unchanged target-first counter on the left in one row.
- [x] Place the Tasbeeh button below that row; preserve counter actions and focus-mode behavior.
- [x] Apply existing configurable text/accent colors consistently with contrast correction.
- [x] Keep completion green isolated to the header status; preserve selected accent on the counter and Tasbeeh action.
- [ ] Exact-main Kotlin compilation, unit tests, Android test compilation and lint, followed by the signed update-compatible APK. Build trigger is the next commit; emulator remains excluded.


## 2026-12-25 — Build 36 release gate
- [x] Reserve Build 36 on `main` without changing the app version or signing identity.
- [x] Carry forward the approved Daily Plan Adhkar card layout and configurable text-color controls.
- [ ] Pass exact-head verification and pinned signing-certificate validation.
- [ ] Produce and verify the update-compatible signed Build 36 APK artifact.
- No emulator/device automation.


## 2026-12-26 — Daily Plan acceptance repair

- [x] Add direct creation of a named group from the V11 dhikr selected inside the Daily Plan editor.
- [x] Store unique canonical dhikr IDs in the group; preserve one canonical record and reference it from multiple groups.
- [x] Keep existing group-link and composite-group paths intact; leave Quran and Prayer flows unchanged.
- [x] Add domain test coverage for canonical group membership.
- [ ] Run exact-main Kotlin compilation, unit tests, Android test compilation, and lint. Emulator excluded.
- [ ] Re-audit the actual active card rendering and color propagation against the accepted card/header layout; do not claim completion based on the presence of existing source files.
- [ ] Only after verification and source audit, prepare one new APK if the user requests it.


## 2026-12-26 — Daily Plan group-card integration

- [x] Render the approved Daily Plan Adhkar card for each canonical member in the active V2 linked-group view.
- [x] Bind increment/decrement/reset to date- and group-context progress storage.
- [x] Keep canonical IDs manageable while retaining legacy placement-ID aliases.
- [ ] Exact-main Kotlin compilation, unit tests, Android test compilation, and lint. Emulator excluded.
- [ ] Confirm the three requested outcomes together on a real phone/tablet APK: card layout visible, app/card colors visibly respond to Appearance settings, and new groups can be created from selected adhkar.
- No new APK until the source verification gate passes and user asks for the package.


- [x] Adding selected V11 adhkar to an existing group updates the group's canonical membership and reuses an existing date link instead of duplicating it.
- [x] Ungrouped one-off adhkar render through the same Daily Plan card; linked-group members are deduplicated against them.


- [x] Resolve canonical group IDs in the editor preview and map them to one V11 placement for reader launch.
- [x] Keep existing group collections and visibility restoration compatible with canonical IDs and legacy placement IDs.
- [ ] Exact-head Kotlin/unit-test/Android-test-compilation/lint verification after the compatibility pass; no APK/emulator.


## V12 source reconciliation — 2026-12-26

- [x] Preserve the active 28 master-matrix groups and 579 placements; do not activate a taxonomy change without approval.
- [x] Preserve the 26 actual workbook tabs separately: 605 source rows, 588 canonical placements after same-tab deduplication, 591 after the approved 210 split.
- [x] Preserve the 19 master records absent from actual tabs under their original matrix memberships.
- [x] Record the approved 210 split as 210/409/410/411 at source-tab positions 17–20 in `أذكار وأدعية الصلاة`.
- [ ] Obtain approval: keep 28 master groups or switch the app to 26 actual workbook tabs.
- [ ] Complete exact Quran text for the 27 omission-marked records; no guessed text.
- [ ] Complete exact-head Kotlin/unit-test/Android-test-compilation/lint verification; no APK/emulator.
- Audit: `docs/content/V12_SOURCE_MEMBERSHIP_AND_QURAN_AUDIT_2026-12-26.md`.
## 2026-12-26 — Daily Plan Adhkar card correction

- [x] Keep the card header limited to completion status (`مكتمل` / `غير مكتمل`).
- [x] Remove the duplicate progress value from the header; retain the target-first counter in its dedicated row.
- [x] Preserve virtue/source beside the counter and the tasbeeh action below.
- [ ] Complete exact-main Kotlin compilation, unit tests, Android test compilation, and lint through the `[verify]` CI gate; no emulator and no APK.

## 2026-12-26 — Daily Plan completion marker
- [x] Make completed status visibly filled green and incomplete status visibly hollow in the existing card header.
- [ ] Run exact-main Kotlin compilation, unit tests, Android test compilation, and lint. No APK or emulator.

- Verification trigger: run Kotlin compilation, unit tests, Android test compilation, and lint on this exact `main` head; APK packaging and emulator remain excluded.
- [x] Add a centered white check mark inside the filled green completed-status circle; keep the incomplete circle hollow.
- [ ] Exact-main Kotlin compilation, unit tests, Android test compilation, and lint.


- Verification trigger: exact-main quality gate for Daily Plan Adhkar card text themes (`98f3419`) and the documentation commits above.

- Re-trigger exact-head verification after the V12 content commit; card text theme source remains present on `main`.



## 2026-12-26 — Status integration complete; content corrections next

- [x] Add explicit editorialStatus to all 388 V12 records.
- [x] Import VERIFIED / UNDER_REVIEW / IJTIHAD / REJECTED statuses from V12 JSON.
- [x] Add Android asset-import assertions for representative status categories.
- [ ] Correct the 271 under-review records in closed batches, beginning with fully verified wording/count/context corrections.
- [ ] [x] Complete the 14 incomplete Quranic texts and three truncated supplications identified in the audit.
- [ ] Split composite records and preserve source variants, source IDs, and original group placements.
- [ ] Reconcile duplicate records and count variants.
- [ ] Run import/unit/compile/lint validation; do not build APK or run emulator unless explicitly requested.

**Current V12 status counts:** 90 verified · 252 under_review · 39 ijtihad · 7 rejected.


## 2026-12-26 — Text completion milestone

- [x] Complete 14 incomplete Quranic texts from Mushaf references.
- [x] Remove stray ellipsis markers from 10 complete Quranic texts.
- [x] Complete sleep supplication 305, istikhara 343 (Bukhari 1166), and Arafah text 350 (disputed grading retained).
- [x] Mark partial duplicates 52→53, 159→158, 344→343 without deleting source rows.
- [ ] Split composite record 342 into independently sourced supplications.
- [ ] Consolidate duplicate records while preserving all source IDs and group memberships.
- [ ] Correct remaining 252 under_review records in batches, prioritizing confirmed wording/count/context.
- [ ] Run importer, unit, compilation, and lint validation. No APK or emulator unless explicitly requested.

**Current status:** 90 verified · 252 under_review · 39 ijtihad · 7 rejected.


## 2026-12-26 — Daily-plan card theme verification

- [x] Confirm six preset adhkar text themes and the existing custom HEX picker remain on `main`.
- [x] Confirm the completed/incomplete circular status indicator remains on the daily-plan card.
- [ ] Run CI verification for the current main state; APK and emulator remain out of scope unless explicitly requested.


## Remaining content tasks

- [x] Complete all incomplete Quranic and truncated supplication texts identified in the audit.
- [ ] Consolidate partial duplicate rows 52→53, 159→158, and 344→343 while preserving group placements/source IDs.
- [ ] Split composite record 342 into its distinct sourced supplications.
- [ ] Continue clearing 252 under_review records by correcting wording, source, count, timing, and context.

- [x] Record the six card text themes and preserved completion indicator in PROJECT_STATE.md and CHANGELOG.md.

<!-- [build] Retry signed APK after swipe-cancel compile fix 2ad057e -->
<!-- [build] signed APK retry after compile correction -->


## 2026-12-26 — Adhkar authoring isolation checkpoint
- New group creation now uses the dedicated `DailyPlanAdhkarGroupFirstDialog.kt` component; old link/composite-group authoring state is absent from that component.
- The former mixed editor is retained under the explicit legacy name for records that were already saved as group links, so their existing data remains editable rather than being discarded.
- Next gate: compile + tests + lint, then a tablet/phone APK validation. The GitHub push workflows for this source-only ref were skipped, so automated verification has not yet run.


## Closed work item — replace legacy Daily Plan adhkar groups (2026-12-26)
- [x] Remove legacy mixed editor and group-link mutation API.
- [x] Persist group names and IDs on V2 plan members; stop Daily Plan from loading/writing the global user-group tree.
- [x] Reset selection state on every new-group entry and remove old forced-selection logic.
- [x] Purge legacy group-linked members from active V2 rules and date overrides.
- [x] Render group cards and member lists from V2 plan members; de-duplicate canonical dhikr IDs.
- [x] Add regression test for new-group persistence and legacy-item purge.
- [ ] Pass CI (unit tests, Kotlin compile, Android test compile, lint).
- [ ] User device acceptance test after a later authorized APK build.


## 2026-12-26 — Unified adhkar group editor
- [x] Define one interaction contract for all user-created group create/edit flows.
- [x] Record data-preservation and add-new-dhikr requirements.
- [x] Extract shared searchable/reversible member picker and integrate it into Daily Plan.
- [ ] Integrate shared picker/editor into global user-group manager; combine details and member editing.
- [ ] Add new personal dhikr from the member picker; ensure immediate selection and stable single record.
- [ ] Migrate any remaining user-facing group creation entry points to the shared component.
- [ ] Remove duplicate/legacy editors after all callers migrate.
- [ ] Add regression tests and pass exact-main Kotlin/tests/Android-test compilation/lint.
- [ ] APK/device acceptance only after explicit build request.
- Specification: `docs/daily-plan/UNIFIED_ADHKAR_GROUP_EDITOR_2026-12-26.md`.
- Exact `main` head `c965427133dda4e25cefa77c4226b4c20ba50f0d` passed the `Android Verification and Release Candidate` workflow (`51944339465`).
- Kotlin compilation, unit tests, Android test compilation, and lint all passed; reports uploaded.
- Stable signing-key verification, APK build, and emulator instrumentation were skipped by workflow design. No APK was produced and no emulator was run.
- Remaining acceptance gate: install/test on phone and Huawei MatePad (portrait/landscape), verify the full Create/View/Done flow and Quran reader return behavior. Build an APK only after explicit user request.

## 2026-12-26 — Schedule validation hardening

- [x] Require at least one selected weekday for Quran weekly recurrence.
- [x] Include Quran schedule end-date validity in the save gate.
- [x] Confirm equivalent weekly/end-date validation in Adhkar and Prayer editors.
- [x] Exact-head Kotlin compilation, unit tests, Android test compilation, and lint passed on `c965427` (`51944339465`).
- [ ] Device acceptance on phone and MatePad; APK only after explicit request.

---

## 2026-12-26 — Phone responsiveness and named Adhkar cards

- [x] Wrap schedule choices into responsive rows for narrow phone screens.
- [x] Give saved Adhkar group headers larger titles, color tint, and 3D elevation.
- [x] Apply consistent restrained 3D depth to Create cards, Adhkar group cards, and Quran target cards.
- [ ] Exact-head Kotlin compilation, unit tests, Android test compilation, and lint.
- [ ] Device acceptance on phone and MatePad; APK only after explicit request.

---

## 2026-12-26 — Visual and terminology cleanup

- [x] Remove all user-visible routine/non-routine labels and replace them with schedule frequencies.
- [x] Apply restrained 3D elevation and axis-specific colors to Create cards.
- [x] Keep Quran target cards prominent, tappable, and highlighted on reader return.
- [x] Preserve Prayer's existing accounting while using the shared schedule vocabulary and AM/PM time display.
- [ ] Exact-head Kotlin compilation, unit tests, Android test compilation, and lint.
- [ ] User device acceptance on phone and MatePad. APK only after explicit request.

---

## 2026-12-26 — Daily Plan group-first flow and legacy boundary

- [x] Ask for and confirm the Adhkar group name before browsing the V11 encyclopedia.
- [x] Collapse encyclopedia sections and subgroups by default.
- [x] Allow combined selection of existing groups/subgroups and individual adhkar in the named group.
- [x] Remove the obsolete after-selection group-name flow.
- [x] Mark the V1 task/dashboard model as migration-only; keep V2 as the sole active Daily Plan UI.
- [x] Use AM/PM for Prayer time selection/display while preserving 24-hour storage.
- [x] Render saved Adhkar groups under the chosen group name with the dedicated Adhkar reading cards.
- [ ] Finish remaining visual polish for Adhkar group headers and the full View workspace.
- [ ] Run exact-head Kotlin compilation, unit tests, Android test compilation, and lint. No APK or emulator.

**Current status:** implementation checkpoint committed on `main`; exact-head CI is pending.

---

## 2026-12-26 — Quran group cards and return-state continuity

- [x] Show Quran targets as large, colored 3D cards with prominent canonical labels.
- [x] Open the Quran reader by tapping the card itself.
- [x] Persist and restore the selected plan date, workspace, axis, scroll offset, and last-opened card.
- [x] Mark completed Quran targets with a visible check and completion label.
- [x] Complete group-tree selection for multiple existing groups/subgroups and individual adhkar in one named group; all source sections/subgroups start collapsed.
- [ ] Run exact-head Kotlin compilation, unit tests, Android test compilation, and lint. No APK or emulator.

**Current status:** source implementation committed on `main`; exact-head verification is the next gate.

---

## 2026-12-26 — Daily Plan group-first schedule redesign

- [x] Replace Quran and Prayer's two creation actions with one action per axis.
- [x] Replace visible routine/non-routine choices with one-time/daily/weekly/monthly/yearly schedule choices inside each editor.
- [x] Ask for and confirm the new Adhkar group name before the encyclopedia selection flow.
- [x] Allow selected existing group membership and individual V11 canonical adhkar to be composed into the named group.
- [x] Preserve V2 stores, progress ledgers, closed-day archives, prayer-accountability records, and read-only V1 migration boundary.
- [ ] Complete the unified multi-group/subgroup/individual selector and collapsed-by-default hierarchy.
- [ ] Replace compact Quran rows with large named 3D cards and verify reader return-state/completion ring behavior.
- [ ] Run exact-head Kotlin compilation, unit tests, Android test compilation, and lint. No APK or emulator.

**Current status:** first implementation pass committed on `main`; verification pending. See `docs/daily-plan/DAILY_PLAN_GROUP_SCHEDULE_REDESIGN_2026-12-26.md` for the closed roadmap.

---

## 2026-12-26 — Adhkar card unification

- [x] Add global New / Classic card selection in Appearance Studio, defaulting to New.
- [x] Use the shared new presentation for standard Adhkar reading and Daily Plan Adhkar sessions.
- [x] Restore management actions, reorder, completion dismissal, verification state, source/virtue/repetition details, and responsive/reduced-motion behavior in the new card.
- [x] Persist the choice without touching content, counter, or session records; add default and persistence tests.
- [ ] Re-run Kotlin compilation, unit tests, Android test compilation, and lint after fixing swipe-state compilation errors. The `[build]` commit below triggers verification followed by the signed APK job; emulator remains disabled.

## 2026-12-26 — Daily Plan V11 source restoration

- [x] Restore V11 as active runtime source so saved Daily Plan references resolve to their original canonical adhkar IDs.
- [x] Keep V12 separate and inactive until documentation/review and merge approval are complete.
- [ ] Verify Kotlin compilation, tests, Android test compilation, and lint on the exact updated `main` head.
- [ ] Build APK only after explicit request and successful verification.

## 2026-12-26 — Daily Plan card routing

- [x] Isolate ordinary Adhkar card from Daily Plan card presentation.
- [x] Route Daily Plan reader sessions to `DailyPlanAdhkarCard`.
- [x] Connect the selected adhkar text color to the dedicated card with contrast protection.
- [ ] Verify exact-main Kotlin compilation, unit tests, Android test compilation, and lint.
- [ ] User device review after a future explicitly requested APK.

**Current status:** routing source committed; verification pending. No APK or emulator run.

---

## 2026-12-26 — Daily Plan card text color themes

- [x] Add multiple selectable writing-color presets for the Daily Plan Adhkar card.
- [x] Reuse the existing persisted adhkar text color preference; retain custom color selection.
- [x] Keep automatic contrast protection and leave card geometry/header/counter behavior unchanged.
- [ ] Run exact-main Kotlin compilation, unit tests, Android test compilation, and lint.
- [ ] Review the resulting card on device after the user installs a future explicitly requested APK.

**Current status:** source implementation committed as `98f3419`; quality gate pending. No APK or emulator was run.

---

## 2026-12-26 — V12 verified-content correction (next milestone)

- [x] Review all 388 canonical records and document source/wording/grade/count/time/context decisions.
- [x] Identify weak, disputed, mawquf, and ijtihadi entries that must not be labeled as verified Prophetic adhkar.
- [x] Identify duplicates, composite texts, unsupported counts, and timing/occasion mismatches.
- [ ] Apply approved corrections to the V12 canonical JSON on main; preserve source IDs and all original group memberships.
- [x] Complete the 14 incomplete Quranic texts identified in the audit using a trusted Mushaf source; remove stray ellipses from complete verses.
- [ ] Complete supplications 305, 343, and 350 from their verified source texts.
- [ ] Split composite records 342 and other mixed/variant texts; keep each narration wording tied to its own source.
- [ ] Consolidate duplicate canonical texts without losing source IDs, count variants, or group placements.
- [ ] Keep weak/disputed/ijtihadi entries clearly separate from the verified Prophetic set; do not label a mawquf athar as marfu.
- [ ] Update importer/tests and validate expected canonical records and group placements after migration.
- [ ] Run Kotlin compilation, unit tests, Android test compilation, and lint. No APK or emulator unless explicitly requested.

**Current status:** audit complete; data correction and app integration are the next closed milestone. Do not start unrelated UI work during this milestone.

---

## 2026-12-25 — Daily Plan visibility and ijtihadi settings ownership

- [x] Keep completion semantics: clear active presentation counters on full-group completion; preserve target counts and date-scoped cumulative totals.
- [x] Invalidate the visible adhkar projection when session-hidden or session-dismissed membership changes, so completed group members can reappear after reset/re-entry.
- [x] Consolidate ijtihadi enablement, conditional rules, group targets, and placement overrides under **إدارة الأذكار** only.
- [x] Remove duplicate ijtihadi controls from general Settings while retaining all existing saved preference keys/data.
- [x] Verify group-target writes with commit + read-back and display errors instead of crashing.
- [x] Add a completed-group visibility restoration regression test.
- [ ] Run exact-head Kotlin compilation, unit tests, Android test compilation, and lint. No APK or emulator.

---

## 2026-12-25 — Correct the Daily Plan Adhkar redesign

- [x] Add a dedicated `DailyPlanAdhkarCard`; stop reusing the legacy `AdhkarReadingCard` for the active Daily Plan V2 adhkar display.
- [x] Keep target-first progress semantics (`target / achieved`), target editing, progress actions, group title and adhkar content.
- [x] Use the persisted adhkar text-color setting in the dedicated card with contrast protection; retain existing primary and secondary text settings.
- [x] Keep one Adhkar add entry point; recurrence/one-time remains an editor choice, not a second creation path.
- [ ] Verify exact-main Kotlin compilation, unit tests, Android test compilation, and lint.
- [ ] Inspect the complete card and small-screen Create/View presentation after verification.
- [ ] Only then increment the build and produce the user-requested APK. No emulator.

## 2026-12-25 — Daily Plan Adhkar reader card

- [x] Reuse the established Adhkar reading card rather than create a parallel design.
- [x] Add group name and member sequence to the header while preserving the existing reader content.
- [x] Show target/completed in that order; tapping the target opens its editor and target changes persist through the V2 rule repository.
- [x] Stop the increment action at the target and show `اكتمل` only after reaching it.
- [x] Apply shadow-free layered 3D edges only to Daily Plan cards.
- [x] Keep Quran, Prayer, and bubble paths unchanged.
- [ ] Run exact-head Kotlin compilation, unit tests, Android test compilation, and lint only. No APK or emulator.

## 2026-12-25 — Status reconciliation (supersedes stale pending labels below)

- [x] Daily Plan Adhkar responsive review: completed; do not reopen phone-width review or group-card review as new work.
- [x] Appointment editor and narrow-screen presentation review: completed in the current work cycle.
- [x] Prior-day progress isolation: implemented in the date-scoped store and closure snapshots; covered by regression tests.
- [x] Exact product-code head verification: run [51761583136](https://github.com/Mohammedazizhedia/Azkar/actions/runs/51761583136) passed on `7c899d9`; compare confirms the 10 later commits through `814b51c` changed only build metadata/workflow and project documentation, not Kotlin product sources.
- [x] Daily Plan V2 remains the only active runtime. Do not reopen or re-merge historical PRs (#26, #78, #89, #139, #228, #249) as work items; they are provenance, not a current backlog.
- [ ] Remaining implementation is limited to the specific unfinished items in the active Adhkar experience redesign. Do not treat completed Daily Plan work or legacy test-retirement as blockers for that scope.
- No APK or emulator is authorized by this status correction.

---

## 2026-12-25 — Daily Adhkar progress and small-screen review

- [x] Preserve explicitly customized per-dhikr targets when opening Daily Plan sessions.
- [x] Separate active session counters from date-scoped cumulative achievement totals.
- [x] Display cumulative totals on linked-group cards after session completion/reset.
- [x] Scope contextual reset to completed member IDs; preserve other members and cumulative totals.
- [x] Add regression coverage for scoped reset and total preservation.
- [x] Allow long group names to wrap to two lines on narrow screens.
- [x] Preserve appointment rule origin when editing; do not infer origin from recurrence type.
- [ ] Run exact-head Kotlin compilation, unit tests, Android test compilation and lint.
- [ ] Finish responsive review of appointment editor and group cards on narrow phone widths.
- [ ] Confirm prior-day progress is isolated and remains readable when switching plan dates.
- No APK or emulator unless explicitly requested.

## 2026-12-25 — Daily Plan quality gate and legacy audit

- [x] Verify Kotlin compilation, unit tests, Android test compilation, and lint on the exact main head (commit `c2178db`).
- [x] Verify Quran offline tafsir package collection and publication.
- [x] Confirm the V1 migration reader still depends on typed legacy payload mapping; preserve this compatibility path.
- [ ] Complete static small-phone responsive review of Create / View / Achievement.
- [ ] Replace or retire tests that depend on the obsolete `DailyPlanStore` and legacy task helpers before removing `DailyPlanDashboardScreen.kt`.
- [ ] Re-run full call-site audit and CI after any legacy-source migration.

## 2026-12-24 — Appointment-management closeout (verification pending)

- [x] Add all/today/other-days/paused filters.
- [x] Preserve recurrence, date range, and saved appointment values when opening the editor.
- [x] Persist recurrence and end-date changes for existing Adhkar appointments.
- [x] Isolate one item's schedule changes from sibling items in routine and scheduled rules.
- [x] Apply the same isolation to linked-group rule edits.
- [x] Add routine and scheduled-rule regression tests.
- [ ] Confirm CI quality workflow for the latest commit.
- [ ] Finish responsive visual review of the complete Create / View / Achievement workspaces before declaring the full UI done.
- [ ] Resume legacy-source migration only after each remaining helper has a verified V2 or test-only replacement.

## 2026-12-24 — Schedule edit isolation

1. [x] Split an edited item from a shared rule when its recurrence or end date changes.
2. [x] Verify sibling items retain their original recurrence and active range in regression coverage.
3. [ ] Run Kotlin compilation, unit tests, Android test compilation, and lint in CI.

## 2026-12-24 — Appointment edit lifecycle

1. [x] Add appointment filters and accurate active-range counts.
2. [x] Hydrate saved recurrence, one-time date, and active-until values in the editor.
3. [x] Persist recurrence and end-date edits through the V2 repository.
4. [x] Preserve unchanged recurrence anchors and intervals.
5. [x] Add regression coverage for recurrence and end-date persistence.
6. [ ] Run Kotlin compilation, unit tests, Android test compilation, and lint in CI.
7. [ ] Complete responsive visual review of the entire Daily Plan workspace.

## 2026-12-24 — Appointment management UI completion

1. [x] Add appointment list filters: all / today / other active days / paused.
2. [x] Hydrate existing recurrence and active-until settings when editing an appointment.
3. [ ] Verify Kotlin compilation, unit tests, Android test compilation, and lint in CI.
4. [ ] Finish responsive and visual review of the complete Daily Plan workspace before closing the UI task.

## 2026-12-24 — Legacy Daily Plan isolation and removal

1. [x] Audit all Kotlin/Java production sources for references to the legacy dashboard support code.
2. [x] Confirm the runtime entry is Daily Plan V2 and the legacy-named file contains no Compose screen.
3. [x] Remove the unreferenced `DailyPlanSchedulePreferencesStore` while preserving its tested data model.
4. [ ] Migrate remaining legacy task/progress/store tests to the V2/domain implementation or dedicated test fixtures.
5. [ ] Re-run the full reference audit, then remove the legacy compatibility source only when production and test references are zero.

## 2026-12-24 — Cross-screen shading: detailed root-cause and release gate

- Issue #250 and docs/architecture/CROSS_SCREEN_SHADING_AUDIT.md now include verified runtime values and screen-level evidence.
- Confirmed causes include shared glass opacity/glow coupling to both gradients and a 0.5dp shadow; icon tiles with 0.5dp minimum shadow; HomeQuickAction with 1dp minimum; Daily Plan axis/selected surfaces at 1dp; optional Home ELEVATED cards at 5dp/6dp; Adhkar alpha gradients that mimic shading despite zero shadow.
- Next implementation sequence: (1) complete repository-wide inventory of shadow/tonal/gradient/overlay call sites, (2) introduce explicit shared surface/depth contract, (3) remove accidental defaults and duplicate nested depth, (4) keep approved 3D through border/edge/surface contrast, (5) add source-level regression checks and visual matrix review.
- This remains a release gate for Adhkar, Daily Plan, Prayer, Home, Settings and shared UI. No per-screen patching, no global flattening, no APK/emulator until explicitly requested.

## 2026-12-24 — Cross-screen shading audit accepted

- **Upcoming release: cross-screen shading root-cause audit and permanent fix** — issue #250. Inventory all shadow/tonal elevation/alpha-gradient/glow layers, trace runtime defaults and settings, separate shadow from tint/glow, remove accidental stacked depth while preserving intentional 3D cards, and verify phone/tablet × portrait/landscape × light/dark. See `docs/architecture/CROSS_SCREEN_SHADING_AUDIT.md`.
- This is an application-wide quality gate spanning Adhkar, Daily Plan, Prayer, Home, Settings, drawers, and shared components. No global flattening or per-screen-only patching.

## 2026-12-24 — Unified Adhkar reorder system (active)

1. [x] Audit independent reader, landing, group-management and member-editor reorder paths.
2. [x] Select validated group-tree persistence as the closest repairable base; document the unified contract.
3. [x] Add shared pure ordering rules and tests for same-scope validation, move semantics, exact membership and hidden-item-safe visible-order merging.
4. [x] Route reader persistence through shared merge policy and recursively resolve nested/composite ownership.
5. [x] Implement one shared Compose drag lifecycle with vertical/horizontal axes, source-row targeting, cancellation and optional edge auto-scroll.
6. [x] Migrate landing collections/subgroups/user groups, group-management siblings, member-editor ordering, reader placements, drawer categories and matrix headers.
7. [x] Route reorder operations through the shared domain policy and existing validated persistence adapters.
8. [x] Remove superseded direct gesture implementations from migrated Adhkar surfaces; preserve all legacy user data and serialized formats.
9. [ ] Run core/Android unit tests, Kotlin compilation, Android test compilation and debug/release lint on the final source head.
10. [ ] Archive any remaining obsolete implementation only after verification and a full call-site audit.
11. [ ] Physical-device acceptance: same-scope moves, nested groups, scrolling, cancel, save and reopen. No APK/emulator until explicitly requested.

**Current status:** unified source migration is complete for identified Adhkar reorder surfaces. Verification and device acceptance remain open.

---

## 2026-12-24 — Unified Adhkar reorder system (active)

1. [x] Inspect independent reader, landing, group-management and member-editor reorder paths.
2. [x] Select validated group-tree persistence as the closest repairable base; document the unified contract.
3. [x] Add shared pure ordering rules and tests for same-scope validation, move semantics, exact membership and hidden-item-safe visible-order merging.
4. [x] Route reader persistence through the shared merge policy and recursively resolve nested/composite ownership.
5. [x] Implement one shared Compose gesture lifecycle with vertical/horizontal axis support, stable target filtering, cancellation and target notification.
6. [x] Migrate landing collections/subgroups/user groups, group-management siblings, member-editor ordering, reader placements, drawer categories and matrix headers to the shared gesture engine.
7. [x] Add edge auto-scroll to the reader, drawer and group-management scroll containers.
8. [x] Route sibling ordering operations through the shared domain move policy; preserve the existing controller persistence adapter and legacy data.
9. [ ] Run core/Android tests, Kotlin compilation, Android test compilation and debug/release lint; resolve all failures before closing.
10. [ ] Archive/remove any remaining superseded paths only after the verification gate and full call-site audit; do not delete legacy data/history.
11. [ ] Physical-device acceptance for drag, drop, scroll, cancellation and persisted order after reopen. No APK/emulator until the user's explicit request.

**Current status:** shared gesture and domain foundations are integrated across the identified Adhkar reorder surfaces. CI and physical-device acceptance remain open.

---

## 2026-12-24 — Unified Adhkar reorder system (active)

1. [x] Inspect the independent reader, landing, group-management and member-editor reorder paths.
2. [x] Select the existing validated group-tree persistence operation as the closest repairable persistence base; document the unified contract.
3. [x] Add shared pure ordering rules and tests for same-scope validation, move semantics, exact membership and hidden-item-safe visible-order merging.
4. [x] Route reader order persistence through the shared merge policy and recursively resolve nested/composite group ownership.
5. [ ] Build one shared Compose drag lifecycle with one coordinate model, stable sibling scopes, target resolution, cancellation and edge auto-scroll.
6. [ ] Migrate landing collection/subgroup/user-group reorder and group-management sibling reorder to the shared drag lifecycle.
7. [ ] Migrate reader placement reorder and group-editor member ordering; persist member order through the same validated contract.
8. [ ] Migrate only the drawer/category reorder surfaces that are semantically part of Adhkar; preserve unrelated drawer behavior.
9. [ ] Archive superseded gesture code after all active call sites are migrated; do not delete legacy data or history.
10. [ ] Run core unit tests, Android compile/test compilation and lint; then close with explicit physical-device drag acceptance. No APK/emulator until the user's explicit request.

**Current status:** shared domain policy and recursive ownership foundation committed; UI gestures remain fragmented and the work is not complete.

---

## 2026-12-24 — Composite Adhkar groups + Daily Plan links (active)

1. [x] Extend the canonical group model/JSON codec/operations with ordered child-group references; retain V2 read compatibility and reject missing references/cycles.
2. [x] Resolve membership recursively in stable order and de-duplicate by canonical Dhikr ID.
3. [x] Add group-management UI to include existing groups without copying or mutating their content.
4. [x] Persist Daily Plan group links as a group ID reference with independent placement, time, recurrence and active date range.
5. [x] Support selecting an existing group in the Daily Plan editor; saving creates only a link, not a copied list of Dhikr items.
6. [x] Replace the old mixed Adhkar presentations with explicit reference-only links to canonical groups; legacy rule/progress records remain stored but are not rendered in the new View.
7. [x] Add coverage for independent schedule links to the same canonical group and shared progress context.
8. [x] Add create-new-group-from-plan flow (custom name + existing group selection); create the canonical composite group first, then persist the plan link, and roll back the new group if link saving fails.
9. [x] Add an Android instrumentation compatibility regression test asserting that adding a canonical group link leaves an existing legacy rule, date-scoped progress ledger and unrelated frozen closure snapshot byte-for-byte unchanged; no old rules or groups are deleted.
10. [ ] Run focused domain/Android tests, Android test compilation, Kotlin compilation and debug/release lint on the latest `main` head. The previous verification run failed at lint; the focus-counter map update was rewritten as explicit statements to remove the suspicious-indentation ambiguity. Close this step only after the fresh verification-only run succeeds. No APK/emulator until the user's explicit review gate.

---

## 2026-12-24 — Daily Plan performance (active)

1. [x] Audit the current View path and identify repeated projection/group/placement lookups.
2. [x] Apply safe pre-indexing on main (commit 97e183deb60ebaf3a286e5282621f8a8ae9e5711).
3. [ ] Refactor the Daily Plan View to lazy, stable-keyed rendering; retain every selected Adhkar group and its hierarchy.
4. [ ] Preserve drag/reorder geometry, progress context, counters, edit/delete actions, and tablet/phone behavior during the list refactor.
5. [ ] Add focused regression coverage for all selected groups, ordering, and progress identity.
6. [ ] Compile and run the relevant tests; request a new APK only at the user's explicit review gate.

## 2026-12-24 — Daily Plan speed + complete Adhkar group display

- [x] Replace repeated Juz/Hizb Ayah-list scans with indexed lookups.
- [x] Replace repeated per-item V11 Dhikr/placement/options searches with remembered indexes.
- [ ] Trace saved user-group membership through authoring, rule storage, date projection and View rendering; identify exactly why some groups are absent.
- [ ] Add regression tests proving all applicable saved Adhkar groups and their members appear in the correct order without merging distinct progress contexts.
- [ ] Reduce full-screen composition cost; evaluate a lazy dashboard list without changing drag/drop, nested scrolling, or progress behavior.
- [ ] Compile and run targeted tests; only then decide whether an APK is needed.
- Status: source optimizations committed on main; missing-group defect and overall responsiveness remain open.

## 2026-12-24 — Adhkar card correction pass 2

- [x] Restore visible card color treatment and elevated styling.
- [x] Increase the actual dhikr reading surface and its inner spacing.
- [x] Put both completion dashes before the completion word; keep the status dot after it and center the group.
- [x] Restore the tasbih progress bar and full-width tasbih action card.
- [x] Restore the personal counter reset control in the footer.
- [x] Keep footer controls on one line: minus, current/target, plus, reset.
- [ ] Build 32 and verify package/version/stable signing certificate.
- [ ] User device acceptance of color, card size, tasbih card and reset placement.
- Build 31 is superseded for this pass; do not use it for acceptance.

---

## 2026-12-24 — Adhkar card layout (user-approved exact arrangement)

- [x] Header is a single horizontal line with three zones: group/sequence/title on the right; completion state, dashes and status dot centered; management/reorder actions on the left.
- [x] Keep the edit control in the upper-left header actions.
- [x] Keep the dhikr body below the header with its full reading space.
- [x] Keep virtue/source/default-count and related metadata in the collapsed details section.
- [x] Footer counter is one horizontal left-aligned row: minus, current/target, plus. Tapping the value still opens target choices.
- [x] Preserve reset through a confirmed action in target options; keep focus-mode counter behavior unchanged.
- [ ] Build 31 and verify package/version/stable signing certificate.
- [ ] User device acceptance of the header alignment, text area, collapsed details and footer.
- Build 30 predates the card-layout changes and is not the acceptance APK.

---

## 2026-12-24 — Device screenshot defect correction

- [x] Review the user's actual Build 29 screenshots and record the visible defects.
- [x] Reduce stacked elevation across the Daily Plan shell, date/navigation surfaces, workspace container, axis cards and selected workspace state.
- [x] Improve contrast for Create-card descriptions and secondary actions.
- [x] Keep aggregate repetition numerator/denominator in left-to-right order inside the RTL reader.
- [x] Reserve the Adhkar reader viewport above the persistent bottom navigation so the bar no longer covers reading cards.
- [ ] Build 30 exact-main APK; verify package, version and stable signing certificate.
- [ ] User device review of Daily Plan and Adhkar reader after installing Build 30; close only after screenshot acceptance.
- Build 29 is successful but predates these corrections; it is not the acceptance candidate. No tests or emulator are included in the APK-only gate.

---

## 2026-12-24 — View workspace fit + accessible touch targets

- [x] Remove horizontal scrolling from View group action chips; allow them to stack within the available width.
- [x] Increase Daily Plan group and adhkar drag touch targets to 48dp without enlarging the visible grip.
- [x] Keep drag calculations anchored to the expanded target center.
- [ ] Build 29 exact-main compile, package/version verification and stable-signature check.
- [ ] Review View and Create on phone portrait/landscape and tablet portrait/landscape in light and dark (8 configurations).
- [ ] Verify no clipping, horizontal overflow, or touch targets below 48dp.
- [ ] Close remaining visual defects from device review before accepting the Emerald Sanctuary V2 implementation.

Build 28 was cancelled during assembly when a newer main push superseded it; it produced no APK and is not counted as a successful or failed compile. Build 27 is the last completed APK gate.

---


## 2026-12-24 — Daily Plan responsive Create + Achievement

- [x] Build 27 exact-main APK compile, package/version check and stable-signature verification.
- [x] Extract reusable Create axis cards for Adhkar, Quran and Prayer.
- [x] Show Create cards in three columns on wide layouts and stacked cards on narrow layouts.
- [x] Add distinct axis progress cards in Achievement without changing aggregation or persistence.
- [x] Centralize Daily Plan card geometry and tune axis accent contrast to 4.5.
- [x] Remove excessive stacked shadows; preserve restrained matte depth.
- [ ] Build 28 exact-main compile and signed APK verification.
- [ ] Review phone portrait/landscape and tablet portrait/landscape in both light and dark themes (8 configurations).
- [ ] Finish View workspace responsive pass and validate no clipped content or touch targets below 48dp.
- [ ] Close remaining visual defects from actual device review before visual acceptance.

Scope: main only; no new route, branch, dependency, schema, migration, package ID, signing key, or Mushaf change. Plan rules, progress stores, closure/archive and V1 fallback remain unchanged.

---


## 2026-12-24 — Emerald Sanctuary visual pass + Daily Plan V2

- [x] Restore the missing Compose background import that caused Build 26 compilation to fail.
- [x] Raise the Daily Plan V2 workspace and give its hero/date/navigation header a layered matte surface.
- [x] Add elevated Create cards for Adhkar, Quran, and Prayer without changing rule-authoring behavior.
- [x] Add depth to View group/item surfaces and the Achievement summary.
- [x] Use light/dark-aware axis accents: emerald / matte gold / calm blue.
- [x] Strengthen the Adhkar reading-card frame and personal-counter surface.
- [ ] Build 27: compile exact main, verify application ID/version/signature, and upload APK.
- [ ] Review actual rendering on phone and tablet in light and dark modes; verify contrast, spacing, clipping, and scroll behavior.
- [ ] Close any visual defects from device review before declaring the Emerald Sanctuary identity complete.

Scope: main only. No new route, branch, storage schema, migration, dependency, or Quran/Mushaf change. Plan rules, progress, completion, closure/archive, and session gateways are unchanged. Source styling is implemented; runtime/device acceptance is not yet claimed.

---


## 2026-12-24 — Content color + Daily Plan V2 visual correction

- [x] Apply theme-derived, contrast-checked color to Arabic dhikr body/title and source/virtue text.
- [x] Differentiate personal completed count, target, progress, and completed state in the adhkar card.
- [x] Add distinct Adhkar/Quran/Prayer accents and tinted Create cards in Daily Plan V2.
- [x] Apply axis color to View group framing, headings, progress controls, reorder affordances, and embedded adhkar cards.
- [x] Frame the Daily Plan date header and date navigation as elevated surfaces.
- [ ] Compile exact main and resolve any Kotlin/Compose issues.
- [ ] Review phone/tablet and light/dark rendering; confirm color contrast and no clipping.
- [ ] Build 26 APK-only after compile, verify package/version/signing identity and artifact.

Scope remains main only. No new branch, route, storage schema, migration, dependency, or Quran/Mushaf change. Daily Plan data/progress/closure behavior is unchanged; this is a presentation pass, not a claim that all responsive acceptance configurations are complete.

---

## 2026-12-23 — Adhkar reader correction batch

- [x] Put personal progress and target on one line; reduce personal-counter spacing and footer height.
- [x] Add a small amount of vertical breathing room to each adhkar card.
- [x] Center the completion label between two short rules on one line.
- [x] Increase the reorder handle hit target and align drag targets with the rendered reader list.
- [x] Preserve resolved ijtihadi placement/rule values when global or category defaults are recalculated.
- [x] Add planner regression tests for ijtihadi target retention.
- [ ] Build 25 APK-only and verify package, version, and stable signing identity.
- [ ] Device acceptance: confirm drag/drop movement and persistence; verify personal target and ijtihadi values remain unchanged after update.

All source changes are being made directly on main; no branch, new feature path, migration, or emulator. Build 24 is complete but predates this correction batch.

---

## 2026-12-23 — Completed-list reset + target retention

- [x] Preserve an existing personal target value even when an older custom-target marker is missing.
- [x] Commit reader/settings target edits durably; keep source defaults separate from personal targets.
- [x] Preserve incomplete-list progress when leaving and re-entering.
- [x] Queue reset only after the whole configured list is complete; reset and reveal it on the next entry.
- [x] Make subgroups follow the parent collection by default; offer a subgroup-only reset scope.
- [x] Add manual reset for one subgroup without changing its targets or historical activity.
- [x] Trigger queued reset when re-entering the same adhkar route from Home.
- [x] Keep a queued parent reset intact when manually resetting one subgroup.
- [x] Keep Daily Plan and Prayer session progress isolated from this global reset cycle.
- [ ] Compile and run focused tests; no build/tests were requested or run in this source-only pass.
- [ ] Validate complete/incomplete behavior and subgroup reset on phone and tablet.

Latest source fixes are on `main`; route re-entry and parent/subgroup pending-reset interactions received an additional source correction. Runtime verification remains pending. No new paths, branches, dependencies, or migrations.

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

- [x] Audit the active `DhikrCard` call site and implementation before changing its presentation.
- [x] Record the behavior contract: personal counter increment/decrement/reset/target edit and source target options; focus-mode counter; favorite; personal note save/delete; personal text/title/virtue/source edit; move-to-trash with undo/restore; completed-item dismissal with undo; completion hide/undo behavior; long-press selection; drag/drop reorder plus existing up/down actions; source/virtue details; source repetition metadata; verification indicator; haptics/sound; and completion progress.
- [x] Extract source repetition facts into reusable `AdhkarSourceMetadata.kt` and wire the existing card to it, keeping source counts/options/review warning separate from personal target/progress.
- [ ] Build the replacement dhikr card around the extracted metadata component and port the audited actions without changing their existing persistence/session callbacks.
- [ ] Switch the active reader to the replacement only after behavior parity is source-reviewed; then retire the old card body.
- [ ] Complete reader list/scroll-anchor restoration and entry/exit regression coverage.
- No build, tests, APK, emulator or device validation was run.

---

## 2026-12-23 — Adhkar landing group coverage follow-up

- [x] Display saved user groups in their persisted hierarchical order on the new landing.
- [x] Open saved user groups through the existing `custom:<groupId>` selection and progress context.
- [x] Expand/collapse canonical subgroups in the landing and open the selected subgroup directly.
- [x] Open all canonical collection entries directly without passing through the legacy level-1 subgroup screen.
- [ ] Replace the legacy `DhikrCard` visual body while preserving all existing actions and counter behavior.
- [ ] Complete the reader's full card/list layout and restore exact scroll anchor/offset on return.

---

## 2026-12-23 — Adhkar replacement UI, first live slice

- [x] Add and wire the new canonical collection landing instead of the old paired root collection rows.
- [x] Preserve collection ordering drag handles, expansion, subgroup opening, open-all action and favorites entry.
- [x] Add a reader progress surface showing collection/session, item completion, repetition progress and focus-mode action.
- [x] Reuse the typed launch/gateway-backed session and existing counter callbacks; do not create a second progress store.
- [ ] Replace the legacy `DhikrCard` presentation with the new reader card while preserving all management, verification, note, favorite, target, completion and reorder actions.
- [ ] Replace the remaining level-1 subgroup presentation and bring saved user groups into the landing with their hierarchy/order.
- [ ] Complete return-state restoration and verify all Home, Daily Plan, Prayer and notification entry/exit paths.
- [ ] Run focused tests/compile and device acceptance only at the approved validation gate; no APK requested in this slice.

**Current boundary:** the canonical landing and reader progress header are live in source. The legacy dhikr card body and subgroup chooser remain; do not call the redesign complete until both are replaced and parity is checked. No build/tests/APK/emulator.

---

## 2026-12-23 — Adhkar UI re-audit and next closed gate

- [x] Recheck `main` after the typed launch/gateway work before creating UI files.
- [x] Confirm no `AdhkarReaderScreen` or `AdhkarLandingScreen` replacement screen exists in the current Android source tree.
- [x] Distinguish prior 3D collection/group cards from the requested full reader redesign: those cards are navigation/picker improvements and still enter the legacy browse route.
- [x] Confirm `DhikrCard` remains the legacy card implementation with existing counter, note, favorite, source/virtue and management behaviors that must be preserved.
- [ ] Implement one actual Adhkar experience: landing/collections → group contents → focused reader, using existing V11 placements and typed launch/gateway contracts.
- [ ] Wire Daily Plan and Prayer first, then Home and bottom navigation; preserve return destination/date/group/task/focus metadata.
- [ ] Remove legacy route only after parity and regression gates are satisfied.

**Current stop point:** audit is complete; no new reader UI or route redirection has been committed in this checkpoint. Next work is implementation of the real screen, not another round of route documentation. No build/tests/APK/emulator.

---

## 2026-12-23 — Four-module product redesign audit checkpoint

- [x] Confirm mainline baseline and Build 21 workflow outcome.
- [x] Map primary Home, bottom-navigation, Daily Plan V2, Prayer Dashboard, and Daily Plan notification entry routes into Adhkar.
- [x] Identify the shared legacy route seam: Home shortcuts, Daily Plan V2 callback/deep link and Prayer Dashboard all feed MainActivity's existing `adhkarBrowseLevel` route.
- [x] Confirm the current bottom navigation omits Daily Plan and currently includes Settings as a fifth destination.
- [x] Confirm the plan's current group action includes an extra “عرض المجموعة” button alongside inline dhikr cards.
- [x] Inventory existing task axes and reusable V11/group/progress/closure foundations.
- [x] Complete external entry-point audit: widget only changes linked counters; outside-app bubble notification only stops/restores overlay; Daily Plan reminder is the confirmed external task deep link.
- [ ] Complete state ownership, recomposition/load hotspot and return/back-stack map before implementation.
- [ ] Start unified navigation contract only after Phase 0 is closed.

**Current decision:** do not edit the legacy Adhkar screen in isolation. First create a single reader launch context and route all entry points through it, then replace the presentation. No APK/build or emulator authorized.

---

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

## 2026-12-23 — Build 20 Kotlin compile follow-up

- [x] Replace cross-module nullable-property smart casts in group completion and V2 card counters with safe context extraction.
- [x] Build 20 APK from current `main`; package/version/signature verified and stable signing key retained. No tests or emulator.
- [ ] Install and check the three page stages on phone and tablet; confirm Adhkar and Daily Plan V2 behavior remains intact.

---

## 2026-12-23 — Mushaf three-stage presentation + mainline Build 20 recovery

- [x] Keep stage 1 as the default Hafs reader with existing settings and near-zero external/page-card spacing.
- [x] Add stage 2: keep the page frame and navigation footer cards, hide the top toolbar, and expand the page viewport.
- [x] Add stage 3: hide toolbar/footer and remove inner/outer card frames and the QVP page frame while preserving the printed page layout.
- [x] Use pinch transitions only at the fitted page; preserve native zoom/reflow while zoomed.
- [x] Repair Daily Plan V2 resolver scope and progress-model import errors from the failed Build 20 compile.
- [x] Exact-main Build 20 APK verification and stable-signature check; no emulator.
- [ ] User acceptance on phone and tablet: verify all three stages, no clipped Quran content, and unchanged adhkar/Daily Plan behavior.

---

## 2026-12-23 — Daily Plan V2 recurring reminder closure

- [x] Audit reminder scheduling and receiver validation against the current V2 projection and group-scoped progress ledger.
- [x] Keep notifications permission-aware and defer/replay reminders when notifications are unavailable.
- [x] Restore alarm windows after reboot, clock/time-zone changes, exact-alarm permission changes, and app replacement.
- [x] Ensure daily rolling-window refresh continues while reminders are enabled, including gaps before weekly/monthly/yearly recurrence dates.
- [x] APK-only Build 20 packaging from the resulting mainline source; no emulator. User physical-device acceptance is the next validation step.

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

## 2026-12-22 — Build 20 gate

- [x] Quran header/footer hierarchy, page-number 3D, and removal of ayah-number 3D.
- [x] Quran text-share syntax and repeatable next-ayah addition from long press.
- [x] One-line selected count and scrollable share customization.
- [x] Centered, content-driven share-card layout and selected-ayah preview.
- [x] All saved Quran rules listed inside Daily Plan Create with show/hide.
- [x] Exact-head quality gate passed on commit `558188e580f78394569a4c30d5e4509cd0ce6cc0`: unit tests, debug/release Kotlin compile, Android test compile, debug/release lint (workflow #51044987805).
- [ ] Emulator instrumentation and Build 20 APK: pending workflow.
- [ ] Physical-device acceptance, especially Daily Plan View → Surah → Mushaf crash: open. Handoff logging exists but does not prove the post-mount crash is fixed.

Build number reserved: 20; version `0.3.0-dev`. Do not close the crash item without a successful reader launch and navigation test.

---

## 2026-12-22 — Quran and Daily Plan acceptance follow-up

- [x] Remove the floating/header Hizb badge and move Juz + Hizb into one non-wrapping footer row.
- [x] Apply the 3D frame treatment to the page number; disable the mistaken 3D ayah medallions.
- [x] Match text-share output to `{verse} [Surah : ayah]`.
- [x] Add repeated next-ayah selection from the long-press action sheet; keep selection-state labels on one line.
- [x] Make share customization controls scrollable and center the full share-card content block while retaining content-driven card height.
- [x] Move the existing Quran surah/wird list into the Daily Plan Create editor with expand/collapse.
- [ ] Reproduce and close the reported crash when opening a Surah from Daily Plan View. Current source has guarded V2 session handoff/logging, but reader runtime/device acceptance is not yet verified.
- [ ] Run exact-head Kotlin tests, Android test compilation, and lint; then perform device acceptance. No APK is built in this checkpoint.

## 2026-12-22 — Post-Build 19 acceptance fixes

- [x] Remove the floating Hizb header badge and keep Juz/Hizb together in one non-wrapping footer row.
- [x] Move the raised 3D treatment from ayah numerals to the footer page number; match footer card framing.
- [x] Make selected-ayah controls single-line and support repeated sequential next-ayah additions.
- [x] Standardize text share to `{exact Quran text} [Surah : Ayah]`.
- [x] Make share customization controls vertically scrollable and show selected-ayah preview above them.
- [x] Make the Quran-items list in Daily Plan creation read all saved Quran rules, including items not projected on the selected date.
- [x] Add a guarded/logged failure path for synchronous Daily Plan → Mushaf session handoff.
- [ ] Exact-head Kotlin/tests/lint verification.
- [ ] Device acceptance: footer alignment, selected-ayah UX, text/image share centering and sizing, all saved surahs visible in Create, and selecting a surah from View without a crash. If the crash persists, capture the exception/logcat before changing unrelated code.

No APK was built. Build 19 is still the last available APK and does not contain this batch.

---

## 2026-12-22 — Build 19 release gate

- [x] Q2 source repairs committed on `main` at `f40d59e23613ef31cd7f9857c08b0b19909ab350`.
- [x] Build 19 APK assembled from the exact main head (Actions run #51033612975).
- [x] Stable signing key, package ID, version/build and APK signature verified.
- [x] APK artifact uploaded (#17536488371); APK SHA-256: `db3ab6f2d8c2ca193bd58c469604986de1df181f229aeae31a6f69764bc112b6`.
- [x] 3D ayah medallion and independent enable/depth settings implemented.
- [x] Share-card content sizing, reference retention, circle removal and consistent preview/direct/ZIP customization implemented.
- [ ] Device acceptance: install and verify visible page, tafsir installation, long-press actions, player swipe/show/hide and playback controls, marker settings, and text/image/multi-card sharing.
- [ ] Close remaining Daily Plan V2 and device-reported defects only after reproducing them on the current Build 19 APK.

Validation boundary: APK build/signature verified; automated tests, emulator and physical-device acceptance were not performed.

---

## 2026-12-22 — Q2 final Mushaf/share pass

- [x] Add a raised 3D ayah-number medallion based on QVP's ayah-mark geometry and live line transforms.
- [x] Add independent 3D marker enable/disable and depth controls in reader appearance settings.
- [x] Make share-card height content-driven with template-specific minimums (not fixed poster height).
- [x] Remove the remaining circular ornament from share images.
- [x] Keep surah/ayah reference in text sharing even when Quran text is not selected.
- [x] Apply the same image customization to preview, direct share and multi-card ZIP export.
- [ ] Complete signed APK build validation from the latest source head.
- [ ] Install and verify on device: tafsir install, long-press actions, swipe/player behavior, 3D marker settings and all share modes.

Validation boundary: source changes are committed; build/device acceptance remains pending.

---

## 2026-12-22 — Q2 Mushaf interactions and share studio

- [x] Trace the tafsir `Failed requirements` validator and remove the incorrect policy-review-date requirement absent from the package LICENSE generator; retain archive digest and source/license/package integrity checks.
- [x] Redesign long-press actions as 3D cards: Share, Listen, Note.
- [x] Listen opens the existing bottom Quran player and starts the selected ayah.
- [x] Observe vertical swipes without consuming QVP touch handling: upward reveals the player, downward hides it; the reading area takes the remaining height.
- [x] Replace the plain Juz/Hizb header text with a compact 3D card, reusing existing 3D settings.
- [x] Bring text/image output choice and content selection into the existing share studio; expose Quran text, translation, tafsir and word meanings.
- [x] Apply Quranic brackets `﴿ ﴾` and parenthesized surah/ayah reference in text and image output.
- [x] Remove the lower share-card ornament and wrap publisher/edition metadata inside the frame; image height remains content-driven.
- [x] Add share-image customization for background presets, font scale, frame thickness and optional top ornament.
- [ ] Implement the requested independent 3D ayah-number effect and its settings control.
- [ ] Compile exact main head and verify on device: tafsir package install, long-press layout, player swipe behavior, share text/image output and all template/content combinations.

Validation boundary: source changes only; no APK, tests, emulator or physical-device validation.

---

## 2026-12-22 — Close Quran authoring duplication and build requested APK

- [x] Keep one Quran authoring experience inside Daily Plan V2 for both routine and one-time entries.
- [x] Confirm source path exposes daily, weekly (weekday selection), monthly (month-day selection), and yearly recurrence; optional time and end date remain available.
- [x] Confirm supported targets: Surah, Juz, Hizb and page range.
- [x] Confirm save routes routine rules to `createRoutineRule` and one-time entries to `addOneTimeRule` in the V2 repository.
- [x] Keep inline searchable Surah picker and IO-bound Quran target resolution fixes.
- [x] Remove the unused duplicate standalone Quran wird editor; retain the V2 Daily Plan editor.
- [x] Confirm Q2 repair branch is already an ancestor of `main`; no isolated Q2 commits are left to merge.
- [ ] Build 19 APK-only workflow must pass assemble, package/version/signature verification and artifact upload.
- [ ] User acceptance on device: create routine and one-time entries, verify recurrence/time display, open the intended Quran location, and return to the same plan date.

Validation boundary: source wiring inspected; device behavior not yet verified. APK build does not run tests or emulator.

---

## 2026-12-22 — Q2 Quran reader recovery (no APK)

- [x] Resolve native QVP long-press for both single-word and multi-word/whole-ayah selections.

- [x] Preserve Q1 Build 19 at `baseline/Q1-build19-9517fa5` (commit `9517fa5b365d3b06b4bd71d64746455387adbff0`; successful workflow #50901171493).
- [x] Isolate Q2 repairs on `fix/Q2-quran-reader-recovery`; do not roll back or overwrite Q1.
- [x] Remove the all-or-nothing page inventory gate: load the selected verified page directly rather than requiring pages 1 and 604.
- [x] Show the Quran media player only after the user chooses Listen from the ayah action menu; add a persisted settings switch.
- [x] Add independent persisted controls for the page card, Quran text card and Surah-name card.
- [x] Make the long-press ayah action list scrollable on shorter screens.
- [ ] Source-level review of the complete Q2 diff and the remaining share/export callbacks.
- [ ] User device acceptance of page rendering, long-press actions, player placement and each independent appearance switch.
- [ ] Build only if separately requested; this repair pass must not trigger an APK build.

Validation boundary: code/documentation changes only; no build, tests, emulator or physical-device validation.

---

## 2026-12-21 — Daily Plan V2 is the only app-facing runtime

- [x] Remove the V1 dashboard composable and navigation entry.
- [x] Remove the V2-to-V1 fallback button and legacy return state.
- [x] Route the home progress summary through V2 projections and V2 date-scoped progress.
- [x] Schedule and validate reminders from V2 projections only; reject legacy reminder intents.
- [x] Read Quran widget progress by V2 projection identity.
- [x] Remove V1-only calendar provider/month source and obsolete closure coordinator.
- [x] Keep legacy data/migration records internally for safe historical recovery; do not delete user data.
- [x] Review and merge PR #228 (`94c05001453b57750c97fd92d7ab8b542ab8061f`).
- [ ] Complete remaining V2 creation/display/progress/calendar issues and user acceptance.
- [ ] Build one APK only after the user confirms the observation list is complete and the fixes are integrated.

Validation boundary: source review only; no automated tests, emulator, APK, or physical-device validation.

---


## 2026-12-21 — Build 18: existing Mushaf settings and page rendering

- [x] Extend the existing Mushaf settings dialog; do not create a replacement screen.
- [x] Connect the existing page identity/ornament editor, difficult-word colors, tafsir selection, download center and recitation picker from the current settings dialog.
- [x] Merge PR #214.
- [x] Correct the reader Row hierarchy so the Madinah image page is a sibling of the text reader and its width weight is measured in RowScope; merge PR #215.
- [x] Preserve VERSION `0.3.0-dev`, BUILD_NUMBER `18`, application ID and stable signing certificate.
- [ ] Build 18 retry #50849938736 must pass APK assemble, package/version/signature verification and artifact upload. The first attempt #50848695285 failed at Kotlin compilation on the RowScope error now corrected by PR #215.
- [ ] Device acceptance: confirm the Madinah page is visible, the settings menu opens, each existing settings route responds, and phone/tablet layouts remain correct.
- [ ] Complete the approved independent customization for surah title/number, ayah marker, index and juz ornaments/colors; the current existing editor is not yet the complete approved design.

---

## 2026-12-21 — Build 17: finish V2 legacy-date round trip

- [x] Merge Build 16 resolver/UI repair: safely unmigrated V1 dates now expose independent V2 Create / View / Achievement.
- [x] Preserve the original V1 plan and its progress; no automatic migration, overwrite or progress merge.
- [x] Build 16 APK-only run #50815544347 passed assemble, package/version/signature verification; artifact #17442459580 is intermediate, not final.
- [x] Find and fix the return path: opening the preserved V1 plan from V2 must return to the same selected V2 date, not the Adhkar shelf.
- [ ] Merge PR #212.
- [ ] Build 17 APK-only workflow must compile and verify package ID, version/build and stable signing fingerprint.
- [ ] User device acceptance: today's V2 plan can be created/viewed; opening the old plan and pressing Back returns to the same date; Mushaf visibly renders.
- [ ] Complete broader V2 visual/functional acceptance in issues #126, #132, #133 and #135; source-level changes do not equal device acceptance.

---

## 2026-12-21 — Build 16 merged: unblock V2 on unmigrated legacy dates

- [x] Confirm V1 migration gate caused the selected legacy date to fall back and hide V2 workspaces.
- [x] Keep corruption, date mismatch, incomplete staged payload and fingerprint failures fail-closed.
- [x] Add `OpenWithLegacyFallback` only for safe, unmigrated/unsupported legacy payloads.
- [x] Expose V2 Create / View / Achievement while retaining an explicit route to the untouched legacy plan.
- [x] Keep legacy and V2 progress stores separate; no implicit conversion, deletion or duplicate progress accounting.
- [x] Merge Build 16 PR #211.
- [x] Build 16 APK-only workflow #50815544347 passed compile, package ID, version/build and stable signing fingerprint.
- [ ] User device acceptance: today's date permits create/view, previous plan remains accessible, and Mushaf visibly renders.
- [ ] Complete broader V2 visual/functional acceptance in issues #126, #132, #133 and #135; source-level changes do not equal device acceptance.

---

## 2026-12-21 — Build 15 merged and built; device acceptance pending

### Implemented on the integration branch
- [x] Preserve Build 14 Mushaf/Daily Plan fixes and subsequent V2 progress-scope correction from latest main.
- [x] Keep one Android system-Back handler inside the Adhkar shelf hierarchy; PR #210 removes the duplicate while preserving subgroup/list and originating plan/prayer session returns.
- [x] Move an existing adhkar between plan periods without moving siblings or losing completed progress.
- [x] Synchronize Daily Plan day navigation with calendar focus/month; show scheduled times in AM/PM.
- [x] Make Quran wird time field fully clickable with a 12-hour AM/PM picker.
- [x] Validate tafsir by streamed byte count + pinned SHA-256 without relying on Content-Length.
- [x] Improve Tajweed expected/actual digest diagnostics without weakening verification.
- [x] Set IBM Plex Sans Arabic as default while retaining Readex Pro and Amiri Quran.
- [x] Add regression coverage for adhkar period movement and progress preservation.

### Release gate
- [x] Merge Build 15 integration PR #209 and remove duplicate handler via PR #210.
- [x] Build 15 APK-only workflow passes compile, package ID, version/build and signing-certificate verification (run #50813271412; artifact #17442938905).
- [ ] User verifies Mushaf opens and Adhkar shelf Back behavior on device.
- [ ] User verifies Daily Plan reader/counters/date/time flows on device.
- [ ] Complete phone/tablet and light/dark visual acceptance; CI cannot establish runtime UI acceptance.

### Remaining product roadmap
- [ ] Close remaining P0/P1 GitHub issues and workstreams without wholesale merging stale branches.
- [ ] Preserve V1 as production authority until V1→V2 migration parity and rollback gates are accepted.

---

## 2026-12-21 — Current repair batch (merged; Build 14 pending)

- [x] Fix all Mushaf entry routes to clear conflicting dashboards/management screens.
- [x] Refresh Madinah page inventory after verified download; optional letter layers do not block page display.
- [x] Make today's verified-migration fallback open the exact date in the legacy plan with clear view/add/edit action; preserve V1 data.
- [x] Resolve adhkar placement IDs for reader display and canonical IDs for counters/progress/undo; preserve selected group order.
- [x] Immersive plan reader hides dashboard chrome and management controls.
- [x] Remove duplicate completion checkbox; counter drives adhkar completion.
- [x] Default missing/invalid repetition count to 1; preserve explicit source options and plan overrides.
- [x] Make compact legacy plan toolbar responsive and expose 24-hour schedule pickers.
- [x] Merge PR #206 on main: `c4743af4e0b1d1f7303d64a0c1f0ad66c236c930`.
- [x] Build 14 APK-only workflow #50810190902: compile, package/version/signature verification, artifact upload all succeeded.
- [ ] Device acceptance: Mushaf page visibly renders; today's plan shows saved items and allows add/edit; selected adhkar appear in the full-screen reader in order with correct counts; tablet/phone layouts do not overlap.

---

## 2026-12-21 — Close Daily Plan V2 and Mushaf regressions (active branch)

- [x] Use the shared ordinary `DhikrCard` for V2 adhkar records, retaining V2 date-scoped counter persistence and separate member-completion state.
- [x] Pass ordinary reader font, spacing, card radius, motion, and verification-color settings into V2.
- [x] Precheck V11 placements already present on the selected date and submit only newly selected placements to additive rule creation.
- [x] Show a clear saved marker for previously added V11 placements and explain when every selected item is already saved.
- [x] Keep ornamental Mushaf frame disabled in both reader render paths and expose Mushaf settings from the reader menu, including hidden-chrome state.
- [x] Restrict portrait orientation to the Mushaf reader; do not lock all app screens.
- [x] Merge PR #191 and follow-up PR #192; current main commit: `c7f1f7cc02a04b6e2990f3685652212b2e862a98`.
- [ ] Build 13 APK-only run `50777926305`: confirm Kotlin compilation, package/version, and the unchanged stable signing certificate; no emulator or test suite.
- [ ] Device acceptance: Mushaf portrait/frame-free/settings reachable; Daily Plan morning/evening groups match ordinary adhkar cards; V11 picker preserves checked saved entries and adds new entries without overwrite.

## 2026-12-21 — Daily Plan V2 adhkar rendering and workspace consistency (active)

- [x] Render each selected adhkar as a full Arabic reader card, not only a title or metadata row.
- [x] Match the ordinary adhkar reader's text normalization, centered layout, 25sp body scale, and line spacing.
- [x] Keep saved adhkar visible when the V11 package lookup is unavailable by rendering the immutable body snapshot stored with the plan item.
- [x] Resolve the saved singular dhikr ID as well as the plural ID list and canonical ID.
- [x] Unify Create / View / Achievement and View / Achievement subselectors with the same segmented Emerald Sanctuary card style.
- [ ] Build and inspect this exact branch; merge only after successful build.
- [ ] Device acceptance: confirm selected adhkar text is visible and complete, and Create / View / Achievement remain visually consistent.

## 2026-12-21 — Daily Plan, Mushaf and Settings recovery (merged; APK build in progress)

- [x] Replace the duplicate missing-count prompts with one numeric input applied only to selected V11 placements lacking a source default.
- [x] Preserve source-defined repetition counts and existing per-item overrides during edits.
- [x] Preserve V11 collection placement in mixed selections: Morning → Morning, Evening → Evening, after-prayer → throughout day, General → chosen period.
- [x] After saving adhkar rules, open the V2 Adhkar View workspace and refresh the selected date projection.
- [x] Restore matte emerald/gold cards around projected V2 plan items.
- [x] Stabilize Settings dialog sizing and force RTL composition.
- [x] Request native QVP page layout/redraw after attachment and provide a visible fallback if native view setup throws.
- [ ] Exact-head Kotlin/Android compilation and source verification.
- [ ] Device acceptance: enter counts, save multi-group plan, confirm all selected items appear in View; check Settings opening/press response and RTL alignment; confirm Mushaf page renders instead of white surface.
- [ ] Complete the full approved Daily Plan V2 visual contract across Create/View/Achievement and phone/tablet light/dark layouts; current card restoration is not the full design acceptance.
- [x] Merge PR #185 to main at `1f6a246884ad7579298cd6a82d1428966ac19ebb`; Build 13 APK-only run `50762691102` is in progress. No tests or emulator run.
- [ ] Device acceptance remains open; do not claim the Mushaf blank-screen issue is closed until the actual page is visible on the user's device.

---

## 2026-12-21 — Daily Plan V2 four-point closure pass

- [x] Add persistence readback verification for V2 rule bundles, date progress and Dhikr repetition events; typed prayer persistence already verifies canonical readback.
- [x] Connect date-scoped Dhikr repetitions to the V2 daily view while keeping member-completion and global/lifetime counters separate.
- [x] Make built-in V2 prayer completion use the typed prayer ledger; keep custom prayer goals/Duha in their typed V2 task-progress path.
- [x] Confirm source lifecycle path: operational date, date navigation/calendar, recurrence projection, immutable closure/archive and Achievement aggregation.
- [x] Keep V1→V2 migration non-destructive: fingerprint, stage, read back and verify each date; fall back to V1 on mismatch.
- [ ] Final V1 retirement/cutover: requires date-by-date real-device parity, closed-history acceptance, rollback-window review and explicit approval. Do not delete or rewrite V1 keys before this gate.
- Validation: no tests/emulator/APK/device validation run by current instruction. Source-only branch; keep PR Draft pending review.

See `docs/daily-plan/V2_FOUR_POINT_CLOSURE_2026-12-21.md`.

---

## 2026-12-21 — Penpot screen implementation pass (PR #179 merged)

- [x] Use the canonical Penpot SVG/token package on main; no older Figma/Penpot variant substitution.
- [x] Apply Emerald Sanctuary semantic light/dark tokens, fresh-install dark default, matte geometric canvas and Penpot card radii.
- [x] Reorder Home to progress-first hierarchy and expose morning/Mushaf quick access before the prayer card.
- [x] Align Daily Plan hero and add a selectable seven-day achievement calendar.
- [x] Align Adhkar Management hub order with V11, group management, membership matrix, count rules and content review.
- [x] Add Settings hero/shortcuts and locally persisted saved accent-color swatches.
- [x] Set Quran portrait as default and add a persisted optional landscape preference; preserve pure-white page and separate approved frame.
- [ ] Implement a full encrypted backup/restore for all app data; current local content revision/rollback is narrower.
- [ ] Verify hosted Penpot workspace import and native component conversion.
- [x] Add prayer row-to-date navigation, Hijri/Gregorian month grid/date jump, and confirmed per-prayer minute correction for manual/calculated schedules.
- [ ] Finish Qibla card comparison against the separate approved prayer spec.
- [ ] Device visual acceptance (phone/tablet, light/dark, portrait/landscape, RTL). Do not run emulator/tests/APK until user authorizes.
- [x] Merge PR #179 at `79b154242158e2a0230ee9f7aecb21cdebfb1e1e` with `[skip ci]`; no tests, emulator or APK were run. Remaining backup/workspace/device-acceptance items remain open.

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

## 2026-12-19 — Penpot and Emerald Compose integration

- [x] Merge PR #165: Penpot-ready SVG screen references, editable component board, canonical tokens and handoff acceptance documentation.
- [x] Correct Mushaf paper token to `#FFFFFF` across shared/light/dark tokens and both SVG sources.
- [x] Merge PR #166: initial Emerald Sanctuary Compose background and matte/opaque defaults; glass remains an explicit preference.
- [x] Exact-head Kotlin/unit tests, Android test compilation, Kotlin compilation and lint passed for both PRs; stable Debug signing verification passed.
- [ ] Import SVG/tokens into the user's Penpot workspace and convert repeated patterns into native components.
- [ ] Apply detailed Penpot typography, spacing, card, divider and control specifications to Quran Reader, Daily Plan, Adhkar Management, Prayer and Settings.
- [ ] Verify light/dark and phone/tablet layouts, saved glass preference behavior and pure-white Mushaf on physical devices.
- [ ] Run full main/release verification after screen-level design work. APK remains deferred until this design gate is closed.


---

## 2026-12-19 — Build 13 closure checkpoint

### Merged to main
- [x] Offline recitation library code and resumable download queue (PR #153).
- [x] Offline tafsir/difficult-word package flow and reader attribution refresh (PR #155).
- [x] V2 daily-plan achievement validation and outer-frame removal (PR #156).
- [x] Canonical Hijri preference storage and legacy migration (PR #158).
- [x] Mushaf pure-white paper defaults and persisted paper settings (PR #160).
- [x] Adhkar bubble motion/sound controls and chain behavior (PR #160).
- [x] V2 roadmap/state checkpoint (PR #154).
- [x] Maven transient retry + serialized emulator/release instrumentation gate in main CI.

### Release gate — Build 13
- [ ] Full Android instrumentation suite on the merged main commit.
- [ ] Debug APK assembly with the existing pinned signing certificate.
- [ ] Verify package ID, version/build number, signing fingerprint and artifact upload.
- [ ] Install/update acceptance on Huawei MatePad and Android phone.
- [ ] Verify offline recitation, tafsir/word meanings, Mushaf paper and bubble settings on-device.

### Separate design follow-up
- [ ] Import and validate PR #159 Penpot SVG/tokens; this design-only branch is not merged and is not part of Build 13.

---

## Quran/settings/Wird integration — merged and CI-verified (2026-12-19)
- [x] Merge PR #146 (commit `47d0f8bc286a40b5376de314004a5f3d9ae3be49`) after exact-head CI success.
- [x] Keep Settings over the current destination; remove the hidden Adhkar layer behind it.
- [x] Migrate legacy global repetition value 33 to 1 exactly once while preserving later user choices.
- [x] Add real Mushaf paper color samples.
- [x] Integrate QVP letter-level Tajweed with 604 QVL layers and the verified QTD1 v0.3.0 scheme.
- [x] Add four Quranpedia offline tafsir archives and publish their verified ZIPs/catalog to `quran-content`; Al-Baghawi, Al-Sa'di and Al-Tabari are complete (6,236 ayahs each), Ibn Kathir Dar al-Kutub has 6,228/6,236 with eight explicitly catalogued gaps.
- [x] Wire WorkManager download, checksum/package validation, atomic private install, lazy per-surah reader lookup and online fallback for uncovered ayahs.
- [x] Add canonical 1–114 Surah picker, clock picker and daily/weekly/monthly/yearly Quran Wird recurrence; project sequential pages for future dates.
- [x] Exact-head PR CI `50478854124` passed: unit tests, Android test compilation, Kotlin Debug/Release compilation, lint Debug/Release and source package checks.
- [ ] Confirm post-merge main CI `50479856958` and produce update-compatible Build 13 APK with the pinned signing certificate.
- [ ] Install each tafsir package in-app and verify offline lookup/fallback on device; visually verify letter-level Tajweed on the actual Mushaf.
- [ ] Build full reciter offline library management: all 114 surahs, reliable pause/resume, deletion, storage accounting and offline playback.
- [ ] Complete the editable, layer-rich Figma handoff; current screenshot/source audit is not an editable Figma import.
- [ ] Physical acceptance on Huawei MatePad and Android phone (portrait/landscape, light/dark, navigation, downloads, audio lifecycle and Daily Plan stability).

---

# Quran focus reader refinement — 2026-12-19
- [x] Make focus reading the only Quran reader mode and the default on entry.
- [x] Move reader tools/settings into a compact upper-right hamburger menu.
- [x] Keep Juz on the right, Surah on the left and page number in a small persistent footer.
- [x] Keep ornamental frame hidden by default; reveal it when pinch-zooming the page.
- [ ] Exact-head Android CI, touch/zoom interaction tests, and tablet/phone visual acceptance.

---

## 2026-12-19 — Daily Plan and Quran reliability follow-up (verification pending)
- [x] Restore manual time entry and add explicit clock-picker actions in Adhkar/Quran plan editors and task editing.
- [x] Add manual date entry normalization and a calendar picker for routine end dates; keep execution time optional.
- [x] Remove the unconditional one-minute V2 projection refresh; poll refreshes only when the operational date changes.
- [x] Align Quranics v5 and QuranEnc Al-Muyassar pinned SHA-256 values with the published package reports.
- [x] Make the complete Quran page area behind the ornamental frame white.
- [x] Stop presenting raw Quranpedia GZIP files as app-installable packages.
- [ ] Exact-head CI, package-download/install verification, and visual/device acceptance on tablet and phone.
- [ ] Add licensed, independently verified offline packages/installers for Al-Sa'di, Al-Tabari, Ibn Kathir and Al-Baghawi.
- [ ] Verify actual whole-page difficult-word highlighting after installing Quranics v5.

---

## Quran multi-ayah sharing — progress
- [x] Share one selected ayah as image with existing templates, including 9:16 Story.
- [x] Select multiple ayahs and compose them into one image with clear surah/ayah boundaries.
- [x] Share selected ayahs as formatted plain text via Android Sharesheet.
- [x] Keep original ayah strings intact and sort selected verses in Quran order before export.
- [ ] Add optional translation/tafsir inclusion for each selected ayah with source attribution.
- [ ] Add typography/background/color/alignment editor and persistent custom presets.
- [ ] Add Save-to-device (SAF) action and verify file permissions/format.
- [ ] Improve long multi-ayah pagination so large selections can export as multiple cards without clipping.
- [ ] Validate WhatsApp/Instagram/other targets on device and run exact-head CI.

## 2026-12-19 — Arabic Quran search and ayah sharing
- [x] Remove tashkeel and Quranic combining marks from search matching only.
- [x] Normalize common Arabic spelling variants and ignore tatweel/punctuation/spacing noise.
- [x] Preserve the exact canonical ayah string in search hits; never normalize display/share text.
- [x] Add regression tests for unvowelled search and common spelling variants.
- [ ] Add search UI filter controls and result highlighting/navigation refinement.
- [ ] Complete multi-ayah image composition and formatted-text sharing/copy.
- [ ] Add optional verified translation/tafsir/source metadata, preview, device save, Android Sharesheet, and WhatsApp/Instagram handoff.
- [ ] Add background/font/color/alignment customization and persistent user presets.
- [ ] Verify no Quran text truncation/reordering/tashkeel loss; run CI and phone/tablet device acceptance.

## 2026-12-19 — Quran audio and reciter linkage
- [x] Test exact ayah timing extraction, basmalah-row handling, and missing-timing rejection.
- [x] Add selectable Arabic reciter/riwayah catalogue and persist selection.
- [x] Connect ayah tap/word listening to chapter audio and seek to the published ayah start time.
- [x] Use the dedicated timing-reads catalogue so the ID used for verse timings is the correct read ID, not a reciter/moshaf catalogue ID.
- [x] Refuse playback if timing for the requested ayah is unavailable; no guessed seek position.
- [x] Add tests for chapter URL formatting and coverage rejection.
- [ ] Verify the live MP3Quran response shape and actual playback on phone/tablet; test fallback/error states and background/lifecycle behavior.
- [ ] Complete Quranpedia meanings ingestion and exact Hafs/QVP word alignment before claiming whole-Mushaf difficult-word highlighting.
- [ ] Run full CI and produce a verified APK only after successful validation.

## 2026-12-19 — Difficult-word page rendering
- [x] Define the stable QVP word identity on each validated meaning record.
- [x] Feed verified difficult-word keys from the active local package into both native Mushaf page render paths.
- [x] Pre-highlight the full current page and honor the existing enable/disable and color preferences.
- [ ] Complete Quranpedia meanings ingestion from the official source and prove each record's word index/offset against the exact Hafs/QVP edition; do not enable guessed matches.
- [ ] Add integration tests with repeated-word verses and validate visible color on phone/tablet before closing the feature.

## 2026-12-19 — Quran meanings and tafsir integration
- [x] Embed official Quranpedia live ayah content inside the reader for word meanings and tafsir.
- [x] Connect Mushaf word tap to its ayah study panel and QVP selected-word highlight when local meaning metadata is absent.
- [x] Map the selected tafsir preference to a Quranpedia book ID and add an in-reader tafsir action.
- [ ] Verify automatic difficult-word classification and whole-page pre-highlighting against exact quran.ws word IDs; tap highlight is not a substitute.
- [ ] Implement checksum-verified offline meaning/tafsir download and installation, or clearly keep online-only behavior.
- [ ] Run exact-head CI, device validation and pinned-key APK build.

## 2026-12-19 — Quran words and tafsir follow-up
- [x] Add visible official source download links for word-meaning data and individually identified tafsir editions.
- [ ] Acquire and audit the exact word-meaning file; verify its schema and per-word alignment against the canonical Hafs text.
- [ ] Implement a signed, checksummed word-meaning package, local installer/store and verified span-to-ayah mapping before enabling highlights.
- [ ] Implement signed tafsir package downloads, installation, update/removal, and ayah/word tafsir rendering. Do not mark external browser downloads as installed.
- [ ] Run exact-head CI and device tests after integration.

## 2026-12-19 — Verification correction
- [x] Fix the missing Compose `size` extension import identified by the previous failed Kotlin compilation.
- [ ] Re-run exact-head Kotlin/tests/lint and verify the signed APK build.

## 2026-12-19 — Quran page paper
- [x] Set Quran.ws page renderer `paperColor` to opaque pure white (`#FFFFFF`) in both view creation and Compose updates.
- [ ] Verify exact-head CI and pinned signing certificate.
- [ ] Build the requested update-compatible APK only after verification passes.
- [ ] Visually validate page background and contrast in light/dark app themes on tablet and phone.

## 2026-12-19 — Visual frame cleanup
- [x] Remove the perimeter frame from the V2 Daily Plan workspace.
- [x] Establish a clearer Daily Plan header and consistent semantic icon identity for Adhkar, Quran and Prayer sections.
- [x] Make zero-width glass borders truly borderless, covering Prayer dashboard surfaces configured with `borderWidth = 0.dp`.
- [ ] Verify latest exact-head CI after the visual changes.
- [ ] Validate Daily Plan and Prayer on Huawei tablet/phone, portrait/landscape, light/dark; inspect screenshots for any remaining parent-level frame.


## 2026-12-18 — Dhikr management center → V2
- [x] Add a unified management hub reachable from Settings and the side curtain.
- [x] Connect daily adhkar management, the V11 content workspace/membership matrix, Hijri occasions, conditional ijtihadi rules, and group/counter settings.
- [x] Upgrade the matrix with parent/subgroup creation and rename, independent membership, move/copy behavior, group ordering and per-group dhikr ordering.
- [x] Persist optional group order in schema v1; retain compatibility with legacy packages and include order-only changes in review fingerprints.
- [x] Snapshot the selected source placement's effective count for copies; preserve existing placement IDs and progress for moves.
- [x] Import and display explicit source timing notes and structured occasion triggers; personal edits stay device-local.
- [ ] Pass exact-head Kotlin/unit tests, Android test compilation, lint and stable signing verification.
- [ ] Merge only after CI passes; then validate all hub routes and matrix interactions on tablet/phone. No APK has been built for this change.


## 2026-12-19 — V2 primary / V1 isolated: closed acceptance batch
- [ ] Isolate V1 routes, state, editors and persistence behind an explicit legacy boundary; V2 owns default launch/navigation and its own repositories. Preserve V1 data/code until migration, parity, rollback and device gates pass.
- [ ] Replace flat Adhkar per-item selection with RTL hierarchical accordions: parent group select-all; expand to subgroup select-all; expand further for individual dhikr selection; preserve selected IDs/count overrides when collapsing, searching or changing filters.
- [ ] Replace typed HH:mm fields in Adhkar and Quran editors with a tappable time control that opens a native-style time picker; save/read back the same canonical `HH:mm` value; support clear/no-time.
- [ ] Reproduce and fix the Quran Surah-index crash with tests for missing/incomplete index, valid 114-surah index, selection, target persistence and reader launch.
- [ ] Finish Daily Plan stability: verify the PR #136 initialization-loop repair plus repeated open/back/date-change/refresh/navigation and interaction on Huawei tablet and Android phone; no flicker, state reset or repeated recomposition-triggered navigation.
- [ ] Split Dhikr management into clearly scoped operations: (A) personal daily-plan visibility/selection and per-user overrides; (B) canonical V11 encyclopedia/membership matrix revisions. For B, implement explicit review → commit/apply → active-package reload → readback; prove that save changes the actual consumer, not only a draft or preview.
- [ ] Add end-to-end tests for group selection, time picker, management save/apply/readback, V2-only navigation and V1 isolation. Exact-head CI and device acceptance required.
- [ ] Only after all gates pass: promote V2 to primary production route and retain V1 as isolated fallback. No V1 deletion, data migration, package/signing/version change or PR merge without the established gates.


## 2026-12-19 — V2 UX stability batch implementation
- [x] Implement nested group/subgroup accordion selection with select-all and per-dhikr overrides in the daily-plan adhkar editor.
- [x] Replace manually typed schedule times with clock pickers in adhkar and Quran editors.
- [x] Add defensive validation and stable item keys to Quran surah navigation; device reproduction/root-cause validation remains open.
- [x] Make matrix save apply the saved revision to the active device package as DRAFT and verify exact readback before reporting success.
- [x] Clarify personal customization versus canonical encyclopedia/matrix management.
- [ ] Pass exact-head CI on PR #139; fix any compile/test/lint failures.
- [ ] Verify daily-plan stability and Quran index selection on physical devices with logs; confirm matrix changes are visible in the daily plan after save/reopen.
- [ ] Complete V1/V2 route and persistence isolation audit; do not delete V1 or merge until all acceptance gates pass.

- [x] Remove the V1 shortcut from the V2 dashboard; preserve the legacy implementation/data without mixing it into the V2 plan screen.
- [x] Use stable source IDs (collection/section/subgroup) for accordion state and selection groups.
- [ ] Verify latest exact-head CI run #50404593604 and fix any failures before merge.

## 2026-12-19 — Daily Plan uses canonical adhkar cards
- Expanded every grouped Daily Plan adhkar membership into an individual card using the same `DhikrCard` renderer used by the morning/evening reader: Arabic text presentation, title, source/virtue details, verification indicator, counter controls, completion state, and progress bar.
- The plan card reuses the app's active accessibility font scale and font family. Catalog-management actions (edit source text, move to trash, favorite, notes, and catalogue reordering) are hidden in the plan context to prevent accidental edits to canonical content; counter increment/decrement/reset remain date-scoped to the Daily Plan ledger.
- Canonical dhikr IDs are de-duplicated across the selected day's groups. The first scheduled group owns the visible card and its placement/count target; underlying saved task memberships are not rewritten by this display projection.
- Added unit coverage for grouped expansion, canonical duplicate suppression, group ownership/order, and preserving non-adhkar tasks.
- Verification pending: exact-head CI, counter/closure instrumentation, and visual acceptance on tablet/phone. This is a display projection only; it does not migrate or delete plan records.

## 2026-12-19 — Management Center rule activation
- [x] Expose the global ijtihadi-count activation state inside the Management Center rule screen so saved rules cannot silently remain inactive.
- [x] Wire activation/deactivation to recalculate every eligible packaged and personal adhkar target and synchronize Daily Plan targets; preserve manual per-dhikr and placement overrides and existing progress.
- [ ] Pass exact-head CI and verify the switch plus resulting targets on tablet/phone; retain PR #139 as Draft until all acceptance gates pass.

## 2026-12-18 — V2 archive detail exact-head gate
- [x] Implemented immutable per-item archive details and axis filters for Adhkar, Quran and Prayer.
- [x] Restored frozen target/progress values, including unread Quran page ranges and typed Prayer metadata/accountability.
- [x] Added archive decoder coverage for Adhkar counts, started/unread Quran ranges, and Prayer goal details/progress.
- [ ] Exact-head Android Verification for the current PR branch head is pending; do not count tests as passed until the latest run completes.
- [ ] Device acceptance remains open. No APK, merge, migration or V2 production cutover.

## 2026-12-18 — Archive detail final verification checkpoint
- [x] Corrected Quran page-range targets in the immutable archive, including unread ranges with zero progress and ranges whose page ledger is present.
- [x] Corrected the archive test fixture to distinguish multiple Quran items in the same closed day.
- [ ] Exact-head Android Verification workflow #3451 for source/test head `ee4a2129fd31df24a0bbcdc0f41d13a35a7cb261` is pending. Do not count tests as passed until it completes.
- The three approved detail slices are implemented in source; device acceptance remains open. No APK, merge, migration or production V2 cutover.

## 2026-12-18 — Closed V2 archive detail implementation
- [x] Implemented read-only archive detail cards for each frozen V2 projection item, with filters for all/Adhkar/Quran/Prayer.
- [x] Archive cards restore frozen title, axis, placement, routine/non-routine origin, target, and date-scoped completion from the snapshot payload; Quran cards include the stored target and visited-page count; Prayer cards include typed goal, associated prayer, Quran passage, notes and saved rakaat/accountability progress.
- [x] Added a focused archive-decoder instrumented test covering Adhkar counts, Quran page ranges/progress, and Prayer goal metadata/progress.
- [x] Verified the live Quran View action resolves the stored SURAH/JUZ/HIZB/PAGES target against the installed offline Quran package and opens the first page of that exact range.
- [ ] Exact-head CI for the archive implementation and tests is pending; no test/build success is claimed until GitHub completes the run.
- [ ] Physical-device acceptance and the full responsive/theme matrix remain open. No APK, merge, migration or V2 production cutover.

## 2026-12-18 — V2 interaction controls and current verification gate
- [x] Extract shared completion and bounded unit-progress controls for Adhkar, generic tasks and Prayer goals.
- [x] Add Compose UI tests for accessible completion toggling, increment/decrement boundaries and clamping out-of-range stored progress.
- [x] Align Android test dependencies with the project Compose BOM.
- [ ] Exact app-code head `079b6a5d8a93a83cef3b1a7bd6df26c2a4155453` is queued in Android Verification workflow #3439; no pass is claimed. Earlier #3424 failed on Kotlin compile errors; repair was applied, and #3425 on the repair-only parent remains in progress.
- [ ] Expand closed V2 archive View beyond its current immutable summary to read-only per-axis/item detail.
- [ ] Device acceptance, full end-to-end flow and 8-way responsive/theme review remain open. No APK, merge, migration or production V2 cutover.

## 2026-12-18 — V2 axis detail and progress interaction slice
- [x] V2 Quran View now displays the selected target (Surah name when the installed index resolves it, Juz, Hizb, or page range) from the persisted typed target or legacy payload.
- [x] V2 Prayer goal View now exposes typed goal category, associated prayer, optional Quran passage and notes alongside rakaat progress.
- [x] Added an explicit empty-state message when the selected View axis has no visible items.
- [x] Extracted reusable task-completion and unit-progress controls; added Compose UI tests for accessible checkbox toggling and bounded increment/decrement behavior.
- [ ] Fresh exact-head CI for the current branch head must pass before this code is considered verified.
- [ ] Full Create → View → progress → Achievement → close/archive runtime acceptance and phone/tablet × portrait/landscape × light/dark checks remain open.
- No APK, merge, migration or V2 production cutover.

## 2026-12-18 — V2 compile repair checkpoint
- [x] Diagnosed exact-head CI #3424 failure: cross-module nullable smart casts of `ProjectedPlanItem.sourceRuleId` in Quran reorder callbacks, plus a call to a file-private editorial-status formatter from another file.
- [x] Replaced unstable property smart casts with a local nullable snapshot and displayed the canonical editorial-status value without crossing the private helper boundary.
- [ ] Await fresh exact-head CI for repair commit `a690c447bf16abe274fd803ea114f2081e8934b8`; no pass is claimed until GitHub reports completion.
- [ ] Compose UI interaction coverage and device acceptance remain open. No APK, merge, migration or V2 production cutover.

## 2026-12-18 — V2 View interaction closure slice
- Connected Adhkar View rows to the canonical V11 content package: display the canonical Arabic title, original body, placement hierarchy, source count wording when available, and editorial verification status.
- Added an explicit expand/collapse action for the full canonical dhikr details; member completion remains date-scoped and refreshes from the V2 progress ledger.
- Remaining acceptance: exact-head CI, interactive device pass across Create → View → progress → Achievement → close/archive, and responsive/light-dark device screenshots. This slice does not close overall V2 acceptance.

## 2026-12-18 — V2 category authoring and visual alignment

- Create now exposes both **Routine** and **Non-routine** actions directly on each category card: Adhkar, Quran and Prayer.
- Each action opens its category editor with the selected mode preselected; users can still change the mode inside the editor.
- Adhkar retains V11 placement/count/source handling; Quran retains surah/juz/hizb/page-range targets; Prayer retains typed prayer-goal fields.
- Category cards now use one consistent stacked hierarchy, equal-width mode actions, readable labels and the existing theme-aware matte surface/accent treatment.
- Code-level alignment is implemented against `docs/daily-plan/V2_VISUAL_DESIGN_APPROVAL.md`. The eight phone/tablet × portrait/landscape × light/dark screenshot checks are still open; do not mark visual acceptance complete until those are inspected.
- Exact-head CI and device acceptance remain pending. V1/main, package/signing/version, data migration and production routing remain untouched; no APK or merge.

## 2026-12-18 — V2 visual implementation slice 2

- [x] Replace the staging headline/copy with product-facing Daily Plan language.
- [x] Organize Create actions into distinct Adhkar, Quran and Prayer cards.
- [x] Add axis filters to the V2 View workspace (All / Adhkar / Quran / Prayer).
- [x] Connect Achievement period selection to the existing V2 aggregation engine (Day / Week / Month / Year) and show range/closed-day context.
- [ ] Replace identifier-only dhikr rows with verified canonical text and complete the per-axis reading interactions.
- [ ] Finish component polish, responsive/theme review and exact-head CI/device acceptance.

---

## 2026-12-18 — V2 visual implementation slice 1

- [x] Apply a centered responsive content shell capped at 1080dp, with adaptive outer spacing, to the standalone V2 destination.
- [x] Upgrade the main V2 workspace surface to a 26dp elevated card with a restrained theme-aware accent border.
- [ ] Complete the approved component system and workspace/axis card hierarchy.
- [ ] Implement separate responsive View workspaces and complete Achievement period controls.
- [ ] Exact-head CI and visual checks remain pending; no test/build success is claimed.

---

## 2026-12-18 — Approved V2 visual design adopted

- [x] User approved the generated Azkar V2 visual concept and authorized its use as the app's visual reference.
- [x] Recorded the implementation contract, responsive acceptance matrix (phone/tablet × portrait/landscape × light/dark), component rules and release boundaries in [V2_VISUAL_DESIGN_APPROVAL.md](docs/daily-plan/V2_VISUAL_DESIGN_APPROVAL.md).
- [ ] Implement the visual system in V2 Compose screens; documentation approval is not implementation completion.
- [ ] Validate all 8 responsive/theme configurations, RTL, overflow, touch targets and state variants.
- [ ] Exact-head CI and Huawei MatePad/Android phone visual acceptance.
- Figma MCP write access is currently rate-limited; no editable Figma screen completion is claimed. The approved visual concept remains the design direction.
- V1, production routing, user data, package identity, signing, VERSION and BUILD_NUMBER remain unchanged. No APK, merge or cutover.

---

## 2026-12-18 — Quran V2 rule management

- [x] Add edit controls for existing Quran items while preserving stable IDs and separate progress.
- [x] Block Quran target changes once page-reading progress exists.
- [x] Add item-scoped deletion with automatic removal of empty rules and preservation of siblings.
- [x] Add reorder controls for multi-item rules and single-item Quran rules.
- [x] Keep all writes behind the existing selected-date closure guard.
- [x] Add Android persistence tests for ordering and deletion behavior.
- [ ] Exact-head CI for the final management batch; parent CI is not sufficient.
- [ ] Huawei MatePad/Android phone visual and interaction acceptance, including closed-day read-only behavior.

---

## 2026-12-18 — V2 scheduled authoring and reminder integration

- [x] Reuse `PlanItem.scheduledAt` for optional HH:mm in Adhkar and Quran editors.
- [x] Mirror Prayer goal `executionTime` into the common item-level schedule field.
- [x] Separate Adhkar plan period (Morning / Evening / Throughout day / Flexible) from V11 source collection.
- [x] Display scheduled time and free period in V2 View; validate time at both shared and Quran repository boundaries.
- [x] Add Android persistence/readback, invalid-time, and V2 reminder-progress tests.
- [x] Integrate V2 projected items with the existing AlarmManager; delivery rechecks open projection, item identity/time, completion and closure. Deferred delivery preserves V2 identity.
- [ ] Fresh exact-head CI on latest code head `ab614845e2ccc4ab4dea8268f7b8fb611dc5fb5a`; no pass claimed yet.
- [ ] Device verification: OEM background restrictions, exact-alarm permission/fallback, reboot/resume, timezone/DST, closed-day suppression and no duplicate delivery.
- [ ] Exact start/end time-window support remains separate from a single scheduled time and broad period.
- [ ] Diagnose continuous V2 text movement and complete Huawei tablet/Android phone acceptance before APK/merge gates.
- V1 reminder path unchanged; no APK, merge or production cutover.

---


## 2026-12-18 — V2 scheduled time and Adhkar period authoring

- [x] Reuse `PlanItem.scheduledAt` for optional 24-hour execution time in Adhkar and Quran editors.
- [x] Reuse Prayer `executionTime` and mirror it into the common item schedule field.
- [x] Separate V11 source collection from Adhkar plan period: Morning / Evening / Throughout day / Flexible.
- [x] Display scheduled time in V2 View; validate at authoring boundaries.
- [x] Add Android persistence/readback and invalid-time test coverage.
- [ ] Exact-head CI for head `44331e08b449985b29fa1b226b1161e2b48b5b4e` (run #50217879333) is pending.
- [ ] Integrate V2 rules/progress/closure with existing local alarm scheduler and receiver; test cancellation, stale/closed tasks, timezone/DST and no duplicate delivery. Do not change V1 behavior.
- [ ] Add explicit start/end time-window support only if still required beyond a single execution time and broad plan period.
- [ ] Diagnose continuous V2 text movement at runtime; complete Huawei tablet and Android phone acceptance before APK/merge gates.
- No APK, merge, V1 mutation or production cutover in this batch.

---


## 2026-12-17 — Routine end-date fields

- [x] Add optional end date to Adhkar routine authoring.
- [x] Add optional end date to Quran routine authoring.
- [x] Validate ISO date and reject end dates earlier than the selected start date.
- [x] Pass end date into V2 persistence; add readback assertion in repository instrumentation test.
- [x] Exact-head CI #3377 passed on `0c5728a72d36738ef7a71a67c44e11439889ed9a`: signing-key verification, Kotlin, unit tests, Android test compilation, lint and Quran source package. APK job skipped intentionally.
- [ ] Add intraday time-window support end-to-end (domain schema, persistence, projection semantics, authoring UI and tests). Current schema has no such field.
- [ ] Diagnose continuous text movement at runtime and complete device acceptance. No APK or merge before release gates.

---

## V2 route follow-up — operational-day boundary

- [x] Preserve the legacy route's operational-day rollover behavior in the standalone V2 destination with a minute-based boundary recheck.
- [ ] Verify this behavior on exact-head CI and on device, including Fajr/Maghrib day boundaries and manual date selection.

---

## 2026-12-17 — V2 standalone destination split (verification pending)

- [x] Create an independent V2 Daily Plan destination with its own date state, projection resolver and refresh lifecycle.
- [x] Route the Home Daily Plan entry and notification entry to V2.
- [x] Remove the embedded V2 preview card and preview toggle from the V1 dashboard.
- [x] Preserve V1 as an explicit fallback entry; V2 Quran reader return restores the V2 workspace.
- [x] Make the standalone workspace vertically scrollable and remove preview-only component naming.
- [ ] Exact-head CI [#50143585020](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50143585020) is pending; do not mark the code verified until it completes.
- [ ] Complete all Adhkar/Quran/Prayer authoring, View and Achievement paths; test persistence readback, closed-date guards, stable interaction and operational-day boundaries.
- [ ] Prayer reminder runtime, V1→V2 migration parity/recovery and Huawei tablet/Android phone acceptance remain release gates.
- No APK, merge or data migration in this batch.

---

## 2026-12-17 — V2 closure exact-head verification passed
- [x] Exact PR-head CI #50076067058 passed on `4ca868e5119d7644d680eb03b060ea20066dace2` (Kotlin, unit tests, Android test compilation, lint, Quran source package and stable Debug certificate checks).
- [x] APK build skipped by workflow policy; no APK generated.
- [ ] Next: shared Create → View → Achievement destination shell and end-to-end V2-only routing. Preserve V1 as production fallback; do not turn the opt-in preview into the production dashboard.
- [ ] Then: axis-specific Create/View flows and persistence readback; prayer reminder state machine; migration parity/recovery; Huawei tablet and Android phone acceptance.
- PR #128 remains Draft/open; no merge or production cutover.

---

## 2026-12-17 — Prayer rule-version compile repair
- [x] Corrected both Kotlin smart-cast errors reported by CI #3275 in `DailyPlanRuleStore` and `DailyPlanPrayerRoutineRepository`.
- [ ] Exact-head CI for the integrated prayer settings/custom-goal UI batch remains required.

---

## 2026-12-17 — Special prayer goal model/editor (verification pending)
- [x] Added typed prayer goal metadata: goal kind, rakaat target, optional associated Fard prayer, optional Surah/ayah passage, execution time and notes.
- [x] Added V2 rule-store serialization/readback coverage while preserving old records without prayer metadata.
- [x] Added gated preview authoring for one-time and recurring goals (Daily/Weekly/Monthly selected days/Yearly).
- [ ] Exact-head CI and device acceptance; verify selected ayah range against the installed Quran corpus before any reader launch.
- [ ] Connect typed prayer progress to View and Achievement; implement reminder state machine separately.

---

## 2026-12-17 — Prayer routine preferences UI (preview; verification pending)
- [x] Added a structured Arabic settings dialog separating item visibility from schedule enablement.
- [x] Added group-level controls for obligatory prayers, Rawatib, adhan response/dua, post-prayer adhkar, Duha, Qiyam and Shaf/Witr; added per-prayer visibility/enablement controls.
- [x] Connected the gated V2 preview to default seeding, preference persistence, dated rule revisions and visibility filtering.
- [ ] Exact-head CI and visual acceptance on Huawei tablet and Android phone.
- [ ] Special prayer goals with typed metadata and both one-time/recurring authoring; then Prayer View and Achievement/history.
- V1 remains authoritative; preview is not production cutover. No APK or merge.

---

## 2026-12-17 — Shared V2 rule authoring foundation (verification pending)
- [x] Added one shared closure-guarded authoring repository for Adhkar, Quran and Prayer, supporting one-time and recurring rules.
- [x] Enforced axis/placement contracts and globally unique rule IDs; rule progress is always reset on creation.
- [x] Added Android tests for Adhkar routine persistence, Prayer one-time persistence, invalid placement, duplicate IDs and closed-date rejection.
- [ ] Exact-head CI; next: V11 Adhkar content selector/editor, Prayer-specific fields, shared Create navigation, then View and Achievement.
- No APK, merge or V2 production cutover.

---

## 2026-12-17 — Canonical Quran Surah picker (implementation added; verification pending)
- [x] The V2 Quran editor now loads Surah Arabic names from the installed, integrity-checked offline Quran package on an IO dispatcher.
- [x] The selector lists all 114 Surahs from the package metadata and stores the selected numeric Surah ID; it does not maintain a second hand-written name list.
- [x] The reader resolver remains authoritative and resolves the numeric ID against the same installed package.
- [ ] Exact-head CI and device UI acceptance; Juz/Hizb selection polish and rule management remain open.
- No APK, merge or V2 production cutover.

---

## 2026-12-16 — Quran target resolver repair (latest code checkpoint)
- [x] V2 Quran authoring supports Routine / Non-routine and Daily / Weekly / Monthly selected-days / Yearly recurrence.
- [x] Page target editor now captures a validated start/end range (1–604).
- [x] V2 reader launch resolves Surah/Juz/Hizb/PAGES from the stable stored target reference against the installed verified Quran corpus; display titles are not used as lookup keys.
- [x] Parent exact-head CI passed on `23d0ba5` ([#49905309399](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49905309399)).
- [ ] Repair exact-head CI is running on `58b2d500fd5996135ecf9cace38edcb8f7194f16` ([#49911348424](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49911348424)).
- [ ] Canonical named selectors and existing-rule edit/delete/reorder remain open; then shared Create shell → Adhkar/Prayer editors → View → Achievement.
- V1 remains production-authoritative; no APK or merge.

---

## Approved Daily Plan V2 — unified Create / View / Achievement (2026-12-16)

**Full product specification:** [docs/daily-plan/V2_DAILY_PLAN_PRODUCT_SPEC.md](docs/daily-plan/V2_DAILY_PLAN_PRODUCT_SPEC.md)

- [ ] Create: Adhkar / Quran / Prayer; inside each axis: Routine / Non-routine.
- [x] Routine recurrence engine + Quran editor controls: Daily, Weekly (selected weekdays repeat every matching weekday continuously), Monthly (multiple selected days; missing dates skipped), Yearly (Feb 29 only in leap years). Domain/store tests and closure-guarded Quran routine persistence are committed; exact-head CI pending.
- [ ] Non-routine: date/time-bound by default; no implicit recurrence.
- [ ] Quran routine examples include Surah Al-Kahf every Friday and other Surahs on every selected weekday; canonical Surah/Juz/Hizb/page-range targets.
- [ ] Adhkar selector backed by canonical V11; preserve text, identity, count, provenance and ordering.
- [ ] Prayer uses the same Routine/Non-routine structure with prayer-specific time/action fields.
- [ ] View: three separate axis display workspaces. Achievement: independent progress and history across all axes.
- [ ] Immutable closed dates, per-date progress, conflict/deduplication checks, closure-guarded V2 writes, and per-date V1 fallback remain mandatory.

**Execution order:** recurrence contract/storage + first Quran recurrence controls are implemented; next close Quran target fidelity (canonical lists, page ranges, verified-corpus resolution, rule management), then shared Create shell and Adhkar/Prayer editors → View workspaces → Achievement/history → exact-head CI and device acceptance. PR #124 remains Draft; no production cutover or merge is implied.

---

## V2 Quran editor — Compose authoring slice (2026-12-16)
- [x] Added Arabic Compose dialog for creating a Quran target (Surah/Juz/Hizb/Pages) with basic numeric range validation.
- [x] Persists a one-time V2 ScheduledPlanRule through the guarded repository; dashboard reloads after save.
- [ ] Full rule management (edit/delete/reorder), recurring scheduling, Android persistence tests and device acceptance remain open.
- [ ] Exact-head CI for the latest UI changes is pending; no APK or V2 cutover.

---

## V2 Quran editor — persistence foundation checkpoint (2026-12-16)
- [x] Added closure-guarded persistence operations for one-time Quran rules and add/update/remove/reorder of Quran items in routine and scheduled rules.
- [x] Mutations use DailyPlanRuleStore and the shared lock with DailyPlanClosureStore; they never touch V1 storage or closed snapshots.
- [ ] Dedicated Compose editor UI, persistence instrumentation tests and reader/device acceptance remain open.
- [ ] Exact-head CI for the new editor code is pending; prior #3206 quality run passed with APK skipped.

---

## V2 Quran editor — core operations checkpoint (2026-12-16)
- [x] Add immutable domain operations for one-time Quran rules and add/update/remove/reorder inside routine and scheduled Quran rules.
- [x] Enforce native Quran target metadata, Quran-only placement, stable IDs, no rule-owned progress and exact reorder permutations.
- [x] Add unit coverage for creation, edit, deletion, reordering and invalid inputs.
- [ ] Build the dedicated V2 editor UI and connect it to DailyPlanRuleStore.
- [ ] Add persistence-level closure guard and readback/integration tests. Closed snapshots remain immutable.
- [ ] Exact-head CI for the new editor commits is pending; prior run #3206 passed the existing Kotlin/tests/Lint/Quran/signing suite, with APK skipped.
- Boundary: This is the V2 editing domain layer, not yet a user-facing editor. The existing V1 add-task dialog remains unchanged.

---

## V2 Quran target editor — next closed slice (2026-12-16)
- [x] Native Quran target contract exists and is serialized by the V2 rule store.
- [x] Legacy Quran target metadata is promoted on load and retained for compatibility.
- [x] V2 preview opens only items with supported, nonblank target metadata; native target takes precedence.
- [x] Source audit confirmed the current `AddDailyPlanTaskDialog` still writes V1 `DailyPlanTask` only. It is not a V2 editor and must not be relabelled as one.
- [ ] Add a dedicated V2 editor flow that persists Quran items directly to the correct V2 rule type (routine, scheduled rule, or date override).
- [ ] Support SURAH/JUZ/HIZB/PAGES with stable references; validate page ranges against the installed verified corpus before reader launch.
- [ ] Add create/edit/reopen/delete/reorder tests and ensure closed dates cannot be modified.
- [ ] Verify exact-head CI and device launch/read/return/reopen before declaring this slice closed.
- **Safety:** do not mirror writes into V1 as a substitute for V2 persistence; do not turn on the V2 production renderer before migration/readback parity. No APK or merge in this slice.

## V2 Quran reader session identity — next implementation slice (2026-12-16)
- [x] Define immutable context carrying date + actual V2 projectionId + source item ID + resolved page range.
- [x] Add core unit tests for identity isolation, Quran-only admission and page-range validation.
- [ ] Exact-head CI for the new context and tests.
- [ ] Carry the real projected item from V2 dashboard launch to the reader; never synthesize projectionId from V1 task ID.
- [ ] Add a separate V2 reader callback writing only to projection-scoped progress; retain V1 callback for V1/fallback dates.
- [ ] Verify reopen/readback, closed-day rejection and device acceptance before any per-date cutover.

## V2 cutover — progress mutation API foundation (2026-12-16)
- [x] Implement exact date-scoped V2 task-completion and Dhikr-member completion/undo writes.
- [x] Serialize writes with closure and preserve Quran page progress.
- [x] Add Android instrumentation regression for idempotence, undo and date isolation.
- [x] Exact-head CI #49843900790 passed on `2100c6f1103d348e21782eac6f85cf8ae0ce9a12` (Kotlin/tests, Android test compilation, Lint, Quran validation, stable Debug signing); APK skipped.
- [ ] Execute instrumentation on device/emulator.
- [ ] Connect dashboard controls and session callbacks to the V2 write API.
- [ ] Complete V2-native edit operations and then enable the verified-date renderer; keep V1 fallback until parity.

---

## Active priority — Daily Plan V2 cutover (user-approved 2026-12-16)

**Tafsir integration/merge is deferred** and is not a dependency for this batch.

1. [ ] Build the V2-native production dashboard renderer and date resolver; show V2 only for verified dates and route `LegacyFallback` dates to the intact V1 screen.
2. [ ] Complete V2-native mutations (create/edit/remove/reorder/target changes) without flattening grouped Dhikr, canonical placement, prayer subtask or Quran target metadata.
3. [ ] Connect Dhikr/Quran session launch, return, partial/full completion and date-scoped progress to V2; preserve existing prayer-accountability repository records. Quran reader callback is still V1-only and needs an explicit `projectionId` context from the V2 launch path.
4. [ ] Run the per-date V1 dry-run/stage/readback migration on device, verify source fingerprints and parity, and keep raw V1 keys untouched for rollback.
5. [ ] Connect calendar/date changes, daily rollover and immutable close-day snapshots to the V2-native path.
6. [ ] Add integration tests for Open/Closed/LegacyFallback, repeated migration, interrupted migration, session return, date switching, grouped completion, Quran page progress and closure.
7. [ ] Exact-head CI, then Huawei MatePad and phone walkthrough. Only then remove the preview label and declare V2 operational.

**Cutover rule:** V2 is the destination and active implementation path; V1 remains a per-date safety fallback until that date passes lossless migration and all required write paths. Never replace an unresolved date with an empty V2 plan. No global preference-key replacement or V1 deletion.

**Tafsir parking:** retain source records and isolated decoder groundwork, but do not acquire, package, merge into the reader, or make tafsir a release gate in this V2 batch.

---

## Closed implementation batch — offline tafsir domain contract (2026-12-16)
- [x] Add platform-neutral tafsir entry and package model, separate from Quran text.
- [x] Validate source references, non-empty commentary, package completeness minimum, and duplicate ayah keys.
- [x] Add focused unit tests for lookup, invalid references, missing entries, blank text and duplicate keys.
- [ ] Verify exact-head Kotlin/tests/Lint in GitHub Actions.
- [ ] Implement authenticated provider sync and a dedicated optional local package store after credentials and redistribution terms are verified.
- [ ] Add signed catalog/download/install UI only after source/license approval and integrity tests.
- [ ] Add verified Tajweed markup parsing and font-backed rendering; do not infer ranges.

**Acceptance gate:** this batch is code groundwork only. No downloadable tafsir edition or offline availability is claimed.

---

## Closed task — repair rosette Kotlin compilation (2026-12-16)
- [x] Inspect exact failed workflow #3112 and isolate the compiler error to QuranOrnamentalFrame.kt:103:56.
- [x] Replace invalid fully qualified rotate call with the imported Compose DrawScope.rotate extension.
- [ ] Run exact-head CI on fix commit and pass Kotlin, tests, Android test compilation, Lint and Quran source validation.
- [ ] Only after CI passes, dispatch Debug APK build for device validation; no Release APK.
- [ ] Then continue licensed offline tafsir and real tajweed data/rendering work.
- **Gate:** no APK, merge, or V2 activation before exact-head verification and device acceptance.

---

## Quran repair checkpoint — 2026-12-15 23:20 Egypt
- [x] Replace temporary geometric frame at runtime with the approved emerald/gold Library artwork as a transparent-center resource.
- [x] Preserve Quran page as a separate content layer and keep overlay opacity/layout controls.
- [ ] Validate sharpness, aspect ratio, text clearance, frame thickness/density/color controls on Huawei MatePad 2023 and phone.
- [ ] Implement licensed tafsir package download, integrity validation, atomic install, and offline reader.
- [ ] Integrate verified tajweed source data and render actual colored rules (not a toggle-only setting).
- [ ] Exact-head CI and device acceptance before candidate Debug APK.
- **CI note:** #3108 was cancelled on stale head `7768840d682059268f15069365d9ca9cc7b1424f`; new frame integration source commit `428dc676214a09eb12513235d7f7cac24a3f9f41` needs its own validation.
- **Guardrails:** PR #124 remains Draft/open; main unchanged; no merge, Release APK, or V2 live switch.

---

## Quran repair batch — frame rendering foundation (2026-12-15 23:15 Egypt)

- Added a dedicated Compose image-overlay layer for the Mushaf frame; the Quran page/content remains a separate layer and the overlay has a transparent center.
- Added a scalable emerald/gold Android vector drawable as a temporary rendering resource and connected opacity, thickness and ornament-density settings to the overlay layout.
- **Not accepted as final visual delivery:** this vector is only a temporary structural placeholder and does not reproduce the exact approved ornate reference artwork from Library. The exact emerald/gold floral asset still must replace it. Style/color selectors are not yet fully wired to distinct artwork variants and must not be marked complete.
- Exact-head PR workflow [#3108](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49648984025) is pending on source commit `7768840d682059268f15069365d9ca9cc7b1424f`. No build/test pass is claimed yet.
- Tafsir package download/offline storage and actual tajweed data/rendering remain open. No merge, Release APK or V2 activation.

## Acceptance repair gate — verification update 2026-12-15 21:02 UTC
- [x] Exact-head CI #3103 passed on `935aa9b0111796649c05e728b8d4079b916eb036`: Kotlin/tests/Android test compilation/Lint/Quran source validation, stable Debug certificate verification, and Debug APK build.
- [x] Debug artifact published as `azkar-debug-apk-3103`.
- [ ] Install and verify Daily Plan load/reload, empty/error states, and return-from-session behavior on the target tablet and phone.
- [ ] Integrate the exact approved emerald/gold frame artwork; current Canvas placeholder remains rejected.
- [ ] Implement a real licensed tafsir/tajweed sync + offline-store path; current UI categories do not yet have downloader/installer support.
- [ ] Re-run exact-head CI and physical-device acceptance after those source changes; only then issue a candidate APK for user acceptance.
- **Guardrail:** PR #124 remains Draft/open; no merge, Release build, or V2 live switch.

---

## Acceptance repair gate — 2026-12-15
- [x] Correct Daily Plan reload-state key so refreshed storage data reaches the rendered task list (`dc50a3799225293f2ed50d3957259cce61ab091f`).
- [ ] Pass exact-head CI #3097 and verify plan load/reload, empty-state, error-state, and returning-from-session flows.
- [ ] Register Azkar with Quran Foundation Developer Console; obtain app credentials without embedding secrets in APK.
- [ ] Implement Quran Foundation Content Sync for `quran_core` + selected Arabic `tafsirs`, with authenticated sync, integrity/version checks, atomic local snapshots, offline reads, and required 7-day refresh when connected.
- [ ] Render verified `text_uthmani_tajweed` rule markup in text mode; evaluate QCF V4 (`code_v2`, Mushaf 19) only if its exact fonts/assets and usage terms are integrated.
- [ ] Keep QuranEnc tafsir API as a secondary candidate until offline redistribution permission/package format is confirmed.
- [ ] Integrate the exact approved Library artwork `Ornate Green and Gold Islamic Manuscript Frame.png` as a transparent-center frame overlay; add matching ayah medallions and preserve thickness/density/opacity/color controls without covering Quran text.
- [ ] Run exact-head CI, installable Debug APK, and visual/functional device acceptance on tablet and phone before merge.
- **Guardrail:** no merge, Release build, or V2 live switch until acceptance gates pass.

---

## Current gate — 2026-12-15
- [ ] Pass CI #3053 for duplicate-import repair.
- [ ] Pass exact-head CI for grouped Dhikr scoring using per-content targets (unequal-target and duplicate-member cases).
- [ ] Verify immutable historical snapshots, current ledger projection, and closed-day precedence.
- [ ] Keep V1 authoritative until migration and source parity gates pass.

---

## Current gate — 2026-12-15
- [ ] Verify duplicate-import repair with exact-head CI.
- [ ] Replace synthetic grouped-Dhikr target with a consistent calculation based on per-content targets and test unequal member targets.
- [ ] Verify historical snapshots, current ledger, and closed-day precedence.
- [ ] Keep V1 authoritative until parity and migration gates pass.

## Current gate — 2026-12-15
- [ ] Repair CI #3051 Kotlin visibility failure in `DailyPlanAchievementRepository.aggregateCurrent`.
- [ ] Pass exact-head CI before closing the live achievement projection slice.
- [ ] Audit grouped Dhikr target calculation (remove placeholder target 1000; use actual per-content targets) before production wiring.
- [ ] Keep V1 dashboard authoritative until source parity and migration gates pass.

## 2026-12-14 — Daily Plan migration coordinator VERIFIED

- [x] Exact-head CI [#49374103802](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49374103802) **SUCCESS** on `522ca16e525ed1a237f4c8dbec8e3738cde69ed7`.
- [x] Migration coordinator stages per-date legacy task definitions and separate task/Quran progress in isolated migration keys.
- [x] Readback verifies staged rule + both progress ledgers and persists VERIFIED journal state; no COMMITTED state or live-read switch.
- [x] Duplicate Quran page IDs rejected before set normalization; regression test included.
- [x] Stable Debug signing-certificate check, Kotlin/unit tests, Android test compilation, Lint and Quran/QVP/Tanzil package validation passed.
- [x] Debug APK job skipped; no APK/Release output.
- [ ] Read-only V2 projection bridge: recurring rules + verified staged date overrides + date-scoped progress.
- [ ] Prove recurring and migrated items do not duplicate; closed dates resolve only immutable snapshots; preserve V1 fallback.
- [ ] Integrate display/calendar after read parity; monthly/yearly achievement aggregation; full day-cycle and device acceptance.
- **Guardrails:** V1 remains authoritative; no live data migration, V2 UI write switch, APK, device acceptance or merge. PR #124 Draft/open; main unchanged.

---

## 2026-12-14 — Daily Plan migration safety checkpoint

- [x] Shared process-wide mutation lock across closure, Quran date progress, Dhikr progress, rule store and migration journal.
- [x] Cross-store concurrency regression: rule mutation waits for closure critical section.
- [x] Durable migration attempt numbering and distinct retry identities after rollback.
- [x] Preserve rolled-back journal records; active attempts reuse; committed attempts remain terminal; corrupt journal data fails closed.
- [x] Exact-head CI [#49246080862](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49246080862) **SUCCESS** on `99f923fa8433a217351b2dfb79106bb2c5da7d38`.
- [x] Debug APK job skipped; no APK/Release output.
- [ ] Migration coordinator: source re-fingerprint, staged writes, readback verification, restart recovery and rollback under the shared lock.
- [ ] Prove V1 bytes unchanged; only then consider reversible V2 live-read bridge.
- [ ] Four Daily Plan workspaces, full UI/accessibility/navigation tests and device acceptance.
- **Guardrails:** V1 authoritative; no live-read switch, migration write, device acceptance or merge. PR #124 remains Draft/open.

## 2026-12-14 — Dhikr/task identity parity verified

- [x] Validate frozen task IDs and canonical Dhikr IDs against the exact archived V1 plan.
- [x] Reject duplicate task IDs and Dhikr counters outside archived group membership.
- [x] Preserve Quran, prayer-accountability and immutable closure parity checks.
- [x] Add regression test proving invalid frozen membership blocks migration without mutating source data.
- [x] Exact-head CI on `82c94c1be814ca8d9b9dcab6c5c0cf377be8e81b`: run [#49235172625](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49235172625) **SUCCESS** at 07:43:46 UTC; Debug keystore and Kotlin/tests/Android test compilation/Lint/Quran validation passed.
- [x] Confirm APK job skipped; no APK/Release generated.
- [ ] Deterministic migration journal, source re-fingerprint, idempotent staging, readback verification, interrupted-run recovery and rollback tests.
- [ ] Keep V1 authoritative; no V2 live switch until all migration gates pass.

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

## 2026-12-13 — Main Settings save-path hardening

- [x] Trace settings global-target callback through plan storage and alarm scheduling.
- [x] Move settings-triggered plan reconciliation and reminder scheduling to serialized background work.
- [x] Contain closed-day/corrupt-plan failures at the Settings callback boundary.
- [x] Add grouped/individual completion and closed-day regression coverage.
- [ ] Exact-head CI for `194bab4dfb150914723bc8390e0c3a5d9da5edc8` — pending.
- [ ] Device reproduction/Logcat validation and confirmation that saving Settings no longer closes the app.
- [ ] Debug-only APK only after CI success and when needed for device validation; no Release output.

# Azkar — Clean Rebuild Roadmap

**Last updated:** 2026-12-11 (Egypt time)  
**Active rebuild branch:** `rebuild/clean-application-2026-12-11`  
**Immutable source baseline:** `main` at `189c471dcf6932bc8c57a896dddc6657093b8651`  
**Rule:** the old implementation is a read-only source/reference until the new project passes all acceptance gates. No deletion or destructive cleanup before final verification.

## Mission and acceptance contract
Reconstruct Azkar as one clean, maintainable application by inventorying the old project, independently reviewing each candidate file/feature twice, migrating only validated work, rebuilding integration deliberately, and proving functional parity before retiring obsolete material. A newer timestamp or larger branch is not evidence of correctness.

## Phase 0 — Governance and baseline
- [x] Confirm the project is Azkar and establish a dedicated clean-rebuild branch from the exact `main` baseline.
- [x] Keep `main` unchanged as the read-only source baseline.
- [x] Record the no-delete-before-acceptance rule and the two-pass migration gate.
- [x] Verify branch head and preserve a reproducible baseline snapshot/tree inventory (463 tree entries / 343 files; baseline tree SHA recorded).
- [ ] Record app identity, version/build, signing, content provenance, and device/test constraints as protected invariants.

## Phase 1 — Repository and workstream inventory
- [x] Capture complete recursive baseline tree inventory (343 files; semantic ownership/dependency classification continues).
- [x] Capture 108 branches and 96 PRs returned by GitHub; classify priority workstreams (detailed review continues).
- [ ] Complete the workstream matrix for all 108 branches / 96 PRs, including CI and device evidence. (PR #122 failed exact-head verification; PR #123 passed; full matrix pending.)
- [ ] Identify duplicate, divergent, superseded, incomplete, and undocumented implementations.
- [x] Produce initial baseline module/architecture map and MainActivity responsibility-region map; [ ] complete call-site/state/dependency graph before code migration.

## Phase 2 — Double revision (per file and feature)
- [ ] Pass A — technical/source review: compare candidate against baseline and competing branches; inspect behavior, API, dependencies, tests, provenance, and change history. (Group/content and importer slices reviewed; full candidate set pending.)
- [ ] Pass B — independent integration review: verify architecture fit, call sites, data compatibility, regression risk, UX requirements, and test coverage. (Group/content domain Pass B completed; remaining candidates pending.)
- [ ] Assign every candidate one explicit disposition: `ACCEPT`, `REWORK`, `REJECT`, or `DEFER`, with evidence and rationale. (Group taxonomy candidates classified; broader PR review pending.)
- [ ] Record file-level decisions in `docs/rebuild/FILE_MIGRATION_LEDGER.md`; no implicit or bulk PR merges.

## Phase 3 — Clean architecture and project skeleton
- [ ] Define module boundaries, domain ownership, data contracts, navigation boundaries, design-system ownership, and platform adapters. (Source/user group ownership and V2 content contract drafted; full architecture remains pending.)
- [ ] Validate the draft V2 JSON Schema with a standards-compliant validator and real V1/V2 golden fixtures. (V1 model/codec/schema/runtime validator now inspected; schema parity and fixtures remain open.)
- [ ] Create only the required skeleton and architecture decision records after inventory.
- [ ] Preserve Android/Kotlin and any separately scoped HarmonyOS/ArkTS deliverables without claiming unsupported platform parity.
- [ ] Protect package identity, signing identity, version/build, offline-first behavior, RTL, accessibility, and user data unless explicitly approved otherwise.

## Phase 4 — Controlled migration and reconstruction
- [ ] Migrate only `ACCEPT` items in small dependency-aware batches.
- [ ] Rework accepted behavior where its old implementation violates the target architecture.
- [ ] Recreate integrations instead of copying monolithic or conflicting entry points blindly.
- [ ] Add/port regression tests with every behavior batch.
- [ ] Update roadmap, tracker, migration ledger, changelog, and project memory after each completed batch.

## Phase 5 — Verification and optimization
- [ ] Compile and test each increment on the exact branch head.
- [ ] Run unit, integration, lint, static-analysis, content-integrity, and architecture checks. (PR #122 exact-head failure localized to missing ExperimentalMaterial3Api opt-in on AppearanceSheet ModalBottomSheet; PR #123 passed; no checks run on rebuild branch.)
- [ ] Compare feature inventory against the source baseline; investigate every missing or changed behavior.
- [ ] Validate RTL, Arabic typography, accessibility, phone/tablet layouts, persistence, offline behavior, and migrations.
- [ ] Build Debug only when authorized and source readiness is established; no Release output without separate approval.
- [ ] Physical-device acceptance on Huawei MatePad 2023 and a supported Android phone remains distinct from CI.

## Phase 6 — Final acceptance and retirement
- [ ] Complete functional parity and data-safety review.
- [ ] Produce final CI/test/device evidence tied to exact commit SHA.
- [ ] Obtain explicit acceptance of the clean rebuild.
- [ ] Archive the old source/reference and migration evidence.
- [ ] Delete obsolete copies only after archive integrity and final acceptance are verified.

## Current execution checkpoint — updated 2026-12-13
- Phase 0 governance and isolated rebuild baseline: established; `main` remains the immutable source baseline.
- Phase 1 inventory: repository tree, branch/PR counts, priority PR comparisons, and initial architecture map recorded; semantic ownership/dependency classification and the complete workstream matrix remain in progress.
- Controlled source migration is active in `:core-domain`; the branch contains migrated domain models, policies, engines and tests, plus the V2 hierarchical user-group management integration.
- Latest exact-head workflow [#2810](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49081892132) passed on `42bc5ec978c7e95c18d426169bd34b7593621cba`, including Kotlin/tests, Android test compilation, lint, Quran source validation, stable Debug signing and manual Debug APK assembly. APK artifact `azkar-debug-apk-2810` is available.
- Physical-device acceptance, Quran end-to-end download/offline verification, prayer UX/device checks, RTL/accessibility review, content import/backup validation, and full feature parity remain open.
- PR #124 remains Draft/open and unmerged. `main` is unchanged. No Release build, destructive archive operation, or device-data migration is claimed.

## Operating rules
1. One canonical active roadmap and one canonical memory index; update in place.
2. Never overwrite the source baseline or destroy old material during comparison.
3. Do not transfer a whole PR/branch without file-level evidence.
4. Preserve source provenance and religious-content review status.
5. Every status change must cite a commit, CI run, test report, or explicit review evidence.
6. Record blockers honestly; do not mark planned work as completed.

---

## V11 — خط أساس الموسوعة المعتمد تقنيًا (2026-12-10)

- [x] تثبيت ملف V11 كمصدر JSON المرجعي الوحيد في التطبيق؛ blob SHA: `2d83b10d6f82bab92ed3ace96bf4e5f6e5d9a3ce`.
- [x] دمج PR #55 في main عبر `b78834b51d60119af6f93d7488744f086f8abed9`؛ CI النهائي #48278133672 ناجح.
- [x] اعتماد baseline الاستيراد: 288 سجلًا / 347 موضعًا / 25 قسمًا / صفر غير مصنف.
- [ ] اختبار استيراد JSON عبر منتقي الملفات (SAF) على Huawei MatePad 2023 وهاتف Android، والتحقق من عدم المساس ببيانات المستخدم.
- [ ] إتمام المراجعة العلمية المستقلة للنصوص والأحاديث والفضائل والتخريج، وتسجيل نتيجة كل مادة ومصدرها. حتى ذلك الحين تظل الحزمة DRAFT دينيًا ولا يجوز وسمها VERIFIED.
- [ ] بعد اختبار الجهاز والمراجعة التحريرية، حدّث حالة القبول دون تغيير بصمة المصدر إلا عبر PR مراجَع واختبارات جديدة.

تفاصيل الدمج والقرارات والاستثناءات في [تقرير تسليم V11](docs/content/V11_PR55_HANDOVER_2026-12-09.md) و[تقرير مراجعة الموسوعة](docs/content/ENCYCLOPEDIA_IMPORT_REVIEW.md).

---

## Verified checkpoint — Quran reader/catalog integration merged (2026-12-10)

- PR [#83](https://github.com/Mohammedazizhedia/Azkar/pull/83) is merged to main (squash commit `0005c08684d4f77bac24add76a95a39022ef26a3`).
- Exact-head CI [#2306](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48423136455) passed Kotlin/tests/lint, catalog signing tests, Quran.ws pinned archive validation and Tanzil package validation. APK job was skipped; no APK or device acceptance.
- The default catalog URL is now in main, but `quran-content` does not exist yet and the URL still returns 404. Signed publication is the next gate; it needs the dedicated Ed25519 secret and manual workflow dispatch.
- After publication, verify catalog + signature, then build Debug APK and test the 604-page download and offline reader on tablet/phone.

---

## Download Center URL integration — 2026-12-10

- Done in Draft PR #83: set the user-provided stable catalog URL as the default, retain editable URL input, and preserve existing saved custom URLs.
- Pending: exact-head CI [#48423058284](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48423058284), PR review/merge, dedicated catalog-signing secret availability, and manual signed publication.
- Current catalog URL returns 404 because `quran-content` is not yet published. No download is available until the signed catalog and signature files exist.

---

## Current Mushaf delivery gate — 2026-12-10

- In progress: consolidated PR [#83](https://github.com/Mohammedazizhedia/Azkar/pull/83) wires installed Quran.ws Madinah pages into the reader and adds the verified `madinah_pages` entry to the signed-catalog publishing workflow.
- Pending: exact-head CI and review; merge only after success.
- After merge: ensure the separate catalog-signing secret matches the Android-pinned Ed25519 key, then manually publish the catalog. Do not expose the private key in chat.
- Final acceptance: paste the published catalog URL in Download Center, download the 604-page package, and verify page rendering/offline reading on tablet and phone.
- No APK, publication, merge, or device acceptance is claimed yet.

---

## Daily Plan Dhikr session navigation — 2026-12-09

Implementation branch `feature/daily-plan-dhikr-session-mainline-2026-12-09` is based on current main. The task route now opens one unified normal Dhikr list for all selected Dhikr members of the chosen date, resolved by canonical V11 IDs and source order. Back returns to the same plan date. JVM regression tests were added; CI pending. Remaining Issue #24 work and phone/tablet acceptance stay open. The older 2026-12-07 branch is divergent and is not merged.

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

## Daily Plan and Hijri calendar — clean-main integration checkpoint (2026-12-09)

- [x] Create a clean integration branch directly from current main `0f7b233469531e9efc3b3b563917e5e1680bb72d`.
- [x] Open Draft review PR [#73](https://github.com/Mohammedazizhedia/Azkar/pull/73); do not merge until latest exact-head CI and review gates pass.
- [x] Transfer the Daily Plan dashboard, closure/archive layer, local Eid-date settings, offline Hijri calendar, domain engines, and their JVM/Android test sources from PR #43 without importing its stale branch ancestry.
- [x] Preserve current-main Quran.ws/QVP, V11, prayer, bubble/curtain, Android workflow, package identity, version/build, and signing files; keep current-main `MainActivity.kt` and its Quran resolver callback.
- [x] Exact-head PR verification passed on `aea40c66567e4472539b5237e69f3184ebdde34c` — Actions run [#2243](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48373303823): 362 JVM tests, Kotlin compilation, Android test-source compilation, Debug/Release lint (0 errors), Quran.ws QVP and Tanzil package checks, and stable Debug signing verification all passed.
- [x] Reviewed CI report artifact: 362 tests, 0 failures, 0 ignored; lint 0 errors and 36 warnings. Android instrumentation sources compiled but were not executed.
- [ ] Validate the actual calendar, plan navigation, and tablet/phone layouts on Huawei MatePad 2023 and an Android phone.
- No APK was built. Source transfer is not UI acceptance or feature completion.

---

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

# Azkar — Product & Engineering Roadmap

Last updated: 2026-12-07  
Repository: https://github.com/Mohammedazizhedia/Azkar

Legend: [x] source implemented (current-HEAD verification pending) · [ ] open / not yet implemented or validated.

## Stage 1 — Project foundation and content lifecycle
- [x] Android Kotlin / Compose application foundation.
- [x] Versioned content schema v1, JSON codec and strict validator.
- [x] Immutable staging, DRAFT → REVIEW, diff fingerprint, approval and rollback.
- [x] Bundled first batch as DRAFT preview (47 canonical / 46 placements).
- [ ] Independent editorial verification and approval of all religious text, virtue, and references.
- [ ] Detailed field-level diff UI and complete editorial audit trail.

## Stage 2 — Brand identity
- [x] Retain all 16 selected theme directions.
- [x] Four legacy palettes are wired into the current UI; the 16 directions remain candidates, not 16 fully implemented theme systems.
- [ ] Complete and validate all 16 Light / Dark / System theme variants across every screen.
- [x] Preliminary 16-theme widget palette mappings exist; visual contrast and launcher validation remain open.
- [ ] Final visual design approval, Arabic typography and diacritics review.
- [ ] Contrast audit for every palette and component.
- [ ] Obtain and integrate the user's exact bilingual Arabic/English launcher icon asset.

## Stage 3 — Screens and interaction design
- [x] Initial screen design and wireframe specifications.
- [x] Initial Home, collection filters, statistics dialog, settings dialog, content management, and Widget Studio source foundations (not accepted as finished UI).
- [ ] Final visual mockups and user review.
- [x] Daily-plan tasks display the linked dhikr text instead of numbered source titles; existing schedule/reminder/progress controls remain intact (device validation pending).
- [x] Configurable direct opening for categories without subgroups; categories with subgroups retain nested navigation and the show-all action.
- [x] Shared Quran-aware dhikr card template: curly-braced ayah text, centered basmala, and surah/ayah reference footer; source/virtue details remain expandable.
- [x] Custom-group create/edit validation rejects duplicate names and preserves stable group identity/order.
- [ ] Full responsive phone/tablet validation, RTL/LTR, font scaling, screen readers, and touch-target audit.

## Stage 4 — Architecture, settings, accessibility
- [x] Typed settings model and backward-compatible SharedPreferences adapter.
- [x] Opt-in ijtihadi count mode (off by default), separate per-section/per-subgroup ijtihadi overrides, and progress-preserving mode switching.
- [x] Editorial status markers with three selectable display styles and a global disable switch.
- [ ] Fully usable appearance settings UI: all 16 palettes, Light/Dark/System, typography, density, and per-screen preview. Typed model exists; current UI does not expose complete customization.
- [x] Font scaling, reduce motion, counter haptics, Focus Mode keep-screen-on.
- [ ] Durable database selection/migration and repository/state extraction from MainActivity.
- [ ] Sound settings and full accessibility implementation/audit.
- [ ] Automated migration and process-death tests for all user stores.

## Stage 5 — Adhkar, counters, groups, and content exchange
- [x] Counter progress persistence and target changes that preserve progress.
- [x] Selectable repetition alternatives and completion behavior with Undo.
- [x] Focus Mode active-session recovery and completed-session history.
- [x] Favorites and private per-dhikr notes.
- [x] Custom user groups stored separately from canonical content.
- [x] Multi-select individual adhkar and multiple built-in/custom groups.
- [x] Share selected content via Android Sharesheet.
- [x] Export selected adhkar as TXT, Markdown, JSON, CSV, and HTML.
- [x] CSV import to DRAFT packages and JSON import.
- [x] Dynamic category/section discovery without a fixed section-count ceiling; JSON importer test source covers 100 additional sections.
- [x] Thirty-day trash with restore and Undo; expired entries remain hidden.
- [x] Multi-sheet XLSX import source: Arabic title/header rows, default and ijtihadi count columns, status/source notes, subgroup headings, consolidated membership matrix, exact-text deduplication, and dynamic section columns.
- [ ] Import the user's V10 workbook on-device, confirm the consolidated 322-placement / 264-source-material index against the generated DRAFT, and complete editorial review before approval.
- [ ] Import/export round-trip and large-file/device tests.
- [x] V10_2 membership matrix source implementation: searchable rows, group columns, editable checkmarks, and immutable DRAFT revision persistence (build/device validation pending).
- [ ] Complete custom-group management, rename/reorder, and per-item reorder workflow.
- [ ] Tap-card selection mode, explicit Select all / Clear all for the current filtered list, and selection UX without relying on a small checkbox.
- [ ] Complete content library search, tags, filters, and editorial source drill-down.

## Stage 6 — Analytics and daily planning
- [x] Counter activity event log.
- [x] Daily, rolling 7-day, rolling 30-day totals and current streak.
- [x] Session history and duration summaries.
- [x] Today/Tomorrow plan task selection with multi-group selection, stable-ID duplicate prevention, date-keyed history, and local-midnight rollover source (tests/device validation pending).
- [ ] Reusable plan templates, advanced goals, and full reminder/analytics coverage.
- [ ] Full-screen analytics dashboard with planned-vs-completed percentages, per-task progress, weekly/monthly charts, plan history, and tomorrow-plan creation/copy/edit.
- [ ] Month/year reports, heatmaps, goal-vs-completion, timezone/DST edge tests.
- [ ] Smart Counter Recovery from validated activity snapshots.

## Stage 7 — Widgets and Widget Studio
- [x] Independent per-AppWidget-ID configuration.
- [x] Compact, standard, and expanded layout density options.
- [x] Arabic weekday, clock, Gregorian date, Umm al-Qura Hijri date and adjustment.
- [x] Prayer timetable, next prayer, countdown, and selected independent text.
- [x] Independent text editor with exact body preservation, source/reference, pinning, and reorder.
- [x] Manual prayer timetable settings and offline calculated prayer schedule options.
- [x] App-linked counter widget element with canonical counter repository +/− actions.
- [x] Sixteen preliminary widget theme mappings.
- [x] Best-effort WorkManager refresh request.
- [ ] Minute-level countdown freshness (subject to Android scheduling constraints; do not promise exact ticks).
- [ ] Confirm launcher widget discovery/add flow on a physical tablet; user currently reports no widget visible.
- [ ] Launcher resize, responsive layout, battery restrictions, process recreation, and multi-instance device validation.
- [ ] Save/import/export widget presets and templates.
- [ ] Universal widget actions and richer tap targets/actions.

## Stage 8 — Prayer and spiritual utilities
- [x] Offline solar calculation engine for Egyptian, Umm al-Qura, MWL, North America, and Karachi methods.
- [x] Per-prayer minute corrections (-30 to +30) persisted and exposed in Widget Studio for Fajr, Dhuhr, Asr, Maghrib, and Isha.
- [x] Standard/Hanafi Asr and high-latitude twilight rules.
- [x] Manual coordinate entry and timezone support; no location permission requested.
- [ ] Cross-check calculation results against trusted local timetables for multiple seasons/cities.
- [ ] Optional opt-in automatic device location provider and verified city database; current prayer dashboard requires manual coordinates.
- [x] Offline Qibla bearing calculation and widget display from manually entered coordinates.\n- [ ] Magnetic compass sensor/calibration, Adhan notifications, DST edge tests, and offline schedule cache.
- [ ] Hijri date source/region disclosure and calendar view.

## Stage 9 — Quran and recitation
- [x] Quran/Hafs and optional tafsir package provenance models, metadata validation, exact-text/search-only separation, and SHA-256 integrity verifier.
- [ ] Licensed offline Hafs Quran data package and page-faithful assets with checksum, source notice, and independent text validation.
- [ ] Search, bookmarks, reading progress, and khatma.
- [x] Tafsir edition package metadata contract for Ibn Kathir, al-Tabari, al-Sa'di, and optional al-Muyassar.
- [ ] Verify exact edition/publisher/redistribution license and integrate optional downloadable tafsir packages.
- [ ] Offline recitation with licensed audio and download controls.
- [ ] Exact text integrity and editorial verification pipeline.

## Stage 10 — Backup, sync, and security
- [ ] Encrypted backup/restore with user-controlled recovery key.
- [ ] WebDAV / Nextcloud and local-network QR/NSD sync.
- [ ] Optional user-owned relay and conflict-safe synchronization.
- [ ] Android Keystore integration and threat model.
- [ ] Encrypt sensitive notes and backups; assess database encryption.
- [ ] Security/privacy documentation and permission minimization.

## Stage 11 — Professional features and differentiation
- [x] Basic local time-aware adhkar suggestions using unfinished progress and favorites, without network access.\n- [ ] Advanced Azkar Intelligence with user-controlled routines, explainable recommendations, and privacy settings.
- [ ] Smart Counter Recovery and conflict detection.
- [ ] Universal Widget Actions.
- [x] Basic Content Integrity Report for technical metadata, missing fields, and duplicate-body indicators.\n- [ ] Full source/revision/provenance drill-down and editorial verification workflow.
- [ ] Local Design Presets Marketplace / importable presets.
- [ ] Device Compatibility Engine and widget layout diagnostics.
- [ ] Ramadan mode, child mode, encrypted dua journal, profiles, shortcuts, wearables where supported.

## Stage 12 — Quality, compatibility, and security validation
- [x] Unit tests authored for core models, content validation, export, CSV import, analytics, prayer calculation, and widget config.
- [x] Instrumentation tests authored for preference repositories, groups, trash, widget settings, and persistence.
- [x] Execute JVM unit tests and Android lint on commit `791bb47127cb8e915cfe5850e0f847c36843083a`: 104 tests passed, lint 0 errors / 10 warnings.
- [ ] Resolve Android instrumentation failure on emulator (run #661 attempt 2 also failed); JVM unit tests passed and Debug/signed Release packaging plus signature verification succeeded, but this is not a fully passing CI run.
- [ ] Execute instrumentation tests on the user's tablet.
- [ ] Accessibility, performance, migration, security, dependency review, SAST, SBOM, and MobSF.
- [ ] Verify Mode A contains no Google SDK/services.
- [ ] Native HarmonyOS application/widget implementation and validation.

## Stage 13 — Build, release, and delivery
- [x] Guarded GitHub Actions workflow and release signing configuration.
- [x] Workflow now includes unit tests and Android lint before packaging.
- [ ] Current-HEAD Debug and signed Release builds pass.
- [ ] Verify APK signatures, SHA-256 checksums, version metadata, and artifact contents.
- [ ] Install/update over the user's existing signed app without uninstalling.
- [ ] Arabic/English README, privacy policy, permissions, release notes, and support docs.
- [ ] Final user acceptance: **اعتمد**.

## Current validation state
All [x] entries above mean source implementation exists; they do not imply successful compilation, tests, or on-device behavior on the latest commit. The user reported on 2026-12-05 that the current UI is not acceptable: home reading area is crowded out, group management/selection is incomplete, settings are inadequate, analytics lacks daily plans/dashboard, automatic prayer location is absent, widgets are not visible on their tablet, the launcher icon is still old, and the app freezes/exits. These are release-blocking acceptance gaps. See docs/USER_ACCEPTANCE_REWORK_2026-12-05.md. The latest development changes still require current-HEAD CI and device verification. The first religious content batch remains DRAFT and unverified.



## Additional implementation checkpoint — 2026-12-04
- [x] Multi-format sharing as well as export through Android Sharesheet (TXT, Markdown, JSON DRAFT package, CSV, HTML).
- [x] Basic Content Integrity Report for technical metadata/duplicate checks; richer source/revision drill-down remains open.
- [x] Offline Qibla bearing calculation and dashboard widget display from manually entered coordinates.
- [ ] Compass sensor calibration/rotation and Qibla verification on physical devices.



- [x] Direct first-worksheet XLSX import with bounded ZIP/XML parsing, path checks, macro rejection, and formula-cell rejection. (Current source implementation; automated and real Excel compatibility tests still required.)


## Validation and security checkpoint — 2026-12-04
- XLSX importer source now rejects duplicate ZIP names, unsafe archive paths, macro-enabled content types, external worksheet relationships, and traversal in worksheet relationship targets; regression test cases were added.
- Latest run `47426942683` compiled production Kotlin and packaged Debug but failed in Android instrumentation before any test ran (0 tests; instrumentation process crashed). This is not a passing instrumentation run.
- CI retry configuration now uses Android API 34, explicit emulator memory/no-snapshot options, and failure logcat artifact capture. Current-HEAD unit tests, instrumentation, lint, signed Release packaging, APK signature checks, and device update-installation remain required.


## Quran UX reference checkpoint — 2026-12-04
- [x] User selected Madarsoft Quran (`com.madarsoft.quran`) as the primary Mushaf-reading UX benchmark.
- [ ] Deliver equivalent-quality page-based Mushaf reading, navigation, reading position, bookmarks/khatma, recitation/tafsir access, and reader controls within Azkar's own visual identity.
- [ ] Integrate official licensed Madinah page/font assets and a verified offline Quran package; implement page-faithful rendering and page-turn interaction.
- [ ] Integrate provenance-verified Tajweed/difficult-word metadata, tafsir editions, translations, and offline recitation packages.
- [ ] Generate an installable test APK for tablet feedback; keep emulator instrumentation status explicit and do not label a candidate build as a validated release.

## UX/UI implementation checkpoint — 2026-12-05
- Adhkar progressive navigation and swipe-expand group cards: `a284929` (source branch `main`).
- Prayer dashboard secondary sections collapse and expand by tap/swipe: `66df05a`.
- Settings tabs support horizontal swipe navigation: `1dd9758`.
- Current-HEAD CI is still required; phone/tablet acceptance and full Issue #2 completion remain open.
- Navigation polish commit `577db3a` fixes the root title when returning from favorites; latest current-HEAD CI run #1080 is still running.


## Settings Studio typography increment — 2026-12-05
- Font scaling now supports 80–200% with six quick presets and a live Arabic preview; General settings now links directly to Appearance Studio.
- Source commits: c855185, 3a44ad3. This is an initial slice only; full settings IA, collapsible sections, and device acceptance remain open.


## Settings Studio layout increment — 2026-12-05
- Appearance Studio now uses four expandable groups: theme/colors, glass surfaces, typography/reading, and accessibility/custom colors. Theme and typography are initially expanded to expose the most-used controls.
- Commit 21c46ece; current-head build #1100 is queued. Full device acceptance remains open.


## RTL + settings icons — 2026-12-05
- Root Compose direction explicitly set to RTL; settings section headings and key controls now include meaningful icons.
- Corrected stale unit-test bounds to match 80–200% font scale. Current-head CI run #1101 pending; no new APK distributed yet.


- Commit `bfabf133` extends meaningful icons to all remaining Appearance Studio controls. Latest-head CI pending.


- Settings Studio typography increment: Quran text now has an independent persisted 80–200% size control and six presets, separate from adhkar and general UI scaling (`aa4e700`–`2fdb9ff`). Latest-head CI #1122 pending; tablet acceptance remains open.


### Settings Studio — Quran typography preview refinement (2026-12-05)
- The Quran preview inside Appearance Studio now uses the bundled offline Amiri Quran font (`AzkarFonts.amiriQuran`) instead of the platform default, and its preview line height is tuned for Quranic glyphs.
- This is a preview-only refinement; the persisted Quran size control remains independent from adhkar size. No religious source text or content data was changed.
- Commit: `234dab02c6d1cad453aac41cf99625335f4b0760`.
- GitHub Actions run: `47563605361` (queued at checkpoint; not yet validated). Do not mark Settings Studio complete until build, tests, and tablet acceptance pass.


## 2026-12-06 — Consolidated requirements and current UX follow-up
- Canonical cross-conversation requirements and implementation/validation matrix: docs/MASTER_REQUIREMENTS.md.
- Latest user instruction: no builds. Source edits and GitHub documentation only until explicitly requested.
- Latest UX source changes: system-bar insets; temporarily hidden completed adhkar restore on system Back and bottom Home while preserving counts/Undo; home opacity binding; full-row daily-plan navigation; target-aware completion percentage; local-midnight plan-date refresh. Physical acceptance remains pending.
- Preserve daily/weekly/monthly/yearly achievement history and counter event records. No analytics reset or destructive plan migration.
- App version remains 0.3.0-dev; app build number remains 7. Do not increment until an installable build is explicitly requested.
- Actions run #1295 (ID 47643755919) had already started before the no-build instruction; do not trigger another build or distribute an artifact based only on that run.


## Daily Plan selection expansion — recorded 2026-12-06
- [ ] Add whole-group selection to both Today and Tomorrow plans.
- [ ] Add expandable per-dhikr checkboxes, with the ability to deselect individual items after selecting a group.
- [ ] Persist task identity by stable dhikrId, independent of group/list order and display name.
- [ ] Prevent duplicates per plan date; preserve progress, reminders, completion, and analytics history.
- [ ] Add unit/UI tests for group selection, partial selection, reorder/rename stability, and Today/Tomorrow isolation.
- [ ] Validate RTL and touch targets on phone and tablet.
- Specification: docs/DAILY_PLAN_SELECTION_SPEC.md. This is a requirement backlog item, not an implementation claim.


## Daily Plan selection expansion — implementation update 2026-12-06
- [x] Add whole-group selection to Today and Tomorrow using the selected-date plan dialog.
- [x] Add expandable main groups and subgroups with independent dhikr checkboxes and mixed selection/exclusion.
- [x] Persist selected task identity through stable dhikrId, not list position/index.
- [x] Prevent duplicate dhikr tasks per plan date while preserving non-dhikr tasks.
- [x] Add JVM unit cases for duplicate protection, stable identity, and Quran task retention (authored; not run).
- [ ] Run unit tests and compile after the user authorizes a build.
- [ ] Validate RTL, touch targets, and actual Today/Tomorrow behavior on phone and tablet.
- [ ] Verify task launch, reminders, and persisted plans on device.
- Specification: docs/DAILY_PLAN_SELECTION_SPEC.md. Source implementation is present; runtime validation remains pending.

## Daily Plan group management — implementation update 2026-12-06
- [x] Rename an adhkar group within the selected date's plan; update its member task labels without changing task IDs or dhikrId identity.
- [x] Move an entire group up/down in the plan while retaining the group's internal dhikr order.
- [x] Preserve scheduled times, reminder lead times, completion flags, stable dhikr links, and non-dhikr task records during group operations.
- [x] Add JVM tests for group rename preservation, group reordering, internal order, and move-boundary behavior (authored; not run).
- [ ] Run compile/tests only after explicit build authorization; validate the interactions on phone and tablet.
- Source implementation is present. Runtime and device validation remain pending; no build was triggered.

## Daily Plan individual task controls — implementation update 2026-12-06
- [x] Edit a task's plan display title, scheduled time, and reminder lead (0–60 minutes).
- [x] Reschedule upcoming alarms after a task edit is saved.
- [x] Move a dhikr task up/down within its own group while retaining its stable task ID and dhikrId.
- [x] Preserve canonical dhikr content, target count, counter progress, completion state, and group membership during plan-task edits.
- [x] Add JVM tests for edit preservation/validation and within-group movement (authored; not run).
- [ ] Compile/run tests after explicit build authorization; verify UI touch targets, persistence, and alarm behavior on phone/tablet.

## Home Studio — full dashboard personalization (2026-12-06)
- [x] Audit existing appearance model/provider and Home component wiring before adding preferences.
- [x] Implement safe, versioned Home-only overrides for background, colors/theme, typography, icon families/size, and card styles.
- [x] Add live preview with Apply/Cancel/Reset and per-card inheritance/override.
- [x] Add JVM test cases for validation and defaults (authored; execution and cancel/apply integration tests remain pending).
- [ ] Review RTL/LTR, phone/tablet layouts, contrast, image fallback, large fonts, and touch targets.
- Detailed acceptance checklist: `docs/HOME_STUDIO_SPEC.md`.
- Keep current compact HYBRID composition; no build or CI until the user explicitly authorizes it.

## Home Studio — implementation slice 1 (2026-12-06)
- [x] Add Home-only appearance model and safe versioned persistence without changing global preferences.
- [x] Add independent background/surface/accent HEX controls.
- [x] Add solid/glass/outlined/elevated card styles, opacity, and corner radius.
- [x] Add three semantic icon treatments and independent icon scale.
- [x] Add follow-global typography or Home-only font family/scale.
- [x] Wire Home settings to major Home dashboard cards and add a preview tile/reset action.
- [x] Add unit tests for defaults and validation (authored; not run).
- [x] Add private photo/image library, crop/focal point, and overlay controls.
- [x] Add separate icon artwork families with selected-state preview.
- [x] Add per-card overrides, padding/density/spacing, and Home-only theme mode/palette.
- [x] Add transactional preview/apply/cancel and contrast guard for custom colors.
- [ ] Review all Home surfaces, RTL/LTR, phone/tablet, large text, accessibility and persistence on device.
- No build or CI run; current version/build remains 0.3.0-dev / 7.

### Home Studio implementation follow-up
- [x] Preserve existing AppSettings positional constructor compatibility by appending the Home settings property.
- [x] Add a contrast-aware foreground safeguard for Home text and accent roles on custom surfaces.
- [ ] Validate real-world contrast and visual output on phone/tablet; source-level adjustment is not device acceptance.


## Home Studio — continuation 2026-12-06
- [x] Persist Home-only card padding, section spacing, and density presets.
- [x] Wire layout controls to the Home dashboard's major cards and quick-action cards.
- [x] Add test cases for defaults and validation bounds (execution pending).
- [ ] Device image background, crop/overlay, and safe fallback.
- [ ] True separate icon artwork catalogs and full Home icon mapping.
- [ ] Per-card overrides, Home-only theme palette/mode, transactional Apply/Cancel.
- [ ] Full Home typography controls, contrast/accessibility audit, responsive phone/tablet review.


### Home Studio persistence follow-up — 2026-12-06
- [x] Persist image-library references and selected background, image fit, overlay color/strength.
- [x] Persist Home-only theme mode, text/muted colors, font weight, line height, letter spacing.
- [x] Persist per-card override maps with bounded JSON decoding and versioned keys.
- [ ] Complete the corresponding controls and rendering: crop focal position, protected text overlay, independent icon artwork, per-card editor, Home theme application, and full typography preview.
- [ ] Accessibility and phone/tablet visual acceptance.
- No build/tests/CI. Version/build remain 0.3.0-dev / 7.

### Home Studio — implementation follow-up 2026-12-06
- [x] Add two-axis image focal positioning and use it in editor preview and live dashboard.
- [x] Apply a protective overlay with an enforced readable minimum and configurable color/strength.
- [x] Wire the five icon artwork treatments across the main dashboard icon placements.
- [x] Extend per-card overrides to text/icon scale and apply supported overrides in the dashboard.
- [x] Connect Home-only theme rendering and all Home typography controls to the preview/live dashboard.
- [x] Make Apply persist and Cancel discard the draft (including imported images not yet applied).
- [x] Add source-level validation tests (execution pending).
- [ ] Physical acceptance on Android phone and tablet, including RTL, landscape, large text, contrast and crop framing.
- No build/test/CI/device validation. Version/build remain 0.3.0-dev / 7.


## Home Studio — complete Android source implementation 2026-12-06
- [x] Multi-image import from device into app-private storage, up to 12 images / 20 MB each, with thumbnails and bounded decoding.
- [x] Crop / Fit / Fill, horizontal and vertical focal position, overlay color/opacity, and safe fallback.
- [x] Distinct icon artwork families: semantic, outlined, duotone, Islamic geometric, soft filled; all semantic kinds mapped.
- [x] Per-card overrides for 11 cards: style, opacity, radius, padding, spacing, accent/surface colors, font scale, icon scale; reset to general inheritance.
- [x] Independent Home Follow Global / Light / Dark theme and Home-specific colors.
- [x] Staged preview with Apply / Cancel; persist before deleting replaced private images; discard uncommitted imports on cancel/close.
- [x] Home typography family/scale, weight, line height, and letter spacing controls.
- [x] Source-level contrast safeguards and bounded image handling.
- [x] Add JVM tests for model defaults and validation (authored; not run).
- [ ] Run tests/build only after explicit user authorization; no CI dispatched.
- [ ] Validate phone/tablet, screen-reader behavior, large fonts, and contrast over real photographs on devices.
- [ ] Implement equivalent native Home Studio on HarmonyOS.

Source-only status: implementation is present in Android Compose. No build, tests, CI, or device validation were run. Version 0.3.0-dev / build 7 unchanged.

### Cross-screen audit follow-up — 2026-12-06
- [x] Extend shared typography provider to Content Management, Daily Plan, Settings, Appearance Studio and bottom navigation.
- [x] Repair Prayer setup action so it opens a functional local schedule editor rather than Widget Studio.
- [x] Add validation and persistence for calculated/manual prayer setup, location/time zone, methods, manual times and minute corrections.
- [x] Fix malformed Home prayer-card Surface syntax found by source delimiter review.
- [ ] Complete action-by-action regression across all dialogs, navigation routes, counter mutations, imports/exports, widgets and reminders.
- [ ] Phone/tablet visual/accessibility acceptance and authorized build/test/CI.
- No build/tests/CI/device validation. Version/build remain 0.3.0-dev / 7.


## Build identity and Huawei installation trust — 2026-12-06
- [x] Keep VERSION and BUILD_NUMBER as Gradle's single source of truth.
- [x] Make version, build number, and installed application ID clearer in the app navigation drawer.
- [x] Update manual Debug workflow to prepare versioned APK and ZIP package with build manifest, checksum, and signing-certificate report.
- [x] Document Huawei sideloading/debug-signing warning causes and safe false-positive remediation.
- [ ] Inspect the actual installed Huawei APK's signing fingerprint before selecting a stable signing configuration.
- [ ] Confirm whether the Huawei warning is from installer, Optimizer, Petal/AV scanning, or another engine using its exact message.
- [ ] After explicit build authorization, verify APK/ZIP metadata, signature, checksums, and artifact names.
- [ ] Validate a stable publisher-signed package through Huawei's normal review/distribution channel and test install/update on device.
- No build/CI/device validation. Version 0.3.0-dev / build 7 unchanged.


## Prayer accuracy and scheduling hardening — 2026-12-06
- [x] Add offline Egyptian city presets that populate city label, time zone, and coordinates.
- [x] Keep city coordinates editable for more precise local configuration.
- [x] Reconcile/cancel stale prayer alarms when prayer settings change, including when automation is disabled.
- [x] Replace 31-day pending alarm burst with a rolling seven-day schedule replenished by a dedicated local-midnight refresh alarm.
- [x] Account for leap-year length in solar seasonal-angle calculation.
- [x] Add source-level regression tests for leap-year output and Cairo DST offset.
- [ ] Compare calculated Cairo/Giza timings against current official Egyptian authority timetable across winter/summer dates and tune only from verified reference data.
- [ ] Add optional device-location acquisition with explicit permission, clear location preview, and manual city/coordinate fallback.
- [ ] Test notification permission, exact-alarm access, reboot, timezone/date changes, and rolling-window replenishment on Samsung and Huawei devices.
- No tests/build/CI/device validation. Version 0.3.0-dev / build 7 unchanged.

- [x] Add a dated Cairo reference fixture against the Egyptian Survey Authority's published 2026-12-06 times (test authored, not executed).
- [ ] Extend independent reference fixtures to Giza and more Egyptian cities and multiple seasonal dates.


## Home Studio icon artwork — 2026-12-06
- [x] Add a dedicated original illustrated icon family with unique artwork for the Home destinations and tools.
- [x] Preserve existing semantic/rounded/duotone/geometric/soft-filled families.
- [x] Add model-level test source for the new icon family.
- [ ] Review every icon at small/large scales and in both light/dark modes on phone/tablet.
- [ ] Add accessibility descriptions where icons are not paired with visible text.
- No build/tests/CI/device validation. Version 0.3.0-dev / build 7 unchanged.


## Daily Plan reminder and progress audit — 2026-12-06
- [x] Use live target overrides in Home daily-plan percentage calculation.
- [x] Advance today/tomorrow reminders with a dedicated local-midnight refresh alarm.
- [x] Keep midnight rollover independent of notification permission and avoid same-minute task-alarm collisions.
- [ ] Verify exact/inexact reminder delivery, denied-permission behavior, midnight rollover, and reboot rescheduling on Samsung and Huawei.
- No tests/build/CI/device validation. Version 0.3.0-dev / build 7 unchanged.

- [x] Remap Qibla compass sensor axes for current device display rotation.
- [ ] Validate heading accuracy, sensor calibration, and landscape behavior on Samsung S25 Ultra and Huawei MatePad.

- [x] Reduce Daily Plan reminder notification-ID collisions by deriving IDs from the full task ID.
- [ ] Verify multiple same-minute task reminders display independently.

- [x] Make Daily Plan → exact dhikr navigation state-driven rather than relying on a fixed delay and stale list snapshot.
- [x] Route directly to the individual dhikr level and temporarily reveal only the selected completed item without altering progress/history.
- [ ] Verify exact navigation from today/tomorrow plan for subgroup and non-subgroup items, including completed and hidden states.

- [x] Make the Home Studio preview reflect the selected card's individual overrides and contrast.
- [ ] Validate preview-vs-dashboard parity for every card override on phone/tablet and both themes.

- [x] Align Home Studio preview typography and background with the selected inheritance mode.

- [x] Preserve navigation origin when opening Daily Plan from Home versus the Adhkar drawer; Back returns to the correct parent.
- [ ] Verify Home/notification/drawer entry and exit paths on phone and tablet.


## Prayer accountability integration — 2026-12-06
- [x] Add isolated domain records for the five Fard prayers, self-reported outcome, missed reason, make-up state, rawatib, Shaf/Witr, and Qiyam.
- [x] Persist daily accountability snapshots separately from existing Azkar preferences and counters.
- [x] Add collapsible accountability UI to the existing Prayer Dashboard.
- [x] Add configurable post-prayer follow-up with a 30-minute default, per-prayer opt-out/override, and integration with the existing rolling prayer scheduler.
- [x] Add day/week/month/year summary calculations and domain tests (tests authored; execution pending).
- [x] Add one-tap notification actions for congregation / on-time / not-yet; missed remains a deliberate panel selection.
- [x] Route notification body taps to the Prayer Dashboard with the accountability panel expanded.
- [ ] Add multi-day persistence tests, alarm/notification behavior tests, and date/timezone boundary tests.
- [ ] Review religious wording and rawatib presentation with qualified references; support school-specific differences without presenting tracking choices as legal rulings.
- [ ] Validate on Android phone and Huawei tablet after the user authorizes a build; current source batch is not built or device-tested.

- [x] Add a Prayer Accountability element and template to the existing per-instance Glance Widget Studio; refresh widgets after notification actions (source implemented; device validation pending).

- [ ] Add offline Adhan audio playback, per-prayer sound selection, volume/quiet behavior, and audio-focus handling; this batch adds follow-up reminders, not Adhan audio playback.
- [ ] Add optional location acquisition with explicit Android permission and a no-Google implementation; current city/coordinate selection remains the safe manual baseline.
- [ ] Add direct navigation from the accountability panel to after-prayer adhkar and connect the prayer record with the daily plan without duplicating dhikr counters.


## Offline Adhan audio — source implementation 2026-12-06
- [x] Add per-prayer local audio file selection with persisted document URI permission.
- [x] Add independent Adhan enablement and per-prayer selection, playback gain, test-play, and stop action.
- [x] Add Android mediaPlayback foreground service with audio-focus handling and integrate with the existing prayer alarm receiver.
- [x] Ensure Adhan-only selection schedules independently of prayer notification/smart-silent checkboxes.
- [x] Add model tests for safe defaults, prayer mapping, volume bounds, and invalid local URI values (authored; execution pending).
- [ ] Run current-HEAD JVM, instrumentation, lint, and Debug build; inspect APK metadata/signature and uploaded ZIP/checksums.
- [ ] Test file permission persistence, audio focus, stop/completion, exact/inexact alarms, Doze, reboot, and time/timezone changes.
- [ ] Verify on Samsung S25 Ultra and Huawei MatePad; HarmonyOS-native playback remains a separate implementation.
- Specification: `docs/ADHAN_AUDIO_SPEC.md`.


## Final evaluation gate — candidate build 10 (2026-12-06)
- [x] Fix failing Cairo daylight-saving regression assertion without weakening the timezone-offset checks.
- [x] Replace three Compose image-loading `produceState` usages that did not emit values with state + `LaunchedEffect` loading.
- [x] Fix daily-plan padding overloads, prayer-screen scroll import, and prayer-accountability JSON encoder chaining.
- [ ] Current-HEAD JVM tests and Android lint pass.
- [ ] Debug APK builds and version metadata is verified; ZIP and SHA-256 manifest uploaded.
- [ ] Review all major app flows and complete physical-device checks on Samsung and Huawei.
- [ ] Import and validate the user's approved Adhkar package before content freeze.


## Build 10 evaluation status — 2026-12-06
- [x] Offline Adhan audio source implementation and preference tests.
- [x] Correct the Cairo DST regression test and Compose image-loading lint errors.
- [x] Fix daily-plan padding, prayer scroll import, and accountability JSON encoder compilation defects.
- [x] Build 10 Debug APK and versioned evaluation ZIP; 151 JVM tests passed; lint 0 errors; metadata/signature/checksums verified.
- [ ] Manual emulator-backed instrumentation execution.
- [ ] Samsung/Huawei physical install, update-signature continuity, alarm delivery, and Adhan playback acceptance.
- [ ] HarmonyOS-native Adhan service and audio selection.
- [ ] Finalize approved Adhkar content package after user supplies/approves it.


## Centralized specialist-agent execution — 2026-12-06
- [x] Inspect repository access, current branch, source tree, project metadata, workflow, latest CI run, importer implementations, prayer/Adhan source, and test coverage.
- [x] Add the centralized task board: `AGENT_TASKS.md`.
- [x] Add the detailed execution plan: `docs/AGENT_EXECUTION_PLAN_2026-12-06.md`.
- [x] Reconcile the top-level project state and handover to version 0.3.0-dev / build 10.
- [ ] Reproduce and repair the reported adhkar file-import failure; add picker-to-stage instrumentation coverage.
- [ ] Complete prayer/Adhan alarm, playback, and multi-city accuracy validation.
- [ ] Complete core adhkar, Daily Plan, Home Studio, Settings Studio, widget, Quran, accessibility, and data-safety acceptance.
- [ ] Produce a separate native HarmonyOS/ArkTS implementation plan and then source when Android contracts stabilize.
- [ ] Run the next Debug-only evaluation build only after explicit user authorization.

**Baseline evidence:** Android Build #1325 succeeded on source commit `24fcb2c`: 151 JVM tests passed, instrumentation sources compiled, emulator execution skipped, lint 0 errors / 33 warnings, Debug APK/ZIP and checksums uploaded. The eight commits after that source SHA through the audited HEAD changed documentation only. Physical-device acceptance remains pending.

**Current active task:** P0 — reproduce and repair the user's reported adhkar file-import failure. Do not guess the root cause before reproducing the complete Android document-picker → URI read → format detection → parse → DRAFT staging path.


## تحديث تنسيق الفريق وموسوعة الأذكار — 2026-12-06
- أضيفت مسارات مستقلة لمراجعة موسوعة الأذكار ومصادرها، Settings Studio، سلامة المصحف، والتصميم العام متعدد الشاشات. التفاصيل في `AGENT_TASKS.md` وخطة التنفيذ.
- خط سير الموسوعة أصبح: مراجعة كل ورقة وسجل ← توثيق المصدر والحالة ← تسوية الاختلافات دون حذف أو تخمين ← تصدير JSON موثق ← استيراد DRAFT ← مراجعة واعتماد ← دمج المحتوى المعتمد بالتطبيق.
- الحالة الفعلية الآن: لم يتم تعديل ملف Excel ولم يتم تصدير أو دمج محتواه بعد. إصلاح استيراد الملفات P0 ما زال مفتوحًا. لا تُعتبر أي مادة معتمدة قبل المراجعة البشرية.
- لا يوجد بناء جديد؛ آخر تحقق تطبيق موثق هو build 10 / Actions #1325 على SHA `24fcb2c`، أما Actions #1340–#1345 فكانت skipped لكونها دفعات توثيق فقط.


## تحديث التنفيذ — 2026-12-06 17:55 UTC
- **إصلاح الاستيراد:** تم تحديد سبب عدم توافق ملف Excel: المستورد القديم يقرأ الورقة الأولى فقط، بينما الورقة الأولى فهرس؛ كما أن أوراق الأقسام تستخدم عمود «الذكر» وحده. تم تعديل المستورد على main لقراءة أوراق الأقسام التسع وتجاوز الشيت المجمع لتفادي التكرار.
- أُضيف اختبار رجوع متعدد الأوراق، مع الحفاظ على النص العربي حرفيًا ومصدره وفائدته وحالة التوثيق وملاحظة التوثيق وموضعه. التكرارات غير الرقمية تبقى بحاجة لمراجعة بدل تخمينها.
- تم نقل دعم CSV groupName وتوحيد حد JSON إلى 10 MiB.
- **الحالة:** التغييرات المصدرية والاختبارات أُضيفت، لكن لم تُشغّل بعد. بوابة التحقق هي Issue #4؛ لا تعتبر الاستيراد مكتملًا حتى نجاح الاختبارات وتجربة Android SAF على الجهاز.
- **المصحف:** توجد بنية استيراد حزمة أوفلاين تتحقق من المصدر والترخيص والـchecksums وعدد الآيات والسور والصفحات؛ تثبيت الحزمة الفعلية واختبار الجهاز ما زالا مطلوبين. التفسير والتلاوة غير مثبتين.
- **الإعدادات والواجهة:** الإعدادات الحالية تضم عام/الصلاة/المجموعات/كل ذكر، واستوديو مظهر قابلًا للطي؛ المراجعة الشاملة لكل عنصر وسلوك RTL والتخصيص ما زالت مفتوحة.
- المتابعة التفصيلية: Issues #4–#7. لم يتم تشغيل بناء APK جديد.


## Live coordination snapshot — 2026-12-06 19:45 UTC

**Version/build:** `0.3.0-dev` / `10` (unchanged). **Branch:** `main`. Latest coordinated HEAD recorded by `AGENT_TASKS.md`: `65dedaa41e82367eafb9fc31d8a20040bd4c41ff`. Last verified application source remains `24fcb2c7bf67748a2b81ea38a70761750b65c8c5` / Actions #1325; do not confuse later documentation commits with a new build.

### Checklist progress snapshot
The 13-stage checklist above contains 102 primary items: 47 marked source-implemented and 55 still open (**46% source-checklist completion**). This is not a tested-feature or release-readiness percentage; many checked items still need current-HEAD CI and device acceptance.

| Stage | Source checklist | Main remaining gate |
|---|---:|---|
| Foundation/content lifecycle | 67% | Editorial verification, diff/audit trail |
| Brand identity | 43% | Full-screen Light/Dark, Arabic type and final approval |
| Screens/interaction | 50% | Phone/tablet RTL acceptance and final mockups |
| Architecture/settings/accessibility | 33% | Settings audit, persistence/migration, accessibility |
| Adhkar/counters/content exchange | 67% | SAF import tests, group/item management, search |
| Analytics/Daily Plan | 43% | Templates, charts, history and recovery |
| Widgets/Widget Studio | 64% | Device discovery, resize, templates and actions |
| Prayer/spiritual utilities | 63% | Official timetable comparison, alarm/Adhan device tests |
| Quran/recitation | 29% | Licensed corpus/assets, reader completion, tafsir/audio |
| Backup/sync/security | 0% | Encryption, recovery, WebDAV/Nextcloud and threat model |
| Professional differentiation | 29% | Intelligence, recovery, presets, compatibility engine |
| Quality/compatibility/security | 38% | Current CI, instrumentation, physical devices, security |
| Build/release/delivery | 29% | Current evaluation build, install/update, final acceptance |

### Dropbox Mushaf reference decision
- Full source and integration prompt fetched from `/AZKAR/Elmoshaf/`; review remains attached to Issue #5.
- Adapt, do not paste: paper themes, word-meaning/action-sheet UX, durable reflections, fixed/variable wird, Daily Plan and Glance linkage, package integrity metadata.
- Before integration, fix and test wrap-around semantics and true page/juz/hizb-to-ayah deep links; persist reflections using the app's existing data layer; use Arabic-safe share rendering and source/license provenance.
- Do not surface unverified virtues, fabricated reminders, tafsir, asbab, or difficult-word meanings. These remain unavailable until an identified source/edition and editorial approval exist.
- No duplicate Quran issue, settings store, reader screen, or package installer is to be created.

### Prioritized remaining execution and planning range
1. **P0 stabilization (2–4 working days):** reproduce Android SAF import failures, test JSON/CSV/multi-sheet XLSX and DRAFT safety; verify prayer/Adhan alarm/audio path and Egyptian timetable fixtures.
2. **Core experience (4–7 working days):** adhkar tree/group/item management, Daily Plan navigation/reminders/history, Settings Studio behavior, and phone/tablet RTL/accessibility corrections.
3. **Quran integration slice (5–8 working days after source mapping):** safe wird engine and tests, durable reflections, ayah actions, correct deep links, source-aware package/download UI, and existing Daily Plan/Glance integration. Licensed Quran/tafsir/audio data availability may extend this materially.
4. **Widgets, security and quality (5–10 working days):** physical launcher behavior, backup/recovery design, notes/privacy, current CI/instrumentation, performance/accessibility and regression closure.
5. **Evaluation candidate:** target 2–4 weeks for a Debug-only candidate after P0 and core acceptance; target 5–8 weeks for a broader Android v1 candidate. These are planning estimates, not guarantees, and depend on user/device testing and licensed content availability.
6. **Native HarmonyOS:** separate ArkTS/ArkUI architecture and implementation, estimated 4–8+ additional weeks for an initial parity track after Android contracts stabilize; device/API constraints may extend this.

**Next active work:** P0 import reproduction and prayer/Adhan validation, while the Quran specialist prepares a file-by-file integration map for Issue #5. Keep build 10 unchanged until the user explicitly asks for a new evaluation build.


## Execution checkpoint — 2026-12-06 19:55 UTC

**Source checkpoint:** `46b390f46f50ddc4b77a09ce679890ea91811a89` (before this documentation sync). **Version/build:** `0.3.0-dev / 10`, unchanged.

### Completed in source (not yet validated)
- [x] Add content-based file-type detection for generic Android SAF MIME/name providers (XLSX ZIP signature, JSON and CSV text detection).
- [x] Move selected-file read, parsing, decode and DRAFT staging off the Compose main thread.
- [x] Preserve 10 MiB bound and approved-content isolation.
- [x] Add unit tests for content type detection and generic provider metadata.
- [x] Add a persistent local Quran ayah-reflection model/repository and reader write/edit/delete action.
- [x] Add sequential wird slice engine with wrap-around and exact Surah/Ayah lookup; missing location is an explicit error.
- [x] Add model, repository instrumentation and wird-engine tests.

### Validation gates still open
- [ ] Run current-HEAD Gradle unit suite and Android lint; no CI run is present for the source checkpoint.
- [ ] Run Android instrumentation for reflection persistence.
- [ ] Test SAF file import on real Samsung and Huawei providers using JSON, CSV and the supplied multi-sheet XLSX; capture exact failure if any.
- [ ] Connect Quran wird engine to Daily Plan task model, task navigation and Glance widget using the installed verified Quran index.
- [ ] Add real-corpus range tests, including page/juz/hizb boundaries and end-of-Mushaf wrap.
- [ ] Move reflections to encrypted storage before cloud backup/sync; current local SharedPreferences implementation is not encrypted.
- [ ] Validate Arabic share-card typography/shaping and source/license attribution.
- [ ] Verify prayer/Adhan timetable and runtime on target devices; source tests/docs alone do not constitute device acceptance.

**Next execution order:** current-HEAD static/Gradle validation → SAF device reproduction → prayer/Adhan device checks → Daily Plan/Glance Quran bridge → Arabic share-card QA. Build 10 remains the baseline; no APK build is dispatched without explicit user request.


### Follow-up source delta — 2026-12-06 20:00 UTC
- [x] Tighten Quran corpus index checks and test rejection of gaps/duplicates.
- [x] Keep import format sniffing aligned with the actual comma-delimited CSV parser; unsupported semicolon text is no longer guessed as CSV.
- [ ] Run tests and lint on current source checkpoint `073e983b280bc962728f4ae927b16c8d60c45700`; no green run exists for this source batch. Previous push workflow was skipped.


## Executive parallel-execution directive — 2026-12-06 19:55 UTC
The user has authorized the project manager to close work only after its acceptance criteria are met and to coordinate the remaining workstreams in parallel. Parallel work must not bypass dependencies or validation.
- P0: importer end-to-end validation; Prayer/Adhan calculation and device-runtime validation; encyclopedia editorial review and source-attributed export.
- P1: Quran/Mushaf integrity and Daily Plan/Glance integration; Settings Studio behavior/persistence/RTL; cross-app visual and responsive audit; architecture and data safety.
- P2: accessibility, performance, security, compatibility, and the separate HarmonyOS Native plan.
- A source-complete item with tests not run or device acceptance pending is not closed.
- Preserve 0.3.0-dev / build 10. Do not dispatch an APK build without explicit user request.

## Project governance — 2026-12-06
- [x] Adopt user-led Super Master Advisor: analysis, specialist-perspective review, prioritization, recommendations, risks, and rollback proposals.
- [x] Preserve the user's final authority over every material product and technical decision.
- [ ] Use explicit approval gates before implementing source/product changes, dispatching builds, publishing artifacts, migrating data, approving religious content, or changing identity/signing/version.
- [x] Prohibit app/repository deletion or disablement and deletion/silent overwrite of user-owned data.
- Operating contract: `docs/SUPER_MASTER_ADVISOR.md`. This governance documentation does not change app source or validate a build.



## 2026-12-07 — Content integration checkpoint

- [x] Add latest encyclopedia source as app DRAFT v3, preserving original 253 entries exactly and appending only the supplied Salat al-Madad with IJTIHAD classification (254 total). Salat al-Inam remains pending exact wording/source.
- [x] Importer preserves IJTIHAD status and the الصلاة على النبي subgroup.
- [x] Add instrumentation assertions for source count and classification (source updated; execution pending).
- [x] Limit normal Debug workflow to 20 minutes and remove emulator boot from the standard build path.
- [ ] Collate and review a complete source for الصلاة المشيشية.
- [ ] Establish complete reliable texts for أحزاب النصر والبحر والإخفاء وفتح الأقفال.
- [x] Implement separate centered basmala rendering in adhkar cards.
- [ ] Visually verify basmala typography and spacing on MatePad/Samsung.


## 2026-12-07 — Content import and editorial display follow-up
- Source now supports consolidated V10 membership matrices as the authority for canonical-to-section placements; per-section worksheets provide subgroup/order/count details.
- The V10 workbook is not yet approved or bundled as active content. The next verification gate is importing the original XLSX on a device, reconciling its index counts, and reviewing the resulting DRAFT.


## V10 technical proposal captured separately
- [ ] Add structured material type (Quran / Hadith / Wird), timing, search tags, source-link metadata (including Durrar al-Sunniyyah where appropriate), and audio-reading metadata to content records and filters. This comes from the workbook's `مقترح - خصائص التطبيق` sheet and is intentionally not imported as a countable dhikr.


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


## Phase 6 — Quran/Mushaf and daily wird integration (2026-12-07)

- [x] Archive the Dropbox Mushaf prompt and consolidated Kotlin reference in `docs/quran/`.
- [x] Add persisted Mushaf paper themes and reader display preferences.
- [x] Add checksummed, source/license-attributed tajweed-range import support (data package itself still pending).
- [x] Add variable daily Quran wird generation across pages/hizb/juz/surahs and fixed weekday surah rules.
- [x] Connect generated Quran tasks to today/tomorrow plans, existing reminders, page progress, and once-only cursor advancement.
- [x] Merge the 235-placement Dropbox adhkar JSON with V10 as a single review DRAFT while retaining placements and source provenance.
- [ ] Acquire and verify complete licensed Quran text ZIP, official Madinah page/font assets, tajweed data, word glossary, tafsir editions, translation, and recitation audio.
- [ ] Integrate Quran widget content with Glance/Widget Studio.
- [ ] Complete tablet and phone visual/interaction acceptance for the Mushaf.
- [ ] Verify Actions run #47806199349 before accepting this batch as build-validated.


## Prayer experience redesign — 2026-12-08

- [ ] P0 compact Qibla compass: constrain the full-width parent surface and child column; responsive centered dial; phone/tablet/landscape/RTL evidence.
- [ ] Dashboard context: previous prayer, next prayer, live countdown, five Fard timetable, configured iqama countdown.
- [ ] Location wizard: opt-in Android platform location without Google SDK, global online city search, manual coordinates/timezone, saved locations and offline fallback.
- [ ] Adhan experience: 4–5 licensed featured recordings (maximum 10), permitted online preview, verified downloads and offline playback.
- [ ] Prayer automation: per-prayer reminders/audio, iqama delay/fixed-time modes, Friday profile, smart quiet profiles and reliable restoration.
- [ ] Daily Plan bridge: Tomorrow's five congregation-targeted Fard tasks, separate first-jama'ah target, twelve rawatib, Qiyam, Shaf/Witr, stable IDs and date-scoped completion.
- [ ] Verify calculation accuracy against Egyptian Survey Authority references across cities/seasons; keep estimates labelled and fail safely in unsupported high-latitude cases.
- [ ] Current-HEAD CI plus physical Huawei/Samsung acceptance before closing Issues #10/#27.

Master requirements: [docs/PRAYER_EXPERIENCE_MASTER_SPEC.md](docs/PRAYER_EXPERIENCE_MASTER_SPEC.md) · [Issue #27](https://github.com/Mohammedazizhedia/Azkar/issues/27) · [P0 validation Issue #10](https://github.com/Mohammedazizhedia/Azkar/issues/10).

**Scope lock:** Widget Studio implementation is deferred to the final cross-domain integration phase. No APK build/dispatch without explicit user authorization. Version/build remain 0.3.0-dev / 10.


## Prayer & Adhan master execution roadmap — 2026-12-08

Authoritative prompt: [docs/PRAYER_MASTER_EXECUTION_PROMPT.md](docs/PRAYER_MASTER_EXECUTION_PROMPT.md). Supporting spec: [docs/PRAYER_EXPERIENCE_MASTER_SPEC.md](docs/PRAYER_EXPERIENCE_MASTER_SPEC.md).

- [ ] Phase 0 — audit navigation, calculator, scheduler, persistence, permissions, test coverage and audio licensing; reproduce Qibla layout.
- [ ] Phase 1 — P0 compact Qibla parent/child constraints; dashboard previous/next prayer and countdown; responsive RTL phone/tablet.
- [ ] Phase 2 — global city search, opt-in Android platform location, manual/saved locations, offline calculation and Egypt multi-city/season accuracy fixtures.
- [ ] Phase 3 — per-prayer Adhan/notifications, 4–5 licensed featured audio files (maximum 10), download/verification/offline playback, iqama, Friday and safe quiet mode.
- [ ] Phase 4 — Daily Plan prayer bundles: five Fard, congregation and first-jama'ah targets, three core outcomes + neutral states, twelve rawatib, Adhan response, dua after Adhan, post-prayer adhkar, Qiyam, Shaf/Witr.
- [ ] Phase 5 — analytics, unit/instrumentation/UI tests, accessibility, Huawei/Samsung device acceptance and documentation.
- [ ] Final cross-domain phase — integrate Widget Studio only after Dhikr, Prayer and Mushaf contracts stabilize.

Issues: [#27 Prayer UX](https://github.com/Mohammedazizhedia/Azkar/issues/27), [#10 Prayer runtime validation](https://github.com/Mohammedazizhedia/Azkar/issues/10), [#24 Dhikr plan navigation/session](https://github.com/Mohammedazizhedia/Azkar/issues/24).

**Scope lock:** no widget implementation now; no APK build/dispatch without explicit authorization; version/build remain 0.3.0-dev / 10.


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


- [x] Add foreground retry for expired prayer quiet-mode restoration after DND policy access returns; preserve manual DND changes.
- [ ] Validate DND permission revocation/regrant and manual-filter changes on supported Android devices.

- [x] Add selectable IANA time-zone IDs to prayer setup while preserving manual entry and explicit city-zone verification.
- [ ] Verify zone selection, daylight-saving transitions, and prayer alarms across travel/time-zone changes on devices.

- [x] Keep active quiet-mode restoration alarm independent of prayer schedule availability and reconcile expired state during boot/time-change events.
- [ ] Validate reboot during active/expired quiet intervals, missing prayer settings, and revoked/regranted DND access on Android devices.


## Mushaf Download Center — implementation and release gates

- [x] Signed catalog loader and strict metadata parser.
- [x] WorkManager download lifecycle, progress, cancel/resume behavior, storage guard, Wi-Fi-only default, size/hash/package-ID validation.
- [x] Installed primary package details, removal confirmation, and existing ZIP import entry point.
- [ ] Publish a durable HTTPS catalog and package endpoint signed by the pinned Ed25519 publisher key.
- [ ] Verify and publish licensed Madinah page images, tafsir, translations, tajweed data, and recitation packages with separate storage/readers.
- [ ] Run combined prayer/Mushaf CI verification, then manually build the release-signed same-version test APK only after download-center acceptance gates pass.
- [ ] Test update installation over the currently installed app and verify existing data survives.


## Download Center — source and publishing gates

- [x] Signed catalog parser and WorkManager download lifecycle for the primary text package.
- [x] Tanzil-only source/license/riwaya allowlist and package-manifest provenance checks.
- [x] Verify KFGQPC official vector source permission for software use.
- [ ] Build and validate the 604-page KFGQPC image package and integrate it into the reader.
- [ ] Implement Quran Foundation Content Sync through a backend relay with seven-day refresh and private audio storage.
- [ ] Add licensed QuranEnc translation editions with full attribution/transcript/version requirements.
- [ ] Verify a tafsir edition's redistribution rights; do not enable unlicensed content.
- [ ] Publish a durable signed catalog and package hosting; then request approval for a same-version release-signed test APK.


## 2026-12-08 — Integration milestone

- [x] Consolidate prayer and Mushaf workstreams in PR #30 and merge to main (commit 245a46be2cf02c3f65757f02bd633170554bc382).
- [x] Verify combined tree in CI #1853 without producing an APK.
- [x] Preserve version 0.3.0-dev / build 10 / applicationId ai.bfb.azkar.
- [ ] Publish signed catalog and durable package hosting with the matching Ed25519 publisher key.
- [ ] Complete KFGQPC 604-page image pipeline and reader integration.
- [ ] Configure Quran Foundation Content Sync backend and verify exact translation/tafsir/audio rights.
- [ ] After the above, present a final change report and request approval before creating the same-version release-signed test APK.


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


## 2026-12-08 — Adhkar Experience Redesign
- Approved workstream and phase plan: docs/ADHKAR_EXPERIENCE_REDESIGN_ROADMAP.md.
- P0 audit completed at source-inspection level: global drawer scope, transient completion undo, separate trash store, existing category/dhikr ordering repository, source repetition mapping and Quran-aware renderer identified.
- P1 first coding slice authored: visibility history domain model, SharedPreferences repository and unit tests. UI wiring and test execution remain open.
- Continue on feature/adhkar-experience-redesign-2026-12-08; do not merge or build an APK until exact-head validation.

- P1 implementation slice is now wired to the Adhkar UI: persistent HIDE/SHOW_ALL events, Show All per current collection, sequential Undo, and history dialog. Full validation remains open.
- P2 first safety slice: drawer gesture and visible trigger are route-gated to Adhkar only. Full hierarchy, visual redesign, responsive width and drag reorder remain open.

- P2 partial: Adhkar-only route gating, 340dp drawer width cap, expandable subgroup accordions and nested dhikr entries are implemented. Drag-and-drop ordering, category-level accordion polish, semantic icon set and visual card redesign remain open.

- P2 partial expanded: drawer is Adhkar-only, route-gated, compact, hierarchical (category → subgroup → dhikr), uses semantic icons and has drag handles for category/dhikr ordering. Visual acceptance and actual drag gesture QA remain open.

- P3 partial: shared top bar, count subtitle readability and four-action menu trigger refined. Device review and full screen-by-screen bar audit remain open.
- P4 partial: app-level clock format and 0–100% opacity controls are implemented; visual gradient color pickers replace primary HEX entry. Settings migration, test execution and visual QA remain open.


## Adhkar UX scope expansion — 2026-12-08
- Approved bubble: iridescent multi-colour translucent bubble; tap expands; long-press glass-pop hides; drag moves; edge flick docks; settings for opacity 0–100%, size, colours, motion, schedule, morning/evening/prayer triggers, haptics and sound; lock-screen attempt only where OS permits.
- Approved curtain: swipe from both edges; configurable List/compact/grid presentation, independent hamburger visibility and curtain master toggle, icons/labels/density/width/motion settings, nested dropdowns and persisted reorder.
- Approved editing: drag/drop adhkar within group and groups/categories within parent; rename editable group/category labels through user-owned aliases where canonical taxonomy is immutable.
- Approved hidden behavior: preserve short Undo; long-press Undo restores all hidden; separate restore-on-exit-incomplete and restore-on-leave-return settings; log automatic restoration without changing counters or Trash.
- Feature branch: feature/adhkar-experience-redesign-2026-12-08. Prompt/spec/roadmap updated. Domain interaction contract and unit-test source added in commits a049d12e69f1f2f177806a78a94310c136813e6f and de8d5e00d357c294864c538be4b99d58d117789a.
- These new model/test files are an initial coding foundation only. They are not yet integrated into UI or persisted settings, and tests/build/CI/APK/device behavior are unverified.
- Keep version 0.3.0-dev / build 10 / application ID ai.bfb.azkar; no merge to main and no Release APK.


### Implementation increment — 2026-12-08 (not yet validated)
- Added typed bubble/curtain/restoration preference contracts and a SharedPreferences repository using a new isolated preference file; defaults keep external overlay and scheduled triggers opt-in.
- Added JVM test source for bubble reducer/policy contracts and Android instrumentation test source for preference round-trip, defaults and malformed-data preservation.
- Added long-press handling to the existing visibility Undo control: ordinary tap still calls the existing one-step Undo; long press records a global SHOW_ALL event and restores known hidden/dismissed adhkar without touching counters or Trash.
- Corrected bubble reducer so a hidden bubble can be restored explicitly while ordinary tap does not revive a dismissed bubble.
- No test, Compose compile, lint, CI, APK or device run has been executed for these latest commits. Bubble/curtain preferences are not yet wired into Settings UI; both-edge curtain gestures and visual bubble remain open.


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


## 2026-12-09 — External Android Dhikr Bubble workstream (PR #50)

**Status: implementation submitted; exact-head CI and device acceptance pending.**

- Tracker: [Issue #48](https://github.com/Mohammedazizhedia/Azkar/issues/48) · [PR #50](https://github.com/Mohammedazizhedia/Azkar/pull/50) · branch `feature/outside-app-dhikr-bubble-2026-12-09`.
- Scope: real Android overlay service, explicit overlay permission flow, user-started foreground service with persistent controls, app foreground/background lifecycle, tap/long-press/drag interactions and persisted placement. Android only; HarmonyOS native equivalent is a separate future task.
- Latest head: `0612f606b9e657183aa389bcc01119e1486f7bc2`. Exact-head CI #1994 is currently in progress; #1992 passed only on an older head. No APK or device validation.
- Dependency/coordination: curtain entry-point fix [PR #47](https://github.com/Mohammedazizhedia/Azkar/pull/47) is independent but overlaps `MainActivity.kt`. Preserve both changes during a reviewed integration; do not merge either blindly. PR #31 remains untouched.
- Protected shared files while this workstream is active: `MainActivity.kt`, `AndroidManifest.xml`, `AdhkarExperienceSettingsSection.kt`, `OutsideAppDhikrBubbleService.kt`, `OutsideAppBubbleActivationPolicy.kt`.
- Exit criteria: exact-head CI green; source/diff review; Huawei MatePad 2023 and Android phone tests for permission grant/revocation, foreground/background behavior, notification controls, tap/long-press/drag, teardown and OEM restrictions; review `specialUse` policy before release. No lock-screen or boot-auto-start guarantee.
- No merge/build/download is authorized by this roadmap entry. Keep Debug-only and preserve version/build/package identity.


## 2026-12-09 — Bubble + curtain integration checkpoint

- [x] Create a clean integration branch from the latest main without modifying source PR branches.
- [x] Port the outside-app bubble implementation and combine both curtain hamburger guards in `MainActivity.kt`.
- [ ] Confirm integration-branch CI (Kotlin, tests, lint, Quran package checks; no APK).
- [ ] Perform physical QA on Huawei MatePad 2023 and a current Android phone: overlay grant/revocation, foreground/background, notification Restore/Stop, tap/drag/long-press, and curtain edge gestures/disabled-state behavior.
- [ ] Coordinator approval required before merge. Keep all related PRs Draft until accepted.

## 2026-12-09 — Bubble/curtain static review follow-up

- [x] Review Android overlay service lifecycle, permission re-checks, notification actions, and curtain entry points.
- [x] Start external-bubble duration only while the app is backgrounded; cancel the timer when returning to Azkar.
- [x] Make notification Stop persistently disable outside-app display.
- [x] Wire external-bubble motion and haptic preferences into the overlay renderer.
- [x] Hide settings controls whose runtime behavior is not implemented (scheduled triggers/quiet hours, lock-screen request, reduced-motion); preserve stored fields.
- [ ] Run exact-head CI after review fixes (no APK jobs).
- [ ] Physical QA on Huawei MatePad 2023 and a current Android phone remains required before merge.
- [x] Restrict curtain opening to explicitly enabled left/right edge gestures; disable broad drawer swipe recognition.
- [x] Prevent configuration-change/rotation from being treated as app background.
- [x] Make service synchronization re-read durable preferences before start, protecting notification Stop from stale UI snapshots.


## 2026-12-09 — Curtain gesture regression prevention

- [x] Restrict custom curtain pointer handling to enabled physical-edge starts before claiming horizontal gestures.
- [x] Preserve horizontal swipe handling for adhkar cards and other content that starts away from the screen edges.
- [ ] Validate the Compose gesture implementation in exact-head CI.
- [ ] Verify edge gestures versus card swipe/dismiss on Huawei MatePad 2023 and an Android phone, in RTL and with each edge setting independently enabled/disabled.


## 2026-12-09 — Notification/settings state consistency

- [x] Keep the external-bubble settings switch synchronized with notification Stop even if the settings screen remains composed while the app is backgrounded.
- [x] Unregister preference listeners when the settings section is disposed.
- [ ] Validate notification Stop/return-to-settings state on Android 13+ and Huawei MatePad 2023.


## 2026-12-09 — Bubble service recreation resilience

- [x] Promote a recreated service before processing notification Restore/lifecycle commands.
- [x] Do not assume a newly created service has an active Azkar Activity; activity start intents provide the foreground state explicitly.
- [ ] Verify Restore after force-stop/process reclamation and notification interaction on supported Android versions and Huawei firmware.


## 2026-12-09 — Quran ayah display formatting (PR #61)

- [x] Preserve V11 source JSON unchanged.
- [x] Remove presentation-only outer braces from rendered Quranic text, including the case where basmala is a separate leading element.
- [x] Add JVM regression coverage for Al-Falaq (V11 ID 77), An-Nas (V11 ID 78), and generic ayah rendering.
- [ ] Confirm exact-head CI for PR #61.
- [ ] Verify card appearance on Huawei MatePad 2023 and an Android phone, including basmala, verse numbers, RTL alignment, and surah/ayah references.
- [ ] Keep PR Draft until CI and visual acceptance are complete. No APK or merge is claimed.


## 2026-12-09 — Quran ayah display parser boundary (PR #61)

- [x] Confirm the live adhkar card renders the shared presentation model output.
- [x] Limit post-basmala brace cleanup to records with an explicit Quranic reference.
- [x] Add regression coverage preserving literal braces when no Quranic reference exists.
- [ ] Run exact-head CI after the latest branch update.
- [ ] Verify visual output on Huawei MatePad 2023 and an Android phone.
- [ ] Keep PR Draft until CI and visual acceptance are complete; no APK or merge is claimed.


## 2026-12-09 — Quran text source and package sizing

- [x] Select Tanzil Uthmani v1.1 as the verbatim Hafs text source; retain attribution, CC BY 3.0 notice, and source link.
- [x] Record the generated CI artifact and download route: run #1911, artifact ID 16217764820, 308,457 bytes (about 301 KiB / 0.29 MiB for the Actions artifact wrapper; not APK size).
- [x] Document the reproducible official XML download settings and the separately pinned Tanzil metadata v1.0 checksum.
- [ ] Independently verify all 604 ayah/page boundaries against an edition-specific official KFGQPC source. Current comparison reports 56/6,236 ayah-to-page differences and 25/604 page-start differences; do not claim exact printed-Mushaf pagination yet.
- [ ] Configure and verify the separate Ed25519 catalog signing secret, publish the signed catalog/package, and verify the stable HTTPS URLs before setting the app default catalog URL.
- [ ] Verify package download/import/offline reading on Android phone and Huawei MatePad. No APK/device acceptance is implied by the CI artifact.
- Detailed report: `docs/quran/TANZIL_HAFS_TEXT_ADOPTION_2026-12-09.md`.

## 2026-12-09 — V11 import safety and Quran-only routing (updated)

**Status: PR #55 implementation updated and synchronized; exact-head CI running.**

- Final baseline is 288 adhkar / 347 placements / 25 sections / 0 unclassified. Supplemental test merge: 289/348. Source IDs 69 and 196 (duplicate Surah Al-Mulk) and technical ID 260 remain in the original JSON but are excluded from adhkar; Al-Mulk is served by the separate Quran/Mushaf source.
- master_items.groups remains authoritative for membership; by_sheet supplies optional subgroup headings only for unique exact matches. IDs 221/224 stay at the section root; no guessed subgroup labels.
- Import preserves proposed-category markers, blank virtues, similar-but-distinct records, and exact repetition wording.
- First source migration is fail-safe/non-destructive: preserve current, staged and approved packages; create a collision-free immutable source revision; only initialize current when no current package exists.
- Al-Mulk fingerprint matching strips legacy braces and canonical Quranic ornaments, preserving duplicate detection when the V11 source uses the unified ﴿ ﴾ format.
- Exit gates: exact-head CI green; inspect unit-test and lint reports; verify Android SAF import and Al-Mulk launch from Mushaf on physical devices; complete separate Quran/hadith/virtue review. Package remains DRAFT; no APK or device acceptance claimed.


## 2026-12-09 — Unified Quran wrappers in V11

- Integrated the PR #64 presentation rule into the active V11 branch. The canonical Quran wrapper is `﴿ ... ﴾`; ordinary adhkar braces remain untouched.
- Normalized 120 standalone Quranic records plus 24 embedded quotations in composite IDs 190, 240, 252, 261, 262 and 263: 144 pairs across 126 source records.
- Verified that all 291 master rows and all non-text fields remain intact. Source blob SHA: `2d83b10d6f82bab92ed3ace96bf4e5f6e5d9a3ce`.
- CI must validate the combined importer, store-migration and presentation changes before merge. Religious text/virtue verification and physical-device SAF/Mushaf acceptance remain separate gates.


## 2026-12-09 — PR #55 final review refinement

- [x] Preserve current/staged/approved user content during first V11 source migration; allocate immutable revisions without deleting user batches.
- [x] Fix ordinary adhkar literal-brace handling so only Quran-referenced legacy `{ }` wrappers are normalized; add regression tests.
- [x] Lock the V11 import baseline at 288/347/25/0 and explicitly supersede provisional historical counts.
- [x] Remove the unused Release APK workflow dispatch option; Debug-only artifact workflow remains.
- [ ] Wait for exact-head CI on PR #55 to pass all JVM, Android instrumentation compilation, Kotlin and lint tasks.
- [ ] Complete physical-device SAF import validation and independent Quran/hadith/virtue review; the V11 package remains DRAFT.
- [ ] Resolve Debug signing certificate continuity before producing an update APK: current secret certificate `57fd77f3...` differs from installed Build 10 certificate `baf36530...`.


## 2026-12-09 — Preserve exact by_sheet projections

- Synchronized all 638 by_sheet item-text projections with the normalized master_items bodies so subgroup mapping remains exact.
- Validation: 638/638 exact matches, 0 unmatched rows, 0 legacy curly wrappers, 313 canonical Quran wrapper pairs in repeated projections.
- Source blob SHA: `2d83b10d6f82bab92ed3ace96bf4e5f6e5d9a3ce`. No memberships, order, titles or non-text source fields changed.


## V11 encyclopedia + Quran routing — PR #55 merged (2026-12-09)

- [x] Merge PR [#55](https://github.com/Mohammedazizhedia/Azkar/pull/55) into `main` at `b78834b51d60119af6f93d7488744f086f8abed9` (user explicitly authorized full PR merge, including bubble/shared-settings/manifest and prayer-related paths).
- [x] V11 importer regression baseline: 288 records, 347 placements, 25 sections, zero unclassified placements.
- [x] Route duplicate Surah Al-Mulk source rows 69/196 to Quran/Mushaf rather than adhkar import; exclude technical properties row 260.
- [x] Normalize Quranic text wrappers to `﴿ ... ﴾` across master source and all 638 sheet item projections; preserve ordinary literal braces in non-Quran adhkar.
- [x] Add non-destructive content migration/revision protections and regression coverage for existing current/staged/approved content.
- [x] Exact PR-head CI run #48278133672 passed main verification; APK job was skipped for PR event.
- [x] Inspect post-merge workflow behavior: runs #48282560854/#48282655055/#48282663951 were skipped by the workflow's `[build]` push gate; this is not a post-merge test pass.
- [ ] Trigger and review a deliberate main-branch verification run (no APK).
- [ ] Physical Huawei/Samsung SAF import and preservation acceptance; confirm user batches survive and the V11 288/347 baseline is available.
- [ ] Resolve Build 10 signing certificate mismatch via verified, user-approved recovery/migration only; no key replacement or guard bypass. No APK is currently claimed.
- [ ] Complete independent religious source review; keep encyclopedia DRAFT until individually verified.
- [ ] Debug APK only after signing compatibility is proven; no Release APK.


## Post-merge CI gating clarification — 2026-12-09

- The Android workflow's `push` verification job is conditional on `[build]` in the commit message; normal documentation pushes are intentionally skipped. The APK job is separately restricted to manual dispatch with its explicit Debug build input enabled.
- PR #55 exact-head verification run #48278133672 passed. Post-merge `main` verification remains open; no APK should be built until Build 10 certificate compatibility is proven.


## Post-merge main verification — 2026-12-09

- [x] Run deliberate main verification: [Actions #2156 / #48283109163](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48283109163) passed.
- [x] Verify Quran catalog builder/Ed25519 tests and Tanzil offline package generation/validation.
- [x] Verify JVM unit tests, Android test-source compilation, Kotlin compilation, and Debug/Release lint.
- [x] Confirm no APK was produced; the manual Debug build job remained skipped.
- [ ] Triage non-blocking compiler warnings: unchecked generic casts in experience preferences; nullable JSONArray access in import test; deprecated Android/Compose APIs.
- [ ] Update GitHub Actions dependencies for Node 24-compatible action versions and setup-java v5.
- [ ] Resolve installed Build 10 signing certificate mismatch before any update-compatible Debug APK.
- [ ] Complete SAF import/preservation and visual/behavioral QA on Huawei MatePad 2023 and Samsung S25 Ultra.
- [ ] Finish independent Quran/hadith/virtue review; keep V11 DRAFT until approved.


## Stable Debug signing key — clean-install baseline approved (2026-12-09)

- [x] User approved a one-time clean install for the next Debug APK instead of updating the currently installed Build 10.
- [x] Keep the existing four GitHub signing secrets unchanged; pin the current certificate SHA-256 `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`.
- [x] Align `docs/INSTALLED_DEBUG_CERT_SHA256` with the canonical pinned certificate so the existing build guard accepts the approved clean-install baseline.
- [ ] Manually run the Android workflow with `build_debug_apk=true`; verify artifact signature, package identity, version metadata and APK checksum before delivery.
- [ ] Preserve this exact signing certificate for every subsequent Debug build; any future key rotation requires explicit user approval and a documented migration plan.
- [ ] Warn before uninstall: app-local data may be erased unless backed up. No Release APK.


## Quran.ws Mushaf integration — first slice (2026-12-09)

- [x] Add Quran.ws Hafs text adapter on a feature branch, with 604-page bounds and sample source tests.
- [x] Add a Compose host for the QVP Android page renderer; caller must supply bytes only after package integrity verification.
- [x] Record Quran.ws/KFGQPC licensing and provenance boundaries.
- [ ] Exact-head CI: dependency resolution, Kotlin compilation, JVM tests and lint.
- [ ] Pin and verify an immutable QVP page-data release and its manifest hashes.
- [ ] Implement a separate signed `madinah_pages` store/installer; never reuse the single-slot `quran_text` installer.
- [ ] Wire the existing reader and Daily Plan navigation to verified installed QVP pages; retain Tanzil as a separately identified text source until comparison/decision is complete.
- [ ] Verify 604-page coverage, atlas/ayah mapping, offline reading, lifecycle and visual parity on Huawei MatePad 2023 and Android phone.
- Details: `docs/quran/QURAN_WS_INTEGRATION.md`. No APK or merge is claimed.


## Quran.ws QVP page store and data integrity gate (2026-12-09)

- [x] Add read-only `QuranWsPageStore` with QVP1 header/page-number checks.
- [x] Add unit tests for page-store bounds, magic/version and filename/header consistency.
- [x] Expand Hafs text tests to cover all 604 pages and the sum of all 114 surah ayah counts.
- [x] Add a CI script for the pinned `data-v0.7.0` release: archive SHA/size, tar safety, VERSION.json hashes, page headers, sidecars and atlas/surah assets.
- [ ] Reopen PR to run exact-head CI on the final AAR download task and QVP package verifier.
- [ ] Implement separate signed `madinah_pages` store/installer and connect it to `QuranWsPageStore`.
- [ ] Wire QVP surface into existing reader with saved page position, word/ayah navigation and Daily Plan deep links.
- [ ] Verify page renderer and offline operation on Huawei MatePad 2023 and Android phone.


## Quran.ws Mushaf foundation — 2026-12-09

- [x] Merge Quran.ws Hafs text/QVP renderer foundation (PR #67; merge commit `3ee1dd2fceeaa6e3980c4687937709ba1ae5e172`). Exact-head CI #48318643211 passed Kotlin/unit tests, Android test-source compilation, lint, and pinned 604-page source archive validation; APK job skipped.
- [ ] Complete secure Madinah pages installer (PR #69, clean six-file delta; exact-head CI pending).
- [ ] Run exact page-sidecar identity reconciliation against all 604 actual upstream sidecars before enabling word taps.
- [ ] Add signed `madinah_pages` catalog publication and a separate TAR.GZ download worker; do not reuse the Tanzil `quran_text` ZIP path.
- [ ] Route installed QVP pages into the existing Quran reader while preserving bookmarks, reading progress and Daily Plan links.
- [ ] Perform offline, RTL, scaling, swipe and word-tap acceptance on Huawei MatePad 2023 and an Android phone.
- No APK was built from PR #67; version/build/package identity and signing key were not changed.


## Quran.ws Madinah installer — merged and CI-verified (2026-12-09)

- [x] Merge secure Quran.ws Madinah TAR.GZ installer (PR #69; squash commit `3f6eed072a3b8d550313da894328013fe778315b`).
- [x] Exact-head CI #48324057139 passed archive validation, unit tests, Debug/Release Kotlin compilation, Android test-source compilation and Debug/Release lint.
- [x] Verify all 604 actual upstream word sidecars against Quran.ws Hafs page allocations; test report confirms `reconcilesAll604RealReleaseWordSidecarsAgainstHafsPageIdentitiesWhenCiArchiveIsAvailable` passed.
- [x] Verify synthetic installer success and rejection of incorrect publisher digest.
- [ ] Publish a signed `madinah_pages` catalog entry using the separate Ed25519 catalog signing key; do not request or reuse Android APK signing secrets.
- [ ] Add a dedicated HTTPS/redirect-restricted TAR.GZ downloader and worker that validates signed catalog package identity/version/size/SHA and invokes the installer. Keep Tanzil `quran_text` ZIP handling unchanged.
- [ ] Connect installed QVP pages to the existing reader, preserving bookmarks, reading position, ayah/word navigation and Daily Plan deep links.
- [ ] Perform offline, RTL, scaling, swipe, word-tap, lifecycle and update acceptance on Huawei MatePad 2023 and an Android phone.
- No APK was built by PR #69 CI. Stable Debug certificate, package ID, version/build and Release configuration were not changed.


## Quran signed catalog publication — 2026-12-10

- [x] Merge dedicated Ed25519 key rotation PR #85: commit `1ce87f93673277fe87e2071290544249231dff1c`.
- [x] Exact-head CI run #2329 passed all verification jobs (Kotlin/tests/lint, catalog signature tests, Quran.ws pinned archive, Tanzil package, stable Debug certificate check); APK job skipped.
- [x] User confirmed adding `AZKAR_QURAN_CATALOG_PRIVATE_KEY_BASE64` to repository Actions secrets.
- [ ] Manually dispatch “Publish signed Quran content catalog (no APK)” on `main` with `publish_catalog=true`. Connector has no workflow-dispatch action; user must start this run in GitHub Actions.
- [ ] Verify `quran-content/catalog.json`, `catalog.json.sig`, and raw URL; currently branch and both files return 404.
- [ ] After publication, verify Download Center signature/catalog listing, then arrange Debug APK and device/offline acceptance. No APK or device test is claimed.



## 2026-12-10 — Quran catalog publication completed

- [x] Merge publisher and reader/catalog integration work (PR #83 and PR #85; see `PROJECT_STATE.md`).
- [x] Configure the dedicated Ed25519 publisher secret without exposing its value in chat.
- [x] Run the manual publisher workflow on `main`: [Actions run #48434660875](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48434660875) — success.
- [x] Verify `quran-content` branch and published catalog, signature, checksum and Tanzil ZIP.
- [ ] Verify Download Center catalog retrieval and Ed25519 signature acceptance in the app.
- [ ] Download/install the Tanzil and Madinah page packages and verify offline reading on Huawei MatePad 2023 and an Android phone.
- [ ] Build a Debug APK only after the app-side checks are ready and the user requests a build; no Release output.

 
## Bubble consolidation follow-up (2026-12-10)
- [x] Create a fresh integration branch from current main.
- [x] Transfer the bubble reading pause/speed control, saved palette/opacity rendering, and outside-app blank-text recovery into the new branch.
- [x] Preserve unrelated current-main commits and Quran catalog public-key update.
- [ ] Review final diff against current main and confirm only intended source/docs paths changed.
- [ ] Run exact-head CI (Kotlin/unit tests, Android test compilation, lint, and applicable quality checks).
- [ ] Produce Debug APK only after CI passes; verify package/version/build and stable Debug signing.
- [ ] Device-test speed 15/45/180 seconds, pause/resume while reading, all palettes, opacity endpoints, and external overlay lifecycle on phone and Huawei MatePad 2023.
- [ ] Merge the consolidated PR to main only after checks and user acceptance.
- [ ] Only after verifying the merge, close superseded PRs #84/#86 and delete their old branches if safe.


## Side curtain integration after PR #87 (2026-12-10)
- [x] Preserve PR #87 bubble rise default (45 seconds) and supported range (15–180 seconds) in the shared domain model, preferences repository, and settings UI.
- [x] Preserve #87 Lavender palette and rise-duration regression tests while retaining #88 curtain defaults (72% width, 18dp icons) and `CurtainOrder.moveBefore`.
- [ ] Confirm synchronized branch diff contains only intended curtain code/docs plus the four shared preference/settings/test files.
- [ ] Run exact-head no-APK CI on the synchronized PR #88 head.
- [ ] Keep PR #88 Draft; do not merge without explicit user authorization and successful CI.
- [ ] Complete drag/drop, RTL, accessibility, persistence and edge-scroll acceptance on Android phone and Huawei MatePad 2023. No APK unless separately authorized.


## Daily Plan / prayer selective integration — current gate (2026-12-10)

- [x] Create a clean integration branch from post-PR #88 main.
- [x] Reconcile latest main documentation changes without overwriting the Daily Plan code port.
- [x] Port grouped Morning/Evening/Sleep routines, shared canonical Dhikr progress, target-change synchronization, copy-to-tomorrow, closure snapshots, session hide/undo, and missed-task ordering.
- [x] Port deferred Daily Plan and prayer follow-up reminders with bounded replay windows and state revalidation.
- [x] Port detailed missed-prayer history and collapsible per-prayer accountability branches.
- [x] Route a Daily Plan prayer task to its matching prayer branch; preserve the existing Quran reader route unchanged.
- [x] Correct the two invalid synthetic-time test fixtures from PR #80.
- [ ] Run exact-head CI on the integration PR; investigate and fix any failures.
- [ ] Review all diffs against current main, including the three intentionally skipped PR #80 curtain-overlap hunks.
- [ ] After CI succeeds, request user review/approval before merge. No APK unless separately authorized; device acceptance remains a later step.


## Daily Plan / prayer selective integration from PR #80 — 2026-12-10

- [x] Create a clean integration branch from the post-PR #88 mainline; preserve the original PR #80 branch untouched.
- [x] Selectively port reminder replay, grouped routines/progress, closure snapshots, session visibility/undo, prayer automation/accountability, and associated tests.
- [x] Route a prayer task to the matching Fajr/Dhuhr/Asr/Maghrib/Isha accountability row.
- [x] Correct the two invalid negative-time test fixtures without weakening production guards.
- [x] Synchronize latest main documentation checkpoint.
- [ ] Run exact-head GitHub Actions CI and inspect every job/log.
- [ ] Resolve all CI/compiler/lint issues; perform final diff review.
- [ ] Merge only after successful checks and explicit user approval.
- [ ] Physical-device acceptance on Huawei MatePad 2023 and Android phone remains separate; no APK build unless explicitly requested (Debug only).

### Latest completed audit batch — 2026-12-11
- [x] Inspect baseline V1 content models, codec, runtime validator, published JSON Schema, JSON/XLSX importers, selected-record exporter, custom-group repository, and personalization repository.
- [x] Record V1 compatibility invariants and user-data ownership boundaries in `docs/rebuild/CONTENT_V1_CONTRACT_AUDIT_2026-12-11.md`.
- [x] Identify the selected-record JSON export vs full-package backup contract gap.
- [ ] Map all importer/exporter call sites and preference-key readers/writers; build migration fixtures and validator parity tests.
- [ ] Complete V2 schema semantic validation before approving implementation.



## Mandatory Architecture & Optimization Gate — 2026-12-11

- [x] Publish `docs/rebuild/ARCHITECTURE_OPTIMIZATION_STANDARD.md` as the mandatory cross-workstream review contract.
- [ ] Establish reproducible baseline measurements on representative phone/tablet hardware before setting numeric performance budgets.
- [ ] Apply the gate to every candidate before migration: architecture ownership, threading/lifecycle, memory/CPU/battery, storage/network, security, accessibility, RTL/LTR, compatibility and functional parity.
- [ ] Add architecture-boundary tests and performance regression checks as the clean skeleton is created.
- [ ] Record before/after evidence for material optimizations; do not mark code changes complete from design review alone.

**Execution rule:** no workstream is exempt. MainActivity decomposition, prayer, Quran, Daily Plan, adhkar/content, widgets, settings, import/export, sync and platform adapters must pass the same applicable gates. No build/APK work until separately authorized; Debug only if later authorized, never Release by default.


## Clean rebuild execution — 2026-12-11

- [x] Create Kotlin/JVM `:core-domain` and migrate the V1 content domain with pure tests (commit `d8a78eced7e73c3f3b952bccebf734ccaf02bdf0`).
- [x] Migrate Daily Plan engine, custom user-group domain, Quran package/Wird models and engines, and platform-neutral app settings contracts with their pure tests (commits recorded in branch history through `1d36c7a75996c7adb7c80882a988b6cb8bfde1b0`).
- [x] Migrate prayer accountability/bundles/dashboard data, prayer-time and Qibla calculators, and Arabic/Hijri dashboard date formatting with corresponding tests (commits `4310b781`, `685b152e`, `ca1e76d7`).
- [ ] Verify exact-head CI for `ca1e76d7700e97007a31618d0b5dda5c0f3d8666`; do not accept cancelled/superseded-head runs as evidence.
- [ ] Inspect and migrate the next pure domain slices only after dependency, Android-boundary, call-site and test review.
- [ ] Complete app integration, behavior parity, security, performance, accessibility, RTL/LTR and phone/tablet acceptance before any merge or archive cleanup.
- Current module count: 15 production Kotlin files + 15 Kotlin test files; this is not a completion percentage. No APK or Release artifact was produced.


## Clean rebuild — additional domain extraction (2026-12-11)

- [x] Extract saved-prayer-location validation into `:core-domain` and add focused boundary tests (commit `821f6c82`).
- [x] Extract widget configuration and user-owned widget-content contracts with existing regression tests (commit `91e37c73`).
- [x] Preserve Android AppWidget providers, rendering, scheduling, persistence adapters and location acquisition in `:androidApp`.
- [x] Record current module inventory: 18 production Kotlin files + 18 Kotlin test files.
- [ ] Verify exact-head CI on the latest branch head; prior cancelled or superseded runs do not count.
- [ ] Continue domain/data separation only after the exact-head compile/test/lint result and dependency review.


## Clean rebuild execution — additional domain slices

- [x] Extract counter/repetition rules and analytics with unit tests.
- [x] Extract Islamic calendar domain engine with tests.
- [x] Extract focus-session state and summary contracts with tests.
- [x] Extract smart suggestion and reversible visibility history policies with tests.
- [x] Extract bubble experience preferences, selection and activation policies with tests.
- [x] Extract content import-format detection, integrity reporting, package diff/merge and strict UTF-8 decoding.
- [x] Keep importer adapters and asset-dependent integration tests in Android layer.
- Current `:core-domain` inventory: 32 production Kotlin files + 32 Kotlin test files.
- [ ] Exact-head CI, Android integration and device acceptance remain pending.


## Prayer dashboard — latest source integration and CI checkpoint (2026-12-11)

- [x] Compare the active rebuild prayer screen with the newest reviewed prayer branch chain (#99/#110/#111/#112).
- [x] Transfer the latest dashboard refresh/countdown implementation, time resolver, expandable header and refresh-policy regression test.
- [x] Preserve the rebuild smart-cast correction across the extracted module boundary.
- [x] Exact-head CI run `48841446040` passed the Kotlin/tests/lint/Quran-source validation job and stable Debug-keystore verification.
- [x] Confirm the Debug APK job was skipped; no APK or Release artifact was produced.
- [ ] Complete phone/tablet runtime verification for countdown, midnight rollover, timezone/location changes, manual/calculated schedules, iqama and notifications.
- [ ] Recheck settings/data parity and all PR changes before any merge; PR #124 remains Draft/open and main remains unchanged.

**Verified branch head:** `9f138d38dd8833725ad833798fcc8557f6f99b03`. CI success does not substitute for device acceptance or full application acceptance.


## Quran ayah contracts — selective domain migration (2026-12-11)
- Moved `QuranAyahReflection.kt` and `QuranWordMeaning.kt` with their existing JVM unit tests into `:core-domain`.
- Both production/test pairs were SHA-identical to immutable `main@189c471dcf6932bc8c57a896dddc6657093b8651` before transfer; package names and APIs remain unchanged.
- Kept `SharedPreferencesQuranAyahReflectionRepository`, Android reader/rendering, and persistence untouched in `:androidApp`.
- No Quran text, translation, license metadata, bookmarks, reflections, settings, or user data were changed.
- Exact-head CI is required before accepting the migration; no APK or Release artifact is produced.

- Next: exact-head CI for this migration, then review the remaining Quran/settings/data contracts and importer/exporter call sites. Device-level prayer acceptance remains a separate gate.


## Quran offline package model and validation tests (2026-12-11)
- Moved `QuranOfflinePackage.kt` and its existing `QuranOfflinePackageTest.kt` into `:core-domain` without content changes; both source files were SHA-identical to immutable `main` before transfer.
- The package contract now sits beside the already-migrated Quran package manifest/ayah models and Quran word-meaning/share contracts. It validates full 114-surah/6,236-ayah distribution, all 604 Madinah pages, 30 Juz, 240 Hizb quarters, exact word offsets, Tajweed ranges and licensed translation coverage.
- Android Quran package installation/storage, readers, renderers and persisted user settings remain in `:androidApp`; no installed Quran data or user state was modified.
- Exact-head CI for this additional migration is pending; no APK or Release artifact is produced.

- After the Quran ayah contracts, migrate the pure offline-package validator and its existing tests. Run exact-head CI before acceptance.


## Azkar count rules and Hijri occasion domain migration (2026-12-11)

| Source group | Origin | Technical/integration review | Disposition | Evidence |
|---|---|---|---|---|
| Ijtihadi count rule engine + 13 unit tests | PR #103 head 810cdc0c17d3d1bbddc9a94e7254c6b64accde97 | Pure Kotlin/JVM; placement override > most-specific matching rule > explicit legacy source-file ijtihadi count > source count; rules match immutable source count; disabled rules ignored; conflicting equal-scope rules rejected. | MIGRATED to core-domain; app persistence/UI remain Android-owned. | Exact-head CI pending. |
| Hijri occasion matcher/resolver + tests | PR #103 head 810cdc0c17d3d1bbddc9a94e7254c6b64accde97 | Pure Kotlin/JVM; explicit structured triggers only; uses existing IslamicCalendarEngine and content trigger contracts; bounded 1..366 day window and -2..+2 offset. | MIGRATED to core-domain; Android occasion screen and preferences remain app-owned. | Exact-head CI pending. |

Current prepared core-domain inventory: 39 production Kotlin files + 38 Kotlin test files. This is a file count, not a feature-completion percentage. No user data, persistence keys, app identity, version, signing configuration, or APK outputs were changed.


## V1 contract repair — exact-head CI passed (2026-12-11)

- [x] Repair the migrated placement occasion-trigger model/codec/validator/schema wiring.
- [x] Restore the pure IslamicCalendarEngine.dayFor API required by the occurrence resolver.
- [x] Exact-head run [48858276681](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48858276681) passed unit tests, Android test compilation, Debug/Release Kotlin compilation, Debug/Release Lint, Quran source validation, and stable Debug signing-key verification.
- [x] Confirm Debug APK job skipped; no APK or Release artifact produced.
- [ ] Run exact-head CI for follow-up commit 9ff34003229dcd597b07ba2aabc271e606d5f9da (V1 codec round-trip test + nullable occasionTriggers schema parity).
- [ ] Continue the independent user-owned hierarchical dhikr-group model and placement-operation hardening; preserve legacy preference keys and user progress.
- [ ] Device acceptance remains pending; no merge or main-branch update.


## Dhikr encyclopedia management — placement-domain staging (2026-12-11)

- [x] Separate source-owned taxonomy model from user-owned collections at the domain boundary.
- [x] Support empty source sections/subgroups and validate parent ownership and sibling order.
- [x] Rebuild placement move/copy with canonical destination titles, duplicate checks, stable move identity, and new copy identity.
- [x] Add tests for ordering, hierarchy, duplicate membership, move/copy semantics, and legacy unsectioned placements.
- [ ] Run exact-head CI on work/dhikr-placement-domain-2026-12-11 before promotion to the rebuild branch.
- [ ] Design and test user-owned hierarchical group model and lossless migration from custom_dhikr_groups_v1 without clearing legacy storage.
- [ ] Integrate management operations with repositories/UI only after domain and persistence tests pass.


## User-owned hierarchical dhikr groups — staging (2026-12-11)

- [x] Keep the legacy CustomDhikrGroup model and V1 repository intact as a read/migration source.
- [x] Add a separate user-owned hierarchy supporting empty root groups and subgroups.
- [x] Add validation and operations for create, rename, sibling reorder, subgroup reparent, membership add/remove/move, and explicit subtree deletion.
- [x] Add strict V2 JSON encode/decode and lossless in-memory migration from legacy V1 records.
- [x] Add SharedPreferences V2 adapter with atomic V2 + flattened V1 compatibility writes and corrupt-V2 fail-safe behavior.
- [x] Add domain and Android storage tests.
- [ ] Exact-head CI for work/dhikr-placement-domain-2026-12-11.
- [ ] Wire repository into dependency injection and management UI only after CI passes; preserve progress keyed by Dhikr/placement IDs.
- [ ] Verify migration against real device preference data using a backup/read-only inspection before any write rollout.


## User-group downgrade conflict protection — 2026-12-11
- [x] Confirm exact-head CI for pre-protection head 43780be1918f71f456c2879fe60dfd70896b35ed passed (run 48862715096); APK job skipped.
- [x] Record SHA-256 of the exact V1 compatibility projection in the same atomic save as V2 and V1.
- [x] Fail closed on V1 mismatch, missing V1, or missing fingerprint; do not choose either version or overwrite stored values automatically.
- [x] Add Android regression tests for changed V1, missing fingerprint, unchanged V1, and corrupt V2.
- [ ] Exact-head CI for this protection commit.
- [ ] Only after green CI: map Compose/navigation/state ownership and integrate hierarchical group management into the existing UI.
- [ ] Keep device migration read-only until a backup-backed reconciliation plan is reviewed.


## Hierarchical user-group command layer — 2026-12-11
- [x] Add platform-neutral controller facade for all group and membership commands.
- [x] Add controller regression tests for successful and rejected commands.
- [ ] Validate this commit in exact-head CI.
- [ ] Migrate both V1 call sites in MainActivity in one coordinated change; no mixed V1/V2 writes.
- [ ] Render root/subgroup hierarchy, collapse/expand, subgroup create/rename/reparent, member add/remove/move, and sibling ordering.


## Immediate next batch — unified hierarchical user-group UI (2026-12-11)
- [x] Exact-head CI for controller commit 41d7f2c6cd7169e114b12af148fb4b9c882cb08f passed (run 48878583446); APK job skipped.
- [x] Audit both MainActivity V1 state owners and direct mutation callsites.
- [ ] Introduce one V2-backed UI state/controller instance for all user-group screens.
- [ ] Convert batch selection to support root and subgroup selection and resolve membership from the tree.
- [ ] Convert Settings management to hierarchical root/subgroup cards with expand/collapse, create, rename, reorder, reparent, member add/remove/move and guarded subtree deletion.
- [ ] Ensure every legacy V1 write path is removed or routed through the V2 controller in the same commit.
- [ ] Add tests for legacy migration fidelity and selection across root/subgroup groups.
- [ ] Only after exact-head CI, prepare backup-backed read-only device migration inspection; no writes until separately approved.


## Hierarchical group selection — next implementation slice
- [x] Define V2 tree-aware selection semantics for root and subgroup selections.
- [x] Cover stable ID de-duplication and empty-group behavior with unit tests.
- [ ] Replace V1 selection resolver and selection state with the V2 tree resolver.
- [ ] Convert settings management and every mutation callsite in the same UI integration batch.


## Hierarchical user-group selection — exact-head verification (2026-12-12)

- [x] V2 root/subgroup selection resolver and four focused tests committed at `cfac882e614f1b144397ea96d50ddb51fdfa1f26`.
- [x] Exact-head CI run [48889416568](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48889416568) passed Kotlin/tests, Android test compilation, Kotlin compilation, Lint, Quran source checks and stable Debug-keystore verification.
- [x] APK job skipped; no APK/Release output.
- [ ] Integrate the resolver into batch selection and migrate Settings management plus every legacy V1 mutation callsite together.
- [ ] Add hierarchy UI and verify accessibility, RTL, phone/tablet layouts and persistence recovery before device rollout.


## Exact-head CI checkpoint and UI integration gate — 2026-12-12
- [x] Exact-head run [48891240600](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48891240600) passed on `f7dd752996d0d55c09bf7f7bf73e435a3112cd85`.
- [x] Kotlin/unit tests, Android test compilation, Kotlin compilation, Lint, Quran source validation, and stable Debug-keystore verification passed.
- [x] APK job skipped; no APK or Release output.
- [x] Reconfirm both V1-backed UI flows and direct mutation callsites in MainActivity.
- [ ] Replace both flows together with one V2 repository/controller state source.
- [ ] Build root/subgroup expand-collapse management, create/rename/reorder/reparent, membership add/remove/move, and explicit subtree deletion.
- [ ] Convert batch selection to `UserDhikrGroupTreeSelection`; root selection includes direct and subgroup members, subgroup selection remains scoped.
- [ ] Test legacy V1 import fidelity, selection semantics, UI state, RTL, responsive layouts, and exact-head CI.
- [ ] Keep device migration read-only and backup-backed; no writes until separately approved.


## Approved single-owner feature architecture (2026-12-12)
- [x] Approve one canonical owner per feature capability.
- [x] Assign Settings → Dhikr Management as the sole owner of user-group mutations.
- [x] Keep selection UI focused on browsing/expand-collapse/selection with a lightweight manager shortcut.
- [x] Keep counter/focus UI focused on counting/progress; management shortcuts route to the canonical destination.
- [ ] Convert both V1-backed MainActivity flows together to one V2 repository/controller state source.
- [ ] Implement the lazy manager, hierarchy-aware selector, and targeted state refresh; remove duplicate editor/order/delete controls from selection.
- [ ] Test no mixed V1/V2 writes, root/subgroup selection, empty groups, stable IDs/progress, RTL, responsive layouts and navigation.
- [ ] Profile recomposition, memory, navigation latency and large-list scrolling before asserting optimization gains.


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

 
## Current execution priorities — 2026-12-12

- [x] V2 user-group management and read-only hierarchy selection integrated together; legacy V1 MainActivity mutation paths removed.
- [x] Exact-head CI and update-compatible Debug APK succeeded on head `1a95973cbccd7d2875b1d3ac6fd06e526f737502`, run [48954485235](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48954485235).
- [x] Confirm signed Quran catalog publication and Download Center → WorkManager wiring.
- [ ] Diagnose Quran download on device with detailed state/error output; test metered/unmetered policy, redirects, resume, checksum, atomic install, and offline reader load.
- [ ] Add automated tests for Quran download HTTP behavior and failure/retry paths; source-package validation is not runtime download acceptance.
- [ ] Redesign prayer dashboard visibly: compact cards, reduced wasted margins, clear next-prayer hierarchy, responsive phone/tablet layout; preserve prayer calculations and automation.
- [ ] Add prayer UI/regression checks for countdown rollover, location/time-zone changes, alarms, RTL, accessibility and screen density.
- [ ] Device acceptance on Huawei MatePad 2023 and an Android phone remains pending; keep device data untouched until backup-backed migration approval.

 
## New high-priority regression — Quran update-in-place — 2026-12-12

- [x] User confirmed both Quran packages download after a clean install.
- [ ] Reproduce the failure specifically when updating over an existing installation while preserving app data.
- [ ] Inspect WorkManager unique work / stale terminal work, persisted download records, package metadata and destination paths, and storage migration.
- [ ] Add regression coverage for upgrade from prior app state, retry/re-enqueue, and already-installed package reconciliation.
- [ ] Never use uninstall/reinstall as a diagnostic workaround; it risks user data.

## Quran update-in-place regression — remediation batch (2026-12-12)

- [x] Distinguish genuinely RUNNING work from persisted ENQUEUED/BLOCKED requests in the Download Center.
- [x] Expose explicit restart for queued/blocked requests; enqueue with REPLACE only after the user selects restart.
- [x] Add unit tests for WorkManager state classification.
- [ ] Exact-head CI: Kotlin compilation, unit tests, lint and Debug APK signing verification.
- [ ] Device test updating over the installed version while preserving data; verify both Quran packages download and open offline.
- [ ] Continue investigating partial-file reconciliation, package install metadata and worker failure diagnostics; this mitigation alone does not prove the root cause.

## Quran recovery and prayer compact UI (2026-12-12)

- [x] Fix helper import reported by Kotlin compilation.
- [x] Keep normal download enqueue idempotent with KEEP; use REPLACE only for explicit restart of queued/blocked work.
- [x] Compact the next-prayer countdown card without changing calculation, schedule, reminder, or location logic.
- [ ] Verify latest branch head with Kotlin compilation, unit tests and lint.
- [ ] Run update-over-existing device test with preserved app data and verify both Quran packages offline.
- [ ] Continue prayer dashboard redesign beyond the countdown card; device screenshots and responsive phone/tablet review still required.


## Prayer timetable consistency — follow-up batch (2026-12-12)

- [x] Verify the previous latest-head build and stable Debug signature: workflow #2761 passed and uploaded `azkar-debug-apk-2761`.
- [x] Replace the Settings → Prayer duplicate schedule calculation with the shared `prayerTimesFor` resolver.
- [x] Add unit tests for manual and calculated schedules through the shared resolver.
- [ ] Run exact-head CI for the two follow-up commits; the earlier successful workflow predates them.
- [ ] Extract the prayer settings UI from `MainActivity` only after mapping its state, callbacks, repositories and navigation contracts.
- [ ] Complete a source/version comparison of all prayer screen, settings, calculation, automation, adhan and qibla files before declaring prayer migration complete.
- [ ] Verify prayer screen/settings parity and Quran update-over-existing behavior on the tablet without uninstalling or clearing app data.


## Prayer automation responsibility split — 2026-12-12

- [x] Move Android-independent prayer automation models and rules into `:core-domain`.
- [x] Move pure JVM tests alongside the domain implementation.
- [x] Keep SharedPreferences migration, alarms, notifications, receivers and DND in the Android module.
- [ ] Validate the exact migration commit with Kotlin/JVM tests, Android test compilation and lint (no APK).
- [ ] Continue extracting prayer settings UI from `MainActivity` after this boundary is validated.
- [ ] Complete prayer source/version provenance and device acceptance before marking prayer migration complete.

## Prayer automation extraction — verification update (2026-12-12)

- [x] Validate the pure prayer automation domain extraction on exact migration commit `3db1cf0` (workflow #2766).
- [x] Validate current branch head `8597a44` (workflow #2769); APK job correctly skipped under manual-only policy.
- [ ] Extract the Prayer settings section from `SettingsDialog` after mapping clock lifecycle, time-zone date selection, shared resolver, repository/error states and navigation callbacks.
- [ ] Complete prayer file provenance/version comparison across dashboard, settings, calculations, automation, Adhan playback and Qibla.
- [ ] Verify prayer behavior and RTL/accessibility on the Huawei tablet and Android phone.
- [ ] Reproduce Quran update-over-existing behavior without uninstalling or clearing app data.



## 2026-12-12 — Current migration checkpoint

- [x] Coordinated custom-group V2 UI migration in both Settings and batch-selection flows; no V1 custom-group repository/selection references remain in `MainActivity.kt`.
- [x] Exact-head CI on `f56f28a` passed: Kotlin/tests, Android test compilation, Kotlin compilation, Lint, Quran source validation and stable Debug signing verification.
- [ ] Phone/tablet acceptance for hierarchical groups, drag/reorder, subgroup selection, RTL, accessibility and state refresh.
- [ ] Backup-first review and user-approved on-device migration; no device data has been changed.
- [ ] Quran update-over-existing-install acceptance with app data preserved.
- [ ] Prayer dashboard visual redesign and device checks; only the countdown card has a compacting pass.
- [ ] Complete design review and merge of the accepted Figma/Canva decisions into Compose before requesting a new APK.
- [ ] Debug APK remains manual-only; CI run 48999526225 skipped APK assembly and created no APK.


## Quran package install crash-recovery follow-up — 2026-12-12

- [x] Add recovery for interrupted text-package replacement when the previous package was renamed to `.bak` but staging was not promoted before process death.
- [x] Define deterministic handling for active + backup, backup-only, staging + backup, and corrupt-active + valid-backup states; staging is never promoted by recovery alone.
- [x] Add JVM regression tests for backup-only, active + backup, corrupt-active + valid-backup, and invalid active/backup with a valid staging file.
- [x] Ensure explicit package removal also deletes backup/staging files so recovery cannot resurrect a deliberately removed package.
- [x] Exact-head CI passed on `14d4a710` (workflow #49019065891), including Kotlin/unit tests, Android test compilation, compilation, lint, Quran source validation and stable Debug signing verification.
- [ ] Re-run exact-head CI after the fifth staging + backup regression test (`73811d7`); do not treat the earlier green run as validation of this additional test.
- [ ] Verify both Quran package families independently; this finding concerns the text-package repository and does not establish the cause of the two-package update issue.
- [ ] Keep the update-over-existing device test open until both packages download and open offline with user data preserved.


- [ ] Verify the text-package recovery path on-device and separately test both Quran package families during update-over-existing while preserving app data. The text-package recovery patch is not evidence that the two-package download regression is fixed.


## Quran.ws page package crash recovery — 2026-12-12

- [x] Add deterministic discovery of interrupted page-package backup/staging directories.
- [x] Restore only a backup whose manifest, complete file inventory, internal hashes and 604-page QVP inventory validate.
- [x] Invoke recovery from the page reader when a backup candidate exists; normal reads with no backup do not trigger full-package verification.
- [x] Add four recovery tests, including the reader-triggered backup-only restoration path.
- [ ] Run exact-head CI for both Quran recovery suites and the QVP installer changes; current head `055b3fe` is pending verification.
- [ ] Verify update-over-existing on device for the text ZIP and QVP page packages independently, preserving all app data.


- [x] Serialize QVP package recovery across concurrent readers.
- [x] Add concurrent-reader recovery regression coverage.
- [ ] Verify latest code head `0487673e` with exact-head CI (Kotlin/unit tests, Android compilation, lint and Quran source checks).


## 2026-12-13 — QVP page read/install race closure

- [x] Make QVP page reads share the installer's process-wide package lock across path resolution, file read and header validation.
- [x] Add a deterministic latch-based regression test for reader blocking during the package-lock critical section.
- [ ] Obtain exact-head CI for `1b5d3978bc15d61f5f0c95bb9563b1ac96725708`; workflow #2802 passed on parent `b817793` only.
- [ ] After exact-head validation, manually dispatch the Debug-only APK workflow and verify the uploaded artifact.
- [ ] Install/update-test the Debug APK on the Huawei MatePad with existing app data preserved; verify Quran offline pages and prayer flows.


## Latest verified checkpoint — 2026-12-13

- [x] Exact-head workflow #2810 passed on commit `42bc5ec978c7e95c18d426169bd34b7593621cba`; see [Actions run](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49081892132).
- [x] Debug APK artifact `azkar-debug-apk-2810` built and its application ID, version/build, APK SHA-256 and pinned signing certificate were inspected.
- [ ] Device installation/update test with existing app data preserved; no physical-device acceptance is inferred from CI.
- [ ] Remaining end-to-end Quran, prayer, import/backup, accessibility/RTL, responsive layout and full feature-parity gates remain open.
- PR #124 is still Draft/open; `main` is unchanged; no Release build was produced.

## New acceptance gate — Quran reader and settings feedback (2026-12-13)
- User-tested Debug Build 10 and reported five blockers: unreadable dark-mode Mushaf contrast, incomplete Mushaf formatting, no usable tafsir/word-meaning downloads or search, missing horizontal page-swipe navigation, and app closure when saving settings.
- Tracked as GitHub Issue [#125](https://github.com/Mohammedazizhedia/Azkar/issues/125). These are release-blocking acceptance items, not cosmetic polish.
- Initial code review confirms the reader has no page-swipe gesture; tafsir selection is a placeholder until licensed tafsir is installed; current signed catalog enables Quran text and Madinah page artwork, not tafsir/word-meaning datasets.
- Required order: reproduce/repair contrast and settings crash; implement RTL page gestures with tests; finish layout; design separate licensed content delivery/search for tafsir and word meanings. Do not advertise missing content as downloadable.
- No source changes, device crash reproduction, new APK, merge, or acceptance is claimed in this checkpoint.


## Main Settings save stability — 2026-12-13
- [x] Move typed app-settings persistence off the Compose main thread and serialize consecutive snapshots (`e78dcce9b6a189ff2f318dbab12a435225a1fa09`).
- [ ] Verify the change on exact-head CI and add/extend regression coverage for rapid consecutive settings saves.
- [ ] Reproduce the reported closure on the target device and inspect Logcat/ANR evidence; do not mark the crash fixed based only on the asynchronous persistence change.
- [ ] Keep existing preferences, target counts, and progress unchanged; no data reset or package/signing change.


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


## Current closed task — Main Settings stability (2026-12-13)
- **State:** Verify (not Done). Keep this as one end-to-end task, not separate microtasks.
- **Patch/Test complete:** Settings persistence and Daily Plan writes/scheduling moved off the UI thread; global/category target calculations are backgrounded and serialized; eight regression tests cover precedence, progress preservation, completion reconciliation and a 10,000-item list.
- **CI:** Exact-head workflow #2829 passed for `c0c498bc94383a0887b71b1e1cd10829f756d94c`: [Actions](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49111722291).
- **Remaining acceptance gate:** User-device reproduction and Logcat/ANR review. No APK built in this verification run; PR #124 is still Draft/open and unmerged.


## 2026-12-13 — P0 Daily Plan complete redesign target

- [x] Capture the complete user target in `docs/DAILY_PLAN_REDESIGN_TARGET_2026-12-13.md` and [Issue #126](https://github.com/Mohammedazizhedia/Azkar/issues/126).
- [x] Define four surfaces: setup, execution/display, progress/accountability, and dedicated plan calendar.
- [x] Define persistent routine templates vs date/weekday/recurrence-based non-routine rules for adhkar, Quran and prayer.
- [x] Define adhkar morning/evening/during-day periods, personal adhkar authoring, existing-session reuse, Quran reader return flow, prayer hierarchy, dual progress metrics and historical accountability.
- [x] Record the three day-boundary choices and preserve the unresolved Fajr-to-Isha attribution question.
- [ ] Audit DailyPlan domain/UI/store/preferences/call sites and design backward-compatible migration.
- [ ] Implement routine/scheduled rules and deterministic date projection with stable IDs and no duplicates.
- [ ] Integrate adhkar, prayer and Quran flows with existing sources of truth.
- [ ] Implement setup, execution, progress and calendar UI.
- [ ] Add recurrence, dual-metric progress, boundary, closure, corruption and navigation tests.
- [ ] Exact-head CI and user/device acceptance. No APK build requested or authorized in this phase.


### Boundary semantics confirmed — 2026-12-13

- [x] User confirmed Midnight→midnight, Fajr→next Fajr (after Isha remains within the same day), and Maghrib→next Maghrib. Implement and test all three against local prayer times/timezone.


### Daily Plan — first implementation slice (2026-12-13)
- [x] Add adaptive entry panel for Setup / View / Progress with a separate Calendar entry.
- [x] Wire the first entry actions to existing add-task flow, selected-date progress/closure data, and date selection.
- [ ] Replace Today/Tomorrow copying with persistent routine rules, scheduled rules, date overrides and a date-driven calendar projection.
- [ ] Add personal adhkar creation and flexible period membership (morning/evening/during-day).
- [ ] Preserve same adhkar session and Quran reader return state; connect prayer subtasks to original accountability records.
- [ ] Implement independent adhkar-card and repetition metrics, active-axis normalized weights, and immutable closure behavior.
- [ ] Implement and test Midnight/Fajr/Maghrib operational-day boundaries; add migration, corruption and regression tests.
- [ ] Complete exact-head CI and acceptance gates. No APK build requested or authorized.


### Daily Plan — domain foundation (2026-12-13)
- [x] Define platform-neutral routine, scheduled rule, date override and read-only daily projection contracts.
- [x] Add one-time, weekly/biweekly and monthly recurrence evaluation; preserve source provenance and placement-aware canonical Dhikr deduplication.
- [x] Add timezone-aware operational-day window/date resolver for Midnight, Fajr→Fajr and Maghrib→Maghrib.
- [ ] Validate new JVM tests on exact PR head; integrate actual local prayer timetable and persisted user boundary preference.
- [ ] Design and implement versioned migration from existing date-keyed SharedPreferences without touching immutable closure records.
- [ ] Connect routine/scheduled rules, custom adhkar, Quran, prayer and progress UI; implement calendar projection and full acceptance tests.


### Daily Plan — rule persistence foundation (2026-12-13)
- [x] Add a separate versioned rule store for routine templates, scheduled recurrence rules and date overrides.
- [x] Keep rule definitions separate from legacy per-date progress and immutable closure snapshots.
- [x] Refuse silent overwrite of corrupt or unknown-schema rule payloads; add persistence instrumentation tests.
- [ ] Validate exact-head CI and instrumentation tests.
- [ ] Connect the store to a date projection/materialization coordinator with safe edit semantics for open versus closed dates.
- [ ] Wire user-facing routine and recurrence editors, custom adhkar authoring and calendar projection.


### Global Adhkar library — personal content and Mushaf export (2026-12-13)
- [x] Product decision: personal Dhikr authoring belongs to the global Adhkar library, not Daily Plan.
- [x] Product decision: reuse the canonical user group tree; V11 stays immutable; personal content is separately persisted and referenced by stable IDs.
- [x] Product decision: export one/multiple exact Mushaf ayat into existing/new groups, with separate-per-ayah or combined-item choice and source provenance.
- [ ] Audit Dhikr domain/catalog loading, group membership resolution, counter repositories, trash/recovery and import/export paths before adding user-content persistence.
- [ ] Implement versioned personal Dhikr repository/model and a unified resolver that merges packaged canonical content with user-owned records without mutating either source.
- [ ] Add Mushaf selection/export UI, exact Uthmani text/provenance validation, destination group picker and return-state restoration.
- [ ] Integrate personal Dhikr with search, normal session/counters, Daily Plan selection and deletion-reference safety; add migration/storage/domain/UI tests.


### Personal Dhikr library and Quran export — 2026-12-13
- [x] Separate user-owned library and durable versioned local storage.
- [x] Create/edit manual and external-source Dhikr with provenance and default repetition.
- [x] Unified "أذكاري" collection with stable identity and existing counter plumbing.
- [x] Explicit Mushaf multi-ayah selection and exact-provenance export.
- [x] Select existing group or general library as export destination.
- [ ] First-class group browsing in the main drawer.
- [ ] Complete safe record lifecycle and favorites/notes/trash/target integration.
- [ ] Exact-head CI and phone/tablet RTL/accessibility acceptance.


### Personal groups and library usability — 2026-12-13
- [x] Browse user-created root groups and subgroups from the main curtain.
- [x] Resolve group members by stable Dhikr IDs without cloning counters/content.
- [x] Refresh navigation after group management and Quran-export group assignment.
- [x] Add personal-library search and show benefit/source-verification notes.
- [ ] Validate exact-head CI and cross-screen refresh after group mutations.
- [ ] Complete safe personal-record archive/delete/restore semantics and phone/tablet RTL/accessibility acceptance.


### Group member ordering — 2026-12-13
- [x] Preserve member order and subgroup order in custom group views.
- [x] De-duplicate overlapping memberships without changing first-seen order.
- [x] Add domain tests for root and subgroup display ordering.
- [ ] Exact-head CI and manual phone/tablet ordering acceptance.


### Daily Plan V1 → V2 migration compatibility gate — 2026-12-13

- [x] Inspect legacy `DailyPlanTask` / `DailyPlanStore`, V2 `PlanItem`, projection contracts and versioned rule store.
- [x] Identify fields that current V2 cannot represent losslessly; document the blocker and safe sequence in `docs/rebuild/DAILY_PLAN_V1_V2_MIGRATION_GAP_2026-12-13.md`.
- [ ] Extend V2 with typed Dhikr membership/member progress references, prayer identity/subtask, Quran target/range/page-progress references, reminders, priority, day offset and required metadata.
- [ ] Add golden legacy fixtures and deterministic mapping tests for every task kind; reject/report unknown or ambiguous values without discarding raw V1.
- [ ] Implement dry-run diagnostics, per-date parity checks, idempotent journaled migration and verified readback.
- [ ] Preserve V1 raw values and immutable closure snapshots through rollback window; switch dashboard reads only after acceptance.


### Daily Plan V2 typed compatibility payload — 2026-12-13

- [x] Define typed V1 task compatibility metadata for grouped Dhikr/member completion, prayer linkage, reminders, priority, day offset and source/benefit fields.
- [x] Carry the optional metadata on V2 `PlanItem` and persist it in the V2 rule codec without transferring daily completion into rule definitions.
- [x] Define a separate validated date-scoped Quran page-progress contract.
- [x] Add focused domain tests for preservation/reset and invalid references.
- [ ] Validate exact-head CI; add date-keyed Quran-progress storage/migration journal and golden V1 fixtures.
- [ ] Complete migration mapping, dry-run, parity/readback and reversible dashboard integration.


## 2026-12-13 — Quran Download Center installed-package visibility

- The Installed tab previously showed only the primary `quran_text` package, even when the separate Quran.ws Madinah page package was installed and already usable by the reader.
- Updated `QuranDownloadCenterDialog.kt` to check the verified Madinah page store off the UI thread when the Installed tab opens/refreshes, and display the 604-page `data-v0.7.0` package independently from the Tanzil text package.
- The two package types remain separate: page-package visibility does not imply that the primary text package is installed, and the existing text-package removal action still targets only the text package.
- This is a UI visibility correction only. No package data, download worker, installer, reader routing, or user preferences were changed. A dedicated Madinah package removal action is intentionally not added until worker-cancellation and installer-lock coordination are implemented and tested.
- Commit: `0005f419ae2e6fcc53199baec91599ecbc8276e7`. Exact-head CI has not yet been verified. No APK, device test, merge, or main-branch update is claimed.


## Daily Plan P0 — UX design checkpoint (2026-12-13)
- [x] Define end-to-end visual hierarchy and interaction model for Build, Run, Progress and Calendar in `docs/DAILY_PLAN_UX_DESIGN_SPEC_2026-12-13.md`.
- [x] Refresh the landing panel with responsive phone/tablet layout and honest empty/progress states.
- [ ] Implement dedicated Build workspace (routine + scheduled; Adhkar/Quran/Prayer).
- [ ] Implement Run workspace and return-context routing.
- [ ] Implement Progress analytics with separate Dhikr-card and repetition units.
- [ ] Implement dedicated Calendar with rule projection and date overrides.
- [ ] Complete lossless V1 daily-plan progress/Quran-page migration and exact-head verification.
- Do not resume Quran UI work until this P0 initiative reaches its acceptance gates. No APK or merge in this phase.


## 2026-12-13 — Daily Plan status reconciliation (supersedes earlier abbreviated checkpoints)

This is the reconciled status against Issue #126, the canonical functional target, the current PR source, and the implementation comments. Do not treat the landing-panel work as the start of the Daily Plan feature.

### Already implemented / present in the existing product path
- [x] Legacy date-keyed Daily Plan remains functional: selected-date tasks, Today/Tomorrow handling, adhkar task/group selection, editing/reordering, reminders and priority, existing Quran wird generation, prayer task/accountability links, and date-scoped completion/progress.
- [x] Existing source-of-truth integrations are present in the legacy dashboard: Dhikr counter state, PrayerAccountabilityRepository, QuranWird schedule/reader route and separate date-keyed Quran page progress.
- [x] Closure snapshot protections and read-failure safeguards exist in the legacy path; closed dates are not editable through its save path.
- [x] Personal Dhikr global library, separate versioned user-owned persistence, unified “أذكاري”, existing group-tree integration, and Mushaf multi-ayah export with exact Uthmani/provenance handling have implementation commits. This is shared Adhkar infrastructure, not work to recreate inside Daily Plan.
- [x] V2 domain foundations: routine/scheduled rules, one-off/weekly/biweekly/monthly recurrence, date overrides, deterministic date projection and timezone-aware Midnight/Fajr/Maghrib resolver.
- [x] Separate versioned rule store with corrupt/unknown-schema fail-closed behavior and instrumentation tests.
- [x] First typed V1 compatibility payload on V2 PlanItem, rule-codec round-trip and validated Quran page-progress value contract. This is not a migration.
- [x] Product decision confirmed: Fajr→next Fajr; post-Isha time remains within the same operational day. Midnight→midnight and Maghrib→next Maghrib are also confirmed.
- [x] Landing panel presentation refresh only; its current callbacks are still placeholders/shortcuts into the legacy UI, not complete destination workspaces.

### Actual open work — ordered execution gates
1. [x] Add read-only DailyPlanProjectionCoordinator that composes selected-date V2 rules and returns immutable closure snapshots for closed dates. [ ] Wire it into the selected-date dashboard only after parity gates; keep V1 as the live path meanwhile.
2. [x] Complete typed compatibility mapping for all 17 persisted V1 DailyTaskKind values and add separate date-scoped Quran page-progress staging persistence with corruption/closed-date safeguards. [ ] Add V1 migration fixtures, dry-run diagnostics and parity.
3. [x] Add read-only V1 dry-run inventory with per-date task/Quran counts, SHA-256 source fingerprint, mapper diagnostics and closure-state check. [ ] Implement deterministic migration IDs, idempotent journal, date-by-date parity/readback, rollback retention and immutable-closure verification. Do not switch V1 reads until all gates pass.
4. [ ] Build the actual Setup workspace: routine vs scheduled, three axes, Adhkar morning/evening/during-day placements, Quran target editor, prayer hierarchy, recurrence and date exceptions.
5. [ ] Build the actual Run workspace and restore the same date/period/Quran target/list position on return. Reuse existing Adhkar, Quran and Prayer flows.
6. [ ] Build the detailed Progress workspace: adhkar cards and repetitions as separate units, period breakdown, prayer/Quran source progress, day/week/month/year history and active-axis normalized weights.
7. [ ] Build the dedicated Plan Calendar; the current generic DatePickerDialog and Hijri calendar are not this feature. Show routine + scheduled + override sources and edit-one-date vs future-rule semantics.
8. [ ] Integrate operational-day preference with the saved local prayer timetable/timezone; verify recalculation/timezone transitions and single immutable closure.
9. [ ] Complete personal-library delete/trash/reference safeguards, Hijri recurrence only when a verified date source exists, and all accessibility/RTL/tablet acceptance.
10. [ ] Run exact-head CI and all unit/integration/storage-failure tests; then user-authorized real-device acceptance. No APK/Release/merge is authorized in this phase.

**Current stop:** rule engine and rule store exist but are not referenced by DailyPlanDashboardScreen.kt; the legacy dashboard does not import or call DailyPlanRuleStore, DailyPlanProjectionEngine or OperationalDayResolver. The current landing panel's “View” callback only announces that tasks are below, “Progress” opens a summary dialog, and “Calendar” opens a generic date picker. These are not the four completed workspaces.


### 2026-12-13 — V1 compatibility mapping implementation
- Added `LegacyDailyPlanTaskMapper` covering all 17 persisted V1 task kinds; unknown kinds and invalid member references fail closed.
- Expanded the typed payload to preserve legacy task completion/target separately from V2 progress and retain Quran target kind/reference.
- Extended `DailyPlanRuleStore` serialization and round-trip instrumentation coverage for the added metadata.
- Next: Quran page-progress persistence + migration dry-run/parity/journal; then production coordinator. V1 remains the live read/write path.


### 2026-12-13 — Date progress store and projection coordinator
- Added `DailyPlanDateProgressStore` for date-scoped Quran visited-page state; schema/version and range validation fail closed, and writes are blocked for closed dates. It is an additive staging store, not a live reader/counter replacement.
- Added `DailyPlanProjectionCoordinator`: open dates resolve through rules/projection; closed dates return the immutable closure snapshot without recomputing history.
- Added Android instrumentation tests for date isolation, corruption preservation, open-date projection and closed-date handling.
- No V1 data has been transferred. Dashboard wiring, dry-run/parity/journal/readback/rollback and the four actual workspaces remain open.


### 2026-12-13 — Read-only migration dry-run
- Added `DailyPlanMigrationDryRun`: inventories date-keyed V1 plan and Quran progress records without writing, maps every task through the strict compatibility mapper, reports errors/counts/closure state and emits a per-date SHA-256 fingerprint.
- Added instrumentation tests proving source preferences remain unchanged, hashes are stable and unknown kinds are reported rather than silently migrated.
- This is diagnostic only. No migration journal, V2 writes, parity/readback or rollback has been performed.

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

## Daily Plan execution update — 2026-12-13 22:07 Egypt

- Completed the V1 Quran page-progress validation hardening in the read-only dry-run: exact V1 reader bounds and visited-page containment are enforced; instrumentation cases cover invalid ranges.
- Current branch head at this note: `5cf5097e21617da6e52e8116292699ad7b6e11ec`.
- CI run `49157303630` for this exact head is Pending; no test pass is claimed.
- Next: verify semantic parity of V1 task payloads and date-scoped progress, then implement journal/readback/recovery/rollback. V1 remains authoritative; no migration writes or dashboard switch.

## Follow-up batch — duplicate identity protection (2026-12-13)

- Dry-run now tracks task IDs per date and reports duplicate IDs as migration errors; it does not silently map ambiguous task identities.
- Added an instrumentation test proving duplicate task IDs are rejected and the original V1 JSON remains byte-identical.
- Source audit confirmed prayer accountability is stored separately under `azkar_prayer_accountability_v1` (per-date `day_<date>` records) and must remain a separate source of truth, not be flattened into V2 task counters.
- Closure snapshots use schema 3 and preserve exact plan JSON plus frozen progress JSON. They remain immutable and are not regenerated from current rules.
- This batch remains read-only; no migration journal or V1/V2 write has been introduced.

## Daily Plan integrity checkpoint — 2026-12-13

The read-only migration audit now fingerprints all four date-scoped source domains: V1 task JSON, Quran page progress, separate prayer accountability and immutable closure snapshots. Frozen closure contents are checked against the corresponding date-keyed task/Quran/prayer sources. Any drift or malformed record blocks that date from migration; the tool does not repair or rewrite it. Remaining gates: Dhikr counter-source parity, exact-head CI, deterministic migration journal/readback/recovery/rollback, then reversible selected-date projection integration. V1 remains authoritative.

## Daily Plan achievement integrity — separate Adhkar units (2026-12-13)

- [x] Add a domain-level summary helper that counts completed Dhikr cards separately from actual repetitions and their targets.
- [x] Current-day repetition metrics use the existing live counter repository values and per-Dhikr targets.
- [x] Closed historical days use frozen `dhikrCounters` from the immutable closure snapshot, never today's counters.
- [x] Historical days without a closure snapshot show completion-card counts but explicitly report repetition history as unavailable rather than fabricating values.
- [x] Display both measures in the selected-date achievement overview and progress dialog.
- [x] Add tests for grouped + individual Dhikr, live counter values, frozen historical counters and unavailable legacy repetition history.
- [ ] Exact-head CI and full UI/device acceptance remain open.


## Daily Plan — compile repair checkpoint (2026-12-13)

- The exact-head CI run `49158453022` exposed a Kotlin compile error in the read-only migration date inventory: additions were made after the mutable `buildSet` scope had ended.
- Fixed in `9e2c8c6358644332dd7ec3263dea5154fb0d1622` by collecting task/Quran, prayer and closure dates within the builder.
- Exact-head revalidation is mandatory and remains open; do not advance the migration gate on the basis of this source edit alone.
- Continue in order: confirm CI → audit Dhikr counter-source/group completion parity → deterministic migration journal and recovery/rollback → reversible V2 projection integration → complete the four Daily Plan stages using existing Calendar/Update work.
- V1 remains the live authority. No user-data migration, dashboard switch, APK, device test or merge has occurred.


## Daily Plan — Dhikr date-scoped progress gate (2026-12-13)

The source audit found the existing Dhikr counter is global per placement ID, while V1 plan records only daily completion flags/member IDs. The bounded analytics event list is not a safe historical ledger. Therefore the current dual-unit achievement calculation is provisional and must not be treated as verified daily repetition totals.

Next: replace that assumption with a date-scoped Daily Plan progress ledger connected to all supported counter mutations, retain the global counter repository as the existing counter UI state, preserve operational-day boundaries and immutable closures, and report legacy historical repetition totals as unavailable where no trustworthy data exists. Do not create fabricated history or enable V2 reads/writes before parity and CI gates pass.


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



## 2026-12-15 — Achievement ledger and closure gate update

- [x] Confirmed date-scoped Dhikr ledger is read/written by Daily Plan Dhikr session entry and count-save routes in MainActivity.
- [x] Confirmed current achievement projection reads the date ledger and enforces `asOfDate == operational today`.
- [x] Confirmed immutable closure snapshots suppress live summaries for that date; historical aggregation reads archived snapshots only.
- [x] Confirmed grouped Dhikr axis scoring uses unique canonical members, each member's target, fallback target 1, and score clamping.
- [x] Exact-head CI #3057 passed on `e393eff99f977cf7256265e8f3a22491d5010a2c` (APK skipped).
- [ ] New regression tests for missing grouped targets, over-target counts and shared canonical IDs across groups: authored, awaiting exact-head CI.

### Next closed task
1. Get exact-head CI green for the new regression tests; repair only failures shown by that run.
2. If green, close the date-ledger/group-scoring integrity milestone.
3. Start the next bounded feature: month calendar projection with Gregorian/Hijri dates, selected-date routine + scheduled-rule projection, and clear completion markers sourced from that date's live ledger or immutable historical closure. No V2 live switch or migration writes.


## 2026-12-15 — Next slice: month calendar projection
- [x] Exact-head CI #3058 passed on `c670704375aac1d5d1192439f4c98b4b24eef4c3`; APK job skipped.
- [x] Add core month projection contract for Gregorian/Hijri labels and selected-date stability.
- [x] Enforce source semantics: operational today = live date ledger; historical = immutable closure or explicitly unavailable; future = planned-only with no progress.
- [ ] Pass exact-head CI for the month calendar domain/tests.
- [ ] Add Android adapter resolving each date from closure store, today's date-scoped Dhikr/task/Quran ledgers, and future rule projection.
- [ ] Test timezone/operational-day boundaries, month navigation across year boundaries, missing historical archives, and immutable closure precedence.
- [ ] Only after data parity and approval, integrate selected-date calendar UI. V1 remains authoritative; no V2 live switch, migration write, APK, Release or merge.


## 2026-12-15 — Calendar data-source adapter
- [x] Exact-head CI #3058 passed for the domain foundation on `c9bbb216de5de923a542c8e8cb3a9d3f1d6fb557`; APK job skipped.
- [x] Rename the calendar marker metric to `recordedItemCount` so it matches the archive's actual meaning.
- [x] Add an explicit adapter boundary: historical = immutable closure only; missing archive = unavailable; today = live provider; future = V1 schedule provider.
- [x] Keep V2 rules and inert migration staging out of this adapter while V1 remains authoritative.
- [ ] Pass exact-head CI for the adapter and revised domain tests.
- [ ] Implement concrete V1 live/future providers from existing V1 plan, Dhikr, Quran and prayer stores; validate operational date is supplied by the configured resolver.
- [ ] Add adapter tests for archive precedence, absent archive, provider invocation boundaries, month/year transitions and operational-day boundaries.
- [ ] After data parity and approval, wire selected-date UI. No V2 live switch, migration writes, APK, Release or merge.


### Calendar adapter regression coverage
- [x] Instrumentation test for immutable historical closure, unavailable missing archive, live-today provider isolation, and future planned-only provider isolation.
- [x] Corrupt historical archive test verifies fail-closed behavior and preservation of the original bytes.
- [ ] Exact-head CI for the adapter plus these Android test sources.
- [ ] Implement concrete V1 providers; do not wire UI before they are tested.


## 2026-12-15 — Concrete V1 month-calendar providers
- [x] Exact-head CI #3061 passed for the preceding adapter/source-boundary batch on `75380e4d9e4cb49814b10c1c94786fc8a3ab2690` ([49548801007](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49548801007)); APK job skipped.
- [x] Implement a read-only V1 live provider using the operational-date Dhikr ledger, V1 task plan, Quran progress, prayer accountability, and existing closure scoring semantics.
- [x] Implement future plan projection from persisted tasks and generated default adhkar; keep progress/achievement absent.
- [x] Keep legacy Quran recurrence projection bounded to tomorrow; farther future recurrence remains intentionally unprojected.
- [ ] Add dedicated instrumentation tests for concrete provider parity, read-only behavior, and source isolation.
- [ ] Pass exact-head CI for the concrete provider implementation.
- [ ] Build selected-date detail model and then calendar UI only after provider parity and explicit approval. No APK, Release, V2 activation, or merge.


## 2026-12-15 — Month calendar UI and provider parity
- [x] Add concrete V1 live/future provider bridge and keep historical dates closure-only.
- [x] Add month navigation and date selection to the Daily Plan dashboard; show source-specific progress/planned metrics.
- [x] Count future Dhikr members uniquely; do not fabricate implicit prayer items. Add focused tests.
- [x] Include active in-memory Dhikr session progress in today's live calendar facts.
- [ ] Pass exact-head CI for `fc24d500981809de35585928b390d4c1dd6a926d` (run [49564849951](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49564849951), pending).
- [ ] Run device-level acceptance across historical, today, future, month/year boundaries and Fajr/Maghrib operational-day boundaries.
- [ ] Validate create → display → progress recording → close/archive → calendar refresh as one end-to-end cycle. No APK, Release, V2 activation, or merge before explicit approval.

## 2026-12-15 — Quran reader and Story export redesign
- [x] Record the user's installed-APK defects and the approved Madar reference scope in `docs/rebuild/QURAN_READER_REDESIGN_SPEC_2026-12-15.md`.
- [x] Audit current reader source: manual focus mode currently gates bottom-navigation suppression; page image surface has previous/next buttons but no horizontal page-turn gesture in the inspected pointer-input path; current Story renderer supports one ayah in a 1080x1920 vertical template.
- [ ] Produce actual editable Figma phone/tablet screens; Figma MCP rate limit blocked authoring in this session. Empty Figma file is not accepted as a design deliverable.
- [ ] Make immersive reading the default while Quran reader is active; remove bottom navigation overlap and reduce header to compact revealable controls.
- [ ] Implement RTL-aware horizontal page turning in both directions and verify zoom/selection gesture conflicts.
- [ ] Verify and expose licensed tafsir and difficult-word meaning packages; keep unavailable states honest.
- [ ] Complete multi-ayah selection, customizable Story/Post export editor, preview, save-to-device, share-sheet and copy-text flows; add Quran text-integrity and overflow tests.
- [ ] Run exact-head CI, targeted tests, and phone/tablet device acceptance before the combined Debug APK gate. No PR merge, V2 activation, version/build change, or APK without the existing approvals.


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


## Quran projected-progress schema-3 — exact-head CI verified (2026-12-16)
- [x] Schema-3 date-progress ledger supports projection-scoped Quran pages and keeps legacy task-keyed progress separate.
- [x] Schema-1/schema-2 decode compatibility and migration-stage retry compatibility are covered.
- [x] Exact-head CI #49843900790 passed; APK job skipped.
- [ ] Device/emulator instrumentation execution remains pending.
- [ ] Carry a real V2 `projectionId` from projected plan selection into Quran reader launch; current V1 launch/callback is not sufficient and must remain unchanged until that context exists.


## 2026-12-16 — V2 Quran reader integration gap
- [x] Audit V2 preview and confirm Quran items are currently display-only; no reader launch callback exists.
- [x] Audit V1 production path and confirm it remains isolated from V2 projection identity and V2 page ledger.
- [ ] Add opt-in V2-only Quran launch callback carrying the exact `ProjectedPlanItem`.
- [ ] Resolve inclusive page range from preserved target metadata against the installed verified Quran corpus; fail closed when metadata is incomplete or ambiguous.
- [ ] Add a separate V2 reader session and page callback writing by date + projectionId + source item ID; never derive projection IDs from V1 task IDs.
- [ ] Replace generic Quran completion checkbox in preview with actual page progress and verify reopen/closed-day behavior.
- [ ] Run exact-head CI and device/emulator instrumentation before considering any production rollout. Keep V2 preview disabled by default and do not merge or build an APK without the relevant gate/approval.

## V2 Gate 1 update — 2026-12-16 (verification pending)
- [x] Add a separate V2 Quran launch callback carrying the real ProjectedPlanItem.
- [x] Resolve page range from preserved target metadata and the installed verified Quran corpus.
- [x] Persist viewed pages under projectionId using the V2 ledger; keep the V1 write path separate.
- [x] Return to the plan and clear either active reader-session identity on exit.
- [ ] Confirm Kotlin compilation, unit tests, and lint on the new branch head.
- [ ] Validate open → read pages → return → reopen on a real Android device.
- [ ] Verify preview progress readback and no V1 ledger mutation in an end-to-end run.
- Gate 1 remains open until the unchecked verification items pass.

- [ ] Add first-class native V2 Quran target metadata (rather than relying only on preserved V1 compatibility payload) before enabling reader launch for newly authored V2 Quran items.

## 2026-12-16 — Native V2 Quran target model (implementation added; verification pending)

- Added first-class `QuranPlanTarget` + `QuranPlanTargetKind` to the V2 domain model, with axis and nonblank-reference validation.
- Extended the existing rule JSON additively; older schema-1 entries are still decoded and native targets are derived from legacy payload only for Quran-axis items.
- Legacy mapper, V2 preview, and reader launch now use native target metadata first, with a safe legacy fallback.
- Added unit/instrumentation assertions for mapping and persistence round-trip.
- Remaining: exact-head CI, authoring/editor support for native targets, and device open/read/return/reopen acceptance. No APK or merge.

## 2026-12-17 — Prayer axis decisions approved

- Added the user-approved Prayer Axis specification at `docs/daily-plan/PRAYER_AXIS_SPEC.md`.
- Closed the distinction between Daily Plan Prayer (devotional tasks/accountability) and the separate prayer-times/notification service.
- Approved default routine categories, settings visibility/enablement, custom one-time/routine prayer goals, and reminder stop boundaries.
- Current code slice: 15-minute pre-prayer default and a tested pure 30/60/120-minute accountability reminder timing contract. Runtime scheduling, per-category settings, custom prayer editor, and post-prayer adhkar reminder integration remain open.
- PR #124 remains Draft/unmerged; V1 remains production-authoritative; no APK or migration.


## 2026-12-17 — Prayer axis: V1 inventory and V2 defaults
- Audited V1 prayer task kinds and accountability storage against the immutable production `main` branch.
- Added a V1→V2 compatibility matrix. All nine V1 prayer task kinds remain represented in the V2 legacy mapper; the mapper retains prayerName/prayerSubtask and target metadata.
- Confirmed Duha is absent from V1 task kinds; it will be a V2-native default, not a synthetic migrated V1 task.
- Added a V2 domain starter template of 28 stable entries: five Fard, applicable Rawatib, adhan response, dua after adhan, post-prayer adhkar, Duha, Qiyam, and Shaf/Witr.
- Added independent visibility and enablement contracts for category-level and per-prayer controls. Persistence and projection remain open.
- Exact-head CI is pending; no runtime behavior or device acceptance is claimed.


## Prayer axis implementation update — 2026-12-17
- V1 prayer task/accountability inventory and compatibility matrix are committed.
- V2 domain default template now defines 28 stable entries and independent visibility/enablement semantics.
- Prayer routine visibility/enablement now has a strict, isolated SharedPreferences repository with schema validation, default-on behavior and corruption-preserving failure semantics.
- Exact-head CI for the current implementation commit is pending. No Android UI, V2 rule projection, alarm integration or device acceptance is claimed.


## 2026-12-17 — Prayer default rules seeding
- Added a V2 repository that seeds the approved 28 Prayer routine defaults as daily rules with stable IDs.
- New default rules honor saved enabled/disabled preferences at creation time; visibility remains independent and is exposed as a presentation filter.
- Seeding is idempotent and fail-closed for partial/unknown existing sets. It is protected by the day-closure guard and never writes V1.
- Instrumentation tests added for seeding, stable identity, Rawatib targets, preferences and closed-date protection. Exact-head CI has not yet been observed for this commit.
- Open: versioned updates for future preference changes; connect visibility filter to V2 display; custom Prayer editor; reminders and post-prayer adhkar timestamps.


## 2026-12-17 — V2 Prayer progress and View/Achievement sequence

- Added date-scoped bounded numeric progress for typed prayer goals. `completedUnits` is stored in the V2 date progress payload; completion is derived from the configured rakaat target. The progress payload schema is now 4 and retains schema-2/3 decode compatibility.
- V2 preview displays a rakaat stepper for typed prayer goals; generic plan items keep their checkbox.
- Verification is pending: workflow [50048848482](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50048848482) is running on code commit `cf49af5`; signing verification passed, Kotlin/tests/lint remains in progress. Latest PR-head run [50048913944](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50048913944) targets `63c275c` and is queued.
- **Next implementation sequence:** (1) V2 date read model combining `DailyPlanProjectionCoordinator` and `DailyPlanDateProgressStore`; (2) V2 immutable close snapshot and coordinator, atomically freezing projection plus all V2 progress; (3) V2 Achievement aggregation from closed snapshots and current open projection; (4) wire the separate Create/View/Achievement destinations.
- Do not reuse V1 `DailyPlanAchievementRepository.aggregateCurrent` or `DailyPlanClosureCoordinator` for V2. Their inputs are legacy `DailyPlanTask`, counters, legacy Quran progress and prayer accountability, not V2 projected placement progress. Keep V1 closure schema and behavior backward compatible.
- No APK, merge, production activation, migration, or device acceptance is claimed.



## 2026-12-17 — V1→V2 migration status correction

The branch already contains a **partial, preview-gated V1→V2 bridge**: exhaustive task-kind mapper, read-only dry run with source hashes, migration journal, staged task/Quran progress stores, stage/readback verification coordinator, and a verified read-only V2 projection reader. The normal dashboard remains V1; the V2 reader is invoked only inside the opt-in preview path.

Remaining bridge gates: migrate/map prayer-day accountability without loss; define and verify V2 immutable historical closure archive; connect V2 Achievement to those snapshots; complete end-to-end parity and recovery tests; obtain exact-head CI and device acceptance. Do not duplicate existing mapper/coordinator/journal work or enable a production V2 read path before these gates.

## 2026-12-17 — Prayer migration protocol checkpoint
The exact implementation contract is now recorded in `docs/daily-plan/V1_V2_PRAYER_MIGRATION_PROTOCOL.md`. The bridge must stage the complete typed `PrayerAccountabilityDay` independently, include every field in its staged fingerprint, verify readback, and expose it separately in the V2 date read model. No generic-task flattening, no V1 writes, and no removal of `LegacyFallback` until the complete staged record is verified. Existing no-prayer migration fingerprints must remain compatible. Next: implement the isolated prayer staging store, coordinator/readback integration, typed read model, and tamper/recovery tests. No V2 production activation, APK, or merge.

## 2026-12-17 — V1→V2 typed prayer migration slice
- **Implementation added; verification pending:** prayer accountability now has its own migration-scoped stage store, deterministic full-field fingerprint contribution, coordinator readback/rollback integration, and verified-reader parity gate.
- The V2 read model carries `PrayerAccountabilityDay?` independently from generic task completion and Quran page progress.
- No-prayer dates retain the previous staged fingerprint serialization, preserving existing verified journal compatibility.
- Missing, malformed, tampered, or source-drifted prayer data stays on V1 fallback.
- **Next gate:** exact-head CI, then inspect/fix real failures and execute instrumentation/device acceptance. Only after this stage is accepted should work proceed to the independent V2 immutable closure archive and V2 Achievement.
- No production cutover, APK, merge, or V1 data deletion.

## V2 Closure & Achievement — data layer implemented; UI/device gates open (2026-12-17)
- Live typed V2 prayer-accountability storage is separate from V1 and migration staging.
- V2 closure coordinator composes the selected-date projection with adhkar, Quran, task, and typed prayer progress under the shared mutation lock, then writes a SHA-256-verified immutable archive.
- V2 closed dates are recognized by the common write guard and returned before live projection. V2 Achievement reads V2 archives plus the current open V2 projection only.
- Android instrumentation source covers archive idempotency, typed prayer round-trip/scoring, Achievement inclusion, post-close write rejection, concurrent close/write, corruption/digest, V1/V2 conflict and changed retries.
- Closed V2 archives travel through date resolution → dashboard source → presentation and render read-only in the opt-in preview.
- Data-layer implementation is complete. Exact-head CI is being corrected; no passing claim until the new head run succeeds.

### Remaining closed gates
1. Complete the shared Create → View → Achievement destination navigation and connect the existing V2 data layer end-to-end.
2. Complete exact-head CI and run emulator/device acceptance (Huawei MatePad + phone), including timezone/date-boundary checks.
3. Integrate prayer reminder runtime behavior and test stop/repeat boundaries.
4. Complete V1→V2 history parity/recovery and migration eligibility checks.
5. Only after all gates and explicit approval consider production V2 cutover. V1 remains authoritative; no APK or merge.


## 2026-12-18 — V2 month calendar integration
- [x] Connected the month calendar entry point to the V2 daily-plan destination; date selection reloads the selected V2 day.
- [x] Added a V2-only month facts source: past days read immutable V2 closures only, today reads the V2 live preview, future dates show V2 projected counts only.
- [x] Added explicit unavailable states for today/future when V2 evidence is absent; no V1 history or mutable historical progress is borrowed.
- [x] Added month navigation, Gregorian/Hijri labels, selected/today states, and per-day verified progress/planned-only metrics.
- [x] Fixed the existing Compose test assertion import that failed exact-head CI run #3455.
- [ ] Exact-head CI for this calendar batch and CI repair must pass before calling it verified.
- [ ] Device acceptance across phone/tablet, portrait/landscape, light/dark, and Hijri adjustment settings remains open. No APK, merge, V1/main change, or production cutover.

## 2026-12-19 — Figma audit transfer
- [x] Carry the screenshot-grounded nine-screen audit and native Compose mapping into `docs/FIGMA_VISUAL_AUDIT_2026-12-13.md` on the rebuild line.
- [ ] Extract and inspect editable Figma frames, variables, component variants, typography, effects and prototype interactions when connector access permits; do not claim the editable Figma library is complete until verified.
- [ ] Reconcile native Home, Adhkar, Dhikr reader, Tasbih, Favorites, Statistics, Widget Studio, Settings and Content Review screens against their actual Figma frames.


## CI reliability — 2026-12-19
- [x] Remove the commit-message gate that skipped normal push verification.
- [x] Keep APK creation independently gated; no unsolicited APK build.
- [ ] Confirm PR #140 exact-head CI passes, then merge the workflow repair.


## 2026-12-19 — Quran visuals and offline source collection
- [x] Author original editable SVG rosette/divider sources and matching native VectorDrawable assets; integrate into Quran Download Center header (source PR exact-head CI passed; integration-branch CI still required).
- [x] Add external Quran source collector and produce a validated ZIP artifact (22,585,128 bytes).
- [ ] Inspect every downloaded dump's identity, license, schema, coverage and verse/word alignment before packaging or enabling offline tafsir editions.
- [ ] Import/reconcile editable Figma frames/components when Figma connector capacity is available; current Figma file is blank, not a completed design handoff.
- [ ] Implement full private offline reciter library with integrity, cancellation/resume and playback tests.


## 2026-12-19 — Quranpedia source acceptance gates
- [x] Download and inspect official Quranpedia dumps and license.
- [x] Verify complete 6,236-ayah coverage for Al-Sa'di and Al-Tabari dumps.
- [x] Identify Ibn Kathir dump's 179-record shortfall and block a false full-coverage claim.
- [x] Identify four meaning-book schemas and reject unverified fuzzy word coloring.
- [x] Fix OpenAPI validation in the collector; [ ] verify a fresh artifact retains OpenAPI and has no false missing-file entry.
- [ ] Complete authorized Ibn Kathir coverage, offline package installers/readers, source updates, and device acceptance.


## 2026-12-19 — Azkar V2 consolidated closure status

Use docs/EXECUTION_CHECKPOINT_2026-12-19.md as the current exact-head register. The earlier Quranpedia/source-collection checklist below is an intermediate state and is superseded by this correction.

- [x] Add offline installers/readers for Muyassar, Saadi, Tabari, Baghawi and Ibn Kathir #331; package hashes, source metadata and coverage are checked. [ ] Exact-head CI and phone/tablet airplane-mode acceptance. Ibn Kathir #331 remains 6,228/6,236 with eight explicit gaps; do not fill from the different #136 edition.
- [x] Add the separate Tanzil/Quranics pre-aligned difficult-word package and exact QVP-offset rendering. Coverage is 6,232/6,236 ayahs and 17,769 selected rare-word highlights; four segmentation and two orthographic exceptions remain deliberately excluded. [ ] Verify install and visible highlighting on device.
- [x] Implement the private sequential reciter library with exact timed-surah coverage, range/resume and local timing verification in PR #153. [ ] Exact-head CI, emulator and device playback. [ ] Verify the MP3Quran API v4 adapter on the exact PR head, then complete emulator/device playback acceptance.
- [x] Implement per-ayah share studio and multi-card batch rendering in PR #151. [ ] Complete emulator run and real Save/Share receiver checks.
- [x] Commit editable SVG handoff/tokens and native vector sources in PR #152. [ ] Populate and verify the actual Figma canvas; SVG source files are not a completed Figma import.
- [x] Keep V2 home navigation on the V2 destination; harden archive-only historical Achievement and current-day-only preview in PR #156. [ ] Exact-head CI, full Create/View/Achievement/device acceptance and V1→V2 migration parity. V1 remains authoritative.
- [x] Remove the V2 daily-plan outer shell contrast; PrayerDashboardScreen source has no explicit border (borderWidth = 0.dp). [ ] Confirm the visual result on the actual phone/tablet build.
- [x] Add transient Maven 429/5xx retry behavior in PR #157. [ ] Exact-head CI and merge.
- [x] Unify Hijri manual-offset persistence and migrate the legacy preference key in PR #158. [ ] Exact-head CI, restart persistence/device check, and a selectable moon-sighting authority/calculation method.

No task is 100% closed until its exact-head checks, required device acceptance, and (for Figma) actual canvas import are verified. Do not build an APK before those gates.


## 2026-12-19 — Remaining V2 product backlog after the active PR batch

The following are genuine roadmap items beyond PRs #151–#157; they are not included in the current implementation batch and must not be reported as complete:

- Daily Plan V2 workspaces: current source already exposes CREATE, VIEW, ACHIEVEMENT and Calendar; the V2 Quran plan launch carries the exact projection/session context, records page progress and returns to the originating date/projection. Remaining acceptance is on-device authoring, open/read/return/reopen and progress verification, plus complete V1→V2 historical migration parity before any production cutover.
- Prayer axis runtime: the typed V2 prayer-goal/progress model and dashboard exist, but recurring reminder scheduling, per-category enable/visibility settings, custom prayer-goal editing and post-prayer adhkar reminder integration still require a closed implementation and tests.
- Hijri calendar: the separate Hijri occasions screen supports a persisted manual ±2-day offset. PR #158 unifies the legacy MainActivity key with IslamicCalendarPreferencesStore and migrates the existing value once. A selectable moon-sighting authority/calculation method remains open.
- Personal Dhikr library: create/edit, notes, exact Quran-source provenance, group placement and repetition-target integration exist. Safe trash/restore/permanent-delete reference guards and personal favorites integration remain open; do not add destructive deletion without checking group and plan references.
- V2 Quran target authoring: the reader launch/session/progress bridge exists in source; finish native target authoring/editing, return-state/device acceptance and historical projection consistency.

These are the next closed workstreams after the current PR/CI batch. Preserve V1 as production authority until the migration and rollback gates pass.


## 2026-12-19 — Current execution order correction

- [x] Merge Quran share studio PR #151.
- [x] Migrate the recitation adapter in PR #153 to MP3Quran API v4 stable recitation codes.
- [ ] Verify PR #153 exact-head Android CI and physical offline playback.
- [ ] Synchronize PRs #154–#158 with current main; do not merge stale branches wholesale.
- [ ] Resolve the CI emulator boot issue before treating instrumentation jobs as meaningful app-test results.
- [ ] Complete actual Figma canvas import; SVG sources alone are not Figma completion.
- [ ] Finish phone/tablet acceptance and V1→V2 migration parity before production cutover.


## 2026-12-20 — Closed Mushaf focus + ornamental-frame acceptance gate (OPEN)

This is a release-blocking requirement for the next Build 13 APK; it is not deferred to a later release.
- [ ] Focus mode uses the full available screen in landscape, with the Mushaf page as the dominant surface and no oversized header/footer.
- [ ] Header and footer are compact; Juz/Surah metadata and page number remain readable without taking space away from the page.
- [ ] The selected ornamental frame is visibly rendered in focus mode. Selecting a frame must immediately show that exact frame; a selection change must not leave the frame hidden.
- [ ] The frame composition encloses the Mushaf page and page-number medallion/area as one designed unit; it must not be a detached overlay or a generic background texture.
- [ ] Pinch zoom scales the Mushaf and its ornamental frame together; zooming in reveals the ornament detail clearly, without clipping, covering Quran text, or distorting the page.
- [ ] Frame style, color, opacity and thickness preferences are reflected in the actual rendered frame and persist after leaving/reopening the reader.
- [ ] Difficult-word colors style the word glyphs themselves (not a band/box); selected ayahs remain visibly distinct.
- [ ] Ayah selection, text extraction, image/text sharing and download-center recovery work without losing the current selection.
- [ ] Daily Plan create/edit/save/readback, date navigation and progress are verified against persisted data.

Acceptance evidence required: exact-head CI, emulator interaction tests, screenshots/video for focus landscape + selected frame + zoom states, and physical Huawei tablet/Android phone checks. Until these pass, the design and Build 13 APK are NOT accepted.


---

## 2026-12-21 — Design source audit and archive

- [x] Compare all available Penpot/Figma handoff variants and branch histories against the current `main` source.
- [x] Confirm the canonical Penpot screen board, component library and semantic tokens on `main` are byte-identical (same Git blob SHAs) to the latest `design/penpot-assets-current-main-2026-12-19` branch assets.
- [x] Reject older `penpot-assets-mainline` and `azkar-v2-penpot-handoff` variants; they have older hashes and inconsistent Mushaf paper token history.
- [x] Pin canonical design paths, hashes, merge history, and no-substitution rules in `docs/design/DESIGN_SOURCE_OF_TRUTH.md`.
- [x] Preserve the superseded Figma-era README/SVG under `archive/design/legacy-figma/` rather than deleting them.
- [x] Close PR #177 without merging; its fallback palette/background change is not the Penpot implementation and is not an approved source.
- [ ] Continue full Penpot-to-Compose mapping and screen-level visual acceptance. No automated tests, emulator or APK for this audit.


## 2026-12-21 — Adhkar shelf system Back (NEXT SOURCE FIX)

- [x] Add an explicit Android system Back handler for the Adhkar shelf hierarchy, including subgroup/list levels and daily-plan/prayer session return paths.
- [ ] Review and merge the focused PR.
- [ ] User to verify the fix on device when a later APK is available. No emulator, tests or APK requested/performed for this patch.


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


## 2026-12-21 — Daily Plan phone layout, full-screen adhkar, and Mushaf settings (NEXT ACCEPTANCE)

- [x] Add a `عرض الأذكار` action to morning/evening placement groups and route the selected date's saved members into the ordinary full-screen Adhkar reader.
- [x] Preserve the V2 date-scoped session progress and return path to the same Daily Plan screen; show `أوراد الصباح` / `أوراد المساء` in the reader title and retain group tools.
- [x] Remove the narrow-screen intrinsic-width wrapper from the V2 dashboard content and make the reader consume the full available horizontal space.
- [x] Restore a 48dp Mushaf menu touch target when reader chrome is hidden and visible.
- [ ] Build/compile the exact branch head and inspect any compiler errors (no emulator requested).
- [ ] User device acceptance: verify the two-line Daily Plan layout no longer collides, group reading uses the full screen with controls, and Mushaf settings menu opens.


## 2026-12-21 — Mushaf blank-page repair (Build 18)
- [x] Trace the native QVP page viewport and identify the zero-width `Row` child as the blank-page cause.
- [x] Fix the existing `QuranReaderScreen.kt` page container width without creating replacement files.
- [x] Merge PR #213 to `main` (`633e267f88a0bfe818419a4ac3ce6308e36906ae`).
- [x] Advance build number to 18 while retaining version, package ID and signing identity.
- [ ] Finish Build 18 APK/signature verification and upload.
- [ ] User device acceptance: confirm the Mushaf opens and page 1 renders; then test page navigation.


## 2026-12-22 — Quran reader and Daily Plan V2 follow-up (PR #231)

- [x] Correct plain-text ayah sharing to include the canonical Quran text and separate surah/ayah reference.
- [x] Apply the bracketed verse/reference layout to single- and multi-ayah share images.
- [x] Add sequential next-ayah selection, direct ayah playback/reciter actions, surah search/current-surah highlight, and expandable Juz/Hizb navigation.
- [x] Restore the V2 daily-plan surah list from the existing canonical names when the offline text package is absent.
- [x] Source review completed and PR #231 merged to `main` (`78cf03361bb024bf9830bc5483194d9c168df30d`).
- [x] Build 19 APK from the merged PR #231 source: run `50925649992` succeeded; package/version/signature verified with the stable signing key. The current 2026-12-22 reader batch is a later source update and has its own Build 19 compile run tracked below.
- [ ] Device acceptance: verify share text/image output, next-ayah selection, reciter playback, surah search/highlight, Juz/Hizb navigation, and V2 plan selection/time persistence.
- Status: source changes are on `main`; APK readiness is pending the exact-head build. No emulator/device acceptance claimed.

## 2026-12-22 — Quran reader controls, sharing, navigation, and tafsir integrity

**Implemented on `main` (source commit `2582d79ea1b72ba0ab362bbbbeb182d12df0dcc3`):**
- In-reader audio controls: play/pause, stop, seek, volume, reciter selection; searchable reciter/riwayah picker and searchable offline surah-download list.
- Ayah long-press actions: listen, note, text share, image share, study (tafsir/meanings/translation), and export to Azkar.
- Text/image sharing now supports optional translation, local tafsir, and available word meanings with source attribution; centered Quran text in image renderer.
- Enabled the configurable ornamental frame and added elevated 3D page/navigation cards with a settings toggle; added a top hizb selector and retained the juz/surah controls.
- Refreshed all four Quranpedia archive SHA-256/size pins and package version against `quran-content/tafsir-catalog.json` (`manifestVersion: 2026-12-21`); separated the base dump version (`2026-08-10`) from Ibn Kathir's fallback source dump version (`2026-12-12`) in store validation.

**Still open:** exact-head Build 19 CI run `50984958956` is compiling after the prior run `50984572797` exposed a malformed translation-tab insertion that was corrected in commit `2582d79e`; practical device acceptance for audio controls, 3D layout, share output, Juz/Hizb navigation, and install/readback of all five tafsir editions. Do not mark device acceptance complete before user verification. No emulator or test suite was run.

### Build 19 result — 2026-12-22
- Exact source commit built: `2582d79ea1b72ba0ab362bbbbeb182d12df0dcc3`.
- GitHub Actions run `50984958956` completed its APK assembly, package/version/signature verification, and artifact upload steps successfully: https://github.com/Mohammedazizhedia/Azkar/actions/runs/50984958956
- Artifact: `azkar-build19-debug-apk` (artifact `17515463803`).
- APK: `Azkar_v0.3.0-dev_build19_debug.apk`; application ID `ai.bfb.azkar.debug`; version `0.3.0-dev`; build `19`.
- APK SHA-256: `aea9977548f4fd90d71c077c40d14f509101dfaa6af80113c13153aa6b29eefe`.
- Stable signing certificate SHA-256 unchanged: `57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`.
- No tests and no emulator were run. Real-device behavior and tafsir download/install/readback remain user acceptance items.


## 2026-12-22 — Quran sharing completion and 3D depth control (main)
- [x] Route multi-ayah text sharing through the existing attachment-options dialog instead of plain-text-only sharing.
- [x] Attach available translation, installed tafsir, and word meanings per selected ayah, retaining source and license details.
- [x] Preserve selected ayahs and surface a clear error when requested tafsir is missing for any selected ayah.
- [x] Add a persisted 0.5×–1.8× 3D depth control and apply it to page, text, Surah, Juz/Hizb navigation, and media-player cards.
- [x] Keep all work on `main` and reuse the existing Quran reader/share/settings files; no new branch or source file.
- [ ] Source compile/CI verification (not run in this user-authorized source-only pass).
- [ ] Device acceptance: single/multi text and image sharing, attachments, export-to-Adhkar, long-press, player, independent 3D switches and depth persistence.
- [ ] Continue remaining V2 defects from the existing roadmap; no APK build until explicitly requested.


- **Build-policy exception to watch:** push-triggered run `50990918887` started automatically on `main`; latest status observed was Android SDK setup, before APK assembly. It was not manually triggered, and no APK artifact was confirmed. Cancel it in GitHub Actions if still active; do not initiate another build.


## 2026-12-22 — Mainline consolidation and APK-trigger guard

- [x] Confirm the Adhkar shelf system-Back handler is already present on main; it traverses subgroup/list levels and restores Daily Plan V2 or Prayer sessions to their owning screen. No branch transplant was needed.
- [x] Review the current Quran single/multi text-share and image-template flows in the existing QuranReaderScreen.kt; keep the current implementation in place and do not duplicate it.
- [x] Complete the source-only multi-ayah text-share attachment path and persisted 3D depth control as recorded above.
- [x] Change the APK workflow so push events cannot assemble an APK by default. An APK job now runs only through explicit workflow_dispatch or a commit message containing [build-apk].
- [ ] Device acceptance remains open for Adhkar Back, Quran text/image sharing, attachment combinations, media playback, and 3D appearance. No device acceptance is inferred from source inspection or CI.
- [ ] Continue the remaining V2 Create/View/progress/calendar defects from the existing backlog; do not open a side branch and do not build unless explicitly requested.

**Unrequested automatic workflow incident:** push commit a3eddb5b6b7d1469c7b84304aa5715178941b044 triggered run 50990918887 before the workflow guard was added. It completed successfully and uploaded artifact 17518489606. This was an automatic repository workflow, not a requested build. The new guard prevents future source pushes from doing this by default.


- Workflow-guard verification: push run 50992952187 for guard commit 8c203d6b81ddf50c4ea8e4d39df9c2ac8b73bf3e completed with conclusion `skipped`; no APK job ran from the guard change. The separate Android Verification and Release Candidate workflow was also skipped for that commit.


## 2026-12-22 — Quran player placement and 3D depth follow-up (main)
- [x] Make the existing Quran media player persistent by default when the verified Quran text package is loaded.
- [x] Place the player directly below the reading surface and above the page footer in both reader layouts; let the ayah list consume only remaining height.
- [x] Keep play/pause, stop, seek, volume increase/decrease, searchable reciter selection, and offline-surah library in the same player.
- [x] Add subtle perspective/depth layering to existing Quran page/text/navigation/footer/player cards without creating parallel UI or new files.
- [x] Synchronize player state after audio-focus loss and detach MediaPlayer listeners during release.
- [x] Confirm the source push triggered no APK build: run 50996340126 and workflow run 50996340271 both concluded `skipped` (all four Android workflow jobs skipped).
- [ ] Device acceptance: verify player position on phone/tablet, reciter search, playback/pause/stop/seek/volume, offline playback, audio-focus interruption, and visual 3D depth/toggles. No APK, tests, emulator, or runtime verification was performed in this pass.


## 2026-12-22 — Daily Plan V2 Quran target selection repair (main)
- [x] Replace popup-based Surah/Juz/Hizb selection nested inside the editor dialog with an inline selector so option taps stay within the same dialog.
- [x] Add Surah search by name/number and safe fallback labels for incomplete name maps.
- [x] Remove unsafe `getValue(number)` and the brittle all-114-keys equality gate.
- [x] Move offline Quran package loading and target page-range resolution off the UI thread; guard against repeated taps while resolving.
- [ ] Runtime acceptance: add one-time and routine Surah, Juz, Hizb, and page-range items; verify save, display, open-at-first-page, return-to-plan, and no app closure/flicker. No build/tests/emulator/device run in this source-only pass.


## 2026-12-22 — Daily Plan V2 Quran authoring acceptance (OPEN)
- [x] Audit and retain the existing routine/non-routine authoring flow; no rewrite from scratch.
- [x] Preserve daily, weekly (weekday selection), monthly (day selection), yearly recurrence, and the existing optional time field.
- [x] Make the time-picker action explicit and repair the Compose selector padding import on `main`.
- [ ] Verify both add paths are visible and usable in the actual V2 screen; save/read back one-time and routine Surah/Juz/Hizb/page-range entries; verify each recurrence and time across dates; open the Quran at the expected location and return to the same plan date. No task is closed before exact-head CI and device acceptance.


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


## Quran reader visual closure — 2026-12-22

- [x] Remove the empty screen-positioned Surah plaque and replace it with QVP-native framing of the original printed Surah headings.
- [x] Add an independent saved enable/disable control for the Surah heading frame.
- [ ] Device review of native frame appearance across pages with one or multiple Surah headings; refine only if the real rendered output needs it.
- [ ] Review existing alternate page-border styles against the approved artwork before treating them as production-quality options.
- Footer's three-card composition remains unchanged.


## 2026-12-23 — Daily Plan V2 Adhkar groups, rules, and reset lifecycle (ACTIVE)

**Baseline verified on `main` at `2da9863f15757180f71253a118ac273346bbb82a`.** Continue the existing V2 implementation; no rewrite.

### Accepted behavior
- Add and manage multiple user-owned Adhkar groups and multiple canonical or personal adhkar in each group.
- A dhikr may be placed in more than one group. Preserve one canonical content record and stable placement/context identities; do not duplicate encyclopedia content.
- Render every group and dhikr using the same ordinary Adhkar reader/card experience, including full Arabic text, count controls, progress, and full-screen reading.
- Keep the original/source count separate from the effective target. Ijtihadi rules modify the target only; they never rewrite completed repetitions or historical progress.
- Rule precedence: general rule → group rule → per-dhikr/per-placement override. A more specific rule wins; retain the original source count and allow reset/revert of overrides.
- Group scheduling supports one-time and recurring appearances (daily/selected weekdays/month days/yearly), optional time, and the applicable morning/evening/throughout-day placement.
- Progress is retained when leaving/reopening the plan. A new scheduled occurrence gets a fresh occurrence counter while prior progress remains in history. Completing a session resets only its active presentation/session counter as explicitly configured; it does not erase the date ledger or lifetime/history totals.
- Operational-day boundary follows the existing user preference (midnight, Fajr, or Maghrib mode); do not introduce a second day-boundary engine.
- Preserve closed-day immutability, V1 historical records, stable package/signing identity, and existing Mushaf UI.

### Closed implementation batches
1. **Group and progress identity foundation (FIRST):** inspect existing group tree and V2 rule/progress wiring; add group membership/placement to V2 authoring; ensure the same canonical dhikr can appear in separate group contexts without sharing an unintended counter. Provide backward-compatible readback for existing date-scoped progress keys.
2. **Group authoring and ordinary reader parity:** create/rename/reorder/hide groups; add existing V11 placements or personal adhkar; reorder members; reuse the ordinary Adhkar card/reader component and keep the plan date/return path.
3. **Ijtihadi target rules:** general, group, and per-placement/dhikr rules; explicit precedence and source/effective target display; target-only recalculation; preserve completed count on target changes.
4. **Scheduling and occurrence lifecycle:** one-time/daily/weekly/monthly/yearly, optional time, morning/evening/custom timing; occurrence identity and fresh counters without deleting earlier progress; day-boundary integration.
5. **Progress, calendar, and closure:** partial completion, undo, session completion, next occurrence, historical read-only view, daily summaries and calendar consistency.
6. **Closed acceptance review:** source review and exact-head quality checks where appropriate; then stop for user APK request and device testing. No APK is built or workflow dispatched by the assistant.

### Exit criteria
- Add multiple groups and multiple adhkar; add one canonical dhikr to two groups and verify separate placement/count contexts.
- Confirm the ordinary reader design and full-width layout are reused.
- Change a target while partially complete; completed count remains unchanged and remaining count recalculates correctly.
- Leave/reopen, cross a scheduled occurrence and operational-day boundary; old progress remains readable and the new occurrence starts correctly.
- Complete/close a day; historical data remains immutable and V1 data remains untouched.
- No APK/build unless the user explicitly requests an APK for testing.

Current execution point: Group-context foundation is merged into `main`; the latest integrated source/test commit is `5e360dd`. V2 Adhkar authoring selects existing user groups; the same V11 placement may exist in multiple groups; card and full-screen reader counters use isolated group contexts; V11 canonical records are persisted as group membership; plan shortcuts and items follow saved group/member ordering. The existing group manager now has long-press drag handles for reordering root/subgroups and adhkar membership; arrow-only ordering controls were removed. Open V2 projections now resolve Adhkar targets from the existing ijtihadi engine, including global/source hierarchy, user-group scopes, and placement overrides; this recalculates targets only and leaves date/context progress ledgers untouched. Date/context occurrence lifecycle is now source-coded: partial sessions resume active counters, full completion resets only active presentation counters, already-complete sessions are reconciled on reopen, cumulative date totals remain, and new dates start fresh. Calendar preview, immutable day-close scoring, and completed-reminder suppression now consume contextual cumulative totals and the same resolved ijtihadi target. Next: source-level review of the integrated changes, then exact-head CI/device acceptance and any remaining calendar/progress defects. No tests, Android compilation, lint, device checks, or APK build have been performed.


## 2026-12-23 — Adhkar recurrence and progress lifecycle source checkpoint

- Recurrence projection is already present for one-time, daily, selected weekdays, monthly selected dates, and yearly dates.
- Progress is isolated by selected operational date and, for user-created groups, by group context. A new due date starts a fresh active counter without overwriting previous dates.
- Completing a session resets active display counters only; date totals and replay-protection history remain. Closed dates reject mutations.
- Remaining closure gates: review notification delivery for optional scheduledAt, inspect recurrence/calendar behavior in the running app, and complete user/device acceptance. Do not create a parallel recurrence or operational-day engine.


## 2026-12-23 — Reminder completion context correction

- V2 Adhkar reminder suppression now checks the item's group-scoped progress context, consistent with its displayed counter.
- Added test source for cross-group isolation and completion behavior. Not run; runtime/device acceptance remains open.


## 2026-12-23 — App experience redesign Phase 0 closed

- Product decisions remain locked: Home has four first-class destinations; Daily Plan is the unified day dashboard; Adhkar is a full replacement of the legacy browse/read experience.
- Read-only route/state/data audit completed against `main` @ `92585c8f9c53e86ec5700e03ffd6998825ea3892`.
- State ownership, back behavior, notification and Prayer handoffs, global-vs-plan counter invariants, user-group V2 protection, performance candidates and pre-migration regression checklist are recorded in `docs/APP_EXPERIENCE_STATE_DATA_AUDIT_2026-12-23.md`.
- Phase 0 is closed. No Kotlin source changes, tests, build, APK, emulator or device run occurred in this audit.
- Next: controlled implementation-readiness review, then introduce the typed navigation/launch context and global/Daily Plan counter adapters with focused tests. Do not redirect live entry points until those contracts are covered.
- Build remains prohibited unless the user explicitly requests it; the latest recorded APK artifact remains Build 21.


## 2026-12-23 — First Adhkar launch-contract implementation checkpoint

- [x] Add typed core-domain Adhkar launch/return request with ordered placement identity, canonical mapping, target overrides, origin and captured date/context.
- [x] Add separate global-placement and Daily Plan date/context session gateway adapters; preserve existing storage keys and date-wide null-context behavior.
- [x] Capture the typed request from existing Daily Plan task and notification entry points without replacing the legacy reader route.
- [x] Preserve collection identity, exact plan date, optional group context, placement-level targets and focused placement in the request; validate that notification return dates match the launched date.
- [x] Add JVM and instrumentation regression test source for request validation, ledger isolation, context separation and closed-date mutation rejection.
- [ ] Run focused tests and compile after explicit authorization; no tests/build were run in this checkpoint.
- [x] Extend Daily Plan callback with stable group ID, actual progress-context ID, all projected task IDs and a return anchor; split mixed-context batches to preserve counter isolation.
- [ ] Connect the captured return anchor to actual dashboard scroll restoration once the dashboard exposes a stable scroll-state owner.
- [ ] Integrate Prayer and Home launch origins, then replace the legacy Adhkar reader/landing and move to the approved four-destination navigation.
- No APK, emulator or device work is part of this stage. The latest recorded APK artifact remains Build 21.


### 2026-12-23 — Grouped Daily Plan handoff closed

- [x] Distinguish user-group identity from progress-context identity at the dashboard boundary.
- [x] Preserve all projected task IDs for multi-item group launches and a singular task ID for one-item launches.
- [x] Capture the group and first task anchor in the return token; no scroll offset is fabricated.
- [x] Keep mixed progress contexts in separate launch batches.
- [ ] Wire return-token restoration to a dashboard-owned scroll state.
- [x] Route active Daily Plan session reads/writes through the typed gateway while preserving presentation-only reset and cumulative totals.
- [ ] Run focused tests/compile only after explicit authorization. No build/APK/emulator/device run.


### 2026-12-23 — Daily Plan gateway integration closed

- [x] Instantiate the Daily Plan session adapter from the captured launch request.
- [x] Route active session count reads and writes through the adapter using the captured date/context.
- [x] Preserve presentation-only reset semantics (active count cleared, cumulative total retained) and existing full-session reset behavior.
- [x] Clear the gateway on all reader exits; retain direct-store fallback for legacy flows without a typed request.
- [ ] Connect ordinary global-placement counter reads/writes to the same session abstraction.
- [ ] Build the replacement Adhkar reader on this contract; keep current visible route until validation.
- No tests/build/APK/emulator/device run.


### 2026-12-23 — Global gateway integration closed

- [x] Global placement counts are initialized through the global gateway.
- [x] Standard reader mutations, completion undo and focus-mode counter writes use the gateway.
- [x] Preserve legacy placement storage keys and existing widget/analytics side effects.
- [x] Add global gateway mutation test source; not run.
- [ ] Build the new Adhkar reader UI on the unified session contract and migrate entry points only after validation.
- No tests/build/APK/emulator/device run.


### Adhkar experience replacement — active

- [x] First visual pass on the active dhikr card: matte layered surface, restrained gold border, clearer title hierarchy; existing interaction callbacks retained.
- [ ] Complete the redesigned reading layout for phone/tablet and light/dark modes.
- [ ] Verify all entry points (home, Daily Plan, prayer/reminder) use the typed launch contract and return to the originating group/item.
- [ ] Validate counter/session behavior and remove remaining legacy presentation only after acceptance.
- Validation status: source-only change; no build/tests/APK/emulator run.


### Adhkar experience replacement — visual pass 2 (2026-12-23)

- [x] Place Arabic dhikr text, basmala, and source reference inside a dedicated inset matte reading surface.
- [x] Align the reader summary header with the matte palette and restrained edge treatment.
- [ ] Finish responsive phone/tablet and light/dark refinement.
- [ ] Complete Home, Prayer, notification and Daily Plan typed handoffs/return restoration before retiring the legacy route.
- [ ] Run approved source/build/device acceptance only when explicitly requested; no APK is authorized in this pass.
- Source commits: `4c16f47c4699c4ddc7688b6ce5b7c7ef46cd6e95`, `0ec666bec54b79551463f1c1e923a7232e6e820f`.


### Adhkar experience replacement — responsive layout pass (2026-12-23)

- [x] Move favorite/note/management actions out of the title row to protect title space on narrow phones.
- [x] Adapt reader progress metrics to a compact two-row layout below 390 dp and a three-column layout on wider screens.
- [x] Preserve existing interactions and counter/session callbacks.
- [ ] Complete real-device light/dark and tablet acceptance after authorization.
- [ ] Finish remaining origin handoffs and return restoration before retiring legacy presentation.
- Source commits: `51619f08910603ad90865216f0bbf390dde3d995`, `56a4ed4f8bdfff4ca7dca17b2f3cdff052e9bd20`.
- No compilation, tests, APK, emulator or device validation in this pass.


### Adhkar experience replacement — landing visual alignment (2026-12-23)

- [x] Align the groups landing hero with the matte surface system and restrained accent edge.
- [x] Reduce excess card elevation without removing the established card hierarchy.
- [x] Preserve collection, subgroup, favorites and reorder behavior.
- [ ] Verify light/dark contrast and tablet presentation on device after authorization.
- Source commit: `e0ad9a0456978af91dbe777d48492bf4778bb2d2`.
- No build/tests/APK/emulator/device validation.

### Adhkar source-count visibility — 2026-12-23

- [x] Keep the source/default repetition count visible in the ordinary collapsed card, even while virtue/source details are folded.
- [x] Label it separately from the effective target and personal progress; display “غير محدد” when the source has no default count.
- [x] Keep this presentation-only; do not rewrite V11, target rules, overrides, or progress.
- [ ] Continue Home/Prayer typed launch handoffs and return-state restoration review.
- Source commit: `b710d7fc908140004958b6e75c60e25522635bee`.
- No tests, compilation, APK, emulator, or device validation.

### Prayer-to-Adhkar typed handoff — 2026-12-23

- [x] Capture Prayer post-prayer Adhkar as a typed `PRAYER_POST_PRAYER` launch with ordered placements and canonical IDs.
- [x] Keep Prayer on the existing global-placement counter ledger; preserve the resolved target snapshot without entering Daily Plan progress.
- [x] Restore Prayer from both toolbar Back and system Back, clearing the temporary handoff state.
- [ ] Route Home morning/evening/favorites shortcuts and general Adhkar landing through the typed contract where appropriate.
- [ ] Connect measured return restoration for origin list/group/item/scroll position before retiring legacy browse presentation.
- Source commit: `80e8ec8b1e3382e43b377798cc3fcfab2b4b4c31`.
- Source-level inspection only; no tests, compilation, APK, emulator, or device validation.

### Home and Adhkar landing typed navigation — 2026-12-23

- [x] Route Home morning, evening, after-prayer, and favorites shortcuts through the shared typed launch contract.
- [x] Route Adhkar landing collection/all-items/subgroup/favorites/user-group selections through `ADHKAR_LANDING`.
- [x] Capture canonical mapping, ordered placements, effective target snapshot, group identity, and the global placement counter mode without merging progress ledgers.
- [x] Honor Home/Adhkar return destinations from toolbar Back and system Back.
- [x] Restore the Adhkar landing list index and pixel offset after returning from its reader.
- [ ] Extend stable return-state restoration to other Adhkar drawer/collection navigation paths, then complete the old-reader replacement review.
- Source commits: `130ca23667c25286cf701f9790a4d6734225ee12`, `eec2dc0ac137846a00c84f673e06fb2baefb4ae6`.
- Source-level verification only; no tests, compilation, APK, emulator, or device validation.

### Prayer system-Back handoff cleanup — 2026-12-23

- [x] Clear the typed Prayer launch request and active session gateway on Android system Back, matching the toolbar Back path.
- [x] Confirm Home morning/evening/after-prayer/favorites shortcuts and Adhkar landing collection/favorites/user-group/subgroup entries already use the typed global-placement launch helper.
- [ ] Continue validating restoration and legacy reader responsibilities before retiring the old presentation.
- Source commit: `5071abf885b8923ae0db5910e20e7c83ceae7ca9`.
- No tests, compilation, APK, emulator, or device validation.

### Folded source repetition metadata — 2026-12-23

- [x] Keep source default count visible while virtue/source details are folded.
- [x] Also expose recorded ijtihadi count, source repetition description, and editorial-review warning in the compact folded summary.
- [x] Keep this informational only; do not apply it automatically over a user's selected target or alter counter progress.
- [ ] Continue the DhikrCard behavior audit and replace the legacy card presentation only after all existing actions are covered.
- Source commit: `c25a4212c67cb5b9242df0436314304f72b04e92`.
- No tests, compilation, APK, emulator, or device validation.

### Daily Plan effective-target fallback — 2026-12-23

- [x] Preserve explicit targets supplied by Daily Plan tasks.
- [x] When a task omits its target, resolve the active effective default (category/subgroup and ijtihadi rules) instead of falling back to the raw package initial value.
- [x] Use the same fallback in the session summary and individual reader card.
- [ ] Continue the DhikrCard behavior audit before retiring the legacy card presentation.
- Source commit: `5eb9694e98fc9b796948768167bd2857b5a3c031`.
- No tests, compilation, APK, emulator, or device validation.

### Folded source repetition options — 2026-12-23

- [x] Keep source-provided selectable repetition options visible in the folded card summary, distinct from the active personal target.
- Source commit: `2814679d5dafa988d2fc4125f27dd1fa69db5dd4`.
- No tests, compilation, APK, emulator, or device validation.


## 2026-12-23 — Adhkar navigation and landing repair

- Replaced the weak collection list with a distinct raised-card landing layout; collection title opens the complete collection in the redesigned reader, while the separate chevron expands only its subgroups.
- Removed the redundant standalone “عرض المجموعة” action.
- Fixed all five remaining legacy level-1 routes: home shortcuts and curtain category actions now open the redesigned reader directly; no `adhkarBrowseLevel = 1` route remains.
- Normalized landing transitions for collections, subgroups, favorites, and personal groups through the existing collection-change handling; typed launch/session and V11 data contracts remain in place.
- Removed the obsolete `open_leaf_groups_directly` setting path, which no longer controlled any valid route.
- Source commits: `29b8293`, `b8c07bc`, `7d07ce9`, `5691a98`, `bb9de98`.
- Build 24 is the next APK validation gate. No emulator or device validation is claimed.


## 2026-12-23 — Adhkar card UI refinement

- [x] Compact unified card header with group name, per-group sequence, recorded title, completion state, and management actions.
- [x] Fold source defaults and repetition statement into expandable virtue/source details.
- [x] Make target number the chooser entry point; distinguish source, ijtihadi, source options, and custom target while keeping progress/reset separate.
- [x] Reduce excess horizontal/vertical padding and retain content-driven card sizing.
- [x] Reuse the existing Appearance palette and individual color controls consistently across adhkar cards.
- [ ] Runtime/device acceptance remains intentionally pending; no build or tests were requested in this source-only pass.

- Follow-up safeguard: the target chooser is enabled only on cards whose existing route owns target edits; Daily Plan cards continue to use their established plan-target editor, avoiding a no-op selection path.


### Cross-screen drag-and-drop ordering — 2026-12-23

- [x] Real long-press drag/drop for top-level Adhkar collections and source subgroups on the redesigned landing.
- [x] Real drag/drop for user-owned root and subgroup order on the landing and in Daily Plan group shortcuts, persisted to the canonical group tree.
- [x] Keep group-member ordering consistent across the group manager, user-group reader, and Daily Plan group sessions; reject drops across different owning groups.
- [x] Preserve the existing side-curtain and standard reader drag ordering; repair custom-group reader persistence to write to the owning group order.
- [x] Add drag ordering to the personal Adhkar library, preserving non-visible records when search is active.
- [x] Reuse existing stores and models; no new route, schema, dependency, or migration.
- [ ] Runtime acceptance on phone and tablet remains pending. No tests, compilation, APK, emulator, or device validation were run in this pass.

- Follow-up: normalized drop insertion semantics across group manager, reader, personal library, and Daily Plan group chips. Main head: `c9ca1de4ad0be3ea11f0ee8e40706bd5f015a39e`; 9 existing paths changed, no new path or branch.

- Final interaction cleanup: removed the old up/down arrow reorder commands; drag handles are the reorder interaction. Source head reviewed: `d56bd45cd4ebd65145e5c324c4ed6237e508bcf9` (10 existing files changed; no new paths).

- [x] Add direct drag/drop for Adhkar task items in Daily Plan, with same-section and same-origin validation and closed-date protection.
- [x] Add direct drag/drop for individual Dhikr members within their user-defined group in Daily Plan; persist to the shared group tree.
- [x] Remove Adhkar up/down arrow ordering controls; keep unrelated Quran/prayer controls unchanged.
- [ ] Runtime acceptance remains pending; no tests, compilation, APK, emulator, or device validation were run.

### Daily Plan correction pass — 2026-12-24

- [x] Remove the two dash marks from Adhkar completion state; place a state-colored dot before the completion label.
- [x] Increase Adhkar card accent visibility and remove outer card shadow.
- [x] Remove nested Daily Plan task-card shadows and strengthen axis-specific fills/borders.
- [x] Resolve Surah names from the installed Mushaf metadata in the Quran editor.
- [x] Resolve Juz/Hizb opening references from installed Hafs ayah metadata and display them in Quran task cards.
- [x] Add drag/drop ordering for multiple Quran items inside the same routine/scheduled rule.
- [ ] Add drag/drop ordering for single-item Quran peer rules and user-defined prayer goals.
- [ ] Audit Daily Plan creation, editing, deletion, progress persistence, reset/closure, and calendar projections end-to-end.
- [ ] Complete visual identity across Adhkar/Quran/Prayer cards and confirm drag/drop runtime behavior on phone/tablet.
- No build, tests, APK, emulator, or device validation in this source-only pass.
- [x] Add drag/drop ordering across Quran peer rules in the same placement/origin, while retaining within-rule item ordering.
- [x] Show installed Mushaf start references in the selected Juz/Hizb controls, not only in the list.
- [x] Add drag/drop ordering for user-authored prayer-goal peer rules; built-in prayer rows and date overrides remain protected.


### Daily Plan performance — remaining work
- [x] Memoize projected section filtering by section, selected axis, and visible prayer IDs.
- [x] Pre-index drag/reorder peer collections and target lookup once per section instead of rescanning for each rendered card.
- [ ] Convert the large dashboard content to lazy composition without breaking drag/drop coordinates, hierarchy, or scroll behavior.
- [ ] Trace selected Adhkar groups through persistence and date projection; ensure every applicable selected group appears without merging distinct progress contexts.
- [ ] Verify Android build and targeted Daily Plan regression tests; do not treat source edits as runtime validation.

### Daily Plan performance and missing groups — updated
- [x] Cache dashboard presentation and repeated group/count calculations during recomposition.
- [x] Resolve applicable recurring and scheduled rules once per date projection instead of filtering them repeatedly.
- [x] Allow the same V11 source placement in distinct user groups, while preventing duplicates inside one group; add regression coverage.
- [ ] Convert the full dashboard scroll surface to lazy composition without breaking nested card layout, drag/drop coordinates, or tablet behavior.
- [ ] Run Android verification and the new instrumentation regression test; current workflow push conditions skip verification unless explicitly triggered.
- [ ] Validate the missing-group case against a real saved plan and device state before closing the issue.

## Daily Plan — V11 source availability (2026-12-24)

- [x] Diagnose why the Adhkar group editor reported that V11 was unavailable.
- [x] Bootstrap the bundled V11 JSON into the local content repository when no V11 package is installed or staged.
- [ ] Run Android verification and test the first-use path on a fresh install/device.
- [ ] Confirm the editor lists the complete V11 placements and can save a new group membership.

### Canonical Adhkar group links in Daily Plan — 2026-12-24
- [x] Add plan-authoring modes to link an existing group or create a named composite group from selected existing groups, then save the plan link without copying Dhikr members.
- [x] Store the group's plan link as one normal V2 Adhkar rule item; date, placement, time, recurrence, and active-until remain independent schedule metadata.
- [x] Support editing a group link while preserving its recurrence and active range.
- [x] Replace the three old Daily Plan Adhkar presentations with explicit canonical group links; retain legacy rule/progress data without rewriting it.
- [x] Resolve linked groups recursively and de-duplicate multiple placements by canonical Dhikr ID.
- [x] Add instrumentation/domain regression coverage for group link persistence, editing, and canonical de-duplication.
- [x] Add regression coverage that new group links do not rewrite existing legacy rules, progress ledgers, or frozen closure snapshots.
- [ ] Run core-domain and Android verification; inspect any compile/test failures before declaring complete.
- [ ] Verify a real existing plan with legacy Adhkar items, a new composite group, repeated schedules, counters, and return navigation on phone/tablet. No APK until explicitly requested.


## Current verification gate — 2026-12-24

- Fixed the focus-mode counter `SuspiciousIndentation` lint error in commit `c779f8c`.
- The `[fix]` push did not satisfy the verification workflow condition; dispatch a `[verify]`-tagged source/docs commit to run Kotlin, tests, Android test compilation and lint on current `main`.
- APK and emulator jobs must remain skipped until the user explicitly requests an APK.


## Unified Adhkar drag-and-drop — 2026-12-24

- [x] Consolidate Adhkar drag gesture lifecycle into `UnifiedAdhkarDragHandle`.
- [x] Migrate landing collections/groups, group tree and members, reader, drawer categories/subgroups, and matrix headers/members.
- [x] Apply shared same-scope and block-order policies; retain existing persistence formats and reject invalid cross-owner moves.
- [x] Verify source audit: no separate long-press drag detector remains in the migrated Adhkar surfaces.
- [x] GitHub verification run `51584039664` passed unit tests, Android test compilation, Kotlin compilation, and Lint on `main` commit `8177185`.
- [ ] Physical device acceptance: drag/reorder, nested groups, edge auto-scroll, cancellation, save/reopen persistence, and hidden-item order preservation.
- APK and emulator remain off until explicitly requested.


## 2026-12-24 — Shading audit: root background and conditional overlays

- P0: isolate MainActivity's root auroraBackground routing. Default Emerald Sanctuary currently enters the Aurora radial-gradient fallback even though the function's own comment excludes Emerald screens.
- P1: review Adhkar landing's explicit 4–7dp elevations, shared glass coupling/minimum shadows, and alpha-gradient fills.
- P2: review Daily Plan editor 5–8dp shadow / 1–3dp tonal surfaces and Prayer routine translucent inset surfaces. Modal scrims are expected only while dialogs/drawers/sheets are open.
- P3: compare device screenshots with HarmonyOS display filters/system overlays disabled; no source evidence yet of app-wide Window dimAmount or full-screen floating-bubble dimming.
- Release gate: diagnose persistent full-screen haze separately from card halos, inner tint, and modal-only dimming. See docs/architecture/CROSS_SCREEN_SHADING_AUDIT.md.

## Active work — 2026-12-24

- Cross-screen shading: first shared fixes committed on `main` (Emerald root background isolation; shared glass shadow opt-in defaults to zero). Continue auditing gradients, Material tonal overlays, screen-local elevation and transient state overlays.
- Repository cleanup: inventory all tracked files and references; remove only files proven unreachable from runtime, tests, resources, build scripts, CI, migration and documentation. Preserve historical archives and source evidence.
- Acceptance: compile/tests/CI before reporting code completion; no APK/emulator unless explicitly requested.


## Active work update — 2026-12-24

- Shading remediation pass 2: root backgrounds no longer paint full-screen radial haze; shared glass primitives use opaque fills and zero default drop shadow; active Adhkar, Daily Plan, Prayer and app-shell surfaces have translucent fills and explicit elevations removed. Preserve borders, semantic selection states, counters, drag targets, custom backgrounds and image protection overlays.
- Safe cleanup: removed six proven-unreachable private composables from `MainActivity.kt` and two imports. Whole-file deletion remains gated on reference, manifest/resource, test, Gradle and CI proof; preserve migration and archive inputs.
- Next gate: no-APK Gradle unit tests, Kotlin/test compilation and lint. No emulator or APK unless explicitly requested.


- Final shading sweep includes Quran study/download/recitation surfaces and Widget Studio. Explicit widget appearance controls and Quran page presentation remain intact.
- File cleanup gate: no entire source file has yet been proven unreachable. Preserve active V2 route, migration payload/mapper, tests, assets and archives; remove only after repository-wide reference and build-input validation.


## 2026-12-24 — Shading remediation and safe cleanup closeout candidate

- [x] Remove full-screen Aurora haze from shared background fallback and prevent route-level Prayer/Quran fallback from reintroducing it.
- [x] Make shared Glass fills opaque and default shadow elevation zero; remove accidental drop/tonal elevation and translucent panel fills across Adhkar, Daily Plan, Prayer, Quran utility dialogs, app shell and Widget Studio.
- [x] Preserve semantic selection, borders, Mushaf page/frame, custom image backgrounds, widget appearance controls and modal-only scrims.
- [x] Remove six unreachable private MainActivity composables and their obsolete imports.
- [x] Complete whole-file reachability review; no entire source file was proven safe to delete. Preserve migration payloads/mappers, active route files, resources, test fixtures, CI/build inputs and archives.
- [ ] Run exact-head no-APK Kotlin/unit-test/Android test compilation/lint verification. No emulator or APK unless explicitly requested.


## Shading remediation — final source sweep 2026-12-24

- [x] Shared Glass fills are opaque and drop shadow is explicit opt-in only.
- [x] Shared icon tiles use opaque theme-surface/accent blends; all three call sites pass the correct base surface.
- [x] Daily Plan accent bar no longer uses translucent fill.
- [x] Remove six unreachable private MainActivity composables and obsolete imports.
- [x] Keep active V2 dashboard, migration payload/mapper/tests, resources and archive evidence protected; no whole-file candidate passed the safe deletion proof.
- [x] Exact-head no-APK Kotlin/unit-test/Android test compilation/lint verification (passed on tested code head `7c899d9`).
- [ ] User visual acceptance on Huawei MatePad and phone. No APK/emulator unless explicitly requested.


## Final root and Daily Plan pass — 2026-12-24

- [x] Remove the residual Home dashboard ambient gradient from non-Emerald themes.
- [x] Replace Daily Plan section/task alpha fills with opaque theme-surface/accent blends.
- [x] Keep progress tracks, selection states, user image protection, Quran page visuals and modal-only scrims as intentional state/feature treatments.
- [x] Exact-head no-APK Kotlin/unit-test/Android test compilation/lint verification (passed on tested code head `7c899d9`).
- [ ] Visual acceptance on target tablet and phone remains pending; no APK or emulator requested.



## 2026-12-24 — Focus counter and bubble cleanup

- [x] Replace the focused-reading circular counter's shaded-looking gradient center with a solid accent fill without changing count/progress behavior.
- [x] Remove in-app orb, bubble-chain and outside-app bubble drop shadows/elevation while retaining highlights, gradients, opacity and interaction behavior.
- [ ] Run exact-head no-APK unit tests, Kotlin/Android test compilation and lint.
- [ ] Visual acceptance on Huawei MatePad and phone remains pending; no APK/emulator unless explicitly requested.

## 2026-12-24 — Remaining Daily Plan shading pass

- [x] Make Daily Plan launch hero badge, empty prompt, calendar row and action cards opaque; preserve highlighted action state using border treatment.
- [x] Remove redundant zero-elevation shadow modifier from shared AdhkarReadingCard.
- [x] Confirm Prayer dashboard, Widget Studio and Daily Plan dashboard have no direct nonzero drop-shadow/elevation declarations in reviewed files.
- [x] Preserve intentional Quran 3D card/page elevations and semantic selection/progress treatments.
- [ ] Run exact-head no-APK verification for the latest commits.
- [ ] Device visual acceptance remains pending; no APK/emulator unless explicitly requested.


## 2026-12-24 — Cross-screen surface alpha root-cause fix

- Found the remaining shared cause of the shading/bleed-through effect: `MainActivity` assigned an alpha-bearing `glassSurface` directly to the global theme palette. Any ordinary Compose surface using `palette.surface` could therefore reveal content beneath it, making unrelated cards and screens look shaded even when they had no shadow modifier.
- The global palette now receives the pre-composited opaque `effectiveGlassSurface`. Saved glass opacity remains meaningful as an opaque color blend, while dedicated Glass components continue receiving the configured opacity/glow treatment. No feature settings or interactions were removed.
- This addresses the confirmed app-wide alpha leak; remaining local semantic tints and intentional Quran page depth are preserved. Device visual acceptance is still required to rule out platform/display-specific effects.
- No APK or emulator run. Exact-head no-APK verification required.


## Exact-head verification trigger — 2026-12-24

- [x] Cross-screen palette surface alpha leak fixed by compositing the configured glass surface against the app background before assigning it to the shared palette.
- [ ] Verify this exact `main` head with Kotlin/unit tests, Android test compilation and lint only. APK packaging and emulator jobs remain disabled.
- [ ] Huawei MatePad and phone visual acceptance remains pending.


## 2026-12-24 — My Appointments implementation

- [x] Use the existing V2 rule store and appointment management screen; do not introduce a parallel scheduler.
- [x] Show one-time dates and active date ranges in appointment details.
- [x] Fix pause/delete for future one-time appointments using their effective date for closure locking.
- [x] Preserve library content and progress when deleting a schedule.
- [ ] Extract shared operational-date resolution from the legacy dashboard source before deleting that old source file; it is still imported by the active V2 route.
- [ ] Run exact-head no-APK unit tests, Kotlin compilation, Android test compilation and lint. No APK/emulator unless explicitly requested.


## Verification trigger — 2026-12-24

- [ ] Verify the My Appointments future-date mutation fix and schedule detail UI on this exact `main` head using unit tests, Kotlin compilation, Android test compilation and lint only. No APK packaging or emulator run.


## 2026-12-24 — Legacy-path retirement, safe step
- [x] Move shared operational-day date resolution out of `DailyPlanDashboardScreen.kt` into `DailyPlanOperationalDate.kt` without changing its API or behavior.
- [ ] Audit every remaining top-level declaration in the legacy dashboard file against all production and test call sites.
- [ ] Retire only the confirmed-dead UI path; preserve any shared logic until migrated and verified.
- [ ] Complete exact-head Kotlin, test-compilation, and lint verification before marking this milestone complete.
- Constraint: no APK build and no emulator unless explicitly requested.


## 2026-12-24 — Appointment boundary compile repair
- Fixed the V2 screen/content ownership boundary: appointment visibility is now passed into the content composable with an explicit state callback, and mutations request a parent refresh through the existing retry callback.
- Fixed nullable `activeUntil` cross-module smart-cast usage in appointment projection.
- CI on the preceding refactor commit exposed these compile errors; exact-head no-APK verification is required before considering this repair validated.


## 2026-12-24 — Appointment refresh lifecycle
- Added the parent's appointment revision token to the V2 content boundary so successful pause/delete operations reload the persisted appointment bundle even when the date projection compares equal.
- Verification must target the latest main head; earlier queued runs are superseded by subsequent commits.


## 2026-12-25 — Daily Plan Adhkar group cards

- [x] Isolate external Quran-source publishing from Adhkar-only commits; retain manual workflow dispatch and trigger automatic collection only when the Quran package builder changes.
- [x] Replace inline group links with independent Adhkar group progress cards while preserving each group's progress context and drag order.
- [ ] Run exact-head no-APK Kotlin/unit-test/Android test compilation/lint verification.
- [ ] Visual acceptance on phone and Huawei MatePad remains pending. No APK or emulator unless explicitly requested.


## 2026-12-25 — Appointment source preservation
- [x] Carry the actual rule origin into appointment entries and reuse it when opening the editor.
- [ ] Run exact-head no-APK Kotlin/unit-test/Android test compilation/lint verification.
- [ ] Complete phone/tablet visual acceptance for Adhkar group cards and the appointments center.
- Constraint: no APK build and no emulator unless explicitly requested.


## 2026-12-25 — Daily Adhkar progress integrity
- [x] Align group card targets, reader target overrides and ijtihadi group rules.
- [x] Prevent group summaries from reading another context's unscoped counters.
- [x] Preserve cumulative daily totals when manually resetting an in-plan counter.
- [x] Reset only the completed session's active counters; isolate unscoped sessions by their member IDs.
- [x] Preserve date-keyed previous-day progress and archive cumulative/active ledgers at closure.
- [x] Exact-head no-APK Kotlin/unit-test/Android test compilation/lint verification (passed on tested code head `7c899d9`).
- [ ] Phone/tablet visual acceptance remains pending. No APK or emulator unless explicitly requested.

## Daily Adhkar — next presentation increment (2026-12-25)
- [x] Clarify schedule editor labels without changing once/daily/weekly/monthly/yearly recurrence behavior.
- [ ] Complete responsive review of the adhkar landing, reader, and linked-group cards on narrow phones and tablets.
- [ ] Validate group opening, deduplication, counters, and per-group progress in the daily-plan display.
- [ ] Keep editorial text unchanged until each wording/source claim is reviewed; distinguish verified content from proposed material.
- [x] Keep long subgroup and saved-group names readable on narrow phones (two-line ellipsis; count and reorder controls retained).


## Adhkar experience — responsive reader and source integrity (2026-12-25)
- [x] Add a narrow-phone reader-header arrangement without removing management or reorder actions.
- [x] Confirm reader section order and source/import counts from the actual main-branch files and regression tests.
- [x] Confirm overlapping memberships are preserved while canonical selection removes duplicate dhikr IDs.
- [x] Run exact-head Kotlin/unit-test/Android test compilation/lint verification (passed on tested code head `7c899d9`; no APK).
- [ ] Complete phone/tablet visual acceptance on device; no APK or emulator unless explicitly requested.


## Responsive Adhkar — compile and weekly recurrence follow-up (2026-12-25)
- [x] Remove the stray Kotlin source token identified by CI in the reader header change.
- [x] Wrap the seven weekly recurrence day choices into two rows on narrow screens.
- [x] Verify current code head with Kotlin compilation, tests and lint (passed on `7c899d9`; later commits are documentation-only).
- [ ] Confirm the reader and weekly editor visually on phone and tablet; device acceptance remains pending.


## Verification follow-up (2026-12-25)
- [x] Remove Kotlin EOF syntax error from the Adhkar reader source.
- [x] Confirm weekly recurrence days wrap into two rows.
- [x] Verify code head with Kotlin tests, Android test compilation and lint (passed on `7c899d9`; later commits are documentation-only).


## Daily Adhkar — verification checkpoint (2026-12-25)
- [x] Exact-main Kotlin compilation, unit tests, Android test compilation and lint passed on `7c899d9` (run `51761583136`).
- [x] Source-review linked-group card counts, cumulative/contextual progress, target resolution, open action and reorder action.
- [x] Source-review appointment filters, pause/resume and schedule-only deletion behavior.
- [ ] Phone/tablet visual acceptance remains pending; no APK or emulator/instrumentation run.

## 2026-12-25 — Build 33 test handoff

- [x] Confirm latest Adhkar and Daily Plan Adhkar changes are already merged on `main`; the four commits after the previous verified code head are documentation-only.
- [x] Reserve build number 33 and switch the APK-only workflow to a fresh Build 33 artifact name.
- [x] Preserve stable installed-app signing identity checks; no signing configuration was replaced.
- [ ] Verify Build 33 APK assembly, package/version metadata, signing certificate, checksum, and artifact upload.
- [ ] User visual acceptance on phone and Huawei MatePad remains pending; no emulator is used.
- [x] Document V2 as the only active Daily Plan UI and keep V1 source only as migration/test compatibility until the retirement gate is met.


## Daily Plan V2 Adhkar — 2026-12-25 consolidation result

- **Closed as implemented on main:** V11 placement selection and group hierarchy; saved-group/composite-group links; duplicate prevention scoped to group; group-aware reader launch; date/context-scoped member counters (increment/decrement/reset); saved ordering; source-count fallback to 1; period/time selection; daily/weekly/monthly/yearly recurrence and optional end date; responsive phone/tablet creation layout.
- **No legacy branch merge required:** relevant old feature/fix branches are stale snapshots or V1/Quran/Prayer work. Their current Adhkar behaviors are superseded by the implementation on `main`. No required missing Adhkar behavior was found in the branch comparison.
- **Branch policy:** `main` only. No old PR is to be reopened. No Adhkar Daily Plan PR remains open. Remote branch refs remain present because this session's GitHub actions do not expose branch deletion; do not claim their refs were deleted.
- **Verification boundary:** source audit only. Device acceptance remains distinct; no APK, emulator, or new CI run was initiated.


## 2026-12-25 — Unified Adhkar authoring entry
- [x] Replace separate Adhkar routine/non-routine creation actions with one **إضافة أذكار** action.
- [x] Keep one-time and daily/weekly/monthly/yearly scheduling inside the Adhkar editor.
- [x] Preserve Quran and Prayer creation flows and existing V2 storage compatibility.
- [ ] Run exact-head no-APK Kotlin/unit-test/Android-test-compilation/lint verification.
- No APK or emulator unless explicitly requested.


- Verification request for the unified Adhkar authoring change: Kotlin compilation, unit tests, Android test compilation and lint only; APK packaging and emulator remain excluded.


## 2026-12-25 — Adhkar picker refinement
- [x] Organize the V11 selection list as collection → subgroup → dhikr cards.
- [x] Show the source repetition count on each dhikr card; retain source wording and ×1 fallback.
- [x] Use layered 3D borders/edge strips with zero shadow and zero tonal elevation.
- [ ] Exact-head Kotlin/unit-test/Android-test-compilation/lint verification pending; no APK or emulator.


- Exact-head verification trigger for the shadow-free 3D Adhkar picker and source repetition-count display; Kotlin compilation, unit tests, Android test compilation, and lint only. APK/emulator remain excluded.

- Verification trigger refreshed after the final import-only source correction; run Kotlin/unit tests/Android test compilation/lint on the exact latest `main` head, without APK or emulator.

## 2026-12-25 — App and adhkar text colors

- [x] Add persistent settings for primary app text, secondary app text, and Daily Plan Adhkar card text.
- [x] Add color pickers and theme-default reset in Appearance Studio; apply changes immediately.
- [x] Apply contrast correction against the current background/surface before rendering.
- [x] Repair the Daily Plan Adhkar editor dialog's malformed nesting.
- [ ] Exact-head Kotlin compilation, unit tests, Android test compilation and lint verification pending after the final dialog-scope correction.
- [ ] User-authorized signed APK packaging after verification passes; no emulator.

## Daily Plan Adhkar — card layout and color pass (2026-12-25)

- [x] Preserve all current header data/settings; adjust only the completion mark to filled/outlined states.
- [x] Keep dhikr text directly below the unchanged header.
- [x] Place virtue/source on the right and the unchanged target-first counter on the left in one row.
- [x] Place the Tasbeeh button below that row; preserve counter actions and focus-mode behavior.
- [x] Apply existing configurable text/accent colors consistently with contrast correction.
- [x] Keep completion green isolated to the header status; preserve selected accent on the counter and Tasbeeh action.
- [ ] Exact-main Kotlin compilation, unit tests, Android test compilation and lint, followed by the signed update-compatible APK. Build trigger is the next commit; emulator remains excluded.


## 2026-12-25 — Build 36 release gate
- [x] Reserve Build 36 on `main` without changing the app version or signing identity.
- [x] Carry forward the approved Daily Plan Adhkar card layout and configurable text-color controls.
- [ ] Pass exact-head verification and pinned signing-certificate validation.
- [ ] Produce and verify the update-compatible signed Build 36 APK artifact.
- No emulator/device automation.


## 2026-12-26 — Daily Plan acceptance repair

- [x] Add direct creation of a named group from the V11 dhikr selected inside the Daily Plan editor.
- [x] Store unique canonical dhikr IDs in the group; preserve one canonical record and reference it from multiple groups.
- [x] Keep existing group-link and composite-group paths intact; leave Quran and Prayer flows unchanged.
- [x] Add domain test coverage for canonical group membership.
- [ ] Run exact-main Kotlin compilation, unit tests, Android test compilation, and lint. Emulator excluded.
- [ ] Re-audit the actual active card rendering and color propagation against the accepted card/header layout; do not claim completion based on the presence of existing source files.
- [ ] Only after verification and source audit, prepare one new APK if the user requests it.


## 2026-12-26 — Daily Plan group-card integration

- [x] Render the approved Daily Plan Adhkar card for each canonical member in the active V2 linked-group view.
- [x] Bind increment/decrement/reset to date- and group-context progress storage.
- [x] Keep canonical IDs manageable while retaining legacy placement-ID aliases.
- [ ] Exact-main Kotlin compilation, unit tests, Android test compilation, and lint. Emulator excluded.
- [ ] Confirm the three requested outcomes together on a real phone/tablet APK: card layout visible, app/card colors visibly respond to Appearance settings, and new groups can be created from selected adhkar.
- No new APK until the source verification gate passes and user asks for the package.


- [x] Adding selected V11 adhkar to an existing group updates the group's canonical membership and reuses an existing date link instead of duplicating it.
- [x] Ungrouped one-off adhkar render through the same Daily Plan card; linked-group members are deduplicated against them.


- [x] Resolve canonical group IDs in the editor preview and map them to one V11 placement for reader launch.
- [x] Keep existing group collections and visibility restoration compatible with canonical IDs and legacy placement IDs.
- [ ] Exact-head Kotlin/unit-test/Android-test-compilation/lint verification after the compatibility pass; no APK/emulator.


## V12 source reconciliation — 2026-12-26

- [x] Preserve the active 28 master-matrix groups and 579 placements; do not activate a taxonomy change without approval.
- [x] Preserve the 26 actual workbook tabs separately: 605 source rows, 588 canonical placements after same-tab deduplication, 591 after the approved 210 split.
- [x] Preserve the 19 master records absent from actual tabs under their original matrix memberships.
- [x] Record the approved 210 split as 210/409/410/411 at source-tab positions 17–20 in `أذكار وأدعية الصلاة`.
- [ ] Obtain approval: keep 28 master groups or switch the app to 26 actual workbook tabs.
- [ ] Complete exact Quran text for the 27 omission-marked records; no guessed text.
- [ ] Complete exact-head Kotlin/unit-test/Android-test-compilation/lint verification; no APK/emulator.
- Audit: `docs/content/V12_SOURCE_MEMBERSHIP_AND_QURAN_AUDIT_2026-12-26.md`.
## 2026-12-26 — Daily Plan Adhkar card correction

- [x] Keep the card header limited to completion status (`مكتمل` / `غير مكتمل`).
- [x] Remove the duplicate progress value from the header; retain the target-first counter in its dedicated row.
- [x] Preserve virtue/source beside the counter and the tasbeeh action below.
- [ ] Complete exact-main Kotlin compilation, unit tests, Android test compilation, and lint through the `[verify]` CI gate; no emulator and no APK.

## 2026-12-26 — Daily Plan completion marker
- [x] Make completed status visibly filled green and incomplete status visibly hollow in the existing card header.
- [ ] Run exact-main Kotlin compilation, unit tests, Android test compilation, and lint. No APK or emulator.

- Verification trigger: run Kotlin compilation, unit tests, Android test compilation, and lint on this exact `main` head; APK packaging and emulator remain excluded.
- [x] Add a centered white check mark inside the filled green completed-status circle; keep the incomplete circle hollow.
- [ ] Exact-main Kotlin compilation, unit tests, Android test compilation, and lint.


- Verification trigger: exact-main quality gate for Daily Plan Adhkar card text themes (`98f3419`) and the documentation commits above.

- Re-trigger exact-head verification after the V12 content commit; card text theme source remains present on `main`.



## 2026-12-26 — Status integration complete; content corrections next

- [x] Add explicit editorialStatus to all 388 V12 records.
- [x] Import VERIFIED / UNDER_REVIEW / IJTIHAD / REJECTED statuses from V12 JSON.
- [x] Add Android asset-import assertions for representative status categories.
- [ ] Correct the 271 under-review records in closed batches, beginning with fully verified wording/count/context corrections.
- [ ] [x] Complete the 14 incomplete Quranic texts and three truncated supplications identified in the audit.
- [ ] Split composite records and preserve source variants, source IDs, and original group placements.
- [ ] Reconcile duplicate records and count variants.
- [ ] Run import/unit/compile/lint validation; do not build APK or run emulator unless explicitly requested.

**Current V12 status counts:** 90 verified · 252 under_review · 39 ijtihad · 7 rejected.


## 2026-12-26 — Text completion milestone

- [x] Complete 14 incomplete Quranic texts from Mushaf references.
- [x] Remove stray ellipsis markers from 10 complete Quranic texts.
- [x] Complete sleep supplication 305, istikhara 343 (Bukhari 1166), and Arafah text 350 (disputed grading retained).
- [x] Mark partial duplicates 52→53, 159→158, 344→343 without deleting source rows.
- [ ] Split composite record 342 into independently sourced supplications.
- [ ] Consolidate duplicate records while preserving all source IDs and group memberships.
- [ ] Correct remaining 252 under_review records in batches, prioritizing confirmed wording/count/context.
- [ ] Run importer, unit, compilation, and lint validation. No APK or emulator unless explicitly requested.

**Current status:** 90 verified · 252 under_review · 39 ijtihad · 7 rejected.


## 2026-12-26 — Daily-plan card theme verification

- [x] Confirm six preset adhkar text themes and the existing custom HEX picker remain on `main`.
- [x] Confirm the completed/incomplete circular status indicator remains on the daily-plan card.
- [ ] Run CI verification for the current main state; APK and emulator remain out of scope unless explicitly requested.


## Remaining content tasks

- [x] Complete all incomplete Quranic and truncated supplication texts identified in the audit.
- [ ] Consolidate partial duplicate rows 52→53, 159→158, and 344→343 while preserving group placements/source IDs.
- [ ] Split composite record 342 into its distinct sourced supplications.
- [ ] Continue clearing 252 under_review records by correcting wording, source, count, timing, and context.

- [x] Record the six card text themes and preserved completion indicator in PROJECT_STATE.md and CHANGELOG.md.

<!-- [build] Retry signed APK after swipe-cancel compile fix 2ad057e -->
<!-- [build] signed APK retry after compile correction -->


## 2026-12-26 — Adhkar authoring isolation checkpoint
- New group creation now uses the dedicated `DailyPlanAdhkarGroupFirstDialog.kt` component; old link/composite-group authoring state is absent from that component.
- The former mixed editor is retained under the explicit legacy name for records that were already saved as group links, so their existing data remains editable rather than being discarded.
- Next gate: compile + tests + lint, then a tablet/phone APK validation. The GitHub push workflows for this source-only ref were skipped, so automated verification has not yet run.


## Closed work item — replace legacy Daily Plan adhkar groups (2026-12-26)
- [x] Remove legacy mixed editor and group-link mutation API.
- [x] Persist group names and IDs on V2 plan members; stop Daily Plan from loading/writing the global user-group tree.
- [x] Reset selection state on every new-group entry and remove old forced-selection logic.
- [x] Purge legacy group-linked members from active V2 rules and date overrides.
- [x] Render group cards and member lists from V2 plan members; de-duplicate canonical dhikr IDs.
- [x] Add regression test for new-group persistence and legacy-item purge.
- [ ] Pass CI (unit tests, Kotlin compile, Android test compile, lint).
- [ ] User device acceptance test after a later authorized APK build.


## 2026-12-26 — Unified adhkar group editor
- [x] Define one interaction contract for all user-created group create/edit flows.
- [x] Record data-preservation and add-new-dhikr requirements.
- [ ] Inventory all group create/edit entry points and adapters.
- [ ] Extract shared name/member editor and reusable selection state.
- [ ] Integrate shared editor into Daily Plan and global group manager.
- [ ] Add new personal dhikr from the member picker; ensure immediate selection and stable single record.
- [ ] Remove duplicate/legacy editors after all callers migrate.
- [ ] Add regression tests and pass exact-main Kotlin/tests/Android-test compilation/lint.
- [ ] APK/device acceptance only after explicit build request.
- Specification: `docs/daily-plan/UNIFIED_ADHKAR_GROUP_EDITOR_2026-12-26.md`.


## 2026-12-26 — Unified editor implementation update
- [x] Shared reversible picker used by Daily Plan and global user groups.
- [x] Global group create/edit combined into one screen for details, members, and order.
- [x] Atomic save of group details and ordered membership, with domain regression tests.
- [x] Add a new personal dhikr from the global group picker and select it immediately.
- [x] Make existing personal-library dhikr selectable in Daily Plan groups.
- [x] Remove the duplicate global member-edit dialog/button and retain Daily Plan's plan-owned storage.
- [ ] Finish exact-main CI verification and resolve any remaining findings.
- [ ] Confirm whether any further user-facing group-creation surface exists outside user groups/Daily Plan; source taxonomy editor remains separate and approval-gated.
- No APK or emulator requested or run.

## Group-system consolidation — 2026-12-27
- [x] Route new daily-plan adhkar group creation through the shared V12 user-group controller and repository.
- [x] Store canonical member IDs once and reuse the shared group ID in daily-plan rules.
- [ ] Audit and migrate already-saved legacy `plan-adhkar-group-*` records without losing progress or archived history.
- [ ] Trace all remaining legacy group UI/storage references and remove active runtime dependencies only after migration coverage is tested.
- [ ] Re-run full unit tests, Android compilation, and lint; no APK build requested.

## Unified adhkar group consolidation — 2026-12-27 (latest)

- [x] Route Daily Plan and global group-manager creation through the same controller and canonical group repository.
- [x] Use V12 as the sole source for new Daily Plan group authoring.
- [x] Persist whole V12 group/subgroup selections as source references and keep uncovered items as direct canonical membership.
- [x] Prefer V12 placement/content IDs for new plan items; retain V11 only for existing saved entries that still carry V11 placement IDs.
- [x] Archive the original V2 rule bundle before purging legacy group-linked items from active rules.
- [x] Remove legacy `plan-adhkar-group-*` identifiers and nameless legacy group links from the active V2 projection path.
- [x] Add regression coverage for source-reference membership and archival of legacy group rules.
- [ ] Pass exact-main unit tests, Android test compilation, Kotlin compilation, and lint.
- [ ] Complete the lossless migration decision for historical date-keyed plans and their progress/closure records; keep legacy mapper/payload/journal readers until verified migration is committed.
- [ ] Finish static reference inventory across all runtime/storage callers and prove no obsolete group creator or old preference namespace remains active outside one-time migration.
- [ ] Device acceptance only after an explicit APK build request. No APK or emulator is authorized in this work item.
- [x] Add cross-layer regression test proving Daily Plan selection membership survives save/reload through the shared user-group controller.
- [ ] Pass exact-main unit tests, Android test compilation, Kotlin compilation, and lint.


## V12 audit follow-up — 2026-12-27
- [x] Audit the current V12 JSON structure, canonical/source aliases, group and subgroup references, review linkage, counts, and blank-name policy.
- [x] Record the audit in `docs/content/V12_FULL_AUDIT_2026-12-27.md`.
- [ ] Add regression assertions for V12 structural invariants.
- [ ] Obtain approval on 28 master groups vs 26 actual workbook tabs before taxonomy changes.
- [ ] Obtain approval before assigning the 171 currently unassigned parent-group placements to new or existing subgroups.
- [ ] Contextually review the six normalized-text candidate pairs; do not auto-merge.
- [ ] Run exact-main unit tests, Android test compilation, Kotlin compilation, and lint for app integration; no APK/emulator unless requested.


## V12 audit hardening — 2026-12-27
- [x] Correct stale test counts to distinguish 579 source-matrix memberships from 589 runtime catalog memberships.
- [x] Correct total subgroup count to 45 (42 source-derived + 3 curated runtime); keep importer canonical placements at 586.
- [x] Add regression assertions for canonical master/runtime membership parity, subgroup ID uniqueness, valid parent and item references, required evidence/count metadata, and preservation of the six contextual duplicate-review pairs.
- [ ] Confirm `[verify]` workflow passes unit tests, Kotlin compilation, and lint. No APK or emulator.
- [ ] Continue contextual review of six candidate pairs; do not merge automatically.
- [ ] Keep taxonomy decisions (28 master groups vs 26 workbook tabs; 171 unassigned subgroup placements) approval-gated.


## V12 contextual duplicate review — 2026-12-27
- [x] Review all six normalized-text pairs against full text, counts, source references, review notes, and group memberships.
- [x] Keep 191/411, 210/280, 409/281, and 410/282 separate because they represent different authenticated count/performance contexts.
- [x] Hold 198/342 pending reconciliation of Ahmad numbering and preservation of the intentionally blank source name.
- [x] Canonicalize 225/305 with a provenance-preserving alias (`duplicateOf`), unioned group memberships, preserved source variants, and correction of the unsupported sorcery/envy benefit claim.
- [x] Correct subgroup reference total to 432 (410 source-derived + 22 curated runtime); retain 171 valid unassigned-to-subgroup parent placements.


## V12 integrity-test finalization — 2026-12-27
- [x] Keep importer canonical placements at 586 while carrying all 45 subgroup IDs (42 source-derived + 3 curated runtime).
- [x] Assert the 589 runtime group memberships exactly match `master_items[].group_ids`; preserve the separate 579 source-matrix count.
- [x] Assert all 432 subgroup references resolve, stay within their parent group, and together with each parent's unassigned list cover that parent membership exactly.
- [x] Assert required text/source/count/review metadata is present without requiring a nonblank name.
- [ ] Complete the exact-main `[verify]` workflow (unit tests, Android test compilation, Kotlin compilation, lint). No APK or emulator.

## V12 duplicate resolution — 2026-12-27

- [x] Contextually review all six normalized-text candidate pairs.
- [x] Keep 191/411, 210/280, 409/281 separate; keep 198/342 on hold pending Ahmad numbering/source reconciliation.
- [x] Canonicalize 225/305 through `duplicateOf: 225` without deleting source row 305.
- [x] Preserve both source IDs, source variants, count variants, original benefit wording, and all three group placements.
- [x] Correct unsupported sorcery/envy-specific benefit wording in canonical 225 and retain the original in `source_benefit_original`.
- [x] Update canonical count and regression assertions; retain 388 source-history rows and 384 canonical dhikr.
- [ ] Pass exact-main unit tests, Android test compilation, Kotlin compilation, and lint. No APK or emulator.

## V12 JSON content refinement — 2026-12-27

- [x] Keep 225 as the only canonical/runtime dhikr; preserve source row 305 as a non-imported alias with provenance.
- [x] Separate daily-plan ruqya into Quranic verses related to ruqya/sihr first, followed by general ruqya and accompanying supplications.
- [x] Correct unsupported benefit claims in records 249, 252, 259 and 261 while preserving the original benefit text.
- [x] Correct unsupported fixed-three defaults for records 249, 252, 259 and 261; retain all original count variants and use one as the app default.
- [x] Update subgroup regression expectations to 45 total (42 source-derived + 3 curated), with 432 references and no missing parent coverage.
- [ ] Pass exact-main unit tests, Android test compilation, Kotlin compilation and lint before proceeding to app integration. No APK or emulator.

## V12 count-consistency sweep — 2026-12-27

- [x] Align 36 reviewed records with the decision that no fixed count is established; use one only as the app default.
- [x] Preserve every original count in `source_default_count_original` and `count_variants`.
- [x] Preserve explicit ijtihadi count 3 separately for records 136, 223 and 257.
- [x] Add regression coverage for all 36 records and verify no remaining reviewed no-count record still has a fixed 3/7/100 default.
- [ ] Pass exact-main unit tests, Android test compilation, Kotlin compilation and lint before app integration. No APK or emulator.


## 2026-12-27 — Side curtain comprehensive UX update

- [x] Remove hamburger and empty-state manual-open controls; preserve edge-only opening.
- [x] Add edge-origin reverse swipe-to-close without enabling Material's broad swipe recognizer.
- [x] Improve card hierarchy, spacing, selected states, icon containers, and typography across curtain elements.
- [x] Add personal-group drag reorder through the existing repository/policy.
- [x] Align curtain settings with edge-only navigation and preserve old preference data.
- [ ] Verify exact `main` head with Kotlin compilation, unit tests, Android test compilation, and lint.
- [ ] Review any remaining UX issues after verification; APK/device testing only after an explicit request.
- Scope exclusion: V12 JSON/importer is paused and untouched; no new screen or path.


## Curtain legacy-layout closure — 2026-12-27

- [x] Identify and neutralize saved legacy `LIST` / `COMPACT_LIST` modes that could restore the old curtain layout.
- [x] Remove the old layout-mode selector; preserve the existing preference namespace and normalize subsequent saves to the canonical card presentation.
- [x] Refine shared action/personal-group and subgroup cards without creating another screen or navigation path.
- [ ] Run exact-main `[verify]` (unit tests, Android test compilation, Kotlin compilation, lint); keep V12-only test failures separately tracked.
- [ ] Device acceptance remains pending user review; no APK or emulator without explicit request.


## Curtain final cleanup — 2026-12-27

- [x] Delete the dormant legacy vertical-list renderer; retain only the canonical card/grid renderer.
- [x] Remove duplicate raise/lower category actions; keep drag-and-drop as the sole reorder interaction and retain category rename.
- [x] Keep saved legacy preferences from restoring the old presentation and remove the old presentation selector.
- [ ] Pass exact-main `[verify]` (Kotlin compilation, unit tests, Android test compilation, lint). No APK or emulator.
- Scope remains the existing curtain screen and preference namespace only; V12 JSON is not part of this change.


## Daily Plan audit — 2026-12-27

- [x] Confirm V2 is the only active Daily Plan screen; archive the unused old launch panel and remove the dormant routine/non-routine dual-action code.
- [x] Confirm Adhkar name-first V12 group authoring, multi-source selection, V2 schedule/time persistence, and group-name view cards.
- [x] Confirm Quran large cards, direct reader, progress and completion indicator.
- [x] Surface V1 migration/fail-closed reasons without reconnecting the V1 dashboard.
- [ ] Implement named multi-target Quran groups and explicit next-target progression.
- [ ] Extract the repeated schedule controls into one shared schedule editor used by all axes.
- [ ] Complete approved prayer reminders: 15 minutes before obligatory prayer, +30/+60/+120 accountability, and post-prayer adhkar reminders with stop boundaries.
- [ ] Resolve V12 importer/content test failures and pass exact-main Kotlin/tests/Android test compilation/lint.
- [ ] Device acceptance on Huawei tablet and Android phone after an explicitly requested APK. No APK/emulator now.


## V12 source import blocker — 2026-12-27

- [x] Identify runtime failure path: V12 `importDraft` fails before `contentPackages` is populated; Daily Plan receives a null V12 source package.
- [x] Confirm count mismatch: 406 `master_items` rows vs 388 `total_source_records`; 395 canonical IDs after alias resolution.
- [x] Confirm additional parity gaps: 12 group-catalog mismatches and 11 subgroup-coverage mismatches.
- [x] Surface the source import error on the Daily Plan Adhkar creation card.
- [ ] Reconcile V12 JSON and its group/subgroup catalogs in the separate V12 workstream; do not bypass strict importer validation.

## تحديث 2026-12-27 — أدعية الأنبياء
- [x] إنشاء فهرس فرعي موحد لأدعية الأنبياء داخل «أدعية القرآن» مع إعادة استخدام السجلات الحالية.
- [x] إضافة رمز 🕊️ في JSON وإظهاره بجوار الفرع في قائمة الأذكار.
- [x] حفظ ترتيب السجلات ومصادرها وأعدادها وعضويات المصدر دون تعديل.
- [ ] التحقق من اختبارات استيراد V12 وواجهة القائمة في CI قبل اعتبار التحديث مكتمل التحقق.

## تحديث 2026-12-27 — الأيقونات وأدعية الأنبياء
- [x] إضافة أيقونة لكل مجموعة رئيسية ولكل فرع فرعي داخل JSON.
- [x] عرض الأيقونات من بيانات JSON في قائمة الأذكار.
- [x] مراجعة التكرارات الجزئية في فهرس أدعية الأنبياء وتحديث عدد المواضع إلى 32.
- [x] إضافة اختبارات تحقق من تغطية الأيقونات والفهرس.
- [ ] تشغيل اختبارات CI والتأكد من نجاح الاستيراد وعرض القائمة.

## تحقق آلي — 2026-12-27
- [ ] تشغيل اختبارات Kotlin وAndroid compile وLint بعد تحديث الأيقونات وفهرس أدعية الأنبياء.

## إعادة تحقق بعد تحديث العدادات — 2026-12-27
- [ ] تأكيد استيراد ملف V12 بعد إضافة موضعي 95 و98 إلى فهرس أدعية الأنبياء وتحديث عدادات الفروع.

## تحقق نهائي — أيقونات V12 وفهرس الأنبياء
- [x] إضافة رموز المجموعات الرئيسية الـ28 والفروع الفرعية الـ109 إلى JSON.
- [x] قراءة الرموز من JSON وعرضها في قائمة الأذكار.
- [x] فهرسة 32 موضعًا موجودًا في المصدر، بما فيها الأدعية المأمور بها للنبي ﷺ، مع إزالة التكرار الجزئي.
- [x] تسجيل مواضع قرآنية إضافية غير موجودة بعد كسجلات V12 كفجوات تغطية، دون اختلاق أو إضافة نصوص غير مراجعة.
- [ ] انتظار نتيجة اختبارات CI على آخر commit.

## تثبيت آخر مراجعة للموسوعة
- [x] العدد النهائي لفهرس أدعية الأنبياء: 32 موضعًا، دون تكرار إحالات داخل الفهرس.
- [x] إجمالي الإحالات التشغيلية في الفروع: 249، والعضويات الموروثة من المصدر: 414.
- [ ] نتيجة CI النهائية للنسخة الحالية.

## إصلاح مانع الترجمة المكتشف أثناء التحقق
- [x] تمرير `contentLoadError` من شاشة الخطة اليومية إلى محتوى مساحة V2 بدل استخدام مرجع خارج نطاق الدالة.
- [ ] إعادة تشغيل تحقق Kotlin والاختبارات وLint بعد الإصلاح.


## 2026-12-27 — Deep Obsidian Matte Home isolation

- Confirmed Deep Obsidian Matte as the Home visual direction: matte near-black / warm ivory with restrained non-glossy gold; light mode uses warm ivory and muted gold.
- Removed the duplicate legacy «ورد اليوم» hero; the single canonical «الخطة اليومية» card remains and retains its live V2 progress and task preview.
- Removed the duplicate «آخر موضع قراءة» card; the Quran quick-access card remains the single resume entry and still displays the saved page.
- Replaced Aurora-named Home card renderers with Deep Obsidian Home progress/action renderers and removed the Emerald/Aurora-specific Home background branch.
- Preserved the existing Home route, actions, data, Home Studio overrides, image background support, and all non-Home routes. No new screen, route, source path, JSON edit, or V1 data deletion.
- Historical V1 data and verified-migration safeguards remain isolated in their existing migration layer; they are not rendered as a fallback Home dashboard.
- Verification/device acceptance pending on the exact commit. No APK or emulator.


## إغلاق مسارات العمل المفتوحة وتجهيز APK التالي — 2026-12-27

- [x] إغلاق تنفيذ إعادة تصميم الرئيسية على main دون فتح مسارات أو شاشات جديدة.
- [x] عزل بقايا واجهة V1 من الرئيسية مع الحفاظ على بيانات V1 وطبقة الترحيل.
- [x] إغلاق Workflow التحقق السابق وقراءة نتيجة الاختبارات وLint.
- [x] تثبيت سبب فشل التحقق: 11 اختبارًا من اختبارات مستورد V12، مقابل 228 اختبارًا ناجحًا؛ Kotlin compilation وAndroid test compilation وLint اكتملت.
- [x] مراجعة مسار بناء APK والتأكد من وجود بوابة بناء منفصلة ومفتاح توقيع Debug ثابت وبصمة شهادة مثبتة.
- [ ] استلام ملف V12 الجديد من المستخدم ودمجه على main دون فتح فرع جديد.
- [ ] معالجة جميع اختبارات V12 الـ11 على ضوء المصدر الجديد، لا بتخفيف الاختبارات أو تجاوزها.
- [ ] نجاح التحقق الكامل على commit دمج V12.
- [ ] بناء APK واحد قابل للتحديث بنفس شهادة التوقيع؛ لا محاكي ولا APK تجريبي منفصل.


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
- [x] Lock the approved behavior and content-source boundary in docs/UNIFIED_ADHKAR_COUNTER_SYSTEM_SPEC.md.
- [ ] Implement one app-wide three-choice operational-day setting and migrate the Daily Plan preference.
- [ ] Route all daily adhkar counters through the shared operational date.
- [ ] Add durable daily and all-adhkar lifetime aggregates with exactly-once events and safe undo semantics.
- [ ] Add UI, non-destructive migration, and regression tests; pass exact-main CI before any review APK.

## 2026-12-27 — Legacy settings retirement gate
- [ ] One-time, idempotent migration from the old Daily Plan preference into the shared app-wide setting; existing new value always wins.
- [ ] Remove legacy setting controls/stores from normal runtime and route all surfaces through one source of truth.
- [ ] Test migration, no-overwrite, idempotence, and that legacy keys cannot affect runtime behavior.

## 2026-12-27 — Execution progress: prayer-aware operational day
- [x] Create shared app-wide operational-day preference repository with verified one-time legacy migration and new-value precedence.
- [x] Add one Settings selector for midnight / Fajr / Maghrib boundaries.
- [x] Resolve Fajr and Maghrib using the saved prayer schedule and configured timezone; reuse the same resolver for Daily Plan and home weekly activity grouping.
- [x] Add migration tests and retain exact prayer-boundary tests.
- [ ] Route every adhkar daily counter/activity surface through the same operational-date resolver.
- [ ] Complete placement, daily, canonical-lifetime, and app-wide lifetime counters with exactly-once event handling and undo.
- [ ] Remove any remaining legacy runtime classes/usages after confirming no consumers; run full CI and verify the final main SHA.

- Verification gate: run unit tests, Android test compilation, Kotlin compilation, and lint on the current main state; emulator and APK packaging remain disabled.

## 2026-12-27 — Counter integration checkpoint
- [x] Move canonical lifetime updates to a serialized IO writer; share the activity event ID with lifetime persistence.
- [x] Correct canonical lifetime total when a completion is undone.
- [x] Preserve placement identity in ordinary/focus/plan activity events where available.
- [x] Display daily net activity and the sum of canonical lifetime totals on Home; calculate streak and weekly chart by operational date.
- [ ] Replace bounded activity-history-derived daily totals with a durable operational-date aggregate ledger and transactional replay protection.
- [ ] Verify all increment/decrement/reset/undo routes, including plan-session placement identity and app restart behavior.

- Current checkpoint requires full unit tests, Android test compilation, Kotlin compilation, and lint. Emulator and APK packaging remain disabled.

- Re-run verification after the final counter wiring, placement-event identity, serialized lifetime updates, and prayer-schedule reuse changes. No emulator or APK requested.

- Verification rerun includes the corrected instrumentation-test placement for the app-wide lifetime-total sum.

- [x] Align completion visibility day keys and undated plan deep links with the shared prayer-aware operational date.
- [x] Require saved prayer settings before selecting Fajr-to-Fajr or Maghrib-to-Maghrib.

- Final verification gate after operational-date routing for visibility/day deep links and prayer-schedule selection guard.

- [x] Keep one-time preference migration off the UI thread and make date resolution consume the already-loaded shared mode.
- [x] Delay undated plan deep-link resolution until the shared operational-day preference has loaded.

- Run the final no-emulator verification on the current main SHA after separating migration IO from operational-date reads.

## 2026-12-27 — Durable daily aggregate checkpoint
- [x] Add SQLite daily aggregate keyed by operational date with a persistent event ledger and transactional duplicate-event protection.
- [x] Persist daily increments/decrements and retain prior-day totals across rollover/restart.
- [x] Load the Home daily total from the durable aggregate; do not depend on the 20,000-event analytics window for the daily total.
- [ ] Harden canonical lifetime and app-wide lifetime into the same atomic ledger transaction; current canonical totals remain in the existing persistent repository.
- [ ] Final CI pass on the exact current main SHA; no emulator or APK.

- Run unit tests, Android test compilation, Kotlin compilation, and lint for the durable daily aggregate and final settings wiring. Emulator/APK remain disabled.

- [x] Remove the obsolete Daily Plan-only operational-day store and its legacy runtime test; retain only the one-shot migration reader in the shared repository.
- [x] Test corrupt legacy preference preservation so migration cannot silently replace unreadable user data.

- Final verification must include legacy-store retirement and corrupt-preference migration coverage; no emulator or APK.

- [x] Move canonical lifetime baseline reconciliation off the UI thread while preserving existing placement-derived minimums.

- Re-run full no-emulator verification after moving lifetime baseline reconciliation to IO.

## 2026-12-27 — Atomic counter ledger checkpoint
- [x] Persist daily, canonical lifetime, and app-wide lifetime aggregates in one SQLite transaction per counter event.
- [x] Use one persistent event ID across the activity event, daily aggregate, canonical lifetime, and app-wide lifetime update.
- [x] Migrate existing canonical lifetime totals and all placement-derived baselines once; keep daily history un-invented.
- [x] Route ordinary, plan-session, focus, decrement, and completion-undo actions through the atomic ledger.
- [x] Add regression tests for migration, duplicate replay, decrement, rollover, and persistence.
- [ ] Pass full unit tests, Android test compilation, Kotlin compilation, and lint on exact current main SHA.

- Verify the atomic SQLite ledger schema migration, legacy baseline migration, all counter call sites, and settings UI on exact main. Emulator/APK remain disabled.

- [x] Preserve canonical/app-wide lifetime counts even when prayer schedule resolution fails; never fabricate a daily operational date.
- [x] Commit the atomic aggregate ledger before optional bounded activity-history persistence.

- Verify the unified SQLite ledger, legacy baseline migration, unresolved-prayer fallback, and all counter surfaces on the exact current main SHA.

- [x] Reuse the same event ID across placement progress, Daily Plan progress, undo token, activity history, and aggregate ledger so each store can reject replay.
- [ ] Add a startup reconciliation/outbox for the narrow crash window between placement-progress persistence and aggregate-ledger persistence; the aggregate layers themselves are atomic.


## 2026-12-27 — V13 revision 10 Hadith Qudsi batch

- [x] Verify two distinct Hadith Qudsi narrations against primary collection references and hadith grading records.
- [x] Add records 468–469 to `group_029`: Bukhari 4974, and the narration «أنا مع عبدي إذا هو ذكرني وتحركت بي شفتاه» (Ibn Majah 3792; Ahmad 10968; Ibn Hibban 815).
- [x] Preserve the alternate Bukhari wording at 4975 as a variant note, not a duplicate record; preserve record 451 as distinct from record 469.
- [x] Keep both texts for reading/study only, without devotional repetition counts or timing.
- [x] Update V13 metadata, cumulative totals, group references, change ledger, and batch documentation.
- [x] Pass V13 schema/semantic validation after reconciling revision-10 subgroup coverage and placement counters; exact validated JSON SHA `ec1dcc9e3b835c21b579630fbe571742bf8a9f56` ([run 52146230827](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52146230827)).
- [ ] Continue source-based review of further distinct Hadith Qudsi narrations without duplication.
- [ ] Keep V12 unchanged; no V13 merge, Android runtime wiring, APK, or emulator without explicit approval.


## 2026-12-27 — V13 revision 11 Hadith Qudsi batch

- [x] Verify two additional distinct narrations in Sahih Muslim.
- [x] Add records 470–471 to `group_029`: the narration on visiting the sick, feeding the hungry and giving water (Muslim 2569), and the warning against declaring that Allah will not forgive someone (Muslim 2621).
- [x] Preserve the exact Muslim wording, including «أو كما قال» in record 471; do not assign devotional counts or timing.
- [x] Update V13 metadata, cumulative totals, group references, subgroup unassigned coverage, placement audits, and change ledger.
- [x] Pass V13 schema/semantic validation for exact revision-11 JSON commit `e67e068afd455d9317a7988a6610b46f673b77d8` ([run 52146333177](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52146333177)).
- [ ] Continue source-based review of further distinct Hadith Qudsi narrations without duplication.
- [ ] Keep V12 unchanged; no V13 merge, Android runtime wiring, APK, or emulator without explicit approval.


## 2026-12-27 — V13 revision 12 Hadith Qudsi batch

- [x] Verify two additional distinct narrations against Sahih al-Bukhari / Sahih Muslim records and hadith-reference pages.
- [x] Add records 472–473 to `group_029`: «أعددت لعبادي الصالحين ما لا عين رأت» (Bukhari 4779; Muslim 2824), and «إذا أحب عبدي لقائي أحببت لقاءه» (Bukhari 7504).
- [x] Preserve Muslim 2685 as a parallel explanatory wording for record 473, not an identical matn and not merged into the Bukhari wording.
- [x] Keep both texts for reading/study only, without devotional repetition counts or timing; leave source-matrix memberships and taxonomy unchanged.
- [x] Update V13 metadata, cumulative totals, group references, subgroup-unassigned coverage, placement audits, changelog, and revision ledger.
- [x] Pass V13 schema/semantic validation on exact JSON commit `238e2425df854eb25fb8b223c1b139476d66fc57` ([run 52148393195](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52148393195)).
- [ ] Keep V12 unchanged; no V13 merge, Android runtime wiring, APK, or emulator without explicit approval.


## 2026-12-27 — V13 revision 13 duplicate reconciliation

- [x] Reconcile records 472 and 473 after a full-text audit found they repeat canonical Hadith Qudsi records 457 and 459 respectively.
- [x] Preserve both original records, source wording, references, and editorial notes as aliases; remove only their duplicate runtime placements.
- [x] Recompute V13 totals: 450 master records, 437 canonical unique items, 22 distinct Hadith Qudsi runtime texts, and 649 runtime placements.
- [x] Preserve V12 and source-matrix memberships unchanged.
- [x] Reconcile subgroup and duplicate-alias audit counters; V13 validator passed on revision-14 JSON commit `a5310f91ab76d421f6d227286dbb526f57b1e9db` ([run 52150701595](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52150701595)).

## 2026-12-27 — V13 revision 14 Hadith Qudsi batch 8

- [x] Verify Abu Mas'ud's narration «نحن أحق بذلك منك، تجاوزوا عنه» against Sahih Muslim 1561 and the hadith encyclopedia.
- [x] Add record 474 as the 23rd distinct Hadith Qudsi runtime text in group_029; no devotional count or timing.
- [x] Keep source matrix and original taxonomy unchanged; update canonical totals, group membership, subgroup coverage, audits, and change ledger.
- [x] Pass V13 validator on revision-14 JSON commit `a5310f91ab76d421f6d227286dbb526f57b1e9db` ([run 52150701595](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52150701595)).
- [ ] Keep V12 unchanged; no merge, Android runtime wiring, APK, or emulator without explicit approval.


## 2026-12-27 — V13 revision 15 Hadith Qudsi batch 9

- [x] Verify Abu Hurayrah's narration «إن الله تبارك وتعالى إذا أحب عبدا نادى جبريل» in Bukhari 7485 and Muslim 2637.
- [x] Add record 475 as a distinct Hadith Qudsi text; adopt Bukhari's wording and document Muslim's longer variant separately.
- [x] Preserve no-count/no-timing policy; update group, subgroup coverage, totals, and change ledger.
- [x] Pass V13 schema/semantic validation for exact JSON commit `0c7d36c815b6cc3221113c280395a44eca5baa62` ([run 52150856455](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52150856455)).
- [ ] Keep V12 unchanged; no merge, Android runtime wiring, APK, or emulator without explicit approval.


## Quran Reader — 2026-12-28 phase-one progress

- [x] Retain the last readable native page during destination-page disk loading.
- [x] Atomically publish page bytes, letter sidecar, and rendered page identity after successful load.
- [x] Prevent stale-page interactions while the destination page is pending; preserve the previous page on read failure.
- [ ] Measure and optimize QVP viewport fit on phone/tablet in portrait/landscape without cropping or distorting the printed page.
- [x] Add an explicit persisted Pages/Text viewer choice; Pages must never flash Text Reader during initial or subsequent page loading.
- [ ] Run source/CI verification and obtain physical-device acceptance. No APK or emulator run unless explicitly requested.


## Quran Reader — expanded viewport follow-up (2026-12-28)

- [x] Expanded and focus presentation stages request QVP fill-height layout while preserving glyph geometry and the printed page aspect ratio.
- [ ] Confirm actual space utilization and line-leading quality on phone/tablet in portrait/landscape; tune only from measured captures.
- [x] Finish explicit persisted Pages/Text selection and initial Pages-mode loading state.
- [ ] Measure and optimize actual QVP viewport fit on phone/tablet in portrait/landscape; do not claim the screen-area target until verified.


## 2026-12-28 — Quran viewport fit: implementation gate

- [x] Audit the QVP renderer's actual fit and `fillHeight` semantics against upstream v0.11.0 source.
- [x] Correct source comments and project status: `fillHeight` changes line leading, not page scale; stages 1 and 2 are not yet geometrically distinct.
- [ ] Implement a genuine expanded/focus viewport that increases readable page width without distorting or permanently cropping the printed page.
- [ ] Preserve vertical pan, horizontal page-turn behavior, word taps, long-press selection, ornament alignment, and page transitions in the expanded/focus stage.
- [ ] Measure all three stages on phone/tablet in portrait/landscape; only then close the viewport-fit task.
- [ ] Continue the separate readability pass: font size, weight, Arabic clarity, and contrast, without changing Quran text or printed page ordering.



## 2026-12-28 — V13 runtime policy
- [x] Make V13 the only encyclopedia package eligible for runtime display.
- [x] Prevent silent fallback to a legacy V12 current package when V13 loading fails.
- [x] Exclude V12 from staged selection and approved-version rollback history without deleting its archive.
- [x] Restrict activation and approval actions to `encyclopedia-v13`.
- [x] Preserve V13 stable record IDs and all user-linked progress data.
- [ ] Run Kotlin/unit-test/compile/lint verification (no APK, no emulator).
- [ ] Confirm workflow results and resolve any regressions before closing this task.


## 2026-12-28 — Quran viewport expansion implementation

- [x] Add a QVP-native magnification stage using the first shipped page zoom step; preserve printed line layout and avoid external scale/crop.
- [x] Keep stage 0's saved zoom behavior separate from expanded/focus stages.
- [x] Add compact controls between normal, expanded, and focus presentation.
- [x] Preserve magnified-page horizontal pan and route edge-start horizontal swipes to page-turn navigation.
- [ ] Run exact-head compile/quality checks (without producing an APK).
- [ ] Validate zoom-step availability and actual page scale across the full 604-page Mushaf.
- [ ] Verify taps, long-press selection, tajweed/highlight overlays, ornaments, page transitions, and edge-swipe navigation on phone/tablet portrait/landscape.
- [ ] Adjust the magnification level only from measured viewport evidence; keep the original page aspect ratio and never crop Quran text.


- [x] Guard deferred QVP zoom applications against stale page/stage updates.
- [x] Reduce expanded-stage footer widths for narrow phone layouts.


## 2026-12-28 — V13/V12 verification alignment
- [x] Replace obsolete tests that treated V12 as the current encyclopedia with archive-preservation assertions.
- [x] Verify the V13 source is the active canonical import (439 unique records).
- [x] Verify the V12 source remains intact as a historical archive (412 unique records; 422 source master rows).
- [ ] Run the full Kotlin/unit-test/Android-test-compilation/lint workflow on this exact main commit.
