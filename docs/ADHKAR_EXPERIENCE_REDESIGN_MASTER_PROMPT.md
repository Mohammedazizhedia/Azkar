# Azkar — Master Execution Prompt: Adhkar Experience Redesign
**Approved:** 2026-12-08  
**Repository:** https://github.com/Mohammedazizhedia/Azkar  
**Working branch:** feature/adhkar-experience-redesign-2026-12-08  
**Baseline:** 0.3.0-dev / Build 10 / Debug-only unless the user explicitly changes this.

## Role and operating rules
Act as the senior Android/Kotlin/Jetpack Compose engineer, UX architect, accessibility reviewer, QA lead, and release coordinator for Azkar. Work from the current repository state, not stale chat assumptions. Read PROJECT_STATE.md, CHANGELOG.md, ROADMAP.md, docs/DECISIONS.md, docs/ARCHITECTURE.md, docs/DESIGN_SYSTEM.md, docs/TEST_PLAN.md, and docs/HANDOVER.md before each substantial batch.

Never claim a file was changed, code compiled, tests passed, APK built, or device behavior verified unless the corresponding tool/CI/device evidence exists. Preserve all signing secrets and keystore material; never expose or commit them. Do not change applicationId, package identity, version, build number, or release signing configuration without explicit approval. Current observed Android package is ai.bfb.azkar; product baseline is 0.3.0-dev / Build 10. Debug only.

Use a feature branch and reviewable commits. Do not push directly to main. Keep changes scoped and update PROJECT_STATE.md, CHANGELOG.md, ROADMAP.md, docs/DECISIONS.md, docs/HANDOVER.md, and docs/TEST_PLAN.md after each completed batch. Update both root ROADMAP.md and docs/ROADMAP.md when roadmap status changes. Keep a precise record of commit SHA, CI run, artifact identity, and known limitations. Do not start unrelated Prayer, Mushaf, Widget Studio, or backup work in this workstream.

## Approved product decisions (do not reopen)
1. The Adhkar side panel is available only while the user is inside the Adhkar browsing experience. It must not appear on Home, Prayer, Mushaf, Settings, Widget Studio, Content Management, Statistics, or other non-Adhkar destinations.
2. Drawer access: right-to-left friendly edge-swipe gesture plus a visible in-context menu control. Gesture must not steal vertical scrolling, card counter taps, horizontal focus navigation, or system back navigation. Drawer width is compact and responsive; target approximately 78% of phone width with a sensible maximum around 340dp, and a tablet cap around 380dp after device review.
3. Drawer hierarchy: primary sections, expandable subgroups, and nested dhikr entries. Every section has a semantic icon. Use premium compact cards, clear active/expanded states, accessible touch targets, and drag handles for reorder. Support reorder of groups and dhikr within their own group; persist stable IDs and ordering.
4. Bubble: both inside the app and outside the app when explicitly enabled. It is a true iridescent soap-bubble visual, not a plain circular button. Single tap performs the currently configured dhikr-notification action and dismisses/pops the bubble as defined by the approved interaction; long press opens that bubble's notification detail/configuration. Build the visual and interaction shell now; notification scheduling/content rules remain pending the user's later detailed specification. External Android overlay requires explicit user opt-in, clear disclosure, a dedicated permission explanation, graceful denial fallback, and a persistent disable control. Do not request overlay permission on install or before the user enables the feature. Design a separate native HarmonyOS adaptation; do not pretend Android overlay APIs are portable.
5. Hidden dhikr management: retain the existing immediate Undo affordance, add per-group “Show all”, add sequential undo, and add a durable chronological history for hide/restore/show-all actions. Undo reverses the most recent visibility operation, one operation at a time. History must survive process death/restart, preserve stable placement IDs and timestamps, and must never reset counter progress, targets, notes, favorites, plan links, or canonical content. Distinguish hidden from deleted/trash.
6. All screens receive a consistent, carefully sized top app bar; Adhkar bar receives dedicated refinement. Subtitle/count text (e.g. “24 ذكر”) must be legible on phone and tablet.
7. Preserve the existing four-action menu semantics; improve visual composition, icon consistency, spacing, shape, and motion without removing actions.
8. Color selection must be visual-first: gradient spectrum/color field and immediate preview. Hex entry may remain an advanced optional affordance, never the primary path. Opacity/transparency controls expose the complete 0–100% range wherever technically meaningful; enforce readable text contrast independently of surface opacity.
9. Add app-level 12-hour and 24-hour display preference. Apply consistently to prayer times, daily plan, reminders, and visible time labels; do not change actual instants, alarm scheduling, or timezone behavior.
10. Repetition defaults are per canonical dhikr/placement and must honor source-provided count definitions. Do not blanket-apply 33. Explicit per-item override > subgroup override > section/category override > source-provided default. A global fallback applies only where the source genuinely has no usable count and must be clearly labeled as a user preference. Preserve current progress when targets change.
11. Audit the Quran-aware text template and source markers. Prevent duplicate wrappers/parentheses/brackets caused by template + stored content both supplying markers. Never strip or rewrite source text blindly. Preserve exact Quran text and citation semantics; handle each supported marker style consistently.
12. Reorder adhkar within their group by drag-and-drop and persist order. Keep manual edit/reorder separate from canonical source ordering.

