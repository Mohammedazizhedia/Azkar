## 2026-12-25 — Current-main implementation reconciliation

This section supersedes older pending labels below where the current `main` source now contains the implementation.

- [x] Durable visibility history: domain operations, bounded SharedPreferences persistence, history dialog, hide/restore/show-all recording, and sequential undo are present and wired in the current Adhkar route.
- [x] Drawer presentation: List, Compact List, and Grid Cards are implemented; category navigation, nested selection, reorder controls, and compact sizing are present in `MainActivity.kt`.
- [x] Visual color picker and app-level SYSTEM/12-hour/24-hour preference are present; clock formatter is consumed by the settings/prayer and home presentation paths.
- [x] In-app bubble renderer and Android outside-app overlay service are present. The service re-checks the master/outside-app switches and overlay permission, and exposes persistent notification controls to stop/restore it.
- [x] Daily Plan Adhkar group/progress/appointment work and its phone-width responsive review are closed; do not reopen these as backlog items.
- [x] Current product-code head `7c899d9` passed Kotlin compilation, unit tests, Android test compilation, and lint in run `51761583136`. The subsequent commits through `814b51c` did not change Kotlin product sources.
- [ ] Bubble reminder delivery remains deferred: persisted morning/evening/quiet-hour preferences exist, but the scheduler must not be invented until the user supplies the promised notification/content rules. This is the only explicitly identified functional gap in the approved Adhkar redesign scope from this audit.
- [ ] Outside-app overlay lock-screen and permission-revocation behavior still require real-device acceptance; source-level permission/lifecycle guards exist, so do not rewrite the service without a reproduced defect.

Do not merge the stale redesign branch wholesale. Its relevant source files already exist on current `main`; its `MainActivity.kt` is divergent and current main contains the integrated, later implementation.

---

# Azkar Adhkar Experience Redesign — Roadmap
**Updated:** 2026-12-08  
**Branch:** feature/adhkar-experience-redesign-2026-12-08  
**Baseline:** 0.3.0-dev / Build 10 / Debug only

## Status
Legend: [x] source integrated; exact-head validation may still be pending. [ ] not yet implemented or validated.
- [x] User-approved bubble scope = everywhere the OS allows, with lock-screen request; both in-app and external preferences.
- [x] User-approved curtain = gesture from both edges; hamburger hidden by default and independently configurable.
- [x] User-approved hidden management = existing short Undo + long-press Restore All + history.
- [x] Feature branch created from current main; main remains untouched.
- [x] Master prompt, detailed specification, project state, changelog, handover and test plan updated with the final approved interaction semantics.
- [x] P0 source audit and regression boundaries recorded.
- [x] P1 visibility history repository, HIDE/RESTORE/SHOW_ALL wiring, one-step Undo, long-press Restore All and history dialog integrated; exact-head tests remain pending.
- [x] P2 Adhkar-only drawer route gating, nested hierarchy, width/icon/label preferences, right-edge drawer gesture, left-edge swipe recognizer, optional hamburger and curtain master toggle integrated; device conflict QA remains pending.
- [~] P3 existing step-based category/dhikr reorder handles and custom-group rename are present; canonical-category display alias editor is now integrated; true free-position drag/drop, subgroup reorder and alias tests remain open.
- [x] P4 existing 12/24-hour preference, visual HSV picker and 0–100% opacity controls are present.
- [~] P6 typed preferences and Settings UI plus an initial in-app translucent bubble renderer are integrated (tap expand/collapse, long-press scale/fade hide, drag and edge docking, haptics/sound); morning/evening and quiet-hours time pickers are persisted. Final glass-burst polish, external overlay/permissions, lock-screen behavior, scheduler delivery and HarmonyOS remain open.
- [x] Grid-card curtain rendering with two-column tiles and per-tile rename/reorder menu; compact-list text/icon sizing and outer padding are applied.
- [ ] P5 repetition-source precedence and Quran text-template marker audit.
- [x] Automatic hidden-item restore wiring for incomplete-category exit and leave/return policies; RESTORE operations are durable and undoable. Exact-head tests remain pending.
- [ ] P7 exact-head JVM/instrumentation tests, Android compile, lint, CI, Debug APK and physical-device validation.

