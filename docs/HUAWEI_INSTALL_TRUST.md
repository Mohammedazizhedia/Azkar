# Huawei installation trust and Android artifact identity

**Status:** Source/workflow design recorded; no build, scan, installation, or Huawei-device verification has been run.

## Current Android identity observed in source

- Root `VERSION`: `0.3.0-dev`.
- Root `BUILD_NUMBER`: `7`.
- Android namespace/application ID: `ai.bfb.azkar`.
- Debug application ID: `ai.bfb.azkar.debug` because the Debug build type adds `.debug`.
- Gradle reads the root version files as the single source of truth and sets Android `versionName`, `versionCode`, `BuildConfig.APP_VERSION`, and `BuildConfig.APP_BUILD_NUMBER`.
- The current evaluation workflow creates a Debug APK only. Build 10 is a development artifact, not a publisher-reviewed production release. Its Debug certificate differs from build 8, so update-over-install continuity is not established.

## Version visibility and artifact packaging

The navigation drawer displays the app version, build number, and installed application ID. Build 10 metadata was verified by GitHub Actions run #1325. The Android build workflow has been updated (but not executed) so a manually dispatched successful run will produce:

- A direct APK named `Azkar_v{VERSION}_build{BUILD}_debug.apk`.
- A ZIP package named `Azkar_v{VERSION}_build{BUILD}_debug.zip` containing that APK, `BUILD-INFO.txt`, `SHA256SUMS.txt`, and `SIGNATURE-INFO.txt`.
- A separate SHA-256 checksum for the ZIP.
- Artifact names that include the version and build number.

The manifest records the source commit, package ID, Android versionName/versionCode, APK checksum, and signing-certificate details. The ZIP packaging change is workflow source only; it does not mean a ZIP or APK has been produced.

## Why Huawei may show a threat warning

A manually installed APK can be flagged by Huawei's system security checks because it is sideloaded, uses a development/debug signing identity, is not distributed through a reviewed store channel, or triggers a heuristic. A valid APK signature proves that the file has not changed since it was signed; it does **not** certify that Huawei has reviewed or declared the app safe.

The present workflow builds Debug only. Debug signing is not equivalent to a stable publisher identity. GitHub-hosted runners are ephemeral, so the default Android debug keystore may differ between runs unless a stable key is deliberately provisioned. Do not assume that two Debug APKs from separate runs have matching signing certificates.

## Safe remediation path

1. Keep the existing application ID and signing identity unchanged for any update path already installed on a device. Never ask the user to uninstall as a workaround.
2. Before configuring a stable signing key, inspect the certificate fingerprint of the APK currently installed/distributed. A new key cannot update an installation signed by a different key.
3. For a production distribution, use a stable publisher-controlled release keystore, stored outside the repository and injected only through protected GitHub Actions secrets. Never commit the keystore, passwords, aliases, or private signing material.
4. Verify the final APK signature and compare its certificate SHA-256 fingerprint with the previously accepted publisher certificate. Record the fingerprint in the build manifest.
5. Submit the production package through Huawei AppGallery Connect review/distribution where appropriate, and follow Huawei's official developer/security remediation process if a false positive persists.
6. If Huawei still warns, preserve the exact APK checksum, certificate fingerprint, Huawei security-engine name, warning text, and scan date for a false-positive review. Do not modify the app to hide behavior from security scanners.

## Platform boundary

The app cannot force HarmonyOS/Huawei's installer or security center to show an "Open anyway" choice, suppress a threat warning, or override the user's device security policy. Android does not provide a legitimate application API to add such an override to the system installer. The safe goal is to make the package traceable, consistently signed, transparent about permissions, and eligible for the platform's normal review process.

## Acceptance checklist

- [x] One source of truth for app version/build metadata already exists in Gradle.
- [x] Version/build/package ID are more prominent in the in-app navigation drawer.
- [x] Workflow source prepares a versioned APK and a versioned ZIP with manifest, checksum, and certificate details.
- [ ] Manually dispatch and verify the workflow only after the user authorizes a build.
- [ ] Compare APK and ZIP metadata against VERSION/BUILD_NUMBER and verify checksums.
- [ ] Inspect signing fingerprint continuity against the APK currently installed on the Huawei device.
- [ ] Obtain exact Huawei warning text and security-engine name from the device.
- [ ] Validate the correctly signed production package through Huawei's normal review/distribution path.
- [ ] Test installation/update and first launch on the user's Huawei device.

No build, tests, CI run, APK/ZIP generation, signing-key change, or device validation was performed in this work.


## Build 10 audit update — 2026-12-06
- GitHub Actions run #1325 succeeded for build 10 / source commit `24fcb2c`; Debug APK and versioned ZIP metadata/signature/checksum verification passed.
- The build's Debug certificate SHA-256 differs from build 8. Do not assume update-over-install compatibility.
- No Huawei security scan, installation, or physical-device test has been performed. A valid signature does not guarantee that Huawei will remove a sideloading/security warning.
- Next safe action is to inspect the exact currently installed APK certificate before any update attempt; back up app data before considering a fresh install.
