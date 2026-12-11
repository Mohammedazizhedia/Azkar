> **Current architecture checkpoint — 2026-12-11:** The canonical source is `main` at `189c471dcf6932bc8c57a896dddc6657093b8651`. The Android project is Kotlin/Jetpack Compose only; native HarmonyOS ArkTS/ArkUI has not been implemented. MainActivity is 8,377 lines on main. The separate #103–109 work branch contains feature additions plus incremental extractions; it is not yet a completed architecture decomposition. See [the recovery audit](PROJECT_RECOVERY_AUDIT_2026-12-11.md) and [the active roadmap](../ROADMAP.md). Historical architecture notes below remain design context, not proof that the target architecture is implemented.

# Azkar Architecture Baseline

**Version:** 0.1 — working architecture baseline  
**Date:** 2026-12-04  
**Status:** Stage 4 started; not a claim that the target architecture is fully implemented.

## 1. Current implementation baseline

- Android: Kotlin, Jetpack Compose, Material 3, Android Glance.
- Application ID and namespace: `ai.bfb.azkar`.
- Current main UI is concentrated in `MainActivity.kt`; this is a prototype boundary and should be decomposed incrementally.
- Content domain models, schema-v1 codec/validator, diffing, local atomic package store, repository interface/adapter, and counter rules already exist.
- Settings and counter values currently use separate SharedPreferences files/keys, with some settings logic embedded in the Compose root.
- The basic widget is static demonstration content; it is not yet connected to the counter/content repository.
- HarmonyOS is a separate native deliverable and is not implemented in this Android module.

## 2. Target logical boundaries

| Boundary | Owns | Must not own |
|---|---|---|
| Presentation | Compose screens, navigation, UI state, accessibility semantics | Persistence formats, content approval rules |
| Domain | Counter rules, repetition inheritance, settings models, content lifecycle contracts | Android Context, Compose, network SDKs |
| Data | Repository adapters, database/preferences, import/export, migrations | UI navigation or visual tokens |
| Platform | Android notifications/widgets/permissions; separate HarmonyOS adapters | Shared business rules duplicated across platforms |
| Security | Key lifecycle, encryption, backup policy, threat model | Plaintext secret logging or embedded keys |

## 3. Dependency direction

- Presentation depends on domain contracts and invokes repositories through interfaces.
- Data implements domain repository contracts.
- Domain remains Kotlin/JVM-compatible wherever practical and has no Android/Compose imports.
- Platform-specific features are exposed behind narrow interfaces.
- No Google Services or Google SDK may be introduced into Mode A.
- No signing keys, passwords, tokens, or private user data may enter source control.

## 4. Settings contract (Stage 4 foundation)

The first platform-neutral settings contract is implemented in:
- `androidApp/src/main/java/ai/bfb/azkar/domain/settings/AppSettings.kt`

It includes:
- System/Light/Dark appearance mode.
- Stable IDs for all 16 retained theme directions.
- Bounded font scaling (0.85–1.60).
- Reduced motion, haptics, and sound preferences.
- Positive global repetition default.
- Explicit completion behavior choices; default remains KEEP_VISIBLE until the user selects another behavior.
- Focus Mode screen-awake preference.
- A repository interface that separates persistence from presentation.

This contract is not yet wired into the current Compose UI or migrated from existing SharedPreferences. Existing keys must be preserved and migrated deliberately; do not delete or rename them until migration tests exist.

## 5. Persistence and migration strategy

- Keep user-owned state separate from replaceable seed content.
- Introduce versioned database migrations before moving counters, sessions, favorites, notes, or ordering.
- Preserve existing SharedPreferences keys during any migration and provide rollback-safe reads.
- Repository writes must be atomic where multiple related values form one logical update.
- Avoid destructive migration and never reset counter progress as a side effect of settings changes.
- Decide Room versus another local store only after mapping query patterns, backup needs, and platform sharing requirements.

## 6. Navigation and UI state

- Use one app-level navigation state with stable destinations: Home, Collections, Statistics, Settings, Content Management, Focus Mode.
- Screen state must survive configuration changes where appropriate; long-lived user state belongs in repositories, not transient composable state.
- Deep links and widget actions must route through the same domain use cases as in-app controls.
- Tablet navigation should adapt to available width without duplicating business logic.

## 7. Privacy and offline-first constraints

- Core reading, counting, settings, and content review must work offline.
- Network sync is opt-in and deferred to the backup/security stage.
- Request only permissions required by an enabled feature.
- Treat imported content as untrusted input; enforce schema, size, archive, and parser limits.
- Do not add analytics or telemetry without an explicit privacy design and user-facing controls.

## 8. Stage 4 implementation sequence

1. [x] Define platform-neutral typed settings model and repository boundary.
2. [x] Represent all 16 themes with stable identifiers.
3. [x] Define validation for font scale and repetition defaults.
4. [ ] Add repository adapter and backward-compatible SharedPreferences mapping.
5. [ ] Add settings persistence and migration tests.
6. [ ] Extract counter/content/settings use cases from Compose root.
7. [ ] Introduce navigation boundary and responsive destinations.
8. [ ] Select database technology and document schema/migration plan.
9. [ ] Integrate settings with UI only after preserving all existing preference keys.
10. [ ] Verify theme and font changes apply immediately, with accessibility checks.