## Phase plan
### P0 — Audit and safety baseline
Inspect current MainActivity navigation, collection/group IDs, current temporary completion Undo, trash/hidden persistence, personalization order store, content markers and settings persistence. Record file map and regression constraints.

### P1 — Durable hide/restore history (first implementation slice)
- Domain event/action model with stable IDs, timestamps, group identity and reversal state.
- Persistence repository with versioned, bounded history.
- Hide/restore/show-all event recording.
- Sequential undo and show-all use cases.
- Unit tests for chronology, duplicate IDs, empty history, bounded retention and reverse semantics.
- Wire to current Adhkar list only after behavior is tested; do not touch trash/counter state.

### P2 — Adhkar-only drawer
- Gate drawer gestures and visible trigger by Adhkar route.
- Right-edge swipe in RTL, compact width and close behavior.
- Accordion section/subgroup/dhikr hierarchy and semantic icons.
- Persist expansion state and ordering.
- Drag-and-drop with accessible move controls.

### P3 — Adhkar toolbar/list
- Consistent top bars across all destinations.
- Dedicated Adhkar toolbar hierarchy and readable count subtitle.
- Improve four-action menu without losing current actions.
- Drag reorder inside current group; preserve stable placement IDs and list scroll.

### P4 — Preferences
- App-level 12/24/system time display setting.
- Visual-first gradient color picker.
- Opacity sliders from 0 through 100, with contrast protection.
- Migrate existing settings safely; retain existing choices.

### P5 — Data and typography integrity
- Audit per-dhikr source counts; remove accidental global 33 inheritance.
- Test item/subgroup/section/source precedence and progress preservation.
- Audit all Quran-aware wrappers/markers and prevent double decoration without altering source text.

### P6 — Bubble
- Design and implement realistic iridescent bubble, tap-pop and long-press details.
- In-app bubble plus optional external Android overlay.
- Permission disclosure, denial fallback, disable/revoke lifecycle.
- Defer scheduling/content rotation rules until user supplies detailed notification spec.
- Document HarmonyOS-native equivalent separately.

### P7 — QA and delivery
- Unit + Compose/UI + instrumentation tests.
- Lint and exact-head Android Debug build.
- Install/update continuity test and visual acceptance on Huawei MatePad 2023 and Android phone.
- No release APK, signing-key change, version bump or merge without authorization.

## Work log
### 2026-12-08 — Initial approved scope
- Recorded the three explicit user choices.
- Created feature branch from main.
- Added master prompt, UX/technical spec and this roadmap.
- Added visibility-history domain model, SharedPreferences repository and JVM test source. This is a foundation only: MainActivity hide/restore/show-all actions are not wired yet; tests/build have not run.


## Approved scope expansion — 2026-12-08

### P2/P3 — Navigation, hierarchy and editability
- [x] Existing branch contains initial drag handles and stable-ID ordering persistence for categories/dhikr (interaction and exact-head tests still unverified).
- [ ] Verify drag-and-drop on device; add reorder for nested groups/subgroups and accessible move-up/down controls.
- [ ] Add rename/edit display labels for custom groups and user aliases for canonical categories; preserve source taxonomy and stable IDs.
- [ ] Add drawer settings: List / compact list / grid-card modes, density, icon/label visibility, icon size, width, motion, edge activation, independent hamburger visibility and curtain master visibility.
- [ ] Implement both-edge open/close gestures without conflicting with Android system Back/edge navigation or in-list gestures.

### P6 — Bubble final behavior
- [ ] Replace placeholder/plain bubble with realistic multi-colour iridescent liquid-glass rendering; opacity 0–100%, size, palette, motion, position.
- [ ] Single tap expands; long press plays glass-pop/dissolve and hides; drag moves; edge flick docks to dormant state; tap dock restores.
- [ ] Bubble Studio: master toggle, in-app/external scope, OS-limited lock-screen option, schedule/duration, morning/evening/prayer triggers, haptics, sound, quiet hours, preview/reset.
- [ ] Implement Android overlay permission/revocation/denial lifecycle; assess OEM and background limits. Specify a separate HarmonyOS-native path.

