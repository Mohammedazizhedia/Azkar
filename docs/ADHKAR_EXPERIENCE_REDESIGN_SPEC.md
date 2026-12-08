# Azkar Adhkar Experience Redesign — Product & Technical Specification
**Status:** Approved requirements / implementation in progress  
**Date:** 2026-12-08  
**Branch:** feature/adhkar-experience-redesign-2026-12-08

## Approved interaction profile
- Bubble placement: **Both** — in-app and external Android overlay, opt-in.
- Drawer invocation: **Gesture** — edge swipe plus visible control.
- Hidden content management: **Both + history** — show all, sequential undo, durable operation history.

## 1. Navigation drawer
### Scope
Drawer is rendered and gesture-enabled only on the Adhkar browsing route. Non-Adhkar routes must not show the drawer trigger, edge gesture, scrim, or drawer content. Navigation to another destination closes it before route transition.

### Interaction
- Opens from the right edge in RTL; closes via back, scrim, close control, or swipe.
- Visible trigger remains available in the Adhkar toolbar for discoverability/accessibility.
- Avoid conflicts with system back, vertical scrolling, horizontal focus mode, card swipe-to-hide, and counter interactions.
- Compact width: responsive, approximately 78% of phone width with a practical cap; tablet width capped and reviewed separately.
- Hierarchy: section → subgroup → dhikr. Each parent is an accordion. Use semantic icons, counts, selected state, and compact cards.
- Reordering uses stable IDs, drag handles, accessible move-up/down alternatives, and persistence. Reordering a dhikr never moves it into another group.

### Acceptance
- Drawer cannot be opened from Home, Prayer, Mushaf, Settings, Statistics, Content Management, or Widget Studio.
- It can be opened and dismissed repeatedly without losing current collection/subgroup, list scroll, counter state, or focus session.
- Parent accordion expansion and ordering survive restart.

## 2. Soap-bubble notification affordance
### Visual
- Translucent spherical bubble with iridescent pearlescent highlights, subtle rainbow rim, realistic reflection, depth, and slow low-amplitude float.
- Not a plain circle, badge, or standard FAB.
- User can tune size, opacity, and placement; no screen obstruction; support reduce-motion.
### Behavior
- Single tap executes the configured notification/dhikr action and pops/dismisses the bubble.
- Long press opens the specific bubble's notification detail/configuration.
- In-app bubble can be enabled independently from external overlay.
- External Android overlay is strictly opt-in, permission-gated, reversible, and explained. If permission is denied, retain in-app mode and never loop prompts.
- Future notification scheduling, repetition, content rotation, quiet hours, and bubble replenishment are intentionally unspecified until the user provides the promised detailed rules.
- HarmonyOS must use a separately designed native capability, not Android overlay APIs.

### Acceptance
- Bubble does not intercept unrelated controls outside its own hit target.
- It can be disabled immediately and does not reappear after disable/revoke.
- App restart restores preference but never bypasses permission.
- Tap and long press are distinguishable and accessible.

## 3. Hidden dhikr history
### Actions
Record hide-one, hide-completed, restore-one, show-all, and undo operations with unique event IDs, stable placement IDs, collection/group ID, timestamp, and undone state.
### Semantics
- Sequential Undo reverses the newest non-undone operation.
- Undo hide restores visibility; undo restore/show-all re-hides the affected IDs.
- “Show all” applies only to the current collection/group and must not alter trash/deleted records.
- A durable audit history remains visible after restart. Undo marks an event reversed; it does not erase history.
- Current short-lived completion Undo may remain as a fast affordance but should be reconciled with the durable action log.
- No operation changes counters, target overrides, favorites, notes, daily plan membership, or canonical source records.
### Acceptance
- Hide → restart → still hidden.
- Show all → restart → still visible.
- Undo multiple times reverses operations in reverse chronological order.
- Undoing a restore/show-all re-hides exactly the records affected by that action.
- Unknown/stale IDs are safely ignored and reported without data loss.

## 4. Top bars and Adhkar toolbar
- Establish consistent top-bar heights, icon sizes, title/subtitle hierarchy, hit targets, insets and scroll behavior.
- Adhkar top bar includes compact drawer affordance, contextual back, readable group title/count, and four-action overflow/menu presentation.
- Count subtitles must be at least comfortably readable on narrow phones; avoid 10sp microcopy for essential counts.
- Keep screen-specific actions contextual rather than exposing global navigation in the drawer.

## 5. Color and transparency
- Provide visual color spectrum/gradient field with hue/saturation/value control, selected-color preview, saved swatches, reset, and optional advanced HEX.
- Every opacity control relevant to user-customizable surfaces supports 0–100%, with 0 meaning fully transparent and 100 fully opaque. Text contrast remains independently enforced; do not apply opacity to text as a shortcut.
- Persist values compatibly and clamp invalid legacy values safely.