## 9. Explicit non-goals for this milestone

- No final palette hex values or font are approved.
- No launcher icon or app identity change.
- No applicationId, signing, secrets, or build workflow changes.
- No deletion of old preferences or user data.
- No claim of test/build success until a real run is recorded.

## Stage 4 implementation update — 2026-12-04
- Added `data/settings/SharedPreferencesSettingsRepository.kt` as a backward-compatible adapter over the existing `azkar_preferences` store.
- Legacy `palette`, `font_scale`, and `global_target` values remain readable. Typed keys are added for appearance mode, stable theme ID, accessibility toggles, completion behavior, and Focus Mode screen-awake preference.
- The adapter only mirrors the four theme directions that correspond to the current prototype; it does not collapse the other 12 themes into a false match.
- Added Android instrumentation tests for legacy preference reads, typed round-trip, and malformed enum fallback. They are authored but not executed.
- UI wiring, database selection/migrations, navigation extraction, and execution of tests remain open.


## Stage 4 UI integration update — 2026-12-04
- The Compose root now uses the typed settings repository for its existing four palette choices, font scale, and global repetition default.
- The adapter maintains the legacy preference keys; counter and content state are intentionally outside this settings migration.
- All-16 theme presentation, appearance mode, remaining accessibility/completion settings, navigation extraction, test execution, and database selection remain open.
- This change is not build-verified.

## Counter progress repository and content precedence — 2026-12-04
- `SharedPreferencesCounterProgressRepository` isolates progress persistence while preserving the legacy `progress_<placementId>` key format. This is a compatibility adapter, not a database migration.
- The Compose root routes increment, decrement, and target-change progress writes through the adapter. Target and override preference keys are intentionally separate.
- Approved local content is authoritative at runtime. The bundled DRAFT is used only when there is no approved local package; the two are never merged into one home list.
- Session history, crash recovery, daily analytics, and durable custom collections still require their own models/repositories before implementation.

## Focus session persistence — 2026-12-04
- Active Focus Mode state is represented by `FocusSessionState` and stored through `SharedPreferencesFocusSessionRepository` in the separate `azkar_sessions` preferences file.
- The active session stores only collection ID, stable placement ID, timestamps, and session increment count. Counter progress remains in `azkar_preferences`; content remains in the content repository.
- Session state can be restored after app recreation. This is active-session recovery only; a durable completed-session history and daily analytics model are not implemented.

## User favorites store — 2026-12-04
- Favorite placement IDs are stored independently in `azkar_user_library` through `SharedPreferencesFavoritesRepository`.
- Favorites do not mutate versioned content packages, counter progress, or settings. Stable placement IDs are the key; migration policy for future editorial ID changes remains open.

## Personal notes storage
- Per-placement notes are stored in `azkar_user_notes` through `SharedPreferencesNotesRepository`, separate from canonical content, favorites, counters, and settings.
- The current adapter stores local plaintext. Application-level encryption and key management are explicitly deferred to the security stage; the UI must not claim notes are encrypted.

## Completed session history and analytics
- The focus-session repository stores active session state and up to 500 completed `FocusSessionSummary` records under a versioned local JSON preference key.
- Finishing a session writes its summary and removes active-session keys in one SharedPreferences commit.
- The current statistics view derives all-time, today, and rolling seven-day activity from completed sessions using the device timezone. It does not yet provide streaks, goal tracking, heatmaps, or daily-plan history.

## Completion behavior policy
- `CompletionBehavior` is persisted through the typed settings adapter. KEEP_VISIBLE remains the default.
- Home-list HIDE_WITH_UNDO stores hidden placement IDs under a local-date-scoped preference key; ADVANCE_WITH_UNDO uses the list state to move to the next item. Both offer a 10-second Snackbar Undo that reverses the final increment.
- Focus Mode is currently manual-navigation and does not consume list completion behavior. Compose tests are required for timeout, day rollover, list boundaries, and state changes while Undo is pending.



## Additional local stores and exchange boundaries — 2026-12-04
- Custom groups are stored separately from canonical content in the azkar_custom_groups preferences file. Group membership stores stable placement IDs, not copies of canonical text.
- Soft-deleted dhikr IDs are tracked in a dedicated 30-day trash store. Restoring only removes the tombstone; expiration moves the ID to a hidden/purged set. The canonical content package is never mutated by this workflow.
- Counter activity events are stored separately from current counter progress. Current progress remains authoritative for the visible counter; events support daily/weekly/monthly analytics and a future recovery workflow. Event history is local and pruned to one year.
- Batch share/export reads current app content and current targets. Personal notes are opt-in for text/CSV/HTML exports; JSON export is a DRAFT content package and excludes personal notes. CSV export uses UTF-8 BOM and formula-cell neutralization. JSON and CSV imports always stage DRAFT packages.
- Widget-linked counter actions use the same SharedPreferencesCounterProgressRepository as the app and append activity events; they do not create a parallel counter store.
- Prayer calculation is an offline solar approximation. Coordinates and timezone are user-entered. It does not claim to replace local authority timetables, and unavailable sunrise/sunset or Asr geometry fails safely.