### P1 — Hidden adhkar restoration policy
- [ ] Preserve current short Undo behavior exactly.
- [ ] Long-press Undo = restore all hidden adhkar, with durable history retained.
- [ ] Separate preferences for restore-on-exit-before-category-completion and restore-on-leave-and-return.
- [ ] Record automatic restore events and ensure undoability; do not touch counters or Trash.

### Acceptance gates
- [ ] Rename/reorder survives restart and app update; canonical source text/IDs remain unchanged.
- [ ] Both-edge drawer gestures pass system-navigation conflict tests on phone and tablet.
- [ ] Drawer presentation/settings persist and respect hidden hamburger/master curtain toggles.
- [ ] Bubble tap/long-press/drag/flick/dock/restore and all settings pass interaction tests.
- [ ] Morning/evening/prayer triggers, duration, sound and haptics pass schedule/permission tests.
- [ ] Hidden restore preferences are independently configurable and preserve counter progress/history.

### Work log — 2026-12-08 scope update
- User approved the additional bubble interaction (tap expands; long-press glass-pop hides; edge flick docks), full Bubble Studio controls and morning/evening/prayer-time triggers.
- User approved both-edge gesture curtain plus independent drawer/hamburger visibility settings, list/grid presentation and drag/drop hierarchy.
- User approved drag/drop adhkar/group ordering, renaming editable group/category labels, and long-press Undo to restore all hidden with two independent automatic restoration preferences.
- These are requirements only until source edits and exact-head validation are completed.


### Implementation progress — 2026-12-08 (latest batch)
- [x] Added typed Bubble/Curtain/Restoration preference contracts and a pure bubble gesture reducer.
- [x] Added a repository interface and additive SharedPreferences implementation in a separate namespace.
- [x] Added long-press Restore All to the existing Undo control; short tap remains the one-step Undo. The restore operation is recorded as global SHOW_ALL history and does not modify counters or Trash.
- [x] Added JVM test source for gesture/policy/bounds and Android instrumentation test source for persistence round-trip/defaults/malformed-data preservation.
- [ ] Run the new JVM and instrumentation tests through Gradle; no CI run/checks currently exist for the latest PR head.
- [ ] Wire bubble/curtain/restoration preferences into Settings UI.
- [ ] Implement both-edge drawer gestures, curtain layout/hamburger/master visibility controls, category aliases, auto-restore event wiring and bubble renderer/Android overlay/scheduler.
- **Current truth:** source files and UI long-press path are authored; test execution, Android compile, lint, APK and physical-device acceptance are not verified.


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


## 2026-12-08 — Source-level gap audit (after bubble/curtain integration)
- Re-read the exact feature-branch source for the Adhkar list, group editor, personalization ordering repository, curtain renderer and bubble overlay.
- Confirmed that the current Adhkar card drag handle is a long-press vertical gesture that invokes repeated one-row swaps at a 48 px threshold. It is drag-assisted step ordering, not a true free-position drop onto a chosen target row.
- Confirmed that custom-group member ordering and category-tile ordering still expose move-up/move-down menu actions; they do not yet implement drag-and-drop.
- Therefore the user-approved drag-and-drop requirement remains OPEN for: (1) adhkar within a subgroup, (2) subgroups within their parent category, (3) groups/categories within their allowed parent, and (4) custom-group members. Drop targets must be visible, stable-ID based, parent-scoped, and persisted only on drop/cancel-safe completion.
- Confirmed that bubble drag currently supports free movement within its constrained overlay area and horizontal edge docking, but its long-press visual is still scale/fade rather than a glass-fragment burst.
- No code was changed in this audit batch. It corrects the delivery checklist so step-swapping is not misreported as completed drag-and-drop.
- Validation remains unchanged: latest PR head has no associated Actions runs or commit status checks; no Gradle test, compile, lint, APK, or device result is verified.


