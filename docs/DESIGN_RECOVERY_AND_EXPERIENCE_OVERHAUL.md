# Design recovery and experience overhaul

Date: 2026-12-05
Status: approved direction from the product owner; implementation is staged and not yet complete.

## Primary product reference

The Quran experience must use Madarsoft's Madinah Mushaf app as the primary interaction and product reference:
https://play.google.com/store/apps/details?id=com.madarsoft.quran

This is a reference for the user experience, not permission to copy proprietary assets, page images, code, or licensed datasets.

Required Quran interaction:
- Preserve a faithful Madinah Mushaf reading mode and clear page/surah/juz navigation.
- Difficult/less-common words are visually distinguished with a configurable, calm color system.
- Tapping a highlighted word opens a contextual action sheet/menu for its word meaning and available related actions.
- Long-pressing an ayah opens its contextual actions (tafsir, copy/share, bookmark, audio when the relevant content package is installed).
- A word's color is a semantic state, not decorative highlighting; provide a legend and a setting to enable/disable it.
- Do not imply that tafsir, meanings, tajweed, audio, or page art are available until the relevant verified/licensed package is installed.

Google Play reference listing describes Madinah Mushaf text, offline reading/audio, tafsir choices, long-press ayah actions, bookmarks, and reading customization. The requested difficult-word color-and-tap menu is an explicit Azkar product requirement.

## Visual design direction

Use one coherent visual system across phone and tablet:
- Calm editorial Islamic design: warm paper/ivory reading surfaces, deep emerald/ink accents, restrained brass highlights, and a disciplined night palette.
- Prioritize typography, spacing, alignment, hierarchy, and meaningful whitespace over gradients, glow, borders, or ornamental frames.
- Remove oversized icon frames and nested card borders. Icons should have consistent optical size, stroke weight, hit area, and baseline; decorative containers must be optional and independently size-controlled.
- Card surfaces should have one subtle edge treatment at most. No thick border around an icon and another thick border around its parent card.
- Use responsive grids: two-column tiles on compact screens where they fit; adaptive 2–4 column layout on tablets. Keep icon, title, subtitle, and touch target proportions consistent.
- Settings navigation should use clear sections, readable selected states, and compact segmented/tab controls rather than a visually heavy color bar.
- Every secondary screen must expose a visible Home/back route and support Android system Back.

## Screen-by-screen redesign and acceptance criteria

### 1. Home dashboard
- Rebuild the tile composition with a clear primary action, compact secondary actions, and consistent icon alignment.
- Remove thick frames around icons and the card beneath them.
- Use adaptive grid sizing and tune icon size independently from tile size.
- Acceptance: no clipping/overlap at phone or tablet widths; icons have consistent visual weight; tile borders are subtle and adjustable.

### 2. Adhkar browsing and cards
- Provide persistent Home navigation and a visible selection affordance.
- Long-pressing a dhikr selects it; selection mode exposes copy, share, add-to-plan, and bulk actions.
- Keep a normal tap dedicated to the counter/action behavior; long-press must not increment the counter.
- Redesign cards around Arabic text as the hero, with compact title/source/virtue hierarchy and a clear counter control.
- Acceptance: long press reliably selects one item, multi-select works, and copy/share use the selected original text.

### 3. Daily plan
- Replace the plain checklist with a dynamic daily dashboard: progress ring/hero, remaining tasks, streak/weekly rhythm, time-of-day sections, and quick completion.
- Support actionable task destinations (open the selected dhikr collection or Quran target), not only checkboxes.
- Allow target editing, reorder, reschedule, repeat rules, and add/remove task flows without losing progress.
- Acceptance: progress is derived from persisted task state; tasks can be resumed from the plan; empty, partial, and completed states are designed.

### 4. Prayer times
- Rebuild the screen with a strong next-prayer hero and live countdown, compact six-prayer timeline, clear current/next states, location/date metadata, and direct Qibla/alerts actions.
- Distinguish calculated from manual schedules and retain the local official-verification caveat.
- Acceptance: no fabricated official times; countdown follows saved timezone; all six times remain legible on phone and tablet.

### 5. Widgets
- Redesign actual Glance compositions as distinct layouts, not just recolored copies: next prayer, full prayer strip, daily dhikr counter, ayah/quote, continue reading, and compact combination.
- Use a small number of coherent widget families with real size-specific layouts and legible typography.
- Acceptance: each widget type has a distinct purpose and layout; preview matches rendered widget; resizing and pinning are tested on a real launcher before claiming completion.

### 6. Settings
- Replace the heavy settings color bar with a clear section navigation system and consistent selected/disabled states.
- Group controls by task; show live previews for appearance changes; keep advanced controls out of the primary path.
- Acceptance: user can identify current section, change a setting, and understand its effect without scrolling through unrelated controls.

## Implementation order

1. Interaction and navigation bugs: Home return from adhkar, long-press selection, copy/share correctness.
2. Shared visual primitives: icon tile sizing, surface borders, card elevation/radius, settings navigation.
3. Home and adhkar card redesign.
4. Daily plan redesign and task actions.
5. Prayer dashboard redesign.
6. Widget family redesign and real-launcher verification.
7. Quran reference alignment: difficult-word color legend and tap menu; Madinah Mushaf navigation, ayah long-press actions, verified content packages.
8. Phone/tablet accessibility and visual regression review, then CI and release build.

## Non-negotiable quality gates

- Do not mark a screen redesigned because only colors changed.
- Do not claim a feature is working until the source change is compiled and exercised.
- Keep Quran source text exact; do not generate or paraphrase ayat.
- Keep content licensing and provenance visible; never copy Madarsoft's proprietary assets or implementation.
- Test phone and tablet layouts, RTL, large font, light/dark themes, touch target sizes, and Android Back.
- Update PROJECT_STATE.md after every meaningful implementation increment.
