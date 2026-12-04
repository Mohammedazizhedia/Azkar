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
1. Replace the single demonstration category with real editable group/category data and stable IDs.
2. Persist counter sessions and implement completion hiding, 10-second Undo, 30-day trash for manual deletion, and recovery.
3. Unit tests have been added but not executed; run them at a planned validation checkpoint.
4. Signed Release is configured but unvalidated. Do not promise update-over-install until package ID and signing certificate match are proven.
5. Confirm the exact three HubSync-style outputs only when the delivery stage is reached; do not guess.
6. Verified adhkar database and Excel import remain pending.

## Latest code change
- Added `domain/CounterRules.kt` with a testable counter model and repetition inheritance policy (item > category > global).
- Added JUnit coverage for progress preservation, target changes, inheritance precedence, and override retention.
- Wired the Compose counter to the domain model and made saved global default the fallback for item targets.
- Commits: `bb023589ca20956dbd8eb9bfc52dc87ba051b966`, `884cdd4b67b183361f0838152e13cf3a63e285e7`, `3ef1b395bd5ecc3ac2b316f8155575c0927a37ed`, `a881e61444bb80d46c25f8df485fd0bae6a3f110`, `598137350df6867d360cce6bcb9ffd75da322540`, `b1a1162d7b6689a2d348245a8442f0f6c0778235`.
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
1. Expand from the current sample category to real editable groups/categories.
2. Persist counter sessions and implement completion hiding, Undo, trash, and recovery.
3. Run the existing unit tests at a planned checkpoint; add persistence/integration tests.
4. Keep APK/CI builds manual-only until the user requests a build.

## Session rules
- Read `PROJECT_STATE.md` and this file first.
- Treat code and successful CI/device evidence as truth; roadmap checkboxes are not proof.
- Preserve every approved requirement. Do not remove scope without explicit user approval.
- Final visual implementation requires user approval; final project acceptance requires the user to say **اعتمد**.



## Content intake — 2026-12-04
- Added `docs/content/SEED_BATCH_01.md`, a stable-ID manifest for 24 morning and 22 evening entries supplied by the user.
- Counts include multi-target alternatives and the post-Fajr timing note.
- Full text/virtue/source transcription into structured app data is still pending; submitted religious attributions remain unverified pending editorial review.
- No build or tests were run; no runtime integration is claimed.
