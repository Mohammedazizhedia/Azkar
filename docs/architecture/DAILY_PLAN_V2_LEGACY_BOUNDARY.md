# Daily Plan V2 and legacy compatibility boundary

Updated: 2026-12-25

## Active runtime

- `MainActivity` routes the Daily Plan experience to `DailyPlanDashboardV2Screen`.
- New Daily Plan UI, behavior, and bug fixes belong to the V2 implementation and its domain/data collaborators.
- Do not reconnect the retired V1 dashboard as a fallback or create a second active plan route.

## Retained compatibility code

- `androidApp/src/main/java/ai/bfb/azkar/DailyPlanDashboardScreen.kt` is not the active Compose dashboard.
- Its legacy task models/helpers and old store are retained only while existing unit/instrumentation tests and migration compatibility still depend on them.
- The V1-to-V2 migration reader remains active for existing saved data; this is a data-compatibility path, not a second UI path.

## Safe retirement gate

Do not delete or move the retained compatibility source until all of the following are true:

1. Existing tests that exercise the old task models/store have been migrated to V2/domain equivalents or explicitly replaced with equivalent coverage.
2. The migration reader no longer depends on the typed V1 payload and its conversion path has a separately verified retirement plan.
3. A repository-wide production and test reference audit confirms no remaining consumers.
4. The resulting change passes exact-head Kotlin compilation, unit tests, Android test compilation, and lint.

Until then, keep the legacy compatibility source isolated from runtime navigation and avoid mixing it into new V2 feature work.