## 2026-12-08 — Glass-burst animation source update
- Replaced the bubble's plain long-press scale/fade-only effect with an initial 12-shard glass-fragment burst drawn in the bubble overlay. Shards spread radially, rotate and fade using the selected palette; the dismissal waits for the animation window.
- This is a source-level visual enhancement only. It has not yet been compiled or visually accepted on device; motion smoothness, clipping at small bubble sizes, reduced-motion behavior and accessibility still require QA.
- The separate free-position drag/drop requirement remains open: the current adhkar handle still performs repeated threshold-based row swaps, while group/category/custom-group ordering still uses menu actions. Do not label those interactions as completed drag-and-drop.


## 2026-12-08 — Continuation checkpoint (17:48 UTC)
- Added an initial 12-shard glass-fragment burst to the in-app bubble's long-press dismissal animation. The shards spread radially, rotate and fade using the selected palette; dismissal waits for the animation interval.
- This improves the requested glass-pop effect but is not yet final visual acceptance. Required QA: clipping at minimum/maximum bubble sizes, reduced-motion fallback, accessibility semantics, frame smoothness and interruption/cancel behavior.
- Reconfirmed the distinction between drag-assisted row swapping and true drag-and-drop. The current Adhkar row gesture still performs threshold-based adjacent swaps; category tiles and custom-group ordering still use ordered move actions. Free-position drop remains OPEN for adhkar, subgroups, categories/groups and custom-group members.
- Current feature branch has no associated GitHub Actions workflow runs for the latest inspected commit. No Gradle test, Android compile, lint, Debug APK or physical-device validation is claimed.
- Next implementation slice: replace step-swapping with stable-ID drag/drop and explicit drop targets, parent-scope validation, cancellation rollback and persistence-on-drop; then add/verify UI tests before touching external overlay/scheduler work.
- Guardrails unchanged: feature branch only; no merge to main; keep 0.3.0-dev / BUILD_NUMBER 10 / application ID unchanged; Debug only.

## 2026-12-08 — Source-level reorder audit (18:33 UTC)

### Verified current implementation (MainActivity.kt on this branch)
- Dhikr cards expose a drag-handle modifier named `reorderDragHandle`, but its gesture is not free-position drag-and-drop: it accumulates vertical movement in 48 px thresholds and repeatedly invokes `onMoveUp` / `onMoveDown`.
- Each callback swaps the selected dhikr with one adjacent entry in `latestVisibleAdhkar`, then persists the ordered stable dhikr IDs through `SharedPreferencesDhikrPersonalizationRepository.saveOrder(scopeId, ids)`.
- The personalization repository merges the reordered subset into saved positions, retaining IDs outside the moved subset; a JVM test covers this merge behavior.
- Custom-group ordering currently uses explicit “raise/lower” menu actions. The repository accepts a complete permutation of existing stable group IDs and persists it.
- Root category and subgroup presentation is derived from content and currently sorted alphabetically; subgroup rows do not yet expose a drag/drop interaction.
- Therefore the previously used label “drag-assisted” must not be mistaken for the requested true drag/drop feature.

### Safe implementation contract for the next code slice
- Add real pointer-position-based drop targeting to the Adhkar LazyColumn, with a visible insertion indicator and stable-ID source/target.
- Reorder only within the active collection/subgroup scope; reject cross-parent drops.
- Keep the current saved-order merge behavior so hidden/out-of-scope placements retain their positions.
- Do not persist during pointer movement. Persist once on a valid drop; cancel/rollback on gesture cancellation or invalid target.
- Add equivalent drag/drop ordering for custom groups, root categories and subgroups, each in its own parent scope.
- Keep accessible move-up/down actions as a fallback, not as a substitute for drag/drop.
- Add tests for same-scope moves, first/last boundaries, no-op drops, cancellation, hidden/out-of-scope ID preservation, stable-ID uniqueness, and repository round-trip.

### Current status after audit
- [x] Source behavior and persistence contracts inspected directly on the feature branch.
- [x] Difference between adjacent-step drag and true drag/drop recorded.
- [ ] True free-position drag/drop implementation and UI integration.
- [ ] Category/subgroup order persistence and display-alias editing validation.
- [ ] Exact-head Gradle tests, compile, lint, Debug APK and device QA remain unverified.
- No application source file was changed in this audit batch; this entry is an evidence-backed roadmap correction only.

## 2026-12-08 — First true dhikr drop interaction (18:45 UTC)

