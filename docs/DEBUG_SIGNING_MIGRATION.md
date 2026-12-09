# Debug APK signing continuity — 2026-12-09

## Canonical signing source — existing user-managed GitHub Actions secrets

The user has explicitly confirmed that the following existing secrets are the intended, previously working signing configuration and must remain the source of truth:

- Keystore bytes: `AZKAR_KEYSTORE_BASE64`
- Keystore password: `AZKAR_KEYSTORE_PASSWORD`
- Key alias: `AZKAR_KEY_ALIAS`
- Private-key password: `AZKAR_KEY_PASSWORD`

Do not create replacement secrets, rename these secrets, overwrite their values, or use a separately uploaded keystore file as a replacement for the configured secret. The workflow maps these existing secrets into its internal Debug signing environment variables; the internal variable names are not additional GitHub secrets.

The latest CI verification decoded and opened the configured keystore successfully. Its actual public certificate SHA-256 is:

`57fd77f3d60faa95c362668b89c83cfe80a4ffd32f9f68edcf731d5b2064ce3c`

This is now the canonical pinned Debug signing certificate in `docs/DEBUG_SIGNING_CERT_SHA256`. The earlier uploaded standalone JKS has a different certificate and is not the source of truth for the project's configured signing. Do not switch to it.

## Installed Build 10 identity — verified from the exact Actions artifact

The Build 10 APK from Actions run [#1776](https://github.com/Mohammedazizhedia/Azkar/actions/runs/47894715943), created 2026-12-07, was downloaded and its embedded signature information and APK SHA-256 were checked directly.

- APK: `Azkar_v0.3.0-dev_build10_debug.apk`
- Application ID: `ai.bfb.azkar.debug`
- Android versionName: `0.3.0-dev-debug`
- versionCode: `10`
- APK SHA-256: `e9448689fbfa8face8b0ba28e77692b3751a951f01870c39c25c60e97ef9342a`
- Signing certificate SHA-256: `baf365309e0cc8022d406d20e3878af44d606c1600604611dffae7e8ddc118ac`

The inspected Build 10 artifact therefore has a different signing certificate from the currently configured secret (`57fd...`). Android normally rejects an in-place update when the signing certificate changes. This finding is specific to the inspected run #1776 artifact; it does not justify replacing or changing the user's existing secrets.

## Required safety behavior

- Keep the four existing signing secrets above as the only configured source of Debug signing credentials.
- Never create or fall back to an ephemeral Android Debug key.
- Never overwrite, regenerate, rename, or ask the user to re-enter the existing secrets.
- Release signing configuration remains separate; the Release packaging job is removed from this Debug-only workflow.
- Preserve application IDs, VERSION, and BUILD_NUMBER.
- Do not produce or distribute a Debug APK as an in-place update for Build 10 unless its signing certificate is confirmed compatible, or a data-preserving migration is implemented and explicitly approved.
- Do not ask the user to uninstall the app as a workaround.

## CI behavior

- Verify the existing configured keystore, alias, and pinned public certificate without producing an APK.
- Sign Debug APKs only with the existing configured keystore and verify the resulting APK certificate before packaging.
- Keep Debug packaging manual-only; no automatic push-triggered APK build.
- Debug APK packaging has a hard compatibility guard: the configured signing certificate must match both `docs/DEBUG_SIGNING_CERT_SHA256` (the sole canonical signing key) and `docs/INSTALLED_DEBUG_CERT_SHA256` (a public certificate fingerprint used only to identify the currently installed Build 10). The two currently differ, so packaging is refused. There is no override or checkbox that bypasses this check.
- Do not introduce any additional GitHub Actions secret names.

## Build identity remains unchanged

- `VERSION=0.3.0-dev`
- `BUILD_NUMBER=10`
- Debug application ID: `ai.bfb.azkar.debug`
- Release application ID: `ai.bfb.azkar`

The content dataset version (for example JSON V11) is independent of Android Build 10.


## Installed Build 10 compatibility reference

`docs/INSTALLED_DEBUG_CERT_SHA256` records the public certificate fingerprint extracted from the exact Build 10 APK artifact in Actions run #1776. It is not a private key, keystore, secret, or alternate signing source. It exists only to prevent CI from producing a Debug APK that Android would reject as an in-place update. Do not replace the canonical signing secret with this fingerprint or with the separately uploaded JKS.

Until the configured key and installed Build 10 certificate are proven compatible, no Debug APK is emitted. Do not uninstall the app or accept a data-loss workaround.
