# Daily Adhkar presentation pass — 2026-12-25

## Scope
- Daily Plan Adhkar presentation only; Quran and Prayer are unchanged.
- No source text, source reference, repetition wording, group membership, counter data, or progress storage is modified.
- No APK build or emulator run.

## Changes on main
- `AdhkarReadingCard.kt`: reorder the card zones so the canonical dhikr text is followed by its counter/action area, then the expandable source/virtue/editorial details.
- `DailyPlanDashboardV2Preview.kt`: remove the redundant section-wide completed/percentage summary and its duplicate progress bar. Each linked group keeps its own card, member count, completed count, percentage, progress bar, reorder affordance, and open-group action.
- Existing group-link and progress-context resolution remain unchanged.

## Editorial source safeguards
- V11 remains the immutable source baseline (288 canonical adhkar records / 347 display placements / 25 sections; source JSON retains the original rows).
- Similar or repeated wording is not merged automatically.
- Original repetition text, source, benefit, provenance, and proposed taxonomy labels remain preserved.
- The package remains DRAFT / not religiously certified. Linguistic editing and religious/source verification must be recorded separately; no wording or attribution is changed by this presentation pass.

## Verification
- Source review confirmed the adhkar rule editor already supports once-only, daily, weekly, monthly, and yearly recurrence, optional time, and group links/composite groups; these working behaviors were intentionally left unchanged.
- Verification-only GitHub Actions run is triggered by this commit. Await Kotlin/unit tests, Android test compilation, and lint before closing the pass.
- No APK, emulator, or device validation has been performed.