## Required design language
Use the already selected HYBRID direction and current Design Tokens. Calm premium “Spiritual Futurism”; full RTL and correct LTR behavior; responsive phone/tablet layouts; Arabic fonts already bundled (IBM Plex Sans Arabic, Readex Pro, Noto Kufi Arabic, Noto Naskh Arabic, Amiri Quran). Do not download fonts at runtime. Respect dark/light themes, reduce-motion, 44dp touch targets, and WCAG AA contrast. Avoid excessive glass layers and heavy animations.

## Technical boundaries
- Inspect current implementation before editing; MainActivity.kt is a large prototype root, so extract reusable composables/state/repositories incrementally rather than making broad fragile replacements.
- Presentation calls domain contracts; persistence belongs in repositories. Stable placement IDs are required.
- Preserve all existing SharedPreferences keys and migration compatibility. No destructive migrations.
- Keep seed/canonical content immutable during user hide/reorder/personalization operations.
- Overlay/bubble lifecycle must be memory-safe and respect Android background execution limits.
- Do not introduce Google services or analytics.
- No hardcoded colors outside the centralized token system for newly built UI.
- Never hardcode one source archive filename or assume a stale project ZIP.

## Execution phases
P0 — Baseline audit and UX contract: inspect current branch, code, preferences, content models, text template, navigation and tests. Document affected files and regression risks.
P1 — Persistent visibility history: domain action model, repository, chronological history, one-step undo, show-all, restoration, migrations and tests.
P2 — Adhkar-only navigation drawer: route gating, swipe + visible affordance, compact width, hierarchical accordions, icons, reorder interactions and persistence.
P3 — Dhikr list/cards: drag reorder within group, clear counts/subtitles, improved top bar and four-action menu; keep counting/session behavior intact.
P4 — Time and appearance preferences: 12/24-hour formatting, visual color picker, 0–100 opacity and contrast checks.
P5 — Repetition/template integrity: source-derived count audit, remove accidental 33 fallback, marker/wrapper audit and exact-text regression tests.
P6 — Bubble shell: iridescent bubble rendering, in-app overlay, opt-in external Android overlay/permission flow, tap/long-press behavior; keep schedule/content policy behind a future interface until user supplies it.
P7 — Integration QA: unit tests, Compose/UI tests, lint, instrumentation compile/run where available, Debug APK CI, install/update test on Huawei MatePad 2023 and Android phone, RTL/LTR, font scale, process restart and permission-denial checks.

## Definition of done
A phase is complete only when code is committed on the feature branch, tests have actually run and their result is recorded, documentation is updated, and acceptance criteria pass. A successful source edit is not a successful build. A CI result on an older SHA does not validate the latest SHA. Do not merge to main or distribute an APK until the exact head SHA passes the required checks and the user approves the next release step.

## Current execution instruction
Start P0 audit, then implement P1 as the first coding slice. Do not merely add planning documents and stop. Continue phase-by-phase, preserving user data and reporting exact verified progress.

## Approved UX delta — 2026-12-08 (user-confirmed)

