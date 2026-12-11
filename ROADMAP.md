# Azkar — Active Engineering Roadmap

**Updated:** 2026-12-11 14:38 UTC  
**Baseline:** `main` at `189c471dcf6932bc8c57a896dddc6657093b8651`.  
**Current source integration candidate:** [Draft PR #122](https://github.com/Mohammedazizhedia/Azkar/pull/122), head `482ccab0eae376978a325f9b3904907f127f6571`; exact-head CI run #48786019437 failed Kotlin compilation (APK skipped). **Documentation/archive candidate:** [Draft PR #121](https://github.com/Mohammedazizhedia/Azkar/pull/121); then-current head `214a22e1d71f5419734ddeabce65ac4700b1c810` passed run #48800507434; subsequent blueprint, ledger and register commits require a fresh exact-head run.  
**Rule:** workstreams may proceed in parallel only when they do not edit the same files or shared data contracts. Every percentage is a scoped estimate, not whole-app completion.

## 0. Recovery checkpoint — 2026-12-11 12:31 UTC

- Live Git inventory at 14:08 UTC: 106 branches / 95 PRs / 24 open PRs. The archived 103-branch inventory is the pre-consolidation snapshot.
- Nine status snapshots match their original blobs exactly. Eight formerly unclassified branches are reviewed as superseded and retained; no refs were deleted.
- Issue #1 now routes to this roadmap; its previous body is preserved in the archive.
- Branch review: [BRANCH_REVIEW_2026-12-11.md](docs/archive/project-consolidation-2026-12-11/BRANCH_REVIEW_2026-12-11.md).
- Recovery audit: [PROJECT_RECOVERY_AUDIT_2026-12-11.md](docs/PROJECT_RECOVERY_AUDIT_2026-12-11.md).

See [Feature Source of Truth](docs/FEATURE_SOURCE_OF_TRUTH.md) for the per-feature file map, exact candidate status, dependency rules and mandatory double-revision process.

## 1. Current workstreams

| Workstream | Current estimate | Tracking | Next focus |
|---|---:|---|---|
| Project recovery / documentation consolidation | In progress | This branch | Establish one current state, roadmap and handover; preserve old snapshots. |
| Data integrity, corruption recovery and stable Dhikr identity | 10% | [#114](https://github.com/Mohammedazizhedia/Azkar/issues/114), related #11/#13/#14 | Audit stores, atomic writes, recovery states, migration rollback and failure-injection tests. |
| Local security, privacy and encrypted backup foundation | 5% | [#115](https://github.com/Mohammedazizhedia/Azkar/issues/115) | Threat model and data-flow inventory first; no schema migration or cloud sync before a safe plan. |
| Encyclopedia manager, placement operations and Hijri occasions | 60% | PR #103–109 candidate | Complete the full manager UI: canonical/personal edit rules, group/subgroup operations, move/copy/reorder, independent placement settings, count/progress snapshots, and explicit occasion-to-plan user confirmation. Current branch screens are partial and not on main. |
| V11 import reliability | 60% | [#4](https://github.com/Mohammedazizhedia/Azkar/issues/4) | Verify JSON/CSV/multi-sheet XLSX picker-to-stage flow with real workbook and Android SAF providers. |
| Encyclopedia editorial/religious review | 20% | [#8](https://github.com/Mohammedazizhedia/Azkar/issues/8) | Human source-by-source review; technical import status is not religious authentication. |
| Main UX and navigation redesign | 30% | [#2](https://github.com/Mohammedazizhedia/Azkar/issues/2) | Density, navigation hierarchy, RTL and phone/tablet acceptance. |
| Settings Studio | 45% | [#6](https://github.com/Mohammedazizhedia/Azkar/issues/6) | Map every control to persisted behavior; typography, reset/inheritance and RTL tests. |
| Cross-app visual system | 35% | [#7](https://github.com/Mohammedazizhedia/Azkar/issues/7) | Coherent matte black/gold and white/gold system, card tokens, contrast and responsive layouts. |
| Daily Plan / Dhikr / Hijri | 70% | [#23](https://github.com/Mohammedazizhedia/Azkar/issues/23), [#24](https://github.com/Mohammedazizhedia/Azkar/issues/24), [#25](https://github.com/Mohammedazizhedia/Azkar/issues/25) | Finish reminders, rollover, selection, visibility/undo, reports and device checks. |
| Prayer visual redesign | 20% | [#27](https://github.com/Mohammedazizhedia/Azkar/issues/27), PR #102 spec | Compact dashboard, unified Hijri/Gregorian calendar, per-prayer adjustments; preserve calculation/scheduling logic. |
| Prayer / Adhan / reminder reliability | 15% | [#10](https://github.com/Mohammedazizhedia/Azkar/issues/10), [#116](https://github.com/Mohammedazizhedia/Azkar/issues/116) | Reboot, timezone/DST, Doze, permissions, audio URI/focus and real delivery tests. |
| Quran / Mushaf integrity and offline reader | 75% | [#5](https://github.com/Mohammedazizhedia/Azkar/issues/5) | App-side signed catalog fetch, download/install, rollback, offline reading and device acceptance. |
| Widget Studio / Glance | 35% | [#15](https://github.com/Mohammedazizhedia/Azkar/issues/15), [#119](https://github.com/Mohammedazizhedia/Azkar/issues/119) | Instance isolation, lifecycle, resize/reboot, Quran wird, actions and physical acceptance. |
| Outside-app bubble | 80% | [#48](https://github.com/Mohammedazizhedia/Azkar/issues/48) | Service lifecycle, overlay permission revocation, restore and OEM behavior. |
| In-app bubble / Chain of Bubbles | 75% | [#70](https://github.com/Mohammedazizhedia/Azkar/issues/70) | Reading behavior, full-text layout, chain consistency and gesture conflicts. |
| Bubble lifecycle / gestures / accessibility | 60% | [#120](https://github.com/Mohammedazizhedia/Azkar/issues/120) | Reboot, foreground/background, drag/swipe/tap/long-press, TalkBack and target-device acceptance. |
| Optimization | 60% | PRs #92–95, #98–101, #110 | Consolidate tested improvements; add performance baselines; review cleanup safely. |
| MainActivity decomposition | 15% | PRs #103–109 | Review one dependency chain; separate state/navigation/services with tests, not cosmetic file moves. |
| Accessibility / responsive/device certification | 10% | [#117](https://github.com/Mohammedazizhedia/Azkar/issues/117) | RTL, Arabic shaping, scaling, TalkBack, contrast, landscape/split-screen and device matrix. |
| Native HarmonyOS and platform parity | 0% | [#118](https://github.com/Mohammedazizhedia/Azkar/issues/118) | Separate ArkTS/ArkUI architecture and buildable native vertical slice; Android compatibility is not native parity. |

## 2. Execution order and parallel lanes

### Gate A — stabilize the project baseline

- Finish this documentation consolidation.
- Keep one canonical active state/roadmap/handover.
- Preserve all old snapshots and branch SHAs.
- Reconcile the master GitHub roadmap issue #1 after this branch is reviewed.
- Do not add new workstreams while the active ones are being reconciled.

### Gate B — protect data and import

- Audit persistent stores and corruption behavior (#114; issues #11/#13/#14).
- Review regression tests in PR #97.
- Verify actual JSON/CSV/XLSX file-picker-to-stage flow (#4).
- Keep V11 and every source row unchanged; no silent repair or guessed identity migration.
- Start the local security threat model (#115) in parallel, but do not migrate plaintext data before backup/rollback design.

### Gate C — consolidate code work safely

- Review #103/#104–109 as one dependent MainActivity chain; do not merge the stacked PRs individually.
- Review #99/#110–112 as one dependent prayer chain; preserve its midnight/date mismatch guard.
- Review #95 (Quran IO), #101 (Daily Plan indexes), #97 (storage tests), and #92–94 (cleanup) independently before combining.
- Do not merge #98 separately from its successor candidate #103.
- Do not port closed/diverged branches wholesale.

### Gate D — complete user-facing workflows

- Daily Plan, Dhikr management, reminders, undo and Hijri occasions.
- Settings Studio, fonts, typography, global/per-screen theme inheritance and RTL.
- Prayer dashboard redesign and calendar integration, without replacing prayer calculations or alarm scheduling.
- Bubble, curtain, widgets and Quran reader refinements on separate file ownership lanes.

### Gate E — reliability and platform acceptance

- Prayer/Adhan reliability across reboot, timezone changes, Doze and OEM battery policies.
- Signed Quran catalog download, integrity checks, install/rollback and offline reading.
- Widget and bubble lifecycle, permissions and accessibility.
- Phone/tablet responsive UI, TalkBack, Arabic typography and contrast.
- Native HarmonyOS remains a separate implementation and acceptance track.

## 3. Acceptance rules

- CI must pass on the exact final commit of each candidate PR.
- Review the complete diff and affected call sites before removing code.
- Preserve counters, notes, favorites, groups, ordering, prayer settings/history, Quran position and widget configuration.
- No APK/Release dispatch, app identity change, version/build change or signing migration without separate explicit approval.
- CI is not device acceptance. No feature is marked fully accepted until the required Android phone and Huawei MatePad tests are recorded.
- Percentages remain scoped estimates and must be updated only with evidence.


## 4. Controlled reconstruction workstream — selected

- Follow [REBUILD_BLUEPRINT.md](docs/REBUILD_BLUEPRINT.md) and record every file in [the reconstruction ledger](docs/rebuild/FILE_LEDGER.md).
- First unit: REBUILD-001 — Dhikr identity, placement lifecycle, counters and group/subgroup hierarchy. Do not code until Pass A (current main and live candidate) and Pass B (archive/historical branches) are both reconciled.
- Initial findings: PR #122 contains a domain Move helper that preserves placement ID, but its membership-matrix persistence path currently rebuilds a destination placement with a new ID even when the UI describes the action as Move. Empty group/subgroup definitions are not independently persisted. Copy count behavior is not unresolved: the approved 2026-12-10 rule snapshots the source placement's effective count into the copied placement.
- Retain the stable-sort optimization from PR #122 for later acceptance: the candidate replaces an O(n²)-prone comparator with stable O(n log n) sorting. It remains subject to exact-head CI and regression tests.
- PR #122 remains unmerged and its exact-head Kotlin CI failure must be corrected before it can be considered for integration. No merge or APK build is authorized by this workstream.


### REBUILD-001 — latest audit result (2026-12-11 14:45 UTC)

- Pass B identified historical ancestry: order-scope and import-utility branches are already ancestors of #122; do not treat branch names/dates as evidence of a newer implementation.
- P0: source «موثوق»/`verified` is still imported as human `EditorialStatus.VERIFIED` in both JSON and XLSX paths, contrary to the V11 audit ledger. Separate provenance claims from editorial review and prevent unverified repetition counts from activating.
- P0: UI-level Move creates a new placement ID; move must preserve the existing placement identity and its progress. Copy must create a new ID and independently snapshot the effective count (existing repository helper supports this policy).
- P0: empty group/subgroup definitions are not independently persisted; `groupOrder` alone is insufficient. Separate group definitions with stable IDs, parent, title, order and empty-state.
- Preserve current-main XLSX fail-closed and secure parser protections. Retain candidate matrix projection/count tests selectively.
- No coding until archive and persistence round-trip review are complete. Details and exact blob SHAs are in `docs/rebuild/FILE_LEDGER.md`.


### REBUILD-002 — file import pipeline

- Current main/#122 share `ContentImportFormat`, `StrictUtf8`, robust CSV parsing and bounded SAF read on IO. Keep current main's strict parsing and security boundaries; the older import-fix branch is superseded.
- Not yet accepted: full SAF provider round-trip and the user's previously reported failing file. Reproduce with a real fixture before changing import code.

### REBUILD-001 — data identity / hierarchy gate update

- Move identity affects progress, favorites, notes, personalization, count overrides, ordering and visibility history because these are keyed by placement ID. The current matrix Move path can orphan them by assigning a new ID.
- Move/Copy intent must be explicit. Schema v1 must be migrated carefully before adding first-class empty group/subgroup definitions or source-claim fields. Imported «موثوق» must not equal editorial VERIFIED.
- Existing visibility history is already integrated; do not rebuild it from the older redesign branch.


## Controlled reconstruction — feature audit queue (2026-12-11 15:00 UTC)

| Work unit | Current result | Gate before implementation |
|---|---|---|
| REBUILD-001 Dhikr identity/groups/import provenance | P0 blockers found | Explicit Move/Copy contract, durable group tree, source-vs-editorial schema migration, repository/UI round-trip and crash recovery tests |
| REBUILD-002 File import | Parser pipeline exists; reported failure unreproduced | Test actual sample through SAF provider-to-staging; preserve current strict parsers |
| REBUILD-003 Daily Plan/Hijri | Core already integrated; candidate index optimization | Validate rollover, scheduler, timezone, archive immutability, session links and Android tests |
| REBUILD-004 Prayer | Candidate contains countdown isolation/resolver/header extraction | Keep countdown scoped, verify RTL/accessibility and all calculation/scheduling boundaries; implement design spec separately |
| REBUILD-005 Quran | Offline installer/worker/page store present; candidate moves package IO off main | Verify signatures, licensing, page mapping, offline install/update/rollback and device storage |
| REBUILD-006 Bubbles/curtain | Main already has core features | Lifecycle, permissions, gestures, accessibility, OEM restrictions and battery tests |
| REBUILD-007 Widgets | Glance/Studio/actions present, but fixed catalog and limits | Import/export, template model, concurrency, resize and device tests |
| REBUILD-008 Settings/design | Broad customization model/UI exists | Token coverage, global font weight/width, WCAG contrast, preview rollback and phone/tablet tests |
| REBUILD-009 HarmonyOS | No native module | Define platform contracts and ArkTS/ArkUI scope before implementation |

Continue double revision per work unit. Do not rebuild already integrated capabilities or bulk-port historical branches. No application-source implementation has started under the new ledger.


### REBUILD-011 — Data security / backup / sync

- High-priority gap: no application encryption, Keystore/HUKS key wrapping, app lock, encrypted backup/restore or WebDAV/Nextcloud sync found. `allowBackup=true` without explicit rules requires review.
- Follow `docs/rebuild/DATA_SECURITY_SYNC_PROPOSAL.md`; first complete data inventory/threat model and migration tests. No security code or manifest change until safe rollback and backup policy are designed.

### REBUILD-012 — Localization and RTL/LTR

- Only Arabic resources are present and root Compose direction is forced RTL. Implement resource-based Arabic/English UI and dynamic direction based on selected/device locale; keep speech locale independent from UI locale.
- Add full date/time, widget, notification, accessibility and process-recreation tests for both locales.


### REBUILD-001A — group taxonomy domain foundation

- Draft PR #123 adds a pure `ContentGroupDefinition` model and tests for empty groups, parent hierarchy and stable ordering.
- Wait for exact-head CI. If it passes, the next task is a separate double revision of the v1 codec/store and a v1 fixture/migration test design. Do not wire schema v2 or UI in the same task.


### Schema v2 compatibility gate — added 2026-12-11

- Main strict schema v1 rejects `groupOrder` and placement `occasionTriggers`. PR #122 adds both fields but keeps schemaVersion 1. Do not accept this as-is. Define and test the supported v1 input variants, then add explicit v2 with first-class group definitions, preserved occasion triggers, source provenance and editorial review events.
- First additive domain model is Draft PR #123. Wait for exact-head CI before beginning codec/store work. The next task requires a new double revision of main/candidate v1 codec, schema files, staged/approved package store and all fixture tests.

### Quran and Prayer archive requirements still open

- Quran: actual recitation/tafsir content packages, analytical-card mode, multi-Ayah selection and export to a custom Dhikr group need explicit scope and licensing review.
- Prayer: reconcile follow-up default enabled state, remove inferred missed reason, decide NOT_YET notification action and implement the requested RTL Fajr-to-Isha arc separately from the existing solar arc.


### Live repository checkpoint — 2026-12-11 15:15 UTC

- Inventory: 107 branches / 96 PRs / 25 open. Preserve old branch index as a historical snapshot.
- PR #121 documentation branch is still Draft; latest head requires exact-head CI confirmation. PR #122 remains Draft and fails Kotlin compile. PR #123 is the first additive domain-model PR; exact-head CI #48810070199 is in progress.
- Do not start the next persistence file until PR #123 CI is complete and the v1/v2 codec/store migration review is reconciled.


### V11 source provenance and importer regression

- Adopt GitHub V11 asset over the Dropbox file whose filename says V11 but internal title says V10. The only content delta is Quranic wrapper normalization; do not treat it as a count or grading update.
- Keep source reliability claims separate from editorial review. All custom_count values are blank; do not invent them.
- The Dropbox V10 XLSX binary remains unparsed and may be relevant to the user's reported import issue. Validate with an actual file fixture before changing importer code.