- Replaced the dhikr card handle's threshold-triggered adjacent swaps with a dedicated long-press pointer-position drop interaction in `MainActivity.kt`.
- The gesture resolves the source and target using stable dhikr IDs from the active visible collection and the LazyColumn's visible item layout; it calculates a target while dragging and invokes the reorder callback only on a successful drag end.
- The reorder callback removes the source item and inserts it at the target index, then persists the resulting ID order once through the existing `saveOrder(scopeId, ids)` repository contract. Invalid/no-op targets and cancelled gestures do not write an order.
- The existing accessible move-up/move-down menu actions remain available as fallback controls. The old threshold helper remains for the independent drawer-category interaction; it is no longer used by dhikr cards.
- Scope is constrained to the current visible collection/subgroup ID list. Hidden/out-of-scope IDs continue to be preserved by the repository's existing subset-merge behavior.
- Known limitations before acceptance: no explicit insertion-line/drop-target visual yet; no drag auto-scroll; no category/subgroup/custom-group drag/drop; no dedicated Compose UI tests for pointer gestures. The drag handle's initial hit point uses the source row center as its layout anchor, so interaction geometry needs device QA.
- Verification: source file re-fetched after commit and the new callback/helper/import were confirmed present. No associated Actions run were returned for the commit. The workflow currently runs on pull requests targeting `main` or manual dispatch, but the available GitHub connection exposes no workflow-dispatch action. No Gradle test, compile, lint, APK, or device validation is claimed.
- Next: add visible insertion feedback and robust pointer/layout coordinate handling, implement group/category/subgroup scopes, add tests, then run the PR verification workflow when GitHub triggers it.


## 2026-12-08 — Drag target feedback follow-up

- Added shared active-target state for the Adhkar reorder gesture and passed it to each visible dhikr card.
- While dragging, the current stable-ID target card now receives a stronger accent border (2.5 dp); the target highlight clears on successful drop and on gesture cancellation.
- The target remains constrained to visible dhikr IDs in the active collection/subgroup; persistence still occurs only through the drop callback.
- This is a card-level target highlight, not yet a precise insertion-line indicator. Auto-scroll, handle-to-list coordinate calibration, nested category/subgroup/custom-group drag/drop and pointer UI tests remain open.
- Source verification: the new state, callback wiring, target styling and cleanup callbacks were re-fetched from the feature branch after commit ab5fa9e18f00fbb140bed084ac036e57946a8d70.
- No Gradle tests, Android compilation, lint, CI run, APK or device validation are claimed.


## 2026-12-08 — Root category drag/drop slice

- Added long-press free-position drag/drop handles to root category cards in the Adhkar browse screen, reusing the stable-ID visible-target resolver already used by dhikr cards.
- The currently targeted category card receives the same strong accent-border feedback; the highlight clears on drop/cancel.
- A successful drop moves the category before the selected target in the persisted `adhkar_category_order` list. The browse screen now sorts root categories by that saved order, so the new order is reflected there as well as in the side curtain.
- Category movement is limited to root categories; subgroup order and custom-group/member order are not changed by this slice. Favorites remains its separate entry.
- This remains source-level implementation only. The shared drag helper still uses the source row center as its initial Y anchor; precise handle coordinate calibration, insertion-line feedback, edge auto-scroll, subgroup/custom-group drag/drop and Compose pointer tests remain open.
- Exact-head verification after source commit `2abdb9a3883f7825d02e7d8afa83e1879d6e2549`: source was re-fetched and the category handle, target styling, stable-ID callback, saved ordering and display sort were confirmed present. No Gradle tests, compile, lint, CI run, Debug APK or device QA are claimed.


## 2026-12-08 — Subgroup drag/drop slice

