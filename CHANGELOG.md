# Changelog

## 0.2.0-dev — 2026-12-04
- Added first Arabic Compose home experience with dark glass-inspired surfaces.
- Added demonstration dhikr cards, virtue/source areas, progress, and target editing.
- Preserved completed count when changing target in the current prototype.
- Added global and per-dhikr repetition settings in the prototype.
- Added four appearance palettes and font scaling controls.
- Added initial Android Glance widget receiver and content.
- GitHub Actions Android Debug build verified successfully on commit `2385bbe3b8b5361cef79218bdcf324c9e8bece49` (workflow run #9).
- Artifact: `azkar-debug-apk`; SHA-256: `94d47266954168cab3ff1a02df6f368604481cecca59df78d20e95362596adbc`.
- Release APK, stable signing, and update-over-install validation remain pending.

## 0.2.0-dev — 2026-12-04 (continued)
- Fixed counter increments so a target lowered below the completed count cannot reduce saved progress.
- Persisted the global repetition default between app sessions.
- Build number advanced to 3. No APK build/CI run was started; validation is pending.
- Implementation commit: `e47bfe05931a6f8d0e534e679313c58d6f5f3fbf`.

## 0.2.0-dev — 2026-12-04 (domain rules)
- Added pure Kotlin counter and repetition inheritance rules (item override > category override > global default).
- Added JUnit tests for counter progress preservation, target lowering, decrement, inheritance precedence, and retaining overrides after global changes.
- Integrated the domain counter model into the Android Compose screen; persisted global default now supplies the fallback target for items without a saved value.
- Build number advanced to 4. CI/build was intentionally not run; compile/test validation remains pending.
- Commits: `bb023589ca20956dbd8eb9bfc52dc87ba051b966`, `884cdd4b67b183361f0838152e13cf3a63e285e7`, `3ef1b395bd5ecc3ac2b316f8155575c0927a37ed`, `a881e61444bb80d46c25f8df485fd0bae6a3f110`.

## 0.2.0-dev — 2026-12-04 (category settings)
- Added persisted category-level repetition override editing for the current sample category.
- Added reset-to-global for category overrides and reset-to-inherited for per-item overrides.
- The Android build workflow is now manual-only during active feature development; commits will not automatically start APK builds.
- Build number advanced to 5. No build/CI/test execution was started.
- Latest implementation commit: `b1a1162d7b6689a2d348245a8442f0f6c0778235`.

## Documentation reconciliation
- Restored the approved Android + HarmonyOS scope and full staged roadmap.
- Clarified that four prototype themes and the basic Glance widget are foundations, not completion of the final design system or Widget Studio.
- Corrected stale decision metadata that stated version 0.1.0/build 1.
- No product version or build number increment: documentation-only.

## 0.2.0-dev — 2026-12-04 (content intake)
- Registered the first user-provided adhkar batch in `docs/content/SEED_BATCH_01.md`: 24 morning and 22 evening placements.
- Captured initial repetition targets, including selectable alternatives and post-Fajr timing.
- This is an intake manifest, not full text transcription, religious verification, or in-app integration.

## 0.2.0-dev — 2026-12-04 (content lifecycle foundation)
- Added `docs/content/CONTENT_SCHEMA_V1.schema.json` to define versioned canonical dhikr records and collection placements.
- Added `docs/content/CONTENT_LIFECYCLE.md` defining batch revisions, diff classification, editorial approval, rollback, and separation of seed content from user-owned progress/settings.
- Corrected stale build/version metadata in `docs/DECISIONS.md` and synchronized the roadmap.
- No application runtime code changed. No build or tests were run. Version remains 0.2.0-dev / build 5.
