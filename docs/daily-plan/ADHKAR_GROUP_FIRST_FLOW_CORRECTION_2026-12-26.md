# Adhkar group-first flow correction — 2026-12-26

## Root cause
The previous implementation added the group-name confirmation dialog but continued to render the old Adhkar authoring dialog immediately after confirmation. That dialog still exposed the legacy split between individual dhikr and saved-group linking, the extra destination-group picker, and the separate composite-group dialog. The name-first step therefore changed only the first screen, not the actual creation flow.

## Correction on main
- The new-group path now renders only the group-name dialog until the name is confirmed.
- After confirmation, it opens the unified V11 tree selector. Section and subgroup nodes remain collapsed initially; the user can select a whole section, a subgroup, or individual dhikr and combine these selections.
- The new-group path no longer renders the legacy "اختيار أذكار / اختيار مجموعات" switch, saved-group destination picker, or the old add-to-existing-group controls.
- The selected canonical V11 dhikr IDs are saved in one newly named user group. The existing V2 authoring callback creates the group and links that group to the daily plan with the selected time, recurrence, and active date range.
- Legacy editing/linking controls remain available only for editing existing records; they are not reachable in the new-group creation path. Historical data and migration stores are untouched.

## Code
- `androidApp/src/main/java/ai/bfb/azkar/DailyPlanAdhkarRuleEditorDialog.kt`
- Commit: `bfb994a3bffd5932163d357eec2c996ef11915e8`

## Verification
- Static source inspection confirms the name dialog gates the selector and legacy controls are guarded out of new-group creation.
- Kotlin compilation, unit tests, Android test compilation, and lint are still required on the exact updated main head.
- No emulator/device run is claimed. A new APK should be produced only after the verification workflow succeeds and the user requests it.