## 6. Clock format
- Add app preference SYSTEM/12_HOUR/24_HOUR, default SYSTEM for backward compatibility unless product UX explicitly chooses otherwise.
- Format only display strings. Keep Instant, LocalDateTime, alarm trigger epoch, timezone, and prayer calculation untouched.
- Test midnight/noon, 00:00, 12:00, 13:05, localized Arabic digits/AM-PM conventions, and system preference.

## 7. Repetition and text template
- Source-defined per-placement repetition remains authoritative by default.
- Overrides precedence: item > subgroup > section > source count > explicit global fallback for genuinely unspecified counts.
- Do not replace different source values with 33. Keep ijtihadi/personal count separate from source default.
- Inspect DhikrTextPresentation and upstream import data to determine whether wrappers originate in stored body, editorial markers, or Compose template. Normalize display composition once; never strip Quranic punctuation blindly.
- Regression cases include Al-Mu'awwidhatayn, plain prose adhkar, Quran ayat with source markers, basmala, trailing surah/ayah references, and text already wrapped by source.

## 8. Quality gates
- Phone: Huawei MatePad 2023 is a tablet acceptance target; also test Android phone dimensions and system gesture navigation.
- Accessibility: RTL/LTR, TalkBack labels, 44dp targets, large font, reduced motion, contrast, keyboard/alternative reorder actions.
- Persistence: process kill/restart, app update, malformed/old preference data.
- No loss of counters, user edits, custom groups, favorites, notes, sessions, trash, plans, or content package history.
- Build/test claims require exact branch-head CI evidence.


## 9. Newly approved requirements — 2026-12-08
### 9.1 Bubble interaction and settings
- Scope: in-app + external Android screens; attempt lock-screen presentation only where platform/OEM permits and expose a clear limitation/fallback.
- Style: realistic translucent liquid-glass/iridescent bubble with multiple softly blended colours; opacity 0–100%, size, palette/blend, position and motion controls.
- Motion: smooth buoyant/wind-like drift; support reduced motion and avoid obscuring content.
- Single tap expands/opens bubble content and controls. Long press plays a polished glass-shatter/pop/dissolve effect and hides it. Drag moves it; flick toward either edge docks it into dormant/minimized state; tap dock to restore.
- Bubble Studio settings: master visibility; inside/outside scope; lock-screen option subject to OS; duration and schedule; morning/evening/prayer-time triggers; day/time windows; haptics; sound; size; opacity; colours; motion; quiet hours; preview/reset. Permission must be opt-in and revocable with graceful fallback.
- Exact lead/lag offsets and duration defaults remain configurable, not hardcoded assumptions.
### 9.2 Side curtain settings and gestures
- Open from either screen edge and close by swipe; reconcile with system Back/edge navigation and do not steal vertical scroll/counter gestures.
- Dedicated settings: List / compact list / grid-card presentation where supported, density, icons/labels, icon size, width, animation/reduced-motion, edge activation, show/hide hamburger trigger, and master show/hide curtain.
- Hamburger visibility and curtain visibility are independent. Gesture-only operation remains available when hamburger is hidden.
- Hierarchical dropdown/accordion sections and persisted drag-and-drop ordering for groups, subgroups and dhikr within parent boundaries. Accessible move-up/down alternatives are required.
### 9.3 Editing and ordering
- Reorder adhkar within their group and reorder groups/categories within their parent using drag-and-drop; persist stable IDs and do not move records across parents implicitly.
- Rename user-created groups and editable category labels. For canonical source categories, use a user-owned display alias instead of mutating source taxonomy/text/IDs.
- Renaming/reordering must preserve counts, target overrides, notes, favorites, plans, visibility history and stable placement identity.
### 9.4 Hidden-item restoration preferences
- Existing short Undo remains behavior-identical.
- Long-press Undo restores all currently hidden adhkar; preserve audit history and provide clear feedback/confirmation as appropriate.
- Add separate settings: restore hidden items when exiting a category before completing its adhkar; and restore hidden items automatically when leaving and returning to a category. Each preference is independently switchable.
- Automatic restoration is recorded as a durable, undoable history event. It never resets counters or modifies Trash/deleted items.


## 10. Current implementation note — 2026-12-08
- Bubble/Curtain/Restoration preference data models and an isolated SharedPreferences repository have been added on the feature branch. These contracts are not yet connected to Settings UI.
- The existing Undo button now has a long-press Restore All path; its ordinary tap remains one-step Undo. The global restore records a SHOW_ALL event and restores known hidden/dismissed placements without changing counters or Trash.
- Pure JVM and Android persistence test sources have been added but not executed. Do not treat these additions as a validated build or finished feature.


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