- Added long-press drag/drop handles to subgroup cards within the currently selected parent category.
- Drop targets are resolved from stable subgroup IDs visible in the active category. Cross-category movement is rejected because the target list and persisted order are parent-scoped.
- Successful drops persist the subgroup ID order under a category-specific preference key; the subgroup list reads that saved order, while groups not yet saved retain alphabetical fallback ordering.
- Added target-card accent feedback and clears it when the gesture ends or is cancelled.
- A follow-up source correction moved the revision state before the local persistence function that increments it, and retained alphabetical ordering for subgroups without a saved custom order.
- Source commits: `6dfbcec` (initial subgroup slice), `df4d09a` (state-scope/default-sort correction). Source re-fetched after the correction. No Gradle tests, Android compile, lint, CI, Debug APK or device QA are claimed.
- Remaining: custom-group and custom-group-member drag/drop, subgroup reorder in the side-curtain hierarchy, precise handle coordinate calibration, insertion-line feedback, edge auto-scroll and Compose pointer tests.

## 2026-12-08 — Custom groups and member drag/drop implementation slice

- Added a bounded, keyed LazyColumn for custom-group members in the group editor. Each member now has a long-press drag handle using stable dhikr IDs, visible-item drop targeting, and target-card accent feedback.
- A valid drop moves the member before the selected target in the editor's ordered ID list. The order is committed through the existing custom-group upsert path when the user saves the group; pointer movement/cancellation does not persist data. Existing accessible raise/lower menu actions and remove controls remain available.
- Replaced the Settings custom-group list's step-only ordering surface with a bounded keyed LazyColumn and long-press free-position drag/drop. A successful drop reorders stable group IDs and persists through customGroupRepository.reorder; the prior raise/lower menu remains as an accessibility fallback.
- These changes are limited to the custom-group editor and Settings group list. The separate batch-selection group list still has its own step controls; it shares the same repository-backed ordering, but its UI has not yet been upgraded to drag/drop.
- Source commits: member ordering 1bd9bc4; custom-group ordering b8cd5cb.
- Validation not yet claimed: no exact-head Gradle tests, Android compile, lint, Actions run, Debug APK or physical-device QA. Additional checks needed for LazyColumn dialog sizing/scroll interaction, stable keys, drop cancellation and persistence after reopening the editor.

## 2026-12-08 — Cross-conversation coordination checkpoint (22:08 local)

- The project-owner conversation confirmed that it has not modified `MainActivity.kt` or the Adhkar experience/reordering scope in its latest work, and will keep those files untouched pending written coordination.
- Independent work reported by the project-owner conversation: XLSX import fix merged through PR #34 (commit `8e5f94eb2a51185a29607de08db2ded32b08b6e9`); signed Quran catalog publisher preparation merged through PR #36 (commit `c3f6b662245733485bbad264ffb9876b3749e5e2`); Quran wird widget work remains isolated in PR #38 / branch `feature/quran-wird-widget-clean-after-catalog-2026-12-08`, last reported head `777316025d8ebf44792a4fe7b1158fbfb69be70e`.
- Re-fetched the current feature branch and confirmed its head remains `9befbb4a6547e05957190098d5d531c4b518970b`; `main` is at `b859b3f563c166bb09f341b57a7ad1f12e9c16be`. PR #31 remains open, Draft and unmerged.
- A fresh compare still reports the branch as diverged (218 commits ahead, 165 behind). The compare endpoint lists changed files but does not identify the exact conflicting hunks/files; do not infer that every changed file conflicts. No rebase, merge, cherry-pick or write to `main` has been performed.
- Safe ownership agreement: this feature branch remains responsible for Adhkar experience work, including `MainActivity.kt`; the project-owner conversation will avoid that file and the Adhkar/curtain/bubble scope unless separately coordinated. Independent PR #38 work remains separate.
- Next source-review slice: inspect and improve the remaining reorder interaction gaps without changing package/version/build constants or unrelated Quran/prayer/widget behavior. Specifically review subgroup ordering parity in the side curtain, the batch-selection custom-group list, drag coordinate calibration, insertion feedback, edge auto-scroll, cancellation and persistence round-trip.
- Validation remains explicitly pending: no exact-head Gradle tests, Android compile, lint, CI success, Debug APK or device QA is claimed for this branch.
- Guardrails: stay on this feature branch; do not rebase or merge until the project owner coordinates a conflict-resolution plan; preserve application ID, VERSION, BUILD_NUMBER, signing configuration and content.

## 2026-12-08 — Side-curtain subgroup and batch custom-group ordering

