# Daily Plan V1 isolation

Status: source-set isolation applied on `main`; remaining V1-only test references are archived and removed from active test source sets.

## Result
- Removed `androidApp/src/main/java/ai/bfb/azkar/DailyPlanDashboardScreen.kt` from the Android source set.
- Preserved its exact original source as `docs/archive/legacy/DailyPlanDashboardScreen.V1.kt.archive`; the archive is outside every Android source set and is not compiled.
- Verified `MainActivity.kt` routes to `DailyPlanDashboardV2Screen` and has no V1 dashboard reference.
- Verified `DailyPlanDashboardV2Preview.kt` has no V1 dashboard/task-model reference.
- Updated the V2 rule-store ownership comment: V2 date-scoped progress stores own active progress.
- Removed V1-only test classes that referenced deleted `DailyPlanTask`, `DailyTaskKind`, `DailyPlanStore`, and V1 helper functions from active test source sets; exact originals are preserved under `docs/archive/legacy/tests/`.
- Audited the remaining daily-plan test paths. V2 tests remain active; migration-specific tests and the `LegacyDailyPlanTaskMapper` tests remain because they verify safe, lossless historical import rather than the V1 UI.
- Removed the remaining V1-only test references exposed by the first CI compile: `DailyPlanEidDateMapTest` is archived in full, and the `dailyPlanTaskDueDate` assertion is extracted from the mixed scheduler test into its own archive. Active V2 scheduler tests remain in place; no V1 date-offset helper was restored to runtime.

## Remaining compatibility boundary
- The active V2 dashboard has one read-only boundary, `DailyPlanLegacyPresentationAdapter`, for rendering already-migrated historical items when current canonical content is unavailable. It does not invoke V1 screens, write V1 data, or own progress.
- `LegacyDailyPlanTaskMapper`, the legacy payload serializer, and the legacy date-progress reader are restricted to verified migration / lossless historical round-trip responsibilities. New V2 authoring does not create V1 task records.

## Deliberately retained
- V1 preference data remains available only to the verified migration/dry-run path.
- Migration mapper, journal, staged progress, closure snapshots, and historical records remain intact.
- No user progress or historical data was deleted.
- The V12 JSON was not modified.

## Verification status
- GitHub confirms the old V1 source path and retired V1 test paths return 404; their archived copies exist outside source sets.
- A dedicated `[verify]` commit triggers unit tests, Kotlin compilation, Android test compilation, and lint only. APK packaging and emulator execution are disabled for this verification.
- The repository's previously known V12 importer test failures are outside this isolation change and were not edited.
undefined