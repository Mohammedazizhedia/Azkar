# Build and Download Azkar

## Source of truth
- The active Android project is already in the repository root: `settings.gradle.kts`, `build.gradle.kts`, and `androidApp/`.
- Do not upload or extract an old ZIP snapshot into the repository.
- Repository: https://github.com/Mohammedazizhedia/Azkar

## Run a verified build
1. Open the repository's **Actions** tab.
2. Select **Android Build**.
3. Press **Run workflow** for a manual build, or push a reviewed commit whose message includes `[build]`.
4. Wait for all required steps to finish. A successful JVM test step alone is not a successful release.
5. Inspect the emulator instrumentation, Android lint, Debug and signed Release packaging, APK signature/package metadata checks, and checksums.
6. Download the artifacts `azkar-debug-apk`, `azkar-release-apk`, and `azkar-build-checksums` from the successful run.

## Release signing and data safety
- Release signing uses the existing GitHub repository secrets. Preserve the current keystore identity; do not generate a replacement as a troubleshooting shortcut.
- Never upload a keystore, passwords, API tokens, or signing secrets into the repository or chat.
- Do not uninstall an existing app to work around a signature mismatch. Verify signing-certificate continuity and update-over-install first.
- Debug builds use the `.debug` application ID suffix and are installed alongside the regular app.

## If the workflow fails
1. Open the failed job and inspect the first failing step.
2. Capture the actual compiler/test/lint/emulator error and relevant logs.
3. Fix the root cause; do not randomly change Gradle, Kotlin, Android SDK, or dependency versions.
4. Re-run the workflow against the exact latest `main` commit.
5. Do not distribute an APK from an older commit as if it contained the latest changes.
