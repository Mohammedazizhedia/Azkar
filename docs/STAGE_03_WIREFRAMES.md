# Stage 3 — Screen Wireframes & Interaction Blueprint

**Status:** v0.1 working blueprint; review required before production UI implementation.  
**Date:** 2026-12-04  
**Parent specification:** `docs/STAGE_03_SCREEN_DESIGN.md`

This document turns the screen specification into concrete layout and interaction contracts. It is intentionally theme-neutral: all 16 retained theme directions must be previewable without changing content or counter state. These wireframes are not approval of final colors, fonts, or icon artwork.

## 1. Global shell

### Compact phone
- Top app bar: selected collection/title, search action, content-management action.
- Main content: vertically scrolling screen with safe-area insets.
- Bottom navigation: الرئيسية / المجموعات / الإحصائيات / الإعدادات, with icon plus visible Arabic label.
- Keep primary counting controls within comfortable thumb reach; do not place destructive actions beside increment.

### Expanded phone and tablet
- Replace bottom navigation with a labelled navigation rail when width allows.
- On wide tablet layouts, use a two-pane structure: collection/navigation pane and content pane.
- Keep reading width constrained for long Arabic passages; do not stretch text across the full tablet width.
- Support portrait, landscape, split-screen, and resizable windows.

## 2. Home / Today

**Hierarchy**
1. Greeting/date and selected collection.
2. Compact daily progress summary (completed / planned), never fabricated history.
3. Collection chips or selector: الصباح، المساء، بعد الصلاة، المفضلة، مجموعاتي.
4. Persistent draft warning when any displayed package is unverified.
5. Dhikr cards in stable collection order.

**Dhikr card — incomplete**
- Title and optional timing label.
- Full Arabic body with expandable source/virtue details.
- Current count and target shown as separate values.
- Large primary increment action; decrement/undo is secondary and clearly labelled.
- Target editor opens separately and preserves completed count (2/3 → 2/5).
- If count alternatives exist, expose a selector; never silently choose an editorially ambiguous option.

**Dhikr card — completed**
- Explicit completed state and completed/target values.
- Offer the configured next action, but do not silently hide or advance until the user-approved completion behavior is defined.
- Provide a 10-second Undo contract when completion is eventually implemented.
- Completion must not delete the item or erase its count.

## 3. Focus Mode

- One dhikr at a time, centered reading column, large Arabic type.
- High-contrast progress and target with one dominant increment action.
- Secondary controls: previous/next, pause/exit, optional haptic/audio settings.
- Restore the active session and current item after process death.
- Screen-awake behavior is opt-in and must respect system power/accessibility settings.
- Eyes-free operation is optional; all actions need accessible non-audio alternatives.

## 4. Collections and content management

**Collections screen**
- Collection list with item count and custom ordering.
- Create, rename, reorder, move, archive, and delete actions separated from normal reading.
- Confirm destructive actions and preserve a recoverable 30-day trash for manual deletion.

**Content management flow**
1. Choose source (JSON initially; XLSX only after secure parser design).
2. Validate package and show precise errors without discarding entered content.
3. Stage as DRAFT; do not alter current approved content.
4. Move explicitly to REVIEW.
5. Show summary and field-level diff: added, unchanged, modified, proposed removal.
6. Require fresh review fingerprint before approval.
7. Keep immutable approved history and explicit rollback confirmation.
8. Never change counters, favorites, notes, sessions, overrides, or custom order during content replacement.

## 5. Statistics

- Summary cards: today, week, month, year.
- Clearly define whether a metric counts completed repetitions, completed adhkar, or sessions.
- Empty state explains that statistics appear after real use; no sample values presented as user history.
- Streaks and heatmaps are optional and must not use guilt-inducing language.

## 6. Settings and appearance preview

- Appearance mode: System / Light / Dark.
- Theme gallery contains all 16 retained directions; each tile previews both Light and Dark.
- Theme application is immediate and reversible, and cannot mutate content/counters.
- Typography controls must preserve Arabic shaping, diacritics, Quranic marks, and mixed RTL/LTR.
- Repetition defaults expose inheritance: global → collection/category → individual.
- Completion behavior, haptics, sound, reduced motion, language, privacy, backup/export/import remain separate settings groups.
- Do not present candidate fonts as selected until license and device shaping checks pass.

## 7. Widget Studio

- Gallery with no fixed template-count ceiling.
- Preview sizes: small, medium, large; include phone and tablet host surfaces.
- Configure source collection, theme, typography, background/transparency, and actions.
- Preview configured, empty, loading, and error states.
- Widget actions must invoke the same counter/session domain rules as the app.
- Android Glance and HarmonyOS native widgets are distinct platform implementations.

## 8. Interaction and state matrix

| Component | Required states | Safety / persistence rule |
|---|---|---|
| Dhikr card | idle, pressed, incomplete, completed, error | Stable placement ID; progress independent of target |
| Target editor | unchanged, edited, invalid, saved | Preserve completed count; reject values below 1 |
| Content package | draft, review, approved, superseded, invalid | Approval only with fresh fingerprint |
| Collection | empty, populated, selected, archived | User ordering stored outside seed package |
| Theme tile | preview, selected, applied | Theme changes never touch user data |
| Widget preview | loading, empty, configured, error | No fake live data or unsupported actions |

## 9. Accessibility and quality gates

- Minimum interactive target 48dp.
- WCAG 2.2 AA contrast targets: 4.5:1 normal text; 3:1 large text and essential graphics.
- Do not use color alone to communicate completion, error, or selection.
- Validate system font scaling, TalkBack labels/order, keyboard/focus navigation, reduced motion, and display-size changes.
- Test Arabic ligatures, tashkeel, Quranic marks, punctuation, numerals, long passages, and embedded Latin references.
- Test compact phone, expanded phone, tablet, landscape, and split-screen.
- No final UI implementation until the user reviews and approves the visual mockups.

## 10. Review deliverables and exit criteria

- [ ] Home phone and tablet composition.
- [ ] Incomplete and completed Dhikr card.
- [ ] Focus Mode.
- [ ] Collections and content-management flow.
- [ ] Statistics empty and populated states.
- [ ] Settings gallery showing all 16 themes in Light/Dark.
- [ ] Widget Studio and widget size previews.
- [ ] Arabic RTL and mixed-direction review.
- [ ] Contrast and accessibility audit.
- [ ] User visual approval.

## 11. Known dependencies

- Exact selected bilingual icon image must be supplied as an image attachment; external share links have not yielded the original binary.
- Final font choice requires licensing and Arabic shaping checks.
- Exact palette values remain provisional.
- Completion behavior (hide, remain, or advance) requires explicit product decision before implementation.
- This blueprint does not claim a build, test run, visual approval, or launcher icon update.
