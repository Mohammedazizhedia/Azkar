# Handover — Azkar

## Repository
- Repository: https://github.com/Mohammedazizhedia/Azkar
- Visibility: Private
- Branch: `main`
- Latest implementation commit: `b1a1162d7b6689a2d348245a8442f0f6c0778235`
- Current version: `0.2.0-dev`
- Build number / Android versionCode: `5`

## Verified build evidence
- GitHub Actions workflow: Android Build, run #9.
- Head commit: `2385bbe3b8b5361cef79218bdcf324c9e8bece49`.
- Conclusion: success.
- Artifact: `azkar-debug-apk` (17,588,373 bytes).
- Artifact SHA-256 digest reported by GitHub: `94d47266954168cab3ff1a02df6f368604481cecca59df78d20e95362596adbc`.
- Run URL: https://github.com/Mohammedazizhedia/Azkar/actions/runs/47345148066

## Current implementation facts
- Android Kotlin + Jetpack Compose project.
- Current applicationId: `ai.bfb.azkar`.
- Debug build currently changes the ID to `ai.bfb.azkar.debug` and appends `-debug` to versionName.
- Android build workflow is manual-only while feature work continues; when started, it builds Debug and signed Release using repository secrets. Signed Release remains unvalidated by a new CI run.
- The user reported that an APK installed and ran on Huawei MatePad Air 2023. Samsung S25 Ultra and tablet layout validation remain open.
- The UI contains demonstration adhkar only; it is not the final verified content database.
- Four themes exist in the prototype; at least eight and a complete design system are still required.
- Glance widget is a basic foundation, not Widget Studio.
- HarmonyOS native implementation is not present in the current Android project.

## Open issues
1. Version/build information must be visible inside the app (About) and in artifact naming/metadata.
2. Build both Debug and Release; Release configuration is not yet present in the workflow.
3. Determine the signing identity of the APK already installed by the user before choosing a stable signing strategy. Do not promise update-over-install until package ID and certificate match.
4. Confirm whether the user expects the three familiar downloadable outputs to be APK artifacts, Release assets, or other files; do not guess.
5. Resolve the stale version/build entry in all project documentation (this handover records current values; see decisions and project state).
6. Add tests for counter target changes and settings inheritance.

## Latest code change
- Added `domain/CounterRules.kt` with a testable counter model and repetition inheritance policy (item > category > global).
- Added JUnit coverage for progress preservation, target changes, inheritance precedence, and override retention.
- Wired the Compose counter to the domain model and made saved global default the fallback for item targets.
- Commits: `bb023589ca20956dbd8eb9bfc52dc87ba051b966`, `884cdd4b67b183361f0838152e13cf3a63e285e7`, `3ef1b395bd5ecc3ac2b316f8155575c0927a37ed`, `a881e61444bb80d46c25f8df485fd0bae6a3f110`.
- Added category-level override editing for the sample category, reset-to-global behavior, and per-item reset-to-inherited behavior.
- Android workflow trigger changed to manual-only so ordinary commits do not start builds.
- Build number 5; version 0.2.0-dev. No build/CI was run per user instruction; validation pending.

## Previous code change
- Counter increment now leaves completed progress unchanged when it is already at or above the current target, preventing a lowered target from causing progress loss.
- Global repetition default is now persisted and restored when settings reopen.
- Commit: `e47bfe05931a6f8d0e534e679313c58d6f5f3fbf`.
- Build number is 3; product version remains 0.2.0-dev.
- No build/CI run was started at the user's request; validation is pending.

## Next execution
1. Extract repetition/counter rules into testable domain logic.
2. Implement global → category → individual repetition inheritance without overwriting explicit custom values.
3. Add tests for target changes, progress preservation, and inheritance.
4. Continue feature work before the next requested CI/build checkpoint.

## Session rules
- Read `PROJECT_STATE.md` and this file first.
- Treat code and successful CI/device evidence as truth; roadmap checkboxes are not proof.
- Preserve every approved requirement. Do not remove scope without explicit user approval.
- Final visual implementation requires user approval; final project acceptance requires the user to say **اعتمد**.

