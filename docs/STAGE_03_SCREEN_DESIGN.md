# Stage 3 — Screen & Widget Design Specification

**Status:** Design baseline v0.1 — in progress; not a final UI implementation.
**Date:** 2026-12-04

## 1. Design intent
Create a calm, highly legible devotional companion. Prioritize dhikr text, repetition target, current progress, and provenance. Keep interactions predictable, low-motion, and usable one-handed. Preserve all 16 user-retained theme directions.

## 2. Navigation model
Primary destinations: **الرئيسية** (Home), **المجموعات** (Collections), **الإحصائيات** (Statistics), and **الإعدادات** (Settings). Global actions include search, favorites, content management/import, and help/about. Use a bottom bar on compact phones; use a navigation rail and optional two-pane layout on tablets. Preserve RTL ordering and visible labels.

## 3. Screen specifications

### Home / Today
- Header with date, selected collection, search, and content-management entry.
- Session summary with completed/planned counts and quiet progress.
- Collection selector: morning, evening, after-prayer, favorites, and custom groups.
- Dhikr list with stable placement identity, Arabic text, source/provenance, target, and current progress.
- Keep draft/unverified warning visible; never imply religious verification.
- Continue resumes the last active session without resetting progress.

### Dhikr card
- Arabic text is primary, wraps naturally, and respects font scaling.
- Source/virtue details are secondary and expandable; essential provenance is never truncated.
- Large increment target (minimum 48dp), visible completed/target values, and clear decrement/undo semantics.
- Editing target is separate from progress: 2/3 -> 2/5 preserves 2 completed.
- Count alternatives remain explicit selectable options.
- Completion is distinct and has configurable next behavior with Undo.

### Session / Focus mode
- One dhikr at a time, large Arabic type, high-contrast count, minimal controls.
- Optional screen-awake setting; respect accessibility and battery settings.
- Eyes-free interaction is optional and must provide accessible feedback.
- Restore active session and last item after relaunch/process death.

### Groups and content management
- Create, rename, reorder, move, archive, and delete groups with confirmation.
- Import: select/paste -> validate -> stage draft -> review diff -> explicit approval -> rollback history.
- Show field-level changes before approval.
- Keep seed content isolated from counters, favorites, notes, overrides, and custom ordering.

### Statistics
- Daily, weekly, monthly, yearly views with clearly defined metrics.
- Heatmap/streaks are optional and must avoid pressure or shame.
- Empty state explains how data appears; never present sample history as real.

### Settings
- Appearance: System / Light / Dark; preview all 16 retained themes and apply/revert safely.
- Arabic-first type choices only after license and shaping validation; scalable text.
- Repetition defaults: global -> group/category -> individual, with inheritance clearly labelled.
- Completion behavior, haptics, sound, reduced motion, language, privacy, backup/export/import.
- Theme/font changes preview immediately and never modify content or counter data.

### Widget Studio
- Template gallery without a fixed 30-template cap.
- Preview small/medium/large and responsive widget layouts.
- Configure content source, collection, theme, typography, background/transparency, and actions.
- Universal widget actions must share app counter/session rules.
- Preview loading, empty, error, and configured states.
- Android Glance and HarmonyOS native widgets are separate implementations.

## 4. Required UI states
Every applicable screen/component defines Loading, Empty, Error, Success, Disabled, Focus/Pressed/Selected, and Completed states. Errors preserve user input; success feedback stays quiet; completed actions provide clear next behavior and Undo.

## 5. Layout and accessibility
- Arabic-first RTL with correct shaping, diacritics, punctuation, and mixed Arabic/Latin; support LTR.
- Compact phone, expanded phone, and tablet breakpoints; no fixed-width text cards.
- Minimum 48dp interactive targets; scalable typography and content descriptions.
- WCAG 2.2 AA targets: 4.5:1 normal text, 3:1 large text/essential graphics.
- Respect system font scale, display size, reduced motion, and screen readers.
- Do not encode meaning by color alone.
- Test long Arabic strings, Quranic marks, numerals, landscape, split-screen, and large text.

## 6. Theme and icon decisions
- Retain all 16 named theme directions from `docs/BRAND_IDENTITY_PROPOSAL.md`; each requires separately tuned Light and Dark tokens.
- Theme candidates remain provisional until contrast matrices and device rendering are tested.
- **User-selected icon artwork direction (2026-12-04):** use the latest ornate bilingual Azkar icon concept containing both «أذكار» and “Azkar”. This supersedes the text-free exploration.
- The exact selected image is not yet committed as a binary asset. Do not substitute a newly generated variant or claim the launcher icon changed until the exact artwork is available and converted into Android adaptive-icon assets. Verify safe zones and small-size legibility.

## 7. Review gates and deliverables
Prepare comparable mockups for Home (phone/tablet), Dhikr Card (incomplete/completed), Focus Mode, Settings appearance preview (all 16 themes, Light/Dark), and Widget Studio. Review RTL/LTR, large text, contrast, and accessibility before implementation.

This is a design baseline, not approval of final screens, exact colors, fonts, or component styling. No production UI changes are authorized by this document alone.

## 8. Acceptance checklist
- [ ] Phone and tablet mockups reviewed.
- [ ] RTL/LTR and Light/Dark variants reviewed.
- [ ] Loading, empty, error, success, disabled, focus, and completed states reviewed.
- [ ] All 16 theme directions retained and individually tokenized.
- [ ] Contrast matrix passes for actual components and states.
- [ ] Arabic shaping and font licensing validated.
- [ ] Appearance preview and Widget Studio flows reviewed.
- [ ] Exact selected bilingual icon artwork added and adaptive assets verified.
- [ ] User approves final screen designs before implementation.
