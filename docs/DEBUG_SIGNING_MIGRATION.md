# Debug APK signing continuity — 2026-12-09

## Verified installed-build identity

The last APK recorded as installed by the user is the Build 10 Debug artifact from Actions run [#1776](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47894715943).

- APK: `Azkar_v0.3.0-dev_build10_debug.apk`
- Application ID: `ai.bfb.azkar.debug`
- Android versionName: `0.3.0-dev-debug`
- versionCode: `10`
- APK SHA-256: `e9448689fbfa8face8b0ba28e77692b3751a951f01870c39c25c60e97ef9342a`
- Signing certificate SHA-256: `baf365309e0cc8022d406d20e3878af44d606c1600604611dffae7e8ddc118ac`
- Signer: Android Debug, RSA 2048.

The original workflow at source commit `e819d272644d3e13e84b39d35b64f60928f5a5e0` ran `:androidApp:assembleDebug` without configuring a persistent keystore. The APK artifact contains the signed APK and public certificate information, but not the private keystore. A certificate fingerprint cannot be used to recreate its private key.

## Root cause

Android permits an in-place update only when both the application ID and signing identity are compatible. The package ID remained `ai.bfb.azkar.debug`, but the CI workflow relied on the runner's automatically generated Android Debug key. A fresh GitHub-hosted runner can generate a different key, so Android rejects the new APK as an update and asks to uninstall the old app.

This is not fixed by changing the version name, versionCode, APK filename, or launcher icon.

## Safety gate added in this branch

- Keep `applicationId=ai.bfb.azkar` and the Debug suffix `.debug` unchanged.
- Keep Debug and Release signing keys separate.
- Require the four dedicated GitHub Actions secrets:
  - `AZKAR_DEBUG_KEYSTORE_BASE64`
  - `AZKAR_DEBUG_KEYSTORE_PASSWORD`
  - `AZKAR_DEBUG_KEY_ALIAS`
  - `AZKAR_DEBUG_KEY_PASSWORD`
- Decode the configured Debug keystore only inside the ephemeral CI runner.
- Compare its certificate fingerprint with `docs/DEBUG_SIGNING_CERT_SHA256` before building.
- Verify the produced APK has the same pinned certificate before uploading it.
- Fail closed if any secret is missing or the certificate differs. Never silently fall back to a new ephemeral key.
- No Release build is enabled by this change.

## Important migration limitation

The private key corresponding to the currently installed Build 10 fingerprint has not been found in the repository or the retained build artifacts. The Actions artifact is still available for inspection, but it contains only the APK and public certificate metadata. If the user already has the matching private keystore, configure it in the dedicated Debug secrets and the workflow can preserve in-place updates. If that private keystore is unavailable, no new APK can cryptographically update that specific installation. A one-time migration to a new stable Debug key would then require an explicit, data-safe transition; do not ask the user to uninstall or publish a replacement APK until local-data preservation has been designed and confirmed.

## Current release gate

No APK is produced by this documentation/workflow change. Do not dispatch Debug packaging until:
1. The matching original keystore is located, or the user explicitly approves a one-time migration plan after data preservation is ready.
2. All code workstreams intended for the next build have been integrated and exact-main CI passes.
3. The Debug APK identity, versionCode, and pinned certificate are verified from the exact final main SHA.
