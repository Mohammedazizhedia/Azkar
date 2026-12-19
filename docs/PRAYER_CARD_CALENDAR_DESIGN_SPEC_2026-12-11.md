# Prayer, Calendar & Unified Card Experience — 2026-12-11

**Status:** Approved product requirements; implementation not yet claimed.
**Baseline:** Android Native / Jetpack Compose. Preserve `VERSION=0.3.0-dev`, `BUILD_NUMBER=10`, application ID and signing identity. No APK build/dispatch without explicit user authorization.

## 1. Product intent

Deliver a coherent, premium prayer experience and extend the same design language across the Azkar app. This is not a request to replace the prayer calculator, alarm scheduler, settings repository, calendar engine, Qibla bearing engine or accountability data. Reuse existing domain logic and change only the UI/data contracts strictly required.

## 2. Prayer dashboard order

1. Previous prayer: name, scheduled time and elapsed time.
2. Next prayer: large, high-contrast Arabic prayer name and prominent scheduled time.
3. Live remaining countdown: hours, minutes and seconds.
4. Vertical timetable, in this exact order:
   - Fajr
   - Sunrise (solar event, not a Fard prayer)
   - Dhuhr
   - Asr
   - Maghrib
   - Isha

Every row is a premium card with semantic icon, readable time, clear state and consistent alignment. The next prayer is highlighted. Passed prayers remain visible but visually secondary. Avoid oversized frames, excessive outer margins and repeated nested cards.

## 3. Prayer-time interactions

### Tap a prayer time
- Open a focused adjustment editor for that prayer's minute correction.
- Show current base time, current correction and resulting time.
- Require a clear confirmation before applying.
- Store corrections independently for each prayer, within validated bounds.
- Recompute the displayed time for the selected prayer and propagate consistently to all dependent surfaces and alarm scheduling.
- Do not modify other prayer corrections, calculation method, location, timezone or manually entered timetable.

### Tap a prayer row
- Open the unified Hijri/Gregorian calendar focused on the selected prayer and date.
- Show the selected prayer's time for each date using the active location, timezone and calculation source.

### Tap the timetable card
- Open the same calendar with all five Fard prayers plus sunrise visible for the selected date.

## 4. Unified Hijri/Gregorian calendar

- Every calendar in the app presents Hijri and Gregorian dates together.
- Provide month navigation, date tapping, direct date entry and a date picker/jump-to-day action.
- Make the selected date visually obvious and preserve it when navigating into prayer details and back.
- Clearly disclose the Hijri convention/source and existing user offset settings; do not silently change the calendar engine or date policy.
- Calendar events must use the selected date and current saved location/timezone. Do not infer or fabricate unavailable times.

## 5. Shared card visual system

Apply one coherent visual identity to:
- Prayer previous/next/countdown cards
- Prayer timetable and monthly calendar
- Qibla compass
- Prayer details and supporting screens
- Home, Adhkar, Quran, Settings and other app surfaces as subsequent work batches.

Required card appearance:
- Both light and dark modes for every shared card family.
- Deep true-matte black with raised matte-gold accents.
- Matte-white with raised matte-gold accents.
- User-selectable alternate color families/palettes; the black/gold and white/gold presets must not remove existing palette choices.
- Shared design tokens for surface, elevation, edge treatment, typography, spacing, radius and motion.
- Independent card-family or per-card preferences only where compatible with existing settings; preserve existing home-theme independence and overrides.
- Preview/Apply/Cancel behavior where appearance settings are edited; do not persist un-applied previews.

Implement convincing depth using layered elevation, ambient/cast shadows, subtle edge highlights, restrained gradients and separated surface planes. This is a Compose-rendered depth treatment, not a claim of physical 3D geometry or material refraction.

## 6. Other screens and responsive consistency

- Apply the same card grammar and hierarchy to Prayer, Calendar, Qibla and supporting prayer screens first.
- Extend the shared system to other app areas in controlled, screen-by-screen batches.
- Keep Arabic typography crisp, large times legible, icons semantically meaningful and RTL correct.
- Verify phone/tablet, portrait/landscape, dynamic type and reduced-motion behavior.
- Maintain 44dp minimum touch targets and measure contrast against WCAG AA targets; do not claim compliance without measurements.
- Do not stretch cards/compass unnecessarily on tablets; respect the existing content maximum width and responsive layout rules.

## 7. Drag-and-drop affordance

- Every reorderable row/card displays a visible drag handle.
- Start drag only from the handle, keeping normal tap, vertical scroll, swipe-to-complete and other gestures intact.
- Preserve stable item IDs, current ordering outside the moved range, and parent/group boundaries.
- Provide clear pressed/dragging/drop-target feedback and accessibility semantics for move actions.
- The handle must be visible in the UI, not merely implemented as an invisible long-press gesture.

## 8. Non-regression boundaries

- Preserve prayer calculations and their disclosed source/method unless a separately tested domain fix is required.
- Preserve prayer history, accountability, alarm preferences, audio URI permissions, location, timezone, calendar offsets and all user-owned data.
- Do not enable permissions silently.
- Keep Android implementation separate from any future HarmonyOS-native implementation claims.
- Do not change app version/build, application ID, signing or release configuration.
- No APK, device acceptance or merge is claimed by a documentation-only batch.

## 9. Delivery sequence

1. Audit existing prayer dashboard, per-prayer offsets, calendar engine, design tokens and shared card components.
2. Implement the prayer dashboard hierarchy and per-prayer confirmed minute correction using existing repositories.
3. Implement prayer-row/timetable calendar navigation with Hijri + Gregorian date selection and direct date jump.
4. Apply the unified matte card system to Prayer, Calendar and Qibla.
5. Add visible drag handles to existing reorderable lists and verify gesture boundaries.
6. Extend card system across Home, Adhkar, Quran and Settings in isolated batches.
7. Run exact-head CI, regression tests and screenshot/layout review; then obtain Huawei MatePad 2023 and Android phone acceptance before closing UX work.