- Side curtain subgroup rows now display a drag handle and use the existing long-press step-reorder gesture to move a subgroup up/down within the selected parent category.
- Side curtain subgroup rendering now reads the same persisted `adhkar_subgroup_order_<collectionId>` preference used by the browse hierarchy, with alphabetical fallback for subgroups not yet ranked. The two surfaces therefore share one order source.
- The multi-group selection dialog's custom-group section now uses a bounded, keyed `LazyColumn` with a drag handle, target highlight and existing custom-group repository reorder persistence. Existing checkbox, edit, raise/lower menu and delete actions remain available.
- Added a local move helper scoped to the batch-selection dialog's owning `AzkarApp` state; no repository schema or storage format changed.
- Source commits: `09c47b6` (implementation), `16257f0` (nullable subgroup-ID guard).
- Exact source was re-fetched after the commits. Validation still pending: Kotlin/Compose compilation, nested scrolling/dialog interaction, actual drag behavior on device, subgroup order parity after reopen, and batch custom-group persistence after reopening the dialog.
- No APK, successful build, automated test, CI success or device QA is claimed. No rebase/merge/cherry-pick or write to `main` was performed.
 

## 2026-12-08 — Shared reorder gesture calibration and edge auto-scroll

- Re-audited the existing implementation before changing it: stable-ID free-position drag/drop already exists for dhikr cards, root categories, browse subgroups, custom-group members, Settings custom groups, and the batch-selection custom-group list. These existing slices were retained rather than duplicated.
- The side-curtain subgroup row already has a drag handle and shares the persisted per-category subgroup order with the browse hierarchy, but its gesture remains the older threshold-based up/down reorder, not free-position drop.
- Updated the shared `dhikrReorderDragHandle` used by the free-position lists: the initial dragged Y anchor now accounts for where the finger lands on the 22dp handle relative to its centre, reducing the old row-centre-only offset assumption.
- Added edge auto-scroll while a drag is active. The list scrolls in small increments near the viewport's top/bottom edges and re-resolves the target from the currently visible stable IDs; the finger's viewport coordinate remains the anchor.
- Drop persistence remains end-only; cancellation clears the target and does not call the drop callback.
- Source commits: `701a62b` (initial helper change), `eda6137` (gesture coroutine scope correction).
- Still open: a true top/bottom insertion-line indicator (current feedback is target-card highlighting), exact Compose pointer tests, and real-device validation of drag anchoring/auto-scroll and nested scrolling.
- No Gradle tests, Android compile, lint, CI success, APK or device QA is claimed. PR #31 remains isolated; no rebase/merge/cherry-pick or write to `main`.


## 2026-12-08 — Visible insertion-line feedback

- Added a distinct horizontal insertion marker at the top edge of the active target card (the existing drop algorithm inserts the dragged item immediately before the target).
- Wired the marker into dhikr cards, root-category cards, browse subgroup cards, custom-group member rows, the batch-selection custom-group list and the Settings custom-group list.
- Kept the existing target outline as secondary feedback; the line is drawn above the card content and is transient only.
- Source commits: `36406bf` (primary target surfaces), `f852f5c` (custom-group member editor).
- The side-curtain subgroup/category lists remain a separate follow-up: their content is currently a vertically scrolling Column rather than a LazyColumn, and their handles still use threshold-based movement. Converting the drawer scrolling structure needs a dedicated safe pass.
- No compile, tests, lint, CI, APK or device validation is claimed.


## 2026-12-08 — Side-curtain free-position reorder (source update)
- Added free-position long-press drag/drop for category rows in the curtain's List and Compact-list presentations. Stable category IDs resolve the nearest measured row center; successful drops persist through the existing category-order preference. A top insertion marker identifies the target.
- Added the same interaction for subgroup rows, scoped to the currently selected parent category and persisted through the existing `adhkar_subgroup_order_<categoryId>` preference. A top insertion marker identifies the target.
- Existing move-up/down menu actions remain as fallback. Grid-card category presentation still uses explicit move-up/down controls and is not included in free-position drag.
- This is source-level implementation only. No Gradle compile/tests/lint, GitHub Actions, APK or device validation has been run for this commit. Pointer-coordinate behavior, off-screen targets and scrolling need runtime QA before acceptance.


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