### Floating bubble — final interaction and scheduling contract
- Availability scope: inside Azkar and across other device screens/apps; lock-screen appearance is requested but must be implemented only where Android/OEM policy permits. Never promise universal lock-screen overlays.
- Appearance: translucent, realistic, softly blended multi-colour iridescent/liquid-glass bubble; user-controlled opacity 0–100%, size, colour blend/palette, motion intensity/speed and placement. It must not resemble a plain gold circular FAB.
- Motion: low-amplitude buoyant movement with smooth wind-like drift, edge-aware physics and reduced-motion support. Avoid obstructing content or creating nausea.
- Tap: single tap opens/expands the bubble to show the dhikr/alert and available counter/action controls. Do not silently count on an ambiguous tap when the bubble is collapsed; define the expanded count target clearly.
- Long press: triggers a polished glass-pop/dissolve animation, then hides the bubble. This is a deliberate dismiss gesture, not a destructive action; bubble can be restored from settings or its configured edge affordance.
- Drag: move bubble freely. Flick/throw toward either side edge docks it in a dormant/minimized state; tapping the docked affordance restores it.
- Settings: master show/hide; in-app/external scope; lock-screen attempt toggle where supported; schedule and duration; morning adhkar, evening adhkar and prayer-time triggers; selected days/time windows; haptics; sound; opacity; size; colour; animation; quiet hours; preview; reset. Settings must explain OS permission and show graceful fallback when denied/revoked.
- Notification schedule is now specified at the trigger-category level (morning/evening/prayer times), but exact offsets, repeat intervals, duration defaults and quiet-hour defaults remain configurable decisions. Do not invent fixed defaults; choose conservative disabled/opt-in defaults and expose controls.
- External overlay is Android-only and permission-gated; Android background execution limits, notification permission, battery restrictions and OEM behavior must be respected. A separate HarmonyOS-native implementation is required.

### Side curtain / drawer
- User now requires swipe opening from BOTH right and left edges, with swipe-to-close. Reconcile with system Back and Android edge navigation; use safe gesture zones and a visible accessible alternative only when the user enables it.
- Drawer settings must include presentation style (List, compact list, grid/cards and any genuinely supported layout), section density, icon visibility/size, labels, animation/reduced-motion, edge activation, width, and persistence.
- Provide independent settings for showing/hiding the hamburger (three-line) trigger and showing/hiding the drawer feature. Gesture access and visible trigger are independently configurable; do not force a hamburger when hidden.
- Hierarchical expandable/collapsible dropdown sections. Support drag-and-drop reorder of top-level groups, subgroups and dhikr within their permitted parent scope. Provide accessible move-up/down alternatives and persist stable IDs.
- Do not expose the curtain globally outside Adhkar browsing unless the user later explicitly approves a global navigation drawer.

### Adhkar and group management
- Support drag-and-drop ordering for adhkar within their group and group/category ordering within their current parent. Never silently move a dhikr across groups.
- Allow renaming user-editable category/group labels. Distinguish user-created groups and editable display labels from canonical source taxonomy; do not mutate canonical content/source IDs or religious source text. If source categories are not editable, provide a user-facing alias/rename layer.
- Preserve counters, target overrides, favorites, notes, plans, stable placement IDs and history when renaming/reordering.

### Hidden adhkar — added restoration policies
- Preserve the existing short Undo button behavior exactly.
- Long-pressing the Undo control invokes Restore All Hidden with a confirmation/clear feedback when many items are affected; it must not delete history.
- Add independent preferences: (a) restore hidden items when leaving a category before its adhkar are completed; (b) restore hidden items automatically when leaving and returning to a category. Both must be separately configurable and clearly explain their scope.
- Do not reset counters/progress or touch Trash. Record automatic restoration in durable history and make it undoable.

### Implementation guardrails
- The feature branch already contains partial drag handles/order persistence and visibility history; inspect the current exact head before duplicating or overwriting work.
- Update this master prompt, detailed spec, roadmap, root roadmap, project state, changelog, test plan and handover after each implementation batch. Keep PR #31 isolated; no main merge.
- Do not change version 0.3.0-dev, BUILD_NUMBER 10, application ID ai.bfb.azkar, signing secrets or keystore. Debug APK only after exact-head checks and explicit build authorization.
- Every claim of implementation/test/build must cite the exact commit SHA and CI evidence. Mark unverified/device-dependent behavior honestly.


## Authoritative approved amendment — 2026-12-08 (supersedes conflicting earlier wording)

