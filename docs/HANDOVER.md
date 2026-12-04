# Handover — Azkar

## Repository
- Repository: https://github.com/Mohammedazizhedia/Azkar
- Visibility: Private
- Branch: `main`
- Latest implementation commit reviewed: `2385bbe3b8b5361cef79218bdcf324c9e8bece49`
- Current version: `0.2.0-dev`
- Build number / Android versionCode: `2`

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
- Workflow builds Debug only and uploads one Debug APK artifact.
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

## Next execution
1. Inspect the root Gradle files, manifest, app About/version UI, and workflow configuration.
2. Verify applicationId for debug/release and identify the signing configuration used by the installed APK.
3. Implement centralized version/build metadata and About display without changing package ID or signing identity.
4. Update workflow to produce Debug and Release outputs safely; do not add secrets or private signing material to Git.
5. Run CI and verify both artifacts, then test installation/update behavior on the user's device.

## Session rules
- Read `PROJECT_STATE.md` and this file first.
- Treat code and successful CI/device evidence as truth; roadmap checkboxes are not proof.
- Preserve every approved requirement. Do not remove scope without explicit user approval.
- Final visual implementation requires user approval; final project acceptance requires the user to say **اعتمد**.
