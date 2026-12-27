# Daily Plan V1 isolation

Status: source-set isolation applied on `main`.

## Result
- Removed `androidApp/src/main/java/ai/bfb/azkar/DailyPlanDashboardScreen.kt` from the Android source set.
- Preserved its exact original source as `docs/archive/legacy/DailyPlanDashboardScreen.V1.kt.archive`; the archive is outside every Android source set and is not compiled.
- Verified `MainActivity.kt` routes to `DailyPlanDashboardV2Screen` and has no V1 dashboard reference.
- Verified `DailyPlanDashboardV2Preview.kt` has no V1 dashboard/task-model reference.
- Updated the V2 rule-store ownership comment: V2 date-scoped progress stores own active progress.

## Deliberately retained
- V1 preference data remains available only to the verified migration/dry-run path.
- Migration mapper, journal, staged progress, closure snapshots, and historical records remain intact.
- No user progress or historical data was deleted.
- The V12 JSON was not modified.

## Verification status
- GitHub confirms the old V1 source path returns 404 and the archive exists.
- CI was triggered by the main-branch pushes and is still running; no passing result is claimed here.
- The repository's previously known V12 importer test failures are outside this isolation change and were not edited.