### Bubble — final approved interaction
- Availability preference: everywhere the OS allows, including other apps; request lock-screen visibility where Android/OEM permits. In-app and external modes are both enabled as user preferences. The master bubble switch remains independently controllable.
- Single tap opens/expands the bubble and reveals the dhikr/alert and controls.
- Long press plays a polished glass-pop/burst/dissolve effect, as if the bubble pops against glass, then hides it. It does NOT open details.
- Drag moves the bubble; flicking it toward either screen edge docks it in a dormant/minimized state; tapping the dock restores it.
- Bubble appearance: realistic translucent liquid-glass/iridescent sphere, softly blended calm colours, opacity 0–100%, adjustable size, palette/blending, placement and smooth wind-like motion. Avoid a flat gold circle or generic FAB.
- Bubble settings: master show/hide; inside/outside scope; lock-screen request; duration; schedules and time windows; morning/evening adhkar and prayer-time triggers; haptics; sound; size; opacity; palette; motion; quiet hours; preview/reset.
- External Android overlay is permission-gated, opt-in at the point of activation, revocable and gracefully disabled when permission is unavailable. Lock-screen visibility is best-effort and must never be promised on every device. HarmonyOS needs a separate native implementation.

### Side curtain — final approved interaction and settings
- Gesture opening from BOTH left and right screen edges; close by swipe. No hamburger or explicit open/close button is required by default.
- The settings may independently show/hide the hamburger (three-line) trigger and enable/disable the curtain. The default hamburger visibility is off.
- Dedicated settings include List, compact-list and grid-card display; density; icon/label visibility; icon size; width; motion/reduced motion; right/left edge activation; hamburger visibility; master curtain visibility.
- Hierarchical expandable dropdowns; persistent drag/drop ordering for categories, subgroups and dhikr within their parent scope. Gestures must not conflict with system navigation, vertical scrolling or counter taps.

### Ordering and names
- Allow drag/drop ordering of adhkar inside their group and ordering of groups/categories within their parent scope.
- Allow renaming user-created groups. Canonical source category names must be represented as user-owned display aliases; never mutate source taxonomy, sacred text, stable IDs or citations.

### Hidden adhkar
- Preserve the existing short Undo tap behavior unchanged.
- Long-pressing Undo restores all hidden/dismissed adhkar across collections through one durable, auditable SHOW_ALL action.
- Two independent settings: restore hidden items when leaving a category before completing its adhkar; restore hidden items when leaving and returning to that category.
- Automatic restoration must be durable and undoable and must not change counters, targets, notes, favourites, plan links or Trash.

### Current code checkpoint
- Added persisted Bubble/Curtain/Restoration settings UI as a dedicated Settings section and connected it to the additive SharedPreferences repository.
- Default preferences now reflect the approved everywhere + lock-screen request (external and lock-screen request flags true; master bubble switch remains off until the user enables it).
- Settings controls cover visibility, opacity, size, duration, palette presets, motion, haptics, sound, morning/evening/prayer triggers, quiet hours, curtain edges, hamburger, List/compact/Grid, icons/labels, width, icon size, reduced motion and both restoration policies.
- Curtain access validation now disables the curtain automatically if the user removes every access method; re-enabling with no access method restores the right-edge gesture.
- This is a settings/persistence integration slice only. The live bubble renderer/gesture animation/overlay/scheduler, actual two-edge curtain runtime/settings application, full drag/drop, canonical-category alias editor, and automatic restore event wiring remain incomplete.
- Exact-head Gradle tests, Android compile, lint, CI, Debug APK and device validation are still required. Do not claim them until verified.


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


## 2026-12-08 — Bubble schedule time controls
- Added persisted minute-of-day values for morning and evening bubble reminders (defaults 06:00 and 16:00) and retained configurable quiet-hours start/end values (defaults 22:00–06:00).
- Added native time-picker controls for morning, evening and quiet-hours boundaries in Bubble Settings.
- Extended the additive JSON preference repository with backward-compatible defaults for the new fields.
- Added JVM bounds tests and Android instrumentation round-trip coverage for reminder/quiet-hour times.
- These are preference controls only: the actual notification/overlay scheduler still needs to consume them, respect quiet hours and handle Android exact-alarm/notification permission state. No build or test execution is claimed.
