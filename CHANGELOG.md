## 2026-12-28 — Inline counters for expanded Daily Plan groups
- Added per-adhkar achieved counts and direct plus/minus controls inside expanded group previews.
- Mutations use the existing daily progress store, date, and group context, then refresh the dashboard; the full adhkar session remains available.
- Verification and device acceptance pending. No APK or emulator.

## 2026-12-28 — Daily Plan group expansion and save consistency
- Added collapsible group sections with inline adhkar preview rows and retained a full-group opening action.
- Added persisted-group read-back validation before creating the daily-plan rules.
- Added rollback of a newly created group if the combined group/rule save fails.
- Exact-main Kotlin, unit, Android-test compilation, and lint verification passed (workflow `52264256006`). No APK or emulator.
- Device acceptance and direct counter interaction inside expanded plan remain open.

## 2026-12-28 — Restore all V13 subgroup memberships in the reader
- Fixed the display layer that previously kept only the first subgroup for each dhikr despite the importer retaining all memberships.
- Landing subgroup counts, navigation drawer, subgroup filtering, reorder scopes, batch group selection, and subgroup-target resolution now account for all subgroup IDs.
- Added regression assertions for full record placement coverage and multi-subgroup membership preservation.
- No source JSON or content text changes; no APK built.

## 2026-12-28 — Quran difficult-word response and compact meaning card
- Removed the intentional 260 ms highlight transition for verified difficult words and streamlined exact word-key/text matching to a single page-word pass.
- Resized the difficult-word meaning card to its content, bounded long text to 360 dp, and reduced unnecessary margins and spacing.
- Source-level change only; Android verification and device review remain pending. No APK or emulator.

## 2026-12-28 — V13 prayer collection consolidation
- Unified the three prayer collections into one runtime collection, "أذكار وأدعية الصلاة", while preserving V13 source JSON and V12 behavior.
- Organized its 24 unique adhkar into six subgroups and collapsed two duplicate memberships that previously split the same content across three parent collections.
- Runtime V13 presentation is now expected to contain 439 canonical records, 649 placements, 27 parent groups, and 108 subgroups; source catalog remains unchanged at 29 raw groups / 651 memberships.
- Added regression assertions for prayer group completeness. Exact-main verification pending; no APK or emulator.

## 2026-12-28 — V13 importer count-omission fix
- Fixed V13 import failure for source records that do not specify `default_count`: retain each record and use the established default repetition value of 1 without inventing source count wording.
- Added regression coverage for all source records with omitted counts. No encyclopedia records or historical drafts were removed.
- Verification and V13 APK packaging remain pending; emulator disabled.

## 2026-12-28 — V13 draft selection correction
- Corrected the management center's preferred draft lookup to recognize the importer's actual `encyclopedia-v13` content version (while retaining compatibility with the old `encyclopedia-v13-draft` label).
- Labeled older saved draft packages as historical so V12/legacy counts do not appear to be the current V13 draft.
- Verified source data consistency: 439 canonical records and 651 group placements across 29 groups; subgroup and group catalogs reconcile.
- No data was deleted or rewritten. No APK or emulator; Android verification remains pending.

## 2026-12-27 — Daily Plan adhkar links and group editor stability
- Daily Plan group links now resolve membership from the current saved V13 user-group tree after group-setting changes; existing projected members remain a compatibility fallback for older groups.


- Replaced embedded adhkar cards in V2 Daily Plan groups with a compact group summary and an explicit link that opens the selected adhkar in the normal adhkar session.
- Converted legacy/direct adhkar rows to link cards rather than rendering old adhkar content inline in the plan.
- Updated group-source labels to V13 and bounded the group editor dialog layout to avoid unconstrained content measurement.
- Crash fix is not yet device-verified; no stack trace was available. No APK or emulator.

## 2026-12-27 — V13 adopted as application baseline

- Recorded the user's explicit approval of V13 as the target application encyclopedia. MainActivity loads the bundled V13 source; app VERSION is 13.0.0 / BUILD_NUMBER 40. The management center shows the active package version and count.
- V13 source validation passed; Android unit/instrumentation and full Kotlin/lint verification remain pending on the exact current main commit.
- Per-record editorial states are preserved as authored; release acceptance does not mark disputed/ijtihadi records as verified.
- V12 remains preserved as historical source. Alias 342→198 user-state migration remains a compatibility gate. No APK or emulator.

## 2026-12-27 — V13 content comparison and runtime coverage

- Compared V12 and V13 source JSON directly: V13 has 439 canonical items, 29 groups, and 651 runtime placements versus V12's 412, 28, and 623.
- Identified 28 new canonical items, including 24 Hadith Qudsi texts, three Quran supplications, and item 449 in morning/evening. Source aliases 472→457 and 473→459 are not counted as new texts.
- Confirmed no source master rows were removed; V13 introduces alias 342→198, with review metadata reconciliation for 198/342.
- Added V13 importer unit tests for canonical counts, group membership, Hadith Qudsi, item 449, and alias resolution.
- Compatibility issue remains open: user state keyed to old canonical/placement ID 342 needs explicit alias migration to ID 198 before zero-loss approval. No APK or emulator.

## 2026-12-27 — Official V13 13.0.0 activation

- Promoted the existing V13 revision 15 dataset as the active Android encyclopedia; no new adhkar content was added.
- Switched the bundled app loader and Daily Plan source to `azkar-encyclopedia-v13.source.json`.
- Preserved V12 source JSON unchanged for prior-release reference and rollback.
- Kept legacy V12-lineage IDs stable during V13 import to protect existing counters, favorites, notes, and Daily Plan references; new records use the same lineage namespace with their allocated source IDs.
- Added V13 Android import instrumentation assertions for 452 master records, 439 canonical items, 29 groups, 651 runtime placements, and stable IDs.
- Set app VERSION to 13.0.0. No APK or emulator; exact-main verification remains pending.

## 2026-12-27 — V12 loading fallback and active-version disclosure

- Fixed the startup failure path that discarded all displayed content when importing/installing the bundled V12 source failed, even if a readable local package was already installed. The loader now retains that package and surfaces the source error.
- Replaced the management-center's hard-coded V11/291 label with the version and canonical item count from the package actually loaded on the device.
- Updated customization copy to refer to the active encyclopedia rather than V11.
- V12 source remains active; V13 remains isolated and unmerged.
- Verification still required: exact-main Android compile/tests/lint and execution of the bundled-V12 asset import test. No APK or emulator.

## 2026-12-27 — Current checkpoint reconciled to V13 revision 15

- Reconciled project status with the inspected `main` head `608e9a4a3e6603ff201a02e6f0fbd456decff580` and the actual V13 JSON asset.
- V13 is `13.0.0-draft.15`, blob `331a772091e03ac37cf9ab78f9196dff14ff7271`: 452 master records, 439 canonical items, 29 groups, 24 distinct Hadith Qudsi texts, and 651 runtime group placements.
- Revision 15 record 475 is validated on exact JSON commit `0c7d36c815b6cc3221113c280395a44eca5baa62` (Actions run 52150856455).
- V12 remains unchanged and active; V13 remains independent and unmerged.
- Operational-day/counter implementation is aligned in source, but exact-main Android verification remains pending. Latest inspected release-candidate workflow run was skipped; no APK or emulator.

## 2026-12-27 — Unified operational-day and counter ledger implementation aligned

- Reconciled the implementation record against current `main` (`efc0335372431950d4799a01f4b807f80fab6e1f`): shared Midnight/Fajr/Maghrib setting, prayer-time/timezone resolver, SQLite daily/canonical/app-wide aggregates, event replay protection, in-app and Glance event paths, and non-destructive legacy baseline migration.
- Updated the approved specification and project roadmap to distinguish implemented source from pending exact-main verification.
- Requested Android unit tests, Kotlin compilation, Android-test compilation, and debug/release lint with a `[verify]` docs commit. APK packaging and emulator execution remain disabled.

## 2026-12-27 — V13 revision 9: Hadith Qudsi batch 4

- Added three source-verified Hadith Qudsi records (465–467): patience through loss of eyesight, reward for bearing the loss of a beloved close person, and Allah's dialogue with the people of Paradise about His everlasting pleasure.
- Kept the two distinct patience narrations separate because their wording and scope differ; preserved source-specific attribution.
- The dedicated section now contains 18 study texts. No devotional repetition counts or timings were assigned.
- V13 totals: 444 master records and 433 canonical records. Source matrix and V12 unchanged; V13 remains unmerged.
- Content commit `4f50c8407b2657d1174143ef68e7d13340888b8d`; V13 schema/semantic validation passed ([run 52142934485](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52142934485)).

## 2026-12-27 — Atomic counter ledger finalization

- Unified daily, canonical lifetime, and app-wide lifetime aggregates in one SQLite transaction with global event-ID replay protection.
- Routed Glance widget actions through the same atomic ledger as in-app counters.
- Preserved lifetime counting when prayer-based operational-date resolution is unavailable, without inventing a daily date.
- Ensured optional recent-activity history cannot prevent the core counter aggregate from being saved.

## 2026-12-27 — Unified adhkar progress and counter totals

- Added persistent SQLite operational-day buckets with replay-safe event IDs; daily totals survive rollover and same-day decrements/undo correct the net total.
- Added app-wide operational-day choices and non-destructive migration from the old Daily Plan-only preference.
- Included Glance widget increments/decrements in daily and canonical lifetime totals.
- Verified/reset/completion behavior is covered by Daily Plan progress-store and session-gateway tests: active counters can reset while cumulative totals remain.
- No APK or emulator.

## 2026-12-27 — V13 revision 8: Hadith Qudsi batch 3

- Added five verified Hadith Qudsi records (460–464), covering spending, love for Allah's sake, the prohibition on cursing time, the precedence of divine mercy, and divine majesty.
- Preserved variant wordings and source-specific attribution; no composite wording was fabricated.
- The dedicated section now contains 15 study texts. No devotional repetition counts or timings were assigned.
- V13 totals: 441 master records and 430 canonical records. Source matrix and V12 unchanged; V13 remains unmerged.
- V13 validation passed on corrected JSON commit `bb8db7815d2fc5775adc5d2b6c68976792ab68a3` ([run 52139641282](https://github.com/Mohammedazizhedia/Azkar/actions/runs/52139641282)). APK workflow was skipped; no APK build.

## 2026-12-27 — V13 revision 4: Quranic prophet-dua coverage

- Added three verified Quranic records: Al-A'raf 7:143 (446), Taha 20:45 (447), and An-Naml 27:19 (448).
- Reused existing records 108/109 for Al-Qasas 28:21/24; no duplicate text was created. Updated the curated Prophet-dua index and existing subgroup links.
- Prophet-dua index now contains 51 positions. V13 totals: 425 master records, 414 canonical items, 625 group references, 707 subgroup references.
- Contexts are retained; no unsupported fixed count or special virtue was assigned. V12 remains unchanged; no APK or emulator.

## 2026-12-27 — V13 revision 3: reviewed wording variant

- Reviewed records 316/412 against Abu Dawud 3767, Tirmidhi 1858, Bukhari 5376, and Muslim 2022.
- Kept both separate: 316 is the focused forgetfulness formula; 412 combines initial basmala and forgetfulness instruction. Wording/context are not interchangeable.
- No content, IDs, counts, memberships, aliases, taxonomy, or V12 changes. V13 remains isolated and unmerged.

## 2026-12-27 — V13 revision 2: verified alias and citation correction

- Resolved V13 pair 198/342 after source verification: Musnad Ahmad reference is 20430, not 20428; Abu Dawud 5090 confirms the morning/evening repetition context.
- Preserved source record 342 and all its text, name state, count variant, original citation, and source memberships; corrected citation is recorded and 342 now aliases canonical 198.
- Updated V13 counters: 411 canonical items, 622 group references, 698 subgroup references, and 274 curated subgroup references. V13 remains a non-merged draft.
- Exact-file semantic checks passed. GitHub Actions workflow is active but a completed V13 CI run has not yet been confirmed. V12 remains unchanged; no APK or emulator.

## 2026-12-27 — V13 independent draft baseline

- Created `azkar-encyclopedia-v13.source.json` as a separate, non-merged draft based on the exact latest V12 revision 7 blob SHA `43af6a365513d27a1f353cccdc67b608685bd0e1`.
- Initialized V13 metadata as `13.0.0-draft.1`, revision 1, while preserving all V12 records, IDs, source evidence, counts, groups, subgroups, icons, and audits without content changes.
- Added V13-only schema, semantic validator, workflow, and workspace/merge policy.
- V12 remains unchanged and canonical for the Android app. V13 has not been merged or wired into the app. V13 CI is pending; no APK or emulator.

## 2026-12-27 — V12 revision 7 evidence correction and regression repair

- Updated record 262's benefit wording to the documented context of ruqya for an ill person; no specific sihr/possession benefit is claimed without evidence.
- Preserved the previous benefit verbatim in `source_benefit_original`; preserved the text, references, count variants, groups, and source provenance.
- Updated the V12 data revision to 7. JSON blob SHA: `43af6a365513d27a1f353cccdc67b608685bd0e1`.
- Repaired stale importer tests for exact source punctuation, the explicit pending 198/342 Ahmad-number reconciliation, and dynamic declared-total mismatch testing.
- V12 semantic validation passed on revision 7. Android test/compile/lint and signed APK remain pending on the final release-gate SHA; no emulator.

## 2026-12-27 — V12 integration and update lifecycle status

- Confirmed V12 revision 5 is the canonical source on `main`; structural validation and importer regression tests are gated by exact-SHA CI.
- Corrected the V12 update protocol snapshot to revision 5 and explicitly distinguished the documented future remote-update design from implemented functionality.
- Remote manifest download, staging, diff approval, atomic activation, rollback, and offline update worker remain planned/not implemented; current asset changes still require an APK.
- Review APK is authorized by the user; build only after verification and pinned signing-key checks. Emulator remains disabled.

## 2026-12-27 — V12 revision 5 metadata correction

- Corrected subgroup_catalog_summary.curated_runtime_subgroup_memberships from 279 to the actual 274 curated subgroup references.
- No adhkar text, ID, group/subgroup membership, count, or taxonomy changed.
- Bumped V12 revision to 5; JSON blob SHA: c902e086992671bb0a50023ed55dd20ad43bd4f2.
- Validation and signed APK build are pending on the final main SHA.

## 2026-12-27 — V12 counter reconciliation and importer tests

- Reconciled documentation against the canonical V12 asset (blob e3e0cef86ac73d00df54e4dc335af88edc48b44c): 388 source rows, 422 master rows, 411 unique items, 28 groups / 622 runtime references, 110 subgroups / 698 references, and 48 Prophet-dua index positions.
- Confirmed unique master IDs, resolvable group/subgroup references, complete icon coverage, and 11 resolving duplicateOf aliases.
- Corrected stale V12 importer and codec test expectations. Verification has not yet completed on the final SHA; APK is not yet available. No emulator was run.

## 2026-12-27 — V12 prophet-dua coverage gaps completed

- Added records 430–435 for Zakariyya 3:38, Ibrahim 14:37, Shu'ayb 7:89, Musa 7:151 and 28:16, and Sulayman 38:35.
- Expanded the existing «أدعية الأنبياء» index from 32 to 38 positions across 14 prophets. Extracted the actual supplication wording without treating surrounding narrative as part of the spoken dua.
- Preserved open-count behavior; 1 is only the UI default. Added Quran.com references and explicit context/review notes.
- Added `total_master_records` to distinguish 412 preserved master rows from 388 original source rows; canonical count is 401 after aliases. Canonical group references now match the 612-entry runtime catalog.
- Updated importer canonicalization, regression tests, and subgroup totals (109 subgroups; 669 subgroup references). CI is pending; no APK or emulator.

## 2026-12-27 — Prophetic comprehensive supplication index refinement

- Added existing canonical record 302 to the curated “Jawaami' al-du'a al-nabawi” subgroup alongside 303, 306, and 310. No text was copied and no original membership was removed.
- Updated subgroup totals: 108 subgroups, 631 subgroup references (414 source-derived + 217 curated).
- This is a cross-reference only; canonical item count and parent group totals are unchanged.

## 2026-12-27 — Quranic supplication coverage extension

- Added seven missing Quranic supplication records 423–429: Al-Baqarah 127–129, Ibrahim 35, Ghafir 9, Al-Qamar 10, and Ash-Shu'ara 169.
- Added two thematic subgroups for Ibrahim/Ismail supplications and prophets' supplications in distress; expanded Mushaf order and forgiveness/mercy subgroup.
- Kept all seven entries open-count, with default 1 for UI only; no invented devotional count or special virtue.
- New totals: 406 master rows, 395 unique items, 382 canonical source records, 11 aliases, 606 runtime group references, 108 subgroups, and 630 subgroup references.
- No source-matrix reclassification, no APK, no emulator.

## 2026-12-27 — V12 canonical deduplication and ordered sequence

- Unified five exact-text pairs: 416→23, 210→280, 409→281, 410→282, and 411→191. Kept each alias row complete and preserved all text/source/count evidence.
- Added context-specific count overrides so canonical text can be reused without confusing unrestricted counts with after-prayer counts.
- Added an ordered post-prayer sequence (33 tasbih + 33 tahmid + 33 takbir + one completion tahlil = 100), sourced to Sahih Muslim 597a, with canonical item references only.
- Canonicalized existing aliases in runtime references (52→53, 159→158, 305→225, 342→198, 344→343, 414→324) without deleting source rows.
- New totals: 399 master rows, 388 unique canonical items, 382 canonical source records, 11 aliases, 599 runtime group references, 106 subgroups, and 616 subgroup references.
- Kept the 316/412 food wording/source variant separate pending exact wording and multi-context record design. No APK or emulator.

## 2026-12-27 — V12 thematic subgroup coverage completion

- Added 39 curated thematic subgroups across the existing parent groups, reusing 96 existing canonical record placements.
- Organized morning/evening adhkar, sleep recitations, repentance, isti'adhah, Friday/seasons, family, salawat, travel, divine names, tasbih, hardship, prayer positions, prophetic comprehensive supplications, weather, food, mosque entry, and funeral supplication.
- Reduced unassigned subgroup placements from 98 to 2. Kept record 343 (Istikhara) outside a Rizq subgroup and record 196 (general refuge) outside a Travel subgroup rather than forcing unrelated classifications.
- Final totals: 399 master rows, 393 unique items (383 canonical source records + 10 curated runtime additions), 28 parent groups, 605 runtime group references, 106 subgroups (42 source-derived + 64 curated), and 620 subgroup references (410 source-derived + 210 curated).
- Resolved exact duplicates 342 → 198 and 414 → 324 while preserving both alias rows and all source evidence. Kept five exact-text/count-context conflicts and one wording-variant pair pending dedicated count/source reconciliation.
- Parent group item lists, source-matrix memberships, master text, counts, sources, and editorial statuses were preserved. No new dhikr records, no source reclassification, no APK or emulator.

## 2026-12-27 — Quranic light, sovereignty, insight, and opening verses

- Added Quranic records 415–422: An-Nur 24:35 and Ali 'Imran 3:26 are now linked to morning, evening, and daily adhkar; Al-An'am 6:104, Yusuf 12:108, Al-Hajj 22:46, and Al-Qiyamah 75:14 form the daily insight/seeing subgroup; Al-Fath 48:1 and Fatir 35:2 extend the daily opening/mercy subgroup alongside existing Al-Fath verses 20 and 24.
- Added three curated daily subgroups while preserving all existing parent/source memberships and canonical single-record storage.
- The verses have no fixed count or special morning/evening virtue asserted; repetition remains open and the displayed 1 is a UI default only.
- Verified totals: 399 master rows, 395 canonical records, 606 group references (603 canonical placements), 67 subgroups, 524 subgroup references (410 source-derived + 114 curated), including dedicated morning/evening light-and-sovereignty subgroups.
- No APK or emulator.

## 2026-12-27 — Daily Plan Legacy presentation isolation

- Introduced a typed core-domain adapter for the historical Daily Plan payload fields still needed to display old Adhkar and Quran tasks.
- The V2 dashboard no longer reads `legacyPayload` directly; it receives deduplicated membership IDs, a typed Quran target, and an immutable Adhkar snapshot from the adapter.
- Added four adapter regression tests, including fail-closed handling of unknown Quran target kinds.
- Kept migration/serialization compatibility and closed-day history intact; no historical data was deleted.
- Exact-main CI is the remaining acceptance gate. No APK or emulator.

## 2026-12-27 — V12 multi-group content and subgroup expansion

- Purification: reused canonical record 320 for the post-wudu shahada and supplication; linked existing restroom entry/exit records 236 and 237 without duplication.
- Food and drink: added record 412 for saying “Bismillah” before eating and “Bismillah awwalahu wa akhirahu” if the initial remembrance is forgotten (Bukhari 5376; Muslim 2022; Abu Dawud 3767; Tirmidhi 1858).
- Illness: added record 413 for the supplication when visiting a sick person, preserving the hadith's seven repetitions and context (Abu Dawud 3106; Tirmidhi 2083).
- Travel: added record 414 for the return-from-travel remembrance (Muslim 1342).
- Added 13 curated subgroups to surface existing Quranic supplications, rizq verses/duas, ruqya/protection entries, and post-prayer adhkar. Source-derived memberships and all 28 parent groups remain intact; weak reports remain clearly labeled.
- Current content totals: 391 master rows, 387 canonical dhikr, 594 runtime group references (591 canonical placements), 62 subgroups (42 source-derived + 20 curated), and 510 subgroup references; 98 parent items remain unassigned to a subgroup and are preserved in their parent groups.
- Exact-main CI is the acceptance gate. No APK and no emulator.

## 2026-12-26 — V12 quality follow-up closure and regression tests

- Source JSON retains 388 source rows and 579 original matrix memberships. Three explicitly linked duplicate aliases (52→53, 159→158, 344→343) now import as 385 canonical dhikr and 576 non-duplicated group placements; original source rows and group matrix remain unchanged.
- Completed the 12 flagged quality follow-ups: restored the complete reviewed text for 342; clarified count paths for 191/192; removed unsupported fixed-count implications from 249 and 272–282; cleaned misleading display labels while retaining original names, count variants and source annotations.
- Open/flexible repetition settings now import as user-selectable instead of being accidentally fixed at one.
- Added unit coverage for duplicate alias resolution, canonical placement union, source matrix retention, complete reviewed wording, safe count options and ijtihadi preservation; updated Android asset acceptance counts.
- No source row, original excerpt, source reference or group membership was deleted/reclassified. No APK and no emulator.

## 2026-12-26 — Calendar category indicators

- Calendar days now display separate planned counts for Adhkar, Quran and Prayer instead of only one combined count.
- The same counts are available in accessibility descriptions and are sourced from the V2 projection/archive, without borrowing progress from unavailable dates.
- Added projection coverage and updated monthly persistence fixture to 13, 14 and 15. Exact-head CI remains pending; no APK or emulator.

## 2026-12-26 — Shared monthly day picker

- Added one reusable 1–31 selectable day grid to Adhkar, Quran and Prayer monthly schedule editors.
- Multi-select supports dates such as 13, 14 and 15; empty selections are rejected and the domain test covers the selected days across months.
- Unified calendar remains open while the selected day's requirements refresh below it.
- Await exact-main verification; no APK or emulator.

## 2026-12-26 — Unified Daily Plan calendar

- Selecting a date no longer closes the calendar; the selected day's Adhkar, Quran and Prayer requirements refresh below it.
- Daily, weekly and monthly rules share the same calendar projection. Multi-day monthly schedules (such as 13, 14 and 15) are supported across all three plan axes.
- Exact-main CI and recurrence save/restore checks remain pending. No APK or emulator.

## 2026-12-26 — Daily Plan recurrence editor improvements

- Adhkar schedules now allow multiple monthly days and an independently selected annual month/day.
- Quran and Prayer schedules now allow an independently selected annual month/day.
- Annual February 29 behavior follows the domain rule: it occurs only in leap years.
- Corrected active Daily Plan documentation to identify V12 as the runtime encyclopedia source.
- Exact-head CI verification pending; no APK or emulator.

## 2026-12-26 — V12 group selection fix

- Centralized source-group/subgroup selection transitions in the domain layer and wired the group editor to use it.
- Added tests proving parent and subgroup selections can be checked, unchecked, replaced, and re-added without stale preselected state.
- Full verification is pending; no APK or emulator.

## 2026-12-26 — Remove stale V11 test dependencies

- Updated the content-package codec test to validate the active V12 encyclopedia asset and its canonical import counts.
- Reworked the supplemental content merge test to use self-contained fixtures, removing its dependency on the retired V11 asset.
- Exact-main verification is queued; count-conflict/per-group override behavior remains open. No APK or emulator.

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

## 2026-12-26 — V12 source-group composition wiring

- Global group create/edit now offers V12 source groups and expandable source subgroups, alongside saved user groups and the canonical library fallback.
- Source selections are stored as stable V12 group/subgroup references in user-group schema v4. Direct library IDs remain separate; the resolved canonical membership list is ordered and deduplicated.
- The direct library picker now exposes one option per canonical record, removing legacy placement-ID duplicates from group authoring.
- Legacy user-group schema v2/v3 remains readable without losing existing member IDs. No V12 source text or taxonomy was modified.
- V12 import validates group-catalog membership against the master matrix, validates subgroup membership coverage, and protects stable V12 subgroup IDs from legacy projection overwrite.
- Count-conflict resolution, complete cross-source manual ordering, and exact-head CI remain open. No APK or emulator.

## 2026-12-26 — V12 source activation and import foundation

- Activated the approved V12 JSON asset in the app and Daily Plan instead of the absent V11 asset; verified its exact Git blob fingerprint.
- Imported official source group IDs/order and all source subgroup references, including overlapping subgroup membership, without copying dhikr text into groups.
- Preserved blank authored names, explicit versus fallback ijtihadi counts, flexible count metadata, and multi-part repetition components.
- Extended the local content-package codec and validator; updated V12 tests and kept legacy V11 parser compatibility through a small inline fixture.
- V12 group-composition UI, count-conflict handling, and legacy group-authoring isolation remain pending verification and implementation. No APK or emulator.

## 2026-12-26 — Unified group composition editor

- Combined saved-group composition and individual dhikr selection into one group create/edit dialog.
- Removed the separate group-inclusion dialog and duplicate row-level action.
- Group details, ordered direct members, and included-group references now save atomically; references reuse source records without copying.
- Added cycle-safe candidate filtering and a domain regression test. Exact-head verification pending; no APK or emulator.

## 2026-12-26 — V12 count integrity and group-label correction

- Kept blank adhkar names blank; content preview is separate from the authored name, and internal IDs are not user-facing labels.
- Preserved overlapping source-subgroup placements while retaining deduplication in custom-group resolution.
- Normalized editable defaults for IDs 187 and 205 to four repetitions without overwriting legacy source numeric_count fields.
- Added component-level count data for multi-part adhkar IDs 207, 244, 253, and 268.
- Verified 388 unique items, 28 source groups, 579 memberships, 42 subgroups, zero group/subgroup coverage errors, and zero invalid count settings. No records or text removed.

---

## 2026-12-26 — V12 subgroup index and composite-group schema

- Added 42 source-derived subgroups across the 28 existing source groups, retaining canonical item references and explicitly tracking items without a source subgroup.
- Added the custom composite-group schema: select groups/subgroups first, deduplicate by canonical item ID, preserve selection order, allow manual reorder and direct-library fallback, and require explicit resolution for conflicting inherited counts.
- Preserved all existing adhkar content, source group memberships, count settings, editorial reviews, and the legacy `by_sheet` projection. JSON read-back validation passed (388 unique items; 579 group memberships; zero subgroup coverage or group-reference errors).

---

## 2026-12-26 — Quran schedule validation

- Prevented saving a Quran weekly schedule without selected weekdays.
- Included the schedule end date in Quran save validation, matching Adhkar and Prayer.
- Exact-head verification pending; no APK or emulator.

---

## 2026-12-26 — Responsive schedule and Adhkar group cards

- Arranged the five schedule frequencies in two responsive rows for phones and tablets.
- Increased named Adhkar group header size and added colored 3D elevation; kept individual reading cards and their counter/progress behavior unchanged.
- Applied restrained 3D depth across the three creation cards and the Quran target cards.
- Exact-head verification pending; no APK or emulator.

---

## 2026-12-26 — Daily Plan visual and terminology cleanup

- Removed the remaining user-visible routine/non-routine terminology from active Adhkar, Quran, and Prayer editors and status messages.
- Added restrained 3D depth and distinct axis tinting to the Create cards; Quran cards use larger canonical titles, direct reader entry, return-state restoration, and completion indication.
- Kept V1 models isolated as migration-only and preserved all historical/progress stores.
- Exact-head verification pending; no APK or emulator.

---

## 2026-12-26 — Daily Plan group-first schedule redesign

- Replaced the routine/non-routine creation split with one create action for Adhkar, Quran, and Prayer; recurrence is selected inside the editor (once/daily/weekly/monthly/yearly).
- New Adhkar groups now start with name confirmation, then a collapsed V11 selector that supports group, subgroup, and individual selections, including combining existing groups and individual canonical records.
- Quran targets are large, colorful, tappable 3D cards with canonical Surah/Juz/Hizb/page-range titles. Reader return restores date, workspace, axis, scroll position, and last-opened group; completed targets show a check.
- Marked V1 dashboard/task structures as migration-only; retained historical records and V2 progress/closure/prayer stores without destructive migration.
- Verification-only Actions run is being triggered for exact main head. No APK or emulator was run.

---

## 2026-12-26 — Unified Adhkar card design

- Added a global New / Classic Adhkar card selector in Appearance Studio, persisted across launches; New is the default.
- Applied the new card presentation to ordinary Adhkar reading and Daily Plan sessions while preserving the prior card as a settings-selectable fallback.
- Restored the previous card's missing actions and information in the new design: favorites, notes, personal edits, trash, reorder, completion swipe, source/virtue/repetition details, verification status, and accessible responsive behavior.
- Added preference default and persistence tests. Verification-only GitHub Actions run `51930993462` is in progress; APK and emulator were not run.

## 2026-12-26 — Daily Plan content-source compatibility

- Restored V11 as the active app content source to preserve the canonical IDs referenced by existing Daily Plan entries.
- Kept V12 separate and inactive pending completion of its documentation/review and explicit approval to merge.
- No APK or emulator run; verification pending.

## 2026-12-26 — Route Daily Plan to its dedicated card

- Daily Plan reader sessions now render `DailyPlanAdhkarCard` instead of reusing the ordinary `AdhkarReadingCard` layout.
- Ordinary adhkar browsing remains on its existing card; the two presentation paths are isolated.
- The Daily Plan card receives the selected adhkar text color while preserving contrast checks, target-first counter, and completion indicator.
- Exact-head verification pending; no APK or emulator run.

---

## 2026-12-26 — Build 37: Daily Plan card and text themes APK

- User-requested signed APK packaging from the verified `main` head after Kotlin compilation, unit tests, Android test compilation and lint passed.
- Includes the Daily Plan Adhkar completion marker (filled green circle with white check / outlined incomplete circle) and six preset card text colors plus the custom HEX picker.
- No new V12 content merge; existing V12 content is unchanged by this packaging request.
- Emulator execution remains disabled. APK upload is pending the build workflow.

---

## 2026-12-26 — Daily Plan Adhkar card text themes

- Added six ready-made writing-color themes for the Daily Plan Adhkar card: زمردي، أزرق، تركواز، بنفسجي، عنّابي، وعنبر.
- Preset selection persists through the existing adhkar text-color setting; the custom gradient color picker and HEX workflow remain available.
- Existing contrast enforcement is retained. No card layout, header, counter, or plan behavior was changed.
- Verification pending; no APK or emulator run.

---

## 2026-12-26 — V12 full authenticity audit

- Completed detailed source review of all 388 canonical V12 records and recorded decisions for wording, hadith grading, context, count, timing, variants, weak/disputed reports, athar, ijtihadi awrad, and duplicates.
- Identified 14 incomplete Quranic entries, three truncated supplications (305, 343, 350), and composite record 342 requiring separation; all 14 verses and three supplications have since been completed in the V12 JSON. Full report: [V12 authenticity audit](docs/content/V12_DHIKR_AUTHENTICITY_AUDIT_2026-12-26.md).
- This commit updates documentation only; the V12 JSON and app importer have not yet been corrected from the audit. No APK or emulator run.

---

## 2026-12-25 — Daily Plan group visibility and ijtihadi settings consolidation

- Fixed stale Daily Plan adhkar visibility by including the session hidden/dismissed sets in the Compose projection cache keys. Completed groups continue to reset active counters by design; target counts and cumulative totals are preserved.
- Made **إدارة الأذكار** the only entry point for ijtihadi count settings, bringing global enable, rules, group-level values, and per-placement overrides together.
- Removed the duplicate ijtihadi controls from general Settings without deleting or renaming stored preference keys.
- Added a regression test for restoring all completed-group members after temporary visibility state is reset.
- Added verified persistence/read-back for group target edits. Verification pending; no APK or emulator run.

---

## 2026-12-25 — Daily Plan Adhkar card redesign correction

- Replaced the active Daily Plan V2 use of the legacy `AdhkarReadingCard` with a dedicated `DailyPlanAdhkarCard` layout.
- Preserved group/dhikr hierarchy, Arabic text presentation, target editing, counter actions, and target-first display (`10 / 2` = target 10, achieved 2).
- Connected the dedicated card's text to the already persisted adhkar text-color preference with contrast protection. Existing app primary/secondary text color pickers and persistence were confirmed; no duplicate preference path was introduced.
- Adhkar still has one add entry point; recurrence or one-time scheduling is selected within the editor. Quran and Prayer flows are unchanged.
- Verification pending; no APK or emulator result is claimed.

## 2026-12-25 — Daily Plan Adhkar reading-card refinement

- Reused the existing Adhkar reading card in Daily Plan; no parallel card implementation was added.
- Added group name and in-group dhikr sequence to the header, preserving the existing dhikr title and reader content.
- Daily Plan counter now reads target/completed, target number opens the existing target editor, and the increment action stops at target with an `اكتمل` state.
- Added shadow-free layered 3D edge strokes only for Daily Plan cards. Persisted target changes through the V2 Adhkar rule repository.
- Quran, Prayer, and bubble paths were untouched. No APK or emulator was run; no-APK quality verification is pending.

## 2026-12-25 — Work status reconciliation

- Corrected stale roadmap status: Daily Plan Adhkar phone-width/responsive review and appointment editor review are complete; prior-day progress isolation is implemented and regression-covered.
- Confirmed source verification passed on product-code head `7c899d9` (run `51761583136`); subsequent commits through `814b51c` contain no Kotlin product-source changes.
- Historical PRs are not reopened as tasks. No APK or emulator run was started for this correction.

## 2026-12-25 — Daily Adhkar progress integrity

- Daily Plan sessions now resolve explicitly customized per-dhikr targets before falling back to ijtihadi or standard defaults.
- Group progress cards read date-scoped cumulative totals, so completion/reset of active presentation counters does not erase the day's achievement display.
- Contextual session reset now clears only the completed member IDs in that group context; unrelated active members, cumulative totals and event replay protection remain intact.
- Added instrumentation regression coverage for scoped reset and cumulative totals. Improved long group-name wrapping on narrow screens.
- Appointment source identity remains explicit (`ROUTINE` vs `SCHEDULED`) during edits, independent of recurrence type. Responsive review is ongoing. No APK or emulator run.

## 2026-12-25 — Daily Plan verification and legacy audit

- Kotlin compilation, unit tests, Android test compilation, and lint passed on commit `c2178db` (run 51727498352).
- Quran offline tafsir package collection and publication passed (run 51727498215).
- Confirmed V1 migration still relies on `DailyPlanMigrationDryRun`, `DailyPlanVerifiedMigrationReader`, and typed `LegacyDailyPlanTaskMapper` compatibility. The legacy dashboard-named file has no Compose screen, but its task/store helpers remain test dependencies; source removal is deferred until test migration preserves coverage.
- No APK or emulator was run.

## 2026-12-24 — Appointment management completion pass

- Added appointment filters for all, today, other active days, and paused entries.
- Editing an appointment hydrates its original recurrence, date range, time, and linked group state.
- Recurrence and end-date changes are persisted through the V2 Adhkar rule repository. When a schedule change affects one item in a shared rule, that item is split out so sibling adhkar keep their original schedule. This now covers routine rules, scheduled rules, and group links.
- Added regression coverage for both routine and scheduled multi-item recurrence isolation.
- The active count includes enabled future-start appointments.
- No APK or emulator run. Quality verification for the latest pass is running.

## 2026-12-24 — Isolate recurrence edits

- Schedule changes to one Adhkar item now split it from a shared multi-item rule so sibling items keep their original schedule.
- Added regression assertions for this isolation.

## 2026-12-24 — Persist appointment recurrence edits

- Connected the Adhkar editor's recurrence and end-date values to the V2 rule repository for existing items and group links.
- Preserve the original recurrence anchor/interval when unchanged; added a regression test for weekly recurrence and end-date updates.
- No APK or emulator run; CI verification pending.

## 2026-12-24 — Appointment UI completion pass

- Added filters and counts to My Appointments.
- Fixed edit-form hydration so existing adhkar recurrence and end-date settings are visible instead of presenting misleading defaults.
- CI verification pending; no APK or emulator run.

## 2026-12-24 — Legacy Daily Plan cleanup (safe first pass)

- Scanned all Kotlin/Java production source files for references to the legacy Daily Plan support code.
- Removed the unused `DailyPlanSchedulePreferencesStore`; retained its data model because unit tests still cover it.
- Confirmed the active app entry uses Daily Plan V2. Kept legacy task/store helpers because unit and instrumentation tests still depend on them; full source removal is deferred until those tests are migrated.
- No APK or emulator was run. CI verification is pending.

## 2026-12-24 — Cross-screen shading audit deepened

- Recorded verified runtime defaults and call paths: glass is disabled by default in AccessibilitySettings, but enabled glass couples opacity/glow to both gradients and a minimum shadow in the shared surface.
- Identified additional active contributors: icon tile 0.5dp minimum shadow, HomeQuickAction 1dp minimum, Daily Plan 1dp axis/selected surfaces, and optional Home ELEVATED 5dp/6dp cards.
- Distinguished actual shadows from alpha gradients in Adhkar reading surfaces and from the flat Prayer countdown surface.
- Defined the permanent shared fix contract: independent fill/tint/glow/shadow/state channels, explicit depth tokens, zero-shadow defaults and no stacked elevation. No UI behavior changed and no APK was built.

## 2026-12-24 — Cross-screen shading audit accepted

- Accepted a cross-screen shading investigation for the upcoming release (issue #250). Added an architecture audit document recording confirmed shared glass/elevation/gradient sources and the permanent-fix direction. This commit records scope and evidence only; no UI behavior changed and no APK was built.

## Unreleased — 2026-12-24 (Unified Adhkar drag engine — final migration)

- Completed migration of the identified Adhkar reorder surfaces to the shared vertical/horizontal Compose drag engine.
- Added source-row targeting and edge auto-scroll for reader, drawer, group tree and member editor lists where scroll state is available.
- Removed duplicate direct gesture implementations from migrated Adhkar surfaces; existing data and persistence formats remain intact.
- Final verification is pending. No APK or emulator was run.

## Unreleased — 2026-12-24 (Unified Adhkar drag migration)

- Added a single shared Compose drag lifecycle for Adhkar reorder surfaces, with vertical/horizontal axes, stable sibling targets, consistent cancellation/drop handling and optional edge auto-scroll.
- Migrated landing collections/subgroups/user groups, user-group tree management, selected-member ordering, reader items, drawer categories and matrix group headers to the shared engine.
- Routed sibling move operations through the shared domain ordering policy and kept existing persistence/data formats intact.
- Removed superseded direct gesture implementations from migrated surfaces. CI verification is pending; no APK or emulator was run.

## Unreleased — 2026-12-24 (Unified Adhkar reorder foundation)

- Documented the unified reorder architecture and selected the existing validated group-tree persistence operation as the closest repairable base; no restart or destructive cleanup.
- Added a shared core-domain reorder policy for stable-ID movement, sibling-scope validation, exact membership and visible-order merging; added focused unit tests.
- Routed reader reorder persistence through the shared merge policy and expanded reader ownership validation to recursively include nested and composite groups.
- Landing, management-panel and group-editor drag gestures remain to be migrated. No tests/CI verification, APK or emulator validation is claimed.

## Unreleased — 2026-12-24 (Focus counter lint follow-up)

- Rewrote the focus-mode increment callback's progress update as explicit map-copy, map-write and state-assignment statements. This avoids the `SuspiciousIndentation` false-positive without changing counter values, event recording or persistence behavior.
- The preceding verification run completed Kotlin compilation, unit tests and Android test compilation, then failed at Android Lint. The first lint report pointed to the focus-counter update; a fresh verification-only run on this exact `main` head is still required before closing the quality gate.
- No APK, emulator or device validation is intended for this pass.

## Unreleased — 2026-12-24 (Focus counter lint correction)

- Latest verification reached Kotlin compilation and tests, then failed on two `SuspiciousIndentation` lint errors in the Focus Mode increment/decrement callbacks in `MainActivity.kt`.
- Corrected both callback indentation points on `main` in commit `4237380fc15ffadb85fb8ca3f58e83c9027ad766`. A fresh verification-only run is required; no APK or emulator is intended.

## Unreleased — 2026-12-24 (Composite group-link compile correction)

- Fixed the missing user-group-tree refresh callback in the Daily Plan V2 content composable, unblocking the new composite-group save/rollback code path at Kotlin compilation level.
- The previous verification run exposed this compile error; verification must be rerun against the corrected main head. No APK or emulator validation is claimed.

## Unreleased — 2026-12-24 (Composite Adhkar groups + Daily Plan links)

- Added ordered references between user groups, recursive expansion, canonical-ID de-duplication, and validation against missing references or cycles; existing V2 group data remains readable.
- Group management can include any existing groups without copying or mutating their content.
- Daily Plan authoring can select an existing group or create a named composite group from selected groups, then save a reference-only link with independent schedule metadata. A newly created group is rolled back if its plan link cannot be saved.
- Daily Plan View displays canonical group links instead of the old mixed group/individual Adhkar presentations; legacy plan rules and progress records remain stored.
- Added tests for composite membership and independent schedule links. Test execution and compile verification are still pending.

---

## 2026-12-24 — Daily Plan performance optimization (partial)

- Reduced repeated work in the V2 Daily Plan: projection rows are grouped by placement in one pass; user-group sibling IDs and canonical-dhikr primary V11 placements are indexed once and reused.
- No data model, progress storage, counter semantics, group membership, ordering, navigation, or Quran/Mushaf behavior changed.
- This is an initial optimization only. The View still eagerly composes the full section/group/card tree; a lazy-list refactor and runtime verification remain outstanding. No APK or device validation is claimed.

---

## Unreleased — 2026-12-24 (Daily Plan performance investigation)

- Indexed installed Mushaf Ayah references for Juz/Hizb and Surah Ayah counts, removing repeated full-list scans.
- Indexed V11 canonical Dhikr, placements, and reader options once per content revision to reduce repeated list searches while rendering plan items.
- These are source-level optimizations only. The reported missing Adhkar groups are still under investigation, and full-screen lazy rendering, compilation, tests, APK, and device validation are not yet complete.

## Unreleased — 2026-12-24 (View workspace fit + accessible touch targets)

- Removed horizontal scrolling from Daily Plan View group action chips; chips now stack within the available width.
- Expanded both Daily Plan reorder handles to 48dp touch targets while preserving compact 24dp visible grips.
- Build 28 was superseded/cancelled during Gradle assembly and produced no APK. Build 29 is the next full-head compile and signing gate.

---


## Unreleased — 2026-12-24 (Daily Plan responsive Create + Achievement)

- Build 27 passed exact-main APK assembly and package/version/signing verification. No tests or emulator were run.
- Refactored Daily Plan Create into reusable axis cards; wide layouts use a three-card row, narrow layouts stack the cards.
- Achievement now shows separate Adhkar/Quran/Prayer progress surfaces with axis-specific colors and tracks.
- Centralized Daily Plan geometry tokens, raised axis contrast target to 4.5, and removed duplicated elevation.
- Build 28 is the next compile/signature gate; device review is still pending.

---


## Unreleased — 2026-12-24 (Emerald Sanctuary visual pass + Daily Plan V2)

- Elevated the Daily Plan V2 workspace, hero/date/navigation header, Create cards, View groups/items, and Achievement summary.
- Added light/dark-aware Adhkar, Quran, and Prayer axis accents using emerald, matte gold, and calm blue.
- Strengthened Adhkar reader-card elevation/frame and the personal counter surface.
- Fixed the missing Compose background import that blocked Build 26 compilation. Build 26 failed before APK verification/upload; Build 27 is the next exact-main signed APK gate.
- No plan data, counters, targets, progress stores, closure/archive behavior, navigation, package identity, signing identity, or Mushaf changes.

---


## Unreleased — 2026-12-24 (Adhkar content color + Daily Plan V2)

- Adhkar Arabic body, title, virtue/source details and completion status now use theme-aware, contrast-checked color roles.
- Personal counter is visually separated from the card body; completed and target values are differentiated, including focus mode.
- Daily Plan V2 Create cards now distinguish Adhkar, Quran and Prayer with coordinated axis colors. View groups, headings, progress controls, drag affordances and embedded adhkar cards follow their axis color.
- Framed the date header/navigation with the approved matte elevated surface language. No changes to plan rules, progress, closure/archive, session gateways, navigation or stored data.
- Compile, light/dark device review and Build 26 remain pending.

---

## Unreleased — 2026-12-23 (Adhkar reader correction batch)

- Personal counter now displays **completed / target** on one line; footer spacing and button height are reduced.
- Slightly increased vertical padding inside the adhkar reading card; completion status is centered between two short rules on one line.
- Expanded the drag handle's touch target to 44dp and aligned reorder targeting with the rendered list.
- Global/category target recalculation now retains each placement's resolved ijtihadi rule/override count instead of falling back to source defaults.
- Added regression tests for resolved ijtihadi targets surviving global and category default changes.
- Build 25 is the next APK-only gate; no tests or emulator in that workflow.

---

## Unreleased — 2026-12-23 (Adhkar target retention and completed-list reset)

- Personal target values are now honored from their existing saved keys even when the legacy custom-target marker is absent; target changes from the reader and settings use synchronous commits.
- Added a configurable completed-list reset cycle: incomplete lists retain their state; fully completed lists reset and reappear only after exit and re-entry.
- Added scope choices for parent collections with their subgroups, or subgroups independently, plus a manual single-subgroup reset action. The scope selected when completion is queued is honored on re-entry even if the setting is changed in between.
- Fixed the same-route return path so a completed list queued before leaving to Home is reset when that same list is opened again.
- Manual subgroup reset no longer removes an already queued parent-collection reset.
- Resetting progress does not change target values or historical counter activity. Daily Plan and Prayer session gateways remain separate.
- Reused existing progress and visibility stores; no schema migration, new route, dependency, package-ID or signing change.
- Source-only implementation on `main`; no compile, tests, APK, emulator, or device validation performed.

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

## Unreleased — Daily Plan V2 cross-module counter smart-cast fix (2026-12-23)
- Replaced two unstable smart casts of the public nullable `adhkarProgressContextId` property with safe nullable context extraction.
- Group-context counters remain isolated; legacy counts are used only when the context ID is blank or absent.
- Build 20 run `51340801602` succeeded; signed APK package/version/signature verified. No emulator or tests were run.

## Unreleased — Mushaf three-stage page presentation and Build 20 recovery (2026-12-23)
- Kept the default Hafs reader and existing settings as stage 1, reducing outer and page-card margins to near zero.
- Added stage 2: keep the page frame and Juz/Hizb/page/Surah footer cards, hide the top toolbar, and expand the page viewport.
- Added stage 3: hide toolbar/footer and remove inner/outer card frames and the QVP page frame, without changing page data or printed layout.
- Stage changes are pinch-driven at the fitted page; native zoom/reflow remains available when zoomed.
- Repaired the Daily Plan V2 resolver callback scope and missing progress-model import that blocked the previous Build 20 Kotlin compile.
- Build 20 run `51340801602` succeeded; physical-device acceptance remains pending. No emulator was used.

## Unreleased — Daily Plan V2 recurring reminder scheduling (2026-12-23)
- Audited V2 reminder scheduling, receiver revalidation, notification availability checks, deferred replay, and boot/time-change restoration.
- Fixed the rolling-window refresh so recurring weekly, monthly, and yearly plan items are discovered even when no reminder is due in the next two operational dates.
- Build 20 APK-only packaging subsequently succeeded; no emulator or tests were run.

## Unreleased — Daily Plan V2 group membership/order (2026-12-23)
- Merged the group-context work into `main` (PR #249, merge commit `226a2d3`).
- Persisted V11 canonical Adhkar membership in existing user groups when authoring V2 plan rules.
- Ordered group shortcuts and group items using the saved hierarchy and membership order.
- At the time of the merge, no tests, compilation, device checks, or APK build had been performed; Build 20 later succeeded.

---

## Unreleased — Daily Plan V2 Adhkar group-scoped authoring and counters (2026-12-23)
- Connected V2 Adhkar authoring to the existing user-created group hierarchy.
- Made source-placement duplicate checks group-aware so one canonical dhikr can be scheduled in more than one group.
- Added optional group and progress-context identity to V2 Adhkar plan items and projection deduplication.
- Added schema-2 date-scoped group counters with backward-compatible schema-1 reads; existing canonical counts remain intact.
- Connected V2 Adhkar cards and completion summaries to group-scoped counters.
- PR #249 is merged into `main` (merge commit `226a2d3`). Build 20 later passed after resolver-scope, progress-model import, and nullable-context smart-cast fixes.

---

## Unreleased — QVP page lifecycle and word-meanings download progress

- Fixed QVP page cleanup to retain the active Android page-view reference when the previous page is disposed after a replacement has already been attached. This addresses the reported crash after changing Mushaf page/frame appearance settings; device validation is still pending.
- Added explicit verification and installation progress stages for the Quranics word-meanings package, so the download center no longer appears stuck at 99% while checksum validation and installation run.

## Unreleased — Mushaf page card/frame alignment
- Align the 3D card around the Mushaf page inward when the official native page frame is enabled; restore its normal size when the frame is disabled. Footer and Surah title cards are unchanged.

## Unreleased — Build 20 Mushaf crash isolation
- Changed the newly added Quran.ws ornament layer to opt-in (default OFF) so a fresh install opens the existing native Mushaf renderer without activating the new ornament path. The feature remains available through its settings; footer and in-page 3D cards are unchanged.
- This is a containment step, not a confirmed root-cause fix. Device logcat is still needed if the plain reader path also crashes.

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

## 2026-12-22 — Latest-main Quran and Daily Plan integration

- Ported the remaining safe PR #230 fixes onto the current mainline without reverting newer work: robust per-surah catalog fallback, Quran View routing after save, full-field tap targets for Surah/Juz/Hizb selection, clarified Juz expand/open actions, and direct share actions from the ayah marker and share icon.
- Preserved the current mainline Quran share format and optional source/license setting rather than replacing them with the older PR text format.
- Created `baseline/Q3-reference-2026-12-22` at the pre-integration main commit as the protected Q3 reference.
- No tests run. APK build pending.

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

## 2026-12-22 — Build 20 candidate

- Completed the requested Mushaf header/footer and page-number 3D corrections; removed the incorrect ayah-number 3D treatment.
- Quran text share now follows `{آية القرآن} [السورة : رقم الآية]`; long-press can add the next ayah repeatedly.
- Share controls are scrollable; preview shows the selected ayah(s), with centered content and height based on actual content.
- Daily Plan V2 Create lists all saved Quran targets behind an expand/collapse control.
- Exact-head unit tests, Kotlin compilation, Android test-source compilation, and lint passed on the source head before the Build 20 release trigger.
- Build 20 / emulator gate pending. Daily Plan View → Surah → Mushaf crash remains open pending runtime evidence.

---

## 2026-12-22 — Post-Build 19 acceptance fixes

- Refined Mushaf header/footer hierarchy: removed the Hizb header badge, aligned Juz/Hizb in one footer line, and moved the 3D raised card treatment to the page number.
- Disabled the 3D ayah-number medallion.
- Standardized Quran text sharing as `{verse} [Surah : ayah]`; added repeated next-ayah selection from long press and prevented the selection label from wrapping.
- Made the share customization panel scrollable and centered the full content block in a content-sized share card.
- Moved the created Quran surah/wird list into the Daily Plan V2 Create editor behind an expand/collapse control.
- The reported View → Surah → Mushaf crash remains open pending runtime diagnosis/device acceptance. The V2 session handoff now has failure logging and a safe return to the plan.
- No APK was built; Build 19 is older than these source changes.

## Unreleased — post-Build 19 acceptance fixes (2026-12-22)

- Removed the floating Hizb badge and moved Juz/Hizb to a single-line wider footer card.
- Moved the 3D treatment to the page number; removed the 3D ayah-number overlay/settings.
- Improved multi-ayah selection, repeated next-ayah addition, and one-line selection controls.
- Standardized Quran text share as `{exact text} [Surah : Ayah]`.
- Made share customization scrollable and added selected-ayah preview.
- Daily Plan Create now lists all saved Quran rules, not only the selected date's projection.
- Guarded and logged synchronous Daily Plan → Mushaf handoff failures.
- Exact-head verification and device acceptance are pending; no APK was built.

---

## 2026-12-22 — Build 19

- Verified signed Q2 debug APK from main commit `f40d59e23613ef31cd7f9857c08b0b19909ab350`.
- Confirmed package `ai.bfb.azkar.debug`, version `0.3.0-dev`, build `19`, and unchanged signing certificate.
- Added QVP-aligned 3D ayah-number medallions with independent visibility/depth settings.
- Completed the Quran share-card sizing and customization consistency pass, retaining surah/ayah references and removing circular ornaments.
- Build workflow #51033612975 passed APK assembly, package/version/signature verification and artifact upload. Device acceptance remains pending.

---

## Unreleased — Q2 final Mushaf/share pass (2026-12-22)

- Added configurable raised 3D ayah-number medallions with depth and enable/disable settings.
- Share images now size their height to selected content within each template's minimum dimensions.
- Removed the remaining circular ornament from share cards.
- Text exports always include the surah/ayah reference, including when Quran text is excluded.
- Image customization now remains consistent across preview, direct sharing and multi-image ZIP export.

---

## Unreleased — Q2 Mushaf interactions and share studio (2026-12-22)

- Fixed a false tafsir package validation gate: the validator no longer requires a policy-review date that the existing package generator does not write into LICENSE.txt. Pinned archive SHA-256 and remaining provenance/integrity checks stay enabled.
- Rebuilt the long-press ayah action surface as 3D Share / Listen / Note cards.
- Connected Listen to the existing Quran player; vertical swipe up shows it and swipe down hides it while preserving page space.
- Added a compact 3D Juz/Hizb card using the existing reader settings.
- Unified text and image sharing in the current share studio, with selectable Quran text, translation, tafsir and word meanings.
- Standardized verse display as `﴿الآية﴾` followed by `(سورة الاسم: رقم الآية)`.
- Removed the lower image-card circle and wrapped supplemental source metadata within the frame; card height adapts to content. Added background presets, font-size scaling, frame-thickness control and optional top ornament.
- Still open: independent 3D ayah numeral treatment/settings and exact-head/device validation. No APK or test run in this pass.

---

## Unreleased — Daily Plan V2 Quran consolidation (2026-12-22)

- Retain one Quran planning path inside Daily Plan V2 for routine and one-time entries.
- Support daily, weekly, monthly and yearly routine recurrence, optional time/end date, and Surah/Juz/Hizb/page-range targets.
- Keep the searchable inline Surah selector and background Quran target resolution.
- Remove unused duplicate `QuranWirdScheduleEditor.kt` and its orphaned imports; no replacement files created.
- Confirm Q2 repair branch is already fully ancestral to `main`; Q1 baseline remains preserved.
- User requested APK. Build 19 APK-only workflow is being triggered from the final documented main commit; no test or emulator run is part of this workflow.

---

## Unreleased — Q2 Quran reader recovery (2026-12-22; no APK)

- Fix native Mushaf long-press resolution when QVP reports a multi-word verse selection, and keep the full action list scrollable.

- Preserved the earlier working Build 19 as Q1 on `baseline/Q1-build19-9517fa5`; Q2 repairs remain isolated on `fix/Q2-quran-reader-recovery`.
- Load the selected verified Mushaf page directly; a missing page 1 or 604 no longer blocks an otherwise valid current page.
- Gate the compact in-reader Quran media player behind the explicit Listen action from the ayah long-press menu, with a persisted enable/disable setting.
- Add independent persisted 3D-card controls for the Quran page, Quran text and Surah name.
- Keep the ayah long-press action list reachable with vertical scrolling.
- No APK, tests, emulator or device validation performed.

---

## Unreleased — V2-only Daily Plan runtime (2026-12-21)

- Removed the legacy Daily Plan dashboard UI and all navigation back to it.
- Switched the home Daily Plan summary, reminder scheduling/validation, notification deep links, and Quran widget progress to V2 projection/progress stores.
- Removed the V1-only calendar provider/month source and obsolete closure coordinator.
- Retained historical task/store and migration evidence internally for lossless recovery; no legacy data was deleted or rewritten.
- PR #228 merged in `94c05001453b57750c97fd92d7ab8b542ab8061f`. Source-level review only; no tests, APK, emulator, or device validation. No package/version/signing changes.

---


## Unreleased — Existing Mushaf settings hub and page-layout repair (2026-12-21)

- Extended the existing Mushaf settings dialog in `QuranReaderScreen.kt` to open its existing page identity/ornament editor, difficult-word colors, tafsir selection, download center and recitation picker; no replacement screen or new source file.
- Fixed the Row hierarchy that kept the Madinah image-page branch nested inside the text-reader container and caused the Build 18 Kotlin `Modifier.weight` RowScope compilation error.
- PR #214 and PR #215 are merged. Build 18 first attempt #50848695285 failed at compilation; corrected retry #50849938736 is in progress.
- VERSION remains `0.3.0-dev`, BUILD_NUMBER remains `18`; package ID and pinned signing identity are unchanged. No emulator or test suite run. Device acceptance and the full approved per-element Mushaf customization design remain open.

---

## Unreleased — Build 17 V2 legacy return-route correction (2026-12-21)

- Return to the originating V2 date after opening the preserved legacy V1 plan from its warning banner.
- Keep normal V1 plan entry/back behavior unchanged.
- Build number advanced to 17 because Build 16 artifact was already produced; version remains 0.3.0-dev and application/signing identity remain unchanged.
- Build 17 APK and device acceptance pending.

---

## Build 16 — V2 legacy-date authoring repair (intermediate APK)

- Keep V2 Create / View / Achievement available when a date contains safely preserved V1 plan data without a verified migration journal.
- Preserve the V1 plan unchanged and show an explicit route to open it; do not auto-migrate, overwrite or merge progress.
- Keep corrupt data, mismatched dates, incomplete staged migration payloads and fingerprint mismatches on the safe fallback path.
- Build 16 APK-only run #50815544347 succeeded; artifact #17442459580. It is not final because the return route from the legacy plan needed one more correction.

---

## Unreleased — Build 16 V2 legacy-date authoring repair (2026-12-21)

- Keep V2 Create / View / Achievement available when a date contains safely preserved V1 plan data without a verified migration journal.
- Preserve the V1 plan unchanged and show an explicit route to open it; do not auto-migrate, overwrite or merge progress.
- Keep corruption, mismatched dates, incomplete staged migration payloads and fingerprint mismatches on the safe fallback path.
- Review 201 branch refs; preserve old refs and keep quran-content as a separate content-publishing source. No branch history was deleted.
- Build number advanced to 16; version remains 0.3.0-dev and application/signing identity remain unchanged.
- Build 16 APK and device acceptance pending.

---

## Build 15 — consolidated integration (2026-12-21)

- Retained one system-Back handler within the Adhkar shelf, matching the toolbar hierarchy and preserving return routes to Daily Plan V2, legacy plan and prayer sessions; removed a duplicate handler in PR #210.
- Added adhkar period editing with safe rule splitting and preservation of sibling items, canonical identity and completed progress.
- Synchronized Daily Plan date navigation with calendar focus; scheduled times display AM/PM.
- Made Quran wird time selection open across the whole field with a 12-hour picker.
- Removed the tafsir Content-Length prerequisite while retaining streamed-size and pinned SHA-256 validation.
- Improved Tajweed digest diagnostics and set IBM Plex Sans Arabic as the default UI font.
- Build number advanced to 15; version remains 0.3.0-dev and package/signing identity remain stable.
- Build 15 APK was successfully assembled and verified in Actions run #50813271412 (artifact #17442938905); no tests/emulator ran, and device acceptance remains pending.

---

## Unreleased — Daily Plan and Mushaf recovery (2026-12-21)

- Centralized every Mushaf entry point so competing routes cannot suppress the reader; page-package completion now refreshes the actual page inventory. Verified QVP pages remain usable without optional QVL letter segmentation.
- Made the current-date legacy fallback explicit and actionable without bypassing the verified V1→V2 migration gate; the exact selected date opens in the legacy plan for view/add/edit.
- Daily Plan adhkar sessions now resolve placement IDs for display and canonical IDs for counters/progress/undo, preserve selected order, and hide dashboard chrome.
- V2 adhkar cards use one repetition counter as completion source; the duplicate completion checkbox is removed. Missing/invalid source count defaults to 1; explicit source options and plan overrides take precedence.
- Responsive legacy plan actions and explicit 24-hour schedule pickers added. Build 14 succeeded on main (workflow #50810190902); no tests or emulator run. Device acceptance remains pending.

---

## Unreleased — Daily Plan V2 four-point closure pass (2026-12-21)

- Added persisted readback verification for V2 rules, date-scoped progress and Dhikr repetition events.
- Connected per-day Dhikr repetition increment/decrement controls to the V2 plan; global counters remain independent.
- Connected built-in prayer completion controls to the typed V2 prayer-accountability ledger; custom goals remain in task progress.
- Confirmed immutable V2 close/archive and achievement read paths; kept V1 migration fingerprinted, staged and non-destructive.
- No automated tests, emulator, APK or device validation run. See `docs/daily-plan/V2_FOUR_POINT_CLOSURE_2026-12-21.md`.

---

## Unreleased — Penpot handoff and Emerald Sanctuary Compose (2026-12-19)

- Merged PR #165 with Penpot-ready RTL screen references, editable SVG component examples and canonical design tokens. Corrected Mushaf paper to pure white (`#FFFFFF`) across shared/light/dark tokens and SVG references.
- Merged PR #166 with the first Android Compose integration: low-opacity geometric home background and matte/opaque defaults for Emerald Sanctuary. Glass remains user-selectable; existing saved preferences are preserved.
- Both PRs passed exact-head Kotlin/unit tests, Android test compilation, Kotlin compilation and lint; stable Debug signing-key verification passed. No APK was built.
- Detailed screen-by-screen Penpot implementation, external Penpot workspace import and physical-device visual acceptance remain open.
---

## Unreleased — 2026-12-19 Quran offline editions, Tajweed and Wird
- Merged PR #146 with settings-route stability, one-time repetition migration, Quran paper samples, Quran Wird recurrence and future-date sequential page projection.
- Added real QVP letter-level Tajweed using the 604 verified QVL layers and official Dar al-Ma'arifa QTD1 v0.3.0 scheme.
- Added four independently packaged, attributed Quranpedia tafsirs: Al-Baghawi, Al-Sa'di and Al-Tabari (6,236 ayahs each), plus Ibn Kathir — Dar al-Kutub (6,228/6,236; eight missing ayahs disclosed).
- Added checksum-pinned WorkManager downloads, atomic private installation, lazy per-surah offline lookup and live-source fallback for uncovered ayahs. ZIP archives and catalog are published on `quran-content`.
- Exact-head PR CI passed; Build 13 is being prepared with the existing pinned Debug signing certificate. Physical-device acceptance and full offline reciter-library management remain open.

## Unreleased — Settings, Quran downloads and Quran Wird
- Settings opens directly over the current destination without switching to the Adhkar screen.
- New-install global repetition fallback is 1 instead of 33; the legacy hard-coded 33 is migrated once, and any newly saved user value is preserved.
- Quran paper options display actual color samples. Tajweed colors use verified QVL letter layers and the official Dar al-Ma'arifa QTD1 scheme; the reader enables the switch only when both are installed.
- Quran Download Center is grouped by Mushaf, Tafsir, Translation, Tajweed, Word meanings and Recitation, with installed items visible by category.
- Added a dedicated Quran Wird editor with a canonical surah dropdown, clock picker, daily/weekly/monthly/yearly recurrence and configurable weekly/monthly/yearly dates.
- Sequential page Wird projects future ranges continuously (for example 1–10, then 11–20, then 21–30 at 10 pages/day).
- Validation and device acceptance remain pending; no release artifact is claimed.

## Unreleased — Quran focus reader
- The Quran now opens directly into one edge-to-edge focus-reading view; the alternate full-toolbar mode is removed from the reading flow.
- Added a compact hamburger menu at the upper-right for search, bookmarks, surah/page navigation, downloads, recitation, tafsir and reader settings.
- Kept Juz (right) and Surah (left) in a small top strip and the page number in a small persistent footer.
- The ornamental emboss/frame stays hidden at normal scale and appears when the reader pinches to zoom in; pinch zoom also scales the page. Android Back exits the Quran reader rather than switching to another reader mode.

## Unreleased — 2026-12-19
- Daily Plan Adhkar/Quran/prayer-goal and task time fields use native clock pickers only; routine end dates support manual entry plus a calendar picker. Arabic/Persian digits are normalized, and time remains optional.
- Fixed periodic Daily Plan V2 flicker caused by refreshing the projection every minute without an operational-date change.
- Corrected pinned checksums for the published Quranics word-meaning and QuranEnc Al-Muyassar offline packages.
- Made the entire Quran page area white behind the independent ornamental frame.
- Clarified that unsupported Quranpedia GZIP dumps are external source files, not in-app offline installers.

# V2 — Build 12 (offline Quran meanings and Tafsir Muyassar)

- Added a verified Quranics word-meaning package and WorkManager installer. 17,769 low-frequency word occurrences are highlighted from exact Hafs offsets; four segmentation-exception ayahs and two orthographic exceptions are intentionally left uncolored.
- Added the complete QuranEnc Al-Muyassar tafsir package (6,236 ayahs, source version 1.0.1) with pinned SHA-256, private atomic installation, and offline reader lookup.
- QuranEnc reuse conditions are retained: unchanged source commentary/footnotes, QuranEnc.com attribution, version information, and updates when the source publishes a new version.
- Added a reader download action for the selected reciter's current surah MP3 and linked QUL recitation resources.
- Remaining gates: more tafsir editions (Saadi/Ibn Kathir/Tabari), physical-device validation, and editable Figma layer integration. The CI run for these exact changes is pending.

# V2 — Build 12 verification candidate (2026-12-19)

- Adds in-app installation of the pinned, source-attributed Quranics Arabic word-meaning package and automatic rare-word highlighting through the existing verified Quran reader path.
- Adds selected-surah recitation download to Downloads and direct QUL tafsir/recitation resource links.
- Figma remains replaced by documented CC0/Apache-2.0 source assets pending actual visual-layer integration; offline tafsir import and physical-device acceptance remain open.

# V2 — 2026-12-19 (offline difficult-word activation)

- Generated and published `quranics-hafs-word-meanings-v5.zip` to the `quran-content` branch. Package SHA-256: `00b85ff2e15ca2447a6019c96d3e6e7adeff49a0b5ccad2cc34af77bca82b829`.
- Verified 6,232 ayahs / 77,383 word positions against the active Hafs text; generated 17,769 low-frequency Arabic word-meaning highlights with exact offsets. Four segmentation-exception ayahs and two orthographic exception words are deliberately excluded rather than risking incorrect coloring.
- Added a pinned-SHA WorkManager downloader/installer using the existing atomic Quran package repository. The reader automatically uses the installed package's word meanings.
- QUL tafsir resource pages and QUL recitation library remain linked from the Download Center; tafsir offline installation and private audio-library installation remain separate unfinished gates.
- CI/build verification for these latest Android changes is pending.

# V2 — 2026-12-19 (Quran resource links and downloads)

- Added a real Android DownloadManager action to save the selected reciter's current surah MP3 into Downloads.
- Added a direct download action for the Quranics word-segment dataset (external ZIP, CC BY 4.0 glosses; GPL morphology must be kept separate).
- Added in-app links to QUL Tafsir Muyassar Arabic and Tafsir As-Saadi Arabic JSON/SQLite resource pages, plus the QUL recitation library.
- Added a source/license register for Quran content and CC0/Apache design assets.
- Not yet complete: importing the word-segment dataset into the app, activating verified per-word color spans, installing QUL tafsir packages offline, and physical-device acceptance. These are explicit gates, not claimed finished.

- Added Save Image through Android's system document picker (PNG) for single-ayah and multi-ayah share cards.
## Unreleased — Quran multi-ayah sharing
- Added multi-ayah image composition from the reader's selection mode, preserving canonical ayah strings and labeling each verse boundary.
- Added plain-text sharing through Android Sharesheet; image sharing supports the existing six visual templates, including 9:16 Story.
- The image batch currently caps selection at 30 ayahs and does not yet include per-ayah translation/tafsir overlays, custom style editing, reusable presets, or Save-to-device workflow.
- Device rendering and share-target validation plus exact-head CI remain pending.

## Unreleased — 2026-12-19 — Flexible Arabic Quran search [build]
- Added search-only normalization for tashkeel/combining marks, tatweel, punctuation and common Arabic spelling variants (hamza/alif, ya/alif maqsura, and ta marbuta/ha).
- Exact Quran source text remains unchanged in all search results and display/share paths. Added focused regression tests.
- Multi-ayah image/text share, template customization/preset saving and device-save verification remain open; see `docs/QURAN_SEARCH_BOOKMARKS_SPEC.md`.
- Exact-head CI and device validation are required before acceptance.

## Unreleased — 2026-12-19 — Verse timing parser tests [build]
- Added deterministic tests for exact ayah start offsets, the separate basmalah timing row, and rejection of missing timing records.
- Exact-head Android CI and real-device playback verification remain pending.

## Unreleased — 2026-12-19 — Correct timing-read identity mapping [build]
- Corrected reciter selection to use MP3Quran's dedicated `/api/v3/ayat_timing/reads` catalogue. Timing IDs are distinct from reciter/moshaf IDs; the player now stores and requests the correct read ID with `folder_url` and `rewaya` metadata.
- Exact-head Android CI and device playback verification remain pending.

## Unreleased — 2026-12-19 — Quran reciter audio focus fix [build]
- Corrected Android audio-focus listener registration and release for selected-reciter playback.
- Reader playback remains online and foreground-reader scoped; no APK is claimed until exact-head CI and playback checks pass.

## Unreleased — 2026-12-19 — Quran reciter and ayah audio integration [build]
- Added selectable Arabic reciters and recitation editions to the Mushaf reader.
- Ayah selection and word-level listen actions now request the selected timing-read's published ayah start time and seek within its surah audio; selection is persisted. The player uses `/ayat_timing/reads` IDs (not the separate reciter catalogue IDs), and unsupported timing fails explicitly rather than guessing.
- Audio streams online and is released when leaving the reader. Added chapter URL/coverage unit tests.
- Quranpedia meaning-data import and exact Hafs word alignment remain open; automatic highlighting is not yet proven across all words. CI/device playback validation is pending.

## Unreleased — 2026-12-19 — QVP difficult-word pre-highlighting [build]
- Added stable `surah:ayah:word-in-ayah` keys to validated Quran word-meaning records.
- Connected the native Quran.ws page renderer to pre-highlight all difficult-word records on the displayed page, including framed and unframed modes; the existing color and enable/disable preferences are honored.
- This consumes verified records already present in the installed Quran package. Quranpedia meanings acquisition/import and exact Hafs alignment remain open; no claim that a meanings dataset is bundled or installed.
- Added a domain test for the QVP identity key. Exact-head CI and device acceptance are pending.

## Unreleased — 2026-12-19 — V2 Quran meanings and tafsir APK verification [build]
- Trigger exact-head Android verification and update-compatible APK packaging after the in-reader Quranpedia meanings/tafsir integration.

## Unreleased — 2026-12-19 — Live Quranpedia reader panel
- Added an in-app Quranpedia ayah panel for meanings and tafsir, available from both tablet study pane and phone study dialog.
- A tap on a Mushaf word opens its ayah's meanings panel and highlights the selected word. This does not yet auto-classify and pre-highlight all difficult words; that still requires a verified word-ID-to-meaning mapping.
- Tafsir/meanings panel requires internet. Offline dataset installation remains separate and pending.

## Unreleased — 2026-12-19 — Quran source download links
- Added direct official Quranpedia download links for word meanings and four individually named tafsir files in the reader UI, plus the complete official catalogue.
- External downloads are not yet app installation. Word highlighting and offline tafsir remain gated on verified package import/storage/reader integration.

## Unreleased — 2026-12-19 — Quran paper and V2 verification build
- Set Quran.ws Mushaf page paper to opaque pure white (`#FFFFFF`) regardless of app theme.
- Fixed the missing Compose `size` extension import in the V2 Daily Plan preview, found by the previous CI run.
- Enabled explicit `[build]` commits on the active V2 branch to produce the pinned-key, update-compatible Debug APK. Build must pass exact verification and signing checks before artifact publication.

## Unreleased — 2026-12-19 — CI compile fix
- Fixed the missing `androidx.compose.foundation.layout.size` import reported by Android Kotlin compilation in the V2 Daily Plan preview.
- Exact-head CI and APK build are pending.

## Unreleased — 2026-12-19 — Pure-white Quran paper
- Quran.ws Mushaf pages now render on an opaque pure-white (`#FFFFFF`) paper surface regardless of app theme; the surrounding reader UI and ornamental frame remain independent.
- Exact-head CI, APK signing/build and device acceptance are pending.

## Unreleased — 2026-12-19 — Daily Plan visual identity and frame cleanup
- Removed the large enclosing outline from the V2 Daily Plan workspace and refined its heading and section identity with semantic icons.
- Fixed the shared glass surface to omit border drawing entirely when `borderWidth` is zero, eliminating unintended hairline outlines on borderless Prayer cards.
- Exact-head CI and device visual acceptance are pending; no APK or merge.


## Unreleased — 2026-12-18 (V2 Dhikr management center)
- Added one management hub reachable from Settings and the side curtain, with routes to daily adhkar management, the encyclopedia workspace/membership matrix, Hijri occasions, conditional ijtihadi count rules, and group/counter settings.
- Expanded the matrix with parent/subgroup creation and rename, independent membership, group and per-group dhikr drag ordering, and explicit move/copy behavior. Moves retain placement IDs; copies receive independent IDs and snapshot the selected source placement's effective count.
- Added backward-compatible `groupOrder` persistence to schema v1, legacy decode behavior, and review diff/fingerprint coverage.
- Added importer support for optional source timing notes and explicit structured occasion triggers; personal text/timing edits remain device-local. The current V11 JSON asset has no `whenToSay`/`occasionTriggers` fields, so no calendar links are fabricated; the occasions screen shows calendar events until explicit source metadata is supplied.
- Reused V2's existing ijtihadi rule engine and persistent rule store. Existing progress, package ID and signing identity are untouched. Exact-head CI pending; no APK or merge yet.


## 2026-12-19 — V2 UX stability batch
- Added hierarchical group/subgroup selection to the daily-plan adhkar picker, with select-all controls and retained per-adhkar count overrides.
- Replaced typed schedule time fields with clock dialogs in the adhkar and Quran plan editors.
- Hardened Quran surah index navigation against invalid/missing destination data.
- Matrix save now applies the exact staged revision to the active on-device package as an unapproved DRAFT and verifies readback; clarified personal edits vs encyclopedia management.
- PR #139 is open as Draft; exact-head CI is pending. Device acceptance and merge remain open.

- Removed the V1 shortcut from the V2 plan header while preserving V1 code and stored data as a legacy fallback.
- Keyed nested adhkar selector groups by stable source IDs to avoid merging groups that share a display label.
- Latest exact-head CI run #50404593604 pending; no merge or APK yet.

## 2026-12-19 — Daily Plan uses canonical adhkar cards
- Expanded every grouped Daily Plan adhkar membership into an individual card using the same `DhikrCard` renderer used by the morning/evening reader: Arabic text presentation, title, source/virtue details, verification indicator, counter controls, completion state, and progress bar.
- The plan card reuses the app's active accessibility font scale and font family. Catalog-management actions (edit source text, move to trash, favorite, notes, and catalogue reordering) are hidden in the plan context to prevent accidental edits to canonical content; counter increment/decrement/reset remain date-scoped to the Daily Plan ledger.
- Canonical dhikr IDs are de-duplicated across the selected day's groups. The first scheduled group owns the visible card and its placement/count target; underlying saved task memberships are not rewritten by this display projection.
- Added unit coverage for grouped expansion, canonical duplicate suppression, group ownership/order, and preserving non-adhkar tasks.
- Verification pending: exact-head CI, counter/closure instrumentation, and visual acceptance on tablet/phone. This is a display projection only; it does not migrate or delete plan records.

## 2026-12-19 — Management Center count-rule activation
- Added an explicit on/off control and live status explanation to the conditional count-rules screen.
- Connected the control to the app-wide ijtihadi-count mode, recalculating eligible adhkar and Daily Plan targets while preserving manual overrides, saved rules, placement overrides and counter progress.
- Exact-head CI pending; no APK or merge.

## Unreleased — 2026-12-18 — V2 archive detail verification
- Archive detail rendering and decoder tests now cover frozen Adhkar, Quran and Prayer item metadata/progress, including unread Quran page ranges.
- Exact-head CI for the latest PR branch head is pending; no successful CI claim yet.

## Unreleased — 2026-12-18 — Archive verification refinement
- Closed archive now resolves PAGES target totals even when no page has yet been visited, and reports completed ranges against the actual archived page count.
- Corrected the archive decoder test to select the intended Quran item when a snapshot contains multiple Quran entries.
- Exact-head workflow #3451 is pending; no successful CI claim yet.

## Unreleased — 2026-12-18 — V2 closed archive details
- Added read-only per-item details to the V2 closed-day archive, including axis filters, frozen item titles and origins, progress, Quran targets/page progress, and typed Prayer goal metadata/progress.
- Added an archive-decoder instrumented test for Adhkar, Quran and Prayer snapshots.
- Confirmed the existing live Quran action resolves the stored target against the installed offline corpus and opens its resolved page range.
- Exact-head CI and device acceptance are pending.

## Unreleased — 2026-12-18 — V2 progress interaction tests and verification
- Added reusable completion and bounded unit-progress controls across V2 task rows.
- Added Compose UI tests for completion semantics/toggling, bounded increment/decrement and clamping invalid stored progress; aligned test dependencies with the existing Compose BOM.
- The exact app-code head is queued in workflow #3439. No successful CI or device acceptance is claimed yet.
- V2 closed-day archive remains read-only and immutable; expanded per-axis/item archive details remain a follow-up.

## Unreleased — 2026-12-18 — V2 axis detail and progress controls
- V2 Quran View now displays the stored Surah/Juz/Hizb/page target, resolving Surah names from the installed Quran index when available.
- V2 Prayer goal View now displays goal type, associated prayer, optional Quran passage and notes in addition to progress.
- Added an empty state for a selected axis with no visible items.
- Extracted reusable task-completion and bounded unit-progress controls and added Compose UI interaction tests for toggling and increment/decrement boundaries.
- Exact-head CI and device acceptance are pending; no APK or release artifact.

## Unreleased — 2026-12-18 — V2 compile repair
- Fixed the Quran View reorder callbacks to snapshot the nullable cross-module source rule ID before use.
- Removed a cross-file call to a private editorial-status formatter; the canonical enum status is now shown directly.
- Exact-head CI for repair commit `a690c447bf16abe274fd803ea114f2081e8934b8` is pending; no successful build/test claim yet.

## 2026-12-18 — V2 Adhkar View binding
- Replaced opaque dhikr-ID-only labels in V2 View with canonical V11 title/body and placement metadata when the installed source package contains the referenced record.
- Added expand/collapse details for the full text, source count wording, and editorial status. Missing canonical records fail visibly without inventing text.
- Exact-head CI and device interaction validation are pending.

## Unreleased — 2026-12-18 — V2 category routine routing and visual alignment

- Added separate Routine / Non-routine entry actions to the Adhkar, Quran and Prayer Create cards.
- The selected mode is passed into the corresponding editor and preselected on open; the editor retains its mode switch for intentional changes.
- Kept category-specific data contracts intact: V11 placements and count overrides for Adhkar, typed Quran targets, and typed Prayer goals.
- Reworked all three category cards to the same stacked layout with equal-width actions, stronger Arabic label sizing and consistent spacing/surfaces.
- This closes the category-to-mode wiring slice, not the complete visual acceptance gate. Eight responsive/theme screenshots and Huawei/phone device checks remain pending.
- Exact-head CI has not yet been confirmed. No APK, merge, V1/main change, migration or production V2 activation.

## Unreleased — 2026-12-18 — V2 visual implementation slice 2

- Replaced staging copy in the V2 workspace with user-facing Daily Plan language.
- Reorganized Create into separate Adhkar, Quran and Prayer action cards.
- Added axis filtering to View.
- Connected Achievement's daily, weekly, monthly and yearly selectors to the existing V2 aggregation repository; period range and closed-day context are now displayed.
- Exact-head CI/device acceptance remain pending; no APK or release action.

---

## Unreleased — 2026-12-18 — V2 visual implementation slice 1

- Applied a centered responsive V2 content shell (maximum 1080dp) with adaptive outer spacing.
- Restyled the main V2 workspace container as a restrained elevated card with a theme-aware accent border.
- This is the first shell-only visual slice. Axis cards, full workspace design, responsive/theme screenshot review, exact-head CI and device acceptance remain pending.

---

## Unreleased — 2026-12-18 — Approved Azkar V2 visual direction

- User approved the generated V2 visual concept and authorized its adoption as the application design reference.
- Added `docs/daily-plan/V2_VISUAL_DESIGN_APPROVAL.md` with the visual language, V2 information architecture, responsive acceptance matrix and implementation gates.
- This is a design-governance checkpoint only: Android visual implementation, editable Figma screens, exact-head CI and device acceptance are not claimed complete.
- V1, production routing, data, package ID, signing identity, VERSION and BUILD_NUMBER remain unchanged; no APK, merge or cutover.

---

## Unreleased — 2026-12-18 — Quran V2 rule management

- Connected edit, delete and reorder actions for existing Quran items in the V2 View workspace.
- Edits preserve stable item identity and the separate reading-progress ledger; changing the Quran target is blocked once page progress exists.
- Deletion removes only the selected item, preserves siblings, and removes an empty parent rule automatically.
- Reordering supports items inside multi-item rules and single-item rules among Quran peers.
- All mutations remain closure-guarded; immutable closed-day archives and V1 storage are untouched.
- Added Android persistence tests. Exact-head CI and device acceptance remain pending; no APK or merge.

---

## Unreleased — 2026-12-18 — V2 scheduled authoring and reminder integration

- Added optional HH:mm authoring to Adhkar and Quran V2 editors using existing `PlanItem.scheduledAt`; mirrored Prayer goal execution time into the same field.
- Added Adhkar period selection independent of V11 source collection: Morning / Evening / Throughout day / Flexible.
- V2 View displays scheduled time and the free-period label; authoring repositories validate time values.
- Integrated V2 open projections and V2 progress/closure ledgers with the existing local alarm scheduler/receiver. Stale, rescheduled, completed, removed or closed-date V2 reminders are suppressed; deferred notifications preserve V2 identity.
- Added Android persistence, invalid-time and reminder-progress test coverage. Exact-head CI pending; device verification remains open. V1 reminder behavior unchanged. No APK or merge.

---


## Unreleased — 2026-12-18 — V2 scheduled time and Adhkar period authoring

- Added optional HH:mm scheduled time to Adhkar and Quran V2 authoring, reusing the existing `PlanItem.scheduledAt` field.
- Mirrored Prayer goal `executionTime` into the same item-level schedule field so V2 View has one display path.
- Added independent Adhkar plan-period selection (Morning / Evening / Throughout day / Flexible), separate from the V11 source collection and placement.
- V2 View now shows scheduled times. Added repository validation and Android round-trip/invalid-time tests.
- V2 alarm delivery remains open: the existing alarm scheduler/receiver still validates against V1 storage and must not be claimed as V2-integrated. Exact-head CI pending; no APK or merge.

---


## Unreleased — 2026-12-17 — V2 routine end-date authoring

- Added optional end-date fields to Adhkar and Quran routine editors, with validation against the selected start date.
- Routed the date through the existing V2 authoring repositories and persisted rule model; extended repository instrumentation coverage for readback.
- Exact-head CI #3377 passed on `0c5728a72d36738ef7a71a67c44e11439889ed9a`: signing-key verification, Kotlin, unit tests, Android test compilation, lint and Quran source package succeeded. APK job skipped; no APK, merge or device acceptance is claimed.
- Intraday time windows remain a schema-level follow-up, not a UI-only option.

---

## Unreleased — 2026-12-17 — V2 operational-day refresh

- The standalone V2 route rechecks the configured operational date every minute and advances only when the user was viewing the prior current day; manually selected dates remain selected.
- Verification pending.

---

## Unreleased — 2026-12-17 — Daily Plan V2 route separation

- Added a standalone V2 Daily Plan screen with independent operational-date selection and V2 projection refresh.
- Home and notification Daily Plan entries now open V2; the V1 screen no longer contains the embedded V2 preview.
- Kept V1 available as an explicit fallback. Returning from a Quran task opened by V2 now restores the V2 workspace.
- Exact-head CI is pending; no APK or production cutover is included.

---

## Unreleased — 2026-12-17 — Confirmed V2 day closure action
- Added an explicit confirmation step before a selected open V2 day is frozen into the immutable archive.
- The action is enabled only after the date's approved prayer defaults have finished initializing; on success the dashboard reloads into the read-only closed-day presentation.
- Closing continues to use the shared lock-spanning V2 coordinator. V1 closure history and production routing remain unchanged.
- Exact-head CI for the preview action and test-import repair is pending; no APK or merge.

---

## Unreleased — 2026-12-17 — Prayer rule-version compile repair
- Fixed cross-module nullable date smart-cast errors in routine rule revision validation. CI #3275 exposed the errors; a fresh exact-head verification is pending.

---

## Unreleased — 2026-12-17 — V2 custom prayer goals
- Added typed prayer-goal metadata for Nafl, Qiyam, Witr and custom goals, including rakaat target, optional associated prayer, optional Quran passage, execution time and notes.
- Added backward-compatible rule-store serialization and Android round-trip coverage.
- Added one-time and recurring authoring controls to the gated V2 preview. Exact-head CI, corpus-specific ayah verification and device acceptance remain pending; no APK or merge.

---

## Unreleased — 2026-12-17 — V2 prayer routine settings preview
- Added an Arabic RTL prayer routine settings dialog with independent visibility and enablement controls for worship categories and associated prayers.
- Connected the gated V2 preview to seed approved defaults, persist preferences, apply dated enablement revisions, and hide presentation-only items without deleting their rules.
- Closed-day protection and V1 isolation remain in force. Exact-head CI and device visual acceptance are pending; no APK or merge.

---

## Unreleased — 2026-12-17 — Shared V2 rule authoring foundation
- Added a shared repository for one-time and recurring Adhkar, Quran and Prayer rule creation.
- Enforced valid axis/placement combinations, unique rule IDs and zeroed rule progress.
- All writes remain behind the V2 date-closure guard and shared mutation lock; V1 remains untouched.
- Added Android tests for persistence, recurrence, invalid placements, duplicate IDs and closed-date write rejection. Exact-head CI pending.

---

## Unreleased — 2026-12-17 — V2 Quran Surah picker
- Added a 114-Surah Arabic dropdown sourced directly from the installed checksum-verified Quran package metadata.
- Package metadata is loaded off the UI thread; the editor stores stable numeric Surah references so reader resolution is consistent with the same installed corpus.
- Numeric fallback remains available when the package is absent; opening the Quran target continues to require a verified installed corpus.
- Exact-head CI and device UI acceptance are pending. No APK or merge.

---

## Unreleased — 2026-12-16 — V2 Quran target resolution and page ranges
- Fixed V2 Quran reader launch to resolve from the stable numeric target reference, not the user-authored display title.
- Added validated page start/end entry (1–604); invalid or reversed ranges cannot be saved.
- Kept the installed Quran corpus as the authority for the final resolved page range and retained the separate V2 projection progress session.
- Parent CI passed on the preceding commit; exact-head CI for this repair is running. No APK, merge or V2 production cutover.

---

## Unreleased — 2026-12-16 — Quran routine and non-routine UI connection
- Extended the V2 Quran authoring dialog with Routine / Non-routine modes.
- Routine schedules now expose Daily, Weekly selected weekdays, Monthly multiple selected days, and Yearly recurrence anchored to the selected plan date.
- Connected routine saves to the closure-guarded V2 Quran repository; one-time saves continue through the same V2-only persistence boundary.
- Weekly selections repeat every matching weekday; unavailable monthly dates are skipped by the domain recurrence engine.
- This remains a first UI slice: named canonical Surah/Juz/Hizb selection, page start/end ranges, installed-corpus resolution, rule edit/delete/reorder, and exact-head CI remain open.
- No APK, merge, V1 production cutover, or device acceptance is claimed.

---

## Unreleased — 2026-12-16 — Quran routine authoring foundation
- Added a Quran-specific domain operation to create a recurring Quran routine with a native target, stable identity, active date range, and zeroed rule-level progress.
- Added repository persistence for new Quran routines through the shared open-date closure guard; V1 stores remain untouched.
- Added domain tests for weekly Friday recurrence and invalid one-time/range input, plus Android persistence coverage.
- The existing Quran editor UI is still one-time-only; canonical Surah/Juz selection, page ranges, recurring/non-routine UI, and corpus validation remain open.
- Exact-head CI has not yet verified this batch; no APK or production cutover is claimed.

---

## Unreleased — 2026-12-16 — Multi-day monthly recurrence
- Added a MonthlyDays recurrence rule supporting multiple selected calendar days per month; unavailable dates (for example, day 31 in February) are skipped rather than shifted.
- Persisted the new recurrence kind and added domain/store test coverage.
- Exact-head CI and UI integration remain pending.

---

## Unreleased — 2026-12-16 — Daily Plan V2 recurrence engine foundation
- Added Daily and Yearly recurrence variants alongside existing Weekly and Monthly rules.
- Routine rules now carry a recurrence; legacy schema-1 routine records without a recurrence field safely retain their prior every-day behavior.
- Persisted routine recurrence and added tests for selected weekdays repeating every week across month/year boundaries, yearly leap-day skipping, daily projection, and legacy store compatibility.
- Android store round-trip coverage now includes weekly routine and yearly scheduled rules.
- Exact-head CI is pending for this implementation batch; no UI, APK, device acceptance, V2 activation or merge is claimed.

---

## Unreleased — 2026-12-16 — Approved Daily Plan V2 product structure
- Documented the three primary workspaces: Create, View, Achievement.
- Create contains Adhkar, Quran and Prayer; each axis contains Routine and Non-routine modes.
- Specified continuous recurrence: selecting Monday means every Monday, with support planned for Daily, selected weekdays, Monthly and Yearly schedules.
- Documented axis-specific authoring, date-scoped progress, immutable closures, V2-only persistence and per-date V1 fallback.
- Added the closed implementation roadmap and acceptance gates in `docs/daily-plan/V2_DAILY_PLAN_PRODUCT_SPEC.md`.
- Documentation/specification only in this commit; recurrence engine, unified UI, exact-head CI, APK, device acceptance and production cutover are not claimed complete.

---

## Unreleased — 2026-12-16 — V2 Quran editor Compose slice
- Added a dedicated Arabic Compose dialog for creating a Quran target by Surah, Juz, Hizb or page, with numeric range validation.
- Connected save directly to the V2 rule repository and closure guard; a one-time scheduled Quran rule is persisted and the dashboard source is refreshed.
- Existing V2 items are not yet editable/deletable/reorderable from the UI; recurring scheduling and Android persistence tests remain pending.
- Target numbers are basic input validation only; reader launch must still resolve them against the installed verified Quran corpus.
- No APK, merge or production cutover; exact-head CI for the latest UI commits is pending.

---

## Unreleased — 2026-12-16 — V2 Quran rule persistence boundary
- Added DailyPlanQuranRuleRepository for V2 Quran rule creation and item add/update/remove/reorder operations.
- Every write is guarded by the selected date's immutable closure check and serialized with the shared mutation lock; V1 stores are untouched.
- Domain operations and tests are present. The Compose editor UI and Android persistence/closed-date regression tests remain pending.
- Exact-head CI for these commits is not yet visible. Prior run #3206 passed Kotlin/tests/Lint/Quran validation/stable Debug signing; APK skipped.
- No APK, merge or V2 production cutover.

---

## Unreleased — 2026-12-16 — V2 Quran rule editing core
- Added immutable V2 domain operations for one-time Quran rules and add/update/remove/reorder of Quran items in routine and scheduled rules.
- Enforced Quran axis/placement, native target metadata, stable item identity, exact reorder permutations and reset-to-zero progress in rule definitions.
- Added unit tests for creation, native target retention, CRUD/reorder and invalid edits.
- This is the domain editing layer only; V2 editor UI, rule-store persistence integration and closed-date mutation guard remain pending.
- Exact-head CI for the new commits has not appeared yet. The previous #3206 run passed Kotlin/unit tests, Android test compilation, Lint, Quran source validation and stable Debug signing; APK job skipped.
- No APK, V2 cutover, merge or main-branch change.

---

## Unreleased — 2026-12-16 — V2 Quran target editor audit
- Confirmed the native `QuranPlanTarget` contract and rule-store round-trip/migration test are present.
- Confirmed V2 reader launch prefers native target metadata and retains the legacy fallback.
- Identified that the visible add-task dialog remains V1-backed: Quran selections are currently represented as `DailyPlanTask`, not persisted as V2-native rules. A dedicated V2 editor remains required.
- CI #3206 is still running at this checkpoint; only the stable Debug signing check and Quran source-package validation have completed successfully. No Kotlin/tests/Lint pass is claimed yet.
- No APK, V2 production cutover, PR merge or main-branch change.

## Unreleased — 2026-12-16 — V2 Quran reader session identity boundary
- Added immutable `QuranPlanSessionContext` to carry the operational date, actual projected-item ID, source item ID and validated Quran page range into a future reader session.
- Added unit tests for projection-scoped identity, repeated source placements, Quran-axis enforcement, blank identity and page-range validation.
- This is a domain contract only. The current production Quran reader still uses the V1 task-keyed callback; no V2 callback or live write routing was connected.
- Exact-head CI pending. No APK, device acceptance, migration, merge or V2 production cutover.

-

## Unreleased — 2026-12-16 — V2 projected Quran progress schema-3 verification
- Added projection-scoped Quran page progress while retaining the legacy V1 task-keyed ledger and schema-1/schema-2 readers.
- Preserved staged migration fingerprint compatibility and schema-2 retry identity without rewriting staged bytes.
- Exact-head CI [#49843900790](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49843900790) passed on `2100c6f1103d348e21782eac6f85cf8ae0ce9a12`: Kotlin/unit tests, Android test compilation, Lint, Quran source validation and stable Debug certificate verification succeeded. APK job skipped.
- Android instrumentation was compiled but not executed on a device/emulator. Quran reader remains V1-wired; V2 projection identity is not yet passed into reader launch. No live V2 write routing, migration, APK or merge.

## Unreleased — 2026-12-16 — V2 date-scoped progress mutation foundation
- Added exact task-completion and Dhikr-member completion/undo APIs to the V2 date-progress store.
- Mutations are idempotent, serialized with day closure, reject closed dates, and preserve Quran progress in the shared snapshot.
- Added Android instrumentation coverage for exact writes, undo, date isolation and ledger preservation. Exact-head CI has not yet been observed; no test pass is claimed.
- No dashboard cutover or APK in this batch.

---

## Unreleased — 2026-12-16 — User-approved V2 direction
- Set Daily Plan V2 cutover as the active implementation priority, with lossless per-date migration and V1 fallback until each date is verified.
- Deferred tafsir acquisition, offline package integration and reader merge; existing isolated domain groundwork is parked and is not a release dependency.
- This is a scope/roadmap decision only. No live user data migration, production read/write switch, APK, merge or `main` change has occurred.

---

## Unreleased — 2026-12-16 — Quran rosette compile repair
- Fixed the Compose DrawScope.rotate extension import/call in QuranOrnamentalFrame.kt after exact-head CI #3112 exposed an unresolved reference at line 103.
- Fix commit: a74e6654c786fdf8e383be86332503c0ac37cf42. Exact-head verification is pending; no APK or feature acceptance is claimed.

## Unreleased — 2026-12-15 — User acceptance repair
- Fixed Daily Plan task-state invalidation: reload token now participates in the task state key so storage reloads refresh the visible task list. Exact-head CI pending.
- Audited Quran download center: tafsir, translation and tajweed categories were labels only; no corresponding download/install worker existed. No false feature-completion claim.
- Rejected current ornamental frame as not matching approved design; replacement remains pending.

## Unreleased — 2026-12-15
- Replace the synthetic grouped Dhikr closure target with per-canonical-member PlanItems and each member's actual repetition target. Updated unequal-target scoring coverage; verification pending.

## Unreleased — 2026-12-15
- Remove duplicate Android instrumentation-test imports blocking compilation of the live achievement repository tests. Verification pending.

## Unreleased — 2026-12-15
- Correct the visibility of the live achievement repository bridge to internal, matching its internal task/progress input types. Verification pending; no UI activation or APK.

## 2026-12-14 — Daily Plan migration coordinator and Quran duplicate guard VERIFIED

- Exact-head CI [#49374103802](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49374103802) passed on `522ca16e525ed1a237f4c8dbec8e3738cde69ed7`.
- Staged coordinator reads V1 by date, stages task overrides + task/Quran progress into isolated keys, verifies readback fingerprints and journals VERIFIED state; it does not commit or switch live reads.
- Duplicate Quran visited pages are rejected by dry-run and payload decoding; regression test added.
- Debug APK job skipped. No APK/Release, V1 mutation, V2 activation, device acceptance or merge. PR #124 Draft/open; main unchanged.
- Next: read-only projection bridge and recurrence/progress parity tests before any UI integration.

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

## 2026-12-14 — Dhikr/task identity parity verified

- Exact-head CI run [#49235172625](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49235172625) passed on `82c94c1be814ca8d9b9dcab6c5c0cf377be8e81b` at 07:43:46 UTC.
- Verified frozen task IDs/canonical Dhikr IDs and membership against archived V1 plan; duplicate identities and out-of-group frozen counters fail closed.
- Quran, prayer and closure parity checks remain in the read-only dry run. New instrumentation regression verifies rejection without source mutation.
- Debug APK job skipped; no APK or Release artifact. PR #124 remains Draft/open/unmerged; main unchanged.
- Next: deterministic migration journal + re-fingerprint + idempotent staging/readback + interruption recovery/rollback. V1 remains authoritative.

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

- Moved settings-triggered daily-plan completion reconciliation, JSON persistence and alarm rescheduling off the UI thread.
- Serialized reconciliation jobs so rapid setting changes cannot race with stale completion snapshots.
- Added error containment for closed-day/corrupt-plan failures; original plan data remains protected by the existing store guards.
- Reduced global target update to one map publication and one Dhikr-ID lookup per batch.
- Added JVM grouped/individual completion regression coverage and extended the closed-day Android store test.
- Exact-head CI pending at source commit `194bab4dfb150914723bc8390e0c3a5d9da5edc8`; no APK/device acceptance or confirmed root-cause resolution yet.

---

## 2026-12-11 — Hijri occasion domain compile repair

- Reconnected the structured occasion-trigger field to the migrated placement model, JSON codec, strict validator and V1 schema as an optional additive field.
- Restored the pure `IslamicCalendarEngine.dayFor` API required by the occurrence resolver, preserving Gregorian date/weekday and applying the configured Hijri offset only to Hijri fields.
- Added regression tests for valid/invalid weekday triggers and adjusted single-day resolution. Exact-head CI pending; no APK produced.

---

## 2026-12-11 — PR #122 compile failure localized

- Retrieved the failed GitHub Actions job log for run `48786019437`.
- Both Debug and Release Kotlin compilation fail at `MainActivity.kt:4557:5`: `ModalBottomSheet` inside `AppearanceSheet` uses an experimental Material3 API without the required opt-in.
- Recorded the exact failure location in the candidate review. The clean rebuild branch remains documentation-only; no source fix was applied to the candidate or rebuild branch.

---

## 2026-12-11 — Exact-head CI triage

- Verified PR #122 run `48786019437` failed in the combined tests / Android test compilation / Kotlin compilation / lint step; Debug APK job skipped. Root cause not yet established.
- Verified PR #123 run `48810070199` passed verification; Debug APK job skipped.
- Updated candidate review, repository inventory, roadmap, tracker, project state and memory index. PR #122 is not a safe whole-branch migration source; PR #123 remains a domain-only candidate requiring rework for integration.
- No CI was run on the clean-rebuild branch; no APK was built.

---

## 2026-12-11 — V2 schema draft and synthetic fixture

- Added a machine-readable draft Content Package V2 JSON Schema with independent group definitions and placement group references.
- Added a synthetic fixture covering section, subgroup, empty group, and placement identity.
- Confirmed both files parse as JSON after GitHub readback. This is not JSON Schema semantic validation or an app test.
- Normalized task tracker and clarified that full V1 golden fixtures, schema validation, and implementation remain pending.

---

## 2026-12-11 — Importer source-fidelity review

- Reviewed PR #122 diffs for the JSON encyclopedia and XLSX importers.
- Retain source timing/occasion metadata and explicit ijtihadi values; do not invent missing personal counts.
- Identified generic `ذكر` fallback titles as a usability/data-label regression compared with the existing differentiated fallback. Both importer candidates are REWORK pending correction and fixture validation.
- PR #122 combined exact-head CI and PR #123 exact-head CI remain unverified/pending. No source migration or build was performed.

---

## 2026-12-11 — Group taxonomy Pass B and V2 contract design

- Completed the integration review of PR #122 groupOrder/placement operations, PR #123 group definitions, and the baseline user-group repository.
- Approved target ownership: source taxonomy is part of versioned source content; user-defined groups remain separate user-owned data.
- Classified PR #123 model and PR #122 opaque groupOrder as REWORK; placement operations remain DEFER/REWORK pending destination validation.
- Added ADR-RB-002 and a V2 content package contract/migration design. No source code or user data was changed.
- V2 JSON Schema, golden fixtures, user-group migration, implementation, and tests remain pending. No build or CI is claimed.

---

## 2026-12-11 — Initial repository inventory and architecture review

- Captured the complete recursive baseline tree: 463 entries / 343 files; inventoried 108 branches and 96 pull requests returned by GitHub.
- Recorded baseline Gradle structure (one `:androidApp` module), toolchain and protected application identity.
- Mapped `MainActivity.kt` (8,377 lines) into responsibility regions before any decomposition.
- Compared selected PR #122 and #123 candidates against main. All remain DEFER pending Pass B and executable verification; no source migration was made.
- PR #122 remains a 64-file Draft integration source only; PR #123's group model is not yet integrated into serialization/persistence/import/export.
- No build, CI, APK, device test, merge, archive deletion, or release is claimed.

---

## 2026-12-11 — Clean rebuild governance initialized

- Established the isolated branch `rebuild/clean-application-2026-12-11` from source baseline `main@189c471dcf6932bc8c57a896dddc6657093b8651`.
- Added a phased clean-rebuild roadmap, explicit two-pass review policy, file migration ledger, rebuild protocol, and task tracker.
- Original `main` remains unchanged and serves as the read-only source baseline.
- No application source was migrated or modified; no build, APK, CI, device test, archive deletion, or release is claimed.

---

## 2026-12-10 — تثبيت V11 كمصدر موسوعة الأذكار المرجعي

- تم توثيق V11 كمصدر JSON المرجعي الوحيد لموسوعة الأذكار، ببصمة Git blob `2d83b10d6f82bab92ed3ace96bf4e5f6e5d9a3ce`.
- PR #55 مدمج في `main` عبر `b78834b51d60119af6f93d7488744f086f8abed9`؛ CI النهائي #48278133672 نجح.
- baseline الاستيراد: 288 سجل ذكر / 347 موضع عرض / 25 قسمًا / صفر غير مصنف.
- الاعتماد تقني فقط؛ المراجعة العلمية المستقلة والاختبار الفعلي للاستيراد على الأجهزة ما زالا بوابتين مفتوحتين. لا APK ناتج عن CI هذا.

---

## 2026-12-10 — Quran reader and signed catalog integration merged

- Merged PR #83 as `0005c08684d4f77bac24add76a95a39022ef26a3`: reader routing for installed Quran.ws Madinah pages, signed catalog publisher entry, and Download Center default URL.
- Exact-head CI #2306 passed all verification jobs, including Kotlin/tests/lint, catalog signer tests, pinned 604-page Quran.ws archive validation and Tanzil package validation.
- APK job was skipped. No APK, live catalog publication, or physical-device acceptance is claimed. Catalog URL remains 404 until manual signed publication.

---

## 2026-12-09 — Daily Plan unified Dhikr session navigation

- Added date-scoped navigation from any Dhikr task into one normal Dhikr list containing all selected Dhikr tasks for that date.
- Canonical V11 ID filtering, de-duplication, unknown-ID rejection and source ordering are covered by new JVM tests.
- Preserved exact plan date on return. CI pending; no APK/device acceptance claimed. Issue #24 remains open for remaining session visibility/undo, reminders, reporting and acceptance work.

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

## 2026-12-09 — Daily Plan and Hijri calendar clean-main integration

- Created `integration/daily-plan-mainline-2026-12-09` directly from main `0f7b233469531e9efc3b3b563917e5e1680bb72d` and transplanted 14 Daily Plan/calendar source and test files plus the feature specification from PR #43, without importing the old branch ancestry.
- Preserved the current-main `MainActivity.kt` integration and QuranWirdTargetResolver path; retained current Quran.ws/QVP, V11, prayer, bubble/curtain, workflow and signing updates.
- Included the full-page scrolling and visible Hijri-calendar control source changes.
- Exact-head Actions run [#2243](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48373303823) passed on `aea40c66567e4472539b5237e69f3184ebdde34c`: 362 JVM tests (0 failures/ignored), Kotlin compilation, Android test-source compilation, lint (0 errors; 36 warnings), Quran.ws QVP/Tanzil validation and stable Debug signing verification.
- CI reports were inspected from artifact `azkar-quality-reports`; instrumentation sources were compiled but not executed. APK build job was skipped; no APK/device acceptance/merge is claimed. PR #73 remains Draft.

## 2026-12-09 — Quranic ayah card formatting (PR #61)

- Removed the extra curly-brace wrapper from Quranic text rendered in adhkar cards.
- Stripped source-markup braces after basmala separation so Al-Falaq and An-Nas render without visible wrapper braces.
- Preserved source JSON, ayah wording, embedded verse numbers, basmala, and surah/ayah references.
- Added JVM regression tests. Exact-head CI and physical-device QA remain pending; no APK or merge.

## 2026-12-08 — Coordinator audit and scope split

- Reconciled merged PRs, open workstreams and current main at `8d315638a4c4488fa488c6fb76a5c6dc787dc692`.
- Confirmed Prayer integration (#28/#30) and Daily Plan/Dhikr baseline (#26) are merged; their acceptance issues remain open.
- Confirmed Mushaf PR #29 is closed without merge; PR #32 is open and CI #1856 succeeded, but no catalog publication or device acceptance is claimed.
- Bubble/curtain implementation is assigned to the user's separate conversation; this workstream excludes those files.
- Documentation/status audit only. No application code, APK, release, catalog publication or physical-device test was performed.
## 2026-12-08 — Prayer + Mushaf integration merged

- Merged PR #30 to main (commit 245a46be2cf02c3f65757f02bd633170554bc382), consolidating the prayer implementation, Daily Plan prayer subtasks, saved prayer locations, and Mushaf Download Center foundation.
- CI #1853 passed tests, Kotlin compilation, Android test-source compilation, lint, and Tanzil package validation.
- No APK was built; version 0.3.0-dev and build 10 remain unchanged.
- Download Center source/license/manifest integrity was tightened; optional content remains gated pending publishing, Content Sync credentials, and per-edition license verification.

## 2026-12-08 — Download Center provenance and legal compliance

- Restricted standalone Quran text downloads to the verified Tanzil CC BY 3.0 / Hafs an Asim source and added source/license links in package cards.
- Added package-manifest provenance checks against signed catalog source, license, version, and riwaya metadata.
- Documented KFGQPC software-use permission and the remaining 604-page rendering/QA work.
- Documented Quran Foundation Content Sync and QuranEnc translation requirements; unlicensed content remains gated.

## 2026-12-08 — Prayer + Mushaf integration (verification pending)

- Added individually selectable prayer tasks to the Daily Plan and linked completion to the selected date's prayer-accountability records.
- Added local saved prayer locations with selection and deletion; existing global search, current-location action, and timezone validation remain.
- Implemented the signed-catalog Download Center UI and download lifecycle for the primary Quran text package, including progress, cancellation/resume, storage checks, signed size/hash validation, and package-ID matching.
- Added manual-only release-signed APK workflow using the existing application signing secrets; PR verification is configured to run without producing an APK.
- No combined CI run, APK build, physical-device test, or main-branch merge has yet been performed for this integration checkpoint.

## Prayer experience — Daily Plan integration checkpoint (2026-12-08)

- Branch: `feature/prayer-experience-implementation`; isolated from `main`. No PR opened or merge performed.
- Confirmed the canonical prayer-dhikr session navigation is already connected: prayer bundles resolve to V11 canonical IDs, open the matching Dhikr session, and return to the Prayer Dashboard.
- Added a Prayer & Sunnah summary to the date-selected Daily Plan. It reads the existing local prayer-accountability repository for that exact date and displays all five fard outcomes, rawatib progress, Qiyam rak'ahs, and Shaf/Witr rak'ahs.
- Added a direct action from the Daily Plan summary into the Prayer Dashboard's accountability panel, with a dedicated return path back to the same Daily Plan. Ordinary Prayer Dashboard entry points clear that return flag to avoid stale navigation.
- The summary keeps prayer accountability separate from Dhikr/Quran task completion. `NOT_RECORDED` is displayed as not recorded, never as missed. Read failures are shown rather than silently replaced by an empty status.
- Scope still open: prayer times are not yet generated as individually scheduled Daily Plan tasks; this increment provides the linked prayer-accountability summary and navigation. Iqama remains a personal reminder, not a mosque timetable.
- Validation: source edits and GitHub commits are confirmed. No Gradle tests, lint, build, APK, PR, merge, or physical-device test has been run for this checkpoint. Product version remains 0.3.0-dev / build 10; Debug only.

## Daily Plan & Dhikr — merged and CI-validated (2026-12-07)

- PR [#26](https://github.com/Mohammedazizhedia/Azkar/pull/26) was squash-merged into `main` as commit `c5465fa8d71bb7d28f30c59fe90cfbd49384027b`.
- CI run [#1776](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47894715943) passed on the PR merge ref `e819d272644d3e13e84b39d35b64f60928f5a5e0`.
- JVM unit tests: **226 passed, 0 failures, 0 ignored**. Android instrumentation Kotlin sources compiled successfully; instrumentation execution and physical device acceptance were not performed.
- Debug lint: **0 errors, 34 warnings**. Debug APK assembly, signature verification, package ID and version metadata checks passed.
- Delivered artifact: `Azkar_v0.3.0-dev_build10_debug.apk`; package ID `ai.bfb.azkar.debug`; Android versionName `0.3.0-dev-debug`; versionCode `10`.
- APK SHA-256: `e9448689fbfa8face8b0ba28e77692b3751a951f01870c39c25c60e97ef9342a`.
- Version remains **0.3.0-dev / Build 10**; Debug only. No Release APK was built.
- Issue [#25](https://github.com/Mohammedazizhedia/Azkar/issues/25) remains open only for physical phone/tablet acceptance: RTL layout, group switching/restoration, multi-step Undo, date-specific Today/Tomorrow behavior, notifications and permission/exact-alarm behavior.

## 2026-12-07 — Daily Plan & Dhikr follow-up (verification pending)

- Corrected the root background/inset modifier order so theme backgrounds extend behind Android system bars while app content respects safe insets.
- Added unique IDs to completion undo events so a stale snackbar cannot reverse a later completion of the same Dhikr.
- Replaced paired up/down controls with labeled reorder menus in Dhikr and custom-group surfaces.
- Retained each planned Dhikr's source benefit and reference in the date-bound task record and display the benefit in the plan.
- Added a two-priority-Dhikr limit per plan and optional missed-priority reminder 30 minutes after the scheduled time.
- Added settings switches for Daily Plan reminders and missed-priority reminders. Missed notification text labels benefit/reference as source-provided wording and avoids claims of definite spiritual loss.
- Notification tap now opens the corresponding Today/Tomorrow plan.
- Latest code checkpoint `a83ceacb...` still requires a fresh CI run; the previous successful run #1740 targeted earlier SHA `cbca52bc...`. No APK is claimed for the latest checkpoint.

## 2026-12-07 — Daily Plan & Dhikr workstream (in progress)

- Opened focused tracker [Issue #25](https://github.com/Mohammedazizhedia/Azkar/issues/25); implementation is isolated to Daily Plan and Dhikr behavior.
- Added bounded in-session completion undo state and a visible multi-step Undo action; existing snackbar Undo uses the same reversal path.
- Restore temporarily hidden completed adhkar when reopening or switching Dhikr lists, without resetting counter history.
- Carry the selected plan date through Dhikr deep links so completion updates the date the user opened, including Tomorrow.
- Clarify that a saved Tomorrow plan becomes today's plan after local midnight.
- Consolidate secondary Dhikr toolbar actions into a labeled menu.
- These source changes are not yet CI-validated, built, merged, or tested on a physical device. No APK is claimed.

## 2026-12-07 — V11 becomes the sole adhkar source
- Corrected the startup pipeline to import only `azkar-encyclopedia-v11.source.json` (291 declared unique master records); no old adhkar JSON or seed package is merged.
- Removed the legacy 235-placement package, older/duplicate source copies, the previous seed batch, and the obsolete content-merger implementation.
- Added a one-time local content-store migration to replace previous package revisions with the V11 DRAFT. Counter progress, favorites, notes, and personalization remain in separate stores; later revisions for the same source batch are preserved.
- Added instrumentation-test source for the one-time replacement and idempotent subsequent launches.
- PR #21 remains draft/open on `feature/mushaf-json-merge-2026-12-07`. No CI pass or APK is claimed; version/build remain 0.3.0-dev / 10.

## 2026-12-07 — V10 workbook located; device import remains pending

- Located the exact latest workbook in Dropbox: `موسوعة_الأذكار_الشاملة_V10_محدث.xlsx` (129,039 bytes; modified 2026-12-07 06:30:42 UTC).
- Workbook index reports 26 sections, 322 placements, and 264 unique materials; source labels: 294 موثوق, 4 غير موثق, 24 اجتهاد. These remain source labels, not independent verification.
- Existing V10-aware importer is on source checkpoint `ea25f9134fd90ccb32a86d1410d70661b5456404`. Actual Android SAF import and DRAFT staging have not yet been completed. No APK/build validation is implied by this documentation entry.

## 2026-12-07 — Dynamic XLSX intake, ijtihadi count mode, and verification markers

- Added a multi-sheet XLSX importer for Arabic workbooks with a title row, Arabic header aliases, default/ijtihadi count columns, editorial status, source notes, and subgroup headings.
- When a consolidated membership matrix exists, it is the placement authority: canonical dhikr records are deduplicated by exact text, and placements are created only for checked section memberships. Individual section sheets supply their local order, subgroup, and count wording.
- Added a no-fixed-section-limit path; the JSON importer is covered by a 100-dynamic-section test source. XLSX section columns are discovered from workbook headers rather than a hard-coded category list.
- Added the requested ijtihadi count policy: initial ijtihadi value equals the default only when the default is 4, 7, or 100; otherwise it is 7. Source ijtihadi wording is retained separately for audit. User-defined per-section and per-subgroup overrides are persisted.
- Added an opt-in setting for ijtihadi counts, disabled by default. Switching modes changes targets without resetting saved counter progress or overwriting explicit per-dhikr targets; normal count settings remain independent.
- Added five distinct status colors (verified, unverified, ijtihad, under review, rejected) and three display styles (side bar, corner mark, colored border), with a master disable switch. The text status remains available in card details.
- The V10 workbook index reports 322 section placements and 264 unique materials. Its individual section tabs contain conflicting row totals in at least two sections; the importer therefore uses the consolidated membership matrix as the source of truth. The app-feature proposal row is excluded from the dhikr list rather than shown as a countable dhikr.
- Added regression-test source for V10-style title rows, consolidated membership, exact-text deduplication, subgroup metadata, source ijtihadi wording, and the count policy. Tests and build have not been run. No APK generated. Version/build remain 0.3.0-dev / 10.

## 2026-12-07 — Daily plan labels, group navigation, and unified content template

- Daily-plan selection lists, task rows, and the Home plan preview now display the linked dhikr text instead of the encyclopedia's numbered title; timing, reminder, completion, progress, and editing data remain unchanged.
- Added a saved Settings option to open categories without subgroups directly on their adhkar. Categories with subgroups keep their hierarchy and retain the existing “show all adhkar including subgroups” action.
- Standardized dhikr-card text rendering: Quranic braces are retained for display, basmala is centered on its own line, and a trailing [surah:ayah] reference is presented below the ayah text. The card also displays the full category/subgroup path.
- Reviewed custom-group creation/editing; duplicate names are rejected, existing group IDs/order remain stable, and validation errors no longer masquerade as storage-load errors.
- Added parser unit-test source and custom-group repository instrumentation-test source. Tests/build have not been run; no APK generated. Version/build remain 0.3.0-dev / 10.

## 2026-12-07 — Sheet repetition defaults and group-wide target editing

- The encyclopedia's numeric repetition defaults and selectable alternatives remain the source of each dhikr's initial target; unresolved/open-ended source wording remains visibly marked for user/editorial selection rather than being presented as a verified fixed count.
- Added a persistent subgroup repetition override between the parent category default and per-dhikr overrides.
- Added a group-level target action on the adhkar reading screen. Applying it updates all items in the current main group or subgroup, while preserving completed progress and existing per-dhikr custom overrides.
- Group target changes are stored locally and survive app restarts. Version/build unchanged; no build or tests run for this change.

## 2026-12-07 — Adhkar encyclopedia DRAFT integration

- Added the latest versioned 254-record encyclopedia asset while preserving all 253 original source entries.
- Added the user-specified Salat al-Madad under the Prophet-salawat subgroup, explicitly classified as **ijtihad / unverified**, with no invented repetition count or special virtue. Salat al-Inam remains pending its exact text/source.
- Added importer support and instrumentation assertions for both ijtihad entries and their subgroup placement.
- Updated adhkar cards to render Qur'anic basmala as a separate centered line and content review to label اجتهاد distinctly.
- Reduced the standard Debug workflow to a 20-minute job cap; normal path no longer boots an emulator.
- The encyclopedia remains DRAFT. Mashishiyya and the requested ahzab remain pending complete-source collation.
- No APK/ZIP build was started; version/build number unchanged.

# Changelog

## 0.2.0-dev — 2026-12-04
- Added first Arabic Compose home experience with dark glass-inspired surfaces.
- Added demonstration dhikr cards, virtue/source areas, progress, and target editing.
- Preserved completed count when changing target in the current prototype.
- Added global and per-dhikr repetition settings in the prototype.
- Added four appearance palettes and font scaling controls.
- Added initial Android Glance widget receiver and content.
- GitHub Actions Android Debug build verified successfully on commit `2385bbe3b8b5361cef79218bdcf324c9e8bece49` (workflow run #9).
- Artifact: `azkar-debug-apk`; SHA-256: `94d47266954168cab3ff1a02df6f368604481cecca59df78d20e95362596adbc`.
- Release APK, stable signing, and update-over-install validation remain pending.

## 0.2.0-dev — 2026-12-04 (counter/domain milestones)
- Fixed counter increments so a target lowered below the completed count cannot reduce saved progress.
- Persisted the global repetition default between app sessions.
- Added pure Kotlin counter and repetition inheritance rules and JUnit tests (execution pending).
- Integrated counter domain rules into the Android Compose screen.
- Added persisted category-level override for the current sample category, reset-to-global, and per-item reset-to-inherited behavior.
- Android build workflow changed to manual-only. Build number is 5; no build/test run was started for the latest changes.

## Documentation reconciliation
- Restored the approved Android + HarmonyOS scope and full staged roadmap.
- Clarified that four prototype themes and the basic Glance widget are foundations, not completion of the final design system or Widget Studio.
- Corrected stale decision metadata and build facts.
- No product version or build number increment: documentation-only.

## 0.2.0-dev — 2026-12-04 (content intake)
- Registered the first user-provided adhkar batch in `docs/content/SEED_BATCH_01.md`: 24 morning and 22 evening placements.
- Captured initial repetition targets, including selectable alternatives and post-Fajr timing.
- This is an intake manifest, not full text transcription, religious verification, or in-app integration.

## 0.2.0-dev — 2026-12-04 (content lifecycle and domain foundation)
- Added `docs/content/CONTENT_SCHEMA_V1.schema.json` for versioned content packages.
- Added `docs/content/CONTENT_LIFECYCLE.md` for revision history, diff classification, editorial review, rollback, and user-state isolation.
- Added typed Kotlin domain models in `domain/content/ContentModels.kt`.
- Added JUnit tests for shared canonical records/placements, count alternatives, duplicate IDs, and invalid references; tests have not been run.
- Runtime JSON parsing, repository persistence, import preview/diff/approval, and UI integration remain pending.
- No build or tests were run. Version remains 0.2.0-dev / build 5.

## 0.2.0-dev — 2026-12-04 (content runtime foundation)
- Added schema-v1 JSON encoding/decoding for content packages.
- Added atomic local staging/current storage, immutable approved snapshots, and rollback.
- Added stable-ID diff classification for canonical records and placements.
- Approval now requires the fingerprint from a fresh diff preview; stale previews are rejected.
- Added JUnit tests for added/removed/modified/unchanged diff behavior and review fingerprint changes; tests remain unexecuted.
- Compose UI remains on demonstration content; no first-batch text was fabricated or integrated.
- No build or tests were run. Version remains 0.2.0-dev / build 5.

- Added explicit draft → review transition without changing revision content or ID.

## 0.2.0-dev — 2026-12-04 (strict content validation)
- Added dependency-free schema-v1 structural validation before JSON package decoding.
- Rejects missing/unknown fields, invalid identifiers/enums/types, invalid positive integers, duplicate repetition options, and invalid fixed/selectable repetition combinations.
- Added validator JUnit tests for valid packages and representative malformed inputs; tests have not been executed.
- No build or tests were run. Version remains 0.2.0-dev / build 5.

## 0.2.0-dev — 2026-12-04 (content codec tests)
- Added JSON codec round-trip tests covering package metadata, provenance, editorial fields, shared canonical records, morning/evening placements, timing, and selectable count options.
- Added a decode rejection test for unknown fields.
- Tests remain authored but unexecuted; local store tests remain pending.
- No build or tests were run. Version remains 0.2.0-dev / build 5.

## 0.2.0-dev — 2026-12-04 (local content repository boundary)
- Added Android instrumentation tests for local package staging, immutable revisions, draft-to-review transition, fresh review fingerprints, approval, and rollback to approved snapshots.
- Configured the Android instrumentation runner and AndroidX test dependencies; no tests or builds were executed.
- Added the `ContentRepository` application boundary and `LocalContentRepository` adapter over the atomic local store.
- Content remains separate from user-owned counter and preference state; Compose is not yet connected to the repository.
- No version/build number change: 0.2.0-dev / 5.

## 0.2.0-dev — 2026-12-04 (content management UI foundation)
- Added a Compose content-management screen reachable from the home header.
- Supports pasting schema-v1 JSON, strict validation through the existing codec, local draft staging, draft-to-review transition, stable-ID diff summary, and fingerprint-gated approval.
- Displays the current approved package separately from staged content; demo home-screen content remains unchanged.
- Persists the pending batch ID/revision in app preferences so a staged review can be restored after screen recreation.
- File picker, Excel import, staged revision history/discovery, detailed field-level review, rollback controls, and home-screen content rendering remain future work.
- No build/tests/CI executed; version remains 0.2.0-dev / build 5.

## 0.2.0-dev — 2026-12-04 (JSON file import)
- Added Android Storage Access Framework document-picker import for JSON packages alongside paste import.
- Added bounded streaming file reads with a 5 MiB maximum before JSON parsing.
- XLSX/Excel import, staged revision discovery/history, field-level change drill-down, and rollback controls remain pending.
- No build/tests/CI executed; version remains 0.2.0-dev / build 5.

## 0.2.0-dev — 2026-12-04 (revision history and rollback UI)
- Added staged and approved revision listing APIs to the local store and repository boundary.
- Added instrumentation coverage for staged/approved revision listing; tests remain unexecuted.
- Added UI sections to reopen saved drafts/reviews and browse approved snapshots.
- Added explicit confirmation before rolling the current content pointer back to a selected approved snapshot; newer snapshots remain preserved.
- Approval now marks the staged copy as approved so it leaves the pending-review queue while the approved snapshot remains in history.
- No build/tests/CI executed; version remains 0.2.0-dev / build 5.


## 0.2.0-dev — 2026-12-04 (first adhkar batch transcription)
- Added `docs/content/seed-batch-01.v1.json` as schema-v1 DRAFT revision 1.
- Transcribed 24 morning and 22 evening placements (46 total) across 47 canonical records, keeping morning/evening wording and metadata separate where they differ.
- Preserved selectable count variants (morning: 1/10/100 as submitted; evening: 10/100), and the after-Fajr timing note.
- All religious text, virtues, and references remain marked user-submitted/unverified; no editorial authentication is claimed.
- Home screen still uses demonstration data; runtime integration, review/approval, and editorial verification remain pending.
- Build execution has not yet been confirmed in this changelog entry; no APK success is claimed.


## 0.2.0-dev — 2026-12-04 (build validation attempt)
- Checked GitHub Actions for the batch-1 HEAD `dcaec006a35b25b54c055a06f139b9b5f63ef736`; no workflow run is associated with it.
- The connected GitHub interface in this session supports reading Actions runs but does not expose manual workflow dispatch. No current Debug/Release build was executed and no build success is claimed.


## 0.2.0-dev — 2026-12-04 (batch-1 home-screen connection)
- Bundled the first user-submitted JSON package as an Android asset.
- Replaced the three-card demo list with the 24 morning and 22 evening collection placements, using stable placement IDs for counter state and the package's initial repetition targets.
- Home screen prefers the locally approved package; when none exists, it shows the bundled DRAFT with an explicit unverified-content warning and stages it locally for review.
- Count alternatives remain in the package; an in-card alternatives picker is not implemented yet.
- No editorial verification, build, or test execution is claimed. Version/build remain 0.2.0-dev / 5.


## 0.2.0-dev — 2026-12-04 (brand theme library expansion)
- Updated `docs/BRAND_IDENTITY_PROPOSAL.md` to v0.2 and retained all 16 visual theme directions at the user's explicit request.
- Added requirements for separately tuned Light/Dark variants, semantic color roles, WCAG contrast validation, Arabic RTL, scalable text, and phone/tablet support across all themes.
- This is a documentation/design-scope update only. Exact palette values and final visual implementation remain subject to review; no app UI or theme code was changed.


## 2026-12-04 — Stage 3 design baseline
- Added `docs/STAGE_03_SCREEN_DESIGN.md` v0.1 with screen, navigation, widget, responsive, accessibility, and UI-state requirements.
- Recorded the user's selection of the latest bilingual «أذكار» / “Azkar” icon concept. The exact artwork binary is not yet committed; launcher resources remain unchanged.
- No Android source, theme tokens, app icon resources, version, or signing configuration changed.

## 0.2.0-dev — 2026-12-04 (stage 3 wireframe blueprint)
- Added `docs/STAGE_03_WIREFRAMES.md` with detailed responsive layout and interaction contracts for core screens, content lifecycle, theme preview, widgets, accessibility, and design review gates.
- Documentation-only milestone. No app UI, theme tokens, icon resources, version/build metadata, or signing configuration changed. No build or tests were run.

## 0.2.0-dev — 2026-12-04 (stage 4 settings domain foundation)
- Added platform-neutral typed app settings and repository contract.
- Added stable identifiers for all 16 retained theme directions, appearance mode, bounded font scale, accessibility toggles, repetition default, completion behavior, and Focus Mode preference.
- Added JUnit tests for settings defaults and validation; tests are authored but not executed.
- Added `docs/ARCHITECTURE.md` defining layer boundaries, persistence/migration safeguards, offline/privacy constraints, and Stage 4 implementation sequence.
- Existing UI/preferences were not migrated; no build/tests were run. Version/build and signing remain unchanged.

## 0.2.0-dev — 2026-12-04 (stage 4 settings persistence adapter)
- Added a SharedPreferences adapter using the existing preference file, with backward-compatible reads for legacy palette, font scale, and global repetition keys.
- Added typed preference keys for appearance mode, stable theme ID, accessibility toggles, completion behavior, and Focus Mode screen-awake preference.
- Added Android instrumentation tests for legacy reads, settings round-trip, and malformed enum fallback; tests remain unexecuted.
- Compose UI still uses its existing direct preference access; no preference migration or UI behavior change is claimed. No build/tests executed.


## 0.2.0-dev — 2026-12-04 (settings repository UI wiring)
- The Compose root now reads/writes the currently exposed palette, font scale, and global repetition default through the typed settings repository.
- Existing legacy preference keys remain mirrored for backward compatibility; counter progress and category/item overrides remain untouched.
- Partial integration only; the remaining theme/accessibility/completion controls are not wired.
- No build or tests were run for this change.


## 0.2.0-dev — 2026-12-04 (final build automation)
- Retained manual Android build dispatch and added a guarded push trigger for the final commit marked `[build]`.
- Routine commits skip the build job; final Debug and signed Release APK generation can be triggered by the marked release commit.
- No build was run by this workflow change.

## 0.2.0-dev — 2026-12-04 (repetition alternatives)
- Added a per-dhikr repetition options picker for package entries explicitly marked `USER_SELECTABLE`.
- Selected counts persist through the existing item override path without resetting completed progress.
- Editorial-review-required alternatives remain unavailable to prevent presenting unreviewed options as approved choices.
- Build and UI validation remain pending.

## 0.2.0-dev — 2026-12-04 (collections, progress storage, statistics)
- Added a dedicated counter-progress persistence adapter using the existing preference keys.
- Added four home collection filters: morning, evening, after-prayer, and general.
- Made approved local content authoritative; bundled draft content is only a fallback.
- Added current-progress statistics by collection and dhikr, without presenting them as daily or historical analytics.
- Added Android instrumentation test coverage for the counter-progress adapter; execution pending.

## 0.2.0-dev — 2026-12-04 (Focus Mode and session recovery)
- Added a recoverable active focus-session model and dedicated persistence store.
- Added Focus Mode with previous/next navigation, counter controls, resume/finish actions, and optional keep-screen-on behavior.
- Added unit and instrumentation test coverage for session models and persistence; execution pending.
- No build or on-device verification is claimed.

## 0.2.0-dev — 2026-12-04 (favorites)
- Added independent favorites persistence, card bookmark toggle, favorites collection filter, and Focus Mode navigation within favorites.
- Added instrumentation tests for persistence and isolation; execution pending.

## 0.2.0-dev — 2026-12-04 (personal notes)
- Added local per-dhikr notes with save/delete controls, separate from canonical content.
- Added instrumentation coverage for note persistence; execution pending.
- Notes are not application-encrypted yet; do not store secrets until the encryption layer is delivered.

## 0.2.0-dev — 2026-12-04 (session history and activity analytics)
- Completed Focus Mode sessions are archived locally (latest 500) with collection, timestamps, and session increment count.
- Statistics now include all-time session count/duration and today's plus rolling seven-day session/increment summaries.
- Daily plans, streaks, heatmaps, and monthly/yearly analytics remain unimplemented.
- Tests are authored but not executed.

## 0.2.0-dev — 2026-12-04 (completion behavior)
- Added persisted Keep Visible, Hide with Undo, and Advance with Undo options for the home list.
- Hide/advance provide a 10-second Undo that reverses the completion tap; KEEP_VISIBLE remains the default.
- Focus Mode remains manually navigated; UI test and build verification are pending.

## 2026-12-04 — Widget Studio specification
- Added `docs/WIDGET_STUDIO_SPEC.md` documenting the real interactive widget scope: Single Dhikr Counter, Daily Collection, Compact Reminder, Focus Counter, three layout families, per-instance configuration, data-integrity/privacy rules, and acceptance tests.
- Audited the current Glance implementation and recorded that it is still a static hard-coded widget without counter binding or direct actions. No widget functionality or build verification is claimed yet.

## 2026-12-04 — Independent dashboard widget foundation
- Clarified two widget families: app-linked counters/collections and independent dashboard widgets for user-entered Quranic text, dhikr/reminders, prayer times, and Arabic weekday/date.
- Added validated widget content domain model and a separate local SharedPreferences library with load/upsert/delete.
- Preserves Arabic/Quranic body text exactly as entered and isolates independent widget content from canonical content, counters, favorites, and notes.
- Added unit and instrumentation test sources; not executed. Widget editor and rendering, prayer-time calculation, Arabic date panel, and per-instance configuration remain pending.


## 0.2.0-dev — 2026-12-04 (multi-instance prayer/calendar dashboard foundation)
- Added per-AppWidget-ID dashboard configuration with ordered elements, compact/standard/expanded layout families, per-instance theme, selected text IDs, Arabic digits, seconds, and Hijri adjustment.
- Added local prayer dashboard settings for manual/calculated source, calculation method, Asr method, high-latitude rule, timezone, time format, and manual timetable values; no location permission is requested.
- Added validated prayer schedule and next-salah countdown domain logic, including next-day Fajr handling and excluding Sunrise from salah countdown.
- Added Arabic weekday/Gregorian date and Android/JDK Umm al-Qura Hijri formatting helpers.
- Added unit and instrumentation test sources; not executed. Existing Glance rendering remains static and no live prayer calculator, configuration UI, or multi-design renderer is claimed.
\n\n## 0.2.0-dev — 2026-12-04 (Widget Studio UI and independent dashboard rendering)\n- Added an in-app Widget Studio entry and per-installed-widget configuration for ordered dashboard elements, compact/standard/expanded density, independent themes, selected text, Arabic digits, seconds, and Hijri adjustment.\n- Added independent content editor with add/edit/delete, pin/unpin, manual ordering, source/reference, and approximate preview.\n- Replaced static Glance placeholder with configured date/time, Umm al-Qura Hijri date, manual prayer schedule, next prayer/countdown, and selected-text rendering.\n- Added manual fixed daily prayer timetable editor and immediate Glance updates after settings/content changes. Periodic widget updates are configured at 30 minutes; countdown freshness is limited by this interval.\n- All 16 candidate theme names have preliminary distinct widget color mappings.\n- Calculated prayer times, minute-accurate countdown, app-linked counter widget, launcher resize validation, and all build/test verification remain pending.

- Added `WidgetRefreshWorker` using WorkManager with a 15-minute periodic request; Android may defer execution, and the widget provider retains its 30-minute periodic fallback. This improves countdown freshness but does not provide minute-accurate timing.


- Follow-app appearance now follows the saved app theme; the 16 widget theme candidates have distinct preliminary palettes. Added Arabic-digit formatting, 12/24-hour display, seconds option, and Hijri day adjustment.\n- Added stale per-widget configuration cleanup when Studio opens and safe handling of unreadable configuration. Added best-effort 15-minute WorkManager refresh; countdown remains subject to Android background scheduling and is not minute-accurate.


## 0.2.0-dev — 2026-12-04 (selection, export, prayer, analytics, and widget increments)
- Added multi-select adhkar, current-collection selection, multi-group selection, and reusable custom groups.
- Added Android Sharesheet sharing and TXT / Markdown / JSON / CSV / HTML export; CSV uses UTF-8 BOM and spreadsheet formula-injection mitigation.
- Added CSV import into review-only DRAFT content packages alongside JSON import.
- Added thirty-day trash with Undo and restore; expired items remain hidden without mutating canonical content.
- Added local counter event history, daily/7-day/30-day totals, activity bars, and streak calculations.
- Added offline prayer calculation methods with manually entered coordinates, Asr method and high-latitude rules; results are estimates and require local verification.
- Added app-linked widget counter actions backed by the canonical counter repository.
- Added sixteen preliminary app theme palettes with Light/Dark/System appearance, reduce-motion and haptic controls.
- Expanded CI to run unit tests and Android lint before APK packaging.
- All current-HEAD build, tests, device validation, and release checks remain pending.



- Added multi-format Sharesheet sharing in TXT, Markdown, JSON DRAFT package, CSV, and HTML.
- Added basic content integrity indicators for draft/approved packages, with an explicit disclaimer that they do not establish religious authenticity.
- Added offline Qibla bearing calculation and a widget element using manually entered coordinates (true-north degrees; no compass sensor).

## 0.2.0-dev — 2026-12-04 (widget customization checkpoint)
- Added per-widget SOLID / GLASS / TRANSPARENT background selection and adjustable opacity (20–100%). GLASS is a translucent overlay, not a live blur effect.
- Added six editable widget composition presets: Time & Date, Prayer Board, Full Daily Dashboard, Texts & Adhkar, Dhikr Counter, and Prayer & Qibla.
- Preserved per-AppWidget-ID configuration and backward-compatible defaults for existing widget records.
- Batch selection/sharing/export remains available for individual adhkar and multiple collections/groups in TXT, Markdown, JSON DRAFT package, CSV, and HTML.
- Validation note: source and tests are committed; the new current-HEAD CI run must complete before these additions are treated as compiled or tested.


## 0.3.0-dev — build 6
- Added local time-aware adhkar suggestions that prioritize unfinished items and favorites without sending user activity off-device.
- Added a technical Content Integrity Report for draft/current packages.
- Added offline Qibla bearing calculation and a configurable widget display from manually entered coordinates.
- Expanded Sharesheet sharing to TXT, Markdown, JSON DRAFT package, CSV, and HTML.
- Direct current-HEAD CI, emulator instrumentation, signature verification, and device acceptance are pending.

## 0.3.0-dev — Quran and prayer foundation checkpoint — 2026-12-04
- Added Hafs/Uthmani Quran package provenance and completeness contracts, SHA-256 verification, exact-verse model, search-only Arabic normalization, and validated tajweed range metadata.
- Added optional tafsir package metadata contracts for Ibn Kathir, al-Tabari, al-Sa'di, and al-Muyassar.
- Added per-prayer minute corrections (-30 to +30) for Fajr, Dhuhr, Asr, Maghrib, and Isha, persisted and editable in Widget Studio; corrections feed both manual and calculated dashboard schedules.
- Added Quran/tafsir source governance and prayer-engine accuracy documentation.
- Not included yet: full Quran text package, Mushaf page assets, tajweed color dataset, tafsir content packages, audio, downloader, or reader UI. Prayer calculation remains unverified against official local timetables.

- Follow-up source review corrected a malformed closing parenthesis in the manual prayer schedule adjustment branch before current-HEAD validation.
- Added the Tanzil candidate-source notice file to the Android assets license directory; no Quran data is bundled yet, and the exact source release notice must be preserved verbatim when the package is added.



- Added bounded first-worksheet XLSX import alongside CSV and JSON; imported records remain DRAFT and formula/macro content is rejected.


## 0.3.0-dev — 2026-12-04 (Quran word meanings and share contracts)
- Added source-attributed Quran word meaning records with exact verse substring validation and word-offset lookup for tap interactions.
- Added typed tap/long-press action contracts and an ayah share payload with surah name/number, ayah number, unchanged Arabic text, and optional attributed translation.
- Added unit tests for exact word offsets and share payload fields; not executed yet.
- Added the detailed reader interaction specification for Madinah page fidelity, difficult-word colors/legend, tafsir, image sharing, and batch group adhkar sharing.
- Reader UI, verified word glossary, Madinah page/font assets, licensed tafsir/translation packages, image renderer, and CI validation remain pending.


## 0.3.0-dev — 2026-12-04 (custom-group batch share fix)
- Fixed the multi-group picker so selected custom groups expand to their dhikr IDs before sharing/exporting; previously only built-in category/favorites selections were resolved.
- Added unit tests for custom-group resolution, including overlapping entries and unknown IDs. Not executed yet.
- Existing Android Sharesheet formats remain TXT, Markdown, JSON DRAFT, CSV, and HTML.


## 0.3.0-dev — 2026-12-04 (Quran share provenance and Madinah assets)
- Tightened word-gloss validation to reject overlapping word spans and required explicit Quran text source attribution in ayah-share payloads.
- Documented the King Fahd Complex official digital Madinah Mushaf asset source and the requirement to preserve font files and their exact EULA terms.
- Unit tests updated but remain unexecuted. No Quran page assets or reader UI have been integrated.


## 0.3.0-dev — 2026-12-04 (Quran source attribution correction)
- Fixed the ayah share caption to show the source name and URL supplied by the Quran package, avoiding an incorrect hardcoded Tanzil credit for other eligible source packages.
- Added the missing import required by the custom-group batch-share resolver.
- No current-HEAD build or test result is available.


## 2026-12-04 — Quran reader and ayah share implementation
- Added the first connected Quran reader screen route and configurable difficult-word highlight colors.
- Added gesture-aware ayah rendering: tap highlighted word for meaning; long press highlighted word for Tafsir/Read Aloud menu; long press non-highlighted ayah text for image-sharing choices.
- Added six framed share-card designs and image preview/share pipeline with surah/ayah metadata and source attribution.
- Added FileProvider configuration for secure cache-file sharing.
- Quran text/page assets, licensed gloss/tafsir/translation/audio packages, final Mushaf font, and device validation remain pending.

## 2026-12-04 — Quran interaction and offline package expansion
- Separated highlighted-word long press (Tafsir / Read Aloud) from whole-ayah long press (image-share chooser); added gesture resolver and accessibility actions.
- Added configurable difficult-word colors, a tafsir edition chooser, and explicit not-installed states for audio/tafsir packages.
- Added six image-card templates, rendered preview, secure Android Sharesheet image export, surah/ayah labels, and Quran/translation source-license attributions.
- Added offline Quran ZIP import with strict size/path/checksum/sequence/surah/page validation, optional licensed word-meaning and translation datasets, and preservation of prior installed package on failed replacement.
- Official KFGQPC digital Mushaf asset rights and source fingerprints are recorded; actual page/font binaries and exact 15-line page rendering are still pending. No Quran text, glosses, tafsir, translation, or audio are fabricated or claimed bundled.


## 2026-12-05 — UI refinement
- Widgets: added restrained per-module surfaces and layout-aware spacing.
- Widget Studio: improved card padding and reduced decorative glow.
- Settings: replaced compressed equal-width section tabs with horizontally scrollable, touch-friendly navigation.
- Prayer dashboard: emphasized the upcoming prayer and live countdown, and highlighted it in the daily prayer timeline.
- Test maintenance: corrected the Juz filter fixture query to match a word actually present in the sample ayah.


## 2026-12-05 — Aurora Bento UI and widget catalog
- Added centralized A/B light and dark visual tokens and bundled offline Readex Pro / Amiri Quran fonts with OFL notices.
- Replaced the Adhkar screen's horizontal shortcut row with a five-item bottom navigation and added single-dhikr focus mode with a large circular counter and swipe navigation.
- Rebuilt Home as a responsive Bento dashboard with live prayer countdown, morning/evening completion, recorded streak, and Quran resume position.
- Redesigned the prayer dashboard with an Aurora gradient hero, horizontal prayer cards, and a Canvas solar arc; existing prayer calculations, Qibla, and timetable views remain.
- Expanded settings to a full-height responsive panel without changing existing setting keys or completion behavior.
- Added a JSON widget catalog with 24 templates, a versioned schema, category filters, A/B selection, Canvas preview, and template identity persistence.
- Launcher widgets now use the shared Canvas background renderer for Aurora A/B surfaces; live text and actions continue through Glance.
- Full coordinate-driven Canvas/RemoteViews rendering, encrypted widget configuration, template-pack import, HarmonyOS HAP output, and device verification remain open.


## 2026-12-06 — Navigation, home transparency, and daily-plan polish
- Added safe top and bottom system-bar insets to the main content so the adhkar header and action icons remain visible and tappable below the phone status bar.
- Returning from the adhkar area to the home screen clears only temporary completed-card hide markers; saved counts and counter history remain untouched, and the existing Undo action remains available during the active reading session.
- Connected the Appearance Studio glass-opacity control to home dashboard cards and clarified its label.
- Made each daily-plan task row open its linked dhikr or Quran destination.
- Corrected daily-plan percentage calculation to use each dhikr's current target.
- Added a local-midnight refresh. Plans are already keyed by calendar date, so tomorrow's plan becomes today's automatically without copying, overwriting, or deleting historical records.
- Current-head CI and physical phone/tablet acceptance are required before distributing a new APK.


## 2026-12-06 — Debug-only validation build
- Incremented the app build number from 7 to 8; app version remains 0.3.0-dev.
- Changed GitHub Actions delivery to produce, verify, and upload only the Debug APK plus SHA-256 checksum. Release signing secrets and Release APK packaging are no longer required for development test builds.
- The workflow is explicitly triggered by this commit's [build] marker; the prior UX commit's run #1294 was skipped by the workflow's intentional CI gate.


## 2026-12-06 — Requirements consolidation and no-build UX follow-up
- Consolidated the user's cross-conversation Azkar requirements and current implementation/validation status in docs/MASTER_REQUIREMENTS.md.
- Corrected bottom-navigation Home so temporarily hidden completed adhkar are restored just like system Back; counter progress and activity history remain untouched.
- Updated Android workflow to manual-dispatch only and Debug-only for future explicitly requested test builds; removed stale Release upload references.
- No build or tests were run/requested for this source/documentation maintenance batch. App version remains 0.3.0-dev / build 7.


## 2026-12-06 — Daily Plan selection requirement recorded
- Documented bulk selection of an entire adhkar group and mixed individual-dhikr selection for both Today and Tomorrow.
- Specified stable dhikr-ID task identity, duplicate prevention, date isolation, and preservation of reminders, progress, and historical analytics.
- Documentation only: no application source code changed and no build was run.


## 2026-12-06 — Daily Plan multi-group selection implemented in source
- Replaced the single-category picker with an expandable multi-group and subgroup selector shared by Today and Tomorrow.
- Added independent selection for each dhikr, including deselection after selecting an entire parent group, plus selected count / Select All / Clear All.
- Persisted task links by stable dhikr ID and added same-date duplicate prevention without dropping Quran tasks.
- Added JVM test cases for duplicate handling, stable IDs under reordered input, and non-dhikr task retention. Tests were authored but not executed.
- No build was triggered; app version remains 0.3.0-dev / build 7.

## 2026-12-06 — Daily Plan group rename and reorder
- Added an edit action beside each adhkar group in Today/Tomorrow to rename the group for that plan date.
- Added up/down actions to move all adhkar in a group together while preserving their internal order.
- Group operations retain task IDs, dhikrId links, completion, scheduled time, reminder lead, Quran tasks, and counter/achievement history.
- Added JVM test cases for rename and reorder behavior; tests were authored but not run.
- Source/docs only. No build or CI run; version remains 0.3.0-dev / build 7.

## 2026-12-06 — Daily Plan individual task controls
- Added per-task editing for the plan title, scheduled time, and reminder lead minutes.
- Added per-dhikr up/down controls scoped to its current group.
- Saving retains task ID, dhikrId, group, target, counter progress, and completion state, then reschedules upcoming reminders.
- Added JVM test cases for field preservation, invalid edit rejection, and within-group reorder; tests were not run.
- No build/CI/device validation; version remains 0.3.0-dev / build 7.

## 2026-12-06 — Home Studio requirements
- Recorded full Home personalization scope for background/transparency, themes/colors, typography, icon families/size, and card styling.
- Added live preview/apply/cancel/reset, global inheritance/per-card overrides, persistence safety, and acceptance checklist to `docs/HOME_STUDIO_SPEC.md`.
- Documentation-only change; no production source, tests, build, or app data changed.

## 2026-12-06 — Home Studio source increment
- Added independent Home appearance settings and versioned SharedPreferences persistence.
- Added controls for Home background/surface/accent colors, card style/opacity/radius, icon treatment/size, and optional Home typography override.
- Wired the settings into the main dashboard cards while preserving global settings and user data.
- Added Home appearance model validation tests; authored but not run.
- Photo backgrounds, full icon packs, per-card overrides, transactional preview, and device validation remain open. No build/CI; version 0.3.0-dev / build 7.

## 2026-12-06 — Home Studio contrast and compatibility follow-up
- Kept the new Home appearance field additive at the end of `AppSettings` to preserve existing positional constructor compatibility.
- Added contrast-aware Home text/accent colors against the selected page and card surfaces.
- No build or tests run.


## 0.3.0-dev — 2026-12-06 (Home Studio layout)
- Added persistent Home card padding, section spacing, and Compact / Comfortable / Spacious density controls.
- Applied layout preferences to the Home dashboard's primary cards, plan cards, progress cards, activity/Quran cards, and quick actions.
- Added unit-test coverage for layout defaults and validation bounds (not executed).
- Removed a duplicate named border argument found during source inspection; no compile claim.
- No build or tests run. Version 0.3.0-dev / build 7 unchanged.


## 0.3.0-dev — 2026-12-06 (Home Studio persistence completion)
- Connected persistence for the image library/selection, image fit, overlay, Home-only theme mode, Home text colors, font weight/line-height/letter spacing, and per-card overrides.
- Added bounded JSON serialization for image references and card override settings, plus safe defaults and input filtering.
- This is a persistence milestone only; corresponding editor/rendering controls still require completion and source review.
- No build, tests, CI, or device validation. Version 0.3.0-dev / build 7 unchanged.

## 0.3.0-dev — 2026-12-06 (Home Studio controls completion)
- Added two-axis background focal positioning and synchronized preview/live image alignment for Crop/Fit/Fill.
- Connected a visible 25–85% protective text overlay and contrast-aware foreground safeguards.
- Wired five icon artwork treatments across primary Home dashboard icon placements.
- Expanded per-card overrides with independent text and icon scaling, in addition to style, opacity, radius, padding, spacing, and colors; reset-to-global remains available per card.
- Completed Home-only theme rendering and typography preview for font family/scale/weight/line-height/letter spacing.
- Apply saves the Home draft; Cancel discards unsaved changes and newly imported draft images.
- Added validation tests; not executed. No build, CI, or device validation. Version 0.3.0-dev / build 7 unchanged.


## 0.3.0-dev — 2026-12-06 (Home Studio completion slice)
- Added a private in-app background image library with multi-select import, thumbnail gallery, 12-image cap, 20 MB per-image limit, crop/fit/fill, focal-point controls, protective overlay, and fallback handling.
- Added separate icon artwork families including outlined glyphs, duotone, Islamic geometric, and soft-filled artwork.
- Added 11 per-card override profiles with inheritance/reset, including style, opacity, radius, padding, spacing, colors, font scale, and icon scale.
- Added Home-only Follow Global / Light / Dark themes, text colors, and expanded typography controls.
- Made Home Studio edits transactional with draft preview, Apply and Cancel; private image cleanup follows successful save/cancel boundaries.
- Added source-level contrast safeguards and model validation test cases (not executed).
- No build, tests, CI, or device validation. Version 0.3.0-dev / build 7 unchanged.

## 0.3.0-dev — 2026-12-06 (cross-screen review fixes)
- Applied the shared font family and scale provider to Content Management, Daily Plan, Settings, Appearance Studio and bottom navigation.
- Repaired Prayer setup navigation: schedule setup now opens a dedicated validated local editor instead of incorrectly opening Widget Studio.
- Prayer editor supports calculated/manual schedules, calculation method, Asr method, high-latitude rule, coordinates/time zone, manual timetable, minute adjustments and 24-hour display; saves through the existing local repository.
- Fixed a malformed Home prayer card Surface call discovered in static source review.
- No build, tests, CI, or device validation. Version 0.3.0-dev / build 7 unchanged.


## 0.3.0-dev — 2026-12-06 (versioned artifacts and Huawei trust)
- Improved the visible in-app version/build block and included the installed application ID.
- Updated the manual-only Debug workflow to package a versioned APK ZIP with BUILD-INFO, SHA-256, and signing-certificate details; direct APK and ZIP artifact names include version/build.
- Added Huawei install-trust guidance covering sideloading warnings, debug-vs-publisher signing, certificate continuity, and the official false-positive/review route.
- No build, tests, CI, artifact generation, or device validation. Version 0.3.0-dev / build 7 unchanged.


## 0.3.0-dev — 2026-12-06 (prayer setup and alarm hardening)
- Added offline Egyptian city presets that fill location, timezone, and coordinates together; coordinates remain editable.
- Reconcile prayer alarms after every saved prayer configuration, including disabled automation, to clear stale alarms.
- Changed prayer alarms from a 31-day bulk schedule to a rolling seven-day window replenished by a dedicated local-midnight refresh alarm, reducing pending alarm pressure.
- Corrected the solar seasonal angle denominator for leap years and added regression test source for leap-year and Cairo DST behavior.
- Tests/build/device validation not run. Version 0.3.0-dev / build 7 unchanged.

- Added a source-linked Cairo reference test for 2026-12-06 using the Egyptian Survey Authority's published city timetable; test remains unexecuted. See `docs/PRAYER_TIMING_ACCURACY.md`.


## 0.3.0-dev — 2026-12-06 (original Home icon artwork)
- Added a separate illustrated Home icon family with twelve custom-drawn icon artworks rather than only wrapping existing Material icons in alternate containers.
- Added model test coverage for the new icon family and documented the icon set in HOME_STUDIO_SPEC.md.
- Tests/build/device QA not run. Version 0.3.0-dev / build 7 unchanged.


## 0.3.0-dev — 2026-12-06 (Daily Plan action audit)
- Corrected Home daily-plan completion percentage to respect live repetition-target overrides.
- Advance today/tomorrow plan reminders with a dedicated local-midnight refresh alarm; same-minute task reminders no longer cancel each other, and notification permission denial does not stop rollover.
- Tests/build/device QA not run. Version 0.3.0-dev / build 7 unchanged.

- Corrected Qibla compass heading to account for device display rotation, including landscape/tablet orientations. Hardware QA not run.

- Expanded Daily Plan reminder notification IDs to the full task-ID hash to reduce collisions across larger plans.

- Fixed Daily Plan → exact dhikr navigation: removed a timing-dependent 220 ms delay, wait for the destination list to update, open the individual dhikr level, and reveal only the selected completed card without resetting its count/history.

- Home Studio's live preview now follows the selected card's own overrides and recalculates text contrast, making per-card tuning visible before Apply.

- Fixed Home Studio preview so typography and solid background accurately follow the selected Home/global inheritance settings.

- Fixed Daily Plan back navigation so a plan opened from Home returns directly to Home, while a plan opened from the Adhkar drawer returns to the prior Adhkar screen.


## 0.3.0-dev — 2026-12-06 (prayer accountability integration)
- Reviewed both user-provided Dropbox references and adapted their useful requirements to Azkar's existing architecture rather than copying the standalone sample app.
- Added isolated prayer-accountability domain models and a versioned local repository for daily records and follow-up preferences.
- Added self-reported Fard outcomes, missed-prayer reason and make-up tracking, per-prayer rawatib rakah counts, and separate Shaf/Witr and Qiyam tracking.
- Added a collapsible accountability panel inside the existing Prayer Dashboard, including per-prayer follow-up toggles/delays and day/week/month/year summaries.
- Extended the existing seven-day prayer alarm scheduler with configurable post-prayer follow-up notifications (default 30 minutes when enabled), including the same-day pending-delay case.
- Added pure domain tests. Tests and build have not been run; no CI or device validation is claimed.
- No build number or version increment. Version remains 0.3.0-dev; build/versionCode remains 7. No APK/ZIP generated.

- Added three notification actions to post-prayer follow-up: in congregation, on time, or not yet prayed. Actions persist the user's explicit choice without inferring status; the reason and make-up state can be edited later in the dashboard.

- Added a Prayer Accountability widget element and a new template in the existing Glance Widget Studio, reusing each widget instance's current theme/layout configuration rather than adding duplicate static RemoteViews providers. Widget refresh is requested after notification actions.

- Notification body now deep-links to the Prayer Dashboard and expands the accountability panel; notification actions are bound to the scheduled local prayer date and dismiss the reminder after recording.

- Additional Nawafil counts are now tracked separately from Rawatib and Shaf/Witr/Qiyam; free-text accountability notes were deliberately removed from the unencrypted store pending encrypted notes support.

- Follow-up's third action is explicitly `لم أصل بعد` (`NOT_YET`), not `MISSED`; it does not count as missed or enter finalized on-time percentages until the user updates the record.


## 0.3.0-dev — 2026-12-06 (offline Adhan playback)
- Added per-prayer audio file selection from local device storage with persisted URI access and individual prayer enablement.
- Added an Android foreground media playback service, audio focus handling, playback volume, test-play and stop controls, and integration with the existing prayer alarm receiver.
- No network streaming, bundled third-party audio, forced system volume, or DND bypass.
- Candidate build number advanced to 9; current-HEAD CI validation and physical-device testing remain required before distributing.


## 0.3.0-dev — build 10 evaluation (2026-12-06)
- Completed Android offline Adhan audio source implementation and fixes discovered during full CI review.
- 151 JVM tests passed; instrumentation sources compiled; lint 0 errors / 33 warnings; Debug APK, metadata, signature and ZIP checksums verified.
- Debug-only evaluation package generated. Emulator execution and physical-device acceptance remain open.


## 0.3.0-dev — 2026-12-06 (centralized execution audit)
- Added `AGENT_TASKS.md` as the centralized specialist work board and `docs/AGENT_EXECUTION_PLAN_2026-12-06.md` as the execution and acceptance plan.
- Audited current repository metadata, source tree, Android build workflow, import pipeline, prayer/Adhan source, and automated test coverage.
- Reconciled project-state, README, roadmap, and handover records with build 10 evidence.
- Recorded the adhkar picker-to-stage import path as the first P0 repair task; no importer behavior was changed before reproduction.
- No Android source code changed and no build was dispatched.


## 2026-12-06 — Team workstreams and encyclopedia integration plan
- Added centralized specialist workstreams for adhkar editorial/source verification, Settings Studio, Quran/mushaf integrity, and cross-app visual consistency.
- Defined a source-attributed XLSX → validated JSON → app DRAFT → human approval → approved-content integration pipeline.
- No workbook content was changed or merged into the app in this checkpoint. No source code build or test run was performed.


## 2026-12-06 — Multi-sheet adhkar import repair (source changes; validation pending)
- Updated XLSX importer to enumerate worksheets, ignore index/consolidated/taxonomy sheets, and import category worksheets.
- Preserved exact Arabic text cells, worksheet/row provenance, benefit, source, workbook documentation status and note; ambiguous repetition wording remains editorial-review-required.
- Added multi-sheet regression coverage including consolidated-sheet exclusion and exact whitespace preservation.
- Added CSV groupName header recognition and JSON staging size alignment to 10 MiB.
- No Gradle tests, CI, APK build, device import, workbook edit, or content merge has been completed yet. See issue #4.


## 0.3.0-dev — 2026-12-06 (import and Quran source batch; validation pending)
- Added content-signature and text-based detection for JSON/CSV/XLSX when Android document providers return generic MIME types or incomplete filenames.
- Moved selected-file reading, parsing, package decoding and DRAFT repository staging to the IO dispatcher.
- Preserved the import size bound and DRAFT-only staging; approved content is not silently replaced.
- Added persistent local ayah reflection model/repository and Quran reader write/edit/delete UI.
- Added sequential Quran wird slice generation with correct wrap-around and explicit exact-location lookup.
- Added unit and instrumentation test sources for the new paths.
- No Gradle tests, lint, CI, APK build, emulator run or physical-device acceptance has been performed for this batch. Reflection storage is currently unencrypted and excluded from cloud-sync scope.


### Follow-up hardening — 2026-12-06
- Tightened sequential Quran corpus index validation and added a gap regression test.
- Prevented import detection from treating unsupported semicolon-delimited text as comma-separated CSV.
- Validation remains pending; no build or device test.


### 2026-12-06 — CSV repetition integrity follow-up
- Imported non-numeric repetition wording is retained verbatim and marked `EDITORIAL_REVIEW_REQUIRED` with `defaultCount = null`; no numeric repetition is invented.
- Arabic-Indic and Eastern Arabic-Indic digits are normalized for numeric parsing while original source text is retained.
- Regression coverage added for both cases. Test execution remains pending; workflow is manual-only and was not dispatched to avoid producing an APK.
- Source: `ddbb818b80bab545fc685ddc3a669bf45d1844bc`; tests: `2530a7b55c882b259271db0c0b4a08bd6ad92b4a`.
- Version/build unchanged: `0.3.0-dev / 10`.


### 2026-12-06 — Import and Quran boundary regression expansion
- Added CSV regression coverage for Eastern Arabic-Indic digits (۰–۹) and for ambiguous repetition wording accompanied by explicit selectable numeric alternatives; source wording must remain intact.
- Added Quran wird tests for sequential Surah transitions, exact corpus-end behavior versus wrap-around, and invalid range rejection.
- These are test-source additions only. Tests have not been executed; no APK/build was generated and no device acceptance is claimed.
- Test commits: `74f31ca9cb0ee0c2b64ea1a43a461fb1b38add37` and `2c59bea6c68ff10bc0155e8f69d3529d8de4c843`.
- Version/build unchanged: `0.3.0-dev / 10`.


### 2026-12-06 — Settings Studio persistence coverage
- Added an Android instrumentation test covering round-trip persistence of Home appearance settings: custom palette, card style/opacity, illustrated icons, typography, image-library URIs and selection, crop position/fit, overlay, Home theme, and per-card overrides.
- This expands test coverage only; instrumentation has not been executed. Existing settings storage and legacy keys were not changed.
- Test commit: `56147c89b0211a5594679a8a4e5a340a2c709673`. Version/build unchanged: `0.3.0-dev / 10`.


## 0.3.0-dev — 2026-12-06 (Adhan diagnostics)
- Added safe Android log diagnostics when the prayer alarm receiver cannot launch the Adhan playback foreground service; selected audio content URIs are not written to logs.
- Added diagnostics for foreground-service initialization, denied audio focus, MediaPlayer preparation/start failures, and playback error callbacks.
- No behavior or permission expansion is claimed. Device delivery and playback remain unverified.
- Tests/build not run for this change; no APK produced. Version/build remain 0.3.0-dev / 10.


## 0.3.0-dev — 2026-12-06 (Quran daily-plan navigation)
- Added a strict resolver for daily-plan Quran targets: Surah, Juz, Hizb, and page ranges, using the installed verified offline Quran corpus and its Madinah page metadata.
- Daily-plan Quran actions now open the reader at the resolved starting page; the reader stores that page using its existing last-read position preference.
- Added JVM test source for target lookup, Arabic-Indic digits, and invalid/missing targets. Tests have not been executed.
- Per-task read-range progress/completion synchronization remains future work. No APK built; version/build remain 0.3.0-dev / 10.


### 2026-12-06 — Quran task range resolution
- Quran daily-plan target resolution now exposes the full page interval for Surah, Juz, Hizb, and explicit page-range targets, derived from the installed Quran corpus.
- Kept the existing start-page entry point for reader navigation compatibility; added tests for complete ranges and invalid targets.
- Tests remain unexecuted; no build/APK generated. Version/build remain `0.3.0-dev / 10`.


### 2026-12-06 — Quran daily-plan page progress
- Added date- and task-specific persistence of distinct Quran pages opened within the task's resolved page interval.
- Quran reader page navigation updates the matching daily-plan task. The plan displays opened-page progress and marks the task complete only after all pages in its range have been opened; weekly history uses the same progress.
- This measures page visits, not verified reading. Tests are authored but not run; no APK built. Version/build remain `0.3.0-dev / 10`.

- Added an Android instrumentation test source for persistence/reload of Quran task page progress; it preserves pre-existing device data. Not executed yet.


### 2026-12-06 — Quran reader navigation correction
- Returning from a Quran task now restores the originating Daily Plan so the just-recorded page progress is visible; standalone Quran reader sessions still return Home.
- Bottom-navigation destination changes clear any active Quran task context to prevent stale task/date/range state from leaking into later reader sessions.
- Source commits: `00d65d3dc4c787eab4ecd97e04b7b24386941042`, `8e94758856e1004dfe9eb4bd25e572c063ce47a7`.
- Tests/lint/build/device validation remain pending. Version/build unchanged: `0.3.0-dev / 10`; no APK generated.


### 2026-12-06 — Quran progress data integrity
- Corrupt Quran task-progress storage now raises a visible read error instead of being silently interpreted as an empty map.
- Page recording refuses to write when the existing progress payload is malformed, preserving the original bytes for recovery.
- Added an Android instrumentation regression test for corruption detection and non-overwrite behavior; not executed.
- Corrected Daily Plan progress initialization order. Version/build unchanged: `0.3.0-dev / 10`; no APK generated.

### 2026-12-06 — XLSX partial-import safety
- Malformed or missing eligible worksheets now fail the complete workbook import with a sheet-specific error instead of being silently skipped in multi-sheet workbooks.
- Added a regression test source proving a valid category plus malformed category cannot produce a seemingly successful partial DRAFT package.
- Test execution and Android SAF/device validation remain pending. No APK generated; version/build unchanged: `0.3.0-dev / 10`.

### 2026-12-06 — Content package storage integrity
- Corrupt/unreadable staged and current package files now raise an explicit integrity error instead of appearing missing. Staging, draft activation, approval, and rollback can no longer silently replace an unreadable package.
- Added instrumentation test source for staged/current file preservation. Tests not executed; issue #13 remains open pending validation. No APK generated; version/build unchanged: `0.3.0-dev / 10`.

### 2026-12-06 — Strict UTF-8 file decoding
- CSV and JSON files selected through Android's document picker are now decoded with strict UTF-8 validation; malformed byte sequences fail rather than silently corrupting Arabic text.
- UTF-8 BOM is explicitly handled before parsing. Unit test source covers Arabic diacritics, malformed bytes, and BOM.
- Tests and Android SAF/device validation remain pending. Version/build unchanged: `0.3.0-dev / 10`; no APK generated.

### 2026-12-06 — CSV parser structural validation
- CSV parsing now rejects quotes embedded in unquoted fields and non-whitespace text after a closing quote, preventing malformed rows from silently shifting columns.
- Escaped quotes and multiline quoted dhikr text remain supported; added regression test source for both malformed and multiline cases.
- Tests not executed; Android SAF and real Excel/LibreOffice files remain to be validated. Version/build unchanged: `0.3.0-dev / 10`; no APK generated.

### 2026-12-06 — Daily Plan data preservation
- Malformed saved plans now raise a visible read error instead of becoming an empty list. Normal saves validate the existing payload and refuse to overwrite corrupt data.
- Weekly history visibly flags unreadable days rather than silently presenting them as zero activity. Copy and completion paths use guarded reads.
- Added instrumentation regression source for corruption detection and preservation of the original raw preference value after a rejected save; not executed.
- Explicit recovery/export UX and test/device validation remain pending. No APK generated; version/build unchanged: `0.3.0-dev / 10`.


### 2026-12-06 — Debug evaluation build 10 verified
- GitHub Actions run `47706432584` succeeded: 188/188 JVM tests passed, Android instrumentation tests compiled, Debug lint and APK assembly passed, and APK signature/version metadata were verified.
- Emulator instrumentation execution was skipped on this push-triggered run. Lint reported 33 warnings and no errors.
- Generated Debug-only APK and ZIP for version `0.3.0-dev`, build `10`. APK SHA-256: `2baa11e440a308d19a4a51647947465f19dba0c7696118236e9070e5dc872e0d`.
- Subsequent source commits add visible content-store integrity errors and guarded Content Management reads; they are not included in this artifact and remain unvalidated.


### 2026-12-06 — Content revision user-state warning
- Content review diff now identifies removed placement IDs and warns that local progress, favorites, notes, and edits tied to those IDs are not automatically transferred to replacement IDs.
- Existing user-state records are kept outside content packages and are not automatically deleted. A safe identity migration policy remains open in issue #14; no heuristic migration is performed.
- Added after Build 10 and not yet validated in a new build.


## Prayer screen visual refinement — 2026-12-06
- User reported thick, distracting grey-blue frames around Prayer screen panels.
- Removed the outline from the next-prayer countdown card and the selected prayer-time row; removed the outline from expandable section headers.
- Disabled the shared glass border on every Prayer dashboard glass panel (setup, sun path, today's times, timetable, automation, qibla), preserving their surface fill, spacing, content, and accent highlight.
- Removed the outer outline from the Prayer Accountability card and cleaned its unused import.
- Source paths: `androidApp/src/main/java/ai/bfb/azkar/PrayerDashboardScreen.kt`, `androidApp/src/main/java/ai/bfb/azkar/PrayerAccountabilityPanel.kt`.
- This is a visual-only source change; not yet built or tested on emulator/device. Keep the app's selected theme colors and all Prayer functionality unchanged.

### Prayer screen visual refinement
- Replaced the outlined edit-prayer-settings action with a borderless text action using the existing accent color, reducing another prominent frame on the Prayer dashboard.
- Source commit: `294905ba40ef7c1af38a340f42fee6c70cbb15ff`. Not yet built or device-tested; version/build remain `0.3.0-dev / 10`.


### Prayer times row de-cluttering — 2026-12-07
- Non-selected prayer-time rows now use a transparent background instead of drawing a second nested panel inside the main times card; the upcoming prayer retains its soft accent highlight.
- Source commit: `df8e07b207985dd94ac53fd791a5f14847885db6`.
- Visual-only; not yet built, linted, or device-tested. Version/build remain `0.3.0-dev / 10`.


### V11 source + matrix membership support — 2026-12-07
- Added the V11 source JSON to Android assets and extended the importer to its `master_items` / `total_unique_items` `by_sheet` format.
- Added in-app matrix editing with checkbox membership updates and new DRAFT revisions.
- Appends only; no build or device validation has been performed. Version/build remain 0.3.0-dev / 10.


## 2026-12-07 — V11 content source

- The latest Dropbox upload `موسوعة_الأذكار_الشاملة_V11.json` is the sole bundled encyclopedia source: `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`.
- The uploaded V11 records, sheets, and `by_sheet` mapping are structurally identical to the previously reviewed V10_2 dataset; only the title was normalized to V11. 291 unique source records; the importer excludes the one technical app-feature record, leaving 290 dhikr records.
- No V10/V10_2/235-item legacy JSON assets are used by the app.
- Validation and Debug APK build are pending CI; do not label a build as successful before the workflow finishes.


## 2026-12-08 — Prayer experience planning
- Added `docs/PRAYER_MASTER_EXECUTION_PROMPT.md` with research-backed product strategy, detailed execution phases and acceptance criteria.
- Expanded prayer bundle requirements to include Fard outcome states, congregation/first-jama'ah, rawatib, Adhan response, dua after Adhan, post-prayer adhkar, Qiyam, Shaf/Witr and separate analytics.
- Recorded the separate Dhikr plan navigation defect in Issue #24.
- No app code or APK changed in this planning batch.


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


### Prayer automation reliability — 2026-12-08
- Added a foreground retry for quiet-mode restoration when DND policy access was unavailable at the original restore alarm.
- Preserved the manual-DND guard so the app does not overwrite a newer user-selected interruption filter.
- Validation pending: no tests, lint, APK build, or device checks were run.


### Prayer setup — IANA time-zone selection (2026-12-08)
- Added a searchable list of valid IANA time-zone IDs to the prayer setup dialog; manual entry remains available and save-time validation is retained.
- No build or tests were run.


### Prayer automation recovery — 2026-12-08
- Preserved active quiet-mode restoration alarms even when prayer-time settings are unavailable.
- Added expired quiet-mode reconciliation during boot, time/time-zone changes, package replacement, and exact-alarm permission-state events.
- Validation remains pending; no build or tests were run.


## 2026-12-08 — Prayer branch verification checkpoint

- Corrected the final `MainActivity` callback wiring and removed the duplicated `onOpenPrayerAccountability` argument. Latest source commit: `145ca9ee0edd400c1fb63d705cd95f1fef087b52`.
- GitHub Actions run `47995164087` completed successfully against the PR merge preview (`08eeb12c515a53fd0708077f71d43825abf02f42`): `testDebugUnitTest`, `compileDebugAndroidTestKotlin`, `lintDebug`, and `assembleDebug` all succeeded.
- Unit test report: 238 tests, 0 failures, 0 ignored. Lint completed with non-fatal warnings, including dependency-update notices, target SDK guidance, and redundant SDK checks.
- Produced and verified Debug APK `Azkar_v0.3.0-dev_build10_debug.apk`; package ID `ai.bfb.azkar.debug`; version `0.3.0-dev`; versionCode 10; APK SHA-256 `055f5d1a406365b60c945cd0ae2b668e2700d52932af59c60193af1b9de1fc6c`. APK signature verification passed with the Android Debug certificate using APK Signature Scheme v2.
- A versioned Debug ZIP package and build metadata/checksum artifact were also generated. No Release APK was produced.
- This is CI acceptance only: no physical-device validation has been performed. PR #28 remains open and unmerged because per-prayer iqama modes, complete prayer bundles, saved/global location workflows, and the licensed Adhan catalogue remain outstanding.
- Version/build remain unchanged. Do not treat the Debug artifact as a production release.


## 2026-12-08 — Prayer, Adhan, and accountability follow-up

- Added per-prayer iqama reminders with independent disabled / delay-after-Adhan / fixed-local-time modes and one-time migration from the previous global preference.
- Corrected iqama scheduling so it does not depend on the general prayer-notification or smart-silent selections; notification content now reflects the selected per-prayer mode.
- Hardened invalid stored fixed-time recovery.
- Prayer accountability now records Adhan response, dua after Adhan, first-jamaah goal separately from the jamaah outcome, and post-prayer adhkar completion. The post-prayer adhkar action opens the canonical V11 bundle for that prayer.
- Added separate summary counters and unit / persistence round-trip coverage for the new fields.
- Adhan playback releases an existing audio-focus request before replacing active playback.
- CI run `48002542275` passed on PR head `d900165eb33a9de4100af15dbfd296b0f0d2ecca`: 245 unit tests passed, 0 failed, 0 ignored; debug instrumentation Kotlin compilation, lint, APK assembly, signing verification, and packaging all succeeded.
- APK SHA-256: `86120ed96e04f2675c2349ba172d13e6ade96b8d70e683cee9e76dff2288511a`; version `0.3.0-dev`, build 10, package `ai.bfb.azkar.debug`.
- The CI APK is still signed with a temporary runner Debug certificate because `AZKAR_DEBUG_KEYSTORE_BASE64` has not yet been configured. It is not guaranteed to install as an update over the previous Debug APK. See `docs/DEBUG_SIGNING_SETUP.md`. No Release build or physical-device validation is claimed.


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


## 2026-12-08 — Adhkar Experience Redesign workstream
- Recorded approved decisions: in-app + opt-in external bubble, gesture + visible Adhkar drawer control, and Show All + sequential Undo + durable history.
- Added master execution prompt, product/technical specification, and phased roadmap under docs/ADHKAR_EXPERIENCE_REDESIGN_*.
- Added the first visibility-history implementation slice: domain operations and inverse undo commands, versioned SharedPreferences repository, and unit-test source.
- Audited current drawer scope and visibility state: drawer is currently rooted at app-level and contains links to non-Adhkar destinations; completion Undo stack is in-memory; manual trash remains a separate store.
- Tests/build have not been run for this branch head. The visibility history is not yet connected to UI actions. No APK produced.

- Wired durable visibility history into Adhkar: hide operations and Show All are recorded; Show All is scoped to the active collection/subgroup; sequential Undo restores the exact previous hidden/dismissed channel state; added chronological history dialog.
- Preserved hidden completed/dismissed items across group switches and Home navigation; restoration is explicit through Show All/Undo. Immediate completion Undo remains.
- Restricted the Adhkar drawer gesture and menu trigger to the Adhkar browsing route and close it when navigating away.
- Local Kotlin domain smoke test passed; Android Gradle/JUnit, lint, Compose build and APK remain unverified.

- Drawer now has a compact 340dp maximum width and expandable subgroup accordions containing nested dhikr entries; selecting an entry opens its subgroup and scrolls to that dhikr.
- Visibility operations now retain their original daily scope, preventing an old-day Undo from hiding or revealing items in today's list. Duplicate membership across legacy visibility channels is normalized safely.

- Refined the drawer to contain Adhkar navigation and Adhkar tools only; app-wide destinations no longer appear as drawer items. Category markers now use semantic vector icons.
- Added long-press drag handles for group and dhikr ordering. Subgroup order now has an independent key and preserves unrelated/hidden placement slots when saving.

- Improved shared top bar hierarchy: 56dp height, clearer 12sp count subtitles, and a refined accent-backed four-action menu trigger.
- Added app-wide System / 12-hour / 24-hour display preference for prayer times, Home, daily plan and Settings preview; stored alarm instants and scheduling logic are unchanged.
- Expanded glass, Home card, per-card and image-overlay opacity controls to 0–100%.
- Added a visual gradient color picker for global and Home appearance colors, with advanced HEX entry optional and debounced updates.
- Added unit-test source for time-format selection and opacity boundaries; not yet executed by Gradle.


## 2026-12-08 — Adhkar UX requirements and domain contract
- Added approved requirements for the iridescent bubble's expanded/dismissed/docked interaction, complete appearance and schedule controls, both-edge curtain gestures and settings, editable group labels, drag/drop ordering, and automatic hidden-item restoration policies.
- Added typed domain contracts and pure tests for bubble interaction state, curtain preferences and hidden-item restoration triggers.
- UI integration, persistence, Android overlay, schedule delivery, tests, build and device validation remain pending.


## 2026-12-08 — Adhkar preference persistence and Restore All
- Added an isolated SharedPreferences repository for bubble, curtain and hidden-item restoration preferences.
- Added long-press on the existing Undo control to restore all known hidden adhkar through a durable SHOW_ALL visibility-history event; normal tap remains one-step Undo.
- Added JVM and Android instrumentation test source. Execution and Android build validation are pending.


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


### Verification note — 2026-12-08
- Source audit confirms drag handles currently implement threshold-based row swaps, while group/category/custom-group ordering still includes step controls. These are not accepted as the requested true drag-and-drop workflow; implementation remains open.
- Added dedicated drag/drop, bubble, curtain and exact-head validation scenarios to `docs/TEST_PLAN.md`.
- No code change, Gradle test, compile, lint, APK, or device validation is claimed for this documentation-only audit.

## 2026-12-08 — Custom group drag/drop
- Added long-press free-position drag/drop for custom-group members in the group editor, using stable IDs and staged ordering saved on group confirmation.
- Added long-press free-position drag/drop for custom groups in Settings, persisting order through the existing repository. Retained raise/lower controls as fallback.
- The batch-selection custom-group list still has step-based controls; it is not yet upgraded.
- No Gradle tests, compile, lint, CI, APK or device verification is claimed for these source edits.

## 2026-12-08
- Added side-curtain subgroup reordering using the same persisted per-category subgroup order as the browse screen.
- Added drag/drop ordering to custom groups inside the multi-group selection dialog, retaining selection/edit/delete and step-order fallback actions.
- Commits: `09c47b698ae87419fb5d74e53825ab816ab99033`, `16257f0283149cb14d0658d0f5d95362da6fee68`; roadmap documentation: `caf85e5814c92760bc3f24fee487c76eb1c1dcce`.
- Not yet build- or device-validated. No APK or CI success is claimed.


## 2026-12-08 — Drag gesture refinement
- Rechecked existing drag/drop coverage before editing; did not duplicate already implemented dhikr/category/subgroup/custom-group reorder surfaces.
- Improved the shared free-position drag anchor using the finger's offset within the drag handle.
- Added edge auto-scroll with repeated visible-target resolution while the pointer is near the list viewport boundary.
- Kept persistence on successful drop only; cancellation clears transient highlighting without saving.
- Still pending: insertion-line cue, pointer/scroll tests, compile, lint, CI, APK and device validation.
- Commits: `701a62b`, `eda6137`.


## 2026-12-08 — Reorder insertion feedback
- Added a clear top-edge insertion line to the active drop target for dhikr cards, browse categories/subgroups, custom-group members and custom-group lists.
- Retained the target outline as secondary feedback; no persistence occurs until a valid drop.
- Commits: `36406bf`, `f852f5c`.
- Side-curtain reorder still uses threshold movement; no build or device validation is claimed.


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


## 2026-12-09 — Bubble + curtain coordination

- Ported the Android outside-app bubble implementation onto current main and combined it with both curtain disabled-state hamburger guards. The bubble lifecycle/synchronization remains intact, and both explicit curtain entry points now honor the curtain master switch and hamburger visibility setting.
- Source PR branches #47 and #50 remain untouched. No APK/Release generated; physical-device QA remains pending.

## 2026-12-09 — Bubble/curtain static review fixes

- Corrected external-bubble duration semantics: the visibility timer now starts when the app goes to background and is cancelled while Azkar is foreground, so keeping the app open no longer consumes the external display duration.
- Made the notification Stop action durable by persisting `showOutsideApp=false`; later lifecycle synchronization cannot silently restart the bubble.
- Applied the configured external-bubble motion and haptic preferences to the Android overlay.
- Removed UI controls that were not connected to runtime behavior (lock-screen request, scheduled triggers/quiet hours, and curtain reduced-motion). Existing stored fields are retained for backward compatibility; the UI now explains deferred platform/scheduler behavior.
- Static review only; exact-head CI and physical-device QA are pending. No APK/Release generated.
- Further hardening: explicit left/right edge-only gesture detection now replaces the broad Material drawer swipe recognizer; activity rotation no longer emits a false background transition; bubble sync re-reads durable preferences so stale Compose state cannot undo notification Stop.


## 2026-12-09 — Curtain gesture interception fix

- Tightened edge-only curtain detection so a gesture must begin on an enabled physical edge before horizontal touch slop is claimed. Horizontal swipes that begin inside the adhkar content are no longer intercepted by the curtain recognizer, preserving card-level swipe/dismiss interactions.
- The drawer's broad framework swipe recognizer remains disabled; explicit left/right edge settings and both hamburger guards remain in force.
- Source commit: `0705e9deedd5c37582ab8beaea38cd59b7f97ef5`. Exact-head CI must validate the Compose gesture API; physical touch QA remains required. No APK/Release generated.


## 2026-12-09 — Bubble settings state reconciliation

- Added a lifecycle-safe SharedPreferences listener to the bubble/curtain settings section. When the persistent notification disables the outside-app bubble, the still-composed settings screen now reloads the durable preference and reflects the OFF state on return instead of displaying stale ON state.
- The listener refreshes the additive experience preferences and unregisters when the settings section leaves composition.
- Source commit: `597be291047acb6a66778f7719ebd23dbf558f81`. Exact-head CI pending; no APK/Release generated.


## 2026-12-09 — Bubble service process-recreation recovery

- Promote the overlay service to foreground immediately after validating activation and overlay permission, before dispatching notification Restore or lifecycle actions. This covers a notification action that recreates the service after process reclamation.
- A newly created service now starts with `appForeground=false`; normal activity synchronization explicitly supplies the foreground state. This lets notification Restore work when the app process was reclaimed while the app was not active, instead of incorrectly treating a new service as foreground and suppressing the bubble.
- Commits: `1084a3cff86507f5e4e62d449da4f88b25855c8d`, `8db9a2cc33ee50f1b2daf08c6b69c49e53a51e34`. Exact-head CI pending; no APK/Release.
Quran metadata provenance audit
- Added a source audit distinguishing Tanzil Quran text from Tanzil metadata v1.0 used for page/juz/hizb-quarter boundaries.
- Recorded that structural coverage tests do not prove page-for-page equivalence with a specific King Fahd Complex Madinah Mushaf edition.
- Added the independent reference artifact, out-of-band checksum, 6,236-ayah comparison, fixtures, and device acceptance as explicit open gates.
- Documentation-only change; no app code, Quran text, APK, version/build, or package identity changed.

- Follow-up research identified a KFGQPC-derived Hafs page comparator with explicit provenance and documented limitations; recorded its source hashes and separate Juz caveats in the Quran metadata audit. No runtime or Quran data changes.


### 2026-12-09 — Quran page metadata comparison
- Compared all 6,236 Hafs ayah starts against a pinned Tanzil metadata v1.0 mirror and the quran-ws KFGQPC-derived Hafs page layer.
- Found 56 ayah-to-page assignment differences and 25 differing page boundary keys out of 604.
- Separated Juz evidence: two differences against the old quran-ws CSV layout, zero against its printed quarter grid; one of 240 rubuʿ boundaries differs (15:49 vs 15:50).
- Recorded exact repository commits/blob IDs and limitations in `docs/quran/QURAN_METADATA_PROVENANCE_AUDIT.md`. No Quran text, runtime data, app code, version/build, package identity, or APK changed.

- Added the full machine-readable comparison fixture at `docs/quran/fixtures/HAFS_TANZIL_VS_KFGQPC_COMPARISON_2026-12-09.json`, including all 56 ayah/page differences and 25 page-boundary differences; it is explicitly comparison-only, not adopted runtime data.

### 2026-12-09 — Tanzil metadata source pinning
- Inspected the live-source package builder: it fetches Tanzil metadata directly and does not currently pin its SHA-256.
- Found an independent 2026-11-03 download record (SHA-256 `8867c1d8…c5c7a`, 77,234 bytes); the pinned mirror used in the comparison computes to a different SHA-256 (`423afa57…12c4a9`, 77,211 bytes).
- Recorded the discrepancy and added a hard gate to rerun mapping comparison against the exact live bytes. Existing mapping counts remain explicitly mirror-to-mirror only until then.


### 2026-12-09 — verified Tanzil metadata snapshot comparison
- Recovered the 77,234-byte Tanzil metadata v1.0 snapshot from a public repository whose provenance names the official Tanzil URL; independently recomputed SHA-256 8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a, matching the 2026-11-03 acquisition record.
- Re-ran the complete 6,236-ayah comparison against those exact snapshot bytes: 56 page-assignment differences, 25 page-boundary differences, 2 Juz-start differences, and 1 rubuʿ boundary difference. Counts match the earlier mirror comparison.
- Clarified that this validates the recovered snapshot, not a direct live HTTP response from Tanzil in this run. The builder still lacks a checksum pin; fail-closed source pinning remains open.
- Documentation/fixture only; no app runtime data, Quran text, version/build, package identity, APK, or PR #31 files changed.


### Follow-up after PR #49 merge
- PR #49 has now merged into main. `scripts/build-quran-offline-package.py` verifies the reviewed Tanzil metadata SHA-256 and the CI workflow runs the source-pin regression tests. The earlier “builder lacks a checksum pin” statements above describe the pre-merge checkpoint only.


### 2026-12-09 — Quran ayah presentation guard refinement (PR #61)
- Confirmed the adhkar card in `MainActivity.kt` consumes `DhikrTextPresentation.displayContent`.
- Restricted brace cleanup after basmala separation to records carrying an explicit Quranic reference; added a regression test preserving literal braces when no Quran reference is present.
- No V11 source changes. Exact-head CI for the latest commit is not yet available; no build, APK, device QA, or merge is claimed.


## 2026-12-09 — Adopt Tanzil Hafs/Uthmani text source

- Documented Tanzil Uthmani v1.1 as the verbatim Hafs Quran text source, official XML download options, attribution/license requirements, and package-generation process.
- Recorded GitHub Actions run #1911 artifact `azkar-quran-offline-package-tanzil-v1.1` (308,457 bytes; about 301 KiB for the Actions artifact archive, not APK size) and its expiry/download route.
- Clarified that Tanzil metadata v1.0 is a separately pinned structural source; its current page map is not yet proven identical to an edition-specific KFGQPC 604-page reference.
- No Quran text, runtime code, default catalog URL, signing secrets, app version/build number, package ID, or APK was changed in this documentation update.
- Full report: `docs/quran/TANZIL_HAFS_TEXT_ADOPTION_2026-12-09.md`.

## 2026-12-09 — V11 first-migration data-preservation fix

- Removed destructive first-migration cleanup of staged/, approved/ and current.json from LocalContentPackageStore.
- Existing current content and every staged/approved batch are preserved. The authoritative V11 source is staged as an immutable revision and becomes current only when no current package exists; batch-ID collisions allocate a new revision.
- Added Android instrumentation regressions for preservation of existing current, staged and approved content, and for collision-free first-install revisions.
- Made Surah Al-Mulk duplicate fingerprint matching ignore both legacy braces and canonical Quranic ornaments, so the unified Quran wrapper format does not reintroduce Al-Mulk into adhkar.
- PR #55 synchronized against current main. Exact-head CI is running; no APK or device import is claimed.


## 2026-12-09 — Complete V11 Quran wrapper normalization

- Integrated unified Quranic presentation from PR #64 into the V11 workstream.
- Normalized 120 standalone Quranic records and 24 embedded Quranic quotations in six composite source records (IDs 190, 240, 252, 261, 262, 263), for 144 canonical wrapper pairs across 126 records.
- Kept the V11 source inventory at 291 master rows and verified all non-text fields unchanged. Only external delimiter characters changed; no Quran wording, diacritics, references, verse numbers, counts, benefits, or group memberships were edited.
- Added Android asset regression coverage for legacy-wrapper absence and canonical-pair count. No APK or physical-device validation is claimed.


## 2026-12-09 — Final PR #55 review refinements

- Fixed a Quran-presentation regression: unreferenced literal braces in ordinary adhkar are no longer classified or wrapped as Quranic text; legacy curly wrappers are normalized only with a parsed surah/ayah reference.
- Added tests for whole-string ordinary adhkar braces, including external non-Quran references.
- Clarified V11 final baseline as 288 records / 347 placements / 25 sections / 0 unclassified; earlier provisional counts are superseded.
- Removed the unused Release APK dispatch input; CI remains Debug-only for artifact generation.
- Exact-head CI run #48276518066 is pending; no merge or APK is claimed.


## 2026-12-09 — Synchronize Quran wrappers in V11 projections

- Applied the same Quran wrapper-only normalization to all 638 by_sheet item projections as to their master_items source bodies.
- Added a regression asserting exact projection-to-master text matches: 638 rows, zero unmatched, zero legacy wrappers, 313 canonical wrapper pairs in projections.
- No memberships, ordering, section titles, Arabic wording, diacritics, references, counts, benefits, or other non-text fields changed. Source blob SHA: `2d83b10d6f82bab92ed3ace96bf4e5f6e5d9a3ce`.


## 2026-12-09 — Quran.ws Mushaf foundation merged

- Merged PR #67 as `3ee1dd2fceeaa6e3980c4687937709ba1ae5e172`, adding the Quran.ws Hafs text adapter, pinned QVP Android renderer, Compose page host, guarded QVP page store, tests and provenance documentation.
- Exact-head CI #48318643211 passed Kotlin/unit tests, Android test-source compilation, lint and pinned 604-page archive validation. The APK job was skipped; no APK was built.
- PR #68 was closed as superseded after its stacked comparison became unsuitable. Clean-base PR #69 contains the six-file Madinah installer delta; compilation fixes and full 64-byte QVP header validation are included, with exact-head CI pending.
- The 604-page archive has been validated by CI on the runner, but the app does not yet download/install it, route Mushaf pages in the reader, or validate all 604 real word sidecars. No device acceptance or APK is claimed.


## 2026-12-09 — Secure Quran.ws Madinah installer merged

- Squash-merged PR #69 as `3f6eed072a3b8d550313da894328013fe778315b`.
- Exact-head CI #48324057139 passed pinned archive validation, JVM unit tests, Debug/Release Kotlin compilation, Android test-source compilation, and Debug/Release lint; stable Debug signing certificate verification passed.
- Inspected CI test reports: the real-release integration test reconciled all 604 Quran.ws word sidecars against Hafs page word identities successfully. Synthetic installer success and bad-publisher-digest rejection tests passed.
- Added a dedicated staged TAR.GZ installer with outer archive pinning, safe extraction, exact internal inventory/hash validation, full 604-page QVP1 header checks, and rollback-protected activation.
- Remaining work: signed `madinah_pages` catalog, dedicated downloader/worker/UI, reader routing and device acceptance. No APK was built; no app identity, version/build or signing key changed.


## 2026-12-10 — Mushaf pages delivery work (not a release)

- Consolidated reader and signed-catalog work in Draft PR #83: connect the installed Quran.ws QVP pages to the reader and publish the pinned `madinah_pages` catalog entry after full archive verification.
- PR #82 was closed as superseded after its reader change was copied into PR #83.
- Exact-head CI is pending; no merge, catalog publication, APK, or device acceptance is claimed.
- Version/build and Android signing identity remain unchanged.

## 2026-12-10 — Download Center catalog URL (not a release)

- Added the user-provided stable signed-catalog URL as the Download Center default, retaining the editable field and any previously saved custom URL.
- The URL currently returns 404 because the `quran-content` branch has not yet been published. No catalog is live and no APK was built.
- Exact-head CI remains pending; PR #83 is Draft and unmerged.


## 2026-12-10 — Quran catalog signing key rotation

- Merged PR #85; pinned a newly generated dedicated Ed25519 public key for signed Quran catalog verification and documented its fingerprint.
- Exact-head CI #2329 passed; APK build skipped. No app version/build or Android application-signing changes.
- Catalog publication remains pending manual Actions workflow dispatch with `publish_catalog=true`; the `quran-content` branch and signed catalog files are not yet present.



## 2026-12-10 — Quran catalog publication

- Published signed catalog version 1.2 to the `quran-content` branch using successful Actions run [#48434660875](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48434660875).
- Catalog includes Tanzil Uthmani v1.1 Hafs text and Quran.ws Madinah Hafs `data-v0.7.0` pages (604 pages); published artifacts include `catalog.json`, `catalog.json.sig`, `catalog.json.sha256` and the Tanzil ZIP.
- No APK was built by the publication workflow.

 
## 2026-12-10 — Bubble changes consolidated from PRs #84 and #86
- Created a fresh integration branch from current `main` (`f4f6138cda5ba8c3b36c31767f7cc5a32da88157`) and transferred the five Android source files containing the bubble reading-speed, palette/opacity, and external-service empty-text changes.
- Preserved the current-main Quran catalog public key and all unrelated main changes by transferring only the five intended source files.
- The 45-second default and 15–180-second rise-duration range remain; expanded reading pauses at the current animation progress and collapsing resumes movement.
- Palette selection and opacity are wired into the in-app chain renderer. Empty/transient external dhikr text no longer acts as a service-stop condition.
- Exact-head CI, Debug APK creation, and physical-device acceptance on phone/tablet remain pending. No merge or device success is claimed.

- Follow-up review: bubble opacity now affects the glass fill, border, shadow, and highlight without fading dhikr text or the collapse control; Lavender is selectable; JVM tests cover the rise-duration default and limits.


## 2026-12-10 — PR #88 curtain branch synchronized with #87
- Reconciled the shared bubble preference model, repository, settings selector and tests with the merged #87 behavior.
- Preserved the curtain's compact defaults (72% width / 18dp icons), reorder helper, and scoped drag/drop implementation.
- Synchronized documentation from current main before recording this continuation; exact-head CI and device acceptance remain pending. No APK built.


## 2026-12-10 — Daily Plan and prayer selective integration branch

- Ported the Daily Plan grouped routines, canonical progress/closure handling, session hide/undo, reminder recovery, prayer accountability reporting, and focused prayer follow-up from PR #80 onto a branch based on current main.
- Daily Plan prayer cards now pass the selected prayer to the accountability screen; the corresponding prayer branch opens expanded.
- Preserved current-main Quran reader routing and PR #88 curtain changes; skipped three stale curtain-overlap hunks from PR #80.
- Fixed the two synthetic timestamp fixtures that caused the previous PR #80 reminder-window tests to fail. Exact-head CI is pending; no APK or device test was performed.


## 2026-12-10 — Daily Plan / Prayer selective integration branch

- Ported selected Daily Plan reminder replay, grouped routine progress, closure snapshots, session visibility/undo and prayer accountability/automation changes from PR #80 onto a clean mainline integration branch.
- Added direct routing from each prayer task to its matching accountability row.
- Fixed two reminder-window test fixtures that previously generated negative timestamps; production guards remain unchanged.
- Preserved the current Quran reader/Mushaf path and excluded unrelated PR #80 publisher/workflow changes.
- Pending exact-head CI and review. Not merged; no APK or device test.

## 2026-12-11 — Clean rebuild V1 content contract audit
- Added a baseline audit of V1 content models, codec, validator, JSON Schema, JSON/XLSX importers, selected-record export, custom-group storage, and personalization persistence.
- Recorded compatibility boundaries, legacy user-data keys, and the distinction between selected-record export and lossless package backup.
- Documentation-only on the isolated rebuild branch; no app source, build, CI, APK, or device behavior changed.


## 2026-12-11 — Clean rebuild quality gate
- Added mandatory Architecture & Optimization Standard covering architecture, performance, memory, CPU/battery, storage, sync/offline, security, reliability, accessibility, RTL/LTR, compatibility and maintainability.
- Added the standard to the rebuild roadmap, protocol, task tracker and project state.
- No application source or runtime behavior changed; no build/test/CI/APK/device check was run.


## 2026-12-11 — First executable clean-rebuild migration
- Added Kotlin/JVM `:core-domain` and extracted V1 content models, codec and strict validator from the Android app source set.
- Moved pure model and validator tests; kept the V11 importer/asset integration test in the app module.
- Preserved V1 package names and JSON contract; Android app now depends on the new module.
- Opened Draft PR #124. Exact-head CI run `48831295922` queued/in progress; no success claim, APK, or Release output.


## 2026-12-11 — Latest prayer dashboard integration
- Integrated the latest reviewed prayer dashboard optimization/refactor chain (#99 → #110 → #111 → #112) into clean rebuild.
- Separated one-second countdown rendering from the parent dashboard's aligned 15-second refresh; retained midnight/date mismatch protection.
- Extracted prayer-time resolver and expandable header; added refresh-policy regression tests.
- Preserved the clean-rebuild nullable-coordinate compile fix. Prayer settings persistence, calculation rules and preference keys were not intentionally changed.
- Exact-head CI run [48841446040](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48841446040) passed Kotlin/tests/lint/Quran-source validation and stable Debug-keystore verification. Debug APK job was skipped; no APK was built.
- PR #124 remains Draft/open; main unchanged; device acceptance pending.


## Quran ayah contracts — selective domain migration (2026-12-11)
- Moved `QuranAyahReflection.kt` and `QuranWordMeaning.kt` with their existing JVM unit tests into `:core-domain`.
- Both production/test pairs were SHA-identical to immutable `main@189c471dcf6932bc8c57a896dddc6657093b8651` before transfer; package names and APIs remain unchanged.
- Kept `SharedPreferencesQuranAyahReflectionRepository`, Android reader/rendering, and persistence untouched in `:androidApp`.
- No Quran text, translation, license metadata, bookmarks, reflections, settings, or user data were changed.
- Exact-head CI is required before accepting the migration; no APK or Release artifact is produced.


## Quran offline package model and validation tests (2026-12-11)
- Moved `QuranOfflinePackage.kt` and its existing `QuranOfflinePackageTest.kt` into `:core-domain` without content changes; both source files were SHA-identical to immutable `main` before transfer.
- The package contract now sits beside the already-migrated Quran package manifest/ayah models and Quran word-meaning/share contracts. It validates full 114-surah/6,236-ayah distribution, all 604 Madinah pages, 30 Juz, 240 Hizb quarters, exact word offsets, Tajweed ranges and licensed translation coverage.
- Android Quran package installation/storage, readers, renderers and persisted user settings remain in `:androidApp`; no installed Quran data or user state was modified.
- Exact-head CI for this additional migration is pending; no APK or Release artifact is produced.


## Azkar count rules and Hijri occasion domain migration (2026-12-11)

| Source group | Origin | Technical/integration review | Disposition | Evidence |
|---|---|---|---|---|
| Ijtihadi count rule engine + 13 unit tests | PR #103 head 810cdc0c17d3d1bbddc9a94e7254c6b64accde97 | Pure Kotlin/JVM; precedence is placement override > most-specific matching rule > explicit legacy source-file ijtihadi count > source count; matching uses immutable source count; disabled rules ignored; conflicting equal-scope rules rejected. No Android imports. | MIGRATED to core-domain; app persistence/UI remain Android-owned. | Source copied from reviewed latest PR; exact-head CI pending. |
| Hijri occasion matcher/resolver + tests | PR #103 head 810cdc0c17d3d1bbddc9a94e7254c6b64accde97 | Pure Kotlin/JVM; explicit structured triggers only (no free-text guessing); uses existing IslamicCalendarEngine and content trigger contracts; bounded 1..366 day window and -2..+2 offset. | MIGRATED to core-domain; Android occasion screen and preferences remain app-owned. | Source copied from reviewed latest PR; exact-head CI pending. |

Current prepared core-domain inventory: 39 production Kotlin files + 38 Kotlin test files. This is a file count, not a feature-completion percentage. No user records, repetition progress, personalization keys, app identity, version, signing configuration, or APK outputs were changed.


## Hijri occasion trigger dependency repair (2026-12-11)
- CI run `48854930233` identified a missing structured trigger contract after selective migration of the occasion matcher/resolver.
- Added `HijriOccasionTrigger.kt` to `:core-domain`, preserving its existing package and JSON contract; exact-head CI must confirm compilation and regression tests.
- No APK/Release artifact was produced; no merge or main-branch changes.


## V1 occasion-trigger contract verification — 2026-12-11

- Exact-head workflow run [48858276681](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48858276681) passed: Quran catalog/signing tests, Quran.ws QVP release verification, Tanzil offline package validation, unit tests, Android test compilation, Debug/Release Kotlin compilation, and Debug/Release Lint.
- Stable Debug keystore certificate verification passed. The Debug APK job was skipped as intended; no APK or Release artifact was produced.
- Added an explicit ContentPackageJsonCodec round-trip test for structured Hijri occasion triggers and aligned the V1 JSON Schema with the validator's existing null-as-empty compatibility behavior.
- The schema/test follow-up is isolated on work/content-v1-codec-contract-2026-12-11; it requires its own exact-head CI before acceptance.


## Dhikr placement domain hardening — staging (2026-12-11)

- Added a source-owned two-level taxonomy model that supports empty sections/subgroups and validates unique IDs, parent types, and sibling ordering.
- Rebuilt placement move/copy operations to resolve destination names from taxonomy, validate section/subgroup ownership, reject duplicate destination membership, preserve placement IDs on move, and create new IDs on copy.
- Re-numbering now sorts by stored position with original list index as a stable tie-breaker.
- Added domain tests for empty groups, hierarchy validation, subgroup-local positions, source renumbering, identity/count preservation, duplicate rejection, and legacy unsectioned placements.
- This work is isolated on work/dhikr-placement-domain-2026-12-11; exact-head CI is pending. No app adapter, user-group storage, or persisted user data has been changed.


## Hierarchical dhikr management — domain and storage staging (2026-12-11)

- Added a separate user-owned two-level group tree with empty roots/subgroups, stable IDs, sibling ordering, rename, subgroup reparenting, membership add/remove/move, and explicit subtree deletion.
- Added a strict versioned V2 JSON codec and an in-memory, lossless mapping from legacy CustomDhikrGroup records that preserves IDs, member order, timestamps, descriptions, colors, and group order.
- Added a SharedPreferences adapter using custom_dhikr_groups_v2 as canonical storage while retaining custom_dhikr_groups_v1 as a flattened downgrade-compatibility projection. Corrupt V2 is surfaced and never silently replaced by V1.
- Added Android storage tests for V1 read compatibility, V2 round-trip, flattened V1 projection, and corrupt-V2 safety.
- This work remains on work/dhikr-placement-domain-2026-12-11 pending exact-head CI. No existing V1 key was cleared and no device data was touched.


## 2026-12-11 — Hierarchical dhikr downgrade-conflict protection
- Exact-head CI run 48862715096 passed the Kotlin/tests/Android test compilation/Lint and Quran source checks; stable Debug-keystore verification passed. APK job skipped; no APK/Release output.
- Added an atomic SHA-256 fingerprint for the V1 compatibility projection alongside V2/V1 saves.
- V2 loading now rejects changed, missing, or un-fingerprinted V1 compatibility data rather than silently losing edits made by an older app version. Corrupt V2 remains fail-closed.
- Added Android regression coverage. This source change awaits its own exact-head CI; device preferences remain untouched and no UI/DI wiring is claimed.


## 2026-12-11 — User-group management command layer
- Added a platform-neutral controller facade that loads, validates, applies and persists hierarchical user-group commands through the V2 repository contract.
- Added tests for hierarchy, membership, stable IDs, reordering, subgroup moves, explicit subtree deletion and failed-command atomicity.
- UI remains on V1 until both existing MainActivity call paths can be migrated together; this avoids a mixed-version write conflict. Exact-head CI pending.


### 2026-12-11 — hierarchical user-group controller verification
- Exact-head CI run 48878583446 passed for commit 41d7f2c6cd7169e114b12af148fb4b9c882cb08f.
- Debug keystore verification passed; Debug APK build remained skipped. No APK or Release artifact.
- Audited the two remaining V1-backed MainActivity group-management flows; coordinated UI conversion is the next batch.


## 2026-12-12 — Approved single-owner feature architecture
- Approved centralizing user-group management in Settings → Dhikr Management, with lightweight selector/counter shortcuts instead of duplicated editors or mutation logic.
- Recorded lazy destination loading, one V2 repository/controller, stable IDs, targeted updates, lazy lists, RTL/accessibility and device profiling as implementation constraints.
- Decision only; both V1-backed UI flows are not yet converted. No device data, APK, Release, merge or main branch changed.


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

 
## 2026-12-12 — V2 management, Debug CI and Quran/Prayer audit

- Integrated hierarchical user-group management into Settings and converted batch selection to read-only V2 tree selection; no legacy V1 custom-group repository/selection references remain in MainActivity.
- Exact-head CI run [48954485235](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48954485235) passed verification and produced the update-compatible Debug artifact.
- Confirmed signed Quran catalog v1.2 lists Tanzil Hafs Uthmani v1.1 and Quran.ws Madinah Hafs pages data-v0.7.0; QuranReaderScreen is wired to the Download Center and WorkManager workers.
- Runtime gaps: unmetered-only is default, primary text worker has redirects disabled, and failure UI lacks detailed worker diagnostics. No device download success is claimed.
- Prayer dashboard has countdown refresh/rollover improvements but not the larger visible layout redesign. Device acceptance remains open.

 
## 2026-12-12 — User-reported Quran update-path finding

- User confirmed both Quran packages download successfully after a clean install, while they did not download after updating the previous installation.
- Investigation priority changed from general download/source availability to preserving and reconciling download/install state across app updates. Root cause remains unconfirmed; no update-in-place fix is claimed.

## Quran download retry recovery (2026-12-12)

- Added an explicit restart path for persisted queued/blocked Quran download work after app updates.
- Explicit restart replaces the old unique WorkManager request; active RUNNING work remains protected from replacement.
- Added unit tests for queued/blocked/running/terminal state classification. CI and device acceptance are pending; no fix is claimed as device-verified.

## Quran retry safety and prayer card compaction (2026-12-12)

- Corrected the Quran restart helper import found by CI.
- Normal download requests retain WorkManager KEEP behavior; only an explicit restart of a queued/blocked request uses REPLACE.
- Compacted the next-prayer countdown card's spacing and typography without altering prayer calculations or scheduling. Full visual acceptance and latest CI are pending.


## 2026-12-12 — Latest Debug build and prayer timetable deduplication

- Latest workflow #2761 passed on commit `aae23295cc7182cf20e78b07e4257d8452204ed4`; the update-compatible Debug APK was built, identity/version/signature-verified and uploaded as `azkar-debug-apk-2761`.
- Settings now delegates prayer schedule construction to the same `prayerTimesFor` resolver used by the prayer dashboard, removing a second calculation/manual-time implementation.
- Added resolver tests for manual and calculated schedules, including minute adjustments.
- Follow-up exact-head CI is pending; the earlier green build does not cover these newer changes. No Release APK, device acceptance or prayer-feature completion is claimed.


## 2026-12-12 — Prayer automation domain separation

- Moved pure prayer automation models and scheduling predicates into `:core-domain`; moved their JVM tests with them.
- Kept Android-specific persistence, alarm scheduling, receivers, notifications and DND in the Android module.
- No user-facing behavior or stored preference keys were intentionally changed. Exact-head validation pending; no APK built.

## 2026-12-12 — Prayer automation exact-head validation

- Workflow #2766 passed on commit `3db1cf0`, validating the pure prayer automation domain extraction and Android integration. It uploaded `azkar-debug-apk-2766`; this APK predates the latest branch head.
- Workflow #2769 passed on current branch head `8597a44` for Kotlin, unit tests, Android test compilation, lint, Quran source-package validation and stable Debug signing verification. APK assembly was skipped by the manual-only policy.
- Prayer automation extraction is CI-verified. Prayer settings UI extraction, full prayer source provenance, and device acceptance remain open.



## 2026-12-12 — Group V2 UI integration and exact-head verification

- Completed the coordinated V2 custom-group UI integration in Settings and batch selection.
- Confirmed MainActivity no longer references the V1 custom-group repository or selection model.
- Exact-head CI run 48999526225 passed source, test, lint, Quran package and signing verification.
- APK assembly was skipped by the manual-only policy; no APK or Release artifact was created.
- Device acceptance and user-data migration approval remain pending.


## 2026-12-12 — Quran text-package crash recovery

- Added deterministic recovery for interrupted active/backup replacement. Recovery validates archives through the repository decoder, restores a verified backup when active is missing/corrupt, and quarantines invalid active bytes rather than silently discarding them.
- Staging is not treated as an installed package. Persisted staging bytes and the activated archive are decoded before the previous backup is removed.
- Removing an installed text package now also removes backup and staging files to prevent unintended resurrection.
- Added four JVM recovery tests covering backup-only, active+backup, corrupt-active+valid-backup, and invalid candidates with a valid staging file.
- Commits: `79bbd5e`, `4b5c419`. Exact-head CI has not yet run; no test pass is claimed. No APK was built.

- Follow-up guard: installation aborts without deleting a backup if an existing active file remains invalid or unreconciled.


## 2026-12-12 — Quran recovery CI checkpoint and expanded regression coverage

- Exact-head workflow [#49019065891](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49019065891) passed on commit `14d4a710`: Android unit tests, Android test compilation, Debug/Release Kotlin compilation, Debug/Release Lint, Quran source validation and stable Debug signing verification.
- APK assembly was skipped; no APK was produced.
- Added a fifth recovery test covering a valid backup alongside an unverified staging file. Latest test commit: `73811d7c`. CI for this newer test is pending; the prior green run does not validate it.


## 2026-12-12 — Quran.ws page-package recovery

- Added recovery for interrupted QVP page-package replacement using the installer's uniquely named backup directories.
- Recovery verifies the complete installed directory manifest, exact inventory, all internal hashes and 604 QVP page headers before restoring a backup. Invalid active directories are quarantined where safe; staging is never promoted.
- The page reader performs recovery only when a backup candidate exists, avoiding full package validation during ordinary reads.
- Added four recovery tests for backup + staging, active + backup, corrupt active + valid backup, and invalid backup + staging.
- Latest code commit: `055b3fe`; exact-head CI is pending. The prior successful CI run predates this code.
- No APK, Release build, merge or main update.


## 2026-12-12 — QVP recovery concurrency hardening

- Serialized page-package recovery across reader instances with a shared process-wide lock.
- Added a concurrent-reader regression test; QVP installer recovery suite now contains seven tests.
- Latest code commit `0487673e`; exact-head CI is pending. No APK was built.


## 2026-12-13 — Quran page reader/install lock

- Page reads now use the same process-wide lock as QVP package installation and crash recovery, preventing readers from racing with the active-directory swap.
- Added a deterministic latch-based test proving the reader blocks while the package lock is held and resumes after release.
- Commits: `5b03deb`, `d4f6152`, `1b5d397`. Exact-head CI for `1b5d397` is pending/not yet visible; previous run #2802 passed only on parent `b817793` and did not build an APK.
- PR #124 remains Draft/open; no merge, Release build, APK or device acceptance is claimed.


## Main Settings stability — 2026-12-13 (single task checkpoint)
- Moved typed settings persistence to serialized IO work; moved global/category target fan-out and Daily Plan completion-map preparation off the UI thread; moved individual/bulk Daily Plan writes and reminder rescheduling to IO.
- Added eight unit tests for target precedence, custom overrides, unchanged counter progress, Daily Plan completion boundaries, and large collections (10,000 Dhikr).
- Exact-head CI passed on `c0c498bc94383a0887b71b1e1cd10829f756d94c` (workflow #2829): [Actions](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49111722291).
- This is not device acceptance: no APK was produced in this run; physical-device reproduction remains the final acceptance gate. PR #124 remains Draft/open and unmerged.


## 2026-12-13 — Daily Plan redesign target documented

- Created canonical full redesign specification at `docs/DAILY_PLAN_REDESIGN_TARGET_2026-12-13.md` and tracking Issue #126.
- Captured setup, execution/display, progress and dedicated calendar; persistent routine templates and date/weekday recurrence; adhkar morning/evening/during-day periods; personal adhkar authoring; Quran reader return flow; prayer hierarchy; separate adhkar-card and repetition totals; historical accountability; and operational-day boundary options.
- Documentation/issue only: no app source/UI behavior changed, no APK/build, no Release, and no PR merge.


## 2026-12-13 — Daily Plan first UI slice
- Added the first adaptive four-area Daily Plan launch surface: Setup, View, Progress, and a dedicated Calendar entry.
- Connected Setup to the existing task-add flow, Progress to existing date progress/closure data, and Calendar to date selection. Existing counters and repositories remain authoritative.
- This is an initial presentation slice only; recurring/scheduled rule model, custom adhkar authoring, full calendar projection, period-specific execution and acceptance tests remain pending. No APK/Release build or merge.


## 2026-12-13 — Daily Plan domain foundation
- Added platform-neutral routine, scheduled recurrence and date-override contracts plus a read-only daily projection engine with stable source provenance and placement-aware canonical Dhikr deduplication.
- Added timezone-aware operational-day window/date resolution for midnight, Fajr-to-Fajr and Maghrib-to-Maghrib. Routine/scheduled projected progress resets to zero; no previous-day completion is copied.
- Added JVM unit tests for recurrence, projection, overrides and boundary semantics. Tests have been authored but are not yet claimed passing; Android persistence/migration and UI integration remain pending.


## 2026-12-13 — Daily Plan rule persistence foundation
- Added a dedicated, versioned SharedPreferences store for routine rules, scheduled recurrence rules and date overrides. Rule definitions are kept separate from per-date progress and immutable closure snapshots.
- Added instrumentation coverage for persistence round-trips and refusal to overwrite malformed/unknown-schema rule data. Validation remains pending CI.


## 2026-12-13 — Global personal Dhikr and Quran import requirements
- Clarified that Dhikr authoring belongs to the global Adhkar library; Daily Plan consumes durable library records rather than owning separate Dhikr content.
- Reuse the existing user-owned group hierarchy. Personal content must be separately versioned and must not modify packaged V11.
- Specified Mushaf export of one/multiple ayat into existing/new groups, with separate or combined record choice, exact verified Uthmani text and surah/ayah/package provenance.
- Documentation/decision checkpoint only; implementation and validation remain pending. No APK, Release, or merge.


## 2026-12-13 — Personal Dhikr authoring and Quran export
- Added a separate user-owned personal Dhikr library with local versioned persistence and corruption protection.
- Added manual/external Dhikr create/edit UI and a unified "أذكاري" collection.
- Added Mushaf multi-ayah selection and export with exact Uthmani text and package/source/license provenance, plus destination choice for a personal group or the general library.
- Preserved existing Mushaf share/study gestures and the immutable V11 source package. Integrated UI/export CI remains pending; no APK, Release or merge.


## 2026-12-13 — Personal group navigation and library usability
- Added first-class user group/subgroup browsing in the main curtain and connected group membership to existing Adhkar/progress views using stable IDs.
- Added group-tree refresh after management and Quran-export assignment, with non-destructive storage-error handling.
- Added personal-library search and visible benefit/source-verification notes. Exact-head CI for this batch is pending; no APK, Release or merge.


## 2026-12-13 — Preserve custom group member order
- Custom group browsing now follows saved group/subgroup positions and each group's member order, with duplicate IDs removed without changing first-seen order.
- Added domain regression tests. Exact-head CI pending; no APK or merge.


## 2026-12-13 — Daily Plan V1 → V2 migration compatibility audit

- Inspected legacy date-keyed tasks and the current V2 plan/rule contracts.
- Identified data that the current generic V2 item cannot represent losslessly: grouped Dhikr membership and per-member completion, prayer identity/subtask, Quran target/range and visited pages, plus reminders, priority and schedule-day offset.
- Documented the blocking gap and safe migration sequence in `docs/rebuild/DAILY_PLAN_V1_V2_MIGRATION_GAP_2026-12-13.md`.
- Documentation-only checkpoint. No user preferences were read or changed; no migration, key deletion, closure rewrite, read-path switch, APK, build, CI pass, merge or device acceptance.


## 2026-12-13 — Daily Plan V2 typed compatibility payload

- Added typed legacy metadata to V2 plan items for Dhikr membership/member completion, prayer identity/subtask, reminders, priority, schedule offset and source/benefit.
- Extended the rule-store codec to round-trip the optional metadata while resetting daily completion on rule definitions.
- Added a separate validated contract for date-scoped Quran page progress and focused domain tests.
- Exact-head CI remains required. No user data migration, dashboard read-path switch, APK, Release or device acceptance.


## 2026-12-13 — Quran Download Center installed-package visibility

- The Installed tab previously showed only the primary `quran_text` package, even when the separate Quran.ws Madinah page package was installed and already usable by the reader.
- Updated `QuranDownloadCenterDialog.kt` to check the verified Madinah page store off the UI thread when the Installed tab opens/refreshes, and display the 604-page `data-v0.7.0` package independently from the Tanzil text package.
- The two package types remain separate: page-package visibility does not imply that the primary text package is installed, and the existing text-package removal action still targets only the text package.
- This is a UI visibility correction only. No package data, download worker, installer, reader routing, or user preferences were changed. A dedicated Madinah package removal action is intentionally not added until worker-cancellation and installer-lock coordination are implemented and tested.
- Commit: `0005f419ae2e6fcc53199baec91599ecbc8276e7`. Exact-head CI has not yet been verified. No APK, device test, merge, or main-branch update is claimed.


## 2026-12-13 — Daily Plan UX design
- Added the complete Daily Plan UX design specification covering landing, Build, Run, Progress and Calendar.
- Refined the landing panel for responsive phone/tablet layout and a non-misleading first-use state.
- No behavior/data-source changes; remaining screens and migration are still in progress.


## 2026-12-13 — Daily Plan status correction

- Reconciled the P0 roadmap against Issue #126 and current source. Existing V1 Daily Plan, Dhikr personal library/Mushaf export, V2 rule engine/store and typed legacy payload were already present and must not be rebuilt.
- Confirmed V2 rule/projection components are not yet wired into the live dashboard; the current landing panel routes to legacy dialogs/list and a generic date picker rather than complete Build/Run/Progress/Calendar workspaces.
- V1→V2 migration remains unexecuted and blocked on complete typed mapping, Quran page-progress storage, dry-run, parity, journal, readback and rollback.


## 2026-12-13 — Daily Plan exhaustive V1 task compatibility
- Added `LegacyDailyPlanTaskMapper` for all 17 persisted V1 task kinds; unsupported/unknown values fail closed.
- Preserved grouped Dhikr membership and member completion, task-level completion/target metadata, prayer identity/subtask, Quran target kind/reference, schedule time, reminder lead, priority, benefit/source and day offset.
- Expanded `DailyPlanRuleStore` codec and Android instrumentation round-trip coverage; added pure mapping tests.
- No V1 data migration, Quran page-progress transfer, dashboard switch, APK, Release or merge.


## 2026-12-13 — Daily Plan projection and date-progress foundations
- Added versioned date-scoped Quran page-progress staging storage with validation, fail-closed corruption handling and closed-date write protection.
- Added read-only `DailyPlanProjectionCoordinator` to resolve V2 rules for open dates and return immutable closure snapshots for closed dates.
- Added Android instrumentation coverage for date isolation, corruption preservation and closed-date behavior.
- No V1 migration, dashboard read-path switch, APK, Release or merge.


## 2026-12-13 — Daily Plan read-only migration diagnostics
- Added a V1 dry-run inventory that reports per-date plan/Quran counts, mapping errors, closure state and SHA-256 source fingerprints without writing any data.
- Added instrumentation tests for read-only behavior, stable fingerprints and unknown-kind diagnostics.
- Migration writes/journal/parity/readback/rollback remain unimplemented; V1 remains live.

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



## 2026-12-15 — Date-scoped achievement verification checkpoint

- Confirmed MainActivity Daily Plan Dhikr sessions load and persist counts in the operational-date ledger; the global counter remains separate.
- Confirmed current achievement aggregation reads the ledger, rejects non-current live dates, and yields to immutable closures. Historical aggregation uses archived snapshots.
- Added regression coverage for missing grouped-member target fallback, score clamping, and canonical Dhikr shared by multiple groups.
- Exact-head CI #3057 passed for the preceding code/docs head `e393eff99f977cf7256265e8f3a22491d5010a2c`; the newly authored regression tests await their own CI run.
- No APK/Release output, V2 activation, migration writes, version/build-number change or merge.


## 2026-12-15 — Month calendar projection foundation
- Added a core-domain month calendar contract with Gregorian day numbers and Hijri year/month/day labels using the platform Hijrah chronology.
- Added strict date-evidence rules: today's live ledger, historical immutable closure/unavailable, and future planned-only. Historical live fallback and future achievement claims are rejected.
- Added JVM tests for month length, selected date, Hijri labels, leap February, evidence isolation and bounded Hijri adjustment.
- Exact-head CI for this new batch is pending. No UI, V2 activation, migration writes, APK, Release or merge.


## 2026-12-15 — Calendar source adapter (verification pending)
- Calendar marker metric is now `recordedItemCount`, matching persisted closure semantics.
- Added Android data-source adapter that reads past dates from immutable closure snapshots, delegates today's facts to an explicit live provider, and future planned counts to an explicit V1 schedule provider.
- The adapter does not read V2 rule storage or migration staging. Concrete V1 providers and UI integration remain pending.
- Exact-head CI for this batch is pending; no APK, Release, V2 activation, migration writes or merge.


## 2026-12-15 — Calendar adapter regression tests
- Added Android instrumentation coverage for date-source routing, immutable closure precedence, missing archive behavior, future planned-only markers, and corrupt-archive fail-closed preservation.
- CI pending; no UI integration, APK, Release, V2 activation or merge.


## 2026-12-15 — Concrete V1 calendar providers (verification pending)
- Added a read-only V1 calendar provider bridge. Today's facts use the date-scoped Dhikr ledger, persisted plan, Quran progress and prayer accountability, with scoring/count semantics delegated to `DailyPlanClosureCoordinator.createSnapshot` without persisting a closure.
- Future planned counts combine persisted plan tasks with generated adhkar defaults. Legacy Quran recurrence is included only for tomorrow; no future completion data is read or exposed.
- Exact-head CI for the preceding adapter batch #3061 passed; this new provider commit still requires its own CI and dedicated provider tests. No APK, Release, V2 activation or merge.


## 2026-12-15 — Daily Plan month calendar integration (verification pending)
- Added month navigation and date selection to the Daily Plan dashboard, displaying historical closure metrics, live-today progress, unavailable-history state, and future planned-only counts.
- Corrected future planned counts to deduplicate Dhikr members across groups and count explicit non-Dhikr tasks without adding implicit prayer items unsupported by future records.
- Included unsaved active Dhikr session counts in today's live calendar facts when session date matches operational today.
- Focused provider tests added. Exact-head CI for `fc24d500981809de35585928b390d4c1dd6a926d` is pending; no device acceptance or APK claimed.

## 2026-12-15 — Quran reader redesign scope and source audit
- Added `docs/rebuild/QURAN_READER_REDESIGN_SPEC_2026-12-15.md`, recording the user's Madar reference, screenshot defects, reader acceptance criteria, and explicit ayah/Story export requirements.
- Source audit: immersive mode is currently manually entered; app bottom navigation is hidden only while the immersive flag is true. The inspected page-surface input path has no horizontal page-turn gesture. The existing share renderer has a single-ayah vertical Story template (1080x1920); multi-ayah export and a full customization/save editor remain outstanding.
- No reader code was changed in this documentation batch. Figma screen authoring was blocked by the Figma MCP Starter-plan call limit; design is not claimed complete. No CI, APK, device acceptance, V2 activation, or merge is claimed.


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


## 2026-12-16 — V2 Quran launch-path audit (no code change)
- Confirmed the V2 dashboard is an opt-in, disabled-by-default preview and its Quran rows currently have no reader-launch callback.
- Confirmed V2 projection identity and the separate projection-scoped page ledger are present, but are not connected to the Quran reader.
- Confirmed the production reader launch and page callback remain V1-only (`DailyPlanTask` identity → `DailyPlanStore.recordQuranPage`).
- Identified the next bounded implementation: carry the actual `ProjectedPlanItem` into a separate V2 launch/session path, resolve its page range from exact Quran target metadata and the installed verified corpus, then write through `recordProjectedQuranPage` without touching V1.
- No source code changed in this audit; no CI dispatch, APK, device acceptance, V2 activation, merge or `main` update.

## 2026-12-16 — Unverified V2 Quran reader integration
- Added a V2-only launch path from projected Quran items to the reader, preserving V1 task launch semantics.
- Added projection-scoped page persistence through the V2 date progress ledger and progress readback in the V2 preview.
- Added safe target resolution from retained Quran target metadata and the installed Quran corpus.
- This change is committed on the V2 branch but is not yet confirmed by a workflow run or device test. No APK was produced.

## 2026-12-16 — Native V2 Quran target metadata (verification pending)

- Added a typed Quran target to V2 plan items and persisted it in the existing rule bundle as an optional additive field.
- Preserved old schema-1 compatibility: legacy target metadata is promoted only for Quran-axis items; unrelated legacy payload fields remain untouched.
- Legacy V1 mapping now populates the native target when a nonblank reference exists. V2 preview and reader launch prefer the native target and retain the compatibility fallback.
- Added mapping and rule-store round-trip test coverage. Exact-head CI and device validation have not yet been confirmed. No APK or merge.

## Unreleased — 2026-12-17 — Prayer axis approved and timing contract
- Added the user-approved Prayer Axis product specification, separating Daily Plan prayer tasks/accountability from the prayer-times/notification service.
- Approved default recurring prayer categories, configurable visibility/enablement, custom one-time/routine goals, and reminder policies.
- Changed the new-install pre-prayer reminder default from 10 to 15 minutes while preserving explicit existing preference values.
- Added a pure domain policy for accountability reminder offsets at 30/60/120 minutes, filtering events that have passed or cross the next-prayer boundary, and suppressing reminders after a recorded outcome.
- Added domain and Android repository tests for the new default and reminder timing contract. Exact-head CI is pending; Android alarm integration and post-prayer adhkar timing are not yet implemented.
- No APK, migration, production V2 activation or merge.


## Unreleased — 2026-12-17 — Prayer V1 inventory and V2 routine-default contract
- Audited all nine V1 Prayer DailyTaskKind values and the separate prayer-accountability record fields; documented lossless mapping requirements.
- Confirmed Duha is not a V1 task kind and must be introduced natively in V2.
- Added a V2 domain starter template with 28 stable default prayer routine entries, including Fard, applicable Rawatib, adhan response, dua after adhan, post-prayer adhkar, Duha, Qiyam and Shaf/Witr.
- Added independent category/per-prayer visibility and enablement policy; Android persistence and actual V2 projection remain open.
- Added/updated tests for stable identities, Rawatib targets and visibility-vs-enablement semantics. Exact-head CI pending; no APK or migration.


## Unreleased — 2026-12-17 — Prayer routine preferences persistence
- Added strict local persistence for Prayer routine category/per-prayer visibility and enablement.
- New installations default all approved routine categories and prayer slots to visible and enabled.
- Added round-trip tests proving hide/show and enable/disable are independent; corrupt/unknown schema payloads fail closed without overwrite.
- Exact-head CI pending. Settings UI and V2 routine projection remain open.


## Unreleased — 2026-12-17 — V2 Prayer default rules
- Added `DailyPlanPrayerRoutineRepository` to seed the 28 approved Prayer-axis defaults into the V2 rule store as daily recurring rules.
- Honors the stored enabled state when seeding; preserves independent visibility settings for presentation.
- Idempotent and fail-closed if an incomplete/unknown default set is found; closed dates cannot be seeded; no V1 writes.
- Added Android instrumentation tests. Exact-head CI pending/not yet visible.

## Unreleased — 2026-12-17 (V2 closure archive)
- Added a dedicated live V2 typed prayer-accountability ledger.
- Added V2 immutable closure coordination, full projected-item/progress snapshot payloads, and SHA-256 integrity checks.
- Added V2 Achievement aggregation from immutable V2 archives and the current open projection.
- Added closure-aware V2 date resolution and instrumentation tests for retry safety, typed prayer persistence, and closed-day mutation rejection.
- Verification pending; no APK or production activation.

### V2 closure scoring refinement — 2026-12-17
- Corrected V2 scoring to consume projection-scoped progress identities, including Quran pages and Dhikr-member checkmarks.
- Connected prayer scoring to typed accountability fields and excluded missed/pending obligatory prayers from completion.
- Expanded tests for concurrent closure, V1/V2 isolation, changed retries, and live-versus-archived Achievement.
- Verification remains pending; no APK or production activation.

### V2 closed-day presentation — 2026-12-17
- Added an explicit V2-closed dashboard source/presentation state and a read-only frozen-score rendering in the opt-in preview.
- Added adapter tests that preserve the exact immutable V2 snapshot.
- Production V2 remains disabled; no APK or merge.


## 2026-12-17 — V2 closure/achievement data layer (CI checkpoint)

- Completed the typed live V2 prayer ledger, immutable archive coordinator, shared closure gate, SHA-256 snapshot verification, projection-aware axis scoring and V2 Achievement aggregation.
- Added V2 closed-date resolution and read-only frozen-score presentation in the opt-in preview.
- Expanded Android instrumentation coverage for archive corruption/digest, concurrent close/write, V1/V2 conflicts, typed prayer scoring, Achievement and mutation rejection after closure.
- CI [#50067735268](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50067735268) passed on 824291c; exact-head CI [#50070665013](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50070665013) is pending on c3e90b2.
- No APK, merge, V1 mutation or V2 production cutover. Device acceptance and full Create/View/Achievement destination wiring remain open.


## 2026-12-18 — Daily Plan V2 calendar
- Added an integrated month calendar to the V2 daily-plan screen with month paging and day selection.
- Added V2-only day facts for immutable history, today's live preview, and future planned counts; unavailable days do not invent progress.
- Added Gregorian/Hijri day labels and selected/current-day highlighting.
- Repaired the progress-controls Compose test assertion API import; exact-head CI pending.

## 2026-12-19 — Figma audit transfer
- Carried the screenshot-grounded Figma visual audit and nine-screen native implementation map into the rebuild source of truth.
- Kept exact Figma layer extraction explicitly pending; no false claim of a completed editable Figma export.

Build 12 verification trigger: exact-head Kotlin/unit tests, Android test compilation, Lint, and Quran package checks.


## Unreleased — CI verification trigger repair (2026-12-19)
- Normal pushes now enter the verification job without requiring `[build]`; APK creation remains separately gated.
- PR #140 is open pending exact-head CI. No APK generated.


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


## 2026-12-21 — Mushaf blank-page viewport fix (Build 18)
- Fixed the root layout defect in the existing `QuranReaderScreen.kt`: the native QVP page container inside a `Row` had no width/weight and could measure to zero width, preventing QVP page layout and leaving the Mushaf blank.
- The page now receives the full row width in normal reading, or the remaining 36% alongside the 64% study pane.
- PR #213 merged (`633e267f88a0bfe818419a4ac3ce6308e36906ae`). Build 18 APK-only workflow `50848695285` started; device acceptance pending.

## Unreleased — 2026-12-22

- Added in-reader Quran playback controls for pause/resume, stop, seek, and volume, plus searchable reciter and offline-surah selectors.
- Expanded ayah long-press actions and text/image sharing with optional translation, tafsir, and word meanings; corrected verse text centering in share images.
- Added configurable 3D Quran page/navigation cards and a Hizb selector.
- Refreshed Quranpedia tafsir package integrity pins from the 2026-12-21 verified catalog and separated base-dump and Ibn Kathir fallback-dump version validation.


## Unreleased — 2026-12-22 (Quran share and 3D follow-up)
- Multi-ayah text sharing now uses the same optional translation/tafsir/word-meaning attachment controls as single-ayah sharing, with per-ayah source/license attribution and missing-tafsir validation.
- Added persisted 3D depth intensity and applied it consistently to the Quran page/text/Surah cards, navigation cards, and in-reader media player while retaining independent visibility switches.
- Changes committed directly to `main`; no new branch or files. Source-only update: no compile, tests, emulator, device verification, or APK build performed.


### Workflow note — 2026-12-22
- A push-triggered Build 19 APK workflow (`50990918887`) started automatically on source commit `a3eddb5b6b7d1469c7b84304aa5715178941b044`; latest observed status was Android SDK setup, before APK assembly. No manual build was requested and no artifact was confirmed. Cancellation is not exposed by the available GitHub connector.


## 2026-12-22 — Build workflow safety
- APK assembly is no longer triggered by ordinary pushes. The existing Build 19 workflow requires explicit workflow_dispatch or [build-apk] in the commit message.
- A prior automatic push-triggered run (50990918887) completed and uploaded artifact 17518489606 before this guard was added. It was not manually requested. Future pushes are protected by the guard.
- Quran multi-ayah text sharing and persisted 3D depth controls were updated on main; no device/runtime acceptance is claimed.


- Workflow-guard verification: push run 50992952187 for guard commit 8c203d6b81ddf50c4ea8e4d39df9c2ac8b73bf3e completed with conclusion `skipped`; no APK job ran from the guard change. The separate Android Verification and Release Candidate workflow was also skipped for that commit.


## Unreleased — 2026-12-22 (Quran player placement and 3D follow-up)
- The existing Quran media player is now visible by default when a verified Quran text package is loaded and is positioned below the reading surface, above the page footer.
- The ayah list now uses remaining vertical space so it does not push the player out of view. Existing playback, seek, volume, searchable reciter selection, and offline library controls remain unified.
- Added subtle perspective/depth layering to existing Quran page, text, navigation, footer, and player cards.
- Improved audio-focus-loss state synchronization and MediaPlayer listener cleanup.
- No new source files or branches. Workflow run 50996340271 and Build 19 APK-only run 50996340126 were skipped; no APK, tests, or emulator run occurred. Device acceptance remains open.


## Unreleased — 2026-12-22 (Daily Plan V2 Quran authoring)
- Replaced the nested popup target menus with an inline searchable Surah selector and inline Juz/Hizb lists inside the existing Quran-plan editor dialog.
- Made Surah-name lookup tolerant of incomplete maps and removed the unsafe map access.
- Moved Quran offline package parsing and target page-range resolution to the IO dispatcher when opening a Quran task, preventing heavy package decoding on the UI thread.
- Source-only update on main; no APK, build, tests, emulator, or device validation. Runtime acceptance remains open.


## 2026-12-22 — Daily Plan V2 Quran authoring follow-up
- Kept the existing Quran routine/non-routine authoring flow: one-time items plus daily, weekly (selected weekdays), monthly (selected month days), and yearly recurrence.
- Kept the existing optional time field and `HH:mm` persistence; made its picker an explicit trailing action so the read-only field has a reliable visible control.
- Added the missing Compose `padding` import used by the existing inline target selector.
- Source-only review; no APK, compile, tests, emulator, or device acceptance claimed.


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


## 2026-12-22 — Quran reader layout fix

- Clipped the native Quran page to the available reading viewport so the page cannot overlap the Surah-name footer while the media player appears or disappears.
- Triggered native QVP layout/redraw when the AndroidView viewport changes size, keeping Quran page geometry and ayah markers synchronized with the animated player dock.
- No tests, emulator, APK build, or device validation performed.


## 2026-12-22
- Moved the Surah-name 3D plaque from the Mushaf footer into the page itself, above the existing Bismillah on pages that begin a new Surah. Removed the Surah card from the footer; retained Juz/Hizb and page number there.
- Device visual alignment remains pending; no tests, emulator, or APK build.


## 2026-12-22 — Mushaf footer and existing Surah heading
- Restored Surah name as the third item in the shared 3D footer alongside Juz/Hizb and page number.
- Replaced the in-page duplicate Surah text overlay with a transparent 3D frame around the Surah heading already printed on the Mushaf page; no extra Surah name is drawn.
- No tests, emulator, APK build, or device validation performed.


## Unreleased — Native Surah heading frame toggle (2026-12-22)

- Replaced the empty, fixed-position Surah plaque with the QVP-native frame around the original printed Surah header. Added a persisted independent enable/disable setting. No duplicate title is rendered; footer cards are unchanged. No tests, emulator, or APK build were run.


## 2026-12-22 — Quran.ws original Mushaf ornaments (implementation branch)
- Added a separate, SHA-256-pinned cache for the official `data-v0.7.0/ornaments.qvo` asset; it does not alter the verified page-package inventory.
- Native QVP pages can now be dressed with the upstream Hafs Madinah / ordinary Hafs ornaments behind Quran ink.
- Added independent settings for ayah medallions, surah bands, page borders, and the three Hafs styles.
- Kept the legacy Compose frame off native QVP pages to prevent overlapping borders; the fallback text reader retains its separate optional frame.
- No APK build, emulator run, or tests performed in this change.
## 2026-12-23 — Daily Plan V2 Adhkar roadmap

- Recorded the closed implementation plan for multi-group adhkar, ordinary-reader parity, target-only ijtihadi rules, scheduled occurrences, and progress/reset lifecycle.
- Source audit identified the existing V11 picker, recurring rules, user group tree, ordinary reader reuse, and date-scoped progress ledger; multi-group occurrence identity and the integration between user groups and V2 authoring remain the first implementation gaps.
- Documentation only. No source implementation, tests, APK build, workflow dispatch, or device verification in this update.

## 2026-12-23 — Adhkar group progress identity foundation
- Added optional group and progress-context identity to V2 Adhkar plan items and preserved it in rule serialization without changing legacy schema handling.
- Added a schema-v2 contextual progress map. Existing schema-v1 canonical counters remain readable and are retained when contextual counters are written.
- Added regression test source for independent group counters, legacy counter readback, and factory metadata. Tests were not run.
- UI authoring, projection, and reader wiring remain open. No APK/build was produced.


## 2026-12-23 — Daily Plan V2 drag-and-drop ordering
- Replaced group and subgroup arrow ordering controls with long-press drag handles backed by the existing group-tree reorder operation.
- Replaced adhkar member arrow ordering controls with long-press drag handles; selected adhkar are displayed in saved order ahead of unselected choices.
- No new group storage path was added. No tests, compilation, lint, emulator, device validation, or APK build were performed.


## 2026-12-23 — Daily Plan V2 ijtihadi target resolution
- Connected open V2 Adhkar projections to the existing ijtihadi count resolver, including global, source hierarchy, user-created group, and per-placement scopes.
- Target changes are projection-only and do not rewrite completed repetitions or historical progress; closed snapshots remain immutable.
- Editing an existing Adhkar rule now re-resolves its target instead of carrying a stale computed target as an override. No tests, compilation, lint, emulator, device validation, or APK build were performed.


## 2026-12-23 — Daily Plan V2 occurrence and session progress
- Added schema-v3 active counters plus cumulative date/context totals with backward-compatible reads from schemas 1 and 2.
- Completing all Adhkar in a group session resets only active display counters and unhides cards; cumulative totals and target settings remain. Partial sessions resume, and a new date starts fresh.
- Scoped session undo state to date and group context. Calendar previews and immutable day-close scoring now use contextual cumulative totals and the resolved ijtihadi target.
- Added instrumentation test source for migration, independent totals, session reset and date isolation. No tests, compilation, lint, emulator/device checks, or APK build were run.


## Unreleased — 2026-12-23 (Adhkar occurrence lifecycle source review)
- Confirmed date-based occurrence projection for one-time, daily, weekly, monthly and yearly Adhkar rules.
- Confirmed each operational date has a separate active progress ledger; session presentation reset preserves date totals and earlier dates remain unchanged.
- Confirmed group-context counters and closed-date mutation protection. Existing regression test source covers these cases but was not run.
- Optional scheduled time remains persisted; notification delivery and device acceptance are not claimed complete.


## Unreleased — 2026-12-23 (Adhkar reminder context fix)
- Reminder completion now checks the Adhkar item's group-scoped progress ledger instead of the legacy canonical counter.
- Added regression test source for independent group counters and reminder suppression; not run.


## 2026-12-23 — Group-scoped Adhkar reminders
- Reminder completion now checks cumulative progress for the same group context as the visible counter, so a completed session's display reset does not cause a false reminder.
- Added regression test source for group-specific cumulative reminder suppression. Not run.


## Unreleased — 2026-12-23 (Typed Adhkar launch and session gateway)
- Added a core-domain `AdhkarLaunchRequest` and return token carrying ordered placement IDs, canonical ID mapping, target overrides, origin, captured plan date/context and restoration metadata.
- Added separate reader-session adapters for the existing global placement counter repository and Daily Plan date/context ledger. The Daily Plan adapter resolves canonical IDs from placement IDs and keeps ungrouped date-wide sessions compatible with the existing null-context ledger.
- Wired current Daily Plan task and notification handoffs to capture the typed request in `MainActivity`; legacy screens and routes remain active and unchanged for now.
- Added JVM test source for launch-contract invariants and Android instrumentation test source for ledger isolation, group-context separation and closed-date rejection. Tests were not run.
- No storage keys, V11 content, package ID, signing configuration, accepted Mushaf visuals or user data were changed. No build, APK, emulator or device run was performed.


## Unreleased — 2026-12-23 (Daily Plan Adhkar handoff metadata)
- Daily Plan group launch now carries the stable user-group ID separately from the actual progress-context ID; the dashboard groups launch batches by both so mixed contexts are never silently combined.
- Group launches preserve all projected task IDs, plus a single-task ID when applicable; the return token carries the group and a stable task anchor.
- Extended core-domain launch validation and JVM test source for grouped task identity and invalid task-ID sets. Tests remain unrun.
- No reader route was replaced. No build, APK, emulator or device validation was performed.


## Unreleased — 2026-12-23 (Daily Plan reader gateway integration)
- The active Daily Plan reader session now creates its counter adapter from the captured launch request and routes session reads/writes through it.
- Preserved the existing presentation-only reset behavior: SET with adjustTotal=false clears the active display count without reducing cumulative totals. Full-session completion still uses the existing resetActiveSession operation.
- Reader exits clear both the launch request and gateway. Legacy paths without a typed request retain their existing store fallback.
- Added instrumentation test source for presentation-only reset semantics. Not run; no build/APK/emulator/device validation.


## Unreleased — 2026-12-23 (Global Adhkar gateway integration)
- Global Adhkar progress initialization now reads placement counts through GlobalPlacementAdhkarSessionGateway.
- Standard reader increment/decrement/reset, completion undo, and focus-mode counter writes now pass through the gateway; the existing progress_<placementId> SharedPreferences keys remain unchanged.
- Target edits preserve the current count through the gateway. Linked-widget refresh and counter analytics remain in their existing flows.
- Added instrumentation test source for SET/decrement/reset against the legacy placement key. Not run.
- No visible route/UI replacement, build, APK, emulator or device validation.


## 2026-12-23 — Adhkar navigation and landing repair

- Replaced the weak collection list with a distinct raised-card landing layout; collection title opens the complete collection in the redesigned reader, while the separate chevron expands only its subgroups.
- Removed the redundant standalone “عرض المجموعة” action.
- Fixed all five remaining legacy level-1 routes: home shortcuts and curtain category actions now open the redesigned reader directly; no `adhkarBrowseLevel = 1` route remains.
- Normalized landing transitions for collections, subgroups, favorites, and personal groups through the existing collection-change handling; typed launch/session and V11 data contracts remain in place.
- Removed the obsolete `open_leaf_groups_directly` setting path, which no longer controlled any valid route.
- Source commits: `29b8293`, `b8c07bc`, `7d07ce9`, `5691a98`, `bb9de98`.
- Build 24 is the next APK validation gate. No emulator or device validation is claimed.


## 2026-12-23 — Adhkar card presentation

- Unified the card header and added the displayed-group sequence number.
- Moved source count/repetition metadata into expandable details.
- Replaced the target edit icon with a tappable target chooser and custom target entry.
- Tightened card spacing while preserving dynamic content height and existing counter/session ownership.
- No tests, build, APK, emulator, or device validation performed.

- Follow-up safeguard: the target chooser is enabled only on cards whose existing route owns target edits; Daily Plan cards continue to use their established plan-target editor, avoiding a no-op selection path.


## Unreleased — 2026-12-23 (Cross-screen Adhkar drag ordering)
- Added real long-press drag/drop to the Adhkar landing for collections, source subgroups, and user-owned root/subgroups.
- Added user-group reordering in Daily Plan shortcuts and exposed group-scoped reordering in user-group reader sessions.
- Corrected custom-group reader ordering to persist through the owning group tree, with cross-group drops blocked and hidden members preserved.
- Added drag ordering to the personal Adhkar library while retaining search-hidden record positions.
- Existing side-curtain, reader, and group-management drag paths continue using their existing stores. No schema migration, dependency, or new project path.
- Source-only changes on `main`; no tests, compilation, APK, emulator, or device validation performed.

- Follow-up: normalized drag/drop insertion so the dragged item lands immediately before the hovered sibling, consistently across all updated lists.

- Removed the old up/down arrow reorder menu actions; drag handles are the direct reorder interaction.

- Added drag/drop ordering for Daily Plan Adhkar rule items and individual members inside user-defined groups. Mutations use existing stores and preserve closed-date protection.
- Removed Adhkar up/down reorder arrows; Quran and prayer ordering controls are unchanged.

## Unreleased — 2026-12-24 (Daily Plan correction pass)
- Removed the Adhkar completion dashes; the status dot now precedes the state label and follows the completion state color.
- Increased Adhkar accent visibility and removed excess outer/nested shadows from Adhkar and Daily Plan cards.
- Daily Plan Quran editor and cards resolve Surah names and Juz/Hizb start references from the installed Mushaf metadata.
- Added long-press drag/drop ordering for multiple Quran items inside the same routine/scheduled rule. Quran single-item peer rules and user-defined prayer goals remain open.
- Daily Plan flow and full visual identity remain under review; no build, tests, APK, emulator, or device validation performed.
- Added drag/drop ordering across Quran peer rules in the same placement/origin and improved selected Juz/Hizb fields with their Mushaf opening references.
- Added validated long-press drag/drop ordering for user-defined prayer-goal peer rules in Daily Plan; built-in prayer rows and closed/date-override data are not included.


## 2026-12-24 — Daily Plan performance
- Memoized section visibility filtering and precomputed section-scoped peer/drag indexes, replacing repeated per-item scans in prayer, Quran, and Adhkar card rendering.
- Preserved existing drag/drop constraints and distinct Adhkar progress contexts.
- Lazy list composition and the missing-group display issue remain open. No manual APK/device validation was performed.
- Commits: `bf01959`, `37e56f3`, `c1109b4`.

## 2026-12-24 — Daily Plan groups and rendering
- Corrected V11 placement uniqueness to be scoped to the selected user group, consistent with the editor. Different groups can now contain the same V11 placement; duplicate placement within one group is still rejected.
- Added instrumentation regression coverage for cross-group reuse and same-group duplicate rejection.
- Memoized presentation/group/count computations and removed repeated rule-list filtering in date projection.
- Lazy composition and device validation remain pending; no APK or successful test/build is claimed.
- Commits: `d628e48`, `a8ef16d`, `43babe9`, `03b1c32`, `7915e40`.

## 2026-12-24 — Fixed Daily Plan V11 availability

- Daily Plan now imports the bundled V11 encyclopedia asset into local content storage on first use when no converted V11 package is available, fixing the “V11 not found” state in the Adhkar group editor.
- Import errors are logged for diagnosis. No APK/device verification is claimed yet.

## Unreleased — 2026-12-24 (Daily Plan canonical Adhkar group links)
- Added group-link mode to Daily Plan Adhkar authoring, including creation of a named composite group from selected existing groups. The link stores only the saved group ID; the existing rule engine stores its independent date, placement, time, recurrence, and active-until metadata.
- Added in-place link editing while preserving recurrence and active range.
- Replaced the Daily Plan Adhkar member-card presentation with canonical group links; legacy per-Dhikr plan rules and progress remain stored and untouched.
- Group opening resolves current recursive membership and de-duplicates different source placements by canonical Dhikr ID; target counts continue through the existing default/ijtihadi resolver.
- Added regression tests for link persistence/editing and canonical membership de-duplication. Not yet executed; no compile, APK, emulator, or device validation claimed.


## 2026-12-24 — Unified Adhkar drag-and-drop verification
- Completed migration of Adhkar drag surfaces to one shared gesture engine and shared ordering policy, including horizontal matrix block ordering.
- Final source audit found the long-press drag detector only in the shared engine for the migrated Adhkar surfaces; unrelated non-Adhkar gestures were left unchanged.
- GitHub Actions run `51584039664` passed unit tests, Android test compilation, Kotlin compilation, and Android Lint on `8177185`.
- Emulator and APK jobs were skipped; physical device acceptance is still pending.


## 2026-12-24 — Shading audit expanded

- Found a root-level theme routing mismatch that may contribute to cross-screen haze: default Emerald Sanctuary uses the Aurora radial-gradient background fallback in MainActivity.
- Added confirmed screen-level sources: 4–7dp Adhkar landing card elevations; 5–8dp Daily Plan editor dialog shadows and tonal elevation; translucent Prayer routine inset; Adhkar alpha fills/gradients.
- Distinguished Home image-protection overlay and modal scrims as conditional effects, not global causes. No UI changes or APK build; root-cause A/B validation is still required.

## 2026-12-24 — Shading remediation and repository cleanup

- Fixed Emerald Sanctuary root background routing so the default theme no longer receives legacy Aurora radial overlays.
- Separated shared glass surface/icon-tile drop shadows from opacity/glow; shared components default to zero elevation and support explicit opt-in depth.
- Further screen-local shading and unused-file inventory remain in progress. No files deleted without complete reachability proof. No APK or emulator run.


## 2026-12-24 — remediation and safe cleanup

- Removed full-screen radial haze from all theme background fallback paths.
- Removed translucent glass gradients and drop shadows from shared surfaces; zero elevation is now the default.
- Replaced translucent card fills and removed local drop/tonal elevation across Adhkar, Daily Plan, Prayer and app-shell screens while preserving borders, semantic highlights, drag/drop state and custom image backgrounds.
- Removed six unreachable private composables from MainActivity and two now-unused imports.
- Whole-file deletion remains pending reachability proof; no historical/migration/test/build input was deleted. No APK or emulator run.


## Verification gate

- Request no-APK Gradle verification on this exact `main` head: unit tests, Kotlin compilation (debug/release/test), and lint. Emulator and APK packaging remain disabled.


## Exact-head check — 2026-12-24

- Request Kotlin/unit-test/lint verification for the latest shading sweep. This is a no-APK, no-emulator verification request; build and emulator gates remain off.


## 2026-12-24 — Full-app shading remediation candidate

- Removed full-screen radial haze from theme fallback backgrounds and prevented Prayer/Quran routes from reintroducing it.
- Replaced shared glass translucent fills with opaque theme fills; shared surfaces and icon tiles default to zero shadow elevation.
- Removed accidental card shadows, translucent surfaces and tonal elevation across Adhkar, Daily Plan, Prayer, Quran utility dialogs, app shell and Widget Studio while retaining semantic highlights, borders, Mushaf page presentation, user image backgrounds, widget opacity controls and modal scrims.
- Removed six unreachable private composables from `MainActivity.kt` and obsolete imports. No entire file was deleted because none passed complete runtime/build/test/migration/archive reachability proof.
- Source verification is pending; no APK or emulator was run.


## Glass preference compatibility

- Kept the opacity/glow controls functional while removing transparency: the saved opacity now produces a subtle opaque tint blend, and glow adjusts the accent border. No blur, translucent haze or automatic drop shadow is used.
- Request exact-head no-APK verification after this compatibility adjustment; emulator and APK packaging remain disabled.


## Cross-screen shading — opaque tile follow-up

- Replaced shared icon-tile alpha overlays with fully opaque blends between the current theme surface and accent, retaining selected/disabled visual distinction.
- Updated all icon-tile call sites and removed the Daily Plan accent-bar transparency.
- Glass opacity/glow preferences remain functional as opaque tint/border adjustments; they do not add automatic shadows or translucent haze.
- Removed six unreachable private MainActivity composables; no whole file was deleted without complete reachability proof.
- No APK or emulator run. Exact-head source verification only.


## Cross-screen shading — final root/panel pass

- Removed the remaining non-Emerald Home dashboard ambient gradient.
- Replaced Daily Plan section/task translucent accent fills with opaque blends against the theme surface.
- Preserved user-controlled image overlays and semantic progress/selection treatments.
- No APK or emulator run; no-APK exact-head verification is triggered by this commit.



## 2026-12-24 — Focus counter and floating-bubble shadow cleanup

- Flattened the focused-reading circular counter's center from an accent gradient to a solid accent fill; preserved progress ring, count, target and tap behavior.
- Removed drop shadows from the in-app floating dhikr orb, chain-of-bubbles overlay and outside-app Android bubble elevation.
- Preserved bubble highlights, borders, gradients, opacity controls, motion, drag/scroll/long-press interactions and notification controls.
- No APK or emulator run; exact-head no-APK verification is pending.

## 2026-12-24 — Verification fix
- Removed the orphaned NavigationItem composable body left after the legacy bottom-navigation cleanup; this was the exact Kotlin syntax failure reported by CI.
- No APK or emulator run; rerun no-APK verification on the corrected main source.

## 2026-12-24 — Daily Plan shading follow-up
- Replaced remaining translucent Daily Plan launch-panel fills with opaque theme surfaces; highlighted action remains distinguishable by its accent border.
- Removed a redundant zero-dp shadow modifier from the shared Adhkar reading card.
- Kept the Quran reader's intentional 3D page/card elevations and functional selection/progress states unchanged.
- No APK or emulator run. Latest source commits require no-APK verification.


## 2026-12-24 — Cross-screen surface alpha root-cause fix

- Found the remaining shared cause of the shading/bleed-through effect: `MainActivity` assigned an alpha-bearing `glassSurface` directly to the global theme palette. Any ordinary Compose surface using `palette.surface` could therefore reveal content beneath it, making unrelated cards and screens look shaded even when they had no shadow modifier.
- The global palette now receives the pre-composited opaque `effectiveGlassSurface`. Saved glass opacity remains meaningful as an opaque color blend, while dedicated Glass components continue receiving the configured opacity/glow treatment. No feature settings or interactions were removed.
- This addresses the confirmed app-wide alpha leak; remaining local semantic tints and intentional Quran page depth are preserved. Device visual acceptance is still required to rule out platform/display-specific effects.
- No APK or emulator run. Exact-head no-APK verification required.


## 2026-12-24 — My Appointments

- Improved appointment details with one-time date and active schedule range.
- Fixed future one-time appointment pause/delete by applying the mutation lock to the appointment's effective date instead of always using today.
- Kept appointments backed by the existing V2 rule store; deleting an appointment does not delete its dhikr or group.
- No APK/emulator run. Exact-head no-APK verification pending.


## 2026-12-24 — Adhkar appointments center

- Added the first “مواعيدي” screen to Daily Plan V2, backed by the existing Adhkar recurrence rules.
- Added active/today/paused summaries and pause, resume, add, edit, and delete entry points.
- Quran and Prayer schedules remain outside this screen and unchanged.
- Verification pending; no APK or emulator build was requested.


## 2026-12-24
- Isolated the operational-day resolver from the legacy dashboard source into `DailyPlanOperationalDate.kt`, preserving its behavior and V2 call sites.
- Legacy dashboard deletion remains gated on a declaration-by-declaration usage audit.
- No APK was built and no emulator was run.


## 2026-12-25 — Daily Plan Adhkar group cards and workflow isolation

- Replaced small inline group links in the daily plan with individual group cards showing name, dhikr count, completed count, percentage and progress.
- Preserved group-specific counters/progress contexts, opening behavior and drag-reordering.
- Restricted automatic external Quran-source collection/publishing to changes in its Quran package-builder script; manual dispatch remains available. Adhkar-only pushes no longer trigger it.
- No APK or emulator run. Exact-head no-APK verification pending.


## 2026-12-25 — Appointment source preservation

- Fixed appointment editing to retain the rule's actual storage origin (routine versus scheduled), instead of inferring it from whether recurrence is one-time.
- This protects recurring weekly/monthly/yearly scheduled entries from being routed through the routine editor/update path.
- Exact-head no-APK verification pending; no APK or emulator run.


## 2026-12-25 — Daily Adhkar target and progress integrity

- Fixed group-specific target propagation into the reader so displayed targets, ijtihadi group rules and session completion checks use the same value.
- Removed unscoped-count fallback from group completion summaries to prevent cross-group progress leakage.
- Made manual in-plan counter reset preserve cumulative daily totals; session completion resets only active counters and, for unscoped sessions, only the current session members.
- Previous-day progress remains date-isolated; closure snapshots retain cumulative and active Adhkar ledgers.
- Added reset-isolation coverage. Exact-head no-APK verification pending.

## 2026-12-25 — Daily adhkar schedule wording
- Clarified the adhkar rule editor section as **موعد ظهور الذكر** and renamed the optional end date to **تاريخ انتهاء التكرار**. Clarified that one-time entries appear once on the selected date. Scheduling behavior and persisted recurrence rules are unchanged.

- Improved narrow-screen readability in adhkar landing rows: long subgroup and saved-group names now wrap to two lines with ellipsis instead of competing with count and reorder controls.


## 2026-12-25 — Adhkar reader narrow-phone layout

- Added a compact reader-header layout below 380dp: metadata and controls share the first row, completion status moves to a second row, preserving the existing wider tablet layout and all actions.
- Audited V11 source/import mapping: 291 master rows become 288 canonical adhkar and 347 placements across 25 groups; overlapping memberships are retained and canonical selection deduplicates them. No sacred text, source, virtue, or count wording was changed.


## 2026-12-25 — Narrow reader and weekly schedule fixes

- Removed a stray trailing source token in `AdhkarReadingCard.kt` reported by Kotlin compilation.
- Wrapped weekly recurrence day chips into two rows for narrow screens; day order and selection behavior are unchanged.
- Exact-head verification pending. No APK or emulator.


## 2026-12-25 — CI correction
- Removed the invalid trailing escape from `AdhkarReadingCard.kt` after CI identified the Kotlin EOF syntax error.
- Confirmed weekly day selection is laid out as two rows on narrow screens.


## 2026-12-25 — Daily Adhkar verification
- GitHub Actions run `51761583136` passed on exact `main` head `7c899d9`: Kotlin compilation, unit tests, Android test compilation and lint succeeded.
- Source review confirms linked-group cards expose member/completed counts, percentage, progress, reorder and open actions; appointment management exposes active/paused filters, pause/resume and schedule-only deletion.
- No APK or emulator/instrumentation run. Visual acceptance on phone/tablet remains pending.

## 2026-12-25 — Build 33 test handoff

- Reserved build number 33 and updated the APK-only workflow to produce `azkar-build33-debug-apk` from the latest merged main code.
- Kept the existing stable debug signing secrets and certificate checks; the workflow assembles and verifies the signed APK only.
- No unit tests, instrumentation tests, or emulator tasks are part of this APK handoff.
- The V2/legacy boundary is documented in `docs/architecture/DAILY_PLAN_V2_LEGACY_BOUNDARY.md`: V2 is the only active Daily Plan UI; V1 code remains compatibility-only until its tests and migration dependencies are retired safely.
- Build run: [51777886625](https://github.com/Mohammedazizhedia/Azkar/actions/runs/51777886625). Artifact/signature verification pending at this entry.


## 2026-12-25 — Daily Plan V2 Adhkar audit

- Reconciled the active V2 Adhkar editor, grouped display, reader handoff, counters/progress, recurrence, and responsive layout against the relevant legacy branch families.
- Confirmed no required Adhkar behavior remains to be selectively merged; stale branch snapshots are superseded or outside scope. `main` remains the only active work path.
- No source code, build, emulator, or APK changes in this audit. Remote stale branch refs were not deleted because the available GitHub action set has no branch-delete operation.


- Daily Plan Adhkar creation now uses one entry point; one-time and recurring timing are selected in the editor, with Quran and Prayer flows unchanged.


- Improved the Daily Plan Adhkar picker hierarchy and shadow-free 3D card presentation; source repetition counts are visible on each dhikr card.

## 2026-12-25 — Text color controls and Daily Plan editor repair

- Added persistent, independently configurable colors for primary app text, secondary app text, and dhikr text inside Daily Plan reading cards. Existing theme defaults remain when a custom value is blank.
- Added color pickers to Appearance Studio; changes apply immediately and can be reset to the selected theme defaults.
- Enforced readable contrast against the active app/card surfaces before applying custom text colors.
- Fixed the malformed nested dialog structure in the Daily Plan Adhkar rule editor that caused cascading Kotlin compilation errors.
- Removed the extra dialog closure that caused the Compose editor body to compile outside its composable scope. Exact-head verification is pending; APK packaging is now explicitly requested and will follow a passing verification run. No emulator.

## 2026-12-25 — Daily Plan Adhkar card layout

- Kept all existing header data and settings; changed only the completion mark to filled/outlined states.
- Moved virtue/source into the counter row (right side), retained the target-first counter on the left, and placed the Tasbeeh button below.
- Preserved counter behavior and the separate ordinary-reader counter layout. Mapped card text to existing persisted color controls; completion green is limited to the header status while counter and Tasbeeh retain the selected accent.
- Added unit coverage for completion-state logic. Exact-head verification and APK packaging are being run; no emulator.

- Follow-up: the same virtue/counter row now retains virtue and source in focus mode too; the focused circular counter remains compact and interactive. Exact-head verification follows. [verify]


## 2026-12-25 — Build 36: Daily Plan Adhkar card and color pass

- Reserved Build 36 from the verified `main` head, including the dedicated Daily Plan Adhkar card layout and persisted app/adhkar text-color controls already committed on `main`.
- Preserve the existing card header, target-first counter, virtue/source placement, Tasbeeh action, and completion-status color isolation.
- Package an update-compatible signed APK using the pinned Debug signing certificate after exact-head verification. No emulator or device automation.
- APK artifact and signature verification are pending the GitHub Actions run.


## 2026-12-26 — Daily Plan group creation repair

- Corrected the Daily Plan Adhkar editor: a user can now select V11 dhikr placements, save the selected canonical dhikr IDs as one new group, name it, and link it to the plan in the same flow.
- Group membership stores canonical IDs only; it does not duplicate dhikr text, source, virtue, or other record details. Repeated placements of the same canonical dhikr are deduplicated before saving.
- Existing saved-group links and composite groups remain supported. This change does not alter Quran or Prayer authoring.
- Added domain coverage for groups populated with canonical dhikr IDs.
- Exact-head verification is pending. No APK or emulator has been run for this correction.


## 2026-12-26 — Daily Plan group cards connected

- Wired the dedicated Daily Plan Adhkar card into the active V2 linked-group presentation. Each linked group now renders its canonical V11 members as individual cards below the group summary, instead of showing only the summary and an “open group” action.
- Card counters read/write the selected date and group progress context; reset affects that context only. The agreed target-first counter, existing header, virtue/source row, Tasbeeh action, and custom card-text color role are retained.
- Group management now lists both canonical dhikr IDs and legacy placement-ID aliases so groups created from canonical V11 selections remain editable without breaking older groups.
- Exact-head compile/test/lint verification is still required. No APK or emulator.


- Follow-up: choosing an existing user group while selecting V11 adhkar now adds the unique canonical dhikr IDs to that group and schedules one group link. If the group is already linked on the selected date, its existing schedule is reused rather than creating a duplicate. Failed plan writes restore the previous group tree.
- One-off ungrouped V11 adhkar now also render through the dedicated Daily Plan card. Canonical duplicates already represented by a linked group are suppressed in the same section.


- Final compatibility pass: canonical group IDs now preview from V11 content, map back to one display placement when opened in the Adhkar reader, and remain editable alongside legacy placement-ID memberships. Grouped and ungrouped plan cards share the same active card component and persisted text-color roles.


## V12 source reconciliation — 2026-12-26

- Preserved the active 28 master-matrix groups and 579 placements; the 26 actual workbook tabs are retained separately in `source_sheet_projection`.
- Reconciled the actual tabs: 605 source rows -> 588 canonical placements after same-tab deduplication -> 591 after the approved 210 split. Nineteen master records absent from actual tabs retain their original matrix memberships.
- The 210 split appears in the 26-tab audit projection at positions 17–20 of `أذكار وأدعية الصلاة`; no active group taxonomy change is applied pending approval.
- Importer uses active matrix local numbers and skips the V11-only Al-Mulk guard for V12 record 69.
- Quran text gate remains open: 181 referenced records, 27 with omission markers. No text was guessed. Exact-head verification is queued/running; no APK or emulator.
- Audit: `docs/content/V12_SOURCE_MEMBERSHIP_AND_QURAN_AUDIT_2026-12-26.md`.
## Unreleased — 2026-12-26 (Daily Plan Adhkar card header correction)

- Removed the duplicate target/achieved value from the card header; the header now communicates completion status only.
- Changed the incomplete status label to **غير مكتمل**; the dedicated counter row remains target-first (`target / achieved`).
- Kept the virtue/source alongside the counter and the tasbeeh action below it. No counter, target, storage, or navigation behavior changed.
- Source update committed to `main`. Compilation and tests are pending; no APK or emulator run.

## 2026-12-26
- Daily Plan Adhkar card: clarified completion state with a larger filled-green/empty-outline circle beside the existing status label; no other header fields changed.
- Daily Plan card: added a centered white check mark inside the filled green completion circle.


## 2026-12-26 — Editorial status import

- Added explicit editorialStatus to all 388 V12 canonical records: 90 verified, 252 under review, 39 ijtihad, 7 rejected.
- Updated the V12 importer to respect explicit editorial status.
- Extended the Android asset-import test with status assertions.
- This is status integration only; source text/count/context corrections remain the next step. No APK or emulator run.


## 2026-12-26 — V12 text corrections

- Completed 14 previously incomplete Quranic texts and removed stray ellipses from 10 complete verses.
- Completed full text for records 305, 343 (istikhara source corrected to Bukhari 1166), and 350 (Arafah; grade remains disputed).
- Marked partial duplicates 52→53, 159→158, and 344→343 for consolidation; record 342 remains composite.
- Updated status counts: 90 verified, 252 under review, 39 ijtihad, 7 rejected.
- No records/groups deleted or moved; no APK or emulator run.


## 2026-12-26 — Daily-plan adhkar card text themes

- Added six preset text colors (emerald, blue, turquoise, purple, burgundy, amber) to card appearance settings.
- Kept saved custom text color and the manual HEX picker.
- Preserved the existing header, target-first counter, card geometry, and completion indicator behavior.
- Verification pending; no APK or emulator run.


## 2026-12-26 — Daily Plan verification

- Fixed Quran weekly recurrence and end-date validation.
- Exact-head CI passed: Kotlin compilation, unit tests, Android test compilation, and lint (`c965427`, run `51944339465`).
- No APK build or emulator run; device acceptance remains pending.


## 2026-12-26 — Daily Plan Adhkar group-first correction
- Fixed the creation-flow gate: the group-name confirmation is now the only visible dialog before the V11 tree selector.
- New-group creation uses one collapsed-by-default hierarchy for full sections, subgroups, and individual dhikr; legacy split selection and destination-group controls are hidden from this path.
- Saves one named canonical user group and links it through the existing V2 schedule/closure path. Exact-head verification is pending.


## 2026-12-26 — Daily-plan adhkar authoring isolation
- Replaced the active `DailyPlanAdhkarRuleEditorDialog` implementation with a dedicated group-first component in `DailyPlanAdhkarGroupFirstDialog.kt`.
- Renamed the former mixed implementation to `LegacyDailyPlanAdhkarRuleEditorDialog`; it is retained only for editing previously linked legacy groups and is not used for new-group creation.
- The new flow confirms the group name first, then supports selecting complete V11 sections, subgroups, or individual dhikr, schedule placement, time, and recurrence.
- Selection persistence uses all selected source placements, including selections hidden by the current search filter.
- Static isolation check: the new component contains no legacy link/composite-group authoring state or repository access.
- Device validation and Android compilation remain pending; do not treat this change as fully verified until CI and a device test pass.


## 2026-12-26 — Daily Plan adhkar group system replacement
- Removed the mixed legacy adhkar editor and its legacy group-link/composite-group authoring API.
- New groups are now stored directly as V2 plan members using a unique plan-group ID and a persisted group name; the Daily Plan no longer reads or writes the old global user-group tree.
- New-group entry points clear any stale edit target and increment a creation-session key. Selection state starts empty for every new group; there is no existing-placement lock or forced checkbox state.
- Section, subgroup and individual selection toggles are reversible. Search filtering does not discard selected members, and canonical dhikr IDs are de-duplicated before save.
- The rule store purges legacy group-link/member items from active routines, scheduled rules and date overrides when loading; unrelated ungrouped adhkar and plan records are retained.
- Group cards, member lists, counters and group opening now resolve from the V2 plan members themselves. Saved group targets and names are persisted with each member.
- Added an Android instrumentation test for new group metadata round-trip and legacy group-item purge.
- Verification gate: run unit tests, Kotlin compilation, Android test compilation and lint. No APK build or emulator run is authorized or claimed by this change.


## 2026-12-26 — Unified adhkar group editor kickoff
- Added the closed implementation contract for one shared create/edit flow across Daily Plan and user-created adhkar groups.
- Added a shared searchable member picker with reversible section/subgroup/individual selection and integrated it into Daily Plan group authoring.
- Requirements still pending: reuse in the global group manager, combine details/member editing, inline personal-dhikr creation, migrate remaining entry points, and remove duplicate editors after migration.
- Preserved separate persistence adapters where required; no canonical content taxonomy or existing dhikr data was changed.
- Implementation is partial; CI verification is pending. No APK or emulator run.
- Prevented saving a Quran weekly schedule without selected weekdays.
- Included the schedule end date in Quran save validation, matching Adhkar and Prayer.
- Exact-head verification pending; no APK or emulator.

---

## 2026-12-26 — Responsive schedule and Adhkar group cards

- Arranged the five schedule frequencies in two responsive rows for phones and tablets.
- Increased named Adhkar group header size and added colored 3D elevation; kept individual reading cards and their counter/progress behavior unchanged.
- Applied restrained 3D depth across the three creation cards and the Quran target cards.
- Exact-head verification pending; no APK or emulator.

---

## 2026-12-26 — Daily Plan visual and terminology cleanup

- Removed the remaining user-visible routine/non-routine terminology from active Adhkar, Quran, and Prayer editors and status messages.
- Added restrained 3D depth and distinct axis tinting to the Create cards; Quran cards use larger canonical titles, direct reader entry, return-state restoration, and completion indication.
- Kept V1 models isolated as migration-only and preserved all historical/progress stores.
- Exact-head verification pending; no APK or emulator.

---

## 2026-12-26 — Daily Plan group-first schedule redesign

- Replaced the routine/non-routine creation split with one create action for Adhkar, Quran, and Prayer; recurrence is selected inside the editor (once/daily/weekly/monthly/yearly).
- New Adhkar groups now start with name confirmation, then a collapsed V11 selector that supports group, subgroup, and individual selections, including combining existing groups and individual canonical records.
- Quran targets are large, colorful, tappable 3D cards with canonical Surah/Juz/Hizb/page-range titles. Reader return restores date, workspace, axis, scroll position, and last-opened group; completed targets show a check.
- Marked V1 dashboard/task structures as migration-only; retained historical records and V2 progress/closure/prayer stores without destructive migration.
- Verification-only Actions run is being triggered for exact main head. No APK or emulator was run.

---

## 2026-12-26 — Unified Adhkar card design

- Added a global New / Classic Adhkar card selector in Appearance Studio, persisted across launches; New is the default.
- Applied the new card presentation to ordinary Adhkar reading and Daily Plan sessions while preserving the prior card as a settings-selectable fallback.
- Restored the previous card's missing actions and information in the new design: favorites, notes, personal edits, trash, reorder, completion swipe, source/virtue/repetition details, verification status, and accessible responsive behavior.
- Added preference default and persistence tests. Verification-only GitHub Actions run `51930993462` is in progress; APK and emulator were not run.

## 2026-12-26 — Daily Plan content-source compatibility

- Restored V11 as the active app content source to preserve the canonical IDs referenced by existing Daily Plan entries.
- Kept V12 separate and inactive pending completion of its documentation/review and explicit approval to merge.
- No APK or emulator run; verification pending.

## 2026-12-26 — Route Daily Plan to its dedicated card

- Daily Plan reader sessions now render `DailyPlanAdhkarCard` instead of reusing the ordinary `AdhkarReadingCard` layout.
- Ordinary adhkar browsing remains on its existing card; the two presentation paths are isolated.
- The Daily Plan card receives the selected adhkar text color while preserving contrast checks, target-first counter, and completion indicator.
- Exact-head verification pending; no APK or emulator run.

---

## 2026-12-26 — Build 37: Daily Plan card and text themes APK

- User-requested signed APK packaging from the verified `main` head after Kotlin compilation, unit tests, Android test compilation and lint passed.
- Includes the Daily Plan Adhkar completion marker (filled green circle with white check / outlined incomplete circle) and six preset card text colors plus the custom HEX picker.
- No new V12 content merge; existing V12 content is unchanged by this packaging request.
- Emulator execution remains disabled. APK upload is pending the build workflow.

---

## 2026-12-26 — Daily Plan Adhkar card text themes

- Added six ready-made writing-color themes for the Daily Plan Adhkar card: زمردي، أزرق، تركواز، بنفسجي، عنّابي، وعنبر.
- Preset selection persists through the existing adhkar text-color setting; the custom gradient color picker and HEX workflow remain available.
- Existing contrast enforcement is retained. No card layout, header, counter, or plan behavior was changed.
- Verification pending; no APK or emulator run.

---

## 2026-12-26 — V12 full authenticity audit

- Completed detailed source review of all 388 canonical V12 records and recorded decisions for wording, hadith grading, context, count, timing, variants, weak/disputed reports, athar, ijtihadi awrad, and duplicates.
- Identified 14 incomplete Quranic entries, three truncated supplications (305, 343, 350), and composite record 342 requiring separation; all 14 verses and three supplications have since been completed in the V12 JSON. Full report: [V12 authenticity audit](docs/content/V12_DHIKR_AUTHENTICITY_AUDIT_2026-12-26.md).
- This commit updates documentation only; the V12 JSON and app importer have not yet been corrected from the audit. No APK or emulator run.

---

## 2026-12-25 — Daily Plan group visibility and ijtihadi settings consolidation

- Fixed stale Daily Plan adhkar visibility by including the session hidden/dismissed sets in the Compose projection cache keys. Completed groups continue to reset active counters by design; target counts and cumulative totals are preserved.
- Made **إدارة الأذكار** the only entry point for ijtihadi count settings, bringing global enable, rules, group-level values, and per-placement overrides together.
- Removed the duplicate ijtihadi controls from general Settings without deleting or renaming stored preference keys.
- Added a regression test for restoring all completed-group members after temporary visibility state is reset.
- Added verified persistence/read-back for group target edits. Verification pending; no APK or emulator run.

---

## 2026-12-25 — Daily Plan Adhkar card redesign correction

- Replaced the active Daily Plan V2 use of the legacy `AdhkarReadingCard` with a dedicated `DailyPlanAdhkarCard` layout.
- Preserved group/dhikr hierarchy, Arabic text presentation, target editing, counter actions, and target-first display (`10 / 2` = target 10, achieved 2).
- Connected the dedicated card's text to the already persisted adhkar text-color preference with contrast protection. Existing app primary/secondary text color pickers and persistence were confirmed; no duplicate preference path was introduced.
- Adhkar still has one add entry point; recurrence or one-time scheduling is selected within the editor. Quran and Prayer flows are unchanged.
- Verification pending; no APK or emulator result is claimed.

## 2026-12-25 — Daily Plan Adhkar reading-card refinement

- Reused the existing Adhkar reading card in Daily Plan; no parallel card implementation was added.
- Added group name and in-group dhikr sequence to the header, preserving the existing dhikr title and reader content.
- Daily Plan counter now reads target/completed, target number opens the existing target editor, and the increment action stops at target with an `اكتمل` state.
- Added shadow-free layered 3D edge strokes only for Daily Plan cards. Persisted target changes through the V2 Adhkar rule repository.
- Quran, Prayer, and bubble paths were untouched. No APK or emulator was run; no-APK quality verification is pending.

## 2026-12-25 — Work status reconciliation

- Corrected stale roadmap status: Daily Plan Adhkar phone-width/responsive review and appointment editor review are complete; prior-day progress isolation is implemented and regression-covered.
- Confirmed source verification passed on product-code head `7c899d9` (run `51761583136`); subsequent commits through `814b51c` contain no Kotlin product-source changes.
- Historical PRs are not reopened as tasks. No APK or emulator run was started for this correction.

## 2026-12-25 — Daily Adhkar progress integrity

- Daily Plan sessions now resolve explicitly customized per-dhikr targets before falling back to ijtihadi or standard defaults.
- Group progress cards read date-scoped cumulative totals, so completion/reset of active presentation counters does not erase the day's achievement display.
- Contextual session reset now clears only the completed member IDs in that group context; unrelated active members, cumulative totals and event replay protection remain intact.
- Added instrumentation regression coverage for scoped reset and cumulative totals. Improved long group-name wrapping on narrow screens.
- Appointment source identity remains explicit (`ROUTINE` vs `SCHEDULED`) during edits, independent of recurrence type. Responsive review is ongoing. No APK or emulator run.

## 2026-12-25 — Daily Plan verification and legacy audit

- Kotlin compilation, unit tests, Android test compilation, and lint passed on commit `c2178db` (run 51727498352).
- Quran offline tafsir package collection and publication passed (run 51727498215).
- Confirmed V1 migration still relies on `DailyPlanMigrationDryRun`, `DailyPlanVerifiedMigrationReader`, and typed `LegacyDailyPlanTaskMapper` compatibility. The legacy dashboard-named file has no Compose screen, but its task/store helpers remain test dependencies; source removal is deferred until test migration preserves coverage.
- No APK or emulator was run.

## 2026-12-24 — Appointment management completion pass

- Added appointment filters for all, today, other active days, and paused entries.
- Editing an appointment hydrates its original recurrence, date range, time, and linked group state.
- Recurrence and end-date changes are persisted through the V2 Adhkar rule repository. When a schedule change affects one item in a shared rule, that item is split out so sibling adhkar keep their original schedule. This now covers routine rules, scheduled rules, and group links.
- Added regression coverage for both routine and scheduled multi-item recurrence isolation.
- The active count includes enabled future-start appointments.
- No APK or emulator run. Quality verification for the latest pass is running.

## 2026-12-24 — Isolate recurrence edits

- Schedule changes to one Adhkar item now split it from a shared multi-item rule so sibling items keep their original schedule.
- Added regression assertions for this isolation.

## 2026-12-24 — Persist appointment recurrence edits

- Connected the Adhkar editor's recurrence and end-date values to the V2 rule repository for existing items and group links.
- Preserve the original recurrence anchor/interval when unchanged; added a regression test for weekly recurrence and end-date updates.
- No APK or emulator run; CI verification pending.

## 2026-12-24 — Appointment UI completion pass

- Added filters and counts to My Appointments.
- Fixed edit-form hydration so existing adhkar recurrence and end-date settings are visible instead of presenting misleading defaults.
- CI verification pending; no APK or emulator run.

## 2026-12-24 — Legacy Daily Plan cleanup (safe first pass)

- Scanned all Kotlin/Java production source files for references to the legacy Daily Plan support code.
- Removed the unused `DailyPlanSchedulePreferencesStore`; retained its data model because unit tests still cover it.
- Confirmed the active app entry uses Daily Plan V2. Kept legacy task/store helpers because unit and instrumentation tests still depend on them; full source removal is deferred until those tests are migrated.
- No APK or emulator was run. CI verification is pending.

## 2026-12-24 — Cross-screen shading audit deepened

- Recorded verified runtime defaults and call paths: glass is disabled by default in AccessibilitySettings, but enabled glass couples opacity/glow to both gradients and a minimum shadow in the shared surface.
- Identified additional active contributors: icon tile 0.5dp minimum shadow, HomeQuickAction 1dp minimum, Daily Plan 1dp axis/selected surfaces, and optional Home ELEVATED 5dp/6dp cards.
- Distinguished actual shadows from alpha gradients in Adhkar reading surfaces and from the flat Prayer countdown surface.
- Defined the permanent shared fix contract: independent fill/tint/glow/shadow/state channels, explicit depth tokens, zero-shadow defaults and no stacked elevation. No UI behavior changed and no APK was built.

## 2026-12-24 — Cross-screen shading audit accepted

- Accepted a cross-screen shading investigation for the upcoming release (issue #250). Added an architecture audit document recording confirmed shared glass/elevation/gradient sources and the permanent-fix direction. This commit records scope and evidence only; no UI behavior changed and no APK was built.

## Unreleased — 2026-12-24 (Unified Adhkar drag engine — final migration)

- Completed migration of the identified Adhkar reorder surfaces to the shared vertical/horizontal Compose drag engine.
- Added source-row targeting and edge auto-scroll for reader, drawer, group tree and member editor lists where scroll state is available.
- Removed duplicate direct gesture implementations from migrated Adhkar surfaces; existing data and persistence formats remain intact.
- Final verification is pending. No APK or emulator was run.

## Unreleased — 2026-12-24 (Unified Adhkar drag migration)

- Added a single shared Compose drag lifecycle for Adhkar reorder surfaces, with vertical/horizontal axes, stable sibling targets, consistent cancellation/drop handling and optional edge auto-scroll.
- Migrated landing collections/subgroups/user groups, user-group tree management, selected-member ordering, reader items, drawer categories and matrix group headers to the shared engine.
- Routed sibling move operations through the shared domain ordering policy and kept existing persistence/data formats intact.
- Removed superseded direct gesture implementations from migrated surfaces. CI verification is pending; no APK or emulator was run.

## Unreleased — 2026-12-24 (Unified Adhkar reorder foundation)

- Documented the unified reorder architecture and selected the existing validated group-tree persistence operation as the closest repairable base; no restart or destructive cleanup.
- Added a shared core-domain reorder policy for stable-ID movement, sibling-scope validation, exact membership and visible-order merging; added focused unit tests.
- Routed reader reorder persistence through the shared merge policy and expanded reader ownership validation to recursively include nested and composite groups.
- Landing, management-panel and group-editor drag gestures remain to be migrated. No tests/CI verification, APK or emulator validation is claimed.

## Unreleased — 2026-12-24 (Focus counter lint follow-up)

- Rewrote the focus-mode increment callback's progress update as explicit map-copy, map-write and state-assignment statements. This avoids the `SuspiciousIndentation` false-positive without changing counter values, event recording or persistence behavior.
- The preceding verification run completed Kotlin compilation, unit tests and Android test compilation, then failed at Android Lint. The first lint report pointed to the focus-counter update; a fresh verification-only run on this exact `main` head is still required before closing the quality gate.
- No APK, emulator or device validation is intended for this pass.

## Unreleased — 2026-12-24 (Focus counter lint correction)

- Latest verification reached Kotlin compilation and tests, then failed on two `SuspiciousIndentation` lint errors in the Focus Mode increment/decrement callbacks in `MainActivity.kt`.
- Corrected both callback indentation points on `main` in commit `4237380fc15ffadb85fb8ca3f58e83c9027ad766`. A fresh verification-only run is required; no APK or emulator is intended.

## Unreleased — 2026-12-24 (Composite group-link compile correction)

- Fixed the missing user-group-tree refresh callback in the Daily Plan V2 content composable, unblocking the new composite-group save/rollback code path at Kotlin compilation level.
- The previous verification run exposed this compile error; verification must be rerun against the corrected main head. No APK or emulator validation is claimed.

## Unreleased — 2026-12-24 (Composite Adhkar groups + Daily Plan links)

- Added ordered references between user groups, recursive expansion, canonical-ID de-duplication, and validation against missing references or cycles; existing V2 group data remains readable.
- Group management can include any existing groups without copying or mutating their content.
- Daily Plan authoring can select an existing group or create a named composite group from selected groups, then save a reference-only link with independent schedule metadata. A newly created group is rolled back if its plan link cannot be saved.
- Daily Plan View displays canonical group links instead of the old mixed group/individual Adhkar presentations; legacy plan rules and progress records remain stored.
- Added tests for composite membership and independent schedule links. Test execution and compile verification are still pending.

---

## 2026-12-24 — Daily Plan performance optimization (partial)

- Reduced repeated work in the V2 Daily Plan: projection rows are grouped by placement in one pass; user-group sibling IDs and canonical-dhikr primary V11 placements are indexed once and reused.
- No data model, progress storage, counter semantics, group membership, ordering, navigation, or Quran/Mushaf behavior changed.
- This is an initial optimization only. The View still eagerly composes the full section/group/card tree; a lazy-list refactor and runtime verification remain outstanding. No APK or device validation is claimed.

---

## Unreleased — 2026-12-24 (Daily Plan performance investigation)

- Indexed installed Mushaf Ayah references for Juz/Hizb and Surah Ayah counts, removing repeated full-list scans.
- Indexed V11 canonical Dhikr, placements, and reader options once per content revision to reduce repeated list searches while rendering plan items.
- These are source-level optimizations only. The reported missing Adhkar groups are still under investigation, and full-screen lazy rendering, compilation, tests, APK, and device validation are not yet complete.

## Unreleased — 2026-12-24 (View workspace fit + accessible touch targets)

- Removed horizontal scrolling from Daily Plan View group action chips; chips now stack within the available width.
- Expanded both Daily Plan reorder handles to 48dp touch targets while preserving compact 24dp visible grips.
- Build 28 was superseded/cancelled during Gradle assembly and produced no APK. Build 29 is the next full-head compile and signing gate.

---


## Unreleased — 2026-12-24 (Daily Plan responsive Create + Achievement)

- Build 27 passed exact-main APK assembly and package/version/signing verification. No tests or emulator were run.
- Refactored Daily Plan Create into reusable axis cards; wide layouts use a three-card row, narrow layouts stack the cards.
- Achievement now shows separate Adhkar/Quran/Prayer progress surfaces with axis-specific colors and tracks.
- Centralized Daily Plan geometry tokens, raised axis contrast target to 4.5, and removed duplicated elevation.
- Build 28 is the next compile/signature gate; device review is still pending.

---


## Unreleased — 2026-12-24 (Emerald Sanctuary visual pass + Daily Plan V2)

- Elevated the Daily Plan V2 workspace, hero/date/navigation header, Create cards, View groups/items, and Achievement summary.
- Added light/dark-aware Adhkar, Quran, and Prayer axis accents using emerald, matte gold, and calm blue.
- Strengthened Adhkar reader-card elevation/frame and the personal counter surface.
- Fixed the missing Compose background import that blocked Build 26 compilation. Build 26 failed before APK verification/upload; Build 27 is the next exact-main signed APK gate.
- No plan data, counters, targets, progress stores, closure/archive behavior, navigation, package identity, signing identity, or Mushaf changes.

---


## Unreleased — 2026-12-24 (Adhkar content color + Daily Plan V2)

- Adhkar Arabic body, title, virtue/source details and completion status now use theme-aware, contrast-checked color roles.
- Personal counter is visually separated from the card body; completed and target values are differentiated, including focus mode.
- Daily Plan V2 Create cards now distinguish Adhkar, Quran and Prayer with coordinated axis colors. View groups, headings, progress controls, drag affordances and embedded adhkar cards follow their axis color.
- Framed the date header/navigation with the approved matte elevated surface language. No changes to plan rules, progress, closure/archive, session gateways, navigation or stored data.
- Compile, light/dark device review and Build 26 remain pending.

---

## Unreleased — 2026-12-23 (Adhkar reader correction batch)

- Personal counter now displays **completed / target** on one line; footer spacing and button height are reduced.
- Slightly increased vertical padding inside the adhkar reading card; completion status is centered between two short rules on one line.
- Expanded the drag handle's touch target to 44dp and aligned reorder targeting with the rendered list.
- Global/category target recalculation now retains each placement's resolved ijtihadi rule/override count instead of falling back to source defaults.
- Added regression tests for resolved ijtihadi targets surviving global and category default changes.
- Build 25 is the next APK-only gate; no tests or emulator in that workflow.

---

## Unreleased — 2026-12-23 (Adhkar target retention and completed-list reset)

- Personal target values are now honored from their existing saved keys even when the legacy custom-target marker is absent; target changes from the reader and settings use synchronous commits.
- Added a configurable completed-list reset cycle: incomplete lists retain their state; fully completed lists reset and reappear only after exit and re-entry.
- Added scope choices for parent collections with their subgroups, or subgroups independently, plus a manual single-subgroup reset action. The scope selected when completion is queued is honored on re-entry even if the setting is changed in between.
- Fixed the same-route return path so a completed list queued before leaving to Home is reset when that same list is opened again.
- Manual subgroup reset no longer removes an already queued parent-collection reset.
- Resetting progress does not change target values or historical counter activity. Daily Plan and Prayer session gateways remain separate.
- Reused existing progress and visibility stores; no schema migration, new route, dependency, package-ID or signing change.
- Source-only implementation on `main`; no compile, tests, APK, emulator, or device validation performed.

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

## Unreleased — Daily Plan V2 cross-module counter smart-cast fix (2026-12-23)
- Replaced two unstable smart casts of the public nullable `adhkarProgressContextId` property with safe nullable context extraction.
- Group-context counters remain isolated; legacy counts are used only when the context ID is blank or absent.
- Build 20 run `51340801602` succeeded; signed APK package/version/signature verified. No emulator or tests were run.

## Unreleased — Mushaf three-stage page presentation and Build 20 recovery (2026-12-23)
- Kept the default Hafs reader and existing settings as stage 1, reducing outer and page-card margins to near zero.
- Added stage 2: keep the page frame and Juz/Hizb/page/Surah footer cards, hide the top toolbar, and expand the page viewport.
- Added stage 3: hide toolbar/footer and remove inner/outer card frames and the QVP page frame, without changing page data or printed layout.
- Stage changes are pinch-driven at the fitted page; native zoom/reflow remains available when zoomed.
- Repaired the Daily Plan V2 resolver callback scope and missing progress-model import that blocked the previous Build 20 Kotlin compile.
- Build 20 run `51340801602` succeeded; physical-device acceptance remains pending. No emulator was used.

## Unreleased — Daily Plan V2 recurring reminder scheduling (2026-12-23)
- Audited V2 reminder scheduling, receiver revalidation, notification availability checks, deferred replay, and boot/time-change restoration.
- Fixed the rolling-window refresh so recurring weekly, monthly, and yearly plan items are discovered even when no reminder is due in the next two operational dates.
- Build 20 APK-only packaging subsequently succeeded; no emulator or tests were run.

## Unreleased — Daily Plan V2 group membership/order (2026-12-23)
- Merged the group-context work into `main` (PR #249, merge commit `226a2d3`).
- Persisted V11 canonical Adhkar membership in existing user groups when authoring V2 plan rules.
- Ordered group shortcuts and group items using the saved hierarchy and membership order.
- At the time of the merge, no tests, compilation, device checks, or APK build had been performed; Build 20 later succeeded.

---

## Unreleased — Daily Plan V2 Adhkar group-scoped authoring and counters (2026-12-23)
- Connected V2 Adhkar authoring to the existing user-created group hierarchy.
- Made source-placement duplicate checks group-aware so one canonical dhikr can be scheduled in more than one group.
- Added optional group and progress-context identity to V2 Adhkar plan items and projection deduplication.
- Added schema-2 date-scoped group counters with backward-compatible schema-1 reads; existing canonical counts remain intact.
- Connected V2 Adhkar cards and completion summaries to group-scoped counters.
- PR #249 is merged into `main` (merge commit `226a2d3`). Build 20 later passed after resolver-scope, progress-model import, and nullable-context smart-cast fixes.

---

## Unreleased — QVP page lifecycle and word-meanings download progress

- Fixed QVP page cleanup to retain the active Android page-view reference when the previous page is disposed after a replacement has already been attached. This addresses the reported crash after changing Mushaf page/frame appearance settings; device validation is still pending.
- Added explicit verification and installation progress stages for the Quranics word-meanings package, so the download center no longer appears stuck at 99% while checksum validation and installation run.

## Unreleased — Mushaf page card/frame alignment
- Align the 3D card around the Mushaf page inward when the official native page frame is enabled; restore its normal size when the frame is disabled. Footer and Surah title cards are unchanged.

## Unreleased — Build 20 Mushaf crash isolation
- Changed the newly added Quran.ws ornament layer to opt-in (default OFF) so a fresh install opens the existing native Mushaf renderer without activating the new ornament path. The feature remains available through its settings; footer and in-page 3D cards are unchanged.
- This is a containment step, not a confirmed root-cause fix. Device logcat is still needed if the plain reader path also crashes.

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

## 2026-12-22 — Latest-main Quran and Daily Plan integration

- Ported the remaining safe PR #230 fixes onto the current mainline without reverting newer work: robust per-surah catalog fallback, Quran View routing after save, full-field tap targets for Surah/Juz/Hizb selection, clarified Juz expand/open actions, and direct share actions from the ayah marker and share icon.
- Preserved the current mainline Quran share format and optional source/license setting rather than replacing them with the older PR text format.
- Created `baseline/Q3-reference-2026-12-22` at the pre-integration main commit as the protected Q3 reference.
- No tests run. APK build pending.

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

## 2026-12-22 — Build 20 candidate

- Completed the requested Mushaf header/footer and page-number 3D corrections; removed the incorrect ayah-number 3D treatment.
- Quran text share now follows `{آية القرآن} [السورة : رقم الآية]`; long-press can add the next ayah repeatedly.
- Share controls are scrollable; preview shows the selected ayah(s), with centered content and height based on actual content.
- Daily Plan V2 Create lists all saved Quran targets behind an expand/collapse control.
- Exact-head unit tests, Kotlin compilation, Android test-source compilation, and lint passed on the source head before the Build 20 release trigger.
- Build 20 / emulator gate pending. Daily Plan View → Surah → Mushaf crash remains open pending runtime evidence.

---

## 2026-12-22 — Post-Build 19 acceptance fixes

- Refined Mushaf header/footer hierarchy: removed the Hizb header badge, aligned Juz/Hizb in one footer line, and moved the 3D raised card treatment to the page number.
- Disabled the 3D ayah-number medallion.
- Standardized Quran text sharing as `{verse} [Surah : ayah]`; added repeated next-ayah selection from long press and prevented the selection label from wrapping.
- Made the share customization panel scrollable and centered the full content block in a content-sized share card.
- Moved the created Quran surah/wird list into the Daily Plan V2 Create editor behind an expand/collapse control.
- The reported View → Surah → Mushaf crash remains open pending runtime diagnosis/device acceptance. The V2 session handoff now has failure logging and a safe return to the plan.
- No APK was built; Build 19 is older than these source changes.

## Unreleased — post-Build 19 acceptance fixes (2026-12-22)

- Removed the floating Hizb badge and moved Juz/Hizb to a single-line wider footer card.
- Moved the 3D treatment to the page number; removed the 3D ayah-number overlay/settings.
- Improved multi-ayah selection, repeated next-ayah addition, and one-line selection controls.
- Standardized Quran text share as `{exact text} [Surah : Ayah]`.
- Made share customization scrollable and added selected-ayah preview.
- Daily Plan Create now lists all saved Quran rules, not only the selected date's projection.
- Guarded and logged synchronous Daily Plan → Mushaf handoff failures.
- Exact-head verification and device acceptance are pending; no APK was built.

---

## 2026-12-22 — Build 19

- Verified signed Q2 debug APK from main commit `f40d59e23613ef31cd7f9857c08b0b19909ab350`.
- Confirmed package `ai.bfb.azkar.debug`, version `0.3.0-dev`, build `19`, and unchanged signing certificate.
- Added QVP-aligned 3D ayah-number medallions with independent visibility/depth settings.
- Completed the Quran share-card sizing and customization consistency pass, retaining surah/ayah references and removing circular ornaments.
- Build workflow #51033612975 passed APK assembly, package/version/signature verification and artifact upload. Device acceptance remains pending.

---

## Unreleased — Q2 final Mushaf/share pass (2026-12-22)

- Added configurable raised 3D ayah-number medallions with depth and enable/disable settings.
- Share images now size their height to selected content within each template's minimum dimensions.
- Removed the remaining circular ornament from share cards.
- Text exports always include the surah/ayah reference, including when Quran text is excluded.
- Image customization now remains consistent across preview, direct sharing and multi-image ZIP export.

---

## Unreleased — Q2 Mushaf interactions and share studio (2026-12-22)

- Fixed a false tafsir package validation gate: the validator no longer requires a policy-review date that the existing package generator does not write into LICENSE.txt. Pinned archive SHA-256 and remaining provenance/integrity checks stay enabled.
- Rebuilt the long-press ayah action surface as 3D Share / Listen / Note cards.
- Connected Listen to the existing Quran player; vertical swipe up shows it and swipe down hides it while preserving page space.
- Added a compact 3D Juz/Hizb card using the existing reader settings.
- Unified text and image sharing in the current share studio, with selectable Quran text, translation, tafsir and word meanings.
- Standardized verse display as `﴿الآية﴾` followed by `(سورة الاسم: رقم الآية)`.
- Removed the lower image-card circle and wrapped supplemental source metadata within the frame; card height adapts to content. Added background presets, font-size scaling, frame-thickness control and optional top ornament.
- Still open: independent 3D ayah numeral treatment/settings and exact-head/device validation. No APK or test run in this pass.

---

## Unreleased — Daily Plan V2 Quran consolidation (2026-12-22)

- Retain one Quran planning path inside Daily Plan V2 for routine and one-time entries.
- Support daily, weekly, monthly and yearly routine recurrence, optional time/end date, and Surah/Juz/Hizb/page-range targets.
- Keep the searchable inline Surah selector and background Quran target resolution.
- Remove unused duplicate `QuranWirdScheduleEditor.kt` and its orphaned imports; no replacement files created.
- Confirm Q2 repair branch is already fully ancestral to `main`; Q1 baseline remains preserved.
- User requested APK. Build 19 APK-only workflow is being triggered from the final documented main commit; no test or emulator run is part of this workflow.

---

## Unreleased — Q2 Quran reader recovery (2026-12-22; no APK)

- Fix native Mushaf long-press resolution when QVP reports a multi-word verse selection, and keep the full action list scrollable.

- Preserved the earlier working Build 19 as Q1 on `baseline/Q1-build19-9517fa5`; Q2 repairs remain isolated on `fix/Q2-quran-reader-recovery`.
- Load the selected verified Mushaf page directly; a missing page 1 or 604 no longer blocks an otherwise valid current page.
- Gate the compact in-reader Quran media player behind the explicit Listen action from the ayah long-press menu, with a persisted enable/disable setting.
- Add independent persisted 3D-card controls for the Quran page, Quran text and Surah name.
- Keep the ayah long-press action list reachable with vertical scrolling.
- No APK, tests, emulator or device validation performed.

---

## Unreleased — V2-only Daily Plan runtime (2026-12-21)

- Removed the legacy Daily Plan dashboard UI and all navigation back to it.
- Switched the home Daily Plan summary, reminder scheduling/validation, notification deep links, and Quran widget progress to V2 projection/progress stores.
- Removed the V1-only calendar provider/month source and obsolete closure coordinator.
- Retained historical task/store and migration evidence internally for lossless recovery; no legacy data was deleted or rewritten.
- PR #228 merged in `94c05001453b57750c97fd92d7ab8b542ab8061f`. Source-level review only; no tests, APK, emulator, or device validation. No package/version/signing changes.

---


## Unreleased — Existing Mushaf settings hub and page-layout repair (2026-12-21)

- Extended the existing Mushaf settings dialog in `QuranReaderScreen.kt` to open its existing page identity/ornament editor, difficult-word colors, tafsir selection, download center and recitation picker; no replacement screen or new source file.
- Fixed the Row hierarchy that kept the Madinah image-page branch nested inside the text-reader container and caused the Build 18 Kotlin `Modifier.weight` RowScope compilation error.
- PR #214 and PR #215 are merged. Build 18 first attempt #50848695285 failed at compilation; corrected retry #50849938736 is in progress.
- VERSION remains `0.3.0-dev`, BUILD_NUMBER remains `18`; package ID and pinned signing identity are unchanged. No emulator or test suite run. Device acceptance and the full approved per-element Mushaf customization design remain open.

---

## Unreleased — Build 17 V2 legacy return-route correction (2026-12-21)

- Return to the originating V2 date after opening the preserved legacy V1 plan from its warning banner.
- Keep normal V1 plan entry/back behavior unchanged.
- Build number advanced to 17 because Build 16 artifact was already produced; version remains 0.3.0-dev and application/signing identity remain unchanged.
- Build 17 APK and device acceptance pending.

---

## Build 16 — V2 legacy-date authoring repair (intermediate APK)

- Keep V2 Create / View / Achievement available when a date contains safely preserved V1 plan data without a verified migration journal.
- Preserve the V1 plan unchanged and show an explicit route to open it; do not auto-migrate, overwrite or merge progress.
- Keep corrupt data, mismatched dates, incomplete staged migration payloads and fingerprint mismatches on the safe fallback path.
- Build 16 APK-only run #50815544347 succeeded; artifact #17442459580. It is not final because the return route from the legacy plan needed one more correction.

---

## Unreleased — Build 16 V2 legacy-date authoring repair (2026-12-21)

- Keep V2 Create / View / Achievement available when a date contains safely preserved V1 plan data without a verified migration journal.
- Preserve the V1 plan unchanged and show an explicit route to open it; do not auto-migrate, overwrite or merge progress.
- Keep corruption, mismatched dates, incomplete staged migration payloads and fingerprint mismatches on the safe fallback path.
- Review 201 branch refs; preserve old refs and keep quran-content as a separate content-publishing source. No branch history was deleted.
- Build number advanced to 16; version remains 0.3.0-dev and application/signing identity remain unchanged.
- Build 16 APK and device acceptance pending.

---

## Build 15 — consolidated integration (2026-12-21)

- Retained one system-Back handler within the Adhkar shelf, matching the toolbar hierarchy and preserving return routes to Daily Plan V2, legacy plan and prayer sessions; removed a duplicate handler in PR #210.
- Added adhkar period editing with safe rule splitting and preservation of sibling items, canonical identity and completed progress.
- Synchronized Daily Plan date navigation with calendar focus; scheduled times display AM/PM.
- Made Quran wird time selection open across the whole field with a 12-hour picker.
- Removed the tafsir Content-Length prerequisite while retaining streamed-size and pinned SHA-256 validation.
- Improved Tajweed digest diagnostics and set IBM Plex Sans Arabic as the default UI font.
- Build number advanced to 15; version remains 0.3.0-dev and package/signing identity remain stable.
- Build 15 APK was successfully assembled and verified in Actions run #50813271412 (artifact #17442938905); no tests/emulator ran, and device acceptance remains pending.

---

## Unreleased — Daily Plan and Mushaf recovery (2026-12-21)

- Centralized every Mushaf entry point so competing routes cannot suppress the reader; page-package completion now refreshes the actual page inventory. Verified QVP pages remain usable without optional QVL letter segmentation.
- Made the current-date legacy fallback explicit and actionable without bypassing the verified V1→V2 migration gate; the exact selected date opens in the legacy plan for view/add/edit.
- Daily Plan adhkar sessions now resolve placement IDs for display and canonical IDs for counters/progress/undo, preserve selected order, and hide dashboard chrome.
- V2 adhkar cards use one repetition counter as completion source; the duplicate completion checkbox is removed. Missing/invalid source count defaults to 1; explicit source options and plan overrides take precedence.
- Responsive legacy plan actions and explicit 24-hour schedule pickers added. Build 14 succeeded on main (workflow #50810190902); no tests or emulator run. Device acceptance remains pending.

---

## Unreleased — Daily Plan V2 four-point closure pass (2026-12-21)

- Added persisted readback verification for V2 rules, date-scoped progress and Dhikr repetition events.
- Connected per-day Dhikr repetition increment/decrement controls to the V2 plan; global counters remain independent.
- Connected built-in prayer completion controls to the typed V2 prayer-accountability ledger; custom goals remain in task progress.
- Confirmed immutable V2 close/archive and achievement read paths; kept V1 migration fingerprinted, staged and non-destructive.
- No automated tests, emulator, APK or device validation run. See `docs/daily-plan/V2_FOUR_POINT_CLOSURE_2026-12-21.md`.

---

## Unreleased — Penpot handoff and Emerald Sanctuary Compose (2026-12-19)

- Merged PR #165 with Penpot-ready RTL screen references, editable SVG component examples and canonical design tokens. Corrected Mushaf paper to pure white (`#FFFFFF`) across shared/light/dark tokens and SVG references.
- Merged PR #166 with the first Android Compose integration: low-opacity geometric home background and matte/opaque defaults for Emerald Sanctuary. Glass remains user-selectable; existing saved preferences are preserved.
- Both PRs passed exact-head Kotlin/unit tests, Android test compilation, Kotlin compilation and lint; stable Debug signing-key verification passed. No APK was built.
- Detailed screen-by-screen Penpot implementation, external Penpot workspace import and physical-device visual acceptance remain open.
---

## Unreleased — 2026-12-19 Quran offline editions, Tajweed and Wird
- Merged PR #146 with settings-route stability, one-time repetition migration, Quran paper samples, Quran Wird recurrence and future-date sequential page projection.
- Added real QVP letter-level Tajweed using the 604 verified QVL layers and official Dar al-Ma'arifa QTD1 v0.3.0 scheme.
- Added four independently packaged, attributed Quranpedia tafsirs: Al-Baghawi, Al-Sa'di and Al-Tabari (6,236 ayahs each), plus Ibn Kathir — Dar al-Kutub (6,228/6,236; eight missing ayahs disclosed).
- Added checksum-pinned WorkManager downloads, atomic private installation, lazy per-surah offline lookup and live-source fallback for uncovered ayahs. ZIP archives and catalog are published on `quran-content`.
- Exact-head PR CI passed; Build 13 is being prepared with the existing pinned Debug signing certificate. Physical-device acceptance and full offline reciter-library management remain open.

## Unreleased — Settings, Quran downloads and Quran Wird
- Settings opens directly over the current destination without switching to the Adhkar screen.
- New-install global repetition fallback is 1 instead of 33; the legacy hard-coded 33 is migrated once, and any newly saved user value is preserved.
- Quran paper options display actual color samples. Tajweed colors use verified QVL letter layers and the official Dar al-Ma'arifa QTD1 scheme; the reader enables the switch only when both are installed.
- Quran Download Center is grouped by Mushaf, Tafsir, Translation, Tajweed, Word meanings and Recitation, with installed items visible by category.
- Added a dedicated Quran Wird editor with a canonical surah dropdown, clock picker, daily/weekly/monthly/yearly recurrence and configurable weekly/monthly/yearly dates.
- Sequential page Wird projects future ranges continuously (for example 1–10, then 11–20, then 21–30 at 10 pages/day).
- Validation and device acceptance remain pending; no release artifact is claimed.

## Unreleased — Quran focus reader
- The Quran now opens directly into one edge-to-edge focus-reading view; the alternate full-toolbar mode is removed from the reading flow.
- Added a compact hamburger menu at the upper-right for search, bookmarks, surah/page navigation, downloads, recitation, tafsir and reader settings.
- Kept Juz (right) and Surah (left) in a small top strip and the page number in a small persistent footer.
- The ornamental emboss/frame stays hidden at normal scale and appears when the reader pinches to zoom in; pinch zoom also scales the page. Android Back exits the Quran reader rather than switching to another reader mode.

## Unreleased — 2026-12-19
- Daily Plan Adhkar/Quran/prayer-goal and task time fields use native clock pickers only; routine end dates support manual entry plus a calendar picker. Arabic/Persian digits are normalized, and time remains optional.
- Fixed periodic Daily Plan V2 flicker caused by refreshing the projection every minute without an operational-date change.
- Corrected pinned checksums for the published Quranics word-meaning and QuranEnc Al-Muyassar offline packages.
- Made the entire Quran page area white behind the independent ornamental frame.
- Clarified that unsupported Quranpedia GZIP dumps are external source files, not in-app offline installers.

# V2 — Build 12 (offline Quran meanings and Tafsir Muyassar)

- Added a verified Quranics word-meaning package and WorkManager installer. 17,769 low-frequency word occurrences are highlighted from exact Hafs offsets; four segmentation-exception ayahs and two orthographic exceptions are intentionally left uncolored.
- Added the complete QuranEnc Al-Muyassar tafsir package (6,236 ayahs, source version 1.0.1) with pinned SHA-256, private atomic installation, and offline reader lookup.
- QuranEnc reuse conditions are retained: unchanged source commentary/footnotes, QuranEnc.com attribution, version information, and updates when the source publishes a new version.
- Added a reader download action for the selected reciter's current surah MP3 and linked QUL recitation resources.
- Remaining gates: more tafsir editions (Saadi/Ibn Kathir/Tabari), physical-device validation, and editable Figma layer integration. The CI run for these exact changes is pending.

# V2 — Build 12 verification candidate (2026-12-19)

- Adds in-app installation of the pinned, source-attributed Quranics Arabic word-meaning package and automatic rare-word highlighting through the existing verified Quran reader path.
- Adds selected-surah recitation download to Downloads and direct QUL tafsir/recitation resource links.
- Figma remains replaced by documented CC0/Apache-2.0 source assets pending actual visual-layer integration; offline tafsir import and physical-device acceptance remain open.

# V2 — 2026-12-19 (offline difficult-word activation)

- Generated and published `quranics-hafs-word-meanings-v5.zip` to the `quran-content` branch. Package SHA-256: `00b85ff2e15ca2447a6019c96d3e6e7adeff49a0b5ccad2cc34af77bca82b829`.
- Verified 6,232 ayahs / 77,383 word positions against the active Hafs text; generated 17,769 low-frequency Arabic word-meaning highlights with exact offsets. Four segmentation-exception ayahs and two orthographic exception words are deliberately excluded rather than risking incorrect coloring.
- Added a pinned-SHA WorkManager downloader/installer using the existing atomic Quran package repository. The reader automatically uses the installed package's word meanings.
- QUL tafsir resource pages and QUL recitation library remain linked from the Download Center; tafsir offline installation and private audio-library installation remain separate unfinished gates.
- CI/build verification for these latest Android changes is pending.

# V2 — 2026-12-19 (Quran resource links and downloads)

- Added a real Android DownloadManager action to save the selected reciter's current surah MP3 into Downloads.
- Added a direct download action for the Quranics word-segment dataset (external ZIP, CC BY 4.0 glosses; GPL morphology must be kept separate).
- Added in-app links to QUL Tafsir Muyassar Arabic and Tafsir As-Saadi Arabic JSON/SQLite resource pages, plus the QUL recitation library.
- Added a source/license register for Quran content and CC0/Apache design assets.
- Not yet complete: importing the word-segment dataset into the app, activating verified per-word color spans, installing QUL tafsir packages offline, and physical-device acceptance. These are explicit gates, not claimed finished.

- Added Save Image through Android's system document picker (PNG) for single-ayah and multi-ayah share cards.
## Unreleased — Quran multi-ayah sharing
- Added multi-ayah image composition from the reader's selection mode, preserving canonical ayah strings and labeling each verse boundary.
- Added plain-text sharing through Android Sharesheet; image sharing supports the existing six visual templates, including 9:16 Story.
- The image batch currently caps selection at 30 ayahs and does not yet include per-ayah translation/tafsir overlays, custom style editing, reusable presets, or Save-to-device workflow.
- Device rendering and share-target validation plus exact-head CI remain pending.

## Unreleased — 2026-12-19 — Flexible Arabic Quran search [build]
- Added search-only normalization for tashkeel/combining marks, tatweel, punctuation and common Arabic spelling variants (hamza/alif, ya/alif maqsura, and ta marbuta/ha).
- Exact Quran source text remains unchanged in all search results and display/share paths. Added focused regression tests.
- Multi-ayah image/text share, template customization/preset saving and device-save verification remain open; see `docs/QURAN_SEARCH_BOOKMARKS_SPEC.md`.
- Exact-head CI and device validation are required before acceptance.

## Unreleased — 2026-12-19 — Verse timing parser tests [build]
- Added deterministic tests for exact ayah start offsets, the separate basmalah timing row, and rejection of missing timing records.
- Exact-head Android CI and real-device playback verification remain pending.

## Unreleased — 2026-12-19 — Correct timing-read identity mapping [build]
- Corrected reciter selection to use MP3Quran's dedicated `/api/v3/ayat_timing/reads` catalogue. Timing IDs are distinct from reciter/moshaf IDs; the player now stores and requests the correct read ID with `folder_url` and `rewaya` metadata.
- Exact-head Android CI and device playback verification remain pending.

## Unreleased — 2026-12-19 — Quran reciter audio focus fix [build]
- Corrected Android audio-focus listener registration and release for selected-reciter playback.
- Reader playback remains online and foreground-reader scoped; no APK is claimed until exact-head CI and playback checks pass.

## Unreleased — 2026-12-19 — Quran reciter and ayah audio integration [build]
- Added selectable Arabic reciters and recitation editions to the Mushaf reader.
- Ayah selection and word-level listen actions now request the selected timing-read's published ayah start time and seek within its surah audio; selection is persisted. The player uses `/ayat_timing/reads` IDs (not the separate reciter catalogue IDs), and unsupported timing fails explicitly rather than guessing.
- Audio streams online and is released when leaving the reader. Added chapter URL/coverage unit tests.
- Quranpedia meaning-data import and exact Hafs word alignment remain open; automatic highlighting is not yet proven across all words. CI/device playback validation is pending.

## Unreleased — 2026-12-19 — QVP difficult-word pre-highlighting [build]
- Added stable `surah:ayah:word-in-ayah` keys to validated Quran word-meaning records.
- Connected the native Quran.ws page renderer to pre-highlight all difficult-word records on the displayed page, including framed and unframed modes; the existing color and enable/disable preferences are honored.
- This consumes verified records already present in the installed Quran package. Quranpedia meanings acquisition/import and exact Hafs alignment remain open; no claim that a meanings dataset is bundled or installed.
- Added a domain test for the QVP identity key. Exact-head CI and device acceptance are pending.

## Unreleased — 2026-12-19 — V2 Quran meanings and tafsir APK verification [build]
- Trigger exact-head Android verification and update-compatible APK packaging after the in-reader Quranpedia meanings/tafsir integration.

## Unreleased — 2026-12-19 — Live Quranpedia reader panel
- Added an in-app Quranpedia ayah panel for meanings and tafsir, available from both tablet study pane and phone study dialog.
- A tap on a Mushaf word opens its ayah's meanings panel and highlights the selected word. This does not yet auto-classify and pre-highlight all difficult words; that still requires a verified word-ID-to-meaning mapping.
- Tafsir/meanings panel requires internet. Offline dataset installation remains separate and pending.

## Unreleased — 2026-12-19 — Quran source download links
- Added direct official Quranpedia download links for word meanings and four individually named tafsir files in the reader UI, plus the complete official catalogue.
- External downloads are not yet app installation. Word highlighting and offline tafsir remain gated on verified package import/storage/reader integration.

## Unreleased — 2026-12-19 — Quran paper and V2 verification build
- Set Quran.ws Mushaf page paper to opaque pure white (`#FFFFFF`) regardless of app theme.
- Fixed the missing Compose `size` extension import in the V2 Daily Plan preview, found by the previous CI run.
- Enabled explicit `[build]` commits on the active V2 branch to produce the pinned-key, update-compatible Debug APK. Build must pass exact verification and signing checks before artifact publication.

## Unreleased — 2026-12-19 — CI compile fix
- Fixed the missing `androidx.compose.foundation.layout.size` import reported by Android Kotlin compilation in the V2 Daily Plan preview.
- Exact-head CI and APK build are pending.

## Unreleased — 2026-12-19 — Pure-white Quran paper
- Quran.ws Mushaf pages now render on an opaque pure-white (`#FFFFFF`) paper surface regardless of app theme; the surrounding reader UI and ornamental frame remain independent.
- Exact-head CI, APK signing/build and device acceptance are pending.

## Unreleased — 2026-12-19 — Daily Plan visual identity and frame cleanup
- Removed the large enclosing outline from the V2 Daily Plan workspace and refined its heading and section identity with semantic icons.
- Fixed the shared glass surface to omit border drawing entirely when `borderWidth` is zero, eliminating unintended hairline outlines on borderless Prayer cards.
- Exact-head CI and device visual acceptance are pending; no APK or merge.


## Unreleased — 2026-12-18 (V2 Dhikr management center)
- Added one management hub reachable from Settings and the side curtain, with routes to daily adhkar management, the encyclopedia workspace/membership matrix, Hijri occasions, conditional ijtihadi count rules, and group/counter settings.
- Expanded the matrix with parent/subgroup creation and rename, independent membership, group and per-group dhikr drag ordering, and explicit move/copy behavior. Moves retain placement IDs; copies receive independent IDs and snapshot the selected source placement's effective count.
- Added backward-compatible `groupOrder` persistence to schema v1, legacy decode behavior, and review diff/fingerprint coverage.
- Added importer support for optional source timing notes and explicit structured occasion triggers; personal text/timing edits remain device-local. The current V11 JSON asset has no `whenToSay`/`occasionTriggers` fields, so no calendar links are fabricated; the occasions screen shows calendar events until explicit source metadata is supplied.
- Reused V2's existing ijtihadi rule engine and persistent rule store. Existing progress, package ID and signing identity are untouched. Exact-head CI pending; no APK or merge yet.


## 2026-12-19 — V2 UX stability batch
- Added hierarchical group/subgroup selection to the daily-plan adhkar picker, with select-all controls and retained per-adhkar count overrides.
- Replaced typed schedule time fields with clock dialogs in the adhkar and Quran plan editors.
- Hardened Quran surah index navigation against invalid/missing destination data.
- Matrix save now applies the exact staged revision to the active on-device package as an unapproved DRAFT and verifies readback; clarified personal edits vs encyclopedia management.
- PR #139 is open as Draft; exact-head CI is pending. Device acceptance and merge remain open.

- Removed the V1 shortcut from the V2 plan header while preserving V1 code and stored data as a legacy fallback.
- Keyed nested adhkar selector groups by stable source IDs to avoid merging groups that share a display label.
- Latest exact-head CI run #50404593604 pending; no merge or APK yet.

## 2026-12-19 — Daily Plan uses canonical adhkar cards
- Expanded every grouped Daily Plan adhkar membership into an individual card using the same `DhikrCard` renderer used by the morning/evening reader: Arabic text presentation, title, source/virtue details, verification indicator, counter controls, completion state, and progress bar.
- The plan card reuses the app's active accessibility font scale and font family. Catalog-management actions (edit source text, move to trash, favorite, notes, and catalogue reordering) are hidden in the plan context to prevent accidental edits to canonical content; counter increment/decrement/reset remain date-scoped to the Daily Plan ledger.
- Canonical dhikr IDs are de-duplicated across the selected day's groups. The first scheduled group owns the visible card and its placement/count target; underlying saved task memberships are not rewritten by this display projection.
- Added unit coverage for grouped expansion, canonical duplicate suppression, group ownership/order, and preserving non-adhkar tasks.
- Verification pending: exact-head CI, counter/closure instrumentation, and visual acceptance on tablet/phone. This is a display projection only; it does not migrate or delete plan records.

## 2026-12-19 — Management Center count-rule activation
- Added an explicit on/off control and live status explanation to the conditional count-rules screen.
- Connected the control to the app-wide ijtihadi-count mode, recalculating eligible adhkar and Daily Plan targets while preserving manual overrides, saved rules, placement overrides and counter progress.
- Exact-head CI pending; no APK or merge.

## Unreleased — 2026-12-18 — V2 archive detail verification
- Archive detail rendering and decoder tests now cover frozen Adhkar, Quran and Prayer item metadata/progress, including unread Quran page ranges.
- Exact-head CI for the latest PR branch head is pending; no successful CI claim yet.

## Unreleased — 2026-12-18 — Archive verification refinement
- Closed archive now resolves PAGES target totals even when no page has yet been visited, and reports completed ranges against the actual archived page count.
- Corrected the archive decoder test to select the intended Quran item when a snapshot contains multiple Quran entries.
- Exact-head workflow #3451 is pending; no successful CI claim yet.

## Unreleased — 2026-12-18 — V2 closed archive details
- Added read-only per-item details to the V2 closed-day archive, including axis filters, frozen item titles and origins, progress, Quran targets/page progress, and typed Prayer goal metadata/progress.
- Added an archive-decoder instrumented test for Adhkar, Quran and Prayer snapshots.
- Confirmed the existing live Quran action resolves the stored target against the installed offline corpus and opens its resolved page range.
- Exact-head CI and device acceptance are pending.

## Unreleased — 2026-12-18 — V2 progress interaction tests and verification
- Added reusable completion and bounded unit-progress controls across V2 task rows.
- Added Compose UI tests for completion semantics/toggling, bounded increment/decrement and clamping invalid stored progress; aligned test dependencies with the existing Compose BOM.
- The exact app-code head is queued in workflow #3439. No successful CI or device acceptance is claimed yet.
- V2 closed-day archive remains read-only and immutable; expanded per-axis/item archive details remain a follow-up.

## Unreleased — 2026-12-18 — V2 axis detail and progress controls
- V2 Quran View now displays the stored Surah/Juz/Hizb/page target, resolving Surah names from the installed Quran index when available.
- V2 Prayer goal View now displays goal type, associated prayer, optional Quran passage and notes in addition to progress.
- Added an empty state for a selected axis with no visible items.
- Extracted reusable task-completion and bounded unit-progress controls and added Compose UI interaction tests for toggling and increment/decrement boundaries.
- Exact-head CI and device acceptance are pending; no APK or release artifact.

## Unreleased — 2026-12-18 — V2 compile repair
- Fixed the Quran View reorder callbacks to snapshot the nullable cross-module source rule ID before use.
- Removed a cross-file call to a private editorial-status formatter; the canonical enum status is now shown directly.
- Exact-head CI for repair commit `a690c447bf16abe274fd803ea114f2081e8934b8` is pending; no successful build/test claim yet.

## 2026-12-18 — V2 Adhkar View binding
- Replaced opaque dhikr-ID-only labels in V2 View with canonical V11 title/body and placement metadata when the installed source package contains the referenced record.
- Added expand/collapse details for the full text, source count wording, and editorial status. Missing canonical records fail visibly without inventing text.
- Exact-head CI and device interaction validation are pending.

## Unreleased — 2026-12-18 — V2 category routine routing and visual alignment

- Added separate Routine / Non-routine entry actions to the Adhkar, Quran and Prayer Create cards.
- The selected mode is passed into the corresponding editor and preselected on open; the editor retains its mode switch for intentional changes.
- Kept category-specific data contracts intact: V11 placements and count overrides for Adhkar, typed Quran targets, and typed Prayer goals.
- Reworked all three category cards to the same stacked layout with equal-width actions, stronger Arabic label sizing and consistent spacing/surfaces.
- This closes the category-to-mode wiring slice, not the complete visual acceptance gate. Eight responsive/theme screenshots and Huawei/phone device checks remain pending.
- Exact-head CI has not yet been confirmed. No APK, merge, V1/main change, migration or production V2 activation.

## Unreleased — 2026-12-18 — V2 visual implementation slice 2

- Replaced staging copy in the V2 workspace with user-facing Daily Plan language.
- Reorganized Create into separate Adhkar, Quran and Prayer action cards.
- Added axis filtering to View.
- Connected Achievement's daily, weekly, monthly and yearly selectors to the existing V2 aggregation repository; period range and closed-day context are now displayed.
- Exact-head CI/device acceptance remain pending; no APK or release action.

---

## Unreleased — 2026-12-18 — V2 visual implementation slice 1

- Applied a centered responsive V2 content shell (maximum 1080dp) with adaptive outer spacing.
- Restyled the main V2 workspace container as a restrained elevated card with a theme-aware accent border.
- This is the first shell-only visual slice. Axis cards, full workspace design, responsive/theme screenshot review, exact-head CI and device acceptance remain pending.

---

## Unreleased — 2026-12-18 — Approved Azkar V2 visual direction

- User approved the generated V2 visual concept and authorized its adoption as the application design reference.
- Added `docs/daily-plan/V2_VISUAL_DESIGN_APPROVAL.md` with the visual language, V2 information architecture, responsive acceptance matrix and implementation gates.
- This is a design-governance checkpoint only: Android visual implementation, editable Figma screens, exact-head CI and device acceptance are not claimed complete.
- V1, production routing, data, package ID, signing identity, VERSION and BUILD_NUMBER remain unchanged; no APK, merge or cutover.

---

## Unreleased — 2026-12-18 — Quran V2 rule management

- Connected edit, delete and reorder actions for existing Quran items in the V2 View workspace.
- Edits preserve stable item identity and the separate reading-progress ledger; changing the Quran target is blocked once page progress exists.
- Deletion removes only the selected item, preserves siblings, and removes an empty parent rule automatically.
- Reordering supports items inside multi-item rules and single-item rules among Quran peers.
- All mutations remain closure-guarded; immutable closed-day archives and V1 storage are untouched.
- Added Android persistence tests. Exact-head CI and device acceptance remain pending; no APK or merge.

---

## Unreleased — 2026-12-18 — V2 scheduled authoring and reminder integration

- Added optional HH:mm authoring to Adhkar and Quran V2 editors using existing `PlanItem.scheduledAt`; mirrored Prayer goal execution time into the same field.
- Added Adhkar period selection independent of V11 source collection: Morning / Evening / Throughout day / Flexible.
- V2 View displays scheduled time and the free-period label; authoring repositories validate time values.
- Integrated V2 open projections and V2 progress/closure ledgers with the existing local alarm scheduler/receiver. Stale, rescheduled, completed, removed or closed-date V2 reminders are suppressed; deferred notifications preserve V2 identity.
- Added Android persistence, invalid-time and reminder-progress test coverage. Exact-head CI pending; device verification remains open. V1 reminder behavior unchanged. No APK or merge.

---


## Unreleased — 2026-12-18 — V2 scheduled time and Adhkar period authoring

- Added optional HH:mm scheduled time to Adhkar and Quran V2 authoring, reusing the existing `PlanItem.scheduledAt` field.
- Mirrored Prayer goal `executionTime` into the same item-level schedule field so V2 View has one display path.
- Added independent Adhkar plan-period selection (Morning / Evening / Throughout day / Flexible), separate from the V11 source collection and placement.
- V2 View now shows scheduled times. Added repository validation and Android round-trip/invalid-time tests.
- V2 alarm delivery remains open: the existing alarm scheduler/receiver still validates against V1 storage and must not be claimed as V2-integrated. Exact-head CI pending; no APK or merge.

---


## Unreleased — 2026-12-17 — V2 routine end-date authoring

- Added optional end-date fields to Adhkar and Quran routine editors, with validation against the selected start date.
- Routed the date through the existing V2 authoring repositories and persisted rule model; extended repository instrumentation coverage for readback.
- Exact-head CI #3377 passed on `0c5728a72d36738ef7a71a67c44e11439889ed9a`: signing-key verification, Kotlin, unit tests, Android test compilation, lint and Quran source package succeeded. APK job skipped; no APK, merge or device acceptance is claimed.
- Intraday time windows remain a schema-level follow-up, not a UI-only option.

---

## Unreleased — 2026-12-17 — V2 operational-day refresh

- The standalone V2 route rechecks the configured operational date every minute and advances only when the user was viewing the prior current day; manually selected dates remain selected.
- Verification pending.

---

## Unreleased — 2026-12-17 — Daily Plan V2 route separation

- Added a standalone V2 Daily Plan screen with independent operational-date selection and V2 projection refresh.
- Home and notification Daily Plan entries now open V2; the V1 screen no longer contains the embedded V2 preview.
- Kept V1 available as an explicit fallback. Returning from a Quran task opened by V2 now restores the V2 workspace.
- Exact-head CI is pending; no APK or production cutover is included.

---

## Unreleased — 2026-12-17 — Confirmed V2 day closure action
- Added an explicit confirmation step before a selected open V2 day is frozen into the immutable archive.
- The action is enabled only after the date's approved prayer defaults have finished initializing; on success the dashboard reloads into the read-only closed-day presentation.
- Closing continues to use the shared lock-spanning V2 coordinator. V1 closure history and production routing remain unchanged.
- Exact-head CI for the preview action and test-import repair is pending; no APK or merge.

---

## Unreleased — 2026-12-17 — Prayer rule-version compile repair
- Fixed cross-module nullable date smart-cast errors in routine rule revision validation. CI #3275 exposed the errors; a fresh exact-head verification is pending.

---

## Unreleased — 2026-12-17 — V2 custom prayer goals
- Added typed prayer-goal metadata for Nafl, Qiyam, Witr and custom goals, including rakaat target, optional associated prayer, optional Quran passage, execution time and notes.
- Added backward-compatible rule-store serialization and Android round-trip coverage.
- Added one-time and recurring authoring controls to the gated V2 preview. Exact-head CI, corpus-specific ayah verification and device acceptance remain pending; no APK or merge.

---

## Unreleased — 2026-12-17 — V2 prayer routine settings preview
- Added an Arabic RTL prayer routine settings dialog with independent visibility and enablement controls for worship categories and associated prayers.
- Connected the gated V2 preview to seed approved defaults, persist preferences, apply dated enablement revisions, and hide presentation-only items without deleting their rules.
- Closed-day protection and V1 isolation remain in force. Exact-head CI and device visual acceptance are pending; no APK or merge.

---

## Unreleased — 2026-12-17 — Shared V2 rule authoring foundation
- Added a shared repository for one-time and recurring Adhkar, Quran and Prayer rule creation.
- Enforced valid axis/placement combinations, unique rule IDs and zeroed rule progress.
- All writes remain behind the V2 date-closure guard and shared mutation lock; V1 remains untouched.
- Added Android tests for persistence, recurrence, invalid placements, duplicate IDs and closed-date write rejection. Exact-head CI pending.

---

## Unreleased — 2026-12-17 — V2 Quran Surah picker
- Added a 114-Surah Arabic dropdown sourced directly from the installed checksum-verified Quran package metadata.
- Package metadata is loaded off the UI thread; the editor stores stable numeric Surah references so reader resolution is consistent with the same installed corpus.
- Numeric fallback remains available when the package is absent; opening the Quran target continues to require a verified installed corpus.
- Exact-head CI and device UI acceptance are pending. No APK or merge.

---

## Unreleased — 2026-12-16 — V2 Quran target resolution and page ranges
- Fixed V2 Quran reader launch to resolve from the stable numeric target reference, not the user-authored display title.
- Added validated page start/end entry (1–604); invalid or reversed ranges cannot be saved.
- Kept the installed Quran corpus as the authority for the final resolved page range and retained the separate V2 projection progress session.
- Parent CI passed on the preceding commit; exact-head CI for this repair is running. No APK, merge or V2 production cutover.

---

## Unreleased — 2026-12-16 — Quran routine and non-routine UI connection
- Extended the V2 Quran authoring dialog with Routine / Non-routine modes.
- Routine schedules now expose Daily, Weekly selected weekdays, Monthly multiple selected days, and Yearly recurrence anchored to the selected plan date.
- Connected routine saves to the closure-guarded V2 Quran repository; one-time saves continue through the same V2-only persistence boundary.
- Weekly selections repeat every matching weekday; unavailable monthly dates are skipped by the domain recurrence engine.
- This remains a first UI slice: named canonical Surah/Juz/Hizb selection, page start/end ranges, installed-corpus resolution, rule edit/delete/reorder, and exact-head CI remain open.
- No APK, merge, V1 production cutover, or device acceptance is claimed.

---

## Unreleased — 2026-12-16 — Quran routine authoring foundation
- Added a Quran-specific domain operation to create a recurring Quran routine with a native target, stable identity, active date range, and zeroed rule-level progress.
- Added repository persistence for new Quran routines through the shared open-date closure guard; V1 stores remain untouched.
- Added domain tests for weekly Friday recurrence and invalid one-time/range input, plus Android persistence coverage.
- The existing Quran editor UI is still one-time-only; canonical Surah/Juz selection, page ranges, recurring/non-routine UI, and corpus validation remain open.
- Exact-head CI has not yet verified this batch; no APK or production cutover is claimed.

---

## Unreleased — 2026-12-16 — Multi-day monthly recurrence
- Added a MonthlyDays recurrence rule supporting multiple selected calendar days per month; unavailable dates (for example, day 31 in February) are skipped rather than shifted.
- Persisted the new recurrence kind and added domain/store test coverage.
- Exact-head CI and UI integration remain pending.

---

## Unreleased — 2026-12-16 — Daily Plan V2 recurrence engine foundation
- Added Daily and Yearly recurrence variants alongside existing Weekly and Monthly rules.
- Routine rules now carry a recurrence; legacy schema-1 routine records without a recurrence field safely retain their prior every-day behavior.
- Persisted routine recurrence and added tests for selected weekdays repeating every week across month/year boundaries, yearly leap-day skipping, daily projection, and legacy store compatibility.
- Android store round-trip coverage now includes weekly routine and yearly scheduled rules.
- Exact-head CI is pending for this implementation batch; no UI, APK, device acceptance, V2 activation or merge is claimed.

---

## Unreleased — 2026-12-16 — Approved Daily Plan V2 product structure
- Documented the three primary workspaces: Create, View, Achievement.
- Create contains Adhkar, Quran and Prayer; each axis contains Routine and Non-routine modes.
- Specified continuous recurrence: selecting Monday means every Monday, with support planned for Daily, selected weekdays, Monthly and Yearly schedules.
- Documented axis-specific authoring, date-scoped progress, immutable closures, V2-only persistence and per-date V1 fallback.
- Added the closed implementation roadmap and acceptance gates in `docs/daily-plan/V2_DAILY_PLAN_PRODUCT_SPEC.md`.
- Documentation/specification only in this commit; recurrence engine, unified UI, exact-head CI, APK, device acceptance and production cutover are not claimed complete.

---

## Unreleased — 2026-12-16 — V2 Quran editor Compose slice
- Added a dedicated Arabic Compose dialog for creating a Quran target by Surah, Juz, Hizb or page, with numeric range validation.
- Connected save directly to the V2 rule repository and closure guard; a one-time scheduled Quran rule is persisted and the dashboard source is refreshed.
- Existing V2 items are not yet editable/deletable/reorderable from the UI; recurring scheduling and Android persistence tests remain pending.
- Target numbers are basic input validation only; reader launch must still resolve them against the installed verified Quran corpus.
- No APK, merge or production cutover; exact-head CI for the latest UI commits is pending.

---

## Unreleased — 2026-12-16 — V2 Quran rule persistence boundary
- Added DailyPlanQuranRuleRepository for V2 Quran rule creation and item add/update/remove/reorder operations.
- Every write is guarded by the selected date's immutable closure check and serialized with the shared mutation lock; V1 stores are untouched.
- Domain operations and tests are present. The Compose editor UI and Android persistence/closed-date regression tests remain pending.
- Exact-head CI for these commits is not yet visible. Prior run #3206 passed Kotlin/tests/Lint/Quran validation/stable Debug signing; APK skipped.
- No APK, merge or V2 production cutover.

---

## Unreleased — 2026-12-16 — V2 Quran rule editing core
- Added immutable V2 domain operations for one-time Quran rules and add/update/remove/reorder of Quran items in routine and scheduled rules.
- Enforced Quran axis/placement, native target metadata, stable item identity, exact reorder permutations and reset-to-zero progress in rule definitions.
- Added unit tests for creation, native target retention, CRUD/reorder and invalid edits.
- This is the domain editing layer only; V2 editor UI, rule-store persistence integration and closed-date mutation guard remain pending.
- Exact-head CI for the new commits has not appeared yet. The previous #3206 run passed Kotlin/unit tests, Android test compilation, Lint, Quran source validation and stable Debug signing; APK job skipped.
- No APK, V2 cutover, merge or main-branch change.

---

## Unreleased — 2026-12-16 — V2 Quran target editor audit
- Confirmed the native `QuranPlanTarget` contract and rule-store round-trip/migration test are present.
- Confirmed V2 reader launch prefers native target metadata and retains the legacy fallback.
- Identified that the visible add-task dialog remains V1-backed: Quran selections are currently represented as `DailyPlanTask`, not persisted as V2-native rules. A dedicated V2 editor remains required.
- CI #3206 is still running at this checkpoint; only the stable Debug signing check and Quran source-package validation have completed successfully. No Kotlin/tests/Lint pass is claimed yet.
- No APK, V2 production cutover, PR merge or main-branch change.

## Unreleased — 2026-12-16 — V2 Quran reader session identity boundary
- Added immutable `QuranPlanSessionContext` to carry the operational date, actual projected-item ID, source item ID and validated Quran page range into a future reader session.
- Added unit tests for projection-scoped identity, repeated source placements, Quran-axis enforcement, blank identity and page-range validation.
- This is a domain contract only. The current production Quran reader still uses the V1 task-keyed callback; no V2 callback or live write routing was connected.
- Exact-head CI pending. No APK, device acceptance, migration, merge or V2 production cutover.

-

## Unreleased — 2026-12-16 — V2 projected Quran progress schema-3 verification
- Added projection-scoped Quran page progress while retaining the legacy V1 task-keyed ledger and schema-1/schema-2 readers.
- Preserved staged migration fingerprint compatibility and schema-2 retry identity without rewriting staged bytes.
- Exact-head CI [#49843900790](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49843900790) passed on `2100c6f1103d348e21782eac6f85cf8ae0ce9a12`: Kotlin/unit tests, Android test compilation, Lint, Quran source validation and stable Debug certificate verification succeeded. APK job skipped.
- Android instrumentation was compiled but not executed on a device/emulator. Quran reader remains V1-wired; V2 projection identity is not yet passed into reader launch. No live V2 write routing, migration, APK or merge.

## Unreleased — 2026-12-16 — V2 date-scoped progress mutation foundation
- Added exact task-completion and Dhikr-member completion/undo APIs to the V2 date-progress store.
- Mutations are idempotent, serialized with day closure, reject closed dates, and preserve Quran progress in the shared snapshot.
- Added Android instrumentation coverage for exact writes, undo, date isolation and ledger preservation. Exact-head CI has not yet been observed; no test pass is claimed.
- No dashboard cutover or APK in this batch.

---

## Unreleased — 2026-12-16 — User-approved V2 direction
- Set Daily Plan V2 cutover as the active implementation priority, with lossless per-date migration and V1 fallback until each date is verified.
- Deferred tafsir acquisition, offline package integration and reader merge; existing isolated domain groundwork is parked and is not a release dependency.
- This is a scope/roadmap decision only. No live user data migration, production read/write switch, APK, merge or `main` change has occurred.

---

## Unreleased — 2026-12-16 — Quran rosette compile repair
- Fixed the Compose DrawScope.rotate extension import/call in QuranOrnamentalFrame.kt after exact-head CI #3112 exposed an unresolved reference at line 103.
- Fix commit: a74e6654c786fdf8e383be86332503c0ac37cf42. Exact-head verification is pending; no APK or feature acceptance is claimed.

## Unreleased — 2026-12-15 — User acceptance repair
- Fixed Daily Plan task-state invalidation: reload token now participates in the task state key so storage reloads refresh the visible task list. Exact-head CI pending.
- Audited Quran download center: tafsir, translation and tajweed categories were labels only; no corresponding download/install worker existed. No false feature-completion claim.
- Rejected current ornamental frame as not matching approved design; replacement remains pending.

## Unreleased — 2026-12-15
- Replace the synthetic grouped Dhikr closure target with per-canonical-member PlanItems and each member's actual repetition target. Updated unequal-target scoring coverage; verification pending.

## Unreleased — 2026-12-15
- Remove duplicate Android instrumentation-test imports blocking compilation of the live achievement repository tests. Verification pending.

## Unreleased — 2026-12-15
- Correct the visibility of the live achievement repository bridge to internal, matching its internal task/progress input types. Verification pending; no UI activation or APK.

## 2026-12-14 — Daily Plan migration coordinator and Quran duplicate guard VERIFIED

- Exact-head CI [#49374103802](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49374103802) passed on `522ca16e525ed1a237f4c8dbec8e3738cde69ed7`.
- Staged coordinator reads V1 by date, stages task overrides + task/Quran progress into isolated keys, verifies readback fingerprints and journals VERIFIED state; it does not commit or switch live reads.
- Duplicate Quran visited pages are rejected by dry-run and payload decoding; regression test added.
- Debug APK job skipped. No APK/Release, V1 mutation, V2 activation, device acceptance or merge. PR #124 Draft/open; main unchanged.
- Next: read-only projection bridge and recurrence/progress parity tests before any UI integration.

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

## 2026-12-14 — Dhikr/task identity parity verified

- Exact-head CI run [#49235172625](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49235172625) passed on `82c94c1be814ca8d9b9dcab6c5c0cf377be8e81b` at 07:43:46 UTC.
- Verified frozen task IDs/canonical Dhikr IDs and membership against archived V1 plan; duplicate identities and out-of-group frozen counters fail closed.
- Quran, prayer and closure parity checks remain in the read-only dry run. New instrumentation regression verifies rejection without source mutation.
- Debug APK job skipped; no APK or Release artifact. PR #124 remains Draft/open/unmerged; main unchanged.
- Next: deterministic migration journal + re-fingerprint + idempotent staging/readback + interruption recovery/rollback. V1 remains authoritative.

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

- Moved settings-triggered daily-plan completion reconciliation, JSON persistence and alarm rescheduling off the UI thread.
- Serialized reconciliation jobs so rapid setting changes cannot race with stale completion snapshots.
- Added error containment for closed-day/corrupt-plan failures; original plan data remains protected by the existing store guards.
- Reduced global target update to one map publication and one Dhikr-ID lookup per batch.
- Added JVM grouped/individual completion regression coverage and extended the closed-day Android store test.
- Exact-head CI pending at source commit `194bab4dfb150914723bc8390e0c3a5d9da5edc8`; no APK/device acceptance or confirmed root-cause resolution yet.

---

## 2026-12-11 — Hijri occasion domain compile repair

- Reconnected the structured occasion-trigger field to the migrated placement model, JSON codec, strict validator and V1 schema as an optional additive field.
- Restored the pure `IslamicCalendarEngine.dayFor` API required by the occurrence resolver, preserving Gregorian date/weekday and applying the configured Hijri offset only to Hijri fields.
- Added regression tests for valid/invalid weekday triggers and adjusted single-day resolution. Exact-head CI pending; no APK produced.

---

## 2026-12-11 — PR #122 compile failure localized

- Retrieved the failed GitHub Actions job log for run `48786019437`.
- Both Debug and Release Kotlin compilation fail at `MainActivity.kt:4557:5`: `ModalBottomSheet` inside `AppearanceSheet` uses an experimental Material3 API without the required opt-in.
- Recorded the exact failure location in the candidate review. The clean rebuild branch remains documentation-only; no source fix was applied to the candidate or rebuild branch.

---

## 2026-12-11 — Exact-head CI triage

- Verified PR #122 run `48786019437` failed in the combined tests / Android test compilation / Kotlin compilation / lint step; Debug APK job skipped. Root cause not yet established.
- Verified PR #123 run `48810070199` passed verification; Debug APK job skipped.
- Updated candidate review, repository inventory, roadmap, tracker, project state and memory index. PR #122 is not a safe whole-branch migration source; PR #123 remains a domain-only candidate requiring rework for integration.
- No CI was run on the clean-rebuild branch; no APK was built.

---

## 2026-12-11 — V2 schema draft and synthetic fixture

- Added a machine-readable draft Content Package V2 JSON Schema with independent group definitions and placement group references.
- Added a synthetic fixture covering section, subgroup, empty group, and placement identity.
- Confirmed both files parse as JSON after GitHub readback. This is not JSON Schema semantic validation or an app test.
- Normalized task tracker and clarified that full V1 golden fixtures, schema validation, and implementation remain pending.

---

## 2026-12-11 — Importer source-fidelity review

- Reviewed PR #122 diffs for the JSON encyclopedia and XLSX importers.
- Retain source timing/occasion metadata and explicit ijtihadi values; do not invent missing personal counts.
- Identified generic `ذكر` fallback titles as a usability/data-label regression compared with the existing differentiated fallback. Both importer candidates are REWORK pending correction and fixture validation.
- PR #122 combined exact-head CI and PR #123 exact-head CI remain unverified/pending. No source migration or build was performed.

---

## 2026-12-11 — Group taxonomy Pass B and V2 contract design

- Completed the integration review of PR #122 groupOrder/placement operations, PR #123 group definitions, and the baseline user-group repository.
- Approved target ownership: source taxonomy is part of versioned source content; user-defined groups remain separate user-owned data.
- Classified PR #123 model and PR #122 opaque groupOrder as REWORK; placement operations remain DEFER/REWORK pending destination validation.
- Added ADR-RB-002 and a V2 content package contract/migration design. No source code or user data was changed.
- V2 JSON Schema, golden fixtures, user-group migration, implementation, and tests remain pending. No build or CI is claimed.

---

## 2026-12-11 — Initial repository inventory and architecture review

- Captured the complete recursive baseline tree: 463 entries / 343 files; inventoried 108 branches and 96 pull requests returned by GitHub.
- Recorded baseline Gradle structure (one `:androidApp` module), toolchain and protected application identity.
- Mapped `MainActivity.kt` (8,377 lines) into responsibility regions before any decomposition.
- Compared selected PR #122 and #123 candidates against main. All remain DEFER pending Pass B and executable verification; no source migration was made.
- PR #122 remains a 64-file Draft integration source only; PR #123's group model is not yet integrated into serialization/persistence/import/export.
- No build, CI, APK, device test, merge, archive deletion, or release is claimed.

---

## 2026-12-11 — Clean rebuild governance initialized

- Established the isolated branch `rebuild/clean-application-2026-12-11` from source baseline `main@189c471dcf6932bc8c57a896dddc6657093b8651`.
- Added a phased clean-rebuild roadmap, explicit two-pass review policy, file migration ledger, rebuild protocol, and task tracker.
- Original `main` remains unchanged and serves as the read-only source baseline.
- No application source was migrated or modified; no build, APK, CI, device test, archive deletion, or release is claimed.

---

## 2026-12-10 — تثبيت V11 كمصدر موسوعة الأذكار المرجعي

- تم توثيق V11 كمصدر JSON المرجعي الوحيد لموسوعة الأذكار، ببصمة Git blob `2d83b10d6f82bab92ed3ace96bf4e5f6e5d9a3ce`.
- PR #55 مدمج في `main` عبر `b78834b51d60119af6f93d7488744f086f8abed9`؛ CI النهائي #48278133672 نجح.
- baseline الاستيراد: 288 سجل ذكر / 347 موضع عرض / 25 قسمًا / صفر غير مصنف.
- الاعتماد تقني فقط؛ المراجعة العلمية المستقلة والاختبار الفعلي للاستيراد على الأجهزة ما زالا بوابتين مفتوحتين. لا APK ناتج عن CI هذا.

---

## 2026-12-10 — Quran reader and signed catalog integration merged

- Merged PR #83 as `0005c08684d4f77bac24add76a95a39022ef26a3`: reader routing for installed Quran.ws Madinah pages, signed catalog publisher entry, and Download Center default URL.
- Exact-head CI #2306 passed all verification jobs, including Kotlin/tests/lint, catalog signer tests, pinned 604-page Quran.ws archive validation and Tanzil package validation.
- APK job was skipped. No APK, live catalog publication, or physical-device acceptance is claimed. Catalog URL remains 404 until manual signed publication.

---

## 2026-12-09 — Daily Plan unified Dhikr session navigation

- Added date-scoped navigation from any Dhikr task into one normal Dhikr list containing all selected Dhikr tasks for that date.
- Canonical V11 ID filtering, de-duplication, unknown-ID rejection and source ordering are covered by new JVM tests.
- Preserved exact plan date on return. CI pending; no APK/device acceptance claimed. Issue #24 remains open for remaining session visibility/undo, reminders, reporting and acceptance work.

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

## 2026-12-09 — Daily Plan and Hijri calendar clean-main integration

- Created `integration/daily-plan-mainline-2026-12-09` directly from main `0f7b233469531e9efc3b3b563917e5e1680bb72d` and transplanted 14 Daily Plan/calendar source and test files plus the feature specification from PR #43, without importing the old branch ancestry.
- Preserved the current-main `MainActivity.kt` integration and QuranWirdTargetResolver path; retained current Quran.ws/QVP, V11, prayer, bubble/curtain, workflow and signing updates.
- Included the full-page scrolling and visible Hijri-calendar control source changes.
- Exact-head Actions run [#2243](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48373303823) passed on `aea40c66567e4472539b5237e69f3184ebdde34c`: 362 JVM tests (0 failures/ignored), Kotlin compilation, Android test-source compilation, lint (0 errors; 36 warnings), Quran.ws QVP/Tanzil validation and stable Debug signing verification.
- CI reports were inspected from artifact `azkar-quality-reports`; instrumentation sources were compiled but not executed. APK build job was skipped; no APK/device acceptance/merge is claimed. PR #73 remains Draft.

## 2026-12-09 — Quranic ayah card formatting (PR #61)

- Removed the extra curly-brace wrapper from Quranic text rendered in adhkar cards.
- Stripped source-markup braces after basmala separation so Al-Falaq and An-Nas render without visible wrapper braces.
- Preserved source JSON, ayah wording, embedded verse numbers, basmala, and surah/ayah references.
- Added JVM regression tests. Exact-head CI and physical-device QA remain pending; no APK or merge.

## 2026-12-08 — Coordinator audit and scope split

- Reconciled merged PRs, open workstreams and current main at `8d315638a4c4488fa488c6fb76a5c6dc787dc692`.
- Confirmed Prayer integration (#28/#30) and Daily Plan/Dhikr baseline (#26) are merged; their acceptance issues remain open.
- Confirmed Mushaf PR #29 is closed without merge; PR #32 is open and CI #1856 succeeded, but no catalog publication or device acceptance is claimed.
- Bubble/curtain implementation is assigned to the user's separate conversation; this workstream excludes those files.
- Documentation/status audit only. No application code, APK, release, catalog publication or physical-device test was performed.
## 2026-12-08 — Prayer + Mushaf integration merged

- Merged PR #30 to main (commit 245a46be2cf02c3f65757f02bd633170554bc382), consolidating the prayer implementation, Daily Plan prayer subtasks, saved prayer locations, and Mushaf Download Center foundation.
- CI #1853 passed tests, Kotlin compilation, Android test-source compilation, lint, and Tanzil package validation.
- No APK was built; version 0.3.0-dev and build 10 remain unchanged.
- Download Center source/license/manifest integrity was tightened; optional content remains gated pending publishing, Content Sync credentials, and per-edition license verification.

## 2026-12-08 — Download Center provenance and legal compliance

- Restricted standalone Quran text downloads to the verified Tanzil CC BY 3.0 / Hafs an Asim source and added source/license links in package cards.
- Added package-manifest provenance checks against signed catalog source, license, version, and riwaya metadata.
- Documented KFGQPC software-use permission and the remaining 604-page rendering/QA work.
- Documented Quran Foundation Content Sync and QuranEnc translation requirements; unlicensed content remains gated.

## 2026-12-08 — Prayer + Mushaf integration (verification pending)

- Added individually selectable prayer tasks to the Daily Plan and linked completion to the selected date's prayer-accountability records.
- Added local saved prayer locations with selection and deletion; existing global search, current-location action, and timezone validation remain.
- Implemented the signed-catalog Download Center UI and download lifecycle for the primary Quran text package, including progress, cancellation/resume, storage checks, signed size/hash validation, and package-ID matching.
- Added manual-only release-signed APK workflow using the existing application signing secrets; PR verification is configured to run without producing an APK.
- No combined CI run, APK build, physical-device test, or main-branch merge has yet been performed for this integration checkpoint.

## Prayer experience — Daily Plan integration checkpoint (2026-12-08)

- Branch: `feature/prayer-experience-implementation`; isolated from `main`. No PR opened or merge performed.
- Confirmed the canonical prayer-dhikr session navigation is already connected: prayer bundles resolve to V11 canonical IDs, open the matching Dhikr session, and return to the Prayer Dashboard.
- Added a Prayer & Sunnah summary to the date-selected Daily Plan. It reads the existing local prayer-accountability repository for that exact date and displays all five fard outcomes, rawatib progress, Qiyam rak'ahs, and Shaf/Witr rak'ahs.
- Added a direct action from the Daily Plan summary into the Prayer Dashboard's accountability panel, with a dedicated return path back to the same Daily Plan. Ordinary Prayer Dashboard entry points clear that return flag to avoid stale navigation.
- The summary keeps prayer accountability separate from Dhikr/Quran task completion. `NOT_RECORDED` is displayed as not recorded, never as missed. Read failures are shown rather than silently replaced by an empty status.
- Scope still open: prayer times are not yet generated as individually scheduled Daily Plan tasks; this increment provides the linked prayer-accountability summary and navigation. Iqama remains a personal reminder, not a mosque timetable.
- Validation: source edits and GitHub commits are confirmed. No Gradle tests, lint, build, APK, PR, merge, or physical-device test has been run for this checkpoint. Product version remains 0.3.0-dev / build 10; Debug only.

## Daily Plan & Dhikr — merged and CI-validated (2026-12-07)

- PR [#26](https://github.com/Mohammedazizhedia/Azkar/pull/26) was squash-merged into `main` as commit `c5465fa8d71bb7d28f30c59fe90cfbd49384027b`.
- CI run [#1776](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47894715943) passed on the PR merge ref `e819d272644d3e13e84b39d35b64f60928f5a5e0`.
- JVM unit tests: **226 passed, 0 failures, 0 ignored**. Android instrumentation Kotlin sources compiled successfully; instrumentation execution and physical device acceptance were not performed.
- Debug lint: **0 errors, 34 warnings**. Debug APK assembly, signature verification, package ID and version metadata checks passed.
- Delivered artifact: `Azkar_v0.3.0-dev_build10_debug.apk`; package ID `ai.bfb.azkar.debug`; Android versionName `0.3.0-dev-debug`; versionCode `10`.
- APK SHA-256: `e9448689fbfa8face8b0ba28e77692b3751a951f01870c39c25c60e97ef9342a`.
- Version remains **0.3.0-dev / Build 10**; Debug only. No Release APK was built.
- Issue [#25](https://github.com/Mohammedazizhedia/Azkar/issues/25) remains open only for physical phone/tablet acceptance: RTL layout, group switching/restoration, multi-step Undo, date-specific Today/Tomorrow behavior, notifications and permission/exact-alarm behavior.

## 2026-12-07 — Daily Plan & Dhikr follow-up (verification pending)

- Corrected the root background/inset modifier order so theme backgrounds extend behind Android system bars while app content respects safe insets.
- Added unique IDs to completion undo events so a stale snackbar cannot reverse a later completion of the same Dhikr.
- Replaced paired up/down controls with labeled reorder menus in Dhikr and custom-group surfaces.
- Retained each planned Dhikr's source benefit and reference in the date-bound task record and display the benefit in the plan.
- Added a two-priority-Dhikr limit per plan and optional missed-priority reminder 30 minutes after the scheduled time.
- Added settings switches for Daily Plan reminders and missed-priority reminders. Missed notification text labels benefit/reference as source-provided wording and avoids claims of definite spiritual loss.
- Notification tap now opens the corresponding Today/Tomorrow plan.
- Latest code checkpoint `a83ceacb...` still requires a fresh CI run; the previous successful run #1740 targeted earlier SHA `cbca52bc...`. No APK is claimed for the latest checkpoint.

## 2026-12-07 — Daily Plan & Dhikr workstream (in progress)

- Opened focused tracker [Issue #25](https://github.com/Mohammedazizhedia/Azkar/issues/25); implementation is isolated to Daily Plan and Dhikr behavior.
- Added bounded in-session completion undo state and a visible multi-step Undo action; existing snackbar Undo uses the same reversal path.
- Restore temporarily hidden completed adhkar when reopening or switching Dhikr lists, without resetting counter history.
- Carry the selected plan date through Dhikr deep links so completion updates the date the user opened, including Tomorrow.
- Clarify that a saved Tomorrow plan becomes today's plan after local midnight.
- Consolidate secondary Dhikr toolbar actions into a labeled menu.
- These source changes are not yet CI-validated, built, merged, or tested on a physical device. No APK is claimed.

## 2026-12-07 — V11 becomes the sole adhkar source
- Corrected the startup pipeline to import only `azkar-encyclopedia-v11.source.json` (291 declared unique master records); no old adhkar JSON or seed package is merged.
- Removed the legacy 235-placement package, older/duplicate source copies, the previous seed batch, and the obsolete content-merger implementation.
- Added a one-time local content-store migration to replace previous package revisions with the V11 DRAFT. Counter progress, favorites, notes, and personalization remain in separate stores; later revisions for the same source batch are preserved.
- Added instrumentation-test source for the one-time replacement and idempotent subsequent launches.
- PR #21 remains draft/open on `feature/mushaf-json-merge-2026-12-07`. No CI pass or APK is claimed; version/build remain 0.3.0-dev / 10.

## 2026-12-07 — V10 workbook located; device import remains pending

- Located the exact latest workbook in Dropbox: `موسوعة_الأذكار_الشاملة_V10_محدث.xlsx` (129,039 bytes; modified 2026-12-07 06:30:42 UTC).
- Workbook index reports 26 sections, 322 placements, and 264 unique materials; source labels: 294 موثوق, 4 غير موثق, 24 اجتهاد. These remain source labels, not independent verification.
- Existing V10-aware importer is on source checkpoint `ea25f9134fd90ccb32a86d1410d70661b5456404`. Actual Android SAF import and DRAFT staging have not yet been completed. No APK/build validation is implied by this documentation entry.

## 2026-12-07 — Dynamic XLSX intake, ijtihadi count mode, and verification markers

- Added a multi-sheet XLSX importer for Arabic workbooks with a title row, Arabic header aliases, default/ijtihadi count columns, editorial status, source notes, and subgroup headings.
- When a consolidated membership matrix exists, it is the placement authority: canonical dhikr records are deduplicated by exact text, and placements are created only for checked section memberships. Individual section sheets supply their local order, subgroup, and count wording.
- Added a no-fixed-section-limit path; the JSON importer is covered by a 100-dynamic-section test source. XLSX section columns are discovered from workbook headers rather than a hard-coded category list.
- Added the requested ijtihadi count policy: initial ijtihadi value equals the default only when the default is 4, 7, or 100; otherwise it is 7. Source ijtihadi wording is retained separately for audit. User-defined per-section and per-subgroup overrides are persisted.
- Added an opt-in setting for ijtihadi counts, disabled by default. Switching modes changes targets without resetting saved counter progress or overwriting explicit per-dhikr targets; normal count settings remain independent.
- Added five distinct status colors (verified, unverified, ijtihad, under review, rejected) and three display styles (side bar, corner mark, colored border), with a master disable switch. The text status remains available in card details.
- The V10 workbook index reports 322 section placements and 264 unique materials. Its individual section tabs contain conflicting row totals in at least two sections; the importer therefore uses the consolidated membership matrix as the source of truth. The app-feature proposal row is excluded from the dhikr list rather than shown as a countable dhikr.
- Added regression-test source for V10-style title rows, consolidated membership, exact-text deduplication, subgroup metadata, source ijtihadi wording, and the count policy. Tests and build have not been run. No APK generated. Version/build remain 0.3.0-dev / 10.

## 2026-12-07 — Daily plan labels, group navigation, and unified content template

- Daily-plan selection lists, task rows, and the Home plan preview now display the linked dhikr text instead of the encyclopedia's numbered title; timing, reminder, completion, progress, and editing data remain unchanged.
- Added a saved Settings option to open categories without subgroups directly on their adhkar. Categories with subgroups keep their hierarchy and retain the existing “show all adhkar including subgroups” action.
- Standardized dhikr-card text rendering: Quranic braces are retained for display, basmala is centered on its own line, and a trailing [surah:ayah] reference is presented below the ayah text. The card also displays the full category/subgroup path.
- Reviewed custom-group creation/editing; duplicate names are rejected, existing group IDs/order remain stable, and validation errors no longer masquerade as storage-load errors.
- Added parser unit-test source and custom-group repository instrumentation-test source. Tests/build have not been run; no APK generated. Version/build remain 0.3.0-dev / 10.

## 2026-12-07 — Sheet repetition defaults and group-wide target editing

- The encyclopedia's numeric repetition defaults and selectable alternatives remain the source of each dhikr's initial target; unresolved/open-ended source wording remains visibly marked for user/editorial selection rather than being presented as a verified fixed count.
- Added a persistent subgroup repetition override between the parent category default and per-dhikr overrides.
- Added a group-level target action on the adhkar reading screen. Applying it updates all items in the current main group or subgroup, while preserving completed progress and existing per-dhikr custom overrides.
- Group target changes are stored locally and survive app restarts. Version/build unchanged; no build or tests run for this change.

## 2026-12-07 — Adhkar encyclopedia DRAFT integration

- Added the latest versioned 254-record encyclopedia asset while preserving all 253 original source entries.
- Added the user-specified Salat al-Madad under the Prophet-salawat subgroup, explicitly classified as **ijtihad / unverified**, with no invented repetition count or special virtue. Salat al-Inam remains pending its exact text/source.
- Added importer support and instrumentation assertions for both ijtihad entries and their subgroup placement.
- Updated adhkar cards to render Qur'anic basmala as a separate centered line and content review to label اجتهاد distinctly.
- Reduced the standard Debug workflow to a 20-minute job cap; normal path no longer boots an emulator.
- The encyclopedia remains DRAFT. Mashishiyya and the requested ahzab remain pending complete-source collation.
- No APK/ZIP build was started; version/build number unchanged.

# Changelog

## 0.2.0-dev — 2026-12-04
- Added first Arabic Compose home experience with dark glass-inspired surfaces.
- Added demonstration dhikr cards, virtue/source areas, progress, and target editing.
- Preserved completed count when changing target in the current prototype.
- Added global and per-dhikr repetition settings in the prototype.
- Added four appearance palettes and font scaling controls.
- Added initial Android Glance widget receiver and content.
- GitHub Actions Android Debug build verified successfully on commit `2385bbe3b8b5361cef79218bdcf324c9e8bece49` (workflow run #9).
- Artifact: `azkar-debug-apk`; SHA-256: `94d47266954168cab3ff1a02df6f368604481cecca59df78d20e95362596adbc`.
- Release APK, stable signing, and update-over-install validation remain pending.

## 0.2.0-dev — 2026-12-04 (counter/domain milestones)
- Fixed counter increments so a target lowered below the completed count cannot reduce saved progress.
- Persisted the global repetition default between app sessions.
- Added pure Kotlin counter and repetition inheritance rules and JUnit tests (execution pending).
- Integrated counter domain rules into the Android Compose screen.
- Added persisted category-level override for the current sample category, reset-to-global, and per-item reset-to-inherited behavior.
- Android build workflow changed to manual-only. Build number is 5; no build/test run was started for the latest changes.

## Documentation reconciliation
- Restored the approved Android + HarmonyOS scope and full staged roadmap.
- Clarified that four prototype themes and the basic Glance widget are foundations, not completion of the final design system or Widget Studio.
- Corrected stale decision metadata and build facts.
- No product version or build number increment: documentation-only.

## 0.2.0-dev — 2026-12-04 (content intake)
- Registered the first user-provided adhkar batch in `docs/content/SEED_BATCH_01.md`: 24 morning and 22 evening placements.
- Captured initial repetition targets, including selectable alternatives and post-Fajr timing.
- This is an intake manifest, not full text transcription, religious verification, or in-app integration.

## 0.2.0-dev — 2026-12-04 (content lifecycle and domain foundation)
- Added `docs/content/CONTENT_SCHEMA_V1.schema.json` for versioned content packages.
- Added `docs/content/CONTENT_LIFECYCLE.md` for revision history, diff classification, editorial review, rollback, and user-state isolation.
- Added typed Kotlin domain models in `domain/content/ContentModels.kt`.
- Added JUnit tests for shared canonical records/placements, count alternatives, duplicate IDs, and invalid references; tests have not been run.
- Runtime JSON parsing, repository persistence, import preview/diff/approval, and UI integration remain pending.
- No build or tests were run. Version remains 0.2.0-dev / build 5.

## 0.2.0-dev — 2026-12-04 (content runtime foundation)
- Added schema-v1 JSON encoding/decoding for content packages.
- Added atomic local staging/current storage, immutable approved snapshots, and rollback.
- Added stable-ID diff classification for canonical records and placements.
- Approval now requires the fingerprint from a fresh diff preview; stale previews are rejected.
- Added JUnit tests for added/removed/modified/unchanged diff behavior and review fingerprint changes; tests remain unexecuted.
- Compose UI remains on demonstration content; no first-batch text was fabricated or integrated.
- No build or tests were run. Version remains 0.2.0-dev / build 5.

- Added explicit draft → review transition without changing revision content or ID.

## 0.2.0-dev — 2026-12-04 (strict content validation)
- Added dependency-free schema-v1 structural validation before JSON package decoding.
- Rejects missing/unknown fields, invalid identifiers/enums/types, invalid positive integers, duplicate repetition options, and invalid fixed/selectable repetition combinations.
- Added validator JUnit tests for valid packages and representative malformed inputs; tests have not been executed.
- No build or tests were run. Version remains 0.2.0-dev / build 5.

## 0.2.0-dev — 2026-12-04 (content codec tests)
- Added JSON codec round-trip tests covering package metadata, provenance, editorial fields, shared canonical records, morning/evening placements, timing, and selectable count options.
- Added a decode rejection test for unknown fields.
- Tests remain authored but unexecuted; local store tests remain pending.
- No build or tests were run. Version remains 0.2.0-dev / build 5.

## 0.2.0-dev — 2026-12-04 (local content repository boundary)
- Added Android instrumentation tests for local package staging, immutable revisions, draft-to-review transition, fresh review fingerprints, approval, and rollback to approved snapshots.
- Configured the Android instrumentation runner and AndroidX test dependencies; no tests or builds were executed.
- Added the `ContentRepository` application boundary and `LocalContentRepository` adapter over the atomic local store.
- Content remains separate from user-owned counter and preference state; Compose is not yet connected to the repository.
- No version/build number change: 0.2.0-dev / 5.

## 0.2.0-dev — 2026-12-04 (content management UI foundation)
- Added a Compose content-management screen reachable from the home header.
- Supports pasting schema-v1 JSON, strict validation through the existing codec, local draft staging, draft-to-review transition, stable-ID diff summary, and fingerprint-gated approval.
- Displays the current approved package separately from staged content; demo home-screen content remains unchanged.
- Persists the pending batch ID/revision in app preferences so a staged review can be restored after screen recreation.
- File picker, Excel import, staged revision history/discovery, detailed field-level review, rollback controls, and home-screen content rendering remain future work.
- No build/tests/CI executed; version remains 0.2.0-dev / build 5.

## 0.2.0-dev — 2026-12-04 (JSON file import)
- Added Android Storage Access Framework document-picker import for JSON packages alongside paste import.
- Added bounded streaming file reads with a 5 MiB maximum before JSON parsing.
- XLSX/Excel import, staged revision discovery/history, field-level change drill-down, and rollback controls remain pending.
- No build/tests/CI executed; version remains 0.2.0-dev / build 5.

## 0.2.0-dev — 2026-12-04 (revision history and rollback UI)
- Added staged and approved revision listing APIs to the local store and repository boundary.
- Added instrumentation coverage for staged/approved revision listing; tests remain unexecuted.
- Added UI sections to reopen saved drafts/reviews and browse approved snapshots.
- Added explicit confirmation before rolling the current content pointer back to a selected approved snapshot; newer snapshots remain preserved.
- Approval now marks the staged copy as approved so it leaves the pending-review queue while the approved snapshot remains in history.
- No build/tests/CI executed; version remains 0.2.0-dev / build 5.


## 0.2.0-dev — 2026-12-04 (first adhkar batch transcription)
- Added `docs/content/seed-batch-01.v1.json` as schema-v1 DRAFT revision 1.
- Transcribed 24 morning and 22 evening placements (46 total) across 47 canonical records, keeping morning/evening wording and metadata separate where they differ.
- Preserved selectable count variants (morning: 1/10/100 as submitted; evening: 10/100), and the after-Fajr timing note.
- All religious text, virtues, and references remain marked user-submitted/unverified; no editorial authentication is claimed.
- Home screen still uses demonstration data; runtime integration, review/approval, and editorial verification remain pending.
- Build execution has not yet been confirmed in this changelog entry; no APK success is claimed.


## 0.2.0-dev — 2026-12-04 (build validation attempt)
- Checked GitHub Actions for the batch-1 HEAD `dcaec006a35b25b54c055a06f139b9b5f63ef736`; no workflow run is associated with it.
- The connected GitHub interface in this session supports reading Actions runs but does not expose manual workflow dispatch. No current Debug/Release build was executed and no build success is claimed.


## 0.2.0-dev — 2026-12-04 (batch-1 home-screen connection)
- Bundled the first user-submitted JSON package as an Android asset.
- Replaced the three-card demo list with the 24 morning and 22 evening collection placements, using stable placement IDs for counter state and the package's initial repetition targets.
- Home screen prefers the locally approved package; when none exists, it shows the bundled DRAFT with an explicit unverified-content warning and stages it locally for review.
- Count alternatives remain in the package; an in-card alternatives picker is not implemented yet.
- No editorial verification, build, or test execution is claimed. Version/build remain 0.2.0-dev / 5.


## 0.2.0-dev — 2026-12-04 (brand theme library expansion)
- Updated `docs/BRAND_IDENTITY_PROPOSAL.md` to v0.2 and retained all 16 visual theme directions at the user's explicit request.
- Added requirements for separately tuned Light/Dark variants, semantic color roles, WCAG contrast validation, Arabic RTL, scalable text, and phone/tablet support across all themes.
- This is a documentation/design-scope update only. Exact palette values and final visual implementation remain subject to review; no app UI or theme code was changed.


## 2026-12-04 — Stage 3 design baseline
- Added `docs/STAGE_03_SCREEN_DESIGN.md` v0.1 with screen, navigation, widget, responsive, accessibility, and UI-state requirements.
- Recorded the user's selection of the latest bilingual «أذكار» / “Azkar” icon concept. The exact artwork binary is not yet committed; launcher resources remain unchanged.
- No Android source, theme tokens, app icon resources, version, or signing configuration changed.

## 0.2.0-dev — 2026-12-04 (stage 3 wireframe blueprint)
- Added `docs/STAGE_03_WIREFRAMES.md` with detailed responsive layout and interaction contracts for core screens, content lifecycle, theme preview, widgets, accessibility, and design review gates.
- Documentation-only milestone. No app UI, theme tokens, icon resources, version/build metadata, or signing configuration changed. No build or tests were run.

## 0.2.0-dev — 2026-12-04 (stage 4 settings domain foundation)
- Added platform-neutral typed app settings and repository contract.
- Added stable identifiers for all 16 retained theme directions, appearance mode, bounded font scale, accessibility toggles, repetition default, completion behavior, and Focus Mode preference.
- Added JUnit tests for settings defaults and validation; tests are authored but not executed.
- Added `docs/ARCHITECTURE.md` defining layer boundaries, persistence/migration safeguards, offline/privacy constraints, and Stage 4 implementation sequence.
- Existing UI/preferences were not migrated; no build/tests were run. Version/build and signing remain unchanged.

## 0.2.0-dev — 2026-12-04 (stage 4 settings persistence adapter)
- Added a SharedPreferences adapter using the existing preference file, with backward-compatible reads for legacy palette, font scale, and global repetition keys.
- Added typed preference keys for appearance mode, stable theme ID, accessibility toggles, completion behavior, and Focus Mode screen-awake preference.
- Added Android instrumentation tests for legacy reads, settings round-trip, and malformed enum fallback; tests remain unexecuted.
- Compose UI still uses its existing direct preference access; no preference migration or UI behavior change is claimed. No build/tests executed.


## 0.2.0-dev — 2026-12-04 (settings repository UI wiring)
- The Compose root now reads/writes the currently exposed palette, font scale, and global repetition default through the typed settings repository.
- Existing legacy preference keys remain mirrored for backward compatibility; counter progress and category/item overrides remain untouched.
- Partial integration only; the remaining theme/accessibility/completion controls are not wired.
- No build or tests were run for this change.


## 0.2.0-dev — 2026-12-04 (final build automation)
- Retained manual Android build dispatch and added a guarded push trigger for the final commit marked `[build]`.
- Routine commits skip the build job; final Debug and signed Release APK generation can be triggered by the marked release commit.
- No build was run by this workflow change.

## 0.2.0-dev — 2026-12-04 (repetition alternatives)
- Added a per-dhikr repetition options picker for package entries explicitly marked `USER_SELECTABLE`.
- Selected counts persist through the existing item override path without resetting completed progress.
- Editorial-review-required alternatives remain unavailable to prevent presenting unreviewed options as approved choices.
- Build and UI validation remain pending.

## 0.2.0-dev — 2026-12-04 (collections, progress storage, statistics)
- Added a dedicated counter-progress persistence adapter using the existing preference keys.
- Added four home collection filters: morning, evening, after-prayer, and general.
- Made approved local content authoritative; bundled draft content is only a fallback.
- Added current-progress statistics by collection and dhikr, without presenting them as daily or historical analytics.
- Added Android instrumentation test coverage for the counter-progress adapter; execution pending.

## 0.2.0-dev — 2026-12-04 (Focus Mode and session recovery)
- Added a recoverable active focus-session model and dedicated persistence store.
- Added Focus Mode with previous/next navigation, counter controls, resume/finish actions, and optional keep-screen-on behavior.
- Added unit and instrumentation test coverage for session models and persistence; execution pending.
- No build or on-device verification is claimed.

## 0.2.0-dev — 2026-12-04 (favorites)
- Added independent favorites persistence, card bookmark toggle, favorites collection filter, and Focus Mode navigation within favorites.
- Added instrumentation tests for persistence and isolation; execution pending.

## 0.2.0-dev — 2026-12-04 (personal notes)
- Added local per-dhikr notes with save/delete controls, separate from canonical content.
- Added instrumentation coverage for note persistence; execution pending.
- Notes are not application-encrypted yet; do not store secrets until the encryption layer is delivered.

## 0.2.0-dev — 2026-12-04 (session history and activity analytics)
- Completed Focus Mode sessions are archived locally (latest 500) with collection, timestamps, and session increment count.
- Statistics now include all-time session count/duration and today's plus rolling seven-day session/increment summaries.
- Daily plans, streaks, heatmaps, and monthly/yearly analytics remain unimplemented.
- Tests are authored but not executed.

## 0.2.0-dev — 2026-12-04 (completion behavior)
- Added persisted Keep Visible, Hide with Undo, and Advance with Undo options for the home list.
- Hide/advance provide a 10-second Undo that reverses the completion tap; KEEP_VISIBLE remains the default.
- Focus Mode remains manually navigated; UI test and build verification are pending.

## 2026-12-04 — Widget Studio specification
- Added `docs/WIDGET_STUDIO_SPEC.md` documenting the real interactive widget scope: Single Dhikr Counter, Daily Collection, Compact Reminder, Focus Counter, three layout families, per-instance configuration, data-integrity/privacy rules, and acceptance tests.
- Audited the current Glance implementation and recorded that it is still a static hard-coded widget without counter binding or direct actions. No widget functionality or build verification is claimed yet.

## 2026-12-04 — Independent dashboard widget foundation
- Clarified two widget families: app-linked counters/collections and independent dashboard widgets for user-entered Quranic text, dhikr/reminders, prayer times, and Arabic weekday/date.
- Added validated widget content domain model and a separate local SharedPreferences library with load/upsert/delete.
- Preserves Arabic/Quranic body text exactly as entered and isolates independent widget content from canonical content, counters, favorites, and notes.
- Added unit and instrumentation test sources; not executed. Widget editor and rendering, prayer-time calculation, Arabic date panel, and per-instance configuration remain pending.


## 0.2.0-dev — 2026-12-04 (multi-instance prayer/calendar dashboard foundation)
- Added per-AppWidget-ID dashboard configuration with ordered elements, compact/standard/expanded layout families, per-instance theme, selected text IDs, Arabic digits, seconds, and Hijri adjustment.
- Added local prayer dashboard settings for manual/calculated source, calculation method, Asr method, high-latitude rule, timezone, time format, and manual timetable values; no location permission is requested.
- Added validated prayer schedule and next-salah countdown domain logic, including next-day Fajr handling and excluding Sunrise from salah countdown.
- Added Arabic weekday/Gregorian date and Android/JDK Umm al-Qura Hijri formatting helpers.
- Added unit and instrumentation test sources; not executed. Existing Glance rendering remains static and no live prayer calculator, configuration UI, or multi-design renderer is claimed.
\n\n## 0.2.0-dev — 2026-12-04 (Widget Studio UI and independent dashboard rendering)\n- Added an in-app Widget Studio entry and per-installed-widget configuration for ordered dashboard elements, compact/standard/expanded density, independent themes, selected text, Arabic digits, seconds, and Hijri adjustment.\n- Added independent content editor with add/edit/delete, pin/unpin, manual ordering, source/reference, and approximate preview.\n- Replaced static Glance placeholder with configured date/time, Umm al-Qura Hijri date, manual prayer schedule, next prayer/countdown, and selected-text rendering.\n- Added manual fixed daily prayer timetable editor and immediate Glance updates after settings/content changes. Periodic widget updates are configured at 30 minutes; countdown freshness is limited by this interval.\n- All 16 candidate theme names have preliminary distinct widget color mappings.\n- Calculated prayer times, minute-accurate countdown, app-linked counter widget, launcher resize validation, and all build/test verification remain pending.

- Added `WidgetRefreshWorker` using WorkManager with a 15-minute periodic request; Android may defer execution, and the widget provider retains its 30-minute periodic fallback. This improves countdown freshness but does not provide minute-accurate timing.


- Follow-app appearance now follows the saved app theme; the 16 widget theme candidates have distinct preliminary palettes. Added Arabic-digit formatting, 12/24-hour display, seconds option, and Hijri day adjustment.\n- Added stale per-widget configuration cleanup when Studio opens and safe handling of unreadable configuration. Added best-effort 15-minute WorkManager refresh; countdown remains subject to Android background scheduling and is not minute-accurate.


## 0.2.0-dev — 2026-12-04 (selection, export, prayer, analytics, and widget increments)
- Added multi-select adhkar, current-collection selection, multi-group selection, and reusable custom groups.
- Added Android Sharesheet sharing and TXT / Markdown / JSON / CSV / HTML export; CSV uses UTF-8 BOM and spreadsheet formula-injection mitigation.
- Added CSV import into review-only DRAFT content packages alongside JSON import.
- Added thirty-day trash with Undo and restore; expired items remain hidden without mutating canonical content.
- Added local counter event history, daily/7-day/30-day totals, activity bars, and streak calculations.
- Added offline prayer calculation methods with manually entered coordinates, Asr method and high-latitude rules; results are estimates and require local verification.
- Added app-linked widget counter actions backed by the canonical counter repository.
- Added sixteen preliminary app theme palettes with Light/Dark/System appearance, reduce-motion and haptic controls.
- Expanded CI to run unit tests and Android lint before APK packaging.
- All current-HEAD build, tests, device validation, and release checks remain pending.



- Added multi-format Sharesheet sharing in TXT, Markdown, JSON DRAFT package, CSV, and HTML.
- Added basic content integrity indicators for draft/approved packages, with an explicit disclaimer that they do not establish religious authenticity.
- Added offline Qibla bearing calculation and a widget element using manually entered coordinates (true-north degrees; no compass sensor).

## 0.2.0-dev — 2026-12-04 (widget customization checkpoint)
- Added per-widget SOLID / GLASS / TRANSPARENT background selection and adjustable opacity (20–100%). GLASS is a translucent overlay, not a live blur effect.
- Added six editable widget composition presets: Time & Date, Prayer Board, Full Daily Dashboard, Texts & Adhkar, Dhikr Counter, and Prayer & Qibla.
- Preserved per-AppWidget-ID configuration and backward-compatible defaults for existing widget records.
- Batch selection/sharing/export remains available for individual adhkar and multiple collections/groups in TXT, Markdown, JSON DRAFT package, CSV, and HTML.
- Validation note: source and tests are committed; the new current-HEAD CI run must complete before these additions are treated as compiled or tested.


## 0.3.0-dev — build 6
- Added local time-aware adhkar suggestions that prioritize unfinished items and favorites without sending user activity off-device.
- Added a technical Content Integrity Report for draft/current packages.
- Added offline Qibla bearing calculation and a configurable widget display from manually entered coordinates.
- Expanded Sharesheet sharing to TXT, Markdown, JSON DRAFT package, CSV, and HTML.
- Direct current-HEAD CI, emulator instrumentation, signature verification, and device acceptance are pending.

## 0.3.0-dev — Quran and prayer foundation checkpoint — 2026-12-04
- Added Hafs/Uthmani Quran package provenance and completeness contracts, SHA-256 verification, exact-verse model, search-only Arabic normalization, and validated tajweed range metadata.
- Added optional tafsir package metadata contracts for Ibn Kathir, al-Tabari, al-Sa'di, and al-Muyassar.
- Added per-prayer minute corrections (-30 to +30) for Fajr, Dhuhr, Asr, Maghrib, and Isha, persisted and editable in Widget Studio; corrections feed both manual and calculated dashboard schedules.
- Added Quran/tafsir source governance and prayer-engine accuracy documentation.
- Not included yet: full Quran text package, Mushaf page assets, tajweed color dataset, tafsir content packages, audio, downloader, or reader UI. Prayer calculation remains unverified against official local timetables.

- Follow-up source review corrected a malformed closing parenthesis in the manual prayer schedule adjustment branch before current-HEAD validation.
- Added the Tanzil candidate-source notice file to the Android assets license directory; no Quran data is bundled yet, and the exact source release notice must be preserved verbatim when the package is added.



- Added bounded first-worksheet XLSX import alongside CSV and JSON; imported records remain DRAFT and formula/macro content is rejected.


## 0.3.0-dev — 2026-12-04 (Quran word meanings and share contracts)
- Added source-attributed Quran word meaning records with exact verse substring validation and word-offset lookup for tap interactions.
- Added typed tap/long-press action contracts and an ayah share payload with surah name/number, ayah number, unchanged Arabic text, and optional attributed translation.
- Added unit tests for exact word offsets and share payload fields; not executed yet.
- Added the detailed reader interaction specification for Madinah page fidelity, difficult-word colors/legend, tafsir, image sharing, and batch group adhkar sharing.
- Reader UI, verified word glossary, Madinah page/font assets, licensed tafsir/translation packages, image renderer, and CI validation remain pending.


## 0.3.0-dev — 2026-12-04 (custom-group batch share fix)
- Fixed the multi-group picker so selected custom groups expand to their dhikr IDs before sharing/exporting; previously only built-in category/favorites selections were resolved.
- Added unit tests for custom-group resolution, including overlapping entries and unknown IDs. Not executed yet.
- Existing Android Sharesheet formats remain TXT, Markdown, JSON DRAFT, CSV, and HTML.


## 0.3.0-dev — 2026-12-04 (Quran share provenance and Madinah assets)
- Tightened word-gloss validation to reject overlapping word spans and required explicit Quran text source attribution in ayah-share payloads.
- Documented the King Fahd Complex official digital Madinah Mushaf asset source and the requirement to preserve font files and their exact EULA terms.
- Unit tests updated but remain unexecuted. No Quran page assets or reader UI have been integrated.


## 0.3.0-dev — 2026-12-04 (Quran source attribution correction)
- Fixed the ayah share caption to show the source name and URL supplied by the Quran package, avoiding an incorrect hardcoded Tanzil credit for other eligible source packages.
- Added the missing import required by the custom-group batch-share resolver.
- No current-HEAD build or test result is available.


## 2026-12-04 — Quran reader and ayah share implementation
- Added the first connected Quran reader screen route and configurable difficult-word highlight colors.
- Added gesture-aware ayah rendering: tap highlighted word for meaning; long press highlighted word for Tafsir/Read Aloud menu; long press non-highlighted ayah text for image-sharing choices.
- Added six framed share-card designs and image preview/share pipeline with surah/ayah metadata and source attribution.
- Added FileProvider configuration for secure cache-file sharing.
- Quran text/page assets, licensed gloss/tafsir/translation/audio packages, final Mushaf font, and device validation remain pending.

## 2026-12-04 — Quran interaction and offline package expansion
- Separated highlighted-word long press (Tafsir / Read Aloud) from whole-ayah long press (image-share chooser); added gesture resolver and accessibility actions.
- Added configurable difficult-word colors, a tafsir edition chooser, and explicit not-installed states for audio/tafsir packages.
- Added six image-card templates, rendered preview, secure Android Sharesheet image export, surah/ayah labels, and Quran/translation source-license attributions.
- Added offline Quran ZIP import with strict size/path/checksum/sequence/surah/page validation, optional licensed word-meaning and translation datasets, and preservation of prior installed package on failed replacement.
- Official KFGQPC digital Mushaf asset rights and source fingerprints are recorded; actual page/font binaries and exact 15-line page rendering are still pending. No Quran text, glosses, tafsir, translation, or audio are fabricated or claimed bundled.


## 2026-12-05 — UI refinement
- Widgets: added restrained per-module surfaces and layout-aware spacing.
- Widget Studio: improved card padding and reduced decorative glow.
- Settings: replaced compressed equal-width section tabs with horizontally scrollable, touch-friendly navigation.
- Prayer dashboard: emphasized the upcoming prayer and live countdown, and highlighted it in the daily prayer timeline.
- Test maintenance: corrected the Juz filter fixture query to match a word actually present in the sample ayah.


## 2026-12-05 — Aurora Bento UI and widget catalog
- Added centralized A/B light and dark visual tokens and bundled offline Readex Pro / Amiri Quran fonts with OFL notices.
- Replaced the Adhkar screen's horizontal shortcut row with a five-item bottom navigation and added single-dhikr focus mode with a large circular counter and swipe navigation.
- Rebuilt Home as a responsive Bento dashboard with live prayer countdown, morning/evening completion, recorded streak, and Quran resume position.
- Redesigned the prayer dashboard with an Aurora gradient hero, horizontal prayer cards, and a Canvas solar arc; existing prayer calculations, Qibla, and timetable views remain.
- Expanded settings to a full-height responsive panel without changing existing setting keys or completion behavior.
- Added a JSON widget catalog with 24 templates, a versioned schema, category filters, A/B selection, Canvas preview, and template identity persistence.
- Launcher widgets now use the shared Canvas background renderer for Aurora A/B surfaces; live text and actions continue through Glance.
- Full coordinate-driven Canvas/RemoteViews rendering, encrypted widget configuration, template-pack import, HarmonyOS HAP output, and device verification remain open.


## 2026-12-06 — Navigation, home transparency, and daily-plan polish
- Added safe top and bottom system-bar insets to the main content so the adhkar header and action icons remain visible and tappable below the phone status bar.
- Returning from the adhkar area to the home screen clears only temporary completed-card hide markers; saved counts and counter history remain untouched, and the existing Undo action remains available during the active reading session.
- Connected the Appearance Studio glass-opacity control to home dashboard cards and clarified its label.
- Made each daily-plan task row open its linked dhikr or Quran destination.
- Corrected daily-plan percentage calculation to use each dhikr's current target.
- Added a local-midnight refresh. Plans are already keyed by calendar date, so tomorrow's plan becomes today's automatically without copying, overwriting, or deleting historical records.
- Current-head CI and physical phone/tablet acceptance are required before distributing a new APK.


## 2026-12-06 — Debug-only validation build
- Incremented the app build number from 7 to 8; app version remains 0.3.0-dev.
- Changed GitHub Actions delivery to produce, verify, and upload only the Debug APK plus SHA-256 checksum. Release signing secrets and Release APK packaging are no longer required for development test builds.
- The workflow is explicitly triggered by this commit's [build] marker; the prior UX commit's run #1294 was skipped by the workflow's intentional CI gate.


## 2026-12-06 — Requirements consolidation and no-build UX follow-up
- Consolidated the user's cross-conversation Azkar requirements and current implementation/validation status in docs/MASTER_REQUIREMENTS.md.
- Corrected bottom-navigation Home so temporarily hidden completed adhkar are restored just like system Back; counter progress and activity history remain untouched.
- Updated Android workflow to manual-dispatch only and Debug-only for future explicitly requested test builds; removed stale Release upload references.
- No build or tests were run/requested for this source/documentation maintenance batch. App version remains 0.3.0-dev / build 7.


## 2026-12-06 — Daily Plan selection requirement recorded
- Documented bulk selection of an entire adhkar group and mixed individual-dhikr selection for both Today and Tomorrow.
- Specified stable dhikr-ID task identity, duplicate prevention, date isolation, and preservation of reminders, progress, and historical analytics.
- Documentation only: no application source code changed and no build was run.


## 2026-12-06 — Daily Plan multi-group selection implemented in source
- Replaced the single-category picker with an expandable multi-group and subgroup selector shared by Today and Tomorrow.
- Added independent selection for each dhikr, including deselection after selecting an entire parent group, plus selected count / Select All / Clear All.
- Persisted task links by stable dhikr ID and added same-date duplicate prevention without dropping Quran tasks.
- Added JVM test cases for duplicate handling, stable IDs under reordered input, and non-dhikr task retention. Tests were authored but not executed.
- No build was triggered; app version remains 0.3.0-dev / build 7.

## 2026-12-06 — Daily Plan group rename and reorder
- Added an edit action beside each adhkar group in Today/Tomorrow to rename the group for that plan date.
- Added up/down actions to move all adhkar in a group together while preserving their internal order.
- Group operations retain task IDs, dhikrId links, completion, scheduled time, reminder lead, Quran tasks, and counter/achievement history.
- Added JVM test cases for rename and reorder behavior; tests were authored but not run.
- Source/docs only. No build or CI run; version remains 0.3.0-dev / build 7.

## 2026-12-06 — Daily Plan individual task controls
- Added per-task editing for the plan title, scheduled time, and reminder lead minutes.
- Added per-dhikr up/down controls scoped to its current group.
- Saving retains task ID, dhikrId, group, target, counter progress, and completion state, then reschedules upcoming reminders.
- Added JVM test cases for field preservation, invalid edit rejection, and within-group reorder; tests were not run.
- No build/CI/device validation; version remains 0.3.0-dev / build 7.

## 2026-12-06 — Home Studio requirements
- Recorded full Home personalization scope for background/transparency, themes/colors, typography, icon families/size, and card styling.
- Added live preview/apply/cancel/reset, global inheritance/per-card overrides, persistence safety, and acceptance checklist to `docs/HOME_STUDIO_SPEC.md`.
- Documentation-only change; no production source, tests, build, or app data changed.

## 2026-12-06 — Home Studio source increment
- Added independent Home appearance settings and versioned SharedPreferences persistence.
- Added controls for Home background/surface/accent colors, card style/opacity/radius, icon treatment/size, and optional Home typography override.
- Wired the settings into the main dashboard cards while preserving global settings and user data.
- Added Home appearance model validation tests; authored but not run.
- Photo backgrounds, full icon packs, per-card overrides, transactional preview, and device validation remain open. No build/CI; version 0.3.0-dev / build 7.

## 2026-12-06 — Home Studio contrast and compatibility follow-up
- Kept the new Home appearance field additive at the end of `AppSettings` to preserve existing positional constructor compatibility.
- Added contrast-aware Home text/accent colors against the selected page and card surfaces.
- No build or tests run.


## 0.3.0-dev — 2026-12-06 (Home Studio layout)
- Added persistent Home card padding, section spacing, and Compact / Comfortable / Spacious density controls.
- Applied layout preferences to the Home dashboard's primary cards, plan cards, progress cards, activity/Quran cards, and quick actions.
- Added unit-test coverage for layout defaults and validation bounds (not executed).
- Removed a duplicate named border argument found during source inspection; no compile claim.
- No build or tests run. Version 0.3.0-dev / build 7 unchanged.


## 0.3.0-dev — 2026-12-06 (Home Studio persistence completion)
- Connected persistence for the image library/selection, image fit, overlay, Home-only theme mode, Home text colors, font weight/line-height/letter spacing, and per-card overrides.
- Added bounded JSON serialization for image references and card override settings, plus safe defaults and input filtering.
- This is a persistence milestone only; corresponding editor/rendering controls still require completion and source review.
- No build, tests, CI, or device validation. Version 0.3.0-dev / build 7 unchanged.

## 0.3.0-dev — 2026-12-06 (Home Studio controls completion)
- Added two-axis background focal positioning and synchronized preview/live image alignment for Crop/Fit/Fill.
- Connected a visible 25–85% protective text overlay and contrast-aware foreground safeguards.
- Wired five icon artwork treatments across primary Home dashboard icon placements.
- Expanded per-card overrides with independent text and icon scaling, in addition to style, opacity, radius, padding, spacing, and colors; reset-to-global remains available per card.
- Completed Home-only theme rendering and typography preview for font family/scale/weight/line-height/letter spacing.
- Apply saves the Home draft; Cancel discards unsaved changes and newly imported draft images.
- Added validation tests; not executed. No build, CI, or device validation. Version 0.3.0-dev / build 7 unchanged.


## 0.3.0-dev — 2026-12-06 (Home Studio completion slice)
- Added a private in-app background image library with multi-select import, thumbnail gallery, 12-image cap, 20 MB per-image limit, crop/fit/fill, focal-point controls, protective overlay, and fallback handling.
- Added separate icon artwork families including outlined glyphs, duotone, Islamic geometric, and soft-filled artwork.
- Added 11 per-card override profiles with inheritance/reset, including style, opacity, radius, padding, spacing, colors, font scale, and icon scale.
- Added Home-only Follow Global / Light / Dark themes, text colors, and expanded typography controls.
- Made Home Studio edits transactional with draft preview, Apply and Cancel; private image cleanup follows successful save/cancel boundaries.
- Added source-level contrast safeguards and model validation test cases (not executed).
- No build, tests, CI, or device validation. Version 0.3.0-dev / build 7 unchanged.

## 0.3.0-dev — 2026-12-06 (cross-screen review fixes)
- Applied the shared font family and scale provider to Content Management, Daily Plan, Settings, Appearance Studio and bottom navigation.
- Repaired Prayer setup navigation: schedule setup now opens a dedicated validated local editor instead of incorrectly opening Widget Studio.
- Prayer editor supports calculated/manual schedules, calculation method, Asr method, high-latitude rule, coordinates/time zone, manual timetable, minute adjustments and 24-hour display; saves through the existing local repository.
- Fixed a malformed Home prayer card Surface call discovered in static source review.
- No build, tests, CI, or device validation. Version 0.3.0-dev / build 7 unchanged.


## 0.3.0-dev — 2026-12-06 (versioned artifacts and Huawei trust)
- Improved the visible in-app version/build block and included the installed application ID.
- Updated the manual-only Debug workflow to package a versioned APK ZIP with BUILD-INFO, SHA-256, and signing-certificate details; direct APK and ZIP artifact names include version/build.
- Added Huawei install-trust guidance covering sideloading warnings, debug-vs-publisher signing, certificate continuity, and the official false-positive/review route.
- No build, tests, CI, artifact generation, or device validation. Version 0.3.0-dev / build 7 unchanged.


## 0.3.0-dev — 2026-12-06 (prayer setup and alarm hardening)
- Added offline Egyptian city presets that fill location, timezone, and coordinates together; coordinates remain editable.
- Reconcile prayer alarms after every saved prayer configuration, including disabled automation, to clear stale alarms.
- Changed prayer alarms from a 31-day bulk schedule to a rolling seven-day window replenished by a dedicated local-midnight refresh alarm, reducing pending alarm pressure.
- Corrected the solar seasonal angle denominator for leap years and added regression test source for leap-year and Cairo DST behavior.
- Tests/build/device validation not run. Version 0.3.0-dev / build 7 unchanged.

- Added a source-linked Cairo reference test for 2026-12-06 using the Egyptian Survey Authority's published city timetable; test remains unexecuted. See `docs/PRAYER_TIMING_ACCURACY.md`.


## 0.3.0-dev — 2026-12-06 (original Home icon artwork)
- Added a separate illustrated Home icon family with twelve custom-drawn icon artworks rather than only wrapping existing Material icons in alternate containers.
- Added model test coverage for the new icon family and documented the icon set in HOME_STUDIO_SPEC.md.
- Tests/build/device QA not run. Version 0.3.0-dev / build 7 unchanged.


## 0.3.0-dev — 2026-12-06 (Daily Plan action audit)
- Corrected Home daily-plan completion percentage to respect live repetition-target overrides.
- Advance today/tomorrow plan reminders with a dedicated local-midnight refresh alarm; same-minute task reminders no longer cancel each other, and notification permission denial does not stop rollover.
- Tests/build/device QA not run. Version 0.3.0-dev / build 7 unchanged.

- Corrected Qibla compass heading to account for device display rotation, including landscape/tablet orientations. Hardware QA not run.

- Expanded Daily Plan reminder notification IDs to the full task-ID hash to reduce collisions across larger plans.

- Fixed Daily Plan → exact dhikr navigation: removed a timing-dependent 220 ms delay, wait for the destination list to update, open the individual dhikr level, and reveal only the selected completed card without resetting its count/history.

- Home Studio's live preview now follows the selected card's own overrides and recalculates text contrast, making per-card tuning visible before Apply.

- Fixed Home Studio preview so typography and solid background accurately follow the selected Home/global inheritance settings.

- Fixed Daily Plan back navigation so a plan opened from Home returns directly to Home, while a plan opened from the Adhkar drawer returns to the prior Adhkar screen.


## 0.3.0-dev — 2026-12-06 (prayer accountability integration)
- Reviewed both user-provided Dropbox references and adapted their useful requirements to Azkar's existing architecture rather than copying the standalone sample app.
- Added isolated prayer-accountability domain models and a versioned local repository for daily records and follow-up preferences.
- Added self-reported Fard outcomes, missed-prayer reason and make-up tracking, per-prayer rawatib rakah counts, and separate Shaf/Witr and Qiyam tracking.
- Added a collapsible accountability panel inside the existing Prayer Dashboard, including per-prayer follow-up toggles/delays and day/week/month/year summaries.
- Extended the existing seven-day prayer alarm scheduler with configurable post-prayer follow-up notifications (default 30 minutes when enabled), including the same-day pending-delay case.
- Added pure domain tests. Tests and build have not been run; no CI or device validation is claimed.
- No build number or version increment. Version remains 0.3.0-dev; build/versionCode remains 7. No APK/ZIP generated.

- Added three notification actions to post-prayer follow-up: in congregation, on time, or not yet prayed. Actions persist the user's explicit choice without inferring status; the reason and make-up state can be edited later in the dashboard.

- Added a Prayer Accountability widget element and a new template in the existing Glance Widget Studio, reusing each widget instance's current theme/layout configuration rather than adding duplicate static RemoteViews providers. Widget refresh is requested after notification actions.

- Notification body now deep-links to the Prayer Dashboard and expands the accountability panel; notification actions are bound to the scheduled local prayer date and dismiss the reminder after recording.

- Additional Nawafil counts are now tracked separately from Rawatib and Shaf/Witr/Qiyam; free-text accountability notes were deliberately removed from the unencrypted store pending encrypted notes support.

- Follow-up's third action is explicitly `لم أصل بعد` (`NOT_YET`), not `MISSED`; it does not count as missed or enter finalized on-time percentages until the user updates the record.


## 0.3.0-dev — 2026-12-06 (offline Adhan playback)
- Added per-prayer audio file selection from local device storage with persisted URI access and individual prayer enablement.
- Added an Android foreground media playback service, audio focus handling, playback volume, test-play and stop controls, and integration with the existing prayer alarm receiver.
- No network streaming, bundled third-party audio, forced system volume, or DND bypass.
- Candidate build number advanced to 9; current-HEAD CI validation and physical-device testing remain required before distributing.


## 0.3.0-dev — build 10 evaluation (2026-12-06)
- Completed Android offline Adhan audio source implementation and fixes discovered during full CI review.
- 151 JVM tests passed; instrumentation sources compiled; lint 0 errors / 33 warnings; Debug APK, metadata, signature and ZIP checksums verified.
- Debug-only evaluation package generated. Emulator execution and physical-device acceptance remain open.


## 0.3.0-dev — 2026-12-06 (centralized execution audit)
- Added `AGENT_TASKS.md` as the centralized specialist work board and `docs/AGENT_EXECUTION_PLAN_2026-12-06.md` as the execution and acceptance plan.
- Audited current repository metadata, source tree, Android build workflow, import pipeline, prayer/Adhan source, and automated test coverage.
- Reconciled project-state, README, roadmap, and handover records with build 10 evidence.
- Recorded the adhkar picker-to-stage import path as the first P0 repair task; no importer behavior was changed before reproduction.
- No Android source code changed and no build was dispatched.


## 2026-12-06 — Team workstreams and encyclopedia integration plan
- Added centralized specialist workstreams for adhkar editorial/source verification, Settings Studio, Quran/mushaf integrity, and cross-app visual consistency.
- Defined a source-attributed XLSX → validated JSON → app DRAFT → human approval → approved-content integration pipeline.
- No workbook content was changed or merged into the app in this checkpoint. No source code build or test run was performed.


## 2026-12-06 — Multi-sheet adhkar import repair (source changes; validation pending)
- Updated XLSX importer to enumerate worksheets, ignore index/consolidated/taxonomy sheets, and import category worksheets.
- Preserved exact Arabic text cells, worksheet/row provenance, benefit, source, workbook documentation status and note; ambiguous repetition wording remains editorial-review-required.
- Added multi-sheet regression coverage including consolidated-sheet exclusion and exact whitespace preservation.
- Added CSV groupName header recognition and JSON staging size alignment to 10 MiB.
- No Gradle tests, CI, APK build, device import, workbook edit, or content merge has been completed yet. See issue #4.


## 0.3.0-dev — 2026-12-06 (import and Quran source batch; validation pending)
- Added content-signature and text-based detection for JSON/CSV/XLSX when Android document providers return generic MIME types or incomplete filenames.
- Moved selected-file reading, parsing, package decoding and DRAFT repository staging to the IO dispatcher.
- Preserved the import size bound and DRAFT-only staging; approved content is not silently replaced.
- Added persistent local ayah reflection model/repository and Quran reader write/edit/delete UI.
- Added sequential Quran wird slice generation with correct wrap-around and explicit exact-location lookup.
- Added unit and instrumentation test sources for the new paths.
- No Gradle tests, lint, CI, APK build, emulator run or physical-device acceptance has been performed for this batch. Reflection storage is currently unencrypted and excluded from cloud-sync scope.


### Follow-up hardening — 2026-12-06
- Tightened sequential Quran corpus index validation and added a gap regression test.
- Prevented import detection from treating unsupported semicolon-delimited text as comma-separated CSV.
- Validation remains pending; no build or device test.


### 2026-12-06 — CSV repetition integrity follow-up
- Imported non-numeric repetition wording is retained verbatim and marked `EDITORIAL_REVIEW_REQUIRED` with `defaultCount = null`; no numeric repetition is invented.
- Arabic-Indic and Eastern Arabic-Indic digits are normalized for numeric parsing while original source text is retained.
- Regression coverage added for both cases. Test execution remains pending; workflow is manual-only and was not dispatched to avoid producing an APK.
- Source: `ddbb818b80bab545fc685ddc3a669bf45d1844bc`; tests: `2530a7b55c882b259271db0c0b4a08bd6ad92b4a`.
- Version/build unchanged: `0.3.0-dev / 10`.


### 2026-12-06 — Import and Quran boundary regression expansion
- Added CSV regression coverage for Eastern Arabic-Indic digits (۰–۹) and for ambiguous repetition wording accompanied by explicit selectable numeric alternatives; source wording must remain intact.
- Added Quran wird tests for sequential Surah transitions, exact corpus-end behavior versus wrap-around, and invalid range rejection.
- These are test-source additions only. Tests have not been executed; no APK/build was generated and no device acceptance is claimed.
- Test commits: `74f31ca9cb0ee0c2b64ea1a43a461fb1b38add37` and `2c59bea6c68ff10bc0155e8f69d3529d8de4c843`.
- Version/build unchanged: `0.3.0-dev / 10`.


### 2026-12-06 — Settings Studio persistence coverage
- Added an Android instrumentation test covering round-trip persistence of Home appearance settings: custom palette, card style/opacity, illustrated icons, typography, image-library URIs and selection, crop position/fit, overlay, Home theme, and per-card overrides.
- This expands test coverage only; instrumentation has not been executed. Existing settings storage and legacy keys were not changed.
- Test commit: `56147c89b0211a5594679a8a4e5a340a2c709673`. Version/build unchanged: `0.3.0-dev / 10`.


## 0.3.0-dev — 2026-12-06 (Adhan diagnostics)
- Added safe Android log diagnostics when the prayer alarm receiver cannot launch the Adhan playback foreground service; selected audio content URIs are not written to logs.
- Added diagnostics for foreground-service initialization, denied audio focus, MediaPlayer preparation/start failures, and playback error callbacks.
- No behavior or permission expansion is claimed. Device delivery and playback remain unverified.
- Tests/build not run for this change; no APK produced. Version/build remain 0.3.0-dev / 10.


## 0.3.0-dev — 2026-12-06 (Quran daily-plan navigation)
- Added a strict resolver for daily-plan Quran targets: Surah, Juz, Hizb, and page ranges, using the installed verified offline Quran corpus and its Madinah page metadata.
- Daily-plan Quran actions now open the reader at the resolved starting page; the reader stores that page using its existing last-read position preference.
- Added JVM test source for target lookup, Arabic-Indic digits, and invalid/missing targets. Tests have not been executed.
- Per-task read-range progress/completion synchronization remains future work. No APK built; version/build remain 0.3.0-dev / 10.


### 2026-12-06 — Quran task range resolution
- Quran daily-plan target resolution now exposes the full page interval for Surah, Juz, Hizb, and explicit page-range targets, derived from the installed Quran corpus.
- Kept the existing start-page entry point for reader navigation compatibility; added tests for complete ranges and invalid targets.
- Tests remain unexecuted; no build/APK generated. Version/build remain `0.3.0-dev / 10`.


### 2026-12-06 — Quran daily-plan page progress
- Added date- and task-specific persistence of distinct Quran pages opened within the task's resolved page interval.
- Quran reader page navigation updates the matching daily-plan task. The plan displays opened-page progress and marks the task complete only after all pages in its range have been opened; weekly history uses the same progress.
- This measures page visits, not verified reading. Tests are authored but not run; no APK built. Version/build remain `0.3.0-dev / 10`.

- Added an Android instrumentation test source for persistence/reload of Quran task page progress; it preserves pre-existing device data. Not executed yet.


### 2026-12-06 — Quran reader navigation correction
- Returning from a Quran task now restores the originating Daily Plan so the just-recorded page progress is visible; standalone Quran reader sessions still return Home.
- Bottom-navigation destination changes clear any active Quran task context to prevent stale task/date/range state from leaking into later reader sessions.
- Source commits: `00d65d3dc4c787eab4ecd97e04b7b24386941042`, `8e94758856e1004dfe9eb4bd25e572c063ce47a7`.
- Tests/lint/build/device validation remain pending. Version/build unchanged: `0.3.0-dev / 10`; no APK generated.


### 2026-12-06 — Quran progress data integrity
- Corrupt Quran task-progress storage now raises a visible read error instead of being silently interpreted as an empty map.
- Page recording refuses to write when the existing progress payload is malformed, preserving the original bytes for recovery.
- Added an Android instrumentation regression test for corruption detection and non-overwrite behavior; not executed.
- Corrected Daily Plan progress initialization order. Version/build unchanged: `0.3.0-dev / 10`; no APK generated.

### 2026-12-06 — XLSX partial-import safety
- Malformed or missing eligible worksheets now fail the complete workbook import with a sheet-specific error instead of being silently skipped in multi-sheet workbooks.
- Added a regression test source proving a valid category plus malformed category cannot produce a seemingly successful partial DRAFT package.
- Test execution and Android SAF/device validation remain pending. No APK generated; version/build unchanged: `0.3.0-dev / 10`.

### 2026-12-06 — Content package storage integrity
- Corrupt/unreadable staged and current package files now raise an explicit integrity error instead of appearing missing. Staging, draft activation, approval, and rollback can no longer silently replace an unreadable package.
- Added instrumentation test source for staged/current file preservation. Tests not executed; issue #13 remains open pending validation. No APK generated; version/build unchanged: `0.3.0-dev / 10`.

### 2026-12-06 — Strict UTF-8 file decoding
- CSV and JSON files selected through Android's document picker are now decoded with strict UTF-8 validation; malformed byte sequences fail rather than silently corrupting Arabic text.
- UTF-8 BOM is explicitly handled before parsing. Unit test source covers Arabic diacritics, malformed bytes, and BOM.
- Tests and Android SAF/device validation remain pending. Version/build unchanged: `0.3.0-dev / 10`; no APK generated.

### 2026-12-06 — CSV parser structural validation
- CSV parsing now rejects quotes embedded in unquoted fields and non-whitespace text after a closing quote, preventing malformed rows from silently shifting columns.
- Escaped quotes and multiline quoted dhikr text remain supported; added regression test source for both malformed and multiline cases.
- Tests not executed; Android SAF and real Excel/LibreOffice files remain to be validated. Version/build unchanged: `0.3.0-dev / 10`; no APK generated.

### 2026-12-06 — Daily Plan data preservation
- Malformed saved plans now raise a visible read error instead of becoming an empty list. Normal saves validate the existing payload and refuse to overwrite corrupt data.
- Weekly history visibly flags unreadable days rather than silently presenting them as zero activity. Copy and completion paths use guarded reads.
- Added instrumentation regression source for corruption detection and preservation of the original raw preference value after a rejected save; not executed.
- Explicit recovery/export UX and test/device validation remain pending. No APK generated; version/build unchanged: `0.3.0-dev / 10`.


### 2026-12-06 — Debug evaluation build 10 verified
- GitHub Actions run `47706432584` succeeded: 188/188 JVM tests passed, Android instrumentation tests compiled, Debug lint and APK assembly passed, and APK signature/version metadata were verified.
- Emulator instrumentation execution was skipped on this push-triggered run. Lint reported 33 warnings and no errors.
- Generated Debug-only APK and ZIP for version `0.3.0-dev`, build `10`. APK SHA-256: `2baa11e440a308d19a4a51647947465f19dba0c7696118236e9070e5dc872e0d`.
- Subsequent source commits add visible content-store integrity errors and guarded Content Management reads; they are not included in this artifact and remain unvalidated.


### 2026-12-06 — Content revision user-state warning
- Content review diff now identifies removed placement IDs and warns that local progress, favorites, notes, and edits tied to those IDs are not automatically transferred to replacement IDs.
- Existing user-state records are kept outside content packages and are not automatically deleted. A safe identity migration policy remains open in issue #14; no heuristic migration is performed.
- Added after Build 10 and not yet validated in a new build.


## Prayer screen visual refinement — 2026-12-06
- User reported thick, distracting grey-blue frames around Prayer screen panels.
- Removed the outline from the next-prayer countdown card and the selected prayer-time row; removed the outline from expandable section headers.
- Disabled the shared glass border on every Prayer dashboard glass panel (setup, sun path, today's times, timetable, automation, qibla), preserving their surface fill, spacing, content, and accent highlight.
- Removed the outer outline from the Prayer Accountability card and cleaned its unused import.
- Source paths: `androidApp/src/main/java/ai/bfb/azkar/PrayerDashboardScreen.kt`, `androidApp/src/main/java/ai/bfb/azkar/PrayerAccountabilityPanel.kt`.
- This is a visual-only source change; not yet built or tested on emulator/device. Keep the app's selected theme colors and all Prayer functionality unchanged.

### Prayer screen visual refinement
- Replaced the outlined edit-prayer-settings action with a borderless text action using the existing accent color, reducing another prominent frame on the Prayer dashboard.
- Source commit: `294905ba40ef7c1af38a340f42fee6c70cbb15ff`. Not yet built or device-tested; version/build remain `0.3.0-dev / 10`.


### Prayer times row de-cluttering — 2026-12-07
- Non-selected prayer-time rows now use a transparent background instead of drawing a second nested panel inside the main times card; the upcoming prayer retains its soft accent highlight.
- Source commit: `df8e07b207985dd94ac53fd791a5f14847885db6`.
- Visual-only; not yet built, linted, or device-tested. Version/build remain `0.3.0-dev / 10`.


### V11 source + matrix membership support — 2026-12-07
- Added the V11 source JSON to Android assets and extended the importer to its `master_items` / `total_unique_items` `by_sheet` format.
- Added in-app matrix editing with checkbox membership updates and new DRAFT revisions.
- Appends only; no build or device validation has been performed. Version/build remain 0.3.0-dev / 10.


## 2026-12-07 — V11 content source

- The latest Dropbox upload `موسوعة_الأذكار_الشاملة_V11.json` is the sole bundled encyclopedia source: `androidApp/src/main/assets/content/azkar-encyclopedia-v11.source.json`.
- The uploaded V11 records, sheets, and `by_sheet` mapping are structurally identical to the previously reviewed V10_2 dataset; only the title was normalized to V11. 291 unique source records; the importer excludes the one technical app-feature record, leaving 290 dhikr records.
- No V10/V10_2/235-item legacy JSON assets are used by the app.
- Validation and Debug APK build are pending CI; do not label a build as successful before the workflow finishes.


## 2026-12-08 — Prayer experience planning
- Added `docs/PRAYER_MASTER_EXECUTION_PROMPT.md` with research-backed product strategy, detailed execution phases and acceptance criteria.
- Expanded prayer bundle requirements to include Fard outcome states, congregation/first-jama'ah, rawatib, Adhan response, dua after Adhan, post-prayer adhkar, Qiyam, Shaf/Witr and separate analytics.
- Recorded the separate Dhikr plan navigation defect in Issue #24.
- No app code or APK changed in this planning batch.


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


### Prayer automation reliability — 2026-12-08
- Added a foreground retry for quiet-mode restoration when DND policy access was unavailable at the original restore alarm.
- Preserved the manual-DND guard so the app does not overwrite a newer user-selected interruption filter.
- Validation pending: no tests, lint, APK build, or device checks were run.


### Prayer setup — IANA time-zone selection (2026-12-08)
- Added a searchable list of valid IANA time-zone IDs to the prayer setup dialog; manual entry remains available and save-time validation is retained.
- No build or tests were run.


### Prayer automation recovery — 2026-12-08
- Preserved active quiet-mode restoration alarms even when prayer-time settings are unavailable.
- Added expired quiet-mode reconciliation during boot, time/time-zone changes, package replacement, and exact-alarm permission-state events.
- Validation remains pending; no build or tests were run.


## 2026-12-08 — Prayer branch verification checkpoint

- Corrected the final `MainActivity` callback wiring and removed the duplicated `onOpenPrayerAccountability` argument. Latest source commit: `145ca9ee0edd400c1fb63d705cd95f1fef087b52`.
- GitHub Actions run `47995164087` completed successfully against the PR merge preview (`08eeb12c515a53fd0708077f71d43825abf02f42`): `testDebugUnitTest`, `compileDebugAndroidTestKotlin`, `lintDebug`, and `assembleDebug` all succeeded.
- Unit test report: 238 tests, 0 failures, 0 ignored. Lint completed with non-fatal warnings, including dependency-update notices, target SDK guidance, and redundant SDK checks.
- Produced and verified Debug APK `Azkar_v0.3.0-dev_build10_debug.apk`; package ID `ai.bfb.azkar.debug`; version `0.3.0-dev`; versionCode 10; APK SHA-256 `055f5d1a406365b60c945cd0ae2b668e2700d52932af59c60193af1b9de1fc6c`. APK signature verification passed with the Android Debug certificate using APK Signature Scheme v2.
- A versioned Debug ZIP package and build metadata/checksum artifact were also generated. No Release APK was produced.
- This is CI acceptance only: no physical-device validation has been performed. PR #28 remains open and unmerged because per-prayer iqama modes, complete prayer bundles, saved/global location workflows, and the licensed Adhan catalogue remain outstanding.
- Version/build remain unchanged. Do not treat the Debug artifact as a production release.


## 2026-12-08 — Prayer, Adhan, and accountability follow-up

- Added per-prayer iqama reminders with independent disabled / delay-after-Adhan / fixed-local-time modes and one-time migration from the previous global preference.
- Corrected iqama scheduling so it does not depend on the general prayer-notification or smart-silent selections; notification content now reflects the selected per-prayer mode.
- Hardened invalid stored fixed-time recovery.
- Prayer accountability now records Adhan response, dua after Adhan, first-jamaah goal separately from the jamaah outcome, and post-prayer adhkar completion. The post-prayer adhkar action opens the canonical V11 bundle for that prayer.
- Added separate summary counters and unit / persistence round-trip coverage for the new fields.
- Adhan playback releases an existing audio-focus request before replacing active playback.
- CI run `48002542275` passed on PR head `d900165eb33a9de4100af15dbfd296b0f0d2ecca`: 245 unit tests passed, 0 failed, 0 ignored; debug instrumentation Kotlin compilation, lint, APK assembly, signing verification, and packaging all succeeded.
- APK SHA-256: `86120ed96e04f2675c2349ba172d13e6ade96b8d70e683cee9e76dff2288511a`; version `0.3.0-dev`, build 10, package `ai.bfb.azkar.debug`.
- The CI APK is still signed with a temporary runner Debug certificate because `AZKAR_DEBUG_KEYSTORE_BASE64` has not yet been configured. It is not guaranteed to install as an update over the previous Debug APK. See `docs/DEBUG_SIGNING_SETUP.md`. No Release build or physical-device validation is claimed.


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


## 2026-12-08 — Adhkar Experience Redesign workstream
- Recorded approved decisions: in-app + opt-in external bubble, gesture + visible Adhkar drawer control, and Show All + sequential Undo + durable history.
- Added master execution prompt, product/technical specification, and phased roadmap under docs/ADHKAR_EXPERIENCE_REDESIGN_*.
- Added the first visibility-history implementation slice: domain operations and inverse undo commands, versioned SharedPreferences repository, and unit-test source.
- Audited current drawer scope and visibility state: drawer is currently rooted at app-level and contains links to non-Adhkar destinations; completion Undo stack is in-memory; manual trash remains a separate store.
- Tests/build have not been run for this branch head. The visibility history is not yet connected to UI actions. No APK produced.

- Wired durable visibility history into Adhkar: hide operations and Show All are recorded; Show All is scoped to the active collection/subgroup; sequential Undo restores the exact previous hidden/dismissed channel state; added chronological history dialog.
- Preserved hidden completed/dismissed items across group switches and Home navigation; restoration is explicit through Show All/Undo. Immediate completion Undo remains.
- Restricted the Adhkar drawer gesture and menu trigger to the Adhkar browsing route and close it when navigating away.
- Local Kotlin domain smoke test passed; Android Gradle/JUnit, lint, Compose build and APK remain unverified.

- Drawer now has a compact 340dp maximum width and expandable subgroup accordions containing nested dhikr entries; selecting an entry opens its subgroup and scrolls to that dhikr.
- Visibility operations now retain their original daily scope, preventing an old-day Undo from hiding or revealing items in today's list. Duplicate membership across legacy visibility channels is normalized safely.

- Refined the drawer to contain Adhkar navigation and Adhkar tools only; app-wide destinations no longer appear as drawer items. Category markers now use semantic vector icons.
- Added long-press drag handles for group and dhikr ordering. Subgroup order now has an independent key and preserves unrelated/hidden placement slots when saving.

- Improved shared top bar hierarchy: 56dp height, clearer 12sp count subtitles, and a refined accent-backed four-action menu trigger.
- Added app-wide System / 12-hour / 24-hour display preference for prayer times, Home, daily plan and Settings preview; stored alarm instants and scheduling logic are unchanged.
- Expanded glass, Home card, per-card and image-overlay opacity controls to 0–100%.
- Added a visual gradient color picker for global and Home appearance colors, with advanced HEX entry optional and debounced updates.
- Added unit-test source for time-format selection and opacity boundaries; not yet executed by Gradle.


## 2026-12-08 — Adhkar UX requirements and domain contract
- Added approved requirements for the iridescent bubble's expanded/dismissed/docked interaction, complete appearance and schedule controls, both-edge curtain gestures and settings, editable group labels, drag/drop ordering, and automatic hidden-item restoration policies.
- Added typed domain contracts and pure tests for bubble interaction state, curtain preferences and hidden-item restoration triggers.
- UI integration, persistence, Android overlay, schedule delivery, tests, build and device validation remain pending.


## 2026-12-08 — Adhkar preference persistence and Restore All
- Added an isolated SharedPreferences repository for bubble, curtain and hidden-item restoration preferences.
- Added long-press on the existing Undo control to restore all known hidden adhkar through a durable SHOW_ALL visibility-history event; normal tap remains one-step Undo.
- Added JVM and Android instrumentation test source. Execution and Android build validation are pending.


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


### Verification note — 2026-12-08
- Source audit confirms drag handles currently implement threshold-based row swaps, while group/category/custom-group ordering still includes step controls. These are not accepted as the requested true drag-and-drop workflow; implementation remains open.
- Added dedicated drag/drop, bubble, curtain and exact-head validation scenarios to `docs/TEST_PLAN.md`.
- No code change, Gradle test, compile, lint, APK, or device validation is claimed for this documentation-only audit.

## 2026-12-08 — Custom group drag/drop
- Added long-press free-position drag/drop for custom-group members in the group editor, using stable IDs and staged ordering saved on group confirmation.
- Added long-press free-position drag/drop for custom groups in Settings, persisting order through the existing repository. Retained raise/lower controls as fallback.
- The batch-selection custom-group list still has step-based controls; it is not yet upgraded.
- No Gradle tests, compile, lint, CI, APK or device verification is claimed for these source edits.

## 2026-12-08
- Added side-curtain subgroup reordering using the same persisted per-category subgroup order as the browse screen.
- Added drag/drop ordering to custom groups inside the multi-group selection dialog, retaining selection/edit/delete and step-order fallback actions.
- Commits: `09c47b698ae87419fb5d74e53825ab816ab99033`, `16257f0283149cb14d0658d0f5d95362da6fee68`; roadmap documentation: `caf85e5814c92760bc3f24fee487c76eb1c1dcce`.
- Not yet build- or device-validated. No APK or CI success is claimed.


## 2026-12-08 — Drag gesture refinement
- Rechecked existing drag/drop coverage before editing; did not duplicate already implemented dhikr/category/subgroup/custom-group reorder surfaces.
- Improved the shared free-position drag anchor using the finger's offset within the drag handle.
- Added edge auto-scroll with repeated visible-target resolution while the pointer is near the list viewport boundary.
- Kept persistence on successful drop only; cancellation clears transient highlighting without saving.
- Still pending: insertion-line cue, pointer/scroll tests, compile, lint, CI, APK and device validation.
- Commits: `701a62b`, `eda6137`.


## 2026-12-08 — Reorder insertion feedback
- Added a clear top-edge insertion line to the active drop target for dhikr cards, browse categories/subgroups, custom-group members and custom-group lists.
- Retained the target outline as secondary feedback; no persistence occurs until a valid drop.
- Commits: `36406bf`, `f852f5c`.
- Side-curtain reorder still uses threshold movement; no build or device validation is claimed.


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


## 2026-12-09 — Bubble + curtain coordination

- Ported the Android outside-app bubble implementation onto current main and combined it with both curtain disabled-state hamburger guards. The bubble lifecycle/synchronization remains intact, and both explicit curtain entry points now honor the curtain master switch and hamburger visibility setting.
- Source PR branches #47 and #50 remain untouched. No APK/Release generated; physical-device QA remains pending.

## 2026-12-09 — Bubble/curtain static review fixes

- Corrected external-bubble duration semantics: the visibility timer now starts when the app goes to background and is cancelled while Azkar is foreground, so keeping the app open no longer consumes the external display duration.
- Made the notification Stop action durable by persisting `showOutsideApp=false`; later lifecycle synchronization cannot silently restart the bubble.
- Applied the configured external-bubble motion and haptic preferences to the Android overlay.
- Removed UI controls that were not connected to runtime behavior (lock-screen request, scheduled triggers/quiet hours, and curtain reduced-motion). Existing stored fields are retained for backward compatibility; the UI now explains deferred platform/scheduler behavior.
- Static review only; exact-head CI and physical-device QA are pending. No APK/Release generated.
- Further hardening: explicit left/right edge-only gesture detection now replaces the broad Material drawer swipe recognizer; activity rotation no longer emits a false background transition; bubble sync re-reads durable preferences so stale Compose state cannot undo notification Stop.


## 2026-12-09 — Curtain gesture interception fix

- Tightened edge-only curtain detection so a gesture must begin on an enabled physical edge before horizontal touch slop is claimed. Horizontal swipes that begin inside the adhkar content are no longer intercepted by the curtain recognizer, preserving card-level swipe/dismiss interactions.
- The drawer's broad framework swipe recognizer remains disabled; explicit left/right edge settings and both hamburger guards remain in force.
- Source commit: `0705e9deedd5c37582ab8beaea38cd59b7f97ef5`. Exact-head CI must validate the Compose gesture API; physical touch QA remains required. No APK/Release generated.


## 2026-12-09 — Bubble settings state reconciliation

- Added a lifecycle-safe SharedPreferences listener to the bubble/curtain settings section. When the persistent notification disables the outside-app bubble, the still-composed settings screen now reloads the durable preference and reflects the OFF state on return instead of displaying stale ON state.
- The listener refreshes the additive experience preferences and unregisters when the settings section leaves composition.
- Source commit: `597be291047acb6a66778f7719ebd23dbf558f81`. Exact-head CI pending; no APK/Release generated.


## 2026-12-09 — Bubble service process-recreation recovery

- Promote the overlay service to foreground immediately after validating activation and overlay permission, before dispatching notification Restore or lifecycle actions. This covers a notification action that recreates the service after process reclamation.
- A newly created service now starts with `appForeground=false`; normal activity synchronization explicitly supplies the foreground state. This lets notification Restore work when the app process was reclaimed while the app was not active, instead of incorrectly treating a new service as foreground and suppressing the bubble.
- Commits: `1084a3cff86507f5e4e62d449da4f88b25855c8d`, `8db9a2cc33ee50f1b2daf08c6b69c49e53a51e34`. Exact-head CI pending; no APK/Release.
Quran metadata provenance audit
- Added a source audit distinguishing Tanzil Quran text from Tanzil metadata v1.0 used for page/juz/hizb-quarter boundaries.
- Recorded that structural coverage tests do not prove page-for-page equivalence with a specific King Fahd Complex Madinah Mushaf edition.
- Added the independent reference artifact, out-of-band checksum, 6,236-ayah comparison, fixtures, and device acceptance as explicit open gates.
- Documentation-only change; no app code, Quran text, APK, version/build, or package identity changed.

- Follow-up research identified a KFGQPC-derived Hafs page comparator with explicit provenance and documented limitations; recorded its source hashes and separate Juz caveats in the Quran metadata audit. No runtime or Quran data changes.


### 2026-12-09 — Quran page metadata comparison
- Compared all 6,236 Hafs ayah starts against a pinned Tanzil metadata v1.0 mirror and the quran-ws KFGQPC-derived Hafs page layer.
- Found 56 ayah-to-page assignment differences and 25 differing page boundary keys out of 604.
- Separated Juz evidence: two differences against the old quran-ws CSV layout, zero against its printed quarter grid; one of 240 rubuʿ boundaries differs (15:49 vs 15:50).
- Recorded exact repository commits/blob IDs and limitations in `docs/quran/QURAN_METADATA_PROVENANCE_AUDIT.md`. No Quran text, runtime data, app code, version/build, package identity, or APK changed.

- Added the full machine-readable comparison fixture at `docs/quran/fixtures/HAFS_TANZIL_VS_KFGQPC_COMPARISON_2026-12-09.json`, including all 56 ayah/page differences and 25 page-boundary differences; it is explicitly comparison-only, not adopted runtime data.

### 2026-12-09 — Tanzil metadata source pinning
- Inspected the live-source package builder: it fetches Tanzil metadata directly and does not currently pin its SHA-256.
- Found an independent 2026-11-03 download record (SHA-256 `8867c1d8…c5c7a`, 77,234 bytes); the pinned mirror used in the comparison computes to a different SHA-256 (`423afa57…12c4a9`, 77,211 bytes).
- Recorded the discrepancy and added a hard gate to rerun mapping comparison against the exact live bytes. Existing mapping counts remain explicitly mirror-to-mirror only until then.


### 2026-12-09 — verified Tanzil metadata snapshot comparison
- Recovered the 77,234-byte Tanzil metadata v1.0 snapshot from a public repository whose provenance names the official Tanzil URL; independently recomputed SHA-256 8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a, matching the 2026-11-03 acquisition record.
- Re-ran the complete 6,236-ayah comparison against those exact snapshot bytes: 56 page-assignment differences, 25 page-boundary differences, 2 Juz-start differences, and 1 rubuʿ boundary difference. Counts match the earlier mirror comparison.
- Clarified that this validates the recovered snapshot, not a direct live HTTP response from Tanzil in this run. The builder still lacks a checksum pin; fail-closed source pinning remains open.
- Documentation/fixture only; no app runtime data, Quran text, version/build, package identity, APK, or PR #31 files changed.


### Follow-up after PR #49 merge
- PR #49 has now merged into main. `scripts/build-quran-offline-package.py` verifies the reviewed Tanzil metadata SHA-256 and the CI workflow runs the source-pin regression tests. The earlier “builder lacks a checksum pin” statements above describe the pre-merge checkpoint only.


### 2026-12-09 — Quran ayah presentation guard refinement (PR #61)
- Confirmed the adhkar card in `MainActivity.kt` consumes `DhikrTextPresentation.displayContent`.
- Restricted brace cleanup after basmala separation to records carrying an explicit Quranic reference; added a regression test preserving literal braces when no Quran reference is present.
- No V11 source changes. Exact-head CI for the latest commit is not yet available; no build, APK, device QA, or merge is claimed.


## 2026-12-09 — Adopt Tanzil Hafs/Uthmani text source

- Documented Tanzil Uthmani v1.1 as the verbatim Hafs Quran text source, official XML download options, attribution/license requirements, and package-generation process.
- Recorded GitHub Actions run #1911 artifact `azkar-quran-offline-package-tanzil-v1.1` (308,457 bytes; about 301 KiB for the Actions artifact archive, not APK size) and its expiry/download route.
- Clarified that Tanzil metadata v1.0 is a separately pinned structural source; its current page map is not yet proven identical to an edition-specific KFGQPC 604-page reference.
- No Quran text, runtime code, default catalog URL, signing secrets, app version/build number, package ID, or APK was changed in this documentation update.
- Full report: `docs/quran/TANZIL_HAFS_TEXT_ADOPTION_2026-12-09.md`.

## 2026-12-09 — V11 first-migration data-preservation fix

- Removed destructive first-migration cleanup of staged/, approved/ and current.json from LocalContentPackageStore.
- Existing current content and every staged/approved batch are preserved. The authoritative V11 source is staged as an immutable revision and becomes current only when no current package exists; batch-ID collisions allocate a new revision.
- Added Android instrumentation regressions for preservation of existing current, staged and approved content, and for collision-free first-install revisions.
- Made Surah Al-Mulk duplicate fingerprint matching ignore both legacy braces and canonical Quranic ornaments, so the unified Quran wrapper format does not reintroduce Al-Mulk into adhkar.
- PR #55 synchronized against current main. Exact-head CI is running; no APK or device import is claimed.


## 2026-12-09 — Complete V11 Quran wrapper normalization

- Integrated unified Quranic presentation from PR #64 into the V11 workstream.
- Normalized 120 standalone Quranic records and 24 embedded Quranic quotations in six composite source records (IDs 190, 240, 252, 261, 262, 263), for 144 canonical wrapper pairs across 126 records.
- Kept the V11 source inventory at 291 master rows and verified all non-text fields unchanged. Only external delimiter characters changed; no Quran wording, diacritics, references, verse numbers, counts, benefits, or group memberships were edited.
- Added Android asset regression coverage for legacy-wrapper absence and canonical-pair count. No APK or physical-device validation is claimed.


## 2026-12-09 — Final PR #55 review refinements

- Fixed a Quran-presentation regression: unreferenced literal braces in ordinary adhkar are no longer classified or wrapped as Quranic text; legacy curly wrappers are normalized only with a parsed surah/ayah reference.
- Added tests for whole-string ordinary adhkar braces, including external non-Quran references.
- Clarified V11 final baseline as 288 records / 347 placements / 25 sections / 0 unclassified; earlier provisional counts are superseded.
- Removed the unused Release APK dispatch input; CI remains Debug-only for artifact generation.
- Exact-head CI run #48276518066 is pending; no merge or APK is claimed.


## 2026-12-09 — Synchronize Quran wrappers in V11 projections

- Applied the same Quran wrapper-only normalization to all 638 by_sheet item projections as to their master_items source bodies.
- Added a regression asserting exact projection-to-master text matches: 638 rows, zero unmatched, zero legacy wrappers, 313 canonical wrapper pairs in projections.
- No memberships, ordering, section titles, Arabic wording, diacritics, references, counts, benefits, or other non-text fields changed. Source blob SHA: `2d83b10d6f82bab92ed3ace96bf4e5f6e5d9a3ce`.


## 2026-12-09 — Quran.ws Mushaf foundation merged

- Merged PR #67 as `3ee1dd2fceeaa6e3980c4687937709ba1ae5e172`, adding the Quran.ws Hafs text adapter, pinned QVP Android renderer, Compose page host, guarded QVP page store, tests and provenance documentation.
- Exact-head CI #48318643211 passed Kotlin/unit tests, Android test-source compilation, lint and pinned 604-page archive validation. The APK job was skipped; no APK was built.
- PR #68 was closed as superseded after its stacked comparison became unsuitable. Clean-base PR #69 contains the six-file Madinah installer delta; compilation fixes and full 64-byte QVP header validation are included, with exact-head CI pending.
- The 604-page archive has been validated by CI on the runner, but the app does not yet download/install it, route Mushaf pages in the reader, or validate all 604 real word sidecars. No device acceptance or APK is claimed.


## 2026-12-09 — Secure Quran.ws Madinah installer merged

- Squash-merged PR #69 as `3f6eed072a3b8d550313da894328013fe778315b`.
- Exact-head CI #48324057139 passed pinned archive validation, JVM unit tests, Debug/Release Kotlin compilation, Android test-source compilation, and Debug/Release lint; stable Debug signing certificate verification passed.
- Inspected CI test reports: the real-release integration test reconciled all 604 Quran.ws word sidecars against Hafs page word identities successfully. Synthetic installer success and bad-publisher-digest rejection tests passed.
- Added a dedicated staged TAR.GZ installer with outer archive pinning, safe extraction, exact internal inventory/hash validation, full 604-page QVP1 header checks, and rollback-protected activation.
- Remaining work: signed `madinah_pages` catalog, dedicated downloader/worker/UI, reader routing and device acceptance. No APK was built; no app identity, version/build or signing key changed.


## 2026-12-10 — Mushaf pages delivery work (not a release)

- Consolidated reader and signed-catalog work in Draft PR #83: connect the installed Quran.ws QVP pages to the reader and publish the pinned `madinah_pages` catalog entry after full archive verification.
- PR #82 was closed as superseded after its reader change was copied into PR #83.
- Exact-head CI is pending; no merge, catalog publication, APK, or device acceptance is claimed.
- Version/build and Android signing identity remain unchanged.

## 2026-12-10 — Download Center catalog URL (not a release)

- Added the user-provided stable signed-catalog URL as the Download Center default, retaining the editable field and any previously saved custom URL.
- The URL currently returns 404 because the `quran-content` branch has not yet been published. No catalog is live and no APK was built.
- Exact-head CI remains pending; PR #83 is Draft and unmerged.


## 2026-12-10 — Quran catalog signing key rotation

- Merged PR #85; pinned a newly generated dedicated Ed25519 public key for signed Quran catalog verification and documented its fingerprint.
- Exact-head CI #2329 passed; APK build skipped. No app version/build or Android application-signing changes.
- Catalog publication remains pending manual Actions workflow dispatch with `publish_catalog=true`; the `quran-content` branch and signed catalog files are not yet present.



## 2026-12-10 — Quran catalog publication

- Published signed catalog version 1.2 to the `quran-content` branch using successful Actions run [#48434660875](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48434660875).
- Catalog includes Tanzil Uthmani v1.1 Hafs text and Quran.ws Madinah Hafs `data-v0.7.0` pages (604 pages); published artifacts include `catalog.json`, `catalog.json.sig`, `catalog.json.sha256` and the Tanzil ZIP.
- No APK was built by the publication workflow.

 
## 2026-12-10 — Bubble changes consolidated from PRs #84 and #86
- Created a fresh integration branch from current `main` (`f4f6138cda5ba8c3b36c31767f7cc5a32da88157`) and transferred the five Android source files containing the bubble reading-speed, palette/opacity, and external-service empty-text changes.
- Preserved the current-main Quran catalog public key and all unrelated main changes by transferring only the five intended source files.
- The 45-second default and 15–180-second rise-duration range remain; expanded reading pauses at the current animation progress and collapsing resumes movement.
- Palette selection and opacity are wired into the in-app chain renderer. Empty/transient external dhikr text no longer acts as a service-stop condition.
- Exact-head CI, Debug APK creation, and physical-device acceptance on phone/tablet remain pending. No merge or device success is claimed.

- Follow-up review: bubble opacity now affects the glass fill, border, shadow, and highlight without fading dhikr text or the collapse control; Lavender is selectable; JVM tests cover the rise-duration default and limits.


## 2026-12-10 — PR #88 curtain branch synchronized with #87
- Reconciled the shared bubble preference model, repository, settings selector and tests with the merged #87 behavior.
- Preserved the curtain's compact defaults (72% width / 18dp icons), reorder helper, and scoped drag/drop implementation.
- Synchronized documentation from current main before recording this continuation; exact-head CI and device acceptance remain pending. No APK built.


## 2026-12-10 — Daily Plan and prayer selective integration branch

- Ported the Daily Plan grouped routines, canonical progress/closure handling, session hide/undo, reminder recovery, prayer accountability reporting, and focused prayer follow-up from PR #80 onto a branch based on current main.
- Daily Plan prayer cards now pass the selected prayer to the accountability screen; the corresponding prayer branch opens expanded.
- Preserved current-main Quran reader routing and PR #88 curtain changes; skipped three stale curtain-overlap hunks from PR #80.
- Fixed the two synthetic timestamp fixtures that caused the previous PR #80 reminder-window tests to fail. Exact-head CI is pending; no APK or device test was performed.


## 2026-12-10 — Daily Plan / Prayer selective integration branch

- Ported selected Daily Plan reminder replay, grouped routine progress, closure snapshots, session visibility/undo and prayer accountability/automation changes from PR #80 onto a clean mainline integration branch.
- Added direct routing from each prayer task to its matching accountability row.
- Fixed two reminder-window test fixtures that previously generated negative timestamps; production guards remain unchanged.
- Preserved the current Quran reader/Mushaf path and excluded unrelated PR #80 publisher/workflow changes.
- Pending exact-head CI and review. Not merged; no APK or device test.

## 2026-12-11 — Clean rebuild V1 content contract audit
- Added a baseline audit of V1 content models, codec, validator, JSON Schema, JSON/XLSX importers, selected-record export, custom-group storage, and personalization persistence.
- Recorded compatibility boundaries, legacy user-data keys, and the distinction between selected-record export and lossless package backup.
- Documentation-only on the isolated rebuild branch; no app source, build, CI, APK, or device behavior changed.


## 2026-12-11 — Clean rebuild quality gate
- Added mandatory Architecture & Optimization Standard covering architecture, performance, memory, CPU/battery, storage, sync/offline, security, reliability, accessibility, RTL/LTR, compatibility and maintainability.
- Added the standard to the rebuild roadmap, protocol, task tracker and project state.
- No application source or runtime behavior changed; no build/test/CI/APK/device check was run.


## 2026-12-11 — First executable clean-rebuild migration
- Added Kotlin/JVM `:core-domain` and extracted V1 content models, codec and strict validator from the Android app source set.
- Moved pure model and validator tests; kept the V11 importer/asset integration test in the app module.
- Preserved V1 package names and JSON contract; Android app now depends on the new module.
- Opened Draft PR #124. Exact-head CI run `48831295922` queued/in progress; no success claim, APK, or Release output.


## 2026-12-11 — Latest prayer dashboard integration
- Integrated the latest reviewed prayer dashboard optimization/refactor chain (#99 → #110 → #111 → #112) into clean rebuild.
- Separated one-second countdown rendering from the parent dashboard's aligned 15-second refresh; retained midnight/date mismatch protection.
- Extracted prayer-time resolver and expandable header; added refresh-policy regression tests.
- Preserved the clean-rebuild nullable-coordinate compile fix. Prayer settings persistence, calculation rules and preference keys were not intentionally changed.
- Exact-head CI run [48841446040](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48841446040) passed Kotlin/tests/lint/Quran-source validation and stable Debug-keystore verification. Debug APK job was skipped; no APK was built.
- PR #124 remains Draft/open; main unchanged; device acceptance pending.


## Quran ayah contracts — selective domain migration (2026-12-11)
- Moved `QuranAyahReflection.kt` and `QuranWordMeaning.kt` with their existing JVM unit tests into `:core-domain`.
- Both production/test pairs were SHA-identical to immutable `main@189c471dcf6932bc8c57a896dddc6657093b8651` before transfer; package names and APIs remain unchanged.
- Kept `SharedPreferencesQuranAyahReflectionRepository`, Android reader/rendering, and persistence untouched in `:androidApp`.
- No Quran text, translation, license metadata, bookmarks, reflections, settings, or user data were changed.
- Exact-head CI is required before accepting the migration; no APK or Release artifact is produced.


## Quran offline package model and validation tests (2026-12-11)
- Moved `QuranOfflinePackage.kt` and its existing `QuranOfflinePackageTest.kt` into `:core-domain` without content changes; both source files were SHA-identical to immutable `main` before transfer.
- The package contract now sits beside the already-migrated Quran package manifest/ayah models and Quran word-meaning/share contracts. It validates full 114-surah/6,236-ayah distribution, all 604 Madinah pages, 30 Juz, 240 Hizb quarters, exact word offsets, Tajweed ranges and licensed translation coverage.
- Android Quran package installation/storage, readers, renderers and persisted user settings remain in `:androidApp`; no installed Quran data or user state was modified.
- Exact-head CI for this additional migration is pending; no APK or Release artifact is produced.


## Azkar count rules and Hijri occasion domain migration (2026-12-11)

| Source group | Origin | Technical/integration review | Disposition | Evidence |
|---|---|---|---|---|
| Ijtihadi count rule engine + 13 unit tests | PR #103 head 810cdc0c17d3d1bbddc9a94e7254c6b64accde97 | Pure Kotlin/JVM; precedence is placement override > most-specific matching rule > explicit legacy source-file ijtihadi count > source count; matching uses immutable source count; disabled rules ignored; conflicting equal-scope rules rejected. No Android imports. | MIGRATED to core-domain; app persistence/UI remain Android-owned. | Source copied from reviewed latest PR; exact-head CI pending. |
| Hijri occasion matcher/resolver + tests | PR #103 head 810cdc0c17d3d1bbddc9a94e7254c6b64accde97 | Pure Kotlin/JVM; explicit structured triggers only (no free-text guessing); uses existing IslamicCalendarEngine and content trigger contracts; bounded 1..366 day window and -2..+2 offset. | MIGRATED to core-domain; Android occasion screen and preferences remain app-owned. | Source copied from reviewed latest PR; exact-head CI pending. |

Current prepared core-domain inventory: 39 production Kotlin files + 38 Kotlin test files. This is a file count, not a feature-completion percentage. No user records, repetition progress, personalization keys, app identity, version, signing configuration, or APK outputs were changed.


## Hijri occasion trigger dependency repair (2026-12-11)
- CI run `48854930233` identified a missing structured trigger contract after selective migration of the occasion matcher/resolver.
- Added `HijriOccasionTrigger.kt` to `:core-domain`, preserving its existing package and JSON contract; exact-head CI must confirm compilation and regression tests.
- No APK/Release artifact was produced; no merge or main-branch changes.


## V1 occasion-trigger contract verification — 2026-12-11

- Exact-head workflow run [48858276681](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48858276681) passed: Quran catalog/signing tests, Quran.ws QVP release verification, Tanzil offline package validation, unit tests, Android test compilation, Debug/Release Kotlin compilation, and Debug/Release Lint.
- Stable Debug keystore certificate verification passed. The Debug APK job was skipped as intended; no APK or Release artifact was produced.
- Added an explicit ContentPackageJsonCodec round-trip test for structured Hijri occasion triggers and aligned the V1 JSON Schema with the validator's existing null-as-empty compatibility behavior.
- The schema/test follow-up is isolated on work/content-v1-codec-contract-2026-12-11; it requires its own exact-head CI before acceptance.


## Dhikr placement domain hardening — staging (2026-12-11)

- Added a source-owned two-level taxonomy model that supports empty sections/subgroups and validates unique IDs, parent types, and sibling ordering.
- Rebuilt placement move/copy operations to resolve destination names from taxonomy, validate section/subgroup ownership, reject duplicate destination membership, preserve placement IDs on move, and create new IDs on copy.
- Re-numbering now sorts by stored position with original list index as a stable tie-breaker.
- Added domain tests for empty groups, hierarchy validation, subgroup-local positions, source renumbering, identity/count preservation, duplicate rejection, and legacy unsectioned placements.
- This work is isolated on work/dhikr-placement-domain-2026-12-11; exact-head CI is pending. No app adapter, user-group storage, or persisted user data has been changed.


## Hierarchical dhikr management — domain and storage staging (2026-12-11)

- Added a separate user-owned two-level group tree with empty roots/subgroups, stable IDs, sibling ordering, rename, subgroup reparenting, membership add/remove/move, and explicit subtree deletion.
- Added a strict versioned V2 JSON codec and an in-memory, lossless mapping from legacy CustomDhikrGroup records that preserves IDs, member order, timestamps, descriptions, colors, and group order.
- Added a SharedPreferences adapter using custom_dhikr_groups_v2 as canonical storage while retaining custom_dhikr_groups_v1 as a flattened downgrade-compatibility projection. Corrupt V2 is surfaced and never silently replaced by V1.
- Added Android storage tests for V1 read compatibility, V2 round-trip, flattened V1 projection, and corrupt-V2 safety.
- This work remains on work/dhikr-placement-domain-2026-12-11 pending exact-head CI. No existing V1 key was cleared and no device data was touched.


## 2026-12-11 — Hierarchical dhikr downgrade-conflict protection
- Exact-head CI run 48862715096 passed the Kotlin/tests/Android test compilation/Lint and Quran source checks; stable Debug-keystore verification passed. APK job skipped; no APK/Release output.
- Added an atomic SHA-256 fingerprint for the V1 compatibility projection alongside V2/V1 saves.
- V2 loading now rejects changed, missing, or un-fingerprinted V1 compatibility data rather than silently losing edits made by an older app version. Corrupt V2 remains fail-closed.
- Added Android regression coverage. This source change awaits its own exact-head CI; device preferences remain untouched and no UI/DI wiring is claimed.


## 2026-12-11 — User-group management command layer
- Added a platform-neutral controller facade that loads, validates, applies and persists hierarchical user-group commands through the V2 repository contract.
- Added tests for hierarchy, membership, stable IDs, reordering, subgroup moves, explicit subtree deletion and failed-command atomicity.
- UI remains on V1 until both existing MainActivity call paths can be migrated together; this avoids a mixed-version write conflict. Exact-head CI pending.


### 2026-12-11 — hierarchical user-group controller verification
- Exact-head CI run 48878583446 passed for commit 41d7f2c6cd7169e114b12af148fb4b9c882cb08f.
- Debug keystore verification passed; Debug APK build remained skipped. No APK or Release artifact.
- Audited the two remaining V1-backed MainActivity group-management flows; coordinated UI conversion is the next batch.


## 2026-12-12 — Approved single-owner feature architecture
- Approved centralizing user-group management in Settings → Dhikr Management, with lightweight selector/counter shortcuts instead of duplicated editors or mutation logic.
- Recorded lazy destination loading, one V2 repository/controller, stable IDs, targeted updates, lazy lists, RTL/accessibility and device profiling as implementation constraints.
- Decision only; both V1-backed UI flows are not yet converted. No device data, APK, Release, merge or main branch changed.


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

 
## 2026-12-12 — V2 management, Debug CI and Quran/Prayer audit

- Integrated hierarchical user-group management into Settings and converted batch selection to read-only V2 tree selection; no legacy V1 custom-group repository/selection references remain in MainActivity.
- Exact-head CI run [48954485235](https://github.com/Mohammedazizhedia/Azkar/actions/runs/48954485235) passed verification and produced the update-compatible Debug artifact.
- Confirmed signed Quran catalog v1.2 lists Tanzil Hafs Uthmani v1.1 and Quran.ws Madinah Hafs pages data-v0.7.0; QuranReaderScreen is wired to the Download Center and WorkManager workers.
- Runtime gaps: unmetered-only is default, primary text worker has redirects disabled, and failure UI lacks detailed worker diagnostics. No device download success is claimed.
- Prayer dashboard has countdown refresh/rollover improvements but not the larger visible layout redesign. Device acceptance remains open.

 
## 2026-12-12 — User-reported Quran update-path finding

- User confirmed both Quran packages download successfully after a clean install, while they did not download after updating the previous installation.
- Investigation priority changed from general download/source availability to preserving and reconciling download/install state across app updates. Root cause remains unconfirmed; no update-in-place fix is claimed.

## Quran download retry recovery (2026-12-12)

- Added an explicit restart path for persisted queued/blocked Quran download work after app updates.
- Explicit restart replaces the old unique WorkManager request; active RUNNING work remains protected from replacement.
- Added unit tests for queued/blocked/running/terminal state classification. CI and device acceptance are pending; no fix is claimed as device-verified.

## Quran retry safety and prayer card compaction (2026-12-12)

- Corrected the Quran restart helper import found by CI.
- Normal download requests retain WorkManager KEEP behavior; only an explicit restart of a queued/blocked request uses REPLACE.
- Compacted the next-prayer countdown card's spacing and typography without altering prayer calculations or scheduling. Full visual acceptance and latest CI are pending.


## 2026-12-12 — Latest Debug build and prayer timetable deduplication

- Latest workflow #2761 passed on commit `aae23295cc7182cf20e78b07e4257d8452204ed4`; the update-compatible Debug APK was built, identity/version/signature-verified and uploaded as `azkar-debug-apk-2761`.
- Settings now delegates prayer schedule construction to the same `prayerTimesFor` resolver used by the prayer dashboard, removing a second calculation/manual-time implementation.
- Added resolver tests for manual and calculated schedules, including minute adjustments.
- Follow-up exact-head CI is pending; the earlier green build does not cover these newer changes. No Release APK, device acceptance or prayer-feature completion is claimed.


## 2026-12-12 — Prayer automation domain separation

- Moved pure prayer automation models and scheduling predicates into `:core-domain`; moved their JVM tests with them.
- Kept Android-specific persistence, alarm scheduling, receivers, notifications and DND in the Android module.
- No user-facing behavior or stored preference keys were intentionally changed. Exact-head validation pending; no APK built.

## 2026-12-12 — Prayer automation exact-head validation

- Workflow #2766 passed on commit `3db1cf0`, validating the pure prayer automation domain extraction and Android integration. It uploaded `azkar-debug-apk-2766`; this APK predates the latest branch head.
- Workflow #2769 passed on current branch head `8597a44` for Kotlin, unit tests, Android test compilation, lint, Quran source-package validation and stable Debug signing verification. APK assembly was skipped by the manual-only policy.
- Prayer automation extraction is CI-verified. Prayer settings UI extraction, full prayer source provenance, and device acceptance remain open.



## 2026-12-12 — Group V2 UI integration and exact-head verification

- Completed the coordinated V2 custom-group UI integration in Settings and batch selection.
- Confirmed MainActivity no longer references the V1 custom-group repository or selection model.
- Exact-head CI run 48999526225 passed source, test, lint, Quran package and signing verification.
- APK assembly was skipped by the manual-only policy; no APK or Release artifact was created.
- Device acceptance and user-data migration approval remain pending.


## 2026-12-12 — Quran text-package crash recovery

- Added deterministic recovery for interrupted active/backup replacement. Recovery validates archives through the repository decoder, restores a verified backup when active is missing/corrupt, and quarantines invalid active bytes rather than silently discarding them.
- Staging is not treated as an installed package. Persisted staging bytes and the activated archive are decoded before the previous backup is removed.
- Removing an installed text package now also removes backup and staging files to prevent unintended resurrection.
- Added four JVM recovery tests covering backup-only, active+backup, corrupt-active+valid-backup, and invalid candidates with a valid staging file.
- Commits: `79bbd5e`, `4b5c419`. Exact-head CI has not yet run; no test pass is claimed. No APK was built.

- Follow-up guard: installation aborts without deleting a backup if an existing active file remains invalid or unreconciled.


## 2026-12-12 — Quran recovery CI checkpoint and expanded regression coverage

- Exact-head workflow [#49019065891](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49019065891) passed on commit `14d4a710`: Android unit tests, Android test compilation, Debug/Release Kotlin compilation, Debug/Release Lint, Quran source validation and stable Debug signing verification.
- APK assembly was skipped; no APK was produced.
- Added a fifth recovery test covering a valid backup alongside an unverified staging file. Latest test commit: `73811d7c`. CI for this newer test is pending; the prior green run does not validate it.


## 2026-12-12 — Quran.ws page-package recovery

- Added recovery for interrupted QVP page-package replacement using the installer's uniquely named backup directories.
- Recovery verifies the complete installed directory manifest, exact inventory, all internal hashes and 604 QVP page headers before restoring a backup. Invalid active directories are quarantined where safe; staging is never promoted.
- The page reader performs recovery only when a backup candidate exists, avoiding full package validation during ordinary reads.
- Added four recovery tests for backup + staging, active + backup, corrupt active + valid backup, and invalid backup + staging.
- Latest code commit: `055b3fe`; exact-head CI is pending. The prior successful CI run predates this code.
- No APK, Release build, merge or main update.


## 2026-12-12 — QVP recovery concurrency hardening

- Serialized page-package recovery across reader instances with a shared process-wide lock.
- Added a concurrent-reader regression test; QVP installer recovery suite now contains seven tests.
- Latest code commit `0487673e`; exact-head CI is pending. No APK was built.


## 2026-12-13 — Quran page reader/install lock

- Page reads now use the same process-wide lock as QVP package installation and crash recovery, preventing readers from racing with the active-directory swap.
- Added a deterministic latch-based test proving the reader blocks while the package lock is held and resumes after release.
- Commits: `5b03deb`, `d4f6152`, `1b5d397`. Exact-head CI for `1b5d397` is pending/not yet visible; previous run #2802 passed only on parent `b817793` and did not build an APK.
- PR #124 remains Draft/open; no merge, Release build, APK or device acceptance is claimed.


## Main Settings stability — 2026-12-13 (single task checkpoint)
- Moved typed settings persistence to serialized IO work; moved global/category target fan-out and Daily Plan completion-map preparation off the UI thread; moved individual/bulk Daily Plan writes and reminder rescheduling to IO.
- Added eight unit tests for target precedence, custom overrides, unchanged counter progress, Daily Plan completion boundaries, and large collections (10,000 Dhikr).
- Exact-head CI passed on `c0c498bc94383a0887b71b1e1cd10829f756d94c` (workflow #2829): [Actions](https://github.com/Mohammedazizhedia/Azkar/actions/runs/49111722291).
- This is not device acceptance: no APK was produced in this run; physical-device reproduction remains the final acceptance gate. PR #124 remains Draft/open and unmerged.


## 2026-12-13 — Daily Plan redesign target documented

- Created canonical full redesign specification at `docs/DAILY_PLAN_REDESIGN_TARGET_2026-12-13.md` and tracking Issue #126.
- Captured setup, execution/display, progress and dedicated calendar; persistent routine templates and date/weekday recurrence; adhkar morning/evening/during-day periods; personal adhkar authoring; Quran reader return flow; prayer hierarchy; separate adhkar-card and repetition totals; historical accountability; and operational-day boundary options.
- Documentation/issue only: no app source/UI behavior changed, no APK/build, no Release, and no PR merge.


## 2026-12-13 — Daily Plan first UI slice
- Added the first adaptive four-area Daily Plan launch surface: Setup, View, Progress, and a dedicated Calendar entry.
- Connected Setup to the existing task-add flow, Progress to existing date progress/closure data, and Calendar to date selection. Existing counters and repositories remain authoritative.
- This is an initial presentation slice only; recurring/scheduled rule model, custom adhkar authoring, full calendar projection, period-specific execution and acceptance tests remain pending. No APK/Release build or merge.


## 2026-12-13 — Daily Plan domain foundation
- Added platform-neutral routine, scheduled recurrence and date-override contracts plus a read-only daily projection engine with stable source provenance and placement-aware canonical Dhikr deduplication.
- Added timezone-aware operational-day window/date resolution for midnight, Fajr-to-Fajr and Maghrib-to-Maghrib. Routine/scheduled projected progress resets to zero; no previous-day completion is copied.
- Added JVM unit tests for recurrence, projection, overrides and boundary semantics. Tests have been authored but are not yet claimed passing; Android persistence/migration and UI integration remain pending.


## 2026-12-13 — Daily Plan rule persistence foundation
- Added a dedicated, versioned SharedPreferences store for routine rules, scheduled recurrence rules and date overrides. Rule definitions are kept separate from per-date progress and immutable closure snapshots.
- Added instrumentation coverage for persistence round-trips and refusal to overwrite malformed/unknown-schema rule data. Validation remains pending CI.


## 2026-12-13 — Global personal Dhikr and Quran import requirements
- Clarified that Dhikr authoring belongs to the global Adhkar library; Daily Plan consumes durable library records rather than owning separate Dhikr content.
- Reuse the existing user-owned group hierarchy. Personal content must be separately versioned and must not modify packaged V11.
- Specified Mushaf export of one/multiple ayat into existing/new groups, with separate or combined record choice, exact verified Uthmani text and surah/ayah/package provenance.
- Documentation/decision checkpoint only; implementation and validation remain pending. No APK, Release, or merge.


## 2026-12-13 — Personal Dhikr authoring and Quran export
- Added a separate user-owned personal Dhikr library with local versioned persistence and corruption protection.
- Added manual/external Dhikr create/edit UI and a unified "أذكاري" collection.
- Added Mushaf multi-ayah selection and export with exact Uthmani text and package/source/license provenance, plus destination choice for a personal group or the general library.
- Preserved existing Mushaf share/study gestures and the immutable V11 source package. Integrated UI/export CI remains pending; no APK, Release or merge.


## 2026-12-13 — Personal group navigation and library usability
- Added first-class user group/subgroup browsing in the main curtain and connected group membership to existing Adhkar/progress views using stable IDs.
- Added group-tree refresh after management and Quran-export assignment, with non-destructive storage-error handling.
- Added personal-library search and visible benefit/source-verification notes. Exact-head CI for this batch is pending; no APK, Release or merge.


## 2026-12-13 — Preserve custom group member order
- Custom group browsing now follows saved group/subgroup positions and each group's member order, with duplicate IDs removed without changing first-seen order.
- Added domain regression tests. Exact-head CI pending; no APK or merge.


## 2026-12-13 — Daily Plan V1 → V2 migration compatibility audit

- Inspected legacy date-keyed tasks and the current V2 plan/rule contracts.
- Identified data that the current generic V2 item cannot represent losslessly: grouped Dhikr membership and per-member completion, prayer identity/subtask, Quran target/range and visited pages, plus reminders, priority and schedule-day offset.
- Documented the blocking gap and safe migration sequence in `docs/rebuild/DAILY_PLAN_V1_V2_MIGRATION_GAP_2026-12-13.md`.
- Documentation-only checkpoint. No user preferences were read or changed; no migration, key deletion, closure rewrite, read-path switch, APK, build, CI pass, merge or device acceptance.


## 2026-12-13 — Daily Plan V2 typed compatibility payload

- Added typed legacy metadata to V2 plan items for Dhikr membership/member completion, prayer identity/subtask, reminders, priority, schedule offset and source/benefit.
- Extended the rule-store codec to round-trip the optional metadata while resetting daily completion on rule definitions.
- Added a separate validated contract for date-scoped Quran page progress and focused domain tests.
- Exact-head CI remains required. No user data migration, dashboard read-path switch, APK, Release or device acceptance.


## 2026-12-13 — Quran Download Center installed-package visibility

- The Installed tab previously showed only the primary `quran_text` package, even when the separate Quran.ws Madinah page package was installed and already usable by the reader.
- Updated `QuranDownloadCenterDialog.kt` to check the verified Madinah page store off the UI thread when the Installed tab opens/refreshes, and display the 604-page `data-v0.7.0` package independently from the Tanzil text package.
- The two package types remain separate: page-package visibility does not imply that the primary text package is installed, and the existing text-package removal action still targets only the text package.
- This is a UI visibility correction only. No package data, download worker, installer, reader routing, or user preferences were changed. A dedicated Madinah package removal action is intentionally not added until worker-cancellation and installer-lock coordination are implemented and tested.
- Commit: `0005f419ae2e6fcc53199baec91599ecbc8276e7`. Exact-head CI has not yet been verified. No APK, device test, merge, or main-branch update is claimed.


## 2026-12-13 — Daily Plan UX design
- Added the complete Daily Plan UX design specification covering landing, Build, Run, Progress and Calendar.
- Refined the landing panel for responsive phone/tablet layout and a non-misleading first-use state.
- No behavior/data-source changes; remaining screens and migration are still in progress.


## 2026-12-13 — Daily Plan status correction

- Reconciled the P0 roadmap against Issue #126 and current source. Existing V1 Daily Plan, Dhikr personal library/Mushaf export, V2 rule engine/store and typed legacy payload were already present and must not be rebuilt.
- Confirmed V2 rule/projection components are not yet wired into the live dashboard; the current landing panel routes to legacy dialogs/list and a generic date picker rather than complete Build/Run/Progress/Calendar workspaces.
- V1→V2 migration remains unexecuted and blocked on complete typed mapping, Quran page-progress storage, dry-run, parity, journal, readback and rollback.


## 2026-12-13 — Daily Plan exhaustive V1 task compatibility
- Added `LegacyDailyPlanTaskMapper` for all 17 persisted V1 task kinds; unsupported/unknown values fail closed.
- Preserved grouped Dhikr membership and member completion, task-level completion/target metadata, prayer identity/subtask, Quran target kind/reference, schedule time, reminder lead, priority, benefit/source and day offset.
- Expanded `DailyPlanRuleStore` codec and Android instrumentation round-trip coverage; added pure mapping tests.
- No V1 data migration, Quran page-progress transfer, dashboard switch, APK, Release or merge.


## 2026-12-13 — Daily Plan projection and date-progress foundations
- Added versioned date-scoped Quran page-progress staging storage with validation, fail-closed corruption handling and closed-date write protection.
- Added read-only `DailyPlanProjectionCoordinator` to resolve V2 rules for open dates and return immutable closure snapshots for closed dates.
- Added Android instrumentation coverage for date isolation, corruption preservation and closed-date behavior.
- No V1 migration, dashboard read-path switch, APK, Release or merge.


## 2026-12-13 — Daily Plan read-only migration diagnostics
- Added a V1 dry-run inventory that reports per-date plan/Quran counts, mapping errors, closure state and SHA-256 source fingerprints without writing any data.
- Added instrumentation tests for read-only behavior, stable fingerprints and unknown-kind diagnostics.
- Migration writes/journal/parity/readback/rollback remain unimplemented; V1 remains live.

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



## 2026-12-15 — Date-scoped achievement verification checkpoint

- Confirmed MainActivity Daily Plan Dhikr sessions load and persist counts in the operational-date ledger; the global counter remains separate.
- Confirmed current achievement aggregation reads the ledger, rejects non-current live dates, and yields to immutable closures. Historical aggregation uses archived snapshots.
- Added regression coverage for missing grouped-member target fallback, score clamping, and canonical Dhikr shared by multiple groups.
- Exact-head CI #3057 passed for the preceding code/docs head `e393eff99f977cf7256265e8f3a22491d5010a2c`; the newly authored regression tests await their own CI run.
- No APK/Release output, V2 activation, migration writes, version/build-number change or merge.


## 2026-12-15 — Month calendar projection foundation
- Added a core-domain month calendar contract with Gregorian day numbers and Hijri year/month/day labels using the platform Hijrah chronology.
- Added strict date-evidence rules: today's live ledger, historical immutable closure/unavailable, and future planned-only. Historical live fallback and future achievement claims are rejected.
- Added JVM tests for month length, selected date, Hijri labels, leap February, evidence isolation and bounded Hijri adjustment.
- Exact-head CI for this new batch is pending. No UI, V2 activation, migration writes, APK, Release or merge.


## 2026-12-15 — Calendar source adapter (verification pending)
- Calendar marker metric is now `recordedItemCount`, matching persisted closure semantics.
- Added Android data-source adapter that reads past dates from immutable closure snapshots, delegates today's facts to an explicit live provider, and future planned counts to an explicit V1 schedule provider.
- The adapter does not read V2 rule storage or migration staging. Concrete V1 providers and UI integration remain pending.
- Exact-head CI for this batch is pending; no APK, Release, V2 activation, migration writes or merge.


## 2026-12-15 — Calendar adapter regression tests
- Added Android instrumentation coverage for date-source routing, immutable closure precedence, missing archive behavior, future planned-only markers, and corrupt-archive fail-closed preservation.
- CI pending; no UI integration, APK, Release, V2 activation or merge.


## 2026-12-15 — Concrete V1 calendar providers (verification pending)
- Added a read-only V1 calendar provider bridge. Today's facts use the date-scoped Dhikr ledger, persisted plan, Quran progress and prayer accountability, with scoring/count semantics delegated to `DailyPlanClosureCoordinator.createSnapshot` without persisting a closure.
- Future planned counts combine persisted plan tasks with generated adhkar defaults. Legacy Quran recurrence is included only for tomorrow; no future completion data is read or exposed.
- Exact-head CI for the preceding adapter batch #3061 passed; this new provider commit still requires its own CI and dedicated provider tests. No APK, Release, V2 activation or merge.


## 2026-12-15 — Daily Plan month calendar integration (verification pending)
- Added month navigation and date selection to the Daily Plan dashboard, displaying historical closure metrics, live-today progress, unavailable-history state, and future planned-only counts.
- Corrected future planned counts to deduplicate Dhikr members across groups and count explicit non-Dhikr tasks without adding implicit prayer items unsupported by future records.
- Included unsaved active Dhikr session counts in today's live calendar facts when session date matches operational today.
- Focused provider tests added. Exact-head CI for `fc24d500981809de35585928b390d4c1dd6a926d` is pending; no device acceptance or APK claimed.

## 2026-12-15 — Quran reader redesign scope and source audit
- Added `docs/rebuild/QURAN_READER_REDESIGN_SPEC_2026-12-15.md`, recording the user's Madar reference, screenshot defects, reader acceptance criteria, and explicit ayah/Story export requirements.
- Source audit: immersive mode is currently manually entered; app bottom navigation is hidden only while the immersive flag is true. The inspected page-surface input path has no horizontal page-turn gesture. The existing share renderer has a single-ayah vertical Story template (1080x1920); multi-ayah export and a full customization/save editor remain outstanding.
- No reader code was changed in this documentation batch. Figma screen authoring was blocked by the Figma MCP Starter-plan call limit; design is not claimed complete. No CI, APK, device acceptance, V2 activation, or merge is claimed.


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


## 2026-12-16 — V2 Quran launch-path audit (no code change)
- Confirmed the V2 dashboard is an opt-in, disabled-by-default preview and its Quran rows currently have no reader-launch callback.
- Confirmed V2 projection identity and the separate projection-scoped page ledger are present, but are not connected to the Quran reader.
- Confirmed the production reader launch and page callback remain V1-only (`DailyPlanTask` identity → `DailyPlanStore.recordQuranPage`).
- Identified the next bounded implementation: carry the actual `ProjectedPlanItem` into a separate V2 launch/session path, resolve its page range from exact Quran target metadata and the installed verified corpus, then write through `recordProjectedQuranPage` without touching V1.
- No source code changed in this audit; no CI dispatch, APK, device acceptance, V2 activation, merge or `main` update.

## 2026-12-16 — Unverified V2 Quran reader integration
- Added a V2-only launch path from projected Quran items to the reader, preserving V1 task launch semantics.
- Added projection-scoped page persistence through the V2 date progress ledger and progress readback in the V2 preview.
- Added safe target resolution from retained Quran target metadata and the installed Quran corpus.
- This change is committed on the V2 branch but is not yet confirmed by a workflow run or device test. No APK was produced.

## 2026-12-16 — Native V2 Quran target metadata (verification pending)

- Added a typed Quran target to V2 plan items and persisted it in the existing rule bundle as an optional additive field.
- Preserved old schema-1 compatibility: legacy target metadata is promoted only for Quran-axis items; unrelated legacy payload fields remain untouched.
- Legacy V1 mapping now populates the native target when a nonblank reference exists. V2 preview and reader launch prefer the native target and retain the compatibility fallback.
- Added mapping and rule-store round-trip test coverage. Exact-head CI and device validation have not yet been confirmed. No APK or merge.

## Unreleased — 2026-12-17 — Prayer axis approved and timing contract
- Added the user-approved Prayer Axis product specification, separating Daily Plan prayer tasks/accountability from the prayer-times/notification service.
- Approved default recurring prayer categories, configurable visibility/enablement, custom one-time/routine goals, and reminder policies.
- Changed the new-install pre-prayer reminder default from 10 to 15 minutes while preserving explicit existing preference values.
- Added a pure domain policy for accountability reminder offsets at 30/60/120 minutes, filtering events that have passed or cross the next-prayer boundary, and suppressing reminders after a recorded outcome.
- Added domain and Android repository tests for the new default and reminder timing contract. Exact-head CI is pending; Android alarm integration and post-prayer adhkar timing are not yet implemented.
- No APK, migration, production V2 activation or merge.


## Unreleased — 2026-12-17 — Prayer V1 inventory and V2 routine-default contract
- Audited all nine V1 Prayer DailyTaskKind values and the separate prayer-accountability record fields; documented lossless mapping requirements.
- Confirmed Duha is not a V1 task kind and must be introduced natively in V2.
- Added a V2 domain starter template with 28 stable default prayer routine entries, including Fard, applicable Rawatib, adhan response, dua after adhan, post-prayer adhkar, Duha, Qiyam and Shaf/Witr.
- Added independent category/per-prayer visibility and enablement policy; Android persistence and actual V2 projection remain open.
- Added/updated tests for stable identities, Rawatib targets and visibility-vs-enablement semantics. Exact-head CI pending; no APK or migration.


## Unreleased — 2026-12-17 — Prayer routine preferences persistence
- Added strict local persistence for Prayer routine category/per-prayer visibility and enablement.
- New installations default all approved routine categories and prayer slots to visible and enabled.
- Added round-trip tests proving hide/show and enable/disable are independent; corrupt/unknown schema payloads fail closed without overwrite.
- Exact-head CI pending. Settings UI and V2 routine projection remain open.


## Unreleased — 2026-12-17 — V2 Prayer default rules
- Added `DailyPlanPrayerRoutineRepository` to seed the 28 approved Prayer-axis defaults into the V2 rule store as daily recurring rules.
- Honors the stored enabled state when seeding; preserves independent visibility settings for presentation.
- Idempotent and fail-closed if an incomplete/unknown default set is found; closed dates cannot be seeded; no V1 writes.
- Added Android instrumentation tests. Exact-head CI pending/not yet visible.

## Unreleased — 2026-12-17 (V2 closure archive)
- Added a dedicated live V2 typed prayer-accountability ledger.
- Added V2 immutable closure coordination, full projected-item/progress snapshot payloads, and SHA-256 integrity checks.
- Added V2 Achievement aggregation from immutable V2 archives and the current open projection.
- Added closure-aware V2 date resolution and instrumentation tests for retry safety, typed prayer persistence, and closed-day mutation rejection.
- Verification pending; no APK or production activation.

### V2 closure scoring refinement — 2026-12-17
- Corrected V2 scoring to consume projection-scoped progress identities, including Quran pages and Dhikr-member checkmarks.
- Connected prayer scoring to typed accountability fields and excluded missed/pending obligatory prayers from completion.
- Expanded tests for concurrent closure, V1/V2 isolation, changed retries, and live-versus-archived Achievement.
- Verification remains pending; no APK or production activation.

### V2 closed-day presentation — 2026-12-17
- Added an explicit V2-closed dashboard source/presentation state and a read-only frozen-score rendering in the opt-in preview.
- Added adapter tests that preserve the exact immutable V2 snapshot.
- Production V2 remains disabled; no APK or merge.


## 2026-12-17 — V2 closure/achievement data layer (CI checkpoint)

- Completed the typed live V2 prayer ledger, immutable archive coordinator, shared closure gate, SHA-256 snapshot verification, projection-aware axis scoring and V2 Achievement aggregation.
- Added V2 closed-date resolution and read-only frozen-score presentation in the opt-in preview.
- Expanded Android instrumentation coverage for archive corruption/digest, concurrent close/write, V1/V2 conflicts, typed prayer scoring, Achievement and mutation rejection after closure.
- CI [#50067735268](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50067735268) passed on 824291c; exact-head CI [#50070665013](https://github.com/Mohammedazizhedia/Azkar/actions/runs/50070665013) is pending on c3e90b2.
- No APK, merge, V1 mutation or V2 production cutover. Device acceptance and full Create/View/Achievement destination wiring remain open.


## 2026-12-18 — Daily Plan V2 calendar
- Added an integrated month calendar to the V2 daily-plan screen with month paging and day selection.
- Added V2-only day facts for immutable history, today's live preview, and future planned counts; unavailable days do not invent progress.
- Added Gregorian/Hijri day labels and selected/current-day highlighting.
- Repaired the progress-controls Compose test assertion API import; exact-head CI pending.

## 2026-12-19 — Figma audit transfer
- Carried the screenshot-grounded Figma visual audit and nine-screen native implementation map into the rebuild source of truth.
- Kept exact Figma layer extraction explicitly pending; no false claim of a completed editable Figma export.

Build 12 verification trigger: exact-head Kotlin/unit tests, Android test compilation, Lint, and Quran package checks.


## Unreleased — CI verification trigger repair (2026-12-19)
- Normal pushes now enter the verification job without requiring `[build]`; APK creation remains separately gated.
- PR #140 is open pending exact-head CI. No APK generated.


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


## 2026-12-21 — Mushaf blank-page viewport fix (Build 18)
- Fixed the root layout defect in the existing `QuranReaderScreen.kt`: the native QVP page container inside a `Row` had no width/weight and could measure to zero width, preventing QVP page layout and leaving the Mushaf blank.
- The page now receives the full row width in normal reading, or the remaining 36% alongside the 64% study pane.
- PR #213 merged (`633e267f88a0bfe818419a4ac3ce6308e36906ae`). Build 18 APK-only workflow `50848695285` started; device acceptance pending.

## Unreleased — 2026-12-22

- Added in-reader Quran playback controls for pause/resume, stop, seek, and volume, plus searchable reciter and offline-surah selectors.
- Expanded ayah long-press actions and text/image sharing with optional translation, tafsir, and word meanings; corrected verse text centering in share images.
- Added configurable 3D Quran page/navigation cards and a Hizb selector.
- Refreshed Quranpedia tafsir package integrity pins from the 2026-12-21 verified catalog and separated base-dump and Ibn Kathir fallback-dump version validation.


## Unreleased — 2026-12-22 (Quran share and 3D follow-up)
- Multi-ayah text sharing now uses the same optional translation/tafsir/word-meaning attachment controls as single-ayah sharing, with per-ayah source/license attribution and missing-tafsir validation.
- Added persisted 3D depth intensity and applied it consistently to the Quran page/text/Surah cards, navigation cards, and in-reader media player while retaining independent visibility switches.
- Changes committed directly to `main`; no new branch or files. Source-only update: no compile, tests, emulator, device verification, or APK build performed.


### Workflow note — 2026-12-22
- A push-triggered Build 19 APK workflow (`50990918887`) started automatically on source commit `a3eddb5b6b7d1469c7b84304aa5715178941b044`; latest observed status was Android SDK setup, before APK assembly. No manual build was requested and no artifact was confirmed. Cancellation is not exposed by the available GitHub connector.


## 2026-12-22 — Build workflow safety
- APK assembly is no longer triggered by ordinary pushes. The existing Build 19 workflow requires explicit workflow_dispatch or [build-apk] in the commit message.
- A prior automatic push-triggered run (50990918887) completed and uploaded artifact 17518489606 before this guard was added. It was not manually requested. Future pushes are protected by the guard.
- Quran multi-ayah text sharing and persisted 3D depth controls were updated on main; no device/runtime acceptance is claimed.


- Workflow-guard verification: push run 50992952187 for guard commit 8c203d6b81ddf50c4ea8e4d39df9c2ac8b73bf3e completed with conclusion `skipped`; no APK job ran from the guard change. The separate Android Verification and Release Candidate workflow was also skipped for that commit.


## Unreleased — 2026-12-22 (Quran player placement and 3D follow-up)
- The existing Quran media player is now visible by default when a verified Quran text package is loaded and is positioned below the reading surface, above the page footer.
- The ayah list now uses remaining vertical space so it does not push the player out of view. Existing playback, seek, volume, searchable reciter selection, and offline library controls remain unified.
- Added subtle perspective/depth layering to existing Quran page, text, navigation, footer, and player cards.
- Improved audio-focus-loss state synchronization and MediaPlayer listener cleanup.
- No new source files or branches. Workflow run 50996340271 and Build 19 APK-only run 50996340126 were skipped; no APK, tests, or emulator run occurred. Device acceptance remains open.


## Unreleased — 2026-12-22 (Daily Plan V2 Quran authoring)
- Replaced the nested popup target menus with an inline searchable Surah selector and inline Juz/Hizb lists inside the existing Quran-plan editor dialog.
- Made Surah-name lookup tolerant of incomplete maps and removed the unsafe map access.
- Moved Quran offline package parsing and target page-range resolution to the IO dispatcher when opening a Quran task, preventing heavy package decoding on the UI thread.
- Source-only update on main; no APK, build, tests, emulator, or device validation. Runtime acceptance remains open.


## 2026-12-22 — Daily Plan V2 Quran authoring follow-up
- Kept the existing Quran routine/non-routine authoring flow: one-time items plus daily, weekly (selected weekdays), monthly (selected month days), and yearly recurrence.
- Kept the existing optional time field and `HH:mm` persistence; made its picker an explicit trailing action so the read-only field has a reliable visible control.
- Added the missing Compose `padding` import used by the existing inline target selector.
- Source-only review; no APK, compile, tests, emulator, or device acceptance claimed.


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


## 2026-12-22 — Quran reader layout fix

- Clipped the native Quran page to the available reading viewport so the page cannot overlap the Surah-name footer while the media player appears or disappears.
- Triggered native QVP layout/redraw when the AndroidView viewport changes size, keeping Quran page geometry and ayah markers synchronized with the animated player dock.
- No tests, emulator, APK build, or device validation performed.


## 2026-12-22
- Moved the Surah-name 3D plaque from the Mushaf footer into the page itself, above the existing Bismillah on pages that begin a new Surah. Removed the Surah card from the footer; retained Juz/Hizb and page number there.
- Device visual alignment remains pending; no tests, emulator, or APK build.


## 2026-12-22 — Mushaf footer and existing Surah heading
- Restored Surah name as the third item in the shared 3D footer alongside Juz/Hizb and page number.
- Replaced the in-page duplicate Surah text overlay with a transparent 3D frame around the Surah heading already printed on the Mushaf page; no extra Surah name is drawn.
- No tests, emulator, APK build, or device validation performed.


## Unreleased — Native Surah heading frame toggle (2026-12-22)

- Replaced the empty, fixed-position Surah plaque with the QVP-native frame around the original printed Surah header. Added a persisted independent enable/disable setting. No duplicate title is rendered; footer cards are unchanged. No tests, emulator, or APK build were run.


## 2026-12-22 — Quran.ws original Mushaf ornaments (implementation branch)
- Added a separate, SHA-256-pinned cache for the official `data-v0.7.0/ornaments.qvo` asset; it does not alter the verified page-package inventory.
- Native QVP pages can now be dressed with the upstream Hafs Madinah / ordinary Hafs ornaments behind Quran ink.
- Added independent settings for ayah medallions, surah bands, page borders, and the three Hafs styles.
- Kept the legacy Compose frame off native QVP pages to prevent overlapping borders; the fallback text reader retains its separate optional frame.
- No APK build, emulator run, or tests performed in this change.
## 2026-12-23 — Daily Plan V2 Adhkar roadmap

- Recorded the closed implementation plan for multi-group adhkar, ordinary-reader parity, target-only ijtihadi rules, scheduled occurrences, and progress/reset lifecycle.
- Source audit identified the existing V11 picker, recurring rules, user group tree, ordinary reader reuse, and date-scoped progress ledger; multi-group occurrence identity and the integration between user groups and V2 authoring remain the first implementation gaps.
- Documentation only. No source implementation, tests, APK build, workflow dispatch, or device verification in this update.

## 2026-12-23 — Adhkar group progress identity foundation
- Added optional group and progress-context identity to V2 Adhkar plan items and preserved it in rule serialization without changing legacy schema handling.
- Added a schema-v2 contextual progress map. Existing schema-v1 canonical counters remain readable and are retained when contextual counters are written.
- Added regression test source for independent group counters, legacy counter readback, and factory metadata. Tests were not run.
- UI authoring, projection, and reader wiring remain open. No APK/build was produced.


## 2026-12-23 — Daily Plan V2 drag-and-drop ordering
- Replaced group and subgroup arrow ordering controls with long-press drag handles backed by the existing group-tree reorder operation.
- Replaced adhkar member arrow ordering controls with long-press drag handles; selected adhkar are displayed in saved order ahead of unselected choices.
- No new group storage path was added. No tests, compilation, lint, emulator, device validation, or APK build were performed.


## 2026-12-23 — Daily Plan V2 ijtihadi target resolution
- Connected open V2 Adhkar projections to the existing ijtihadi count resolver, including global, source hierarchy, user-created group, and per-placement scopes.
- Target changes are projection-only and do not rewrite completed repetitions or historical progress; closed snapshots remain immutable.
- Editing an existing Adhkar rule now re-resolves its target instead of carrying a stale computed target as an override. No tests, compilation, lint, emulator, device validation, or APK build were performed.


## 2026-12-23 — Daily Plan V2 occurrence and session progress
- Added schema-v3 active counters plus cumulative date/context totals with backward-compatible reads from schemas 1 and 2.
- Completing all Adhkar in a group session resets only active display counters and unhides cards; cumulative totals and target settings remain. Partial sessions resume, and a new date starts fresh.
- Scoped session undo state to date and group context. Calendar previews and immutable day-close scoring now use contextual cumulative totals and the resolved ijtihadi target.
- Added instrumentation test source for migration, independent totals, session reset and date isolation. No tests, compilation, lint, emulator/device checks, or APK build were run.


## Unreleased — 2026-12-23 (Adhkar occurrence lifecycle source review)
- Confirmed date-based occurrence projection for one-time, daily, weekly, monthly and yearly Adhkar rules.
- Confirmed each operational date has a separate active progress ledger; session presentation reset preserves date totals and earlier dates remain unchanged.
- Confirmed group-context counters and closed-date mutation protection. Existing regression test source covers these cases but was not run.
- Optional scheduled time remains persisted; notification delivery and device acceptance are not claimed complete.


## Unreleased — 2026-12-23 (Adhkar reminder context fix)
- Reminder completion now checks the Adhkar item's group-scoped progress ledger instead of the legacy canonical counter.
- Added regression test source for independent group counters and reminder suppression; not run.


## 2026-12-23 — Group-scoped Adhkar reminders
- Reminder completion now checks cumulative progress for the same group context as the visible counter, so a completed session's display reset does not cause a false reminder.
- Added regression test source for group-specific cumulative reminder suppression. Not run.


## Unreleased — 2026-12-23 (Typed Adhkar launch and session gateway)
- Added a core-domain `AdhkarLaunchRequest` and return token carrying ordered placement IDs, canonical ID mapping, target overrides, origin, captured plan date/context and restoration metadata.
- Added separate reader-session adapters for the existing global placement counter repository and Daily Plan date/context ledger. The Daily Plan adapter resolves canonical IDs from placement IDs and keeps ungrouped date-wide sessions compatible with the existing null-context ledger.
- Wired current Daily Plan task and notification handoffs to capture the typed request in `MainActivity`; legacy screens and routes remain active and unchanged for now.
- Added JVM test source for launch-contract invariants and Android instrumentation test source for ledger isolation, group-context separation and closed-date rejection. Tests were not run.
- No storage keys, V11 content, package ID, signing configuration, accepted Mushaf visuals or user data were changed. No build, APK, emulator or device run was performed.


## Unreleased — 2026-12-23 (Daily Plan Adhkar handoff metadata)
- Daily Plan group launch now carries the stable user-group ID separately from the actual progress-context ID; the dashboard groups launch batches by both so mixed contexts are never silently combined.
- Group launches preserve all projected task IDs, plus a single-task ID when applicable; the return token carries the group and a stable task anchor.
- Extended core-domain launch validation and JVM test source for grouped task identity and invalid task-ID sets. Tests remain unrun.
- No reader route was replaced. No build, APK, emulator or device validation was performed.


## Unreleased — 2026-12-23 (Daily Plan reader gateway integration)
- The active Daily Plan reader session now creates its counter adapter from the captured launch request and routes session reads/writes through it.
- Preserved the existing presentation-only reset behavior: SET with adjustTotal=false clears the active display count without reducing cumulative totals. Full-session completion still uses the existing resetActiveSession operation.
- Reader exits clear both the launch request and gateway. Legacy paths without a typed request retain their existing store fallback.
- Added instrumentation test source for presentation-only reset semantics. Not run; no build/APK/emulator/device validation.


## Unreleased — 2026-12-23 (Global Adhkar gateway integration)
- Global Adhkar progress initialization now reads placement counts through GlobalPlacementAdhkarSessionGateway.
- Standard reader increment/decrement/reset, completion undo, and focus-mode counter writes now pass through the gateway; the existing progress_<placementId> SharedPreferences keys remain unchanged.
- Target edits preserve the current count through the gateway. Linked-widget refresh and counter analytics remain in their existing flows.
- Added instrumentation test source for SET/decrement/reset against the legacy placement key. Not run.
- No visible route/UI replacement, build, APK, emulator or device validation.


## 2026-12-23 — Adhkar navigation and landing repair

- Replaced the weak collection list with a distinct raised-card landing layout; collection title opens the complete collection in the redesigned reader, while the separate chevron expands only its subgroups.
- Removed the redundant standalone “عرض المجموعة” action.
- Fixed all five remaining legacy level-1 routes: home shortcuts and curtain category actions now open the redesigned reader directly; no `adhkarBrowseLevel = 1` route remains.
- Normalized landing transitions for collections, subgroups, favorites, and personal groups through the existing collection-change handling; typed launch/session and V11 data contracts remain in place.
- Removed the obsolete `open_leaf_groups_directly` setting path, which no longer controlled any valid route.
- Source commits: `29b8293`, `b8c07bc`, `7d07ce9`, `5691a98`, `bb9de98`.
- Build 24 is the next APK validation gate. No emulator or device validation is claimed.


## 2026-12-23 — Adhkar card presentation

- Unified the card header and added the displayed-group sequence number.
- Moved source count/repetition metadata into expandable details.
- Replaced the target edit icon with a tappable target chooser and custom target entry.
- Tightened card spacing while preserving dynamic content height and existing counter/session ownership.
- No tests, build, APK, emulator, or device validation performed.

- Follow-up safeguard: the target chooser is enabled only on cards whose existing route owns target edits; Daily Plan cards continue to use their established plan-target editor, avoiding a no-op selection path.


## Unreleased — 2026-12-23 (Cross-screen Adhkar drag ordering)
- Added real long-press drag/drop to the Adhkar landing for collections, source subgroups, and user-owned root/subgroups.
- Added user-group reordering in Daily Plan shortcuts and exposed group-scoped reordering in user-group reader sessions.
- Corrected custom-group reader ordering to persist through the owning group tree, with cross-group drops blocked and hidden members preserved.
- Added drag ordering to the personal Adhkar library while retaining search-hidden record positions.
- Existing side-curtain, reader, and group-management drag paths continue using their existing stores. No schema migration, dependency, or new project path.
- Source-only changes on `main`; no tests, compilation, APK, emulator, or device validation performed.

- Follow-up: normalized drag/drop insertion so the dragged item lands immediately before the hovered sibling, consistently across all updated lists.

- Removed the old up/down arrow reorder menu actions; drag handles are the direct reorder interaction.

- Added drag/drop ordering for Daily Plan Adhkar rule items and individual members inside user-defined groups. Mutations use existing stores and preserve closed-date protection.
- Removed Adhkar up/down reorder arrows; Quran and prayer ordering controls are unchanged.

## Unreleased — 2026-12-24 (Daily Plan correction pass)
- Removed the Adhkar completion dashes; the status dot now precedes the state label and follows the completion state color.
- Increased Adhkar accent visibility and removed excess outer/nested shadows from Adhkar and Daily Plan cards.
- Daily Plan Quran editor and cards resolve Surah names and Juz/Hizb start references from the installed Mushaf metadata.
- Added long-press drag/drop ordering for multiple Quran items inside the same routine/scheduled rule. Quran single-item peer rules and user-defined prayer goals remain open.
- Daily Plan flow and full visual identity remain under review; no build, tests, APK, emulator, or device validation performed.
- Added drag/drop ordering across Quran peer rules in the same placement/origin and improved selected Juz/Hizb fields with their Mushaf opening references.
- Added validated long-press drag/drop ordering for user-defined prayer-goal peer rules in Daily Plan; built-in prayer rows and closed/date-override data are not included.


## 2026-12-24 — Daily Plan performance
- Memoized section visibility filtering and precomputed section-scoped peer/drag indexes, replacing repeated per-item scans in prayer, Quran, and Adhkar card rendering.
- Preserved existing drag/drop constraints and distinct Adhkar progress contexts.
- Lazy list composition and the missing-group display issue remain open. No manual APK/device validation was performed.
- Commits: `bf01959`, `37e56f3`, `c1109b4`.

## 2026-12-24 — Daily Plan groups and rendering
- Corrected V11 placement uniqueness to be scoped to the selected user group, consistent with the editor. Different groups can now contain the same V11 placement; duplicate placement within one group is still rejected.
- Added instrumentation regression coverage for cross-group reuse and same-group duplicate rejection.
- Memoized presentation/group/count computations and removed repeated rule-list filtering in date projection.
- Lazy composition and device validation remain pending; no APK or successful test/build is claimed.
- Commits: `d628e48`, `a8ef16d`, `43babe9`, `03b1c32`, `7915e40`.

## 2026-12-24 — Fixed Daily Plan V11 availability

- Daily Plan now imports the bundled V11 encyclopedia asset into local content storage on first use when no converted V11 package is available, fixing the “V11 not found” state in the Adhkar group editor.
- Import errors are logged for diagnosis. No APK/device verification is claimed yet.

## Unreleased — 2026-12-24 (Daily Plan canonical Adhkar group links)
- Added group-link mode to Daily Plan Adhkar authoring, including creation of a named composite group from selected existing groups. The link stores only the saved group ID; the existing rule engine stores its independent date, placement, time, recurrence, and active-until metadata.
- Added in-place link editing while preserving recurrence and active range.
- Replaced the Daily Plan Adhkar member-card presentation with canonical group links; legacy per-Dhikr plan rules and progress remain stored and untouched.
- Group opening resolves current recursive membership and de-duplicates different source placements by canonical Dhikr ID; target counts continue through the existing default/ijtihadi resolver.
- Added regression tests for link persistence/editing and canonical membership de-duplication. Not yet executed; no compile, APK, emulator, or device validation claimed.


## 2026-12-24 — Unified Adhkar drag-and-drop verification
- Completed migration of Adhkar drag surfaces to one shared gesture engine and shared ordering policy, including horizontal matrix block ordering.
- Final source audit found the long-press drag detector only in the shared engine for the migrated Adhkar surfaces; unrelated non-Adhkar gestures were left unchanged.
- GitHub Actions run `51584039664` passed unit tests, Android test compilation, Kotlin compilation, and Android Lint on `8177185`.
- Emulator and APK jobs were skipped; physical device acceptance is still pending.


## 2026-12-24 — Shading audit expanded

- Found a root-level theme routing mismatch that may contribute to cross-screen haze: default Emerald Sanctuary uses the Aurora radial-gradient background fallback in MainActivity.
- Added confirmed screen-level sources: 4–7dp Adhkar landing card elevations; 5–8dp Daily Plan editor dialog shadows and tonal elevation; translucent Prayer routine inset; Adhkar alpha fills/gradients.
- Distinguished Home image-protection overlay and modal scrims as conditional effects, not global causes. No UI changes or APK build; root-cause A/B validation is still required.

## 2026-12-24 — Shading remediation and repository cleanup

- Fixed Emerald Sanctuary root background routing so the default theme no longer receives legacy Aurora radial overlays.
- Separated shared glass surface/icon-tile drop shadows from opacity/glow; shared components default to zero elevation and support explicit opt-in depth.
- Further screen-local shading and unused-file inventory remain in progress. No files deleted without complete reachability proof. No APK or emulator run.


## 2026-12-24 — remediation and safe cleanup

- Removed full-screen radial haze from all theme background fallback paths.
- Removed translucent glass gradients and drop shadows from shared surfaces; zero elevation is now the default.
- Replaced translucent card fills and removed local drop/tonal elevation across Adhkar, Daily Plan, Prayer and app-shell screens while preserving borders, semantic highlights, drag/drop state and custom image backgrounds.
- Removed six unreachable private composables from MainActivity and two now-unused imports.
- Whole-file deletion remains pending reachability proof; no historical/migration/test/build input was deleted. No APK or emulator run.


## Verification gate

- Request no-APK Gradle verification on this exact `main` head: unit tests, Kotlin compilation (debug/release/test), and lint. Emulator and APK packaging remain disabled.


## Exact-head check — 2026-12-24

- Request Kotlin/unit-test/lint verification for the latest shading sweep. This is a no-APK, no-emulator verification request; build and emulator gates remain off.


## 2026-12-24 — Full-app shading remediation candidate

- Removed full-screen radial haze from theme fallback backgrounds and prevented Prayer/Quran routes from reintroducing it.
- Replaced shared glass translucent fills with opaque theme fills; shared surfaces and icon tiles default to zero shadow elevation.
- Removed accidental card shadows, translucent surfaces and tonal elevation across Adhkar, Daily Plan, Prayer, Quran utility dialogs, app shell and Widget Studio while retaining semantic highlights, borders, Mushaf page presentation, user image backgrounds, widget opacity controls and modal scrims.
- Removed six unreachable private composables from `MainActivity.kt` and obsolete imports. No entire file was deleted because none passed complete runtime/build/test/migration/archive reachability proof.
- Source verification is pending; no APK or emulator was run.


## Glass preference compatibility

- Kept the opacity/glow controls functional while removing transparency: the saved opacity now produces a subtle opaque tint blend, and glow adjusts the accent border. No blur, translucent haze or automatic drop shadow is used.
- Request exact-head no-APK verification after this compatibility adjustment; emulator and APK packaging remain disabled.


## Cross-screen shading — opaque tile follow-up

- Replaced shared icon-tile alpha overlays with fully opaque blends between the current theme surface and accent, retaining selected/disabled visual distinction.
- Updated all icon-tile call sites and removed the Daily Plan accent-bar transparency.
- Glass opacity/glow preferences remain functional as opaque tint/border adjustments; they do not add automatic shadows or translucent haze.
- Removed six unreachable private MainActivity composables; no whole file was deleted without complete reachability proof.
- No APK or emulator run. Exact-head source verification only.


## Cross-screen shading — final root/panel pass

- Removed the remaining non-Emerald Home dashboard ambient gradient.
- Replaced Daily Plan section/task translucent accent fills with opaque blends against the theme surface.
- Preserved user-controlled image overlays and semantic progress/selection treatments.
- No APK or emulator run; no-APK exact-head verification is triggered by this commit.



## 2026-12-24 — Focus counter and floating-bubble shadow cleanup

- Flattened the focused-reading circular counter's center from an accent gradient to a solid accent fill; preserved progress ring, count, target and tap behavior.
- Removed drop shadows from the in-app floating dhikr orb, chain-of-bubbles overlay and outside-app Android bubble elevation.
- Preserved bubble highlights, borders, gradients, opacity controls, motion, drag/scroll/long-press interactions and notification controls.
- No APK or emulator run; exact-head no-APK verification is pending.

## 2026-12-24 — Verification fix
- Removed the orphaned NavigationItem composable body left after the legacy bottom-navigation cleanup; this was the exact Kotlin syntax failure reported by CI.
- No APK or emulator run; rerun no-APK verification on the corrected main source.

## 2026-12-24 — Daily Plan shading follow-up
- Replaced remaining translucent Daily Plan launch-panel fills with opaque theme surfaces; highlighted action remains distinguishable by its accent border.
- Removed a redundant zero-dp shadow modifier from the shared Adhkar reading card.
- Kept the Quran reader's intentional 3D page/card elevations and functional selection/progress states unchanged.
- No APK or emulator run. Latest source commits require no-APK verification.


## 2026-12-24 — Cross-screen surface alpha root-cause fix

- Found the remaining shared cause of the shading/bleed-through effect: `MainActivity` assigned an alpha-bearing `glassSurface` directly to the global theme palette. Any ordinary Compose surface using `palette.surface` could therefore reveal content beneath it, making unrelated cards and screens look shaded even when they had no shadow modifier.
- The global palette now receives the pre-composited opaque `effectiveGlassSurface`. Saved glass opacity remains meaningful as an opaque color blend, while dedicated Glass components continue receiving the configured opacity/glow treatment. No feature settings or interactions were removed.
- This addresses the confirmed app-wide alpha leak; remaining local semantic tints and intentional Quran page depth are preserved. Device visual acceptance is still required to rule out platform/display-specific effects.
- No APK or emulator run. Exact-head no-APK verification required.


## 2026-12-24 — My Appointments

- Improved appointment details with one-time date and active schedule range.
- Fixed future one-time appointment pause/delete by applying the mutation lock to the appointment's effective date instead of always using today.
- Kept appointments backed by the existing V2 rule store; deleting an appointment does not delete its dhikr or group.
- No APK/emulator run. Exact-head no-APK verification pending.


## 2026-12-24 — Adhkar appointments center

- Added the first “مواعيدي” screen to Daily Plan V2, backed by the existing Adhkar recurrence rules.
- Added active/today/paused summaries and pause, resume, add, edit, and delete entry points.
- Quran and Prayer schedules remain outside this screen and unchanged.
- Verification pending; no APK or emulator build was requested.


## 2026-12-24
- Isolated the operational-day resolver from the legacy dashboard source into `DailyPlanOperationalDate.kt`, preserving its behavior and V2 call sites.
- Legacy dashboard deletion remains gated on a declaration-by-declaration usage audit.
- No APK was built and no emulator was run.


## 2026-12-25 — Daily Plan Adhkar group cards and workflow isolation

- Replaced small inline group links in the daily plan with individual group cards showing name, dhikr count, completed count, percentage and progress.
- Preserved group-specific counters/progress contexts, opening behavior and drag-reordering.
- Restricted automatic external Quran-source collection/publishing to changes in its Quran package-builder script; manual dispatch remains available. Adhkar-only pushes no longer trigger it.
- No APK or emulator run. Exact-head no-APK verification pending.


## 2026-12-25 — Appointment source preservation

- Fixed appointment editing to retain the rule's actual storage origin (routine versus scheduled), instead of inferring it from whether recurrence is one-time.
- This protects recurring weekly/monthly/yearly scheduled entries from being routed through the routine editor/update path.
- Exact-head no-APK verification pending; no APK or emulator run.


## 2026-12-25 — Daily Adhkar target and progress integrity

- Fixed group-specific target propagation into the reader so displayed targets, ijtihadi group rules and session completion checks use the same value.
- Removed unscoped-count fallback from group completion summaries to prevent cross-group progress leakage.
- Made manual in-plan counter reset preserve cumulative daily totals; session completion resets only active counters and, for unscoped sessions, only the current session members.
- Previous-day progress remains date-isolated; closure snapshots retain cumulative and active Adhkar ledgers.
- Added reset-isolation coverage. Exact-head no-APK verification pending.

## 2026-12-25 — Daily adhkar schedule wording
- Clarified the adhkar rule editor section as **موعد ظهور الذكر** and renamed the optional end date to **تاريخ انتهاء التكرار**. Clarified that one-time entries appear once on the selected date. Scheduling behavior and persisted recurrence rules are unchanged.

- Improved narrow-screen readability in adhkar landing rows: long subgroup and saved-group names now wrap to two lines with ellipsis instead of competing with count and reorder controls.


## 2026-12-25 — Adhkar reader narrow-phone layout

- Added a compact reader-header layout below 380dp: metadata and controls share the first row, completion status moves to a second row, preserving the existing wider tablet layout and all actions.
- Audited V11 source/import mapping: 291 master rows become 288 canonical adhkar and 347 placements across 25 groups; overlapping memberships are retained and canonical selection deduplicates them. No sacred text, source, virtue, or count wording was changed.


## 2026-12-25 — Narrow reader and weekly schedule fixes

- Removed a stray trailing source token in `AdhkarReadingCard.kt` reported by Kotlin compilation.
- Wrapped weekly recurrence day chips into two rows for narrow screens; day order and selection behavior are unchanged.
- Exact-head verification pending. No APK or emulator.


## 2026-12-25 — CI correction
- Removed the invalid trailing escape from `AdhkarReadingCard.kt` after CI identified the Kotlin EOF syntax error.
- Confirmed weekly day selection is laid out as two rows on narrow screens.


## 2026-12-25 — Daily Adhkar verification
- GitHub Actions run `51761583136` passed on exact `main` head `7c899d9`: Kotlin compilation, unit tests, Android test compilation and lint succeeded.
- Source review confirms linked-group cards expose member/completed counts, percentage, progress, reorder and open actions; appointment management exposes active/paused filters, pause/resume and schedule-only deletion.
- No APK or emulator/instrumentation run. Visual acceptance on phone/tablet remains pending.

## 2026-12-25 — Build 33 test handoff

- Reserved build number 33 and updated the APK-only workflow to produce `azkar-build33-debug-apk` from the latest merged main code.
- Kept the existing stable debug signing secrets and certificate checks; the workflow assembles and verifies the signed APK only.
- No unit tests, instrumentation tests, or emulator tasks are part of this APK handoff.
- The V2/legacy boundary is documented in `docs/architecture/DAILY_PLAN_V2_LEGACY_BOUNDARY.md`: V2 is the only active Daily Plan UI; V1 code remains compatibility-only until its tests and migration dependencies are retired safely.
- Build run: [51777886625](https://github.com/Mohammedazizhedia/Azkar/actions/runs/51777886625). Artifact/signature verification pending at this entry.


## 2026-12-25 — Daily Plan V2 Adhkar audit

- Reconciled the active V2 Adhkar editor, grouped display, reader handoff, counters/progress, recurrence, and responsive layout against the relevant legacy branch families.
- Confirmed no required Adhkar behavior remains to be selectively merged; stale branch snapshots are superseded or outside scope. `main` remains the only active work path.
- No source code, build, emulator, or APK changes in this audit. Remote stale branch refs were not deleted because the available GitHub action set has no branch-delete operation.


- Daily Plan Adhkar creation now uses one entry point; one-time and recurring timing are selected in the editor, with Quran and Prayer flows unchanged.


- Improved the Daily Plan Adhkar picker hierarchy and shadow-free 3D card presentation; source repetition counts are visible on each dhikr card.

## 2026-12-25 — Text color controls and Daily Plan editor repair

- Added persistent, independently configurable colors for primary app text, secondary app text, and dhikr text inside Daily Plan reading cards. Existing theme defaults remain when a custom value is blank.
- Added color pickers to Appearance Studio; changes apply immediately and can be reset to the selected theme defaults.
- Enforced readable contrast against the active app/card surfaces before applying custom text colors.
- Fixed the malformed nested dialog structure in the Daily Plan Adhkar rule editor that caused cascading Kotlin compilation errors.
- Removed the extra dialog closure that caused the Compose editor body to compile outside its composable scope. Exact-head verification is pending; APK packaging is now explicitly requested and will follow a passing verification run. No emulator.

## 2026-12-25 — Daily Plan Adhkar card layout

- Kept all existing header data and settings; changed only the completion mark to filled/outlined states.
- Moved virtue/source into the counter row (right side), retained the target-first counter on the left, and placed the Tasbeeh button below.
- Preserved counter behavior and the separate ordinary-reader counter layout. Mapped card text to existing persisted color controls; completion green is limited to the header status while counter and Tasbeeh retain the selected accent.
- Added unit coverage for completion-state logic. Exact-head verification and APK packaging are being run; no emulator.

- Follow-up: the same virtue/counter row now retains virtue and source in focus mode too; the focused circular counter remains compact and interactive. Exact-head verification follows. [verify]


## 2026-12-25 — Build 36: Daily Plan Adhkar card and color pass

- Reserved Build 36 from the verified `main` head, including the dedicated Daily Plan Adhkar card layout and persisted app/adhkar text-color controls already committed on `main`.
- Preserve the existing card header, target-first counter, virtue/source placement, Tasbeeh action, and completion-status color isolation.
- Package an update-compatible signed APK using the pinned Debug signing certificate after exact-head verification. No emulator or device automation.
- APK artifact and signature verification are pending the GitHub Actions run.


## 2026-12-26 — Daily Plan group creation repair

- Corrected the Daily Plan Adhkar editor: a user can now select V11 dhikr placements, save the selected canonical dhikr IDs as one new group, name it, and link it to the plan in the same flow.
- Group membership stores canonical IDs only; it does not duplicate dhikr text, source, virtue, or other record details. Repeated placements of the same canonical dhikr are deduplicated before saving.
- Existing saved-group links and composite groups remain supported. This change does not alter Quran or Prayer authoring.
- Added domain coverage for groups populated with canonical dhikr IDs.
- Exact-head verification is pending. No APK or emulator has been run for this correction.


## 2026-12-26 — Daily Plan group cards connected

- Wired the dedicated Daily Plan Adhkar card into the active V2 linked-group presentation. Each linked group now renders its canonical V11 members as individual cards below the group summary, instead of showing only the summary and an “open group” action.
- Card counters read/write the selected date and group progress context; reset affects that context only. The agreed target-first counter, existing header, virtue/source row, Tasbeeh action, and custom card-text color role are retained.
- Group management now lists both canonical dhikr IDs and legacy placement-ID aliases so groups created from canonical V11 selections remain editable without breaking older groups.
- Exact-head compile/test/lint verification is still required. No APK or emulator.


- Follow-up: choosing an existing user group while selecting V11 adhkar now adds the unique canonical dhikr IDs to that group and schedules one group link. If the group is already linked on the selected date, its existing schedule is reused rather than creating a duplicate. Failed plan writes restore the previous group tree.
- One-off ungrouped V11 adhkar now also render through the dedicated Daily Plan card. Canonical duplicates already represented by a linked group are suppressed in the same section.


- Final compatibility pass: canonical group IDs now preview from V11 content, map back to one display placement when opened in the Adhkar reader, and remain editable alongside legacy placement-ID memberships. Grouped and ungrouped plan cards share the same active card component and persisted text-color roles.


## V12 source reconciliation — 2026-12-26

- Preserved the active 28 master-matrix groups and 579 placements; the 26 actual workbook tabs are retained separately in `source_sheet_projection`.
- Reconciled the actual tabs: 605 source rows -> 588 canonical placements after same-tab deduplication -> 591 after the approved 210 split. Nineteen master records absent from actual tabs retain their original matrix memberships.
- The 210 split appears in the 26-tab audit projection at positions 17–20 of `أذكار وأدعية الصلاة`; no active group taxonomy change is applied pending approval.
- Importer uses active matrix local numbers and skips the V11-only Al-Mulk guard for V12 record 69.
- Quran text gate remains open: 181 referenced records, 27 with omission markers. No text was guessed. Exact-head verification is queued/running; no APK or emulator.
- Audit: `docs/content/V12_SOURCE_MEMBERSHIP_AND_QURAN_AUDIT_2026-12-26.md`.
## Unreleased — 2026-12-26 (Daily Plan Adhkar card header correction)

- Removed the duplicate target/achieved value from the card header; the header now communicates completion status only.
- Changed the incomplete status label to **غير مكتمل**; the dedicated counter row remains target-first (`target / achieved`).
- Kept the virtue/source alongside the counter and the tasbeeh action below it. No counter, target, storage, or navigation behavior changed.
- Source update committed to `main`. Compilation and tests are pending; no APK or emulator run.

## 2026-12-26
- Daily Plan Adhkar card: clarified completion state with a larger filled-green/empty-outline circle beside the existing status label; no other header fields changed.
- Daily Plan card: added a centered white check mark inside the filled green completion circle.


## 2026-12-26 — Editorial status import

- Added explicit editorialStatus to all 388 V12 canonical records: 90 verified, 252 under review, 39 ijtihad, 7 rejected.
- Updated the V12 importer to respect explicit editorial status.
- Extended the Android asset-import test with status assertions.
- This is status integration only; source text/count/context corrections remain the next step. No APK or emulator run.


## 2026-12-26 — V12 text corrections

- Completed 14 previously incomplete Quranic texts and removed stray ellipses from 10 complete verses.
- Completed full text for records 305, 343 (istikhara source corrected to Bukhari 1166), and 350 (Arafah; grade remains disputed).
- Marked partial duplicates 52→53, 159→158, and 344→343 for consolidation; record 342 remains composite.
- Updated status counts: 90 verified, 252 under review, 39 ijtihad, 7 rejected.
- No records/groups deleted or moved; no APK or emulator run.


## 2026-12-26 — Daily-plan adhkar card text themes

- Added six preset text colors (emerald, blue, turquoise, purple, burgundy, amber) to card appearance settings.
- Kept saved custom text color and the manual HEX picker.
- Preserved the existing header, target-first counter, card geometry, and completion indicator behavior.
- Verification pending; no APK or emulator run.


## 2026-12-26 — Daily Plan verification

- Fixed Quran weekly recurrence and end-date validation.
- Exact-head CI passed: Kotlin compilation, unit tests, Android test compilation, and lint (`c965427`, run `51944339465`).
- No APK build or emulator run; device acceptance remains pending.


## 2026-12-26 — Daily Plan Adhkar group-first correction
- Fixed the creation-flow gate: the group-name confirmation is now the only visible dialog before the V11 tree selector.
- New-group creation uses one collapsed-by-default hierarchy for full sections, subgroups, and individual dhikr; legacy split selection and destination-group controls are hidden from this path.
- Saves one named canonical user group and links it through the existing V2 schedule/closure path. Exact-head verification is pending.


## 2026-12-26 — Daily-plan adhkar authoring isolation
- Replaced the active `DailyPlanAdhkarRuleEditorDialog` implementation with a dedicated group-first component in `DailyPlanAdhkarGroupFirstDialog.kt`.
- Renamed the former mixed implementation to `LegacyDailyPlanAdhkarRuleEditorDialog`; it is retained only for editing previously linked legacy groups and is not used for new-group creation.
- The new flow confirms the group name first, then supports selecting complete V11 sections, subgroups, or individual dhikr, schedule placement, time, and recurrence.
- Selection persistence uses all selected source placements, including selections hidden by the current search filter.
- Static isolation check: the new component contains no legacy link/composite-group authoring state or repository access.
- Device validation and Android compilation remain pending; do not treat this change as fully verified until CI and a device test pass.


## 2026-12-26 — Daily Plan adhkar group system replacement
- Removed the mixed legacy adhkar editor and its legacy group-link/composite-group authoring API.
- New groups are now stored directly as V2 plan members using a unique plan-group ID and a persisted group name; the Daily Plan no longer reads or writes the old global user-group tree.
- New-group entry points clear any stale edit target and increment a creation-session key. Selection state starts empty for every new group; there is no existing-placement lock or forced checkbox state.
- Section, subgroup and individual selection toggles are reversible. Search filtering does not discard selected members, and canonical dhikr IDs are de-duplicated before save.
- The rule store purges legacy group-link/member items from active routines, scheduled rules and date overrides when loading; unrelated ungrouped adhkar and plan records are retained.
- Group cards, member lists, counters and group opening now resolve from the V2 plan members themselves. Saved group targets and names are persisted with each member.
- Added an Android instrumentation test for new group metadata round-trip and legacy group-item purge.
- Verification gate: run unit tests, Kotlin compilation, Android test compilation and lint. No APK build or emulator run is authorized or claimed by this change.


## 2026-12-26 — Unified adhkar group editor kickoff
- Added the closed implementation contract for one shared create/edit flow across Daily Plan and user-created adhkar groups.
- Requirements include clean creation state, editable membership, reversible selection, inline addition of a personal dhikr, and removal of duplicate legacy editors after migration.
- Preserved separate persistence adapters where required; no canonical content taxonomy or existing dhikr data was changed.
- Implementation and verification are pending. No APK or emulator run.


## 2026-12-26 — Unified group editor implementation
- Added one shared reversible member picker for Daily Plan and global user-created groups, including section/subgroup bulk selection and drag ordering.
- Merged global group details and membership editing into one editor; removed the duplicate member-edit path.
- Added atomic group create/update persistence and regression tests.
- Added inline personal-dhikr creation in the global group editor; saved records are immediately selected and remain canonical in the personal library.
- Daily Plan group selection now includes personal-library dhikr via stable references while keeping its V2 plan-owned persistence.
- CI is pending on main commit `5d4456e393133b56fbf68c6de02a9be94f9f2fa1`; no APK or emulator run.

## 2026-12-27 — Unified adhkar group creation
- Daily-plan group creation now writes to the same V12 user-group repository as the main group-management screen.
- Daily-plan rule items and shared group records use one group ID and canonical dhikr membership.
- Closed missing V12 audit evidence fields and corrected a regression assertion for the Abu Dawud source citation.

## 2026-12-27 — Unified adhkar group consolidation and legacy isolation

- Unified Daily Plan and global group-manager persistence through the same V12 user-group controller/repository.
- Daily Plan new-group authoring now uses V12 source groups/subgroups as references; uncovered dhikr remain direct canonical membership, without duplicating source records.
- V12 is preferred for new plan placement/content resolution. V11 is retained only to read/edit already-saved V11 plan entries.
- Legacy plan-owned group IDs and nameless legacy group links are removed from active V2 rules only after archiving the original rule bundle in an inert recovery key. Progress keys and immutable closure snapshots are not deleted.
- Added tests for group/subgroup source references, direct-member fallback, partial selections, and legacy rule archive integrity.
- The one-time legacy global-group preference migration continues to archive V1/V2 payloads and clear old preference keys after verified V5 persistence.
- Historical date-keyed Daily Plan migration remains a separate open compatibility task; legacy mappers, payloads, journals, and closure readers remain until lossless migration is verified and committed.
- Exact-head verification is pending. No APK or emulator run.
- Added a cross-layer regression test for Daily Plan membership → shared group controller → persisted/reloaded user group, including V12 subgroup references and direct canonical IDs.
- Exact-main verification is triggered by the test commit; no APK or emulator run.


## 2026-12-27 — V12 full structural audit
- Added `docs/content/V12_FULL_AUDIT_2026-12-27.md` with record, group, subgroup, count, review-linkage, duplicate-candidate, and source-membership findings.
- No adhkar text, source, count, group, subgroup, or membership was modified. Existing 28-group taxonomy and 26-workbook-tab discrepancy remain approval-gated.


## 2026-12-27 — V12 audit regression coverage
- Fixed stale test expectations to distinguish 579 source-matrix placements from 589 runtime group references, and 42 source-derived subgroups from 44 total subgroups including the two curated runtime subgroups.
- Added regression coverage for master/runtime group membership parity, subgroup uniqueness and reference validity, required record evidence/count metadata, and preservation of six unresolved contextual duplicate pairs.
- No encyclopedia content or taxonomy was modified.


## 2026-12-27 — V12 duplicate candidate review
- Completed contextual comparison of all six normalized-text pairs and recorded pair-by-pair dispositions in the V12 audit report.
- Identified 225/305 as the only clear canonical-merge candidate; source IDs and group placements must be retained, and the unsupported benefit wording in 225 must be reconciled with its editorial review before the merge.
- Corrected subgroup-reference accounting to 432 total (410 source-derived + 22 curated runtime).

## 2026-12-27 — V12 duplicate 225/305 resolved

- Merged source record 305 into canonical record 225 using the existing `duplicateOf` alias model; source row 305 remains intact and is not deleted.
- Preserved both source IDs, count variants, original text/name/benefit/source metadata, and all three group placements.
- Corrected the unsupported sorcery/envy-specific benefit on canonical 225; preserved the original wording in `source_benefit_original`.
- Updated canonical count to 384 while retaining 388 source-history rows and four explicit aliases. Runtime canonical placements remain 586.
- Updated V12 audit and import regression coverage. No APK or emulator.

## 2026-12-27 — V12 daily ruqya structure and count cleanup

- Split the daily ruqya subgroup into Quranic verses first, then general ruqya and accompanying supplications.
- Corrected over-specific benefits for records 249, 252, 259 and 261; original benefit wording remains preserved.
- Replaced unsupported fixed-three defaults for those records with a one-time app default, retaining source count variants.
- V12 now has 45 subgroups (42 source-derived + 3 curated); the 432 subgroup references and 586 canonical runtime placements remain unchanged.
- Added regression coverage for subgroup membership and count preservation. No APK or emulator.

## 2026-12-27 — V12 count consistency sweep

- Aligned 32 additional records with completed editorial reviews that reject a fixed repetition count; the app default is now one.
- Including the four ruqya records corrected earlier, 36 records now use a non-prescriptive one-time default.
- Preserved all original count variants and source defaults; explicit ijtihadi counts for 136, 223 and 257 remain separate at three.
- Added tests for source preservation and imported runtime defaults. No content rows or group placements were deleted; no APK or emulator.


## 2026-12-27 — Side curtain UX update

- Removed hamburger-based opening and the empty-list manual-open action; curtain navigation is edge-swipe only.
- Added reverse edge swipe-to-close while keeping broad drawer gestures disabled to protect list scrolling and reorder gestures.
- Refined curtain category, subgroup, and action cards for a consistent rounded-card visual system and clearer active selection.
- Added drag-and-drop ordering for personal groups using the existing group repository; existing category/subgroup/dhikr reorder remains.
- Updated settings to describe and enforce edge-only navigation. Existing saved preferences remain backward-compatible.
- No APK/emulator; V12 JSON is out of scope.


## 2026-12-27 — Curtain legacy-layout removal

- Found and fixed a compatibility path that still rendered the old vertical category layout when a saved `LIST` or `COMPACT_LIST` preference was present.
- Removed the legacy presentation selector, standardized the drawer on the card presentation, and normalized future saves to that presentation.
- Updated shared action/personal-group and subgroup card styling while preserving existing navigation and ordering behavior.
- No new screen/path, JSON change, APK, or emulator.


## 2026-12-27 — Curtain legacy renderer removed

- Deleted the dormant old vertical-list renderer so the side curtain has one active card/grid layout.
- Removed duplicate category raise/lower menu commands; drag-and-drop is now the single category reorder method, with rename retained.
- Legacy saved presentation values no longer affect rendering, and the old layout selector is removed from settings.
- Preserved the existing route, saved ordering and data. No new screen/path, JSON change, APK, or emulator.


## 2026-12-27 — Daily Plan implementation audit

- Confirmed V2 Create/View/Achievement route, V12 name-first Adhkar group creation, V2 schedule persistence, Quran target cards/progress/completion, and V2 prayer defaults/custom-goal authoring.
- Removed dormant routine/non-routine axis-card controls and archived the unused legacy launch panel outside Android source sets.
- Added visible explanation for unverified V1 migration data and fail-closed dates. Legacy data remains preserved; the V1 dashboard is not reconnected.
- Remaining: named multi-target Quran groups, one shared schedule-editor component, complete prayer reminder sequence, V12 importer test parity, and device acceptance.
- Latest known verification (52097971973) compiled Kotlin but failed 11 V12 importer/content tests; 228 tests passed. No APK or emulator.


## 2026-12-27 — Daily Plan V12 source blocker

- Confirmed why V12 adhkar content does not load: 406 master rows are declared as 388 source records; the importer rejects the inconsistent source before installing the package. Canonical count is 395.
- Found 12 group membership and 11 subgroup coverage mismatches beyond the header count issue.
- Added a visible source-import diagnostic to the Daily Plan Adhkar creation card. JSON and importer validation remain untouched. 

## 2026-12-27 — V12 أدعية الأنبياء
- إضافة فرع موضوعي «أدعية الأنبياء» 🕊️ يضم 30 موضعًا قرآنيًا موجودًا في المكتبة عبر 13 نبيًا.
- إضافة `icon: "🕊️"` إلى تعريف الفرع وإظهار الرمز في قائمة الفروع.
- الحفاظ على السجلات الموحدة ومصفوفة المصدر والأعداد والنصوص دون نسخ أو إعادة تصنيف. 

## 2026-12-27 — أيقونات المجموعات ومراجعة أدعية الأنبياء
- إضافة رموز تعبيرية دلالية إلى 28 مجموعة رئيسية و109 فروع في JSON وعرضها من المصدر في قائمة الأذكار.
- مراجعة فهرس أدعية الأنبياء وإزالة تكرار جزئي للسجلين 61 و65، وإضافة الدعاء النبوي الجامع 12 الثابت في الصحيحين؛ الإجمالي 32 موضعًا.
- توسيع اختبارات استيراد V12 لتغطية الأيقونات وفهرس أدعية الأنبياء.


## 2026-12-27 — Deep Obsidian Matte Home isolation

- Confirmed Deep Obsidian Matte as the Home visual direction: matte near-black / warm ivory with restrained non-glossy gold; light mode uses warm ivory and muted gold.
- Removed the duplicate legacy «ورد اليوم» hero; the single canonical «الخطة اليومية» card remains and retains its live V2 progress and task preview.
- Removed the duplicate «آخر موضع قراءة» card; the Quran quick-access card remains the single resume entry and still displays the saved page.
- Replaced Aurora-named Home card renderers with Deep Obsidian Home progress/action renderers and removed the Emerald/Aurora-specific Home background branch.
- Preserved the existing Home route, actions, data, Home Studio overrides, image background support, and all non-Home routes. No new screen, route, source path, JSON edit, or V1 data deletion.
- Historical V1 data and verified-migration safeguards remain isolated in their existing migration layer; they are not rendered as a fallback Home dashboard.
- Verification/device acceptance pending on the exact commit. No APK or emulator.


## 2026-12-27 — إغلاق الرئيسية وتجهيز APK التالي

- إغلاق تنفيذ Deep Obsidian Matte للرئيسية وعزل البطاقات القديمة ومرئيات V1 المكررة.
- نتيجة التحقق على e18d01c4d8e845d2918194dedfbeb90a4c1a12b1: 228 اختبارًا ناجحًا و11 اختبارًا فاشلًا في استيراد V12؛ اكتمل Kotlin compilation وAndroid test compilation وLint.
- لم يتغير JSON ولم يُبنَ APK. الخطوة التالية هي استلام V12 الجديد، دمجه، إغلاق فجوات الاستيراد، ثم إخراج APK القادم بتوقيع Debug الثابت القابل للتحديث.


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
- Added docs/UNIFIED_ADHKAR_COUNTER_SYSTEM_SPEC.md as the approved implementation contract. This is a specification/documentation checkpoint, not a claim that the code is already shipped.

## 2026-12-27 — Legacy settings retirement rule
- Spec now requires a one-time verified migration, then retirement of old operational-day controls and runtime reads. The shared setting is the sole live source; no parallel legacy/new settings. Unrelated preferences and counter history remain preserved.

## 2026-12-27 — Prayer-aware operational-day implementation
- Added a shared app-wide setting with three choices: midnight, Fajr-to-Fajr, and Maghrib-to-Maghrib.
- Fajr/Maghrib boundaries are calculated from saved prayer times and the configured prayer timezone, not hard-coded hours.
- Added one Settings selector, one-time legacy preference migration with verification, and new-value precedence.
- Daily Plan and home weekly adhkar activity now derive dates from the shared operational-day resolver.
- Added instrumentation coverage for migration and retained exact boundary unit tests. Counter unification and full CI verification are still pending; this checkpoint is not a completed release.

## 2026-12-27 — Counter integration checkpoint
- Canonical lifetime writes now run through a serialized IO path; the same event ID is used for activity history and lifetime idempotency.
- Completion undo now reverses the canonical lifetime total.
- Home now shows the daily net adhkar activity and all-time total; weekly activity and streak use the selected prayer-based operational day.
- Daily total is still derived from the bounded activity history (20,000 events). A durable daily aggregate ledger and full cross-store transactional guarantees remain pending.

- Completion hide/dismiss day keys and plan deep-link defaults now follow the shared operational date. Fajr/Maghrib options require configured prayer times.

- Preference migration now runs off the UI thread; operational-date lookups reuse the loaded shared mode, and plan deep links wait for it before selecting a default date.

## 2026-12-27 — Durable operational-day daily total
- Added a SQLite daily aggregate and persistent event-ID ledger. Duplicate events are ignored transactionally; decrements adjust the active operational date without deleting earlier dates.
- Home now reads its daily total from the durable aggregate. The weekly visualization continues to use the bounded analytics history; the app-wide lifetime total remains the sum of persisted canonical lifetime totals.
- Cross-store atomicity for daily, canonical lifetime, and app-wide lifetime totals remains a final hardening item.

- Removed the obsolete Daily Plan-only operational-day store; legacy preference access is now limited to the one-time verified migration in the shared repository. Added a regression test for preserving corrupt legacy values.

- Moved canonical lifetime baseline reconciliation to IO so opening/scrolling the adhkar list does not synchronously commit counter preferences on the UI thread.

## 2026-12-27 — Atomic daily and lifetime counter ledger
- Daily operational totals, canonical lifetime totals, and app-wide lifetime total now update atomically in SQLite using one persistent event ID.
- Added one-time migration of legacy canonical totals and placement baselines without fabricating past daily totals. New lifetime updates no longer split across independent preference writes.
- Unified ordinary adhkar, Daily Plan, focus, decrement, and completion undo event paths. Reset and hide remain presentation/progress operations and do not erase lifetime totals.
- Added regression coverage for atomic totals, replay protection, migration, decrement, rollover, and restart persistence. CI verification remains pending.

- Lifetime counts are retained even if prayer-date resolution is unavailable; the daily bucket is withheld rather than assigned a fabricated calendar date. Core aggregate persistence now precedes optional activity-history persistence.

- A single event ID is shared across placement progress, Daily Plan progress, undo, activity history, and aggregate persistence for accepted counter actions. Daily/canonical/app-wide totals update atomically; placement progress remains in its existing store.


## 2026-12-27 — Kotlin integration repair; exact-main verification requested

- Fixed the home dashboard contract by passing its operational-day history map from the owning app state; weekly activity/streak calculations now receive their actual input.
- Fixed linked Glance widget canonical identity to use the content model's canonical `id` (the model does not expose `canonicalDhikrId`).
- Removed the obsolete Daily Plan-only operational-day preference reader from reminder scheduling. The scheduler now reads `OperationalDaySettingsRepository` and uses the shared resolver; when Fajr/Maghrib prayer settings cannot resolve the date, reminders are withheld instead of silently falling back to midnight.
- The prior verification run `52145901011` failed at Kotlin compilation. Its actionable diagnostics were these three integration defects; follow-on type-inference errors in the dashboard were cascading from the missing history parameter.
- Re-run Android unit tests, Android test compilation, Kotlin compilation, and debug/release lint on the repaired `main`. No APK and no emulator.


## 2026-12-28 — Quran Reader page transition

- Fixed the native Pages loading path so it no longer clears the current QVP page before reading the next one.
- The new page and letter sidecar become visible together after successful loading; stale-page interactions are disabled during replacement, and a failed read preserves the last readable page.
- Updated Quran Reader interaction specification and project tracking. Source-level change only; Android build and device acceptance remain pending.


## 2026-12-28 — Expanded Mushaf viewport

- Expanded/focus stages now use QVP fill-height layout to use available page viewport height without stretching glyphs or changing the printed page aspect ratio. Default stage remains unchanged.
- Visual device acceptance and Android compilation remain pending.


## 2026-12-28 — Explicit Quran Pages/Text reader choice

- Added a persisted Pages/Text viewer choice to Quran appearance settings. Pages is the default; Text is an intentional alternative.
- Pages mode now stays in a page-loading/error state instead of temporarily falling back to ayah cards when the native page is not ready.
- Kept the current rendered page visible during destination reads and ignored late results for superseded page requests.
- Android compile and device validation are pending; no APK or emulator run.


## 2026-12-28 — Quran viewport-fit audit correction

- Audited QVP v0.11.0 fit behavior: `fillHeight` changes line leading only; it does not scale the printed page up. The prior “Expanded Mushaf viewport” note must not be read as proof that screen utilization improved.
- Corrected the reader source comment and recorded the actual implementation gate: width expansion with safe vertical pan and preserved page-turn/ayah gestures.
- No runtime behavior changed in this audit. No Android compile, APK, emulator, or device acceptance was performed.


## 2026-12-28 — V13 is the only active encyclopedia
- Decision: V13 is the sole active/runtime encyclopedia and the only version eligible for activation, approval, or rollback through the content-management UI.
- V12 remains preserved as an internal historical archive only. It is excluded from active fallback, staged selection, approved-version history, import into the current workflow, activation, and rollback. No V12 archive files are deleted.
- If V13 cannot be read or installed, the app reports the V13 loading error and does not silently display a legacy V12 package.
- Non-V13 user imports may remain saved as drafts for later processing, but cannot replace the active V13 package.
- Keep the V13 content version label `encyclopedia-v13`. Its stable record IDs intentionally retain the `encyclopedia-v12-` lineage prefix to preserve counters, favorites, notes, and sessions; this is ID compatibility, not V12 content.
- Runtime fallback and content-management selection/activation guards were updated on `main`. Verification is pending; no APK or emulator run was requested or started.


## 2026-12-28 — Quran reader viewport

- Added QVP-native MAGNIFY presentation for expanded/focus stages while retaining the saved zoom setting in normal mode.
- Added compact stage controls and a return control in full focus.
- Added edge-swipe page-turn routing while preserving horizontal pan within a magnified page.
- Source-only update; compile/CI and device acceptance remain pending. No APK or emulator run.


- Requested verification-only CI for the QVP viewport source changes. The workflow is configured to skip APK and emulator jobs for the [verify] trigger.


- Guarded deferred QVP zoom application against stale page/mode requests.
- Tightened expanded-stage footer widths for narrow screens.

- Verification request: run Kotlin/unit tests, Android test-source compilation and lint only; no APK or emulator.
